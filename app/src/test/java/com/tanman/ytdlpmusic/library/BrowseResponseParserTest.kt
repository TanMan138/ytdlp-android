package com.tanman.ytdlpmusic.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrowseResponseParserTest {
    private fun loadFixture(name: String): String {
        return javaClass.classLoader!!.getResourceAsStream(name)!!.bufferedReader().readText()
    }

    @Test
    fun parsePlaylists_extractsIdTitleThumbnailAndCount() {
        val json = loadFixture("library_playlists_response.json")

        val playlists = BrowseResponseParser.parsePlaylists(json)

        assertEquals(1, playlists.size)
        val playlist = playlists[0]
        assertEquals("PLtest123", playlist.id)
        assertEquals("My Road Trip Mix", playlist.title)
        assertEquals("https://example.com/thumb2.jpg", playlist.thumbnailUrl)
        assertEquals(42, playlist.trackCount)
    }

    @Test
    fun parseTracks_extractsVideoIdTitleArtistDurationThumbnail() {
        val json = loadFixture("playlist_tracks_response.json")

        val tracks = BrowseResponseParser.parseTracks(json)

        assertEquals(1, tracks.size)
        val track = tracks[0]
        assertEquals("abc123XYZ", track.videoId)
        assertEquals("Great Song Title", track.title)
        assertEquals("Cool Artist", track.artist)
        assertEquals(225000L, track.durationMs)
        assertEquals("https://example.com/track_thumb.jpg", track.thumbnailUrl)
    }

    @Test
    fun parsePlaylists_throwsLibraryParseException_whenNoRecognizableShape() {
        assertThrows(LibraryParseException::class.java) {
            BrowseResponseParser.parsePlaylists("""{"unexpected": "shape"}""")
        }
    }

    @Test
    fun parseTracks_throwsLibraryParseException_whenNoRecognizableShape() {
        assertThrows(LibraryParseException::class.java) {
            BrowseResponseParser.parseTracks("""{"unexpected": "shape"}""")
        }
    }

    @Test
    fun findContinuationToken_returnsNull_whenNoContinuationPresent() {
        val json = loadFixture("playlist_tracks_response.json")
        assertNull(BrowseResponseParser.findContinuationToken(json))
    }

    @Test
    fun findContinuationToken_returnsLegacyToken_whenOnlyLegacyShapePresent() {
        val json = loadFixture("playlist_tracks_legacy_continuation_response.json")
        assertEquals("LEGACY_TOKEN_123", BrowseResponseParser.findContinuationToken(json))
    }
}
