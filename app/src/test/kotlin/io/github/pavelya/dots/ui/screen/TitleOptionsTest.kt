package io.github.pavelya.dots.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.takahirom.roborazzi.captureRoboImage
import dots.campaign.Campaign
import dots.campaign.Progress
import io.github.pavelya.dots.ui.theme.DotsTheme
import io.github.pavelya.dots.ui.theme.Palette
import io.github.pavelya.dots.ui.theme.ThemeCase
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Temporary (A-63): today's title card beside the options for it, in every theme. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TitleOptionsTest(private val case: ThemeCase) {
    @get:Rule
    val compose = createComposeRule()

    private fun capture(name: String) = compose.onRoot().captureRoboImage("src/test/screenshots/${case.name(name)}.png")

    @Composable
    private fun Option(title: TextStyle) {
        val style = Palette.current
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.rotate(-1f).fillMaxWidth().background(style.card).padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Text("YOUR TITLE", style = NoteText.small.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.7.sp), color = style.graphite)
            Text("Novice", style = title, color = style.red)
            Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(style.bluePale))
            Text("10 more stars to Apprentice", style = NoteText.label, color = style.pencil)
        }
    }

    private fun options(dark: Boolean) {
        compose.setContent {
            DotsTheme(case.theme, dark) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth().background(Palette.current.paper).padding(16.dp),
                ) {
                    Box(Modifier.width(280.dp)) { TitleCard(0) }
                    Box(Modifier.width(280.dp)) { Option(NoteText.title.copy(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold)) }
                    Box(Modifier.width(280.dp)) { Option(NoteText.display.copy(fontSize = 44.sp, lineHeight = 44.sp, letterSpacing = 2.sp)) }
                }
            }
        }
    }

    @Test
    @Config(qualifiers = "w904dp-h170dp-xhdpi")
    fun light() {
        options(dark = false)
        capture("tmp_title_options")
    }

    @Test
    @Config(qualifiers = "w904dp-h170dp-xhdpi")
    fun dark() {
        options(dark = true)
        capture("tmp_title_options_dark")
    }

    private fun map(dark: Boolean) = compose.setContent {
        DotsTheme(case.theme, dark) {
            MapScreen(Campaign.map(Progress.NONE), MapActions(onDaily = {}, onLevel = {}, onChest = {}, onPlay = {}, onRules = {}, onStats = {}, onShop = {}, onSettings = {}))
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun mapLight() {
        map(dark = false)
        capture("tmp_map_title")
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun mapDark() {
        map(dark = true)
        capture("tmp_map_title_dark")
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun themes() = ThemeCase.parameters()
    }
}
