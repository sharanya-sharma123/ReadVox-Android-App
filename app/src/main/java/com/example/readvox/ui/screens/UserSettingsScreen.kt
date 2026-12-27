package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumButtonText
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumPurpleDeep
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink

@Composable
fun UserSettingsScreen(
    onBack: () -> Unit,
    onSpeechSettings: () -> Unit,
    onReadingSettings: () -> Unit,
    onScanHistory: () -> Unit,
    onAccessibility: () -> Unit,
    onProfile: () -> Unit,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    syncStatusLabel: String = "Local only",
    showBackButton: Boolean = true
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showBackButton) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surface
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.primary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
            Text(
                "Settings",
                fontFamily = Poppins,
                fontSize = 25.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(PremiumPurple, PremiumPurpleDark, PremiumPurpleDeep)
                        )
                    )
                    .padding(horizontal = 19.dp, vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Personalize ReadVox",
                        fontFamily = Poppins,
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "Make your reading experience comfortable and yours.",
                        fontFamily = Poppins,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = Color.White.copy(alpha = 0.96f)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .background(com.example.readvox.ui.theme.PremiumPink),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = PremiumButtonText, modifier = Modifier.size(25.dp))
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                SettingsSectionHeading(
                    title = "Preferences",
                    description = "Control how ReadVox works for you."
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsPreferenceRow(
                        title = "Notifications",
                        description = "Receive app notifications.",
                        icon = Icons.Default.Notifications,
                        containerColor = PremiumSoftLavender,
                        borderColor = PremiumBorder,
                        iconBackground = PremiumPurple,
                        iconTint = Color.White,
                        trailing = { UnavailableTag() }
                    )
                    SettingsPreferenceRow(
                        title = "Dark Mode",
                        description = "Choose a darker appearance.",
                        icon = Icons.Default.DarkMode,
                        containerColor = PremiumSoftPink,
                        borderColor = Color(0xFFF5CADD),
                        iconBackground = com.example.readvox.ui.theme.PremiumPink,
                        iconTint = PremiumButtonText,
                        trailing = {
                            Switch(
                                checked = darkMode,
                                onCheckedChange = onDarkModeChange,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = PremiumPurple,
                                    uncheckedThumbColor = PremiumPurple,
                                    uncheckedTrackColor = PremiumSoftLavender,
                                    uncheckedBorderColor = PremiumSoftLavender
                                )
                            )
                        }
                    )
                    SettingsPreferenceRow(
                        title = "Auto Save Documents",
                        description = "Automatically save your documents.",
                        icon = Icons.Default.Description,
                        containerColor = colors.surface,
                        borderColor = PremiumBorder,
                        iconBackground = PremiumPurple,
                        iconTint = Color.White,
                        trailing = { UnavailableTag() }
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                SettingsSectionHeading(
                    title = "More Settings",
                    description = "Manage your reading and account experience."
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsNavigationRow(
                        title = "Speech Settings",
                        description = "Adjust reading speed and voice pitch.",
                        icon = Icons.Default.RecordVoiceOver,
                        containerColor = PremiumSoftLavender,
                        borderColor = PremiumBorder,
                        iconBackground = PremiumPurple,
                        iconTint = Color.White,
                        onClick = onSpeechSettings
                    )
                    SettingsNavigationRow(
                        title = "Reading & Language Settings",
                        description = "Speech language, text size and auto-OCR ($syncStatusLabel).",
                        icon = Icons.Default.GraphicEq,
                        containerColor = colors.surface,
                        borderColor = PremiumBorder,
                        iconBackground = PremiumPurple,
                        iconTint = Color.White,
                        onClick = onReadingSettings
                    )
                    SettingsNavigationRow(
                        title = "Scan History",
                        description = "View and manage saved OCR scans.",
                        icon = Icons.Default.History,
                        containerColor = PremiumSoftLavender,
                        borderColor = PremiumBorder,
                        iconBackground = PremiumPurple,
                        iconTint = Color.White,
                        onClick = onScanHistory
                    )
                    SettingsNavigationRow(
                        title = "Accessibility",
                        description = "Customize your reading experience.",
                        icon = Icons.Default.AccessibilityNew,
                        containerColor = PremiumSoftPink,
                        borderColor = Color(0xFFF5CADD),
                        iconBackground = com.example.readvox.ui.theme.PremiumPink,
                        iconTint = PremiumButtonText,
                        onClick = onAccessibility
                    )
                    SettingsNavigationRow(
                        title = "My Profile",
                        description = "Manage your account and sync status.",
                        icon = Icons.Default.Person,
                        containerColor = colors.surface,
                        borderColor = PremiumBorder,
                        iconBackground = PremiumPurple,
                        iconTint = Color.White,
                        onClick = onProfile
                    )
                }
            }

            Text(
                "ReadVox",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                fontFamily = Poppins,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = PremiumButtonText,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun SettingsSectionHeading(title: String, description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            title,
            fontFamily = Poppins,
            fontSize = 22.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            description,
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsPreferenceRow(
    title: String,
    description: String,
    icon: ImageVector,
    containerColor: Color,
    borderColor: Color,
    iconBackground: Color,
    iconTint: Color,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconBadge(icon = icon, background = iconBackground, tint = iconTint)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                fontFamily = Poppins,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                description,
                fontFamily = Poppins,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        trailing()
    }
}

@Composable
private fun SettingsNavigationRow(
    title: String,
    description: String,
    icon: ImageVector,
    containerColor: Color,
    borderColor: Color,
    iconBackground: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconBadge(icon = icon, background = iconBackground, tint = iconTint)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                fontFamily = Poppins,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                description,
                fontFamily = Poppins,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, background: Color, tint: Color) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun UnavailableTag() {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f)
    ) {
        Text(
            "Not available",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            fontFamily = Poppins,
            fontSize = 9.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
