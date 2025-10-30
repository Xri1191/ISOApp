package com.isoapp.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

// --- Geometrie Basis ---

@Serializable
data class Point2D(val x: Double, val y: Double)

@Serializable
data class Point3D(val x: Double, val y: Double, val z: Double)

@Serializable
data class Offset(val dx: Double, val dy: Double)

// --- Bauteile und Zeichnungselemente ---

@Serializable
data class Part(
    val id: String,
    val name: String,
    val description: String,
    val modelData: String, // JSON für 3D-Geometrie-Parameter
    val parameters: String, // JSON für Norm-Parameter (DN, Wandstärke etc.)
    val symbol: String, // Pfad zum 2D-Symbol
    val material: String
)

@Serializable
data class DrawingElement(
    val id: String = UUID.randomUUID().toString(),
    val partId: String,
    val position: Point2D,
    val rotation: Double = 0.0,
    val scale: Double = 1.0,
    val isSelected: Boolean = false,
    val elementConnections: List<Connection> = emptyList() // Für 2D-Topologie
)

@Serializable
data class Connection(
    val startPoint: Point2D,
    val endPoint: Point2D,
    val type: String // Z.B. "Pipe", "Elbow"
)

@Serializable
data class Dimension(
    val id: String = UUID.randomUUID().toString(),
    val fromPoint: Point2D,
    val toPoint: Point2D,
    val value: Double,
    val type: String = "Length"
)

@Serializable
data class Drawing(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Neue Zeichnung",
    val elements: List<DrawingElement> = emptyList(),
    val dimensions: List<Dimension> = emptyList()
)

@Serializable
data class Project(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String? = null,
    val drawingIds: List<String> = emptyList()
)
