package com.music.bitchord.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.HEADER_ART_PX
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ROW_ART_PX
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.ui.components.longPressMenuClickable
import com.music.bitchord.ui.velora.HomeStyle

// Two Home layouts in the manner of the big streaming apps (iOS: HomeLayoutsStreaming.swift). Like the
// others they draw the feed HomeScreen loads, in its order, with the same open and menu actions, and
// follow the theme. Nothing here moves by itself.
//
// - Top Picks: the first shelf as tall picture cards with their text at the foot, the rest as rows of
//   square covers with the title and artist under each, every shelf headed "Title ›".
// - Quick Picks: song rows four to a column, paged sideways; collections as a two-row grid of small
//   covers; the rest as larger squares. Every heading carries a small label above it.

private val Gutter = 20.dp

/** The two streaming-style layouts, drawn by this file. */
internal val HomeStyle.isStreaming: Boolean get() = this == HomeStyle.TOP_PICKS || this == HomeStyle.QUICK_PICKS

/** Whether the shelf is songs (things that play) rather than albums, playlists or artists. */
internal val HomeShelf.isMostlySongs: Boolean get() = items.isNotEmpty() && items.count { it.videoId != null } * 2 > items.size

@Composable
private fun StreamCover(url: String?, px: Int, modifier: Modifier) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        AsyncImage(model = url.artworkAt(px), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun Modifier.tile(item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?): Modifier =
    longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } })

// MARK: - Headings

@Composable
private fun StreamingHeader(style: HomeStyle, shelf: HomeShelf) {
    val onBg = MaterialTheme.colorScheme.onBackground
    Column(Modifier.fillMaxWidth().padding(horizontal = Gutter).padding(top = 8.dp, bottom = 10.dp)) {
        if (style == HomeStyle.TOP_PICKS) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(localizeShelfTitle(shelf.title), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = onBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
            }
        } else {
            if (shelf.subtitle.isNotBlank()) {
                Text(localizeShelfSubtitle(shelf.subtitle).uppercase(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Text(localizeShelfTitle(shelf.title), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = onBg, maxLines = 2)
        }
    }
}

// MARK: - Rows

@Composable
internal fun StreamingRow(style: HomeStyle, shelf: HomeShelf, index: Int, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Column(Modifier.padding(bottom = 26.dp)) {
        StreamingHeader(style, shelf)
        when {
            style == HomeStyle.TOP_PICKS -> Squares(shelf.items, 150.dp, 8.dp, 12.dp, open, hold)
            shelf.isMostlySongs -> SongColumns(shelf.items, width, open, hold)
            index % 2 == 0 -> SmallCoverGrid(shelf.items, open, hold)
            else -> Squares(shelf.items, 168.dp, 6.dp, 14.dp, open, hold)
        }
    }
}

@Composable
private fun Squares(items: List<ShelfItem>, side: Dp, corner: Dp, spacing: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    LazyRow(contentPadding = PaddingValues(horizontal = Gutter), horizontalArrangement = Arrangement.spacedBy(spacing), verticalAlignment = Alignment.Top) {
        itemsIndexed(items) { _, item ->
            Column(Modifier.width(side).tile(item, open, hold)) {
                StreamCover(item.thumbnailUrl, CARD_ART_PX, Modifier.size(side).clip(RoundedCornerShape(corner))
                    .border(0.5.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f), RoundedCornerShape(corner)))
                Spacer(Modifier.height(6.dp))
                Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onBackground)
                val sub = localizeCardSubtitle(item.subtitle)
                if (sub.isNotBlank()) Text(sub, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Songs four to a column, the columns paged sideways with the next one peeking in. */
@Composable
private fun SongColumns(items: List<ShelfItem>, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    SidewaysPages(items, 4, width - Gutter * 2 - 28.dp, spacing = 16.dp) { _, page ->
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            page.forEach { item ->
                Row(Modifier.fillMaxWidth().tile(item, open, hold), verticalAlignment = Alignment.CenterVertically) {
                    StreamCover(item.thumbnailUrl, ROW_ART_PX, Modifier.size(52.dp).clip(RoundedCornerShape(4.dp)))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onBackground)
                        Text(localizeCardSubtitle(item.subtitle), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (hold != null) {
                        IconButton(onClick = { hold(item) }, modifier = Modifier.size(40.dp, 48.dp)) {
                            Icon(Icons.Rounded.MoreVert, "More for ${item.title}", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

/** Small covers in two rows, sliding sideways together. */
@Composable
private fun SmallCoverGrid(items: List<ShelfItem>, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val side = 104.dp
    LazyHorizontalGrid(
        rows = GridCells.Fixed(2),
        contentPadding = PaddingValues(horizontal = Gutter),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().height((side + 40.dp) * 2 + 12.dp),
    ) {
        items(items.size) { i ->
            val item = items[i]
            Column(Modifier.width(side).height(side + 40.dp).tile(item, open, hold)) {
                StreamCover(item.thumbnailUrl, CARD_ART_PX, Modifier.size(side).clip(RoundedCornerShape(6.dp)))
                Text(item.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 5.dp))
            }
        }
    }
}

// MARK: - Heroes

@Composable
internal fun StreamingHero(style: HomeStyle, shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Column(Modifier.padding(bottom = 26.dp)) {
        if (style == HomeStyle.TOP_PICKS) {
            Text(localizeShelfTitle(shelf.title), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = Gutter).padding(top = 8.dp, bottom = 10.dp))
            Picks(shelf, width, open, hold)
        } else {
            StreamingHeader(style, shelf)
            SongColumns(shelf.items, width, open, hold)
        }
    }
}

/** Tall picture cards: the cover filling the card, the kind, title and credit at its foot. */
@Composable
private fun Picks(shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val cardW = ((width - Gutter * 2) * 0.66f).coerceAtMost(260.dp)
    val cardH = cardW * 1.34f
    val eyebrow = shelf.subtitle.takeIf { it.isNotBlank() }?.let { localizeShelfSubtitle(it) }
    val state = rememberLazyListState()
    LazyRow(
        state = state,
        contentPadding = PaddingValues(horizontal = Gutter),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        flingBehavior = rememberSnapFlingBehavior(state),
    ) {
        itemsIndexed(shelf.items) { _, item -> PickCard(item, eyebrow, cardW, cardH, Modifier.tile(item, open, hold)) }
    }
}

/**
 * One Top Picks card. The foot takes the cover's own colour: a small copy of the cover stretched and
 * blurred under the text, so every card is tinted by its picture.
 */
@Composable
private fun PickCard(item: ShelfItem, eyebrow: String?, w: Dp, h: Dp, modifier: Modifier) {
    val shape = RoundedCornerShape(12.dp)
    Column(modifier.size(w, h).clip(shape).border(0.5.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f), shape)) {
        StreamCover(item.thumbnailUrl, HEADER_ART_PX, Modifier.size(w))
        Box(Modifier.fillMaxWidth().weight(1f)) {
            AsyncImage(
                model = item.thumbnailUrl.artworkAt(48), contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize().graphicsLayer { scaleY = -1f }.blur(18.dp),
            )
            Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.28f)))
            Column(Modifier.align(Alignment.CenterStart).padding(horizontal = 14.dp)) {
                if (eyebrow != null) Text(eyebrow, fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(item.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                val sub = localizeCardSubtitle(item.subtitle)
                if (sub.isNotBlank()) Text(sub, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
