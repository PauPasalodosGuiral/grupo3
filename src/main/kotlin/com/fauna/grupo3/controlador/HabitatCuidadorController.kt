package com.fauna.grupo3.controlador

/**
 * - Autor: Jonathan Rosa Aledón
 * - Entidad: Tabla intermedia habitats_cuidadores (con informe PDF)
 * - Grupo: 3
 */

import com.fauna.grupo3.modelo.Cuidador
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
class HabitatCuidadorController(
    private val jdbcClient: JdbcClient,
    private val habitatRepository: HabitatRepository,
    private val pdfService: PdfService
) {

    // 1. LISTAR relaciones -> templates/habitatsCuidadores.html
    @GetMapping("/habitats-cuidadores")
    fun listar(model: Model): String {
        val relaciones = jdbcClient.sql("""
            SELECT hc.id_habitat AS idHabitat, h.nombre AS nombreHabitat,
                   hc.id_cuidador AS idCuidador, c.nombre AS nombreCuidador,
                   c.especialidad AS especialidad, hc.turno AS turno
            FROM habitats_cuidadores hc
            JOIN habitats h ON h.id_habitat = hc.id_habitat
            JOIN cuidadores c ON c.id_cuidador = hc.id_cuidador
            ORDER BY h.nombre, c.nombre
        """.trimIndent())
            .query { rs, _ ->
                mapOf(
                    "idHabitat" to rs.getInt("idHabitat"),
                    "nombreHabitat" to rs.getString("nombreHabitat"),
                    "idCuidador" to rs.getInt("idCuidador"),
                    "nombreCuidador" to rs.getString("nombreCuidador"),
                    "especialidad" to rs.getString("especialidad"),
                    "turno" to rs.getString("turno")
                )
            }.list()
        model.addAttribute("relaciones", relaciones)
        return "habitatsCuidadores"
    }

    // 2. FORMULARIO nueva relación -> templates/formHabitatsCuidadores.html
    @GetMapping("/habitats-cuidadores/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("habitats", habitatRepository.leerTodosHabitats().filterNotNull())
        model.addAttribute(
            "cuidadores",
            jdbcClient.sql("SELECT * FROM cuidadores ORDER BY nombre")
                .query(Cuidador::class.java).list()
        )
        return "formHabitatsCuidadores"
    }

    // 3. GUARDAR (si ya existe la pareja, actualiza el turno)
    @PostMapping("/habitats-cuidadores/guardar")
    fun guardar(
        @RequestParam idHabitat: Int,
        @RequestParam idCuidador: Int,
        @RequestParam turno: String
    ): String {
        jdbcClient.sql("""
            INSERT OR REPLACE INTO habitats_cuidadores (id_habitat, id_cuidador, turno)
            VALUES (:h, :c, :t)
        """.trimIndent())
            .param("h", idHabitat)
            .param("c", idCuidador)
            .param("t", turno)
            .update()
        return "redirect:/habitats-cuidadores"
    }

    // 4. BORRAR relación
    @GetMapping("/habitats-cuidadores/borrar")
    fun borrar(@RequestParam idHabitat: Int, @RequestParam idCuidador: Int): String {
        jdbcClient.sql("DELETE FROM habitats_cuidadores WHERE id_habitat = :h AND id_cuidador = :c")
            .param("h", idHabitat)
            .param("c", idCuidador)
            .update()
        return "redirect:/habitats-cuidadores"
    }

    // 5. DESCARGAR PDF con TODAS las asignaciones hábitat - cuidador (color coral)
    @GetMapping("/habitats-cuidadores/informe-pdf")
    fun descargarInformePdf(): ResponseEntity<InputStreamResource> {
        class Fila(
            val habitat: String, val clima: String, val cuidador: String,
            val especialidad: String, val tarifa: Double, val turno: String
        )

        val datos = jdbcClient.sql("""
            SELECT h.nombre AS nombre_habitat, h.clima AS clima,
                   c.nombre AS nombre_cuidador, c.especialidad AS especialidad,
                   c.tarifa AS tarifa, hc.turno AS turno
            FROM habitats_cuidadores hc
            JOIN habitats h ON h.id_habitat = hc.id_habitat
            JOIN cuidadores c ON c.id_cuidador = hc.id_cuidador
            ORDER BY h.nombre ASC, c.nombre ASC
        """.trimIndent())
            .query { rs, _ ->
                Fila(
                    rs.getString("nombre_habitat"), rs.getString("clima"),
                    rs.getString("nombre_cuidador"), rs.getString("especialidad"),
                    rs.getDouble("tarifa"), rs.getString("turno")
                )
            }.list()

        val tarifaPromedio = if (datos.isNotEmpty()) datos.sumOf { it.tarifa } / datos.size else 0.0

        val pdfStream = pdfService.generarInforme(
            etiqueta = "INFORME OFICIAL • PERSONAL Y HÁBITATS",
            titulo = "Hábitats y Cuidadores",
            subtitulo = "Cuidadores asignados a cada hábitat, por turno",
            color = PdfService.CORAL,
            kpis = listOf(
                "Total Asignaciones" to "${datos.size} registros",
                "Hábitats Cubiertos" to "${datos.map { it.habitat }.distinct().size} hábitats",
                "Tarifa Media" to String.format("%.2f €/h", tarifaPromedio)
            ),
            columnas = listOf(
                PdfService.ColumnaPdf("HÁBITAT", 2.1f, estilo = PdfService.EstiloCelda.NEGRITA),
                PdfService.ColumnaPdf("CLIMA", 1.4f, estilo = PdfService.EstiloCelda.SUAVE),
                PdfService.ColumnaPdf("CUIDADOR", 2.1f, estilo = PdfService.EstiloCelda.NEGRITA),
                PdfService.ColumnaPdf("ESPECIALIDAD", 1.8f),
                PdfService.ColumnaPdf("TARIFA", 1.3f, Element.ALIGN_RIGHT),
                PdfService.ColumnaPdf("TURNO", 1.3f, Element.ALIGN_CENTER, PdfService.EstiloCelda.SUAVE)
            ),
            filas = datos.map {
                listOf(
                    it.habitat, it.clima, it.cuidador, it.especialidad,
                    String.format("%.2f €/h", it.tarifa), it.turno
                )
            },
            mensajeVacio = "No hay cuidadores asignados a ningún hábitat actualmente."
        )

        val headers = HttpHeaders()
        headers.add("Content-Disposition", "attachment; filename=informe_habitats_cuidadores.pdf")

        return ResponseEntity
            .ok()
            .headers(headers)
            .contentType(MediaType.APPLICATION_PDF)
            .body(InputStreamResource(pdfStream))
    }
}
