package cz.mendelup.navigation

import kotlinx.serialization.Serializable

@Serializable
data class NewsDetailDestination(
    val newsId: Int,
    val titleCz: String?,
    val titleEn: String?,
    val textCz: String?,
    val textEn: String?,
    val imageUrl: String?,
    val created: Long?
)
