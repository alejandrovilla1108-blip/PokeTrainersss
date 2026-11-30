package com.example.poketrainer.data.remote

import android.health.connect.datatypes.ExerciseCompletionGoal
import com.google.gson.annotations.SerializedName
import retrofit2.http.Url
//Modelos JSON de los datos
data class TrainerDto (
    val id: Int,
    val name: String,
    val email: String,
    val region: String,
    @SerializedName("pokemon_count") val pokemonCount: Int? = null,
    val pokemon: List<PokemonDto>? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class PokemonDto (
    val id: Int,
    val name: String,
    val type: String,
    val level: Int,
    @SerializedName("sprite_url") val spriteUrl: Int,
    val trainer: TrainerDto? = null,
    @SerializedName("created_at") val createdAt: String? = null
)
{
    val types: List<String>
        get() = type.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

data class AuthResponse(
    val trainer: TrainerDto,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("token_type") val tokenType: String
)
data class DataResponse<T>(val data: T)
data class PageResponse<T>(val data: List<T>, val meta: PageMeta)
data class PageMeta(
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("last_page") val lastPage: Int,
    val total: Int
)
data class MessageResponse(val message: String)
data class ApiErrorResponse(val message: String, val errors: Map<String, List<String>>? = null)