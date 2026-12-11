# 0050: The fit test and its go / no-go rule

**Date:** 2026-12-10 · **Status:** accepted

## Context

The series' games share one core (`docs/series/shared-core.md`). Each new game must be checked
before any work on it starts: can the core play it as it is, can it play it if a part is added,
or not at all? Decision 0049 set which kinds of paper game are in scope. `docs/series/games.md`
proposes a test of nine questions and three answers, and answers it for every game on the list.
On 2026-12-10 the owner accepted the test, the CI check for "go by adding", and the moment the
shared parts become fixed.

## Decision

**The test.** Nine questions about a game's rules. Questions 1 to 3, 6, 7 and 9 are answered from
the rules alone. Questions 4, 5 and 8 also read the core's list of parts (`core/README.md`; until
it exists, the table "What the core holds today" in `games.md`), but never the core's code.

| # | Question | Answers that fit | An answer that is no-go |
| --- | --- | --- | --- |
| 1 | **Players.** How many people play one game? | One (a puzzle) or two. A game master's role that the computer can take | Three or more, all needed |
| 2 | **Turns.** Who acts at each moment? | One side at a time, the same side again for a turn of several actions, or both sides choosing in secret at the same time | Both sides at once in real time, against a clock |
| 3 | **Sight.** What does each side see? | Everything, or each side its own part | |
| 4 | **Board.** What is on the paper? | A board shape the core has (go), or one it lacks (go by adding) | Nothing a screen can hold, even with scrolling |
| 5 | **Moves.** How is a move picked? | A way the core has (go), or one it lacks (go by adding) | |
| 6 | **Chance.** Is there chance? | None, or chance drawn from the game's seed | Chance that decides everything |
| 7 | **Words.** Does it need words? | No, or English words from a dictionary (go by adding) | Free writing that people judge |
| 8 | **The computer.** Can a computer play the other side, or set the puzzle, from the rules alone? | A kind of opponent the core has (go), or one it lacks (go by adding) | No: the game is the people |
| 9 | **End.** Does each game end with a result: win, loss, draw, a score or a solved puzzle? | Yes | No winner and no score |

**The three answers.**

- **No-go** if any answer is in the last column: the game needs a change to a shared part, or it
  is not a game the core plays (decision 0049's scope).
- **Go by adding** if every answer fits, but at least one names a part the core lacks. The part
  is added in its place for additions (`shared-core.md`, "The places for additions"), in the core,
  for every later game to use.
- **Go** if every answer fits with parts the core has. Only the game's own logic goes in its
  folder.

A game is tested as its rules are written. If a small change makes a no-go game fit (a solo
version of a game for three), the changed game takes the test again as a new game.

**CI checks "go by adding".** The pull request that adds a part carries the `addition` label. For
a pull request with that label, a CI job fails if it changes any file in a shipped game's folder
(its tests and screenshots included) or any file of a shared part. Both lists are kept in
`core/README.md`. Every game's tests and screenshots run on the same pull request, as on every
pull request. If the addition can't pass without such a change, it was not an addition, and the
game's answer becomes no-go.

**The shared parts are fixed once a second game ships.** "Ships" means the second game's first
production release on Google Play (Sixth Stone's launch, R-22). Until then a shared part may
change, in a pull request of its own, never in an addition, with every shipped game tested again.
After that, changing a shared part takes a new decision record, which names every shipped game
to be tested again by hand.

**Each game's first card carries its fit-test answer:** the nine answers, the answer, and the
codes of the parts it adds. It is measured against the core's list of parts on the day the card
is opened. The answers in `games.md` are a starting point, measured against the core after the
move.

## Consequences

- The task template has a "Fit test" section, filled only on a new game's first card.
- A-58 adds the first parts (B2 and I2), so it builds the `addition` CI job and the two lists in
  `core/README.md`. Q-17's test plan includes the job in "which tests run on which change".
- Before Sixth Stone launches, a game that needs a shared part changed is not no-go: the shared
  part changes first, in its own pull request, and the game is then go or go by adding. After the
  launch it is no-go, unless a new decision changes the shared part.
- A no-go answer is not final for the series: decision 0049's scope and the shared parts can
  change by a new decision. It is final for the game as tested.
