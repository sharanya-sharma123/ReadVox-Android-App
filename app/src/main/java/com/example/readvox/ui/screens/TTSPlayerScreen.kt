package com.example.readvox.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumPurpleDeep
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun TTSPlayerScreen(
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onRestart: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        DocumentFlowHeader(
            icon = Icons.Outlined.GraphicEq,
            title = "Text to speech",
            subtitle = "Listen to your document with ReadVox.",
            onBack = onBack
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(PremiumPurple, PremiumPurpleDark, PremiumPurpleDeep)))
                    .padding(horizontal = 22.dp, vertical = 25.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(74.dp).background(Color.White.copy(alpha = 0.17f), RoundedCornerShape(23.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.GraphicEq, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                }
                Text(
                    "NOW PLAYING",
                    modifier = Modifier.padding(top = 15.dp),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp,
                    color = Color.White.copy(alpha = 0.82f)
                )
                Text(
                    if (isPlaying) "Reading aloud" else "Ready to listen",
                    modifier = Modifier.padding(top = 5.dp),
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    lineHeight = 29.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    "Playback controls use the existing device Text-to-Speech engine.",
                    modifier = Modifier.padding(top = 6.dp),
                    fontFamily = Poppins,
                    fontSize = 11.sp,
                    lineHeight = 17.sp,
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            isPlaying = true
                            onRestart()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Filled.Replay, contentDescription = "Restart reading", tint = Color.White, modifier = Modifier.size(25.dp))
                    }
                    Spacer(Modifier.size(18.dp))
                    FilledIconButton(
                        onClick = {
                            isPlaying = !isPlaying
                            if (isPlaying) onPlay() else onPause()
                        },
                        modifier = Modifier.size(68.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White, contentColor = PremiumPurpleDark)
                    ) {
                        Icon(
                            if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause reading" else "Play reading",
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    Spacer(Modifier.size(18.dp))
                    IconButton(
                        onClick = {
                            isPlaying = false
                            onPause()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Filled.Pause, contentDescription = "Pause reading", tint = Color.White, modifier = Modifier.size(25.dp))
                    }
                }
            }
        }

        AuthCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.size(42.dp).background(PremiumSoftLavender, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.GraphicEq, contentDescription = null, tint = PremiumPurple, modifier = Modifier.size(23.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Clear, natural speech", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = PremiumText)
                    Text("Your current reading text is spoken aloud by Android TextToSpeech.", fontFamily = Poppins, fontSize = 11.sp, lineHeight = 16.sp, color = PremiumSubText)
                }
            }
        }
        Text(
            "Playback position is managed by the speech engine; this screen does not display a timed progress value.",
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
            fontFamily = Poppins,
            fontSize = 10.sp,
            lineHeight = 15.sp,
            color = PremiumSubText,
            textAlign = TextAlign.Center
        )
    }
}
