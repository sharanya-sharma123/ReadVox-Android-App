package com.example.readvox.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.model.RecentDocument
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecentsScreen(
    recentDocuments: List<RecentDocument>,
    onOpenRecent: (Uri, Int) -> Unit,
    onClearHistory: () -> Unit,
    onOpenScanHistory: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground)
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        LibraryScreenHeader(
            icon = Icons.Filled.History,
            title = "Reading history",
            subtitle = "Return to a document and your last page.",
            headerAction = {
                if (recentDocuments.isNotEmpty()) {
                    IconButton(onClick = onClearHistory) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear reading history", tint = PremiumPurpleDark)
                    }
                }
            }
        )

        if (onOpenScanHistory != null) {
            Spacer(Modifier.height(12.dp))
            LibraryDocumentItem(
                title = "Saved OCR Scans",
                description = "View, open, or delete synced OCR text results.",
                icon = Icons.Outlined.Description,
                iconBackground = PremiumSoftLavender,
                actionLabel = "Open",
                onClick = onOpenScanHistory
            )
        }

        if (recentDocuments.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 18.dp), contentAlignment = Alignment.Center) {
                EmptyLibraryCard(
                    icon = Icons.Filled.History,
                    title = "No recent documents",
                    message = "PDFs you open will appear here with their last reading page."
                )
            }
        } else {
            Text(
                "RECENT DOCUMENTS  ·  ${recentDocuments.size}",
                modifier = Modifier.padding(top = 20.dp, bottom = 10.dp, start = 2.dp),
                fontFamily = Poppins,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.7.sp,
                color = PremiumSubText
            )
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(recentDocuments, key = { it.uriString }) { document ->
                    val date = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date(document.timestamp))
                    val icon = if (document.fileName.endsWith(".pdf", ignoreCase = true)) Icons.Outlined.PictureAsPdf else Icons.Outlined.Description
                    LibraryDocumentItem(
                        title = document.fileName,
                        description = "Page ${document.lastReadPageIndex + 1} of ${document.pageCount} · ${document.fileSizeFormatted}",
                        supportingText = date,
                        icon = icon,
                        iconBackground = if (icon == Icons.Outlined.PictureAsPdf) PremiumSoftPink else PremiumSoftLavender,
                        actionLabel = "Resume",
                        onClick = { onOpenRecent(Uri.parse(document.uriString), document.lastReadPageIndex) }
                    )
                }
            }
        }
    }
}

@Composable
internal fun LibraryScreenHeader(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onBack: (() -> Unit)? = null,
    headerAction: @Composable () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (onBack != null) AuthBackButton(onBack)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(listOf(PremiumSoftLavender, PremiumSoftPink)),
                        RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(25.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 23.sp, lineHeight = 29.sp, color = PremiumText)
                Text(subtitle, fontFamily = Poppins, fontSize = 11.sp, lineHeight = 16.sp, color = PremiumSubText)
            }
            headerAction()
        }
    }
}

@Composable
internal fun LibraryDocumentItem(
    title: String,
    description: String,
    supportingText: String? = null,
    icon: ImageVector,
    iconBackground: Color = PremiumSoftLavender,
    actionLabel: String? = null,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, PremiumBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Box(modifier = Modifier.size(43.dp).background(iconBackground, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = PremiumText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(description, fontFamily = Poppins, fontSize = 10.sp, lineHeight = 15.sp, color = PremiumPurpleDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (supportingText != null) {
                    Text(supportingText, fontFamily = Poppins, fontSize = 9.sp, lineHeight = 13.sp, color = PremiumSubText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (actionLabel != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = PremiumPurple, modifier = Modifier.size(18.dp))
                    Text(actionLabel, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 8.sp, color = PremiumPurpleDark)
                }
            } else {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open document", tint = PremiumPurple, modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
internal fun EmptyLibraryCard(icon: ImageVector, title: String, message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(23.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, PremiumBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 25.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(modifier = Modifier.size(60.dp).background(PremiumSoftLavender, RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(30.dp))
            }
            Text(title, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = PremiumText, textAlign = TextAlign.Center)
            Text(message, fontFamily = Poppins, fontSize = 11.sp, lineHeight = 17.sp, color = PremiumSubText, textAlign = TextAlign.Center)
        }
    }
}
