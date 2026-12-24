# Adding a world

A world is a chapter of the campaign: its levels, its new idea, its boss, its map page and its
music (decision 0028). Pinfold launches with four worlds, and a new one comes every 1 to 2 months
after that (decision 0015). This page is the way every new world is made. It comes from how
Worlds 1 to 4 were made, and from what other puzzle games do when they add chapters after launch.

Every world goes through the same four stages, in this order:

| Stage | What it settles | Who does what | It ends with |
| --- | --- | --- | --- |
| [1 Research](#stage-1-research) | What players did in the worlds before; the new idea, the boss, the difficulty curve, the boosters; whether a theme comes with it | Claude collects the data and the options; the owner picks one | The world's brief in `world-N.md`, any decision cards, and the world's tracking card with its task cards |
| [2 Materials](#stage-2-materials) | The pictures and the music, which the owner makes with ChatGPT and Suno | Claude writes the prompts; the owner makes the files; Claude brings them into the app | Every owner-made file in the app, with its row in the asset register |
| [3 Design](#stage-3-design) | The levels, how the new idea is taught, and the frames of every new screen | Claude; the owner judges the frames | The level files, `world-N.md` in full, `difficulty.md`'s section, the canvas frames |
| [4 Build](#stage-4-build) | The app code, a play-test and the store release | Claude; the owner plays it on a phone | The world in a store release |

**Why this order.** The owner's files take the longest to make, and they need only the brief: the
world's name, its doodles and its boss. So they start as soon as research ends. The design frames
then show the real pictures, not stand-ins. A design card that does not need the pictures (the
levels) may start while the owner makes them.

**Every card a world needs lists its stage of this page** under "Design inputs", for example
`new-world.md`: Stage 3, design. The world itself has one tracking card, made from the "New
world" template ([`.github/ISSUE_TEMPLATE/world.md`](../../.github/ISSUE_TEMPLATE/world.md)). It
copies [the checklist](#the-checklist) at the end of this page and links every task card of the
world.

**No store release while a world is half built.** Once a world's level files are on `main`, the
next build plays them, with whatever pictures and music are there. So no release is tagged between
the card that adds the level files and the world's release card. A fix that cannot wait is tagged
from a commit before the level files.

In this page, N is the new world's number: World 5 is the first after the launch.

**Every game of the series** makes its worlds after its launch this way. How a game is made up to
its launch is [`docs/series/new-game.md`](../series/new-game.md).

## What a world is made of

Every part of World 4, what made it, and the check that proves it. A new world needs each part,
unless its brief says why not.

| Part | In World 4 | Made by: doc, tool, task | Proved by |
| --- | --- | --- | --- |
| **Name and star gate** | Sea, open at 75 stars | `World.NAMES_AND_STARS` (engine); decisions 0022 and 0028 (a world never shares a name with a theme) | `CampaignTest`: a world without a name and a star count fails |
| **Level files** | `4-01.level` to `4-20.level` | The level format (G-01), missions (G-02), the levels (G-10), puzzles harder across the worlds (G-22), tables against the goal-aware computer (G-25) | `CampaignTest` (numbering, Undo 1 on every level, a design `note` on every level, the computer never weaker, whole games never shorter), `LevelFormatTest` (each file written back unchanged), `cli check-levels` in CI |
| **The world's doc** | [`world-4.md`](world-4.md): the shape of the world, how the levels are built, how hard, every level with its board and answer | G-10, then every card that changes a level | Read by the owner. Its answers match what `cli check-levels` prints |
| **The new idea** | Rocks (`#`) and pearls (`+`), and starting dots on pearls (`Q`) | Board shapes and special points (G-06), starting dots on pearls (G-43); [README, "Board shapes and special points"](../../README.md#board-shapes-and-special-points) | Engine tests; the computer, the solver, the hint and replays play the same rule |
| **Teaching the new idea** | One step on 4-1 for rocks and on 4-2 for pearls; the pearl shows its 2; the capture says why | [`rocks-and-pearls.md`](rocks-and-pearls.md) (D-37), 4-1 and 4-2 rebuilt (G-44), the steps in the app (A-40, `FirstMeetings.kt`), the pearl's 2 (V-31), the capture that says why (V-32), How to play (A-41) | `RocksAndPearlsLevelsTest` (only the pearl passes 4-2); screenshot tests |
| **The new idea on the board** | Rocks and pearls drawn in every theme, light and dark | The design (D-32), the app (A-15) | Screenshot tests; the theme pages' contrast and colour-blind checks |
| **Level card and level note** | A line on the card for rocks and pearls; the level's rules during play | Level card lines (A-39), the level note (D-38, A-36) | Screenshot tests |
| **The boss and its rule** | The Kraken: `two groups at once`, 60 dots against 30 | Boss rules (G-05); two-dot turns (decision 0039); the bosses as walls (G-35); the countdown above the board (A-28); [README, "Boss rules"](../../README.md#boss-rules) | `BossLevelTest`; `cli bench levels` shows the boss is its world's hardest whole game; a wall's note starts `Wall:` |
| **The boss's face** | Prompt 14: smug, attacking, beaten, with a coral crown that slips off | [`illustrations.md`](illustrations.md), "The bosses of Worlds 2 to 4" (V-23); `make_pictures.py`; when it attacks (V-24, V-29); `Faces.kt` | `make_pictures.py check`; `FacesTest` (each boss has its faces in every theme); the eyes and mouth read at 48 dp, by eye |
| **Boosters per level** | Survive: wall and bomb; capture: hint and double dot; target: wall and hint; whole games: all four; every level Undo 1 | The level files' `boosters` line; decisions 0006, 0023, 0040; the world doc's "How the levels are built" | `CampaignTest` (Undo 1 everywhere); `AdBoosterTest`; a "target" level that allows the bomb does not load (`Level`) |
| **Chests** | After 4-5 (hint or bomb) and 4-15 (wall or hint) | `Chest.CHOICES`, one after every 10th level of the campaign; decisions 0027 and 0038 | `ChestTest`: a chest without choices, or offering a kind no level up to the next chest allows, fails |
| **Stars** | `moves 1 2` on puzzles, `boosters 2 3` on survive, `margin` on whole games | The level files' `stars` line (G-08); star targets that name the dots (D-44) | `StarsTest`; `cli bench spare` and `cli bench stars` |
| **Difficulty curve** | A saw-tooth: whole games at 6, 12 and 18, the boss at 20; five hard puzzles | [`difficulty.md`](difficulty.md) (G-11); the AI bench | `cli bench levels 200`: every wall noted, no two walls in a row; `cli bench levels 40 border` passes no level |
| **Map page** | Prompts 10 and 11: island, boat, rocks, shell, pearl, fish, gull, waves; the Kraken's tower; the pier at the start | `illustrations.md` (prompts, V-18), the picture pipeline (V-19, `make_pictures.py`), the map pages in the app (V-20, `MapPage.kt`), the canvas (D-26) | `MapPagesTest` (every world has its page; every doodle inside its world's rows and the screen); screenshot tests |
| **Doodle moves** | Sway, bob, hop, glide, twinkle and press | [`motion.md`](motion.md#a-map-that-comes-alive), the doodles' move table (D-43); the moves in the app (V-34) | `MapPagesTest`: a map picture without a move, or not the table's move, fails |
| **Board touches** | A fish, a shell, a boat and a wave beside the opponent | `illustrations.md`, "Board touches"; the canvas's `TOUCHES` in `canvas/draw.py` (D-26); the app (V-21, `BoardTouches.kt`) | Screenshot tests; `BoardTouchesTest` (3 or 4 touches in every world; none reaches the opponent's line) |
| **Music** | `music_sea.ogg`: calypso-pop, G major, 103 BPM, a 56 s loop | [`sound.md`](sound.md#music) (prompts, V-09, V-37); `make_music.py`; the size budget (decision 0046, V-38); `Track.ofWorld` in `Sounds.kt` (V-10) | `make_music.py --check`; `SoundsTest` (every world has a track no other world plays); the key contains D, E, G and A (sound.md, rule 5); Shazam finds no match |
| **Canvas frames** | `map-world-4`, `game-world-4`, the Kraken's level card, Reef's card | [`canvas/draw.py`](canvas/draw.py) and its [README](canvas/README.md) (D-26, D-32, D-46) | The owner looks at them |
| **Records** | A row for every picture and the track; the Suno and OpenAI terms | [`docs/assets.md`](../assets.md) (V-01), [`docs/licences/`](../licences/README.md) (V-14) | `:cli:test`: an asset without a row, or a row without a file, fails |
| **Store text** | "A campaign of 75 levels", "four worlds", the four bosses by name | [`docs/store/README.md`](../store/README.md) (R-05) | Read before the release |

Four places pick a world's part by its number and stand in quietly for a world that has none, so
a debug build shows the world while it is being made. Each is on [the checklist](#the-checklist),
and a test fails until three of them have the new world's part:

- `Track.ofWorld` gives a world without its own track the Notebook track. `SoundsTest` fails: every
  world in the campaign needs a track that no other world plays (the map and boss tracks aside).
- `BoardTouches.of` gives a world without touches none. `BoardTouchesTest` fails: every world in the
  campaign needs 3 or 4 touches.
- `firstMeeting` (`FirstMeetings.kt`) teaches only rocks and pearls. No test: a world's brief may
  have no new idea to teach.
- `Faces.boss` gives a boss without faces none. `FacesTest` lists the bosses, so it fails until the
  new boss is added.

## What other games do

Six puzzle and level games that add chapters after launch, and one card game that retires items
players own. Each finding names its source.

### Candy Crush Saga (King)

- **Difficulty varies; it does not only climb.** King's "complexity staircase": new players meet
  simple blockers, experienced ones the complicated ones. "There's a deliberate effort to vary
  difficulty rather than constantly increasing it", and a hard level is often followed by a lighter
  one. Each level's goal and difficulty are decided before it is built. Later levels get harder
  through "more intricate objectives, tighter constraints, and more complex board layouts", not more
  blockers ([PocketGamer.biz, January 2026](https://www.pocketgamer.biz/crafting-candy-crushs-difficulty-blockers-level-design-ai-and-the-complexity-staircase/)).
- **A new blocker earns its place.** It must offer "a distinct behaviour or interaction", and new
  levels mix it with known ones. The Mal-O-Matic was "introduced gradually" while the team watched
  the data (same source).
- **Bots first, players decide.** Bots play new levels many times to predict pass rates before
  release, but "human testing and live player data remain crucial" (same source).
- **Levels are pruned with player data.** King found its "100 least fun levels" from the time
  players took to give up and to pass, and fixed them; engagement went up. Hard levels should be
  short. Level 65, the last level of an early update, was made hardest on purpose; it lost the most
  players ([MobileGamer.biz, March 2024](https://mobilegamer.biz/how-king-defines-a-good-candy-crush-saga-level-and-why-it-constantly-prunes-the-bad-ones/)).
- **A booster change reaches old levels.** When the Swedish Fish booster was made stronger, some
  early levels became easier than intended, and designers changed how they use it. "A booster is
  deceptively complex": each needs a clear purpose, and players "should immediately understand when
  a booster is the right tool"
  ([PocketGamer.biz, January 2026](https://www.pocketgamer.biz/ux-in-candy-crush-and-the-deceptively-complex-world-of-boosters/)).

**Pinfold takes:** the saw-tooth stays, and each world opens lower than the last boss. The bench
comes first, but real pass rates decide. Levels that real players fail far more than the bench
predicts get their own card. Any change to a booster re-runs the bench over every world.

### Two Dots (Playdots)

- **One new obstacle per world, matching its theme.** "Every 20 levels a new obstacle-dot is
  introduced that matches the current theme", such as anchors, ice and fire, each with its own way
  to clear it ([Gamezebo, June 2014](https://www.gamezebo.com/reviews/twodots-review-brother-can-you-spare-a-dot/)).
- **The whole game holds together:** "The entire app, from menu to music, is an aesthetic work of
  art that blends seamlessly together" (the same review).
- **A new world with each major update,** about every two weeks; worlds "differ in gameplay
  elements, obstacles and objectives". The boosters are four (shufflers, erasers, targets and colour
  boosters) ([Wikipedia](https://en.wikipedia.org/wiki/Two_Dots_(video_game))).
- **The rule stays one tap away.** A special dot is explained from the Settings button on the screen
  ([Two Dots help](https://dots.helpshift.com/hc/en/3-two-dots/faq/368-how-do-i-play-two-dots)); the
  references have its tutorial level, where the new piece is the way through (B14, B15 in
  [`references.md`](references.md)).

**Pinfold takes:** one idea per world, named after something in the world (rocks and pearls in
the Sea). The idea is explained by the level note, one tap away, and the first level that uses it
cannot be passed without it.

### Royal Match (Dream Games)

- **Each update: 100 levels and a new area,** about every two weeks: "New levels are coming in
  every two weeks!" ([App Store page and version history](https://apps.apple.com/us/app/royal-match/id1482155847)).
- **The update notes name one new thing,** in capitals and in the game's own words: "Smash the
  METAL PLATE", "Bring the heat to the board with the LAVA CRUST!", "let the SEA MINE clear the way!"
  (same source).
- **New ideas arrive on the board, not in the booster row.** The help centre lists three boosters
  before a level and four during it ([Royal Match help](https://dreamgames.helpshift.com/hc/en/3-royal-match/faq/8-using-boosters));
  the update notes add obstacles and board pieces, not boosters.

**Pinfold takes:** the "what's new" text names the world, its idea and its boss, in the words the
game uses. New ideas come as board points, missions or boss rules; the row of five boosters stays.

### Cut the Rope (ZeptoLab)

- **Each "box" is about 25 levels with one new mechanic and its own theme:** the Toy Box's bouncy
  candy ([Pocket Gamer, July 2011](https://www.pocketgamer.com/cut-the-rope/cut-the-rope-to-get-25-levels-new-gameplay-mechanics-in-toy-box-update)),
  the Magic Box's top hats that act as portals
  ([Engadget, April 2011](https://www.engadget.com/2011/04/08/cut-the-rope-gets-new-magic-box-gigantic-playable-demo/)),
  the Valentine's Box's split candy
  ([Pocket Gamer](https://www.pocketgamer.com/cut-the-rope/cut-the-rope-gets-valentines-update-with-25-new-levels-and-split-candy-gameplay)).
- **The box's name and its mechanic are announced together** (the same articles).

**Pinfold takes:** a world is a place and one idea, announced together: "World 5, …: …".

### Angry Birds 2 (Rovio)

- **Chapters come with their own bosses.** One update added "two new chapters called Hamazonas
  and Copacabacon, which include a total of 40 new levels as well as 6 new boss pigs"
  ([Android Headlines, September 2016](https://www.androidheadlines.com/2016/09/rovio-launches-angry-birds-2-update-2-new-chapters.html)).
  The first update added one 20-level chapter
  ([Pocket Gamer](https://www.pocketgamer.com/angry-birds-2/angry-birds-2-gets-its-first-update-with-20-new-pigsyland-levels)).
- **A boss is beaten with the level, not by luck:** "the player must use the level environment to
  deplete the boss' health bar" ([Wikipedia](https://en.wikipedia.org/wiki/Angry_Birds_2)).

**Pinfold takes:** every world ends with a boss of its own, with a face, a rule announced before the
first move, and a way in that the level note gives.

### Monument Valley: Forgotten Shores (ustwo)

- **The expansion has "its own difficulty curve"** instead of carrying on from the end of the game.
  The studio meant it to widen the game rather than add length, with "about 80 percent" new
  concepts ([Kill Screen, November 2014](https://killscreen.com/forgotten-shores)).
- **Reviewers judged it by its music and pictures:** "transportive music and wondrous
  dreamscapes" ([Gamezebo, November 2014](https://www.gamezebo.com/reviews/monument-valley-forgotten-shores-review-grains-of-sand/)).
- **Paying for it drew one-star reviews** over its $2 price, whatever its content
  ([TechCrunch, November 2014](https://techcrunch.com/2014/11/13/monument-valley-forgotten-shores-review/amp/)).

**Pinfold takes:** a world after the launch opens below the last boss and climbs again. Its
pictures keep the four inks and its music the shared rules (`sound.md`). Worlds are never sold
(decision 0004).

### Retiring an item players own: Hearthstone (Blizzard)

Not a puzzle game, but the clearest case found of retiring something players own. When a card
moved to the Hall of Fame and left the main format, "the full dust value of the card … was
automatically given to the player when they next logged in", and the card stayed in the collection
([Hearthstone wiki, "Dust refunds"](https://hearthstone.wiki.gg/wiki/Dust_refunds)). No such
case from a puzzle game was found: Candy Crush, Two Dots and Royal Match keep their booster sets.

**Pinfold takes:** a retired booster never just vanishes from a player who owns it. They keep it
where it can still be used, or get its worth back in another kind, as its decision says.

### In short

| Question | What the games do | What Pinfold does |
| --- | --- | --- |
| How difficulty rises | Varies rather than only climbs; hard levels short; bots before release, player data after (Candy Crush); an expansion with its own curve (Monument Valley) | A saw-tooth in each world; each world opens below the last boss; the bench first, then real pass rates |
| New mechanics and bosses | One new thing per chapter, matching its theme, first met where it is the way through (Two Dots, Cut the Rope); a boss per chapter (Angry Birds 2) | One idea per world; its first level cannot be passed without it; a boss with a rule and a face |
| Boosters | The set stays; novelty comes on the board (Royal Match, Two Dots); a booster change shifts old levels (Candy Crush) | Five boosters, five slots; a new or retired booster is a decision; any booster change re-runs the bench |
| Art and music | Each chapter's obstacle matches its theme, and menus, levels and music hold together (Two Dots); an expansion is judged by its music and pictures (Monument Valley) | Four inks, Notebook doodles, the music rules and budget |
| Store and "what's new" | Names the update's one new thing, in the game's words (Royal Match, Cut the Rope) | The world, its idea and its boss, in under 500 characters |

## Stage 1: research

**Card:** D, "World N: research and brief" (D-50 for World 5). Labels `agent` and `human`.

**Inputs:** the player data in Analytics; `world-1.md` to the last world's doc, `difficulty.md`,
`rocks-and-pearls.md`; `money.md`; the motion move table, `sound.md`, `illustrations.md`; the
research above.

### The questions

**1. What did players do in the worlds before?** From Google Analytics
([`docs/release.md`, Analytics](../release.md#analytics)), for every level:

- the pass rate: `level_end` with `success` 1, divided by every `level_end` of that `level_name`;
- the stars of passed games (`level_end`, `stars`);
- `booster_used` per booster and per level: which boosters players use, and where;
- where players stop: a funnel by `level_number` (at most 10 steps a funnel, so several funnels
  cover the campaign), and the last level each world's players start.

Explorations look back only 2 months (decision 0033). Copy the numbers into the brief: it is the
only record that lasts. Compare each level's pass rate with the average stand-in's in
`difficulty.md`. The gap says how far the bench is from real players, world by world. Levels that
players fail far more than the bench predicts, or where many stop, get their own card (G); the new
world does not change them.

**2. The difficulty curve.** The rules every world has kept:

- **A saw-tooth.** Whole games at levels 6, 12 and 18, harder than the puzzles around them; the
  boss at 20. From World 2 on, levels 3, 6, 9, 12, 15 and 18 are the hard ones, and the two after
  each are easier (README, "Campaign").
- **Each world opens below the last boss.** Its first whole game is easier than the boss before.
- **Puzzles get harder from world to world** through more hard puzzles: an answer three moves deep
  whose first move is not the one that looks natural (`difficulty.md`, "What the curve shows").
- **Walls are rare and deliberate.** The average stand-in passes a wall in under 20% of games. A
  wall's note starts `Wall:`, and no world has two in a row.
- **The computer is the steady step** from 1-14 on. Difficulty comes from the boards, the missions,
  the dot budgets and the boss rules, not a stronger computer.

The brief sets World N's targets from the data: the share the average stand-in should pass in each
whole game and the boss, and how many hard puzzles. Players who reach World N are the game's
strongest, but the curve need not start higher: Candy Crush varies difficulty, and Monument
Valley's expansion started a curve of its own. The Kraken (14% for the average stand-in) is
already a wall. The next boss need not be harder on the bench; real pass rates on 4-20 decide.

**3. The new idea.** One per world: a mission type, a board shape, a special point, or a booster
(decision 0028). So far: the rules and the first capture (World 1); survive and rescue, and the
wall (World 2); holes and round boards, the bomb and the double dot (World 3); rocks and pearls
(World 4). A new idea:

- **keeps the core rules.** Dots go on points, and a ring captures what it closes. A special point
  changes where dots may go or what a capture is worth, as rocks and pearls do (README, "Board
  shapes and special points"). Board touches never sit under the points (decision 0028).
- **can be played by the engine everywhere:** the computer, the hint, the solver, the bench and
  replays, by the same rule;
- **can be drawn in every theme,** light and dark, and in high contrast, and passes the
  colour-blind checks ([`pieces.md`](pieces.md));
- **has one name,** the same on the level card, in How to play, in the level note and in the
  capture's words (`rocks-and-pearls.md`, "The words");
- **has a first meeting:** a level the player cannot pass without it, with one step that says
  what it does, then levels that use it, then levels that test it (`rocks-and-pearls.md`, "How
  other games teach a new tile").

**4. The boss.** Each boss bends one rule, and each is the hardest whole game of its world:

| World | Boss | Rule | Average stand-in passes |
| --- | --- | --- | ---: |
| 1 | Ink Bottle | A double move every 5th turn | 35% |
| 2 | Mole | Every 5th turn, and 1 dot more | 28% |
| 3 | Comet | Every 4th turn, and 2 dots more | 23% |
| 4 | Kraken | Two dots every turn, one in each half | 14% (a wall) |

The engine has three rules: `double move every N turns`, `two groups at once`, and
`fortress of N dots`, which no level uses yet. A new rule is engine work (as G-05), a countdown
above the board (A-28), and a moment when the face attacks (V-24, V-29). Every turn of two takes
one dot from the budget; the second is extra (decision 0039). The puzzle checker leaves boss
levels out, so the bench is their only check. The boss's face follows prompts 12 to 14: one
creature, three moods, a red crown that slips off when it is beaten, and two of something when it
attacks.

**5. Boosters.** Five, all in the campaign only, earned and never sold (decisions 0006, 0023). The
tool bar holds five, and the level card shows three to five in one row (A-29). So:

- **A world can use the five as they are.** World 4 adds none. The brief says which missions allow
  which boosters, as each world doc's "How the levels are built" does.
- **A new booster needs a slot.** A sixth means new design for the tool bar and the level card
  (as D-33 did for five), or retiring one. Either is a decision card (X).
- **Retiring a booster** is a decision card that says what happens to:
  - **players who own it.** Chests give boosters that stay until used (decision 0027). Their own
    boosters show only on levels that allow the kind, so a retired kind would sit unusable. The
    decision says whether the old levels keep allowing it, or what it becomes.
  - **the chests.** Each choice must be a kind the next levels allow (decision 0038).
  - **levels that allow it,** and their stars: `boosters 2 3` counts the allowance (decision 0040).
  - **the ad's booster,** chosen from the kinds a level allows (`Level.adBooster`).
  - **old records.** A level record with the booster must still replay (`cli log-check`).
  - **Analytics.** `booster_used` keeps its old values, and a new kind is a new value, which changes
    the privacy answers only if it is a new parameter.
- **Any booster change re-runs `cli bench levels 200` over every world,** as Candy Crush's Fish
  showed. The stand-ins never use boosters, but survive levels count them for stars.

**6. A theme with the world?** Worlds and themes are separate (decision 0028): a world never changes
the pieces, rings, fills or board sounds, and no world shares a theme's name. A new theme is its
own set of cards (theme page, board sounds, canvas, motion, colour-blind checks, `Cosmetic` and
`money.md` with its price and its star count). It may come out in the same release as a world, but
it is never needed for one. The brief says yes or no.

**7. The daily puzzle.** It belongs to no world. It has no holes or special points (`holes: none`),
and its puzzles ship a year at a time and never change once shipped (README, "Daily puzzle"). A
world's idea in the daily puzzle is a decision of its own, and changes only years not yet shipped.
The daily puzzle plays the music of the world the player is in, so it gets the new track by itself.

**8. Players who finished the last world.** Their saved progress keeps each level's stars and
spent boosters by its code (`4-20`), so a new world changes nothing they have. So:

- **Never renumber or rename a shipped level's code**, and never remove one. A change to a shipped
  level is its own card: a saved game of that level replays against the file as it is now.
- **At the end of the path,** the map says that more worlds are coming. After the update, the
  path goes on into World N.
- **World N opens** for a player who has passed the last boss and has its star count. A player who
  has too few sees the stars needed, as for any world (decision 0022). The star count is about 4
  stars for every 3 levels before the world: 100 for World 5, after 75 levels.
- **The chests go on:** one after every 10th level of the campaign. World 5's levels are 76 to 95,
  so its chests follow 5-5 and 5-15. The chest after 4-15 then reaches to 5-5 (decision 0038),
  and `ChestTest` checks it again.
- **Analytics' `level_number`** goes on from the last world: 5-1 is 76.
- **How they learn a new world is here:** the game shows it by itself, once
  ([`world-news.md`](world-news.md)). A player who passed the last boss sees it on the first map
  after the update: an open world's page turns in with its title and sound, and a world that still
  needs stars gets "new!" beside its name. Everyone else meets it after its boss, or after the
  replay that earns its stars. There is no phone notification.
- **Their title:** X-19 decides how titles grow with each new world, and adds its step to this
  page.

### Outputs

- **The brief in `docs/design/world-N.md`:** the data and what it says about the curve; the
  world's name and star count; its idea and how it is first met; the boss and its rule; the
  difficulty targets; which boosters each kind of level allows; the shop list's prompts in outline;
  yes or no to a theme; and every part of [What a world is made of](#what-a-world-is-made-of),
  or why a part doesn't apply. Two or three options first; the owner picks one.
- **A decision card (X)** for each booster to add or retire, each rule to change, and the daily
  puzzle if the idea goes there.
- **The tracking card** from the "New world" template, and the task cards it lists, in the
  "10 Worlds" milestone. Each card lists its stage of this page under "Design inputs".

### Checks

- The brief has a pass rate for every level of the worlds before, and says how World N's curve
  follows from them.
- The brief covers every part of a world, or says why a part doesn't apply.
- The owner has picked an option.

## Stage 2: materials

**Cards:** V, "World N: prompts for the map page, the boss and the music"; then V, "World N: map
page and boss face from the owner's pictures"; and V, "World N: music". Labels `agent` and
`human`.

**Inputs:** the brief; `illustrations.md` ("The look of every picture", "Making the pictures",
prompts 10 to 14 as models); `sound.md` (Music, the prompts, "Choosing and saving"); the motion
move table; the asset register's prompt rules.

### The shop list

Everything the owner makes for a world. The prompts go into `illustrations.md` and `sound.md`
first, written by Claude and read by the owner.

| Item | Made with | The prompt | Files in the app | Move ([motion.md table](motion.md#a-map-that-comes-alive)) | Check |
| --- | --- | --- | --- | --- | --- |
| Map page: the world's doodles, 8 to 12 of them, taken from its level names | ChatGPT | `map-world-N-nature`, as prompt 10 | `map_world_N_nature_*.png`, light and dark | Each doodle its move: sway, bob, drift, twinkle, flap, hop, glide, tip or press. A kind that fits no move gets a new move in the table first | `MapPagesTest`; `make_pictures.py check` |
| Map page: the places on the path (the boss's stop, before and beaten; the start) | ChatGPT | `map-world-N-places`, as prompt 11 | `map_world_N_places_*.png` | The boss's stop is a level stop and never moves; the start picture has press | The same |
| The boss's face: smug, attacking, beaten | ChatGPT | `boss-world-N`, as prompts 12 to 14 | `boss_world_N_*.png`: 3 moods, light and dark, in each of the 3 themes (18 files) | None: the photo rocks when the face changes (V-36) | `FacesTest`; read at 48 dp |
| The world's music | Suno Pro | `music_<world>.wav`, with an alternative, under "Settings for every track" | `music_<world>.ogg` | – | `make_music.py --check`; the key; Shazam |
| Board touches: 3 or 4 line doodles | Code, not the owner | The list in `illustrations.md`, "Board touches" | `BoardTouches.kt` and the canvas's `TOUCHES` | None: they stay still | `BoardTouchesTest`; screenshot tests |

**How big.** World 4's materials add about 3.3 MB to the app: 1.8 MB of faces, 0.74 MB of map
pictures and 0.73 MB of music. Measure the download before and after (`bundletool get-size`) and
put both in the pull request. Google reports that each extra 6 MB costs about 1% of installs
(decision 0046).

### Steps

1. **Before any music,** the owner subscribes to Suno Pro: songs made on the free plan carry no
   commercial rights. On that day, before generating, save Suno's terms as PDF in
   [`docs/licences/`](../licences/README.md) if they changed since the last copy (`sound.md`,
   "Before the first track or sound").
2. **The owner makes each picture** in a new ChatGPT chat with the prompt as written, and rejects
   any with letters, a logo, a signature or a known character. Then **each track** in Suno: 2 to 4
   versions, no voice anywhere, no familiar melody, no Shazam match. Everything goes in the private
   sources repository, `~/school25-sources/pinfold/` (`illustrations.md`, "Making the pictures"; `sound.md`, "Handing the
   files over").
3. **Claude brings them in:** `make_pictures.py` cuts the sheets, makes the dark versions and the
   faces in each theme's inks, and adds the register rows. `make_music.py` cuts the loop within the
   budget (at most 90 s and 1.2 MB a track; 12 MB for all world tracks, past which the music moves
   to an asset pack, decision 0046). Every file gets its row in the asset register in the same pull
   request.
4. **A picture enters the app with the code that shows it:** an unused drawable fails lint. So the
   card that brings in the map pictures also adds the world's page to `MapPage.kt`, with each
   doodle's move, and the card that brings in the faces adds them to `Faces.kt`. The track goes
   into `Track.ofWorld` with its file.

### Outputs

The pictures and the track in the app, each with its row in `docs/assets.md`; the prompts in
`illustrations.md` and `sound.md`; the new doodles in the motion move table; any new licence copy.

### Checks

`:cli:test` (the asset register), `make_pictures.py check`, `make_music.py --check`,
`MapPagesTest`, `FacesTest`, `SoundsTest`. The owner listens to the track on a phone and looks at
the pictures.

## Stage 3: design

**Cards, in order:**

1. G, "World N: the new idea in the engine", when the idea is a new rule, point, mission or boss
   rule. It comes first: the solver and the bench check levels only once the engine plays the
   rule. It writes the rule into the README.
2. D, "World N: the new idea in the design": how it looks on the board in every theme, its words,
   its first meeting, the level card's line, How to play, and its rows in `motion.md` and
   `sound.md` if it moves or sounds. The model is `rocks-and-pearls.md` (D-37) with D-32.
3. G, "World N levels": the level files, `World.NAMES_AND_STARS`, `Chest.CHOICES`, `world-N.md`
   in full, and World N's section of `difficulty.md`.
4. D, "World N on the canvas": the frames `map-world-N` and `game-world-N`, the boss's level card,
   and a game with the new idea, light and dark, from `canvas/draw.py`, with the real pictures.

**Inputs:** the brief; the materials; `world-4.md` as the model; `difficulty.md`; the canvas
README; `game-screens.md`; the theme pages.

### The levels

A world after the first has 20 levels, built the way `world-4.md`'s "How the levels are built"
says:

- **1 and 2** meet the new idea, one part each. The first level cannot be passed without it, and
  its answer is short.
- **3 to 5,** then **7 to 11, 13 to 17 and 19,** are puzzles: capture, survive, rescue and target,
  each with an answer that works against any defence and one or two first moves that pass it
  (`solutions: few`). They give two spare moves. Survive levels give two boosters, plus Undo.
- **6, 12 and 18** are whole games with every booster the world uses, each harder than the last.
- **20** is the boss.
- **Every level** has Undo 1, star targets, and a one-line `note`; a wall's note starts `Wall:`.
- **The computer** is the steady step.
- **Names** come from the world's place, and the map page's doodles come from the names.

### Checks

- `./gradlew :engine:test :cli:test`: `CampaignTest`, `LevelFormatTest`, `ChestTest`, `StarsTest`,
  and a test that the first level of the idea passes only with it (as `RocksAndPearlsLevelsTest`).
- `cli check-levels`: every puzzle solved, with one or two first moves.
- `cli bench levels 200 N-1 … N-20`: the curve meets the brief's targets, every wall is noted, no
  two walls in a row. Its Markdown goes into `difficulty.md`.
- `cli bench spare 200` and `cli bench stars`: the star targets.
- `cli bench levels 40 border`: border-only play passes no level.
- After a rule change or a booster change: `cli bench levels 200` over every world.
- The owner looks at the canvas frames.

## Stage 4: build

**Cards, in order:**

1. A, "World N: the new idea in the app": the new point or rule on the board in every theme, the
   first meeting's step (`FirstMeetings.kt`), the level card's line, How to play, the level note's
   words. With screenshots beside the canvas frames.
2. A or V, "World N: the boss in the app", when the boss has a new rule: the countdown above the
   board and when the face attacks.
3. V, "World N: board touches": `BoardTouches.kt`, from the canvas's `TOUCHES`.
4. A, "World N: titles", as X-19 decides.
5. Q, "World N: play-test": the owner plays the world on a phone from the debug APK, light and
   dark, in each theme, and says which levels feel wrong. Each one becomes a G card.
6. R, "World N: release": the steps below.

**Inputs:** the canvas frames; the design docs from stage 3; `flows.md`; `motion.md`;
`sound.md`.

### The release

- **Store text** ([`docs/store/README.md`](../store/README.md)): the full description counts the
  levels and the worlds and names the bosses ("A campaign of 75 levels", "four worlds", "The Ink
  Bottle, the Mole, the Comet and the Kraken"). Update them. The listing's rules hold: no "new",
  "best" or other pressure words. A screenshot of the new world is the owner's choice; the images
  come from `docs/store/draw.py`.
- **"What's new"** in Play Console: at most 500 characters, and only to inform, never to promote
  or ask players to act ([Play Console help](https://support.google.com/googleplay/android-developer/answer/9859348)).
  One or two sentences: the world's name, its idea and its boss, in the game's own words.
- **Telling players** ([`world-news.md`](world-news.md)): the game opens a new world by itself,
  from `World.NAMES_AND_STARS`, so there is nothing to build for it. The play-test tries it on a
  phone: in the last release's debug APK, the developer menu's progress with every level passed,
  then the new debug APK installed over it (`adb install -r`, which keeps the progress). Once with
  the new world's stars (the page turns in, the title writes in, `sfx_world_open` plays, and not
  again on the next start), once without them ("new!" beside the locked world's name). The world's
  name fits the title note and the header on a 360 dp phone. No phone notification, and "What's
  new" stays the only word outside the game.
- **The version:** a minor number (`v1.1.0` after `v1.0.0`), as for anything big
  ([`docs/release.md`](../release.md#version-numbers)).
- **Size:** the download before and after, from `bundletool get-size`, in the release card.
- **Analytics and privacy:** the events need no change for a new world. A new event or parameter
  changes the privacy answers (`docs/release.md`, Privacy).
- **Credits:** a world's own pictures and music need no Credits entry. A new library does.

### Checks

The CI command; screenshots recorded in CI and looked at one by one (decision 0021); the
play-test; the release run's last step says "is out on the internal track".

## The checklist

The "New world" template copies this list. Each line names the card that does it.

**Stage 1: research**

- [ ] Analytics: pass rate, stars and `booster_used` for every level of the worlds before, and where players stop, copied into the brief
- [ ] Levels that players fail far more than the bench predicts have their own cards
- [ ] The brief in `world-N.md`: name, star count, idea, boss, curve targets, boosters, shop list, theme yes or no, every part of a world
- [ ] The owner has picked an option
- [ ] A decision card for each booster added or retired, each rule changed, and the daily puzzle if the idea goes there
- [ ] The task cards below exist in the "10 Worlds" milestone, each listing its stage of `new-world.md` in "Design inputs"

**Stage 2: materials**

- [ ] Prompts for the map page (nature, places), the boss's face and the music, in `illustrations.md` and `sound.md`
- [ ] Suno Pro subscribed before the first track; terms saved in `docs/licences/` if they changed
- [ ] Map page pictures in the app, on the page in `MapPage.kt`, each with its move from the motion table
- [ ] The boss's faces in the app, in every theme, in `Faces.kt`; they read at 48 dp
- [ ] The world's track in the app, in `Track.ofWorld`; `make_music.py --check` passes
- [ ] Every file has its row in `docs/assets.md`

**Stage 3: design**

- [ ] The new idea in the engine and the README (if it is a new rule)
- [ ] The new idea's design: its words, first meeting, look in every theme, level card line, How to play, motion and sound rows
- [ ] 20 level files; `World.NAMES_AND_STARS`; `Chest.CHOICES`
- [ ] `world-N.md` in full; World N in `difficulty.md` and in the README's campaign table
- [ ] `cli check-levels`, `cli bench levels`, `cli bench spare`, `cli bench stars` and the border bench pass
- [ ] Canvas frames: the map page, board touches, the boss's level card, a game with the new idea

**Stage 4: build**

- [ ] The new idea in the app: on the board, the first meeting, the level card, How to play, the level note
- [ ] The boss in the app: its countdown and when it attacks (if its rule is new)
- [ ] Board touches in `BoardTouches.kt`
- [ ] Titles, as X-19 decides
- [ ] Play-test on a phone by the owner
- [ ] Store text, "what's new" and the download size in the release card
- [ ] The world's opening tried on a phone, installed over the last release: with the stars (page, title, sound) and without ("new!")
- [ ] The release is tagged, and no release was tagged between the level files and this one
