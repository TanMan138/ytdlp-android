package com.tanman.ytdlpmusic.download

import android.content.Context
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

object DownloadEnqueuer {
    fun enqueue(context: Context, playlistId: String, videoIds: List<String>) {
        val workManager = WorkManager.getInstance(context)
        for (videoId in videoIds) {
            val request = OneTimeWorkRequestBuilder<DownloadWorker>()
                .addTag(DownloadWorker.WORK_TAG)
                .setInputData(
                    Data.Builder()
                        .putString(DownloadWorker.KEY_VIDEO_ID, videoId)
                        .putString(DownloadWorker.KEY_PLAYLIST_ID, playlistId)
                        .build()
                )
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()
            workManager.enqueueUniqueWork(uniqueWorkName(playlistId, videoId), ExistingWorkPolicy.KEEP, request)
        }
    }

    fun uniqueWorkName(playlistId: String, videoId: String) = "download:$playlistId:$videoId"
}
