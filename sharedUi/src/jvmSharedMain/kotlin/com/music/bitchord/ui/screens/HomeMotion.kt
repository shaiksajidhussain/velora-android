package com.music.bitchord.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.ui.player.PlayerSettings
import com.music.bitchord.ui.velora.VeloraMotion

// Home motion shared by every layout, after Mochy's Home (and the iOS Home): a section blurs and
// rises in the first time it is drawn, and the lead section fades as it scrolls
// away. The layouts draw only their own content; the motion is applied where the feed's items are
// declared, so a new layout gets it for free. Cards give under the finger in
// `longPressMenuClickable`. Everything holds still with "Reduce animation".

/** Keys already revealed on this launch: a section never re-animates when it scrolls back in. */
private val revealed = HashSet<String>()

/** Rises 16 dp and fades (Reel also un-blurs) once the first time [key] is drawn. */
@Composable
internal fun Modifier.homeReveal(key: String, enabled: Boolean = true, blurs: Boolean = false): Modifier {
    val reduce by PlayerSettings.reduceAnimation.collectAsStateWithLifecycle()
    val skip = !enabled || reduce || key in revealed
    val progress = remember(key) { Animatable(if (skip) 1f else 0f) }
    LaunchedEffect(key) {
        if (progress.value < 1f) {
            revealed += key
            progress.animateTo(1f, VeloraMotion.glide())
        }
    }
    if (skip) return this
    // Read in the draw phase only, so the reveal never recomposes the section.
    return graphicsLayer {
        val p = progress.value
        alpha = p
        translationY = (1f - p) * 16.dp.toPx()
        val blur = (1f - p) * 14.dp.toPx()
        if (blurs && blur > 0.5f) renderEffect = BlurEffect(blur, blur, TileMode.Decal)
    }
}

/** The lead item leaves softly: fading (no drift: a translation doesn't move the items below, so it would slide over them). */
@Composable
internal fun Modifier.homeScrollAway(state: LazyListState?, key: String, enabled: Boolean = true): Modifier {
    if (state == null) return this
    val reduce by PlayerSettings.reduceAnimation.collectAsStateWithLifecycle()
    if (!enabled || reduce) return this
    return graphicsLayer {
        val offset = state.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key }?.offset ?: return@graphicsLayer
        val away = (-offset).coerceAtLeast(0).toFloat()
        if (away <= 0f) return@graphicsLayer
        alpha = 1f - (away / 1200.dp.toPx()).coerceAtMost(0.45f)
    }
}
