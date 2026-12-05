package app.threedollars.manager.feature.storemanagement.components.profile

private val URL_SCHEME_PREFIXES = listOf("http://", "https://")
private const val DEFAULT_URL_SCHEME = "https://"

internal fun normalizeSnsUrl(input: String): String {
    val trimmed = input.trim()
    return when {
        trimmed.isEmpty() -> ""
        URL_SCHEME_PREFIXES.any { trimmed.startsWith(it, ignoreCase = true) } -> trimmed
        else -> DEFAULT_URL_SCHEME + trimmed
    }
}
