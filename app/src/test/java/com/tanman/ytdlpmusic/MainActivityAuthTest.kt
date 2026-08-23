package com.tanman.ytdlpmusic

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.tanman.ytdlpmusic.auth.AuthData
import com.tanman.ytdlpmusic.auth.AuthRepository
import com.tanman.ytdlpmusic.auth.AuthStorage
import com.tanman.ytdlpmusic.auth.CookieProvider
import com.tanman.ytdlpmusic.library.HttpTransport
import com.tanman.ytdlpmusic.library.LibraryDatabase
import com.tanman.ytdlpmusic.library.LibraryPlaylist
import com.tanman.ytdlpmusic.library.LibraryRepository
import com.tanman.ytdlpmusic.library.YTMusicApiClient
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.Executor
import java.util.concurrent.Executors

private class FakeAuthStorage(initial: AuthData?) : AuthStorage {
    private var data: AuthData? = initial
    override fun save(authData: AuthData) { data = authData }
    override fun load(): AuthData? = data
    override fun clear() { data = null }
}

private class FakeCookieProvider : CookieProvider {
    override fun getCookie(url: String): String? = null
    override fun clearCookies() {}
}

private class AuthTestFixedApiClient(private val playlists: List<LibraryPlaylist>) :
    YTMusicApiClient(object : HttpTransport {
        override fun post(url: String, headers: Map<String, String>, jsonBody: String) = "{}"
    }, "cookie") {
    override fun fetchLibraryPlaylists(): List<LibraryPlaylist> = playlists
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MainActivityAuthTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: LibraryDatabase

    @After
    fun tearDown() {
        composeRule.waitForIdle()
        db.close()
    }

    private fun newDb() =
        Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LibraryDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Executors.newSingleThreadExecutor())
            .setTransactionExecutor(Executor { it.run() })
            .build()

    @Test
    fun appRoot_showsLibraryNav_whenAuthenticated() {
        val repo = AuthRepository(FakeAuthStorage(AuthData("SAPISID=xyz789", 0L)), FakeCookieProvider())
        db = newDb()

        composeRule.setContent {
            AppRoot(
                authRepository = repo,
                database = db,
                libraryRepositoryFactory = { LibraryRepository(db.libraryDao(), AuthTestFixedApiClient(emptyList())) }
            )
        }

        composeRule.onNodeWithText("Library").assertExists()
    }

    @Test
    fun appRoot_showsLoginPrompt_whenNotAuthenticated() {
        val repo = AuthRepository(FakeAuthStorage(null), FakeCookieProvider())
        db = newDb()

        composeRule.setContent { AppRoot(authRepository = repo, database = db) }

        composeRule.onNodeWithText("Ytdlp Music").assertExists()
    }
}
