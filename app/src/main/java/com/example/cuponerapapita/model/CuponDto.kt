package com.example.cuponerapapita.model

data class CuponDto(
    val id: Long = 0,
    val titulo: String,
    val descripcion: String? = "",
    val emoji: String? = "🎁",
    val total: Int,
    val usados: Int = 0,
    val plazoDias: Int? = null
) {
    val disponibles: Int get() = (total - usados).coerceAtLeast(0)
}