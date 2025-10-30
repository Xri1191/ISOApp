package com.isoapp.di

import android.content.Context
import com.isoapp.data.database.AppDatabase
import com.isoapp.data.repository.PartRepository
import com.isoapp.data.repository.PartRepositoryImpl
import com.isoapp.data.repository.ProjectRepository
import com.isoapp.data.repository.ProjectRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    fun providePartDao(db: AppDatabase) = db.partDao()

    @Provides
    fun provideProjectDao(db: AppDatabase) = db.projectDao()

    @Provides
    @Singleton
    fun providePartRepository(impl: PartRepositoryImpl): PartRepository = impl

    @Provides
    @Singleton
    fun provideProjectRepository(impl: ProjectRepositoryImpl): ProjectRepository = impl
}
