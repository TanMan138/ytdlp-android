package com.tanman.ytdlpmusic

import android.app.Application
import androidx.work.Configuration
import com.tanman.ytdlpmusic.download.DownloadSettings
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
        File(applicationContext.filesDir, "downloads/tmp").listFiles()?.forEach { it.delete() }
    }
}
