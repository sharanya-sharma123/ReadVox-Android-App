package com.example.readvox.data

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

object FirebaseRuntime {
    private const val FIRESTORE_CACHE_BYTES = 100L * 1024L * 1024L // 100 MB

    @Volatile
    private var initialized = false

    @Volatile
    private var configured = false

    const val NOT_CONFIGURED_MESSAGE =
        "Firebase is not configured yet. Add google-services.json to app/ and enable Auth & Firestore in Firebase Console."

    fun initialize(context: Context): Boolean {
        if (initialized) return configured
        synchronized(this) {
            if (initialized) return configured
            val appContext = context.applicationContext
            val app = FirebaseApp.getApps(appContext).firstOrNull()
                ?: runCatching { FirebaseApp.initializeApp(appContext) }.getOrNull()

            configured = app != null
            if (configured) {
                runCatching {
                    val firestore = FirebaseFirestore.getInstance()
                    val settings = FirebaseFirestoreSettings.Builder()
                        .setLocalCacheSettings(
                            PersistentCacheSettings.newBuilder()
                                .setSizeBytes(FIRESTORE_CACHE_BYTES)
                                .build()
                        )
                        .build()
                    firestore.firestoreSettings = settings
                }
            }
            initialized = true
            return configured
        }
    }

    fun isConfigured(): Boolean = configured

    fun authOrNull(): FirebaseAuth? =
        if (configured) runCatching { FirebaseAuth.getInstance() }.getOrNull() else null

    fun firestoreOrNull(): FirebaseFirestore? =
        if (configured) runCatching { FirebaseFirestore.getInstance() }.getOrNull() else null
}
