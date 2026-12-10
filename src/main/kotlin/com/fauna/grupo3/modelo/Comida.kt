package com.fauna.grupo3.modelo

/**
 * - Autor: Pau Pasalodos
 * - Entidad: Animales
 * - Grupo: 3
 */
data class Comida(
    val id_comida: Int? = null,
    val nombre: String,
    val descripcion: String,
    val cantidad_unidades: Int,
    val precio_unidad: Double,
    var foto: String?
)