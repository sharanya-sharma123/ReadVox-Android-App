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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumPink
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun WordHighlightingScreen(
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onPause: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }
    var currentWord by remember { mutableIntStateOf(2) }
    val words = listOf("ReadVox", "helps", "convert", "printed", "text", "into", "clear", "spoken", "audio.")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DocumentFlowHeader(
            icon = Icons.Outlined.AutoStories,
            title = "Word highlighting",
            subtitle = "Follow the reading position as your text is spoken.",
            onBack = onBack
        )

        AuthCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Text("Aa", modifier = Modifier.background(PremiumSoftLavender, RoundedCornerShape(12.dp)).padding(horizontal = 11.dp, vertical = 7.dp), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = PremiumPurpleDark)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Reading preview", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = PremiumText)
                    Text("Sample text · local position", fontFamily = Poppins, fontSize = 10.sp, color = PremiumSubText)
                }
            }

            Text(
                buildAnnotatedString {
                    words.forEachIndexed { index, word ->
                        withStyle(
                            SpanStyle(
                                background = if (index == currentWord) PremiumPink else Color.Transparent,
                                color = PremiumText,
                                fontWeight = if (index == currentWord) FontWeight.Bold else FontWeight.Normal
                            )
                        ) { append("$word ") }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                    .padding(17.dp),
                fontFamily = Poppins,
                fontSize = 18.sp,
                lineHeight = 34.sp
            )

            Row(modifier = Modifier.fillMaxWidth().padding(top = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("SAMPLE POSITION", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, letterSpacing = 0.7.sp, color = PremiumSubText)
                Spacer(Modifier.weight(1f))
                Text("${currentWord + 1} / ${words.size}", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = PremiumPurpleDark)
            }
            LinearProgressIndicator(
                progress = { (currentWord + 1).toFloat() / words.size },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(5.dp),
                color = PremiumPurple,
                trackColor = PremiumSoftLavender
            )
        }

        AuthNotice("The highlighted sentence is a UI sample. Playback uses the existing Reader text and is not synchronized to this sample position.")

        AuthCard {
            Text("Playback controls", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = PremiumText)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { currentWord = (currentWord - 1).coerceAtLeast(0) },
                    enabled = currentWord > 0,
                    shape = RoundedCornerShape(13.dp)
                ) { Text("Previous", fontFamily = Poppins, fontSize = 11.sp, color = PremiumPurpleDark) }

                FilledIconButton(
                    onClick = {
                        isPlaying = !isPlaying
                        if (isPlaying) onPlay() else onPause()
                    },
                    modifier = Modifier.size(54.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = PremiumPurple, contentColor = Color.White)
                ) {
                    Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = if (isPlaying) "Pause playback" else "Play playback", modifier = Modifier.size(29.dp))
                }

                OutlinedButton(
                    onClick = { currentWord = (currentWord + 1).coerceAtMost(words.lastIndex) },
                    enabled = currentWord < words.lastIndex,
                    shape = RoundedCornerShape(13.dp)
                ) { Text("Next", fontFamily = Poppins, fontSize = 11.sp, color = PremiumPurpleDark) }
            }
        }
        Spacer(Modifier.height(3.dp))
    }
}
