// Copyright (c) 2026 Thibaud Maneval - Techtical (https://www.techtical.fr)
// SPDX-License-Identifier: MIT

package fr.techtical.nextsh.desktop

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The external links of the app (public repository, privacy policy): their addresses, the scheme
 * filter every one of them goes through before it reaches the system browser, the texts of the
 * "About" section of the settings, and the way the settings screen reaches the privacy policy
 * (read from the source: the screen itself cannot be run here).
 */
class ExternalLinksTest {

    private fun moduleFile(path: String): File {
        val candidates = listOf(path, "desktop/$path")
        return candidates.map { File(it) }.firstOrNull { it.isFile } ?: error("$path not found (tried $candidates)")
    }

    private val entry = Regex("<string name=\"([^\"]+)\">(.*?)</string>", RegexOption.DOT_MATCHES_ALL)

    private fun texts(folder: String): Map<String, String> =
        entry.findAll(moduleFile("src/desktopMain/composeResources/$folder/strings.xml").readText(Charsets.UTF_8))
            .associate { it.groupValues[1] to it.groupValues[2] }

    private val french by lazy { texts("values") }
    private val english by lazy { texts("values-en") }

    /** The code of a source of the app, without its comment lines. */
    private fun source(pathUnderDesktop: String): String =
        moduleFile("src/desktopMain/kotlin/fr/techtical/nextsh/desktop/$pathUnderDesktop").readText(Charsets.UTF_8)
            .lines().filterNot { it.trim().startsWith("//") || it.trim().startsWith("*") || it.trim().startsWith("/*") }
            .joinToString("\n")

    private val settings by lazy { source("settings/SettingsScreen.kt") }

    // ── Addresses ────────────────────────────────────────────────────────────

    @Test
    fun `the privacy policy is the PRIVACY file of the public repository, on main`() {
        assertEquals("https://github.com/Hilen-Techtical/NextSH/blob/main/PRIVACY.md", RepositoryUrls.PRIVACY_POLICY)
        assertTrue(RepositoryUrls.PRIVACY_POLICY.startsWith(RepositoryUrls.GITHUB + "/"), "under the repository")
    }

    @Test
    fun `both addresses pass the filter and stay on GitHub`() {
        for (url in listOf(RepositoryUrls.GITHUB, RepositoryUrls.PRIVACY_POLICY)) {
            val uri = assertNotNull(externalLinkUri(url), url)
            assertEquals("https", uri.scheme, url)
            assertEquals("github.com", uri.host, url)
            assertNull(uri.userInfo, url)
            assertNull(uri.query, url)
            assertNull(uri.fragment, url)
        }
    }

    // ── Scheme filter ────────────────────────────────────────────────────────

    @Test
    fun `http and https addresses are accepted, whatever the case of the scheme`() {
        assertEquals("https://example.org/a", externalLinkUri("https://example.org/a")?.toString())
        assertEquals("http://example.org/a", externalLinkUri("http://example.org/a")?.toString())
        assertNotNull(externalLinkUri("HTTPS://example.org/a"))
    }

    @Test
    fun `any other scheme is refused`() {
        val refused = listOf(
            "file:///C:/Windows/System32/calc.exe",
            "file://server/share/run.bat",
            "javascript:alert(1)",
            "shell:startup",
            "ms-settings:privacy",
            "mailto:someone@example.org",
            "ftp://example.org/a",
            "data:text/html,hello",
            "jar:https://example.org/a.jar!/x",
        )
        for (url in refused) assertNull(externalLinkUri(url), url)
    }

    @Test
    fun `an address without a scheme, empty or unreadable is refused`() {
        for (url in listOf("", "github.com/Hilen-Techtical/NextSH", "//github.com/x", "C:\\Windows\\notepad.exe", "https://exa mple.org", "ht tp://x")) {
            assertNull(externalLinkUri(url), url)
        }
    }

    // ── Texts ────────────────────────────────────────────────────────────────

    @Test
    fun `the texts of the about section exist in French and in English`() {
        assertEquals("À propos", french["settings_section_about"])
        assertEquals("About", english["settings_section_about"])
        assertEquals("Version", french["settings_label_version"])
        assertEquals("Version", english["settings_label_version"])
        assertEquals("Politique de confidentialité", french["settings_label_privacy_policy"])
        assertEquals("Privacy policy", english["settings_label_privacy_policy"])
    }

    @Test
    fun `the confirmation dialog names the privacy policy in both languages`() {
        val fr = french.getValue("open_link_what_privacy_policy")
        val en = english.getValue("open_link_what_privacy_policy")

        assertEquals("la politique de confidentialité de NextSH", fr)
        assertEquals("the NextSH privacy policy", en)
        assertNotEquals(french.getValue("open_link_what_repository"), fr, "not the sentence of the repository")
        // What the user reads once the sentence of the dialog is filled in.
        assertEquals(
            "Ceci va ouvrir la politique de confidentialité de NextSH dans votre navigateur :",
            french.getValue("open_link_body").replace("%1\$s", fr),
        )
        assertEquals("This will open the NextSH privacy policy in your browser:", english.getValue("open_link_body").replace("%1\$s", en))
    }

    // ── Settings screen ──────────────────────────────────────────────────────

    @Test
    fun `the about section shows the version and a button for the privacy policy`() {
        val about = settings.substring(settings.indexOf("fun AboutSection()"), settings.indexOf("when (columns)"))

        assertTrue(about.contains("stringResource(Res.string.settings_section_about)"), "titled from the resources")
        assertTrue(about.contains("VersionText(version = DesktopBuildInfo.VERSION"), "the version of the build")
        assertTrue(about.contains("label = stringResource(Res.string.settings_label_privacy_policy)"), "the button is named")
        assertTrue(about.contains("onClick = { showPrivacyLinkDialog = true }"), "and it only opens the confirmation")
        assertFalse(about.contains("openExternalLink"), "nothing is opened without the confirmation")
    }

    @Test
    fun `the about section is on the screen at every width`() {
        val layout = settings.substring(settings.indexOf("when (columns)"), settings.indexOf("if (showPrivacyLinkDialog)"))

        // One call per layout: 3 columns, 2 columns, 1 column.
        assertEquals(3, Regex("AboutSection\\(\\)").findAll(layout).count())
    }

    @Test
    fun `the privacy policy is only opened from the confirm button of the dialog`() {
        assertEquals(1, Regex("openExternalLink\\(").findAll(settings).count(), "one way out to the browser")

        val dialog = settings.substring(settings.indexOf("if (showPrivacyLinkDialog)"))
        val confirm = dialog.substring(dialog.indexOf("onConfirm"), dialog.indexOf("onDismiss"))
        assertTrue(dialog.contains("OpenLinkConfirmDialog("), "the same dialog as the repository")
        assertTrue(dialog.contains("url = RepositoryUrls.PRIVACY_POLICY"), "the address shown")
        assertTrue(confirm.contains("openExternalLink(RepositoryUrls.PRIVACY_POLICY)"), "is the address opened")
        assertTrue(dialog.contains("what = stringResource(Res.string.open_link_what_privacy_policy)"), "and it is named")
        assertTrue(dialog.contains("onDismiss = { showPrivacyLinkDialog = false }"), "Cancel opens nothing")
    }

    @Test
    fun `no screen holds an address of its own nor reaches the browser by itself`() {
        assertFalse(settings.contains("https://") || settings.contains("http://"), "the addresses live in RepositoryUrls")
        for (path in listOf("settings/SettingsScreen.kt", "App.kt")) {
            assertFalse(source(path).contains("Desktop.getDesktop()"), "$path opens a link without the scheme filter")
        }
    }
}
