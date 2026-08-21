package com.tanman.ytdlpmusic.auth

object CookieValidator {
    private val AUTH_COOKIE_NAMES = listOf("SAPISID", "__Secure-3PAPISID")

    fun isValid(cookieString: String): Boolean {
        if (cookieString.isBlank()) return false
        val cookieNames = cookieString.split(";").map { it.substringBefore("=").trim() }
        return AUTH_COOKIE_NAMES.any { it in cookieNames }
    }
}
