package com.example.poketrainer.data.remote

import com.example.poketrainer.data.local.TokenManager
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Agrega Accept y Authorization a cada petición.
 * Si una ruta protegida responde 401 (token revocado o inválido), borra la sesión local:
 * PokeTrainerNavigation observa isLoggedIn y regresa a Login.
 */
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        // OkHttp ejecuta el interceptor en un hilo de fondo, por eso runBlocking es aceptable aquí.
        val token = runBlocking { tokenManager.token.firstOrNull() }
        val request = chain.request().newBuilder()
            .header("Accept", "application/json")
            .apply { if (!token.isNullOrBlank()) header("Authorization", "Bearer $token") }
            .build()

        val response = chain.proceed(request)
        if (response.code == 401 && !token.isNullOrBlank()) {
            runBlocking { tokenManager.clear() }
        }
        return response
    }
}
