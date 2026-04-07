package cz.mendelup.di

import cz.mendelup.communication.IMendeluRemoteRepository
import cz.mendelup.communication.MendeluAPI
import cz.mendelup.communication.MendeluRemoteRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RemoteRepositoryModule {

    @Provides
    @Singleton
    fun provideMendeluRemoteRepository(api: MendeluAPI): IMendeluRemoteRepository =
        MendeluRemoteRepositoryImpl(api)
}
