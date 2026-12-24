package io.github.pavelya.dots.age

import android.app.Activity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import dots.campaign.Campaign
import io.github.pavelya.dots.DotsApplication
import io.github.pavelya.dots.MainActivity
import io.github.pavelya.dots.ReviewPrompt
import io.github.pavelya.dots.ads.Ads
import io.github.pavelya.dots.ads.AdsState
import io.github.pavelya.dots.ads.ConsentWait
import io.github.pavelya.dots.ads.RestrictedProcessing
import io.github.pavelya.dots.analytics.Analytics
import io.github.pavelya.dots.analytics.AnalyticsEvent
import io.github.pavelya.dots.analytics.Events
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.util.concurrent.CopyOnWriteArrayList

/**
 * The game opens with each answer Google Play can give about the player's age (decision 0044):
 * whether the ads start and ad offers appear, whether ads are non-personalised, and whether
 * Analytics collects. Crash reports are not part of it: they never change.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
class AgeAtStartTest(private val case: Case) {
    /** Google Play's made-up answer, and the rule decision 0044 gives it. */
    class Case(val fake: FakeAge, val rule: AgeRule) {
        override fun toString() = fake.name
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun cases(): List<Array<Any>> = listOf(
            Case(FakeAge.NOT_IN_A_STATE, AgeRule.NO_LIMIT),
            Case(FakeAge.AGE_0_12, AgeRule.CHILD),
            Case(FakeAge.AGE_13_15, AgeRule.TEEN),
            Case(FakeAge.AGE_16_17, AgeRule.TEEN),
            Case(FakeAge.AGE_18_UP, AgeRule.NO_LIMIT),
            Case(FakeAge.NOT_VERIFIED, AgeRule.TEEN),
            Case(FakeAge.ERROR_IN_A_STATE, AgeRule.TEEN),
            Case(FakeAge.NO_GOOGLE_PLAY, AgeRule.NO_LIMIT),
        ).map { arrayOf<Any>(it) }
    }

    /** Google's ads with an ad always ready, where Google's consent form answers at once. */
    private class ReadyAds : Ads {
        override val state: StateFlow<AdsState> = MutableStateFlow(AdsState(allowed = true, ready = true))

        @Volatile
        var starts = 0

        override fun start(activity: Activity, wait: ConsentWait, answered: () -> Unit) {
            starts++
            answered()
            wait.over(stands = true)
        }

        override fun load() = Unit

        override fun show(activity: Activity, shown: () -> Unit, earned: () -> Unit, closed: () -> Unit) = closed()

        override fun choices(activity: Activity) = Unit

        override fun forgetConsent() = Unit
    }

    private val app get() = RuntimeEnvironment.getApplication() as DotsApplication
    private val ads = ReadyAds()
    private val events = CopyOnWriteArrayList<AnalyticsEvent>()
    private val collection = CopyOnWriteArrayList<Boolean>()

    /** Before the game opens: the ads, Google Play's answer and Analytics, all made up. */
    private val setUp = object : ExternalResource() {
        override fun before() {
            app.reviews = ReviewPrompt { }
            app.ads = ads
            app.ageSignals = { case.fake.manager() }
            app.analytics = Analytics { events += it }
            app.analyticsCollection = { on -> collection += on }
        }
    }

    private val compose = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(setUp).around(compose)

    @Test
    fun `the game opens with Google Play's answer applied to the ads and Analytics`() {
        // Google Play's answer comes through the main thread's queue, which waitForIdle runs.
        waitWhile { app.age.value == AgeRule.ASKING }
        assertEquals("the rule", case.rule, app.age.value)

        // MainActivity reads the settings before it starts the ads. Where the rule allows ads, wait
        // for the start; where it doesn't, give it the same time to go wrong.
        waitWhile { ads.starts == 0 }
        assertEquals("the ads start (the consent form, the Mobile Ads SDK)", if (case.rule.ads) 1 else 0, ads.starts)

        val offers = app.offers
        compose.waitUntil(timeoutMillis = 5_000) { offers.inputs.value.let { it.record != null && it.on != null } }
        assertEquals("ad offers appear", case.rule.ads, offers.canOffer())

        assertEquals("only non-personalised ads", case.rule == AgeRule.TEEN, RestrictedProcessing.isOn(app))

        assertEquals("Analytics is turned on or off, once", listOf(case.rule.analytics), collection.toList())
        app.analytics.log(Events.levelStart(Campaign.level(2, 1)))
        assertEquals("Analytics gets the game's events", case.rule.analytics, events.isNotEmpty())
    }

    /** Lets the app run while [busy] holds, for at most 3 seconds. */
    private fun waitWhile(busy: () -> Boolean) {
        repeat(30) {
            if (busy()) {
                Thread.sleep(100)
                compose.waitForIdle()
            }
        }
    }
}
