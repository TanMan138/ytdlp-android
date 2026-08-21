package com.tanman.ytdlpmusic

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.tanman.ytdlpmusic.auth.AuthData
import com.tanman.ytdlpmusic.auth.AuthRepository
import com.tanman.ytdlpmusic.auth.AuthStorage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakeAuthStorage(initial: AuthData?) : AuthStorage {
    private var data: AuthData? = initial
    override fun save(authData: AuthData) { data = authData }
    override fun load(): AuthData? = data
    override fun clear() { data = null }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MainActivityAuthTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appRoot_showsSignedInState_whenAuthenticated() {
        val repo = AuthRepository(FakeAuthStorage(AuthData("SAPISID=xyz789", 0L)))
        composeRule.setContent { AppRoot(repo) }
        composeRule.onNodeWithText("Signed in").assertExists()
    }

    @Test
    fun appRoot_showsLoginPrompt_whenNotAuthenticated() {
        val repo = AuthRepository(FakeAuthStorage(null))
        composeRule.setContent { AppRoot(repo) }
        composeRule.onNodeWithText("Ytdlp Music").assertExists()
    }
}
