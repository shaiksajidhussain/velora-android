package com.music.bitchord.ui.screens

import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.data.model.HEADER_ART_PX
import kotlinx.coroutines.delay
import com.music.bitchord.data.model.Song
import androidx.compose.ui.geometry.Size
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.foundation.layout.BoxWithConstraints
import com.music.bitchord.data.model.MoodGenre
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.ui.components.longPressMenuClickable
import com.music.bitchord.ui.velora.DesignLine
import com.music.bitchord.ui.velora.DotText
import com.music.bitchord.ui.velora.canDrawDots
import com.music.bitchord.ui.velora.lineSurface

// Dot Matrix Home (iOS: HomeLayoutsDot.swift): a wide mix card, three doors (Liked, Downloads,
// Playlists), the song that is on, Recently Played and the lead shelf, with one red accent.

/** The feed's Recents shelf, for the Dot Matrix opening to draw as its own row. */
internal val LocalHomeRecent = compositionLocalOf<HomeShelf?> { null }

/** The feed's daily mixes, for the Dot Matrix hero and the Neo Brutalism slabs. */
internal val LocalHomeMix = compositionLocalOf<HomeShelf?> { null }

private val Gutter = 20.dp
internal const val DOT_HERO_COUNT = 4

/** The dot lettering where it can spell the words and stays readable, plain bold type otherwise. */
@Composable
private fun DotTitle(text: String, height: Dp, color: Color = MaterialTheme.colorScheme.onBackground) {
    if (canDrawDots(text) && text.length <= 18) {
        DotText(text, height, color = color)
    } else {
        Text(text, color = color, fontSize = (height.value * 1.15f).sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** The category row in the mood chips' place: Home and the moods filter the feed, the rest open their own page. */
@Composable
internal fun DotHomeChips(concept: ConceptHome, moods: List<MoodGenre>, selected: MoodGenre?, onPick: (MoodGenre) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = Gutter, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        DotChip("Home", selected == null) { selected?.let(onPick) }
        DotChip("For You", false, concept.onExplore)
        DotChip("Mixes", false, concept.onMixes)
        DotChip("Artists", false, concept.onArtists)
        DotChip("Albums", false, concept.onAlbums)
        moods.forEach { mood -> DotChip(mood.title, mood == selected) { onPick(mood) } }
    }
}

@Composable
private fun DotChip(title: String, on: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        Modifier.clip(CircleShape).background(if (on) colors.primary else Color.Transparent).clickable(onClick = onClick)
            .heightIn(min = 34.dp).padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(title, color = if (on) colors.onPrimary else colors.onBackground, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** The little red level meter beside the wordmark. */
@Composable
internal fun DotLevels(color: Color) {
    Canvas(Modifier.size(23.dp, 16.dp)) {
        listOf(1, 2, 4, 2, 3, 1).forEachIndexed { column, dots ->
            for (row in 0 until dots) {
                drawCircle(color, 1.3.dp.toPx(), Offset((column * 4 + 1.3f).dp.toPx(), (14.3f - row * 4).dp.toPx()))
            }
        }
    }
}

/** A wide card paging through the daily mixes, the library doors, what is playing, Recently Played and the lead shelf. */
@Composable
internal fun ColumnScope.DotHomeOpening(shelf: HomeShelf, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val concept = LocalConceptHome.current
    val liked = LocalHomeLiked.current
    val recents = LocalHomeRecent.current
    val mixes = LocalHomeMix.current
    // The daily mixes where the feed has them; otherwise the lead shelf opens the page.
    val heroes = (mixes ?: shelf).items.take(DOT_HERO_COUNT)
    val covers = if (mixes == null) shelf.items.drop(DOT_HERO_COUNT) else shelf.items
    Column(Modifier.padding(start = Gutter, end = Gutter, top = 4.dp, bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        DotHero(heroes, Modifier.fillMaxWidth(), open, hold)
        Row(Modifier.fillMaxWidth().height(96.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            // The library once it has loaded; until then the feed's first twenty liked songs.
            val likedCount = concept?.likedCount ?: liked?.items?.size?.let { if (it >= 20) "20+" else "$it" }
            DotDoor("Liked Songs", likedCount.orEmpty(), { DotText("♡", 22.dp) }) { open(LikedTile.item) }
            DotDoor("Downloads", concept?.downloads?.toString().orEmpty(), { DoorGlyph(Icons.Outlined.FileDownload) }) { concept?.onDownloads?.invoke() }
            DotDoor("Playlists", concept?.playlists?.toString().orEmpty(), { DoorGlyph(Icons.AutoMirrored.Outlined.FormatListBulleted) }) {
                concept?.onPlaylists?.invoke()
            }
        }
        if (concept?.song != null) DotNowPlaying(concept, concept.song)
        // Only while there is a Jam to go back to.
        concept?.jamMembers?.let { members -> DotJam(members) { concept.onJam() } }
    }
    val played = recents?.items?.filterNot(LikedTile::isLiked)?.take(20).orEmpty()
    if (played.isNotEmpty()) {
        DotCoverRow("Recently Played", played, { concept?.onHistory?.invoke() }, open, hold, action = "View All", wide = true)
    }
    if (covers.isNotEmpty()) DotCoverRow(localizeShelfTitle(shelf.title), covers.take(20), null, open, hold)
}

/** The song in the player: its cover, its name in dots, a round key and how far it has got. */
@Composable
private fun DotNowPlaying(concept: ConceptHome, song: Song) {
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .border(1.2.dp, colors.onBackground.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            .clickable(onClickLabel = "Open player", onClick = concept.onOpenPlayer).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        LineCover(DesignLine.DOT, song.thumbnailUrl, Modifier.size(80.dp), 12.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Now Playing", color = colors.onSurfaceVariant, fontSize = 12.sp)
                    DotTitle(song.title, 15.dp)
                    Text(song.artist, color = colors.onSurfaceVariant, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Box(
                    Modifier.size(46.dp).clip(CircleShape).background(colors.primary).clickable(onClick = concept.onPlayPause),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (concept.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        if (concept.isPlaying) "Pause" else "Play",
                        tint = colors.onPrimary, modifier = Modifier.size(24.dp),
                    )
                }
            }
            DotProgress(concept.progress)
        }
    }
}

/** A row of small squares, red as far as the song has played. It reads the position twice a second. */
@Composable
private fun DotProgress(progress: () -> Pair<Long, Long>) {
    val read by rememberUpdatedState(progress)
    val fraction by produceState(0f) {
        while (true) {
            val (position, duration) = read()
            value = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
            delay(500)
        }
    }
    val played = MaterialTheme.colorScheme.primary
    val rest = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.28f)
    Canvas(Modifier.fillMaxWidth().height(5.dp)) {
        val step = 9.dp.toPx()
        val count = ((size.width + 4.dp.toPx()) / step).toInt()
        for (index in 0 until count) {
            drawRect(if (index < fraction * count) played else rest, Offset(index * step, 0f), Size(5.dp.toPx(), 5.dp.toPx()))
        }
    }
}

@Composable
private fun DotHero(items: List<ShelfItem>, modifier: Modifier, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val pager = rememberPagerState { items.size }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(pager, Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(22.dp))) { page ->
            val item = items[page]
            Box(Modifier.fillMaxSize().longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } })) {
                LineCover(DesignLine.DOT, item.thumbnailUrl, Modifier.fillMaxSize(), 0.dp, HEADER_ART_PX)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.45f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.88f))))
                Row(
                    Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DotTitle(item.title, 22.dp, Color.White)
                        Text(localizeCardSubtitle(item.subtitle), color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Box(
                        Modifier.size(44.dp).clip(CircleShape).background(Color.White).clickable { open(item) },
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Rounded.PlayArrow, "Play ${item.title}", tint = Color.Black, modifier = Modifier.size(24.dp)) }
                }
            }
        }
        if (items.size > 1) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(items.size) { index ->
                    Box(
                        Modifier.size(6.dp).clip(CircleShape).background(
                            if (index == pager.currentPage) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.DotDoor(title: String, detail: String, glyph: @Composable () -> Unit, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier.weight(1f).fillMaxHeight().clip(shape).background(colors.surfaceVariant.copy(alpha = 0.45f))
            .border(1.dp, colors.onBackground.copy(alpha = 0.24f), shape).clickable(onClick = onClick).padding(10.dp),
    ) {
        Box(Modifier.height(26.dp), contentAlignment = Alignment.CenterStart) { glyph() }
        Spacer(Modifier.weight(1f))
        Text(title, color = colors.onBackground, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(detail, color = colors.onSurfaceVariant, fontSize = 12.sp, maxLines = 1)
    }
}

@Composable
private fun DoorGlyph(icon: ImageVector) = Icon(icon, null, tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(24.dp))

@Composable
private fun DotJam(members: Int, onClick: () -> Unit) {
    val ink = MaterialTheme.colorScheme.onBackground
    Row(
        Modifier.fillMaxWidth().lineSurface(DesignLine.DOT, radius = 16.dp).clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Outlined.Group, null, tint = ink, modifier = Modifier.size(22.dp))
        Text("Jam", color = ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "Live", color = MaterialTheme.colorScheme.onPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary).padding(horizontal = 6.dp),
        )
        Spacer(Modifier.weight(1f))
        Text("$members online", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
    }
}

@Composable
private fun DotCoverRow(
    title: String,
    items: List<ShelfItem>,
    more: (() -> Unit)?,
    open: (ShelfItem) -> Unit,
    hold: ((ShelfItem) -> Unit)?,
    action: String? = null,
    wide: Boolean = false,
) {
    val ink = MaterialTheme.colorScheme.onBackground
    Column(Modifier.padding(bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            Modifier.fillMaxWidth().then(if (more != null) Modifier.clickable(onClick = more) else Modifier).padding(horizontal = Gutter),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f).semantics { heading() }) {
                if (canDrawDots(title) && title.length <= 24) {
                    DotText(title, 18.dp)
                } else {
                    Text(title, color = ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (more != null) {
                if (action != null) Text(action, color = ink, fontSize = 13.sp)
                Icon(Icons.Rounded.ChevronRight, "View All".takeIf { action == null }, tint = ink, modifier = Modifier.size(20.dp))
            }
        }
        BoxWithConstraints {
        val card = if (wide) (maxWidth - Gutter * 2 - 20.dp) / 3 else 104.dp
        val tall = if (wide) card * 0.76f else 104.dp
        LazyRow(contentPadding = PaddingValues(horizontal = Gutter), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items) { item ->
                Column(
                    Modifier.width(card).longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } }),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    LineCover(DesignLine.DOT, item.thumbnailUrl, Modifier.size(card, tall), 14.dp)
                    Text(item.title, color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(localizeCardSubtitle(item.subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
    }
}
