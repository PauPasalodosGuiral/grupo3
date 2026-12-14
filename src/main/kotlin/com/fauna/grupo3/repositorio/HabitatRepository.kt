package com.fauna.grupo3.repositorio

/**
 * - Autor: Jonathan Rosa Aledón
 * - Entidad: Habitat
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Habitat
import com.fauna.grupo3.modelo.PdfAnimalEnHabitat
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.jdbc.support.GeneratedKeyHolder
import org.springframework.stereotype.Repository

@Repository
class HabitatRepository(private val jdbcClient: JdbcClient) {

    // 1. SELECT: Obtener todos los hábitats
    fun leerTodosHabitats(): MutableList<Habitat?> {
        val sql = """
            SELECT id_habitat, nombre, clima, altitud_media, temperatura_media, foto
            FROM habitats
            ORDER BY id_habitat
        """
        return jdbcClient.sql(sql)
            .query(Habitat::class.java)
            .list()
            .toMutableList()
    }

    // 2. SELECT: Buscar por ID utilizando parámetros con nombre (:id)
    fun buscarPorID(id: Int): Habitat? {
        val sql = """
            SELECT id_habitat, nombre, clima, altitud_media, temperatura_media, foto
            FROM habitats
            WHERE id_habitat = :id
        """
        return jdbcClient.sql(sql)
            .param("id", id)
            .query(Habitat::class.java)
            .optional()
            .orElse(null)
    }

    // 3. INSERT: Crear un nuevo hábitat (devuelve el hábitat con el ID generado)
    fun crear(habitat: Habitat): Habitat {
        val sql = """
            INSERT INTO habitats (nombre, clima, altitud_media, temperatura_media, foto)
            VALUES (:nombre, :clima, :altitud_media, :temperatura_media, :foto)
        """
        val keyHolder = GeneratedKeyHolder()
        jdbcClient.sql(sql)
            .param("nombre", habitat.nombre)
            .param("clima", habitat.clima)
            .param("altitud_media", habitat.altitud_media)
            .param("temperatura_media", habitat.temperatura_media)
            .param("foto", habitat.foto)
            .update(keyHolder)
        return habitat.copy(id_habitat = keyHolder.key?.toInt() ?: 0)
    }

    // 4. UPDATE: Modificar un hábitat existente
    fun actualizar(habitat: Habitat): Int {
        val sql = """
            UPDATE habitats
            SET nombre = :nombre,
                clima = :clima,
                altitud_media = :altitud_media,
                temperatura_media = :temperatura_media,
                foto = :foto
            WHERE id_habitat = :id
        """
        return jdbcClient.sql(sql)
            .param("nombre", habitat.nombre)
            .param("clima", habitat.clima)
            .param("altitud_media", habitat.altitud_media)
            .param("temperatura_media", habitat.temperatura_media)
            .param("foto", habitat.foto)
            .param("id", habitat.id_habitat)
            .update()
    }

    // 5. DELETE: Borrar por ID
    fun borrarPorId(id: Int): Int {
        val sql = "DELETE FROM habitats WHERE id_habitat = :id"
        return jdbcClient.sql(sql)
            .param("id", id)
            .update()
    }

    // 6. Método que usa HabitatService: crea si el ID es 0, actualiza si no
    fun guardarHabitat(habitat: Habitat): Habitat =
        if (habitat.id_habitat == 0) {
            crear(habitat)
        } else {
            actualizar(habitat)
            habitat
        }

    // 7. Apoyo para la carga inicial del CSV
    fun contar(): Int =
        jdbcClient.sql("SELECT COUNT(*) FROM habitats")
            .query(Int::class.java)
            .single()

    fun insertarConId(habitat: Habitat): Int {
        val sql = """
            INSERT INTO habitats (id_habitat, nombre, clima, altitud_media, temperatura_media, foto)
            VALUES (:id, :nombre, :clima, :altitud_media, :temperatura_media, :foto)
        """
        return jdbcClient.sql(sql)
            .param("id", habitat.id_habitat)
            .param("nombre", habitat.nombre)
            .param("clima", habitat.clima)
            .param("altitud_media", habitat.altitud_media)
            .param("temperatura_media", habitat.temperatura_media)
            .param("foto", habitat.foto)
            .update()
    }

    // 8. SELECT para el informe PDF de animales por hábitat
    fun obtenerAnimalesHabitat(idHabitat: Int): List<PdfAnimalEnHabitat> {
        val sql = """
            SELECT 
                h.nombre AS nombre_habitat,
                h.clima AS clima,
                a.nombre AS nombre_animal,
                a.origen AS origen,
                a.esperanza_vida AS esperanza_vida,
                a.peso_medio AS peso_medio,
                ah.fecha_ingreso AS fecha_ingreso
            FROM habitats h
            JOIN animales_habitats ah ON h.id_habitat = ah.id_habitat
            JOIN animales a ON ah.id_animal = a.id_animal
            WHERE h.id_habitat = :idHabitat
            ORDER BY a.nombre ASC
        """.trimIndent()

        return jdbcClient.sql(sql)
            .param("idHabitat", idHabitat)
            .query(PdfAnimalEnHabitat::class.java)
            .list()
            .filterNotNull()
    }

    // Data class auxiliar para mostrar la tabla intermedia en la vista HTML
    data class RelacionAnimalHabitat(
        val idAnimal: Int,
        val idHabitat: Int,
        val nombreAnimal: String,
        val origen: String,
        val nombreHabitat: String,
        val fechaIngreso: String
    )

    // 9. Listar relaciones actuales para la tabla HTML
    fun listarRelacionesAnimalesHabitats(): List<RelacionAnimalHabitat> {
        val sql = """
            SELECT 
                ah.id_animal AS id_animal,
                ah.id_habitat AS id_habitat,
                a.nombre AS nombre_animal,
                a.origen AS origen,
                h.nombre AS nombre_habitat,
                ah.fecha_ingreso AS fecha_ingreso
            FROM animales_habitats ah
            JOIN animales a ON ah.id_animal = a.id_animal
            JOIN habitats h ON ah.id_habitat = h.id_habitat
            ORDER BY h.nombre ASC, a.nombre ASC
        """.trimIndent()

        return jdbcClient.sql(sql)
            .query(RelacionAnimalHabitat::class.java)
            .list()
            .filterNotNull()
    }

    // 10. Guardar o actualizar relación animal - hábitat
    fun asignarAnimalAHabitat(idAnimal: Int, idHabitat: Int, fechaIngreso: String) {
        val sql = """
            INSERT OR REPLACE INTO animales_habitats (id_animal, id_habitat, fecha_ingreso)
            VALUES (:idAnimal, :idHabitat, :fechaIngreso)
        """.trimIndent()
        jdbcClient.sql(sql)
            .param("idAnimal", idAnimal)
            .param("idHabitat", idHabitat)
            .param("fechaIngreso", fechaIngreso)
            .update()
    }

    // 11. Quitar relación animal - hábitat
    fun quitarAnimalDeHabitat(idAnimal: Int, idHabitat: Int) {
        val sql = "DELETE FROM animales_habitats WHERE id_animal = :idAnimal AND id_habitat = :idHabitat"
        jdbcClient.sql(sql)
            .param("idAnimal", idAnimal)
            .param("idHabitat", idHabitat)
            .update()
    }
}