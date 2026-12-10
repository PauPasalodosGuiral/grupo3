package com.fauna.grupo3.repositorio

/**
 * - Autor: Pau Pasalodos
 * - Entidad: Comidas
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Comida
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class ComidaRepository(private val jdbcClient: JdbcClient) {

    // 1. SELECT: Obtener todas las comidas
    fun leerTodasComidas(): MutableList<Comida?> {
        val sql = """
            SELECT id_comida, nombre, descripcion, cantidad_unidades, precio_unidad, foto 
            FROM comidas
        """
        return jdbcClient.sql(sql)
            .query(Comida::class.java)
            .list()
            .toMutableList()
    }

    // 2. SELECT: Buscar por ID utilizando parámetros con nombre (:id)
    fun buscarPorID(id: Int): Comida? {
        val sql = """
            SELECT id_comida, nombre, descripcion, cantidad_unidades, precio_unidad, foto 
            FROM comidas 
            WHERE id_comida = :id
        """
        return jdbcClient.sql(sql)
            .param("id", id)
            .query(Comida::class.java)
            .optional()
            .orElse(null)
    }

    // 3. INSERT: Crear una nueva comida
    fun crear(comida: Comida): Int {
        val sql = """
            INSERT INTO comidas (nombre, descripcion, cantidad_unidades, precio_unidad, foto) 
            VALUES (:nombre, :descripcion, :cantidad_unidades, :precio_unidad, :foto)
        """
        return jdbcClient.sql(sql)
            .param("nombre", comida.nombre)
            .param("descripcion", comida.descripcion)
            .param("cantidad_unidades", comida.cantidad_unidades)
            .param("precio_unidad", comida.precio_unidad)
            .param("foto", comida.foto)
            .update()
    }

    // 4. UPDATE: Modificar una comida existente
    fun actualizar(comida: Comida): Int {
        val sql = """
            UPDATE comidas 
            SET nombre = :nombre, 
                descripcion = :descripcion, 
                cantidad_unidades = :cantidad_unidades, 
                precio_unidad = :precio_unidad, 
                foto = :foto 
            WHERE id_comida = :id
        """
        return jdbcClient.sql(sql)
            .param("nombre", comida.nombre)
            .param("descripcion", comida.descripcion)
            .param("cantidad_unidades", comida.cantidad_unidades)
            .param("precio_unidad", comida.precio_unidad)
            .param("foto", comida.foto)
            .param("id", comida.id_comida)
            .update()
    }

    // 5. DELETE: Borrar por ID
    fun borrarPorId(idComida: Int): Int {
        val sql = "DELETE FROM comidas WHERE id_comida = :id"
        return jdbcClient.sql(sql)
            .param("id", idComida)
            .update()
    }
}