package cz.mendelup.di

import android.content.Context
import androidx.room.Room
import cz.mendelup.model.database.MendeluDao
import cz.mendelup.model.database.MendeluDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MendeluDatabase {
        return Room.databaseBuilder(
            context,
            MendeluDatabase::class.java,
            "mendelu_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideMendeluDao(database: MendeluDatabase): MendeluDao {
        return database.mendeluDao()
    }
}
