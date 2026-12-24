package com.example.cuponerapapita.model

data class CanjeDto(
    val id: Long = 0,
    val tituloCupon: String,
    val emoji: String? = "🎁",
    val nota: String? = "",
    val fechaHora: String = "",
    val numeroUso: Int = 1,
    val totalCupon: Int = 1,
    val plazoDias: Int? = null,
    val fechaCanjeMs: Long? = null,
    val fechaLimite: String? = null,
    val fechaLimiteMs: Long? = null,
    val tieneFoto: Boolean = false,
    val fotoFechaHora: String? = null
)