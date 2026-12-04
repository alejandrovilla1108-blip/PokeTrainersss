package com.example.poketrainer.data.remote.dto

/*
 * Los nombres snake_case de la API se mapean sin anotaciones:
 * Gson usa FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES (ver NetworkModule),
 * así que cada propiedad se llama igual que el campo JSON.
 */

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
    val tipo: String, // "grass,poison"
    val nivel: Int,
    val sprite_url: String? = null,
    val trainer: TrainerDto? = null, // solo en GET pokemons/{id}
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

data class PageMeta(
    val current_page: Int,
    val last_page: Int,
    val per_page: Int? = null,
    val total: Int,
)

data class PageResponse<T>(
    val data: List<T>,
    val links: PageLinks? = null,
    val meta: PageMeta,
)

data class MessageResponse(
    val message: String,
)

data class ApiErrorResponse(
    val message: String,
    val errors: Map<String, List<String>>? = null,
)
