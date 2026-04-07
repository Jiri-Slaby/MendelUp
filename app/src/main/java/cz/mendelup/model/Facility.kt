package cz.mendelup.model

import kotlinx.serialization.Serializable

@Serializable
data class Facility(
    val id: Int,
    val name: String,
    val nameEn: String,
    val description: String? = null,
    val address: String? = null,
    val contact: FacilityContact? = null,
    val openingHours: FacilityOpeningHours? = null,
    val location: FacilityLocation? = null
)

@Serializable
data class FacilityContact(
    val phone: String? = null,
    val email: String? = null,
    val website: String? = null
)

@Serializable
data class FacilityOpeningHours(
    val monday: String? = null,
    val tuesday: String? = null,
    val wednesday: String? = null,
    val thursday: String? = null,
    val friday: String? = null,
    val saturday: String? = null,
    val sunday: String? = null
)

@Serializable
data class FacilityLocation(
    val lat: Double,
    val lon: Double
)

@Serializable
data class FacilityListResponse(
    val items: List<Facility>
)
