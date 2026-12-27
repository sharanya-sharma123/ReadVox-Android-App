package com.example.readvox.data

import java.nio.charset.StandardCharsets

/**
 * Splits extracted text into UTF-8 byte-bounded chunks so every Firestore document
 * stays safely beneath Firestore's 1 MiB (1,048,576 byte) hard document limit,
 * including multi-byte scripts such as Hindi, Tamil, Telugu, Kannada, Malayalam, and Japanese.
 */
object TextChunker {
    const val MAX_CHUNK_BYTES = 700_000
    const val MAX_CHUNKS = 20
    const val MAX_PREVIEW_CHARS = 320
    const val MAX_PREVIEW_BYTES = 1_600
    const val MAX_TOTAL_BYTES = MAX_CHUNK_BYTES * MAX_CHUNKS

    data class TextChunk(
        val index: Int,
        val text: String,
        val byteLength: Int
    )

    fun utf8ByteLength(text: String): Int =
        text.toByteArray(StandardCharsets.UTF_8).size

    fun buildPreview(text: String): String {
        val normalized = text
            .trim()
            .replace(Regex("\\s+"), " ")
        if (normalized.isEmpty()) return ""

        val initial = normalized.take(MAX_PREVIEW_CHARS)
        return truncateToUtf8Bytes(initial, MAX_PREVIEW_BYTES)
    }

    fun chunk(text: String, maxChunkBytes: Int = MAX_CHUNK_BYTES): Result<List<TextChunk>> {
        if (maxChunkBytes <= 0) {
            return Result.failure(IllegalArgumentException("maxChunkBytes must be positive."))
        }
        val totalBytes = utf8ByteLength(text)
        if (totalBytes > maxChunkBytes * MAX_CHUNKS) {
            val limitMb = (maxChunkBytes * MAX_CHUNKS) / (1024 * 1024)
            return Result.failure(
                IllegalArgumentException(
                    "Extracted text is too large to sync (exceeds ${limitMb} MB limit)."
                )
            )
        }
        if (text.isEmpty()) {
            return Result.success(listOf(TextChunk(index = 0, text = "", byteLength = 0)))
        }

        val chunks = mutableListOf<TextChunk>()
        val builder = StringBuilder()
        var currentBytes = 0
        var i = 0

        while (i < text.length) {
            val codePoint = text.codePointAt(i)
            val charCount = Character.charCount(codePoint)
            val charBytes = utf8SizeOfCodePoint(codePoint)

            if (currentBytes + charBytes > maxChunkBytes && builder.isNotEmpty()) {
                chunks.add(
                    TextChunk(
                        index = chunks.size,
                        text = builder.toString(),
                        byteLength = currentBytes
                    )
                )
                builder.setLength(0)
                currentBytes = 0
            }

            builder.appendCodePoint(codePoint)
            currentBytes += charBytes
            i += charCount
        }

        if (builder.isNotEmpty()) {
            chunks.add(
                TextChunk(
                    index = chunks.size,
                    text = builder.toString(),
                    byteLength = currentBytes
                )
            )
        }

        return Result.success(chunks)
    }

    fun joinChunks(chunks: List<TextChunk>): String =
        chunks.sortedBy { it.index }.joinToString(separator = "") { it.text }

    internal fun truncateToUtf8Bytes(text: String, maxBytes: Int): String {
        if (maxBytes <= 0 || text.isEmpty()) return ""
        val builder = StringBuilder()
        var bytes = 0
        var i = 0
        while (i < text.length) {
            val codePoint = text.codePointAt(i)
            val charBytes = utf8SizeOfCodePoint(codePoint)
            if (bytes + charBytes > maxBytes) break
            builder.appendCodePoint(codePoint)
            bytes += charBytes
            i += Character.charCount(codePoint)
        }
        return builder.toString()
    }

    private fun utf8SizeOfCodePoint(codePoint: Int): Int = when {
        codePoint <= 0x7F -> 1
        codePoint <= 0x7FF -> 2
        codePoint <= 0xFFFF -> 3
        else -> 4
    }
}
