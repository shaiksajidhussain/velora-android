package com.music.bitchord.ui.velora

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// The dark backgrounds (iOS: GlassBackgrounds.swift) and the listener's own photo (iOS:
// PhotoBackground.swift). Still, like every background: each is drawn once for its size into a
// bitmap. The colours, shapes and "random" numbers are the iOS ones, so both apps show the same picture.

/** One of the pictures in this file: dark by design, drawn over its own base colour rather than the theme's canvas. */
val AppBackground.isDarkArt: Boolean get() = artHex.isNotEmpty()

/** The base colour, then the colours laid over it. Empty for every other background. */
private val AppBackground.artHex: List<Long>
    get() = when (this) {
        AppBackground.VIOLET_HAZE -> listOf(0x1E1836, 0x2C4C7E, 0x8A3FAE, 0xA85A88, 0x4A3896)
        AppBackground.TWILIGHT_BLUR -> listOf(0x2E3266, 0x6577D6, 0x8E56A0, 0x4660C4, 0xA0648C)
        AppBackground.LIQUID_VIOLET -> listOf(0x140A26, 0x7C3AED, 0xC026D3, 0x4F46E5)
        AppBackground.LIQUID_OCEAN -> listOf(0x04111F, 0x0EA5E9, 0x14B8A6, 0x2563EB)
        AppBackground.LIQUID_SUNSET -> listOf(0x1C0A14, 0xF97316, 0xDB2777, 0x7C3AED)
        AppBackground.MIDNIGHT -> listOf(0x060914, 0x17265E, 0x3B5BDB)
        AppBackground.DEEP_PURPLE -> listOf(0x0D0618, 0x3C1766, 0x9D4EDD)
        AppBackground.SUNSET -> listOf(0x170B26, 0x6B234A, 0xC2562E)
        AppBackground.FOREST -> listOf(0x040D08, 0x123D2A, 0x2F9E6B)
        AppBackground.STARFIELD -> listOf(0x05060F, 0x1B1F4A, 0x4C2A6E)
        AppBackground.WAVES -> listOf(0x0A0D22, 0x2742A8, 0x6D3FC4, 0x2A8FB8)
        AppBackground.GRAIN -> listOf(0x121016, 0x3A2F4D, 0x5B4A5E)
        AppBackground.BOKEH -> listOf(0x100B1E, 0xF472B6, 0x818CF8, 0xFBBF24, 0x22D3EE)
        AppBackground.CONTOUR -> listOf(0x061417, 0x2DD4BF, 0x38BDF8)
        AppBackground.RETRO_GRID -> listOf(0x0E0620, 0xFF8A3D, 0xFF2E93, 0x7C4DFF)
        AppBackground.VINYL_RINGS -> listOf(0x0B0B10, 0xC084FC, 0x60A5FA)
        AppBackground.CONSTELLATION -> listOf(0x070A18, 0x93C5FD, 0x6D28D9)
        AppBackground.SAKURA -> listOf(0x1E0E1C, 0xFBB6CE, 0xF472B6, 0x6B2150)
        AppBackground.HONEYCOMB -> listOf(0x120D06, 0xF59E0B, 0x92400E)
        AppBackground.RAIN -> listOf(0x07111C, 0x7DB9E8, 0x1E3A5F)
        else -> emptyList<Int>()
    }.map { it.toLong() }

internal val AppBackground.artColors: List<Color> get() = artHex.map { Rgb.of(it).color }

/** The listener's own photo, loaded by the phone app from the copy it keeps. */
object VeloraPhoto {
    val image = MutableStateFlow<ImageBitmap?>(null)
}

/** Recently drawn pictures, bounded by their total pixels: the gallery shows many small ones at once. */
private object ArtCache {
    private const val MAX_PIXELS = 6_000_000
    private val map = LinkedHashMap<Any, ImageBitmap>(16, 0.75f, true)
    private var pixels = 0

    @Synchronized
    fun get(key: Any, make: () -> ImageBitmap): ImageBitmap {
        map[key]?.let { return it }
        val made = make()
        map[key] = made
        pixels += made.width * made.height
        val eldest = map.entries.iterator()
        while (pixels > MAX_PIXELS && map.size > 1) {
            val e = eldest.next()
            pixels -= e.value.width * e.value.height
            eldest.remove()
        }
        return made
    }
}

/** A bitmap of [points] at [ppp] pixels a point, drawn into in points. */
private fun layer(points: Size, ppp: Float, draw: DrawScope.() -> Unit): ImageBitmap {
    val w = ceil(points.width * ppp).toInt().coerceAtLeast(1)
    val h = ceil(points.height * ppp).toInt().coerceAtLeast(1)
    val bitmap = ImageBitmap(w, h)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bitmap), Size(w.toFloat(), h.toFloat())) {
        // Scaled to the whole pixels, or the rounded-up last row and column are left undrawn.
        withTransform({ scale(w / points.width, h / points.height, Offset.Zero) }) { draw() }
    }
    return bitmap
}

/** A layer blurred by [sigma] points. Drawn coarse: the blur hides it and keeps the pass cheap. */
private fun blurredLayer(points: Size, sigma: Float, draw: DrawScope.() -> Unit): ImageBitmap {
    val ppp = (4f / sigma).coerceIn(0.2f, 1f)
    return gaussianBlurred(layer(points, ppp, draw), sigma * ppp)
}

private fun DrawScope.place(bitmap: ImageBitmap, points: Size, alpha: Float = 1f) = drawImage(
    bitmap, dstSize = IntSize(points.width.roundToInt(), points.height.roundToInt()), alpha = alpha, filterQuality = FilterQuality.High,
)

/** The picture for [background] over a transparent ground, for a screen area of [size] pixels. */
internal fun renderedDarkArt(background: AppBackground, size: IntSize, density: Float): ImageBitmap =
    ArtCache.get(background to size) {
        val points = Size(size.width / density, size.height / density)
        val colors = background.artColors.drop(1)
        layer(points, min(density, 2f)) { darkArt(background, colors, points) }
    }

private fun DrawScope.darkArt(background: AppBackground, colors: List<Color>, s: Size) {
    when (background) {
        AppBackground.VIOLET_HAZE, AppBackground.TWILIGHT_BLUR -> place(blurredLayer(s, s.width * 0.14f) { haze(colors, s) }, s)
        AppBackground.LIQUID_VIOLET, AppBackground.LIQUID_OCEAN, AppBackground.LIQUID_SUNSET -> {
            // The glow the pools cast, then the pools.
            place(blurredLayer(s, s.width * 0.12f) { pools(colors, s, rim = false) }, s, alpha = 0.8f)
            place(layer(s, min(density * 2f, 2f)) { pools(colors, s, rim = true) }, s, alpha = 0.75f)
        }
        AppBackground.STARFIELD -> stars(colors, s)
        AppBackground.WAVES -> waves(colors, s)
        AppBackground.GRAIN -> grain(colors, s)
        AppBackground.BOKEH -> {
            place(blurredLayer(s, s.width * 0.035f) { discs(colors, s, 3, 14, 0.07, 0.2, 0.4f) }, s)
            discs(colors, s, 19, 22, 0.02, 0.08, 0.38f)
        }
        AppBackground.CONTOUR -> contour(colors, s)
        AppBackground.RETRO_GRID -> retroGrid(colors, s)
        AppBackground.VINYL_RINGS -> vinylRings(colors, s)
        AppBackground.CONSTELLATION -> constellation(colors, s)
        AppBackground.SAKURA -> sakura(colors, s)
        AppBackground.HONEYCOMB -> honeycomb(colors, s)
        AppBackground.RAIN -> rain(colors, s)
        else -> deepGradient(background.artColors[0], colors[0], colors[1], s)
    }
}

/** Frosted glass over colour: big soft shapes, blurred until only their light is left. */
private fun DrawScope.haze(colors: List<Color>, s: Size) {
    // Centre and radii as fractions of the width and height, then the colour.
    val shapes = listOf(
        floatArrayOf(0.25f, 0.04f, 0.65f, 0.16f, 0f), floatArrayOf(0.78f, 0.2f, 0.4f, 0.2f, 1f), floatArrayOf(0.12f, 0.4f, 0.38f, 0.2f, 3f),
        floatArrayOf(0.58f, 0.46f, 0.24f, 0.24f, 2f), floatArrayOf(0.92f, 0.66f, 0.5f, 0.18f, 0f), floatArrayOf(0.3f, 0.8f, 0.55f, 0.2f, 1f),
        floatArrayOf(0.8f, 0.96f, 0.45f, 0.14f, 2f),
    )
    for ((x, y, rx, ry, color) in shapes) {
        drawOval(
            colors[color.toInt() % colors.size].copy(alpha = 0.85f),
            topLeft = Offset(s.width * (x - rx), s.height * (y - ry)), size = Size(s.width * rx * 2, s.height * ry * 2),
        )
    }
}

/** Liquid: pools with clear edges, lit from above, with a bright rim like wet glass. */
private fun DrawScope.pools(colors: List<Color>, s: Size, rim: Boolean) {
    val w = s.width
    val h = s.height
    // Centre (fractions of the size), radius (fraction of the width), turn, colour.
    val pools = listOf(
        floatArrayOf(0.92f, 0.1f, 0.46f, 0.4f, 0f), floatArrayOf(0.02f, 0.38f, 0.4f, 2.1f, 1f),
        floatArrayOf(0.86f, 0.66f, 0.36f, 3.9f, 2f), floatArrayOf(0.2f, 0.94f, 0.52f, 5.2f, 0f),
    )
    for ((x, y, r, turn, color) in pools) {
        val centre = Offset(w * x, h * y)
        val radius = w * r
        // A circle pushed out of round by two waves.
        val path = wobbled(centre, radius, 72) { a -> 1 + 0.16 * sin(a * 2 + turn) + 0.08 * sin(a * 3 - turn * 1.7) }
        val tint = colors[color.toInt() % colors.size]
        val start = Offset(centre.x - radius, centre.y - radius)
        val end = Offset(centre.x + radius, centre.y + radius)
        drawPath(path, Brush.linearGradient(listOf(tint, tint.copy(alpha = 0.55f), tint.copy(alpha = 0.15f)), start, end))
        if (!rim) continue
        drawPath(
            path,
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0f), Color.White.copy(alpha = 0.2f)), start, end),
            style = Stroke(width = maxOf(1f, w * 0.005f)),
        )
    }
}

/** A closed ring of [steps] points around [centre], its radius scaled by [k] at each angle. */
private inline fun wobbled(centre: Offset, radius: Float, steps: Int, k: (Double) -> Double): Path {
    val path = Path()
    for (step in 0..steps) {
        val a = step.toDouble() / steps * 2 * PI
        val reach = radius * k(a)
        val x = (centre.x + cos(a) * reach).toFloat()
        val y = (centre.y + sin(a) * reach).toFloat()
        if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

/** A deep two-tone fall with one glow high on the right. */
private fun DrawScope.deepGradient(base: Color, mid: Color, light: Color, s: Size) {
    drawRect(Brush.linearGradient(listOf(mid, base, base, mid.copy(alpha = 0.7f)), Offset.Zero, Offset(s.width, s.height)), size = s)
    glow(s, light.copy(alpha = 0.55f), 0.88f, 0.1f, 1.1f)
    glow(s, light.copy(alpha = 0.28f), 0.05f, 0.82f, 0.9f)
}

/** A soft light of one colour, filling the area from a centre given as fractions of it. */
private fun DrawScope.glow(s: Size, color: Color, x: Float, y: Float, reach: Float) = drawRect(
    Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), Offset(s.width * x, s.height * y), s.width * reach), size = s,
)

private fun DrawScope.halo(centre: Offset, radius: Float, color: Color) =
    drawCircle(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), centre, radius), radius, centre)

/** The same "random" numbers every time, so a pattern doesn't change between two drawings. */
private class Scatter(private var state: Long) {
    fun next(): Double {
        state = state * 6_364_136_223_846_793_005L + 1_442_695_040_888_963_407L
        return (state ushr 33).toDouble() / (1L shl 31)
    }
    fun nextF(): Float = next().toFloat()
}

private fun DrawScope.stars(colors: List<Color>, s: Size) {
    glow(s, colors[0].copy(alpha = 0.75f), 0.8f, 0.18f, 0.9f)
    glow(s, colors[1 % colors.size].copy(alpha = 0.75f), 0.15f, 0.7f, 0.9f)
    val random = Scatter(7)
    val count = min(260, (s.width * s.height / 1_300).toInt())
    for (i in 0 until count) {
        val point = Offset(random.nextF() * s.width, random.nextF() * s.height)
        val radius = (0.4 + random.next().pow(3) * 1.5).toFloat()
        val alpha = 0.25f + random.nextF() * 0.65f
        drawCircle(Color.White.copy(alpha = alpha), radius, point)
        // A few bright ones carry a halo.
        if (i % 37 == 0) halo(point, 7f, Color.White.copy(alpha = 0.35f))
    }
}

private fun DrawScope.waves(colors: List<Color>, s: Size) {
    val w = s.width
    val h = s.height
    for (band in 0 until 6) {
        val base = h * (0.3f + 0.13f * band)
        val path = Path()
        path.moveTo(0f, h)
        for (step in 0..60) {
            val y = base + (sin(step / 60.0 * 2 * PI * 1.2 + band * 1.4) * h * 0.04).toFloat()
            path.lineTo(w * step / 60f, y)
        }
        path.lineTo(w, h)
        path.close()
        val tint = colors[band % colors.size]
        drawPath(path, Brush.linearGradient(listOf(tint.copy(alpha = 0.42f), tint.copy(alpha = 0.05f)), Offset(0f, base - h * 0.04f), Offset(0f, base + h * 0.3f)))
        drawPath(path, Color.White.copy(alpha = 0.12f), style = Stroke(width = 0.8f))
    }
}

private fun DrawScope.grain(colors: List<Color>, s: Size) {
    drawRect(Brush.linearGradient(listOf(colors[0], colors[0].copy(alpha = 0f), colors[1].copy(alpha = 0.7f)), Offset.Zero, Offset(s.width, s.height)), size = s)
    val random = Scatter(11)
    // Two paths, one fill each: thousands of separate fills would be slow to draw.
    val light = Path()
    val shade = Path()
    for (i in 0 until min(9_000, (s.width * s.height / 36).toInt())) {
        val x = random.nextF() * s.width
        val y = random.nextF() * s.height
        (if (i % 2 == 0) light else shade).addRect(Rect(x, y, x + 1.1f, y + 1.1f))
    }
    drawPath(light, Color.White.copy(alpha = 0.16f))
    drawPath(shade, Color.Black.copy(alpha = 0.35f))
}

/** Out-of-focus lights: discs of different sizes. */
private fun DrawScope.discs(colors: List<Color>, s: Size, seed: Long, count: Int, smallest: Double, largest: Double, alpha: Float) {
    val random = Scatter(seed)
    for (i in 0 until count) {
        val centre = Offset(random.nextF() * s.width, random.nextF() * s.height)
        val r = (s.width * (smallest + random.next() * (largest - smallest))).toFloat()
        val tint = colors[i % colors.size]
        drawCircle(tint.copy(alpha = alpha * (0.4f + random.nextF() * 0.6f)), r, centre)
        drawCircle(tint.copy(alpha = alpha), r, centre, style = Stroke(width = 1f))
    }
}

/** Map contours: rings around two hills, pushed out of round. */
private fun DrawScope.contour(colors: List<Color>, s: Size) {
    glow(s, colors[0].copy(alpha = 0.22f), 0.85f, 0.2f, 0.9f)
    glow(s, colors[1].copy(alpha = 0.18f), 0.1f, 0.8f, 0.9f)
    listOf(Offset(s.width * 0.88f, s.height * 0.18f), Offset(s.width * 0.08f, s.height * 0.78f)).forEachIndexed { hill, centre ->
        for (ring in 1..16) {
            val path = wobbled(centre, s.width * 0.07f * ring, 90) { a -> 1 + 0.14 * sin(a * 3 + ring * 0.35 + hill * 2) + 0.06 * sin(a * 5 - ring * 0.5) }
            drawPath(path, colors[hill % colors.size].copy(alpha = maxOf(0.05f, 0.4f - ring * 0.02f)), style = Stroke(width = 1f))
        }
    }
}

/** A striped sun on the horizon and a grid running up to it. Kept low and dim under the text. */
private fun DrawScope.retroGrid(colors: List<Color>, s: Size) {
    val w = s.width
    val h = s.height
    val horizon = h * 0.64f
    glow(s, colors[2].copy(alpha = 0.3f), 0.5f, 0.64f, 1f)
    // The upper half only, cut by gaps that widen toward the horizon.
    val bands = Path()
    val radius = w * 0.34f
    var y = horizon - radius
    var gap = 1f
    while (y < horizon) {
        val height = maxOf(3f, radius * 0.13f - gap)
        bands.addRect(Rect(0f, y, w, y + height))
        y += height + gap
        gap += 1.1f
    }
    clipPath(bands) {
        drawCircle(
            Brush.linearGradient(listOf(colors[0].copy(alpha = 0.45f), colors[1].copy(alpha = 0.35f)), Offset(0f, horizon - radius), Offset(0f, horizon)),
            radius, Offset(w / 2, horizon),
        )
    }
    drawRect(Color.Black.copy(alpha = 0.45f), Offset(0f, horizon), Size(w, h - horizon))
    val grid = Path()
    for (i in -9..9) {
        grid.moveTo(w / 2 + i * w * 0.035f, horizon)
        grid.lineTo(w / 2 + i * w * 0.28f, h)
    }
    for (i in 0..10) {
        val line = horizon + (h - horizon) * (i / 10f).pow(2)
        grid.moveTo(0f, line)
        grid.lineTo(w, line)
    }
    drawPath(grid, colors[1].copy(alpha = 0.5f), style = Stroke(width = 1f))
}

/** A record's grooves, centred off the corner, with two bands of reflected light. */
private fun DrawScope.vinylRings(colors: List<Color>, s: Size) {
    val w = s.width
    val centre = Offset(w * 0.95f, s.height * 0.24f)
    glow(s, colors[0].copy(alpha = 0.3f), 0.95f, 0.24f, 1f)
    glow(s, colors[1].copy(alpha = 0.2f), 0.1f, 0.85f, 0.9f)
    var radius = w * 0.12f
    var i = 0
    while (radius < maxOf(w, s.height) * 1.15f) {
        val strong = i % 6 == 0
        drawCircle(Color.White.copy(alpha = if (strong) 0.16f else 0.06f), radius, centre, style = Stroke(width = if (strong) 1.4f else 0.8f))
        radius += maxOf(4f, w * 0.022f)
        i++
    }
    drawCircle(colors[0].copy(alpha = 0.55f), w * 0.1f, centre)
}

private fun DrawScope.constellation(colors: List<Color>, s: Size) {
    glow(s, colors[1].copy(alpha = 0.4f), 0.2f, 0.15f, 1f)
    glow(s, colors[0].copy(alpha = 0.14f), 0.9f, 0.75f, 0.9f)
    val random = Scatter(23)
    // One star in each cell of a loose grid, so none bunch up.
    val columns = 5
    val rows = maxOf(1, (s.height / (s.width / columns)).toInt())
    val stars = ArrayList<Offset>()
    for (row in 0 until rows) {
        for (column in 0 until columns) {
            val x = ((column + random.next()) * s.width / columns).toFloat()
            val y = ((row + random.next()) * s.height / rows).toFloat()
            stars.add(Offset(x, y))
        }
    }
    val reach = s.width / columns * 1.25f
    val lines = Path()
    for (i in stars.indices) {
        for (j in i + 1 until stars.size) {
            val a = stars[i]
            val b = stars[j]
            if (hypot(a.x - b.x, a.y - b.y) < reach) {
                lines.moveTo(a.x, a.y)
                lines.lineTo(b.x, b.y)
            }
        }
    }
    drawPath(lines, colors[0].copy(alpha = 0.17f), style = Stroke(width = 0.8f))
    for (star in stars) {
        val r = 0.8f + random.nextF() * 1.6f
        halo(star, r * 3.5f, colors[0].copy(alpha = 0.45f))
        drawCircle(Color.White.copy(alpha = 0.85f), r, star)
    }
}

private fun DrawScope.sakura(colors: List<Color>, s: Size) {
    glow(s, colors[2].copy(alpha = 0.75f), 0.85f, 0.1f, 1.1f)
    glow(s, colors[1].copy(alpha = 0.2f), 0.1f, 0.9f, 0.8f)
    val random = Scatter(41)
    for (i in 0 until 34) {
        val x = random.nextF() * s.width
        val y = random.nextF() * s.height
        val l = s.width * (0.025f + random.nextF() * 0.045f)
        // A petal: two curves from the stem to a notched tip.
        val petal = Path()
        petal.moveTo(0f, l)
        petal.cubicTo(-l, l * 0.4f, -l * 0.8f, -l * 0.8f, -l * 0.2f, -l)
        petal.lineTo(0f, -l * 0.7f)
        petal.lineTo(l * 0.2f, -l)
        petal.cubicTo(l * 0.8f, -l * 0.8f, l, l * 0.4f, 0f, l)
        val turn = (random.next() * 360).toFloat()
        val alpha = 0.22f + random.nextF() * 0.45f
        withTransform({ translate(x, y); rotate(turn, Offset.Zero) }) { drawPath(petal, colors[i % 2].copy(alpha = alpha)) }
    }
}

private fun DrawScope.honeycomb(colors: List<Color>, s: Size) {
    glow(s, colors[1].copy(alpha = 0.6f), 0.85f, 0.15f, 1.1f)
    val radius = s.width / 11
    val step = radius * sqrt(3f)
    val random = Scatter(5)
    var row = 0
    var y = 0f
    while (y < s.height + radius) {
        var x = if (row % 2 == 0) 0f else step / 2
        while (x < s.width + radius) {
            val cell = Path()
            for (corner in 0 until 6) {
                val a = corner / 6.0 * 2 * PI + PI / 6
                val px = x + (cos(a) * (radius - 2)).toFloat()
                val py = y + (sin(a) * (radius - 2)).toFloat()
                if (corner == 0) cell.moveTo(px, py) else cell.lineTo(px, py)
            }
            cell.close()
            // A few cells are filled, as if lit.
            if (random.next() > 0.9) drawPath(cell, colors[0].copy(alpha = 0.16f))
            drawPath(cell, colors[0].copy(alpha = 0.17f), style = Stroke(width = 1f))
            x += step
        }
        y += radius * 1.5f
        row++
    }
}

private fun DrawScope.rain(colors: List<Color>, s: Size) {
    glow(s, colors[1].copy(alpha = 0.9f), 0.3f, 0.1f, 1.2f)
    val random = Scatter(31)
    for (i in 0 until min(150, (s.width * s.height / 2_200).toInt())) {
        val top = Offset(random.nextF() * s.width * 1.2f, random.nextF() * s.height)
        val length = s.height * (0.02f + random.nextF() * 0.07f)
        val end = Offset(top.x - length * 0.22f, top.y + length)
        val tip = colors[0].copy(alpha = 0.25f + random.nextF() * 0.45f)
        drawLine(Brush.linearGradient(listOf(tip.copy(alpha = 0f), tip), top, end), top, end, strokeWidth = 1.2f, cap = StrokeCap.Round)
    }
}

// MARK: - My Photo

/**
 * [photo] filling [size] pixels, blurred by [blur] (0 sharp … 1 frosted). The picture is drawn past
 * the edges before blurring, so they stay solid.
 */
internal fun renderedPhoto(photo: ImageBitmap, blur: Float, size: IntSize, density: Float): ImageBitmap =
    ArtCache.get(Triple(photo, (blur * 100).roundToInt(), size)) {
        val points = Size(size.width / density, size.height / density)
        val sigma = blur * points.width * 0.1f
        val ppp = if (sigma < 0.5f) min(density, 2.5f) else (4f / sigma).coerceIn(0.3f, 1.5f)
        val pad = ceil(sigma * 2)
        val padded = Size(points.width + pad * 2, points.height + pad * 2)
        val drawn = layer(padded, ppp) {
            val fill = maxOf(padded.width / photo.width, padded.height / photo.height)
            val crop = IntSize(
                (padded.width / fill).roundToInt().coerceIn(1, photo.width),
                (padded.height / fill).roundToInt().coerceIn(1, photo.height),
            )
            drawImage(
                photo, srcOffset = IntOffset((photo.width - crop.width) / 2, (photo.height - crop.height) / 2), srcSize = crop,
                dstSize = IntSize(ceil(padded.width).toInt(), ceil(padded.height).toInt()), filterQuality = FilterQuality.High,
            )
        }
        val soft = if (sigma < 0.5f) drawn else gaussianBlurred(drawn, sigma * ppp)
        layer(points, ppp) {
            drawImage(
                soft, dstOffset = IntOffset(-pad.toInt(), -pad.toInt()),
                dstSize = IntSize(ceil(padded.width).toInt(), ceil(padded.height).toInt()), filterQuality = FilterQuality.High,
            )
            // Dimmed enough for white text.
            drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Black.copy(alpha = 0.3f), Color.Black.copy(alpha = 0.55f)), endY = points.height), size = points)
        }
    }

/** The face of My Photo before a photo is chosen: a plain card with a plus. */
internal fun DrawScope.drawPhotoPlaceholder() {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF383838), Color(0xFF141414))))
    val arm = min(size.width, size.height) * 0.12f
    val thick = maxOf(2f, arm * 0.22f)
    val ink = Color.White.copy(alpha = 0.7f)
    drawRoundRect(ink, Offset(center.x - arm, center.y - thick / 2), Size(arm * 2, thick), CornerRadius(thick / 2))
    drawRoundRect(ink, Offset(center.x - thick / 2, center.y - arm), Size(thick, arm * 2), CornerRadius(thick / 2))
}
