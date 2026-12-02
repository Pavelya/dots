package dots.cli

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * The terms of service (site/terms/index.html, R-09) and the privacy policy link to each other,
 * and the terms page loads nothing from elsewhere, like the policy. docs/release.md, "Terms".
 */
class TermsPageTest {
    @Test
    fun `the terms and the privacy policy link to each other`() {
        val root = AssetRegister.repositoryRoot()
        val terms = File(root, TERMS).readText()
        val policy = File(root, POLICY).readText()
        assertTrue("""href="../privacy/"""" in terms, "$TERMS doesn't link to the privacy policy (../privacy/).")
        assertTrue("""href="../terms/"""" in policy, "$POLICY doesn't link to the terms (../terms/).")
    }

    @Test
    fun `the terms page loads no scripts, fonts or images`() {
        val terms = File(AssetRegister.repositoryRoot(), TERMS).readText()
        val loads = Regex("""<(script|img|link|iframe)\b""", RegexOption.IGNORE_CASE).findAll(terms).map { it.value }.toList()
        assertTrue(loads.isEmpty(), "$TERMS loads something from elsewhere: $loads")
    }

    private companion object {
        const val TERMS = "site/terms/index.html"
        const val POLICY = "site/privacy/index.html"
    }
}
