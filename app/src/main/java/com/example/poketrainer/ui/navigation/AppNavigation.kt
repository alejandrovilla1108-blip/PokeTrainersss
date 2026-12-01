package com.example.poketrainer.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import ui.auth.LoginScreen
import ui.auth.RegisterScreen

@Composable
fun AppNavigation(
    startDestination: NavKey = LoginRoute,
    modifier: Modifier = Modifier
) {
    val backStack = rememberNavBackStack(startDestination)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        entryProvider = entryProvider {
            entry<LoginRoute> {
                LoginScreen(
                    onLoginClick = {_, _ ->
                        backStack.clear()
                        backStack.add(MyTeamRoute)
                    },
                    onNavigateToRegister = {
                        backStack.add(RegisterRoute)
                    }
                )
            }
            entry<RegisterRoute> {
                RegisterScreen(
                    onRegisterClick = {_, _, _, _ ->
                        backStack.clear()
                        backStack.add(MyTeamRoute)
                    },
                    onNavegationBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }
            entry<MyTeamRoute> {
                PlaceholderScreen("Mi Equipo")
            }
            entry<PokemonDetailRoute> { route ->
                PlaceholderScreen("Detalle Pokémon #${route.pokemonId}")
            }
            entry<PokemonFormRoute> { route ->
                val title = if (route.pokemonId == null) "Capturar Pokémon" else "Editar Pokémon #${route.pokemonId}"
                PlaceholderScreen(title)
            }
            entry<TrainersRoute> {
                PlaceholderScreen("Entrenadores")
            }
            entry<TrainerDetailRoute> { route ->
                PlaceholderScreen("Detalle Entrenador #${route.trainerId}")
            }
        }
    )
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(text = title)
    }
}