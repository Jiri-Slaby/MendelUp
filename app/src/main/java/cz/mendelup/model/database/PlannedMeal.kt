package cz.mendelup.model.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meal_plan")
data class PlannedMeal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "meal_id") val mealId: Int,
    @ColumnInfo(name = "meal_name") val mealName: String,
    @ColumnInfo(name = "meal_name_en") val mealNameEn: String? = null,
    @ColumnInfo(name = "category_name") val categoryName: String? = null,
    @ColumnInfo(name = "category_name_en") val categoryNameEn: String? = null,
    @ColumnInfo(name = "price_student") val priceStudent: Double? = null,
    @ColumnInfo(name = "price_external") val priceExternal: Double? = null,
    @ColumnInfo(name = "allergen_ids") val allergenIds: String? = null, // Comma separated
    @ColumnInfo(name = "menu_date") val menuDate: Long, // Date of the menu
    @ColumnInfo(name = "facility_id") val facilityId: Int,
    @ColumnInfo(name = "facility_name") val facilityName: String,
    @ColumnInfo(name = "facility_name_en") val facilityNameEn: String? = null,
    @ColumnInfo(name = "added_at") val addedAt: Long = System.currentTimeMillis()
)
