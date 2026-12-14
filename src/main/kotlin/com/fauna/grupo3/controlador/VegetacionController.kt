package com.fauna.grupo3.controlador

/**
 * - Autor: Jonathan Rosa Aledón
 * - Entidad: Vegetacion
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Vegetacion
import com.fauna.grupo3.servicio.VegetacionService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping

@Controller
class VegetacionController(private val vegetacionService: VegetacionService) {

    // 1. LISTAR
    @GetMapping("/vegetaciones")
    fun listarVegetaciones(model: Model): String {
        model.addAttribute("vegetaciones", vegetacionService.listar())
        return "vegetaciones"
    }

    // 2. DETALLE
    @GetMapping("/vegetacion/{idVegetacion}")
    fun verVegetacion(@PathVariable idVegetacion: Int, model: Model): String {
        val vegetacion = vegetacionService.buscar(idVegetacion) ?: return "errorVegetacion"
        model.addAttribute("vegetacion", vegetacion)
        return "detallesVegetacion"
    }

    // 3. FORMULARIO NUEVA VEGETACIÓN (pasa un objeto vacío con ID 0)
    @GetMapping("/vegetaciones/nuevo")
    fun nuevaVegetacion(model: Model): String {
        val vegetacionVacia = Vegetacion(0, "", "", 0, 0.0, null)
        model.addAttribute("vegetacion", vegetacionVacia)
        model.addAttribute("titulo", "Nueva Vegetación")
        return "formVegetacion"
    }

    // 4. FORMULARIO EDITAR VEGETACIÓN (pasa el objeto existente)
    @GetMapping("/vegetaciones/editar/{idVegetacion}")
    fun editarVegetacion(@PathVariable idVegetacion: Int, model: Model): String {
        val vegetacion = vegetacionService.buscar(idVegetacion) ?: return "redirect:/vegetaciones"
        model.addAttribute("vegetacion", vegetacion)
        model.addAttribute("titulo", "Editar Vegetación")
        return "formVegetacion"
    }

    // 5. PROCESAR GUARDADO (Sirve tanto para crear como para editar)
    @PostMapping("/vegetaciones/guardar")
    fun guardarVegetacion(@ModelAttribute vegetacion: Vegetacion): String {
        vegetacionService.guardar(vegetacion)
        return "redirect:/vegetaciones"
    }

    // 6. PROCESAR BORRADO
    @GetMapping("/vegetaciones/borrar/{idVegetacion}")
    fun borrarVegetacion(@PathVariable idVegetacion: Int): String {
        vegetacionService.borrar(idVegetacion)
        return "redirect:/vegetaciones"
    }
}