package io.github.pavelya.dots.game

import dots.campaign.Campaign
import dots.campaign.Level
import dots.engine.GameState
import dots.engine.MoveResult
import dots.engine.Player
import dots.engine.Pos

/**
 * The positions of D-35's canvas frames `count-*` (docs/design/canvas/draw.py, `COUNT_GAMES`), and Reef
 * mid-game (`POSITIONS["reef"]`), as
 * games played by the rules from each level's start. Each game is its dots in the order played,
 * the player's and the computer's taking turns as the engine gives them; the scores, captures and
 * counts are the frames'.
 */
internal object CountGames {
    /** A level's game: its [level] and the [moves] in order. */
    class Played(val level: Level, val moves: List<Pos>) {
        /** The position after all the [moves], with the last move's captures. */
        val last: MoveResult
            get() {
                var move = MoveResult(level.newGame(), emptyList())
                for (pos in moves) move = move.state.play(pos)
                return move
            }

        val state: GameState get() = last.state

        /** The [moves] of [player], in order. */
        fun of(player: Player): List<Pos> {
            var state = level.newGame()
            val out = ArrayList<Pos>()
            for (pos in moves) {
                if (state.toMove == player) out += pos
                state = state.play(pos).state
            }
            return out
        }
    }

    private fun points(vararg xy: Int) = xy.toList().chunked(2).map { Pos(it[0], it[1]) }

    /** 2-18, Few Seeds, mid-game: 2 to 1 up, the player to move with 4 dots left, the computer with 6 (canvas frame `count-2-18`). */
    val fewSeedsMid = Played(
        Campaign.level(2, 18),
        points(
            7, 3, 4, 0, 10, 3, 6, 2, 5, 4, 3, 1, 5, 2, 5, 0, 2, 3, 5, 1, 5, 3, 7, 4,
            10, 4, 7, 1, 3, 4, 3, 0, 6, 1, 4, 1, 5, 5, 7, 2, 4, 4, 8, 2, 4, 5, 9, 2,
            9, 5, 6, 3, 6, 0, 2, 1,
        ),
    )

    /** 2-18 after the player's 18th and last dot, 2 to 1 up: the computer still places 3 (canvas frame `count-2-18-out`). */
    val fewSeedsLast = Played(
        Campaign.level(2, 18),
        points(
            7, 3, 3, 0, 6, 0, 3, 1, 6, 5, 1, 1, 4, 5, 2, 0, 10, 4, 1, 2, 6, 4, 7, 1,
            9, 5, 4, 1, 5, 3, 5, 0, 2, 2, 2, 1, 5, 5, 9, 2, 6, 1, 7, 2, 2, 3, 6, 2,
            10, 3, 4, 0, 5, 4, 8, 2, 3, 4, 5, 1, 5, 2, 6, 3, 4, 4, 7, 4, 7, 5,
        ),
    )

    /** 4-18, Reef, after the player's 19th and last dot, 3 to 1 up: the computer still places 10 (canvas frame `count-4-18-out`). */
    val reefLast = Played(
        Campaign.level(4, 18),
        points(
            11, 10, 5, 11, 4, 8, 5, 9, 8, 7, 2, 8, 8, 8, 10, 8, 2, 9, 11, 11, 8, 9, 10, 11,
            7, 8, 10, 5, 10, 2, 9, 12, 4, 11, 9, 6, 5, 8, 11, 9, 9, 8, 10, 7, 6, 9, 3, 7,
            7, 9, 8, 11, 9, 7, 3, 8, 6, 11, 9, 5, 8, 10, 9, 11, 12, 10, 7, 10, 5, 10, 8, 4,
            5, 12,
        ),
    )

    /**
     * 4-18, Reef, mid-game, red to move, 3 to 1 up with 8 dots left against 17 (canvas frames `game-reef`
     * and `level-note-4-18`): red's ring round the open hole and a blue dot, its small ring round a blue dot
     * on a pearl, and blue's ring over a rock.
     */
    val reefMid = Played(
        Campaign.level(4, 18),
        points(
            3, 7, 11, 3, 5, 8, 8, 5, 8, 6, 3, 6, 11, 1, 2, 8, 8, 4, 1, 7, 12, 2, 5, 7,
            7, 5, 3, 8, 12, 3, 4, 7, 9, 5, 2, 6, 10, 2, 7, 4, 11, 4, 12, 4,
        ),
    )

    /** Boss 2-20, the Mole, mid-game: 2 to 1 up, the player to move with 4 dots left, the boss with 5 turns (canvas frame `count-2-20`). */
    val moleMid = Played(
        Campaign.level(2, 20),
        points(
            4, 3, 7, 4, 8, 5, 6, 4, 5, 5, 4, 4, 3, 6, 9, 4, 8, 2, 2, 5, 8, 6, 6, 5,
            4, 5, 1, 4, 6, 7, 6, 3, 2, 2, 1, 3, 5, 3, 7, 5, 8, 7, 4, 6, 8, 4, 5, 6,
            8, 3, 3, 2, 7, 3, 9, 5, 5, 4, 4, 2, 10, 4, 5, 7, 7, 6, 3, 5, 9, 6,
        ),
    )

    /** 1-11, equal dots, mid-game: 2 to 0 up, both sides with 3 left (canvas frame `count-1-11`). */
    val firstGameMid = Played(
        Campaign.level(1, 11),
        points(
            2, 4, 5, 4, 3, 5, 1, 5, 5, 5, 3, 6, 4, 5, 2, 5, 2, 6, 4, 2, 5, 3, 5, 2,
            6, 4, 4, 6,
        ),
    )

}
