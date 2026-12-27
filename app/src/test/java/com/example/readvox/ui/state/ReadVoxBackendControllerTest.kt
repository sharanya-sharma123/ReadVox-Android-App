package com.example.readvox.ui.state

import com.example.readvox.data.AuthRepository
import com.example.readvox.data.DataState
import com.example.readvox.data.FileLocalScanStore
import com.example.readvox.data.LocalScanRepository
import com.example.readvox.data.PreferencesCache
import com.example.readvox.data.ScanHistoryRepository
import com.example.readvox.data.SyncMetadata
import com.example.readvox.data.UserDataRepository
import com.example.readvox.data.UserIdProvider
import com.example.readvox.model.AuthUser
import com.example.readvox.model.ScanDetail
import com.example.readvox.model.ScanRecord
import com.example.readvox.model.ScanSourceType
import com.example.readvox.model.SyncStatus
import com.example.readvox.model.UserPreferences
import com.example.readvox.model.UserProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

@OptIn(ExperimentalCoroutinesApi::class)
class ReadVoxBackendControllerTest {

    @Test
    fun unconfiguredFirebaseReportsErrorAndDoesNotFakeLogin() = runTest {
        val controller = createController(this, configured = false)
        var succeeded = false
        controller.login("user@example.com", "secret123") { succeeded = true }
        advanceUntilIdle()

        assertTrue(!succeeded)
        assertNull(controller.state.value.currentUser)
        assertNotNull(controller.state.value.authError)
        assertTrue(controller.state.value.authError!!.contains("google-services.json"))

        controller.updateProfile("Adiba")
        assertNotNull(controller.state.value.profileError)
        assertTrue(controller.state.value.profileError!!.contains("google-services.json"))

        controller.saveScan("Notes", ScanSourceType.PDF_OCR, 1, "Text")
        assertNotNull(controller.state.value.scanError)
        assertTrue(controller.state.value.scanError!!.contains("google-services.json"))
    }

    @Test
    fun registerRejectsPasswordMismatchBeforeCallingRepository() = runTest {
        val auth = FakeAuthRepository(configured = true)
        val controller = createController(this, auth = auth)
        controller.register("Adiba", "adiba@example.com", "secret123", "different") {}
        advanceUntilIdle()

        assertEquals(0, auth.registerCalls)
        assertEquals("Passwords do not match.", controller.state.value.authError)
    }

    @Test
    fun registerCreatesInitialProfileAndSyncsPreferences() = runTest {
        val auth = FakeAuthRepository(configured = true)
        val userData = FakeUserDataRepository()
        val cache = FakePreferencesCache(UserPreferences(speechSpeed = 1.5f, speechPitch = 1.2f, appLanguageTag = "hi"))
        val controller = createController(this, auth = auth, userData = userData, cache = cache)

        var registeredUser: AuthUser? = null
        controller.register("Adiba", "adiba@example.com", "secret123", "secret123") { registeredUser = it }
        advanceUntilIdle()

        assertNotNull(registeredUser)
        assertEquals("Adiba", userData.lastCreatedProfile?.displayName)
        assertEquals(1.5f, userData.lastSavedPrefs?.speechSpeed ?: 0f, 0.001f)
        assertEquals("hi", userData.lastSavedPrefs?.appLanguageTag)
    }

    @Test
    fun loginAndLogoutManageSessionAndClearUserData() = runTest {
        val auth = FakeAuthRepository(configured = true)
        val scans = FakeScanHistoryRepository()
        val controller = createController(this, auth = auth, scans = scans)

        controller.login("adiba@example.com", "secret123") {}
        advanceUntilIdle()
        assertEquals("adiba@example.com", controller.state.value.currentUser?.email)

        controller.saveScan("Notes", ScanSourceType.PDF_OCR, 1, "Extracted text")
        advanceUntilIdle()
        assertTrue(controller.state.value.scansState is DataState.Success)

        controller.logout()
        advanceUntilIdle()
        assertNull(controller.state.value.currentUser)
        assertEquals(DataState.Idle, controller.state.value.scansState)
        assertEquals(SyncStatus.LOCAL_ONLY, controller.state.value.preferencesSyncStatus)
    }

    @Test
    fun updateProfileWhileOfflineSavesAndReportsPendingSyncMessage() = runTest {
        val auth = FakeAuthRepository(configured = true)
        val userData = FakeUserDataRepository()
        val controller = createController(this, auth = auth, userData = userData, initialOnline = false)

        controller.login("adiba@example.com", "secret123") {}
        advanceUntilIdle()

        controller.updateProfile("Adiba Imran")
        advanceUntilIdle()

        assertEquals("Adiba Imran", controller.state.value.currentUser?.displayName)
        assertEquals("Adiba Imran", userData.lastUpdatedProfileName)
        assertTrue(controller.state.value.profileMessage!!.contains("offline"))
    }

    @Test
    fun saveOpenUpdateAndDeleteScanWorkflow() = runTest {
        val auth = FakeAuthRepository(configured = true)
        val scans = FakeScanHistoryRepository()
        val controller = createController(this, auth = auth, scans = scans)

        controller.login("adiba@example.com", "secret123") {}
        advanceUntilIdle()

        var savedId = ""
        controller.saveScan("Lecture 1", ScanSourceType.PDF_OCR, 2, "Hello world OCR") {
            savedId = it.id
        }
        advanceUntilIdle()
        assertTrue(savedId.isNotEmpty())

        controller.openScan(savedId)
        advanceUntilIdle()
        assertEquals("Hello world OCR", controller.state.value.activeScanDetail?.fullText)

        controller.updateActiveScanText("Lecture 1 Edited", "Updated OCR text")
        advanceUntilIdle()
        assertEquals("Lecture 1 Edited", controller.state.value.activeScanDetail?.record?.title)
        assertEquals("Updated OCR text", controller.state.value.activeScanDetail?.fullText)

        controller.deleteScan(savedId)
        advanceUntilIdle()
        assertNull(controller.state.value.activeScanDetail)
        val listState = controller.state.value.scansState as DataState.Success
        assertTrue(listState.data.isEmpty())
    }

    @Test
    fun preferencesPersistLocallyAndRestoreFromRemoteOnLogin() = runTest {
        val auth = FakeAuthRepository(configured = true)
        val userData = FakeUserDataRepository()
        val cache = FakePreferencesCache(UserPreferences())
        val controller = createController(this, auth = auth, userData = userData, cache = cache)

        // Update offline/logged out -> stored locally
        controller.updatePreferences { it.copy(speechSpeed = 1.75f, speechPitch = 0.9f, speechLanguageTag = "fr-FR") }
        advanceUntilIdle()
        assertEquals(1.75f, cache.current.speechSpeed, 0.001f)
        assertEquals(SyncStatus.LOCAL_ONLY, controller.state.value.preferencesSyncStatus)

        // Remote prefs emitted after sign-in overwrite local cache
        userData.prefsFlow.value = DataState.Success(
            UserPreferences(appLanguageTag = "ta", speechLanguageTag = "ta-IN", speechSpeed = 1.25f, speechPitch = 1.1f),
            SyncMetadata(isFromCache = false, hasPendingWrites = false)
        )
        controller.login("adiba@example.com", "secret123") {}
        advanceUntilIdle()

        assertEquals("ta", controller.state.value.preferences.appLanguageTag)
        assertEquals("ta-IN", controller.state.value.preferences.speechLanguageTag)
        assertEquals(1.25f, controller.state.value.preferences.speechSpeed, 0.001f)
        assertEquals(1.1f, cache.current.speechPitch, 0.001f)
        assertEquals(SyncStatus.SYNCED, controller.state.value.preferencesSyncStatus)
    }

    @Test
    fun signedOutUsersCanSaveOpenEditAndDeleteScansLocally() = runTest {
        val tempDir = Files.createTempDirectory("readvox_ctrl_local_test").toFile()
        try {
            val localStore = FileLocalScanStore(tempDir)
            val uidProvider = FakeUserIdProvider(null)
            val controller = createController(
                scope = this,
                configured = false,
                userIdProvider = uidProvider,
                localScanRepository = localStore
            )

            var savedId = ""
            controller.saveScan("Offline Note", ScanSourceType.IMAGE_OCR, 1, "Local text", "en-US") {
                savedId = it.id
            }
            advanceUntilIdle()
            assertTrue(savedId.isNotEmpty())
            assertNull(controller.state.value.scanError)

            controller.openScan(savedId)
            advanceUntilIdle()
            assertEquals("Local text", controller.state.value.activeScanDetail?.fullText)
            assertEquals(SyncStatus.LOCAL_ONLY, controller.state.value.activeScanDetail?.record?.syncStatus)

            controller.updateActiveScanText("Offline Note Edited", "Updated local text")
            advanceUntilIdle()
            assertEquals("Updated local text", controller.state.value.activeScanDetail?.fullText)

            controller.deleteScan(savedId)
            advanceUntilIdle()
            assertNull(controller.state.value.activeScanDetail)
            val listState = controller.state.value.scansState as DataState.Success
            assertTrue(listState.data.isEmpty())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    private fun createController(
        scope: TestScope,
        configured: Boolean = true,
        auth: FakeAuthRepository = FakeAuthRepository(configured),
        userData: FakeUserDataRepository = FakeUserDataRepository(),
        scans: FakeScanHistoryRepository = FakeScanHistoryRepository(),
        cache: FakePreferencesCache = FakePreferencesCache(UserPreferences()),
        initialOnline: Boolean = true,
        userIdProvider: UserIdProvider? = null,
        localScanRepository: LocalScanRepository? = null
    ): ReadVoxBackendController {
        return ReadVoxBackendController(
            authRepository = auth,
            userDataRepository = userData,
            scanHistoryRepository = scans,
            preferencesCache = cache,
            scope = scope.backgroundScope,
            initialOnline = initialOnline,
            userIdProvider = userIdProvider,
            localScanRepository = localScanRepository
        )
    }

    private class FakeUserIdProvider(uid: String?) : UserIdProvider {
        private val uidFlow = MutableStateFlow(uid)
        override val isConfigured: Boolean = false
        override val currentUserId: String? get() = uidFlow.value
        override val userIdFlow: Flow<String?> = uidFlow
    }

    private class FakePreferencesCache(var current: UserPreferences) : PreferencesCache {
        override fun load(): UserPreferences = current
        override fun save(preferences: UserPreferences) {
            current = preferences
        }
    }

    private class FakeAuthRepository(override val isConfigured: Boolean) : AuthRepository {
        private val userFlow = MutableStateFlow<AuthUser?>(null)
        override val authState: Flow<AuthUser?> = userFlow
        override val currentUser: AuthUser? get() = userFlow.value
        var registerCalls = 0

        override suspend fun register(displayName: String, email: String, password: String): Result<AuthUser> {
            registerCalls++
            val user = AuthUser("uid-1", email, displayName, false)
            userFlow.value = user
            return Result.success(user)
        }

        override suspend fun login(email: String, password: String): Result<AuthUser> {
            val user = AuthUser("uid-1", email, "Adiba", false)
            userFlow.value = user
            return Result.success(user)
        }

        override suspend fun logout(): Result<Unit> {
            userFlow.value = null
            return Result.success(Unit)
        }

        override suspend fun sendPasswordResetEmail(email: String): Result<Unit> = Result.success(Unit)
        override suspend fun sendEmailVerification(): Result<Unit> = Result.success(Unit)
        override suspend fun refreshCurrentUser(): Result<AuthUser?> {
            val updated = userFlow.value?.copy(emailVerified = true)
            userFlow.value = updated
            return Result.success(updated)
        }

        override suspend fun updateDisplayName(displayName: String): Result<AuthUser> {
            val updated = (userFlow.value ?: AuthUser("uid-1", "a@b.com", displayName, false)).copy(displayName = displayName)
            userFlow.value = updated
            return Result.success(updated)
        }
    }

    private class FakeUserDataRepository : UserDataRepository {
        val profileFlow = MutableStateFlow<DataState<UserProfile?>>(DataState.Idle)
        val prefsFlow = MutableStateFlow<DataState<UserPreferences?>>(DataState.Idle)
        var lastCreatedProfile: UserProfile? = null
        var lastUpdatedProfileName: String? = null
        var lastSavedPrefs: UserPreferences? = null

        override fun observeProfile(uid: String): Flow<DataState<UserProfile?>> = profileFlow
        override suspend fun createInitialProfile(profile: UserProfile): Result<Unit> {
            lastCreatedProfile = profile
            profileFlow.value = DataState.Success(profile)
            return Result.success(Unit)
        }

        override suspend fun updateProfile(uid: String, displayName: String, email: String, emailVerified: Boolean): Result<Unit> {
            lastUpdatedProfileName = displayName
            profileFlow.value = DataState.Success(UserProfile(uid, displayName, email, emailVerified))
            return Result.success(Unit)
        }

        override fun observePreferences(uid: String): Flow<DataState<UserPreferences?>> = prefsFlow
        override suspend fun savePreferences(uid: String, preferences: UserPreferences): Result<Unit> {
            lastSavedPrefs = preferences
            return Result.success(Unit)
        }
    }

    private class FakeScanHistoryRepository : ScanHistoryRepository {
        private val items = mutableMapOf<String, ScanDetail>()
        private val listFlow = MutableStateFlow<DataState<List<ScanRecord>>>(DataState.Success(emptyList()))
        private var nextId = 1

        override fun observeScans(uid: String): Flow<DataState<List<ScanRecord>>> = listFlow

        override suspend fun saveScan(
            uid: String,
            title: String,
            sourceType: ScanSourceType,
            pageCount: Int,
            fullText: String,
            languageTag: String
        ): Result<ScanRecord> {
            val id = "scan-${nextId++}"
            val record = ScanRecord(
                id = id,
                title = title,
                sourceType = sourceType,
                pageCount = pageCount,
                previewText = fullText.take(80),
                charCount = fullText.length,
                totalSizeBytes = fullText.toByteArray().size,
                chunkCount = 1,
                createdAtMillis = 1L,
                updatedAtMillis = nextId.toLong(),
                languageTag = languageTag
            )
            items[id] = ScanDetail(record, fullText)
            emit()
            return Result.success(record)
        }

        override suspend fun getScanDetail(uid: String, scanId: String): Result<ScanDetail> =
            items[scanId]?.let { Result.success(it) } ?: Result.failure(IllegalStateException("Not found"))

        override suspend fun updateScanText(
            uid: String,
            scanId: String,
            title: String,
            fullText: String
        ): Result<ScanRecord> {
            val existing = items[scanId] ?: return Result.failure(IllegalStateException("Not found"))
            val updated = existing.record.copy(title = title, previewText = fullText.take(80), charCount = fullText.length)
            items[scanId] = ScanDetail(updated, fullText)
            emit()
            return Result.success(updated)
        }

        override suspend fun deleteScan(uid: String, scanId: String): Result<Unit> {
            items.remove(scanId)
            emit()
            return Result.success(Unit)
        }

        private fun emit() {
            listFlow.value = DataState.Success(items.values.map { it.record }.sortedByDescending { it.updatedAtMillis })
        }
    }
}
