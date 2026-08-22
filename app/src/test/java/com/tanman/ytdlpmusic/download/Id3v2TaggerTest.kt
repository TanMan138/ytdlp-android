package com.tanman.ytdlpmusic.download

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File

class Id3v2TaggerTest {

    private fun synchsafe(value: Int): ByteArray = byteArrayOf(
        ((value shr 21) and 0x7F).toByte(),
        ((value shr 14) and 0x7F).toByte(),
        ((value shr 7) and 0x7F).toByte(),
        (value and 0x7F).toByte()
    )

    private fun buildFrame(id: String, body: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(id.toByteArray(Charsets.US_ASCII))
        out.write(synchsafe(body.size))
        out.write(byteArrayOf(0x00, 0x00))
        out.write(body)
        return out.toByteArray()
    }

    private fun buildSyntheticMp3(frames: List<ByteArray>, audio: ByteArray): ByteArray {
        val frameBytesStream = ByteArrayOutputStream()
        frames.forEach { frameBytesStream.write(it) }
        val frameBytes = frameBytesStream.toByteArray()
        val header = byteArrayOf('I'.code.toByte(), 'D'.code.toByte(), '3'.code.toByte(), 0x03, 0x00, 0x00) +
            synchsafe(frameBytes.size)
        return header + frameBytes + audio
    }

    private fun latin1(bytes: ByteArray) = String(bytes, Charsets.ISO_8859_1)

    @Test
    fun tag_replacesTitleArtistAlbum_preservesApic() {
        val titleFrame = buildFrame("TIT2", byteArrayOf(0x00) + "Old Title".toByteArray(Charsets.ISO_8859_1))
        val apicFrame = buildFrame("APIC", byteArrayOf(0x01, 0x02, 0x03, 0x04))
        val audio = byteArrayOf(0x11, 0x22, 0x33, 0x44)
        val input = buildSyntheticMp3(listOf(titleFrame, apicFrame), audio)

        val file = File.createTempFile("tagger_test", ".mp3")
        file.writeBytes(input)

        Id3v2Tagger.tag(file, "New Title", "New Artist", "New Album")

        val output = file.readBytes()
        assertEquals("ID3", latin1(output.copyOfRange(0, 3)))
        assertTrue(latin1(output).contains("TIT2"))
        assertTrue(latin1(output).contains("New Title"))
        assertFalse(latin1(output).contains("Old Title"))
        assertTrue(latin1(output).contains("TPE1"))
        assertTrue(latin1(output).contains("New Artist"))
        assertTrue(latin1(output).contains("TALB"))
        assertTrue(latin1(output).contains("New Album"))
        assertTrue(latin1(output).contains("APIC"))
        val trailing = output.copyOfRange(output.size - audio.size, output.size)
        assertTrue(trailing.contentEquals(audio))

        file.delete()
    }

    @Test
    fun tag_noExistingTag_prependsFreshTag() {
        val audio = byteArrayOf(0x11, 0x22, 0x33)
        val file = File.createTempFile("tagger_test_notag", ".mp3")
        file.writeBytes(audio)

        Id3v2Tagger.tag(file, "Title", "Artist", null)

        val output = file.readBytes()
        assertEquals("ID3", latin1(output.copyOfRange(0, 3)))
        assertTrue(latin1(output).contains("Title"))
        assertTrue(latin1(output).contains("Artist"))
        assertFalse(latin1(output).contains("TALB"))

        file.delete()
    }

    @Test
    fun tag_unsynchronizedExistingTag_leavesFileUntouched() {
        val header = byteArrayOf('I'.code.toByte(), 'D'.code.toByte(), '3'.code.toByte(), 0x03, 0x00, 0x80.toByte()) +
            synchsafe(0)
        val original = header
        val file = File.createTempFile("tagger_test_unsync", ".mp3")
        file.writeBytes(original)

        Id3v2Tagger.tag(file, "Title", "Artist", "Album")

        assertTrue(file.readBytes().contentEquals(original))
        file.delete()
    }

    @Test
    fun tag_v23_malformedExtendedHeaderSize_leavesFileUntouched() {
        // v2.3 tag with extended header flag set but malformed size (high bit set -> negative when interpreted as signed big-endian)
        // This would cause pos to go negative without the fix, leading to uncaught exception
        val header = byteArrayOf('I'.code.toByte(), 'D'.code.toByte(), '3'.code.toByte(), 0x03, 0x00, 0x40.toByte()) +
            synchsafe(100)
        // Extended header size with high bit set (will decode to negative in bigEndianToInt)
        val malformedExtHeader = byteArrayOf(0x80.toByte(), 0x00, 0x00, 0x00) + ByteArray(96)
        val original = header + malformedExtHeader

        val file = File.createTempFile("tagger_test_bad_ext", ".mp3")
        file.writeBytes(original)

        Id3v2Tagger.tag(file, "Title", "Artist", "Album")

        assertTrue(file.readBytes().contentEquals(original))
        file.delete()
    }

    @Test
    fun tag_v24_withExtendedHeader_preservesFramesAfter() {
        // v2.4 tag with extended header to test version-specific extended-header size handling
        // In v2.4, extended header size includes the 4-byte size field itself
        val extHeaderSize = 8 // synchsafe(8): includes the 4-byte size field + 4 bytes of data
        val extHeaderData = byteArrayOf(0x01, 0x02, 0x03, 0x04)

        // Build APIC frame that comes after extended header
        val apicBody = byteArrayOf(0x01, 0x02, 0x03, 0x04)
        val apicFrame = buildFrame("APIC", apicBody)

        // Build the tag body: extended header size (synchsafe) + extended header data + APIC frame
        val tagBody = ByteArrayOutputStream()
        tagBody.write(synchsafe(extHeaderSize))
        tagBody.write(extHeaderData)
        tagBody.write(apicFrame)
        val tagBodyBytes = tagBody.toByteArray()

        // Build ID3v2.4.0 header with extended header flag
        val header = byteArrayOf('I'.code.toByte(), 'D'.code.toByte(), '3'.code.toByte(), 0x04, 0x00, 0x40.toByte()) +
            synchsafe(tagBodyBytes.size)

        val audio = byteArrayOf(0x11, 0x22, 0x33, 0x44)
        val input = header + tagBodyBytes + audio

        val file = File.createTempFile("tagger_test_v24_ext", ".mp3")
        file.writeBytes(input)

        Id3v2Tagger.tag(file, "New Title", "New Artist", "New Album")

        val output = file.readBytes()
        // Verify APIC frame was preserved (would be lost or corrupted without the fix)
        assertTrue(latin1(output).contains("APIC"))
        // Verify audio data is preserved
        val trailing = output.copyOfRange(output.size - audio.size, output.size)
        assertTrue(trailing.contentEquals(audio))

        file.delete()
    }
}
