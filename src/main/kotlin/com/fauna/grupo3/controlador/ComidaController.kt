package com.fauna.grupo3.controlador

/**
 * - Autor: Pau Pasalodos
 * - Entidad: Comidas
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Comida
import com.fauna.grupo3.servicio.ComidaService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping

@Controller
class ComidaController(private val comidaService: ComidaService) {

    // 1. LISTAR
    @GetMapping("/comidas")
    fun listarComidas(model: Model): String {
        model.addAttribute("comidas", comidaService.listar())
        return "comidas"
    }

    // 2. DETALLE
    @GetMapping("/comida/{id_comida}")
    fun verComida(@PathVariable id_comida: Int, model: Model): String {
        val comida = comidaService.buscar(id_comida) ?: return "errorComida"
        model.addAttribute("comida", comida)
        return "detalleComida"
    }

    // 3. FORMULARIO NUEVA COMIDA (pasa un objeto vacío con ID 0)
    @GetMapping("/comidas/nueva")
    fun nuevaComida(model: Model): String {
        val comidaVacia = Comida(0, "", "", 0, 0.0, "")
        model.addAttribute("comida", comidaVacia)
        model.addAttribute("titulo", "Nueva Comida")
        return "formComida"
    }

    // 4. FORMULARIO EDITAR COMIDA (pasa el objeto existente)
    @GetMapping("/comidas/editar/{id_comida}")
    fun editarComida(@PathVariable id_comida: Int, model: Model): String {
        val comida = comidaService.buscar(id_comida) ?: return "redirect:/comidas"
        model.addAttribute("comida", comida)
        model.addAttribute("titulo", "Editar Comida")
        return "formComida"
    }

    // 5. PROCESAR GUARDADO (Sirve tanto para crear como para editar)
    @PostMapping("/comidas/guardar")
    fun guardarComida(@ModelAttribute comida: Comida): String {
        comidaService.guardar(comida)
        return "redirect:/comidas"
    }

    // 6. PROCESAR BORRADO
    @GetMapping("/comidas/borrar/{id_comida}")
    fun borrarComida(@PathVariable id_comida: Int): String {
        comidaService.borrar(id_comida)
        return "redirect:/comidas"
    }
}