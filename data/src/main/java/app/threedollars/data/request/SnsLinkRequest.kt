package app.threedollars.data.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SnsLinkAuthorizationRequest(
    @SerialName("returnUrl")
    val returnUrl: String,
)

@Serializable
internal class SnsLinkConnectRequest(
    @SerialName("state")
    val state: String,
    @SerialName("handoff")
    val handoff: String,
)
