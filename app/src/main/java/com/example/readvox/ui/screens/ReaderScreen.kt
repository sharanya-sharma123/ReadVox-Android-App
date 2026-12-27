package com.example.readvox.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.ui.components.ReadVoxReaderArtwork
import com.example.readvox.ui.components.ReadVoxReaderHeader
import com.example.readvox.model.PdfDocumentData
import com.example.readvox.model.ReadingMode
import com.example.readvox.model.TtsSettings
import com.example.readvox.tts.TtsPlaybackState
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumPurpleDark
import androidx.compose.material.icons.automirrored.filled.ArrowBack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    pdfDocument: PdfDocumentData?,
    isLoadingPdf: Boolean,
    statusMessage: String,
    ttsState: TtsPlaybackState,
    readingMode: ReadingMode,
    settings: TtsSettings,
    isOcrRunning: Boolean,
    onChoosePdf: () -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onPageSelected: (Int) -> Unit,
    onReadingModeChanged: (ReadingMode) -> Unit,
    onRunOcrForCurrentPage: () -> Unit,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onSpeedChanged: (Float) -> Unit,
    onSeekChunk: (Int) -> Unit,
    onSaveToHistory: (() -> Unit)? = null,
    isSavingScan: Boolean = false,
    onBack: (() -> Unit)? = null
) {
    var searchText by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { ReadVoxReaderHeader(onOpenPdf = onChoosePdf) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                isLoadingPdf -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            Text(
                                text = statusMessage,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        }
                    }
                }
                pdfDocument == null -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyReaderState(onChoosePdf = onChoosePdf, onBack = onBack)
                    }
                }
                else -> {
                    val document = pdfDocument
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        DocumentMetadataHeader(
                            pdfDocument = document,
                            readingMode = readingMode,
                            isOcrRunning = isOcrRunning,
                            onReadingModeChanged = onReadingModeChanged,
                            onRunOcr = onRunOcrForCurrentPage
                        )
                        PageNavigationCard(
                            currentPage = document.currentPageIndex + 1,
                            totalPages = document.pageCount,
                            onPreviousPage = onPreviousPage,
                            onNextPage = onNextPage,
                            onPageSelected = onPageSelected
                        )
                        TextReaderPreviewCard(
                            pdfDocument = document,
                            readingMode = readingMode,
                            fontSizeSp = settings.fontSizeSp,
                            ttsState = ttsState,
                            isOcrRunning = isOcrRunning,
                            onRunOcr = onRunOcrForCurrentPage,
                            onSaveToHistory = onSaveToHistory,
                            isSavingScan = isSavingScan
                        )
                        if (statusMessage.isNotBlank()) {
                            Text(
                                text = statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                    AudioPlaybackDock(
                        ttsState = ttsState,
                        onPlay = onPlay,
                        onPause = onPause,
                        onResume = onResume,
                        onStop = onStop,
                        onSpeedChanged = onSpeedChanged,
                        onSeekChunk = onSeekChunk
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyReaderState(onChoosePdf: () -> Unit, onBack: (() -> Unit)?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(29.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 7.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            if (onBack != null) {
                Row(modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 10.dp)) {
                    AuthBackButton(onBack)
                }
            }
            ReadVoxReaderArtwork(Modifier.fillMaxWidth())
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        text = "Welcome to ReadVox",
                        fontFamily = Poppins,
                        fontSize = 28.sp,
                        lineHeight = 35.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Select any text or scanned PDF document to read aloud, navigate page-by-page, or perform AI text recognition.",
                        fontFamily = Poppins,
                        fontSize = 13.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                Button(
                    onClick = onChoosePdf,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PremiumPurpleDark,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(9.dp))
                    Text("Select PDF Document", fontFamily = Poppins, fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun DocumentMetadataHeader(
    pdfDocument: PdfDocumentData,
    readingMode: ReadingMode,
    isOcrRunning: Boolean,
    onReadingModeChanged: (ReadingMode) -> Unit,
    onRunOcr: () -> Unit
) {
    val currentPage = pdfDocument.currentPage

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pdfDocument.fileName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${pdfDocument.pageCount} Pages • ${pdfDocument.fileSizeFormatted}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (currentPage?.isOcrDone == true) {
                    AssistChip(
                        onClick = {},
                        label = { Text("OCR Applied") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Reading Mode Selector Chips
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = (readingMode == ReadingMode.CURRENT_PAGE),
                        onClick = { onReadingModeChanged(ReadingMode.CURRENT_PAGE) },
                        label = { Text("Read Current Page") }
                    )

                    FilterChip(
                        selected = (readingMode == ReadingMode.ENTIRE_DOCUMENT),
                        onClick = { onReadingModeChanged(ReadingMode.ENTIRE_DOCUMENT) },
                        label = { Text("Read Whole PDF") }
                    )
                }

                if (currentPage?.hasExtractableText == false && !currentPage.isOcrDone) {
                    OutlinedButton(
                        onClick = onRunOcr,
                        enabled = !isOcrRunning,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        if (isOcrRunning) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Run OCR", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PageNavigationCard(
    currentPage: Int,
    totalPages: Int,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onPageSelected: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onPreviousPage,
                    enabled = currentPage > 1
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous Page"
                    )
                }

                Text(
                    text = "Page $currentPage of $totalPages",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                IconButton(
                    onClick = onNextPage,
                    enabled = currentPage < totalPages
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Next Page"
                    )
                }
            }

            if (totalPages > 1) {
                Slider(
                    value = currentPage.toFloat(),
                    onValueChange = { onPageSelected(it.toInt() - 1) },
                    valueRange = 1f..totalPages.toFloat(),
                    steps = (totalPages - 2).coerceAtLeast(0)
                )
            }
        }
    }
}

@Composable
private fun TextReaderPreviewCard(
    pdfDocument: PdfDocumentData,
    readingMode: ReadingMode,
    fontSizeSp: Int,
    ttsState: TtsPlaybackState,
    isOcrRunning: Boolean,
    onRunOcr: () -> Unit,
    onSaveToHistory: (() -> Unit)? = null,
    isSavingScan: Boolean = false
) {
    val currentPage = pdfDocument.currentPage
    val displayedText = if (readingMode == ReadingMode.ENTIRE_DOCUMENT) {
        pdfDocument.fullDocumentText
    } else {
        currentPage?.text ?: ""
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (readingMode == ReadingMode.ENTIRE_DOCUMENT) "Entire Document Text" else "Page ${pdfDocument.currentPageIndex + 1} Text",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${displayedText.length} characters",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            HorizontalDivider()

            if (displayedText.isBlank()) {
                // Scanned PDF / Image page warning
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Scanner,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No Selectable Text Found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "This page appears to be a scanned image or photo PDF. Click below to extract text using Google ML Kit OCR.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Button(
                            onClick = onRunOcr,
                            enabled = !isOcrRunning,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            if (isOcrRunning) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.onError
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Performing OCR...")
                            } else {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Run On-Device OCR")
                            }
                        }
                    }
                }
            } else {
                SelectionContainer {
                    Text(
                        text = displayedText,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp + 6).sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (onSaveToHistory != null) {
                    OutlinedButton(
                        onClick = onSaveToHistory,
                        enabled = !isSavingScan,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isSavingScan) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Saving to History...")
                        } else {
                            Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Text to Scan History")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioPlaybackDock(
    ttsState: TtsPlaybackState,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit,
    onSpeedChanged: (Float) -> Unit,
    onSeekChunk: (Int) -> Unit
) {
    Surface(
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Spoken text active highlight preview
            AnimatedVisibility(visible = ttsState.currentChunkText.isNotBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = ttsState.currentChunkText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Progress bar
            if (ttsState.totalChunks > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Speaking Chunk ${ttsState.currentChunkIndex + 1} of ${ttsState.totalChunks}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${"%.1f".format(ttsState.speechRate)}x Speed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                LinearProgressIndicator(
                    progress = { (ttsState.currentChunkIndex + 1).toFloat() / ttsState.totalChunks.coerceAtLeast(1) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                )
            }

            // Playback controls row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speed options dropdown / chip
                AssistChip(
                    onClick = {
                        val nextSpeed = when (ttsState.speechRate) {
                            1.0f -> 1.25f
                            1.25f -> 1.5f
                            1.5f -> 2.0f
                            2.0f -> 0.8f
                            else -> 1.0f
                        }
                        onSpeedChanged(nextSpeed)
                    },
                    label = { Text("${"%.2f".format(ttsState.speechRate)}x") }
                )

                // Main Play / Pause / Resume Button
                FloatingActionButton(
                    onClick = {
                        when {
                            ttsState.isPlaying -> onPause()
                            ttsState.isPaused -> onResume()
                            else -> onPlay()
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = when {
                            ttsState.isPlaying -> Icons.Default.Pause
                            else -> Icons.Default.PlayArrow
                        },
                        contentDescription = if (ttsState.isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Stop Button
                IconButton(
                    onClick = onStop,
                    enabled = ttsState.isPlaying || ttsState.isPaused
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop",
                        tint = if (ttsState.isPlaying || ttsState.isPaused) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}
