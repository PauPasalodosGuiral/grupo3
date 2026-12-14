package com.fauna.grupo3.controlador

import com.fauna.grupo3.modelo.Animal
import com.fauna.grupo3.repositorio.HabitatRepository
import com.fauna.grupo3.servicio.PdfService
import com.lowagie.text.Element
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

    // 5. Descargar PDF con TODOS los elementos de animales_habitats (color cielo)
    @GetMapping("/animales-habitats/informe-pdf")
    fun descargarInformePdfCompleto(): ResponseEntity<InputStreamResource> {
        val datos = habitatRepository.obtenerTodosAnimalesHabitatsParaPdf()
        val pesoPromedio = if (datos.isNotEmpty()) datos.sumOf { it.pesoMedio } / datos.size else 0.0

        val pdfStream = pdfService.generarInforme(
            etiqueta = "INFORME OFICIAL • REGISTRO DE FAUNA",
            titulo = "Animales y Hábitats",
            subtitulo = "Distribución completa de ejemplares por entorno natural",
            color = PdfService.CIELO,
            kpis = listOf(
                "Total Asignaciones" to "${datos.size} registros",
                "Hábitats Ocupados" to "${datos.map { it.nombreHabitat }.distinct().size} hábitats",
                "Peso Medio Global" to String.format("%.2f kg", pesoPromedio)
            ),
            columnas = listOf(
                PdfService.ColumnaPdf("HÁBITAT", 2.1f, estilo = PdfService.EstiloCelda.NEGRITA),
                PdfService.ColumnaPdf("CLIMA", 1.4f, estilo = PdfService.EstiloCelda.SUAVE),
                PdfService.ColumnaPdf("ANIMAL", 2.1f, estilo = PdfService.EstiloCelda.NEGRITA),
                PdfService.ColumnaPdf("ORIGEN", 1.6f),
                PdfService.ColumnaPdf("PESO MEDIO", 1.3f, Element.ALIGN_RIGHT),
                PdfService.ColumnaPdf("INGRESO", 1.5f, Element.ALIGN_CENTER, PdfService.EstiloCelda.SUAVE)
            ),
            filas = datos.map {
                listOf(
                    it.nombreHabitat, it.clima, it.nombreAnimal, it.origen,
                    String.format("%.2f kg", it.pesoMedio), it.fechaIngreso
                )
            },
            mensajeVacio = "No hay animales asignados a ningún hábitat actualmente."
        )

        val headers = HttpHeaders()
        headers.add("Content-Disposition", "attachment; filename=informe_animales_habitats.pdf")

        return ResponseEntity
            .ok()
            .headers(headers)
            .contentType(MediaType.APPLICATION_PDF)
            .body(InputStreamResource(pdfStream))
    }
}
