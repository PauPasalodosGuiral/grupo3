package com.fauna.grupo3.modelo

/**
 * Fila del informe PDF de la tabla intermedia cuidadores_animales.
 * - Autor: Izan Moreno
 * - Grupo: 3
 */
data class PdfCuidadorAnimal(
    val nombreCuidador: String,
    val especialidad: String,
    val nombreAnimal: String,
    val origen: String,
    val tipoCuidado: String
)
