package io.github.pavelya.dots.ui.screen

import dots.campaign.LevelRecord
import dots.engine.Action
import dots.engine.Booster
import dots.engine.Player
import dots.engine.Pos
import io.github.pavelya.dots.ui.theme.GameTheme

/**
 * One thing a person does on the game screen, or the recorder does between them. [StoreVideoTest]
 * plays a shot's steps in order, a frame at a time.
 */
sealed interface Step {
    /** Frames for [millis] ms, with nothing touched. */
    data class Hold(val millis: Long) : Step

    /** Names the next frame, so the edit can start a caption there ("move 16"). */
    data class Cue(val name: String) : Step

    /** The video starts [leadMillis] ms before this point: the frames before that are dropped. */
    data class Roll(val leadMillis: Long) : Step

    /** A finger slides a dot in from a point near [pos] and lifts on it: a dot placed by drag. */
    data class Drag(val pos: Pos) : Step

    /** A tap on [booster]'s button, once it can be used. */
    data class Tap(val booster: Booster) : Step

    /** A finger drags the booster's aim from a point near [pos] to it, and lifts. */
    data class Aim(val pos: Pos) : Step

    /** A tap on the booster note's button that says [label]. */
    data class Confirm(val label: String) : Step

    /** Frames until the screen shows the engine's position after [moves] moves; the computer's answers play out meanwhile. */
    data class Answer(val moves: Int) : Step
}

/**
 * A shot of the store video: [game], a real game stored as a [LevelRecord] line; the screen opens on
 * it after [opensAfter] moves, in [theme], light or [dark]; then it plays [steps]. Its frames go to
 * `app/build/store-video/<name>/`.
 */
data class Shot(
    val name: String,
    val game: String,
    val opensAfter: Int,
    val theme: GameTheme,
    val dark: Boolean,
    val steps: List<Step>,
) {
    override fun toString(): String = name
}

/** The store video's shots, and how a shot's steps are made from its game. */
object StoreVideoShots {
    /** Each of [record]'s moves with the side that made it: a boss's turn of two is two moves by one side. */
    fun sides(record: LevelRecord): List<Pair<Player, Action>> {
        var state = record.level.newGame()
        return record.actions.map { action -> (state.toMove to action).also { state = state.apply(action).state } }
    }

    /**
     * A shot that plays [game]'s moves after [opensAfter] as a person would, until [until] moves have
     * been played, then holds the last picture for [end] ms. Each of the player's moves is a drag, or a
     * booster used through its button, its aim and its note; the computer's moves are its recorded
     * answers. After each turn the shot holds a beat to let it be seen: longer after a capture. The video
     * starts [lead] ms before move [shownFrom].
     */
    private fun shot(
        name: String,
        game: String,
        opensAfter: Int,
        until: Int,
        theme: GameTheme,
        dark: Boolean = false,
        shownFrom: Int = opensAfter + 1,
        lead: Long = 500,
        end: Long = 1_500,
    ): Shot {
        val record = LevelRecord.parse(game)
        val sides = sides(record)
        var replay = record.level.newGame()
        val captured = record.actions.map { action -> replay.apply(action).also { replay = it.state }.captures.sumOf { it.points } }
        require(sides[opensAfter].first == Player.RED) { "$name: the screen opens on the player's turn" }
        val steps = mutableListOf<Step>(Step.Hold(700))
        var next = opensAfter
        while (next < until) {
            val (by, action) = sides[next]
            require(by == Player.RED) { "$name: move ${next + 1} is the player's" }
            steps += Step.Cue("move ${next + 1}")
            if (next + 1 == shownFrom) steps += Step.Roll(lead)
            steps += moves(action)
            next++
            // The computer's answers, then a moment to see them.
            var answered = next
            while (answered < sides.size && sides[answered].first != Player.RED) answered++
            steps += Step.Answer(answered)
            steps += Step.Hold(
                when {
                    action is Action.Bomb || action is Action.Hint -> 1_400L
                    action is Action.Wall -> 1_000L
                    action == Action.Undo -> 1_200L
                    action !is Action.Place -> 500L
                    (next until answered).any { captured[it] > 0 } -> 1_400L
                    answered > next -> 500L
                    captured[next - 1] > 0 -> 1_800L
                    else -> 200L
                },
            )
            next = answered
        }
        steps += Step.Hold(end)
        return Shot(name, game, opensAfter, theme, dark, steps)
    }

    /** The steps that make the player's [action] on the screen. */
    private fun moves(action: Action): List<Step> = when (action) {
        is Action.Place -> listOf(Step.Drag(action.pos))
        is Action.Bomb -> listOf(Step.Tap(Booster.BOMB), Step.Hold(600), Step.Aim(action.pos), Step.Hold(500), Step.Confirm("Bomb it"))
        is Action.Wall -> listOf(Step.Tap(Booster.WALL), Step.Hold(600), Step.Aim(action.pos), Step.Hold(500), Step.Confirm("Block it"))
        // The screen circles the record's hint (StoreVideoTest hands it to the view model).
        is Action.Hint -> listOf(Step.Tap(Booster.HINT), Step.Hold(800), Step.Confirm("Show me"))
        Action.DoubleDot -> listOf(Step.Tap(Booster.DOUBLE_DOT), Step.Hold(800), Step.Confirm("Use it"))
        // After Undo the computer plays its recorded moves on from where the record goes on.
        Action.Undo -> listOf(Step.Tap(Booster.UNDO), Step.Hold(1_000), Step.Confirm("Take back"))
        else -> error("no shot plays $action")
    }

    /**
     * The store video's shots, in the order of the shot list (docs/store/README.md, "The shot list").
     * Each game is a `cli bench` stand-in (`Random(3000 + seed)`) against the level's computer
     * (`level.computer(Random(4000 + seed))`); in the booster games both chose every move except the
     * booster and the move that uses it.
     */
    val ALL: List<Shot> = listOf(
        // Real play, then the player's f2 closes a ring round seven dots.
        shot(
            "1-opening",
            "level/2 2-18 | i3 h4 k5 j3 j6 h5 j2 k3 k6 k2 k4 k1 h3 j1 e2 i2 h6 i1 g5 g4 f4 g3 h2 f3 g2 h1 l5 l4 f2 l3 c4 d5 e5 c3 c5 b4 b3 d2",
            opensAfter = 18, until = 30, theme = GameTheme.NOTEBOOK, end = 900,
        ),
        // The Kraken's turns of two, then the Bomb aimed at j4 (move 16) and play on.
        shot(
            "2-kraken-bomb",
            "level/2 4-20 | h5 g10 h4 f9 g5 i6 i3 h6 f5 e4 e5 j3 d3 k4 b4 bomb:j4 i4 d6 j5 g4 f4 h3 g3 e3 h2 f3 g2 i2 e2 h1 g1 f2 f1 j6 c3 e1 i1 j3 j2",
            opensAfter = 6, until = 19, theme = GameTheme.NEON_ARCADE, dark = true, end = 600,
        ),
        // Two turns, then Hint circles d2, and the dot there captures twelve.
        shot(
            "3-hint",
            "level/2 4-18 | f4 i5 j6 k6 i6 l6 l5 j7 m6 i7 h6 i4 j3 h5 g5 i3 e3 g4 i2 h3 f3 j2 k3 h2 i1 g2 h1 f2 e1 e2 g1 c4 f1 d3 hint:d2 d2 c3 d1 c2 b3 c5 d6",
            opensAfter = 30, until = 37, theme = GameTheme.NOTEBOOK, shownFrom = 33,
        ),
        // The first shot's capture of seven in the two other looks.
        shot(
            "4-looks-star-chart",
            "level/2 2-18 | i3 h4 k5 j3 j6 h5 j2 k3 k6 k2 k4 k1 h3 j1 e2 i2 h6 i1 g5 g4 f4 g3 h2 f3 g2 h1 l5 l4 f2 l3",
            opensAfter = 28, until = 30, theme = GameTheme.STAR_CHART, lead = 500, end = 300,
        ),
        shot(
            "5-looks-neon-arcade",
            "level/2 2-18 | i3 h4 k5 j3 j6 h5 j2 k3 k6 k2 k4 k1 h3 j1 e2 i2 h6 i1 g5 g4 f4 g3 h2 f3 g2 h1 l5 l4 f2 l3",
            opensAfter = 28, until = 30, theme = GameTheme.NEON_ARCADE, dark = true, lead = 500, end = 300,
        ),
        // A turn, then Double dot: g2 and h2 in one turn close a ring round eight, and the computer answers.
        shot(
            "6-double-dot",
            "level/2 4-12 | e3 f4 c5 f5 d6 e6 f6 g4 g5 g3 f3 h4 i4 h3 j3 i3 e7 g6 h5 f7 h6 i5 i6 k6 g7 f8 g8 e9 i2 f10 double-dot g2 h2 f9 c11 e8 h7 j6 j7",
            opensAfter = 26, until = 34, theme = GameTheme.STAR_CHART, shownFrom = 29, lead = 350, end = 1_000,
        ),
        // The Mole threatens a ring at i6; Wall blocks it, and the player plays on and captures one.
        shot(
            "7-wall",
            "level/2 2-20 | j2 i3 i4 k2 l3 i2 j1 h3 k1 h2 h4 l2 j5 i5 h5 wall:i6 k5 l4 j6 h6 k6 l5 m4",
            opensAfter = 13, until = 19, theme = GameTheme.NOTEBOOK, shownFrom = 16, lead = 1_000, end = 1_000,
        ),
        // e4 lets the Mole capture seven at h5; Undo takes it back and the player takes h5 first.
        shot(
            "8-undo",
            "level/2 2-20 | l4 k5 j5 l5 k6 l6 i5 i4 j6 k7 l7 l9 l8 m10 m6 k12 j11 j12 l12 l13 j10 k9 m12 k8 k13 j9 m11 j7 i6 i8 j8 i7 h7 h6 g6 e4 h5 undo h5 g8 f9 i9 d9 i10",
            opensAfter = 30, until = 40, theme = GameTheme.NOTEBOOK, shownFrom = 34, lead = 250, end = 800,
        ),
        // f5 captures the marked dot: "You won!" and three stars.
        shot(
            "9-won",
            "level/2 1-10 | e5 g2 g3 e3 f5",
            opensAfter = 2, until = 5, theme = GameTheme.NOTEBOOK, shownFrom = 5, lead = 750, end = 3_500,
        ),
    )
}
