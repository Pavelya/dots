package dots.campaign

import dots.ai.Goal
import dots.engine.GameState
import dots.engine.Grounding
import dots.engine.Player
import dots.engine.Pos
import kotlin.math.min

/**
 * One side's goal in [level]'s mission. For the computer ([Level.goal]) it is that the player
 * fails the mission: reached when the mission fails and lost when it passes ([Level.status]). For
 * the player ([Level.playerGoal], the Hint booster's goal) it is the other way round. A ring that
 * needs more dots than its attacker has left is no threat. Besides that, each mission changes what
 * captures count. For the computer:
 *
 * - **Capture N in M moves.** The dots it loses count double, and a ring the player cannot close
 *   within the moves left is no danger. The dots it captures still count in full: taking the
 *   dots of a ring the player is building is a defence.
 * - **Survive M moves.** Its captures count double and its losses half, and a ring it cannot
 *   close within its moves left is no chance.
 * - **Rescue** and **target.** The group holding the marked dot counts as [Goal.MARKED_WORTH] dots
 *   (to capture in "rescue", to guard in "target"). In "rescue" the points where one more of the
 *   player's dots would join the marked dot to the border are [Goal.decisive]: the computer has to
 *   block them, however little else it reads.
 * - **Win**, **win by N** and **win with fewer dots.** Captures count as in the plain game, whose
 *   aim is the mission's: the end of the mission is what the goal adds, such as a margin that is
 *   out of the player's reach.
 *
 * The player's weights are the computer's seen from the other side: what the computer loses, the
 * player gains. In "capture" the player's captures count double, in "survive" its losses count
 * double and its captures half.
 */
internal class MissionGoal(private val level: Level, override val player: Player) : Goal {
    private val mission = level.mission
    private val forComputer = player == level.computer

    override fun reached(state: GameState): Boolean? = when (level.status(state).outcome) {
        Outcome.PLAYING -> null
        Outcome.PASSED -> !forComputer
        Outcome.FAILED -> forComputer
    }

    /** What the computer's captures count; the player's losses count the same. */
    private val computerGains: Int = if (mission is Mission.Survive) MORE else SAME

    /** What the computer's losses count; the player's captures count the same. */
    private val computerLosses: Int = when (mission) {
        is Mission.Capture -> MORE
        is Mission.Survive -> LESS
        else -> SAME
    }

    override val gains: Int = if (forComputer) computerGains else computerLosses

    override val losses: Int = if (forComputer) computerLosses else computerGains

    override val marked: Pos? = when (mission) {
        is Mission.Rescue -> mission.dot
        is Mission.Target -> mission.dot
        else -> null
    }

    override fun decisive(state: GameState): Collection<Pos> =
        if (mission is Mission.Rescue) Grounding.joiningPoints(state, level.human, mission.dot) else emptyList()

    /** The dots [attacker] can still place, or fewer moves in "capture" for the player and in "survive" for the computer. */
    override fun movesLeft(state: GameState, attacker: Player): Int? {
        val limit = when {
            mission is Mission.Capture && attacker == level.human -> dotsWithin(mission.moves, state, attacker)
            mission is Mission.Survive && attacker == level.computer -> dotsWithin(mission.moves, state, attacker)
            else -> null
        }
        val dots = state.dotsToPlace(attacker)
        return if (limit == null || dots == null) limit ?: dots else min(limit, dots)
    }

    private companion object {
        const val SAME = 100
        const val MORE = 200
        const val LESS = 50
    }
}
