package com.music.bitchord.ui.velora

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Font Studio and Lyrics Style Studio (iOS: TypeAndLyricsModels.swift). The JSON is the same on
// both platforms, so a pack exported on one opens on the other; an unknown value falls back to the
// default (the store's Json coerces it).

@Serializable
enum class FontFamilyChoice(val title: String) {
    @SerialName("modern") MODERN("Modern"),
    @SerialName("minimal") MINIMAL("Minimal"),
    @SerialName("rounded") ROUNDED("Rounded"),
    @SerialName("editorial") EDITORIAL("Editorial"),
    @SerialName("serif") SERIF("Serif"),
    @SerialName("futuristic") FUTURISTIC("Futuristic"),
    @SerialName("mono") MONO("Mono");

    /** The face behind the name on this platform (the phone's own faces: nothing is downloaded). */
    val faceName: String get() = VeloraFonts.faceName(this)
    val family: FontFamily get() = VeloraFonts.family(this)
}

@Serializable
enum class FontWeightChoice(val title: String, val weight: FontWeight) {
    @SerialName("light") LIGHT("Light", FontWeight.Light),
    @SerialName("regular") REGULAR("Regular", FontWeight.Normal),
    @SerialName("medium") MEDIUM("Medium", FontWeight.Medium),
    @SerialName("semibold") SEMIBOLD("Semibold", FontWeight.SemiBold),
    @SerialName("bold") BOLD("Bold", FontWeight.Bold),
    @SerialName("heavy") HEAVY("Heavy", FontWeight.ExtraBold),
}

/**
 * Where the families come from. The shared code knows only the generic ones; the phone app plugs in
 * its own (SF Pro Display, Google Sans, the device's condensed and serif faces) at start.
 */
object VeloraFonts {
    var resolve: (FontFamilyChoice) -> FontFamily = { generic(it) }
    var names: (FontFamilyChoice) -> String = { genericName(it) }

    fun family(choice: FontFamilyChoice) = resolve(choice)
    fun faceName(choice: FontFamilyChoice) = names(choice)

    fun generic(choice: FontFamilyChoice): FontFamily = when (choice) {
        FontFamilyChoice.MODERN, FontFamilyChoice.MINIMAL, FontFamilyChoice.ROUNDED, FontFamilyChoice.FUTURISTIC -> FontFamily.SansSerif
        FontFamilyChoice.EDITORIAL, FontFamilyChoice.SERIF -> FontFamily.Serif
        FontFamilyChoice.MONO -> FontFamily.Monospace
    }

    fun genericName(choice: FontFamilyChoice): String = when (choice) {
        FontFamilyChoice.MODERN -> "Sans"
        FontFamilyChoice.MINIMAL -> "Sans Light"
        FontFamilyChoice.ROUNDED -> "Sans"
        FontFamilyChoice.EDITORIAL -> "Serif"
        FontFamilyChoice.SERIF -> "Serif"
        FontFamilyChoice.FUTURISTIC -> "Sans"
        FontFamilyChoice.MONO -> "Mono"
    }
}

@Serializable
data class FontOptions(
    val ui: FontFamilyChoice = FontFamilyChoice.MODERN,
    /** The interface's text size, a step against the phone's own font size (-2…+2). */
    val uiSize: Int = 0,
    val titles: FontFamilyChoice = FontFamilyChoice.MODERN,
    val titleScale: Double = 1.0,
    val titleWeight: FontWeightChoice = FontWeightChoice.BOLD,
) {
    fun sanitised() = copy(uiSize = uiSize.coerceIn(-2, 2), titleScale = titleScale.coerceIn(0.8, 1.3))

    /** Whether the titles differ from the app's own, so an untouched studio changes nothing. */
    val titlesCustomised: Boolean get() = titles != FontFamilyChoice.MODERN || titleScale != 1.0 || titleWeight != FontWeightChoice.BOLD

    /** The font scale the interface is drawn at: 8% a step. */
    val uiScale: Float get() = 1f + 0.08f * uiSize.coerceIn(-2, 2)
}

@Serializable
enum class LyricsLayout(val title: String, val summary: String) {
    @SerialName("appleMusic") APPLE_MUSIC("Classic Sync", "Big bold lines, the sung one lit and the rest softly blurred."),
    @SerialName("cinematic") CINEMATIC("Cinematic", "Centred serif lines between letterbox bands, fading like subtitles."),
    @SerialName("minimal") MINIMAL("Minimal", "Small, light and quiet: no glow, no blur, just the words."),
    @SerialName("karaoke") KARAOKE("Karaoke", "Centred and rounded, each word filling in your accent as it is sung."),
    @SerialName("floatingGlass") FLOATING_GLASS("Floating Glass", "The sung line rides on a pane of glass."),
    @SerialName("typography") TYPOGRAPHY("Typography", "Editorial type set large and tight, like a poster."),
    @SerialName("immersive") IMMERSIVE("Immersive", "Huge centred lines on black; only the lines around the singing show.");

    /** Every option as the layout was designed (the same values as iOS). */
    val preset: LyricsOptions
        get() = when (this) {
            APPLE_MUSIC -> LyricsOptions()
            CINEMATIC -> LyricsOptions(this, FontFamilyChoice.SERIF, FontWeightChoice.SEMIBOLD, 0.9, LyricsAlign.CENTRE, LyricsHighlight.BRIGHT, LyricsSpacing.AIRY, LyricsBackdrop.LETTERBOX, LyricsTransition.FADE)
            MINIMAL -> LyricsOptions(this, FontFamilyChoice.MINIMAL, FontWeightChoice.MEDIUM, 0.72, LyricsAlign.LEADING, LyricsHighlight.BRIGHT, LyricsSpacing.COMPACT, LyricsBackdrop.ARTWORK, LyricsTransition.STILL)
            KARAOKE -> LyricsOptions(this, FontFamilyChoice.ROUNDED, FontWeightChoice.HEAVY, 0.95, LyricsAlign.CENTRE, LyricsHighlight.ACCENT, LyricsSpacing.STANDARD, LyricsBackdrop.DIM, LyricsTransition.SCALE)
            FLOATING_GLASS -> LyricsOptions(this, FontFamilyChoice.MODERN, FontWeightChoice.BOLD, 0.85, LyricsAlign.LEADING, LyricsHighlight.GLOW, LyricsSpacing.AIRY, LyricsBackdrop.GLASS, LyricsTransition.SMOOTH)
            TYPOGRAPHY -> LyricsOptions(this, FontFamilyChoice.EDITORIAL, FontWeightChoice.BOLD, 1.2, LyricsAlign.LEADING, LyricsHighlight.BRIGHT, LyricsSpacing.COMPACT, LyricsBackdrop.ARTWORK, LyricsTransition.SMOOTH)
            IMMERSIVE -> LyricsOptions(this, FontFamilyChoice.MODERN, FontWeightChoice.HEAVY, 1.25, LyricsAlign.CENTRE, LyricsHighlight.GLOW, LyricsSpacing.AIRY, LyricsBackdrop.SOLID, LyricsTransition.SCALE)
        }
}

@Serializable
enum class LyricsAlign(val title: String) {
    @SerialName("leading") LEADING("Left"),
    @SerialName("centre") CENTRE("Centre"),
    @SerialName("trailing") TRAILING("Right"),
}

@Serializable
enum class LyricsHighlight(val title: String) {
    @SerialName("glow") GLOW("Glow"),
    @SerialName("accent") ACCENT("Accent colour"),
    @SerialName("bright") BRIGHT("Bright only"),
}

@Serializable
enum class LyricsSpacing(val title: String, val lineFactor: Float, val gapDp: Float) {
    @SerialName("compact") COMPACT("Compact", 0.9f, 0f),
    @SerialName("standard") STANDARD("Standard", 1f, 0f),
    @SerialName("airy") AIRY("Airy", 1.08f, 14f),
}

@Serializable
enum class LyricsBackdrop(val title: String) {
    @SerialName("artwork") ARTWORK("Artwork"),
    @SerialName("dim") DIM("Dimmed"),
    @SerialName("glass") GLASS("Glass pane"),
    @SerialName("letterbox") LETTERBOX("Letterbox"),
    @SerialName("solid") SOLID("Black"),
}

@Serializable
enum class LyricsTransition(val title: String) {
    @SerialName("smooth") SMOOTH("Smooth scroll"),
    @SerialName("fade") FADE("Fade"),
    @SerialName("scale") SCALE("Zoom"),
    @SerialName("still") STILL("Still");

    /** Lines away from the singing blur (Smooth only). */
    val blurs: Boolean get() = this == SMOOTH

    /** The row's scale for the transition, from the panel's own. */
    fun scale(standard: Float, active: Boolean): Float = when (this) {
        SMOOTH -> standard
        FADE, STILL -> 1f
        SCALE -> if (active) 1f else 0.86f
    }
}

@Serializable
data class LyricsOptions(
    val layout: LyricsLayout = LyricsLayout.APPLE_MUSIC,
    val font: FontFamilyChoice = FontFamilyChoice.MODERN,
    val weight: FontWeightChoice = FontWeightChoice.HEAVY,
    val scale: Double = 1.0,
    val align: LyricsAlign = LyricsAlign.LEADING,
    val highlight: LyricsHighlight = LyricsHighlight.GLOW,
    val spacing: LyricsSpacing = LyricsSpacing.STANDARD,
    val backdrop: LyricsBackdrop = LyricsBackdrop.ARTWORK,
    val transition: LyricsTransition = LyricsTransition.SMOOTH,
) {
    fun sanitised() = copy(scale = scale.coerceIn(0.65, 1.35))

    /** Whether the options are still the layout's own, untouched. */
    val isPreset: Boolean get() = this == layout.preset

    /** How far the lines either side of the sung one fade, by layout. */
    val dimFalloff: Double get() = when (layout) {
        LyricsLayout.IMMERSIVE -> 0.35
        LyricsLayout.MINIMAL -> 0.75
        else -> 1.0
    }

    /** A line's brightness, faded further away from the singing in the layouts that ask for it. */
    fun dimmed(alpha: Float, active: Boolean): Float =
        if (active || dimFalloff >= 1.0) alpha else Math.pow(alpha.toDouble(), 1.0 / dimFalloff).toFloat()
}

/** A song title in Font Studio's title face: the place's own style until the person sets one. */
fun TextStyle.songTitle(fonts: FontOptions): TextStyle =
    if (!fonts.titlesCustomised) this
    else copy(fontFamily = fonts.titles.family, fontWeight = fonts.titleWeight.weight, fontSize = fontSize * fonts.titleScale.toFloat())

/** [songTitle] with the store's current choice. */
@Composable
fun TextStyle.songTitle(): TextStyle = songTitle(VeloraAppearance.fonts.collectAsState().value)
