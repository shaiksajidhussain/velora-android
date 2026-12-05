package com.music.bitchord.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.music.bitchord.BuildConfig
import com.music.bitchord.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * VELORA's in-app updates.
 *
 * VELORA ships as a sideloaded APK on GitHub Releases. The website's update service
 * (`/api/updates/android`, see velora_web/docs/RELEASING.md) has already checked each
 * release's assets, size, SHA-256 and channel, and offers only a build above ours. This
 * object asks it, then checks everything again on the phone before Android's installer
 * sees a file:
 *
 *  - the offer: our package, a higher versionCode, an Android version we run on;
 *  - the download: exact size and SHA-256 (resumed with HTTP Range after an interruption,
 *    refused when storage is short);
 *  - the APK: package name, a higher versionCode, and the same signing certificate as the
 *    installed app. Android refuses an update signed by a different key, so a mismatch is
 *    reported up front ([UpdateInfo.reinstallRequired]) instead of after a download.
 *
 * Checks are light: one small HTTPS request on launch (at most hourly), every
 * `checkIntervalHours` while the app is open, and a WorkManager job in the background
 * that needs a network and a battery that isn't low. Battery Saver skips automatic checks;
 * nothing here touches playback.
 */
object AppUpdateChecker {

    data class UpdateInfo(
        val version: String,
        val build: Int,
        val channel: String,
        /** The release's page: GitHub, or the website's Download Centre. */
        val releaseUrl: String,
        /** Null when this phone can't take the APK in-app ([blockedReason], [reinstallRequired]). */
        val apkUrl: String?,
        val apkSha256: String? = null,
        val apkSize: Long? = null,
        /** The release's Markdown notes, shown as this update's "what's new". */
        val notes: String?,
        val highlights: List<String> = emptyList(),
        val date: String = "",
        val minOS: String = "",
        /** Below the remote config's minimum build: shown every launch, with no Skip. */
        val required: Boolean = false,
        /** Signed with a different key from the installed app: needs a one-time reinstall. */
        val reinstallRequired: Boolean = false,
        /** Why the APK can't be installed here (too old an Android), or null. */
        val blockedReason: String? = null,
    )

    sealed interface CheckState {
        /** This build has no update server configured (development builds, BitChord TV). */
        data object Disabled : CheckState
        data object Idle : CheckState
        data object Checking : CheckState
        data object UpToDate : CheckState
        data class Available(val info: UpdateInfo) : CheckState
        data class Failed(val message: String) : CheckState
    }

    /** Where this update's APK download currently stands, for the progress rows. */
    sealed interface DownloadState {
        data object Idle : DownloadState
        data class Downloading(val fraction: Float) : DownloadState
        data class Ready(val file: File) : DownloadState
        data class Failed(val message: String) : DownloadState
    }

    val CHANNELS = listOf("stable", "beta", "alpha")

    private const val CACHE_SUBDIR = "updates"
    private const val PREFS = "velora_updates"
    private const val K_CHANNEL = "channel"
    private const val K_AUTO = "auto_check"
    private const val K_WIFI = "wifi_only"
    private const val K_SKIPPED = "skipped_build"
    private const val K_REMIND = "remind_until"
    private const val K_LAST = "last_checked"
    private const val K_LAST_ANSWER = "last_answer"
    private const val K_NOTIFIED = "notified_build"
    private const val K_INTERVAL = "interval_hours"
    private const val WORK = "velora-update-check"
    private const val NOTIFY_CHANNEL = "velora_updates"
    private const val NOTIFY_ID = 4711
    private const val REMIND_MS = 24 * 60 * 60 * 1000L
    private const val LAUNCH_THROTTLE_MS = 60 * 60 * 1000L

    private val json = Json { ignoreUnknownKeys = true }

    /** Whether this build talks to an update server at all. */
    val enabled: Boolean get() = BuildConfig.UPDATE_API_BASE.isNotBlank()

    private val _status = MutableStateFlow<CheckState>(if (enabled) CheckState.Idle else CheckState.Disabled)
    val status = _status.asStateFlow()

    /** The newest build offered to this channel, whatever was skipped. Settings shows this one. */
    private val _latest = MutableStateFlow<UpdateInfo?>(null)
    val latest = _latest.asStateFlow()

    /** What the popup and the top bar announce: [latest], minus a skipped or postponed build. */
    private val _available = MutableStateFlow<UpdateInfo?>(null)
    val available = _available.asStateFlow()

    private val _download = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val download = _download.asStateFlow()

    // The preferences, as flows for the Software Update page.
    private val _channel = MutableStateFlow("stable")
    val channel = _channel.asStateFlow()
    private val _autoCheck = MutableStateFlow(true)
    val autoCheck = _autoCheck.asStateFlow()
    private val _wifiOnly = MutableStateFlow(false)
    val wifiOnly = _wifiOnly.asStateFlow()
    private val _lastChecked = MutableStateFlow(0L)
    val lastChecked = _lastChecked.asStateFlow()

    @Volatile private var appContext: Context? = null
    @Volatile private var downloadCancelled = false
    @Volatile private var checkIntervalHours = 12

    /** Reads the saved choices and the last answer, so Settings has something to show offline. Cheap; no network. */
    fun init(context: Context) {
        if (appContext != null) return
        appContext = context.applicationContext
        val p = prefs(context)
        _channel.value = p.getString(K_CHANNEL, "stable")?.takeIf { it in CHANNELS } ?: "stable"
        _autoCheck.value = p.getBoolean(K_AUTO, true)
        _wifiOnly.value = p.getBoolean(K_WIFI, false)
        _lastChecked.value = p.getLong(K_LAST, 0L)
        checkIntervalHours = p.getInt(K_INTERVAL, 12)
        p.getString(K_LAST_ANSWER, null)?.let { runCatching { apply(context, parseAnswer(context, it)) } }
    }

    // ---- Checking -----------------------------------------------------------

    /**
     * Asks the update service. [manual] is the Check Now button: it ignores Auto-check,
     * Wi-Fi only, Battery Saver and the launch throttle, and reports failures.
     */
    suspend fun check(manual: Boolean = false): Unit = withContext(Dispatchers.IO) {
        val context = appContext ?: return@withContext
        if (!enabled) { _status.value = CheckState.Disabled; return@withContext }
        if (!manual) {
            if (!_autoCheck.value || powerSaving(context) || (_wifiOnly.value && metered(context))) return@withContext
            if (System.currentTimeMillis() - _lastChecked.value < LAUNCH_THROTTLE_MS) return@withContext
        }
        _status.value = CheckState.Checking
        runCatching { fetch(context) }
            .onSuccess { info ->
                apply(context, info)
                scheduleBackground(context)
            }
            .onFailure { e ->
                // An automatic check that fails is silent: the last answer stays on screen.
                _status.value = if (manual) {
                    CheckState.Failed(friendly(e))
                } else {
                    _latest.value?.let { CheckState.Available(it) } ?: CheckState.Idle
                }
            }
    }

    /** Checks on launch, then every `checkIntervalHours` while the app's process lives. */
    suspend fun runPeriodicChecks() {
        while (true) {
            check()
            delay(TimeUnit.HOURS.toMillis(checkIntervalHours.coerceIn(1, 168).toLong()))
        }
    }

    private fun fetch(context: Context): UpdateInfo? {
        val url = "${BuildConfig.UPDATE_API_BASE.trimEnd('/')}/api/updates/android" +
            "?channel=${_channel.value}&build=${BuildConfig.VERSION_CODE}"
        val body = Http.client.newCall(Request.Builder().url(url).header("Accept", "application/json").build())
            .execute().use { r ->
                check(r.isSuccessful) { if (r.code == 503) "The update service is unavailable right now" else "HTTP ${r.code}" }
                r.body?.string() ?: error("Empty answer")
            }
        val info = parseAnswer(context, body)
        val now = System.currentTimeMillis()
        _lastChecked.value = now
        prefs(context).edit().putLong(K_LAST, now).putString(K_LAST_ANSWER, body).putInt(K_INTERVAL, checkIntervalHours).apply()
        return info
    }

    /** The service's answer as an offer for this install, or null for "up to date". Rejects anything that doesn't fit. */
    internal fun parseAnswer(context: Context, body: String): UpdateInfo? {
        val o = json.parseToJsonElement(body).jsonObject
        o["checkIntervalHours"]?.jsonPrimitive?.intOrNull?.let { checkIntervalHours = it.coerceIn(1, 168) }
        val latest = o["latest"] as? JsonObject ?: return null
        return offerFrom(
            latest,
            required = o["required"]?.jsonPrimitive?.booleanOrNull == true,
            installedBuild = BuildConfig.VERSION_CODE,
            packageName = context.packageName,
            sdk = Build.VERSION.SDK_INT,
            installedSigner = installedSigner(context),
            allowHttp = BuildConfig.DEBUG,
        )
    }

    /** Pure part of [parseAnswer], for tests. */
    internal fun offerFrom(
        latest: JsonObject,
        required: Boolean,
        installedBuild: Int,
        packageName: String,
        sdk: Int,
        installedSigner: String?,
        allowHttp: Boolean,
    ): UpdateInfo? {
        fun s(k: String) = latest[k]?.jsonPrimitive?.contentOrNull
        val build = latest["build"]?.jsonPrimitive?.intOrNull ?: return null
        // Downgrade protection: only a strictly higher build is an update.
        if (build <= installedBuild) return null
        val android = latest["android"] as? JsonObject ?: return null
        if (android["packageName"]?.jsonPrimitive?.contentOrNull != packageName) return null
        val sha = s("sha256")?.lowercase(Locale.ROOT)?.takeIf { it.matches(Regex("[0-9a-f]{64}")) } ?: return null
        val size = latest["size"]?.jsonPrimitive?.longOrNull?.takeIf { it > 0 } ?: return null
        val download = s("downloadUrl")?.takeIf { it.startsWith("https://") || (allowHttp && it.startsWith("http://")) }
            ?: return null
        val minSdk = android["minSdk"]?.jsonPrimitive?.intOrNull ?: 0
        val signer = android["signerSha256"]?.jsonPrimitive?.contentOrNull?.lowercase(Locale.ROOT)
        val blocked = if (sdk < minSdk) "This version needs Android ${s("minOS") ?: "API $minSdk"} or later." else null
        // Android refuses an update signed with another key: send people to the website instead.
        val reinstall = signer != null && installedSigner != null && signer != installedSigner
        return UpdateInfo(
            version = s("version") ?: return null,
            build = build,
            channel = s("channel") ?: "stable",
            releaseUrl = s("releaseUrl") ?: download,
            apkUrl = if (blocked == null && !reinstall) download else null,
            apkSha256 = sha,
            apkSize = size,
            notes = s("notes"),
            highlights = latest["highlights"]?.jsonArray?.mapNotNull { it.jsonPrimitive.contentOrNull }.orEmpty(),
            date = s("date").orEmpty(),
            minOS = s("minOS").orEmpty(),
            required = required,
            reinstallRequired = reinstall,
            blockedReason = blocked,
        )
    }

    private fun apply(context: Context, info: UpdateInfo?) {
        _latest.value = info
        _status.value = info?.let { CheckState.Available(it) } ?: CheckState.UpToDate
        refreshAvailable(context)
    }

    private fun refreshAvailable(context: Context) {
        val info = _latest.value
        val p = prefs(context)
        _available.value = info?.takeIf {
            it.required || (p.getInt(K_SKIPPED, 0) != it.build && System.currentTimeMillis() >= p.getLong(K_REMIND, 0L))
        }
    }

    /** "Build 12 · 48.2 MB · Beta" for the popup and Settings. */
    fun describe(info: UpdateInfo): String = buildList {
        add("Build ${info.build}")
        info.apkSize?.let { add(String.format(Locale.ROOT, "%.1f MB", it / 1_000_000.0)) }
        if (info.channel != "stable") add(info.channel.replaceFirstChar { it.uppercase() })
    }.joinToString(" · ")

    data class HistoryItem(val version: String, val build: Int, val channel: String, val date: String, val size: Long, val releaseUrl: String)

    /** Every Android release offered on this channel, newest first, for the Software Update page. */
    suspend fun history(): List<HistoryItem> = withContext(Dispatchers.IO) {
        if (!enabled) return@withContext emptyList()
        runCatching {
            val url = "${BuildConfig.UPDATE_API_BASE.trimEnd('/')}/api/updates/releases?platform=android&channel=${_channel.value}"
            val body = Http.client.newCall(Request.Builder().url(url).build()).execute().use { it.body?.string().takeIf { _ -> it.isSuccessful } }
                ?: return@runCatching emptyList()
            json.parseToJsonElement(body).jsonObject["releases"]?.jsonObject?.get("android")?.jsonArray?.mapNotNull { e ->
                val o = e as? JsonObject ?: return@mapNotNull null
                fun s(k: String) = o[k]?.jsonPrimitive?.contentOrNull.orEmpty()
                HistoryItem(s("version"), o["build"]?.jsonPrimitive?.intOrNull ?: 0, s("channel"), s("date"),
                    o["size"]?.jsonPrimitive?.longOrNull ?: 0L, s("releaseUrl"))
            }.orEmpty()
        }.getOrDefault(emptyList())
    }

    // ---- Choices ------------------------------------------------------------

    fun setChannel(value: String) {
        val context = appContext ?: return
        if (value !in CHANNELS || value == _channel.value) return
        _channel.value = value
        prefs(context).edit().putString(K_CHANNEL, value).remove(K_LAST_ANSWER).putLong(K_LAST, 0L).apply()
        _lastChecked.value = 0L
        _latest.value = null
        _available.value = null
        resetDownload()
    }

    fun setAutoCheck(value: Boolean) {
        val context = appContext ?: return
        _autoCheck.value = value
        prefs(context).edit().putBoolean(K_AUTO, value).apply()
        if (value) scheduleBackground(context, replace = true) else WorkManager.getInstance(context).cancelUniqueWork(WORK)
    }

    fun setWifiOnly(value: Boolean) {
        val context = appContext ?: return
        _wifiOnly.value = value
        prefs(context).edit().putBoolean(K_WIFI, value).apply()
        if (_autoCheck.value) scheduleBackground(context, replace = true)
    }

    /** "Remind Me Later": quiet for a day. Ignored for a required update. */
    fun remindLater() {
        val context = appContext ?: return
        prefs(context).edit().putLong(K_REMIND, System.currentTimeMillis() + REMIND_MS).apply()
        refreshAvailable(context)
    }

    /** "Skip This Version": no popup or notification for this build; a newer one is offered again. */
    fun skip(build: Int) {
        val context = appContext ?: return
        prefs(context).edit().putInt(K_SKIPPED, build).apply()
        refreshAvailable(context)
    }

    // ---- Background ---------------------------------------------------------

    private fun scheduleBackground(context: Context, replace: Boolean = false) {
        if (!enabled || !_autoCheck.value) return
        val hours = checkIntervalHours.coerceIn(6, 168).toLong()
        val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(hours, TimeUnit.HOURS, 2, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(if (_wifiOnly.value) NetworkType.UNMETERED else NetworkType.CONNECTED)
                    .setRequiresBatteryNotLow(true)
                    .build(),
            ).build()
        runCatching {
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK,
                if (replace) ExistingPeriodicWorkPolicy.UPDATE else ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }

    /** The background job's work: check, and post one notification per new build if notifications are allowed. */
    internal suspend fun backgroundCheck(context: Context) {
        init(context)
        check()
        val info = _available.value ?: return
        val p = prefs(context)
        if (p.getInt(K_NOTIFIED, 0) == info.build) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(NOTIFY_CHANNEL, context.getString(R.string.software_update), NotificationManager.IMPORTANCE_LOW)
                .apply { setShowBadge(true) },
        )
        val open = context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
            PendingIntent.getActivity(context, NOTIFY_ID, it, PendingIntent.FLAG_IMMUTABLE)
        }
        val n = NotificationCompat.Builder(context, NOTIFY_CHANNEL)
            .setSmallIcon(R.drawable.ic_notification_logo)
            .setContentTitle("VELORA ${info.version} is available")
            .setContentText(info.highlights.firstOrNull() ?: "Open VELORA to update.")
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching { manager.notify(NOTIFY_ID, n) }.onSuccess { p.edit().putInt(K_NOTIFIED, info.build).apply() }
    }

    // ---- Downloading --------------------------------------------------------

    /**
     * Wipes finished APKs left by an earlier run, so "Install Now" only ever means this session's
     * verified file. A partial download younger than three days is kept for resuming.
     */
    suspend fun clearCache(context: Context) = withContext(Dispatchers.IO) {
        init(context)
        val stale = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(3)
        updatesDir(context).listFiles()?.forEach {
            if (!it.name.endsWith(".part") || it.lastModified() < stale) it.delete()
        }
    }

    /**
     * Streams the update into the app cache, resuming a partial file, then checks its size and
     * SHA-256. A finished file survives a closed dialog: Install Now comes straight back.
     */
    suspend fun downloadApk(context: Context): Unit = withContext(Dispatchers.IO) {
        val info = _available.value ?: _latest.value ?: return@withContext
        val url = info.apkUrl ?: return@withContext
        val size = info.apkSize ?: return@withContext
        downloadCancelled = false
        _download.value = DownloadState.Downloading(0f)
        runCatching {
            if (_wifiOnly.value && metered(context)) {
                error("Wi-Fi only is on. Connect to Wi-Fi, or turn Wi-Fi only off in Software Update.")
            }
            val dir = updatesDir(context).apply { mkdirs() }
            val part = File(dir, "velora-${info.build}.apk.part")
            val target = File(dir, "velora-${info.build}.apk")
            // Other builds' leftovers go; this build's partial file is resumed.
            dir.listFiles()?.forEach { if (it != part) it.delete() }
            if (part.length() > size) part.delete()
            // The rest of the download, plus the copy Android's installer makes, plus a margin.
            val needed = (size - part.length()) + size + 32L * 1024 * 1024
            if (dir.usableSpace < needed) {
                error("Not enough free space. Updating needs about ${needed / (1024 * 1024)} MB free; free some space and try again.")
            }

            val digest = MessageDigest.getInstance("SHA-256")
            var have = part.length()
            if (have > 0) part.inputStream().use { feed(it, digest) }
            val request = Request.Builder().url(url).apply { if (have > 0) header("Range", "bytes=$have-") }.build()
            Http.client.newCall(request).execute().use { response ->
                check(response.isSuccessful) { "Download failed (HTTP ${response.code})." }
                if (have > 0 && response.code != 206) {
                    // The server sent the whole file again: start over.
                    have = 0
                    digest.reset()
                }
                val body = response.body ?: error("The download was empty.")
                body.byteStream().use { input ->
                    FileOutputStream(part, have > 0).use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            if (downloadCancelled) {
                                _download.value = DownloadState.Idle
                                return@withContext
                            }
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            digest.update(buffer, 0, read)
                            have += read
                            check(have <= size) { "The download is larger than the release says." }
                            _download.value = DownloadState.Downloading((have.toFloat() / size).coerceIn(0f, 1f))
                        }
                    }
                }
            }
            val actual = digest.digest().joinToString("") { "%02x".format(Locale.ROOT, it) }
            if (have != size || !actual.equals(info.apkSha256, ignoreCase = true)) {
                // Never keep a file that failed verification where an install could pick it up.
                part.delete()
                error(if (have != size) "The download is incomplete. Try again." else "The download failed its SHA-256 check and was deleted.")
            }
            check(part.renameTo(target)) { "Couldn't save the download." }
            _download.value = DownloadState.Ready(target)
        }.onFailure { e ->
            _download.value = if (downloadCancelled) DownloadState.Idle else DownloadState.Failed(friendly(e))
        }
    }

    fun cancelDownload() {
        downloadCancelled = true
    }

    fun resetDownload() {
        _download.value = DownloadState.Idle
    }

    // ---- Installing ---------------------------------------------------------

    /**
     * Hands a verified APK to Android's installer, after checking it is VELORA, newer than this
     * install and signed by the same certificate. Problems are reported through [download], never
     * thrown: this runs from click handlers.
     */
    fun installApk(context: Context, file: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            // Sideloading needs the person's per-app permission first; they tap Install again after.
            val opened = runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                        .setData(Uri.parse("package:${context.packageName}"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
            }.isSuccess
            if (opened) return
        }
        val problem = verifyArchive(context, file)
        if (problem != null) {
            file.delete()
            _download.value = DownloadState.Failed(problem)
            return
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_INSTALL_PACKAGE)
                    .setDataAndType(uri, "application/vnd.android.package-archive")
                    .putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }.onFailure { _download.value = DownloadState.Failed("Android's installer couldn't be opened.") }
    }

    private fun verifyArchive(context: Context, file: File): String? {
        val pm = context.packageManager
        @Suppress("DEPRECATION")
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
        val archive = runCatching { pm.getPackageArchiveInfo(file.absolutePath, flags) }.getOrNull()
            ?: return "The download isn't a readable app package."
        if (!isExpectedPackage(archive.packageName, context.packageName)) return "The download is not ${context.packageName}."
        @Suppress("DEPRECATION")
        val archiveCode = if (Build.VERSION.SDK_INT >= 28) archive.longVersionCode else archive.versionCode.toLong()
        if (archiveCode <= BuildConfig.VERSION_CODE) return "The download is not newer than this version."
        val installed = installedSigner(context)
        val signer = signerOf(archive)
        if (installed != null && signer != null && installed != signer) {
            return "This version is signed with a different key, so Android can't install it over this one. " +
                "Uninstall VELORA, then install the new version from the website (this clears VELORA's local data)."
        }
        return null
    }

    /** Whether a downloaded APK's package is the one installed; an unreadable archive is not. */
    internal fun isExpectedPackage(archivePackage: String?, ownPackage: String): Boolean =
        archivePackage != null && archivePackage == ownPackage

    // ---- Helpers ------------------------------------------------------------

    /** SHA-256 of the installed app's signing certificate (lower-case hex), or null if unreadable. */
    fun installedSigner(context: Context): String? = runCatching {
        @Suppress("DEPRECATION")
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
        signerOf(context.packageManager.getPackageInfo(context.packageName, flags))
    }.getOrNull()

    private fun signerOf(info: PackageInfo): String? {
        @Suppress("DEPRECATION")
        val certs = if (Build.VERSION.SDK_INT >= 28) {
            info.signingInfo?.let { if (it.hasMultipleSigners()) it.apkContentsSigners else it.signingCertificateHistory }
        } else {
            info.signatures
        }
        // The current certificate is the last of a rotation history.
        val cert = certs?.lastOrNull()?.toByteArray() ?: return null
        return MessageDigest.getInstance("SHA-256").digest(cert).joinToString("") { "%02x".format(Locale.ROOT, it) }
    }

    private fun feed(input: java.io.InputStream, digest: MessageDigest) {
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val n = input.read(buffer)
            if (n == -1) return
            digest.update(buffer, 0, n)
        }
    }

    /**
     * App-private files, not the cache: Android empties caches when storage runs low, which would
     * delete a download mid-way (seen on a nearly full emulator). [clearCache] tidies it instead.
     */
    private fun updatesDir(context: Context) = File(context.filesDir, CACHE_SUBDIR)

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun metered(context: Context): Boolean =
        context.getSystemService(ConnectivityManager::class.java)?.isActiveNetworkMetered ?: true

    private fun powerSaving(context: Context): Boolean =
        context.getSystemService(PowerManager::class.java)?.isPowerSaveMode == true

    private fun friendly(e: Throwable): String = when (e) {
        is java.net.UnknownHostException, is java.net.ConnectException ->
            "No connection to the update service. Check your internet connection."
        is java.net.SocketTimeoutException -> "The connection timed out. Try again; a download resumes where it stopped."
        is java.io.IOException -> "The connection was interrupted. Try again; a download resumes where it stopped."
        else -> e.message ?: "Something went wrong."
    }
}

/** The background half of [AppUpdateChecker]: needs a network and a battery that isn't low. */
class UpdateCheckWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        AppUpdateChecker.backgroundCheck(applicationContext)
        // Never a retry: the next period, or the next launch, checks again.
        return Result.success()
    }
}
