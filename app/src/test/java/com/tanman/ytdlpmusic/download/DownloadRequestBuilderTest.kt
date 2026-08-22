package com.tanman.ytdlpmusic.download

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadRequestBuilderTest {
    @Test
    fun build_includesExtractAudioAndThumbnailAndCookiesAndOutput() {
        val request = DownloadRequestBuilder.build(
            videoUrl = "https://music.youtube.com/watch?v=abc123",
            cookiesFilePath = "/tmp/cookies.txt",
            outputPathTemplate = "/tmp/downloads/%(id)s.%(ext)s",
            audioFormat = AudioFormat.BEST_NATIVE
        )

        assertTrue(request.hasOption("-x"))
        assertTrue(request.hasOption("--embed-thumbnail"))
        assertEquals("/tmp/cookies.txt", request.getOption("--cookies"))
        assertEquals("/tmp/downloads/%(id)s.%(ext)s", request.getOption("-o"))
    }

    @Test
    fun build_bestNative_omitsAudioFormatOption() {
        val request = DownloadRequestBuilder.build(
            videoUrl = "https://music.youtube.com/watch?v=abc123",
            cookiesFilePath = "/tmp/cookies.txt",
            outputPathTemplate = "/tmp/downloads/%(id)s.%(ext)s",
            audioFormat = AudioFormat.BEST_NATIVE
        )

        assertFalse(request.hasOption("--audio-format"))
    }

    @Test
    fun build_mp3_setsAudioFormatOption() {
        val request = DownloadRequestBuilder.build(
            videoUrl = "https://music.youtube.com/watch?v=abc123",
            cookiesFilePath = "/tmp/cookies.txt",
            outputPathTemplate = "/tmp/downloads/%(id)s.%(ext)s",
            audioFormat = AudioFormat.MP3
        )

        assertEquals("mp3", request.getOption("--audio-format"))
    }

    @Test
    fun build_aac_setsAudioFormatOption() {
        val request = DownloadRequestBuilder.build(
            videoUrl = "https://music.youtube.com/watch?v=abc123",
            cookiesFilePath = "/tmp/cookies.txt",
            outputPathTemplate = "/tmp/downloads/%(id)s.%(ext)s",
            audioFormat = AudioFormat.AAC
        )

        assertEquals("aac", request.getOption("--audio-format"))
    }
}
