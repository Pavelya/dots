# Difficulty curve

How hard each level of the campaign is, measured before people play it: three stand-in players,
a weak, an average and a strong one, play every level 200 times against the level's own
computer, which plays against the mission. This page has the share of games each one passes,
the stars they earn, the checks the curve must pass, and what stands out.

The stand-ins are computers, not people. The numbers say which levels are hard compared with
the others, not how a person will feel about them; the campaign play-tests (Q-04) say that.

## The stand-ins

Each stand-in plays like one strength step of the computer (README, "Strength steps") and, unlike
the computer, reads the level's mission. Before each move it looks a fixed number of its own
moves ahead:

| Stand-in | Plays like | Reads the mission |
| --- | --- | --- |
| Weak | the easy step: one move ahead, sees a ring two dots from closing | 1 move ahead |
| Average | the normal step: checks the answer to each move | 2 moves ahead |
| Strong | the hard step: three moves ahead, the whole board | 3 moves ahead |

Reading the mission means, in a puzzle (capture, survive, rescue, target):

- If it sees a way to pass the mission within that many moves whatever the computer does, it
  plays it.
- In "survive" and "rescue", it does not play a move that lets the computer fail the mission
  within that many moves.
- In "capture" and "target", it does not play a move after which the computer's reply puts the
  mission out of reach, for example by letting the target run to the border.
- Otherwise it plays its step's move.

In whole games it plays its step's move. The puzzle solver does the reading
(`Solver.lookAhead`), with a fixed budget of positions per move, so a run gives the same numbers
on every machine.

The stand-ins never use boosters and never play a level twice. A person who fails a puzzle
usually tries again, now knowing where the computer runs.

## Running it

```sh
./gradlew :cli:installDist
cli/build/install/cli/bin/cli bench levels 200            # every level; about 10 minutes on 8 cores
cli/build/install/cli/bin/cli bench levels 200 3-20 4-20  # only these levels
cli/build/install/cli/bin/cli bench spare 200             # the levels with stars for moves or dots to spare; about 5 minutes
```

`bench levels` prints the table, the charts below and the checks, as Markdown for this page.
`bench spare` prints the table in "Stars for moves to spare".

## The checks

- **A wall** is a level the average stand-in passes in under 20% of its games. Every wall must
  be deliberate: its level file's `note` starts with `Wall:`, saying why.
- **No world has two walls in a row.**

The bench prints both checks and whether they pass. Today both pass. The walls are 2-10 Rose
Bush (20 of 200), 3-13 Reflection (0 of 200) and 4-20 Kraken (27 of 200), all noted. No two
walls are next to each other.

## What the curve shows

**Whole games get harder through each world and across the worlds.** The share of games the
average stand-in passes:

| World | First whole game | Second | Third | Boss |
| --- | ---: | ---: | ---: | ---: |
| 1 | 1-11: 78%, then 1-12: 95% | 1-13: 69% | 1-14: 71% | 1-15: 35% |
| 2 | 2-6: 76% | 2-12: 65% | 2-18: 41% | 2-20: 28% |
| 3 | 3-6: 71% | 3-12: 42% | 3-18: 54% | 3-20: 23% |
| 4 | 4-6: 65% | 4-12: 59% | 4-18: 26% | 4-20: 14% |

- Each world opens easier than the boss before it, then climbs. One step goes the other way:
  3-18 is easier than 3-12.
- The bosses get harder from World 1 to World 4, and each is the hardest whole game of its world:
  the average stand-in passes 35%, 28%, 23% and 14% of their games, the weak one 32%, 21%, 17%
  and 8%. Their rules grow: a double move every 5th turn on 1-15; every 5th turn and a dot more
  than the player on the Mole (2-20); every 4th turn and two dots more on the Comet (3-20); two
  dots every turn on the Kraken (4-20), the hardest of the campaign and a noted wall.
- The strong stand-in passes most whole games of Worlds 1 to 3 (70% to 99%) and the last ones of
  World 4 less often (56% for Reef). It passes 76%, 52%, 53% and 32% of the bosses' games;
  for it, the Mole and the Comet are equally hard.

**The computer's steps on the ladder (decision 0003).** The beginner plays 1-1 to 1-3, the easy
step 1-4 to 1-13 and the steady step 1-14 to 4-20. The steady step carries most of the
campaign; the whole games get harder through fewer dots for the player, head starts and faster
boss rules, not a stronger computer. The curve above shows that this is
enough to make them climb. The normal step is too strong even for the last boss: with it, the
average stand-in passes 2% of Kraken games. Where each step sits stays as it is until the
play-tests (Q-04) say otherwise.

**Puzzles get harder from world to world.** The mean share of games passed over each world's
puzzles (every level that is not a whole game):

| World | Puzzles | Passed, weak | Passed, average | Passed, strong |
| --- | ---: | ---: | ---: | ---: |
| 1 | 10 | 84.9% | 94.4% | 99.6% |
| 2 | 16 | 80.8% | 89.3% | 100.0% |
| 3 | 16 | 69.1% | 85.9% | 100.0% |
| 4 | 16 | 54.9% | 81.9% | 100.0% |

- **The climb comes from the hard puzzles,** and each world has more of them: for the average
  stand-in, 2-10 and 2-13 in World 2; 3-8, 3-13 and 3-17 in World 3; 4-4, 4-5, 4-15, 4-17
  and 4-19 in World 4. Each answer is three moves deep, one more than the average stand-in reads,
  and its first move is not the one its step would play: a quiet move away from the capture, or
  a move beyond a rock while one next to the dot looks right. In 4-17 a second fight at the top
  draws the eye. Only one first move passes each of them (`cli check-levels`).
- **The strong stand-in passes every puzzle of Worlds 2 to 4,** because it reads three moves
  ahead. The hard puzzles ask for depth, not luck.
- **Survive and rescue puzzles are passed every time by all three,** although the computer plays
  against the mission (README, "Playing for the mission"). To fail a player who reads the
  mission, the computer has to set up a capture the player cannot see coming, and the steady
  step, which plays them, thinks only two moves ahead. Even HARD as the computer failed the weak
  stand-in in only 1 of 460 survive and rescue games (20 games of each level). They are the easy
  steps between the hard puzzles.

**Stars.** In a puzzle, a stand-in that passes nearly always finds the shortest answer, so it
earns three stars; a person will often take a longer way ("Stars for moves to spare"). In whole games the average stand-in
earns 0.2 to 1.6 stars a game, and the strong one 0.5 to 2.5; the bosses give the fewest.

## Outliers

- **2-10 Rose Bush (average 10%) and 3-13 Reflection (average 0%) are walls.** Each has one
  first move that passes, a quiet one three moves before the ring closes; the strong stand-in,
  which reads three moves ahead, passes every game. Both levels offer a booster the stand-ins do
  not use (a wall in 2-10, a double dot in 3-13). They are noted as walls; if the play-tests find
  them too hard, give them an answer the player can read in two moves.
- **2-13 Greenhouse (average 33%)** is hard on purpose: its note says the block right next to the
  marked dot fails.
- **The Mole (2-20) and the Comet (3-20) are set by their double move, not their dots.** The
  second dot of a turn of two is extra (decision 0039), so a boss places a dot more for each
  double move. With a double move every 4th turn the Mole is a wall whatever the dots on either
  side (the average stand-in passes at most 16% of games); with one every 3rd turn so is the
  Comet (at most 13%). Every 5th turn and every 4th bring them to 28% and 23%. Removing their
  head start makes them harder, not easier.
- **4-20 Kraken (average 14%) is a noted wall.** Two dots every turn give it 60 dots to the
  player's 30, and no setting that keeps them brings it to 20%: the steady step gives 14%, the
  easy step 9%, the normal step 2%; fewer dots each, no head start, a head start for the player,
  or a double move every 2nd turn in place of the two halves do not help. Its note gives the way
  in: in the half where the player plays, it has only one dot a turn. The strong stand-in passes
  32% of games.
- **1-3 First Capture** is passed a little less often by the average and strong stand-ins (95%
  and 96%) than by the weak one (99%). Its mission has 8 moves, more than the puzzle solver reads, so all
  three play their step's moves. Why the deeper steps do worse here is not known; it matters
  little, because in the game the tutorial guides this level (A-06).
- **1-11 First Game** is passed by the strong stand-in in only 78% of games, less than the harder
  1-12. On a 9x9 board with 10 dots each, many games end level, and a draw does not pass.
- **1-4 Door** is passed by the weak stand-in in only 12% of games. The check is for the average
  stand-in, which passes it every time.

## Stars for moves to spare

40 levels give stars for moves or dots to spare (`stars: moves`). The 22 "capture N in M moves"
levels count the moves left of M. The 5 rescue and 13 target levels count the dots the player has
not placed. Each asks for 1 to spare for two stars and 2 for three, except 1-3 (4 and 6).

The columns, from `cli bench spare 200`:

- **Moves:** what the mission allows: M in "capture N in M moves", else the player's dots.
- **2 stars, 3 stars:** the most moves a pass may use to earn them.
- **Shortest:** the fewest moves that pass against the best defence (`check-levels`). The solver
  reads 5 moves, so 1-3 (8 moves) has none.
- **First moves:** how many first moves pass against the best defence: at all, within the
  two-star moves and within the three-star moves. "3+" means at least 3 within the 5 moves the
  solver reads.
- **Weak 2, Weak 3, Average 2, Average 3:** the share of games in which the weak and the average
  stand-in earn exactly two and exactly three stars, against the level's own computer.
- **Average uses:** the moves the average stand-in's passes use most often.
- **Plain 1 star:** the share of games passed with one star by someone who plays like the normal
  step, as the average stand-in does, but never reads the mission: a player who plays good Dots
  without knowing what the mission asks.

| Level | Name | Mission | Moves | 2 stars | 3 stars | Shortest | First moves | Within 2 stars | Within 3 stars | Weak 2 | Weak 3 | Average 2 | Average 3 | Average uses | Plain 1 star |
| --- | --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 1-1 | First Dot | capture 1 in 3 moves | 3 | 2 | 1 | 1 | 1 | 1 | 1 | 0% | 100% | 0% | 100% | 1 | 0% |
| 1-2 | Two Rings | capture 1 in 4 moves | 4 | 3 | 2 | 2 | 3 | 1 | 1 | 0% | 100% | 0% | 100% | 2 | 0% |
| 1-3 | First Capture | capture 1 in 8 moves | 8 | 4 | 2 | - | - | - | - | 2% | 96% | 29% | 48% | 2 | 19% |
| 1-4 | Door | capture 2 in 4 moves | 4 | 3 | 2 | 2 | 1 | 1 | 1 | 0% | 12% | 0% | 100% | 2 | 0% |
| 1-5 | Edge | capture 2 in 5 moves | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 0% | 100% | 0% | 100% | 3 | 0% |
| 1-6 | Marked Dot | target d4 | 4 | 3 | 2 | 2 | 1 | 1 | 1 | 0% | 100% | 0% | 100% | 2 | 1% |
| 1-7 | Chase | capture 2 in 5 moves | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 4% | 72% | 0% | 99% | 3 | 3% |
| 1-8 | Cut | target d5 | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 6% | 84% | 0% | 100% | 2 | 2% |
| 1-9 | Three in a Row | capture 3 in 5 moves | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 3% | 66% | 0% | 71% | 3 | 6% |
| 1-10 | Long Chase | target f4 | 6 | 5 | 4 | 4 | 3+ | 3 | 1 | 5% | 89% | 4% | 74% | 3 | 1% |
| 2-2 | Path Home | rescue b4 | 3 | 2 | 1 | 1 | 1 | 1 | 1 | 0% | 100% | 0% | 100% | 1 | 0% |
| 2-4 | Ladybug | target e4 | 4 | 3 | 2 | 2 | 1 | 1 | 1 | 0% | 7% | 0% | 100% | 2 | 0% |
| 2-5 | Fence Line | rescue c3 | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 54% | 0% | 0% | 100% | 3 | 62% |
| 2-8 | Seedling | capture 1 in 4 moves | 4 | 3 | 2 | 2 | 1 | 1 | 1 | 51% | 9% | 0% | 100% | 2 | 4% |
| 2-9 | Side Step | rescue d5 | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 13% | 28% | 0% | 100% | 3 | 100% |
| 2-10 | Rose Bush | target d4 | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 0% | 0% | 8% | 0% | 4 | 0% |
| 2-13 | Greenhouse | target g6 | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 6% | 17% | 7% | 17% | 3 | 1% |
| 2-14 | Stepping Stone | rescue c4 | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 12% | 28% | 0% | 100% | 3 | 100% |
| 2-16 | Tulips | target e6 | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 2% | 93% | 0% | 86% | 3 | 1% |
| 2-17 | Garden Gate | rescue d3 | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 32% | 0% | 0% | 100% | 3 | 93% |
| 3-2 | Shoreline | target e3 | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 0% | 100% | 0% | 100% | 3 | 29% |
| 3-4 | Crescent | capture 2 in 4 moves | 4 | 3 | 2 | 2 | 1 | 1 | 1 | 0% | 100% | 0% | 100% | 2 | 0% |
| 3-8 | Owl | target f6 | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 0% | 0% | 1% | 45% | 3 | 2% |
| 3-9 | Crater Rim | capture 2 in 5 moves | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 0% | 16% | 0% | 100% | 3 | 2% |
| 3-10 | Telescope | capture 1 in 4 moves | 4 | 3 | 2 | 2 | 1 | 1 | 1 | 0% | 9% | 0% | 100% | 2 | 14% |
| 3-13 | Reflection | target f3 | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 0% | 0% | 0% | 0% | - | 0% |
| 3-14 | Pole Star | capture 1 in 4 moves | 4 | 3 | 2 | 2 | 1 | 1 | 1 | 54% | 12% | 0% | 100% | 2 | 1% |
| 3-17 | Dusk | target d4 | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 0% | 0% | 0% | 28% | 3 | 2% |
| 3-19 | Stargazer | capture 1 in 4 moves | 4 | 3 | 2 | 2 | 1 | 1 | 1 | 0% | 100% | 0% | 100% | 2 | 0% |
| 4-1 | Rocks | capture 1 in 4 moves | 4 | 3 | 2 | 2 | 1 | 1 | 1 | 34% | 0% | 0% | 100% | 2 | 5% |
| 4-2 | Oyster | capture 3 in 4 moves | 4 | 3 | 2 | 2 | 1 | 1 | 1 | 0% | 6% | 0% | 100% | 2 | 23% |
| 4-4 | Anchor | target c5 | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 0% | 48% | 0% | 50% | 3 | 2% |
| 4-5 | Rock Pool | capture 2 in 5 moves | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 0% | 14% | 0% | 41% | 3 | 1% |
| 4-8 | Coral | capture 2 in 4 moves | 4 | 3 | 2 | 2 | 1 | 1 | 1 | 0% | 27% | 0% | 100% | 2 | 0% |
| 4-9 | Shipwreck | capture 2 in 5 moves | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 0% | 21% | 0% | 100% | 3 | 0% |
| 4-10 | Harbour | capture 1 in 4 moves | 4 | 3 | 2 | 2 | 1 | 1 | 1 | 0% | 100% | 0% | 100% | 2 | 0% |
| 4-13 | Starfish | capture 1 in 4 moves | 4 | 3 | 2 | 2 | 1 | 1 | 1 | 0% | 28% | 0% | 100% | 2 | 0% |
| 4-15 | Whirlpool | capture 1 in 5 moves | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 0% | 2% | 1% | 18% | 3 | 2% |
| 4-17 | Driftwood | target e6 | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 0% | 0% | 0% | 38% | 3 | 7% |
| 4-19 | Cove | capture 1 in 5 moves | 5 | 4 | 3 | 3 | 1 | 1 | 1 | 0% | 14% | 0% | 49% | 3 | 0% |

**Three stars are the shortest answer.** On every level the solver reads, the three-star limit is
the shortest pass against the best defence, and two stars allow one move more. No target is out of
reach.

**One first move.** On 37 of the 39 levels the solver reads, only one first move passes against the
best defence; 1-2 and 1-10 have 3 or more. Against that defence a wrong first move fails the level
rather than costing a star.

**The stand-ins earn three stars or none.** They read the mission, so once they see the pass they
play the quickest one. The average stand-in earns two stars in at most 8% of the games on any
level. The weak one earns two stars in more games on three capture levels, 2-8 Seedling (51%),
3-14 Pole Star (54%) and 4-1 Rocks (34%), and on two rescues, 2-5 Fence Line (54%) and 2-17
Garden Gate (32%). It reads one move ahead, so once the computer has blocked the first way to
the edge it does not see the move that threatens two ways out at once.

**On two levels the level's own computer gives way a move early:** 1-8 Cut and 1-10 Long Chase,
whose passes use 2 and 3 moves, one fewer than the shortest answer. Both are played by the easy
computer of World 1, which reads one move ahead; `world-1.md` says why that is fine there. In a
rescue the computer always weighs the points where one more dot would join the dot to the edge
(`Goal.decisive`), and blocks them, so the rescues' passes use the shortest answer's moves.

**A rescue also passes when the dots run out.** The mission passes if the circled dot has not been
captured when both sides have placed all their dots, and such a pass has no dots to spare: one
star. A player who keeps the dot alive without joining it to the edge by a straight line of dots
earns just that. Plain play passes 2-9 and 2-14 with one star in every game, 2-17 in 93% and 2-5
in 62%, the rest with two stars, and never with three (`cli bench stars 200 normal 2-5 2-9 2-14
2-17`). 2-2 Path Home does not show it: its only way to stop the capture is the point on the edge.

**2-5 Fence Line.** Every first move but b3 loses at once: the computer plays b3 and closes the
ring round c3. After b3 the computer blocks a3, which would join the dot to the edge. Then only
b2 earns three stars: it threatens both a2 and b1, the computer can block only one, and the other
saves the dot with 2 dots to spare. a2 and b1, which head straight for the corner, earn one star:
the computer cuts at b2, the dot can no longer reach the edge, and the level passes only when the
dots run out. A player who has not learned that a dot is saved by a straight line of dots to the
edge passes 2-5 with one or two stars.

## Limits

- **Noise.** With 200 games, a share near 50% is known to within about 7 points either way (95%
  of the time), one near 20% or 80% to within about 6. Two levels closer than that may be equally
  hard.
- **The hard puzzles of Worlds 3 and 4 are tuned against the stand-ins:** each board is set so
  that the stand-in's own step prefers a wrong first move. Whether that move tempts a person too
  is for the play-tests (Q-04).
- **The hard puzzles move when the computer reads threats differently,** because the stand-ins
  play like the computer's steps and a new threat changes their first move. One dot can decide
  it: if the computer's group in 3-8 Owl touched the lake, its marked dot would hang off a safe
  group by a diagonal step only, the average stand-in would attack it from the side, and it
  would pass 14% of games instead of 46% (`world-3.md`, 3-8). 3-14 Pole Star had the same
  shape: with the computer's dot at b2 by the lake, the weak stand-in passed 1% of games; at b4,
  66%. After any change to how the computer plays, re-run the bench.
- **The stand-ins do not use boosters and do not retry,** so puzzles are harder for them than for
  a person who does both.

## Charts

Pass rate and average stars per level, world by world. Orange is the weak stand-in, blue the
average, green the strong; the grey line in the pass-rate charts is the 20% wall line. The x-axis
is the level number within the world.

### World 1

```mermaid
%%{init: {"themeVariables": {"xyChart": {"plotColorPalette": "#E69F00, #0072B2, #009E73, #999999"}}}}%%
xychart-beta
    title "World 1: games passed (%)"
    x-axis ["1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15"]
    y-axis "passed (%)" 0 --> 100
    line [100, 100, 99, 12, 100, 100, 80, 90, 73, 96, 73, 50, 54, 47, 32]
    line [100, 100, 95, 100, 100, 100, 100, 100, 71, 78, 78, 95, 69, 71, 35]
    line [100, 100, 96, 100, 100, 100, 100, 100, 100, 100, 78, 99, 70, 99, 76]
    line [20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20]
```

```mermaid
%%{init: {"themeVariables": {"xyChart": {"plotColorPalette": "#E69F00, #0072B2, #009E73, #999999"}}}}%%
xychart-beta
    title "World 1: average stars per game"
    x-axis ["1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15"]
    y-axis "stars" 0 --> 3
    line [3.00, 3.00, 2.93, 0.36, 3.00, 3.00, 2.28, 2.63, 2.08, 2.79, 1.10, 0.80, 0.89, 0.80, 0.53]
    line [3.00, 3.00, 2.20, 3.00, 3.00, 3.00, 2.98, 3.00, 2.13, 2.30, 1.03, 1.58, 0.99, 1.10, 0.49]
    line [3.00, 3.00, 2.22, 3.00, 3.00, 3.00, 3.00, 3.00, 3.00, 3.00, 1.27, 2.20, 1.43, 2.34, 1.38]
```

### World 2

```mermaid
%%{init: {"themeVariables": {"xyChart": {"plotColorPalette": "#E69F00, #0072B2, #009E73, #999999"}}}}%%
xychart-beta
    title "World 2: games passed (%)"
    x-axis ["1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20"]
    y-axis "passed (%)" 0 --> 100
    line [100, 100, 100, 9, 100, 46, 100, 64, 100, 1, 100, 39, 26, 100, 100, 95, 100, 28, 100, 21]
    line [100, 100, 100, 100, 100, 76, 100, 100, 100, 10, 100, 65, 33, 100, 100, 86, 100, 41, 100, 28]
    line [100, 100, 100, 100, 100, 99, 100, 100, 100, 100, 100, 92, 100, 100, 100, 100, 100, 74, 100, 52]
    line [20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20]
```

```mermaid
%%{init: {"themeVariables": {"xyChart": {"plotColorPalette": "#E69F00, #0072B2, #009E73, #999999"}}}}%%
xychart-beta
    title "World 2: average stars per game"
    x-axis ["1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20"]
    y-axis "stars" 0 --> 3
    line [3.00, 3.00, 2.99, 0.23, 1.54, 0.83, 3.00, 1.32, 1.68, 0.01, 3.00, 0.73, 0.66, 1.67, 2.99, 2.82, 1.32, 0.48, 3.00, 0.32]
    line [3.00, 3.00, 3.00, 3.00, 3.00, 1.24, 3.00, 3.00, 3.00, 0.18, 3.00, 1.03, 0.74, 3.00, 3.00, 2.58, 3.00, 0.61, 3.00, 0.40]
    line [3.00, 3.00, 3.00, 3.00, 3.00, 2.49, 3.00, 3.00, 3.00, 3.00, 3.00, 1.99, 3.00, 3.00, 3.00, 3.00, 3.00, 1.57, 3.00, 0.89]
```

### World 3

```mermaid
%%{init: {"themeVariables": {"xyChart": {"plotColorPalette": "#E69F00, #0072B2, #009E73, #999999"}}}}%%
xychart-beta
    title "World 3: games passed (%)"
    x-axis ["1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20"]
    y-axis "passed (%)" 0 --> 100
    line [100, 100, 100, 100, 100, 38, 100, 2, 24, 16, 100, 28, 0, 66, 100, 100, 0, 21, 100, 17]
    line [100, 100, 100, 100, 100, 71, 100, 46, 100, 100, 100, 42, 0, 100, 100, 100, 29, 54, 100, 23]
    line [100, 100, 100, 100, 100, 97, 100, 100, 100, 100, 100, 74, 100, 100, 100, 100, 100, 80, 100, 53]
    line [20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20]
```

```mermaid
%%{init: {"themeVariables": {"xyChart": {"plotColorPalette": "#E69F00, #0072B2, #009E73, #999999"}}}}%%
xychart-beta
    title "World 3: average stars per game"
    x-axis ["1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20"]
    y-axis "stars" 0 --> 3
    line [3.00, 3.00, 3.00, 3.00, 3.00, 0.63, 3.00, 0.02, 0.55, 0.34, 3.00, 0.50, 0.00, 1.42, 3.00, 3.00, 0.00, 0.35, 3.00, 0.34]
    line [3.00, 3.00, 3.00, 3.00, 3.00, 1.22, 3.00, 1.36, 3.00, 3.00, 3.00, 0.58, 0.00, 3.00, 3.00, 3.00, 0.85, 0.95, 3.00, 0.38]
    line [3.00, 3.00, 3.00, 3.00, 3.00, 2.23, 3.00, 3.00, 3.00, 3.00, 3.00, 1.56, 3.00, 3.00, 3.00, 3.00, 3.00, 1.83, 3.00, 1.00]
```

### World 4

```mermaid
%%{init: {"themeVariables": {"xyChart": {"plotColorPalette": "#E69F00, #0072B2, #009E73, #999999"}}}}%%
xychart-beta
    title "World 4: games passed (%)"
    x-axis ["1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20"]
    y-axis "passed (%)" 0 --> 100
    line [100, 6, 100, 49, 21, 27, 100, 33, 22, 100, 100, 22, 33, 100, 2, 100, 0, 26, 14, 8]
    line [100, 100, 100, 50, 42, 65, 100, 100, 100, 100, 100, 59, 100, 100, 33, 100, 38, 26, 49, 14]
    line [100, 100, 100, 100, 100, 93, 100, 100, 100, 100, 100, 91, 100, 100, 100, 100, 100, 56, 100, 32]
    line [20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20, 20]
```

```mermaid
%%{init: {"themeVariables": {"xyChart": {"plotColorPalette": "#E69F00, #0072B2, #009E73, #999999"}}}}%%
xychart-beta
    title "World 4: average stars per game"
    x-axis ["1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20"]
    y-axis "stars" 0 --> 3
    line [1.34, 0.18, 3.00, 1.45, 0.49, 0.46, 3.00, 0.86, 0.64, 3.00, 3.00, 0.33, 0.88, 3.00, 0.05, 3.00, 0.00, 0.51, 0.41, 0.11]
    line [3.00, 3.00, 3.00, 1.50, 1.24, 1.03, 3.00, 3.00, 3.00, 3.00, 3.00, 0.83, 3.00, 3.00, 0.70, 3.00, 1.14, 0.44, 1.46, 0.17]
    line [3.00, 3.00, 3.00, 3.00, 3.00, 2.04, 3.00, 3.00, 3.00, 3.00, 3.00, 1.86, 3.00, 3.00, 3.00, 3.00, 3.00, 1.20, 3.00, 0.49]
```

## Every level

200 games per level for each stand-in. Passed: the share of games that passed the mission.
Stars: the average stars per game, a failed game counting 0.

| Level | Name | Mission | Computer | Passed, weak | Passed, average | Passed, strong | Stars, weak | Stars, average | Stars, strong |
| --- | --- | --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| 1-1 | First Dot | capture 1 in 3 moves | beginner | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 1-2 | Two Rings | capture 1 in 4 moves | beginner | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 1-3 | First Capture | capture 1 in 8 moves | beginner | 99% | 95% | 96% | 2.9 | 2.2 | 2.2 |
| 1-4 | Door | capture 2 in 4 moves | easy | 12% | 100% | 100% | 0.4 | 3.0 | 3.0 |
| 1-5 | Edge | capture 2 in 5 moves | easy | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 1-6 | Marked Dot | target d4 | easy | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 1-7 | Chase | capture 2 in 5 moves | easy | 80% | 100% | 100% | 2.3 | 3.0 | 3.0 |
| 1-8 | Cut | target d5 | easy | 90% | 100% | 100% | 2.6 | 3.0 | 3.0 |
| 1-9 | Three in a Row | capture 3 in 5 moves | easy | 73% | 71% | 100% | 2.1 | 2.1 | 3.0 |
| 1-10 | Long Chase | target f4 | easy | 96% | 78% | 100% | 2.8 | 2.3 | 3.0 |
| 1-11 | First Game | win | easy | 73% | 78% | 78% | 1.1 | 1.0 | 1.3 |
| 1-12 | Two Crosses | win | easy | 50% | 95% | 99% | 0.8 | 1.6 | 2.2 |
| 1-13 | Head Start | win | easy | 54% | 69% | 70% | 0.9 | 1.0 | 1.4 |
| 1-14 | Four Crosses | win | steady | 47% | 71% | 99% | 0.8 | 1.1 | 2.3 |
| 1-15 | Ink Bottle | win | steady | 32% | 35% | 76% | 0.5 | 0.5 | 1.4 |
| 2-1 | Weeds | survive 2 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 2-2 | Path Home | rescue b4 | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 2-3 | Snail | survive 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 2-4 | Ladybug | target e4 | steady | 9% | 100% | 100% | 0.2 | 3.0 | 3.0 |
| 2-5 | Fence Line | rescue c3 | steady | 100% | 100% | 100% | 1.5 | 3.0 | 3.0 |
| 2-6 | Flower Beds | win | steady | 46% | 76% | 99% | 0.8 | 1.2 | 2.5 |
| 2-7 | Bramble | survive 3 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 2-8 | Seedling | capture 1 in 4 moves | steady | 64% | 100% | 100% | 1.3 | 3.0 | 3.0 |
| 2-9 | Side Step | rescue d5 | steady | 100% | 100% | 100% | 1.7 | 3.0 | 3.0 |
| 2-10 | Rose Bush | target d4 | steady | 1% | 10% | 100% | 0.0 | 0.2 | 3.0 |
| 2-11 | Watering Can | survive 3 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 2-12 | Hedge | win | steady | 39% | 65% | 92% | 0.7 | 1.0 | 2.0 |
| 2-13 | Greenhouse | target g6 | steady | 26% | 33% | 100% | 0.7 | 0.7 | 3.0 |
| 2-14 | Stepping Stone | rescue c4 | steady | 100% | 100% | 100% | 1.7 | 3.0 | 3.0 |
| 2-15 | Thorns | survive 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 2-16 | Tulips | target e6 | steady | 95% | 86% | 100% | 2.8 | 2.6 | 3.0 |
| 2-17 | Garden Gate | rescue d3 | steady | 100% | 100% | 100% | 1.3 | 3.0 | 3.0 |
| 2-18 | Few Seeds | win with 18 dots | steady | 28% | 41% | 74% | 0.5 | 0.6 | 1.6 |
| 2-19 | Trellis | survive 3 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 2-20 | Mole | win with 20 dots | steady | 21% | 28% | 52% | 0.3 | 0.4 | 0.9 |
| 3-1 | Lake Shore | survive 3 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 3-2 | Shoreline | target e3 | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 3-3 | Night Swim | survive 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 3-4 | Crescent | capture 2 in 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 3-5 | Lantern | survive 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 3-6 | Full Moon | win | steady | 38% | 71% | 97% | 0.6 | 1.2 | 2.2 |
| 3-7 | Fireflies | survive 3 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 3-8 | Owl | target f6 | steady | 2% | 46% | 100% | 0.0 | 1.4 | 3.0 |
| 3-9 | Crater Rim | capture 2 in 5 moves | steady | 24% | 100% | 100% | 0.5 | 3.0 | 3.0 |
| 3-10 | Telescope | capture 1 in 4 moves | steady | 16% | 100% | 100% | 0.3 | 3.0 | 3.0 |
| 3-11 | Shooting Star | survive 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 3-12 | Crater | win with 20 dots | steady | 28% | 42% | 74% | 0.5 | 0.6 | 1.6 |
| 3-13 | Reflection | target f3 | steady | 0% | 0% | 100% | 0.0 | 0.0 | 3.0 |
| 3-14 | Pole Star | capture 1 in 4 moves | steady | 66% | 100% | 100% | 1.4 | 3.0 | 3.0 |
| 3-15 | Black Pool | survive 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 3-16 | Moon Bay | survive 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 3-17 | Dusk | target d4 | steady | 0% | 29% | 100% | 0.0 | 0.9 | 3.0 |
| 3-18 | Twin Stars | win with 19 dots | steady | 21% | 54% | 80% | 0.3 | 0.9 | 1.8 |
| 3-19 | Stargazer | capture 1 in 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 3-20 | Comet | win with 23 dots | steady | 17% | 23% | 53% | 0.3 | 0.4 | 1.0 |
| 4-1 | Rocks | capture 1 in 4 moves | steady | 100% | 100% | 100% | 1.3 | 3.0 | 3.0 |
| 4-2 | Oyster | capture 3 in 4 moves | steady | 6% | 100% | 100% | 0.2 | 3.0 | 3.0 |
| 4-3 | Tide Pool | survive 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 4-4 | Anchor | target c5 | steady | 49% | 50% | 100% | 1.5 | 1.5 | 3.0 |
| 4-5 | Rock Pool | capture 2 in 5 moves | steady | 21% | 42% | 100% | 0.5 | 1.2 | 3.0 |
| 4-6 | Rocky Shore | win | steady | 27% | 65% | 93% | 0.5 | 1.0 | 2.0 |
| 4-7 | Seagull | survive 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 4-8 | Coral | capture 2 in 4 moves | steady | 33% | 100% | 100% | 0.9 | 3.0 | 3.0 |
| 4-9 | Shipwreck | capture 2 in 5 moves | steady | 22% | 100% | 100% | 0.6 | 3.0 | 3.0 |
| 4-10 | Harbour | capture 1 in 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 4-11 | Buoy | survive 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 4-12 | Pearls | win | steady | 22% | 59% | 91% | 0.3 | 0.8 | 1.9 |
| 4-13 | Starfish | capture 1 in 4 moves | steady | 33% | 100% | 100% | 0.9 | 3.0 | 3.0 |
| 4-14 | Lighthouse | survive 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 4-15 | Whirlpool | capture 1 in 5 moves | steady | 2% | 33% | 100% | 0.1 | 0.7 | 3.0 |
| 4-16 | Sandbar | survive 4 moves | steady | 100% | 100% | 100% | 3.0 | 3.0 | 3.0 |
| 4-17 | Driftwood | target e6 | steady | 0% | 38% | 100% | 0.0 | 1.1 | 3.0 |
| 4-18 | Reef | win with 19 dots | steady | 26% | 26% | 56% | 0.5 | 0.4 | 1.2 |
| 4-19 | Cove | capture 1 in 5 moves | steady | 14% | 49% | 100% | 0.4 | 1.5 | 3.0 |
| 4-20 | Kraken | win | steady | 8% | 14% | 32% | 0.1 | 0.2 | 0.5 |
