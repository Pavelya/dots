package dots.engine

/**
 * Which of a player's dots can still be captured.
 *
 * A live dot is **safe** ([safe]) when a chain joins it to the border ([GameState.isBorder]),
 * stepping only up, down, left or right, through the player's live dots and points out of play.
 * Nobody can ever place a dot on such a chain, so no ring can cross it: a safe dot can never be
 * captured.
 *
 * Every other live dot is **exposed** ([exposed]). An opponent who may place as many dots as they
 * like unanswered, as after a stop, can capture every exposed dot: once every empty point is
 * filled, nothing joins it to the border. While both players still move, the owner may defend it.
 *
 * Touching the border is not enough. A group joined to the border only by a diagonal step can be
 * cut off: the enemy closes its own diagonal step through the same spot. Here a2 and b3 form one
 * group ([groups]) touching the border, and blue captures b3 by playing b2:
 * ```
 * .....
 * R.B..
 * BRB..
 * .B...
 * ```
 */
object Grounding {
    /** [player]'s live dots in groups, joined orthogonally or diagonally as the links of a ring are. */
    fun groups(state: GameState, player: Player): List<List<Pos>> =
        groupsOf(state) { x, y -> isLive(state, player, x, y) }

    /**
     * [player]'s live dots that are not [safe], in groups joined orthogonally or diagonally. These
     * are exactly the dots an opponent playing unanswered can capture.
     */
    fun exposed(state: GameState, player: Player): List<List<Pos>> {
        val safe = safe(state, player)
        return groupsOf(state) { x, y -> isLive(state, player, x, y) && Pos(x, y) !in safe }
    }

    /**
     * [player]'s live dots that can never be captured: those joined to the border by a chain that
     * steps only up, down, left or right, through the player's live dots and points out of play
     * (holes, blocked points, the inside of earlier captures). See [Grounding].
     */
    fun safe(state: GameState, player: Player): Set<Pos> {
        val width = state.width
        val height = state.height
        val reached = HashSet<Pos>()
        val stack = ArrayDeque<Pos>()
        for (y in 0 until height) {
            for (x in 0 until width) {
                val pos = Pos(x, y)
                if (state.isBorder(x, y) && isLink(state, player, x, y) && reached.add(pos)) stack.addLast(pos)
            }
        }
        while (stack.isNotEmpty()) {
            val (x, y) = stack.removeLast()
            for ((dx, dy) in STRAIGHT) {
                val next = Pos(x + dx, y + dy)
                if (state.inBounds(next.x, next.y) && isLink(state, player, next.x, next.y) && reached.add(next)) {
                    stack.addLast(next)
                }
            }
        }
        return reached.filterTo(HashSet()) { isLive(state, player, it.x, it.y) }
    }

    /**
     * The empty points where one more dot of [player] would make the dot at [pos] [safe]: next to
     * the straight chain that holds it, up, down, left or right, and either on the border or next
     * to a straight chain that reaches the border. Empty if [pos] is not one of [player]'s live
     * dots, or is already safe. Captures the new dot might make are not counted.
     */
    fun joiningPoints(state: GameState, player: Player, pos: Pos): List<Pos> {
        if (!isLive(state, player, pos.x, pos.y)) return emptyList()
        val grounded = BooleanArray(state.width * state.height)
        val fromBorder = ArrayList<Pos>()
        for (y in 0 until state.height) {
            for (x in 0 until state.width) if (state.isBorder(x, y) && isLink(state, player, x, y)) fromBorder += Pos(x, y)
        }
        flood(state, player, fromBorder, grounded)
        if (grounded[pos.y * state.width + pos.x]) return emptyList()
        val chain = BooleanArray(state.width * state.height)
        flood(state, player, listOf(pos), chain)

        val result = LinkedHashSet<Pos>()
        for (i in chain.indices) {
            if (!chain[i]) continue
            for ((dx, dy) in STRAIGHT) {
                val x = i % state.width + dx
                val y = i / state.width + dy
                if (!state.inBounds(x, y) || state.ownerAt(x, y) != null || state.isDead(x, y)) continue
                val joins = state.isBorder(x, y) || STRAIGHT.any { (ex, ey) ->
                    state.inBounds(x + ex, y + ey) && grounded[(y + ey) * state.width + x + ex]
                }
                if (joins) result += Pos(x, y)
            }
        }
        return result.toList()
    }

    /** Marks in [reached] every link of [player] joined to [starts] by straight steps through links. */
    private fun flood(state: GameState, player: Player, starts: List<Pos>, reached: BooleanArray) {
        val stack = ArrayDeque<Pos>()
        for (start in starts) {
            reached[start.y * state.width + start.x] = true
            stack.addLast(start)
        }
        while (stack.isNotEmpty()) {
            val (x, y) = stack.removeLast()
            for ((dx, dy) in STRAIGHT) {
                val nx = x + dx
                val ny = y + dy
                if (!state.inBounds(nx, ny) || reached[ny * state.width + nx] || !isLink(state, player, nx, ny)) continue
                reached[ny * state.width + nx] = true
                stack.addLast(Pos(nx, ny))
            }
        }
    }

    /** How many of [player]'s dots are live (not captured). */
    fun liveCount(state: GameState, player: Player): Int {
        var count = 0
        for (y in 0 until state.height) {
            for (x in 0 until state.width) if (isLive(state, player, x, y)) count++
        }
        return count
    }

    private val STRAIGHT = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)

    /** The points where [member] holds, in groups joined orthogonally or diagonally. */
    private fun groupsOf(state: GameState, member: (Int, Int) -> Boolean): List<List<Pos>> {
        val width = state.width
        val height = state.height
        val seen = BooleanArray(width * height)
        val groups = ArrayList<List<Pos>>()
        for (start in 0 until width * height) {
            if (seen[start] || !member(start % width, start / width)) continue
            val group = ArrayList<Pos>()
            val stack = ArrayDeque<Int>()
            stack.addLast(start)
            seen[start] = true
            while (stack.isNotEmpty()) {
                val i = stack.removeLast()
                val x = i % width
                val y = i / width
                group += Pos(x, y)
                for (dy in -1..1) {
                    for (dx in -1..1) {
                        val nx = x + dx
                        val ny = y + dy
                        if (!state.inBounds(nx, ny) || seen[ny * width + nx]) continue
                        if (member(nx, ny)) {
                            seen[ny * width + nx] = true
                            stack.addLast(ny * width + nx)
                        }
                    }
                }
            }
            groups += group
        }
        return groups
    }

    private fun isLive(state: GameState, player: Player, x: Int, y: Int) =
        state.ownerAt(x, y) == player && !state.isCaptured(x, y)

    /** A point a safe chain may run through: one of [player]'s live dots, or a point out of play. */
    private fun isLink(state: GameState, player: Player, x: Int, y: Int) =
        isLive(state, player, x, y) || state.isDead(x, y)
}
