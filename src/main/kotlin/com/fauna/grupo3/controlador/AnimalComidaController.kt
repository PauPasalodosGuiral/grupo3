package com.fauna.grupo3.controlador

import com.fauna.grupo3.modelo.Animal
import com.fauna.grupo3.modelo.Comida
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
class AnimalComidaController(
    private val jdbcClient: JdbcClient
) {

    data class RelacionAnimalComida(
        val idAnimal: Int,
        val idComida: Int,
        val nombreAnimal: String,
        val nombreComida: String,
        val descripcionComida: String,
        val cantidadDiaria: Int
    )

    // 1. Vista principal de listado -> templates/animalesComidas.html
    @GetMapping("/animales-comidas")
    fun mostrarAnimalesComidas(model: Model): String {
        val sql = """
            SELECT 
                ac.id_animal AS id_animal,
                ac.id_comida AS id_comida,
                a.nombre AS nombre_animal,
                c.nombre AS nombre_comida,
                c.descripcion AS descripcion_comida,
                ac.cantidad_diaria AS cantidad_diaria
            FROM animales_comidas ac
            JOIN animales a ON ac.id_animal = a.id_animal
            JOIN comidas c ON ac.id_comida = c.id_comida
            ORDER BY a.nombre ASC, c.nombre ASC
        """.trimIndent()

        val relaciones = jdbcClient.sql(sql)
            .query(RelacionAnimalComida::class.java)
            .list()
            .filterNotNull()

        model.addAttribute("relaciones", relaciones)
        return "animalesComidas"
    }

    // 2. Formulario para añadir relación -> templates/formAnimalesComidas.html
    @GetMapping("/animales-comidas/nuevo")
    fun mostrarFormularioNuevaRelacion(model: Model): String {
        val listaAnimales = jdbcClient.sql("SELECT * FROM animales ORDER BY nombre ASC")
            .query(Animal::class.java)
            .list()
            .filterNotNull()

        val listaComidas = jdbcClient.sql("SELECT * FROM comidas ORDER BY nombre ASC")
            .query(Comida::class.java)
            .list()
            .filterNotNull()

        model.addAttribute("animales", listaAnimales)
        model.addAttribute("comidas", listaComidas)
        return "formAnimalesComidas"
    }

    // 3. Guardar relación en SQLite
    @PostMapping("/animales-comidas/guardar")
    fun guardarRelacion(
        @RequestParam idAnimal: Int,
        @RequestParam idComida: Int,
        @RequestParam cantidadDiaria: Int
    ): String {
        val sql = """
            INSERT OR REPLACE INTO animales_comidas (id_animal, id_comida, cantidad_diaria)
            VALUES (:idAnimal, :idComida, :cantidadDiaria)
        """.trimIndent()

        jdbcClient.sql(sql)
            .param("idAnimal", idAnimal)
            .param("idComida", idComida)
            .param("cantidadDiaria", cantidadDiaria)
            .update()

        return "redirect:/animales-comidas"
    }

    // 4. Borrar relación
    @GetMapping("/animales-comidas/borrar")
    fun borrarRelacion(
        @RequestParam idAnimal: Int,
        @RequestParam idComida: Int
    ): String {
        val sql = "DELETE FROM animales_comidas WHERE id_animal = :idAnimal AND id_comida = :idComida"

        jdbcClient.sql(sql)
            .param("idAnimal", idAnimal)
            .param("idComida", idComida)
            .update()

        return "redirect:/animales-comidas"
    }
}