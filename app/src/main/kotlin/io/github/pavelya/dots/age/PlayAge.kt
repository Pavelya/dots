package io.github.pavelya.dots.age

import android.app.Activity
import com.google.android.play.agesignals.AgeSignalsAccessRequest
import com.google.android.play.agesignals.AgeSignalsManager
import com.google.android.play.agesignals.AgeSignalsRequest
import com.google.android.play.agesignals.ApplicableAgeFeaturesRequest
import com.google.android.play.agesignals.model.AgeSignalsStatus
import com.google.android.play.agesignals.model.ApplicableAgeFeature

/**
 * Asks Google Play's Age Signals API for the player's age range and turns the answer into an
 * [AgeRule] (decision 0044). Three steps, in the order Google's guide gives them:
 *
 * 1. Whether the player is in a US state whose law makes the store share the age range
 *    (`MANDATORY_SHARING`). Anywhere else the game asks nothing more, so Google Play never shows
 *    its "share your age?" prompt, which is only for players outside those states.
 * 2. The access to the age range. In those states Google Play shows nothing here; it gives the age
 *    range once the player's age is verified or a parent supervises the account.
 * 3. The age range itself.
 *
 * Any failure before step 2 counts as no answer ([AgeRule.NO_LIMIT]); after it, the player is in
 * such a state with an age the game can't learn ([AgeRule.TEEN]). Every answer comes on the main
 * thread. Nothing here is kept: [answer] gets only the rule.
 */
class PlayAge(private val manager: AgeSignalsManager) {
    fun ask(activity: Activity, answer: (AgeRule) -> Unit) {
        manager.getApplicableAgeFeatures(ApplicableAgeFeaturesRequest.builder().build())
            .addOnSuccessListener { applicable ->
                if (ApplicableAgeFeature.MANDATORY_SHARING in applicable.features()) access(activity, answer) else answer(AgeRule.NO_LIMIT)
            }
            .addOnFailureListener { answer(AgeRule.NO_LIMIT) }
    }

    private fun access(activity: Activity, answer: (AgeRule) -> Unit) {
        manager.requestAgeSignalsAccess(AgeSignalsAccessRequest.builder().setActivity(activity).build())
            .addOnSuccessListener { access ->
                // VERIFICATION_REQUIRED: the player hasn't verified their age in the Play Store yet.
                if (access.ageSignalsStatus() == AgeSignalsStatus.SHARED) range(answer) else answer(AgeRule.TEEN)
            }
            .addOnFailureListener { answer(AgeRule.TEEN) }
    }

    private fun range(answer: (AgeRule) -> Unit) {
        manager.checkAgeSignals(AgeSignalsRequest.builder().build())
            .addOnSuccessListener { result -> answer(AgeRule.of(result.ageLower())) }
            .addOnFailureListener { answer(AgeRule.TEEN) }
    }
}
