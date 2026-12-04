package com.example.poketrainer.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.remote.dto.UpdateTrainerRequest
import com.example.poketrainer.data.repository.AuthRepository
import com.example.poketrainer.data.repository.TrainerRepository
import com.example.poketrainer.di.appContainer
import com.example.poketrainer.ui.screens.auth.isValidEmail
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val trainer: TrainerDto? = null,
    val name: String = "",
    val email: String = "",
    val region: String = "Kanto",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap(),
    val errorMessage: String? = null,
    val sessionClosed: Boolean = false,
    val accountDeleted: Boolean = false,
) {
    val nameChanged: Boolean get() = trainer != null && name.trim() != trainer.name
    val emailChanged: Boolean get() = trainer != null && email.trim() != trainer.email
    val regionChanged: Boolean get() = trainer != null && region != trainer.region
    val hasChanges: Boolean get() = nameChanged || emailChanged || regionChanged
}

class ProfileViewModel(
    private val trainerRepository: TrainerRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val myId = trainerRepository.myId.firstOrNull()
            if (myId == null) {
                _uiState.update { it.copy(isLoading = false, sessionClosed = true) }
                return@launch
            }
            when (val result = trainerRepository.detail(myId)) {
                is ApiResult.Success -> _uiState.update { fill(it.copy(isLoading = false), result.data) }
                is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, fieldErrors = it.fieldErrors - "name") }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, fieldErrors = it.fieldErrors - "email") }
    fun onRegionChange(value: String) = _uiState.update { it.copy(region = value, fieldErrors = it.fieldErrors - "region") }

    fun save() {
        val s = _uiState.value
        val trainer = s.trainer ?: return
        if (s.isSaving || !s.hasChanges) return

        val errors = buildMap {
            if (s.name.isBlank()) put("name", "El nombre es obligatorio")
            if (!isValidEmail(s.email.trim())) put("email", "Ingresa un correo válido")
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        _uiState.update { it.copy(isSaving = true, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            // PATCH solo con los campos cambiados (Gson omite los null)
            val body = UpdateTrainerRequest(
                name = s.name.trim().takeIf { s.nameChanged },
                email = s.email.trim().takeIf { s.emailChanged },
                region = s.region.takeIf { s.regionChanged },
            )
            when (val result = trainerRepository.update(trainer.id, body)) {
                is ApiResult.Success -> {
                    val updated = result.data.copy(
                        pokemon_count = result.data.pokemon_count ?: trainer.pokemon_count,
                        pokemon = result.data.pokemon ?: trainer.pokemon,
                    )
                    _uiState.update { fill(it.copy(isSaving = false), updated) }
                    _messages.emit("Perfil actualizado")
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            fieldErrors = result.fieldErrors.mapValues { e -> e.value.firstOrNull().orEmpty() },
                        )
                    }
                    if (result.fieldErrors.isEmpty()) _messages.emit(result.message)
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout() // aunque falle la red, se borra el token local
            _uiState.update { it.copy(sessionClosed = true) }
        }
    }

    fun deleteAccount() {
        val trainer = _uiState.value.trainer ?: return
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            when (val result = trainerRepository.delete(trainer.id)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(accountDeleted = true) }
                    _messages.emit("Tu cuenta y tus Pokémon fueron eliminados")
                    _uiState.update { it.copy(isSaving = false, sessionClosed = true) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _messages.emit(result.message)
                }
            }
        }
    }

    private fun fill(state: ProfileUiState, trainer: TrainerDto) = state.copy(
        trainer = trainer,
        name = trainer.name,
        email = trainer.email,
        region = trainer.region,
    )

    companion object {
        val Factory = viewModelFactory {
            initializer { ProfileViewModel(appContainer.trainerRepository, appContainer.authRepository) }
        }
    }
}
