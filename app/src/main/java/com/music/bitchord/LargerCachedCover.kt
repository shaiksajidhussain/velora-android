package com.music.bitchord

import coil3.ImageLoader
import coil3.Uri
import coil3.decode.DataSource
import coil3.decode.ImageSource
import coil3.fetch.Fetcher
import coil3.fetch.SourceFetchResult
import coil3.request.Options
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.HEADER_ART_PX
import com.music.bitchord.data.model.NOTIFICATION_ART_PX
import com.music.bitchord.data.model.PLAYER_ART_PX
import com.music.bitchord.data.model.artworkAt
import okio.FileSystem

/**
 * Home's layouts draw one cover at different sizes, and each size is its own address. When a larger
 * one is already on disk it is shown instead of downloading again.
 *
 * A fetcher, so the disk is only read off the main thread; answering null hands the request on to
 * the fetchers after it.
 */
class LargerCachedCover : Fetcher.Factory<Uri> {

    private val sizeHint = Regex("""w(\d+)-h\d+|=s(\d+)""")

    override fun create(data: Uri, options: Options, imageLoader: ImageLoader): Fetcher? {
        val url = data.toString()
        val hint = sizeHint.find(url) ?: return null
        val wanted = hint.groupValues.drop(1).firstOrNull { it.isNotEmpty() }?.toIntOrNull() ?: return null
        return Fetcher {
            val cache = imageLoader.diskCache ?: return@Fetcher null
            if (cache.openSnapshot(url)?.use { true } == true) return@Fetcher null
            listOf(CARD_ART_PX, NOTIFICATION_ART_PX, HEADER_ART_PX, PLAYER_ART_PX)
                .filter { it > wanted }
                .mapNotNull { url.artworkAt(it) }
                .firstNotNullOfOrNull { larger ->
                    cache.openSnapshot(larger)?.let { snapshot ->
                        SourceFetchResult(
                            source = ImageSource(snapshot.data, FileSystem.SYSTEM, larger, snapshot),
                            mimeType = null,
                            dataSource = DataSource.DISK,
                        )
                    }
                }
        }
    }
}
