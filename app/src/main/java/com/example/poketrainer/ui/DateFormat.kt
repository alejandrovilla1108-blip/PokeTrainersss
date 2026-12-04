package com.example.poketrainer.ui

/** "2026-11-24T18:00:00+00:00" -> "24/11/2026" */
fun formatDate(iso: String?): String {
    val parts = iso?.take(10)?.split("-") ?: return ""
    return if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else iso.orEmpty()
}

/** "2026-11-24T18:00:00+00:00" -> "11/2026" */
fun formatMonthYear(iso: String?): String {
    val parts = iso?.take(10)?.split("-") ?: return ""
    return if (parts.size == 3) "${parts[1]}/${parts[0]}" else iso.orEmpty()
}
