package com.music.bitchord.ui.velora

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/**
 * The listener's own photo for the My Photo background. A copy, sized for a screen, is kept in the
 * app's own storage, so it stays when the original is deleted from the gallery.
 */
object VeloraPhotoStore {
    /** Enough for a large phone, behind blur or a dimming layer. */
    private const val MAX_PIXELS = 1_800

    private fun file(context: Context) = File(context.filesDir, "backgrounds/photo.jpg")

    /** Reads the kept photo, if there is one, into [VeloraPhoto]. Call off the main thread. */
    fun load(context: Context) {
        val kept = file(context)
        if (kept.exists()) BitmapFactory.decodeFile(kept.path)?.let { VeloraPhoto.image.value = it.asImageBitmap() }
    }

    /** Keeps the picture at [uri] as the background photo. False when it can't be read or saved. Call off the main thread. */
    fun use(context: Context, uri: Uri): Boolean = runCatching {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val longest = maxOf(bounds.outWidth, bounds.outHeight)
        if (longest <= 0) return false
        // Halved while decoding, so a 50-megapixel photo is never held whole; then scaled exactly.
        var sample = 1
        while (longest / (sample * 2) >= MAX_PIXELS) sample *= 2
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return false
        val rotation = resolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
        val scale = minOf(1f, MAX_PIXELS.toFloat() / maxOf(decoded.width, decoded.height))
        val matrix = Matrix().apply { postScale(scale, scale); postRotate(rotation) }
        val upright = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        val kept = file(context)
        kept.parentFile?.mkdirs()
        val fresh = File(kept.path + ".new")
        fresh.outputStream().use { check(upright.compress(Bitmap.CompressFormat.JPEG, 85, it)) }
        check(fresh.renameTo(kept))
        VeloraPhoto.image.value = upright.asImageBitmap()
        true
    }.getOrDefault(false)
}
