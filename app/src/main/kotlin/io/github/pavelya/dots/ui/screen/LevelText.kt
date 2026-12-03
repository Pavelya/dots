package io.github.pavelya.dots.ui.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import dots.campaign.Level
import dots.campaign.Mission
import dots.campaign.MissionStatus
import dots.campaign.Outcome
import dots.campaign.Reason
import dots.campaign.SpecialRule
import dots.campaign.StarMeasure
import dots.campaign.StarReach
import dots.campaign.Stars
import dots.campaign.Strength
import dots.engine.Booster
import io.github.pavelya.dots.R

/*
 * The words the Level card, the level opening, the mission note and Result use for a level: its
 * mission, star targets, boss rule and how it ended. The engine gives the numbers (dots.campaign);
 * these turn them into sentences.
 */

@Composable
private fun dots(n: Int) = pluralStringResource(R.plurals.count_dots, n, n)

@Composable
private fun moves(n: Int) = pluralStringResource(R.plurals.count_moves, n, n)

/** The mission in one line: "Capture 2 dots in 5 moves". */
@Composable
fun missionText(mission: Mission): String = when (mission) {
    Mission.Win -> stringResource(R.string.mission_win)
    is Mission.WinBy -> stringResource(R.string.mission_win_by, dots(mission.margin))
    is Mission.WinWithFewerDots -> stringResource(R.string.mission_win_fewer, dots(mission.dots))
    is Mission.Capture -> stringResource(R.string.mission_capture, dots(mission.dots), moves(mission.moves))
    is Mission.Survive -> stringResource(R.string.mission_survive, moves(mission.moves))
    is Mission.Rescue -> stringResource(R.string.mission_rescue)
    is Mission.Target -> stringResource(R.string.mission_target)
}

/** True for the missions won on the score: win, win by N, win with fewer dots. */
private val Mission.isWin: Boolean get() = this == Mission.Win || this is Mission.WinBy || this is Mission.WinWithFewerDots

/** How the computer plays, after its name: "plays sharp". */
@Composable
fun strengthText(strength: Strength): String = stringResource(
    when (strength) {
        Strength.BEGINNER -> R.string.strength_beginner
        Strength.EASY -> R.string.strength_easy
        Strength.STEADY -> R.string.strength_steady
        Strength.NORMAL -> R.string.strength_normal
        Strength.HARD -> R.string.strength_hard
        Strength.EXPERT -> R.string.strength_expert
    },
)

/** The computer's head start, after its name: "starts 6 dots ahead". */
@Composable
fun headStartText(level: Level): String {
    val n = level.headStart
    return when {
        n > 0 -> pluralStringResource(R.plurals.level_ahead, n, n)
        n < 0 -> pluralStringResource(R.plurals.level_behind, -n, -n)
        else -> stringResource(R.string.level_even)
    }
}

/**
 * The head start as a sentence, for the level opening: "The computer starts 6 dots ahead." Where
 * the computer has more dots than the player ([computerDots]), the sentence starts with them: "The
 * computer has 20 dots and starts level with you." (game-screens.md, "The computer's dots left").
 */
@Composable
fun headStartSentence(level: Level): String {
    val n = level.headStart
    val dots = computerDots(level)
    return when {
        dots != null && n > 0 -> pluralStringResource(R.plurals.opening_has_ahead, n, dots, n)
        dots != null && n < 0 -> pluralStringResource(R.plurals.opening_has_behind, -n, dots, -n)
        dots != null -> pluralStringResource(R.plurals.opening_has_even, dots, dots)
        n > 0 -> pluralStringResource(R.plurals.opening_ahead, n, n)
        n < 0 -> pluralStringResource(R.plurals.opening_behind, -n, -n)
        else -> stringResource(R.string.opening_even)
    }
}

/** The computer's dots where it has more than the player ("Win with only 18 dots"); null where both have the same. */
fun computerDots(level: Level): Int? = level.dotsPerPlayer.takeIf { it > level.humanDots }

/** On the Level card, under the computer's head start, where it has more dots than the player: "has 28 dots". */
@Composable
fun computerDotsText(level: Level): String? = computerDots(level)?.let { pluralStringResource(R.plurals.level_has_dots, it, it) }

/** A boss's rule as a sentence. */
@Composable
fun ruleText(rule: SpecialRule): String = when (rule) {
    is SpecialRule.DoubleMove -> pluralStringResource(R.plurals.rule_double_move, rule.every, rule.every)
    is SpecialRule.Fortress -> pluralStringResource(R.plurals.rule_fortress, rule.dots, rule.dots)
    SpecialRule.TwoGroups -> stringResource(R.string.rule_two_groups)
}

@Composable
fun boosterName(booster: Booster): String = stringResource(
    when (booster) {
        Booster.WALL -> R.string.booster_wall
        Booster.HINT -> R.string.booster_hint
        Booster.BOMB -> R.string.booster_bomb
        Booster.DOUBLE_DOT -> R.string.booster_double_dot
        Booster.UNDO -> R.string.booster_undo
    },
)

/** The count a star measure reaches, as a phrase: "a lead of 5 dots" is built from "5 dots". */
@Composable
private fun measured(measure: StarMeasure, score: Int): String = when (measure) {
    StarMeasure.MARGIN -> dots(score.coerceAtLeast(0))
    StarMeasure.MOVES -> dots(score)
    StarMeasure.SAVED -> dots(score)
    StarMeasure.BOOSTERS -> pluralStringResource(R.plurals.count_boosters, score, score)
}

/** True on a level whose stars count moves ("capture N in M moves"), not dots. */
private val Level.starsCountMoves: Boolean get() = mission is Mission.Capture

/**
 * What earns [stars] stars on the Level card. One star is the mission itself; two and three are
 * the level's targets, which name the dots or moves to use (game-screens.md, "Star targets"):
 * "Win by 4 dots", "Using 3 dots or fewer", "In 2 moves or fewer".
 */
@Composable
fun starTargetText(level: Level, stars: Int): String {
    val targets = level.stars
    if (stars <= 1 || targets == null) return missionText(level.mission)
    level.starLimit(stars)?.let { limit ->
        return pluralStringResource(if (level.starsCountMoves) R.plurals.target_in_moves else R.plurals.target_using_dots, limit, limit)
    }
    val amount = measured(targets.measure, if (stars == 2) targets.two else targets.three)
    return when (targets.measure) {
        StarMeasure.MARGIN -> if (level.mission.isWin) stringResource(R.string.mission_win_by, amount) else stringResource(R.string.target_lead, amount)
        StarMeasure.SAVED -> stringResource(R.string.target_saved, amount)
        else -> stringResource(R.string.target_boosters, amount)
    }
}

/** A star score as Result says it: "3 dots used", "a lead of 5 dots". */
@Composable
fun starScoreText(level: Level, score: Int): String {
    val measure = level.stars?.measure ?: return ""
    level.starBudget?.let { budget ->
        val used = budget - score
        return pluralStringResource(if (level.starsCountMoves) R.plurals.score_moves_used else R.plurals.score_dots_used, used, used)
    }
    val amount = measured(measure, score)
    return when (measure) {
        StarMeasure.MARGIN -> stringResource(R.string.score_lead, amount)
        StarMeasure.SAVED -> stringResource(R.string.score_saved, amount)
        else -> stringResource(R.string.score_boosters, amount)
    }
}

/** One, two or three stars, as words: "Three stars". */
@Composable
fun starWords(stars: Int): String = stringArrayResource(R.array.star_words)[stars.coerceIn(1, Stars.MAX) - 1]

/**
 * Result's line for the next star, below three (game-screens.md, "Star targets"): "Three stars:
 * using 3 dots or fewer". After a rescue passed because the dots ran out, it says how: "Two stars:
 * join it to the edge using 4 dots or fewer".
 */
@Composable
fun nextStarText(level: Level, earned: Int, ranOut: Boolean): String {
    val next = earned + 1
    val target = starTargetText(level, next).replaceFirstChar { it.lowercase() }
    return stringResource(if (ranOut) R.string.result_next_star_join else R.string.result_next_star, starWords(next), target)
}

/**
 * The star counter's words for TalkBack: "Three stars: using 2 more dots or fewer", then "One star
 * left", and at the end "Three stars earned" ([earned]).
 */
@Composable
fun starCounterText(level: Level, reach: StarReach, earned: Int?): String = when {
    earned != null -> stringResource(R.string.star_counter_earned, starWords(earned))
    reach.more == 0 -> stringResource(R.string.star_counter_one_left)
    else -> pluralStringResource(
        if (level.starsCountMoves) R.plurals.star_counter_moves else R.plurals.star_counter_dots,
        reach.more,
        reach.more,
        starWords(reach.stars),
    )
}

/** True when a rescue passed because the dots ran out, not because the dot reached the edge. */
fun ranOut(level: Level, status: MissionStatus): Boolean =
    level.mission is Mission.Rescue && status.outcome == Outcome.PASSED && status.reason == Reason.GAME_OVER

/**
 * How many captures a failed level missed by, for the missions that count captures (capture and
 * the win missions); null for the others.
 */
fun missedBy(level: Level, status: MissionStatus): Int? = when (val mission = level.mission) {
    is Mission.Capture -> (mission.dots - status.captured).coerceAtLeast(1)
    Mission.Win, is Mission.WinWithFewerDots -> (1 - (status.captured - status.lost)).coerceAtLeast(1)
    is Mission.WinBy -> (mission.margin - (status.captured - status.lost)).coerceAtLeast(1)
    else -> null
}

/** Why a level failed, in one line: "Missed by 1 capture". */
@Composable
fun failureText(level: Level, status: MissionStatus): String {
    missedBy(level, status)?.let { return pluralStringResource(R.plurals.result_missed_by, it, it) }
    return stringResource(
        when (status.reason) {
            Reason.LOST_A_DOT -> R.string.result_lost_a_dot
            Reason.DOT_CAPTURED -> R.string.result_dot_captured
            Reason.TARGET_SAFE -> R.string.result_target_safe
            else -> R.string.result_target_missed
        },
    )
}
