package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MenuBook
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
fun AboutUsScreen(onBack: () -> Unit, onGetStarted: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(PremiumBackground).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally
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
                ).padding(horizontal = 24.dp, vertical = 27.dp), horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(Modifier.size(70.dp).background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(23.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.MenuBook, contentDescription = stringResource(R.string.app_name), tint = Color.White, modifier = Modifier.size(39.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text(stringResource(R.string.onb_about_title), fontFamily = Poppins, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(stringResource(R.string.about_us_intro), fontFamily = Poppins,
                    fontSize = 12.sp, lineHeight = 20.sp, color = Color.White.copy(alpha = 0.93f), textAlign = TextAlign.Center)
            }
        }
        Spacer(Modifier.height(17.dp))
        AboutInfoCard(stringResource(R.string.about_mission_title), stringResource(R.string.about_mission_desc))
        AboutInfoCard(stringResource(R.string.about_vision_title), stringResource(R.string.about_vision_desc))
        Spacer(Modifier.height(14.dp))
        Text(stringResource(R.string.about_special), fontFamily = Poppins, fontSize = 18.sp, fontWeight = FontWeight.Bold,
            color = PremiumText, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(7.dp))
        AboutFeature(Icons.Filled.AccessibilityNew, stringResource(R.string.about_accessible_title), stringResource(R.string.about_accessible_desc))
        AboutFeature(Icons.Filled.AutoAwesome, stringResource(R.string.about_smart_title), stringResource(R.string.about_smart_desc))
        Spacer(Modifier.height(16.dp))
        Button(onClick = onGetStarted, modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = PremiumPurple)) {
            Text(stringResource(R.string.onb_get_started), fontFamily = Poppins, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Filled.ArrowForward, contentDescription = null)
        }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.onb_tagline), fontFamily = Poppins, color = PremiumSubText, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp))

    }
}

@Composable
private fun AboutInfoCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, fontFamily = Poppins, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PremiumPurpleDark)
            Spacer(Modifier.height(7.dp))
            Text(description, fontFamily = Poppins, fontSize = 12.sp, lineHeight = 20.sp, color = PremiumSubText)
        }
    }
}

@Composable
fun AboutFeature(icon: ImageVector, title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder)
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).background(PremiumSoftLavender, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = title, tint = PremiumPurpleDark, modifier = Modifier.size(27.dp))
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontFamily = Poppins, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PremiumText)
                Spacer(Modifier.height(3.dp))
                Text(description, fontFamily = Poppins, fontSize = 11.sp, lineHeight = 17.sp, color = PremiumSubText)
            }
        }
    }
}
