package com.music.bitchord.ui.velora

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

/** Where the appearance choices are kept. The phone app plugs in SharedPreferences; tests and the desktop use memory. */
interface VeloraStorage {
    fun get(key: String): String?
    fun put(key: String, value: String?)
}

class MemoryStorage : VeloraStorage {
    private val map = mutableMapOf<String, String>()
    override fun get(key: String) = map[key]
    override fun put(key: String, value: String?) {
        if (value == null) map.remove(key) else map[key] = value
    }
}

/**
 * The person's appearance choices: VELORA's one appearance engine (iOS: AppearanceStore).
 *
 * Kept apart from the upstream AppSettings on purpose: this is presentation only, so the redesign
 * never writes to the settings that drive playback, accounts or sync. Every value is a StateFlow so
 * a screen recomposes only for the choice it reads.
 */
object VeloraAppearance {
    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
        prettyPrint = true
        coerceInputValues = true
    }

    private object Key {
        const val theme = "appearance.theme"
        const val customAccent = "appearance.customAccent"
        const val homeStyle = "appearance.homeStyle"
        const val topPicksReel = "appearance.topPicksLook"
        const val playerStyle = "appearance.playerStyle"
        const val library = "appearance.libraryAppearance"
        const val motion = "appearance.motionIntensity"
        const val glass = "appearance.glassIntensity"
        const val layoutColors = "appearance.layoutColors"
        const val background = "appearance.background"
        const val brightness = "appearance.backgroundBrightness"
        const val intensity = "appearance.backgroundIntensity"
        const val photoBlur = "appearance.photoBackgroundBlur"
        const val experience = "appearance.experience"
        const val playerBackdrop = "appearance.playerBackdropIntensity"
        const val liquidity = "appearance.liquidity"
        const val motionObjects = "appearance.motionObjects"
        const val progress = "appearance.progress"
        const val controlStyle = "appearance.controlStyle"
        const val controlDensity = "appearance.controlDensity"
        const val artwork = "appearance.artworkPresentation"
        const val miniPlayer = "appearance.miniPlayerStyle"
        const val vinylTurns = "appearance.vinylTurns"
        const val hideControls = "appearance.hideControls"
        const val customThemes = "appearance.customThemes"
        const val customTheme = "appearance.customTheme"
        const val customPacks = "appearance.customPacks"
        const val customPack = "appearance.customPack"
        const val schedule = "appearance.themeSchedule"
        const val lowPowerOLED = "appearance.lowPowerOLED"
        const val appIcon = "appearance.appIcon"
        const val fonts = "appearance.fonts"
        const val lyrics = "appearance.lyrics"
        const val homeStudio = "appearance.homeStudio"
        const val lockScreen = "appearance.lockScreen"
        const val terminal = "appearance.terminal"
    }

    private var storage: VeloraStorage = MemoryStorage()

    private val _theme = MutableStateFlow(ThemeId.SYSTEM)
    private val _customAccent = MutableStateFlow(AppearanceTheme.defaultAccent)
    private val _homeStyle = MutableStateFlow(HomeStyle.default)
    private val _topPicksReel = MutableStateFlow(false)
    private val _playerStyle = MutableStateFlow(PlayerStyle.default)
    private val _library = MutableStateFlow(LibraryAppearance.STANDARD)
    private val _motion = MutableStateFlow(MotionIntensity.BALANCED)
    private val _glass = MutableStateFlow(GlassIntensity.STANDARD)
    private val _layoutColors = MutableStateFlow(false)
    private val _background = MutableStateFlow(AppBackground.DEFAULT)
    private val _tuning = MutableStateFlow(BackgroundTuning())
    private val _photoBlur = MutableStateFlow(0.4f)
    private val _experience = MutableStateFlow<ExperiencePack?>(null)
    private val _playerBackdrop = MutableStateFlow(0.85f)
    private val _liquidity = MutableStateFlow(0.5f)
    private val _motionObjects = MutableStateFlow(true)
    private val _progress = MutableStateFlow(ProgressOptions())
    private val _controlStyle = MutableStateFlow(ControlStyle.CLASSIC)
    private val _controlDensity = MutableStateFlow(ControlDensity.AUTOMATIC)
    private val _artwork = MutableStateFlow(ArtworkPresentation.AUTOMATIC)
    private val _miniPlayer = MutableStateFlow(MiniPlayerStyle.LIQUID_GLASS)
    private val _vinylTurns = MutableStateFlow(true)
    private val _hideControls = MutableStateFlow(false)
    private val _customThemes = MutableStateFlow<List<CustomTheme>>(emptyList())
    private val _customThemeId = MutableStateFlow<String?>(null)
    private val _customPacks = MutableStateFlow<List<CustomPack>>(emptyList())
    private val _customPackId = MutableStateFlow<String?>(null)
    private val _schedule = MutableStateFlow(ThemeSchedule())
    private val _lowPowerOLED = MutableStateFlow(false)
    private val _appIcon = MutableStateFlow("original")
    private val _fonts = MutableStateFlow(FontOptions())
    private val _lyrics = MutableStateFlow(LyricsOptions())
    private val _homeStudio = MutableStateFlow(HomeStudioConfig())
    private val _lockScreen = MutableStateFlow(LockScreenOptions())
    private val _terminal = MutableStateFlow(TerminalOptions())

    val theme: StateFlow<ThemeId> = _theme.asStateFlow()
    val customAccent: StateFlow<Rgb> = _customAccent.asStateFlow()
    val homeStyle: StateFlow<HomeStyle> = _homeStyle.asStateFlow()

    /** Top Picks drawn as the full-width Reel hero instead of the row of cards (iOS: TopPicksLook.reel). */
    val topPicksReel: StateFlow<Boolean> = _topPicksReel.asStateFlow()
    val playerStyle: StateFlow<PlayerStyle> = _playerStyle.asStateFlow()
    val library: StateFlow<LibraryAppearance> = _library.asStateFlow()
    val motion: StateFlow<MotionIntensity> = _motion.asStateFlow()
    val glass: StateFlow<GlassIntensity> = _glass.asStateFlow()
    val layoutColors: StateFlow<Boolean> = _layoutColors.asStateFlow()
    val background: StateFlow<AppBackground> = _background.asStateFlow()
    val tuning: StateFlow<BackgroundTuning> = _tuning.asStateFlow()
    /** My Photo: 0 (sharp) … 1 (frosted). */
    val photoBlur: StateFlow<Float> = _photoBlur.asStateFlow()
    val experience: StateFlow<ExperiencePack?> = _experience.asStateFlow()
    val playerBackdrop: StateFlow<Float> = _playerBackdrop.asStateFlow()
    /**
     * How liquid the app's liquid looks are (0…1): the glowing blob cards and pages, the liquid
     * backgrounds and the glass sheen. Low is calm and nearly still; high is wavy and glossy.
     */
    val liquidity: StateFlow<Float> = _liquidity.asStateFlow()
    /** Motion Objects: the small line illustrations in cards, headers and tiles (on by default, as on iOS). */
    val motionObjects: StateFlow<Boolean> = _motionObjects.asStateFlow()
    val progress: StateFlow<ProgressOptions> = _progress.asStateFlow()
    val controlStyle: StateFlow<ControlStyle> = _controlStyle.asStateFlow()
    val controlDensity: StateFlow<ControlDensity> = _controlDensity.asStateFlow()
    val artwork: StateFlow<ArtworkPresentation> = _artwork.asStateFlow()
    val miniPlayer: StateFlow<MiniPlayerStyle> = _miniPlayer.asStateFlow()
    val vinylTurns: StateFlow<Boolean> = _vinylTurns.asStateFlow()
    /** Player Customisation's Hide Controls: the transport fades away until the screen is tapped. */
    val hideControls: StateFlow<Boolean> = _hideControls.asStateFlow()
    val customThemes: StateFlow<List<CustomTheme>> = _customThemes.asStateFlow()
    val customThemeId: StateFlow<String?> = _customThemeId.asStateFlow()
    val customPacks: StateFlow<List<CustomPack>> = _customPacks.asStateFlow()
    val customPackId: StateFlow<String?> = _customPackId.asStateFlow()
    val schedule: StateFlow<ThemeSchedule> = _schedule.asStateFlow()
    val lowPowerOLED: StateFlow<Boolean> = _lowPowerOLED.asStateFlow()
    /** The launcher icon chosen in App Icon (the phone app switches its activity alias). */
    val appIcon: StateFlow<String> = _appIcon.asStateFlow()
    /** Font Studio: the interface's face and size, and the song titles'. */
    val fonts: StateFlow<FontOptions> = _fonts.asStateFlow()
    /** Lyrics Style Studio: the lyrics layout and everything it set. */
    val lyrics: StateFlow<LyricsOptions> = _lyrics.asStateFlow()
    /** Home Studio: the listener's own Home, section by section. On, it replaces the layout's feed. */
    val homeStudio: StateFlow<HomeStudioConfig> = _homeStudio.asStateFlow()
    /** Lock Screen Studio: the look of the media notification's artwork, apart from the player's. */
    val lockScreen: StateFlow<LockScreenOptions> = _lockScreen.asStateFlow()
    /** Terminal Studio: how every terminal layout looks. */
    val terminal: StateFlow<TerminalOptions> = _terminal.asStateFlow()

    /** Battery Saver, kept current by the phone app. Pure OLED Black follows it when asked. */
    val powerSave = MutableStateFlow(false)
    /**
     * The phone is hot (PowerManager thermal status MODERATE or worse; charging often gets it there).
     * Decorative motion (the turning record, the canvas) holds still, as under Battery Saver, so the
     * throttled CPU and GPU go to scrolling and the player. The theme does not change for it.
     */
    val thermalHot = MutableStateFlow(false)
    /** Moves when the schedule's period changes, so the theme re-resolves. Minutes after midnight. */
    val clockMinute = MutableStateFlow(12 * 60)

    /** Reads every choice from [store]. Called once, before the first frame. */
    fun attach(store: VeloraStorage) {
        storage = store
        val s = store
        _theme.value = ThemeId.stored(s.get(Key.theme))
        _customAccent.value = s.get(Key.customAccent)?.let(Rgb::parse) ?: AppearanceTheme.defaultAccent
        _homeStyle.value = HomeStyle.stored(s.get(Key.homeStyle))
        _topPicksReel.value = s.get(Key.topPicksReel) == "reel"
        _playerStyle.value = PlayerStyle.stored(s.get(Key.playerStyle))
        _library.value = LibraryAppearance.STANDARD
        _motion.value = MotionIntensity.stored(s.get(Key.motion))
        _glass.value = GlassIntensity.stored(s.get(Key.glass))
        _layoutColors.value = s.get(Key.layoutColors) == "true"
        _background.value = AppBackground.stored(s.get(Key.background))
        _photoBlur.value = s.get(Key.photoBlur)?.toFloatOrNull()?.coerceIn(0f, 1f) ?: 0.4f
        _tuning.value = BackgroundTuning(
            brightness = s.get(Key.brightness)?.toFloatOrNull()?.coerceIn(BackgroundTuning.brightnessRange) ?: 1f,
            intensity = s.get(Key.intensity)?.toFloatOrNull()?.coerceIn(BackgroundTuning.intensityRange) ?: 0.7f,
        )
        _experience.value = ExperiencePack.stored(s.get(Key.experience))
        _playerBackdrop.value = s.get(Key.playerBackdrop)?.toFloatOrNull()?.coerceIn(0.3f, 1f) ?: 0.85f
        _liquidity.value = s.get(Key.liquidity)?.toFloatOrNull()?.coerceIn(0f, 1f) ?: 0.5f
        _motionObjects.value = s.get(Key.motionObjects) != "false"
        _progress.value = decode(s.get(Key.progress), ProgressOptions()).sanitised()
        _controlStyle.value = ControlStyle.stored(s.get(Key.controlStyle))
        _controlDensity.value = ControlDensity.stored(s.get(Key.controlDensity))
        _artwork.value = ArtworkPresentation.stored(s.get(Key.artwork))
        _miniPlayer.value = MiniPlayerStyle.stored(s.get(Key.miniPlayer))
        _vinylTurns.value = s.get(Key.vinylTurns) != "false"
        // Like iOS's immersive player, Hide Controls lasts until a tap or the next launch.
        _hideControls.value = false
        _customThemes.value = decode(s.get(Key.customThemes), emptyList<CustomTheme>()).map { it.sanitised() }
        _customThemeId.value = s.get(Key.customTheme)?.takeIf { it.isNotEmpty() }
        _customPacks.value = decode(s.get(Key.customPacks), emptyList<CustomPack>()).map { it.sanitised() }
        _customPackId.value = s.get(Key.customPack)?.takeIf { it.isNotEmpty() }
        _schedule.value = decode(s.get(Key.schedule), ThemeSchedule())
        _lowPowerOLED.value = s.get(Key.lowPowerOLED) == "true"
        _appIcon.value = s.get(Key.appIcon) ?: "original"
        _fonts.value = decode(s.get(Key.fonts), FontOptions()).sanitised()
        _lyrics.value = decode(s.get(Key.lyrics), LyricsOptions()).sanitised()
        _homeStudio.value = HomeStudioConfig.decode(json, s.get(Key.homeStudio))
        _lockScreen.value = decode(s.get(Key.lockScreen), LockScreenOptions()).sanitised()
        _terminal.value = decode(s.get(Key.terminal), TerminalOptions())
    }

    private inline fun <reified T> decode(text: String?, fallback: T): T =
        text?.let { runCatching { json.decodeFromString<T>(it) }.getOrNull() } ?: fallback

    private inline fun <reified T> encode(value: T): String = json.encodeToString(value)

    // MARK: Setters. Each saves at once, so a choice survives the process being killed.

    fun setTheme(v: ThemeId) { _theme.value = v; storage.put(Key.theme, v.raw); refreshPack() }
    fun setCustomAccent(v: Rgb) { _customAccent.value = v; storage.put(Key.customAccent, v.hex) }
    fun setTopPicksReel(v: Boolean) { _topPicksReel.value = v; storage.put(Key.topPicksReel, if (v) "reel" else "cards") }
    fun setHomeStyle(v: HomeStyle) { _homeStyle.value = v; storage.put(Key.homeStyle, v.raw); refreshPack(); leaveHomeStudio() }
    fun setHomeStudio(v: HomeStudioConfig) { val o = v.sanitised(); _homeStudio.value = o; storage.put(Key.homeStudio, encode(o)) }
    /** Picking a layout puts it on Home: the custom Home steps aside. */
    private fun leaveHomeStudio() { if (_homeStudio.value.enabled) setHomeStudio(_homeStudio.value.copy(enabled = false)) }
    fun setPlayerStyle(v: PlayerStyle) { _playerStyle.value = v; storage.put(Key.playerStyle, v.raw); refreshPack() }
    /** Library has one layout, as on iOS: whatever is asked for, Standard is kept. */
    fun setLibrary(v: LibraryAppearance) { _library.value = LibraryAppearance.STANDARD; storage.put(Key.library, LibraryAppearance.STANDARD.raw); refreshPack() }
    fun setMotion(v: MotionIntensity) { _motion.value = v; storage.put(Key.motion, v.raw) }
    fun setGlass(v: GlassIntensity) { _glass.value = v; storage.put(Key.glass, v.raw); refreshPack() }
    fun setLayoutColors(v: Boolean) { _layoutColors.value = v; storage.put(Key.layoutColors, v.toString()) }
    fun setPhotoBlur(v: Float) { _photoBlur.value = v.coerceIn(0f, 1f); storage.put(Key.photoBlur, _photoBlur.value.toString()) }
    fun setBackground(v: AppBackground) { _background.value = v; storage.put(Key.background, v.raw); refreshPack() }
    fun setTuning(v: BackgroundTuning) {
        val t = BackgroundTuning(v.brightness.coerceIn(BackgroundTuning.brightnessRange), v.intensity.coerceIn(BackgroundTuning.intensityRange))
        _tuning.value = t
        storage.put(Key.brightness, t.brightness.toString())
        storage.put(Key.intensity, t.intensity.toString())
    }
    fun setMotionObjects(v: Boolean) { _motionObjects.value = v; storage.put(Key.motionObjects, v.toString()) }
    fun setLiquidity(v: Float) { _liquidity.value = v.coerceIn(0f, 1f); storage.put(Key.liquidity, _liquidity.value.toString()) }
    fun setPlayerBackdrop(v: Float) { _playerBackdrop.value = v.coerceIn(0.3f, 1f); storage.put(Key.playerBackdrop, _playerBackdrop.value.toString()) }
    fun setProgress(v: ProgressOptions) { val o = v.sanitised(); _progress.value = o; storage.put(Key.progress, encode(o)) }
    fun setControlStyle(v: ControlStyle) { _controlStyle.value = v; storage.put(Key.controlStyle, v.raw) }
    fun setControlDensity(v: ControlDensity) { _controlDensity.value = v; storage.put(Key.controlDensity, v.raw) }
    fun setArtwork(v: ArtworkPresentation) { _artwork.value = v; storage.put(Key.artwork, v.raw) }
    fun setMiniPlayer(v: MiniPlayerStyle) { _miniPlayer.value = v; storage.put(Key.miniPlayer, v.raw) }
    fun setVinylTurns(v: Boolean) { _vinylTurns.value = v; storage.put(Key.vinylTurns, v.toString()) }
    fun setHideControls(v: Boolean) { _hideControls.value = v; storage.put(Key.hideControls, v.toString()) }
    fun setSchedule(v: ThemeSchedule) { _schedule.value = v; storage.put(Key.schedule, encode(v)) }
    fun setLowPowerOLED(v: Boolean) { _lowPowerOLED.value = v; storage.put(Key.lowPowerOLED, v.toString()) }
    fun setAppIcon(v: String) { _appIcon.value = v; storage.put(Key.appIcon, v) }
    fun setFonts(v: FontOptions) { val o = v.sanitised(); _fonts.value = o; storage.put(Key.fonts, encode(o)) }
    fun setLyrics(v: LyricsOptions) { val o = v.sanitised(); _lyrics.value = o; storage.put(Key.lyrics, encode(o)) }
    fun setLockScreen(v: LockScreenOptions) { val o = v.sanitised(); _lockScreen.value = o; storage.put(Key.lockScreen, encode(o)) }

    fun setTerminal(v: TerminalOptions) { _terminal.value = v; storage.put(Key.terminal, encode(v)) }

    fun RetroStyle.matchesStore(): Boolean =
        _homeStyle.value == home && _playerStyle.value == player && _library.value == library && _theme.value == theme

    /** A whole retro look. The player, Library and bars take the Home layout's colours. */
    fun apply(style: RetroStyle) {
        setTheme(style.theme)
        setBackground(AppBackground.THEME_CANVAS)
        setHomeStyle(style.home)
        setPlayerStyle(style.player)
        setLibrary(style.library)
        setMiniPlayer(MiniPlayerStyle.LIQUID_GLASS)
        setTerminal(_terminal.value.copy(phosphor = TerminalPhosphor.LAYOUT, matchesBars = true))
        setLayoutColors(false)
        setExperience(null)
        setCustomPackId(null)
    }

    private fun setExperience(v: ExperiencePack?) { _experience.value = v; storage.put(Key.experience, v?.raw ?: "") }

    /** A pack shows as applied only while every part still matches it. */
    private fun refreshPack() {
        _experience.value?.let { if (!it.matchesStore()) setExperience(null) }
    }

    fun ExperiencePack.matchesStore(): Boolean =
        _theme.value == theme && _background.value == background && _homeStyle.value == home &&
            _playerStyle.value == player && _library.value == library && _glass.value == glass

    /** Sets every part of a built-in pack. Layout colours go off so the layouts draw in the pack's theme. */
    fun apply(pack: ExperiencePack) {
        _theme.value = pack.theme; storage.put(Key.theme, pack.theme.raw)
        _background.value = pack.background; storage.put(Key.background, pack.background.raw)
        _homeStyle.value = pack.home; storage.put(Key.homeStyle, pack.home.raw); leaveHomeStudio()
        _playerStyle.value = pack.player; storage.put(Key.playerStyle, pack.player.raw)
        _library.value = pack.library; storage.put(Key.library, pack.library.raw)
        _glass.value = pack.glass; storage.put(Key.glass, pack.glass.raw)
        DesignLine.entries.firstOrNull { it.home == pack.home }?.let { setMiniPlayer(it.miniPlayer) }
        setLayoutColors(false)
        setExperience(pack)
        setCustomPackId(null)
    }

    /**
     * The Random card beside the packs (iOS: RandomLook): each press puts a new look together from the
     * built-in parts, every part different from the one showing. System, Adaptive and Custom Accent are
     * left out: they follow the phone, the artwork or the person's own colours.
     */
    fun applyRandom(random: kotlin.random.Random = kotlin.random.Random.Default) {
        fun <T> pick(all: List<T>, current: T): T = all.filter { it != current }.randomOrNull(random) ?: current
        val theme = pick(RANDOM_THEMES, _theme.value)
        val background = pick(AppBackground.entries.filter { it != AppBackground.MY_PHOTO || VeloraPhoto.image.value != null }, _background.value)
        val home = pick(HomeStyle.gallery, _homeStyle.value)
        val player = pick(PlayerStyle.entries, _playerStyle.value)
        val library = LibraryAppearance.STANDARD
        _theme.value = theme; storage.put(Key.theme, theme.raw)
        _background.value = background; storage.put(Key.background, background.raw)
        _homeStyle.value = home; storage.put(Key.homeStyle, home.raw); leaveHomeStudio()
        _playerStyle.value = player; storage.put(Key.playerStyle, player.raw)
        _library.value = library; storage.put(Key.library, library.raw)
        setLayoutColors(false)
        setExperience(null)
        setCustomPackId(null)
    }

    val RANDOM_THEMES: List<ThemeId> = ThemeId.entries.filter { it !in setOf(ThemeId.SYSTEM, ThemeId.ADAPTIVE, ThemeId.CUSTOM, ThemeId.STUDIO) }

    // MARK: Custom themes

    /** The theme the studio slot uses: the chosen one, else the first saved. */
    val customTheme: CustomTheme? get() = _customThemes.value.firstOrNull { it.id == _customThemeId.value } ?: _customThemes.value.firstOrNull()

    fun saveCustomTheme(theme: CustomTheme, use: Boolean = true) {
        val t = theme.sanitised()
        val list = _customThemes.value
        _customThemes.value = if (list.any { it.id == t.id }) list.map { if (it.id == t.id) t else it } else list + t
        storage.put(Key.customThemes, encode(_customThemes.value))
        if (use) {
            _customThemeId.value = t.id; storage.put(Key.customTheme, t.id)
            setTheme(ThemeId.STUDIO)
        }
    }

    fun useCustomTheme(id: String) {
        _customThemeId.value = id; storage.put(Key.customTheme, id)
        setTheme(ThemeId.STUDIO)
    }

    fun deleteCustomTheme(id: String) {
        _customThemes.value = _customThemes.value.filterNot { it.id == id }
        storage.put(Key.customThemes, encode(_customThemes.value))
        if (_customThemeId.value == id) {
            _customThemeId.value = null; storage.put(Key.customTheme, null)
            if (_theme.value == ThemeId.STUDIO && _customThemes.value.isEmpty()) setTheme(ThemeId.SYSTEM)
        }
    }

    // MARK: Custom packs

    /** The current look, as a pack the person can save. */
    fun currentAsPack(name: String) = CustomPack(
        name = name, theme = _theme.value.raw,
        customTheme = if (_theme.value == ThemeId.STUDIO) customTheme?.id else null,
        background = _background.value.raw, home = _homeStyle.value.raw, library = _library.value.raw,
        player = _playerStyle.value.raw, progress = _progress.value, controls = _controlStyle.value.raw,
        density = _controlDensity.value.raw, miniPlayer = _miniPlayer.value.raw, artwork = _artwork.value.raw,
        glass = _glass.value.raw,
        fonts = _fonts.value, lyrics = _lyrics.value, lockScreen = _lockScreen.value,
    ).sanitised()

    fun saveCustomPack(pack: CustomPack) {
        val p = pack.sanitised()
        val list = _customPacks.value
        _customPacks.value = if (list.any { it.id == p.id }) list.map { if (it.id == p.id) p else it } else list + p
        storage.put(Key.customPacks, encode(_customPacks.value))
    }

    fun deleteCustomPack(id: String) {
        _customPacks.value = _customPacks.value.filterNot { it.id == id }
        storage.put(Key.customPacks, encode(_customPacks.value))
        if (_customPackId.value == id) setCustomPackId(null)
    }

    private fun setCustomPackId(id: String?) { _customPackId.value = id; storage.put(Key.customPack, id ?: "") }

    fun applyCustomPack(pack: CustomPack) {
        pack.customTheme?.let { id -> if (_customThemes.value.any { it.id == id }) { _customThemeId.value = id; storage.put(Key.customTheme, id) } }
        setTheme(ThemeId.stored(pack.theme))
        setBackground(AppBackground.stored(pack.background))
        setHomeStyle(HomeStyle.stored(pack.home))
        setLibrary(LibraryAppearance.stored(pack.library))
        setPlayerStyle(PlayerStyle.stored(pack.player))
        setProgress(pack.progress)
        setControlStyle(ControlStyle.stored(pack.controls))
        setControlDensity(ControlDensity.stored(pack.density))
        setMiniPlayer(MiniPlayerStyle.stored(pack.miniPlayer))
        setArtwork(ArtworkPresentation.stored(pack.artwork))
        setGlass(GlassIntensity.stored(pack.glass))
        // A pack saved before the studios carries no fonts or lyrics, and leaves them as they are.
        pack.fonts?.let(::setFonts)
        pack.lyrics?.let(::setLyrics)
        pack.lockScreen?.let(::setLockScreen)
        setExperience(null)
        setCustomPackId(pack.id)
    }

    // MARK: Import and export

    fun exportJson(themes: List<CustomTheme> = _customThemes.value, packs: List<CustomPack> = _customPacks.value): String =
        encode(AppearanceArchive(themes = themes, packs = packs))

    sealed class ImportResult {
        data class Imported(val themes: Int, val packs: Int) : ImportResult()
        data class Failed(val message: String) : ImportResult()
    }

    /** Reads a file, giving every theme and pack a new identity so nothing already saved is replaced. */
    fun decodeArchive(text: String): AppearanceArchive {
        val archive = runCatching { json.decodeFromString<AppearanceArchive>(text) }.getOrNull()
            ?: throw IllegalArgumentException("That file isn't a VELORA appearance file.")
        require(archive.kind == AppearanceArchive.KIND) { "That file isn't a VELORA appearance file." }
        require(archive.version <= AppearanceArchive.VERSION) { "That file was made by a newer VELORA." }
        val newIds = mutableMapOf<String, String>()
        val themes = archive.themes.map { t ->
            val fresh = CustomTheme.newId()
            newIds[t.id] = fresh
            t.sanitised().copy(id = fresh)
        }
        val packs = archive.packs.map { p -> p.sanitised().copy(id = CustomTheme.newId(), customTheme = p.customTheme?.let { newIds[it] }) }
        return archive.copy(themes = themes, packs = packs)
    }

    fun importJson(text: String): ImportResult = try {
        val a = decodeArchive(text)
        a.themes.forEach { saveCustomTheme(it, use = false) }
        a.packs.forEach { saveCustomPack(it) }
        ImportResult.Imported(a.themes.size, a.packs.size)
    } catch (e: IllegalArgumentException) {
        ImportResult.Failed(e.message ?: "That file isn't a VELORA appearance file.")
    }

    // MARK: The theme in use

    /** Battery Saver's OLED override first, then the schedule, then the chosen theme. */
    fun activeTheme(): ThemeId = when {
        _lowPowerOLED.value && powerSave.value -> ThemeId.OLED
        _schedule.value.enabled -> ThemeId.stored(_schedule.value.themeValue(clockMinute.value))
        else -> _theme.value
    }

    // MARK: Reset by category

    fun resetThemes() { setTheme(ThemeId.SYSTEM); setCustomAccent(AppearanceTheme.defaultAccent); setSchedule(ThemeSchedule()); setLowPowerOLED(false) }
    fun resetBackgrounds() { setBackground(AppBackground.DEFAULT); setTuning(BackgroundTuning()); setPhotoBlur(0.4f); setLiquidity(0.5f) }
    fun resetLayouts() { setHomeStyle(HomeStyle.default); setHomeStudio(HomeStudioConfig()); setLibrary(LibraryAppearance.STANDARD); setLayoutColors(false) }
    fun resetPlayerLayouts() { setPlayerStyle(PlayerStyle.default); setPlayerBackdrop(0.85f); setLiquidity(0.5f); setVinylTurns(true) }
    fun resetProgress() = setProgress(ProgressOptions())
    fun resetFonts() = setFonts(FontOptions())
    fun resetLyrics() = setLyrics(LyricsOptions())
    fun resetLockScreen() = setLockScreen(LockScreenOptions())
    fun resetControls() { setControlStyle(ControlStyle.CLASSIC); setControlDensity(ControlDensity.AUTOMATIC); setArtwork(ArtworkPresentation.AUTOMATIC); setHideControls(false) }

    /** Back to the defaults. Saved custom themes and packs are the person's work: a reset never deletes them. */
    fun resetAll() {
        resetThemes(); resetBackgrounds(); resetLayouts(); resetPlayerLayouts(); resetProgress(); resetControls()
        setMotion(MotionIntensity.BALANCED); setGlass(GlassIntensity.STANDARD); setMiniPlayer(MiniPlayerStyle.LIQUID_GLASS)
        resetFonts(); resetLyrics(); resetLockScreen()
        setTerminal(TerminalOptions())
        setExperience(null); setCustomPackId(null)
    }
}
