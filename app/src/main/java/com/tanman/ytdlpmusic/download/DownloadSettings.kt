package com.tanman.ytdlpmusic.download

import android.content.Context
import android.content.SharedPreferences

class DownloadSettings(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_FILE_NAME, Context.MODE_PRIVATE)

    fun getOutputFolderUri(): String? = prefs.getString(KEY_FOLDER_URI, null)

    fun setOutputFolderUri(uri: String) {
        prefs.edit().putString(KEY_FOLDER_URI, uri).apply()
    }

    fun getConcurrency(): Int = prefs.getInt(KEY_CONCURRENCY, DEFAULT_CONCURRENCY)

    fun setConcurrency(value: Int) {
        require(value in MIN_CONCURRENCY..MAX_CONCURRENCY) {
            "concurrency must be between $MIN_CONCURRENCY and $MAX_CONCURRENCY"
        }
        prefs.edit().putInt(KEY_CONCURRENCY, value).apply()
    }

    companion object {
        const val MIN_CONCURRENCY = 1
        const val MAX_CONCURRENCY = 5
        const val DEFAULT_CONCURRENCY = 2
        private const val PREFS_FILE_NAME = "download_settings"
        private const val KEY_FOLDER_URI = "output_folder_uri"
        private const val KEY_CONCURRENCY = "concurrency"
    }
}
