package com.example.crudapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.crudapp.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password) }
    }

    fun login() {
        val currentState = _uiState.value

        val validationError = when {
            currentState.email.isBlank() -> LoginValidationError.EMAIL_REQUIRED
            currentState.password.isBlank() -> LoginValidationError.PASSWORD_REQUIRED
            else -> null
        }

        if (validationError != null) {
            _uiState.update {
                it.copy(
                    validationError = validationError,
                    authenticationError = null
                )
            }
            return
        }

        viewModelScope.launch {
            // El hash de la contraseña es costoso: se calcula fuera del hilo principal
            val user = withContext(Dispatchers.Default) {
                userRepository.authenticate(
                    currentState.email.trim(),
                    currentState.password
                )
            }

            if (user != null) {
                _uiState.update {
                    it.copy(
                        validationError = null,
                        authenticationError = null,
                        isAuthenticated = true,
                        userName = user.name,
                        password = ""
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        validationError = null,
                        authenticationError = LoginAuthenticationError.INVALID_CREDENTIALS,
                        isAuthenticated = false
                    )
                }
            }
        }
    }

    fun logout() {
        _uiState.value = LoginUiState()
    }
}
