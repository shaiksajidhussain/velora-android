package com.music.bitchord.ui.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.bitchord.data.model.HEADER_ART_PX
import com.music.bitchord.data.model.artworkAt
import com.music.bitchord.ui.velora.VeloraAppearance
import kotlin.math.abs

// Arc: a big cover cut by a curved edge, the seek line following that curve, a column of pill controls on
// the right and the title low on the left, over a wash of the cover's own colour. When the song changes the
// cover and the credits arrive soft and sharpen into place (the motion blur). Android 12+ draws the blur;
// older versions keep the slide and the fade.

/** The cover's lower edge: straight down the right side to [rightDrop], then one long curve to the bottom-left corner. */
private class ArcShape(private val rightDrop: Float) : Shape {
    override fun createOutline(size: androidx.compose.ui.geometry.Size, layoutDirection: LayoutDirection, density: Density) =
        androidx.compose.ui.graphics.Outline.Generic(arcPath(size.width, size.height, rightDrop))
}

private fun arcPath(w: Float, h: Float, rightDrop: Float): Path = Path().apply {
    moveTo(0f, 0f)
    lineTo(w, 0f)
    lineTo(w, h * rightDrop)
    cubicTo(w * 0.78f, h * 0.96f, w * 0.34f, h, 0f, h)
    close()
}

/** The curve the seek line follows: the cover's own edge, pushed [gap] pixels outward along its normal, left to right. */
private fun seekPath(w: Float, h: Float, rightDrop: Float, gap: Float): Path {
    // The edge as a cubic, from the bottom-left corner up to the right side.
    val p0 = Offset(0f, h); val p1 = Offset(w * 0.34f, h); val p2 = Offset(w * 0.78f, h * 0.96f); val p3 = Offset(w, h * rightDrop)
    fun at(t: Float): Offset {
        val u = 1 - t
        return Offset(
            u * u * u * p0.x + 3 * u * u * t * p1.x + 3 * u * t * t * p2.x + t * t * t * p3.x,
            u * u * u * p0.y + 3 * u * u * t * p1.y + 3 * u * t * t * p2.y + t * t * t * p3.y,
        )
    }
    val path = Path()
    var started = false
    val steps = 64
    for (i in 0..steps) {
        val t = 0.07f + 0.86f * i / steps
        val c = at(t)
        val ahead = at((t + 0.01f).coerceAtMost(1f)); val behind = at((t - 0.01f).coerceAtLeast(0f))
        val tx = ahead.x - behind.x; val ty = ahead.y - behind.y
        val len = kotlin.math.sqrt(tx * tx + ty * ty).coerceAtLeast(0.0001f)
        // The normal that points away from the cover (down and to the right).
        val nx = -ty / len; val ny = tx / len
        val pt = Offset(c.x + nx * gap, c.y + ny * gap)
        if (!started) { path.moveTo(pt.x, pt.y); started = true } else path.lineTo(pt.x, pt.y)
    }
    return path
}

@Composable
private fun rememberArcSettle(key: String): Float {
    val settle = remember { Animatable(1f) }
    var seen by remember { mutableStateOf(key) }
    LaunchedEffect(key) {
        if (key != seen) {
            seen = key
            settle.snapTo(0f)
            settle.animateTo(1f, tween(620, easing = FastOutSlowInEasing))
        }
    }
    return settle.value
}

@Composable
private fun Modifier.songChange(key: String, radius: Dp, rise: Dp): Modifier {
    val settle = rememberArcSettle(key)
    val density = LocalDensity.current
    val radiusPx = with(density) { radius.toPx() }
    val risePx = with(density) { rise.toPx() }
    return graphicsLayer {
        val soft = 1f - settle
        alpha = 0.2f + 0.8f * settle
        translationY = risePx * soft
        renderEffect = if (soft > 0.01f) BlurEffect(radiusPx * soft, radiusPx * soft, TileMode.Decal) else null
    }
}

@Composable
internal fun ArcPlayer(state: TerminalPlayerState) {
    val song = state.song
    val key = song.videoId
    BoxWithConstraints(
        Modifier.fillMaxSize().background(Color.Black).swallowTaps(),
    ) {
        val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
        val coverHeight = maxHeight * 0.54f
        // The wash: the cover, enlarged and blurred, under a scrim.
        AsyncImage(
            model = song.thumbnailUrl.artworkAt(HEADER_ART_PX),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = 1.6f; scaleY = 1.6f }.blur(70.dp).songChange(key, 22.dp, 0.dp),
        )
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color.Black.copy(alpha = 0.15f), 0.5f to Color.Black.copy(alpha = 0.55f), 1f to Color.Black.copy(alpha = 0.78f))))

        // The cover, cut by the arc.
        Box(Modifier.fillMaxWidth().height(coverHeight).clip(ArcShape(0.66f))) {
            AsyncImage(
                model = song.thumbnailUrl.artworkAt(HEADER_ART_PX),
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().songChange(key, 30.dp, 18.dp),
            )
        }

        // The seek line along the curve, with its thumb and the two times.
        ArcSeek(state, coverHeight)

        // The lyrics, in the middle: the sung line large and bright, the lines around it soft.
        val lines = state.lyrics
        if (!lines.isNullOrEmpty()) {
            SyncedLyricsPanel(
                lines = lines,
                trackKey = key,
                position = state.position,
                looking = state.lyricsLooking,
                isPlaying = state.isPlaying,
                onSeekToLine = state.onSeekToLine,
                centerFocus = true,
                modifier = Modifier.align(Alignment.TopStart).padding(top = coverHeight + 70.dp, start = 12.dp, end = 96.dp).fillMaxWidth().height(maxHeight - coverHeight - 70.dp - 190.dp),
            )
        }

        // Top corners.
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(1.dp))
            Row {
                state.onAppearance?.let { ArcCorner(Icons.Rounded.Palette, "Player appearance", it) }
                ArcCorner(Icons.Rounded.MoreHoriz, "More", state.onMenu)
            }
        }

        // Title and artist, low on the left.
        Column(
            Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(start = 26.dp, end = 112.dp, bottom = 34.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            ArcLinks(state)
            Column(Modifier.songChange(key, 12.dp, 10.dp)) {
                Text(song.artist, color = Color.White.copy(alpha = 0.62f), fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.title, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 30.sp)
            }
        }

        // The pill column.
        Column(
            Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(end = 22.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ArcPill(if (state.liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, if (state.liked) "Remove like" else "Like", state.liked, state.onToggleLike)
            ArcPill(Icons.Rounded.SkipPrevious, "Previous") { if (!state.locked) state.onPrevious() }
            ArcPill(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (state.isPlaying) "Pause" else "Play") { if (!state.locked) state.onPlayPause() }
            ArcPill(Icons.Rounded.SkipNext, "Next") { if (!state.locked) state.onNext() }
        }
    }
}

@Composable
private fun ArcCorner(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(Modifier.size(44.dp).clip(CircleShape).clickable(onClickLabel = label, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, label, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun ArcPill(icon: ImageVector, label: String, active: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier.width(66.dp).height(48.dp).clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = if (active) 0.34f else 0.18f)).clickable(onClickLabel = label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, label, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

/** Lyrics, Queue and (in a Jam) the party, as quiet words above the title. */
@Composable
private fun ArcLinks(state: TerminalPlayerState) {
    Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.padding(bottom = 8.dp)) {
        listOfNotNull("Lyrics" to state.onLyrics, "Queue" to state.onQueue, state.onJam?.let { "Jam" to it }).forEach { (title, open) ->
            Text(title, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.clickable(onClick = open))
        }
    }
}

/** The seek line: the cover's edge offset outward, dragged by finger, the played part bright, the times at its ends. */
@Composable
private fun ArcSeek(state: TerminalPlayerState, coverHeight: Dp) {
    val progress = if (state.durationMs > 0) (state.position.positionMs.toFloat() / state.durationMs).coerceIn(0f, 1f) else 0f
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    val shown = if (dragging) dragFraction else progress
    BoxWithConstraints(Modifier.fillMaxWidth().height(coverHeight + 56.dp)) {
        val density = LocalDensity.current
        val w = constraints.maxWidth.toFloat()
        val h = with(density) { coverHeight.toPx() }
        val gap = with(density) { 26.dp.toPx() }
        val path = remember(w, h, gap) { seekPath(w, h, 0.66f, gap) }
        val measure = remember(path) { PathMeasure().apply { setPath(path, false) } }
        val length = measure.length
        val start = measure.getPosition(0f)
        val end = measure.getPosition(length)
        fun fractionAt(x: Float): Float = ((x - start.x) / (end.x - start.x).coerceAtLeast(1f)).coerceIn(0f, 1f)
        Canvas(
            Modifier.fillMaxSize().pointerInput(path, state.locked, state.durationMs) {
                if (state.locked) return@pointerInput
                // Only a touch that lands near the line scrubs. The box is as big as the cover so the
                // line can be drawn over it, and a drag anywhere in it used to scrub, so a swipe down
                // from the cover never reached the sheet that closes the player.
                val reach = 30.dp.toPx()
                val samples = List(33) { measure.getPosition(length * it / 32f) }
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val near = samples.any { (it - down.position).getDistance() <= reach }
                    if (!near) return@awaitEachGesture
                    dragging = true
                    dragFraction = fractionAt(down.position.x)
                    down.consume()
                    var finished = false
                    while (!finished) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (change.pressed) {
                            dragFraction = fractionAt(change.position.x)
                            change.consume()
                        } else {
                            finished = true
                        }
                    }
                    dragging = false
                    state.onSeekFraction(dragFraction)
                }
            },
        ) {
            val stroke = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
            drawPath(path, Color.White.copy(alpha = 0.3f), style = stroke)
            val played = Path()
            // Along the curve by how far across it is, so the thumb follows the finger's x.
            measure.getSegment(0f, length * shown, played, true)
            drawPath(played, Color.White, style = stroke)
            drawCircle(Color.White, radius = 9.dp.toPx(), center = measure.getPosition(length * shown))
        }
        val startDp = with(density) { (start.x).toDp() }
        val startYdp = with(density) { (start.y).toDp() }
        val endXdp = with(density) { end.x.toDp() }
        val endYdp = with(density) { end.y.toDp() }
        Text(formatArc(state.position.positionMs), color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(start = startDp, top = startYdp + 14.dp))
        Text(formatArc(state.durationMs), color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, modifier = Modifier.padding(start = endXdp - 34.dp, top = endYdp - 26.dp))
    }
}

private fun formatArc(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(total / 60, total % 60)
}

/**
 * Swallows taps meant for the artwork page underneath, and nothing else. Unlike detectTapGestures it
 * leaves the touch-down unconsumed, so the sheet this page sits in can still read a drag down and close.
 */
internal fun Modifier.swallowTaps(): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        waitForUpOrCancellation()?.consume()
    }
}
