# 0049: The kinds of paper game in the series' scope

**Date:** 2026-12-10 · **Status:** accepted

## Context

Pinfold is the first game of a series of paper games built on one shared core
(`docs/series/shared-core.md`). The core's shared parts are fixed once a second game ships. After
that, a kind of game they leave out can come back only through a change to a shared part, and
every shipped game must then be tested again by hand.

`docs/series/games.md` sorts every game on Wikipedia's lists of paper-and-pencil games into nine
kinds, plus pages that are not games, and proposes a scope. On 2026-12-10 the owner accepted the
proposal, and chose to keep a small hedge for games of more than two people.

## Decision

| Kind | Games, for example | Scope | Why |
| --- | --- | --- | --- |
| 1. Marks on a board | Dots, Gomoku, Connect Four, Hex | **In** | Pinfold is one, and most of the list is |
| 2. Lines between points | Sim, Dots and boxes, Sprouts | **In** | Sixth Stone is one |
| 3. Taking away | Chomp, Hackenbush | **In** | It needs no shared part of its own, as long as the shared parts never assume a move adds something |
| 4. A piece moving across the paper | Racetrack, Paper soccer, Shisima | **In** | It needs no shared part that kinds 1 and 2 don't |
| 5. Hidden information and secret choices | Battleship, Tennis, Bulls and cows | **In** | A view per side and secret choices at the same time can't be added beside the shared parts later, so they go in now or never |
| 6. Words | Hangman, Jotto, Superghost, Balda | **In, English only** | It needs only a move that carries a letter, which kinds 1 and 7 need anyway. Its dictionary is a kit part. English only follows decision 0036 |
| 7. Solo puzzles | Sudoku, KenKen | **In** | One side must be allowed by the shared parts now, or never |
| 8. More than two people | Patterns II, Labyrinth | **Out**, with a hedge in the engine | Every screen, the look's two inks, 1 vs 1 on one phone and games with friends are built for two |
| 9. Party, drawing and dice games | Consequences, MASH, FLAMES, Beetle, Categories | **Out** | Nothing for a computer to play, and nothing for one player to decide |
| Pages that are not games | Charlie Charlie challenge, journal-writing games, Toss Across, quiz shows, tournaments | **Out** | A ritual, a journal, a toy, television or an organisation, not a game between players |

**The hedge for kind 8.** A side is a number (`Side(index)`: 0, or 0 and 1), not two fixed names.
The engine's shapes could then grow past two without renaming every side. Nothing else is built for
more than two: a game still has one side or two, and the screens, the look and the tallies stay
two-sided.

## Consequences

- The shared parts hold what kinds 1 to 7 need, including the six parts that can't be added later
  (`shared-core.md`, "What must be in the shared parts now"): one side or two, both sides choosing
  in secret at once, a view per side, several moves in a row, a match of several rounds, and chance
  only from the game's seed.
- "In scope" does not mean built. Board shapes, ways to pick a move and kinds of opponent are added
  only when a game being made needs them (`shared-core.md`, "The places for additions").
- The fit test (X-21) is measured against this scope. A game that needs three people or more is
  no-go. A game whose box allows more but plays well with two (Pixel, Connect 4x4, Balda) is built
  for two. A game whose game master the computer can take (Patterns II, Labyrinth) takes the test
  again as a new game.
- Word games ship with an English dictionary only. Each dictionary enters with a row in the asset
  register (`docs/assets.md`), like any other asset.
- Letting kind 8 or kind 9 in later takes a new decision and a change to the shared parts, with
  every shipped game tested again by hand. The hedge makes that change smaller in the engine, not
  in the screens.
