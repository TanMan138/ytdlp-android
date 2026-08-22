package com.tanman.ytdlpmusic.download

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DownloadSettingsTest {
    private fun newSettings() = DownloadSettings(ApplicationProvider.getApplicationContext())

    @Test
    fun getOutputFolderUri_defaultsToNull() {
        assertNull(newSettings().getOutputFolderUri())
    }

    @Test
    fun setOutputFolderUri_persistsValue() {
        val settings = newSettings()
        settings.setOutputFolderUri("content://tree/abc")
        assertEquals("content://tree/abc", settings.getOutputFolderUri())
    }

    @Test
    fun getConcurrency_defaultsToDefaultConcurrency() {
        assertEquals(DownloadSettings.DEFAULT_CONCURRENCY, newSettings().getConcurrency())
    }

    @Test
    fun setConcurrency_persistsValue() {
        val settings = newSettings()
        settings.setConcurrency(4)
        assertEquals(4, settings.getConcurrency())
    }

    @Test
    fun setConcurrency_rejectsValueBelowMinimum() {
        assertThrows(IllegalArgumentException::class.java) {
            newSettings().setConcurrency(DownloadSettings.MIN_CONCURRENCY - 1)
        }
    }

    @Test
    fun setConcurrency_rejectsValueAboveMaximum() {
        assertThrows(IllegalArgumentException::class.java) {
            newSettings().setConcurrency(DownloadSettings.MAX_CONCURRENCY + 1)
        }
    }
}
