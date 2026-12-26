package com.example.readvox.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.readvox.R
import com.example.readvox.ui.theme.Poppins

private val AboutCanvas = Color(0xFFF8F5FF)
private val AboutPurple = Color(0xFF8055D6)
private val AboutPurpleDark = Color(0xFF5A319C)
private val AboutPurpleDeep = Color(0xFF462474)
private val AboutLavender = Color(0xFFE9DFFF)
private val AboutPink = Color(0xFFFFB8D2)
private val AboutSoftPink = Color(0xFFFFE4EF)
private val AboutBorder = Color(0xFFDDCCF5)
private val AboutPinkBorder = Color(0xFFF5CADD)
private val AboutText = Color(0xFF302544)
private val AboutSubText = Color(0xFF625571)

@Composable
fun AboutScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AboutCanvas)
    ) {
        Text(
            text = stringResource(R.string.onb_about_title),
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 10.dp),
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 25.sp,
            lineHeight = 34.sp,
            color = AboutText
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            AboutBrandCard()
            AboutDescriptionCard()
            AboutFeatures()
            AboutTechnologyCard()
            AboutThanksCard()
        }
    }
}

@Composable
private fun AboutBrandCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(AboutPurple, AboutPurpleDark, AboutPurpleDeep)))
            .padding(horizontal = 22.dp, vertical = 19.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(88.dp), contentAlignment = Alignment.Center) {
            WaveformArtwork(modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(AboutPink),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = AboutPurpleDeep, modifier = Modifier.size(29.dp))
            }
        }
        Text(
            "READVOX",
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 38.sp,
            lineHeight = 44.sp,
            letterSpacing = 2.4.sp,
            color = Color.White
        )
        Text(
            stringResource(R.string.about_brand_line),
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 21.sp,
            color = Color.White
        )
        Box(
            modifier = Modifier
                .padding(top = 9.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.17f))
                .padding(horizontal = 13.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(R.string.about_version), fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 9.sp, letterSpacing = 0.7.sp, color = Color.White)
        }
        Text(
            stringResource(R.string.about_intro),
            modifier = Modifier.padding(top = 11.dp),
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = Color.White.copy(alpha = 0.94f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun WaveformArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val heights = listOf(13, 21, 31, 43, 27, 55, 36, 66, 45, 29, 57, 38, 72, 47, 30, 59, 41, 67, 34, 52, 25, 44, 18, 35, 14, 27, 11, 20, 9, 16, 7, 12, 6, 10, 5, 8, 4)
        val center = size.height / 2f
        val gap = size.width / (heights.size + 1)
        heights.forEachIndexed { index, height ->
            val x = gap * (index + 1)
            val h = (height / 88f) * size.height
            drawLine(
                color = if (index < heights.size / 2) AboutLavender.copy(alpha = 0.54f) else AboutPink.copy(alpha = 0.72f),
                start = Offset(x, center - h / 2f),
                end = Offset(x, center + h / 2f),
                strokeWidth = 3.dp.toPx()
            )
        }
    }
}

@Composable
private fun AboutDescriptionCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(1.dp, AboutLavender, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(stringResource(R.string.about_app_heading), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp, color = AboutText)
        Text(
            stringResource(R.string.about_app_desc),
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 21.sp,
            color = AboutSubText
        )
    }
}

@Composable
private fun AboutFeatures() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.about_features_heading), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 30.sp, color = AboutText)
        AboutFeatureCard(
            icon = { Icon(Icons.Filled.MenuBook, contentDescription = null) },
            title = stringResource(R.string.about_pdf_title),
            description = stringResource(R.string.about_pdf_desc),
            background = AboutLavender,
            badge = AboutSoftPink,
            iconTint = AboutPurpleDark,
            border = AboutBorder
        )
        AboutFeatureCard(
            icon = { Icon(Icons.Filled.GraphicEq, contentDescription = null) },
            title = stringResource(R.string.about_tts_title),
            description = stringResource(R.string.about_tts_desc),
            background = AboutSoftPink,
            badge = Color.White,
            iconTint = AboutPurple,
            border = AboutPinkBorder
        )
        AboutFeatureCard(
            icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null) },
            title = stringResource(R.string.about_ocr_title),
            description = stringResource(R.string.about_ocr_desc),
            background = Color.White,
            badge = AboutLavender,
            iconTint = AboutPurpleDark,
            border = AboutLavender
        )
        AboutFeatureCard(
            icon = { Icon(Icons.Filled.History, contentDescription = null) },
            title = stringResource(R.string.about_history_title),
            description = stringResource(R.string.about_history_desc),
            background = AboutLavender.copy(alpha = 0.58f),
            badge = AboutPink,
            iconTint = AboutPurpleDeep,
            border = AboutBorder
        )
    }
}

@Composable
private fun AboutFeatureCard(
    icon: @Composable () -> Unit,
    title: String,
    description: String,
    background: Color,
    badge: Color,
    iconTint: Color,
    border: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .border(1.dp, border, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(badge), contentAlignment = Alignment.Center) {
            androidx.compose.runtime.CompositionLocalProvider(androidx.compose.material3.LocalContentColor provides iconTint) {
                icon()
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 19.sp, color = AboutText)
            Text(description, fontFamily = Poppins, fontSize = 11.sp, lineHeight = 16.sp, color = AboutSubText)
        }
    }
}

@Composable
private fun AboutTechnologyCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(AboutSoftPink, AboutLavender)))
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(stringResource(R.string.about_technology_heading), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 25.sp, color = AboutText)
        TechnologyLine("Kotlin & Jetpack Compose", stringResource(R.string.about_tech_app))
        TechnologyLine("PDFBox Android 2.0.27", stringResource(R.string.about_tech_pdf))
        TechnologyLine("Google ML Kit", stringResource(R.string.about_tech_ocr))
        TechnologyLine("Android TextToSpeech", stringResource(R.string.about_tech_tts))
        TechnologyLine("Kotlin Coroutines & StateFlow", stringResource(R.string.about_tech_async))
    }
}

@Composable
private fun TechnologyLine(name: String, detail: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.Top) {
        Box(modifier = Modifier.padding(top = 1.dp).size(19.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = AboutPurple, modifier = Modifier.size(13.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(name, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 17.sp, color = AboutText)
            Text(detail, fontFamily = Poppins, fontSize = 11.sp, lineHeight = 15.sp, color = AboutSubText)
        }
    }
}

@Composable
private fun AboutThanksCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(19.dp))
            .background(AboutLavender)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(30.dp).clip(RoundedCornerShape(10.dp)).background(AboutPink), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = AboutPurpleDeep, modifier = Modifier.size(18.dp))
        }
        Text(stringResource(R.string.onb_tagline), modifier = Modifier.padding(top = 6.dp), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 22.sp, color = AboutText)
        Text(stringResource(R.string.about_thanks), modifier = Modifier.padding(top = 3.dp), fontFamily = Poppins, fontSize = 12.sp, lineHeight = 18.sp, color = AboutSubText, textAlign = TextAlign.Center)
        Text(stringResource(R.string.about_copyright), modifier = Modifier.padding(top = 7.dp), fontFamily = Poppins, fontSize = 10.sp, lineHeight = 14.sp, color = AboutSubText, textAlign = TextAlign.Center)
    }
}
