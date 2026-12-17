package app.threedollars.data.response

import app.threedollars.domain.dto.SnsLinkDto
import app.threedollars.domain.dto.SnsLinkStatus
import app.threedollars.domain.dto.SnsPlatform
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SnsLinkListResponse(
    @SerialName("contents")
    val contents: List<SnsLinkResponse> = listOf(),
) {
    fun toDtos(): List<SnsLinkDto> = contents.mapNotNull { it.toDtoOrNull() }
}

@Serializable
internal data class SnsLinkResponse(
    @SerialName("snsLinkId")
    val snsLinkId: String = "",
    @SerialName("snsPlatform")
    val snsPlatform: String? = null,
    @SerialName("status")
    val status: String? = null,
    @SerialName("username")
    val username: String = "",
    @SerialName("connectedAt")
    val connectedAt: String = "",
) {
    fun toDtoOrNull(): SnsLinkDto? {
        val platform = SnsPlatform.fromKey(snsPlatform) ?: return null
        if (snsLinkId.isBlank()) return null
        return SnsLinkDto(
            snsLinkId = snsLinkId,
            platform = platform,
            status = SnsLinkStatus.fromKey(status),
            username = username,
            connectedAt = connectedAt,
        )
    }
}

@Serializable
internal data class SnsLinkAuthorizationResponse(
    @SerialName("authorizeUrl")
    val authorizeUrl: String = "",
)
