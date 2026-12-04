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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TrainersViewModel(private val repository: TrainerRepository) : ViewModel() {

    private val trainers = MutableStateFlow<UiState<List<TrainerDto>>>(UiState.Loading)

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /** Lista filtrada localmente por nombre o región: combine(trainersFlow, queryFlow). */
    val uiState: StateFlow<UiState<List<TrainerDto>>> = combine(trainers, _query) { state, q ->
        if (state is UiState.Success && q.isNotBlank()) {
            UiState.Success(
                state.data.filter {
                    it.name.contains(q.trim(), ignoreCase = true) || it.region.contains(q.trim(), ignoreCase = true)
                },
            )
        } else {
            state
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState.Loading)

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    /** Id del entrenador de la sesión, para la etiqueta "Tú". */
    val myId: StateFlow<Int?> = repository.myId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        load()
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun load() {
        viewModelScope.launch {
            trainers.value = UiState.Loading
            trainers.value = fetch()
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            trainers.value = fetch()
            _isRefreshing.value = false
        }
    }

    private suspend fun fetch(): UiState<List<TrainerDto>> =
        when (val result = repository.list()) {
            is ApiResult.Success -> UiState.Success(result.data.data)
            is ApiResult.Error -> UiState.Error(result.message, result.code)
        }

    companion object {
        val Factory = viewModelFactory {
            initializer { TrainersViewModel(appContainer.trainerRepository) }
        }
    }
}
