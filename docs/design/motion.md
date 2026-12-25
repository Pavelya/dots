# Motion

This page describes every animation in Pinfold before it is built: what moves, in which order,
for how long, and what the player can do meanwhile. The animations are built in V-05 (the board
and the screens), V-06 (the booster effects), A-14 (the computer's last move), V-13 (the board
themes) and V-34 to V-36 (the map and the still screens). They follow the times on this page.

Every time is in milliseconds (ms), counted from the moment's start, which each section names.
Colours and sizes are those of the [Notebook theme](theme-notebook.md) and
[Piece shapes](pieces.md). The [canvas](canvas/README.md) shows the still frames these
animations start and end on. The board themes move at the same times; their sections,
[Star chart](#star-chart) and [Neon arcade](#neon-arcade), list only what they change.

Each moment has a strip of key frames and a GIF made from the canvas mock-ups. The GIFs have a dark
band above the frame that names the step and shows the time since it started. The band and the
grey thumb are part of the mock-up, not the game. Each GIF also exists in the dark version.

## Rules for all motion

1. **The board never waits.** It takes every tap at once. A tap during an animation finishes that
   animation (everything jumps to its end state), and the tap still counts. No animation holds
   the next tap back.
2. **The computer waits for the player.** The computer's dot lands at least 500 ms after the
   player's dot, and not before the player's capture has finished. The player sees their own move
   settle first, and has time to lift their finger. When the player is out of dots, the computer's
   last dots come 1000 ms apart ([Out of dots](#out-of-dots)).
3. **The board stays solid.** On the board things grow, shrink, are drawn like a pen stroke, or
   blend from one theme colour to another. Nothing on the board turns see-through, as on the theme
   page. Notes and the dimmed background over the map may fade.
4. **Movement stops on its own.** Nothing moves for longer than 5 seconds. The threat pulse stops
   after three beats. This follows the WCAG rule that moving content must stop or be stoppable.
5. **With animations removed.** When the phone's **Remove animations** setting is on (Android
   Settings, Accessibility), every moment shows its end state at once. The information stays: the
   marks on the computer's move, the threat rings, the counter's colour, "Last dot!", the stars. Only
   the ripples, pulses, shakes, bursts and flights go.
6. **Touch.** A light vibration when a dot lands, a medium one when a ring closes, a strong one for
   a big capture and a bomb, and a light one as each earned star is stamped. The computer's dots
   and captures are felt too. The vibration setting turns them off, and so does the phone's own
   touch feedback (Android Settings, Sound and vibration). Sounds start at the same moments. With
   animations removed the stars are not stamped, so they are not felt.

**Easing.** How a movement speeds up and slows down:

| Name on this page | What it does | In Compose |
| --- | --- | --- |
| ease out | starts fast, settles gently; things arriving | `LinearOutSlowInEasing` |
| ease in | starts gently, leaves fast; things leaving | `FastOutLinearInEasing` |
| ease in-out | gentle at both ends; things moving across | `FastOutSlowInEasing` |
| linear | the same speed throughout; handwriting, counting | `LinearEasing` |

Times are exact, so the build uses timed animations (`tween` and `keyframes`), not springs.

## Timing table

"Next tap waits" is how long the player has to wait before a tap counts. "A tap" says what a tap
does while the animation runs.

| Moment | Starts when | Length | Next tap waits | A tap | With animations removed |
| --- | --- | --- | --- | --- | --- |
| [Drag's guides](#placing-by-drag) | the finger goes down, placing by drag | 100 ms, then they follow the finger at once | 0 | – (the finger is down) | the guides at once |
| [Aiming Wall or Bomb by drag](#aiming-wall-or-bomb-by-drag) | the finger goes down on a target in the booster preview | 100 ms, then they follow the finger at once | 0 | – (the finger is down) | the guides at once |
| [Placing a dot](#placing-a-dot-and-chain-lines) | a dot is confirmed | 200 ms | 0 | counts as usual | the dot at once |
| [Chain lines](#placing-a-dot-and-chain-lines) | with placing | 80 to 230 ms | 0 | counts as usual | the links at once |
| [The computer's move](#the-computers-move) | 500 ms or more after the player's dot | 900 ms; the edge marks stay | 0 | counts as usual | dot and edge marks at once, no ripple |
| [Capture](#capture) | the closing dot lands | 1250 ms | 0 | finishes it | the captured area and score at once |
| [Big capture](#big-capture), 5 dots or more | the closing dot lands | 1400 ms | 0 | finishes it | as a capture, no shake or burst |
| [Threat pulse](#threat-pulse) | 200 ms after the dot that makes the threat | 5050 ms, then still | 0 | counts as usual | still rings at once |
| [Dots running out](#dots-running-out) | 5 dots left | 300 ms per dot | 0 | counts as usual | colour, row and "Last dot!" at once |
| [The computer's count](#dots-running-out) | each of the computer's turns begins | 0: the number changes | 0 | – | the same |
| [Out of dots](#out-of-dots) | the player's last dot has played out, and the computer has 2 or more dots left | 300 ms for the note, then a dot every 1000 ms | 0 | finishes the dot's move; the next dot lands 300 ms later | the note at once; the dots still 1000 ms apart |
| [Wall](#boosters) | Confirm | 400 ms | 0 | counts as usual | the wall at once |
| [Hint](#boosters) | Confirm | 500 ms | 0 | counts as usual | the circles at once |
| [Bomb](#boosters) | Confirm | 450 ms; 600 ms when it breaks a ring | 0 | finishes it | the dots gone and any broken ring taken back at once |
| [Double dot](#boosters) | Confirm | 300 ms, then 250 ms per dot | 0 | counts as usual | the chip at once |
| [Undo](#boosters) | Confirm | 600 ms | 0 | finishes it | the turn gone at once |
| [Stop](#stop-and-done) | the second tap, Stop here, or the computer stops | 550 ms | 0 | counts as usual | chip, circles and Done at once |
| [Whose turn](#whose-turn-between-two-people), two people | a dot is placed, or a side stops | 300 ms | 0 | counts as usual | the loop at once |
| [End of game](#end-of-game) | the game is over and the last move has played out | 1400 ms to the result note | the game is over | jumps to the note | the note at once |
| [Star reveal](#star-reveal) | the result note has settled | 1100 ms | 0: the buttons work at once | finishes it | the stars at once |
| [Level unlock](#level-unlock) | the map shows after Next | 2100 ms | 0 | jumps to the Level card | the new state and the card at once |
| [A world opens](#a-world-opens) | the map shows after Next, when a world opens; or the first map after an update that adds one | 4200 ms after the boss, 3000 ms after a replay, 2500 ms after an update | 0 | jumps to the end, with the Level card up after the boss or a replay | the new page, the title in the header and the card at once |
| [The first start](#the-first-start) | the loading screen leaves, on the very first start only | 3800 ms to Level 1 | – (no board yet) | shows Level 1; not a move | the finished page at once, for 2000 ms |
| [Level opening](#level-opening-notes-and-cards) | the board shows | 1500 ms | 0 | finishes it and counts | the corner note at once |
| [Notes and cards](#level-opening-notes-and-cards) | a note is opened or closed | 300 ms in, 200 ms out | 0: the buttons work at once | counts as usual | the note at once |
| [The update note](#level-opening-notes-and-cards) | a new version has downloaded and the map has been at rest for 1 s | 300 ms in, 200 ms out | 0: the buttons work at once | counts as usual | the note at once |
| [Calls on arrival](#a-map-that-comes-alive) | the map shows after the app opens or a level not passed | next level 300 ms, chest 500 ms, Today's puzzle 700 ms, each 300 ms after the last | 0 | ends them and counts | nothing moves |
| [The nudge](#a-map-that-comes-alive) | 6 s, then 16 s, without a touch on the map | 300 ms | 0 | counts as usual | nothing moves |
| [A doodle's move](#a-map-that-comes-alive) | a tap on it, or its first time fully in view in a visit | 200 to 1600 ms | 0 | counts as usual | nothing moves |
| [The photo rocks](#a-map-that-comes-alive) | the opponent's face changes | 300 ms | 0 | counts as usual | the new face at once |

**The same times in every theme.** Star chart and Neon arcade change how a step looks, never when
it starts or how long the moment lasts. So the sounds and vibrations stay in step in every theme
([Sound](sound.md), rule 3): a capture's ring closes at 550 ms and a big capture's at 650 ms,
whatever the board looks like.

## Placing by drag

A player who places dots by drag (the default, decision 0026) presses the board, slides to the
point and lifts. While the finger is down, the preview sits on the point under it, and the
guides run from the preview's ring along its row and column to the board's edges (theme page,
[Drag's guides](theme-notebook.md#drags-guides)). The finger hides the point, so the guides show
around it. 0 ms is the moment the finger goes down.

<img src="motion/strip-drag.png" width="720" alt="Key frames: a thumb goes down and dashed red guides grow out from under it; the thumb slides off the board and the guides are gone; it goes down again, passes a taken point with no guides, stops on a free point with guides, lifts, and the red dot lands">

<img src="motion/drag-light.gif" width="360" alt="Animation: the thumb slides off the bottom of the board and lifts, placing nothing; then it slides up past a taken point to a free one and lifts, and the dot lands">

[Same in the dark version](motion/drag-dark.gif). The thumb is drawn a little see-through, so the
preview under it shows.

| Time | What moves | Easing |
| --- | --- | --- |
| 0 | The preview appears on the point under the finger: the pale piece in its ring, as with two taps. | |
| 0 to 100 | The four guides are drawn out from the ring to the edges, in the ink of the side to move. | ease out |
| The finger moves onto another point | The preview and the guides jump to it at once. They never glide: a guide that trailed the finger would point at the wrong row. | |
| The finger is over a taken point, or off the board | The preview and the guides go at once. Back on a free point, they come back at once, without being drawn out again. | |
| The finger lifts on a free point | The guides and the preview ring go at once. This is 0 ms of [Placing a dot](#placing-a-dot-and-chain-lines). | |
| The finger lifts anywhere else | The preview and the guides go at once. Nothing is placed: no vibration, no sound, and the dots-left count stays. | |

- **Nothing vibrates while the finger moves.** The light vibration comes when the dot lands, as for
  two taps.
- **With animations removed,** the guides appear at full length at once. Everything else here
  already happens at once.
- During the computer's turn a finger on the board shows no preview and no guides.

### Aiming Wall or Bomb by drag

In a booster preview, Wall and Bomb are aimed by drag the way a dot is placed (decision 0026), and
the guides show here too. They are in Pencil and start at the booster's mark: the wall's square,
or past the bomb's plus (theme page,
[Aiming Wall or Bomb by drag](theme-notebook.md#aiming-wall-or-bomb-by-drag)). 0 ms is the moment
the finger goes down. Lifting chooses the point; the booster is used only on Confirm, so its
moment under [Boosters](#boosters) starts there.

<img src="motion/strip-drag-boosters.png" width="720" alt="Key frames. Wall: a thumb goes down and the dashed square appears under it, with dashed pencil guides drawn out; over a taken point there is no square and no guides; on (9, 9) both are back; lifted, the dashed square stays. Bomb: the plus and its guides under the thumb on (8, 7); lifted, the plus stays; the thumb goes down on a point that is not a target and the plus stays at (8, 7) without guides; on (8, 9) the plus and guides follow; back off it and lifted, the plus is at (8, 7) again">

<img src="motion/drag-boosters-light.gif" width="360" alt="Animation: in the Wall preview the thumb slides past a taken point and lifts on the closing point, and the dashed square stays; in the Bomb preview it lifts on (8, 7), then goes down off the targets, slides onto one and back off, and lifts, and the plus stays at (8, 7)">

[Same in the dark version](motion/drag-boosters-dark.gif). The thumb is drawn lighter here, so
the mark under it shows.

| Time | What moves | Easing |
| --- | --- | --- |
| 0 | On a target: the booster's mark (the dashed square, or the plus) jumps to the point under the finger. | |
| 0 to 100 | On a target: the four guides are drawn out from the mark to the edges, in Pencil. | ease out |
| The finger moves onto another target | The mark and the guides jump to it at once. | |
| The finger is over a point that is not a target, or off the board | The guides go at once, and the mark jumps back to the point chosen before; with none chosen yet it goes too. Back on a target, the guides come back at once, without being drawn out again. | |
| The finger lifts on a target | The guides go at once. The mark stays: the point is chosen, and Confirm (Block it or Bomb it) uses the booster there. | |
| The finger lifts anywhere else | The guides go at once. The point chosen before stays chosen; with none, the main button reads "Drag to a point" and cannot be pressed. | |

- **Nothing vibrates and nothing sounds while aiming,** and lifting is silent too. The booster's
  sound and vibration come on Confirm.
- **With animations removed,** the guides appear at full length at once. Everything else here
  already happens at once.
- **With two taps** there are no guides: a tap on a target chooses it at once.

## Placing a dot and chain lines

0 ms is the moment the dot is placed: the second tap, or the finger lifting when placing by drag
(decision 0024). Links grow only where the board shows them: when "Links between dots" is on in
Settings, and in the tutorial's linking level ([theme page](theme-notebook.md#the-board)).

<img src="motion/strip-placing.png" width="720" alt="Key frames: the preview, then the dot growing past its size, settling, its link growing up to its neighbour, and the pinhole appearing">

| Time | What moves | Easing |
| --- | --- | --- |
| 0 | The preview ring goes. The dot starts to grow from nothing. The dots-left count goes down by one. Light vibration. | |
| 0 to 120 | The dot grows to 115% of its size. | ease out |
| 120 to 200 | It settles to 100%. | ease in-out |
| 0 to 200 | The pen stroke under the name moves to the side to move: it is drawn left to right under the new name. Between two people the loop moves instead ([Whose turn between two people](#whose-turn-between-two-people)). | ease out |
| 80 to 230 | A link grows from each neighbouring dot of the same side to the new dot. Several links grow together. | ease out |
| 200 | The last-move pinhole moves to the new dot. | |

## The computer's move

The P-10 testers often missed the computer's dot, because their finger hid it. The dot therefore
announces itself around the finger and away from it:

- **Two ripples** in the computer's ink grow to 96 dp across. A fingertip covers about 10 mm, about
  60 dp, so the ripple shows around it.
- **Edge marks**: a short stroke on the top edge of the board above the dot's column, and one on the
  left edge beside its row. A hand coming from below rarely covers the top edge. The marks stay
  until the player's next dot lands, so a player who looked away can still find the move.

0 ms is the moment the computer's dot lands. A-14 settles the still mark for the last move; this is
its motion.

<img src="motion/strip-computer-move.png" width="720" alt="Key frames: a thumb rests on the board; the blue dot lands next to it and two blue rings spread out from it, wider than the thumb">

<img src="motion/turn-light.gif" width="360" alt="Animation: the player places a dot with the thumb, which stays on the board; the computer's dot lands beside it with two spreading rings and marks on the top and left edges">

[Same in the dark version](motion/turn-dark.gif)

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 200 | The dot lands, as in placing. | as placing |
| 80 to 230 | Its links grow. | ease out |
| 0 to 700 | First ripple: a ring in the computer's ink grows from 22 dp to 96 dp across. Its line thins from 3 dp to 0.5 dp, and then it is gone. | ease out |
| 200 to 900 | Second ripple, the same. | ease out |
| 0 to 150 | The edge marks grow in from the edges: 8 dp long, 2.5 dp thick, in the computer's ink, in the half spacing of paper outside the grid. | ease out |
| 200 | The pinhole moves to the new dot. | |
| Player's next dot, 0 to 150 | The edge marks shrink back into the edges. | ease in |

The ripples are drawn under the pieces, so they never hide a dot. In a two-player game every dot
lands this way, in its side's ink: the player who looks next did not see it placed.

## Capture

For captures of 1 to 4 dots. 0 ms is the moment the closing dot lands. Several areas closed by one
dot play at the same time, and their dots add up to one +N.

<img src="motion/strip-capture.png" width="720" alt="Key frames: the ring being drawn around two blue dots, the wash spreading, the cuts, +2 at the area, then the +2 gone and the score and mission note showing 2">

<img src="motion/capture-light.gif" width="270" alt="Animation: a capture of two dots">

[Same in the dark version](motion/capture-dark.gif)

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 200 | The closing dot lands, as in placing. | as placing |
| 150 to 550 | The ring is drawn like a pen stroke: from the closing dot, around the area, back to it. It is the final ring, with the same bow and thickness. | ease in-out |
| 550 | Medium vibration. | |
| 500 to 800 | The wash and the hatching spread from the closing dot as a growing circle, kept inside the ring. | ease out |
| 600 onwards | Each captured dot's cut is drawn across it in 100 ms, the nearest dot first, 40 ms apart. | linear |
| 700 to 850 | "+N" grows in over the area, in the Score style and the captor's ink. | ease out |
| 800 | The opponent's face changes: surprised when the player captured, smug when the computer did. | |
| 850 to 1100 | +N flies along a curve to the captor's tally and shrinks to 55%. | ease in |
| 1100 | The tally and the score take the N points, and the mission note ticks its boxes. | |
| 1100 to 1250 | The score swells to 130% and back; the mission note to 106% and back. | |

### Capture on a pearl

When the capture takes a dot on a pearl, for either side, the pearl says why the +N is one more
than the dots ([Teaching rocks and pearls](rocks-and-pearls.md#the-capture-says-why)). The rest is
the capture above.

<img src="canvas/pearls-capture-light.png" width="180" alt="Key frame at 850 ms: a red ring round two blue dots, the lower one's pearl swollen in red, +3 and A pearl counts double! beside the area">

| Time | What moves | Easing |
| --- | --- | --- |
| 650 to 850 | The pearl's circle turns to the captor's ink and swells to 140%. | ease out |
| 700 to 850 | "+N" grows in beside the area, where it covers no dot, rock or pearl, with "A pearl counts double!" under it in Caveat 24 sp, the captor's ink. | ease out |
| 850 to 1050 | The circle shrinks back to 100% and to Pencil. | ease in-out |
| 850 to 1100 | +N flies to the tally, as above. The words stay. | ease in |
| 1100 to 1250 | The words fade out. | ease in |

A big capture keeps "Six at once!" and has no pearl words; its pearls still swell. With
animations removed, the words show with the end state for 1000 ms.

## Big capture

For 5 dots or more in one move. It is the capture with more weight, and under 1.5 s. 0 ms is the
moment the closing dot lands.

<img src="motion/strip-big-capture.png" width="720" alt="Key frames: the ring drawn around six dots, ink strokes bursting out, +6 and Six at once! below the area, the face falling, the score at 8 and the mission done">

<img src="motion/big-capture-light.gif" width="270" alt="Animation: a capture of six dots, played in full, then again with a tap at 500 ms that finishes it at once">

[Same in the dark version](motion/big-capture-dark.gif). The GIF plays the capture twice: in
full, then with a tap at 500 ms, which shows the end state at once.

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 200 | The closing dot lands. | as placing |
| 150 to 650 | The ring is drawn, as in a capture. | ease in-out |
| 650 | Strong vibration. | |
| 650 to 830 | The board shakes sideways: 2 dp, three swings, each smaller. | |
| 650 to 900 | A burst: 14 short strokes in the captor's ink around the area move outwards, grow and shrink away. None crosses a dot. | ease out |
| 650 to 950 | The wash and the hatching spread. | ease out |
| 700 onwards | The cuts, 30 ms apart. | linear |
| 850 to 1000 | "+N" grows in below the area at 40 sp, with "Six at once!" under it (Caveat, the Headline size). The number of dots is a word there: Caveat is never used for figures. | ease out |
| 900 | The opponent's face changes: it falls, upset, when the player captured; smug when the computer did. | |
| 1000 to 1250 | +N flies to the tally. "Six at once!" stays. | ease in |
| 1250 to 1400 | The tally, score and mission note take it and swell as in a capture. "Six at once!" shrinks away. | ease in |

## Threat pulse

A group one move from capture gets a Highlighter ring, and the point that would close it a small
circle. 0 ms is 200 ms after the dot that makes the threat lands, when that dot has settled.

<img src="motion/strip-threat.png" width="720" alt="Key frames: the threat rings drawing in, swelling at the top of a pulse, and resting">

<img src="motion/threat-light.gif" width="360" alt="Animation: the computer's dot lands, the threat rings appear and pulse three times, then stay still">

[Same in the dark version](motion/threat-dark.gif)

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 250 | The rings draw in: each shrinks from 130% to its size while its colour blends from Paper to Highlighter. The closing points grow from nothing. | ease out |
| 250 to 5050 | Three pulses of 1600 ms. The ring's line goes from 2 dp to 3.5 dp and back, and the ring from 100% to 108% of its size and back. The closing point goes from 100% to 135% and back, in step. | ease in-out |
| 5050 | Everything is still. | |

- A faint ring (two moves from capture) draws in the same way but never pulses.
- A new threat pulses only its own group. The others stay still.
- When the player's group is in danger, the opponent's face turns smug. When only the computer's
  group is, it turns worried.

## Dots running out

The P-10 testers asked to see when their dots are running out. From 5 dots left, the count turns
Highlighter, the colour that means "look here, act soon", and the last dots show as a row. Each side's
count does this for its own dots, except the computer's. 0 ms is the moment a dot is placed.

<img src="motion/strip-running-out.png" width="720" alt="The count row at 6, 5, 4, 3, 2 and 1 dots left: from 5 the number is Highlighter with a row of small dots, at 1 it says Last dot!">

<img src="motion/running-out-light.gif" width="270" alt="Animation: five turns, from 6 dots left to Last dot!">

[Same in the dark version](motion/running-out-dark.gif)

| When | What moves | Easing |
| --- | --- | --- |
| The count reaches 5 | The number blends from Pencil to Highlighter in 200 ms. A row of five small pieces (8 dp, the side's shape and ink) writes in beside it, 50 ms apart, 150 ms each. | linear; ease out |
| Each dot after that | The number swells to 130% and back in 300 ms. The last small piece in the row shrinks away in 150 ms. | ease in |
| 3 left, mission not done | The mission note swings once, 3° each way, in 400 ms. | |
| 1 left | "Last dot!" writes in, left to right, in 300 ms, in place of the number: Caveat 24 sp, Highlighter. | linear |

Both the number (24 sp, extra bold) and "Last dot!" (24 sp) are large text, so their target is 3:1.
Highlighter on paper is 4.48 in light and 9.02 in dark.

**The computer's count** stays quiet ([game-screens.md](game-screens.md#the-computers-dots-left)):
its number changes at 0 ms of the computer's move, as the first dot of its turn lands, and nothing
moves. No colour, no row, no swell, no "Last dot!". A turn of two takes one, as the player's does.
Graphite on paper is 6.46 in light and 6.85 in dark, above the 4.5:1 its 12 sp label needs.

## Out of dots

The player's last dot has played out and the computer still has 2 or more dots to place
([game-screens.md, "Out of dots"](game-screens.md#the-computers-dots-left)). 0 ms is the moment the
player's last dot has played out: 200 ms after it lands, or when its capture ends. This moment has
no GIF; the canvas frames `count-2-18-out` and `count-4-18-out` show the note.

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 250 | The tool bar slides down off the screen, as at the end of a game. | ease in |
| 0 to 300 | The note slides up into the tool bar's place. | ease out |
| 300 to 600 | "Out of dots!" writes in, left to right. | linear |
| 1000 | The computer's first dot lands, as [the computer's move](#the-computers-move). | |
| each 1000 after | The next dot lands, after the ripples of the one before (900 ms). After a capture, it lands 300 ms after the capture ends. The second dot of a turn of two comes as on any boss turn. | |
| the end | At 0 ms of [the end of the game](#end-of-game), the note slides down in 250 ms, as the tool bar would. | ease in |

A tap finishes the dot's move, or its capture, and the next dot lands 300 ms later: the player can
hurry the run but never skip a dot. 4-18's 10 dots take about 10 seconds. With animations removed the
note shows at once and each dot lands without ripples, still 1000 ms apart, so each can be followed.

## Boosters

0 ms is the moment the player taps Confirm in the booster preview (A-05). In every case the
booster's count drops at 0 ms and swells to 135% and back in 200 ms. At 0 left, the button turns
dashed and grey.

<img src="motion/strip-boosters.png" width="720" alt="Key frames of the five boosters: the wall drawn and hatched, the hint circled twice, the bomb removing four blue dots, the double dot placing two dots with sparkles, and Undo's preview with two pale dots in dashed rings, rubbed out by grey strokes, the computer's first">

<img src="motion/boosters-light.gif" width="360" alt="Animation: Wall, Hint, Bomb, Double dot and Undo, one after another, with the five boosters in the tool bar">

[Same in the dark version](motion/boosters-dark.gif)

**Wall** blocks one empty point.

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 200 | A square, 0.7 of the spacing (17 dp), is drawn round the point in one Pencil stroke, 1.8 dp. | ease in-out |
| 200 to 400 | Five hatch lines in Graphite fill it, one after another. It stays. | linear |

**Hint** shows the player's best move.

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 500 | The point is circled twice in the player's ink, 250 ms per loop: the same mark as the next level on the map. | linear |
| Player's dot lands, 0 to 150 | The circles shrink away. | ease in |

**Bomb** removes the opponent's dots in a plus of 5 points. A hit dot next to a captured area
holds it closed, so the bomb breaks that capture (decision 0042); the last row plays only then.

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 150 | The bomb drops on the centre point: it grows from 60% to 100%. | ease out |
| 150 | The blast. Strong vibration. The bomb is gone, and the links of the hit dots go with it. | |
| 150 to 300 | The board shakes: 2 dp, two swings, each smaller. | |
| 150 to 220 | The hit dots swell to 130%. | ease out |
| 220 to 350 | They shrink to nothing. | ease in |
| 150 to 450 | Twelve specks in the opponent's ink fly out from the centre, growing and then shrinking away. | ease out |
| 350 to 600 | Each capture the bomb broke is taken back the way Undo takes one back: its ring undraws, its wash and hatching blend back to paper, and the cuts across the dots it took go. At 600 the captor's score counts back. | ease in |

**Double dot** lets the player place two dots in one turn. The second dot is extra (decision
0039): the count of dots left drops by one as the first dot lands, and not again.

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 300 | A small "×2" chip in the player's ink grows in beside their name. | ease out |
| First dot lands, 0 to 250 | The dot lands as usual, and four short strokes spark out from it. The chip turns to "×1" and swells to 125% and back in 200 ms. | ease out |
| Second dot lands, 0 to 250 | The same sparks. The chip shrinks away in 150 ms, and the turn passes. | ease in |

**Undo** takes back the player's last turn: their dot (both after a double dot), any booster used
in that turn, and the computer's answer (decision 0023). It has no point to aim at, so its preview
shows the turn it takes back: each of those pieces in its pale colour (Red pale, Blue pale) inside
a dashed Graphite ring, and the threat marks that turn made are gone. The note over the player's
line and the tool bar says "Undo takes back the pale dots." with Cancel and Take back, the canvas
frame "Game: Undo's preview". The turn is rubbed out newest first, like a pencil eraser.

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 250 | The computer's answer is rubbed out: three short Graphite strokes scrub back and forth across it while the piece shrinks to nothing and its links pull back. A capture it made goes with it: the ring undraws, the wash blends back to paper, the cuts go, and its score counts back. | ease in |
| 200 to 450 | The player's dot is rubbed out the same way, both dots together after a double dot, and any capture it made. A booster used in that turn flies back to its button from where it was used (or from the player's dot), from 200 to 400 ms; its count goes up as it lands and swells to 135% and back in 200 ms. Dots a bomb took in that turn grow back in, from nothing to their size, and their links grow back from their neighbours. A capture that bomb broke comes back with them: its ring draws back in, its wash and hatching blend in, and the cuts come back across its dots. | ease in; the flight ease in-out; growing back ease out |
| 450 to 600 | The scrub strokes shrink away. The dots-left count goes up, the pen stroke sits under "You", and the opponent's face goes back to how it looked before its answer. | ease out |

Undo's button waits until there is a turn to take back: before the player's first move it shows
its icon in Graphite on paper, with its count still red, as on the canvas frame "Game: the level
opens". A tap on it then does nothing. Each level allows one Undo, so after it the button turns
dashed and grey with 0, like any booster.

## Stop and Done

An open-ended game (decision 0025) ends with a stop: one side says its dots are safe, the other
captures what is left and taps Done. The canvas frames
([Free play and two players](canvas/README.md#free-play-and-two-players)) show the still states.
These have no GIF.

**Stop's note.** Stop opens its note as every note does (300 ms in, 200 ms out). As it slides in,
the dashed Highlighter rings round the player's open dots grow from nothing to full size in 150 ms
(ease out). Cancel shrinks them away in 150 ms (ease in) as the note leaves.

**The stop.** 0 ms is the moment Stop here is tapped, or the computer stops. The computer's stop
comes at least 500 ms after the player's dot, as its move would (rule 2).

| Time | What moves | Easing |
| --- | --- | --- |
| 0 | A light vibration, as a dot. The computer's face turns smug and its bubble says "I'll stop here." | |
| 0 to 200 | Stop's note slides down and away. When the computer stopped, the player's tool bar slides down instead. | ease in |
| 0 to 300 | The "stopped" chip grows in beside the stopper's name, from 60% to 100%, as Double dot's chip does. | ease out |
| 0 to 150 | The stopper's open dots get their dashed rings, if they don't have them yet. | ease out |
| 250 to 550 | The collector's row slides up in place of the tool bar: the line and Done (and Undo in free play). When the player stopped against the computer, only the line "The computer captures what is left." slides up. | ease out |
| 0 to 300 | Between two people, the loop is drawn round the collector, as at any change of turn. | ease out |

Against the computer the pen stroke moves under the collector's name, as at a change of turn;
between two people the loop goes round it. While the side collects, each dot lands as usual and the
stroke or the loop stays. A captured open dot loses its ring
with its cut. **Done** starts [End of game](#end-of-game) at once.

When the player stops, the computer collects with the same timing as its moves: each dot at
least 500 ms after the last one has played out, then End of game.

## Whose turn between two people

Between two people on one device, the side to move has its piece and name circled by a pen loop in
its ink, in place of the pen stroke under the name. Nothing is laid over the board at a change of
turn ([game-screens.md, "Whose turn between two players"](game-screens.md#whose-turn-between-two-players)).
The canvas frames ([Whose turn between two players](canvas/README.md#whose-turn-between-two-players))
show the still state. This has no GIF.

0 ms is the moment the dot that ends the turn is placed, or a side stops.

| Time | What moves | Easing |
| --- | --- | --- |
| 0 | The loop round the side that has just moved is gone. | |
| 0 to 300 | The loop is drawn round the new side's piece and name, like a pen: from the lower left, clockwise, once round and a little past its start. | ease out |

The loop is silent, as the stroke under the name is ([Sound](sound.md)): each side's dot already
sounds different. A tap meanwhile counts as usual: the next dot ends the turn, and the loop starts
again round the other side. A dot placed while collecting does not pass the turn, so the loop
stays where it is. With animations removed the loop is there at
once.

## End of game

0 ms is the moment the game is over and the last move has played out. In a mission level that is
when the capture that finishes the mission ends.

<img src="motion/strip-end.png" width="720" alt="Key frames: the tool bar and pause icon leaving, each captured area lighting up in turn, the result note sliding up">

<img src="motion/end-light.gif" width="270" alt="Animation: the end of the game, the areas lighting up in turn, the result note and its stars">

[Same in the dark version](motion/end-dark.gif)

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 250 | The pause icon slides up off the screen and the tool bar slides down off it. | ease in |
| 300 onwards | Each captured area lights up in the order it was captured, for 300 ms each, 150 ms apart: its ring thickens to 190% and back, and its wash blends towards the pale colour and back. Its side's score swells to 130% and back. | ease in-out |
| | If there are many areas, the gap shrinks so that all of them fit in 1500 ms. | |
| last area + 200 | The result note slides up from below in 300 ms. | ease out |
| last area + 200 to + 500 | It tips to −2.5° and settles at its −1.5° slant in the last 100 ms. The opponent's face changes. | ease in-out |

With the three areas of Level 7, the note starts at 1100 ms and has settled at 1400 ms.

## Star reveal

0 ms is the moment the result note has settled.

<img src="motion/strip-stars.png" width="720" alt="Key frames: You won! written in, the first star stamped in large and settling, the second star, the empty third star drawn in outline">

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 300 | The headline writes in, left to right. | linear |
| 300 + 300 per star | An earned star is stamped: it shrinks from 180% to its size and turns from −15° to straight, in 200 ms. A tick and a light vibration as it lands. | ease in |
| | A star not earned is drawn in outline in 200 ms. | linear |
| 1100 | Done, with three stars. | |

The score lines and the buttons are there as soon as the note appears, and the buttons work at once.
A tap elsewhere on the note finishes the reveal.

## Level unlock

After Next, the map shows the finished level and the way on. 0 ms is the moment the map shows.

<img src="motion/strip-unlock.png" width="720" alt="Key frames on the map: stars flying to level 7, level 7 filling in blue, the path inking towards level 8, level 8 circled with next!, the Level card of level 8 coming up">

<img src="motion/unlock-light.gif" width="270" alt="Animation: the level unlock on the map">

[Same in the dark version](motion/unlock-dark.gif)

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 500 | The new stars fly, 100 ms apart and 400 ms each, from where the result note showed them to the level's stop, shrinking to the map's star size. | ease in-out |
| 500 to 800 | The stop fills: a blue disc grows from its centre. Its red "next" rings shrink away in the first 150 ms. | ease out; ease in |
| 800 to 1200 | The path to the next level inks in as a blue dashed line. | ease in-out |
| 1200 to 1600 | The next level is circled twice in red, 200 ms per loop. | linear |
| 1300 to 1600 | "next!" writes in beside it. | linear |
| 1800 to 2100 | The next level's card slides up and the map dims behind it. | ease out |

When these stars open the next world, the world's opening plays between the fill and the path
([A world opens](#a-world-opens)).

A tap at any time shows the end state with the card up.

### A world opens

A world opens with its page turning in and its title written over it, once per world, however it
opens: after its boss, after a replay that earns the missing stars, or on the first map after an
update that adds it. [`world-news.md`](world-news.md) gives every case and why. The mock-up shows the
opening after the boss, from the times below; the canvas frames `world-*` show the title at its full
size, halfway into the header, a 20-letter name, and "new!" ([canvas README](canvas/README.md#a-world-opens)).

<img src="motion/strip-world.png" width="720" alt="Key frames on the map: the stars flying to Boss 3-20, World 4's page turning in from the right, the title World 4, Sea writing in on a taped note, the title sitting, the note halfway into the header, the path inking in from the pier to 4-1, 4-1 circled with next!, the Level card of 4-1 up">

<img src="motion/world-light.gif" width="270" alt="Animation: World 4 opens on the map after the boss of World 3">

[Same in the dark version](motion/world-dark.gif)

**After the boss.** 0 ms is the moment the map shows after Next, as in the level unlock.

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 800 | The stars fly to the boss and its stop fills, as in the level unlock. | as above |
| 800 to 1400 | The new world's page slides in from the right. `sfx_world_open` starts at 1100. | ease in-out |
| 1400 to 1700 | **The world's title** writes in, left to right, on a taped note over the middle of the new page: "World 5" small, and the world's name big below it. | linear |
| 1700 to 2600 | The title sits. | |
| 2600 to 2900 | The note shrinks into the world's name in the header and is gone. | ease in-out |
| 2900 to 3300 | The path inks in to the world's first level. | ease in-out |
| 3300 to 3700 | The first level is circled twice in red; "next!" writes in from 3400. | linear |
| 3900 to 4200 | Its Level card slides up and the map dims behind it. | ease out |

**After a replay.** The replay's stars are on Result, so they don't fly again. The map shows the
new world's first level, not the replayed level. 0 ms is the moment the map shows.

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 600 | The new world's page slides in from the right. `sfx_world_open` starts at 300. | ease in-out |
| 600 to 2100 | The title writes in (300 ms), sits (900 ms) and shrinks into the header (300 ms), as after the boss. | as above |
| 2100 to 2500 | The first level is circled twice in red; "next!" writes in from 2200. | linear |
| 2700 to 3000 | Its Level card slides up and the map dims behind it. | ease out |

**After an update, with the world open.** The first time the map shows after an update that adds
a world the player can open (they passed the last boss and have its stars). 0 ms is the moment the
map shows. It plays the replay's opening without the card: the page turns in (0 to 600) with
`sfx_world_open` from 300, the title plays (600 to 2100), and the first level's circle (2100 to
2500) is the first [call on arrival](#a-map-that-comes-alive); the chest and Today's puzzle follow,
300 ms apart, if they apply. No card: the player came to the map, not to a level. TalkBack reads
"World 5, …, is open!" once, as Result would have.

**After an update, with the world locked.** When the player passed the last boss but lacks the new
world's stars, the first map after the update opens at its banner, and "new!" writes in beside the
world's name in red, in 300 ms (linear), as "next!" does. No sound: nothing has opened. It stays
for that visit.

**Once.** Each world's opening plays once. The game saves the highest world whose opening has
played before the opening starts, and plays one only for a world above it. A tap, leaving the map
or closing the app part-way counts as played.

**A tap** at any time shows the end: the page in place, the title in the header, the first level
circled and, after the boss or a replay, its card up. With animations removed the end shows at
once, and `sfx_world_open` plays at once.

## The first start

The title page a new player sees once, between the loading screen and Level 1
([`first-start.md`](first-start.md) says why). It plays the capture Level 1 asks for next. 0 ms is
the moment the loading screen leaves: its ring is drawn, the game has loaded and Google's consent
form, where there is one, is answered.

<img src="motion/strip-first.png" width="720" alt="Key frames: the loading screen, its icon fading into a page of squares, a blue dot, three red dots round it, the ring being drawn from the fourth, the captured area with the line Ring their dots before they ring yours writing in under Pinfold, the finished page, Level 1">

<img src="motion/first-light.gif" width="270" alt="Animation: the loading screen, the title page and Level 1">

[Same in the dark version](motion/first-dark.gif)

| Time | What moves | Easing |
| --- | --- | --- |
| 0 to 300 | The icon fades out where it is. The page's squares are drawn from the middle outwards. "Pinfold" grows from 48 to 76 sp in its place. World 1's music fades in over 1 s. | squares ease out; the rest ease in-out |
| 300 to 500 | The blue dot lands. | as placing |
| 550 to 1050 | Three red dots land around it, 150 ms apart: top, left, right. | as placing |
| 1150 to 1350 | The fourth lands at the bottom and closes the ring. | as placing |
| 1300 to 1700 | The ring is drawn from the closing dot, as in a capture. | ease in-out |
| 1650 to 1950 | The wash and the hatching spread; the blue dot's cut is drawn from 1750 to 1850. | as a capture |
| 1900 to 2300 | "Ring their dots before they ring yours." writes in, left to right, on two lines. | linear |
| 2300 to 3500 | The page sits. | |
| 3500 to 3800 | Level 1 fades in over it. | linear |

There is no +N: the title keeps no score. **A tap** at any time shows Level 1 at once and is not a
move. **With animations removed** the finished page shows at once, stays 2000 ms, and Level 1
replaces it. **With TalkBack** the page stays 5000 ms. No vibration: the player has touched nothing.

## Level opening, notes and cards

These have no GIF. The canvas frame "Game: the level opens" shows the opening.

- **Level opening.** The mission note sits big over the board for 1200 ms, then shrinks into its
  corner in 300 ms (ease in-out). A tap ends it at once and counts as a tap.
- **Notes and cards** over the map or the board (Level card, Pause, Result, Chest, a lock note,
  Today's puzzle, 1 vs 1, the booster preview): they slide up from below in 300 ms (ease out) while
  the background dims; they leave by sliding down in 200 ms (ease in). Their buttons work at once.
- **A lock note's button** ([game-screens.md, "Lock notes"](game-screens.md#lock-notes)) hands
  over to the Level card: the lock note slides down in 200 ms (ease in) as the card slides up in
  300 ms (ease out), both starting at the tap, and the map stays dimmed between them. Behind them
  the map moves at once to put the level in view. With animations removed the card replaces the
  note at once. No sound.
- **The update note** ([game-screens.md, "The update note"](game-screens.md#the-update-note)) is
  pinned to the map, not laid over it, so it does not slide up or dim the map. It is pressed onto
  the page: in 300 ms (ease out) it comes down from 12 dp higher and from 104% of its size to its
  place and turn, fading in from nothing. Later fades it out in 200 ms (ease in); Restart hands over
  to Google Play's page at once. It waits for the map to be at rest (nothing over it, no level
  unlock, world opening or call on arrival playing, no touch or scroll for 1 second), so it is
  never a second call beside another ([rule 2 for the map](#rules-for-the-map-and-still-screens)).
  It stays still once in place; the nudges go on as usual. Google Play's update question, which
  comes before it, is Google's dialog with Google's own motion; it waits for the same rest. With animations removed it appears and
  goes at once. No sound. The canvas frame `update-arrive` shows it halfway: 150 ms in, eased to
  84%, so 2 dp high, at 101% and 84% opaque.
- **1 vs 1's two steps.** A card's tap turns the note into that mode's step in 300 ms (ease
  in-out): the card's picture and name move to their place under the title while its colour
  shrinks into the round badge, the other card slides down and fades out, and the note's height
  eases to the new step's. The setup, or the saved game, fades in over the last 150 ms. Back plays
  it backward in 200 ms (ease in). New game swaps the saved game for the setup: one fades out in
  150 ms, the other in, while the height eases in 300 ms. Start, Resume and the choices work at
  once. With animations removed, the steps change at once. No sound.
- **The level note** grows out of the mission note, the opening's shrink played backward: from the
  corner note's place, size and turn to its own, at the bottom, in 300 ms (ease in-out), while the
  board dims. Its words fade in over the last 150 ms; Resume works at once. It leaves the same way
  back into the corner in 200 ms (ease in), and the board takes taps again as it starts to leave,
  as with Pause. The corner note is hidden while the level note is open: it has become the note.
  With animations removed it appears and goes at once. No sound, as for any note
  ([sound.md, "Deliberate silences"](sound.md#deliberate-silences)); the music plays on.

## A map that comes alive

The board already moves at every moment that matters. The map and the screens between levels were
still: the doodles never moved. This section (D-43) says what moves there, what stays still on
purpose, and the limits every new move keeps. The rules for all motion above still hold; the rules
below add to them. The sources are the [motion research](references.md#motion-research) (L01 to L16).

### What the research says

- **Motion pulls the eye, wanted or not** (L07). Motion in the corner of the eye takes attention
  from whatever the player is doing. So motion goes where the player should look, or where the
  player has just touched, and nowhere while they think.
- **Loops annoy and exclude** (L01, L05, L06). Moving content that runs on beside other content is
  the first thing accessibility guidelines ask to stop. Motion that ends within 5 seconds needs no
  off switch; a loop does.
- **Motion that answers the player feels good** (L09). A small reaction to every tap is what makes
  a game feel well made. Too many reactions at once cost clarity.
- **Seen often, it should be short or absent** (L08). The map shows after every level, so anything
  that plays there plays hundreds of times.
- **Small is safe** (L02, L04). Large movement, motion across the whole screen and parallax make
  people with vestibular disorders dizzy. Small moves inside a picture's own space are rarely a
  problem.
- **A still screen draws nothing** (L12 to L15). Each frame drawn wakes the processor, the graphics
  chip and the screen. A map with nothing moving draws no frames and costs no battery. A frame must
  take under 16 ms.
- **A hand-drawn look lives in its lines** (L11). Hand-drawn animation shimmers because every frame
  is traced again. That shimmer is a loop with a picture per frame, so Pinfold keeps the pictures
  still and moves each one as a whole, like a paper sticker.

### Rules for the map and still screens

1. **Motion answers something.** The player's tap, the player's scroll, the map showing, or
   something new waiting (a ready chest, a new puzzle). Nothing moves on its own clock, except the
   two nudges when the map sits still (rule 4).
2. **One call at a time.** Only one thing on the screen asks to be looked at: the next level, the
   chest or Today's puzzle. They play one after another, never together, and never during a
   [Level unlock](#level-unlock).
3. **Light things move, heavy things only give.** Trees, grass, flowers, water, clouds, birds,
   fish and stars have a move of their own. Hills, mountains, rocks, fences, hedges and buildings
   only give a little under a finger. The places on the path never move on their own.
4. **No loops.** Each move plays once and ends within 1.6 seconds. A doodle moves at most once per
   visit to the map on its own. When the map sits still, the next level is circled once more after
   6 seconds and once more 10 seconds later; then the map stays still until it is touched.
5. **The paper never moves.** Only what is drawn on it moves: no parallax, no tilt or wobble of the
   page. A world's page turns only when a world opens ([Level unlock](#level-unlock)).
6. **Pictures move as one piece.** A picture turns, shifts or squashes as a whole, round its foot
   or its middle. No picture is cut into parts, and no new picture is drawn for a move.
7. **The board stays still while the player thinks.** No idle motion on the game screen, in any
   theme: no twinkle, no flicker, no blinking faces. The game screen moves only at its moments
   above.
8. **Silent.** None of these moves has a sound ([sound.md, "Deliberate silences"](sound.md#deliberate-silences):
   scrolling the map and notes are silent already).
9. **With animations removed,** none of these moves plays. Nothing is lost: the next level keeps its
   double circle and "next!", the chest its look, Today's puzzle its note. A tap on a doodle does
   nothing.
10. **TalkBack.** The doodles stay hidden from TalkBack, as now, and nothing new is announced.

### Budgets

| Budget | Limit | How it is checked |
| --- | --- | --- |
| Size | No new picture, sound or library. Code only, under 20 KB in the bundle. Anything added later to this plan stays under 100 KB in all. | The bundle's size before and after, in the task's pull request. |
| Moving at once | On the map: at most 2 doodles moving on their own, plus the one the player tapped. One call for attention at a time (rule 2). | A test drives a fast scroll and counts the moves running. |
| Idle loops | None. In any stretch without a touch, the map moves for at most 1.6 s in all (arrival calls, then two 300 ms nudges), then draws no frames. | `adb shell dumpsys gfxinfo <package>`: "Total frames rendered" does not grow over 20 s with the map untouched after the second nudge. |
| Longest move | 1600 ms (the cloud's drift). Rule 4 of all motion holds. | `MotionTimesTest`, as for the board's moments. |
| Frame time | Under 5% slow frames (over 16 ms) while the map moves, and no frozen frame, on the old cheap phone of Q-02 (2 GB memory class). | Macrobenchmark `FrameTimingMetric` or `dumpsys gfxinfo` while scrolling the map and tapping doodles. |
| Oldest Android | Android 7 (API 24, the app's `minSdk`), on an emulator and the cheap phone. | The same checks run there. |
| Draw only | A move changes only how a picture is drawn: no recomposition per frame, as [Compose's guidance](references.md#l13-jetpack-compose-performance-best-practices) asks. | The map's rows recompose 0 times while a move plays (a test counts compositions). |
| Remove animations | Every move in this section is off; the end state shows at once. | Tests with `LocalReduceMotion`, as for the board's moments. |

### The plan, ranked by gain against cost

| Rank | What moves | Where and when | How long | Gain | Cost | Task |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | **The next level is circled again** | On the map, as it shows; again after 6 s and 16 s without a touch | 300 ms | High: it points the way to the main action every time, with a mark the player already knows from the unlock | Low: the unlock's own loop | V-35 |
| 2 | **Doodles answer a tap** | On the map, any doodle the player taps | 200 to 1600 ms | High: delight the player finds, the map feels made by hand for them | Low: one move table and one draw modifier | V-34 |
| 3 | **Doodles wake as they come into view** | On the map, a light doodle the first time all of it scrolls into view in a visit | 500 to 1600 ms | Medium to high: the map lives in normal use, without a tap | Low: the same moves; a limit of 2 at once | V-34 |
| 4 | **The ready chest rattles** | On the map, as it shows, while a chest is ready | 500 ms | Medium: a reward waiting is noticed | Low | V-35 |
| 5 | **Today's puzzle lifts off the page** | On the map, the first time it shows on a day whose puzzle is not played yet | 700 ms | Medium: a new puzzle is noticed once a day | Low | V-35 |
| 6 | **The photo rocks when the face changes** | On the game screen, as the opponent's face changes mood | 300 ms | Medium: the face's reaction to a capture is seen, not missed | Low: a turn of the photo round its tape | V-36 |

**The calls on arrival.** When the map shows after the app opens or after a level that was not
passed, the calls play one after another, each 300 ms after the one before: the next level is
circled again from 300 ms, the chest rattles (if ready), Today's puzzle lifts (if new). A call that
does not apply is skipped and the next one moves up. After a passed level the
[Level unlock](#level-unlock) plays instead and has already circled the next level. Back from
Settings, the Shop, Stats or the rules, nothing calls: the player has just seen the map. A touch
anywhere ends the calls at once.

| Time | What moves | Easing |
| --- | --- | --- |
| 300 to 600 | The next level's outer ring is drawn again like a pen, from its lower left, clockwise, once round. "next!" writes in again, left to right. The stop swells to 106% and back. | linear; the swell ease in-out |
| 900 to 1400 | The ready chest rattles on its foot: it turns −6°, +5°, −3.5°, +2° and back to straight, and rises 2 dp at the middle. | ease in-out |
| 1700 to 2400 | Today's puzzle lifts at its free edge and settles: it turns 2.5° up round its tape and squashes to 95% of its height by 210 ms, swings 1° past its slant, and lies flat again. | ease in-out |

**The nudge when the map sits still.** 6 seconds after the map last moved or was touched, the next
level is circled again, as at 300 ms above. If the map is still untouched, it is circled once more
10 seconds later. After that the map draws nothing until the player touches it; a touch starts the
count again. Nothing nudges while a note is over the map.

<img src="motion/alive-arrive-light.gif" width="270" alt="Animation: the map of World 1 shows; level 7's outer ring is drawn again and next! is rewritten; the red chest on the path rattles; the Today's puzzle note lifts and settles; the map stays still; 6 seconds later level 7 is circled again">

[Same in the dark version](motion/alive-arrive-dark.gif)

**The doodles.** Each kind of picture has one move. A tap on a doodle plays it; a light doodle also
plays it, once per visit, the first time all of it comes into view as the player scrolls. A doodle
already on the screen when the map shows does not wake. At most 2 doodles move on their own at
once: a doodle that would be the third is skipped, not queued, so a fast scroll leaves no backlog.
A tap during a doodle's move does nothing; the move finishes. Each doodle takes taps on its picture's
box, grown to at least 32 dp, but never over a level stop's 56 dp target: the stop wins. A tap on a
doodle never opens anything, and the doodle is not a button for TalkBack.

<img src="motion/alive-tap-light.gif" width="270" alt="Animation: the player scrolls up the path, and a grass tuft and the pond that come into view move once; then a thumb taps the round tree, which sways, the cloud, which drifts, the mountains, which only give a little, and the pines, which sway">

[Same in the dark version](motion/alive-tap-dark.gif)

| Move | What it does | Length | Pivot | Easing | Pictures |
| --- | --- | --- | --- | --- | --- |
| Sway | Turns +4°, −3°, +1.5° and back; grass tufts and daisies swing 1.6 times as far | 900 ms | its foot | ease in-out each swing | pines, round tree, grass tufts, tulips, sunflowers, daisies, seed rows |
| Bob | Turns +2.5°, −2.5°, +1.2° and back, rising 1.5 dp at the middle | 1200 ms | its middle | ease in-out | pond, lake, waves, single wave, row of waves, boat, island |
| Drift | Slides 8 dp sideways and back | 1600 ms | – | ease in-out | cloud, comet, planet |
| Twinkle | Grows to 125% while turning 15°, and back | 500 ms | its middle | ease in-out | stars, twinkles, pearl, crescent moon |
| Flap | Narrows to 55% of its width and back, twice, rising 3 dp | 600 ms | its middle | ease in-out | butterfly |
| Hop | Jumps 10 dp up along an arc and back, turning from −20° to +20° | 700 ms | its middle | ease out up, ease in down | fish |
| Glide | Rises 5 dp, slides 6 dp, tilts 6°, and back | 1200 ms | its middle | ease in-out | gull |
| Tip | Turns −12° and back | 700 ms | its foot | ease in-out | watering can, wheelbarrow, telescope |
| Press | Squashes to 94% and back. Only under a tap; never wakes on its own | 200 ms | its foot | ease out | hill, hills, mountains, rock, rocks, crater, full moon, fence, picket fence, hedge, shell, cottage, and each world's start picture |

The places on the path (the boss's castle, shed, observatory and tower, and the chest) are level
stops or the chest's button: a tap opens their note, as now. The chest rattles only when it is
ready (above).

**The photo rocks when the face changes** (game screen). When the opponent's face changes mood (a
capture, a threat, the end of the game), its photo turns 2° round its tape and back, in 300 ms (ease
in-out), as the new face shows. It turns clockwise, towards straight from its slant. Only the photo
moves, never the face inside it, and the board stays still. A mood change that keeps the same face,
as a boss's one beaten face for surprised and upset, does not rock it. With animations removed the
face just changes.

### What stays still on purpose

| Place | Why it stays still |
| --- | --- |
| The paper, and any parallax between paper and doodles | The doodles are drawn on the page; a page that slides under them breaks that. Parallax is the best-known trigger of motion sickness (L02, L04). |
| A loop on any doodle, the path or the next level | Loops are what players find annoying and what accessibility asks to stop (L01, L05). A moving map also draws frames all the time and uses the battery (L14, L15). |
| Line boil: pictures that shimmer | It is the hand-drawn way to make a picture live, but it is a loop and needs several drawings of every picture (L11). |
| The Level card, Result, the Chest note and the Shop, beyond their slide in | They already slide in, and Result already stamps its stars. They hold words and buttons to read; motion beside text pulls the eye from it (L07). |
| The board, in every theme: Star chart's stars, Neon arcade's tubes | The board must stay calm while the player thinks (the theme pages' rules). An idle flicker would also be a repeated flash (L03). |
| Faces blinking or looking at the board while idle | A blink needs a new picture for each face and each theme version (measured below), and a face that moves while the player thinks pulls the eye off the board. The photo rocks only when the face changes. |
| The board touches beside the opponent | They sit beside the mission note while the player reads it at the level opening. |
| A page turn between worlds while scrolling | The page turns only when a world opens. Scrolling between worlds is the player's own move. |
| The margin icons, the 1 vs 1 note and the header | Ways out of the map are quiet on purpose ([game-screens.md, principle 5](game-screens.md#principles)). |

### Ways to build it

Sizes measured on 2026-12-05 from Maven Central and the app's `drawable-nodpi`.

| Way | Added size | Speed and battery | Hand-drawn look | Work | Choice |
| --- | --- | --- | --- | --- | --- |
| **Compose transforms** on the pictures the app already has: turn, shift, squash, read in the draw step | No file. A table of moves and one draw modifier, well under 20 KB | Cheapest: the picture is already drawn; only its transform changes, and nothing draws when nothing moves | The owner's pictures exactly as they are | Low | **Chosen** for every move in the plan |
| **Pen-stroke reveal in code,** as the path, the rings and the next level's loop already are | No file | Cheap for a few strokes; a doodle redrawn as paths would be hundreds of strokes with its hatching | Lovely for what is already drawn in code; the pictures would have to be traced again as paths and would lose their look | High for the pictures | Used for the next level's loop only. Not for the pictures |
| **A few hand-made frames per doodle** (sprite strips) | Map pictures average 37 KB each (114 files, 4.2 MB). 3 more frames, light and dark, for the 25 kinds that move: about 150 files, 5.6 MB. Faces average 98 KB (126 files, 12.3 MB): one blink frame per face picture about 12 MB | A frame swap is cheap, but the files load into memory | True hand-drawn motion, if ChatGPT draws the same doodle again in a new pose, which it does not do reliably | High, for the owner and Claude | Not chosen: 50 times the size budget |
| **Lottie** 6.7.1 (Apache 2.0) | `lottie` AAR 434 KB, its code 469 KB; `lottie-compose` 134 KB, code 143 KB; before shrinking. No native code. Plus an animation file per move | Draws every frame on the processor; fine for a few small animations | Needs the doodles redrawn as vector art in After Effects, a tool the owner does not use | High: new tool, new files, a Credits entry, R8 keep checks (Q-09) | Not chosen |
| **Rive** 11.17.2 (MIT) | AAR 14.0 MB. Per phone: `librive-android.so` 6.5 MB and `libc++_shared.so` 1.3 MB (arm64), about 3 MB to download, plus 1.7 MB of code | Its own renderer; fast, but a native library to load at start | Needs the doodles redrawn in Rive's own editor | High, as Lottie, and a paid editor for some features | Not chosen: about 30 times the budget |
| **Shaders** (AGSL) | No file; a short program in code | Works on every pixel of the picture each frame. Only on Android 13 and up: phones on Android 7 to 12 need a fallback, so two looks to keep | Could fake line boil or a wind ripple, which are loops | Medium, and testing on two paths | Not chosen now. A later one-off effect could use it, with a still fallback |

### The prototypes

The two GIFs above are mock-ups from [`motion/draw.py`](motion/draw.py) (`alive-tap`,
`alive-arrive`): the canvas map of World 1 with the app's own pictures in place of its stand-in
doodles, each picture moved by the times on this page. They show three of the ideas: the doodles
answering a tap and waking as they scroll into view, the calls on arrival, and the nudge when the
map sits still. The owner judges the feel on a phone: open a GIF there and fit it to the screen's
width, as for every GIF on this page.

### Tasks

Each piece is its own task, built from this section:

- **[V-34](https://github.com/Pavelya/dots/issues/482)** Doodles on the map that sway, bob, drift and answer a tap (ranks 2 and 3).
- **[V-35](https://github.com/Pavelya/dots/issues/483)** The map points the way: the next level circled again, the ready chest and a new puzzle
  (ranks 1, 4 and 5).
- **[V-36](https://github.com/Pavelya/dots/issues/484)** The opponent's photo rocks when the face changes (rank 6).

## Star chart

The [Star chart theme](theme-star-chart.md) is a printed star chart: straight lines, solid
colours, nothing glows. Its board moves as Notebook's, at the same times, except in a capture. There
Notebook's pen stroke becomes a constellation line traced from star to star, and the wash becomes a
haze that blends in. This section lists only those changes.

Every other moment on this page plays as written, in the theme's colours: Gold ink where the page
says the red side's ink, Ice ink for the blue side's, Nova for Highlighter, Starlight for Pencil and
Dust for Graphite. Placing a dot, the computer's move, the threat pulse, the boosters and the end of
the game have no section here, because nothing about them changes. The canvas frames are the
[Star chart frames](canvas/README.md#star-chart).

### Capture in Star chart

0 ms is the moment the closing star lands, as in [Capture](#capture). The GIFs below show the same
capture of two comets as Notebook's.

<img src="motion/strip-capture-star-chart.png" width="720" alt="Key frames: the gold line traced from the closing star up the left side, over the top and down the right, each star swelling as the line reaches it; the haze and hatching blending in; the comets cut">

<img src="motion/capture-star-chart-light.gif" width="270" alt="Animation: a capture of two comets in Star chart">

[Same in the dark version](motion/capture-star-chart-dark.gif)

| Time | What changes from Notebook | Easing |
| --- | --- | --- |
| 150 to 550 | The ring is a constellation line. It is traced from the closing star, round the area from star to star, and back to the closing star, at an even speed, as if drawn with a ruler. It is straight and of even width from the first moment. | linear |
| As the line reaches each star | That star twinkles: it swells to 125% and back in 120 ms. The closing star twinkles last, at 550 ms, as the line comes back to it, with the medium vibration. | ease in-out |
| 500 to 800 | The haze and its hatching blend in from Paper over the whole area at once. They do not spread from the closing star. | ease out |

The cuts, +N, the opponent's face and the score are Notebook's.

### Big capture in Star chart

<img src="motion/strip-big-capture-star-chart.png" width="720" alt="Key frames: the line traced round the six comets star by star, the closing star twinkling, the burst of gold strokes and the haze blending in, then the comets cut">

<img src="motion/big-capture-star-chart-light.gif" width="270" alt="Animation: a capture of six comets in Star chart, played in full, then again with a tap at 500 ms that finishes it at once">

[Same in the dark version](motion/big-capture-star-chart-dark.gif)

| Time | What changes from Notebook | Easing |
| --- | --- | --- |
| 150 to 650 | The line is traced star to star, as in a capture. With ten stars on the ring, a star twinkles about every 50 ms. | linear |
| 650 | The closing star twinkles as the line comes back to it, with the strong vibration, the shake and the burst. | ease in-out |
| 650 to 950 | The haze and hatching blend in over the whole area. | ease out |

The shake and the burst of 14 short strokes are Notebook's, in Gold ink, as on the canvas frame
"Game: right after a big capture".

**Why these changes.**

- **An even speed.** Notebook's ring speeds up and slows down like a hand with a pen. A chart's
  lines are ruled, so the line runs at one speed. It still takes the same 400 ms (500 ms for a big
  capture), so the ring's sound fits it.
- **A twinkle, not a glow.** The theme page rules out glows. A star that swells as the line
  reaches it gives the line of light from the mood board (picture 2) in solid colours.
- **A haze that blends in.** A nebula appears where it is; it does not flow in from one side. The
  haze blends from Paper to its colour, so nothing on the board turns see-through (rule 3).

**With animations removed,** the line, the haze and the cuts show at once, as in Notebook. No
star twinkles.

## Neon arcade

The [Neon arcade theme](theme-neon-arcade.md) is light on a dark screen: in the dark version every
live piece and every tube sits in a band of glow. The light version has no glow, only the tubes'
cores. Its board moves as Notebook's, at the same times, with the light added. A piece lights up just after it lands. A tube lights up as it closes, with a burst of sparks.
A captured piece goes dark. Every glow is a solid band that grows or switches on, never a blur that
fades in. This section lists only those changes. The strips show the dark version, where every
change shows.

Every other moment on this page plays as written, in the theme's colours: Magenta ink where the
page says the red side's ink, Cyan ink for the blue side's, Volt for Highlighter, Main text for
Pencil and Dim text for Graphite. The canvas frames are the
[Neon arcade frames](canvas/README.md#neon-arcade).

**A glow follows its piece.** Whenever a piece grows, shrinks or swells (placing, a bomb, Undo's
rub-out), its glow band grows, shrinks and swells with it. When an area lights up at the end of the
game, the whole tube thickens to 190%: glow, tube and core together.

**In the light version,** which has no glow, a piece lands as Notebook's, and what "lights up" in
the tables below is the tube's core. Everything else plays as written.

### Placing a dot in Neon arcade

0 ms is the moment the dot is placed, as in
[Placing a dot](#placing-a-dot-and-chain-lines). The computer's dot lands the same way, with its
ripples in Cyan ink.

<img src="motion/strip-placing-neon-arcade.png" width="720" alt="Key frames, dark version: the pale disc in its ring; the magenta disc growing without glow; at 120 ms its glow band starting to grow; at 200 ms the band full and the pinhole in the disc">

<img src="motion/turn-neon-arcade-light.gif" width="360" alt="Animation, light version: the player places a magenta disc; the computer's cyan triangle lands beside the thumb with two spreading rings. Neither glows">

[Same in the dark version](motion/turn-neon-arcade-dark.gif)

| Time | What changes from Notebook | Easing |
| --- | --- | --- |
| 0 to 120 | The piece grows to 115%, as in Notebook, unlit: it has no glow yet. | ease out |
| 120 to 200 | While it settles to 100%, its glow grows from nothing to the 1.5 dp band (dark version only). | ease out |

**The last move.** The theme page leaves open how the last move moves. It moves as Notebook's: the
pinhole jumps to the new piece at 200 ms and stays still. The mood board's pulsing ring is left out:
a ring means a threat on this board, and nothing moves for longer than 5 seconds (rule 4).

### Capture in Neon arcade

0 ms is the moment the closing disc lands, as in [Capture](#capture). The GIFs show the same
capture of two triangles as Notebook's.

<img src="motion/strip-capture-neon-arcade.png" width="720" alt="Key frames, dark version: the magenta tube drawn round the two triangles without glow; at 560 ms it lights and sparks fly from the closing disc; at 600 ms it is dark again; at 640 ms lit for good; the triangles cut and without glow">

<img src="motion/capture-neon-arcade-light.gif" width="270" alt="Animation: a capture of two triangles in Neon arcade">

[Same in the dark version](motion/capture-neon-arcade-dark.gif)

| Time | What changes from Notebook | Easing |
| --- | --- | --- |
| 150 to 550 | The tube is drawn from the closing disc, round the area and back, as Notebook's ring is, but unlit: in the side's ink only, without its glow and core. It is straight and of even width. | ease in-out |
| 550 | The tube lights up: its glow and core switch on, with the medium vibration. In the light version only the core switches on. | |
| 590 to 630 | One flicker: the glow and core go out for 40 ms and come back for good, as a neon tube does when it starts. | |
| 550 to 800 | Sparks: up to ten short streaks fly out from the closing disc, away from the area, growing and then shrinking away. Each is a small tube, 2.2 dp of the side's ink with its core along the middle. None crosses a piece. | ease out |
| 600 onwards | Each captured piece's glow goes out at once when its cut starts: the light is out. In the light version, where pieces have no glow, only the cut shows. | |

The wash spreads from the closing disc as Notebook's does. The cuts, +N, the face and the score are
Notebook's.

### Big capture in Neon arcade

<img src="motion/strip-big-capture-neon-arcade.png" width="720" alt="Key frames, dark version: the tube drawn round the six triangles without glow; at 660 ms it lights, sparks fly from the closing disc and the burst starts; at 700 ms the flicker; the wash spreading; the triangles cut, without glow">

<img src="motion/big-capture-neon-arcade-light.gif" width="270" alt="Animation: a capture of six triangles in Neon arcade, played in full, then again with a tap at 500 ms that finishes it at once">

[Same in the dark version](motion/big-capture-neon-arcade-dark.gif)

| Time | What changes from Notebook | Easing |
| --- | --- | --- |
| 150 to 650 | The tube is drawn unlit. | ease in-out |
| 650 | It lights up, with the strong vibration and the shake. | |
| 690 to 730 | The flicker. | |
| 650 to 900 | The sparks from the closing disc, at the same time as the burst. | ease out |
| 700 onwards | Each captured piece goes dark as its cut starts, 30 ms apart. | |

The shake and the burst of 14 short strokes round the area are Notebook's, in Magenta ink, as on
the canvas frame "Game: right after a big capture".

**Why these changes.**

- **Lit after it lands.** A sign lights once it is up. The glow grows in while the piece settles,
  so placing still ends at 200 ms.
- **The tube lights when it closes.** A tube lights only when the circuit is complete. The light
  comes on at the moment of the closing sound and vibration, so the three arrive together.
- **One flicker.** It makes the light read as a neon tube starting. It is a single 40 ms dip on a
  5 dp band, far below the WCAG limit of three flashes in any one second, and it is only on a
  capture, not on every dot. In the light version only the 0.67 dp core flickers.
- **Sparks where it closes,** as in the mood board (picture 2). They fly away from the area, so
  they never cover the pieces just captured.
- **Dark when captured.** The theme page gives a captured piece no glow. It goes out with its cut,
  so the two signs that don't rely on colour arrive together.

**With animations removed,** a placed piece shows with its glow (in the dark version) at once, and a capture shows its
lit tube, wash, cuts and dark pieces at once. There is no flicker and no sparks.

## Checks

- **No animation holds the next tap for more than 0.3 s.** The board takes every tap at once, and a
  tap finishes whatever is running. Notes and cards take taps while they slide in. The longest wait
  for a tap is 0 ms.
- **A big capture is under 1.5 s and can be skipped.** It takes 1400 ms, and a tap shows its end at
  once (second half of the big-capture GIF).
- **Booster effects are under 1.5 s** (the V-06 check): Wall 400 ms, Hint 500 ms, Bomb 450 ms,
  600 ms when it breaks a ring, Double dot 300 ms and then 250 ms per dot, Undo 600 ms.
- **The map never loops.** Each new move on the map ends within 1.6 s, at most 2 doodles move on
  their own at once, and after the second nudge a map left alone draws no frames
  ([Budgets](#budgets)).
- **The board themes keep these limits.** Star chart and Neon arcade use the same times, so a
  capture still takes 1250 ms and a big capture 1400 ms. A tap finishes their twinkles, flicker
  and sparks with the rest (second half of each theme's big-capture GIF).

## New in this storyboard

These looks are new here. They are proposals for the owner to accept or change:

- The computer's move: two ripples and the edge marks on the top and left edges.
- Placing by drag: the guides drawn out from the ring in 100 ms, then jumping with the finger.
- Aiming Wall or Bomb by drag: the guides in Pencil, from the wall's square or past the bomb's
  plus, only over a target.
- Dots running out: the Highlighter count, the row of small pieces, the mission-note nudge and
  "Last dot!".
- The computer's count: quiet, the number changing as each of its turns begins.
- The level note: growing out of the mission note and shrinking back into it, the opening's
  shrink played forward and back.
- Out of dots: the tool bar sliding away, the note in its place, the computer's last dots 1000 ms
  apart.
- Stop and Done: Stop asks in a note, the stopper's open dots in dashed Highlighter rings, the
  "stopped" chip, and the collector's row with Done sliding up in place of the tool bar.
- Whose turn between two people: the pen loop drawn round the new side in 300 ms, in place of the
  turn banner.
- The wall: a square in pencil, hatched.
- The hint: the point circled twice, like the next level on the map.
- The double dot: the "×2" chip beside the player's name.
- A big capture's +N and words below the area, where the canvas frame shows them.
- Star chart: the constellation line traced at an even speed, each star twinkling as the line
  reaches it, and the haze blending in over the whole area.
- A world opens (D-51): the world's title written in on a taped note over its new page, then
  shrinking into the header; the replay's and the update's openings; "new!" beside a locked world
  that an update added.
- The first start (D-54): the title page playing one capture between the loading screen and Level 1.
- The map (D-43): doodles that move once as they come into view and answer a tap, light things
  moving and heavy things only giving; the next level circled again on arrival and twice when the
  map sits still; the ready chest rattling; Today's puzzle lifting once a day; the opponent's photo
  rocking when the face changes.
- Neon arcade: a piece's glow growing in after it lands; the tube drawn unlit and lighting up as it
  closes, with one flicker; sparks from the closing piece; a captured piece going dark with its cut;
  the last move marked by the pinhole alone.

## The mock-ups

[`motion/draw.py`](motion/draw.py) draws every GIF and strip on this page from the times above,
using the canvas drawing ([`canvas/draw.py`](canvas/draw.py)). The map's `alive-*` GIFs draw the
app's own map pictures from `app/src/main/res/drawable-nodpi/` in place of the canvas's stand-ins, and
the `world` GIFs draw the map as the app lays it out, with World 3's and World 4's pictures. The
`first` GIFs end on Level 1 with the app's own face. It draws 25 frames a second;
Google Chrome renders them and ffmpeg makes the GIFs.

```sh
python3 docs/design/motion/draw.py               # every GIF and strip (several minutes)
python3 docs/design/motion/draw.py capture       # only the ones named
python3 docs/design/motion/draw.py star-chart    # only one board theme's: star-chart or neon-arcade
python3 docs/design/motion/draw.py alive-tap alive-arrive   # the map that comes alive (D-43)
python3 docs/design/motion/draw.py world         # a world opens after its boss (D-52)
python3 docs/design/motion/draw.py first         # the first start: the title page (D-54)
```

A board theme's GIFs are named `<moment>-<theme>-<light|dark>.gif` and its strips
`strip-<moment>-<theme>.png`. Its board is drawn from the theme page's values, as on the canvas
frames, with links off.

It needs Python 3, Google Chrome, ffmpeg and a network connection (the fonts come from Google
Fonts). Change a time on this page, in the script and in the app together: the app reads every
time from `app/src/main/kotlin/io/github/pavelya/dots/ui/motion/Times.kt`, and `MotionTimesTest`
checks them against this page.

**On a phone.** Every GIF frame is 360 dp wide, drawn at 1.5 px per dp. Open a GIF on the phone
and fit it to the screen width. On a phone about 360 dp wide it then shows at the size the game
will have, so the ripple can be checked against a real thumb.
