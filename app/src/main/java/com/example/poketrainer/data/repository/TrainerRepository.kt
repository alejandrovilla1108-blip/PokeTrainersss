package com.example.poketrainer.data.repository

import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.PokeApiService
import com.example.poketrainer.data.remote.dto.UpdateTrainerRequest
import com.example.poketrainer.data.safeApiCall

class TrainerRepository (private val api: PokeApiService, private val session: TokenManager) {
    val myId = session.trainerId
    suspend fun list(page: Int = 1) = safeApiCall { api.getTrainer(page) }
    suspend fun detail(id: Int) = safeApiCall { api.getTrainer(id).data }
    suspend fun update(id: Int, body: UpdateTrainerRequest) =
        safeApiCall { api.updateTrainer(id, body).data }
    suspend fun delete(id: Int) = try {
        safeApiCall { api.deleteTrainer(id) }
    } finally { session.clear() }
}