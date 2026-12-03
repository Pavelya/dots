package dots.engine

/**
 * A side. [symbol] is its dot in maps and board printouts; [bonusSymbol] is its dot on a bonus
 * point (a pearl), so a map can start a dot there.
 */
enum class Player(val symbol: Char, val bonusSymbol: Char) {
    RED('R', 'P'),
    BLUE('B', 'Q');

    val opponent: Player get() = if (this == RED) BLUE else RED

    internal val code: Byte get() = (ordinal + 1).toByte()
}

/** An intersection of the grid; (0, 0) is the top-left corner, x grows right, y grows down. */
data class Pos(val x: Int, val y: Int)
