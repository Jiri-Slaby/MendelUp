package cz.mendelup.di

import cz.mendelup.data.IMealPlanRepository
import cz.mendelup.data.INoteRepository
import cz.mendelup.data.MealPlanRepositoryImpl
import cz.mendelup.data.NoteRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindNoteRepository(impl: NoteRepositoryImpl): INoteRepository
    
    @Binds
    @Singleton
    abstract fun bindMealPlanRepository(impl: MealPlanRepositoryImpl): IMealPlanRepository
}
