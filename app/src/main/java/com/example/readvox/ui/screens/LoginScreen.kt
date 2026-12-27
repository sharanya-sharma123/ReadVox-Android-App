package com.example.readvox.ui.screens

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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
fun LoginScreen(
    onLogin: (email: String, password: String) -> Unit,
    onForgotPassword: () -> Unit,
    onSignUp: () -> Unit,
    onBack: () -> Unit,
    isLoading: Boolean = false,
    isOnline: Boolean = true,
    isFirebaseConfigured: Boolean = true,
    errorMessage: String? = null
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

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
        AuthIntro(Icons.Outlined.Lock, stringResource(R.string.auth_welcome_back), stringResource(R.string.auth_sign_in_journey))

        AuthCard {
            Text(stringResource(R.string.auth_sign_in), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PremiumText)
            Text(stringResource(R.string.auth_enter_details), modifier = Modifier.padding(top = 4.dp, bottom = 17.dp), fontFamily = Poppins, fontSize = 12.sp, color = PremiumSubText)

            if (!isFirebaseConfigured) {
                AuthNotice(FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
                Spacer(Modifier.height(12.dp))
            } else if (!isOnline) {
                AuthOfflineBanner("You're offline. Sign-in requires an internet connection.")
                Spacer(Modifier.height(12.dp))
            }

            if (!errorMessage.isNullOrBlank()) {
                AuthErrorBanner(errorMessage)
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
            Spacer(Modifier.height(13.dp))
            AuthInput(
                label = stringResource(R.string.auth_password),
                value = password,
                onValueChange = { password = it },
                placeholder = stringResource(R.string.auth_enter_password),
                icon = Icons.Outlined.Lock,
                keyboardType = KeyboardType.Password,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = stringResource(if (passwordVisible) R.string.auth_hide_password else R.string.auth_show_password),
                            tint = PremiumSubText
                        )
                    }
                }
            )
            TextButton(onClick = onForgotPassword, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(R.string.auth_forgot_password), fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = PremiumPurpleDark)
            }
            Spacer(Modifier.height(4.dp))
            AuthPrimaryButton(
                text = stringResource(R.string.auth_sign_in),
                onClick = { onLogin(email, password) },
                enabled = isFirebaseConfigured && email.isNotBlank() && password.isNotEmpty(),
                isLoading = isLoading
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 11.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.auth_new_to_readvox), fontFamily = Poppins, fontSize = 12.sp, color = PremiumSubText)
                TextButton(onClick = onSignUp) {
                    Text(stringResource(R.string.auth_create_account), fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = PremiumPurpleDark)
                }
            }
        }
        AuthWordmark()
    }
}
