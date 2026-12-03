package dots.campaign

import dots.engine.Booster
import dots.engine.GameState
import dots.engine.Player

/**
 * What a level's stars count, when the level ends. Higher is better for each. [Stars.problem]
 * says which missions each one fits.
 */
enum class StarMeasure(val text: String) {
    /** Margin of victory: the player's score minus the computer's, a dot on a bonus point counting 2. */
    MARGIN("margin"),

    /**
     * Moves to spare: in "capture N in M moves", the moves left of M; in the other missions, the
     * dots the player has not placed. For missions that end the moment they pass.
     */
    MOVES("moves"),

    /** Dots saved: the player's dots on the map at the start (`R`) that are not captured. */
    SAVED("saved"),

    /**
     * Boosters unused: the level's full allowance, all kinds together, less the level's own
     * boosters used in this game. Those used on earlier attempts, which the game starts without,
     * never count (decision 0040). Boosters given on top of the level's own (a gift) or brought by
     * the player do not count either: they are used first. A booster from a rewarded ad is used
     * last and counts as one of the level's own, so using it costs the same (decision 0030).
     */
    BOOSTERS("boosters"),
}

/**
 * A level's star targets. Passing the level earns one star; a [measure] count of [two] or more
 * earns two, and of [three] or more earns three.
 */
data class Stars(val measure: StarMeasure, val two: Int, val three: Int) {
    init {
        require(two >= 1 && three > two) { "the three-star score must be higher than the two-star score, both 1 or more" }
    }

    /** The words a level file uses for it. */
    val text: String get() = "${measure.text} $two $three"

    /** The stars earned by passing a level with a count of [score]. */
    fun earned(score: Int): Int = when {
        score >= three -> MAX
        score >= two -> 2
        else -> 1
    }

    /**
     * Why these targets do not fit a level with [mission], [map], [dotsPerPlayer] and [boosters],
     * or null if they fit: the measure must vary between passes, two stars must ask for more than
     * every pass gets, and three stars must be within reach.
     */
    fun problem(mission: Mission, map: LevelMap, dotsPerPlayer: Int, boosters: Map<Booster, Int>): String? {
        val what = "stars for '${measure.text}'"
        return when (measure) {
            StarMeasure.MARGIN -> {
                val least = when (mission) {
                    Mission.Win, is Mission.WinWithFewerDots -> 1
                    is Mission.WinBy -> mission.margin
                    else -> null
                }
                if (least != null && two <= least) {
                    "every pass of '${mission.text}' already has a margin of $least, so $what must ask for more than $least"
                } else {
                    null
                }
            }
            StarMeasure.MOVES -> {
                val most = when (mission) {
                    is Mission.Capture -> mission.moves - 1
                    is Mission.Rescue, is Mission.Target -> dotsPerPlayer - 1
                    else -> return "$what fit only capture, rescue and target, the missions that end the moment they pass"
                }
                if (three > most) "at most $most moves can be left to spare, fewer than the $three that $what ask for" else null
            }
            StarMeasure.SAVED -> {
                val dots = map.dots(Player.RED).size
                when {
                    mission is Mission.Survive -> "$what do not fit '${mission.text}': losing a dot fails it, so every pass saves them all"
                    three > dots -> "the map has $dots of the player's dots, fewer than the $three that $what ask for"
                    else -> null
                }
            }
            StarMeasure.BOOSTERS -> {
                val total = boosters.values.sum()
                if (three > total) "the level allows $total boosters, fewer than the $three that $what ask for" else null
            }
        }
    }

    companion object {
        /** The most stars a level gives. */
        const val MAX = 3
    }
}

/**
 * How a level game ended: where its mission stands, the [stars] earned (0 when the mission is not
 * passed) and the [starScore] they were judged on, which is null when the level has no star
 * targets. A game that used a rewarded ad's booster earns 1 star whatever its [starScore], except
 * on levels whose stars count the boosters left ([Level.result]).
 */
data class LevelResult(val status: MissionStatus, val stars: Int, val starScore: Int?) {
    val isPassed: Boolean get() = status.outcome == Outcome.PASSED
}

/**
 * What [stars]'s measure counts for [level] in [state], where [ad] is the booster a rewarded ad gave,
 * if any, and [spent] the level's own boosters the game started without.
 */
internal fun count(stars: Stars, level: Level, state: GameState, ad: Booster?, spent: Map<Booster, Int>): Int = when (stars.measure) {
    StarMeasure.MARGIN -> state.score(level.human) - state.score(level.computer)
    StarMeasure.MOVES -> when (val mission = level.mission) {
        is Mission.Capture -> (mission.moves - state.movesMade(level.human)).coerceAtLeast(0)
        else -> state.dotsLeft(level.human) ?: 0
    }
    StarMeasure.SAVED -> level.map.dots(Player.RED).count { !state.isCaptured(it) }
    // Of each kind, the game had the level's own left after earlier attempts and the ad's, used
    // after any gift or brought ones: what it has fewer of now is what this game used of them.
    // Using the ad's as well as all the level's own of its kind takes one off the other kinds.
    StarMeasure.BOOSTERS -> {
        val own = level.boostersLeft(spent)
        val used = own.entries.sumOf { (booster, count) ->
            (count + (if (booster == ad) 1 else 0) - state.boostersLeft(level.human, booster)).coerceAtLeast(0)
        }
        (level.boosters.values.sum() - used).coerceAtLeast(0)
    }
}

/**
 * The star counter's numbers ([Level.starsInReach]): the most [stars] still in reach, and the moves
 * or dots still allowed for them, [more]; 0 for one star, which has no limit.
 */
data class StarReach(val stars: Int, val more: Int)
