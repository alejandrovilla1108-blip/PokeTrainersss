package com.example.poketrainer.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.remote.dto.StorePokemonRequest
import com.example.poketrainer.data.remote.dto.UpdatePokemonRequest
import com.example.poketrainer.data.repository.PokemonRepository
import com.example.poketrainer.di.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonFormUiState(
    val isEdit: Boolean = false,
    val nombre: String = "",
    val tipo: String = "",
    val nivel: Int = 1,
    val isLoading: Boolean = false,
    val isLoadingOriginal: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val savedPokemonId: Int? = null,
    /** Al capturar: nombre devuelto y si PokéAPI reemplazó el tipo enviado. */
    val capturedName: String? = null,
    val typeUpdated: Boolean = false,
    val original: PokemonDto? = null,
) {
    val nombreChanged: Boolean get() = original != null && nombre.trim() != original.nombre
    val tipoChanged: Boolean get() = original != null && tipo.trim().lowercase() != original.tipo
    val nivelChanged: Boolean get() = original != null && nivel != original.nivel
    val changes: Int get() = listOf(nombreChanged, tipoChanged, nivelChanged).count { it }
    val hasChanges: Boolean get() = changes > 0
}

/** El mismo ViewModel sirve para Capturar (pokemonId = null) y Editar. */
class PokemonFormViewModel(
    private val pokemonId: Int?,
    private val repository: PokemonRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokemonFormUiState(isEdit = pokemonId != null))
    val uiState: StateFlow<PokemonFormUiState> = _uiState.asStateFlow()

    init {
        if (pokemonId != null) loadOriginal()
    }

    fun loadOriginal() {
        val id = pokemonId ?: return
        _uiState.update { it.copy(isLoadingOriginal = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = repository.getPokemon(id)) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isLoadingOriginal = false,
                        original = result.data,
                        nombre = result.data.nombre,
                        tipo = result.data.tipo,
                        nivel = result.data.nivel,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoadingOriginal = false, errorMessage = result.message)
                }
            }
        }
    }

    fun onNombreChange(value: String) = _uiState.update {
        it.copy(nombre = value, fieldErrors = it.fieldErrors - "nombre")
    }

    fun onTipoChange(value: String) = _uiState.update {
        it.copy(tipo = value, fieldErrors = it.fieldErrors - "tipo")
    }

    fun onNivelChange(value: Int) = _uiState.update {
        it.copy(nivel = value.coerceIn(1, 100), fieldErrors = it.fieldErrors - "nivel")
    }

    fun save() {
        val s = _uiState.value
        if (s.isLoading) return

        val errors = buildMap {
            when {
                s.nombre.isBlank() -> put("nombre", "El nombre es obligatorio")
                s.nombre.length > 255 -> put("nombre", "Máximo 255 caracteres")
            }
            if (s.tipo.isBlank()) put("tipo", "El tipo es obligatorio")
            if (s.nivel !in 1..100) put("nivel", "El nivel debe estar entre 1 y 100")
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldErrors = emptyMap()) }
        viewModelScope.launch {
            val nombre = s.nombre.trim()
            val tipo = s.tipo.trim().lowercase()
            val result = if (pokemonId == null) {
                repository.create(StorePokemonRequest(nombre = nombre, tipo = tipo, nivel = s.nivel))
            } else {
                // Solo se envían los campos modificados; Gson omite los null.
                repository.update(
                    pokemonId,
                    UpdatePokemonRequest(
                        nombre = nombre.takeIf { s.nombreChanged },
                        tipo = tipo.takeIf { s.tipoChanged },
                        nivel = s.nivel.takeIf { s.nivelChanged },
                    )
                )
            }
            when (result) {
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        savedPokemonId = result.data.id,
                        capturedName = if (pokemonId == null) result.data.nombre else null,
                        typeUpdated = pokemonId == null && result.data.tipo.lowercase() != tipo,
                    )
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = when {
                            result.code == 403 -> "No puedes editar un Pokémon de otro entrenador"
                            result.fieldErrors.isNotEmpty() -> null
                            else -> result.message
                        },
                        fieldErrors = result.fieldErrors.mapValues { e -> e.value.firstOrNull().orEmpty() },
                    )
                }
            }
        }
    }

    companion object {
        fun factory(pokemonId: Int?) = viewModelFactory {
            initializer { PokemonFormViewModel(pokemonId, appContainer.pokemonRepository) }
        }
    }
}
