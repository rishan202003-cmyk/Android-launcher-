package com.example.env.data

import android.net.Uri
import java.net.URLEncoder

/**
 * Strict URL normalizer and validator for the built-in browser.
 * Permits only http/https schemes and blocks javascript:, file:, content:, and data: URLs.
 */
object UrlSanitizer {

  private val ALLOWED_SCHEMES = setOf("http", "https")

  fun normalizeUserInput(rawInput: String): String {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) return "https://www.google.com"

    val lower = trimmed.lowercase()
    if (lower.startsWith("javascript:") ||
      lower.startsWith("data:") ||
      lower.startsWith("file:") ||
      lower.startsWith("content:") ||
      lower.startsWith("intent:")
    ) {
      return "https://www.google.com"
    }

    val candidate = when {
      lower.startsWith("https://") -> trimmed
      lower.startsWith("http://") -> "https://" + trimmed.removePrefix("http://")
      looksLikeDomain(trimmed) -> "https://$trimmed"
      else -> {
        val encoded = URLEncoder.encode(trimmed, Charsets.UTF_8.name())
        return "https://www.google.com/search?q=$encoded"
      }
    }

    return if (isAllowedNavigationUrl(candidate)) candidate else "https://www.google.com"
  }

  fun isAllowedNavigationUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val parsed = try {
      Uri.parse(url)
    } catch (_: Exception) {
      return false
    }
    val scheme = parsed.scheme?.lowercase() ?: return false
    if (scheme !in ALLOWED_SCHEMES) return false
    val host = parsed.host?.lowercase() ?: return false
    return host.isNotBlank()
  }

  private fun looksLikeDomain(value: String): Boolean {
    if (value.contains(' ')) return false
    val dotIndex = value.indexOf('.')
    return dotIndex > 0 && dotIndex < value.lastIndex && !value.endsWith('.')
  }
}
