package com.fauna.grupo3.servicio

import com.fauna.grupo3.modelo.PdfAnimalEnHabitat
import com.lowagie.text.*
import com.lowagie.text.pdf.PdfPCell
import com.lowagie.text.pdf.PdfPTable
import com.lowagie.text.pdf.PdfWriter
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service
import java.awt.Color
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

@Service
class PdfService {

    fun generarInformeAnimalesHabitats(lista: List<PdfAnimalEnHabitat>): ByteArrayInputStream {
        val document = Document(PageSize.A4)
        val out = ByteArrayOutputStream()

        try {
            PdfWriter.getInstance(document, out)
            document.open()

            // 1. FUENTES Y COLORES
            val colorPrincipal = Color(45, 75, 45)
            val fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18f, colorPrincipal)
            val fuenteSubtitulo = FontFactory.getFont(FontFactory.HELVETICA, 11f, Color.DARK_GRAY)
            val fuenteCabecera = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10f, Color.WHITE)
            val fuenteCelda = FontFactory.getFont(FontFactory.HELVETICA, 9f, Color.BLACK)

            // 2. ENCABEZADO CON IMAGEN + TÍTULO
            val tablaCabecera = PdfPTable(2)
            tablaCabecera.widthPercentage = 100f
            tablaCabecera.setWidths(floatArrayOf(1.2f, 4f))
            tablaCabecera.setSpacingAfter(15f)

            val celdaImagen = PdfPCell()
            celdaImagen.border = Rectangle.NO_BORDER
            celdaImagen.verticalAlignment = Element.ALIGN_MIDDLE
            celdaImagen.horizontalAlignment = Element.ALIGN_LEFT

            try {
                val recursoImagen = ClassPathResource("static/fotos/logo.jpg")
                val logo = Image.getInstance(recursoImagen.inputStream.readAllBytes())
                logo.scaleToFit(70f, 70f)
                celdaImagen.addElement(logo)
            } catch (ex: Exception) {
                // Si no existe el logo, continúa sin romper el PDF
            }
            tablaCabecera.addCell(celdaImagen)

            val celdaTitulo = PdfPCell()
            celdaTitulo.border = Rectangle.NO_BORDER
            celdaTitulo.verticalAlignment = Element.ALIGN_MIDDLE

            val titulo = Paragraph("INFORME DE ANIMALES Y HÁBITATS", fuenteTitulo)
            titulo.alignment = Element.ALIGN_LEFT
            celdaTitulo.addElement(titulo)

            val subtitulo = Paragraph("Listado completo de fauna asignada por hábitat", fuenteSubtitulo)
            subtitulo.alignment = Element.ALIGN_LEFT
            subtitulo.spacingBefore = 4f
            celdaTitulo.addElement(subtitulo)

            tablaCabecera.addCell(celdaTitulo)
            document.add(tablaCabecera)

            // 3. TABLA CON 6 COLUMNAS (Incluye Hábitat y Clima)
            val tabla = PdfPTable(6)
            tabla.widthPercentage = 100f
            tabla.setWidths(floatArrayOf(2.0f, 1.5f, 2.0f, 1.7f, 1.3f, 1.6f))

            val columnas = listOf(
                "Hábitat" to Element.ALIGN_LEFT,
                "Clima" to Element.ALIGN_LEFT,
                "Animal" to Element.ALIGN_LEFT,
                "Origen" to Element.ALIGN_LEFT,
                "Peso Medio" to Element.ALIGN_RIGHT,
                "Fecha Ingreso" to Element.ALIGN_CENTER
            )
            val colorCabecera = Color(67, 110, 67)

            for ((nombreColumna, alineacion) in columnas) {
                val celda = PdfPCell(Phrase(nombreColumna, fuenteCabecera))
                celda.backgroundColor = colorCabecera
                celda.horizontalAlignment = alineacion
                celda.verticalAlignment = Element.ALIGN_MIDDLE
                celda.setPadding(6f)
                tabla.addCell(celda)
            }

            // 4. INSERTAR LOS DATOS
            var sumaPesos = 0.0

            for (item in lista) {
                val celdaHabitat = PdfPCell(Phrase(item.nombreHabitat, fuenteCelda))
                celdaHabitat.setPadding(5f)
                tabla.addCell(celdaHabitat)

                val celdaClima = PdfPCell(Phrase(item.clima, fuenteCelda))
                celdaClima.setPadding(5f)
                tabla.addCell(celdaClima)

                val celdaAnimal = PdfPCell(Phrase(item.nombreAnimal, fuenteCelda))
                celdaAnimal.setPadding(5f)
                tabla.addCell(celdaAnimal)

                val celdaOrigen = PdfPCell(Phrase(item.origen, fuenteCelda))
                celdaOrigen.setPadding(5f)
                tabla.addCell(celdaOrigen)

                val celdaPeso = PdfPCell(Phrase(String.format("%.2f kg", item.pesoMedio), fuenteCelda))
                celdaPeso.horizontalAlignment = Element.ALIGN_RIGHT
                celdaPeso.setPadding(5f)
                tabla.addCell(celdaPeso)

                val celdaFecha = PdfPCell(Phrase(item.fechaIngreso, fuenteCelda))
                celdaFecha.horizontalAlignment = Element.ALIGN_CENTER
                celdaFecha.setPadding(5f)
                tabla.addCell(celdaFecha)

                sumaPesos += item.pesoMedio
            }

            document.add(tabla)

            // 5. RESUMEN / TOTALES AL PIE
            val totalRegistros = lista.size
            val pesoPromedioGlobal = if (totalRegistros > 0) sumaPesos / totalRegistros else 0.0
            val textoResumen = "\nTotal de asignaciones: $totalRegistros  |  Peso promedio: ${String.format("%.2f kg", pesoPromedioGlobal)}"

            val resumen = Paragraph(
                textoResumen,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11f, colorPrincipal)
            )
            resumen.alignment = Element.ALIGN_RIGHT
            document.add(resumen)

            document.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return ByteArrayInputStream(out.toByteArray())
    }

    fun generarInformeHabitatsCuidadores(lista: List<com.fauna.grupo3.modelo.PdfHabitatCuidador>): ByteArrayInputStream {
        val document = Document(PageSize.A4)
        val out = ByteArrayOutputStream()

        try {
            PdfWriter.getInstance(document, out)
            document.open()

            // 1. FUENTES Y COLORES (mismos que el informe de Pau)
            val colorPrincipal = Color(45, 75, 45)
            val fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18f, colorPrincipal)
            val fuenteSubtitulo = FontFactory.getFont(FontFactory.HELVETICA, 11f, Color.DARK_GRAY)
            val fuenteCabecera = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10f, Color.WHITE)
            val fuenteCelda = FontFactory.getFont(FontFactory.HELVETICA, 9f, Color.BLACK)

            // 2. ENCABEZADO CON IMAGEN + TÍTULO
            val tablaCabecera = PdfPTable(2)
            tablaCabecera.widthPercentage = 100f
            tablaCabecera.setWidths(floatArrayOf(1.2f, 4f))
            tablaCabecera.setSpacingAfter(15f)

            val celdaImagen = PdfPCell()
            celdaImagen.border = Rectangle.NO_BORDER
            celdaImagen.verticalAlignment = Element.ALIGN_MIDDLE
            celdaImagen.horizontalAlignment = Element.ALIGN_LEFT

            try {
                val recursoImagen = ClassPathResource("static/fotos/logo.jpg")
                val logo = Image.getInstance(recursoImagen.inputStream.readAllBytes())
                logo.scaleToFit(70f, 70f)
                celdaImagen.addElement(logo)
            } catch (ex: Exception) {
                // Si no existe el logo, continúa sin romper el PDF
            }
            tablaCabecera.addCell(celdaImagen)

            val celdaTitulo = PdfPCell()
            celdaTitulo.border = Rectangle.NO_BORDER
            celdaTitulo.verticalAlignment = Element.ALIGN_MIDDLE

            val titulo = Paragraph("INFORME DE HÁBITATS Y CUIDADORES", fuenteTitulo)
            titulo.alignment = Element.ALIGN_LEFT
            celdaTitulo.addElement(titulo)

            val subtitulo = Paragraph("Listado completo de cuidadores asignados por hábitat y turno", fuenteSubtitulo)
            subtitulo.alignment = Element.ALIGN_LEFT
            subtitulo.spacingBefore = 4f
            celdaTitulo.addElement(subtitulo)

            tablaCabecera.addCell(celdaTitulo)
            document.add(tablaCabecera)

            // 3. TABLA CON 6 COLUMNAS
            val tabla = PdfPTable(6)
            tabla.widthPercentage = 100f
            tabla.setWidths(floatArrayOf(2.0f, 1.5f, 2.0f, 1.9f, 1.3f, 1.4f))

            val columnas = listOf(
                "Hábitat" to Element.ALIGN_LEFT,
                "Clima" to Element.ALIGN_LEFT,
                "Cuidador" to Element.ALIGN_LEFT,
                "Especialidad" to Element.ALIGN_LEFT,
                "Tarifa €/h" to Element.ALIGN_RIGHT,
                "Turno" to Element.ALIGN_CENTER
            )
            val colorCabecera = Color(67, 110, 67)

            for ((nombreColumna, alineacion) in columnas) {
                val celda = PdfPCell(Phrase(nombreColumna, fuenteCabecera))
                celda.backgroundColor = colorCabecera
                celda.horizontalAlignment = alineacion
                celda.verticalAlignment = Element.ALIGN_MIDDLE
                celda.setPadding(6f)
                tabla.addCell(celda)
            }

            // 4. INSERTAR LOS DATOS
            var sumaTarifas = 0.0

            for (item in lista) {
                val celdaHabitat = PdfPCell(Phrase(item.nombreHabitat, fuenteCelda))
                celdaHabitat.setPadding(5f)
                tabla.addCell(celdaHabitat)

                val celdaClima = PdfPCell(Phrase(item.clima, fuenteCelda))
                celdaClima.setPadding(5f)
                tabla.addCell(celdaClima)

                val celdaCuidador = PdfPCell(Phrase(item.nombreCuidador, fuenteCelda))
                celdaCuidador.setPadding(5f)
                tabla.addCell(celdaCuidador)

                val celdaEspecialidad = PdfPCell(Phrase(item.especialidad, fuenteCelda))
                celdaEspecialidad.setPadding(5f)
                tabla.addCell(celdaEspecialidad)

                val celdaTarifa = PdfPCell(Phrase(String.format("%.2f €", item.tarifa), fuenteCelda))
                celdaTarifa.horizontalAlignment = Element.ALIGN_RIGHT
                celdaTarifa.setPadding(5f)
                tabla.addCell(celdaTarifa)

                val celdaTurno = PdfPCell(Phrase(item.turno, fuenteCelda))
                celdaTurno.horizontalAlignment = Element.ALIGN_CENTER
                celdaTurno.setPadding(5f)
                tabla.addCell(celdaTurno)

                sumaTarifas += item.tarifa
            }

            document.add(tabla)

            // 5. RESUMEN / TOTALES AL PIE
            val totalRegistros = lista.size
            val tarifaPromedio = if (totalRegistros > 0) sumaTarifas / totalRegistros else 0.0
            val textoResumen = "\nTotal de asignaciones: $totalRegistros  |  Tarifa promedio: ${String.format("%.2f €/h", tarifaPromedio)}"

            val resumen = Paragraph(
                textoResumen,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11f, colorPrincipal)
            )
            resumen.alignment = Element.ALIGN_RIGHT
            document.add(resumen)

            document.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return ByteArrayInputStream(out.toByteArray())
    }
}

    fun generarInformeCuidadores(lista: List<com.fauna.grupo3.modelo.Cuidador>): ByteArrayInputStream {
        val document = Document(PageSize.A4)
        val out = ByteArrayOutputStream()
        try {
            PdfWriter.getInstance(document, out)
            document.open()
            val verde = Color(45, 75, 45)
            document.add(Paragraph("INFORME DE CUIDADORES", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18f, verde)))
            document.add(Paragraph("Listado completo de cuidadores registrados", FontFactory.getFont(FontFactory.HELVETICA, 11f, Color.DARK_GRAY)))
            document.add(Paragraph(" "))
            val tabla = PdfPTable(5)
            tabla.widthPercentage = 100f
            tabla.setWidths(floatArrayOf(0.8f, 2.4f, 2.2f, 1.2f, 1.2f))
            val cabecera = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10f, Color.WHITE)
            val celda = FontFactory.getFont(FontFactory.HELVETICA, 9f, Color.BLACK)
            for (nombre in listOf("ID", "Nombre", "Especialidad", "Experiencia", "Tarifa €/h")) {
                val c = PdfPCell(Phrase(nombre, cabecera)); c.backgroundColor = Color(67, 110, 67); c.setPadding(6f); tabla.addCell(c)
            }
            for (item in lista) {
                tabla.addCell(Phrase(item.id_cuidador.toString(), celda))
                tabla.addCell(Phrase(item.nombre, celda))
                tabla.addCell(Phrase(item.especialidad, celda))
                tabla.addCell(Phrase(item.experiencia.toString() + " años", celda))
                tabla.addCell(Phrase(String.format("%.2f", item.tarifa), celda))
            }
            document.add(tabla)
            document.add(Paragraph("\\nTotal de cuidadores: \${lista.size}", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11f, verde)))
            document.close()
        } catch (e: Exception) { e.printStackTrace() }
        return ByteArrayInputStream(out.toByteArray())
    }
