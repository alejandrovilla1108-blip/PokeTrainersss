package com.example.poketrainer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.ui.screens.pokemon.MyTeamScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonFormScreen
import com.example.poketrainer.ui.screens.trainers.TrainerDetailScreen
import com.example.poketrainer.ui.screens.trainers.TrainersScreen
import com.example.poketrainer.ui.screens.auth.LoginScreen
import com.example.poketrainer.ui.screens.auth.RegisterScreen

@Composable
fun AppNavigation(
    container: AppContainer,
    modifier: Modifier = Modifier
) {
    val backStack = rememberNavBackStack(LoginRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        entryProvider = entryProvider {
            entry<LoginRoute> {
                LoginScreen(
                    onLoginClick = { _, _ ->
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
                    onRegisterClick = { _, _, _, _ ->
                        backStack.clear()
                        backStack.add(MyTeamRoute)
                    },
                    onNavegationBack = {
                        backStack.removeLastOrNull()
                    }
                )
            }

            entry<MyTeamRoute> {
                MyTeamScreen(
                    onPokemonClick = { id ->
                        backStack.add(PokemonDetailRoute(id))
                    },
                    onAddPokemonClick = {
                        backStack.add(PokemonFormRoute())
                    },
                    onNavigateToTrainers = {
                        backStack.add(TrainersRoute)
                    },
                    onLogoutClick = {
                        backStack.clear()
                        backStack.add(LoginRoute)
                    }
                )
            }

            entry<PokemonDetailRoute> {
                PokemonDetailScreen(
                    onBackClick = {
                        backStack.removeLastOrNull()
                    },
                    onEditClick = { id ->
                        backStack.add(PokemonFormRoute(pokemonId = id))
                    },
                    onConfirmDelete = {
                        backStack.removeLastOrNull()
                    }
                )
            }

            entry<PokemonFormRoute> { route ->
                PokemonFormScreen(
                    isEditMode = route.pokemonId != null,
                    onBackClick = {
                        backStack.removeLastOrNull()
                    },
                    onSaveClick = { _, _, _, _ ->
                        backStack.removeLastOrNull()
                    }
                )
            }

            entry<TrainersRoute> {
                TrainersScreen(
                    onBackClick = {
                        backStack.removeLastOrNull()
                    },
                    onTrainerClick = { id ->
                        backStack.add(TrainerDetailRoute(id))
                    }
                )
            }

            entry<TrainerDetailRoute> {
                TrainerDetailScreen(
                    onBackClick = {
                        backStack.removeLastOrNull()
                    },
                    onPokemonClick = { id ->
                        backStack.add(PokemonDetailRoute(id))
                    }
                )
            }
        }
    )
}