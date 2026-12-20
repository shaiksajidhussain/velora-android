package com.music.bitchord.data

import com.music.bitchord.data.model.Song
import kotlin.test.Test
import kotlin.test.assertEquals

class TopPicksRepeatTest {
    private fun song(id: String, title: String, artist: String, length: String?) =
        Song(videoId = id, title = title, artist = artist, thumbnailUrl = null, durationText = length)

    @Test
    fun anAlbumTrackAndItsVideoUploadAreOneSong() {
        val kept = TopPicks.withoutRepeats(listOf(
            song("a", "Adore You", "Harry Styles", "3:27"),
            song("b", "Adore You", "Harry Styles", "3:29"),
        ))
        assertEquals(listOf("a"), kept.map { it.videoId })
    }

    @Test
    fun artistsInAnyOrderStillMatch() {
        val kept = TopPicks.withoutRepeats(listOf(
            song("a", "Paro", "Aditya A, Nakash Aziz", "3:00"),
            song("b", "Paro", "Nakash Aziz, Aditya A", "3:01"),
        ))
        assertEquals(1, kept.size)
    }

    @Test
    fun aDifferentTitleOrLengthIsAnotherSong() {
        val kept = TopPicks.withoutRepeats(listOf(
            song("a", "Tu Mil Jaaye", "Arijit Singh", "3:00"),
            song("b", "Tu Mil Jaaye (From \"KING\")", "Arijit Singh", "3:00"),
            song("c", "Tu Mil Jaaye", "Arijit Singh", "5:30"),
        ))
        assertEquals(listOf("a", "b", "c"), kept.map { it.videoId })
    }
}
