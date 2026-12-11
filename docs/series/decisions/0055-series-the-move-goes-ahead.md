# 0055: The move to a shared core goes ahead after the launch

**Date:** 2026-12-11 · **Status:** accepted

## Context

G-30's write-up (`docs/series/shared-core.md`) plans how Pinfold's repository becomes the series':
the general parts of Pinfold become a shared core, Pinfold runs on it, and then Sixth Stone moves
in and launches as a second app. It asks the owner for one of three answers:

- **Go:** the move starts after the launch (R-07), in the write-up's order.
- **Wait:** the move waits until a date or an event, then the owner decides again.
- **Stop:** Pinfold stays one game, and Sixth Stone goes on in its own repository, Gnome-Grove.

The facts the answer rests on:

- **Most of Pinfold is not Dots.** Between 56% and 74% of Pinfold's code is core or kit: the
  screens' frame, the campaign, the daily puzzle, the money, sound, motion and the stores
  (`inventory.md`, "The code in numbers"). Sixth Stone needs all of it.
- **The core's shapes were checked** against 65 paper games and against Sixth Stone's own engine,
  which already has a view per side, a game record and reasons a booster can't be used
  (`shared-core.md`, "The split in depth").
- **The rules for several games are settled.** Decisions 0049 to 0054 set the scope, the fit test,
  one app per game, the studio, each game's own cosmetics and the series' records.
- **The move is in small steps.** It is about 20 pull requests, and Pinfold builds, passes its
  tests and can be released after each one. The move can pause between any two. The move's cards
  already exist: stage II, the split (milestone "12 Series: Split", F-19 to Q-19); stage III,
  Sixth Stone moves in (milestone 13); stage IV, the second game (milestone 14).
- **The line already places the split** after the first two updates after the launch (v1.1.0, and
  World 5 as v1.2.0) and after accessibility, chest rewards and the studio mark. World 5 waits for
  about 4 weeks of player data, so the first monthly numbers (R-08) are in before the split starts.

On 2026-12-11 the owner chose go, with the split where the line has it.

## Decision

**Go.** The move to a shared core goes ahead as `shared-core.md`, "The move", describes it.

- **It starts after the launch,** and not before: every stage II card waits for R-07.
- **The split runs where the line has it:** after v1.1.0, World 5 (v1.2.0), and accessibility,
  chest rewards and the studio mark. After that, its moves run between Pinfold's releases.
- **Pinfold's releases come first.** When a release and a move are both ready to start, the
  release goes first, and the move waits between two moves. No move holds back a release.
- **Then the next stages,** each after the one before: Sixth Stone moves in after Q-19 (Pinfold
  released from the new layout), and its own launch follows.

Waiting for the launch numbers was the other choice. It is not needed: because of the order above,
those numbers are in before the split starts. Stopping would leave Sixth Stone to rebuild or copy
Pinfold's frame, and then two copies to keep up: every fix and every Play policy change made twice.

## Consequences

- The cards of milestone 12 have X-26's "go". Each keeps its `blocked` label until R-07 is closed,
  and still waits for the cards its "Depends on" names.
- The cards of milestones 13 and 14 are unchanged. They wait for Q-19, which waits for this
  decision through stage II.
- Stage I (milestone 11) runs now, as before. It changes nothing in the app.
- Sixth Stone's line in Gnome-Grove stays as it is: its red line is the move into this repository
  (F-23).
- Stopping or pausing the whole move later takes a new record. A pause between two moves for a
  release does not.
