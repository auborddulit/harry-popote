package de.lukasneugebauer.nextcloudcookbook.settings.util

import io.github.auborddulit.kit.Accent
import io.github.auborddulit.kit.ModeTheme
import org.junit.Assert.assertEquals
import org.junit.Test

class AppearanceMigrationUnitTest {
    @Test
    fun `turns the old accents into the kit accents`() {
        assertEquals(Accent.SYSTEME, AppearanceMigration.accent("phone"))
        assertEquals(Accent.ABRICOT, AppearanceMigration.accent("terracotta"))
        assertEquals(Accent.SAPIN, AppearanceMigration.accent("olive"))
        assertEquals(Accent.GENTIANE, AppearanceMigration.accent("slate"))
        assertEquals(Accent.GRENAT, AppearanceMigration.accent("plum"))
        assertEquals(Accent.GENET, AppearanceMigration.accent("mustard"))
    }

    @Test
    fun `turns the previous kit palette into the current one`() {
        assertEquals(Accent.TORRENT, AppearanceMigration.accent("sarcelle"))
        assertEquals(Accent.GENTIANE, AppearanceMigration.accent("bleu"))
        assertEquals(Accent.GRENAT, AppearanceMigration.accent("prune"))
        assertEquals(Accent.ABRICOT, AppearanceMigration.accent("cuivre"))
        assertEquals(Accent.GENET, AppearanceMigration.accent("ocre"))
        assertEquals(Accent.SAPIN, AppearanceMigration.accent("vert"))
    }

    @Test
    fun `turns the old themes into the kit themes`() {
        assertEquals(ModeTheme.SYSTEME, AppearanceMigration.mode("system"))
        assertEquals(ModeTheme.CLAIR, AppearanceMigration.mode("light"))
        assertEquals(ModeTheme.SOMBRE, AppearanceMigration.mode("dark"))
    }

    @Test
    fun `keeps the kit values and gives System for anything else`() {
        assertEquals(Accent.TORRENT, AppearanceMigration.accent("torrent"))
        assertEquals(Accent.SYSTEME, AppearanceMigration.accent("framboise"))
        assertEquals(Accent.SYSTEME, AppearanceMigration.accent(null))
        assertEquals(ModeTheme.SOMBRE, AppearanceMigration.mode("sombre"))
        assertEquals(ModeTheme.SYSTEME, AppearanceMigration.mode("auto"))
        assertEquals(ModeTheme.SYSTEME, AppearanceMigration.mode(null))
    }
}
