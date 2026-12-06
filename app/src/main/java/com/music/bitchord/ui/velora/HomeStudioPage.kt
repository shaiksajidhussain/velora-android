package com.music.bitchord.ui.velora

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.ui.screens.RowDivider
import com.music.bitchord.ui.screens.SettingsGroup
import com.music.bitchord.ui.screens.SettingsRow

/**
 * Home Studio's editor (iOS: HomeStudioScreen): which sections lead Home, in what order, and how each
 * is drawn. Any change puts the custom Home on; choosing one of the 34 layouts (or turning it off
 * here) puts that layout back.
 */
@Composable
internal fun HomeStudioPage() {
    val studio by VeloraAppearance.homeStudio.collectAsStateWithLifecycle()
    // A change to the sections is a request for the custom Home.
    fun change(next: HomeStudioConfig) = VeloraAppearance.setHomeStudio(next.copy(enabled = true))

    SettingsGroup(topSpacing = 4.dp, footer = "Picks a new random style for every section that is on. Tap again for another mix.") {
        SettingsRow(Icons.Rounded.Shuffle, "Shuffle styles", onClick = { change(studio.shuffled()) })
    }
    SettingsGroup(
        footer = "Your sections lead Home in this order. The rest of your feed follows underneath. Choosing any Home layout turns this off.",
    ) {
        SettingsRow(
            title = "Use my custom Home",
            onClick = { VeloraAppearance.setHomeStudio(studio.copy(enabled = !studio.enabled)) },
            trailing = {
                Switch(
                    checked = studio.enabled,
                    onCheckedChange = { VeloraAppearance.setHomeStudio(studio.copy(enabled = it)) },
                    modifier = Modifier.testTag("homeStudio.enabled"),
                )
            },
        )
    }
    SettingsGroup(header = "Sections", footer = "A section with nothing to show, like Liked Songs while signed out, stays hidden.") {
        studio.sections.forEachIndexed { index, entry ->
            if (index > 0) RowDivider()
            SectionEditor(
                entry = entry,
                canMoveUp = index > 0,
                canMoveDown = index < studio.sections.lastIndex,
                onMove = { by -> change(studio.moved(index, by)) },
                onChange = { next -> change(studio.updated(entry.section) { next }) },
            )
        }
    }
    SettingsGroup {
        SettingsRow(Icons.Rounded.Refresh, "Reset to the default sections", onClick = {
            VeloraAppearance.setHomeStudio(studio.copy(sections = HomeStudioConfig.DEFAULT_SECTIONS))
        })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SectionEditor(
    entry: HomeStudioEntry,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMove: (Int) -> Unit,
    onChange: (HomeStudioEntry) -> Unit,
) {
    Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(entry.section.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(entry.section.source, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { onMove(-1) }, enabled = canMoveUp) {
                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Move ${entry.section.title} up")
            }
            IconButton(onClick = { onMove(1) }, enabled = canMoveDown) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Move ${entry.section.title} down")
            }
            Switch(
                checked = entry.on,
                onCheckedChange = { onChange(entry.copy(on = it)) },
                modifier = Modifier.testTag("homeStudio.${entry.section.name}.on"),
            )
        }
        if (entry.on) {
            StyleMenu(entry, onChange)
            if (entry.style.layout != null) {
                Row(Modifier.padding(top = 2.dp)) {
                    listOf(true to "Opening", false to "Normal").forEach { (value, label) ->
                        FilterChip(
                            selected = entry.showsOpening == value,
                            onClick = { onChange(entry.copy(opening = value)) },
                            label = { Text(label) },
                            enabled = entry.on,
                            modifier = Modifier.padding(end = 8.dp).testTag("homeStudio.${entry.section.name}.form.$label"),
                        )
                    }
                }
            }
        }
    }
}

/** The section's style: plain Carousel, then every Home layout. */
@Composable
private fun StyleMenu(entry: HomeStudioEntry, onChange: (HomeStudioEntry) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(Modifier.padding(top = 4.dp)) {
        TextButton(onClick = { open = true }, modifier = Modifier.testTag("homeStudio.${entry.section.name}.style")) {
            Text("Style: ${entry.style.title}")
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            @Composable fun item(style: HomeSectionStyle) = DropdownMenuItem(
                text = { Text(style.title, fontWeight = if (style == entry.style) FontWeight.Bold else FontWeight.Normal) },
                onClick = { open = false; onChange(entry.copy(style = style)) },
            )
            // A saved older style stays listed while it is the current one.
            if (entry.style !in HomeSectionStyle.offered) item(entry.style)
            HomeSectionStyle.offered.forEach { item(it) }
        }
    }
}
