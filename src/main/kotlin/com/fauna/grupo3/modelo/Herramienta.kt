package com.fauna.grupo3.modelo

/**
 * - Autor: Izan Moreno
 * - Entidad: Herramientas
 * - Grupo: 3
 */
data class Herramienta(
    val id_herramienta: Int? = null,
    val nombre: String,
    val tipo: String,
    val horas_Disponibles: Int,
    val precio: Double,
    var foto: String?
)
