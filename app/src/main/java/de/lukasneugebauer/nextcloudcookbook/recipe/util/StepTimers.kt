package de.lukasneugebauer.nextcloudcookbook.recipe.util

/**
 * Durations written in a step ("bake 20 min", "cuire 1 h 15", "10 à 15 minutes", "2 hours"),
 * in minutes, in the order they appear and without repeats. A range gives its longest value.
 */
fun findStepTimers(text: String): List<Int> =
    DURATION
        .findAll(text)
        .mapNotNull { match ->
            val first = match.groupValues[1].toIntOrNull() ?: return@mapNotNull null
            val amount = match.groupValues[2].toIntOrNull() ?: first
            val isHours = match.groupValues[3].isNotEmpty()
            val minutes =
                if (isHours) {
                    amount * 60 + (match.groupValues[4].toIntOrNull() ?: 0)
                } else {
                    amount
                }
            minutes.takeIf { it in 1..MAX_TIMER_MINUTES }
        }.distinct()
        .toList()

private const val MAX_TIMER_MINUTES = 24 * 60

private val DURATION =
    Regex(
        // A number, maybe a range ("10-15", "10 à 15", "10 to 15")...
        """(?<![\d,.])(\d{1,4})(?:\s*(?:-|–|à|a|to|or|ou)\s*(\d{1,4}))?\s*""" +
            // ...then hours, maybe followed by minutes ("1 h 15", "1h15min"), or minutes.
            """(?:(h|hr|hrs|heures?|hours?)(?:\s*(\d{1,2})(?:\s*(?:min|mins|minutes?|mn))?)?|(?:min|mins|minutes?|mn))""" +
            // Not the start of a longer word ("3 hommes", "2 minces").
            """(?![\p{L}\d])""",
        RegexOption.IGNORE_CASE,
    )
