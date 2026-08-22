package com.tanman.ytdlpmusic.download

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.work.WorkManager

@Composable
fun DownloadQueueScreen() {
    val context = LocalContext.current
    val workManager = remember(context) { WorkManager.getInstance(context) }
    val workInfos by workManager.getWorkInfosByTagFlow(DownloadWorker.WORK_TAG).collectAsState(initial = emptyList())

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (workInfos.isEmpty()) {
            Text(text = "No downloads yet")
        }
        LazyColumn {
            items(workInfos) { info ->
                Text(text = "${info.id}: ${info.state}", modifier = Modifier.padding(8.dp))
            }
        }
    }
}
