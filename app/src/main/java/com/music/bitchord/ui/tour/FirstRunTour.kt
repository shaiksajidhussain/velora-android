package com.music.bitchord.ui.tour

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.animateScrollBy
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.toSize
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

/** The Appearance sheet's tiles, which the tour walks through once it opens the sheet. */
object AppearanceTargets {
    const val VIEWPORT = "tour.sheet.viewport"
    const val PACKS = "tour.sheet.packs"
    const val THEME = "tour.sheet.theme"
    const val BACKGROUND = "tour.sheet.background"
    const val HOME = "tour.sheet.home"
    const val PLAYER = "tour.sheet.player"
    const val LIBRARY = "tour.sheet.library"
    const val FONTS = "tour.sheet.fonts"
    const val LYRICS = "tour.sheet.lyrics"
    const val LOCK = "tour.sheet.lock"
    const val STUDIO = "tour.sheet.studio"
}

/** Where the tour is: on the app itself, or inside the Appearance sheet it opened. */
internal object TourFlow {
    var inSheet by mutableStateOf(false)
}

/**
 * Tags a control the tour can light up. Its whole rect, not just the part on screen, so a tile
 * below the fold of a scrolling sheet can be scrolled to.
 */
fun Modifier.tourTarget(id: String): Modifier = composed {
    DisposableEffect(id) { onDispose { TourTargets.bounds.remove(id) } }
    onGloballyPositioned { TourTargets.bounds[id] = Rect(it.positionInWindow(), it.size.toSize()) }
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
        "Themes, backgrounds, layouts, fonts and the lock screen all live in Appearance. Tap Show me for a look inside.",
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

/** One stop inside the Appearance sheet; several tiles in a row light up together. */
internal data class SheetStep(val targets: List<String>, val title: String, val body: String)

internal val APPEARANCE_STEPS = listOf(
    SheetStep(
        listOf(AppearanceTargets.PACKS), "Experience Packs",
        "One tap sets a whole look: theme, background, layouts and glass together. Random picks one for you.",
    ),
    SheetStep(
        listOf(AppearanceTargets.THEME), "Themes",
        "The colours of the whole app. Choose one, or make your own in Custom Theme Studio.",
    ),
    SheetStep(
        listOf(AppearanceTargets.BACKGROUND), "Backgrounds",
        "Silk, Liquid, Aurora and more. Artwork Silk and Artwork Liquid take their colours from the song playing.",
    ),
    SheetStep(
        listOf(AppearanceTargets.HOME, AppearanceTargets.PLAYER), "Home and player layouts",
        "Choose how Home lays out your music and how the full player looks.",
    ),
    SheetStep(
        listOf(AppearanceTargets.LIBRARY, AppearanceTargets.FONTS), "Library and fonts",
        "A grid or a list for your Library, and the typefaces for the app and its titles.",
    ),
    SheetStep(
        listOf(AppearanceTargets.LYRICS, AppearanceTargets.LOCK), "Lyrics and lock screen",
        "The style of synced lyrics, and how the song looks on your lock screen.",
    ),
    SheetStep(
        listOf(AppearanceTargets.STUDIO), "Visual Studio",
        "Everything in one place: progress bar, player controls, glass, motion and the app icon.",
    ),
)

/** The rect around all of [ids] that are laid out; null when none is. */
internal fun unionOf(ids: List<String>, bounds: Map<String, Rect>): Rect? =
    ids.mapNotNull { bounds[it] }.reduceOrNull { a, b ->
        Rect(minOf(a.left, b.left), minOf(a.top, b.top), maxOf(a.right, b.right), maxOf(a.bottom, b.bottom))
    }

/**
 * The tour's walk through the Appearance sheet, placed over the sheet's content (the sheet is a
 * window of its own, above the app's tour layer). Shows only when the tour opened the sheet; each
 * step scrolls its tiles near the top and lights them up. Done or closed, the tour carries on in
 * the app; Skip ends it.
 */
@Composable
fun AppearanceTour(scroll: ScrollState, onClose: () -> Unit) {
    if (!TourFlow.inSheet) return
    DisposableEffect(Unit) { onDispose { TourFlow.inSheet = false } }
    var index by remember { mutableIntStateOf(0) }
    var shown by remember { mutableStateOf(false) }
    val step = APPEARANCE_STEPS[index]
    val margin = with(LocalDensity.current) { 24.dp.toPx() }
    LaunchedEffect(index) {
        if (!shown) delay(450) // the sheet slides up first
        val viewport = TourTargets.bounds[AppearanceTargets.VIEWPORT]
        val hole = unionOf(step.targets, TourTargets.bounds)
        if (viewport != null && hole != null) scroll.animateScrollBy(hole.top - (viewport.top + margin))
        shown = true
    }
    if (!shown) return
    val isLast = index == APPEARANCE_STEPS.lastIndex
    Spotlight(
        title = step.title,
        body = step.body,
        hole = unionOf(step.targets, TourTargets.bounds),
        position = "${index + 1} of ${APPEARANCE_STEPS.size}",
        nextLabel = if (isLast) "Continue" else "Next",
        showSkip = true,
        onNext = { if (isLast) onClose() else index++ },
        onSkip = { AppSettings.setTourComplete(true); onClose() },
    )
}

/**
 * Places the tour; it shows itself once [ready] (the welcome is done) and it hasn't run before.
 * At the Appearance step, Show me calls [onOpenAppearance] and the tour goes on inside the sheet.
 */
@Composable
fun FirstRunTour(ready: Boolean, onOpenAppearance: () -> Unit) {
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
    if (TourFlow.inSheet) return
    val shown = if (started) nextShownStep(index, TourTargets.bounds.keys) else null
    if (started && shown == null) {
        LaunchedEffect(Unit) { finish() }
        return
    }
    AnimatedVisibility(visible = shown != null, enter = fadeIn(tween(250)), exit = fadeOut(com.music.bitchord.ui.velora.VeloraMotion.fade())) {
        val current = shown ?: 0
        val step = TOUR_STEPS[current]
        BackHandler(onBack = finish)
        val visible = visibleSteps(TourTargets.bounds.keys)
        val isLast = current == visible.lastOrNull()
        val opensSheet = step.target == TourTargets.APPEARANCE
        Spotlight(
            title = step.title,
            body = step.body,
            hole = step.target?.let { TourTargets.bounds[it] },
            position = "${visible.indexOf(current) + 1} of ${visible.size}",
            nextLabel = when { isLast -> "Start listening"; opensSheet -> "Show me"; else -> "Next" },
            showSkip = !isLast,
            onNext = {
                when {
                    isLast -> finish()
                    opensSheet -> { index = current + 1; TourFlow.inSheet = true; onOpenAppearance() }
                    else -> index = current + 1
                }
            },
            onSkip = finish,
        )
    }
}

@Composable
private fun Spotlight(
    title: String,
    body: String,
    hole: Rect?,
    position: String,
    nextLabel: String,
    showSkip: Boolean,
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
    val left by animateFloatAsState(target?.left ?: layerSize.width / 2, com.music.bitchord.ui.velora.VeloraMotion.emphasized(), label = "left")
    val top by animateFloatAsState(target?.top ?: layerSize.height / 2, com.music.bitchord.ui.velora.VeloraMotion.emphasized(), label = "top")
    val right by animateFloatAsState(target?.right ?: layerSize.width / 2, com.music.bitchord.ui.velora.VeloraMotion.emphasized(), label = "right")
    val bottom by animateFloatAsState(target?.bottom ?: layerSize.height / 2, com.music.bitchord.ui.velora.VeloraMotion.emphasized(), label = "bottom")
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
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    if (showSkip) TextButton(onClick = onSkip) { Text("Skip") } else Spacer(Modifier)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(position, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 12.dp))
                        Button(onClick = onNext) { Text(nextLabel) }
                    }
                }
            }
        }
    }
}
