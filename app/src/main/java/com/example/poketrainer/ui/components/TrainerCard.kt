package com.example.poketrainer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.initials
import com.example.poketrainer.ui.theme.PillShape
import com.example.poketrainer.ui.theme.PokeTrainerTheme

/** Avatar circular con las iniciales del entrenador. */
@Composable
fun TrainerAvatar(
    name: String,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondary),
    ) {
        Text(
            text = initials(name),
            style = if (size >= 64.dp) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondary,
        )
    }
}

/** OutlinedCard: avatar, nombre, "Región · N Pokémon", hasta 4 mini-sprites y etiqueta "Tú". */
@Composable
fun TrainerCard(
    trainer: TrainerDto,
    isMe: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val team = trainer.pokemon.orEmpty()
    val count = trainer.pokemon_count ?: team.size
    OutlinedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TrainerAvatar(name = trainer.name, size = 44.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = trainer.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.pt_trainer_region_count, trainer.region, count),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (isMe) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        shape = PillShape,
                    ) {
                        Text(
                            text = stringResource(R.string.pt_you),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (team.isEmpty()) {
                Text(
                    text = stringResource(R.string.pt_no_pokemon_yet),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    team.take(4).forEach { pokemon ->
                        PokemonSprite(spriteUrl = pokemon.sprite_url, nombre = pokemon.nombre, size = 32.dp)
                    }
                    if (team.size > 4) {
                        Text(
                            text = stringResource(R.string.pt_more_count, team.size - 4),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewTrainerCard() {
    PokeTrainerTheme {
        TrainerCard(
            trainer = TrainerDto(
                1, "Ash Ketchum", "ash@example.com", "Kanto", pokemon_count = 1,
                pokemon = listOf(PokemonDto(1, 1, "Pikachu", "electric", 16)),
            ),
            isMe = true,
            onClick = {},
        )
    }
}
