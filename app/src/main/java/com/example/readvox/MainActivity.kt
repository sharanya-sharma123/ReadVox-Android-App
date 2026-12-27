package com.example.readvox
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.readvox.R
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.lifecycleScope
import com.example.readvox.data.ConnectivityMonitor
import com.example.readvox.data.DataState
import com.example.readvox.data.FileLocalScanStore
import com.example.readvox.data.FirebaseAuthRepository
import com.example.readvox.data.FirebaseAuthUserIdProvider
import com.example.readvox.data.FirebaseRuntime
import com.example.readvox.data.FirestoreScanHistoryRepository
import com.example.readvox.data.FirestoreUserDataRepository
import com.example.readvox.data.LocalPreferencesStore
import com.example.readvox.data.RecentDocsRepository
import java.io.File
import com.example.readvox.model.PdfDocumentData
import com.example.readvox.model.ReadingMode
import com.example.readvox.model.RecentDocument
import com.example.readvox.model.ScanSourceType
import com.example.readvox.model.TtsSettings
import com.example.readvox.ui.state.ReadVoxBackendController
import java.util.Locale
import com.example.readvox.pdf.OcrManager
import com.example.readvox.pdf.PdfManager
import com.example.readvox.ui.navigation.Screen
import com.example.readvox.ui.localization.ProvideReadVoxAppLocale
import com.example.readvox.ui.localization.ReadVoxAppLanguages
import com.example.readvox.ui.localization.appLanguageTagFor
import com.example.readvox.ui.screens.AboutScreen
import com.example.readvox.ui.screens.AboutUsScreen
import com.example.readvox.ui.screens.LandingScreen
import com.example.readvox.ui.screens.FeaturesScreen
import com.example.readvox.ui.screens.ReaderScreen
import com.example.readvox.ui.screens.HowItWorksScreen
import com.example.readvox.ui.screens.RecentsScreen
import com.example.readvox.ui.screens.SettingsScreen
import com.example.readvox.ui.theme.ReadVoxTheme
import com.example.readvox.tts.TtsManager
import kotlinx.coroutines.launch
import com.example.readvox.ui.screens.AuthChoiceScreen
import com.example.readvox.ui.screens.LoginScreen
import com.example.readvox.ui.screens.RegistrationScreen
import com.example.readvox.ui.screens.ForgotPasswordScreen
import com.example.readvox.ui.screens.PasswordResetScreen
import com.example.readvox.ui.screens.EmailVerificationScreen
import com.example.readvox.ui.screens.CameraScanScreen
import com.example.readvox.ui.screens.ImageUploadScreen
import com.example.readvox.ui.screens.PDFUploadScreen
import com.example.readvox.ui.screens.OCRProcessingScreen
import com.example.readvox.ui.screens.ExtractedTextScreen
import com.example.readvox.ui.screens.TextEditingScreen
import com.example.readvox.ui.screens.MultiLanguageScreen
import com.example.readvox.ui.screens.TranslationScreen
import com.example.readvox.ui.screens.ScanHistoryScreen
import com.example.readvox.ui.screens.SavedDocumentsScreen
import com.example.readvox.ui.screens.TTSPlayerScreen
import com.example.readvox.ui.screens.WordHighlightingScreen
import com.example.readvox.ui.screens.SpeechSettingsScreen
import com.example.readvox.ui.screens.UserDashboardScreen
import com.example.readvox.ui.screens.AISummarizationScreen
import com.example.readvox.ui.screens.AccessibilityScreen
import com.example.readvox.ui.screens.UserProfileScreen
import com.example.readvox.ui.screens.UserSettingsScreen
class MainActivity : ComponentActivity() {

    private lateinit var ttsManager: TtsManager
    private lateinit var connectivityMonitor: ConnectivityMonitor
    private lateinit var backendController: ReadVoxBackendController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PdfManager.init(applicationContext)
        FirebaseRuntime.initialize(applicationContext)
        connectivityMonitor = ConnectivityMonitor(applicationContext).also { it.start() }
        backendController = ReadVoxBackendController(
            authRepository = FirebaseAuthRepository(),
            userDataRepository = FirestoreUserDataRepository(
                onlineProvider = { connectivityMonitor.isOnline.value }
            ),
            scanHistoryRepository = FirestoreScanHistoryRepository(
                onlineProvider = { connectivityMonitor.isOnline.value }
            ),
            preferencesCache = LocalPreferencesStore(applicationContext),
            scope = lifecycleScope,
            initialOnline = connectivityMonitor.isOnline.value,
            userIdProvider = FirebaseAuthUserIdProvider(),
            localScanRepository = FileLocalScanStore(File(applicationContext.filesDir, "local_scans"))
        )
        ttsManager = TtsManager(applicationContext)

        setContent {
            val isOnline by connectivityMonitor.isOnline.collectAsState()
            LaunchedEffect(isOnline) {
                backendController.setOnline(isOnline)
            }
            ReadVoxApp(
                ttsManager = ttsManager,
                backendController = backendController
            )
        }
    }

    override fun onDestroy() {
        connectivityMonitor.stop()
        ttsManager.shutdown()
        super.onDestroy()
    }
}

@Composable
fun ReadVoxApp(
    ttsManager: TtsManager,
    backendController: ReadVoxBackendController
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val backendState by backendController.state.collectAsState()

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Landing) }
    val screenHistory = remember { mutableStateListOf<Screen>() }
    val appLanguageTag = backendState.preferences.appLanguageTag
    var pendingAppLanguageTag by remember { mutableStateOf(appLanguageTag) }

    fun navigateTo(destination: Screen) {
        if (destination == currentScreen) return
        if (destination == Screen.Login || destination == Screen.Registration || destination == Screen.ForgotPassword) {
            backendController.clearAuthFeedback()
        }
        if (destination == Screen.UserProfile) {
            backendController.clearProfileFeedback()
        }
        if (destination == Screen.ScanHistory) {
            backendController.clearScanFeedback()
        }

        // Returning to a destination already in history should discard screens above it.
        val destinationIndex = screenHistory.indexOfLast { it == destination }
        if (destinationIndex >= 0) {
            while (screenHistory.size > destinationIndex) {
                screenHistory.removeAt(screenHistory.lastIndex)
            }
        } else {
            screenHistory.add(currentScreen)
        }
        currentScreen = destination
    }

    fun navigateBack(fallback: Screen = Screen.Landing) {
        if (screenHistory.isNotEmpty()) {
            currentScreen = screenHistory.removeAt(screenHistory.lastIndex)
        } else if (currentScreen != fallback) {
            currentScreen = fallback
        }
    }

    fun navigateBackTo(destination: Screen) {
        val destinationIndex = screenHistory.indexOfLast { it == destination }
        if (destinationIndex >= 0) {
            while (screenHistory.size > destinationIndex) {
                screenHistory.removeAt(screenHistory.lastIndex)
            }
        } else {
            screenHistory.clear()
        }
        currentScreen = destination
    }

    fun handleSystemBack() {
        if (currentScreen == Screen.Registration) {
            navigateBackTo(Screen.Login)
        } else if (screenHistory.isNotEmpty()) {
            currentScreen = screenHistory.removeAt(screenHistory.lastIndex)
        } else if (currentScreen != Screen.Landing) {
            // Main tabs have no tab-to-tab history; Back from a tab returns to the app entry.
            screenHistory.clear()
            currentScreen = Screen.Landing
        }
    }

    BackHandler(enabled = currentScreen != Screen.Landing || screenHistory.isNotEmpty()) {
        handleSystemBack()
    }
    LaunchedEffect(currentScreen, appLanguageTag) {
        if (currentScreen == Screen.MultiLanguage) pendingAppLanguageTag = appLanguageTag
    }
    val isDarkMode = backendState.preferences.darkMode
    var pdfDocument by remember { mutableStateOf<PdfDocumentData?>(null) }
    var isLoadingPdf by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("Select a PDF document to begin.") }
    var readingMode by remember { mutableStateOf(ReadingMode.CURRENT_PAGE) }
    var isOcrRunning by remember { mutableStateOf(false) }
    val ttsSettings = remember(backendState.preferences) {
        TtsSettings(
            speed = backendState.preferences.speechSpeed,
            pitch = backendState.preferences.speechPitch,
            languageCode = backendState.preferences.speechLanguageTag,
            autoOcrEnabled = backendState.preferences.autoOcrEnabled,
            fontSizeSp = backendState.preferences.fontSizeSp
        )
    }

    var recentDocuments by remember {
        mutableStateOf(RecentDocsRepository.getRecents(context))
    }

    val ttsState by ttsManager.state.collectAsState()

    // Apply persisted language, speed, and pitch to the TTS engine whenever ready or updated.
    LaunchedEffect(
        ttsState.isReady,
        backendState.preferences.speechSpeed,
        backendState.preferences.speechPitch,
        backendState.preferences.speechLanguageTag
    ) {
        if (ttsState.isReady) {
            ttsManager.setSpeechRate(backendState.preferences.speechSpeed)
            ttsManager.setPitch(backendState.preferences.speechPitch)
            val targetLocale = Locale.forLanguageTag(backendState.preferences.speechLanguageTag)
            if (targetLocale.language.isNotBlank()) {
                ttsManager.setLanguage(targetLocale)
            }
        }
    }

    LaunchedEffect(backendState.scanMessage, backendState.scanError) {
        val latest = backendState.scanError ?: backendState.scanMessage
        if (!latest.isNullOrBlank() && currentScreen == Screen.Reader) {
            statusMessage = latest
        }
    }

    // Open Document Launcher (SAF)
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(uri, takeFlags)
            } catch (_: Exception) {}

            loadPdfFromUri(
                context = context,
                uri = uri,
                initialPageIndex = 0,
                onStart = {
                    isLoadingPdf = true
                    statusMessage = "Loading & parsing PDF document..."
                },
                onSuccess = { loadedDoc ->
                    pdfDocument = loadedDoc
                    isLoadingPdf = false
                    statusMessage = "PDF loaded successfully (${loadedDoc.pageCount} pages)."

                    // Save to recent documents history
                    val recent = RecentDocument(
                        uriString = uri.toString(),
                        fileName = loadedDoc.fileName,
                        fileSizeFormatted = loadedDoc.fileSizeFormatted,
                        pageCount = loadedDoc.pageCount,
                        lastReadPageIndex = 0
                    )
                    RecentDocsRepository.saveOrUpdateRecent(context, recent)
                    recentDocuments = RecentDocsRepository.getRecents(context)
                },
                onError = { err ->
                    isLoadingPdf = false
                    statusMessage = "Could not load PDF: $err"
                }
            )
        }
    }

    ProvideReadVoxAppLocale(appLanguageTag) {
      ReadVoxTheme(darkTheme = isDarkMode) {
        Scaffold(
            bottomBar = {
                if (currentScreen != Screen.Landing) {
                    NavigationBar {
                        listOf(
                            Screen.Reader,
                            Screen.Recents,
                            Screen.UserSettings,
                            Screen.About
                        ).forEach { screen ->
                            NavigationBarItem(
                                selected = (currentScreen == screen),
                                onClick = {
                                    screenHistory.clear()
                                    currentScreen = screen
                                },
                                icon = {
                                    Icon(screen.icon, contentDescription = screen.title)
                                },
                                label = {
                                    Text(
                                        stringResource(
                                            when (screen) {
                                                Screen.Reader -> R.string.nav_reader
                                                Screen.Recents -> R.string.nav_history
                                                Screen.UserSettings -> R.string.nav_settings
                                                else -> R.string.nav_about
                                            }
                                        ),
                                        fontWeight = if (currentScreen == screen)
                                            FontWeight.Bold
                                        else FontWeight.Normal
                                    )
                                }
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when (currentScreen) {

                    is Screen.Landing -> {
                        LandingScreen(
                            onGetStarted = {
                                navigateTo(Screen.Reader)
                            },
                            onSignIn = {
                                navigateTo(Screen.AuthChoice)
                            },
                            onFeaturesClick = {
                                navigateTo(Screen.Features)
                            },
                            onHowItWorksClick = {
                                navigateTo(Screen.HowItWorks)
                            } ,
                            onAboutUsClick = {
                                navigateTo(Screen.AboutUs)
                            },
                            onScanAndExtractClick = {
                                navigateTo(Screen.Reader)
                            },
                            onMultiLanguageClick = {
                                navigateTo(Screen.MultiLanguage)
                            },
                            onTextToSpeechClick = {
                                navigateTo(Screen.Reader)
                            },
                            onAccessibilityClick = {
                                navigateTo(Screen.Accessibility)
                            }
                        )
                    }

                    is Screen.Features -> {
                        FeaturesScreen(
                            onBack = {
                                navigateBack(Screen.Landing)
                            },
                            onGetStarted = {
                                navigateTo(Screen.Reader)
                            }
                        )

            }
                    is Screen.HowItWorks -> {
                        HowItWorksScreen(
                            onBack = {
                                navigateBack(Screen.Landing)
                            },
                            onGetStarted = {
                                navigateTo(Screen.Reader)
                            }
                        )
                    }
                    is Screen.AboutUs -> {
                        AboutUsScreen(
                            onBack = { navigateBack(Screen.Landing) },
                            onGetStarted = { navigateTo(Screen.Reader) }
                        )
                    }
                    is Screen.AuthChoice -> {
                        AuthChoiceScreen(
                            onSignIn = {
                                navigateTo(Screen.Login)
                            },
                            onSignUp = { navigateTo(Screen.Registration) },
                            onBack = {
                                navigateBack(Screen.Landing)
                            }
                        )
                    }
                    is Screen.Login -> {
                        LoginScreen(
                            onLogin = { email, password ->
                                backendController.login(email, password) {
                                    screenHistory.clear()
                                    currentScreen = Screen.Reader
                                }
                            },
                            onForgotPassword = { navigateTo(Screen.ForgotPassword) },
                            onSignUp = { navigateTo(Screen.Registration) },
                            onBack = {
                                navigateBack(Screen.AuthChoice)
                            },
                            isLoading = backendState.isAuthLoading,
                            isOnline = backendState.isOnline,
                            isFirebaseConfigured = backendState.isFirebaseConfigured,
                            errorMessage = backendState.authError
                        )
                    }
                    is Screen.ForgotPassword -> {
                        ForgotPasswordScreen(
                            onSendResetLink = { email ->
                                backendController.sendPasswordReset(email)
                            },
                            onBack = { navigateBack(Screen.Login) },
                            isLoading = backendState.isAuthLoading,
                            isOnline = backendState.isOnline,
                            isFirebaseConfigured = backendState.isFirebaseConfigured,
                            errorMessage = backendState.authError,
                            successMessage = backendState.authMessage,
                            initialEmail = backendState.currentUser?.email.orEmpty()
                        )
                    }
                    is Screen.PasswordReset -> {
                        PasswordResetScreen(
                            onResetPassword = { navigateTo(Screen.Login) },
                            onBack = { navigateBack(Screen.ForgotPassword) }
                        )
                    }
                    is Screen.EmailVerification -> {
                        EmailVerificationScreen(
                            userEmail = backendState.currentUser?.email.orEmpty(),
                            isEmailVerified = backendState.currentUser?.emailVerified == true,
                            onCheckStatus = {
                                backendController.refreshEmailVerification {
                                    screenHistory.clear()
                                    currentScreen = Screen.Reader
                                }
                            },
                            onResendEmail = { backendController.sendEmailVerification() },
                            onContinue = {
                                screenHistory.clear()
                                currentScreen = Screen.Reader
                            },
                            onBack = { navigateBack(Screen.Registration) },
                            isLoading = backendState.isAuthLoading,
                            isOnline = backendState.isOnline,
                            isFirebaseConfigured = backendState.isFirebaseConfigured,
                            errorMessage = backendState.authError,
                            statusMessage = backendState.authMessage
                        )
                    }
                    is Screen.CameraScan -> {
                        CameraScanScreen(
                            onBack = { navigateBack(Screen.Reader) },
                            onCapture = { },
                            onUpload = { }
                        )
                    }
                    is Screen.ImageUpload -> {
                        ImageUploadScreen(
                            onBack = { navigateBack(Screen.CameraScan) },
                            onChooseImage = { },
                            onProcessImage = { }
                        )
                    }
                    is Screen.PDFUpload -> {
                        PDFUploadScreen(
                            onBack = { navigateBack(Screen.ImageUpload) },
                            onChoosePdf = { },
                            onProcessPdf = { }
                        )
                    }
                    is Screen.OCRProcessing -> {
                        OCRProcessingScreen(
                            onBack = { navigateBack(Screen.PDFUpload) },
                            onComplete = { navigateTo(Screen.Reader) }
                        )
                    }
                    is Screen.ExtractedText -> {
                        val activeScan = backendState.activeScanDetail
                        ExtractedTextScreen(
                            onBack = { navigateBack(Screen.ScanHistory) },
                            onEditText = { navigateTo(Screen.TextEditing) },
                            onReadAloud = { textToRead ->
                                if (textToRead.isNotBlank()) {
                                    ttsManager.playText(textToRead)
                                }
                                navigateTo(Screen.Reader)
                            },
                            documentTitle = activeScan?.record?.title,
                            initialText = activeScan?.fullText,
                            syncStatusLabel = activeScan?.record?.syncStatus?.label
                        )
                    }
                    is Screen.TextEditing -> {
                        val activeScan = backendState.activeScanDetail
                        TextEditingScreen(
                            onBack = { navigateBack(Screen.ExtractedText) },
                            onSave = { title, updatedText ->
                                if (activeScan != null) {
                                    backendController.updateActiveScanText(title, updatedText) {
                                        navigateTo(Screen.ExtractedText)
                                    }
                                } else {
                                    backendController.saveScan(
                                        title = title,
                                        sourceType = ScanSourceType.PDF_OCR,
                                        pageCount = 1,
                                        fullText = updatedText
                                    ) {
                                        navigateTo(Screen.ScanHistory)
                                    }
                                }
                            },
                            onReadAloud = { textToRead ->
                                if (textToRead.isNotBlank()) {
                                    ttsManager.playText(textToRead)
                                }
                                navigateTo(Screen.Reader)
                            },
                            initialTitle = activeScan?.record?.title.orEmpty(),
                            initialText = activeScan?.fullText,
                            isSaving = backendState.isSavingScan
                        )
                    }
                    is Screen.MultiLanguage -> {
                        MultiLanguageScreen(
                            onBack = { navigateBack(Screen.TextEditing) },
                            currentLanguage = ReadVoxAppLanguages.firstOrNull { it.languageTag == appLanguageTag }?.displayName ?: "English",
                            onLanguageSelected = { selectedName -> pendingAppLanguageTag = appLanguageTagFor(selectedName) },
                            onContinue = {
                                backendController.updatePreferences { prefs ->
                                    prefs.copy(appLanguageTag = pendingAppLanguageTag)
                                }
                                navigateTo(Screen.Reader)
                            }
                        )
                    }
                    is Screen.Translation -> {
                        TranslationScreen(
                            onBack = { navigateBack(Screen.MultiLanguage) },
                            onTranslate = { },
                            onReadTranslation = { navigateTo(Screen.Reader) }
                        )
                    }
                    is Screen.ScanHistory -> {
                        ScanHistoryScreen(
                            onBack = { navigateBack(Screen.Recents) },
                            onOpenScan = { record ->
                                backendController.openScan(record.id) {
                                    navigateTo(Screen.ExtractedText)
                                }
                            },
                            onDeleteScan = { record ->
                                backendController.deleteScan(record.id)
                            },
                            onSignIn = { navigateTo(Screen.AuthChoice) },
                            scansState = backendState.scansState,
                            isSignedIn = backendState.currentUser != null,
                            isFirebaseConfigured = backendState.isFirebaseConfigured,
                            isOnline = backendState.isOnline,
                            isOpeningScan = backendState.isOpeningScan,
                            errorMessage = backendState.scanError,
                            statusMessage = backendState.scanMessage
                        )
                    }
                    is Screen.SavedDocuments -> {
                        SavedDocumentsScreen(
                            onBack = { navigateBack(Screen.Reader) },
                            onOpenDocument = { navigateTo(Screen.ExtractedText) }
                        )
                    }

                    is Screen.TTSPlayer -> {
                        TTSPlayerScreen(
                            onBack = { navigateBack(Screen.Reader) },

                            onPlay = {
                                pdfDocument?.let { doc ->
                                    val textToRead =
                                        if (readingMode == ReadingMode.ENTIRE_DOCUMENT) {
                                            doc.fullDocumentText
                                        } else {
                                            doc.currentPage?.text ?: ""
                                        }

                                    if (textToRead.isNotBlank()) {
                                        if (ttsState.isPaused) {
                                            ttsManager.resume()
                                        } else {
                                            ttsManager.playText(textToRead)
                                        }
                                    } else {
                                        statusMessage = "No readable text. Please run OCR first."
                                        navigateTo(Screen.Reader)
                                    }
                                }
                            },

                            onPause = {
                                ttsManager.pause()
                            },

                            onRestart = {
                                pdfDocument?.let { doc ->
                                    val textToRead =
                                        if (readingMode == ReadingMode.ENTIRE_DOCUMENT) {
                                            doc.fullDocumentText
                                        } else {
                                            doc.currentPage?.text ?: ""
                                        }

                                    if (textToRead.isNotBlank()) {
                                        ttsManager.playText(textToRead, 0)
                                    }
                                }
                            }
                        )
                    }
                    is Screen.Dashboard -> {
                        UserDashboardScreen(
                            onScanDocument = {
                                navigateTo(Screen.CameraScan)
                            },
                            onUploadPdf = {
                                navigateTo(Screen.PDFUpload)
                            },
                            onHistory = {
                                navigateTo(Screen.ScanHistory)
                            },
                            onSavedDocuments = {
                                navigateTo(Screen.SavedDocuments)
                            },
                            onSettings = {
                                navigateTo(Screen.UserSettings)
                            },
                            onBack = if (screenHistory.isNotEmpty()) ({ navigateBack() }) else null
                        )
                    }
                    is Screen.AISummarization -> {
                        AISummarizationScreen(
                            onBack = {
                                navigateBack(Screen.Reader)
                            },
                            onSummarize = { _ ->
                                statusMessage = "AI summarization is not connected yet."
                            },
                            onReadSummary = {
                                statusMessage = "Generate a summary first."
                            }
                        )
                    }
                    is Screen.UserSettings -> {
                        UserSettingsScreen(
                            onBack = {
                                navigateBack(Screen.Reader)
                            },
                            onSpeechSettings = {
                                navigateTo(Screen.SpeechSettings)
                            },
                            onReadingSettings = {
                                navigateTo(Screen.Settings)
                            },
                            onScanHistory = {
                                navigateTo(Screen.ScanHistory)
                            },
                            onAccessibility = {
                                navigateTo(Screen.Accessibility)
                            },
                            onProfile = {
                                navigateTo(Screen.UserProfile)
                            },
                            darkMode = isDarkMode,
                            onDarkModeChange = { enabled ->
                                backendController.updatePreferences { prefs ->
                                    prefs.copy(darkMode = enabled)
                                }
                            },
                            syncStatusLabel = backendState.preferencesSyncStatus.label,
                            showBackButton = screenHistory.isNotEmpty()
                        )
                    }
                    is Screen.Accessibility -> {
                        AccessibilityScreen(
                            onBack = {
                                navigateBack(Screen.UserSettings)
                            },
                            onReadAloud = {
                                pdfDocument?.let { doc ->
                                    val textToRead =
                                        if (readingMode == ReadingMode.ENTIRE_DOCUMENT) {
                                            doc.fullDocumentText
                                        } else {
                                            doc.currentPage?.text ?: ""
                                        }

                                    if (textToRead.isNotBlank()) {
                                        ttsManager.playText(textToRead)
                                    } else {
                                        statusMessage = "No readable text. Please run OCR first."
                                    }
                                }
                            },
                            onVoiceAssistant = {
                                statusMessage = "Voice assistant is not connected yet."
                            }
                        )
                    }
                    is Screen.UserProfile -> {
                        val profileData = (backendState.profileState as? DataState.Success)?.data
                        val profileSyncStatus = when (val ps = backendState.profileState) {
                            is DataState.Success -> ps.syncMetadata.toSyncStatus(backendState.isOnline)
                            else -> if (backendState.currentUser != null) backendState.preferencesSyncStatus else com.example.readvox.model.SyncStatus.LOCAL_ONLY
                        }
                        UserProfileScreen(
                            onBack = {
                                navigateBack(Screen.UserSettings)
                            },
                            onSaveProfile = { name ->
                                backendController.updateProfile(name)
                            },
                            onSettings = {
                                navigateTo(Screen.UserSettings)
                            },
                            onSignIn = {
                                navigateTo(Screen.AuthChoice)
                            },
                            onLogout = {
                                backendController.logout {
                                    screenHistory.clear()
                                    currentScreen = Screen.Landing
                                }
                            },
                            onSendPasswordReset = { email ->
                                backendController.sendPasswordReset(email)
                            },
                            onVerifyEmail = {
                                navigateTo(Screen.EmailVerification)
                            },
                            currentUser = backendState.currentUser,
                            profileDisplayName = profileData?.displayName.orEmpty(),
                            isFirebaseConfigured = backendState.isFirebaseConfigured,
                            isOnline = backendState.isOnline,
                            isLoadingProfile = backendState.profileState is DataState.Loading,
                            isSaving = backendState.isSavingProfile,
                            syncStatus = profileSyncStatus,
                            errorMessage = backendState.profileError ?: backendState.authError,
                            statusMessage = backendState.profileMessage ?: backendState.authMessage
                        )
                    }
                    is Screen.WordHighlighting -> {
                        WordHighlightingScreen(
                            onBack = { navigateBack(Screen.TTSPlayer) },
                            onPlay = {
                                pdfDocument?.let { doc ->
                                    val textToRead =
                                        if (readingMode == ReadingMode.ENTIRE_DOCUMENT) {
                                            doc.fullDocumentText
                                        } else {
                                            doc.currentPage?.text ?: ""
                                        }

                                    if (textToRead.isNotBlank()) {
                                        ttsManager.playText(textToRead)
                                    }
                                }
                            },
                            onPause = {
                                ttsManager.pause()
                            }
                        )
                    }
                    is Screen.SpeechSettings -> {
                        SpeechSettingsScreen(
                            onBack = { navigateBack(Screen.UserSettings) },
                            onSave = { rate, pitch ->
                                ttsManager.setSpeechRate(rate)
                                ttsManager.setPitch(pitch)
                                backendController.updatePreferences { prefs ->
                                    prefs.copy(speechSpeed = rate, speechPitch = pitch)
                                }
                                navigateBack(Screen.UserSettings)
                            },
                            initialSpeed = backendState.preferences.speechSpeed,
                            initialPitch = backendState.preferences.speechPitch,
                            syncStatusLabel = backendState.preferencesSyncStatus.label
                        )
                    }

                    is Screen.Registration -> {
                        RegistrationScreen(
                            onRegister = { name, email, password, confirmPassword ->
                                backendController.register(name, email, password, confirmPassword) {
                                    navigateTo(Screen.EmailVerification)
                                }
                            },
                            onLogin = { navigateTo(Screen.Login) },
                            onBack = { navigateBackTo(Screen.Login) },
                            isLoading = backendState.isAuthLoading,
                            isOnline = backendState.isOnline,
                            isFirebaseConfigured = backendState.isFirebaseConfigured,
                            errorMessage = backendState.authError
                        )
                    }
                    is Screen.Reader -> {
                        ReaderScreen(
                            pdfDocument = pdfDocument,
                            isLoadingPdf = isLoadingPdf,
                            statusMessage = statusMessage,
                            ttsState = ttsState,
                            readingMode = readingMode,
                            settings = ttsSettings,
                            isOcrRunning = isOcrRunning,
                            onChoosePdf = {
                                pdfPickerLauncher.launch(arrayOf("application/pdf"))
                            },
                            onPreviousPage = {
                                pdfDocument?.let { doc ->
                                    if (doc.currentPageIndex > 0) {
                                        doc.currentPageIndex -= 1
                                        pdfDocument = doc.copy(currentPageIndex = doc.currentPageIndex)
                                        RecentDocsRepository.updateLastReadPage(context, doc.uri.toString(), doc.currentPageIndex)

                                        if (ttsState.isPlaying) {
                                            val newText = if (readingMode == ReadingMode.ENTIRE_DOCUMENT) doc.fullDocumentText else (doc.currentPage?.text ?: "")
                                            ttsManager.playText(newText)
                                        }
                                    }
                                }
                            },
                            onNextPage = {
                                pdfDocument?.let { doc ->
                                    if (doc.currentPageIndex < doc.pageCount - 1) {
                                        doc.currentPageIndex += 1
                                        pdfDocument = doc.copy(currentPageIndex = doc.currentPageIndex)
                                        RecentDocsRepository.updateLastReadPage(context, doc.uri.toString(), doc.currentPageIndex)

                                        if (ttsState.isPlaying) {
                                            val newText = if (readingMode == ReadingMode.ENTIRE_DOCUMENT) doc.fullDocumentText else (doc.currentPage?.text ?: "")
                                            ttsManager.playText(newText)
                                        }
                                    }
                                }
                            },
                            onPageSelected = { pageIndex ->
                                pdfDocument?.let { doc ->
                                    val target = pageIndex.coerceIn(0, doc.pageCount - 1)
                                    doc.currentPageIndex = target
                                    pdfDocument = doc.copy(currentPageIndex = target)
                                    RecentDocsRepository.updateLastReadPage(context, doc.uri.toString(), target)

                                    if (ttsState.isPlaying) {
                                        val newText = if (readingMode == ReadingMode.ENTIRE_DOCUMENT) doc.fullDocumentText else (doc.currentPage?.text ?: "")
                                        ttsManager.playText(newText)
                                    }
                                }
                            },
                            onReadingModeChanged = { mode ->
                                readingMode = mode
                                if (ttsState.isPlaying) {
                                    pdfDocument?.let { doc ->
                                        val newText = if (mode == ReadingMode.ENTIRE_DOCUMENT) doc.fullDocumentText else (doc.currentPage?.text ?: "")
                                        ttsManager.playText(newText)
                                    }
                                }
                            },
                            onRunOcrForCurrentPage = {
                                pdfDocument?.let { doc ->
                                    coroutineScope.launch {
                                        isOcrRunning = true
                                        statusMessage = "Running ML Kit OCR text recognition on page ${doc.currentPageIndex + 1}..."

                                        val result = OcrManager.performOcrOnPdfPage(
                                            context = context,
                                            uri = doc.uri,
                                            pageIndex = doc.currentPageIndex
                                        )

                                        isOcrRunning = false
                                        result.onSuccess { extractedText ->
                                            if (extractedText.isNotBlank()) {
                                                doc.currentPage?.text = extractedText
                                                doc.currentPage?.hasExtractableText = true
                                                doc.currentPage?.isOcrDone = true
                                                pdfDocument = doc.copy()
                                                statusMessage = "OCR successfully extracted ${extractedText.length} characters!"
                                            } else {
                                                statusMessage = "OCR completed, but no text could be recognized on this page."
                                            }
                                        }.onFailure { err ->
                                            statusMessage = "OCR failed: ${err.message}"
                                        }
                                    }
                                }
                            },
                            onPlay = {
                                pdfDocument?.let { doc ->
                                    val textToRead = if (readingMode == ReadingMode.ENTIRE_DOCUMENT) {
                                        doc.fullDocumentText
                                    } else {
                                        doc.currentPage?.text ?: ""
                                    }

                                    if (textToRead.isNotBlank()) {
                                        ttsManager.playText(textToRead)
                                    } else {
                                        statusMessage = "No readable text on this page. Try running OCR."
                                    }
                                }
                            },
                            onPause = { ttsManager.pause() },
                            onResume = { ttsManager.resume() },
                            onStop = { ttsManager.stop() },
                            onSpeedChanged = { speed ->
                                ttsManager.setSpeechRate(speed)
                                backendController.updatePreferences { prefs ->
                                    prefs.copy(speechSpeed = speed)
                                }
                            },
                            onSeekChunk = { chunkIndex ->
                                ttsManager.seekToChunk(chunkIndex)
                            },
                            onSaveToHistory = if (pdfDocument != null) {
                                {
                                    pdfDocument?.let { doc ->
                                        val isWholeDoc = readingMode == ReadingMode.ENTIRE_DOCUMENT
                                        val textToSave = if (isWholeDoc) {
                                            doc.fullDocumentText
                                        } else {
                                            doc.currentPage?.text.orEmpty()
                                        }
                                        val hasOcr = if (isWholeDoc) {
                                            doc.pages.any { it.isOcrDone }
                                        } else {
                                            doc.currentPage?.isOcrDone == true
                                        }
                                        val sourceType = if (hasOcr) {
                                            ScanSourceType.PDF_OCR
                                        } else {
                                            ScanSourceType.PDF_TEXT
                                        }
                                        val title = if (isWholeDoc) {
                                            doc.fileName
                                        } else {
                                            "${doc.fileName} (Page ${doc.currentPageIndex + 1})"
                                        }
                                        backendController.saveScan(
                                            title = title,
                                            sourceType = sourceType,
                                            pageCount = if (isWholeDoc) doc.pageCount else 1,
                                            fullText = textToSave,
                                            languageTag = backendState.preferences.speechLanguageTag
                                        )
                                    }
                                }
                            } else null,
                            isSavingScan = backendState.isSavingScan,
                            onBack = if (screenHistory.isNotEmpty()) ({ navigateBack() }) else null
                        )
                    }

                    is Screen.Recents -> {
                        RecentsScreen(
                            recentDocuments = recentDocuments,
                            onOpenRecent = { uri, pageIndex ->
                                navigateTo(Screen.Reader)
                                loadPdfFromUri(
                                    context = context,
                                    uri = uri,
                                    initialPageIndex = pageIndex,
                                    onStart = {
                                        isLoadingPdf = true
                                        statusMessage = "Reopening recent PDF..."
                                    },
                                    onSuccess = { loadedDoc ->
                                        pdfDocument = loadedDoc
                                        isLoadingPdf = false
                                        statusMessage = "Resumed document at Page ${pageIndex + 1}."
                                    },
                                    onError = { err ->
                                        isLoadingPdf = false
                                        statusMessage = "Could not reopen PDF: $err"
                                    }
                                )
                            },
                            onClearHistory = {
                                RecentDocsRepository.clearAll(context)
                                recentDocuments = emptyList()
                            },
                            onOpenScanHistory = {
                                navigateTo(Screen.ScanHistory)
                            }
                        )
                    }

                    is Screen.Settings -> {
                        SettingsScreen(
                            ttsState = ttsState,
                            availableLanguages = ttsManager.getAvailableLanguages(),
                            settings = ttsSettings,
                            onSpeedChange = { rate ->
                                ttsManager.setSpeechRate(rate)
                                backendController.updatePreferences { prefs ->
                                    prefs.copy(speechSpeed = rate)
                                }
                            },
                            onPitchChange = { pitch ->
                                ttsManager.setPitch(pitch)
                                backendController.updatePreferences { prefs ->
                                    prefs.copy(speechPitch = pitch)
                                }
                            },
                            onLanguageChange = { locale ->
                                ttsManager.setLanguage(locale)
                                backendController.updatePreferences { prefs ->
                                    prefs.copy(speechLanguageTag = locale.toLanguageTag())
                                }
                            },
                            onFontSizeChange = { size ->
                                backendController.updatePreferences { prefs ->
                                    prefs.copy(fontSizeSp = size)
                                }
                            },
                            onAutoOcrToggle = { enabled ->
                                backendController.updatePreferences { prefs ->
                                    prefs.copy(autoOcrEnabled = enabled)
                                }
                            },
                            syncStatusLabel = backendState.preferencesSyncStatus.label,
                            onBack = if (screenHistory.isNotEmpty()) ({ navigateBack() }) else null
                        )
                    }

                    is Screen.About -> {
                        AboutScreen()
                    }
                }
            }
        }
      }
    }
}

private fun loadPdfFromUri(
    context: android.content.Context,
    uri: Uri,
    initialPageIndex: Int,
    onStart: () -> Unit,
    onSuccess: (PdfDocumentData) -> Unit,
    onError: (String) -> Unit
) {
    onStart()
    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main).launch {
        val result = PdfManager.loadPdf(context, uri)
        result.onSuccess { docData ->
            docData.currentPageIndex = initialPageIndex.coerceIn(0, docData.pageCount - 1)
            onSuccess(docData)
        }.onFailure { err ->
            onError(err.localizedMessage ?: err.message ?: "Unknown PDF error")
        }
    }
}
