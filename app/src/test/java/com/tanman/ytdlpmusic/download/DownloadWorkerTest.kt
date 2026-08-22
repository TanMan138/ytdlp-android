package com.tanman.ytdlpmusic.download

import androidx.test.core.app.ApplicationProvider
import androidx.work.Data
import androidx.work.ListenableWorker.Result
import androidx.work.testing.TestListenableWorkerBuilder
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DownloadWorkerTest {
    @Test
    fun doWork_missingVideoId_returnsFailure() = runBlocking {
        val worker = TestListenableWorkerBuilder<DownloadWorker>(ApplicationProvider.getApplicationContext())
            .setInputData(Data.Builder().putString(DownloadWorker.KEY_PLAYLIST_ID, "PL1").build())
            .build()

        assertTrue(worker.doWork() is Result.Failure)
    }

    @Test
    fun doWork_missingPlaylistId_returnsFailure() = runBlocking {
        val worker = TestListenableWorkerBuilder<DownloadWorker>(ApplicationProvider.getApplicationContext())
            .setInputData(Data.Builder().putString(DownloadWorker.KEY_VIDEO_ID, "v1").build())
            .build()

        assertTrue(worker.doWork() is Result.Failure)
    }
}
