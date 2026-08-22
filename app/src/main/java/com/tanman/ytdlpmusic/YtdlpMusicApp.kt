package com.tanman.ytdlpmusic

import android.app.Application
import android.util.Log
import androidx.work.Configuration
import com.tanman.ytdlpmusic.download.DownloadSettings
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.Executors

class YtdlpMusicApp : Application(), Configuration.Provider {
    override val workManagerConfiguration: Configuration
        get() {
            val concurrency = DownloadSettings(this).getConcurrency()
            return Configuration.Builder()
                .setExecutor(Executors.newFixedThreadPool(concurrency))
                .build()
        }

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                YoutubeDL.getInstance().init(applicationContext)
                FFmpeg.getInstance().init(applicationContext)
            } catch (e: Exception) {
                Log.e("YtdlpMusicApp", "failed to initialize youtubedl-android", e)
            }
            File(applicationContext.filesDir, "downloads/tmp").listFiles()?.forEach { it.delete() }
        }
    }
}
