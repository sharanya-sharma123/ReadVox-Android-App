package com.example.readvox.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.readvox.ui.theme.Poppins
import com.example.readvox.ui.theme.PremiumBorder
import com.example.readvox.ui.theme.PremiumError
import com.example.readvox.ui.theme.PremiumPurple
import com.example.readvox.ui.theme.PremiumPurpleDark
import com.example.readvox.ui.theme.PremiumSoftLavender
import com.example.readvox.ui.theme.PremiumSoftPink
import com.example.readvox.ui.theme.PremiumSubText
import com.example.readvox.ui.theme.PremiumSuccess
import com.example.readvox.ui.theme.PremiumText
import com.example.readvox.ui.theme.PremiumWarning
import com.example.readvox.R

@Composable
internal fun AuthBackButton(onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = PremiumPurpleDark)
        }
        Text(stringResource(R.string.back), fontFamily = Poppins, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = PremiumPurpleDark)
    }
}

@Composable
internal fun AuthIntro(icon: ImageVector, title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(70.dp)
                .background(
                    Brush.linearGradient(listOf(PremiumSoftLavender, PremiumSoftPink, Color(0xFFDCCBFF))),
                    RoundedCornerShape(23.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(15.dp))
        Text(title, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 27.sp, lineHeight = 35.sp, color = PremiumText)
        Spacer(Modifier.height(5.dp))
        Text(
            subtitle,
            modifier = Modifier.padding(horizontal = 12.dp),
            fontFamily = Poppins,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = PremiumSubText
        )
    }
}

@Composable
internal fun AuthCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, PremiumBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(20.dp), content = content)
    }
}

@Composable
internal fun AuthInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(label, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = PremiumText)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, fontFamily = Poppins, fontSize = 13.sp, color = PremiumSubText.copy(alpha = 0.75f)) },
            leadingIcon = { Icon(icon, contentDescription = null, tint = PremiumPurple) },
            trailingIcon = trailingIcon,
            singleLine = true,
            shape = RoundedCornerShape(15.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = visualTransformation,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = Poppins, color = PremiumText),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PremiumPurple,
                unfocusedBorderColor = PremiumBorder,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                cursorColor = PremiumPurple,
                focusedTextColor = PremiumText,
                unfocusedTextColor = PremiumText
            )
        )
    }
}

@Composable
internal fun AuthPrimaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = Modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PremiumPurple,
            contentColor = Color.White,
            disabledContainerColor = PremiumBorder,
            disabledContentColor = PremiumSubText
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
        } else {
            Text(text, fontFamily = Poppins, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

@Composable
internal fun StatusBanner(
    text: String,
    icon: ImageVector,
    backgroundColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            fontFamily = Poppins,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            color = PremiumText
        )
    }
}

@Composable
internal fun AuthErrorBanner(text: String, modifier: Modifier = Modifier) {
    StatusBanner(
        text = text,
        icon = Icons.Filled.ErrorOutline,
        backgroundColor = PremiumError.copy(alpha = 0.14f),
        accentColor = PremiumError,
        modifier = modifier
    )
}

@Composable
internal fun AuthSuccessBanner(text: String, modifier: Modifier = Modifier) {
    StatusBanner(
        text = text,
        icon = Icons.Filled.CheckCircle,
        backgroundColor = PremiumSuccess.copy(alpha = 0.16f),
        accentColor = PremiumSuccess,
        modifier = modifier
    )
}

@Composable
internal fun AuthOfflineBanner(
    text: String = "You're offline. Cached data is available and changes will sync when reconnected.",
    modifier: Modifier = Modifier
) {
    StatusBanner(
        text = text,
        icon = Icons.Filled.CloudOff,
        backgroundColor = PremiumWarning.copy(alpha = 0.18f),
        accentColor = PremiumPurpleDark,
        modifier = modifier
    )
}

@Composable
internal fun AuthNotice(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PremiumSoftLavender.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(modifier = Modifier.size(21.dp).background(PremiumSoftPink, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = PremiumPurpleDark, modifier = Modifier.size(14.dp))
        }
        Text(text, modifier = Modifier.weight(1f), fontFamily = Poppins, fontSize = 11.sp, lineHeight = 16.sp, color = PremiumSubText)
    }
}

@Composable
internal fun AuthWordmark() {
    Text(
        "READVOX  •  SCAN. READ. HEAR IT.",
        modifier = Modifier.fillMaxWidth().padding(top = 17.dp, bottom = 8.dp),
        fontFamily = Poppins,
        fontSize = 10.sp,
        letterSpacing = 0.55.sp,
        color = PremiumSubText.copy(alpha = 0.8f),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center
    )
}
