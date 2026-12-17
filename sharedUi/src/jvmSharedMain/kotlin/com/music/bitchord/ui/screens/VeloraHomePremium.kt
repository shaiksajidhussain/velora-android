package com.music.bitchord.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.music.bitchord.ui.velora.Eyebrow
import com.music.bitchord.ui.velora.HomeStyle
import com.music.bitchord.ui.velora.LocalVeloraTheme
import com.music.bitchord.ui.velora.displayStyle
import kotlin.math.abs

// The four premium Home layouts (iOS: HomeLayoutsPremium.swift). Same feed, same order, same open
// and hold actions; each changes how Home is moved through, not only how it looks. Nothing moves
// on a clock.
//
// - Spotlight: one shelf at a time. Tabs switch shelves; the covers page under a light on a stage.

private val Gutter = 20.dp

internal val HomeStyle.isPremium: Boolean
    get() = this == HomeStyle.SPOTLIGHT

/** Spotlight draws the whole feed itself: its tabs need every shelf. */
internal val HomeStyle.drawsWholeFeed: Boolean get() = this == HomeStyle.SPOTLIGHT

/** No layout settles the page on a shelf's opening any more; every one scrolls freely. */
val HomeStyle.snapsToShelves: Boolean get() = false

@Composable
private fun Plate(url: String?, px: Int, modifier: Modifier) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        AsyncImage(model = url.artworkAt(px), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun Modifier.tap(item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?): Modifier =
    longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } })

// MARK: - Headers

@Composable
private fun PremiumHeader(style: HomeStyle, shelf: HomeShelf, index: Int) {
    val onBg = MaterialTheme.colorScheme.onBackground
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = LocalVeloraTheme.current.accentColor
    val title = localizeShelfTitle(shelf.title)
    Column(Modifier.fillMaxWidth().padding(horizontal = Gutter).padding(top = 10.dp, bottom = 12.dp)) {
        when (style) {
            else -> Text(title, color = onBg, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

// MARK: - Rows and heroes

@Composable
internal fun PremiumRow(style: HomeStyle, shelf: HomeShelf, index: Int, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Column(Modifier.padding(bottom = 26.dp)) {
        when (style) {
            else -> { PremiumHeader(style, shelf, index); PlainRow(shelf.items, open, hold) }
        }
    }
}

@Composable
internal fun PremiumHero(style: HomeStyle, shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Column(Modifier.padding(bottom = 26.dp)) {
        when (style) {
            else -> { PremiumHeader(style, shelf, 0); PlainRow(shelf.items, open, hold) }
        }
    }
}

@Composable
private fun PlainRow(items: List<ShelfItem>, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    LazyRow(contentPadding = PaddingValues(horizontal = Gutter), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        itemsIndexed(items) { _, item ->
            Column(Modifier.width(120.dp).tap(item, open, hold)) {
                Plate(item.thumbnailUrl, CARD_ART_PX, Modifier.size(120.dp).clip(RoundedCornerShape(14.dp)))
                Text(item.title, color = MaterialTheme.colorScheme.onBackground, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

// MARK: - Spotlight

/** Spotlight: the feed's shelves as tabs; the chosen one on a stage, the covers paged under a light. */
@Composable
internal fun SpotlightFeed(shelves: List<HomeShelf>, width: Dp, onItemClick: (ShelfItem, String) -> Unit, hold: ((ShelfItem) -> Unit)?, onNearEnd: () -> Unit) {
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val index = selected.coerceIn(0, (shelves.size - 1).coerceAtLeast(0))
    val accent = LocalVeloraTheme.current.accentColor
    val onBg = MaterialTheme.colorScheme.onBackground
    val inner = width - Gutter * 2
    LaunchedEffect(index, shelves.size) { if (index >= shelves.size - 3) onNearEnd() }
    Column(verticalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.padding(top = 4.dp, bottom = 26.dp)) {
        val tabs = rememberLazyListState()
        LazyRow(state = tabs, contentPadding = PaddingValues(horizontal = Gutter), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(shelves) { position, shelf ->
                val on = position == index
                Text(
                    localizeShelfTitle(shelf.title), maxLines = 1,
                    color = if (on) Color.White else onBg, fontSize = 14.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(if (on) accent else onBg.copy(alpha = 0.07f))
                        .longPressMenuClickable(onClick = { selected = position }, onLongClick = null)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                )
            }
        }
        if (shelves.isNotEmpty()) Crossfade(targetState = index, label = "spotlight") { at ->
            val shelf = shelves[at]
            val open: (ShelfItem) -> Unit = { onItemClick(it, shelf.title) }
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                val side = inner * 0.74f
                val stage = rememberLazyListState()
                val centred by remember { derivedStateOf {
                    val info = stage.layoutInfo
                    val mid = (info.viewportStartOffset + info.viewportEndOffset) / 2
                    info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - mid) }?.index ?: 0
                } }
                Box(Modifier.fillMaxWidth().height(side + 40.dp).background(Brush.radialGradient(listOf(accent.copy(alpha = 0.35f), Color.Transparent)))) {
                    LazyRow(
                        state = stage, flingBehavior = rememberSnapFlingBehavior(stage),
                        contentPadding = PaddingValues(horizontal = (width - side) / 2, vertical = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        itemsIndexed(shelf.items) { i, item ->
                            Plate(item.thumbnailUrl, HEADER_ART_PX, Modifier.size(side)
                                .graphicsLayer {
                                    val info = stage.layoutInfo
                                    val me = info.visibleItemsInfo.firstOrNull { it.index == i }
                                    val mid = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                                    val phase = me?.let { ((it.offset + it.size / 2f) - mid) / it.size }?.coerceIn(-1f, 1f) ?: 0f
                                    val s = 1f - abs(phase) * 0.16f
                                    scaleX = s; scaleY = s; alpha = 1f - abs(phase) * 0.45f
                                }
                                .shadow(14.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).tap(item, open, hold))
                        }
                    }
                }
                shelf.items.getOrNull(centred)?.let { current ->
                    Column(Modifier.fillMaxWidth().padding(horizontal = Gutter), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(current.title, color = onBg, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, textAlign = TextAlign.Center)
                        val sub = localizeCardSubtitle(current.subtitle)
                        if (sub.isNotBlank()) Text(sub, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, maxLines = 1)
                    }
                }
                val rest = shelf.items.drop(1).take(9)
                if (rest.isNotEmpty()) {
                    Text("More in ${localizeShelfTitle(shelf.title)}", color = onBg, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = Gutter))
                    val cell = (inner - 20.dp) / 3
                    Column(Modifier.padding(horizontal = Gutter), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        rest.chunked(3).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                row.forEach { item ->
                                    Column(Modifier.width(cell).tap(item, open, hold)) {
                                        Plate(item.thumbnailUrl, CARD_ART_PX, Modifier.size(cell).clip(RoundedCornerShape(12.dp)))
                                        Text(item.title, color = onBg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 5.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
