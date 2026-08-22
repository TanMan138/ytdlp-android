package com.tanman.ytdlpmusic.download

import androidx.room.Entity

@Entity(tableName = "downloaded_tracks", primaryKeys = ["videoId", "playlistId"])
data class DownloadedTrackEntity(
    val videoId: String,
    val playlistId: String,
    val downloadedAtMillis: Long
)
