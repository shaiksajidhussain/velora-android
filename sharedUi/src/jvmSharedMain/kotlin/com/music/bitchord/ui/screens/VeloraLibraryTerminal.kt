package com.music.bitchord.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.ui.components.longPressMenuClickable
import com.music.bitchord.ui.velora.LibraryAppearance
import com.music.bitchord.ui.velora.TerminalArtwork
import com.music.bitchord.ui.velora.TerminalCover
import com.music.bitchord.ui.velora.TerminalKit
import com.music.bitchord.ui.velora.TerminalLook
import com.music.bitchord.ui.velora.TerminalPanel
import com.music.bitchord.ui.velora.pairedTerminalKit
import com.music.bitchord.ui.velora.terminalLook

// The Terminal collection's three Library layouts: a directory tree, a table and desktop folders
// (iOS: LibraryTerminal.swift). The same shelves, items and actions as every other Library layout.

private val Gutter = 18.dp

@Composable
private fun Modifier.entry(item: ShelfItem, open: (ShelfItem) -> Unit, hold: (ShelfItem) -> Unit): Modifier =
    longPressMenuClickable(onClick = { open(item) }, onLongClick = { hold(item) })

@Composable
internal fun TerminalLibraryShelf(
    layout: LibraryAppearance,
    items: List<ShelfItem>,
    open: (ShelfItem) -> Unit,
    hold: (ShelfItem) -> Unit,
    leading: (@Composable () -> Unit)?,
) {
    val kit = pairedTerminalKit(layout.terminalLook ?: TerminalLook.MATRIX)
    Column(Modifier.fillMaxWidth().padding(horizontal = Gutter)) {
        leading?.let { Box(Modifier.padding(vertical = 6.dp)) { it() } }
        when (layout) {
            LibraryAppearance.SORTABLE_TABLE -> Table(kit, items, open, hold)
            LibraryAppearance.DESKTOP_FOLDERS -> Desktop(kit, items, open, hold)
            else -> Tree(kit, items, open, hold)
        }
    }
}

@Composable
private fun Art(kit: TerminalKit, item: ShelfItem, table: Boolean) {
    val artwork = kit.options.artwork
    if (artwork == TerminalArtwork.LARGE || (artwork == TerminalArtwork.SMALL && !table)) {
        val side = if (artwork == TerminalArtwork.LARGE) kit.rowHeight - 8.dp else 22.dp
        TerminalCover(kit, item.thumbnailUrl, Modifier.size(side))
    }
}

@Composable
private fun Tree(kit: TerminalKit, items: List<ShelfItem>, open: (ShelfItem) -> Unit, hold: (ShelfItem) -> Unit) {
    items.forEachIndexed { position, item ->
        Row(
            Modifier.fillMaxWidth().heightIn(min = kit.rowHeight).entry(item, open, hold),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(if (position == items.lastIndex) "└──" else "├──", style = kit.text(14.sp, color = kit.dim))
            Art(kit, item, table = false)
            Text(item.title, style = kit.text(14.sp), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text(if (item.videoId == null) "/" else "♪", style = kit.text(12.sp, color = kit.dim))
        }
    }
}

@Composable
private fun Table(kit: TerminalKit, items: List<ShelfItem>, open: (ShelfItem) -> Unit, hold: (ShelfItem) -> Unit) {
    // The table's order: as the Library gives it, or by name.
    var byName by remember { mutableStateOf(false) }
    val rows = if (byName) items.sortedBy { it.title.lowercase() } else items
    val label = if (byName) "Sorted by name. Restore the original order" else "Sort by name"
    Row(Modifier.fillMaxWidth().heightIn(min = 32.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            if (byName) "NAME ↓" else "NAME",
            style = kit.text(11.sp, FontWeight.Bold, kit.dim),
            modifier = Modifier.clickable { byName = !byName }.padding(vertical = 8.dp).semantics { contentDescription = label },
        )
        Spacer(Modifier.weight(1f))
        Text("ABOUT", style = kit.text(11.sp, FontWeight.Bold, kit.dim))
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(kit.faint))
    rows.forEach { item ->
        Row(
            Modifier.fillMaxWidth().heightIn(min = kit.rowHeight).entry(item, open, hold),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Art(kit, item, table = true)
            Text(item.title, style = kit.text(14.sp), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text(
                item.subtitle, style = kit.text(11.sp, color = kit.dim), maxLines = 1, overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End, modifier = Modifier.widthIn(max = 120.dp),
            )
        }
        Box(Modifier.fillMaxWidth().height(0.5.dp).background(kit.faint.copy(alpha = 0.5f)))
    }
}

@Composable
private fun Desktop(kit: TerminalKit, items: List<ShelfItem>, open: (ShelfItem) -> Unit, hold: (ShelfItem) -> Unit) {
    // A shelf with only its "New playlist" card gets no empty window.
    if (items.isEmpty()) return
    val large = kit.options.artwork == TerminalArtwork.LARGE
    TerminalPanel(kit, title = "${items.size} items") {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { item ->
                        Column(
                            Modifier.weight(1f).entry(item, open, hold),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Folder(
                                kit, if (kit.options.artwork == TerminalArtwork.HIDDEN) null else item.thumbnailUrl,
                                Modifier.width(if (large) 76.dp else 60.dp).height(if (large) 68.dp else 48.dp),
                            )
                            Text(item.title, style = kit.text(11.sp), maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
