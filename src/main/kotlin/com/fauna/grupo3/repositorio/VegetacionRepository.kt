package com.fauna.grupo3.repositorio

/**
 * - Autor: Jonathan Rosa Aledón
 * - Entidad: Vegetacion
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Vegetacion
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.jdbc.support.GeneratedKeyHolder
import org.springframework.stereotype.Repository

@Repository
class VegetacionRepository(private val jdbcClient: JdbcClient) {

    // 1. SELECT: Obtener toda la vegetación
    fun leerTodasVegetaciones(): MutableList<Vegetacion?> {
        val sql = """
            SELECT id_vegetacion, nombre, tipo, altura_media, cobertura_media, foto
            FROM vegetaciones
            ORDER BY id_vegetacion
        """
        return jdbcClient.sql(sql)
            .query(Vegetacion::class.java)
            .list()
            .toMutableList()
    }

    // 2. SELECT: Buscar por ID utilizando parámetros con nombre (:id)
    fun buscarPorID(id: Int): Vegetacion? {
        val sql = """
            SELECT id_vegetacion, nombre, tipo, altura_media, cobertura_media, foto
            FROM vegetaciones
            WHERE id_vegetacion = :id
        """
        return jdbcClient.sql(sql)
            .param("id", id)
            .query(Vegetacion::class.java)
            .optional()
            .orElse(null)
    }

    // 3. INSERT: Crear nueva vegetación (devuelve el objeto con el ID generado)
    fun crear(vegetacion: Vegetacion): Vegetacion {
        val sql = """
            INSERT INTO vegetaciones (nombre, tipo, altura_media, cobertura_media, foto)
            VALUES (:nombre, :tipo, :altura_media, :cobertura_media, :foto)
        """
        val keyHolder = GeneratedKeyHolder()
        jdbcClient.sql(sql)
            .param("nombre", vegetacion.nombre)
            .param("tipo", vegetacion.tipo)
            .param("altura_media", vegetacion.altura_media)
            .param("cobertura_media", vegetacion.cobertura_media)
            .param("foto", vegetacion.foto?.ifBlank { null })
            .update(keyHolder)
        return vegetacion.copy(id_vegetacion = keyHolder.key?.toInt() ?: 0)
    }

    // 4. UPDATE: Modificar una vegetación existente
    fun actualizar(vegetacion: Vegetacion): Int {
        val sql = """
            UPDATE vegetaciones
            SET nombre = :nombre,
                tipo = :tipo,
                altura_media = :altura_media,
                cobertura_media = :cobertura_media,
                foto = :foto
            WHERE id_vegetacion = :id
        """
        return jdbcClient.sql(sql)
            .param("nombre", vegetacion.nombre)
            .param("tipo", vegetacion.tipo)
            .param("altura_media", vegetacion.altura_media)
            .param("cobertura_media", vegetacion.cobertura_media)
            .param("foto", vegetacion.foto?.ifBlank { null })
            .param("id", vegetacion.id_vegetacion)
            .update()
    }

    // 5. DELETE: Borrar por ID
    fun borrarPorId(id: Int): Int {
        val sql = "DELETE FROM vegetaciones WHERE id_vegetacion = :id"
        return jdbcClient.sql(sql)
            .param("id", id)
            .update()
    }
}