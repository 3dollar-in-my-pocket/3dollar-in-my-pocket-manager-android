package app.threedollars.domain.sns

import app.threedollars.domain.dto.SnsPlatform

enum class SnsLinkFailure {
    DENIED,
    EXPIRED_REQUEST,
    FAILED,
    ;

    companion object {
        fun fromKey(key: String?): SnsLinkFailure = entries.firstOrNull { it.name == key } ?: FAILED
    }
}

sealed interface SnsLinkCallback {
    val platform: SnsPlatform

    class Authorized(
        override val platform: SnsPlatform,
        val state: String,
        val handoff: String,
    ) : SnsLinkCallback {
        override fun toString(): String = "Authorized(platform=$platform)"
    }

    data class Failed(
        override val platform: SnsPlatform,
        val failure: SnsLinkFailure,
    ) : SnsLinkCallback

    companion object {
        fun from(
            platformKey: String?,
            state: String?,
            handoff: String?,
            result: String?,
        ): SnsLinkCallback? {
            val platform = SnsPlatform.fromKey(platformKey) ?: return null
            if (!state.isNullOrBlank() && !handoff.isNullOrBlank()) {
                return Authorized(platform = platform, state = state, handoff = handoff)
            }
            return Failed(platform = platform, failure = SnsLinkFailure.fromKey(result))
        }
    }
}
