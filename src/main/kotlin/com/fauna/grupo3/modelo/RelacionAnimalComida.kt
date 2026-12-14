package com.fauna.grupo3.modelo

/**
 * - Autor: Pau Pasalodos
 * - Entidad: Tabla intermedia animales_comidas (fila para mostrar en la vista)
 * - Grupo: 3
 */
data class RelacionAnimalComida(
    val idAnimal: Int,
    val nombreAnimal: String,
    val idComida: Int,
    val nombreComida: String,
    val cantidadDiaria: Double
)
