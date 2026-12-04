package com.example.poketrainer.ui

// Convierte la fecha del servidor a día/mes/año. Ej: 24/11/2026
fun formatDate(iso: String?): String {
    val parts = iso?.take(10)?.split("-") ?: return ""
    return if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else iso.orEmpty()
}

// Convierte la fecha del servidor a mes/año. Ej: 11/2026
fun formatMonthYear(iso: String?): String {
    val parts = iso?.take(10)?.split("-") ?: return ""
    return if (parts.size == 3) "${parts[1]}/${parts[0]}" else iso.orEmpty()
}
