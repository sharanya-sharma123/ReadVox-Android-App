package com.example.readvox.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException

object FirebaseErrorMapper {
    fun message(throwable: Throwable, fallback: String = "Something went wrong. Please try again."): String =
        when (throwable) {
            is FirebaseNetworkException ->
                "No internet connection. Please check your network and try again."
            is FirebaseAuthWeakPasswordException ->
                "Password is too weak. Use at least 6 characters."
            is FirebaseAuthUserCollisionException ->
                "An account with this email already exists. Try signing in instead."
            is FirebaseAuthInvalidUserException ->
                "No account found for this email address."
            is FirebaseAuthInvalidCredentialsException ->
                "Invalid email or password. Please check your details and try again."
            is FirebaseAuthRecentLoginRequiredException ->
                "For security reasons, please sign in again before updating this setting."
            is FirebaseAuthException -> when (throwable.errorCode) {
                "ERROR_TOO_MANY_REQUESTS" ->
                    "Too many attempts. Please wait a moment and try again."
                "ERROR_USER_DISABLED" ->
                    "This account has been disabled."
                "ERROR_OPERATION_NOT_ALLOWED" ->
                    "Email/password sign-in is not enabled in Firebase Console."
                else -> throwable.localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
            }
            is FirebaseFirestoreException -> when (throwable.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "You do not have permission to access this data."
                FirebaseFirestoreException.Code.UNAVAILABLE ->
                    "Network unavailable. Changes will sync automatically when you reconnect."
                FirebaseFirestoreException.Code.NOT_FOUND ->
                    "The requested item could not be found."
                FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED ->
                    "Storage or request limit reached. Please try again later."
                FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                    "Your session has expired. Please sign in again."
                else -> throwable.localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
            }
            is IllegalArgumentException,
            is IllegalStateException -> throwable.message?.takeIf { it.isNotBlank() } ?: fallback
            else -> throwable.localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
        }
}

object InputValidator {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$")

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Please enter your email address."
            !EMAIL_REGEX.matches(trimmed) -> "Please enter a valid email address."
            else -> null
        }
    }

    fun validatePassword(password: String): String? = when {
        password.isEmpty() -> "Please enter a password."
        password.length < 6 -> "Password must be at least 6 characters."
        else -> null
    }

    fun validateDisplayName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Please enter your full name."
            trimmed.length > 80 -> "Name must be 80 characters or fewer."
            else -> null
        }
    }

    fun validateScanTitle(title: String): String? {
        val trimmed = title.trim()
        return when {
            trimmed.isEmpty() -> "Please provide a document title."
            trimmed.length > 200 -> "Title must be 200 characters or fewer."
            else -> null
        }
    }
}
