package de.lukasneugebauer.nextcloudcookbook.shopping.domain

import de.lukasneugebauer.nextcloudcookbook.core.util.SearchText
import java.text.NumberFormat
import java.util.Locale

/** A recipe put in the shopping list, with the number of servings chosen. */
data class ShoppingRecipe(
    val id: String,
    val name: String,
    /** Servings the recipe is written for; 0 when it does not say. */
    val originalYield: Int,
    val chosenYield: Int,
    /** The ingredients as written in the recipe. */
    val ingredients: List<String>,
)

/** One line of the shopping list: the same ingredient of every recipe, added up when possible. */
data class ShoppingItem(
    /** Stays the same when the quantities change, so a ticked line stays ticked. */
    val key: String,
    /** "1 l de lait entier", or "Levure chimique : 1 sachet + 10 g" when it cannot be added up. */
    val text: String,
    /** Where it comes from: "Gratin dauphinois 50 cl · Cake 50 cl". */
    val detail: String,
)

/**
 * Builds the shopping list out of the recipes: one line per ingredient. Quantities are adjusted
 * to the servings chosen, then added up when they can be (grams with kilos, centilitres with
 * litres, the same unit, or plain numbers). Otherwise the quantities are written one after the
 * other on the same line.
 */
class ShoppingListBuilder(
    locale: Locale = Locale.getDefault(),
) {
    private val numberFormat =
        NumberFormat.getNumberInstance(locale).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
            isGroupingUsed = false
        }

    fun build(recipes: List<ShoppingRecipe>): List<ShoppingItem> {
        val occurrences =
            recipes.flatMap { recipe ->
                val factor =
                    if (recipe.originalYield > 0 && recipe.chosenYield > 0) {
                        recipe.chosenYield.toDouble() / recipe.originalYield
                    } else {
                        1.0
                    }
                recipe.ingredients
                    .map { it.replace(MARKDOWN_SIGNS, "").trim() }
                    // Empty lines and "## Dough"-like titles are not things to buy.
                    .filter { it.isNotEmpty() && !it.startsWith("#") }
                    .map { line -> Occurrence(recipe.name, parseIngredient(line), factor) }
            }
        return occurrences
            .groupBy { it.ingredient.key }
            .map { (key, group) -> ShoppingItem(key = key, text = lineText(group), detail = detailText(group)) }
    }

    private fun lineText(group: List<Occurrence>): String {
        if (group.size == 1) return group.first().scaledText()

        val withAmount = group.filter { it.ingredient.amount != null }
        if (withAmount.isEmpty()) return group.first().ingredient.original

        val totals =
            withAmount
                .groupBy { it.ingredient.unit?.sumKey }
                .map { (_, sameUnit) -> sameUnit }
        if (totals.size == 1) {
            val sameUnit = totals.first()
            val largest = sameUnit.maxBy { it.scaledAmount() }
            val unit = largest.ingredient.unit
            return when (unit?.family) {
                UnitFamily.MASS, UnitFamily.VOLUME -> {
                    val (amount, symbol) = bestMetric(unit.family, sameUnit)
                    "${format(amount)} $symbol ${largest.ingredient.rest}".trim()
                }
                else -> "${format(sameUnit.sumOf { it.scaledAmount() })}${largest.ingredient.afterAmount}"
            }
        }

        // Cannot be added up: "Levure chimique : 1 sachet + 10 g".
        val parts =
            totals.joinToString(separator = " + ") { sameUnit ->
                val unit = sameUnit.first().ingredient.unit
                when (unit?.family) {
                    UnitFamily.MASS, UnitFamily.VOLUME -> {
                        val (amount, symbol) = bestMetric(unit.family, sameUnit)
                        "${format(amount)} $symbol"
                    }
                    null -> format(sameUnit.sumOf { it.scaledAmount() })
                    else -> {
                        val largest = sameUnit.maxBy { it.scaledAmount() }
                        "${format(sameUnit.sumOf { it.scaledAmount() })} ${largest.ingredient.unitText}"
                    }
                }
            }
        return "${group.first().ingredient.name.replaceFirstChar { it.titlecase() }} : $parts"
    }

    private fun detailText(group: List<Occurrence>): String =
        if (group.size == 1) {
            group.first().recipeName
        } else {
            group.joinToString(separator = " · ") { occurrence ->
                val amount = occurrence.ingredient.amount
                if (amount == null) {
                    occurrence.recipeName
                } else {
                    val unit = occurrence.ingredient.unitText.let { if (it.isEmpty()) "" else " $it" }
                    "${occurrence.recipeName} ${format(occurrence.scaledAmount())}$unit"
                }
            }
        }

    /** The total in grams or millilitres, written in the most readable unit. */
    private fun bestMetric(
        family: UnitFamily,
        sameUnit: List<Occurrence>,
    ): Pair<Double, String> {
        val base = sameUnit.sumOf { it.scaledAmount() * (it.ingredient.unit?.factor ?: 1.0) }
        return when (family) {
            UnitFamily.MASS -> if (base >= 1000) base / 1000 to "kg" else base to "g"
            else -> {
                val usesCentilitres = sameUnit.any { it.ingredient.unit?.factor == CENTILITRE }
                when {
                    base >= 1000 -> base / 1000 to "l"
                    usesCentilitres -> base / 10 to "cl"
                    else -> base to "ml"
                }
            }
        }
    }

    private fun Occurrence.scaledAmount(): Double = (ingredient.amount ?: 0.0) * factor

    private fun Occurrence.scaledText(): String =
        if (ingredient.amount == null || factor == 1.0) {
            ingredient.original
        } else {
            "${format(scaledAmount())}${ingredient.afterAmount}"
        }

    private fun format(amount: Double): String = numberFormat.format(amount)

    private data class Occurrence(
        val recipeName: String,
        val ingredient: ParsedIngredient,
        val factor: Double,
    )

    private companion object {
        const val CENTILITRE = 10.0
        val MARKDOWN_SIGNS = Regex("[*_~`\\[\\]]")
    }
}

internal enum class UnitFamily { MASS, VOLUME, OTHER }

internal data class IngredientUnit(
    /** Units with the same key are added up; grams and kilos share theirs. */
    val sumKey: String,
    val family: UnitFamily,
    /** In grams or millilitres. */
    val factor: Double = 1.0,
)

internal data class ParsedIngredient(
    val original: String,
    val amount: Double?,
    /** Everything after the number: "g de farine", " cl de lait". */
    val afterAmount: String,
    val unit: IngredientUnit?,
    /** The unit as written: "sachet", "cl"; empty without a unit. */
    val unitText: String,
    /** What follows the unit: "de lait entier". */
    val rest: String,
    /** The ingredient alone: "lait entier". */
    val name: String,
    /** The ingredient made comparable: no capitals, accents, plurals or remarks. */
    val key: String,
)

internal fun parseIngredient(line: String): ParsedIngredient {
    val amountMatch = AMOUNT.find(line)
    val afterAmount = amountMatch?.let { line.substring(it.range.last + 1) }
    // "2-3 onions" or "2 à 3 oignons": not one number, kept as written.
    val isRange = afterAmount != null && RANGE_START.containsMatchIn(afterAmount)
    val amount = if (isRange) null else amountMatch?.let { parseAmount(it.groupValues[1]) }

    if (amount == null || afterAmount == null) {
        val name = line.trim()
        return ParsedIngredient(line, null, "", null, "", name, name, keyOf(name))
    }

    val trimmed = afterAmount.trimStart()
    val unitMatch = UNITS.firstNotNullOfOrNull { (regex, unit) -> regex.find(trimmed)?.let { it to unit } }
    val unitText =
        unitMatch
            ?.first
            ?.value
            ?.trim()
            .orEmpty()
    val rest = (unitMatch?.let { trimmed.substring(it.first.range.last + 1) } ?: trimmed).trim()
    val name = rest.replace(CONNECTOR, "").trim()
    return ParsedIngredient(
        original = line,
        amount = amount,
        afterAmount = afterAmount,
        unit = unitMatch?.second,
        unitText = unitText,
        rest = rest,
        name = name,
        key = keyOf(name),
    )
}

private fun keyOf(name: String): String =
    SearchText
        .normalize(name.replace(REMARKS, "").substringBefore(','))
        .replace(NOT_LETTERS, " ")
        .split(' ')
        .filter { it.isNotBlank() }
        .joinToString(" ") { word ->
            if (word.length > 3 && (word.endsWith('s') || word.endsWith('x'))) word.dropLast(1) else word
        }

private fun parseAmount(text: String): Double? {
    val value = text.trim()
    FRACTIONS[value.lastOrNull()]?.let { fraction ->
        val whole = value.dropLast(1).trim()
        return (whole.toDoubleOrNull() ?: 0.0) + fraction
    }
    if (value.contains('/')) {
        val parts = value.split(' ', '/').filter { it.isNotBlank() }.mapNotNull { it.toDoubleOrNull() }
        return when (parts.size) {
            2 -> if (parts[1] != 0.0) parts[0] / parts[1] else null
            3 -> if (parts[2] != 0.0) parts[0] + parts[1] / parts[2] else null
            else -> null
        }
    }
    return value.replace(',', '.').toDoubleOrNull()
}

private val FRACTIONS = mapOf('½' to 0.5, '¼' to 0.25, '¾' to 0.75, '⅓' to 1.0 / 3, '⅔' to 2.0 / 3, '⅛' to 0.125)

private val AMOUNT = Regex("""^\s*(\d+\s*[½¼¾⅓⅔⅛]|\d+\s+\d+\s*/\s*\d+|\d+\s*/\s*\d+|\d+(?:[.,]\d+)?|[½¼¾⅓⅔⅛])""")
private val RANGE_START = Regex("""^\s*(?:-|–|à|a|to|ou|or)\s*\d""")
private val CONNECTOR = Regex("""^(?:de |d'|d’|des |du |of )""", RegexOption.IGNORE_CASE)
private val REMARKS = Regex("""\([^)]*\)""")
private val NOT_LETTERS = Regex("""[^\p{L}\d ]""")

private fun unit(
    pattern: String,
    unit: IngredientUnit,
) = Regex("""^(?:$pattern)(?![\p{L}])\.?""", RegexOption.IGNORE_CASE) to unit

/** Longest names first, so "cl" is not read as "c". */
private val UNITS =
    listOf(
        unit("kilogrammes?|kilos?|kg", IngredientUnit("g", UnitFamily.MASS, 1000.0)),
        unit("milligrammes?|mg", IngredientUnit("g", UnitFamily.MASS, 0.001)),
        unit("grammes?|grams?|gr|g", IngredientUnit("g", UnitFamily.MASS)),
        unit("millilitres?|milliliters?|ml", IngredientUnit("ml", UnitFamily.VOLUME)),
        unit("centilitres?|centiliters?|cl", IngredientUnit("ml", UnitFamily.VOLUME, 10.0)),
        unit("décilitres?|decilitres?|deciliters?|dl", IngredientUnit("ml", UnitFamily.VOLUME, 100.0)),
        unit("litres?|liters?|l", IngredientUnit("ml", UnitFamily.VOLUME, 1000.0)),
        unit(
            "cuill[eè]res? à soupe|cuill[eè]res? a soupe|c\\. ?à ?s|c\\. ?a ?s|c\\. ?à soupe|càs|cas|cs|tablespoons?|tbsp",
            IngredientUnit("tbsp", UnitFamily.OTHER),
        ),
        unit(
            "cuill[eè]res? à café|cuill[eè]res? a cafe|c\\. ?à ?c|c\\. ?a ?c|c\\. ?à café|càc|cac|cc|teaspoons?|tsp",
            IngredientUnit("tsp", UnitFamily.OTHER),
        ),
        unit("sachets?|packets?|paquets?", IngredientUnit("sachet", UnitFamily.OTHER)),
        unit("pincées?|pincees?|pinch(?:es)?", IngredientUnit("pinch", UnitFamily.OTHER)),
        unit("gousses?|cloves?", IngredientUnit("clove", UnitFamily.OTHER)),
        unit("tranches?|slices?", IngredientUnit("slice", UnitFamily.OTHER)),
        unit("boîtes?|boites?|cans?|tins?", IngredientUnit("can", UnitFamily.OTHER)),
        unit("pots?|jars?", IngredientUnit("jar", UnitFamily.OTHER)),
        unit("bottes?|bunch(?:es)?|bouquets?", IngredientUnit("bunch", UnitFamily.OTHER)),
        unit("brins?|sprigs?", IngredientUnit("sprig", UnitFamily.OTHER)),
        unit("feuilles?|leaves|leaf", IngredientUnit("leaf", UnitFamily.OTHER)),
        unit("verres?|glass(?:es)?", IngredientUnit("glass", UnitFamily.OTHER)),
        unit("tasses?|cups?", IngredientUnit("cup", UnitFamily.OTHER)),
        unit("poignées?|poignees?|handfuls?", IngredientUnit("handful", UnitFamily.OTHER)),
        unit("noix|knobs?", IngredientUnit("knob", UnitFamily.OTHER)),
        unit("branches?|stalks?", IngredientUnit("stalk", UnitFamily.OTHER)),
    )
