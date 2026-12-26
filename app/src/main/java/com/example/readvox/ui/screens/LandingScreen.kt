package com.example.readvox.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.readvox.R
import com.example.readvox.ui.components.ReadVoxBrandHeader
import com.example.readvox.ui.components.ReadVoxExploreCard
import com.example.readvox.ui.components.ReadVoxExploreRow
import com.example.readvox.ui.components.ReadVoxFeatureTile
import com.example.readvox.ui.components.ReadVoxSmartFeatureRow
import com.example.readvox.ui.components.ReadVoxWelcomeHero
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumButtonText
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink

@Composable
fun LandingScreen(
    onGetStarted: () -> Unit,
    onSignIn: () -> Unit,
    onFeaturesClick: () -> Unit,
    onHowItWorksClick: () -> Unit,
    onAboutUsClick: () -> Unit,
    onScanAndExtractClick: () -> Unit,
    onMultiLanguageClick: () -> Unit,
    onTextToSpeechClick: () -> Unit,
    onAccessibilityClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
    ) {
        ReadVoxBrandHeader(onSignIn = onSignIn)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 25.dp)
        ) {
            ReadVoxWelcomeHero(onGetStarted = onGetStarted)

            Spacer(Modifier.height(21.dp))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.land_headline),
                    fontSize = 20.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground
                )
                Text(
                    stringResource(R.string.land_intro),
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = colors.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReadVoxFeatureTile(
                        title = stringResource(R.string.land_scan_title),
                        description = stringResource(R.string.land_scan_short_desc),
                        icon = Icons.Default.Description,
                        background = PremiumSoftLavender,
                        iconBackground = PremiumPurple,
                        iconTint = colors.onPrimary,
                        onClick = onScanAndExtractClick,
                        modifier = Modifier.weight(1f)
                    )
                    ReadVoxFeatureTile(
                        title = stringResource(R.string.land_multi_title),
                        description = stringResource(R.string.land_multi_short_desc),
                        icon = Icons.Default.Language,
                        background = PremiumSoftPink,
                        iconBackground = com.example.readvox.ui.theme.PremiumPink,
                        iconTint = PremiumButtonText,
                        onClick = onMultiLanguageClick,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReadVoxFeatureTile(
                        title = stringResource(R.string.land_tts_title),
                        description = stringResource(R.string.land_tts_short_desc),
                        icon = Icons.Default.RecordVoiceOver,
                        background = colors.surface,
                        iconBackground = PremiumPurple,
                        iconTint = colors.onPrimary,
                        onClick = onTextToSpeechClick,
                        modifier = Modifier.weight(1f)
                    )
                    ReadVoxFeatureTile(
                        title = stringResource(R.string.land_access_title),
                        description = stringResource(R.string.land_access_short_desc),
                        icon = Icons.Default.AccessibilityNew,
                        background = PremiumSoftLavender,
                        iconBackground = com.example.readvox.ui.theme.PremiumPink,
                        iconTint = PremiumButtonText,
                        onClick = onAccessibilityClick,
                        modifier = Modifier.weight(1f)
                    )
                }
                ReadVoxSmartFeatureRow()
            }

            Spacer(Modifier.height(21.dp))

            Text(
                stringResource(R.string.land_explore),
                fontSize = 20.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )
            Spacer(Modifier.height(10.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = PremiumSoftLavender,
                border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder)
            ) {
                ReadVoxExploreCard {
                    ReadVoxExploreRow(stringResource(R.string.land_discover_features), onFeaturesClick)
                    HorizontalDivider(color = PremiumBorder.copy(alpha = 0.65f), thickness = 1.dp)
                    ReadVoxExploreRow(stringResource(R.string.onb_how_title), onHowItWorksClick)
                    HorizontalDivider(color = PremiumBorder.copy(alpha = 0.65f), thickness = 1.dp)
                    ReadVoxExploreRow(stringResource(R.string.onb_about_title), onAboutUsClick)
                }
            }

            Spacer(Modifier.height(21.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PremiumSoftLavender, RoundedCornerShape(19.dp))
                    .padding(horizontal = 12.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    stringResource(R.string.app_name),
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = PremiumButtonText,
                    textAlign = TextAlign.Center
                )
                Text(
                    stringResource(R.string.land_footer),
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 10.sp,
                    lineHeight = 18.sp,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
