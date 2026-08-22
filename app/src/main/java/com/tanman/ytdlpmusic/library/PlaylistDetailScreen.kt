package com.tanman.ytdlpmusic.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
fun PlaylistDetailScreen(
    repository: LibraryRepository,
    playlistId: String,
    onSelectionConfirmed: (List<String>) -> Unit
) {
    val tracks by repository.observeTracks(playlistId).collectAsState(initial = emptyList())
    val selected = remember { mutableStateOf(setOf<String>()) }

    var refreshError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(playlistId) {
        refreshError = try {
            repository.refreshTracks(playlistId)
            null
        } catch (e: Exception) {
            "Couldn't refresh: ${e.message}"
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        refreshError?.let { Text(text = it) }
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(tracks) { track ->
                Row(
                    modifier = Modifier
                        .padding(8.dp)
                        .clickable {
                            selected.value = if (track.videoId in selected.value) {
                                selected.value - track.videoId
                            } else {
                                selected.value + track.videoId
                            }
                        }
                ) {
                    Checkbox(checked = track.videoId in selected.value, onCheckedChange = null)
                    Text(text = track.title)
                }
            }
        }
        Button(onClick = { onSelectionConfirmed(selected.value.toList()) }) {
            Text(text = "Download selected")
        }
    }
}
