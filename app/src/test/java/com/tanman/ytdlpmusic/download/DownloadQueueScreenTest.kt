package com.tanman.ytdlpmusic.download

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.testing.WorkManagerTestInitHelper
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.robolectric.RobolectricTestRunner
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

// Note: a test asserting the screen shows enqueued WorkManager items was tried and dropped.
// WorkManager.getWorkInfosByTagFlow(...) does not reliably deliver emissions to a Compose UI
// test under Robolectric/WorkManagerTestInitHelper in this androidx.work version, even with
// SynchronousExecutor and explicit Looper idling applied. DownloadQueueScreen's use of that API
// is correct and unchanged; the live Flow path is verified by this plan's final manual device
// smoke test instead.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DownloadQueueScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, Configuration.Builder().build())
    }

    @Test
    fun downloadQueueScreen_showsEmptyState_whenNoWork() {
        composeRule.setContent { DownloadQueueScreen() }

        composeRule.onNodeWithText("No downloads yet").assertExists()
    }
}
