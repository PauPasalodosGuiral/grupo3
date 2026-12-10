package com.fauna.grupo3.modelo
/**
 * Autor: Jonathan Rosa
 * Entidad: Habitat
 * Grupo: 3
 */
data class Vegetacion (
    val id_vegetacion: Int,
    val nombre: String,
    val tipo: String,
    val altura_media: Int,
    val cobertura_media: Double,
    val foto: String? = null
)