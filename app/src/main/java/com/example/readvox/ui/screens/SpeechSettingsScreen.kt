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
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun SpeechSettingsScreen(
    onBack: () -> Unit,
    onSave: (Float, Float) -> Unit,
    initialSpeed: Float = 1f,
    initialPitch: Float = 1f,
    syncStatusLabel: String = "Local only"
) {
    var speechRate by remember(initialSpeed) { mutableFloatStateOf(initialSpeed.coerceIn(0.5f, 2.5f)) }
    var pitch by remember(initialPitch) { mutableFloatStateOf(initialPitch.coerceIn(0.5f, 2.0f)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DocumentFlowHeader(
            icon = Icons.Outlined.GraphicEq,
            title = "Speech settings",
            subtitle = "Tune the voice to a comfortable listening pace.",
            onBack = onBack
        )

        SpeechSliderCard(
            title = "Speech speed",
            description = "Adjust how quickly the voice speaks.",
            valueLabel = "${"%.1f".format(speechRate)}×",
            value = speechRate,
            range = 0.5f..2.5f,
            icon = Icons.Outlined.Speed,
            accent = PremiumSoftLavender,
            onValueChange = { speechRate = it }
        )
        SpeechSliderCard(
            title = "Voice pitch",
            description = "Adjust the tone of the voice.",
            valueLabel = "${"%.1f".format(pitch)}×",
            value = pitch,
            range = 0.5f..2f,
            icon = Icons.Outlined.GraphicEq,
            accent = PremiumSoftPink,
            onValueChange = { pitch = it }
        )

        AuthCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Icon(Icons.Outlined.GraphicEq, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(22.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Saved across restarts ($syncStatusLabel)", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = PremiumText)
                    Text("Changes update TextToSpeech immediately and sync with your account when signed in.", fontFamily = Poppins, fontSize = 11.sp, lineHeight = 16.sp, color = PremiumSubText)
                }
            }
        }

        AuthPrimaryButton(
            text = "Save settings",
            onClick = { onSave(speechRate, pitch) }
        )
        Spacer(Modifier.height(3.dp))
    }
}

@Composable
private fun SpeechSliderCard(
    title: String,
    description: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    onValueChange: (Float) -> Unit
) {
    AuthCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            androidx.compose.material3.Surface(shape = RoundedCornerShape(13.dp), color = accent) {
                Icon(icon, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.padding(10.dp).size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = PremiumText)
                Text(description, fontFamily = Poppins, fontSize = 11.sp, lineHeight = 15.sp, color = PremiumSubText)
            }
            Text(valueLabel, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = PremiumPurpleDark)
        }
        Spacer(Modifier.height(12.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = PremiumPurple,
                activeTrackColor = PremiumPurple,
                inactiveTrackColor = PremiumSoftLavender
            )
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${range.start}", fontFamily = Poppins, fontSize = 10.sp, color = PremiumSubText)
            Text("${range.endInclusive}", fontFamily = Poppins, fontSize = 10.sp, color = PremiumSubText)
        }
    }
}
