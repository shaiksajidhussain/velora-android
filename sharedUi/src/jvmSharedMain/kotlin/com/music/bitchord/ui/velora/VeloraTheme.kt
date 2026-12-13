package com.music.bitchord.ui.velora

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

/** An sRGB colour as plain numbers, so theme resolution stays pure and unit-testable. */
@Immutable
data class Rgb(val r: Double, val g: Double, val b: Double) {
    val luminance: Double get() = 0.2126 * r + 0.7152 * g + 0.0722 * b
    val color: Color get() = Color(r.toFloat().coerceIn(0f, 1f), g.toFloat().coerceIn(0f, 1f), b.toFloat().coerceIn(0f, 1f))
    val hex: String
        get() = "#%02X%02X%02X".format((r * 255).roundToInt().coerceIn(0, 255), (g * 255).roundToInt().coerceIn(0, 255), (b * 255).roundToInt().coerceIn(0, 255))

    fun scaled(f: Double, lift: Double = 0.0) = Rgb(minOf(1.0, r * f + lift), minOf(1.0, g * f + lift), minOf(1.0, b * f + lift))

    companion object {
        fun of(hex: Long) = Rgb(((hex shr 16) and 0xFF) / 255.0, ((hex shr 8) and 0xFF) / 255.0, (hex and 0xFF) / 255.0)
        fun of(color: Color) = Rgb(color.red.toDouble(), color.green.toDouble(), color.blue.toDouble())
        fun parse(text: String): Rgb? {
            val s = text.trim().trimStart('#').trim()
            if (s.length != 6) return null
            return s.toLongOrNull(16)?.let { of(it) }
        }
    }
}

/** The resolved colours around the content. Players draw dark over artwork; themes shape everything else. */
@Immutable
data class AppearanceTheme(
    val id: ThemeId,
    /** null follows the Theme setting (System); otherwise the scheme this theme pins. */
    val pinnedDark: Boolean?,
    val canvas: Rgb,
    val elevated: Rgb,
    val accent: Rgb,
    val studio: CustomTheme? = null,
) {
    val isDark: Boolean get() = canvas.luminance < 0.5
    val accentColor: Color get() = accent.color
    val canvasColor: Color get() = canvas.color
    val elevatedColor: Color get() = elevated.color
    val hairline: Color get() = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.1f)

    companion object {
        val defaultAccent = Rgb.of(0xFFB547)
        private fun dark(id: ThemeId, canvas: Long, elevated: Long, accent: Long) =
            AppearanceTheme(id, true, Rgb.of(canvas), Rgb.of(elevated), Rgb.of(accent))
        private fun light(id: ThemeId, canvas: Long, elevated: Long, accent: Long) =
            AppearanceTheme(id, false, Rgb.of(canvas), Rgb.of(elevated), Rgb.of(accent))

        val Dark = dark(ThemeId.DARK, 0x0A0A0C, 0x17171B, 0xFFB547)
        val Light = light(ThemeId.LIGHT, 0xF6F5F2, 0xFFFFFF, 0xC2410C)

        /**
         * Pure resolution, so the whole matrix is unit-testable.
         * @param systemIsDark whether the Theme setting renders dark (for System).
         * @param artwork the playing item's background and accent, for Adaptive; null falls back to Dark.
         */
        fun resolve(
            id: ThemeId,
            systemIsDark: Boolean,
            customAccent: Rgb? = null,
            artwork: Pair<Rgb, Rgb>? = null,
            studio: CustomTheme? = null,
        ): AppearanceTheme = when (id) {
            ThemeId.SYSTEM -> (if (systemIsDark) Dark else Light).copy(id = ThemeId.SYSTEM, pinnedDark = null)
            ThemeId.LIGHT -> Light
            ThemeId.DARK -> Dark
            ThemeId.OLED -> dark(ThemeId.OLED, 0x000000, 0x0E0E10, 0xFFB547)
            ThemeId.ADAPTIVE -> artwork?.let { (bg, accent) ->
                AppearanceTheme(ThemeId.ADAPTIVE, true, bg.scaled(0.55), bg.scaled(0.9, 0.04), accent)
            } ?: Dark.copy(id = ThemeId.ADAPTIVE)
            ThemeId.AMETHYST -> dark(id, 0x0D0716, 0x1B112B, 0xBF94FF)
            ThemeId.CRIMSON -> dark(id, 0x120609, 0x241017, 0xFF4D6D)
            ThemeId.OCEAN -> dark(id, 0x03121A, 0x0B2331, 0x3FD0E0)
            ThemeId.EMERALD -> dark(id, 0x04120C, 0x0C231A, 0x4ADE9A)
            ThemeId.AURORA_FLOW -> dark(id, 0x060914, 0x111A30, 0x6EE7B7)
            ThemeId.PORCELAIN -> light(id, 0xFAFAF8, 0xFFFFFF, 0x2B4C7E)
            ThemeId.CARBON -> dark(id, 0x111214, 0x1C1D20, 0xFF7A45)
            ThemeId.SOFT_SAGE -> light(id, 0xF1F4EF, 0xFFFFFF, 0x4A7354)
            ThemeId.SANDSTONE -> light(id, 0xF4EEE6, 0xFFFCF7, 0x8A5432)
            ThemeId.NORDIC -> light(id, 0xEEF1F4, 0xFFFFFF, 0x3B6E91)
            ThemeId.MIDNIGHT_INK -> dark(id, 0x0B1020, 0x151B2E, 0x8FB3FF)
            ThemeId.ROSE_QUARTZ -> light(id, 0xF8EFF0, 0xFFFFFF, 0xA04862)
            ThemeId.ESPRESSO -> dark(id, 0x17110D, 0x241B15, 0xD9A066)
            ThemeId.TITANIUM -> dark(id, 0x1D1F22, 0x2A2D31, 0xC8D1DC)
            ThemeId.TERMINAL_GREEN -> dark(id, 0x020A04, 0x0A1A0E, 0x3CFF7A)
            ThemeId.TERMINAL_AMBER -> dark(id, 0x140C00, 0x231700, 0xFFB000)
            ThemeId.TERMINAL_CYAN -> dark(id, 0x040B13, 0x0C1A27, 0x4DF3FF)
            ThemeId.TERMINAL_PAPER -> dark(id, 0x101010, 0x1C1C1C, 0xE4E4DC)
            ThemeId.TERMINAL_BEIGE -> light(id, 0xD9D5C7, 0xF4F2EA, 0x141414)
            ThemeId.TERMINAL_DOS -> dark(id, 0x0000A8, 0x14148F, 0xFFFF55)
            ThemeId.TERMINAL_MAGENTA -> dark(id, 0x12040F, 0x22101E, 0xFF8ADF)
            ThemeId.TERMINAL_GREEN_BAR -> light(id, 0xE8F2E4, 0xF7FBF5, 0x1F6B33)
            ThemeId.CUSTOM -> Dark.copy(id = ThemeId.CUSTOM, accent = customAccent ?: defaultAccent)
            ThemeId.DOT_DARK -> dark(id, 0x000000, 0x18181A, 0xFF3B41)
            ThemeId.DOT_LIGHT -> light(id, 0xEDEDEB, 0xFFFFFF, 0xC8161C)
            ThemeId.DOT_CRIMSON -> dark(id, 0x2A0507, 0x451013, 0xFF5A5E)
            ThemeId.DOT_SMOKE -> dark(id, 0x2A3036, 0x454C54, 0xFF5A5E)
            ThemeId.BRUTAL_BANANA -> light(id, 0xFFD93D, 0xFFFDF4, 0xFF5A36)
            ThemeId.BRUTAL_BLUE -> light(id, 0xB9D4FF, 0xFFFFFF, 0xD6258F)
            ThemeId.BRUTAL_CREAM -> light(id, 0xF6EFDF, 0xFFFFFF, 0x1F7A32)
            ThemeId.BRUTAL_NIGHT -> dark(id, 0x141414, 0x2A2A2A, 0xC6FF3D)
            ThemeId.STUDIO -> studio?.let {
                AppearanceTheme(ThemeId.STUDIO, it.isDark, it.canvas, Rgb.parse(it.card) ?: it.canvas, Rgb.parse(it.accent) ?: defaultAccent, it)
            } ?: Dark.copy(id = ThemeId.STUDIO)
        }
    }
}

/**
 * The Material colour scheme every upstream screen already reads, built from a VELORA theme.
 * System keeps the upstream app's own palette ([upstreamDark]/[upstreamLight]) so the default look
 * is unchanged; every other theme maps its canvas, surfaces, accent and text onto the scheme.
 */
fun AppearanceTheme.colorScheme(dark: Boolean, upstreamDark: ColorScheme, upstreamLight: ColorScheme): ColorScheme {
    if (id == ThemeId.SYSTEM) return if (dark) upstreamDark else upstreamLight
    val text = studio?.primaryText?.let(Rgb::parse)?.color ?: if (isDark) Color.White else Color(0xFF111114)
    val secondary = studio?.secondaryText?.let(Rgb::parse)?.color
        ?: if (isDark) Color.White.copy(alpha = 0.6f).compositeOn(canvasColor) else Color(0xFF6E6E73)
    val surfaceRgb = studio?.surface?.let(Rgb::parse) ?: canvas.scaled(1.0, if (isDark) 0.02 else 0.0)
    val accentOn = if (accent.luminance > 0.55) Color.Black else Color.White
    val outline = if (isDark) Color.White.copy(alpha = 0.14f).compositeOn(canvasColor) else Color.Black.copy(alpha = 0.1f).compositeOn(canvasColor)
    val base = if (isDark) upstreamDark else upstreamLight
    return base.copy(
        primary = accentColor,
        onPrimary = accentOn,
        secondary = accentColor,
        onSecondary = accentOn,
        tertiary = accentColor,
        background = canvasColor,
        onBackground = text,
        surface = surfaceRgb.color,
        onSurface = text,
        surfaceVariant = elevatedColor,
        onSurfaceVariant = secondary,
        surfaceContainer = elevatedColor,
        surfaceContainerHigh = elevatedColor,
        surfaceContainerHighest = elevatedColor,
        surfaceContainerLow = surfaceRgb.color,
        outline = outline,
        outlineVariant = outline,
    )
}

private fun Color.compositeOn(under: Color): Color {
    val a = alpha
    return Color(red * a + under.red * (1 - a), green * a + under.green * (1 - a), blue * a + under.blue * (1 - a))
}
