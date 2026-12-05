package com.music.bitchord

import com.music.bitchord.data.AppUpdateChecker
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** What the phone accepts from the update service's answer (velora_web /api/updates/android). */
class UpdateOfferTest {

    private val signer = "f".repeat(64)

    private fun latest(
        build: Int = 5,
        pkg: String = "com.velora.music",
        sha: String = "a".repeat(64),
        url: String = "https://github.com/x/releases/download/v1.0.1/VELORA-Android-1.0.1-5.apk",
        minSdk: Int = 26,
        size: Long = 1000,
        releaseSigner: String = signer,
    ): JsonObject = Json.parseToJsonElement(
        """{"version":"1.0.1","build":$build,"channel":"beta","date":"2026-12-05T00:00:00Z","minOS":"8.0","size":$size,
           "sha256":"$sha","downloadUrl":"$url","releaseUrl":"https://github.com/x/releases/tag/v1.0.1",
           "highlights":["Faster search"],"notes":"- Faster search",
           "android":{"packageName":"$pkg","signerSha256":"$releaseSigner","minSdk":$minSdk}}""",
    ).jsonObject

    private fun offer(l: JsonObject, installed: Int = 4, sdk: Int = 34, allowHttp: Boolean = false, required: Boolean = false) =
        AppUpdateChecker.offerFrom(l, required, installed, "com.velora.music", sdk, signer, allowHttp)

    @Test
    fun `a higher build for this package is offered with its checks`() {
        val o = offer(latest())
        assertNotNull(o)
        assertEquals(5, o!!.build)
        assertEquals("a".repeat(64), o.apkSha256)
        assertEquals(1000L, o.apkSize)
        assertEquals(listOf("Faster search"), o.highlights)
        assertFalse(o.reinstallRequired)
        assertNotNull(o.apkUrl)
    }

    @Test
    fun `the same or a lower build is never an update`() {
        assertNull(offer(latest(build = 4)))
        assertNull(offer(latest(build = 3)))
    }

    @Test
    fun `another package, a bad checksum, an empty size or plain http are refused`() {
        assertNull(offer(latest(pkg = "com.velora.music.dev")))
        assertNull(offer(latest(sha = "xyz")))
        assertNull(offer(latest(size = 0)))
        assertNull(offer(latest(url = "http://example.test/a.apk")))
        // Debug builds may use the local dev server.
        assertNotNull(offer(latest(url = "http://10.0.2.2:5173/a.apk"), allowHttp = true))
    }

    @Test
    fun `a different signing key needs a reinstall and is not downloaded in-app`() {
        val o = offer(latest(releaseSigner = "e".repeat(64)))!!
        assertTrue(o.reinstallRequired)
        assertNull(o.apkUrl)
    }

    @Test
    fun `too old an Android is explained, not downloaded`() {
        val o = offer(latest(minSdk = 35), sdk = 30)!!
        assertNotNull(o.blockedReason)
        assertNull(o.apkUrl)
    }

    @Test
    fun `required comes from the service`() {
        assertTrue(offer(latest(), required = true)!!.required)
    }

    @Test
    fun `a different or unreadable package is refused, never thrown`() {
        assertEquals(true, AppUpdateChecker.isExpectedPackage("com.velora.music", "com.velora.music"))
        assertEquals(false, AppUpdateChecker.isExpectedPackage("com.velora.music", "com.velora.music.dev"))
        assertEquals(false, AppUpdateChecker.isExpectedPackage(null, "com.velora.music"))
    }
}
