package com.music.bitchord.playback

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import androidx.media3.common.util.BitmapLoader
import androidx.media3.common.util.UnstableApi
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.music.bitchord.ui.velora.LockScreenStyle
import java.util.concurrent.Executors

/**
 * Lock Screen Studio on Android (iOS: LockScreenModels.swift). The system draws the media
 * notification and the lock-screen media card; the app only supplies the artwork bitmap through
 * the MediaSession. So each look is a composed square picture in that slot: Material You colours,
 * the layout and the controls stay the system's. No lock-screen replacement, no overlay, no
 * full-screen intent.
 *
 * How a look reaches the session: the session player marks the artwork link with the look
 * ([mark]); this loader reads the mark, loads the plain cover through the usual loader, composes
 * it once on a background thread, and the session's [androidx.media3.session.CacheBitmapLoader]
 * keeps the result for that link. A new look is a new link, so it renders once; the same look
 * on the same track never renders again.
 */
object LockScreenArtwork {
    /** The side of a composed picture: sharp in the notification and on the lock screen, light in memory. */
    const val SIDE = 720
    private const val MARK = "velora-lock"

    /** The artwork link with the look written into its fragment (never sent over the network). */
    fun mark(uri: Uri, style: LockScreenStyle?): Uri {
        val plain = unmark(uri).first
        if (style == null || style == LockScreenStyle.ORIGINAL_ARTWORK) return plain
        return plain.buildUpon().encodedFragment("$MARK=${style.raw}").build()
    }

    /** The plain link and the look it was marked with, if any. */
    fun unmark(uri: Uri): Pair<Uri, LockScreenStyle?> {
        val fragment = uri.encodedFragment ?: return uri to null
        if (!fragment.startsWith("$MARK=")) return uri to null
        val style = LockScreenStyle.entries.firstOrNull { it.raw == fragment.removePrefix("$MARK=") }
        return uri.buildUpon().fragment(null).build() to style
    }

    // MARK: Composer

    fun compose(cover: Bitmap, style: LockScreenStyle, side: Int = SIDE): Bitmap? {
        if (style == LockScreenStyle.ORIGINAL_ARTWORK) return null
        val out = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val s = side.toFloat()
        val all = RectF(0f, 0f, s, s)
        val colours = dominantColours(cover)
        when (style) {
            LockScreenStyle.ORIGINAL_ARTWORK -> return null
            LockScreenStyle.FULL_SCREEN -> {
                // The wash shows through where the cover fades out at the foot.
                val tiny = Bitmap.createScaledBitmap(cover, 12, 12, true)
                c.drawBitmap(tiny, null, all, Paint(Paint.FILTER_BITMAP_FLAG))
                tiny.recycle()
                val layer = c.saveLayer(all, null)
                drawFill(c, cover, all)
                c.drawRect(all, Paint().apply {
                    shader = LinearGradient(0f, s * 0.58f, 0f, s * 0.98f, Color.BLACK, Color.TRANSPARENT, Shader.TileMode.CLAMP)
                    xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN)
                })
                c.restoreToCount(layer)
                c.drawRect(all, Paint().apply { shader = LinearGradient(0f, s * 0.5f, 0f, s, Color.TRANSPARENT, Color.argb(72, 0, 0, 0), Shader.TileMode.CLAMP) })
            }
            LockScreenStyle.CINEMATIC -> {
                c.drawColor(Color.BLACK)
                val band = s / 2.39f * 1.25f
                val bandRect = RectF(0f, (s - band) / 2, s, (s + band) / 2)
                c.save(); c.clipRect(bandRect); drawFill(c, cover, bandRect); c.restore()
                val vignette = Paint().apply {
                    shader = RadialGradient(s / 2, s / 2, s * 0.72f, intArrayOf(Color.TRANSPARENT, Color.argb(140, 0, 0, 0)), floatArrayOf(0.55f, 1f), Shader.TileMode.CLAMP)
                }
                c.drawRect(all, vignette)
            }
            LockScreenStyle.PURE_OLED -> {
                c.drawColor(Color.BLACK)
                drawCard(c, cover, s * 0.72f, s, s * 0.04f, shadow = false)
            }
            LockScreenStyle.VINYL -> {
                c.drawColor(Color.rgb(10, 10, 10))
                drawRecord(c, cover, RectF(s * 0.06f, s * 0.06f, s * 0.94f, s * 0.94f))
            }
            LockScreenStyle.GRADIENT -> {
                c.drawRect(all, Paint().apply { shader = LinearGradient(0f, 0f, s, s, colours.top, colours.bottom, Shader.TileMode.CLAMP) })
                drawCard(c, cover, s * 0.64f, s, s * 0.035f, shadow = true)
            }
            LockScreenStyle.ARTWORK_ADAPTIVE -> {
                // A wash: the cover shrunk to a few pixels and stretched back, smooth with filtering.
                val tiny = Bitmap.createScaledBitmap(cover, 12, 12, true)
                c.drawBitmap(tiny, null, all, Paint(Paint.FILTER_BITMAP_FLAG))
                tiny.recycle()
                c.drawColor(Color.argb(46, 0, 0, 0))
                drawCard(c, cover, s * 0.8f, s, s * 0.03f, shadow = true)
            }
            LockScreenStyle.MINIMAL -> {
                c.drawColor(muted(colours.average))
                drawCard(c, cover, s * 0.5f, s, s * 0.02f, shadow = false)
            }
        }
        return out
    }

    data class Colours(val top: Int, val bottom: Int, val average: Int)

    /** The cover's average, and the averages of its top and bottom halves, from an 8×8 sample. */
    fun dominantColours(cover: Bitmap): Colours {
        val n = 8
        val small = Bitmap.createScaledBitmap(cover, n, n, true)
        fun mean(rows: IntRange): Int {
            var r = 0L; var g = 0L; var b = 0L; var count = 0
            for (y in rows) for (x in 0 until n) { val p = small.getPixel(x, y); r += Color.red(p); g += Color.green(p); b += Color.blue(p); count++ }
            return Color.rgb((r / count).toInt(), (g / count).toInt(), (b / count).toInt())
        }
        val result = Colours(mean(0 until n / 2), mean(n / 2 until n), mean(0 until n))
        if (small !== cover) small.recycle()
        return result
    }

    fun muted(colour: Int): Int {
        val grey = (Color.red(colour) + Color.green(colour) + Color.blue(colour)) / 3f
        fun mix(v: Int) = ((v * 0.45f + grey * 0.55f) * 0.55f).toInt().coerceIn(0, 255)
        return Color.rgb(mix(Color.red(colour)), mix(Color.green(colour)), mix(Color.blue(colour)))
    }

    private fun drawFill(c: Canvas, image: Bitmap, rect: RectF) {
        val scale = maxOf(rect.width() / image.width, rect.height() / image.height)
        val w = image.width * scale; val h = image.height * scale
        c.drawBitmap(image, null, RectF(rect.centerX() - w / 2, rect.centerY() - h / 2, rect.centerX() + w / 2, rect.centerY() + h / 2), Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun drawCard(c: Canvas, image: Bitmap, side: Float, canvas: Float, corner: Float, shadow: Boolean) {
        val rect = RectF((canvas - side) / 2, (canvas - side) / 2, (canvas + side) / 2, (canvas + side) / 2)
        if (shadow) {
            val shade = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(128, 0, 0, 0); maskFilter = BlurMaskFilter(side * 0.08f, BlurMaskFilter.Blur.NORMAL) }
            c.drawRoundRect(RectF(rect).apply { offset(0f, side * 0.03f) }, corner, corner, shade)
        }
        c.save()
        c.clipPath(Path().apply { addRoundRect(rect, corner, corner, Path.Direction.CW) })
        drawFill(c, image, rect)
        c.restore()
    }

    private fun drawRecord(c: Canvas, cover: Bitmap, rect: RectF) {
        val cx = rect.centerX(); val cy = rect.centerY(); val radius = rect.width() / 2
        c.drawCircle(cx, cy, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(18, 18, 18) })
        val groove = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = maxOf(1f, radius * 0.004f) }
        var r = radius * 0.97f
        var lighter = false
        while (r > radius * 0.42f) {
            groove.color = if (lighter) Color.rgb(41, 41, 41) else Color.rgb(26, 26, 26)
            c.drawCircle(cx, cy, r, groove)
            r -= radius * 0.018f
            lighter = !lighter
        }
        c.save()
        c.clipPath(Path().apply { addCircle(cx, cy, radius, Path.Direction.CW) })
        c.drawRect(rect, Paint().apply {
            shader = LinearGradient(rect.left, rect.top, rect.right, rect.bottom,
                intArrayOf(Color.TRANSPARENT, Color.argb(20, 255, 255, 255), Color.TRANSPARENT), floatArrayOf(0.3f, 0.5f, 0.7f), Shader.TileMode.CLAMP)
        })
        c.restore()
        val label = radius * 0.4f
        val labelRect = RectF(cx - label, cy - label, cx + label, cy + label)
        c.save()
        c.clipPath(Path().apply { addCircle(cx, cy, label, Path.Direction.CW) })
        drawFill(c, cover, labelRect)
        c.restore()
        c.drawCircle(cx, cy, radius * 0.025f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(10, 10, 10) })
    }
}

/**
 * The session's loader: a marked link loads the plain cover through [inner] and comes back
 * composed in the look; anything else passes straight through. Composition runs on one
 * background thread (never the main one), and only when the session asks, which is when the
 * track or the look changed. Battery Saver is decided before the mark is written, so a
 * phone saving energy never gets here with a look.
 */
@UnstableApi
class StyledBitmapLoader(private val inner: BitmapLoader) : BitmapLoader {
    private val composer = MoreExecutors.listeningDecorator(Executors.newSingleThreadExecutor { r ->
        Thread(r, "velora-lock-artwork").apply { priority = Thread.MIN_PRIORITY }
    })

    override fun supportsMimeType(mimeType: String) = inner.supportsMimeType(mimeType)

    override fun decodeBitmap(data: ByteArray): ListenableFuture<Bitmap> = inner.decodeBitmap(data)

    override fun loadBitmap(uri: Uri): ListenableFuture<Bitmap> {
        val (plain, style) = LockScreenArtwork.unmark(uri)
        val loaded = inner.loadBitmap(plain)
        if (style == null) return loaded
        return Futures.transform(loaded, { cover ->
            // A look that can't be drawn keeps the plain cover rather than losing the artwork.
            runCatching { LockScreenArtwork.compose(cover!!, style) }.getOrNull() ?: cover
        }, composer)
    }
}
