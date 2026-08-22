package com.tanman.ytdlpmusic

import android.app.Application
import androidx.work.Configuration
import com.tanman.ytdlpmusic.download.DownloadSettings
import java.util.concurrent.Executors

class YtdlpMusicApp : Application(), Configuration.Provider {
    override val workManagerConfiguration: Configuration
        get() {
            val concurrency = DownloadSettings(this).getConcurrency()
            return Configuration.Builder()
                .setExecutor(Executors.newFixedThreadPool(concurrency))
                .build()
        }
}
