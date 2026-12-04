package com.music.bitchord.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.HEADER_ART_PX
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.ui.components.longPressMenuClickable
import com.music.bitchord.ui.velora.Eyebrow
import com.music.bitchord.ui.velora.HomeStyle
import com.music.bitchord.ui.velora.LocalVeloraTheme
import com.music.bitchord.ui.velora.displayStyle
import java.text.DateFormat
import java.util.Date
import kotlin.math.abs

// The six object layouts (iOS: HomeLayoutsObjects.swift): each draws the Home feed as a physical
// thing. Same feed, same order, same open and hold actions; each follows the theme. Nothing moves
// on a clock: the deck and the dial follow the scroll position only, read inside the layer.
//
// - Gallery Wall: covers in matted frames of mixed sizes, each with a placard.
// - Record Crate: sleeves with the disc half out, flipped through sideways.
// - Card Deck: each shelf a deck, the top card large, the next ones stacked behind.
// - Polaroid Wall: instant photos at a slight tilt, captioned by hand.
// - Radio Dial: a tuning scale with the cover under the needle large, then numbered presets.
// - Timeline: every shelf a stop on a thin rail running down the page.

private val Gutter = 20.dp
private val RailInset = 26.dp
private val RailX = 6.dp

internal val HomeStyle.isObject: Boolean
    get() = when (this) {
        HomeStyle.GALLERY_WALL, HomeStyle.RECORD_CRATE, HomeStyle.CARD_DECK,
        HomeStyle.POLAROID_WALL, HomeStyle.RADIO_DIAL, HomeStyle.TIMELINE -> true
        else -> false
    }

/** Top Picks in an object layout: the cards its own shelves use. */
internal fun HomeStyle.objectTopPickForm(count: Int): TopPickForm {
    val header: @Composable (String) -> Unit = { title -> ObjectHeader(this, HomeShelf(title, emptyList()), 0, count) }
    return when (this) {
        HomeStyle.GALLERY_WALL -> TopPickForm({ 132.dp }, 132f / 160f, RoundedCornerShape(2.dp), spacing = 18.dp, captionBelow = true, header = header)
        HomeStyle.RECORD_CRATE -> TopPickForm({ 132.dp }, 1f, RoundedCornerShape(3.dp), captionBelow = true, header = header)
        HomeStyle.CARD_DECK -> TopPickForm({ w -> (w - Gutter * 2) * 0.84f }, 1f / 0.6f, RoundedCornerShape(22.dp), header = header)
        HomeStyle.POLAROID_WALL -> TopPickForm({ 132.dp }, 1f, RoundedCornerShape(2.dp), spacing = 16.dp, captionBelow = true, header = header)
        HomeStyle.RADIO_DIAL -> TopPickForm({ 108.dp }, 1f, RoundedCornerShape(14.dp), spacing = 12.dp, captionBelow = true, header = header)
        else -> TopPickForm({ 124.dp }, 1f, RoundedCornerShape(12.dp), spacing = 12.dp, gutter = Gutter + RailInset, captionBelow = true, header = header)
    }
}

@Composable
private fun Cover(url: String?, px: Int, modifier: Modifier) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        AsyncImage(model = url.artworkAt(px), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun Modifier.card(item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?): Modifier =
    longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } })

@Composable
private fun Caption(item: ShelfItem, width: Dp, centred: Boolean = false) {
    Column(Modifier.width(width).padding(top = 8.dp), horizontalAlignment = if (centred) Alignment.CenterHorizontally else Alignment.Start) {
        Text(item.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onBackground)
        val sub = localizeCardSubtitle(item.subtitle)
        if (sub.isNotBlank()) Text(sub, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Polaroid Wall's hand. */
private val Handwritten = FontFamily.Cursive

// MARK: - Pieces

/** Gallery Wall: a thin dark moulding, a pale mat, the cover inset; a placard below. */
@Composable
private fun FramedPiece(item: ShelfItem, w: Dp, h: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?, px: Int = CARD_ART_PX) {
    val mat = maxOf(6.dp, w * 0.07f)
    Column(Modifier.width(w).card(item, open, hold)) {
        Box(Modifier.size(w, h).shadow(8.dp).background(Color(0xFF1F1F1F)).padding(3.dp).background(Color(0xFFF5F5F5)).padding(mat)) {
            Cover(item.thumbnailUrl, px, Modifier.fillMaxSize())
        }
        Caption(item, w)
    }
}

/** Record Crate: the vinyl, grooves, a label in the theme's accent and a rim catching the light. */
@Composable
private fun Disc(side: Dp, modifier: Modifier = Modifier) {
    val label = LocalVeloraTheme.current.accentColor
    Canvas(modifier.size(side)) {
        val r = size.minDimension / 2
        drawCircle(Brush.radialGradient(listOf(Color(0xFF2E2E2E), Color(0xFF0A0A0A)), center, r), r)
        listOf(0.88f, 0.74f, 0.6f).forEach { drawCircle(Color.White.copy(alpha = 0.08f), r * it, style = Stroke(0.7.dp.toPx())) }
        drawCircle(label, r * 0.34f)
        drawCircle(Color.Black, r * 0.04f)
        drawCircle(
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.06f)), Offset(size.width, 0f), Offset(0f, size.height)),
            r - 0.5.dp.toPx(), style = Stroke(1.dp.toPx()),
        )
    }
}

/** Record Crate: the sleeve with its disc half out to the right. */
@Composable
private fun Sleeve(item: ShelfItem, side: Dp, px: Int = CARD_ART_PX) {
    Box(Modifier.size(side * 1.32f, side)) {
        Disc(side * 0.94f, Modifier.align(Alignment.CenterStart).offset(x = side * 0.36f))
        Cover(item.thumbnailUrl, px, Modifier.size(side).shadow(6.dp, RoundedCornerShape(3.dp)).clip(RoundedCornerShape(3.dp)))
    }
}

/** Polaroid Wall: an instant photo, the caption in the wide white strip. */
@Composable
private fun Polaroid(item: ShelfItem, w: Dp, tilt: Float, modifier: Modifier = Modifier, px: Int = CARD_ART_PX) {
    val pad = w * 0.06f
    Column(
        modifier.rotate(tilt).width(w).shadow(6.dp).background(Color(0xFFF7F7F7)).padding(start = pad, end = pad, top = pad, bottom = pad * 0.4f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Cover(item.thumbnailUrl, px, Modifier.size(w - pad * 2))
        Box(Modifier.width(w - pad * 2).height(w * 0.2f), contentAlignment = Alignment.Center) {
            Text(
                item.title, fontFamily = Handwritten, fontWeight = FontWeight.Bold, fontSize = maxOf(12f, w.value * 0.085f).sp,
                color = Color(0xFF292929), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            )
        }
    }
}

/** The tilt each position takes: a hand pinning them up, never the same twice in a row. */
private fun polaroidTilt(position: Int) = floatArrayOf(-3f, 2.5f, -1.5f, 3f, -2.5f, 1.5f)[position % 6]

/** Card Deck: one card, the cover filling it, its text on a scrim at the foot. */
@Composable
private fun DeckCard(item: ShelfItem, w: Dp, h: Dp, titleSize: TextUnit, modifier: Modifier = Modifier) {
    Box(modifier.size(w, h).shadow(10.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))) {
        Cover(item.thumbnailUrl, HEADER_ART_PX, Modifier.fillMaxSize())
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))))
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 40.dp),
        ) {
            Text(item.title, color = Color.White, fontSize = titleSize, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = titleSize * 1.15f)
            val sub = localizeCardSubtitle(item.subtitle)
            if (sub.isNotBlank()) Text(sub, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/**
 * Card Deck: the deck pages one card at a time; the cards beside the top one sink and turn a little
 * with the scroll (read in the layer), and two card edges show under the top as the rest of the deck.
 */
@Composable
private fun DeckStage(items: List<ShelfItem>, cardW: Dp, cardH: Dp, width: Dp, titleSize: TextUnit, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val ink = MaterialTheme.colorScheme.onBackground
    val state = rememberLazyListState()
    Box(Modifier.fillMaxWidth().height(cardH + 26.dp), contentAlignment = Alignment.TopCenter) {
        if (items.size > 1) {
            for (depth in 0..1) {
                val d = 2 - depth
                Box(
                    Modifier.offset(y = 11.dp * d).size(cardW * (1f - 0.07f * d), cardH).clip(RoundedCornerShape(22.dp))
                        .background(ink.copy(alpha = if (depth == 0) 0.09f else 0.16f))
                        .border(0.5.dp, ink.copy(alpha = 0.12f), RoundedCornerShape(22.dp)),
                )
            }
        }
        LazyRow(
            state = state,
            contentPadding = PaddingValues(horizontal = (width - cardW) / 2),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            flingBehavior = rememberSnapFlingBehavior(state),
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth().height(cardH + 26.dp),
        ) {
            itemsIndexed(items) { index, item ->
                DeckCard(
                    item, cardW, cardH, titleSize,
                    Modifier
                        .graphicsLayer {
                            val info = state.layoutInfo
                            val me = info.visibleItemsInfo.firstOrNull { it.index == index }
                            val mid = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                            val phase = me?.let { ((it.offset + it.size / 2f) - mid) / it.size }?.coerceIn(-1f, 1f) ?: 0f
                            val s = 1f - abs(phase) * 0.08f
                            scaleX = s; scaleY = s
                            translationY = abs(phase) * 16.dp.toPx()
                            rotationZ = phase * 3f
                        }
                        .card(item, open, hold),
                )
            }
        }
    }
}

/** Radio Dial: a tuning scale with a needle at the centre, in the theme's accent. */
@Composable
private fun DialScale(modifier: Modifier) {
    val accent = LocalVeloraTheme.current.accentColor
    val ink = MaterialTheme.colorScheme.onBackground
    Canvas(modifier) {
        val step = 8.dp.toPx()
        var x = (size.width % step) / 2
        var n = 0
        while (x <= size.width) {
            val tall = n % 5 == 0
            val h = size.height * if (tall) 0.55f else 0.3f
            drawRect(ink.copy(alpha = if (tall) 0.45f else 0.25f), Offset(x - 0.5f, size.height - h), Size(1.dp.toPx(), h))
            x += step; n++
        }
        val mid = size.width / 2
        drawRect(accent, Offset(mid - 1.dp.toPx(), 0f), Size(2.dp.toPx(), size.height))
        drawPath(Path().apply {
            moveTo(mid - 6.dp.toPx(), 0f); lineTo(mid + 6.dp.toPx(), 0f); lineTo(mid, 8.dp.toPx()); close()
        }, accent)
    }
}

/** Timeline: the dot marking a stop on the rail. */
@Composable
private fun RailStop(hollow: Boolean, modifier: Modifier = Modifier) {
    val accent = LocalVeloraTheme.current.accentColor
    Box(
        modifier.offset(x = RailX - 6.5.dp).size(13.dp).clip(CircleShape)
            .background(if (hollow) Color.Transparent else accent).border(2.5.dp, accent, CircleShape),
    )
}

/** Timeline: the rail down the leading edge behind a shelf. */
@Composable
private fun Modifier.rail(top: Dp = 0.dp): Modifier {
    val accent = LocalVeloraTheme.current.accentColor
    return drawBehind {
        drawRect(accent.copy(alpha = 0.35f), Offset((Gutter + RailX - 1.dp).toPx(), top.toPx()), Size(2.dp.toPx(), size.height - top.toPx()))
    }
}

// MARK: - Headings

@Composable
internal fun ObjectHeader(style: HomeStyle, shelf: HomeShelf, index: Int, count: Int = shelf.items.size) {
    val accent = LocalVeloraTheme.current.accentColor
    val title = localizeShelfTitle(shelf.title)
    val subtitle = shelf.subtitle.takeIf { it.isNotBlank() }?.let { localizeShelfSubtitle(it) }
    val onBg = MaterialTheme.colorScheme.onBackground
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    val mono = FontFamily.Monospace
    Box(Modifier.fillMaxWidth().padding(horizontal = Gutter).padding(top = 10.dp, bottom = 12.dp)) {
        when (style) {
            HomeStyle.GALLERY_WALL -> Column {
                Eyebrow("Room ${index + 1}", accent)
                Text(title, style = displayStyle(22.sp, FontWeight.SemiBold), color = onBg, maxLines = 2)
                subtitle?.let { Text(it, fontSize = 12.sp, fontStyle = FontStyle.Italic, color = secondary, maxLines = 1) }
            }
            HomeStyle.RECORD_CRATE, HomeStyle.RADIO_DIAL -> Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    (if (style == HomeStyle.RECORD_CRATE) "LP %02d" else "CH %02d").format(index + 1),
                    fontFamily = mono, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = accent, modifier = Modifier.padding(bottom = 3.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = onBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            HomeStyle.CARD_DECK -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = onBg, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (count > 0) Text(
                    "$count cards", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = secondary,
                    modifier = Modifier.clip(CircleShape).background(onBg.copy(alpha = 0.08f)).padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
            HomeStyle.POLAROID_WALL -> Column {
                Text(title, fontFamily = Handwritten, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = onBg, maxLines = 1)
                subtitle?.let { Text(it, fontSize = 12.sp, color = secondary, maxLines = 1) }
            }
            else -> Box { // Timeline: a stop on the rail.
                Column(Modifier.padding(start = RailInset)) {
                    Eyebrow("Stop ${index + 1}", accent)
                    Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = onBg, maxLines = 2)
                    subtitle?.let { Text(it, fontSize = 12.sp, color = secondary, maxLines = 1) }
                }
                RailStop(hollow = false, Modifier.padding(top = 2.dp))
            }
        }
    }
}

// MARK: - Rows

@Composable
internal fun ObjectRow(style: HomeStyle, shelf: HomeShelf, index: Int, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Column(Modifier.then(if (style == HomeStyle.TIMELINE) Modifier.rail() else Modifier).padding(bottom = 26.dp)) {
        ObjectHeader(style, shelf, index)
        ObjectRun(style, shelf.items, width, open, hold)
    }
}

/** The sideways run of a shelf in an object layout (also the rest of a hero's shelf). */
@Composable
private fun ObjectRun(style: HomeStyle, items: List<ShelfItem>, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val accent = LocalVeloraTheme.current.accentColor
    val inner = width - Gutter * 2
    when (style) {
        HomeStyle.GALLERY_WALL -> Run(items, 18.dp) { position, item ->
            val (w, h) = listOf(124.dp to 156.dp, 140.dp to 140.dp, 176.dp to 128.dp)[position % 3]
            FramedPiece(item, w, h, open, hold)
        }
        HomeStyle.RECORD_CRATE -> Run(items, 14.dp) { _, item ->
            Column(Modifier.card(item, open, hold)) {
                Sleeve(item, 118.dp)
                Caption(item, 118.dp)
            }
        }
        HomeStyle.CARD_DECK -> DeckStage(items, inner * 0.84f, inner * 0.6f, width, 20.sp, open, hold)
        HomeStyle.POLAROID_WALL -> Run(items, 16.dp) { position, item ->
            Polaroid(item, 138.dp, polaroidTilt(position), Modifier.padding(vertical = 10.dp).card(item, open, hold))
        }
        HomeStyle.RADIO_DIAL -> Run(items, 12.dp) { position, item ->
            Column(Modifier.card(item, open, hold)) {
                Box(Modifier.size(108.dp).clip(RoundedCornerShape(14.dp))) {
                    Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.fillMaxSize())
                    Text(
                        "${position + 1}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(6.dp).widthIn(min = 22.dp).clip(CircleShape).background(accent).padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Caption(item, 108.dp)
            }
        }
        else -> Run(items, 12.dp, start = Gutter + RailInset) { _, item -> // Timeline
            Column(Modifier.card(item, open, hold)) {
                Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.size(124.dp).clip(RoundedCornerShape(12.dp)))
                Caption(item, 124.dp)
            }
        }
    }
}

@Composable
private fun Run(items: List<ShelfItem>, spacing: Dp, start: Dp = Gutter, card: @Composable (Int, ShelfItem) -> Unit) {
    val state = rememberLazyListState()
    LazyRow(
        state = state,
        contentPadding = PaddingValues(start = start, end = Gutter),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.Top,
        flingBehavior = rememberSnapFlingBehavior(state),
    ) {
        itemsIndexed(items, key = { i, it -> (it.videoId ?: it.browseId ?: it.title) + i }) { position, item -> card(position, item) }
    }
}

// MARK: - Heroes

@Composable
internal fun ObjectHero(style: HomeStyle, shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val accent = LocalVeloraTheme.current.accentColor
    val onBg = MaterialTheme.colorScheme.onBackground
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    val items = shelf.items
    val first = items.first()
    val inner = width - Gutter * 2
    val title = localizeShelfTitle(shelf.title)
    @Composable
    fun rest(after: Int) { if (items.size > after) ObjectRun(style, items.drop(after), width, open, hold) }

    Column(Modifier.then(if (style == HomeStyle.TIMELINE) Modifier.rail(top = 16.dp) else Modifier).padding(bottom = 26.dp)) {
        when (style) {
            HomeStyle.GALLERY_WALL -> {
                // An exhibition: one large piece and two smaller beside it, then the rest of the room.
                Column(Modifier.padding(horizontal = Gutter)) {
                    Eyebrow("Now showing", accent)
                    Text(title, style = displayStyle(30.sp, FontWeight.SemiBold), color = onBg, maxLines = 2)
                }
                Spacer(Modifier.height(18.dp))
                val gap = 16.dp
                val big = (inner - gap) * 0.6f
                val small = inner - gap - big
                Row(Modifier.padding(horizontal = Gutter), horizontalArrangement = Arrangement.spacedBy(gap)) {
                    FramedPiece(first, big, big * 1.25f, open, hold, HEADER_ART_PX)
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        items.drop(1).take(2).forEach { FramedPiece(it, small, small * 0.92f, open, hold) }
                    }
                }
                Spacer(Modifier.height(18.dp))
                rest(3)
            }
            HomeStyle.RECORD_CRATE -> {
                // Now spinning: one large sleeve, the disc out, then the rest of the crate.
                Column(Modifier.padding(horizontal = Gutter)) {
                    Eyebrow("Now spinning", accent)
                    Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = onBg, maxLines = 2)
                }
                Spacer(Modifier.height(14.dp))
                Column(Modifier.padding(horizontal = Gutter).card(first, open, hold)) {
                    Sleeve(first, inner * 0.68f, HEADER_ART_PX)
                    Spacer(Modifier.height(10.dp))
                    Text(first.title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = onBg, maxLines = 2)
                    val sub = localizeCardSubtitle(first.subtitle)
                    if (sub.isNotBlank()) Text(sub, fontSize = 15.sp, color = secondary, maxLines = 1)
                }
                Spacer(Modifier.height(14.dp))
                rest(1)
            }
            HomeStyle.CARD_DECK -> {
                Row(Modifier.padding(horizontal = Gutter).padding(bottom = 12.dp), verticalAlignment = Alignment.Bottom) {
                    Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = onBg, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text("${items.size} cards", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = secondary)
                }
                DeckStage(items, inner, inner * 1.08f, width, 26.sp, open, hold)
            }
            HomeStyle.POLAROID_WALL -> {
                // Three instant photos scattered on the wall, then the rest in a row.
                Text(title, fontFamily = Handwritten, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = onBg, maxLines = 1,
                    modifier = Modifier.padding(horizontal = Gutter))
                Spacer(Modifier.height(10.dp))
                val front = inner * 0.6f
                val back = inner * 0.46f
                Box(Modifier.fillMaxWidth().height(front * 1.2f + 36.dp), contentAlignment = Alignment.TopCenter) {
                    if (items.size >= 3) {
                        Polaroid(items[1], back, -8f, Modifier.offset(x = -inner * 0.24f, y = 18.dp).card(items[1], open, hold))
                        Polaroid(items[2], back, 7f, Modifier.offset(x = inner * 0.24f, y = 26.dp).card(items[2], open, hold))
                    }
                    Polaroid(first, front, -2f, Modifier.zIndex(1f).card(first, open, hold), HEADER_ART_PX)
                }
                rest(if (items.size >= 3) 3 else 1)
            }
            HomeStyle.RADIO_DIAL -> RadioStage(shelf, width, open, hold)
            else -> {
                // Now: the rail starts here with a hollow stop, a wide card, then the rest of the shelf.
                Box(Modifier.padding(horizontal = Gutter)) {
                    Column(Modifier.padding(start = RailInset)) {
                        Eyebrow("Now · " + DateFormat.getTimeInstance(DateFormat.SHORT).format(Date()), accent)
                        Text(title, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = onBg, maxLines = 2)
                    }
                    RailStop(hollow = true, Modifier.padding(top = 2.dp))
                }
                Spacer(Modifier.height(14.dp))
                val cardW = inner - RailInset
                DeckCard(first, cardW, cardW * 0.62f, 22.sp, Modifier.padding(start = Gutter + RailInset).card(first, open, hold))
                Spacer(Modifier.height(14.dp))
                rest(1)
            }
        }
    }
}

/**
 * Radio Dial's stage: the cover under the needle large, its neighbours smaller to each side; the
 * scale and needle stay put while the covers pass under them. Read in the layer, as Coverflow.
 */
@Composable
private fun RadioStage(shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val accent = LocalVeloraTheme.current.accentColor
    val onBg = MaterialTheme.colorScheme.onBackground
    val items = shelf.items
    val side = minOf((width - Gutter * 2) * 0.58f, 250.dp)
    val state = rememberLazyListState()
    val centred by remember {
        derivedStateOf {
            val info = state.layoutInfo
            val mid = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - mid) }?.index ?: 0
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = Gutter).padding(bottom = 12.dp), verticalAlignment = Alignment.Bottom) {
            Text("ON AIR", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = accent, modifier = Modifier.padding(bottom = 4.dp))
            Spacer(Modifier.width(10.dp))
            Text(localizeShelfTitle(shelf.title), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = onBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        LazyRow(
            state = state,
            contentPadding = PaddingValues(horizontal = (width - side) / 2),
            horizontalArrangement = Arrangement.spacedBy(-side * 0.1f),
            flingBehavior = rememberSnapFlingBehavior(state),
            modifier = Modifier.height(side),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            itemsIndexed(items) { index, item ->
                Box(
                    Modifier
                        .size(side)
                        .graphicsLayer {
                            val info = state.layoutInfo
                            val me = info.visibleItemsInfo.firstOrNull { it.index == index }
                            val mid = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                            val phase = me?.let { ((it.offset + it.size / 2f) - mid) / it.size }?.coerceIn(-1f, 1f) ?: 0f
                            val s = 1f - abs(phase) * 0.4f
                            scaleX = s; scaleY = s
                            alpha = 1f - abs(phase) * 0.45f
                        }
                        .zIndex(if (index == centred) 1f else 0f)
                        .shadow(10.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .card(item, open, hold),
                ) { Cover(item.thumbnailUrl, HEADER_ART_PX, Modifier.fillMaxSize()) }
            }
        }
        Spacer(Modifier.height(12.dp))
        DialScale(Modifier.padding(horizontal = Gutter).fillMaxWidth().height(30.dp))
        Spacer(Modifier.height(12.dp))
        val current = items.getOrElse(centred) { items.first() }
        Text(current.title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, color = onBg, modifier = Modifier.padding(horizontal = Gutter))
        Text(localizeCardSubtitle(current.subtitle), fontSize = 15.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = Gutter))
    }
}
