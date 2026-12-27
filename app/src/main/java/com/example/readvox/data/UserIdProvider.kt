package com.example.readvox.data

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Read-only authentication boundary consumed by ReadVox's Firestore data layer.
 * Never signs in, signs out, creates anonymous sessions, or invents user IDs.
 *
 * Teammate integration: once Firebase Auth signs a user in/out via FirebaseAuth,
 * this provider automatically emits the current UID (or null when signed out).
 */
interface UserIdProvider {
    val isConfigured: Boolean
    val currentUserId: String?
    val userIdFlow: Flow<String?>
}

class FirebaseAuthUserIdProvider(
    private val authProvider: () -> FirebaseAuth? = { FirebaseRuntime.authOrNull() }
) : UserIdProvider {

    override val isConfigured: Boolean
        get() = authProvider() != null

    override val currentUserId: String?
        get() = authProvider()?.currentUser?.uid

    override val userIdFlow: Flow<String?> = callbackFlow {
        val auth = authProvider()
        if (auth == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.uid)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }
}
