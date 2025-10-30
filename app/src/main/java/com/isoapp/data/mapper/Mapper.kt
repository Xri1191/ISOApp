package com.isoapp.data.mapper

import com.isoapp.data.database.Converters
import com.isoapp.data.entity.DimensionEntity
import com.isoapp.data.entity.DrawingEntity
import com.isoapp.data.entity.PartEntity
import com.isoapp.data.entity.ProjectEntity
import com.isoapp.domain.model.Dimension
import com.isoapp.domain.model.Drawing
import com.isoapp.domain.model.Part
import com.isoapp.domain.model.Project
import java.time.Instant

private val converters = Converters()

// --- Part Mapping ---
fun PartEntity.toDomain(): Part {
    return Part(
        id = id,
        name = name,
        description = description,
        modelData = modelData,
        parameters = parameters,
        symbol = symbol,
        material = material
    )
}

fun Part.toEntity(): PartEntity {
    return PartEntity(
        id = id,
        name = name,
        description = description,
        modelData = modelData,
        parameters = parameters,
        symbol = symbol,
        material = material
    )
}

// --- Project Mapping ---
fun ProjectEntity.toDomain(): Project {
    return Project(
        id = id,
        name = name,
        description = description,
        drawingIds = converters.toStringList(drawingIds)
    )
}

fun Project.toEntity(): ProjectEntity {
    val now = Instant.now().toEpochMilli()
    return ProjectEntity(
        id = id,
        name = name,
        description = description,
        createdTimestamp = now,
        updatedTimestamp = now,
        drawingIds = converters.fromStringList(drawingIds)
    )
}

// --- Drawing Mapping ---
fun DrawingEntity.toDomain(): Drawing {
    return Drawing(
        id = id,
        name = name,
        elements = converters.toDrawingElementList(elements),
        dimensions = emptyList() // Dimensionen müssen separat geladen werden
    )
}

fun Drawing.toEntity(): DrawingEntity {
    return DrawingEntity(
        id = id,
        projectId = "", // Muss im Use Case gesetzt werden
        name = name,
        elements = converters.fromDrawingElementList(elements),
        dimensions = converters.fromStringList(dimensions.map { it.id })
    )
}

// --- Dimension Mapping ---
fun DimensionEntity.toDomain(): Dimension {
    return Dimension(
        id = id,
        fromPoint = converters.toPoint2D(fromPoint),
        toPoint = converters.toPoint2D(toPoint),
        value = value
    )
}

fun Dimension.toEntity(): DimensionEntity {
    return DimensionEntity(
        id = id,
        fromPoint = converters.fromPoint2D(fromPoint),
        toPoint = converters.fromPoint2D(toPoint),
        value = value,
        type = "Length" // Vereinfacht
    )
}
