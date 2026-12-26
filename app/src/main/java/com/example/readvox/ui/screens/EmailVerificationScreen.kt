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
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.readvox.R
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun EmailVerificationScreen(
    onVerify: () -> Unit,
    onResendCode: () -> Unit,
    onBack: () -> Unit
) {
    var otp by remember { mutableStateOf("") }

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
        AuthIntro(Icons.Outlined.MarkEmailRead, stringResource(R.string.auth_verify_email), stringResource(R.string.auth_verification_preview))
        AuthCard {
            Text(stringResource(R.string.auth_email_verification), fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PremiumText)
            Text(
                stringResource(R.string.auth_enter_six_digits),
                modifier = Modifier.padding(top = 4.dp, bottom = 18.dp),
                fontFamily = Poppins,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = PremiumSubText
            )
            AuthInput(
                label = stringResource(R.string.auth_verification_code),
                value = otp,
                onValueChange = { value ->
                    if (value.length <= 6 && value.all(Char::isDigit)) otp = value
                },
                placeholder = "000000",
                icon = Icons.Outlined.Email,
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
            )
            Spacer(Modifier.height(18.dp))
            AuthPrimaryButton(stringResource(R.string.auth_verify_email_action), onVerify, enabled = otp.length == 6)
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.auth_no_code), fontFamily = Poppins, fontSize = 12.sp, color = PremiumSubText)
                TextButton(onClick = onResendCode, enabled = false) {
                    Text(stringResource(R.string.auth_resend_unavailable), fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = PremiumPurpleDark)
                }
            }
            AuthNotice(stringResource(R.string.auth_email_verification_preview))
        }
        Text(
            stringResource(R.string.auth_keep_screen_open),
            modifier = Modifier.padding(
                start = 12.dp,
                top = 15.dp,
                end = 12.dp
            ),
            fontFamily = Poppins,
            fontSize = 11.sp,
            color = PremiumSubText,
            textAlign = TextAlign.Center
        )
        AuthWordmark()
    }
}
