package io.github.pavelya.dots.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.pavelya.dots.R
import io.github.pavelya.dots.ui.motion.FirstStart
import io.github.pavelya.dots.ui.theme.DotsTheme
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The title page of the first start (D-54, A-67), at the moments of its canvas frames
 * (docs/design/canvas/README.md, "The first start"). Reference images in app/src/test/screenshots;
 * they are recorded in CI (CLAUDE.md, "Recording screenshots").
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class TitleScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val bars = WindowInsets(top = 24.dp, bottom = 12.dp)

    /** Draws [content] between the system bars, with paper under them, as the app does. */
    private fun show(dark: Boolean = false, content: @Composable () -> Unit) = compose.setContent {
        DotsTheme(dark = dark) {
            Box(Modifier.fillMaxSize().background(colorResource(R.color.paper)).padding(top = 24.dp, bottom = 12.dp)) { content() }
        }
    }

    private fun title(at: Float, name: String, dark: Boolean = false) {
        show(dark) { TitlePicture(time = { at }, outside = bars) }
        compose.onRoot().captureRoboImage("src/test/screenshots/$name${if (dark) "_dark" else ""}.png")
    }

    /** 100 ms: the icon fades over the squares, the name grows (motion.md's strip). */
    @Test
    fun leaving() = title(at = 100f, name = "first_leaving")

    /** 1100 ms: the last dot is missing. */
    @Test
    fun closing() = title(at = 1_100f, name = "first_closing")

    @Test
    @Config(qualifiers = "+night")
    fun closingDark() = title(at = 1_100f, name = "first_closing", dark = true)

    @Test
    fun finished() = title(at = FirstStart.SITS, name = "first_title")

    @Test
    @Config(qualifiers = "+night")
    fun finishedDark() = title(at = FirstStart.SITS, name = "first_title", dark = true)

    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun smallPhone() = title(at = FirstStart.SITS, name = "first_title_small")

    @Test
    @Config(qualifiers = "w320dp-h568dp-night-xhdpi")
    fun smallPhoneDark() = title(at = FirstStart.SITS, name = "first_title_small", dark = true)

    @Test
    @Config(qualifiers = "w800dp-h360dp-xhdpi")
    fun sideways() = title(at = FirstStart.SITS, name = "first_title_wide")

    @Test
    @Config(qualifiers = "w800dp-h360dp-night-xhdpi")
    fun sidewaysDark() = title(at = FirstStart.SITS, name = "first_title_wide", dark = true)

    /** The loading screen's last frame and the title page's first, drawn in one place one after the other. */
    @Test
    fun startsAsTheLoadingScreenEnds() {
        val loading = mutableStateOf(true)
        compose.mainClock.autoAdvance = false
        show {
            if (loading.value) {
                LoadingPicture(tip = null, ring = { 1f }, lastDot = { 1f }, words = { 1f }, outside = bars)
            } else {
                TitlePicture(time = { 0f }, outside = bars)
            }
        }
        compose.mainClock.advanceTimeByFrame()
        val last = compose.onRoot().captureToImage().toPixelMap().buffer
        compose.runOnUiThread {
            loading.value = false
            Snapshot.sendApplyNotifications()
        }
        repeat(2) { compose.mainClock.advanceTimeByFrame() }
        compose.onNodeWithText("before they ring yours.").assertExists()
        assertArrayEquals(last, compose.onRoot().captureToImage().toPixelMap().buffer)
    }

    /** With the phone's largest text the words fit the page, and the line is no smaller than in normal text. */
    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun largeTextFits() {
        show {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                TitlePicture(time = { FirstStart.SITS }, outside = bars)
            }
        }
        for (words in listOf("Pinfold", "Ring their dots", "before they ring yours.")) {
            val box = compose.onNodeWithText(words).getBoundsInRoot()
            assertTrue("$words: from ${box.left} to ${box.right}", box.left >= 0.dp && box.right <= 320.dp)
            assertTrue("$words: from ${box.top} to ${box.bottom}", box.top >= 24.dp && box.bottom <= 556.dp)
            assertTrue("$words: ${box.bottom - box.top} tall", box.bottom - box.top >= 34.dp)
        }
    }

    /** The second row starts once the first is written. */
    @Test
    fun theLineIsWrittenRowByRow() {
        val rows = listOf("abc", "defghi")
        assertEquals(listOf(0f, 0f), rows.indices.map { rowWritten(rows, it, 0f) })
        assertEquals(listOf(1f, 0f), rows.indices.map { rowWritten(rows, it, 1f / 3) })
        assertEquals(listOf(1f, 0.5f), rows.indices.map { rowWritten(rows, it, 2f / 3) })
        assertEquals(listOf(1f, 1f), rows.indices.map { rowWritten(rows, it, 1f) })
    }
}
