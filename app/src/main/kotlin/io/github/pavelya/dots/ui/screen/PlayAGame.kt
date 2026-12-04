package io.github.pavelya.dots.ui.screen

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dots.engine.Game
import dots.engine.GameRecord
import dots.engine.GameSettings
import dots.engine.GameState
import dots.engine.Player
import dots.log.GameLogEntry
import io.github.pavelya.dots.R
import io.github.pavelya.dots.data.AppSettings
import io.github.pavelya.dots.data.BoardSize
import io.github.pavelya.dots.data.GameLength
import io.github.pavelya.dots.data.GameMode
import io.github.pavelya.dots.ui.board.BoardStyle
import io.github.pavelya.dots.ui.board.BoardView
import io.github.pavelya.dots.ui.motion.NoteMotion
import io.github.pavelya.dots.ui.motion.dim
import io.github.pavelya.dots.ui.motion.rememberNoteMotion
import io.github.pavelya.dots.ui.motion.slideUp
import io.github.pavelya.dots.ui.theme.Palette

/** The hand-cut shape of the big cards (the wireframe's border-radius). */
private val CARD_SHAPE = RoundedCornerShape(topStart = 16.dp, topEnd = 20.dp, bottomEnd = 14.dp, bottomStart = 22.dp)

/**
 * The note 1 vs 1 on the map opens, as the wireframes' frame "Play a game" draws it, under the
 * title 1 vs 1: a ruled note taped at the bottom of the screen with two big cards, Against the
 * computer (free play) and Two players. A card resumes its mode's [saved] game, or starts a new one
 * at once with the board size and game length in [settings].
 *
 * The small link under the cards opens the setup on the same note (canvas frames `play-setup` and
 * `small-play-setup`): Board and Game length, each a row of three choices, and one line on the
 * length chosen. [onSettings] applies a change to the saved settings for the next games (decision
 * 0025: Short, Long or Open-ended). With the setup open, a card starts a new game; if that mode has
 * a saved game, a second note is taped over the cards and asks first (canvas frame `play-replace`):
 * it shows the saved game on a small board, and Keep it or New game.
 *
 * [onPlay] gets the mode and whether to start a new game even though one is saved. Close, Back
 * or a tap on the map around the note closes it ([onClose]); while the second note asks, Back
 * returns to the setup. It slides up as the map behind it dims, and down as it leaves ([motion]).
 */
@Composable
fun PlayAGameNote(
    saved: Map<GameMode, GameLogEntry>,
    settings: AppSettings,
    onSettings: (change: (AppSettings) -> AppSettings) -> Unit,
    onPlay: (mode: GameMode, replace: Boolean) -> Unit,
    onClose: () -> Unit,
    motion: NoteMotion = rememberNoteMotion(),
) {
    val style = Palette.current
    var setup by rememberSaveable { mutableStateOf(false) }
    var askingKey by rememberSaveable { mutableStateOf<String?>(null) }
    val asking = GameMode.of(askingKey)?.takeIf { it in saved }
    BackHandler(enabled = asking != null) { askingKey = null }
    val title = stringResource(R.string.map_vs_title)
    fun choose(mode: GameMode) {
        when {
            !setup -> onPlay(mode, false)
            mode in saved -> askingKey = mode.key
            else -> onPlay(mode, true)
        }
    }
    // The second note stays drawn while it slides down, with the game it showed.
    val replacing = rememberNoteMotion(asking != null)
    val lastAsked = remember { arrayOfNulls<GameMode>(1) }
    if (asking != null) lastAsked[0] = asking
    BoxWithConstraints(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier.fillMaxSize().dim(style.scrim) { motion.up }.semantics { paneTitle = title },
    ) {
        val small = maxHeight < 700.dp
        val cardHeight = when {
            setup -> if (small) 64.dp else 80.dp
            small -> 72.dp
            else -> 88.dp
        }
        // The setup's rows sit closer together than the cards alone (draw.py, `setup_note`).
        val gap = when {
            !setup -> 12.dp
            small -> 8.dp
            else -> 10.dp
        }
        val pad = if (setup && small) 12.dp else 16.dp
        val tallest = maxHeight - 40.dp
        // A tap on the map around the note closes it; the note takes its own taps.
        Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { onClose() } })
        Box(
            Modifier
                .slideUp { motion.up }
                .padding(start = 10.dp, end = 10.dp, bottom = 14.dp, top = 24.dp)
                .rotate(0.6f)
                // Under the second note, the setup is out of reach, also for TalkBack.
                .then(if (asking != null) Modifier.clearAndSetSemantics {} else Modifier),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(gap),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = tallest)
                    .shadow(6.dp, RectangleShape, clip = false)
                    .background(style.card)
                    .ruled(style.blue.copy(alpha = 0.12f))
                    .verticalScroll(rememberScrollState())
                    .padding(start = pad, end = pad, bottom = pad, top = if (setup) pad - 4.dp else pad),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title,
                        style = NoteText.display.copy(fontSize = 38.sp, lineHeight = 40.sp),
                        color = style.blue,
                        modifier = Modifier.weight(1f).semantics { heading() },
                    )
                    CloseIcon(style, onClose)
                }
                if (setup) Setup(settings, style, small, gap, onSettings)
                Column(
                    verticalArrangement = Arrangement.spacedBy(gap),
                    modifier = Modifier.padding(top = if (!setup) 0.dp else if (small) 2.dp else 6.dp),
                ) {
                    val side = if (setup && small) 10.dp else 14.dp
                    PlayCard(
                        title = R.string.play_card_computer,
                        detail = when {
                            setup -> R.string.play_card_new
                            GameMode.FREE_PLAY in saved -> R.string.play_card_resume
                            else -> R.string.play_card_computer_detail
                        },
                        icon = remember(style) { Doodles.smile(style.paper) },
                        background = style.blue,
                        style = style,
                        height = cardHeight,
                        side = side,
                        onClick = { choose(GameMode.FREE_PLAY) },
                    )
                    PlayCard(
                        title = R.string.play_two,
                        detail = when {
                            setup -> R.string.play_card_new
                            GameMode.TWO_PLAYERS in saved -> R.string.play_card_resume
                            else -> R.string.play_card_two_detail
                        },
                        icon = remember(style) { Doodles.people(style.paper, style.paper) },
                        background = style.red,
                        style = style,
                        height = cardHeight,
                        side = side,
                        onClick = { choose(GameMode.TWO_PLAYERS) },
                    )
                }
                if (!setup) SetupLink(settings, style) { setup = true }
            }
            Tape(style, Modifier.offset(x = 30.dp, y = (-8).dp).rotate(-4f).size(width = 56.dp, height = 16.dp))
        }
        val shown = asking ?: lastAsked[0]
        val entry = shown?.let { saved[it] }
        if (shown != null && entry != null && !replacing.gone) {
            ReplaceNote(
                mode = shown,
                entry = entry,
                length = settings.length,
                style = style,
                onKeep = { askingKey = null },
                onReplace = { onPlay(shown, true) },
                open = replacing.open,
                modifier = Modifier.slideUp { replacing.up }.padding(start = 22.dp, end = 22.dp, bottom = 30.dp),
            )
        }
    }
}

/** The note's ruled lines, 24 dp apart, as the notebook's page. */
private fun Modifier.ruled(ink: Color): Modifier = drawBehind {
    val step = 24.dp.toPx()
    var y = step
    while (y < size.height) {
        drawLine(ink, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        y += step
    }
}

@Composable
private fun CloseIcon(style: Palette, onClose: () -> Unit) {
    val label = stringResource(R.string.close)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .offset(x = 10.dp)
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClose)
            .semantics { contentDescription = label },
    ) {
        Icon(remember(style) { Doodles.icon(Doodles.CLOSE, style.pencil, width = 2f) }, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(24.dp))
    }
}

/** A big card: the button of one mode, with its icon, its name in handwriting, one line under it and a play triangle. */
@Composable
private fun PlayCard(
    @StringRes title: Int,
    @StringRes detail: Int,
    icon: ImageVector,
    background: Color,
    style: Palette,
    height: Dp,
    side: Dp,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        // Narrow sides leave the name more room, as the small setup's cards do (draw.py, `play_card`).
        horizontalArrangement = Arrangement.spacedBy(if (side < 14.dp) side - 4.dp else 12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(CARD_SHAPE)
            .background(background)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = side),
    ) {
        // A short card, on a small phone, gives its room to the name.
        val iconSize = when {
            height < 72.dp -> 34.dp
            height < 88.dp -> 40.dp
            else -> 52.dp
        }
        Icon(icon, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(iconSize))
        Column(Modifier.weight(1f)) {
            // A long name shrinks to fit, never below the 24 sp that Caveat needs.
            BasicText(
                stringResource(title),
                style = NoteText.display.copy(fontSize = 28.sp, lineHeight = 32.sp, color = style.paper),
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 24.sp, maxFontSize = 28.sp),
            )
            Text(stringResource(detail), style = NoteText.small.copy(fontSize = 13.sp), color = style.paper.copy(alpha = 0.9f))
        }
        Icon(remember(style) { Doodles.play(style.paper) }, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(22.dp))
    }
}

/** The small link under the cards: the board size and game length the next game gets, and "change". */
@Composable
private fun SetupLink(settings: AppSettings, style: Palette, onClick: () -> Unit) {
    val size = stringResource(R.string.settings_board_size, settings.boardSize.points, settings.boardSize.points)
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            stringResource(R.string.play_setup_link, size, stringResource(lengthName(settings.length))),
            style = NoteText.small.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline),
            color = style.graphite,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 14.dp),
        )
    }
}

/**
 * Board size and game length for the next games (canvas frame `play-setup`): each a row of three
 * choices, a board size with a small square of squared paper, denser for a bigger board, and a
 * length with each side's dots; then one line on the length chosen. On a [small] phone the choices
 * are lower.
 */
@Composable
private fun Setup(settings: AppSettings, style: Palette, small: Boolean, gap: Dp, onSettings: ((AppSettings) -> AppSettings) -> Unit) {
    val height = if (small) 48.dp else 56.dp
    SetupRow(R.string.settings_board, style, gap) {
        for (size in BoardSize.entries) {
            Choice(
                label = stringResource(R.string.settings_board_size, size.points, size.points),
                detail = null,
                lines = sizeLines(size),
                selected = settings.boardSize == size,
                height = height,
                style = style,
            ) { onSettings { it.copy(boardSize = size) } }
        }
    }
    SetupRow(R.string.settings_length, style, gap) {
        for (length in GameLength.entries) {
            val dots = AppSettings.dotsFor(settings.boardSize, length)
            Choice(
                label = stringResource(lengthName(length)),
                detail = if (dots == null) stringResource(R.string.length_open_detail) else pluralStringResource(R.plurals.length_dots, dots, dots),
                lines = null,
                selected = settings.length == length,
                height = height,
                style = style,
            ) { onSettings { it.copy(length = length) } }
        }
    }
    LengthLine(settings, style)
}

/** A row of the setup under its label, which sits a little closer to it than the rows to each other. */
@Composable
private fun SetupRow(@StringRes label: Int, style: Palette, gap: Dp, content: @Composable RowScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(gap - 4.dp)) {
        Text(stringResource(label), style = NoteText.label, color = style.graphite, modifier = Modifier.semantics { heading() })
        Row(horizontalArrangement = Arrangement.spacedBy(gap), modifier = Modifier.fillMaxWidth().selectableGroup(), content = content)
    }
}

/** The lines across a board size's picture: more for a bigger board (draw.py, `size_pic`). */
private fun sizeLines(size: BoardSize): Int = when (size) {
    BoardSize.SMALL -> 4
    BoardSize.STANDARD -> 5
    BoardSize.LARGE -> 7
}

/** The line under the lengths, for the one chosen: how the game ends. */
@Composable
private fun LengthLine(settings: AppSettings, style: Palette) {
    val dots = settings.dotsPerPlayer
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (dots == null) {
            Icon(remember(style) { Doodles.icon(Doodles.FLAG, style.graphite, width = 2f) }, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(16.dp))
        }
        Text(
            if (dots == null) stringResource(R.string.length_line_open) else pluralStringResource(R.plurals.length_line_dots, dots, dots),
            style = NoteText.small.copy(fontWeight = FontWeight.Bold),
            color = style.graphite,
        )
    }
}

/**
 * One choice: filled blue when chosen, outlined in pale blue otherwise, in the tool shape. A board
 * size has its picture, a square of squared paper with [lines] lines each way.
 */
@Composable
private fun RowScope.Choice(label: String, detail: String?, lines: Int?, selected: Boolean, height: Dp, style: Palette, onClick: () -> Unit) {
    val ink = if (selected) style.paper else style.blue
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .weight(1f)
            .height(height)
            .clip(TOOL_SHAPE)
            .background(if (selected) style.blue else style.card)
            .toolOutline(if (selected) style.blue else style.bluePale, dashed = false, TOOL_SHAPE)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            lines?.let { SizePicture(it, ink, Modifier.size(20.dp)) }
            BasicText(
                label,
                style = CHOICE_TEXT.copy(color = ink),
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = if (lines != null) 15.sp else 14.sp),
            )
        }
        detail?.let { Text(it, style = NoteText.small, color = ink, maxLines = 1) }
    }
}

/** A board size's picture: a square of squared paper, [lines] lines each way (draw.py, `size_pic`). */
@Composable
private fun SizePicture(lines: Int, ink: Color, modifier: Modifier) {
    Canvas(modifier) {
        val u = size.minDimension / 20f
        val stroke = 1.1.dp.toPx()
        for (k in 0 until lines) {
            val at = (2f + 16f * k / (lines - 1)) * u
            drawLine(ink, Offset(at, 2 * u), Offset(at, 18 * u), stroke, StrokeCap.Round)
            drawLine(ink, Offset(2 * u, at), Offset(18 * u, at), stroke, StrokeCap.Round)
        }
    }
}

private val CHOICE_TEXT: TextStyle
    @Composable @ReadOnlyComposable
    get() = NoteText.label.copy(lineHeight = 18.sp)

/**
 * With the setup open, before a new game takes the place of the saved one of its [mode] (canvas
 * frame `play-replace`): a second note taped over the cards. It shows the saved game ([entry]) on a
 * small board, with its board size, length, dots left and score, and says what starts instead, a
 * game of [length]. Keep it, or New game. While it is [open] it takes every tap on it.
 * Back, handled by [PlayAGameNote], is Keep it.
 */
@Composable
private fun ReplaceNote(
    mode: GameMode,
    entry: GameLogEntry,
    length: GameLength,
    style: Palette,
    onKeep: () -> Unit,
    onReplace: () -> Unit,
    open: Boolean,
    modifier: Modifier,
) {
    val title = stringResource(R.string.play_replace_question)
    val state = remember(entry) { runCatching { Game.from(entry.record).state }.getOrNull() }
    val settings = (entry.record as? GameRecord)?.settings
    val vsComputer = mode == GameMode.FREE_PLAY
    Box(
        modifier
            .rotate(-1.2f)
            // While it slides down it takes no taps, and TalkBack no longer reads it.
            .then(if (open) Modifier.pointerInput(Unit) { detectTapGestures { } }.semantics { paneTitle = title } else Modifier.clearAndSetSemantics {}),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RectangleShape, clip = false)
                .background(style.card)
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
        ) {
            Text(title, style = NoteText.headline.copy(fontWeight = FontWeight.Bold), color = style.blue, modifier = Modifier.semantics { heading() })
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                state?.let { SavedBoard(it, style) }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(stringResource(if (vsComputer) R.string.play_card_computer else R.string.play_two), style = NoteText.label, color = style.pencil)
                    savedSetup(settings, state)?.let { Text(it, style = NoteText.small, color = style.graphite) }
                    val red = stringResource(R.string.play_saved_score, stringResource(if (vsComputer) R.string.player_you else R.string.player_red), entry.red)
                    val blue = stringResource(R.string.play_saved_score, stringResource(if (vsComputer) R.string.player_computer else R.string.player_blue), entry.blue)
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = style.red)) { append(red) }
                            append(" · ")
                            withStyle(SpanStyle(color = style.blue)) { append(blue) }
                        },
                        style = NoteText.small.copy(fontWeight = FontWeight.Bold),
                        color = style.graphite,
                    )
                }
            }
            Text(stringResource(R.string.play_replace_ends, stringResource(lengthWord(length))), style = NoteText.small, color = style.graphite)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SmallButton(stringResource(R.string.play_keep), style, onKeep, Modifier.weight(1f), height = 56.dp, padding = PaddingValues(horizontal = 4.dp))
                BigButton(stringResource(R.string.play_replace), style, onReplace, Modifier.weight(2f))
            }
        }
        Tape(style, Modifier.offset(x = 130.dp, y = (-9).dp).rotate(3f).size(width = 60.dp, height = 16.dp))
    }
}

/**
 * The saved game's board, 96 dp across in a thin frame of the grid's ink: drawn as in the game, at
 * 24 dp between points, and shrunk to fit, so its pieces keep their size to the grid (the board's
 * pieces have a smallest size for a finger, too big for so small a board).
 */
@Composable
private fun SavedBoard(state: GameState, style: Palette) {
    val across = SAVED_BOARD - 6.dp
    val drawn = GAME_SPACING * maxOf(state.width, state.height)
    Box(Modifier.size(SAVED_BOARD).border(1.dp, style.grid).padding(3.dp), contentAlignment = Alignment.Center) {
        BoardView(
            state = state,
            style = BoardStyle.current,
            description = stringResource(R.string.play_saved_board),
            modifier = Modifier
                .requiredSize(GAME_SPACING * state.width, GAME_SPACING * state.height)
                .graphicsLayer {
                    val scale = across / drawn
                    scaleX = scale
                    scaleY = scale
                },
        )
    }
}

/** The saved game's board, with its frame. */
private val SAVED_BOARD = 96.dp

/** The spacing it is drawn at before it shrinks: the game's on a 360 dp phone. */
private val GAME_SPACING = 24.dp

/** The saved game's board size and length, and the player's dots left when it has a limit: "15 × 15 · Short · 9 dots left". */
@Composable
private fun savedSetup(settings: GameSettings?, state: GameState?): String? {
    settings ?: return null
    val parts = ArrayList<String>()
    parts += stringResource(R.string.settings_board_size, settings.width, settings.height)
    val size = BoardSize.entries.firstOrNull { it.points == settings.width && it.points == settings.height }
    val length = size?.let { GameLength.entries.firstOrNull { length -> AppSettings.dotsFor(size, length) == settings.dotsPerPlayer } }
    length?.let { parts += stringResource(lengthName(it)) }
    state?.dotsLeft(Player.RED)?.let { parts += pluralStringResource(R.plurals.game_dots_left, it, it) }
    return parts.joinToString(" · ")
}

@StringRes
private fun lengthWord(length: GameLength): Int = when (length) {
    GameLength.SHORT -> R.string.length_short_lower
    GameLength.LONG -> R.string.length_long_lower
    GameLength.OPEN_ENDED -> R.string.length_open_lower
}

/**
 * Before a new game takes the place of a saved one of the same mode (flows.md, "Saved games"): what
 * ends ([detail]), the button that starts the new game ([replace]), and Keep it.
 */
@Composable
internal fun ReplaceQuestion(style: Palette, detail: String, replace: String, onReplace: () -> Unit, onKeep: () -> Unit) {
    Text(
        stringResource(R.string.play_replace_question),
        style = NoteText.title,
        color = style.pencil,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    )
    Text(
        detail,
        style = NoteText.body,
        color = style.graphite,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    BigButton(replace, style, onReplace, Modifier.fillMaxWidth())
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            stringResource(R.string.play_keep),
            style = NoteText.label.copy(textDecoration = TextDecoration.Underline),
            color = style.blue,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = onKeep)
                .padding(horizontal = 12.dp, vertical = 14.dp),
        )
    }
}

@StringRes
private fun lengthName(length: GameLength): Int = when (length) {
    GameLength.SHORT -> R.string.length_short
    GameLength.LONG -> R.string.length_long
    GameLength.OPEN_ENDED -> R.string.length_open
}
