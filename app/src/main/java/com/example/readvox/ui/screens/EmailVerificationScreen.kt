package com.example.readvox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.data.FirebaseRuntime
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun EmailVerificationScreen(
    userEmail: String,
    isEmailVerified: Boolean,
    onCheckStatus: () -> Unit,
    onResendEmail: () -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
    isLoading: Boolean = false,
    isOnline: Boolean = true,
    isFirebaseConfigured: Boolean = true,
    errorMessage: String? = null,
    statusMessage: String? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground)
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 22.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AuthBackButton(onBack)
        AuthIntro(
            Icons.Outlined.MarkEmailRead,
            if (isEmailVerified) "Email verified" else "Verify your email",
            if (userEmail.isNotBlank()) "We sent a verification link to $userEmail." else "Open the verification link sent to your email."
        )
        AuthCard {
            Text(
                "Email verification",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = PremiumText
            )
            Text(
                if (isEmailVerified) {
                    "Your email address is confirmed. You can continue reading with ReadVox."
                } else {
                    "Click the link in your inbox, then tap the button below to confirm your account."
                },
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                fontFamily = Poppins,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = PremiumSubText
            )

            if (!isFirebaseConfigured) {
                AuthNotice(FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
                Spacer(Modifier.height(12.dp))
            } else if (!isOnline) {
                AuthOfflineBanner("You're offline. Checking or resending verification requires an internet connection.")
                Spacer(Modifier.height(12.dp))
            }

            if (!errorMessage.isNullOrBlank()) {
                AuthErrorBanner(errorMessage)
                Spacer(Modifier.height(12.dp))
            }
            if (!statusMessage.isNullOrBlank()) {
                AuthSuccessBanner(statusMessage)
                Spacer(Modifier.height(12.dp))
            }

            if (isEmailVerified) {
                AuthPrimaryButton("Continue to Reader", onContinue)
            } else {
                AuthPrimaryButton(
                    text = "I’ve verified — check status",
                    onClick = onCheckStatus,
                    enabled = isFirebaseConfigured,
                    isLoading = isLoading
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onResendEmail,
                    enabled = isFirebaseConfigured && !isLoading,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(1.dp, PremiumBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PremiumPurpleDark)
                ) {
                    Text("Resend verification email", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(onClick = onContinue) {
                        Text("Continue for now", fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = PremiumSubText)
                    }
                }
            }
        }
        Text(
            "Check your spam folder if you don’t see the email within a minute.",
            modifier = Modifier.padding(start = 12.dp, top = 15.dp, end = 12.dp),
            fontFamily = Poppins,
            fontSize = 11.sp,
            color = PremiumSubText,
            textAlign = TextAlign.Center
        )
        AuthWordmark()
    }
}
