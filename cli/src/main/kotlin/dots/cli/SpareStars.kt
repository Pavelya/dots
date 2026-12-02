package dots.cli

import dots.ai.AiConfig
import dots.ai.SearchAi
import dots.campaign.Campaign
import dots.campaign.Level
import dots.campaign.LevelResult
import dots.campaign.Mission
import dots.campaign.Solver
import dots.campaign.StarMeasure
import dots.campaign.Verdict
import kotlin.math.min

/**
 * `bench spare [games] [level...]`: the levels whose stars count the moves or dots left to spare
 * (`stars: moves`), as a Markdown table for `docs/design/difficulty.md`, "Stars for moves to spare".
 * For each level: the moves the mission allows, the most a pass may use for two and for three stars,
 * the shortest pass the [Solver] proves, the first moves that pass at all and within each star
 * limit, and the share of games in which the weak and the average stand-in ([Person]) earn two and
 * three stars. Two more columns: the moves the average stand-in's passes use most often, against the
 * level's own computer, which may give way sooner than the solver's best defence; and how often
 * someone who plays like the normal step but never reads the mission ([PLAIN]) passes with one star.
 */
internal object SpareStars {
    /** The most moves the solver reads (as `check-levels` does); a longer capture mission is read that far. */
    private const val MOST_MOVES = Solver.MAX_MOVES

    /** Plays like the normal step, as the average stand-in does, but never reads the mission. */
    private val PLAIN: StandIn = { _, random -> SearchAi(AiConfig.NORMAL, random) }

    fun run(games: Int, levels: List<Level>) {
        val chosen = levels.filter { it.stars?.measure == StarMeasure.MOVES }
        println("$games games per level for each stand-in. Moves: what the mission allows (capture) or the player's dots (rescue, target).")
        println("2 and 3 stars: the most moves a pass may use for them. First moves: how many first moves pass against any defence,")
        println("at all and within the 2- and 3-star moves. Weak and average: the share of games earning exactly 2 and 3 stars.")
        println("Average uses: the moves the average stand-in's passes use most often. Plain 1 star: the share of games that someone")
        println("playing like the normal step, without reading the mission, passes with 1 star.")
        println()
        println(
            "| Level | Name | Mission | Moves | 2 stars | 3 stars | Shortest | First moves | Within 2 stars | Within 3 stars " +
                "| Weak 2 | Weak 3 | Average 2 | Average 3 | Average uses | Plain 1 star |",
        )
        println("| --- | --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |")
        for (level in chosen) println(row(level, games))
    }

    /** The moves [level]'s mission allows the player: M in "capture N in M moves", else the player's dots. */
    private fun budget(level: Level): Int = (level.mission as? Mission.Capture)?.moves ?: level.humanDots

    /** The most moves a pass of [level] may use and still earn [stars] stars (2 or 3). */
    private fun limit(level: Level, stars: Int): Int {
        val targets = level.stars!!
        return budget(level) - if (stars == 3) targets.three else targets.two
    }

    private fun row(level: Level, games: Int): String {
        val budget = budget(level)
        val two = limit(level, 2)
        val three = limit(level, 3)
        // The solver reads at most MOST_MOVES moves; a longer capture mission is solved that far.
        val reach = min(budget, MOST_MOVES)
        val solved = Solver(maxMoves = reach).solve(level).takeIf { it.verdict == Verdict.SOLVED }
        val shortest = solved?.shortest
        fun firstMoves(within: Int): String = when {
            shortest == null -> "-"
            within < shortest -> "0"
            within <= reach -> {
                val found = if (within == reach) solved else Solver(maxMoves = within).solve(level)
                found.winningFirstMoves.size.toString()
            }
            // More moves than the solver reads: at least those that pass within its reach.
            else -> "${solved.winningFirstMoves.size}+"
        }
        val weak = Bench.playLevel(level, games, Person.WEAK::player)
        val average = Bench.playLevel(level, games, Person.AVERAGE::player)
        val plain = Bench.playLevel(level, games, PLAIN)
        val uses = average.filter { it.isPassed }.mapNotNull { it.starScore }.groupingBy { budget - it }.eachCount().maxByOrNull { it.value }?.key
        return "| ${level.code} | ${level.name} | ${level.mission.text} | $budget | $two | $three | ${shortest ?: "-"} " +
            "| ${firstMoves(budget)} | ${firstMoves(two)} | ${firstMoves(three)} " +
            "| ${share(weak, 2)} | ${share(weak, 3)} | ${share(average, 2)} | ${share(average, 3)} | ${uses ?: "-"} | ${share(plain, 1)} |"
    }

    private fun share(results: List<LevelResult>, stars: Int): String = "${Math.round(100.0 * results.count { it.stars == stars } / results.size)}%"

    /** The campaign's levels with `stars: moves`. */
    val levels: List<Level> get() = Campaign.levels.filter { it.stars?.measure == StarMeasure.MOVES }
}
