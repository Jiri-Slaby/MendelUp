package cz.mendelup.communication

data class CommunicationError(
    val code: Int,
    val message: String? = null
)
