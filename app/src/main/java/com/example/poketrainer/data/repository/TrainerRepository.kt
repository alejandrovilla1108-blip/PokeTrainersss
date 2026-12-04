package com.example.poketrainer.data.repository

import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.PokeApiService
import com.example.poketrainer.data.remote.dto.MessageResponse
import com.example.poketrainer.data.remote.dto.PageResponse
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.remote.dto.UpdateTrainerRequest
import com.example.poketrainer.data.safeApiCall
import kotlinx.coroutines.flow.Flow

class TrainerRepository(private val api: PokeApiService, private val tokenManager: TokenManager) {

    /** Id del entrenador de la sesión (null si no hay sesión). */
    val myId: Flow<Int?> = tokenManager.trainerId

    suspend fun list(page: Int = 1): ApiResult<PageResponse<TrainerDto>> =
        safeApiCall { api.getTrainers(page) }

    suspend fun detail(id: Int): ApiResult<TrainerDto> =
        safeApiCall { api.getTrainer(id).data }

    suspend fun update(id: Int, body: UpdateTrainerRequest): ApiResult<TrainerDto> =
        safeApiCall { api.updateTrainer(id, body).data }

    /** Tras eliminar la cuenta (200) se borra el token local. */
    suspend fun delete(id: Int): ApiResult<MessageResponse> {
        val result = safeApiCall { api.deleteTrainer(id) }
        if (result is ApiResult.Success) tokenManager.clear()
        return result
    }
}
