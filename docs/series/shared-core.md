# A shared core for paper games

Pinfold is the first game of a series of paper games. This page defines the series' shared core:
what the core handles for every game, what each game brings, the test that says whether a game can
be built on the core, and how Pinfold's repository becomes the series' repository in small moves.
It moves no code. The move it describes goes ahead after Pinfold's launch (R-07), as the owner
decided (X-20 to X-27, decisions 0049 to 0056).

Three pages make up the write-up:

- **This page:** the shared parts, the places for additions, the look, the split in depth, the
  repository, releases, the move, the decisions, the risks and the work.
- [`games.md`](games.md): every game on the list sorted into a kind, the fit test, and every
  game's answer.
- [`inventory.md`](inventory.md): every part of Pinfold sorted into core, kit or Pinfold only, and
  every decision record. [`check_inventory.sh`](check_inventory.sh) shows nothing is missing.

How a new game is made on the core, from picking the paper game to its launch, is the playbook
[`new-game.md`](new-game.md). Every new game starts in this repository
([decision 0062](decisions/0062-series-new-games-start-here.md)).

The series' decision records are in [`decisions/`](decisions/) (see [Series decisions](#series-decisions)).

**Checked against** Pinfold at commit
[`4f49af9`](https://github.com/Pavelya/dots/commit/4f49af9ab8331d8fc41d1fa7117b3902716e35da)
(2026-12-07, D-52) and Gnome-Grove at commit
[`5404a2d`](https://github.com/Pavelya/Gnome-Grove/commit/5404a2db42b68052fd601cea36e9e62a37fda0d7)
(2026-12-07, SS-G-14). Anything merged after them is not in it.

**Words used here.** A *side* is one of the two players, or the only one in a puzzle. A *move* is
one action of a side: a mark placed, a line drawn, a booster used, a guess. A *view* is what one
side sees of the game. *Core* means every kind of game in scope needs it; *kit* means some kinds
use it, with settings; *Pinfold only* means the rules of Dots and Pinfold's own look.

## In short

- **The core treats a game's rules as a closed box.** It never reads a board, a mark or a line. It
  asks the game whose turn it is, which moves are legal, what a move does, what each side sees,
  and how the game ended. That is what lets one core serve Dots, Sim, Battleship and Sudoku without
  knowing what any of them draws.
- **Seven kinds of paper game fit,** and three don't (party games, games for three or more, and
  pages that aren't games). Of the 65 games on the list, 24 are go, 25 are go by adding and 16 are
  no-go ([`games.md`](games.md)).
- **Six things must be in the shared parts before a second game ships,** because they can't be
  added beside them later: one side or two; both sides choosing in secret at the same time; a view
  per side; a turn of several moves; a match of several rounds; chance only from the game's seed.
  Pinfold's code has two of them today: the turn of several moves, and chance from the seed.
- **Between 56% and 74% of Pinfold's code is core or kit** by lines: the screens' frame, the
  campaign, the daily puzzle, the money, sound, motion and the stores. Dots itself (its rules,
  computer, solver, board drawing) is the rest. The range is there because five big files hold
  both ([`inventory.md`](inventory.md), "The code in numbers").
- **Twenty-one moves**, each one card and one pull request, take Pinfold from one app to a core
  and a game folder, then bring Sixth Stone in. Pinfold builds, passes and can be released after
  each.
- **The repository keeps its name `dots`,** so the privacy policy's address, which shipped apps,
  Play Console and AdMob use, never changes. **Every new app** needs a closed test of 12 testers
  for 14 days, planned from its first card.

## The kinds of game

[`games.md`](games.md) reads every game's rules and sorts them into kinds. The scope is
[decision 0049](decisions/0049-series-kinds-of-paper-game.md):

| Kind | Example | Scope |
| --- | --- | --- |
| 1. Marks on a board | Dots, Gomoku, Connect Four | In |
| 2. Lines between points | Sim, Dots and boxes | In |
| 3. Taking away | Chomp, Hackenbush | In |
| 4. A piece moving across the paper | Racetrack, Paper soccer | In |
| 5. Hidden information and secret choices | Battleship, Tennis | In |
| 6. Words | Hangman, Jotto | In, English only |
| 7. Solo puzzles | Sudoku, KenKen | In |
| 8. More than two people | Patterns II, Labyrinth | Out, with a hedge in the engine |
| 9. Party, drawing and dice games | Consequences, MASH, Beetle | Out |

Two kinds cost the shared parts something now and would be no-go for good if left out of them:
kind 5 (a view per side, secret choices at the same time) and kind 7 (one side). Kind 8 is the
reverse: it is cheap to leave out now and costly to let in later, because every screen and the
look's two inks assume two sides.

## The shared parts

The shared parts are what every game uses and no game may change once a second game ships (its
production launch, decision 0050). They
hold what every kind in scope needs, and nothing a kind brings for itself.

| Shared part | What it holds | Why this shape |
| --- | --- | --- |
| **Sides** | One side or two. Which side the person holds, which the computer or a second person | Solo puzzles have one; nothing in scope has three |
| **The turn** | Who acts now: one side, or both at once in secret, or nobody (over). A side may act several times in a row | Secret choices (Tennis, Battleship's setup) can't be added beside a turn that names one side. Several moves in a row cover Connect6, Virus War, Paper soccer, Pinfold's two-dot turns and Sim's Twin Spin |
| **A move** | Whatever the game says, with a one-word text form. A booster used is a move that names its booster | Each kind's moves differ; the core only stores, sends and replays them |
| **The game state and the views** | The state is the game's own, never read by the core. A view is what one side sees. The screen draws the player's view, and the computer chooses from its own view | Hidden boards, secret words and Sim's fog. A computer that reads the whole state could cheat at Battleship |
| **The result** | For each side: win, loss or draw, and a score when the game has one. For a puzzle: solved or not | Stats, the result note, the log and analytics read it for every game |
| **The game record** | The game's name and version, its setup, its seed and every move, as one line of text. It replays to exactly the same position | Saved games, the game log, `log-check`, online play later. Chance comes only from the seed, so a game with chance replays too |
| **A match** | One game, or a best of three; who starts each round; what a draw does | Sixth Stone's bosses and two players play best of three. Pinfold plays one game |
| **The opponent** | Given its view and a clock (a time limit, and "stop now"), it returns a move. Run off the main thread, with a shown thinking time | Fits a search (Pinfold), an exact solver (Sixth Stone) and a guesser (Battleship), which sees only what it was told |
| **The level format** | A text file of `key: value` lines and blocks. The core reads world, level, name, the computer's strength step, boosters, stars, the boss's rule, rounds, who starts, the assist setting and the note. The game reads every other key and rejects any it doesn't know | Pinfold's 75 level files read unchanged. Sixth Stone's level fields become its keys |
| **A level's end** | Passed or failed, 0 to 3 stars, boosters used | The map, chests, titles, cosmetics and Progress need only this. How a mission is judged and stars counted is the game's |
| **The board view's frame** | The game screen around the board: the top row, the opponent's place, one board area, the tally, the tool bar and the notes. The game fills the board area: it draws its view there and turns touches into moves | One area holds any board, two boards side by side, or a 3D stack. Only the parts around it are shared |
| **The look object** | Everything a game looks like, read by every core screen ([The game's look](#the-games-look)) | No core screen may assume Notebook |
| **The saved data** | The progress store, a saved game for each mode, the game log line, settings | Backup rules and the damaged-file recovery apply to every game |

### A sketch in Kotlin

Not code to copy: a way to check that the shapes hold together. `S` is the game's state, `M` its
move and `V` a side's view.

```kotlin
@JvmInline value class Side(val index: Int)          // 0, or 0 and 1

sealed interface Turn {
    data class One(val side: Side) : Turn            // the same side again for a turn of several moves
    data object Both : Turn                          // each side chooses in secret; then resolve()
    data object Over : Turn
}

interface Rules<S, M, V> {
    val name: String                                 // "dots/1", "sim/1": the record's first word
    fun sides(setup: Setup): Int                     // 1 or 2
    fun start(setup: Setup, seed: Long): S
    fun turn(state: S): Turn
    fun isLegal(state: S, side: Side, move: M): Boolean
    fun apply(state: S, side: Side, move: M): S
    fun resolve(state: S, moves: Map<Side, M>): S    // a Both turn: both choices at once
    fun view(state: S, side: Side): V                // V = S when nothing is hidden
    fun result(state: S): Result?                    // null while the game goes on
    fun boosterOf(move: M): BoosterId?               // null for a plain move
    fun unusable(state: S, side: Side, booster: BoosterId): Reason?
    fun text(move: M): String
    fun parse(text: String): M?
}

interface Opponent<V, M> {
    fun choose(view: V, side: Side, clock: Clock): M // clock: the time limit and "stop now"
}
```

A level, a daily puzzle and a free game each make a `Setup`. After each move, a game's board gets
the player's view and the move that made it, and plays its own motion.

### What must be in the shared parts now

Each of these is cheap to build in while Pinfold is reshaped, and a change to a shared part if it
comes later, which means no-go for every game that needs it.

| Must hold | Kinds that need it | Pinfold's code today |
| --- | --- | --- |
| One side or two | 7 | Two: `Player` is `RED` or `BLUE`, and the screens draw two tallies |
| Both sides choosing in secret at once | 5 (Tennis, Spellbinder, Battleship's setup) | One side to move (`GameState.toMove`) |
| A view per side; the computer chooses from its view | 5, 6, and Sixth Stone's fog | The computer and the screen read the whole `GameState` |
| Several moves in a row by one side | 1, 2, 4 | Yes: two-dot turns (`dotsThisTurn`, `extraDotToCome`) |
| A match of several rounds | Sixth Stone's bosses and two players | One game per level |
| Chance only from the seed | Any game with a random setup or dice | Yes: the seed places the random crosses; nothing else is random in the rules |

### What the shared parts don't hold

- **Board shapes, ways to pick a move and kinds of opponent.** They grow in the places for
  additions below.
- **Missions, star rules, booster effects.** Each game's own logic, behind "a level's end" and
  "a move that names its booster".
- **More than two sides.** Kind 8 is out (decision 0049). A `Side` holds an index rather than two
  names, so the engine side could grow; the look's two inks and every screen could not.

## The places for additions

The core grows here without touching a shared part. A part added here is used by every later game
that needs it: it lives in the core, never in a copy inside one game. Codes are those of
[`games.md`](games.md).

| Place | In the core after the move | Additions the list needs |
| --- | --- | --- |
| **Board shapes** (B) | B1 square grid, marks on its points or in its squares (Pinfold); B2 points anywhere with lines between chosen pairs (Sixth Stone) | B3 several boards side by side; B4 hex grid; B5 a map of regions; B6 free drawing; B7 a board larger than the screen, which scrolls |
| **Ways to pick a move** (I) | I1 tap or drag to one point, with the two-tap check (Pinfold, decisions 0024 and 0026); I2 from one point to another, by drag or two taps (Sixth Stone) | I3 a symbol from a set (X or O, a digit, a letter, a bid); I4 a free path; I5 sliders; I6 tap a line; I7 a path through several points |
| **Kinds of opponent** (O) | O1 a search with a scoring rule and a time limit (Pinfold); O2 an exact solver with a best-move share (Sixth Stone) | O3 a guesser that chooses from what it has been told; O4 a mixed strategy for secret choices; O5 a Monte Carlo search, for games with no good scoring rule |
| **Kit parts** (K) | Campaign, boosters, chests, daily puzzle sources (a dated file, or a list in order), tutorial steps, difficulty bench, puzzle checker | K1 an English dictionary; K2 a dice or random draw shown on screen |
| **Opponent's place** | A photo taped above the board (Pinfold); the boss across a round board (Sixth Stone) | None (puzzles); a second board instead of a face (Battleship) |
| **Result extras** | The result note's outcome, score and stars | Sixth Stone's "Why did I lose?": the turning point replayed on the board |

### Which kinds use which parts

Every kind uses every shared part except where the table says otherwise.

| Kind | Shared parts it leans on | Places for additions |
| --- | --- | --- |
| 1. Marks | Several moves a turn (Connect6, Virus War) | B1, B3, B4, B5; I1, I3, I5; O1, O5 |
| 2. Lines | Several moves a turn (Dots and boxes); a match (Sixth Stone) | B2, B6; I2, I4; O2 |
| 3. Taking away | Nothing beyond the rest: a move may remove | B1, B2; I1, I6; O2 (small games are solved) |
| 4. A moving piece | Several moves a turn (Paper soccer's bounces) | B1, B2, B7; I1, I2; O1 |
| 5. Hidden and secret | A view per side; both sides at once | B1, B3; I1, I3; O3, O4 |
| 6. Words | A view per side (the hidden word) | B1; I3, I7; O3; K1 |
| 7. Solo puzzles | One side; no opponent | B1; I1, I3; the puzzle checker and hints |

## The fit test

The test is [decision 0050](decisions/0050-series-fit-test.md); every game's answer is in
[`games.md`](games.md), "The fit test". In short: nine questions about players, turns, sight,
board, moves, chance, words, the computer and the end. An answer that needs a change to a shared
part is no-go. An answer that needs a part the core lacks is go by adding, checked by CI: a pull
request labelled `addition` fails if it changes a shipped game's folder (tests and screenshots
included) or a shared part. Otherwise it is go. The shared parts are fixed on Sixth Stone's
production launch; until then they may change in pull requests of their own.

## The game's look

Today a `GameTheme` (`ui/theme/Theme.kt`) styles the board and the game screen, and the rest of
the app is drawn in Notebook. Every game needs its own look across the whole app, so the core
reads one object for all of it.

### What the look object holds

Two levels, so each game keeps Pinfold's split between its look and the board themes players
choose (decision 0028):

| Part | Holds | Pinfold | Sixth Stone |
| --- | --- | --- | --- |
| **The game's look** (`GameLook`) | Everything outside the board, which a cosmetic never changes | Notebook | Moss and Ember |
| Paper | Screen and menu paper, light and dark; its ruling (squared, ruled, blank) and spacing; the margin line, or none | Squared school paper, a line every 24 dp, the margin line | Warm kraft paper |
| Card, tape, scrim | Notes and cards on the paper, the tape on them, the dim behind Pause | Card, highlighter-faint tape | Card |
| Text inks | Pencil (main text), graphite (secondary) | Pencil, graphite | From its palette |
| Fonts | A display face for big headings and a body face, with sizes ([`TypeScale`]) | Caveat, Nunito | Fraunces, Figtree |
| The two sides' inks | Ink, pale ink and wash for each side, by role (the player's, the opponent's), not by colour name | Red and blue | Ember and moss |
| Highlights | The danger marks (one and two moves away) | Highlighter | Ember dashes |
| Board frame | How the board sits on the screen | A square page of the grid | A round board in the middle |
| Opponent's place | How the opponent is shown | A photo taped above the board | The boss across the board, like a duel |
| The map | The map page's paper and its inks by role: done, next, locked, text, tape (today's `MapStyle`) | Notebook's | Its own |
| Picture inks | The four inks, light and dark, that `make_pictures.py` recolours every sheet into | Red, blue, red pale, blue pale | Ember, moss, their pale inks |
| Brand marks | App icon, loading screen icon and colours, the window behind Android's start-up screen, the game's name in shared text | Pinfold's ring | Its own |
| Sounds and music | The effects and tracks the core plays, by event and screen | Notebook's sounds, the world tracks | Folk tracks, pen and thread sounds |
| **Board themes** (`GameTheme`, as today) | The board's inks and sizes, pieces, sounds and face inks; light and dark; high contrast | Notebook, Star chart, Neon arcade | Its own launch look; its Shop themes are its own ideas, chosen after launch (decision 0053) |

### Every place Notebook is hard-coded today

Found by searching the app for `NotebookTheme`, `NOTEBOOK`, `Caveat`, `notebook` and literal
colours, and the scripts for ink lists, at commit `4f49af9`.

| Where | What is fixed |
| --- | --- |
| `ui/DotsApp.kt`, line 287 | Every screen but the game is drawn in `DotsTheme`'s default theme, Notebook |
| `ui/theme/Theme.kt`, lines 229, 230, 245 | The default theme and palette of `DotsTheme` and its locals are Notebook's |
| `ui/theme/Theme.kt`, lines 50, 70 and 82 to 89 | `faceInks` defaults to Notebook's; a sound a theme lacks falls back to Notebook's file; the theme list and `of()` name Pinfold's three themes |
| `ui/theme/Theme.kt`, lines 118 to 166 | `Palette` names Notebook's inks: `red`, `blue`, `highlighter`, `margin`, `tape`; `ink(player)` (line 164) maps `RED` to `red` |
| `ui/theme/Theme.kt`, line 270 | `FaceInks` is an enum of Pinfold's three themes |
| `ui/screen/Faces.kt`, line 31 | `FacePicture` holds exactly three versions: Notebook, Star chart, Neon arcade |
| `ui/screen/LevelCard.kt`, line 300 | The face on the Level card is always in Notebook's inks |
| `ui/screen/LevelCard.kt`, line 187 | The card's torn top edge, a page torn from the notebook |
| `ui/screen/PaperPage.kt`, lines 60 to 160 and 328 | Menu paper: squares every 24 dp, the notebook margin line, Caveat's page title at 34 sp and its 24 sp minimum |
| `ui/screen/ChoicePage.kt`, line 192; `ShopScreen.kt`, line 596; `TutorialNote.kt`, line 139 | Caveat sizes for card names, tile names and the tutorial's handwriting |
| `ui/screen/PlayAGame.kt`, lines 264 and 574 | The note's ruled lines 24 dp apart, "as the notebook's page"; Caveat's minimum size |
| `ui/screen/MapStyle.kt` | The map's roles come from `red` and `blue`: done is blue, next is red |
| `ui/screen/LoadingScreen.kt`, lines 152 to 160 | Pinfold's red and blue as literal colours, and the icon's ring path |
| `res/values/colors.xml`, `res/values/themes.xml`, `res/drawable/loading_*.xml`, `ic_launcher_*` | Notebook's paper behind the start-up screen; Pinfold's icon |
| `res/font/` | Caveat and Nunito |
| `data/ThemeChoice.kt`, line 19; `ui/screen/ThemeScreen.kt`, lines 23 and 31 | Notebook is the default theme and its name |
| `audio/Sounds.kt`, line 64 and 82; `ui/Music.kt`, line 22 | The Notebook music track; every effect's file is Notebook's |
| `data/Credits.kt`, lines 52 to 56 and 94 | The fonts and music tracks credited are Notebook's |
| `ui/screen/Doodles.kt`, `ui/board/StyleShapes.kt` | Icon and piece outlines copied from `docs/design/canvas/draw.py` |
| `engine: dots/daily/DailyShare.kt`, line 20 | The shared text starts with "Pinfold" |
| `res/values/strings.xml` | "Pinfold" in the app name, the log and feedback subjects, the privacy note, Credits and the licences intro |
| `docs/design/illustrations/make_pictures.py`, lines 76 to 111 | Notebook's four inks, light and dark, and the two cosmetic themes' inks |
| `docs/design/canvas/draw.py`, `docs/store/draw.py`, `docs/design/motion/draw.py` | The canvas, store images and motion mock-ups draw Notebook |

The board's own drawing (`BoardView`, `BoardStyle`, the piece and ring shapes) also follows
`theme-notebook.md`, but it is Pinfold's board, so it stays Pinfold's and needs no change.

## What the series shares and what each game owns

A player who knows Pinfold should feel at home in Sixth Stone, but never think it is Pinfold with
a new board. So the series shares how the games work, and each game owns how it looks, sounds
and feels.

**The series shares:**

| Shared | What it means | Where it is written today |
| --- | --- | --- |
| Pen on paper as the medium | Every game is drawn as if by hand on paper | `illustrations.md`, "The look of every picture" |
| The motion rules | A tap finishes the animation; nothing moves for more than 5 seconds; Remove animations shows each end state | `motion.md`, "Rules for all motion" |
| Screens and flows | Board first, one main button, the map as home, the same routes | `flows.md`; decision 0028 |
| The sound rules | Works on mute; few sounds in a level; sound starts with its vibration; notes made in code use D, E, G and A | `sound.md`, "Rules for all sound"; decision 0020 |
| The money rules | Cosmetics only, every one earnable; boosters never sold; ads only where the player asks | `money.md`; decisions 0004, 0006, 0030 |
| Accessibility | 48 dp targets, TalkBack, font scaling, high-contrast pieces, colour-blind checks | `docs/poc/architecture.md`; `pieces.md` |
| A small studio mark | School 25's mark on the loading screen and Google Play's developer page, the same in every game | Decision 0052 |

**Each game owns:**

| Owned | Pinfold | Sixth Stone |
| --- | --- | --- |
| Paper and inks | Squared school paper; red and blue ink | Warm kraft paper; ember and moss (its decision 0003) |
| Medium | Ballpoint pen | Thread and ink: lines spun like thread |
| Cast | The computer's photo and faces; each world's boss | The gnome and the forest tricksters |
| Board frame | A grid page, the opponent's photo taped above | A round board, the boss across it |
| Signature moments | A ring closing like a pen stroke; a big capture | A line spun out; a closed triangle cracking and scribbled out; the sixth stone waking |
| Boosters | Wall, Hint, Bomb, Double dot, Undo, from the rules of Dots | Seven charms from Sim's rule that owning a line is bad |
| Music family | Bright, bouncy played band (piano, bass, drums), one track per world | Cozy folk fantasy: harp, flute, pizzicato |
| Source sounds | A ballpoint tap, a pen circle, a book's thud | Pen strokes, a scribble, scissors, wings |
| Shop cosmetics (decision 0053) | Star chart, Neon arcade; Hearts and clubs, Flame and frost; Lasso, Rubber stamp | Its own, after launch |

## The split in depth

One game of each kind in scope, plugged into the shared parts and the places for additions.

### Sixth Stone (lines between points), from its code

Read from Gnome-Grove's `engine` at `5404a2d` (22 files, 2,800 lines) and its `cli` (11 files).

| Shared part | Sixth Stone's code | Fits? | Where the core's shape wins |
| --- | --- | --- | --- |
| Sides | `Player` is `RED` or `BLUE` with an `opponent` | Yes | `Player` becomes the core's `Side` |
| The turn | `GameState.toMove`; `twinSpinLines` makes a side draw two lines; Firefly doesn't end the turn | Yes: one side, the same side again | Nothing |
| A move | `Action`: `Draw(line)` and seven charm uses, with text such as `0-3`, `snip:0-3`, `gnome:0-3>1-2` | Yes | Charms are moves that name their booster |
| State and views | `GameState.apply(action): MoveResult`; `PlayerView` hides the opponent's fogged lines | Yes: the first code in the series with a view per side | The computer receives `view(state, its side)`. It sees everything in Sim, since only its own lines are fogged |
| The result | `Ending.TriangleClosed(loser, …)` or a draw | Yes | Win, loss or draw per side |
| Booster "can't be used" | `unusable(charm)` returns a reason code (`NO_OWN_LINE`, `TWIN_SPIN_TURN`) | Yes | The core takes Sixth Stone's shape, a reason, not Pinfold's `canUse` true or false. Pinfold gives reasons too |
| The game record | `GameRecord(settings, actions)`, text `sim/1 points=6 first=R seed=0 … \| 0-1 2-3` | Yes: the same shape as Pinfold's `dots/1` | Nothing |
| A match | Not in the engine; best of three is in its docs (bosses, two players, draws replayed) | Needs the shared match | The match is a shared part, so Sixth Stone needs no code of its own for rounds |
| The opponent | `Computer.move(state)`; `ComputerSettings(bestMoveShare, earlyBestMoveShare, holdsOut)`; a 1.2 s limit after a mid-game pebble (its decision 0011) | Yes, with a clock | `move` takes the view and the core's clock, so the 1.2 s limit and "stop now" come from the core |
| Strength steps | A number per level (k from 0 to 1) | Yes | A level names a step on the game's own ladder. Sixth Stone may define as many steps as it likes (for example k by 5%) |
| The level format | `LevelSetup` (points, who starts, start lines, pebbles, fog, computer, charms, `drawCountsAsPass`) | Yes | Its fields become its keys in the core's level file. `world`, `level`, `name`, `boosters`, `stars`, `rounds` and `first` are the core's |
| A level's end | `LevelSetup.passes(end)`; stars: 1 for a win, 2 without a charm, 3 with the danger warning off | Yes | The star rule is Sim's. The danger warning is the core's assist setting, which a level can force |
| Daily puzzle | `Puzzle` and `puzzles.txt`: 1,095 puzzles in a fixed order, no dates | Yes | The core's daily source takes either a dated file (Pinfold) or a list in order from a first day (Sixth Stone) |
| Bench and checker | `LevelBench.prove()`, `StandIn` (weak, average, strong), `PuzzleChecker` | Yes | The core's bench runs every game's stand-ins against every level in CI; the game gives the stand-ins and the proof. This is SS-G-19 |
| Boss announcements | `AnnouncedSolver` and its `BossScript`: the boss marks its trick one turn ahead, and a broken mark fizzles (its decision 0009) | Yes | The core shows an announcement: what, in how many turns, and where. Pinfold's boss countdown (`BossCountdown`, `TurnRule`) is the same thing without a mark |
| Board shape, input | Points on a polygon, lines between every pair; drag from point to point | Adds B2 and I2 | B2 is "points anywhere, lines between chosen pairs", so Dots and boxes and Shisima use it too, not "a polygon" |

**Answer confirmed: go.** Sixth Stone adds B2, I2 and O2 to the core as the second game; after
that, a game like it is go.

### Connect Four (marks on a board)

- **Rules:** state is a 7 × 6 grid and the side to move; a move names a column; `apply` drops the
  mark to the lowest free square; four in a row wins; a full grid draws.
- **Board and input:** B1 with marks in squares; I1, a tap anywhere in a column. The falling mark
  is the game's own motion.
- **Opponent:** O1 with a scoring rule for threats, or a solver on small boards.
- **Answer confirmed: go.**

### Chomp (taking away)

- **Rules:** state is the set of squares left; a move names a square and removes it with every
  square above and right of it; whoever takes the poisoned square loses.
- **Board and input:** B1; I1 with a preview of what the tap removes.
- **Opponent:** O2: boards up to about 7 × 7 are solved quickly.
- **Answer confirmed: go.** Nothing in the shared parts assumes a move adds.

### Racetrack (a piece moving)

- **Rules:** state holds each car's place and speed and the track; a move picks one of the nine
  points around where the car would go at the same speed; leaving the track is the game's rule.
- **Board and input:** B1, with the track drawn by the game; I1 on the nine points, the others
  dim. A long track needs B7, a board that scrolls.
- **Opponent:** O1, searching the shortest way round.
- **Answer confirmed: go** on a track that fits the screen; go by adding (B7) for a longer one.

### Battleship (hidden information)

- **Rules:** a setup phase in which both sides place ships at once in secret (a Both turn), then
  shots one side at a time. A shot's answer (miss, hit, sunk) is part of the state.
- **Views:** each side sees its own ships and the shots both ways, never the other's ships. The
  screen draws the player's view; the record keeps both fleets so the game replays.
- **Board and input:** B3, two boards in the board area; I2 to place a ship from end to end; I1 to
  shoot.
- **Opponent:** O3, a guesser that works from its own view (where it shot and what it heard). It
  could not cheat, because it never gets the state.
- **Answer confirmed: go by adding** (B3, O3). It would be no-go for good if the shared parts had
  no view per side and no Both turn.

### Hangman (words)

- **Rules:** the computer's secret word is in the state; a move is a letter; a wrong letter adds a
  stroke to the drawing; the word guessed or the drawing finished ends it.
- **Views:** the player sees the letters found and the wrong guesses, never the word.
- **Board and input:** B1, a row of squares for the word; I3, a keyboard of 26 letters. The drawing
  is the game's own.
- **Kit:** K1, an English word list with a licence that allows it in an app (decision 0009), and a
  filter for words that don't suit decision 0005's audience.
- **Answer confirmed: go by adding** (I3, K1). The hanged figure may itself not suit the audience;
  that is a design question for the game, not the fit test.

### Sudoku (solo puzzle)

- **Rules:** one side; the state is the grid; a move writes or clears a digit; the result is
  "solved" when the grid is full and right.
- **Board and input:** B1 with box lines; I3, the digits 1 to 9 below the board.
- **Kit:** the daily puzzle (a dated file made by a generator in the CLI, as Pinfold's), the
  puzzle checker (exactly one solution), hints. No opponent: the opponent's place stays empty.
- **Answer confirmed: go by adding** (I3, and "no opponent" in the opponent's place).

## Sixth Stone's table, row by row

Sixth Stone's `docs/start-here.md` has a table, "What the core gives and what Sim adds", with
its expected split. Each row's answer:

| Area | Sixth Stone expects from the core | Answer |
| --- | --- | --- |
| Game look | A look object: palette, paper, fonts, board frame, the opponent shown | **Yes.** The look object above holds all of it, and the map's and the pictures' inks too |
| Rules | Turns, game state, game record, notation, undo, game log | **Yes, but the state is Sim's.** The core gives the turn, the record, undo (by keeping every state) and the log. The game state is the game's own, and so is notation: the core stores each move's text and never parses it. Pinfold's grid notation (`e5`) is kit for square grids |
| Computer opponent | Background thinking with a time limit, strength steps, varied moves | **Yes.** Varied moves are the game's: each opponent draws its own randomness from its seed |
| Campaign | Worlds, levels as data, missions, stars, boosters, bosses, chests, puzzle checker, difficulty bench | **Yes, except missions.** A mission is the game's logic behind "a level's end". Bosses: the core gives the rule's name, the announcement and the faces; what the boss does is the game's |
| Daily puzzle | Generator frame, day clock, streak, sharing | **Yes, with one change.** There is no generator frame: Pinfold ships a dated file made in its CLI, and Sixth Stone a list in order. The core reads both |
| Tutorial | Lesson steps as data, the pointing hand, notes | **Partly.** The core gives the step note, the pointing hand and the way a step is shown. Pinfold's steps are worked out in code from the position (`Tutorial.kt`), not written as data. Sixth Stone's lessons are code too, in its own folder |
| Board view | Paper, grid, inks, themes, piece styles, input (two taps or drag) | **Partly.** Paper, inks and themes come from the look. The grid is board shape B1, which Sixth Stone doesn't use. Input: I1 is Pinfold's; Sixth Stone adds I2. Piece styles are each game's own cosmetics |
| Motion | Clocks, timed easing, "a tap finishes the animation", Remove animations | **Yes** |
| Sound and touch | Audio state, sound pool, music fades, vibration rules | **Yes** |
| Screens | Map, level card, result, settings, stats, shop, rules page | **Yes.** The rules page's frame is the core's; its pages are the game's. Stats' totals are the game's (Pinfold counts dots captured) |
| Money | Shop, Play Billing, rewarded ads, consent | **Yes** |
| Release and quality | CI, screenshot tests, asset register, store pipeline, privacy policy, crash reports, analytics | **Yes,** with a Firebase project, a Play listing, an upload key and a privacy page per game |

## The repository

One repository holds the core and every game. Each game's `app` is its own Android application
with its own permanent app ID, built, signed and released on its own.

```
dots/                           Pinfold's repository; it keeps its name
  CLAUDE.md                     how every session works; each game adds its own (decision 0056)
  README.md                     the series and its games
  core/
    engine/                     pure Kotlin: sides, turns, records, opponent, campaign, daily, log
    cli/                        log-check, the asset register check, the bench frame
    app/                        Android library: screens, look object, audio, haptics, motion,
                                shop, ads, age, analytics, data stores
    README.md                   the core's parts, for the fit test
  games/
    pinfold/
      engine/                   Dots rules, computer, solver, levels, daily file
      cli/                      the terminal game, benches, level tools
      app/                      application io.github.pavelya.pinfold: look, board, pictures, sounds
      docs/                     Pinfold's plan, design, store, release notes, register and decisions
      CLAUDE.md, README.md      Pinfold's session notes, and its rules and computer
    sixthstone/
      engine/  cli/  app/  docs/  CLAUDE.md  README.md
  site/                         the series' web pages: Pinfold's at the root, every later game's
                                under its slug (site/sixthstone/privacy/), decision 0059
  docs/                         the core's docs: the asset register's rules, the service terms,
                                how to release, the design rules every game follows
    series/                     the series: this write-up, the kinds, the fit test, the decisions
  gradle/libs.versions.toml     one version catalog for every module
```

- **Gradle:** modules `:core:engine`, `:core:cli`, `:core:app`, `:games:pinfold:engine`,
  `:games:pinfold:cli`, `:games:pinfold:app` and the same for each game. `core:engine` stays free
  of Android code, as `engine` is today.
- **Packages:** Pinfold's code keeps its packages (`dots.*`, `io.github.pavelya.dots`), since
  players never see them. The core takes new ones (for example `paper.core`).
- **Every pull request runs every game's tests** and screenshots. That is what makes "go by
  adding" a check, not a promise. The test plan is
  [decision 0057](decisions/0057-series-test-plan.md): the core's own tests (with a small test
  game of its own), a shared test kit every game's rules pass, and each game's tests.
- **CI time.** Today's test job takes about 6 minutes and the release build about 4, in parallel
  (run [47817184393](https://github.com/Pavelya/dots/actions/runs/47817184393)). One job per game
  keeps the wall time near today's with two and with five games: each job builds the core and one
  game. Minutes used grow with the number of games; Actions minutes are free for a public
  repository. The core's own tests run once, in one job.
- **Gradle's configuration cache** is off today. With more modules, configuration takes longer,
  so the move turns it on in its own step (move 4) and measures configuration and build times
  with one game and with two. G-30 measures nothing, since it moves no code. The target to check
  in move 4: a pull request's CI under 10 minutes with two games, and the configuration cache
  reused on a second run. Decision 0057 makes 10 minutes the budget with any number of games,
  with 6 minutes for each game's tests.

### Where each doc lives

Docs have three owners, as assets do (decision 0058):

- **The series**, in `docs/series/`: what the series is and what it decided. This write-up, the
  kinds and the fit test, the inventory, and the series' decision records. It never moves.
- **The core**, in `docs/` outside `docs/series/`: how every game is built, checked and released.
  The asset register's rules, the service terms, the release steps, and the design rules every
  game's screens, motion, sound and pictures follow.
- **Each game**, in `games/<slug>/docs/`: its plan, proof of concept, design, store listing, its
  part of the release notes, its asset register and its decision records. Until Pinfold's folder
  exists, its docs stay where they are now.

A file that holds a shared part and Pinfold's own splits: the shared part stays in the core's
place and Pinfold's part goes to `games/pinfold/docs/`. The pull request that moves a file fixes
every link to it. A script goes with its folder; a kit or core script that a second game needs
moves to the core in that game's card.

**Decision records.** A series record goes in `docs/series/decisions/`. A Pinfold record goes in
Pinfold's folder: `docs/decisions/` now, `games/pinfold/docs/decisions/` after F-26. Both take
numbers from one line (decision 0054), so the next record is 0063, whoever owns it.
`DecisionRecordsTest` (in `:cli:test`) fails if two records on the line share a number. Pinfold's
series and kit records, the two tables of decision 0054, stay in Pinfold's folder and move with
it. Every other game has its own line, from 0001, in `games/<slug>/docs/decisions/`.

| Now | Owner | After the move | Card |
| --- | --- | --- | --- |
| `docs/series/`: `shared-core.md`, `games.md`, `inventory.md`, `check_inventory.sh`, `new-game.md` | Series | Stays | |
| `docs/series/decisions/`: 0049 to 0060, and 0062 | Series | Stays | F-16 |
| `docs/decisions/`: 0001 to 0048 and 0061 | Pinfold, with the series and kit records decision 0054 adopts | `games/pinfold/docs/decisions/` | F-26 |
| `docs/plan.md` | Pinfold | `games/pinfold/docs/plan.md` | F-26 |
| `docs/poc/` | Pinfold | `games/pinfold/docs/poc/`. The rules in `architecture.md` that every game follows go to `core/README.md` | F-26 |
| `docs/release.md` | Core and Pinfold | The release steps stay in `docs/release.md`. Pinfold's accounts, IDs, Data safety answers and "What is set up" go to `games/pinfold/docs/release.md` | R-18 (move 19) |
| `docs/assets.md` | Core and Pinfold | The rules and the core's rows stay. Pinfold's rows go to `games/pinfold/docs/assets.md` (decision 0058) | F-21 |
| `docs/licences/` | Core and Pinfold | Suno's and OpenAI's terms stay. The OFL copy goes to `games/pinfold/docs/licences/` (decision 0058) | F-21 |
| `docs/images/` | Pinfold | `games/pinfold/docs/images/` | F-26 |
| `docs/line/`: `build.py`, `page.html`, `README.md`, `test_build.py` | Core | Stays | |
| `docs/mac/`: `README.md`, `move.py`, `test_move.py` | Core | Stays | |
| `docs/line/pinfold.md` | Pinfold | `games/pinfold/docs/line.md` | F-26 |
| `docs/line/sixthstone.md` | Sixth Stone | `games/sixthstone/docs/line.md` | F-23 |
| `docs/store/` | Pinfold; its two scripts are kit | `games/pinfold/docs/store/` | F-26 |
| `docs/design/flows.md`, `game-screens.md` | Core | Stay in `docs/design/`. A part only Pinfold has goes to `games/pinfold/docs/design/` | F-26 |
| `docs/design/money.md` | Core and Pinfold | The money rules stay; Pinfold's catalogue goes to `games/pinfold/docs/design/money.md` | F-26 |
| `docs/design/motion.md`, `sound.md`, `illustrations.md` | Core and Pinfold | The rules for all motion, sound and pictures stay; Pinfold's moments, effects, tracks and cast go to `games/pinfold/docs/design/` | F-26 |
| `docs/design/new-world.md`, `world-news.md` | Kit | Stay in `docs/design/` | |
| `docs/design/brand/` | Pinfold, and the series' studio mark | Pinfold's icon and logo go to `games/pinfold/docs/design/brand/`. School 25's mark and `studio.md` (B-06) stay | F-26 |
| The rest of `docs/design/`: the three theme pages and their `.svg` files, `pieces.md`, `cosmetics.md`, `rocks-and-pearls.md`, the worlds, `difficulty.md`, `names.md`, `investigation.md`, `references.md`, and `canvas/`, `motion/`, `sound/`, `illustrations/`, `pieces/`, `moodboards/` | Pinfold | `games/pinfold/docs/design/` | F-26 |
| `README.md` | Pinfold | `games/pinfold/README.md`. The root gets a short page on the series and its games | F-26 |
| `CLAUDE.md` | Core | What every game shares stays. Pinfold's layout, commands, design inputs and tracker page go to `games/pinfold/CLAUDE.md` (decision 0056) | F-22 (move 18) |
| `SECURITY.md` | Core | Stays | |
| `site/` | Core; each page is its game's | Stays. Pinfold's pages at the root, a later game's under its slug (decision 0059) | R-21 for Sixth Stone's |
| Sixth Stone's docs, decisions, `CLAUDE.md` and `README.md`, in Gnome-Grove | Sixth Stone | `games/sixthstone/` | F-23 (move 21) |

## Releases per game

Each game ships as its own app (decision 0051), and only once it is a whole game: its own
campaign, its own look and its own store listing.

| | Per game |
| --- | --- |
| Tags | `pinfold-v1.3.0`, `sixthstone-v0.2.0`, each starting with the game's slug (decision 0056). The release workflow reads the prefix and builds and uploads only that game (decision 0031 per game). Pinfold's `v*` tags are read as `pinfold-v*` until the first `pinfold-` tag |
| Version numbers | Each game's own, from its tag, by decision 0031's formula |
| Signing | Each game its own upload key and Play App Signing key (Google generates it), in its own Actions secrets (`PINFOLD_UPLOAD_KEYSTORE_BASE64`, `SIXTHSTONE_UPLOAD_KEYSTORE_BASE64`). The test key that signs CI test builds is shared (decision 0060) |
| Play Console | One developer account, one app per game: its own listing, Data safety, content rating, ads declaration and target audience. The package is `io.github.pavelya.<slug>`. The payments profile, public details, trader status, license testers and the support email `pinfoldsupport@gmail.com` are shared (decision 0060) |
| Play upload | One Google Cloud project and one service account, given release rights for each app separately; one secret, `PLAY_SERVICE_ACCOUNT_JSON` (decision 0060) |
| Firebase | One project per game, so each game's Analytics and Crashlytics stay apart (decisions 0032, 0033). Each project's Analytics property sits in one Google Analytics account, `School 25` (decision 0060) |
| AdMob | One AdMob account (Google allows one), one AdMob app and ad unit per game. One `app-ads.txt`, at `pavelya.github.io/app-ads.txt`, serves every game whose listing names a website on that domain (decision 0059) |
| Privacy and terms | One site, a privacy policy and a terms page for each game (decision 0059). Pinfold keeps `pavelya.github.io/dots/privacy/` and `/terms/`; every later game's pages go under its slug: `/dots/sixthstone/privacy/` and `/dots/sixthstone/terms/`. Each AdMob app has its own privacy address and joins the same two consent messages |
| Store images and video | Each game's `docs/store/`, made by the core's scripts from its own screenshots |
| Assets and licences | Each game's asset register and licence copies in `games/<slug>/docs/`; Suno's and OpenAI's terms kept once in the core's `docs/licences/`; Credits lists the core's entries and the game's; one check reads every register (decision 0058) |
| Release notes, issues | Per game; issues labelled `game:pinfold`, `game:sixthstone` or `core`. Sixth Stone's task IDs start with its code: SS-G-19 (decision 0056) |

### Does the 12-tester closed test apply to every new app?

**Plan on yes.** Play Console Help says the rule applies to personal developer accounts created
after 13 November 2023, and words it per app, with no exception for later apps:

> "Developers with personal accounts created after November 13, 2023, must run a closed test for
> their app with a minimum of 12 testers who have been opted in continuously for at least 14 days."

> "Before applying for production access, you must run a closed test that meets Google Play
> criteria."

([App testing requirements for new personal developer accounts](https://support.google.com/googleplay/android-developer/answer/14151465),
read on 2026-12-07.) No Play Console Help page read for this write-up says that a second app is
exempt, or that the rule lapses once the account has one app in production. The same pages limit
the rule to personal accounts, so an organisation account (which needs a registered company) is
not under it. Every later game's launch plan therefore includes at least 14 days of closed test
with 12 testers. The owner can confirm in Play Console when the second app is created: its
Dashboard shows whether "Apply for production" waits for a closed test.

## The move

Each move is one card and one pull request that leaves Pinfold building, passing its tests and
releasable. The stages are the cards' milestones:

| Stage | Milestone | When |
| --- | --- | --- |
| I | 11 Series: Prepare | Now. Its cards change nothing in the app |
| II | 12 Series: Split | After R-07 (decision 0055), where the line has it, between Pinfold's releases. A release always goes first |
| III | 13 Series: Sixth Stone moves in | After Q-19, the stage gate: Pinfold released from the new layout |
| IV | 14 Series: Second game | After Sixth Stone is in |

The cards run in the line's order, which their "Depends on" lines set. A move's number is its
name, not its place in the order: move 4 (F-18) runs in stage I, before move 3, and move 23 (F-26)
runs after move 19. There are no moves 2 and 20: they moved the site and renamed the repository,
and the repository keeps its name `dots`. The shared parts are reshaped while Pinfold is the only
game, so only Pinfold needs testing again by hand.

| # | Card | Stage | Move | Pinfold stays releasable because |
| --- | --- | --- | --- | --- |
| 1 | F-16 | I | **Series docs.** The series' decision records in `docs/series/decisions/`, where each doc lives (above), and one scope label on every card: `core`, `game:pinfold` or `game:sixthstone` (decision 0056) | Docs and labels only |
| 3 | F-19 | II | **Empty core modules.** `core/engine`, `core/cli`, `core/app` (Android library), included in the build, used by nobody | Nothing uses them |
| 4 | F-18 | I | **Gradle and CI for many modules.** Configuration cache on; CI jobs split by module; times measured against the target above | The same tasks run; CI must stay green |
| 5 | G-47 | II | **Sides and turns.** `Side`, `Turn` (with `Both`), `Rules`, `Opponent` and `Clock` in `core:engine`. Pinfold's engine implements them in an adapter; no Pinfold behaviour changes | Every Pinfold test and screenshot unchanged |
| 6 | G-48 | II | **Views and results.** `view()` and `Result`; Pinfold's view is its whole state; `GameViewModel` and the computer read through them | As above |
| 7 | G-49 | II | **Records and the log.** The record shape in the core; `GameLogEntry` gains `game` and scores per side, and reads every old line | Old saved games and logs still read (tests with real old lines) |
| 8 | G-50 | II | **The match.** Best of N in the core; Pinfold plays best of one | One round; nothing changes for players |
| 9 | G-51 | II | **Daily puzzle.** `Day`, `DailyClock`, `Streak`, `DailyProgress`, `DailyRecord`, `DailyShare` (with the game's name) and both daily sources into `core:engine` | `daily/2027.txt` reads the same; share text unchanged |
| 10 | G-52 | II | **Campaign frame.** `World`, `Progress`, `Title`, `Chest`, `Cosmetic`, the star frame, a level's end, the level file's syntax and core keys into `core:engine`. Dots's keys stay in Pinfold | All 75 level files read the same; `check-levels` passes |
| 11 | G-53 | II | **Boosters.** Booster ids, inventory, "used never comes back", reasons a booster can't be used, the boss's announcement | Pinfold's boosters behave the same |
| 12 | F-20 | II | **Pinfold's engine and CLI move** to `games/pinfold/engine` and `games/pinfold/cli`; core CLI tools (`log-check`, the asset register check) to `core/cli` | Module paths change, code doesn't |
| 13 | A-54 | II | **Sound, haptics, motion** (`audio`, `haptics`, `ui/motion` clocks and rules) into `core:app` | Screenshots unchanged |
| 14 | A-55 | II | **Money and privacy** (`shop`, `ads`, `age`, `analytics`) into `core:app` | Billing and ad tests pass |
| 15 | A-56 | II | **Data stores** (`data`: settings, saved games, progress, daily, stats, review, credits frame) into `core:app` | Backup and damaged-file tests pass |
| 16 | V-39 | II | **The look object.** `GameLook` replaces every hard-coded Notebook value listed above; Pinfold's look is its first value | Every screenshot unchanged: the proof the look moved, not changed |
| 17 | A-57 | II | **Screens** (map, level card, notes, result, settings, stats, shop, choice pages, loading, the game screen's frame) into `core:app`, drawing from the look | Screenshots unchanged |
| 18 | F-22 | II | **Pinfold's app moves** to `games/pinfold/app`, the application module; its app ID `io.github.pavelya.pinfold` and keys unchanged | A release built from the branch installs over the store build |
| 19 | R-18 | II | **Releases per game.** `pinfold-v*` tags, the release workflow per game, secrets renamed, `release.md` split into the series' part and Pinfold's | A test tag reaches the internal track |
| 21 | F-23 | III | **Sixth Stone moves in.** Gnome-Grove's `engine`, `cli`, `docs` and decisions into `games/sixthstone/`, with history; `Player` becomes `Side`, its record and level fields use the core's shapes. R-19 archives Gnome-Grove later | Pinfold's code is untouched; every game's tests run |
| 22 | A-58 | III | **B2 and I2 in the core.** Points with lines between chosen pairs, and picking a move from point to point, in `core:app` with tests of their own | An addition: Pinfold's tests and screenshots don't change, which CI checks |
| 23 | F-26 | II | **Pinfold's docs move** to `games/pinfold/docs/`, as [Where each doc lives](#where-each-doc-lives) says. A file with a shared part splits, and the shared part stays in `docs/`. Pinfold's README moves to `games/pinfold/README.md`; the root's becomes a short page on the series | Docs only. The tests that read docs (the theme pages' colours, the asset register) read the new paths and pass unchanged |

**Cards with no move of their own.** Stage II: F-21 splits the asset register and the licences
(decision 0058), Q-18 builds the shared test kit (decision 0057), and Q-19 is the stage gate.
Stage III: F-24 opens Sixth Stone's cards here under their `SS-` IDs. Stage IV: R-19 archives
Gnome-Grove; R-20 (Sixth Stone's accounts and keys), A-59 (its first build), R-21 (its privacy
and terms pages) and R-22 (its closed test and launch) release the second game.

**Sixth Stone's waiting tasks:**

| Sixth Stone's task | Waits for |
| --- | --- |
| SS-F-02 Check its core table against the G-30 write-up | Nothing here: the write-up is merged. Its gaps go on F-19 and become `core` cards once F-19 (move 3) makes `core/` |
| SS-G-19 Join its level checker and bench to the core's levels | G-52 (move 10) and F-23 (move 21) |
| SS-A-01 The board view | V-39 (move 16), A-57 (move 17), F-23 (move 21) and A-58 (move 22) |

Sixth Stone's own move, its old SS-F-03, is F-23 (move 21). It waits for Q-19 and F-26, so Sixth
Stone's docs arrive in a repository already laid out by owner.

## Series decisions

Each is a decision card, settled before any code moves, and each record is in
[`decisions/`](decisions/). The close-to-permanent ones first.

| Card | Decision | This write-up proposes |
| --- | --- | --- |
| X-20 | Which kinds of paper game are in scope | Decided in decision 0049: kinds 1 to 7 in; 8 (more than two people) out, with `Side` holding an index; 9 (party, drawing and dice) out |
| X-21 | The fit test and its go / no-go rule | Decided in decision 0050: the nine questions and the three answers of [`games.md`](games.md); "go by adding" checked by a CI job on pull requests labelled `addition`; the shared parts fixed on the second game's production launch |
| X-22 | The studio brand the games are released under | Decided in decision 0052: School 25, already Pinfold's maker in Credits, the site and Play Console. Its mark goes on the loading screen and Google Play's developer page, never on a game's own listing graphics |
| X-23 | One app per game, one collection app, or both later | Decided in decision 0051: one app per game, and no collection planned. A game ships as its own app only if it is a whole game: its own campaign, look and store listing |
| X-24 | Shop themes invented per game, or a small set of theme ideas in every game | Decided in decision 0053: per game, for every cosmetic. No cosmetic's name or colours appear in a second game; the series shares how cosmetics are sold, earned and chosen |
| X-25 | Which Pinfold decisions become series decisions | Decided in decision 0054: the series and kit records of [`inventory.md`](inventory.md), "Decisions", adopted by number and kept where they are, each with the part every game follows. One number line for the series and Pinfold; other games keep their own. A later change is a new series record |
| X-26 | G-30's result: go, wait or stop | Decided in decision 0055: go, after R-07, in the order above. The split runs after v1.1.0, World 5 and the tasks the line puts before it, then between Pinfold's releases; a release always goes first |
| X-27 | Task IDs, labels, milestones, release tags and session rules for several games | Decided in decision 0056: Pinfold, the core and the series keep their IDs; every other game's IDs start with its code (SS-G-19). One scope label per card (`core`, `game:pinfold`, `game:sixthstone`), milestones per game and phase, tags per game (`sixthstone-v0.2.0`), a tracker page and a `games/<slug>/CLAUDE.md` per game |
| F-17 | Licences and the asset register for several games | Decided in decision 0058: a register and a licence folder per owner, the core or a game; Suno's and OpenAI's terms kept once in the core, since neither limits output to one app; each game's Credits lists the core's entries and its own; one register check over the whole repository, in the core's CI job |
| R-16 | Privacy policy and terms for several games | Decided in decision 0059: a privacy policy and a terms page for each game, at `/dots/<slug>/privacy/` and `/terms/`; Pinfold's addresses stay. Each game's checks read its own pages; AdMob's two consent messages serve every game |
| R-17 | Accounts and keys for each game | Decided in decision 0060: the accounts are shared (Play, Google Cloud and its service account, Google Analytics, AdMob, the support email); each game has its own Play app, signing keys, Firebase project, Analytics property and AdMob app. R-20 holds the checklist |
| F-28 | Where a new game starts, and how it is made | Decided in decision 0062: every new game starts in this repository, in `games/<slug>/`, from its first card, after F-23; its code starts after Sixth Stone's launch (R-22). The playbook is [`new-game.md`](new-game.md), with the "New game" tracking card |
| Q-17 | The series' test plan | Decided in decision 0057: three layers (the core's tests with its test game, a shared test kit of eleven checks, each game's tests); every pull request runs every test; a pull request's CI under 10 minutes; planted bugs in each shared part and weekly mutation testing of the core's engine |

## Risks

| Risk | What it would cost | How the plan meets it |
| --- | --- | --- |
| **The move costs too much** | Weeks with no new worlds or features for Pinfold | Twenty-one small steps, each releasable; the move can pause between any two |
| **Pinfold slows down after launch** | Players waiting for World 5 while code moves | Moves fit between world releases, and a release goes first (decision 0055); a world's content (levels, pictures, music) needs no move to land |
| **A core shaped like Dots or like Sim** | The third game fights it | The core never reads a board or a move; the shapes were checked against 65 games, not two |
| **A core so general that every game pays for it** | Every game written against interfaces it doesn't need | The shared parts are 13, each small; board shapes, inputs and opponents are added only when a game being made needs them ("design for every kind in scope, build for the game being made") |
| **A kind left out that is wanted later** | A change every shipped game is tested again for | Decision 0049 set the scope with the list in front of it; the two costly kinds (5 and 7) are in the shared parts now |
| **Games that look alike** | Players feel they bought Pinfold again; Google Play's spam policy on repetitive apps | Each game owns its paper, inks, medium, cast, board frame, signature moments and music; no Notebook in the core. A game ships as its own app only with its own campaign, look and listing (decision 0051), and sells only its own cosmetics (decision 0053) |
| **One change breaks several apps** | A crash in every game at once | Every pull request runs every game's tests and screenshots, and every game's rules pass the shared test kit (decision 0057); games release on their own tags, so a broken core change ships only when a game chooses to release |
| **Another 14-day closed test per game** | Each launch waits two more weeks | Planned into each game's release card from the start |

## The work

In broad steps, not days:

1. **Decisions** (X-20 to X-27): the owner reads, decides, and the records are written.
2. **The docs and the build** (moves 1, 3 and 4): small, mechanical, and they have to come first.
3. **The shared parts in the engine** (moves 5 to 11): the biggest step, and the one that needs
   care, because it reshapes Pinfold's turn, views, records and campaign onto the core while every
   test stays green. About half the work.
4. **Moving modules** (moves 12 to 15, 17, 18): mechanical, many files, few decisions.
5. **The look object** (move 16): moderate; the screenshots prove it.
6. **Releases and Pinfold's docs** (moves 19, 23): small, with owner steps in Play Console.
7. **Sixth Stone in** (moves 21, 22): moderate, since its engine already has the core's shapes.

## How this was checked

- **The inventory** covers every source file, resource folder, test folder, script, workflow,
  document folder and decision record at `4f49af9`. `docs/series/check_inventory.sh` lists them
  from the repository and fails if [`inventory.md`](inventory.md) leaves one out. With `gh`, it
  also checks that every task merged since 2026-11-21 is named.
- **Sixth Stone** was read at `5404a2d`: `docs/start-here.md`, `docs/engine.md`, its decisions 0001
  to 0011, its open issues (G-18, G-19, G-21, G-22, D-05, D-06) and its `engine` and `cli` code.
- **The games** were read from each Wikipedia article on 2026-12-07; [`games.md`](games.md) lists
  the categories.
