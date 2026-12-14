package com.fauna.grupo3.controlador

/**
 * - Autor: Izan Moreno
 * - Entidad: Cuidadores
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Cuidador
import com.fauna.grupo3.servicio.CuidadorService
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping

@Controller
class CuidadorController(private val cuidadorService: CuidadorService) {

    // 1. LISTAR
    @GetMapping("/cuidadores")
    fun listarCuidadores(model: Model): String {
        model.addAttribute("cuidadores", cuidadorService.listar())
        return "cuidadores"
    }

    // 2. DETALLE
    @GetMapping("/cuidador/{id_cuidador}")
    fun verCuidador(@PathVariable id_cuidador: Int, model: Model): String {
        val cuidador = cuidadorService.buscar(id_cuidador) ?: return "errorCuidador"
        model.addAttribute("cuidador", cuidador)
        return "detalleCuidador"
    }

    // 3. FORMULARIO NUEVO CUIDADOR (pasa un objeto vacío con ID 0)
    @GetMapping("/cuidadores/nuevo")
    fun nuevoCuidador(model: Model): String {
        val cuidadorVacio = Cuidador(0, "", "", 0, 0.0, "")
        model.addAttribute("cuidador", cuidadorVacio)
        model.addAttribute("titulo", "Nuevo Cuidador")
        return "formCuidador"
    }

    // 4. FORMULARIO EDITAR CUIDADOR (pasa el objeto existente)
    @GetMapping("/cuidadores/editar/{id_cuidador}")
    fun editarCuidador(@PathVariable id_cuidador: Int, model: Model): String {
        val cuidador = cuidadorService.buscar(id_cuidador) ?: return "redirect:/cuidadores"
        model.addAttribute("cuidador", cuidador)
        model.addAttribute("titulo", "Editar Cuidador")
        return "formCuidador"
    }

    // 5. PROCESAR GUARDADO (Sirve tanto para crear como para editar)
    @PostMapping("/cuidadores/guardar")
    fun guardarCuidador(@ModelAttribute cuidador: Cuidador): String {
        cuidadorService.guardar(cuidador)
        return "redirect:/cuidadores"
    }

    // 6. PROCESAR BORRADO
    @GetMapping("/cuidadores/borrar/{id_cuidador}")
    fun borrarCuidador(@PathVariable id_cuidador: Int): String {
        cuidadorService.borrar(id_cuidador)
        return "redirect:/cuidadores"
    }
}
