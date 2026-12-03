package dots.ai

import dots.engine.Action
import dots.engine.GameState
import dots.engine.Grounding
import dots.engine.Player
import dots.engine.Pos
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

/**
 * Alpha-beta search over captured dots. Tiers that look at threats score the positions where the
 * search stops by how close every group is to capture ([evaluateLeaf]); EASY uses a cheap
 * "pressure" count of dots placed around enemy dots instead.
 *
 * Every ply considers only a few promising moves. Which ones comes from threats ([ThreatFinder]):
 * for every enemy group the computer could capture with a few more dots, the cells that wall it in
 * are tried first, and so are the cells that would stop the opponent's own captures. The rest are
 * the cells next to the most dots. That is what lets the search build toward a capture several
 * moves out instead of waiting for one to appear.
 *
 * With a [goal], such as a level's mission, it plays for the goal rather than only for captures
 * (see [Goal]); the goal counts only on the turns of [Goal.player]. Not thread-safe.
 */
class SearchAi(
    private val config: AiConfig = AiConfig.NORMAL,
    private val random: Random = Random.Default,
    private val goal: Goal? = null,
) : Ai {

    /** A move tried in the search: [end] is whether it decides the goal (see [Goal.reached]), null if not. */
    private class Node(val pos: Pos, val state: GameState, val key: Int, val local: Int, val end: Boolean?)

    private val finder = ThreatFinder()
    private val attackWeights = config.attackWeights.toIntArray()
    private val dangerWeights = config.dangerWeights.toIntArray()

    /** The [goal] while the search plays its side, else null. */
    private var aim: Goal? = null

    /** Set while a search runs: true once it must give up (time is up or it was cancelled). */
    private var mustStop: () -> Boolean = { false }

    /** Thrown inside the search to abandon it; never leaves this class. */
    private class Abandoned : RuntimeException(null, null, false, false)

    override fun choose(state: GameState): Action = choose(state) { false }

    /**
     * As [choose], but gives up as soon as [isCancelled] returns true (for example when the
     * player leaves the game screen). A cancelled call still returns a legal action, which the
     * caller is expected to throw away.
     */
    override fun choose(state: GameState, isCancelled: () -> Boolean): Action {
        if (state.isOver) return Action.Pass
        if (state.isCleanup) return Cleanup.next(state)
        if (state.isLegal(Action.Stop) && shouldStop(state)) return Action.Stop
        return chooseMove(state, isCancelled)?.let { Action.Place(it) } ?: Action.Pass
    }

    /**
     * Declares the dots grounded once the game is already won: even if the opponent captured every
     * dot of mine that is still exposed ([Grounding.exposed]), they would not catch up. That is
     * the exact test: after a stop the opponent plays unanswered and can capture every exposed dot
     * but no other. Not used with a dot budget, which ends the game by itself.
     */
    private fun shouldStop(state: GameState): Boolean {
        val me = state.toMove
        if (state.dotsLeft(me) != null) return false
        val exposed = Grounding.exposed(state, me).sumOf { group -> group.sumOf { state.worth(it) } }
        return state.score(me) > state.score(me.opponent) + exposed
    }

    /**
     * The best dot to place, ignoring stop/pass; null if nothing can be placed.
     *
     * Without [AiConfig.timeLimitMillis] it searches to the full depth. With it, it searches one
     * ply deeper at a time (iterative deepening) and returns the best move of the deepest search
     * that finished in time; one ply always finishes, so there is always an answer.
     */
    fun chooseMove(state: GameState, isCancelled: () -> Boolean = { false }): Pos? {
        if (state.isOver) return null
        aim = goal?.takeIf { it.player == state.toMove }
        val candidates = candidates(state)
        if (candidates.isEmpty()) return null
        if (config.mistakeRate > 0 && random.nextDouble() < config.mistakeRate) {
            return candidates[random.nextInt(candidates.size)]
        }

        val limit = config.timeLimitMillis
        if (limit == null) {
            mustStop = isCancelled
            return try {
                bestMove(state, config.depth)
            } catch (_: Abandoned) {
                candidates.first()
            } finally {
                mustStop = { false }
            }
        }

        val deadline = TimeSource.Monotonic.markNow() + limit.milliseconds
        var best = bestMove(state, 1)
        mustStop = { isCancelled() || deadline.hasPassedNow() }
        try {
            for (depth in 2..config.depth) {
                if (mustStop()) break
                best = bestMove(state, depth)
            }
        } catch (_: Abandoned) {
            // keep the best move of the last search that finished
        } finally {
            mustStop = { false }
        }
        return best
    }

    /**
     * The move to play after searching [depth] plies. Each root move gets a random bonus of 0 to
     * [AiConfig.variety] and the highest total wins, ties broken at random: a move that scores a
     * little below the best is played now and then, and the further below, the less often. Every
     * root move is searched with the full window, so its score is exact.
     */
    private fun bestMove(state: GameState, depth: Int): Pos {
        val me = state.toMove
        var bestValue = Int.MIN_VALUE
        val best = ArrayList<Pos>()
        for (node in expand(state, me, config.breadth * 2)) {
            val noise = if (config.variety > 0) random.nextInt(config.variety + 1) else 0
            val value = outcome(node, me, depth - 1, -INF, INF) + node.local + noise
            when {
                value > bestValue -> {
                    bestValue = value
                    best.clear()
                    best += node.pos
                }
                value == bestValue -> best += node.pos
            }
        }
        return best[random.nextInt(best.size)]
    }

    private fun search(state: GameState, me: Player, depth: Int, alpha: Int, beta: Int): Int {
        if (mustStop()) throw Abandoned()
        if (depth == 0 || state.isOver) return evaluateLeaf(state, me)
        val nodes = expand(state, me, config.breadth)
        if (nodes.isEmpty()) return evaluateLeaf(state, me)

        val maximizing = state.toMove == me
        var low = alpha
        var high = beta
        var best = if (maximizing) -INF else INF
        for (node in nodes) {
            val value = outcome(node, me, depth - 1, low, high)
            if (maximizing) {
                best = max(best, value)
                low = max(low, best)
            } else {
                best = min(best, value)
                high = min(high, best)
            }
            if (low >= high) break
        }
        return best
    }

    /**
     * The value of [node] for [me]: [GOAL_WON] or its opposite if its move decides the goal, a win
     * one move sooner (one more ply of [depth] left) counting [GOAL_SOONER] more, a loss one move
     * later as much less; otherwise the search from there.
     */
    private fun outcome(node: Node, me: Player, depth: Int, alpha: Int, beta: Int): Int = when (node.end) {
        null -> search(node.state, me, depth, alpha, beta)
        true -> GOAL_WON + depth * GOAL_SOONER
        false -> -GOAL_WON - depth * GOAL_SOONER
    }

    /**
     * The mover's best [limit] moves, most promising first, each already played out, and after
     * them any of the [aim]'s decisive points ([Goal.decisive]) the limit left out.
     */
    private fun expand(state: GameState, me: Player, limit: Int): List<Node> {
        val mover = state.toMove
        val sign = if (mover == me) 1 else -1
        val bonus = threatBonus(state, mover)
        val decisive = decisivePoints(state)
        val nodes = movesToTry(state, bonus, decisive)
            .map { pos ->
                val child = state.play(pos).state
                val local = neighbourhood(state, pos, mover) + (bonus?.get(pos.y * state.width + pos.x) ?: 0)
                val end = aim?.reached(child)
                val value = when (end) {
                    null -> evaluate(child, me)
                    true -> GOAL_WON
                    false -> -GOAL_WON
                }
                Node(pos, child, sign * value + local, local, end)
            }
            .sortedByDescending { it.key }
        if (decisive.isEmpty()) return nodes.take(limit)
        return nodes.take(limit) + nodes.drop(limit).filter { it.pos in decisive }
    }

    /** The [aim]'s decisive points ([Goal.decisive]) the mover may play and is looking at. */
    private fun decisivePoints(state: GameState): Set<Pos> {
        val points = aim?.decisive(state) ?: return emptySet()
        if (points.isEmpty()) return emptySet()
        val focus = focusPoints(state)
        return points.filterTo(HashSet()) { state.isLegal(it) && inFocus(it.x, it.y, focus) }
    }

    /**
     * A bonus per cell for walling in an enemy group that is close to capture, or for getting in
     * the way of the opponent doing the same; null when the tier does not look at threats.
     */
    private fun threatBonus(state: GameState, mover: Player): IntArray? {
        if (config.attackReach == 0 && config.dangerReach == 0) return null
        val bonus = IntArray(state.width * state.height)
        for (threat in finder.find(state, mover.opponent, config.attackReach)) {
            val weight = weight(attackWeights, threat, state, mover)
            if (weight > 0) for (cell in threat.cells) bonus[cell] += weight
        }
        for (threat in finder.find(state, mover, config.dangerReach)) {
            val weight = weight(dangerWeights, threat, state, mover.opponent)
            if (weight > 0) for (cell in threat.cells) bonus[cell] += weight
        }
        return bonus
    }

    /**
     * [AiConfig.attackWeights] or [AiConfig.dangerWeights] for [threat] by [attacker]: by its cost,
     * times its points. With an [aim], a threat the attacker has too few moves left for gets
     * nothing, and the group holding the marked dot counts as the biggest. The bonus is added to
     * the move's score, so the goal's weights are not used here: they would outweigh the search.
     */
    private fun weight(table: IntArray, threat: Threat, state: GameState, attacker: Player): Int {
        val base = table[min(threat.cost, table.size) - 1]
        val aim = aim ?: return base * min(threat.points, MAX_GROUP_WEIGHT)
        if (outOfMoves(aim, threat, state, attacker)) return 0
        return base * if (holdsMarked(aim, threat, state)) MAX_GROUP_WEIGHT else min(threat.points, MAX_GROUP_WEIGHT)
    }

    /**
     * [value] per point times [points], for [threat] by [attacker], as the [aim] counts it: nothing
     * if the attacker has too few moves left for it, [Goal.MARKED_WORTH] points if the group holds
     * the marked dot, otherwise the attacker's [Goal.gains] or [Goal.losses] share.
     */
    private fun goalShare(threat: Threat, state: GameState, attacker: Player, value: Int, points: Int): Int {
        val aim = aim ?: return value * points
        if (outOfMoves(aim, threat, state, attacker)) return 0
        if (holdsMarked(aim, threat, state)) return value * Goal.MARKED_WORTH
        return value * points * share(aim, attacker) / 100
    }

    /** Whether [attacker] has fewer moves left for [aim] than [threat] costs. */
    private fun outOfMoves(aim: Goal, threat: Threat, state: GameState, attacker: Player): Boolean {
        val left = aim.movesLeft(state, attacker) ?: return false
        return threat.cost > left
    }

    private fun holdsMarked(aim: Goal, threat: Threat, state: GameState): Boolean {
        val marked = aim.marked ?: return false
        return threat.group.contains(marked.y * state.width + marked.x)
    }

    /** What a dot [attacker] captures counts for [aim]'s player, in percent. */
    private fun share(aim: Goal, attacker: Player): Int = if (attacker == aim.player) aim.gains else aim.losses

    /**
     * Without threat guidance every cell near a dot; with it the threat cells plus the busiest few.
     * With a [AiConfig.focus], only threat cells the computer is looking at. The [decisive] points
     * are always among them.
     */
    private fun movesToTry(state: GameState, bonus: IntArray?, decisive: Set<Pos>): List<Pos> {
        val near = candidates(state)
        if (bonus == null) return if (decisive.isEmpty()) near else (near + decisive).distinct()
        val mover = state.toMove
        val chosen = LinkedHashSet<Pos>(decisive)
        near.sortedByDescending { neighbourhood(state, it, mover) }.take(config.breadth + EXTRA_NEIGHBOURS).forEach { chosen += it }
        val focus = focusPoints(state)
        for (i in bonus.indices) {
            if (bonus[i] <= 0) continue
            val pos = Pos(i % state.width, i / state.width)
            if (state.isLegal(pos) && inFocus(pos.x, pos.y, focus)) chosen += pos
        }
        return chosen.toList()
    }

    /**
     * The dots a computer with a [AiConfig.focus] looks around; empty when it sees the whole board.
     * The side to move sees the whole board until it has placed a dot of its own, so a danger
     * already on the board at the start is not missed because the opponent opened far from it.
     */
    private fun focusPoints(state: GameState): List<Pos> =
        if (config.focus == 0 || state.lastPlaced(state.toMove) == null) emptyList()
        else Player.entries.mapNotNull { state.lastPlaced(it) }

    private fun inFocus(x: Int, y: Int, focus: List<Pos>): Boolean =
        focus.isEmpty() || focus.any { max(abs(it.x - x), abs(it.y - y)) <= config.focus }

    /**
     * The value of a position where the search stops.
     *
     * Besides captured dots, every group of either side is scored by how close it is to being
     * walled in. A group one dot from capture is nearly lost if its enemy is to move, and a group
     * two or three dots away is still a liability: without this a search cannot tell a safe
     * position from one where a group is slowly being strangled, and searching deeper makes that
     * blindness worse, not better. Tiers that do not look at threats use the cheaper
     * [evaluate].
     */
    private fun evaluateLeaf(state: GameState, me: Player): Int {
        if (config.attackReach == 0) return evaluate(state, me)
        var value = scores(state, me)
        if (state.isOver) return value
        val meToMove = state.toMove == me
        for (threat in finder.find(state, me.opponent, LEAF_REACH)) value += threatValue(threat, state, me, meToMove)
        for (threat in finder.find(state, me, LEAF_REACH)) value -= threatValue(threat, state, me.opponent, !meToMove)
        return value
    }

    /** What a group that costs [attacker] [Threat.cost] more dots is worth to the attacker. */
    private fun threatValue(threat: Threat, state: GameState, attacker: Player, attackerToMove: Boolean): Int {
        val table = if (attackerToMove) TEMPO else NO_TEMPO
        return goalShare(threat, state, attacker, table[min(threat.cost, table.size - 1)], threat.points)
    }

    /** The captured dots of both sides, as the [aim] counts them. */
    private fun scores(state: GameState, me: Player): Int {
        val aim = aim ?: return (state.score(me) - state.score(me.opponent)) * SCORE_WEIGHT
        return (state.score(me) * share(aim, me) - state.score(me.opponent) * share(aim, me.opponent)) * (SCORE_WEIGHT / 100)
    }

    private fun evaluate(state: GameState, me: Player): Int {
        val aim = aim ?: return scores(state, me) + pressure(state, me) - pressure(state, me.opponent)
        return scores(state, me) +
            (pressure(state, me) * share(aim, me) - pressure(state, me.opponent) * share(aim, me.opponent)) / 100
    }

    /**
     * How hard [attacker] leans on the enemy dots that could still be captured. Without this the
     * search sees nothing between "no capture yet" positions and plays aimlessly: a ring is
     * built around a dot long before anything is won. A goal's marked dot weighs
     * [Goal.MARKED_WORTH].
     */
    private fun pressure(state: GameState, attacker: Player): Int {
        val marked = aim?.marked
        var total = 0
        for (y in 0 until state.height) {
            for (x in 0 until state.width) {
                if (state.ownerAt(x, y) != attacker.opponent || state.isCaptured(x, y)) continue
                if (state.isBorder(x, y)) continue // dots on the border can never be enclosed
                val worth = if (marked != null && marked.x == x && marked.y == y) Goal.MARKED_WORTH else state.worth(x, y)
                for (dy in -2..2) {
                    for (dx in -2..2) {
                        val nx = x + dx
                        val ny = y + dy
                        if ((dx == 0 && dy == 0) || !state.inBounds(nx, ny)) continue
                        if (state.ownerAt(nx, ny) != attacker || state.isCaptured(nx, ny)) continue
                        total += worth * if (max(abs(dx), abs(dy)) == 1) NEAR_WEIGHT else FAR_WEIGHT
                    }
                }
            }
        }
        return total
    }

    /** Prefers moves that touch dots: they build chains and pressure the enemy. */
    private fun neighbourhood(state: GameState, pos: Pos, mover: Player): Int {
        var value = 0
        for (dy in -1..1) {
            for (dx in -1..1) {
                if (dx == 0 && dy == 0) continue
                val x = pos.x + dx
                val y = pos.y + dy
                if (!state.inBounds(x, y) || state.isCaptured(x, y)) continue
                val owner = state.ownerAt(x, y) ?: continue
                value += if (owner == mover) OWN_NEIGHBOUR else ENEMY_NEIGHBOUR
            }
        }
        return value
    }

    private fun candidates(state: GameState): List<Pos> {
        val width = state.width
        val height = state.height
        val reach = config.reach
        val near = BooleanArray(width * height)
        var anyDot = false
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (state.ownerAt(x, y) == null || state.isCaptured(x, y)) continue
                anyDot = true
                for (ny in max(0, y - reach)..min(height - 1, y + reach)) {
                    for (nx in max(0, x - reach)..min(width - 1, x + reach)) near[ny * width + nx] = true
                }
            }
        }
        if (!anyDot) {
            val cx = width / 2
            val cy = height / 2
            return listOf(Pos(cx, cy)).filter { state.isLegal(it) }.ifEmpty { state.legalMoves() }
        }

        val focus = focusPoints(state)
        val result = ArrayList<Pos>()
        val outOfFocus = ArrayList<Pos>()
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (!near[y * width + x] || !state.isLegal(x, y)) continue
                if (inFocus(x, y, focus)) result += Pos(x, y) else outOfFocus += Pos(x, y)
            }
        }
        return result.ifEmpty { outOfFocus }.ifEmpty { state.legalMoves() }
    }

    private companion object {
        const val INF = 1_000_000_000

        /** A goal reached: more than any number of captured dots. */
        const val GOAL_WON = 100_000_000

        /** Reaching a goal a move sooner: more than any move's own bonus, so a sure win now beats one later. */
        const val GOAL_SOONER = 1_000_000

        /** A captured dot outweighs any amount of pressure. */
        const val SCORE_WEIGHT = 10_000

        const val LEAF_REACH = 3

        /** Value per dot of a group that is [cost] dots from capture, when its attacker is to move... */
        val TEMPO = intArrayOf(0, 9_000, 2_500, 800, 200)

        /** ...and when the other side is to move and may yet defend. */
        val NO_TEMPO = intArrayOf(0, 3_500, 1_500, 500, 150)
        const val NEAR_WEIGHT = 3
        const val FAR_WEIGHT = 1
        const val OWN_NEIGHBOUR = 3
        const val ENEMY_NEIGHBOUR = 2
        const val EXTRA_NEIGHBOURS = 6
        const val MAX_GROUP_WEIGHT = 3
    }
}
