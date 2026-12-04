package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.TrainerAvatar
import androidx.compose.ui.res.stringResource
import com.example.poketrainer.R
import com.example.poketrainer.ui.components.LevelBadge
import com.example.poketrainer.ui.components.PokemonSprite
import com.example.poketrainer.ui.formatMonthYear
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun TrainerDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onEditProfile: () -> Unit,
    viewModel: TrainerDetailViewModel = viewModel(factory = TrainerDetailViewModel.factory(id)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isMe by viewModel.isMe.collectAsStateWithLifecycle()
    TrainerDetailContent(
        state = state,
        isMe = isMe,
        onRetry = viewModel::load,
        onBackClick = onBack,
        onPokemonClick = onPokemonClick,
        onEditProfile = onEditProfile,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerDetailContent(
    state: UiState<TrainerDto>,
    isMe: Boolean,
    onRetry: () -> Unit,
    onBackClick: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val trainer = (state as? UiState.Success)?.data
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(trainer?.name ?: stringResource(R.string.pt_trainer_profile_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.pt_back)
                        )
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state) {
                UiState.Loading -> LoadingView()

                is UiState.Error -> ErrorView(
                    message = state.message,
                    onRetry = onRetry,
                    isNotFound = state.code == 404,
                    onBack = onBackClick,
                )

                is UiState.Success -> {
                    val data = state.data
                    val team = data.pokemon.orEmpty()
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            TrainerHeader(
                                trainer = data,
                                teamSize = data.pokemon_count ?: team.size,
                                isMe = isMe,
                                onEditProfile = onEditProfile
                            )
                        }
                        if (team.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Text(
                                    text = stringResource(R.string.pt_no_pokemon_yet),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                        items(items = team, key = { it.id }) { pokemon ->
                            TeamPokemonCard(pokemon = pokemon, onClick = { onPokemonClick(pokemon.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrainerHeader(
    trainer: TrainerDto,
    teamSize: Int,
    isMe: Boolean,
    onEditProfile: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        TrainerAvatar(name = trainer.name, size = 88.dp)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = trainer.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        AssistChip(
            onClick = {},
            label = { Text(trainer.region) },
            leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(18.dp)) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(vertical = 12.dp)
            ) {
                StatColumn(value = teamSize.toString(), label = stringResource(R.string.trainer_stat_pokemon), modifier = Modifier.weight(1f))
                VerticalDivider()
                StatColumn(
                    value = formatMonthYear(trainer.created_at).ifEmpty { stringResource(R.string.trainer_unknown_date) },
                    label = stringResource(R.string.trainer_since),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (isMe) {
            Spacer(modifier = Modifier.height(12.dp))
            FilledTonalButton(onClick = onEditProfile) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text(stringResource(R.string.trainer_edit_profile))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.pt_trainer_team_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StatColumn(value: String, label: String, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun TeamPokemonCard(pokemon: PokemonDto, onClick: () -> Unit) {
    ElevatedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            PokemonSprite(spriteUrl = pokemon.sprite_url, nombre = pokemon.nombre, size = 96.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(pokemon.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            LevelBadge(text = stringResource(R.string.pt_level_short, pokemon.nivel))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TrainerDetailPreview() {
    PokeTrainerTheme {
        TrainerDetailContent(
            state = UiState.Success(
                TrainerDto(
                    1, "Ash Ketchum", "ash@example.com", "Kanto",
                    pokemon_count = 1,
                    pokemon = listOf(PokemonDto(1, 1, "Pikachu", "electric", 16)),
                    created_at = "2026-11-24T18:00:00+00:00"
                )
            ),
            isMe = true,
            onRetry = {}, onBackClick = {}, onPokemonClick = {}, onEditProfile = {},
        )
    }
}
