package de.lukasneugebauer.nextcloudcookbook.settings.util

import io.github.auborddulit.kit.Accent
import io.github.auborddulit.kit.ModeTheme

/**
 * Before the graphics kit, the app saved its own names for the accent and the theme.
 * They are turned into the kit's choices, so that nobody loses their choice.
 * An accent of the kit's previous palette gives the one that replaces it (Accent.depuisCle).
 * An unknown value gives "System".
 */
object AppearanceMigration {
    private val OLD_ACCENTS =
        mapOf(
            "phone" to Accent.SYSTEME,
            "terracotta" to Accent.ABRICOT,
            "olive" to Accent.SAPIN,
            "slate" to Accent.GENTIANE,
            "plum" to Accent.GRENAT,
            "mustard" to Accent.GENET,
        )

    private val OLD_THEMES =
        mapOf(
            "system" to ModeTheme.SYSTEME,
            "light" to ModeTheme.CLAIR,
            "dark" to ModeTheme.SOMBRE,
        )

    fun accent(saved: String?): Accent = OLD_ACCENTS[saved] ?: Accent.depuisCle(saved)

    fun mode(saved: String?): ModeTheme = OLD_THEMES[saved] ?: ModeTheme.depuisCle(saved)
}
