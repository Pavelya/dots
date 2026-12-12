package dots.campaign

import dots.engine.Booster

/**
 * The player's campaign progress, everything that is saved and backed up:
 *
 * - [stars]: the most stars earned on each passed level, by level code (`1-3`). A level that is not
 *   in it has not been passed. Stars only ever grow.
 * - [boosters]: the boosters the player owns, from chests, on top of what each level gives
 *   (decision 0027). A level game takes the ones its level allows ([owned]).
 * - [chests]: the chests opened, by the code of the level each one follows.
 * - [cosmetics]: the cosmetics chests gave, by [Cosmetic.id] (C-05). Never purchases: those come
 *   from Google Play (C-02). A cosmetic is earned by chest or by stars ([earned]).
 * - [spent]: each level's own boosters used so far, by level code and kind. A level hands out its
 *   own boosters once: one used is gone for every later attempt at that level (decision 0040).
 */
data class Progress(
    val stars: Map<String, Int> = emptyMap(),
    val boosters: Map<Booster, Int> = emptyMap(),
    val chests: Set<String> = emptySet(),
    val cosmetics: Set<String> = emptySet(),
    val spent: Map<String, Map<Booster, Int>> = emptyMap(),
) {
    init {
        require(stars.values.all { it in 1..Stars.MAX }) { "a passed level has 1 to ${Stars.MAX} stars" }
        require(boosters.values.all { it >= 1 }) { "an owned booster is kept with a count of 1 or more" }
        require(spent.values.all { kinds -> kinds.isNotEmpty() && kinds.values.all { it >= 1 } }) {
            "a level's spent boosters are kept with a count of 1 or more"
        }
    }

    /** All stars earned. */
    val total: Int get() = stars.values.sum()

    /** The player's title, from [total]. */
    val title: Title get() = Title.of(total)

    /**
     * The cosmetics earned by playing: those [total] stars reach, and those a chest gave. A name
     * in [cosmetics] that is no [Cosmetic] is left out.
     */
    val earned: Set<Cosmetic> get() = Cosmetic.earnedAt(total) + cosmetics.mapNotNull(Cosmetic::of)

    /** True once [cosmetic] is earned by stars or from a chest. */
    fun hasEarned(cosmetic: Cosmetic): Boolean = total >= cosmetic.stars || cosmetic.id in cosmetics

    fun stars(level: Level): Int = stars[level.code] ?: 0

    fun isPassed(level: Level): Boolean = level.code in stars

    /** This progress after [level] was passed with [earned] stars; a replay keeps the best. */
    fun record(level: Level, earned: Int): Progress =
        if (earned <= stars(level)) this else copy(stars = stars + (level.code to earned))

    /** The owned boosters a game of [level] takes: those of the kinds the level allows. */
    fun owned(level: Level): Map<Booster, Int> = boosters.filterKeys { it in level.boosters }

    /** The owned boosters a game of [level] leaves out, as the level does not allow their kinds: they wait for a later level. */
    fun waiting(level: Level): Map<Booster, Int> = boosters.filterKeys { it !in level.boosters }

    /**
     * The level's own boosters used so far on [level], by kind, at most what the level allows: a
     * new game of the level starts without them (decision 0040).
     */
    fun spent(level: Level): Map<Booster, Int> = spent[level.code].orEmpty()
        .mapValues { (booster, count) -> minOf(count, level.boosters[booster] ?: 0) }
        .filterValues { it > 0 }

    /**
     * The boosters a new game of [level] has, by kind: the level's own left after earlier attempts
     * ([spent]) plus the player's own of the kinds it allows ([owned]). Every kind the level allows
     * is there, with 0 when none is left. The Level card, Boosters and the tool bar show these.
     */
    fun boostersFor(level: Level): Map<Booster, Int> {
        val own = level.boostersLeft(spent(level))
        val owned = owned(level)
        return (own.keys + owned.keys).associateWith { (own[it] ?: 0) + (owned[it] ?: 0) }
    }

    /**
     * A new game of [level], before its first move: the level's own boosters left after earlier
     * attempts and the player's own of the kinds it allows (decision 0027). [gift] and [ad] add
     * boosters for this one game: the free Hint after three failures, and a rewarded ad's booster
     * (decision 0030). Every way into a level starts its game here.
     */
    fun game(level: Level, gift: Map<Booster, Int> = emptyMap(), ad: Booster? = null): LevelRecord =
        LevelRecord(level, emptyList(), gift.filterValues { it > 0 }, owned(level), ad, spent = spent(level))

    /**
     * This progress with [used] of [level]'s own boosters spent, by kind; a negative count gives
     * some back (an undo took back their turn). A level's count stays between 0 and what it allows.
     */
    fun spendOn(level: Level, used: Map<Booster, Int>): Progress {
        if (used.values.all { it == 0 }) return this
        val before = spent[level.code].orEmpty()
        val after = (before.keys + used.keys).associateWith {
            ((before[it] ?: 0) + (used[it] ?: 0)).coerceIn(0, level.boosters[it] ?: 0)
        }.filterValues { it > 0 }
        return copy(spent = if (after.isEmpty()) spent - level.code else spent + (level.code to after))
    }

    /** True once [chest] has been opened. */
    fun isOpened(chest: Chest): Boolean = chest.after.code in chests

    /** True when [chest] can be opened: the level before it is passed, and it is not opened yet. */
    fun isReady(chest: Chest): Boolean = isPassed(chest.after) && !isOpened(chest)

    /**
     * This progress after [chest] was opened and [reward], one of its choices, kept. A chest opens
     * once: opening it again changes nothing.
     */
    fun open(chest: Chest, reward: Reward): Progress = open(chest, listOf(reward))

    /**
     * This progress after [chest] was opened and every one of [rewards] kept: one choice, or both
     * of a chest of two when a rewarded ad keeps both (decision 0030). A chest opens once: opening
     * it again changes nothing.
     */
    fun open(chest: Chest, rewards: List<Reward>): Progress {
        require(rewards.isNotEmpty()) { "a chest keeps at least one reward" }
        for (reward in rewards) require(reward in chest.choices) { "$reward is not in the chest after ${chest.after.code}" }
        if (isOpened(chest)) return this
        val kept = rewards.distinct().fold(boosters) { owned, reward -> owned + (reward.booster to (owned[reward.booster] ?: 0) + reward.count) }
        return copy(boosters = kept, chests = chests + chest.after.code)
    }

    /**
     * This progress with [used] taken from the owned boosters; a negative count gives some back
     * (an undo). A count never goes below 0.
     */
    fun spend(used: Map<Booster, Int>): Progress {
        if (used.values.all { it == 0 }) return this
        val left = (boosters.keys + used.keys).associateWith { ((boosters[it] ?: 0) - (used[it] ?: 0)).coerceAtLeast(0) }
        return copy(boosters = left.filterValues { it > 0 })
    }

    /** The [stars] as one line for storage, read back by [parse]: `1-1:3 1-2:2`, in level order. */
    val text: String
        get() = stars.entries
            .sortedWith(compareBy({ order(it.key)?.first }, { order(it.key)?.second }))
            .joinToString(" ") { "${it.key}:${it.value}" }

    /** The owned [boosters] as one line: `wall:2 bomb:1`. */
    val boostersText: String get() = boosterText(boosters)

    /** The opened [chests] as one line: `1-10 2-5`, in level order. */
    val chestsText: String
        get() = chests.sortedWith(compareBy({ order(it)?.first }, { order(it)?.second })).joinToString(" ")

    /** The [cosmetics] chests gave as one line, sorted. */
    val cosmeticsText: String get() = cosmetics.sorted().joinToString(" ")

    /** The levels' [spent] boosters as one line, in level order: `1-7:wall:1 1-7:undo:1 2-3:bomb:2`. */
    val spentText: String
        get() = spent.entries
            .sortedWith(compareBy({ order(it.key)?.first }, { order(it.key)?.second }))
            .flatMap { (code, kinds) -> kinds.entries.sortedBy { it.key }.map { "$code:${it.key.text}:${it.value}" } }
            .joinToString(" ")

    companion object {
        val NONE = Progress()

        /**
         * Reads the lines written by [text], [boostersText], [chestsText], [cosmeticsText] and
         * [spentText]. An entry that cannot be read is left out, so damaged storage costs the player
         * that one entry, not the whole campaign. A line saved before its part existed is empty.
         */
        fun parse(stars: String, boosters: String = "", chests: String = "", cosmetics: String = "", spent: String = ""): Progress = Progress(
            stars = entries(stars).mapNotNull { entry ->
                val code = entry.substringBefore(':', "")
                val count = entry.substringAfter(':', "").toIntOrNull()
                if (order(code) != null && count != null && count in 1..Stars.MAX) code to count else null
            }.toMap(),
            boosters = parseBoosters(boosters),
            chests = entries(chests).filter { order(it) != null }.toSet(),
            cosmetics = entries(cosmetics).filter { COSMETIC.matches(it) }.toSet(),
            spent = parseSpent(spent),
        )

        /** Reads [spentText]; an entry that cannot be read, or a count below 1, is left out. */
        private fun parseSpent(text: String): Map<String, Map<Booster, Int>> = entries(text).mapNotNull { entry ->
            val parts = entry.split(':')
            if (parts.size != 3 || order(parts[0]) == null) return@mapNotNull null
            val booster = Booster.entries.firstOrNull { it.text == parts[1] }
            val count = parts[2].toIntOrNull()
            if (booster != null && count != null && count >= 1) Triple(parts[0], booster, count) else null
        }.groupBy({ it.first }, { it.second to it.third }).mapValues { (_, kinds) -> kinds.toMap() }

        /** Boosters by kind as one line, `wall:2 bomb:1`, read back by [parseBoosters]. */
        fun boosterText(boosters: Map<Booster, Int>): String =
            boosters.entries.filter { it.value > 0 }.sortedBy { it.key }.joinToString(" ") { "${it.key.text}:${it.value}" }

        /** Reads [boosterText]; an entry that cannot be read, or a count below 1, is left out. */
        fun parseBoosters(text: String): Map<Booster, Int> = entries(text).mapNotNull { entry ->
            val booster = Booster.entries.firstOrNull { it.text == entry.substringBefore(':', "") }
            val count = entry.substringAfter(':', "").toIntOrNull()
            if (booster != null && count != null && count >= 1) booster to count else null
        }.toMap()

        private val COSMETIC = Regex("[a-z0-9][a-z0-9-]*")

        private fun entries(text: String): List<String> = text.split(' ').filter { it.isNotEmpty() }

        /** World and number of a level [code], or null if it is not one. */
        private fun order(code: String): Pair<Int, Int>? {
            val parts = code.split('-')
            if (parts.size != 2) return null
            val world = parts[0].toIntOrNull() ?: return null
            val number = parts[1].toIntOrNull() ?: return null
            return world to number
        }
    }
}

/** Where a level stands for the player. */
enum class LevelState {
    /** Not playable yet: the level before it is not passed, or its world is not open. */
    LOCKED,

    /** Playable and not yet passed. */
    OPEN,

    /** Passed, with 1 to 3 stars; it can be replayed for more. */
    PASSED,
}

/** A level on the map: where it stands and the stars earned on it. */
data class LevelStop(val level: Level, val state: LevelState, val stars: Int) {
    /** A boss level: it bends a rule in the computer's favour. */
    val isBoss: Boolean get() = level.rule != null
}

/**
 * A world on the map. [starsNeeded] is how many more stars it needs before it opens (0 when the
 * stars are there); [bossNeeded] is the previous world's boss, while it is not passed.
 */
data class WorldStop(
    val world: World,
    val isOpen: Boolean,
    val stars: Int,
    val starsNeeded: Int,
    val bossNeeded: Level?,
    val levels: List<LevelStop>,
)

/** Where a chest on the path stands for the player. */
enum class ChestState {
    /** The level before it is not passed yet. */
    LOCKED,

    /** The level before it is passed: the player can open it. */
    READY,

    /** Opened, its reward kept. */
    OPENED,
}

/** A chest on the map and where it stands. */
data class ChestStop(val chest: Chest, val state: ChestState)

/**
 * What the world map shows for a player's [Progress]: each world open or locked, each level
 * locked, open or passed, the [chests] on the path, the player's [title], and the [next] level to
 * play.
 *
 * World 1 is always open; a later world opens when the previous world's last level is passed and
 * the player has its [World.starsToOpen] stars (decision 0022). In an open world, the first level
 * is open, and each other level opens when the one before it is passed.
 */
class CampaignMap(val worlds: List<WorldStop>, val totalStars: Int, val chests: List<ChestStop> = emptyList()) {
    /** The player's title, from [totalStars]. */
    val title: Title get() = Title.of(totalStars)

    /** The chest on the path right after [level], if there is one. */
    fun chestAfter(level: Level): ChestStop? = chests.firstOrNull { it.chest.after.code == level.code }

    /**
     * The level to play next: the first open level. Null when every level is passed, or when the
     * next world still needs stars; then the player replays levels for more.
     */
    val next: Level? get() = worlds.firstNotNullOfOrNull { world -> world.levels.firstOrNull { it.state == LevelState.OPEN }?.level }

    /** The stop of [level]. */
    fun stop(level: Level): LevelStop = worlds[level.world - 1].levels[level.number - 1]

    /**
     * The first passed level, in campaign order, with stars left to win. Null when every passed
     * level has all its stars.
     */
    val starsLeft: Level? get() = worlds.firstNotNullOfOrNull { world ->
        world.levels.firstOrNull { it.state == LevelState.PASSED && it.stars < Stars.MAX }?.level
    }

    /**
     * Why [level] is locked, and the way there (docs/design/game-screens.md, "Lock notes"). Null
     * when the level is not locked. A level in a locked world is locked by its world.
     */
    fun lock(level: Level): Lock? {
        if (stop(level).state != LevelState.LOCKED) return null
        val world = worlds[level.world - 1]
        return if (world.isOpen) passFirst(world, world.levels[level.number - 2].level) else lock(world)
    }

    /**
     * Why a chest still ahead is locked, and the way there. Null once it is ready or opened. A
     * chest in a locked world is locked by its world.
     */
    fun lock(chest: ChestStop): Lock? {
        if (chest.state != ChestState.LOCKED) return null
        val world = worlds[chest.chest.after.world - 1]
        return if (world.isOpen) passFirst(world, chest.chest.after) else lock(world)
    }

    /**
     * Why [world] is locked, and the way there. Null when it is open. While the boss before it is
     * not passed, the way is the [next] level; once it waits only for stars, or when no level is
     * open, it is the first level with stars left to win ([starsLeft]). Null when no level of the
     * campaign leads there.
     */
    fun lock(world: WorldStop): Lock.WorldClosed? {
        if (world.isOpen) return null
        val next = next?.takeIf { world.bossNeeded != null }
        return if (next != null) Lock.WorldClosed(world, next, forStars = false) else Lock.WorldClosed(world, starsLeft, forStars = true)
    }

    /** In an open [world]: pass its next level, the first one open, up to [last]. */
    private fun passFirst(world: WorldStop, last: Level): Lock.PassFirst =
        Lock.PassFirst(world.levels.first { it.state == LevelState.OPEN }.level, last)

    /** Why something on the map is locked, and the level that leads there. */
    sealed interface Lock {
        /** The level to play to get closer to the lock; null when no level of the campaign leads there. */
        val way: Level?

        /**
         * A level or a chest in an open world: pass the levels from [way], the next one, to [last],
         * the last before the lock. They are the same level when only one is left.
         */
        data class PassFirst(override val way: Level, val last: Level) : Lock

        /**
         * A locked [world], or a level or a chest in it. [forStars]: the [way] is a passed level to
         * replay for stars, not the next level.
         */
        data class WorldClosed(val world: WorldStop, override val way: Level?, val forStars: Boolean) : Lock {
            /** True when the world waits only for stars: the boss before it is passed. */
            val starsOnly: Boolean get() = world.bossNeeded == null
        }
    }

    /**
     * What this map opens that [before] kept locked: the worlds that opened and the levels that
     * became playable, in campaign order. Result shows them after a level is passed.
     */
    fun openedSince(before: CampaignMap): Opened {
        val worlds = this.worlds.filter { it.isOpen && before.worlds.getOrNull(it.world.number - 1)?.isOpen == false }
        val levels = this.worlds.flatMap { it.levels }
            .filter { it.state == LevelState.OPEN && before.stop(it.level).state == LevelState.LOCKED }
        return Opened(worlds.map { it.world }, levels.map { it.level })
    }

    /** Worlds and levels a pass has just opened (see [openedSince]). */
    data class Opened(val worlds: List<World>, val levels: List<Level>) {
        val isEmpty: Boolean get() = worlds.isEmpty() && levels.isEmpty()

        companion object {
            val NOTHING = Opened(emptyList(), emptyList())
        }
    }

    companion object {
        fun of(worlds: List<World>, progress: Progress, chests: List<Chest> = emptyList()): CampaignMap {
            val total = progress.total
            var previous: World? = null
            val stops = worlds.map { world ->
                val boss = previous?.levels?.last()?.takeUnless(progress::isPassed)
                val starsNeeded = (world.starsToOpen - total).coerceAtLeast(0)
                val open = previous == null || (boss == null && starsNeeded == 0)
                var before = open
                val levels = world.levels.map { level ->
                    val stars = progress.stars(level)
                    val state = when {
                        stars > 0 && open -> LevelState.PASSED
                        before -> LevelState.OPEN
                        else -> LevelState.LOCKED
                    }
                    before = state == LevelState.PASSED
                    LevelStop(level, state, if (state == LevelState.PASSED) stars else 0)
                }
                previous = world
                WorldStop(world, open, levels.sumOf { it.stars }, starsNeeded, boss, levels)
            }
            val chestStops = chests.map { chest ->
                val state = when {
                    progress.isOpened(chest) -> ChestState.OPENED
                    progress.isPassed(chest.after) -> ChestState.READY
                    else -> ChestState.LOCKED
                }
                ChestStop(chest, state)
            }
            return CampaignMap(stops, total, chestStops)
        }
    }
}
