package com.tanman.ytdlpmusic

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.tanman.ytdlpmusic.library.LibraryDatabase
import com.tanman.ytdlpmusic.library.LibraryPlaylist
import com.tanman.ytdlpmusic.library.LibraryRepository
import com.tanman.ytdlpmusic.library.YTMusicApiClient
import com.tanman.ytdlpmusic.library.HttpTransport
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.Executor
import java.util.concurrent.Executors

private class FixedApiClient(private val playlists: List<LibraryPlaylist>) :
    YTMusicApiClient(object : HttpTransport {
        override fun post(url: String, headers: Map<String, String>, jsonBody: String) = "{}"
    }, "cookie") {
    override fun fetchLibraryPlaylists(): List<LibraryPlaylist> = playlists
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppRootTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: LibraryDatabase

    @After
    fun tearDown() {
        composeRule.waitForIdle()
        db.close()
    }

    @Test
    fun appRoot_displaysLibraryNav_whenAuthenticated() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LibraryDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Executors.newSingleThreadExecutor())
            .setTransactionExecutor(Executor { it.run() })
            .build()

        composeRule.setContent {
            AppRoot(
                authRepository = fakeAuthenticatedRepository(),
                database = db,
                libraryRepositoryFactory = { LibraryRepository(db.libraryDao(), FixedApiClient(emptyList())) }
            )
        }

        composeRule.onNodeWithText("Library").assertExists()
        composeRule.onNodeWithText("Liked Songs").assertExists()
    }
}

private fun fakeAuthenticatedRepository(): com.tanman.ytdlpmusic.auth.AuthRepository {
    val storage = object : com.tanman.ytdlpmusic.auth.AuthStorage {
        private var data: com.tanman.ytdlpmusic.auth.AuthData? =
            com.tanman.ytdlpmusic.auth.AuthData("SAPISID=xyz789", 0L)
        override fun save(authData: com.tanman.ytdlpmusic.auth.AuthData) { data = authData }
        override fun load() = data
        override fun clear() { data = null }
    }
    val cookieProvider = object : com.tanman.ytdlpmusic.auth.CookieProvider {
        override fun getCookie(url: String): String? = null
        override fun clearCookies() {}
    }
    return com.tanman.ytdlpmusic.auth.AuthRepository(storage, cookieProvider)
}
