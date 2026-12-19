package com.music.bitchord.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.data.model.Song
import com.music.bitchord.data.model.TopPick
import com.music.bitchord.data.model.TopPickKind
import com.music.bitchord.data.model.TopPickMood
import com.music.bitchord.ui.components.PAGE_GUTTER
import com.music.bitchord.ui.components.SongRow

/** What a Top Picks page has so far: the card's tracks are being fetched, are in, or could not be. */
sealed interface PickPageState {
    data object Loading : PickPageState
    data object Failed : PickPageState
    class Loaded(val songs: List<Song>) : PickPageState
}

/**
 * A Top Picks card opened as a page (iOS: PickPageScreen): a glowing blob header with the card's name,
 * "label · N tracks", Shuffle and Play, then the tracks as rows. Station, mood and artist cards open
 * here in the Prism layout instead of starting to play at once.
 */
@Composable
fun PickPageScreen(
    pick: TopPick,
    title: String,
    eyebrow: String,
    state: PickPageState,
    onPlay: (songs: List<Song>, startIndex: Int, shuffle: Boolean) -> Unit,
    onSongMenu: (Song) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    val songs = (state as? PickPageState.Loaded)?.songs.orEmpty()
    LazyColumn(modifier.fillMaxSize(), state = listState, contentPadding = contentPadding) {
        item(key = "header") {
            Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                Box(Modifier.fillMaxWidth().height(220.dp)) {
                    val key = pick.fluidKey(title)
                    when (val mood = pick.mood.takeIf { pick.kind == TopPickKind.MOOD }) {
                        null -> PrismFluid(key, Modifier.fillMaxSize())
                        else -> PrismFluid(mood.prismPair(), title, Modifier.fillMaxSize())
                    }
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.verticalGradient(0.55f to Color.Transparent, 1f to MaterialTheme.colorScheme.background),
                        ),
                    )
                    Text(
                        title, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center,
                        maxLines = 2, modifier = Modifier.align(Alignment.Center).padding(horizontal = 28.dp),
                    )
                }
                Text(
                    if (songs.isEmpty()) eyebrow else "$eyebrow · ${songs.size} tracks",
                    fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = PAGE_GUTTER),
                )
                Row(Modifier.fillMaxWidth().padding(horizontal = PAGE_GUTTER, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilledTonalButton(onClick = { onPlay(songs, 0, true) }, enabled = songs.isNotEmpty(), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Shuffle, null); Text("  Shuffle")
                    }
                    Button(onClick = { onPlay(songs, 0, false) }, enabled = songs.isNotEmpty(), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.PlayArrow, null); Text("  Play")
                    }
                }
            }
        }
        when (state) {
            PickPageState.Loading -> item(key = "loading") {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
            PickPageState.Failed -> item(key = "failed") {
                Text(
                    "Couldn't load the tracks.", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(32.dp), textAlign = TextAlign.Center,
                )
            }
            is PickPageState.Loaded -> itemsIndexed(songs, key = { index, song -> "$index:${song.videoId}" }) { index, song ->
                SongRow(
                    song = song,
                    onClick = { onPlay(songs, index, false) },
                    onLongPress = { onSongMenu(song) },
                    modifier = Modifier.padding(horizontal = PAGE_GUTTER - 8.dp),
                )
            }
        }
    }
}

/** What the page's blob is coloured by when it isn't a mood: the same keys the cards use. */
private fun TopPick.fluidKey(title: String): String = when (kind) {
    TopPickKind.PERSONAL_STATION -> "Made for you Station"
    TopPickKind.DISCOVERY_STATION -> "Discover Mix"
    else -> title
}
