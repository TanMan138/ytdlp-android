package com.tanman.ytdlpmusic.library

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class LibraryRepository(
    private val dao: LibraryDao,
    private val apiClient: YTMusicApiClient
) {
    fun observePlaylists(): Flow<List<PlaylistEntity>> = dao.observePlaylists()

    fun observeTracks(playlistId: String): Flow<List<TrackEntity>> = dao.observeTracks(playlistId)

    suspend fun refreshPlaylists() {
        val fetched = withContext(Dispatchers.IO) { apiClient.fetchLibraryPlaylists() }
        val playlists = fetched.map {
            PlaylistEntity(id = it.id, title = it.title, thumbnailUrl = it.thumbnailUrl, trackCount = it.trackCount)
        }
        dao.replacePlaylists(playlists)
    }

    suspend fun refreshTracks(playlistId: String) {
        val fetched = withContext(Dispatchers.IO) { apiClient.fetchPlaylistTracks(playlistId) }
        val tracks = fetched.map {
            TrackEntity(
                playlistId = playlistId,
                videoId = it.videoId,
                title = it.title,
                artist = it.artist,
                album = it.album,
                durationMs = it.durationMs,
                thumbnailUrl = it.thumbnailUrl
            )
        }
        dao.replaceTracks(playlistId, tracks)
    }
}
