package com.tanman.ytdlpmusic.download

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DownloadEnqueuerTest {
    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, Configuration.Builder().build())
    }

    @Test
    fun enqueue_createsUniqueWorkPerVideoId() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        DownloadEnqueuer.enqueue(context, "PL1", listOf("v1", "v2"))

        val workManager = WorkManager.getInstance(context)
        val infos1 = workManager.getWorkInfosForUniqueWork(DownloadEnqueuer.uniqueWorkName("PL1", "v1")).get()
        val infos2 = workManager.getWorkInfosForUniqueWork(DownloadEnqueuer.uniqueWorkName("PL1", "v2")).get()

        assertEquals(1, infos1.size)
        assertEquals(1, infos2.size)
        assertTrue(infos1[0].tags.contains(DownloadWorker.WORK_TAG))
        assertTrue(infos2[0].tags.contains(DownloadWorker.WORK_TAG))
    }
}
