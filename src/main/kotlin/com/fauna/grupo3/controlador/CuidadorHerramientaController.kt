package com.fauna.grupo3.controlador

import com.fauna.grupo3.modelo.Cuidador
import com.fauna.grupo3.modelo.Herramienta
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestParam

@Controller
class CuidadorHerramientaController(private val jdbcClient: JdbcClient) {
    @GetMapping("/cuidadores-herramientas")
    fun listar(model: Model): String {
        val relaciones = jdbcClient.sql("""SELECT ch.id_cuidador, c.nombre AS nombreCuidador,
            ch.id_herramienta, h.nombre AS nombreHerramienta, ch.horas_asignadas
            FROM cuidadores_herramientas ch JOIN cuidadores c ON c.id_cuidador=ch.id_cuidador
            JOIN herramientas h ON h.id_herramienta=ch.id_herramienta ORDER BY c.nombre, h.nombre""")
            .query { rs, _ -> mapOf("idCuidador" to rs.getInt("id_cuidador"), "nombreCuidador" to rs.getString("nombreCuidador"),
                "idHerramienta" to rs.getInt("id_herramienta"), "nombreHerramienta" to rs.getString("nombreHerramienta"),
                "horas" to rs.getInt("horas_asignadas")) }.list()
        model.addAttribute("relaciones", relaciones)
        return "cuidadoresHerramientas"
    }

    @GetMapping("/cuidadores-herramientas/nuevo")
    fun nuevo(model: Model): String {
        model.addAttribute("cuidadores", jdbcClient.sql("SELECT * FROM cuidadores ORDER BY nombre").query(Cuidador::class.java).list())
        model.addAttribute("herramientas", jdbcClient.sql("SELECT * FROM herramientas ORDER BY nombre").query(Herramienta::class.java).list())
        return "formCuidadoresHerramientas"
    }

    @PostMapping("/cuidadores-herramientas/guardar")
    fun guardar(@RequestParam idCuidador: Int, @RequestParam idHerramienta: Int, @RequestParam horasAsignadas: Int): String {
        jdbcClient.sql("INSERT OR REPLACE INTO cuidadores_herramientas (id_cuidador,id_herramienta,horas_asignadas) VALUES (:c,:h,:horas)")
            .param("c", idCuidador).param("h", idHerramienta).param("horas", horasAsignadas).update()
        return "redirect:/cuidadores-herramientas"
    }

    @GetMapping("/cuidadores-herramientas/borrar")
    fun borrar(@RequestParam idCuidador: Int, @RequestParam idHerramienta: Int): String {
        jdbcClient.sql("DELETE FROM cuidadores_herramientas WHERE id_cuidador=:c AND id_herramienta=:h")
            .param("c", idCuidador).param("h", idHerramienta).update()
        return "redirect:/cuidadores-herramientas"
    }
}
