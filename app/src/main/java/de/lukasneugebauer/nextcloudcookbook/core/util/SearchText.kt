package de.lukasneugebauer.nextcloudcookbook.core.util

import java.text.Normalizer
import java.util.Locale

/**
 * Text comparison for the search: capitals and accents do not count, so "creme" finds "Crème".
 */
object SearchText {
    /** The words of a search, made comparable. */
    fun words(query: String): List<String> =
        normalize(query)
            .split(' ', ',', ';')
            .filter { it.isNotBlank() }

    fun normalize(text: String): String = fold(text).first

    fun contains(
        text: String,
        normalizedWord: String,
    ): Boolean = normalize(text).contains(normalizedWord)

    /** Where each word appears in [text] (positions in [text] itself), for highlighting. */
    fun findRanges(
        text: String,
        normalizedWords: List<String>,
    ): List<IntRange> {
        if (normalizedWords.isEmpty()) return emptyList()
        val (folded, origins) = fold(text)
        return normalizedWords.mapNotNull { word ->
            val start = folded.indexOf(word)
            if (start < 0 || word.isEmpty()) {
                null
            } else {
                origins[start]..origins[start + word.length - 1]
            }
        }
    }

    /** The text without capitals and accents, and for each of its letters the position it comes from. */
    private fun fold(text: String): Pair<String, IntArray> {
        val folded = StringBuilder(text.length)
        val origins = ArrayList<Int>(text.length)
        text.forEachIndexed { index, char ->
            Normalizer
                .normalize(char.toString(), Normalizer.Form.NFD)
                .filter { Character.getType(it) != Character.NON_SPACING_MARK.toInt() }
                .lowercase(Locale.ROOT)
                .forEach {
                    folded.append(it)
                    origins.add(index)
                }
        }
        return folded.toString() to origins.toIntArray()
    }
}
