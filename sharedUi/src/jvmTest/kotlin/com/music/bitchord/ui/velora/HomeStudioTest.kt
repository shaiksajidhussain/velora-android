package com.music.bitchord.ui.velora

import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** Home Studio: the listener's own Home, section by section (iOS: HomeStudioTests). */
class HomeStudioTest {
    private fun shelf(title: String, vararg ids: String) =
        HomeShelf(title = title, items = ids.map { ShelfItem(title = it, subtitle = "", thumbnailUrl = null, videoId = it, browseId = null) })

    private fun artist(id: String) = ShelfItem(title = id, subtitle = "Artist", thumbnailUrl = null, videoId = null, browseId = id)

    private val feed = listOf(
        shelf("Recents", "r1"), shelf("India's biggest hits", "h1"), shelf("Mixed for you", "m1"),
        HomeShelf(title = "Recommended artists", items = listOf(artist("UCa"), artist("UCb"), artist("UCa"))),
        shelf("New releases", "n1"), shelf("Trending community playlists", "t1"),
    )

    @Test
    fun theDefaultSectionsLeadInTheirOrderAndTheRestFollows() {
        val (placed, rest) = HomeStudioArrangement.arrange(HomeStudioConfig(enabled = true), shelf("Liked songs", "l1"), feed)
        assertEquals(
            listOf(HomeSection.LIKED, HomeSection.FEATURED, HomeSection.RECENTS, HomeSection.MADE_FOR_YOU, HomeSection.ARTISTS),
            placed.map { it.entry.section },
        )
        assertEquals(listOf("Liked songs", "India's biggest hits", "Recents", "Mixed for you", "Artists For You"), placed.map { it.shelf.title })
        assertEquals(listOf("UCa", "UCb"), placed[4].shelf.items.map { it.browseId })
        assertEquals(listOf("New releases", "Trending community playlists"), rest.map { it.title })
    }

    @Test
    fun discoverTakesNewMusicAndASectionWithNothingIsLeftOut() {
        val all = HomeStudioConfig(sections = HomeStudioConfig.DEFAULT_SECTIONS.map { it.copy(on = true) })
        val (placed, rest) = HomeStudioArrangement.arrange(all, null, feed)
        assertFalse(placed.any { it.entry.section == HomeSection.LIKED })
        assertEquals("New releases", placed.first { it.entry.section == HomeSection.DISCOVER }.shelf.title)
        assertFalse(rest.any { it.title == "New releases" })
    }

    @Test
    fun recentsSwitchedOffIsGoneAndFeaturedNeverTakesIt() {
        val config = HomeStudioConfig().updated(HomeSection.RECENTS) { it.copy(on = false) }
        val (placed, rest) = HomeStudioArrangement.arrange(config, null, feed)
        assertEquals("India's biggest hits", placed.first { it.entry.section == HomeSection.FEATURED }.shelf.title)
        assertFalse(placed.any { it.shelf.title == "Recents" } || rest.any { it.title == "Recents" })
    }

    @Test
    fun movesStayInsideTheList() {
        val config = HomeStudioConfig()
        assertEquals(HomeSection.FEATURED, config.moved(1, -1).sections[0].section)
        assertEquals(config, config.moved(0, -1))
        assertEquals(config, config.moved(config.sections.lastIndex, 1))
    }

    @Test
    fun aStoredStudioFromEitherAppKeepsEverySectionOnce() {
        val text = """
            {"enabled":true,"sections":[{"section":"discover","style":"mosaic","on":true},
             {"section":"someday","style":"carousel","on":true},{"section":"discover","style":"bento","on":false},
             {"section":"liked","style":"carousel","on":true}]}
        """
        val config = HomeStudioConfig.decode(VeloraAppearance.json, text)
        assertTrue(config.enabled)
        assertEquals(
            listOf(HomeSection.DISCOVER, HomeSection.LIKED, HomeSection.FEATURED, HomeSection.RECENTS, HomeSection.MADE_FOR_YOU, HomeSection.ARTISTS, HomeSection.MORE),
            config.sections.map { it.section },
        )
        assertEquals(HomeSectionStyle.MOSAIC, config.sections[0].style)
        assertFalse(config.sections[2].on)
        assertTrue(config.sections[6].on, "More Music, the rest of the feed, keeps showing for a stored studio")
        assertEquals(HomeStudioConfig(), HomeStudioConfig.decode(VeloraAppearance.json, "not json"))
    }

    @Test
    fun everyHomeLayoutIsAStyleAndStoredByItsName() {
        assertEquals(HomeStyle.entries.size, HomeSectionStyle.layouts.size)
        assertEquals(HomeStyle.STORY_RINGS, HomeSectionStyle.of(HomeStyle.STORY_RINGS).layout)
        assertEquals("storyRings", HomeSectionStyle.of(HomeStyle.STORY_RINGS).raw)
        assertEquals(6, HomeSectionStyle.studio.size)
        val text = VeloraAppearance.json.encodeToString(HomeStudioConfig.serializer(),
            HomeStudioConfig(sections = HomeStudioConfig.DEFAULT_SECTIONS.map { if (it.section == HomeSection.LIKED) it.copy(style = HomeSectionStyle.of(HomeStyle.MODULAR_BENTO)) else it }))
        assertTrue(text.contains("\"modularBento\""), "the name iOS reads")
        assertEquals(HomeSectionStyle.of(HomeStyle.MODULAR_BENTO), HomeStudioConfig.decode(VeloraAppearance.json, text).sections[0].style)
    }

    @Test
    fun moreMusicIsTheRestOfTheFeedWhereItSits() {
        val arranged = HomeStudioArrangement.arrange(HomeStudioConfig(enabled = true), null, feed)
        assertEquals(HomeSection.MORE, arranged.more?.section)
        assertEquals(arranged.placed.size, arranged.moreAt, "More Music is last by default")
        val off = HomeStudioConfig(enabled = true, sections = HomeStudioConfig.DEFAULT_SECTIONS.map { if (it.section == HomeSection.MORE) it.copy(on = false) else it })
        assertEquals(null, HomeStudioArrangement.arrange(off, null, feed).more)
    }

    @Test
    fun shufflingGivesEveryOnSectionANewStyleAndLeavesTheRestAlone() {
        val before = HomeStudioConfig(sections = HomeStudioConfig.DEFAULT_SECTIONS.mapIndexed { i, e -> if (i == 1) e.copy(on = false) else e })
        val after = before.shuffled()
        before.sections.zip(after.sections).forEach { (old, new) ->
            assertEquals(old.section, new.section, "the order is kept")
            assertEquals(old.on, new.on, "what shows is kept")
            if (old.on) assertNotEquals(old.style, new.style, "${old.section} got a new style") else assertEquals(old.style, new.style)
        }
    }
}
