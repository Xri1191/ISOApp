package com.isoapp.infrastructure

import android.content.Context
import com.isoapp.domain.model.Drawing
import com.isoapp.domain.model.DrawingElement
import com.isoapp.domain.model.Point2D
import com.isoapp.domain.model.Point3D
import com.isoapp.domain.geometry.GeometryCore
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.font.PDType1Font
import java.io.File
import javax.inject.Inject

class ExportManager @Inject constructor(
    private val context: Context
) {
    /**
     * Exportiert die Zeichnung als PDF unter Verwendung von PDFBox.
     * Zeichnet isometrische Elemente als Vektoren (vereinfacht).
     */
    fun exportPDF(drawing: Drawing): File {
        val file = File(context.filesDir, "${drawing.name}.pdf")
        PDDocument().use { document ->
            val page = PDPage()
            document.addPage(page)

            PDPageContentStream(document, page).use { contentStream ->
                contentStream.beginText()
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12f)
                contentStream.newLineAtOffset(100f, 700f)
                contentStream.showText("ISO-App Zeichnung: ${drawing.name}")
                contentStream.endText()

                // Zeichne Elemente als Vektoren
                drawing.elements.forEach { element ->
                    // Simuliere isometrische Linie
                    val start = element.position
                    val end = Point2D(start.x + 100.0, start.y - 50.0) // Beispiel für isometrische Verschiebung

                    contentStream.setLineWidth(2f)
                    contentStream.moveTo(start.x.toFloat(), 600f - start.y.toFloat())
                    contentStream.lineTo(end.x.toFloat(), 600f - end.y.toFloat())
                    contentStream.stroke()

                    contentStream.beginText()
                    contentStream.setFont(PDType1Font.HELVETICA, 8f)
                    contentStream.newLineAtOffset(start.x.toFloat() + 5f, 600f - start.y.toFloat() + 5f)
                    contentStream.showText(element.partId)
                    contentStream.endText()
                }

            }
            document.save(file)
        }
        return file
    }

    /**
     * Implementiert die Logik zur Generierung einer ASCII STL-Datei, die ein 3D-Netz für ein einfaches Rohrsegment generiert.
     */
    fun exportSTL(drawing: Drawing): File {
        val file = File(context.filesDir, "${drawing.name}.stl")
        val stlBuilder = StringBuilder()

        stlBuilder.append("solid ${drawing.name}\n")

        drawing.elements.forEach { element ->
            // Vereinfachte 2D->3D Konvertierung (angenommen z=0)
            val p3dStart = GeometryCore.unproject2DTo3D(element.position, 0.0)
            // Simuliere Endpunkt für ein 100-Einheiten langes Rohr entlang der X-Achse
            val p3dEnd = Point3D(p3dStart.x + 100.0, p3dStart.y, p3dStart.z)

            // Generiere ein 3D-Netz (Zylinder-Annäherung mit 8 Dreiecken)
            val radius = 5.0
            val vertices = generateCylinderVertices(p3dStart, p3dEnd, radius)

            // Fügen Sie die Dreiecke des Zylinders zur STL-Datei hinzu
            for (i in 0 until 4) {
                // Generiere die Dreiecke für die Seitenflächen
                val j = (i + 1) % 4
                // Dreieck 1 (Seite)
                addTriangle(stlBuilder, vertices[i], vertices[j], vertices[i + 4])
                // Dreieck 2 (Seite)
                addTriangle(stlBuilder, vertices[j], vertices[j + 4], vertices[i + 4])
            }
            // Fügen Sie die Dreiecke für die Endkappen hinzu (vereinfacht)
        }

        stlBuilder.append("endsolid ${drawing.name}\n")
        file.writeText(stlBuilder.toString())
        return file
    }

    private fun generateCylinderVertices(start: Point3D, end: Point3D, radius: Double): List<Point3D> {
        // Simuliert 4 Punkte auf dem Kreis für die Enden des Zylinders
        val points = mutableListOf<Point3D>()
        // Endkappe 1 (Start)
        points.add(Point3D(start.x, start.y + radius, start.z))
        points.add(Point3D(start.x + radius, start.y, start.z))
        points.add(Point3D(start.x, start.y - radius, start.z))
        points.add(Point3D(start.x - radius, start.y, start.z))
        // Endkappe 2 (Ende)
        points.add(Point3D(end.x, end.y + radius, end.z))
        points.add(Point3D(end.x + radius, end.y, end.z))
        points.add(Point3D(end.x, end.y - radius, end.z))
        points.add(Point3D(end.x - radius, end.y, end.z))
        return points
    }

    private fun addTriangle(builder: StringBuilder, p1: Point3D, p2: Point3D, p3: Point3D) {
        // Normalenvektor (vereinfacht)
        builder.append("  facet normal 0 0 1\n")
        builder.append("    outer loop\n")
        builder.append("      vertex ${p1.x} ${p1.y} ${p1.z}\n")
        builder.append("      vertex ${p2.x} ${p2.y} ${p2.z}\n")
        builder.append("      vertex ${p3.x} ${p3.y} ${p3.z}\n")
        builder.append("    endloop\n")
        builder.append("  endfacet\n")
    }

    /**
     * Exportiert die Zeichnung als SVG-Datei.
     * Zeichnet isometrische Linien mit einfacher Tiefensortierung.
     */
    fun exportSVG(drawing: Drawing): File {
        val file = File(context.filesDir, "${drawing.name}.svg")
        val svgBuilder = StringBuilder()

        svgBuilder.append("<svg width=\"1000\" height=\"800\" viewBox=\"0 0 1000 800\" xmlns=\"http://www.w3.org/2000/svg\">\n")
        svgBuilder.append("  <style>.pipe { stroke: black; stroke-width: 3; fill: none; }</style>\n")

        // 1. Elemente nach Tiefe (Z-Koordinate) sortieren (einfache Sortierung nach Y-Koordinate auf dem Bildschirm)
        val sortedElements = drawing.elements.sortedBy { it.position.y }

        // 2. Zeichne Elemente
        sortedElements.forEach { element ->
            val start = element.position
            val end = Point2D(start.x + 100.0, start.y - 50.0) // Beispiel für isometrische Verschiebung

            // Einfache Tiefensortierung: Elemente mit kleinerem Y-Wert (weiter oben) werden zuerst gezeichnet
            // Hier müsste die tatsächliche 3D-Z-Koordinate verwendet werden.

            svgBuilder.append("  <line x1=\"${start.x}\" y1=\"${start.y}\" x2=\"${end.x}\" y2=\"${end.y}\" class=\"pipe\" />\n")
            svgBuilder.append("  <circle cx=\"${start.x}\" cy=\"${start.y}\" r=\"5\" fill=\"red\" />\n")
            svgBuilder.append("  <text x=\"${start.x + 10}\" y=\"${start.y}\" font-size=\"12\">${element.partId}</text>\n")
        }

        svgBuilder.append("</svg>")
        file.writeText(svgBuilder.toString())
        return file
    }
}
