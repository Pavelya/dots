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
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import dots.engine.Game
import dots.engine.GameRecord
import dots.engine.GameSettings
import dots.engine.GameState
import dots.engine.Player
import dots.log.GameLogEntry
import io.github.pavelya.dots.R
import io.github.pavelya.dots.data.AppSettings
import io.github.pavelya.dots.data.BoardSize
import io.github.pavelya.dots.data.FreeSetup
import io.github.pavelya.dots.data.GameLength
import io.github.pavelya.dots.data.GameMode
import io.github.pavelya.dots.ui.board.BoardStyle
import io.github.pavelya.dots.ui.board.BoardView
import io.github.pavelya.dots.ui.motion.NoteMotion
import io.github.pavelya.dots.ui.motion.VsStep
import io.github.pavelya.dots.ui.motion.VsSwap
import io.github.pavelya.dots.ui.motion.dim
import io.github.pavelya.dots.ui.motion.rememberNoteMotion
import io.github.pavelya.dots.ui.motion.rememberStepMotion
import io.github.pavelya.dots.ui.motion.slideUp
import io.github.pavelya.dots.ui.theme.Palette
import kotlin.math.min
import kotlin.math.roundToInt
import androidx.compose.ui.geometry.lerp as lerpRect
import androidx.compose.ui.graphics.lerp as lerpColor

/** The hand-cut shape of the big cards (the wireframe's border-radius), corner by corner. */
private val CARD_CORNERS = listOf(16.dp, 20.dp, 14.dp, 22.dp)
private val CARD_SHAPE = RoundedCornerShape(topStart = CARD_CORNERS[0], topEnd = CARD_CORNERS[1], bottomEnd = CARD_CORNERS[2], bottomStart = CARD_CORNERS[3])

/** The two ways to play on 1 vs 1, in the order of their cards. */
private val MODES = listOf(GameMode.FREE_PLAY, GameMode.TWO_PLAYERS)

/**
 * The note 1 vs 1 on the map opens, in two steps (game-screens.md, "1 vs 1: who plays, then the
 * board"; canvas frames `vs-*`). It is taped at the bottom of the screen under the title 1 vs 1,
 * with a red 1 and a blue 1 as on the map.
 *
 * First **who plays**: two big cards, Against the computer (free play) and Two players, each with
 * the board and length its next game starts with ([settings]' setup of that mode), or "resume your
 * game" when that mode has a [saved] game. A card opens the second step, **its mode**: the card's
 * picture in a round badge of its ink, its name and one line. Then, with no saved game, the mode's
 * setup (Board, Game length and a line on the length) and Start. With a saved game, the game on a
 * small board, with New game and Resume; New game shows the setup with a red line saying the saved
 * game ends, and Start. [onSettings] applies a change to the settings: a choice changes only its
 * mode's setup.
 *
 * [onPlay] gets the mode and whether to start a new game (Start) or resume the saved one (Resume).
 * The Back icon returns to the cards; Back does too, or from the setup after New game, to the saved
 * game. Close, or a tap on the map around the note, closes it ([onClose]). It slides up as the map
 * behind it dims, and down as it leaves ([motion]); between the steps it moves as motion.md says
 * ([VsStep], [VsSwap]).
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
    // No mode chosen is the first step. The mode shown stays after Back, while the note goes back to the cards.
    var chosenKey by rememberSaveable { mutableStateOf<String?>(null) }
    var shownKey by rememberSaveable { mutableStateOf(GameMode.FREE_PLAY.key) }
    var newGame by rememberSaveable { mutableStateOf(false) }
    // Each card's tap opens its step afresh: on the saved game, if there is one.
    var visit by rememberSaveable { mutableIntStateOf(0) }
    val chosen = GameMode.of(chosenKey)
    val shown = GameMode.of(shownKey) ?: GameMode.FREE_PLAY
    val savedGame = saved[shown]
    val step = rememberStepMotion(chosen != null, VsStep)
    val swap = rememberStepMotion(newGame, VsSwap, key = visit)
    val morph = remember { Morph() }
    fun choose(mode: GameMode) {
        shownKey = mode.key
        newGame = false
        visit++
        chosenKey = mode.key
    }
    BackHandler(enabled = chosen != null) {
        if (newGame && savedGame != null) newGame = false else chosenKey = null
    }
    val vsTitle = stringResource(R.string.map_vs_title)
    val pane = if (chosen == null) vsTitle else stringResource(modeName(shown))
    // Each step is drawn only while it shows: both only while one turns into the other.
    val cardsShown by remember { derivedStateOf { step.up < 1f } }
    val modeShown by remember { derivedStateOf { step.up > 0f } }
    BoxWithConstraints(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier.fillMaxSize().dim(style.scrim) { motion.up },
    ) {
        val small = maxHeight < 700.dp
        // The note's rows (draw.py, `vs_note`): closer together, and nearer the edges, on a small phone.
        val gap = if (small) 8.dp else 10.dp
        val pad = if (small) 12.dp else 16.dp
        val tallest = maxHeight - 40.dp
        val nameStyle = NoteText.display.copy(fontSize = if (small) 26.sp else 28.sp, lineHeight = 30.sp)
        // A tap on the map around the note closes it; the note takes its own taps.
        Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { onClose() } })
        Box(
            Modifier
                .slideUp { motion.up }
                .padding(start = 10.dp, end = 10.dp, bottom = 14.dp, top = 24.dp)
                .rotate(0.6f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = tallest)
                    .shadow(6.dp, RectangleShape, clip = false)
                    .background(style.card)
                    .ruled(style.blue.copy(alpha = 0.12f))
                    .semantics { paneTitle = pane }
                    .verticalScroll(rememberScrollState())
                    .padding(start = pad, end = pad, bottom = pad, top = pad - 4.dp),
            ) {
                TitleRow(vsTitle, style, step, back = chosen != null, backShown = modeShown, onBack = { chosenKey = null }, onClose = onClose)
                Steps(step, morph) {
                    if (cardsShown || chosen == null) {
                        Cards(
                            settings = settings,
                            saved = saved,
                            style = style,
                            small = small,
                            step = step,
                            shown = shown,
                            morph = morph,
                            onChoose = ::choose,
                            modifier = Modifier.layoutId(StepPart.CARDS).padding(top = gap).inputOnlyIf(chosen == null),
                        )
                    }
                    if (modeShown || chosen != null) {
                        ModeStep(
                            mode = shown,
                            setup = settings.setup(shown),
                            savedGame = savedGame,
                            style = style,
                            small = small,
                            gap = gap,
                            nameStyle = nameStyle,
                            step = step,
                            swap = swap,
                            morph = morph,
                            onSetup = { change -> onSettings { it.withSetup(shown, change(it.setup(shown))) } },
                            onStart = { onPlay(shown, true) },
                            onResume = { onPlay(shown, false) },
                            onNewGame = { newGame = true },
                            modifier = Modifier.layoutId(StepPart.MODE).padding(top = gap - 4.dp).inputOnlyIf(chosen != null),
                        )
                    }
                    if (cardsShown && modeShown) {
                        Morphing(step, morph, shown, style, nameStyle, Modifier.layoutId(StepPart.MORPH))
                    }
                }
            }
            Tape(style, Modifier.offset(x = 30.dp, y = (-8).dp).rotate(-4f).size(width = 56.dp, height = 16.dp))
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

/** Takes no touches, and shows TalkBack nothing, unless [active]: a step on its way out can't be used. */
private fun Modifier.inputOnlyIf(active: Boolean): Modifier = if (active) {
    this
} else {
    this
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
            }
        }
        .clearAndSetSemantics {}
}

/**
 * The title row of both steps: 1 vs 1 in the map note's inks, Close at the right and, on the
 * second step, the Back icon at the left. The Back icon comes in as the step does ([step]), and
 * the title moves right to make room for it; it is drawn while [backShown] and works while [back].
 */
@Composable
private fun TitleRow(text: String, style: Palette, step: NoteMotion, back: Boolean, backShown: Boolean, onBack: () -> Unit, onClose: () -> Unit) {
    val title = remember(text, style) { sides(text, style) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (backShown || back) BackIcon(style, step, Modifier.inputOnlyIf(back), onBack)
        Text(
            title,
            style = NoteText.display.copy(fontSize = 38.sp, lineHeight = 40.sp),
            color = style.pencil,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        CloseIcon(style, onClose)
    }
}

/**
 * The title of 1 vs 1 in the two inks, as on the map: its first 1 in red, its last in blue, the
 * rest in pencil. It looks for the digits, so a translation can move the words.
 */
private fun sides(title: String, style: Palette): AnnotatedString = buildAnnotatedString {
    append(title)
    val first = title.indexOf('1')
    val last = title.lastIndexOf('1')
    if (first >= 0 && last > first) {
        addStyle(SpanStyle(color = style.red), first, first + 1)
        addStyle(SpanStyle(color = style.blue), last, last + 1)
    }
}

/** The Back icon, 48 dp, 12 dp into the note's margin (draw.py, `vs_title`); it takes room as far as the step has come. */
@Composable
private fun BackIcon(style: Palette, step: NoteMotion, modifier: Modifier, onBack: () -> Unit) {
    val label = stringResource(R.string.play_back)
    Box(
        modifier
            .layout { measurable, constraints ->
                val icon = measurable.measure(constraints)
                val width = ((icon.width - BACK_INTO_MARGIN.roundToPx()) * step.up).roundToInt()
                layout(width, icon.height) { icon.place(-BACK_INTO_MARGIN.roundToPx(), 0) }
            }
            .graphicsLayer { alpha = step.up },
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onBack)
                .semantics { contentDescription = label },
        ) {
            Icon(remember(style) { Doodles.icon(Doodles.BACK, style.pencil, width = 2f) }, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(24.dp))
        }
    }
}

/** How far the Back icon reaches into the note's margin. */
private val BACK_INTO_MARGIN = 12.dp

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

/** The parts of [Steps]: the cards, the mode's step, and what moves from one to the other. */
private enum class StepPart { CARDS, MODE, MORPH }

/**
 * The two steps under the title, one over the other: as tall as the cards at the first step, as
 * the mode's step at the second, and in between as far as the [step] has come. While they turn
 * into each other, what goes past the edge is cut off.
 */
@Composable
private fun Steps(step: NoteMotion, morph: Morph, content: @Composable () -> Unit) {
    Layout(
        content = content,
        modifier = Modifier
            .onPlaced { morph.root = it }
            .drawWithContent {
                val p = step.up
                if (p > 0f && p < 1f) clipRect { this@drawWithContent.drawContent() } else drawContent()
            },
    ) { measurables, constraints ->
        val loose = constraints.copy(minHeight = 0)
        val cards = measurables.firstOrNull { it.layoutId == StepPart.CARDS }?.measure(loose)
        val mode = measurables.firstOrNull { it.layoutId == StepPart.MODE }?.measure(loose)
        val height = when {
            cards != null && mode != null -> lerp(cards.height, mode.height, step.up)
            else -> (cards ?: mode)?.height ?: 0
        }
        val over = measurables.firstOrNull { it.layoutId == StepPart.MORPH }?.measure(Constraints.fixed(constraints.maxWidth, height))
        layout(constraints.maxWidth, height) {
            cards?.place(0, 0)
            mode?.place(0, 0)
            over?.place(0, 0)
        }
    }
}

/**
 * Where the parts that move from a card to the mode's badge are, in the steps' own coordinates:
 * each card, its picture and its name, and the badge, its picture and the name beside it.
 */
@Stable
private class Morph {
    var root: LayoutCoordinates? = null
    val rects = mutableStateMapOf<String, Rect>()

    fun rect(mode: GameMode, part: String): Rect? = rects["${mode.key}:$part"]
}

/** Tells [morph] where this is, as [part] of [mode]. */
private fun Modifier.tracked(morph: Morph, mode: GameMode, part: String): Modifier = onGloballyPositioned { coordinates ->
    val root = morph.root ?: return@onGloballyPositioned
    if (root.isAttached && coordinates.isAttached) {
        val rect = root.localBoundingBoxOf(coordinates, clipBounds = false)
        val key = "${mode.key}:$part"
        if (morph.rects[key] != rect) morph.rects[key] = rect
    }
}

private const val CARD = "card"
private const val PICTURE = "picture"
private const val NAME = "name"
private const val BADGE = "badge"
private const val BADGE_PICTURE = "badge-picture"
private const val BADGE_NAME = "badge-name"

/**
 * Between the steps, the card of [mode] turning into its badge (motion.md, "1 vs 1's two steps"):
 * its colour shrinks from the card into the round badge, and its picture and name move to their
 * places beside it, the name taking the mode's ink. The card and the badge hide while this draws them.
 */
@Composable
private fun Morphing(step: NoteMotion, morph: Morph, mode: GameMode, style: Palette, nameStyle: TextStyle, modifier: Modifier) {
    val ink = modeInk(mode, style)
    val picture = rememberVectorPainter(remember(mode, style) { modePicture(mode, style) })
    val measurer = rememberTextMeasurer()
    val name = stringResource(modeName(mode))
    val text = remember(name, nameStyle, measurer) { measurer.measure(name, nameStyle, maxLines = 1, softWrap = false) }
    Canvas(modifier) {
        val p = step.up
        if (p <= 0f || p >= 1f) return@Canvas
        val card = morph.rect(mode, CARD) ?: return@Canvas
        val badge = morph.rect(mode, BADGE) ?: return@Canvas
        // The colour: the card's corners round off into the badge's circle.
        val plate = lerpRect(card, badge, p)
        val round = badge.width / 2
        fun corner(from: Dp) = CornerRadius(lerp(from.toPx(), round, p))
        val path = Path().apply {
            addRoundRect(RoundRect(plate, corner(CARD_CORNERS[0]), corner(CARD_CORNERS[1]), corner(CARD_CORNERS[2]), corner(CARD_CORNERS[3])))
        }
        drawPath(path, ink)
        // The picture, fitted to its place as an Icon fits it.
        val from = morph.rect(mode, PICTURE)
        val to = morph.rect(mode, BADGE_PICTURE)
        if (from != null && to != null) {
            val box = lerpRect(from, to, p)
            val own = picture.intrinsicSize
            val fit = min(box.width / own.width, box.height / own.height)
            val drawn = Size(own.width * fit, own.height * fit)
            translate(box.left + (box.width - drawn.width) / 2, box.top + (box.height - drawn.height) / 2) {
                with(picture) { draw(drawn) }
            }
        }
        // The name, from the card's size and paper ink to the badge's size and the mode's ink.
        val nameFrom = morph.rect(mode, NAME)
        val nameTo = morph.rect(mode, BADGE_NAME)
        if (nameFrom != null && nameTo != null && text.size.width > 0) {
            val width = text.size.width.toFloat()
            val grow = lerp(nameFrom.width / width, nameTo.width / width, p)
            translate(lerp(nameFrom.left, nameTo.left, p), lerp(nameFrom.top, nameTo.top, p)) {
                scale(grow, grow, pivot = Offset.Zero) {
                    drawText(text, color = lerpColor(style.paper, ink, p))
                }
            }
        }
    }
}

/** The first step's cards, Against the computer above Two players; the [shown] mode's card turns into its step as the [step] comes. */
@Composable
private fun Cards(
    settings: AppSettings,
    saved: Map<GameMode, GameLogEntry>,
    style: Palette,
    small: Boolean,
    step: NoteMotion,
    shown: GameMode,
    morph: Morph,
    onChoose: (GameMode) -> Unit,
    modifier: Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        for (mode in MODES) {
            val setup = settings.setup(mode)
            val name = stringResource(modeName(mode))
            val resume = mode in saved
            val size = stringResource(R.string.settings_board_size, setup.boardSize.points, setup.boardSize.points)
            val length = stringResource(lengthName(setup.length))
            val detail = if (resume) stringResource(R.string.play_card_resume) else stringResource(R.string.play_card_setup, size, length)
            val talk = if (resume) {
                stringResource(R.string.play_card_talkback_resume, name, detail)
            } else {
                stringResource(R.string.play_card_talkback_setup, name, size, length)
            }
            val turning = mode == shown
            PlayCard(
                mode = mode,
                name = name,
                detail = detail,
                talk = talk,
                style = style,
                small = small,
                morph = morph,
                turning = { if (turning) step.up else 0f },
                leaving = { if (turning) 0f else step.up },
                onClick = { onChoose(mode) },
            )
        }
    }
}

/**
 * A big card: the button of one [mode], with its picture, its [name] in handwriting, the [detail]
 * line under it and a play triangle; TalkBack reads [talk]. As the card is [turning] into its badge
 * its colour, picture and name are drawn by [Morphing], and its line and triangle fade; the other
 * card is [leaving]: it slides down and fades.
 */
@Composable
private fun PlayCard(
    mode: GameMode,
    name: String,
    detail: String,
    talk: String,
    style: Palette,
    small: Boolean,
    morph: Morph,
    turning: () -> Float,
    leaving: () -> Float,
    onClick: () -> Unit,
) {
    val ink = modeInk(mode, style)
    // draw.py, `vs_pick_note`: a shorter card, on a small phone, with a smaller picture and narrower sides.
    val height = if (small) 72.dp else 88.dp
    val side = if (small) 12.dp else 16.dp
    val shown = { if (turning() > 0f) 0f else 1f }
    val fading = { 1f - (turning() / 0.3f).coerceIn(0f, 1f) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(side - 4.dp),
        modifier = Modifier
            .offset { IntOffset(0, (leaving() * 48.dp.toPx()).roundToInt()) }
            .graphicsLayer { alpha = 1f - leaving() }
            .fillMaxWidth()
            .height(height)
            .tracked(morph, mode, CARD)
            .drawBehind { if (turning() == 0f) drawOutline(CARD_SHAPE.createOutline(size, layoutDirection, this), ink) }
            .clip(CARD_SHAPE)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = talk }
            .padding(horizontal = side),
    ) {
        Icon(
            remember(mode, style) { modePicture(mode, style) },
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.tracked(morph, mode, PICTURE).size(if (small) 34.dp else 44.dp).graphicsLayer { alpha = shown() },
        )
        Column(Modifier.weight(1f)) {
            // A long name shrinks to fit, never below the 24 sp that Caveat needs.
            BasicText(
                name,
                style = NoteText.display.copy(fontSize = 28.sp, lineHeight = 32.sp, color = style.paper),
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 24.sp, maxFontSize = 28.sp),
                modifier = Modifier.tracked(morph, mode, NAME).graphicsLayer { alpha = shown() },
            )
            Text(
                detail,
                style = NoteText.small.copy(fontWeight = FontWeight.Bold),
                color = style.paper,
                maxLines = 1,
                modifier = Modifier.graphicsLayer { alpha = fading() },
            )
        }
        Icon(
            remember(style) { Doodles.play(style.paper) },
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(22.dp).graphicsLayer { alpha = fading() },
        )
    }
}

/**
 * The second step, [mode]'s own (canvas frames `vs-setup-*`, `vs-saved`, `vs-saved-new`): the mode
 * under the title, then its [setup] and Start or, when it has a [savedGame], the saved game with New
 * game and Resume, swapped for the setup by New game ([swap]). Its words fade in at the end of the
 * [step] and out at the start of Back.
 */
@Composable
private fun ModeStep(
    mode: GameMode,
    setup: FreeSetup,
    savedGame: GameLogEntry?,
    style: Palette,
    small: Boolean,
    gap: Dp,
    nameStyle: TextStyle,
    step: NoteMotion,
    swap: NoteMotion,
    morph: Morph,
    onSetup: ((FreeSetup) -> FreeSetup) -> Unit,
    onStart: () -> Unit,
    onResume: () -> Unit,
    onNewGame: () -> Unit,
    modifier: Modifier,
) {
    val words = { if (step.open) VsStep.wordsIn(step.now) else VsStep.wordsOut(step.now) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        ModeLine(mode, style, nameStyle, step, morph, words)
        Box(Modifier.graphicsLayer { alpha = words() }) {
            if (savedGame == null) {
                SetupPart(mode, setup, style, small, gap, ends = false, onSetup, onStart)
            } else {
                Swapping(swap) { saving ->
                    if (saving) {
                        SavedPart(mode, savedGame, style, small, gap, onNewGame, onResume)
                    } else {
                        SetupPart(mode, setup, style, small, gap, ends = true, onSetup, onStart)
                    }
                }
            }
        }
    }
}

/**
 * The mode under the title, where its card was (draw.py, `vs_mode_line`): its picture in a round
 * badge of its ink, its name in its ink, and one line on it. The badge and the name hide while the
 * card is still turning into them ([Morphing] draws them); the line comes with the step's [words].
 */
@Composable
private fun ModeLine(mode: GameMode, style: Palette, nameStyle: TextStyle, step: NoteMotion, morph: Morph, words: () -> Float) {
    val ink = modeInk(mode, style)
    val arrived = { if (step.up >= 1f) 1f else 0f }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.semantics(mergeDescendants = true) {},
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .tracked(morph, mode, BADGE)
                .size(44.dp)
                .graphicsLayer { alpha = arrived() }
                .background(ink, CircleShape),
        ) {
            Icon(
                remember(mode, style) { modePicture(mode, style) },
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.tracked(morph, mode, BADGE_PICTURE).size(30.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            BasicText(
                stringResource(modeName(mode)),
                style = nameStyle.copy(color = ink),
                maxLines = 1,
                autoSize = TextAutoSize.StepBased(minFontSize = 22.sp, maxFontSize = nameStyle.fontSize),
                modifier = Modifier.tracked(morph, mode, BADGE_NAME).graphicsLayer { alpha = arrived() }.semantics { heading() },
            )
            Text(
                stringResource(modeLine(mode)),
                style = NoteText.small.copy(fontWeight = FontWeight.Bold),
                color = style.graphite,
                modifier = Modifier.graphicsLayer { alpha = words() },
            )
        }
    }
}

/**
 * The saved game and the setup in one place, as tall as the one shown: [swap] at rest shows the
 * saved game, open the setup. While they swap, the one leaving fades out, then the other in, as the
 * height eases ([VsSwap]); only the one shown takes taps. [content] draws the saved game when given
 * true, the setup when given false.
 */
@Composable
private fun Swapping(swap: NoteMotion, content: @Composable (saving: Boolean) -> Unit) {
    val savedShown by remember(swap) { derivedStateOf { swap.up < 1f } }
    val setupShown by remember(swap) { derivedStateOf { swap.up > 0f } }
    val leavingAlpha = { VsSwap.fadingOut(swap.now) }
    val comingAlpha = { VsSwap.fadingIn(swap.now) }
    Layout(
        content = {
            if (savedShown || !swap.open) {
                Box(Modifier.layoutId(SAVED).graphicsLayer { alpha = if (swap.open) leavingAlpha() else comingAlpha() }.inputOnlyIf(!swap.open)) { content(true) }
            }
            if (setupShown || swap.open) {
                Box(Modifier.layoutId(SETUP).graphicsLayer { alpha = if (swap.open) comingAlpha() else leavingAlpha() }.inputOnlyIf(swap.open)) { content(false) }
            }
        },
        modifier = Modifier.drawWithContent {
            val q = swap.up
            if (q > 0f && q < 1f) clipRect { this@drawWithContent.drawContent() } else drawContent()
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minHeight = 0)
        val savedPart = measurables.firstOrNull { it.layoutId == SAVED }?.measure(loose)
        val setupPart = measurables.firstOrNull { it.layoutId == SETUP }?.measure(loose)
        val height = when {
            savedPart != null && setupPart != null -> lerp(savedPart.height, setupPart.height, swap.up)
            else -> (savedPart ?: setupPart)?.height ?: 0
        }
        layout(constraints.maxWidth, height) {
            savedPart?.place(0, 0)
            setupPart?.place(0, 0)
        }
    }
}

private const val SAVED = "saved"
private const val SETUP = "setup"

/**
 * The saved game of [mode] ([entry]): on a small board, with "Your saved game", its board size,
 * length, dots left and score; then New game, small and outlined, and Resume, the big button.
 */
@Composable
private fun SavedPart(mode: GameMode, entry: GameLogEntry, style: Palette, small: Boolean, gap: Dp, onNewGame: () -> Unit, onResume: () -> Unit) {
    val state = remember(entry) { runCatching { Game.from(entry.record).state }.getOrNull() }
    val settings = (entry.record as? GameRecord)?.settings
    val vsComputer = mode == GameMode.FREE_PLAY
    val ink = modeInk(mode, style)
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            state?.let { SavedBoard(it, style, if (small) 80.dp else 96.dp) }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.play_saved_title), style = NoteText.label, color = style.pencil)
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
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
            SmallButton(stringResource(R.string.play_new_game), style, onNewGame, Modifier.weight(1f), height = 56.dp, padding = PaddingValues(horizontal = 4.dp), ink = ink)
            BigButton(stringResource(R.string.play_resume), style, onResume, Modifier.weight(2f), after = Doodles.NEXT, ink = ink)
        }
    }
}

/**
 * [mode]'s setup and Start (draw.py, `vs_choices` and `vs_start`): Board and Game length, each a
 * row of three choices, the line on the length chosen, then Start in the mode's ink. After New game
 * ([ends]) a red line says the saved game ends when this one starts.
 */
@Composable
private fun SetupPart(
    mode: GameMode,
    setup: FreeSetup,
    style: Palette,
    small: Boolean,
    gap: Dp,
    ends: Boolean,
    onSetup: ((FreeSetup) -> FreeSetup) -> Unit,
    onStart: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        Setup(setup, style, small, gap, onSetup)
        if (ends) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(remember(style) { Doodles.icon(Doodles.INFO, style.red, width = 2f) }, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(16.dp))
                Text(stringResource(R.string.play_saved_ends), style = NoteText.small.copy(fontWeight = FontWeight.Bold), color = style.red)
            }
        }
        BigButton(
            stringResource(R.string.play_start),
            style,
            onStart,
            Modifier.fillMaxWidth().padding(top = 4.dp),
            after = Doodles.NEXT,
            ink = modeInk(mode, style),
        )
    }
}

/**
 * Board size and game length for the mode's next games (canvas frame `vs-setup-computer`): each a
 * row of three choices, a board size with a small square of squared paper, denser for a bigger
 * board, and a length with each side's dots; then one line on the length chosen. On a [small] phone
 * the choices are lower.
 */
@Composable
private fun Setup(setup: FreeSetup, style: Palette, small: Boolean, gap: Dp, onSetup: ((FreeSetup) -> FreeSetup) -> Unit) {
    val height = if (small) 48.dp else 56.dp
    SetupRow(R.string.settings_board, style, gap) {
        for (size in BoardSize.entries) {
            Choice(
                label = stringResource(R.string.settings_board_size, size.points, size.points),
                detail = null,
                lines = sizeLines(size),
                selected = setup.boardSize == size,
                height = height,
                style = style,
            ) { onSetup { it.copy(boardSize = size) } }
        }
    }
    SetupRow(R.string.settings_length, style, gap) {
        for (length in GameLength.entries) {
            val dots = AppSettings.dotsFor(setup.boardSize, length)
            Choice(
                label = stringResource(lengthName(length)),
                detail = if (dots == null) stringResource(R.string.length_open_detail) else pluralStringResource(R.plurals.length_dots, dots, dots),
                lines = null,
                selected = setup.length == length,
                height = height,
                style = style,
            ) { onSetup { it.copy(length = length) } }
        }
    }
    LengthLine(setup, style)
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
private fun LengthLine(setup: FreeSetup, style: Palette) {
    val dots = setup.dotsPerPlayer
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
 * The saved game's board, [across] dp with its thin frame of the grid's ink: drawn as in the game,
 * at 24 dp between points, and shrunk to fit, so its pieces keep their size to the grid (the
 * board's pieces have a smallest size for a finger, too big for so small a board).
 */
@Composable
private fun SavedBoard(state: GameState, style: Palette, across: Dp) {
    val inside = across - 6.dp
    val drawn = GAME_SPACING * maxOf(state.width, state.height)
    Box(Modifier.size(across).border(1.dp, style.grid).padding(3.dp), contentAlignment = Alignment.Center) {
        BoardView(
            state = state,
            style = BoardStyle.current,
            description = stringResource(R.string.play_saved_board),
            modifier = Modifier
                .requiredSize(GAME_SPACING * state.width, GAME_SPACING * state.height)
                .graphicsLayer {
                    val scale = inside / drawn
                    scaleX = scale
                    scaleY = scale
                },
        )
    }
}

/** The spacing the saved game's board is drawn at before it shrinks: the game's on a 360 dp phone. */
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

/** A mode's ink: blue against the computer, red for two players, as their cards. */
private fun modeInk(mode: GameMode, style: Palette): Color = if (mode == GameMode.TWO_PLAYERS) style.red else style.blue

/** A mode's picture in paper ink, on its card and in its badge: the computer's face, or two people. */
private fun modePicture(mode: GameMode, style: Palette): ImageVector =
    if (mode == GameMode.TWO_PLAYERS) Doodles.people(style.paper, style.paper) else Doodles.smile(style.paper)

@StringRes
private fun modeName(mode: GameMode): Int = if (mode == GameMode.TWO_PLAYERS) R.string.play_two else R.string.play_card_computer

@StringRes
private fun modeLine(mode: GameMode): Int = if (mode == GameMode.TWO_PLAYERS) R.string.play_mode_two_line else R.string.play_mode_computer_line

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
