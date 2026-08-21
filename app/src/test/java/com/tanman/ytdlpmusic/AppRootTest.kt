package com.tanman.ytdlpmusic

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppRootTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appRoot_displaysGreeting() {
        composeRule.setContent { AppRoot(fakeAuthenticatedRepository()) }
        composeRule.onNodeWithText("Signed in").assertExists()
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
