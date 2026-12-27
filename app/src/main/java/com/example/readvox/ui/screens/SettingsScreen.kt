package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.model.TtsSettings
import com.example.readvox.tts.TtsPlaybackState
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    ttsState: TtsPlaybackState,
    availableLanguages: List<Locale>,
    settings: TtsSettings,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onLanguageChange: (Locale) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onAutoOcrToggle: (Boolean) -> Unit,
    syncStatusLabel: String = "Local only",
    onBack: (() -> Unit)? = null
) {
    var expandedLangDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().background(PremiumBackground).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (onBack != null) {
            AuthBackButton(onBack)
        }
        Column {
            Text("Reading Settings", fontFamily = Poppins, fontSize = 23.sp, lineHeight = 31.sp,
                fontWeight = FontWeight.Bold, color = PremiumText)
            Spacer(Modifier.height(4.dp))
            Text("Tune speech playback and document reading preferences.", fontFamily = Poppins,
                fontSize = 12.sp, lineHeight = 18.sp, color = PremiumSubText)
        }
        Card(
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(25.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFFAA8BED), PremiumPurple, Color(0xFF6840B5)))
                ).padding(19.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Make listening yours", fontFamily = Poppins, fontSize = 18.sp, lineHeight = 25.sp,
                        fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(5.dp))
                    Text("Speech speed, voice pitch and language are applied through the device speech engine.",
                        fontFamily = Poppins, fontSize = 11.sp, lineHeight = 17.sp, color = Color.White.copy(alpha = 0.92f))
                }
                Spacer(Modifier.width(10.dp))
                Box(Modifier.size(49.dp).background(Color.White.copy(alpha = 0.19f), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.GraphicEq, null, tint = Color.White, modifier = Modifier.size(27.dp))
                }
            }
        }
        SettingsGroupCard(title = "Speech Engine", icon = Icons.Outlined.GraphicEq) {
            Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                SettingsSlider(
                    title = "Speech Speed", valueLabel = "${"%.1f".format(ttsState.speechRate)}×",
                    value = ttsState.speechRate, range = 0.5f..2.5f, steps = 19,
                    onValueChange = onSpeedChange, icon = Icons.Outlined.Speed
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf(0.8f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speedPreset ->
                        FilterChip(
                            selected = (ttsState.speechRate == speedPreset),
                            onClick = { onSpeedChange(speedPreset) },
                            label = { Text("${speedPreset}×", fontFamily = Poppins, fontSize = 9.sp, maxLines = 1) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PremiumSoftLavender, selectedLabelColor = PremiumPurpleDark)
                        )
                    }
                }
                HorizontalDivider(color = PremiumBorder.copy(alpha = 0.75f))
                SettingsSlider(
                    title = "Voice Pitch", valueLabel = "${"%.1f".format(ttsState.pitch)}×",
                    value = ttsState.pitch, range = 0.5f..2.0f, steps = 14,
                    onValueChange = onPitchChange, icon = Icons.Outlined.RecordVoiceOver
                )
                HorizontalDivider(color = PremiumBorder.copy(alpha = 0.75f))
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    SettingsLabel("Speech Language", Icons.Outlined.Language)
                    ExposedDropdownMenuBox(
                        expanded = expandedLangDropdown,
                        onExpandedChange = { expandedLangDropdown = !expandedLangDropdown }
                    ) {
                        OutlinedTextField(
                            value = ttsState.selectedLanguage.displayName.ifBlank { "Default (English)" },
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLangDropdown) },
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            shape = RoundedCornerShape(15.dp),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = Poppins, color = PremiumText),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PremiumPurple, unfocusedBorderColor = PremiumBorder,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                cursorColor = PremiumPurple
                            )
                        )
                        ExposedDropdownMenu(expanded = expandedLangDropdown, onDismissRequest = { expandedLangDropdown = false }) {
                            availableLanguages.take(30).forEach { locale ->
                                DropdownMenuItem(
                                    text = { Text(locale.displayName, fontFamily = Poppins, fontSize = 13.sp) },
                                    onClick = { onLanguageChange(locale); expandedLangDropdown = false }
                                )
                            }
                        }
                    }
                }
            }
        }
        SettingsGroupCard(title = "Reader & OCR", icon = Icons.Outlined.FormatSize) {
            SettingsSlider(
                title = "Reader Text Size", valueLabel = "${settings.fontSizeSp} sp",
                value = settings.fontSizeSp.toFloat(), range = 12f..24f, steps = 11,
                onValueChange = { onFontSizeChange(it.toInt()) }, icon = Icons.Outlined.FormatSize
            )
            HorizontalDivider(Modifier.padding(vertical = 9.dp), color = PremiumBorder.copy(alpha = 0.75f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).background(PremiumSoftPink, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.AutoAwesome, null, tint = PremiumPurpleDark, modifier = Modifier.size(21.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Auto-OCR Assistance", fontFamily = Poppins, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PremiumText)
                    Spacer(Modifier.height(2.dp))
                    Text("Suggest ML Kit OCR when scanned image pages are detected.", fontFamily = Poppins,
                        fontSize = 10.sp, lineHeight = 15.sp, color = PremiumSubText)
                }
                Switch(
                    checked = settings.autoOcrEnabled,
                    onCheckedChange = onAutoOcrToggle,
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = PremiumPurple,
                        uncheckedThumbColor = PremiumPurple, uncheckedTrackColor = PremiumSoftLavender, uncheckedBorderColor = PremiumBorder)
                )
            }
        }
        Text("Preferences are saved on this device and synced to your ReadVox account when signed in ($syncStatusLabel).",
            fontFamily = Poppins, fontSize = 10.sp, lineHeight = 15.sp, color = PremiumSubText,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 2.dp))
        Spacer(Modifier.height(7.dp))
    }
}

@Composable
private fun SettingsGroupCard(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(23.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(17.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).background(PremiumSoftLavender, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = PremiumPurpleDark, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(title, fontFamily = Poppins, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PremiumText)
            }
            content()
        }
    }
}

@Composable
private fun SettingsSlider(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit,
    icon: ImageVector
) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            SettingsLabel(title, icon)
            Text(valueLabel, fontFamily = Poppins, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PremiumPurpleDark)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range, steps = steps,
            colors = SliderDefaults.colors(thumbColor = PremiumPurple, activeTrackColor = PremiumPurple, inactiveTrackColor = PremiumSoftLavender))
    }
}

@Composable
private fun SettingsLabel(text: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = PremiumPurple, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, fontFamily = Poppins, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PremiumText)
    }
}
