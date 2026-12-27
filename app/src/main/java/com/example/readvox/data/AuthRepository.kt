package com.example.readvox.data

import com.example.readvox.model.AuthUser
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

interface AuthRepository {
    val isConfigured: Boolean
    val authState: Flow<AuthUser?>
    val currentUser: AuthUser?

    suspend fun register(displayName: String, email: String, password: String): Result<AuthUser>
    suspend fun login(email: String, password: String): Result<AuthUser>
    suspend fun logout(): Result<Unit>
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
    suspend fun sendEmailVerification(): Result<Unit>
    suspend fun refreshCurrentUser(): Result<AuthUser?>
    suspend fun updateDisplayName(displayName: String): Result<AuthUser>
}

class FirebaseAuthRepository(
    private val authProvider: () -> FirebaseAuth? = { FirebaseRuntime.authOrNull() }
) : AuthRepository {

    override val isConfigured: Boolean
        get() = authProvider() != null

    override val currentUser: AuthUser?
        get() = authProvider()?.currentUser?.toAuthUser()

    override val authState: Flow<AuthUser?> = callbackFlow {
        val auth = authProvider()
        if (auth == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.toAuthUser())
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun register(
        displayName: String,
        email: String,
        password: String
    ): Result<AuthUser> {
        val auth = authProvider()
            ?: return Result.failure(IllegalStateException(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))

        InputValidator.validateDisplayName(displayName)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        InputValidator.validateEmail(email)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        InputValidator.validatePassword(password)?.let {
            return Result.failure(IllegalArgumentException(it))
        }

        return try {
            val trimmedName = displayName.trim()
            val trimmedEmail = email.trim()
            val result = auth.createUserWithEmailAndPassword(trimmedEmail, password).awaitResult()
            val user = result.user
                ?: return Result.failure(IllegalStateException("Account creation failed. Please try again."))

            val profileUpdate = userProfileChangeRequest {
                this.displayName = trimmedName
            }
            runCatching { user.updateProfile(profileUpdate).awaitResult() }
            runCatching { user.sendEmailVerification().awaitResult() }

            Result.success(
                AuthUser(
                    uid = user.uid,
                    email = user.email.orEmpty().ifBlank { trimmedEmail },
                    displayName = user.displayName.orEmpty().ifBlank { trimmedName },
                    emailVerified = user.isEmailVerified
                )
            )
        } catch (e: Exception) {
            Result.failure(IllegalStateException(FirebaseErrorMapper.message(e, "Could not create account."), e))
        }
    }

    override suspend fun login(email: String, password: String): Result<AuthUser> {
        val auth = authProvider()
            ?: return Result.failure(IllegalStateException(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))

        InputValidator.validateEmail(email)?.let {
            return Result.failure(IllegalArgumentException(it))
        }
        if (password.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter your password."))
        }

        return try {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).awaitResult()
            val user = result.user
                ?: return Result.failure(IllegalStateException("Sign-in failed. Please try again."))
            Result.success(user.toAuthUser())
        } catch (e: Exception) {
            Result.failure(IllegalStateException(FirebaseErrorMapper.message(e, "Could not sign in."), e))
        }
    }

    override suspend fun logout(): Result<Unit> {
        val auth = authProvider() ?: return Result.success(Unit)
        return runCatching { auth.signOut() }
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        val auth = authProvider()
            ?: return Result.failure(IllegalStateException(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))

        InputValidator.validateEmail(email)?.let {
            return Result.failure(IllegalArgumentException(it))
        }

        return try {
            auth.sendPasswordResetEmail(email.trim()).awaitResult()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    FirebaseErrorMapper.message(e, "Could not send password reset email."),
                    e
                )
            )
        }
    }

    override suspend fun sendEmailVerification(): Result<Unit> {
        val auth = authProvider()
            ?: return Result.failure(IllegalStateException(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Please sign in first."))

        return try {
            user.sendEmailVerification().awaitResult()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    FirebaseErrorMapper.message(e, "Could not send verification email."),
                    e
                )
            )
        }
    }

    override suspend fun refreshCurrentUser(): Result<AuthUser?> {
        val auth = authProvider()
            ?: return Result.failure(IllegalStateException(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))
        val user = auth.currentUser ?: return Result.success(null)

        return try {
            user.reload().awaitResult()
            if (user.isEmailVerified) {
                runCatching { user.getIdToken(true).awaitResult() }
            }
            Result.success(auth.currentUser?.toAuthUser())
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    FirebaseErrorMapper.message(e, "Could not refresh account status."),
                    e
                )
            )
        }
    }

    override suspend fun updateDisplayName(displayName: String): Result<AuthUser> {
        val auth = authProvider()
            ?: return Result.failure(IllegalStateException(FirebaseRuntime.NOT_CONFIGURED_MESSAGE))
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Please sign in first."))

        InputValidator.validateDisplayName(displayName)?.let {
            return Result.failure(IllegalArgumentException(it))
        }

        return try {
            val trimmed = displayName.trim()
            user.updateProfile(userProfileChangeRequest { this.displayName = trimmed }).awaitResult()
            Result.success(
                user.toAuthUser().copy(displayName = trimmed)
            )
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    FirebaseErrorMapper.message(e, "Could not update profile name."),
                    e
                )
            )
        }
    }

    private fun FirebaseUser.toAuthUser(): AuthUser = AuthUser(
        uid = uid,
        email = email.orEmpty(),
        displayName = displayName.orEmpty(),
        emailVerified = isEmailVerified
    )
}
