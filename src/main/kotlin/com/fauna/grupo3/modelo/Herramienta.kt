package com.fauna.grupo3.modelo

data class Herramienta(
    val id: Int? = null,
    val nombre: String,
    val tipo: String,
    val horasDisponibles: Int,
    val precio: Double,
    var foto: String? = null
)