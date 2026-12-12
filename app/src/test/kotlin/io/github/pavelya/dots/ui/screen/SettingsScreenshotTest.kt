package io.github.pavelya.dots.ui.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.pavelya.dots.data.AppSettings
import io.github.pavelya.dots.data.Credits
import io.github.pavelya.dots.data.Notices
import java.io.File
import io.github.pavelya.dots.ui.theme.DotsTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Settings and its pages (the wireframes' frames "Settings" and "Settings details"), shown next to
 * their frames in the PR. Reference images in app/src/test/screenshots; they are recorded in CI
 * (CLAUDE.md, "Recording screenshots").
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class SettingsScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** Draws [content] as the phone would: 24 dp of status bar at the top, 12 dp of gesture bar at the bottom. */
    private fun show(dark: Boolean = false, content: @Composable () -> Unit) {
        compose.setContent {
            DotsTheme(dark = dark) {
                Surface { Box(Modifier.fillMaxSize().padding(top = 24.dp, bottom = 12.dp)) { content() } }
            }
        }
    }

    private fun capture(name: String) = compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")

    private fun showSettings(dark: Boolean = false) = show(dark) {
        SettingsScreen(AppSettings(), onChange = {}, version = "1.0", onPage = {}, onDeveloperMenu = {}, onReplayTutorial = {}, onFeedback = {}, onBack = {})
    }

    @Test
    fun settings() {
        showSettings()
        capture("settings_screen")
    }

    @Test
    fun `settings scrolled to the end`() {
        showSettings()
        compose.onNodeWithText("Version 1.0").performScrollTo()
        capture("settings_screen_end")
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun `settings on a small phone`() {
        showSettings()
        capture("settings_small_phone")
    }

    @Test
    fun `settings in dark mode`() {
        showSettings(dark = true)
        capture("settings_dark")
    }

    @Test
    fun credits() {
        show { SettingsDetailsScreen(SettingsPage.CREDITS, onPage = {}, onBack = {}) }
        capture("settings_credits")
    }

    @Test
    fun licences() {
        show { SettingsDetailsScreen(SettingsPage.LICENCES, onPage = {}, onBack = {}, notices = SAMPLE_NOTICES) }
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasText("Apache License Version 2.0", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        capture("settings_licences")
    }

    /** The Licences page scrolled to the last library row, below the first screen. */
    @Test
    fun `licences, the end of the library list`() {
        show { SettingsDetailsScreen(SettingsPage.LICENCES, onPage = {}, onBack = {}, notices = SAMPLE_NOTICES) }
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(hasText("Apache License Version 2.0", substring = true)).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText(Credits.libraries.last().name).performScrollTo()
        capture("settings_licences_libraries")
    }

    @Test
    fun `licences scrolled to the end`() {
        show { SettingsDetailsScreen(SettingsPage.LICENCES, onPage = {}, onBack = {}, notices = SAMPLE_NOTICES) }
        val playTerms = hasText("Redistributable Code", substring = true)
        compose.waitUntil(timeoutMillis = 5_000) { compose.onAllNodes(playTerms).fetchSemanticsNodes().isNotEmpty() }
        compose.onNode(playTerms).performScrollTo()
        capture("settings_licences_end")
    }

    /**
     * Scrolls the page so that the notice row [name] starts [top] dp from the top of the screen,
     * where the canvas frame draws it.
     */
    private fun scrollRowTo(name: String, top: Float) {
        val row = compose.onNodeWithText(name)
        row.performScrollTo()
        val now = row.fetchSemanticsNode().boundsInRoot.top
        compose.onNode(hasScrollAction()).performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, now - top * compose.density.density) }
        compose.waitForIdle()
    }

    /** The notices from the libraries under the licence texts (the canvas frame licences-notices, A-61). */
    @Test
    fun `licences, the notices from the libraries`() {
        show { SettingsDetailsScreen(SettingsPage.LICENCES, onPage = {}, onBack = {}, notices = SAMPLE_NOTICES) }
        compose.onNodeWithText("Notices from the libraries").performScrollTo()
        scrollRowTo("Activity", 320f)
        capture("settings_licences_notices")
    }

    /** A notice whose text is only the Apache License's address, opened (the frame licences-notice-apache). */
    @Test
    fun `licences, a notice under the Apache License open`() {
        show { SettingsDetailsScreen(SettingsPage.LICENCES, onPage = {}, onBack = {}, notices = SAMPLE_NOTICES) }
        compose.onNodeWithText("Activity").performScrollTo().performClick()
        compose.onNodeWithText("Under the Apache License 2.0, printed in full above.").assertExists()
        scrollRowTo("Activity", 320f)
        capture("settings_licences_notice_apache")
    }

    /** Protocol Buffers' BSD notice, opened, with its copyright line (the frame licences-notice-bsd). */
    @Test
    fun `licences, Protocol Buffers' notice open`() = protocolBuffersOpen(dark = false)

    @Test
    fun `licences, Protocol Buffers' notice open, dark`() = protocolBuffersOpen(dark = true)

    private fun protocolBuffersOpen(dark: Boolean) {
        show(dark) { SettingsDetailsScreen(SettingsPage.LICENCES, onPage = {}, onBack = {}, notices = SAMPLE_NOTICES) }
        compose.onNodeWithText("Protocol Buffers").performScrollTo().performClick()
        compose.onNodeWithText("Copyright 2008, Google Inc.", substring = true).assertExists()
        scrollRowTo("Protocol Buffers", 172f)
        capture(if (dark) "settings_licences_notice_bsd_dark" else "settings_licences_notice_bsd")
    }

    /** The wireframes' Settings details: Privacy (D-28): the privacy policy, and Show ad offers, on by default. */
    @Test
    fun privacy() {
        val changes = mutableListOf<Boolean>()
        var policy = 0
        show { SettingsDetailsScreen(SettingsPage.PRIVACY, onPage = {}, onBack = {}, onPrivacyPolicy = { policy++ }, onShowAdOffers = { changes += it }) }
        compose.onNodeWithText("Ad choices").assertDoesNotExist()
        compose.onNodeWithText("opens the browser").assertExists()
        compose.onNode(hasText("Show ad offers") and isToggleable()).assertIsOn()
        capture("settings_privacy")

        compose.onNodeWithText("Show ad offers").performClick()
        assertEquals(listOf(false), changes)
        compose.onNodeWithText("Privacy policy").performClick()
        assertEquals(1, policy)
    }

    /** Where the law gives the choice (the EU, the UK): Ad choices opens Google's form again. */
    @Test
    fun `privacy with Ad choices`() {
        var opened = 0
        show { SettingsDetailsScreen(SettingsPage.PRIVACY, onPage = {}, onBack = {}, adChoices = true, onAdChoices = { opened++ }, showAdOffers = false) }
        compose.onNode(hasText("Show ad offers") and isToggleable()).assertIsOff()
        capture("settings_privacy_ad_choices")

        compose.onNodeWithText("Ad choices").performClick()
        assertEquals(1, opened)
    }

    private companion object {
        const val APACHE = "http://www.apache.org/licenses/LICENSE-2.0.txt"
        const val ANDROID_SDK = "https://developer.android.com/studio/terms.html"

        /** Protocol Buffers' notice as Play services carries it, from the app's own copy. */
        val PROTOBUF: String = File("src/main/assets/licences/protobuf-bsd-3.txt").readText()
            .substringAfter("Protocol Buffers\n\n").replace("Copyright 2008 Google Inc.  All rights reserved.", "Copyright 2008, Google Inc.\nAll rights reserved.")

        /** A fixed part of a store build's notices: the names the canvas frames show (A-61). */
        val SAMPLE_NOTICES: List<Notices.Notice> = listOf(
            "Activity", "Activity Compose", "Activity Kotlin Extensions", "Android App Startup Runtime", "Android Arch-Common",
            "Android Arch-Runtime", "Android Graphics Path", "Android Resources Library",
        ).map { Notices.Notice(it, APACHE) } + listOf(
            Notices.Notice("Android SDK Extras", ANDROID_SDK),
            Notices.Notice("Android SDK Platforms", ANDROID_SDK),
            Notices.Notice("Preferences External Protobuf", "https://opensource.org/licenses/BSD-3-Clause"),
            Notices.Notice("Privacy Sandbox for Ad Services", APACHE),
            Notices.Notice("Profile Installer", APACHE),
            Notices.Notice("Protobuf Nano", PROTOBUF),
            Notices.Notice("Protocol Buffers", PROTOBUF),
            Notices.Notice("Protocol Buffers for Go v2", "Copyright (c) 2018 The Go Authors. All rights reserved."),
        )
    }
}
