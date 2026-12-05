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
// - Chapters: every shelf a numbered chapter, and the page settles on a chapter's opening.
// - Typeset: titles set large like a type specimen; the covers are small plates beside them.
// - Glass Gallery: every shelf on a glass slab tinted by its own cover, two rows deep.

private val Gutter = 20.dp

internal val HomeStyle.isPremium: Boolean
    get() = this == HomeStyle.SPOTLIGHT || this == HomeStyle.CHAPTERS || this == HomeStyle.TYPESET || this == HomeStyle.GLASS_GALLERY

/** Spotlight draws the whole feed itself: its tabs need every shelf. */
internal val HomeStyle.drawsWholeFeed: Boolean get() = this == HomeStyle.SPOTLIGHT

/** Chapters settles the page on each shelf's opening. */
val HomeStyle.snapsToShelves: Boolean get() = this == HomeStyle.CHAPTERS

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
            HomeStyle.CHAPTERS -> Row(verticalAlignment = Alignment.Bottom) {
                Text("%02d".format(index + 1), color = accent, style = displayStyle(68.sp, FontWeight.Thin))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.padding(bottom = 10.dp)) {
                    Eyebrow("Chapter ${index + 1}", color = secondary)
                    Text(title, color = onBg, style = displayStyle(26.sp, FontWeight.SemiBold), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            HomeStyle.TYPESET -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("%02d".format(index + 1), color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    Box(Modifier.padding(horizontal = 8.dp).weight(1f).height(0.75.dp).background(onBg.copy(alpha = 0.4f)))
                    if (shelf.subtitle.isNotBlank()) Text(shelf.subtitle.uppercase(), color = secondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                Text(title, color = onBg, fontSize = 34.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.8).sp, lineHeight = 36.sp, maxLines = 2)
            }
            else -> Text(title, color = onBg, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

// MARK: - Rows and heroes

@Composable
internal fun PremiumRow(style: HomeStyle, shelf: HomeShelf, index: Int, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Column(Modifier.padding(bottom = 26.dp)) {
        when (style) {
            HomeStyle.CHAPTERS -> ChapterBlock(shelf, index, width, lead = false, open, hold)
            HomeStyle.TYPESET -> TypesetBlock(shelf, index, open, hold)
            HomeStyle.GLASS_GALLERY -> GlassSlab(shelf, width, tall = false, open, hold)
            else -> { PremiumHeader(style, shelf, index); PlainRow(shelf.items, open, hold) }
        }
    }
}

@Composable
internal fun PremiumHero(style: HomeStyle, shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Column(Modifier.padding(bottom = 26.dp)) {
        when (style) {
            HomeStyle.CHAPTERS -> ChapterBlock(shelf, 0, width, lead = true, open, hold)
            HomeStyle.TYPESET -> Poster(shelf, width, open, hold)
            HomeStyle.GLASS_GALLERY -> GlassSlab(shelf, width, tall = true, open, hold)
            else -> { PremiumHeader(style, shelf, 0); PlainRow(shelf.items, open, hold) }
        }
    }
}

@Composable
private fun ChapterBlock(shelf: HomeShelf, index: Int, width: Dp, lead: Boolean, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val inner = width - Gutter * 2
    val onBg = MaterialTheme.colorScheme.onBackground
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = LocalVeloraTheme.current.accentColor
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.padding(horizontal = Gutter).fillMaxWidth().height(0.75.dp).background(onBg.copy(alpha = 0.18f)))
        PremiumHeader(HomeStyle.CHAPTERS, shelf, index)
        shelf.items.firstOrNull()?.let { first ->
            Column(Modifier.padding(horizontal = Gutter).tap(first, open, hold)) {
                Plate(first.thumbnailUrl, HEADER_ART_PX, Modifier.size(inner, if (lead) inner else inner * 0.6f).clip(RoundedCornerShape(20.dp)))
                Spacer(Modifier.height(8.dp))
                Text(first.title, color = onBg, style = displayStyle(if (lead) 24.sp else 20.sp, FontWeight.SemiBold), maxLines = 2)
                val sub = localizeCardSubtitle(first.subtitle)
                if (sub.isNotBlank()) Text(sub, color = secondary, fontSize = 14.sp, fontStyle = FontStyle.Italic, maxLines = 1)
            }
        }
        val rest = shelf.items.drop(1).take(3)
        if (rest.isNotEmpty()) {
            val side = (inner - 20.dp) / 3
            Row(Modifier.padding(horizontal = Gutter), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rest.forEachIndexed { position, item ->
                    Column(Modifier.width(side).tap(item, open, hold)) {
                        Plate(item.thumbnailUrl, CARD_ART_PX, Modifier.size(side).clip(RoundedCornerShape(12.dp)))
                        Text("${index + 1}.${position + 2}", color = accent, fontSize = 10.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 5.dp))
                        Text(item.title, color = onBg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun TypesetBlock(shelf: HomeShelf, index: Int, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?, header: Boolean = true) {
    val onBg = MaterialTheme.colorScheme.onBackground
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    Column {
        if (header) PremiumHeader(HomeStyle.TYPESET, shelf, index)
        shelf.items.take(6).forEachIndexed { position, item ->
            Column(Modifier.fillMaxWidth().tap(item, open, hold)) {
                Row(Modifier.padding(horizontal = Gutter, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("%02d".format(position + 1), color = secondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace, modifier = Modifier.width(26.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            item.title, color = onBg, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            fontSize = if (position == 0) 30.sp else 24.sp, lineHeight = if (position == 0) 32.sp else 26.sp,
                            fontWeight = if (position == 0) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontFamily = if (index % 2 == 0) FontFamily.Serif else null,
                        )
                        val sub = localizeCardSubtitle(item.subtitle)
                        if (sub.isNotBlank()) Text(sub, color = secondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.width(8.dp))
                    Plate(item.thumbnailUrl, ROW_ART_PX, Modifier.size(46.dp).clip(RoundedCornerShape(6.dp)))
                }
                Box(Modifier.padding(horizontal = Gutter).fillMaxWidth().height(0.5.dp).background(onBg.copy(alpha = 0.12f)))
            }
        }
    }
}

/** Typeset's opening: the lead title set as a poster, the cover a plate under it, then the shelf. */
@Composable
private fun Poster(shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val inner = width - Gutter * 2
    val first = shelf.items.first()
    val accent = LocalVeloraTheme.current.accentColor
    val onBg = MaterialTheme.colorScheme.onBackground
    Column {
        Column(Modifier.padding(horizontal = Gutter).padding(bottom = 16.dp).tap(first, open, hold)) {
            Eyebrow(localizeShelfTitle(shelf.title), color = accent)
            Text(first.title, color = onBg, style = displayStyle(52.sp, FontWeight.Black).copy(lineHeight = 54.sp), maxLines = 3, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Plate(first.thumbnailUrl, HEADER_ART_PX, Modifier.size(inner * 0.36f).clip(RoundedCornerShape(8.dp)))
                Spacer(Modifier.width(12.dp))
                Column {
                    val sub = localizeCardSubtitle(first.subtitle)
                    if (sub.isNotBlank()) Text(sub, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 18.sp, fontStyle = FontStyle.Italic, maxLines = 2)
                    Text("▶  Play", color = accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (shelf.items.size > 1) TypesetBlock(shelf.copy(items = shelf.items.drop(1)), 0, open, hold)
    }
}

/**
 * Glass Gallery: a slab of glass over the shelf's first cover (a small, soft copy: on Android 12 and
 * later the blur is a one-off render effect, never animated), the shelf in two rows that slide sideways.
 */
@Composable
private fun GlassSlab(shelf: HomeShelf, width: Dp, tall: Boolean, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val shape = RoundedCornerShape(30.dp)
    val side = if (tall) 118.dp else 96.dp
    Box(
        Modifier.padding(horizontal = Gutter).fillMaxWidth().clip(shape)
            .border(0.8.dp, Color.White.copy(alpha = 0.22f), shape),
    ) {
        // The shelf's own covers behind the glass, blurred: you see the pictures through the slab
        // (iOS: GlassSlab). Small copies, still; the blur only moves with the page.
        Row(Modifier.matchParentSize().graphicsLayer { scaleX = 1.25f; scaleY = 1.25f }.blur(22.dp)) {
            shelf.items.take(4).forEach { item ->
                AsyncImage(
                    model = item.thumbnailUrl.artworkAt(ROW_ART_PX), contentDescription = null, contentScale = ContentScale.Crop,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.Black.copy(alpha = 0.38f)))))
        Column(Modifier.padding(vertical = 18.dp)) {
            Row(Modifier.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(localizeShelfTitle(shelf.title), color = Color.White, fontSize = if (tall) 22.sp else 19.sp, fontWeight = FontWeight.Bold, maxLines = 1, modifier = Modifier.weight(1f))
                Text("${shelf.items.size}", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.18f)).padding(horizontal = 9.dp, vertical = 4.dp))
            }
            Spacer(Modifier.height(12.dp))
            LazyHorizontalGrid(
                rows = GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().height((side + 34.dp) * 2 + 12.dp),
            ) {
                items(shelf.items.size) { i ->
                    val item = shelf.items[i]
                    Column(Modifier.width(side).tap(item, open, hold)) {
                        Plate(item.thumbnailUrl, CARD_ART_PX, Modifier.size(side).clip(RoundedCornerShape(16.dp)).border(0.6.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp)))
                        Text(item.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 5.dp))
                    }
                }
            }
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
