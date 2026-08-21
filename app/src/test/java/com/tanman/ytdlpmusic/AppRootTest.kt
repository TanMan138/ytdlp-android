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
        composeRule.setContent { AppRoot() }
        composeRule.onNodeWithText("Ytdlp Music").assertExists()
    }
}
