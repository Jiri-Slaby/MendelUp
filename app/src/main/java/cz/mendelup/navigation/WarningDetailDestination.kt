package cz.mendelup.navigation

import kotlinx.serialization.Serializable

@Serializable
data class WarningDetailDestination(
    val warningId: Int,
    val titleCz: String?,
    val titleEn: String?,
    val descriptionCz: String?,
    val descriptionEn: String?,
    val date: Long?,
    val triggeredByFullName: String?
)
