package com.tanman.ytdlpmusic.library

import androidx.room.Database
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
}
