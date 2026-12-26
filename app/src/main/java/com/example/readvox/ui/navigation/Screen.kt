package com.example.readvox.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Person
sealed class Screen(val route: String, val title: String, val icon: ImageVector) {

    object Landing : Screen("landing", "Home", Icons.Default.Home)
    object HowItWorks : Screen("how_it_works", "How It Works", Icons.Default.Info)
    object AboutUs : Screen("about_us", "About Us", Icons.Default.Info)
    object AuthChoice : Screen("auth_choice", "Sign In / Sign Up", Icons.Default.Info)
    object Login : Screen("login", "Login", Icons.Default.Info)
    object ForgotPassword : Screen("forgot_password", "Forgot Password", Icons.Default.Info)
    object PasswordReset : Screen("password_reset", "Password Reset", Icons.Default.Info)
    object EmailVerification : Screen("email_verification", "Email Verification", Icons.Default.Info)
    object Registration : Screen("registration", "Registration", Icons.Default.Person)
    object CameraScan : Screen("camera_scan", "Camera Scan", Icons.Default.Home)
    object ImageUpload : Screen("image_upload", "Image Upload", Icons.Default.Home)
    object PDFUpload : Screen("pdf_upload", "PDF Upload", Icons.Default.Home)
    object OCRProcessing : Screen("ocr_processing", "OCR Processing", Icons.Default.AutoAwesome)
    object ExtractedText : Screen("extracted_text", "Extracted Text", Icons.Default.MenuBook)
    object TextEditing : Screen("text_editing", "Text Editing", Icons.Default.MenuBook)
    object MultiLanguage : Screen("multi_language", "Multi Language", Icons.Default.Home)
    object Translation : Screen("translation", "Translation", Icons.Default.Home)
    object ScanHistory : Screen("scan_history", "Scan History", Icons.Default.History)
    object SavedDocuments : Screen("saved_documents", "Saved Documents", Icons.Default.MenuBook)
    object TTSPlayer : Screen("tts_player", "Text to Speech", Icons.Default.MenuBook)
    object WordHighlighting : Screen(
        "word_highlighting",
        "Word Highlighting",
        Icons.Default.MenuBook
    )
    object SpeechSettings : Screen(
        "speech_settings",
        "Speech Settings",
        Icons.Default.Settings
    )
    object Dashboard : Screen(
        "dashboard",
        "Dashboard",
        Icons.Default.Home
    )
    object AISummarization : Screen(
        "ai_summarization",
        "AI Summarization",
        Icons.Default.AutoAwesome
    )
    object Accessibility : Screen(
        "accessibility",
        "Accessibility",
        Icons.Default.Info
    )
    object UserProfile : Screen(
        "user_profile",
        "My Profile",
        Icons.Default.Person
    )
    object UserSettings : Screen(
        "user_settings",
        "User Settings",
        Icons.Default.Settings
    )
    object Features : Screen("features", "Features", Icons.Default.AutoAwesome)
    object Reader : Screen("reader", "Reader", Icons.Default.MenuBook)
    object Recents : Screen("recents", "History", Icons.Default.History)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object About : Screen("about", "About", Icons.Default.Info)
}