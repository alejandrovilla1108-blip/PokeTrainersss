package com.example.poketrainer.di

import android.content.Context
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.NetworkModule
import com.example.poketrainer.data.repository.AuthRepository
import com.example.poketrainer.data.repository.PokemonRepository
import com.example.poketrainer.data.repository.TrainerRepository

class AppContainer(context: Context) {
    // este guarda y lee la sesión del usuario
    val tokenManager = TokenManager(context.applicationContext)
    // el cliente que hace las peticiones al servidor
    private val api = NetworkModule.createApi(tokenManager)
    // maneja inicio de sesión, registro y cierre de sesión
    val authRepository = AuthRepository(api, tokenManager)
    // maneja la información de los entrenadores
    val trainerRepository = TrainerRepository(api, tokenManager)
    // maneja los Pokémon del entrenador
    val pokemonRepository = PokemonRepository(api)
}

