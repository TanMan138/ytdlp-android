package com.tanman.ytdlpmusic.library

data class LibraryPlaylist(
    val id: String,
    val title: String,
    val thumbnailUrl: String?,
    val trackCount: Int?
)

data class LibraryTrack(
    val videoId: String,
    val title: String,
    val artist: String,
    val album: String?,
    val durationMs: Long?,
    val thumbnailUrl: String?
)
