package com.fauna.grupo3.controlador

import com.fauna.grupo3.modelo.Animal
import com.fauna.grupo3.modelo.Cuidador
import com.fauna.grupo3.modelo.PdfCuidadorAnimal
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
class CuidadorAnimalController(
    private val jdbcClient: JdbcClient,
    private val pdfService: PdfService
) {
    @GetMapping("/cuidadores-animales")
    fun listar(model: Model): String {
        val relaciones = jdbcClient.sql("""SELECT ca.id_cuidador, c.nombre AS nombreCuidador,
            ca.id_animal, a.nombre AS nombreAnimal, ca.tipo_cuidado
            FROM cuidadores_animales ca JOIN cuidadores c ON c.id_cuidador=ca.id_cuidador
            JOIN animales a ON a.id_animal=ca.id_animal ORDER BY c.nombre, a.nombre""")
            .query { rs, _ -> mapOf("idCuidador" to rs.getInt("id_cuidador"),
                "nombreCuidador" to rs.getString("nombreCuidador"), "idAnimal" to rs.getInt("id_animal"),
                "nombreAnimal" to rs.getString("nombreAnimal"), "tipoCuidado" to rs.getString("tipo_cuidado")) }.list()
        model.addAttribute("relaciones", relaciones)
        return "cuidadoresAnimales"
    }

    @GetMapping("/cuidadores-animales/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("cuidadores", jdbcClient.sql("SELECT * FROM cuidadores ORDER BY nombre").query(Cuidador::class.java).list())
        model.addAttribute("animales", jdbcClient.sql("SELECT * FROM animales ORDER BY nombre").query(Animal::class.java).list())
        return "formCuidadoresAnimales"
    }

    @PostMapping("/cuidadores-animales/guardar")
    fun guardar(@RequestParam idCuidador: Int, @RequestParam idAnimal: Int, @RequestParam tipoCuidado: String): String {
        jdbcClient.sql("INSERT OR REPLACE INTO cuidadores_animales (id_cuidador,id_animal,tipo_cuidado) VALUES (:c,:a,:tipo)")
            .param("c", idCuidador).param("a", idAnimal).param("tipo", tipoCuidado).update()
        return "redirect:/cuidadores-animales"
    }

    @GetMapping("/cuidadores-animales/borrar")
    fun borrar(@RequestParam idCuidador: Int, @RequestParam idAnimal: Int): String {
        jdbcClient.sql("DELETE FROM cuidadores_animales WHERE id_cuidador=:c AND id_animal=:a")
            .param("c", idCuidador).param("a", idAnimal).update()
        return "redirect:/cuidadores-animales"
    }

    // Descargar PDF con TODAS las asignaciones cuidador - animal (color lima)
    @GetMapping("/cuidadores-animales/informe-pdf")
    fun pdf(): ResponseEntity<InputStreamResource> {
        val datos = jdbcClient.sql("""
            SELECT c.nombre AS nombre_cuidador,
                   c.especialidad AS especialidad,
                   a.nombre AS nombre_animal,
                   a.origen AS origen,
                   ca.tipo_cuidado AS tipo_cuidado
            FROM cuidadores_animales ca
            JOIN cuidadores c ON c.id_cuidador = ca.id_cuidador
            JOIN animales a ON a.id_animal = ca.id_animal
            ORDER BY c.nombre ASC, a.nombre ASC
        """.trimIndent())
            .query(PdfCuidadorAnimal::class.java)
            .list()
            .filterNotNull()

        val pdfStream = pdfService.generarInforme(
            etiqueta = "INFORME OFICIAL • CUIDADO ANIMAL",
            titulo = "Cuidadores y Animales",
            subtitulo = "Tipo de cuidado que recibe cada animal",
            color = PdfService.LIMA,
            kpis = listOf(
                "Total Asignaciones" to "${datos.size} registros",
                "Cuidadores Activos" to "${datos.map { it.nombreCuidador }.distinct().size} cuidadores",
                "Animales Atendidos" to "${datos.map { it.nombreAnimal }.distinct().size} animales"
            ),
            columnas = listOf(
                PdfService.ColumnaPdf("CUIDADOR", 2.0f, estilo = PdfService.EstiloCelda.NEGRITA),
                PdfService.ColumnaPdf("ESPECIALIDAD", 1.8f, estilo = PdfService.EstiloCelda.SUAVE),
                PdfService.ColumnaPdf("ANIMAL", 2.0f, estilo = PdfService.EstiloCelda.NEGRITA),
                PdfService.ColumnaPdf("ORIGEN", 1.6f),
                PdfService.ColumnaPdf("CUIDADO", 1.8f, Element.ALIGN_CENTER, PdfService.EstiloCelda.SUAVE)
            ),
            filas = datos.map {
                listOf(it.nombreCuidador, it.especialidad, it.nombreAnimal, it.origen, it.tipoCuidado)
            },
            mensajeVacio = "No hay cuidadores asignados a ningún animal actualmente."
        )

        val headers = HttpHeaders()
        headers.add("Content-Disposition", "attachment; filename=informe_cuidadores_animales.pdf")
        return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_PDF).body(InputStreamResource(pdfStream))
    }
}
