# 0062: Every new game starts in the series' repository

**Date:** 2026-12-14 · **Status:** accepted

## Context

The series' games share one core, in one repository, `dots` (`docs/series/shared-core.md`). Its
first two games were started differently:

- **Pinfold** began in this repository, which becomes the series' repository after the split
  (moves 1 to 23).
- **Sixth Stone** began in a repository of its own, Gnome-Grove, on 2026-11-30, because the core
  did not exist yet. Its rules, solver, computer, decisions and design pages were built there, with
  its own `CLAUDE.md`, task cards, tracker page and CI.

Starting apart has a cost that comes later, all at once:

- **F-23** moves Gnome-Grove's `engine`, `cli`, `docs` and decisions into `games/sixthstone/` with
  their history, and reshapes its `Player`, records and level fields onto the core's shapes.
- **F-24** opens every open and planned card again here, under new IDs, because 41 of its 45 IDs
  were the same strings as Pinfold's (decision 0056), and closes the old issues.
- **R-19** checks that nothing is left in Gnome-Grove (issues, branches, workflows, secrets) and
  archives it.
- Until the move, the two repositories kept a second tracker page, a second `CLAUDE.md` and a
  second set of templates in step with this one by hand (Gnome-Grove's F-05), and a gap in the core
  found there had to be carried here as a comment on F-19.

None of that work makes the game better. It exists only because the game started somewhere else.

On 2026-12-13 the owner decided that once Pinfold is on Google Play and Sixth Stone has moved in,
the series has one repository, and that no game ever gets one of its own again.

## Decision

- **One repository.** After F-23, the series has one repository: this one. Gnome-Grove is archived
  (R-19).
- **Every new game starts here,** in `games/<slug>/`, from its first card: its cards are issues
  here, its docs and decisions are in its folder, and its code is built on the core from its first
  line. No game gets a repository of its own, not even for a while.
- **It follows the playbook,** [`docs/series/new-game.md`](../new-game.md): the stages from
  picking the paper game to the launch, the cards each stage opens, and the "New game" tracking
  card (`.github/ISSUE_TEMPLATE/game.md`), which copies the playbook's checklist.

## Consequences

- **When the first card may open.** A new game's first card, its tracking card with the fit test
  (decision 0050), opens only after F-23 is merged: before that, a game would start beside a
  second repository. Until Sixth Stone's launch (R-22), only the playbook's stage A runs: the fit
  test, the name and the concept, which change nothing in the code. Decision 0050 fixes the shared
  parts on that launch, so the fit test is answered again on the day R-22 closes, against the core
  as it then is, and stage B (the first code) starts after it. A third game never asks for a shared
  part to change while Sixth Stone's launch waits, and releases keep going first (decision 0055).
- **How the cards are named before the game has its name and code.** Decision 0056 gives a game
  its slug and its two-letter code, and the name comes with them. Until the name's decision card
  closes, a game has two cards, and both take plain IDs from the series' line, labelled `core`, in
  the milestone "Series: New games" (made by the first one): the tracking card (F) and the name's
  decision card (X). They keep those IDs to the end, as F-23, A-59 and R-19 to R-22 keep theirs
  for Sixth Stone. Every later card takes the game's code (`<CODE>-G-01`), its `game:<slug>` label
  and its milestones; the tracking card then gains the `game:<slug>` label and moves to the game's
  own tracker page.
- **The name comes before any folder.** The slug names the folder, the Gradle modules, the label,
  the tags and every card, and the package `io.github.pavelya.<slug>` can never change once the app
  is created. So the name is settled in stage A, before `games/<slug>/` exists, and no game is
  renamed after its folder is made (Sixth Stone's F-04 renamed its packages, folders, tag prefix and
  label after two days of work).
- **A game stopped by the discovery review or the POC** leaves the repository in the pull request
  that stops it: its folder, label and milestones go, its decision records stay in that pull
  request's history, and its cards close with the reason.
- **Before a game's launch, its folder ships nothing.** Every pull request runs every game's tests
  (decision 0057), the new game's included, so a half-made game can't break a shipped one unseen.
  Its app is released only from its own `<slug>-v*` tags.
- **The fit test moves to the "New game" template.** Decision 0050 put it in the task template's
  "Fit test" section, for a new game's first card; that first card is now the tracking card, so the
  section, with decision 0051's bar, lives in `.github/ISSUE_TEMPLATE/game.md` and leaves the task
  template.
- **F-29** turns the playbook's steps marked as mechanical into one script and its standard list of
  cards into data. **F-30** builds the tracker pages from GitHub, one design for every game.
- Starting a game elsewhere again takes a new record.
