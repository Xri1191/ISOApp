package com.isoapp.data.repository

import com.isoapp.data.dao.PartDao
import com.isoapp.data.dao.ProjectDao
import com.isoapp.data.mapper.toDomain
import com.isoapp.data.mapper.toEntity
import com.isoapp.domain.model.Drawing
import com.isoapp.domain.model.Part
import com.isoapp.domain.model.Project
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// --- Interfaces ---

interface PartRepository {
    val parts: Flow<List<Part>>
    suspend fun getPartById(id: String): Part?
    suspend fun savePart(part: Part)
    suspend fun deletePart(id: String)
    suspend fun importPartsFromJson(json: String): Int
}

interface ProjectRepository {
    val projects: Flow<List<Project>>
    suspend fun getProjectById(id: String): Project?
    suspend fun saveProject(project: Project)
    suspend fun deleteProject(id: String)
    suspend fun saveDrawing(drawing: Drawing)
    suspend fun getDrawingById(id: String): Drawing?
    suspend fun exportProjectToZip(projectId: String, path: String)
    suspend fun importProjectFromZip(path: String): Project
}

// --- Implementations ---

@Singleton
class PartRepositoryImpl @Inject constructor(
    private val partDao: PartDao
) : PartRepository {
    override val parts: Flow<List<Part>> = partDao.getAllParts().map { list -> list.map { it.toDomain() } }

    override suspend fun getPartById(id: String): Part? {
        return partDao.getPartById(id)?.toDomain()
    }

    override suspend fun savePart(part: Part) {
        partDao.insertPart(part.toEntity())
    }

    override suspend fun deletePart(id: String) {
        partDao.deletePart(id)
    }

    override suspend fun importPartsFromJson(json: String): Int {
        // Boilerplate: Simuliert den Import
        return 0
    }
}

@Singleton
class ProjectRepositoryImpl @Inject constructor(
    private val projectDao: ProjectDao
) : ProjectRepository {
    override val projects: Flow<List<Project>> = projectDao.getAllProjects().map { list -> list.map { it.toDomain() } }

    override suspend fun getProjectById(id: String): Project? {
        return projectDao.getProjectById(id)?.toDomain()
    }

    override suspend fun saveProject(project: Project) {
        projectDao.insertProject(project.toEntity())
    }

    override suspend fun deleteProject(id: String) {
        projectDao.deleteProject(id)
    }

    override suspend fun saveDrawing(drawing: Drawing) {
        projectDao.insertDrawing(drawing.toEntity())
    }

    override suspend fun getDrawingById(id: String): Drawing? {
        return projectDao.getDrawingById(id)?.toDomain()
    }

    override suspend fun exportProjectToZip(projectId: String, path: String) {
        // Boilerplate: Simuliert den Export
        // Hier müsste die Logik zum Sammeln aller Daten und Erstellen der ZIP-Datei stehen
        println("Simuliere Export von Projekt $projectId nach $path")
    }

    override suspend fun importProjectFromZip(path: String): Project {
        // Boilerplate: Simuliert den Import
        // Hier müsste die Logik zum Entpacken und Speichern der Daten stehen
        println("Simuliere Import von Projekt aus $path")
        throw NotImplementedError()
    }
}
