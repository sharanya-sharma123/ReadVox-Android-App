package com.example.readvox.ui.state

import com.example.readvox.data.AuthRepository
import com.example.readvox.data.DataState
import com.example.readvox.data.FirebaseRuntime
import com.example.readvox.data.PreferencesCache
import com.example.readvox.data.ScanHistoryRepository
import com.example.readvox.data.UserDataRepository
import com.example.readvox.model.AuthUser
import com.example.readvox.model.ScanDetail
import com.example.readvox.model.ScanRecord
import com.example.readvox.model.ScanSourceType
import com.example.readvox.model.SyncStatus
import com.example.readvox.model.UserPreferences
import com.example.readvox.model.UserProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BackendUiState(
    val isFirebaseConfigured: Boolean = false,
    val isOnline: Boolean = true,
    val isAuthLoading: Boolean = false,
    val currentUser: AuthUser? = null,
    val authError: String? = null,
    val authMessage: String? = null,
    val passwordResetSentTo: String? = null,
    val profileState: DataState<UserProfile?> = DataState.Idle,
    val isSavingProfile: Boolean = false,
    val profileMessage: String? = null,
    val profileError: String? = null,
    val preferences: UserPreferences = UserPreferences(),
    val preferencesSyncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
    val scansState: DataState<List<ScanRecord>> = DataState.Idle,
    val isSavingScan: Boolean = false,
    val scanMessage: String? = null,
    val scanError: String? = null,
    val activeScanDetail: ScanDetail? = null,
    val isOpeningScan: Boolean = false
)

class ReadVoxBackendController(
    private val authRepository: AuthRepository,
    private val userDataRepository: UserDataRepository,
    private val scanHistoryRepository: ScanHistoryRepository,
    private val preferencesCache: PreferencesCache,
    private val scope: CoroutineScope,
    initialOnline: Boolean = true
) {
    private val _state = MutableStateFlow(
        BackendUiState(
            isFirebaseConfigured = authRepository.isConfigured,
            isOnline = initialOnline,
            currentUser = authRepository.currentUser,
            preferences = preferencesCache.load(),
            preferencesSyncStatus = if (authRepository.currentUser != null) SyncStatus.SYNCED else SyncStatus.LOCAL_ONLY
        )
    )
    val state: StateFlow<BackendUiState> = _state.asStateFlow()

    private var userDataJob: Job? = null
    private var observedUid: String? = null

    init {
        if (authRepository.isConfigured) {
            scope.launch {
                authRepository.authState.collect { user ->
                    val previousUid = observedUid
                    _state.update {
                        it.copy(
                            currentUser = user,
                            preferencesSyncStatus = when {
                                user == null -> SyncStatus.LOCAL_ONLY
                                !it.isOnline -> SyncStatus.OFFLINE_CACHE
                                else -> it.preferencesSyncStatus
                            }
                        )
                    }
                    if (user?.uid != previousUid) {
                        observedUid = user?.uid
                        restartUserObservers(user)
                    }
                }
            }
        }
    }

    fun setOnline(isOnline: Boolean) {
        _state.update { current ->
            val updatedPrefStatus = when {
                current.currentUser == null -> SyncStatus.LOCAL_ONLY
                current.preferencesSyncStatus == SyncStatus.PENDING_SYNC -> SyncStatus.PENDING_SYNC
                !isOnline -> SyncStatus.OFFLINE_CACHE
                else -> SyncStatus.SYNCED
            }
            current.copy(isOnline = isOnline, preferencesSyncStatus = updatedPrefStatus)
        }
    }

    private fun restartUserObservers(user: AuthUser?) {
        userDataJob?.cancel()
        if (user == null) {
            _state.update {
                it.copy(
                    profileState = DataState.Idle,
                    scansState = DataState.Idle,
                    activeScanDetail = null,
                    profileError = null,
                    profileMessage = null,
                    scanError = null,
                    scanMessage = null,
                    preferencesSyncStatus = SyncStatus.LOCAL_ONLY
                )
            }
            return
        }

        userDataJob = scope.launch {
            launch {
                userDataRepository.observeProfile(user.uid).collect { profileState ->
                    _state.update { it.copy(profileState = profileState) }
                }
            }
            launch {
                userDataRepository.observePreferences(user.uid).collect { prefsState ->
                    when (prefsState) {
                        is DataState.Success -> {
                            val remote = prefsState.data?.clamped()
                            if (remote != null) {
                                val syncStatus = prefsState.syncMetadata.toSyncStatus(_state.value.isOnline)
                                preferencesCache.save(remote)
                                _state.update {
                                    it.copy(
                                        preferences = remote,
                                        preferencesSyncStatus = syncStatus
                                    )
                                }
                            } else if (!prefsState.syncMetadata.isFromCache) {
                                // New user doc does not exist on server yet; seed with local preferences.
                                val currentLocal = _state.value.preferences
                                scope.launch {
                                    userDataRepository.savePreferences(user.uid, currentLocal)
                                }
                            }
                        }
                        is DataState.Error -> {
                            _state.update {
                                it.copy(preferencesSyncStatus = SyncStatus.FAILED)
                            }
                        }
                        else -> Unit
                    }
                }
            }
            launch {
                scanHistoryRepository.observeScans(user.uid).collect { scansState ->
                    _state.update { it.copy(scansState = scansState) }
                }
            }
        }
    }

    fun register(
        displayName: String,
        email: String,
        password: String,
        confirmPassword: String,
        onSuccess: (AuthUser) -> Unit
    ) {
        if (!ensureConfigured()) return
        if (password != confirmPassword) {
            _state.update { it.copy(authError = "Passwords do not match.", authMessage = null) }
            return
        }
        scope.launch {
            _state.update { it.copy(isAuthLoading = true, authError = null, authMessage = null) }
            val result = authRepository.register(displayName, email, password)
            result.onSuccess { user ->
                // Best-effort initial Firestore profile and preference sync (queued offline by Firestore).
                userDataRepository.createInitialProfile(
                    UserProfile(
                        uid = user.uid,
                        displayName = user.displayName,
                        email = user.email,
                        emailVerified = user.emailVerified
                    )
                )
                userDataRepository.savePreferences(user.uid, _state.value.preferences)
                _state.update {
                    it.copy(
                        isAuthLoading = false,
                        currentUser = user,
                        authMessage = "Account created! A verification link has been sent to ${user.email}."
                    )
                }
                onSuccess(user)
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isAuthLoading = false,
                        authError = err.message ?: "Registration failed."
                    )
                }
            }
        }
    }

    fun login(email: String, password: String, onSuccess: (AuthUser) -> Unit) {
        if (!ensureConfigured()) return
        scope.launch {
            _state.update { it.copy(isAuthLoading = true, authError = null, authMessage = null) }
            val result = authRepository.login(email, password)
            result.onSuccess { user ->
                _state.update {
                    it.copy(
                        isAuthLoading = false,
                        currentUser = user,
                        authMessage = "Signed in as ${user.email}."
                    )
                }
                onSuccess(user)
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isAuthLoading = false,
                        authError = err.message ?: "Sign-in failed."
                    )
                }
            }
        }
    }

    fun logout(onComplete: () -> Unit = {}) {
        scope.launch {
            _state.update { it.copy(isAuthLoading = true, authError = null, authMessage = null) }
            authRepository.logout()
            _state.update {
                it.copy(
                    isAuthLoading = false,
                    currentUser = null,
                    authMessage = "Signed out."
                )
            }
            onComplete()
        }
    }

    fun sendPasswordReset(email: String) {
        if (!ensureConfigured()) return
        scope.launch {
            _state.update {
                it.copy(
                    isAuthLoading = true,
                    authError = null,
                    authMessage = null,
                    passwordResetSentTo = null
                )
            }
            authRepository.sendPasswordResetEmail(email)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isAuthLoading = false,
                            passwordResetSentTo = email.trim(),
                            authMessage = "Password reset link sent to ${email.trim()}. Check your inbox."
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isAuthLoading = false,
                            authError = err.message ?: "Could not send password reset email."
                        )
                    }
                }
        }
    }

    fun sendEmailVerification() {
        if (!ensureConfigured()) return
        scope.launch {
            _state.update { it.copy(isAuthLoading = true, authError = null, authMessage = null) }
            authRepository.sendEmailVerification()
                .onSuccess {
                    _state.update {
                        it.copy(
                            isAuthLoading = false,
                            authMessage = "Verification email sent. Open the link in your inbox."
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isAuthLoading = false,
                            authError = err.message ?: "Could not send verification email."
                        )
                    }
                }
        }
    }

    fun refreshEmailVerification(onVerified: () -> Unit = {}) {
        if (!ensureConfigured()) return
        scope.launch {
            _state.update { it.copy(isAuthLoading = true, authError = null, authMessage = null) }
            authRepository.refreshCurrentUser()
                .onSuccess { refreshed ->
                    if (refreshed != null) {
                        userDataRepository.updateProfile(
                            uid = refreshed.uid,
                            displayName = refreshed.displayName.ifBlank { "ReadVox Reader" },
                            email = refreshed.email,
                            emailVerified = refreshed.emailVerified
                        )
                    }
                    _state.update {
                        it.copy(
                            isAuthLoading = false,
                            currentUser = refreshed,
                            authMessage = if (refreshed?.emailVerified == true) {
                                "Email verified!"
                            } else {
                                "Email is not verified yet. Please click the link we sent you."
                            }
                        )
                    }
                    if (refreshed?.emailVerified == true) {
                        onVerified()
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isAuthLoading = false,
                            authError = err.message ?: "Could not check verification status."
                        )
                    }
                }
        }
    }

    fun updateProfile(displayName: String) {
        val user = _state.value.currentUser
        if (!ensureConfigured()) return
        if (user == null) {
            _state.update { it.copy(profileError = "Sign in to edit and save your profile.") }
            return
        }
        scope.launch {
            _state.update { it.copy(isSavingProfile = true, profileError = null, profileMessage = null) }
            val authResult = authRepository.updateDisplayName(displayName)
            authResult.onSuccess { updatedUser ->
                val dbResult = userDataRepository.updateProfile(
                    uid = updatedUser.uid,
                    displayName = updatedUser.displayName,
                    email = updatedUser.email,
                    emailVerified = updatedUser.emailVerified
                )
                dbResult.onSuccess {
                    val syncNote = if (_state.value.isOnline) "Profile saved." else "Saved offline — will sync when online."
                    _state.update {
                        it.copy(
                            isSavingProfile = false,
                            currentUser = updatedUser,
                            profileMessage = syncNote
                        )
                    }
                }.onFailure { err ->
                    _state.update {
                        it.copy(
                            isSavingProfile = false,
                            profileError = err.message ?: "Could not save profile."
                        )
                    }
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isSavingProfile = false,
                        profileError = err.message ?: "Could not update profile."
                    )
                }
            }
        }
    }

    fun updatePreferences(transform: (UserPreferences) -> UserPreferences) {
        val updated = transform(_state.value.preferences)
            .clamped()
            .copy(updatedAtMillis = System.currentTimeMillis())

        preferencesCache.save(updated)
        val user = _state.value.currentUser
        _state.update {
            it.copy(
                preferences = updated,
                preferencesSyncStatus = if (user == null) SyncStatus.LOCAL_ONLY else SyncStatus.PENDING_SYNC
            )
        }

        if (user != null && authRepository.isConfigured) {
            scope.launch {
                userDataRepository.savePreferences(user.uid, updated)
                    .onSuccess {
                        _state.update {
                            it.copy(
                                preferencesSyncStatus = if (it.isOnline) SyncStatus.SYNCED else SyncStatus.PENDING_SYNC
                            )
                        }
                    }
                    .onFailure {
                        _state.update { it.copy(preferencesSyncStatus = SyncStatus.FAILED) }
                    }
            }
        }
    }

    fun saveScan(
        title: String,
        sourceType: ScanSourceType,
        pageCount: Int,
        fullText: String,
        onSuccess: (ScanRecord) -> Unit = {}
    ) {
        val user = _state.value.currentUser
        if (!ensureConfigured()) return
        if (user == null) {
            _state.update { it.copy(scanError = "Sign in to save scans to your history.") }
            return
        }
        scope.launch {
            _state.update { it.copy(isSavingScan = true, scanError = null, scanMessage = null) }
            scanHistoryRepository.saveScan(
                uid = user.uid,
                title = title,
                sourceType = sourceType,
                pageCount = pageCount,
                fullText = fullText
            ).onSuccess { record ->
                val message = if (_state.value.isOnline) {
                    "Saved \"${record.title}\" to scan history."
                } else {
                    "Saved offline — will sync when connected."
                }
                _state.update {
                    it.copy(
                        isSavingScan = false,
                        scanMessage = message
                    )
                }
                onSuccess(record)
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isSavingScan = false,
                        scanError = err.message ?: "Could not save scan."
                    )
                }
            }
        }
    }

    fun openScan(scanId: String, onOpened: (ScanDetail) -> Unit = {}) {
        val user = _state.value.currentUser ?: return
        if (!ensureConfigured()) return
        scope.launch {
            _state.update { it.copy(isOpeningScan = true, scanError = null, scanMessage = null) }
            scanHistoryRepository.getScanDetail(user.uid, scanId)
                .onSuccess { detail ->
                    _state.update {
                        it.copy(
                            isOpeningScan = false,
                            activeScanDetail = detail
                        )
                    }
                    onOpened(detail)
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            isOpeningScan = false,
                            scanError = err.message ?: "Could not open scan."
                        )
                    }
                }
        }
    }

    fun updateActiveScanText(
        title: String,
        fullText: String,
        onSaved: (ScanDetail) -> Unit = {}
    ) {
        val user = _state.value.currentUser
        val current = _state.value.activeScanDetail
        if (!ensureConfigured() || user == null || current == null) return
        scope.launch {
            _state.update { it.copy(isSavingScan = true, scanError = null, scanMessage = null) }
            scanHistoryRepository.updateScanText(
                uid = user.uid,
                scanId = current.record.id,
                title = title,
                fullText = fullText
            ).onSuccess { updatedRecord ->
                val updatedDetail = ScanDetail(updatedRecord, fullText.trim())
                _state.update {
                    it.copy(
                        isSavingScan = false,
                        activeScanDetail = updatedDetail,
                        scanMessage = if (_state.value.isOnline) "Scan updated." else "Updated offline — will sync when connected."
                    )
                }
                onSaved(updatedDetail)
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isSavingScan = false,
                        scanError = err.message ?: "Could not update scan."
                    )
                }
            }
        }
    }

    fun deleteScan(scanId: String) {
        val user = _state.value.currentUser ?: return
        if (!ensureConfigured()) return
        scope.launch {
            _state.update { it.copy(scanError = null, scanMessage = null) }
            scanHistoryRepository.deleteScan(user.uid, scanId)
                .onSuccess {
                    _state.update { current ->
                        current.copy(
                            activeScanDetail = current.activeScanDetail?.takeIf { it.record.id != scanId },
                            scanMessage = if (current.isOnline) "Scan deleted." else "Deleted offline — will sync when connected."
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(scanError = err.message ?: "Could not delete scan.")
                    }
                }
        }
    }

    fun clearAuthFeedback() {
        _state.update {
            it.copy(authError = null, authMessage = null, passwordResetSentTo = null)
        }
    }

    fun clearProfileFeedback() {
        _state.update { it.copy(profileError = null, profileMessage = null) }
    }

    fun clearScanFeedback() {
        _state.update { it.copy(scanError = null, scanMessage = null) }
    }

    private fun ensureConfigured(): Boolean {
        if (authRepository.isConfigured) return true
        _state.update {
            it.copy(authError = FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
        }
        return false
    }
}
