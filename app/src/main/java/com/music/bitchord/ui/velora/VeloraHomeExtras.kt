package com.music.bitchord.ui.velora

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.ui.MainViewModel
import com.music.bitchord.ui.screens.HomeExtras

/** Home's mood chips and Play all. Kept out of BitChordApp, which sits at the JVM's method size limit. */
@Composable
fun rememberHomeExtras(viewModel: MainViewModel, onPlayAll: (List<ShelfItem>, String) -> Unit): HomeExtras {
    LaunchedEffect(viewModel) { viewModel.loadHomeMoodChips() }
    val moods = viewModel.homeMoods.collectAsStateWithLifecycle().value
    val selected = viewModel.homeMood.collectAsStateWithLifecycle().value
    val shelves = viewModel.homeMoodShelves.collectAsStateWithLifecycle().value
    return HomeExtras(moods, selected, shelves, viewModel::toggleHomeMood, viewModel::retryHomeMood, onPlayAll)
}
