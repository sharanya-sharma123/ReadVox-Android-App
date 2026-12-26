package com.example.readvox.model

import android.net.Uri

data class PdfPageData(
    val pageIndex: Int, // 0-based
    val pageNumber: Int, // 1-based
    var text: String = "",
    var hasExtractableText: Boolean = true,
    var isOcrDone: Boolean = false
)

data class PdfDocumentData(
    val uri: Uri,
    val fileName: String,
    val fileSizeFormatted: String,
    val pageCount: Int,
    val pages: List<PdfPageData>,
    var currentPageIndex: Int = 0
) {
    val currentPage: PdfPageData?
        get() = pages.getOrNull(currentPageIndex)

    val fullDocumentText: String
        get() = pages.joinToString(separator = "\n\n--- Page ") { page ->
            "Page ${page.pageNumber} ---\n${page.text.trim()}"
        }
}

enum class ReadingMode {
    CURRENT_PAGE,
    ENTIRE_DOCUMENT
}

data class RecentDocument(
    val uriString: String,
    val fileName: String,
    val fileSizeFormatted: String,
    val pageCount: Int,
    val lastReadPageIndex: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

data class TtsSettings(
    val speed: Float = 1.0f,
    val pitch: Float = 1.0f,
    val languageCode: String = "en_US",
    val voiceName: String? = null,
    val autoOcrEnabled: Boolean = false,
    val fontSizeSp: Int = 16
)
