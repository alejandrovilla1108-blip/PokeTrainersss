package com.example.poketrainer.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.RegisterRequest
import com.example.poketrainer.data.repository.AuthRepository
import com.example.poketrainer.di.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val password: String = "",
    val passwordConfirmation: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isRegistered: Boolean = false,
) {
    val passwordsMatch: Boolean
        get() = passwordConfirmation.isNotEmpty() && password == passwordConfirmation
}

class RegisterViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, fieldErrors = it.fieldErrors - "name") }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, fieldErrors = it.fieldErrors - "email") }
    fun onRegionChange(value: String) = _uiState.update { it.copy(region = value, fieldErrors = it.fieldErrors - "region") }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, fieldErrors = it.fieldErrors - "password") }
    fun onPasswordConfirmationChange(value: String) = _uiState.update {
        it.copy(passwordConfirmation = value, fieldErrors = it.fieldErrors - "password_confirmation")
    }

    fun register() {
        val s = _uiState.value
        if (s.isLoading) return

        val errors = buildMap {
            when {
                s.name.isBlank() -> put("name", "El nombre es obligatorio")
                s.name.length > 255 -> put("name", "Máximo 255 caracteres")
            }
            if (!isValidEmail(s.email.trim())) put("email", "Ingresa un correo válido")
            if (s.password.isEmpty()) put("password", "La contraseña es obligatoria")
            if (s.password != s.passwordConfirmation) put("password_confirmation", "Las contraseñas no coinciden")
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            val request = RegisterRequest(
                name = s.name.trim(),
                email = s.email.trim(),
                password = s.password,
                password_confirmation = s.passwordConfirmation,
                region = s.region,
            )
            when (val result = repository.register(request)) {
                is ApiResult.Success -> _uiState.update { it.copy(isLoading = false, isRegistered = true) }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = if (result.code == 422 && result.fieldErrors.isNotEmpty()) null else result.message,
                        fieldErrors = result.fieldErrors.mapValues { e -> e.value.firstOrNull().orEmpty() },
                    )
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { RegisterViewModel(appContainer.authRepository) }
        }
    }
}
