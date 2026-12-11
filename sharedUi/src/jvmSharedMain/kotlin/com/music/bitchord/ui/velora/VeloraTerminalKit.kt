package com.music.bitchord.ui.velora

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.ROW_ART_PX
import com.music.bitchord.data.model.artworkAt

// The Terminal collection's drawing pieces (iOS: TerminalKit.swift). Everything here is still: no
// flicker, no moving scanlines, no blur.

private fun Rgb.mixed(other: Rgb, amount: Double) =
    Rgb(r + (other.r - r) * amount, g + (other.g - g) * amount, b + (other.b - b) * amount)

/** A look resolved against Terminal Studio: everything a terminal view draws with. */
@Immutable
class TerminalKit(val look: TerminalLook, val options: TerminalOptions) {
    private val screenRgb: Rgb
    private val inkRgb: Rgb
    private val accentRgb: Rgb

    init {
        val chosen: Pair<Rgb, Rgb>? = when (options.phosphor) {
            TerminalPhosphor.LAYOUT -> null
            TerminalPhosphor.GREEN -> Rgb.of(0x020A04) to Rgb.of(0x3CFF7A)
            TerminalPhosphor.AMBER -> Rgb.of(0x140C00) to Rgb.of(0xFFB000)
            TerminalPhosphor.CYAN -> Rgb.of(0x040B13) to Rgb.of(0x4DF3FF)
            TerminalPhosphor.WHITE -> Rgb.of(0x101010) to Rgb.of(0xE4E4DC)
            TerminalPhosphor.MAGENTA -> Rgb.of(0x12040F) to Rgb.of(0xFF8ADF)
            TerminalPhosphor.CUSTOM -> {
                // A colour too dark to read on a dark screen is lifted until it reads.
                var ink = Rgb.parse(options.customHex) ?: Rgb.of(look.ink)
                while (ink.luminance < 0.45) ink = ink.mixed(Rgb.of(0xFFFFFF), 0.15)
                ink.scaled(0.05) to ink
            }
        }
        screenRgb = chosen?.first ?: Rgb.of(look.screen)
        inkRgb = chosen?.second ?: Rgb.of(look.ink)
        accentRgb = chosen?.second ?: Rgb.of(look.accent)
    }

    val isLight: Boolean = screenRgb.luminance > 0.5
    val screen: Color = screenRgb.color
    val ink: Color = inkRgb.color
    val accent: Color = accentRgb.color
    val dim: Color = inkRgb.mixed(screenRgb, options.contrast.fade).color
    val faint: Color = inkRgb.mixed(screenRgb, if (options.contrast == TerminalContrast.MAXIMUM) 0.45 else 0.75).color
    /** A raised surface (Retro System's windows). */
    val paper: Color = (if (isLight) screenRgb.mixed(Rgb.of(0xFFFFFF), 0.8) else screenRgb.mixed(inkRgb, 0.05)).color
    val rowHeight: Dp get() = options.density.rowHeight.dp
    val border: TerminalBorder get() = if (options.border == TerminalBorder.AUTOMATIC) look.border else options.border

    fun text(size: TextUnit = 14.sp, weight: FontWeight = FontWeight.Normal, color: Color = ink) =
        TextStyle(fontFamily = FontFamily.Monospace, fontSize = size, fontWeight = weight, color = color)
}

@Composable
fun terminalKit(look: TerminalLook): TerminalKit {
    val options by VeloraAppearance.terminal.collectAsStateWithLifecycle()
    return remember(look, options) { TerminalKit(look, options) }
}

/** The terminal Home layout's look, for the pieces that are part of Home (chips, top bar). */
@Composable
fun homeTerminalKit(): TerminalKit? {
    val style by VeloraAppearance.homeStyle.collectAsStateWithLifecycle()
    return style.terminalLook?.let { terminalKit(it) }
}

/** The mini player's and tab bar's look: the Home layout's, while "Match colours to Home" is on. */
@Composable
fun barsTerminalKit(): TerminalKit? {
    val options by VeloraAppearance.terminal.collectAsStateWithLifecycle()
    return if (options.matchesBars) homeTerminalKit() else null
}

/** A player's or Library layout's look: Home's colours when they are matched, its own otherwise. */
@Composable
fun pairedTerminalKit(own: TerminalLook): TerminalKit = barsTerminalKit() ?: terminalKit(own)

private fun Typography.monospaced(): Typography {
    fun TextStyle.mono() = copy(fontFamily = FontFamily.Monospace)
    return Typography(
        displayLarge = displayLarge.mono(), displayMedium = displayMedium.mono(), displaySmall = displaySmall.mono(),
        headlineLarge = headlineLarge.mono(), headlineMedium = headlineMedium.mono(), headlineSmall = headlineSmall.mono(),
        titleLarge = titleLarge.mono(), titleMedium = titleMedium.mono(), titleSmall = titleSmall.mono(),
        bodyLarge = bodyLarge.mono(), bodyMedium = bodyMedium.mono(), bodySmall = bodySmall.mono(),
        labelLarge = labelLarge.mono(), labelMedium = labelMedium.mono(), labelSmall = labelSmall.mono(),
    )
}

/** Draws [content] in the look: its colours, monospace type and square corners. Null changes nothing. */
@Composable
fun TerminalTheme(kit: TerminalKit?, content: @Composable () -> Unit) {
    if (kit == null) {
        content()
        return
    }
    val square = RoundedCornerShape(0.dp)
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = kit.accent, onPrimary = kit.screen, secondary = kit.accent, onSecondary = kit.screen,
            tertiary = kit.accent, background = kit.screen, onBackground = kit.ink,
            surface = kit.paper, onSurface = kit.ink, surfaceVariant = kit.paper, onSurfaceVariant = kit.dim,
            surfaceContainer = kit.paper, surfaceContainerHigh = kit.paper, surfaceContainerHighest = kit.paper,
            surfaceContainerLow = kit.screen, outline = kit.faint, outlineVariant = kit.faint,
        ),
        typography = MaterialTheme.typography.monospaced(),
        shapes = Shapes(square, square, square, square, square),
        content = content,
    )
}

/** The path of a rectangle with its top-right and bottom-left corners cut (Cyber Terminal). */
private fun DrawScope.notched(inset: Float): Path {
    val cut = 14.dp.toPx()
    return Path().apply {
        moveTo(inset, inset)
        lineTo(size.width - inset - cut, inset)
        lineTo(size.width - inset, inset + cut)
        lineTo(size.width - inset, size.height - inset)
        lineTo(inset + cut, size.height - inset)
        lineTo(inset, size.height - inset - cut)
        close()
    }
}

/** The frame around a panel, in the border style chosen. Drawn over the content. */
fun Modifier.terminalFrame(kit: TerminalKit): Modifier = drawWithContent {
    drawContent()
    val colour = if (kit.look == TerminalLook.CYBER) kit.accent else kit.ink
    val thin = 1.dp.toPx()
    val width = if (kit.look == TerminalLook.RETRO) 2.dp.toPx() else thin
    fun line(inset: Float, stroke: Stroke) {
        val at = inset + stroke.width / 2
        if (kit.look == TerminalLook.CYBER) drawPath(notched(at), colour, style = stroke)
        else drawRect(colour, Offset(at, at), Size(size.width - at * 2, size.height - at * 2), style = stroke)
    }
    when (kit.border) {
        TerminalBorder.NONE -> Unit
        TerminalBorder.DOUBLE -> { line(0f, Stroke(thin)); line(3.dp.toPx(), Stroke(thin)) }
        TerminalBorder.DASHED -> line(0f, Stroke(thin, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))))
        else -> line(0f, Stroke(width))
    }
}

/** A hard drop shadow, for Retro System's windows. */
fun Modifier.terminalShadow(): Modifier = drawBehind {
    val shift = 4.dp.toPx()
    drawRect(Color.Black, Offset(shift, shift), size)
}

/** A boxed section. A title sits above the box, or in a window bar for Retro System. */
@Composable
fun TerminalPanel(
    kit: TerminalKit,
    modifier: Modifier = Modifier,
    title: String? = null,
    padding: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (kit.look == TerminalLook.RETRO) {
        Column(modifier.fillMaxWidth().terminalShadow().background(kit.paper).terminalFrame(kit)) {
            if (title != null) {
                Row(
                    Modifier.fillMaxWidth().height(30.dp).padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Stripes(kit, Modifier.weight(1f))
                    Text(
                        title, style = kit.text(12.sp, FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                    Stripes(kit, Modifier.weight(1f))
                }
                Box(Modifier.fillMaxWidth().height(2.dp).background(kit.ink))
            }
            Column(Modifier.fillMaxWidth().padding(padding), content = content)
        }
    } else {
        Box(modifier.fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth().padding(top = if (title == null) 0.dp else 8.dp)
                    .terminalFrame(kit)
                    .padding(padding).padding(top = if (title == null) 0.dp else 6.dp),
                content = content,
            )
            if (title != null) {
                Text(
                    title, style = kit.text(13.sp, FontWeight.Bold, kit.accent), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp).background(kit.screen).padding(horizontal = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun Stripes(kit: TerminalKit, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(4) { Box(Modifier.fillMaxWidth().height(1.5.dp).background(kit.ink)) }
    }
}

/** Still scanlines over the content. */
fun Modifier.terminalScanlines(on: Boolean): Modifier = if (!on) this else drawWithContent {
    drawContent()
    val step = 3.dp.toPx()
    val line = 1.dp.toPx()
    var y = 2.dp.toPx()
    while (y < size.height) {
        drawRect(Color.Black.copy(alpha = 0.24f), Offset(0f, y), Size(size.width, line))
        y += step
    }
}

/** Grey in Retro System; the screen's one colour in Matrix and Amber; as it is elsewhere. */
private fun coverFilter(kit: TerminalKit): ColorFilter? {
    val tint = when (kit.look) {
        TerminalLook.RETRO -> Color.White
        TerminalLook.MATRIX, TerminalLook.AMBER -> kit.ink
        else -> return null
    }
    fun row(c: Float) = floatArrayOf(0.2126f * c, 0.7152f * c, 0.0722f * c, 0f, 0f)
    return ColorFilter.colorMatrix(ColorMatrix(row(tint.red) + row(tint.green) + row(tint.blue) + floatArrayOf(0f, 0f, 0f, 1f, 0f)))
}

/** A cover in a hard frame. */
@Composable
fun TerminalCover(kit: TerminalKit, url: String?, modifier: Modifier = Modifier, px: Int = ROW_ART_PX) {
    Box(modifier.background(kit.faint).border(1.dp, kit.ink.copy(alpha = 0.8f))) {
        AsyncImage(
            model = url?.artworkAt(px), contentDescription = null, contentScale = ContentScale.Crop,
            colorFilter = coverFilter(kit), modifier = Modifier.fillMaxSize().padding(1.dp),
        )
    }
}

/** A progress bar of square segments. */
@Composable
fun TerminalSegments(kit: TerminalKit, fraction: Float, modifier: Modifier = Modifier, count: Int = 24, height: Dp = 10.dp) {
    val lit = (fraction.coerceIn(0f, 1f) * count).toInt().coerceAtLeast(if (fraction > 0f) 1 else 0)
    Row(modifier.height(height), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(count) { i ->
            Box(Modifier.weight(1f).fillMaxHeight().background(if (i < lit) kit.accent else kit.faint))
        }
    }
}

/** A square key with a text face. */
@Composable
fun TerminalKey(
    kit: TerminalKit,
    text: String,
    label: String,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    height: Dp = 48.dp,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .height(height)
            .background(if (filled) kit.accent else Color.Transparent)
            .then(if (filled || kit.border == TerminalBorder.NONE) Modifier else Modifier.terminalFrame(kit))
            .clickable(onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = kit.text(14.sp, FontWeight.Bold, if (filled) kit.screen else kit.ink), maxLines = 1)
    }
}

/** "3:07". */
fun terminalTime(ms: Long): String {
    val seconds = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(seconds / 60, seconds % 60)
}

/** A shelf title as a command-line name: "Albums & singles" becomes "albums_singles". */
fun terminalSlug(title: String): String =
    title.lowercase().split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }.take(4).joinToString("_").ifEmpty { "music" }
