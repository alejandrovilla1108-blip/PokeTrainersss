package com.example.poketrainer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.poketrainer.ui.theme.PokeTrainerTheme

/** Imagen remota (Coil). Si no hay URL o falla la descarga se dibuja la Pokébola gris. */
@Composable
fun PokemonSprite(
    spriteUrl: String?,
    nombre: String,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    background: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    var failed by remember(spriteUrl) { mutableStateOf(false) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background),
    ) {
        if (spriteUrl.isNullOrBlank() || failed) {
            PokeballPlaceholder(modifier = Modifier.fillMaxSize())
        } else {
            AsyncImage(
                model = spriteUrl,
                contentDescription = nombre,
                contentScale = ContentScale.Fit,
                onError = { failed = true },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Preview(name = "Fakemon sin imagen", showBackground = true)
@Composable
private fun PreviewPokemonSprite() {
    PokeTrainerTheme { PokemonSprite(spriteUrl = null, nombre = "Fakemon") }
}
