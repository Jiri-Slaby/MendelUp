package cz.mendelup.model.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MendeluDao {
    // Notes
    @Query("SELECT * FROM notes ORDER BY creation_date DESC")
    fun getAllNotes(): Flow<List<Note>>
    
    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNoteById(id: Long): Note?

    @Insert
    suspend fun insertNote(note: Note): Long
    
    @Update
    suspend fun updateNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)
    
    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    // Favorite Foods
    @Query("SELECT * FROM favorite_foods")
    fun getAllFavoriteFoods(): Flow<List<FavoriteFood>>

    @Insert
    suspend fun insertFavoriteFood(food: FavoriteFood)

    @Delete
    suspend fun deleteFavoriteFood(food: FavoriteFood)
    
    // Meal Plan
    @Query("SELECT * FROM meal_plan ORDER BY menu_date ASC, added_at ASC")
    fun getAllPlannedMeals(): Flow<List<PlannedMeal>>
    
    @Query("SELECT * FROM meal_plan WHERE meal_id = :mealId AND menu_date = :menuDate LIMIT 1")
    suspend fun getPlannedMeal(mealId: Int, menuDate: Long): PlannedMeal?
    
    @Insert
    suspend fun insertPlannedMeal(meal: PlannedMeal): Long
    
    @Delete
    suspend fun deletePlannedMeal(meal: PlannedMeal)
    
    @Query("DELETE FROM meal_plan WHERE id = :id")
    suspend fun deletePlannedMealById(id: Long)
}
