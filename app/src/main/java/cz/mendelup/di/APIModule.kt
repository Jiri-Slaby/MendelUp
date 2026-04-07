package cz.mendelup.di

import cz.mendelup.communication.MendeluAPI
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object APIModule {

    @Provides
    @Singleton
    fun provideMendeluAPI(retrofit: Retrofit): MendeluAPI =
        retrofit.create(MendeluAPI::class.java)
}
