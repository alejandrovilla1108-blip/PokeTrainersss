package com.example.poketrainer.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.poketrainer.ui.navigation.TopLevelDestination
import com.example.poketrainer.ui.theme.PokeTrainerTheme

/** NavigationBar con las 3 pestañas. La dibuja PokeTrainerNavigation, no cada pantalla. */
@Composable
fun PokeTrainerNavigationBar(
    selected: TopLevelDestination,
    onSelect: (TopLevelDestination) -> Unit,
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { if (tab != selected) onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
            )
        }
    }
}

@Preview
@Composable
private fun PreviewNavigationBar() {
    PokeTrainerTheme { PokeTrainerNavigationBar(selected = TopLevelDestination.TEAM, onSelect = {}) }
}
