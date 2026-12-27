package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdaterTest {

    @Test
    fun `test version comparison logic`() {
        // Equal versions
        assertEquals(0, AppUpdater.compareVersionStrings("v1.0", "1.0"))
        assertEquals(0, AppUpdater.compareVersionStrings("1.0.0", "1.0.0"))
        assertEquals(0, AppUpdater.compareVersionStrings("v2.1.3", "2.1.3"))
        assertEquals(0, AppUpdater.compareVersionStrings("Despertador 7h v1.0", "1.0"))

        // Remote newer
        assertTrue(AppUpdater.compareVersionStrings("v1.1", "1.0") > 0)
        assertTrue(AppUpdater.compareVersionStrings("v1.0.1", "1.0.0") > 0)
        assertTrue(AppUpdater.compareVersionStrings("v2.0", "1.9.9") > 0)
        assertTrue(AppUpdater.compareVersionStrings("1.0.5", "1.0.4") > 0)

        // Local newer or up to date
        assertTrue(AppUpdater.compareVersionStrings("v1.0", "1.1") < 0)
        assertTrue(AppUpdater.compareVersionStrings("1.0.0", "1.0.1") < 0)
        assertEquals(0, AppUpdater.compareVersionStrings("release-v1.0", "1.0"))
    }

    @Test
    fun `test github repository normalization`() {
        assertEquals("usuario/repo", ReminderPreferences.normalizeGithubRepo("usuario/repo"))
        assertEquals("usuario/repo", ReminderPreferences.normalizeGithubRepo("  usuario/repo  "))
        assertEquals("usuario/repo", ReminderPreferences.normalizeGithubRepo("https://github.com/usuario/repo"))
        assertEquals("usuario/repo", ReminderPreferences.normalizeGithubRepo("https://github.com/usuario/repo/"))
        assertEquals("usuario/repo", ReminderPreferences.normalizeGithubRepo("https://github.com/usuario/repo.git"))
        assertEquals("usuario/repo", ReminderPreferences.normalizeGithubRepo("http://github.com/usuario/repo"))
        assertEquals("usuario/repo", ReminderPreferences.normalizeGithubRepo("github.com/usuario/repo"))
        assertEquals("usuario/repo", ReminderPreferences.normalizeGithubRepo("https://github.com/usuario/repo/releases"))
        assertEquals("usuario/repo", ReminderPreferences.normalizeGithubRepo("https://github.com/usuario/repo/releases/tag/v1.0"))
    }
}
