package io.github.pavelya.dots.data

import io.github.pavelya.dots.ui.screen.reflow
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Credits in Settings lists everything the app ships that someone else may own: every font,
 * sound and music file, and every library the app is built with, each with a licence whose full
 * text the app carries. Paths are from the app module, where Gradle runs the tests.
 */
class CreditsTest {
    private val main = File("src/main")

    /** Fonts, sounds and music in the app: every file in a `font` or `raw` resource folder, and every font or audio file in the assets. */
    private fun shippedAssets(): List<String> {
        val inResources = main.resolve("res").listFiles().orEmpty()
            .filter { it.isDirectory && (it.name.startsWith("font") || it.name.startsWith("raw")) }
            .flatMap { folder -> folder.walk().filter { it.isFile }.toList() }
        val inAssets = main.resolve("assets").walk()
            .filter { it.isFile && it.extension.lowercase() in FONT_AND_AUDIO }
            .toList()
        return (inResources + inAssets).map { it.relativeTo(main).invariantSeparatorsPath }.sorted()
    }

    @Test
    fun `every font, sound and music file the app ships is in the credits`() {
        val credited = (Credits.fonts + Credits.sounds).flatMap { it.files }.toSet()
        val missing = shippedAssets().filterNot { it in credited }
        assertEquals("Files with no entry in Credits.fonts or Credits.sounds", emptyList<String>(), missing)
    }

    @Test
    fun `every file the credits name is in the app`() {
        val gone = (Credits.fonts + Credits.sounds).flatMap { it.files }.filterNot { main.resolve(it).isFile }
        assertEquals("Credited files that are not in app/src/main", emptyList<String>(), gone)
    }

    @Test
    fun `every library the app is built with is in the credits`() {
        val credited = Credits.libraries.flatMap { it.modules }.toSet()
        val missing = shippedModules().filterNot { it in credited || it.substringBefore(':') in credited }
        assertEquals("Libraries with no entry in Credits.libraries", emptyList<String>(), missing)
    }

    @Test
    fun `no two libraries in the credits cover the same group`() {
        // Google Play In-App Review and Age Signals once both named com.google.android.play, so
        // dropping either row left the test passing, and its licence unlisted. A whole group may
        // appear in one row only, and then no other row may name a module in it.
        val modules = Credits.libraries.flatMap { it.modules }
        val shared = modules.filterNot { ':' in it }.distinct().mapNotNull { group ->
            val rows = Credits.libraries.filter { library -> library.modules.any { it.substringBefore(':') == group } }
            if (rows.size > 1) "$group: ${rows.joinToString { it.name }}" else null
        }
        assertEquals("Groups that more than one row of Credits.libraries covers", emptyList<String>(), shared)
        assertEquals("Modules named twice in Credits.libraries", modules.distinct(), modules)
    }

    @Test
    fun `the store build's own libraries are among those checked`() {
        // Firebase is added with releaseImplementation (decisions 0032, 0033) and once went
        // unchecked, because only `implementation` lines were read.
        val shipped = shippedModules()
        for (module in listOf("com.google.firebase:firebase-crashlytics", "com.google.firebase:firebase-analytics")) {
            assertTrue("$module is not among the libraries read from app/build.gradle.kts", module in shipped)
        }
        assertTrue("A platform(…) BOM was read as a library", shipped.none { it.endsWith("-bom") })
    }

    /**
     * The modules (`androidx.core:core`) of every library that ends up in an app build, from
     * app/build.gradle.kts: `implementation` and `runtimeOnly` lines, also each build type's own
     * (`releaseImplementation`, `debugImplementation`), but not the tests'. A `platform(…)` BOM
     * only picks versions, and a `constraints { }` block only raises the version of a library that
     * another one brings (androidx.fragment, Q-13); neither adds a library, so both are left out.
     */
    private fun shippedModules(): List<String> {
        val catalogue = catalogModules()
        val build = File("build.gradle.kts").readText().replace(Regex("""constraints\s*\{[^}]*\}"""), "")
        val dependencies = Regex("""^\s*(\w*?)(?:[iI]mplementation|[rR]untimeOnly)\(([^)\s]+)""", RegexOption.MULTILINE)
            .findAll(build)
            .filterNot { it.groupValues[1].startsWith("test") || it.groupValues[1].startsWith("androidTest") }
            .map { it.groupValues[2] }
            .filterNot { it.startsWith("platform(") || it.startsWith("project(") }
            .toList()
        assertTrue("No libraries found in app/build.gradle.kts", dependencies.isNotEmpty())
        return dependencies.map { dependency ->
            val alias = dependency.removePrefix("libs.")
            check(alias != dependency) { "$dependency: app/build.gradle.kts should name libraries from gradle/libs.versions.toml (libs.…)" }
            catalogue[alias] ?: error("libs.$alias is not in gradle/libs.versions.toml")
        }.distinct()
    }

    @Test
    fun `the app carries the full text of every licence it relies on`() {
        for (licence in Credits.licences) {
            val file = main.resolve("assets").resolve(licence.file)
            assertTrue("${licence.title}: no ${licence.file} in the assets", file.isFile && file.length() > 1_000)
        }
        val apache = main.resolve("assets").resolve(Credits.Licence.APACHE_2.file).readText()
        assertTrue(apache.contains("Apache License") && apache.contains("Version 2.0, January 2004"))
        val ofl = main.resolve("assets").resolve(Credits.Licence.OFL_1_1.file).readText()
        assertTrue(ofl.contains("SIL OPEN FONT LICENSE Version 1.1"))
        for (font in Credits.fonts) assertTrue("${font.name}'s copyright line", ofl.contains("The ${font.name} Project Authors"))
        val play = main.resolve("assets").resolve(Credits.Licence.PLAY_CORE_TERMS.file).readText()
        assertTrue(play.contains("Play Core Software Development Kit Terms of Service"))
        val sdk = main.resolve("assets").resolve(Credits.Licence.ANDROID_SDK.file).readText()
        assertTrue(sdk.contains("This is the Android Software Development Kit License Agreement"))
    }

    @Test
    fun `Protocol Buffers' licence carries its copyright line`() {
        val protobuf = main.resolve("assets").resolve(Credits.Licence.BSD_3_PROTOBUF.file).readText()
        assertTrue(protobuf.contains("Copyright 2008 Google Inc.") && protobuf.contains("Redistribution and use in source and binary forms"))
    }

    @Test
    fun `a notice that points to a licence above finds it printed there`() {
        val missing = Credits.licenceAddresses.values.distinct().filterNot { it in Credits.licences }
        assertEquals("Licences that notices point to but the Licences page doesn't print", emptyList<Credits.Licence>(), missing)
    }

    @Test
    fun `every notice text the app carries is in its assets, with its copyright line`() {
        for ((name, file) in Credits.noticeTexts) {
            val text = main.resolve("assets").resolve(file)
            assertTrue("$name: no $file in the assets", text.isFile)
            assertTrue("$name: $file has no copyright line", NoticeChecks.hasCopyrightLine(text.readText()))
        }
    }

    @Test
    fun `every licence title fits one line of a heading`() {
        // "SIL Open Font License 1.1" just fits one line of a heading; the Licences page cuts a longer
        // title ("Play Core Software Development Kit Terms of Service" lost its last four words).
        for (licence in Credits.Licence.entries) assertTrue(licence.title, licence.title.length <= 25)
    }

    @Test
    fun `a licence's lines join into paragraphs`() {
        val text = "   Apache License\n   Version 2.0\n\n   1. Definitions.\n\n      \"License\" shall mean\n      the terms.\n"
        assertEquals("Apache License Version 2.0\n\n1. Definitions.\n\n\"License\" shall mean the terms.", reflow(text))
    }

    /** The version catalogue's libraries: alias, as the build scripts write it (`compose.ui`), to module (`androidx.compose.ui:ui`). */
    private fun catalogModules(): Map<String, String> {
        val catalogue = File("../gradle/libs.versions.toml").readText()
        return Regex("""^([\w-]+)\s*=\s*\{\s*module\s*=\s*"([^"]+)"""", RegexOption.MULTILINE)
            .findAll(catalogue)
            .associate { it.groupValues[1].replace('-', '.') to it.groupValues[2] }
    }

    private companion object {
        val FONT_AND_AUDIO = setOf("ttf", "otf", "woff", "woff2", "mp3", "ogg", "wav", "flac", "m4a", "aac", "opus", "mid", "midi")
    }
}
