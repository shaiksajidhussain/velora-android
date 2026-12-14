package com.music.bitchord.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.HEADER_ART_PX
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ROW_ART_PX
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.ui.components.longPressMenuClickable
import com.music.bitchord.ui.theme.rememberArtworkPalette
import com.music.bitchord.ui.velora.HomeStyle
import com.music.bitchord.ui.velora.LocalVeloraTheme
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Ten Home layouts, each with an opening of its own and a way of drawing the shelves under it
// (iOS: HomeLayoutsConcepts.swift). They draw the feed HomeScreen loads, with the same open and menu
// actions. Three of them (Monthly Pulse, Daylight, Orbit) also read this device's listening history,
// and fall back to the feed while there is none. Nothing moves by itself, and nothing blurs.

/** This month's listening, as the layouts that are built from it need it. */
data class ConceptMonth(
    val minutes: Long,
    val artists: List<ShelfItem>,
    val songs: List<ShelfItem>,
    /** Milliseconds listened in each hour of the day. */
    val hourOfDay: List<Long>,
)

/** What the openings need from the app: who is listening, the player, and where their buttons lead. */
class ConceptHome(
    val name: String?,
    val avatar: String?,
    val song: Song?,
    val isPlaying: Boolean,
    val onPlayPause: () -> Unit,
    val onNext: () -> Unit,
    val onPrevious: () -> Unit,
    val onShuffle: () -> Unit,
    val onLike: () -> Unit,
    val onLibrary: () -> Unit,
    val onExplore: () -> Unit,
    val onSearch: () -> Unit,
    val onHistory: () -> Unit,
    val onReplay: () -> Unit,
    val loadMonth: suspend () -> ConceptMonth?,
    /** The playing song's position and length in milliseconds, for the layouts that show them. */
    val progress: () -> Pair<Long, Long> = { 0L to 0L },
    /** Whether the playing song is liked, for the hearts these layouts draw. */
    val liked: Boolean = false,
    // What the Dot Matrix opening adds: its doors, the counts on them and the way into the player.
    val onMixes: () -> Unit = {},
    val onArtists: () -> Unit = {},
    val onPlaylists: () -> Unit = {},
    val onAlbums: () -> Unit = {},
    val onDownloads: () -> Unit = {},
    val onJam: () -> Unit = {},
    val onOpenPlayer: () -> Unit = {},
    val downloads: Int = 0,
    /** Liked songs and playlists in the library, or null until it has loaded. */
    val likedCount: String? = null,
    val playlists: Int? = null,
    /** Who is in the Jam, or null outside one. */
    val jamMembers: Int? = null,
)

internal val LocalConceptHome = compositionLocalOf<ConceptHome?> { null }

/** The listener's liked songs, for a layout that gives them a row of their own. */
internal val LocalHomeLiked = compositionLocalOf<HomeShelf?> { null }

/** The ten layouts drawn by this file. */
val HomeStyle.isConcept: Boolean
    get() = when (this) {
        HomeStyle.MONTHLY_PULSE, HomeStyle.SOUND_INDEX, HomeStyle.GLASS_CONSOLE, HomeStyle.HELLO, HomeStyle.SOFT_PRESS,
        HomeStyle.AFTERGLOW, HomeStyle.OFFSET, HomeStyle.DAYLIGHT, HomeStyle.ORBIT, HomeStyle.STRATA -> true
        else -> false
    }

/** The colour of the layout's own light. */
private val HomeStyle.conceptTint: Color
    get() = when (this) {
        HomeStyle.MONTHLY_PULSE -> Color(0xFFB02E32)
        HomeStyle.SOUND_INDEX -> Color(0xFFFF7A1F)
        HomeStyle.GLASS_CONSOLE -> Color(0xFFC8641F)
        HomeStyle.HELLO -> Color(0xFFA0378C)
        HomeStyle.SOFT_PRESS -> Color(0xFF4C5BD4)
        HomeStyle.AFTERGLOW -> Color(0xFF2AA7B5)
        HomeStyle.DAYLIGHT -> Color(0xFFC25C6A)
        HomeStyle.ORBIT -> Color(0xFF3F4C96)
        HomeStyle.STRATA -> Color(0xFF2F8F6B)
        else -> Color.Black
    }

private val Gutter = 20.dp

private fun hourNow() = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

private fun softBase(canvas: Color): Color =
    if (canvas.luminance() < 0.5f) lerp(canvas, Color.White, 0.09f) else lerp(canvas, Color.Black, 0.08f)

// MARK: - Backdrop

/** The still light behind a concept layout. Drawn only when no background of the listener's is on. */
internal fun DrawScope.conceptBackdrop(style: HomeStyle, canvas: Color) {
    val light = canvas.luminance() > 0.5f
    val strength = if (light) 0.5f else 1f
    val w = size.width
    fun glow(color: Color, alpha: Float, x: Float, y: Float, radius: Float) {
        val centre = Offset(size.width * x, size.height * y)
        drawRect(Brush.radialGradient(listOf(color.copy(alpha = alpha * strength), Color.Transparent), centre, radius))
    }
    val tint = style.conceptTint
    when (style) {
        // Raised surfaces only read on a page of their own shade.
        HomeStyle.SOFT_PRESS -> drawRect(softBase(canvas))
        HomeStyle.MONTHLY_PULSE -> glow(tint, 0.7f, 1f, 0f, w * 0.95f)
        HomeStyle.SOUND_INDEX -> { glow(tint, 0.75f, 1.05f, 0.12f, w * 0.85f); glow(tint, 0.55f, 0.8f, 1.05f, w * 0.8f) }
        HomeStyle.GLASS_CONSOLE -> { glow(tint, 0.75f, 0f, 0.45f, w); glow(tint, 0.5f, 1f, 0.78f, w * 0.8f) }
        HomeStyle.HELLO -> { glow(tint, 0.65f, 0.1f, 0f, w * 0.8f); glow(Color(0xFFC0603F), 0.45f, 0.75f, 0.02f, w * 0.55f) }
        HomeStyle.AFTERGLOW -> { glow(tint, 0.55f, 0.2f, 0.22f, w); glow(Color(0xFF2D4D9C), 0.5f, 0.95f, 0.5f, w * 0.9f) }
        HomeStyle.DAYLIGHT -> drawRect(Brush.verticalGradient(daylightSky(hourNow()).map { it.copy(alpha = 0.7f * strength) } + Color.Transparent))
        HomeStyle.ORBIT -> glow(tint, 0.6f, 0.46f, 0.3f, w)
        HomeStyle.STRATA -> glow(tint, 0.35f, 0.5f, 0f, w)
        else -> Unit
    }
}

/** Daylight's sky for the hour it is. */
private fun daylightSky(hour: Int): List<Color> = when (hour) {
    in 5..10 -> listOf(Color(0xFF6FA8DC), Color(0xFFF2C09A))
    in 11..16 -> listOf(Color(0xFF3D8BD9), Color(0xFF8FD0E8))
    in 17..20 -> listOf(Color(0xFF4B3A7A), Color(0xFFD9744F))
    else -> listOf(Color(0xFF141A44), Color(0xFF3A1C46))
}

private fun partOfDay(hour: Int) = when (hour) {
    in 5..11 -> "Morning"
    in 12..16 -> "Afternoon"
    in 17..21 -> "Evening"
    else -> "Night"
}

// MARK: - Pieces

private val ink: Color @Composable get() = MaterialTheme.colorScheme.onBackground
private val quiet: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

@Composable
private fun Modifier.press(item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?): Modifier =
    longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } })

/** A flat translucent panel: it looks like glass over a still background and costs nothing. */
@Composable
private fun Modifier.pane(radius: Dp, strength: Float = 0.07f): Modifier {
    val shape = RoundedCornerShape(radius)
    return clip(shape).background(ink.copy(alpha = strength)).border(0.8.dp, ink.copy(alpha = 0.11f), shape)
}

/** Soft Press's surface: raised off the page, or pressed into it. Drawn with plain shapes, no blur. */
@Composable
private fun Modifier.soft(radius: Dp, pressed: Boolean = false): Modifier {
    val canvas = MaterialTheme.colorScheme.background
    val dark = canvas.luminance() < 0.5f
    val base = softBase(canvas)
    val shade = Color.Black.copy(alpha = if (dark) 0.6f else 0.17f)
    val light = Color.White.copy(alpha = if (dark) 0.07f else 0.9f)
    return drawBehind {
        val corner = CornerRadius(radius.toPx().coerceAtMost(size.minDimension / 2))
        if (!pressed) {
            // Six faint copies, each a little wider, add up to a soft edge.
            val shift = 5.dp.toPx()
            for (step in 1..6) {
                val spread = step * 1.2.dp.toPx()
                val grown = Size(size.width + spread * 2, size.height + spread * 2)
                val round = CornerRadius(corner.x + spread)
                drawRoundRect(shade.copy(alpha = shade.alpha / 5), Offset(shift - spread, shift - spread), grown, round)
                drawRoundRect(light.copy(alpha = light.alpha / 5), Offset(-shift - spread, -shift - spread), grown, round)
            }
            drawRoundRect(base, cornerRadius = corner)
        } else {
            drawRoundRect(base, cornerRadius = corner)
            drawRoundRect(
                Brush.linearGradient(listOf(shade.copy(alpha = shade.alpha * 0.8f), Color.Transparent, light.copy(alpha = light.alpha * 0.8f))),
                cornerRadius = corner,
            )
        }
    }
}

@Composable
private fun Art(url: String?, modifier: Modifier, corner: Dp = 10.dp, px: Int = CARD_ART_PX, shape: Shape = RoundedCornerShape(corner)) {
    Box(modifier.clip(shape).background(MaterialTheme.colorScheme.surfaceVariant)) {
        AsyncImage(model = url.artworkAt(px), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun Line(text: String, size: TextUnit, weight: FontWeight = FontWeight.Normal, color: Color = ink, lines: Int = 1, modifier: Modifier = Modifier) {
    Text(text, fontSize = size, lineHeight = size * 1.2f, fontWeight = weight, color = color, maxLines = lines, overflow = TextOverflow.Ellipsis, modifier = modifier)
}

@Composable
private fun Words(item: ShelfItem, size: TextUnit = 14.sp, modifier: Modifier = Modifier) {
    Column(modifier) {
        Line(item.title, size, FontWeight.SemiBold)
        val sub = localizeCardSubtitle(item.subtitle)
        if (sub.isNotBlank()) Line(sub, 12.sp, color = quiet)
    }
}

/** A round button of a fixed size, filled or as a faint disc. */
@Composable
private fun RoundKey(
    icon: ImageVector, label: String, size: Dp = 48.dp, modifier: Modifier = Modifier,
    fill: Color = ink.copy(alpha = 0.1f), tint: Color = ink, onClick: () -> Unit,
) {
    Box(modifier.size(size).clip(CircleShape).background(fill).clickable(onClickLabel = label, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(size * 0.46f))
    }
}

/** The layouts' heart: filled while the playing song is liked. */
@Composable
private fun LikeKey(home: ConceptHome?, size: Dp, modifier: Modifier) {
    val liked = home?.liked == true
    RoundKey(
        if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, if (liked) "Remove like" else "Like", size, modifier,
        fill = Color.Transparent, tint = if (liked) Color(0xFFFF4D6D) else ink,
    ) { home?.onLike?.invoke() }
}

/** A disc with an icon that is only decoration: the card around it takes the tap. */
@Composable
private fun Disc(icon: ImageVector, size: Dp, fill: Color = ink.copy(alpha = 0.1f), tint: Color = ink) {
    Box(Modifier.size(size).clip(CircleShape).background(fill), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(size * 0.5f))
    }
}

@Composable
private fun Title(text: String, size: TextUnit = 20.sp, weight: FontWeight = FontWeight.Bold, color: Color = ink) {
    Line(text, size, weight, color, modifier = Modifier.fillMaxWidth().padding(horizontal = Gutter).padding(top = 8.dp, bottom = 12.dp))
}

/** A row of cards that slides sideways. */
@Composable
private fun Run(items: List<ShelfItem>, spacing: Dp = 12.dp, alignment: Alignment.Vertical = Alignment.Top, card: @Composable (Int, ShelfItem) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = Gutter),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = alignment,
    ) {
        itemsIndexed(items) { position, item -> card(position, item) }
    }
}

// MARK: - Shelves

@Composable
private fun ConceptHeader(style: HomeStyle, title: String) {
    when (style) {
        HomeStyle.SOUND_INDEX -> Column(Modifier.fillMaxWidth().padding(horizontal = Gutter).padding(top = 8.dp, bottom = 12.dp)) {
            Box(Modifier.size(48.dp, 2.dp).background(LocalVeloraTheme.current.accentColor))
            Text(title.uppercase(), fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.5.sp, color = ink, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp))
        }
        HomeStyle.AFTERGLOW -> Title(title, 15.sp, FontWeight.SemiBold, quiet)
        HomeStyle.OFFSET -> Title(title, 26.sp, FontWeight.ExtraBold)
        HomeStyle.DAYLIGHT -> Title(title, 22.sp, FontWeight.Light)
        HomeStyle.HELLO -> Title(title, 22.sp, FontWeight.SemiBold)
        else -> Title(title)
    }
}

@Composable
internal fun ConceptRow(style: HomeStyle, shelf: HomeShelf, index: Int, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    if (style == HomeStyle.STRATA) return StrataSheet(localizeShelfTitle(shelf.title), shelf.items, index, open, hold)
    val pageWidth = width - Gutter * 2 - 24.dp
    Column(Modifier.padding(bottom = 26.dp)) {
        ConceptHeader(style, localizeShelfTitle(shelf.title))
        when (style) {
            HomeStyle.MONTHLY_PULSE ->
                if (shelf.isMostlySongs) RankedSongs(shelf.items, width, open, hold) else RankedCards(shelf.items, open, hold)
            HomeStyle.SOUND_INDEX -> SidewaysPages(shelf.items, 3, pageWidth, spacing = 12.dp) { _, page ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { page.forEach { IndexRow(it, Modifier.press(it, open, hold)) } }
            }
            HomeStyle.GLASS_CONSOLE -> Run(shelf.items) { _, item ->
                Column(Modifier.width(156.dp).pane(28.dp).press(item, open, hold).padding(12.dp)) {
                    Art(item.thumbnailUrl, Modifier.size(132.dp), 18.dp)
                    Words(item, modifier = Modifier.padding(top = 10.dp))
                }
            }
            HomeStyle.HELLO -> SidewaysPages(shelf.items, 3, pageWidth, spacing = 12.dp) { _, page ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { page.forEach { PlayRow(it, Modifier.press(it, open, hold)) } }
            }
            HomeStyle.SOFT_PRESS -> Run(shelf.items, 18.dp) { _, item ->
                Column(Modifier.padding(vertical = 10.dp).width(160.dp).soft(26.dp).press(item, open, hold).padding(12.dp)) {
                    Box(Modifier.size(136.dp).soft(22.dp, pressed = true).padding(8.dp)) { Art(item.thumbnailUrl, Modifier.fillMaxSize(), 16.dp) }
                    Words(item, modifier = Modifier.padding(top = 10.dp))
                }
            }
            HomeStyle.AFTERGLOW -> Run(shelf.items, 14.dp) { _, item ->
                Column(Modifier.width(108.dp).press(item, open, hold)) {
                    Art(item.thumbnailUrl, Modifier.size(108.dp), 16.dp)
                    Line(item.title, 12.sp, FontWeight.Medium, modifier = Modifier.padding(top = 8.dp))
                }
            }
            // A large cover, then a small one dropped below the line, and so on.
            HomeStyle.OFFSET -> Run(shelf.items, 18.dp) { position, item ->
                val large = position % 2 == 0
                val side = if (large) 190.dp else 118.dp
                Column(Modifier.padding(top = if (large) 0.dp else 64.dp).width(side).press(item, open, hold)) {
                    Art(item.thumbnailUrl, Modifier.size(side, if (large) 230.dp else side), 4.dp)
                    Words(item, modifier = Modifier.padding(top = 8.dp))
                }
            }
            HomeStyle.DAYLIGHT -> SidewaysPages(shelf.items, 3, pageWidth, spacing = 12.dp) { _, page ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { page.forEach { RoundRow(it, Modifier.press(it, open, hold)) } }
            }
            HomeStyle.ORBIT -> Run(shelf.items, 14.dp, Alignment.CenterVertically) { position, item ->
                val side = if (position % 2 == 0) 132.dp else 100.dp
                Column(Modifier.width(side).press(item, open, hold), horizontalAlignment = Alignment.CenterHorizontally) {
                    Art(item.thumbnailUrl, Modifier.size(side), shape = CircleShape)
                    Line(item.title, 12.sp, FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                }
            }
            else -> Unit
        }
    }
}

/** Sound Index's row: a wide picture, a name, a line about it. */
@Composable
private fun IndexRow(item: ShelfItem, modifier: Modifier) {
    Row(Modifier.fillMaxWidth().pane(18.dp, 0.06f).then(modifier).padding(start = 8.dp, top = 8.dp, bottom = 8.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Art(item.thumbnailUrl, Modifier.size(96.dp, 62.dp), 12.dp, ROW_ART_PX)
        Words(item, 16.sp, Modifier.weight(1f).padding(horizontal = 14.dp))
        Icon(Icons.Rounded.ChevronRight, null, tint = ink, modifier = Modifier.size(22.dp))
    }
}

/** Hello's row: a rounded cover and a round play button. */
@Composable
private fun PlayRow(item: ShelfItem, modifier: Modifier) {
    Row(Modifier.fillMaxWidth().then(modifier), verticalAlignment = Alignment.CenterVertically) {
        Art(item.thumbnailUrl, Modifier.size(64.dp), 18.dp, ROW_ART_PX)
        Words(item, 16.sp, Modifier.weight(1f).padding(horizontal = 14.dp))
        Disc(if (item.videoId != null) Icons.Rounded.PlayArrow else Icons.Rounded.ChevronRight, 42.dp)
    }
}

/** Daylight's row: a round cover on a soft pill. */
@Composable
private fun RoundRow(item: ShelfItem, modifier: Modifier) {
    Row(Modifier.fillMaxWidth().pane(24.dp, 0.08f).then(modifier).padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Art(item.thumbnailUrl, Modifier.size(52.dp), px = ROW_ART_PX, shape = CircleShape)
        Words(item, 16.sp, Modifier.weight(1f).padding(horizontal = 14.dp))
        Icon(Icons.Rounded.ChevronRight, null, tint = quiet, modifier = Modifier.size(20.dp))
    }
}

/** Songs numbered, four to a column. */
@Composable
private fun RankedSongs(items: List<ShelfItem>, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    SidewaysPages(items, 4, width - Gutter * 2 - 24.dp, spacing = 16.dp) { start, page ->
        Column {
            page.forEachIndexed { offset, item ->
                Row(Modifier.fillMaxWidth().press(item, open, hold).padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Art(item.thumbnailUrl, Modifier.size(46.dp), 7.dp, ROW_ART_PX)
                    Text("${start + offset + 1}", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = ink, textAlign = TextAlign.Center,
                        modifier = Modifier.padding(start = 12.dp).width(24.dp))
                    Words(item, modifier = Modifier.weight(1f).padding(start = 10.dp))
                    if (hold != null) RoundKey(Icons.Rounded.MoreVert, "More for ${item.title}", 36.dp, fill = Color.Transparent) { hold(item) }
                }
                Box(Modifier.fillMaxWidth().padding(start = 92.dp).height(0.5.dp).background(ink.copy(alpha = 0.1f)))
            }
        }
    }
}

/** Tall cards with their place in the list set large. */
@Composable
private fun RankedCards(items: List<ShelfItem>, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?, numbered: Boolean = true) {
    Run(items) { position, item ->
        Box(Modifier.size(142.dp, 196.dp).clip(RoundedCornerShape(18.dp)).press(item, open, hold)) {
            Art(item.thumbnailUrl, Modifier.fillMaxSize(), 18.dp, HEADER_ART_PX)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
                0f to Color.Black.copy(alpha = 0.35f), 0.35f to Color.Transparent, 0.5f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.82f))))
            if (numbered) Text("${position + 1}", fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(start = 12.dp))
            Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                Line(item.title, 14.sp, FontWeight.Bold, Color.White, lines = 2)
                Line(localizeCardSubtitle(item.subtitle), 12.sp, color = Color.White.copy(alpha = 0.85f))
            }
        }
    }
}

/** Strata's shelf: a sheet laid over the one above it. */
@Composable
private fun StrataSheet(title: String, items: List<ShelfItem>, depth: Int, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val canvas = MaterialTheme.colorScheme.background
    // Four shades, repeating; all close enough to the canvas that the theme's text stays legible.
    val mixes = if (canvas.luminance() < 0.5f) floatArrayOf(0.52f, 0.4f, 0.28f, 0.16f) else floatArrayOf(0.12f, 0.2f, 0.29f, 0.37f)
    val shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)
    Column(
        Modifier
            // The next sheet slides over this one's foot.
            .layout { measurable, constraints ->
                val placed = measurable.measure(constraints)
                layout(placed.width, (placed.height - 24.dp.roundToPx()).coerceAtLeast(0)) { placed.place(0, 0) }
            }
            .fillMaxWidth()
            .shadow(14.dp, shape)
            .clip(shape)
            .background(lerp(canvas, HomeStyle.STRATA.conceptTint, mixes[depth.coerceAtLeast(0) % mixes.size]))
            .border(0.6.dp, ink.copy(alpha = 0.14f), shape)
            .padding(top = 4.dp, bottom = 44.dp),
    ) {
        Title(title)
        Run(items) { _, item ->
            Column(Modifier.width(124.dp).press(item, open, hold)) {
                Art(item.thumbnailUrl, Modifier.size(124.dp, 104.dp), 18.dp)
                Line(item.title, 12.sp, FontWeight.SemiBold, modifier = Modifier.padding(top = 7.dp))
            }
        }
    }
}

// MARK: - Openings

/** Kept between visits, so scrolling back to the top doesn't empty the opening while it reads again. */
private var lastMonth: ConceptMonth? = null

/** The top of a concept layout: its own opening, then what is left of the first shelf in the layout's rows. */
@Composable
internal fun ConceptHero(style: HomeStyle, shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val home = LocalConceptHome.current
    val needsMonth = style == HomeStyle.MONTHLY_PULSE || style == HomeStyle.DAYLIGHT || style == HomeStyle.ORBIT
    val month by produceState(if (needsMonth) lastMonth else null, style, home == null) {
        if (needsMonth) home?.loadMonth?.invoke()?.let { value = it; lastMonth = it }
    }
    Column(Modifier.fillMaxWidth()) {
        when (style) {
            HomeStyle.MONTHLY_PULSE -> Pulse(month, home, width, open, hold)
            HomeStyle.SOUND_INDEX -> SoundIndex()
            HomeStyle.GLASS_CONSOLE -> Console(shelf, home, open, hold)
            HomeStyle.HELLO -> Hello(shelf.items.take(HeroPicks), home, open, hold)
            HomeStyle.SOFT_PRESS -> SoftPress(shelf.items.firstOrNull(), home, open, hold)
            HomeStyle.AFTERGLOW -> Afterglow(shelf, open, hold)
            HomeStyle.OFFSET -> OffsetOpening(shelf, width, open, hold)
            HomeStyle.DAYLIGHT -> Daylight(shelf.items.take(HeroPicks), month, open, hold)
            HomeStyle.ORBIT -> Orbit(shelf, month, width, open, hold)
            HomeStyle.STRATA -> Column(Modifier.padding(horizontal = Gutter, vertical = 16.dp)) {
                Line("Layers of now", 30.sp, FontWeight.Bold)
                Line("Every shelf a sheet, one over the next.", 14.sp, color = quiet)
            }
            else -> Unit
        }
        // What the opening didn't already show of the first shelf.
        val shown = when (style) {
            HomeStyle.GLASS_CONSOLE -> 3
            HomeStyle.HELLO, HomeStyle.DAYLIGHT -> HeroPicks
            HomeStyle.SOFT_PRESS -> 1
            HomeStyle.AFTERGLOW -> 6
            HomeStyle.OFFSET -> 4
            else -> 0
        }
        val rest = shelf.items.drop(shown)
        if (rest.isNotEmpty()) ConceptRow(style, shelf.copy(items = rest), 0, width, open, hold)
    }
}

@Composable
private fun Pulse(month: ConceptMonth?, home: ConceptHome?, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val monthName = remember { SimpleDateFormat("MMMM", Locale.getDefault()).format(Date()) }
    val strong = SpanStyle(color = ink)
    val headline = buildAnnotatedString {
        if (month != null && month.songs.isNotEmpty()) {
            append("You listened for ")
            withStyle(strong) { append("%,d minutes".format(month.minutes)) }
            append(" this $monthName.")
        } else {
            append("Play something, and your $monthName shows up here.")
        }
    }
    Text(headline, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, color = quiet,
        modifier = Modifier.fillMaxWidth().clickable(enabled = home != null) { home?.onReplay?.invoke() }
            .padding(horizontal = Gutter).padding(top = 12.dp, bottom = 20.dp))
    val liked = LocalHomeLiked.current?.items.orEmpty()
    if (liked.isNotEmpty()) {
        Title("Your liked songs")
        Box(Modifier.padding(bottom = 26.dp)) { RankedCards(liked, open, hold, numbered = false) }
    } else if (month != null && month.artists.isNotEmpty()) {
        // Signed out, or nothing liked yet.
        Title("Your top artists")
        Box(Modifier.padding(bottom = 26.dp)) { RankedCards(month.artists, open, hold) }
    }
    if (month != null && month.songs.isNotEmpty()) {
        Title("Your top songs")
        Box(Modifier.padding(bottom = 26.dp)) { RankedSongs(month.songs, width, open, hold) }
    }
}

@Composable
private fun SoundIndex() {
    Column(Modifier.padding(horizontal = Gutter).padding(top = 8.dp, bottom = 12.dp)) {
        Text("SOUNDS", maxLines = 1, color = ink,
            style = TextStyle(fontSize = 76.sp, lineHeight = 80.sp, fontWeight = FontWeight.Black, textGeometricTransform = TextGeometricTransform(scaleX = 0.76f)))
        Box(Modifier.padding(vertical = 8.dp).size(64.dp, 2.dp).background(LocalVeloraTheme.current.accentColor))
        Text("PICKED FOR YOU", fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 5.sp, color = ink)
        Line("Start with one of these.", 14.sp, color = quiet, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun Console(shelf: HomeShelf, home: ConceptHome?, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val lead = shelf.items.firstOrNull()
    val playing = home?.song
    val page = MaterialTheme.colorScheme.background
    Column(Modifier.padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.fillMaxWidth().pane(40.dp).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)) {
            if (playing != null) {
                ConsoleHeader(playing.thumbnailUrl, "Continue listening", "${playing.title} · ${playing.artist}", Modifier)
            } else if (lead != null) {
                ConsoleHeader(lead.thumbnailUrl, "Start here", lead.title, Modifier.press(lead, open, hold))
            }
            Box(Modifier.size(196.dp).clip(CircleShape).background(ink.copy(alpha = 0.05f)).border(1.dp, ink.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center) {
                RoundKey(if (home?.isPlaying == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (home?.isPlaying == true) "Pause" else "Play",
                    90.dp, fill = ink, tint = page) { if (playing != null) home.onPlayPause() else if (lead != null) open(lead) }
                LikeKey(home, 44.dp, Modifier.offset(y = (-72).dp))
                RoundKey(Icons.Rounded.SkipNext, "Next", 44.dp, Modifier.offset(x = 72.dp), fill = Color.Transparent) { home?.onNext?.invoke() }
                RoundKey(Icons.Rounded.Shuffle, "Shuffle", 44.dp, Modifier.offset(y = 72.dp), fill = Color.Transparent) { home?.onShuffle?.invoke() }
                RoundKey(Icons.Rounded.SkipPrevious, "Previous", 44.dp, Modifier.offset(x = (-72).dp), fill = Color.Transparent) { home?.onPrevious?.invoke() }
            }
            Row(Modifier.fillMaxWidth()) {
                ConsoleKey(Icons.Rounded.LibraryMusic, "Library") { home?.onLibrary?.invoke() }
                ConsoleKey(Icons.Rounded.Explore, "Explore") { home?.onExplore?.invoke() }
                ConsoleKey(Icons.Rounded.Search, "Search") { home?.onSearch?.invoke() }
                ConsoleKey(Icons.Rounded.History, "History") { home?.onHistory?.invoke() }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            shelf.items.drop(1).take(2).forEach { item ->
                Column(Modifier.weight(1f).pane(30.dp).press(item, open, hold).padding(16.dp)) {
                    Words(item, modifier = Modifier.padding(bottom = 12.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Art(item.thumbnailUrl, Modifier.size(64.dp), 16.dp)
                        Spacer(Modifier.weight(1f))
                        Disc(Icons.Rounded.PlayArrow, 44.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsoleHeader(art: String?, eyebrow: String, title: String, modifier: Modifier) {
    Row(Modifier.fillMaxWidth().then(modifier), verticalAlignment = Alignment.CenterVertically) {
        Art(art, Modifier.size(56.dp), 14.dp, ROW_ART_PX)
        Column(Modifier.padding(start = 14.dp)) {
            Line(eyebrow, 12.sp, color = quiet)
            Line(title, 16.sp, FontWeight.SemiBold)
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.ConsoleKey(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        RoundKey(icon, label, 54.dp, onClick = onClick)
        Line(label, 12.sp, FontWeight.Medium, quiet, modifier = Modifier.padding(top = 8.dp))
    }
}

/** How many picks the layouts with one large card let you swipe through. */
private const val HeroPicks = 5

@Composable
private fun HeroPager(items: List<ShelfItem>, card: @Composable (Int, ShelfItem) -> Unit) {
    val pager = rememberPagerState { items.size }
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalPager(
            state = pager,
            // Edge to edge, so the next card slides in from the side of the screen.
            modifier = Modifier.layout { measurable, constraints ->
                val edge = Gutter.roundToPx()
                val full = constraints.maxWidth + edge * 2
                val placed = measurable.measure(constraints.copy(minWidth = full, maxWidth = full))
                layout(constraints.maxWidth, placed.height) { placed.place(-edge, 0) }
            },
            contentPadding = PaddingValues(horizontal = Gutter),
            pageSpacing = 10.dp,
        ) { page -> card(page, items[page]) }
        if (items.size > 1) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)) {
                repeat(items.size) { page ->
                    val current = page == pager.currentPage
                    Box(Modifier.size(if (current) 16.dp else 6.dp, 6.dp).clip(CircleShape).background(ink.copy(alpha = if (current) 0.85f else 0.25f)))
                }
            }
        }
    }
}

@Composable
private fun Hello(picks: List<ShelfItem>, home: ConceptHome?, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Column(Modifier.padding(horizontal = Gutter).padding(top = 8.dp, bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Art(home?.avatar, Modifier.size(56.dp), px = ROW_ART_PX, shape = CircleShape)
            Spacer(Modifier.weight(1f))
            RoundKey(Icons.Rounded.Search, "Search") { home?.onSearch?.invoke() }
            RoundKey(Icons.Rounded.FavoriteBorder, "Library") { home?.onLibrary?.invoke() }
        }
        val first = home?.name?.trim()?.substringBefore(' ')?.takeIf { it.isNotBlank() }
        val greeting = buildAnnotatedString {
            if (first == null) {
                append("Hey there")
            } else {
                append("Hey, ")
                withStyle(SpanStyle(brush = Brush.horizontalGradient(listOf(Color(0xFFE8608A), Color(0xFFF59A3C))))) { append(first) }
            }
        }
        Text(greeting, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (picks.isNotEmpty()) HeroPager(picks) { _, item -> FeatureCard(item, Modifier.press(item, open, hold)) }
    }
}

/** The large card, always warm with dark text, whatever the theme. */
@Composable
private fun FeatureCard(item: ShelfItem, modifier: Modifier) {
    val dark = Color(0xFF1E1207)
    Row(
        Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(30.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFFFFC276), Color(0xFFFF8E6E))))
            .then(modifier).padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).fillMaxHeight().padding(end = 12.dp)) {
            Line(item.title, 22.sp, FontWeight.Bold, dark, lines = 2)
            Line(localizeCardSubtitle(item.subtitle), 13.sp, FontWeight.Medium, dark.copy(alpha = 0.8f), lines = 2, modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.weight(1f))
            Disc(Icons.Rounded.PlayArrow, 50.dp, dark, Color.White)
        }
        Art(item.thumbnailUrl, Modifier.size(140.dp, 154.dp), 22.dp, HEADER_ART_PX)
    }
}

@Composable
private fun SoftPress(lead: ShelfItem?, home: ConceptHome?, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val hour = hourNow()
    val playing = home?.song
    Column(Modifier.fillMaxWidth().padding(horizontal = Gutter).padding(top = 8.dp, bottom = 26.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Line(if (hour < 12) "Good morning" else if (hour < 17) "Good afternoon" else "Good evening", 28.sp, FontWeight.Bold, modifier = Modifier.fillMaxWidth())
        if (lead == null) return@Column
        Box(Modifier.padding(top = 8.dp).size(240.dp).soft(120.dp).press(lead, open, hold).padding(16.dp).soft(104.dp, pressed = true).padding(14.dp)) {
            Art(playing?.thumbnailUrl ?: lead.thumbnailUrl, Modifier.fillMaxSize(), px = HEADER_ART_PX, shape = CircleShape)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Line(playing?.title ?: lead.title, 20.sp, FontWeight.Bold)
            Line(playing?.artist ?: localizeCardSubtitle(lead.subtitle), 14.sp, color = quiet)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundKey(Icons.Rounded.Shuffle, "Shuffle", 54.dp, Modifier.soft(27.dp), fill = Color.Transparent) { home?.onShuffle?.invoke() }
            RoundKey(if (home?.isPlaying == true) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (home?.isPlaying == true) "Pause" else "Play",
                72.dp, fill = LocalVeloraTheme.current.accentColor, tint = Color.White) { if (playing != null) home.onPlayPause() else open(lead) }
            LikeKey(home, 54.dp, Modifier.soft(27.dp))
        }
    }
}

@Composable
private fun ColumnScope.Afterglow(shelf: HomeShelf, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val lead = shelf.items.firstOrNull() ?: return
    val glow = rememberArtworkPalette(lead.thumbnailUrl).accent
    Column(Modifier.align(Alignment.CenterHorizontally).fillMaxWidth().padding(horizontal = Gutter).padding(top = 16.dp, bottom = 34.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Line("Picked for you", 15.sp, FontWeight.Medium, quiet)
        Column(Modifier.press(lead, open, hold), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            // The cover's own colour spilling around it: one still gradient.
            Art(lead.thumbnailUrl, Modifier.drawBehind {
                drawCircle(Brush.radialGradient(listOf(glow.copy(alpha = 0.65f), Color.Transparent), center, size.width * 0.95f), size.width * 0.95f)
            }.size(240.dp).shadow(24.dp, RoundedCornerShape(22.dp)), 22.dp, HEADER_ART_PX)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(lead.title, fontSize = 30.sp, lineHeight = 35.sp, fontWeight = FontWeight.Bold, color = ink, textAlign = TextAlign.Center,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Line(localizeCardSubtitle(lead.subtitle), 14.sp, color = quiet)
            }
            Disc(Icons.Rounded.PlayArrow, 78.dp, ink, MaterialTheme.colorScheme.background)
        }
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
            shelf.items.drop(1).take(5).forEach { item ->
                Art(item.thumbnailUrl, Modifier.weight(1f, fill = false).size(58.dp).aspectRatio(1f).press(item, open, hold), 12.dp, ROW_ART_PX)
            }
        }
    }
}

@Composable
private fun OffsetOpening(shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val gap = 18.dp
    val inner = width - Gutter * 2
    val wide = (inner - gap) * 0.62f
    val narrow = inner - gap - wide
    val items = shelf.items.take(4)
    val today = remember { SimpleDateFormat("EEEE d MMMM", Locale.getDefault()).format(Date()) }

    @Composable
    fun Piece(position: Int, w: Dp, h: Dp, top: Dp) {
        val item = items.getOrNull(position) ?: return
        Column(Modifier.padding(top = top).width(w).press(item, open, hold)) {
            Art(item.thumbnailUrl, Modifier.size(w, h), 4.dp, HEADER_ART_PX)
            Words(item, modifier = Modifier.padding(top = 8.dp))
        }
    }

    Column(Modifier.padding(horizontal = Gutter).padding(top = 10.dp, bottom = 34.dp), verticalArrangement = Arrangement.spacedBy(26.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("Listen", fontSize = 44.sp, lineHeight = 46.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.4).sp, color = ink)
                Text("slowly.", fontSize = 44.sp, lineHeight = 46.sp, fontWeight = FontWeight.Light, letterSpacing = (-1.4).sp, color = ink)
            }
            Line(today, 12.sp, FontWeight.Medium, quiet, modifier = Modifier.padding(bottom = 8.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) { Piece(0, wide, wide * 1.28f, 0.dp); Piece(1, narrow, narrow, 78.dp) }
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) { Piece(2, narrow, narrow, 34.dp); Piece(3, wide, wide * 1.1f, 0.dp) }
    }
}

@Composable
private fun Daylight(picks: List<ShelfItem>, month: ConceptMonth?, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val hour = hourNow()
    val hours = month?.hourOfDay.orEmpty()
    val peak = (hours.maxOrNull() ?: 0L).coerceAtLeast(1L)
    val time = remember(hour) { DateFormat.getTimeInstance(DateFormat.SHORT).format(Date()) }
    Column(Modifier.padding(horizontal = Gutter).padding(top = 10.dp, bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Column {
            Line(time, 15.sp, FontWeight.Medium, quiet)
            Line(partOfDay(hour), 46.sp, FontWeight.Light)
        }
        if (hours.size == 24 && hours.any { it > 0 }) {
            Column {
                Row(Modifier.fillMaxWidth().height(58.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
                    hours.forEachIndexed { slot, ms ->
                        Box(Modifier.weight(1f).height((6f + 52f * ms / peak).dp).clip(CircleShape).background(ink.copy(alpha = if (slot == hour) 1f else 0.32f)))
                    }
                }
                Line("When you listen this month", 12.sp, color = quiet, modifier = Modifier.padding(top = 6.dp))
            }
        }
        if (picks.isNotEmpty()) {
            HeroPager(picks) { page, item -> DaylightCard(item, if (page == 0) "Right now" else "Up next", Modifier.press(item, open, hold)) }
        }
    }
}

@Composable
private fun DaylightCard(item: ShelfItem, eyebrow: String, modifier: Modifier) {
    Row(Modifier.fillMaxWidth().pane(30.dp, 0.1f).then(modifier).padding(16.dp)) {
        Art(item.thumbnailUrl, Modifier.size(136.dp), 20.dp, HEADER_ART_PX)
        Column(Modifier.weight(1f).height(136.dp).padding(start = 18.dp)) {
            Line(eyebrow, 12.sp, FontWeight.SemiBold, LocalVeloraTheme.current.accentColor)
            Line(item.title, 20.sp, FontWeight.Bold, lines = 2, modifier = Modifier.padding(top = 6.dp))
            Spacer(Modifier.weight(1f))
            Disc(Icons.Rounded.PlayArrow, 46.dp, ink, MaterialTheme.colorScheme.background)
        }
    }
}

/** Centre and size of each circle, on a 390 × 380 field. */
private val Orbits = listOf(
    Triple(180, 176, 190), Triple(314, 74, 104), Triple(78, 312, 112), Triple(294, 304, 128), Triple(66, 80, 80), Triple(186, 332, 70),
)

@Composable
private fun ColumnScope.Orbit(shelf: HomeShelf, month: ConceptMonth?, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val artists = month?.artists.orEmpty()
    val enough = artists.size >= 3
    // Without enough history the circles are the first shelf's covers.
    val circles = (if (enough) artists else shelf.items).take(Orbits.size)
    val scale = (width / 390.dp).coerceAtMost(1.3f)
    Column(Modifier.padding(horizontal = Gutter).padding(top = 10.dp, bottom = 8.dp)) {
        Line("Your orbit", 32.sp, FontWeight.Bold)
        Line(if (enough) "Bigger circle, more minutes this month." else "Your artists gather here as you listen.", 14.sp, color = quiet)
    }
    Box(Modifier.align(Alignment.CenterHorizontally).padding(bottom = 12.dp).size(390.dp * scale, 380.dp * scale)) {
        circles.forEachIndexed { position, item ->
            val (x, y, base) = Orbits[position]
            val side = base.dp * scale
            Box(
                Modifier.offset(x.dp * scale - side / 2, y.dp * scale - side / 2).size(side).clip(CircleShape)
                    .press(item, open, hold),
                contentAlignment = Alignment.Center,
            ) {
                Art(item.thumbnailUrl, Modifier.fillMaxSize(), shape = CircleShape)
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.38f)).border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape))
                Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    val size = if (side > 90.dp) 15.sp else 11.sp
                    Text(item.title, fontSize = size, lineHeight = size * 1.2f, fontWeight = FontWeight.Bold, color = Color.White,
                        textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (side > 100.dp && enough) Text(item.subtitle, fontSize = 11.sp, color = Color.White)
                }
            }
        }
    }
}
