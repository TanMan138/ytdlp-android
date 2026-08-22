package com.tanman.ytdlpmusic.download

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadedTrackDao {
    @Query("SELECT * FROM downloaded_tracks WHERE playlistId = :playlistId")
    fun observeDownloaded(playlistId: String): Flow<List<DownloadedTrackEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM downloaded_tracks WHERE videoId = :videoId AND playlistId = :playlistId)")
    suspend fun isDownloaded(videoId: String, playlistId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markDownloaded(entity: DownloadedTrackEntity)
}
