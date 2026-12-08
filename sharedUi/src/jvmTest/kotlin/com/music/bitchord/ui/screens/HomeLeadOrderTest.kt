package com.music.bitchord.ui.screens

import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import kotlin.test.Test
import kotlin.test.assertEquals

/** Every layout opens with its own lead shelf, then Recents; the Liked Songs box leads Recents (iOS: HomeFeedTests). */
class HomeLeadOrderTest {
    private fun shelf(title: String) =
        HomeShelf(title = title, items = listOf(ShelfItem(title = title, subtitle = "", thumbnailUrl = null, videoId = title, browseId = null)))

    @Test
    fun theLayoutsOpeningLeadsThenRecentsAndNoLikedRowFollows() {
        val feed = listOf(shelf("Recents"), shelf("Quick picks"), shelf("New releases"))
        assertEquals(listOf("Quick picks", "Recents", "New releases"), homeLeadOrdered(feed).map { it.title })
        assertEquals(listOf("Quick picks", "New releases"), homeLeadOrdered(feed.drop(1)).map { it.title })
        assertEquals(listOf("Recents"), homeLeadOrdered(listOf(shelf("Recents"))).map { it.title })
    }

    @Test
    fun theLikedSongsBoxLeadsTheRecentsRowOnce() {
        val feed = listOf(shelf("Recents"), shelf("Quick picks"))
        val recents = homeLeadOrdered(feed)[1]
        assertEquals(LikedTile.ARTWORK, recents.items.first().thumbnailUrl)
        assertEquals("VLLM", recents.items.first().browseId)
        assertEquals(1, homeLeadOrdered(homeLeadOrdered(feed))[1].items.count(LikedTile::isLiked))
        assertEquals(0, homeLeadOrdered(feed.drop(1)).flatMap { it.items }.count(LikedTile::isLiked))
    }

    @Test
    fun dailyMixesFollowRecentsAndLikedSongsShowOnce() {
        val liked = ShelfItem("Liked Music", "", null, null, "VLLM")
        val again = shelf("Listen again").let { it.copy(items = it.items + liked) }
        val feed = listOf(shelf("Recents"), again, shelf("Trending"), shelf("New releases"), shelf("Mixed for you"))
        val page = homeLeadOrdered(feed)
        assertEquals(listOf("Listen again", "Recents", "Mixed for you", "Trending", "New releases"), page.map { it.title })
        assertEquals(1, page.flatMap { it.items }.count(LikedTile::isLiked))
        assertEquals(1, page[1].items.count(LikedTile::isLiked))
    }
}
