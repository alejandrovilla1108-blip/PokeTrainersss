package com.example.poketrainer.data.repository

import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.PokeApiService
import com.example.poketrainer.data.remote.dto.AuthResponse
import com.example.poketrainer.data.remote.dto.LoginRequest
import com.example.poketrainer.data.remote.dto.RegisterRequest
import com.example.poketrainer.data.safeApiCall
import kotlinx.coroutines.flow.map

class AuthRepository(private val api: PokeApiService, private val session: TokenManager) {
    val isLoggedIn = session.token.map { !it.isNullOrBlank() }
    private suspend fun start(call: suspend () -> AuthResponse) = safeApiCall {
        val response = call()
        session.save(response.access_token, response.trainer.id)
        response.trainer
    }
    suspend fun login(email: String, password: String) =
        start { api.login(LoginRequest(email, password)) }
    suspend fun register(body: RegisterRequest) = start { api.register(body) }
    suspend fun logout() = try {
        safeApiCall { api.logout() }
    } finally { session.clear() }
}