package com.example.readvox.data

import com.example.readvox.model.ScanDetail
import com.example.readvox.model.ScanRecord
import com.example.readvox.model.ScanSourceType
import com.example.readvox.model.SyncStatus
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

interface ScanHistoryRepository {
    fun observeScans(uid: String): Flow<DataState<List<ScanRecord>>>
    suspend fun saveScan(
        uid: String,
        title: String,
        sourceType: ScanSourceType,
        pageCount: Int,
        fullText: String,
        languageTag: String = "en",
        scanId: String? = null
    ): Result<ScanRecord>

    suspend fun getScanDetail(uid: String, scanId: String): Result<ScanDetail>
    suspend fun updateScanText(
        uid: String,
        scanId: String,
        title: String,
        fullText: String
    ): Result<ScanRecord>

    suspend fun deleteScan(uid: String, scanId: String): Result<Unit>
}

class FirestoreScanHistoryRepository(
    private val firestoreProvider: () -> FirebaseFirestore? = { FirebaseRuntime.firestoreOrNull() },
    private val onlineProvider: () -> Boolean = { true }
) : ScanHistoryRepository {

    override fun observeScans(uid: String): Flow<DataState<List<ScanRecord>>> = callbackFlow {
        val firestore = firestoreProvider()
        if (firestore == null) {
            trySend(DataState.Error(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))
            close()
            return@callbackFlow
        }

        trySend(DataState.Loading)
        val registration = scansCollection(firestore, uid)
            .orderBy(FIELD_UPDATED_AT, Query.Direction.DESCENDING)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    trySend(
                        DataState.Error(
                            FirebaseErrorMapper.message(error, "Could not load scan history.")
                        )
                    )
                    return@addSnapshotListener
                }
                if (snapshot == null) {
                    trySend(DataState.Success(emptyList()))
                    return@addSnapshotListener
                }

                val isOnline = onlineProvider()
                val queryMeta = SyncMetadata(
                    isFromCache = snapshot.metadata.isFromCache,
                    hasPendingWrites = snapshot.metadata.hasPendingWrites()
                )
                val items = snapshot.documents.map { doc ->
                    val docMeta = SyncMetadata(
                        isFromCache = doc.metadata.isFromCache,
                        hasPendingWrites = doc.metadata.hasPendingWrites()
                    )
                    doc.toScanRecord(docMeta.toSyncStatus(isOnline))
                }
                trySend(DataState.Success(items, queryMeta))
            }

        awaitClose { registration.remove() }
    }

    override suspend fun saveScan(
        uid: String,
        title: String,
        sourceType: ScanSourceType,
        pageCount: Int,
        fullText: String,
        languageTag: String,
        scanId: String?
    ): Result<ScanRecord> {
        val firestore = firestoreProvider()
            ?: return Result.failure(IllegalStateException(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))

        InputValidator.validateScanTitle(title)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        val cleanTitle = title.trim()
        val cleanLang = languageTag.trim().ifBlank { "en" }.take(35)
        val safePageCount = pageCount.coerceAtLeast(1)
        val trimmedText = fullText.trim()
        if (trimmedText.isEmpty()) {
            return Result.failure(IllegalArgumentException("No extracted text to save."))
        }

        val chunks = TextChunker.chunk(trimmedText).getOrElse { err ->
            return Result.failure(err)
        }
        val totalBytes = TextChunker.utf8ByteLength(trimmedText)
        val preview = TextChunker.buildPreview(trimmedText)
        val now = System.currentTimeMillis()

        return try {
            val scanRef = scanId?.takeIf { it.isNotBlank() }?.let { id ->
                scansCollection(firestore, uid).document(id)
            } ?: scansCollection(firestore, uid).document()
            val batch = firestore.batch()
            val parentData = hashMapOf(
                FIELD_TITLE to cleanTitle,
                FIELD_SOURCE_TYPE to sourceType.rawValue,
                FIELD_LANGUAGE_TAG to cleanLang,
                FIELD_PAGE_COUNT to safePageCount.toLong(),
                FIELD_PREVIEW_TEXT to preview,
                FIELD_CHAR_COUNT to trimmedText.length.toLong(),
                FIELD_TOTAL_SIZE_BYTES to totalBytes.toLong(),
                FIELD_CHUNK_COUNT to chunks.size.toLong(),
                FIELD_CREATED_AT to FieldValue.serverTimestamp(),
                FIELD_UPDATED_AT to FieldValue.serverTimestamp()
            )
            batch.set(scanRef, parentData)

            chunks.forEach { chunk ->
                val chunkRef = scanRef.collection(COLLECTION_CHUNKS).document(chunk.index.toString())
                val chunkData = hashMapOf(
                    FIELD_CHUNK_INDEX to chunk.index.toLong(),
                    FIELD_CHUNK_TEXT to chunk.text,
                    FIELD_CHUNK_BYTE_LENGTH to chunk.byteLength.toLong()
                )
                batch.set(chunkRef, chunkData)
            }

            val acknowledged = batch.commit().awaitWrite(onlineProvider())
            val status = if (acknowledged) SyncStatus.SYNCED else SyncStatus.PENDING_SYNC
            Result.success(
                ScanRecord(
                    id = scanRef.id,
                    title = cleanTitle,
                    sourceType = sourceType,
                    pageCount = safePageCount,
                    previewText = preview,
                    charCount = trimmedText.length,
                    totalSizeBytes = totalBytes,
                    chunkCount = chunks.size,
                    createdAtMillis = now,
                    updatedAtMillis = now,
                    syncStatus = status,
                    languageTag = cleanLang
                )
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    FirebaseErrorMapper.message(e, "Could not save scan to history."),
                    e
                )
            )
        }
    }

    override suspend fun getScanDetail(uid: String, scanId: String): Result<ScanDetail> {
        val firestore = firestoreProvider()
            ?: return Result.failure(IllegalStateException(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))

        return try {
            val scanRef = scansCollection(firestore, uid).document(scanId)
            val parentDoc = scanRef.get().awaitResult()
            if (!parentDoc.exists()) {
                return Result.failure(IllegalStateException("This scan could not be found."))
            }
            val meta = SyncMetadata(
                isFromCache = parentDoc.metadata.isFromCache,
                hasPendingWrites = parentDoc.metadata.hasPendingWrites()
            )
            val record = parentDoc.toScanRecord(meta.toSyncStatus(onlineProvider()))

            val chunkSnapshot = scanRef.collection(COLLECTION_CHUNKS)
                .orderBy(FIELD_CHUNK_INDEX, Query.Direction.ASCENDING)
                .get()
                .awaitResult()

            val chunks = chunkSnapshot.documents.mapNotNull { doc ->
                val index = doc.getLong(FIELD_CHUNK_INDEX)?.toInt() ?: return@mapNotNull null
                val text = doc.getString(FIELD_CHUNK_TEXT) ?: return@mapNotNull null
                val bytes = doc.getLong(FIELD_CHUNK_BYTE_LENGTH)?.toInt() ?: TextChunker.utf8ByteLength(text)
                TextChunker.TextChunk(index = index, text = text, byteLength = bytes)
            }

            val fullText = if (chunks.isNotEmpty()) {
                TextChunker.joinChunks(chunks)
            } else {
                record.previewText
            }
            Result.success(ScanDetail(record = record, fullText = fullText))
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    FirebaseErrorMapper.message(e, "Could not open scan."),
                    e
                )
            )
        }
    }

    override suspend fun updateScanText(
        uid: String,
        scanId: String,
        title: String,
        fullText: String
    ): Result<ScanRecord> {
        val firestore = firestoreProvider()
            ?: return Result.failure(IllegalStateException(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))

        InputValidator.validateScanTitle(title)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        val cleanTitle = title.trim()
        val trimmedText = fullText.trim()
        if (trimmedText.isEmpty()) {
            return Result.failure(IllegalArgumentException("Document text cannot be empty."))
        }
        val chunks = TextChunker.chunk(trimmedText).getOrElse { err ->
            return Result.failure(err)
        }
        val totalBytes = TextChunker.utf8ByteLength(trimmedText)
        val preview = TextChunker.buildPreview(trimmedText)

        return try {
            val isOnline = onlineProvider()
            val source = if (isOnline) Source.DEFAULT else Source.CACHE
            val scanRef = scansCollection(firestore, uid).document(scanId)
            val existingParent = scanRef.get(source).awaitResult()
            if (!existingParent.exists()) {
                return Result.failure(IllegalStateException("This scan no longer exists."))
            }
            val existingChunks = scanRef.collection(COLLECTION_CHUNKS).get(source).awaitResult()
            val batch = firestore.batch()

            batch.update(
                scanRef,
                mapOf(
                    FIELD_TITLE to cleanTitle,
                    FIELD_PREVIEW_TEXT to preview,
                    FIELD_CHAR_COUNT to trimmedText.length.toLong(),
                    FIELD_TOTAL_SIZE_BYTES to totalBytes.toLong(),
                    FIELD_CHUNK_COUNT to chunks.size.toLong(),
                    FIELD_UPDATED_AT to FieldValue.serverTimestamp()
                )
            )

            // Delete stale chunk docs that are beyond the new chunk count.
            existingChunks.documents.forEach { oldDoc ->
                val idx = oldDoc.id.toIntOrNull()
                if (idx == null || idx >= chunks.size) {
                    batch.delete(oldDoc.reference)
                }
            }
            chunks.forEach { chunk ->
                val chunkRef = scanRef.collection(COLLECTION_CHUNKS).document(chunk.index.toString())
                batch.set(
                    chunkRef,
                    hashMapOf(
                        FIELD_CHUNK_INDEX to chunk.index.toLong(),
                        FIELD_CHUNK_TEXT to chunk.text,
                        FIELD_CHUNK_BYTE_LENGTH to chunk.byteLength.toLong()
                    )
                )
            }

            val acknowledged = batch.commit().awaitWrite(isOnline)
            val sourceType = ScanSourceType.fromRaw(existingParent.getString(FIELD_SOURCE_TYPE))
            val languageTag = existingParent.getString(FIELD_LANGUAGE_TAG)?.ifBlank { "en" } ?: "en"
            val pageCount = (existingParent.getLong(FIELD_PAGE_COUNT) ?: 1L).toInt()
            val createdAt = existingParent.getTimestamp(FIELD_CREATED_AT)?.toDate()?.time ?: 0L
            val status = if (acknowledged) SyncStatus.SYNCED else SyncStatus.PENDING_SYNC
            Result.success(
                ScanRecord(
                    id = scanId,
                    title = cleanTitle,
                    sourceType = sourceType,
                    pageCount = pageCount,
                    previewText = preview,
                    charCount = trimmedText.length,
                    totalSizeBytes = totalBytes,
                    chunkCount = chunks.size,
                    createdAtMillis = createdAt,
                    updatedAtMillis = System.currentTimeMillis(),
                    syncStatus = status,
                    languageTag = languageTag
                )
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    FirebaseErrorMapper.message(e, "Could not update scan."),
                    e
                )
            )
        }
    }

    override suspend fun deleteScan(uid: String, scanId: String): Result<Unit> {
        val firestore = firestoreProvider()
            ?: return Result.failure(IllegalStateException(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))

        return try {
            val isOnline = onlineProvider()
            val source = if (isOnline) Source.DEFAULT else Source.CACHE
            val scanRef = scansCollection(firestore, uid).document(scanId)
            val existingChunks = scanRef.collection(COLLECTION_CHUNKS).get(source).awaitResult()
            val batch = firestore.batch()
            existingChunks.documents.forEach { chunkDoc ->
                batch.delete(chunkDoc.reference)
            }
            batch.delete(scanRef)
            batch.commit().awaitWrite(isOnline)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    FirebaseErrorMapper.message(e, "Could not delete scan."),
                    e
                )
            )
        }
    }

    private fun scansCollection(firestore: FirebaseFirestore, uid: String) =
        firestore.collection(FirestoreUserDataRepository.COLLECTION_USERS)
            .document(uid)
            .collection(COLLECTION_SCANS)

    private fun DocumentSnapshot.toScanRecord(syncStatus: SyncStatus): ScanRecord = ScanRecord(
        id = id,
        title = getString(FIELD_TITLE) ?: "Untitled Scan",
        sourceType = ScanSourceType.fromRaw(getString(FIELD_SOURCE_TYPE)),
        pageCount = (getLong(FIELD_PAGE_COUNT) ?: 1L).toInt().coerceAtLeast(1),
        previewText = getString(FIELD_PREVIEW_TEXT).orEmpty(),
        charCount = (getLong(FIELD_CHAR_COUNT) ?: 0L).toInt().coerceAtLeast(0),
        totalSizeBytes = (getLong(FIELD_TOTAL_SIZE_BYTES) ?: 0L).toInt().coerceAtLeast(0),
        chunkCount = (getLong(FIELD_CHUNK_COUNT) ?: 1L).toInt().coerceAtLeast(1),
        createdAtMillis = getTimestamp(FIELD_CREATED_AT)?.toDate()?.time ?: 0L,
        updatedAtMillis = getTimestamp(FIELD_UPDATED_AT)?.toDate()?.time ?: 0L,
        syncStatus = syncStatus,
        languageTag = getString(FIELD_LANGUAGE_TAG)?.ifBlank { "en" } ?: "en"
    )

    companion object {
        const val COLLECTION_SCANS = "scans"
        const val COLLECTION_CHUNKS = "chunks"

        const val FIELD_TITLE = "title"
        const val FIELD_SOURCE_TYPE = "sourceType"
        const val FIELD_LANGUAGE_TAG = "languageTag"
        const val FIELD_PAGE_COUNT = "pageCount"
        const val FIELD_PREVIEW_TEXT = "previewText"
        const val FIELD_CHAR_COUNT = "charCount"
        const val FIELD_TOTAL_SIZE_BYTES = "totalSizeBytes"
        const val FIELD_CHUNK_COUNT = "chunkCount"
        const val FIELD_CREATED_AT = "createdAt"
        const val FIELD_UPDATED_AT = "updatedAt"

        const val FIELD_CHUNK_INDEX = "index"
        const val FIELD_CHUNK_TEXT = "text"
        const val FIELD_CHUNK_BYTE_LENGTH = "byteLength"
    }
}
