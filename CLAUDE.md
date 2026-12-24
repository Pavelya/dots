# Pinfold

Pinfold is an Android game built on the paper-and-pencil game *Dots*: two players take turns
placing dots on a grid and score points by surrounding the other side's dots. This repository
holds the game rules, a computer opponent, a terminal version and the Android app. The README
explains the rules and how the computer opponent works.

## Layout

| Path | What it is |
|------|------------|
| `engine/` | Pure Kotlin/JVM library: rules, computer opponent (`dots.ai`), campaign, daily puzzle, game log. No Android code. |
| `cli/` | Terminal game, benchmarks, tester-log tools. Built on `engine`. |
| `app/` | Android app (Jetpack Compose). Built on `engine`. Structure: `docs/poc/architecture.md`. |
| `site/` | The web pages GitHub Pages publishes at `pavelya.github.io/dots/`: the privacy policy. `docs/release.md`, Privacy. |
| `gradle/libs.versions.toml` | Every dependency version. Dependabot updates it; don't bump versions by hand unless the task asks for it. |
| `docs/plan.md` | The plan: the game, phases, gates, tools and accounts. Task cards are issues. |
| `docs/poc/` | The proof of concept: charter, architecture, test protocol. |
| `docs/design/` | Design work: names, investigation, references, mood boards, the Notebook theme, the brand, the screens and flows (`flows.md`), money: what is sold and where ads appear (`money.md`), and how a new world is made (`new-world.md`). |
| `docs/decisions/` | Pinfold's decision records, one file per settled decision, `NNNN-short-title.md`. |
| `docs/series/` | The series of paper games: the shared core and where each doc lives (`shared-core.md`), the kinds of game and the fit test (`games.md`), how a new game is made, from picking it to its launch (`new-game.md`), Pinfold sorted into core, kit and Pinfold only (`inventory.md`, checked by `check_inventory.sh`), and the series' decision records (`decisions/`). |
| `docs/line/` | The tracker pages: each game's line file (the order of its tasks), the builder that reads GitHub, and the page (`README.md`). |
| `docs/mac/` | Moving the owner's work to a new Mac: Claude's memory and settings, git and gh, both game repositories and the source files (`README.md`, `move.py`). |
| `docs/store/` | The Google Play listing: its text, alt texts and video plan (`README.md`), and the images `draw.py` makes from the app's screenshots. |
| `docs/release.md` | Store releases: the `v*` tag, version numbers, signing keys. "What is set up" lists what exists in Play Console and Google Cloud and every account's rights; a task that changes them updates it. |

**Source files** live outside this repository, in the private repository `Pavelya/school25-sources`,
cloned at `~/school25-sources`: the owner's picture sheets and sound masters for every game (its
`README.md` lists the folders; Pinfold's are under `pinfold/`). The scripts that cut them take
`--sources` with a folder there. If it is missing, clone it:
`gh repo clone Pavelya/school25-sources ~/school25-sources`. Nothing in it ships, and nothing
secret goes in it.

## Commands

Needs JDK 21 and, for `app`, the Android SDK. The Gradle wrapper fetches everything else.

```sh
./gradlew :engine:test :cli:test          # engine and CLI tests (fast, no Android SDK needed)
./gradlew :app:testDebugUnitTest          # app tests (Robolectric, no phone needed)
./gradlew :app:recordRoborazziDebug       # rewrite the reference screenshots in app/src/test/screenshots/
./gradlew :app:verifyRoborazziDebug       # fail if the app draws something different from them
./gradlew :cli:installDist                # then: cli/build/install/cli/bin/cli levels
```

**The CI command** (same as `.github/workflows/test.yml`; run it before every push):

```sh
./gradlew --continue :engine:test :cli:test :cli:installDist :app:verifyRoborazziDebug :app:lintDebug :app:assembleDebug
```

CI also builds the shrunk release bundle (`./gradlew :app:bundleRelease`) in a second job, and in
a third checks that `docs/series/inventory.md` names every part (`sh docs/series/check_inventory.sh`):
a new source file, script, doc folder or decision record needs its row there. A fourth runs the
tracker builder's tests (`python3 -m unittest discover -s docs/line`). Lint treats warnings
as errors. If a change alters what the app draws, record new screenshots, look at them, and commit
them with the change.

**Recording screenshots** (decision 0021). The committed screenshots come from CI, which runs
Linux; a Mac may draw them slightly differently, so the local `recordRoborazziDebug` is only for a
first look. Push the branch, then:

```sh
gh workflow run screenshots.yml --ref <branch>                         # record them on GitHub
gh run list --workflow screenshots.yml --branch <branch> --limit 1     # the run's ID
gh run watch <run-id>                                                  # wait for it
gh run download <run-id> -n screenshots -D app/src/test/screenshots/   # overwrite the local ones
```

The run's summary lists which screenshots changed. Look at every changed image, then commit them
with the normal identity. Delete any the summary marks as no longer drawn. The workflow never
pushes: a push made with its token would not start CI.

If the machine has no JDK or Android SDK, push anyway and rely on CI, and say in the PR that the
command was not run locally.

## Session protocol

One session works on one issue. Given "Work on B-02" (a task ID):

1. **Read the issue.** Find its number with `gh issue list --state all --search "B-02 in:title"`,
   and take the issue whose title starts with the whole ID and a space (the search for G-19 also
   finds SS-G-19), then `gh issue view <number> --comments`. Comments can change the task. If it
   depends on an open issue, or is labelled `blocked`, stop and say so.
2. **Branch** `task/<ID>-<slug>` from the latest `main`, e.g. `task/F-3-safe-to-publish`
   (`git fetch origin && git switch -c task/F-3-safe-to-publish origin/main`).
3. **Open the design first.** Before writing code, open every item in the issue's "Design inputs":
   canvas frames (PNGs in `docs/design/canvas/`), wireframes (linked from `flows.md`, Wireframes),
   `flows.md`, `game-screens.md`, `money.md`, `motion.md`, `sound.md`, `illustrations.md`, and the theme and
   piece pages (`theme-notebook.md`, `pieces.md`, `theme-star-chart.md`, `theme-neon-arcade.md`). All are in `docs/design/`. Build what they show.
   If a task changes what the player sees or hears and has no "Design inputs", stop and ask the
   owner which ones apply.
   A task that adds or changes a world follows `docs/design/new-world.md`, at the stage its
   "Design inputs" name. A new world starts with a tracking card from the "New world" template
   (`.github/ISSUE_TEMPLATE/world.md`).
4. **Stay within the issue.** Anything else you notice (a bug, a stale doc, a better idea) becomes
   a new issue (`gh issue create`, using the task template, titled with a new ID), not an extra
   change in this PR. A new card takes its place in the line (see "The line" below).
5. **Run the CI command** before pushing.
6. **Open a PR** with `gh pr create`, following `.github/pull_request_template.md`: `Closes #<number>`,
   what changed, and the issue's "Done when" checklist copied with each item ticked or explained.
   Items that only a person can check stay unticked, with a note on what they should do. If the
   player sees something new, put each screenshot next to the design frame it was built from, and
   list every difference.
7. **Update the tracker, last,** once the PR is open: build and publish the page, and write this
   task's row note (see "The line" below).
8. **The owner merges.** Never run `gh pr merge`, never push to `main`, never force-push.
   After review comments, add commits to the same branch.

Labels: `agent` (checkable from the repository, CI or a script), `human` (needs the owner's eyes,
a phone or taste), `blocked`, `decision` (closes with a decision record), `draft`
(card to be revised after the POC test week).

Every card also carries one scope label (decision 0056): `core` (the shared code, and the series'
docs, decisions, accounts and the move itself), `game:pinfold` (Pinfold only) or `game:sixthstone`
(Sixth Stone only).

## The line

Every open task has one place in one order: the tracker page "Pinfold road to launch"
(https://claude.ai/artifact/LPEEb8MLHErjtMeThSfFf3; the artifact tools need its slug,
`9cf82744-f9dd-426e-be03-486d42b9b316`). A row's number is the order to run it. A red line
marks the launch: above it, only the launch path and what is safe before the launch; below it,
everything that waits for the launch.

The page builds its rows from GitHub (`docs/line/README.md`). The order is the line file,
`docs/line/pinfold.md`; each row's title, state, labels, waits and pull request come from its card.
A card's "Depends on" is the only list of what it waits for, so keep it true.

- **A new card gets its place before it is opened.** From what it waits for and what waits for
  it, choose the section and the task it runs right after. Write it in the card as
  `**Place in the line:** <section>, after <ID>`, and make "Depends on" agree. The page shows it
  there at the next build; the same PR adds its row to the line file, after that ID.
- **Above the red line** only if it changes nothing in the app, or the launch can't go without
  it. Say which in the PR.
- **If its place isn't clear** (it might hold back the launch, or jump ahead of planned work),
  put it in "Parked and on demand" and ask the owner in the PR.
- **A change of order** (a card moves, a section or step changes) is an edit of the line file, in
  the PR of the task that changes it.
- **Update the page last** (session protocol, step 7):
  1. Build it: `python3 docs/line/build.py pinfold` (`--local` when this PR changes the line
     file). Fix what it prints under "check" that this task caused: a row that waits for a row
     below it, a card nothing places.
  2. Publish `build/line/pinfold/line.json` to the page with `publish_files` (and `index.html`
     too if this PR changed `docs/line/page.html`).
  3. By hand, in the page's `notes.html` (`edit_version` with `path: notes.html`): set this task's
     row note to what its PR did and what waits for the owner, and remove the notes of closed
     cards. A series card also adds its dated line to "The series: notes".

  Closed rows, new rows, titles and waits need no edit. If the session can't publish, say so in
  the PR.

## Task IDs

Every task has one name: its **ID**, a letter and a number, e.g. B-02. The letter is the phase:
F foundation, P POC, B brand, D design, G game design and engine, A app, V visuals and sound,
C money, O online, Q quality, R release, X open decisions. A new issue takes the next free number
of its letter, and its title starts with the ID (`B-06 Store subtitle`).

Sixth Stone's tasks start with its code, `SS-` (SS-G-19), even while they are still in
Gnome-Grove; Pinfold, the core and the series keep plain IDs (decision 0056). A new card gets one
scope label (see Labels above) when it is opened.

Refer to tasks only by ID, in chat, docs, code comments, commits and PRs. Issue numbers appear
only where GitHub needs them: `Closes #<number>` and `gh` commands. Decision records keep their
own four-digit numbers (decision 0016); those are documents, not tasks.

## Rules

- **Status lives only in GitHub Issues.** Never write task status ("done", "in progress",
  "not started", counts of finished tasks) into docs or code comments.
- **The engine stays free of Android code**, so the rules run the same in the app, the CLI and a
  future server.
- **Every image, sound or font** enters the repository with a row in the asset register
  (`docs/assets.md`): source, tool, licence, author. Without a row, it does not enter, and
  `:cli:test` fails.
- **Decisions** go in `docs/decisions/` (Pinfold's) or `docs/series/decisions/` (the series',
  which every game follows), one short file each (Context, Decision, Consequences). Both folders
  take numbers from one line (decision 0054): a new record takes the next free number of the two,
  and `:cli:test` fails if two records share one. Changing a settled decision means a new record,
  not an edit of the old one.
- **Numbers in "Done when"** are targets. If one turns out wrong, change it in the issue and say
  so in the PR; don't change it silently in code.
- **Writing:** plain English, short sentences, no jargon a newcomer would not know. Docs describe
  how things are, not the history of how they got there.
- **Commits** use the GitHub noreply identity `Pavelya <3656025+Pavelya@users.noreply.github.com>`
  (set in the repository's git config; set it there if missing). Merges into `main` are squash-only.
