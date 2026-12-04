package com.example.poketrainer.data.remote.dto

data class TrainerDto(
    val id: Int,
    val name: String,
    val email: String,
    val region: String,
    val pokemon_count: Int? = null,
    val pokemon: List<PokemonDto>? = null,
    val created_at: String? = null,
)

data class PokemonDto(
    val id: Int,
    val user_id: Int,
    val nombre: String,
    val tipo: String,
    val nivel: Int,
    // Imagen del Pokémon (puede venir vacía)
    val sprite_url: String? = null,
    // Dueño del Pokémon (solo viene en el detalle)
    val trainer: TrainerDto? = null,
    val created_at: String? = null,
) {
    val tipos: List<String>
        get() = tipo.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

data class AuthResponse(
    val trainer: TrainerDto,
    val access_token: String,
    val token_type: String,
)

data class DataResponse<T>(
    val data: T,
)

data class PageLinks(
    val first: String? = null,
    val last: String? = null,
    val prev: String? = null,
    val next: String? = null,
)

// Información de la página
data class PageMeta(
    val current_page: Int,
    val last_page: Int,
    val per_page: Int? = null,
    val total: Int,
)

// Una lista dividida en páginas
data class PageResponse<T>(
    val data: List<T>,
    val links: PageLinks? = null,
    val meta: PageMeta,
)

// Respuesta que solo trae un mensaje
data class MessageResponse(
    val message: String,
)

// Error que manda el servidor con los errores de cada campo
data class ApiErrorResponse(
    val message: String,
    val errors: Map<String, List<String>>? = null,
)
