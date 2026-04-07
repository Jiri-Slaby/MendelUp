package cz.mendelup.model.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [Note::class, FavoriteFood::class, PlannedMeal::class], version = 4, exportSchema = false)
@TypeConverters(Converters::class)
abstract class MendeluDatabase : RoomDatabase() {
    abstract fun mendeluDao(): MendeluDao
}
