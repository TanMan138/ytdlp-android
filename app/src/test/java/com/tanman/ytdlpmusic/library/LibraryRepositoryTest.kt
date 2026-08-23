package com.tanman.ytdlpmusic.library

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakeYTMusicApiClient : YTMusicApiClient(FakeHttpTransportForRepoTest(), "cookie") {
    override fun fetchLibraryPlaylists(): List<LibraryPlaylist> =
        listOf(LibraryPlaylist("PL1", "Test Playlist", null, 2))

    override fun fetchPlaylistTracks(playlistId: String): List<LibraryTrack> =
        listOf(LibraryTrack("v1", "Song One", "Artist One", null, 180000L, null))
}

private class FakeHttpTransportForRepoTest : HttpTransport {
    override fun post(url: String, headers: Map<String, String>, jsonBody: String): String = "{}"
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LibraryRepositoryTest {
    private lateinit var db: LibraryDatabase
    private lateinit var repository: LibraryRepository

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LibraryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LibraryRepository(db.libraryDao(), FakeYTMusicApiClient())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun refreshPlaylists_populatesObservablePlaylists() = runBlocking {
        repository.refreshPlaylists()

        val playlists = repository.observePlaylists().first()
        assertEquals(1, playlists.size)
        assertEquals("Test Playlist", playlists[0].title)
    }

    @Test
    fun refreshTracks_populatesObservableTracksForPlaylist() = runBlocking {
        repository.refreshTracks("PL1")

        val tracks = repository.observeTracks("PL1").first()
        assertEquals(1, tracks.size)
        assertEquals("Song One", tracks[0].title)
    }
}
