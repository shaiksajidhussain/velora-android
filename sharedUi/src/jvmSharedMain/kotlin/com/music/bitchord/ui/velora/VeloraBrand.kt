package com.music.bitchord.ui.velora

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** VELORA's identity. VELORA is a redesign of BitChord (GPL-3.0); the upstream credit is kept wherever the app names itself. */
object Brand {
    const val NAME = "VELORA"
    const val TAGLINE = "Feel every sound."
    const val UPSTREAM_CREDIT = "Based on BitChord by Kushagra Singh · GPL-3.0"
    val launchColor = Color(0xFF0A0710)
    internal val violet = Color(0xFFD673ED)
    internal val magenta = Color(0xFFBF409E)
}

/** The VELORA wordmark: tracked capitals. */
@Composable
fun Wordmark(size: Float = 15f, color: Color = MaterialTheme.colorScheme.onBackground, modifier: Modifier = Modifier) {
    Text(
        Brand.NAME, modifier = modifier, color = color, maxLines = 1,
        style = TextStyle(fontSize = size.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (size * 0.55f).sp),
    )
}

/** The eclipse mark drawn natively: a glow, a dark disc in a bright ring, the horizon line through it. */
@Composable
fun EclipseMark(
    size: Dp,
    modifier: Modifier = Modifier,
    glow: Float = 1f,
    ring: Float = 1f,
    sweep: Float = 1f,
    disc: Color = Brand.launchColor,
) {
    Canvas(modifier.size(size)) {
        val c = center
        val unit = this.size.minDimension / 132f
        if (glow > 0f) {
            drawCircle(
                Brush.radialGradient(
                    0.31f to Brand.violet.copy(alpha = 0.75f * glow), 0.65f to Brand.magenta.copy(alpha = 0.35f * glow), 1f to Color.Transparent,
                    center = c, radius = 96f * unit * (0.6f + 0.4f * glow),
                ),
                radius = 110f * unit,
            )
        }
        if (sweep > 0f) {
            val half = 115f * unit * sweep
            drawRect(
                Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.9f * sweep), Color.White.copy(alpha = 0.9f * sweep), Color.Transparent),
                    startX = c.x - half, endX = c.x + half,
                ),
                topLeft = Offset(c.x - half, c.y - 0.8f * unit), size = Size(half * 2, 1.6f * unit),
            )
        }
        drawCircle(disc, radius = 38f * unit)
        // iOS's violet shadow under the ring (radius 6), as two soft wider strokes.
        for ((w, a) in listOf(9f to 0.18f, 5.5f to 0.35f)) drawArc(
            Brand.violet.copy(alpha = a), startAngle = -90f, sweepAngle = 360f * ring, useCenter = false,
            topLeft = Offset(c.x - 39f * unit, c.y - 39f * unit), size = Size(78f * unit, 78f * unit),
            style = Stroke(width = w * unit, cap = StrokeCap.Round),
        )
        drawArc(
            Color.White.copy(alpha = 0.92f), startAngle = -90f, sweepAngle = 360f * ring, useCenter = false,
            topLeft = Offset(c.x - 39f * unit, c.y - 39f * unit), size = Size(78f * unit, 78f * unit),
            style = Stroke(width = 2.5f * unit, cap = StrokeCap.Round),
        )
    }
}

/** Logo, wordmark and tagline, for the top of Settings and the Appearance hub. */
@Composable
fun BrandHeader(modifier: Modifier = Modifier) {
    val accent = LocalVeloraTheme.current.accentColor
    Column(
        modifier
            .fillMaxWidth()
            .drawBehind {
                drawRect(Brush.radialGradient(listOf(accent.copy(alpha = 0.25f), Color.Transparent), Offset(size.width / 2, 0f), 220.dp.toPx()))
            }
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(Modifier.size(72.dp).background(Brand.launchColor, androidx.compose.foundation.shape.RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
            EclipseMark(60.dp)
        }
        Wordmark(20f)
        Text(Brand.TAGLINE, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private var splashPlayed = false

/**
 * VELORA's launch (iOS LaunchSplash): the glow rises, the ring draws itself, a line of light sweeps
 * across, then the wordmark and tagline, and it lifts away over Home in about a second.
 *
 * It never holds the app back: the app is composed and loading underneath from the first frame, and
 * the overlay takes no touches. Plays once per process, on the same colour as the window, so there
 * is no flash. With reduced animation it shows the finished mark and fades it. No shaders.
 */
@Composable
fun VeloraLaunchSplash(reduceMotion: Boolean) {
    var visible by remember { mutableStateOf(!splashPlayed) }
    if (!visible) return
    val glow = remember { Animatable(0f) }
    val ring = remember { Animatable(0f) }
    val sweep = remember { Animatable(0f) }
    val word = remember { Animatable(0f) }
    val tag = remember { Animatable(0f) }
    val leave = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        splashPlayed = true
        // The app composes underneath in the same first frames and holds the main thread for up
        // to a second. Hold the starting frame (the launch colour, as iOS's launch screen) until
        // three frames in a row arrive on time, so the animation plays whole instead of in jumps.
        var last = withFrameNanos { it }
        val giveUp = last + 3_000_000_000L
        var onTime = 0
        while (onTime < 3 && last < giveUp) {
            val now = withFrameNanos { it }
            onTime = if (now - last < 34_000_000L) onTime + 1 else 0
            last = now
        }
        if (reduceMotion) {
            glow.snapTo(1f); ring.snapTo(1f); sweep.snapTo(1f); word.snapTo(1f); tag.snapTo(1f)
            delay(500)
            leave.animateTo(1f, tween(250))
        } else coroutineScope {
            launch { glow.animateTo(1f, tween(500, easing = LinearOutSlowInEasing)) }
            launch { ring.animateTo(1f, tween(450, easing = FastOutSlowInEasing)) }
            launch { sweep.animateTo(1f, tween(350, delayMillis = 280, easing = LinearOutSlowInEasing)) }
            launch { word.animateTo(1f, tween(300, delayMillis = 420)) }
            launch { tag.animateTo(1f, tween(300, delayMillis = 580)) }
            launch { delay(920); leave.animateTo(1f, com.music.bitchord.ui.velora.VeloraMotion.ease()) }
        }
        visible = false
    }
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = 1f - leave.value }
            .background(Brand.launchColor),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.graphicsLayer { val s = 1f + 0.04f * leave.value; scaleX = s; scaleY = s },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            EclipseMark(132.dp, glow = glow.value, ring = ring.value, sweep = sweep.value)
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Wordmark(20f, Color.White, Modifier.graphicsLayer { alpha = word.value; translationY = (1f - word.value) * 6.dp.toPx() })
                Text(Brand.TAGLINE, color = Color.White.copy(alpha = 0.6f), fontSize = 15.sp, modifier = Modifier.graphicsLayer { alpha = tag.value })
            }
        }
    }
}
