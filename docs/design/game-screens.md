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
gets smaller in steps. A two-player game has no photo
([Whose turn between two players](#whose-turn-between-two-players)): its board and both lines are
centred in the room, and Blue's line moves into the top row when less than 76 dp is left.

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
- **During a capture.** The note counts the move at once: the moves left and the counter come
  from the position after it, the capture counted. Only the boxes wait, and tick when the points
  land (1100 ms). On 4-2 after d9: "2 moves left" and ★★★, with no pieces (canvas frame
  `pearls-capture`).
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

### The level note

During a level, a tap on the mission note opens the **level note** over the board: the level's
rules, as the Level card gives them, with Resume as its one button. The player never has to leave
the board to read them.

**What testers missed.** The Level card holds every rule of a level: the mission, how a rescue is
won, the boss's rule, the holes line and the star targets. Once the level starts, the board shows
only the mission note, and the level opening, which repeats most of the card, shrinks into it after
1200 ms. A tester said: "you should make it so when you press this button it gives more
information, bc when you start the level theres a lot of info and it disappears into this note".
So the tester already took the note for a button, and wanted back what the opening had shown. What
the board does not show today:

- the star targets, on every level whose stars count something other than dots or moves (a lead,
  dots kept safe), since only those levels have the star counter;
- how a rescue is won ("A line of your dots, going up, down, left or right...");
- the boss's rule in full: the counter says when, not what;
- whether holes are safe or open, which the board draws alike (decision 0034), and what rocks and
  pearls do ([Teaching rocks and pearls](rocks-and-pearls.md));
- the Level card itself, which is two taps and a game resume away (To the map, the level's stop).

**Three ways compared**, on a 320 x 568 phone (about 532 dp for the app):

| Way | What it costs | Verdict |
| --- | --- | --- |
| 1. A tap on the mission note opens the level note | Nothing new on the board. The note is already a large target: 136 dp wide (120 dp in the top row) and at least 52 dp tall. The player has to learn that it can be tapped. | Chosen |
| 2. Pause shows the level's rules above its buttons | Reef's rules and Pause's Resume, Restart, To the map and two icons come to about 600 dp: the note scrolls on a small phone. Two taps, from the pause icon at the top left, away from the note the rules went into. Pause mixes stopping and reading. | No |
| 3. A small (i) icon in the top row | A third control above the board, against principle 5. In the top row of a small phone (step 4 of [When the photo doesn't fit](#when-the-photo-doesnt-fit)), the pause icon, the opponent's line and the narrowed note already fill the 320 dp, and the name "Computer" has given way: a 48 dp icon does not fit. | No |

The note is where the tester looked, and where the opening goes: opening it reverses the opening's
shrink, so the rules come back out of the place they went into. From option 3 it keeps only the
(i) mark, drawn inside the note, where it costs no room.

Other puzzle games keep the level's goals on screen during play, in a corner or at the top (M08,
B12, B13 in the [references](references.md)), and Two Dots explains its special dots from a button
on the play screen (B12). None of the sources found says whether tapping the goal opens more.

**What the note holds**, in the Level card's order:

| Part | Words, on 2-5, Reef (4-18) and the Mole (2-20) |
| --- | --- |
| The level | "World 2 · Level 5" in Label, Graphite; the name in Display, Blue ink, or Red ink for a boss. |
| The boss's rule | As on the Level card: a frame in Red ink, "BOSS LEVEL", then **Its rule:** Every 5 turns it places two dots. The counter above the board shows when. |
| The mission | The target icon and the mission in Title: Join the circled dot to the edge. A rescue adds the line on how, in Body, Graphite. |
| The board's special points | One line each, in Body, Pencil, after the mark the board draws for it (20 dp), as on the Level card: **Holes are open:** a ring can go round a hole, so a dot next to one can be captured. (or **Holes are safe:**) · **Rocks:** no dot can go on a rock, but a ring can pass over one. · **Pearls:** a dot captured on a pearl counts as 2 dots, whoever captures it. |
| The star targets | All three rows, as on the Level card. |
| Resume | The one big button. |

- **Left out,** because the board shows them already: the board picture, the computer's face,
  strength and head start, its dots and the player's (both lines end in their dots left), and the
  boosters (the tool bar has them with their counts, and each one's preview says what it does).
- **Rocks and pearls** have the same words here as on the Level card and How to play
  ([Teaching rocks and pearls](rocks-and-pearls.md#the-words)). The note keeps them one tap away
  on every level that has them.
- **The star counter** stays in the mission note. The note's rows are the targets, not the stars
  still in reach.
- **The daily puzzle's note** opens the same note: "Today's puzzle · No. 41", its mission and its
  special points, with no stars. Free play and two players have no mission note, and no level
  note.

**Opening and closing**

- **Opens** with a tap anywhere on the mission note, whenever the pause icon could be tapped: from
  the first move to the end of the game. During the level opening a tap ends the opening, as now;
  the note is not there yet. Over a booster preview, the preview waits under the note and is the
  same when the note closes.
- **Closes** with Resume, Back, or a tap on the dimmed board around it. That tap only closes the
  note; it places no dot.
- **The game waits** while it is open, as under Pause: the board takes no taps, the computer does
  not move, the boss's counter does not count, and the computer's last dots after "Out of dots!"
  stop. A computer move that was due lands 500 ms after the note closes, so the player sees the
  board before it changes. Nothing is saved differently: the note is not part of the game.
- **Back** closes the note first; the next Back opens Pause.

**The (i) and the opening's line**

- **The (i).** The mission note's first row ends in a 14 dp (i) in Graphite, right of "Mission",
  on every level, in the corner and in the top row. It says the note opens; the note itself is the
  target. It is not the "?" of How to play, which is about the game, not the level.
- **The opening's line.** For a player who skipped the guided steps, the level opening ends
  with one line in Small, Graphite, after the same (i): "Tap the mission note to see this again."
  The opening then shrinks into the note, so the player sees where "this" goes. The line shows on
  every opening from 1-4 until the player first opens the level note, then never again. Every
  other player learns the tap from [the step](#the-step-that-teaches-the-tap) instead. The
  tutorial levels keep their own notes.
- **TalkBack** reads the mission note as a button, with "Show the level's rules" as its action.
  The level note opens as a pane, "Fence Line, the level's rules", read from top to bottom; each
  special point's mark is part of its line, not read alone.

**Room.** The note is taped over the board and anchored at the bottom, like Pause, 16 dp from the
sides (12 dp on a 320 dp phone) and 18 dp from the bottom, so Resume sits near the thumb. It
grows upward with what the level has. The tallest, Reef's, is about 480 dp on a 360 dp phone and
about 490 dp on a 320 dp one, where 8 dp sit between the parts (10 dp on 360): it fits in 532 dp
without scrolling. A boss
level with holes, rocks and pearls (none exists yet) would scroll on a small phone, as the Level
card does.

**In the board themes** the note follows the theme by role, like every note on the game screen
(Star chart and Neon arcade theme pages, "What follows the theme on the game screen"): Card, with
the theme's tape, the name and main button in its blue-side ink, the boss's frame and the stars
in its red-side ink, the marks in its Pencil. Only the board behind the dim changes shape. The
mission note's (i) is in each theme's Graphite.

The canvas frames `level-note-*` show the note on 2-5, Reef and the Mole, at 360 x 720 dp and at
320 x 532 dp, the app's height on a 320 x 568 phone, with the (i) and the opening's line, light and
dark ([canvas README](canvas/README.md#the-level-note)). Motion:
[motion.md, "Level opening, notes and cards"](motion.md#level-opening-notes-and-cards).

#### The step that teaches the tap

The first levels teach the tap the way levels 1 to 3 teach placing, linking and capturing: one
sentence, a hand, and the player does it (principle 7). The opening's line alone is easy to miss:
it shows for 1200 ms, at the end of a note full of words.

**Where: 1-4 Door, the first level after the tutorial.** Three places were weighed:

| Place | Verdict |
| --- | --- |
| The end of the tutorial, in 1-3 | No. While a step shows, the tutorial's levels hide the mission note: the step note takes its place. 1-3 ends with the capture and then Result, so no turn is left to teach on, and its level note would only repeat "Capture 1 dot in 8 moves". |
| 1-4, the first level after it | **Chosen.** The player has just spent three levels following a hand, so one more step reads as part of the same lessons. 1-4 is also the first level whose note says something the board does not: its stars count moves, and the mission note shows only the stars and a dot for each move left, not the words "In 2 moves or fewer". Its opening has just shown them, so "again" is true. |
| The first level with a rule the board can't show at all | No. In World 1 that is 1-11, the first whole game, whose stars count a lead. Seven levels go by without the player knowing the note opens, and the step would interrupt the first real game. |

**When.** On the player's first turn of a level, once the opening has shrunk into the mission
note, from 1-4 on, until the player has opened the level note once. Most players see it once, at
1-4. A player who places a dot instead ends the step for that level, and it comes back on the next
level's first turn. A player who reaches a later level without ever opening the note gets it
there. Never in the daily puzzle, free play or two players.

**What it shows.**

- **The tutorial's step note**, with the label "One more step · The rules", the sentence "Tap the
  mission note to see the rules again." in handwriting, and Skip. Opening the note is a tap
  whichever way dots are placed, so one sentence serves both.
- **The tutorial's hand**, 48 x 56 dp, pointing up at the mission note, its fingertip on the
  note's lower edge a little left of the middle, so the hand stays under the note. Nothing on the
  board is circled: the note is the target.
- **No speech bubble** while the step shows: the step says what to do now, and the hand stands
  where the bubble sits under the note.

**Where the note sits.** Over the player's line and the tool bar, 10 dp from the sides and 6 dp
from the bottom, at least 110 dp tall, so it covers both whole. The tool bar slides away under it,
as it does for "Out of dots!", and comes back when the step ends. The tutorial puts its note above
the board, but it keeps that room for the whole level. This step lasts one tap: taking that room
would shrink the face and move the board, and on a 320 x 532 phone there is no room above the
board at all (the narrowed mission note already hangs over its top rows). At the bottom, the board,
the face and the mission note stay where the opening left them, and Skip is near the thumb.
Nothing is lost: on the first turn Undo still waits, and the step ends at the first dot.

**The tap.** The level note grows out of the mission note as always (A-36); the step's note slides
down and the hand fades as it grows. It is the level note every level has, with nothing added: on
1-4 its name, "Capture 2 dots in 4 moves" and the three star rows. Resume, Back or a tap around it
closes it, and the step is done for good: opening the note is what is saved, as in A-36. The tool
bar and the speech bubble come back, and the player plays.

**Skip** hides the step and is the tutorial's Skip: the same saved choice, which hides every
guided step until the tutorial is replayed. A player who skipped the tutorial's steps never sees
this one. Those players get the opening's line (above) instead, until they
open the note.

**The board** takes taps while the step shows, as in the tutorial: the step asks, it does not
force. Pause opens over it as usual. **TalkBack** reads the step's sentence when it appears, as for
the tutorial's steps; the mission note is already a button, "Show the level's rules".

The canvas frames `level-note-step` and `level-note-step-open` show the step on 1-4's first turn
and the note it opens, at 360 x 720 and 320 x 532 dp, light and dark
([canvas README](canvas/README.md#the-level-notes-step)).

### 1 vs 1: games outside the levels

The map's way to a game outside the levels is **1 vs 1**: a taped note in the bottom right corner,
like Today's puzzle at the top. Its title, "1 vs 1", is in handwriting, with a red 1 and a blue 1.
Under it are two small lines: "the computer or a friend" and "no levels, any board". It opens the
note with the two ways to play: against the computer, or two players on one phone. That note's
title is 1 vs 1 too.

**What it tells a player.** Three things, at a glance:

- **One side against another.** "1 vs 1" says it, and the two inks show it. It is true against the
  computer and against a friend.
- **Who you play.** "the computer or a friend", in the order of the two cards it opens.
- **It is not a level.** "no levels, any board": no mission and no stars, and the player picks the
  board.

**What the old button got wrong.** It was a big white pill in the bottom right corner, "Play a
game" with two people in red and blue:

- **The words.** Levels are games too, so "Play a game" did not say what is different.
- **The icon.** Two people says "a friend", but the first choice it opens is the computer.
- **The look.** It was the only app-style button on the map, so it looked like part of a menu, not
  part of the notebook.

**The options**, each drawn on World 1's map, light and dark
([canvas README](canvas/README.md#1-vs-1-on-the-map)):

| Option | Frame | For | Against |
| --- | --- | --- | --- |
| 1. Keep the button | `map-play-keep` | Found at once, by the thumb. | All three faults above. |
| **2. A taped note, like Today's puzzle** | **`map`** | **In the map's own language, and the same kind of thing as Today's puzzle: something to play that is not on the path. Room for a title and two small lines.** | **About as big as the button, and still in the corner by the path.** |
| 3. A doodle on the map, a table with a game on it | `map-play-doodle` | The most charming; a game inside the world. | A doodle on the page moves with the path: it scrolls away, or every world needs its own. A picture is not read as a button, so new players miss it. |
| 4. A small labelled icon in the margin | `map-play-icon` | Small, and read with Shop, Stats and Rules. | One word under a small icon cannot say "not a level" or who you play; it gets lost among the ways out of the map. |
| 5. The button with new words and icon | `map-play-words` | Fixes the words and the icon. | Still an app-style button on the map. |

**The choice: option 2, with the words "1 vs 1".** The owner picked the note for feeling the most
natural on the map. The words then had to make it plain that these are one-against-one games
outside the levels. Six wordings were drawn on the note; "1 vs 1" won:

- **Name it by the sides, not by "game".** Chess apps name their ways to play by who you play
  (U10). "1 vs 1" fits both choices, the computer and a friend.
- **Plain words.** Labels that say what happens read faster than clever ones (U11). The small lines
  answer the two questions a new player has: who do I play, and is this a level?
- **The words not chosen:** "Play a game" (levels are games too), "Versus" (says two sides meet,
  not that it is outside the levels), "Free game" (can read as "costs nothing" in a game with a
  Shop), "Play a friend" (puts the computer, the first card, second) and "Just a game" (says the
  most important part only in the small lines).
- **No icon.** The two inks of the title are the picture: a red 1 against a blue 1. With no icon
  beside the words, the note is narrow enough to keep clear of the path.

**Checks**

- **The brief.** The map is the stage, and the note is drawn like the map's other taped note. One
  clear action: the next level, circled twice and marked "next", stays the strongest thing near the
  thumb.
- **The next level stays clear.** The note is about 160 x 80 dp, 12 dp from the right edge and
  24 dp from the bottom: on a 360 x 800 phone its top is about 697 dp down. In every world's frame
  the next level sits above and to the left of it. When the map opens, the app must scroll so that
  the next level is above the note, never under it.
- **A new player finds it.** From the first time the map shows, after Level 1, the note is in the
  same corner on every world. A two-player game is three taps from the map: 1 vs 1, Two players,
  then Start (see [1 vs 1: who plays, then the board](#1-vs-1-who-plays-then-the-board)).
- **A small phone.** At 320 x 568 the note keeps its size and its corner; its top is about 465 dp
  down, and the path moves up 260 dp so the next level stays near the thumb, above the note. Frame
  `small-map-play-note`.
- **Touch and TalkBack.** The whole note is one button, far above 48 x 48 dp. TalkBack reads "1 vs
  1: the computer or a friend. No levels, any board."

**The words**

| Place | Words |
| --- | --- |
| The note's title | 1 vs 1 |
| Its two small lines | the computer or a friend · no levels, any board |
| TalkBack | 1 vs 1: the computer or a friend. No levels, any board. |
| The title of the note it opens | 1 vs 1 |

The cards it opens keep their words, Against the computer and Two players; the rest of that note
is in [1 vs 1: who plays, then the board](#1-vs-1-who-plays-then-the-board). The map frames on
the canvas (`map`, `map-world-2` to `map-world-4`) show 1 vs 1, and so do the frames that draw the
map under a note.

### 1 vs 1: who plays, then the board

The note that 1 vs 1 opens has two steps. First **who plays**: the two cards, Against the computer
and Two players. Each card says the board and game length its game starts with. A card opens the
second step, **that mode's setup**: Board, Game length and one Start. Each mode remembers its own
setup.

**What testers missed.** Testers found the link under the two cards, "Board 15 × 15 · Short ·
change", but did not take it for something to tap. It is grey, underlined and 13 sp, under two big
coloured cards that already start a game. The setting they wanted was the board size. Nobody asked
for the computer's strength. It stays the strength reached in the campaign, with no picker
([decision 0003](../decisions/0003-difficulty-by-levels-not-a-picker.md)).

**How other games do it.** Games against an opponent mostly ask who you play first, then show the
setup with one button that starts: Polytopia (U07), Chess.com's bots (U12) and dots-and-boxes apps
(U13). A puzzle with no opponent can keep its one setting above the board (U14). See
[references.md](references.md#menus).

**The options**, each drawn light and dark ([canvas README](canvas/README.md#1-vs-1-who-plays-then-the-board)):

| Option | Frame | Taps in the note to a new game | On a 320 x 568 phone | For | Against |
| --- | --- | --- | --- | --- | --- |
| 1. Always show the setup above the cards | `play-setup`, `small-play-setup` | 1 (2 from the map) | The note takes about 500 of 568 dp and hides the map; the cards shrink to 64 dp. | Nothing to find. | Six choices before every game, also for players who don't care. With a saved game, a card that says "resume" sits under choices that don't apply to it. |
| 2. The link becomes a button | `vs-option-button` | 1 (2 from the map) | Costs nothing: 48 dp, as the link. | The cheapest; it reads as a button. | Still a second layer that most players skip. The cards still don't say which board they start. A third button competes with the two cards. |
| 3. The setup on each card, with a settings icon | `vs-option-card`, `small-vs-option-card` | 1 (2 from the map) | The 48 dp icon takes the name's room: "Against the computer" no longer fits. | The board is in sight before any tap; each mode has its own. | A small target inside a big one, so a miss starts a game. Testers already passed over one small control. |
| **4. Who plays, then the setup, then Start** | **`vs-*`** | **2 (3 from the map)** | **Fits: the tallest step is about 400 dp.** | **Every new game goes through the setup, so nobody has to find it. One big button per step.** | **One more tap before each game: three from the map, past the two-tap rule.** |

**The choice: option 4,** with option 3's line on each card but not its icon:

- **Nothing to find.** The setup is a step on the way to every new game. A player who wants
  20 × 20 sees it at once; a player who doesn't care taps Start.
- **One clear action per step** (principle 5): two cards, then Start or Resume. No link, and no
  small target inside a big one.
- **Still quick.** Start sits at the bottom of the note, near the thumb, so a quick start is two
  taps close together. Play again on Result keeps the setup and skips both steps.
- **Three taps from the map, on purpose.** 1 vs 1, a card, then Start or Resume: one more than a
  level (the level, then Start) and the only game past the two-tap rule
  ([flows.md, "The two-tap check"](flows.md#the-two-tap-check)). The extra tap is the price of
  picking the board before every new game.
- **The cards say what they start**, "15 × 15 · Short", so the board is in sight before the
  first tap, and the player sees that the two modes can differ.
- **Room on a small phone.** Each step holds less than option 1's note, so nothing scrolls.

**One setup per mode.** Against the computer and Two players each remember their own board and
length. The setup now sits inside the mode's step, so a change there changes only that mode, and
people often want a quick board against the computer and a big, open-ended one with a friend. Both
start at 15 × 15 and Short; a player who already chose a setup keeps it in both.

**A saved game.**

- Its card says "resume your game" in place of the setup.
- The card opens the saved game: on a small board, with its board, length, dots left and score.
  **Resume** is the big button; **New game** sits beside it, smaller, as Keep it sits beside New
  game today.
- New game opens the setup, with a red line above Start: "Your saved game ends when this one
  starts." That line is the question before a saved game is replaced (flows.md, "Saved games"),
  so the second note that asked it, `play-replace`, goes. Back returns to the saved game.

**The words**

| Place | Words |
| --- | --- |
| The note's title, both steps | 1 vs 1 (a red 1 and a blue 1, as on the map) |
| The cards | Against the computer · Two players |
| Under a card's name | 15 × 15 · Short (its board and length), or resume your game |
| Under the mode's name, second step | plays at your campaign strength · pass the phone, pure rules |
| The setup | Board: 12 × 12, 15 × 15, 20 × 20 · Game length: Short, Long, Open-ended, and the line on the length chosen, as today |
| The big button | Start (no saved game, or after New game) · Resume (a saved game) |
| Beside Resume | New game |
| Above Start after New game | Your saved game ends when this one starts. |
| The Back icon (TalkBack) | Back to who plays |
| A card (TalkBack) | Against the computer, 15 × 15, Short · Two players, resume your game |

**How it moves** ([motion.md](motion.md#level-opening-notes-and-cards)): the note slides up over the
map as before. A card's tap turns it into the second step in 300 ms: the card's picture and name
move to their place under the title while its colour shrinks into the round badge, the other card
slides down and fades, the note's height eases to the new step's, and the setup fades in over the
last 150 ms. Back plays it backward in 200 ms. Start and Resume work at once.

**In the three themes.** The note is laid over the map, so it is Notebook's in every theme
(decision 0028): the frames hold for Star chart and Neon arcade too. The saved game's small board is
drawn as the replace note draws it today.

**Checks**

- **The brief.** One big button per step, the rest small icons; the note is laid over the map.
- **Touch and TalkBack.** Every choice, Back and Close is at least 48 dp. Each step has its pane
  title; the choices are radio buttons in a group, as today.
- **A small phone.** At 320 x 568 every step fits in the 532 dp the app gets without scrolling:
  frames `small-vs-*`.

### Whose turn between two players

Two people share one phone or tablet. After each move the side to move has its piece and name
**circled**: a pen loop in its ink, in place of the stroke under the name. Nothing is laid over the
board to say whose turn it is ([decision 0045](../decisions/0045-whose-turn-two-players-no-banner.md)).

**What bothered testers.** Testers playing two players on one device said the "Blue's turn" banner
covered the board after every move. It was worst on tablets, and it bothered players who move
quickly. The banner showed for 1.2 s after every move but the first: a 64 dp band across the full
width, 94% opaque, at 38% of the screen's height. The trouble was where it sat and how often it
came, not its words:

- **On a phone** it lies over the top rows of the board, or, where the photo has more room, over
  the opponent's line: the line that already says whose turn it is. On the 360 x 800 frame it
  hides the top three rows, 45 of 225 points.
- **On a tablet held sideways** (1280 x 800) it crosses the whole board through its middle, two
  rows of 15 points, where play is. Taps reach the board under it, so a fast player places a dot
  on a point they cannot see.
- **Every move**, so a player who moves quickly sees it almost all the time.

The testers' exact words and devices are not recorded here; the owner can add them to D-40.

**What already shows the turn.** Both names in their inks, with their piece shapes (D-04); the pen
stroke under the side to move; the preview, the mover's piece in the mover's ink, under the finger
before a dot lands; and the last dot's ripples and edge marks in its side's ink
([motion.md](motion.md#the-computers-move)). Each side's dot also sounds different
([sound.md](sound.md), rule 10). The banner said nothing these did not.

**How other games do it.** Games for two people on one device mark the side to move on its own part
of the screen and change that mark at each move: Chess.com turns the board to face the mover
(U15), Lichess lights the mover's clock (U16), Board Game Arena changes the icon on the active
player's panel (U17), and I Love Mahj draws a box round the player whose turn it is (U18). None of
them lays a banner over the board at every move. See [references.md](references.md#menus).

**The options**, each drawn on a phone and a tablet held sideways
([canvas README](canvas/README.md#whose-turn-between-two-players)):

| Option | Frames | On a phone | On a tablet | For | Against |
| --- | --- | --- | --- | --- | --- |
| The banner as it was | `turn-banner-*` | Over the top rows or the opponent's line, 1.2 s, every move. | Across the whole board, through its middle. | Big and plain. | The testers' complaint. It hides what it names, and it is a second live region for TalkBack. |
| **1. No banner; the turn plainer where it already shows** | **`turn-phone`, `turn-tablet`** | **The loop round Blue's piece and name, above the board. Nothing over a point.** | **The loop in the top row, where Blue's line moves when the board fills the height.** | **Nothing covers the board, ever. Reads at a glance, in shape as well as colour. Costs no room.** | **Smaller than a banner, so a player must look at the side lines. On a tablet held sideways the lines sat in the corners, far from the board's middle; [A screen held sideways](#a-screen-held-sideways) moves them beside it.** |
| 2. A short banner in the top row | `turn-top-*` | In place of the game's name, 40 dp. | Centred in the top row. | Covers no point. | A status line at the top, which principle 3 rules out. The top third is the farthest part from the thumb and from the board's middle. It still flashes every move. |
| 3. Ink along the screen's edges, or a tint | `turn-edge-*` | 6 dp strips beside the board's edge points, against the edge marks of the last dot. | Far from the board, in the side margins. | Covers no point. | Colour alone: a player who can't tell red from blue gets nothing. It sits on the edge marks every two-player dot leaves. A tint would change the whole paper at every move. |
| 4. The banner only when it helps: after a capture, a stop, or a pause | as the banner | As the banner, less often. | As the banner, less often. | Fewer interruptions. | It covers the board at the moments players look hardest: a capture's ring and score, the stop's circled dots. After a pause it nags the player who is thinking. |

**The choice: option 1, the loop.**

- **The board is the stage** (principle 1). Nothing is laid over it at a change of turn, on any
  screen.
- **The turn shows on the side** (principle 3), where it always did. The loop makes it plainer than
  the stroke under the name: a closed shape round the piece and the name, readable across a table.
- **Pinfold's own sign.** The map circles the next level, and Hint circles a point: a circle in
  Pinfold already means "this one, now".
- **Shape, not only colour.** The loop, the piece shape and the name all tell the sides apart in
  greyscale.
- **The board still says it under the finger.** The preview shows the mover's piece in the mover's
  ink before a dot lands, so a player who reaches out of turn sees the other side's piece first.

The waiting side's line stays as it is. Dimming it was part of option 1 and was left out: a dimmed
score falls under the 4.5:1 contrast text needs, and the whole line would flicker at every move.
A larger name was left out too: the line would jump at every move.

**No photo between two people.** The taped photo above the board is for the computer's face
(principle 3). Between two people there is no face, and the photo held Blue's piece: the biggest
mark above the board, a blue diamond on every turn, Red's included. It said "Blue" when Red was to
move, and it gave Blue a picture that Red did not get, though neither side is the opponent. So a
two-player game has no photo, and the loop is the only turn sign above the board.

**The board in the middle.** Without the photo the room above the board would be bare paper: about
170 dp on a 360 x 800 phone, nearly half the screen above the board, which reads as something that
failed to load. So between two people Blue's line, the board and Red's line stay together and are
centred between the top row and the tool bar: on that phone about 85 dp above Blue's line and 85 dp
above the tool bar, and the board 77 dp higher than under the computer's photo. Chess apps lay out
their two-player games the same way (U15, U16). Stop and Done stay at the bottom. Where the room is
too small for the photo beside the line (76 dp), there is nothing to share: Blue's line moves into
the top row (step 4 of [When the photo doesn't fit](#when-the-photo-doesnt-fit)). A taller board,
which would fill the room with play instead, is a separate question (G-46).

**The loop.** A pen loop in the side's ink, 2.2 dp, the pen of the stroke it replaces: once round
the piece and the name from the lower left, clockwise, ending a little past its start, just inside
it, as a pen does. About 10 dp clear of the name at each end and 7 dp above and below it. The tally
and the score stay outside it. In the top row, on a small phone, it goes round the smaller line the
same way; on a screen held sideways it goes round the line beside the board. Against the computer
the stroke under the name stays: the computer's turn passes by itself.

**Blue collects.** After a stop the turn passes to the side that collects, so the loop goes round
it, as at any change of turn. The rest already says what happens: the "stopped" chip beside the
stopper's name, the stopper's open dots circled on the board, and in place of the tool bar "Blue,
capture what is left, then tap Done." and Done. While Blue collects the loop
stays round Blue. No banner says "Blue collects".

**TalkBack.** The banner was a live region, and so is each side's line, so a change of turn was
heard up to three times. Now it is heard once: at each change of turn TalkBack politely says "Blue's
turn", or after a stop "Blue collects". Each side's line still ends in "to move" when focus reaches
it, and still speaks when its score changes, but not at a change of turn.

**Reduced motion.** The loop is drawn round the new side in 300 ms
([motion.md](motion.md#whose-turn-between-two-people)). With animations removed it is there at once.

**In the three themes.** The loop is in the side's ink: red or blue in Notebook, gold or ice in Star
chart, magenta or cyan in Neon arcade, without glow, as the score rows are. It keeps Notebook's
hand-drawn line in every theme, like the stroke it replaces: only the board changes shape.

**Checks**

- **Nothing over the board.** In the frames `turn-phone-*` and `turn-tablet-*`, no part of the sign
  touches a point, at a change of turn or while Blue collects.
- **Greyscale.** In a greyscale print of `turn-phone-light`, the side to move is the circled one.
- **No photo** in any two-player frame, at any size.
- **Centred.** In `turn-phone-*` the paper above Blue's line and the paper between Red's line and
  the tool bar differ by no more than 1 dp.
- **TalkBack** says one sentence at each change of turn.

### A screen held sideways

A tablet is often held sideways, and the app turns with the screen, on phones too. The game board
was laid out for a phone held upright: the opponent above the board, the player and the tool bar
below it. Held sideways that layout fails in two ways
([canvas README](canvas/README.md#a-screen-held-sideways)):

- **On a tablet** (1280 x 800 dp) the board fills the height at about 39 dp spacing and leaves
  about 350 dp of bare paper on each side. Nothing is left above the board, so a level loses the
  computer's photo, its bubble and even the word "Computer": the line moves into the top row
  (step 4 of [When the photo doesn't fit](#when-the-photo-doesnt-fit)). The player's line runs from
  the left edge to the dots left at the right edge, and each of the five boosters is about 240 dp
  wide. Between two people Blue's line sits in the top-left corner and Stop in the bottom-left one,
  far from the board's middle, where the players look.
- **On a phone** (800 x 360 dp) the rows above and below the board take 176 dp of the 324 dp the
  app has, so a 15 × 15 board gets 9 dp between points: too close to tap.

**How other games use a wide screen.** Lichess's website keeps the clocks and the players "next to
the board (as opposed to around the board)" (U19). Board Game Arena puts each player's panel to the right of the board, and above it on a phone
(U20). Android's guide for large screens says to give parts of a screen a maximum width, so they
don't stretch (see [Sources](flows.md#sources)). The lesson: on a wide screen the sides sit beside
the board, and nothing runs to the screen's corners.

**The options**, each drawn on a 1280 x 800 tablet in a boss level (2-20, 14 × 14, with photo,
bubble, counter, mission note and boosters) and between two people:

| Option | Frames | The board | The opponent | The turn | For | Against |
| --- | --- | --- | --- | --- | --- | --- |
| Today: the phone's layout, stretched | `wide-today-boss`, `turn-tablet` | 41 dp (14 × 14), about 39 dp (15 × 15). | No photo, no bubble, no name: a piece, a tally and a score in the top row. | The lines in the top-left and bottom-left corners. | Nothing to build. | Loses the face, principle 3's other side. Bars run to the corners; Stop is about 245 dp wide. A phone held sideways can't be played. |
| 1. The phone's layout kept to the board's width | `wide-column-boss`, `wide-column-two` | As today. | As today: in the top row. | Both lines at the board's edges, above and below it. | Easy to build: a maximum width. Nothing stretches. | The face is still gone. The board stays small, with 350 dp of bare paper each side. A phone held sideways still can't be played. |
| **2. The sides beside the board** | **`wide-side-*`, `wide-phone-*`** | **53 dp (14 × 14), 50 dp (15 × 15): the full height.** | **The full photo, the bubble, the counter and the line, in the left column.** | **Both lines level with the board's middle row, one each side.** | **The board gets about 28% bigger. The face comes back. The two sides face each other across the board. A phone held sideways plays like a small phone upright.** | **A second layout to build and test. The mission note and the boosters are further apart.** |

**The choice: option 2, the sides beside the board.**

- **The board is the stage** (principle 1). It takes the whole height, the largest board the app
  can draw on any screen, and nothing lies beside it but its two sides.
- **Two sides face each other** (principle 3), now literally: the opponent at the left, the player
  at the right, their lines on one level across the board's middle row. The opponent keeps its
  face on every tablet, at its full size.
- **The turn sits where the players look.** Between two people each line ends within about 80 dp of
  the board's edge, at the height of its middle row, on either side. Nothing is in a corner.
- **It works on a phone held sideways**, where the phone's layout does not work at all.

**The layout** (frames `wide-side-boss`, `wide-side-two`, `wide-side-collect`):

- **The board** fills the height between the status bar and the gesture bar, less 4 dp above and
  below, at the largest whole-dp spacing that also leaves at least 240 dp of paper on each side. It
  sits in the middle of the screen. On a 1280 x 800 tablet: 50 dp for 15 × 15 (750 dp across),
  53 dp for 14 × 14; on an 800 x 360 phone: 21 dp (315 dp), and 24 dp for 13 × 13.
- **Each side's paper is a column**, and its parts are centred in it. Both sides' lines are level
  with the board's middle row; each side's dots left sit under its line, so the two counts can still
  be compared at a glance (D-35).
- **The left column: the opponent.** At the top, the pause icon and the game's name, as in the top
  row. Above the opponent's line, the boss's counter and then the photo: the full 124 dp photo when
  there is room for it and its bubble above it, which on a tablet there always is; the bubble sits
  over the photo's right half, its point at the face, 12 dp clear of the board. With less room, on a
  phone held sideways, the 62 dp photo with the bubble beside it, as in step 3 of [When the photo
  doesn't fit](#when-the-photo-doesnt-fit). The world's board touches stay out.
- **The right column: the player.** The mission note in the top right corner, as now, at its full
  136 dp. The player's line, its dots left, and under them the boosters in two rows, three and two,
  Undo last, in the corner nearest the right thumb. Each booster is 65 to 71 dp wide and 56 dp tall
  (48 dp on a phone held sideways).
- **Between two people** Blue takes the left column and Red the right, both lines circled in turn as
  in [Whose turn between two players](#whose-turn-between-two-players). "no limit" sits under Red's
  line, and Stop under that. After a stop the "stopped" chip sits under the stopper's line, and the
  collector's row, "Blue, capture what is left, then tap Done." over a full-width Done, takes Stop's
  place. There is no photo.
- **Notes.** The level opening, the level note, Pause and Result lie over the board's middle, as on a
  phone, no wider than they are there. A booster preview's note, Stop's note, the out-of-dots note
  and the level note's step lie over the right column, its line and boosters, as they lie over the
  player's line and the tool bar on a phone; their text may take two lines. The tutorial's note takes
  the mission note's place at the top of the right column.
- **TalkBack** reads the left column, the board, then the right column.

**When it applies.** The app compares the two layouts on the screen it has and takes the side layout
when its spacing is no more than 2 dp under the upright layout's. So a tablet or a phone held
sideways gets the side layout, a 4 : 3 tablet held sideways too (36 dp either way for 15 × 15), and
a screen held upright never does. Where the upright layout wins on a wide screen, as on a foldable's
inner screen held sideways (30 dp against 24 dp), it is kept to the board's width as in option 1, so
nothing runs to the corners. Turning the screen in the middle of a game changes only the layout; the
game goes on where it was. A taller board on a tall phone is a separate question (G-46).

**Locking the screen upright is not the answer.** Android 17 ignores an app's fixed orientation on
screens more than 600 dp across, unless the app declares itself a game, and players hold tablets
sideways.
With the side layout a phone held sideways plays as well as a small phone held upright, so nothing
needs locking.

**Checks**

- **Lines level.** In `wide-side-*` and `wide-phone-*` the middle of each side's line is within 1 dp
  of the board's middle row.
- **Nothing past the board's paper.** No part of a column comes within 12 dp of the board's edge.
- **Photo.** `wide-side-boss` has the full 124 dp photo and the bubble; `wide-phone-level` the
  62 dp photo and the bubble.
- **Reach.** Every booster, Stop and Done is at least 48 x 48 dp and in the lower two thirds of the
  screen.

### Lock notes

A tap on something locked on the map answers with a note: a locked level, a locked world's banner,
or a chest still ahead. The note says what is locked, what opens it, and takes the player to the
level that leads there.

**One note for all three.** A taped note at the bottom of the map, which dims behind it, as it does
behind the Chest and the Level card. It has Pause's look: the card paper, turned −1°, a strip of
tape at the top, 24 dp from each side and 32 dp from the bottom. Its parts are centred, top to
bottom:

| Part | A locked level | A chest still ahead | A locked world |
| --- | --- | --- | --- |
| The mark: what was tapped, as the map draws it, with a small padlock at its foot | The level's dashed stop with its number | The closed chest picture | The padlock alone, 40 dp |
| Label, 14 sp bold, Graphite | World 1 | World 1 | World 4 |
| Head, Caveat 28 sp bold, Graphite (the locked world's ink on its banner) | Level 12 | Chest | Sea, and "new!" in red beside it while the banner shows it ([world-news.md](world-news.md#the-way-pinfold-does-it), case 3b) |
| Lines, 16 sp, Pencil | Pass level 1-7 to open it. *Or, for a level further on:* Pass levels 1-7 to 1-11 to open it. | Pass level 1-10 to open it. *Or:* Pass levels 1-7 to 1-10 to open it. | The banner's lines: Opens when you pass level 3-20, Comet. Stars needed: 75. You have 52. *When only stars are missing, one more line:* Level 1-4 has stars left to win. |
| The big button, with an arrow | Go to level 1-7 | Go to level 1-7 | Go to level 3-20, *or* Go to level 1-4 |

**The way there.** Each note names one level, the one to play to get closer to the lock:

- **A locked level or a chest:** the next level, the one circled "next!". The line runs from it to
  the last level before the lock: "Pass level 1-7" when that is one level, "Pass levels 1-7 to
  1-11" when it is more. A locked level in a locked world gets the world's note.
- **A locked world that still waits for levels:** the next level. The lines are the banner's: the
  boss to pass and the stars.
- **A locked world that waits only for stars:** the first passed level, in campaign order, with
  fewer than three stars. A third line names it.
- **No such level** (no level of today's campaign leads here): the button says OK and closes the note.

**The button** opens that level's Level card, as a tap on its stop does. The lock note slides down
as the card slides up, the map stays dimmed, and behind them it moves at once to put the level in
view above the card. Closing the card leaves the map there.

**What closes it.** A tap on the dimmed map around it, or Back. That tap only closes the note: it
does not open what is under it. There is no close icon, as on the Chest.

**Its look in other themes.** Notebook's in every board theme, as the map is (decision 0028). The
dark version takes the dark paper and inks.

**Motion and sound.** It comes and goes as every note over the map: up from below in 300 ms (ease
out) while the map dims, down in 200 ms (ease in). With animations removed it appears and goes at
once. A tap on a locked stop plays no sound and no vibration
([motion.md](motion.md#level-opening-notes-and-cards), [sound.md](sound.md#deliberate-silences)).

**TalkBack.** The locked level, banner and chest are buttons, read as today ("Level 1-12,
locked"; "Chest after level 1-10, locked"; a world as its banner reads). When the note opens,
TalkBack moves to it. It reads the label, the head, "locked" for the padlock, and the lines as one
item, then the button, then the dimmed map as "Close":

| Note | What TalkBack reads |
| --- | --- |
| A locked level | "World 1, level 12, locked. Pass levels 1-7 to 1-11 to open it." Then "Go to level 1-7". |
| A chest still ahead | "World 1, chest, locked. Pass levels 1-7 to 1-10 to open it." Then "Go to level 1-7". |
| A locked world | "World 4, Sea, locked. Opens when you pass level 3-20, Comet. Stars needed: 75. You have 52." Then "Go to level 3-20". |
| A locked world an update added | "World 4, Sea, new, locked. Stars needed: 75. You have 68. Level 1-4 has stars left to win." Then "Go to level 1-4". |

**On a small phone** the note keeps its margins. With a world's three lines it is about 300 dp
tall, so it fits a 320 x 568 phone.

The frames are on the canvas ([canvas README, "Lock notes"](canvas/README.md#lock-notes)).

### The update note

A new version reaches the player in two steps (A-34's flexible update):

1. **Google Play's question.** Google Play shows its own small dialog over the map, asking the
   player to accept the update. The game draws nothing for it and can't change its words. If the
   player accepts, the new version downloads in the background while they play. Nothing shows
   while it downloads.
2. **The update note.** Once the new version has downloaded, a note on the map says so and offers
   **Restart** to install it. Google draws nothing for this step, so the game does.

An update that must be installed before the game can be played uses Google Play's own full-screen
page instead, before the map, and the game draws nothing for it.

**Google Play's question waits as the note does.** The game asks Google Play to show it only when
the map is at rest (see "When" below). So it never stands between the player and the next level,
and never shows during a game, over a card or over a note, even though it is Google's dialog.
It is asked at most once per sitting. If the player declines it, by its button or by Back, it is
not asked again for that version: only a newer one asks again. Play's own automatic updates still
reach that player. The question and the note never come in the same moment of rest. A download
that finishes while the player is still on the map brings the note at the next moment of rest.

**Where.** On the map only: never during a game, over a card or over another note. The note is
pinned to the page like Today's puzzle and does not dim the map, so the map stays in use: the next
level, Today's puzzle, 1 vs 1 and the icons all still work, and a level under the note can be
scrolled into view. It stays in place as the map scrolls, as the other notes do.

- On a phone 700 dp tall or more, it sits under Today's puzzle, over the locked levels above the
  next one: 16 dp from the right edge, 300 dp wide, its top 212 dp down.
- On a shorter phone there is no room between Today's puzzle and the next level, so it sits over
  Today's puzzle, 14 dp from each edge, its top 124 dp down. Today's puzzle shows again when it
  goes.

**When.** The note, like Google Play's question before it, waits for the map to be **at rest**: the map shows with nothing over it, no
level unlock, world opening or call on arrival is playing, and nothing has touched or scrolled it
for 1 second. So it comes:

- as the game opens, after the map's calls on arrival;
- when the player leaves a game for the map (To the map in Pause, Map on Result);
- when a card or note over the map closes without starting a game, such as the Level card's close
  or Back;
- or at the first moment of rest, when the download finishes while the player is on the map.

It never comes after Next. There the level unlock plays and the next level's card comes up; the
note waits until that card closes without a game, or until the map is next at rest. So it never
stands between the player and the next level. A download that finishes during a game waits for
the map.

**How often.** Once per version, and once per sitting:

- **Later** puts the note away for this version. It comes back only when a newer version has
  downloaded.
- The note stays on the map while the player opens a card, Today's puzzle, Rules, Stats, the Shop
  or Settings and comes back. **Starting a game** takes it away for this sitting, unanswered.
  An unanswered note comes back the next time the game is opened, if the update is still waiting.
- Back on the map leaves the game, as always. The note is then unanswered too.

**What it says.** No list of changes: the game doesn't know what is new. The store listing's
"What's new" says that.

| Part | Text |
| --- | --- |
| Head, Caveat 28 sp | A new version is ready |
| Line, 14 sp, graphite | Pinfold closes for a moment and opens again. Your games are kept. |
| Small button, as Result's small Retry: 56 dp tall, a pencil border | Later |
| The big button | Restart |

There is no close icon: Later closes it, and says that the new version will wait.

**Restart.** Restart asks Google Play to install the new version. Play shows its own full-screen
page while it installs, then the game opens again from the loading screen, at the map. If the
update adds a world the player can open, that world's opening plays there
([world-news.md](world-news.md#the-way-pinfold-does-it), case 3a). If the install fails, the game
goes on, and the note comes back the next time the game opens, if the update is still waiting.

The games in progress are kept. Each mode's unfinished game is a file in the game's own storage,
written after every move (`GameStore`), and an update keeps the game's files. The note shows only on
the map, after the last game has been saved. One case loses a game today, after any update, not
only this one: a saved campaign game whose level the update changes may no longer replay, and the
game drops it on start (Q-20).

**Its look.** A taped note in the Notebook theme, on the card paper, turned −1.5°, like the 1 vs 1
note. It stays Notebook's in every board theme, as the map does. Option not chosen: a card that
dims the map, as the Level card does (frame `update-card`). It would cover the next level and stop
play for news the player may ignore.

**Motion and sound.** The note is pressed onto the page: in 300 ms (ease out) it comes down from
12 dp higher and from 104% of its size to its place, fading in. Later fades it out in 200 ms
(ease in). Restart hands over to Google Play's page at once. Both buttons work from the start. With
animations removed, the note appears and goes at once. It has no sound
([motion.md](motion.md#level-opening-notes-and-cards), [sound.md](sound.md#deliberate-silences)).

**TalkBack.** As the note arrives, TalkBack says once, after whatever it is reading: "A new version
of Pinfold is ready. Restart to install it. Your games are kept." The note does not take TalkBack's
focus. In the reading order it comes right after the map's header, before Today's puzzle: the head
and the line as one item, then Later, then Restart, read as "Restart and install the new version".

The frames are on the canvas ([canvas README, "The update note"](canvas/README.md#the-update-note)).

## Fidelity

The wireframes are sketches in the Notebook theme: squared paper, red and blue ink, hand-drawn
icons, Caveat for headings. Faces, the map's landscape and world pictures are simple doodles that
mark where art goes; the art itself comes later (D-07 and phase 5).

## The frames

### Start, the map and the way into a level

| Frame | What it shows | From |
| --- | --- | --- |
| Loading | The app icon on paper, its red ring drawing itself as the game loads, a one-line tip. No buttons. On the very first start it has no tip and leads to the title page. | Brand (B-04); B11 |
| Title page | The very first start only, between Loading and Level 1: a page of squares, one capture playing on it, "Pinfold" in Caveat 76 sp and "Ring their dots before they ring yours." in Caveat 28 sp. No buttons; a tap skips it. The map first appears after Level 1's result. | [first-start.md](first-start.md) |
| Map (home) | The world's path through a doodled landscape. Finished stops with stars, the next stop circled twice and marked "next", near the thumb; tapping it opens its card. The boss fortress, a chest every 10 levels. Today's puzzle as a sticky note at the top and 1 vs 1, games outside the levels, as a sticky note in the bottom right corner (see [1 vs 1](#1-vs-1-games-outside-the-levels)). Small labelled icons: Shop, Stats, How to play; Settings. The player's title and stars. | P01, P06, P07, P03, P08; mood boards 4 and 7 |
| Map: a world opens | After the last star needed, or on the first map after an update that adds a world: the next world's page turns, its title is written over it and shrinks into the header, and the path continues. A world from an update that still needs stars gets "new!" beside its name ([world-news.md](world-news.md)). The title is "World 4" in 21 sp and the name in 60 sp on a taped note over the middle of the new page, shrinking by 2/3 into the header's 14 and 40 sp. A 20-letter name takes two lines on the note, and one line of smaller type in the header (29 sp, never under 28). Frames `world-*`, light and dark ([canvas README](canvas/README.md#a-world-opens)). | P02, P06; Monument Valley's chapter titles |
| Level card | A page torn from the notebook, over the map: the mission in one line, the board picture, the opponent's face and head start (and its dots, where it has more than the player), the boosters allowed with how many are left for the level (a used one never comes back, decision 0040; tap one to see what it does; one or two sit beside the board picture, three to five share one row under it), the star targets. One button: Start. | U01, P04 |
| Lock note | A tap on a locked level, a locked world's banner or a chest still ahead: a taped note at the bottom of the dimmed map with what is locked, what opens it, and Go to the level that leads there (see [Lock notes](#lock-notes)). Frames `lock-*`. | — |
| Boss card | The level card with the boss's name, face and rule as a banner. | U01, M07 |
| Chest | Every 10 levels: one or two rewards, each a booster the next levels allow. Pick one of two, or keep the only one. | U04 |
| 1 vs 1 | A small sheet from the map: against the computer, or with a friend on one phone. A card opens its mode's setup, board and length, with Start, or its saved game with Resume (see [1 vs 1: who plays, then the board](#1-vs-1-who-plays-then-the-board)). | U05, U07, U09, U10, U12, U13 |
| Today's puzzle | The puzzle's note: date, mission, streak, time to the next one. Play. | P03, M11 |

### The play

| Frame | What it shows | From |
| --- | --- | --- |
| Game board: the parts | Opponent above the board (face, tally, boss counter, its dots left), the board edge to edge, the player below (tally, dots left, the tool bar). The mission as a note in a corner. | B01, M08, M09; mood board 1 |
| Level opening | The mission shows big over the board, with how the computer starts, the boss rule if any, and the computer's dots where it has more, then shrinks into the corner note. No tap needed. For a player who skipped the guided steps, until they first open the level note, its last line says the note brings it back. | B10, M07 |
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
| Tutorial level | A few dots placed, one sentence, a hand pointing at the point to tap. From 1-4, until the level note is first opened, one more step on the first turn: the hand points at the mission note. | B11 |
| Held sideways | On a tablet or a phone held sideways the board takes the full height, the opponent's photo, counter and line sit in the paper to its left, and the mission note, the player's line and the boosters to its right, both lines level with the board's middle row (see [A screen held sideways](#a-screen-held-sideways)). | U19, U20 |
| Two players | Both names in their inks; the side to move circled by a pen loop, nothing over the board (see [Whose turn between two players](#whose-turn-between-two-players)). | U09, U15, U16, U17, U18 |
| Pause | A note over the board: Resume, Restart, To the map; small icons for sound and How to play. | U04 |
| Level note | A tap on the mission note: the level's rules over the board, as on the Level card, without the board picture or Start. Resume. | B12, B13, M08 |

### Around the game

| Frame | What it shows | From |
| --- | --- | --- |
| Daily result | Moves against the best possible, streak, time to the next puzzle, Share. | U06, M11, M12 |
| Stats | The player's title, totals, stars per world. | P07 |
| Shop | Themes, piece styles, ring effects, each on a small board, with its price and how to earn it ([`money.md`](money.md)). | U03 |
| Settings | Sound, vibration, high-contrast pieces, threat highlights, help, privacy. | U02 |
| Update note | A new version has downloaded: a taped note on the map, under Today's puzzle (over it on a small phone), when the map is at rest. "A new version is ready", what Restart does, a small Later and Restart. The map is not dimmed (see [The update note](#the-update-note)). | — |
| After launch | Weekly challenge, and the online lobby, invite and online game of games with friends, which are parked (decision 0047): drawn the same way, on paper. | — |

## Navigation

The screens and flows page ([`flows.md`](flows.md), updated in D-13) follows this brief: the map is
home, there is no tab bar, and cards, Pause and results sit over the map or the board.
