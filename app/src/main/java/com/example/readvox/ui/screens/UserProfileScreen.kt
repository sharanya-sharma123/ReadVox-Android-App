package com.example.readvox.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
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
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBackground
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumText

@Composable
fun UserProfileScreen(
    onBack: () -> Unit,
    onSaveProfile: (String, String) -> Unit,
    onSettings: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().background(PremiumBackground).verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        AuthBackButton(onBack)
        Spacer(Modifier.height(17.dp))
        Card(
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(27.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFF9D7BE7), PremiumPurple, Color(0xFF6840B5)))
                ).padding(23.dp), horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(modifier = Modifier.size(82.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Person, contentDescription = "Profile", tint = Color.White, modifier = Modifier.size(45.dp))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(name.ifBlank { "Your Name" }, fontFamily = Poppins, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(4.dp))
                Text("ReadVox Member", fontFamily = Poppins, fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
                Spacer(Modifier.height(11.dp))
                Surface(shape = RoundedCornerShape(50.dp), color = Color.White.copy(alpha = 0.18f)) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.VerifiedUser, null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PERSONAL ACCOUNT", fontFamily = Poppins, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
        Spacer(Modifier.height(21.dp))
        Text("Personal Information", fontFamily = Poppins, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = PremiumText)
        Spacer(Modifier.height(4.dp))
        Text("Profile details are a local preview and are not stored in an account.", fontFamily = Poppins,
            fontSize = 11.sp, lineHeight = 17.sp, color = PremiumSubText)
        Spacer(Modifier.height(13.dp))
        AuthCard {
            ProfileFieldLabel("Full Name", Icons.Outlined.Person)
            Spacer(Modifier.height(7.dp))
            AuthProfileField(value = name, onValueChange = { name = it }, placeholder = "Enter your name")
            Spacer(Modifier.height(16.dp))
            ProfileFieldLabel("Email Address", Icons.Outlined.Email)
            Spacer(Modifier.height(7.dp))
            AuthProfileField(value = email, onValueChange = { email = it }, placeholder = "Enter your email")
            Spacer(Modifier.height(17.dp))
            AuthPrimaryButton(text = "Save Profile", onClick = { onSaveProfile(name, email) })
        }
        Spacer(Modifier.height(13.dp))
        AuthNotice("Saving calls the existing in-app callback. Profile details are not persisted by a backend or account service.")
        Spacer(Modifier.height(13.dp))
        Card(
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, PremiumBorder)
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
private fun AuthProfileField(value: String, onValueChange: (String) -> Unit, placeholder: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, fontFamily = Poppins, fontSize = 12.sp, color = PremiumSubText.copy(alpha = 0.75f)) },
        singleLine = true,
        shape = RoundedCornerShape(15.dp),
        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = Poppins, color = PremiumText),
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
