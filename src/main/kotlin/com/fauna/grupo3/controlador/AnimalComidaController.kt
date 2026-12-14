package com.fauna.grupo3.controlador

/**
 * - Autor: Pau Pasalodos
 * - Entidad: Tabla intermedia animales_comidas
 * - Grupo: 3
 */

import com.fauna.grupo3.repositorio.AnimalComidaRepository
import com.fauna.grupo3.repositorio.AnimalRepository
import com.fauna.grupo3.repositorio.ComidaRepository
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
class AnimalComidaController(
    private val animalComidaRepository: AnimalComidaRepository,
    private val animalRepository: AnimalRepository,
    private val comidaRepository: ComidaRepository
) {

    // 1. LISTAR -> templates/animalesComidas.html
    @GetMapping("/animales-comidas", "/animalesComidas.html")
    fun listar(model: Model): String {
        model.addAttribute("relaciones", animalComidaRepository.listarRelaciones())
        return "animalesComidas"
    }

    // 2. FORMULARIO nueva relación -> templates/formAnimalesComidas.html
    @GetMapping("/animales-comidas/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("animales", animalRepository.leerTodosAnimales().filterNotNull())
        model.addAttribute("comidas", comidaRepository.leerTodasComidas().filterNotNull())
        return "formAnimalesComidas"
    }

    // 3. GUARDAR (si ya existe la pareja, actualiza la cantidad diaria)
    @PostMapping("/animales-comidas/guardar")
    fun guardar(
        @RequestParam idAnimal: Int,
        @RequestParam idComida: Int,
        @RequestParam cantidadDiaria: Double
    ): String {
        animalComidaRepository.guardarRelacion(idAnimal, idComida, cantidadDiaria)
        return "redirect:/animales-comidas"
    }

    // 4. BORRAR relación
    @GetMapping("/animales-comidas/borrar")
    fun borrar(
        @RequestParam idAnimal: Int,
        @RequestParam idComida: Int
    ): String {
        animalComidaRepository.borrarRelacion(idAnimal, idComida)
        return "redirect:/animales-comidas"
    }
}
