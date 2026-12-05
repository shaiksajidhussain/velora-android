package com.music.bitchord.ui.velora

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.halilibo.richtext.markdown.Markdown
import com.halilibo.richtext.ui.RichTextStyle
import com.halilibo.richtext.ui.material3.RichText
import com.music.bitchord.BuildConfig
import com.music.bitchord.data.AppUpdateChecker
import com.music.bitchord.data.AppUpdateChecker.CheckState
import com.music.bitchord.data.AppUpdateChecker.DownloadState
import com.music.bitchord.ui.components.IosSwitch
import com.music.bitchord.ui.screens.RowDivider
import com.music.bitchord.ui.screens.SegmentedControl
import com.music.bitchord.ui.screens.SettingsGroup
import com.music.bitchord.ui.screens.SettingsRow
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.time.Instant
import java.util.Date

/**
 * Settings → Software Update (iOS: SoftwareUpdateView.swift). Built from the same groups and rows
 * as the rest of Settings, so themes, backgrounds, fonts and Experience Packs restyle it too.
 */
@Composable
internal fun SoftwareUpdatePage() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { AppUpdateChecker.init(context) }
    val status by AppUpdateChecker.status.collectAsStateWithLifecycle()
    val latest by AppUpdateChecker.latest.collectAsStateWithLifecycle()
    val download by AppUpdateChecker.download.collectAsStateWithLifecycle()
    val channel by AppUpdateChecker.channel.collectAsStateWithLifecycle()
    val auto by AppUpdateChecker.autoCheck.collectAsStateWithLifecycle()
    val wifi by AppUpdateChecker.wifiOnly.collectAsStateWithLifecycle()
    val last by AppUpdateChecker.lastChecked.collectAsStateWithLifecycle()
    var history by remember { mutableStateOf<List<AppUpdateChecker.HistoryItem>?>(null) }
    LaunchedEffect(channel, AppUpdateChecker.enabled) { history = AppUpdateChecker.history() }
    val open = { url: String -> runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) } }

    // Installed version.
    Column(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        EclipseMark(size = 64.dp)
        Text("VELORA ${BuildConfig.VERSION_NAME}", Modifier.padding(top = 10.dp), style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground)
        Text(
            "Build ${BuildConfig.VERSION_CODE} · " + when (val s = status) {
                CheckState.Disabled -> "Updates aren't set up in this build"
                CheckState.Checking -> "Checking…"
                CheckState.UpToDate -> "Up to date"
                is CheckState.Available -> "VELORA ${s.info.version} is available"
                is CheckState.Failed -> "Couldn't check"
                CheckState.Idle -> if (latest != null) "VELORA ${latest!!.version} is available" else "Not checked yet"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    if (status == CheckState.Disabled) {
        SettingsGroup(footer = "This build has no update server. Download new versions from the VELORA website.") {
            SettingsRow(Icons.Rounded.OpenInBrowser, "Open Releases on GitHub",
                onClick = { open("https://github.com/shaiksajidhussain/velora-android/releases") })
        }
        return
    }

    // The newest build on this channel.
    latest?.let { info ->
        SettingsGroup(header = "Available", footer = info.blockedReason ?: if (info.reinstallRequired) {
            "This version is signed with VELORA's permanent release key, which Android treats as a different app " +
                "publisher. Install it once from the download page: uninstall this version first (this clears VELORA's " +
                "local data). Every later update installs here and keeps your data."
        } else "Updates install over this version and keep your library and settings.") {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("VELORA ${info.version}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface)
                Text(listOfNotNull(AppUpdateChecker.describe(info), formatDate(info.date)).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                info.highlights.forEach {
                    Text("•  $it", Modifier.padding(top = 6.dp), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface)
                }
                (download as? DownloadState.Downloading)?.let { d -> Progress(d.fraction) }
                (download as? DownloadState.Failed)?.let { f ->
                    Text(f.message, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error)
                }
            }
            RowDivider()
            when {
                info.apkUrl == null -> SettingsRow(Icons.Rounded.OpenInBrowser, "Open Download Page", onClick = { open(info.releaseUrl) })
                download is DownloadState.Downloading -> SettingsRow(Icons.Rounded.CloudDownload,
                    "Downloading… ${((download as DownloadState.Downloading).fraction * 100).toInt()}%",
                    value = "Cancel", onClick = AppUpdateChecker::cancelDownload)
                download is DownloadState.Ready -> SettingsRow(Icons.Rounded.InstallMobile, "Install Now",
                    subtitle = "Verified: size, SHA-256, package and signer",
                    onClick = { AppUpdateChecker.installApk(context, (download as DownloadState.Ready).file) })
                else -> SettingsRow(Icons.Rounded.CloudDownload,
                    if (download is DownloadState.Failed) "Try Again" else "Download and Update",
                    subtitle = if (download is DownloadState.Failed) "Resumes where it stopped" else null,
                    onClick = { scope.launch { AppUpdateChecker.downloadApk(context) } })
            }
        }
        if (!info.notes.isNullOrBlank()) {
            SettingsGroup(header = "What's new") {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                        RichText(style = RichTextStyle.Default) { Markdown(info.notes) }
                    }
                }
            }
        }
    }

    SettingsGroup(footer = (status as? CheckState.Failed)?.message) {
        SettingsRow(Icons.Rounded.Refresh, if (status == CheckState.Checking) "Checking…" else "Check for Updates",
            subtitle = if (last > 0) "Last checked ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(last))}" else null,
            enabled = status != CheckState.Checking,
            onClick = { scope.launch { AppUpdateChecker.check(manual = true) } })
    }

    SettingsGroup(header = "Channel", footer = when (channel) {
        "beta" -> "Beta: the next release while it's nearly done. Stable releases still arrive."
        "alpha" -> "Alpha: the newest work in progress, for testers. Expect bugs."
        else -> "Stable: finished releases. Recommended."
    }) {
        Box(Modifier.padding(12.dp)) {
            SegmentedControl(listOf("Stable", "Beta", "Alpha"), AppUpdateChecker.CHANNELS.indexOf(channel).coerceAtLeast(0), { i ->
                AppUpdateChecker.setChannel(AppUpdateChecker.CHANNELS[i])
                scope.launch { AppUpdateChecker.check(manual = true) }
            }, Modifier.fillMaxWidth())
        }
    }

    SettingsGroup(header = "Automatic checks", footer = "One small request on launch and every few hours, never during Battery Saver. " +
        "Background checks wait for a network and a battery that isn't low. Nothing downloads without you.") {
        SettingsRow(Icons.Rounded.Schedule, "Check Automatically", trailing = { IosSwitch(checked = auto, onCheckedChange = AppUpdateChecker::setAutoCheck) },
            onClick = { AppUpdateChecker.setAutoCheck(!auto) })
        RowDivider()
        SettingsRow(Icons.Rounded.Wifi, "Wi-Fi Only", subtitle = "Checks and downloads wait for Wi-Fi",
            trailing = { IosSwitch(checked = wifi, onCheckedChange = AppUpdateChecker::setWifiOnly) },
            onClick = { AppUpdateChecker.setWifiOnly(!wifi) })
    }

    history?.takeIf { it.isNotEmpty() }?.let { list ->
        SettingsGroup(header = "Release history") {
            list.take(12).forEachIndexed { i, h ->
                if (i > 0) RowDivider()
                SettingsRow(Icons.Rounded.History, "VELORA ${h.version}",
                    subtitle = listOfNotNull("Build ${h.build}", h.channel.takeIf { it != "stable" }, formatDate(h.date)).joinToString(" · "),
                    value = if (h.build == BuildConfig.VERSION_CODE) "Installed" else null,
                    onClick = { open(h.releaseUrl) })
            }
        }
    }

    SettingsGroup(header = "If something goes wrong", footer = null) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                "Android asks once to allow VELORA to install apps: allow it, come back and tap Install Now again.",
                "A failed or interrupted download resumes when you tap Try Again. A file that fails its checksum is deleted.",
                "\"App not installed\" usually means a different signing key: install from the download page instead.",
                "Low on space? Free about twice the update's size and try again.",
            ).forEach { Text("•  $it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun Progress(fraction: Float) {
    Box(
        Modifier.padding(top = 10.dp).fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)),
    ) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(4.dp).clip(RoundedCornerShape(2.dp))
            .background(MaterialTheme.colorScheme.primary))
    }
}

private fun formatDate(iso: String): String? = runCatching {
    DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date.from(Instant.parse(iso)))
}.getOrNull()
