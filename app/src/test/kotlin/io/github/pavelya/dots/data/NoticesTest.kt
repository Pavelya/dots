package io.github.pavelya.dots.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Reading the oss-licenses plugin's two files, and what the Licences page shows for each notice (A-61). */
class NoticesTest {
    /** The plugin's two files for [notices], as it writes them: the texts one after the other, a line each in the list. */
    private fun files(vararg notices: Pair<String, String>): Pair<String, ByteArray> {
        val texts = StringBuilder()
        val metadata = StringBuilder()
        var start = 0
        for ((name, text) in notices) {
            val bytes = text.toByteArray(Charsets.UTF_8).size
            metadata.append("$start:$bytes $name\n")
            texts.append(text).append('\n')
            start += bytes + 1
        }
        return metadata.toString() to texts.toString().toByteArray(Charsets.UTF_8)
    }

    @Test
    fun `the list's offsets count bytes, so a text after a letter outside ASCII still reads whole`() {
        val (metadata, texts) = files("ICU4C" to "Copyright © 1991-2016 Unicode, Inc.", "zlib" to "(C) 1995-2017 Jean-loup Gailly")
        val notices = Notices.parse(metadata, texts)
        assertEquals(listOf("Copyright © 1991-2016 Unicode, Inc.", "(C) 1995-2017 Jean-loup Gailly"), notices.map { it.text })
    }

    @Test
    fun `notices come A to Z whatever the case, and a notice listed twice shows once`() {
        val (metadata, texts) = files("zlib" to "z", "Activity" to "a", "kotlinx_atomicfu" to "k", "Kotlin" to "K", "Activity" to "a")
        assertEquals(listOf("Activity", "Kotlin", "kotlinx_atomicfu", "zlib"), Notices.parse(metadata, texts).map { it.name })
    }

    @Test
    fun `a debug build's list is the plugin's one placeholder`() {
        val (metadata, texts) = files(Notices.DEBUG_ENTRY to "Licenses are only provided in build variants (e.g. release) where the Android Gradle Plugin generates an app dependency list.")
        assertEquals(listOf(Notices.DEBUG_ENTRY), Notices.parse(metadata, texts).map { it.name })
    }

    @Test
    fun `only a lone web address counts as an address`() {
        assertTrue(Notices.isAddress("http://www.apache.org/licenses/LICENSE-2.0.txt"))
        assertTrue(Notices.isAddress(" https://opensource.org/licenses/MIT\n"))
        assertFalse(Notices.isAddress("Apache License\nVersion 2.0, January 2004\nhttp://www.apache.org/licenses/"))
        assertFalse(Notices.isAddress("Copyright 2012 Square, Inc."))
    }

    @Test
    fun `a notice that is a printed licence's address points to it, and one the app replaces shows the app's copy`() {
        val apache = Notices.Notice("Activity", "http://www.apache.org/licenses/LICENSE-2.0.txt")
        assertEquals(Notices.Shown.Above(Credits.Licence.APACHE_2), Notices.shown(apache))
        val protobuf = Notices.Notice("Preferences External Protobuf", "https://opensource.org/licenses/BSD-3-Clause")
        assertEquals(Notices.Shown.Asset(Credits.Licence.BSD_3_PROTOBUF.file), Notices.shown(protobuf))
        val unknown = Notices.Notice("Something", "https://example.org/licence")
        assertEquals(Notices.Shown.Text("https://example.org/licence"), Notices.shown(unknown))
        val full = Notices.Notice("Tape", "Copyright 2012 Square, Inc.")
        assertEquals(Notices.Shown.Text("Copyright 2012 Square, Inc."), Notices.shown(full))
    }
}
