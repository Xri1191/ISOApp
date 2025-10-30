package com.isoapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.isoapp.domain.model.DrawingElement

@Entity(tableName = "parts")
data class PartEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val modelData: String, // JSON oder Pfad zu 3D-Modelldaten
    val parameters: String, // JSON der Bauteilparameter
    val symbol: String, // SVG-Pfad oder Symbol-ID
    val material: String
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String?,
    val createdTimestamp: Long,
    val updatedTimestamp: Long,
    val drawingIds: String // Serialisierte Liste von Drawing IDs
)

@Entity(tableName = "drawings")
data class DrawingEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val name: String,
    val elements: String, // Serialisierte Liste von DrawingElement
    val dimensions: String // Serialisierte Liste von DimensionEntity IDs
)

@Entity(tableName = "dimensions")
data class DimensionEntity(
    @PrimaryKey val id: String,
    val fromPoint: String, // Serialisiertes Point2D
    val toPoint: String, // Serialisiertes Point2D
    val value: Double,
    val type: String // Länge, Radius, Winkel etc.
)
