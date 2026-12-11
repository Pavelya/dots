# 0057: The series' test plan

**Date:** 2026-12-11 · **Status:** accepted

## Context

After the split, one repository holds the core and several games (`docs/series/shared-core.md`).
A change to the core can break every game at once, and each game ships as its own app (decision
0051). Decision 0050 already says that every pull request runs every game's tests and screenshots,
and that a pull request labelled `addition` must not change a shipped game or a shared part. This
record says how the tests are organised, which run when, how long they may take, and how we know
they catch bugs.

**Today's tests,** at commit `5d9db97` (2026-12-11):

| Kind | Size | Time in CI | What it protects |
| --- | --- | --- | --- |
| Engine tests (`:engine:test`) | 44 files, 439 tests | about 30 s | The rules of Dots, the computer, the campaign and every level file, the daily puzzle, the game log and records |
| CLI tests (`:cli:test`) | 10 files, 36 tests | about 12 s | The asset register, `check-levels`, `log-check`, the privacy and terms pages, the reports |
| App tests (Robolectric) | 82 files, about 600 tests | about half of 3 min | Flows between screens, saved data and its recovery, the shop, ads, age, analytics, sound, vibration, motion timings |
| Screenshot tests (Roborazzi) | 26 files, 489 tests, 793 reference images | about half of 3 min | What every screen draws, in each theme, light and dark, on phones and tablets (decision 0021) |
| Lint and the debug build | | the rest of the job | Lint's warnings, which fail the build; an APK that installs |
| Release build | its own job | 3.7 to 6.4 min | The shrunk store bundle builds, and the constructors libraries call by reflection survive (Q-09) |
| Commit identity | its own job | about 15 s | No personal email in a commit |

The test job took 6.0 to 8.4 minutes (median 6.2) over the last 5 runs on `main`, and the release
build runs beside it. The app's tests take about 3 minutes of the job, split about evenly between
screenshot and other tests (per-class times from run 47493534958's report). The release workflow
runs every test again on the tagged commit. Not in CI: the computer's benches, `check_inventory.sh`
and the phone checks.

Sixth Stone's CI in Gnome-Grove runs its engine and CLI tests (24 files, its bench included) in a
job of 3.2 to 3.7 minutes.

## Decision

**Three layers of tests.**

1. **The core's own tests.** `core:engine`, `core:cli` and `core:app` test their own code. They
   never use a real game's code. Where a test needs a game, it uses **the test game**, a tiny game
   kept in the core's test code: noughts and crosses on 3 × 3, where both sides first pick a
   secret square at once (a `Both` turn) that the other side's view hides, played as a best of 3,
   with a one-side puzzle setting and the first player drawn from the seed. It uses every shared
   part of the engine, including those Pinfold doesn't (one side, a `Both` turn, a hidden part, a
   match). A test of `core:app` that needs a look uses a plain test look, never a game's. Tests
   follow their code: a test of a core screen moves with it, and a test of a game's rules or look
   stays in the game. The core takes no screenshots of its own: each game's screenshots draw the
   core's screens in that game's look, which is what players see (`inventory.md`).
2. **The shared test kit.** A test library of `core:engine` that every game's engine tests call
   once with the game's rules. Its checks are listed below. The kit's own tests run it on the test
   game, where every check passes, and on broken copies of the test game, one for each check, where
   that check fails.
3. **Each game's own tests.** Its engine, CLI and app tests, and its screenshots, in its own
   folder: its rules, its computer, its levels and their proofs, its look and its board. A game's
   bench that fits the game's budget runs in its tests; a longer one (Pinfold's 160-game tiers) is
   run by the card that changes the computer or the levels.

**The shared test kit's checks.** The game gives the kit its rules, a few setups, a way to pick a
random legal move, its opponent, a bound on the number of moves in a game, and, if it hides
anything, a way to change only what a side may not see. The kit plays about 20 games per setup
from fixed seeds and checks every position:

| # | Check | It fails when |
| --- | --- | --- |
| 1 | **A record replays exactly** | A game's record, written as text, read back and replayed, gives a different text, or a different view, turn or result after any move. A record cut after any move doesn't restore that position |
| 2 | **One seed, one game** | Two starts from the same setup and seed differ, or two games played with the same seeds give different records |
| 3 | **A move's text reads back** | Reading a move's text doesn't give the same move, or the text isn't one word (it has a space or a `\|`) |
| 4 | **No illegal move is offered** | The game's move picker, its opponent or its hint gives a move that isn't legal for that side there. A move the rules call illegal is applied, or changes the state |
| 5 | **The opponent always answers** | With a clock that says "stop now" at once, the opponent gives no move, or an illegal one |
| 6 | **The opponent reads only its view** | Two states that differ only in what the opponent's side can't see make it choose different moves with the same seed |
| 7 | **A view never shows the other side's hidden information** | Two states that differ only in what a side can't see give that side different views |
| 8 | **The turn and the end agree** | The turn isn't over but there is a result, or a side to act has no legal move; the turn is over but there is no result, or a move is still legal; a game runs past the game's bound |
| 9 | **The result is whole** | With two sides, one doesn't lose when the other wins, or one draws alone; a score is given for one side only; with one side, the result isn't "solved" or "not solved" |
| 10 | **A booster that can't be used is never legal** | A move that names a booster is legal while the rules give a reason the booster can't be used |
| 11 | **A state never changes** | Applying a move, or resolving a `Both` turn, changes the state it was given or the views read from it. Undo keeps every state, and the opponent searches from them |

The kit takes at most 1 minute per game. For Pinfold, which hides nothing, checks 6 and 7 pass
trivially; the test game is what proves they work.

**Which tests run on which change.**

| Change | What runs |
| --- | --- |
| **Every pull request,** whatever it changes (core, a game, docs, Gradle, workflows, Dependabot) | The core's tests; every game's tests, kit run and screenshots; lint; each game's debug and release builds; the commit identity check |
| A pull request labelled `addition` | All of the above, plus the `addition` job: it fails if the pull request changes any file in a shipped game's folder or any shared-part file (decision 0050; A-58 builds it). Until Sixth Stone's production launch (R-22), a shared part changes only in a pull request of its own, and every shipped game is tested again |
| A push to `main` | The same as a pull request |
| A game's release tag (`pinfold-v1.3.0`) | Everything a pull request runs, on the tagged commit, then that game's release bundle and upload |
| Weekly, and by hand | Mutation testing of `core:engine`, below |

CI has one job for the core and one for each game, in parallel; each game's job builds the core
and that game. So a pull request takes as long as its slowest job, however many games there are,
and running every game costs only Actions minutes, which are free for a public repository. No test
is retried automatically: a test that fails without a reason gets a card.

**The time budget.**

| What | Budget | Today |
| --- | --- | --- |
| A pull request's CI: its slowest job | 10 minutes, with any number of games | 6.2 minutes (median), one game |
| The core's job | 5 minutes | Not there yet |
| A game's job: building the core and the game, its tests, screenshots, lint and builds | 10 minutes | Pinfold 6.2, Sixth Stone about 3.5 |
| A game's tests (Gradle's test tasks, in CI) | 6 minutes | Pinfold about 3.7 |
| The kit, per game | 1 minute | Not there yet |

Times are the median of the last 5 runs on `main`, so one slow runner doesn't count. F-18 measures
them first, and each stage gate (Q-19, and Sixth Stone's launch) checks them. A session that sees
a budget broken opens a card. The fixes, in this order:

1. Split the slow job: its screenshots in a job of their own, or its tests in two forks.
2. Gradle's build cache, so a test task whose inputs didn't change comes from `main`'s cache.
3. Only then: a pull request that changes nothing outside `games/<slug>/` skips the other games'
   jobs.

A test is never removed or weakened to meet the budget, except in a card that says so.

**How we know the tests work.**

- **The kit's checks** each fail on a broken copy of the test game (above), as tests that stay in
  the core, so they keep proving it.
- **A planted bug in each shared part.** The card that moves or builds a shared part changes one
  line of it on a scratch branch and shows a test failing, in its pull request. Q-18 does this for
  the parts in the engine (sides, the turn, a move, views, the result, the record, the match, the
  opponent, the level format, a level's end); A-57 for the three in the app (the saved data, the
  look, the board view's frame). The planted bug is never merged.
- **Mutation testing of `core:engine`** with PIT (pitest.org), which changes the compiled code in
  many small ways and counts the changes no test notices. Q-18 runs it once and records the time
  and the score. If a run takes 30 minutes or less, a workflow runs it weekly and by hand and keeps
  the report; there is no pass mark. Before Sixth Stone's launch fixes the shared parts (decision
  0050), every change that survives in a shared part's code gets a test, or a line in the pull
  request saying why it is harmless. If a run takes longer than 30 minutes, it is run only by hand,
  for that check before the launch.

## Consequences

- G-47 starts the test game, and the cards that move each shared part (G-48 to G-53) grow it.
- Q-18 builds the kit with the eleven checks, its broken test games, the engine's planted bugs and
  the first PIT run. It runs after G-53, so it waits for G-50, G-52 and G-53 as well as G-49.
- F-18 measures today's times against the budget. F-19 gives the core's modules a job of their own.
  F-22 makes CI one job for the core and one for Pinfold. F-23 adds Sixth Stone's job, with its
  kit run and its bench in its tests. R-18's release workflow runs every check before a release.
  A-57 plants the three app bugs. Q-19 and R-22 check the budget, and R-22 the PIT survivors.
- `shared-core.md`'s target for move 4 (under 10 minutes with two games) becomes the budget for any
  number of games.
