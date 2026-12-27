package com.example.readvox.data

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
