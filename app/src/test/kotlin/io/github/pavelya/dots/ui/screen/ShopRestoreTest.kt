package io.github.pavelya.dots.ui.screen

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.android.billingclient.api.BillingClient.BillingResponseCode
import io.github.pavelya.dots.shop.FakePlay
import io.github.pavelya.dots.shop.Memory
import io.github.pavelya.dots.shop.Owned
import io.github.pavelya.dots.shop.PlayStore
import io.github.pavelya.dots.shop.paid
import io.github.pavelya.dots.shop.pending
import io.github.pavelya.dots.ui.theme.DotsTheme
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Restore purchases (flows.md, Shop): the Shop with the real [PlayStore] over a fake Google Play
 * ([FakePlay]). Tapping it always ends in one of three lines: the items restored, nothing to
 * restore, or Google Play couldn't be reached. Each is read by TalkBack and gone after a few seconds.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h900dp")
class ShopRestoreTest {
    @get:Rule
    val compose = createComposeRule()

    private val play = FakePlay()

    private val restore = "Restore purchases"
    private val checking = "Checking…"
    private val nothing = "No purchases to restore on this Google account"
    private val noAnswer = "Couldn’t reach Google Play. Try again when you’re online."

    /** The Shop's Themes tab over [store], with no stars and nothing earned; the clock moves only when the test says. */
    private fun shop(store: PlayStore) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val state by store.state.collectAsState()
            DotsTheme(dark = false) {
                ShopScreen(ShopView(state, Owned(emptySet(), state.bought), stars = 0), ShopTab.THEMES, onTab = {}, onItem = {}, onRestore = store::restore, onBack = {})
            }
        }
        settle()
    }

    private fun store() = PlayStore(play, Memory(), CoroutineScope(Dispatchers.Unconfined))

    /** Lets state written outside the composition reach the screen: the clock doesn't run the looper that would send it. */
    private fun settle() {
        repeat(4) {
            compose.runOnUiThread { Snapshot.sendApplyNotifications() }
            compose.mainClock.advanceTimeByFrame()
        }
    }

    private fun tapRestore() {
        compose.onNodeWithText(restore).performClick()
        settle()
    }

    private fun assertReadByTalkBack(text: String) {
        compose.onNodeWithText(text).assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    @Test
    fun `while Google Play answers the link reads Checking and can't be tapped, then the items restored are named and owned`() {
        val answer = CompletableDeferred<Unit>()
        play.hold = answer
        play.purchases = listOf(paid("star_chart"), paid("neon_arcade"), pending("lasso"))
        shop(store())
        compose.onAllNodesWithText("Owned").assertCountEquals(0)

        tapRestore()
        compose.onNodeWithText(checking).assertIsNotEnabled()
        compose.onNodeWithText(restore).assertDoesNotExist()
        compose.onNodeWithText(checking).performClick()
        settle()
        assertEquals("tapped once", 1, play.connects)

        compose.runOnUiThread { answer.complete(Unit) }
        settle()
        compose.onNodeWithText("Restored: Star chart, Neon arcade").assertExists()
        assertReadByTalkBack("Restored: Star chart, Neon arcade")
        compose.onAllNodesWithText("Owned").assertCountEquals(2)
        compose.onNodeWithText(restore).assertIsEnabled()
    }

    @Test
    fun `with nothing on the account, it says there is nothing to restore`() {
        play.purchases = listOf(pending("lasso"))
        shop(store())
        tapRestore()
        compose.onNodeWithText(nothing).assertExists()
        assertReadByTalkBack(nothing)
        compose.onNodeWithText(restore).assertIsEnabled()
    }

    @Test
    fun `offline, it says Google Play couldn't be reached`() {
        play.setup = BillingResponseCode.SERVICE_UNAVAILABLE
        play.purchases = listOf(paid("star_chart"))
        shop(store())
        tapRestore()
        compose.onNodeWithText(noAnswer).assertExists()
        assertReadByTalkBack(noAnswer)
        compose.onAllNodesWithText("Owned").assertCountEquals(0)
    }

    @Test
    fun `a Google Play that never answers ends as couldn't be reached`() {
        play.hold = CompletableDeferred()
        shop(store())
        tapRestore()
        compose.mainClock.advanceTimeBy(PlayStore.RESTORE_WAIT.inWholeMilliseconds - 1_000)
        settle()
        compose.onNodeWithText(checking).assertExists()
        compose.mainClock.advanceTimeBy(2_000)
        settle()
        compose.onNodeWithText(noAnswer).assertExists()
        compose.onNodeWithText(restore).assertIsEnabled()
    }

    @Test
    fun `the line is gone after a few seconds, and a second tap asks again`() {
        shop(store())
        tapRestore()
        compose.onNodeWithText(nothing).assertExists()
        compose.mainClock.advanceTimeBy(RESTORE_LINE_MILLIS - 1_000)
        settle()
        compose.onNodeWithText(nothing).assertExists()
        compose.mainClock.advanceTimeBy(1_500)
        settle()
        compose.onNodeWithText(nothing).assertDoesNotExist()

        play.purchases = listOf(paid("lasso"))
        tapRestore()
        compose.onNodeWithText("Restored: Lasso").assertExists()
        assertEquals(2, play.connects)
    }
}
