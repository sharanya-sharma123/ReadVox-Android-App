package com.example.readvox.data

import com.example.readvox.model.UserPreferences
import com.example.readvox.model.UserProfile
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

interface UserDataRepository {
    fun observeProfile(uid: String): Flow<DataState<UserProfile?>>
    suspend fun createInitialProfile(profile: UserProfile): Result<Unit>
    suspend fun updateProfile(
        uid: String,
        displayName: String,
        email: String,
        emailVerified: Boolean
    ): Result<Unit>

    fun observePreferences(uid: String): Flow<DataState<UserPreferences?>>
    suspend fun savePreferences(uid: String, preferences: UserPreferences): Result<Unit>
}

class FirestoreUserDataRepository(
    private val firestoreProvider: () -> FirebaseFirestore? = { FirebaseRuntime.firestoreOrNull() },
    private val onlineProvider: () -> Boolean = { true }
) : UserDataRepository {

    override fun observeProfile(uid: String): Flow<DataState<UserProfile?>> = callbackFlow {
        val firestore = firestoreProvider()
        if (firestore == null) {
            trySend(DataState.Error(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))
            close()
            return@callbackFlow
        }

        trySend(DataState.Loading)
        val registration = firestore.collection(COLLECTION_USERS)
            .document(uid)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    trySend(DataState.Error(FirebaseErrorMapper.message(error, "Could not load profile.")))
                    return@addSnapshotListener
                }
                val metadata = snapshot?.metadata?.let {
                    SyncMetadata(
                        isFromCache = it.isFromCache,
                        hasPendingWrites = it.hasPendingWrites()
                    )
                } ?: SyncMetadata()
                val profile = snapshot?.takeIf { it.exists() }?.toUserProfile(uid)
                trySend(DataState.Success(profile, metadata))
            }

        awaitClose { registration.remove() }
    }

    override suspend fun createInitialProfile(profile: UserProfile): Result<Unit> {
        val firestore = firestoreProvider()
            ?: return Result.failure(IllegalStateException(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))

        return try {
            val payload = hashMapOf(
                FIELD_DISPLAY_NAME to profile.displayName.trim().take(80),
                FIELD_EMAIL to profile.email.trim(),
                FIELD_EMAIL_VERIFIED to profile.emailVerified,
                FIELD_CREATED_AT to FieldValue.serverTimestamp(),
                FIELD_UPDATED_AT to FieldValue.serverTimestamp()
            )
            firestore.collection(COLLECTION_USERS)
                .document(profile.uid)
                .set(payload, SetOptions.merge())
                .awaitWrite(onlineProvider())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(IllegalStateException(FirebaseErrorMapper.message(e, "Could not create profile."), e))
        }
    }

    override suspend fun updateProfile(
        uid: String,
        displayName: String,
        email: String,
        emailVerified: Boolean
    ): Result<Unit> {
        val firestore = firestoreProvider()
            ?: return Result.failure(IllegalStateException(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))

        InputValidator.validateDisplayName(displayName)?.let {
            return Result.failure(IllegalArgumentException(it))
        }

        return try {
            val docRef = firestore.collection(COLLECTION_USERS).document(uid)
            val updatePayload = mapOf(
                FIELD_DISPLAY_NAME to displayName.trim(),
                FIELD_EMAIL to email.trim(),
                FIELD_EMAIL_VERIFIED to emailVerified,
                FIELD_UPDATED_AT to FieldValue.serverTimestamp()
            )
            try {
                docRef.update(updatePayload).awaitWrite(onlineProvider())
                Result.success(Unit)
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                    // Document genuinely does not exist on the server yet; create it with createdAt.
                    createInitialProfile(
                        UserProfile(
                            uid = uid,
                            displayName = displayName.trim(),
                            email = email.trim(),
                            emailVerified = emailVerified
                        )
                    )
                } else {
                    throw e
                }
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException(FirebaseErrorMapper.message(e, "Could not save profile."), e))
        }
    }

    override fun observePreferences(uid: String): Flow<DataState<UserPreferences?>> = callbackFlow {
        val firestore = firestoreProvider()
        if (firestore == null) {
            trySend(DataState.Error(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))
            close()
            return@callbackFlow
        }

        trySend(DataState.Loading)
        val registration = firestore.collection(COLLECTION_USERS)
            .document(uid)
            .collection(COLLECTION_PREFERENCES)
            .document(DOC_APP_PREFERENCES)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    trySend(
                        DataState.Error(
                            FirebaseErrorMapper.message(error, "Could not load preferences.")
                        )
                    )
                    return@addSnapshotListener
                }
                val metadata = snapshot?.metadata?.let {
                    SyncMetadata(
                        isFromCache = it.isFromCache,
                        hasPendingWrites = it.hasPendingWrites()
                    )
                } ?: SyncMetadata()
                val prefs = snapshot?.takeIf { it.exists() }?.toUserPreferences()
                trySend(DataState.Success(prefs, metadata))
            }

        awaitClose { registration.remove() }
    }

    override suspend fun savePreferences(uid: String, preferences: UserPreferences): Result<Unit> {
        val firestore = firestoreProvider()
            ?: return Result.failure(IllegalStateException(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))

        val clean = preferences.clamped()
        return try {
            val payload = hashMapOf(
                FIELD_APP_LANGUAGE to clean.appLanguageTag,
                FIELD_SPEECH_LANGUAGE to clean.speechLanguageTag,
                FIELD_SPEECH_SPEED to clean.speechSpeed.toDouble(),
                FIELD_SPEECH_PITCH to clean.speechPitch.toDouble(),
                FIELD_FONT_SIZE_SP to clean.fontSizeSp.toLong(),
                FIELD_AUTO_OCR to clean.autoOcrEnabled,
                FIELD_DARK_MODE to clean.darkMode,
                FIELD_UPDATED_AT to FieldValue.serverTimestamp()
            )
            firestore.collection(COLLECTION_USERS)
                .document(uid)
                .collection(COLLECTION_PREFERENCES)
                .document(DOC_APP_PREFERENCES)
                .set(payload, SetOptions.merge())
                .awaitWrite(onlineProvider())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    FirebaseErrorMapper.message(e, "Could not save preferences."),
                    e
                )
            )
        }
    }

    private fun DocumentSnapshot.toUserProfile(uid: String): UserProfile = UserProfile(
        uid = uid,
        displayName = getString(FIELD_DISPLAY_NAME).orEmpty(),
        email = getString(FIELD_EMAIL).orEmpty(),
        emailVerified = getBoolean(FIELD_EMAIL_VERIFIED) ?: false,
        createdAtMillis = getTimestamp(FIELD_CREATED_AT)?.toDate()?.time ?: 0L,
        updatedAtMillis = getTimestamp(FIELD_UPDATED_AT)?.toDate()?.time ?: 0L
    )

    private fun DocumentSnapshot.toUserPreferences(): UserPreferences = UserPreferences(
        appLanguageTag = getString(FIELD_APP_LANGUAGE) ?: "en",
        speechLanguageTag = getString(FIELD_SPEECH_LANGUAGE) ?: "en-US",
        speechSpeed = (getDouble(FIELD_SPEECH_SPEED) ?: 1.0).toFloat(),
        speechPitch = (getDouble(FIELD_SPEECH_PITCH) ?: 1.0).toFloat(),
        fontSizeSp = (getLong(FIELD_FONT_SIZE_SP) ?: 16L).toInt(),
        autoOcrEnabled = getBoolean(FIELD_AUTO_OCR) ?: false,
        darkMode = getBoolean(FIELD_DARK_MODE) ?: false,
        updatedAtMillis = getTimestamp(FIELD_UPDATED_AT)?.toDate()?.time ?: 0L
    ).clamped()

    companion object {
        const val COLLECTION_USERS = "users"
        const val COLLECTION_PREFERENCES = "preferences"
        const val DOC_APP_PREFERENCES = "app"

        const val FIELD_DISPLAY_NAME = "displayName"
        const val FIELD_EMAIL = "email"
        const val FIELD_EMAIL_VERIFIED = "emailVerified"
        const val FIELD_CREATED_AT = "createdAt"
        const val FIELD_UPDATED_AT = "updatedAt"

        const val FIELD_APP_LANGUAGE = "appLanguageTag"
        const val FIELD_SPEECH_LANGUAGE = "speechLanguageTag"
        const val FIELD_SPEECH_SPEED = "speechSpeed"
        const val FIELD_SPEECH_PITCH = "speechPitch"
        const val FIELD_FONT_SIZE_SP = "fontSizeSp"
        const val FIELD_AUTO_OCR = "autoOcrEnabled"
        const val FIELD_DARK_MODE = "darkMode"
    }
}
