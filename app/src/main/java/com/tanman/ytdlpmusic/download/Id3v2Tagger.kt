package com.tanman.ytdlpmusic.download

import java.io.ByteArrayOutputStream
import java.io.File

object Id3v2Tagger {
    private val ID3_MAGIC = byteArrayOf('I'.code.toByte(), 'D'.code.toByte(), '3'.code.toByte())
    private val REPLACED_FRAME_IDS = setOf("TIT2", "TPE1", "TALB")

    fun tag(file: File, title: String, artist: String, album: String?) {
        val original = file.readBytes()
        val hasExistingTag = original.size >= 3 && original.copyOfRange(0, 3).contentEquals(ID3_MAGIC)

        val parsed = if (hasExistingTag) parseExistingTag(original) else null
        if (hasExistingTag && parsed == null) return // unsynchronised or malformed tag: don't risk corrupting it

        val keptFrames = parsed?.frames?.filter { it.id !in REPLACED_FRAME_IDS } ?: emptyList()
        val newFrames = buildList {
            add(Frame("TIT2", textFrameBody(title)))
            add(Frame("TPE1", textFrameBody(artist)))
            if (album != null) add(Frame("TALB", textFrameBody(album)))
            addAll(keptFrames)
        }

        val audioStart = parsed?.tagTotalSize ?: 0
        val audioData = original.copyOfRange(audioStart, original.size)
        file.writeBytes(buildTag(newFrames) + audioData)
    }

    private data class Frame(val id: String, val body: ByteArray)

    private class ParsedTag(val frames: List<Frame>, val tagTotalSize: Int)

    private fun textFrameBody(text: String): ByteArray {
        val encodingByte = byteArrayOf(0x03) // UTF-8
        return encodingByte + text.toByteArray(Charsets.UTF_8)
    }

    private fun parseExistingTag(data: ByteArray): ParsedTag? {
        if (data.size < 10) return null
        val majorVersion = data[3].toInt() and 0xFF
        val flags = data[5].toInt() and 0xFF
        val unsynchronized = (flags and 0x80) != 0
        if (unsynchronized) return null
        val hasExtendedHeader = (flags and 0x40) != 0
        val tagSize = synchsafeToInt(data, 6)
        val tagTotalSize = 10 + tagSize
        if (tagTotalSize > data.size) return null

        var pos = 10
        if (hasExtendedHeader) {
            if (pos + 4 > tagTotalSize) return null
            val extSize = if (majorVersion >= 4) synchsafeToInt(data, pos) else bigEndianToInt(data, pos)
            pos += if (majorVersion >= 4) extSize else 4 + extSize
            // Validate extSize and pos after extended header skip
            if (extSize < 0 || pos < 10 || pos > tagTotalSize) return null
        }

        val frames = mutableListOf<Frame>()
        while (pos + 10 <= tagTotalSize) {
            val idBytes = data.copyOfRange(pos, pos + 4)
            if (idBytes[0] == 0.toByte()) break // padding reached
            val id = String(idBytes, Charsets.US_ASCII)
            val frameSize = if (majorVersion >= 4) synchsafeToInt(data, pos + 4) else bigEndianToInt(data, pos + 4)
            val bodyStart = pos + 10
            val bodyEnd = bodyStart + frameSize
            if (frameSize < 0 || bodyEnd > tagTotalSize) break
            frames.add(Frame(id, data.copyOfRange(bodyStart, bodyEnd)))
            pos = bodyEnd
        }
        return ParsedTag(frames, tagTotalSize)
    }

    private fun synchsafeToInt(data: ByteArray, offset: Int): Int =
        ((data[offset].toInt() and 0x7F) shl 21) or
            ((data[offset + 1].toInt() and 0x7F) shl 14) or
            ((data[offset + 2].toInt() and 0x7F) shl 7) or
            (data[offset + 3].toInt() and 0x7F)

    private fun bigEndianToInt(data: ByteArray, offset: Int): Int =
        ((data[offset].toInt() and 0xFF) shl 24) or
            ((data[offset + 1].toInt() and 0xFF) shl 16) or
            ((data[offset + 2].toInt() and 0xFF) shl 8) or
            (data[offset + 3].toInt() and 0xFF)

    private fun intToSynchsafe(value: Int): ByteArray = byteArrayOf(
        ((value shr 21) and 0x7F).toByte(),
        ((value shr 14) and 0x7F).toByte(),
        ((value shr 7) and 0x7F).toByte(),
        (value and 0x7F).toByte()
    )

    private fun buildTag(frames: List<Frame>): ByteArray {
        val body = ByteArrayOutputStream()
        for (frame in frames) {
            body.write(frame.id.toByteArray(Charsets.US_ASCII))
            body.write(intToSynchsafe(frame.body.size))
            body.write(byteArrayOf(0x00, 0x00)) // frame flags
            body.write(frame.body)
        }
        val frameBytes = body.toByteArray()

        val header = ID3_MAGIC +
            byteArrayOf(0x04, 0x00) + // version 2.4.0
            byteArrayOf(0x00) + // tag flags: no unsynchronisation, no extended header
            intToSynchsafe(frameBytes.size)

        return header + frameBytes
    }
}
