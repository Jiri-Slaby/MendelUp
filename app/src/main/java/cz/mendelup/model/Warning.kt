package cz.mendelup.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WarningsResponse(
    val items: List<Warning>
)

@JsonClass(generateAdapter = true)
data class Warning(
    val id: Int,
    val date: Long?,
    val created: Long?,
    val triggeredBy: String?,
    val triggeredByFullName: String?,
    val archived: Boolean = false,
    val localizedAttributes: WarningLocalizedAttributes?,
    val audience: List<Audience>?
)

@JsonClass(generateAdapter = true)
data class WarningLocalizedAttributes(
    val cz: WarningLocalized?,
    val en: WarningLocalized?
)

@JsonClass(generateAdapter = true)
data class WarningLocalized(
    val title: String?,
    val description: String?,
    val unformattedDescription: String?
)
