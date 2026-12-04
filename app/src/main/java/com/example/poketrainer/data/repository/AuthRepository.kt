package com.example.poketrainer.data.repository

import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.PokeApiService
import com.example.poketrainer.data.remote.dto.AuthResponse
import com.example.poketrainer.data.remote.dto.LoginRequest
import com.example.poketrainer.data.remote.dto.RegisterRequest
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.safeApiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(private val api: PokeApiService, private val tokenManager: TokenManager) {

    val isLoggedIn: Flow<Boolean> = tokenManager.token.map { !it.isNullOrBlank() }

    suspend fun login(email: String, password: String): ApiResult<TrainerDto> =
        start { api.login(LoginRequest(email = email, password = password)) }

    suspend fun register(request: RegisterRequest): ApiResult<TrainerDto> =
        start { api.register(request) }

    /** Aunque la petición falle (sin red), se borra la sesión local. */
    suspend fun logout() {
        try {
            safeApiCall { api.logout() }
        } finally {
            tokenManager.clear()
        }
    }

    private suspend fun start(call: suspend () -> AuthResponse): ApiResult<TrainerDto> =
        when (val result = safeApiCall { call() }) {
            is ApiResult.Success -> {
                tokenManager.save(result.data.access_token, result.data.trainer.id)
                ApiResult.Success(result.data.trainer)
            }
            is ApiResult.Error -> result
        }
}
