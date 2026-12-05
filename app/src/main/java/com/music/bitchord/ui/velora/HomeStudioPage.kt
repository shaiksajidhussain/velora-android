package com.music.bitchord.ui.velora

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Refresh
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

    SettingsGroup(
        topSpacing = 4.dp,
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
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 6.dp, end = 8.dp),
            ) {
                HomeSectionStyle.entries.forEach { style ->
                    FilterChip(
                        selected = entry.style == style,
                        onClick = { onChange(entry.copy(style = style)) },
                        label = { Text(style.title) },
                    )
                }
            }
        }
    }
}
