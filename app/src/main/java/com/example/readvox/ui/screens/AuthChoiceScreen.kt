package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.readvox.R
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
fun AuthChoiceScreen(
    onSignIn: () -> Unit,
    onSignUp: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(PremiumBackground).padding(horizontal = 22.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OnboardingHeader(onBack)
        Spacer(Modifier.height(14.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFFB69AEF), PremiumPurple, Color(0xFF6840B5)))
                ).padding(horizontal = 24.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(84.dp).clip(RoundedCornerShape(27.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.MenuBook, contentDescription = "ReadVox", tint = Color.White, modifier = Modifier.size(47.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text("ReadVox", fontFamily = Poppins, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(stringResource(R.string.onb_tagline), fontFamily = Poppins, fontSize = 10.sp, letterSpacing = 2.sp, color = Color.White.copy(alpha = 0.9f))
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(stringResource(R.string.onb_journey_starts), fontFamily = Poppins, fontSize = 12.sp, color = Color.White)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(stringResource(R.string.onb_welcome), fontFamily = Poppins, fontSize = 25.sp, lineHeight = 33.sp,
            fontWeight = FontWeight.Bold, color = PremiumText, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.onb_signin_or_create),
            fontFamily = Poppins, fontSize = 13.sp, lineHeight = 21.sp, color = PremiumSubText,
            textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 6.dp)
        )
        Spacer(Modifier.height(23.dp))
        Button(
            onClick = onSignIn,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(17.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PremiumPurple),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
        ) {
            Text(stringResource(R.string.auth_sign_in), fontFamily = Poppins, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(9.dp))
            Icon(Icons.Filled.ArrowForward, contentDescription = null)
        }
        Spacer(Modifier.height(13.dp))
        OutlinedButton(
            onClick = onSignUp,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(17.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PremiumPurpleDark),
            border = androidx.compose.foundation.BorderStroke(1.3.dp, PremiumBorder)
        ) {
            Text(stringResource(R.string.auth_create_your_account), fontFamily = Poppins, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier.padding(bottom = 8.dp).background(PremiumSoftLavender.copy(alpha = 0.55f), CircleShape).padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(7.dp).background(PremiumSoftPink, CircleShape))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.onb_accessible_everyone), fontFamily = Poppins, fontSize = 11.sp, color = PremiumSubText)
        }
    }
}

@Composable
internal fun OnboardingHeader(onBack: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        AuthBackButton(onBack)
        Spacer(Modifier.weight(1f))
        Text(stringResource(R.string.app_name), fontFamily = Poppins, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = PremiumPurpleDark)
    }
}
