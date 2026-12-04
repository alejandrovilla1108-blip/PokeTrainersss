package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.ui.components.ErrorBanner
import com.example.poketrainer.ui.components.PokemonSprite
import com.example.poketrainer.ui.components.TypeChip
import com.example.poketrainer.ui.components.pokemonTypeLabels

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonFormScreen(
    isEditMode: Boolean = false,
    initialPokemon: PokemonDto? = null,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onBackClick: () -> Unit,
    onSaveClick: (nombre: String, tipo: String, nivel: Int, spriteUrl: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var nombre by remember(initialPokemon) {
        mutableStateOf(initialPokemon?.name.orEmpty())
    }
    var tipo by remember(initialPokemon) {
        mutableStateOf(initialPokemon?.type.orEmpty())
    }
    var nivelText by remember(initialPokemon) {
        mutableStateOf(initialPokemon?.level?.toString() ?: "5")
    }
    var spriteUrl by remember(initialPokemon) {
        mutableStateOf(initialPokemon?.sprite_url.orEmpty())
    }

    val nivelInt = nivelText.toIntOrNull()
    val isNivelValid = nivelInt != null && nivelInt in 1..100
    val isFormValid = nombre.isNotBlank() && tipo.isNotBlank() && isNivelValid

    val previewTypes = remember(tipo) {
        tipo.split("/")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (isEditMode) R.string.pt_edit_pokemon
                            else R.string.pt_capture_pokemon
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick, enabled = !isLoading) {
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
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            PokemonSprite(
                spriteUrl = spriteUrl.trim().ifBlank { null },
                nombre = if (nombre.isBlank()) {
                    stringResource(R.string.pt_pokemon_unknown_name)
                } else {
                    nombre
                },
                size = 104.dp
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (previewTypes.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    previewTypes.forEach { tipoSeleccionado ->
                        TypeChip(tipo = tipoSeleccionado)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (errorMessage != null) {
                ErrorBanner(message = errorMessage)
                Spacer(modifier = Modifier.height(16.dp))
            }

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text(stringResource(R.string.pt_pokemon_name)) },
                placeholder = { Text(stringResource(R.string.pt_pokemon_name_hint)) },
                singleLine = true,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = tipo,
                onValueChange = { tipo = it },
                label = { Text(stringResource(R.string.pt_pokemon_type_input)) },
                placeholder = { Text(stringResource(R.string.pt_pokemon_type_hint)) },
                singleLine = true,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(pokemonTypeLabels) { (itemType, labelRes) ->
                    val selected = previewTypes.any {
                        it.equals(itemType, ignoreCase = true)
                    }

                    FilterChip(
                        selected = selected,
                        onClick = {
                            tipo = when {
                                selected -> previewTypes
                                    .filterNot { it.equals(itemType, ignoreCase = true) }
                                    .joinToString("/")

                                previewTypes.isEmpty() -> itemType
                                previewTypes.size == 1 -> "${previewTypes.first()}/$itemType"
                                else -> itemType
                            }
                        },
                        enabled = !isLoading,
                        label = { Text(stringResource(labelRes)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = nivelText,
                onValueChange = { input ->
                    if (input.length <= 3 && input.all { it.isDigit() }) {
                        nivelText = input
                    }
                },
                label = { Text(stringResource(R.string.pt_pokemon_level_input)) },
                singleLine = true,
                isError = nivelText.isNotEmpty() && !isNivelValid,
                supportingText = {
                    if (nivelText.isNotEmpty() && !isNivelValid) {
                        Text(stringResource(R.string.pt_pokemon_level_error))
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = spriteUrl,
                onValueChange = { spriteUrl = it },
                label = { Text(stringResource(R.string.pt_sprite_url_optional)) },
                placeholder = { Text(stringResource(R.string.pt_sprite_url_hint)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val level = nivelInt ?: return@Button
                    onSaveClick(
                        nombre.trim(),
                        tipo.trim().lowercase(),
                        level,
                        spriteUrl.trim().ifBlank { null }
                    )
                },
                enabled = !isLoading && isFormValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = stringResource(
                            if (isEditMode) R.string.pt_save_changes
                            else R.string.pt_capture_pokemon
                        )
                    )
                }
            }
        }
    }
}