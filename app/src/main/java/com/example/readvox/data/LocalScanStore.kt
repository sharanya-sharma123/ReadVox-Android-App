package com.example.readvox.data

import com.example.readvox.model.ScanDetail
import com.example.readvox.model.ScanRecord
import com.example.readvox.model.ScanSourceType
import com.example.readvox.model.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.Properties
import java.util.UUID

/**
 * Local on-device OCR scan storage used when no user is signed in
 * (or before Firebase is configured). Avoids inventing a user ID or using
 * anonymous authentication.
 */
interface LocalScanRepository {
    val scans: Flow<DataState<List<ScanRecord>>>
    fun reload()
    suspend fun saveScan(
        title: String,
        sourceType: ScanSourceType,
        languageTag: String,
        pageCount: Int,
        fullText: String
    ): Result<ScanRecord>

    suspend fun getScanDetail(scanId: String): Result<ScanDetail>
    suspend fun updateScanText(
        scanId: String,
        title: String,
        fullText: String
    ): Result<ScanRecord>

    suspend fun deleteScan(scanId: String): Result<Unit>
}

class FileLocalScanStore(
    private val storageDir: File
) : LocalScanRepository {

    private val lock = Any()
    private val _scans = MutableStateFlow<DataState<List<ScanRecord>>>(DataState.Loading)
    override val scans: Flow<DataState<List<ScanRecord>>> = _scans.asStateFlow()

    init {
        reload()
    }

    override fun reload() = synchronized(lock) {
        try {
            if (!storageDir.exists()) {
                storageDir.mkdirs()
            }
            val records = storageDir.listFiles { file -> file.extension == META_EXT }
                .orEmpty()
                .mapNotNull { readRecord(it) }
                .sortedByDescending { it.updatedAtMillis }
            _scans.value = DataState.Success(
                data = records,
                syncMetadata = SyncMetadata(isFromCache = true, hasPendingWrites = false)
            )
        } catch (e: Exception) {
            _scans.value = DataState.Error(e.message ?: "Could not load local scans.")
        }
    }

    override suspend fun saveScan(
        title: String,
        sourceType: ScanSourceType,
        languageTag: String,
        pageCount: Int,
        fullText: String
    ): Result<ScanRecord> = synchronized(lock) {
        InputValidator.validateScanTitle(title)?.let {
            return@synchronized Result.failure(IllegalArgumentException(it))
        }
        val trimmedText = fullText.trim()
        if (trimmedText.isEmpty()) {
            return@synchronized Result.failure(IllegalArgumentException("No extracted text to save."))
        }

        try {
            if (!storageDir.exists()) storageDir.mkdirs()
            val id = UUID.randomUUID().toString()
            val now = System.currentTimeMillis()
            val cleanTitle = title.trim()
            val cleanLang = languageTag.trim().ifBlank { "en" }.take(35)
            val safePageCount = pageCount.coerceAtLeast(1)
            val preview = TextChunker.buildPreview(trimmedText)
            val totalBytes = TextChunker.utf8ByteLength(trimmedText)

            val record = ScanRecord(
                id = id,
                title = cleanTitle,
                sourceType = sourceType,
                languageTag = cleanLang,
                pageCount = safePageCount,
                previewText = preview,
                charCount = trimmedText.length,
                totalSizeBytes = totalBytes,
                chunkCount = 1,
                createdAtMillis = now,
                updatedAtMillis = now,
                syncStatus = SyncStatus.LOCAL_ONLY
            )

            writeTextAndMeta(record, trimmedText)
            reload()
            Result.success(record)
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.message ?: "Could not save scan locally.", e))
        }
    }

    override suspend fun getScanDetail(scanId: String): Result<ScanDetail> = synchronized(lock) {
        val metaFile = metaFile(scanId)
        val textFile = textFile(scanId)
        if (!metaFile.exists()) {
            return@synchronized Result.failure(IllegalStateException("This local scan could not be found."))
        }
        try {
            val record = readRecord(metaFile)
                ?: return@synchronized Result.failure(IllegalStateException("Local scan metadata is corrupted."))
            val fullText = if (textFile.exists()) {
                textFile.readText(StandardCharsets.UTF_8)
            } else {
                record.previewText
            }
            Result.success(ScanDetail(record = record, fullText = fullText))
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.message ?: "Could not open local scan.", e))
        }
    }

    override suspend fun updateScanText(
        scanId: String,
        title: String,
        fullText: String
    ): Result<ScanRecord> = synchronized(lock) {
        InputValidator.validateScanTitle(title)?.let {
            return@synchronized Result.failure(IllegalArgumentException(it))
        }
        val trimmedText = fullText.trim()
        if (trimmedText.isEmpty()) {
            return@synchronized Result.failure(IllegalArgumentException("Document text cannot be empty."))
        }
        val metaFile = metaFile(scanId)
        if (!metaFile.exists()) {
            return@synchronized Result.failure(IllegalStateException("This local scan no longer exists."))
        }

        try {
            val existing = readRecord(metaFile)
                ?: return@synchronized Result.failure(IllegalStateException("Local scan metadata is corrupted."))
            val updated = existing.copy(
                title = title.trim(),
                previewText = TextChunker.buildPreview(trimmedText),
                charCount = trimmedText.length,
                totalSizeBytes = TextChunker.utf8ByteLength(trimmedText),
                updatedAtMillis = System.currentTimeMillis(),
                syncStatus = SyncStatus.LOCAL_ONLY
            )
            writeTextAndMeta(updated, trimmedText)
            reload()
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.message ?: "Could not update local scan.", e))
        }
    }

    override suspend fun deleteScan(scanId: String): Result<Unit> = synchronized(lock) {
        try {
            val metaDeleted = !metaFile(scanId).exists() || metaFile(scanId).delete()
            val textDeleted = !textFile(scanId).exists() || textFile(scanId).delete()
            reload()
            if (metaDeleted && textDeleted) {
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException("Could not remove all local scan files."))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.message ?: "Could not delete local scan.", e))
        }
    }

    private fun writeTextAndMeta(record: ScanRecord, fullText: String) {
        textFile(record.id).writeText(fullText, StandardCharsets.UTF_8)
        val props = Properties().apply {
            setProperty("id", record.id)
            setProperty("title", record.title)
            setProperty("sourceType", record.sourceType.rawValue)
            setProperty("languageTag", record.languageTag)
            setProperty("pageCount", record.pageCount.toString())
            setProperty("previewText", record.previewText)
            setProperty("charCount", record.charCount.toString())
            setProperty("totalSizeBytes", record.totalSizeBytes.toString())
            setProperty("chunkCount", record.chunkCount.toString())
            setProperty("createdAtMillis", record.createdAtMillis.toString())
            setProperty("updatedAtMillis", record.updatedAtMillis.toString())
        }
        metaFile(record.id).writer(StandardCharsets.UTF_8).use { writer ->
            props.store(writer, "ReadVox local scan metadata")
        }
    }

    private fun readRecord(file: File): ScanRecord? {
        return runCatching {
            val props = Properties()
            file.reader(StandardCharsets.UTF_8).use { reader -> props.load(reader) }
            val id = props.getProperty("id")?.takeIf { it.isNotBlank() } ?: file.nameWithoutExtension
            ScanRecord(
                id = id,
                title = props.getProperty("title") ?: "Untitled Scan",
                sourceType = ScanSourceType.fromRaw(props.getProperty("sourceType")),
                languageTag = props.getProperty("languageTag") ?: "en",
                pageCount = props.getProperty("pageCount")?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                previewText = props.getProperty("previewText").orEmpty(),
                charCount = props.getProperty("charCount")?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                totalSizeBytes = props.getProperty("totalSizeBytes")?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                chunkCount = props.getProperty("chunkCount")?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                createdAtMillis = props.getProperty("createdAtMillis")?.toLongOrNull() ?: 0L,
                updatedAtMillis = props.getProperty("updatedAtMillis")?.toLongOrNull() ?: 0L,
                syncStatus = SyncStatus.LOCAL_ONLY
            )
        }.getOrNull()
    }

    private fun metaFile(id: String): File = File(storageDir, "${sanitizeId(id)}.$META_EXT")
    private fun textFile(id: String): File = File(storageDir, "${sanitizeId(id)}.$TEXT_EXT")

    private fun sanitizeId(id: String): String =
        id.replace(Regex("[^A-Za-z0-9_\\-]"), "_")

    companion object {
        private const val META_EXT = "meta"
        private const val TEXT_EXT = "txt"
    }
}
