package com.tanman.ytdlpmusic.library

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.Executor

private class FixedYTMusicApiClient(private val playlists: List<LibraryPlaylist>) :
    YTMusicApiClient(FixedHttpTransport(), "cookie") {
    override fun fetchLibraryPlaylists(): List<LibraryPlaylist> = playlists
}

private class FixedHttpTransport : HttpTransport {
    override fun post(url: String, headers: Map<String, String>, jsonBody: String): String = "{}"
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LibraryHomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun libraryHomeScreen_showsPlaylistTitles_afterRefresh(): Unit = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LibraryDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Executor { it.run() })
            .setTransactionExecutor(Executor { it.run() })
            .build()
        val apiClient = FixedYTMusicApiClient(listOf(LibraryPlaylist("PL1", "Road Trip Mix", null, 10)))
        val repository = LibraryRepository(db.libraryDao(), apiClient)
        repository.refreshPlaylists()

        composeRule.setContent { LibraryHomeScreen(repository = repository, onPlaylistClick = {}) }

        composeRule.onNodeWithText("Road Trip Mix").assertExists()
    }
}
