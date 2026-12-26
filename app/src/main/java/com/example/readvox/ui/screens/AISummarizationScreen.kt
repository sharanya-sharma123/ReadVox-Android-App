package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.TextSnippet
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText
import androidx.compose.foundation.layout.size

@Composable
fun AISummarizationScreen(
    onBack: () -> Unit,
    onSummarize: (String) -> Unit,
    onReadSummary: () -> Unit
) {
    var documentText by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        DocumentFlowHeader(
            icon = Icons.Outlined.AutoAwesome,
            title = "AI summarization",
            subtitle = "Create a shorter view of a long document.",
            onBack = onBack
        )

        AuthCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Icon(Icons.Outlined.TextSnippet, contentDescription = null, tint = PremiumPurpleDark)
                Text("Your document", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = PremiumText)
            }
            OutlinedTextField(
                value = documentText,
                onValueChange = { documentText = it },
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(175.dp),
                placeholder = { Text("Paste document text here…", fontFamily = Poppins, fontSize = 12.sp, color = PremiumSubText) },
                shape = RoundedCornerShape(15.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = Poppins, color = PremiumText),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PremiumPurple,
                    unfocusedBorderColor = PremiumBorder,
                    focusedTextColor = PremiumText,
                    unfocusedTextColor = PremiumText,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    cursorColor = PremiumPurple
                )
            )
            Text("${documentText.length} characters", modifier = Modifier.align(Alignment.End).padding(top = 7.dp), fontFamily = Poppins, fontSize = 10.sp, color = PremiumSubText)
        }

        AuthNotice("AI summarization is not connected to a service. Generate Summary will use the existing unavailable-feature callback.")
        AuthPrimaryButton("Generate summary", onClick = { onSummarize(documentText) }, enabled = documentText.isNotBlank())

        AuthCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = PremiumPurpleDark)
                Text("Your summary", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = PremiumText)
            }
            Text(
                summary.ifBlank { "Your generated summary will appear here when a summarization service is connected." },
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                fontFamily = Poppins,
                fontSize = 12.sp,
                lineHeight = 19.sp,
                color = if (summary.isBlank()) PremiumSubText else PremiumText
            )
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = onReadSummary,
                enabled = summary.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(15.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PremiumPurpleDark)
            ) {
                Icon(Icons.Outlined.GraphicEq, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Read summary aloud", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }
}
