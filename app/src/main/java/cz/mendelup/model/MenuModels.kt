package cz.mendelup.model

import kotlinx.serialization.Serializable

@Serializable
data class MenuResponse(
    val content: MenuContent
)

@Serializable
data class MenuContent(
    val currentWeek: WeekMenu
)

@Serializable
data class WeekMenu(
    val facilityId: Int,
    val validFrom: Long,
    val validUntil: Long,
    val menuDays: List<MenuDay>
)

@Serializable
data class MenuDay(
    val date: Long,
    val facilityOpenTime: Long,
    val facilityClosedTime: Long,
    val isFacilityOpen: Boolean,
    val menuItems: List<MenuItem> = emptyList()
)

@Serializable
data class MenuItem(
    val available: Boolean,
    val meal: Meal,
    val price: Price? = null
)

@Serializable
data class Price(
    val external: Double? = null,
    val student: Double? = null,
    val teacher: Double? = null
)

@Serializable
data class Meal(
    val id: Int,
    val allergenIds: List<Int>? = null,
    val imageIds: List<Int>? = null,
    val localizedAttributes: LocalizedAttributes? = null,
    val category: MealCategory? = null
)

@Serializable
data class LocalizedAttributes(
    val cz: LocalizedName? = null,
    val en: LocalizedName? = null
)

@Serializable
data class LocalizedName(
    val name: String? = null
)

@Serializable
data class MealCategory(
    val skmId: Int,
    val localizedAttributes: LocalizedAttributes? = null
)
