package com.distriba.app.data.model

import android.util.Patterns

data class UserSession(
    val name: String,
    val email: String,
    val isGuest: Boolean = false
)

object AuthValidator {
    fun validateName(name: String): String? = when {
        name.isBlank() -> "Full name is required"
        name.trim().length < 2 -> "Enter at least 2 characters"
        else -> null
    }

    fun validateEmail(email: String): String? = when {
        email.isBlank() -> "Email is required"
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Enter a valid email address"
        else -> null
    }

    fun validatePassword(password: String): String? = when {
        password.isBlank() -> "Password is required"
        password.length < 6 -> "Password must be at least 6 characters"
        else -> null
    }
}
