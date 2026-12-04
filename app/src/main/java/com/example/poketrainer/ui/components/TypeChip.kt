package com.example.poketrainer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.poketrainer.R
import com.example.poketrainer.ui.theme.PokeTrainerTheme
import com.example.poketrainer.ui.theme.pokemonTypeColor

internal val pokemonTypeLabels = listOf(
    "normal" to R.string.pt_type_normal,
    "fire" to R.string.pt_type_fire,
    "water" to R.string.pt_type_water,
    "electric" to R.string.pt_type_electric,
    "grass" to R.string.pt_type_grass,
    "ice" to R.string.pt_type_ice,
    "fighting" to R.string.pt_type_fighting,
    "poison" to R.string.pt_type_poison,
    "ground" to R.string.pt_type_ground,
    "flying" to R.string.pt_type_flying,
    "psychic" to R.string.pt_type_psychic,
    "bug" to R.string.pt_type_bug,
    "rock" to R.string.pt_type_rock,
    "ghost" to R.string.pt_type_ghost,
    "dragon" to R.string.pt_type_dragon,
    "dark" to R.string.pt_type_dark,
    "steel" to R.string.pt_type_steel,
    "fairy" to R.string.pt_type_fairy
)

@Composable
fun TypeChip(
    tipo: String,
    modifier: Modifier = Modifier
) {
    val bgColor = pokemonTypeColor(tipo)
    val nombreTipo = tipo.trim()

    val etiquetaRes = pokemonTypeLabels.firstOrNull { (valorApi, _) ->
        valorApi.equals(nombreTipo, ignoreCase = true)
    }?.second

    val etiqueta = if (etiquetaRes != null) {
        stringResource(etiquetaRes)
    } else {
        nombreTipo.replaceFirstChar { it.uppercase() }
    }

    Text(
        text = etiqueta,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Preview(name = "Etiqueta de tipo Grass", showBackground = true)
@Composable
private fun PreviewTypeChip() {
    PokeTrainerTheme {
        TypeChip(tipo = "grass")
    }
}