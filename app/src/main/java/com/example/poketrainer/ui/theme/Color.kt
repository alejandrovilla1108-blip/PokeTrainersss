package com.example.poketrainer.ui.theme

import androidx.compose.ui.graphics.Color

// Colores del modo claro
val PrimaryLight = Color(0xFFC62828)
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFFFDAD5)
val OnPrimaryContainerLight = Color(0xFF410001)
val SecondaryLight = Color(0xFF1E3A8A)
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFDCE1FF)
val OnSecondaryContainerLight = Color(0xFF001550)
val TertiaryLight = Color(0xFF7A5900)
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFFFE08A)
val OnTertiaryContainerLight = Color(0xFF261A00)
val ErrorLight = Color(0xFFB3261E)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFF9DEDC)
val OnErrorContainerLight = Color(0xFF410E0B)
val SurfaceLight = Color(0xFFFFF8F7)
val OnSurfaceLight = Color(0xFF231918)
val OnSurfaceVariantLight = Color(0xFF534341)
val SurfaceVariantLight = Color(0xFFF5DDDA)
val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFFCF1EF)
val SurfaceContainerLight = Color(0xFFF7EBE9)
val SurfaceContainerHighLight = Color(0xFFF1E5E3)
val SurfaceContainerHighestLight = Color(0xFFEBE0DE)
val OutlineLight = Color(0xFF857371)
val OutlineVariantLight = Color(0xFFD8C2BF)

// Colores del modo oscuro
val PrimaryDark = Color(0xFFFFB4A9)
val OnPrimaryDark = Color(0xFF690002)
val PrimaryContainerDark = Color(0xFF930005)
val OnPrimaryContainerDark = Color(0xFFFFDAD5)
val SecondaryDark = Color(0xFFB7C4FF)
val OnSecondaryDark = Color(0xFF00257E)
val SecondaryContainerDark = Color(0xFF233D8E)
val OnSecondaryContainerDark = Color(0xFFDCE1FF)
val TertiaryDark = Color(0xFFF2C14A)
val OnTertiaryDark = Color(0xFF402D00)
val TertiaryContainerDark = Color(0xFF5C4200)
val OnTertiaryContainerDark = Color(0xFFFFE08A)
val ErrorDark = Color(0xFFF2B8B5)
val OnErrorDark = Color(0xFF601410)
val ErrorContainerDark = Color(0xFF8C1D18)
val OnErrorContainerDark = Color(0xFFF9DEDC)
val SurfaceDark = Color(0xFF1A1110)
val OnSurfaceDark = Color(0xFFF1DFDC)
val OnSurfaceVariantDark = Color(0xFFD8C2BF)
val SurfaceVariantDark = Color(0xFF534341)
val SurfaceContainerLowestDark = Color(0xFF140C0B)
val SurfaceContainerLowDark = Color(0xFF231918)
val SurfaceContainerDark = Color(0xFF271D1C)
val SurfaceContainerHighDark = Color(0xFF322826)
val SurfaceContainerHighestDark = Color(0xFF3D3231)
val OutlineDark = Color(0xFFA08C8A)
val OutlineVariantDark = Color(0xFF534341)

// Color de cada tipo de Pokémon
val TypeFire = Color(0xFFF08030)
val TypeWater = Color(0xFF6890F0)
val TypeGrass = Color(0xFF78C850)
val TypeElectric = Color(0xFFF8D030)
val TypePoison = Color(0xFFA040A0)
val TypeNormal = Color(0xFFA8A878)
val TypePsychic = Color(0xFFF85888)
val TypeIce = Color(0xFF98D8D8)
val TypeFighting = Color(0xFFC03028)
val TypeGround = Color(0xFFE0C068)
val TypeFlying = Color(0xFFA890F0)
val TypeBug = Color(0xFFA8B820)
val TypeRock = Color(0xFFB8A038)
val TypeGhost = Color(0xFF705898)
val TypeDragon = Color(0xFF7038F8)
val TypeDark = Color(0xFF705848)
val TypeSteel = Color(0xFFB8B8D0)
val TypeFairy = Color(0xFFEE99AC)
// Gris para tipos inventados
val TypeUnknown = Color(0xFF9E9E9E)

// Regresa el color de un tipo. Ej: "fire" → naranja
fun pokemonTypeColor(tipo: String): Color = when (tipo.trim().lowercase()) {
    "normal" -> TypeNormal
    "fire" -> TypeFire
    "water" -> TypeWater
    "electric" -> TypeElectric
    "grass" -> TypeGrass
    "ice" -> TypeIce
    "fighting" -> TypeFighting
    "poison" -> TypePoison
    "ground" -> TypeGround
    "flying" -> TypeFlying
    "psychic" -> TypePsychic
    "bug" -> TypeBug
    "rock" -> TypeRock
    "ghost" -> TypeGhost
    "dragon" -> TypeDragon
    "dark" -> TypeDark
    "steel" -> TypeSteel
    "fairy" -> TypeFairy
    else -> TypeUnknown
}

// Dice si el color del tipo es claro para poner letras oscuras encima
fun isLightType(tipo: String): Boolean =
    tipo.trim().lowercase() in setOf("electric", "ice", "ground", "steel", "normal", "fairy")
