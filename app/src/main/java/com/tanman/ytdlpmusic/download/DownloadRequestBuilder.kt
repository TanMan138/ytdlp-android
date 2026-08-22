package com.tanman.ytdlpmusic.download

import com.yausername.youtubedl_android.YoutubeDLRequest

object DownloadRequestBuilder {
    fun build(
        videoUrl: String,
        cookiesFilePath: String,
        outputPathTemplate: String,
        audioFormat: AudioFormat
    ): YoutubeDLRequest {
        val request = YoutubeDLRequest(videoUrl)
        request.addOption("-x")
        request.addOption("--embed-thumbnail")
        request.addOption("--cookies", cookiesFilePath)
        request.addOption("-o", outputPathTemplate)

        when (audioFormat) {
            AudioFormat.MP3 -> request.addOption("--audio-format", "mp3")
            AudioFormat.AAC -> request.addOption("--audio-format", "aac")
            AudioFormat.BEST_NATIVE -> {} // no --audio-format: keep source codec, no re-encode
        }

        return request
    }
}
