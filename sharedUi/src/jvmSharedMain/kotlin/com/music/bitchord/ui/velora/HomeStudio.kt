package com.music.bitchord.ui.velora

import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

// Home Studio (iOS: HomeStudio.swift): a Home of your own. Instead of one of the 34 layouts drawing
// the whole feed, the listener picks which sections lead the page, in what order, and how each is
// drawn. Whatever the studio doesn't place follows underneath as plain rows, so Home never runs dry.
// The stored JSON is the same on both platforms.

/** A section Home Studio can place. */
@Serializable
enum class HomeSection(val title: String, val source: String) {
    @SerialName("liked") LIKED("Liked Songs", "Your Liked Music (signed in)"),
    @SerialName("featured") FEATURED("Featured Music", "The top of your YouTube Music feed"),
    @SerialName("recents") RECENTS("Recently Played", "What you played last (signed in)"),
    @SerialName("madeForYou") MADE_FOR_YOU("Made For You", "Your mixes and quick picks"),
    @SerialName("artists") ARTISTS("Artists For You", "Artists from across your feed"),
    @SerialName("discover") DISCOVER("Discover", "New releases and charts"),
}

/** How a section is drawn. */
@Serializable
enum class HomeSectionStyle(val title: String) {
    @SerialName("compactGrid") COMPACT_GRID("Compact grid"),
    @SerialName("cinematicHero") CINEMATIC_HERO("Cinematic hero"),
    @SerialName("carousel") CAROUSEL("Horizontal carousel"),
    @SerialName("bento") BENTO("Bento grid"),
    @SerialName("portraits") PORTRAITS("Circular portraits"),
    @SerialName("mosaic") MOSAIC("Mosaic"),
}

/** One row of the studio: a section, whether it shows, and how. */
@Serializable
data class HomeStudioEntry(val section: HomeSection, val style: HomeSectionStyle, val on: Boolean)

/** The listener's Home Studio. [enabled] puts it on Home in place of the chosen layout. */
@Serializable
data class HomeStudioConfig(val enabled: Boolean = false, val sections: List<HomeStudioEntry> = DEFAULT_SECTIONS) {

    /**
     * Every section exactly once: the stored order first, any section it lacks (one added by a later
     * version) after it, in the default style and switched off.
     */
    fun sanitised(): HomeStudioConfig {
        val seen = mutableSetOf<HomeSection>()
        val kept = sections.filter { seen.add(it.section) }
        val missing = DEFAULT_SECTIONS.filter { it.section !in seen }.map { it.copy(on = false) }
        return copy(sections = kept + missing)
    }

    /** [from] moved one place up (-1) or down (+1); a move off either end changes nothing. */
    fun moved(from: Int, by: Int): HomeStudioConfig {
        val to = from + by
        if (from !in sections.indices || to !in sections.indices) return this
        val list = sections.toMutableList()
        list.add(to, list.removeAt(from))
        return copy(sections = list)
    }

    fun updated(section: HomeSection, change: (HomeStudioEntry) -> HomeStudioEntry) =
        copy(sections = sections.map { if (it.section == section) change(it) else it })

    companion object {
        val DEFAULT_SECTIONS = listOf(
            HomeStudioEntry(HomeSection.LIKED, HomeSectionStyle.COMPACT_GRID, true),
            HomeStudioEntry(HomeSection.FEATURED, HomeSectionStyle.CINEMATIC_HERO, true),
            HomeStudioEntry(HomeSection.RECENTS, HomeSectionStyle.CAROUSEL, true),
            HomeStudioEntry(HomeSection.MADE_FOR_YOU, HomeSectionStyle.BENTO, true),
            HomeStudioEntry(HomeSection.ARTISTS, HomeSectionStyle.PORTRAITS, true),
            HomeStudioEntry(HomeSection.DISCOVER, HomeSectionStyle.MOSAIC, false),
        )

        /** Reads a stored studio; an entry this version can't read is dropped rather than failing the whole studio. */
        fun decode(json: Json, text: String?): HomeStudioConfig {
            if (text.isNullOrBlank()) return HomeStudioConfig()
            val root = runCatching { json.parseToJsonElement(text).jsonObject }.getOrNull() ?: return HomeStudioConfig()
            val enabled = runCatching { root["enabled"]?.jsonPrimitive?.booleanOrNull }.getOrNull() ?: false
            val sections = (root["sections"] as? JsonArray).orEmpty().mapNotNull { element ->
                runCatching { json.decodeFromJsonElement(HomeStudioEntry.serializer(), element) }.getOrNull()
            }
            return HomeStudioConfig(enabled, sections).sanitised()
        }
    }
}

/** Which shelf fills each section, from what Home has loaded. */
object HomeStudioArrangement {
    data class Placed(val entry: HomeStudioEntry, val shelf: HomeShelf)

    private val MADE_FOR_YOU_WORDS = listOf("for you", "mix", "quick picks", "listen again", "made for")
    private val DISCOVER_WORDS = listOf("new release", "new albums", "albums & singles", "trending", "chart", "explore", "discover", "new music")

    /**
     * The sections that are on and have music, in the studio's order, and the feed's shelves no
     * section took (drawn after them). A section with nothing to show is left out, never drawn empty.
     */
    fun arrange(config: HomeStudioConfig, liked: HomeShelf?, shelves: List<HomeShelf>): Pair<List<Placed>, List<HomeShelf>> {
        val pool = shelves.filter { it.items.isNotEmpty() }.toMutableList()
        fun take(matches: (HomeShelf) -> Boolean): HomeShelf? {
            val index = pool.indexOfFirst(matches)
            return if (index < 0) null else pool.removeAt(index)
        }
        fun isRecents(shelf: HomeShelf) = shelf.title.equals("Recents", ignoreCase = true)
        fun matchesAny(title: String, words: List<String>) = title.lowercase().let { t -> words.any { it in t } }

        val enabled = config.sections.filter { it.on }
        fun wants(section: HomeSection) = enabled.any { it.section == section }
        // The named sections claim their shelves first, so Featured (the first shelf left) can't take a
        // shelf another section is built from, whatever order the studio lists them in.
        val claimed = mutableMapOf<HomeSection, HomeShelf>()
        if (wants(HomeSection.RECENTS)) take(::isRecents)?.let { claimed[HomeSection.RECENTS] = it }
        if (wants(HomeSection.MADE_FOR_YOU)) take { matchesAny(it.title, MADE_FOR_YOU_WORDS) }?.let { claimed[HomeSection.MADE_FOR_YOU] = it }
        if (wants(HomeSection.DISCOVER)) take { matchesAny(it.title, DISCOVER_WORDS) }?.let { claimed[HomeSection.DISCOVER] = it }
        // Recents never stands in for Featured: it is its own section.
        if (wants(HomeSection.FEATURED)) take { !isRecents(it) }?.let { claimed[HomeSection.FEATURED] = it }
        if (wants(HomeSection.ARTISTS)) {
            // A shelf of artists in the feed becomes the section (and leaves the feed); otherwise the
            // artists are gathered from every shelf.
            val source = take { shelf -> shelf.items.all(::isArtist) }?.let { listOf(it) } ?: shelves
            artistsShelf(source)?.let { claimed[HomeSection.ARTISTS] = it }
        }
        if (wants(HomeSection.LIKED) && liked != null && liked.items.isNotEmpty()) claimed[HomeSection.LIKED] = liked

        val placed = enabled.mapNotNull { entry -> claimed[entry.section]?.let { Placed(entry, it) } }
        // Recents switched off stays off: it isn't handed back to the feed underneath.
        return placed to pool.filterNot(::isRecents)
    }

    /** A card that opens an artist's channel. */
    fun isArtist(item: ShelfItem) = item.videoId == null && item.browseId?.startsWith("UC") == true

    /** The artists in these shelves, each once. */
    fun artistsShelf(shelves: List<HomeShelf>): HomeShelf? {
        val artists = shelves.flatMap { it.items }.filter(::isArtist).distinctBy { it.browseId }.take(20)
        return if (artists.isEmpty()) null else HomeShelf(title = HomeSection.ARTISTS.title, items = artists)
    }
}
