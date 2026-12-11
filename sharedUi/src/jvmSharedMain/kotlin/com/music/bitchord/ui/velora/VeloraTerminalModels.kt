package com.music.bitchord.ui.velora

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// The Terminal collection's vocabulary (iOS: TerminalKit.swift): Terminal Studio's options, the six
// looks, which layouts draw in which look, and the Retro Styles. Stored values match iOS.

@Serializable
enum class TerminalPhosphor(val title: String) {
    @SerialName("layout") LAYOUT("Layout's own"),
    @SerialName("green") GREEN("Green"),
    @SerialName("amber") AMBER("Amber"),
    @SerialName("cyan") CYAN("Cyan"),
    @SerialName("white") WHITE("White"),
    @SerialName("magenta") MAGENTA("Magenta"),
    @SerialName("custom") CUSTOM("Custom"),
}

@Serializable
enum class TerminalContrast(val title: String, /** How far secondary text fades into the screen. */ val fade: Double) {
    @SerialName("soft") SOFT("Soft", 0.34),
    @SerialName("standard") STANDARD("Standard", 0.22),
    @SerialName("maximum") MAXIMUM("Maximum", 0.0),
}

@Serializable
enum class TerminalDensity(val title: String, val rowHeight: Int, val rowsPerPage: Int) {
    @SerialName("roomy") ROOMY("Roomy", 56, 4),
    @SerialName("standard") STANDARD("Standard", 50, 5),
    @SerialName("dense") DENSE("Dense", 40, 7),
}

@Serializable
enum class TerminalBorder(val title: String) {
    @SerialName("automatic") AUTOMATIC("Layout's own"),
    @SerialName("single") SINGLE("Single"),
    @SerialName("double") DOUBLE("Double"),
    @SerialName("dashed") DASHED("Dashed"),
    @SerialName("none") NONE("None"),
}

@Serializable
enum class TerminalArtwork(val title: String) {
    @SerialName("hidden") HIDDEN("Hidden"),
    @SerialName("small") SMALL("Small"),
    @SerialName("large") LARGE("Large"),
}

@Serializable
data class TerminalOptions(
    val phosphor: TerminalPhosphor = TerminalPhosphor.LAYOUT,
    val customHex: String = "#C6FF4D",
    val contrast: TerminalContrast = TerminalContrast.STANDARD,
    val density: TerminalDensity = TerminalDensity.STANDARD,
    val border: TerminalBorder = TerminalBorder.AUTOMATIC,
    val artwork: TerminalArtwork = TerminalArtwork.SMALL,
    val scanlines: Boolean = false,
    /** The player, Library, mini player and tab bar take a terminal Home layout's look. */
    val matchesBars: Boolean = true,
)

/** The six terminal looks. A layout, player, Library or mini player each draws in one of them. */
enum class TerminalLook(val screen: Long, val ink: Long, val accent: Long, val border: TerminalBorder) {
    MATRIX(0x020A04, 0x3CFF7A, 0x3CFF7A, TerminalBorder.SINGLE),
    AMBER(0x140C00, 0xFFB000, 0xFFB000, TerminalBorder.DOUBLE),
    CYBER(0x040B13, 0xE6F7FF, 0x4DF3FF, TerminalBorder.SINGLE),
    UNIX(0x101010, 0xE4E4DC, 0x8CC8FF, TerminalBorder.NONE),
    RETRO(0xD9D5C7, 0x141414, 0x141414, TerminalBorder.SINGLE),
    DOS(0x0000A8, 0xF5F5F5, 0xFFFF55, TerminalBorder.DOUBLE),
}

val HomeStyle.terminalLook: TerminalLook?
    get() = when (this) {
        HomeStyle.MATRIX_TERMINAL -> TerminalLook.MATRIX
        HomeStyle.AMBER_CRT -> TerminalLook.AMBER
        HomeStyle.CYBER_TERMINAL -> TerminalLook.CYBER
        HomeStyle.UNIX_MINIMAL -> TerminalLook.UNIX
        HomeStyle.RETRO_SYSTEM -> TerminalLook.RETRO
        HomeStyle.DOS_CLASSIC -> TerminalLook.DOS
        else -> null
    }

val HomeStyle.isTerminal: Boolean get() = terminalLook != null

val PlayerStyle.terminalLook: TerminalLook?
    get() = when (this) {
        PlayerStyle.PROCESS_MONITOR -> TerminalLook.MATRIX
        PlayerStyle.SCOPE -> TerminalLook.AMBER
        PlayerStyle.MAN_PAGE -> TerminalLook.UNIX
        PlayerStyle.MEDIA_WINDOW -> TerminalLook.RETRO
        else -> null
    }

val PlayerStyle.isTerminal: Boolean get() = terminalLook != null

val LibraryAppearance.terminalLook: TerminalLook?
    get() = when (this) {
        LibraryAppearance.DIRECTORY_TREE -> TerminalLook.MATRIX
        LibraryAppearance.SORTABLE_TABLE -> TerminalLook.UNIX
        LibraryAppearance.DESKTOP_FOLDERS -> TerminalLook.RETRO
        else -> null
    }

val MiniPlayerStyle.terminalLook: TerminalLook?
    get() = when (this) {
        MiniPlayerStyle.PROMPT_LINE -> TerminalLook.MATRIX
        MiniPlayerStyle.SEGMENT_BAR -> TerminalLook.AMBER
        MiniPlayerStyle.STATUS_LINE -> TerminalLook.UNIX
        MiniPlayerStyle.TITLE_BAR -> TerminalLook.RETRO
        else -> null
    }

/** The mini player shape that goes with the look. */
val TerminalLook.miniStyle: MiniPlayerStyle
    get() = when (this) {
        TerminalLook.MATRIX -> MiniPlayerStyle.PROMPT_LINE
        TerminalLook.AMBER, TerminalLook.CYBER, TerminalLook.DOS -> MiniPlayerStyle.SEGMENT_BAR
        TerminalLook.UNIX -> MiniPlayerStyle.STATUS_LINE
        TerminalLook.RETRO -> MiniPlayerStyle.TITLE_BAR
    }

/** The Terminal collection as one-tap looks, beside the Experience Packs (iOS: RetroStyle). */
enum class RetroStyle(val home: HomeStyle, val player: PlayerStyle, val library: LibraryAppearance, val theme: ThemeId) {
    MATRIX(HomeStyle.MATRIX_TERMINAL, PlayerStyle.PROCESS_MONITOR, LibraryAppearance.DIRECTORY_TREE, ThemeId.TERMINAL_GREEN),
    AMBER(HomeStyle.AMBER_CRT, PlayerStyle.SCOPE, LibraryAppearance.DIRECTORY_TREE, ThemeId.TERMINAL_AMBER),
    CYBER(HomeStyle.CYBER_TERMINAL, PlayerStyle.PROCESS_MONITOR, LibraryAppearance.DIRECTORY_TREE, ThemeId.TERMINAL_CYAN),
    UNIX(HomeStyle.UNIX_MINIMAL, PlayerStyle.MAN_PAGE, LibraryAppearance.SORTABLE_TABLE, ThemeId.TERMINAL_PAPER),
    RETRO(HomeStyle.RETRO_SYSTEM, PlayerStyle.MEDIA_WINDOW, LibraryAppearance.DESKTOP_FOLDERS, ThemeId.TERMINAL_BEIGE),
    DOS(HomeStyle.DOS_CLASSIC, PlayerStyle.PROCESS_MONITOR, LibraryAppearance.DIRECTORY_TREE, ThemeId.TERMINAL_DOS);

    val title: String get() = home.title
}
