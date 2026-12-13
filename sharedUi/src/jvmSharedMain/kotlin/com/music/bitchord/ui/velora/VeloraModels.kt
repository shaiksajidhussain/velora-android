package com.music.bitchord.ui.velora

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

// VELORA's appearance vocabulary, ported from the iOS app (DesignSystem/AppearanceModels.swift,
// PersonalisationModels.swift, CustomThemes.swift, ExperiencePacks.swift, BackgroundEngine.swift).
// Every stored value (the enum `raw` strings and the JSON keys) matches iOS, so a theme or pack
// exported on one platform opens on the other. Presentation only: nothing here touches playback.

/** The twenty built-in themes, plus the studio slot (the person's own theme). */
enum class ThemeId(val raw: String, val title: String) {
    SYSTEM("system", "System"), LIGHT("light", "Light"), DARK("dark", "Dark"), OLED("oled", "Pure OLED Black"),
    ADAPTIVE("adaptive", "Adaptive Artwork"), CUSTOM("custom", "Custom Accent"),
    AMETHYST("amethyst", "Amethyst"), CRIMSON("crimson", "Crimson"), OCEAN("ocean", "Ocean"), EMERALD("emerald", "Emerald"),
    AURORA_FLOW("auroraFlow", "Aurora"),
    PORCELAIN("porcelain", "Porcelain"), CARBON("carbon", "Carbon"), SOFT_SAGE("softSage", "Soft Sage"),
    SANDSTONE("sandstone", "Sandstone"), NORDIC("nordic", "Nordic"), MIDNIGHT_INK("midnightInk", "Midnight Ink"),
    ROSE_QUARTZ("roseQuartz", "Rose Quartz"), ESPRESSO("espresso", "Espresso"), TITANIUM("titanium", "Titanium"),
    TERMINAL_GREEN("terminalGreen", "Phosphor Green"), TERMINAL_AMBER("terminalAmber", "Amber CRT"),
    TERMINAL_CYAN("terminalCyan", "Ice Cyan"), TERMINAL_PAPER("terminalPaper", "Paper White"),
    TERMINAL_BEIGE("terminalBeige", "Beige Box"), TERMINAL_DOS("terminalDOS", "DOS Blue"),
    TERMINAL_MAGENTA("terminalMagenta", "Hot Magenta"), TERMINAL_GREEN_BAR("terminalGreenBar", "Green Bar"),
    DOT_DARK("dotDark", "Dot Dark"), DOT_LIGHT("dotLight", "Dot Light"), DOT_CRIMSON("dotCrimson", "Dot Crimson"), DOT_SMOKE("dotSmoke", "Dot Transparent"), BRUTAL_BANANA("brutalBanana", "Banana"), BRUTAL_BLUE("brutalBlue", "Blue Grid"), BRUTAL_CREAM("brutalCream", "Cream Block"), BRUTAL_NIGHT("brutalNight", "Night Block"),
    STUDIO("studio", "My Theme");

    companion object {
        val builtIn: List<ThemeId> get() = entries.filter { it != STUDIO }

        /** Reads a stored theme; retired iOS themes move to their replacement, anything unknown to System. */
        fun stored(raw: String?): ThemeId = when (raw) {
            null -> SYSTEM
            "midnight", "pureLiquid" -> MIDNIGHT_INK
            "obsidian" -> CARBON
            "liquidChrome" -> TITANIUM
            "frost", "spatialGlass" -> NORDIC
            "sunset" -> CRIMSON
            "livingCinema" -> ESPRESSO
            "nebulaGlass" -> AMETHYST
            "liquidEmerald" -> OCEAN
            else -> entries.firstOrNull { it.raw == raw } ?: SYSTEM
        }
    }
}

/** The ten Home layouts. Each draws the same feed with the same actions, in its own structure. */
enum class HomeStyle(val raw: String, val title: String, val summary: String) {
    // The gallery's order, as on iOS (stored values are the raw names, so reordering moves nothing anyone chose).
    COVERFLOW("coverflow", "Coverflow", "A swipeable cover stage with depth while you swipe, then compact shelves."),
    MATRIX_TERMINAL("matrixTerminal", "Matrix Terminal", "A shell session: your shelves as directory listings in green."),
    AMBER_CRT("amberCRT", "Amber CRT", "Amber instrument panels with double borders and preset keys."),
    CYBER_TERMINAL("cyberTerminal", "Cyber Terminal", "A sci-fi readout: notched panels, hex-numbered rows, cyan light."),
    UNIX_MINIMAL("unixMinimal", "Unix Minimal", "Plain text on near-black. No boxes, no pictures, just the list."),
    RETRO_SYSTEM("retroSystem", "Retro System", "An early desktop: windows with striped title bars and folders."),
    DOS_CLASSIC("dosClassic", "DOS Classic", "White on blue, double lines and file names in capitals."),
    MONTHLY_PULSE("monthlyPulse", "Monthly Pulse", "Your month first: minutes listened, your top artists ranked large, your top songs."),
    SOUND_INDEX("soundIndex", "Sound Index", "A huge headline in a warm light, then wide rows you read like a table of contents."),
    GLASS_CONSOLE("glassConsole", "Glass Console", "A frosted control panel: resume, a round dial of controls and two quick picks."),
    HELLO("hello", "Hello", "A greeting with your name, one big card to start with, then playlists with play buttons."),
    SOFT_PRESS("softPress", "Soft Press", "Soft raised and pressed-in surfaces around a round cover you can feel."),
    AFTERGLOW("afterglow", "Afterglow", "One pick in the glow of its own cover, and almost nothing else."),
    OFFSET("offset", "Offset", "Covers of different sizes set off the grid, with room to breathe."),
    DAYLIGHT("daylight", "Daylight", "The sky of this hour, when you usually listen, and what to play right now."),
    ORBIT("orbit", "Orbit", "Your artists as circles, each as big as the time you give them."),
    STRATA("strata", "Strata", "Every shelf a coloured sheet, laid over the one above."),
    RADIO_DIAL("radioDial", "Radio Dial", "A tuning scale with the cover under the needle large, then numbered presets."),
    POLAROID_WALL("polaroidWall", "Polaroid Wall", "Instant photos pinned at a slight tilt, captioned by hand in the white strip."),
    NATIVE_ELEGANCE("nativeElegance", "Native Elegance", "System-native: calm cards and clear hierarchy."),
    DAILY_FEED(
        "dailyFeed", "Daily Feed",
        "Nine tiles to a page up top, songs four to a column with Play all, wide videos and large mixes.",
    ),
    CINEMATIC("cinematic", "Cinematic", "A full-bleed hero and wide landscape cards, like opening titles."),
    COMPACT_DAILY("compactDaily", "Compact Daily", "The most on one screen: shortcuts and list rows, no hero."),
    TICKET_STUBS("ticketStubs", "Ticket Stubs", "Each release on a ticket: the cover, Admit One and a numbered stub to tear."),
    TOP_PICKS("topPicks", "Top Picks", "Tall picture cards for your top picks, then rows of square covers with the title under each."),
    QUICK_PICKS("quickPicks", "Quick Picks", "Songs four to a column you swipe through, collections in a two-row grid, a label over every heading."),
    SHORTCUT_GRID("shortcutGrid", "Shortcut Grid", "Filter chips over eight shortcut tiles two to a row, then big square cards on every shelf."),
    MOOD_GRADIENT("moodGradient", "Mood Gradient", "Every shelf on a band of colour from its first cover, with large rounded cards and bold titles."),
    STORY_RINGS("storyRings", "Story Rings", "Round covers in glowing rings along the top, then tall picture cards you swipe through."),
    NEON_NIGHT("neonNight", "Neon Night", "Near-black, covers outlined in neon glow, monospace labels and a softly pulsing dot."),
    DAILY_MIX_TILES("dailyMixTiles", "Daily Mix Tiles", "Big colour-blocked tiles, each with a large number and its cover inset at a tilt, two to a row."),
    MAGAZINE_COVER("magazineCover", "Magazine Cover", "The opening as a magazine cover with a masthead and cover lines; every shelf an article spread."),
    VINYL_WALL("vinylWall", "Vinyl Wall", "Record sleeves hung on a wall, the lead one large, each with its disc peeking out above."),
    MINIMAL_MONO("minimalMono", "Minimal Mono", "Black and white only: grey covers, hairlines and large, light lowercase type."),
    MOSAIC_FLOW("mosaicFlow", "Mosaic Flow", "Artwork first: an asymmetric mosaic from edge to edge."),
    EDITORIAL_STUDIO("editorialStudio", "Editorial Studio", "A dated front page: one lead story, then numbered lists under hairlines."),
    COVER_STORIES("coverStories", "Cover Stories", "One release per card, the cover filling the screen; swipe through each shelf."),
    MODULAR_BENTO("modularBento", "Modular Bento", "Tiles of different sizes, arranged like a bento box."),
    ARTIST_FIRST("artistFirst", "Artist First", "People before playlists: round portraits and artist-led cards."),
    GALLERY_WALL("galleryWall", "Gallery Wall", "Covers hung like framed art: matted frames of mixed sizes, each with a placard."),
    RECORD_CRATE("recordCrate", "Record Crate", "Record sleeves with the disc half out, flipped through sideways like a crate."),
    CARD_DECK("cardDeck", "Card Deck", "Each shelf a deck of cards: the top card large, the rest stacked behind as you swipe."),
    TIMELINE("timeline", "Timeline", "Your listening along a line: each shelf a stop on a thin rail, read top to bottom."),
    MIXTAPE("mixtape", "Mixtape", "Every release a cassette: the cover on the label, reels in the window, Side A and B."),
    FILM_STRIP("filmStrip", "Film Strip", "Covers as frames on a strip of film, sprocket holes and frame numbers along the edge."),
    BOOKSHELF("bookshelf", "Bookshelf", "Spines standing on a shelf, one cover facing out; pull any title from the row."),
    SPOTLIGHT("spotlight", "Spotlight", "One shelf at a time on a stage: switch shelves from the tabs, swipe the covers under the light."),
    CHAPTERS("chapters", "Chapters", "Home as a book: every shelf a numbered chapter, and the page settles on each as you scroll."),
    TYPESET("typeset", "Typeset", "Words first: titles set large like a type specimen, the cover a small plate beside them."),
    GLASS_GALLERY("glassGallery", "Glass Gallery", "Each shelf on a slab of glass over its own blurred covers, in two rows you slide through."),
    DOT_WIDGETS("dotWidgets", "Dot Matrix", "A dot-matrix clock and round widgets."),
    BRUTAL_POSTER("brutalPoster", "Neo Brutalism", "A loud poster of lopsided blocks with hard shadows."),
    SIGNATURE("signature", "VELORA Signature", "VELORA's own: arched artwork and a warm glow, in your theme's colours.");

    companion object {
        /** Monthly Pulse: the Home of anyone who hasn't picked a layout (as on iOS). */
        val default = MONTHLY_PULSE
        fun stored(raw: String?): HomeStyle = when (raw) {
            null -> default
            "modernLuxury", "editorialBento" -> EDITORIAL_STUDIO
            "livingCinema" -> COVER_STORIES
            "spatialGlass" -> COVERFLOW
            else -> entries.firstOrNull { it.raw == raw } ?: default
        }
    }
}

/** The thirteen Now Playing layouts. All draw the same player state, controls and gestures. */
enum class PlayerStyle(val raw: String, val title: String, val summary: String) {
    CINEMATIC("cinematic", "Cinematic", "Full-bleed art dissolving into light."),
    CLASSIC("classic", "Classic", "A centred cover, clear controls and nothing in the way."),
    VINYL("vinyl", "Vinyl Studio", "The cover as a record's label, with grooves and a tonearm. Turning is optional."),
    GLASS("glass", "Floating Glass Dock", "The cover fills the screen; one compact glass panel holds everything else."),
    ESSENTIAL_OLED("essentialOLED", "Essential OLED", "True black, the cover and white type. Lightest on OLED and battery."),
    FULL_BLEED("fullBleed", "Immersive Fullscreen", "The cover edge to edge behind floating controls, with contrast from the cover."),
    TYPOGRAPHY_FIRST("typographyFirst", "Typography OLED", "Pure black, the title set large; the cover is a small credit."),
    HIFI_STUDIO("hiFiStudio", "Hi-Fi Studio", "Stream format and quality, large time readouts and a row of keys."),
    LYRICS_FIRST("lyricsFirst", "Lyrics First", "Opens on synced lyrics at full size, with compact controls."),
    QUEUE_FOCUS("queueFocus", "Queue Focus", "The song as a header card and the queue filling the screen."),
    ORBIT_GLASS("orbitGlass", "Orbit Glass", "A round cover in a glass ring of progress, the next and last songs either side."),
    PORTRAIT_CINEMA("portraitCinema", "Portrait Cinema", "A tall poster of the cover, a round play key and the current lyric beneath."),
    SOFT_TOUCH("softTouch", "Soft Touch", "Sculpted, soft-shadowed surfaces in pastel or your theme's colours."),
    PROCESS_MONITOR("processMonitor", "Process Monitor", "The song as a running process, with the queue as a process list."),
    SCOPE("scope", "Scope", "An amber oscilloscope trace over the controls. The trace is a still drawing."),
    MAN_PAGE("manPage", "Man Page", "The song written up like a manual page."),
    MEDIA_WINDOW("mediaWindow", "Media Window", "A desktop media player in a window, with Up Next in another."),
    DOT_TURNTABLE("dotTurntable", "Dot Turntable", "A record with a red stylus and pixel progress."),
    BRUTAL_SLAB("brutalSlab", "Slab Keys", "A boxed cover, a huge title and three slab keys.");

    companion object {
        val default = CINEMATIC
        fun stored(raw: String?): PlayerStyle = when (raw) {
            null -> default
            "minimal" -> ESSENTIAL_OLED
            "immersive", "livingCinema", "mosaicFlow" -> FULL_BLEED
            "editorial" -> TYPOGRAPHY_FIRST
            "lyricsFocus" -> LYRICS_FIRST
            "auroraGlass", "pureLiquid", "nebulaGlass", "spatialGlass" -> GLASS
            "aurora", "waveform", "auroraFlow", "liquidChrome", "liquidEmerald" -> CLASSIC
            else -> entries.firstOrNull { it.raw == raw } ?: default
        }
    }
}

/** Library presentations, independent of the Home layout, player style and theme. */
enum class LibraryAppearance(val raw: String, val title: String, val summary: String) {
    STANDARD("standard", "Standard", "Pinned shelves and your saved items, in your theme."),
    AURORA_GLASS("auroraGlass", "Aurora Glass", "Frosted glass tiles over aurora light."),
    MOSAIC_FLOW("mosaicFlow", "Mosaic Flow", "Artwork first, edge to edge."),
    LIQUID_GLASS("liquidGlass", "Liquid Glass", "Glass cards with a soft reflection on each."),
    POSTER_WALL("posterWall", "Poster Wall", "Tall one-sheet posters, like a cinema lobby."),
    INDEX("index", "Index", "A dense, numbered list: titles first, small artwork."),
    DIRECTORY_TREE("directoryTree", "Directory Tree", "Your shelves as folders in a tree, one line each."),
    SORTABLE_TABLE("sortableTable", "Sortable Table", "A plain table. Tap Name to sort."),
    DESKTOP_FOLDERS("desktopFolders", "Desktop Folders", "Folders on an old desktop."),
    DOT_INDEX("dotIndex", "Dot Index", "Numbered rows with dotted rules."),
    CARD_STACKS("cardStacks", "Card Stacks", "Bright stacked cards with tilted covers.");

    companion object {
        fun stored(raw: String?) = entries.firstOrNull { it.raw == raw } ?: STANDARD
    }
}

/** How much Liquid Glass the chrome uses. Reduced swaps glass for solid surfaces. */
enum class GlassIntensity(val raw: String, val title: String) {
    REDUCED("reduced", "Reduced"), STANDARD("standard", "Standard"), RICH("rich", "Rich");

    companion object {
        fun stored(raw: String?) = entries.firstOrNull { it.raw == raw } ?: STANDARD
    }
}

/** How much the app moves. The system's animation scale always wins. */
enum class MotionIntensity(val raw: String, val title: String, val amount: Float) {
    OFF("off", "Off", 0f), CALM("calm", "Calm", 0.5f), BALANCED("balanced", "Balanced", 1f), VIVID("vivid", "Vivid", 1.35f);

    companion object {
        fun stored(raw: String?) = entries.firstOrNull { it.raw == raw } ?: BALANCED
    }
}

/** The background behind every tab. Every one is still: drawn once per size and colours. */
enum class AppBackground(val raw: String, val title: String, val summary: String) {
    THEME_CANVAS("themeCanvas", "Theme Default", "Your theme's own canvas."),
    PURE_BLACK("pureBlack", "Pure OLED Black", "True black everywhere. Lightest on OLED and battery."),
    CRIMSON_GLOW("crimsonGlow", "Crimson Glow", "Red light from the top and bottom right, on black."),
    VIOLET_GLOW("violetGlow", "Violet Glow", "Violet light from the top and bottom right, on black."),
    OCEAN_GLOW("oceanGlow", "Ocean Glow", "Blue light from the top and bottom right, on black."),
    EMERALD_GLOW("emeraldGlow", "Emerald Glow", "Green light from the top and bottom right, on black."),
    AMBER_GLOW("amberGlow", "Amber Glow", "Warm gold light from the top and bottom right, on black."),
    ARTWORK_GLOW("artworkGlow", "Artwork Glow", "The same two lights in the playing cover's colour."),
    SILK("silk", "Silk", "Soft satin folds in your accent, held still."),
    LIQUID_METAL("liquidMetal", "Liquid Metal", "A brushed, polished steel surface."),
    LIQUID("liquid", "Liquid", "Glossy pools of your accent, flowing into each other."),
    SOFT_BLUSH("softBlush", "Soft Blush", "A soft gradient of peach and rose."),
    SOFT_LAVENDER("softLavender", "Soft Lavender", "A soft gradient of lilac and periwinkle."),
    SOFT_MINT("softMint", "Soft Mint", "A soft gradient of mint and pale aqua."),
    SOFT_SKY("softSky", "Soft Sky", "A soft gradient of pale blue and dawn pink."),
    ARTWORK_ADAPTIVE("artworkAdaptive", "Artwork Adaptive", "A still wash of the playing cover's colours, changing with the song."),
    ARTWORK_SILK("artworkSilk", "Artwork Silk", "Satin folds in the playing cover's colours, changing with the song."),
    ARTWORK_LIQUID("artworkLiquid", "Artwork Liquid", "Glossy pools of the playing cover's colours, changing with the song."),
    VIOLET_HAZE("violetHaze", "Violet Haze", "Frosted violet, blue and rose, softly blurred."),
    TWILIGHT_BLUR("twilightBlur", "Twilight Blur", "A blur of periwinkle and plum, like evening light."),
    LIQUID_VIOLET("liquidViolet", "Liquid Violet", "Wet violet glass, pooling on deep purple."),
    LIQUID_OCEAN("liquidOcean", "Liquid Ocean", "Wet blue and teal glass on deep water."),
    LIQUID_SUNSET("liquidSunset", "Liquid Sunset", "Molten orange and pink glass."),
    MIDNIGHT("midnight", "Midnight", "Deep navy falling to black."),
    DEEP_PURPLE("deepPurple", "Deep Purple", "Rich purple with a violet glow."),
    SUNSET("sunset", "Sunset", "Plum into ember, the last of the light."),
    FOREST("forest", "Forest", "Dark green with a soft glow."),
    STARFIELD("starfield", "Stars", "A still night sky."),
    WAVES("waves", "Waves", "Layered waves of blue and violet."),
    GRAIN("grain", "Grain", "A dusky gradient with a film grain."),
    BOKEH("bokeh", "Bokeh", "Soft circles of out-of-focus light."),
    CONTOUR("contour", "Contour Lines", "Fine map lines drifting across teal dark."),
    RETRO_GRID("retroGrid", "Retro Grid", "An eighties sunset over a neon grid."),
    VINYL_RINGS("vinylRings", "Vinyl Rings", "The grooves of a record, catching the light."),
    CONSTELLATION("constellation", "Constellation", "Stars joined by faint lines."),
    SAKURA("sakura", "Sakura", "Cherry petals falling through plum dusk."),
    HONEYCOMB("honeycomb", "Honeycomb", "A quiet lattice of amber hexagons."),
    RAIN("rain", "Rain", "Streaks of rain on a blue night."),
    DOT_FIELD("dotField", "Dot Field", "The still Dot Matrix backdrop, over your theme."),
    GRID_PAPER("gridPaper", "Grid Paper", "The still Neo Brutalism backdrop, over your theme."),
    MY_PHOTO("myPhoto", "My Photo", "A picture from your gallery, as sharp or frosted as you like.");

    /** Whether the background replaces the pages' own canvas. */
    val isGlobal: Boolean get() = this != THEME_CANVAS
    /** The dark backgrounds pin the app dark, or its text would be dark on dark. */
    val forcesDark: Boolean get() = this == PURE_BLACK || this == MY_PHOTO || isDarkArt || isGlow
    /** The colour of a glow's light; null for the rest, and for Artwork Glow, which takes the cover's. */
    val glowHex: Long?
        get() = when (this) {
            CRIMSON_GLOW -> 0xB02E32
            VIOLET_GLOW -> 0x6D3BD1
            OCEAN_GLOW -> 0x1F6FC4
            EMERALD_GLOW -> 0x138A5E
            AMBER_GLOW -> 0xB87414
            else -> null
        }
    val isGlow: Boolean get() = glowHex != null || this == ARTWORK_GLOW
    val takesTuning: Boolean get() = this != THEME_CANVAS && this != PURE_BLACK
    /** Whether it takes its colours from the playing cover. */
    val followsArtwork: Boolean get() = this == ARTWORK_GLOW || this == ARTWORK_ADAPTIVE || this == ARTWORK_SILK || this == ARTWORK_LIQUID

    companion object {
        fun stored(raw: String?): AppBackground = when (raw) {
            null -> THEME_CANVAS
            "silkMotion" -> SILK
            "artworkFusion" -> ARTWORK_ADAPTIVE
            else -> entries.firstOrNull { it.raw == raw } ?: THEME_CANVAS
        }
    }
}

/** Brightness (0.5…1.5) and intensity (0…1) of the background's colour. */
data class BackgroundTuning(val brightness: Float = 1f, val intensity: Float = 0.7f) {
    companion object {
        val brightnessRange = 0.5f..1.5f
        val intensityRange = 0f..1f
    }
}

// MARK: - Progress Bar Studio

/** How the playback position is drawn. Wave and Spectrum are fixed shapes, never a reading of the audio. */
@Serializable
enum class ProgressStyle(val title: String, val summary: String) {
    @SerialName("classic") CLASSIC("Classic Slider", "The standard track with a round handle."),
    @SerialName("thinLine") THIN_LINE("Thin Line", "A hairline that thickens while you drag."),
    @SerialName("wave") WAVE("Wave", "A still wave. A decorative shape, not the song's audio."),
    @SerialName("spectrum") SPECTRUM("Spectrum", "Fixed bars. A decorative pattern, not an audio analysis."),
    @SerialName("capsule") CAPSULE("Capsule", "A thick, rounded pill that fills as the song plays."),
    @SerialName("dots") DOTS("Dots", "A row of dots that light up as the song plays."),
    @SerialName("segmented") SEGMENTED("Segmented", "Ten segments, filled one by one."),
    @SerialName("circular") CIRCULAR("Circular", "A ring with the time in its middle. Drag around it to seek."),
    @SerialName("silkCurve") SILK_CURVE("Silk Curve", "A gentle curve across the screen.");

    val isDecorativeShape: Boolean get() = this == WAVE || this == SPECTRUM
    val takesThickness: Boolean get() = this != DOTS && this != CIRCULAR
}

@Serializable
enum class ProgressTimeLabels(val title: String) {
    @SerialName("elapsedAndRemaining") ELAPSED_AND_REMAINING("Elapsed and remaining"),
    @SerialName("elapsedAndTotal") ELAPSED_AND_TOTAL("Elapsed and total"),
    @SerialName("hidden") HIDDEN("Hidden"),
}

@Serializable
data class ProgressOptions(
    val style: ProgressStyle = ProgressStyle.THIN_LINE,
    val thickness: Double = 5.0,
    val showsThumb: Boolean = true,
    val timeLabels: ProgressTimeLabels = ProgressTimeLabels.ELAPSED_AND_REMAINING,
    val accentHex: String? = null,
) {
    fun sanitised() = copy(
        thickness = thickness.coerceIn(2.0, 12.0),
        accentHex = accentHex?.takeIf { Rgb.parse(it) != null },
    )
}

// MARK: - Player Control Studio

enum class ControlStyle(val raw: String, val title: String, val summary: String) {
    CLASSIC("classic", "Classic", "Bare symbols with a solid play button."),
    MINIMAL("minimal", "Minimal", "Thin symbols only, no shapes behind them."),
    CIRCULAR("circular", "Circular", "Every key in an outlined circle."),
    GLASS("glass", "Glass", "Every key on a glass disc."),
    SOFT_TOUCH("softTouch", "Soft Touch", "Sculpted keys with soft shadows."),
    COMPACT("compact", "Compact", "Smaller keys in a tighter row.");

    companion object {
        fun stored(raw: String?) = entries.firstOrNull { it.raw == raw } ?: CLASSIC
    }
}

enum class ControlDensity(val raw: String, val title: String) {
    AUTOMATIC("automatic", "Layout default"), COMPACT("compact", "Compact"), SPACIOUS("spacious", "Spacious");

    companion object {
        fun stored(raw: String?) = entries.firstOrNull { it.raw == raw } ?: AUTOMATIC
    }
}

enum class ArtworkPresentation(val raw: String, val title: String) {
    AUTOMATIC("automatic", "Layout default"), SQUARE("square", "Square"), ROUNDED("rounded", "Rounded"),
    CIRCULAR("circular", "Circular"), FULL_BLEED("fullBleed", "Full Bleed"), FRAMED("framed", "Framed");

    /** Why this presentation can't be used with [style], or null when it can. */
    fun incompatibility(style: PlayerStyle): String? {
        if (this == AUTOMATIC) return null
        style.fixedArtwork?.let { return "${style.title} is built around $it, so its artwork shape can't change." }
        if (this == FULL_BLEED && !style.allowsFullBleed) return "${style.title} sets the artwork smaller than the screen, so it can't go full bleed."
        return null
    }

    companion object {
        fun stored(raw: String?) = entries.firstOrNull { it.raw == raw } ?: AUTOMATIC
    }
}

enum class MiniPlayerStyle(val raw: String, val title: String, val summary: String) {
    LIQUID_GLASS("liquidGlass", "Native Liquid Glass", "The glass bar above the tabs."),
    CAPSULE("capsule", "Compact Capsule", "A small floating pill with the cover and play button."),
    EDGE_TO_EDGE("edgeToEdge", "Edge to Edge", "A full-width bar on a solid surface."),
    ARTWORK_TINTED("artworkTinted", "Artwork Tinted", "A solid bar in the playing cover's colour."),
    PROMPT_LINE("promptLine", "Prompt Line", "A green command line in a thin box."),
    SEGMENT_BAR("segmentBar", "Segment Bar", "An amber panel with a double border."),
    STATUS_LINE("statusLine", "Status Line", "One quiet line of plain text, like an editor's status bar."),
    TITLE_BAR("titleBar", "Title-bar Window", "A small desktop window with a hard shadow."),
    DISC_PILL("discPill", "Disc Pill", "The Dot Matrix bar."),
    STICKER_BAR("stickerBar", "Sticker Bar", "The Neo Brutalism bar.");

    companion object {
        fun stored(raw: String?) = entries.firstOrNull { it.raw == raw } ?: LIQUID_GLASS
    }
}

// MARK: - Day and night

@Serializable
data class ThemeSchedule(
    val enabled: Boolean = false,
    val dayTheme: String = ThemeId.LIGHT.raw,
    val nightTheme: String = ThemeId.DARK.raw,
    /** Minutes after midnight. */
    val dayStarts: Int = 7 * 60,
    val nightStarts: Int = 20 * 60,
) {
    fun isDay(minute: Int): Boolean = when {
        dayStarts == nightStarts -> true
        dayStarts < nightStarts -> minute in dayStarts until nightStarts
        else -> minute >= dayStarts || minute < nightStarts
    }

    fun themeValue(minuteOfDay: Int) = if (isDay(minuteOfDay)) dayTheme else nightTheme

    /** Minutes from [minuteOfDay] until the period next changes (at least 1). */
    fun minutesUntilChange(minuteOfDay: Int): Int {
        fun until(target: Int) = ((target - minuteOfDay) + 24 * 60) % (24 * 60)
        return listOf(until(dayStarts), until(nightStarts)).filter { it > 0 }.minOrNull() ?: (24 * 60)
    }
}

// MARK: - Custom Theme Studio

@Serializable
enum class ThemeFillKind(val title: String) {
    @SerialName("solid") SOLID("Solid"), @SerialName("linear") LINEAR("Linear"),
    @SerialName("radial") RADIAL("Radial"), @SerialName("mesh") MESH("Mesh"),
}

@Serializable
enum class ThemeTextContrast(val title: String) {
    @SerialName("automatic") AUTOMATIC("Automatic"), @SerialName("light") LIGHT("Light text"), @SerialName("dark") DARK("Dark text"),
}

/** One colour stop: a HEX colour and where it sits (0…1). */
@Serializable
data class ThemeStop(val hex: String, val location: Double) {
    val rgb: Rgb get() = Rgb.parse(hex) ?: Rgb(0.0, 0.0, 0.0)
}

/** A theme the person made. Every colour is a HEX string so it exports as readable JSON (iOS-compatible). */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class CustomTheme(
    @EncodeDefault val id: String = newId(),
    val name: String,
    val fill: ThemeFillKind,
    val stops: List<ThemeStop>,
    /** The linear gradient's direction in degrees (0 = left to right, 90 = top to bottom). */
    val angle: Double = 90.0,
    val centerX: Double = 0.5,
    val centerY: Double = 0.2,
    val accent: String,
    val card: String,
    val surface: String,
    val primaryText: String,
    val secondaryText: String,
    val glassOpacity: Double = 0.7,
    val borderIntensity: Double = 0.3,
    val cornerRadius: Double = 18.0,
    val contrast: ThemeTextContrast = ThemeTextContrast.AUTOMATIC,
) {
    /** The colour a page reads as: the stops' average, which sets the light or dark scheme. */
    val canvas: Rgb
        get() {
            val c = stops.map { it.rgb }
            if (c.isEmpty()) return Rgb(0.0, 0.0, 0.0)
            return Rgb(c.sumOf { it.r } / c.size, c.sumOf { it.g } / c.size, c.sumOf { it.b } / c.size)
        }

    val isDark: Boolean
        get() = when (contrast) {
            ThemeTextContrast.AUTOMATIC -> canvas.luminance < 0.5
            ThemeTextContrast.LIGHT -> true
            ThemeTextContrast.DARK -> false
        }

    fun sanitised(): CustomTheme {
        var s = stops.filter { Rgb.parse(it.hex) != null }.take(5).map { it.copy(location = it.location.coerceIn(0.0, 1.0)) }
        while (s.size < 2) s = s + ThemeStop("#101014", 1.0)
        fun hex(v: String) = if (Rgb.parse(v) != null) v else "#888888"
        // iOS stores the id as a UUID: anything else (a template's id) gets a fresh one so the file opens there too.
        val safeId = if (runCatching { UUID.fromString(id) }.isSuccess) id.uppercase() else newId()
        return copy(
            id = safeId,
            name = name.trim().take(40).ifEmpty { "My Theme" },
            stops = s.sortedBy { it.location },
            angle = angle % 360,
            centerX = centerX.coerceIn(0.0, 1.0), centerY = centerY.coerceIn(0.0, 1.0),
            accent = hex(accent), card = hex(card), surface = hex(surface),
            primaryText = hex(primaryText), secondaryText = hex(secondaryText),
            glassOpacity = glassOpacity.coerceIn(0.0, 1.0), borderIntensity = borderIntensity.coerceIn(0.0, 1.0),
            cornerRadius = cornerRadius.coerceIn(6.0, 32.0),
        )
    }

    fun duplicated(named: String? = null) = copy(id = newId(), name = named ?: "$name Copy")

    companion object {
        fun newId(): String = UUID.randomUUID().toString().uppercase()

        private fun make(
            name: String, fill: ThemeFillKind, stops: List<Pair<String, Double>>, angle: Double = 90.0,
            accent: String, card: String, surface: String, text: String, secondary: String,
            glass: Double = 0.7, border: Double = 0.3, corner: Double = 18.0,
        ) = CustomTheme(
            id = "template-$name", name = name, fill = fill, stops = stops.map { ThemeStop(it.first, it.second) }, angle = angle,
            accent = accent, card = card, surface = surface, primaryText = text, secondaryText = secondary,
            glassOpacity = glass, borderIntensity = border, cornerRadius = corner,
        )

        /** The eight starter templates: copied, never edited in place. */
        val templates: List<CustomTheme> = listOf(
            make("Midnight Aurora", ThemeFillKind.MESH, listOf("#070B1A" to 0.0, "#123047" to 0.35, "#1E5A5A" to 0.6, "#2A1B4D" to 1.0),
                accent = "#7EE8C8", card = "#131A2B", surface = "#0E1424", text = "#F2F5FF", secondary = "#9AA6C4"),
            make("Rose Silk", ThemeFillKind.LINEAR, listOf("#FBEFF1" to 0.0, "#F3D9DF" to 1.0), angle = 120.0,
                accent = "#A3385A", card = "#FFFFFF", surface = "#FFF7F8", text = "#2B1A1F", secondary = "#7A5A63", glass = 0.8, border = 0.2, corner = 22.0),
            make("Ocean Depth", ThemeFillKind.LINEAR, listOf("#021826" to 0.0, "#063A52" to 0.6, "#0B5068" to 1.0),
                accent = "#4FD4E8", card = "#0A2A3A", surface = "#062030", text = "#EAF8FC", secondary = "#8FB9C8"),
            make("Champagne", ThemeFillKind.RADIAL, listOf("#FFF8EC" to 0.0, "#F1E2C6" to 1.0),
                accent = "#8A6420", card = "#FFFDF8", surface = "#FBF3E4", text = "#2A2214", secondary = "#7B6A4C", glass = 0.85, border = 0.25, corner = 16.0),
            make("Obsidian", ThemeFillKind.SOLID, listOf("#0A0A0B" to 0.0, "#0A0A0B" to 1.0),
                accent = "#E6E6E6", card = "#151517", surface = "#101012", text = "#F5F5F5", secondary = "#8C8C92", glass = 0.6, border = 0.4, corner = 12.0),
            make("Emerald Mist", ThemeFillKind.LINEAR, listOf("#EAF5EF" to 0.0, "#D4EBDD" to 1.0), angle = 60.0,
                accent = "#1E6B47", card = "#FFFFFF", surface = "#F3FAF6", text = "#11271B", secondary = "#557063", glass = 0.8, border = 0.2, corner = 20.0),
            make("Cherry Noir", ThemeFillKind.RADIAL, listOf("#2A0A12" to 0.0, "#0D0407" to 1.0),
                accent = "#FF5A7A", card = "#1E0A10", surface = "#16070C", text = "#FFF0F3", secondary = "#C08A96"),
            make("Arctic Frost", ThemeFillKind.LINEAR, listOf("#F4F8FB" to 0.0, "#DDE8F0" to 1.0), angle = 100.0,
                accent = "#245C8A", card = "#FFFFFF", surface = "#F7FAFC", text = "#0F1D29", secondary = "#5A6E7E", glass = 0.85, border = 0.2, corner = 18.0),
        )

        /** A theme from the playing cover's colours: its palette as the person sees it now. */
        fun fromArtwork(background: Rgb, wash: Rgb, accent: Rgb, name: String = "From Artwork"): CustomTheme {
            val dark = background.luminance < 0.5
            return CustomTheme(
                name = name, fill = ThemeFillKind.LINEAR,
                stops = listOf(ThemeStop(background.scaled(0.55).hex, 0.0), ThemeStop(wash.scaled(0.6).hex, 0.6), ThemeStop(background.scaled(0.35).hex, 1.0)),
                accent = accent.hex, card = background.scaled(0.8, 0.04).hex, surface = background.scaled(0.65, 0.02).hex,
                primaryText = if (dark) "#FFFFFF" else "#111111", secondaryText = if (dark) "#C8C8CC" else "#555555",
                contrast = ThemeTextContrast.LIGHT,
            )
        }
    }
}

// MARK: - Experience Packs

/** A look the person saved: every appearance part, as stored values (iOS-compatible JSON). */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class CustomPack(
    @EncodeDefault val id: String = CustomTheme.newId(),
    val name: String,
    val theme: String,
    val customTheme: String? = null,
    val background: String,
    val home: String,
    val library: String,
    val player: String,
    val progress: ProgressOptions = ProgressOptions(),
    val controls: String = ControlStyle.CLASSIC.raw,
    val density: String = ControlDensity.AUTOMATIC.raw,
    val miniPlayer: String = MiniPlayerStyle.LIQUID_GLASS.raw,
    val artwork: String = ArtworkPresentation.AUTOMATIC.raw,
    val glass: String = GlassIntensity.STANDARD.raw,
    /** Font Studio and Lyrics Style Studio (absent in packs made before them: those leave them alone). */
    val fonts: FontOptions? = null,
    val lyrics: LyricsOptions? = null,
    /** Lock Screen Studio (absent in packs made before it: those leave the lock screen alone). */
    val lockScreen: LockScreenOptions? = null,
) {
    fun sanitised() = copy(name = name.trim().take(40).ifEmpty { "My Pack" }, progress = progress.sanitised(),
        fonts = fonts?.sanitised(), lyrics = lyrics?.sanitised(), lockScreen = lockScreen?.sanitised())
    fun duplicated() = copy(id = CustomTheme.newId(), name = "$name Copy")
}

/** The fourteen built-in Experience Packs: a theme, background, layouts and glass budget, as one look. */
enum class ExperiencePack(
    val raw: String,
    val title: String,
    val concept: String,
    val theme: ThemeId,
    val background: AppBackground,
    val home: HomeStyle,
    val player: PlayerStyle,
    val library: LibraryAppearance,
    val glass: GlassIntensity,
) {
    ESSENTIAL("essential", "Essential", "The plainest, lightest VELORA: your system's colours, solid surfaces, dense lists. Recommended for battery.",
        ThemeId.SYSTEM, AppBackground.THEME_CANVAS, HomeStyle.COMPACT_DAILY, PlayerStyle.CLASSIC, LibraryAppearance.STANDARD, GlassIntensity.REDUCED),
    OLED("oled", "OLED", "True black everywhere, for night listening and OLED screens.",
        ThemeId.OLED, AppBackground.PURE_BLACK, HomeStyle.SIGNATURE, PlayerStyle.ESSENTIAL_OLED, LibraryAppearance.INDEX, GlassIntensity.REDUCED),
    EDITORIAL("editorial", "Editorial", "Type and whitespace, like a well-set magazine.",
        ThemeId.PORCELAIN, AppBackground.THEME_CANVAS, HomeStyle.EDITORIAL_STUDIO, PlayerStyle.TYPOGRAPHY_FIRST, LibraryAppearance.INDEX, GlassIntensity.STANDARD),
    CINEMA("cinema", "Cinema", "Artwork large and edge to edge, in warm espresso tones.",
        ThemeId.ESPRESSO, AppBackground.ARTWORK_ADAPTIVE, HomeStyle.COVER_STORIES, PlayerStyle.FULL_BLEED, LibraryAppearance.POSTER_WALL, GlassIntensity.REDUCED),
    STUDIO("studio", "Studio", "Precise and technical, for listening closely.",
        ThemeId.CARBON, AppBackground.LIQUID_METAL, HomeStyle.MODULAR_BENTO, PlayerStyle.HIFI_STUDIO, LibraryAppearance.STANDARD, GlassIntensity.STANDARD),
    LIQUID("liquid", "Liquid", "Glass surfaces on still midnight satin.",
        ThemeId.MIDNIGHT_INK, AppBackground.SILK, HomeStyle.COVERFLOW, PlayerStyle.GLASS, LibraryAppearance.LIQUID_GLASS, GlassIntensity.RICH),
    SOFT("soft", "Soft", "Calm, light and people-first.",
        ThemeId.SOFT_SAGE, AppBackground.THEME_CANVAS, HomeStyle.ARTIST_FIRST, PlayerStyle.LYRICS_FIRST, LibraryAppearance.MOSAIC_FLOW, GlassIntensity.STANDARD),
    AURORA("aurora", "Aurora", "Northern-light colours in liquid pools, covers on a glass stage.",
        ThemeId.AURORA_FLOW, AppBackground.LIQUID, HomeStyle.COVERFLOW, PlayerStyle.GLASS, LibraryAppearance.AURORA_GLASS, GlassIntensity.RICH),
    BLUSH("blush", "Blush", "Warm peach and rose, soft keys and gentle light.",
        ThemeId.ROSE_QUARTZ, AppBackground.SOFT_BLUSH, HomeStyle.SIGNATURE, PlayerStyle.SOFT_TOUCH, LibraryAppearance.MOSAIC_FLOW, GlassIntensity.STANDARD),
    LAVENDER("lavender", "Lavender", "Lilac calm with a turning record.",
        ThemeId.AMETHYST, AppBackground.SOFT_LAVENDER, HomeStyle.NATIVE_ELEGANCE, PlayerStyle.VINYL, LibraryAppearance.AURORA_GLASS, GlassIntensity.STANDARD),
    COAST("coast", "Coast", "Pale sky and sea, tall covers like posters.",
        ThemeId.OCEAN, AppBackground.SOFT_SKY, HomeStyle.MOSAIC_FLOW, PlayerStyle.PORTRAIT_CINEMA, LibraryAppearance.POSTER_WALL, GlassIntensity.STANDARD),
    NORDIC("nordic", "Nordic", "Cool mint and clean lines, everything close at hand.",
        ThemeId.NORDIC, AppBackground.SOFT_MINT, HomeStyle.COMPACT_DAILY, PlayerStyle.QUEUE_FOCUS, LibraryAppearance.INDEX, GlassIntensity.REDUCED),
    CHROME("chrome", "Chrome", "Polished steel and glass, covers in orbit.",
        ThemeId.TITANIUM, AppBackground.LIQUID_METAL, HomeStyle.COVERFLOW, PlayerStyle.ORBIT_GLASS, LibraryAppearance.LIQUID_GLASS, GlassIntensity.RICH),
    STAGE("stage", "Stage", "Deep crimson and the cover's own colours, like a concert hall.",
        ThemeId.CRIMSON, AppBackground.ARTWORK_ADAPTIVE, HomeStyle.CINEMATIC, PlayerStyle.PORTRAIT_CINEMA, LibraryAppearance.POSTER_WALL, GlassIntensity.REDUCED),
    MONTHLY_PULSE("monthlyPulse", "Monthly Pulse", "Your month up front in a deep red light, the cover edge to edge in the player.",
        ThemeId.DARK, AppBackground.THEME_CANVAS, HomeStyle.MONTHLY_PULSE, PlayerStyle.FULL_BLEED, LibraryAppearance.POSTER_WALL, GlassIntensity.STANDARD),
    SOUND_INDEX("soundIndex", "Sound Index", "Big headlines in a warm orange light, and a player led by type.",
        ThemeId.TERMINAL_PAPER, AppBackground.THEME_CANVAS, HomeStyle.SOUND_INDEX, PlayerStyle.TYPOGRAPHY_FIRST, LibraryAppearance.INDEX, GlassIntensity.STANDARD),
    DAYLIGHT("daylight", "Daylight", "The sky of this hour behind your music, with soft rounded controls.",
        ThemeId.ADAPTIVE, AppBackground.THEME_CANVAS, HomeStyle.DAYLIGHT, PlayerStyle.SOFT_TOUCH, LibraryAppearance.MOSAIC_FLOW, GlassIntensity.STANDARD),
    DOT_PACK("dotPack", "Dot Matrix", "Home, player, mini player, Library, theme and backdrop of Dot Matrix.",
        ThemeId.DOT_DARK, AppBackground.DOT_FIELD, HomeStyle.DOT_WIDGETS, PlayerStyle.DOT_TURNTABLE, LibraryAppearance.DOT_INDEX, GlassIntensity.REDUCED),
    BRUTAL_PACK("brutalPack", "Neo Brutalism", "Home, player, mini player, Library, theme and backdrop of Neo Brutalism.",
        ThemeId.BRUTAL_BANANA, AppBackground.GRID_PAPER, HomeStyle.BRUTAL_POSTER, PlayerStyle.BRUTAL_SLAB, LibraryAppearance.CARD_STACKS, GlassIntensity.REDUCED);

    companion object {
        val recommended = ESSENTIAL
        fun stored(raw: String?) = entries.firstOrNull { it.raw == raw }
    }
}

/** The file a theme or a pack travels in: versioned JSON, the same shape iOS writes. */
@Serializable
data class AppearanceArchive(
    val kind: String = KIND,
    val version: Int = VERSION,
    val themes: List<CustomTheme> = emptyList(),
    val packs: List<CustomPack> = emptyList(),
) {
    companion object {
        const val KIND = "velora.appearance"
        const val VERSION = 1
    }
}

// MARK: - Player style traits (PlayerStyles.swift)

val PlayerStyle.fixedArtwork: String?
    get() = when (this) {
        PlayerStyle.VINYL -> "a record with the cover as its label"
        PlayerStyle.ORBIT_GLASS -> "a round cover inside its ring"
        PlayerStyle.SOFT_TOUCH -> "a round, sculpted cover"
        PlayerStyle.GLASS, PlayerStyle.FULL_BLEED, PlayerStyle.PORTRAIT_CINEMA -> "the cover filling the screen"
        else -> null
    }

val PlayerStyle.allowsFullBleed: Boolean
    get() = this != PlayerStyle.ESSENTIAL_OLED && this != PlayerStyle.TYPOGRAPHY_FIRST && this != PlayerStyle.HIFI_STUDIO

/** The artwork's scale in its slot. */
val PlayerStyle.sleeveScale: Float
    get() = when (this) {
        PlayerStyle.VINYL -> 0.42f
        PlayerStyle.GLASS -> 0.86f
        PlayerStyle.ESSENTIAL_OLED -> 0.72f
        PlayerStyle.TYPOGRAPHY_FIRST -> 0.46f
        PlayerStyle.HIFI_STUDIO -> 0.56f
        PlayerStyle.ORBIT_GLASS -> 0.62f
        PlayerStyle.SOFT_TOUCH -> 0.74f
        else -> 1f
    }

/** The cover goes edge to edge on a phone. */
val PlayerStyle.forcesFullBleed: Boolean
    get() = this == PlayerStyle.CINEMATIC || this == PlayerStyle.FULL_BLEED || this == PlayerStyle.GLASS || this == PlayerStyle.PORTRAIT_CINEMA

val PlayerStyle.deckCompact: Boolean
    get() = when (this) {
        PlayerStyle.ESSENTIAL_OLED, PlayerStyle.TYPOGRAPHY_FIRST, PlayerStyle.HIFI_STUDIO, PlayerStyle.ORBIT_GLASS,
        PlayerStyle.PORTRAIT_CINEMA, PlayerStyle.GLASS -> true
        else -> false
    }

/** Essential OLED and Typography OLED draw true black: the artwork mesh is not rendered at all. */
val PlayerStyle.skipsMesh: Boolean get() = this == PlayerStyle.ESSENTIAL_OLED || this == PlayerStyle.TYPOGRAPHY_FIRST

val PlayerStyle.opensLyrics: Boolean get() = this == PlayerStyle.LYRICS_FIRST
val PlayerStyle.opensQueue: Boolean get() = this == PlayerStyle.QUEUE_FOCUS
