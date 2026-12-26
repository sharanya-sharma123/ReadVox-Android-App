package com.example.readvox.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumButtonText
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftPink
import com.example.readvox.ui.theme.ReadVoxWelcomeType

@Composable
fun ReadVoxBrandHeader(onSignIn: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(PremiumPurple),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = "ReadVox",
                    tint = Color.White,
                    modifier = Modifier.size(23.dp)
                )
            }
            Column {
                Text("ReadVox", style = ReadVoxWelcomeType.brand, color = MaterialTheme.colorScheme.onBackground)
                Text("SCAN. READ. HEAR IT.", style = ReadVoxWelcomeType.tagline, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Button(
            onClick = onSignIn,
            modifier = Modifier
                .width(77.dp)
                .height(44.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = com.example.readvox.ui.theme.PremiumPink,
                contentColor = PremiumButtonText
            ),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
        ) {
            Text("Sign In", fontSize = 13.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ReadVoxWelcomeArtwork(modifier: Modifier = Modifier) {
    Box(modifier = modifier.height(149.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val centerX = size.width * 0.5f
            val centerY = size.height * 0.51f
            val ringRadius = size.height * 0.42f
            drawCircle(
                color = Color(0x66E9DFFF),
                radius = ringRadius,
                center = androidx.compose.ui.geometry.Offset(centerX, centerY),
                style = Stroke(width = 1.2.dp.toPx())
            )
            drawCircle(
                color = Color(0x55E9DFFF),
                radius = ringRadius * 0.79f,
                center = androidx.compose.ui.geometry.Offset(centerX, centerY),
                style = Stroke(width = 1.dp.toPx())
            )

            val bars = 46
            val startX = 12.dp.toPx()
            val step = (size.width - 24.dp.toPx()) / (bars - 1)
            val baseline = size.height * 0.69f
            for (index in 0 until bars) {
                val progress = index / (bars - 1f)
                val centralEnvelope = (1f - kotlin.math.abs(progress - 0.53f) * 1.55f).coerceIn(0.25f, 1f)
                val pulse = 0.45f + 0.55f * kotlin.math.abs(kotlin.math.sin(index * 0.48f))
                val barHeight = size.height * (0.12f + 0.34f * centralEnvelope * pulse)
                val barColor = if (progress > 0.58f) Color(0x99FFB8D2) else Color(0x99E9DFFF)
                drawRoundRect(
                    color = barColor,
                    topLeft = androidx.compose.ui.geometry.Offset(startX + step * index, baseline - barHeight / 2f),
                    size = androidx.compose.ui.geometry.Size(4.dp.toPx(), barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 91.dp, top = 43.dp)
                .size(95.dp)
                .rotate(-13f)
                .clip(RoundedCornerShape(23.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Description, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(44.dp))
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 166.dp, top = 54.dp)
                .size(76.dp)
                .rotate(-10f)
                .clip(RoundedCornerShape(19.dp))
                .background(com.example.readvox.ui.theme.PremiumPink),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.VolumeUp, contentDescription = null, tint = PremiumButtonText, modifier = Modifier.size(35.dp))
        }
        WelcomeSparkle(Modifier.align(Alignment.TopEnd).padding(end = 46.dp, top = 22.dp).size(19.dp), Color(0xFFFFB8D2))
        WelcomeSparkle(Modifier.align(Alignment.BottomStart).padding(start = 48.dp, bottom = 48.dp).size(15.dp), Color(0xFFE9DFFF))
        WelcomeSparkle(Modifier.align(Alignment.BottomEnd).padding(end = 72.dp, bottom = 21.dp).size(11.dp), Color.White)
    }
}

@Composable
fun ReadVoxReaderHeader(onOpenPdf: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(PremiumPurple),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.GraphicEq, contentDescription = "ReadVox", tint = Color.White, modifier = Modifier.size(23.dp))
            }
            Column {
                Text("ReadVox", style = ReadVoxWelcomeType.brand, color = MaterialTheme.colorScheme.onBackground)
                Text("Your Documents. Your Voice.", fontFamily = ReadVoxWelcomeType.brand.fontFamily, fontSize = 10.sp, lineHeight = 15.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Button(
            onClick = onOpenPdf,
            modifier = Modifier.height(44.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = com.example.readvox.ui.theme.PremiumPink,
                contentColor = PremiumButtonText
            ),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 0.dp)
        ) {
            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(7.dp))
            Text("Open PDF", fontSize = 12.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ReadVoxReaderArtwork(modifier: Modifier = Modifier) {
    Box(modifier = modifier.height(246.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = Color(0x66E9DFFF),
                radius = 89.dp.toPx(),
                center = center,
                style = Stroke(width = 1.2.dp.toPx())
            )
            drawCircle(
                color = Color(0x55E9DFFF),
                radius = 75.dp.toPx(),
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )

            val bars = 46
            val startX = 12.dp.toPx()
            val step = (size.width - 24.dp.toPx()) / (bars - 1)
            val baseline = size.height * 0.59f
            for (index in 0 until bars) {
                val progress = index / (bars - 1f)
                val centralEnvelope = (1f - kotlin.math.abs(progress - 0.53f) * 1.55f).coerceIn(0.25f, 1f)
                val pulse = 0.45f + 0.55f * kotlin.math.abs(kotlin.math.sin(index * 0.48f))
                val barHeight = size.height * (0.09f + 0.28f * centralEnvelope * pulse)
                val barColor = if (progress > 0.58f) Color(0x99FFB8D2) else Color(0x99E9DFFF)
                drawRoundRect(
                    color = barColor,
                    topLeft = androidx.compose.ui.geometry.Offset(startX + step * index, baseline - barHeight / 2f),
                    size = androidx.compose.ui.geometry.Size(4.dp.toPx(), barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 80.dp, top = 75.dp)
                .size(107.dp)
                .rotate(13f)
                .shadow(8.dp, RoundedCornerShape(29.dp))
                .clip(RoundedCornerShape(29.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Description, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(49.dp))
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 188.dp, top = 110.dp)
                .size(66.dp)
                .rotate(-13f)
                .shadow(9.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(com.example.readvox.ui.theme.PremiumPink),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.VolumeUp, contentDescription = null, tint = PremiumButtonText, modifier = Modifier.size(30.dp))
        }
        WelcomeSparkle(Modifier.align(Alignment.TopEnd).padding(end = 64.dp, top = 42.dp).size(25.dp), Color(0xFFFFB8D2))
        WelcomeSparkle(Modifier.align(Alignment.BottomStart).padding(start = 58.dp, bottom = 79.dp).size(22.dp), Color(0xFFE9DFFF))
        WelcomeSparkle(Modifier.align(Alignment.BottomEnd).padding(end = 84.dp, bottom = 61.dp).size(11.dp), Color.White)
    }
}

@Composable
private fun WelcomeSparkle(modifier: Modifier, color: Color) {
    Canvas(modifier = modifier) {
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(center.x, 0f)
            lineTo(center.x + size.width * 0.18f, center.y - size.height * 0.18f)
            lineTo(size.width, center.y)
            lineTo(center.x + size.width * 0.18f, center.y + size.height * 0.18f)
            lineTo(center.x, size.height)
            lineTo(center.x - size.width * 0.18f, center.y + size.height * 0.18f)
            lineTo(0f, center.y)
            lineTo(center.x - size.width * 0.18f, center.y - size.height * 0.18f)
            close()
        }
        drawPath(path, color)
    }
}

@Composable
fun ReadVoxFeatureTile(
    title: String,
    description: String,
    icon: ImageVector,
    background: Color,
    iconBackground: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 150.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = background),
        border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = ReadVoxWelcomeType.featureTitle, color = MaterialTheme.colorScheme.onSurface)
                Text(description, style = ReadVoxWelcomeType.featureBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun ReadVoxExploreRow(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(49.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, modifier = Modifier.weight(1f), fontSize = 13.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        Icon(Icons.Outlined.ArrowForward, contentDescription = null, tint = PremiumPurple, modifier = Modifier.size(19.dp))
    }
}

@Composable
fun ReadVoxSmartFeatureRow(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(PremiumSoftPink)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(PremiumPurple),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Smart Features", style = ReadVoxWelcomeType.featureTitle, color = MaterialTheme.colorScheme.onSurface)
            Text("Explore translation and text summarization.", style = ReadVoxWelcomeType.featureBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ReadVoxWelcomeHero(
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(7.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(PremiumPurple, PremiumPurpleDark, com.example.readvox.ui.theme.PremiumPurpleDeep)
                )
            )
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ReadVoxWelcomeArtwork(Modifier.fillMaxWidth())
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = androidx.compose.ui.text.buildAnnotatedString {
                    append("Scan. Read.\n")
                    pushStyle(androidx.compose.ui.text.SpanStyle(color = com.example.readvox.ui.theme.PremiumPink))
                    append("Hear it.")
                    pop()
                },
                style = ReadVoxWelcomeType.heroTitle,
                color = Color.White
            )
            Text(
                "Turn printed and digital text into speech. Discover a smarter, easier and more accessible way to read.",
                style = ReadVoxWelcomeType.heroBody,
                color = Color.White.copy(alpha = 0.96f)
            )
        }
        Button(
            onClick = onGetStarted,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = com.example.readvox.ui.theme.PremiumPink, contentColor = MaterialTheme.colorScheme.onBackground)
        ) {
            Text("Get Started", fontSize = 14.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(9.dp))
            Icon(Icons.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun ReadVoxExploreCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(com.example.readvox.ui.theme.PrimaryContainerLight, Color(0xFFFAD8ED))))
    ) {
        content()
    }
}
