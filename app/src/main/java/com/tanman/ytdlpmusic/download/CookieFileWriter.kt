package com.tanman.ytdlpmusic.download

import java.io.File

object CookieFileWriter {
    private const val DOMAIN = ".youtube.com"
    private const val FAR_FUTURE_EXPIRY_SECONDS = 4102444800L // 2100-01-01T00:00:00Z

    fun write(cookieString: String, outputFile: File) {
        val lines = cookieString.split(";")
            .map { it.trim() }
            .filter { it.isNotEmpty() && it.contains("=") }
            .map { segment ->
                val name = segment.substringBefore("=")
                val value = segment.substringAfter("=")
                listOf(DOMAIN, "TRUE", "/", "TRUE", FAR_FUTURE_EXPIRY_SECONDS.toString(), name, value)
                    .joinToString("\t")
            }

        outputFile.writeText(
            buildString {
                appendLine("# Netscape HTTP Cookie File")
                lines.forEach { appendLine(it) }
            }
        )
    }
}
