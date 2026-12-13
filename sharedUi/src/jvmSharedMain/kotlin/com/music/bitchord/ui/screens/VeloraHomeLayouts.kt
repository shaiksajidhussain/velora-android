package com.music.bitchord.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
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
import com.music.bitchord.data.model.ROW_ART_PX
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.ShelfLayout
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.ui.components.longPressMenuClickable
import com.music.bitchord.ui.velora.Eyebrow
import com.music.bitchord.ui.velora.HomeStyle
import com.music.bitchord.ui.velora.line
import com.music.bitchord.ui.velora.isTerminal
import com.music.bitchord.ui.velora.terminalLook
import com.music.bitchord.ui.velora.LocalVeloraTheme
import com.music.bitchord.ui.velora.LocalVeloraTokens
import com.music.bitchord.ui.velora.displayStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

// VELORA's Home layouts (iOS: HomeLayouts.swift + HomeLayoutsStudio.swift). Each draws the same
// feed HomeScreen loads (the same shelves, in the same order, with the same open and hold actions);
// each has its own structure. The six object layouts are in VeloraHomeObjects.kt. Native Elegance is the upstream feed as it was. Nothing here moves on a
// clock: Coverflow's turn follows the scroll position only.

private val Gutter = 20.dp

/** The cover, cropped to fill whatever frame it is given. */
@Composable
private fun Cover(url: String?, px: Int, modifier: Modifier) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        AsyncImage(model = url.artworkAt(px), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun Modifier.card(item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?): Modifier =
    longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } })

/** The caption laid over artwork on a dark scrim. */
@Composable
private fun OverlayCaption(item: ShelfItem, size: TextUnit, modifier: Modifier = Modifier, eyebrow: String? = null) {
    Column(
        modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))))
            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp, top = 28.dp),
    ) {
        eyebrow?.let { Eyebrow(it, Color.White.copy(alpha = 0.85f), 10.sp) }
        Text(item.title, color = Color.White, fontSize = size, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
        val sub = localizeCardSubtitle(item.subtitle)
        if (sub.isNotBlank()) Text(sub, color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun Caption(item: ShelfItem, serif: Boolean = false, small: Boolean = false) {
    Column(Modifier.padding(top = if (small) 6.dp else 10.dp)) {
        Text(
            item.title, maxLines = if (serif) 2 else 1, overflow = TextOverflow.Ellipsis,
            style = if (serif) displayStyle(15.sp, FontWeight.Medium) else if (small) MaterialTheme.typography.labelMedium else MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            localizeCardSubtitle(item.subtitle), maxLines = 1, overflow = TextOverflow.Ellipsis,
            style = if (small) MaterialTheme.typography.labelSmall else MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** The credited artist on a card: the first part of its subtitle. */
private val ShelfItem.creditedArtist: String
    get() = subtitle.split(" • ", " · ", ", ").firstOrNull()?.takeIf { it.isNotBlank() } ?: title

/** An arch: round across the top, softly rounded at the foot (VELORA Signature). */
private fun arch(width: Dp, foot: Dp = 14.dp): Shape =
    RoundedCornerShape(topStart = width / 2, topEnd = width / 2, bottomStart = foot, bottomEnd = foot)

// MARK: - Headings

@Composable
private fun StyledHeader(style: HomeStyle, shelf: HomeShelf, count: Int = shelf.items.size) {
    val theme = LocalVeloraTheme.current
    val title = localizeShelfTitle(shelf.title)
    val subtitle = shelf.subtitle.takeIf { it.isNotBlank() }?.let { localizeShelfSubtitle(it) }
    val onBg = MaterialTheme.colorScheme.onBackground
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    Column(Modifier.fillMaxWidth().padding(horizontal = Gutter).padding(top = if (style == HomeStyle.COMPACT_DAILY) 4.dp else 10.dp, bottom = if (style == HomeStyle.COMPACT_DAILY) 6.dp else 10.dp)) {
        when (style) {
            HomeStyle.EDITORIAL_STUDIO -> {
                Box(Modifier.fillMaxWidth().height(1.5.dp).background(onBg.copy(alpha = 0.85f)))
                Spacer(Modifier.height(8.dp))
                subtitle?.let { Eyebrow(it, theme.accentColor) }
                Text(title, style = displayStyle(24.sp, FontWeight.SemiBold), color = onBg)
            }
            HomeStyle.COVER_STORIES -> Row(verticalAlignment = Alignment.Bottom) {
                Text(title, fontSize = 22.sp, fontWeight = FontWeight.Black, color = onBg, modifier = Modifier.weight(1f), maxLines = 2)
                if (count > 0) Text("$count", fontSize = 15.sp, color = secondary)
            }
            HomeStyle.COMPACT_DAILY -> Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = onBg)
            HomeStyle.MODULAR_BENTO -> {
                Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = onBg)
                subtitle?.let { Text(it, fontSize = 12.sp, color = secondary) }
            }
            HomeStyle.ARTIST_FIRST -> Row(verticalAlignment = Alignment.CenterVertically) {
                shelf.items.firstOrNull()?.let { first ->
                    Cover(first.thumbnailUrl, ROW_ART_PX, Modifier.size(34.dp).clip(CircleShape))
                    Spacer(Modifier.width(10.dp))
                }
                Column {
                    Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = onBg)
                    subtitle?.let { Text(it, fontSize = 12.sp, color = secondary, maxLines = 1) }
                }
            }
            else -> {
                Text(title, style = MaterialTheme.typography.headlineMedium, color = onBg, maxLines = 2)
                subtitle?.let { Text(it, style = MaterialTheme.typography.titleMedium, color = secondary, maxLines = 1) }
            }
        }
    }
}

// MARK: - Top Picks

/**
 * Top Picks for You in a VELORA layout. iOS has no such row: it takes the card language of the layout's
 * own shelves (size, shape, caption and heading), so it no longer stays the same tall carousel in every
 * layout. Native Elegance keeps upstream's row.
 */
internal fun HomeStyle.topPickForm(count: Int): TopPickForm? {
    val header: @Composable (String) -> Unit = { title -> StyledHeader(this, HomeShelf(title, emptyList()), count) }
    return when (this) {
        HomeStyle.NATIVE_ELEGANCE -> null
        // The concept layouts open with something of their own; HomeScreen shows them no Top Picks row.
        HomeStyle.MONTHLY_PULSE, HomeStyle.SOUND_INDEX, HomeStyle.GLASS_CONSOLE, HomeStyle.HELLO, HomeStyle.SOFT_PRESS,
        HomeStyle.AFTERGLOW, HomeStyle.OFFSET, HomeStyle.DAYLIGHT, HomeStyle.ORBIT, HomeStyle.STRATA -> null
        HomeStyle.MATRIX_TERMINAL, HomeStyle.AMBER_CRT, HomeStyle.CYBER_TERMINAL, HomeStyle.UNIX_MINIMAL,
        HomeStyle.RETRO_SYSTEM, HomeStyle.DOS_CLASSIC -> null
        HomeStyle.DOT_WIDGETS, 
        HomeStyle.BRUTAL_POSTER -> null
        HomeStyle.DAILY_FEED -> TopPickForm({ 164.dp }, 1f, RoundedCornerShape(12.dp), spacing = 14.dp, captionBelow = true, header = header)
        HomeStyle.SIGNATURE -> TopPickForm({ 168.dp }, 0.75f, arch(168.dp), header = header)
        HomeStyle.CINEMATIC -> TopPickForm({ 248.dp }, 248f / 148f, RoundedCornerShape(14.dp), header = header)
        HomeStyle.MOSAIC_FLOW -> TopPickForm({ 168.dp }, 168f / 210f, RoundedCornerShape(6.dp), spacing = 4.dp, gutter = 4.dp, header = header)
        HomeStyle.EDITORIAL_STUDIO -> TopPickForm({ 132.dp }, 132f / 172f, RoundedCornerShape(2.dp), captionBelow = true, header = header)
        HomeStyle.COVER_STORIES -> TopPickForm({ w -> w - Gutter * 2 - 20.dp }, 1f / 1.15f, RoundedCornerShape(24.dp), spacing = 12.dp, header = header)
        HomeStyle.COMPACT_DAILY -> TopPickForm({ 112.dp }, 1f, RoundedCornerShape(8.dp), spacing = 10.dp, captionBelow = true, bottom = 14.dp, header = header)
        HomeStyle.MODULAR_BENTO -> TopPickForm({ 156.dp }, 1f, RoundedCornerShape(18.dp), spacing = 8.dp, header = header)
        HomeStyle.ARTIST_FIRST -> TopPickForm({ 120.dp }, 1f, CircleShape, spacing = 16.dp, captionBelow = true, centred = true, header = header)
        HomeStyle.COVERFLOW -> TopPickForm({ 112.dp }, 1f, RoundedCornerShape(10.dp), spacing = 10.dp, captionBelow = true, header = header)
        HomeStyle.TOP_PICKS -> TopPickForm({ 150.dp }, 1f, RoundedCornerShape(8.dp), spacing = 12.dp, captionBelow = true, header = header)
        HomeStyle.QUICK_PICKS -> TopPickForm({ 104.dp }, 1f, RoundedCornerShape(6.dp), spacing = 12.dp, captionBelow = true, header = header)
        HomeStyle.SHORTCUT_GRID -> TopPickForm({ 164.dp }, 1f, RoundedCornerShape(10.dp), spacing = 14.dp, captionBelow = true, header = header)
        HomeStyle.MOOD_GRADIENT -> TopPickForm({ 184.dp }, 1f, RoundedCornerShape(22.dp), spacing = 14.dp, captionBelow = true, header = header)
        HomeStyle.STORY_RINGS -> TopPickForm({ 150.dp }, 150f / 220f, RoundedCornerShape(18.dp), spacing = 12.dp, header = header)
        HomeStyle.NEON_NIGHT -> TopPickForm({ 148.dp }, 1f, RoundedCornerShape(12.dp), spacing = 16.dp, captionBelow = true, header = header)
        HomeStyle.DAILY_MIX_TILES -> TopPickForm({ 156.dp }, 156f / 196f, RoundedCornerShape(14.dp), spacing = 12.dp, header = header)
        HomeStyle.MAGAZINE_COVER -> TopPickForm({ 210.dp }, 210f / 150f, RoundedCornerShape(2.dp), spacing = 18.dp, captionBelow = true, header = header)
        HomeStyle.VINYL_WALL -> TopPickForm({ 140.dp }, 1f, RoundedCornerShape(3.dp), spacing = 14.dp, captionBelow = true, header = header)
        HomeStyle.MINIMAL_MONO -> TopPickForm({ 128.dp }, 1f, RoundedCornerShape(0.dp), spacing = 16.dp, captionBelow = true, header = header)
        HomeStyle.SPOTLIGHT, HomeStyle.CHAPTERS, HomeStyle.TYPESET, HomeStyle.GLASS_GALLERY ->
            TopPickForm({ 132.dp }, 1f, RoundedCornerShape(14.dp), spacing = 12.dp, captionBelow = true, header = header)
        else -> objectTopPickForm(count)
    }
}

// MARK: - The feed

/** Whether the shelf at [index] is the signed-in Recents shelf. */
private fun HomeShelf.isRecents() = title.equals("Recents", ignoreCase = true)

/**
 * The feed in a VELORA layout. The hero is the lead shelf, or the one after Recents when Recents leads
 * (signed in), so the hero stays a release shelf and Recents is drawn in the layout's own form.
 */
internal fun LazyListScope.veloraShelves(
    style: HomeStyle,
    shelves: List<HomeShelf>,
    onItemClick: (ShelfItem, String) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)?,
    onMoodSlot: (LazyListScope.() -> Unit)?,
    onNearEnd: () -> Unit = {},
) {
    // The caller puts the layout's own opening first and Recents second (homeLeadOrdered).
    val heroIndex = 0
    if (style.drawsWholeFeed) {
        // Spotlight: the shelves as tabs, one on the stage at a time.
        item(key = "velora-spotlight", contentType = style.raw) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                SpotlightFeed(shelves, maxWidth, onItemClick, onItemLongPress, onNearEnd = onNearEnd)
            }
        }
        return
    }
    val dot = style.line == com.music.bitchord.ui.velora.DesignLine.DOT
    val line = style.line
    val recents = if (dot) shelves.firstOrNull { it.isRecents() } else null
    // The design lines' openings draw the daily mixes themselves.
    val mixes = if (line != null) shelves.drop(1).firstOrNull(::isDailyMixes) else null
    shelves.forEachIndexed { index, shelf ->
        if (index == 1 && onMoodSlot != null) onMoodSlot()
        // Dot Matrix draws Recents inside its opening.
        if (dot && index > 0 && shelf.isRecents()) return@forEachIndexed
        if (index > 0 && shelf === mixes) return@forEachIndexed
        item(key = "velora-" + shelf.title + index, contentType = style.raw + (if (index == heroIndex) "-hero" else "-row")) {
            val open: (ShelfItem) -> Unit = { onItemClick(it, shelf.title) }
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val width = maxWidth
                when {
                    shelf.items.isEmpty() -> Unit
                    shelf.layout == ShelfLayout.VIDEO && style != HomeStyle.DAILY_FEED -> Shelf(shelf, open, onItemLongPress)
                    index == heroIndex && !shelf.isRecents() -> androidx.compose.runtime.CompositionLocalProvider(LocalHomeRecent provides recents, LocalHomeMix provides mixes) {
                        StyledHero(style, shelf, width, open, onItemLongPress)
                    }
                    else -> StyledRow(style, shelf, index, width, open, onItemLongPress)
                }
            }
        }
    }
}

// MARK: - Rows

/** A row that leads the page above the feed (Liked songs), in [style]'s own row form. */
@Composable
internal fun VeloraLeadRow(style: HomeStyle, shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) =
    StyledRow(style, shelf, 1, width, open, hold)

/** One Home Studio section, in one of the layouts' own forms (iOS: HomeStudioSection). */
@Composable
internal fun HomeStudioSectionView(
    entry: com.music.bitchord.ui.velora.HomeStudioEntry,
    shelf: HomeShelf,
    width: Dp,
    open: (ShelfItem) -> Unit,
    hold: ((ShelfItem) -> Unit)?,
) {
    when (entry.style) {
        com.music.bitchord.ui.velora.HomeSectionStyle.CINEMATIC_HERO -> StyledHero(HomeStyle.CINEMATIC, shelf, width, open, hold)
        com.music.bitchord.ui.velora.HomeSectionStyle.MOSAIC -> StyledHero(HomeStyle.MOSAIC_FLOW, shelf, width, open, hold)
        com.music.bitchord.ui.velora.HomeSectionStyle.BENTO -> StyledHero(HomeStyle.MODULAR_BENTO, shelf, width, open, hold)
        com.music.bitchord.ui.velora.HomeSectionStyle.PORTRAITS -> StyledRow(HomeStyle.ARTIST_FIRST, shelf, 1, width, open, hold)
        com.music.bitchord.ui.velora.HomeSectionStyle.COMPACT_GRID -> StyledRow(HomeStyle.QUICK_PICKS, shelf, 1, width, open, hold)
        com.music.bitchord.ui.velora.HomeSectionStyle.CAROUSEL -> Shelf(shelf, open, hold)
        else -> {
            // Any Home layout: its big opening or its plain shelf rows, as the listener chose.
            val layout = entry.style.layout
            when {
                layout == null -> Shelf(shelf, open, hold)
                entry.showsOpening -> StyledHero(layout, shelf, width, open, hold)
                else -> StyledRow(layout, shelf, 1, width, open, hold)
            }
        }
    }
}

@Composable
private fun StyledRow(style: HomeStyle, shelf: HomeShelf, index: Int, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    style.line?.let { return LineShelfRow(it, shelf, open, hold) }
    if (style.isConcept) return ConceptRow(style, shelf, index, width, open, hold)
    if (style.isTerminal) return TerminalShelfSection(style, shelf, width, open, hold)
    if (style == HomeStyle.DAILY_FEED) return DailyFeedRow(shelf, width, open, hold)
    if (style.isObject) return ObjectRow(style, shelf, index, width, open, hold)
    if (style.isPremium) return PremiumRow(style, shelf, index, width, open, hold)
    if (style.isStreaming) return StreamingRow(style, shelf, index, width, open, hold)
    if (style.isAesthetic) return AestheticRow(style, shelf, index, width, open, hold)
    val inner = width - Gutter * 2
    Column(Modifier.padding(bottom = if (style == HomeStyle.COMPACT_DAILY) 14.dp else 26.dp)) {
        StyledHeader(style, shelf)
        when (style) {
            HomeStyle.EDITORIAL_STUDIO ->
                if (index % 2 == 0) SidewaysPages(shelf.items, 5, inner) { start, page -> EditorialList(page, start + 1, open, hold, inset = 0.dp) }
                else Sideways(shelf, 14.dp) { item -> Column(Modifier.width(132.dp).card(item, open, hold)) {
                    Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.size(132.dp, 172.dp).clip(RoundedCornerShape(2.dp)))
                    Caption(item, serif = true)
                } }
            HomeStyle.COVER_STORIES -> StoryCarousel(shelf.items, localizeShelfTitle(shelf.title), width, open, hold)
            HomeStyle.COMPACT_DAILY -> SidewaysPages(shelf.items, 4, inner) { _, page -> CompactRows(page, open, hold, inset = 0.dp) }
            HomeStyle.MODULAR_BENTO -> SidewaysPages(shelf.items, 4, inner) { _, page -> BentoBlock(page, index % 2 == 1, inner, open, hold) }
            HomeStyle.ARTIST_FIRST -> Sideways(shelf, 16.dp) { item ->
                Column(Modifier.width(128.dp).card(item, open, hold), horizontalAlignment = Alignment.CenterHorizontally) {
                    Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.size(120.dp).clip(CircleShape))
                    Spacer(Modifier.height(8.dp))
                    Text(item.title, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, color = MaterialTheme.colorScheme.onBackground, overflow = TextOverflow.Ellipsis)
                }
            }
            HomeStyle.COVERFLOW -> Sideways(shelf, 10.dp) { item ->
                Column(Modifier.width(112.dp).card(item, open, hold)) {
                    Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.size(112.dp).clip(RoundedCornerShape(10.dp)))
                    Caption(item, small = true)
                }
            }
            HomeStyle.CINEMATIC -> Sideways(shelf, 14.dp) { item ->
                Box(Modifier.size(248.dp, 148.dp).clip(RoundedCornerShape(14.dp)).card(item, open, hold)) {
                    Cover(item.thumbnailUrl, HEADER_ART_PX, Modifier.fillMaxSize())
                    OverlayCaption(item, 16.sp, Modifier.align(Alignment.BottomStart))
                }
            }
            HomeStyle.MOSAIC_FLOW -> MosaicRow(shelf, open, hold)
            HomeStyle.SIGNATURE -> Sideways(shelf, 14.dp) { item ->
                Column(Modifier.width(150.dp).card(item, open, hold)) {
                    Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.size(150.dp).clip(arch(150.dp)))
                    Caption(item)
                }
            }
            HomeStyle.NATIVE_ELEGANCE -> Sideways(shelf, 14.dp) { item ->
                Column(Modifier.width(150.dp).card(item, open, hold)) {
                    Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.size(150.dp).shadow(8.dp, RoundedCornerShape(14.dp)).clip(RoundedCornerShape(14.dp)))
                    Caption(item)
                }
            }
            else -> Unit // the object layouts returned above
        }
    }
}

/** A sideways run of cards that snaps to each. */
@Composable
private fun Sideways(shelf: HomeShelf, spacing: Dp, padding: Dp = Gutter, card: @Composable (ShelfItem) -> Unit) {
    val state = rememberLazyListState()
    LazyRow(
        state = state,
        contentPadding = PaddingValues(horizontal = padding),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.Top,
        flingBehavior = rememberSnapFlingBehavior(state),
    ) {
        itemsIndexed(shelf.items, key = { i, it -> (it.videoId ?: it.browseId ?: it.title) + i }) { _, item -> card(item) }
    }
}

/**
 * A shelf cut into pages laid side by side, each page the section exactly as it was drawn before
 * (the same width), the next page waiting past the right edge; a swipe settles on one page.
 */
@Composable
internal fun SidewaysPages(
    items: List<ShelfItem>,
    perPage: Int,
    pageWidth: Dp,
    spacing: Dp = Gutter * 2,
    page: @Composable (start: Int, items: List<ShelfItem>) -> Unit,
) {
    val pages = remember(items, perPage) { items.chunked(perPage.coerceAtLeast(1)) }
    val state = rememberLazyListState()
    LazyRow(
        state = state,
        contentPadding = PaddingValues(horizontal = Gutter),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.Top,
        flingBehavior = rememberSnapFlingBehavior(state),
    ) {
        itemsIndexed(pages) { i, chunk -> Box(Modifier.width(pageWidth)) { page(i * perPage, chunk) } }
    }
}

/** Mosaic Flow: edge to edge, a tall tile every third, captions on the artwork. */
@Composable
private fun MosaicRow(shelf: HomeShelf, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    LazyRow(contentPadding = PaddingValues(horizontal = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
        itemsIndexed(shelf.items) { position, item ->
            val tall = position % 3 == 0
            Box(Modifier.size(if (tall) 168.dp else 132.dp, if (tall) 210.dp else 132.dp).clip(RoundedCornerShape(6.dp)).card(item, open, hold)) {
                Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.fillMaxSize())
                OverlayCaption(item, 13.sp, Modifier.align(Alignment.BottomStart))
            }
        }
    }
}

/** Editorial Studio's numbered list: an accent serif numeral, small square art, the title in serif. */
@Composable
private fun EditorialList(items: List<ShelfItem>, start: Int, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?, inset: Dp = Gutter) {
    val accent = LocalVeloraTheme.current.accentColor
    Column {
        items.forEachIndexed { rank, item ->
            Row(Modifier.fillMaxWidth().card(item, open, hold).padding(horizontal = inset, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("%02d".format(start + rank), style = displayStyle(22.sp), color = accent, modifier = Modifier.width(32.dp))
                Spacer(Modifier.width(14.dp))
                Cover(item.thumbnailUrl, ROW_ART_PX, Modifier.size(48.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.title, style = displayStyle(16.sp, FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onBackground)
                    Text(localizeCardSubtitle(item.subtitle), fontSize = 12.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (rank < items.size - 1) Box(Modifier.padding(horizontal = inset).fillMaxWidth().height(0.5.dp).background(MaterialTheme.colorScheme.outline))
        }
    }
}

/** Compact Daily's rows: 48 dp art and two lines of text, separated by hairlines. */
@Composable
private fun CompactRows(items: List<ShelfItem>, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?, inset: Dp = Gutter) {
    Column {
        items.forEachIndexed { position, item ->
            Row(Modifier.fillMaxWidth().card(item, open, hold).padding(horizontal = inset, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Cover(item.thumbnailUrl, ROW_ART_PX, Modifier.size(48.dp).clip(RoundedCornerShape(6.dp)))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onBackground)
                    Text(localizeCardSubtitle(item.subtitle), fontSize = 12.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(
                    if (item.videoId == null) Icons.Rounded.ChevronRight else Icons.Rounded.PlayArrow, null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp),
                )
            }
            if (position < items.size - 1) Box(Modifier.padding(start = inset + 60.dp, end = inset).fillMaxWidth().height(0.5.dp).background(MaterialTheme.colorScheme.outline))
        }
    }
}

/** A sideways run of near-full-screen story cards that page one at a time. */
@Composable
private fun StoryCarousel(items: List<ShelfItem>, shelfTitle: String, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val cardWidth = width - Gutter * 2 - 20.dp
    val state = rememberLazyListState()
    LazyRow(
        state = state, contentPadding = PaddingValues(horizontal = Gutter), horizontalArrangement = Arrangement.spacedBy(12.dp),
        flingBehavior = rememberSnapFlingBehavior(state),
    ) {
        itemsIndexed(items) { position, item ->
            StoryCard(item, "$shelfTitle · ${position + 1} / ${items.size}", cardWidth, cardWidth * 1.15f, open, hold)
        }
    }
}

/** One story: the cover filling the card, its text and a Play or Open button on a scrim at the foot. */
@Composable
private fun StoryCard(item: ShelfItem, label: String, w: Dp, h: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?, titleSize: TextUnit = 26.sp) {
    Box(Modifier.size(w, h).clip(RoundedCornerShape(24.dp)).card(item, open, hold)) {
        Cover(item.thumbnailUrl, HEADER_ART_PX, Modifier.fillMaxSize())
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))))
                .padding(start = 18.dp, end = 18.dp, bottom = 18.dp, top = 60.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Eyebrow(label, Color.White.copy(alpha = 0.8f), 10.sp)
            Text(item.title, color = Color.White, fontSize = titleSize, fontWeight = FontWeight.Black, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = titleSize * 1.1f)
            val sub = localizeCardSubtitle(item.subtitle)
            if (sub.isNotBlank()) Text(sub, color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp, maxLines = 1)
            Row(
                Modifier.padding(top = 6.dp).heightIn(min = 44.dp).clip(CircleShape).background(Color.White)
                    .longPressMenuClickable(onClick = { open(item) }, onLongClick = null).padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(if (item.videoId == null) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.PlayArrow, null, tint = Color.Black, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (item.videoId == null) "Open" else "Play", color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** Modular Bento's block: one large tile and two stacked squares, then a wide tile; mirrored on alternate shelves. */
@Composable
private fun BentoBlock(items: List<ShelfItem>, mirrored: Boolean, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?, modifier: Modifier = Modifier) {
    val tokens = LocalVeloraTokens.current
    val gap = 8.dp
    val small = (width - gap) / 3
    val big = width - gap - small
    val shape = RoundedCornerShape(tokens.corner + 4.dp)
    @Composable
    fun tile(item: ShelfItem, w: Dp, h: Dp, size: TextUnit) {
        Box(Modifier.size(w, h).clip(shape).card(item, open, hold)) {
            Cover(item.thumbnailUrl, if (w > 200.dp) HEADER_ART_PX else CARD_ART_PX, Modifier.fillMaxSize())
            Text(
                item.title, color = Color.White, fontSize = size, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)))).padding(10.dp),
            )
        }
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        items.firstOrNull()?.let { first ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                val stack = @Composable {
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) { items.drop(1).take(2).forEach { tile(it, small, small, 13.sp) } }
                }
                if (mirrored) stack()
                tile(first, big, small * 2 + gap, 20.sp)
                if (!mirrored) stack()
            }
        }
        items.getOrNull(3)?.let { item ->
            Row(
                Modifier.size(width, 104.dp).clip(shape).background(tokens.cardFill).card(item, open, hold).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Cover(item.thumbnailUrl, ROW_ART_PX, Modifier.size(80.dp).clip(RoundedCornerShape(10.dp)))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(item.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 2, color = MaterialTheme.colorScheme.onBackground)
                    Text(localizeCardSubtitle(item.subtitle), fontSize = 12.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// MARK: - Heroes

@Composable
private fun StyledHero(style: HomeStyle, shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    style.line?.let { return LineHomeHero(it, shelf, width, open, hold) }
    if (style.isConcept) return ConceptHero(style, shelf, width, open, hold)
    if (style.isTerminal) return TerminalHero(style, shelf, width, open, hold)
    if (style == HomeStyle.DAILY_FEED) return DailyFeedHero(shelf, width, open, hold)
    if (style.isObject) return ObjectHero(style, shelf, width, open, hold)
    if (style.isPremium) return PremiumHero(style, shelf, width, open, hold)
    if (style.isStreaming) return StreamingHero(style, shelf, width, open, hold)
    if (style.isAesthetic) return AestheticHero(style, shelf, width, open, hold)
    val theme = LocalVeloraTheme.current
    val tokens = LocalVeloraTokens.current
    val items = shelf.items
    val first = items.first()
    val inner = width - Gutter * 2
    val rest = shelf.copy(items = items.drop(1))
    Column(Modifier.padding(bottom = 26.dp)) {
        when (style) {
            HomeStyle.SIGNATURE -> {
                // The original hero row's size, each card an arch lit by the theme's glow.
                StyledHeader(style, shelf)
                val cardWidth = (width * 0.7f).coerceAtMost(320.dp)
                Sideways(shelf, 14.dp) { item ->
                    Box(Modifier.size(cardWidth, cardWidth / 0.8f).shadow(18.dp, arch(cardWidth, 18.dp), ambientColor = theme.accentColor, spotColor = theme.accentColor.copy(alpha = 0.6f))
                        .clip(arch(cardWidth, 18.dp)).card(item, open, hold)) {
                        Cover(item.thumbnailUrl, HEADER_ART_PX, Modifier.fillMaxSize())
                        OverlayCaption(item, 20.sp, Modifier.align(Alignment.BottomStart))
                    }
                }
            }
            HomeStyle.NATIVE_ELEGANCE -> {
                StyledHeader(style, shelf)
                val cardWidth = (width * 0.7f).coerceAtMost(320.dp)
                Sideways(shelf, 14.dp) { item ->
                    Box(Modifier.size(cardWidth, cardWidth / 0.8f).shadow(10.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp)).card(item, open, hold)) {
                        Cover(item.thumbnailUrl, HEADER_ART_PX, Modifier.fillMaxSize())
                        OverlayCaption(item, 20.sp, Modifier.align(Alignment.BottomStart))
                    }
                }
            }
            HomeStyle.CINEMATIC -> {
                // A full-bleed hero like opening titles, fading into the page, then the rest as wide cards.
                Box(
                    Modifier.size(width, width * 1.1f).card(first, open, hold),
                ) {
                    Cover(first.thumbnailUrl, HEADER_ART_PX, Modifier.fillMaxSize())
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.55f to Color.Transparent, 1f to MaterialTheme.colorScheme.background)))
                    Column(Modifier.align(Alignment.BottomStart).padding(Gutter)) {
                        Eyebrow(localizeShelfTitle(shelf.title), MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f))
                        Text(first.title, fontSize = 34.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground, maxLines = 2, lineHeight = 36.sp)
                    }
                }
                if (rest.items.isNotEmpty()) StyledRow(style, rest, 1, width, open, hold)
            }
            HomeStyle.MOSAIC_FLOW -> {
                // Five covers edge to edge: a large square, two beside it, two wide beneath.
                val unit = (width - 8.dp) / 3
                @Composable
                fun t(item: ShelfItem, w: Dp, h: Dp, size: TextUnit) = Box(Modifier.size(w, h).card(item, open, hold)) {
                    Cover(item.thumbnailUrl, HEADER_ART_PX, Modifier.fillMaxSize())
                    OverlayCaption(item, size, Modifier.align(Alignment.BottomStart))
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        t(first, unit * 2 + 4.dp, unit * 2 + 4.dp, 20.sp)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { items.drop(1).take(2).forEach { t(it, unit, unit, 13.sp) } }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { items.drop(3).take(2).forEach { t(it, (width - 4.dp) / 2, unit, 13.sp) } }
                }
                if (items.size > 5) { Spacer(Modifier.height(14.dp)); StyledRow(style, shelf.copy(items = items.drop(5)), 1, width, open, hold) }
            }
            HomeStyle.EDITORIAL_STUDIO -> {
                // A dated front page: dateline, "Today", the lead story, then the rest as a numbered list.
                Column(Modifier.padding(horizontal = Gutter)) {
                    Eyebrow(SimpleDateFormat("EEEE d MMMM", Locale.getDefault()).format(Date()))
                    Text("Today", style = displayStyle(40.sp, FontWeight.SemiBold), color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.fillMaxWidth().height(1.5.dp).background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)))
                    Spacer(Modifier.height(12.dp))
                    Column(Modifier.card(first, open, hold), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Cover(first.thumbnailUrl, HEADER_ART_PX, Modifier.size(inner, inner * 0.62f).clip(RoundedCornerShape(3.dp)))
                        Eyebrow(localizeShelfTitle(shelf.title), theme.accentColor)
                        Text(first.title, style = displayStyle(26.sp, FontWeight.SemiBold), color = MaterialTheme.colorScheme.onBackground, maxLines = 3)
                        val sub = localizeCardSubtitle(first.subtitle)
                        if (sub.isNotBlank()) Text(sub, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    }
                }
                if (items.size > 1) {
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.padding(horizontal = Gutter).fillMaxWidth().height(0.5.dp).background(MaterialTheme.colorScheme.outline))
                    SidewaysPages(items.drop(1), 4, inner) { start, page -> EditorialList(page, start + 1, open, hold, inset = 0.dp) }
                }
            }
            HomeStyle.COVER_STORIES -> {
                val title = localizeShelfTitle(shelf.title)
                Box(Modifier.padding(horizontal = Gutter)) {
                    StoryCard(first, "$title · 1 / ${items.size}", inner, inner * 1.3f, open, hold, 32.sp)
                }
                if (items.size > 1) { Spacer(Modifier.height(14.dp)); StoryCarousel(items.drop(1), title, width, open, hold) }
            }
            HomeStyle.COMPACT_DAILY -> {
                // A 2 × 3 grid of shortcut rows: art at the edge, the title beside it. Dense.
                val gap = 8.dp
                val column = (inner - gap) / 2
                Text(localizeShelfTitle(shelf.title), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(horizontal = Gutter, vertical = 8.dp))
                // Six shortcuts a page; swipe for the next six.
                SidewaysPages(items, 6, inner) { _, page ->
                Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                    page.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                            pair.forEach { item ->
                                Row(
                                    Modifier.size(column, 56.dp).clip(RoundedCornerShape(8.dp)).background(tokens.cardFill).card(item, open, hold),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Cover(item.thumbnailUrl, ROW_ART_PX, Modifier.size(56.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text(item.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(end = 8.dp))
                                }
                            }
                        }
                    }
                }
                }
            }
            HomeStyle.MODULAR_BENTO -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.padding(horizontal = Gutter).size(inner, inner * 0.62f).clip(RoundedCornerShape(tokens.corner + 6.dp)).card(first, open, hold)) {
                    Cover(first.thumbnailUrl, HEADER_ART_PX, Modifier.fillMaxSize())
                    OverlayCaption(first, 22.sp, Modifier.align(Alignment.BottomStart), eyebrow = localizeShelfTitle(shelf.title))
                }
                if (items.size > 1) SidewaysPages(items.drop(1), 4, inner) { _, page -> BentoBlock(page, false, inner, open, hold) }
            }
            HomeStyle.ARTIST_FIRST -> {
                Text(localizeShelfTitle(shelf.title), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(horizontal = Gutter, vertical = 12.dp))
                Sideways(shelf, 16.dp) { item ->
                    val ringed = item == first
                    Column(Modifier.width(104.dp).card(item, open, hold), horizontalAlignment = Alignment.CenterHorizontally) {
                        Cover(
                            item.thumbnailUrl, CARD_ART_PX,
                            Modifier.size(102.dp).border(2.dp, if (ringed) theme.accentColor else Color.Transparent, CircleShape).padding(3.dp).clip(CircleShape),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(item.title, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, color = MaterialTheme.colorScheme.onBackground, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            HomeStyle.COVERFLOW -> CoverflowStage(shelf, width, open, hold)
            else -> Unit // the object layouts returned above
        }
    }
}

/**
 * The cover stage: the centred cover flat and large, its neighbours turned away. The turn is read
 * from the scroll position inside the layer, so nothing recomposes while the stage moves or rests.
 */
@Composable
private fun CoverflowStage(shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val items = shelf.items
    val side = minOf((width - Gutter * 2) * 0.72f, 300.dp)
    val state = rememberLazyListState()
    val centred by remember {
        derivedStateOf {
            val info = state.layoutInfo
            val mid = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - mid) }?.index ?: 0
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        LazyRow(
            state = state,
            contentPadding = PaddingValues(horizontal = (width - side) / 2),
            horizontalArrangement = Arrangement.spacedBy(-side * 0.18f),
            flingBehavior = rememberSnapFlingBehavior(state),
            modifier = Modifier.height(side + 24.dp),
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
                            val phase = me?.let { ((it.offset + it.size / 2f) - mid) / it.size }?.coerceIn(-1.5f, 1.5f) ?: 0f
                            rotationY = phase * -48f
                            cameraDistance = 12f * density
                            val s = 1f - abs(phase).coerceAtMost(1f) * 0.2f
                            scaleX = s; scaleY = s
                            alpha = 1f - abs(phase).coerceAtMost(1f) * 0.35f
                        }
                        .zIndex(if (index == centred) 1f else 0f)
                        .shadow(14.dp, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .card(item, open, hold),
                ) { Cover(item.thumbnailUrl, HEADER_ART_PX, Modifier.fillMaxSize()) }
            }
        }
        val current = items.getOrElse(centred) { items.first() }
        Spacer(Modifier.height(14.dp))
        Text(current.title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(horizontal = Gutter))
        Text(localizeCardSubtitle(current.subtitle), fontSize = 15.sp, maxLines = 1, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = Gutter))
    }
}


// ---- Library layouts --------------------------------------------------------

/**
 * One Library shelf in a VELORA library layout (Standard keeps the upstream row).
 * [leading] is the shelf's creation tile (New playlist), kept first in every layout.
 */
@Composable
internal fun VeloraLibraryRow(
    style: com.music.bitchord.ui.velora.LibraryAppearance,
    items: List<ShelfItem>,
    keys: List<String>,
    open: (ShelfItem) -> Unit,
    hold: (ShelfItem) -> Unit,
    leading: (@Composable () -> Unit)?,
) {
    if (style.terminalLook != null) return TerminalLibraryShelf(style, items, open, hold, leading)
    style.line?.let { return LineLibraryShelf(it, items, open, hold, leading) }
    val tokens = LocalVeloraTokens.current
    when (style) {
        com.music.bitchord.ui.velora.LibraryAppearance.INDEX -> Column {
            leading?.let { Box(Modifier.padding(horizontal = Gutter, vertical = 6.dp)) { it() } }
            items.forEachIndexed { i, item ->
                Row(Modifier.fillMaxWidth().card(item, open, hold).padding(horizontal = Gutter, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("%02d".format(i + 1), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(28.dp))
                    Cover(item.thumbnailUrl, ROW_ART_PX, Modifier.size(40.dp).clip(RoundedCornerShape(4.dp)))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(localizeCardSubtitle(item.subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        com.music.bitchord.ui.velora.LibraryAppearance.MOSAIC_FLOW -> LazyRow(contentPadding = PaddingValues(horizontal = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
            leading?.let { l -> item(key = "leading") { l() } }
            itemsIndexed(items, key = { i, _ -> keys[i] }) { position, item ->
                val tall = position % 3 == 0
                Box(Modifier.size(if (tall) 168.dp else 132.dp, if (tall) 210.dp else 132.dp).clip(RoundedCornerShape(4.dp)).card(item, open, hold)) {
                    Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.fillMaxSize())
                    OverlayCaption(item, 13.sp, Modifier.align(Alignment.BottomStart))
                }
            }
        }
        com.music.bitchord.ui.velora.LibraryAppearance.POSTER_WALL -> LazyRow(contentPadding = PaddingValues(horizontal = Gutter), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            leading?.let { l -> item(key = "leading") { l() } }
            itemsIndexed(items, key = { i, _ -> keys[i] }) { _, item ->
                Column(Modifier.width(150.dp).card(item, open, hold)) {
                    Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.size(150.dp, 222.dp).shadow(8.dp, RoundedCornerShape(4.dp)).clip(RoundedCornerShape(4.dp)))
                    Caption(item, serif = true, small = true)
                }
            }
        }
        else -> {
            // Aurora Glass and Liquid Glass: artwork on a glass tile; Liquid adds a soft reflection across the top.
            val liquid = style == com.music.bitchord.ui.velora.LibraryAppearance.LIQUID_GLASS
            val shape = RoundedCornerShape(if (liquid) 24.dp else 20.dp)
            LazyRow(contentPadding = PaddingValues(horizontal = Gutter), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                leading?.let { l -> item(key = "leading") { l() } }
                itemsIndexed(items, key = { i, _ -> keys[i] }) { _, item ->
                    Column(
                        Modifier.width(156.dp).clip(shape).background(tokens.cardFill).border(0.5.dp, Color.White.copy(alpha = if (liquid) 0.22f else 0.12f), shape)
                            .card(item, open, hold).padding(8.dp),
                    ) {
                        Box {
                            Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.size(140.dp).clip(RoundedCornerShape(if (liquid) 18.dp else 14.dp)))
                            if (liquid) Box(
                                Modifier.size(140.dp, 46.dp).clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                                    .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.28f), Color.Transparent))),
                            )
                        }
                        Caption(item, small = true)
                    }
                }
            }
        }
    }
}
