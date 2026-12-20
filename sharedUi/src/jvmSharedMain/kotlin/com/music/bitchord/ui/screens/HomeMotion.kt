package com.music.bitchord.ui.screens

import androidx.compose.animation.core.Animatable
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

// Reel's arrival animation: its sections blur, rise and fade in the first time they are drawn
// (the same as iOS). The other Home layouts keep their normal motion. Holds still with
// "Reduce animation".

/** Keys already revealed on this launch: a section never re-animates when it scrolls back in. */
private val revealed = HashSet<String>()

/** Rises 16 dp and fades (and un-blurs, with [blurs]) once the first time [key] is drawn. */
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
