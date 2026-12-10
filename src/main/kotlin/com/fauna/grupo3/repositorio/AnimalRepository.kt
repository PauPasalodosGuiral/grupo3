package com.fauna.grupo3.repositorio

/**
 * - Autor: Pau Pasalodos
 * - Entidad: Animales
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Animal
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class AnimalRepository(private val jdbcClient: JdbcClient) {

    // 1. SELECT: Obtener todos los animales
    fun leerTodosAnimales(): MutableList<Animal?> {
        val sql = """
            SELECT id_animal, nombre, origen, esperanza_vida, peso_medio, foto 
            FROM animales
        """
        return jdbcClient.sql(sql)
            .query(Animal::class.java)
            .list()
            .toMutableList()
    }

    // 2. SELECT: Buscar por ID utilizando parámetros con nombre (:id)
    fun buscarPorID(id: Int): Animal? {
        val sql = """
            SELECT id_animal, nombre, origen, esperanza_vida, peso_medio, foto 
            FROM animales 
            WHERE id_animal = :id
        """
        return jdbcClient.sql(sql)
            .param("id", id)
            .query(Animal::class.java)
            .optional()
            .orElse(null)
    }

    // 3. INSERT: Crear un nuevo animal
    fun crear(animal: Animal): Int {
        val sql = """
            INSERT INTO animales (nombre, origen, esperanza_vida, peso_medio, foto) 
            VALUES (:nombre, :origen, :esperanza_vida, :peso_medio, :foto)
        """
        return jdbcClient.sql(sql)
            .param("nombre", animal.nombre)
            .param("origen", animal.origen)
            .param("esperanza_vida", animal.esperanza_vida)
            .param("peso_medio", animal.peso_medio)
            .param("foto", animal.foto)
            .update() // Devuelve el número de filas afectadas
    }

    // 4. UPDATE: Modificar un animal existente
    fun actualizar(animal: Animal): Int {
        val sql = """
            UPDATE animales 
            SET nombre = :nombre, 
                origen = :origen, 
                esperanza_vida = :esperanza_vida, 
                peso_medio = :peso_medio, 
                foto = :foto 
            WHERE id_animal = :id
        """
        return jdbcClient.sql(sql)
            .param("nombre", animal.nombre)
            .param("origen", animal.origen)
            .param("esperanza_vida", animal.esperanza_vida)
            .param("peso_medio", animal.peso_medio)
            .param("foto", animal.foto)
            .param("id", animal.id_animal)
            .update()
    }

    // 5. DELETE: Borrar por ID
    fun borrarPorId(idAnimal: Int): Int {
        val sql = "DELETE FROM animales WHERE id_animal = :id"
        return jdbcClient.sql(sql)
            .param("id", idAnimal)
            .update()
    }
}