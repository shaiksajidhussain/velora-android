package com.music.bitchord.ui.velora

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.session.MediaController
import com.music.bitchord.TAB_EXPLORE
import com.music.bitchord.TAB_LIBRARY
import com.music.bitchord.TAB_SEARCH
import com.music.bitchord.ui.navigation.AppRoute
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.stats.ListeningStats
import com.music.bitchord.data.stats.ReplayPeriod
import com.music.bitchord.playback.toggleShuffle
import com.music.bitchord.ui.MainViewModel
import com.music.bitchord.ui.screens.ConceptHome
import com.music.bitchord.ui.screens.ConceptMonth
import com.music.bitchord.ui.screens.HomeExtras

/** Home's mood chips and Play all. Kept out of BitChordApp, which sits at the JVM's method size limit. */
@Composable
fun rememberHomeExtras(viewModel: MainViewModel, concept: ConceptHome, onPlayAll: (List<ShelfItem>, String) -> Unit): HomeExtras {
    LaunchedEffect(viewModel) { viewModel.loadHomeMoodChips() }
    val moods = viewModel.homeMoods.collectAsStateWithLifecycle().value
    val selected = viewModel.homeMood.collectAsStateWithLifecycle().value
    val shelves = viewModel.homeMoodShelves.collectAsStateWithLifecycle().value
    return HomeExtras(moods, selected, shelves, viewModel::toggleHomeMood, viewModel::retryHomeMood, onPlayAll, concept)
}

/** What the concept layouts' openings show and do: the listener, the player and this month's listening. */
@Composable
fun conceptHome(
    viewModel: MainViewModel,
    controller: MediaController?,
    song: Song?,
    isPlaying: Boolean,
    onTab: (Int) -> Unit,
    onRoute: (AppRoute) -> Unit,
    onLike: (Song) -> Unit,
): ConceptHome {
    val account = viewModel.account.collectAsStateWithLifecycle().value
    return ConceptHome(
        name = account?.name,
        avatar = account?.thumbnailUrl,
        song = song,
        isPlaying = isPlaying,
        onPlayPause = { controller?.let { if (it.isPlaying) it.pause() else it.play() } },
        onNext = { controller?.seekToNextMediaItem() },
        onPrevious = { controller?.seekToPrevious() },
        onShuffle = { controller?.toggleShuffle() },
        onLike = { song?.let(onLike) },
        onLibrary = { onTab(TAB_LIBRARY) },
        onExplore = { onTab(TAB_EXPLORE) },
        onSearch = { onTab(TAB_SEARCH) },
        onHistory = { onRoute(AppRoute.History) },
        onReplay = { onRoute(AppRoute.Replay) },
        loadMonth = ::thisMonth,
        progress = {
            (controller?.currentPosition ?: 0L).coerceAtLeast(0L) to (controller?.duration ?: 0L).coerceAtLeast(0L)
        },
    )
}

private suspend fun thisMonth(): ConceptMonth? {
    val month = runCatching { ListeningStats.summary(ReplayPeriod.THIS_MONTH) }.getOrNull() ?: return null
    return ConceptMonth(
        minutes = month.minutes,
        artists = month.artists.take(8).map { ShelfItem(it.title, "%,d min".format(it.ms / 60_000), it.artworkUrl, null, it.browseId) },
        songs = month.songs.take(12).map { ShelfItem(it.song.title, "${it.song.artist} · ${it.plays} plays", it.song.thumbnailUrl, it.song.videoId, null) },
        hourOfDay = month.hourOfDay,
    )
}
