package cz.mendelup.di

import cz.mendelup.datastore.IDataStoreRepository
import cz.mendelup.fake.FakeDataStoreRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/**
 * Test module that replaces DataStoreModule with fake implementation
 * Used for UI testing without real DataStore
 */
@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [DataStoreModule::class]
)
abstract class FakeDataStoreModule {
    
    @Binds
    @Singleton
    abstract fun provideDataStoreRepository(impl: FakeDataStoreRepositoryImpl): IDataStoreRepository
}
