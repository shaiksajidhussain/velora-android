package com.music.bitchord.ui.velora

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Lock Screen Studio (iOS: LockScreenModels.swift; same JSON on both platforms). Android draws the
// media notification and the lock-screen media card itself; an app hands it artwork through the
// MediaSession metadata. Every look here is a composed *picture* in that artwork slot: the system
// keeps its own layout, Material You colours and controls. Independent of the player layout.

@Serializable
enum class LockScreenStyle(val title: String, val summary: String) {
    @SerialName("originalArtwork") ORIGINAL_ARTWORK("Original Artwork", "The cover exactly as the release has it."),
    @SerialName("fullScreen") FULL_SCREEN("Full Screen", "The cover edge to edge, fading at the foot into a blur of itself."),
    @SerialName("cinematic") CINEMATIC("Cinematic", "A widescreen band of the cover between black bars, with a soft vignette."),
    @SerialName("pureOLED") PURE_OLED("Pure OLED", "The cover floating on true black: the darkest look, kind to OLED screens."),
    @SerialName("vinyl") VINYL("Vinyl", "The cover as the label of a black record."),
    @SerialName("gradient") GRADIENT("Gradient", "The cover on a gradient made from its own two strongest colours."),
    @SerialName("artworkAdaptive") ARTWORK_ADAPTIVE("Artwork Adaptive", "The cover on a blurred wash of itself, so the edges match."),
    @SerialName("minimal") MINIMAL("Minimal", "A small cover on a quiet, muted field of its colour.");

    /** The stored name, the same as iOS's raw value (and the @SerialName). */
    val raw: String get() = when (this) {
        ORIGINAL_ARTWORK -> "originalArtwork"; FULL_SCREEN -> "fullScreen"; CINEMATIC -> "cinematic"; PURE_OLED -> "pureOLED"; VINYL -> "vinyl"
        GRADIENT -> "gradient"; ARTWORK_ADAPTIVE -> "artworkAdaptive"; MINIMAL -> "minimal"
    }

    companion object {
        val default = ORIGINAL_ARTWORK
        fun stored(raw: String?) = entries.firstOrNull { it.raw == raw } ?: default
    }
}

@Serializable
data class LockScreenOptions(
    val style: LockScreenStyle = LockScreenStyle.default,
    /** Animated covers: iOS only (Android's media session has no animated artwork). Kept so packs travel. */
    val animated: Boolean = true,
) {
    fun sanitised() = this

    /** Whether the artwork is composed at all: Battery Saver keeps the plain cover, so nothing renders. */
    fun composes(powerSave: Boolean) = style != LockScreenStyle.ORIGINAL_ARTWORK && !powerSave

    /** The style the media session should draw now, or null for the plain cover. */
    fun activeStyle(powerSave: Boolean): LockScreenStyle? = if (composes(powerSave)) style else null
}
