package com.fauna.grupo3.repositorio

/**
 * - Autor: Izan Moreno
 * - Entidad: Cuidadores
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Cuidador
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class CuidadorRepository(private val jdbcClient: JdbcClient) {

    // 1. SELECT: Obtener todos los cuidadores
    fun leerTodosCuidadores(): MutableList<Cuidador?> {
        val sql = """
            SELECT id_cuidador, nombre, especialidad, experiencia, tarifa, foto 
            FROM cuidadores
        """
        return jdbcClient.sql(sql)
            .query(Cuidador::class.java)
            .list()
            .toMutableList()
    }

    // 2. SELECT: Buscar por ID utilizando parámetros con nombre (:id)
    fun buscarPorID(id: Int): Cuidador? {
        val sql = """
            SELECT id_cuidador, nombre, especialidad, experiencia, tarifa, foto 
            FROM cuidadores 
            WHERE id_cuidador = :id
        """
        return jdbcClient.sql(sql)
            .param("id", id)
            .query(Cuidador::class.java)
            .optional()
            .orElse(null)
    }

    // 3. INSERT: Crear un nuevo cuidador
    fun crear(cuidador: Cuidador): Int {
        val sql = """
            INSERT INTO cuidadores (nombre, especialidad, experiencia, tarifa, foto) 
            VALUES (:nombre, :especialidad, :experiencia, :tarifa, :foto)
        """
        return jdbcClient.sql(sql)
            .param("nombre", cuidador.nombre)
            .param("especialidad", cuidador.especialidad)
            .param("experiencia", cuidador.experiencia)
            .param("tarifa", cuidador.tarifa)
            .param("foto", cuidador.foto)
            .update() // Devuelve el número de filas afectadas
    }

    // 4. UPDATE: Modificar un cuidador existente
    fun actualizar(cuidador: Cuidador): Int {
        val sql = """
            UPDATE cuidadores 
            SET nombre = :nombre, 
                especialidad = :especialidad, 
                experiencia = :experiencia, 
                tarifa = :tarifa, 
                foto = :foto 
            WHERE id_cuidador = :id
        """
        return jdbcClient.sql(sql)
            .param("nombre", cuidador.nombre)
            .param("especialidad", cuidador.especialidad)
            .param("experiencia", cuidador.experiencia)
            .param("tarifa", cuidador.tarifa)
            .param("foto", cuidador.foto)
            .param("id", cuidador.id_cuidador)
            .update()
    }

    // 5. DELETE: Borrar por ID
    fun borrarPorId(idCuidador: Int): Int {
        val sql = "DELETE FROM cuidadores WHERE id_cuidador = :id"
        return jdbcClient.sql(sql)
            .param("id", idCuidador)
            .update()
    }
}
