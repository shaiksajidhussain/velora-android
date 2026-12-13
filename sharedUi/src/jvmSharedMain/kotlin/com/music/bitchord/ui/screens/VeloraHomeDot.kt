package com.music.bitchord.ui.screens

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
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sin

// Dot Matrix Home (iOS: HomeLayoutsDot.swift): a paged hero, three doors (Liked, Downloads, Jam),
// the song that is on and a row of recently played covers, in grey with one red accent.

/** The feed's Recents shelf, for the Dot Matrix opening to draw as its own row. */
internal val LocalHomeRecent = compositionLocalOf<HomeShelf?> { null }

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

@Composable
internal fun ColumnScope.DotHomeOpening(shelf: HomeShelf, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val concept = LocalConceptHome.current
    val liked = LocalHomeLiked.current
    val recents = LocalHomeRecent.current
    Column(Modifier.padding(start = Gutter, end = Gutter, top = 8.dp, bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DotHero(shelf.items.take(DOT_HERO_COUNT), open, hold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            // The liked shelf stops at twenty, so a full one only says "at least".
            val count = liked?.items?.size?.let { if (it >= 20) "20+" else "$it" }
            DotTile(Icons.Outlined.FavoriteBorder, "Liked Songs", count.orEmpty()) { open(LikedTile.item) }
            DotTile(Icons.Outlined.FileDownload, "Downloads", concept?.downloads?.toString().orEmpty()) { concept?.onDownloads?.invoke() }
            val members = concept?.jamMembers
            DotTile(Icons.Outlined.Group, "Jam", members?.let { "$it online" } ?: "Listen together", live = members != null) { concept?.onJam?.invoke() }
        }
        if (concept != null) DotNowPlaying(concept)
    }
    val played = recents?.items?.filterNot(LikedTile::isLiked)?.take(20).orEmpty()
    if (played.isNotEmpty()) DotRecents(played, concept, open, hold)
}

@Composable
private fun DotHero(items: List<ShelfItem>, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    if (items.isEmpty()) return
    val pager = rememberPagerState { items.size }
    Box(Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(24.dp))) {
        HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
            val item = items[page]
            Box(Modifier.fillMaxSize().longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } })) {
                LineCover(DesignLine.DOT, item.thumbnailUrl, Modifier.fillMaxSize(), 0.dp, HEADER_ART_PX)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.45f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.85f))))
                Row(
                    Modifier.align(Alignment.BottomStart).padding(start = 18.dp, end = 18.dp, bottom = 28.dp),
                    verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DotTitle(item.title, 24.dp, Color.White)
                        Text(localizeCardSubtitle(item.subtitle), color = Color.White.copy(alpha = 0.75f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Box(Modifier.size(52.dp).clip(CircleShape).background(Color.White).clickable { open(item) }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.PlayArrow, "Play ${item.title}", tint = Color.Black, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
        val accent = MaterialTheme.colorScheme.primary
        Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(items.size) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(if (it == pager.currentPage) accent else Color.White.copy(alpha = 0.3f)))
            }
        }
    }
}

@Composable
private fun RowScope.DotTile(icon: ImageVector, title: String, detail: String, live: Boolean = false, onClick: () -> Unit) {
    val ink = MaterialTheme.colorScheme.onBackground
    Column(Modifier.weight(1f).heightIn(min = 116.dp).lineSurface(DesignLine.DOT, radius = 18.dp).clickable(onClick = onClick).padding(14.dp)) {
        Icon(icon, null, tint = ink, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(16.dp))
        Text(title, color = ink, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (live) {
            Text(
                "Live", color = MaterialTheme.colorScheme.onPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary).padding(horizontal = 6.dp),
            )
        }
        Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun DotNowPlaying(concept: ConceptHome) {
    val song = concept.song ?: return
    val ink = MaterialTheme.colorScheme.onBackground
    val accent = MaterialTheme.colorScheme.primary
    var fraction by remember { mutableStateOf(0f) }
    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(song.videoId, concept.isPlaying) {
        while (true) {
            val (position, duration) = concept.progress()
            fraction = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
            if (!concept.isPlaying) break
            // The dots move while the song does.
            delay(200)
            tick += 200
        }
    }
    Row(
        Modifier.fillMaxWidth().lineSurface(DesignLine.DOT, radius = 22.dp).clickable(onClick = concept.onOpenPlayer).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        LineCover(DesignLine.DOT, song.thumbnailUrl, Modifier.size(76.dp), 14.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            DotTitle(song.title, 15.dp)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(song.artist, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Canvas(Modifier.size(39.dp, 25.dp)) {
                    val time = tick / 200.0
                    for (column in 0 until 7) {
                        val dots = 1 + (abs(sin(time * 0.7 + column * 1.9)) * 4).toInt()
                        for (row in 0 until dots) {
                            drawCircle(accent, 1.5.dp.toPx(), Offset((column * 6 + 1.5f).dp.toPx(), size.height - (row * 5 + 1.5f).dp.toPx()))
                        }
                    }
                }
            }
            Canvas(Modifier.fillMaxWidth().height(10.dp)) {
                val count = (size.width / 8.dp.toPx()).toInt().coerceAtLeast(2)
                val knob = ((count - 1) * fraction).toInt()
                val edge = 4.5.dp.toPx()
                for (index in 0 until count) {
                    val x = edge + index * (size.width - 2 * edge) / (count - 1)
                    drawCircle(ink.copy(alpha = if (index <= knob) 1f else 0.35f), if (index == knob) edge else 2.dp.toPx(), Offset(x, size.height / 2))
                }
            }
        }
        Box(Modifier.size(52.dp).clip(CircleShape).clickable(onClick = concept.onPlayPause), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    ink, size.minDimension / 2 - 2.dp.toPx(),
                    style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 6.dp.toPx()))),
                )
            }
            Icon(if (concept.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (concept.isPlaying) "Pause" else "Play", tint = ink)
        }
    }
}

@Composable
private fun DotRecents(items: List<ShelfItem>, concept: ConceptHome?, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val ink = MaterialTheme.colorScheme.onBackground
    Column(Modifier.padding(bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = Gutter), verticalAlignment = Alignment.CenterVertically) {
            DotText("RECENTLY PLAYED", 16.dp)
            Spacer(Modifier.weight(1f))
            Row(Modifier.clickable { concept?.onHistory?.invoke() }, verticalAlignment = Alignment.CenterVertically) {
                Text("View All", color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Icon(Icons.Rounded.ChevronRight, null, tint = ink, modifier = Modifier.size(18.dp))
            }
        }
        LazyRow(contentPadding = PaddingValues(horizontal = Gutter), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items) { item ->
                Column(
                    Modifier.width(112.dp).longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } }),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    LineCover(DesignLine.DOT, item.thumbnailUrl, Modifier.size(112.dp), 16.dp)
                    Text(item.title, color = ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(localizeCardSubtitle(item.subtitle), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
