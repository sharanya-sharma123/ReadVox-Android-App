package com.example.readvox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText
import com.example.readvox.ui.localization.ReadVoxAppLanguages
import com.example.readvox.R

@Composable
fun MultiLanguageScreen(
    onBack: () -> Unit,
    onLanguageSelected: (String) -> Unit,
    onContinue: () -> Unit,
    currentLanguage: String = "English"
) {
    val languages = remember { ReadVoxAppLanguages.map { it.displayName } }
    var selectedLanguage by remember(currentLanguage) { mutableStateOf(currentLanguage) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        DocumentFlowHeader(
            icon = Icons.Outlined.Language,
            title = stringResource(R.string.choose_language),
            subtitle = stringResource(R.string.choose_language_subtitle),
            onBack = onBack
        )

        AuthCard {
            Text(stringResource(R.string.selected_language), fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = PremiumSubText)
            Text(selectedLanguage, modifier = Modifier.padding(top = 3.dp), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = PremiumPurpleDark)
        }

        Text(stringResource(R.string.available_languages), modifier = Modifier.padding(start = 2.dp, top = 3.dp), fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, letterSpacing = 0.8.sp, color = PremiumSubText)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            languages.forEach { language ->
                val selected = selectedLanguage == language
                Card(
                    modifier = Modifier.fillMaxWidth().clickable {
                        selectedLanguage = language
                        onLanguageSelected(language)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (selected) PremiumSoftLavender else androidx.compose.material3.MaterialTheme.colorScheme.surface),
                    border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) PremiumPurple else PremiumBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 8.dp, top = 3.dp, bottom = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(language, modifier = Modifier.weight(1f), fontFamily = Poppins, fontSize = 13.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, color = PremiumText)
                        RadioButton(
                            selected = selected,
                            onClick = {
                                selectedLanguage = language
                                onLanguageSelected(language)
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = PremiumPurple)
                        )
                    }
                }
            }
        }

        AuthNotice(stringResource(R.string.interface_language_notice))
        AuthPrimaryButton(stringResource(R.string.continue_action), onContinue)
        Spacer(Modifier.height(3.dp))
    }
}
