package com.tanman.ytdlpmusic.library

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakeHttpTransport(private val responses: Map<String, String>) : HttpTransport {
    val requestedBodies = mutableListOf<String>()
    override fun post(url: String, headers: Map<String, String>, jsonBody: String): String {
        requestedBodies.add(jsonBody)
        val key = if (jsonBody.contains("\"continuation\"")) "continuation" else "initial"
        return responses[key] ?: error("No fake response for key $key")
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class YTMusicApiClientTest {
    private fun loadFixture(name: String): String {
        return javaClass.classLoader!!.getResourceAsStream(name)!!.bufferedReader().readText()
    }

    @Test
    fun fetchLibraryPlaylists_parsesSinglePageResponse() {
        val transport = FakeHttpTransport(mapOf("initial" to loadFixture("library_playlists_response.json")))
        val client = YTMusicApiClient(transport, "__Secure-3PAPISID=xyz789")

        val playlists = client.fetchLibraryPlaylists()

        assertEquals(1, playlists.size)
        assertEquals("PLtest123", playlists[0].id)
        assertEquals(1, transport.requestedBodies.size)
    }

    @Test
    fun fetchPlaylistTracks_stopsWhenNoContinuationToken() {
        val transport = FakeHttpTransport(mapOf("initial" to loadFixture("playlist_tracks_response.json")))
        val client = YTMusicApiClient(transport, "__Secure-3PAPISID=xyz789")

        val tracks = client.fetchPlaylistTracks("PLtest123")

        assertEquals(1, tracks.size)
        assertEquals(1, transport.requestedBodies.size)
    }

    @Test
    fun fetchPlaylistTracks_fetchesBothPages_usingLegacyContinuationShape() {
        val transport = FakeHttpTransport(
            mapOf(
                "initial" to loadFixture("playlist_tracks_page1_with_continuation_response.json"),
                "continuation" to loadFixture("playlist_tracks_continuation_page_response.json")
            )
        )
        val client = YTMusicApiClient(transport, "__Secure-3PAPISID=xyz789")

        val tracks = client.fetchPlaylistTracks("PLtest123")

        assertEquals(2, tracks.size)
        assertEquals(setOf("abc123XYZ", "page2VideoId"), tracks.map { it.videoId }.toSet())
        assertEquals(setOf("Great Song Title", "Second Page Song"), tracks.map { it.title }.toSet())
        assertEquals(2, transport.requestedBodies.size)
        assertEquals(false, transport.requestedBodies[0].contains("\"continuation\""))
        assertEquals(true, transport.requestedBodies[1].contains("\"continuation\""))
        assertEquals(false, transport.requestedBodies[1].contains("\"browseId\""))
    }

    @Test
    fun fetchPlaylistTracks_likedSongs_usesVllmBrowseId() {
        val transport = FakeHttpTransport(mapOf("initial" to loadFixture("playlist_tracks_response.json")))
        val client = YTMusicApiClient(transport, "__Secure-3PAPISID=xyz789")

        client.fetchPlaylistTracks("LM")

        assertEquals(true, transport.requestedBodies[0].contains("\"browseId\":\"VLLM\""))
    }

    @Test
    fun fetchPlaylistTracks_parsesTwoColumnLayout_usedByLikedSongs() {
        val transport = FakeHttpTransport(mapOf("initial" to loadFixture("playlist_tracks_two_column_response.json")))
        val client = YTMusicApiClient(transport, "__Secure-3PAPISID=xyz789")

        val tracks = client.fetchPlaylistTracks("LM")

        assertEquals(1, tracks.size)
        assertEquals("abc123XYZ", tracks[0].videoId)
        assertEquals("Great Song Title", tracks[0].title)
    }
}
