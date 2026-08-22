package com.tanman.ytdlpmusic.download

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CookieFileWriterTest {
    @Test
    fun write_producesNetscapeFormatLine_perCookie() {
        val outputFile = File.createTempFile("cookies_test", ".txt")
        outputFile.deleteOnExit()

        CookieFileWriter.write("SAPISID=abc123; HSID=def456", outputFile)

        val lines = outputFile.readLines().filter { it.isNotBlank() && !it.startsWith("#") }
        assertEquals(2, lines.size)

        val sapisidLine = lines.first { it.contains("SAPISID") }
        val fields = sapisidLine.split("\t")
        assertEquals(7, fields.size)
        assertEquals(".youtube.com", fields[0])
        assertEquals("TRUE", fields[1])
        assertEquals("/", fields[2])
        assertEquals("TRUE", fields[3])
        assertTrue(fields[4].toLong() > System.currentTimeMillis() / 1000)
        assertEquals("SAPISID", fields[5])
        assertEquals("abc123", fields[6])
    }

    @Test
    fun write_skipsBlankSegments() {
        val outputFile = File.createTempFile("cookies_test", ".txt")
        outputFile.deleteOnExit()

        CookieFileWriter.write("SAPISID=abc123;; HSID=def456", outputFile)

        val lines = outputFile.readLines().filter { it.isNotBlank() && !it.startsWith("#") }
        assertEquals(2, lines.size)
    }
}
