package com.fauna.grupo3.controlador

import com.fauna.grupo3.modelo.Animal
import com.fauna.grupo3.modelo.Cuidador
import com.fauna.grupo3.servicio.CuidadorService
import com.fauna.grupo3.repositorio.HabitatRepository
import com.fauna.grupo3.servicio.PdfService
import org.springframework.core.io.InputStreamResource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
class PdfController(
    private val pdfService: PdfService,
    private val habitatRepository: HabitatRepository,
    private val jdbcClient: JdbcClient
) {

    // 1. Vista principal de listado -> templates/animalesHabitats.html
    @GetMapping("/animales-habitats", "/animalesHabitats.html")
    fun mostrarAnimalesHabitats(model: Model): String {
        model.addAttribute("relaciones", habitatRepository.listarRelacionesAnimalesHabitats())
        return "animalesHabitats"
    }

    // 2. Formulario para añadir relación -> templates/formAnimalesHabitats.html
    @GetMapping("/animales-habitats/nuevo")
    fun mostrarFormularioNuevaRelacion(model: Model): String {
        val listaAnimales = jdbcClient.sql("SELECT * FROM animales ORDER BY nombre ASC")
            .query(Animal::class.java)
            .list()
            .filterNotNull()

        model.addAttribute("animales", listaAnimales)
        model.addAttribute("habitats", habitatRepository.leerTodosHabitats().filterNotNull())
        return "formAnimalesHabitats"
    }

    // 3. Guardar relación en SQLite
    @PostMapping("/animales-habitats/guardar")
    fun guardarRelacion(
        @RequestParam idAnimal: Int,
        @RequestParam idHabitat: Int,
        @RequestParam fechaIngreso: String
    ): String {
        habitatRepository.asignarAnimalAHabitat(idAnimal, idHabitat, fechaIngreso)
        return "redirect:/animales-habitats"
    }

    // 4. Borrar relación
    @GetMapping("/animales-habitats/borrar")
    fun borrarRelacion(
        @RequestParam idAnimal: Int,
        @RequestParam idHabitat: Int
    ): String {
        habitatRepository.quitarAnimalDeHabitat(idAnimal, idHabitat)
        return "redirect:/animales-habitats"
    }

    // 5. Descargar PDF con TODOS los elementos de animales_habitats
    @GetMapping("/animales-habitats/informe-pdf")
    fun descargarInformePdfCompleto(): ResponseEntity<InputStreamResource> {
        val datosInforme = habitatRepository.obtenerTodosAnimalesHabitatsParaPdf()
        val pdfStream = pdfService.generarInformeAnimalesHabitats(datosInforme)

        val headers = HttpHeaders()
        headers.add("Content-Disposition", "attachment; filename=informe_animales_habitats.pdf")

        return ResponseEntity
            .ok()
            .headers(headers)
            .contentType(MediaType.APPLICATION_PDF)
            .body(InputStreamResource(pdfStream))
    }
}