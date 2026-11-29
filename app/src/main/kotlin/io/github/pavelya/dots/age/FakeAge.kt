package io.github.pavelya.dots.age

import androidx.annotation.StringRes
import com.google.android.play.agesignals.AgeSignalsAccessResult
import com.google.android.play.agesignals.AgeSignalsException
import com.google.android.play.agesignals.AgeSignalsManager
import com.google.android.play.agesignals.AgeSignalsResult
import com.google.android.play.agesignals.ApplicableAgeFeaturesResult
import com.google.android.play.agesignals.model.AgeRangeSource
import com.google.android.play.agesignals.model.AgeSignalsErrorCode
import com.google.android.play.agesignals.model.AgeSignalsStatus
import com.google.android.play.agesignals.model.ApplicableAgeFeature
import com.google.android.play.agesignals.testing.FakeAgeSignalsManager
import io.github.pavelya.dots.R

/**
 * Made-up answers from Google Play, one for each case of decision 0044, so each can be checked
 * without a US account: by the tests, and from the developer menu on debug builds. Each gives
 * Google's own fake ([FakeAgeSignalsManager]), which answers the way the Play Store does, so the
 * game's real questions ([PlayAge]) run unchanged. [label] names it in the developer menu.
 */
enum class FakeAge(@param:StringRes val label: Int) {
    /** Not in a state that needs an age check: Google Play gives no age range. */
    NOT_IN_A_STATE(R.string.developer_age_not_in_a_state),

    /** A supervised child, 0 to 12. */
    AGE_0_12(R.string.developer_age_0_12),

    /** A supervised teen, 13 to 15. */
    AGE_13_15(R.string.developer_age_13_15),

    /** A supervised teen, 16 to 17. */
    AGE_16_17(R.string.developer_age_16_17),

    /** A verified adult, 18 or over. */
    AGE_18_UP(R.string.developer_age_18_up),

    /** In a state that needs an age check, but the player hasn't verified their age yet. */
    NOT_VERIFIED(R.string.developer_age_not_verified),

    /** In such a state, but the age range can't be read: an error after the first step. */
    ERROR_IN_A_STATE(R.string.developer_age_error_in_a_state),

    /** No Google Play on the phone: the first question fails. */
    NO_GOOGLE_PLAY(R.string.developer_age_no_google_play),
    ;

    /** Google's fake, set to answer this way. */
    fun manager(): AgeSignalsManager = FakeAgeSignalsManager().apply {
        when (this@FakeAge) {
            NOT_IN_A_STATE -> setNextApplicableAgeFeaturesResult(features(inAState = false))
            AGE_0_12 -> shared(range(0, 12))
            AGE_13_15 -> shared(range(13, 15))
            AGE_16_17 -> shared(range(16, 17))
            AGE_18_UP -> shared(range(18, null, AgeRangeSource.TIER_D))
            NOT_VERIFIED -> {
                setNextApplicableAgeFeaturesResult(features(inAState = true))
                setNextAgeSignalsAccessResult(access(AgeSignalsStatus.VERIFICATION_REQUIRED))
            }
            ERROR_IN_A_STATE -> {
                setNextApplicableAgeFeaturesResult(features(inAState = true))
                setNextRequestAgeSignalsAccessException(AgeSignalsException(AgeSignalsErrorCode.NETWORK_ERROR))
            }
            NO_GOOGLE_PLAY -> setNextApplicableAgeFeaturesException(AgeSignalsException(AgeSignalsErrorCode.PLAY_STORE_NOT_FOUND))
        }
    }

    companion object {
        /**
         * The ID Google Play gives a supervised player's installation. Made up, and distinctive,
         * so a test can check that the game writes nothing of the answer to its files.
         */
        const val INSTALL_ID = "fake-install-7Q3Z"

        private fun features(inAState: Boolean): ApplicableAgeFeaturesResult =
            ApplicableAgeFeaturesResult.builder().setFeatures(if (inAState) setOf(ApplicableAgeFeature.MANDATORY_SHARING) else emptySet()).build()

        private fun access(status: Int): AgeSignalsAccessResult = AgeSignalsAccessResult.builder().setAgeSignalsStatus(status).build()

        /** An age range from [lower] to [upper] (null: no upper end); a parent manages a minor's age (TIER_B). */
        private fun range(lower: Int, upper: Int?, source: Int = AgeRangeSource.TIER_B): AgeSignalsResult =
            AgeSignalsResult.builder()
                .setAgeLower(lower)
                .setAgeUpper(upper)
                .setAgeRangeSource(source)
                .setInstallId(if (source == AgeRangeSource.TIER_B) INSTALL_ID else null)
                .build()

        /** In a state that needs an age check, with the age shared: [result]. */
        private fun FakeAgeSignalsManager.shared(result: AgeSignalsResult) {
            setNextApplicableAgeFeaturesResult(features(inAState = true))
            setNextAgeSignalsAccessResult(access(AgeSignalsStatus.SHARED))
            setNextAgeSignalsResult(result)
        }
    }
}
