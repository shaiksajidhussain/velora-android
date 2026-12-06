package com.music.bitchord.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.music.bitchord.ui.player.PlayerSettings
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.HEADER_ART_PX
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ROW_ART_PX
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.ui.components.longPressMenuClickable
import com.music.bitchord.ui.theme.rememberArtworkPalette
import com.music.bitchord.ui.velora.HomeStudioArrangement
import com.music.bitchord.ui.velora.HomeStyle
import com.music.bitchord.ui.velora.LocalVeloraTheme

// Four expressive Home layouts (iOS: HomeLayoutsAesthetic.swift). Like the others they draw the feed
// HomeScreen loads, in its order, with the same open and menu actions, and follow the theme. The first
// shelf is the layout's own opening; Recents follows it.
//
// - Shortcut Grid: chips that filter the opening, eight compact shortcut tiles two to a row, then big
//   square cards on every shelf.
// - Mood Gradient: every shelf on a band of colour taken from its first cover, large rounded cards.
// - Story Rings: round covers in glowing rings, then tall picture cards you swipe through.
// - Neon Night: covers framed in neon outlines, monospace labels and a pulsing dot.
// - Daily Mix Tiles: big colour-blocked tiles, the cover inset and a large number, two to a row.
// - Magazine Cover: the opening as a magazine cover with a masthead; shelves as article spreads.
// - Vinyl Wall: sleeves hung on a wall, each with its record peeking out above.
// - Minimal Mono: black and white only: grey covers, hairlines and large light type.

private val Gutter = 20.dp

/** The four expressive layouts, drawn by this file. */
internal val HomeStyle.isAesthetic: Boolean
    get() = when (this) {
        HomeStyle.SHORTCUT_GRID, HomeStyle.MOOD_GRADIENT, HomeStyle.STORY_RINGS, HomeStyle.NEON_NIGHT,
        HomeStyle.DAILY_MIX_TILES, HomeStyle.MAGAZINE_COVER, HomeStyle.VINYL_WALL, HomeStyle.MINIMAL_MONO -> true
        else -> false
    }

/** What Shortcut Grid's chips keep: everything, songs, or albums and playlists. */
internal enum class ShortcutFilter(val title: String) {
    ALL("All"), SONGS("Songs"), COLLECTIONS("Albums & playlists");

    fun keeps(item: ShelfItem) = when (this) {
        ALL -> true
        SONGS -> item.videoId != null
        COLLECTIONS -> item.videoId == null
    }

    /** The items the chip keeps; a chip that would empty the grid shows everything instead. */
    fun apply(items: List<ShelfItem>) = items.filter(::keeps).ifEmpty { items }
}

@Composable
private fun Cover(url: String?, px: Int, modifier: Modifier) {
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        AsyncImage(model = url.artworkAt(px), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun Modifier.tile(item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?): Modifier =
    longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } })

@Composable
private fun Run(items: List<ShelfItem>, spacing: Dp, snap: Boolean = false, card: @Composable (ShelfItem) -> Unit) {
    val state = rememberLazyListState()
    LazyRow(
        state = state,
        contentPadding = PaddingValues(horizontal = Gutter),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.Top,
        flingBehavior = if (snap) rememberSnapFlingBehavior(state) else androidx.compose.foundation.gestures.ScrollableDefaults.flingBehavior(),
    ) {
        itemsIndexed(items) { _, item -> card(item) }
    }
}

private val Mono = FontFamily.Monospace

// MARK: - Headings

@Composable
private fun AestheticHeader(style: HomeStyle, shelf: HomeShelf, index: Int) {
    val onBg = MaterialTheme.colorScheme.onBackground
    val accent = LocalVeloraTheme.current.accentColor
    Column(Modifier.fillMaxWidth().padding(horizontal = Gutter).padding(top = 8.dp, bottom = 12.dp)) {
        when (style) {
            HomeStyle.NEON_NIGHT -> {
                Text("// %02d".format(index + 1), fontFamily = Mono, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = accent)
                Text(localizeShelfTitle(shelf.title).uppercase(), fontFamily = Mono, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = onBg,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            HomeStyle.MOOD_GRADIENT ->
                Text(localizeShelfTitle(shelf.title), fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = onBg, maxLines = 2, overflow = TextOverflow.Ellipsis)
            HomeStyle.MAGAZINE_COVER -> {
                Text("FEATURE · ${index + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(localizeShelfTitle(shelf.title), fontFamily = FontFamily.Serif, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = onBg, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            HomeStyle.MINIMAL_MONO -> {
                HorizontalDivider(thickness = 0.5.dp, color = onBg.copy(alpha = 0.25f))
                Text(localizeShelfTitle(shelf.title).lowercase(), fontSize = 24.sp, fontWeight = FontWeight.Light, color = onBg, maxLines = 1,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp))
            }
            HomeStyle.DAILY_MIX_TILES ->
                Text(localizeShelfTitle(shelf.title), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = onBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
            else ->
                Text(localizeShelfTitle(shelf.title), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = onBg, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// MARK: - Rows

@Composable
internal fun AestheticRow(
    style: HomeStyle, shelf: HomeShelf, index: Int, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?,
    /** False for the rest of an opening's shelf, which carries on under that opening's own heading. */
    headed: Boolean = true,
) {
    if (style == HomeStyle.MOOD_GRADIENT) return MoodBand(shelf, index, width, lead = false, open, hold)
    Column(Modifier.padding(bottom = 26.dp)) {
        if (headed) AestheticHeader(style, shelf, index)
        when {
            style == HomeStyle.STORY_RINGS && shelf.items.all(HomeStudioArrangement::isArtist) -> RingRun(shelf.items, open, hold)
            style == HomeStyle.STORY_RINGS -> Run(shelf.items, 12.dp) { item -> StoryCard(item, 150.dp, 220.dp, CARD_ART_PX, Modifier.tile(item, open, hold)) }
            style == HomeStyle.NEON_NIGHT -> Run(shelf.items, 16.dp) { item -> NeonCard(item, 148.dp, CARD_ART_PX, Modifier.tile(item, open, hold)) }
            style == HomeStyle.DAILY_MIX_TILES -> LazyRow(contentPadding = PaddingValues(horizontal = Gutter), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                itemsIndexed(shelf.items) { i, item -> MixTile(item, i + 1, 156.dp, 196.dp, Modifier.tile(item, open, hold)) }
            }
            style == HomeStyle.MAGAZINE_COVER -> Run(shelf.items, 18.dp) { item ->
                Column(Modifier.width(210.dp).tile(item, open, hold)) {
                    Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.size(210.dp, 150.dp))
                    Text(item.title, fontFamily = FontFamily.Serif, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 6.dp))
                    val sub = localizeCardSubtitle(item.subtitle)
                    if (sub.isNotBlank()) Text("By $sub", fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 13.sp, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            style == HomeStyle.VINYL_WALL -> Run(shelf.items, 14.dp) { item ->
                Column(Modifier.width(140.dp).tile(item, open, hold)) {
                    VinylSleeve(item, 140.dp, CARD_ART_PX)
                    Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 6.dp))
                }
            }
            style == HomeStyle.MINIMAL_MONO -> Run(shelf.items, 16.dp) { item ->
                Column(Modifier.width(128.dp).tile(item, open, hold)) {
                    Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.size(128.dp).grey())
                    Text(item.title.lowercase(), fontSize = 14.sp, fontWeight = FontWeight.Light, maxLines = 2, overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 8.dp))
                }
            }
            else -> BigSquares(shelf.items, open, hold)
        }
    }
}

@Composable
private fun BigSquares(items: List<ShelfItem>, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Run(items, 14.dp) { item ->
        Column(Modifier.width(164.dp).tile(item, open, hold)) {
            Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.size(164.dp).clip(RoundedCornerShape(10.dp)))
            Spacer(Modifier.height(7.dp))
            Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onBackground)
            val sub = localizeCardSubtitle(item.subtitle)
            if (sub.isNotBlank()) Text(sub, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// MARK: - Shortcut Grid

@Composable
private fun ShortcutGridHero(shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    var filter by rememberSaveable { mutableStateOf(ShortcutFilter.ALL) }
    val accent = LocalVeloraTheme.current.accentColor
    val onBg = MaterialTheme.colorScheme.onBackground
    val shown = filter.apply(shelf.items)
    val tileW = (width - Gutter * 2 - 8.dp) / 2
    Column(Modifier.padding(bottom = 26.dp)) {
        LazyRow(contentPadding = PaddingValues(horizontal = Gutter), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ShortcutFilter.entries.size) { i ->
                val option = ShortcutFilter.entries[i]
                val on = option == filter
                Box(
                    Modifier.height(34.dp).clip(CircleShape).background(if (on) accent else onBg.copy(alpha = 0.08f))
                        .longPressMenuClickable(onClick = { filter = option }, onLongClick = null)
                        .padding(horizontal = 14.dp).testTag("shortcutGrid.filter.${option.name}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(option.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (on) Color.White else onBg)
                }
            }
        }
        Text(localizeShelfTitle(shelf.title), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = onBg,
            modifier = Modifier.padding(horizontal = Gutter).padding(top = 12.dp, bottom = 10.dp))
        Column(Modifier.padding(horizontal = Gutter), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            shown.take(8).chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { item ->
                        Row(
                            Modifier.width(tileW).height(56.dp).clip(RoundedCornerShape(6.dp)).background(onBg.copy(alpha = 0.08f)).tile(item, open, hold),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Cover(item.thumbnailUrl, ROW_ART_PX, Modifier.size(56.dp))
                            Text(item.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis, color = onBg,
                                modifier = Modifier.padding(horizontal = 10.dp))
                        }
                    }
                }
            }
        }
        val rest = shown.drop(8)
        if (rest.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            AestheticRow(HomeStyle.SHORTCUT_GRID, HomeShelf("", rest), 0, width, open, hold, headed = false)
        }
    }
}

// MARK: - Mood Gradient

@Composable
private fun MoodBand(shelf: HomeShelf, index: Int, width: Dp, lead: Boolean, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val palette = rememberArtworkPalette(shelf.items.firstOrNull()?.thumbnailUrl, artPx = CARD_ART_PX)
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val band = palette.accent.copy(alpha = if (dark) 0.55f else 0.32f)
    val side = if (lead) minOf(width * 0.7f, 280.dp) else 184.dp
    Column(
        Modifier.padding(horizontal = 6.dp).padding(bottom = 18.dp).clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(band, Color.Transparent))),
    ) {
        Spacer(Modifier.height(10.dp))
        Box(Modifier.padding(start = 0.dp)) { AestheticHeader(HomeStyle.MOOD_GRADIENT, shelf, index) }
        Run(shelf.items, 14.dp, snap = lead) { item ->
            Column(Modifier.width(side).tile(item, open, hold)) {
                Cover(item.thumbnailUrl, if (lead) HEADER_ART_PX else CARD_ART_PX,
                    Modifier.shadow(10.dp, RoundedCornerShape(22.dp)).size(side).clip(RoundedCornerShape(22.dp)))
                Spacer(Modifier.height(8.dp))
                Text(item.title, fontSize = if (lead) 17.sp else 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onBackground)
                val sub = localizeCardSubtitle(item.subtitle)
                if (sub.isNotBlank()) Text(sub, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

private fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue

// MARK: - Story Rings

@Composable
private fun StoryRing(item: ShelfItem, modifier: Modifier) {
    val accent = LocalVeloraTheme.current.accentColor
    val ring = Brush.sweepGradient(listOf(accent, Color(0xFFFF4F9A), Color(0xFFFF9F43), Color(0xFFFFD84D), accent))
    Column(modifier.width(82.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(82.dp).border(3.dp, ring, CircleShape).padding(6.dp)) {
            Cover(item.thumbnailUrl, ROW_ART_PX, Modifier.fillMaxSize().clip(CircleShape))
        }
        Text(item.title, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun RingRun(items: List<ShelfItem>, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Run(items, 14.dp) { item -> StoryRing(item, Modifier.tile(item, open, hold)) }
}

@Composable
private fun StoryCard(item: ShelfItem, w: Dp, h: Dp, px: Int, modifier: Modifier) {
    val shape = RoundedCornerShape(18.dp)
    Box(modifier.size(w, h).clip(shape).border(0.5.dp, Color.White.copy(alpha = 0.12f), shape)) {
        Cover(item.thumbnailUrl, px, Modifier.fillMaxSize())
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))))
                .padding(12.dp).padding(top = 40.dp),
        ) {
            Text(item.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val sub = localizeCardSubtitle(item.subtitle)
            if (sub.isNotBlank()) Text(sub, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// MARK: - Neon Night

@Composable
private fun NeonCard(item: ShelfItem, side: Dp, px: Int, modifier: Modifier) {
    val glow = LocalVeloraTheme.current.accentColor
    val shape = RoundedCornerShape(12.dp)
    Column(modifier.width(side)) {
        Cover(item.thumbnailUrl, px, Modifier.shadow(12.dp, shape, ambientColor = glow, spotColor = glow).size(side).clip(shape).border(1.5.dp, glow, shape))
        Spacer(Modifier.height(8.dp))
        Text(item.title.uppercase(), fontFamily = Mono, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onBackground)
        val sub = localizeCardSubtitle(item.subtitle)
        if (sub.isNotBlank()) Text(sub, fontFamily = Mono, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun NeonPulse(color: Color) {
    val reduce by PlayerSettings.reduceAnimation.collectAsStateWithLifecycle()
    val alpha = if (reduce || com.music.bitchord.ui.velora.rememberCoolMode()) 0.8f else {
        val pulse = rememberInfiniteTransition(label = "neonPulse")
        pulse.animateFloat(0.45f, 1f, infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse), label = "neonAlpha").value
    }
    Box(Modifier.size(9.dp).drawBehind {
        drawCircle(color.copy(alpha = alpha * 0.35f), radius = size.minDimension * (0.5f + alpha))
        drawCircle(color.copy(alpha = alpha))
    })
}


// MARK: - Heroes

/** The layout's opening: its own arrangement, every item of the shelf reachable by swiping sideways. */
@Composable
internal fun AestheticHero(style: HomeStyle, shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) =
    AestheticOpening(style, shelf, width, open, hold)

@Composable
private fun AestheticOpening(style: HomeStyle, shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    when (style) {
        HomeStyle.SHORTCUT_GRID -> ShortcutGridHero(shelf, width, open, hold)
        HomeStyle.MOOD_GRADIENT -> MoodBand(shelf, 0, width, lead = true, open, hold)
        HomeStyle.STORY_RINGS -> {
            val cardW = minOf((width - Gutter * 2) * 0.62f, 250.dp)
            Column(Modifier.padding(bottom = 26.dp)) {
                Box(Modifier.padding(vertical = 6.dp)) { RingRun(shelf.items.take(12), open, hold) }
                AestheticHeader(style, shelf, 0)
                Run(shelf.items, 12.dp, snap = true) { item -> StoryCard(item, cardW, cardW * 1.5f, HEADER_ART_PX, Modifier.tile(item, open, hold)) }
            }
        }
        HomeStyle.DAILY_MIX_TILES -> Column(Modifier.padding(bottom = 26.dp)) {
            // Every mix as a tile, two rows that slide sideways together.
            AestheticHeader(style, shelf, 0)
            androidx.compose.foundation.lazy.grid.LazyHorizontalGrid(
                rows = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
                contentPadding = PaddingValues(horizontal = Gutter),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth().height(196.dp * 2 + 12.dp),
            ) {
                items(shelf.items.size) { i ->
                    val item = shelf.items[i]
                    MixTile(item, i + 1, 156.dp, 196.dp, Modifier.tile(item, open, hold))
                }
            }
        }
        HomeStyle.MAGAZINE_COVER -> MagazineHero(shelf, width, open, hold)
        HomeStyle.VINYL_WALL -> VinylWallHero(style, shelf, width, open, hold)
        HomeStyle.MINIMAL_MONO -> MonoHero(shelf, width, open, hold)
        else -> NeonHero(shelf, width, open, hold)
    }
}

// MARK: - Daily Mix Tiles, Magazine Cover, Vinyl Wall, Minimal Mono

private val MixColors = listOf(Color(0xFF1C9973), Color(0xFFDB5433), Color(0xFF524DD1), Color(0xFFD69E1F), Color(0xFFC7387A), Color(0xFF217ABF))

@Composable
private fun MixTile(item: ShelfItem, number: Int, w: Dp, h: Dp, modifier: Modifier) {
    val cover = w * 0.56f
    Box(modifier.size(w, h).clip(RoundedCornerShape(14.dp)).background(MixColors[(number - 1) % MixColors.size])) {
        Text("%02d".format(number), fontSize = (w.value * 0.26f).sp, fontWeight = FontWeight.Black, color = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.padding(10.dp))
        Cover(item.thumbnailUrl, CARD_ART_PX, Modifier.offset(w - cover - 8.dp, h * 0.2f).rotate(6f).shadow(8.dp, RoundedCornerShape(6.dp))
            .size(cover).clip(RoundedCornerShape(6.dp)))
        Text(item.title, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.BottomStart).padding(10.dp))
    }
}

@Composable
private fun VinylSleeve(item: ShelfItem, side: Dp, px: Int) {
    val peek = side * 0.16f
    Box(Modifier.size(side, side + peek)) {
        Box(Modifier.align(Alignment.TopCenter).size(side * 0.9f).clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFF383838), Color(0xFF0A0A0A)))).border(1.2.dp, Color.White.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center) {
            Box(Modifier.size(side * 0.74f).border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape))
            Box(Modifier.size(side * 0.58f).border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape))
            Box(Modifier.size(side * 0.2f).clip(CircleShape).background(Color(0xFFED4D4D)))
        }
        Cover(item.thumbnailUrl, px, Modifier.padding(top = peek).shadow(6.dp, RoundedCornerShape(3.dp)).size(side).clip(RoundedCornerShape(3.dp)))
    }
}

@Composable
private fun VinylWallHero(style: HomeStyle, shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val side = 150.dp
    val rowH = side * 1.16f + 28.dp
    Column(Modifier.padding(bottom = 26.dp)) {
        AestheticHeader(style, shelf, 0)
        // Every sleeve hung on the wall in two rows that slide sideways together.
        androidx.compose.foundation.lazy.grid.LazyHorizontalGrid(
            rows = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
            contentPadding = PaddingValues(horizontal = Gutter),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxWidth().height(rowH * 2 + 14.dp),
        ) {
            items(shelf.items.size) { i ->
                val item = shelf.items[i]
                Column(Modifier.width(side).tile(item, open, hold)) {
                    VinylSleeve(item, side, CARD_ART_PX)
                    Text(item.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun MagazineHero(shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val w = (width - Gutter * 2) * 0.9f
    val h = w * 1.28f
    // A magazine cover per release, swiped through one at a time: masthead, the release's title as the
    // headline, and the next releases as cover lines.
    Box(Modifier.padding(bottom = 26.dp)) {
        Run(shelf.items, 14.dp, snap = true) { item ->
            val position = shelf.items.indexOf(item)
            val lines = shelf.items.drop(position + 1).take(3)
            Box(Modifier.shadow(14.dp, RoundedCornerShape(6.dp)).size(w, h).clip(RoundedCornerShape(6.dp)).tile(item, open, hold)) {
                Cover(item.thumbnailUrl, HEADER_ART_PX, Modifier.fillMaxSize())
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.75f)))))
                Column(Modifier.fillMaxSize().padding(18.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("VELORA", fontFamily = FontFamily.Serif, fontSize = 42.sp, fontWeight = FontWeight.Black, color = Color.White, modifier = Modifier.weight(1f))
                        Text("NO. %02d".format(position + 1), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, color = Color.White)
                    }
                    Text(localizeShelfTitle(shelf.title).uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, color = Color.White.copy(alpha = 0.85f))
                    Spacer(Modifier.weight(1f))
                    Column(Modifier.width(w * 0.62f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        lines.forEach { line ->
                            Row(Modifier.height(androidx.compose.foundation.layout.IntrinsicSize.Min)) {
                                Box(Modifier.width(2.dp).fillMaxHeight().background(Color.White))
                                Text(line.title, fontFamily = FontFamily.Serif, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(item.title, fontFamily = FontFamily.Serif, fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    val sub = localizeCardSubtitle(item.subtitle)
                    if (sub.isNotBlank()) Text(sub, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 14.sp, color = Color.White.copy(alpha = 0.9f), maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun MonoHero(shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val w = (width - Gutter * 2) * 0.86f
    val onBg = MaterialTheme.colorScheme.onBackground
    Column(Modifier.padding(bottom = 26.dp)) {
        Text(localizeShelfTitle(shelf.title).lowercase(), fontSize = 13.sp, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = Gutter).padding(bottom = 10.dp))
        // Large grey covers with light lowercase titles, swiped through one at a time.
        Run(shelf.items, 16.dp, snap = true) { item ->
            Column(Modifier.width(w).tile(item, open, hold)) {
                Cover(item.thumbnailUrl, HEADER_ART_PX, Modifier.size(w, w * 0.75f).grey())
                HorizontalDivider(thickness = 0.5.dp, color = onBg.copy(alpha = 0.25f), modifier = Modifier.padding(top = 10.dp))
                Text(item.title.lowercase(), fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.Light, color = onBg, maxLines = 2,
                    overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 10.dp))
                val sub = localizeCardSubtitle(item.subtitle)
                if (sub.isNotBlank()) Text(sub.lowercase(), fontSize = 13.sp, fontWeight = FontWeight.Light, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

/** Draws whatever it holds in greys only. */
private fun Modifier.grey(): Modifier = drawWithContent {
    val paint = androidx.compose.ui.graphics.Paint().apply {
        colorFilter = androidx.compose.ui.graphics.ColorFilter.colorMatrix(androidx.compose.ui.graphics.ColorMatrix().apply { setToSaturation(0f) })
    }
    drawIntoCanvas { canvas ->
        canvas.saveLayer(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height), paint)
        drawContent()
        canvas.restore()
    }
}

@Composable
private fun NeonHero(shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val glow = LocalVeloraTheme.current.accentColor
    val onBg = MaterialTheme.colorScheme.onBackground
    val side = (width - Gutter * 2) * 0.84f
    Column(Modifier.padding(bottom = 26.dp)) {
        Row(Modifier.padding(horizontal = Gutter).padding(bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            NeonPulse(glow)
            Spacer(Modifier.width(8.dp))
            Text("NOW · ${localizeShelfTitle(shelf.title).uppercase()}", fontFamily = Mono, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = onBg,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        // The whole shelf as big neon-framed covers, swiped through one at a time.
        Run(shelf.items, 16.dp, snap = true) { item ->
            Column {
                NeonCard(item, side, HEADER_ART_PX, Modifier.tile(item, open, hold))
                Text("%02d / %02d".format(shelf.items.indexOf(item) + 1, shelf.items.size), fontFamily = Mono, fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold, color = glow, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}
