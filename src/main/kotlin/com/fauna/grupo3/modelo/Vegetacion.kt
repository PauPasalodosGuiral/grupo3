package com.fauna.grupo3.modelo
/**
 * Autor: Jonathan Rosa
 * Entidad: Habitat
 * Grupo: 3
 */
data class Vegetacion (
    val idVegetacion: Int,
    val nombre: String,
    val tipo: String,
    val alturaMedia: Int,
    val coberturaMedia: Double,
    val foto: String? = null
)