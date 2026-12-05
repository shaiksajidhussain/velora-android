package com.music.bitchord.ui.screens

import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import kotlin.test.Test
import kotlin.test.assertEquals

/** Every layout opens with its own lead shelf; Recents comes second and Liked songs third (iOS: HomeFeedTests). */
class HomeLeadOrderTest {
    private fun shelf(title: String) =
        HomeShelf(title = title, items = listOf(ShelfItem(title = title, subtitle = "", thumbnailUrl = null, videoId = title, browseId = null)))

    @Test
    fun theLayoutsOpeningLeadsThenRecentsThenLikedSongs() {
        val liked = shelf("Liked songs")
        val feed = listOf(shelf("Recents"), shelf("Quick picks"), shelf("New releases"))
        assertEquals(listOf("Quick picks", "Recents", "Liked songs", "New releases"), homeLeadOrdered(feed, liked).map { it.title })
        assertEquals(listOf("Quick picks", "New releases"), homeLeadOrdered(feed.drop(1), null).map { it.title })
        assertEquals(listOf("Quick picks", "Liked songs", "New releases"), homeLeadOrdered(feed.drop(1), liked).map { it.title })
        assertEquals(listOf("Recents"), homeLeadOrdered(listOf(shelf("Recents")), null).map { it.title })
        assertEquals(listOf("Liked songs", "Quick picks"), homeLeadOrdered(listOf(liked, shelf("Quick picks")), liked).map { it.title })
    }

    @Test
    fun theLikedSongsBoxLeadsTheRecentsRowOnce() {
        val feed = listOf(shelf("Recents"), shelf("Quick picks"))
        val recents = homeLeadOrdered(feed, null)[1]
        assertEquals(LikedTile.ARTWORK, recents.items.first().thumbnailUrl)
        assertEquals("VLLM", recents.items.first().browseId)
        assertEquals(1, homeLeadOrdered(homeLeadOrdered(feed, null), null)[1].items.count(LikedTile::isLiked))
        assertEquals(0, homeLeadOrdered(feed.drop(1), null).flatMap { it.items }.count(LikedTile::isLiked))
    }
}
