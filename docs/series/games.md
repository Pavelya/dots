# Paper games: the kinds and the fit test

Which paper-and-pencil games the series can build on its shared core, and the test that answers it
for any game. The core itself is in [`shared-core.md`](shared-core.md).

## The list

Every page of these Wikipedia categories, as they stood on 2026-12-07:

- [Category:Paper-and-pencil games](https://en.wikipedia.org/wiki/Category:Paper-and-pencil_games):
  43 pages and three subcategories, In-a-row games, Tic-tac-toe and Journal-writing games.
- [Category:In-a-row games](https://en.wikipedia.org/wiki/Category:In-a-row_games): 11 pages, and
  its subcategories Gomoku and Renju.
- [Category:Tic-tac-toe](https://en.wikipedia.org/wiki/Category:Tic-tac-toe): 16 pages, and its
  subcategories Tic-tac-toe variants (adds Treblecross) and Television shows based on tic-tac-toe.
- [Категория:Игры на бумаге](https://ru.wikipedia.org/wiki/%D0%9A%D0%B0%D1%82%D0%B5%D0%B3%D0%BE%D1%80%D0%B8%D1%8F:%D0%98%D0%B3%D1%80%D1%8B_%D0%BD%D0%B0_%D0%B1%D1%83%D0%BC%D0%B0%D0%B3%D0%B5)
  (Russian): 18 pages. Most are games of the English lists under other names. Three are not:
  Virus War (Война вирусов), Klopodavka (Клоподавка, a variant of Virus War) and Balda (Балда).
  "Sticks" (Палочки) is Dots and boxes.

Each game's rules were read from its own article. Where an article contradicts the first sort in
G-30, the article wins:

- **Spellbinder** is a duel of hand gestures chosen in secret at the same time, not a word game.
- **Four-in-a-row** is a list page that points at other games (Connect Four, Score four,
  Kaplansky's game), not a game.
- **Join five** is played alone or by two, by drawing lines through five points: a game of lines,
  not of marks.
- **Cram and Domineering** place dominoes on squares: marks that cover two cells, picked like a
  line from one cell to the next.
- **Patterns II and Labyrinth** need three people or more, one of them a designer or game master.

## The kinds

A kind is a family of rules that ask the same things of the core. "Scope" is the series' scope,
set by [decision 0049](decisions/0049-series-kinds-of-paper-game.md).

| Kind | Games on the list | What it asks of the core | Scope |
| --- | --- | --- | --- |
| **1. Marks on a board**, everything in view | Dots, Tic-tac-toe, 3D tic-tac-toe, Ultimate tic-tac-toe, Wild tic-tac-toe, Quantum tic-tac-toe, Notakto, Number Scrabble, Harary's generalized tic-tac-toe, Nd game, Treblecross, Gomoku, Renju, Connect6, Connect Four, Connect 4x4, Score four, M,n,k-game, Kaplansky's game, Order and Chaos, SOS, Hex, Col, Pixel, Irensei, Bōku, Cram, Domineering, Virus War, Klopodavka | Square and hex grids, several boards side by side (3D, Notakto), a map of regions (Col). Marks that fall (Connect Four) or are taken off (Irensei, Bōku, Virus War). Marks either side may place, with a symbol to choose (Wild, Order and Chaos, SOS). Several marks in one turn (Connect6, Virus War) | **In.** The core's first game (Pinfold) is one, and most of the list is |
| **2. Lines between points** | Sim, Dots and boxes, Shannon switching game (Bridg-It), Join five, Sprouts | Points with lines between chosen pairs, picked by dragging from point to point. Free-hand curves that add points (Sprouts) | **In.** Sixth Stone is one |
| **3. Taking away** | Chomp, Hackenbush | Moves that remove: cells (Chomp), lines and everything they held up (Hackenbush) | **In.** The shared parts never assume a move adds something |
| **4. A piece moving across the paper** | Racetrack, Paper soccer, Shisima | A piece's place and its path; speed carried from move to move (Racetrack); a move that goes on (Paper soccer's bounces) | **In.** Needs no shared part that kinds 1 and 2 don't |
| **5. Hidden information and secret choices** | Battleship, Bulls and cows, Jotto, Tennis, Spellbinder, Patterns II, Labyrinth, Superghost (the hidden word behind a bluff) | Each side sees only its own view. A setup phase. Choices made in secret at the same time (Tennis, Spellbinder, Battleship's setup). A computer that guesses, or that holds the secret | **In.** This is the kind that can't be added later: see [`shared-core.md`](shared-core.md), "What must be in the shared parts now" |
| **6. Words** | Hangman, Jotto, Superghost, Balda, Categories | A dictionary (English only, decision 0036) and a letter keyboard | **In, English only.** The shared parts need nothing more than a move that carries a letter, which kinds 1 and 7 need anyway. The dictionary is a kit part, with its licence in the asset register |
| **7. Solo puzzles** | Sudoku, KenKen, Join five played alone | One side and no opponent: a puzzle, its checker and hints | **In.** One side must be allowed by the shared parts now, or never |
| **8. More than two people** | Patterns II, Labyrinth (three or more); Pixel, Connect 4x4, Balda (two to four, playable by two) | A third and fourth seat, inks and tallies for each | **Out.** Every screen, the look's two inks, 1 vs 1 on one phone and online with friends are built for two. Games that can be played by two are built for two. The engine's `Side` holds a number, not two names, so the engine could grow; nothing else does |
| **9. Party, drawing and dice games** | Consequences, Picture consequences, Exquisite corpse, MASH, FLAMES, Beetle, Categories | Several people round one sheet, free writing or drawing judged by people, or dice that decide everything | **Out.** Nothing for a computer to play, and nothing for one player to decide |
| **Not games for this series** | Charlie Charlie challenge; the five journal-writing games; Bertie the Brain, OXO (old computers that played tic-tac-toe); Test Card F; Toss Across (a toy); the television shows; Gomocup, Renju International Federation, RIF rating list (a tournament, a federation, a ranking); the list and topic pages | A ritual, journals, a computer, a toy, television, organisations | **Out** |

## The fit test

The fit test is a short list of questions about a game's rules, set by
[decision 0050](decisions/0050-series-fit-test.md). Anyone can answer them from the rules and
the core's list of parts, without knowing the core's code. It is run on every game before any work
on it starts, and its answer goes on the game's first card, its tracking card from the "New game"
template (`.github/ISSUE_TEMPLATE/game.md`), measured against the core on the day the card is
opened. The fit test is the first step of the playbook for a new game, [`new-game.md`](new-game.md),
which goes on from there to the game's launch.

**What the core holds today.** The answers are measured against the core after the move: the
shared parts of [`shared-core.md`](shared-core.md), plus the parts Pinfold and Sixth Stone bring.
The core keeps a list of its parts in `core/README.md`. Until it exists, this is the list:

| Place | Parts in the core |
| --- | --- |
| Board shapes | Square grid, marks on its points or in its squares (Pinfold). Points anywhere with lines between chosen pairs (Sixth Stone) |
| Ways to pick a move | Tap or drag to one point, with the two-tap check (Pinfold). From one point to another, by drag or two taps (Sixth Stone) |
| Kinds of opponent | A search with a time limit (Pinfold). An exact solver with a best-move share (Sixth Stone) |
| Kit | Campaign, boosters, chests, daily puzzle list, tutorial steps, difficulty bench, puzzle checker |

### The questions

| # | Question | Answers that fit | An answer that is no-go |
| --- | --- | --- | --- |
| 1 | **Players.** How many people play one game? | One (a puzzle) or two. A game master's role that the computer can take | Three or more, all needed |
| 2 | **Turns.** Who acts at each moment? | One side at a time, the same side again for a turn of several actions, or both sides choosing in secret at the same time | Both sides at once in real time, against a clock |
| 3 | **Sight.** What does each side see? | Everything, or each side its own part (a hidden board, a secret word) | |
| 4 | **Board.** What is on the paper? | A board shape the core has (go), or one it lacks (go by adding) | Nothing a screen can hold, even with scrolling |
| 5 | **Moves.** How is a move picked? | A way the core has (go), or one it lacks: a symbol from a set, a free curve, a line tapped, a letter typed (go by adding) | |
| 6 | **Chance.** Is there chance? | None, or chance drawn from the game's seed, so a game replays exactly | Chance that decides everything (no choice for a player) |
| 7 | **Words.** Does it need words? | No, or English words from a dictionary (go by adding: the dictionary) | Free writing that people judge |
| 8 | **The computer.** Can a computer play the other side, or set the puzzle, from the rules alone? | A kind of opponent the core has (go), or one it lacks: a guesser, a mixed strategy for secret choices, a Monte Carlo search (go by adding) | No: the game is the people (fortune telling, party games) |
| 9 | **End.** Does each game end with a result: win, loss, draw, a score or a solved puzzle? | Yes | No winner and no score |

### The answer

- **No-go** if any answer is in the last column. The game needs a change to a shared part that
  shipped games use, or it is not a game the core plays.
- **Go by adding** if every answer fits but at least one names a part the core lacks. The part is
  added in its place for additions ([`shared-core.md`](shared-core.md), "The places for
  additions"). CI checks the claim: the pull request that adds the part carries the `addition`
  label, and fails if it changes any file in a shipped game's folder (its tests and screenshots
  included) or any file of a shared part. If the addition can't pass without such a change, it
  was not an addition, and the answer becomes no-go.
- **Go** if every answer fits with parts the core has. Only the game's own logic goes in its
  folder.

**The shared parts are fixed once a second game ships**, that is, on Sixth Stone's production
launch. Until then a shared part may change in a pull request of its own, so a game that needs one
changed is not no-go yet. After it, changing a shared part takes a new decision record.

A game "as written" is its rules in its own article. Where a small change makes a no-go game fit,
such as a solo version of a game for three, the answer says so, and the changed game takes the
test again as a new game.

## Every game's answer

Against the core after the move (Pinfold and Sixth Stone in it). "Adds" names the parts the game
needs that the core lacks, with the codes of [`shared-core.md`](shared-core.md), "The places for
additions".

### 1. Marks on a board

| Game | Answer | Why |
| --- | --- | --- |
| Dots | **Go** | Pinfold: the core's first game |
| Tic-tac-toe | **Go** | Square grid, marks in squares, tap to place. A solver plays it whole |
| 3D tic-tac-toe | **Go by adding** | Four boards side by side (adds B3) |
| Ultimate tic-tac-toe | **Go** | One 9 × 9 square grid with heavier lines every three; which small board is open is the rules' business |
| Wild tic-tac-toe | **Go by adding** | Each move picks X or O (adds I3, a symbol from a set) |
| Quantum tic-tac-toe | **Go by adding** | A move marks two squares (the core's "from one point to another"); the other side then picks how a cycle collapses (adds I3) |
| Notakto | **Go by adding** | Several 3 × 3 boards (adds B3) |
| Number Scrabble | **Go** | The numbers 1 to 9 as a row of nine squares; taking one is a tap |
| Harary's generalized tic-tac-toe | **Go** | Square grid, marks in squares; the shape to make is the rules' business |
| Nd game | **Go by adding** | Three dimensions or more, drawn as boards side by side (adds B3) |
| Treblecross | **Go** | A 1 × n row of squares; both sides place the same mark |
| Gomoku | **Go** | Square grid, marks on the points; a search plays it |
| Renju | **Go** | Gomoku's board; forbidden moves are rules |
| Connect6 | **Go** | Square grid; two stones a turn is the same side acting again |
| Connect Four | **Go** | Square grid, marks in squares; a tap in a column drops the mark to the lowest free square (rules and the game's own motion) |
| Connect 4x4 | **Go by adding** | Two grids, one behind the other (adds B3). Played by two, though the box allows four |
| Score four | **Go by adding** | A 4 × 4 × 4 board as four layers (adds B3) |
| M,n,k-game | **Go** | Square grid of any size |
| Kaplansky's game | **Go** | Played on a board of fixed size. The article's endless board would need a board that scrolls (adds B7) |
| Order and Chaos | **Go by adding** | Either side places X or O (adds I3) |
| SOS | **Go by adding** | Either side writes S or O (adds I3); a scoring move gives another turn |
| Hex | **Go by adding** | Hex grid (adds B4). A Monte Carlo search plays it better than a search with a scoring rule (adds O5) |
| Col | **Go by adding** | A map of regions, coloured one at a time (adds B5) |
| Pixel | **Go by adding** | A move first slides one of two shared sliders, then places at the crossing it points to (adds I5, sliders) |
| Irensei | **Go** | 19 × 19 square grid, marks on the points; Go captures take marks off, as Pinfold's captures do |
| Bōku | **Go by adding** | Hex board (adds B4); trapping two marbles takes one off |
| Cram | **Go** | Square grid; a domino is picked from one square to the next |
| Domineering | **Go** | As Cram, one side placing upright and the other flat |
| Virus War | **Go** | 10 × 10 square grid, three actions a turn (the same side acting again), killing a mark |
| Klopodavka | **Go** | Virus War's rules with three or four actions a turn |

### 2. Lines between points

| Game | Answer | Why |
| --- | --- | --- |
| Sim | **Go** | Sixth Stone: the core's second game |
| Dots and boxes | **Go** | Points on a grid with lines between neighbours; closing a box gives another turn |
| Shannon switching game | **Go** | Two colours of points, lines between neighbours of one's own colour |
| Join five | **Go** | A line is picked from its first point to its last; the point it adds is the rules' business. Played alone or by two |
| Sprouts | **Go by adding** | Free curves that make new points (adds B6, free drawing, and I4, a free path). The rules need the shape of the drawing, not only its points: the hardest game here to build |

### 3. Taking away

| Game | Answer | Why |
| --- | --- | --- |
| Chomp | **Go** | Square grid; a tap takes a square and everything above and right of it |
| Hackenbush | **Go by adding** | A move cuts one line (adds I6, tap a line); lines no longer joined to the ground fall |

### 4. A piece moving across the paper

| Game | Answer | Why |
| --- | --- | --- |
| Racetrack | **Go** | Square grid; a move taps one of nine points the car can reach; its speed is in the game state |
| Paper soccer | **Go** | Square grid; a move taps the next point, and a bounce gives the same side another move |
| Shisima | **Go** | Nine points on an octagon with lines between them; a move drags a piece from one point to the next |

### 5. Hidden information and secret choices

| Game | Answer | Why |
| --- | --- | --- |
| Battleship | **Go by adding** | Two boards, the player's own and the target (adds B3). Ships placed in a setup phase, both sides at once in secret. A computer that guesses from what it was told (adds O3) |
| Bulls and cows | **Go by adding** | The computer holds a secret number; the player picks digits (adds I3). Played both ways, the computer guesses too (adds O3) |
| Jotto | **Go by adding** | Secret words: an English dictionary (adds K1) and a letter keyboard (adds I3); a computer that guesses (adds O3) |
| Tennis | **Go by adding** | Both sides bid in secret at the same time (a shared part, there from the start); a bid is a number (adds I3); the computer needs a mixed strategy (adds O4) |
| Spellbinder | **Go by adding** | Two gestures a turn, one per hand, chosen in secret at the same time (adds I3 and O4) |
| Patterns II | **No-go** as written | Three players or more, one of them the designer. With the computer as the designer it is a solo puzzle on a 6 × 6 grid, which would be go by adding (I3) |
| Labyrinth | **No-go** as written | Three players or more and a game master. With the computer as the game master, one player in a hidden maze would be go by adding (B3 for the player's own map) |

### 6. Words

| Game | Answer | Why |
| --- | --- | --- |
| Hangman | **Go by adding** | The computer picks a hidden word from a dictionary (adds K1); the player taps letters (adds I3) |
| Superghost | **Go by adding** | Letters added at either end (adds I3), a challenge move, and a dictionary (adds K1) to check words and to bluff |
| Balda | **Go by adding** | A letter placed in a square, then a word traced through the grid (adds I3 and I7, a path through several squares), checked against a dictionary of nouns (adds K1) |
| Categories | **No-go** | Free writing that the players judge, against a timer |

### 7. Solo puzzles

| Game | Answer | Why |
| --- | --- | --- |
| Sudoku | **Go by adding** | One side, a 9 × 9 square grid with box lines, digits picked from a set (adds I3); the puzzle checker and hints are kit |
| KenKen | **Go by adding** | As Sudoku, with cages drawn by the game |

### 8 and 9. More than two people; party, drawing and dice games

| Game | Answer | Why |
| --- | --- | --- |
| Consequences | **No-go** | Several people folding one sheet and writing freely |
| Picture consequences | **No-go** | The same, drawing |
| Exquisite corpse | **No-go** | The same, words or pictures |
| MASH | **No-go** | Fortune telling: no winner |
| FLAMES | **No-go** | Fortune telling from two names: no winner |
| Beetle | **No-go** | The die decides everything |

Patterns II and Labyrinth are under kind 5, Categories under kind 6. Pixel, Connect 4x4 and Balda
are played by two.

### Pages that are not games for this series

| Page | Answer | Why |
| --- | --- | --- |
| Charlie Charlie challenge | **No-go** | A ritual with two pencils, not a game between players |
| Apothecaria, Colostle, Field Guide to Memory, Koriko: A Magical Year, Thousand Year Old Vampire | **No-go** | Journal-writing games: one person writing freely |
| Toss Across | **No-go** | A toy: bean bags thrown at a board |
| Bertie the Brain, OXO | Not a game | Old computers and programs that played tic-tac-toe, which is answered above |
| Test Card F | Not a game | A television test card that shows a game of noughts and crosses |
| Television shows based on tic-tac-toe (All-Star Squares, Bragging Rights!, Celebrity Squares, its American show, Hip Hop Squares, Hollywood Squares and its subcategory, Match Game-Hollywood Squares Hour, Nashville Squares, Storybook Squares, Tic-Tac-Dough) | Not a game | Quiz shows |
| Gomocup, Renju International Federation, RIF rating list, and Renju's subcategories (competitions, players, opening rules) | Not a game | A tournament, a federation, a ranking. Renju itself is answered above |
| Four-in-a-row, Tic-tac-toe variants, Paper-and-pencil game, Игры на бумаге | Not a game | Pages about other games |

### Totals

| Answer | Games |
| --- | --- |
| Go | 24, Dots and Sim among them |
| Go by adding | 25 |
| No-go | 16: Patterns II and Labyrinth as written, Categories, the six party and dice games, the Charlie Charlie challenge, the five journal-writing games and Toss Across |

The most common addition is a symbol picked from a set (I3): 13 games need it, KenKen among them.
Next come several boards side by side (B3), for 6 games, and a computer that guesses (O3), for 3.
