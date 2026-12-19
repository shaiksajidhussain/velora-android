package com.music.bitchord.ui.player

import com.music.bitchord.data.model.Song
import com.music.bitchord.playback.PlaybackPosition

/** What a full-page player shows and does, gathered so the player screen hands over one thing. */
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
    /** Opens Listen Together (a Jam); the page row shows it when set. */
    val onJam: (() -> Unit)? = null,
    /** The synced lyrics for the Arc page to show in its middle; null while there are none. */
    val lyrics: List<com.music.bitchord.data.lyrics.LyricLine>? = null,
    val lyricsLooking: Boolean = false,
    val onSeekToLine: (Long) -> Unit = {},
)
