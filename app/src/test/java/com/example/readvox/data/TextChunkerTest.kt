package com.example.readvox.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextChunkerTest {

    @Test
    fun chunkEmptyTextReturnsSingleEmptyChunk() {
        val result = TextChunker.chunk("")
        assertTrue(result.isSuccess)
        val chunks = result.getOrThrow()
        assertEquals(1, chunks.size)
        assertEquals("", chunks[0].text)
        assertEquals(0, chunks[0].byteLength)
    }

    @Test
    fun chunkRespectsMaxUtf8ByteLimitAndRoundTripsAscii() {
        val source = "ReadVox OCR line. ".repeat(200)
        val maxBytes = 500
        val result = TextChunker.chunk(source, maxChunkBytes = maxBytes)
        assertTrue(result.isSuccess)
        val chunks = result.getOrThrow()
        assertTrue(chunks.size > 1)
        chunks.forEachIndexed { idx, chunk ->
            assertEquals(idx, chunk.index)
            assertTrue(chunk.byteLength <= maxBytes)
            assertEquals(TextChunker.utf8ByteLength(chunk.text), chunk.byteLength)
        }
        assertEquals(source, TextChunker.joinChunks(chunks.reversed()))
    }

    @Test
    fun chunkHandlesMultiByteIndicAndJapaneseAndEmojiWithoutCorruption() {
        val source = "नमस्ते दुनिया! 日本語テスト 📖✨ ".repeat(20)
        val maxBytes = 100
        val chunks = TextChunker.chunk(source, maxChunkBytes = maxBytes).getOrThrow()
        assertTrue(chunks.size > 1)
        chunks.forEach { chunk ->
            assertTrue("Chunk exceeded $maxBytes bytes: ${chunk.byteLength}", chunk.byteLength <= maxBytes)
            assertEquals(TextChunker.utf8ByteLength(chunk.text), chunk.byteLength)
        }
        assertEquals(source, TextChunker.joinChunks(chunks))
    }

    @Test
    fun chunkRejectsTextExceedingTotalLimit() {
        val tinyMax = 10
        val oversized = "a".repeat(tinyMax * TextChunker.MAX_CHUNKS + 1)
        val result = TextChunker.chunk(oversized, maxChunkBytes = tinyMax)
        assertTrue(result.isFailure)
    }

    @Test
    fun buildPreviewNormalizesWhitespaceAndCapsUtf8Bytes() {
        val source = "नमस्ते   \n\n  ReadVox   ".repeat(100)
        val preview = TextChunker.buildPreview(source)
        assertTrue(preview.length <= TextChunker.MAX_PREVIEW_CHARS)
        assertTrue(TextChunker.utf8ByteLength(preview) <= TextChunker.MAX_PREVIEW_BYTES)
        assertTrue(!preview.contains("\n"))
    }
}
