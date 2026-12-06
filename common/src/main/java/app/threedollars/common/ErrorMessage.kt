package app.threedollars.common

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

private val errorJson = Json { ignoreUnknownKeys = true; isLenient = true }

fun String?.toDisplayErrorMessage(): String? {
    val raw = this?.trim().orEmpty()
    if (raw.isEmpty()) return null
    val json = runCatching { errorJson.parseToJsonElement(raw) as? JsonObject }.getOrNull() ?: return raw
    return runCatching { json["message"]?.jsonPrimitive?.contentOrNull }.getOrNull()?.takeIf { it.isNotBlank() }
}
