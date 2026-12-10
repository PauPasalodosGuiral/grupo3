package com.fauna.grupo3.modelo

data class Vegetacion (
    val idVegetacion: Int,
    val nombre: String,
    val tipo: String,
    val alturaMedia: Int,
    val coberturaMedia: Double,
    val foto: String? = null
)