package com.isoapp.domain.usecase

import com.isoapp.domain.model.Drawing
import com.isoapp.domain.model.Project
import com.isoapp.data.repository.ProjectRepository
import com.isoapp.domain.model.DrawingElement
import com.isoapp.domain.model.Point2D
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class GetProjectsUseCase @Inject constructor(
    private val repository: ProjectRepository
) {
    operator fun invoke(): Flow<List<Project>> = repository.projects
}

class CreateProjectUseCase @Inject constructor(
    private val repository: ProjectRepository
) {
    suspend operator fun invoke(name: String): Project {
        val newDrawingId = UUID.randomUUID().toString()
        val newProject = Project(
            id = UUID.randomUUID().toString(),
            name = name,
            description = "Erstellt am ${java.time.LocalDateTime.now()}",
            drawingIds = listOf(newDrawingId)
        )
        val initialDrawing = Drawing(
            id = newDrawingId,
            name = "Hauptzeichnung",
            elements = listOf(
                DrawingElement(
                    partId = "pipe_100", // Beispiel-Teil
                    position = Point2D(200.0, 200.0)
                )
            )
        )
        repository.saveProject(newProject)
        repository.saveDrawing(initialDrawing)
        return newProject
    }
}

class GetDrawingUseCase @Inject constructor(
    private val repository: ProjectRepository
) {
    suspend operator fun invoke(drawingId: String): Drawing? {
        return repository.getDrawingById(drawingId)
    }
}

class SaveDrawingUseCase @Inject constructor(
    private val repository: ProjectRepository
) {
    suspend operator fun invoke(drawing: Drawing) {
        repository.saveDrawing(drawing)
    }
}
