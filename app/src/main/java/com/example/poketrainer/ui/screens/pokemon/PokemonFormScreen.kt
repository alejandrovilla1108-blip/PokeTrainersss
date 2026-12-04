package com.example.poketrainer.ui.screens.pokemon

import androidx.activity.compose.BackHandler
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.example.poketrainer.R
import com.example.poketrainer.ui.components.typeLabel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.poketrainer.ui.components.ConfirmDialog
import com.example.poketrainer.ui.components.ErrorBanner
import com.example.poketrainer.ui.components.LevelBadge
import com.example.poketrainer.ui.components.PokemonSprite
import com.example.poketrainer.ui.components.TypeChip
import com.example.poketrainer.ui.theme.PokeTrainerTheme
import kotlin.math.roundToInt

private val COMMON_TYPES = listOf(
    "normal", "fire", "water", "electric", "grass", "ice",
    "fighting", "poison", "ground", "flying", "psychic",
    "bug", "rock", "ghost", "dragon", "dark", "steel", "fairy"
)

@Composable
fun PokemonFormScreen(
    pokemonId: Int?,
    onBack: () -> Unit,
    onSaved: (Int) -> Unit,
    viewModel: PokemonFormViewModel = viewModel(factory = PokemonFormViewModel.factory(pokemonId)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val capturedText = state.capturedName?.let { stringResource(R.string.pt_captured, it) }
    val typeUpdatedText = stringResource(R.string.pt_type_updated)
    LaunchedEffect(state.savedPokemonId) {
        val id = state.savedPokemonId ?: return@LaunchedEffect
        if (capturedText != null) {
            // El aviso se muestra aunque Capturar salga del back stack (replaceTop → Detalle).
            val text = if (state.typeUpdated) "$capturedText\n$typeUpdatedText" else capturedText
            Toast.makeText(context, text, Toast.LENGTH_LONG).show()
        }
        onSaved(id)
    }

    // Con cambios sin guardar, atrás (botón, gesto o X) pregunta antes de salir.
    BackHandler(enabled = state.hasChanges) { showDiscardDialog = true }

    fun requestClose() {
        if (state.hasChanges) showDiscardDialog = true else onBack()
    }

    if (showDiscardDialog) {
        ConfirmDialog(
            title = stringResource(R.string.form_discard_title),
            text = stringResource(R.string.form_discard_text),
            confirmLabel = stringResource(R.string.form_discard_action),
            onConfirm = {
                showDiscardDialog = false
                onBack()
            },
            onDismiss = { showDiscardDialog = false },
        )
    }

    PokemonFormContent(
        state = state,
        onNombreChange = viewModel::onNombreChange,
        onTipoChange = viewModel::onTipoChange,
        onNivelChange = viewModel::onNivelChange,
        onSave = viewModel::save,
        onClose = { requestClose() },
        onRetryLoad = viewModel::loadOriginal,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonFormContent(
    state: PokemonFormUiState,
    onNombreChange: (String) -> Unit,
    onTipoChange: (String) -> Unit,
    onNivelChange: (Int) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onRetryLoad: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewTypes = remember(state.tipo) {
        state.tipo.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val nombreError = state.fieldErrors["nombre"]
    val tipoError = state.fieldErrors["tipo"]
    val nivelError = state.fieldErrors["nivel"]

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(if (state.isEdit) R.string.pt_edit_pokemon else R.string.pt_capture_pokemon)) },
                navigationIcon = {
                    IconButton(onClick = onClose, enabled = !state.isLoading) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.form_close))
                    }
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (state.isLoadingOriginal) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) { CircularProgressIndicator() }
            return@Scaffold
        }
        if (state.isEdit && state.original == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                ErrorBanner(
                    message = state.errorMessage ?: stringResource(R.string.form_load_error),
                    onRetry = onRetryLoad,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            return@Scaffold
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Vista previa que se actualiza mientras se escribe
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    PokemonSprite(
                        spriteUrl = state.original?.sprite_url,
                        nombre = state.nombre.ifBlank { stringResource(R.string.pt_pokemon_unknown_name) },
                        size = 72.dp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.nombre.ifBlank { stringResource(R.string.form_new_pokemon) },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            previewTypes.forEach { TypeChip(tipo = it) }
                        }
                    }
                    LevelBadge(
                        text = if (state.original != null && state.nivelChanged) {
                            stringResource(R.string.form_level_change, state.original.nivel, state.nivel)
                        } else stringResource(R.string.pt_level_short, state.nivel)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (state.errorMessage != null) {
                ErrorBanner(message = state.errorMessage)
                Spacer(modifier = Modifier.height(16.dp))
            }

            OutlinedTextField(
                value = state.nombre,
                onValueChange = onNombreChange,
                label = { Text(stringResource(R.string.pt_pokemon_name)) },
                placeholder = { Text(stringResource(R.string.pt_pokemon_name_hint)) },
                singleLine = true,
                isError = nombreError != null,
                supportingText = when {
                    nombreError != null -> { { Text(nombreError) } }
                    state.nombreChanged -> { { Text(stringResource(R.string.form_modified)) } }
                    else -> null
                },
                trailingIcon = if (state.nombre.isNotEmpty()) {
                    {
                        IconButton(onClick = { onNombreChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.form_clear))
                        }
                    }
                } else null,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.form_pokeapi_info),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.tipo,
                onValueChange = onTipoChange,
                label = { Text(stringResource(R.string.pt_pokemon_type_input)) },
                placeholder = { Text(stringResource(R.string.pt_pokemon_type_hint)) },
                singleLine = true,
                isError = tipoError != null,
                supportingText = when {
                    tipoError != null -> { { Text(tipoError) } }
                    state.tipoChanged -> { { Text(stringResource(R.string.form_modified)) } }
                    else -> null
                },
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(COMMON_TYPES) { itemType ->
                    val selected = previewTypes.any { it.equals(itemType, ignoreCase = true) }
                    FilterChip(
                        selected = selected,
                        onClick = {
                            onTipoChange(
                                when {
                                    selected -> previewTypes
                                        .filterNot { it.equals(itemType, ignoreCase = true) }
                                        .joinToString(",")
                                    previewTypes.isEmpty() -> itemType
                                    previewTypes.size == 1 -> "${previewTypes.first()},$itemType"
                                    else -> itemType
                                }
                            )
                        },
                        enabled = !state.isLoading,
                        label = { Text(typeLabel(itemType)) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.pt_level_label),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                LevelBadge(text = stringResource(R.string.pt_level_short, state.nivel))
            }
            Slider(
                value = state.nivel.toFloat(),
                onValueChange = { onNivelChange(it.roundToInt()) },
                valueRange = 1f..100f,
                steps = 98,
                enabled = !state.isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            if (state.isEdit) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onNivelChange(state.nivel - 1) }, enabled = !state.isLoading) { Text(stringResource(R.string.form_minus_one)) }
                    OutlinedButton(onClick = { onNivelChange(state.nivel + 1) }, enabled = !state.isLoading) { Text(stringResource(R.string.form_plus_one)) }
                    OutlinedButton(onClick = { onNivelChange(state.nivel + 5) }, enabled = !state.isLoading) { Text(stringResource(R.string.form_plus_five)) }
                }
            }
            if (nivelError != null) {
                Text(
                    text = nivelError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onSave,
                enabled = !state.isLoading && (!state.isEdit || state.hasChanges),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(stringResource(if (state.isEdit) R.string.pt_save_changes else R.string.team_capture))
                }
            }
            if (state.isEdit && state.hasChanges) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = pluralStringResource(R.plurals.form_unsaved_changes, state.changes, state.changes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PokemonFormPreview() {
    PokeTrainerTheme {
        PokemonFormContent(
            state = PokemonFormUiState(nombre = "Pikachu", tipo = "electric", nivel = 5),
            onNombreChange = {}, onTipoChange = {}, onNivelChange = {},
            onSave = {}, onClose = {}, onRetryLoad = {},
        )
    }
}
