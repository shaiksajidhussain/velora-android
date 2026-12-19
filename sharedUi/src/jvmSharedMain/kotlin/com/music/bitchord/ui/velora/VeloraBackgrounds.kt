package com.music.bitchord.ui.velora

import com.music.bitchord.ui.graphics.argbPixels
import com.music.bitchord.ui.graphics.imageBitmapOf
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.roundToInt
import kotlin.math.sin

// The background engine (iOS: BackgroundEngine.swift). Nothing here moves or redraws on a clock.
// Silk, Liquid Metal and Liquid are rendered once into a small bitmap per size and colours; drawn
// stretched with filtering, the bitmap is its own soft blur. The soft gradients and Artwork
// Adaptive are plain gradient brushes. An idle screen costs one bitmap draw to keep up.

/** What a background is drawn from: everything that changes its pixels, so it can be cached by value. */
@Immutable
data class BackgroundSpec(
    val background: AppBackground,
    val tuning: BackgroundTuning,
    val accent: Color,
    val canvas: Color,
    val dark: Boolean,
    /** The playing cover's accent, wash and elevated colours, for Artwork Adaptive. */
    val artwork: List<Color>? = null,
    val artworkBase: Color? = null,
    /** The listener's photo and how soft to draw it, for My Photo. */
    val photo: ImageBitmap? = if (background == AppBackground.MY_PHOTO) VeloraPhoto.image.value else null,
    val photoBlur: Float = if (background == AppBackground.MY_PHOTO) VeloraAppearance.photoBlur.value else 0f,
    /** The Liquidity setting, in twentieths: how soft the liquid pools are drawn. */
    val liquidity: Float = 0.5f,
)

/**
 * The fraction of the screen's pixels each textured layer is rendered at: the filtered upscale is
 * its blur (iOS blurs Silk by 1.2 pt, Liquid Metal by 14 pt and Liquid by 28 pt).
 */
private fun renderScale(background: AppBackground) = when (background) {
    AppBackground.SILK, AppBackground.ARTWORK_SILK -> 0.4f
    else -> 0f // Liquid Metal and Liquid: 2 pt a pixel, then a real Gaussian blur (see [blurPoints]).
}

/**
 * iOS's `.blur(radius:)` for the layers blurred here, in points, as a Gaussian sigma. Checked against
 * iOS's MetalStill rendered by SwiftUI at phone size: a real 14 pt blur gives the same soft bands. The
 * old quarter-size bitmap stretched up left hard wave edges and stair-steps instead.
 */
private fun blurPoints(background: AppBackground, liquidity: Float) = when (background) {
    AppBackground.LIQUID_METAL -> 14f
    // Half the Liquidity slider is the original 28 pt; more liquid is crisper, glossier pools.
    AppBackground.LIQUID, AppBackground.ARTWORK_LIQUID -> 52f - 48f * liquidity.coerceIn(0f, 1f)
    else -> 0f
}

/** Points per bitmap pixel for the blurred layers: the blur hides the coarseness, and it keeps the pass cheap. */
private const val BLUR_POINTS_PER_PIXEL = 2f

private val renderCache = object : LinkedHashMap<Pair<BackgroundSpec, IntSize>, ImageBitmap>(4, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Pair<BackgroundSpec, IntSize>, ImageBitmap>?) = size > 4
}

/** Renders the textured layer of [spec] (Silk, Liquid Metal, Liquid) at a quarter of [size]; cached, bounded to four. */
internal fun renderedLayer(spec: BackgroundSpec, size: IntSize, density: Float): ImageBitmap? {
    if (spec.background !in TEXTURED) return null
    if (size.width <= 0 || size.height <= 0) return null
    // The cover's colours are part of the key only for the layers drawn in them.
    val art = if (spec.background.followsArtwork) spec.artwork else null
    val key = spec.copy(tuning = BackgroundTuning(), artwork = art, artworkBase = null, canvas = Color.Transparent) to size
    renderCache[key]?.let { return it }
    val blur = blurPoints(spec.background, spec.liquidity)
    val scale = if (blur > 0f) 1f / (density * BLUR_POINTS_PER_PIXEL) else renderScale(spec.background)
    val w = (size.width * scale).roundToInt().coerceAtLeast(8)
    val h = (size.height * scale).roundToInt().coerceAtLeast(8)
    val bitmap = ImageBitmap(w, h)
    val canvas = androidx.compose.ui.graphics.Canvas(bitmap)
    // Drawn in points (the iOS shapes are designed in points), scaled down to the bitmap.
    val points = Size(size.width / density, size.height / density)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, canvas, Size(w.toFloat(), h.toFloat())) {
        scaleDraw(w / points.width) {
            val full = points
            when (spec.background) {
                AppBackground.SILK -> drawSilk(full, listOf(spec.accent, Rgb.of(0xE9D5FF).color, Rgb.of(0xFBCFE8).color), spec.dark)
                AppBackground.LIQUID_METAL -> drawMetal(full, spec.accent, spec.dark)
                AppBackground.LIQUID -> drawLiquid(full, spec.accent, spec.dark)
                AppBackground.ARTWORK_SILK -> drawSilk(full, spec.artworkColors(), spec.dark)
                AppBackground.ARTWORK_LIQUID -> drawLiquid(full, spec.artworkColors()[0], spec.dark)
                else -> Unit
            }
        }
    }
    val result = if (blur > 0f) gaussianBlurred(bitmap, sigma = blur / BLUR_POINTS_PER_PIXEL) else bitmap
    renderCache[key] = result
    return result
}

/** The layers rendered once into a bitmap: the plain ones and their artwork-coloured twins. */
private val TEXTURED = setOf(
    AppBackground.SILK, AppBackground.LIQUID_METAL, AppBackground.LIQUID, AppBackground.ARTWORK_SILK, AppBackground.ARTWORK_LIQUID,
)

/** The playing cover's accent, wash and elevated colours; the accent three times until the cover is read. */
internal fun BackgroundSpec.artworkColors(): List<Color> = artwork?.takeIf { it.isNotEmpty() } ?: listOf(accent, accent, accent)

/**
 * [bitmap] Gaussian-blurred once (three box passes each way), on premultiplied colour, with
 * transparent beyond the edges, as iOS's `.blur(radius:)` treats them: the edges soften into the
 * canvas rather than smearing. Runs once per size and colours; the result is cached.
 */
internal fun gaussianBlurred(bitmap: ImageBitmap, sigma: Float): ImageBitmap {
    val w = bitmap.width
    val h = bitmap.height
    val src = bitmap.argbPixels()
    // Premultiplied channels, as floats.
    val a = FloatArray(w * h); val r = FloatArray(w * h); val g = FloatArray(w * h); val b = FloatArray(w * h)
    for (i in src.indices) {
        val c = src[i]
        val al = (c ushr 24) / 255f
        a[i] = al; r[i] = ((c shr 16) and 0xFF) / 255f * al; g[i] = ((c shr 8) and 0xFF) / 255f * al; b[i] = (c and 0xFF) / 255f * al
    }
    // Box radii for three passes approximating a Gaussian of [sigma] (Kovesi).
    val ideal = kotlin.math.sqrt(12f * sigma * sigma / 3f + 1f)
    var lower = ideal.toInt(); if (lower % 2 == 0) lower--
    val m = ((12f * sigma * sigma - 3 * lower * lower - 12 * lower - 9) / (-4f * lower - 4)).roundToInt()
    val radii = IntArray(3) { if (it < m) (lower - 1) / 2 else (lower + 1) / 2 }
    val tmp = FloatArray(w * h)
    for (ch in arrayOf(a, r, g, b)) {
        for (rad in radii) {
            boxPass(ch, tmp, w, h, rad, horizontal = true)
            boxPass(tmp, ch, w, h, rad, horizontal = false)
        }
    }
    val out = IntArray(w * h)
    for (i in out.indices) {
        val al = a[i].coerceIn(0f, 1f)
        if (al <= 0f) continue
        fun un(v: Float) = (v / al * 255f).roundToInt().coerceIn(0, 255)
        out[i] = ((al * 255f).roundToInt() shl 24) or (un(r[i]) shl 16) or (un(g[i]) shl 8) or un(b[i])
    }
    return imageBitmapOf(out, w, h)
}

/** One box blur of radius [rad] along rows or columns; outside the bitmap counts as zero. */
private fun boxPass(src: FloatArray, dst: FloatArray, w: Int, h: Int, rad: Int, horizontal: Boolean) {
    val n = if (horizontal) w else h
    val lines = if (horizontal) h else w
    val span = 2f * rad + 1f
    for (line in 0 until lines) {
        fun at(k: Int) = if (horizontal) line * w + k else k * w + line
        var sum = 0f
        for (k in 0..minOf(rad, n - 1)) sum += src[at(k)]
        for (k in 0 until n) {
            dst[at(k)] = sum / span
            val add = k + rad + 1
            val drop = k - rad
            if (add < n) sum += src[at(add)]
            if (drop >= 0) sum -= src[at(drop)]
        }
    }
}

private inline fun DrawScope.scaleDraw(f: Float, block: DrawScope.() -> Unit) {
    drawContext.canvas.save()
    drawContext.canvas.scale(f, f)
    block()
    drawContext.canvas.restore()
}

/** The intensity over the canvas; light windows take the colour more gently so dark text stays legible. */
internal fun BackgroundSpec.layerOpacity(): Float {
    val i = if (background == AppBackground.LIQUID || background == AppBackground.ARTWORK_LIQUID) 0.06f + 0.94f * tuning.intensity else 0.25f + 0.75f * tuning.intensity
    return if (dark) i else i * 0.55f
}

/** iOS's `.brightness(x)`: adds x to each channel. */
internal fun BackgroundSpec.brightnessFilter(): ColorFilter? {
    if (!background.takesTuning || tuning.brightness == 1f) return null
    val shift = (tuning.brightness - 1f) * (if (dark) 0.22f else 0.12f) * 255f
    return ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(1f, 0f, 0f, 0f, shift, 0f, 1f, 0f, 0f, shift, 0f, 0f, 1f, 0f, shift, 0f, 0f, 0f, 1f, 0f)))
}

/** Draws [spec] to fill this scope: the canvas, then the still layer. Used by the page backdrop and the glass layer alike. */
fun DrawScope.drawVeloraBackground(spec: BackgroundSpec) {
    drawRect(
        when {
            spec.background == AppBackground.PURE_BLACK || spec.background == AppBackground.MY_PHOTO || spec.background.isGlow -> Color.Black
            spec.background.isDarkArt -> spec.background.artColors[0]
            else -> spec.canvas
        },
    )
    val alpha = spec.layerOpacity()
    val filter = spec.brightnessFilter()
    val whole = IntSize(size.width.roundToInt(), size.height.roundToInt())
    fun still(bitmap: ImageBitmap) = drawImage(bitmap, dstSize = whole, alpha = alpha, colorFilter = filter, filterQuality = FilterQuality.High)
    if (spec.background.isDarkArt) {
        if (whole.width > 0 && whole.height > 0) still(renderedDarkArt(spec.background, whole, density))
        return
    }
    if (spec.background.isGlow) {
        // Sound Index's light: one off the upper right and one off the bottom, so the colour
        // reaches the whole screen. Two plain gradients.
        val light = spec.background.glowHex?.let { Rgb.of(it).color } ?: spec.artworkColors()[0]
        fun lamp(strength: Float, x: Float, y: Float, radius: Float) = drawRect(
            Brush.radialGradient(listOf(light.copy(alpha = strength), Color.Transparent), Offset(size.width * x, size.height * y), size.width * radius),
            alpha = 0.25f + 0.75f * spec.tuning.intensity, colorFilter = filter,
        )
        lamp(0.9f, 1.05f, 0.12f, 0.95f)
        lamp(0.68f, 0.8f, 1.05f, 0.9f)
        return
    }
    spec.background.line?.let { line ->
        drawLineBackdrop(line, spec.dark, 0.4f + 0.6f * spec.tuning.intensity)
        return
    }
    when (spec.background) {
        AppBackground.THEME_CANVAS, AppBackground.PURE_BLACK -> Unit
        AppBackground.MY_PHOTO -> {
            val photo = spec.photo
            if (photo == null) drawPhotoPlaceholder()
            else if (whole.width > 0 && whole.height > 0) still(renderedPhoto(photo, spec.photoBlur, whole, density))
        }
        AppBackground.SILK, AppBackground.LIQUID_METAL, AppBackground.LIQUID, AppBackground.ARTWORK_SILK, AppBackground.ARTWORK_LIQUID -> {
            // The cover's deep colour under its silk or pools, as Artwork Adaptive lays it.
            if (spec.background.followsArtwork && spec.dark && spec.artworkBase != null) drawRect(spec.artworkBase, alpha = alpha)
            val bitmap = renderedLayer(spec, IntSize(size.width.roundToInt(), size.height.roundToInt()), density) ?: return
            drawImage(
                bitmap, srcOffset = IntOffset.Zero, srcSize = IntSize(bitmap.width, bitmap.height),
                dstOffset = IntOffset.Zero, dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                alpha = alpha, colorFilter = filter, filterQuality = FilterQuality.High,
            )
        }
        AppBackground.SOFT_BLUSH, AppBackground.SOFT_LAVENDER, AppBackground.SOFT_MINT, AppBackground.SOFT_SKY -> {
            val c = softColors(spec.background, spec.dark)
            drawRect(Brush.linearGradient(c, Offset.Zero, Offset(size.width, size.height)), alpha = alpha, colorFilter = filter)
            drawRect(
                Brush.radialGradient(listOf(c[2].copy(alpha = 0.9f), Color.Transparent), Offset(size.width * 0.8f, size.height * 0.2f), 360f * density),
                alpha = alpha, colorFilter = filter,
            )
        }
        AppBackground.ARTWORK_ADAPTIVE -> {
            val c = spec.artworkColors()
            if (spec.dark && spec.artworkBase != null) drawRect(spec.artworkBase, alpha = alpha)
            fun pool(color: Color, a: Float, x: Float, y: Float, r: Float) = drawRect(
                Brush.radialGradient(listOf(color.copy(alpha = a), Color.Transparent), Offset(size.width * x, size.height * y), r * density),
                alpha = alpha, colorFilter = filter,
            )
            pool(c[0], 0.55f, 0.15f, 0.1f, 420f)
            pool(c[1 % c.size], 0.45f, 0.9f, 0.45f, 380f)
            pool(c[2 % c.size], 0.4f, 0.35f, 0.95f, 360f)
        }
        // The dark art, drawn above.
        else -> Unit
    }
}

/** The soft gradients' three pastels; deepened over a dark canvas so light text stays legible. */
internal fun softColors(background: AppBackground, dark: Boolean): List<Color> {
    val hex = when (background) {
        AppBackground.SOFT_BLUSH -> listOf(0xFFD6C9L, 0xFBC4D4L, 0xFFE9D6L)
        AppBackground.SOFT_LAVENDER -> listOf(0xDCD3FFL, 0xC9D4FFL, 0xF1DDFFL)
        AppBackground.SOFT_MINT -> listOf(0xC8F2E0L, 0xBFE9F0L, 0xE6F9D8L)
        else -> listOf(0xC9E4FFL, 0xFAD4E4L, 0xE1E8FFL)
    }
    return hex.map { if (dark) Rgb.of(it).scaled(0.3).color else Rgb.of(it).color }
}

// MARK: - The still layers (drawn once, at the render scale)

private fun DrawScope.drawSilk(size: Size, colors: List<Color>, dark: Boolean) {
    val threads = 46
    for (i in 0 until threads) {
        val f = i.toFloat() / threads
        val path = Path()
        val y0 = size.height * (0.15f + f * 0.7f)
        path.moveTo(-10f, y0)
        var x = -10f
        while (x <= size.width + 10) {
            val fold = sin(x / 120 + 3.6f + f * 3.2f) * 60 + sin(x / 53 - 5.4f + f * 6) * 14
            path.lineTo(x, y0 + fold * (0.6f + f))
            x += 7f
        }
        val sheen = 0.5f + 0.5f * sin(f * 9 - 10)
        drawPath(path, colors[i % colors.size].copy(alpha = (if (dark) 0.08f else 0.12f) + 0.22f * sheen), style = Stroke(width = 2.4f))
    }
}

private fun DrawScope.drawMetal(size: Size, tint: Color, dark: Boolean) {
    val steel = if (dark) listOf(0.06f, 0.55f, 0.12f, 0.85f, 0.08f) else listOf(0.72f, 0.98f, 0.6f, 1f, 0.7f)
    // Sized in points explicitly: a bare drawRect fills the bitmap's pixel size, which under the
    // points-to-pixels scale covered only the top-left part of the layer.
    drawRect(Brush.linearGradient(steel.map { Color(it, it, it) }, Offset(0f, size.height * 0.25f), Offset(size.width, size.height * 0.8f)), size = size)
    for (band in 0 until 7) {
        val path = Path()
        val base = size.height * (band + 0.5f) / 7
        val phase = band * 1.7f + 4
        path.moveTo(-20f, base)
        var x = -20f
        while (x <= size.width + 20) {
            path.lineTo(x, base + sin(x / 90 + phase) * 34 + sin(x / 37 - phase * 1.3f) * 9)
            x += 8f
        }
        val light = Color.White.copy(alpha = if (dark) 0.22f else 0.6f)
        val shade = Color.Black.copy(alpha = if (dark) 0.5f else 0.12f)
        drawPath(path, if (band % 2 == 0) light else shade, style = Stroke(width = 26f, cap = StrokeCap.Round))
    }
    drawRect(Brush.radialGradient(listOf(tint.copy(alpha = 0.28f), Color.Transparent), Offset(size.width * 0.7f, size.height * 0.3f), size.width), size = size)
}

private fun DrawScope.drawLiquid(size: Size, tint: Color, dark: Boolean) {
    val w = size.width
    val h = size.height
    val hues = listOf(tint, tint.hueShifted(0.05f), tint.hueShifted(-0.06f))
    val pools = listOf(
        floatArrayOf(0.2f, 0.18f, 0.62f, 0f), floatArrayOf(0.85f, 0.32f, 0.55f, 1f), floatArrayOf(0.35f, 0.62f, 0.7f, 2f),
        floatArrayOf(0.9f, 0.82f, 0.6f, 0f), floatArrayOf(0.1f, 0.95f, 0.5f, 1f),
    )
    for (p in pools) {
        val c = Offset(w * p[0], h * p[1])
        val radius = w * p[2]
        val hue = hues[p[3].toInt()]
        drawOval(
            Brush.radialGradient(listOf(hue.copy(alpha = if (dark) 0.85f else 0.6f), hue.copy(alpha = 0f)), c, radius),
            topLeft = Offset(c.x - radius, c.y - radius * 0.8f), size = Size(radius * 2, radius * 1.6f),
        )
        val gloss = Offset(c.x - radius * 0.3f, c.y - radius * 0.3f)
        drawOval(
            Brush.radialGradient(listOf(Color.White.copy(alpha = if (dark) 0.22f else 0.45f), Color.Transparent), gloss, radius * 0.22f),
            topLeft = Offset(gloss.x - radius * 0.22f, gloss.y - radius * 0.14f), size = Size(radius * 0.44f, radius * 0.28f),
        )
    }
}

/** The same colour with its hue turned by [amount] (a fraction of the colour wheel). */
internal fun Color.hueShifted(amount: Float): Color {
    val hsv = FloatArray(3)
    rgbToHsv(toArgb(), hsv)
    hsv[0] = ((hsv[0] / 360f + amount + 1f) % 1f) * 360f
    return hsvToColor(hsv, alpha)
}

private fun rgbToHsv(argb: Int, out: FloatArray) {
    val r = ((argb shr 16) and 0xFF) / 255f
    val g = ((argb shr 8) and 0xFF) / 255f
    val b = (argb and 0xFF) / 255f
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val d = max - min
    val h = when {
        d == 0f -> 0f
        max == r -> 60f * (((g - b) / d) % 6f)
        max == g -> 60f * ((b - r) / d + 2f)
        else -> 60f * ((r - g) / d + 4f)
    }
    out[0] = if (h < 0) h + 360f else h
    out[1] = if (max == 0f) 0f else d / max
    out[2] = max
}

private fun hsvToColor(hsv: FloatArray, alpha: Float): Color {
    val (h, s, v) = Triple(hsv[0], hsv[1], hsv[2])
    val c = v * s
    val x = c * (1 - kotlin.math.abs((h / 60f) % 2 - 1))
    val m = v - c
    val (r, g, b) = when {
        h < 60 -> Triple(c, x, 0f)
        h < 120 -> Triple(x, c, 0f)
        h < 180 -> Triple(0f, c, x)
        h < 240 -> Triple(0f, x, c)
        h < 300 -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(r + m, g + m, b + m, alpha)
}

/** One background at any size: gallery tiles and previews. */
@Composable
fun BackgroundPreview(spec: BackgroundSpec, modifier: Modifier = Modifier) {
    val s = remember(spec) { spec }
    Canvas(modifier) { drawVeloraBackground(s) }
}
