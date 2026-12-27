package com.example.readvox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.data.DataState
import com.example.readvox.data.FirebaseRuntime
import com.example.readvox.model.ScanRecord
import com.example.readvox.model.ScanSourceType
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumError
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ScanHistoryScreen(
    onBack: () -> Unit,
    onOpenScan: (ScanRecord) -> Unit,
    onDeleteScan: (ScanRecord) -> Unit,
    onSignIn: () -> Unit,
    scansState: DataState<List<ScanRecord>>,
    isSignedIn: Boolean,
    isFirebaseConfigured: Boolean,
    isOnline: Boolean,
    isOpeningScan: Boolean = false,
    errorMessage: String? = null,
    statusMessage: String? = null
) {
    var scanPendingDelete by remember { mutableStateOf<ScanRecord?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LibraryScreenHeader(
            icon = Icons.Outlined.History,
            title = "Scan history",
            subtitle = "Your saved OCR and extracted text results.",
            onBack = onBack
        )

        if (!isFirebaseConfigured) {
            AuthNotice(FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
        } else if (!isOnline) {
            AuthOfflineBanner()
        }

        if (!errorMessage.isNullOrBlank()) {
            AuthErrorBanner(errorMessage)
        }
        if (!statusMessage.isNullOrBlank()) {
            AuthSuccessBanner(statusMessage)
        }

        when {
            !isSignedIn -> {
                AuthCard {
                    Text("Sign in to view saved scans", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = PremiumText)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Your extracted OCR text syncs privately to your account with offline support.",
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = PremiumSubText
                    )
                    Spacer(Modifier.height(14.dp))
                    AuthPrimaryButton("Sign In / Create Account", onClick = onSignIn)
                }
            }
            scansState is DataState.Loading || isOpeningScan -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(30.dp))
                        Text(
                            if (isOpeningScan) "Opening scan..." else "Loading scan history...",
                            fontFamily = Poppins,
                            fontSize = 12.sp,
                            color = PremiumSubText
                        )
                    }
                }
            }
            scansState is DataState.Error -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    AuthErrorBanner(scansState.message)
                }
            }
            scansState is DataState.Success -> {
                val scans = scansState.data
                val syncLabel = scansState.syncMetadata.toSyncStatus(isOnline).label

                AuthCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("SAVED SCANS", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, letterSpacing = 0.8.sp, color = PremiumSubText)
                            Text("${scans.size} ${if (scans.size == 1) "item" else "items"}", modifier = Modifier.padding(top = 2.dp), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = PremiumText)
                        }
                        Surface(shape = RoundedCornerShape(50.dp), color = PremiumSoftLavender) {
                            Text(
                                syncLabel,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                fontFamily = Poppins,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PremiumPurpleDark
                            )
                        }
                    }
                }

                if (scans.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        EmptyLibraryCard(
                            Icons.Outlined.History,
                            "No saved scans yet",
                            "Open a PDF in the Reader, extract text or run OCR, then tap Save to History."
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        items(scans, key = { it.id }) { scan ->
                            ScanRecordCard(
                                scan = scan,
                                onOpen = { onOpenScan(scan) },
                                onDelete = { scanPendingDelete = scan }
                            )
                        }
                    }
                }
            }
            else -> {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    EmptyLibraryCard(
                        Icons.Outlined.History,
                        "No saved scans yet",
                        "Open a PDF in the Reader, extract text or run OCR, then tap Save to History."
                    )
                }
            }
        }
    }

    scanPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { scanPendingDelete = null },
            title = { Text("Delete scan?", fontFamily = Poppins, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "\"${target.title}\" and its extracted text will be permanently deleted from your account.",
                    fontFamily = Poppins,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scanPendingDelete = null
                        onDeleteScan(target)
                    }
                ) {
                    Text("Delete", color = PremiumError, fontFamily = Poppins, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { scanPendingDelete = null }) {
                    Text("Cancel", fontFamily = Poppins)
                }
            }
        )
    }
}

@Composable
private fun ScanRecordCard(
    scan: ScanRecord,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    val date = remember(scan.updatedAtMillis) {
        if (scan.updatedAtMillis > 0L) {
            SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date(scan.updatedAtMillis))
        } else {
            "Just now"
        }
    }
    val icon = when (scan.sourceType) {
        ScanSourceType.PDF_TEXT, ScanSourceType.PDF_OCR -> Icons.Outlined.PictureAsPdf
        ScanSourceType.IMAGE_OCR -> Icons.Outlined.Image
        ScanSourceType.CAMERA_OCR -> Icons.Outlined.CameraAlt
    }
    val iconBackground = if (scan.sourceType == ScanSourceType.PDF_OCR || scan.sourceType == ScanSourceType.PDF_TEXT) {
        PremiumSoftPink
    } else {
        PremiumSoftLavender
    }

    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, PremiumBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 13.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Box(
                modifier = Modifier.size(43.dp).background(iconBackground, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    scan.title,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = PremiumText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${scan.sourceType.label} · ${scan.charCount} chars · ${scan.syncStatus.label}",
                    fontFamily = Poppins,
                    fontSize = 10.sp,
                    color = PremiumPurpleDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (scan.previewText.isNotBlank()) {
                    Text(
                        scan.previewText,
                        fontFamily = Poppins,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        color = PremiumSubText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(date, fontFamily = Poppins, fontSize = 9.sp, color = PremiumSubText)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete scan", tint = PremiumError)
            }
        }
    }
}
