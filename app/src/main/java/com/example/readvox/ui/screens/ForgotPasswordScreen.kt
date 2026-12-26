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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.readvox.R
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun ForgotPasswordScreen(
    onSendCode: () -> Unit,
    onBack: () -> Unit
) {
    var email by remember { mutableStateOf("") }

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
            Text(stringResource(R.string.auth_reset_steps), modifier = Modifier.padding(top = 4.dp, bottom = 18.dp), fontFamily = Poppins, fontSize = 12.sp, color = PremiumSubText)
            AuthInput(
                label = stringResource(R.string.auth_email_address),
                value = email,
                onValueChange = { email = it },
                placeholder = "you@example.com",
                icon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email
            )
            Spacer(Modifier.height(18.dp))
            AuthPrimaryButton(stringResource(R.string.auth_continue), onSendCode)
            Spacer(Modifier.height(13.dp))
            AuthNotice(stringResource(R.string.auth_recovery_preview))
        }
        AuthWordmark()
    }
}
