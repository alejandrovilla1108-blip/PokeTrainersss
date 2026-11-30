package com.example.poketrainer.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object LoginRoute : NavKey

@Serializable
data object RegisterRoute : NavKey

@Serializable
data object MyTeamRoute : NavKey

@Serializable
data class PokemonDetailRoute(val pokemonId: Int) : NavKey

@Serializable
data class PokemonFormRoute(val pokemonId: Int? = null) : NavKey

@Serializable
data object TrainersRoute : NavKey

@Serializable
data class TrainerDetailRoute(val trainerId: Int) : NavKey