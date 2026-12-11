package com.music.bitchord.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.data.model.CARD_ART_PX
import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import com.music.bitchord.ui.components.longPressMenuClickable
import com.music.bitchord.ui.velora.HomeStyle
import com.music.bitchord.ui.velora.TerminalArtwork
import com.music.bitchord.ui.velora.TerminalCover
import com.music.bitchord.ui.velora.TerminalDensity
import com.music.bitchord.ui.velora.TerminalKey
import com.music.bitchord.ui.velora.TerminalKit
import com.music.bitchord.ui.velora.TerminalLook
import com.music.bitchord.ui.velora.TerminalPanel
import com.music.bitchord.ui.velora.TerminalSegments
import com.music.bitchord.ui.velora.terminalKit
import com.music.bitchord.ui.velora.terminalLook
import com.music.bitchord.ui.velora.terminalSlug
import com.music.bitchord.ui.velora.terminalTime
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.delay

// Six Home layouts in the manner of old computers (iOS: HomeLayoutsTerminal.swift). They draw the
// feed HomeScreen loads, with the same open and menu actions, each in its own structure: a shell
// session, instrument panels, a sci-fi readout, plain text, desktop windows and a DOS file manager.

private val Gutter = 18.dp

private fun HomeShelf.mostlySongs() = items.count { it.videoId != null } * 2 >= items.size

@Composable
private fun Modifier.terminalPress(item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?): Modifier =
    longPressMenuClickable(onClick = { open(item) }, onLongClick = hold?.let { h -> { h(item) } })

private fun showsArt(kit: TerminalKit) =
    kit.options.artwork != TerminalArtwork.HIDDEN &&
        // Unix Minimal shows no artwork unless it is asked for large.
        (kit.look != TerminalLook.UNIX || kit.options.artwork == TerminalArtwork.LARGE)

@Composable
private fun Prompt(kit: TerminalKit, command: String, modifier: Modifier = Modifier) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = kit.dim)) { append("velora:~$ ") }
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(command) }
        },
        style = kit.text(13.sp), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = modifier,
    )
}

@Composable
private fun ShelfHeading(kit: TerminalKit, title: String) {
    val modifier = Modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 8.dp)
        .semantics { heading(); contentDescription = title }
    when (kit.look) {
        TerminalLook.MATRIX -> Prompt(kit, "ls ${terminalSlug(title)}", modifier)
        TerminalLook.CYBER -> Text(
            "// ${title.uppercase()}", style = kit.text(13.sp, FontWeight.Bold, kit.accent).copy(letterSpacing = 2.sp),
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = modifier,
        )
        else -> Text(
            "# ${title.lowercase()}", style = kit.text(13.sp, color = kit.dim),
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = modifier,
        )
    }
}

@Composable
internal fun TerminalShelfSection(
    style: HomeStyle,
    shelf: HomeShelf,
    width: Dp,
    open: (ShelfItem) -> Unit,
    hold: ((ShelfItem) -> Unit)?,
) {
    val kit = terminalKit(style.terminalLook ?: TerminalLook.MATRIX)
    val boxed = Modifier.padding(horizontal = Gutter)
    val boxWidth = width - Gutter * 2 - 16.dp
    Box(Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
        when (kit.look) {
            TerminalLook.MATRIX, TerminalLook.CYBER, TerminalLook.UNIX -> Column {
                ShelfHeading(kit, shelf.title)
                Pages(kit, shelf, width - Gutter * 2, Gutter, open, hold)
            }
            TerminalLook.AMBER -> TerminalPanel(kit, boxed, title = shelf.title.uppercase(), padding = 8.dp) {
                if (shelf.mostlySongs()) Pages(kit, shelf, boxWidth, 0.dp, open, hold) else Presets(kit, shelf, open, hold)
            }
            TerminalLook.RETRO -> TerminalPanel(kit, boxed, title = "${shelf.title} — ${shelf.items.size} items", padding = 8.dp) {
                if (shelf.mostlySongs()) Pages(kit, shelf, boxWidth, 0.dp, open, hold) else Folders(kit, shelf, open, hold)
            }
            TerminalLook.DOS -> TerminalPanel(kit, boxed, title = "C:\\MUSIC\\${terminalSlug(shelf.title).uppercase()}", padding = 8.dp) {
                Pages(kit, shelf, boxWidth, 0.dp, open, hold)
            }
        }
    }
}

/** Numbered rows, a page at a time, the next page a swipe away. */
@Composable
private fun Pages(
    kit: TerminalKit,
    shelf: HomeShelf,
    pageWidth: Dp,
    inset: Dp,
    open: (ShelfItem) -> Unit,
    hold: ((ShelfItem) -> Unit)?,
) {
    val perPage = kit.options.density.rowsPerPage
    val state = rememberLazyListState()
    LazyRow(
        state = state,
        flingBehavior = rememberSnapFlingBehavior(state),
        contentPadding = PaddingValues(horizontal = inset),
        // A full page each: a peek of the next reads as a stray column of numbers.
        horizontalArrangement = Arrangement.spacedBy(Gutter * 2),
    ) {
        items(shelf.items.indices.chunked(perPage)) { page ->
            Column(Modifier.width(pageWidth)) {
                page.forEach { i -> Line(kit, i + 1, shelf.items[i], open, hold) }
            }
        }
    }
}

/** One numbered line, written the way its look writes lists. */
@Composable
private fun Line(kit: TerminalKit, number: Int, item: ShelfItem, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    val isSong = item.videoId != null
    val index = when (kit.look) {
        TerminalLook.CYBER -> "0x%02X".format(number)
        TerminalLook.MATRIX -> "%02d".format(number)
        TerminalLook.UNIX -> "$number"
        TerminalLook.DOS -> if (isSong) "♪" else "▸"
        else -> "$number."
    }
    val name = when (kit.look) {
        TerminalLook.DOS -> if (isSong) item.title.uppercase() + ".MP3" else "\\" + item.title.uppercase()
        TerminalLook.MATRIX -> if (isSong) item.title else item.title + "/"
        TerminalLook.AMBER -> item.title.uppercase()
        else -> item.title
    }
    val highlighted = number == 1 && (kit.look == TerminalLook.AMBER || kit.look == TerminalLook.RETRO)
    val front = if (highlighted) kit.screen else kit.ink
    val quiet = if (highlighted) kit.screen else kit.dim
    val ruled = kit.look == TerminalLook.CYBER || kit.look == TerminalLook.MATRIX
    Row(
        Modifier.fillMaxWidth()
            .heightIn(min = kit.rowHeight)
            .background(if (highlighted) kit.ink else Color.Transparent)
            .drawBehind {
                if (ruled) drawLine(kit.faint, Offset(0f, size.height), Offset(size.width, size.height), 1f)
            }
            .terminalPress(item, open, hold)
            .padding(horizontal = if (highlighted) 4.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            index, style = kit.text(12.sp, FontWeight.Bold, if (kit.look == TerminalLook.CYBER) kit.accent else quiet),
            maxLines = 1, modifier = Modifier.widthIn(min = 24.dp),
        )
        if (showsArt(kit)) {
            val side = if (kit.options.artwork == TerminalArtwork.LARGE) kit.rowHeight - 6.dp else minOf(28.dp, kit.rowHeight - 10.dp)
            TerminalCover(kit, item.thumbnailUrl, Modifier.size(side))
        }
        Column(Modifier.weight(1f)) {
            Text(
                name, style = kit.text(14.sp, if (isSong) FontWeight.Normal else FontWeight.SemiBold, front),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            if (kit.options.density != TerminalDensity.DENSE && item.subtitle.isNotBlank()) {
                Text(item.subtitle, style = kit.text(11.sp, color = quiet), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (hold != null) {
            Box(
                Modifier.width(36.dp).height(kit.rowHeight)
                    .clickable { hold(item) }
                    .semantics { contentDescription = "More for ${item.title}" },
                contentAlignment = Alignment.Center,
            ) { Text("···", style = kit.text(14.sp, FontWeight.Bold, front)) }
        }
    }
}

/** Amber CRT's collections: preset keys, three to a row. */
@Composable
private fun Presets(kit: TerminalKit, shelf: HomeShelf, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        shelf.items.take(9).chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { item ->
                    Column(
                        Modifier.weight(1f).heightIn(min = 56.dp).border(1.dp, kit.ink)
                            .terminalPress(item, open, hold).padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                    ) {
                        if (kit.options.artwork == TerminalArtwork.LARGE) {
                            TerminalCover(kit, item.thumbnailUrl, Modifier.fillMaxWidth().aspectRatio(1f), CARD_ART_PX)
                        }
                        Text(
                            item.title.uppercase(), style = kit.text(11.sp, FontWeight.Bold), maxLines = 2,
                            overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                        )
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Retro System's collections: folders, four to a row. */
@Composable
private fun Folders(kit: TerminalKit, shelf: HomeShelf, open: (ShelfItem) -> Unit, hold: ((ShelfItem) -> Unit)?) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        shelf.items.take(8).chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { item ->
                    Column(
                        Modifier.weight(1f).terminalPress(item, open, hold),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Folder(
                            kit, if (kit.options.artwork == TerminalArtwork.HIDDEN) null else item.thumbnailUrl,
                            Modifier.width(52.dp).height(if (kit.options.artwork == TerminalArtwork.LARGE) 56.dp else 42.dp),
                        )
                        Text(item.title, style = kit.text(10.sp), maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                    }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** A desktop folder, with the cover on its face when artwork is on. */
@Composable
internal fun Folder(kit: TerminalKit, art: String?, modifier: Modifier) {
    Column(modifier) {
        Box(Modifier.width(22.dp).height(6.dp).background(kit.ink))
        Box(Modifier.fillMaxSize().background(kit.screen).border(2.dp, kit.ink)) {
            if (art != null) TerminalCover(kit, art, Modifier.fillMaxSize().padding(4.dp), CARD_ART_PX)
        }
    }
}

/** The top of a terminal Home: what is playing, in the layout's own manner, then the first shelf. */
@Composable
internal fun TerminalHero(
    style: HomeStyle,
    shelf: HomeShelf,
    width: Dp,
    open: (ShelfItem) -> Unit,
    hold: ((ShelfItem) -> Unit)?,
) {
    val kit = terminalKit(style.terminalLook ?: TerminalLook.MATRIX)
    Column(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(start = Gutter, end = Gutter, top = 8.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when (kit.look) {
                TerminalLook.MATRIX -> {
                    Text("VELORA tty1 · connected", style = kit.text(12.sp, color = kit.dim))
                    Prompt(kit, "now --resume")
                    NowBox(kit, shelf, null, open)
                }
                TerminalLook.AMBER -> {
                    Banner(kit, "VELORA/AMBER", DateFormat.getTimeInstance(DateFormat.SHORT).format(Date()))
                    NowBox(kit, shelf, "ON AIR", open)
                }
                TerminalLook.CYBER -> {
                    Banner(kit, "VELORA//SYS", "● LINK OK")
                    Text("// ACTIVE STREAM", style = kit.text(12.sp, FontWeight.Bold, kit.accent).copy(letterSpacing = 2.sp))
                    NowBox(kit, shelf, null, open)
                }
                TerminalLook.UNIX -> {
                    Text("$ velora", style = kit.text(14.sp))
                    Text("# playing", style = kit.text(13.sp, color = kit.dim), modifier = Modifier.padding(top = 8.dp))
                    NowBox(kit, shelf, null, open)
                }
                TerminalLook.RETRO -> NowBox(kit, shelf, "Now Playing", open)
                TerminalLook.DOS -> {
                    Text("C:\\MUSIC>_", style = kit.text(14.sp, FontWeight.Bold))
                    NowBox(kit, shelf, "NOW PLAYING", open)
                }
            }
        }
        TerminalShelfSection(style, shelf, width, open, hold)
    }
}

@Composable
private fun Banner(kit: TerminalKit, title: String, trailing: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title, style = kit.text(21.sp, FontWeight.ExtraBold, kit.accent), maxLines = 1,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        Text(trailing, style = kit.text(12.sp, color = kit.dim))
    }
}

/** What's playing, with the transport; before anything has played, the shelf's first pick. */
@Composable
private fun NowBox(kit: TerminalKit, shelf: HomeShelf, title: String?, open: (ShelfItem) -> Unit) {
    val home = LocalConceptHome.current
    val song = home?.song
    val lead = shelf.items.firstOrNull() ?: return
    TerminalPanel(kit, title = title) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (showsArt(kit)) {
                    val side = if (kit.options.artwork == TerminalArtwork.LARGE) 84.dp else 52.dp
                    TerminalCover(kit, song?.thumbnailUrl ?: lead.thumbnailUrl, Modifier.size(side), CARD_ART_PX)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(song?.title ?: lead.title, style = kit.text(16.sp, FontWeight.Bold), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(song?.artist ?: lead.subtitle, style = kit.text(12.sp, color = kit.dim), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (song != null) HomeProgress(kit, home)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (song != null) TerminalKey(kit, "|◀◀", "Previous", Modifier.weight(1f)) { home.onPrevious() }
                val playing = home?.isPlaying == true
                TerminalKey(kit, if (playing) "PAUSE" else "▶ PLAY", if (playing) "Pause" else "Play", Modifier.weight(1f), filled = true) {
                    if (song != null) home.onPlayPause() else open(lead)
                }
                if (song != null) TerminalKey(kit, "▶▶|", "Next", Modifier.weight(1f)) { home.onNext() }
            }
        }
    }
}

/** The playing song's bar and times. On its own, so the position redraws only this. */
@Composable
private fun HomeProgress(kit: TerminalKit, home: ConceptHome) {
    val times by produceState(0L to 0L, home.song?.videoId, home.isPlaying) {
        while (true) {
            value = home.progress()
            // A restored song has no length until the player has read it.
            if (!home.isPlaying && value.second > 0) break
            delay(1000)
        }
    }
    val (position, duration) = times
    if (duration <= 0) return
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TerminalSegments(kit, if (duration > 0) position.toFloat() / duration else 0f, Modifier.weight(1f), count = 20)
        Text("${terminalTime(position)}/${terminalTime(duration)}", style = kit.text(11.sp, color = kit.dim))
    }
}
