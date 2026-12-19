package com.music.bitchord.ui.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.data.model.HEADER_ART_PX
import com.music.bitchord.ui.screens.LineCover
import com.music.bitchord.ui.velora.DesignLine
import com.music.bitchord.ui.velora.DotText
import com.music.bitchord.ui.velora.LineHeading
import com.music.bitchord.ui.velora.LineKey
import com.music.bitchord.ui.velora.LineSeek
import com.music.bitchord.ui.velora.LocalVeloraTheme
import com.music.bitchord.ui.velora.ThemeId
import com.music.bitchord.ui.velora.colorScheme
import com.music.bitchord.ui.velora.drawLineBackdrop
import com.music.bitchord.ui.velora.lineSurface

// The eight design lines' Now Playing pages (iOS: PlayerLines.swift). Each covers the artwork page with
// its own, driving the same player; lyrics and the queue stay the app's own pages. Nothing is drawn from
// the audio, and nothing moves but the progress.

/** A line player's page in the theme's colours: behind the artwork, the lyrics and the queue. */
@Composable
internal fun Modifier.lineBackdrop(line: DesignLine): Modifier {
    val theme = LocalVeloraTheme.current
    val follows = theme.id == ThemeId.SYSTEM
    val canvas = if (follows) Color.Black else theme.colorScheme(theme.isDark, darkColorScheme(), lightColorScheme()).background
    return background(canvas).drawBehind {
        drawLineBackdrop(line, follows || theme.isDark, 1f)
        // The top stays dark for the white status bar.
        val top = 124.dp.toPx()
        drawRect(
            Brush.verticalGradient(0f to Color.Black.copy(alpha = 0.8f), 0.7f to Color.Black.copy(alpha = 0.6f), 1f to Color.Transparent, endY = top),
            size = size.copy(height = top),
        )
    }
}

@Composable
internal fun LinePlayer(line: DesignLine, state: TerminalPlayerState) {
    val theme = LocalVeloraTheme.current
    // The theme's own scheme, not the player's forced dark: a light theme needs dark ink.
    val follows = theme.id == ThemeId.SYSTEM
    val base = if (follows) darkColorScheme(primary = theme.accentColor, onPrimary = Color.Black, background = Color.Black, surfaceVariant = theme.elevatedColor)
    else theme.colorScheme(theme.isDark, darkColorScheme(), lightColorScheme())
    MaterialTheme(colorScheme = base) {
        val ink = MaterialTheme.colorScheme.onBackground
        CompositionLocalProvider(LocalContentColor provides ink) {
            BoxWithConstraints(
                Modifier.fillMaxSize()
                    .lineBackdrop(line)
                    // The artwork page underneath must not take taps through this one.
                    .pointerInput(Unit) { detectTapGestures { } },
                contentAlignment = Alignment.TopCenter,
            ) {
                val width = if (maxWidth < 420.dp) maxWidth else 420.dp
                val height = maxHeight
                // Scrolls only when the page is too tall: otherwise a drag down pulls the player away.
                val scroll = rememberScrollState()
                Column(
                    Modifier.widthIn(max = 420.dp).fillMaxSize().statusBarsPadding().navigationBarsPadding()
                        .verticalScroll(scroll, enabled = scroll.maxValue > 0).padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        state.onAppearance?.let { Corner(Icons.Rounded.Palette, "Player appearance", it) }
                        Corner(Icons.Rounded.MoreHoriz, "More", state.onMenu)
                    }
                    val inner = width - 40.dp
                    // The cover gives way first on a short screen, so the controls stay in reach.
                    val art = minOf(inner + 16.dp, height - 440.dp).coerceAtLeast(150.dp).coerceAtMost(inner)
                    when (line) {
                        DesignLine.DOT -> Dot(state, art)
                        DesignLine.BRUTAL -> Brutal(state, art)
                    }
                }
            }
        }
    }
}

@Composable
private fun Corner(icon: ImageVector, label: String, onClick: () -> Unit) {
    // White: the top of the page is dark in every theme.
    Box(Modifier.size(44.dp).clip(CircleShape).clickable(onClickLabel = label, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, label, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

private val muted: Color @Composable get() = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.62f)

@Composable
private fun Words(
    line: DesignLine, text: String, size: TextUnit, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onBackground,
    weight: FontWeight = FontWeight.Normal, lines: Int = 1, align: TextAlign? = null, italic: Boolean = false,
) = Text(
    text, modifier = modifier, color = color, fontSize = size, lineHeight = size * 1.25f, fontWeight = weight, fontFamily = line.font,
    maxLines = lines, overflow = TextOverflow.Ellipsis, textAlign = align, fontStyle = if (italic) FontStyle.Italic else null,
)

@Composable
private fun Art(line: DesignLine, state: TerminalPlayerState, width: Dp, height: Dp, corner: Dp, modifier: Modifier = Modifier) =
    LineCover(line, state.song.thumbnailUrl, modifier.size(width, height), corner, HEADER_ART_PX)

@Composable
private fun Credits(line: DesignLine, state: TerminalPlayerState, size: Float, modifier: Modifier = Modifier, centred: Boolean = false) {
    Column(modifier, horizontalAlignment = if (centred) Alignment.CenterHorizontally else Alignment.Start, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        LineHeading(line, state.song.title, size, align = if (centred) TextAlign.Center else null)
        Words(line, state.song.artist, 15.sp, color = muted)
    }
}

@Composable
private fun Seek(line: DesignLine, state: TerminalPlayerState) =
    LineSeek(line, { state.position.positionMs }, state.durationMs, state.locked, state.onSeekFraction)

@Composable
private fun Like(line: DesignLine, state: TerminalPlayerState, size: Dp) = LineKey(
    line, if (state.liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, if (state.liked) "Remove like" else "Like",
    size = size, active = state.liked, onClick = state.onToggleLike,
)

@Composable
private fun Shuffle(line: DesignLine, state: TerminalPlayerState, size: Dp) =
    LineKey(line, Icons.Rounded.Shuffle, "Shuffle", size = size, active = state.shuffle, onClick = state.onToggleShuffle)

@Composable
private fun Repeat(line: DesignLine, state: TerminalPlayerState, size: Dp) = LineKey(
    line, if (state.repeatMode == 1) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, "Repeat",
    size = size, active = state.repeatMode != 0, onClick = state.onCycleRepeat,
)

@Composable
private fun Previous(line: DesignLine, state: TerminalPlayerState, size: Dp) =
    LineKey(line, Icons.Rounded.SkipPrevious, "Previous", size = size) { if (!state.locked) state.onPrevious() }

@Composable
private fun Next(line: DesignLine, state: TerminalPlayerState, size: Dp) =
    LineKey(line, Icons.Rounded.SkipNext, "Next", size = size) { if (!state.locked) state.onNext() }

@Composable
private fun PlayPause(line: DesignLine, state: TerminalPlayerState, size: Dp) = LineKey(
    line, if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (state.isPlaying) "Pause" else "Play",
    size = size, primary = true,
) { if (!state.locked) state.onPlayPause() }

@Composable
private fun Transport(line: DesignLine, state: TerminalPlayerState, main: Dp, side: Dp, spacing: Dp = 18.dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(spacing), verticalAlignment = Alignment.CenterVertically) {
        Previous(line, state, side)
        PlayPause(line, state, main)
        Next(line, state, side)
    }
}

@Composable
private fun Pages(line: DesignLine, state: TerminalPlayerState) {
    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        listOfNotNull("Lyrics" to state.onLyrics, "Queue" to state.onQueue, state.onJam?.let { "Jam" to it }).forEach { (title, open) ->
            Box(Modifier.heightIn(min = 44.dp).clickable(onClick = open).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                Words(line, title, 14.sp, weight = FontWeight.SemiBold)
            }
        }
    }
}

private fun trackOf(state: TerminalPlayerState) = "${state.queueIndex + 1}/${state.queue.size}"

/** A turntable with a red stylus. */
@Composable
private fun ColumnScope.Dot(state: TerminalPlayerState, side: Dp) {
    val line = DesignLine.DOT
    val ink = MaterialTheme.colorScheme.onBackground
    DotText("NOW SPINNING", 20.dp, Modifier.align(Alignment.Start))
    Box(Modifier.size(side), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color(0xFF171717))
            for (ring in 1..8) drawCircle(Color.White.copy(alpha = 0.08f), size.minDimension / 2 - ring * size.width * 0.028f, style = Stroke(1.dp.toPx()))
        }
        Art(line, state, side * 0.46f, side * 0.46f, side * 0.23f)
        Box(Modifier.offset(side * 0.36f, -side * 0.2f).rotate(28f).size(7.dp, side * 0.46f).clip(CircleShape).background(ink))
        Box(Modifier.offset(x = side * 0.26f).size(18.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Credits(line, state, 30f, Modifier.weight(1f))
        Like(line, state, 48.dp)
    }
    Seek(line, state)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Shuffle(line, state, 44.dp)
        Transport(line, state, 80.dp, 56.dp, 10.dp)
        Repeat(line, state, 44.dp)
    }
    Pages(line, state)
}

/** Slab keys under a boxed cover. */
@Composable
private fun ColumnScope.Brutal(state: TerminalPlayerState, side: Dp) {
    val line = DesignLine.BRUTAL
    val ink = MaterialTheme.colorScheme.onBackground
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Words(line, "NOW PLAYING", 17.sp, weight = FontWeight.Black)
        Words(line, trackOf(state), 15.sp, Modifier.border(3.dp, ink).padding(horizontal = 10.dp, vertical = 4.dp), weight = FontWeight.Bold)
    }
    Art(line, state, side * 0.94f, side * 0.86f, 0.dp, Modifier.drawBehind { drawRect(ink, Offset(10.dp.toPx(), 10.dp.toPx()), size) })
    Credits(line, state, 36f, Modifier.fillMaxWidth().padding(top = 8.dp))
    Seek(line, state)
    Row(Modifier.fillMaxWidth().padding(end = 5.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        @Composable
        fun slab(icon: ImageVector, label: String, fill: Color, tint: Color, weight: Float, action: () -> Unit) {
            Box(Modifier.weight(weight).height(70.dp).lineSurface(line, fill = fill).clickable(onClickLabel = label) { if (!state.locked) action() }, contentAlignment = Alignment.Center) {
                Icon(icon, label, tint = tint, modifier = Modifier.size(32.dp))
            }
        }
        val elevated = MaterialTheme.colorScheme.surfaceVariant
        slab(Icons.Rounded.SkipPrevious, "Previous", elevated, ink, 1f, state.onPrevious)
        slab(
            if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, if (state.isPlaying) "Pause" else "Play",
            MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary, 1.3f, state.onPlayPause,
        )
        slab(Icons.Rounded.SkipNext, "Next", elevated, ink, 1f, state.onNext)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        Shuffle(line, state, 46.dp)
        Like(line, state, 46.dp)
        Repeat(line, state, 46.dp)
    }
    Pages(line, state)
}
