package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.EmptyState
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.TrainerCard
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun TrainersScreen(
    onTrainerClick: (Int) -> Unit,
    viewModel: TrainersViewModel = viewModel(factory = TrainersViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val myId by viewModel.myId.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    TrainersContent(
        state = state,
        myId = myId,
        query = query,
        isRefreshing = isRefreshing,
        onQueryChange = viewModel::onQueryChange,
        onRefresh = viewModel::refresh,
        onRetry = viewModel::load,
        onTrainerClick = onTrainerClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainersContent(
    state: UiState<List<TrainerDto>>,
    myId: Int?,
    query: String,
    isRefreshing: Boolean,
    onQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onTrainerClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.pt_trainers)) }) },
        modifier = modifier,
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
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        // Búsqueda local por nombre o región (opcional)
                        item {
                            OutlinedTextField(
                                value = query,
                                onValueChange = onQueryChange,
                                placeholder = { Text(stringResource(R.string.trainers_search)) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                trailingIcon = if (query.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { onQueryChange("") }) {
                                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.form_clear))
                                        }
                                    }
                                } else null,
                                singleLine = true,
                                shape = MaterialTheme.shapes.extraLarge,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (state.data.isEmpty()) {
                            item {
                                EmptyState(
                                    title = stringResource(R.string.pt_trainers_empty_title),
                                    subtitle = stringResource(R.string.pt_trainers_empty_subtitle),
                                    actionLabel = stringResource(R.string.pt_refresh),
                                    onAction = onRefresh,
                                )
                            }
                        }
                        items(items = state.data, key = { it.id }) { trainer ->
                            TrainerCard(
                                trainer = trainer,
                                isMe = trainer.id == myId,
                                onClick = { onTrainerClick(trainer.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TrainersPreview() {
    PokeTrainerTheme {
        TrainersContent(
            state = UiState.Success(
                listOf(
                    TrainerDto(1, "Ash Ketchum", "ash@example.com", "Kanto", pokemon_count = 0),
                    TrainerDto(2, "Misty", "misty@example.com", "Kanto", pokemon_count = 0),
                ),
            ),
            myId = 1,
            query = "",
            isRefreshing = false,
            onQueryChange = {}, onRefresh = {}, onRetry = {}, onTrainerClick = {},
        )
    }
}
