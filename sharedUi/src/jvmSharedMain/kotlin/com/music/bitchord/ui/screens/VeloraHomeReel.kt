package com.music.bitchord.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.ui.graphics.RectangleShape
import com.music.bitchord.data.model.HEADER_ART_PX
import com.music.bitchord.ui.components.ShimmerBox
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.music.bitchord.data.model.TopPick
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ROW_ART_PX
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.ui.components.longPressMenuClickable
import kotlinx.coroutines.delay
import kotlin.math.floor

/** The song that is playing, as the hero's first card. */
internal class ReelNow(val title: String, val artist: String, val cover: String?, val playing: Boolean, val onPlay: () -> Unit)

/** How long a card rests before the hero turns to the next. */
private const val REEL_REST_MS = 5500L
private const val REEL_TURN_MS = 1150
private val ReelEasing = CubicBezierEasing(0.32f, 0f, 0.15f, 1f)
// 5040 = 7!, so the first card sits on this page whatever the number of cards (the playing song can join late).
private const val REEL_START = 5040
private const val REEL_PAGES = 2 * REEL_START

/**
 * The Reel Home's opening: a tall hero of the day's Top Picks. The next card is not slid in beside the
 * last but wiped over it from the right, its edge bowed while a finger is turning it, the card it
 * covers drifting back and softening as it goes. Left alone it turns by itself every few seconds.
 *
 * [top] is drawn over the picture, at the head of the screen (the wordmark).
 */
@Composable
internal fun ReelHero(
    picks: List<TopPick>,
    listenerName: String?,
    topInset: Dp,
    onClick: (TopPick, String) -> Unit,
    modifier: Modifier = Modifier,
    /** The song that is playing, shown first; null for none. */
    now: ReelNow? = null,
    /** How far the list has scrolled the hero away, in pixels. */
    scrolled: () -> Float = { 0f },
    top: @Composable () -> Unit = {},
) {
    // A null entry is the playing song.
    val cards: List<TopPick?> = remember(picks, now?.title) { (if (now != null) listOf<TopPick?>(null) else emptyList()) + picks.take(6) }
    val density = LocalDensity.current
    val screenHeight = with(density) { LocalWindowInfo.current.containerSize.height.toDp() }
    val height = screenHeight * 0.6f
    if (cards.isEmpty()) {
        // Holds the hero's place while the picks load, so the list below it doesn't jump when they arrive.
        Box(modifier.fillMaxWidth().height(height + topInset)) {
            ShimmerBox(Modifier.fillMaxSize(), RectangleShape)
            Box(Modifier.fillMaxWidth().padding(top = topInset)) { top() }
        }
        return
    }
    // Starts on a random card each visit (as on iOS). REEL_START divides evenly by any count up to 7.
    val startPage = remember(cards.size) { REEL_START + kotlin.random.Random.nextInt(cards.size.coerceAtLeast(1)) }
    val pager = rememberPagerState(initialPage = startPage) { REEL_PAGES }
    val dragged by pager.interactionSource.collectIsDraggedAsState()
    // A swipe bows the wipe's edge; the automatic turn keeps it straight.
    val bow by animateFloatAsState(if (dragged) 1f else 0f, com.music.bitchord.ui.velora.VeloraMotion.ease(), label = "reelBow")
    LaunchedEffect(pager, dragged, cards.size) {
        if (dragged) return@LaunchedEffect
        delay(REEL_REST_MS)
        pager.animateScrollToPage(pager.currentPage + 1, animationSpec = tween(REEL_TURN_MS, easing = ReelEasing))
    }
    val canvas = MaterialTheme.colorScheme.background
    val heightPx = with(density) { (height + topInset).toPx() }
    // The hero arrives out of a blur rather than appearing.
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, tween(750, easing = ReelEasing)) }
    Box(
        modifier.fillMaxWidth().height(height + topInset).graphicsLayer {
            // Scrolled away, the hero drifts up slower than the list, softens and dims.
            val s = scrolled().coerceIn(0f, heightPx)
            val away = s / heightPx
            translationY = s * 0.35f
            alpha = (1f - 0.55f * away) * enter.value
            val r = 36f * away + 26f * (1f - enter.value)
            if (r > 0.5f) renderEffect = BlurEffect(r, r, TileMode.Decal)
        },
    ) {
        HorizontalPager(
            state = pager,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 1,
        ) { page ->
            val pick = cards[page % cards.size]
            val text = if (pick != null) cardText(pick, listenerName)
            else CardText(if (now?.playing == true) "Now playing" else "Continue", now?.title.orEmpty(), now?.artist.orEmpty())
            Box(
                Modifier
                    .fillMaxSize()
                    // The pager slides its pages; the wipe wants them still, so each is moved back.
                    .zIndex(if (page > floor(pager.currentPage + pager.currentPageOffsetFraction).toInt()) 1f else 0f)
                    .graphicsLayer {
                        val position = pager.currentPage + pager.currentPageOffsetFraction
                        val behind = position - page
                        val base = floor(position).toInt()
                        val w = size.width
                        when (page) {
                            base -> {
                                // The card being covered: drifts left and softens as the next arrives.
                                val f = position - base
                                translationX = behind * w - f * w * 0.18f
                                val r = 22f * f
                                if (r > 0.5f) renderEffect = BlurEffect(r, r, TileMode.Decal)
                                alpha = 1f
                            }
                            base + 1 -> {
                                val f = position - base
                                translationX = behind * w
                                // The incoming card settles from a little large.
                                val s = 1f + 0.06f * (1f - f)
                                scaleX = s
                                scaleY = s
                                clip = true
                                shape = ReelWipe(left = (1f - f) * w, bow = bow * 90.dp.toPx())
                                alpha = 1f
                            }
                            else -> alpha = 0f
                        }
                    },
            ) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant)) {
                    if (pick != null) TopPickHeroArt(pick)
                    else AsyncImage(model = now?.cover.artworkAt(HEADER_ART_PX), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
                // Dark at the head for the wordmark, and into the page's own colour at the foot, so the
                // shelves start inside the picture.
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color.Black.copy(alpha = 0.45f), 0.28f to Color.Transparent)))
                // An eased fade to the page colour in 24 steps from 42% down (a straight ramp shows a hard line).
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(*Array(25) { i ->
                    val t = i / 24f
                    val eased = t * t * (3f - 2f * t)
                    (0.42f + 0.58f * t) to canvas.copy(alpha = eased)
                })))
                Column(
                    Modifier.align(Alignment.BottomStart).padding(start = 22.dp, end = 22.dp, bottom = 26.dp)
                        .graphicsLayer { reelSettle(pager.currentPage + pager.currentPageOffsetFraction, page, 1f) },
                ) {
                    Text(text.eyebrow, color = Color.White.copy(alpha = 0.69f), fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    Text(text.title, color = Color.White, fontSize = 36.sp, lineHeight = 40.sp, fontWeight = FontWeight.Black, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (text.subtitle.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(text.subtitle, color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(
                        Modifier
                            // The pill settles a beat after the words.
                            .graphicsLayer { reelSettle(pager.currentPage + pager.currentPageOffsetFraction, page, 2f) }
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.64f))
                            .clickable { if (pick != null) onClick(pick, text.title) else now?.onPlay?.invoke() }
                            .padding(start = 16.dp, end = 22.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val pausing = pick == null && now?.playing == true
                        Icon(if (pausing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF2F2F2F), modifier = Modifier.size(22.dp))
                        Text(if (pausing) "Pause" else "Play", color = Color(0xFF2F2F2F), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().padding(top = topInset).align(Alignment.TopStart)) { top() }
        // Where in the turn it is.
        val current = (pager.currentPage + if (pager.currentPageOffsetFraction > 0.5f) 1 else 0) % cards.size
        Row(
            Modifier.align(Alignment.BottomEnd).padding(end = 22.dp, bottom = 34.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            cards.indices.forEach { i ->
                Box(Modifier.height(5.dp).width(if (i == current) 16.dp else 5.dp).background(Color.White.copy(alpha = if (i == current) 0.95f else 0.4f), CircleShape))
            }
        }
    }
}

/** The part of a card a wipe has uncovered: everything right of [left], the edge bowed out by [bow]. */
private class ReelWipe(val left: Float, val bow: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val h = size.height
        val path = Path().apply {
            moveTo(size.width * 2f, -h)
            lineTo(left, -h)
            lineTo(left, 0f)
            cubicTo(left - bow, h * 0.3f, left - bow, h * 0.7f, left, h)
            lineTo(left, h * 2f)
            lineTo(size.width * 2f, h * 2f)
            close()
        }
        return Outline.Generic(path)
    }
}


// MARK: - Shelves

private val ReelGutter = 20.dp

/** A shelf in the Reel Home: a label over a bold title, then cover cards, song pages or a ranked list. */
@Composable
internal fun ReelRow(shelf: HomeShelf, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Column(Modifier.reelAppear(shelf.title).padding(bottom = 28.dp)) {
        ReelHeader(shelf)
        val ranked = shelf.title.let { t -> t.contains("most played", true) || t.contains("top songs", true) || t.contains("your top", true) }
        when {
            ranked && shelf.isMostlySongs -> ReelSongPages(shelf.items, width, open, hold, ranked = true)
            shelf.isMostlySongs -> ReelSongPages(shelf.items, width, open, hold, ranked = false)
            else -> LazyRow(
                contentPadding = PaddingValues(horizontal = ReelGutter),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) { itemsIndexed(shelf.items) { _, item -> ReelCard(item, open, hold) } }
        }
    }
}

@Composable
private fun ReelHeader(shelf: HomeShelf) {
    Column(Modifier.fillMaxWidth().padding(horizontal = ReelGutter).padding(bottom = 12.dp)) {
        if (shelf.subtitle.isNotBlank()) {
            Text(localizeShelfSubtitle(shelf.subtitle), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(
            localizeShelfTitle(shelf.title), fontSize = 23.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp,
            color = MaterialTheme.colorScheme.onBackground, maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
    }
}

/** A rounded cover with its name and artist under it. */
@Composable
private fun ReelCard(item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier.width(132.dp).longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } }),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        AsyncImage(
            model = item.thumbnailUrl.artworkAt(CARD_ART_PX), contentDescription = null, contentScale = ContentScale.Crop,
            modifier = Modifier.size(132.dp).clip(shape).background(MaterialTheme.colorScheme.surfaceVariant)
                .border(0.5.dp, Color.White.copy(alpha = 0.08f), shape),
        )
        Column {
            Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onBackground)
            val sub = localizeCardSubtitle(item.subtitle)
            if (sub.isNotBlank()) Text(sub, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Songs, three to a page with the next page peeking in; [ranked] puts a large number before each. */
@Composable
private fun ReelSongPages(items: List<ShelfItem>, width: Dp, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?, ranked: Boolean) {
    SidewaysPages(items, 3, width - ReelGutter * 2 - 24.dp, spacing = 12.dp) { start, page ->
        Column {
            page.forEachIndexed { position, item ->
                Row(
                    Modifier.fillMaxWidth().longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } }).padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (ranked) {
                        Text("${start + position + 1}", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.width(34.dp))
                    }
                    AsyncImage(
                        model = item.thumbnailUrl.artworkAt(ROW_ART_PX), contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.title, fontSize = 16.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onBackground)
                        val sub = localizeCardSubtitle(item.subtitle)
                        if (sub.isNotBlank()) Text(sub, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (hold != null) {
                        Box(
                            Modifier.padding(start = 8.dp).size(32.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.14f)).clickable { hold(item) },
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Rounded.MoreHoriz, "More for ${item.title}", tint = MaterialTheme.colorScheme.onBackground, modifier = Modifier.size(20.dp)) }
                    }
                }
            }
        }
    }
}

/** The words of an incoming card arrive out of a blur, rising into place; [power] > 1 makes them lag. */
private fun androidx.compose.ui.graphics.GraphicsLayerScope.reelSettle(position: Float, page: Int, power: Float) {
    val base = floor(position).toInt()
    val raw = if (page == base + 1) position - base else 1f
    val p = if (power == 1f) raw else raw * raw
    alpha = p
    translationY = (1f - p) * 40.dp.toPx()
    val r = (1f - p) * 18f
    if (r > 0.5f) renderEffect = BlurEffect(r, r, TileMode.Decal)
}

/** A shelf arrives once, on a spring: rising, fading in and sharpening out of a blur. */
@Composable
internal fun Modifier.reelAppear(key: String): Modifier {
    var shown by rememberSaveable(key) { mutableStateOf(false) }
    val progress = remember { Animatable(if (shown) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!shown) {
            shown = true
            progress.animateTo(1f, spring(dampingRatio = 0.88f, stiffness = 300f))
        }
    }
    return graphicsLayer {
        val p = progress.value.coerceIn(0f, 1f)
        alpha = p
        translationY = (1f - progress.value) * 28.dp.toPx()
        val r = (1f - p) * 14f
        if (r > 0.5f) renderEffect = BlurEffect(r, r, TileMode.Decal)
    }
}
