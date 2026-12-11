package io.github.pavelya.dots.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * The notices in a store build (A-61). CI's release-build job takes the oss-licenses plugin's two
 * files out of the release bundle and points RELEASE_NOTICES at them (app/build.gradle.kts passes it
 * on as dots.releaseNotices); without it, as in every other test run, these tests are skipped.
 */
class ReleaseNoticesTest {
    private val folder = System.getProperty("dots.releaseNotices")?.let(::File)
    private val assets = File("src/main/assets")

    private fun notices(): List<Notices.Notice> {
        assumeTrue("No release notices to check (RELEASE_NOTICES is unset)", folder != null)
        val dir = folder!!
        val metadata = dir.resolve("third_party_license_metadata")
        val texts = dir.resolve("third_party_licenses")
        assertTrue("$metadata and $texts: the release bundle's notices", metadata.isFile && texts.isFile)
        return Notices.parse(metadata.readText(), texts.readBytes())
    }

    @Test
    fun `the store build carries a list of notices`() {
        val names = notices().map { it.name }
        assertTrue("The release bundle's notices list is empty", names.isNotEmpty())
        assertTrue("The release bundle carries a debug build's placeholder", Notices.DEBUG_ENTRY !in names)
    }

    @Test
    fun `the notices R-12 found missing are there`() {
        val names = notices().map { it.name }.toSet()
        // Protocol Buffers: inside Play services and DataStore. Checker Framework: in Guava and Play services.
        for (name in listOf("Protocol Buffers", "Preferences External Protobuf", "Checker Qual", "Checker Framework Annotations")) {
            assertTrue("No notice named $name in the release bundle", name in names)
        }
    }

    @Test
    fun `every notice that is only an address points to a licence the page prints, or has its own text in the app`() {
        val unknown = notices().filter { Notices.isAddress(it.text) && Notices.shown(it) is Notices.Shown.Text }
            .map { "${it.name}: ${it.text.trim()}" }
        assertEquals("Add the address to Credits.licenceAddresses, or the notice to Credits.noticeTexts", emptyList<String>(), unknown)
    }

    @Test
    fun `every MIT, BSD and zlib notice shows with its copyright line`() {
        val bare = notices().filter { notice ->
            val text = NoticeChecks.shownText(notice, assets) ?: return@filter false
            NoticeChecks.needsCopyrightLine(text) && !NoticeChecks.hasCopyrightLine(text)
        }.map { it.name }
        assertEquals("Notices without their copyright line: give them a text in Credits.noticeTexts", emptyList<String>(), bare)
    }
}
