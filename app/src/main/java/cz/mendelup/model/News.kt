package cz.mendelup.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class NewsResponse(
    val items: List<News>
)

@JsonClass(generateAdapter = true)
data class News(
    val id: Int,
    val localizedAttributes: NewsLocalizedAttributes?,
    val titleImageUrl: String?,
    val audience: List<Audience>?,
    val created: Long?,
    val startDate: String?,
    val endDate: String?,
    val isArchived: Boolean = false,
    val isConcept: Boolean = false
)

@JsonClass(generateAdapter = true)
data class NewsLocalizedAttributes(
    val cz: NewsLocalized?,
    val en: NewsLocalized?
)

@JsonClass(generateAdapter = true)
data class NewsLocalized(
    val title: String?,
    val text: String?,
    val unformattedText: String?,
    val customPlace: String?
)

@JsonClass(generateAdapter = true)
data class Audience(
    val id: Int,
    val localizedAttributes: AudienceLocalizedAttributes?,
    val iconName: String?
)

@JsonClass(generateAdapter = true)
data class AudienceLocalizedAttributes(
    val cz: AudienceLocalized?,
    val en: AudienceLocalized?
)

@JsonClass(generateAdapter = true)
data class AudienceLocalized(
    val name: String?
)
