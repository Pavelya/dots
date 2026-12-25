package io.github.pavelya.dots.ui.motion

import dots.engine.Booster
import dots.engine.Capture
import dots.engine.GameState
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.game.BoardMoment
import io.github.pavelya.dots.game.BoosterMoment
import io.github.pavelya.dots.game.ThreatMark
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/**
 * The times of docs/design/motion.md, as the drawing reads them. Each check names the row of the
 * page it comes from; a movement must start and end within 10% of the page's times (V-05).
 */
class MotionTimesTest {
    /** [actual] ms is within 10% of the page's [expected] ms. */
    private fun near(expected: Float, actual: Float) =
        assertTrue("$actual ms is not within 10% of $expected ms", abs(actual - expected) <= expected * 0.1f)

    /** The first time from [from] at which [moved] is past 0, in 1 ms steps. */
    private fun starts(from: Float = 0f, moved: (Float) -> Float): Float {
        var t = from
        while (moved(t) <= 0f && t < 10_000f) t++
        return t
    }

    /** The first time at which [moved] has reached 1. */
    private fun ends(moved: (Float) -> Float): Float {
        var t = 0f
        while (moved(t) < 1f && t < 10_000f) t++
        return t
    }

    @Test
    fun `placing a dot grows it to 115 percent at 120 ms and settles it at 200 ms`() {
        assertEquals(0f, Placing.dotScale(0f))
        assertEquals(1.15f, Placing.dotScale(120f), 0.001f)
        assertEquals(1f, Placing.dotScale(200f))
        assertEquals(1f, Placing.dotScale(5_000f))
        near(80f, starts { Placing.links(it) })
        near(230f, ends { Placing.links(it) })
        near(200f, Placing.PINHOLE)
        near(200f, Placing.PEN_STROKE)
    }

    @Test
    fun `between two people the loop round the new side is drawn in 300 ms, ease out`() {
        assertEquals(0f, WhoseTurn.loop(0f))
        near(300f, ends { WhoseTurn.loop(it) })
        assertEquals(1f, WhoseTurn.loop(5_000f))
        assertTrue("ease out: past half way at 150 ms", WhoseTurn.loop(150f) > 0.5f)
    }

    @Test
    fun `drag's guides are drawn out in 100 ms`() {
        assertEquals(0f, Guides.length(0f))
        near(100f, ends { Guides.length(it) })
    }

    @Test
    fun `the computer's move spreads two ripples of 700 ms, from 22 to 96 dp, and grows its edge marks in 150 ms`() {
        assertEquals(0f, Announce.ripple(0f, 0))
        assertNull(Announce.ripple(700f, 0))
        assertNull(Announce.ripple(199f, 1))
        assertEquals(0f, Announce.ripple(200f, 1))
        assertNull(Announce.ripple(900f, 1))
        assertEquals(22f to 96f, Announce.RIPPLE_FROM to Announce.RIPPLE_TO)
        assertEquals(3f to 0.5f, Announce.LINE_FROM to Announce.LINE_TO)
        near(150f, ends { Announce.marksIn(it) })
        assertEquals(1f, Announce.marksOut(0f))
        assertEquals(0f, Announce.marksOut(150f))
        near(900f, Announce.LENGTH)
    }

    @Test
    fun `a capture draws its ring from 150 to 550 ms, spreads its wash, cuts its dots, and lands +N at 1100 ms`() {
        val capture = Capturing(big = false)
        near(150f, starts { capture.ring(it) })
        near(550f, ends { capture.ring(it) })
        near(500f, starts { capture.wash(it) })
        near(800f, ends { capture.wash(it) })
        near(600f, starts { capture.cut(it, 0) })
        near(700f, ends { capture.cut(it, 0) })
        near(640f, starts { capture.cut(it, 1) })
        near(700f, starts { capture.plusGrow(it) })
        near(850f, starts { capture.plusFlight(it) })
        near(1100f, ends { capture.plusFlight(it) })
        near(800f, capture.face)
        near(1100f, capture.score)
        assertEquals(1.3f, capture.scoreScale(1_175f), 0.001f)
        assertEquals(1.06f, capture.noteScale(1_175f), 0.001f)
        assertEquals(1f, capture.scoreScale(1_250f))
        near(1250f, capture.length)
        assertEquals(0f, capture.shake(700f))
        assertNull(capture.burst(700f))
    }

    /** motion.md, "Capture on a pearl". */
    @Test
    fun `a capture on a pearl swells the pearl to 140 percent from 650 to 850 ms, back by 1050 ms, and fades its words from 1100 to 1250 ms`() {
        val capture = Capturing(big = false)
        assertEquals(1f, capture.pearlScale(0f))
        near(650f, starts { capture.pearl(it) })
        near(850f, ends { capture.pearl(it) })
        assertEquals(1.4f, capture.pearlScale(850f), 0.0001f)
        near(1050f, starts(from = 850f) { if (capture.pearl(it) == 0f) 1f else 0f })
        assertEquals("exactly Pencil and 100% after", 1f, capture.pearlScale(1_050f))
        near(700f, starts { capture.pearlWords(it) })
        near(850f, ends { capture.pearlWords(it) })
        assertEquals("the words stay while +N flies", 1f, capture.pearlWords(1_000f))
        assertEquals(1f, capture.pearlWordsInk(1_100f))
        near(1100f, starts { 1f - capture.pearlWordsInk(it) })
        near(1250f, ends { 1f - capture.pearlWordsInk(it) })
        assertEquals("no longer than a capture", 1250f, capture.length)
        near(1000f, Capturing.PEARL_WORDS_HELD)
    }

    /** motion.md, "Capture on a pearl": a big capture keeps "Six at once!", and its pearls still swell before its +N shows. */
    @Test
    fun `a big capture on a pearl has no pearl words, and its pearl swells as its +N grows in`() {
        val big = Capturing.of(6)
        assertTrue((0..1400).all { big.pearlWords(it.toFloat()) == 0f })
        near(1000f, ends { big.pearl(it) })
        assertEquals(1.4f, big.pearlScale(1_000f), 0.0001f)
        assertEquals(0f, big.pearl(1_400f))
    }

    @Test
    fun `a capture is on a pearl when its points are more than its dots`() {
        val state = GameState.fromAscii("""
            .....
            ..R..
            .RQR.
            .....
            .....
        """)
        val move = state.play(Pos(2, 3))
        val moment = BoardMoment(1, Pos(2, 3), Player.RED, announced = false, captures = move.captures)
        assertEquals(2, moment.points)
        assertTrue(moment.onPearl)
        val plain = BoardMoment(2, Pos(2, 3), Player.RED, announced = false, captures = listOf(Capture(Player.RED, listOf(Pos(2, 2)), listOf(Pos(2, 2)), Pos(2, 3))))
        assertFalse(plain.onPearl)
    }

    @Test
    fun `a big capture of 5 dots draws its ring until 650 ms, shakes and bursts, and ends at 1400 ms`() {
        assertEquals(false, Capturing.of(4).big)
        val big = Capturing.of(5)
        assertEquals(true, big.big)
        near(650f, ends { big.ring(it) })
        near(650f, starts { abs(big.shake(it)) })
        assertEquals(0f, big.shake(830f))
        assertTrue((650..830).all { abs(big.shake(it.toFloat())) <= 2f })
        assertEquals(0f, big.burst(650f))
        assertNull(big.burst(900f))
        near(650f, starts { big.wash(it) })
        near(950f, ends { big.wash(it) })
        near(700f, starts { big.cut(it, 0) })
        near(730f, starts { big.cut(it, 1) })
        near(850f, starts { big.plusGrow(it) })
        near(1250f, ends { big.plusFlight(it) })
        near(900f, big.face)
        assertEquals(1f, big.words(1_100f))
        assertEquals(0f, big.words(1_400f))
        near(1400f, big.length)
    }

    /** cosmetics.md, "Lasso", How the capture moves. */
    @Test
    fun `Lasso throws its rope from 150 to 450 ms at 115 percent, pulls it tight by 550 ms, and keeps the theme's other times`() {
        val capture = Capturing(big = false)
        near(150f, starts { RingEffects.thrown(capture, it) })
        near(450f, ends { RingEffects.thrown(capture, it) })
        assertEquals(1.15f, RingEffects.rope(capture, 300f), 0.0001f)
        assertEquals(1.15f, RingEffects.rope(capture, 450f), 0.0001f)
        assertTrue(RingEffects.rope(capture, 500f) in 1f..1.15f)
        near(450f, starts { 1.15f - RingEffects.rope(capture, it) })
        near(550f, ends { if (RingEffects.rope(capture, it) == 1f) 1f else 0f })
        assertEquals("exactly its place once tight", 1f, RingEffects.rope(capture, 550f))
        near(550f, capture.ringEnd)
        near(500f, capture.washStart)
        val big = Capturing(big = true)
        near(550f, ends { RingEffects.thrown(big, it) })
        assertEquals(1f, RingEffects.rope(big, 650f))
        assertTrue(RingEffects.rope(big, 600f) > 1f)
    }

    /** cosmetics.md, "Rubber stamp", How the capture moves. */
    @Test
    fun `Rubber stamp comes down from 250 to 550 ms, from 125 percent and from Paper, and its cuts start at 600 ms`() {
        val capture = Capturing(big = false)
        near(250f, starts { RingEffects.down(capture, it) })
        near(550f, ends { RingEffects.down(capture, it) })
        assertEquals(0f, RingEffects.down(capture, 250f))
        assertEquals(1.25f, RingEffects.stamp(capture, 250f), 0.0001f)
        assertEquals("exactly its place once down", 1f, RingEffects.stamp(capture, 550f))
        near(600f, capture.cutStart)
        val big = Capturing(big = true)
        near(650f, ends { RingEffects.down(big, it) })
        assertTrue(RingEffects.stamp(big, 600f) > 1f)
    }

    @Test
    fun `in Star chart a ring effect twinkles only the closing star, from 100 ms before the ring closes`() {
        val capture = Capturing(big = false)
        assertEquals(1f, RingEffects.closingStar(capture, 449f))
        assertTrue(RingEffects.closingStar(capture, 510f) > 1.2f)
        assertEquals(1f, RingEffects.closingStar(capture, 571f))
    }

    @Test
    fun `a threat draws in in 250 ms, pulses three times in 1600 ms each, and is still from 5050 ms`() {
        near(200f, Threat.DELAY)
        near(250f, ends { Threat.drawIn(it) })
        assertEquals(0f, Threat.pulse(250f))
        assertEquals(1f, Threat.pulse(250f + 800f), 0.001f)
        assertEquals(1f, Threat.pulse(250f + 1600f + 800f), 0.001f)
        assertEquals(1f, Threat.pulse(250f + 3200f + 800f), 0.001f)
        assertEquals(0f, Threat.pulse(5_050f))
        assertEquals(0f, Threat.pulse(9_000f))
        near(5050f, Threat.STILL)
    }

    @Test
    fun `dots running out write the row in 50 ms apart, swell the number in 300 ms and write Last dot in 300 ms`() {
        assertEquals(5, RunningOut.LOW)
        near(50f, starts { RunningOut.pieceIn(it, 1) })
        near(200f, ends { RunningOut.pieceIn(it, 1) })
        near(150f, ends { 1f - RunningOut.pieceOut(it) })
        assertEquals(1.3f, RunningOut.numberScale(150f), 0.001f)
        assertEquals(1f, RunningOut.numberScale(300f))
        assertEquals(0f, RunningOut.nudge(400f))
        assertEquals(3f, RunningOut.nudge(100f), 0.001f)
        near(300f, ends { RunningOut.lastDot(it) })
    }

    @Test
    fun `out of dots, the tool bar leaves in 250 ms, the note comes up in 300 ms and its head writes in from 300 to 600 ms`() {
        near(250f, ends { OutOfDots.toolsOut(it) })
        near(300f, ends { OutOfDots.noteIn(it) })
        near(300f, starts { OutOfDots.head(it) })
        near(600f, ends { OutOfDots.head(it) })
        assertEquals(1f, OutOfDots.head(OutOfDots.LENGTH))
        assertEquals(1f, OutOfDots.noteIn(OutOfDots.LENGTH))
    }

    @Test
    fun `the end of Level 7, with three areas, brings the note at 1100 ms`() {
        val level7 = EndOfGame(areas = 3)
        near(250f, ends { level7.toolsOut(it) })
        near(300f, level7.areaStart(0))
        near(450f, level7.areaStart(1))
        near(1100f, level7.noteStart)
        assertEquals(1f, level7.glow(450f, 0), 0.001f)
        // With many areas the gap shrinks, so that all of them have lit up by 1500 ms.
        val many = EndOfGame(areas = 12)
        assertTrue(many.lastArea <= 1_500f)
        assertEquals(500f, EndOfGame(areas = 0).noteStart)
    }

    @Test
    fun `the result note slides up in 300 ms, then writes its headline and stamps a star every 300 ms`() {
        near(300f, ends { ResultReveal.slide(it) })
        assertEquals(-1f, ResultReveal.tip(150f))
        assertEquals(0f, ResultReveal.tip(300f))
        // The star reveal's 0 ms is the note settled.
        val settled = ResultReveal.SETTLED
        near(300f, ends { ResultReveal.headline(it + settled) })
        near(300f, starts { ResultReveal.star(it + settled, 0, earned = true) })
        near(500f, ends { ResultReveal.star(it + settled, 0, earned = true) })
        near(800f, ends { ResultReveal.star(it + settled, 1, earned = true) })
        near(1100f, ends { ResultReveal.star(it + settled, 2, earned = false) })
        near(1100f, ResultReveal.LENGTH - settled)
    }

    @Test
    fun `the level unlock fills the stop at 500 ms, inks the path, circles the next level, and brings its card at 1800 ms`() {
        val unlock = Unlocking(worldOpens = false)
        near(400f, ends { unlock.star(it, 0) })
        near(500f, ends { unlock.star(it, 1) })
        near(500f, starts { unlock.fill(it) })
        near(800f, ends { unlock.fill(it) })
        near(650f, ends { 1f - unlock.rings(it) })
        near(800f, starts { unlock.path(it) })
        near(1200f, ends { unlock.path(it) })
        near(1200f, starts { unlock.circle(it) })
        assertEquals(2f, unlock.circle(1_600f))
        near(1300f, starts { unlock.next(it) })
        near(1800f, unlock.card)
        assertEquals(0f, unlock.page(1_000f))
    }

    @Test
    fun `the calls on arrival circle the next level from 300 ms, rattle the chest from 900 ms and lift the puzzle from 1700 ms`() {
        val all = ArrivalCalls(next = true, chest = true, puzzle = true)
        near(300f, all.nextAt!!)
        near(900f, all.chestAt!!)
        near(1700f, all.puzzleAt!!)
        near(2400f, all.length)
        // Each 300 ms after the one before, so never two at once.
        assertEquals(all.nextAt!! + MapNudge.LENGTH + 300f, all.chestAt!!)
        assertEquals(all.chestAt!! + ChestRattle.LENGTH + 300f, all.puzzleAt!!)
        assertEquals(all.puzzleAt!! + PuzzleLift.LENGTH, all.length)
    }

    @Test
    fun `a call that does not apply is skipped and the next one moves up`() {
        val noChest = ArrivalCalls(next = true, chest = false, puzzle = true)
        assertNull(noChest.chestAt)
        near(900f, noChest.puzzleAt!!)
        near(1600f, noChest.length)
        val chestOnly = ArrivalCalls(next = false, chest = true, puzzle = false)
        assertNull(chestOnly.nextAt)
        near(300f, chestOnly.chestAt!!)
        assertNull(chestOnly.puzzleAt)
        near(800f, chestOnly.length)
        assertEquals(0f, ArrivalCalls(next = false, chest = false, puzzle = false).length)
    }

    @Test
    fun `the next level's ring and next! are drawn again in 300 ms, while the stop swells to 106 percent`() {
        assertEquals(0f, MapNudge.ring(0f))
        near(300f, ends { MapNudge.ring(it) })
        assertEquals(0.5f, MapNudge.ring(150f), 0.001f)
        near(300f, ends { MapNudge.next(it) })
        assertEquals(1f, MapNudge.scale(0f))
        assertEquals(1.06f, MapNudge.scale(150f), 0.001f)
        assertEquals(1f, MapNudge.scale(300f))
        assertEquals(1f, MapNudge.scale(5_000f))
        // Without a touch: 6 s after the map is still, then 10 s later.
        assertEquals(6_000f, MapNudge.STILL)
        assertEquals(16_000f, MapNudge.STILL + MapNudge.AGAIN)
    }

    @Test
    fun `the ready chest turns -6, +5, -3,5, +2 degrees and back in 500 ms, rising 2 dp at the middle`() {
        assertEquals(0f, ChestRattle.turn(-1f))
        assertEquals(-6f, ChestRattle.turn(75f), 0.001f)
        assertEquals(5f, ChestRattle.turn(175f), 0.001f)
        assertEquals(-3.5f, ChestRattle.turn(275f), 0.001f)
        assertEquals(2f, ChestRattle.turn(375f), 0.001f)
        assertEquals(0f, ChestRattle.turn(500f))
        assertEquals(0f, ChestRattle.turn(5_000f))
        assertEquals(2f, ChestRattle.rise(250f), 0.001f)
        assertEquals(0f, ChestRattle.rise(0f))
        assertEquals(0f, ChestRattle.rise(500f))
        near(500f, ChestRattle.LENGTH)
    }

    @Test
    fun `Today's puzzle turns 2,5 degrees up and squashes to 95 percent by 210 ms, swings 1 degree past, and settles at 700 ms`() {
        assertEquals(0f, PuzzleLift.turn(-1f))
        assertEquals(-2.5f, PuzzleLift.turn(210f), 0.001f)
        assertEquals(0.95f, PuzzleLift.height(210f), 0.001f)
        assertEquals(1f, PuzzleLift.turn(420f), 0.001f)
        assertEquals(0f, PuzzleLift.turn(700f))
        assertEquals(1f, PuzzleLift.height(700f))
        assertEquals(1f, PuzzleLift.height(-1f))
        near(700f, PuzzleLift.LENGTH)
    }

    @Test
    fun `the opponent's photo turns 2 degrees round its tape and back in 300 ms, ease in-out`() {
        assertEquals(0f, PhotoRock.turn(-1f))
        assertEquals(0f, PhotoRock.turn(0f))
        assertEquals(2f, PhotoRock.turn(150f), 0.001f)
        assertTrue("ease in-out: slower than an even turn as it starts", PhotoRock.turn(15f) < 0.2f)
        assertTrue("ease in-out: slower than an even turn as it settles", PhotoRock.turn(285f) < 0.2f)
        assertTrue("it is turned all the way between", (1 until 300).all { PhotoRock.turn(it.toFloat()) > 0f })
        assertEquals(0f, PhotoRock.turn(300f))
        assertEquals(0f, PhotoRock.turn(5_000f))
        near(300f, PhotoRock.LENGTH)
    }

    @Test
    fun `the map's moves stay under the 1600 ms of its longest`() {
        for (length in listOf(MapNudge.LENGTH, ChestRattle.LENGTH, PuzzleLift.LENGTH, PhotoRock.LENGTH)) assertTrue(length <= 1_600f)
        for (move in DoodleMove.entries) assertTrue("$move", move.length <= 1_600f)
        assertEquals(1_600f, DoodleMove.entries.maxOf { it.length })
    }

    @Test
    fun `each doodle's move lasts as long as motion's table says, and ends exactly where it started`() {
        val lengths = mapOf(
            DoodleMove.SWAY to 900f, DoodleMove.SWAY_FAR to 900f, DoodleMove.BOB to 1_200f, DoodleMove.DRIFT to 1_600f,
            DoodleMove.TWINKLE to 500f, DoodleMove.FLAP to 600f, DoodleMove.HOP to 700f, DoodleMove.GLIDE to 1_200f,
            DoodleMove.TIP to 700f, DoodleMove.PRESS to 200f,
        )
        for (move in DoodleMove.entries) {
            near(lengths.getValue(move), move.length)
            for (t in listOf(-1f, 0f, move.length, 5_000f)) {
                assertEquals("$move turn at $t ms", 0f, move.turn(t))
                assertEquals("$move shift at $t ms", 0f, move.shift(t))
                assertEquals("$move rise at $t ms", 0f, move.rise(t))
                assertEquals("$move width at $t ms", 1f, move.width(t))
                assertEquals("$move height at $t ms", 1f, move.height(t))
            }
        }
    }

    @Test
    fun `the doodles turn round their foot or their middle, and only a press waits for a tap`() {
        val foot = setOf(DoodleMove.SWAY, DoodleMove.SWAY_FAR, DoodleMove.TIP, DoodleMove.PRESS)
        for (move in DoodleMove.entries) {
            assertEquals("$move turns round its foot", move in foot, move.foot)
            assertEquals("$move wakes on its own", move != DoodleMove.PRESS, move.wakes)
        }
    }

    @Test
    fun `a sway turns +4, -3, +1,5 degrees in 900 ms, and grass and daisies swing 1,6 times as far`() {
        for ((move, reach) in listOf(DoodleMove.SWAY to 1f, DoodleMove.SWAY_FAR to 1.6f)) {
            assertEquals(4f * reach, move.turn(198f), 0.001f)
            assertEquals(-3f * reach, move.turn(450f), 0.001f)
            assertEquals(1.5f * reach, move.turn(684f), 0.001f)
            assertEquals(0f, move.rise(450f))
        }
    }

    @Test
    fun `a bob turns +2,5, -2,5, +1,2 degrees in 1200 ms, rising 1,5 dp at the middle`() {
        val bob = DoodleMove.BOB
        assertEquals(2.5f, bob.turn(300f), 0.001f)
        assertEquals(-2.5f, bob.turn(600f), 0.001f)
        assertEquals(1.2f, bob.turn(900f), 0.001f)
        assertEquals(1.5f, bob.rise(600f), 0.001f)
    }

    @Test
    fun `a drift slides 8 dp and back in 1600 ms, without turning`() {
        assertEquals(8f, DoodleMove.DRIFT.shift(800f), 0.001f)
        assertEquals(0f, DoodleMove.DRIFT.turn(800f))
        assertTrue("ease in-out: slow at first", DoodleMove.DRIFT.shift(100f) < 1f)
    }

    @Test
    fun `a twinkle grows to 125 percent while turning 15 degrees, and back in 500 ms`() {
        val twinkle = DoodleMove.TWINKLE
        assertEquals(1.25f, twinkle.width(250f), 0.001f)
        assertEquals(1.25f, twinkle.height(250f), 0.001f)
        assertEquals(15f, twinkle.turn(250f), 0.001f)
    }

    @Test
    fun `a flap narrows the butterfly to 55 percent twice in 600 ms, rising 3 dp`() {
        val flap = DoodleMove.FLAP
        assertEquals(0.55f, flap.width(150f), 0.001f)
        assertEquals(1f, flap.width(300f), 0.001f)
        assertEquals(0.55f, flap.width(450f), 0.001f)
        assertEquals(1f, flap.height(150f))
        assertEquals(3f, flap.rise(300f), 0.001f)
    }

    @Test
    fun `a hop jumps the fish 10 dp in 700 ms, its nose 20 degrees up and then down`() {
        val hop = DoodleMove.HOP
        assertEquals(10f, hop.rise(350f), 0.001f)
        assertTrue("ease out on the way up", hop.rise(175f) > 5f)
        assertTrue("ease in on the way down", hop.rise(525f) > 5f)
        assertEquals(20f, hop.turn(105f), 0.001f)
        assertEquals(-20f, hop.turn(595f), 0.001f)
    }

    @Test
    fun `a glide rises 5 dp, slides 6 dp and tilts 6 degrees, and back in 1200 ms`() {
        val glide = DoodleMove.GLIDE
        assertEquals(5f, glide.rise(600f), 0.001f)
        assertEquals(6f, glide.shift(600f), 0.001f)
        assertEquals(6f, glide.turn(600f), 0.001f)
    }

    @Test
    fun `a tip turns 12 degrees to the left and back in 700 ms`() {
        assertEquals(-12f, DoodleMove.TIP.turn(350f), 0.001f)
    }

    @Test
    fun `a press squashes to 94 percent and back in 200 ms, eased out`() {
        val press = DoodleMove.PRESS
        assertEquals(0.94f, press.width(80f), 0.001f)
        assertEquals(0.94f, press.height(80f), 0.001f)
        assertTrue("ease out: past half way at 20 ms", press.height(20f) < 0.97f)
        assertEquals(0f, press.turn(80f))
    }

    @Test
    fun `when the stars open a world, its page turns in 600 ms and the rest moves 600 ms later`() {
        val world = Unlocking(worldOpens = true)
        assertEquals(0f, world.page(799f))
        assertEquals(1f, world.page(800f))
        assertEquals(0f, world.page(1_400f))
        near(1400f, starts { world.path(it) })
        near(2400f, world.card)
    }

    @Test
    fun `a moment plays out with its dot, ripples or capture, and lasts as long as a new threat's pulses`() {
        val dot = Pos(3, 3)
        assertEquals(Placing.LENGTH, BoardMoment(1, dot, Player.RED, announced = false).playOut)
        assertEquals(Announce.LENGTH, BoardMoment(2, dot, Player.BLUE, announced = true).playOut)
        val capture = Capture(Player.RED, listOf(Pos(3, 4)), listOf(Pos(3, 4)), dot)
        assertEquals(1250f, BoardMoment(3, dot, Player.RED, announced = false, captures = listOf(capture)).playOut)
        val threat = BoardMoment(4, dot, Player.BLUE, announced = true, freshThreats = setOf(ThreatMark(setOf(Pos(1, 1)), 1)))
        assertEquals(Announce.LENGTH, threat.playOut)
        assertEquals(Threat.LENGTH, threat.length)
    }

    @Test
    fun `booster effects stay under 1500 ms, Wall 400, Hint 500, Bomb 450, Double dot 300 then 250 per dot, Undo 600`() {
        near(400f, BoosterTimes.length(Booster.WALL))
        near(500f, BoosterTimes.length(Booster.HINT))
        near(450f, BoosterTimes.length(Booster.BOMB))
        near(300f, BoosterTimes.length(Booster.DOUBLE_DOT))
        near(250f, DoubleDotEffect.SPARK)
        near(600f, BoosterTimes.length(Booster.UNDO))
        assertTrue(Booster.entries.all { BoosterTimes.length(it) < 1_500f })
        assertTrue(DoubleDotEffect.CHIP_IN + 2 * DoubleDotEffect.SPARK < 1_500f)
        // The used booster's count swells to 135% and back in 200 ms.
        assertEquals(1.35f, BoosterTimes.countScale(100f), 0.001f)
        assertEquals(1f, BoosterTimes.countScale(200f))
        assertEquals(listOf(Booster.BOMB, Booster.UNDO), Booster.entries.filter(BoosterTimes::tapFinishes))
    }

    @Test
    fun `a wall's square is drawn by 200 ms and hatched by 400 ms`() {
        assertEquals(0f, WallEffect.square(0f))
        near(200f, ends { WallEffect.square(it) })
        near(200f, starts { WallEffect.hatch(it) })
        near(400f, ends { WallEffect.hatch(it) })
    }

    @Test
    fun `a hint circles its point twice, 250 ms per loop, and the circles shrink away in 150 ms`() {
        assertEquals(0f, HintEffect.loops(0f))
        assertEquals(1f, HintEffect.loops(250f), 0.001f)
        assertEquals(2f, HintEffect.loops(500f))
        assertEquals(1f, HintEffect.shrink(0f))
        near(150f, ends { 1f - HintEffect.shrink(it) })
    }

    @Test
    fun `a bomb drops in 150 ms, then its hits swell to 130 percent and are gone at 350 ms, the board shakes and the specks fly until 450 ms`() {
        assertEquals(0.6f, BombEffect.drop(0f))
        assertTrue(BombEffect.drop(149f) > 0.99f)
        assertEquals(0f, BombEffect.drop(150f))
        assertEquals(1f, BombEffect.hit(150f))
        assertEquals(1.3f, BombEffect.hit(220f), 0.001f)
        assertEquals(0f, BombEffect.hit(350f))
        assertEquals(0f, BombEffect.shake(150f))
        assertTrue((150..300).all { abs(BombEffect.shake(it.toFloat())) <= 2f })
        assertEquals(0f, BombEffect.shake(300f))
        assertNull(BombEffect.specks(149f))
        assertEquals(0f, BombEffect.specks(150f))
        assertNull(BombEffect.specks(450f))
    }

    @Test
    fun `a capture a bomb broke is taken back from 350 to 600 ms, and only then does the bomb last 600 ms`() {
        assertEquals(0f, BombEffect.takeBack(350f))
        near(350f, starts { BombEffect.takeBack(it) })
        near(600f, ends { BombEffect.takeBack(it) })
        assertEquals(1f, BombEffect.takeBack(600f))
        val before = GameState.start(3, 3)
        near(600f, BoosterMoment(1, Booster.BOMB, Player.RED, brokenFrom = before).length)
        near(450f, BoosterMoment(1, Booster.BOMB, Player.RED).length)
        assertTrue(BombEffect.BROKE_LENGTH < 1_500f)
    }

    @Test
    fun `a double dot's chip grows in in 300 ms, swells to 125 percent at the first dot and leaves in 150 ms after the second`() {
        near(300f, ends { DoubleDotEffect.chipIn(it) })
        assertEquals(1.25f, DoubleDotEffect.chipSwell(100f), 0.001f)
        assertEquals(1f, DoubleDotEffect.chipSwell(200f))
        near(150f, ends { 1f - DoubleDotEffect.chipOut(it) })
        assertEquals(0f, DoubleDotEffect.spark(0f))
        assertNull(DoubleDotEffect.spark(250f))
    }

    @Test
    fun `Undo rubs out the answer from 0 ms and the player's dot from 200 ms, 250 ms each, and is done at 600 ms`() {
        assertEquals(1f, UndoEffect.rubOut(250f, UndoEffect.ANSWER))
        near(200f, starts { UndoEffect.rubOut(it, UndoEffect.OWN) })
        near(450f, ends { UndoEffect.rubOut(it, UndoEffect.OWN) })
        assertEquals(0f, UndoEffect.strokes(100f, UndoEffect.OWN))
        assertTrue(UndoEffect.strokes(300f, UndoEffect.OWN) > 0f)
        assertEquals(0f, UndoEffect.strokes(600f, UndoEffect.ANSWER))
        near(200f, starts { UndoEffect.flight(it) })
        near(400f, ends { UndoEffect.flight(it) })
        assertEquals(0f, UndoEffect.growBack(200f))
        near(450f, ends { UndoEffect.growBack(it) })
        assertEquals(1.35f, UndoEffect.countScale(500f), 0.001f)
        assertEquals(1f, UndoEffect.countScale(600f))
        near(450f, UndoEffect.SETTLED)
        near(600f, UndoEffect.LENGTH)
    }

    @Test
    fun `a dot placed after a Double dot plays out its sparks, and one after a Hint its circles`() {
        val dot = Pos(3, 3)
        assertEquals(DoubleDotEffect.SPARK, BoardMoment(1, dot, Player.RED, announced = false, doubleDots = 2).playOut)
        assertEquals(Placing.LENGTH, BoardMoment(2, dot, Player.RED, announced = false, hintBefore = dot).playOut)
        assertNotNull(DoubleDotEffect.spark(Placing.LENGTH))
    }

    @Test
    fun `Star chart traces its line at an even speed from 150 to 550 ms, twinkles each star in 120 ms, and blends its haze in`() {
        val capture = Capturing(big = false)
        near(150f, starts { Twinkle.traced(capture, it) })
        near(550f, ends { Twinkle.traced(capture, it) })
        // An even speed: halfway round at halfway through.
        assertEquals(0.5f, Twinkle.traced(capture, 350f), 0.001f)
        // A star reached a quarter of the way round swells from 250 ms to 125% at 310 ms and is back at 370 ms.
        assertEquals(1f, Twinkle.size(capture, 250f, 0.25f))
        assertEquals(1.25f, Twinkle.size(capture, 310f, 0.25f), 0.001f)
        assertEquals(1f, Twinkle.size(capture, 370f, 0.25f))
        // The closing star twinkles last, as the line comes back to it at 550 ms (650 ms in a big capture).
        assertEquals(1f, Twinkle.size(capture, 550f, 1f))
        assertTrue(Twinkle.size(capture, 600f, 1f) > 1.2f)
        assertTrue(Twinkle.size(Capturing(big = true), 710f, 1f) > 1.2f)
        near(120f, Twinkle.LENGTH)
        near(500f, starts { Twinkle.haze(capture, it) })
        near(800f, ends { Twinkle.haze(capture, it) })
        near(650f, starts { Twinkle.haze(Capturing(big = true), it) })
        near(950f, ends { Twinkle.haze(Capturing(big = true), it) })
    }

    @Test
    fun `Neon arcade lights a piece from 120 to 200 ms, and a tube as it closes, with one 40 ms flicker and 250 ms of sparks`() {
        assertEquals(0f, NeonLight.glow(120f))
        near(200f, ends { NeonLight.glow(it) })
        assertEquals(Placing.SETTLED, NeonLight.GLOW_TO)
        for ((big, close) in listOf(false to 550f, true to 650f)) {
            val capture = Capturing(big)
            assertFalse(NeonLight.lit(capture, close - 1))
            assertTrue(NeonLight.lit(capture, close))
            assertTrue(NeonLight.lit(capture, close + 39))
            assertFalse(NeonLight.lit(capture, close + 40))
            assertFalse(NeonLight.lit(capture, close + 79))
            assertTrue(NeonLight.lit(capture, close + 80))
            assertTrue(NeonLight.lit(capture, capture.length))
            assertNull(NeonLight.sparks(capture, close - 1))
            assertEquals(0f, NeonLight.sparks(capture, close))
            assertNull(NeonLight.sparks(capture, close + 250))
        }
        assertEquals(10, NeonLight.SPARK_COUNT)
    }

    @Test
    fun `the level opening holds the mission big for 1200 ms, then shrinks it into its corner in 300 ms`() {
        assertEquals(0f, OpeningNote.shrink(OpeningNote.HOLD))
        near(1200f, starts { OpeningNote.shrink(it) })
        near(1500f, ends { OpeningNote.shrink(it) })
        near(1500f, OpeningNote.LENGTH)
        near(1500f, ends { OpeningNote.handOver(it) })
        assertTrue(starts { OpeningNote.handOver(it) } > OpeningNote.HOLD)
    }

    @Test
    fun `a note slides up in 300 ms and down in 200 ms`() {
        assertEquals(0f, NoteSlide.coming(0f))
        near(300f, ends { NoteSlide.coming(it) })
        assertEquals(1f, NoteSlide.leaving(0f))
        near(200f, ends { 1f - NoteSlide.leaving(it) })
        // Ease out coming up, ease in leaving: past halfway at half time, and not yet halfway down.
        assertTrue(NoteSlide.coming(150f) > 0.5f)
        assertTrue(NoteSlide.leaving(100f) > 0.5f)
    }

    @Test
    fun `the first start's title page gives way at 300 ms, plays one capture, writes its line and brings Level 1 at 3800 ms`() {
        // motion.md, "The first start".
        assertEquals(0f, FirstStart.leave(0f))
        near(300f, ends { FirstStart.leave(it) })
        near(300f, ends { FirstStart.squares(it) })
        assertTrue("the squares ease out", FirstStart.squares(150f) > FirstStart.leave(150f))
        near(300f, starts { FirstStart.blue(it) })
        assertEquals(1f, FirstStart.blue(500f), 0.001f)
        for ((i, lands) in listOf(550f, 700f, 850f, 1150f).withIndex()) {
            near(lands, starts { FirstStart.red(it, i) })
            assertEquals(1f, FirstStart.red(lands + 200f, i), 0.001f)
        }
        near(1300f, starts { FirstStart.ring(it) })
        near(1700f, ends { FirstStart.ring(it) })
        near(1650f, starts { FirstStart.wash(it) })
        near(1950f, ends { FirstStart.wash(it) })
        near(1750f, starts { FirstStart.cut(it) })
        near(1850f, ends { FirstStart.cut(it) })
        near(1900f, starts { FirstStart.line(it) })
        near(2300f, ends { FirstStart.line(it) })
        assertEquals(3500f, FirstStart.SITS)
        assertEquals(3800f, FirstStart.LEVEL)
        assertEquals(3500f, FirstStart.stays(still = false, talkBack = false))
        assertEquals(2000f, FirstStart.stays(still = true, talkBack = false))
        assertEquals(5000f, FirstStart.stays(still = false, talkBack = true))
        assertEquals(5000f, FirstStart.stays(still = true, talkBack = true))
    }

    @Test
    fun `the Level card after an unlock comes up from 1800 to 2100 ms`() {
        near(1800f, Unlocking(worldOpens = false).card)
        near(2100f, Unlocking(worldOpens = false).card + NoteSlide.IN)
    }

    @Test
    fun `a stop leaves the tool bar in 200 ms, grows the chip in 300 ms and slides the collector's row up from 250 to 550 ms`() {
        // motion.md, "Stop and Done": the stop's table.
        near(200f, ends { StopTimes.toolsOut(it) })
        assertEquals(0.6f, StopTimes.chip(0f), 0.001f)
        near(300f, ends { if (StopTimes.chip(it) >= 1f) 1f else 0f })
        assertEquals(1f, StopTimes.chip(5_000f))
        near(150f, ends { StopTimes.ringsIn(it) })
        near(250f, starts { StopTimes.row(it) })
        near(550f, ends { StopTimes.row(it) })
        near(550f, StopTimes.LENGTH)
        // Stop's note: its rings grow in 150 ms as it comes, and shrink away as fast after Cancel.
        assertEquals(1f, StopTimes.ringsOut(0f))
        assertEquals(0f, StopTimes.ringsOut(StopTimes.RINGS))
    }
}
