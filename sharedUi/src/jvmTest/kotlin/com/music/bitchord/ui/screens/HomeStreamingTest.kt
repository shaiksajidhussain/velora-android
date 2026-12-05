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
