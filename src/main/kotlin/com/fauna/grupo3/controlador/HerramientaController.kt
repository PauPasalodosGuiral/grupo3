package com.fauna.grupo3.controlador

/**
 * - Autor: Izan Moreno
 * - Entidad: Herramientas
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Herramienta
import com.fauna.grupo3.servicio.HerramientaService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping

@Controller
class HerramientaController(private val herramientaService: HerramientaService) {

    // 1. LISTAR
    @GetMapping("/herramientas")
    fun listarHerramientas(model: Model): String {
        model.addAttribute("herramientas", herramientaService.listar())
        return "herramientas"
    }

    // 2. DETALLE
    @GetMapping("/herramienta/{id_herramienta}")
    fun verHerramienta(@PathVariable id_herramienta: Int, model: Model): String {
        val herramienta = herramientaService.buscar(id_herramienta) ?: return "errorHerramienta"
        model.addAttribute("herramienta", herramienta)
        return "detalleHerramienta"
    }

    // 3. FORMULARIO NUEVA HERRAMIENTA (pasa un objeto vacío con ID 0)
    @GetMapping("/herramientas/nueva")
    fun nuevaHerramienta(model: Model): String {
        val herramientaVacia = Herramienta(0, "", "", 0, 0.0, "")
        model.addAttribute("herramienta", herramientaVacia)
        model.addAttribute("titulo", "Nueva Herramienta")
        return "formHerramienta"
    }

    // 4. FORMULARIO EDITAR HERRAMIENTA (pasa el objeto existente)
    @GetMapping("/herramientas/editar/{id_herramienta}")
    fun editarHerramienta(@PathVariable id_herramienta: Int, model: Model): String {
        val herramienta = herramientaService.buscar(id_herramienta) ?: return "redirect:/herramientas"
        model.addAttribute("herramienta", herramienta)
        model.addAttribute("titulo", "Editar Herramienta")
        return "formHerramienta"
    }

    // 5. PROCESAR GUARDADO (Sirve tanto para crear como para editar)
    @PostMapping("/herramientas/guardar")
    fun guardarHerramienta(@ModelAttribute herramienta: Herramienta): String {
        herramientaService.guardar(herramienta)
        return "redirect:/herramientas"
    }

    // 6. PROCESAR BORRADO
    @GetMapping("/herramientas/borrar/{id_herramienta}")
    fun borrarHerramienta(@PathVariable id_herramienta: Int): String {
        herramientaService.borrar(id_herramienta)
        return "redirect:/herramientas"
    }
}
