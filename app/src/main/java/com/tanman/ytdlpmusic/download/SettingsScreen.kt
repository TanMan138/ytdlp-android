package com.tanman.ytdlpmusic.download

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(settings: DownloadSettings) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var folderUri by remember { mutableStateOf(settings.getOutputFolderUri()) }
    var concurrency by remember { mutableStateOf(settings.getConcurrency()) }
    var updateStatus by remember { mutableStateOf("") }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            settings.setOutputFolderUri(uri.toString())
            folderUri = uri.toString()
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "Download folder: ${folderUri ?: "Not set"}")
        Button(onClick = { folderPickerLauncher.launch(null) }) {
            Text(text = "Choose folder")
        }

        Text(text = "Concurrent downloads: $concurrency (applies after restart)")
        Row {
            Button(
                onClick = {
                    val next = (concurrency - 1).coerceAtLeast(DownloadSettings.MIN_CONCURRENCY)
                    concurrency = next
                    settings.setConcurrency(next)
                }
            ) { Text(text = "-") }
            Button(
                onClick = {
                    val next = (concurrency + 1).coerceAtMost(DownloadSettings.MAX_CONCURRENCY)
                    concurrency = next
                    settings.setConcurrency(next)
                }
            ) { Text(text = "+") }
        }

        Button(
            onClick = {
                scope.launch(Dispatchers.IO) {
                    updateStatus = "Checking for updates..."
                    updateStatus = try {
                        YoutubeDL.getInstance().updateYoutubeDL(context, YoutubeDL.UpdateChannel.STABLE).toString()
                    } catch (e: YoutubeDLException) {
                        "Update failed: ${e.message}"
                    }
                }
            }
        ) { Text(text = "Update yt-dlp") }
        Text(text = updateStatus)
    }
}
