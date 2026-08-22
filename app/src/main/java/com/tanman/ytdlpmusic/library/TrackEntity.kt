package com.tanman.ytdlpmusic.library

import androidx.room.Entity

@Entity(tableName = "tracks", primaryKeys = ["playlistId", "videoId"])
data class TrackEntity(
    val playlistId: String,
    val videoId: String,
    val title: String,
    val artist: String,
    val album: String?,
    val durationMs: Long?,
    val thumbnailUrl: String?
)
