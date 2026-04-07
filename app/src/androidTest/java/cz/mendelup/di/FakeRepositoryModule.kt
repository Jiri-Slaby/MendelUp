package cz.mendelup.di

import cz.mendelup.data.IMealPlanRepository
import cz.mendelup.data.INoteRepository
import cz.mendelup.fake.FakeMealPlanRepositoryImpl
import cz.mendelup.fake.FakeNoteRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/**
 * Test module that replaces RepositoryModule with fake implementations
 * Used for UI testing without real Room database
 */
@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [RepositoryModule::class]
)
abstract class FakeRepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindNoteRepository(impl: FakeNoteRepositoryImpl): INoteRepository
    
    @Binds
    @Singleton
    abstract fun bindMealPlanRepository(impl: FakeMealPlanRepositoryImpl): IMealPlanRepository
}
