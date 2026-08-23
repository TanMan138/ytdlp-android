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

private class FixedTracksApiClient(private val tracks: List<LibraryTrack>) :
    YTMusicApiClient(FixedTracksTransport(), "cookie") {
    override fun fetchPlaylistTracks(playlistId: String): List<LibraryTrack> = tracks
}

private class FixedTracksTransport : HttpTransport {
    override fun post(url: String, headers: Map<String, String>, jsonBody: String): String = "{}"
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PlaylistDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: LibraryDatabase

    @After
    fun tearDown() {
        composeRule.waitForIdle()
        db.close()
    }

    @Test
    fun playlistDetailScreen_selectingTrack_confirmsWithSelectedVideoIds(): Unit = runBlocking {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LibraryDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Executors.newSingleThreadExecutor())
            .setTransactionExecutor(Executor { it.run() })
            .build()
        val apiClient = FixedTracksApiClient(listOf(LibraryTrack("v1", "Song One", "Artist One", null, 180000L, null)))
        val repository = LibraryRepository(db.libraryDao(), apiClient)

        var confirmed: List<String>? = null
        composeRule.setContent {
            PlaylistDetailScreen(
                repository = repository,
                playlistId = "PL1",
                onSelectionConfirmed = { confirmed = it }
            )
        }
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("Song One").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Song One").assertExists()
        composeRule.onNodeWithText("Song One").performClick()
        composeRule.onNodeWithText("Download selected").performClick()

        assertEquals(listOf("v1"), confirmed)
    }
}
