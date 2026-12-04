package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.ui.components.EmptyState
import com.example.poketrainer.ui.components.ErrorBanner
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokemonCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTeamScreen(
    pokemonList: List<PokemonDto> = emptyList(),
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRefresh: () -> Unit = {},
    onPokemonClick: (Int) -> Unit,
    onAddPokemonClick: () -> Unit,
    onNavigateToTrainers: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.pt_my_team)) },
                actions = {
                    IconButton(onClick = onNavigateToTrainers) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = stringResource(R.string.pt_trainers)
                        )
                    }

                    IconButton(onClick = onLogoutClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = stringResource(R.string.pt_logout)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddPokemonClick,
                shape = MaterialTheme.shapes.large
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.pt_capture_pokemon)
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                isLoading && pokemonList.isEmpty() -> {
                    LoadingView(modifier = Modifier.fillMaxSize())
                }

                errorMessage != null && pokemonList.isEmpty() -> {
                    ErrorBanner(
                        message = errorMessage,
                        onRetry = onRefresh,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                    )
                }

                pokemonList.isEmpty() -> {
                    EmptyState(
                        title = stringResource(R.string.pt_team_empty_title),
                        subtitle = stringResource(R.string.pt_team_empty_subtitle),
                        actionLabel = stringResource(R.string.pt_capture_pokemon),
                        onAction = onAddPokemonClick,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (errorMessage != null) {
                            item {
                                ErrorBanner(
                                    message = errorMessage,
                                    onRetry = onRefresh
                                )
                            }
                        }

                        items(
                            items = pokemonList,
                            key = { it.id }
                        ) { pokemon ->
                            PokemonCard(
                                pokemon = pokemon,
                                onClick = { onPokemonClick(pokemon.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}