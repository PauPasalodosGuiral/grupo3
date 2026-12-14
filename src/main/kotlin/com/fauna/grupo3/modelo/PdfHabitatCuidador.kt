package com.fauna.grupo3.modelo

/**
 * Fila del informe PDF de la tabla intermedia habitats_cuidadores.
 * - Autor: Jonathan Rosa Aledón
 * - Grupo: 3
 */
data class PdfHabitatCuidador(
    val nombreHabitat: String,
    val clima: String,
    val nombreCuidador: String,
    val especialidad: String,
    val tarifa: Double,
    val turno: String
)
