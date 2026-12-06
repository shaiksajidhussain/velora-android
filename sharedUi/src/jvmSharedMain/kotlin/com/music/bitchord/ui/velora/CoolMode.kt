package com.music.bitchord.ui.velora

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Cool mode: Battery Saver is on, or the phone has warmed up. Decorative loops (loading shimmers,
 * pulsing dots, glow) hold still so the frames the phone can still afford go to scrolling and the
 * player. They start again by themselves when it cools.
 */
@Composable
fun rememberCoolMode(): Boolean {
    val saving by VeloraAppearance.powerSave.collectAsStateWithLifecycle()
    val hot by VeloraAppearance.thermalHot.collectAsStateWithLifecycle()
    return saving || hot
}
