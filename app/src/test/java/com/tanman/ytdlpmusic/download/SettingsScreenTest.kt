package com.tanman.ytdlpmusic.download

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SettingsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun settingsScreen_incrementConcurrency_updatesDisplayAndPersists() {
        val settings = DownloadSettings(ApplicationProvider.getApplicationContext())

        composeRule.setContent { SettingsScreen(settings = settings) }

        composeRule.onNodeWithText("Concurrent downloads: ${DownloadSettings.DEFAULT_CONCURRENCY} (applies after restart)")
            .assertExists()
        composeRule.onNodeWithText("+").performClick()
        composeRule.onNodeWithText("Concurrent downloads: ${DownloadSettings.DEFAULT_CONCURRENCY + 1} (applies after restart)")
            .assertExists()

        val reloaded = DownloadSettings(ApplicationProvider.getApplicationContext())
        org.junit.Assert.assertEquals(DownloadSettings.DEFAULT_CONCURRENCY + 1, reloaded.getConcurrency())
    }

    @Test
    fun settingsScreen_decrementConcurrency_neverGoesBelowMinimum() {
        val settings = DownloadSettings(ApplicationProvider.getApplicationContext())
        settings.setConcurrency(DownloadSettings.MIN_CONCURRENCY)

        composeRule.setContent { SettingsScreen(settings = settings) }

        composeRule.onNodeWithText("-").performClick()
        composeRule.onNodeWithText("Concurrent downloads: ${DownloadSettings.MIN_CONCURRENCY} (applies after restart)")
            .assertExists()
    }
}
