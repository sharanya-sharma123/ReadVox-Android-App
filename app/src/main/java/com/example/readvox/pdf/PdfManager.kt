package com.example.readvox.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.example.readvox.model.PdfDocumentData
import com.example.readvox.model.PdfPageData
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PdfManager {

    private var initialized = false

    fun init(context: Context) {
        if (!initialized) {
            PDFBoxResourceLoader.init(context.applicationContext)
            initialized = true
        }
    }

    suspend fun loadPdf(context: Context, uri: Uri): Result<PdfDocumentData> = withContext(Dispatchers.IO) {
        runCatching {
            init(context)

            val fileName = getFileName(context, uri)
            val fileSizeFormatted = getFileSizeFormatted(context, uri)

            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                PDDocument.load(inputStream).use { pdDocument ->
                    if (pdDocument.isEncrypted) {
                        throw IllegalStateException("PDF is password protected or encrypted.")
                    }

                    val pageCount = pdDocument.numberOfPages
                    if (pageCount == 0) {
                        throw IllegalStateException("PDF document contains no pages.")
                    }

                    val pages = mutableListOf<PdfPageData>()
                    val stripper = PDFTextStripper()

                    for (i in 1..pageCount) {
                        stripper.startPage = i
                        stripper.endPage = i
                        val rawText = try {
                            stripper.getText(pdDocument).trim()
                        } catch (e: Exception) {
                            ""
                        }

                        val hasExtractableText = rawText.isNotBlank() && rawText.replace("\\s+".toRegex(), "").length >= 10

                        pages.add(
                            PdfPageData(
                                pageIndex = i - 1,
                                pageNumber = i,
                                text = rawText,
                                hasExtractableText = hasExtractableText
                            )
                        )
                    }

                    PdfDocumentData(
                        uri = uri,
                        fileName = fileName,
                        fileSizeFormatted = fileSizeFormatted,
                        pageCount = pageCount,
                        pages = pages,
                        currentPageIndex = 0
                    )
                }
            } ?: throw IllegalStateException("Unable to open PDF stream.")
        }
    }

    suspend fun renderPageToBitmap(context: Context, uri: Uri, pageIndex: Int): Bitmap? = withContext(Dispatchers.IO) {
        var pfd: ParcelFileDescriptor? = null
        var pdfRenderer: PdfRenderer? = null
        var page: PdfRenderer.Page? = null

        try {
            pfd = context.contentResolver.openFileDescriptor(uri, "r") ?: return@withContext null
            pdfRenderer = PdfRenderer(pfd)

            if (pageIndex < 0 || pageIndex >= pdfRenderer.pageCount) {
                return@withContext null
            }

            page = pdfRenderer.openPage(pageIndex)

            // Calculate dimensions (e.g. scale to ~1500px width for high accuracy OCR)
            val density = 2 // Render scale multiplier
            val width = page.width * density
            val height = page.height * density

            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            try {
                page?.close()
                pdfRenderer?.close()
                pfd?.close()
            } catch (_: Exception) {}
        }
    }

    private fun getFileName(context: Context, uri: Uri): String {
        var name = "Document.pdf"
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1 && cursor.moveToFirst()) {
                    name = cursor.getString(nameIndex) ?: name
                }
            }
        } catch (e: Exception) {
            name = uri.lastPathSegment ?: name
        }
        return name
    }

    private fun getFileSizeFormatted(context: Context, uri: Uri): String {
        var bytes: Long = 0
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIndex != -1 && cursor.moveToFirst()) {
                    bytes = cursor.getLong(sizeIndex)
                }
            }
        } catch (_: Exception) {}

        if (bytes <= 0) return "Unknown size"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> "%.2f MB".format(mb)
            kb >= 1.0 -> "%.1f KB".format(kb)
            else -> "$bytes B"
        }
    }
}
