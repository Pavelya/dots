package io.github.pavelya.dots.age

import android.app.Activity
import android.os.Looper
import android.preference.PreferenceManager
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.TaskCompletionSource
import com.google.android.play.agesignals.AgeSignalsAccessRequest
import com.google.android.play.agesignals.AgeSignalsAccessResult
import com.google.android.play.agesignals.AgeSignalsManager
import com.google.android.play.agesignals.AgeSignalsRequest
import com.google.android.play.agesignals.AgeSignalsResult
import com.google.android.play.agesignals.ApplicableAgeFeaturesRequest
import com.google.android.play.agesignals.ApplicableAgeFeaturesResult
import com.google.android.play.agesignals.model.AgeSignalsStatus
import com.google.android.play.agesignals.model.ApplicableAgeFeature
import io.github.pavelya.dots.DotsApplication
import io.github.pavelya.dots.ads.RestrictedProcessing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * Google Play's age range in US states (decision 0044): each answer Google Play can give and the
 * rule it makes, an answer that doesn't come, and that the game writes nothing of it to its files.
 * What each rule does to the ads and Analytics when the game opens: [AgeAtStartTest].
 */
@RunWith(RobolectricTestRunner::class)
class AgeRangeTest {
    private val app get() = RuntimeEnvironment.getApplication() as DotsApplication
    private val activity: Activity by lazy { Robolectric.buildActivity(Activity::class.java).setup().get() }

    /** Google Play, answering only when the test says so. */
    private class Pending : AgeSignalsManager {
        val features = TaskCompletionSource<ApplicableAgeFeaturesResult>()
        val access = TaskCompletionSource<AgeSignalsAccessResult>()
        val range = TaskCompletionSource<AgeSignalsResult>()

        override fun getApplicableAgeFeatures(request: ApplicableAgeFeaturesRequest): Task<ApplicableAgeFeaturesResult> = features.task

        override fun requestAgeSignalsAccess(request: AgeSignalsAccessRequest): Task<AgeSignalsAccessResult> = access.task

        override fun checkAgeSignals(request: AgeSignalsRequest): Task<AgeSignalsResult> = range.task

        /** In a state that needs an age check, the access shared, and the age range from [lower] to [upper]. */
        fun answer(lower: Int, upper: Int?) {
            features.setResult(ApplicableAgeFeaturesResult.builder().setFeatures(setOf(ApplicableAgeFeature.MANDATORY_SHARING)).build())
            access.setResult(AgeSignalsAccessResult.builder().setAgeSignalsStatus(AgeSignalsStatus.SHARED).build())
            range.setResult(AgeSignalsResult.builder().setAgeLower(lower).setAgeUpper(upper).build())
        }
    }

    /** The rule each made-up answer should give, as decision 0044 sets it. */
    private val expected = mapOf(
        FakeAge.NOT_IN_A_STATE to AgeRule.NO_LIMIT,
        FakeAge.AGE_0_12 to AgeRule.CHILD,
        FakeAge.AGE_13_15 to AgeRule.TEEN,
        FakeAge.AGE_16_17 to AgeRule.TEEN,
        FakeAge.AGE_18_UP to AgeRule.NO_LIMIT,
        FakeAge.NOT_VERIFIED to AgeRule.TEEN,
        FakeAge.ERROR_IN_A_STATE to AgeRule.TEEN,
        FakeAge.NO_GOOGLE_PLAY to AgeRule.NO_LIMIT,
    )

    private fun idle() = shadowOf(Looper.getMainLooper()).idle()

    @Test
    fun `each answer from Google Play gives its rule`() {
        assertEquals("every made-up answer has an expected rule", FakeAge.entries.toSet(), expected.keys)
        for ((fake, rule) in expected) {
            var got: AgeRule? = null
            PlayAge(fake.manager()).ask(activity) { got = it }
            idle()
            assertEquals(fake.name, rule, got)
        }
    }

    @Test
    fun `an age range is judged by its youngest age`() {
        assertEquals(AgeRule.TEEN, AgeRule.of(null))
        for (lower in 0..12) assertEquals("from $lower", AgeRule.CHILD, AgeRule.of(lower))
        for (lower in 13..17) assertEquals("from $lower", AgeRule.TEEN, AgeRule.of(lower))
        assertEquals(AgeRule.NO_LIMIT, AgeRule.of(18))
    }

    @Test
    fun `a phone without Google Play has no age range, at once`() {
        app.ageSignals = { null }
        app.askAge(activity)
        assertEquals(AgeRule.NO_LIMIT, app.age.value)
    }

    @Test
    fun `an answer that doesn't come counts as none after 10 seconds, and a late one still applies`() {
        val play = Pending()
        app.ageSignals = { play }
        app.askAge(activity)
        idle()
        assertEquals("waiting for Google Play", AgeRule.ASKING, app.age.value)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(9))
        assertEquals(AgeRule.ASKING, app.age.value)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
        assertEquals("no answer: as for every player", AgeRule.NO_LIMIT, app.age.value)

        play.answer(0, 12)
        idle()
        assertEquals("the late answer", AgeRule.CHILD, app.age.value)
    }

    @Test
    fun `only the newest question's answer counts`() {
        val first = Pending()
        app.ageSignals = { first }
        app.askAge(activity)
        app.ageSignals = { FakeAge.AGE_18_UP.manager() }
        app.askAge(activity)
        idle()
        assertEquals(AgeRule.NO_LIMIT, app.age.value)
        first.answer(0, 12)
        idle()
        assertEquals("the older question's answer is dropped", AgeRule.NO_LIMIT, app.age.value)
    }

    @Test
    fun `restricted data processing is on only while the rule asks for non-personalised ads`() {
        for (fake in listOf(FakeAge.AGE_13_15, FakeAge.AGE_18_UP, FakeAge.NOT_VERIFIED, FakeAge.AGE_0_12, FakeAge.NOT_IN_A_STATE)) {
            app.ageSignals = { fake.manager() }
            app.askAge(activity)
            idle()
            assertEquals(fake.name, expected[fake] == AgeRule.TEEN, RestrictedProcessing.isOn(app))
        }
    }

    @Test
    fun `nothing about the age range is written to the app's files`() {
        app.analyticsCollection = {}
        activity // made before the first look at the files
        for (fake in FakeAge.entries) {
            val before = files()
            app.ageSignals = { fake.manager() }
            app.askAge(activity)
            idle()
            assertEquals(fake.name, expected[fake], app.age.value)
            flushPreferences()
            val after = files()

            // The only file that may change is the default preferences, and only by `gad_rdp`,
            // which says "restrict ads" and nothing about the age (RestrictedProcessing).
            val changed = (before.keys + after.keys).filter { before[it]?.contentEquals(after[it]) != true }
            val defaults = "shared_prefs/${app.packageName}_preferences.xml"
            assertTrue("${fake.name}: changed files $changed", changed.all { it == defaults })
            val keys = Regex("""name="([^"]+)"""").findAll(after[defaults]?.decodeToString() ?: "").map { it.groupValues[1] }.toSet()
            assertTrue("${fake.name}: default preferences hold $keys", keys.all { it == RestrictedProcessing.KEY })

            for ((path, bytes) in after) {
                assertTrue("${fake.name}: $path holds Google Play's installation ID", FakeAge.INSTALL_ID !in bytes.decodeToString())
            }
        }
    }

    /** Every file under the app's data folder, by its path in the folder, with its bytes. */
    private fun files(): Map<String, ByteArray> {
        val root = app.dataDir
        return root.walkTopDown().filter(File::isFile).associate { it.relativeTo(root).invariantSeparatorsPath to it.readBytes() }
    }

    /**
     * Writes the default preferences' pending changes to their file now: a commit waits for the
     * writes before it. With nothing pending and no file yet, it writes an empty one.
     */
    @Suppress("DEPRECATION")
    private fun flushPreferences() = assertTrue(PreferenceManager.getDefaultSharedPreferences(app).edit().commit())
}
