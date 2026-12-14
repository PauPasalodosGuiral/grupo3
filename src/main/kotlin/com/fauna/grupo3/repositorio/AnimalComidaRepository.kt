package com.fauna.grupo3.repositorio

/**
 * - Autor: Pau Pasalodos
 * - Entidad: Tabla intermedia animales_comidas
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.RelacionAnimalComida
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class AnimalComidaRepository(private val jdbcClient: JdbcClient) {

    // 1. SELECT: todas las relaciones con los nombres de animal y comida
    fun listarRelaciones(): List<RelacionAnimalComida> {
        val sql = """
            SELECT ac.id_animal AS id_animal,
                   a.nombre AS nombre_animal,
                   ac.id_comida AS id_comida,
                   c.nombre AS nombre_comida,
                   ac.cantidad_diaria AS cantidad_diaria
            FROM animales_comidas ac
            JOIN animales a ON a.id_animal = ac.id_animal
            JOIN comidas c ON c.id_comida = ac.id_comida
            ORDER BY a.nombre ASC, c.nombre ASC
        """.trimIndent()

        return jdbcClient.sql(sql)
            .query { rs, _ ->
                RelacionAnimalComida(
                    idAnimal = rs.getInt("id_animal"),
                    nombreAnimal = rs.getString("nombre_animal") ?: "",
                    idComida = rs.getInt("id_comida"),
                    nombreComida = rs.getString("nombre_comida") ?: "",
                    cantidadDiaria = rs.getDouble("cantidad_diaria")
                )
            }
            .list()
            .filterNotNull()
    }

    // 2. INSERT o UPDATE: si la pareja ya existe, se actualiza la cantidad
    fun guardarRelacion(idAnimal: Int, idComida: Int, cantidadDiaria: Double) {
        val sql = """
            INSERT OR REPLACE INTO animales_comidas (id_animal, id_comida, cantidad_diaria)
            VALUES (:idAnimal, :idComida, :cantidadDiaria)
        """.trimIndent()

        jdbcClient.sql(sql)
            .param("idAnimal", idAnimal)
            .param("idComida", idComida)
            .param("cantidadDiaria", cantidadDiaria)
            .update()
    }

    // 3. DELETE: quitar una relación
    fun borrarRelacion(idAnimal: Int, idComida: Int) {
        val sql = "DELETE FROM animales_comidas WHERE id_animal = :idAnimal AND id_comida = :idComida"

        jdbcClient.sql(sql)
            .param("idAnimal", idAnimal)
            .param("idComida", idComida)
            .update()
    }
}
