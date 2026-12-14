package com.fauna.grupo3.repositorio

/**
 * - Autor: Izan Moreno
 * - Entidad: Herramientas
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Herramienta
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class HerramientaRepository(private val jdbcClient: JdbcClient) {

    // 1. SELECT: Obtener todas las herramientas
    fun leerTodasHerramientas(): MutableList<Herramienta?> {
        val sql = """
            SELECT id_herramienta, nombre, tipo, horas_Disponibles, precio, foto 
            FROM herramientas
        """
        return jdbcClient.sql(sql)
            .query(Herramienta::class.java)
            .list()
            .toMutableList()
    }

    // 2. SELECT: Buscar por ID utilizando parámetros con nombre (:id)
    fun buscarPorID(id: Int): Herramienta? {
        val sql = """
            SELECT id_herramienta, nombre, tipo, horas_Disponibles, precio, foto 
            FROM herramientas 
            WHERE id_herramienta = :id
        """
        return jdbcClient.sql(sql)
            .param("id", id)
            .query(Herramienta::class.java)
            .optional()
            .orElse(null)
    }

    // 3. INSERT: Crear una nueva herramienta
    fun crear(herramienta: Herramienta): Int {
        val sql = """
            INSERT INTO herramientas (nombre, tipo, horas_Disponibles, precio, foto) 
            VALUES (:nombre, :tipo, :horas_Disponibles, :precio, :foto)
        """
        return jdbcClient.sql(sql)
            .param("nombre", herramienta.nombre)
            .param("tipo", herramienta.tipo)
            .param("horas_Disponibles", herramienta.horas_Disponibles)
            .param("precio", herramienta.precio)
            .param("foto", herramienta.foto)
            .update()
    }

    // 4. UPDATE: Modificar una herramienta existente
    fun actualizar(herramienta: Herramienta): Int {
        val sql = """
            UPDATE herramientas 
            SET nombre = :nombre, 
                tipo = :tipo, 
                horas_Disponibles = :horas_Disponibles, 
                precio = :precio, 
                foto = :foto 
            WHERE id_herramienta = :id
        """
        return jdbcClient.sql(sql)
            .param("nombre", herramienta.nombre)
            .param("tipo", herramienta.tipo)
            .param("horas_Disponibles", herramienta.horas_Disponibles)
            .param("precio", herramienta.precio)
            .param("foto", herramienta.foto)
            .param("id", herramienta.id_herramienta)
            .update()
    }

    // 5. DELETE: Borrar por ID
    fun borrarPorId(idHerramienta: Int): Int {
        val sql = "DELETE FROM herramientas WHERE id_herramienta = :id"
        return jdbcClient.sql(sql)
            .param("id", idHerramienta)
            .update()
    }
}
