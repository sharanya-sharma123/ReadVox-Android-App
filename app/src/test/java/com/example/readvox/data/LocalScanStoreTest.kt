package com.example.readvox.data

import com.example.readvox.model.ScanSourceType
import com.example.readvox.model.SyncStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class LocalScanStoreTest {

    @Test
    fun saveListOpenUpdateAndDeleteLocalScanWithMultiByteText() = runTest {
        val tempDir = Files.createTempDirectory("readvox_local_scans_test").toFile()
        try {
            val store = FileLocalScanStore(tempDir)
            val saved = store.saveScan(
                title = "Hindi Notes",
                sourceType = ScanSourceType.PDF_OCR,
                languageTag = "hi-IN",
                pageCount = 3,
                fullText = "नमस्ते दुनिया! ReadVox ऑफ़लाइन काम करता है।"
            ).getOrThrow()

            assertEquals(SyncStatus.LOCAL_ONLY, saved.syncStatus)
            assertEquals("hi-IN", saved.languageTag)
            assertEquals(3, saved.pageCount)

            val listState = store.scans.first() as DataState.Success
            assertEquals(1, listState.data.size)
            assertEquals("Hindi Notes", listState.data[0].title)

            val detail = store.getScanDetail(saved.id).getOrThrow()
            assertEquals("नमस्ते दुनिया! ReadVox ऑफ़लाइन काम करता है।", detail.fullText)

            val updated = store.updateScanText(
                scanId = saved.id,
                title = "Hindi Notes v2",
                fullText = "संशोधित पाठ"
            ).getOrThrow()
            assertEquals("Hindi Notes v2", updated.title)
            assertEquals("संशोधित पाठ", store.getScanDetail(saved.id).getOrThrow().fullText)

            val deleted = store.deleteScan(saved.id)
            assertTrue(deleted.isSuccess)
            val afterDelete = store.scans.first() as DataState.Success
            assertTrue(afterDelete.data.isEmpty())
            assertTrue(tempDir.listFiles().isNullOrEmpty())
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
