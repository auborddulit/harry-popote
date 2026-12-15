package de.lukasneugebauer.nextcloudcookbook.shopping.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class ShoppingListBuilderUnitTest {
    private val builder = ShoppingListBuilder(Locale.FRENCH)

    private fun recipe(
        name: String,
        vararg ingredients: String,
        originalYield: Int = 4,
        chosenYield: Int = 4,
    ) = ShoppingRecipe(
        id = name,
        name = name,
        originalYield = originalYield,
        chosenYield = chosenYield,
        ingredients = ingredients.toList(),
    )

    @Test
    fun `keeps a single ingredient as written`() {
        val items = builder.build(listOf(recipe("Gratin", "1,2 kg de pommes de terre", "Sel, poivre")))
        assertEquals(listOf("1,2 kg de pommes de terre", "Sel, poivre"), items.map { it.text })
        assertEquals(listOf("Gratin", "Gratin"), items.map { it.detail })
    }

    @Test
    fun `adds up volumes and masses`() {
        val items =
            builder.build(
                listOf(
                    recipe("Gratin", "50 cl de lait entier", "30 g de beurre"),
                    recipe("Cake", "50 cl de lait entier", "200g de beurre"),
                ),
            )
        assertEquals(listOf("1 l de lait entier", "230 g de beurre"), items.map { it.text })
        assertEquals("Gratin 50 cl · Cake 50 cl", items.first().detail)
    }

    @Test
    fun `adds up plain numbers and the same unit`() {
        val items =
            builder.build(
                listOf(
                    recipe("Tarte", "1 citron", "1 gousse d'ail"),
                    recipe("Cake", "2 citrons", "2 gousses d'ail"),
                ),
            )
        assertEquals(listOf("3 citrons", "3 gousses d'ail"), items.map { it.text })
    }

    @Test
    fun `writes quantities that cannot be added up on one line`() {
        val items =
            builder.build(
                listOf(
                    recipe("Cake", "1 sachet de levure chimique"),
                    recipe("Gratin", "10 g de levure chimique"),
                ),
            )
        assertEquals(listOf("Levure chimique : 1 sachet + 10 g"), items.map { it.text })
    }

    @Test
    fun `adjusts to the servings chosen`() {
        val items =
            builder.build(
                listOf(recipe("Crêpes", "250 g de farine", "4 œufs", "1 pincée de sel", originalYield = 4, chosenYield = 6)),
            )
        assertEquals(listOf("375 g de farine", "6 œufs", "1,5 pincée de sel"), items.map { it.text })
    }

    @Test
    fun `skips titles and keeps ranges as written`() {
        val items = builder.build(listOf(recipe("Soupe", "## Bouillon", "2-3 oignons", "", "1 ½ l d'eau")))
        assertEquals(listOf("2-3 oignons", "1 ½ l d'eau"), items.map { it.text })
    }
}
