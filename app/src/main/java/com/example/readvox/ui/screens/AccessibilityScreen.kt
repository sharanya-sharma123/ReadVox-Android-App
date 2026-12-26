package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun AccessibilityScreen(
    onBack: () -> Unit,
    onReadAloud: () -> Unit,
    onVoiceAssistant: () -> Unit
) {
    var largeText by remember { mutableStateOf(false) }
    var highContrast by remember { mutableStateOf(false) }
    var voiceEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier.fillMaxSize().background(PremiumBackground).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        AuthBackButton(onBack)
        Spacer(Modifier.height(17.dp))
        Card(
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(27.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFFAA8BED), PremiumPurple, Color(0xFF6840B5)))
                ).padding(21.dp)
            ) {
                Box(Modifier.size(50.dp).background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(17.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.AccessibilityNew, null, tint = Color.White, modifier = Modifier.size(29.dp))
                }
                Spacer(Modifier.height(13.dp))
                Text("Reading for Everyone", fontFamily = Poppins, fontSize = 22.sp, lineHeight = 29.sp,
                    fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(7.dp))
                Text("Personalize your reading experience with comfortable display and voice options.",
                    fontFamily = Poppins, fontSize = 12.sp, lineHeight = 19.sp, color = Color.White.copy(alpha = 0.92f))
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Display Preferences", fontFamily = Poppins, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PremiumText)
        Spacer(Modifier.height(4.dp))
        Text("These switches are previews and do not change app display settings yet.", fontFamily = Poppins,
            fontSize = 11.sp, lineHeight = 17.sp, color = PremiumSubText)
        Spacer(Modifier.height(11.dp))
        Card(
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder)
        ) {
            Column(Modifier.padding(15.dp)) {
                AccessibilityOption("Large Text", "Make reading text more comfortable.", Icons.Outlined.TextFields, largeText) { largeText = it }
                HorizontalDivider(Modifier.padding(vertical = 11.dp), color = PremiumBorder.copy(alpha = 0.7f))
                AccessibilityOption("High Contrast", "Improve text and background visibility.", Icons.Outlined.Contrast, highContrast) { highContrast = it }
                HorizontalDivider(Modifier.padding(vertical = 11.dp), color = PremiumBorder.copy(alpha = 0.7f))
                AccessibilityOption("Voice Assistance", "Enable voice assistance options.", Icons.Outlined.RecordVoiceOver, voiceEnabled) { voiceEnabled = it }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Voice Experience", fontFamily = Poppins, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PremiumText)
        Spacer(Modifier.height(4.dp))
        Text("Listen to extracted document text with the available speech tools.", fontFamily = Poppins,
            fontSize = 11.sp, lineHeight = 17.sp, color = PremiumSubText)
        Spacer(Modifier.height(11.dp))
        Card(
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder)
        ) {
            Column(Modifier.padding(17.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(47.dp).background(PremiumSoftLavender, RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.GraphicEq, null, tint = PremiumPurpleDark, modifier = Modifier.size(27.dp))
                    }
                    Spacer(Modifier.width(11.dp))
                    Column {
                        Text("Read Text Aloud", fontFamily = Poppins, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = PremiumText)
                        Text("Uses the current document and device speech engine.", fontFamily = Poppins, fontSize = 10.sp, lineHeight = 15.sp, color = PremiumSubText)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(onClick = onReadAloud, modifier = Modifier.fillMaxWidth().height(49.dp),
                    shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.buttonColors(containerColor = PremiumPurple)) {
                    Icon(Icons.Outlined.GraphicEq, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Read Text Aloud", fontFamily = Poppins, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(9.dp))
                OutlinedButton(onClick = onVoiceAssistant, modifier = Modifier.fillMaxWidth().height(49.dp),
                    shape = RoundedCornerShape(15.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = PremiumPurpleDark),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder)) {
                    Icon(Icons.Outlined.RecordVoiceOver, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Voice Assistant · Preview", fontFamily = Poppins, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(9.dp))
                AuthNotice("Voice Assistant is not connected yet. Read Text Aloud uses the existing TTS callback.")
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun AccessibilityOption(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(41.dp).background(PremiumSoftLavender, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontFamily = Poppins, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PremiumText)
            Spacer(Modifier.height(2.dp))
            Text(description, fontFamily = Poppins, fontSize = 10.sp, lineHeight = 15.sp, color = PremiumSubText)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PremiumPurple,
                uncheckedThumbColor = PremiumPurple,
                uncheckedTrackColor = PremiumSoftLavender,
                uncheckedBorderColor = PremiumBorder
            )
        )
    }
}
