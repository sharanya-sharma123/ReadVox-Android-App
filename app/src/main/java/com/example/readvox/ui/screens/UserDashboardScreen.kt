package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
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
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun UserDashboardScreen(
    onScanDocument: () -> Unit,
    onUploadPdf: () -> Unit,
    onHistory: () -> Unit,
    onSavedDocuments: () -> Unit,
    onSettings: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier.fillMaxSize().background(PremiumBackground).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        if (onBack != null) {
            AuthBackButton(onBack)
            Spacer(Modifier.height(8.dp))
        }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("ReadVox", fontFamily = Poppins, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = PremiumPurpleDark)
                Text("YOUR SMART READING SPACE", fontFamily = Poppins, fontSize = 9.sp,
                    letterSpacing = 1.25.sp, color = PremiumSubText)
            }
            Surface(onClick = onSettings, shape = RoundedCornerShape(15.dp), color = PremiumSoftLavender) {
                Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = PremiumPurpleDark)
                }
            }
        }
        Spacer(Modifier.height(25.dp))
        Text("Hello, Reader!", fontFamily = Poppins, fontSize = 25.sp, lineHeight = 33.sp,
            fontWeight = FontWeight.Bold, color = PremiumText)
        Spacer(Modifier.height(5.dp))
        Text("What would you like to read today?", fontFamily = Poppins, fontSize = 13.sp, color = PremiumSubText)
        Spacer(Modifier.height(19.dp))
        Card(
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(27.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFFAA8BED), PremiumPurple, Color(0xFF6840B5)))
                ).padding(21.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(23.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("YOUR READING COMPANION", fontFamily = Poppins, fontSize = 9.sp,
                        letterSpacing = 1.1.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.9f))
                }
                Spacer(Modifier.height(17.dp))
                Text("Make your documents speak!", fontFamily = Poppins, fontSize = 22.sp,
                    lineHeight = 29.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(7.dp))
                Text("Scan, extract and listen to your documents with ease.", fontFamily = Poppins,
                    fontSize = 12.sp, lineHeight = 19.sp, color = Color.White.copy(alpha = 0.92f))
                Spacer(Modifier.height(18.dp))
                Button(onClick = onScanDocument, shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = PremiumPurpleDark)) {
                    Text("Start Scanning", fontFamily = Poppins, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(7.dp))
                    Icon(Icons.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Quick Actions", fontFamily = Poppins, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = PremiumText)
        Spacer(Modifier.height(11.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            DashboardFeatureCard("Scan Document", "Capture text", Icons.Outlined.CameraAlt, Modifier.weight(1f), onScanDocument)
            DashboardFeatureCard("Upload PDF", "Read documents", Icons.Outlined.PictureAsPdf, Modifier.weight(1f), onUploadPdf)
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            DashboardFeatureCard("Scan History", "Recent activity", Icons.Outlined.History, Modifier.weight(1f), onHistory)
            DashboardFeatureCard("Saved Files", "Your library", Icons.Outlined.BookmarkBorder, Modifier.weight(1f), onSavedDocuments)
        }
        Spacer(Modifier.height(17.dp))
        Card(
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(21.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder)
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(47.dp).background(PremiumSoftPink, RoundedCornerShape(15.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Headphones, null, tint = PremiumPurpleDark, modifier = Modifier.size(25.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Your Reading Assistant", fontFamily = Poppins, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PremiumText)
                    Spacer(Modifier.height(4.dp))
                    Text("Turn written text into an enjoyable listening experience.", fontFamily = Poppins,
                        fontSize = 11.sp, lineHeight = 17.sp, color = PremiumSubText)
                }
            }
        }
        Spacer(Modifier.height(13.dp))
        Surface(onClick = onSettings, shape = RoundedCornerShape(17.dp), color = PremiumSoftLavender, border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder)) {
            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Settings, null, tint = PremiumPurpleDark)
                Spacer(Modifier.width(11.dp))
                Text("Personalize your experience", fontFamily = Poppins, fontSize = 12.sp,
                    fontWeight = FontWeight.Medium, color = PremiumText, modifier = Modifier.weight(1f))
                Icon(Icons.Outlined.ArrowForward, null, tint = PremiumPurpleDark, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun DashboardFeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(137.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(21.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.Center) {
            Box(Modifier.size(40.dp).background(PremiumSoftLavender, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(title, fontFamily = Poppins, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PremiumText)
            Text(subtitle, fontFamily = Poppins, fontSize = 10.sp, color = PremiumSubText)
        }
    }
}
