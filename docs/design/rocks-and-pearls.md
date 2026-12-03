# Teaching rocks and pearls

World 4 adds two special points: **rocks**, where no dot can go but a ring can pass over, and
**pearls**, where a captured dot counts as 2. This page says where a player meets them, why
pearls are unclear today, and how the game teaches both. The aim: a player who reaches World 4's
third level knows that a dot captured on a pearl counts as 2, and that a ring can pass over a rock.

The rules are in the README, [Board shapes and special points](../../README.md#board-shapes-and-special-points).
The levels are on [World 4](world-4.md). How rocks and pearls are drawn is on the
[Notebook theme](theme-notebook.md#holes-rocks-and-pearls).

## Where a player meets pearls today

Pearls are only in World 4: 13 of its 20 levels have them, from 4-2. The daily puzzle and free
play have none. In the order a player meets them:

| Place | What it shows today | Picture |
| --- | --- | --- |
| The map, World 4 | A shell with a pearl among the doodles. It is decoration and says nothing. | <img src="../../app/src/test/screenshots/map_world_4_page.png" width="140" alt="World 4's map page"> |
| The Level card | The board picture draws each pearl as a small dark circle. Holes have a line under the picture; rocks and pearls have none. | <img src="../../app/src/test/screenshots/level_card_holes_open.png" width="140" alt="Reef's Level card: a line for holes, none for rocks or pearls"> |
| The first level with pearls, 4-2 Oyster | A computer dot starts on a pearl, and the mission asks for 3 dots against the computer's 2: only capturing that dot passes it ([World 4](world-4.md#4-2-oyster)). Nothing on the screen says so yet. | |
| The level opening | The mission and the star targets. Nothing about the board's points. | <img src="../../app/src/test/screenshots/level_note_opening.png" width="140" alt="A level opening"> |
| The board | An empty Pencil circle with a small shine. Nothing on the board says what it is. | <img src="../../app/src/test/screenshots/game_reef.png" width="140" alt="Reef: four empty circles on the board"> |
| The level note | "**Pearls:** a dot captured on a pearl counts 2." The only place in the game that says it. The player has to tap the mission note to see it, on purpose, and nothing points them there. | <img src="../../app/src/test/screenshots/level_note_4_18.png" width="140" alt="Reef's level note with a line each for holes, rocks and pearls"> |
| A dot placed on a pearl | The piece sits inside the circle. Nothing else happens, for either side. | |
| The capture | "+N" counts the pearl: two dots, one on a pearl, give +3. Nothing says why, and the +3 sits over the area, not on the pearl. No screenshot shows it: no test captures a dot on a pearl. | |
| The score and the mission note | The tally and the score take the 3; a capture mission's note ticks 3 boxes. | |
| Result | The stars count a pearl as 2 in a lead ("Win by 4 dots"). Nothing says it. | |
| How to play | Placing, capturing, empty rings, the border and how a game ends. No rocks or pearls. | <img src="../../app/src/test/screenshots/rules_screen.png" width="140" alt="How to play"> |
| The level file's `note` | "A dot captured on a pearl counts as 2 dots, whoever captures it" (4-2), "it counts 2" (4-13), "for both sides" (4-12). Players never see these notes: they hold the answers. | |

## Why pearls are unclear

Ranked, the strongest cause first:

1. **The game never says it where the player looks.** The rule is written only in the level
   note, which a player opens on purpose. The Level card has a line for holes but none for
   pearls, and no first meeting teaches them, as the tutorial teaches placing and capturing.
2. **One puzzle needs a pearl.** 4-2 starts a computer dot on a pearl and passes only when the
   player captures it. Elsewhere a puzzle counts a pearl only when the computer runs onto one: in
   4-13 it does, but the mission asks for 1, so the extra point changes nothing. A rule that seldom
   decides a level can be ignored, and an ignored rule is not learned (Game Developer, B16 in the
   [references](references.md)). Once 4-2 has taught it, the pearl's 2 on the board and the
   capture's words have to carry it (V-31, V-32).
3. **The empty circle already means something else.** The tutorial's first sentence is "Drag to
   the circled point": a circle round a point means "play here". A threat ring, a closing point
   and the preview are circles too. So the owner, playing 4-15 Whirlpool, read the pearls as
   marks, not as points worth more.
4. **The rule is about the other side's dots.** "A pearl" sounds like a prize to pick up. The
   natural guess is to put one's own dot on it, but that dot only risks counting 2 for the
   computer. Nothing says the pearl pays whoever captures the dot on it.
5. **The capture does not say why.** Two dots, one on a pearl, give +3 over the area. The player
   who counts two dots sees a wrong number, not a rule.
6. **The words differ.** The missions count dots ("Capture 3 dots"); the level note says a dot
   "counts 2", and the terminal game says "captures 2 dots, worth 3". Neither says how a pearl
   adds up with the mission's dots.

## Rocks

The same check for rocks, which are on every World 4 level:

| Place | What it shows today |
| --- | --- |
| The Level card | Small hatched squares on the picture. No line. |
| The board | The wall booster's mark, a hatched square. A player has used walls since 1-7, and a tap on a rock places nothing, so "no dot here" teaches itself. |
| The level note | "**Rocks:** no dot can go on a rock, but a ring can pass over one." |
| How to play | Nothing. |

Ranked causes:

1. **The half that matters is said nowhere a player looks.** "No dot can go here" teaches itself,
   but "a ring can pass over a rock" does not, and three answers rest on it: 4-1 Rocks, whose ring
   closes over the rock at d6, and the hard 4-4 Anchor and 4-19 Cove, whose first move closes a
   ring beyond a rock.
2. **The wall suggests the opposite.** The rock carries the wall's mark, and the booster is
   called Wall, whose line says "blocks one empty point". A wall sounds like something a ring
   cannot cross.
3. **No line on the Level card,** as for pearls.

## How other games teach a new tile

From the [references](references.md) (B11, B14 to B16):

- **A level built so the new tile is needed.** Two Dots gives a new obstacle every 20 levels, each
  matching the world's theme, and a player's walkthrough calls its level 13 "just a tutorial level":
  the bomb it gives is what brings the anchors down (B14, B15). Threes starts on the board with
  two tiles and one line (B11).
- **First in a safe space, then repeated, then tested.** Game Developer's "organic tutorials":
  show the new idea where failing costs little, repeat it, then test it, and explain it during play
  rather than stopping the game (B16).
- **The rule stays one tap away.** Two Dots explains its special dots from a button on the play
  screen (B12). Pinfold's level note already does this (D-38).

## The fix

Principle 7, "Teach on the board" ([game-screens.md](game-screens.md#principles)): one sentence,
on a real level, and no new screen. Each idea gets one first meeting where the player must use it,
the same words everywhere after, and a mark on the board that says what it is worth.

### The words

One set of words, on the Level card, in the level note and on How to play:

- **Rocks:** no dot can go on a rock, but a ring can pass over one.
- **Pearls:** a dot captured on a pearl counts as 2 dots, whoever captures it.

"Counts as 2 dots" adds up with the missions, which count dots: two dots, one on a pearl, count
as 3 dots, and tick 3 of "Capture 3 dots". "Whoever captures it" answers the natural guess: a dot
on a pearl pays the side that captures it, so a player's own dot there is a risk, not a prize.

### First meeting: one step on 4-1 and on 4-2

The first level with rocks, 4-1, and the first with pearls, 4-2, each show one guided step on the
player's first turn, the way 1-4 teaches the tap on the mission note
([game-screens.md, "The step that teaches the tap"](game-screens.md#the-step-that-teaches-the-tap)).

| Level | Label | Sentence | The hand points at |
| --- | --- | --- | --- |
| 4-1 Rocks | New · Rocks | No dot can go on a rock, but a ring can pass over one. | the rock the answer uses |
| 4-2 Oyster | New · Pearls | This dot is on a pearl: capture it and it counts as 2 dots. | the computer's dot on the pearl |

- **Each level teaches one idea, and needs it.** 4-1's answer uses both halves of the rock's
  sentence: a rock shuts a way out, and the ring closes over a rock. 4-2 has nothing to do with
  rocks. It starts with a computer dot on a pearl, and its mission asks for one dot more than the
  computer's dots on the board, so only the pearl passes it: "Capture 3 dots in 3 moves" against
  two dots. The answer is one move, as in 1-1: the level teaches, and World 4's difficulty comes
  back at 4-3. Both levels are on [World 4](world-4.md#4-1-rocks).
- **The step.** The tutorial's step note, with its label, the sentence in handwriting and Skip,
  lies over the player's line and the tool bar, as on 1-4. The tutorial's hand points up at the
  point, its fingertip just under the mark. Nothing is circled: a circle round a pearl is the
  confusion this page removes. No speech bubble while the step shows.
- **When.** On the player's first turn, once the opening has shrunk into the mission note, on
  every attempt until the level is passed once. Placing a dot ends the step for that attempt; the
  board takes taps while it shows, as in the tutorial.
- **Who.** Every player, also one who skipped the tutorial's steps: the tutorial teaches Dots,
  which some players know already; nobody knows rocks and pearls. Skip here hides this one step
  for good.
- **With the tap's step.** If the step that teaches the tap on the mission note is still due, the
  rock's or pearl's step takes the turn, and the tap's step comes on the next level without one.
- **TalkBack** reads the sentence when it appears, as for the tutorial's steps.

### The pearl shows its 2

On the board, an empty pearl carries a **2** in place of its shine: Nunito 800, Graphite, its font
0.42 of the spacing (10 dp at 24 dp), centred on the point. The Pencil circle stays as it is. A
piece placed on the pearl covers the 2; the circle stays round it. The level note's and the Level
card's 20 dp pearl marks show the 2 too. The Level card's small board picture keeps the plain
circle: at about 8.6 dp spacing a digit cannot be read.

- **Why the 2.** It reads as a number, not as "play here", and a player who comes back to World 4
  after a break, as the owner did in 4-15, sees the rule on the board without opening anything.
- **Out of play.** An empty pearl inside a captured area counts nothing: it loses its 2 and keeps
  the circle.
- **Contrast.** Graphite on paper is 6.46 light and 6.85 dark; each theme page gives its figures.
- **Themes.** Star chart and Neon arcade draw their own pearl; each gets the 2 in its Graphite, by
  the same rule.

### The capture says why

When a capture takes a dot on a pearl, for either side ([motion.md, "Capture on a
pearl"](motion.md#capture-on-a-pearl)):

- From 650 ms, as the dot's cut is drawn, the pearl's circle turns to the captor's ink and swells
  to 140%, then back to 100% and to Pencil by 1050 ms.
- The +N counts the pearl as 2, as now. It and the words under it, "A pearl counts double!" in
  Caveat 24 sp in the captor's ink, sit beside the area where they cover no dot, rock or pearl,
  not over it, so the swelling pearl shows. The number stays in Nunito; Caveat has words only.
- The +N flies to the tally at 850 ms as now. The words stay by the area and fade out from 1100
  to 1250 ms, so the capture is no longer than now.
- **The computer's capture** of a red dot on a pearl plays the same in blue: it teaches the risk.
- **A big capture** keeps its "Six at once!" and drops the pearl's words, so there is one line;
  the pearl still swells.
- **Every time,** not only the first: it is part of the capture's reward.
- **No new sound;** the capture's own sounds play.
- **With animations removed,** the words show with the end state for 1000 ms, then go.
- **TalkBack** adds "A pearl counts double" to the capture it reads.

### The Level card

The card gets a line for each kind of special point the board has, in place of today's holes
line: holes, then rocks, then pearls, each after its 20 dp mark, in the words above. They sit
under the board picture, above the star targets, as the holes line does today. The level note
already draws them this way. A World 4 card grows by one or two lines: Reef's card scrolls a
little more on a small phone, as cards already do there. The values are on the
[Notebook theme](theme-notebook.md#holes-rocks-and-pearls).

### How to play

How to play ends with one more entry, after "How a game ends":

- **Rocks and pearls.** "Some boards have rocks and pearls. No dot can go on a rock, but a ring
  can pass over one. A dot captured on a pearl counts as 2 dots, whoever captures it."
- **Its picture,** a 5 x 5 board like the others: a red ring of six dots round a rock and a blue
  dot on a pearl. TalkBack: "A red ring of six dots passes over a rock and captures a blue dot on
  a pearl, which counts as 2 dots."

### What stays as it is

- **The map,** its pearl doodle included.
- **The missions' words.** "Capture 3 dots" stays; "counts as 2 dots" makes the sum.
- **Result and the stars,** which count a pearl as 2 already.
- **The level files' notes,** which stay hidden: they give the answers.
- **The rock's mark,** the wall's square. Its step and its line say the ring passes over it.
- **4-12 Pearls and the later levels** get no step: the Level card's line, the 2 on the board and
  the capture's words carry the rule from there.

## Frames

The canvas frames `pearls-*` show each new moment, light and dark
([canvas README](canvas/README.md#teaching-rocks-and-pearls)), drawn from the level files of 4-1
and 4-2.

| Moment | Light | Dark |
| --- | --- | --- |
| 4-1, the first turn: the step on rocks | <img src="canvas/pearls-rock-step-light.png" width="160" alt="Light: 4-1 on the first turn, the hand under a rock, the step note at the bottom"> | <img src="canvas/pearls-rock-step-dark.png" width="160" alt="Dark: the same"> |
| 4-2, the first turn: the step on pearls | <img src="canvas/pearls-pearl-step-light.png" width="160" alt="Light: 4-2 on the first turn, empty pearls showing a 2, the hand under the computer's dot on a pearl"> | <img src="canvas/pearls-pearl-step-dark.png" width="160" alt="Dark: the same"> |
| 4-2: the capture on a pearl, at 850 ms | <img src="canvas/pearls-capture-light.png" width="160" alt="Light: a red ring round two blue dots, the lower one's pearl swollen in red, +3 and A pearl counts double! beside the area"> | <img src="canvas/pearls-capture-dark.png" width="160" alt="Dark: the same"> |
| 4-2's Level card: a line for rocks and for pearls | <img src="canvas/pearls-card-light.png" width="160" alt="Light: Oyster's Level card with a Rocks line and a Pearls line, each after its mark"> | <img src="canvas/pearls-card-dark.png" width="160" alt="Dark: the same"> |
| How to play, scrolled to its end | <img src="canvas/pearls-rules-light.png" width="160" alt="Light: How to play ending with Rocks and pearls"> | <img src="canvas/pearls-rules-dark.png" width="160" alt="Dark: the same"> |
| Small phone: the step on pearls | <img src="canvas/small-pearls-pearl-step-light.png" width="160" alt="Light: the step on pearls at 320 x 532"> | <img src="canvas/small-pearls-pearl-step-dark.png" width="160" alt="Dark: the same"> |

The Level card frames of Reef and Rocky Shore and the level note's Reef frames are drawn with the
new lines and words too. Every frame with an empty pearl in play shows its 2.

## Follow-up tasks

| Task | What it does |
| --- | --- |
| [G-43](https://github.com/Pavelya/dots/issues/440) Starting dots on pearls | Level maps can start a dot on a pearl. |
| [G-44](https://github.com/Pavelya/dots/issues/441) Rebuild 4-1 and 4-2 to teach rocks and pearls | Each level needs its one idea; 4-2 can only pass with the pearl. |
| [A-39](https://github.com/Pavelya/dots/issues/442) Rocks and pearls on the Level card | The special points' lines on the card, and the new pearls words. |
| [A-40](https://github.com/Pavelya/dots/issues/443) Teach rocks on 4-1 and pearls on 4-2 | The two steps. |
| [A-41](https://github.com/Pavelya/dots/issues/444) How to play: rocks and pearls | The new entry and its picture. |
| [V-31](https://github.com/Pavelya/dots/issues/445) The pearl shows its 2 | The new mark, in all three themes. |
| [V-32](https://github.com/Pavelya/dots/issues/446) The capture on a pearl says why | The pearl's swell and the words under +N. |

How to play's entry on holes ([A-42](https://github.com/Pavelya/dots/issues/447)) is on the
[canvas README](canvas/README.md#how-to-play-holes).
