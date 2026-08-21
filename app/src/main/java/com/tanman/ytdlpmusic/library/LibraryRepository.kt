package com.tanman.ytdlpmusic.library

import kotlinx.coroutines.flow.Flow

class LibraryRepository(
    private val dao: LibraryDao,
    private val apiClient: YTMusicApiClient
) {
    fun observePlaylists(): Flow<List<PlaylistEntity>> = dao.observePlaylists()

    fun observeTracks(playlistId: String): Flow<List<TrackEntity>> = dao.observeTracks(playlistId)

    suspend fun refreshPlaylists() {
        val playlists = apiClient.fetchLibraryPlaylists().map {
            PlaylistEntity(id = it.id, title = it.title, thumbnailUrl = it.thumbnailUrl, trackCount = it.trackCount)
        }
        dao.replacePlaylists(playlists)
    }

    suspend fun refreshTracks(playlistId: String) {
        val tracks = apiClient.fetchPlaylistTracks(playlistId).map {
            TrackEntity(
                playlistId = playlistId,
                videoId = it.videoId,
                title = it.title,
                artist = it.artist,
                durationMs = it.durationMs,
                thumbnailUrl = it.thumbnailUrl
            )
        }
        dao.replaceTracks(playlistId, tracks)
    }
}
