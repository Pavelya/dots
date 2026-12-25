package io.github.pavelya.dots.ads

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first

/**
 * Keeps Google's consent form over the loading screen, never over a game (docs/design/flows.md,
 * "First launch"). The form takes its time: Google Play's age answer, Google's own answer and the
 * form's download come first. So the loading screen waits here until nothing more can come of it
 * ([leave]), and the ads ask here before they open a form ([formMayOpen]).
 *
 * - The wait has a limit, [LIMIT_MILLIS]. A form that is open has none: the player takes the time
 *   they need.
 * - Once the loading screen has gone, no form opens until the app is opened again.
 * - A game restored in a new process has no loading screen, so no form opens there either ([restored]).
 * - A player whose answer stands from an earlier start is not held ([answerStands]).
 *
 * [remember] keeps for the next start whether the answer stands. Everything here runs on the main
 * thread.
 */
class ConsentWait(private val remember: (Boolean) -> Unit) {
    private enum class Step {
        /** Nothing holds the loading screen; a form that comes while it still shows may open. */
        FREE,

        /** The loading screen waits for Google. */
        ASKING,

        /** The form is open, over the loading screen. */
        FORM,

        /** The loading screen has gone, or is about to: no form may open. */
        GONE,
    }

    private val step = MutableStateFlow(Step.FREE)

    /** True while the loading screen is held. */
    val holds: Boolean get() = step.value == Step.ASKING || step.value == Step.FORM

    /** True once the loading screen has gone, so a form would open over the map or a game. */
    val tooLate: Boolean get() = step.value == Step.GONE

    /** The app opens and will ask Google: the loading screen waits from here on. */
    fun begin() {
        step.value = Step.ASKING
    }

    /** Android brought the player back to the screen they left, in a new process: no form may open until the app is opened again. */
    fun restored() {
        step.value = Step.GONE
    }

    /** An answer from an earlier start stands, or none was needed: the loading screen need not wait. */
    fun answerStands() {
        if (step.value == Step.ASKING) step.value = Step.FREE
    }

    /** Asked just before a form opens. True holds the loading screen until [over]; false means it is too late. */
    fun formMayOpen(): Boolean {
        if (tooLate) return false
        step.value = Step.FORM
        return true
    }

    /**
     * Nothing more comes of it in this start: the form has closed, none is needed, Google couldn't
     * be reached, or this player gets no ads. [stands] says whether the next start can count on the
     * answer; null when that is as it was.
     */
    fun over(stands: Boolean? = null) {
        stands?.let(remember)
        if (!tooLate) step.value = Step.FREE
    }

    /** [LIMIT_MILLIS] have passed since the loading screen came up. A form already open stays. */
    fun limitPassed() {
        if (step.value == Step.ASKING) step.value = Step.GONE
    }

    /** The loading screen is ready to go: waits while it is held, then lets no form open any more. */
    suspend fun leave() {
        step.first { !holds }
        step.value = Step.GONE
    }

    companion object {
        /** The longest the loading screen waits for Google before the game goes on without it. */
        const val LIMIT_MILLIS = 5_000L
    }
}
