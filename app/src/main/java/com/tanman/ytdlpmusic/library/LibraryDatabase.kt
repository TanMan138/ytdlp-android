package com.tanman.ytdlpmusic.library

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.tanman.ytdlpmusic.download.DownloadedTrackDao
import com.tanman.ytdlpmusic.download.DownloadedTrackEntity

@Database(
    entities = [PlaylistEntity::class, TrackEntity::class, DownloadedTrackEntity::class],
    version = 2
)
abstract class LibraryDatabase : RoomDatabase() {
    abstract fun libraryDao(): LibraryDao
    abstract fun downloadedTrackDao(): DownloadedTrackDao

    companion object {
        @Volatile
        private var instance: LibraryDatabase? = null

        fun getInstance(context: Context): LibraryDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LibraryDatabase::class.java,
                    "library.db"
                ).build().also { instance = it }
            }
    }
}
