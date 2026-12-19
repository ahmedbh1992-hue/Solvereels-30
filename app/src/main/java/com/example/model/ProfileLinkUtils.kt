package com.example.model

import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

const val SOLVEREELS_APP_BASE_URL = "https://solvereels.app/"

/**
 * Strips leading '@', trims whitespace, and keeps safe username characters.
 */
fun normalizeProfileUsername(rawHandleOrUsername: String): String {
    val cleaned = rawHandleOrUsername
        .trim()
        .removePrefix("@")
        .trim()
    return cleaned
        .replace(Regex("[^a-zA-Z0-9._-]"), "")
        .take(48)
}

/**
 * Generates a direct shareable profile link using the `?profile=username` query parameter.
 */
fun buildCreatorProfileShareUrl(
    rawHandleOrUsername: String,
    baseUrl: String = SOLVEREELS_APP_BASE_URL
): String {
    val username = normalizeProfileUsername(rawHandleOrUsername)
    val cleanBase = baseUrl.trim().ifBlank { SOLVEREELS_APP_BASE_URL }
    if (username.isEmpty()) return cleanBase
    val encoded = URLEncoder.encode(username, StandardCharsets.UTF_8.name())
    val separator = if (cleanBase.contains("?")) "&" else "?"
    return "$cleanBase${separator}profile=$encoded"
}

/**
 * Extracts and normalizes a creator `@handle` from any deep link URL containing `?profile=username`.
 */
fun extractProfileUsernameFromUriString(uriString: String?): String? {
    if (uriString.isNullOrBlank()) return null
    val rawQuery = runCatching {
        URI(uriString.trim()).rawQuery
    }.getOrNull() ?: uriString.substringAfter("?", "").substringBefore("#").takeIf { it.isNotEmpty() }
    if (rawQuery.isNullOrBlank()) return null

    val pairs = rawQuery.split("&")
    for (pair in pairs) {
        val parts = pair.split("=", limit = 2)
        if (parts.size == 2 && parts[0].equals("profile", ignoreCase = true)) {
            val decoded = runCatching {
                URLDecoder.decode(parts[1], StandardCharsets.UTF_8.name())
            }.getOrDefault(parts[1])
            val normalized = normalizeProfileUsername(decoded)
            if (normalized.length >= 2) {
                return "@$normalized"
            }
        }
    }
    return null
}
