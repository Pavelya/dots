package dots.campaign

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The way to a lock on the map: the level a lock note names (docs/design/game-screens.md, "Lock notes"). */
class LockTest {
    private fun level(code: String): Level {
        val (world, number) = code.split('-').map(String::toInt)
        return Campaign.level(world, number)
    }

    /** As the canvas's lock-level and lock-chest frames: levels 1-1 to 1-6 passed, 1-7 next. */
    private val worldOne = Progress(Campaign.levels.take(6).associate { it.code to 2 })

    /**
     * As the lock-world frames: Worlds 1 and 2 passed with 45 stars, 1-1 to 1-3 with all three, and
     * World 3 up to [last].
     */
    private fun worldThree(last: Int): Progress = Progress(
        Campaign.levels.filter { it.world < 3 || it.world == 3 && it.number <= last }.associate { level ->
            level.code to when {
                level.world == 1 && level.number <= 3 -> 3
                level.world == 1 && level.number <= 7 -> 2
                level.world == 3 && level.number <= 3 -> 2
                else -> 1
            }
        },
    )

    @Test
    fun `a locked level is passed from the next level to the one before it`() {
        val map = Campaign.map(worldOne)

        assertEquals(CampaignMap.Lock.PassFirst(level("1-7"), level("1-11")), map.lock(level("1-12")))
        assertEquals(level("1-7"), map.lock(level("1-12"))?.way)
        // One level left before it.
        assertEquals(CampaignMap.Lock.PassFirst(level("1-7"), level("1-7")), map.lock(level("1-8")))
        // The next level and a passed one are not locked.
        assertNull(map.lock(level("1-7")))
        assertNull(map.lock(level("1-3")))
    }

    @Test
    fun `a chest still ahead is passed from the next level to the level before it`() {
        val chest = Campaign.chests.first()
        assertEquals("1-10", chest.after.code)

        val ahead = Campaign.map(worldOne)
        assertEquals(CampaignMap.Lock.PassFirst(level("1-7"), level("1-10")), ahead.lock(ahead.chests.first()))

        val close = Campaign.map(Progress(Campaign.levels.take(9).associate { it.code to 1 }))
        assertEquals(CampaignMap.Lock.PassFirst(level("1-10"), level("1-10")), close.lock(close.chests.first()))

        // Ready or opened, it is not locked.
        val ready = Campaign.map(Progress(Campaign.levels.take(10).associate { it.code to 1 }))
        assertNull(ready.lock(ready.chests.first()))
        val opened = Campaign.map(Progress(Campaign.levels.take(10).associate { it.code to 1 }).open(chest, chest.choices.first()))
        assertNull(opened.lock(opened.chests.first()))
    }

    @Test
    fun `a locked world that waits for the boss before it leads to the next level`() {
        val map = Campaign.map(worldThree(last = 19))
        val sea = map.worlds[3]
        assertEquals(level("3-20"), sea.bossNeeded)
        assertEquals(level("3-20"), map.next)

        val lock = map.lock(sea)
        assertEquals(CampaignMap.Lock.WorldClosed(sea, level("3-20"), forStars = false), lock)
        assertFalse(lock!!.starsOnly)
        // A level or a chest in a locked world is locked by its world.
        assertEquals(lock, map.lock(level("4-1")))
        assertEquals(lock, map.lock(level("4-12")))
        assertEquals(lock, map.lock(map.chests.first { it.chest.after.world == 4 }))
    }

    @Test
    fun `a locked world that waits only for stars leads to the first passed level with stars left`() {
        val map = Campaign.map(worldThree(last = 20))
        val sea = map.worlds[3]
        assertNull(sea.bossNeeded)
        assertTrue(sea.starsNeeded > 0, "68 of 75 stars")
        assertEquals(68, map.totalStars)
        assertNull(map.next)

        val lock = map.lock(sea)
        assertEquals(CampaignMap.Lock.WorldClosed(sea, level("1-4"), forStars = true), lock)
        assertTrue(lock!!.starsOnly)
        assertEquals(level("1-4"), map.starsLeft)
    }

    @Test
    fun `a world behind another that needs stars leads to the first passed level with stars left`() {
        // World 2 needs 20 stars; World 3 waits for its boss too, and no level is open.
        val map = Campaign.map(Progress(Campaign.levels.filter { it.world == 1 }.associate { it.code to if (it.number == 1) 3 else 1 }))
        assertNull(map.next)

        assertEquals(CampaignMap.Lock.WorldClosed(map.worlds[2], level("1-2"), forStars = true), map.lock(map.worlds[2]))
        assertEquals(CampaignMap.Lock.WorldClosed(map.worlds[1], level("1-2"), forStars = true), map.lock(map.worlds[1]))
    }

    @Test
    fun `no level leads to a world when every passed level has its three stars`() {
        val first = Campaign.worlds[0]
        // A world that needs more stars than the levels before it give.
        val far = Campaign.worlds[1].copy(starsToOpen = first.maxStars + 1)
        val map = CampaignMap.of(listOf(first, far), Progress(first.levels.associate { it.code to 3 }))

        assertNull(map.starsLeft)
        assertEquals(CampaignMap.Lock.WorldClosed(map.worlds[1], null, forStars = true), map.lock(map.worlds[1]))
        assertNull(map.lock(map.worlds[1])?.way)
    }

    @Test
    fun `an open world has no lock`() {
        val map = Campaign.map(worldOne)
        assertNull(map.lock(map.worlds[0]))
    }
}
