package com.tanman.ytdlpmusic.library

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {
    @Query("SELECT * FROM playlists")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM tracks WHERE playlistId = :playlistId")
    fun observeTracks(playlistId: String): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE playlistId = :playlistId AND videoId = :videoId")
    suspend fun getTrack(playlistId: String, videoId: String): TrackEntity?

    @Query("SELECT * FROM playlists WHERE id = :playlistId")
    suspend fun getPlaylist(playlistId: String): PlaylistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylists(playlists: List<PlaylistEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracks(tracks: List<TrackEntity>)

    @Query("DELETE FROM playlists")
    suspend fun clearPlaylists()

    @Query("DELETE FROM tracks WHERE playlistId = :playlistId")
    suspend fun clearTracks(playlistId: String)

    @Transaction
    suspend fun replacePlaylists(playlists: List<PlaylistEntity>) {
        clearPlaylists()
        insertPlaylists(playlists)
    }

    @Transaction
    suspend fun replaceTracks(playlistId: String, tracks: List<TrackEntity>) {
        clearTracks(playlistId)
        insertTracks(tracks)
    }
}
