package com.example.poketrainer.ui.theme

import androidx.compose.ui.graphics.Color

val PokeRedLight = Color(0xFFD32F2F)
val OnPokeRedLight = Color(0xFFFFFFFF)
val PokeRedContainerLight = Color(0xFFFFDAD6)
val OnPokeRedContainerLight = Color(0xFF410002)

val PokeBlueLight = Color(0xFF1976D2)
val OnPokeBlueLight = Color(0xFFFFFFFF)
val PokeBlueContainerLight = Color(0xFFD3E4FF)
val OnPokeBlueContainerLight = Color(0xFF001C38)

val PokeGoldLight = Color(0xFFF59E0B)
val OnPokeGoldLight = Color(0xFF261900)
val PokeGoldContainerLight = Color(0xFFFFDEA6)
val OnPokeGoldContainerLight = Color(0xFF271900)

val BackgroundLight = Color(0xFFFAFAFC)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFF1F3F6)
val OnSurfaceLight = Color(0xFF1A1C1E)
val OnSurfaceVariantLight = Color(0xFF44474E)

val PokeRedDark = Color(0xFFFFB4AB)
val OnPokeRedDark = Color(0xFF690005)
val PokeRedContainerDark = Color(0xFF93000A)
val OnPokeRedContainerDark = Color(0xFFFFDAD6)

val PokeBlueDark = Color(0xFFA2C9FF)
val OnPokeBlueDark = Color(0xFF00315B)
val PokeBlueContainerDark = Color(0xFF004881)
val OnPokeBlueContainerDark = Color(0xFFD3E4FF)

val PokeGoldDark = Color(0xFFFFBA38)
val OnPokeGoldDark = Color(0xFF422C00)
val PokeGoldContainerDark = Color(0xFF5F4100)
val OnPokeGoldContainerDark = Color(0xFFFFDEA6)

val BackgroundDark = Color(0xFF121316)
val SurfaceDark = Color(0xFF1A1C20)
val SurfaceVariantDark = Color(0xFF2A2D34)
val OnSurfaceDark = Color(0xFFE3E2E6)
val OnSurfaceVariantDark = Color(0xFFC4C6D0)

val TypeNormal = Color(0xFFA8A77A)
val TypeFire = Color(0xFFEE8130)
val TypeWater = Color(0xFF6390F0)
val TypeElectric = Color(0xFFF7D02C)
val TypeGrass = Color(0xFF7AC74C)
val TypeIce = Color(0xFF96D9D6)
val TypeFighting = Color(0xFFC22E28)
val TypePoison = Color(0xFFA33EA1)
val TypeGround = Color(0xFFE2BF65)
val TypeFlying = Color(0xFFA98FF3)
val TypePsychic = Color(0xFFF95587)
val TypeBug = Color(0xFFA6B91A)
val TypeRock = Color(0xFFB6A136)
val TypeGhost = Color(0xFF735797)
val TypeDragon = Color(0xFF6F35FC)
val TypeDark = Color(0xFF705746)
val TypeSteel = Color(0xFFB7B7CE)
val TypeFairy = Color(0xFFD685AD)

fun pokemonTypeColor(tipo: String): Color = when (tipo.trim().lowercase()) {
    "normal" -> TypeNormal
    "fire", "fuego" -> TypeFire
    "water", "agua" -> TypeWater
    "electric", "eléctrico", "electrico" -> TypeElectric
    "grass", "planta" -> TypeGrass
    "ice", "hielo" -> TypeIce
    "fighting", "lucha" -> TypeFighting
    "poison", "veneno" -> TypePoison
    "ground", "tierra" -> TypeGround
    "flying", "volador" -> TypeFlying
    "psychic", "psíquico", "psiquico" -> TypePsychic
    "bug", "bicho" -> TypeBug
    "rock", "roca" -> TypeRock
    "ghost", "fantasma" -> TypeGhost
    "dragon", "dragón" -> TypeDragon
    "dark", "siniestro" -> TypeDark
    "steel", "acero" -> TypeSteel
    "fairy", "hada" -> TypeFairy
    else -> TypeNormal
}

