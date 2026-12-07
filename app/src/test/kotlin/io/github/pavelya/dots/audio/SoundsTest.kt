package io.github.pavelya.dots.audio

import dots.campaign.Campaign
import io.github.pavelya.dots.ui.theme.GameTheme
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The app plays every sound file it ships, and ships every sound it plays. Paths are from the app module. */
class SoundsTest {
    private val assets = File("src/main/assets")

    private fun shipped(prefix: String): List<String> = assets.resolve("audio").listFiles().orEmpty()
        .filter { it.isFile && it.name.startsWith(prefix) }
        .map { "audio/${it.name}" }
        .sorted()

    @Test
    fun `every effect file is played, and every effect has its file`() {
        val themes = GameTheme.ALL.flatMap { it.sounds.values }.map { "audio/$it.ogg" }
        assertEquals(shipped("sfx_"), (Effect.entries.map { it.asset } + themes).sorted())
    }

    @Test
    fun `every music file is played, and every track has its file`() {
        assertEquals(shipped("music_"), Track.entries.map { it.asset }.sorted())
    }

    /**
     * A world the campaign's levels name with no track of its own fails here (new-world.md, "What a
     * world is made of"). `Track.ofWorld` still gives it the notebook's track, so a debug build plays
     * something while the world is being made.
     */
    @Test
    fun `each world in the campaign has a track no other world plays`() {
        val tracks = Campaign.levels.map { it.world }.distinct().associateWith(Track::ofWorld)
        for ((world, track) in tracks) {
            assertTrue("World $world plays $track", track != Track.MAP && track != Track.BOSS)
            val others = tracks.filter { (other, it) -> other != world && it == track }.keys
            assertTrue("World $world plays $track, as World ${others.joinToString()} does", others.isEmpty())
        }
    }

    @Test
    fun `a world with no track of its own has the notebook's`() {
        val after = Campaign.levels.maxOf { it.world } + 1
        assertEquals(Track.NOTEBOOK, Track.ofWorld(after))
    }

    @Test
    fun `only the result's and a new world's sounds lower the music`() {
        assertEquals(setOf(Effect.WIN, Effect.LOSE, Effect.DRAW, Effect.WORLD_OPEN), Effect.entries.filter { it.ducksMusic }.toSet())
    }
}
