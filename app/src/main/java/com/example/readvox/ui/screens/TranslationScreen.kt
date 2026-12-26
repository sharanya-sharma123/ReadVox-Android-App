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
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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

@Composable
fun TranslationScreen(
    onBack: () -> Unit,
    onTranslate: () -> Unit,
    onReadTranslation: () -> Unit
) {
    var sourceText by remember { mutableStateOf("Enter text to translate...") }
    var translatedText by remember { mutableStateOf("") }
    var targetLanguage by remember { mutableStateOf("Hindi") }
    var expanded by remember { mutableStateOf(false) }
    val languages = listOf("Hindi", "Tamil", "Telugu", "Malayalam", "Kannada", "French", "Spanish")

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
            icon = Icons.Outlined.Language,
            title = "Translate text",
            subtitle = "Choose a language and review the translation area.",
            onBack = onBack
        )

        AuthCard {
            Text("Original text", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = PremiumText)
            OutlinedTextField(
                value = sourceText,
                onValueChange = { sourceText = it },
                modifier = Modifier.fillMaxWidth().padding(top = 9.dp).height(128.dp),
                placeholder = { Text("Enter your text here…", fontFamily = Poppins, fontSize = 12.sp) },
                shape = RoundedCornerShape(15.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = Poppins, color = PremiumText),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PremiumPurple,
                    unfocusedBorderColor = PremiumBorder,
                    focusedTextColor = PremiumText,
                    unfocusedTextColor = PremiumText,
                    focusedPlaceholderColor = PremiumSubText,
                    unfocusedPlaceholderColor = PremiumSubText,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    cursorColor = PremiumPurple
                )
            )
        }

        AuthCard {
            Text("Translate to", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = PremiumSubText)
            androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxWidth().padding(top = 7.dp)) {
                androidx.compose.material3.OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder)
                ) {
                    Text(targetLanguage, modifier = Modifier.weight(1f), fontFamily = Poppins, fontWeight = FontWeight.SemiBold, color = PremiumPurpleDark)
                    Icon(Icons.Filled.ExpandMore, contentDescription = "Choose target language", tint = PremiumPurpleDark)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    languages.forEach { language ->
                        DropdownMenuItem(
                            text = { Text(language, fontFamily = Poppins) },
                            onClick = {
                                targetLanguage = language
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        AuthNotice("Translation is not connected to a translation service. The result field remains editable for preview.")
        AuthPrimaryButton("Translate", onTranslate)

        AuthCard {
            Text("Translation result", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = PremiumText)
            OutlinedTextField(
                value = translatedText,
                onValueChange = { translatedText = it },
                modifier = Modifier.fillMaxWidth().padding(top = 9.dp).height(145.dp),
                placeholder = { Text("Your translation will appear here…", fontFamily = Poppins, fontSize = 12.sp) },
                shape = RoundedCornerShape(15.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = Poppins, color = PremiumText),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PremiumPurple,
                    unfocusedBorderColor = PremiumBorder,
                    focusedTextColor = PremiumText,
                    unfocusedTextColor = PremiumText,
                    focusedPlaceholderColor = PremiumSubText,
                    unfocusedPlaceholderColor = PremiumSubText,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    cursorColor = PremiumPurple
                )
            )
        }
        DocumentOutlineButton("Read translation", Icons.Outlined.RecordVoiceOver, onReadTranslation)
        Spacer(Modifier.height(3.dp))
    }
}
