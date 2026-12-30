package de.lukasneugebauer.nextcloudcookbook.core.util

private val SCHEME = Regex("^[A-Za-z][A-Za-z0-9+.-]*://")

/**
 * Turns the server address typed by the user into an `https://` address.
 *
 * - Without `https://`, it is added.
 * - Any other kind of address (`http://`…) returns null: the app password must not travel in clear.
 */
fun String.toHttpsUrlOrNull(): String? {
    val text = filterNot { it.isWhitespace() }
    if (text.isEmpty()) return null
    if (!SCHEME.containsMatchIn(text)) return "https://$text"
    return if (text.startsWith("https://", ignoreCase = true)) "https://" + text.substring("https://".length) else null
}

/** True for an address that starts with `https://`. */
fun String.isHttps(): Boolean = startsWith("https://", ignoreCase = true)
