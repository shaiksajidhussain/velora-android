package com.music.bitchord.ui.velora

import com.music.bitchord.data.model.LikeStatus
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.session.MediaController
import com.music.bitchord.TAB_EXPLORE
import com.music.bitchord.TAB_LIBRARY
import com.music.bitchord.TAB_RADIO
import com.music.bitchord.download.Downloads
import com.music.bitchord.playback.PlayerDeepLink
import com.music.bitchord.data.model.UiState
import com.music.bitchord.data.listentogether.ListenTogether
import com.music.bitchord.TAB_SEARCH
import com.music.bitchord.ui.navigation.AppRoute
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.stats.ListeningStats
import com.music.bitchord.data.stats.ReplayPeriod
import com.music.bitchord.playback.toggleShuffle
import com.music.bitchord.ui.MainViewModel
import com.music.bitchord.ui.screens.ConceptHome
import com.music.bitchord.ui.screens.LikedTile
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
    likeStatusOf: (Song) -> LikeStatus,
): ConceptHome {
    val account = viewModel.account.collectAsStateWithLifecycle().value
    val saved = Downloads.saved.collectAsStateWithLifecycle().value
    val party = ListenTogether.state.collectAsStateWithLifecycle().value
    val library = viewModel.library.collectAsStateWithLifecycle().value
    // Artists and Albums open that Library shelf in full, or the Library while it isn't in yet.
    fun openShelf(title: String) {
        val shelf = (library as? UiState.Success)?.data?.shelves?.firstOrNull { it.title == title }
        if (shelf != null) onRoute(AppRoute.LibraryShowAll(shelf)) else onTab(TAB_LIBRARY)
    }
    // Dot Matrix counts what is in the library on its doors.
    val homeStyle = VeloraAppearance.homeStyle.collectAsStateWithLifecycle().value
    LaunchedEffect(homeStyle.line == DesignLine.DOT || homeStyle == HomeStyle.MONTHLY_PULSE, account?.name) {
        if ((homeStyle.line == DesignLine.DOT || homeStyle == HomeStyle.MONTHLY_PULSE) && viewModel.library.value !is UiState.Success) viewModel.loadLibrary()
    }
    val page = (library as? UiState.Success)?.data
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
        liked = song != null && likeStatusOf(song) == LikeStatus.LIKE,
        onLibrary = { onTab(TAB_LIBRARY) },
        onExplore = { onTab(TAB_EXPLORE) },
        onSearch = { onTab(TAB_SEARCH) },
        onHistory = { onRoute(AppRoute.History) },
        onReplay = { onRoute(AppRoute.Replay) },
        loadMonth = ::thisMonth,
        onMixes = { onTab(TAB_RADIO) },
        onArtists = { openShelf("Artists") },
        onPlaylists = { openShelf("Playlists") },
        onAlbums = { openShelf("Albums") },
        onDownloads = { onRoute(AppRoute.Downloads) },
        onJam = { onRoute(AppRoute.ListenTogether) },
        onOpenPlayer = PlayerDeepLink::request,
        downloads = saved.size,
        // The library page holds the first hundred liked songs; a full one only says "at least".
        likedCount = page?.likedSongs?.size?.takeIf { it > 0 }?.let { if (it >= 100) "100+" else "$it" },
        playlists = page?.shelves?.firstOrNull { it.title == "Playlists" }?.items?.size,
        libraryItems = page?.let { p ->
            val playlists = p.shelves.firstOrNull { it.title == "Playlists" }?.items.orEmpty()
            val rest = p.shelves.filter { it.title != "Playlists" }.flatMap { it.items }
            (listOf(LikedTile.item) + (playlists + rest).filterNot(LikedTile::isLiked)).filter { it.browseId != null }.take(14)
        }.orEmpty(),
        jamMembers = party.members.size.takeIf { party.inParty },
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
