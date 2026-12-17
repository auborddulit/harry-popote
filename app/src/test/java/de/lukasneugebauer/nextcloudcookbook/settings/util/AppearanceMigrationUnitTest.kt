package de.lukasneugebauer.nextcloudcookbook.settings.util

import io.github.auborddulit.kit.Accent
import io.github.auborddulit.kit.ModeTheme
import org.junit.Assert.assertEquals
import org.junit.Test

class AppearanceMigrationUnitTest {
    @Test
    fun `turns the old accents into the kit accents`() {
        assertEquals(Accent.SYSTEME, AppearanceMigration.accent("phone"))
        assertEquals(Accent.CUIVRE, AppearanceMigration.accent("terracotta"))
        assertEquals(Accent.VERT, AppearanceMigration.accent("olive"))
        assertEquals(Accent.BLEU, AppearanceMigration.accent("slate"))
        assertEquals(Accent.PRUNE, AppearanceMigration.accent("plum"))
        assertEquals(Accent.OCRE, AppearanceMigration.accent("mustard"))
    }

    @Test
    fun `turns the old themes into the kit themes`() {
        assertEquals(ModeTheme.SYSTEME, AppearanceMigration.mode("system"))
        assertEquals(ModeTheme.CLAIR, AppearanceMigration.mode("light"))
        assertEquals(ModeTheme.SOMBRE, AppearanceMigration.mode("dark"))
    }

    @Test
    fun `keeps the kit values and gives System for anything else`() {
        assertEquals(Accent.SARCELLE, AppearanceMigration.accent("sarcelle"))
        assertEquals(Accent.SYSTEME, AppearanceMigration.accent("framboise"))
        assertEquals(Accent.SYSTEME, AppearanceMigration.accent(null))
        assertEquals(ModeTheme.SOMBRE, AppearanceMigration.mode("sombre"))
        assertEquals(ModeTheme.SYSTEME, AppearanceMigration.mode("auto"))
        assertEquals(ModeTheme.SYSTEME, AppearanceMigration.mode(null))
    }
}
