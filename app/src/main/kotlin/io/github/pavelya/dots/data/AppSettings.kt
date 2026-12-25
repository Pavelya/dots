package io.github.pavelya.dots.data

import dots.engine.GameSettings
import dots.engine.Opening

enum class BoardSize(val points: Int) { SMALL(12), STANDARD(15), LARGE(20) }

/**
 * How a free game ends (decision 0025): a dot budget, as a share of the board's points for each
 * player ([percent]), or [OPEN_ENDED], as on paper, with no limit: a player stops and the
 * opponent ends the game with done.
 */
enum class GameLength(val percent: Int?) { SHORT(15), LONG(30), OPEN_ENDED(null) }

/**
 * How the player places a dot, chosen in Settings (decision 0024), in the order Settings lists
 * them. [key] names the method in the game log, where `cli placing-report` reads it.
 */
enum class PlacingMethod(val key: String) {
    /** Press, drag to the point and lift; the point's row and column show around the finger. The default (decision 0026). */
    DRAG("drag"),

    /** Tap a point to see the preview, tap it again to place the dot. */
    TWO_TAPS("two-taps"),
}

/**
 * Something new on the board that a level's first turn teaches with one guided step
 * (docs/design/rocks-and-pearls.md, "First meeting: one step on 4-1 and on 4-2").
 */
enum class FirstMeeting {
    /** Rocks, on 4-1. */
    ROCKS,

    /** Pearls, on 4-2. */
    PEARLS,
}

/**
 * The board size and game length a 1 vs 1 game starts with. Against the computer and Two players
 * each keep their own, chosen on the mode's step of the 1 vs 1 note (game-screens.md, "1 vs 1: who
 * plays, then the board"); both start at 15 × 15 and Short.
 */
data class FreeSetup(
    val boardSize: BoardSize = BoardSize.STANDARD,
    val length: GameLength = GameLength.SHORT,
) {
    /** Each player's dots, or null for an open-ended game. */
    val dotsPerPlayer: Int? get() = AppSettings.dotsFor(boardSize, length)

    /** A new free game in this setup, starting from four random crosses placed by [seed]. */
    fun gameSettings(seed: Long): GameSettings = GameSettings(
        width = boardSize.points,
        height = boardSize.points,
        dotsPerPlayer = dotsPerPlayer,
        opening = Opening.CROSSES,
        seed = seed,
    )
}

/**
 * What the player chose: in Settings, and each 1 vs 1 mode's board size and game length, chosen
 * on its step of the 1 vs 1 note and remembered for its next game.
 */
data class AppSettings(
    /** Against the computer's board size and game length. */
    val computerSetup: FreeSetup = FreeSetup(),
    /** Two players' board size and game length. */
    val twoPlayerSetup: FreeSetup = FreeSetup(),
    val threatHighlight: Boolean = false,
    /** Sound on or off, from the icon in Pause. Off silences music and sound effects whatever their volumes. */
    val sound: Boolean = true,
    /** The music's volume in Settings, from 0 (silent) to [MAX_VOLUME]. */
    val musicVolume: Int = DEFAULT_VOLUME,
    /** The sound effects' volume in Settings, from 0 (silent) to [MAX_VOLUME]. */
    val effectsVolume: Int = DEFAULT_VOLUME,
    /** Vibration when a dot lands, a ring closes, a bomb goes off and a star is stamped (motion.md, rule 6). */
    val vibration: Boolean = true,
    /** High-contrast pieces on every board (pieces.md, "High contrast"). */
    val highContrast: Boolean = false,
    /**
     * The pale links between touching dots of one side on the game board. Off by default, so the
     * board shows only the dots and the rings of real captures. The tutorial's linking level and
     * the pictures on How to play show links whatever this says.
     */
    val links: Boolean = false,
    /** How a dot is placed (decisions 0024 and 0026). */
    val placing: PlacingMethod = PlacingMethod.DRAG,
    /** True once the player skipped the tutorial's guided steps; replaying the tutorial shows them again (A-06). */
    val tutorialSkipped: Boolean = false,
    /**
     * True once the title page has begun to play, so it shows once in the game's life
     * (docs/design/first-start.md). Closing the game part-way counts.
     */
    val titleShown: Boolean = false,
    /**
     * True once the player has opened the level note, by a tap on the mission note. Until then the
     * level opening ends with a line saying the note brings it back (game-screens.md, "The level note").
     */
    val levelNoteOpened: Boolean = false,
    /**
     * The first meetings whose step the player skipped: Skip on the step that teaches rocks (4-1) or
     * pearls (4-2) hides that step for good (docs/design/rocks-and-pearls.md, "First meeting").
     */
    val meetingsSkipped: Set<FirstMeeting> = emptySet(),
    /**
     * The developer menu's "a year ahead": the daily puzzle's clock runs 365 days on
     * ([PuzzleClock.shiftDays]), since the puzzles start on 1 January 2027. Players never see it.
     */
    val dailyAhead: Boolean = false,
    /**
     * Show ad offers, in Settings, Privacy: the rewarded ad offers after a lost level and at a chest
     * (docs/design/money.md, "Rewarded ads"). On by default; off hides every offer.
     */
    val showAdOffers: Boolean = true,
    /**
     * The developer menu's "Ads as in the EU": Google's consent form treats the phone as in the
     * EEA, so the form can be checked from anywhere. Debug builds only; players never see it.
     */
    val adsInEu: Boolean = false,
) {
    /** The setup [mode]'s next game starts with: Two players' own, or Against the computer's. */
    fun setup(mode: GameMode): FreeSetup = if (mode == GameMode.TWO_PLAYERS) twoPlayerSetup else computerSetup

    /** These settings with [setup] as [mode]'s; the other mode keeps its own. */
    fun withSetup(mode: GameMode, setup: FreeSetup): AppSettings =
        if (mode == GameMode.TWO_PLAYERS) copy(twoPlayerSetup = setup) else copy(computerSetup = setup)

    companion object {
        const val MAX_VOLUME = 100

        /** Both volumes start here, as the Settings wireframe draws them. */
        const val DEFAULT_VOLUME = 70

        /** Each player's dots on a board of [size] for a game of [length]; null when it is open-ended. */
        fun dotsFor(size: BoardSize, length: GameLength): Int? = length.percent?.let { size.points * size.points * it / 100 }
    }
}
