package com.music.bitchord.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.data.model.HEADER_ART_PX
import com.music.bitchord.data.model.Song
import com.music.bitchord.playback.PlaybackPosition
import com.music.bitchord.ui.velora.PlayerStyle
import com.music.bitchord.ui.velora.TerminalArtwork
import com.music.bitchord.ui.velora.TerminalCover
import com.music.bitchord.ui.velora.TerminalKey
import com.music.bitchord.ui.velora.TerminalKit
import com.music.bitchord.ui.velora.TerminalLook
import com.music.bitchord.ui.velora.TerminalPanel
import com.music.bitchord.ui.velora.TerminalSegments
import com.music.bitchord.ui.velora.pairedTerminalKit
import com.music.bitchord.ui.velora.terminalLook
import com.music.bitchord.ui.velora.terminalScanlines
import com.music.bitchord.ui.velora.terminalSlug
import com.music.bitchord.ui.velora.terminalTime

// The Terminal collection's four Now Playing layouts (iOS: PlayerTerminal.swift). Each covers the
// artwork page with its own, driving the same player: transport, seek, shuffle, repeat, like, and the
// app's own lyrics and queue pages. Nothing is drawn from the audio, and nothing moves but the progress.

/** What a terminal player shows and does, gathered so the player screen hands over one thing. */
internal class TerminalPlayerState(
    val song: Song,
    val isPlaying: Boolean,
    val position: PlaybackPosition,
    val durationMs: Long,
    val queue: List<Song>,
    val queueIndex: Int,
    /** Media3's repeat mode: 0 off, 1 one, 2 all. */
    val repeatMode: Int,
    val shuffle: Boolean,
    val liked: Boolean,
    val locked: Boolean,
    val onToggleLike: () -> Unit,
    val onPlayPause: () -> Unit,
    val onNext: () -> Unit,
    val onPrevious: () -> Unit,
    val onSeekFraction: (Float) -> Unit,
    val onToggleShuffle: () -> Unit,
    val onCycleRepeat: () -> Unit,
    val onLyrics: () -> Unit,
    val onQueue: () -> Unit,
    val onJumpTo: (Int) -> Unit,
    val onMenu: () -> Unit,
    val onAppearance: (() -> Unit)?,
)

@Composable
internal fun TerminalPlayer(style: PlayerStyle, state: TerminalPlayerState) {
    val kit = pairedTerminalKit(style.terminalLook ?: TerminalLook.MATRIX)
    Box(
        Modifier.fillMaxSize()
            // Light looks keep their windows on a dark desk, so the white status bar still reads.
            .background(if (kit.isLight) Color(0xFF24262B) else kit.screen)
            .terminalScanlines(kit.options.scanlines)
            // The artwork page underneath must not take taps through this one.
            .pointerInput(Unit) { detectTapGestures { } },
    ) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val desk = if (kit.isLight) Color.White else kit.dim
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                state.onAppearance?.let { open -> Corner(kit, "[style]", "Player appearance", desk, open) }
                Corner(kit, "[···]", "More", desk, state.onMenu)
            }
            when (style) {
                PlayerStyle.SCOPE -> Scope(kit, state)
                PlayerStyle.MAN_PAGE -> ManPage(kit, state)
                PlayerStyle.MEDIA_WINDOW -> MediaWindow(kit, state)
                else -> ProcessMonitor(kit, state)
            }
        }
    }
}

@Composable
private fun Corner(kit: TerminalKit, text: String, label: String, color: Color, onClick: () -> Unit) {
    Box(
        Modifier.heightIn(min = 40.dp).clickable(onClick = onClick).padding(horizontal = 10.dp)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { Text(text, style = kit.text(13.sp, FontWeight.Bold, color)) }
}

@Composable
private fun ProcessMonitor(kit: TerminalKit, state: TerminalPlayerState) {
    Text("player — pid ${state.queueIndex + 101}", style = kit.text(12.sp, color = kit.dim))
    TerminalPanel(kit) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Cover(kit, state.song, 60.dp, 96.dp)
            Credits(kit, state.song, 20.sp, Modifier.weight(1f))
        }
    }
    Seek(kit, state, "time")
    Transport(kit, state)
    Extras(kit, state)
    UpNext(kit, state, "PID   TITLE", 6)
}

@Composable
private fun Scope(kit: TerminalKit, state: TerminalPlayerState) {
    TerminalPanel(kit, title = "SCOPE") {
        // A still pattern made from the song's own name, so each song has its own face.
        val bars = remember(state.song.videoId) {
            var seed = state.song.videoId.fold(5381L) { sum, c -> sum * 33 + c.code }
            List(32) {
                seed = seed * 6_364_136_223_846_793_005L + 1_442_695_040_888_963_407L
                (10 + (seed ushr 40) % 100).toInt()
            }
        }
        val height = if (kit.options.artwork == TerminalArtwork.LARGE) 120.dp else 160.dp
        Row(
            Modifier.fillMaxWidth().height(height),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            bars.forEach { Box(Modifier.weight(1f).fillMaxHeight(it / 110f).background(kit.accent)) }
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Cover(kit, state.song, 56.dp, 120.dp)
        Credits(kit, state.song, 24.sp, Modifier.weight(1f))
    }
    Seek(kit, state, null)
    Transport(kit, state)
    Extras(kit, state)
}

@Composable
private fun ManPage(kit: TerminalKit, state: TerminalPlayerState) {
    Text("${terminalSlug(state.song.title).uppercase()}(1)", style = kit.text(12.sp, color = kit.dim))
    Section(kit, "NAME") { Credits(kit, state.song, 20.sp) }
    if (kit.options.artwork != TerminalArtwork.HIDDEN) {
        Box(Modifier.padding(start = 24.dp)) { Cover(kit, state.song, 96.dp, 200.dp) }
    }
    Section(kit, "SYNOPSIS") {
        Text(
            "length: ${terminalTime(state.durationMs)}\ntrack: ${state.queueIndex + 1} of ${state.queue.size}",
            style = kit.text(13.sp, color = kit.dim),
        )
    }
    Section(kit, "LYRICS") {
        Box(Modifier.heightIn(min = 44.dp).clickable(onClick = state.onLyrics), contentAlignment = Alignment.CenterStart) {
            Text("read the lyrics →", style = kit.text(14.sp, FontWeight.SemiBold, kit.accent))
        }
    }
    Seek(kit, state, null)
    Transport(kit, state)
    Extras(kit, state)
    UpNext(kit, state, "SEE ALSO", 3)
}

@Composable
private fun Section(kit: TerminalKit, title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = kit.text(13.sp, FontWeight.Bold), modifier = Modifier.semantics { heading() })
        Column(Modifier.padding(start = 24.dp), content = content)
    }
}

@Composable
private fun MediaWindow(kit: TerminalKit, state: TerminalPlayerState) {
    TerminalPanel(kit, title = "Media Player") {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Cover(kit, state.song, 150.dp, 250.dp)
            Credits(kit, state.song, 18.sp, Modifier.fillMaxWidth())
            Seek(kit, state, null)
            Transport(kit, state)
            Extras(kit, state)
        }
    }
    TerminalPanel(kit, title = "Up Next", padding = 8.dp) { UpNext(kit, state, null, 3) }
}

@Composable
private fun Cover(kit: TerminalKit, song: Song, small: Dp, large: Dp) {
    if (kit.options.artwork == TerminalArtwork.HIDDEN) return
    val side = if (kit.options.artwork == TerminalArtwork.LARGE) large else small
    TerminalCover(kit, song.thumbnailUrl, Modifier.size(side), HEADER_ART_PX)
}

@Composable
private fun Credits(kit: TerminalKit, song: Song, size: TextUnit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(song.title, style = kit.text(size, FontWeight.Bold), maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(song.artist, style = kit.text(14.sp, color = kit.dim), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun Transport(kit: TerminalKit, state: TerminalPlayerState) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        TerminalKey(kit, "|◀◀", "Previous", Modifier.weight(1f), height = 56.dp) { if (!state.locked) state.onPrevious() }
        TerminalKey(
            kit, if (state.isPlaying) "PAUSE" else "▶ PLAY", if (state.isPlaying) "Pause" else "Play",
            Modifier.weight(1f), filled = true, height = 56.dp,
        ) { if (!state.locked) state.onPlayPause() }
        TerminalKey(kit, "▶▶|", "Next", Modifier.weight(1f), height = 56.dp) { if (!state.locked) state.onNext() }
    }
}

@Composable
private fun Extras(kit: TerminalKit, state: TerminalPlayerState) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        TerminalKey(kit, "shuf", if (state.shuffle) "Shuffle, on" else "Shuffle", Modifier.weight(1f), filled = state.shuffle) {
            state.onToggleShuffle()
        }
        TerminalKey(
            kit, if (state.repeatMode == 1) "rep1" else "rept", "Repeat", Modifier.weight(1f), filled = state.repeatMode != 0,
        ) { state.onCycleRepeat() }
        TerminalKey(kit, if (state.liked) "♥" else "♡", if (state.liked) "Remove like" else "Like", Modifier.weight(1f), filled = state.liked) {
            state.onToggleLike()
        }
        TerminalKey(kit, "lyr", "Lyrics", Modifier.weight(1f)) { state.onLyrics() }
        TerminalKey(kit, "list", "Queue", Modifier.weight(1f)) { state.onQueue() }
    }
}

/** The songs after this one; a tap jumps to it. */
@Composable
private fun UpNext(kit: TerminalKit, state: TerminalPlayerState, title: String?, count: Int) {
    val start = state.queueIndex + 1
    if (start !in state.queue.indices) return
    Column(Modifier.fillMaxWidth()) {
        if (title != null) {
            Text(title, style = kit.text(12.sp, FontWeight.Bold, kit.dim), modifier = Modifier.padding(bottom = 4.dp))
        }
        for (index in start until minOf(start + count, state.queue.size)) {
            val song = state.queue[index]
            Row(
                Modifier.fillMaxWidth().heightIn(min = maxOf(kit.rowHeight - 8.dp, 36.dp))
                    .clickable(onClickLabel = "Play ${song.title}") { if (!state.locked) state.onJumpTo(index) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("${index + 101}", style = kit.text(12.sp, color = kit.dim))
                Text(song.title, style = kit.text(13.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** A segmented seek bar: tap or drag to move, and TalkBack can set it. Reads the position on its own. */
@Composable
private fun Seek(kit: TerminalKit, state: TerminalPlayerState, prefix: String?) {
    var dragged by remember { mutableStateOf<Float?>(null) }
    val duration = state.durationMs.coerceAtLeast(0L)
    val fraction = dragged ?: if (duration > 0) (state.position.positionMs.toFloat() / duration).coerceIn(0f, 1f) else 0f
    val seek by rememberUpdatedState(state.onSeekFraction)
    val locked by rememberUpdatedState(state.locked)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (prefix != null) Text(prefix, style = kit.text(12.sp, color = kit.dim))
            Box(
                Modifier.weight(1f).height(32.dp)
                    .semantics {
                        contentDescription = "Playback position"
                        progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
                        setProgress { target -> if (!locked) seek(target.coerceIn(0f, 1f)); !locked }
                    }
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            if (locked) return@awaitEachGesture
                            fun at(x: Float) = (x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            var value = at(down.position.x)
                            dragged = value
                            down.consume()
                            var cancelled = false
                            while (true) {
                                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                                if (change == null) {
                                    cancelled = true
                                    break
                                }
                                if (!change.pressed) break
                                value = at(change.position.x)
                                dragged = value
                                change.consume()
                            }
                            if (!cancelled) seek(value)
                            dragged = null
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                TerminalSegments(kit, fraction, Modifier.fillMaxWidth(), count = 28, height = 14.dp)
            }
        }
        val at = (fraction * duration).toLong()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(terminalTime(at), style = kit.text(12.sp, color = kit.dim))
            Text("-" + terminalTime(duration - at), style = kit.text(12.sp, color = kit.dim))
        }
    }
}
