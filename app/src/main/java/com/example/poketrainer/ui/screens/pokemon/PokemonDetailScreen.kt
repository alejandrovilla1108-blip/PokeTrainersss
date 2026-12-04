package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.ConfirmDialog
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokemonSprite
import com.example.poketrainer.ui.components.TrainerAvatar
import com.example.poketrainer.ui.components.TypeChip
import com.example.poketrainer.ui.formatDate
import com.example.poketrainer.ui.theme.PokeTrainerTheme
import com.example.poketrainer.ui.theme.TypeUnknown
import com.example.poketrainer.ui.theme.pokemonTypeColor

@Composable
fun PokemonDetailScreen(
    id: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onTrainerClick: (Int) -> Unit,
    viewModel: PokemonDetailViewModel = viewModel(factory = PokemonDetailViewModel.factory(id)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isOwner by viewModel.isOwner.collectAsStateWithLifecycle()
    val isDeleting by viewModel.isDeleting.collectAsStateWithLifecycle()
    val released by viewModel.released.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }
    // Tras liberar se regresa; la lista se actualiza sola con PokemonChange.Released.
    LaunchedEffect(released) {
        if (released) onBack()
    }

    PokemonDetailContent(
        state = state,
        isOwner = isOwner,
        isDeleting = isDeleting,
        snackbarHostState = snackbarHostState,
        onRetry = { viewModel.load() },
        onBack = onBack,
        onEdit = onEdit,
        onRelease = viewModel::release,
        onTrainerClick = onTrainerClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailContent(
    state: UiState<PokemonDto>,
    isOwner: Boolean,
    isDeleting: Boolean,
    snackbarHostState: SnackbarHostState,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onRelease: () -> Unit,
    onTrainerClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showReleaseDialog by rememberSaveable { mutableStateOf(false) }
    val pokemon = (state as? UiState.Success)?.data

    if (showReleaseDialog && pokemon != null) {
        ConfirmDialog(
            title = stringResource(R.string.team_release_title, pokemon.nombre),
            text = stringResource(R.string.team_release_text),
            confirmLabel = stringResource(R.string.pt_release_action),
            icon = Icons.Default.Delete,
            onConfirm = {
                showReleaseDialog = false
                onRelease()
            },
            onDismiss = { showReleaseDialog = false },
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier,
    ) { innerPadding ->
        when (state) {
            UiState.Loading -> DetailTopBarBox(onBack = onBack) { LoadingView() }

            is UiState.Error -> DetailTopBarBox(onBack = onBack) {
                ErrorView(
                    message = state.message,
                    onRetry = onRetry,
                    isNotFound = state.code == 404,
                    onBack = onBack,
                )
            }

            is UiState.Success -> {
                val p = state.data
                val tint = p.tipos.firstOrNull()?.let { pokemonTypeColor(it) } ?: TypeUnknown
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                        .verticalScroll(rememberScrollState()),
                ) {
                    // Encabezado con degradado del primer tipo (20 % → 10 %) y TopAppBar transparente
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.verticalGradient(listOf(tint.copy(alpha = 0.2f), tint.copy(alpha = 0.1f))),
                                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
                            ),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            TopAppBar(
                                title = {},
                                navigationIcon = {
                                    IconButton(onClick = onBack) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.pt_back))
                                    }
                                },
                                actions = {
                                    if (isOwner) {
                                        IconButton(onClick = onEdit, enabled = !isDeleting) {
                                            Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.pt_edit_pokemon))
                                        }
                                        IconButton(onClick = { showReleaseDialog = true }, enabled = !isDeleting) {
                                            if (isDeleting) {
                                                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(12.dp))
                                            } else {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = stringResource(R.string.pt_release_pokemon),
                                                    tint = MaterialTheme.colorScheme.error,
                                                )
                                            }
                                        }
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                            )
                            PokemonSprite(
                                spriteUrl = p.sprite_url,
                                nombre = p.nombre,
                                size = 168.dp,
                                background = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = p.nombre,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                p.tipos.forEach { TypeChip(tipo = it) }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(20.dp),
                    ) {
                        // Tarjeta de nivel
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = stringResource(R.string.pt_level_label),
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = stringResource(R.string.detail_level_value, p.nivel),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { p.nivel.coerceIn(0, 100) / 100f },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }

                        // Datos: entrenador, región y fecha de captura
                        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                            val trainerName = p.trainer?.name ?: stringResource(R.string.pt_trainer_id_value, p.user_id)
                            ListItem(
                                headlineContent = { Text(trainerName) },
                                overlineContent = { Text(stringResource(R.string.detail_trainer)) },
                                leadingContent = { TrainerAvatar(name = trainerName, size = 40.dp) },
                                trailingContent = {
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clickable { onTrainerClick(p.user_id) },
                            )
                            val region = p.trainer?.region
                            if (region != null) {
                                HorizontalDivider()
                                ListItem(
                                    headlineContent = { Text(region) },
                                    overlineContent = { Text(stringResource(R.string.pt_region)) },
                                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                )
                            }
                            if (!p.created_at.isNullOrBlank()) {
                                HorizontalDivider()
                                ListItem(
                                    headlineContent = { Text(formatDate(p.created_at)) },
                                    overlineContent = { Text(stringResource(R.string.pt_capture_date_label)) },
                                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** TopAppBar simple con flecha atrás mientras se carga o hay error. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailTopBarBox(onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.pt_pokemon_detail_title)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.pt_back))
                }
            },
        )
        Box(modifier = Modifier.weight(1f)) { content() }
    }
}

@Preview(showBackground = true)
@Composable
private fun PokemonDetailPreview() {
    PokeTrainerTheme {
        PokemonDetailContent(
            state = UiState.Success(
                PokemonDto(
                    1, 1, "Bulbasaur", "grass,poison", 5,
                    trainer = TrainerDto(1, "Ash Ketchum", "ash@example.com", "Kanto"),
                    created_at = "2026-11-24T18:00:00+00:00",
                ),
            ),
            isOwner = true,
            isDeleting = false,
            snackbarHostState = SnackbarHostState(),
            onRetry = {}, onBack = {}, onEdit = {}, onRelease = {}, onTrainerClick = {},
        )
    }
}
