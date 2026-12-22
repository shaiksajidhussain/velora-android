package com.music.bitchord.ui.velora

import com.music.bitchord.ui.screens.isConcept
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.UUID
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VeloraAppearanceTest {
    private lateinit var store: MemoryStorage

    @BeforeTest
    fun fresh() {
        store = MemoryStorage()
        VeloraAppearance.attach(store)
        VeloraAppearance.powerSave.value = false
    }

    // ---- Catalogue counts the brief and iOS promise ----

    @Test
    fun catalogueSizesMatchIos() {
        assertEquals(20, HomeStyle.entries.size)
        assertEquals(listOf(HomeStyle.COVERFLOW) + HomeStyle.entries.filter { it.isTerminal } + HomeStyle.entries.filter { it.isConcept }, HomeStyle.entries.take(8))
        assertEquals(HomeStyle.REEL, HomeStyle.entries.last())
        for (retired in listOf("signature", "typeset", "strata", "moodGradient", "chapters", "glassGallery", "afterglow", "neonNight", "bookshelf", "cinematic")) {
            assertEquals(HomeStyle.default, HomeStyle.stored(retired), "$retired opens on the default layout")
        }
        assertEquals(HomeStyle.COVERFLOW, HomeStyle.entries.first())
        assertEquals(HomeStyle.MONTHLY_PULSE, HomeStyle.default)
        assertEquals(16, PlayerStyle.entries.size)
        assertEquals(11, LibraryAppearance.entries.size)
        assertEquals(9, ProgressStyle.entries.size)
        assertEquals(10, MiniPlayerStyle.entries.size)
        assertEquals(41, AppBackground.entries.size)
        assertEquals(listOf(AppBackground.ARTWORK_GLOW, AppBackground.ARTWORK_ADAPTIVE, AppBackground.ARTWORK_SILK, AppBackground.ARTWORK_LIQUID), AppBackground.entries.filter { it.followsArtwork })
        assertEquals(18, ExperiencePack.entries.size)
        assertEquals(8, CustomTheme.templates.size)
        // Twenty selectable themes plus the studio slot.
        assertEquals(36, ThemeId.entries.count { it != ThemeId.STUDIO })
    }

    @Test
    fun everyDesignLineHasItsOwnParts() {
        DesignLine.entries.forEach { line ->
            assertEquals(line, line.home.line)
            assertEquals(line, line.player.line)
            assertEquals(line, line.library.line)
            assertEquals(line, line.miniPlayer.line)
            assertEquals(line, line.background.line)
            val pack = ExperiencePack.entries.single { it.home == line.home }
            VeloraAppearance.apply(pack)
            assertEquals(line.miniPlayer, VeloraAppearance.miniPlayer.value)
            assertEquals(line.player, pack.player)
            assertEquals(LibraryAppearance.STANDARD, pack.library) // one Library layout, as on iOS
            assertEquals(line.background, pack.background)
        }
    }

    @Test
    fun rawValuesAreUniqueAndRoundTrip() {
        ThemeId.entries.forEach { assertEquals(it, ThemeId.stored(it.raw)) }
        HomeStyle.gallery.forEach { assertEquals(it, HomeStyle.stored(it.raw)) }
        // Retired layouts open on the default.
        assertEquals(HomeStyle.default, HomeStyle.stored("modularBento"))
        assertEquals(HomeStyle.default, HomeStyle.stored("spotlight"))
        PlayerStyle.entries.forEach { assertEquals(it, PlayerStyle.stored(it.raw)) }
        LibraryAppearance.entries.forEach { assertEquals(it, LibraryAppearance.stored(it.raw)) }
        AppBackground.entries.forEach { assertEquals(it, AppBackground.stored(it.raw)) }
        ExperiencePack.entries.forEach { assertEquals(it, ExperiencePack.stored(it.raw)) }
    }

    @Test
    fun unknownStoredValuesFallBackToDefaults() {
        assertEquals(ThemeId.SYSTEM, ThemeId.stored("no-such-theme"))
        assertEquals(HomeStyle.default, HomeStyle.stored(null))
        assertEquals(PlayerStyle.default, PlayerStyle.stored("??"))
        assertNull(ExperiencePack.stored("??"))
    }

    // ---- Persistence ----

    @Test
    fun settersPersistUnderIosKeysAndReload() {
        VeloraAppearance.setTheme(ThemeId.OCEAN)
        VeloraAppearance.setHomeStyle(HomeStyle.DAYLIGHT)
        VeloraAppearance.setPlayerStyle(PlayerStyle.GLASS)
        VeloraAppearance.setProgress(ProgressOptions(style = ProgressStyle.WAVE, thickness = 8.0))
        assertEquals("ocean", store.get("appearance.theme"))
        assertEquals("daylight", store.get("appearance.homeStyle"))
        assertEquals("glass", store.get("appearance.playerStyle"))

        VeloraAppearance.attach(MemoryStorage())
        assertEquals(ThemeId.SYSTEM, VeloraAppearance.theme.value)
        VeloraAppearance.attach(store)
        assertEquals(ThemeId.OCEAN, VeloraAppearance.theme.value)
        assertEquals(HomeStyle.DAYLIGHT, VeloraAppearance.homeStyle.value)
        assertEquals(PlayerStyle.GLASS, VeloraAppearance.playerStyle.value)
        assertEquals(ProgressStyle.WAVE, VeloraAppearance.progress.value.style)
        assertEquals(8.0, VeloraAppearance.progress.value.thickness)
    }

    @Test
    fun progressThicknessIsClamped() {
        VeloraAppearance.setProgress(ProgressOptions(thickness = 40.0, accentHex = "not a colour"))
        assertEquals(12.0, VeloraAppearance.progress.value.thickness)
        assertNull(VeloraAppearance.progress.value.accentHex)
    }

    // ---- Packs ----

    @Test
    fun applyingAPackSetsEveryPartAndIsRecognised() {
        ExperiencePack.entries.forEach { pack ->
            VeloraAppearance.apply(pack)
            assertEquals(pack.theme, VeloraAppearance.theme.value)
            assertEquals(pack.background, VeloraAppearance.background.value)
            assertEquals(pack.home, VeloraAppearance.homeStyle.value)
            assertEquals(pack.player, VeloraAppearance.playerStyle.value)
            assertEquals(pack.library, VeloraAppearance.library.value)
            assertEquals(pack.glass, VeloraAppearance.glass.value)
            assertEquals(pack, VeloraAppearance.experience.value)
        }
    }

    @Test
    fun changingAPartLeavesThePack() {
        VeloraAppearance.apply(ExperiencePack.OLED)
        VeloraAppearance.setHomeStyle(HomeStyle.DAYLIGHT.takeIf { it != ExperiencePack.OLED.home } ?: HomeStyle.COVERFLOW)
        assertNull(VeloraAppearance.experience.value)
    }

    @Test
    fun essentialPackIsTheLightOne() {
        val p = ExperiencePack.ESSENTIAL
        assertEquals(ThemeId.SYSTEM, p.theme)
        assertEquals(AppBackground.THEME_CANVAS, p.background)
        assertEquals(GlassIntensity.REDUCED, p.glass)
    }

    @Test
    fun customPackSavesAndRestoresTheLook() {
        VeloraAppearance.apply(ExperiencePack.CHROME)
        VeloraAppearance.setControlStyle(ControlStyle.GLASS)
        val pack = VeloraAppearance.currentAsPack("Mine")
        VeloraAppearance.saveCustomPack(pack)
        VeloraAppearance.resetAll()
        assertEquals(ThemeId.SYSTEM, VeloraAppearance.theme.value)
        assertEquals(1, VeloraAppearance.customPacks.value.size) // reset keeps the person's packs

        VeloraAppearance.applyCustomPack(VeloraAppearance.customPacks.value.single())
        assertEquals(ExperiencePack.CHROME.theme, VeloraAppearance.theme.value)
        assertEquals(ExperiencePack.CHROME.player, VeloraAppearance.playerStyle.value)
        assertEquals(ControlStyle.GLASS, VeloraAppearance.controlStyle.value)

        VeloraAppearance.deleteCustomPack(pack.id)
        assertTrue(VeloraAppearance.customPacks.value.isEmpty())
    }

    // ---- Custom themes ----

    @Test
    fun savingAThemeUsesItAndDuplicateGetsNewId() {
        val t = CustomTheme.templates.first().duplicated("Night")
        VeloraAppearance.saveCustomTheme(t)
        assertEquals(ThemeId.STUDIO, VeloraAppearance.theme.value)
        val saved = VeloraAppearance.customThemes.value.single()
        assertEquals("Night", saved.name)
        val copy = saved.duplicated()
        assertNotEquals(saved.id, copy.id)
        VeloraAppearance.saveCustomTheme(copy, use = false)
        assertEquals(2, VeloraAppearance.customThemes.value.size)
        VeloraAppearance.deleteCustomTheme(saved.id)
        assertEquals(1, VeloraAppearance.customThemes.value.size)
    }

    @Test
    fun sanitisedRepairsBadInput() {
        val t = CustomTheme(
            id = "template-x", name = "   ", fill = ThemeFillKind.LINEAR,
            stops = listOf(ThemeStop("#zzzzzz", 0.0), ThemeStop("#112233", 4.0)),
            accent = "nope", card = "#000000", surface = "#000000", primaryText = "#FFFFFF", secondaryText = "#999999",
            cornerRadius = 100.0, glassOpacity = -1.0,
        ).sanitised()
        assertEquals("My Theme", t.name)
        assertEquals(2, t.stops.size)
        assertTrue(t.stops.all { it.location in 0.0..1.0 })
        assertEquals("#888888", t.accent)
        assertEquals(32.0, t.cornerRadius)
        assertEquals(0.0, t.glassOpacity)
        UUID.fromString(t.id) // a template id becomes a UUID that iOS can read
    }

    @Test
    fun darkTemplatesReadDark() {
        assertTrue(CustomTheme.templates.first { it.name == "Obsidian" }.isDark)
        assertFalse(CustomTheme.templates.first { it.name == "Champagne" }.isDark)
    }

    // ---- Import / export, including a file written by the iOS app ----

    @Test
    fun exportThenImportRoundTripsWithFreshIds() {
        val t = CustomTheme.templates[2].duplicated("Deep")
        VeloraAppearance.saveCustomTheme(t, use = false)
        val pack = VeloraAppearance.currentAsPack("P").copy(theme = ThemeId.STUDIO.raw, customTheme = t.id)
        VeloraAppearance.saveCustomPack(pack)
        val text = VeloraAppearance.exportJson()

        val root = Json.parseToJsonElement(text).jsonObject
        assertEquals("velora.appearance", root["kind"]!!.jsonPrimitive.content)
        assertEquals(1, root["version"]!!.jsonPrimitive.content.toInt())
        val theme = root["themes"]!!.jsonArray.single().jsonObject
        // Every key iOS's synthesised decoder requires is written.
        listOf("id", "name", "fill", "stops", "angle", "centerX", "centerY", "accent", "card", "surface", "primaryText",
            "secondaryText", "glassOpacity", "borderIntensity", "cornerRadius", "contrast").forEach { assertTrue(it in theme, "missing $it") }

        val archive = VeloraAppearance.decodeArchive(text)
        val imported = archive.themes.single()
        assertNotEquals(t.id, imported.id)
        assertEquals(imported.id, archive.packs.single().customTheme) // the pack follows its theme's new id
        assertEquals("Deep", imported.name)
    }

    @Test
    fun readsAFileWrittenByIos() {
        // The shape iOS's JSONEncoder writes (sorted keys, UUIDs upper case).
        val ios = """
        {
          "kind" : "velora.appearance",
          "packs" : [ {
            "artwork" : "automatic", "background" : "silk", "controls" : "glass",
            "customTheme" : "6B1C0E2A-7D1B-4E0A-9A55-0B3C1D2E3F40", "density" : "automatic",
            "glass" : "rich", "home" : "signature", "id" : "0F2C7B5E-1111-4A3B-8C9D-AABBCCDDEEFF",
            "library" : "auroraGlass", "miniPlayer" : "capsule", "name" : "Night Drive", "player" : "orbitGlass",
            "progress" : { "showsThumb" : true, "style" : "silkCurve", "thickness" : 6, "timeLabels" : "elapsedAndTotal" },
            "theme" : "studio"
          } ],
          "themes" : [ {
            "accent" : "#7EE8C8", "angle" : 90, "borderIntensity" : 0.3, "card" : "#131A2B",
            "centerX" : 0.5, "centerY" : 0.2, "contrast" : "automatic", "cornerRadius" : 18, "fill" : "mesh",
            "glassOpacity" : 0.7, "id" : "6B1C0E2A-7D1B-4E0A-9A55-0B3C1D2E3F40", "name" : "Aurora Night",
            "primaryText" : "#F2F5FF", "secondaryText" : "#9AA6C4",
            "stops" : [ { "hex" : "#070B1A", "location" : 0 }, { "hex" : "#2A1B4D", "location" : 1 } ],
            "surface" : "#0E1424"
          } ],
          "version" : 1
        }
        """.trimIndent()
        val r = VeloraAppearance.importJson(ios)
        assertIs<VeloraAppearance.ImportResult.Imported>(r)
        assertEquals(1, r.themes); assertEquals(1, r.packs)
        val pack = VeloraAppearance.customPacks.value.single()
        assertEquals(ProgressStyle.SILK_CURVE, pack.progress.style)
        assertEquals(VeloraAppearance.customThemes.value.single().id, pack.customTheme)
        assertEquals(ThemeFillKind.MESH, VeloraAppearance.customThemes.value.single().fill)
    }

    @Test
    fun rejectsOtherFilesWithIosMessages() {
        val notOurs = VeloraAppearance.importJson("""{"kind":"something.else","version":1}""")
        assertEquals("That file isn't a VELORA appearance file.", (notOurs as VeloraAppearance.ImportResult.Failed).message)
        val newer = VeloraAppearance.importJson("""{"kind":"velora.appearance","version":9}""")
        assertEquals("That file was made by a newer VELORA.", (newer as VeloraAppearance.ImportResult.Failed).message)
        assertIs<VeloraAppearance.ImportResult.Failed>(VeloraAppearance.importJson("garbage"))
    }

    // ---- Theme resolution ----

    @Test
    fun batterySaverOledWinsThenScheduleThenChoice() {
        VeloraAppearance.setTheme(ThemeId.CRIMSON)
        assertEquals(ThemeId.CRIMSON, VeloraAppearance.activeTheme())

        VeloraAppearance.setSchedule(ThemeSchedule(enabled = true, dayTheme = "light", nightTheme = "midnightInk"))
        VeloraAppearance.clockMinute.value = 12 * 60
        assertEquals(ThemeId.LIGHT, VeloraAppearance.activeTheme())
        VeloraAppearance.clockMinute.value = 23 * 60
        assertEquals(ThemeId.MIDNIGHT_INK, VeloraAppearance.activeTheme())

        VeloraAppearance.setLowPowerOLED(true)
        VeloraAppearance.powerSave.value = true
        assertEquals(ThemeId.OLED, VeloraAppearance.activeTheme())
    }

    @Test
    fun scheduleHandlesOvernightAndNextChange() {
        val s = ThemeSchedule(enabled = true, dayStarts = 7 * 60, nightStarts = 20 * 60)
        assertTrue(s.isDay(7 * 60)); assertFalse(s.isDay(20 * 60)); assertFalse(s.isDay(3 * 60))
        assertEquals(60, s.minutesUntilChange(19 * 60))
        assertEquals(11 * 60, s.minutesUntilChange(20 * 60))
        val inverted = ThemeSchedule(dayStarts = 22 * 60, nightStarts = 6 * 60)
        assertTrue(inverted.isDay(23 * 60)); assertFalse(inverted.isDay(12 * 60))
    }

    @Test
    fun themesResolveWithIosColours() {
        val oled = AppearanceTheme.resolve(ThemeId.OLED, systemIsDark = false)
        assertEquals("#000000", oled.canvas.hex.uppercase())
        assertEquals(true, oled.pinnedDark)
        assertEquals(false, AppearanceTheme.resolve(ThemeId.LIGHT, systemIsDark = true).isDark)
        val system = AppearanceTheme.resolve(ThemeId.SYSTEM, systemIsDark = true)
        assertNull(system.pinnedDark)
        ThemeId.entries.filter { it != ThemeId.STUDIO }.forEach { AppearanceTheme.resolve(it, true) }
    }

    @Test
    fun resetByCategoryOnlyTouchesThatCategory() {
        VeloraAppearance.setTheme(ThemeId.EMERALD)
        VeloraAppearance.setBackground(AppBackground.SILK)
        VeloraAppearance.setPlayerStyle(PlayerStyle.VINYL)
        VeloraAppearance.resetBackgrounds()
        assertEquals(AppBackground.DEFAULT, VeloraAppearance.background.value)
        assertEquals(ThemeId.EMERALD, VeloraAppearance.theme.value)
        assertEquals(PlayerStyle.VINYL, VeloraAppearance.playerStyle.value)
        VeloraAppearance.resetPlayerLayouts()
        assertEquals(PlayerStyle.default, VeloraAppearance.playerStyle.value)
    }

    @Test
    fun rgbParsesAndFormats() {
        assertEquals("#D673ED", Rgb.parse("#d673ed")!!.hex.uppercase())
        assertEquals("#D673ED", Rgb.parse("D673ED")!!.hex.uppercase())
        assertNull(Rgb.parse("#12"))
        assertTrue(Rgb.parse("#FFFFFF")!!.luminance > 0.9)
    }

    @Test
    fun randomChangesEveryPartEachTime() {
        VeloraAppearance.apply(ExperiencePack.ESSENTIAL)
        repeat(40) {
            val before = listOf(VeloraAppearance.theme.value, VeloraAppearance.background.value, VeloraAppearance.homeStyle.value,
                VeloraAppearance.playerStyle.value)
            VeloraAppearance.applyRandom()
            val after = listOf(VeloraAppearance.theme.value, VeloraAppearance.background.value, VeloraAppearance.homeStyle.value,
                VeloraAppearance.playerStyle.value)
            before.zip(after).forEach { (b, a) -> assertNotEquals(b, a) }
            assertTrue(VeloraAppearance.theme.value in VeloraAppearance.RANDOM_THEMES)
            assertNull(VeloraAppearance.experience.value)
        }
    }

    /** Random is for the look: fonts and the lyrics style stay as the person set them. */
    @Test
    fun randomLeavesFontsAndLyricsAlone() {
        val fonts = FontOptions(ui = FontFamilyChoice.ROUNDED, titles = FontFamilyChoice.EDITORIAL)
        val lyrics = LyricsLayout.KARAOKE.preset.copy(scale = 1.1)
        VeloraAppearance.setFonts(fonts)
        VeloraAppearance.setLyrics(lyrics)
        repeat(20) {
            VeloraAppearance.applyRandom()
            assertEquals(fonts, VeloraAppearance.fonts.value)
            assertEquals(lyrics, VeloraAppearance.lyrics.value)
        }
    }

    /** Each Retro Style sets one whole terminal look, and reads as chosen afterwards. */
    @Test
    fun aRetroStyleSetsTheWholeLook() {
        assertEquals(HomeStyle.entries.filter { it.isTerminal }, RetroStyle.entries.map { it.home })
        for (style in RetroStyle.entries) {
            VeloraAppearance.apply(style)
            assertEquals(style.home, VeloraAppearance.homeStyle.value)
            assertEquals(style.player, VeloraAppearance.playerStyle.value)
            assertEquals(LibraryAppearance.STANDARD, VeloraAppearance.library.value)
            assertEquals(style.theme, VeloraAppearance.theme.value)
        }
    }
}
