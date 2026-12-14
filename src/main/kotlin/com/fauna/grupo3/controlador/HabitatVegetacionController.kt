package com.fauna.grupo3.controlador

/**
 * - Autor: Jonathan Rosa Aledón
 * - Entidad: Tabla intermedia habitats_vegetacion
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Vegetacion
import com.fauna.grupo3.repositorio.HabitatRepository
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
class HabitatVegetacionController(
    private val jdbcClient: JdbcClient,
    private val habitatRepository: HabitatRepository
) {

    // 1. LISTAR relaciones -> templates/habitatsVegetacion.html
    @GetMapping("/habitats-vegetacion")
    fun listar(model: Model): String {
        val relaciones = jdbcClient.sql("""
            SELECT hv.id_habitat AS idHabitat, h.nombre AS nombreHabitat,
                   hv.id_vegetacion AS idVegetacion, v.nombre AS nombreVegetacion,
                   v.tipo AS tipo, hv.porcentaje_presencia AS porcentaje
            FROM habitats_vegetacion hv
            JOIN habitats h ON h.id_habitat = hv.id_habitat
            JOIN vegetacion v ON v.id_vegetacion = hv.id_vegetacion
            ORDER BY h.nombre, v.nombre
        """.trimIndent())
            .query { rs, _ ->
                mapOf(
                    "idHabitat" to rs.getInt("idHabitat"),
                    "nombreHabitat" to rs.getString("nombreHabitat"),
                    "idVegetacion" to rs.getInt("idVegetacion"),
                    "nombreVegetacion" to rs.getString("nombreVegetacion"),
                    "tipo" to rs.getString("tipo"),
                    "porcentaje" to rs.getDouble("porcentaje")
                )
            }.list()
        model.addAttribute("relaciones", relaciones)
        return "habitatsVegetacion"
    }

    // 2. FORMULARIO nueva relación -> templates/formHabitatsVegetacion.html
    @GetMapping("/habitats-vegetacion/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("habitats", habitatRepository.leerTodosHabitats().filterNotNull())
        model.addAttribute(
            "vegetaciones",
            jdbcClient.sql("SELECT * FROM vegetacion ORDER BY nombre")
                .query(Vegetacion::class.java).list()
        )
        return "formHabitatsVegetacion"
    }

    // 3. GUARDAR (si ya existe la pareja, actualiza el porcentaje)
    @PostMapping("/habitats-vegetacion/guardar")
    fun guardar(
        @RequestParam idHabitat: Int,
        @RequestParam idVegetacion: Int,
        @RequestParam porcentajePresencia: Double
    ): String {
        jdbcClient.sql("""
            INSERT OR REPLACE INTO habitats_vegetacion (id_habitat, id_vegetacion, porcentaje_presencia)
            VALUES (:h, :v, :p)
        """.trimIndent())
            .param("h", idHabitat)
            .param("v", idVegetacion)
            .param("p", porcentajePresencia)
            .update()
        return "redirect:/habitats-vegetacion"
    }

    // 4. BORRAR relación
    @GetMapping("/habitats-vegetacion/borrar")
    fun borrar(@RequestParam idHabitat: Int, @RequestParam idVegetacion: Int): String {
        jdbcClient.sql("DELETE FROM habitats_vegetacion WHERE id_habitat = :h AND id_vegetacion = :v")
            .param("h", idHabitat)
            .param("v", idVegetacion)
            .update()
        return "redirect:/habitats-vegetacion"
    }
}
