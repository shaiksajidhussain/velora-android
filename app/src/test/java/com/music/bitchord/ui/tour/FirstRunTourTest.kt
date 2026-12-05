package com.music.bitchord.ui.tour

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
}
