package io.github.pavelya.dots.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dots.campaign.CampaignMap
import dots.campaign.Chest
import dots.campaign.ChestState
import dots.campaign.ChestStop
import dots.campaign.Level
import dots.campaign.LevelState
import dots.campaign.LevelStop
import dots.campaign.Title
import dots.campaign.WorldStop
import io.github.pavelya.dots.R
import io.github.pavelya.dots.ui.motion.ArrivalCalls
import io.github.pavelya.dots.ui.motion.ChestRattle
import io.github.pavelya.dots.ui.motion.Cues
import io.github.pavelya.dots.ui.motion.DoodleMove
import io.github.pavelya.dots.ui.motion.LocalReduceMotion
import io.github.pavelya.dots.ui.motion.MapNudge
import io.github.pavelya.dots.ui.motion.PlayCues
import io.github.pavelya.dots.ui.motion.PuzzleLift
import io.github.pavelya.dots.ui.motion.Timeline
import io.github.pavelya.dots.ui.motion.Unlocking
import io.github.pavelya.dots.ui.motion.rememberTimeline
import io.github.pavelya.dots.ui.motion.writeIn
import io.github.pavelya.dots.ui.theme.GameTheme
import io.github.pavelya.dots.ui.theme.Palette
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first

/** Where the map's entries lead (docs/design/flows.md, "Navigation in short"). */
class MapActions(
    val onLevel: (Level) -> Unit,
    val onDaily: () -> Unit,
    val onPlay: () -> Unit,
    val onRules: () -> Unit,
    val onStats: () -> Unit,
    val onShop: () -> Unit,
    val onSettings: () -> Unit,
    val onChest: (Chest) -> Unit = {},
)

/** The scrolling path of the map, for tests. */
const val MAP_PATH_TAG = "map-path"

/**
 * A level just passed, for the map to play after Next (motion.md, "Level unlock"): the stars it
 * had before ([starsBefore]) and has now ([stars]). On a [firstPass] the stop fills, the path inks
 * in to the [next] level and the next level is circled; when that opens a world ([worldOpens]),
 * its page turns first. Otherwise only the new stars fly in.
 */
data class Unlock(val level: Level, val starsBefore: Int, val stars: Int, val next: Level?, val worldOpens: Boolean) {
    val firstPass: Boolean get() = starsBefore == 0

    /** True when there is something to play. */
    val plays: Boolean get() = firstPass || stars > starsBefore

    /** How long it plays before the next level's card comes up. */
    val length: Float get() = if (firstPass) Unlocking(worldOpens).card else Unlocking.starsOnly(stars - starsBefore)
}

/**
 * Home: the world map, laid out as the canvas's map frame (docs/design/canvas, "World map"). One
 * path through every world scrolls from World 1 at the bottom upwards. Over it stay the world in
 * view with its stars (top left), Settings (top right), Today's puzzle as a taped note, Shop, Stats
 * and Rules in the left margin, and 1 vs 1, the games outside the levels, as a taped note in the
 * bottom right corner. The map opens with the next level low on the screen, near the thumb and
 * above that note. A level opens its Level card. There are no Play buttons on levels.
 *
 * After every 10th level a chest sits on the path: closed with rays until it is opened, then open
 * and empty. A ready chest opens the Chest ([MapActions.onChest]). The header shows the player's
 * title beside the stars.
 *
 * A locked level, a locked world's banner or a chest still ahead opens a lock note ([LockNote]):
 * what opens it, and Go to the level that leads there, which opens that level's card with the map
 * moved at once to show it. A world in [newWorlds], added by an update, has "new!" on its note.
 *
 * [map] is null while the progress is read. The map lies on the menu screens' squared paper; the
 * inks come from the theme ([MapStyle]). Today's puzzle shows the [streak] when there is one. A
 * world with a map page ([MapPages]) has its pictures: the start at the foot of its path, the
 * doodles beside it and its boss stop.
 *
 * After Next, the map plays the [unlock] of the level just passed (motion.md, "Level unlock"),
 * then opens the next level's card and calls [onUnlocked]. A tap shows the end at once, with the card up.
 * While a note is over the map ([covered]: the Chest the level made ready), the unlock plays behind
 * it, and the card waits until the note has closed.
 *
 * Otherwise the map points the way (motion.md, "A map that comes alive"). On an [arrival] the next
 * level is circled again, then the ready chest rattles, then Today's puzzle lifts, each only if it
 * applies, and [onArrived] takes the arrival. With no touch for 6 s, and once more 10 s later, the
 * next level is circled again; never under a note or during an unlock. A touch anywhere ends the
 * calls and starts the count again. With animations removed nothing moves. [calls] holds where they
 * stand.
 *
 * The doodles move too ([doodles]): a tap on one plays its picture's move, and a light one plays it
 * once per visit, the first time all of it scrolls into view. Never more than two on their own at
 * once, never with animations removed, and never a button for TalkBack.
 */
@Composable
fun MapScreen(
    map: CampaignMap?,
    actions: MapActions,
    streak: Int = 0,
    unlock: Unlock? = null,
    onUnlocked: () -> Unit = {},
    covered: Boolean = false,
    shopNew: Boolean = false,
    arrival: MapArrival? = null,
    onArrived: () -> Unit = {},
    calls: MapCalls = rememberMapCalls(),
    doodles: DoodleMoves = rememberDoodleMoves(),
    newWorlds: Set<Int> = emptySet(),
) {
    val style = MapStyle.current
    var shownLock by remember { mutableStateOf<ShownLock?>(null) }
    // A level the map moves to at once, to show it above the card a lock note hands over to.
    var bring by remember { mutableStateOf<Level?>(null) }
    val worldNote = { lock: CampaignMap.Lock.WorldClosed -> Locked.OfWorld(lock, lock.world.world.number in newWorlds) }
    val shown = unlock?.takeIf { map != null }
    val clock = rememberTimeline(shown, shown?.length ?: 0f)
    val still = LocalReduceMotion.current
    SideEffect { doodles.still = still }
    PlayCues(shown, clock) { Cues.unlock(shown?.let { it.firstPass && it.worldOpens } == true, still) }
    val done by rememberUpdatedState(onUnlocked)
    val openLevel by rememberUpdatedState(actions.onLevel)
    val under by rememberUpdatedState(covered)
    val arrived by rememberUpdatedState(onArrived)
    // A lock note over the map counts as a note: nothing nudges under it.
    val noted by rememberUpdatedState(shownLock != null)
    LaunchedEffect(shown) {
        if (shown == null) return@LaunchedEffect
        snapshotFlow { clock.running || under }.first { !it }
        shown.next?.let(openLevel)
        done()
    }
    Box(Modifier.fillMaxSize().squaredPaper(Palette.current).touches(calls)) {
        // Under an open lock note, TalkBack reads only the note.
        Box(Modifier.fillMaxSize().then(if (shownLock?.open == true) Modifier.clearAndSetSemantics { } else Modifier)) {
            if (map != null) {
                val rows = remember(map) { rows(map) }
                // The list is drawn from the bottom up. One level below the start keeps it off the
                // screen's edge; under a world's first level, that is the boss just passed, below the
                // world's start and banner. The place the player scrolled to is kept until the start changes, for
                // example when a level is passed and the next one is further up. (A key, not an input of
                // rememberSaveable: a saved place is restored whatever the inputs say.)
                val start = startRow(rows)
                val first = belowStart(rows, start)
                val state = key(first) { rememberLazyListState(initialFirstVisibleItemIndex = first) }
                // The calls on arrival read what they point at from the path in view, in any world: the
                // next level, and the lowest ready chest. After a passed level the unlock plays instead.
                LaunchedEffect(arrival, shown == null) {
                    val coming = arrival ?: return@LaunchedEffect
                    if (shown == null) {
                        snapshotFlow { !under && state.layoutInfo.visibleItemsInfo.isNotEmpty() }.first { it }
                        val inView = state.layoutInfo.visibleItemsInfo.map { it.index }.sorted()
                        val next = inView.any { (rows[it] as? MapRow.Stop)?.isNext == true }
                        val chest = inView.firstOrNull { (rows[it] as? MapRow.ChestRow)?.chest?.state == ChestState.READY }?.let { rows[it].key }
                        calls.arrive(ArrivalCalls(next, chest != null, coming.puzzle), chest, still)
                    }
                    arrived()
                }
                // The nudge: the count starts when the map is still (no note, unlock, call or scroll)
                // and again at each touch; after the second nudge the map waits for a touch.
                val hasNext = remember(rows) { rows.any { it is MapRow.Stop && it.isNext } }
                LaunchedEffect(calls, still, hasNext, state, clock) {
                    if (still || !hasNext) return@LaunchedEffect
                    snapshotFlow { (under || noted || clock.running || calls.calling || state.isScrollInProgress) to calls.touches }
                        .collectLatest { (busy, _) ->
                            if (busy) return@collectLatest
                            delay(MapNudge.STILL.toLong())
                            calls.nudge()
                            delay(MapNudge.AGAIN.toLong())
                            calls.nudge()
                        }
                }
                // The doodles look at the path each time it is laid out: a light one wakes the first
                // time all of it is in view below the header. Not during an unlock, which has the eye.
                val density = LocalDensity.current
                LaunchedEffect(doodles, state, clock, density) {
                    snapshotFlow { state.layoutInfo }
                        .filter { it.visibleItemsInfo.isNotEmpty() }
                        .collect { doodles.look(with(density) { HEADER_HEIGHT.toPx() }, clock.running, density) }
                }
                MapPath(
                    rows = rows,
                    state = state,
                    style = style,
                    calls = calls,
                    doodles = doodles,
                    motion = shown?.let { UnlockMotion(it, clock) },
                    onLevel = { stop ->
                        when (val lock = map.lock(stop.level)) {
                            null -> actions.onLevel(stop.level)
                            is CampaignMap.Lock.PassFirst -> shownLock = ShownLock(Locked.OfLevel(stop.level, lock))
                            is CampaignMap.Lock.WorldClosed -> shownLock = ShownLock(worldNote(lock))
                        }
                    },
                    onLockedWorld = { world -> map.lock(world)?.let { shownLock = ShownLock(worldNote(it)) } },
                    onChest = { chest ->
                        when (val lock = map.lock(chest)) {
                            null -> if (chest.state == ChestState.READY) actions.onChest(chest.chest)
                            is CampaignMap.Lock.PassFirst -> shownLock = ShownLock(Locked.OfChest(chest.chest, lock))
                            is CampaignMap.Lock.WorldClosed -> shownLock = ShownLock(worldNote(lock))
                        }
                    },
                )
                // A lock note's button: the map moves at once to show the level high on the screen, under
                // the header and Today's puzzle, above the card that comes up.
                LaunchedEffect(bring) {
                    val level = bring ?: return@LaunchedEffect
                    val index = rows.indexOfFirst { it is MapRow.Stop && it.stop.level.code == level.code }
                    if (index >= 0) state.bringUp(index, (rows[index] as MapRow.Stop).height, density)
                    bring = null
                }
                // The header names the world of the next level while it is on the screen, otherwise the
                // world in the middle of the screen; never a locked one, whose banner says what opens it.
                val inView by remember(map, rows, state) {
                    derivedStateOf {
                        val visible = state.layoutInfo.visibleItemsInfo
                        val next = visible.firstOrNull { (rows[it.index] as? MapRow.Stop)?.isNext == true }
                        var world = worldOf(rows, next?.index ?: visible.getOrNull(visible.size / 2)?.index ?: first)
                        while (world > 1 && !map.worlds[world - 1].isOpen) world--
                        world
                    }
                }
                Header(map.worlds[inView - 1], map.title, style)
            }
            TopIcon(
                Doodles.SETTINGS, stringResource(R.string.home_settings), style, actions.onSettings,
                Modifier.align(Alignment.TopEnd).padding(top = 26.dp, end = 6.dp),
            )
            DailyNote(style, streak, actions.onDaily, Modifier.align(Alignment.TopEnd).padding(top = 120.dp, end = 12.dp), lift = calls::lifting)
            Column(
                Modifier.align(Alignment.BottomStart).padding(start = 1.dp, bottom = 22.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MarginIcon(Doodles.SHOP, stringResource(R.string.map_shop), style, actions.onShop, isNew = shopNew, newLabel = stringResource(R.string.map_shop_new))
                MarginIcon(Doodles.STATS, stringResource(R.string.map_stats), style, actions.onStats)
                MarginIcon(Doodles.HELP, stringResource(R.string.map_rules_icon), style, actions.onRules)
            }
            VsNote(style, actions.onPlay, Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 24.dp))
            if (shown != null) Box(Modifier.fillMaxSize().pointerInput(clock) { detectTapGestures { clock.finish() } })
        }
        shownLock?.let { note ->
            key(note) {
                LockNote(
                    note,
                    onGo = { level ->
                        bring = level
                        actions.onLevel(level)
                    },
                    onGone = { if (shownLock === note) shownLock = null },
                )
            }
        }
    }
}

/**
 * Moves the map at once so that row [index], [height] tall, stands high on the screen: its top
 * under the room the list keeps for the header and Today's puzzle, or as high as the path goes.
 */
private suspend fun LazyListState.bringUp(index: Int, height: Dp, density: Density) {
    // The list is drawn from the bottom up: the row first stands at the foot, above the list's
    // bottom room, and scrolling back moves it up.
    scrollToItem(index)
    val room = with(density) { (PATH_TOP + PATH_BOTTOM + height).toPx() }
    val up = layoutInfo.viewportSize.height - room
    if (up > 0f) scrollBy(-up)
}

/** The map's rows, from the bottom: each world's banner, then its levels; at the top, the end. */
private sealed interface MapRow {
    val key: String

    data class Banner(val world: WorldStop) : MapRow {
        override val key get() = "world-${world.world.number}"
    }

    /**
     * The foot of a world's path, on a world with a map [page]: its start picture at [x], and the
     * path on to the first level, as for a [Stop].
     */
    data class Start(
        val world: Int,
        val page: MapPage,
        val x: Float,
        val nextX: Float,
        val nextHeight: Dp,
        val nextOpen: Boolean,
    ) : MapRow {
        override val key get() = "start-$world"
    }

    /**
     * A level and its place across the screen, [x], as a share of the width. The path goes on to
     * [nextX], [nextHeight] and [nextOpen] (the next level's place, row height and whether it is
     * open), and stops [nextGap] short of it when that is a picture the path would show through;
     * [nextX] is null after a world's last level.
     */
    data class Stop(
        val stop: LevelStop,
        val x: Float,
        val isNext: Boolean,
        val nextX: Float?,
        val nextHeight: Dp,
        val nextOpen: Boolean,
        val nextGap: Dp = 0.dp,
    ) : MapRow {
        override val key get() = stop.level.code
        val height: Dp get() = if (stop.isBoss) BOSS_HEIGHT else STOP_HEIGHT
    }

    /**
     * A chest on the path, at [x] across the screen; the path goes on to the level after it, as for
     * a [Stop].
     */
    data class ChestRow(
        val chest: ChestStop,
        val x: Float,
        val nextX: Float?,
        val nextHeight: Dp,
        val nextOpen: Boolean,
    ) : MapRow {
        override val key get() = "chest-${chest.chest.after.code}"
    }

    data object End : MapRow {
        override val key get() = "end"
    }
}

internal val STOP_HEIGHT = 72.dp

/** The room the path keeps above it for the header and Today's puzzle, and below it for the next level to open above 1 vs 1. */
private val PATH_TOP = 184.dp
private val PATH_BOTTOM = 84.dp

/** The header's height over the top of the map; the path scrolls away under it. */
private val HEADER_HEIGHT = 124.dp
private val CHEST_HEIGHT = 64.dp
internal val BOSS_HEIGHT = 128.dp
internal val START_HEIGHT = 64.dp
private val STOP_SIZE = 44.dp
private val TOUCH_SIZE = 56.dp
private val CASTLE_WIDTH = 68.dp
private val CASTLE_HEIGHT = 96.dp

/** How far below the middle of the start row the start picture stands. */
private val START_BASE = 22.dp

/** How far the path keeps from the start picture's middle: the pictures are see-through between their lines. */
private val START_GAP = 16.dp

/** How far the path keeps from a chest's middle: half the picture's height (closed 36 dp, open 60 dp tall), and 2 dp. */
private fun chestGap(opened: Boolean): Dp = if (opened) 32.dp else 20.dp

/**
 * Where a level sits across the screen, as a share of its width: the path wanders between the
 * margin icons on the left and the right edge, as on the canvas (x from about 112 to 300 of 360 dp).
 */
private fun pathX(index: Int): Float = 0.57f + 0.25f * sin(index * 1.1f + 3.6f)

private fun rows(map: CampaignMap): List<MapRow> {
    val next = map.next
    val rows = ArrayList<MapRow>()
    for (world in map.worlds) {
        rows += MapRow.Banner(world)
        val page = MapPages.of(world.world.number)
        val first = world.levels.firstOrNull()
        if (page != null && first != null) {
            val height = if (first.isBoss) BOSS_HEIGHT else STOP_HEIGHT
            rows += MapRow.Start(world.world.number, page, pathX(-1), pathX(0), height, first.state != LevelState.LOCKED)
        }
        world.levels.forEachIndexed { i, stop ->
            val after = world.levels.getOrNull(i + 1)
            val x = pathX(i)
            val afterX = after?.let { pathX(i + 1) }
            val afterHeight = if (after?.isBoss == true) BOSS_HEIGHT else STOP_HEIGHT
            val afterOpen = after != null && after.state != LevelState.LOCKED
            val chest = map.chestAfter(stop.level)
            if (chest == null) {
                rows += MapRow.Stop(stop, x, stop.level == next, afterX, afterHeight, afterOpen)
            } else {
                // The chest sits on the path halfway to the next level.
                val chestX = if (afterX == null) x else (x + afterX) / 2
                rows += MapRow.Stop(
                    stop, x, stop.level == next, chestX, CHEST_HEIGHT, chest.state != ChestState.LOCKED,
                    nextGap = chestGap(chest.state == ChestState.OPENED),
                )
                rows += MapRow.ChestRow(chest, chestX, afterX, afterHeight, afterOpen)
            }
        }
    }
    rows += MapRow.End
    return rows
}

/**
 * The row to open at: the next level; with none, the first locked world (it needs stars), or the
 * end of the path.
 */
private fun startRow(rows: List<MapRow>): Int {
    val next = rows.indexOfFirst { it is MapRow.Stop && it.isNext }
    if (next >= 0) return next
    val locked = rows.indexOfFirst { it is MapRow.Banner && !it.world.isOpen }
    return if (locked >= 0) locked else rows.lastIndex
}

/** The row to show at the foot of the screen: the one below [start], past its world's start and banner. */
private fun belowStart(rows: List<MapRow>, start: Int): Int {
    var first = start - 1
    if (rows.getOrNull(first) is MapRow.Start) first--
    if (rows.getOrNull(first) is MapRow.Banner) first--
    return first.coerceAtLeast(0)
}

/** The number of the world a row belongs to. */
private fun worldOf(rows: List<MapRow>, index: Int): Int {
    for (i in index.coerceIn(0, rows.lastIndex) downTo 0) {
        when (val row = rows[i]) {
            is MapRow.Banner -> return row.world.world.number
            is MapRow.Start -> return row.world
            is MapRow.Stop -> return row.stop.level.world
            is MapRow.ChestRow -> return row.chest.chest.after.world
            MapRow.End -> Unit
        }
    }
    return 1
}

/** The unlock playing on the map, on its [clock]. */
private class UnlockMotion(val unlock: Unlock, val clock: Timeline) {
    val times = Unlocking(unlock.worldOpens)

    /** The part a stop plays in it, if any. */
    fun roleOf(level: Level): StopRole? = when {
        level.code == unlock.level.code -> StopRole.PASSED
        unlock.firstPass && level.code == unlock.next?.code -> StopRole.OPENED
        else -> null
    }
}

/** The level just passed, and the level it opens. */
private enum class StopRole { PASSED, OPENED }

@Composable
private fun MapPath(
    rows: List<MapRow>,
    state: LazyListState,
    style: MapStyle,
    onLevel: (LevelStop) -> Unit,
    onLockedWorld: (WorldStop) -> Unit,
    onChest: (ChestStop) -> Unit,
    calls: MapCalls,
    doodles: DoodleMoves,
    motion: UnlockMotion? = null,
) {
    LazyColumn(
        state = state,
        reverseLayout = true,
        // Room for the header and the puzzle note above, and below for the next level to open above 1 vs 1.
        contentPadding = PaddingValues(top = PATH_TOP, bottom = PATH_BOTTOM),
        modifier = Modifier
            .fillMaxSize()
            // When the unlock opens a world, its page turns in from the right.
            .graphicsLayer { translationX = (motion?.times?.page(motion.clock.now) ?: 0f) * size.width }
            // A tap no stop or button took plays the move of the doodle under it. Not for TalkBack:
            // the doodles open nothing.
            .onPlaced(doodles::onPath)
            .pointerInput(doodles) { detectTapGestures(onTap = { doodles.tap(it, HEADER_HEIGHT.toPx(), this) }) }
            .testTag(MAP_PATH_TAG),
    ) {
        items(rows.size, key = { rows[it].key }, contentType = { rows[it]::class }) { i ->
            when (val row = rows[i]) {
                is MapRow.Banner -> Banner(row.world, style, onLocked = { onLockedWorld(row.world) })
                is MapRow.Start -> Start(row, style, doodles)
                is MapRow.Stop -> Stop(row, style, doodles, onOpen = { onLevel(row.stop) }, motion = motion, calls = calls)
                is MapRow.ChestRow -> ChestOnPath(row, style, onOpen = { onChest(row.chest) }, calls = calls)
                MapRow.End -> Text(
                    stringResource(R.string.map_more_coming),
                    style = MaterialTheme.typography.bodyLarge,
                    color = style.graphite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = 72.dp),
                )
            }
        }
    }
}

/** The world in view, its name and stars, and the player's [title], over the top of the map. */
@Composable
private fun Header(world: WorldStop, title: Title, style: MapStyle) {
    val most = world.world.maxStars
    val stars = pluralStringResource(R.plurals.map_world_stars, most, world.stars, most)
    val number = stringResource(R.string.map_world_number, world.world.number)
    val name = titleName(title)
    val description = "$number, ${world.world.name}, $name, $stars"
    // Squared paper behind the header, fading out at its foot, so the path scrolls away under it.
    // The header starts at the screen's top left, so its grid lies on the map's.
    val palette = Palette.current
    Box(
        Modifier
            .fillMaxWidth()
            .height(HEADER_HEIGHT)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(Brush.verticalGradient(0.85f to Color.Black, 1f to Color.Transparent), blendMode = BlendMode.DstIn)
            }
            .squaredPaper(palette),
    )
    Column(
        Modifier
            .padding(start = 70.dp, top = 26.dp)
            .clearAndSetSemantics {
                contentDescription = description
                heading()
            },
    ) {
        Text(number, style = MaterialTheme.typography.labelLarge, color = style.graphite)
        Text(world.world.name, style = MaterialTheme.typography.displaySmall, color = style.done, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(name, style = MaterialTheme.typography.labelLarge, color = style.pencil)
            Text("·", style = MaterialTheme.typography.labelLarge, color = style.graphite)
            Icon(Doodles.star(style.next, filled = true), contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(16.dp))
            Text(
                stringResource(R.string.map_world_stars_short, world.stars, most),
                style = MaterialTheme.typography.labelLarge,
                color = style.pencil,
            )
        }
    }
}

@Composable
private fun TopIcon(path: String, label: String, style: MapStyle, onClick: () -> Unit, modifier: Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
    ) {
        Icon(remember(path, style) { Doodles.icon(path, style.pencil) }, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(26.dp))
    }
}

/**
 * Today's puzzle: a note taped to the page (canvas frame `map`), with the [streak] under it when
 * there is one. When the puzzle is new it [lift]s at its free edge, round its tape, and settles
 * ([PuzzleLift]; [lift] is the time into the move).
 */
@Composable
private fun DailyNote(style: MapStyle, streak: Int, onClick: () -> Unit, modifier: Modifier, lift: () -> Float = { -1f }) {
    val streakText = if (streak > 0) stringResource(R.string.map_streak, streak) else null
    Box(modifier.rotate(3f)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .graphicsLayer {
                    val t = lift()
                    // Round the middle of the tape, at the note's top edge.
                    transformOrigin = TransformOrigin(DAILY_TAPE_X / DAILY_WIDTH, 0f)
                    rotationZ = PuzzleLift.turn(t)
                    scaleY = PuzzleLift.height(t)
                }
                .size(width = DAILY_WIDTH.dp, height = 56.dp)
                .shadow(4.dp, RectangleShape, clip = false)
                .background(style.card)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 8.dp),
        ) {
            Icon(remember(style) { Doodles.icon(Doodles.CALENDAR, style.next) }, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(24.dp))
            Column {
                Text(stringResource(R.string.map_daily), style = HAND24, color = style.pencil, maxLines = 1, softWrap = false)
                streakText?.let { Text(it, style = NoteText.small, fontWeight = FontWeight.Bold, color = style.graphite) }
            }
        }
        // The strip of tape.
        Box(Modifier.offset(x = (DAILY_TAPE_X - 22f).dp, y = (-8).dp).rotate(-7f).size(width = 44.dp, height = 16.dp).background(style.tape))
    }
}

/** Today's puzzle's width, and the middle of its tape from its left edge, in dp. */
private const val DAILY_WIDTH = 158f
private const val DAILY_TAPE_X = 62f

@Composable
private fun MarginIcon(path: String, label: String, style: MapStyle, onClick: () -> Unit, isNew: Boolean = false, newLabel: String = label) {
    Box {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
            modifier = Modifier
                .size(width = 56.dp, height = 52.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.Button, onClick = onClick)
                .then(if (isNew) Modifier.clearAndSetSemantics { contentDescription = newLabel; role = Role.Button } else Modifier),
        ) {
            Icon(remember(path, style) { Doodles.icon(path, style.done) }, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(24.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = style.graphite)
        }
        // Something new (flows.md, Campaign): a red dot ringed with paper, at the icon's top right.
        if (isNew) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 5.dp, end = 11.dp)
                    .size(12.dp)
                    .background(style.paper, CircleShape)
                    .padding(2.dp)
                    .background(style.next, CircleShape),
            )
        }
    }
}

/**
 * 1 vs 1, the games outside the levels: a note taped to the page's bottom right corner, drawn like
 * Today's puzzle (canvas frame `map`; game-screens.md, "1 vs 1"). Its picture is its title, a red 1
 * against a blue 1. The whole note is one button, read by TalkBack as one sentence.
 */
@Composable
private fun VsNote(style: MapStyle, onOpen: () -> Unit, modifier: Modifier) {
    val head = stringResource(R.string.map_vs_title)
    val title = remember(head, style) { sides(head, style) }
    val talkBack = stringResource(R.string.map_vs_talkback)
    Box(modifier.rotate(-2f)) {
        Column(
            Modifier
                .shadow(4.dp, RectangleShape, clip = false)
                .background(style.card)
                .clickable(role = Role.Button, onClick = onOpen)
                .clearAndSetSemantics {
                    contentDescription = talkBack
                    role = Role.Button
                    onClick { onOpen(); true }
                }
                .padding(start = 12.dp, top = 4.dp, end = 12.dp, bottom = 8.dp),
        ) {
            Text(title, style = HAND24.copy(fontSize = 28.sp, lineHeight = 32.sp), color = style.pencil, maxLines = 1, softWrap = false)
            for (line in listOf(R.string.map_vs_who, R.string.map_vs_what)) {
                Text(stringResource(line), style = NoteText.small, fontWeight = FontWeight.Bold, color = style.graphite, maxLines = 1, softWrap = false)
            }
        }
        // The strip of tape.
        Box(Modifier.offset(x = 62.dp, y = (-8).dp).rotate(3f).size(width = 44.dp, height = 16.dp).background(style.tape))
    }
}

/**
 * The title of 1 vs 1 in the two inks: its first 1 in the next level's red, its last in the passed
 * levels' blue, the rest in pencil. It looks for the digits, so a translation can move the words.
 */
private fun sides(title: String, style: MapStyle): AnnotatedString = buildAnnotatedString {
    append(title)
    val first = title.indexOf('1')
    val last = title.lastIndexOf('1')
    if (first >= 0 && last > first) {
        addStyle(SpanStyle(color = style.next), first, first + 1)
        addStyle(SpanStyle(color = style.done), last, last + 1)
    }
}

/** Between worlds: the next world's name, and what opens it while it is locked. */
@Composable
private fun Banner(world: WorldStop, style: MapStyle, onLocked: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 64.dp, end = 16.dp, top = 24.dp, bottom = 24.dp)
            .then(if (world.isOpen) Modifier.semantics(mergeDescendants = true) {} else Modifier.clickable(role = Role.Button, onClick = onLocked)),
    ) {
        Text(stringResource(R.string.map_world_number, world.world.number), style = MaterialTheme.typography.labelLarge, color = style.graphite)
        Text(
            world.world.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = if (world.isOpen) style.done else style.graphite,
        )
        if (!world.isOpen) {
            for (line in lockLines(world)) {
                Text(line, style = MaterialTheme.typography.bodyMedium, color = style.pencil, textAlign = TextAlign.Center)
            }
        }
    }
}

/** What a locked world waits for: the previous boss, the stars, or both. */
@Composable
internal fun lockLines(world: WorldStop): List<String> = buildList {
    world.bossNeeded?.let { add(stringResource(R.string.map_locked_boss, it.code, it.name)) }
    if (world.starsNeeded > 0) add(stringResource(R.string.map_locked_stars, world.world.starsToOpen, world.world.starsToOpen - world.starsNeeded))
}

@Composable
private fun Stop(row: MapRow.Stop, style: MapStyle, moves: DoodleMoves, onOpen: () -> Unit, motion: UnlockMotion? = null, calls: MapCalls? = null) {
    LocalRowComposed.current()
    val stop = row.stop
    // The next level is circled again by the map's calls and nudges (motion.md, "A map that comes alive").
    val again = calls?.takeIf { row.isNext }
    val description = stopDescription(row)
    val part = motion?.roleOf(stop.level)
    val clock = motion?.clock
    val times = motion?.times
    // The level just passed still looks next until its stop fills; the level it opens looks locked until it is circled.
    val first = motion?.unlock?.firstPass == true
    val before = motion?.unlock?.starsBefore ?: 0
    val stillNext by remember(part, clock) { derivedStateOf { part == StopRole.PASSED && first && clock != null && clock.now < Unlocking.FILL_FROM } }
    val filled by remember(part, clock) { derivedStateOf { part != StopRole.PASSED || !first || clock == null || clock.now >= (Unlocking.FILL_FROM + Unlocking.FILL_TO) / 2 } }
    val circled by remember(part, clock) { derivedStateOf { part != StopRole.OPENED || clock == null || times == null || times.circle(clock.now) > 0f } }
    val inking = if (part == StopRole.PASSED && first && row.nextX != null) motion else null
    val doodles = doodleImages(MapPages.of(stop.level.world)?.doodlesAt(stop.level.number).orEmpty())
    val spots = remember(doodles) { spotsOf(doodles) }
    if (spots.isNotEmpty()) DisposableEffect(moves, row.key) { onDispose { moves.leave(row.key) } }
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(row.height)
            .then(if (spots.isEmpty()) Modifier else Modifier.onPlaced { moves.place(row.key, it, spots) })
            .drawBehind {
                drawDoodles(doodles, moves)
                val nextX = row.nextX ?: return@drawBehind
                val inked = if (inking == null) 1f else inking.times.path(inking.clock.now)
                drawPathTo(row.x, nextX, row.nextHeight, row.nextOpen, style, inked, endGap = row.nextGap)
            },
    ) {
        LocalRowComposed.current()
        val centerX = maxWidth * row.x
        val centerY = row.height / 2
        val width = if (stop.isBoss) CASTLE_WIDTH else TOUCH_SIZE
        val height = if (stop.isBoss) CASTLE_HEIGHT else TOUCH_SIZE
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .offset(x = centerX - width / 2, y = centerY - height / 2)
                .size(width, height)
                .then(
                    if (again == null) Modifier else Modifier.graphicsLayer {
                        val swell = MapNudge.scale(again.circling())
                        scaleX = swell
                        scaleY = swell
                    },
                )
                .clickable(onClick = onOpen)
                .clearAndSetSemantics {
                    contentDescription = description
                    role = Role.Button
                    onClick { onOpen(); true }
                },
        ) {
            val look = when {
                stillNext -> row.copy(isNext = true, stop = stop.copy(state = LevelState.OPEN))
                !filled -> row.copy(stop = stop.copy(state = LevelState.OPEN))
                !circled -> row.copy(isNext = false, stop = stop.copy(state = LevelState.LOCKED))
                else -> row
            }
            val draws = when {
                clock == null || times == null -> null
                part == StopRole.PASSED && first -> StopDraw.Fill { times.fill(clock.now) to times.rings(clock.now) }
                part == StopRole.OPENED -> StopDraw.Circle { times.circle(clock.now) }
                else -> null
            } ?: again?.let { StopDraw.Again { MapNudge.ring(it.circling()) } }
            if (stop.isBoss) Castle(look, style) else Node(look, style, draws)
        }
        // The stars sit above a passed level, as on the canvas. New ones fly in from the result note.
        if (stop.state == LevelState.PASSED) {
            val top = if (stop.isBoss) centerY - height / 2 - 14.dp else centerY - STOP_SIZE / 2 - 16.dp
            val window = LocalWindowInfo.current.containerSize
            var at by remember { mutableStateOf(Offset.Zero) }
            Row(
                Modifier
                    .offset(x = centerX - 20.dp, y = top)
                    .onGloballyPositioned { at = it.positionInRoot() }
                    .clearAndSetSemantics { },
            ) {
                repeat(3) {
                    val earned = it < stop.stars
                    val flight = if (part == StopRole.PASSED && clock != null && times != null && it >= before && earned) Modifier.graphicsLayer {
                        val p = times.star(clock.now, it - before)
                        // From where the result note showed it, low in the middle of the screen.
                        translationX = (window.width / 2f - at.x - 13.dp.toPx() * (it + 0.5f)) * (1f - p)
                        translationY = (window.height * 0.6f - at.y) * (1f - p)
                        val size = 1f + 2.5f * (1f - p)
                        scaleX = size
                        scaleY = size
                    } else Modifier
                    Icon(
                        Doodles.star(if (earned) style.next else style.graphite, earned),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = flight.size(13.dp),
                    )
                }
            }
        }
        if (stillNext) NextLabel(row, style, centerX, centerY)
        if (row.isNext && circled) {
            val write = when {
                part == StopRole.OPENED && clock != null && times != null -> ({ times.next(clock.now) })
                again != null -> ({ MapNudge.next(again.circling()) })
                else -> ({ 1f })
            }
            NextLabel(row, style, centerX, centerY, write)
        }
    }
}

/** How a stop draws its part in an unlock: the passed stop filling, or the opened one being circled. */
private sealed interface StopDraw {
    /** The blue disc's share of the stop, and how much of the red rings is left. */
    class Fill(val at: () -> Pair<Float, Float>) : StopDraw

    /** The red rings drawn round the stop: 0 to 2 loops. */
    class Circle(val loops: () -> Float) : StopDraw

    /** The next level's outer ring drawn again: how much of it is drawn, from 0 to 1. */
    class Again(val drawn: () -> Float) : StopDraw
}

/**
 * A level's stop: blue when passed, ringed twice in red when next, dashed while locked. In an
 * unlock it [draws] its part: the passed stop fills with a blue disc growing from its centre while
 * its red rings shrink away; the opened one is circled twice in red.
 */
@Composable
private fun Node(row: MapRow.Stop, style: MapStyle, draws: StopDraw? = null) {
    val stop = row.stop
    val ink = when {
        stop.state == LevelState.PASSED -> style.onDone
        row.isNext || stop.state == LevelState.OPEN -> style.next
        else -> style.graphite
    }
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(TOUCH_SIZE)) {
        Canvas(Modifier.matchParentSize()) {
            val r = STOP_SIZE.toPx() / 2
            val big = TOUCH_SIZE.toPx() / 2
            when {
                draws is StopDraw.Fill -> {
                    val (fill, rings) = draws.at()
                    drawCircle(style.card, big * rings.coerceAtLeast(fill * r / big))
                    if (rings > 0f) {
                        drawCircle(style.next, (big - 1.5.dp.toPx()) * rings, style = Stroke(3.dp.toPx()))
                        drawCircle(style.next, (big + 5.25.dp.toPx()) * rings, style = Stroke(2.5.dp.toPx()))
                    }
                    drawCircle(style.done, r * fill)
                }
                draws is StopDraw.Circle && draws.loops().let { it > 0f && it < 2f } -> {
                    val loops = draws.loops()
                    drawCircle(style.card, big)
                    drawArc(style.next, -90f, 360f * loops.coerceAtMost(1f), useCenter = false,
                        topLeft = Offset(center.x - big + 1.5.dp.toPx(), center.y - big + 1.5.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(2 * (big - 1.5.dp.toPx()), 2 * (big - 1.5.dp.toPx())),
                        style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                    val outer = big + 5.25.dp.toPx()
                    if (loops > 1f) {
                        drawArc(style.next, -90f, 360f * (loops - 1f), useCenter = false,
                            topLeft = Offset(center.x - outer, center.y - outer),
                            size = androidx.compose.ui.geometry.Size(2 * outer, 2 * outer),
                            style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
                    }
                }
                stop.state == LevelState.PASSED -> drawCircle(style.done, r)
                row.isNext -> {
                    val big = TOUCH_SIZE.toPx() / 2
                    drawCircle(style.card, big)
                    drawCircle(style.next, big - 1.5.dp.toPx(), style = Stroke(3.dp.toPx()))
                    drawCircle(style.paper, big + 2.dp.toPx(), style = Stroke(4.dp.toPx()))
                    val outer = big + 5.25.dp.toPx()
                    val drawn = (draws as? StopDraw.Again)?.drawn() ?: 1f
                    if (drawn >= 1f) {
                        drawCircle(style.next, outer, style = Stroke(2.5.dp.toPx()))
                    } else if (drawn > 0f) {
                        // Drawn again like a pen: from its lower left, clockwise.
                        drawArc(style.next, 135f, 360f * drawn, useCenter = false,
                            topLeft = Offset(center.x - outer, center.y - outer),
                            size = androidx.compose.ui.geometry.Size(2 * outer, 2 * outer),
                            style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
                    }
                }
                stop.state == LevelState.OPEN -> {
                    drawCircle(style.card, r)
                    drawCircle(style.next, r - 1.dp.toPx(), style = Stroke(2.dp.toPx()))
                }
                else -> {
                    drawCircle(style.paper, r)
                    drawCircle(
                        style.graphite,
                        r - 1.dp.toPx(),
                        style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))),
                    )
                }
            }
        }
        Text(
            "${stop.level.number}",
            color = ink,
            fontSize = if (row.isNext) 20.sp else 16.sp,
            fontWeight = if (row.isNext || stop.state == LevelState.PASSED) FontWeight.ExtraBold else FontWeight.Bold,
        )
    }
}

/**
 * A boss level and "Boss 15" under it: the world's boss stop from its map page, beaten once the
 * level is passed.
 */
@Composable
private fun Castle(row: MapRow.Stop, style: MapStyle) {
    val page = MapPages.of(row.stop.level.world)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.size(width = CASTLE_WIDTH, height = 76.dp)) {
            if (page != null) PlacePicture(if (row.stop.state == LevelState.PASSED) page.bossBeaten else page.boss)
        }
        Text(stringResource(R.string.map_boss, row.stop.level.number), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = style.pencil)
    }
}

/** "next!" in red beside the next level, with an arrow to it, on the side with more room. */
@Composable
private fun NextLabel(row: MapRow.Stop, style: MapStyle, centerX: Dp, centerY: Dp, written: () -> Float = { 1f }) {
    val onLeft = row.x > 0.5f
    val reach = (if (row.stop.isBoss) CASTLE_WIDTH / 2 else TOUCH_SIZE / 2 + 6.dp) + 4.dp
    val width = 108.dp
    val arrow = remember(style) { Doodles.arrow(style.next) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (onLeft) Arrangement.End else Arrangement.Start,
        modifier = Modifier
            .offset(x = if (onLeft) centerX - reach - width else centerX + reach, y = centerY - 16.dp)
            .width(width)
            // It writes in, left to right, when an unlock circles the level.
            .writeIn(written)
            .clearAndSetSemantics { },
    ) {
        // The arrow points left as drawn: towards a level on the left of the label. Mirrored, it
        // points right.
        val arrowIcon = @Composable {
            Icon(
                arrow,
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(width = 30.dp, height = 18.dp).graphicsLayer { scaleX = if (onLeft) -1f else 1f },
            )
        }
        if (!onLeft) arrowIcon()
        Text(
            stringResource(R.string.map_next_hand),
            color = style.next,
            style = HAND,
        )
        if (onLeft) arrowIcon()
    }
}

@Composable
private fun stopDescription(row: MapRow.Stop): String {
    val stop = row.stop
    val parts = mutableListOf(stringResource(R.string.map_level, stop.level.code))
    if (stop.isBoss) parts += stop.level.name
    when {
        row.isNext -> parts += stringResource(R.string.map_next)
        stop.state == LevelState.LOCKED -> parts += stringResource(R.string.map_locked)
        stop.state == LevelState.PASSED -> parts += pluralStringResource(R.plurals.map_stars, stop.stars, stop.stars)
        else -> Unit
    }
    return parts.joinToString(", ")
}

/**
 * The stretch of path from a stop at [x] up to the next one at [nextX], in a row [nextHeight] tall:
 * inked and dashed up to a stop that is [inked] (open, or a chest reached), dotted in graphite
 * beyond it. The stops are drawn over its ends; it keeps [startGap] and [endGap] away from the
 * middle of a picture at either end, which it would show through.
 */
private fun DrawScope.drawPathTo(
    x: Float,
    nextX: Float,
    nextHeight: Dp,
    inked: Boolean,
    style: MapStyle,
    inkedPart: Float = 1f,
    startGap: Dp = 0.dp,
    endGap: Dp = 0.dp,
) {
    val from = Offset(size.width * x, size.height / 2)
    // A boss's path ends under its castle's label, not through it.
    val end = if (nextHeight == BOSS_HEIGHT) -nextHeight.toPx() / 2 + CASTLE_HEIGHT.toPx() / 2 else -nextHeight.toPx() / 2
    val to = Offset(size.width * nextX, end)
    val bend = (from.y - to.y) / 2
    val whole = Path().apply {
        moveTo(from.x, from.y)
        cubicTo(from.x, from.y - bend, to.x, to.y + bend, to.x, to.y)
    }
    val path = if (startGap == 0.dp && endGap == 0.dp) whole else {
        val measure = PathMeasure()
        measure.setPath(whole, false)
        val start = startGap.toPx().coerceAtMost(measure.length)
        Path().also { measure.getSegment(start, (measure.length - endGap.toPx()).coerceAtLeast(start), it, true) }
    }
    val dotted = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.01f, 7.dp.toPx())))
    val dashed = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 6.dp.toPx())))
    if (!inked) return drawPath(path, style.graphite, style = dotted)
    if (inkedPart >= 1f) return drawPath(path, style.done, style = dashed)
    // An unlock inks the path in from the passed stop: dashed in blue as far as it got, dotted beyond.
    val measure = PathMeasure()
    measure.setPath(path, false)
    val length = measure.length
    val done = Path()
    val rest = Path()
    measure.getSegment(0f, length * inkedPart, done, true)
    measure.getSegment(length * inkedPart, length, rest, true)
    drawPath(rest, style.graphite, style = dotted)
    if (inkedPart > 0f) drawPath(done, style.done, style = dashed)
}

/**
 * A chest on the path (canvas `map`, between levels 10 and 11): closed until it is opened, then
 * open. The same picture in every world. A tap on a ready or locked chest calls [onOpen]; an
 * opened one does nothing. A ready chest the map's [calls] point at rattles on its foot.
 */
@Composable
private fun ChestOnPath(row: MapRow.ChestRow, style: MapStyle, onOpen: () -> Unit, calls: MapCalls? = null) {
    val stop = row.chest
    val opened = stop.state == ChestState.OPENED
    val description = listOfNotNull(
        stringResource(R.string.map_chest, stop.chest.after.code),
        when (stop.state) {
            ChestState.READY -> stringResource(R.string.map_chest_ready)
            ChestState.OPENED -> stringResource(R.string.map_chest_opened)
            ChestState.LOCKED -> stringResource(R.string.map_locked)
        },
    ).joinToString(", ")
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(CHEST_HEIGHT)
            .drawBehind {
                val gap = chestGap(opened)
                row.nextX?.let { drawPathTo(row.x, it, row.nextHeight, row.nextOpen, style, startGap = gap) }
            },
    ) {
        val centerX = maxWidth * row.x
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .offset(x = centerX - TOUCH_SIZE / 2, y = (CHEST_HEIGHT - TOUCH_SIZE) / 2)
                .size(TOUCH_SIZE)
                .then(if (opened) Modifier else Modifier.clickable(onClick = onOpen))
                .clearAndSetSemantics {
                    contentDescription = description
                    if (!opened) {
                        role = Role.Button
                        onClick { onOpen(); true }
                    }
                },
        ) {
            val rattles = calls?.takeIf { stop.state == ChestState.READY }
            PlacePicture(
                if (opened) MapPages.CHEST_OPEN else MapPages.CHEST,
                if (rattles == null) Modifier else Modifier.graphicsLayer {
                    val t = rattles.rattling(row.key)
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    rotationZ = ChestRattle.turn(t)
                    translationY = -ChestRattle.rise(t).dp.toPx()
                },
            )
        }
    }
}

/**
 * The foot of a world's path: its start picture standing on the path, the doodles of the start
 * (level 0 of its [MapPage]) and the path on to the first level. Nothing to open: a tap on the
 * start picture or a doodle only plays its move ([moves]).
 */
@Composable
private fun Start(row: MapRow.Start, style: MapStyle, moves: DoodleMoves) {
    LocalRowComposed.current()
    val doodles = doodleImages(row.page.doodlesAt(0))
    val picture = row.page.start
    val start = ImageBitmap.imageResource(picture.of(GameTheme.isDark))
    val size = placeSize(start)
    val top = START_HEIGHT / 2 + START_BASE - size.height
    val spots = remember(doodles, picture, size, row.x) {
        spotsOf(doodles) + listOfNotNull(picture.move?.let { Spot(picture, it, row.x, top, size.width, size.height) })
    }
    DisposableEffect(moves, row.key) { onDispose { moves.leave(row.key) } }
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(START_HEIGHT)
            .onPlaced { moves.place(row.key, it, spots) }
            .drawBehind {
                drawDoodles(doodles, moves)
                drawPathTo(row.x, row.nextX, row.nextHeight, row.nextOpen, style, startGap = START_GAP)
            }
            .clearAndSetSemantics { },
    ) {
        LocalRowComposed.current()
        Image(
            start,
            contentDescription = null,
            filterQuality = FilterQuality.High,
            modifier = Modifier
                .offset(x = maxWidth * row.x - size.width / 2, y = top)
                .requiredSize(size)
                .drawWithContent { moved(picture.move, moves.time(picture), Rect(Offset.Zero, this.size)) { this@drawWithContent.drawContent() } },
        )
    }
}

/** A place on the path at its own size ([PLACE_PX_PER_DP]), in the light or dark version. */
@Composable
internal fun PlacePicture(picture: Picture, modifier: Modifier = Modifier) =
    PlacePicture(ImageBitmap.imageResource(picture.of(GameTheme.isDark)), modifier)

@Composable
private fun PlacePicture(image: ImageBitmap, modifier: Modifier = Modifier) {
    Image(image, contentDescription = null, filterQuality = FilterQuality.High, modifier = modifier.requiredSize(placeSize(image)))
}

private fun placeSize(image: ImageBitmap) = DpSize((image.width / PLACE_PX_PER_DP).dp, (image.height / PLACE_PX_PER_DP).dp)

/** The pictures of [doodles], in the light or dark version. */
@Composable
private fun doodleImages(doodles: List<Doodle>): List<Pair<Doodle, ImageBitmap>> {
    val dark = GameTheme.isDark
    return doodles.map { it to ImageBitmap.imageResource(it.picture.of(dark)) }
}

/** The pictures of [doodles] that move, where [drawDoodles] draws them in their row. */
private fun spotsOf(doodles: List<Pair<Doodle, ImageBitmap>>): List<Spot> = doodles.mapNotNull { (doodle, image) ->
    doodle.picture.move?.let { Spot(doodle, it, doodle.x, doodle.top, doodle.width, doodle.width * image.height / image.width) }
}

/**
 * Draws [doodles] in a row, each [Doodle.width] wide, centred at its share of the width and hanging
 * from its top; each one [moves] is playing turned, shifted and squashed as its move says.
 */
private fun DrawScope.drawDoodles(doodles: List<Pair<Doodle, ImageBitmap>>, moves: DoodleMoves) {
    for ((doodle, image) in doodles) {
        val width = doodle.width.toPx().roundToInt()
        val height = (doodle.width.toPx() * image.height / image.width).roundToInt()
        val at = IntOffset((size.width * doodle.x - doodle.width.toPx() / 2).roundToInt(), doodle.top.toPx().roundToInt())
        val move = doodle.picture.move
        moved(move, if (move == null) -1f else moves.time(doodle), Rect(at.x.toFloat(), at.y.toFloat(), (at.x + width).toFloat(), (at.y + height).toFloat())) {
            drawImage(image, dstOffset = at, dstSize = IntSize(width, height), filterQuality = FilterQuality.High)
        }
    }
}

/**
 * Draws [draw], a picture in [box], [t] ms into its [move]: turned and squashed round its foot or
 * its middle, and shifted. Exactly as it is when it is not moving (t < 0).
 */
private inline fun DrawScope.moved(move: DoodleMove?, t: Float, box: Rect, draw: DrawScope.() -> Unit) {
    if (move == null || t < 0f) {
        draw()
        return
    }
    val pivot = Offset(box.center.x, if (move.foot) box.bottom else box.center.y)
    val dx = move.shift(t).dp.toPx()
    val dy = -move.rise(t).dp.toPx()
    withTransform({
        translate(dx, dy)
        rotate(move.turn(t), pivot)
        scale(move.width(t), move.height(t), pivot)
    }) { draw() }
}

/** The player's title as the app names it. */
@Composable
internal fun titleName(title: Title): String = stringResource(
    when (title) {
        Title.NOVICE -> R.string.title_novice
        Title.APPRENTICE -> R.string.title_apprentice
        Title.STRATEGIST -> R.string.title_strategist
        Title.MASTER -> R.string.title_master
        Title.GRANDMASTER -> R.string.title_grandmaster
    },
)
