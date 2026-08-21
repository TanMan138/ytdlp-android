package com.tanman.ytdlpmusic.auth

object LoginCookieExtractor {
    fun tryExtract(provider: CookieProvider, url: String = "https://music.youtube.com"): String? {
        val cookie = provider.getCookie(url) ?: return null
        return if (CookieValidator.isValid(cookie)) cookie else null
    }
}
