package com.tanman.ytdlpmusic.download

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.tanman.ytdlpmusic.library.LibraryDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.Executor

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DownloadedTrackDaoTest {
    private lateinit var db: LibraryDatabase

    private fun buildDb(): LibraryDatabase {
        return Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LibraryDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Executor { it.run() })
            .setTransactionExecutor(Executor { it.run() })
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun isDownloaded_returnsFalse_beforeMarking_andTrue_after() = runBlocking {
        db = buildDb()
        val dao = db.downloadedTrackDao()

        assertFalse(dao.isDownloaded("v1", "PL1"))

        dao.markDownloaded(DownloadedTrackEntity("v1", "PL1", 1000L))

        assertTrue(dao.isDownloaded("v1", "PL1"))
    }

    @Test
    fun isDownloaded_isScopedToPlaylist_sameTrackDifferentPlaylist() = runBlocking {
        db = buildDb()
        val dao = db.downloadedTrackDao()

        dao.markDownloaded(DownloadedTrackEntity("v1", "PL1", 1000L))

        assertTrue(dao.isDownloaded("v1", "PL1"))
        assertFalse(dao.isDownloaded("v1", "PL2"))
    }

    @Test
    fun observeDownloaded_emitsMarkedEntitiesForPlaylist() = runBlocking {
        db = buildDb()
        val dao = db.downloadedTrackDao()

        dao.markDownloaded(DownloadedTrackEntity("v1", "PL1", 1000L))

        val results = dao.observeDownloaded("PL1").first()
        assertEquals(1, results.size)
        assertEquals("v1", results[0].videoId)
    }
}
