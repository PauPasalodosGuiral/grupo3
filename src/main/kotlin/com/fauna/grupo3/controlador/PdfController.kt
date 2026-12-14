package com.fauna.grupo3.controlador

import com.fauna.grupo3.servicio.HabitatService
import com.fauna.grupo3.servicio.PdfService
import org.springframework.core.io.InputStreamResource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable

@Controller
class PdfController(
    private val pdfService: PdfService,
    private val habitatService: HabitatService
) {

    @GetMapping("/habitats/{id}/informe-pdf")
    fun descargarInformePdfHabitat(@PathVariable("id") idHabitat: Int): ResponseEntity<InputStreamResource> {

        // 1. Obtenemos los animales del hábitat concreto
        val datosInforme = habitatService.obtenerAnimalesDeUnHabitat(idHabitat)

        // 2. Generamos el PDF
        val pdfStream = pdfService.generarInformeAnimalesHabitat(datosInforme)

        val headers = HttpHeaders()
        headers.add("Content-Disposition", "attachment; filename=informe_habitat_$idHabitat.pdf")

        return ResponseEntity
            .ok()
            .headers(headers)
            .contentType(MediaType.APPLICATION_PDF)
            .body(InputStreamResource(pdfStream))
    }
}