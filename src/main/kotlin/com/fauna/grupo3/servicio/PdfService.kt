package com.fauna.grupo3.servicio

import com.lowagie.text.*
import com.lowagie.text.pdf.*
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Service
import java.awt.Color
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Único generador de PDFs del proyecto. Todos los informes comparten el diseño
 * de cartelería Fauna (banner oscuro, tarjetas de resumen, tabla con filas
 * alternas y pie de página). Solo cambian los datos y el color de acento,
 * que es el de la tarjeta de cada tabla.
 */
@Service
class PdfService {

    enum class EstiloCelda { NORMAL, NEGRITA, SUAVE }

    data class ColumnaPdf(
        val titulo: String,
        val peso: Float,
        val alineacion: Int = Element.ALIGN_LEFT,
        val estilo: EstiloCelda = EstiloCelda.NORMAL
    )

    companion object {
        // Mismos colores que fauna.css (acento de cada tabla intermedia)
        val MANGO = Color(255, 162, 0)
        val LIMA = Color(166, 224, 0)
        val CIELO = Color(0, 162, 255)
        val VIOLETA = Color(138, 43, 226)
        val CORAL = Color(255, 59, 31)
    }

    /**
     * @param etiqueta texto pequeño sobre el título (en el color de acento)
     * @param color color de acento del informe
     * @param kpis tarjetas de resumen: pares (etiqueta, valor); lo normal son 3
     */
    fun generarInforme(
        etiqueta: String,
        titulo: String,
        subtitulo: String,
        color: Color,
        kpis: List<Pair<String, String>>,
        columnas: List<ColumnaPdf>,
        filas: List<List<String>>,
        mensajeVacio: String
    ): ByteArrayInputStream {
        // Márgenes amplios y equilibrados
        val document = Document(PageSize.A4, 36f, 36f, 36f, 50f)
        val out = ByteArrayOutputStream()

        try {
            val writer = PdfWriter.getInstance(document, out)

            // Paleta inspirada en fauna.css
            val colorTinta = Color(18, 38, 27)         // #12261b
            val colorTintaSuave = Color(74, 94, 80)    // #4a5e50
            val colorSuelo = Color(232, 238, 221)      // #e8eedd
            val colorPapel = Color(247, 250, 241)      // #f7faf1
            val colorMango = MANGO
            val colorBordeSuave = Color(210, 220, 200)

            // Pie de página en todas las hojas
            writer.pageEvent = PieDePaginaFauna(colorTintaSuave, colorBordeSuave)

            document.open()

            // Tipografías
            val fEtiqueta = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, color)
            val fTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20f, Color.WHITE)
            val fSubtitulo = FontFactory.getFont(FontFactory.HELVETICA, 10f, colorSuelo)
            val fFecha = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9f, colorMango)

            val fKpiLabel = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8f, colorTintaSuave)
            val fKpiValor = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16f, colorTinta)

            val fCabeceraTabla = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, Color.WHITE)
            val fCeldaNegrita = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, colorTinta)
            val fCelda = FontFactory.getFont(FontFactory.HELVETICA, 9f, colorTinta)
            val fCeldaSuave = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, colorTintaSuave)

            // =========================================================
            // 1. BANNER DE CABECERA
            // =========================================================
            val banner = PdfPTable(3)
            banner.widthPercentage = 100f
            banner.setWidths(floatArrayOf(1.1f, 4.2f, 1.7f))
            banner.setSpacingAfter(16f)

            // Celda Logo
            val celdaLogo = PdfPCell().apply {
                backgroundColor = colorTinta
                border = Rectangle.NO_BORDER
                setPadding(14f)
                verticalAlignment = Element.ALIGN_MIDDLE
                horizontalAlignment = Element.ALIGN_CENTER
            }
            try {
                val recursoImagen = ClassPathResource("static/fotos/logo.jpg")
                val logo = Image.getInstance(recursoImagen.inputStream.readAllBytes())
                logo.scaleToFit(56f, 56f)
                celdaLogo.addElement(logo)
            } catch (ex: Exception) {
                val pLogo = Paragraph("FAUNA", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14f, colorMango))
                celdaLogo.addElement(pLogo)
            }
            banner.addCell(celdaLogo)

            // Celda Títulos
            val celdaCentro = PdfPCell().apply {
                backgroundColor = colorTinta
                border = Rectangle.NO_BORDER
                setPaddingTop(16f)
                setPaddingBottom(16f)
                setPaddingLeft(8f)
                verticalAlignment = Element.ALIGN_MIDDLE
            }
            celdaCentro.addElement(Paragraph(etiqueta, fEtiqueta))
            celdaCentro.addElement(Paragraph(titulo, fTitulo).apply { spacingBefore = 2f })
            celdaCentro.addElement(Paragraph(subtitulo, fSubtitulo).apply { spacingBefore = 4f })
            banner.addCell(celdaCentro)

            // Celda Fecha
            val fechaHoy = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            val celdaDerecha = PdfPCell().apply {
                backgroundColor = colorTinta
                border = Rectangle.NO_BORDER
                setPadding(16f)
                verticalAlignment = Element.ALIGN_BOTTOM
                horizontalAlignment = Element.ALIGN_RIGHT
            }
            celdaDerecha.addElement(
                Paragraph("EMITIDO EL", FontFactory.getFont(FontFactory.HELVETICA, 7.5f, colorSuelo)).apply {
                    alignment = Element.ALIGN_RIGHT
                }
            )
            celdaDerecha.addElement(
                Paragraph(fechaHoy, fFecha).apply {
                    alignment = Element.ALIGN_RIGHT
                    spacingBefore = 2f
                }
            )
            banner.addCell(celdaDerecha)

            document.add(banner)

            // =========================================================
            // 2. TARJETAS DE RESUMEN (KPIs)
            // =========================================================
            if (kpis.isNotEmpty()) {
                val tablaKpis = PdfPTable(kpis.size)
                tablaKpis.widthPercentage = 100f
                tablaKpis.setSpacingAfter(18f)

                // Acentos: el color del informe, la tinta y el mango (como en el diseño original)
                val acentos = listOf(color, colorTinta, colorMango)

                for ((i, kpi) in kpis.withIndex()) {
                    val acento = acentos[i % acentos.size]
                    val tarjeta = PdfPCell().apply {
                        backgroundColor = colorPapel
                        borderColor = colorBordeSuave
                        borderWidth = 1f
                        borderColorLeft = acento
                        borderWidthLeft = 4f
                        setPaddingTop(10f)
                        setPaddingBottom(10f)
                        setPaddingLeft(12f)
                        addElement(Paragraph(kpi.first.uppercase(), fKpiLabel))
                        addElement(Paragraph(kpi.second, fKpiValor).apply { spacingBefore = 3f })
                    }
                    tablaKpis.addCell(tarjeta)
                }
                document.add(tablaKpis)
            }

            // =========================================================
            // 3. TABLA DE DATOS
            // =========================================================
            if (filas.isEmpty()) {
                val cajaVacia = PdfPTable(1).apply { widthPercentage = 100f }
                val celdaVacia = PdfPCell(Phrase(mensajeVacio, fCeldaSuave)).apply {
                    backgroundColor = colorPapel
                    borderColor = colorBordeSuave
                    horizontalAlignment = Element.ALIGN_CENTER
                    setPadding(24f)
                }
                cajaVacia.addCell(celdaVacia)
                document.add(cajaVacia)
            } else {
                val tabla = PdfPTable(columnas.size)
                tabla.widthPercentage = 100f
                tabla.headerRows = 1 // Repite la cabecera si hay varias páginas
                tabla.setWidths(columnas.map { it.peso }.toFloatArray())

                for (columna in columnas) {
                    val celdaCab = PdfPCell(Phrase(columna.titulo, fCabeceraTabla)).apply {
                        backgroundColor = colorTinta
                        border = Rectangle.BOTTOM
                        borderColorBottom = color
                        borderWidthBottom = 2.5f
                        horizontalAlignment = columna.alineacion
                        verticalAlignment = Element.ALIGN_MIDDLE
                        setPaddingTop(9f)
                        setPaddingBottom(9f)
                        setPaddingLeft(8f)
                        setPaddingRight(8f)
                    }
                    tabla.addCell(celdaCab)
                }

                filas.forEachIndexed { index, fila ->
                    val bgFila = if (index % 2 == 0) Color.WHITE else colorPapel

                    for ((i, valor) in fila.withIndex()) {
                        val columna = columnas[i]
                        val fuente = when (columna.estilo) {
                            EstiloCelda.NEGRITA -> fCeldaNegrita
                            EstiloCelda.SUAVE -> fCeldaSuave
                            EstiloCelda.NORMAL -> fCelda
                        }
                        val celda = PdfPCell(Phrase(valor, fuente)).apply {
                            backgroundColor = bgFila
                            border = Rectangle.BOTTOM
                            borderColorBottom = colorBordeSuave
                            borderWidthBottom = 0.75f
                            horizontalAlignment = columna.alineacion
                            verticalAlignment = Element.ALIGN_MIDDLE
                            setPaddingTop(8f)
                            setPaddingBottom(8f)
                            setPaddingLeft(8f)
                            setPaddingRight(8f)
                        }
                        tabla.addCell(celda)
                    }
                }

                document.add(tabla)
            }

            document.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return ByteArrayInputStream(out.toByteArray())
    }

    // Clase interna para dibujar un pie de página limpio en cada hoja
    private class PieDePaginaFauna(
        private val colorTexto: Color,
        private val colorLinea: Color
    ) : PdfPageEventHelper() {
        override fun onEndPage(writer: PdfWriter, document: Document) {
            val cb = writer.directContent
            val fuentePie = FontFactory.getFont(FontFactory.HELVETICA, 8f, colorTexto)

            // Línea divisoria sutil
            cb.setColorStroke(colorLinea)
            cb.setLineWidth(0.75f)
            cb.moveTo(document.leftMargin(), document.bottomMargin() - 12f)
            cb.lineTo(document.pageSize.width - document.rightMargin(), document.bottomMargin() - 12f)
            cb.stroke()

            // Texto izquierdo
            ColumnText.showTextAligned(
                cb,
                Element.ALIGN_LEFT,
                Phrase("Fauna — Sistema de Gestión Zoológica (Grupo 3)", fuentePie),
                document.leftMargin(),
                document.bottomMargin() - 24f,
                0f
            )

            // Número de página a la derecha
            ColumnText.showTextAligned(
                cb,
                Element.ALIGN_RIGHT,
                Phrase("Página ${writer.pageNumber}", fuentePie),
                document.pageSize.width - document.rightMargin(),
                document.bottomMargin() - 24f,
                0f
            )
        }
    }
}
