package com.example.readvox.model

enum class ScanSourceType(val rawValue: String, val label: String) {
    PDF_TEXT("PDF_TEXT", "PDF Text"),
    PDF_OCR("PDF_OCR", "PDF OCR"),
    IMAGE_OCR("IMAGE_OCR", "Image OCR"),
    CAMERA_OCR("CAMERA_OCR", "Camera OCR");

    companion object {
        fun fromRaw(value: String?): ScanSourceType =
            entries.firstOrNull { it.rawValue == value } ?: PDF_OCR
    }
}

enum class SyncStatus(val label: String) {
    SYNCED("Synced"),
    PENDING_SYNC("Pending sync"),
    OFFLINE_CACHE("Offline cache"),
    LOCAL_ONLY("Local only"),
    FAILED("Sync failed")
}

data class AuthUser(
    val uid: String,
    val email: String,
    val displayName: String,
    val emailVerified: Boolean
)

data class UserProfile(
    val uid: String,
    val displayName: String,
    val email: String,
    val emailVerified: Boolean,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class UserPreferences(
    val appLanguageTag: String = "en",
    val speechLanguageTag: String = "en-US",
    val speechSpeed: Float = 1.0f,
    val speechPitch: Float = 1.0f,
    val fontSizeSp: Int = 16,
    val autoOcrEnabled: Boolean = false,
    val darkMode: Boolean = false,
    val updatedAtMillis: Long = 0L
) {
    fun clamped(): UserPreferences = copy(
        appLanguageTag = appLanguageTag.trim().ifBlank { "en" }.take(20),
        speechLanguageTag = speechLanguageTag.trim().ifBlank { "en-US" }.take(35),
        speechSpeed = speechSpeed.coerceIn(MIN_SPEED, MAX_SPEED),
        speechPitch = speechPitch.coerceIn(MIN_PITCH, MAX_PITCH),
        fontSizeSp = fontSizeSp.coerceIn(MIN_FONT_SIZE_SP, MAX_FONT_SIZE_SP)
    )

    companion object {
        const val MIN_SPEED = 0.5f
        const val MAX_SPEED = 2.5f
        const val MIN_PITCH = 0.5f
        const val MAX_PITCH = 2.0f
        const val MIN_FONT_SIZE_SP = 12
        const val MAX_FONT_SIZE_SP = 24
    }
}

data class ScanRecord(
    val id: String,
    val title: String,
    val sourceType: ScanSourceType,
    val pageCount: Int,
    val previewText: String,
    val charCount: Int,
    val totalSizeBytes: Int,
    val chunkCount: Int,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val syncStatus: SyncStatus = SyncStatus.SYNCED,
    val languageTag: String = "en"
)

data class ScanDetail(
    val record: ScanRecord,
    val fullText: String
)
