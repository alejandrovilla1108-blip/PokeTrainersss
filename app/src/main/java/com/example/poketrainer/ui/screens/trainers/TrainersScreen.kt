package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.components.EmptyState
import com.example.poketrainer.ui.components.ErrorBanner
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.TrainerCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainersScreen(
    trainers: List<TrainerDto> = emptyList(),
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRefresh: () -> Unit = {},
    onBackClick: () -> Unit,
    onTrainerClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.pt_trainers)) },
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
            when {
                isLoading && trainers.isEmpty() -> {
                    LoadingView(modifier = Modifier.fillMaxSize())
                }

                errorMessage != null && trainers.isEmpty() -> {
                    ErrorBanner(
                        message = errorMessage,
                        onRetry = onRefresh,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                    )
                }

                trainers.isEmpty() -> {
                    EmptyState(
                        title = stringResource(R.string.pt_trainers_empty_title),
                        subtitle = stringResource(R.string.pt_trainers_empty_subtitle),
                        actionLabel = stringResource(R.string.pt_refresh),
                        onAction = onRefresh,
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
                            items = trainers,
                            key = { it.id }
                        ) { trainer ->
                            TrainerCard(
                                trainer = trainer,
                                onClick = { onTrainerClick(trainer.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}