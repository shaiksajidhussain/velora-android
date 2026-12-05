package com.music.bitchord.ui.velora

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Lock Screen Studio: options, storage, packs, and the JSON iOS shares. */
class VeloraLockScreenTest {
    private lateinit var store: MemoryStorage

    @BeforeTest
    fun fresh() {
        store = MemoryStorage()
        VeloraAppearance.attach(store)
        VeloraAppearance.powerSave.value = false
    }

    @Test
    fun eightLooksInTheSameOrderAndNamesAsIos() {
        assertEquals(
            listOf("originalArtwork", "fullScreen", "cinematic", "pureOLED", "vinyl", "gradient", "artworkAdaptive", "minimal"),
            LockScreenStyle.entries.map { it.raw },
        )
        assertEquals(LockScreenStyle.ORIGINAL_ARTWORK, LockScreenStyle.default)
        assertEquals(LockScreenStyle.ORIGINAL_ARTWORK, LockScreenStyle.stored("hologram"))
        LockScreenStyle.entries.forEach { assertEquals(it, LockScreenStyle.stored(it.raw)) }
    }

    @Test
    fun persistsResetsAndReadsIosJson() {
        VeloraAppearance.setLockScreen(LockScreenOptions(LockScreenStyle.VINYL, animated = false))
        VeloraAppearance.attach(store)
        assertEquals(LockScreenOptions(LockScreenStyle.VINYL, animated = false), VeloraAppearance.lockScreen.value)
        VeloraAppearance.resetAll()
        assertEquals(LockScreenOptions(), VeloraAppearance.lockScreen.value)

        // What iOS writes (and an unknown look from a newer build falls back).
        store.put("appearance.lockScreen", """{"style":"pureOLED","animated":true}""")
        VeloraAppearance.attach(store)
        assertEquals(LockScreenStyle.PURE_OLED, VeloraAppearance.lockScreen.value.style)
        store.put("appearance.lockScreen", """{"style":"hologram"}""")
        VeloraAppearance.attach(store)
        assertEquals(LockScreenOptions(), VeloraAppearance.lockScreen.value)
    }

    @Test
    fun batterySaverKeepsThePlainCover() {
        val vinyl = LockScreenOptions(LockScreenStyle.VINYL)
        assertEquals(LockScreenStyle.VINYL, vinyl.activeStyle(powerSave = false))
        assertNull(vinyl.activeStyle(powerSave = true))
        assertNull(LockScreenOptions().activeStyle(powerSave = false))
    }

    @Test
    fun packsCarryTheLockScreenAndOldPacksLeaveItAlone() {
        VeloraAppearance.setLockScreen(LockScreenOptions(LockScreenStyle.CINEMATIC))
        val pack = VeloraAppearance.currentAsPack("Night")
        assertEquals(LockScreenStyle.CINEMATIC, pack.lockScreen?.style)
        VeloraAppearance.resetLockScreen()
        VeloraAppearance.applyCustomPack(pack)
        assertEquals(LockScreenStyle.CINEMATIC, VeloraAppearance.lockScreen.value.style)

        VeloraAppearance.setLockScreen(LockScreenOptions(LockScreenStyle.MINIMAL))
        VeloraAppearance.applyCustomPack(pack.copy(lockScreen = null))
        assertEquals(LockScreenStyle.MINIMAL, VeloraAppearance.lockScreen.value.style)
    }

    @Test
    fun randomLeavesTheLockScreenAlone() {
        VeloraAppearance.setLockScreen(LockScreenOptions(LockScreenStyle.GRADIENT, animated = false))
        repeat(10) { VeloraAppearance.applyRandom() }
        assertEquals(LockScreenOptions(LockScreenStyle.GRADIENT, animated = false), VeloraAppearance.lockScreen.value)
    }
}
