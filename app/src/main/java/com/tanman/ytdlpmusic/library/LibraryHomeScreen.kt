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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LibraryHomeScreen(repository: LibraryRepository, onPlaylistClick: (String) -> Unit) {
    val playlists by repository.observePlaylists().collectAsState(initial = emptyList())

    var refreshError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        refreshError = try {
            repository.refreshPlaylists()
            null
        } catch (e: Exception) {
            "Couldn't refresh: ${e.message}"
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        refreshError?.let { Text(text = it) }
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
