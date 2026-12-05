package com.example.crudapp.ui.viewmodel

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val validationError: LoginValidationError? = null,
    val authenticationError: LoginAuthenticationError? = null,
    val isAuthenticated: Boolean = false,
    val userName: String = ""
)

enum class LoginValidationError {
    EMAIL_REQUIRED,
    PASSWORD_REQUIRED
}

enum class LoginAuthenticationError {
    INVALID_CREDENTIALS
}
