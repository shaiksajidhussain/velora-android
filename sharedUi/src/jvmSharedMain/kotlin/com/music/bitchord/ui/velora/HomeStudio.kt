package com.music.bitchord.ui.velora

import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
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
    @SerialName("more") MORE("More Music", "Every other shelf in your feed, each in this style"),
}

/**
 * How a section is drawn: one of the six studio styles, or any of the Home layouts (stored by the
 * layout's own name, so the same value reads on iOS). [layout] is the Home layout a style draws with.
 */
@Serializable
enum class HomeSectionStyle(val raw: String, val title: String, val layout: HomeStyle? = null) {
    @SerialName("compactGrid") COMPACT_GRID("compactGrid", "Compact grid"),
    @SerialName("cinematicHero") CINEMATIC_HERO("cinematicHero", "Cinematic hero"),
    @SerialName("carousel") CAROUSEL("carousel", "Horizontal carousel"),
    @SerialName("bento") BENTO("bento", "Bento grid"),
    @SerialName("portraits") PORTRAITS("portraits", "Circular portraits"),
    @SerialName("mosaic") MOSAIC("mosaic", "Mosaic"),
    @SerialName("coverflow") L_COVERFLOW("coverflow", "Coverflow", HomeStyle.COVERFLOW),
    @SerialName("matrixTerminal") L_MATRIX_TERMINAL("matrixTerminal", "Matrix Terminal", HomeStyle.MATRIX_TERMINAL),
    @SerialName("unixMinimal") L_UNIX_MINIMAL("unixMinimal", "Unix Minimal", HomeStyle.UNIX_MINIMAL),
    @SerialName("retroSystem") L_RETRO_SYSTEM("retroSystem", "Retro System", HomeStyle.RETRO_SYSTEM),
    @SerialName("monthlyPulse") L_MONTHLY_PULSE("monthlyPulse", "Monthly Pulse", HomeStyle.MONTHLY_PULSE),
    @SerialName("glassConsole") L_GLASS_CONSOLE("glassConsole", "Glass Console", HomeStyle.GLASS_CONSOLE),
    @SerialName("softPress") L_SOFT_PRESS("softPress", "Soft Press", HomeStyle.SOFT_PRESS),
    @SerialName("daylight") L_DAYLIGHT("daylight", "Daylight", HomeStyle.DAYLIGHT),
    @SerialName("dotWidgets") L_DOT_WIDGETS("dotWidgets", "Dot Matrix", HomeStyle.DOT_WIDGETS),
    @SerialName("brutalPoster") L_BRUTAL_POSTER("brutalPoster", "Neo Brutalism", HomeStyle.BRUTAL_POSTER),
    @SerialName("polaroidWall") L_POLAROID_WALL("polaroidWall", "Polaroid Wall", HomeStyle.POLAROID_WALL),
    @SerialName("dailyFeed") L_DAILY_FEED("dailyFeed", "Daily Feed", HomeStyle.DAILY_FEED),
    @SerialName("prism") L_PRISM("prism", "Prism", HomeStyle.PRISM),
    @SerialName("reel") L_REEL("reel", "Reel", HomeStyle.REEL),
    @SerialName("compactDaily") L_COMPACT_DAILY("compactDaily", "Compact Daily", HomeStyle.COMPACT_DAILY),
    @SerialName("storyRings") L_STORY_RINGS("storyRings", "Story Rings", HomeStyle.STORY_RINGS),
    @SerialName("editorialStudio") L_EDITORIAL_STUDIO("editorialStudio", "Editorial Studio", HomeStyle.EDITORIAL_STUDIO),
    @SerialName("modularBento") L_MODULAR_BENTO("modularBento", "Modular Bento", HomeStyle.MODULAR_BENTO),
    @SerialName("artistFirst") L_ARTIST_FIRST("artistFirst", "Artist First", HomeStyle.ARTIST_FIRST),
    @SerialName("spotlight") L_SPOTLIGHT("spotlight", "Spotlight", HomeStyle.SPOTLIGHT),
    ;

    companion object {
        internal val RETIRED_SECTION_STYLES = setOf(
            "afterglow", "offset", "amberCRT", "cyberTerminal", "dosClassic", "soundIndex", "hello", "orbit", "radioDial",
            "nativeElegance", "cinematic", "ticketStubs", "topPicks", "quickPicks", "shortcutGrid", "neonNight", "dailyMixTiles",
            "magazineCover", "vinylWall", "minimalMono", "mosaicFlow", "coverStories", "galleryWall", "recordCrate", "cardDeck",
            "timeline", "mixtape", "filmStrip", "bookshelf",
        )

        /** The six studio styles. */
        val studio: List<HomeSectionStyle> get() = entries.filter { it.layout == null }

        /** Every Home layout, in the gallery's order. */
        val layouts: List<HomeSectionStyle> get() = entries.filter { it.layout != null }

        /** What the style menu offers: plain Carousel, then every Home layout. */
        val offered: List<HomeSectionStyle> get() = listOf(CAROUSEL) + layouts

        fun of(style: HomeStyle): HomeSectionStyle = entries.first { it.layout == style }
    }
}

/** One row of the studio: a section, whether it shows, and how. */
@Serializable
data class HomeStudioEntry(
    val section: HomeSection,
    val style: HomeSectionStyle,
    val on: Boolean,
    /** For a Home layout: its big opening (true) or its plain shelf rows (false). Null: only Featured opens. */
    val opening: Boolean? = null,
) {
    val showsOpening: Boolean get() = opening ?: (section == HomeSection.FEATURED)
}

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
        // A section a later version added arrives switched off, except More Music: the rest of the feed
        // always followed the sections, so a stored studio keeps showing it.
        val missing = DEFAULT_SECTIONS.filter { it.section !in seen }.map { it.copy(on = it.section == HomeSection.MORE) }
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

    /**
     * A new random style for every section that is on, never the one it already has. The order and
     * which sections show are left alone.
     */
    fun shuffled(random: kotlin.random.Random = kotlin.random.Random): HomeStudioConfig =
        copy(sections = sections.map { entry ->
            if (!entry.on) entry else entry.copy(style = HomeSectionStyle.offered.filter { it != entry.style }.random(random))
        })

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
            HomeStudioEntry(HomeSection.MORE, HomeSectionStyle.CAROUSEL, true),
        )

        /** Reads a stored studio; an entry this version can't read is dropped rather than failing the whole studio. */
        fun decode(json: Json, text: String?): HomeStudioConfig {
            if (text.isNullOrBlank()) return HomeStudioConfig()
            val root = runCatching { json.parseToJsonElement(text).jsonObject }.getOrNull() ?: return HomeStudioConfig()
            val enabled = runCatching { root["enabled"]?.jsonPrimitive?.booleanOrNull }.getOrNull() ?: false
            val sections = (root["sections"] as? JsonArray).orEmpty().mapNotNull { element ->
                // A layout this version retired reads as the plain carousel, so the section stays.
                val kept = (element as? kotlinx.serialization.json.JsonObject)?.let { obj ->
                    val style = (obj["style"] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull
                    if (style != null && style in HomeSectionStyle.RETIRED_SECTION_STYLES) {
                        kotlinx.serialization.json.JsonObject(obj + ("style" to kotlinx.serialization.json.JsonPrimitive("carousel")))
                    } else obj
                } ?: element
                runCatching { json.decodeFromJsonElement(HomeStudioEntry.serializer(), kept) }.getOrNull()
            }
            return HomeStudioConfig(enabled, sections).sanitised()
        }
    }
}

/** Which shelf fills each section, from what Home has loaded. */
object HomeStudioArrangement {
    data class Placed(val entry: HomeStudioEntry, val shelf: HomeShelf)

    /**
     * [placed] sections in order, the feed's [rest], and More Music's entry ([more], when it is on) with
     * how many placed sections come before it ([moreAt]), so the rest of the feed lands where it sits.
     */
    data class Arranged(val placed: List<Placed>, val rest: List<HomeShelf>, val more: HomeStudioEntry?, val moreAt: Int)

    private val MADE_FOR_YOU_WORDS = listOf("for you", "mix", "quick picks", "listen again", "made for")
    private val DISCOVER_WORDS = listOf("new release", "new albums", "albums & singles", "trending", "chart", "explore", "discover", "new music")

    /**
     * The sections that are on and have music, in the studio's order, and the feed's shelves no
     * section took (drawn after them). A section with nothing to show is left out, never drawn empty.
     */
    fun arrange(config: HomeStudioConfig, liked: HomeShelf?, shelves: List<HomeShelf>): Arranged {
        val pool = shelves.filter { it.items.isNotEmpty() }.toMutableList()
        fun take(matches: (HomeShelf) -> Boolean): HomeShelf? {
            val index = pool.indexOfFirst(matches)
            return if (index < 0) null else pool.removeAt(index)
        }
        fun isRecents(shelf: HomeShelf) = shelf.title.equals("Recents", ignoreCase = true)
        fun matchesAny(title: String, words: List<String>) = title.lowercase().let { t -> words.any { it in t } }

        // More Music isn't a shelf of its own: it is the rest of the feed, placed where it sits.
        val enabled = config.sections.filter { it.on && it.section != HomeSection.MORE }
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
        val more = config.sections.firstOrNull { it.section == HomeSection.MORE && it.on }
        var moreAt = placed.size
        if (more != null) {
            val at = config.sections.indexOfFirst { it.section == HomeSection.MORE }
            val before = config.sections.take(at).map { it.section }.toSet()
            moreAt = placed.count { it.entry.section in before }
        }
        return Arranged(placed, pool.filterNot(::isRecents), more, moreAt)
    }

    /** A card that opens an artist's channel. */
    fun isArtist(item: ShelfItem) = item.videoId == null && item.browseId?.startsWith("UC") == true

    /** The artists in these shelves, each once. */
    fun artistsShelf(shelves: List<HomeShelf>): HomeShelf? {
        val artists = shelves.flatMap { it.items }.filter(::isArtist).distinctBy { it.browseId }.take(20)
        return if (artists.isEmpty()) null else HomeShelf(title = HomeSection.ARTISTS.title, items = artists)
    }
}
