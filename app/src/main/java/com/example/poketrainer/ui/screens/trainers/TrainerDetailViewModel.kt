package com.example.poketrainer.ui.screens.trainers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.repository.TrainerRepository
import com.example.poketrainer.di.appContainer
import com.example.poketrainer.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Maneja el detalle de un entrenador
class TrainerDetailViewModel(
    private val id: Int,
    private val repository: TrainerRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<TrainerDto>>(UiState.Loading)
    val uiState: StateFlow<UiState<TrainerDto>> = _uiState.asStateFlow()

    val isMe: StateFlow<Boolean> = repository.myId
        .map { it == id }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.detail(id)) {
                is ApiResult.Success -> UiState.Success(result.data)
                is ApiResult.Error -> UiState.Error(
                    if (result.code == 404) "Entrenador no encontrado" else result.message,
                    result.code
                )
            }
        }
    }

    // Forma de crear este ViewModel con su id
    companion object {
        fun factory(id: Int) = viewModelFactory {
            initializer { TrainerDetailViewModel(id, appContainer.trainerRepository) }
        }
    }
}
