# Game screens: the brief

Pinfold is a game, so its screens are designed around the board and the map, not around menus.
This page gives the principles the wireframes (D-06) follow and lists the frames they draw. Each
point names the research it comes from: the [references](references.md) (B, P, M, U, F), the
[design investigation](investigation.md) and the [Notebook mood board](moodboards/notebook.md)
(pictures 1 to 7).

## Principles

1. **The board and the map are the stage.** Cards, Pause and results are notes laid over them, never
   pages that replace them. The player always sees where they are. (U01, M04, M05, M06; mood
   board 6)
2. **The map is home.** The game opens on the world map, with the next level near the thumb. There
   is no tab bar. Everything else is one small icon away. (P01, P06; mood boards 4 and 7)
3. **Two sides face each other.** The opponent sits above the board with a face; the player sits
   below it, near the thumb. Scores are ink tallies. Whose turn it is shows on the side, not in a
   status line. (B01; mood board 1; investigation section 3: characters live around the board)
4. **Design the moments.** The game screen is drawn in each moment that matters: the level
   opening, a threat, the three steps of a capture, a boss turn, a booster, the end. A capture is
   the reward the whole game is built on. (M01, M03, M07, M08, M10; investigation section 3)
5. **Few controls, one clear action.** Each card and note has one big button; the rest are small
   icons or links. The map has no Play buttons: the player taps the level. Above the board there
   is only a pause icon, never a menu. Below it, one slim bar of hand-drawn booster icons with a
   count on each. (B04, M09; mood board 1)
6. **Show progress happening.** Stars fly to the map, a new world opens, a chest arrives every 10
   levels, the player's title grows. These are the reasons to come back. (P06, P07, U04;
   investigation section 4)
7. **Teach on the board.** The tutorial is a real level with a few dots placed and one sentence at
   a time. (B10, B11)
8. **Plain where plain is right.** Settings, the shop list and the developer menu stay short and
   quiet, on the same paper. (U02)

The layout rules from D-06 still hold: touch targets at least 48 dp, the largest board that fits
(24 dp spacing on a 360 dp phone), and main actions below the top third of the screen.

### When the photo doesn't fit

The board takes the screen's full width, so the paper left above it, the **room**, depends on the
phone and the board. The room is what is left between the 56 dp top row and the board, after the
56 dp player line and the 64 dp tool bar. On a 360 dp phone it is about 100 dp on a 640 dp screen
and about 190 dp on a 720 dp screen. The opponent's face stays in every campaign level whenever the
screen is at least 252 dp taller than it is wide: 360 × 640, 393 × 645 or 412 × 664 dp and up. It
gets smaller in steps:

| Step | Room it needs | What shows above the board |
| --- | --- | --- |
| 1. Full photo | 192 dp, 220 dp with a boss's counter | The 124 dp photo (108 dp face), the speech bubble beside it, the world's board touches, the opponent's line under it. |
| 2. Smaller photo | 140 to 191 dp, 168 to 219 dp with a counter | The same layout with a smaller photo: as large as the room allows, from 72 dp (56 dp face) up to 123 dp. The bubble stays. The board touches go. |
| 3. Photo beside the line | 76 dp | A 62 dp photo (56 dp face) at the left, with the opponent's line beside it. The bubble goes. A boss's counter moves into this row, above the line. |
| 4. Line in the top row | less than 76 dp | No photo. The opponent's line moves into the top row in place of the level's name, and the mission note narrows to 120 dp. |

- **What gives way, in order:** the board touches, then the photo's size, then the speech bubble,
  then the photo itself. The board, the opponent's line, the boss's counter and the mission note
  never give way.
- **The boss's counter** always sits right above the opponent's line: under the photo in steps 1
  and 2, beside the photo in step 3, above the board in step 4. Never at the top, where a two-line
  mission note would cover it.
- **The photo** keeps its 8 dp white border and its tape at every size, so the tape never covers the
  face. The 62 dp photo of step 3 has a 3 dp border and thinner tape.
- **Spare room** goes above the opponent, as now: everything sits on the board, with paper above.
- **The tutorial's note** takes its 96 dp first. On a 640 dp screen a tutorial level then has the
  opponent's line in the top row (step 4).

The canvas frames `fit-*` show these steps on 1-06 (8 × 8), 4-06 (14 × 14, the largest ordinary
board) and every boss as the level opens, light and dark ([canvas README](canvas/README.md#the-face-when-the-photo-doesnt-fit)).
Their heights are the space between the status bar and the navigation bar.

| Screen | 1-06 | 4-06 | Boss 1-15 (12 × 12) | Bosses 2-20, 3-20 (14 × 14) | Boss 4-20, the Kraken (14 × 14, no counter) |
| --- | --- | --- | --- | --- | --- |
| 360 × 640 dp | 3 | 3 | 3, counter beside the photo | 3, counter beside the photo | 3 |
| 360 × 720 dp | 2, 116 dp photo | 1 | 2, 88 dp photo | 2, 98 dp photo | 1 |
| 412 × 800 dp | 1 | 1 | 2, 120 dp photo | 2, 122 dp photo | 1 |

### The computer's dots left

Each side's dots left sit at the right end of its line, on every level. Free play keeps its lines
as they are. On a "Win with only N dots"
level the computer has more dots than the player, and places the extra ones after the player's last
dot, with no reply: 3 on 2-18 (18 dots against 20), 10 on 4-18 (19 against 28). The two counts
let the player plan for that: be ahead at the last dot, with every group safe from the computer's
last dots.

**The computer's count**

- **Where.** At the right end of the opponent's line, 16 dp from the edge, straight above the
  player's count below the board, so the two can be compared at a glance. The opponent's line runs
  the width of the screen, like the player's: piece, name, tally and score at the left, the count at
  the right.
- **Its look.** Quieter than the player's: the number in 18 sp extra bold, then "dots left" in 12 sp,
  both Graphite ("1 dot left" at one). It never turns Highlighter, has no row of small pieces and
  never says "Last dot!". That look asks the player to act, and only the player acts on their own
  count. On a level with equal dots both sides run out together, and only the player's count calls
  for attention.
- **When there is less room.** Beside the photo (step 3), "dots" gives way: "18 left". In the top
  row (step 4) the count stays at the end of the line as "18 left". If the line and the narrowed
  mission note do not both fit, the name "Computer" gives way next; the piece and the ink still say
  whose line it is.
- **The board touches.** A touch that would reach the opponent's line is left out, so none crosses
  the count. In each world it is the lowest touch on the right.
- **On a boss level.** The count counts turns, as the player's does (decision 0039). It drops by one
  as each of the boss's turns begins, a turn of two included. The boss's counter stays right above
  the line, and the count at the line's right end. The Kraken (4-20) has no counter; its line is as on
  any level.
- **TalkBack** reads the count with the line: "Computer, 1 point, 6 dots left".

**The level opening and the Level card**

Only where the computer has more dots than the player:

- The opening's line about how the computer starts begins with its dots: "The computer has 20 dots
  and starts level with you.", or "The computer has 28 dots and starts 3 dots ahead."
- The Level card adds "has 28 dots" under the computer's head start, right above "You have 19 dots.
  Boosters:".
- The mission keeps its words, "Win with only 18 dots", on the card, at the opening and in the
  corner note. "Only" still tells the player they are short.

**Out of dots**

- **When.** The player's last dot has played out (its capture, if any, has finished), the game goes on,
  and the computer still has 2 or more dots to place. On a level with equal dots the computer has
  only its answer left, which comes as any answer does, with no note. When the game ends at the
  player's last dot, because the mission can no longer change, there is no note: the end of the game
  starts at once.
- **Where.** The player has no turn left, so the tool bar has nothing to offer: a booster is used on
  the player's own turn, and the turn never comes back to them. The tool bar slides away, and a slim
  note takes its place under the player's line. "Out of dots!" in Caveat 24 sp, Highlighter, as
  "Last dot!" was, then "The computer places its last 3 dots." in 14 sp. The pause icon stays.
- **The number** is the dots the computer will place, a turn of two counted as two, so it matches what
  the player is about to watch. On 2-20 the boss has 2 turns left and places 3 dots; the boss's
  counter shows why.
- **How long.** Until the game ends. It leaves with the end of the game, sliding down as the pause
  icon slides up. TalkBack reads it once.
- **The pace.** The computer's first dot lands 1000 ms after the note starts, and each next dot
  1000 ms after the one before, so each can be followed. Motion and sound:
  [motion.md, "Out of dots"](motion.md#out-of-dots), [sound.md, "Deliberate silences"](sound.md#deliberate-silences).

The canvas frames `count-*` show 2-18 as it opens, mid-game and out of dots, 4-18 out of dots,
boss 2-20 mid-game and 1-11 with equal dots, at 360 × 720 dp, light and dark
([canvas README](canvas/README.md#the-computers-dots-left)). The `fit-*` frames show the count at
every step.

### Star targets

On 40 levels the stars count how many dots or moves the player used (`stars: moves`): "capture N
in M moves" counts moves, rescue and target missions count dots (the levels and their numbers:
[difficulty.md](difficulty.md#stars-for-moves-to-spare)). Every place names the dots or moves **to use**, never those left over, in the same
words: the Level card, the level opening, the mission note, Result and the terminal game. The
other star targets (a lead, dots kept safe, boosters unused) keep their words.

**The target words.** The number is the most a pass may use for that star: the level's dots (or M)
less its `stars` score.

| Stars count | Target | With 1 |
| --- | --- | --- |
| Dots (rescue, target) | Using 4 dots or fewer | Using only 1 dot |
| Moves (capture N in M moves) | In 3 moves or fewer | In 1 move |

**The rescue mission** says how a dot is saved. A dot is safe once a line of the player's dots,
stepping up, down, left or right, joins it to the edge; a diagonal step can be cut, so it doesn't
count (`Grounding`). The rules call a diagonal step a link ("Your dots link diagonally too").

| Place | Words |
| --- | --- |
| Mission, everywhere | Join the circled dot to the edge |
| The line on how, under the mission on the Level card and at the level opening | A line of your dots, going up, down, left or right. A diagonal link doesn't count. |

**Each place, on 2-5**

| Place | What it says |
| --- | --- |
| Level card, one row each, after its stars | ★☆☆ Join the circled dot to the edge · ★★☆ Using 4 dots or fewer · ★★★ Using 3 dots or fewer |
| Level opening, under the mission, the line on how and the head start | ★★☆ Using 4 dots or fewer · ★★★ Using 3 dots or fewer |
| Mission note, in play | The mission, then the star counter (below) |
| Result, the line under the stars | Joined to the edge · 3 dots used (on a capture level: 2 captured · 3 moves used; on a target level: 1 captured · 3 dots used) |
| Result, below three stars | Three stars: using 3 dots or fewer, or Two stars: using 4 dots or fewer. Any measure takes this form: "Two stars: win by 4 dots", "Three stars: in 2 moves or fewer". |
| Result, a rescue passed because the dots ran out | It never reached the edge. Then: Two stars: join it to the edge using 4 dots or fewer |
| Result, a rescue below three stars | Tip: threaten two ways out at once. |
| TalkBack, the star counter | Three stars: using 2 more dots or fewer. Then "One star left", and at the end "Three stars earned". |

- **A rescue that passes when the dots run out** passes with one star: the circled dot was never
  captured, but never joined to the edge. Result says so, and its next line repeats how to earn
  more, in the target's words. The mission note's head says "The dots ran out" in place of
  "Mission done".
- **The tip** is for every rescue below three stars, after the first or second star. Threatening
  two ways to the edge with one dot is how 2-5 gives three stars: after b3 the computer blocks a3,
  then b2 threatens a2 and b1, and the computer can block only one. The level opening never gives
  it, so the puzzle stays a puzzle.
- **Result's lines** are Body (16 sp) for the line under the stars, then Small (12 sp) Graphite for
  the next target and Small bold Pencil for the tip. As today, a game that used the ad's booster
  shows no next target (decision 0041).

**The star counter**

- **Where.** The mission note's last row, 5 dp under the mission, on levels whose stars count dots
  or moves. Elsewhere the stars depend on the whole game, so the note has no counter.
- **What.** The stars still in reach, 14 dp, filled in red; then one small piece (8 dp, the
  player's shape and ink, 3 dp apart, as in the row by the player's dots left) for each dot or move
  the best of those stars still allows. On 2-5, after b3: ★★★ and two pieces. There are no words,
  so the counter reads the same in any language; TalkBack gives the words.
- **Counting down.** Each dot placed takes a piece away; on a capture level each move does, a turn
  of two dots counted once. When the last piece goes and the mission has not passed, that star is
  out of reach: it turns to an outline, and the next star's pieces show. One star has no limit, so
  ★☆☆ shows no pieces.
- **At the end.** The row shows the stars earned, with no pieces.
- **Room.** The note grows by one row, 19 dp. In the full or smaller photo the speech bubble moves
  down to sit 10 dp under the note, still beside the photo. With the photo beside the line, the
  bubble has gone. In the top row the note narrows to 120 dp; the counter needs at most 89 (three
  stars and four pieces: 1-10 allows 4 dots for three stars, the most of any level).

**The terminal game** (`cli play`) uses the same words:

- As the level opens: `Mission: join your dot at c3 to the edge. A line of your dots, going up,
  down, left or right. A diagonal link doesn't count.` Then `Stars: two using 4 dots or fewer,
  three using 3 dots or fewer.` (capture: `two in 3 moves or fewer, three in 2 moves or fewer.`)
- Under the board, after the mission line: `Stars: three using 2 more dots or fewer`, then `Stars:
  one left`.
- At the end: `Your dot is joined to the edge. Level passed! 2 stars of 3 (4 dots used). Three
  stars: using 3 dots or fewer. Tip: threaten two ways out at once.` When the dots run out: `The
  game is over. Your dot never reached the edge, but it was never captured. Level passed! 1 star
  of 3 (5 dots used). Two stars: join it to the edge using 4 dots or fewer. Tip: threaten two ways
  out at once.`

The canvas frames `stars-*` show 2-5's Level card, its opening, play with the counter, and Result
at three, two and one stars, light and dark ([canvas README](canvas/README.md#star-targets)). The
`level-card` and `result-win` frames of Level 7 use the same words for a capture level.

## Fidelity

The wireframes are sketches in the Notebook theme: squared paper, red and blue ink, hand-drawn
icons, Caveat for headings. Faces, the map's landscape and world pictures are simple doodles that
mark where art goes; the art itself comes later (D-07 and phase 5).

## The frames

### Start, the map and the way into a level

| Frame | What it shows | From |
| --- | --- | --- |
| Loading | The app icon on paper, its red ring drawing itself as the game loads, a one-line tip. No buttons. On the very first start it leads straight into Level 1; the map first appears after Level 1's result. | Brand (B-04); B11 |
| Map (home) | The world's path through a doodled landscape. Finished stops with stars, the next stop circled twice and marked "next", near the thumb; tapping it opens its card. The boss fortress, a chest every 10 levels. Today's puzzle as a sticky note. Small icons: play a game, How to play, Stats, Shop, Settings. The player's title and stars. | P01, P06, P07, P03; mood boards 4 and 7 |
| Map: a world opens | After the last star needed: the next world's page turns and the path continues. | P02, P06 |
| Level card | A page torn from the notebook, over the map: the mission in one line, the board picture, the opponent's face and head start (and its dots, where it has more than the player), the boosters allowed with how many are left for the level (a used one never comes back, decision 0040; tap one to see what it does; one or two sit beside the board picture, three to five share one row under it), the star targets. One button: Start. | U01, P04 |
| Boss card | The level card with the boss's name, face and rule as a banner. | U01, M07 |
| Chest | Every 10 levels: one or two rewards, each a booster the next levels allow. Pick one of two, or keep the only one. | U04 |
| Play a game | A small sheet from the map: against the computer, or with a friend on one phone. One tap starts with the defaults. | U05, U07, U09 |
| Today's puzzle | The puzzle's note: date, mission, streak, time to the next one. Play. | P03, M11 |

### The play

| Frame | What it shows | From |
| --- | --- | --- |
| Game board: the parts | Opponent above the board (face, tally, boss counter, its dots left), the board edge to edge, the player below (tally, dots left, the tool bar). The mission as a note in a corner. | B01, M08, M09; mood board 1 |
| Level opening | The mission shows big over the board, with how the computer starts, the boss rule if any, and the computer's dots where it has more, then shrinks into the corner note. No tap needed. | B10, M07 |
| Threat | Highlighter rings around a group in danger, the closing point; the opponent's face reacts. | Investigation section 3; D-03 |
| Placing | The preview ring, then the dot with its last-move pinhole. | B01, B09; D-04 |
| Capture 1: the ring closes | The pen stroke runs around the area. | M01; mood board 2 |
| Capture 2: ink spreads | The wash soaks in, captured dots get their cut. | M01, M03; mood board 2 |
| Capture 3: the score | +N flies to the tally, the mission note ticks. | M01, M02 |
| Big capture | A stronger version: a short shake, the opponent's face falls. | Investigation section 3 |
| Boss turn | The counter reaches zero; the board shows where the boss will place two dots. | M07, M08 |
| Booster aimed | One line on what it does, the points it can be used on, Confirm. | M10 |
| Last moves | Few dots left: the tally and the mission note get the player's eye. When the player runs out first, a note in the tool bar's place says how many dots the computer still places. | M08 |
| Win | The captured areas light up in turn and the score counts up; then a taped note with stars over the final board: Next, and a small Retry. | M04, M05, M06; mood board 6 |
| Loss | "Missed by one capture" on the note; Retry is the big action. After a third try, a hint or booster. | M06; investigation section 4 |
| Tutorial level | A few dots placed, one sentence, a hand pointing at the point to tap. | B11 |
| Two players | Both names in their inks; a turn banner at each change. | U09 |
| Pause | A note over the board: Resume, Restart, To the map; small icons for sound and How to play. | U04 |

### Around the game

| Frame | What it shows | From |
| --- | --- | --- |
| Daily result | Moves against the best possible, streak, time to the next puzzle, Share. | U06, M11, M12 |
| Stats | The player's title, totals, stars per world; leaderboards and achievements after the launch (decision 0037). | P07 |
| Shop | Themes, piece styles, ring effects, each on a small board, with its price and how to earn it ([`money.md`](money.md)). | U03 |
| Settings | Sound, vibration, high-contrast pieces, threat highlights, help, privacy. | U02 |
| After launch | Online lobby, invite, online game, ranked, weekly challenge: drawn the same way, on paper. | — |

## Navigation

The screens and flows page ([`flows.md`](flows.md), updated in D-13) follows this brief: the map is
home, there is no tab bar, and cards, Pause and results sit over the map or the board.
