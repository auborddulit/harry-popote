package de.lukasneugebauer.nextcloudcookbook.recipe.util

import org.junit.Assert.assertEquals
import org.junit.Test

class StepTimersUnitTest {
    @Test
    fun `finds minutes`() {
        assertEquals(listOf(20), findStepTimers("Faites cuire 20 min à feu doux."))
        assertEquals(listOf(45), findStepTimers("Bake for 45 minutes."))
        assertEquals(listOf(5), findStepTimers("Laissez reposer 5mn"))
    }

    @Test
    fun `finds hours with or without minutes`() {
        assertEquals(listOf(75), findStepTimers("Enfournez et laissez cuire 1 h 15, jusqu'à ce que ce soit doré."))
        assertEquals(listOf(90), findStepTimers("Cuire 1h30min"))
        assertEquals(listOf(120), findStepTimers("Simmer for 2 hours."))
        assertEquals(listOf(60), findStepTimers("Laissez lever 1 heure."))
    }

    @Test
    fun `uses the longest value of a range`() {
        assertEquals(listOf(15), findStepTimers("Cuire 10 à 15 minutes."))
        assertEquals(listOf(12), findStepTimers("Bake 10-12 min."))
    }

    @Test
    fun `finds several durations once each`() {
        assertEquals(
            listOf(10, 30),
            findStepTimers("Faites revenir 10 min, puis mijotez 30 min. Remuez toutes les 10 min."),
        )
    }

    @Test
    fun `ignores numbers that are not durations`() {
        assertEquals(emptyList<Int>(), findStepTimers("Préchauffez le four à 180 °C avec 3 hommes et 200 g de farine."))
        assertEquals(emptyList<Int>(), findStepTimers("Coupez en rondelles de 3 mm."))
        assertEquals(emptyList<Int>(), findStepTimers("Ajoutez 2 minces tranches."))
    }
}
