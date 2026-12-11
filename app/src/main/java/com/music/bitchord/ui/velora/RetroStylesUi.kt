package com.music.bitchord.ui.velora

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.ui.screens.RowDivider
import com.music.bitchord.ui.screens.SettingsGroup

/** The Terminal collection as one-tap looks (iOS: RetroStyleStrip). */
@Composable
internal fun RetroStyleStrip() {
    val home by VeloraAppearance.homeStyle.collectAsStateWithLifecycle()
    val player by VeloraAppearance.playerStyle.collectAsStateWithLifecycle()
    val library by VeloraAppearance.library.collectAsStateWithLifecycle()
    val theme by VeloraAppearance.theme.collectAsStateWithLifecycle()
    val options by VeloraAppearance.terminal.collectAsStateWithLifecycle()
    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(RetroStyle.entries) { style ->
            val on = home == style.home && player == style.player && library == style.library && theme == style.theme
            val look = style.home.terminalLook ?: TerminalLook.MATRIX
            val kit = TerminalKit(look, options.copy(phosphor = TerminalPhosphor.LAYOUT))
            Column(
                Modifier.width(132.dp).clickable { VeloraAppearance.apply(style) }
                    .semantics(mergeDescendants = true) { contentDescription = style.title; selected = on },
            ) {
                Box(
                    Modifier.size(132.dp, 110.dp).background(kit.screen)
                        .border(if (on) 3.dp else 1.dp, if (on) kit.accent else kit.dim),
                ) {
                    Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            when (look) {
                                TerminalLook.MATRIX -> "velora:~$ _"
                                TerminalLook.AMBER -> "ON AIR"
                                TerminalLook.CYBER -> "// SYS"
                                TerminalLook.UNIX -> "# playing"
                                TerminalLook.RETRO -> "≡ Music ≡"
                                TerminalLook.DOS -> "C:\\MUSIC>_"
                            },
                            style = kit.text(13.sp, FontWeight.Bold, kit.accent), maxLines = 1,
                        )
                        listOf(0.9f, 0.65f, 0.8f).forEach { Box(Modifier.fillMaxWidth(it).height(5.dp).background(kit.dim)) }
                        Spacer(Modifier.height(4.dp))
                        TerminalSegments(kit, 0.6f, Modifier.fillMaxWidth(), count = 12, height = 8.dp)
                    }
                    if (on) Icon(Icons.Rounded.Check, null, tint = kit.screen, modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(18.dp).background(kit.accent))
                }
                Text(
                    style.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

/** Terminal Studio: the options every terminal layout draws with (iOS: TerminalStudioScreen). */
@Composable
internal fun TerminalStudio() {
    val options by VeloraAppearance.terminal.collectAsStateWithLifecycle()
    val set = VeloraAppearance::setTerminal
    RetroStyleStrip()
    SettingsGroup(header = "Screen") {
        Picker("Colour", TerminalPhosphor.entries, options.phosphor, { it.title }) { set(options.copy(phosphor = it)) }
        if (options.phosphor == TerminalPhosphor.CUSTOM) {
            RowDivider()
            ColorField("Custom colour", options.customHex) { set(options.copy(customHex = it.hex.uppercase())) }
        }
        RowDivider()
        Picker("Text contrast", TerminalContrast.entries, options.contrast, { it.title }) { set(options.copy(contrast = it)) }
        RowDivider()
        ToggleRow("Scanlines (still)", options.scanlines) { set(options.copy(scanlines = it)) }
    }
    SettingsGroup(header = "Layout") {
        Picker("Density", TerminalDensity.entries, options.density, { it.title }) { set(options.copy(density = it)) }
        RowDivider()
        Picker("Borders", TerminalBorder.entries, options.border, { it.title }) { set(options.copy(border = it)) }
        RowDivider()
        Picker("Artwork", TerminalArtwork.entries, options.artwork, { it.title }) { set(options.copy(artwork = it)) }
        RowDivider()
        ToggleRow("Match colours to Home", options.matchesBars) { set(options.copy(matchesBars = it)) }
    }
}
