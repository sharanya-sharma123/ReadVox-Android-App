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
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun SavedDocumentsScreen(
    onBack: () -> Unit,
    onOpenDocument: (String) -> Unit
) {
    val documents = listOf(
        "Data Science Notes.pdf",
        "Project Report.pdf",
        "Semester Assignment.docx",
        "Lecture Summary.pdf"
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
            icon = Icons.Outlined.Folder,
            title = "Saved documents",
            subtitle = "Browse the document library preview.",
            onBack = onBack
        )

        AuthCard {
            Text("MY LIBRARY", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, letterSpacing = 0.8.sp, color = PremiumSubText)
            Text("${documents.size} sample files", modifier = Modifier.padding(top = 4.dp), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = PremiumText)
        }

        AuthNotice("Document saving and a persistent library are not connected. The items below are examples.")
        Text("DOCUMENTS", modifier = Modifier.padding(start = 2.dp, top = 3.dp), fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, letterSpacing = 0.7.sp, color = PremiumSubText)

        if (documents.isEmpty()) {
            EmptyLibraryCard(Icons.Outlined.Folder, "No saved documents", "Documents will appear here when saved-document storage is available.")
        } else {
            documents.forEach { document ->
                val isPdf = document.endsWith(".pdf", ignoreCase = true)
                LibraryDocumentItem(
                    title = document,
                    description = if (isPdf) "PDF document · sample" else "Document file · sample",
                    icon = if (isPdf) Icons.Outlined.PictureAsPdf else Icons.Outlined.Description,
                    iconBackground = if (isPdf) PremiumSoftPink else PremiumSoftLavender,
                    onClick = { onOpenDocument(document) }
                )
            }
        }
        Spacer(Modifier.height(3.dp))
    }
}
