package com.music.bitchord.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.HEADER_ART_PX
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ROW_ART_PX
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.ShelfLayout
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.ui.components.longPressMenuClickable
import com.music.bitchord.ui.velora.LocalVeloraTheme

// Daily Feed (iOS: HomeLayoutsDailyFeed.swift): the opening as pages of nine square tiles with the
// title on the cover, then each shelf in the form that suits what it holds — songs four to a column
// with Play all, videos wide, a lone release as a feature card, mixes large, the rest as squares.

private val Gutter = 20.dp

internal enum class DailyFeedForm { SONGS, VIDEOS, FEATURE, LARGE, SQUARES }

/** What the shelf holds decides how it is drawn. */
internal fun dailyFeedForm(shelf: HomeShelf): DailyFeedForm {
    val title = shelf.title.lowercase()
    if (shelf.layout == ShelfLayout.VIDEO || "video" in title) return DailyFeedForm.VIDEOS
    if (shelf.items.size == 1) return DailyFeedForm.FEATURE
    if (shelf.items.size >= 4 && shelf.items.count { it.videoId != null } * 4 >= shelf.items.size * 3) {
        return DailyFeedForm.SONGS
    }
    if ("mix" in title || "discover" in title) return DailyFeedForm.LARGE
    return DailyFeedForm.SQUARES
}

@Composable
private fun FeedCover(url: String?, px: Int, modifier: Modifier) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        AsyncImage(model = url.artworkAt(px), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun Modifier.feedCard(item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?): Modifier =
    longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } })

/** The shelf's grey line over its bold title, with room for Play all. */
@Composable
private fun FeedHeader(shelf: HomeShelf, playAll: (() -> Unit)? = null) {
    if (shelf.title.isEmpty()) return
    Row(
        Modifier.fillMaxWidth().padding(horizontal = Gutter).padding(top = 10.dp, bottom = 12.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(Modifier.weight(1f)) {
            if (shelf.subtitle.isNotBlank()) {
                Text(
                    localizeShelfSubtitle(shelf.subtitle).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                localizeShelfTitle(shelf.title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (playAll != null) {
            Spacer(Modifier.width(12.dp))
            Text(
                "Play all",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .clip(CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f), CircleShape)
                    .clickable(onClick = playAll)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            )
        }
    }
}

/** Up to three swiped pages of nine tiles. */
@Composable
internal fun DailyFeedHero(shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val pages = shelf.items.take(27).chunked(9)
    val gap = 8.dp
    val side = (width - Gutter * 2 - gap * 2) / 3
    val pager = rememberPagerState { pages.size }
    Column(Modifier.padding(bottom = 26.dp)) {
        FeedHeader(shelf)
        HorizontalPager(state = pager, verticalAlignment = Alignment.Top) { page ->
            Column(Modifier.padding(horizontal = Gutter), verticalArrangement = Arrangement.spacedBy(gap)) {
                pages[page].chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                        row.forEach { item ->
                            Box(Modifier.size(side).clip(RoundedCornerShape(10.dp)).feedCard(item, open, hold)) {
                                FeedCover(item.thumbnailUrl, CARD_ART_PX, Modifier.fillMaxSize())
                                Box(
                                    Modifier.fillMaxSize().background(
                                        Brush.verticalGradient(0.5f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.8f)),
                                    ),
                                )
                                Text(
                                    item.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        if (pages.size > 1) {
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
                val accent = LocalVeloraTheme.current.accentColor
                repeat(pages.size) { index ->
                    Box(
                        Modifier.size(7.dp).clip(CircleShape).background(
                            if (index == pager.currentPage) accent else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.22f),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
internal fun DailyFeedRow(shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val form = dailyFeedForm(shelf)
    val play = LocalPlayShelf.current
    val playable = if (form == DailyFeedForm.SONGS || form == DailyFeedForm.VIDEOS) {
        shelf.items.filter { it.videoId != null }
    } else {
        emptyList()
    }
    Column(Modifier.padding(bottom = 26.dp)) {
        FeedHeader(shelf, playAll = play?.takeIf { playable.isNotEmpty() }?.let { { it(playable, shelf.title) } })
        when (form) {
            DailyFeedForm.SONGS -> FeedRun(shelf.items.chunked(4), 12.dp) { column ->
                Column(Modifier.width(width - Gutter * 2 - 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    column.forEach { SongLine(it, open, hold) }
                }
            }
            DailyFeedForm.VIDEOS -> FeedRun(shelf.items, 14.dp) { item ->
                val card = min(width * 0.84f, 420.dp)
                Column(Modifier.width(card).feedCard(item, open, hold)) {
                    FeedCover(item.thumbnailUrl, HEADER_ART_PX, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(10.dp)))
                    FeedCaption(item)
                }
            }
            DailyFeedForm.FEATURE -> shelf.items.firstOrNull()?.let { FeatureCard(it, width, open, hold) }
            DailyFeedForm.LARGE -> FeedRun(shelf.items, 14.dp) { SquareCard(it, min(width * 0.82f, 360.dp), open, hold) }
            DailyFeedForm.SQUARES -> FeedRun(shelf.items, 14.dp) { SquareCard(it, 164.dp, open, hold) }
        }
    }
}

@Composable
private fun <T> FeedRun(entries: List<T>, spacing: Dp, card: @Composable (T) -> Unit) {
    val state = rememberLazyListState()
    LazyRow(
        state = state,
        contentPadding = PaddingValues(horizontal = Gutter),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.Top,
        flingBehavior = rememberSnapFlingBehavior(state),
    ) {
        itemsIndexed(entries) { _, entry -> card(entry) }
    }
}

@Composable
private fun SongLine(item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f).feedCard(item, open, hold), verticalAlignment = Alignment.CenterVertically) {
            FeedCover(item.thumbnailUrl, ROW_ART_PX, Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)))
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(item.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(localizeCardSubtitle(item.subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (hold != null) {
            Icon(
                Icons.Filled.MoreVert,
                contentDescription = "More",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clip(CircleShape).clickable { hold(item) }.padding(6.dp).size(20.dp),
            )
        }
    }
}

@Composable
private fun FeedCaption(item: ShelfItem) {
    Column(Modifier.padding(top = 8.dp)) {
        Text(item.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
        val sub = localizeCardSubtitle(item.subtitle)
        if (sub.isNotBlank()) {
            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SquareCard(item: ShelfItem, side: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Column(Modifier.width(side).feedCard(item, open, hold)) {
        FeedCover(item.thumbnailUrl, if (side > 200.dp) HEADER_ART_PX else CARD_ART_PX, Modifier.size(side).clip(RoundedCornerShape(12.dp)))
        FeedCaption(item)
    }
}

@Composable
private fun FeatureCard(item: ShelfItem, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val art = (width - Gutter * 2) * 0.44f
    val ink = MaterialTheme.colorScheme.onBackground
    Row(
        Modifier
            .padding(horizontal = Gutter)
            .fillMaxWidth()
            .height(art)
            .clip(RoundedCornerShape(16.dp))
            .background(ink.copy(alpha = 0.08f))
            .feedCard(item, open, hold),
    ) {
        Column(Modifier.weight(1f).fillMaxHeight().padding(14.dp)) {
            Text(item.title, style = MaterialTheme.typography.titleMedium, color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(localizeCardSubtitle(item.subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(40.dp).clip(CircleShape).background(ink.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = ink)
            }
        }
        FeedCover(item.thumbnailUrl, HEADER_ART_PX, Modifier.size(art))
    }
}
