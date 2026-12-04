package com.example.poketrainer.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// Pantalla de carga al abrir la app
@Serializable data object Splash : NavKey
// Iniciar sesión
@Serializable data object Login : NavKey
// Crear cuenta
@Serializable data object Register : NavKey
// Mi equipo (lista de mis Pokémon)
@Serializable data object MyPokemon : NavKey
// Capturar un Pokémon
@Serializable data object CreatePokemon : NavKey
// Detalle de un Pokémon (recibe su id)
@Serializable data class PokemonDetail(val id: Int) : NavKey
// Editar un Pokémon (recibe su id)
@Serializable data class EditPokemon(val id: Int) : NavKey
// Lista de entrenadores
@Serializable data object Trainers : NavKey
// Detalle de un entrenador (recibe su id)
@Serializable data class TrainerDetail(val id: Int) : NavKey
// Mi perfil
@Serializable data object Profile : NavKey
