package de.lukasneugebauer.nextcloudcookbook.recipe.util

import de.lukasneugebauer.nextcloudcookbook.recipe.presentation.list.RecipeListViewModel
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeParseException

/**
 * Reads a date sent by the server ("2024-03-01T18:30:00+0000", sometimes without the offset),
 * or returns `null` when there is none or it cannot be read.
 */
fun parseRecipeDate(text: String): Instant? {
    if (text.isBlank()) return null
    return try {
        ZonedDateTime.parse(text, RecipeListViewModel.DATE_TIME_FORMATTER).toInstant()
    } catch (e: DateTimeParseException) {
        try {
            LocalDateTime
                .parse(text, RecipeListViewModel.DATE_TIME_FORMATTER)
                .atZone(ZoneId.systemDefault())
                .toInstant()
        } catch (e: DateTimeParseException) {
            null
        }
    }
}
