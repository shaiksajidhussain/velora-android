package com.music.bitchord.ui.player

import com.music.bitchord.ui.velora.line
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.ui.theme.rememberArtworkPalette
import com.music.bitchord.ui.velora.ArtworkPresentation
import com.music.bitchord.ui.velora.ControlDensity
import com.music.bitchord.ui.velora.ControlStyle
import com.music.bitchord.ui.velora.PlayerStyle
import com.music.bitchord.ui.velora.ProgressOptions
import com.music.bitchord.ui.velora.ProgressStyle
import com.music.bitchord.ui.velora.ProgressTimeLabels
import com.music.bitchord.ui.velora.Rgb
import com.music.bitchord.ui.velora.VeloraAppearance
import com.music.bitchord.ui.velora.allowsFullBleed
import com.music.bitchord.ui.velora.deckCompact
import com.music.bitchord.ui.velora.forcesFullBleed
import com.music.bitchord.ui.velora.sleeveScale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

// VELORA's Now Playing layouts (iOS: PlayerStyles.swift, PlayerExperienceParts.swift,
// PlayerProgressBar.swift). The layouts recompose the one portrait player rather than replacing it:
// the artwork's size, shape and place in its slot, what fills the rest of the slot, the backdrop
// and how the deck is set. The player's gestures, its dock transition, the lyrics and queue panes
// and every control stay as they are, so switching a layout never touches playback.
//
// Every backdrop is still and nothing here is an analysis of the audio. The one thing that moves
// is Vinyl Studio's record, and only while the song plays on an open player, with Turning on and
// motion allowed.

// MARK: - The sleeve

/** Whether the cover goes edge to edge, after the person's artwork presentation. */
internal fun veloraFullBleed(style: PlayerStyle, presentation: ArtworkPresentation, cinematicSetting: Boolean): Boolean {
    if (presentation.incompatibility(style) == null) {
        when (presentation) {
            ArtworkPresentation.FULL_BLEED -> return true
            ArtworkPresentation.SQUARE, ArtworkPresentation.ROUNDED, ArtworkPresentation.CIRCULAR, ArtworkPresentation.FRAMED -> return false
            ArtworkPresentation.AUTOMATIC -> Unit
        }
    }
    return if (style == PlayerStyle.CINEMATIC) cinematicSetting else style.forcesFullBleed && style.allowsFullBleed
}

/** Where a cover drawn smaller than its slot sits, as fractions (0 = start/top, 0.5 = centre). */
private fun PlayerStyle.anchor(): Pair<Float, Float> = when (this) {
    PlayerStyle.TYPOGRAPHY_FIRST -> 0f to 0f
    PlayerStyle.HIFI_STUDIO -> 0.5f to 0f
    else -> 0.5f to 0.5f
}

/** The card's rect inside its slot, after the layout's scale and anchor. */
internal fun veloraCardIn(slot: androidx.compose.ui.geometry.Rect, style: PlayerStyle): androidx.compose.ui.geometry.Rect {
    val scale = style.sleeveScale
    if (scale == 1f) return slot
    val side = slot.width * scale
    val (ax, ay) = style.anchor()
    val room = slot.width - side
    return androidx.compose.ui.geometry.Rect(Offset(slot.left + room * ax, slot.top + room * ay), Size(side, side))
}

/** The sleeve's corner for a card of [sidePx], after the person's artwork presentation. */
internal fun veloraCornerPx(style: PlayerStyle, presentation: ArtworkPresentation, sidePx: Float, density: Float): Float {
    if (presentation.incompatibility(style) == null) {
        when (presentation) {
            ArtworkPresentation.SQUARE -> return 2f * density
            ArtworkPresentation.ROUNDED -> return min(sidePx * 0.08f, 28f * density)
            ArtworkPresentation.CIRCULAR -> return sidePx / 2
            ArtworkPresentation.FRAMED -> return 3f * density
            else -> Unit
        }
    }
    return when (style) {
        PlayerStyle.VINYL, PlayerStyle.ORBIT_GLASS, PlayerStyle.SOFT_TOUCH -> sidePx / 2
        PlayerStyle.ESSENTIAL_OLED, PlayerStyle.TYPOGRAPHY_FIRST -> 2f * density
        PlayerStyle.HIFI_STUDIO -> 4f * density
        PlayerStyle.GLASS -> 26f * density
        PlayerStyle.PRISM -> 22f * density
        PlayerStyle.LYRICS_FIRST, PlayerStyle.QUEUE_FOCUS -> 14f * density
        else -> 8f * density
    }
}

/**
 * Vinyl Studio's turn, in degrees: about 8 rpm, only while [turning]. Like iOS it steps at 30 fps
 * (half the frames of a free-running animation) and stops under Battery Saver. Paused it holds still
 * and asks for no frames at all. Read inside a graphics layer, so the turn never recomposes the player.
 */
@Composable
internal fun rememberVinylTurn(turning: Boolean): () -> Float {
    val angle = remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    val powerSave by com.music.bitchord.ui.velora.VeloraAppearance.powerSave.collectAsStateWithLifecycle()
    val thermalHot by com.music.bitchord.ui.velora.VeloraAppearance.thermalHot.collectAsStateWithLifecycle()
    val runs = turning && !powerSave && !thermalHot
    LaunchedEffect(runs) {
        if (!runs) return@LaunchedEffect
        var last = withFrameMillis { it }
        while (true) {
            kotlinx.coroutines.delay(33)
            val now = withFrameMillis { it }
            angle.floatValue = (angle.floatValue + (now - last) * (360f / 7200f)) % 360f
            last = now
        }
    }
    return { angle.floatValue }
}

// MARK: - Backdrop

/** What the layout draws over the artwork mesh. Nothing for the mesh-first layouts. */
@Composable
internal fun VeloraPlayerBackdrop(style: PlayerStyle, artworkUrl: String?, modifier: Modifier = Modifier) {
    style.line?.let {
        Box(modifier.fillMaxSize().lineBackdrop(it))
        return
    }
    when (style) {
        PlayerStyle.ESSENTIAL_OLED, PlayerStyle.TYPOGRAPHY_FIRST -> Box(modifier.fillMaxSize().background(Color.Black))
        PlayerStyle.VINYL, PlayerStyle.LYRICS_FIRST, PlayerStyle.QUEUE_FOCUS, PlayerStyle.ORBIT_GLASS ->
            Box(modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
        PlayerStyle.PORTRAIT_CINEMA -> Box(modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)))
        PlayerStyle.GLASS -> Box(modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.22f)))
        PlayerStyle.HIFI_STUDIO -> Box(modifier.fillMaxSize().background(Color(0xFF0D0D0D).copy(alpha = 0.86f)))
        PlayerStyle.FULL_BLEED -> {
            // The banner's foot meets one solid colour: the cover's darkest.
            val palette = rememberArtworkPalette(artworkUrl, dark = true)
            Box(modifier.fillMaxSize().background(Rgb.of(palette.background).scaled(0.45).color))
        }
        PlayerStyle.SOFT_TOUCH -> {
            val palette = rememberArtworkPalette(artworkUrl, dark = true)
            Box(modifier.fillMaxSize().background(Rgb.of(palette.background).scaled(0.3, 0.05).color))
        }
        else -> Unit
    }
}

// MARK: - Slot fills

/**
 * What fills the rest of the artwork's slot: the record, the orbit, the large type, the studio
 * panel, the sculpted well. Drawn at the slot's full size; the cover sits on top at its scale.
 */
@Composable
internal fun VeloraSlotFill(
    style: PlayerStyle,
    song: Song,
    isPlaying: Boolean,
    side: Dp,
    position: () -> Float,
    durationMs: Long,
    previous: Song?,
    next: Song?,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    reduceMotion: Boolean,
) {
    Box(Modifier.size(side), contentAlignment = Alignment.Center) {
        when (style) {
            PlayerStyle.VINYL -> VinylDeck(side, isPlaying, reduceMotion)
            PlayerStyle.ORBIT_GLASS -> OrbitFill(side, position, previous, next, onPrevious, onNext)
            PlayerStyle.TYPOGRAPHY_FIRST -> TypographyFill(song, side)
            PlayerStyle.HIFI_STUDIO -> StudioPanel(side, position, durationMs)
            PlayerStyle.SOFT_TOUCH -> SoftWell(side)
            else -> Unit
        }
    }
}

/** The record (grooves, a still sheen, the run-out) around the cover-label, and a tonearm that swings on while playing. */
@Composable
private fun VinylDeck(side: Dp, isPlaying: Boolean, reduceMotion: Boolean) {
    val arm by animateFloatAsState(if (isPlaying) 24f else 6f, if (reduceMotion) tween(0) else tween(800), label = "tonearm")
    Canvas(Modifier.size(side)) {
        val r = size.minDimension * 0.48f
        drawCircle(Color(0xFF0F0F0F), r)
        for (i in 0 until 14) {
            val inset = size.minDimension * 0.03f + i * size.minDimension * 0.019f
            drawCircle(Color.White.copy(alpha = if (i % 3 == 0) 0.07f else 0.035f), r - inset, style = Stroke(0.6.dp.toPx()))
        }
        drawCircle(
            Brush.sweepGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.08f), Color.Transparent, Color.Transparent, Color.White.copy(alpha = 0.06f), Color.Transparent)),
            r,
        )
        drawCircle(Color.Black.copy(alpha = 0.6f), r, style = Stroke(2.dp.toPx()))
        // The tonearm, hung from its pivot at the top right.
        val pivot = Offset(size.width * 0.92f, size.height * 0.04f)
        val length = size.minDimension * 0.62f
        rotate(arm, pivot) {
            drawLine(Brush.horizontalGradient(listOf(Color(0xFFD9D9D9), Color(0xFF8C8C8C))), pivot, pivot + Offset(0f, length), 5.dp.toPx(), StrokeCap.Round)
            drawRoundRect(Color(0xFFB3B3B3), Offset(pivot.x - 6.dp.toPx(), pivot.y + length - 6.dp.toPx()), Size(12.dp.toPx(), 22.dp.toPx()), CornerRadius(2.dp.toPx()))
        }
        drawCircle(Color(0xFFBFBFBF), 11.dp.toPx(), pivot)
        drawCircle(Color(0xFF666666), 4.dp.toPx(), pivot)
    }
}

/** A glass ring around the round cover with the position drawn on it, the songs either side as small covers. */
@Composable
private fun OrbitFill(side: Dp, position: () -> Float, previous: Song?, next: Song?, onPrevious: () -> Unit, onNext: () -> Unit) {
    val cover = side * PlayerStyle.ORBIT_GLASS.sleeveScale
    val ring = cover + 30.dp
    val neighbour = side * 0.2f
    Box(Modifier.size(side), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(ring)) {
            val stroke = 12.dp.toPx()
            drawCircle(Color.White.copy(alpha = 0.05f))
            drawCircle(Color.White.copy(alpha = 0.16f), radius = size.minDimension / 2 - stroke / 2, style = Stroke(stroke))
            // The position on the ring: read here, at draw, so the tick redraws the ring alone.
            drawArc(
                Color.White.copy(alpha = 0.9f), -90f, 360f * position().coerceIn(0f, 1f), false,
                topLeft = Offset(stroke / 2, stroke / 2), size = Size(size.width - stroke, size.height - stroke),
                style = Stroke(3.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        @Composable
        fun neighbourCover(song: Song?, align: Alignment, onClick: () -> Unit) {
            song ?: return
            AsyncImage(
                model = song.thumbnailUrl.artworkAt(CARD_ART_PX), contentDescription = song.title, contentScale = ContentScale.Crop,
                modifier = Modifier.align(align).offset(x = if (align == Alignment.CenterStart) -neighbour * 0.45f else neighbour * 0.45f)
                    .size(neighbour).clip(CircleShape).border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                    .graphicsLayer { alpha = 0.75f }.clickable(onClick = onClick),
            )
        }
        neighbourCover(previous, Alignment.CenterStart, onPrevious)
        neighbourCover(next, Alignment.CenterEnd, onNext)
    }
}

/** Typography OLED: the title set large under the small cover credit, the artist in grey. */
@Composable
private fun TypographyFill(song: Song, side: Dp) {
    Box(Modifier.size(side)) {
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(top = side * 0.5f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                song.title, color = Color.White, fontSize = 40.sp, lineHeight = 42.sp, fontWeight = FontWeight.Black,
                maxLines = 3, overflow = TextOverflow.Ellipsis, letterSpacing = (-0.8).sp,
            )
            Text(song.artist, color = Color.White.copy(alpha = 0.55f), fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Hi-Fi Studio's panel: large time readouts under a rule. Only what the player itself knows. */
@Composable
private fun StudioPanel(side: Dp, position: () -> Float, durationMs: Long) {
    Box(Modifier.size(side)) {
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 4.dp)) {
            Box(Modifier.fillMaxWidth().height(0.5.dp).background(Color.White.copy(alpha = 0.25f)))
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StudioReadout("ELAPSED") { formatClock((position() * durationMs).toLong()) }
                StudioReadout("REMAINING", Alignment.End) { "-" + formatClock(durationMs - (position() * durationMs).toLong()) }
            }
        }
    }
}

@Composable
private fun StudioReadout(label: String, align: Alignment.Horizontal = Alignment.Start, value: () -> String) {
    Column(horizontalAlignment = align) {
        Text(label, color = Color.White.copy(alpha = 0.45f), fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.SemiBold)
        // A ticking readout recomposes itself alone, once a second at most.
        val text = value()
        Text(text, color = Color.White, fontSize = 30.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Light)
    }
}

private fun formatClock(ms: Long): String {
    val s = (ms.coerceAtLeast(0) / 1000).toInt()
    return "%d:%02d".format(s / 60, s % 60)
}

/** Soft Touch's sculpted well: a soft raised disc the round cover sits in. */
@Composable
private fun SoftWell(side: Dp) {
    val well = side * PlayerStyle.SOFT_TOUCH.sleeveScale + 28.dp
    Box(
        Modifier.size(well)
            .shadow(24.dp, CircleShape, ambientColor = Color.Black, spotColor = Color.Black)
            .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.03f))), CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
    )
}

// MARK: - Progress Bar Studio

/**
 * The seek bar in the chosen style. [value] is read at draw, so the playhead's tick redraws the bar
 * alone. Wave and Spectrum are fixed shapes (decoration); only their fill is the position.
 */
@Composable
internal fun VeloraProgressBar(
    options: ProgressOptions,
    value: () -> Float,
    durationMs: Long,
    onScrub: (Float) -> Unit,
    onScrubFinished: () -> Unit,
    timeColor: Color,
    centerLabel: @Composable BoxScope.() -> Unit,
) {
    val accent = options.accentHex?.let(Rgb::parse)?.color ?: Color.White.copy(alpha = 0.92f)
    val track = Color.White.copy(alpha = 0.22f)
    var dragging by remember { mutableFloatStateOf(-1f) }
    val shown = { if (dragging >= 0f) dragging else value() }
    val thickness = options.thickness.toFloat().dp
    if (options.style == ProgressStyle.CIRCULAR) {
        CircularProgress(shown, durationMs, accent, track, options, { dragging = it; onScrub(it) }, { dragging = -1f; onScrubFinished() })
        return
    }
    Column(Modifier.fillMaxWidth()) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(36.dp)
                .pointerInput(Unit) {
                    detectTapGestures { o -> val f = (o.x / size.width).coerceIn(0f, 1f); onScrub(f); onScrubFinished() }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { o -> dragging = (o.x / size.width).coerceIn(0f, 1f); onScrub(dragging) },
                        onDragEnd = { dragging = -1f; onScrubFinished() },
                        onDragCancel = { dragging = -1f; onScrubFinished() },
                    ) { change, _ -> dragging = (change.position.x / size.width).coerceIn(0f, 1f); onScrub(dragging) }
                },
        ) {
            val f = shown().coerceIn(0f, 1f)
            val cy = size.height / 2
            val t = thickness.toPx()
            when (options.style) {
                ProgressStyle.CLASSIC -> {
                    line(track, 0f, size.width, cy, t)
                    line(accent, 0f, size.width * f, cy, t)
                    if (options.showsThumb) drawCircle(accent, (t * 1.6f).coerceAtLeast(7.dp.toPx()), Offset(size.width * f, cy))
                }
                ProgressStyle.THIN_LINE -> {
                    val w = if (dragging >= 0f) t + 4.dp.toPx() else t * 0.6f
                    line(track, 0f, size.width, cy, w)
                    line(accent, 0f, size.width * f, cy, w)
                    if (options.showsThumb && dragging >= 0f) drawCircle(accent, w, Offset(size.width * f, cy))
                }
                ProgressStyle.CAPSULE -> {
                    val h = t * 2.2f
                    drawRoundRect(track, Offset(0f, cy - h / 2), Size(size.width, h), CornerRadius(h / 2))
                    drawRoundRect(accent, Offset(0f, cy - h / 2), Size((size.width * f).coerceAtLeast(h), h), CornerRadius(h / 2))
                }
                ProgressStyle.DOTS -> {
                    val n = 28
                    val step = size.width / (n - 1)
                    for (i in 0 until n) drawCircle(if (i / (n - 1f) <= f) accent else track, 3.dp.toPx(), Offset(i * step, cy))
                }
                ProgressStyle.SEGMENTED -> {
                    val n = 10
                    val gap = 4.dp.toPx()
                    val w = (size.width - gap * (n - 1)) / n
                    for (i in 0 until n) {
                        val x = i * (w + gap)
                        drawRoundRect(track, Offset(x, cy - t / 2), Size(w, t), CornerRadius(t / 2))
                        val fill = ((f * n) - i).coerceIn(0f, 1f)
                        if (fill > 0f) drawRoundRect(accent, Offset(x, cy - t / 2), Size(w * fill, t), CornerRadius(t / 2))
                    }
                }
                ProgressStyle.WAVE, ProgressStyle.SILK_CURVE -> {
                    val path = Path()
                    val amp = if (options.style == ProgressStyle.WAVE) 5.dp.toPx() else 9.dp.toPx()
                    var x = 0f
                    path.moveTo(0f, cy)
                    while (x <= size.width) {
                        val y = if (options.style == ProgressStyle.WAVE) cy + sin(x / size.width * 2 * PI * 7).toFloat() * amp
                        else cy - sin(x / size.width * PI).toFloat() * amp
                        path.lineTo(x, y); x += 3f
                    }
                    drawPath(path, track, style = Stroke(t, cap = StrokeCap.Round))
                    drawContext.canvas.save()
                    drawContext.canvas.clipRect(0f, 0f, size.width * f, size.height)
                    drawPath(path, accent, style = Stroke(t, cap = StrokeCap.Round))
                    drawContext.canvas.restore()
                    if (options.showsThumb) {
                        val tx = size.width * f
                        val ty = if (options.style == ProgressStyle.WAVE) cy + sin(tx / size.width * 2 * PI * 7).toFloat() * amp else cy - sin(tx / size.width * PI).toFloat() * amp
                        drawCircle(accent, 6.dp.toPx(), Offset(tx, ty))
                    }
                }
                ProgressStyle.SPECTRUM -> {
                    // A fixed pattern of bar heights: decoration, never a reading of the audio.
                    val n = 48
                    val gap = 2.dp.toPx()
                    val w = (size.width - gap * (n - 1)) / n
                    for (i in 0 until n) {
                        val h = (0.25f + 0.75f * abs(sin(i * 0.73f) * cos(i * 0.31f))) * size.height * 0.8f
                        drawRoundRect(if (i / (n - 1f) <= f) accent else track, Offset(i * (w + gap), cy - h / 2), Size(w, h), CornerRadius(w / 2))
                    }
                }
                ProgressStyle.CIRCULAR -> Unit
            }
        }
        TimeLabels(options.timeLabels, shown, durationMs, timeColor, centerLabel)
    }
}

private fun DrawScope.line(color: Color, from: Float, to: Float, y: Float, width: Float) =
    drawLine(color, Offset(from, y), Offset(to.coerceAtLeast(from), y), width, StrokeCap.Round)

@Composable
private fun TimeLabels(labels: ProgressTimeLabels, shown: () -> Float, durationMs: Long, color: Color, centerLabel: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxWidth().offset(y = (-4).dp)) {
        if (labels != ProgressTimeLabels.HIDDEN) {
            val f = shown()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatClock((f * durationMs).toLong()), color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    if (labels == ProgressTimeLabels.ELAPSED_AND_TOTAL) formatClock(durationMs) else "-" + formatClock(durationMs - (f * durationMs).toLong()),
                    color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Box(Modifier.matchParentSize()) { centerLabel() }
    }
}

/** A ring with the time in its middle. Drag around it to seek. */
@Composable
private fun CircularProgress(
    shown: () -> Float, durationMs: Long, accent: Color, track: Color, options: ProgressOptions,
    onScrub: (Float) -> Unit, onScrubFinished: () -> Unit,
) {
    fun angleFraction(o: Offset, w: Float, h: Float): Float {
        val a = atan2(o.y - h / 2, o.x - w / 2) + PI.toFloat() / 2
        return ((a / (2 * PI.toFloat())) + 1f) % 1f
    }
    Box(Modifier.fillMaxWidth().height(96.dp), contentAlignment = Alignment.Center) {
        Canvas(
            Modifier.size(88.dp).pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { o -> onScrub(angleFraction(o, size.width.toFloat(), size.height.toFloat())) },
                    onDragEnd = onScrubFinished, onDragCancel = onScrubFinished,
                ) { change, _ -> onScrub(angleFraction(change.position, size.width.toFloat(), size.height.toFloat())) }
            },
        ) {
            val s = 5.dp.toPx()
            drawCircle(track, size.minDimension / 2 - s, style = Stroke(s))
            drawArc(accent, -90f, 360f * shown().coerceIn(0f, 1f), false, Offset(s, s), Size(size.width - 2 * s, size.height - 2 * s), style = Stroke(s, cap = StrokeCap.Round))
        }
        if (options.timeLabels != ProgressTimeLabels.HIDDEN) {
            Text(formatClock((shown() * durationMs).toLong()), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// MARK: - Player Control Studio

/** The key sizes the deck uses, after the control style, density and the layout's own default. */
internal data class DeckSizes(val compact: Boolean, val keyPadding: Dp)

internal fun deckSizes(style: ControlStyle, density: ControlDensity, player: PlayerStyle, landscape: Boolean): DeckSizes {
    val compact = landscape || style == ControlStyle.COMPACT || density == ControlDensity.COMPACT ||
        (density == ControlDensity.AUTOMATIC && player.deckCompact)
    return DeckSizes(compact, if (density == ControlDensity.SPACIOUS) 10.dp else 0.dp)
}

/** What a control style draws behind a transport key. Classic and Minimal draw nothing (the upstream bare glyphs). */
@Composable
internal fun Modifier.veloraKey(style: ControlStyle, diameter: Dp, play: Boolean): Modifier = when (style) {
    ControlStyle.CIRCULAR -> this.drawBehind {
        drawCircle(Color.White.copy(alpha = if (play) 0.9f else 0.55f), diameter.toPx() / 2, style = Stroke(1.5.dp.toPx()))
    }
    ControlStyle.GLASS -> this.drawBehind {
        drawCircle(Color.White.copy(alpha = if (play) 0.22f else 0.14f), diameter.toPx() / 2)
        drawCircle(Color.White.copy(alpha = 0.3f), diameter.toPx() / 2, style = Stroke(1.dp.toPx()))
    }
    ControlStyle.SOFT_TOUCH -> this.drawBehind {
        val r = diameter.toPx() / 2
        drawCircle(Color.Black.copy(alpha = 0.35f), r, center + Offset(3.dp.toPx(), 4.dp.toPx()))
        drawCircle(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.06f)), center - Offset(r, r), center + Offset(r, r)), r)
    }
    else -> this
}

/** Minimal draws thinner, smaller symbols. */
internal fun ControlStyle.glyphScale(): Float = if (this == ControlStyle.MINIMAL) 0.82f else 1f

@Composable
internal fun rememberVeloraPlayerLook(): VeloraPlayerLook {
    val style by VeloraAppearance.playerStyle.collectAsStateWithLifecycle()
    val presentation by VeloraAppearance.artwork.collectAsStateWithLifecycle()
    val turns by VeloraAppearance.vinylTurns.collectAsStateWithLifecycle()
    val hide by VeloraAppearance.hideControls.collectAsStateWithLifecycle()
    return VeloraPlayerLook(style, presentation, turns, hide)
}

internal data class VeloraPlayerLook(val style: PlayerStyle, val presentation: ArtworkPresentation, val vinylTurns: Boolean, val hideControls: Boolean)

/** The real progress bar at a fixed position, for the Progress Bar Studio's previews (draw it on a dark surface). */
@Composable
fun VeloraProgressPreview(options: ProgressOptions, fraction: Float = 0.38f) {
    VeloraProgressBar(
        options = options, value = { fraction }, durationMs = 214_000L,
        onScrub = {}, onScrubFinished = {}, timeColor = Color.White.copy(alpha = 0.6f),
        centerLabel = {},
    )
}

/** Hide Controls: the cover alone on black, filling the screen; one tap brings the controls back. */
@Composable
internal fun VeloraImmersiveArtwork(artworkUrl: String?) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) { detectTapGestures { com.music.bitchord.ui.velora.VeloraAppearance.setHideControls(false) } }
            .semantics { contentDescription = "Artwork. Tap to show the controls." },
        contentAlignment = Alignment.Center,
    ) {
        coil3.compose.AsyncImage(
            model = artworkUrl.artworkAt(com.music.bitchord.data.model.HEADER_ART_PX),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
