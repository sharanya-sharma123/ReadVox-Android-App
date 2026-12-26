package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.TextSnippet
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
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun ImageUploadScreen(
    onBack: () -> Unit,
    onChooseImage: () -> Unit,
    onProcessImage: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DocumentFlowHeader(
            icon = Icons.Outlined.Image,
            title = stringResource(R.string.doc_image_title),
            subtitle = stringResource(R.string.doc_image_subtitle),
            onBack = onBack
        )

        AuthCard {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(Brush.linearGradient(listOf(PremiumSoftLavender, PremiumSoftPink)), RoundedCornerShape(20.dp))
                    .border(1.dp, PremiumBorder, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Box(modifier = Modifier.size(66.dp).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(21.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(35.dp))
                    }
                    Text(stringResource(R.string.doc_no_image), fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = PremiumText)
                    Text(stringResource(R.string.doc_image_placeholder), fontFamily = Poppins, fontSize = 11.sp, color = PremiumSubText, textAlign = TextAlign.Center)
                }
            }

            Spacer(Modifier.height(13.dp))
            Surface(color = PremiumSoftLavender, shape = RoundedCornerShape(50.dp)) {
                Text(stringResource(R.string.doc_image_types), modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp), fontFamily = Poppins, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = PremiumPurpleDark)
            }
        }

        AuthNotice(stringResource(R.string.doc_image_notice))
        AuthPrimaryButton(stringResource(R.string.doc_choose_image), onChooseImage)
        DocumentOutlineButton(stringResource(R.string.doc_extract_text), Icons.Outlined.TextSnippet, onProcessImage)
    }
}
