package com.example.poketrainer.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.repository.PokemonChange
import com.example.poketrainer.data.repository.PokemonRepository
import com.example.poketrainer.di.appContainer
import com.example.poketrainer.ui.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyTeamViewModel(private val repository: PokemonRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<PokemonDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<PokemonDto>>> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // Eventos de una sola vez (Snackbar)
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        load()
        // Este ViewModel sigue vivo mientras MyPokemon esté en el back stack:
        // en lugar de "devolver resultados" se escuchan los cambios del repositorio.
        viewModelScope.launch {
            repository.changes.collect { change ->
                when (change) {
                    PokemonChange.Saved -> load(showLoading = false)
                    is PokemonChange.Released -> removeLocal(change.id)
                }
            }
        }
    }

    fun load(showLoading: Boolean = true) {
        viewModelScope.launch {
            if (showLoading) _uiState.value = UiState.Loading
            _uiState.value = fetch()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _uiState.value = fetch()
            _isRefreshing.value = false
        }
    }

    fun release(pokemon: PokemonDto) {
        viewModelScope.launch {
            when (val result = repository.delete(pokemon.id)) {
                // La tarjeta desaparece al recibir PokemonChange.Released (sin recargar la lista)
                is ApiResult.Success -> _messages.emit(pokemon.nombre + " fue liberado")
                is ApiResult.Error -> _messages.emit(result.message)
            }
        }
    }

    private suspend fun fetch(): UiState<List<PokemonDto>> =
        when (val result = repository.getMyPokemon()) {
            is ApiResult.Success -> UiState.Success(result.data.data)
            is ApiResult.Error -> UiState.Error(result.message, result.code)
        }

    private fun removeLocal(id: Int) = _uiState.update { state ->
        if (state is UiState.Success) UiState.Success(state.data.filterNot { it.id == id }) else state
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { MyTeamViewModel(appContainer.pokemonRepository) }
        }
    }
}
