package com.music.bitchord.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.HEADER_ART_PX
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.ui.components.longPressMenuClickable
import com.music.bitchord.ui.velora.BrutalBlocks
import com.music.bitchord.ui.velora.DesignLine
import com.music.bitchord.ui.velora.DotText
import com.music.bitchord.ui.velora.LineHeading
import com.music.bitchord.ui.velora.LineKey
import com.music.bitchord.ui.velora.LocalVeloraTheme
import com.music.bitchord.ui.velora.lineSurface

// The Home openings and shelves of the eight design lines (iOS: HomeLayoutsLines.swift). The Library's
// line layouts draw the same rows, so a line reads the same on both pages.

private val Gutter = 20.dp
private val Ink = Color(0xFF101014)

private val ink: Color @Composable get() = MaterialTheme.colorScheme.onBackground
private val quiet: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
private val accent: Color @Composable get() = MaterialTheme.colorScheme.primary

private val Greyscale = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })

/** A cover in the line's cut. */
@Composable
internal fun LineCover(line: DesignLine, url: String?, modifier: Modifier, corner: Dp = 10.dp, px: Int = CARD_ART_PX) {
    val shape = if (line == DesignLine.BRUTAL) RectangleShape else RoundedCornerShape(corner)
    Box(
        modifier.clip(shape).background(MaterialTheme.colorScheme.surfaceVariant)
            .then(if (line == DesignLine.BRUTAL) Modifier.border(3.dp, ink, shape) else Modifier),
    ) {
        AsyncImage(
            model = url.artworkAt(px), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize(),
            colorFilter = if (line.greyscale) Greyscale else null,
        )
    }
}

@Composable
private fun Modifier.item(item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?): Modifier =
    longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } })

@Composable
private fun sub(item: ShelfItem) = localizeCardSubtitle(item.subtitle)

@Composable
private fun Line1(text: String, size: TextUnit, modifier: Modifier = Modifier, color: Color = ink, weight: FontWeight = FontWeight.Normal, line: DesignLine, italic: Boolean = false, lines: Int = 1) =
    Text(
        text, modifier = modifier, color = color, fontSize = size, fontWeight = weight, fontFamily = line.font,
        fontStyle = if (italic) FontStyle.Italic else null, maxLines = lines, overflow = TextOverflow.Ellipsis,
        lineHeight = size * 1.25f,
    )

private fun Modifier.rule(color: Color, width: Dp, dash: FloatArray, round: Boolean = false) = drawBehind {
    drawLine(
        color, Offset(0f, size.height - width.toPx() / 2), Offset(size.width, size.height - width.toPx() / 2), width.toPx(),
        cap = if (round) StrokeCap.Round else StrokeCap.Butt, pathEffect = PathEffect.dashPathEffect(dash),
    )
}

/** One item as the line lists it. */
@Composable
internal fun LineRow(line: DesignLine, item: ShelfItem, position: Int, modifier: Modifier = Modifier) {
    val row = modifier.fillMaxWidth()
    @Composable
    fun RowScope.title(size: TextUnit, weight: FontWeight) = Column(Modifier.weight(1f)) {
        Line1(item.title, size, weight = weight, line = line)
        val s = sub(item)
        if (s.isNotBlank()) Line1(s, 12.sp, color = quiet, line = line)
    }
    when (line) {
        DesignLine.DOT -> Row(row.rule(ink.copy(alpha = 0.4f), 2.dp, floatArrayOf(1f, 18f), round = true).padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DotText("%02d".format(position + 1), 15.dp, Modifier.width(30.dp), if (position == 0) accent else ink)
            LineCover(line, item.thumbnailUrl, Modifier.size(52.dp), if (position % 2 == 0) 26.dp else 12.dp)
            title(14.sp, FontWeight.Bold)
        }
        DesignLine.BRUTAL -> Row(row.lineSurface(line, fill = BrutalBlocks[position % BrutalBlocks.size]).padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Line1(item.title, 17.sp, color = Ink, weight = FontWeight.Black, line = line)
                Line1(sub(item), 12.sp, color = Ink.copy(alpha = 0.75f), line = line)
            }
            LineCover(line, item.thumbnailUrl, Modifier.size(64.dp).rotate(if (position % 2 == 0) 5f else -5f))
        }
        else -> Row(row.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LineCover(line, item.thumbnailUrl, Modifier.size(46.dp), 14.dp)
            title(14.sp, FontWeight.SemiBold)
            Icon(if (item.videoId == null) Icons.Rounded.ChevronRight else Icons.Rounded.PlayCircle, null, tint = accent, modifier = Modifier.size(22.dp))
        }
    }
}

/** Items as a column in the line's way: what a song shelf and a Library shelf both are. */
@Composable
internal fun LineList(line: DesignLine, items: List<ShelfItem>, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?, start: Int = 0, inset: Boolean = true) {
    val frame = when (line) {
        DesignLine.DOT -> Modifier
        DesignLine.BRUTAL -> Modifier.padding(end = 5.dp)
        // The editor's screen: dark whatever the theme.
        else -> Modifier.lineSurface(line).padding(vertical = 6.dp)
    }
    Box(Modifier.padding(horizontal = if (inset) Gutter else 0.dp)) {
        Column(frame.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(if (line == DesignLine.BRUTAL) 16.dp else 0.dp)) {
            items.forEachIndexed { position, item -> LineRow(line, item, start + position, Modifier.item(item, open, hold)) }
        }
    }
}

@Composable
internal fun LineShelfRow(line: DesignLine, shelf: HomeShelf, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Column(Modifier.padding(bottom = 26.dp)) {
        LineHeading(
            line, localizeShelfTitle(shelf.title), if (line == DesignLine.DOT) 18f else 22f,
            Modifier.padding(start = Gutter, end = Gutter, top = 8.dp, bottom = 12.dp),
        )
        val perPage = if (shelf.isMostlySongs) 5 else if (line == DesignLine.BRUTAL) 3 else 4
        // The whole shelf, a full-width page at a time sideways.
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            SidewaysPages(shelf.items, perPage, maxWidth - Gutter * 2) { start, page ->
                LineList(line, page, open, hold, start, inset = false)
            }
        }
    }
}

/** A Library shelf in a line's layout. */
@Composable
internal fun LineLibraryShelf(line: DesignLine, items: List<ShelfItem>, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?, leading: (@Composable () -> Unit)?) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        leading?.let { Box(Modifier.padding(horizontal = Gutter)) { it() } }
        LineList(line, items, open, hold)
    }
}

/** How much of the first shelf an opening shows. */
private val DesignLine.shown: Int
    get() = when (this) {
        DesignLine.DOT -> DOT_HERO_COUNT
        DesignLine.BRUTAL -> 3
    }

@Composable
internal fun LineHomeHero(line: DesignLine, shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val inner = (width - Gutter * 2).coerceAtLeast(200.dp)
    Column {
        if (line == DesignLine.DOT) {
            DotHomeOpening(shelf, open, hold)
        } else {
            Column(Modifier.padding(start = Gutter, end = Gutter, top = 8.dp, bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                BrutalOpening(shelf, inner, open, hold)
            }
        }
        val rest = shelf.items.drop(line.shown)
        if (rest.isNotEmpty()) LineShelfRow(line, shelf.copy(items = rest), open, hold)
    }
}

@Composable
private fun PlayKey(line: DesignLine, item: ShelfItem?, size: Dp, open: (ShelfItem) -> Unit, modifier: Modifier = Modifier) =
    LineKey(line, Icons.Rounded.PlayArrow, item?.let { "Play ${it.title}" } ?: "Play", modifier, size, primary = true) { item?.let(open) }

@Composable
private fun ColumnScope.BrutalOpening(shelf: HomeShelf, inner: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val line = DesignLine.BRUTAL
    val lead = shelf.items.firstOrNull()
    val onAccent = MaterialTheme.colorScheme.onPrimary
    LineHeading(line, "VELORA*", 36f)
    Column(Modifier.fillMaxWidth().lineSurface(line, fill = accent).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Line1("PRESS PLAY\nON TODAY", 36.sp, color = onAccent, weight = FontWeight.Black, line = line, lines = 2)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Line1("${shelf.items.size} fresh picks", 15.sp, Modifier.weight(1f), onAccent, FontWeight.Bold, line)
            // On the accent block the key takes the page's colours, so it stays visible.
            LineKey(line, Icons.Rounded.PlayArrow, lead?.let { "Play ${it.title}" } ?: "Play", size = 56.dp) { lead?.let(open) }
        }
    }
    Row(Modifier.padding(end = 5.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        lead?.let {
            Column(Modifier.width(inner * 0.56f).lineSurface(line).item(it, open, hold).padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LineCover(line, it.thumbnailUrl, Modifier.fillMaxWidth().aspectRatio(1f))
                Line1(it.title, 14.sp, weight = FontWeight.Black, line = line)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            for (index in 1 until 3) {
                val item = shelf.items.getOrNull(index) ?: continue
                Box(
                    Modifier.fillMaxWidth().heightIn(min = inner * 0.27f).rotate(if (index == 1) 2f else -2f)
                        .lineSurface(line, fill = BrutalBlocks[if (index == 1) 0 else 2]).item(item, open, hold).padding(10.dp),
                ) { Line1(item.title.uppercase(), 15.sp, color = Ink, weight = FontWeight.Black, line = line, lines = 3) }
            }
        }
    }
}
