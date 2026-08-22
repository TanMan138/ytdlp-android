package com.tanman.ytdlpmusic.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LibraryHomeScreen(repository: LibraryRepository, onPlaylistClick: (String) -> Unit) {
    val playlists by repository.observePlaylists().collectAsState(initial = emptyList())

    LaunchedEffect(Unit) { repository.refreshPlaylists() }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Liked Songs",
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onPlaylistClick("LM") }
                .padding(16.dp)
        )
        LazyColumn {
            items(playlists) { playlist ->
                Text(
                    text = playlist.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlaylistClick(playlist.id) }
                        .padding(16.dp)
                )
            }
        }
    }
}
