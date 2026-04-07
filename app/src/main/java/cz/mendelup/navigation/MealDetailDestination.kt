package cz.mendelup.navigation

import kotlinx.serialization.Serializable

@Serializable
data class MealDetailDestination(
    val mealId: Int,
    val mealNameCz: String?,
    val mealNameEn: String?,
    val categoryCz: String?,
    val categoryEn: String?,
    val allergenIds: String?, // comma-separated
    val imageIds: String?, // comma-separated
    val priceStudent: Double?,
    val priceExternal: Double?,
    val priceTeacher: Double?,
    val available: Boolean
)
