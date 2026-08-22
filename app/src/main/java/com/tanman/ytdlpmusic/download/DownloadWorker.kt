package com.tanman.ytdlpmusic.download

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.documentfile.provider.DocumentFile
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ForegroundInfo
import androidx.work.ListenableWorker.Result
import androidx.work.WorkerParameters
import com.tanman.ytdlpmusic.auth.AuthRepository
import com.tanman.ytdlpmusic.auth.EncryptedPrefsAuthStorage
import com.tanman.ytdlpmusic.auth.WebViewCookieProvider
import com.tanman.ytdlpmusic.library.LibraryDatabase
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class DownloadWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val videoId = inputData.getString(KEY_VIDEO_ID) ?: return@withContext Result.failure()
        val playlistId = inputData.getString(KEY_PLAYLIST_ID) ?: return@withContext Result.failure()

        setForegroundSafely()

        val db = LibraryDatabase.getInstance(applicationContext)
        if (db.downloadedTrackDao().isDownloaded(videoId, playlistId)) {
            return@withContext Result.success()
        }

        val track = db.libraryDao().getTrack(playlistId, videoId)
            ?: return@withContext Result.failure(failureData("track not found in library cache"))
        val playlist = db.libraryDao().getPlaylist(playlistId)
        val folderName = sanitizeFolderName(
            playlist?.title ?: if (playlistId == "LM") "Liked Songs" else playlistId
        )

        val authRepository = AuthRepository(EncryptedPrefsAuthStorage(applicationContext), WebViewCookieProvider())
        val cookieString = authRepository.getCookieString()
            ?: return@withContext Result.failure(failureData("not signed in"))

        val settings = DownloadSettings(applicationContext)
        val folderUriString = settings.getOutputFolderUri()
            ?: return@withContext Result.failure(failureData("no output folder selected"))

        val workDir = File(applicationContext.filesDir, "downloads/tmp").apply { mkdirs() }
        val cookieFile = File(workDir, "$videoId.cookies.txt")
        val outputTemplate = File(workDir, "$videoId.%(ext)s").absolutePath

        try {
            CookieFileWriter.write(cookieString, cookieFile)

            val request = DownloadRequestBuilder.build(
                videoUrl = "https://music.youtube.com/watch?v=$videoId",
                cookiesFilePath = cookieFile.absolutePath,
                outputPathTemplate = outputTemplate,
                audioFormat = AudioFormat.MP3
            )
            val response = YoutubeDL.getInstance().execute(request, videoId)
            if (response.exitCode != 0) {
                throw IllegalStateException("yt-dlp exited with code ${response.exitCode}: ${response.err}")
            }

            val downloadedFile = workDir.listFiles { f -> f.name == "$videoId.mp3" }?.firstOrNull()
                ?: run {
                    cookieFile.delete()
                    return@withContext retryOrFail(null, "yt-dlp did not produce an mp3 file")
                }

            Id3v2Tagger.tag(downloadedFile, track.title, track.artist, track.album)

            val copied = copyToDestination(folderUriString, folderName, downloadedFile)
            if (!copied) {
                return@withContext retryOrFail(downloadedFile, "failed to copy to output folder", cookieFile)
            }

            db.downloadedTrackDao().markDownloaded(
                DownloadedTrackEntity(videoId, playlistId, System.currentTimeMillis())
            )

            downloadedFile.delete()
            cookieFile.delete()

            Result.success()
        } catch (e: Exception) {
            cookieFile.delete()
            if (runAttemptCount < MAX_ATTEMPTS - 1) {
                Result.retry()
            } else {
                Result.failure(failureData(e.message ?: "download failed"))
            }
        }
    }

    private fun retryOrFail(fileToDeleteOnFailure: File?, failureReason: String, cookieFileToDeleteOnFailure: File? = null): Result {
        return if (runAttemptCount < MAX_ATTEMPTS - 1) {
            Result.retry()
        } else {
            fileToDeleteOnFailure?.delete()
            cookieFileToDeleteOnFailure?.delete()
            Result.failure(failureData(failureReason))
        }
    }

    private fun copyToDestination(folderUriString: String, folderName: String, sourceFile: File): Boolean {
        val rootTree = DocumentFile.fromTreeUri(applicationContext, Uri.parse(folderUriString)) ?: return false
        val targetDir = rootTree.findFile(folderName)?.takeIf { it.isDirectory }
            ?: rootTree.createDirectory(folderName)
            ?: return false
        targetDir.findFile(sourceFile.name)?.delete()
        val destDoc = targetDir.createFile("audio/mpeg", sourceFile.name) ?: return false
        val opened = applicationContext.contentResolver.openOutputStream(destDoc.uri)?.use { out ->
            sourceFile.inputStream().use { input -> input.copyTo(out) }
            true
        } ?: false
        return opened
    }

    private fun sanitizeFolderName(name: String): String =
        name.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim().ifEmpty { "Downloads" }

    private fun failureData(reason: String) = Data.Builder().putString(KEY_FAILURE_REASON, reason).build()

    private suspend fun setForegroundSafely() {
        try {
            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                manager.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "Downloads", NotificationManager.IMPORTANCE_LOW)
                )
            }
            val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
                .setContentTitle("Downloading music")
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setOngoing(true)
                .build()
            setForeground(ForegroundInfo(NOTIFICATION_ID, notification))
        } catch (e: Exception) {
            Log.w(TAG, "Failed to start foreground notification for download", e)
        }
    }

    companion object {
        const val KEY_VIDEO_ID = "video_id"
        const val KEY_PLAYLIST_ID = "playlist_id"
        const val KEY_FAILURE_REASON = "failure_reason"
        const val WORK_TAG = "download"
        private const val CHANNEL_ID = "downloads"
        private const val NOTIFICATION_ID = 4201
        private const val MAX_ATTEMPTS = 3
        private const val TAG = "DownloadWorker"
    }
}
