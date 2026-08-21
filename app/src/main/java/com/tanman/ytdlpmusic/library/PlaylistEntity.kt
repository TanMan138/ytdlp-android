package com.tanman.ytdlpmusic.library

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val title: String,
    val thumbnailUrl: String?,
    val trackCount: Int?
)
