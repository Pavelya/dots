package io.github.pavelya.dots.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dots.campaign.CampaignMap
import dots.campaign.Chest
import dots.campaign.Level
import io.github.pavelya.dots.R
import io.github.pavelya.dots.ui.motion.LocalReduceMotion
import io.github.pavelya.dots.ui.motion.NoteSlide
import io.github.pavelya.dots.ui.motion.dim
import io.github.pavelya.dots.ui.motion.handingOver
import io.github.pavelya.dots.ui.motion.rememberNoteMotion
import io.github.pavelya.dots.ui.motion.slideUp
import io.github.pavelya.dots.ui.theme.Palette
import kotlinx.coroutines.flow.first

/** What a lock note is about (game-screens.md, "Lock notes"), and why it is locked. */
internal sealed interface Locked {
    val lock: CampaignMap.Lock

    /** A locked level in an open world. */
    data class OfLevel(val level: Level, override val lock: CampaignMap.Lock.PassFirst) : Locked

    /** A chest still ahead in an open world. */
    data class OfChest(val chest: Chest, override val lock: CampaignMap.Lock.PassFirst) : Locked

    /**
     * A locked world, or a level or chest in it. [isNew]: an update added it, and its banner shows
     * "new!" (world-news.md, case 3b).
     */
    data class OfWorld(override val lock: CampaignMap.Lock.WorldClosed, val isNew: Boolean = false) : Locked
}

/**
 * A lock note on the map: what it is about, whether it is up ([open]), and whether its button has
 * handed over to the Level card ([handing]).
 */
@Stable
internal class ShownLock(val locked: Locked) {
    var open by mutableStateOf(true)
    var handing by mutableStateOf(false)
}

/**
 * The lock note over the map (game-screens.md, "Lock notes"): Pause's taped note at the bottom of
 * the dimmed map, 24 dp from each side and 32 dp from the bottom. Centred, what was tapped with a
 * small padlock, its world, what is locked, what opens it, and one big button to the level that
 * leads there ([onGo]); OK when no level does. It slides up as the map dims and down as it leaves.
 *
 * A tap on the dimmed map around it, or Back, closes it; that tap opens nothing under it. The
 * button hands over to the level's card: the note slides down as the card slides up, and the map
 * stays dimmed between them (motion.md, "A lock note's button"). Once it is down, [onGone].
 *
 * TalkBack reads the note's words as one item, then the button, then the dimmed map as Close.
 */
@Composable
internal fun LockNote(shown: ShownLock, onGo: (Level) -> Unit, onGone: () -> Unit) {
    val style = Palette.current
    val motion = rememberNoteMotion(shown.open)
    val still = LocalReduceMotion.current
    // The handover's clock: the card's 300 ms climb, while this note's dim gives way to the card's.
    val hand = remember { Animatable(0f) }
    LaunchedEffect(shown.handing, still) {
        if (shown.handing && !still) hand.animateTo(NoteSlide.IN, tween(NoteSlide.IN.toInt(), easing = LinearEasing))
    }
    LaunchedEffect(motion) {
        snapshotFlow { motion.gone && (!shown.handing || still || hand.value >= NoteSlide.IN) }.first { it }
        onGone()
    }
    val close = { shown.open = false }
    BackHandler(enabled = shown.open, onBack = close)
    val locked = shown.locked
    val way = locked.lock.way
    val label = stringResource(R.string.map_world_number, locked.world)
    val lines = lockNoteLines(locked)
    val said = stringResource(R.string.lock_said, label, saidName(locked)) + lines.joinToString("") { " $it" }
    val closeLabel = stringResource(R.string.close)
    val scrim = style.scrim.alpha
    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxSize()
            .dim(style.scrim) {
                when {
                    !shown.handing -> motion.up
                    still -> 0f
                    else -> handingOver(hand.value, scrim)
                }
            }
            .semantics {
                paneTitle = said
                isTraversalGroup = true
            },
    ) {
        // The dimmed map around the note: a tap there only closes it.
        if (shown.open) {
            Box(
                Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) { detectTapGestures { close() } }
                    .semantics {
                        contentDescription = closeLabel
                        traversalIndex = 1f
                        onClick { close(); true }
                    },
            )
        }
        TapedNote(
            style,
            Modifier
                .slideUp { motion.up }
                .padding(start = 24.dp, end = 24.dp, bottom = 32.dp)
                .pointerInput(Unit) { detectTapGestures { } },
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = said },
            ) {
                LockMark(locked, style)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(label, style = NoteText.label, color = style.graphite)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            lockHead(locked),
                            style = NoteText.headline.copy(fontWeight = FontWeight.Bold),
                            color = style.graphite,
                            modifier = Modifier.alignByBaseline(),
                        )
                        if (locked is Locked.OfWorld && locked.isNew) {
                            Text(
                                stringResource(R.string.lock_new),
                                style = HAND24,
                                color = style.red,
                                modifier = Modifier.alignByBaseline().offset(y = (-4).dp).rotate(-6f),
                            )
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    for (line in lines) {
                        Text(
                            line,
                            style = NoteText.body.copy(lineBreak = LineBreak.Heading),
                            color = style.pencil,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            BigButton(
                if (way != null) stringResource(R.string.lock_go, way.code) else stringResource(R.string.lock_ok),
                style,
                onClick = {
                    if (way == null) {
                        close()
                    } else if (shown.open) {
                        shown.handing = true
                        shown.open = false
                        onGo(way)
                    }
                },
                Modifier.fillMaxWidth().padding(top = 6.dp),
                after = if (way != null) Doodles.NEXT else null,
            )
        }
    }
}

/** The number of the world the note is about. */
private val Locked.world: Int
    get() = when (this) {
        is Locked.OfLevel -> level.world
        is Locked.OfChest -> chest.after.world
        is Locked.OfWorld -> lock.world.world.number
    }

/** What is locked, as the note's head writes it: "Level 12", "Chest", or the world's name. */
@Composable
private fun lockHead(locked: Locked): String = when (locked) {
    is Locked.OfLevel -> stringResource(R.string.lock_level, locked.level.number)
    is Locked.OfChest -> stringResource(R.string.lock_chest)
    is Locked.OfWorld -> locked.lock.world.world.name
}

/** What is locked, as TalkBack reads it: "level 12", "chest", "Sea", or "Sea, new". */
@Composable
private fun saidName(locked: Locked): String = when (locked) {
    is Locked.OfLevel -> stringResource(R.string.lock_said_level, locked.level.number)
    is Locked.OfChest -> stringResource(R.string.lock_said_chest)
    is Locked.OfWorld -> locked.lock.world.world.name.let { if (locked.isNew) stringResource(R.string.lock_said_new, it) else it }
}

/**
 * What opens it: the levels to pass first, or a world's banner lines, and when the way is a level to
 * replay for stars, that level.
 */
@Composable
private fun lockNoteLines(locked: Locked): List<String> = when (val lock = locked.lock) {
    is CampaignMap.Lock.PassFirst -> listOf(
        if (lock.way == lock.last) {
            stringResource(R.string.lock_pass_one, lock.way.code)
        } else {
            stringResource(R.string.lock_pass_range, lock.way.code, lock.last.code)
        },
    )
    is CampaignMap.Lock.WorldClosed -> lockLines(lock.world) + listOfNotNull(
        lock.way?.takeIf { lock.forStars }?.let { stringResource(R.string.lock_stars_left, it.code) },
    )
}

/**
 * What was tapped, as the map draws it, with a small padlock at its foot: a level's dashed stop
 * with its number, or the closed chest; for a world, the padlock alone, 40 dp.
 */
@Composable
private fun LockMark(locked: Locked, style: Palette) {
    if (locked is Locked.OfWorld) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.height(44.dp)) { Padlock(style, 40) }
        return
    }
    Box(Modifier.padding(end = 6.dp)) {
        when (locked) {
            is Locked.OfLevel -> Box(contentAlignment = Alignment.Center, modifier = Modifier.size(44.dp)) {
                Canvas(Modifier.size(44.dp)) {
                    val r = 21.dp.toPx()
                    drawCircle(style.card, r)
                    drawCircle(
                        style.graphite,
                        r,
                        style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))),
                    )
                }
                Text("${locked.level.number}", color = style.graphite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            else -> PlacePicture(MapPages.CHEST)
        }
        // The padlock on a round patch of the note's paper, at the mark's lower right.
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 10.dp, y = 6.dp)
                .size(24.dp)
                .background(style.card, CircleShape),
        ) { Padlock(style, 18) }
    }
}

@Composable
private fun Padlock(style: Palette, size: Int) {
    Icon(
        remember(style) { Doodles.icon(Doodles.LOCK, style.graphite) },
        contentDescription = null,
        tint = Color.Unspecified,
        modifier = Modifier.size(size.dp),
    )
}
