package com.music.bitchord.ui.velora

import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.GraphicEq
import com.music.bitchord.ui.velora.homePickerOrder
import com.music.bitchord.ui.velora.libraryPickerOrder
import com.music.bitchord.ui.velora.packPickerOrder
import com.music.bitchord.ui.velora.playerPickerOrder
import androidx.compose.material.icons.outlined.Grid4x4
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.FlightTakeoff
import com.music.bitchord.ui.velora.BrutalBlocks
import com.music.bitchord.ui.velora.DesignLine
import com.music.bitchord.ui.velora.drawLineBackdrop
import com.music.bitchord.ui.velora.line
import androidx.compose.ui.graphics.luminance
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import android.widget.Toast
import kotlinx.coroutines.launch
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Hexagon
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.asImageBitmap
import com.music.bitchord.ui.velora.LockScreenStyle
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.music.bitchord.ui.tour.AppearanceTargets
import com.music.bitchord.ui.tour.AppearanceTour
import com.music.bitchord.ui.tour.tourTarget
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.AppIcon
import com.music.bitchord.R
import com.music.bitchord.ui.player.VeloraProgressPreview
import com.music.bitchord.ui.screens.RowDivider
import com.music.bitchord.ui.screens.SettingsGroup
import com.music.bitchord.ui.screens.SettingsRow
import com.music.bitchord.ui.theme.rememberArtworkPalette
import kotlin.math.roundToInt

/** The pages of VELORA's Appearance Studio, each a route of its own. */
enum class VeloraPage(val title: String) {
    HUB("Appearance"),
    PACKS("Experience Packs"),
    THEMES("Themes"),
    BACKGROUNDS("Backgrounds"),
    HOME("Home Layout"),
    HOME_STUDIO("Home Studio"),
    TERMINAL("Terminal Studio"),
    PLAYER("Player Layout"),
    LIBRARY("Library Layout"),
    PROGRESS("Progress Bar Studio"),
    CONTROLS("Player Controls"),
    FONTS("Font Studio"),
    LYRICS("Lyrics Style Studio"),
    LOCK_SCREEN("Lock Screen Studio"),
    STUDIO("Custom Theme Studio"),
    THEME_EDITOR("Edit Theme"),
    ICONS("App Icon"),
    DEVELOPER("Developer"),
    CREDITS("Open Source Credits"),
    UPDATES("Software Update"),
}

/** Opens a Studio page; provided by the app shell. */
val LocalVeloraNavigate = staticCompositionLocalOf<(VeloraPage) -> Unit> { {} }

/** The theme open in the editor; held outside the page so it survives recomposition and rotation of the route. */
private object EditorState {
    var draft by mutableStateOf<CustomTheme?>(null)
}

@Composable
fun VeloraStudioPage(page: VeloraPage, contentPadding: PaddingValues, onBack: () -> Unit) {
    LazyColumn(contentPadding = contentPadding) {
        item(key = page.name) {
            if (page != VeloraPage.HUB) com.music.bitchord.ui.screens.SettingsPageTitle(page.title)
            when (page) {
                VeloraPage.HUB -> Hub()
                VeloraPage.PACKS -> Packs()
                VeloraPage.THEMES -> Themes()
                VeloraPage.BACKGROUNDS -> Backgrounds()
                VeloraPage.HOME -> HomeGallery()
                VeloraPage.HOME_STUDIO -> HomeStudioPage()
                VeloraPage.TERMINAL -> TerminalStudio()
                VeloraPage.PLAYER -> PlayerGallery()
                VeloraPage.LIBRARY -> LibraryGallery()
                VeloraPage.PROGRESS -> ProgressStudio()
                VeloraPage.CONTROLS -> ControlStudio()
                VeloraPage.FONTS -> FontStudio()
                VeloraPage.LYRICS -> LyricsStudio()
                VeloraPage.LOCK_SCREEN -> LockScreenStudio()
                VeloraPage.STUDIO -> ThemeStudio()
                VeloraPage.THEME_EDITOR -> ThemeEditor(onBack)
                VeloraPage.ICONS -> IconPicker()
                VeloraPage.DEVELOPER -> DeveloperProfile()
                VeloraPage.CREDITS -> Credits()
                VeloraPage.UPDATES -> SoftwareUpdatePage()
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

// ---- Settings entry ---------------------------------------------------------

/** VELORA's rows at the top of Settings: the brand, Appearance and the developer. */
@Composable
fun VeloraSettingsEntry() {
    val open = LocalVeloraNavigate.current
    val pack by VeloraAppearance.experience.collectAsStateWithLifecycle()
    val theme by VeloraAppearance.theme.collectAsStateWithLifecycle()
    BrandHeader()
    SettingsGroup(topSpacing = 4.dp) {
        SettingsRow(Icons.Rounded.Palette, "Appearance", subtitle = "Themes, layouts, backgrounds and packs",
            value = pack?.title ?: theme.title, onClick = { open(VeloraPage.HUB) })
        RowDivider()
        val update by com.music.bitchord.data.AppUpdateChecker.latest.collectAsStateWithLifecycle()
        SettingsRow(Icons.Rounded.SystemUpdate, "Software Update", subtitle = "VELORA ${com.music.bitchord.BuildConfig.VERSION_NAME}",
            badge = update?.let { "1" }, onClick = { open(VeloraPage.UPDATES) })
        RowDivider()
        SettingsRow(Icons.Rounded.Person, "Developer", subtitle = "Developed by ${Developer.NAME}", onClick = { open(VeloraPage.DEVELOPER) })
        RowDivider()
        SettingsRow(Icons.Rounded.Info, "Open Source Credits", subtitle = Brand.UPSTREAM_CREDIT, onClick = { open(VeloraPage.CREDITS) })
    }
}

// ---- Hub --------------------------------------------------------------------

@Composable
private fun Hub() {
    val open = LocalVeloraNavigate.current
    val pack by VeloraAppearance.experience.collectAsStateWithLifecycle()
    val theme by VeloraAppearance.theme.collectAsStateWithLifecycle()
    val bg by VeloraAppearance.background.collectAsStateWithLifecycle()
    val home by VeloraAppearance.homeStyle.collectAsStateWithLifecycle()
    val player by VeloraAppearance.playerStyle.collectAsStateWithLifecycle()
    val library by VeloraAppearance.library.collectAsStateWithLifecycle()
    val progress by VeloraAppearance.progress.collectAsStateWithLifecycle()
    val controls by VeloraAppearance.controlStyle.collectAsStateWithLifecycle()
    val glass by VeloraAppearance.glass.collectAsStateWithLifecycle()
    val motion by VeloraAppearance.motion.collectAsStateWithLifecycle()
    val fonts by VeloraAppearance.fonts.collectAsStateWithLifecycle()
    val lyrics by VeloraAppearance.lyrics.collectAsStateWithLifecycle()
    var confirmReset by remember { mutableStateOf(false) }

    BrandHeader()
    SettingsGroup(header = "Looks", footer = "A pack sets the theme, background, layouts and glass together. Change any part afterwards.") {
        SettingsRow(Icons.Rounded.AutoAwesome, "Experience Packs", value = pack?.title ?: "Custom", onClick = { open(VeloraPage.PACKS) })
        RowDivider()
        SettingsRow(Icons.Rounded.Palette, "Theme", value = theme.title, onClick = { open(VeloraPage.THEMES) })
        RowDivider()
        SettingsRow(Icons.Rounded.Brush, "Custom Theme Studio", onClick = { open(VeloraPage.STUDIO) })
        RowDivider()
        SettingsRow(Icons.Rounded.Wallpaper, "Background", value = bg.title, onClick = { open(VeloraPage.BACKGROUNDS) })
        RowDivider()
        SettingsRow(
            Icons.Rounded.Tune, "Retro Styles",
            value = RetroStyle.entries.firstOrNull { it.home == home }?.title, onClick = { open(VeloraPage.TERMINAL) },
        )
    }
    SettingsGroup(header = "Layouts") {
        SettingsRow(Icons.Rounded.Home, "Home", value = if (VeloraAppearance.homeStudio.collectAsStateWithLifecycle().value.enabled) "Home Studio" else home.title, onClick = { open(VeloraPage.HOME) })
        RowDivider()
        SettingsRow(Icons.Rounded.PlayCircle, "Player", value = player.title, onClick = { open(VeloraPage.PLAYER) })
        RowDivider()
        SettingsRow(Icons.Rounded.LibraryMusic, "Library", value = library.title, onClick = { open(VeloraPage.LIBRARY) })
        RowDivider()
        SettingsRow(Icons.Rounded.LinearScale, "Progress Bar", value = progress.style.title, onClick = { open(VeloraPage.PROGRESS) })
        RowDivider()
        SettingsRow(Icons.Rounded.Tune, "Player Controls", value = controls.title, onClick = { open(VeloraPage.CONTROLS) })
    }
    SettingsGroup(header = "Type and lyrics") {
        SettingsRow(Icons.Rounded.TextFields, "Font Studio", value = fonts.ui.title, onClick = { open(VeloraPage.FONTS) })
        RowDivider()
        SettingsRow(Icons.Rounded.Lyrics, "Lyrics Style Studio", value = lyrics.layout.title, onClick = { open(VeloraPage.LYRICS) })
    }
    SettingsGroup(header = "Lock screen") {
        val lock by VeloraAppearance.lockScreen.collectAsStateWithLifecycle()
        SettingsRow(Icons.Rounded.Lock, "Lock Screen Studio", value = lock.style.title, onClick = { open(VeloraPage.LOCK_SCREEN) })
    }
    SettingsGroup(header = "Surfaces", footer = "Reduced glass and calm motion are lightest on battery. The system's Remove animations setting always wins.") {
        Picker("Glass", GlassIntensity.entries, glass, { it.title }, VeloraAppearance::setGlass)
        RowDivider()
        Picker("Motion", MotionIntensity.entries, motion, { it.title }, VeloraAppearance::setMotion)
    }
    SettingsGroup(header = "Icon") {
        SettingsRow(Icons.Rounded.Image, "App Icon", onClick = { open(VeloraPage.ICONS) })
    }
    SettingsGroup(header = "Reset") {
        SettingsRow(Icons.Rounded.Refresh, "Reset All Appearance", subtitle = "Your saved themes and packs are kept.", onClick = { confirmReset = true })
    }
    if (confirmReset) {
        Confirm("Reset all appearance?", "Themes, backgrounds, layouts, progress and controls go back to their defaults.", "Reset",
            onConfirm = { VeloraAppearance.resetAll(); confirmReset = false }, onDismiss = { confirmReset = false })
    }
}

// ---- Packs ------------------------------------------------------------------

@Composable
private fun Packs() {
    val context = LocalContext.current
    val current by VeloraAppearance.experience.collectAsStateWithLifecycle()
    val custom by VeloraAppearance.customPacks.collectAsStateWithLifecycle()
    val customId by VeloraAppearance.customPackId.collectAsStateWithLifecycle()
    var naming by remember { mutableStateOf<CustomPack?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<CustomPack?>(null) }
    val io = rememberArchiveIo(context)

    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        RandomPackCard()
        packPickerOrder.forEach { pack ->
            PackCard(pack, selected = current == pack) { VeloraAppearance.apply(pack) }
        }
    }
    SettingsGroup(header = "My packs", footer = "Save the look you have now as a pack. Packs export as JSON that the iOS app reads too.") {
        SettingsRow(Icons.Rounded.Save, "Save Current Look as Pack", onClick = { creating = true })
        custom.forEach { p ->
            RowDivider()
            SettingsRow(
                icon = if (p.id == customId) Icons.Rounded.Check else Icons.Rounded.Style,
                title = p.name,
                subtitle = listOf(ThemeId.stored(p.theme).title, HomeStyle.stored(p.home).title, PlayerStyle.stored(p.player).title).joinToString(" · "),
                onClick = { VeloraAppearance.applyCustomPack(p) },
                trailing = {
                    RowActions(
                        onEdit = { naming = p },
                        onDuplicate = { VeloraAppearance.saveCustomPack(p.duplicated()) },
                        onDelete = { deleting = p },
                    )
                },
            )
        }
    }
    SettingsGroup(header = "Share") {
        SettingsRow(Icons.Rounded.FileUpload, "Export Themes and Packs", onClick = { io.export() })
        RowDivider()
        SettingsRow(Icons.Rounded.FileDownload, "Import…", onClick = { io.import() })
    }
    if (creating) NameDialog("Save pack", "My Pack", onDone = { VeloraAppearance.saveCustomPack(VeloraAppearance.currentAsPack(it)); creating = false }, onDismiss = { creating = false })
    naming?.let { p ->
        NameDialog("Rename pack", p.name, onDone = { VeloraAppearance.saveCustomPack(p.copy(name = it)); naming = null }, onDismiss = { naming = null })
    }
    deleting?.let { p ->
        Confirm("Delete “${p.name}”?", "This can't be undone.", "Delete", onConfirm = { VeloraAppearance.deleteCustomPack(p.id); deleting = null }, onDismiss = { deleting = null })
    }
}

private fun packSpec(p: ExperiencePack): BackgroundSpec {
    val t = AppearanceTheme.resolve(p.theme, systemIsDark = true)
    return BackgroundSpec(p.background, BackgroundTuning(), t.accentColor, t.canvasColor, p.background.forcesDark || t.isDark)
}

/** The Random card's face: a three-colour sweep with the shuffle glyph (iOS RandomPackCard). */
private val RandomSweep = androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF7C5CFF), Color(0xFFFF5C8A), Color(0xFFFFB547)))

/** Random, at the head of the packs: a new theme, background and layouts on every tap. */
@Composable
private fun RandomPackCard() {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val tokens = LocalVeloraTokens.current
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(tokens.cardFill).border(0.5.dp, tokens.cardStroke, shape)
            .clickable(onClickLabel = "Apply a random look") {
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                VeloraAppearance.applyRandom()
            }.padding(14.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(16.dp)).background(RandomSweep)) {
            Icon(Icons.Rounded.Shuffle, null, tint = Color.White, modifier = Modifier.align(Alignment.BottomStart).padding(14.dp).size(26.dp))
            Text("Surprise me", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = Color.White,
                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.35f)).padding(horizontal = 10.dp, vertical = 4.dp))
        }
        Text("Random", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 12.dp))
        Text("A new mix on every tap: a random theme, background, Home, player and Library. Keep tapping until one feels right.",
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 6.dp))
    }
}

/** Random in the appearance sheet's pack row. */
@Composable
private fun MiniRandomCard() {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    Column(
        Modifier.width(132.dp).clickable(onClickLabel = "Apply a random look") {
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
            VeloraAppearance.applyRandom()
        }.semantics(mergeDescendants = true) { contentDescription = "Random" },
    ) {
        Box(Modifier.size(132.dp, 110.dp).clip(RoundedCornerShape(18.dp)).background(RandomSweep)) {
            Icon(Icons.Rounded.Shuffle, null, tint = Color.White, modifier = Modifier.align(Alignment.BottomStart).padding(12.dp).size(26.dp))
        }
        Text("Random", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun PackCard(pack: ExperiencePack, selected: Boolean, onClick: () -> Unit) {
    val spec = packSpec(pack)
    val accent = LocalVeloraTheme.current.accentColor
    val tokens = LocalVeloraTokens.current
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(tokens.cardFill)
            .border(if (selected) 2.dp else 0.5.dp, if (selected) accent else tokens.cardStroke, shape)
            .clickable(onClick = onClick).padding(14.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(112.dp).clip(RoundedCornerShape(16.dp)).border(0.5.dp, tokens.cardStroke, RoundedCornerShape(16.dp))) {
            BackgroundPreview(spec, Modifier.fillMaxWidth().height(112.dp))
            Box(Modifier.align(Alignment.BottomStart).padding(14.dp).size(22.dp).background(spec.accent, CircleShape))
            if (pack == ExperiencePack.recommended) {
                Text("Recommended", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = Color.Black,
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).clip(CircleShape).background(Color(0xFFF6B04A)).padding(horizontal = 10.dp, vertical = 4.dp))
            } else if (selected) {
                Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).size(22.dp).background(accent, CircleShape).padding(3.dp))
            }
        }
        Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(pack.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            if (selected && pack == ExperiencePack.recommended) Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Text(pack.concept, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 6.dp))
        Text(
            listOf("${pack.theme.title} theme", pack.background.title, "Home ${pack.home.title}", "Library ${pack.library.title}", "Player ${pack.player.title}").joinToString(" · "),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp),
        )
    }
}

// ---- Themes -----------------------------------------------------------------

@Composable
private fun Themes() {
    val open = LocalVeloraNavigate.current
    val chosen by VeloraAppearance.theme.collectAsStateWithLifecycle()
    val accent by VeloraAppearance.customAccent.collectAsStateWithLifecycle()
    val schedule by VeloraAppearance.schedule.collectAsStateWithLifecycle()
    val oled by VeloraAppearance.lowPowerOLED.collectAsStateWithLifecycle()
    val layoutColors by VeloraAppearance.layoutColors.collectAsStateWithLifecycle()
    val studio by VeloraAppearance.customThemes.collectAsStateWithLifecycle()
    val dark = MaterialTheme.colorScheme.background.luminanceIsDark()

    Note(if (schedule.enabled) "The schedule is choosing the theme. Turn it off below to pick one." else null)
    val themes = ThemeId.entries.filter { it != ThemeId.STUDIO || studio.isNotEmpty() }
    Grid(themes, columns = 2) { id ->
        val t = AppearanceTheme.resolve(id, dark, accent, studio = studio.firstOrNull())
        Swatch(id.title, t.canvasColor, t.elevatedColor, t.accentColor, selected = chosen == id) {
            if (id == ThemeId.STUDIO) open(VeloraPage.STUDIO) else VeloraAppearance.setTheme(id)
        }
    }
    if (chosen == ThemeId.CUSTOM) {
        SettingsGroup(header = "Custom accent") {
            ColorField("Accent", accent.hex) { VeloraAppearance.setCustomAccent(it) }
        }
    }
    SettingsGroup(header = "Schedule", footer = "Switches between a day and a night theme at the times you choose.") {
        ToggleRow("Day and Night Schedule", schedule.enabled) { VeloraAppearance.setSchedule(schedule.copy(enabled = it)) }
        if (schedule.enabled) {
            RowDivider()
            Picker("Day theme", ThemeId.entries.filter { it != ThemeId.STUDIO }, ThemeId.stored(schedule.dayTheme), { it.title }) {
                VeloraAppearance.setSchedule(schedule.copy(dayTheme = it.raw))
            }
            RowDivider()
            Picker("Night theme", ThemeId.entries.filter { it != ThemeId.STUDIO }, ThemeId.stored(schedule.nightTheme), { it.title }) {
                VeloraAppearance.setSchedule(schedule.copy(nightTheme = it.raw))
            }
            RowDivider()
            Picker("Day starts", hours, schedule.dayStarts / 60, ::hourLabel) { VeloraAppearance.setSchedule(schedule.copy(dayStarts = it * 60)) }
            RowDivider()
            Picker("Night starts", hours, schedule.nightStarts / 60, ::hourLabel) { VeloraAppearance.setSchedule(schedule.copy(nightStarts = it * 60)) }
        }
    }
    SettingsGroup(footer = "While Battery Saver is on, the app turns pure black.") {
        ToggleRow("OLED Under Battery Saver", oled, VeloraAppearance::setLowPowerOLED)
        RowDivider()
        ToggleRow("Layout Colours", layoutColors, VeloraAppearance::setLayoutColors)
    }
    ResetGroup("Reset Themes") { VeloraAppearance.resetThemes() }
}

private val hours = (0..23).toList()
private fun hourLabel(h: Int) = "%02d:00".format(h)

// ---- Backgrounds ------------------------------------------------------------

@Composable
private fun Backgrounds() {
    val chosen by VeloraAppearance.background.collectAsStateWithLifecycle()
    val tuning by VeloraAppearance.tuning.collectAsStateWithLifecycle()
    val theme = LocalVeloraTheme.current
    val dark = MaterialTheme.colorScheme.background.luminanceIsDark()
    // The artwork backgrounds' tiles show the playing cover's own colours.
    val art by VeloraNowPlaying.artworkUrl.collectAsStateWithLifecycle()
    val palette = rememberArtworkPalette(art, dark = true)

    val photo by VeloraPhoto.image.collectAsStateWithLifecycle()
    val photoBlur by VeloraAppearance.photoBlur.collectAsStateWithLifecycle()
    val photos = rememberPhotoChooser()

    Note("Every background is a still image: nothing animates, so none costs battery while you listen. The Artwork backgrounds change colour with the song.")
    if (chosen == AppBackground.MY_PHOTO) {
        SettingsGroup(header = "My Photo") {
            SettingsRow(Icons.Rounded.Image, "Change Photo", onClick = photos.pick)
            RowDivider()
            SliderLine("Blur", photoBlur, 0f..1f) { VeloraAppearance.setPhotoBlur((it * 20).roundToInt() / 20f) }
        }
    }
    Grid(AppBackground.entries, columns = 2) { bg ->
        val spec = BackgroundSpec(
            bg, tuning, theme.accentColor, theme.canvasColor, bg.forcesDark || dark,
            artwork = palette?.takeIf { bg.followsArtwork }?.let { listOf(it.accent, it.wash, it.elevated) },
            artworkBase = palette?.takeIf { bg.followsArtwork }?.let { Rgb.of(it.background).scaled(0.45).color },
            photo = photo.takeIf { bg == AppBackground.MY_PHOTO },
            photoBlur = if (bg == AppBackground.MY_PHOTO) photoBlur else 0f,
        )
        Column(Modifier.clickable { photos.choose(bg) }) {
            Box(
                Modifier.fillMaxWidth().aspectRatio(1.4f).clip(RoundedCornerShape(16.dp))
                    .border(if (chosen == bg) 2.dp else 0.5.dp, if (chosen == bg) theme.accentColor else MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
            ) { BackgroundPreview(spec, Modifier.fillMaxWidth().aspectRatio(1.4f)) }
            Text(bg.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 6.dp))
            Text(bg.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        }
    }
    if (chosen.takesTuning) {
        SettingsGroup(header = "Tuning") {
            SliderLine("Intensity", tuning.intensity, BackgroundTuning.intensityRange) { VeloraAppearance.setTuning(tuning.copy(intensity = it)) }
            RowDivider()
            SliderLine("Brightness", tuning.brightness, BackgroundTuning.brightnessRange) { VeloraAppearance.setTuning(tuning.copy(brightness = it)) }
        }
    }
    ResetGroup("Reset Backgrounds") { VeloraAppearance.resetBackgrounds() }
}

/** Choosing a background, with My Photo's own step: pick a picture first when there isn't one yet. */
private class PhotoChooser(val pick: () -> Unit, val choose: (AppBackground) -> Unit)

@Composable
private fun rememberPhotoChooser(): PhotoChooser {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val app = context.applicationContext
        scope.launch {
            val kept = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { VeloraPhotoStore.use(app, uri) }
            if (kept) VeloraAppearance.setBackground(AppBackground.MY_PHOTO)
            else Toast.makeText(app, "That picture couldn't be used. Try another one.", Toast.LENGTH_LONG).show()
        }
    }
    val pick = { picker.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    return PhotoChooser(pick) { bg ->
        if (bg == AppBackground.MY_PHOTO && VeloraPhoto.image.value == null) pick() else VeloraAppearance.setBackground(bg)
    }
}

// ---- Layout galleries -------------------------------------------------------

@Composable
private fun HomeGallery() {
    val chosen by VeloraAppearance.homeStyle.collectAsStateWithLifecycle()
    val studio by VeloraAppearance.homeStudio.collectAsStateWithLifecycle()
    val open = LocalVeloraNavigate.current
    SettingsGroup(topSpacing = 4.dp) {
        SettingsRow(
            Icons.Rounded.AutoAwesome, "Home Studio",
            subtitle = "Build your own Home: choose the sections, their order and the style of each.",
            value = if (studio.enabled) "On" else null,
            onClick = { open(VeloraPage.HOME_STUDIO) },
        )
    }
    // The terminal layouts are chosen from Retro Styles, so they aren't listed twice.
    val layouts = homePickerOrder
    Note("${layouts.size} ways to lay out Home.")
    Grid(layouts, columns = 2) { s ->
        LayoutCard(s.title, s.summary, !studio.enabled && chosen == s, { VeloraAppearance.setHomeStyle(s) }) { homeSketch(s, it) }
    }
    ResetGroup("Reset Layouts") { VeloraAppearance.resetLayouts() }
}

@Composable
private fun PlayerGallery() {
    val chosen by VeloraAppearance.playerStyle.collectAsStateWithLifecycle()
    val turns by VeloraAppearance.vinylTurns.collectAsStateWithLifecycle()
    val backdrop by VeloraAppearance.playerBackdrop.collectAsStateWithLifecycle()
    // The terminal looks are chosen from Retro Styles, so they aren't listed twice.
    val layouts = playerPickerOrder
    Note("${layouts.size} Now Playing layouts.")
    Grid(layouts, columns = 2) { s ->
        LayoutCard(s.title, s.summary, chosen == s, { VeloraAppearance.setPlayerStyle(s) }) { playerSketch(s, it) }
    }
    SettingsGroup(header = "Options") {
        ToggleRow("Vinyl Turns While Playing", turns, VeloraAppearance::setVinylTurns)
        RowDivider()
        SliderLine("Backdrop Strength", backdrop, 0.3f..1f, onChange = VeloraAppearance::setPlayerBackdrop)
    }
    ResetGroup("Reset Player Layouts") { VeloraAppearance.resetPlayerLayouts() }
}

@Composable
private fun LibraryGallery() {
    val chosen by VeloraAppearance.library.collectAsStateWithLifecycle()
    Note("${LibraryAppearance.entries.size} ways to show what you've saved.")
    Grid(libraryPickerOrder, columns = 2) { s ->
        LayoutCard(s.title, s.summary, chosen == s, { VeloraAppearance.setLibrary(s) }) { librarySketch(s, it) }
    }
}

@Composable
private fun LayoutCard(title: String, summary: String, selected: Boolean, onClick: () -> Unit, sketch: DrawScope.(Sketch) -> Unit) {
    val theme = LocalVeloraTheme.current
    val tokens = LocalVeloraTokens.current
    val ink = MaterialTheme.colorScheme.onBackground
    val s = Sketch(theme.accentColor, ink.copy(alpha = 0.16f), ink.copy(alpha = 0.32f), MaterialTheme.colorScheme.background)
    Column(Modifier.clickable(onClick = onClick)) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(0.62f).clip(RoundedCornerShape(18.dp)).background(tokens.cardFill)
                .border(if (selected) 2.dp else 0.5.dp, if (selected) theme.accentColor else tokens.cardStroke, RoundedCornerShape(18.dp)),
        ) {
            Canvas(Modifier.fillMaxWidth().aspectRatio(0.62f)) { sketch(s) }
            if (selected) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(20.dp).background(theme.accentColor, CircleShape).padding(3.dp))
        }
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 6.dp))
        Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3)
    }
}

// ---- Progress Bar Studio ----------------------------------------------------

@Composable
private fun ProgressStudio() {
    val o by VeloraAppearance.progress.collectAsStateWithLifecycle()
    Note("Wave and Spectrum are fixed decorative shapes, not an analysis of the audio.")
    Box(Modifier.padding(horizontal = 20.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color(0xFF15131A)).padding(horizontal = 18.dp, vertical = 22.dp)) {
        VeloraProgressPreview(o)
    }
    SettingsGroup(header = "Style") {
        ProgressStyle.entries.forEachIndexed { i, st ->
            if (i > 0) RowDivider()
            SettingsRow(title = st.title, subtitle = st.summary, onClick = { VeloraAppearance.setProgress(o.copy(style = st)) },
                trailing = { if (o.style == st) Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary) })
        }
    }
    SettingsGroup(header = "Options") {
        if (o.style.takesThickness) {
            SliderLine("Thickness", o.thickness.toFloat(), 2f..12f, label = "${o.thickness.roundToInt()} pt") { VeloraAppearance.setProgress(o.copy(thickness = it.toDouble())) }
            RowDivider()
        }
        ToggleRow("Show Thumb", o.showsThumb) { VeloraAppearance.setProgress(o.copy(showsThumb = it)) }
        RowDivider()
        Picker("Time labels", ProgressTimeLabels.entries, o.timeLabels, { it.title }) { VeloraAppearance.setProgress(o.copy(timeLabels = it)) }
        RowDivider()
        ToggleRow("Own Accent", o.accentHex != null) { VeloraAppearance.setProgress(o.copy(accentHex = if (it) "#D673ED" else null)) }
        o.accentHex?.let { hex ->
            RowDivider()
            ColorField("Accent", hex) { VeloraAppearance.setProgress(o.copy(accentHex = it.hex)) }
        }
    }
    ResetGroup("Reset Progress Bar") { VeloraAppearance.resetProgress() }
}

// ---- Font Studio (iOS: FontStudioScreen) -------------------------------------

/** "Rounded · Editorial titles", or just the one face when both are the same. */
private fun fontsSummary(f: FontOptions) = if (f.ui == f.titles) f.ui.title else "${f.ui.title} · ${f.titles.title} titles"

/** The Fonts tile: the interface face as a large "Aa" and a song title set in the title face. */
@Composable
private fun FontTilePreview(fonts: FontOptions, accent: Color, canvas: Color) {
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(accent.copy(alpha = 0.35f), canvas)))) {
        Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
            Text("Aa", fontFamily = fonts.ui.family, fontSize = 50.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
            Text("Midnight City", fontFamily = fonts.titles.family, fontWeight = fonts.titleWeight.weight, fontSize = (17 * fonts.titleScale).sp, color = Color.White, maxLines = 1)
            Text(fonts.ui.faceName, fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f), maxLines = 1)
        }
    }
}

/** A family as a tile: "Aa" set in it, its name and the face behind it. */
@Composable
private fun FamilyTile(family: FontFamilyChoice, selected: Boolean, onClick: () -> Unit) {
    val accent = LocalVeloraTheme.current.accentColor
    val tokens = LocalVeloraTokens.current
    val shape = RoundedCornerShape(16.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(tokens.cardFill)
            .border(if (selected) 2.dp else 0.5.dp, if (selected) accent else tokens.cardStroke, shape)
            .clickable(onClick = onClick).padding(12.dp)
            .semantics(mergeDescendants = true) { contentDescription = family.title; this.selected = selected },
    ) {
        Text("Aa", fontFamily = family.family, fontSize = 30.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
        Text(family.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
        Text(family.faceName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

@Composable
private fun FontStudio() {
    val f by VeloraAppearance.fonts.collectAsStateWithLifecycle()
    val open = LocalVeloraNavigate.current
    val tokens = LocalVeloraTokens.current
    Note("Faces come from the phone itself; nothing is downloaded. Where a face isn't on this phone, the nearest one stands in.")
    // Live preview: the interface face, then a song row in the title face.
    Column(Modifier.padding(horizontal = 20.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(tokens.cardFill).padding(18.dp)) {
        Text("Listen Now", fontFamily = f.ui.family, fontSize = (28 * f.uiScale).sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Feel every sound.", fontFamily = f.ui.family, fontSize = (14 * f.uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Text("Midnight City", style = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold).songTitle(f), color = MaterialTheme.colorScheme.onBackground)
        Text("M83 · Hurry Up, We're Dreaming", fontFamily = f.ui.family, fontSize = (13 * f.uiScale).sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    SectionTitle("Interface", "Menus, headings and everything else.")
    Grid(FontFamilyChoice.entries, 3) { fam -> FamilyTile(fam, f.ui == fam) { VeloraAppearance.setFonts(f.copy(ui = fam)) } }
    SettingsGroup(header = "Text size") {
        SliderLine("Size", f.uiSize.toFloat(), -2f..2f, label = when (f.uiSize) { -2 -> "Smallest"; -1 -> "Smaller"; 0 -> "Default"; 1 -> "Larger"; else -> "Largest" }) {
            VeloraAppearance.setFonts(f.copy(uiSize = it.roundToInt()))
        }
    }
    SectionTitle("Song titles", "Titles in lists, the mini player and Now Playing.")
    Grid(FontFamilyChoice.entries, 3) { fam -> FamilyTile(fam, f.titles == fam) { VeloraAppearance.setFonts(f.copy(titles = fam)) } }
    SettingsGroup(header = "Title style") {
        Picker("Weight", FontWeightChoice.entries, f.titleWeight, { it.title }) { VeloraAppearance.setFonts(f.copy(titleWeight = it)) }
        RowDivider()
        SliderLine("Size", f.titleScale.toFloat(), 0.8f..1.3f, label = "${(f.titleScale * 100).roundToInt()}%") {
            VeloraAppearance.setFonts(f.copy(titleScale = (it * 20).roundToInt() / 20.0))
        }
    }
    SettingsGroup {
        SettingsRow(Icons.Rounded.Lyrics, "Lyrics Style Studio", subtitle = "The lyrics have their own font and layouts", onClick = { open(VeloraPage.LYRICS) })
    }
    ResetGroup("Reset Fonts") { VeloraAppearance.resetFonts() }
}

// ---- Lyrics Style Studio (iOS: LyricsStudioScreen) ----------------------------

/** Three still lines in the options' own look: the sung one lit, the others dimmed. */
@Composable
internal fun LyricsStylePreview(o: LyricsOptions, accent: Color, compact: Boolean = false, modifier: Modifier = Modifier) {
    val lines = listOf("Neon rivers in the rain", "we were singing out of key", "Hold the night a little longer")
    val base = (if (compact) 15f else 27f) * o.scale.toFloat()
    val align = when (o.align) { LyricsAlign.LEADING -> TextAlign.Start; LyricsAlign.CENTRE -> TextAlign.Center; LyricsAlign.TRAILING -> TextAlign.End }
    val backdrop = when (o.backdrop) {
        LyricsBackdrop.SOLID -> Brush.linearGradient(listOf(Color.Black, Color.Black))
        LyricsBackdrop.LETTERBOX -> Brush.verticalGradient(0f to Color.Black, 0.22f to Color(0xFF2A2230), 0.78f to Color(0xFF2A2230), 1f to Color.Black)
        LyricsBackdrop.DIM -> Brush.linearGradient(listOf(accent.copy(alpha = 0.35f), Color(0xFF141018)))
        else -> Brush.linearGradient(listOf(accent.copy(alpha = 0.6f), Color(0xFF1C1424)))
    }
    Box(modifier.fillMaxSize().background(backdrop).padding(horizontal = if (compact) 12.dp else 20.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy((o.spacing.gapDp / 2 + 4).dp)) {
            lines.forEachIndexed { i, line ->
                val active = i == 1
                val alpha = o.dimmed(if (active) 1f else 0.38f, active)
                val color = when {
                    active && o.highlight == LyricsHighlight.ACCENT -> accent
                    else -> Color.White.copy(alpha = alpha)
                }
                val text = @Composable {
                    Text(
                        line, color = color, fontFamily = o.font.family, fontWeight = if (active) o.weight.weight else FontWeight.SemiBold,
                        fontSize = base.sp, lineHeight = (base * 1.2f * o.spacing.lineFactor).sp, textAlign = align, maxLines = 2,
                        modifier = Modifier.fillMaxWidth().graphicsLayer {
                            val sc = o.transition.scale(1f, active); scaleX = sc; scaleY = sc
                        },
                    )
                }
                if (active && o.layout == LyricsLayout.FLOATING_GLASS) {
                    Box(Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.14f)).padding(horizontal = 8.dp, vertical = 4.dp)) { text() }
                } else text()
            }
        }
    }
}

@Composable
private fun LyricsStudio() {
    val o by VeloraAppearance.lyrics.collectAsStateWithLifecycle()
    val accent = LocalVeloraTheme.current.accentColor
    val set: (LyricsOptions) -> Unit = VeloraAppearance::setLyrics
    Note("Every layout keeps the lines in time with the song; only how they look changes.")
    Box(Modifier.padding(horizontal = 20.dp).fillMaxWidth().height(220.dp).clip(RoundedCornerShape(20.dp))) { LyricsStylePreview(o, accent) }
    SectionTitle("Layouts", null)
    Grid(LyricsLayout.entries, 2) { layout ->
        val selected = o.layout == layout
        val shape = RoundedCornerShape(16.dp)
        Column(Modifier.clickable { set(layout.preset) }.semantics(mergeDescendants = true) { contentDescription = layout.title; this.selected = selected }) {
            Box(Modifier.fillMaxWidth().height(110.dp).clip(shape).border(if (selected) 2.dp else 0.dp, if (selected) accent else Color.Transparent, shape)) {
                LyricsStylePreview(layout.preset, accent, compact = true)
            }
            Text(layout.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 6.dp))
            Text(layout.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        }
    }
    SettingsGroup(header = "Type") {
        Picker("Font", FontFamilyChoice.entries, o.font, { it.title }) { set(o.copy(font = it)) }
        RowDivider()
        Picker("Weight", FontWeightChoice.entries, o.weight, { it.title }) { set(o.copy(weight = it)) }
        RowDivider()
        SliderLine("Size", o.scale.toFloat(), 0.65f..1.35f, label = "${(o.scale * 100).roundToInt()}%") { set(o.copy(scale = (it * 20).roundToInt() / 20.0)) }
    }
    SettingsGroup(header = "Look") {
        Picker("Alignment", LyricsAlign.entries, o.align, { it.title }) { set(o.copy(align = it)) }
        RowDivider()
        Picker("Highlight", LyricsHighlight.entries, o.highlight, { it.title }) { set(o.copy(highlight = it)) }
        RowDivider()
        Picker("Spacing", LyricsSpacing.entries, o.spacing, { it.title }) { set(o.copy(spacing = it)) }
        RowDivider()
        Picker("Background", LyricsBackdrop.entries, o.backdrop, { it.title }) { set(o.copy(backdrop = it)) }
        RowDivider()
        Picker("Transition", LyricsTransition.entries, o.transition, { it.title }) { set(o.copy(transition = it)) }
    }
    if (!o.isPreset) {
        SettingsGroup {
            SettingsRow(Icons.Rounded.Refresh, "Back to ${o.layout.title}", onClick = { set(o.layout.preset) })
        }
    }
    ResetGroup("Reset Lyrics Style") { VeloraAppearance.resetLyrics() }
}

/**
 * Lock Screen Studio (iOS: LockScreenStudio.swift). The previews are the real composer's output on
 * a sample cover, in a mock lock-screen frame; the real media card is the system's.
 */
@Composable
private fun LockScreenStudio() {
    val o by VeloraAppearance.lockScreen.collectAsStateWithLifecycle()
    val accent = LocalVeloraTheme.current.accentColor
    Note("Android draws the media notification and the lock-screen media card. VELORA supplies the artwork in it; the system keeps its layout, Material You colours and controls.")
    Box(Modifier.padding(horizontal = 64.dp).fillMaxWidth().aspectRatio(0.62f).clip(RoundedCornerShape(28.dp))) { LockScreenPreview(o.style) }
    Text(o.style.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp))
    SectionTitle("Looks", null)
    Grid(LockScreenStyle.entries, 3) { style ->
        val selected = o.style == style
        val shape = RoundedCornerShape(14.dp)
        Column(Modifier.clickable { VeloraAppearance.setLockScreen(o.copy(style = style)) }.semantics(mergeDescendants = true) { contentDescription = style.title; this.selected = selected }) {
            Box(Modifier.fillMaxWidth().aspectRatio(0.62f).clip(shape).border(if (selected) 2.dp else 0.dp, if (selected) accent else Color.Transparent, shape)) {
                LockScreenPreview(style, compact = true)
            }
            Text(style.title, style = MaterialTheme.typography.labelMedium, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onBackground, maxLines = 1, modifier = Modifier.padding(top = 6.dp))
        }
    }
    SettingsGroup(header = "What the system decides", footer = "Since Android 11 the lock screen shows a media card, not full-screen artwork; how big the artwork shows, and whether at all, varies by phone maker. The look is composed once per track and kept. Battery Saver shows the plain cover. Animated covers are iOS-only: Android's media session has no animated artwork.") {}
    ResetGroup("Reset Lock Screen") { VeloraAppearance.resetLockScreen() }
}

/** A sample cover for the previews: diagonal colour bands and a sun. Drawn once. */
private val lockSampleCover: android.graphics.Bitmap by lazy {
    val side = 480
    val bitmap = android.graphics.Bitmap.createBitmap(side, side, android.graphics.Bitmap.Config.ARGB_8888)
    val c = android.graphics.Canvas(bitmap)
    val s = side.toFloat()
    c.drawRect(0f, 0f, s, s, android.graphics.Paint().apply {
        shader = android.graphics.LinearGradient(0f, 0f, s, s, intArrayOf(0xFFFA6B52.toInt(), 0xFF6B299E.toInt(), 0xFF0F1A4D.toInt()), floatArrayOf(0f, 0.55f, 1f), android.graphics.Shader.TileMode.CLAMP)
    })
    c.drawCircle(s / 2, s * 0.38f, s * 0.2f, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFDB80.toInt() })
    c.drawRect(0f, s * 0.62f, s, s, android.graphics.Paint().apply { color = 0xFF0D0F29.toInt() })
    bitmap
}

/** One look composed for real, in a lock-screen frame (clock, artwork, media controls). */
@Composable
internal fun LockScreenPreview(style: LockScreenStyle, compact: Boolean = false) {
    val composed by androidx.compose.runtime.produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, style, compact) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            (com.music.bitchord.playback.LockScreenArtwork.compose(lockSampleCover, style, if (compact) 240 else 600) ?: lockSampleCover).asImageBitmap()
        }
    }
    Box(Modifier.fillMaxSize().background(Color(0xFF15151A))) {
        composed?.let {
            androidx.compose.foundation.Image(it, null, Modifier.fillMaxSize().blur(if (compact) 14.dp else 28.dp), contentScale = androidx.compose.ui.layout.ContentScale.Crop, alpha = 0.6f)
        }
        Column(Modifier.fillMaxSize().padding(horizontal = if (compact) 8.dp else 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("9:41", color = Color.White.copy(alpha = 0.92f), fontSize = if (compact) 18.sp else 44.sp, fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = if (compact) 8.dp else 22.dp))
            Spacer(Modifier.weight(1f))
            // The media card: artwork beside the title, the controls under them.
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(if (compact) 8.dp else 18.dp)).background(Color.White.copy(alpha = 0.14f)).padding(if (compact) 5.dp else 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    composed?.let { androidx.compose.foundation.Image(it, null, Modifier.size(if (compact) 30.dp else 72.dp).clip(RoundedCornerShape(if (compact) 4.dp else 10.dp))) }
                    if (!compact) Column(Modifier.padding(start = 12.dp)) {
                        Text("Golden Hour", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text("VELORA", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                    }
                }
                if (!compact) Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White); Icon(Icons.Rounded.Pause, null, tint = Color.White); Icon(Icons.Rounded.SkipNext, null, tint = Color.White)
                }
            }
            Spacer(Modifier.height(if (compact) 10.dp else 30.dp))
        }
    }
}

/**
 * Lyrics Style over the player (iOS: LyricsAppearanceSheet), from the lyrics panel's "Aa" disc: the
 * same controls as the studio page, the lyrics changing behind it as you choose.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun LyricsStyleSheet(onDismiss: () -> Unit) {
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
        tonalElevation = 0.dp,
        scrimColor = Color.Black.copy(alpha = 0.2f),
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 28.dp)) {
            Text(
                "Lyrics Style", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            )
            LyricsStudio()
        }
    }
}

// ---- Control Studio ---------------------------------------------------------

@Composable
private fun ControlStudio() {
    val style by VeloraAppearance.controlStyle.collectAsStateWithLifecycle()
    val density by VeloraAppearance.controlDensity.collectAsStateWithLifecycle()
    val art by VeloraAppearance.artwork.collectAsStateWithLifecycle()
    val player by VeloraAppearance.playerStyle.collectAsStateWithLifecycle()
    val mini by VeloraAppearance.miniPlayer.collectAsStateWithLifecycle()
    val hide by VeloraAppearance.hideControls.collectAsStateWithLifecycle()

    SettingsGroup(header = "Control style") {
        ControlStyle.entries.forEachIndexed { i, s ->
            if (i > 0) RowDivider()
            SettingsRow(title = s.title, subtitle = s.summary, onClick = { VeloraAppearance.setControlStyle(s) },
                trailing = { if (style == s) Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary) })
        }
    }
    SettingsGroup(header = "Layout", footer = art.incompatibility(player)) {
        Picker("Spacing", ControlDensity.entries, density, { it.title }, VeloraAppearance::setControlDensity)
        RowDivider()
        Picker("Artwork", ArtworkPresentation.entries, art, { it.title }, VeloraAppearance::setArtwork)
        RowDivider()
        ToggleRow("Hide Controls", hide, VeloraAppearance::setHideControls)
    }
    SettingsGroup(header = "Mini player") {
        MiniPlayerStyle.entries.forEachIndexed { i, s ->
            if (i > 0) RowDivider()
            SettingsRow(title = s.title, subtitle = s.summary, onClick = { VeloraAppearance.setMiniPlayer(s) },
                trailing = { if (mini == s) Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary) })
        }
    }
    ResetGroup("Reset Controls") { VeloraAppearance.resetControls() }
}

// ---- Custom Theme Studio ----------------------------------------------------

@Composable
private fun ThemeStudio() {
    val open = LocalVeloraNavigate.current
    val context = LocalContext.current
    val themes by VeloraAppearance.customThemes.collectAsStateWithLifecycle()
    val usingId by VeloraAppearance.customThemeId.collectAsStateWithLifecycle()
    val chosen by VeloraAppearance.theme.collectAsStateWithLifecycle()
    val art by VeloraNowPlaying.artworkUrl.collectAsStateWithLifecycle()
    val palette = rememberArtworkPalette(art, dark = true)
    var deleting by remember { mutableStateOf<CustomTheme?>(null) }
    var naming by remember { mutableStateOf<CustomTheme?>(null) }
    val io = rememberArchiveIo(context)

    fun edit(t: CustomTheme) { EditorState.draft = t; open(VeloraPage.THEME_EDITOR) }

    SectionTitle("Start from a template", "Then make it yours: every colour, the fill, glass, borders and corners.")
    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(CustomTheme.templates, key = { it.name }) { t ->
            Column(Modifier.width(104.dp).clickable { edit(t.duplicated(t.name)) }) {
                ThemeFill(t, Modifier.fillMaxWidth().aspectRatio(0.75f).clip(RoundedCornerShape(16.dp)))
                Text(t.name, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 6.dp), maxLines = 1)
            }
        }
    }
    SettingsGroup(header = "Create") {
        SettingsRow(Icons.Rounded.Gradient, "New Theme", onClick = { edit(CustomTheme.templates.first().duplicated("My Theme")) })
        RowDivider()
        SettingsRow(Icons.Rounded.AutoAwesome, "Theme From Artwork", subtitle = if (art == null) "Play a song first." else "From the playing cover's colours.",
            enabled = art != null && palette != null,
            onClick = { palette?.let { edit(CustomTheme.fromArtwork(Rgb.of(it.background), Rgb.of(it.wash), Rgb.of(it.accent))) } })
    }
    if (themes.isNotEmpty()) {
        SettingsGroup(header = "My themes") {
            themes.forEachIndexed { i, t ->
                if (i > 0) RowDivider()
                SettingsRow(
                    title = t.name,
                    subtitle = t.fill.title,
                    iconContent = { ThemeFill(t, Modifier.size(30.dp).clip(RoundedCornerShape(8.dp))) },
                    onClick = { VeloraAppearance.useCustomTheme(t.id) },
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (chosen == ThemeId.STUDIO && usingId == t.id) Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary)
                            RowActions(onEdit = { edit(t) }, onDuplicate = { VeloraAppearance.saveCustomTheme(t.duplicated(), use = false) }, onDelete = { deleting = t }, onRename = { naming = t })
                        }
                    },
                )
            }
        }
    }
    SettingsGroup(header = "Share", footer = "The same JSON the iOS app imports and exports.") {
        SettingsRow(Icons.Rounded.FileUpload, "Export Themes and Packs", onClick = { io.export() })
        RowDivider()
        SettingsRow(Icons.Rounded.FileDownload, "Import…", onClick = { io.import() })
    }
    deleting?.let { t ->
        Confirm("Delete “${t.name}”?", "This can't be undone.", "Delete", onConfirm = { VeloraAppearance.deleteCustomTheme(t.id); deleting = null }, onDismiss = { deleting = null })
    }
    naming?.let { t ->
        NameDialog("Rename theme", t.name, onDone = { VeloraAppearance.saveCustomTheme(t.copy(name = it), use = false); naming = null }, onDismiss = { naming = null })
    }
}

@Composable
private fun ThemeEditor(onBack: () -> Unit) {
    val d = EditorState.draft ?: run { Text("Nothing to edit.", Modifier.padding(20.dp)); return }
    fun set(t: CustomTheme) { EditorState.draft = t }

    // Live preview: the canvas with a card, text and an accent key, in the draft's colours.
    Box(Modifier.padding(20.dp).fillMaxWidth().aspectRatio(1.5f).clip(RoundedCornerShape(22.dp))) {
        ThemeFill(d, Modifier.fillMaxWidth().aspectRatio(1.5f))
        val text = Rgb.parse(d.primaryText)?.color ?: Color.White
        val sub = Rgb.parse(d.secondaryText)?.color ?: Color.Gray
        val accent = Rgb.parse(d.accent)?.color ?: Color.Magenta
        val card = (Rgb.parse(d.card)?.color ?: Color.DarkGray).copy(alpha = d.glassOpacity.toFloat())
        Column(Modifier.align(Alignment.BottomStart).padding(16.dp).fillMaxWidth()
            .clip(RoundedCornerShape(d.cornerRadius.dp)).background(card)
            .border(0.5.dp, text.copy(alpha = 0.03f + 0.3f * d.borderIntensity.toFloat()), RoundedCornerShape(d.cornerRadius.dp))
            .padding(14.dp)) {
            Text(d.name, color = text, fontWeight = FontWeight.SemiBold)
            Text("Feel every sound.", color = sub, fontSize = 13.sp)
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(34.dp).background(accent, CircleShape))
                Box(Modifier.padding(start = 10.dp).height(4.dp).fillMaxWidth().clip(CircleShape).background(text.copy(alpha = 0.2f))) {
                    Box(Modifier.height(4.dp).fillMaxWidth(0.4f).background(accent))
                }
            }
        }
    }
    SettingsGroup(header = "Name") {
        TextLine(d.name) { set(d.copy(name = it.take(40))) }
    }
    SettingsGroup(header = "Fill") {
        Picker("Kind", ThemeFillKind.entries, d.fill, { it.title }) { set(d.copy(fill = it)) }
        d.stops.forEachIndexed { i, stop ->
            RowDivider()
            ColorField("Stop ${i + 1}", stop.hex) { c -> set(d.copy(stops = d.stops.toMutableList().also { it[i] = stop.copy(hex = c.hex) })) }
            if (d.fill != ThemeFillKind.SOLID) {
                SliderLine("Position", stop.location.toFloat(), 0f..1f) { v -> set(d.copy(stops = d.stops.toMutableList().also { it[i] = stop.copy(location = v.toDouble()) })) }
            }
        }
        if (d.fill != ThemeFillKind.SOLID) {
            RowDivider()
            Row(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                TextButton(enabled = d.stops.size < 5, onClick = { set(d.copy(stops = d.stops + ThemeStop(d.stops.last().hex, 1.0))) }) { Text("Add Stop") }
                TextButton(enabled = d.stops.size > 2, onClick = { set(d.copy(stops = d.stops.dropLast(1))) }) { Text("Remove Stop") }
            }
        }
        when (d.fill) {
            ThemeFillKind.LINEAR -> { RowDivider(); SliderLine("Direction", d.angle.toFloat(), 0f..360f, label = "${d.angle.roundToInt()}°") { set(d.copy(angle = it.toDouble())) } }
            ThemeFillKind.RADIAL, ThemeFillKind.MESH -> {
                RowDivider(); SliderLine("Centre across", d.centerX.toFloat(), 0f..1f) { set(d.copy(centerX = it.toDouble())) }
                RowDivider(); SliderLine("Centre down", d.centerY.toFloat(), 0f..1f) { set(d.copy(centerY = it.toDouble())) }
            }
            ThemeFillKind.SOLID -> Unit
        }
    }
    SettingsGroup(header = "Colours") {
        ColorField("Accent", d.accent) { set(d.copy(accent = it.hex)) }
        RowDivider(); ColorField("Cards", d.card) { set(d.copy(card = it.hex)) }
        RowDivider(); ColorField("Surface", d.surface) { set(d.copy(surface = it.hex)) }
        RowDivider(); ColorField("Text", d.primaryText) { set(d.copy(primaryText = it.hex)) }
        RowDivider(); ColorField("Secondary text", d.secondaryText) { set(d.copy(secondaryText = it.hex)) }
        RowDivider(); Picker("Contrast", ThemeTextContrast.entries, d.contrast, { it.title }) { set(d.copy(contrast = it)) }
    }
    SettingsGroup(header = "Glass") {
        SliderLine("Card opacity", d.glassOpacity.toFloat(), 0.2f..1f) { set(d.copy(glassOpacity = it.toDouble())) }
        RowDivider(); SliderLine("Border", d.borderIntensity.toFloat(), 0f..1f) { set(d.copy(borderIntensity = it.toDouble())) }
        RowDivider(); SliderLine("Corners", d.cornerRadius.toFloat(), 6f..32f, label = "${d.cornerRadius.roundToInt()} pt") { set(d.copy(cornerRadius = it.toDouble())) }
    }
    SettingsGroup {
        SettingsRow(Icons.Rounded.Save, "Save and Use", onClick = { VeloraAppearance.saveCustomTheme(d.sanitised(), use = true); onBack() })
        RowDivider()
        SettingsRow(Icons.Rounded.Save, "Save Without Using", onClick = { VeloraAppearance.saveCustomTheme(d.sanitised(), use = false); onBack() })
    }
}

/** A custom theme's canvas fill: solid, linear, radial or a simple mesh of radial pools. */
@Composable
fun ThemeFill(t: CustomTheme, modifier: Modifier) {
    Canvas(modifier) {
        val colors = t.stops.sortedBy { it.location }
        val stops = colors.map { it.location.toFloat() to it.rgb.color }.toTypedArray()
        when (t.fill) {
            ThemeFillKind.SOLID -> drawRect(colors.first().rgb.color)
            ThemeFillKind.LINEAR -> {
                val a = Math.toRadians(t.angle)
                val dx = (kotlin.math.cos(a) * size.width / 2).toFloat()
                val dy = (kotlin.math.sin(a) * size.height / 2).toFloat()
                drawRect(Brush.linearGradient(*stops, start = Offset(center.x - dx, center.y - dy), end = Offset(center.x + dx, center.y + dy)))
            }
            ThemeFillKind.RADIAL -> drawRect(Brush.radialGradient(*stops, center = Offset(size.width * t.centerX.toFloat(), size.height * t.centerY.toFloat()), radius = size.maxDimension))
            ThemeFillKind.MESH -> {
                drawRect(colors.last().rgb.color)
                val spots = listOf(Offset(t.centerX.toFloat(), t.centerY.toFloat()), Offset(1f - t.centerX.toFloat(), 0.8f), Offset(0.15f, 0.9f), Offset(0.9f, 0.1f))
                colors.dropLast(1).forEachIndexed { i, s ->
                    val c = Offset(size.width * spots[i % spots.size].x, size.height * spots[i % spots.size].y)
                    drawCircle(Brush.radialGradient(listOf(s.rgb.color, Color.Transparent), c, size.maxDimension * 0.7f), size.maxDimension * 0.7f, c)
                }
            }
        }
    }
}

// ---- App icon ---------------------------------------------------------------

@Composable
private fun IconPicker() {
    val context = LocalContext.current
    var current by remember { mutableStateOf(AppIcon.current(context)) }
    Note("Your launcher may take a moment to show the new icon.")
    Grid(AppIcon.entries, columns = 3) { icon ->
        Column(Modifier.clickable { AppIcon.apply(context, icon); current = icon; VeloraAppearance.setAppIcon(icon.name) }, horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(icon.previewRes ?: icon.iconRes), null, Modifier.size(78.dp).clip(RoundedCornerShape(20.dp))
                .border(if (current == icon) 2.dp else 0.dp, if (current == icon) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(20.dp)))
            Text(androidx.compose.ui.res.stringResource(icon.labelRes), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 6.dp), textAlign = TextAlign.Center)
        }
    }
}

// ---- Developer & credits ----------------------------------------------------

object Developer {
    const val NAME = "Shaik Sajid Hussain"
    const val TAGLINE = "Websites, apps, and growth"
    const val BIO = "Learns new technologies to avoid boredom."
    const val LOCATION = "India"
    val skills = listOf("Swift", "SwiftUI", "iOS", "TypeScript", "JavaScript", "HTML & CSS", "Web apps")
    val projects = listOf(
        Triple("VELORA", "This app: a premium native music player for iOS and Android.", null),
        Triple("Inku", "A TypeScript web app.", "https://inku-beta.vercel.app"),
    )
    val links = listOf(
        "Portfolio" to "https://sanjusazid.vercel.app/",
        "GitHub" to "https://github.com/shaiksajidhussain",
        "LinkedIn" to "https://www.linkedin.com/in/shaiksajidhussain",
        "X" to "https://x.com/Sajidhussain266",
    )
}

@Composable
private fun DeveloperProfile() {
    val context = LocalContext.current
    val accent = LocalVeloraTheme.current.accentColor
    Column(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painterResource(R.drawable.velora_developer), "Photo of ${Developer.NAME}", contentScale = ContentScale.Crop,
            modifier = Modifier.size(112.dp).clip(CircleShape).border(2.dp, accent, CircleShape))
        Text(Developer.NAME, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 14.dp))
        Text(Developer.TAGLINE, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    SettingsGroup(header = "About") {
        SettingsRow(title = Developer.BIO, subtitle = Developer.LOCATION)
    }
    SettingsGroup(header = "Skills") {
        FlowChips(Developer.skills)
    }
    SettingsGroup(header = "Selected projects") {
        Developer.projects.forEachIndexed { i, (name, summary, url) ->
            if (i > 0) RowDivider()
            SettingsRow(title = name, subtitle = summary, onClick = url?.let { { openUrl(context, it) } })
        }
    }
    SettingsGroup(header = "Links") {
        Developer.links.forEachIndexed { i, (title, url) ->
            if (i > 0) RowDivider()
            SettingsRow(title = title, value = url.toUri().host?.removePrefix("www."), onClick = { openUrl(context, url) })
        }
    }
    Text("${Brand.NAME} · ${Brand.UPSTREAM_CREDIT}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(24.dp))
}

@Composable
private fun Credits() {
    val context = LocalContext.current
    Note(null)
    SettingsGroup(header = "Upstream", footer = "VELORA for Android is a modified version of BitChord, distributed under the GNU General Public License v3.0. Its source, including these changes, is available under the same licence.") {
        SettingsRow(title = "BitChord", subtitle = "by Kushagra Singh · GPL-3.0", onClick = { openUrl(context, "https://github.com/kushagrasinghx/BitChord") })
        RowDivider()
        SettingsRow(title = "GNU GPL v3.0", subtitle = "The licence text", onClick = { openUrl(context, "https://www.gnu.org/licenses/gpl-3.0.html") })
    }
    SettingsGroup(header = "Libraries", footer = "Each library is used under its own licence, as listed in the upstream project.") {
        listOf("Jetpack Compose · Apache-2.0", "Compose Multiplatform · Apache-2.0", "Media3 / ExoPlayer · Apache-2.0", "Coil · Apache-2.0", "Haze · Apache-2.0", "Kotlinx Serialization · Apache-2.0")
            .forEachIndexed { i, s -> if (i > 0) RowDivider(); SettingsRow(title = s) }
    }
}

private fun openUrl(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

// ---- Import / export --------------------------------------------------------

private class ArchiveIo(val export: () -> Unit, val import: () -> Unit)

@Composable
private fun rememberArchiveIo(context: Context): ArchiveIo {
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        val ok = runCatching { context.contentResolver.openOutputStream(uri)?.use { it.write(VeloraAppearance.exportJson().toByteArray()) } }.isSuccess
        Toast.makeText(context, if (ok) "Exported." else "Couldn't save the file.", Toast.LENGTH_SHORT).show()
    }
    val load = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        val text = runCatching { context.contentResolver.openInputStream(uri)?.use { it.readBytes().decodeToString() } }.getOrNull()
        val message = when (val r = text?.let(VeloraAppearance::importJson)) {
            null -> "Couldn't read the file."
            is VeloraAppearance.ImportResult.Imported -> "Imported ${r.themes} themes and ${r.packs} packs."
            is VeloraAppearance.ImportResult.Failed -> r.message
        }
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }
    return remember(save, load) {
        ArchiveIo(export = { save.launch("VELORA Appearance.json") }, import = { load.launch(arrayOf("application/json", "text/plain", "*/*")) })
    }
}

// ---- Small parts ------------------------------------------------------------

@Composable
private fun Note(text: String?) {
    if (text != null) Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 14.dp))
}

@Composable
private fun SectionTitle(title: String, subtitle: String?) {
    Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 12.dp)) {
        Text(title, style = displayStyle(26.sp), color = MaterialTheme.colorScheme.onBackground)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun <T> Grid(items: List<T>, columns: Int, cell: @Composable (T) -> Unit) {
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { Box(Modifier.weight(1f)) { cell(it) } }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** A theme as a little app (iOS: the Themes gallery): bar, a card with an accent pill, three rows and a play key. */
@Composable
private fun Swatch(title: String, canvas: Color, card: Color, accent: Color, selected: Boolean, onClick: () -> Unit) {
    val ink = if ((0.2126f * canvas.red + 0.7152f * canvas.green + 0.0722f * canvas.blue) < 0.5f) Color.White else Color(0xFF1C1C1E)
    val shape = RoundedCornerShape(20.dp)
    Column(Modifier.clickable(onClick = onClick)) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(0.72f).clip(shape).background(canvas)
                .border(if (selected) 2.dp else 0.5.dp, if (selected) accent else ink.copy(alpha = 0.12f), shape),
        ) {
            Canvas(Modifier.fillMaxWidth().aspectRatio(0.72f)) {
                val u = size.width
                fun r(c: Color, x: Float, y: Float, w: Float, h: Float, rad: Float) =
                    drawRoundRect(c, Offset(u * x, u * y), Size(u * w, u * h), CornerRadius(u * rad))
                r(ink.copy(alpha = 0.85f), 0.07f, 0.07f, 0.36f, 0.045f, 0.02f)
                r(card, 0.07f, 0.17f, 0.86f, 0.42f, 0.06f)
                r(accent, 0.13f, 0.45f, 0.33f, 0.07f, 0.035f)
                listOf(0.45f, 0.65f, 0.85f).forEachIndexed { i, a ->
                    val y = 0.66f + i * 0.17f
                    r(accent.copy(alpha = a), 0.07f, y, 0.13f, 0.13f, 0.02f)
                    r(ink.copy(alpha = 0.7f), 0.25f, y + 0.025f, 0.38f, 0.035f, 0.017f)
                    r(ink.copy(alpha = 0.35f), 0.25f, y + 0.08f, 0.25f, 0.03f, 0.015f)
                }
                drawCircle(accent, u * 0.07f, Offset(u * 0.5f, u * 1.24f))
                val tri = androidx.compose.ui.graphics.Path().apply {
                    moveTo(u * 0.485f, u * 1.215f); lineTo(u * 0.485f, u * 1.265f); lineTo(u * 0.53f, u * 1.24f); close()
                }
                drawPath(tri, canvas)
            }
            if (selected) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).size(22.dp).background(accent, CircleShape).padding(3.dp))
        }
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
internal fun <T> Picker(title: String, options: List<T>, selected: T, label: (T) -> String, onPick: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    SettingsRow(title = title, value = label(selected), onClick = { open = true })
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text(title) },
            text = {
                LazyColumn {
                    items(options.size) { i ->
                        val o = options[i]
                        Row(Modifier.fillMaxWidth().clickable { onPick(o); open = false }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(label(o), Modifier.weight(1f))
                            if (o == selected) Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { open = false }) { Text("Done") } },
        )
    }
}

@Composable
internal fun ToggleRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    SettingsRow(title = title, onClick = { onChange(!checked) }, trailing = { Switch(checked = checked, onCheckedChange = onChange) })
}

@Composable
private fun SliderLine(title: String, value: Float, range: ClosedFloatingPointRange<Float>, label: String? = null, onChange: (Float) -> Unit) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
            Text(label ?: "${((value - range.start) / (range.endInclusive - range.start) * 100).roundToInt()}%", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun ResetGroup(title: String, onReset: () -> Unit) {
    SettingsGroup {
        SettingsRow(Icons.Rounded.Refresh, title, onClick = onReset)
    }
}

@Composable
private fun RowActions(onEdit: () -> Unit, onDuplicate: () -> Unit, onDelete: () -> Unit, onRename: (() -> Unit)? = null) {
    Row {
        if (onRename != null) ActionIcon(Icons.Rounded.Style, "Rename", onRename)
        ActionIcon(Icons.Rounded.Edit, "Edit", onEdit)
        ActionIcon(Icons.Rounded.ContentCopy, "Duplicate", onDuplicate)
        ActionIcon(Icons.Rounded.Delete, "Delete", onDelete)
    }
}

@Composable
private fun ActionIcon(icon: ImageVector, label: String, onClick: () -> Unit) {
    Icon(icon, label, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.clip(CircleShape).clickable(onClick = onClick).padding(8.dp).size(20.dp))
}

@Composable
private fun TextLine(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, singleLine = true, modifier = Modifier.fillMaxWidth().padding(12.dp),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
}

@Composable
private fun NameDialog(title: String, initial: String, onDone: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { OutlinedTextField(text, { text = it.take(40) }, singleLine = true) },
        confirmButton = { TextButton(enabled = text.isNotBlank(), onClick = { onDone(text.trim()) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun Confirm(title: String, body: String, action: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(action, color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun FlowChips(items: List<String>) {
    // A simple wrapping row of chips (three per line keeps it tidy on phones).
    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach {
                    Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)).padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
        }
    }
}

/**
 * A colour row: the swatch, a HEX field, and an HSV picker that opens beneath it.
 * Invalid HEX is ignored until it parses.
 */
@Composable
internal fun ColorField(title: String, hex: String, onColor: (Rgb) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val rgb = Rgb.parse(hex) ?: Rgb(0.5, 0.5, 0.5)
    SettingsRow(
        title = title, value = rgb.hex.uppercase(),
        iconContent = { Box(Modifier.size(26.dp).clip(CircleShape).background(rgb.color).border(0.5.dp, MaterialTheme.colorScheme.outline, CircleShape)) },
        onClick = { open = !open },
    )
    if (open) {
        var text by remember(hex) { mutableStateOf(rgb.hex.uppercase()) }
        val hsv = remember(hex) { FloatArray(3).also { android.graphics.Color.colorToHSV(android.graphics.Color.rgb((rgb.r * 255).roundToInt(), (rgb.g * 255).roundToInt(), (rgb.b * 255).roundToInt()), it) } }
        fun emit(h: Float, s: Float, v: Float) {
            val c = android.graphics.Color.HSVToColor(floatArrayOf(h, s, v))
            onColor(Rgb(android.graphics.Color.red(c) / 255.0, android.graphics.Color.green(c) / 255.0, android.graphics.Color.blue(c) / 255.0))
        }
        Column(Modifier.padding(horizontal = 16.dp)) {
            OutlinedTextField(text, { t -> text = t.take(7); Rgb.parse(text)?.let(onColor) }, singleLine = true, label = { Text("HEX") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters), modifier = Modifier.fillMaxWidth())
            ColorWheel(hsv[0], hsv[1], hsv[2]) { h, sat -> emit(h, sat, hsv[2].coerceAtLeast(0.05f)) }
            SliderLine("Brightness", hsv[2], 0f..1f) { emit(hsv[0], hsv[1], it) }
        }
    }
}

/**
 * The colour wheel (iOS: the system ColorPicker's wheel): hue round the rim, saturation out from the
 * centre, drawn at the chosen brightness. Tap or drag to pick; Brightness is the slider under it.
 */
@Composable
private fun ColorWheel(hue: Float, saturation: Float, value: Float, onPick: (hue: Float, saturation: Float) -> Unit) {
    val rainbow = remember { (0..6).map { Color.hsv((360f - it * 60f) % 360f, 1f, 1f) } }
    val pick by androidx.compose.runtime.rememberUpdatedState(onPick)
    fun Offset.pickIn(size: androidx.compose.ui.unit.IntSize) {
        val r = size.width / 2f
        val dx = x - r
        val dy = y - r
        val angle = Math.toDegrees(kotlin.math.atan2(-dy.toDouble(), dx.toDouble())).toFloat().let { if (it < 0) it + 360f else it }
        pick(angle % 360f, (kotlin.math.hypot(dx, dy) / r).coerceIn(0f, 1f))
    }
    Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
        Canvas(
            Modifier.size(220.dp)
                .semantics { contentDescription = "Colour wheel" }
                .pointerInput(Unit) { detectTapGestures { it.pickIn(size) } }
                .pointerInput(Unit) { detectDragGestures { change, _ -> change.consume(); change.position.pickIn(size) } },
        ) {
            val r = size.minDimension / 2f
            drawCircle(Brush.sweepGradient(rainbow, center), r)
            drawCircle(Brush.radialGradient(listOf(Color.White, Color.White.copy(alpha = 0f)), center, r), r)
            if (value < 1f) drawCircle(Color.Black.copy(alpha = 1f - value), r)
            val rad = Math.toRadians(hue.toDouble())
            val knob = Offset(center.x + (kotlin.math.cos(rad) * saturation * r).toFloat(), center.y - (kotlin.math.sin(rad) * saturation * r).toFloat())
            drawCircle(Color.hsv(hue, saturation, value), 11.dp.toPx(), knob)
            drawCircle(Color.White, 11.dp.toPx(), knob, style = Stroke(3.dp.toPx()))
        }
    }
}

private fun Color.luminanceIsDark() = (0.2126f * red + 0.7152f * green + 0.0722f * blue) < 0.5f

// ---- Layout sketches --------------------------------------------------------

/** Colours a layout sketch draws with. */
private data class Sketch(val accent: Color, val tile: Color, val strong: Color, val canvas: Color)

private fun DrawScope.box(s: Color, x: Float, y: Float, w: Float, h: Float, r: Float = 0.04f) {
    val u = size.width
    drawRoundRect(s, Offset(u * x, u * y), Size(u * w, u * h), CornerRadius(u * r))
}

private fun DrawScope.dot(s: Color, x: Float, y: Float, rad: Float) {
    val u = size.width
    drawCircle(s, u * rad, Offset(u * x, u * y))
}

private fun DrawScope.lines(s: Color, x: Float, y: Float, n: Int, w: Float = 0.6f, gap: Float = 0.08f) {
    repeat(n) { box(s, x, y + it * gap, w * (if (it % 2 == 0) 1f else 0.7f), 0.025f, 0.01f) }
}

/** A terminal layout's thumbnail: its own screen, lines of text and a segmented bar. */
private fun DrawScope.terminalSketch(look: TerminalLook) {
    val screen = Rgb.of(look.screen).color
    val ink = Rgb.of(look.ink).color
    val accent = Rgb.of(look.accent).color
    drawRect(screen)
    box(accent, 0.08f, 0.12f, 0.44f, 0.06f, 0f)
    box(ink.copy(alpha = 0.18f), 0.08f, 0.26f, 0.84f, 0.38f, 0f)
    box(ink, 0.14f, 0.32f, 0.22f, 0.22f, 0f); lines(ink, 0.4f, 0.35f, 2, 0.45f, 0.08f)
    repeat(10) { box(if (it < 6) accent else ink.copy(alpha = 0.3f), 0.08f + it * 0.086f, 0.72f, 0.06f, 0.05f, 0f) }
    repeat(6) { i -> val y = 0.9f + i * 0.11f; box(accent, 0.08f, y, 0.06f, 0.035f, 0f); box(ink.copy(alpha = 0.75f), 0.2f, y, if (i % 2 == 0) 0.7f else 0.5f, 0.035f, 0f) }
}

/** A design line's thumbnail: its backdrop, its card and the shape of the page (0 Home, 1 player, 2 Library). */
private fun DrawScope.lineSketch(line: DesignLine, page: Int, k: Sketch) {
    drawLineBackdrop(line, k.canvas.luminance() < 0.5f, 1f)
    val round = when (line) {
        DesignLine.DOT -> 0.09f
        else -> 0f
    }
    fun card(x: Float, y: Float, w: Float, h: Float, color: Color = k.tile) {
        if (line == DesignLine.BRUTAL) box(k.strong.copy(alpha = 0.9f), x + 0.025f, y + 0.025f, w, h, 0f)
        box(if (line == DesignLine.BRUTAL && color == k.tile) k.accent else color, x, y, w, h, round)
    }
    fun rows(from: Float, count: Int) = repeat(count) { i ->
        val y = from + i * 0.16f
        when (line) {
            DesignLine.DOT -> { dot(if (i == 0) k.accent else k.strong, 0.13f, y + 0.055f, 0.02f); dot(k.tile, 0.27f, y + 0.055f, 0.06f); lines(k.strong, 0.38f, y + 0.02f, 2, 0.45f, 0.05f) }
            else -> { card(0.08f, y, 0.84f, 0.13f); box(k.strong, 0.12f, y + 0.02f, 0.09f, 0.09f, round / 2); lines(k.strong, 0.26f, y + 0.03f, 2, 0.45f, 0.05f) }
        }
    }
    when {
        page == 2 -> { box(k.strong, 0.08f, 0.1f, 0.45f, 0.06f, 0.01f); rows(0.26f, 7) }
        page == 1 -> {
            when (line) {
                DesignLine.DOT -> { dot(Color(0xFF171717), 0.5f, 0.55f, 0.36f); dot(k.accent, 0.5f, 0.55f, 0.13f); box(k.strong, 0.8f, 0.2f, 0.025f, 0.4f, 0.01f) }
                DesignLine.BRUTAL -> card(0.1f, 0.14f, 0.78f, 0.74f, k.strong)
            }
            lines(k.strong, 0.12f, 1.02f, 2, 0.55f, 0.06f)
            box(k.tile, 0.12f, 1.2f, 0.76f, 0.02f, 0.01f); box(k.accent, 0.12f, 1.2f, 0.34f, 0.02f, 0.01f)
            if (line == DesignLine.BRUTAL) repeat(3) { card(0.1f + it * 0.28f, 1.32f, 0.22f, 0.17f, if (it == 1) k.accent else k.tile) }
            else { dot(k.tile, 0.26f, 1.4f, 0.06f); dot(k.accent, 0.5f, 1.4f, 0.1f); dot(k.tile, 0.74f, 1.4f, 0.06f) }
        }
        else -> when (line) {
            DesignLine.DOT -> {
                repeat(4) { d -> repeat(5) { r -> dot(k.strong, 0.22f + d * 0.19f, 0.12f + r * 0.045f, 0.018f) } }
                dot(k.tile, 0.29f, 0.6f, 0.2f); box(k.strong, 0.53f, 0.4f, 0.39f, 0.39f, 0.1f)
                card(0.08f, 0.86f, 0.4f, 0.3f); dot(k.accent, 0.72f, 1.01f, 0.15f); rows(1.26f, 2)
            }
            DesignLine.BRUTAL -> { card(0.08f, 0.14f, 0.82f, 0.46f, k.accent); box(k.canvas, 0.14f, 0.2f, 0.5f, 0.07f, 0f); box(k.canvas, 0.14f, 0.31f, 0.38f, 0.07f, 0f); card(0.08f, 0.7f, 0.46f, 0.54f); card(0.6f, 0.7f, 0.3f, 0.24f, BrutalBlocks[0]); card(0.6f, 1.0f, 0.3f, 0.24f, BrutalBlocks[2]); rows(1.34f, 1) }
        }
    }
}

private fun DrawScope.homeSketch(st: HomeStyle, k: Sketch) {
    st.terminalLook?.let { return terminalSketch(it) }
    st.line?.let { return lineSketch(it, 0, k) }
    val (a, t, s) = Triple(k.accent, k.tile, k.strong)
    when (st) {
        // Drawn above, as a screen of their own.
        HomeStyle.MATRIX_TERMINAL, HomeStyle.AMBER_CRT, HomeStyle.CYBER_TERMINAL, HomeStyle.UNIX_MINIMAL,
        HomeStyle.RETRO_SYSTEM, HomeStyle.DOS_CLASSIC -> Unit
        HomeStyle.DOT_WIDGETS, HomeStyle.BRUTAL_POSTER -> Unit
        HomeStyle.MONTHLY_PULSE -> {
            lines(s, 0.08f, 0.12f, 2, 0.8f, 0.07f)
            repeat(3) { box(if (it == 0) a.copy(alpha = 0.85f) else t, 0.08f + it * 0.3f, 0.34f, 0.26f, 0.4f) }
            repeat(4) { i -> val y = 0.86f + i * 0.15f; box(t, 0.08f, y, 0.11f, 0.11f, 0.02f); dot(a, 0.25f, y + 0.055f, 0.018f); lines(s, 0.31f, y + 0.02f, 2, 0.5f, 0.05f) }
        }
        HomeStyle.SOUND_INDEX -> {
            box(s, 0.08f, 0.12f, 0.8f, 0.16f, 0.01f)
            box(a, 0.08f, 0.35f, 0.16f, 0.015f, 0f); lines(s, 0.08f, 0.42f, 1, 0.45f)
            repeat(4) { i -> val y = 0.56f + i * 0.22f; box(t, 0.08f, y, 0.26f, 0.17f, 0.03f); lines(s, 0.39f, y + 0.05f, 2, 0.45f, 0.06f) }
        }
        HomeStyle.GLASS_CONSOLE -> {
            box(t, 0.08f, 0.1f, 0.84f, 0.88f, 0.14f)
            dot(s.copy(alpha = 0.18f), 0.5f, 0.52f, 0.28f); dot(a, 0.5f, 0.52f, 0.12f)
            repeat(4) { dot(s.copy(alpha = 0.4f), 0.23f + it * 0.18f, 0.88f, 0.04f) }
            repeat(2) { box(t, 0.08f + it * 0.43f, 1.06f, 0.41f, 0.36f, 0.09f) }
        }
        HomeStyle.HELLO -> {
            dot(t, 0.15f, 0.17f, 0.07f); dot(t, 0.85f, 0.17f, 0.05f)
            box(s, 0.08f, 0.31f, 0.5f, 0.08f, 0.01f)
            box(a.copy(alpha = 0.85f), 0.08f, 0.48f, 0.84f, 0.42f, 0.1f)
            repeat(3) { i -> val y = 1.0f + i * 0.17f; box(t, 0.08f, y, 0.13f, 0.13f, 0.05f); lines(s, 0.26f, y + 0.03f, 2, 0.45f, 0.05f); dot(t, 0.86f, y + 0.065f, 0.05f) }
        }
        HomeStyle.SOFT_PRESS -> {
            lines(s, 0.08f, 0.12f, 1, 0.5f)
            dot(t, 0.5f, 0.58f, 0.34f); dot(s.copy(alpha = 0.12f), 0.5f, 0.58f, 0.28f); dot(a.copy(alpha = 0.8f), 0.5f, 0.58f, 0.22f)
            dot(t, 0.24f, 1.08f, 0.07f); dot(a, 0.5f, 1.08f, 0.1f); dot(t, 0.76f, 1.08f, 0.07f)
            repeat(2) { box(t, 0.08f + it * 0.44f, 1.28f, 0.4f, 0.26f, 0.08f) }
        }
        HomeStyle.AFTERGLOW -> {
            dot(a.copy(alpha = 0.22f), 0.5f, 0.52f, 0.46f)
            box(a.copy(alpha = 0.85f), 0.21f, 0.23f, 0.58f, 0.58f, 0.07f)
            box(s, 0.3f, 0.9f, 0.4f, 0.04f, 0.01f)
            dot(s, 0.5f, 1.1f, 0.09f)
            repeat(5) { box(t, 0.1f + it * 0.17f, 1.31f, 0.12f, 0.12f, 0.03f) }
        }
        HomeStyle.OFFSET -> {
            box(s, 0.08f, 0.1f, 0.4f, 0.07f, 0.005f)
            box(a.copy(alpha = 0.85f), 0.08f, 0.28f, 0.5f, 0.64f, 0.01f); box(t, 0.62f, 0.46f, 0.3f, 0.3f, 0.01f)
            box(t, 0.08f, 1.12f, 0.3f, 0.3f, 0.01f); box(t, 0.42f, 1.0f, 0.5f, 0.55f, 0.01f)
        }
        HomeStyle.DAYLIGHT -> {
            drawRect(Brush.verticalGradient(listOf(a.copy(alpha = 0.45f), Color.Transparent), 0f, size.height * 0.6f))
            box(s, 0.08f, 0.14f, 0.46f, 0.1f, 0.01f)
            repeat(12) { i -> val h = 0.06f + ((i * 5) % 7) * 0.035f; box(s.copy(alpha = if (i == 7) 1f else 0.35f), 0.08f + i * 0.071f, 0.66f - h, 0.04f, h, 0.02f) }
            box(t, 0.08f, 0.78f, 0.84f, 0.4f, 0.08f); box(a.copy(alpha = 0.85f), 0.13f, 0.83f, 0.3f, 0.3f, 0.05f)
            repeat(2) { box(t, 0.08f, 1.27f + it * 0.17f, 0.84f, 0.13f, 0.065f) }
        }
        HomeStyle.ORBIT -> {
            lines(s, 0.08f, 0.12f, 1, 0.45f)
            dot(a.copy(alpha = 0.85f), 0.46f, 0.7f, 0.25f); dot(t, 0.8f, 0.42f, 0.13f); dot(t, 0.2f, 1.04f, 0.15f)
            dot(t, 0.74f, 1.02f, 0.17f); dot(t, 0.17f, 0.42f, 0.1f); dot(t, 0.47f, 1.14f, 0.09f)
            repeat(4) { dot(t, 0.17f + it * 0.22f, 1.43f, 0.09f) }
        }
        HomeStyle.STRATA -> {
            lines(s, 0.08f, 0.12f, 1, 0.5f)
            repeat(4) { i ->
                val y = 0.28f + i * 0.34f
                box(a.copy(alpha = 0.55f - i * 0.12f), 0f, y, 1f, 0.5f, 0.12f)
                repeat(3) { box(t, 0.08f + it * 0.3f, y + 0.09f, 0.25f, 0.18f, 0.05f) }
            }
        }
        HomeStyle.SIGNATURE -> {
            drawCircle(Brush.radialGradient(listOf(a.copy(alpha = 0.45f), Color.Transparent), Offset(size.width / 2, 0f), size.width * 0.8f), size.width * 0.8f, Offset(size.width / 2, 0f))
            val u = size.width
            drawRoundRect(a.copy(alpha = 0.8f), Offset(u * 0.22f, u * 0.14f), Size(u * 0.56f, u * 0.7f), CornerRadius(u * 0.28f, u * 0.28f))
            repeat(3) { box(t, 0.08f + it * 0.3f, 1.0f, 0.26f, 0.26f) }
            repeat(3) { box(t, 0.08f + it * 0.3f, 1.34f, 0.26f, 0.26f) }
        }
        HomeStyle.DAILY_FEED -> {
            // Nine tiles, page dots, then song rows.
            repeat(9) { i -> box(if (i == 0) a.copy(alpha = 0.85f) else t, 0.08f + (i % 3) * 0.29f, 0.12f + (i / 3) * 0.29f, 0.26f, 0.26f) }
            repeat(3) { i -> dot(if (i == 0) a else s.copy(alpha = 0.3f), 0.43f + i * 0.07f, 1.03f, 0.016f) }
            lines(s, 0.08f, 1.12f, 1, 0.4f)
            repeat(3) { i ->
                val y = 1.2f + i * 0.14f
                box(t, 0.08f, y, 0.11f, 0.11f, 0.02f); lines(s, 0.23f, y + 0.02f, 2, 0.5f, 0.05f)
            }
        }
        HomeStyle.NATIVE_ELEGANCE -> {
            box(a.copy(alpha = 0.75f), 0.08f, 0.12f, 0.84f, 0.5f, 0.06f)
            lines(s, 0.08f, 0.7f, 1, 0.4f)
            repeat(3) { box(t, 0.08f + it * 0.3f, 0.8f, 0.26f, 0.26f) }
            lines(s, 0.08f, 1.16f, 1, 0.4f)
            repeat(3) { box(t, 0.08f + it * 0.3f, 1.26f, 0.26f, 0.26f) }
        }
        HomeStyle.CINEMATIC -> {
            drawRect(Brush.verticalGradient(listOf(a, a.copy(alpha = 0f)), 0f, size.height * 0.5f), size = Size(size.width, size.height * 0.5f))
            lines(s, 0.08f, 0.62f, 2, 0.5f)
            repeat(2) { box(t, 0.08f + it * 0.5f, 0.9f, 0.44f, 0.26f) }
            repeat(2) { box(t, 0.08f + it * 0.5f, 1.26f, 0.44f, 0.26f) }
        }
        HomeStyle.MOSAIC_FLOW -> {
            box(a.copy(alpha = 0.8f), 0.04f, 0.1f, 0.6f, 0.6f, 0.02f); box(t, 0.66f, 0.1f, 0.3f, 0.29f, 0.02f); box(t, 0.66f, 0.41f, 0.3f, 0.29f, 0.02f)
            box(t, 0.04f, 0.72f, 0.3f, 0.3f, 0.02f); box(s, 0.36f, 0.72f, 0.6f, 0.3f, 0.02f)
            box(t, 0.04f, 1.04f, 0.45f, 0.5f, 0.02f); box(t, 0.51f, 1.04f, 0.45f, 0.24f, 0.02f); box(a.copy(alpha = 0.5f), 0.51f, 1.3f, 0.45f, 0.24f, 0.02f)
        }
        HomeStyle.EDITORIAL_STUDIO -> {
            lines(s, 0.08f, 0.1f, 1, 0.5f)
            box(a.copy(alpha = 0.8f), 0.08f, 0.18f, 0.84f, 0.56f, 0.01f)
            lines(s, 0.08f, 0.8f, 2, 0.7f)
            repeat(5) { i -> box(s, 0.08f, 1.0f + i * 0.12f, 0.06f, 0.06f, 0.01f); box(t, 0.2f, 1.0f + i * 0.12f, 0.72f, 0.02f, 0.01f) }
        }
        HomeStyle.COVER_STORIES -> {
            box(a.copy(alpha = 0.85f), 0.06f, 0.1f, 0.88f, 1.2f, 0.06f)
            lines(Color.White.copy(alpha = 0.6f), 0.12f, 1.05f, 2, 0.5f)
            repeat(4) { dot(if (it == 0) s else t, 0.38f + it * 0.08f, 1.45f, 0.015f) }
        }
        HomeStyle.COMPACT_DAILY -> {
            repeat(3) { r -> repeat(2) { c -> box(if (r == 0 && c == 0) a.copy(alpha = 0.7f) else t, 0.06f + c * 0.45f, 0.1f + r * 0.15f, 0.43f, 0.12f, 0.03f) } }
            repeat(6) { i -> box(t, 0.06f, 0.6f + i * 0.15f, 0.12f, 0.12f, 0.02f); box(s, 0.22f, 0.63f + i * 0.15f, 0.5f, 0.025f, 0.01f) }
        }
        HomeStyle.MODULAR_BENTO -> {
            box(a.copy(alpha = 0.8f), 0.06f, 0.1f, 0.88f, 0.4f, 0.05f)
            box(t, 0.06f, 0.54f, 0.42f, 0.42f, 0.05f); box(t, 0.52f, 0.54f, 0.42f, 0.2f, 0.05f); box(s, 0.52f, 0.76f, 0.42f, 0.2f, 0.05f)
            box(t, 0.06f, 1.0f, 0.88f, 0.22f, 0.05f); box(t, 0.06f, 1.26f, 0.42f, 0.3f, 0.05f); box(a.copy(alpha = 0.4f), 0.52f, 1.26f, 0.42f, 0.3f, 0.05f)
        }
        HomeStyle.ARTIST_FIRST -> {
            dot(a.copy(alpha = 0.8f), 0.5f, 0.38f, 0.26f)
            lines(s, 0.3f, 0.72f, 1, 0.4f)
            repeat(4) { dot(t, 0.16f + it * 0.23f, 0.95f, 0.09f) }
            repeat(2) { box(t, 0.06f + it * 0.45f, 1.15f, 0.43f, 0.36f, 0.04f) }
        }
        HomeStyle.COVERFLOW -> {
            box(t, 0.02f, 0.22f, 0.26f, 0.4f, 0.03f); box(t, 0.72f, 0.22f, 0.26f, 0.4f, 0.03f)
            box(a.copy(alpha = 0.85f), 0.22f, 0.14f, 0.56f, 0.56f, 0.04f)
            lines(s, 0.3f, 0.78f, 2, 0.4f)
            repeat(3) { box(t, 0.06f + it * 0.3f, 1.0f, 0.26f, 0.26f) }
            repeat(3) { box(t, 0.06f + it * 0.3f, 1.32f, 0.26f, 0.26f) }
        }
        HomeStyle.GALLERY_WALL -> {
            // Matted frames: a pale mat round each cover, mixed sizes.
            val mat = Color(0xFFF2F2F2)
            fun framed(x: Float, y: Float, w: Float, h: Float, fill: Color) { box(Color(0xFF1F1F1F), x, y, w, h, 0f); box(mat, x + 0.01f, y + 0.01f, w - 0.02f, h - 0.02f, 0f); box(fill, x + 0.05f, y + 0.05f, w - 0.1f, h - 0.1f, 0f) }
            lines(s, 0.08f, 0.1f, 1, 0.5f)
            framed(0.06f, 0.2f, 0.52f, 0.66f, a.copy(alpha = 0.85f))
            framed(0.62f, 0.2f, 0.32f, 0.31f, t); framed(0.62f, 0.55f, 0.32f, 0.31f, t)
            framed(0.06f, 1.0f, 0.26f, 0.34f, t); framed(0.36f, 1.0f, 0.28f, 0.28f, t); framed(0.68f, 1.0f, 0.28f, 0.22f, t)
        }
        HomeStyle.RECORD_CRATE -> {
            // Sleeves with the disc half out.
            lines(s, 0.08f, 0.1f, 1, 0.5f)
            dot(Color(0xFF111111), 0.62f, 0.52f, 0.3f); dot(a, 0.62f, 0.52f, 0.1f)
            box(a.copy(alpha = 0.8f), 0.06f, 0.2f, 0.62f, 0.62f, 0.01f)
            repeat(2) { i -> dot(Color(0xFF111111), 0.32f + i * 0.46f, 1.16f, 0.14f); box(t, 0.06f + i * 0.46f, 1.0f, 0.3f, 0.3f, 0.01f) }
        }
        HomeStyle.CARD_DECK -> {
            // A deck: the top card large, two edges beneath.
            lines(s, 0.08f, 0.1f, 1, 0.5f)
            box(s.copy(alpha = 0.18f), 0.14f, 0.36f, 0.72f, 0.9f, 0.06f)
            box(s.copy(alpha = 0.3f), 0.1f, 0.28f, 0.8f, 0.9f, 0.06f)
            box(a.copy(alpha = 0.85f), 0.06f, 0.2f, 0.88f, 0.9f, 0.06f)
            lines(Color.White.copy(alpha = 0.6f), 0.12f, 0.9f, 2, 0.5f)
        }
        HomeStyle.POLAROID_WALL -> {
            // Instant photos at a tilt: a white print, the picture, the caption strip.
            fun print(cx: Float, cy: Float, w: Float, deg: Float, fill: Color) = rotate(deg, Offset(size.width * cx, size.width * cy)) {
                box(Color(0xFFF7F7F7), cx - w / 2, cy - w * 0.6f, w, w * 1.2f, 0.005f)
                box(fill, cx - w / 2 + w * 0.06f, cy - w * 0.54f, w * 0.88f, w * 0.88f, 0f)
            }
            lines(s, 0.08f, 0.1f, 1, 0.5f)
            print(0.3f, 0.6f, 0.42f, -8f, t); print(0.72f, 0.64f, 0.42f, 7f, t); print(0.5f, 0.6f, 0.52f, -2f, a.copy(alpha = 0.85f))
            print(0.2f, 1.25f, 0.28f, 3f, t); print(0.5f, 1.25f, 0.28f, -2f, t); print(0.8f, 1.25f, 0.28f, 2f, t)
        }
        HomeStyle.RADIO_DIAL -> {
            // A large cover under the needle, smaller to each side, the scale beneath, then presets.
            lines(s, 0.08f, 0.1f, 1, 0.4f)
            box(t, 0.02f, 0.34f, 0.22f, 0.22f, 0.04f); box(t, 0.76f, 0.34f, 0.22f, 0.22f, 0.04f)
            box(a.copy(alpha = 0.85f), 0.24f, 0.2f, 0.52f, 0.52f, 0.05f)
            repeat(17) { i -> box(s, 0.08f + i * 0.05f, if (i % 5 == 0) 0.78f else 0.8f, 0.006f, if (i % 5 == 0) 0.06f else 0.04f, 0f) }
            box(a, 0.495f, 0.76f, 0.012f, 0.1f, 0f)
            repeat(3) { i -> box(t, 0.06f + i * 0.31f, 1.0f, 0.27f, 0.27f, 0.04f); dot(a, 0.1f + i * 0.31f, 1.04f, 0.02f) }
        }
        HomeStyle.SPOTLIGHT -> {
            // Shelf tabs, one cover lit on the stage, its neighbours dim, then a grid.
            box(a, 0.06f, 0.08f, 0.28f, 0.07f, 0.035f); box(t, 0.37f, 0.08f, 0.24f, 0.07f, 0.035f); box(t, 0.64f, 0.08f, 0.24f, 0.07f, 0.035f)
            drawCircle(Brush.radialGradient(listOf(a.copy(alpha = 0.45f), Color.Transparent), Offset(size.width / 2, size.width * 0.2f), size.width * 0.6f), size.width * 0.6f, Offset(size.width / 2, size.width * 0.2f))
            box(t, 0.02f, 0.36f, 0.18f, 0.18f, 0.03f); box(t, 0.8f, 0.36f, 0.18f, 0.18f, 0.03f)
            box(a.copy(alpha = 0.85f), 0.22f, 0.22f, 0.56f, 0.56f, 0.05f)
            lines(s, 0.3f, 0.84f, 1, 0.4f)
            repeat(3) { i -> box(t, 0.06f + i * 0.31f, 0.98f, 0.27f, 0.27f, 0.03f) }
        }
        HomeStyle.CHAPTERS -> {
            // A large thin numeral, the chapter's title, its covers; then the next chapter.
            box(a.copy(alpha = 0.9f), 0.08f, 0.1f, 0.05f, 0.2f, 0.01f); box(a.copy(alpha = 0.9f), 0.16f, 0.1f, 0.05f, 0.2f, 0.01f)
            lines(s, 0.3f, 0.16f, 2, 0.5f)
            box(a.copy(alpha = 0.8f), 0.08f, 0.36f, 0.84f, 0.5f, 0.03f)
            box(s.copy(alpha = 0.4f), 0.08f, 0.96f, 0.84f, 0.006f, 0f)
            box(a.copy(alpha = 0.5f), 0.08f, 1.04f, 0.05f, 0.2f, 0.01f); box(a.copy(alpha = 0.5f), 0.16f, 1.04f, 0.05f, 0.2f, 0.01f)
            lines(s, 0.3f, 1.1f, 2, 0.5f)
        }
        HomeStyle.TYPESET -> {
            // Words first: big titles, the covers small plates beside them.
            box(s, 0.08f, 0.1f, 0.7f, 0.1f, 0.01f); box(s, 0.08f, 0.24f, 0.5f, 0.1f, 0.01f)
            repeat(4) { i ->
                val y = 0.5f + i * 0.24f
                box(s.copy(alpha = if (i == 0) 0.9f else 0.6f), 0.08f, y, if (i == 0) 0.6f else 0.48f, 0.05f, 0.01f)
                box(if (i == 0) a.copy(alpha = 0.85f) else t, 0.78f, y - 0.03f, 0.14f, 0.14f, 0.02f)
                box(s.copy(alpha = 0.2f), 0.08f, y + 0.17f, 0.84f, 0.005f, 0f)
            }
        }
        HomeStyle.GLASS_GALLERY -> {
            // Slabs of glass over their own blurred covers, two rows of covers in each.
            repeat(2) { slab ->
                val y = 0.1f + slab * 0.72f
                box(a.copy(alpha = if (slab == 0) 0.45f else 0.3f), 0.04f, y, 0.92f, 0.64f, 0.08f)
                box(Color.White.copy(alpha = 0.12f), 0.04f, y, 0.92f, 0.64f, 0.08f)
                lines(Color.White.copy(alpha = 0.7f), 0.1f, y + 0.06f, 1, 0.4f)
                repeat(2) { row -> repeat(3) { i -> box(t, 0.1f + i * 0.28f, y + 0.16f + row * 0.23f, 0.24f, 0.19f, 0.03f) } }
            }
        }
        HomeStyle.TOP_PICKS -> {
            // Tall picture cards with a tinted foot, then a row of squares.
            lines(s, 0.08f, 0.1f, 1, 0.4f)
            repeat(2) { i ->
                val x = 0.06f + i * 0.62f
                box(a.copy(alpha = if (i == 0) 0.85f else 0.5f), x, 0.2f, 0.56f, 0.56f, 0.04f)
                box(a.copy(alpha = if (i == 0) 0.45f else 0.3f), x, 0.74f, 0.56f, 0.2f, 0.02f)
                lines(Color.White.copy(alpha = 0.7f), x + 0.04f, 0.8f, 2, 0.4f)
            }
            lines(s, 0.08f, 1.04f, 1, 0.36f)
            repeat(3) { i -> box(t, 0.06f + i * 0.31f, 1.12f, 0.27f, 0.27f, 0.03f) }
        }
        HomeStyle.QUICK_PICKS -> {
            // Song rows four to a column, the next column peeking in; then small covers.
            box(s.copy(alpha = 0.4f), 0.08f, 0.08f, 0.2f, 0.02f, 0.01f)
            lines(s, 0.08f, 0.13f, 1, 0.5f)
            repeat(4) { r ->
                val y = 0.24f + r * 0.17f
                box(if (r == 0) a.copy(alpha = 0.85f) else t, 0.08f, y, 0.13f, 0.13f, 0.01f)
                lines(s, 0.25f, y + 0.02f, 2, 0.42f, 0.06f)
                box(t, 0.9f, y, 0.13f, 0.13f, 0.01f)
            }
            lines(s, 0.08f, 0.98f, 1, 0.4f)
            repeat(2) { row -> repeat(4) { i -> box(t, 0.06f + i * 0.23f, 1.06f + row * 0.24f, 0.2f, 0.2f, 0.02f) } }
        }
        HomeStyle.SHORTCUT_GRID -> {
            // Chips, then eight shortcut tiles two to a row, then big squares.
            box(a, 0.06f, 0.08f, 0.18f, 0.07f, 0.035f); box(t, 0.27f, 0.08f, 0.22f, 0.07f, 0.035f); box(t, 0.52f, 0.08f, 0.3f, 0.07f, 0.035f)
            repeat(4) { r -> repeat(2) { c ->
                val x = 0.06f + c * 0.46f; val y = 0.22f + r * 0.15f
                box(t, x, y, 0.42f, 0.12f, 0.015f); box(a.copy(alpha = 0.8f), x, y, 0.12f, 0.12f, 0.01f); lines(s, x + 0.15f, y + 0.045f, 1, 0.2f)
            } }
            lines(s, 0.06f, 0.86f, 1, 0.4f)
            repeat(2) { box(t, 0.06f + it * 0.46f, 0.94f, 0.42f, 0.42f, 0.03f) }
        }
        HomeStyle.MOOD_GRADIENT -> {
            // Two bands of colour, each with big rounded cards.
            repeat(2) { band ->
                val y = 0.06f + band * 0.74f
                drawRect(Brush.verticalGradient(listOf(a.copy(alpha = 0.55f), Color.Transparent), size.width * y, size.width * (y + 0.68f)),
                    Offset(size.width * 0.02f, size.width * y), Size(size.width * 0.96f, size.width * 0.68f))
                lines(s, 0.08f, y + 0.06f, 1, 0.5f)
                val side = if (band == 0) 0.52f else 0.4f
                repeat(2) { box(t, 0.08f + it * (side + 0.04f), y + 0.16f, side, side, 0.06f) }
            }
        }
        HomeStyle.STORY_RINGS -> {
            // Rings along the top, then tall cards.
            repeat(4) { i ->
                val cx = 0.15f + i * 0.235f
                drawCircle(a, size.width * 0.095f, Offset(size.width * cx, size.width * 0.16f), style = Stroke(size.width * 0.012f))
                dot(t, cx, 0.16f, 0.078f)
            }
            lines(s, 0.08f, 0.34f, 1, 0.4f)
            repeat(2) { i -> box(if (i == 0) a.copy(alpha = 0.8f) else t, 0.06f + i * 0.6f, 0.44f, 0.56f, 0.84f, 0.05f) }
        }
        HomeStyle.NEON_NIGHT -> {
            drawRect(Color(0xFF05030A))
            dot(a, 0.08f, 0.1f, 0.022f); lines(Color.White.copy(alpha = 0.8f), 0.14f, 0.09f, 1, 0.4f)
            box(t, 0.06f, 0.18f, 0.88f, 0.6f, 0.04f)
            drawRoundRect(a, Offset(size.width * 0.06f, size.width * 0.18f), Size(size.width * 0.88f, size.width * 0.6f), CornerRadius(size.width * 0.04f), style = Stroke(size.width * 0.01f))
            repeat(3) { r ->
                val y = 0.86f + r * 0.16f
                box(a, 0.06f, y + 0.03f, 0.06f, 0.04f, 0.005f)
                drawRoundRect(a.copy(alpha = 0.7f), Offset(size.width * 0.16f, size.width * y), Size(size.width * 0.11f, size.width * 0.11f), CornerRadius(size.width * 0.015f), style = Stroke(size.width * 0.006f))
                lines(Color.White.copy(alpha = 0.7f), 0.32f, y + 0.03f, 1, 0.5f)
            }
        }
        HomeStyle.DAILY_MIX_TILES -> {
            lines(s, 0.08f, 0.08f, 1, 0.4f)
            val colors = listOf(Color(0xFF1C9973), Color(0xFFDB5433), Color(0xFF524DD1), Color(0xFFD69E1F))
            repeat(2) { r -> repeat(2) { c ->
                val x = 0.06f + c * 0.46f; val y = 0.18f + r * 0.56f
                box(colors[r * 2 + c], x, y, 0.42f, 0.5f, 0.04f)
                box(t, x + 0.18f, y + 0.12f, 0.2f, 0.2f, 0.02f)
                lines(Color.White, x + 0.04f, y + 0.4f, 1, 0.24f)
            } }
        }
        HomeStyle.MAGAZINE_COVER -> {
            box(a.copy(alpha = 0.85f), 0.06f, 0.08f, 0.88f, 1.12f, 0.02f)
            box(Color.White, 0.1f, 0.12f, 0.5f, 0.08f, 0.01f)
            repeat(3) { lines(Color.White.copy(alpha = 0.8f), 0.12f, 0.5f + it * 0.08f, 1, 0.36f) }
            box(Color.White, 0.1f, 0.98f, 0.7f, 0.07f, 0.01f)
            lines(s, 0.08f, 1.3f, 1, 0.5f)
        }
        HomeStyle.VINYL_WALL -> {
            fun sleeve(x: Float, y: Float, side: Float) {
                dot(Color(0xFF151515), x + side / 2, y + side * 0.45f, side * 0.45f)
                box(t, x, y + side * 0.16f, side, side, 0.01f)
            }
            lines(s, 0.08f, 0.06f, 1, 0.4f)
            sleeve(0.06f, 0.14f, 0.58f); sleeve(0.68f, 0.14f, 0.26f); sleeve(0.68f, 0.48f, 0.26f)
            repeat(3) { sleeve(0.06f + it * 0.31f, 0.86f, 0.26f) }
        }
        HomeStyle.MINIMAL_MONO -> {
            lines(s.copy(alpha = 0.4f), 0.08f, 0.06f, 1, 0.3f)
            box(Color(0xFF8A8A8A), 0.08f, 0.14f, 0.84f, 0.6f, 0f)
            lines(s, 0.08f, 0.8f, 1, 0.6f)
            repeat(3) { r ->
                val y = 0.94f + r * 0.16f
                box(s.copy(alpha = 0.2f), 0.08f, y, 0.84f, 0.004f, 0f)
                lines(s.copy(alpha = 0.6f), 0.08f, y + 0.05f, 1, 0.5f)
                box(Color(0xFF9A9A9A), 0.8f, y + 0.03f, 0.1f, 0.1f, 0f)
            }
        }
        HomeStyle.TIMELINE -> {
            // A rail down the edge, a stop at each shelf.
            box(a.copy(alpha = 0.4f), 0.075f, 0.12f, 0.01f, 1.4f, 0f)
            drawCircle(a, size.width * 0.03f, Offset(size.width * 0.08f, size.width * 0.12f), style = Stroke(size.width * 0.012f))
            lines(s, 0.16f, 0.1f, 1, 0.4f)
            box(a.copy(alpha = 0.85f), 0.16f, 0.2f, 0.78f, 0.48f, 0.04f)
            dot(a, 0.08f, 0.82f, 0.03f); lines(s, 0.16f, 0.8f, 1, 0.4f)
            repeat(3) { box(t, 0.16f + it * 0.27f, 0.9f, 0.24f, 0.24f, 0.03f) }
            dot(a, 0.08f, 1.26f, 0.03f); lines(s, 0.16f, 1.24f, 1, 0.4f)
            repeat(3) { box(t, 0.16f + it * 0.27f, 1.34f, 0.24f, 0.24f, 0.03f) }
        }
        HomeStyle.MIXTAPE -> {
            // Cassettes: a grey shell, the label with its white strip, two reels in a dark window.
            fun tape(x: Float, y: Float, w: Float, fill: Color) {
                val h = w * 0.64f
                box(Color(0xFF333333), x, y, w, h, 0.03f)
                box(fill, x + w * 0.06f, y + h * 0.07f, w * 0.88f, h * 0.56f, 0.01f)
                box(Color(0xFFF2F2F2), x + w * 0.06f, y + h * 0.07f, w * 0.88f, h * 0.14f, 0f)
                box(Color.Black.copy(alpha = 0.7f), x + w * 0.27f, y + h * 0.68f, w * 0.46f, h * 0.2f, h * 0.1f)
                dot(Color.White, x + w * 0.4f, y + h * 0.78f, w * 0.045f); dot(Color.White, x + w * 0.6f, y + h * 0.78f, w * 0.045f)
            }
            lines(s, 0.08f, 0.1f, 1, 0.4f)
            tape(0.06f, 0.2f, 0.88f, a.copy(alpha = 0.85f))
            tape(0.06f, 0.86f, 0.42f, t); tape(0.52f, 0.86f, 0.42f, t)
            tape(0.06f, 1.2f, 0.42f, t); tape(0.52f, 1.2f, 0.42f, t)
        }
        HomeStyle.FILM_STRIP -> {
            // Frames on black film, sprocket holes along both edges.
            fun strip(y: Float, h: Float, frames: Int, first: Color) {
                box(Color(0xFF111111), 0f, y, 1f, h + 0.12f, 0f)
                repeat(16) { i -> box(Color(0xFFDDDDDD), 0.02f + i * 0.0625f, y + 0.02f, 0.025f, 0.025f, 0.004f); box(Color(0xFFDDDDDD), 0.02f + i * 0.0625f, y + h + 0.075f, 0.025f, 0.025f, 0.004f) }
                val fw = 1f / frames
                repeat(frames) { i -> box(if (i == 0) first else t, i * fw + 0.015f, y + 0.06f, fw - 0.03f, h, 0.005f) }
            }
            lines(s, 0.08f, 0.1f, 1, 0.4f)
            strip(0.18f, 0.52f, 1, a.copy(alpha = 0.85f))
            lines(s, 0.08f, 0.9f, 1, 0.5f)
            strip(1.02f, 0.28f, 3, t)
        }
        HomeStyle.BOOKSHELF -> {
            // One cover facing out, spines beside it, on wooden boards.
            val wood = Color(0xFF66452B)
            lines(s, 0.08f, 0.1f, 1, 0.4f)
            box(a.copy(alpha = 0.85f), 0.06f, 0.22f, 0.4f, 0.52f, 0.01f)
            repeat(5) { i -> box(t.copy(alpha = 0.9f), 0.5f + i * 0.09f, 0.3f + (i % 3) * 0.04f, 0.075f, 0.44f - (i % 3) * 0.04f, 0.005f) }
            box(wood, 0f, 0.74f, 1f, 0.03f, 0f)
            repeat(10) { i -> box(t.copy(alpha = 0.9f), 0.04f + i * 0.095f, 1.02f + (i % 3) * 0.04f, 0.08f, 0.36f - (i % 3) * 0.04f, 0.005f) }
            box(wood, 0f, 1.38f, 1f, 0.03f, 0f)
        }
        HomeStyle.TICKET_STUBS -> {
            // Tickets: cover, two lines, the dashed tear and the stub.
            lines(s, 0.08f, 0.1f, 1, 0.4f)
            repeat(4) { i ->
                val y = 0.2f + i * 0.33f
                box(a.copy(alpha = 0.18f), 0.06f, y, 0.88f, 0.28f, 0.04f)
                box(if (i == 0) a.copy(alpha = 0.85f) else t, 0.1f, y + 0.04f, 0.2f, 0.2f, 0.02f)
                box(a, 0.34f, y + 0.06f, 0.18f, 0.02f, 0.01f); box(s, 0.34f, y + 0.11f, 0.3f, 0.03f, 0.01f)
                repeat(5) { d -> box(s, 0.71f, y + 0.03f + d * 0.05f, 0.006f, 0.025f, 0f) }
                box(a, 0.77f, y + 0.12f, 0.12f, 0.04f, 0.01f)
            }
        }
    }
}

private fun DrawScope.playerSketch(st: PlayerStyle, k: Sketch) {
    st.terminalLook?.let { return terminalSketch(it) }
    st.line?.let { return lineSketch(it, 1, k) }
    val (a, t, s) = Triple(k.accent, k.tile, k.strong)
    val u = size.width
    fun controls(y: Float, ink: Color = s) {
        box(ink, 0.1f, y, 0.8f, 0.015f, 0.01f)
        dot(ink, 0.3f, y + 0.14f, 0.04f); dot(ink, 0.5f, y + 0.14f, 0.07f); dot(ink, 0.7f, y + 0.14f, 0.04f)
    }
    when (st) {
        PlayerStyle.CINEMATIC -> {
            drawRect(Brush.verticalGradient(listOf(a, a.copy(alpha = 0.2f), Color.Transparent), 0f, size.height * 0.8f))
            lines(s, 0.1f, 1.1f, 2, 0.5f); controls(1.3f)
        }
        PlayerStyle.CLASSIC -> { box(a.copy(alpha = 0.85f), 0.12f, 0.2f, 0.76f, 0.76f, 0.04f); lines(s, 0.1f, 1.08f, 2, 0.5f); controls(1.3f) }
        PlayerStyle.VINYL -> {
            dot(Color.Black.copy(alpha = 0.85f), 0.5f, 0.6f, 0.4f)
            repeat(4) { drawCircle(Color.White.copy(alpha = 0.08f), u * (0.18f + it * 0.06f), Offset(u * 0.5f, u * 0.6f), style = Stroke(1f)) }
            dot(a, 0.5f, 0.6f, 0.13f)
            drawLine(s, Offset(u * 0.92f, u * 0.14f), Offset(u * 0.7f, u * 0.62f), strokeWidth = u * 0.02f)
            lines(s, 0.1f, 1.1f, 2, 0.5f); controls(1.3f)
        }
        PlayerStyle.GLASS -> { drawRect(a.copy(alpha = 0.8f)); box(Color.White.copy(alpha = 0.22f), 0.06f, 1.08f, 0.88f, 0.44f, 0.08f); lines(Color.White.copy(alpha = 0.7f), 0.12f, 1.14f, 2, 0.5f); controls(1.28f, Color.White.copy(alpha = 0.8f)) }
        PlayerStyle.ESSENTIAL_OLED -> { drawRect(Color.Black); box(a.copy(alpha = 0.85f), 0.16f, 0.24f, 0.68f, 0.68f, 0.02f); lines(Color.White.copy(alpha = 0.7f), 0.1f, 1.08f, 2, 0.5f); controls(1.3f, Color.White.copy(alpha = 0.8f)) }
        PlayerStyle.FULL_BLEED -> { drawRect(Brush.verticalGradient(listOf(a, a.copy(alpha = 0.6f), Color.Black.copy(alpha = 0.7f)))); lines(Color.White.copy(alpha = 0.8f), 0.1f, 1.1f, 2, 0.5f); controls(1.3f, Color.White.copy(alpha = 0.85f)) }
        PlayerStyle.TYPOGRAPHY_FIRST -> {
            drawRect(Color.Black); box(a, 0.1f, 0.2f, 0.16f, 0.16f, 0.02f)
            repeat(3) { box(Color.White.copy(alpha = 0.85f), 0.1f, 0.5f + it * 0.14f, if (it == 2) 0.5f else 0.8f, 0.09f, 0.01f) }
            controls(1.3f, Color.White.copy(alpha = 0.7f))
        }
        PlayerStyle.HIFI_STUDIO -> {
            box(a.copy(alpha = 0.85f), 0.2f, 0.16f, 0.6f, 0.6f, 0.03f)
            box(t, 0.1f, 0.86f, 0.8f, 0.2f, 0.03f); box(s, 0.16f, 0.92f, 0.28f, 0.08f, 0.01f); box(s, 0.56f, 0.92f, 0.28f, 0.08f, 0.01f)
            repeat(5) { box(t, 0.1f + it * 0.165f, 1.36f, 0.14f, 0.12f, 0.02f) }
        }
        PlayerStyle.LYRICS_FIRST -> {
            box(a.copy(alpha = 0.85f), 0.08f, 0.1f, 0.14f, 0.14f, 0.02f); lines(s, 0.26f, 0.12f, 2, 0.4f)
            repeat(6) { box(if (it == 2) s else t, 0.08f, 0.38f + it * 0.12f, if (it % 2 == 0) 0.84f else 0.6f, 0.06f, 0.01f) }
            controls(1.3f)
        }
        PlayerStyle.QUEUE_FOCUS -> {
            box(a.copy(alpha = 0.8f), 0.06f, 0.1f, 0.88f, 0.26f, 0.04f)
            repeat(8) { i -> box(t, 0.06f, 0.46f + i * 0.12f, 0.1f, 0.1f, 0.02f); box(s, 0.2f, 0.49f + i * 0.12f, 0.6f, 0.025f, 0.01f) }
        }
        PlayerStyle.ORBIT_GLASS -> {
            dot(t, 0.12f, 0.6f, 0.1f); dot(t, 0.88f, 0.6f, 0.1f)
            drawArc(a, -90f, 240f, false, Offset(u * 0.16f, u * 0.26f), Size(u * 0.68f, u * 0.68f), style = Stroke(u * 0.025f))
            dot(a.copy(alpha = 0.75f), 0.5f, 0.6f, 0.28f)
            lines(s, 0.1f, 1.1f, 2, 0.5f); controls(1.3f)
        }
        PlayerStyle.PORTRAIT_CINEMA -> {
            box(a.copy(alpha = 0.85f), 0.16f, 0.08f, 0.68f, 0.96f, 0.04f)
            lines(s, 0.2f, 1.12f, 1, 0.6f); dot(s, 0.5f, 1.36f, 0.09f); lines(t, 0.2f, 1.5f, 1, 0.6f)
        }
        PlayerStyle.SOFT_TOUCH -> {
            box(t, 0.1f, 0.14f, 0.8f, 0.8f, 0.12f); box(a.copy(alpha = 0.7f), 0.16f, 0.2f, 0.68f, 0.68f, 0.1f)
            lines(s, 0.1f, 1.06f, 2, 0.5f)
            repeat(3) { box(t, 0.12f + it * 0.27f, 1.34f, 0.22f, 0.16f, 0.06f) }
        }
        PlayerStyle.PROCESS_MONITOR, PlayerStyle.SCOPE, PlayerStyle.MAN_PAGE, PlayerStyle.MEDIA_WINDOW -> Unit
        PlayerStyle.DOT_TURNTABLE, PlayerStyle.BRUTAL_SLAB -> Unit
    }
}

private fun DrawScope.librarySketch(st: LibraryAppearance, k: Sketch) {
    st.terminalLook?.let { return terminalSketch(it) }
    st.line?.let { return lineSketch(it, 2, k) }
    val (a, t, s) = Triple(k.accent, k.tile, k.strong)
    when (st) {
        LibraryAppearance.STANDARD -> {
            repeat(4) { i -> box(t, 0.06f, 0.1f + i * 0.13f, 0.88f, 0.1f, 0.03f) }
            repeat(2) { r -> repeat(2) { c -> box(if (r + c == 0) a.copy(alpha = 0.7f) else t, 0.06f + c * 0.45f, 0.68f + r * 0.47f, 0.43f, 0.43f, 0.04f) } }
        }
        LibraryAppearance.AURORA_GLASS -> {
            drawCircle(Brush.radialGradient(listOf(a.copy(alpha = 0.5f), Color.Transparent), Offset(size.width * 0.3f, size.height * 0.2f), size.width), size.width, Offset(size.width * 0.3f, size.height * 0.2f))
            repeat(3) { r -> repeat(2) { c -> box(Color.White.copy(alpha = 0.18f), 0.06f + c * 0.45f, 0.1f + r * 0.48f, 0.43f, 0.43f, 0.06f) } }
        }
        LibraryAppearance.MOSAIC_FLOW -> {
            box(a.copy(alpha = 0.8f), 0f, 0.1f, 0.66f, 0.66f, 0f); box(t, 0.67f, 0.1f, 0.33f, 0.33f, 0f); box(s, 0.67f, 0.44f, 0.33f, 0.32f, 0f)
            box(t, 0f, 0.77f, 0.33f, 0.33f, 0f); box(t, 0.34f, 0.77f, 0.66f, 0.66f, 0f); box(a.copy(alpha = 0.45f), 0f, 1.11f, 0.33f, 0.32f, 0f)
        }
        LibraryAppearance.LIQUID_GLASS -> {
            repeat(3) { r -> repeat(2) { c ->
                box(t, 0.06f + c * 0.45f, 0.1f + r * 0.48f, 0.43f, 0.43f, 0.08f)
                box(Color.White.copy(alpha = 0.25f), 0.08f + c * 0.45f, 0.12f + r * 0.48f, 0.39f, 0.08f, 0.04f)
            } }
        }
        LibraryAppearance.POSTER_WALL -> {
            repeat(2) { r -> repeat(2) { c -> box(if (r + c == 1) a.copy(alpha = 0.75f) else t, 0.06f + c * 0.45f, 0.1f + r * 0.72f, 0.43f, 0.66f, 0.02f) } }
        }
        LibraryAppearance.INDEX -> {
            repeat(12) { i ->
                box(s, 0.06f, 0.1f + i * 0.12f, 0.05f, 0.05f, 0.01f)
                box(if (i == 0) a.copy(alpha = 0.7f) else t, 0.14f, 0.08f + i * 0.12f, 0.09f, 0.09f, 0.01f)
                box(s, 0.28f, 0.11f + i * 0.12f, 0.6f, 0.025f, 0.01f)
            }
        }
        LibraryAppearance.DIRECTORY_TREE, LibraryAppearance.SORTABLE_TABLE, LibraryAppearance.DESKTOP_FOLDERS -> Unit
        LibraryAppearance.DOT_INDEX, LibraryAppearance.CARD_STACKS -> Unit
    }
}

// ---- Player Appearance (the player's ⋯ menu) --------------------------------

/**
 * Player Appearance, opened from the song menu while the player is up (iOS: PlayerAppearanceSheet).
 * Every control writes the one appearance engine, so the player behind redraws at once; nothing
 * here touches playback or the queue.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun PlayerAppearanceSheet(onDismiss: () -> Unit) {
    val player by VeloraAppearance.playerStyle.collectAsStateWithLifecycle()
    val turns by VeloraAppearance.vinylTurns.collectAsStateWithLifecycle()
    val backdrop by VeloraAppearance.playerBackdrop.collectAsStateWithLifecycle()
    val progress by VeloraAppearance.progress.collectAsStateWithLifecycle()
    val control by VeloraAppearance.controlStyle.collectAsStateWithLifecycle()
    val density by VeloraAppearance.controlDensity.collectAsStateWithLifecycle()
    val art by VeloraAppearance.artwork.collectAsStateWithLifecycle()
    val background by VeloraAppearance.background.collectAsStateWithLifecycle()
    val tuning by VeloraAppearance.tuning.collectAsStateWithLifecycle()
    val theme = LocalVeloraTheme.current
    val tokens = LocalVeloraTokens.current
    val ink = MaterialTheme.colorScheme.onBackground
    val dark = MaterialTheme.colorScheme.background.luminanceIsDark()
    val sketch = Sketch(theme.accentColor, ink.copy(alpha = 0.16f), ink.copy(alpha = 0.32f), MaterialTheme.colorScheme.background)

    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
        tonalElevation = 0.dp,
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                "Player Appearance", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
            )
            SheetSection("Layout") {
                val rowState = androidx.compose.foundation.lazy.rememberLazyListState(
                    initialFirstVisibleItemIndex = (playerPickerOrder.indexOf(player) - 1).coerceAtLeast(0),
                )
                LazyRow(state = rowState, contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(playerPickerOrder) { s ->
                        val selected = s == player
                        Column(
                            Modifier.width(96.dp).clickable { VeloraAppearance.setPlayerStyle(s) }
                                .semantics { contentDescription = s.title; this.selected = selected },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                Modifier.size(96.dp, 156.dp).clip(RoundedCornerShape(16.dp)).background(tokens.cardFill)
                                    .border(if (selected) 2.5.dp else 0.5.dp, if (selected) theme.accentColor else tokens.cardStroke, RoundedCornerShape(16.dp)),
                            ) { Canvas(Modifier.size(96.dp, 156.dp)) { playerSketch(s, sketch) } }
                            Text(
                                s.title, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal),
                                color = if (selected) ink else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                }
            }
            Column(Modifier.padding(horizontal = 4.dp)) {
                SliderLine("Background intensity", backdrop, 0.3f..1f, onChange = VeloraAppearance::setPlayerBackdrop)
                if (player == PlayerStyle.VINYL) ToggleRow("Turn the record while playing", turns, VeloraAppearance::setVinylTurns)
            }
            SheetSection("Progress bar") {
                Box(
                    Modifier.padding(horizontal = 20.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(tokens.cardFill)
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                ) { VeloraProgressPreview(progress) }
                ChoiceStrip(ProgressStyle.entries, progress.style, { it.title }) { VeloraAppearance.setProgress(progress.copy(style = it)) }
            }
            SheetSection("Controls") {
                ChoiceStrip(ControlStyle.entries, control, { it.title }, VeloraAppearance::setControlStyle)
            }
            SheetSection("Artwork") {
                ChoiceStrip(ArtworkPresentation.entries, art, { it.title }, VeloraAppearance::setArtwork)
                art.incompatibility(player)?.let { Note(it) }
            }
            SheetSection("Spacing") {
                ChoiceStrip(ControlDensity.entries, density, { it.title }, VeloraAppearance::setControlDensity)
            }
            SheetSection("Background") {
                val photo by VeloraPhoto.image.collectAsStateWithLifecycle()
                val photos = rememberPhotoChooser()
                val bgState = androidx.compose.foundation.lazy.rememberLazyListState(
                    initialFirstVisibleItemIndex = (AppBackground.entries.indexOf(background) - 1).coerceAtLeast(0),
                )
                LazyRow(state = bgState, contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(AppBackground.entries) { bg ->
                        val selected = bg == background
                        Column(Modifier.width(84.dp).clickable { photos.choose(bg) }.semantics { contentDescription = bg.title; this.selected = selected }) {
                            Box(
                                Modifier.size(84.dp, 60.dp).clip(RoundedCornerShape(12.dp))
                                    .border(if (selected) 2.dp else 0.5.dp, if (selected) theme.accentColor else tokens.cardStroke, RoundedCornerShape(12.dp)),
                            ) { BackgroundPreview(BackgroundSpec(bg, tuning, theme.accentColor, theme.canvasColor, bg.forcesDark || dark, photo = photo.takeIf { bg == AppBackground.MY_PHOTO }), Modifier.size(84.dp, 60.dp)) }
                            Text(bg.title, style = MaterialTheme.typography.labelSmall, maxLines = 1, color = if (selected) ink else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
            Row(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(tokens.cardFill)
                    .clickable { VeloraAppearance.setHideControls(true); onDismiss() }.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.VisibilityOff, null, tint = theme.accentColor)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Hide controls", style = MaterialTheme.typography.bodyLarge, color = ink)
                    Text("Shows only the artwork. Tap the screen to bring the controls back.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Note(
                if (player == PlayerStyle.VINYL && turns) "The record turns while the song plays. Nothing else on the player moves by itself, and nothing analyses the audio."
                else "${player.title} is still: its backdrop is drawn from the artwork's colours.",
            )
        }
    }
}

@Composable
private fun SheetSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(horizontal = 20.dp))
        content()
    }
}

/** A sideways run of pill choices; the chosen one filled with the accent. */
@Composable
private fun <T> ChoiceStrip(options: List<T>, selected: T, label: (T) -> String, onPick: (T) -> Unit) {
    val accent = LocalVeloraTheme.current.accentColor
    val tokens = LocalVeloraTokens.current
    LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options) { o ->
            val on = o == selected
            Text(
                label(o),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium),
                color = if (on) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.clip(CircleShape).background(if (on) accent else tokens.cardFill)
                    .border(0.5.dp, if (on) accent else tokens.cardStroke, CircleShape)
                    .clickable { onPick(o) }.semantics { this.selected = on }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
            )
        }
    }
}

/**
 * The palette button's sheet on Home (iOS: AppearanceSheet): Experience Packs on top, then one
 * live preview per gallery — Theme, Background, Home, Now Playing, Library and Visual Studio. A
 * pack applies in place; a tile closes the sheet and opens its gallery.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSheet(onDismiss: () -> Unit, onOpen: (VeloraPage) -> Unit) {
    val pack by VeloraAppearance.experience.collectAsStateWithLifecycle()
    val themeId by VeloraAppearance.theme.collectAsStateWithLifecycle()
    val background by VeloraAppearance.background.collectAsStateWithLifecycle()
    val tuning by VeloraAppearance.tuning.collectAsStateWithLifecycle()
    val home by VeloraAppearance.homeStyle.collectAsStateWithLifecycle()
    val player by VeloraAppearance.playerStyle.collectAsStateWithLifecycle()
    val library by VeloraAppearance.library.collectAsStateWithLifecycle()
    val fonts by VeloraAppearance.fonts.collectAsStateWithLifecycle()
    val lyrics by VeloraAppearance.lyrics.collectAsStateWithLifecycle()
    val theme = LocalVeloraTheme.current
    val ink = MaterialTheme.colorScheme.onBackground
    val dark = MaterialTheme.colorScheme.background.luminanceIsDark()
    val sketch = Sketch(theme.accentColor, ink.copy(alpha = 0.16f), ink.copy(alpha = 0.32f), MaterialTheme.colorScheme.background)
    val go: (VeloraPage) -> Unit = { onDismiss(); onOpen(it) }

    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
        tonalElevation = 0.dp,
        dragHandle = null,
        sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true),
        modifier = Modifier.statusBarsPadding().padding(top = 12.dp).semantics { contentDescription = "Appearance" },
    ) {
      val scroll = rememberScrollState()
      Box {
      Column {
        Box(Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 6.dp)) {
            Text("Appearance", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = ink, modifier = Modifier.align(Alignment.Center))
            androidx.compose.material3.TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.CenterEnd)) {
                Text("Done", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = theme.accentColor)
            }
        }
        Column(
            Modifier.fillMaxWidth().tourTarget(AppearanceTargets.VIEWPORT).verticalScroll(scroll).padding(top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SheetSection("Experience Packs") {
                val packState = androidx.compose.foundation.lazy.rememberLazyListState(
                    initialFirstVisibleItemIndex = (packPickerOrder.indexOf(pack) - 1).coerceAtLeast(0),
                )
                LazyRow(state = packState, modifier = Modifier.tourTarget(AppearanceTargets.PACKS), contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    item { MiniRandomCard() }
                    items(packPickerOrder) { p -> MiniPackCard(p, selected = p == pack) { VeloraAppearance.apply(p) } }
                }
            }
            SheetSection("Retro Styles") { RetroStyleStrip() }
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SheetTile("Theme", themeId.title, Modifier.weight(1f).tourTarget(AppearanceTargets.THEME), { go(VeloraPage.THEMES) }) {
                        Canvas(Modifier.fillMaxSize()) { themeSketch(theme.canvasColor, theme.elevatedColor, theme.accentColor, ink) }
                    }
                    SheetTile("Background", background.title, Modifier.weight(1f).tourTarget(AppearanceTargets.BACKGROUND), { go(VeloraPage.BACKGROUNDS) }) {
                        BackgroundPreview(BackgroundSpec(background, tuning, theme.accentColor, theme.canvasColor, background.forcesDark || dark), Modifier.fillMaxSize())
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SheetTile("Home", if (VeloraAppearance.homeStudio.collectAsStateWithLifecycle().value.enabled) "Home Studio" else home.title, Modifier.weight(1f).tourTarget(AppearanceTargets.HOME), { go(VeloraPage.HOME) }) {
                        Canvas(Modifier.fillMaxWidth().wrapContentHeight(Alignment.Top, unbounded = true).aspectRatio(0.62f).background(sketch.canvas)) { homeSketch(home, sketch) }
                    }
                    SheetTile("Now Playing", player.title, Modifier.weight(1f).tourTarget(AppearanceTargets.PLAYER), { go(VeloraPage.PLAYER) }) {
                        Canvas(Modifier.fillMaxWidth().wrapContentHeight(Alignment.Top, unbounded = true).aspectRatio(0.62f).background(sketch.canvas)) { playerSketch(player, sketch) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SheetTile("Library", library.title, Modifier.weight(1f).tourTarget(AppearanceTargets.LIBRARY), { go(VeloraPage.LIBRARY) }) {
                        Canvas(Modifier.fillMaxWidth().wrapContentHeight(Alignment.Top, unbounded = true).aspectRatio(0.62f).background(sketch.canvas)) { librarySketch(library, sketch) }
                    }
                    SheetTile("Fonts", fontsSummary(fonts), Modifier.weight(1f).tourTarget(AppearanceTargets.FONTS), { go(VeloraPage.FONTS) }) {
                        FontTilePreview(fonts, theme.accentColor, theme.canvasColor)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SheetTile("Lyrics Style", lyrics.layout.title, Modifier.weight(1f).tourTarget(AppearanceTargets.LYRICS), { go(VeloraPage.LYRICS) }) {
                        LyricsStylePreview(lyrics, theme.accentColor, compact = true)
                    }
                    val lock by VeloraAppearance.lockScreen.collectAsStateWithLifecycle()
                    SheetTile("Lock Screen", lock.style.title, Modifier.weight(1f).tourTarget(AppearanceTargets.LOCK), { go(VeloraPage.LOCK_SCREEN) }) {
                        LockScreenPreview(lock.style, compact = true)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SheetTile("Visual Studio", "Tune everything", Modifier.weight(1f).tourTarget(AppearanceTargets.STUDIO), { go(VeloraPage.HUB) }) {
                        Box(
                            Modifier.fillMaxSize().background(Brush.linearGradient(listOf(theme.accentColor.copy(alpha = 0.55f), theme.canvasColor))),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(34.dp)) }
                    }
                    Spacer(Modifier.weight(1f))
                }
            }
        }
      }
      // The first-run tour, when it opened this sheet, carries on over it.
      AppearanceTour(scroll, onClose = onDismiss)
      }
    }
}

@Composable
private fun MiniPackCard(pack: ExperiencePack, selected: Boolean, onClick: () -> Unit) {
    val spec = packSpec(pack)
    val tokens = LocalVeloraTokens.current
    val shape = RoundedCornerShape(18.dp)
    Column(Modifier.width(132.dp).clickable(onClick = onClick).semantics(mergeDescendants = true) { contentDescription = pack.title; this.selected = selected }) {
        Box(Modifier.size(132.dp, 110.dp).clip(shape).border(if (selected) 3.dp else 0.5.dp, if (selected) spec.accent else tokens.cardStroke, shape)) {
            BackgroundPreview(spec, Modifier.size(132.dp, 110.dp))
            Icon(pack.symbol(), null, tint = spec.accent, modifier = Modifier.align(Alignment.BottomStart).padding(12.dp).size(26.dp))
            if (pack == ExperiencePack.recommended) {
                Text("Recommended", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = if (spec.dark) Color.Black else Color.White,
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).clip(CircleShape).background(spec.accent).padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }
        Text(pack.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground, maxLines = 1, modifier = Modifier.padding(top = 6.dp))
    }
}

/** iOS ExperiencePack.symbol, in Material's nearest glyphs. */
private fun ExperiencePack.symbol(): ImageVector = when (this) {
    ExperiencePack.ESSENTIAL -> Icons.Outlined.Eco
    ExperiencePack.MONTHLY_PULSE -> Icons.Outlined.GraphicEq
    ExperiencePack.SOUND_INDEX -> Icons.Outlined.TextFields
    ExperiencePack.DAYLIGHT -> Icons.Outlined.WbTwilight
    ExperiencePack.OLED -> Icons.Rounded.Circle
    ExperiencePack.EDITORIAL -> Icons.Outlined.Newspaper
    ExperiencePack.CINEMA -> Icons.Outlined.Movie
    ExperiencePack.STUDIO -> Icons.Outlined.Tune
    ExperiencePack.LIQUID -> Icons.Outlined.WaterDrop
    ExperiencePack.SOFT -> Icons.Outlined.Cloud
    ExperiencePack.AURORA -> Icons.Outlined.AutoAwesome
    ExperiencePack.BLUSH -> Icons.Outlined.FavoriteBorder
    ExperiencePack.LAVENDER -> Icons.Outlined.Air
    ExperiencePack.COAST -> Icons.Outlined.Waves
    ExperiencePack.NORDIC -> Icons.Outlined.AcUnit
    ExperiencePack.CHROME -> Icons.Outlined.Hexagon
    ExperiencePack.STAGE -> Icons.Outlined.Mic
    ExperiencePack.DOT_PACK -> Icons.Outlined.Grid4x4
    ExperiencePack.BRUTAL_PACK -> Icons.Outlined.ContentCopy
}

@Composable
private fun SheetTile(title: String, value: String, modifier: Modifier, onClick: () -> Unit, preview: @Composable () -> Unit) {
    val tokens = LocalVeloraTokens.current
    val shape = RoundedCornerShape(18.dp)
    Column(modifier.clickable(onClick = onClick).semantics(mergeDescendants = true) {}) {
        Box(Modifier.fillMaxWidth().height(150.dp).clip(shape).background(tokens.cardFill).border(0.5.dp, tokens.cardStroke, shape)) { preview() }
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 6.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
}

/** iOS ThemePreview: a header card with an accent pill over three accent rows with text lines. */
private fun DrawScope.themeSketch(canvas: Color, card: Color, accent: Color, ink: Color) {
    drawRect(canvas)
    val w = size.width; val h = size.height
    drawRoundRect(card, Offset(w * 0.08f, 0f), Size(w * 0.84f, h * 0.3f), CornerRadius(w * 0.06f))
    drawRoundRect(accent, Offset(w * 0.16f, h * 0.12f), Size(w * 0.3f, h * 0.08f), CornerRadius(h * 0.04f))
    repeat(3) { i ->
        val y = h * (0.4f + i * 0.2f)
        drawRoundRect(accent.copy(alpha = 0.55f + 0.15f * i), Offset(w * 0.08f, y), Size(h * 0.15f, h * 0.15f), CornerRadius(w * 0.03f))
        drawRoundRect(ink.copy(alpha = 0.35f), Offset(w * 0.08f + h * 0.2f, y + h * 0.025f), Size(w * 0.4f, h * 0.03f), CornerRadius(h * 0.015f))
        drawRoundRect(ink.copy(alpha = 0.18f), Offset(w * 0.08f + h * 0.2f, y + h * 0.085f), Size(w * 0.25f, h * 0.03f), CornerRadius(h * 0.015f))
    }
}
