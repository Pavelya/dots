package io.github.pavelya.dots.ui.screen

import dots.campaign.Level
import dots.engine.GameState
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.data.FirstMeeting
import io.github.pavelya.dots.ui.board.BoardHand

/*
 * The steps that teach rocks on 4-1 and pearls on 4-2 (A-40; docs/design/rocks-and-pearls.md,
 * "First meeting: one step on 4-1 and on 4-2").
 */

/** What [level]'s first turn teaches: rocks on 4-1, the first level with rocks, pearls on 4-2; nothing elsewhere. */
fun firstMeeting(level: Level): FirstMeeting? = when {
    level.world != 4 -> null
    level.number == 1 -> FirstMeeting.ROCKS
    level.number == 2 -> FirstMeeting.PEARLS
    else -> null
}

/**
 * The step [level] shows on its first turn, if it is still due: until the player has [passed] the
 * level once, unless the player skipped that step ([skipped]). Skipping the tutorial's steps does
 * not hide it: the tutorial teaches Dots, which some players know; nobody knows rocks and pearls.
 */
fun meetingDue(level: Level, passed: Boolean, skipped: Set<FirstMeeting>): FirstMeeting? =
    firstMeeting(level)?.takeIf { !passed && it !in skipped }

/** 4-1's rock at d6, which shuts the blue dot's way out and which the answer's ring passes over. */
internal val ROCK_TAUGHT = Pos(3, 5)

/**
 * Where the step's hand points on [state]'s board, its fingertip just under the mark, as the canvas
 * frames place it (draw.py, `pearls-rock-step` and `pearls-pearl-step`): for rocks, between 4-1's
 * rock at d6 and the blue dot beside it; for pearls, a little right of the [computer]'s dot on a
 * pearl. Null when the board has no such point.
 */
fun meetingHand(meeting: FirstMeeting, state: GameState, computer: Player, shown: () -> Float = { 1f }): BoardHand? = when (meeting) {
    FirstMeeting.ROCKS -> ROCK_TAUGHT
        .takeIf { it.x < state.width && it.y < state.height && state.isBlocked(it.x, it.y) }
        ?.let { BoardHand(it, shift = 0.5f, shown = shown) }
    FirstMeeting.PEARLS -> pointsOf(state)
        .firstOrNull { state.isBonus(it.x, it.y) && state.ownerAt(it) == computer }
        ?.let { BoardHand(it, shift = 0.15f, shown = shown) }
}

private fun pointsOf(state: GameState): Sequence<Pos> =
    (0 until state.height).asSequence().flatMap { y -> (0 until state.width).asSequence().map { x -> Pos(x, y) } }
