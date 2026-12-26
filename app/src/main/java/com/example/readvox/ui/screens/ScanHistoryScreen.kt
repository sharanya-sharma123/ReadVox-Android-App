package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun ScanHistoryScreen(
    onBack: () -> Unit,
    onOpenDocument: (String) -> Unit
) {
    val history = listOf(
        "College Notes.pdf",
        "Assignment Document.jpg",
        "Project Report.pdf",
        "Lecture Notes.png"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        LibraryScreenHeader(
            icon = Icons.Outlined.History,
            title = "Scan history",
            subtitle = "Review recent scan examples.",
            onBack = onBack
        )

        AuthCard {
            Text("SCAN HISTORY", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, letterSpacing = 0.8.sp, color = PremiumSubText)
            Text("${history.size} sample items", modifier = Modifier.padding(top = 4.dp), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = PremiumText)
        }

        AuthNotice("These are sample entries. Scan history is not stored by this screen.")
        Text("RECENT SCANS", modifier = Modifier.padding(start = 2.dp, top = 3.dp), fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, letterSpacing = 0.7.sp, color = PremiumSubText)

        if (history.isEmpty()) {
            EmptyLibraryCard(Icons.Outlined.History, "No scans yet", "Scanned documents will be listed here when scan history is connected.")
        } else {
            history.forEach { document ->
                val isPdf = document.endsWith(".pdf", ignoreCase = true)
                LibraryDocumentItem(
                    title = document,
                    description = if (isPdf) "PDF document · sample" else "Image document · sample",
                    icon = if (isPdf) Icons.Outlined.PictureAsPdf else Icons.Outlined.Image,
                    iconBackground = if (isPdf) PremiumSoftPink else PremiumSoftLavender,
                    onClick = { onOpenDocument(document) }
                )
            }
        }
        Spacer(Modifier.height(3.dp))
    }
}
