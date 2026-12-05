package com.music.bitchord.ui.velora

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Shader
import androidx.core.graphics.PathParser
import coil3.ImageLoader
import coil3.Uri
import coil3.asImage
import coil3.decode.DataSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.ImageFetchResult
import coil3.request.Options
import com.music.bitchord.ui.screens.LikedTile

/**
 * Draws the Liked Songs box (iOS: LikedTileArt) for [LikedTile.ARTWORK]: a white thumbs-up on a
 * violet-to-rose gradient. Every card that shows a cover goes through the image loader, so the box
 * appears in every Home layout without each one knowing about it.
 */
class LikedTileFetcher : Fetcher {
    override suspend fun fetch(): FetchResult {
        val side = 512
        val bitmap = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, side.toFloat(), side.toFloat(), 0xFF5C38F2.toInt(), 0xFFED4599.toInt(), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, side.toFloat(), side.toFloat(), fill)
        // Material's thumb-up glyph, on a 24-unit grid, scaled to a third of the box and centred.
        val path = PathParser.createPathFromPathData(THUMB_UP)
        val scale = side * 0.36f / 24f
        path.transform(Matrix().apply { setScale(scale, scale); postTranslate((side - 24f * scale) / 2f, (side - 24f * scale) / 2f) })
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        return ImageFetchResult(image = bitmap.asImage(), isSampled = false, dataSource = DataSource.MEMORY)
    }

    class Factory : Fetcher.Factory<Uri> {
        override fun create(data: Uri, options: Options, imageLoader: ImageLoader): Fetcher? =
            if (data.toString() == LikedTile.ARTWORK) LikedTileFetcher() else null
    }

    private companion object {
        const val THUMB_UP = "M1,21h4V9H1v12zM23,10c0,-1.1 -0.9,-2 -2,-2h-6.31l0.95,-4.57 0.03,-0.32c0,-0.41 -0.17,-0.79 -0.44,-1.06L14.17,1 7.59,7.59C7.22,7.95 7,8.45 7,9v10c0,1.1 0.9,2 2,2h9c0.83,0 1.54,-0.5 1.84,-1.22l3.02,-7.05c0.09,-0.23 0.14,-0.47 0.14,-0.73v-2z"
    }
}
