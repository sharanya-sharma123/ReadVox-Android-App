package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.readvox.R
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun HowItWorksScreen(onBack: () -> Unit, onGetStarted: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(PremiumBackground).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        OnboardingHeader(onBack)
        Spacer(Modifier.height(19.dp))
        Card(
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(29.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFFB69AEF), PremiumPurple, Color(0xFF6840B5)))
                ).padding(horizontal = 23.dp, vertical = 26.dp), horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(Modifier.size(62.dp).background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(31.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text(stringResource(R.string.onb_how_title), fontFamily = Poppins, fontSize = 24.sp, lineHeight = 32.sp,
                    fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                Spacer(Modifier.height(9.dp))
                Text(stringResource(R.string.onb_how_intro), fontFamily = Poppins,
                    fontSize = 12.sp, lineHeight = 20.sp, color = Color.White.copy(alpha = 0.93f), textAlign = TextAlign.Center)
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(stringResource(R.string.onb_reading_journey), fontFamily = Poppins, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PremiumText)
        Spacer(Modifier.height(5.dp))
        Text(stringResource(R.string.onb_simple_accessible), fontFamily = Poppins, fontSize = 12.sp, color = PremiumSubText)
        Spacer(Modifier.height(12.dp))
        HowStepCard("01", Icons.Outlined.CameraAlt, stringResource(R.string.onb_step_input_title), stringResource(R.string.onb_step_input_desc), stringResource(R.string.onb_step_input_label))
        HowStepCard("02", Icons.Outlined.DocumentScanner, stringResource(R.string.onb_step_ocr_title), stringResource(R.string.onb_step_ocr_desc), stringResource(R.string.onb_step_ocr_label))
        HowStepCard("03", Icons.Outlined.EditNote, stringResource(R.string.onb_step_process_title), stringResource(R.string.onb_step_process_desc), stringResource(R.string.onb_step_process_label))
        HowStepCard("04", Icons.Outlined.RecordVoiceOver, stringResource(R.string.onb_step_listen_title), stringResource(R.string.onb_step_listen_desc), stringResource(R.string.onb_step_listen_label))
        Spacer(Modifier.height(18.dp))
        Card(
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PremiumSoftLavender.copy(alpha = 0.72f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder)
        ) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.onb_your_words), fontFamily = Poppins, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                    color = PremiumText, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text(stringResource(R.string.onb_smarter_reading), fontFamily = Poppins, fontSize = 12.sp, color = PremiumSubText, textAlign = TextAlign.Center)
                Spacer(Modifier.height(15.dp))
                Button(onClick = onGetStarted, modifier = Modifier.fillMaxWidth().height(53.dp), shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumPurple)) {
                    Text(stringResource(R.string.onb_get_started), fontFamily = Poppins, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            stringResource(R.string.onb_tagline),
            fontFamily = Poppins,
            color = PremiumSubText,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        )

    }
}

@Composable
fun HowStepCard(number: String, icon: ImageVector, title: String, description: String, label: String = "") {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(54.dp).background(PremiumSoftLavender, RoundedCornerShape(17.dp)), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = PremiumPurpleDark, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.height(6.dp))
                Text(number, fontFamily = Poppins, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PremiumPurple)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                if (label.isNotEmpty()) {
                    Text(label, fontFamily = Poppins, fontSize = 9.sp, letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.Bold, color = PremiumPurple.copy(alpha = 0.76f))
                    Spacer(Modifier.height(3.dp))
                }
                Text(title, fontFamily = Poppins, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = PremiumText)
                Spacer(Modifier.height(4.dp))
                Text(description, fontFamily = Poppins, fontSize = 11.sp, lineHeight = 18.sp, color = PremiumSubText)
            }
        }
    }
}
