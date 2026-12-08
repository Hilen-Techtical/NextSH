// Copyright (c) 2026 Thibaud Maneval - Techtical (https://www.techtical.fr)
// SPDX-License-Identifier: MIT

package fr.techtical.nextsh.ui.settings

import fr.techtical.nextsh.R
import fr.techtical.nextsh.core.RepositoryUrls
import fr.techtical.nextsh.testutil.FrenchTuForm
import fr.techtical.nextsh.testutil.StringResourceFile
import fr.techtical.nextsh.ui.SourceGuardSupport
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.net.URI

/**
 * The external links of the "About" section of the settings: the public repository and the privacy
 * policy. Google Play requires the link to the privacy policy inside the app itself, so the address,
 * its texts and the way the screen reaches it are pinned here.
 *
 * The screen cannot be run by a unit test (no `androidTest` source set): its wiring is read from the
 * source, like `SettingsScreenWipeGuardTest` does.
 */
class AboutLinkTest {

    private val french = StringResourceFile("values/strings.xml").strings
    private val english = StringResourceFile("values-en/strings.xml").strings

    private val screen = SourceGuardSupport.mainSource("ui/settings/SettingsScreen.kt")

    private val added = listOf("action_privacy_policy", "dialog_open_privacy_body")

    /** An em dash (U+2014) or an en dash (U+2013), by code point so that this file holds none. */
    private fun holdsDash(text: String) = text.any { it.code == 0x2014 || it.code == 0x2013 }

    @Test
    fun `the privacy policy is the PRIVACY file of the public repository, on main`() {
        assertEquals("https://github.com/Hilen-Techtical/NextSH/blob/main/PRIVACY.md", RepositoryUrls.PRIVACY_POLICY)
        assertTrue(RepositoryUrls.PRIVACY_POLICY.startsWith(RepositoryUrls.GITHUB + "/"), "under the repository")
    }

    @Test
    fun `every link is an https address of GitHub, with nothing but a path`() {
        for (link in AboutLink.entries) {
            val uri = URI(link.url)
            assertEquals("https", uri.scheme, link.name)
            assertEquals("github.com", uri.host, link.name)
            assertEquals(null, uri.userInfo, link.name)
            assertEquals(null, uri.query, link.name)
            assertEquals(null, uri.fragment, link.name)
        }
    }

    @Test
    fun `each link has its own address and its own sentence`() {
        assertEquals(RepositoryUrls.GITHUB, AboutLink.REPOSITORY.url)
        assertEquals(R.string.dialog_open_repo_body, AboutLink.REPOSITORY.bodyRes)
        assertEquals(RepositoryUrls.PRIVACY_POLICY, AboutLink.PRIVACY_POLICY.url)
        assertEquals(R.string.dialog_open_privacy_body, AboutLink.PRIVACY_POLICY.bodyRes)
        assertEquals(AboutLink.entries.size, AboutLink.entries.map { it.url }.toSet().size, "no two links share an address")
        assertEquals(AboutLink.entries.size, AboutLink.entries.map { it.bodyRes }.toSet().size, "nor a sentence")
    }

    @Test
    fun `the texts of the privacy policy exist in French and in English`() {
        assertEquals("Politique de confidentialité", french.getValue("action_privacy_policy"))
        assertEquals("Privacy policy", english.getValue("action_privacy_policy"))
        assertEquals(
            "Ceci va ouvrir la politique de confidentialité de NextSH dans votre navigateur :",
            french.getValue("dialog_open_privacy_body"),
        )
        assertEquals("This will open the NextSH privacy policy in your browser:", english.getValue("dialog_open_privacy_body"))
    }

    @Test
    fun `the texts are translated, hold no dash, and address the user as vous`() {
        for (name in added) {
            val fr = french.getValue(name)
            val en = english.getValue(name)
            assertNotEquals(fr, en, "$name is not translated")
            assertFalse(holdsDash(fr) || holdsDash(en), "$name holds a dash")
            assertFalse(FrenchTuForm.find(fr) != null, "$name uses the tu form: $fr")
            assertFalse(Regex("""(?<!\\)'""").containsMatchIn(fr + en), "$name has an unescaped apostrophe")
        }
    }

    @Test
    fun `the about section has a button of its own for the privacy policy`() {
        assertEquals(
            1,
            Regex(Regex.escape("onClick = { aboutLink = AboutLink.PRIVACY_POLICY }")).findAll(screen).count(),
            "one button asks for the privacy policy",
        )
        assertTrue(screen.contains("label = stringResource(R.string.action_privacy_policy)"), "named from the resources")
        // The rest of the card still opens the repository.
        assertTrue(screen.contains("Modifier.clickable { aboutLink = AboutLink.REPOSITORY }"), "the card opens the repository")
    }

    @Test
    fun `a link is only opened from the confirmation dialog, which shows its address`() {
        val dialog = screen.substring(screen.indexOf("aboutLink?.let { link ->"))

        assertEquals(1, Regex(Regex.escape("Intent.ACTION_VIEW")).findAll(screen).count(), "one way out to the browser")
        assertTrue(dialog.contains("Intent(Intent.ACTION_VIEW, Uri.parse(link.url))"), "and it is the confirm button of the dialog")
        assertTrue(
            dialog.indexOf("Intent.ACTION_VIEW") in dialog.indexOf("confirmButton")..dialog.indexOf("dismissButton"),
            "inside the confirm button",
        )
        assertTrue(dialog.contains("text = stringResource(link.bodyRes)"), "the dialog says what the address is")
        assertTrue(dialog.contains("text = link.url"), "and shows it before it is opened")
        assertTrue(dialog.contains("TextButton(onClick = { aboutLink = null })"), "Cancel opens nothing")
    }

    @Test
    fun `the screen holds no address of its own`() {
        assertFalse(screen.contains("https://") || screen.contains("http://"), "the addresses live in RepositoryUrls")
    }

    @Test
    fun `the link waiting for a confirmation survives a rotation`() {
        assertTrue(screen.contains("var aboutLink by rememberSaveable { mutableStateOf<AboutLink?>(null) }"))
    }
}
