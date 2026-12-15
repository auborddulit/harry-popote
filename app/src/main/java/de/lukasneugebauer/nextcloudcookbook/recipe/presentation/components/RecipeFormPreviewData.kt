package de.lukasneugebauer.nextcloudcookbook.recipe.presentation.components

import androidx.compose.foundation.layout.size
import de.lukasneugebauer.nextcloudcookbook.category.domain.model.Category
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Ingredient
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Instruction
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Recipe
import de.lukasneugebauer.nextcloudcookbook.recipe.domain.model.Tool
import java.time.Duration

internal val MockedRecipe =
    Recipe(
        id = "1",
        name = "Lorem ipsum",
        description = "Lorem ipsum dolor sit amet",
        url = "https://www.example.com",
        imageOrigin = "https://www.example.com/image.jpg",
        imageUrl = "/apps/cookbook/recipes/1/image?size=full",
        category = "Lorem ipsum",
        keywords = emptyList(),
        yield = 2,
        prepTime = null,
        cookTime = Duration.parse("PT0H35M0S"),
        totalTime = Duration.parse("PT1H50M0S"),
        nutrition = null,
        tools =
            List(1) {
                Tool(id = it, value = "Lorem ipsum")
            },
        ingredients =
            List(2) {
                Ingredient(id = it, value = "Lorem ipsum")
            },
        instructions =
            List(1) {
                Instruction(
                    id = it,
                    value =
                        """Lorem ipsum dolor sit amet, consetetur sadipscing elitr, sed diam nonumy eirmod
                    |tempor invidunt ut labore et dolore magna aliquyam erat, sed diam voluptua. At
                    |vero eos et accusam et justo duo dolores et ea rebum. Stet clita kasd gubergren,
                    |no sea takimata sanctus est Lorem ipsum dolor sit amet.
                        """.trimMargin(),
                )
            },
        createdAt = "",
        modifiedAt = "",
    )

internal val MockedCategories =
    listOf(
        Category("Lorem", 3),
        Category("ipsum", 2),
    )
