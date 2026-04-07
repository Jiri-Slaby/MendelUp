package cz.mendelup.model.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_foods")
data class FavoriteFood(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val foodName: String,
    val canteenId: Int
)
