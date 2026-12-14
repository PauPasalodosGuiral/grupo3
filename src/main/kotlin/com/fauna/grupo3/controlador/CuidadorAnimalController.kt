package com.fauna.grupo3.controlador

import com.fauna.grupo3.modelo.Animal
import com.fauna.grupo3.modelo.Cuidador
import com.lowagie.text.*
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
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
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

@Controller
class CuidadorAnimalController(private val jdbcClient: JdbcClient) {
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

    @GetMapping("/cuidadores-animales/informe-pdf")
    fun pdf(): ResponseEntity<InputStreamResource> {
        val rows = jdbcClient.sql("""SELECT c.nombre AS cuidador, a.nombre AS animal, ca.tipo_cuidado
            FROM cuidadores_animales ca JOIN cuidadores c ON c.id_cuidador=ca.id_cuidador
            JOIN animales a ON a.id_animal=ca.id_animal ORDER BY c.nombre, a.nombre""")
            .query { rs, _ -> listOf(rs.getString("cuidador"), rs.getString("animal"), rs.getString("tipo_cuidado")) }.list()
        val out = ByteArrayOutputStream()
        val doc = Document(PageSize.A4)
        PdfWriter.getInstance(doc, out)
        doc.open()
        doc.add(Paragraph("INFORME DE CUIDADORES Y ANIMALES", Font(Font.HELVETICA, 18f, Font.BOLD)))
        doc.add(Paragraph("Relaciones y tipo de cuidado registrado"))
        doc.add(Paragraph(" "))
        val table = PdfPTable(3); table.widthPercentage = 100f
        listOf("Cuidador", "Animal", "Tipo de cuidado").forEach { table.addCell(it) }
        rows.forEach { row -> row.forEach { table.addCell(it ?: "") } }
        doc.add(table); doc.close()
        val headers = HttpHeaders(); headers.add("Content-Disposition", "attachment; filename=informe_cuidadores_animales.pdf")
        return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_PDF).body(InputStreamResource(ByteArrayInputStream(out.toByteArray())))
    }
}
