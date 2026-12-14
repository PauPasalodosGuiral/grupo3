package com.fauna.grupo3.modelo

data class PdfAnimalEnHabitat(
    val nombreHabitat: String,
    val clima: String,
    val nombreAnimal: String,
    val origen: String,
    val esperanzaVida: Int,
    val pesoMedio: Double,
    val fechaIngreso: String
)