package com.music.bitchord.ui.velora

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** The VELORA theme in use, resolved once at the window root. */
val LocalVeloraTheme = compositionLocalOf { AppearanceTheme.resolve(ThemeId.SYSTEM, systemIsDark = true) }

/** Opens Lyrics Style over the player (the lyrics panel's "Aa" disc); null where the app offers none. */
val LocalOpenLyricsStyle = staticCompositionLocalOf<(() -> Unit)?> { null }

/** Whether a global background is showing behind the pages (they draw no canvas of their own then). */
val LocalGlobalBackground = staticCompositionLocalOf { false }

/** Page gutter, matching the upstream shelves. */
val VeloraGutter: Dp = 20.dp

/** What a themed surface is drawn with (iOS: AppearanceTokens), from the theme and the glass budget. */
@Immutable
data class VeloraTokens(
    val accent: Color,
    val cardFill: Color,
    val cardStroke: Color,
    val shadow: Color,
    val glow: Color,
    val corner: Dp,
    val cornerOverride: Dp?,
)

fun tokensFor(theme: AppearanceTheme, glass: GlassIntensity, dark: Boolean): VeloraTokens {
    val fill = when (glass) {
        GlassIntensity.REDUCED -> 1f
        GlassIntensity.STANDARD -> 0.82f
        GlassIntensity.RICH -> 0.62f
    }
    val elevated = if (theme.id == ThemeId.SYSTEM) (if (dark) Color(0xFF1C1C1E) else Color.White) else theme.elevatedColor
    theme.studio?.let { s ->
        val card = Rgb.parse(s.card)?.color ?: elevated
        val text = Rgb.parse(s.primaryText)?.color ?: if (theme.isDark) Color.White else Color.Black
        return VeloraTokens(
            accent = theme.accentColor, cardFill = card.copy(alpha = s.glassOpacity.toFloat()),
            cardStroke = text.copy(alpha = 0.03f + 0.3f * s.borderIntensity.toFloat()),
            shadow = Color.Black.copy(alpha = if (theme.isDark) 0.35f else 0.1f), glow = theme.accentColor.copy(alpha = 0.32f),
            corner = s.cornerRadius.toFloat().dp, cornerOverride = s.cornerRadius.toFloat().dp,
        )
    }
    return VeloraTokens(
        accent = theme.accentColor,
        cardFill = elevated.copy(alpha = fill),
        cardStroke = (if (dark) Color.White else Color.Black).copy(alpha = if (glass == GlassIntensity.RICH) 0.12f else 0.07f),
        shadow = Color.Black.copy(alpha = if (dark) 0.35f else 0.1f),
        glow = theme.accentColor.copy(alpha = if (glass == GlassIntensity.REDUCED) 0.15f else 0.32f),
        corner = 18.dp,
        cornerOverride = null,
    )
}

val LocalVeloraTokens = compositionLocalOf {
    tokensFor(AppearanceTheme.resolve(ThemeId.SYSTEM, true), GlassIntensity.STANDARD, true)
}

/** A card in the theme's surface colours: elevated fill, hairline stroke and a soft shadow. */
@Composable
fun Modifier.themedCard(shape: Shape = RoundedCornerShape(LocalVeloraTokens.current.corner), glow: Boolean = false): Modifier {
    val t = LocalVeloraTokens.current
    val s = t.cornerOverride?.let { RoundedCornerShape(it) } ?: shape
    return this
        .shadow(if (glow) 14.dp else 6.dp, s, ambientColor = if (glow) t.glow else t.shadow, spotColor = if (glow) t.glow else t.shadow)
        .clip(s)
        .background(t.cardFill)
        .border(0.5.dp, t.cardStroke, s)
}

/** Small tracked uppercase label above a heading. */
@Composable
fun Eyebrow(text: String, color: Color = MaterialTheme.colorScheme.onSurfaceVariant, size: TextUnit = 11.sp, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(), modifier = modifier, color = color, maxLines = 1,
        style = TextStyle(fontSize = size, fontWeight = FontWeight.SemiBold, letterSpacing = (size.value * 0.12f).sp),
    )
}

/** Editorial serif display type (iOS: New York). */
fun displayStyle(size: TextUnit, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = FontFamily.Serif, fontSize = size, fontWeight = weight, letterSpacing = (-0.2).sp)

/** A hairline across the gutter. */
@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(0.5.dp).background(MaterialTheme.colorScheme.outline))
}

/** The motion budget after the system's own animation setting, which always wins. */
@Composable
fun effectiveMotion(reduceAnimation: Boolean): MotionIntensity {
    val motion by VeloraAppearance.motion.collectAsStateWithLifecycle()
    return if (reduceAnimation) MotionIntensity.OFF else motion
}
