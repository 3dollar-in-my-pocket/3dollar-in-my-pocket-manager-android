package app.threedollars.domain.dto

enum class SnsPlatform {
    THREADS,
    INSTAGRAM,
    ;

    companion object {
        fun fromKey(key: String?): SnsPlatform? = entries.firstOrNull { it.name == key }
    }
}

enum class SnsLinkStatus {
    CONNECTED,
    EXPIRED,
    ;

    companion object {
        fun fromKey(key: String?): SnsLinkStatus = entries.firstOrNull { it.name == key } ?: EXPIRED
    }
}

data class SnsLinkDto(
    val snsLinkId: String,
    val platform: SnsPlatform,
    val status: SnsLinkStatus,
    val username: String,
    val connectedAt: String,
)
