package com.music.bitchord.ui.velora

import kotlin.math.roundToInt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.ui.theme.rememberArtworkPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.Calendar

/** The playing cover, published by the app shell for Adaptive Artwork and the Artwork Adaptive background. */
object VeloraNowPlaying {
    val artworkUrl = MutableStateFlow<String?>(null)
}

/** Everything the window draws with, resolved once from the one appearance store. */
@Immutable
data class VeloraWindowState(
    val theme: AppearanceTheme,
    val dark: Boolean,
    val background: BackgroundSpec,
    val tokens: VeloraTokens,
    val glass: GlassIntensity,
)

/**
 * Resolves the theme the whole app draws in: Battery Saver's OLED override, then the day/night
 * schedule, then the chosen theme. [upstreamDark] is the upstream Theme setting (System / Light /
 * Dark), which decides for the System theme; a pinned theme (Light, the dark themes) wins.
 */
@Composable
fun rememberVeloraWindow(upstreamDark: Boolean): VeloraWindowState {
    val chosen by VeloraAppearance.theme.collectAsStateWithLifecycle()
    val customAccent by VeloraAppearance.customAccent.collectAsStateWithLifecycle()
    val customThemes by VeloraAppearance.customThemes.collectAsStateWithLifecycle()
    val customThemeId by VeloraAppearance.customThemeId.collectAsStateWithLifecycle()
    val schedule by VeloraAppearance.schedule.collectAsStateWithLifecycle()
    val lowPowerOLED by VeloraAppearance.lowPowerOLED.collectAsStateWithLifecycle()
    val powerSave by VeloraAppearance.powerSave.collectAsStateWithLifecycle()
    val minute by VeloraAppearance.clockMinute.collectAsStateWithLifecycle()
    val background by VeloraAppearance.background.collectAsStateWithLifecycle()
    val tuning by VeloraAppearance.tuning.collectAsStateWithLifecycle()
    val glass by VeloraAppearance.glass.collectAsStateWithLifecycle()
    val art by VeloraNowPlaying.artworkUrl.collectAsStateWithLifecycle()
    val photo by VeloraPhoto.image.collectAsStateWithLifecycle()
    val photoBlur by VeloraAppearance.photoBlur.collectAsStateWithLifecycle()
    val liquidity by VeloraAppearance.liquidity.collectAsStateWithLifecycle()

    // Keeps the scheduled theme current: wakes once at the next change of period, never on a tick.
    LaunchedEffect(schedule) {
        while (schedule.enabled) {
            val now = Calendar.getInstance()
            val m = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            VeloraAppearance.clockMinute.value = m
            delay(schedule.minutesUntilChange(m) * 60_000L - now.get(Calendar.SECOND) * 1000L + 1000L)
        }
    }

    val active = when {
        lowPowerOLED && powerSave -> ThemeId.OLED
        schedule.enabled -> ThemeId.stored(schedule.themeValue(minute))
        else -> chosen
    }
    val studio = customThemes.firstOrNull { it.id == customThemeId } ?: customThemes.firstOrNull()
    val needsArt = active == ThemeId.ADAPTIVE || background.followsArtwork
    val palette = if (needsArt && art != null) rememberArtworkPalette(art, dark = true) else null
    val artPair = palette?.let { Rgb.of(it.background) to Rgb.of(it.accent) }
    val probe = AppearanceTheme.resolve(active, upstreamDark, customAccent, artPair, studio)
    val dark = when {
        background.forcesDark -> true
        probe.pinnedDark != null -> probe.pinnedDark
        else -> upstreamDark
    }
    val theme = if (active == ThemeId.SYSTEM) AppearanceTheme.resolve(active, dark) else probe
    // System keeps the upstream canvas: black in dark, white in light.
    val canvas = if (theme.id == ThemeId.SYSTEM) (if (dark) Color.Black else Color.White) else theme.canvasColor
    val spec = BackgroundSpec(
        background = background, tuning = tuning, accent = theme.accentColor, canvas = canvas, dark = dark,
        artwork = palette?.let { listOf(it.accent, it.wash, it.elevated) },
        artworkBase = palette?.let { Rgb.of(it.background).scaled(0.45).color },
        photo = photo.takeIf { background == AppBackground.MY_PHOTO },
        photoBlur = if (background == AppBackground.MY_PHOTO) photoBlur else 0f,
        liquidity = (liquidity * 20).roundToInt() / 20f,
    )
    return VeloraWindowState(theme, dark, spec, tokensFor(theme, glass, dark), glass)
}
