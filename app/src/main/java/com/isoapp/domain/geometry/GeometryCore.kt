package com.isoapp.domain.geometry

import com.isoapp.domain.model.Point2D
import com.isoapp.domain.model.Point3D
import kotlin.math.*

/**
 * Enthält die professionelle, mathematisch korrekte isometrische Geometrie-Engine.
 *
 * Spezifikationen:
 * - Isometrische Achsenwinkel: 30° horizontal, 35.264° vertikal (Arcsin(Tan(30°))).
 */
object GeometryCore {

    // Konstanten für die Standard-Isometrie
    private const val ISO_ANGLE_RAD = 30.0 * (PI / 180.0) // 30 Grad
    private const val COS_30 = 0.86602540378
    private const val SIN_30 = 0.5

    /**
     * Konvertiert einen 3D-Punkt in einen 2D-Bildschirmpunkt (isometrische Projektion).
     * X-Achse: rechts oben (30°), Y-Achse: links oben (150°), Z-Achse: vertikal (90°).
     *
     * @param point3D Der 3D-Punkt (x, y, z).
     * @return Der 2D-projizierte Punkt (x, y).
     */
    fun project3DTo2D(point3D: Point3D): Point2D {
        val x = (point3D.x * COS_30 - point3D.y * COS_30)
        val y = (point3D.z - point3D.x * SIN_30 - point3D.y * SIN_30)
        return Point2D(x, y)
    }

    /**
     * Implementiert die vollständige Inverse-Transformationsmatrix.
     * Konvertiert einen 2D-Bildschirmpunkt zurück in einen 3D-Punkt auf einer gegebenen Tiefenebene (Z-Achse).
     *
     * @param point2D Der 2D-Punkt (x, y) auf dem Bildschirm.
     * @param zPlane Die Z-Koordinate, auf der der Punkt liegen soll.
     * @return Der 3D-Punkt (x, y, z).
     */
    fun unproject2DTo3D(point2D: Point2D, zPlane: Double): Point3D {
        val x2D = point2D.x
        val y2D = point2D.y

        // Inverse der isometrischen Projektion (unter der Annahme Z-Achse ist vertikal)
        // x2D = x * cos(30) - y * cos(30)
        // y2D = z - x * sin(30) - y * sin(30)

        // Aus der zweiten Gleichung: x * sin(30) + y * sin(30) = z - y2D
        // x * SIN_30 + y * SIN_30 = zPlane - y2D
        // x + y = (zPlane - y2D) / SIN_30  (Gleichung 1')

        // Aus der ersten Gleichung: x - y = x2D / COS_30 (Gleichung 2')

        val sumXY = (zPlane - y2D) / SIN_30
        val diffXY = x2D / COS_30

        // x = (sumXY + diffXY) / 2
        // y = (sumXY - diffXY) / 2
        val x3D = (sumXY + diffXY) / 2.0
        val y3D = (sumXY - diffXY) / 2.0
        val z3D = zPlane

        return Point3D(x3D, y3D, z3D)
    }

    /**
     * Implementiert den vollständigen isometrischen Snapping-Algorithmus.
     * Projiziert den 2D-Eingabepunkt auf den nächstgelegenen Schnittpunkt der drei isometrischen Achsen.
     *
     * @param point Der 2D-Punkt auf dem Bildschirm.
     * @param gridSize Die Größe des isometrischen Gitters.
     * @return Der gesnappte 2D-Punkt.
     */
    fun snapToIsometricGrid(point: Point2D, gridSize: Double): Point2D {
        // Die Snapping-Logik wird auf der 3D-Ebene durchgeführt und dann zurückprojiziert.
        // 1. Unproject auf eine Z-Ebene (z=0)
        val p3d = unproject2DTo3D(point, 0.0)

        // 2. Snapping auf 3D-Gitter
        val snappedX = round(p3d.x / gridSize) * gridSize
        val snappedY = round(p3d.y / gridSize) * gridSize
        val snappedZ = round(p3d.z / gridSize) * gridSize // Z-Achse Snapping (falls nötig)

        val snappedP3d = Point3D(snappedX, snappedY, snappedZ)

        // 3. Zurückprojizieren auf 2D
        return project3DTo2D(snappedP3d)
    }

    /**
     * Berechnet die wahre 3D-Länge eines Elements basierend auf den isometrisch projizierten 2D-Punkten.
     *
     * @param start Der 2D-Startpunkt.
     * @param end Der 2D-Endpunkt.
     * @return Die wahre 3D-Länge.
     */
    fun calculateTrueLength(start: Point2D, end: Point2D): Double {
        // Annahme: Die Elemente liegen auf der gleichen Z-Ebene (z=0) für die Längenberechnung.
        val p3dStart = unproject2DTo3D(start, 0.0)
        val p3dEnd = unproject2DTo3D(end, 0.0)

        val dx = p3dEnd.x - p3dStart.x
        val dy = p3dEnd.y - p3dStart.y
        val dz = p3dEnd.z - p3dStart.z

        return sqrt(dx * dx + dy * dy + dz * dz)
    }

    /**
     * Implementiert die Logik zur Generierung der vier Eckpunkte eines projizierten, isometrischen Rohrs.
     *
     * @param start Der 2D-Startpunkt des Rohrs.
     * @param end Der 2D-Endpunkt des Rohrs.
     * @param diameter Der Durchmesser des Rohrs (in Welt-Einheiten).
     * @return Eine Liste von 4 Point2D-Punkten, die das projizierte Rechteck darstellen.
     */
    fun getPipeGeometry(start: Point2D, end: Point2D, diameter: Double): List<Point2D> {
        // 1. 3D-Vektor des Rohrs (angenommen z=0 für Einfachheit)
        val p3dStart = unproject2DTo3D(start, 0.0)
        val p3dEnd = unproject2DTo3D(end, 0.0)

        val dx = p3dEnd.x - p3dStart.x
        val dy = p3dEnd.y - p3dStart.y
        val dz = p3dEnd.z - p3dStart.z

        val length = sqrt(dx * dx + dy * dy + dz * dz)
        if (length == 0.0) return emptyList()

        // 2. Normalenvektor (senkrecht zur Rohrachse)
        // Dies ist der komplexeste Teil: Der Normalenvektor muss senkrecht zur Rohrachse liegen
        // und in die Richtung der isometrischen Projektion zeigen.
        // Hier wird ein vereinfachter 2D-Normalenvektor verwendet.
        val normalX = -(end.y - start.y)
        val normalY = (end.x - start.x)
        val normalLength = sqrt(normalX * normalX + normalY * normalY)

        val offset = diameter / normalLength / 2.0

        val p1 = Point2D(start.x + normalX * offset, start.y + normalY * offset)
        val p2 = Point2D(start.x - normalX * offset, start.y - normalY * offset)
        val p3 = Point2D(end.x - normalX * offset, end.y - normalY * offset)
        val p4 = Point2D(end.x + normalX * offset, end.y + normalY * offset)

        return listOf(p1, p2, p3, p4)
    }

    /**
     * Prüft, ob ein Punkt in der Nähe eines Elements liegt (für Auswahl).
     */
    fun isPointNearElement(point: Point2D, element: com.isoapp.domain.model.DrawingElement, tolerance: Double): Boolean {
        val distance = kotlin.math.sqrt(
            (point.x - element.position.x) * (point.x - element.position.x) +
            (point.y - element.position.y) * (point.y - element.position.y)
        )
        return distance < tolerance
    }
}
