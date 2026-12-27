package com.example.readvox.data

import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal const val DEFAULT_WRITE_ACK_TIMEOUT_MS = 5_000L

internal suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        if (!continuation.isActive) return@addOnCompleteListener
        val exception = task.exception
        when {
            exception != null -> continuation.resumeWithException(exception)
            task.isCanceled -> continuation.cancel()
            else -> {
                @Suppress("UNCHECKED_CAST")
                continuation.resume(task.result as T)
            }
        }
    }
}

/**
 * Awaits server acknowledgement for a Firestore write without blocking indefinitely offline.
 * Returns true if the server acknowledged the write, or false if the write was queued locally
 * (either offline or timed out waiting for acknowledgement).
 */
internal suspend fun <T> Task<T>.awaitWrite(
    isOnline: Boolean,
    timeoutMillis: Long = DEFAULT_WRITE_ACK_TIMEOUT_MS
): Boolean {
    if (!isOnline) {
        return false
    }
    return withTimeoutOrNull(timeoutMillis) {
        awaitResult()
        true
    } ?: false
}
