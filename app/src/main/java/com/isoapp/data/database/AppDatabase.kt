package com.isoapp.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.isoapp.data.dao.PartDao
import com.isoapp.data.dao.ProjectDao
import com.isoapp.data.entity.DimensionEntity
import com.isoapp.data.entity.DrawingEntity
import com.isoapp.data.entity.PartEntity
import com.isoapp.data.entity.ProjectEntity

@Database(
    entities = [
        PartEntity::class,
        ProjectEntity::class,
        DrawingEntity::class,
        DimensionEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun partDao(): PartDao
    abstract fun projectDao(): ProjectDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "iso_app_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
