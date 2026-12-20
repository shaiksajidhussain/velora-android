package com.music.bitchord.ui.velora

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * One motion language for the whole app, the same numbers as iOS's `Motion`: a fast-out-slow-in curve over
 * 160-320 ms for fades and moves, and springs at damping 0.7-0.9 and stiffness near 420-520 for anything
 * that follows a finger. Reach for these instead of a one-off duration, so every screen settles alike.
 */
object VeloraMotion {
    const val QuickMs = 160
    const val FadeMs = 200
    const val EaseMs = 240
    const val EmphasizedMs = 320
    const val SlowMs = 420

    /** Press feedback, icon swaps, a toggle. */
    fun <T> quick(): TweenSpec<T> = tween(QuickMs, easing = FastOutSlowInEasing)

    /** Fades and small moves. */
    fun <T> fade(): TweenSpec<T> = tween(FadeMs, easing = FastOutSlowInEasing)

    /** Most content changes: a row appearing, a bar fading, a label swapping. */
    fun <T> ease(): TweenSpec<T> = tween(EaseMs, easing = FastOutSlowInEasing)

    /** Larger moves: panels, a header changing. */
    fun <T> emphasized(): TweenSpec<T> = tween(EmphasizedMs, easing = FastOutSlowInEasing)

    /** Full-screen scale changes. */
    fun <T> slow(): TweenSpec<T> = tween(SlowMs, easing = FastOutSlowInEasing)

    /** Settles a gesture-driven change: damping 0.8, stiffness 420. */
    fun <T> settle(): SpringSpec<T> = spring(dampingRatio = 0.8f, stiffness = 420f)

    /** A touch livelier for what is pressed or flicked: damping 0.7, stiffness 500. */
    fun <T> lively(): SpringSpec<T> = spring(dampingRatio = 0.7f, stiffness = 500f)

    /** The smooth, unbouncy settle Mochy uses on its sheets: no overshoot, medium-low stiffness. */
    fun <T> glide(): SpringSpec<T> = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
}
