package io.github.pavelya.dots.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dots.ai.Ai
import dots.ai.Danger
import dots.ai.Hints
import dots.campaign.CampaignMap
import dots.campaign.Level
import dots.campaign.LevelRecord
import dots.campaign.MissionStatus
import dots.campaign.Progress
import dots.campaign.Strength
import dots.campaign.Tutorial
import dots.daily.DailyAttempt
import dots.daily.DailyProgress
import dots.daily.DailyPuzzle
import dots.daily.DailyRecord
import dots.campaign.Outcome as MissionOutcome
import dots.engine.Action
import dots.engine.Booster
import dots.engine.Game
import dots.engine.GameRecord
import dots.engine.GameState
import dots.engine.Grounding
import dots.engine.MoveResult
import dots.engine.Player
import dots.engine.Pos
import dots.engine.areas
import dots.log.GameLogEntry
import dots.log.Outcome
import io.github.pavelya.dots.analytics.Analytics
import io.github.pavelya.dots.analytics.Events
import io.github.pavelya.dots.data.CampaignJournal
import io.github.pavelya.dots.data.DailyEnd
import io.github.pavelya.dots.data.DailyJournal
import io.github.pavelya.dots.data.GameJournal
import io.github.pavelya.dots.data.LevelEnd
import io.github.pavelya.dots.data.PlacingMethod
import io.github.pavelya.dots.data.UsedBoosters
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** Everything the game screen draws, as one immutable value. */
data class GameUiState(
    val state: GameState,
    val preview: Pos? = null,
    val lastMove: Pos? = null,
    /** True while the computer is choosing its move; taps are ignored meanwhile. */
    val thinking: Boolean = false,
    val canUndo: Boolean = false,
    val vsComputer: Boolean = false,
    /** Groups close to capture, for both players; empty unless the threat highlight is on. */
    val dangers: List<Danger> = emptyList(),
    /** The computer's face and speech bubble; null between two people. */
    val opponent: OpponentLook? = null,
    /** How strong the computer plays, for its face; null between two people. */
    val strength: Strength? = null,
    /** True once the game is over: no move is left or, in a campaign level, its mission is decided. */
    val isOver: Boolean = state.isOver,
    /** The campaign level being played; null in free play, between two people and in the daily puzzle. */
    val level: Level? = null,
    /** The daily puzzle being played; null in every other mode. */
    val daily: DailyPuzzle? = null,
    /** Where the level's or the daily puzzle's mission stands; null in free play and between two people. */
    val mission: MissionStatus? = null,
    /** A finished level's end, once its stars are saved; Result opens then. Null until then, and outside the campaign. */
    val levelEnd: LevelEnd? = null,
    /** A finished daily attempt's end, once it is saved; Result opens then. Null until then, and outside the daily puzzle. */
    val dailyEnd: DailyEnd? = null,
    /** True before the game's first action: a level then opens by showing its mission. */
    val fresh: Boolean = false,
    /** Counts the games played on this screen, so that each new one opens afresh. */
    val round: Int = 0,
    /**
     * The tutorial's guided step (A-06): what to do now and the point to tap. Null outside the
     * tutorial's levels, once the player skipped it, and at the end. On the computer's turn the
     * last step stays, without a point.
     */
    val guide: Tutorial.Step? = null,
    /**
     * True for the whole of a tutorial level whose steps are not skipped: the board is laid out for
     * the step note, whether or not a step shows at the moment.
     */
    val guided: Boolean = false,
    /** True for a practice game, such as a replay of the tutorial: its end changes no campaign progress. */
    val practice: Boolean = false,
    /** True for a free game with no dot limit: it ends when a player stops and the other is done (decision 0025). */
    val openEnded: Boolean = false,
    /** True when the side to move may stop now: an open-ended game, a person's turn, before anyone stopped. */
    val canStop: Boolean = false,
    /**
     * True when a person collects after the other side stopped: they place as many dots as they
     * like, then end the game with done.
     */
    val collecting: Boolean = false,
    /** True while Stop's note asks the side to move whether to stop; the board takes no dots meanwhile. */
    val askingStop: Boolean = false,
    /**
     * The dots circled in dashed rings: on Stop's note the asking side's, after a stop the stopper's,
     * that can still be captured ([Grounding.exposed], the engine's own test). Empty otherwise.
     */
    val openDots: List<Pos> = emptyList(),
    /** The stop just made, for the screen to play; null in a new game and after an undo takes it back. */
    val stopMoment: StopMoment? = null,
    /**
     * The campaign's boosters the player may use now (A-05): on their turn, while the computer is
     * not thinking and no booster preview is open. Empty outside the campaign.
     */
    val usable: Set<Booster> = emptySet(),
    /** The booster preview, while one is open over the board; null otherwise. */
    val aim: BoosterAim? = null,
    /** The point a Hint showed, circled until the player's dot lands; null otherwise. */
    val hint: Pos? = null,
    /** After a Double dot, the dots the player still places this turn: 2, then 1. Null otherwise. */
    val doubleDots: Int? = null,
    /** The dot that has just landed, for the screen to play its moment (motion.md); null after an undo, a booster or a new game. */
    val moment: BoardMoment? = null,
    /** The booster just used, for the screen to play its effect (motion.md, "Boosters"); null once a dot lands, after free play's undo and in a new game. */
    val booster: BoosterMoment? = null,
    /**
     * The dot whose row and column the edge marks show: the computer's last dot until the player's
     * next dot lands, or between two people the last dot (motion.md, "The computer's move").
     */
    val edgeMarks: Pos? = null,
    /** Once the game is over, its captured areas in the order they were captured; they light up in turn. */
    val captureOrder: List<CapturedArea> = emptyList(),
    /** Once the game is over, the computer's look before the end: it changes as the result note comes up. */
    val opponentInPlay: OpponentLook? = null,
    /**
     * The dots of the boss's turn of two dots, numbered 1 and 2 on the board (the wireframes' "Boss
     * turn"): from its first dot until the player's next dot or booster. Empty otherwise and at the end.
     */
    val bossDots: List<Pos> = emptyList(),
    /**
     * The booster a rewarded ad gave for the next attempt at this level (decision 0030), once the
     * player has watched it on Result: Retry then plays with it. Null before an ad; gone once the
     * next game starts, and when the player leaves the level.
     */
    val adForRetry: Booster? = null,
    /** The booster a rewarded ad gave this game, if it was started with one ([LevelRecord.ad]). */
    val adInPlay: Booster? = null,
    /**
     * In a level, once the player has placed their last dot and the game goes on with the computer
     * still to place 2 or more: how many it places then, a turn of two counted as two
     * ([GameState.dotsToPlace]). The out-of-dots note says so in the tool bar's place (game-screens.md,
     * "The computer's dots left"). It stays to the end, so the note leaves with the end of the game.
     * Null otherwise, also when the game ends at the player's last dot.
     */
    val outOfDots: Int? = null,
) {
    /** True when Result can open: the game is over and, in a level or the daily puzzle, its end is saved. */
    val showsResult: Boolean get() = isOver && (level == null || levelEnd != null) && (daily == null || dailyEnd != null)
}

/**
 * An open booster preview (docs/design/flows.md, "Booster preview"): the [booster], the [point]
 * chosen for it, and what the board shows of it. Wall and Bomb need a point; the others have none.
 */
data class BoosterAim(
    val booster: Booster,
    /** The chosen point, or the point under the finger while it drags; null until one is chosen. */
    val point: Pos? = null,
    /** The points it may be aimed at; empty for a booster without a point. */
    val targets: List<Pos> = emptyList(),
    /** The bomb's plus of 5 points around [point], on the board. */
    val plus: List<Pos> = emptyList(),
    /** The pieces it would take away: the bomb's hits, or the turn Undo takes back. */
    val gone: List<Pos> = emptyList(),
    /** The captured areas the bomb would break (decision 0042), each by its points. */
    val breaks: List<Set<Pos>> = emptyList(),
) {
    /** True once Confirm can apply it: it has its point, or needs none. */
    val ready: Boolean get() = point != null || !needsPoint(booster)

    companion object {
        fun needsPoint(booster: Booster): Boolean = booster == Booster.WALL || booster == Booster.BOMB
    }
}

/**
 * Holds one game and turns screen events into game actions. The screen sends events ([onTap],
 * [aim], [release], [undo], [askStop], [cancelStop], [stop], [done], [playAgain], and for boosters
 * [chooseBooster], [confirmBooster] and [cancelBooster]) and draws [ui]; all rules are the engine's.
 *
 * A game is described by a [GameLogEntry]: a new one, or the saved one when the app was closed
 * mid-game (its moves are replayed). Every change is reported to the [journal], which saves it
 * and logs the game once it is over. A campaign level's game ends as soon as its mission is
 * decided; its stars and failures then go to the [campaign], and Result opens once they are saved.
 * A daily attempt likewise ends when its mission is decided; it goes to [daily], which counts the
 * streak, and Result opens once it is saved. The daily puzzle has no undo and no boosters.
 *
 * Against the computer the human is red and moves first. The computer thinks on
 * [computerDispatcher], never on the main thread, and its thinking is cancelled by undo, a new
 * game, or leaving the screen. It answers after at least [replyDelayMillis], so the player sees
 * their own dot land before the reply, and not before the player's capture has played out
 * ([holdFor], motion.md, rule 2). When the player is out of dots and the computer still has
 * several to place ([GameUiState.outOfDots]), its dots come [lastDotsMillis] apart, the first that
 * long after the player's last dot has played out; a [hurry] brings the next one [hurriedMillis]
 * later (motion.md, "Out of dots").
 *
 * While Pause or the level note is open the game waits ([hold]): the board takes no touches, and a
 * computer move that comes due waits, then lands [afterHoldMillis] after the hold ends, so the
 * player sees the board before it changes (game-screens.md, "The level note").
 *
 * Each dot that lands comes with a [BoardMoment] for the screen to animate.
 *
 * @param start the game to play: new, or resumed
 * @param nextGame the game "play again" starts (a fresh seed every time; the same level again, or
 *   a free game with the same setup)
 * @param computerFor the computer opponent of a game, or null for two players on one phone
 * @param clock the time now in milliseconds, for the log
 * @param placing how dots are placed now, for the log: the game log records the method with the
 *   touches and dots it took, so that `cli placing-report` can compare methods (A-13)
 * @param hintFor the Hint booster's point for a position of the level being played (null outside
 *   the campaign), found on [computerDispatcher]: in a level, the move that serves its mission
 * @param progress the player's progress as last read, for a new game of a level: the level's own
 *   boosters left (decision 0040) and the player's own (decision 0027); a game reports the
 *   boosters it uses to [campaign]
 * @param daily where a daily attempt's end is saved
 * @param analytics where the game reports a level's end, each booster used and a daily attempt's
 *   end, as they happen (decision 0033); a finished game opened again (View result) reports
 *   nothing. Level starts are reported by the [journal].
 * @param holdFor how long the screen plays the player's move, in ms: the computer answers no sooner
 * @param lastDotsMillis how far apart the computer's last dots land once the player is out of dots
 * @param hurriedMillis how soon the next of those dots lands after a [hurry]
 * @param afterHoldMillis how soon after a [hold] ends a computer move that came due meanwhile lands
 */
class GameViewModel(
    start: GameLogEntry,
    private val nextGame: () -> GameLogEntry,
    private val computerFor: (GameLogEntry) -> Ai?,
    private val journal: GameJournal? = null,
    private val campaign: CampaignJournal? = null,
    private val computerDispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val replyDelayMillis: Long = 500,
    private val clock: () -> Long = System::currentTimeMillis,
    private val placing: () -> PlacingMethod = { PlacingMethod.TWO_TAPS },
    private val hintFor: (GameState, Level?) -> Action.Hint? = { state, level -> if (level != null) level.hint(state) else Hints.hint(state) },
    private val progress: () -> Progress = { Progress.NONE },
    private val daily: DailyJournal? = null,
    private val analytics: Analytics = Analytics.NONE,
    private val holdFor: (MoveResult) -> Long = { 0L },
    private val lastDotsMillis: Long = 1_000,
    private val hurriedMillis: Long = 300,
    private val afterHoldMillis: Long = 500,
) : ViewModel() {
    val human: Player = Player.RED

    private var entry = start
    private var game = Game.from(start.record)
    private var computer: Ai? = computerFor(start)
    private var thinking: Job? = null
    private var levelEnd: LevelEnd? = null
    private var dailyEnd: DailyEnd? = null
    private var round = 0

    /** When the game last changed (or was opened), to add up the time spent playing. */
    private var lastActive = clock()

    /**
     * The point last chosen in the booster preview. While a finger drags, the preview follows it;
     * lifting it off a target comes back here (A-05).
     */
    private var chosen: Pos? = null

    /** True once the player skipped the tutorial's guided steps on this screen. */
    private var skipped = false

    /**
     * The last guided step for the position itself, with no dot shown: on the computer's turn it
     * stays, without its point.
     */
    private var shownGuide: Tutorial.Step? = null

    /** The boosters this game last reported as used ([reportSpent]). */
    private var spentReported: UsedBoosters = UsedBoosters.NONE

    /** The last dot's moment, and how many dots have landed on this screen. */
    private var moment: BoardMoment? = null
    private var moments = 0

    /** The booster just used, for its effect; see [GameUiState.booster]. */
    private var boosterMoment: BoosterMoment? = null

    /** True while Stop's note is open; see [GameUiState.askingStop]. */
    private var askingStop = false

    /** The last stop; see [GameUiState.stopMoment]. */
    private var stopMoment: StopMoment? = null

    /** The dot the edge marks show; see [GameUiState.edgeMarks]. */
    private var edgeMarks: Pos? = null

    /** The dots of the boss's last turn of two; see [GameUiState.bossDots]. */
    private var bossDots: List<Pos> = emptyList()

    /** The booster an ad gave for the next attempt; see [GameUiState.adForRetry]. */
    private var adForRetry: Booster? = null

    /** The captured areas in the order they were captured, worked out once the game is over. */
    private var captureOrder: List<CapturedArea>? = null

    /** The dots the computer places after the player's last; see [GameUiState.outOfDots]. */
    private var outOfDots: Int? = null

    /** Completed by [hurry]: the computer's next dot, while it places its last ones, then lands sooner. */
    private var hurried: CompletableDeferred<Unit>? = null

    /** True while the game waits for Pause or the level note ([hold]). */
    private val held = MutableStateFlow(false)

    /** Runs for [afterHoldMillis] once a [hold] ends; the computer's move lands after it. */
    private var settling: Job? = null

    /**
     * The last moment ([BoardMoment.id] or [BoosterMoment.id]) whose sounds the screen has played.
     * It lives as long as the game, so the screen, drawn again after Rules, plays none twice.
     */
    var heard: Int = 0

    /** How often the human took a move back in this game. */
    val undoCount: Int get() = entry.undos

    /** The campaign level being played, or null. */
    private val level: Level? get() = (entry.record as? LevelRecord)?.level

    /** The daily puzzle being played, or null. */
    private val puzzle: DailyPuzzle? get() = (entry.record as? DailyRecord)?.puzzle

    private val _ui = MutableStateFlow(snapshot(lastMove = lastPlaced()))
    val ui: StateFlow<GameUiState> = _ui.asStateFlow()

    init {
        // A resumed level may have been closed before the boosters it used, or its stars, were saved.
        reportSpent(resumed = true)
        if (game.isOver) levelOver()
        letComputerMove() // a resumed game may have been closed while the computer was to move
    }

    /**
     * A tap on board point [point], or off the board when null, placing by two taps ([Placement]):
     * the first shows the preview, a second on the same point places the dot.
     */
    fun onTap(point: Pos?) {
        if (!humanToMove()) return
        if (_ui.value.aim != null) return aimAt(point, lifted = true)
        touched()
        val result = Placement.onTap(_ui.value.preview, point) { game.state.isLegal(it) }
        val placed = result.placed
        if (placed == null) {
            showPreview(result.preview)
        } else {
            put(placed)
        }
    }

    /**
     * A finger is down over [point], or off the board when null: the preview follows it, on a
     * playable point only. Placing methods that place on release send this while the finger moves;
     * it is not a touch of its own.
     */
    fun aim(point: Pos?) {
        if (!humanToMove()) return
        if (_ui.value.aim != null) return aimAt(point, lifted = false)
        val preview = point?.takeIf { game.state.isLegal(it) }
        if (preview != _ui.value.preview) showPreview(preview)
    }

    /**
     * A touch that ends asking for a dot at [point]: it is placed if the point is playable. Null,
     * or an unplayable point, places nothing and clears the preview (the finger was lifted off the
     * board, or too early).
     */
    fun release(point: Pos?) {
        if (!humanToMove()) return
        if (_ui.value.aim != null) return aimAt(point, lifted = true)
        touched()
        if (point == null || !game.state.isLegal(point)) {
            showPreview(null)
        } else {
            put(point)
        }
    }

    private fun showPreview(preview: Pos?) {
        _ui.value = _ui.value.copy(preview = preview, guide = guideFor(game.state, preview))
    }

    /** True when a touch on the board may place a dot: not while the computer thinks, Stop's note asks, or after the end. */
    private fun humanToMove(): Boolean = canAct() && !askingStop

    /** True when the person to move may act: not while the computer thinks, the game waits ([hold]), or after the end. */
    private fun canAct(): Boolean =
        !_ui.value.thinking && !held.value && !game.isOver && (computer == null || game.state.toMove == human)

    /** Counts a touch on the board for the log; it is saved with the next move. */
    private fun touched() {
        entry = entry.copy(touches = entry.touches + 1)
    }

    private fun put(point: Pos) {
        val before = _ui.value
        val mover = game.state.toMove
        val move = game.apply(Action.Place(point))
        entry = entry.copy(placed = entry.placed + 1)
        bossDots = emptyList()
        changed()
        landed(before, point, mover, move)
        letComputerMove(after = move)
    }

    /**
     * Shows the position after [dot], placed by [by] in [move], with its moment: what the screen
     * showed [before] it is what the moment starts from.
     */
    private fun landed(before: GameUiState, dot: Pos, by: Player, move: MoveResult) {
        val announced = computer == null || by != human
        val marksGone = edgeMarks
        edgeMarks = if (announced) dot else null
        boosterMoment = null
        val shown = snapshot(lastMove = dot, captured = move, aim = null, landing = null)
        val known = before.dangers.map(ThreatMark::of).toSet()
        val fresh = shown.dangers.map(ThreatMark::of).filter { it !in known }.toSet()
        moment = BoardMoment(
            id = ++moments,
            dot = dot,
            by = by,
            announced = announced,
            captures = move.captures,
            pinholeBefore = before.lastMove,
            marksGone = marksGone?.takeIf { it != edgeMarks },
            freshThreats = fresh,
            missionBefore = before.mission,
            opponentBefore = before.opponent,
            hintBefore = before.hint,
            doubleDots = before.doubleDots?.takeIf { by == human },
        )
        _ui.value = shown.copy(moment = moment)
    }

    /** No dot to play: after an undo, a booster or a new game the board shows its state at once, or plays the booster. */
    private fun still() {
        moment = null
        boosterMoment = null
    }

    /**
     * Opens [booster]'s preview over the board, if the player may use it now. Nothing is spent
     * until [confirmBooster].
     */
    fun chooseBooster(booster: Booster) {
        if (booster !in _ui.value.usable) return
        val state = game.state
        val targets = when (booster) {
            Booster.WALL -> state.points().filter { state.isLegal(Action.Wall(it)) }
            Booster.BOMB -> state.points().filter { state.isLegal(Action.Bomb(it)) }
            else -> emptyList()
        }
        chosen = null
        showAim(BoosterAim(booster, targets = targets))
    }

    /**
     * In the booster preview, a touch at [point] chooses it the way the player places a dot: a tap
     * (two taps), or a finger [lifted] there (drag), while a moving finger only shows it. A touch
     * off the targets keeps the point already chosen.
     */
    private fun aimAt(point: Pos?, lifted: Boolean) {
        val aim = _ui.value.aim ?: return
        val target = point?.takeIf { it in aim.targets }
        if (lifted && target != null) chosen = target
        val shown = target ?: chosen
        if (shown != aim.point) showAim(aim.copy(point = shown))
    }

    /** Shows [aim] with what it would do at its point, and the board as it would look. */
    private fun showAim(aim: BoosterAim) {
        val state = game.state
        val point = aim.point
        val shown = when {
            aim.booster == Booster.BOMB && point != null -> aim.copy(
                plus = plusAround(state, point),
                gone = state.bombHits(point),
                breaks = state.bombBreaks(point).map { it.region.toSet() },
            )
            aim.booster == Booster.UNDO -> {
                val before = state.useBooster(Action.Undo)
                aim.copy(gone = state.points().filter { state.ownerAt(it) != null && before.ownerAt(it) == null })
            }
            else -> aim.copy(plus = emptyList(), gone = emptyList(), breaks = emptyList())
        }
        _ui.value = snapshot(lastMove = lastPlaced(), aim = shown)
    }

    /** Applies the booster of the open preview: Wall and Bomb at its point, Hint once it is found. */
    fun confirmBooster() {
        val aim = _ui.value.aim ?: return
        if (!humanToMove() || !aim.ready) return
        val action = when (aim.booster) {
            Booster.WALL -> Action.Wall(aim.point!!)
            Booster.BOMB -> Action.Bomb(aim.point!!)
            Booster.DOUBLE_DOT -> Action.DoubleDot
            Booster.UNDO -> Action.Undo
            Booster.HINT -> return findHint()
        }
        if (!game.state.isLegal(action)) return cancelBooster()
        use(action)
    }

    /** Closes the booster preview; nothing is spent. */
    fun cancelBooster() {
        if (_ui.value.aim == null) return
        chosen = null
        _ui.value = snapshot(lastMove = lastPlaced())
    }

    /** The Hint looks for the move that serves the player's mission, off the main thread. */
    private fun findHint() {
        val position = game.state
        val level = level
        chosen = null
        _ui.value = snapshot(lastMove = lastPlaced()).copy(thinking = true, usable = emptySet())
        thinking = viewModelScope.launch {
            val hint = withContext(computerDispatcher) { hintFor(position, level) }
            ensureActive()
            if (game.state !== position) return@launch // the game changed meanwhile
            if (hint == null) {
                _ui.value = snapshot(lastMove = lastPlaced())
            } else {
                use(hint)
            }
        }
    }

    private fun use(action: Action.UseBooster) {
        chosen = null
        val before = game.state
        val record = game.record
        val opponentBefore = _ui.value.opponent
        val result = game.apply(action)
        level?.takeIf { !entry.practice }?.let { analytics.log(Events.boosterUsed(it, action.booster)) }
        still()
        bossDots = emptyList()
        boosterMoment = BoosterMoment(
            id = ++moments,
            booster = action.booster,
            by = before.toMove,
            point = result.booster?.pos,
            removed = result.booster?.removed.orEmpty(),
            brokenFrom = before.takeIf { result.booster?.broken.isNullOrEmpty() == false },
            undone = if (action == Action.Undo) undoneTurn(before, result.state, record.actions, opponentBefore) else null,
        )
        if (action == Action.Undo) {
            entry = entry.copy(undos = entry.undos + 1)
            edgeMarks = null
        }
        changed()
        _ui.value = snapshot(lastMove = lastPlaced())
        letComputerMove()
    }

    /**
     * Stop in an open-ended game: it does not stop yet, but opens Stop's note, which circles the
     * dots of the side to move that can still be captured. [stop] stops; [cancelStop] closes it.
     */
    fun askStop() {
        if (!canAct() || !_ui.value.canStop) return
        askingStop = true
        _ui.value = snapshot(lastMove = lastPlaced())
    }

    /** Closes Stop's note; the game goes on. */
    fun cancelStop() {
        if (!askingStop) return
        askingStop = false
        _ui.value = snapshot(lastMove = lastPlaced())
    }

    /**
     * In an open-ended game, the side to move declares the dots they keep grounded (Stop here on
     * Stop's note). The other side then collects what is left: the computer by itself, a person
     * until they are [done].
     */
    fun stop() {
        if (!canAct() || !_ui.value.canStop) return
        askingStop = false
        val mover = game.state.toMove
        game.apply(Action.Stop)
        stopMoment = StopMoment(++moments, mover)
        changed()
        _ui.value = snapshot(lastMove = lastPlaced())
        letComputerMove()
    }

    /** A person who collects after the other side stopped ends the game. */
    fun done() {
        if (!humanToMove() || !_ui.value.collecting) return
        game.apply(Action.Finish)
        changed()
        _ui.value = snapshot(lastMove = lastPlaced())
    }

    /**
     * The turn an Undo took back, to go from [before] to [after]: the pieces gone, and the booster
     * the player used in that turn, found in the [actions] played until the Undo.
     */
    private fun undoneTurn(before: GameState, after: GameState, actions: List<Action>, opponentBefore: OpponentLook?): UndoneTurn {
        val gone = before.points().filter { before.ownerAt(it) != null && after.ownerAt(it) == null }
        val player = before.toMove
        val givenBack = Booster.entries.firstOrNull { it != Booster.UNDO && after.boostersLeft(player, it) > before.boostersLeft(player, it) }
        val used = actions.lastOrNull { it is Action.UseBooster && it.booster == givenBack }
        val at = when (used) {
            is Action.Wall -> used.pos
            is Action.Hint -> used.pos
            is Action.Bomb -> used.pos
            else -> null
        }
        return UndoneTurn(
            before = before,
            answer = gone.filter { before.ownerAt(it) != player },
            own = gone.filter { before.ownerAt(it) == player },
            givenBack = givenBack,
            givenBackAt = at,
            opponentBefore = opponentBefore,
        )
    }

    /** Takes back the human's last move and the computer's reply; never in the daily puzzle (decision 0023). */
    fun undo() {
        if (computer == null || game.isOver || puzzle != null) return
        thinking?.cancel()
        if (game.undo(human)) {
            entry = entry.copy(undos = entry.undos + 1)
            still()
            edgeMarks = null
            bossDots = emptyList()
            if (!game.state.isCleanup) stopMoment = null
            changed()
        }
        _ui.value = snapshot(lastMove = lastPlaced())
    }

    /**
     * Starts a new game: free play with fresh settings (a new seed, so new crosses), or the same
     * level again, as practice if this game is. An unfinished game is logged as abandoned.
     */
    fun playAgain() {
        val level = level
        val ad = adForRetry
        begin(
            when {
                entry.practice && level != null -> levelGame(level, entry.threatHighlight, clock(), practice = true)
                // The booster from the ad on Result, for this retry only.
                level != null && ad != null -> levelGame(level, entry.threatHighlight, clock(), progress(), ad = ad)
                else -> nextGame()
            },
        )
    }

    /**
     * A rewarded ad has been watched on the Result of this failed level (docs/design/money.md): its
     * booster, the kind [Level.adBooster] gives for this failure in a row, waits for the next
     * attempt, which Retry starts. One per failed attempt; nothing outside a finished, failed
     * campaign level.
     */
    fun adWatched() {
        val level = level ?: return
        val end = levelEnd ?: return
        val booster = level.adBooster(end.failed) ?: return
        if (entry.practice || end.result.isPassed || adForRetry != null) return
        adForRetry = booster
        _ui.value = _ui.value.copy(adForRetry = booster)
    }

    /** In a practice game of the tutorial, plays its next level, also as practice; else does nothing. */
    fun practiceNext() {
        val next = level?.takeIf { entry.practice }?.let(Tutorial::next) ?: return
        begin(levelGame(next, entry.threatHighlight, clock(), practice = true))
    }

    /** Hides the tutorial's guided steps on this screen, also in the levels played after this one. */
    fun skipGuides() {
        skipped = true
        shownGuide = null
        _ui.value = _ui.value.copy(guide = null, guided = false)
    }

    /**
     * Plays the same level again with [booster] given on top of the level's own: the help Result
     * offers after the third failure in a row. Outside the campaign it is [playAgain].
     */
    fun retryWith(booster: Booster) {
        val level = level ?: return playAgain()
        val ad = adForRetry.takeIf { !entry.practice }
        begin(levelGame(level, entry.threatHighlight, clock(), progress(), gift = mapOf(booster to 1), practice = entry.practice, ad = ad))
    }

    private fun begin(next: GameLogEntry) {
        thinking?.cancel()
        entry = next
        game = Game.from(entry.record)
        computer = computerFor(entry)
        levelEnd = null
        dailyEnd = null
        spentReported = UsedBoosters.NONE
        shownGuide = null
        chosen = null
        still()
        edgeMarks = null
        bossDots = emptyList()
        captureOrder = null
        outOfDots = null
        askingStop = false
        stopMoment = null
        adForRetry = null
        round++
        lastActive = clock()
        journal?.start(entry)
        _ui.value = snapshot(lastMove = null)
    }

    /**
     * The computer answers, if it is to move; [after] is the player's move, which it lets play out
     * first. Once the player is out of dots, its last dots come [lastDotsMillis] apart, each after
     * its [own] previous dot has played out, except the second dot of a turn of two ([secondDot]),
     * which comes as on any boss turn.
     */
    private fun letComputerMove(after: MoveResult? = null, own: MoveResult? = null, secondDot: Boolean = false) {
        val ai = computer ?: return
        val position = game.state
        if (game.isOver || position.toMove == human) return
        _ui.value = _ui.value.copy(thinking = true)
        val lastDots = outOfDots != null && !secondDot
        val wait = when {
            !lastDots -> maxOf(replyDelayMillis, after?.let(holdFor) ?: 0L)
            // The note's 0 ms is the player's last dot played out: 200 ms after it lands, or the end of its capture.
            after != null -> maxOf(PLAYED_OUT_MILLIS, holdFor(after)) + lastDotsMillis
            else -> maxOf(lastDotsMillis, (own?.let(holdFor) ?: 0L) + hurriedMillis)
        }
        val hurry = if (lastDots) CompletableDeferred<Unit>() else null
        hurried = hurry
        thinking = viewModelScope.launch {
            if (hurry == null) {
                delay(wait)
            } else if (withTimeoutOrNull(wait) { hurry.await() } != null) {
                delay(hurriedMillis)
            }
            val action = withContext(computerDispatcher) {
                val context = coroutineContext
                ai.choose(position) { !context.isActive }
            }
            whileHeld()
            ensureActive()
            if (game.state !== position) return@launch // the position changed meanwhile (undo)
            val before = _ui.value
            val mover = position.toMove
            val result = game.apply(action)
            changed()
            val dot = (action as? Action.Place)?.pos
            bossDots = when {
                dot == null || !OpponentLook.bossTurn(position, mover) -> emptyList()
                position.dotsThisTurn == 2 -> listOf(dot)
                else -> bossDots + dot
            }
            if (action == Action.Stop) stopMoment = StopMoment(++moments, mover)
            if (dot != null) {
                landed(before, dot, mover, result)
            } else {
                _ui.value = snapshot(lastMove = lastPlaced(), captured = result)
            }
            // The engine skips the human's turn if they have no dots left.
            letComputerMove(own = result, secondDot = dot != null && position.dotsThisTurn == 2 && game.state.toMove == mover)
        }
    }

    /**
     * Makes the game wait while [on] (Pause or the level note is open, game-screens.md): the board
     * takes no touches and the computer's move does not land. When the wait ends, a move that came
     * due lands [afterHoldMillis] later. Nothing is saved: the wait is not part of the game.
     */
    fun hold(on: Boolean) {
        if (held.value == on) return
        settling?.cancel()
        // Started before the hold ends: a move waiting on the hold resumes at once, and must find it.
        settling = if (on) null else viewModelScope.launch { delay(afterHoldMillis) }
        held.value = on
    }

    /** Returns once the game no longer waits ([hold]) and the move after it may land. */
    private suspend fun whileHeld() {
        while (true) {
            held.first { !it }
            settling?.join()
            if (!held.value) return
        }
    }

    /**
     * A touch on the board while the computer places its last dots (motion.md, "Out of dots"): its
     * next dot lands [hurriedMillis] later. The player can hurry the run but never skip a dot.
     */
    fun hurry() {
        hurried?.complete(Unit)
    }

    /** Brings [entry] up to date with the game and hands it to the journal. */
    private fun changed() {
        val now = clock()
        val state = game.state
        val over = game.isOver
        entry = entry.copy(
            updatedAt = now,
            playMillis = entry.playMillis + (now - lastActive).coerceIn(0, GameLogEntry.IDLE_CAP_MILLIS),
            outcome = if (over) Outcome.FINISHED else Outcome.PLAYING,
            red = state.score(Player.RED),
            blue = state.score(Player.BLUE),
            record = game.record,
            placing = placing().key,
        )
        lastActive = now
        reportSpent()
        if (over) {
            journal?.finish(entry)
            reportEnd()
            levelOver()
        } else {
            journal?.save(entry)
        }
    }

    /** Reports the end of a level or a daily attempt that has just been played to its end. */
    private fun reportEnd() {
        val state = game.state
        (entry.record as? LevelRecord)?.takeIf { !entry.practice }?.let { analytics.log(Events.levelEnd(it.level, it.result(state))) }
        puzzle?.let { analytics.log(Events.dailyPuzzleDone(it, it.isPassed(state))) }
    }

    /**
     * Tells [campaign] how many boosters this game has used, the player's own and the level's,
     * when that changed (a booster, or an undo that gave one back). A [resumed] game reports what
     * it has used so far, in case the app closed before it was saved; the report is the same, so
     * nothing changes twice. A practice game spends nothing.
     */
    private fun reportSpent(resumed: Boolean = false) {
        val record = entry.record as? LevelRecord ?: return
        if (entry.practice) return
        val used = UsedBoosters.of(record, game.state)
        if (used == spentReported && !resumed) return
        spentReported = used
        campaign?.spent(entry.startedAt, record.level, used)
    }

    /**
     * Saves a finished level's stars and failures, then lets Result open. A practice game saves
     * nothing; in the tutorial, Next then plays its next level.
     */
    private fun levelOver() {
        puzzle?.let { return dailyOver(it) }
        val record = entry.record as? LevelRecord ?: return
        val level = record.level
        // The record's result: boosters used on earlier attempts cost no stars (decision 0040).
        val result = record.result(game.state)
        val thisRound = round
        val practice = entry.practice
        viewModelScope.launch {
            val end = when {
                practice -> LevelEnd(result, CampaignMap.Opened.NOTHING, failed = 0, next = Tutorial.next(level))
                else -> campaign?.finished(level, result) ?: LevelEnd(result, CampaignMap.Opened.NOTHING, failed = 0, next = null)
            }
            if (round != thisRound) return@launch // another game has started meanwhile
            levelEnd = end
            _ui.value = _ui.value.copy(levelEnd = end)
        }
    }

    /**
     * Saves a finished daily attempt, then lets Result open. The attempt belongs to its puzzle's
     * day, whenever it ended; the same attempt opened again (View result) counts once.
     */
    private fun dailyOver(puzzle: DailyPuzzle) {
        val thisRound = round
        val startedAt = entry.startedAt
        val actions = game.record.actions
        val passed = puzzle.isPassed(game.state)
        viewModelScope.launch {
            val end = daily?.finished(puzzle, startedAt, actions, passed)
                ?: DailyAttempt(puzzle.day, startedAt, passed, actions).let { DailyEnd.of(puzzle, it, DailyProgress.NONE.finished(it), puzzle.day) }
            if (round != thisRound) return@launch // another game has started meanwhile
            dailyEnd = end
            _ui.value = _ui.value.copy(dailyEnd = end)
        }
    }

    /** The guided step for [state] with a dot shown at [preview]; see [GameUiState.guide]. */
    private fun guideFor(state: GameState, preview: Pos?): Tutorial.Step? {
        val level = level
        if (level == null || skipped || game.isOver || Tutorial.lesson(level) == null) {
            shownGuide = null
            return null
        }
        val step = Tutorial.step(level, state, preview)
        if (preview == null || step == null) shownGuide = step ?: shownGuide?.copy(point = null)
        return step ?: shownGuide
    }

    /** The last dot placed that is still on the board: after an Undo, the dot before the turn it took back. */
    private fun lastPlaced(): Pos? {
        val state = game.state
        return when (val last = game.record.actions.lastOrNull { it is Action.Place || it == Action.Undo }) {
            is Action.Place -> last.pos
            Action.Undo -> state.lastPlaced(state.toMove.opponent)
            else -> null
        }
    }

    /** After a Double dot this turn, the dots the player still places: 2, then 1; else null. */
    private fun doubleDotsLeft(state: GameState): Int? {
        if (state.toMove != human || !state.boosterUsed || game.isOver) return null
        val actions = game.record.actions
        val used = actions.lastIndexOf(Action.DoubleDot)
        if (used < 0) return null
        val placed = actions.subList(used + 1, actions.size)
        if (placed.any { it !is Action.Place } || placed.size >= 2) return null
        return 2 - placed.size
    }

    /**
     * The captured areas of the finished game in the order they were captured: the game is played
     * again from its start, and each area takes the move after which its first point was enclosed.
     */
    private fun captureOrder(): List<CapturedArea> = captureOrder ?: run {
        val areas = game.state.areas()
        val order = if (areas.isEmpty()) emptyList() else runCatching {
            val actions = game.record.actions
            val replay = Game.from(game.record.withActions(emptyList()))
            val captured = HashMap<Pos, Int>()
            fun look(move: Int) {
                for (area in areas) {
                    val first = area.region.first()
                    if (first !in captured && replay.state.enclosedBy(first) != null) captured[first] = move
                }
            }
            look(0)
            actions.forEachIndexed { i, action ->
                replay.apply(action)
                look(i + 1)
            }
            areas.sortedBy { captured[it.region.first()] ?: Int.MAX_VALUE }
        }.getOrDefault(areas).map { CapturedArea(it.region.first(), it.by) }
        captureOrder = order
        order
    }

    /**
     * What the screen draws now; [captured] is the move just played, if any, for the computer's
     * face. The last dot's moment goes with it, unless a new one is [landing].
     */
    private fun snapshot(lastMove: Pos?, captured: MoveResult? = null, aim: BoosterAim? = null, landing: BoardMoment? = moment): GameUiState {
        val state = game.state
        val level = level
        val puzzle = puzzle
        val mission = level?.status(state) ?: puzzle?.status(state)
        val over = game.isOver
        val openEnded = (entry.record as? GameRecord)?.let { it.settings.dotsPerPlayer == null } ?: false
        val peopleToMove = computer == null || state.toMove == human
        // Undo's preview shows the board as it was before the turn it takes back, threats included.
        val shownState = if (aim?.booster == Booster.UNDO) state.useBooster(Action.Undo) else state
        val dangers = if (entry.threatHighlight && !over) Player.entries.flatMap { Hints.dangers(shownState, it) } else emptyList()
        val opponent = computer?.let {
            val lastCapture = captured?.captures?.takeIf { it.isNotEmpty() }?.let { captures ->
                LastCapture(captures.first().by, captures.sumOf { c -> c.points })
            }
            fun inDanger(player: Player) = if (entry.threatHighlight) {
                dangers.any { it.dotsNeeded <= 1 && state.ownerAt(it.group.first()) == player }
            } else {
                !over && Hints.dangers(state, player, maxDots = 1).isNotEmpty()
            }
            val ending = when {
                !over -> null
                mission == null -> OpponentLook.endingOf(state, human)
                mission.outcome == MissionOutcome.PASSED -> Ending.WON
                else -> Ending.LOST
            }
            if (aim?.booster == Booster.UNDO) OpponentLook(Mood.SMUG, Bubble.TAKE_IT_BACK) else OpponentLook.of(state, human, lastCapture, inDanger(human), ending, inDanger(human.opponent))
        }
        val inPlay = if (computer != null && over) {
            val lastCapture = captured?.captures?.takeIf { it.isNotEmpty() }?.let { captures -> LastCapture(captures.first().by, captures.sumOf { c -> c.points }) }
            OpponentLook.of(state, human, lastCapture, humanInDanger = false, ending = null)
        } else {
            null
        }
        val humanTurn = !over && (computer == null || state.toMove == human)
        val canStop = openEnded && peopleToMove && state.isLegal(Action.Stop)
        val asking = askingStop && canStop
        val stopper = state.stopper
        val openDots = when {
            asking -> Grounding.exposed(state, state.toMove).flatten()
            stopper != null && !over -> Grounding.exposed(state, stopper).flatten()
            else -> emptyList()
        }
        val usable = if (level == null || !humanTurn || aim != null) emptySet() else Booster.entries.filter { game.canUse(it) }.toSet()
        // The player's last dot has landed and the game goes on: the computer's last dots, if 2 or more, get the note.
        val computerDots = computer?.let { state.dotsToPlace(human.opponent) } ?: 0
        when {
            level == null || computer == null || state.dotsLeft(human) != 0 -> outOfDots = null
            outOfDots == null && !over && computerDots >= 2 -> outOfDots = computerDots
        }
        return GameUiState(
            state = state,
            lastMove = lastMove,
            canUndo = computer != null && level == null && puzzle == null && !over && game.canUndo(human),
            vsComputer = computer != null,
            dangers = dangers,
            opponent = opponent,
            strength = computer?.let { Strength.entries.firstOrNull { it.text == entry.opponent } },
            isOver = over,
            level = level,
            daily = puzzle,
            mission = mission,
            levelEnd = levelEnd,
            dailyEnd = dailyEnd,
            fresh = game.record.actions.isEmpty(),
            round = round,
            guide = guideFor(state, preview = null),
            guided = level != null && Tutorial.lesson(level) != null && !skipped,
            practice = entry.practice,
            openEnded = openEnded,
            canStop = canStop,
            collecting = openEnded && peopleToMove && !over && state.isCleanup,
            askingStop = asking,
            openDots = openDots,
            stopMoment = stopMoment,
            usable = usable,
            aim = aim,
            hint = (game.record.actions.lastOrNull() as? Action.Hint)?.pos?.takeIf { humanTurn },
            doubleDots = doubleDotsLeft(state),
            moment = landing,
            booster = boosterMoment,
            edgeMarks = edgeMarks,
            captureOrder = if (over) captureOrder() else emptyList(),
            opponentInPlay = inPlay,
            bossDots = if (over) emptyList() else bossDots,
            adForRetry = adForRetry,
            adInPlay = (entry.record as? LevelRecord)?.ad,
            outOfDots = outOfDots,
        )
    }
}

/** When the player's dot has played out, with no capture: its moment (motion.md, "Out of dots"). */
private const val PLAYED_OUT_MILLIS = 200L

/** Every point of the board, row by row. */
private fun GameState.points(): List<Pos> = (0 until height).flatMap { y -> (0 until width).map { x -> Pos(x, y) } }

/** The bomb's plus of 5 points around [center]: those on the board. */
private fun plusAround(state: GameState, center: Pos): List<Pos> =
    listOf(center, Pos(center.x, center.y - 1), Pos(center.x - 1, center.y), Pos(center.x + 1, center.y), Pos(center.x, center.y + 1))
        .filter { state.inBounds(it.x, it.y) && !state.isHole(it) }
