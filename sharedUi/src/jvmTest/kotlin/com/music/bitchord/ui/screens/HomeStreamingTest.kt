package com.music.bitchord.ui.screens

import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.ui.velora.HomeStyle
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertEquals

/** Top Picks and Quick Picks (iOS: TypeAndLyricsTests.testNewHomeLayoutsAreGroupedAndStored). */
class HomeStreamingTest {
    @Test
    fun newLayoutsAreTheirOwnFamilyAndStored() {
        for (style in listOf(HomeStyle.TOP_PICKS, HomeStyle.QUICK_PICKS)) {
            assertTrue(style.isStreaming)
            assertFalse(style.isPremium || style.isObject)
            assertEquals(style, HomeStyle.stored(style.raw))
        }
        assertFalse(HomeStyle.CARD_DECK.isStreaming)
    }

    @Test
    fun quickPicksTellsSongsFromCollections() {
        val song = ShelfItem("A", "Song • X", null, "v1", null)
        val album = ShelfItem("B", "Album • Y", null, null, "b1")
        assertTrue(HomeShelf("s", listOf(song, song, album)).isMostlySongs)
        assertFalse(HomeShelf("a", listOf(album, album, song)).isMostlySongs)
        assertFalse(HomeShelf("e", emptyList()).isMostlySongs)
    }
}

/** Shortcut Grid, Mood Gradient, Story Rings and Neon Night (iOS: AestheticLayoutsTests). */
class HomeAestheticTest {
    private val aesthetic = listOf(
        HomeStyle.SHORTCUT_GRID, HomeStyle.MOOD_GRADIENT, HomeStyle.STORY_RINGS, HomeStyle.NEON_NIGHT,
        HomeStyle.DAILY_MIX_TILES, HomeStyle.MAGAZINE_COVER, HomeStyle.VINYL_WALL, HomeStyle.MINIMAL_MONO,
    )

    @Test
    fun theFourAreTheirOwnFamilyAndStoredAsOnIos() {
        assertEquals(listOf("shortcutGrid", "moodGradient", "storyRings", "neonNight", "dailyMixTiles", "magazineCover", "vinylWall", "minimalMono"), aesthetic.map { it.raw })
        for (style in aesthetic) {
            assertTrue(style.isAesthetic)
            assertFalse(style.isStreaming || style.isPremium || style.isObject)
            assertEquals(style, HomeStyle.stored(style.raw))
        }
        assertEquals(aesthetic.size, HomeStyle.entries.count { it.isAesthetic })
    }

    @Test
    fun shortcutChipsFilterByKindAndNeverEmptyTheGrid() {
        val song = ShelfItem("A", "Song • X", null, "v1", null)
        val album = ShelfItem("B", "Album • Y", null, null, "b1")
        assertEquals(listOf(song), ShortcutFilter.SONGS.apply(listOf(song, album)))
        assertEquals(listOf(album), ShortcutFilter.COLLECTIONS.apply(listOf(song, album)))
        assertEquals(listOf(song, album), ShortcutFilter.ALL.apply(listOf(song, album)))
        assertEquals(listOf(song), ShortcutFilter.COLLECTIONS.apply(listOf(song)), "no albums: the grid keeps the songs")
    }
}
