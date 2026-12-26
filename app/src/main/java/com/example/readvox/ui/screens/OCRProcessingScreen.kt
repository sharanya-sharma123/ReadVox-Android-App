package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.R
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun OCRProcessingScreen(
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DocumentFlowHeader(
            icon = Icons.Outlined.DocumentScanner,
            title = stringResource(R.string.doc_ocr_title),
            subtitle = stringResource(R.string.doc_ocr_subtitle),
            onBack = onBack
        )

        AuthCard {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(Brush.linearGradient(listOf(PremiumSoftLavender, PremiumSoftPink)), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.size(70.dp).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(22.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.DocumentScanner, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(38.dp))
                    }
                    Text(stringResource(R.string.doc_ocr_preview), fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = PremiumText)
                    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(50.dp)) {
                        Text(stringResource(R.string.doc_ready_continue), modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), fontFamily = Poppins, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = PremiumPurpleDark, letterSpacing = 0.4.sp)
                    }
                }
                Icon(
                    Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = PremiumPurpleDark.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(17.dp).size(20.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.doc_ocr_title), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PremiumText)
            Text(
                stringResource(R.string.doc_ocr_preview_notice),
                modifier = Modifier.padding(top = 5.dp),
                fontFamily = Poppins,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = PremiumSubText
            )
        }

        AuthPrimaryButton(stringResource(R.string.doc_continue_reader), onComplete)
        Text(
            stringResource(R.string.doc_back_step_hint),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            fontFamily = Poppins,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            color = PremiumSubText,
            textAlign = TextAlign.Center
        )
    }
}
