package io.github.pavelya.dots.ui.screen

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dots.campaign.Mission
import dots.campaign.Strength
import dots.campaign.Tutorial
import dots.engine.Booster
import dots.engine.GameState
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.R
import io.github.pavelya.dots.game.Bubble
import io.github.pavelya.dots.game.GameUiState
import io.github.pavelya.dots.game.OpponentLook
import io.github.pavelya.dots.game.bossCountdown
import io.github.pavelya.dots.data.FirstMeeting
import io.github.pavelya.dots.ui.board.AreaGlow
import io.github.pavelya.dots.ui.board.BoardInput
import io.github.pavelya.dots.ui.board.BoardMarks
import io.github.pavelya.dots.ui.board.BoardStyle
import io.github.pavelya.dots.ui.board.HAND_TIP_X
import io.github.pavelya.dots.ui.board.HAND_TIP_Y
import io.github.pavelya.dots.ui.board.PlayableBoard
import io.github.pavelya.dots.ui.board.PointingHand
import io.github.pavelya.dots.ui.board.bounds
import io.github.pavelya.dots.ui.board.drawPiece
import io.github.pavelya.dots.ui.motion.BombEffect
import io.github.pavelya.dots.ui.motion.BoosterTimes
import io.github.pavelya.dots.ui.motion.DoubleDotEffect
import io.github.pavelya.dots.ui.motion.Ease
import io.github.pavelya.dots.ui.motion.EndOfGame
import io.github.pavelya.dots.ui.motion.LocalReduceMotion
import io.github.pavelya.dots.ui.motion.NoteMotion
import io.github.pavelya.dots.ui.motion.OutOfDots
import io.github.pavelya.dots.ui.motion.PhotoRock
import io.github.pavelya.dots.ui.motion.Placing
import io.github.pavelya.dots.ui.motion.RunningOut
import io.github.pavelya.dots.ui.motion.StopTimes
import io.github.pavelya.dots.ui.motion.Timeline
import io.github.pavelya.dots.ui.motion.UndoEffect
import io.github.pavelya.dots.ui.motion.WhoseTurn
import io.github.pavelya.dots.ui.motion.capturing
import io.github.pavelya.dots.ui.motion.onPearl
import io.github.pavelya.dots.ui.motion.phase
import io.github.pavelya.dots.ui.motion.playOut
import io.github.pavelya.dots.ui.motion.rememberBoosterTimeline
import io.github.pavelya.dots.ui.motion.rememberChangeTimeline
import io.github.pavelya.dots.ui.motion.rememberMomentTimeline
import io.github.pavelya.dots.ui.motion.rememberStopTimeline
import io.github.pavelya.dots.ui.motion.slideUp
import io.github.pavelya.dots.ui.motion.writeIn
import io.github.pavelya.dots.ui.theme.BoardLook
import io.github.pavelya.dots.ui.theme.Palette
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.flow.first

/**
 * The game board as the canvas game frames lay it out (docs/design/canvas, `game-start`,
 * `game-threat`, `game-big-capture`; the wireframes' "Game board: the parts" and "Two players"):
 *
 * - **Top row:** the pause icon (left), the game's name, and in the campaign and the daily puzzle
 *   the mission note (right).
 * - **The opponent above the board:** against the computer, its face taped in like a photo, with a
 *   speech bubble; between two people, Blue's piece in the photo. Under it the opponent's piece,
 *   name, tally and score; in a level the line runs the screen's width, with the computer's dots
 *   left at its right end, straight above the player's ([ComputerDotsLeft]; game-screens.md, "The
 *   computer's dots left"). On a boss level with a double move, the boss's counter sits right above
 *   the opponent's line ([BossCounter], the wireframes' "Boss turn"); it takes its room before the
 *   photo. The boss's two dots of that turn are numbered 1 and 2 on the board until the player's
 *   next dot.
 * - **The board,** edge to edge, at the largest whole-dp spacing that fits ([boardSpacing]). Dots
 *   are placed by the [input]'s method ([PlayableBoard]).
 * - **The player below the board:** piece, name, tally and score, and the dots left. In a level,
 *   once the player is out of dots and the computer still has several to place
 *   ([GameUiState.outOfDots]), the tool bar slides away and the out-of-dots note takes its place
 *   until the game ends ([OutOfDotsNote]; motion.md, "Out of dots").
 * - **The tool bar:** the campaign's five boosters ([BoosterBar], A-05), or Undo in free play (decision 0023). Two
 *   players and the daily puzzle have none. An open-ended game (decision 0025) has Stop at the left and free play's
 *   Undo at the right, and "no limit" where the dots left would be. Stop opens Stop's note ([onStop], [StopNote]),
 *   which circles the player's dots that can still be captured. After a stop, a "stopped" chip sits beside the
 *   stopper's name, the stopper's open dots stay circled, and the collector's row takes the tool bar's place: Undo
 *   in free play, what to do, and Done ([CollectRow]). When the player stopped, the computer collects by itself.
 * - **The tutorial** (the wireframes' "Tutorial level"): a [guided] level has no tool bar and
 *   keeps room just above the board for the step note ([guide], [TutorialNote]), which shows in
 *   place of the mission note; the board circles the point to tap, with a hand pointing at it.
 *   Skip calls [onSkipGuide]. When there is no room above the board, the note lies over its top
 *   rows.
 * - **The level note's step** (A-38; game-screens.md, "The step that teaches the tap"): while
 *   [levelStep] is up, the tutorial's step note lies over the player's line and the tool bar, which
 *   slides away under it as for "Out of dots!", and the tutorial's hand points at the mission note
 *   ([PointingHand]). The speech bubble waits until it has gone, and while [noBubble]. Skip calls [onSkipStep].
 *   With a [meeting] (A-40; rocks-and-pearls.md, "First meeting"), the same note teaches rocks or
 *   pearls instead, and the hand points at the rock or the pearl on the board ([meetingHand]),
 *   with nothing circled.
 *
 * The board draws the links between touching dots of one side when [links] is on (the player's
 * setting), and always in the tutorial's linking level while its steps are guided: that level
 * teaches them.
 *
 * In a booster preview the board shows where the booster can act and what it would do ([BoardMarks]);
 * after a Hint its point stays circled until the dot lands, and after a Double dot a chip beside
 * the player's name counts the dots still to place this turn.
 *
 * A pen stroke under a name marks the side to move. Between two people a pen loop goes round the
 * piece and name of the side to move instead, and nothing is laid over the board at a change of
 * turn: TalkBack hears the turn once, from [TurnHeard] (game-screens.md, "Whose turn between two
 * players"; the canvas frames `turn-*`). Spare height goes to the opponent ([opponentFit]); when there is too
 * little for the full photo, the board touches go and the photo gets smaller, then moves beside the
 * opponent's line without its bubble, and on a small phone the line moves into the top row in place
 * of the game's name (game-screens.md, "When the photo doesn't fit"; the canvas frames `fit-*`).
 * Between two people there is no photo: Blue's line, the board and Red's line are centred between
 * the top row and the tool bar ([twoPlayerFit]).
 *
 * **Held sideways** (game-screens.md, "A screen held sideways"; the canvas frames `wide-*`), on a
 * tablet or a phone, the board takes the full height and the parts above and below it move into the
 * paper beside it ([gameLayout]). The left column holds the pause icon and the game's name, the
 * opponent's photo with its bubble ([SidePhoto]), the boss's counter, the opponent's line and its
 * dots left; the right column the mission note (or the tutorial's note), the player's line, its dots
 * left and the tools: the boosters in rows of three ([BoosterRows]), Stop, or the collector's row.
 * Both lines are level with the board's middle row. The level note's step and the out-of-dots note
 * lie over the right column. TalkBack reads the left column, the board, then the right column. On a
 * screen wider than the board where the upright layout wins, the parts keep to the board's width.
 *
 * Every ink, size and text style comes from the theme ([Palette], [BoardStyle], [NoteText]); the
 * opponent's face is a picture ([Faces]).
 *
 * Motion (docs/design/motion.md): the [moment] clock plays the last dot's moment on the board. In a
 * capture the captor's tally and score, and the mission note, take the points when the "+N" lands,
 * then swell; the opponent's face changes on its beat; a big capture shakes the board. A touch on
 * the board finishes the moment, and calls [onTouch]. From 5 dots left the count shows the last
 * dots, and at 3 the mission note swings once. At the end of a game the [ending] clock, when there is one, plays the
 * pause icon and the tool bar leaving and the captured areas lighting up, and the face keeps its
 * look until the result note comes.
 *
 * The [boosting] clock plays the booster just used (motion.md, "Boosters"): its count swells, the
 * board plays its effect, and a bomb shakes the board; a capture the bomb broke keeps its captor's
 * points until it is taken back. While Undo rubs out a turn the scores, the
 * dots left and the face stay as they were until that part is gone, and a booster it gives back
 * flies to its button. After a Double dot the chip grows in, counts down and leaves. A touch on the
 * board finishes a bomb and an Undo.
 *
 * The [stopping] clock plays a stop (motion.md, "Stop and Done"): the tool bar leaves, the chip
 * grows in, the stopper's open dots get their rings, and the collector's row slides up. The rings
 * of Stop's note grow in as it opens and shrink away after Cancel.
 */
@Composable
internal fun GameBoard(
    ui: GameUiState,
    human: Player,
    campaign: CampaignParts?,
    input: BoardInput,
    onUndo: () -> Unit,
    onPause: () -> Unit,
    modifier: Modifier = Modifier,
    onStop: () -> Unit = {},
    onDone: () -> Unit = {},
    guided: Boolean = false,
    guide: Tutorial.Step? = null,
    onSkipGuide: () -> Unit = {},
    levelStep: NoteMotion? = null,
    meeting: FirstMeeting? = null,
    onSkipStep: () -> Unit = {},
    noBubble: Boolean = false,
    links: Boolean = false,
    moment: Timeline = rememberMomentTimeline(ui.moment),
    ending: Timeline? = null,
    boosting: Timeline = rememberBoosterTimeline(ui.booster),
    stopping: Timeline = rememberStopTimeline(ui.stopMoment),
    onTouch: () -> Unit = {},
) {
    val style = Palette.current
    val boardStyle = BoardStyle.current
    val state = ui.state
    val landed = ui.moment
    val capture = landed?.capturing
    val spots = remember { Spots() }
    // On a level whose stars count the dots or moves used, the mission note has a star counter and is a row
    // taller: the speech bubble sits 10 dp under it (game-screens.md, "Star targets", Room).
    var noteBottom by remember { mutableFloatStateOf(0f) }
    // What the moment holds back until its beat: the points, the mission note and the face.
    val pointsIn by remember(landed, moment) { derivedStateOf { capture == null || moment.now >= capture.score } }
    // The mission note's content: it ticks its boxes when a capture's points land. The tutorial's note shows in its place.
    val note = if (guide != null) null else if (pointsIn) campaign?.mission else campaign?.missionBefore ?: campaign?.mission
    val bubbleUnderNote = note != null && ui.level?.starBudget != null
    val faceIn by remember(landed, moment) { derivedStateOf { capture == null || moment.now >= capture.face } }
    val endTimes = remember(ui.captureOrder) { EndOfGame(ui.captureOrder.size) }
    val toolsGone by remember(ui.isOver, ending) { derivedStateOf { ui.isOver && (ending == null || ending.now >= EndOfGame.TOOLS_OUT) } }
    val endFace by remember(ui.isOver, ending, endTimes) { derivedStateOf { ui.isOver && ending != null && ending.now < endTimes.noteStart } }
    // What Undo holds back until its part of the turn is gone: the answer's, then the player's own.
    val used = ui.booster
    val undone = used?.undone
    val answerGone by remember(used, boosting) { derivedStateOf { undone == null || boosting.now >= UndoEffect.ANSWER + UndoEffect.RUB } }
    val ownGone by remember(used, boosting) { derivedStateOf { undone == null || boosting.now >= UndoEffect.SETTLED } }
    val givenBackLanded by remember(used, boosting) { derivedStateOf { undone?.givenBack == null || boosting.now >= UndoEffect.FLIGHT_TO } }
    // A bomb that broke a capture: the captor keeps its points until the capture is taken back.
    val brokenFrom = used?.brokenFrom
    val brokenGone by remember(used, boosting) { derivedStateOf { brokenFrom == null || boosting.now >= BombEffect.TAKEN_BACK } }
    val shownScore = { player: Player ->
        val held = landed?.takeIf { !pointsIn && it.by == player }?.points ?: 0
        val undoing = undone?.takeIf { !(if (player == used?.by) ownGone else answerGone) }
        undoing?.before?.score(player) ?: brokenFrom?.takeIf { !brokenGone }?.score(player) ?: (state.score(player) - held)
    }
    val scoreSwell = { player: Player ->
        val captured = if (capture != null && landed?.by == player) capture.scoreScale(moment.now) else 1f
        val lit = if (ending != null && ui.isOver) {
            ui.captureOrder.withIndex().maxOfOrNull { (i, area) -> if (area.by == player) 1f + 0.3f * endTimes.glow(ending.now, i) else 1f } ?: 1f
        } else {
            1f
        }
        max(captured, lit)
    }
    // A capture on a pearl: TalkBack reads why with the captor's new score (rocks-and-pearls.md, "The capture says why").
    val pearlWords = stringResource(R.string.capture_pearl_description)
    val pearlNote = { player: Player -> pearlWords.takeIf { landed != null && landed.onPearl && landed.by == player && pointsIn } }
    val look = when {
        endFace -> ui.opponentInPlay ?: ui.opponent
        !faceIn -> landed?.opponentBefore ?: ui.opponent
        undone != null && !ownGone -> undone.opponentBefore ?: ui.opponent
        else -> ui.opponent
    }
    // The photo rocks round its tape as the face changes (motion.md, "The photo rocks when the face changes"); only drawing reads it.
    val rockClock = rememberPhotoRock(look, ui.strength, Faces.boss(ui.level))
    val rock = remember(rockClock) { { PhotoRock.turn(rockClock.now) } }
    val toolsOut = { if (ending != null && ui.isOver) endTimes.toolsOut(ending.now) else if (ui.isOver) 1f else 0f }
    // Out of dots: the tool bar slides away and the note comes up in its place (motion.md, "Out of dots").
    val outOfDots = ui.outOfDots
    val outClock = rememberOutOfDotsTimeline(ui, moment)
    // The level note's step slides the tool bar away as it comes up, and brings it back as it goes.
    val barAway = { max(toolsOut(), max(if (outOfDots != null) OutOfDots.toolsOut(outClock.now) else 0f, levelStep?.up ?: 0f)) }
    val barGone by remember(outOfDots, outClock, levelStep) {
        derivedStateOf { (outOfDots != null && outClock.now >= OutOfDots.TOOLS_OUT) || (levelStep != null && levelStep.up >= 1f) }
    }
    // No speech bubble while the step shows: the hand stands where it sits under the mission note.
    val stepShown = levelStep != null && !levelStep.gone
    // The step that teaches rocks or pearls points at the board; the hand fades with the note.
    val meetingHandShown = if (meeting != null && levelStep != null && stepShown) {
        meetingHand(meeting, state, human.opponent) { levelStep.up }
    } else {
        null
    }
    val shownState = if (undone != null && !ownGone) undone.before else state
    val left = state.dotsLeft(if (ui.vsComputer) human else Player.RED)
    val missionOpen = ui.mission?.isDecided != true
    val nudge = rememberChangeTimeline(left, RunningOut.NUDGE) { old, new -> missionOpen && new == RunningOut.NUDGE_AT && old != null && old > RunningOut.NUDGE_AT }
    val names = Names(ui.vsComputer, human)
    val below = if (ui.vsComputer) human else Player.RED
    val above = below.opponent
    // The daily puzzle has no tool bar: no boosters and no undo (decision 0023).
    val toolBar = hasToolBar(ui, campaign, guided)
    // Between two people the side to move is circled, and there is no photo: it is for the computer's face (decision 0045).
    val twoPlayers = !ui.vsComputer
    val chipLeaving by remember(landed, moment) { derivedStateOf { landed?.doubleDots == 1 && moment.now < DoubleDotEffect.CHIP_OUT } }
    val toolMotion = remember(spots, used, boosting) {
        ToolMotion(
            spots,
            scale = { booster ->
                when {
                    used == null -> 1f
                    booster == used.booster -> BoosterTimes.countScale(boosting.now)
                    booster == undone?.givenBack -> UndoEffect.countScale(boosting.now)
                    else -> 1f
                }
            },
            held = { booster -> booster == undone?.givenBack && !givenBackLanded },
        )
    }
    // The dashed rings round the dots that can still be captured: on Stop's note, and after a stop.
    val noteRings = rememberChangeTimeline(ui.askingStop, StopTimes.RINGS)
    val lastOpen = remember(ui.round) { arrayOf<List<Pos>>(emptyList()) }
    if (ui.askingStop) lastOpen[0] = ui.openDots
    val stop = ui.stopMoment
    // A stop made on Stop's note keeps the note's rings; the computer's stop draws them in.
    val ringsGrow = stop != null && ui.vsComputer && stop.by != human
    val marks = boardMarks(ui).let { base ->
        when {
            state.isCleanup -> base.copy(open = ui.openDots, openSize = { if (ringsGrow) StopTimes.ringsIn(stopping.now) else 1f })
            ui.askingStop -> base.copy(open = ui.openDots, openSize = { StopTimes.ringsIn(noteRings.now) })
            else -> base.copy(open = lastOpen[0], openSize = { StopTimes.ringsOut(noteRings.now) })
        }
    }
    val stopper = state.stopper?.takeUnless { ui.isOver }
    val numbers = BossNumbers(rememberTextMeasurer(), NoteText.small.copy(color = style.card, fontWeight = FontWeight.ExtraBold, lineHeight = TextUnit.Unspecified))
    val chipSize = { if (stop != null) StopTimes.chip(stopping.now) else 1f }
    val stoppedChip = @Composable { player: Player ->
        if (stopper == player) StoppedChip(names.of(player), style, Modifier.graphicsLayer { val size = chipSize(); scaleX = size; scaleY = size })
    }
    BoxWithConstraints(modifier.fillMaxSize().background(style.paper).onGloballyPositioned { spots.screen = it }) {
        val bottom = PLAYER_LINE + if (toolBar) TOOL_BAR else 0.dp
        // Held sideways, the sides move into the paper beside the board (game-screens.md, "A screen held sideways").
        val layout = gameLayout(maxWidth, maxHeight, state.width, state.height, bottom)
        val spacing = layout.spacing
        val boardHeight = spacing * state.height
        val spare = maxHeight - TOP_ROW - bottom - boardHeight
        val countdown = if (ui.vsComputer && !ui.isOver) bossCountdown(state, above) else null
        val boss = Faces.boss(ui.level)
        // In a level the computer's line runs the width, its dots left at the right end; free play keeps its line as it is.
        val computerLeft = shownState.dotsLeft(above).takeIf { ui.level != null && ui.vsComputer }
        val countText = computerLeft?.let { pluralStringResource(R.plurals.game_dots_left, it, it) }
        val title = campaign?.title ?: stringResource(if (ui.vsComputer) R.string.play_free else R.string.play_two)
        val board: @Composable (Modifier) -> Unit = { place ->
            PlayableBoard(
                state = state,
                style = boardStyle,
                description = stringResource(R.string.board_description, state.width, state.height, status(ui, names)),
                input = input,
                preview = ui.preview,
                modifier = place
                    .size(spacing * state.width, boardHeight)
                    .onGloballyPositioned { spots.board = it }
                    // A big capture and a bomb shake the board sideways (motion.md, "Big capture", "Boosters").
                    .graphicsLayer {
                        val bomb = if (used?.booster == Booster.BOMB) BombEffect.shake(boosting.now) else 0f
                        translationX = ((capture?.shake(moment.now) ?: 0f) + bomb).dp.toPx()
                    }
                    .bossNumbers(ui.bossDots, state, spacing, style.ink(above), numbers)
                    .testTag(BOARD_TAG),
                lastMove = ui.lastMove,
                dangers = ui.dangers,
                marked = ui.level?.mission?.let(::missionDot)?.takeUnless { ui.isOver },
                pointer = guide?.point,
                hand = meetingHandShown,
                marks = marks,
                showLinks = links || (guided && ui.level?.let(Tutorial::lesson) == Tutorial.Lesson.LINKING),
                moment = landed,
                time = { moment.now },
                edgeMarks = ui.edgeMarks,
                glow = if (ending != null && ui.isOver) AreaGlow(ui.captureOrder, endTimes) { ending.now } else null,
                booster = used,
                boosterTime = { boosting.now },
                onTouch = {
                    moment.finish()
                    if (used != null && BoosterTimes.tapFinishes(used.booster)) boosting.finish()
                    onTouch()
                },
            )
        }
        // The player's line: its piece, name, tally and score, and after a Double dot the chip beside the name.
        val playerLine: @Composable () -> Unit = {
            SideLine(
                below, names.of(below), shownScore(below), toMove = isToMove(ui, below), style, swell = { scoreSwell(below) },
                onTally = { spots.tally[below] = it }, extra = pearlNote(below), loop = twoPlayers,
            )
            // The chip grows in with the booster, swells as it turns to ×1, and shrinks away after the second dot.
            val chip = ui.doubleDots ?: 1.takeIf { chipLeaving }
            chip?.let {
                val scale = Modifier.graphicsLayer {
                    val size = when {
                        landed?.doubleDots == 2 -> DoubleDotEffect.chipSwell(moment.now)
                        landed?.doubleDots == 1 -> DoubleDotEffect.chipOut(moment.now)
                        used?.booster == Booster.DOUBLE_DOT -> DoubleDotEffect.chipIn(boosting.now)
                        else -> 1f
                    }
                    scaleX = size
                    scaleY = size
                }
                DoubleDotChip(it, style, Modifier.padding(start = 10.dp).then(scale))
            }
        }
        // The player's dots left, or "no limit" in an open-ended game (canvas frame `game-free-open`).
        val playerLeft: @Composable () -> Unit = {
            val dotsLeft = shownState.dotsLeft(below)
            when {
                dotsLeft != null -> DotsLeft(dotsLeft, below, style)
                ui.openEnded -> Text(stringResource(R.string.length_open_detail), style = NoteText.label, color = style.graphite)
                else -> Unit
            }
        }
        // The note ticks its boxes when the capture's points land, then swells; at 3 dots left it swings once.
        // As the level opening shrinks into it, it shows through. The tutorial's note shows in its place.
        val missionNote: @Composable BoxScope.(Dp) -> Unit = { width ->
            note?.takeIf { guide == null }?.let {
                val shown = { campaign?.missionShown?.invoke() ?: 1f }
                // The step's hand fades on its own, as the level note grows out of the note.
                val hand = levelStep?.takeIf { stepShown && meeting == null }?.let { step -> { step.up } }
                val swing = Modifier.graphicsLayer {
                    val size = if (capture != null) capture.noteScale(moment.now) else 1f
                    scaleX = size
                    scaleY = size
                    rotationZ = RunningOut.nudge(nudge.now)
                    alpha = if (hand == null) shown() else 1f
                }
                val measured = Modifier.align(Alignment.TopEnd).onGloballyPositioned { noteBottom = it.positionInRoot().y + it.size.height }
                MissionNote(style, measured.then(swing), width, campaign?.onMission, campaign?.onMissionPlaced, hand, shown, it)
            }
        }
        // The level note's step, or the step that teaches rocks or pearls, over the player's line and the tool bar.
        val stepNote: @Composable (Modifier) -> Unit = { place ->
            if (meeting != null) MeetingStep(meeting, style, onSkipStep, place) else LevelNoteStep(style, onSkipStep, place)
        }
        when (layout) {
            is GameLayout.Side -> {
                val lineTop = layout.lineTop
                // TalkBack reads the left column, the board, then the right column.
                Box(Modifier.align(Alignment.TopStart).width(layout.column).fillMaxHeight().semantics { isTraversalGroup = true; traversalIndex = 0f }) {
                    TopRow(showPause = !toolsGone, style = style, onPause = onPause, leaving = toolsOut) {
                        Text(
                            title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = style.graphite,
                            maxLines = 1,
                            modifier = Modifier.align(Alignment.CenterStart).padding(start = 56.dp, end = 8.dp),
                        )
                    }
                    // The boss's counter sits right above the opponent's line, and the photo above that.
                    val counterTop = lineTop - COUNTER - COUNTER_GAP
                    if (ui.vsComputer) {
                        val photoBottom = if (countdown != null) counterTop else lineTop
                        val bubbled = if (stepShown || noBubble) look?.copy(bubble = null) else look
                        SidePhoto(photoBottom - TOP_ROW >= SIDE_FULL_PHOTO_ROOM, bubbled, ui.strength, boss, style, layout.column, photoBottom, rock)
                    }
                    if (countdown != null) {
                        Box(Modifier.fillMaxWidth().offset(y = counterTop), contentAlignment = Alignment.TopCenter) {
                            BossCounter(countdown, style.ink(above), style)
                        }
                    }
                    Column(Modifier.fillMaxWidth().offset(y = lineTop), horizontalAlignment = Alignment.CenterHorizontally) {
                        SideLine(
                            above, names.of(above), shownScore(above), toMove = isToMove(ui, above), style, swell = { scoreSwell(above) },
                            onTally = { spots.tally[above] = it }, extra = listOfNotNull(pearlNote(above), countText).joinToString(", ").ifEmpty { null },
                            loop = twoPlayers,
                        )
                        Row(
                            modifier = Modifier.height(if (computerLeft != null) 24.dp else SIDE_UNDER_LINE),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            stoppedChip(above)
                            computerLeft?.let { ComputerDotsLeft(it, short = false, style) }
                        }
                    }
                }
                Box(Modifier.align(Alignment.Center).semantics { isTraversalGroup = true; traversalIndex = 1f }) { board(Modifier) }
                Box(Modifier.align(Alignment.TopEnd).width(layout.column).fillMaxHeight().semantics { isTraversalGroup = true; traversalIndex = 2f }) {
                    missionNote(136.dp)
                    guide?.let { TutorialNote(it, input.method, style, onSkipGuide, Modifier.align(Alignment.TopCenter).padding(top = 6.dp, start = 14.dp, end = 14.dp)) }
                    Column(Modifier.fillMaxWidth().offset(y = lineTop), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(Modifier.height(SIDE_LINE), verticalAlignment = Alignment.CenterVertically) { playerLine() }
                        Row(
                            modifier = Modifier.height(SIDE_UNDER_LINE),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            stoppedChip(below)
                            playerLeft()
                        }
                    }
                    if (toolBar) {
                        // At the end, and out of dots, the tools slide down off the screen.
                        val away = layout.height - layout.toolsTop
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .offset(y = layout.toolsTop)
                                .graphicsLayer { translationY = barAway() * away.toPx() }
                                .padding(horizontal = 16.dp),
                        ) {
                            val height = layout.toolHeight
                            val gap = layout.toolGap
                            val tools = Modifier.fillMaxWidth().height(height)
                            when {
                                toolsGone || barGone || ui.aim != null || ui.askingStop -> Unit
                                campaign != null -> CompositionLocalProvider(LocalToolMotion provides toolMotion) {
                                    campaign.boosters?.let { BoosterRows(it, style, height, gap) }
                                }
                                ui.openEnded && state.stopper != null ->
                                    AfterStop(ui, human, names, style, stopping, gap, onUndo, onDone, onStop, Modifier.fillMaxWidth(), stacked = true, height = height)
                                ui.openEnded -> OpenEndedTools(ui, enabled = true, style, gap, onUndo, onStop, tools, places = 3, height = height)
                                else -> Row(tools, horizontalArrangement = Arrangement.spacedBy(gap)) {
                                    repeat(2) { Spacer(Modifier.weight(1f)) }
                                    FreeTool(stringResource(R.string.game_undo), Doodles.UNDO, ui.canUndo && !ui.thinking, style, onUndo, Modifier.weight(1f), height = height)
                                }
                            }
                        }
                        if (outOfDots != null && !toolsGone) {
                            // It comes up in the tools' place, and at the end slides down as they would.
                            OutOfDotsNote(
                                outOfDots,
                                style,
                                written = { OutOfDots.head(outClock.now) },
                                modifier = Modifier
                                    .offset(y = layout.toolsTop)
                                    .graphicsLayer { translationY = (1f - OutOfDots.noteIn(outClock.now)) * size.height + toolsOut() * away.toPx() }
                                    .padding(start = 10.dp, end = 10.dp),
                            )
                        }
                    }
                    if (levelStep != null && stepShown) {
                        stepNote(Modifier.overColumn(lineTop - 8.dp, layout.height).slideUp { levelStep.up }.padding(start = 10.dp, end = 10.dp, bottom = 6.dp))
                    }
                }
            }
            is GameLayout.Upright -> {
                // The tutorial's note takes the space just above the board, when there is that much.
                val guideRoom = if (guided && spare >= GUIDE_ROOM) GUIDE_ROOM else 0.dp
                val room = spare - guideRoom
                val fit = if (twoPlayers) twoPlayerFit(room) else opponentFit(room, countdown != null)
                // Centred between two people: the paper under the player's line, so that Red's line has as much paper under it
                // as Blue's line has above it.
                val centredBelow = if (fit == OpponentFit.Centred) (room - OPPONENT_LINE - (PLAYER_LINE - SIDE_LINE) / 2) / 2 else 0.dp
                // On a small phone the opponent's line moves into the top row, and the mission note narrows to make room.
                val compact = fit == OpponentFit.TopRow
                // The boss's counter sits right above the opponent's line; with the line in the top row, above the board when it fits.
                val counter = countdown?.takeIf { !compact || room >= COUNTER + COUNTER_GAP }
                val opponentLine = @Composable { inTopRow: Boolean, short: Boolean, place: Modifier ->
                    Row(place, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (computerLeft == null) {
                            SideLine(
                                above, names.of(above), shownScore(above), toMove = isToMove(ui, above), style, compact = inTopRow,
                                swell = { scoreSwell(above) }, onTally = { spots.tally[above] = it }, extra = pearlNote(above), loop = twoPlayers,
                            )
                            stoppedChip(above)
                        } else {
                            // In the top row the name gives way when the line and the mission note do not both fit.
                            SideLine(
                                above, names.of(above), shownScore(above), toMove = isToMove(ui, above), style, Modifier.weight(1f),
                                compact = inTopRow, swell = { scoreSwell(above) }, onTally = { spots.tally[above] = it },
                                nameMayGo = inTopRow, extra = listOfNotNull(pearlNote(above), countText).joinToString(", ").ifEmpty { null },
                            )
                            ComputerDotsLeft(computerLeft, short, style)
                        }
                    }
                }
                val levelLine = computerLeft != null
                // On a screen wider than the board, as a foldable held sideways, the parts keep to the board's width.
                Box(Modifier.align(Alignment.TopCenter).width(layout.width).fillMaxHeight()) {
                    Column(Modifier.fillMaxSize()) {
                        TopRow(showPause = !toolsGone, style = style, onPause = onPause, leaving = toolsOut) {
                            if (compact && levelLine) {
                                // The line ends short of the narrowed mission note.
                                opponentLine(true, true, Modifier.align(Alignment.CenterStart).fillMaxWidth().padding(start = 52.dp, end = TOP_ROW_NOTE))
                            } else if (compact) {
                                // Between two people the loop reaches 10 dp left of the piece, so the line starts clear of the pause icon.
                                Box(Modifier.align(Alignment.CenterStart).padding(start = if (twoPlayers) 66.dp else 52.dp)) { opponentLine(true, true, Modifier) }
                            } else {
                                Text(
                                    title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = style.graphite,
                                    modifier = Modifier.align(Alignment.Center),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            when (fit) {
                                is OpponentFit.Above -> {
                                    // The world's board touches sit in the paper beside the full photo; they are the first to go.
                                    val touches = if (fit.full) Modifier.boardTouches(campaign?.world, style) else Modifier
                                    Box(Modifier.fillMaxWidth().then(touches), contentAlignment = Alignment.TopCenter) {
                                        Photo(fit.photo, if (stepShown || noBubble) look?.copy(bubble = null) else look, ui.strength, boss, style, rock, noteBottom.takeIf { bubbleUnderNote })
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    if (counter != null) {
                                        BossCounter(counter, style.ink(above), style)
                                        Spacer(Modifier.height(COUNTER_GAP))
                                    }
                                    opponentLine(false, false, if (levelLine) Modifier.fillMaxWidth().padding(horizontal = 16.dp) else Modifier)
                                    Spacer(Modifier.height(12.dp))
                                }
                                OpponentFit.Beside -> Box(Modifier.fillMaxWidth().height(BESIDE_ROOM)) {
                                    SmallPhoto(look, ui.strength, boss, style, rock, Modifier.offset(x = 16.dp, y = 6.dp))
                                    // With a counter it takes the row's top and the line sits under it; without, the line is level with the photo.
                                    val beside = Modifier.padding(start = 16.dp + SMALL_PHOTO + 14.dp, top = if (counter != null) 0.dp else 6.dp + (SMALL_PHOTO - 40.dp) / 2)
                                    Column(if (levelLine) beside.fillMaxWidth().padding(end = 16.dp) else beside) {
                                        if (counter != null) {
                                            BossCounter(counter, style.ink(above), style)
                                            Spacer(Modifier.height(COUNTER_GAP))
                                        }
                                        opponentLine(false, true, if (levelLine) Modifier.fillMaxWidth() else Modifier)
                                    }
                                }
                                OpponentFit.Centred -> {
                                    opponentLine(false, false, Modifier)
                                    Spacer(Modifier.height(OPPONENT_LINE - SIDE_LINE))
                                }
                                OpponentFit.TopRow -> if (counter != null) {
                                    BossCounter(counter, style.ink(above), style)
                                    Spacer(Modifier.height(COUNTER_GAP))
                                }
                            }
                            Spacer(Modifier.height(guideRoom))
                        }
                        board(Modifier.align(Alignment.CenterHorizontally))
                        Row(
                            modifier = Modifier.fillMaxWidth().height(PLAYER_LINE).padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            playerLine()
                            if (stopper == below) Spacer(Modifier.width(12.dp))
                            stoppedChip(below)
                            Spacer(Modifier.weight(1f))
                            playerLeft()
                        }
                        Spacer(Modifier.height(centredBelow))
                        if (toolBar) {
                            // Five boosters in the campaign, and the tools of an open-ended game, fit with less room around them
                            // (draw.py, `toolbar` and `free_toolbar`).
                            val tight = campaign != null || ui.openEnded
                            val side = if (tight) 12.dp else 18.dp
                            val gap = if (tight) 10.dp else 14.dp
                            Box(Modifier.fillMaxWidth().height(TOOL_BAR)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer { translationY = barAway() * size.height }
                                        .padding(start = side, end = side, bottom = 8.dp),
                                ) {
                                    val tools = Modifier.fillMaxWidth().height(56.dp)
                                    // At the end the tools slide down and leave, and Result takes their place (motion.md, End of game).
                                    // Out of dots, they leave for the out-of-dots note.
                                    // A booster preview's note, and Stop's, covers them (canvas frames `game-undo`, `game-free-stop`).
                                    when {
                                        toolsGone || barGone || ui.aim != null || ui.askingStop -> Unit
                                        campaign != null -> Row(tools, horizontalArrangement = Arrangement.spacedBy(gap)) {
                                            CompositionLocalProvider(LocalToolMotion provides toolMotion) {
                                                campaign.boosters?.let { BoosterBar(it.tools, style, onBooster = it.onBooster) }
                                            }
                                        }
                                        ui.openEnded && state.stopper != null -> AfterStop(ui, human, names, style, stopping, gap, onUndo, onDone, onStop, tools)
                                        ui.openEnded -> OpenEndedTools(ui, enabled = true, style, gap, onUndo, onStop, tools)
                                        else -> Row(tools, horizontalArrangement = Arrangement.spacedBy(gap)) {
                                            FreeTool(stringResource(R.string.game_undo), Doodles.UNDO, ui.canUndo && !ui.thinking, style, onUndo, Modifier.weight(1f))
                                            repeat(3) { Spacer(Modifier.weight(1f)) }
                                        }
                                    }
                                }
                                if (outOfDots != null && !toolsGone) {
                                    // It slides up into the tool bar's place, and at the end slides down as the tool bar would.
                                    OutOfDotsNote(
                                        outOfDots,
                                        style,
                                        written = { OutOfDots.head(outClock.now) },
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .graphicsLayer { translationY = (1f - OutOfDots.noteIn(outClock.now) + toolsOut()) * size.height }
                                            .padding(start = 10.dp, end = 10.dp, bottom = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                    missionNote(if (compact) 120.dp else 136.dp)
                    if (guide != null) {
                        // Its bottom 4 dp above the board; with no room there, over the board's top rows.
                        val place = if (guideRoom > 0.dp) {
                            Modifier.align(Alignment.BottomCenter).padding(bottom = bottom + boardHeight + 4.dp)
                        } else {
                            Modifier.align(Alignment.TopCenter).padding(top = TOP_ROW + spare + 6.dp)
                        }
                        TutorialNote(guide, input.method, style, onSkipGuide, place.padding(horizontal = 14.dp))
                    }
                    if (levelStep != null && stepShown) {
                        // Over the player's line and the tool bar, 10 dp from the sides and 6 dp from the bottom (draw.py, `step_note`).
                        stepNote(Modifier.align(Alignment.BottomCenter).slideUp { levelStep.up }.padding(start = 10.dp, end = 10.dp, bottom = 6.dp))
                    }
                }
            }
        }
        if (twoPlayers) TurnHeard(ui, names, Modifier.align(Alignment.TopStart))
        CaptureOverlay(landed, moment, state, spots, style)
        GivenBackOverlay(used, boosting, state.width, state.height, spots)
    }
}

/** The top row, under the status bar. */
private val TOP_ROW = 56.dp

/** What the narrowed mission note takes at the right of the top row: 120 dp, 12 dp from the edge, and 8 dp before it. */
private val TOP_ROW_NOTE = 120.dp + 12.dp + 8.dp

/** The player's line under the board. */
private val PLAYER_LINE = 56.dp

/** The tool bar: 56 dp buttons and a little paper under them. */
private val TOOL_BAR = 64.dp

/** The room the tutorial's note takes above the board: a label and two lines of handwriting. */
private val GUIDE_ROOM = 96.dp

/** The opponent's line above the board, when it fits there: the line and 12 dp of paper under it. */
private val OPPONENT_LINE = 52.dp

/** A side's line ([SideLine]). */
private val SIDE_LINE = 40.dp

/** The boss's counter above the opponent ([BossCounter]). */
private val COUNTER = 24.dp

/** The paper between the boss's counter and the opponent's line under it. */
private val COUNTER_GAP = 4.dp

/** The full photo: 124 dp with a 108 dp face. */
private val FULL_PHOTO = 124.dp

/** The smallest photo above the opponent's line: 72 dp with a 56 dp face. */
private val SMALLEST_PHOTO = 72.dp

/** The room the photo above the line needs besides the photo itself: 8 dp of tape above it, 8 dp of paper under it, and the line. */
private val AROUND_PHOTO = 8.dp + 8.dp + OPPONENT_LINE

/** The photo beside the opponent's line: 62 dp with a 56 dp face. */
private val SMALL_PHOTO = 62.dp

/** The row of the photo beside the line: 6 dp of tape above the photo, 8 dp of paper under it. */
private val BESIDE_ROOM = 6.dp + SMALL_PHOTO + 8.dp

/**
 * How the opponent sits in the [room] between the top row and the board (game-screens.md, "When the
 * photo doesn't fit"; the canvas frames `fit-*`). The steps, from the most room to the least: the
 * full photo above the opponent's line; a smaller photo, down to 72 dp; a 62 dp photo beside the
 * line; the line in the top row. A boss's [counter] sits right above the line and takes its 28 dp
 * before the photo above it; beside the photo it costs nothing.
 */
internal sealed interface OpponentFit {
    /** The photo, [photo] dp across, above the opponent's line, with the speech bubble beside it. */
    data class Above(val photo: Dp) : OpponentFit {
        /** The full photo, which alone keeps the world's board touches beside it. */
        val full: Boolean get() = photo >= FULL_PHOTO
    }

    /** The small photo at the left, the opponent's line beside it, and no speech bubble. */
    data object Beside : OpponentFit

    /** No photo: the opponent's line in the top row. */
    data object TopRow : OpponentFit

    /**
     * Between two people: no photo, and Blue's line, the board and Red's line centred between the
     * top row and the tool bar, the room shared above Blue's line and under Red's.
     */
    data object Centred : OpponentFit
}

/**
 * How Blue's line sits between two people, who have no photo (game-screens.md, "Whose turn between
 * two players", "The board in the middle"): above the board, centred with it, unless the [room]
 * above the board is less than the 76 dp the small photo's row would need; then in the top row.
 */
internal fun twoPlayerFit(room: Dp): OpponentFit = if (room >= BESIDE_ROOM) OpponentFit.Centred else OpponentFit.TopRow

internal fun opponentFit(room: Dp, counter: Boolean): OpponentFit {
    val left = room - if (counter) COUNTER + COUNTER_GAP else 0.dp
    return when {
        left >= AROUND_PHOTO + FULL_PHOTO -> OpponentFit.Above(FULL_PHOTO)
        left >= AROUND_PHOTO + SMALLEST_PHOTO -> OpponentFit.Above(floor((left - AROUND_PHOTO).value).dp)
        room >= BESIDE_ROOM -> OpponentFit.Beside
        else -> OpponentFit.TopRow
    }
}

/**
 * The largest whole-dp spacing at which a [columns] x [rows] board fits [width] and [height]: 24 dp
 * on a 360 x 800 dp phone, 21 dp on 320 x 568 (docs/design/flows.md, Wireframes, the layout rules).
 */
internal fun boardSpacing(width: Dp, height: Dp, columns: Int, rows: Int): Dp =
    floor(min(width.value / columns, height.value / rows)).coerceAtLeast(1f).dp

/** Whether the game screen has a tool bar: the campaign's boosters, or the tools of free play and an open-ended game. */
internal fun hasToolBar(ui: GameUiState, campaign: CampaignParts?, guided: Boolean): Boolean =
    !guided && (if (campaign != null) campaign.boosters != null else ui.vsComputer || ui.openEnded)

/** How [GameBoard] lays out [ui]'s game on a screen [width] x [height] dp, for the notes laid over it. */
internal fun gameLayout(width: Dp, height: Dp, ui: GameUiState, campaign: CampaignParts?, guided: Boolean): GameLayout =
    gameLayout(width, height, ui.state.width, ui.state.height, PLAYER_LINE + if (hasToolBar(ui, campaign, guided)) TOOL_BAR else 0.dp)

/**
 * How the game screen lays out on a screen [width] x [height] dp, the room between the system bars
 * (game-screens.md, "A screen held sideways"; flows.md, Wireframes, the layout rules, "Held
 * sideways"). The upright layout puts the opponent above a [columns] x [rows] board and the player's
 * line and tool bar, [below] dp, under it; the side layout puts them beside it. The side layout is
 * taken when its spacing is no more than 2 dp under the upright one's: on a tablet or a phone held
 * sideways, and a 4 : 3 tablet held sideways, but never on a screen held upright.
 */
internal fun gameLayout(width: Dp, height: Dp, columns: Int, rows: Int, below: Dp): GameLayout {
    val upright = boardSpacing(width, height - TOP_ROW - below, columns, rows)
    val side = sideSpacing(width, height, columns, rows)
    if (side != null && side >= upright - SIDE_GIVES) return GameLayout.Side(side, width, height, columns)
    // A board narrower than the screen keeps the parts to its width, so nothing runs to the corners.
    val keep = if (floor(width.value / columns) > upright.value) upright * columns else width
    return GameLayout.Upright(upright, keep)
}

/**
 * The side layout's spacing: the largest whole dp at which the board fills the [height] less
 * [SIDE_GAP] above and below, and leaves [SIDE_COLUMN] of paper on each side; null when there is no
 * such room.
 */
internal fun sideSpacing(width: Dp, height: Dp, columns: Int, rows: Int): Dp? {
    val spacing = floor(min((height - SIDE_GAP * 2).value / rows, (width - SIDE_COLUMN * 2).value / columns))
    return if (spacing >= 1f) spacing.dp else null
}

/** The game screen's layout ([gameLayout]): the board's [spacing] and where the parts round it go. */
internal sealed interface GameLayout {
    val spacing: Dp

    /** The phone's layout: the opponent above the board, the player and the tool bar under it, all kept to [width]. */
    data class Upright(override val spacing: Dp, val width: Dp) : GameLayout

    /**
     * The sides beside the board on a screen [width] x [height] dp (canvas frames `wide-side-*`,
     * `wide-phone-*`): the board, [columns] points across, in the middle; the opponent in the
     * paper to its left and the player in the paper to its right, both lines level with its middle.
     */
    data class Side(override val spacing: Dp, val width: Dp, val height: Dp, val columns: Int) : GameLayout {
        /** Each side's column: the paper beside the board, in whole dp. */
        val column: Dp get() = floor(((width - spacing * columns) / 2).value).dp

        /** The top of both sides' lines, which centres them on the board's middle row. */
        val lineTop: Dp get() = height / 2 - SIDE_LINE / 2

        /** A phone held sideways has room for a shorter tool bar only. */
        private val tall: Boolean get() = height >= SIDE_TALL

        /** The top of the tools, under the player's line and its dots left. */
        val toolsTop: Dp get() = lineTop + if (tall) 80.dp else 72.dp

        /** The boosters, Stop and Done: 56 dp tall, 48 dp on a phone held sideways. */
        val toolHeight: Dp get() = if (tall) 56.dp else 48.dp

        /** The paper between the tools. */
        val toolGap: Dp get() = if (tall) 10.dp else 8.dp
    }
}

/** The least paper beside the board for each side's column. */
private val SIDE_COLUMN = 240.dp

/** The least paper between the board and the system bars above and below it, held sideways. */
private val SIDE_GAP = 4.dp

/** How much smaller the side layout's spacing may be than the upright one's, and still be taken. */
private val SIDE_GIVES = 2.dp

/** The least height that takes the side layout's full tool bar: a tablet's, not a phone's. */
private val SIDE_TALL = 480.dp

/** The row under a side's line: its dots left, "no limit", or the "stopped" chip. */
private val SIDE_UNDER_LINE = 28.dp

/** The room the full photo needs above the line beside the board: 8 dp of tape, the photo, 12 dp under it, and its bubble above. */
private val SIDE_FULL_PHOTO_ROOM = 8.dp + FULL_PHOTO + 12.dp + 44.dp

/**
 * Lays a note over the right column beside the board, as it lies over the player's line and the tool
 * bar on a phone: its top at [top], or higher when it would reach past the bottom of the room, [height].
 */
internal fun Modifier.overColumn(top: Dp, height: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minHeight = 0))
    val y = min(top.roundToPx(), height.roundToPx() - placeable.height).coerceAtLeast(0)
    layout(placeable.width, y + placeable.height) { placeable.place(0, y) }
}

private fun isToMove(ui: GameUiState, player: Player): Boolean = !ui.isOver && ui.state.toMove == player

/** The dot a mission is about, circled on the board: the one to rescue or to capture. */
private fun missionDot(mission: Mission): Pos? = when (mission) {
    is Mission.Rescue -> mission.dot
    is Mission.Target -> mission.dot
    else -> null
}

/**
 * Between two people, what TalkBack hears at each change of turn, once and politely: "Blue's turn",
 * or after a stop "Blue collects" (game-screens.md, "Whose turn between two players", TalkBack).
 * Nothing shows: the loop round the side to move is the sign on screen. The first turn of a game
 * is not announced, and neither is a dot placed while collecting, which does not pass the turn.
 */
@Composable
private fun TurnHeard(ui: GameUiState, names: Names, modifier: Modifier) {
    val state = ui.state
    val toMove = state.toMove
    val words = stringResource(if (state.isCleanup) R.string.turn_banner_collects else R.string.turn_banner, names.of(toMove))
    val heard = remember(ui.round) { TurnSeen(toMove) }
    if (!state.isOver && toMove != heard.toMove) {
        heard.toMove = toMove
        heard.words = words
    }
    val said = heard.words
    Box(
        modifier.size(1.dp).clearAndSetSemantics {
            if (said != null) contentDescription = said
            liveRegion = LiveRegionMode.Polite
        },
    )
}

/** The side [TurnHeard] last announced, and its [words]: none before the first change of turn. */
private class TurnSeen(var toMove: Player) {
    var words: String? = null
}

/** What the boosters add to the board: the open preview's marks and a Hint's point. */
private fun boardMarks(ui: GameUiState): BoardMarks {
    val aim = ui.aim ?: return if (ui.hint == null) BoardMarks.NONE else BoardMarks(hint = ui.hint)
    return BoardMarks(
        targets = aim.targets,
        point = aim.point,
        wall = aim.point.takeIf { aim.booster == Booster.WALL },
        plus = aim.plus,
        gone = aim.gone,
        breaks = aim.breaks,
        hint = ui.hint,
    )
}

/** After a Double dot, beside the player's name: "×2", then "×1" (motion.md, Boosters: Double dot). */
@Composable
private fun DoubleDotChip(left: Int, style: Palette, modifier: Modifier) {
    val description = pluralStringResource(R.plurals.double_dot_left, left, left)
    Text(
        "×$left",
        style = NoteText.label,
        color = style.red,
        modifier = modifier
            .border(1.5.dp, style.red, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp)
            .clearAndSetSemantics {
                contentDescription = description
                liveRegion = LiveRegionMode.Polite
            },
    )
}

/**
 * The boss's counter above the opponent on a boss level with a double move (the wireframes' "Boss
 * turn" and its counting states): the boss's [turns] until it places two dots, in its [ink]. TalkBack
 * reads it, and again as it changes.
 */
@Composable
private fun BossCounter(turns: Int, ink: Color, style: Palette) {
    val text = when (turns) {
        0 -> stringResource(R.string.boss_counter_now)
        1 -> stringResource(R.string.boss_counter_next)
        else -> pluralStringResource(R.plurals.boss_counter_in, turns, turns)
    }
    val description = when (turns) {
        0 -> stringResource(R.string.boss_counter_now_description)
        1 -> stringResource(R.string.boss_counter_next_description)
        else -> pluralStringResource(R.plurals.boss_counter_in_description, turns, turns)
    }
    val shape = RoundedCornerShape(COUNTER / 2)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(COUNTER)
            .background(style.card, shape)
            .border(2.dp, ink, shape)
            .padding(horizontal = 12.dp)
            .clearAndSetSemantics {
                contentDescription = description
                liveRegion = LiveRegionMode.Polite
            },
    ) {
        Text(text, style = HAND.copy(fontSize = 18.sp), color = ink, maxLines = 1)
    }
}

/** How the boss's dots are numbered: the [measurer] and the [text] style of the numbers. */
private class BossNumbers(val measurer: TextMeasurer, val text: TextStyle)

/**
 * The boss's [dots] of its turn of two, numbered 1 and 2 as the wireframes' "Boss turn" draws them:
 * a disc in the boss's [ink], sized to the board's [spacing], straight above each dot, or below it
 * when the point above holds a dot. Straight above, not to one side: the two dots are often
 * neighbours, and a number to one side would sit over the other dot.
 */
private fun Modifier.bossNumbers(dots: List<Pos>, state: GameState, spacing: Dp, ink: Color, numbers: BossNumbers): Modifier =
    if (dots.isEmpty()) {
        this
    } else {
        drawWithContent {
            drawContent()
            val s = spacing.toPx()
            val style = numbers.text.copy(fontSize = (0.46f * s).toSp())
            dots.forEachIndexed { i, dot ->
                val above = Pos(dot.x, dot.y - 1)
                val below = state.inBounds(above.x, above.y) && state.ownerAt(above) != null
                val disc = Offset((dot.x + 0.5f) * s, (dot.y + 0.5f + if (below) 0.72f else -0.72f) * s)
                drawCircle(ink, 0.375f * s, disc)
                val layout = numbers.measurer.measure((i + 1).toString(), style)
                drawText(layout, topLeft = disc - Offset(layout.size.width / 2f, layout.size.height / 2f))
            }
        }
    }

/**
 * The top row: the pause icon and the [content], the game's name or, on a small phone, the
 * opponent's line. At the end of a game the icon slides up off the screen as [leaving] goes to 1.
 */
@Composable
private fun TopRow(showPause: Boolean, style: Palette, onPause: () -> Unit, leaving: () -> Float = { 0f }, content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxWidth().height(TOP_ROW).testTag(TOP_ROW_TAG)) {
        if (showPause) {
            val label = stringResource(R.string.pause)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .graphicsLayer { translationY = -leaving() * TOP_ROW.toPx() }
                    .padding(start = 4.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onPause)
                    .semantics { contentDescription = label },
            ) {
                Icon(remember(style) { Doodles.icon(Doodles.PAUSE, style.pencil) }, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(30.dp))
            }
        }
        content()
    }
}

/**
 * The opponent taped in like a photo, [size] dp across: 124 dp with a 108 dp face when there is
 * room, down to 72 dp (illustrations.md, "Where each picture goes"), and its speech bubble beside
 * it: the computer's face for its [look] and [strength], or the [boss]'s own. Between two people
 * there is no photo (decision 0045). A smaller photo keeps its 8 dp border and its tape, scaled with it,
 * so the tape never covers the face; its right edge stays put, and so does the bubble. Given the
 * bottom of the mission note, [noteBottom] in px from the top of the screen, the bubble sits at least
 * 10 dp under it. The photo turns [rock] degrees round its tape as the face changes; the bubble stays.
 */
@Composable
private fun Photo(size: Dp, look: OpponentLook?, strength: Strength?, boss: BossFaces?, style: Palette, rock: () -> Float, noteBottom: Float? = null) {
    val scale = size / FULL_PHOTO
    var top by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    // The canvas places the full photo 64 dp from the left of a 360 dp screen and the bubble at 198 dp.
    Box(Modifier.width(296.dp).height(8.dp + size).onGloballyPositioned { top = it.positionInRoot().y }) {
        PhotoCard(size, look, strength, boss, style, rock, Modifier.offset(x = 32.dp + FULL_PHOTO - size, y = 8.dp))
        val beside = 8.dp + 32.dp * scale
        val under = noteBottom?.let { with(density) { (it - top).toDp() } + 10.dp }
        look?.bubble?.let { SpeechBubble(bubbleText(it), style, Modifier.offset(x = 166.dp, y = if (under != null) maxOf(beside, under) else beside)) }
    }
}

/**
 * The photo, [size] dp across with an 8 dp border, turned a little and taped at the top; its tape
 * scales with it. It rocks [rock] degrees round its tape as the face changes.
 */
@Composable
private fun PhotoCard(size: Dp, look: OpponentLook?, strength: Strength?, boss: BossFaces?, style: Palette, rock: () -> Float, modifier: Modifier) {
    val scale = size / FULL_PHOTO
    Box(modifier.slanted(rock).testTag(OPPONENT_PHOTO_TAG)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .shadow(4.dp, RectangleShape, clip = false)
                .background(style.card)
                .padding(8.dp),
        ) {
            PhotoContent(look, strength, boss, size - 16.dp)
        }
        Tape(style, Modifier.offset(x = 36.dp * scale, y = (-9).dp).rotate(4f).size(width = 52.dp * scale, height = 16.dp))
    }
}

/**
 * The opponent's photo in the left column beside the board (game-screens.md, "A screen held
 * sideways"; canvas frames `wide-side-boss`, `wide-phone-level`), its bottom [bottom] dp from the top
 * of the [column]. With room, the [full] 124 dp photo, centred, 12 dp above what is under it, and
 * the speech bubble above its right half. Else the 62 dp photo at the left, 8 dp above, with the
 * bubble beside it. The bubble keeps 12 dp clear of the board.
 */
@Composable
private fun SidePhoto(full: Boolean, look: OpponentLook?, strength: Strength?, boss: BossFaces?, style: Palette, column: Dp, bottom: Dp, rock: () -> Float) {
    val left = if (full) (column - FULL_PHOTO) / 2 else 16.dp
    val top = bottom - if (full) 12.dp + FULL_PHOTO else 8.dp + SMALL_PHOTO
    if (full) {
        PhotoCard(FULL_PHOTO, look, strength, boss, style, rock, Modifier.offset(x = left, y = top))
    } else {
        SmallPhoto(look, strength, boss, style, rock, Modifier.offset(x = left, y = top))
    }
    look?.bubble?.let {
        val x = if (full) left + 76.dp else left + SMALL_PHOTO + 10.dp
        val y = if (full) top - 46.dp else top + 8.dp
        val place = Modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(constraints.copy(minWidth = 0))
            val at = min(x.roundToPx(), (column - 12.dp).roundToPx() - placeable.width).coerceAtLeast(0)
            val down = y.roundToPx().coerceAtLeast(0)
            layout(at + placeable.width, down + placeable.height) { placeable.place(at, down) }
        }
        SpeechBubble(bubbleText(it), style, place)
    }
}

/**
 * The photo beside the opponent's line when the one above it doesn't fit: 62 dp with a 56 dp face,
 * a 3 dp border and thinner tape (game-screens.md, "When the photo doesn't fit"). No speech bubble.
 * It rocks [rock] degrees round its tape as the face changes.
 */
@Composable
private fun SmallPhoto(look: OpponentLook?, strength: Strength?, boss: BossFaces?, style: Palette, rock: () -> Float, modifier: Modifier) {
    Box(modifier.slanted(rock).testTag(OPPONENT_PHOTO_TAG)) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(SMALL_PHOTO)
                .shadow(3.dp, RectangleShape, clip = false)
                .background(style.card)
                .padding(3.dp),
        ) {
            PhotoContent(look, strength, boss, SMALL_PHOTO - 6.dp)
        }
        Tape(style, Modifier.offset(x = 15.dp, y = (-6).dp).rotate(4f).size(width = 32.dp, height = 9.dp))
    }
}

/** Every photo's slant, in degrees: turned a little to the left. */
private const val PHOTO_SLANT = -3f

/**
 * A photo's slant, and its [rock] round its tape: one layer that turns round the photo's middle and
 * shifts so the middle of its top edge, under the tape, stays where the slant alone puts it. Read
 * only while drawing; at rest it is the slant alone.
 */
private fun Modifier.slanted(rock: () -> Float): Modifier = graphicsLayer {
    val turn = rock()
    rotationZ = PHOTO_SLANT + turn
    if (turn != 0f) {
        // The top edge's middle sits half the height above the photo's middle; turned by a, it moves to (h sin a, -h cos a).
        val half = size.height / 2
        val rest = PHOTO_SLANT * PI.toFloat() / 180f
        val now = (PHOTO_SLANT + turn) * PI.toFloat() / 180f
        translationX = half * (sin(rest) - sin(now))
        translationY = half * (cos(now) - cos(rest))
    }
}

/**
 * The clock of the photo's rock (motion.md, "The photo rocks when the face changes"): it plays each
 * time the photo shows another face, whatever the mood or the boss behind it, and never while the
 * face stays the same, as when a boss's one beaten face stands for three moods. Not as the game
 * opens, and not between two people, who have no photo. With animations removed the face just
 * changes.
 */
@Composable
private fun rememberPhotoRock(look: OpponentLook?, strength: Strength?, boss: BossFaces?): Timeline =
    rememberChangeTimeline(look?.let { Faces.of(it.mood, strength, boss) }, PhotoRock.LENGTH) { old, new -> old != null && new != null }

/** What a photo holds, [face] dp across: the computer's face. Only a game against the computer has a photo. */
@Composable
private fun PhotoContent(look: OpponentLook?, strength: Strength?, boss: BossFaces?, face: Dp) {
    if (look != null) Face(Faces.of(look.mood, strength, boss), face)
}

/** The game screen's top row; tests measure from its bottom. */
const val TOP_ROW_TAG = "top row"

/** The opponent's photo above the board, in each of its sizes; tests find it by this tag. */
const val OPPONENT_PHOTO_TAG = "opponent photo"

@Composable
private fun bubbleText(bubble: Bubble): String = stringResource(
    when (bubble) {
        Bubble.GOOD_LUCK -> R.string.bubble_good_luck
        Bubble.YOUR_MOVE -> R.string.bubble_your_move
        Bubble.HEY -> R.string.bubble_hey
        Bubble.OUCH -> R.string.bubble_ouch
        Bubble.WELL_PLAYED -> R.string.bubble_well_played
        Bubble.AGAIN -> R.string.bubble_again
        Bubble.TAKE_IT_BACK -> R.string.bubble_take_it_back
        Bubble.STOPPED -> R.string.bubble_stopped
    },
)

/** Short handwritten words: the theme's display style at 24 sp. */
internal val HAND: TextStyle
    @Composable @ReadOnlyComposable
    get() = NoteText.display.copy(fontSize = 24.sp, lineHeight = TextUnit.Unspecified)

@Composable
private fun SpeechBubble(text: String, style: Palette, modifier: Modifier) {
    val shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 3.dp)
    Text(
        text,
        style = HAND,
        color = style.blue,
        maxLines = 1,
        modifier = modifier
            .background(style.card, shape)
            .border(1.5.dp, style.blue, shape)
            .padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 4.dp),
    )
}

/** A strip of tape on a note or a photo. */
@Composable
internal fun Tape(style: Palette, modifier: Modifier) {
    Box(modifier.background(style.tape))
}

/**
 * A side's line: its piece, its name in its ink, its tally and its score. A pen stroke under the
 * name marks the side to move. TalkBack reads it as one sentence, with any [extra] after it (after a
 * capture on a pearl, "A pearl counts double"; the computer's dots left), and announces changes. A [compact] line, for the top row of a small phone,
 * is smaller and has no tally; when [nameMayGo], the name gives way if the line is too narrow for
 * it, and the piece and the ink still say whose line it is.
 *
 * Between two people ([loop]) a pen loop goes round the piece and name of the side to move in
 * place of the stroke (game-screens.md, "Whose turn between two players"), with room for it before
 * the tally on both lines, so neither line moves when the turn passes. The line then speaks when
 * its score changes but not when the turn passes: [TurnHeard] says the turn once.
 */
@Composable
private fun SideLine(
    player: Player,
    name: String,
    score: Int,
    toMove: Boolean,
    style: Palette,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    swell: () -> Float = { 1f },
    onTally: (LayoutCoordinates) -> Unit = {},
    nameMayGo: Boolean = false,
    extra: String? = null,
    loop: Boolean = false,
) {
    val ink = style.ink(player)
    // The pen stroke is drawn left to right under the side whose turn begins (motion.md, "Placing a dot"); between two
    // people the loop is drawn round it (motion.md, "Whose turn between two people").
    val marked = rememberChangeTimeline(toMove, if (loop) WhoseTurn.LOOP else Placing.PEN_STROKE) { old, new -> !old && new }
    val side = stringResource(if (toMove) R.string.side_to_move else R.string.side_waiting, name, score)
    val description = if (extra == null) side else "$side, $extra"
    val heard = remember { LineSeen(score, toMove) }
    if (score != heard.score) {
        heard.live = true
    } else if (toMove != heard.toMove) {
        heard.live = false
    }
    heard.score = score
    heard.toMove = toMove
    val live = !loop || heard.live
    val circled = loop && toMove
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (loop) (if (compact) 10.dp else 18.dp) else if (compact) 4.dp else 8.dp),
        modifier = modifier
            .height(SIDE_LINE)
            .clearAndSetSemantics {
                contentDescription = description
                if (live) liveRegion = LiveRegionMode.Polite
                if (circled) turnLoop = true
            },
    ) {
        // A 12 dp dot, as on the board at 24 dp spacing; on a small phone 6/7 of that.
        val piece = @Composable { Piece(player, style, Modifier.size(pieceBox(if (compact) 72f / 7 else 12f))) }
        val named = @Composable { place: Modifier ->
            Text(
                name,
                style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ink,
                maxLines = 1,
                modifier = place,
            )
        }
        if (loop) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
                modifier = if (circled) Modifier.turnLoop(ink) { WhoseTurn.loop(marked.now) } else Modifier,
            ) {
                piece()
                named(Modifier)
            }
        } else {
            piece()
            named(
                (if (nameMayGo) Modifier.weight(1f, fill = false).givesWay() else Modifier)
                    .then(if (toMove) Modifier.penStroke(ink) { phase(marked.now, 0f, Placing.PEN_STROKE, Ease.OUT) } else Modifier),
            )
        }
        if (!compact) Tally(score, ink, Modifier.onGloballyPositioned(onTally))
        Text(
            score.toString(),
            style = if (compact) NoteText.score.copy(fontSize = 18.sp) else NoteText.score,
            color = ink,
            modifier = Modifier
                .then(if (compact) Modifier.onGloballyPositioned(onTally) else Modifier)
                .graphicsLayer {
                    val size = swell()
                    scaleX = size
                    scaleY = size
                },
        )
    }
}


/**
 * A side's piece in the theme's shape (pieces.md, "Beyond the board"). Both sides are drawn at one
 * dot size, at which the wider of the two fills the box: in Notebook the dot size is 6/7 of the
 * box, so a diamond of 7/6 of the dot size fills it. Each piece is centred by its own outline, so
 * a comet's head sits low and to the right, its tail reaching up and to the left.
 */
@Composable
internal fun Piece(player: Player, style: Palette, modifier: Modifier) {
    val ink = style.ink(player)
    val look = BoardStyle.current.look
    val piece = if (player == Player.RED) look.red else look.blue
    Canvas(modifier) {
        val dot = size.minDimension / look.pieceReach()
        drawPiece(piece, center - piece.bounds(dot).center, dot, ink)
    }
}

/** How wide a box holds both sides' pieces, in dot sizes: 7/6 in Notebook, for its diamond. */
private fun BoardLook.pieceReach(): Float = maxOf(red.bounds(1f).maxDimension, blue.bounds(1f).maxDimension)

/** The box for a side's piece drawn at a dot size of [dot] dp (the score row's 12 dp). */
@Composable
@ReadOnlyComposable
private fun pieceBox(dot: Float): Dp = (dot * BoardStyle.current.look.pieceReach()).dp

/** The canvas's pen stroke under a name: a slightly wavy line, 4 dp under the text, drawn as far as [drawn] says. */
private fun Modifier.penStroke(ink: Color, drawn: () -> Float = { 1f }): Modifier = drawWithContent {
    drawContent()
    val w = size.width + 10.dp.toPx()
    val left = -4.dp.toPx()
    val top = size.height - 1.dp.toPx()
    val unit = 1.dp.toPx()
    val path = Path().apply {
        moveTo(left + 2 * unit, top + 5 * unit)
        quadraticTo(left + w * 0.4f, top + unit, left + w * 0.7f, top + 4 * unit)
        quadraticTo(left + w, top + 7 * unit, left + w - 2 * unit, top + 3 * unit)
    }
    val part = drawn()
    if (part <= 0f) return@drawWithContent
    val shown = if (part >= 1f) {
        path
    } else {
        val measure = PathMeasure()
        measure.setPath(path, false)
        Path().also { measure.getSegment(0f, measure.length * part, it, true) }
    }
    drawPath(shown, ink, style = Stroke(width = 2.2f * unit, cap = StrokeCap.Round))
}

/** The score and turn a [SideLine] last showed, and whether its last change was to its score, which it speaks. */
private class LineSeen(var score: Int, var toMove: Boolean) {
    var live = false
}

/** Set on a side's line while the pen loop goes round it, for tests. */
val TurnLoop = SemanticsPropertyKey<Boolean>("TurnLoop")
private var SemanticsPropertyReceiver.turnLoop by TurnLoop

/** The points of [turnLoop]'s line. */
private const val LOOP_STEPS = 64

/**
 * The pen loop round the side to move between two people (draw.py, `turn_loop`; canvas frames
 * `turn-*`): in [ink], 2.2 dp, once round the piece and the name from the lower left, clockwise,
 * and a little past its start, the end running just inside it as a pen does. It reaches 10 dp past
 * the box at each end and 7 dp above and below, and is drawn as far as [drawn] says. Every theme
 * draws it the same: the hand-drawn line, without glow.
 */
private fun Modifier.turnLoop(ink: Color, drawn: () -> Float): Modifier = drawWithCache {
    val left = -10.dp.toPx()
    val top = -7.dp.toPx()
    val wide = size.width + 20.dp.toPx()
    val high = size.height + 14.dp.toPx()
    // draw.py's loop in a 100 x 40 box, stretched over the piece and the name.
    val path = Path()
    for (i in 0..LOOP_STEPS) {
        val a = (165.0 + 380.0 * i / LOOP_STEPS) * PI / 180
        val k = 1 - 0.09 * i / LOOP_STEPS + 0.025 * sin(3 * a)
        val x = left + (50 + 48 * k * cos(a)).toFloat() / 100 * wide
        val y = top + (20 + 18 * k * sin(a) - 1.2 * cos(a)).toFloat() / 40 * high
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    val measure = PathMeasure().apply { setPath(path, false) }
    val pen = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    onDrawWithContent {
        drawContent()
        val part = drawn()
        when {
            part >= 1f -> drawPath(path, ink, style = pen)
            part > 0f -> drawPath(Path().also { measure.getSegment(0f, measure.length * part, it, true) }, ink, style = pen)
        }
    }
}

/** The most marks a tally draws; the score beside it gives the rest. Keeps the line on a 320 dp phone. */
private const val TALLY_MARKS = 15

/** A score as ink tally marks, in fives (docs/design/canvas/draw.py, `tally`). */
@Composable
private fun Tally(score: Int, ink: Color, modifier: Modifier = Modifier) {
    val marks = score.coerceIn(0, TALLY_MARKS)
    val groups = ceil(marks / 5f).toInt().coerceAtLeast(1)
    Canvas(modifier.size(width = 24.dp * groups, height = 18.dp)) {
        val u = 1.dp.toPx()
        val path = Path()
        for (i in 0 until marks) {
            val group = i / 5
            val k = i % 5
            val x0 = group * 24f
            if (k < 4) {
                val x = x0 + 2 + k * 4.5f
                val y = 2 + (k % 2) * 0.6f
                val bend = if (k % 2 == 0) 0.6f else -0.6f
                path.moveTo(x * u, y * u)
                path.quadraticTo((x + bend) * u, (y + 7) * u, x * u, (y + 14 - k % 2) * u)
            } else {
                path.moveTo((x0 - 1) * u, 14 * u)
                path.quadraticTo((x0 + 9) * u, 9 * u, (x0 + 19) * u, 3 * u)
            }
        }
        drawPath(path, ink, style = Stroke(width = 1.8f * u, cap = StrokeCap.Round))
    }
}

/** The hand-cut shape of a tool in the tool bar (the canvas's `toolbar`). */
internal val TOOL_SHAPE = RoundedCornerShape(topStart = 14.dp, topEnd = 18.dp, bottomEnd = 12.dp, bottomStart = 20.dp)

/**
 * An open-ended game's tool bar (canvas frame `game-free-open`; draw.py, `free_toolbar`): Stop at
 * the left, and in free play Undo at the right, where the campaign keeps its Undo, in a row of five
 * places, or of three beside the board (canvas frame `wide-side-two`). Stop opens Stop's note
 * ([onStop]); it never stops on one tap.
 */
@Composable
private fun OpenEndedTools(
    ui: GameUiState,
    enabled: Boolean,
    style: Palette,
    gap: Dp,
    onUndo: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier,
    places: Int = 5,
    height: Dp = 56.dp,
) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(gap)) {
        FreeTool(stringResource(R.string.game_stop), Doodles.FLAG, enabled && ui.canStop && !ui.thinking, style, onStop, Modifier.weight(1f), height)
        repeat(places - 2) { Spacer(Modifier.weight(1f)) }
        if (ui.vsComputer) {
            FreeTool(stringResource(R.string.game_undo), Doodles.UNDO, enabled && ui.canUndo && !ui.thinking, style, onUndo, Modifier.weight(1f), height)
        } else {
            Spacer(Modifier.weight(1f))
        }
    }
}

/**
 * The tool bar's place after a stop (motion.md, "Stop and Done"): the collector's row, which slides
 * up as the [stopping] clock plays; when the computer stopped, the player's tool bar first slides
 * down and away. When the player stopped against the computer, only the line "The computer captures
 * what is left." comes up: the computer collects by itself. Beside the board the row is [stacked]
 * and its tools [height] dp tall (canvas frame `wide-side-collect`).
 */
@Composable
private fun AfterStop(
    ui: GameUiState,
    human: Player,
    names: Names,
    style: Palette,
    stopping: Timeline,
    gap: Dp,
    onUndo: () -> Unit,
    onDone: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier,
    stacked: Boolean = false,
    height: Dp = 56.dp,
) {
    val stop = ui.stopMoment
    val computerStopped = ui.vsComputer && stop != null && stop.by != human
    val barLeaving by remember(stopping, computerStopped) { derivedStateOf { computerStopped && stopping.now < StopTimes.TOOLS_OUT } }
    if (barLeaving) {
        val leaving = modifier.graphicsLayer { translationY = StopTimes.toolsOut(stopping.now) * size.height }
        if (stacked) {
            OpenEndedTools(ui, enabled = false, style, gap, onUndo, onStop, leaving.height(height), places = 3, height = height)
        } else {
            OpenEndedTools(ui, enabled = false, style, gap, onUndo, onStop, leaving)
        }
    }
    val comingUp = modifier.graphicsLayer { translationY = (1f - if (stop != null) StopTimes.row(stopping.now) else 1f) * size.height }
    val collector = ui.state.stopper?.opponent ?: return
    if (ui.vsComputer && collector != human) {
        Box(comingUp, contentAlignment = Alignment.CenterStart) {
            Text(stringResource(R.string.game_computer_collects), style = NoteText.label, color = style.pencil)
        }
    } else {
        val line = if (ui.vsComputer) stringResource(R.string.game_collect) else stringResource(R.string.game_collect_named, names.of(collector))
        CollectRow(line, onUndo.takeIf { ui.vsComputer }, undoEnabled = ui.canUndo && !ui.thinking, style, onDone, comingUp, stacked, height)
    }
}

/** A 2 dp outline in [ink], inside the edge, dashed for a tool that cannot be used now. */
internal fun Modifier.toolOutline(ink: Color, dashed: Boolean, shape: Shape): Modifier = drawBehind {
    val width = 2.dp.toPx()
    val effect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())) else null
    inset(width / 2) {
        drawOutline(shape.createOutline(size, layoutDirection, this), ink, style = Stroke(width = width, pathEffect = effect))
    }
}

/**
 * The campaign's mission note, taped in the top right corner; [MissionNoteContent] fills it. With
 * [onClick] the whole note is a button that opens the level note (game-screens.md, "The level
 * note"), and it tells [onPlaced] where it is on the screen.
 */
@Composable
private fun MissionNote(
    style: Palette,
    modifier: Modifier,
    width: Dp,
    onClick: (() -> Unit)?,
    onPlaced: ((Rect) -> Unit)?,
    hand: (() -> Float)?,
    shown: () -> Float,
    content: @Composable () -> Unit,
) {
    val label = stringResource(R.string.mission_show_rules)
    val note = @Composable {
        Box(
            Modifier
                .width(width)
                .then(if (onPlaced != null) Modifier.onGloballyPositioned { onPlaced(it.boundsInRoot()) } else Modifier)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(interactionSource = null, indication = null, onClickLabel = label, role = Role.Button, onClick = onClick)
                    } else {
                        Modifier
                    },
                )
                .shadow(4.dp, RectangleShape, clip = false)
                .background(style.card)
                .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 9.dp),
        ) { content() }
        Tape(style, Modifier.offset(x = 44.dp, y = (-8).dp).rotate(-4f).size(width = 44.dp, height = 16.dp))
    }
    Box(modifier.padding(top = 6.dp, end = 12.dp).rotate(2f)) {
        if (hand == null) {
            note()
        } else {
            // The note shows as the caller says; the hand fades by itself.
            Box(Modifier.graphicsLayer { alpha = shown() }) { note() }
            // The level note's step: the hand under the note, upright, its fingertip on the note's lower edge a little
            // left of the middle (draw.py, `door_note`: at 45% of the width, 3 dp inside).
            PointingHand(
                Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = width * 0.45f - HAND_TIP_X, y = HAND_HEIGHT - HAND_TIP_Y - 3.dp)
                    .rotate(-2f)
                    .graphicsLayer { alpha = hand() },
            )
        }
    }
}

/** The tutorial's hand is 48 x 56 dp ([PointingHand]). */
private val HAND_HEIGHT = 56.dp

/** Drawn only if it fits whole: a text that would be cut gives way, taking no room. */
private fun Modifier.givesWay(): Modifier = layout { measurable, constraints ->
    if (measurable.maxIntrinsicWidth(constraints.maxHeight) > constraints.maxWidth) {
        layout(0, 0) {}
    } else {
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
}

/**
 * The clock of the out-of-dots note (motion.md, "Out of dots"): it waits for the player's last dot
 * to play out, then runs while the tool bar leaves and the note comes up. A game already out of
 * dots when the screen opens, and every game with animations removed, starts at the end.
 */
@Composable
private fun rememberOutOfDotsTimeline(ui: GameUiState, moment: Timeline): Timeline {
    val on = ui.outOfDots != null
    val reduce = LocalReduceMotion.current
    val outAtStart = remember(ui.round) { on }
    val clock = remember(ui.round) { Animatable(if (outAtStart) OutOfDots.LENGTH else 0f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(ui.round, on, reduce) {
        when {
            !on -> clock.snapTo(0f)
            reduce || outAtStart -> clock.snapTo(OutOfDots.LENGTH)
            else -> {
                val playOut = ui.moment?.playOut ?: 0f
                snapshotFlow { moment.now >= playOut }.first { it }
                clock.animateTo(OutOfDots.LENGTH, tween(OutOfDots.LENGTH.toInt(), easing = LinearEasing))
            }
        }
    }
    return remember(clock) { Timeline(clock, OutOfDots.LENGTH, scope) }
}

/**
 * The note in the tool bar's place once the player is out of dots (canvas frames `count-2-18-out`,
 * `count-4-18-out`): "Out of dots!" in handwriting, Highlighter, writing in as far as [written]
 * says, then the [dots] the computer still places. TalkBack reads it once.
 */
@Composable
private fun OutOfDotsNote(dots: Int, style: Palette, written: () -> Float, modifier: Modifier) {
    val head = stringResource(R.string.out_of_dots_head)
    val line = pluralStringResource(R.plurals.out_of_dots_line, dots, dots)
    Box(
        modifier
            .fillMaxWidth()
            .height(OUT_OF_DOTS_NOTE)
            .rotate(-0.6f)
            .clearAndSetSemantics {
                contentDescription = "$head $line"
                liveRegion = LiveRegionMode.Polite
            },
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .shadow(4.dp, RectangleShape, clip = false)
                .background(style.card)
                .padding(start = 14.dp, end = 14.dp, top = 3.dp, bottom = 4.dp),
        ) {
            Text(head, style = HAND, color = style.highlighter, maxLines = 1, modifier = Modifier.writeIn(written))
            Text(line, style = NoteText.label.copy(fontWeight = FontWeight.Medium), color = style.pencil, maxLines = 1)
        }
        Tape(style, Modifier.offset(x = 22.dp, y = (-8).dp).rotate(-3f).size(width = 44.dp, height = 16.dp))
    }
}

/** The out-of-dots note's height: the tool bar's 64 dp less 6 dp of paper under it. */
private val OUT_OF_DOTS_NOTE = 58.dp
