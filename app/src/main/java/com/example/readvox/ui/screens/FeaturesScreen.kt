package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Language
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
fun FeaturesScreen(onBack: () -> Unit, onGetStarted: () -> Unit) {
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
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFB69AEF),
                            PremiumPurple,
                            Color(0xFF6840B5)
                        )
                    )
                ).padding(horizontal = 23.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(62.dp)
                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.AutoAwesome,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(31.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    stringResource(R.string.onb_features_headline),
                    fontFamily = Poppins,
                    fontSize = 23.sp,
                    lineHeight = 31.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(9.dp))
                Text(
                    stringResource(R.string.onb_features_intro),
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    lineHeight = 20.sp,
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            stringResource(R.string.onb_explore_features),
            fontFamily = Poppins,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = PremiumText
        )
        Spacer(Modifier.height(5.dp))
        Text(
            stringResource(R.string.onb_complete_companion),
            fontFamily = Poppins,
            fontSize = 12.sp,
            color = PremiumSubText
        )
        Spacer(Modifier.height(12.dp))
        FeatureDetailCard(
            Icons.Outlined.Book,
            stringResource(R.string.land_scan_title),
            stringResource(R.string.land_scan_desc),
            "01"
        )
        FeatureDetailCard(
            Icons.Outlined.Language,
            stringResource(R.string.land_multi_title),
            stringResource(R.string.land_multi_desc),
            "02"
        )
        FeatureDetailCard(
            Icons.Outlined.RecordVoiceOver,
            stringResource(R.string.land_tts_title),
            stringResource(R.string.land_tts_desc),
            "03"
        )
        FeatureDetailCard(
            Icons.Outlined.AccessibilityNew,
            stringResource(R.string.land_access_title),
            stringResource(R.string.land_access_desc),
            "04"
        )
        FeatureDetailCard(
            Icons.Outlined.AutoAwesome,
            stringResource(R.string.land_smart_title),
            stringResource(R.string.land_smart_desc),
            "05"
        )
        Spacer(Modifier.height(18.dp))
        Card(
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PremiumSoftLavender.copy(alpha = 0.72f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder)
        ) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    stringResource(R.string.onb_ready_readvox),
                    fontFamily = Poppins,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = PremiumText,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    stringResource(R.string.onb_start_journey),
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = PremiumSubText,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(15.dp))
                Button(
                    onClick = onGetStarted,
                    modifier = Modifier.fillMaxWidth().height(53.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PremiumPurple)
                ) {
                    Text(
                        stringResource(R.string.onb_get_started),
                        fontFamily = Poppins,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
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
fun FeatureDetailCard(icon: ImageVector, title: String, description: String, number: String = "") {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).background(PremiumSoftLavender, RoundedCornerShape(17.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = title, tint = PremiumPurpleDark, modifier = Modifier.size(27.dp))
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontFamily = Poppins, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = PremiumText)
                Spacer(Modifier.height(4.dp))
                Text(description, fontFamily = Poppins, fontSize = 11.sp, lineHeight = 18.sp, color = PremiumSubText)
            }
            if (number.isNotEmpty()) {
                Spacer(Modifier.width(6.dp))
                Text(number, fontFamily = Poppins, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PremiumPurple.copy(alpha = 0.7f))
            }
        }
    }
}
