package dots.cli

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * The home page (site/index.html, R-10), the website in Pinfold's Google Play listing, links to
 * the Play listing, the privacy policy and the terms, and loads nothing from elsewhere: its icon
 * is a file next to it. docs/release.md, "What is set up" > GitHub.
 */
class HomePageTest {
    @Test
    fun `the home page links to the Play listing, the privacy policy and the terms`() {
        val root = AssetRegister.repositoryRoot()
        val home = File(root, HOME).readText()
        for (link in listOf(PLAY, "privacy/", "terms/")) {
            assertTrue("""href="$link"""" in home, "$HOME doesn't link to $link.")
        }
        for (page in listOf("site/privacy/index.html", "site/terms/index.html")) {
            assertTrue(File(root, page).isFile, "$HOME links to $page, which is missing.")
        }
    }

    @Test
    fun `the home page loads only files next to it`() {
        val root = AssetRegister.repositoryRoot()
        val home = File(root, HOME).readText()
        assertTrue(Regex("""<(script|iframe)\b""", RegexOption.IGNORE_CASE).find(home) == null, "$HOME has a script or a frame.")
        val loads = Regex("""<(img|link)\b[^>]*\b(src|href)="([^"]*)"""", RegexOption.IGNORE_CASE).findAll(home).map { it.groupValues[3] }.toList()
        for (load in loads) {
            assertTrue(!load.contains(':') && !load.startsWith("/"), "$HOME loads $load from elsewhere.")
            assertTrue(File(root, "site/$load").isFile, "$HOME loads $load, which is not in site/.")
        }
    }

    private companion object {
        const val HOME = "site/index.html"
        const val PLAY = "https://play.google.com/store/apps/details?id=io.github.pavelya.pinfold"
    }
}
