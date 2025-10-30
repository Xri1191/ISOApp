package com.isoapp.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.isoapp.data.entity.DimensionEntity
import com.isoapp.data.entity.DrawingEntity
import com.isoapp.data.entity.PartEntity
import com.isoapp.data.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PartDao {
    @Query("SELECT * FROM parts")
    fun getAllParts(): Flow<List<PartEntity>>

    @Query("SELECT * FROM parts WHERE id = :id")
    suspend fun getPartById(id: String): PartEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPart(part: PartEntity)

    @Update
    suspend fun updatePart(part: PartEntity)

    @Query("DELETE FROM parts WHERE id = :id")
    suspend fun deletePart(id: String)
}

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedTimestamp DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: String): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity)

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProject(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrawing(drawing: DrawingEntity)

    @Query("SELECT * FROM drawings WHERE id = :id")
    suspend fun getDrawingById(id: String): DrawingEntity?

    @Update
    suspend fun updateDrawing(drawing: DrawingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDimension(dimension: DimensionEntity)

    @Query("SELECT * FROM dimensions WHERE id = :id")
    suspend fun getDimensionById(id: String): DimensionEntity?
}
