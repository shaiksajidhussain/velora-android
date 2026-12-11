package com.music.bitchord.ui.screens

import androidx.compose.foundation.border
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.MoodGenre
import com.music.bitchord.data.model.MoodGenreSection
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.data.model.UiState
import com.music.bitchord.ui.velora.LocalVeloraTheme

// The mood chips at the top of Home (iOS: HomeMoodChips.swift): the categories Explore lists, and
// the shelves behind the one that is picked. Picking the same chip again returns to the usual feed.

/** What VELORA adds to Home beyond the feed itself. */
class HomeExtras(
    val moods: List<MoodGenre>,
    val selected: MoodGenre?,
    val shelves: UiState<List<HomeShelf>>,
    val onPick: (MoodGenre) -> Unit,
    val onRetry: () -> Unit,
    /** Daily Feed's Play all: the shelf's tracks and its title. */
    val onPlayAll: (List<ShelfItem>, String) -> Unit,
    /** What the concept layouts' openings need; null where the app offers none. */
    val concept: ConceptHome? = null,
)

internal val LocalPlayShelf = staticCompositionLocalOf<((List<ShelfItem>, String) -> Unit)?> { null }

private val PREFERRED_MOODS = listOf(
    "Romance", "Feel good", "Workout", "Party", "Chill", "Energize", "Focus", "Sad", "Sleep", "Commute",
)

/**
 * The chips, in their order. A catalogue naming fewer than three of these (another language) keeps
 * its own first section instead.
 */
fun homeMoodChips(sections: List<MoodGenreSection>): List<MoodGenre> {
    val all = sections.flatMap { it.items }
    val named = PREFERRED_MOODS.mapNotNull { name -> all.firstOrNull { it.title.equals(name, ignoreCase = true) } }
    return if (named.size >= 3) named else sections.firstOrNull()?.items.orEmpty().take(PREFERRED_MOODS.size)
}

@Composable
internal fun HomeMoodChips(moods: List<MoodGenre>, selected: MoodGenre?, onPick: (MoodGenre) -> Unit) {
    val accent = com.music.bitchord.ui.velora.homeTerminalKit()?.accent ?: LocalVeloraTheme.current.accentColor
    val ink = MaterialTheme.colorScheme.onBackground
    // A terminal Home's chips are square keys.
    val terminal = com.music.bitchord.ui.velora.homeTerminalKit()
    LazyRow(
        modifier = Modifier.padding(vertical = 8.dp),
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(moods, key = { it.browseId + it.params }) { mood ->
            val on = selected?.browseId == mood.browseId && selected.params == mood.params
            Box(
                Modifier
                    .height(34.dp)
                    .clip(if (terminal != null) RectangleShape else CircleShape)
                    .background(if (on) accent else if (terminal != null) Color.Transparent else ink.copy(alpha = 0.1f))
                    .then(if (terminal != null && !on) Modifier.border(1.dp, terminal.dim) else Modifier)
                    .selectable(selected = on) { onPick(mood) }
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (terminal != null) mood.title.uppercase() else mood.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (!on) ink else terminal?.screen ?: Color.White,
                )
            }
        }
    }
}
