package com.example.readvox.pdf

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

object OcrManager {

    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun performOcrOnBitmap(bitmap: Bitmap): Result<String> = withContext(Dispatchers.IO) {
        suspendCancellableCoroutine { continuation ->
            try {
                val inputImage = InputImage.fromBitmap(bitmap, 0)
                recognizer.process(inputImage)
                    .addOnSuccessListener { text ->
                        val resultText = text.text.trim()
                        if (continuation.isActive) {
                            continuation.resume(Result.success(resultText))
                        }
                    }
                    .addOnFailureListener { e ->
                        if (continuation.isActive) {
                            continuation.resume(Result.failure(e))
                        }
                    }
            } catch (e: Exception) {
                if (continuation.isActive) {
                    continuation.resume(Result.failure(e))
                }
            }
        }
    }

    suspend fun performOcrOnPdfPage(
        context: Context,
        uri: Uri,
        pageIndex: Int
    ): Result<String> = withContext(Dispatchers.IO) {
        val bitmap = PdfManager.renderPageToBitmap(context, uri, pageIndex)
            ?: return@withContext Result.failure(IllegalStateException("Failed to render PDF page bitmap for OCR."))

        val ocrResult = performOcrOnBitmap(bitmap)
        bitmap.recycle()
        ocrResult
    }
}
