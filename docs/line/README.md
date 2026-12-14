# The line: each game's tracker page

Every open task has one place in one order: its game's tracker page (CLAUDE.md, "The line").
This folder holds what the pages are built from:

| File | What it is |
| --- | --- |
| `pinfold.md` | Pinfold's line: the sections and steps of "Pinfold road to launch", and the order of its rows |
| `sixthstone.md` | Sixth Stone's line, for the "Sixth Stone tracker" page |
| `build.py` | Reads a line file and GitHub, and writes the page's two built files |
| `page.html` | The page: one design for every game's tracker |
| `test_build.py` | The builder's tests (`python3 -m unittest discover -s docs/line`, run in CI) |

## What the page shows, and where it comes from

| On the page | From |
| --- | --- |
| The sections, their steps, the release stamps' text, the red line, the order of the rows | The game's line file, as merged into `main` |
| Each row's title, open or closed, labels (who, draft), its open pull request | The card on GitHub |
| What a row waits for | The card's `**Depends on:**` line: the IDs in its first sentence, without the words in brackets. "Nothing" waits for nothing |
| What a row unblocks | Every open card of the page whose "Depends on" names it |
| A red chip and outline | A row that waits for a row below it |
| A new card the line file doesn't name yet | Its `**Place in the line:**` line: after the ID it names, or else at the end of the section it names; if neither, in "Not in the line yet" at the bottom |
| A release stamp marked released | The section's tag, once it is pushed |
| Row notes, the notes sections below the line | `notes.html` in the artifact, written by hand |

A closed card's row is gone at the next build, and its ID stays in the line file until someone
tidies it, which changes nothing on the page.

**Why the page doesn't read GitHub itself.** An artifact page may load only its own files (and
fonts and libraries from a few CDNs): its browser blocks `fetch` to every other host, GitHub's API
included. So `build.py` reads GitHub and writes `line.json`, and the page loads that file.

## The artifact's three files

| File | Written by | Changes when |
| --- | --- | --- |
| `index.html` | `build.py`, from `page.html` with the page's title | The design changes (a pull request here) |
| `line.json` | `build.py`, from GitHub | Every build |
| `notes.html` | A session, by hand (`edit_version` with `path: notes.html`) | A row's note or a section of notes changes |

`notes.html` holds no status the cards hold. Each row note is a `<p data-row="KEY">`, where KEY is
the task ID, or `<repo>-<ID>` for a card of another repository (`dots-R-07` on Sixth Stone's
page). The sections after the row notes are shown under the line, and a section with
`data-route="Name"` gets a link at the top.

## Building and publishing

```sh
python3 docs/line/build.py pinfold            # the line file as merged into main
python3 docs/line/build.py pinfold --local    # this checkout's line file, before a merge
```

It writes `build/line/<slug>/line.json` and `index.html` and prints what to check: rows that wait
for a row below them, cards placed by their own "Place in the line", open cards nothing places,
IDs that match no card, and closed cards the line file can drop. It reads GitHub's API with
`GH_TOKEN`, `GITHUB_TOKEN` or `gh auth token`, or without a token (60 requests an hour; one build
takes about ten).

Then publish the built files to the artifact named on the line file's `Artifact:` line, with the
artifact tools' `publish_files` (patch mode, so `notes.html` stays): `line.json` every time, and
`index.html` when `page.html` changed.

## The line file

```markdown
# Pinfold: the line

Page: Pinfold road to launch                       <- the page's title
Artifact: 9cf82744-f9dd-426e-be03-486d42b9b316     <- where it is published
Cards: Pavelya/dots (game:pinfold, core)           <- the cards that belong on this page
Lede: Every open task, in the order to run them…   <- the text under the title; **bold** works

## Before the launch                               <- a section

Everything here is safe now…                       <- the text beside its heading

Tag: v1.0.0                                        <- the release stamp at its end (or none)
When: Tag v1.0.0 once Google grants production access (R-07).
What: Production access, then a staged rollout.
Who: Everyone on Google Play.
Red line: The launch                               <- draws the red line under this section
Red line note: Above the line: safe to do now. Below it: after the launch.

### The launch path                                <- a step inside the section

in this order: …                                   <- the text beside the step

- R-06 · who: you + 12 testers, 14 days            <- a row: a task ID, then options
- R-07
```

The first `Cards:` line is the page's own repository: its cards show a Copy prompt button. A
later `Cards:` line adds another repository, with `as Name` for its rows' mark (`Cards:
Pavelya/dots (game:sixthstone) as Pinfold`); a row names that repository's card as `dots/R-07`,
and a card's "Depends on" reaches it as "Pinfold's F-23". The labels in brackets choose the open
cards that must have a row; without labels, every open card of the repository must.

A row's options, each after ` · `:

| Option | What it does |
| --- | --- |
| `who: …` | Replaces the labels' "agent", "you" or "agent + you" |
| `waits also: …` | Text after the chips in "Waits for", for a wait that isn't a card |
| `unblocks also: …` | The same, in "Unblocks" |
| `waits: A-58 D-04` | Replaces the card's "Depends on". Only for a planned card, or a card of another repository that this one can't change |
| `planned: <title>` | A card that isn't created yet |

## A new game's page

Write `docs/line/<slug>.md` with its own `Page:`, `Cards:` and sections, build it, and publish
`index.html`, `line.json` and an empty `notes.html` as a new artifact. Then put the artifact's slug
on the `Artifact:` line, and its link in the game's `CLAUDE.md`.
