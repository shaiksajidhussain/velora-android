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
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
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
import com.music.bitchord.data.model.MoodGenre
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.ui.components.longPressMenuClickable
import com.music.bitchord.ui.velora.DesignLine
import com.music.bitchord.ui.velora.DotText
import com.music.bitchord.ui.velora.canDrawDots
import com.music.bitchord.ui.velora.lineSurface
import java.util.Calendar

// Dot Matrix Home (iOS: HomeLayoutsDot.swift): a paged hero, three doors (Liked, Downloads, Jam),
// the song that is on and a row of recently played covers, in grey with one red accent.

/** The feed's Recents shelf, for the Dot Matrix opening to draw as its own row. */
internal val LocalHomeRecent = compositionLocalOf<HomeShelf?> { null }

/** The feed's daily mixes, for the Dot Matrix hero and the Neo Brutalism slabs. */
internal val LocalHomeMix = compositionLocalOf<HomeShelf?> { null }

private val Gutter = 20.dp
internal const val DOT_HERO_COUNT = 5

/** The dot lettering where it can spell the words and stays readable, plain bold type otherwise. */
@Composable
private fun DotTitle(text: String, height: Dp, color: Color = MaterialTheme.colorScheme.onBackground) {
    if (canDrawDots(text) && text.length <= 18) {
        DotText(text, height, color = color)
    } else {
        Text(text, color = color, fontSize = (height.value * 1.15f).sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** The category row in the mood chips' place: For You and the moods filter the feed, the rest open their own page. */
@Composable
internal fun DotHomeChips(concept: ConceptHome, moods: List<MoodGenre>, selected: MoodGenre?, onPick: (MoodGenre) -> Unit) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = Gutter, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DotChip("For You", selected == null) { selected?.let(onPick) }
        moods.forEach { mood -> DotChip(mood.title, mood == selected) { onPick(mood) } }
        DotChip("Mixes", false, concept.onMixes)
        DotChip("Playlists", false, concept.onPlaylists)
        DotChip("Artists", false, concept.onArtists)
        DotChip("Albums", false, concept.onAlbums)
        DotChip("Genres", false, concept.onExplore)
    }
}

@Composable
private fun DotChip(title: String, on: Boolean, onClick: () -> Unit) {
    val ink = MaterialTheme.colorScheme.onBackground
    Box(
        Modifier.clip(CircleShape).background(if (on) ink else Color.Transparent).clickable(onClick = onClick)
            .heightIn(min = 34.dp).padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(title, color = if (on) MaterialTheme.colorScheme.background else ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** The time of day in dot lettering, a line under it and a still dotted waveform. */
@Composable
internal fun DotGreeting() {
    val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val part = when (hour) { in 5..11 -> "Morning"; in 12..16 -> "Afternoon"; in 17..20 -> "Evening"; else -> "Night" }
    val ink = MaterialTheme.colorScheme.onBackground
    Column(Modifier.fillMaxWidth().padding(start = Gutter, end = Gutter, top = 4.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        DotText("Good $part", 30.dp, Modifier.semantics { heading() })
        Row(verticalAlignment = Alignment.Bottom) {
            Text("Your music, your style.", Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            Canvas(Modifier.size(99.dp, 30.dp)) {
                listOf(1, 1, 2, 4, 2, 3, 6, 4, 4, 4, 2, 1, 1).forEachIndexed { column, dots ->
                    for (row in 0 until dots) {
                        val y = size.height / 2 + (row - (dots - 1) / 2f) * 5.dp.toPx()
                        drawCircle(ink, 1.5.dp.toPx(), Offset((column * 8 + 1.5f).dp.toPx(), y))
                    }
                }
            }
        }
    }
}

/** A mix in focus beside Liked Songs and Downloads, then the lead shelf and Recently Played as rows of covers. */
@Composable
internal fun ColumnScope.DotHomeOpening(shelf: HomeShelf, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val concept = LocalConceptHome.current
    val liked = LocalHomeLiked.current
    val recents = LocalHomeRecent.current
    val mixes = LocalHomeMix.current
    // The daily mixes where the feed has them; otherwise the lead shelf opens the page.
    val heroes = (mixes ?: shelf).items.take(DOT_HERO_COUNT)
    val covers = if (mixes == null) shelf.items.drop(DOT_HERO_COUNT) else shelf.items
    Column(Modifier.padding(start = Gutter, end = Gutter, top = 6.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth().height(220.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DotHero(heroes, Modifier.weight(0.56f).fillMaxHeight(), open, hold)
            Column(Modifier.weight(0.44f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // The liked shelf stops at twenty, so a full one only says "at least".
                val count = liked?.items?.size?.let { if (it >= 20) "20+ tracks" else "$it tracks" }
                DotDoor(Icons.Outlined.FavoriteBorder, "Liked Songs", count.orEmpty()) { open(LikedTile.item) }
                DotDoor(Icons.Outlined.FileDownload, "Downloads", concept?.downloads?.let { "$it tracks" }.orEmpty()) { concept?.onDownloads?.invoke() }
            }
        }
        // Only while there is a Jam to go back to.
        concept?.jamMembers?.let { members -> DotJam(members) { concept.onJam() } }
    }
    if (covers.isNotEmpty()) DotCoverRow(localizeShelfTitle(shelf.title), covers.take(20), null, open, hold)
    val played = recents?.items?.filterNot(LikedTile::isLiked)?.take(20).orEmpty()
    if (played.isNotEmpty()) DotCoverRow("Recently Played", played, { concept?.onHistory?.invoke() }, open, hold)
}

@Composable
private fun DotHero(items: List<ShelfItem>, modifier: Modifier, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val pager = rememberPagerState { items.size }
    Box(modifier.clip(RoundedCornerShape(20.dp))) {
        HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
            val item = items[page]
            Box(Modifier.fillMaxSize().longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } })) {
                LineCover(DesignLine.DOT, item.thumbnailUrl, Modifier.fillMaxSize(), 0.dp, HEADER_ART_PX)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.45f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.88f))))
                Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier.align(Alignment.End).size(42.dp).clip(CircleShape).background(Color.White).clickable { open(item) },
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Rounded.PlayArrow, "Play ${item.title}", tint = Color.Black, modifier = Modifier.size(24.dp)) }
                    DotTitle(item.title, 17.dp, Color.White)
                    Text(localizeCardSubtitle(item.subtitle), color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.DotDoor(icon: ImageVector, title: String, detail: String, onClick: () -> Unit) {
    val ink = MaterialTheme.colorScheme.onBackground
    Row(
        Modifier.weight(1f).fillMaxWidth().lineSurface(DesignLine.DOT, radius = 16.dp)
            .border(1.dp, ink.copy(alpha = 0.14f), RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, null, tint = ink, modifier = Modifier.size(24.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = ink.copy(alpha = 0.5f), modifier = Modifier.size(14.dp))
    }
}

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
private fun DotCoverRow(title: String, items: List<ShelfItem>, more: (() -> Unit)?, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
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
            if (more != null) Icon(Icons.Rounded.ChevronRight, "View All", tint = ink, modifier = Modifier.size(20.dp))
        }
        LazyRow(contentPadding = PaddingValues(horizontal = Gutter), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items) { item ->
                Column(
                    Modifier.width(104.dp).longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } }),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    LineCover(DesignLine.DOT, item.thumbnailUrl, Modifier.size(104.dp), 14.dp)
                    Text(item.title, color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(localizeCardSubtitle(item.subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
