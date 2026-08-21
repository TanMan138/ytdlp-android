package com.tanman.ytdlpmusic.auth

import java.net.URI

object AllowedLoginHost {
    private val ALLOWED_HOST_SUFFIXES = listOf(
        "youtube.com",
        "google.com"
    )

    fun isAllowed(url: String): Boolean {
        val host = try {
            URI(url).host
        } catch (e: Exception) {
            null
        } ?: return false
        return ALLOWED_HOST_SUFFIXES.any { suffix ->
            host == suffix || host.endsWith(".$suffix")
        }
    }
}
