package com.example.poketrainer.ui

// Los tres estados posibles de una pantalla que carga datos
sealed interface UiState<out T> {
    // Cargando: se muestra el circulito
    data object Loading : UiState<Nothing>
    // Listo: ya llegaron los datos
    data class Success<T>(val data: T) : UiState<T>
    // Algo salió mal: se muestra el mensaje
    data class Error(val message: String, val code: Int? = null) : UiState<Nothing>
}
