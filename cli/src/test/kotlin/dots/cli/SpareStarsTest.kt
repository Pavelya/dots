package dots.cli

import dots.campaign.Campaign
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SpareStarsTest {
    @Test
    fun `bench spare covers the 40 levels whose stars count moves or dots to spare`() {
        assertEquals(40, SpareStars.levels.size)
        assertEquals(22, SpareStars.levels.count { it.mission.text.startsWith("capture") })
    }

    @Test
    fun `a row gives the star limits, the shortest pass and the first moves within each limit`() {
        val printed = java.io.ByteArrayOutputStream()
        val out = System.out
        System.setOut(java.io.PrintStream(printed))
        try {
            SpareStars.run(2, listOf(Campaign.level(2, 5)))
        } finally {
            System.setOut(out)
        }
        val row = printed.toString().lines().single { it.startsWith("| 2-5 ") }

        // 5 dots; two stars for at most 4 used, three for at most 3; b3 (a3) b2 (a2) b1 passes, and only b3 starts a pass.
        assertTrue(row.startsWith("| 2-5 | Fence Line | rescue c3 | 5 | 4 | 3 | 3 | 1 | 1 | 1 |"), row)
    }
}
