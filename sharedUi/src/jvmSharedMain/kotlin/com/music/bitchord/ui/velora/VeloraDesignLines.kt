package com.music.bitchord.ui.velora

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.ui.velora.HomeStyle.*

// The three design lines of the Experimental Collection (iOS: DesignLines.swift). A line is one visual
// language offered as separate choices: a Home layout, a player, a mini player, a Library layout, a
// background, themes and a pack. Layouts draw in whatever theme is on. Everything is still.

enum class DesignLine(val title: String) {
    DOT("Dot Matrix"), BRUTAL("Neo Brutalism");

    val home: HomeStyle get() = listOf(HomeStyle.DOT_WIDGETS, HomeStyle.BRUTAL_POSTER)[ordinal]
    val player: PlayerStyle get() = listOf(PlayerStyle.DOT_TURNTABLE, PlayerStyle.BRUTAL_SLAB)[ordinal]
    val library: LibraryAppearance get() = listOf(LibraryAppearance.DOT_INDEX, LibraryAppearance.CARD_STACKS)[ordinal]
    val miniPlayer: MiniPlayerStyle get() = listOf(MiniPlayerStyle.DISC_PILL, MiniPlayerStyle.STICKER_BAR)[ordinal]
    val background: AppBackground get() = listOf(AppBackground.DOT_FIELD, AppBackground.GRID_PAPER)[ordinal]


    val font: FontFamily get() = FontFamily.Default
}

val HomeStyle.line: DesignLine? get() = DesignLine.entries.firstOrNull { it.home == this }
val PlayerStyle.line: DesignLine? get() = DesignLine.entries.firstOrNull { it.player == this }
val LibraryAppearance.line: DesignLine? get() = DesignLine.entries.firstOrNull { it.library == this }
val MiniPlayerStyle.line: DesignLine? get() = DesignLine.entries.firstOrNull { it.miniPlayer == this }
val AppBackground.line: DesignLine? get() = DesignLine.entries.firstOrNull { it.background == this }

// The default leads each picker (Reel, then Prism, right after it on Home, as on iOS), then Dot Matrix where it can be found, with
// Neo Brutalism in the middle of the older layouts.
private fun <T> pickerOrder(all: List<T>, first: T, after: List<T> = emptyList(), line: (T) -> DesignLine?): List<T> {
    val rest = all.filter { it != first && it !in after && line(it) == null }
    val leading = all.filter { line(it) == DesignLine.DOT }
    val brutal = all.filter { line(it) == DesignLine.BRUTAL }
    val middle = rest.size / 2
    return listOf(first) + after + leading + rest.take(middle) + brutal + rest.drop(middle)
}

val homePickerOrder: List<HomeStyle> get() = pickerOrder(HomeStyle.entries.filter { !it.isTerminal }, HomeStyle.default, listOf(HomeStyle.REEL, HomeStyle.PRISM)) { it.line }
val playerPickerOrder: List<PlayerStyle> get() = pickerOrder(PlayerStyle.entries, PlayerStyle.default) { it.line }
val libraryPickerOrder: List<LibraryAppearance> get() = pickerOrder(LibraryAppearance.entries, LibraryAppearance.entries.first()) { it.line }
/** Packs built around one Home design and its own light; they sit beside Essential. */
val homePacks: List<ExperiencePack> get() = listOf(ExperiencePack.MONTHLY_PULSE, ExperiencePack.DAYLIGHT)

val packPickerOrder: List<ExperiencePack>
    get() {
        val order = pickerOrder(ExperiencePack.entries.filter { it !in homePacks }, ExperiencePack.entries.first()) { pack ->
            DesignLine.entries.firstOrNull { it.home == pack.home }
        }
        return order.take(1) + homePacks + order.drop(1)
    }

/** The Neo Brutalism block colours, dark ink on each. */
val BrutalBlocks = listOf(Color(0xFF8AB4FF), Color(0xFFC6FF3D), Color(0xFFFF8FD0))

private val Glyphs: Map<Char, IntArray> = mapOf('A' to intArrayOf(14, 17, 17, 31, 17, 17, 17), 'B' to intArrayOf(30, 17, 17, 30, 17, 17, 30), 'C' to intArrayOf(14, 17, 16, 16, 16, 17, 14), 'D' to intArrayOf(30, 17, 17, 17, 17, 17, 30), 'E' to intArrayOf(31, 16, 16, 30, 16, 16, 31), 'F' to intArrayOf(31, 16, 16, 30, 16, 16, 16), 'G' to intArrayOf(14, 17, 16, 23, 17, 17, 15), 'H' to intArrayOf(17, 17, 17, 31, 17, 17, 17), 'I' to intArrayOf(14, 4, 4, 4, 4, 4, 14), 'J' to intArrayOf(7, 2, 2, 2, 2, 18, 12), 'K' to intArrayOf(17, 18, 20, 24, 20, 18, 17), 'L' to intArrayOf(16, 16, 16, 16, 16, 16, 31), 'M' to intArrayOf(17, 27, 21, 21, 17, 17, 17), 'N' to intArrayOf(17, 25, 21, 19, 17, 17, 17), 'O' to intArrayOf(14, 17, 17, 17, 17, 17, 14), 'P' to intArrayOf(30, 17, 17, 30, 16, 16, 16), 'Q' to intArrayOf(14, 17, 17, 17, 21, 18, 13), 'R' to intArrayOf(30, 17, 17, 30, 20, 18, 17), 'S' to intArrayOf(15, 16, 16, 14, 1, 1, 30), 'T' to intArrayOf(31, 4, 4, 4, 4, 4, 4), 'U' to intArrayOf(17, 17, 17, 17, 17, 17, 14), 'V' to intArrayOf(17, 17, 17, 17, 17, 10, 4), 'W' to intArrayOf(17, 17, 17, 21, 21, 21, 10), 'X' to intArrayOf(17, 17, 10, 4, 10, 17, 17), 'Y' to intArrayOf(17, 17, 10, 4, 4, 4, 4), 'Z' to intArrayOf(31, 1, 2, 4, 8, 16, 31), '0' to intArrayOf(14, 17, 19, 21, 25, 17, 14), '1' to intArrayOf(4, 12, 4, 4, 4, 4, 14), '2' to intArrayOf(14, 17, 1, 2, 4, 8, 31), '3' to intArrayOf(31, 2, 4, 2, 1, 17, 14), '4' to intArrayOf(2, 6, 10, 18, 31, 2, 2), '5' to intArrayOf(31, 16, 30, 1, 1, 17, 14), '6' to intArrayOf(6, 8, 16, 30, 17, 17, 14), '7' to intArrayOf(31, 1, 2, 4, 8, 8, 8), '8' to intArrayOf(14, 17, 17, 14, 17, 17, 14), '9' to intArrayOf(14, 17, 17, 15, 1, 2, 12), ':' to intArrayOf(0, 4, 4, 0, 4, 4, 0), ' ' to intArrayOf(0, 0, 0, 0, 0, 0, 0), '-' to intArrayOf(0, 0, 0, 31, 0, 0, 0), '.' to intArrayOf(0, 0, 0, 0, 0, 12, 12), 'a' to intArrayOf(0, 0, 14, 1, 15, 17, 15), 'b' to intArrayOf(16, 16, 22, 25, 17, 17, 30), 'c' to intArrayOf(0, 0, 14, 16, 16, 17, 14), 'd' to intArrayOf(1, 1, 13, 19, 17, 17, 15), 'e' to intArrayOf(0, 0, 14, 17, 31, 16, 14), 'f' to intArrayOf(6, 9, 8, 28, 8, 8, 8), 'g' to intArrayOf(0, 15, 17, 17, 15, 1, 14), 'h' to intArrayOf(16, 16, 22, 25, 17, 17, 17), 'i' to intArrayOf(4, 0, 12, 4, 4, 4, 14), 'j' to intArrayOf(2, 0, 6, 2, 2, 18, 12), 'k' to intArrayOf(16, 16, 18, 20, 24, 20, 18), 'l' to intArrayOf(12, 4, 4, 4, 4, 4, 14), 'm' to intArrayOf(0, 0, 26, 21, 21, 17, 17), 'n' to intArrayOf(0, 0, 22, 25, 17, 17, 17), 'o' to intArrayOf(0, 0, 14, 17, 17, 17, 14), 'p' to intArrayOf(0, 0, 30, 17, 30, 16, 16), 'q' to intArrayOf(0, 0, 13, 19, 15, 1, 1), 'r' to intArrayOf(0, 0, 22, 25, 16, 16, 16), 's' to intArrayOf(0, 0, 14, 16, 14, 1, 30), 't' to intArrayOf(8, 8, 28, 8, 8, 9, 6), 'u' to intArrayOf(0, 0, 17, 17, 17, 19, 13), 'v' to intArrayOf(0, 0, 17, 17, 17, 10, 4), 'w' to intArrayOf(0, 0, 17, 17, 21, 21, 10), 'x' to intArrayOf(0, 0, 17, 10, 4, 10, 17), 'y' to intArrayOf(0, 0, 17, 17, 15, 1, 14), 'z' to intArrayOf(0, 0, 31, 2, 4, 8, 31), '♡' to intArrayOf(0, 10, 21, 17, 10, 4, 0), '&' to intArrayOf(12, 18, 20, 8, 21, 18, 13))

/** Capitals and small letters each have their own shapes; anything else the grid lacks falls back to the capital. */
private fun glyph(character: Char) = Glyphs[character] ?: Glyphs[character.uppercaseChar()]

fun canDrawDots(text: String) = text.all { glyph(it) != null }

/** Letters and figures drawn as a 5 × 7 dot grid, VELORA's own lettering for Dot Matrix. */
@Composable
fun DotText(text: String, height: Dp, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onBackground) {
    val characters = text
    val columns = (characters.length * 6 - 1).coerceAtLeast(1)
    Canvas(modifier.size(height * columns / 7f, height).semantics { contentDescription = text }) {
        val step = minOf(size.width / columns, size.height / 7f)
        characters.forEachIndexed { index, character ->
            glyph(character)?.forEachIndexed { row, bits ->
                for (column in 0 until 5) if (bits and (16 shr column) != 0) {
                    drawCircle(color, step * 0.45f, Offset((index * 6 + column + 0.5f) * step, (row + 0.5f) * step))
                }
            }
        }
    }
}

/** A display heading in the line's lettering. */
@Composable
fun LineHeading(
    line: DesignLine, text: String, size: Float, modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onBackground, align: TextAlign? = null,
) {
    val semantic = modifier.semantics { heading() }
    // A dot line too wide for a phone falls back to plain type.
    if (line == DesignLine.DOT && canDrawDots(text) && text.length * size * 0.7f < 340f) {
        DotText(text, (size * 0.82f).dp, semantic, color)
        return
    }
    val shown = if (line == DesignLine.BRUTAL) text.uppercase() else text
    Text(
        shown, modifier = semantic, color = color, textAlign = align, maxLines = 2, overflow = TextOverflow.Ellipsis,
        fontFamily = line.font, fontSize = size.sp, lineHeight = (size * 1.12f).sp,
        fontWeight = if (line == DesignLine.BRUTAL) FontWeight.Black else FontWeight.Bold,
    )
}

/** The line's card: what every panel, row group and bar of the line is made of. */
@Composable
fun Modifier.lineSurface(line: DesignLine, radius: Dp? = null, fill: Color? = null): Modifier {
    val elevated = MaterialTheme.colorScheme.surfaceVariant
    val canvas = MaterialTheme.colorScheme.background
    val ink = MaterialTheme.colorScheme.onBackground
    val dark = canvas.luminance() < 0.5f
    fun round(fallback: Dp) = RoundedCornerShape(radius ?: fallback)
    fun Modifier.outline(shape: Shape, color: Color, width: Dp, dash: PathEffect? = null) =
        drawBehind { drawOutline(shape.createOutline(size, layoutDirection, this), color, style = Stroke(width.toPx(), pathEffect = dash)) }
    return when (line) {
        DesignLine.DOT -> clip(round(24.dp)).background(fill ?: elevated)
        DesignLine.BRUTAL -> drawBehind { drawRect(ink, Offset(5.dp.toPx(), 5.dp.toPx()), size) }
            .background(fill ?: elevated).border(3.dp, ink, RectangleShape)
    }
}

/** A control in the line's shape. `primary` is play and pause. */
@Composable
fun LineKey(
    line: DesignLine, icon: ImageVector, label: String, modifier: Modifier = Modifier, size: Dp = 48.dp,
    primary: Boolean = false, active: Boolean = false, onClick: () -> Unit,
) {
    val accent = MaterialTheme.colorScheme.primary
    val ink = MaterialTheme.colorScheme.onBackground
    val elevated = MaterialTheme.colorScheme.surfaceVariant
    val canvas = MaterialTheme.colorScheme.background
    val tint = if (primary) MaterialTheme.colorScheme.onPrimary else if (active) accent else ink
    val small = RoundedCornerShape(5.dp)
    val plate = when (line) {
        DesignLine.DOT -> Modifier.clip(CircleShape).background(if (primary) accent else elevated)
        DesignLine.BRUTAL -> Modifier.drawBehind { drawRect(ink, Offset(4.dp.toPx(), 4.dp.toPx()), this.size) }
            .background(if (primary) accent else elevated).border(3.dp, ink)
    }
    Box(modifier.size(size).then(plate).clickable(onClickLabel = label, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(size * 0.46f))
    }
}

fun lineTime(ms: Long): String {
    val total = (ms.coerceAtLeast(0) / 1000).toInt()
    return "%d:%02d".format(total / 60, total % 60)
}

/** The line's progress bar: tap or drag to move, and TalkBack can set it. */
@Composable
fun LineSeek(line: DesignLine, position: () -> Long, durationMs: Long, locked: Boolean, onSeekFraction: (Float) -> Unit) {
    var dragged by remember { mutableStateOf<Float?>(null) }
    val duration = durationMs.coerceAtLeast(0L)
    val fraction = dragged ?: if (duration > 0) (position().toFloat() / duration).coerceIn(0f, 1f) else 0f
    val seek by rememberUpdatedState(onSeekFraction)
    val held by rememberUpdatedState(locked)
    val played = MaterialTheme.colorScheme.primary
    val ink = MaterialTheme.colorScheme.onBackground
    Column(Modifier.fillMaxWidth()) {
        Canvas(
            Modifier.fillMaxWidth().height(32.dp)
                .semantics {
                    contentDescription = "Playback position"
                    progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
                    setProgress { target -> if (!held) seek(target.coerceIn(0f, 1f)); !held }
                }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        if (held) return@awaitEachGesture
                        fun at(x: Float) = (x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                        var value = at(down.position.x)
                        dragged = value
                        down.consume()
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                            if (change == null) { dragged = null; return@awaitEachGesture }
                            if (!change.pressed) break
                            value = at(change.position.x)
                            dragged = value
                            change.consume()
                        }
                        seek(value)
                        dragged = null
                    }
                },
        ) {
            val rest = ink.copy(alpha = 0.22f)
            val reach = size.width * fraction
            fun bars(width: Float, gap: Float, tall: (Int) -> Float) {
                for (index in 0 until (size.width / (width + gap)).toInt()) {
                    val x = index * (width + gap)
                    val h = tall(index)
                    drawRect(if (x < reach) played else rest, Offset(x, (size.height - h) / 2), Size(width, h))
                }
            }
            fun bar(h: Float, radius: Float) {
                val top = (size.height - h) / 2
                drawRoundRect(rest, Offset(0f, top), Size(size.width, h), CornerRadius(radius))
                drawRoundRect(played, Offset(0f, top), Size(reach, h), CornerRadius(radius))
            }
            when (line) {
                DesignLine.DOT -> bars(6.dp.toPx(), 3.dp.toPx()) { 14.dp.toPx() }
                DesignLine.BRUTAL -> {
                    bar(24.dp.toPx(), 0f)
                    drawRect(ink, Offset(1.5.dp.toPx(), (size.height - 24.dp.toPx()) / 2), Size(size.width - 3.dp.toPx(), 24.dp.toPx()), style = Stroke(3.dp.toPx()))
                }
            }
        }
        val at = (fraction * duration).toLong()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(lineTime(at), fontSize = 12.sp, color = ink.copy(alpha = 0.6f))
            Text("-" + lineTime(duration - at), fontSize = 12.sp, color = ink.copy(alpha = 0.6f))
        }
    }
}

/** A line's still backdrop, drawn over the theme's canvas. */
fun DrawScope.drawLineBackdrop(line: DesignLine, dark: Boolean, alpha: Float) {
    val w = size.width
    val h = size.height
    val ink = if (dark) Color.White else Color.Black
    fun c(color: Color, a: Float) = color.copy(alpha = a * alpha)
    fun glow(color: Color, a: Float, x: Float, y: Float, radius: Float) =
        drawRect(Brush.radialGradient(listOf(c(color, a), Color.Transparent), Offset(w * x, h * y), w * radius))
    fun dots(step: Float, side: Float, a: Float) {
        var x = step / 2
        while (x < w) {
            var y = step / 2
            while (y < h) { drawRect(c(ink, a), Offset(x, y), Size(side, side)); y += step }
            x += step
        }
    }
    when (line) {
        DesignLine.DOT -> dots(14.dp.toPx(), 2.dp.toPx(), 0.18f)
        DesignLine.BRUTAL -> {
            val step = 24.dp.toPx()
            var x = 0f
            while (x < w) { drawLine(c(ink, 0.12f), Offset(x, 0f), Offset(x, h), 1f); x += step }
            var y = 0f
            while (y < h) { drawLine(c(ink, 0.12f), Offset(0f, y), Offset(w, y), 1f); y += step }
        }
    }
}
