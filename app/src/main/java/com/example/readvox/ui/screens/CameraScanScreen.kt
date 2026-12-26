package com.example.readvox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.R
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumPurpleDeep
import com.example.readvox.ui.theme.PremiumPink
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun CameraScanScreen(
    onBack: () -> Unit,
    onCapture: () -> Unit,
    onUpload: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DocumentFlowHeader(
            icon = Icons.Outlined.DocumentScanner,
            title = stringResource(R.string.doc_camera_title),
            subtitle = stringResource(R.string.doc_camera_subtitle),
            onBack = onBack
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(
                    Brush.linearGradient(listOf(PremiumPurpleDeep, PremiumPurpleDark, Color(0xFF7250A8))),
                    RoundedCornerShape(25.dp)
                )
                .border(1.dp, PremiumPurple.copy(alpha = 0.25f), RoundedCornerShape(25.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(23.dp))
                        .border(1.dp, PremiumSoftLavender.copy(alpha = 0.65f), RoundedCornerShape(23.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                }
                Text(stringResource(R.string.doc_camera_preview), fontFamily = Poppins, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    stringResource(R.string.doc_camera_view_placeholder),
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.86f),
                    textAlign = TextAlign.Center
                )
                Surface(color = PremiumPink, shape = RoundedCornerShape(50.dp)) {
                    Text(stringResource(R.string.doc_preview_label), modifier = Modifier.padding(horizontal = 13.dp, vertical = 5.dp), fontFamily = Poppins, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = PremiumPurpleDark, letterSpacing = 0.6.sp)
                }
            }
        }

        AuthCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Box(modifier = Modifier.size(40.dp).background(PremiumSoftLavender, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.FlashOn, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(22.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(stringResource(R.string.doc_scanning_tip), fontFamily = Poppins, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = PremiumText)
                    Text(stringResource(R.string.doc_scanning_tip_body), fontFamily = Poppins, fontSize = 11.sp, lineHeight = 16.sp, color = PremiumSubText)
                }
            }
        }

        AuthNotice(stringResource(R.string.doc_camera_notice))
        AuthPrimaryButton(stringResource(R.string.doc_capture_document), onCapture)
        DocumentOutlineButton(stringResource(R.string.doc_upload_gallery), Icons.Outlined.Image, onUpload)
    }
}

@Composable
internal fun DocumentFlowHeader(icon: ImageVector, title: String, subtitle: String, onBack: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        AuthBackButton(onBack)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Brush.linearGradient(listOf(PremiumSoftLavender, PremiumSoftPink)), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(26.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp, color = PremiumText)
                Text(subtitle, fontFamily = Poppins, fontSize = 12.sp, lineHeight = 17.sp, color = PremiumSubText)
            }
        }
    }
}

@Composable
internal fun DocumentOutlineButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, PremiumBorder),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = PremiumPurpleDark)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(19.dp))
        Spacer(Modifier.size(9.dp))
        Text(text, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}
