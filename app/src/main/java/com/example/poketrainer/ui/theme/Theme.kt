package com.example.poketrainer.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = PokeRedLight,
    onPrimary = OnPokeRedLight,
    primaryContainer = PokeRedContainerLight,
    onPrimaryContainer = OnPokeRedContainerLight,
    secondary = PokeBlueLight,
    onSecondary = OnPokeBlueLight,
    secondaryContainer = PokeBlueContainerLight,
    onSecondaryContainer = OnPokeBlueContainerLight,
    tertiary = PokeGoldLight,
    onTertiary = OnPokeGoldLight,
    tertiaryContainer = PokeGoldContainerLight,
    onTertiaryContainer = OnPokeGoldContainerLight,
    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight
)

private val DarkColorScheme = darkColorScheme(
    primary = PokeRedDark,
    onPrimary = OnPokeRedDark,
    primaryContainer = PokeRedContainerDark,
    onPrimaryContainer = OnPokeRedContainerDark,
    secondary = PokeBlueDark,
    onSecondary = OnPokeBlueDark,
    secondaryContainer = PokeBlueContainerDark,
    onSecondaryContainer = OnPokeBlueContainerDark,
    tertiary = PokeGoldDark,
    onTertiary = OnPokeGoldDark,
    tertiaryContainer = PokeGoldContainerDark,
    onTertiaryContainer = OnPokeGoldContainerDark,
    background = BackgroundDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark
)

@Composable
fun PokeTrainerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PokeShapes,
        content = content
    )
}