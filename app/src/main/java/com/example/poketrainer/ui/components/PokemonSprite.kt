package com.example.poketrainer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.poketrainer.ui.theme.PokeTrainerTheme

@Composable
fun PokemonSprite(
    spriteUrl: String?,
    nombre: String,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (spriteUrl.isNullOrBlank()) {
            PokeballPlaceholder(
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AsyncImage(
                model = spriteUrl,
                contentDescription = nombre,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Preview(name = "Fakemon sin imagen", showBackground = true)
@Composable
private fun PreviewPokemonSprite() {
    PokeTrainerTheme {
        PokemonSprite(
            spriteUrl = null,
            nombre = "Fakemon"
        )
    }
}