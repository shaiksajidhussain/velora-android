package com.music.bitchord.data.canvas

import com.music.bitchord.data.DebugLog as Log
import java.net.URLEncoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Spotify's Canvas through artwork.boidu.dev's public `/canvas` endpoint.
 *
 * The service is open and documented for clients — no account, no key — and finds the track on
 * its own side, so this app needs no Spotify session of its own for it. The answer is
 * `{ trackId, videoUrl }`: `videoUrl` is a direct portrait MP4 on Spotify's CDN, played from
 * here (the service never proxies video). A null `videoUrl` means the track has no canvas and an
 * `error` means no track matched; both are simply "none".
 *
 * What it sends: the song title, artist and album — catalogue text, nothing that identifies the
 * listener. The repository's own cache (misses included) keeps the calls gentle.
 *
 * Reported as [CanvasSource.SPOTIFY]: these are Spotify's own Canvas clips, so the phone player gives
 * them the same full-screen presentation (deck stepping aside when idle), and the "Spotify Canvas"
 * off switch in settings applies to them too. Unlike [SpotifyCanvas] it needs no session cookie.
 */
object BoiduCanvas {

    private const val TAG = "BoiduCanvas"
    private const val ENDPOINT = "https://artwork.boidu.dev/canvas"

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun search(title: String, artist: String, album: String?): CanvasArtwork? {
        fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
        val url = buildString {
            append(ENDPOINT).append("?s=").append(enc(title)).append("&a=").append(enc(artist))
            if (!album.isNullOrBlank()) append("&al=").append(enc(album))
        }
        val body = canvasGet(url, mapOf("User-Agent" to CANVAS_UA)) ?: return null
        val video = runCatching {
            json.parseToJsonElement(body).jsonObject["videoUrl"]?.jsonPrimitive?.contentOrNull
        }.getOrNull()?.takeIf { it.startsWith("https://") } ?: return null
        Log.d(TAG, "canvas for '$title' by '$artist'")
        // The service matched the track itself; echoing the ask lets the repository's own check pass.
        return CanvasArtwork(url = video, title = title, artist = artist, album = album, source = CanvasSource.SPOTIFY)
    }
}
