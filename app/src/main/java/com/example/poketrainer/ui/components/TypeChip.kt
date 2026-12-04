package com.example.poketrainer.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.poketrainer.R
import com.example.poketrainer.ui.theme.PokeTrainerTheme
import com.example.poketrainer.ui.theme.isLightType
import com.example.poketrainer.ui.theme.pokemonTypeColor

/** Valor que envía la API → etiqueta en español. */
internal val pokemonTypeLabels = mapOf(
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
    "fairy" to R.string.pt_type_fairy,
)

@Composable
fun typeLabel(tipo: String): String {
    val key = tipo.trim().lowercase()
    val res = pokemonTypeLabels[key]
    return if (res != null) stringResource(res) else tipo.trim()
}

/** Etiqueta no clicable con el color del tipo (gris #9E9E9E si no se reconoce). */
@Composable
fun TypeChip(
    tipo: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = pokemonTypeColor(tipo),
        contentColor = if (isLightType(tipo)) Color(0xFF1F1F1F) else Color.White,
        shape = MaterialTheme.shapes.small,
        modifier = modifier,
    ) {
        Text(
            text = typeLabel(tipo),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Preview(name = "TypeChip", showBackground = true)
@Composable
private fun PreviewTypeChip() {
    PokeTrainerTheme { TypeChip(tipo = "electric") }
}
