package app.threedollars.manager.feature.storemanagement.components.profile

import app.threedollars.common.util.PhoneNumberUtils

private val URL_SCHEME_PREFIXES = listOf("http://", "https://")
private const val DEFAULT_URL_SCHEME = "https://"

internal fun normalizeSnsUrl(input: String): String {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return ""
    val scheme = URL_SCHEME_PREFIXES.firstOrNull { trimmed.startsWith(it, ignoreCase = true) }
    return if (scheme == null) DEFAULT_URL_SCHEME + trimmed else scheme + trimmed.substring(scheme.length)
}

internal fun isContactNumberSavable(current: String, original: String): Boolean =
    current == original || current.isEmpty() || PhoneNumberUtils.isCompletePhoneNumber(current)
