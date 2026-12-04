package com.example.poketrainer.ui

// Saca las iniciales de un nombre. Ej: "Ash Ketchum" → "AK"
fun initials(name: String): String =
    name.trim().split(" ").filter { it.isNotEmpty() }.take(2)
        .joinToString("") { it.take(1).uppercase() }
        .ifEmpty { "E" }
