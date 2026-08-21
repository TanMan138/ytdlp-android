package com.tanman.ytdlpmusic.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn {
            items(playlists) { playlist ->
                Text(
                    text = playlist.title,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}
