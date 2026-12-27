package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.R
import com.example.readvox.data.FirebaseRuntime
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun ForgotPasswordScreen(
    onSendResetLink: (email: String) -> Unit,
    onBack: () -> Unit,
    isLoading: Boolean = false,
    isOnline: Boolean = true,
    isFirebaseConfigured: Boolean = true,
    errorMessage: String? = null,
    successMessage: String? = null,
    initialEmail: String = ""
) {
    var email by remember(initialEmail) { mutableStateOf(initialEmail) }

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
        AuthIntro(Icons.Outlined.LockReset, stringResource(R.string.auth_forgot_title), stringResource(R.string.auth_forgot_subtitle))
        AuthCard {
            Text(stringResource(R.string.auth_password_recovery), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PremiumText)
            Text(
                "We’ll email you a secure Firebase link to reset your password.",
                modifier = Modifier.padding(top = 4.dp, bottom = 18.dp),
                fontFamily = Poppins,
                fontSize = 12.sp,
                color = PremiumSubText
            )

            if (!isFirebaseConfigured) {
                AuthNotice(FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
                Spacer(Modifier.height(12.dp))
            } else if (!isOnline) {
                AuthOfflineBanner("You're offline. Sending a reset email requires an internet connection.")
                Spacer(Modifier.height(12.dp))
            }

            if (!errorMessage.isNullOrBlank()) {
                AuthErrorBanner(errorMessage)
                Spacer(Modifier.height(12.dp))
            }
            if (!successMessage.isNullOrBlank()) {
                AuthSuccessBanner(successMessage)
                Spacer(Modifier.height(12.dp))
            }

            AuthInput(
                label = stringResource(R.string.auth_email_address),
                value = email,
                onValueChange = { email = it },
                placeholder = "you@example.com",
                icon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email
            )
            Spacer(Modifier.height(18.dp))
            AuthPrimaryButton(
                text = "Send Reset Link",
                onClick = { onSendResetLink(email) },
                enabled = isFirebaseConfigured && email.isNotBlank(),
                isLoading = isLoading
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Back to Sign In", fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = PremiumPurpleDark)
            }
        }
        AuthWordmark()
    }
}
