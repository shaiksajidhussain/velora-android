package com.music.bitchord.ui.tour

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.data.settings.AppSettings
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * The first-run spotlight tour: once the welcome pages are through, a dimmed layer over the real
 * app lights up one control at a time (the tabs, Appearance, the account button, the mini player)
 * with a short tip, Next and Skip. It runs once; [AppSettings.tourComplete] remembers it.
 *
 * Lives here rather than in BitChordApp, which sits at the JVM's 64 KB method limit: the app only
 * tags its controls with [tourTarget] and places [FirstRunTour] once.
 */
object TourTargets {
    /** Where each tagged control is on screen, in window pixels; gone when it leaves composition. */
    internal val bounds = mutableStateMapOf<String, Rect>()

    const val TABS = "tour.tabs"
    const val APPEARANCE = "tour.appearance"
    const val ACCOUNT = "tour.account"
    const val MINI_PLAYER = "tour.miniplayer"
}

/** Tags a control the tour can light up. */
fun Modifier.tourTarget(id: String): Modifier = composed {
    DisposableEffect(id) { onDispose { TourTargets.bounds.remove(id) } }
    onGloballyPositioned { TourTargets.bounds[id] = it.boundsInWindow() }
}

internal data class TourStep(val target: String?, val title: String, val body: String)

internal val TOUR_STEPS = listOf(
    TourStep(null, "Welcome to VELORA", "A quick look around: a few short tips. Skip whenever you like."),
    TourStep(
        TourTargets.TABS, "Home, Search and Library",
        "Home has picks for you, Search finds any song, album or artist, and Library keeps everything you save.",
    ),
    TourStep(
        TourTargets.APPEARANCE, "Make it yours",
        "Themes, backgrounds like Artwork Silk, player layouts and the lock screen, all in Appearance.",
    ),
    TourStep(
        TourTargets.ACCOUNT, "You and Settings",
        "Sign in with Google for your library and playlists. Settings also has Software Update, so VELORA keeps itself current.",
    ),
    TourStep(
        TourTargets.MINI_PLAYER, "Now playing",
        "Tap here to open the player: lyrics, the queue, Listen Together and more.",
    ),
    TourStep(
        null, "You're all set",
        "Play something you love. Tap the bar above the tabs to open the full player, with lyrics and the queue.",
    ),
)

/**
 * The step to show at or after [from]: the first that has no target, or whose target is on screen.
 * A missing control (nothing playing yet, so no mini player) is skipped, not pointed at. Null past
 * the end.
 */
internal fun nextShownStep(from: Int, onScreen: Set<String>, steps: List<TourStep> = TOUR_STEPS): Int? =
    (from until steps.size).firstOrNull { steps[it].target == null || steps[it].target in onScreen }

/** The steps that would show with these controls on screen, in order. */
internal fun visibleSteps(onScreen: Set<String>, steps: List<TourStep> = TOUR_STEPS): List<Int> =
    steps.indices.filter { steps[it].target == null || steps[it].target in onScreen }

/** Places the tour; it shows itself once [ready] (the welcome is done) and it hasn't run before. */
@Composable
fun FirstRunTour(ready: Boolean) {
    val done by AppSettings.tourComplete.collectAsStateWithLifecycle()
    if (!ready || done) return
    // A beat after the welcome closes, so the controls have been laid out before the first look.
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(700)
        started = true
    }
    var index by rememberSaveable { mutableIntStateOf(0) }
    val finish = { AppSettings.setTourComplete(true) }
    val shown = if (started) nextShownStep(index, TourTargets.bounds.keys) else null
    if (started && shown == null) {
        LaunchedEffect(Unit) { finish() }
        return
    }
    AnimatedVisibility(visible = shown != null, enter = fadeIn(tween(250)), exit = fadeOut(tween(200))) {
        val current = shown ?: 0
        val step = TOUR_STEPS[current]
        BackHandler(onBack = finish)
        val visible = visibleSteps(TourTargets.bounds.keys)
        val isLast = current == visible.lastOrNull()
        Spotlight(
            step = step,
            hole = step.target?.let { TourTargets.bounds[it] },
            position = "${visible.indexOf(current) + 1} of ${visible.size}",
            isLast = isLast,
            onNext = { if (isLast) finish() else index = current + 1 },
            onSkip = finish,
        )
    }
}

@Composable
private fun Spotlight(
    step: TourStep,
    hole: Rect?,
    position: String,
    isLast: Boolean,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    val density = LocalDensity.current
    var origin by remember { mutableStateOf(Offset.Zero) }
    var layerSize by remember { mutableStateOf(Size.Zero) }
    var cardHeight by remember { mutableIntStateOf(0) }
    val pad = with(density) { 8.dp.toPx() }
    // The hole, in this layer's own coordinates, padded a little and eased between steps.
    val target = hole?.translate(-origin.x, -origin.y)?.inflate(pad)
    val left by animateFloatAsState(target?.left ?: layerSize.width / 2, tween(320), label = "left")
    val top by animateFloatAsState(target?.top ?: layerSize.height / 2, tween(320), label = "top")
    val right by animateFloatAsState(target?.right ?: layerSize.width / 2, tween(320), label = "right")
    val bottom by animateFloatAsState(target?.bottom ?: layerSize.height / 2, tween(320), label = "bottom")
    val accent = MaterialTheme.colorScheme.primary

    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned {
                origin = it.positionInWindow()
                layerSize = Size(it.size.width.toFloat(), it.size.height.toFloat())
            }
            // Everything under the layer waits: taps land on the card, not the app behind it.
            .pointerInput(Unit) { detectTapGestures { } },
    ) {
        Canvas(Modifier.fillMaxSize().graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)) {
            drawRect(Color.Black.copy(alpha = 0.66f))
            if (target != null) {
                val r = CornerRadius(18.dp.toPx())
                drawRoundRect(Color.Transparent, Offset(left, top), Size(right - left, bottom - top), r, blendMode = BlendMode.Clear)
                drawRoundRect(accent, Offset(left, top), Size(right - left, bottom - top), r, style = Stroke(2.dp.toPx()))
            }
        }
        // The card sits below a control in the top half of the screen, above one in the bottom
        // half, and in the middle when the step has no control.
        val margin = with(density) { 16.dp.toPx() }
        val cardY = when {
            target == null -> (layerSize.height - cardHeight) / 2
            target.center.y < layerSize.height / 2 -> target.bottom + margin
            else -> target.top - margin - cardHeight
        }.coerceIn(margin, (layerSize.height - cardHeight - margin).coerceAtLeast(margin))
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            shadowElevation = 12.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset { IntOffset(0, cardY.roundToInt()) }
                .padding(horizontal = 20.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .onSizeChanged { cardHeight = it.height }
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(step.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(step.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    if (isLast) Spacer(Modifier) else TextButton(onClick = onSkip) { Text("Skip") }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(position, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 12.dp))
                        Button(onClick = onNext) { Text(if (isLast) "Start listening" else "Next") }
                    }
                }
            }
        }
    }
}
