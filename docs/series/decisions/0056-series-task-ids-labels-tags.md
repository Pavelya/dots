# 0056: Several games in one repository: task IDs, labels, tags and session rules

**Date:** 2026-12-11 · **Status:** accepted

## Context

Sixth Stone's code and cards move into this repository after the split: F-23 brings its code and
docs into `games/sixthstone/`, and F-24 opens its open and planned cards here. Today its cards
live in Gnome-Grove, numbered the way Pinfold's are, by phase letter and number.

**Every one of its task IDs clashes with a Pinfold ID.** Gnome-Grove has 40 issues, and its docs
name 5 more IDs that have no issue (A-01, P-02, X-03, X-04, X-05). Of the 45, 41 are the same
string as a Pinfold task (its G-19 and Pinfold's G-19). The other 4 only look alike: Pinfold's
first foundation cards are F-1 to F-9, so Sixth Stone's F-01 is not Pinfold's F-1 as a string, but no
reader would keep them apart. The table at the end lists all 45. CLAUDE.md says every task has one
name, so the clash has to be settled before the two meet.

There were three ways to name the cards:

- **A game code in front.** Pinfold, the core and the series keep the IDs they have. Every other
  game's IDs start with a two-letter code: SS-G-19. This is how decision 0054 numbers records:
  one line shared by the series and Pinfold, and every other game its own.
- **One shared number line.** All games share one number per letter, and a label says which game.
  F-24 would give each carried card the next free number (Sixth Stone's G-19 would become about
  G-54). Its docs, records, code comments and git history would keep the old numbers, so each old
  ID would have to be written "Gnome-Grove's G-11", and the new names could only be known when
  F-24 runs.
- **A number offset.** Shared letters, with 100 added to Sixth Stone's numbers (G-119). The ID
  alone doesn't say which game, and it clashes again once Pinfold's G line reaches 100.

Today each game also has its own tracker page, "Pinfold road to launch" and "Sixth Stone tracker",
each with its own red line and the other repository's cards shown as link rows.

On 2026-12-11 the owner chose a game code, one tracker page per game, a CLAUDE.md per game folder,
and milestones per game and phase.

## Decision

**Each game has a slug and, after the first game, a code.**

| Game | Slug | Code |
| --- | --- | --- |
| Pinfold | `pinfold` | none |
| Sixth Stone | `sixthstone` | `SS` |

The slug is one lowercase word. It names the game's folder (`games/sixthstone/`), its Gradle
modules (`:games:sixthstone:app`), its label (`game:sixthstone`) and its release tags
(`sixthstone-v0.2.0`). The code is two capital letters, used only in task IDs. A later game gets
both on its first card.

**Task IDs.**

- Pinfold, the core and the series share one line of IDs, a letter and a number, as now:
  G-14, G-47. The cards about Sixth Stone already opened here (F-23, F-24, A-58, R-19 to R-22,
  A-59) keep their IDs.
- Every other game's ID starts with its code and a hyphen: SS-G-19. Its numbers go on from its own
  line, so a Sixth Stone ID keeps its number and gains `SS-`. The table below gives every name.
- Sixth Stone's next free numbers today are SS-A-02 (SS-A-01 is the planned board view),
  SS-D-09, SS-F-06, SS-G-23, SS-P-04, SS-V-03 and SS-X-07. A letter it has not used yet starts
  at 01 (SS-R-01). SS-F-03 is never used: it was an old planned name for the move, which is
  Pinfold's F-23.
- From now on, this repository writes Sixth Stone's IDs with the code: SS-G-19, not "Sixth Stone's
  G-19". Inside Gnome-Grove its IDs stay as they are until the move.
- Branches, commits and pull request titles start with the whole ID: `task/SS-G-19-core-levels`,
  "SS-G-19 Join the level checker and bench to the core's levels". The prompt is "Work on SS-G-19".
- `gh issue list --search "G-19 in:title"` also finds "SS-G-19 …", so a session takes the issue
  whose title starts with the whole ID and a space.

**Labels.** Every card carries one scope label, besides `agent`, `human`, `blocked`, `decision`
and `draft`:

- `core`: the shared code, and the series' docs, decisions, accounts and the move itself;
- `game:pinfold`: Pinfold only;
- `game:sixthstone`: Sixth Stone only, including R-20, A-59, R-21 and R-22.

**Milestones.** Pinfold's milestones keep their names. Core cards stay in the "Series"
milestones. Sixth Stone's cards go in its own milestones, one per phase, named "Sixth Stone: Game
design", "Sixth Stone: App" and so on, made when the first card needs one.

**Release tags.** Each game is released from tags that start with its slug: `pinfold-v1.3.0`,
`sixthstone-v0.2.0`. The version number after the prefix follows decision 0031 for each game.
Pinfold's existing `v*` tags stay as they are. The release workflow reads them as Pinfold's until
the first `pinfold-` tag (R-18). The old `poc-v*` tags are Pinfold's POC builds.

**Tracker pages.** One page per game, each with its own red line. A card sits on its label's page:
`core` and `game:pinfold` on "Pinfold road to launch", `game:sixthstone` on "Sixth Stone tracker".
Each page shows the other page's cards it waits for as link rows, as now. Once Sixth Stone's cards
are here, its page's red line is its own launch (R-22).

**Session instructions.** The root `CLAUDE.md` keeps what every game shares: the layout of `core/`
and `games/`, the session protocol, task IDs, labels, the line and the rules. Each game's
`games/<slug>/CLAUDE.md` holds that game's layout, commands, design inputs and tracker page. The
root protocol says: for a card labelled `game:<slug>`, read `games/<slug>/CLAUDE.md` before
starting.

### Two examples

| | Pinfold: G-14 | Sixth Stone: SS-G-19 |
| --- | --- | --- |
| Title | G-14 Remove the unused EXPERT strength | SS-G-19 Join the level checker and bench to the core's levels |
| Labels | `game:pinfold`, `agent` | `game:sixthstone`, `agent` |
| Milestone | 3 Game design | Sixth Stone: Game design |
| Branch | `task/G-14-remove-expert` | `task/SS-G-19-core-levels` |
| Instructions | `CLAUDE.md`, then `games/pinfold/CLAUDE.md` | `CLAUDE.md`, then `games/sixthstone/CLAUDE.md` |
| Tracker row | "Pinfold road to launch" | "Sixth Stone tracker" |
| Released in | `pinfold-v1.3.0` (after R-18) | `sixthstone-v0.2.0` |

A core card such as G-47 (sides and turns in the core) is labelled `core`, sits in "12 Series:
Split" and has its row on Pinfold's page.

## Consequences

- **F-16** creates the three labels, puts one on every open issue, and adds the ID, label and
  search rules above to `CLAUDE.md`.
- **F-22** moves Pinfold's own parts of `CLAUDE.md` (layout, commands, design inputs, its tracker
  page) to `games/pinfold/CLAUDE.md`, when Pinfold's app moves. Until then the root file holds
  everything.
- **R-18** makes the release workflow read `pinfold-v*` and `sixthstone-v*`.
- **F-23** brings Gnome-Grove's `CLAUDE.md` as `games/sixthstone/CLAUDE.md`, cut to Sixth Stone's
  own parts, and writes Sixth Stone's IDs with `SS-` in its moved docs and code comments. Its
  decision records and the commits from before the move keep their text. In them an ID without a
  code is Sixth Stone's own, and `games/sixthstone/CLAUDE.md` says so.
- **F-24** opens each carried card under its new name, labelled `game:sixthstone`, in its
  milestone, and moves the rows of R-20, A-59, R-21 and R-22 to Sixth Stone's page.
- `docs/series/check_inventory.sh` reads task IDs with `^[A-Z]-[0-9]+`, and only from pull
  requests merged between 2026-11-21 and 2026-12-07, so it needs no change. A later check that
  reads IDs from titles matches `^([A-Z]{2}-)?[A-Z]-[0-9]+`.
- Decision records keep their numbers as decision 0054 set: one line for the series and Pinfold,
  "Sixth Stone's decision 0003" for Sixth Stone's.

## Every ID that clashes today

Each Sixth Stone ID, its name from now on, and the Pinfold task with the same ID. The F rows only
look alike: Pinfold's are F-1 to F-5.

| Sixth Stone's ID | Its name | Sixth Stone's task | Pinfold's task |
| --- | --- | --- | --- |
| A-01 | SS-A-01 | The board view (planned in `docs/start-here.md`) | A-01: Navigation for the full game |
| D-01 | SS-D-01 | Board, pieces and the look on the canvas | D-01: References |
| D-03 | SS-D-03 | Motion: the signature moments first | D-03: Notebook theme specification |
| D-04 | SS-D-04 | Design gate | D-04: Piece shapes and colour-blind safety |
| D-05 | SS-D-05 | Points drawn as rune stones | D-05: Screens and flows |
| D-06 | SS-D-06 | Align the design docs with Moss and Ember | D-06: Wireframes |
| D-07 | SS-D-07 | A map page on the canvas | D-07: Canvas: the game in the chosen look |
| D-08 | SS-D-08 | Motion GIFs redraw the same on every run | D-08: Motion storyboard |
| F-01 | SS-F-01 | Start the Kotlin project | F-1: Green CI and automatic dependency updates |
| F-02 | SS-F-02 | Check the core/Sim table against G-30's write-up | F-2: Session workflow: CLAUDE.md, PR and issue templates, guardrails |
| F-04 | SS-F-04 | Rename the game to Sixth Stone | F-4: Go public and protect main |
| F-05 | SS-F-05 | Line up with the series plan | F-5: Move every task into GitHub Issues |
| G-01 | SS-G-01 | Sim rules in the engine | G-01: Level format |
| G-02 | SS-G-02 | The solver and the precomputed 6-point table | G-02: Mission types |
| G-03 | SS-G-03 | The computer opponent and a terminal game | G-03: Puzzle checker |
| G-04 | SS-G-04 | 7-point feasibility | G-04: Boosters in the engine |
| G-05 | SS-G-05 | Measure Pebble, Twin Spin and the bosses' counterplay | G-05: Boss rules |
| G-06 | SS-G-06 | Level checker and difficulty bench: Sim's part | G-06: Board shapes and special points |
| G-07 | SS-G-07 | The daily puzzle list | G-07: Computer that errs like a person |
| G-08 | SS-G-08 | Charm rules in the engine | G-08: Stars |
| G-09 | SS-G-09 | Draws on 6 and 7 points with pebbles | G-09: World 1 levels |
| G-10 | SS-G-10 | Should a perfect computer also hold out when it is losing? | G-10: Worlds 2 to 4 |
| G-11 | SS-G-11 | The hold-out switch for bosses | G-11: Difficulty curve |
| G-12 | SS-G-12 | The computer plays 7 points from the folded solver | G-12: Daily puzzle generator |
| G-13 | SS-G-13 | Is the 6-point table still needed? | G-13: Capture details for animation |
| G-14 | SS-G-14 | Holding out after a Pebble charm on 7 points | G-14: Remove the unused EXPERT strength |
| G-15 | SS-G-15 | Drop the 6-point table: the computer searches 6 points | G-15: Varied computer moves |
| G-16 | SS-G-16 | Pebbles on 6 points through the folded solver | G-16: Attack and defence balance |
| G-17 | SS-G-17 | Prove boss rounds with announced tricks | G-17: Computer that plays toward the level's goal |
| G-18 | SS-G-18 | Measure the charms and boss tricks on 7 points | G-18: Timed games |
| G-19 | SS-G-19 | Join the level checker and bench to the core's levels | G-19: Grounded groups can be captured across a diagonal step |
| G-20 | SS-G-20 | Make Magpie's boss rounds winnable | G-20: Puzzle checker for boss turns |
| G-21 | SS-G-21 | Hold out after a Pebble on 7 points, with a time limit | G-21: Computer sees the whole board before its first dot |
| G-22 | SS-G-22 | Win-or-loss moves after a mid-game pebble on 7 points | G-22: Puzzles that get harder across the worlds |
| P-01 | SS-P-01 | POC charter | P-01: Approve the charter |
| P-02 | SS-P-02 | A separate POC build (dropped by its decision 0004) | P-02: Engine additions for the POC |
| P-03 | SS-P-03 | POC decision: go without a human test | P-03: App skeleton and CI |
| V-01 | SS-V-01 | Make the picture sheets | V-01: Asset register and prompt rules |
| V-02 | SS-V-02 | Make the music and source sounds | V-02: Theme system |
| X-01 | SS-X-01 | Decision: the game's name | X-01: Decision: The name |
| X-02 | SS-X-02 | Decision: audience | X-02: Decision: Buy a domain |
| X-03 | SS-X-03 | Decision: 7 points earlier than World 6? (`docs/start-here.md`, "Open decisions") | X-03: Decision: Prices and ad caps |
| X-04 | SS-X-04 | Decision: Turn timer (same table) | X-04: Decision: Hole edges in odd boards |
| X-05 | SS-X-05 | Decision: A second language (same table) | X-05: Decision: One dot closing several chains |
| X-06 | SS-X-06 | Decision: Six Stones' own look | X-06: Decision: Free play ending |
