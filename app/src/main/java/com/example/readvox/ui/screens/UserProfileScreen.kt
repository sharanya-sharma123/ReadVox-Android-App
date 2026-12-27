package com.example.readvox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.data.FirebaseRuntime
import com.example.readvox.model.AuthUser
import com.example.readvox.model.SyncStatus
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumError
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun UserProfileScreen(
    onBack: () -> Unit,
    onSaveProfile: (String) -> Unit,
    onSettings: () -> Unit,
    onSignIn: () -> Unit,
    onLogout: () -> Unit,
    onSendPasswordReset: (String) -> Unit,
    onVerifyEmail: () -> Unit,
    currentUser: AuthUser? = null,
    profileDisplayName: String = "",
    isFirebaseConfigured: Boolean = true,
    isOnline: Boolean = true,
    isLoadingProfile: Boolean = false,
    isSaving: Boolean = false,
    syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    errorMessage: String? = null,
    statusMessage: String? = null
) {
    val resolvedName = profileDisplayName.ifBlank { currentUser?.displayName.orEmpty() }
    var name by remember(resolvedName) { mutableStateOf(resolvedName) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PremiumBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        AuthBackButton(onBack)
        Spacer(Modifier.height(17.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(27.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF9D7BE7), PremiumPurple, Color(0xFF6840B5)))
                    )
                    .padding(23.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(modifier = Modifier.size(82.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Person, contentDescription = "Profile", tint = Color.White, modifier = Modifier.size(45.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    when {
                        currentUser == null -> "Guest Reader"
                        name.isNotBlank() -> name
                        else -> "ReadVox Member"
                    },
                    fontFamily = Poppins,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    currentUser?.email ?: "Not signed in",
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(Modifier.height(11.dp))
                Surface(shape = RoundedCornerShape(50.dp), color = Color.White.copy(alpha = 0.18f)) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.VerifiedUser, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            when {
                                currentUser == null -> "LOCAL SESSION"
                                currentUser.emailVerified -> "VERIFIED · ${syncStatus.label.uppercase()}"
                                else -> "UNVERIFIED · ${syncStatus.label.uppercase()}"
                            },
                            fontFamily = Poppins,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))

        if (!isFirebaseConfigured) {
            AuthNotice(FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
            Spacer(Modifier.height(12.dp))
        } else if (!isOnline) {
            AuthOfflineBanner()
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

        if (currentUser == null) {
            AuthCard {
                Text("Sync across devices", fontFamily = Poppins, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PremiumText)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Sign in or create an account to save your profile, scan history, and reading preferences.",
                    fontFamily = Poppins,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = PremiumSubText
                )
                Spacer(Modifier.height(16.dp))
                AuthPrimaryButton(text = "Sign In / Create Account", onClick = onSignIn)
            }
        } else {
            Text("Personal Information", fontFamily = Poppins, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = PremiumText)
            Spacer(Modifier.height(4.dp))
            Text(
                if (isLoadingProfile) "Loading your profile..." else "Your profile is stored securely in your ReadVox account.",
                fontFamily = Poppins,
                fontSize = 11.sp,
                lineHeight = 17.sp,
                color = PremiumSubText
            )
            Spacer(Modifier.height(13.dp))
            AuthCard {
                ProfileFieldLabel("Full Name", Icons.Outlined.Person)
                Spacer(Modifier.height(7.dp))
                AuthProfileField(value = name, onValueChange = { name = it }, placeholder = "Enter your name")
                Spacer(Modifier.height(16.dp))
                ProfileFieldLabel("Email Address", Icons.Outlined.Email)
                Spacer(Modifier.height(7.dp))
                AuthProfileField(
                    value = currentUser.email,
                    onValueChange = {},
                    placeholder = "Email",
                    readOnly = true
                )
                Spacer(Modifier.height(17.dp))
                AuthPrimaryButton(
                    text = "Save Profile",
                    onClick = { onSaveProfile(name) },
                    enabled = isFirebaseConfigured && name.isNotBlank(),
                    isLoading = isSaving
                )
            }

            if (!currentUser.emailVerified) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onVerifyEmail,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(15.dp),
                    border = BorderStroke(1.dp, PremiumBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PremiumPurpleDark)
                ) {
                    Icon(Icons.Outlined.MarkEmailRead, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Verify Email Address", fontFamily = Poppins, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = { onSendPasswordReset(currentUser.email) },
                enabled = isFirebaseConfigured,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.dp, PremiumBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PremiumPurpleDark)
            ) {
                Icon(Icons.Outlined.LockReset, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Send Password Reset Email", fontFamily = Poppins, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(15.dp),
                border = BorderStroke(1.dp, PremiumError.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PremiumError)
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Log Out", fontFamily = Poppins, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(13.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, PremiumBorder)
        ) {
            Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(43.dp).background(PremiumSoftLavender, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Settings, null, tint = PremiumPurpleDark)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Account Settings", fontFamily = Poppins, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PremiumText)
                    Text("Manage your app preferences", fontFamily = Poppins, fontSize = 10.sp, color = PremiumSubText)
                }
                TextButton(onClick = onSettings) {
                    Text("Open", fontFamily = Poppins, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PremiumPurple)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun ProfileFieldLabel(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = PremiumPurple, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, fontFamily = Poppins, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PremiumText)
    }
}

@Composable
private fun AuthProfileField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    readOnly: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        readOnly = readOnly,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, fontFamily = Poppins, fontSize = 12.sp, color = PremiumSubText.copy(alpha = 0.75f)) },
        singleLine = true,
        shape = RoundedCornerShape(15.dp),
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = Poppins,
            color = if (readOnly) PremiumSubText else PremiumText
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PremiumPurple,
            unfocusedBorderColor = PremiumBorder,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedTextColor = PremiumText,
            unfocusedTextColor = PremiumText,
            cursorColor = PremiumPurple
        )
    )
}
