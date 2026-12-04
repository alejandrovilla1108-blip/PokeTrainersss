package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.ConfirmDialog
import com.example.poketrainer.ui.components.EmptyState
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokemonCard
import com.example.poketrainer.ui.components.typeLabel
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun MyTeamScreen(
    onPokemonClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    viewModel: MyTeamViewModel = viewModel(factory = MyTeamViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }
    MyTeamContent(
        state = state,
        isRefreshing = isRefreshing,
        snackbarHostState = snackbarHostState,
        onRefresh = viewModel::refresh,
        onRetry = { viewModel.load() },
        onPokemonClick = onPokemonClick,
        onAddClick = onAddClick,
        onRelease = viewModel::release,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTeamContent(
    state: UiState<List<PokemonDto>>,
    isRefreshing: Boolean,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onPokemonClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onRelease: (PokemonDto) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val listState = rememberLazyListState()
    val fabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
    var pendingRelease by remember { mutableStateOf<PokemonDto?>(null) }
    var typeFilter by rememberSaveable { mutableStateOf<String?>(null) }

    pendingRelease?.let { pokemon ->
        ConfirmDialog(
            title = stringResource(R.string.team_release_title, pokemon.nombre),
            text = stringResource(R.string.team_release_text),
            confirmLabel = stringResource(R.string.pt_release_action),
            icon = Icons.Default.Delete,
            onConfirm = {
                pendingRelease = null
                onRelease(pokemon)
            },
            onDismiss = { pendingRelease = null },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.pt_my_team))
                        if (state is UiState.Success) {
                            Text(
                                text = pluralStringResource(R.plurals.team_captured_count, state.data.size, state.data.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.pt_refresh))
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                expanded = fabExpanded,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.team_capture)) },
                shape = MaterialTheme.shapes.large,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (state) {
                UiState.Loading -> LoadingView()

                is UiState.Error -> ErrorView(message = state.message, onRetry = onRetry)

                is UiState.Success -> PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    if (state.data.isEmpty()) {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            item {
                                EmptyState(
                                    title = stringResource(R.string.team_empty_title),
                                    subtitle = stringResource(R.string.pt_team_empty_subtitle),
                                    actionLabel = stringResource(R.string.team_empty_action),
                                    onAction = onAddClick,
                                )
                            }
                        }
                    } else {
                        val types = remember(state.data) { state.data.flatMap { it.tipos }.distinct() }
                        val visible = typeFilter?.let { f -> state.data.filter { f in it.tipos } } ?: state.data
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Filtro local por tipo (opcional)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp),
                            ) {
                                FilterChip(
                                    selected = typeFilter == null,
                                    onClick = { typeFilter = null },
                                    label = { Text(stringResource(R.string.team_filter_all)) },
                                )
                                types.forEach { tipo ->
                                    FilterChip(
                                        selected = typeFilter == tipo,
                                        onClick = { typeFilter = if (typeFilter == tipo) null else tipo },
                                        label = { Text(typeLabel(tipo)) },
                                    )
                                }
                            }
                            LazyColumn(
                                state = listState,
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxSize(),
                            ) {
                                items(items = visible, key = { it.id }) { pokemon ->
                                    ReleasableItem(onRequestRelease = { pendingRelease = pokemon }) {
                                        PokemonCard(
                                            pokemon = pokemon,
                                            onClick = { onPokemonClick(pokemon.id) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Deslizar a la izquierda pide confirmación; si se cancela, la tarjeta regresa a su lugar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReleasableItem(
    onRequestRelease: () -> Unit,
    content: @Composable () -> Unit,
) {
    val dismissState = rememberSwipeToDismissBoxState()
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onRequestRelease()
            dismissState.reset()
        }
    }
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 24.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.pt_release_action),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        },
    ) {
        content()
    }
}

@Preview(showBackground = true)
@Composable
private fun MyTeamPreview() {
    PokeTrainerTheme {
        MyTeamContent(
            state = UiState.Success(
                listOf(
                    PokemonDto(1, 1, "Bulbasaur", "grass,poison", 5),
                    PokemonDto(2, 1, "Pikachu", "electric", 16),
                ),
            ),
            isRefreshing = false,
            snackbarHostState = SnackbarHostState(),
            onRefresh = {}, onRetry = {}, onPokemonClick = {}, onAddClick = {}, onRelease = {},
        )
    }
}
