package com.tanman.ytdlpmusic.library

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.Executor
import java.util.concurrent.Executors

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

    private lateinit var db: LibraryDatabase

    @After
    fun tearDown() {
        composeRule.waitForIdle()
        db.close()
    }

    @Test
    fun libraryHomeScreen_showsPlaylistTitles_afterRefresh(): Unit = runBlocking {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LibraryDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Executors.newSingleThreadExecutor())
            .setTransactionExecutor(Executor { it.run() })
            .build()
        val apiClient = FixedYTMusicApiClient(listOf(LibraryPlaylist("PL1", "Road Trip Mix", null, 10)))
        val repository = LibraryRepository(db.libraryDao(), apiClient)

        composeRule.setContent { LibraryHomeScreen(repository = repository, onPlaylistClick = {}) }
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("Road Trip Mix").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Road Trip Mix").assertExists()
    }

    @Test
    fun libraryHomeScreen_clickingPlaylist_invokesCallbackWithId(): Unit = runBlocking {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LibraryDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Executors.newSingleThreadExecutor())
            .setTransactionExecutor(Executor { it.run() })
            .build()
        val apiClient = FixedYTMusicApiClient(listOf(LibraryPlaylist("PL1", "Road Trip Mix", null, 10)))
        val repository = LibraryRepository(db.libraryDao(), apiClient)

        var clickedId: String? = null
        composeRule.setContent { LibraryHomeScreen(repository = repository, onPlaylistClick = { clickedId = it }) }
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("Road Trip Mix").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Road Trip Mix").performClick()

        assertEquals("PL1", clickedId)
    }

    @Test
    fun libraryHomeScreen_clickingLikedSongs_invokesCallbackWithLm(): Unit = runBlocking {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LibraryDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Executors.newSingleThreadExecutor())
            .setTransactionExecutor(Executor { it.run() })
            .build()
        val apiClient = FixedYTMusicApiClient(emptyList())
        val repository = LibraryRepository(db.libraryDao(), apiClient)

        var clickedId: String? = null
        composeRule.setContent { LibraryHomeScreen(repository = repository, onPlaylistClick = { clickedId = it }) }
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("Liked Songs").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Liked Songs").performClick()

        assertEquals("LM", clickedId)
    }
}
