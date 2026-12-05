package com.music.bitchord.ui.tour

import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The tour's step order: a control that isn't on screen is skipped, never pointed at. */
class FirstRunTourTest {
    private val all = setOf(TourTargets.TABS, TourTargets.APPEARANCE, TourTargets.ACCOUNT, TourTargets.MINI_PLAYER)

    @Test
    fun everyStepShowsWhenEveryControlIsThere() {
        assertEquals(TOUR_STEPS.indices.toList(), visibleSteps(all))
        assertEquals(0, nextShownStep(0, all))
        assertEquals(4, nextShownStep(4, all))
    }

    @Test
    fun theMiniPlayerStepIsSkippedWithNothingPlaying() {
        val noPlayer = all - TourTargets.MINI_PLAYER
        val mini = TOUR_STEPS.indexOfFirst { it.target == TourTargets.MINI_PLAYER }
        assertEquals(mini + 1, nextShownStep(mini, noPlayer))
        assertEquals(TOUR_STEPS.size - 1, visibleSteps(noPlayer).size)
    }

    @Test
    fun theWelcomeAndTheEndShowWithNoControlsAtAll() {
        assertEquals(listOf(0, TOUR_STEPS.lastIndex), visibleSteps(emptySet()))
        assertEquals(TOUR_STEPS.lastIndex, nextShownStep(1, emptySet()))
        assertNull(nextShownStep(TOUR_STEPS.size, all))
    }

    @Test
    fun aRowOfTilesLightsUpAsOneRectAndMissingTilesAreLeftOut() {
        val bounds = mapOf(AppearanceTargets.HOME to Rect(20f, 400f, 300f, 600f), AppearanceTargets.PLAYER to Rect(320f, 410f, 600f, 610f))
        assertEquals(Rect(20f, 400f, 600f, 610f), unionOf(listOf(AppearanceTargets.HOME, AppearanceTargets.PLAYER), bounds))
        assertEquals(Rect(20f, 400f, 300f, 600f), unionOf(listOf(AppearanceTargets.HOME, AppearanceTargets.LOCK), bounds))
        assertNull(unionOf(listOf(AppearanceTargets.LOCK), bounds))
    }

    @Test
    fun theAppearanceWalkCoversEveryTileOnce() {
        val tiles = APPEARANCE_STEPS.flatMap { it.targets }
        assertEquals(tiles.distinct(), tiles)
        assertEquals(10, tiles.size)
    }
}
