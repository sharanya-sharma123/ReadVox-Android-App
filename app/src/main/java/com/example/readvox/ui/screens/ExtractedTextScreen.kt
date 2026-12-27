package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.R
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun ExtractedTextScreen(
    onBack: () -> Unit,
    onEditText: (String) -> Unit,
    onReadAloud: (String) -> Unit,
    documentTitle: String? = null,
    initialText: String? = null,
    syncStatusLabel: String? = null
) {
    val fallbackText = stringResource(R.string.doc_extracted_sample)
    val resolvedInitial = initialText ?: fallbackText
    var extractedText by remember(resolvedInitial) { mutableStateOf(resolvedInitial) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DocumentFlowHeader(
            icon = Icons.Outlined.Edit,
            title = documentTitle?.takeIf { it.isNotBlank() } ?: stringResource(R.string.doc_extracted_title),
            subtitle = syncStatusLabel ?: stringResource(R.string.doc_extracted_subtitle),
            onBack = onBack
        )

        AuthCard {
            Text(stringResource(R.string.doc_recognized_content), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = PremiumText)
            Text(stringResource(R.string.doc_editable_text), modifier = Modifier.padding(top = 3.dp), fontFamily = Poppins, fontSize = 11.sp, color = PremiumSubText)
            HorizontalDivider(modifier = Modifier.padding(vertical = 13.dp), color = MaterialTheme.colorScheme.outlineVariant)
            OutlinedTextField(
                value = extractedText,
                onValueChange = { extractedText = it },
                modifier = Modifier.fillMaxWidth().height(290.dp),
                shape = RoundedCornerShape(16.dp),
                label = { Text(stringResource(R.string.doc_recognized_text), fontFamily = Poppins, fontSize = 12.sp) },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = Poppins, color = PremiumText, lineHeight = 22.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PremiumPurple,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedTextColor = PremiumText,
                    unfocusedTextColor = PremiumText,
                    focusedLabelColor = PremiumPurple,
                    unfocusedLabelColor = PremiumSubText,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    cursorColor = PremiumPurple
                )
            )
            Text(
                stringResource(R.string.doc_character_count, extractedText.length),
                modifier = Modifier.align(Alignment.End).padding(top = 8.dp),
                fontFamily = Poppins,
                fontSize = 10.sp,
                color = PremiumSubText
            )
        }

        AuthPrimaryButton(stringResource(R.string.doc_edit_text), onClick = { onEditText(extractedText) })
        DocumentOutlineButton(stringResource(R.string.doc_read_aloud), Icons.Outlined.RecordVoiceOver, onClick = { onReadAloud(extractedText) })
        Spacer(Modifier.height(4.dp))
    }
}
