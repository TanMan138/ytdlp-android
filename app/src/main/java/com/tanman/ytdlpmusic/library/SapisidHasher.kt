package com.tanman.ytdlpmusic.library

import java.security.MessageDigest

object SapisidHasher {
    fun compute(sapisid: String, timestampSeconds: Long, origin: String): String {
        val input = "$timestampSeconds $sapisid $origin"
        val digest = MessageDigest.getInstance("SHA-1").digest(input.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }
        return "SAPISIDHASH ${timestampSeconds}_$hex"
    }

    fun extractSapisid(cookieString: String): String? {
        val cookies = cookieString.split(";").map { it.trim() }
        cookies.firstOrNull { it.startsWith("__Secure-3PAPISID=") }
            ?.let { return it.substringAfter("=") }
        return cookies.firstOrNull { it.startsWith("SAPISID=") }
            ?.substringAfter("=")
    }
}
