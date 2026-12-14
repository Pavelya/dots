# Starting a new game

A game of the series is a paper-and-pencil game made into its own Android app, on the series'
shared core ([`shared-core.md`](shared-core.md)). This page is the way every new game is made,
from picking the paper game to its launch. It comes from how the first two games were made:
Pinfold (*Dots*), in this repository from November 2026, and Sixth Stone (*Sim*), in Gnome-Grove
from 30 November 2026 until it moves here (F-23). After its launch, a game grows by worlds, and
each world is made the way [`docs/design/new-world.md`](../design/new-world.md) says.

Every new game starts in this repository, in `games/<slug>/`, from its first card
([decision 0062](decisions/0062-series-new-games-start-here.md)). It never gets a repository of
its own.

Every game goes through the same seven stages, in this order:

| Stage | What it settles | Who does what | It ends with |
| --- | --- | --- | --- |
| [A Pick](#stage-a-pick) | Which paper game, whether the core can play it, whether it can be its own app, its name, and what the game is | Claude answers the fit test, searches the market and the names, writes the concept and reviews it; the owner says go and picks the name | Go, go by adding or no-go on the tracking card; decision 0001, the name; `games/<slug>/docs/start-here.md`; the discovery review |
| [B Prove](#stage-b-prove) | The rules, the computer and their measured speed and depth; whether the game is worth building | Claude builds and measures; the owner runs or waives the test with people | The POC gate's record |
| [C Identity](#stage-c-identity) | Who it is for, its story and cast, its look | Claude drafts the options with their checks; the owner picks | Decision records: audience, look; the story in `start-here.md` |
| [D Game design](#stage-d-game-design) | Boosters, bosses, worlds, missions and levels, the daily puzzle, the first five minutes, two players | Claude designs, measures on the bench and proves; the owner picks where the bench offers options | `worlds.md`, the level files, the daily list, bench results in the docs |
| [E Look and feel](#stage-e-look-and-feel) | The board, motion and a map page on the canvas; the pictures, music and sounds; the launch cosmetics, the ad's reward, the icon | Claude draws the frames and writes the prompts; the owner judges them, then makes the pictures and the music | The design gate; every owner-made file under its exact name |
| [F Build](#stage-f-build) | The core's additions, the app, the accounts, the first internal build, the campaign in the app | Claude builds; the owner does the consoles and plays it on a phone | A whole game on the internal track; 12 testers ready |
| [G Google and launch](#stage-g-google-and-launch) | Crash reports and analytics, privacy and terms, Play's forms, the store listing, quality, the closed test, the launch | Claude writes, builds and checks; the owner fills the consoles and runs the closed test | The game on Google Play |

**Who does what, always.** The owner picks, makes the pictures and the music, does every console
step and plays the game on a phone. Claude researches, writes, builds and checks, and gives the
owner one-line steps for the consoles. A card the owner must act on is labelled `human`; a card
whose result a test or a script checks is labelled `agent`; most cards have both.

**Every card of a game lists its stage of this page** under "Design inputs" or "Inputs", for
example `new-game.md`: Stage D, game design. The game itself has one tracking card, made from the
"New game" template ([`.github/ISSUE_TEMPLATE/game.md`](../../.github/ISSUE_TEMPLATE/game.md)). It
copies [the checklist](#the-checklist) at the end of this page and links every card of the game.

## When a game may start, and what its cards are called

**The first card opens after F-23** (decision 0062). Until Sixth Stone's launch (R-22) closes, only
stage A runs: it writes docs and changes no code. The shared parts become fixed on that launch
(decision 0050), so the fit test is answered again on the day R-22 closes, and stage B starts after
that. A new game never asks a shared part to change while Sixth Stone's launch waits.

**Two cards come before the name.** The tracking card (F) and the name's decision card (X) take
plain IDs from the series' line, as the core's cards do, with the label `core` and the milestone
"Series: New games" (the first new game makes it). They keep those IDs. Once the name is decided,
the game has a slug and a code (decision 0056), and every later card is named with the code:
`<CODE>-F-01`, `<CODE>-G-01`, with numbers from 01 for each letter. Each such card carries the
label `game:<slug>` and sits in a milestone "<Name>: <phase>", made when its first card needs it.
The tracking card gains the `game:<slug>` label and moves to the game's own tracker page: its
row moves from Pinfold's line file to the game's (`docs/line/README.md`).

**A card of the core is never the game's.** A part the core lacks (a board shape, a way to pick a
move, a kind of opponent, a kit part: the codes of [`shared-core.md`](shared-core.md), "The places
for additions") is added by a core card with a plain ID, labelled `core` and `addition`, before
the game's card that needs it.

## Why this order

The owner listed the steps on 13 December 2026: mechanic, boosters and anti-boosters, level
progression, worlds, bosses, animations, story, visuals, sounds, the split between core and game,
the Google setup, the name. The stages put each where everything it needs is already made:

- **The name comes in stage A, before any folder.** The slug names the folder, the modules, the
  label, the tags and every card, and the package can never change. The start page is the first
  file in the game's folder, so the name is settled first. Sixth Stone started as "Six Stones" and
  renamed its packages, folders, tag prefix and planned label two days later (its F-04).
- **The split between core and game comes first, then twice more.** The fit test answers it in
  stage A. The additions the engine needs (a kind of opponent, a kit part) come in stage B, before
  the computer that uses them. The additions the screen needs (a board shape, a way to pick a
  move) come in stage F, before the app.
- **The rules and the computer come before the identity,** because a game the POC stops needs no
  look. Pinfold's name and design ran beside its POC test week; Sixth Stone's engine came first.
- **Story before worlds and bosses,** because a world is a place in the story and a boss is one of
  its cast.
- **Boosters, then bosses, then worlds.** A boss is proved winnable with the boosters the player
  can own by then (Sixth Stone's "Settled gaps"; its decisions 0008 and 0010), and a world is its
  new idea and its boss.
- **Measured before drawn.** Boosters and bosses are measured on the bench before any art (Sixth
  Stone's G-05, G-17, G-20), and the levels are proved before the canvas shows them.
- **Motion after the look.** The motion page moves the board and the pieces the canvas has drawn.
- **The design gate before the pictures,** which take the owner longest to make. Sixth Stone's
  picture sheets waited for its D-04.
- **The accounts before the first internal build.** The Play app, the upload key and the Firebase
  file come from the accounts card, and the first bundle is uploaded by hand in it
  (`docs/release.md`, "Setting it up from nothing", Part 3).
- **The analytics events before the privacy pages,** because the policy and the Data safety form
  name every event the store build sends.
- **The closed test is planned on the first card:** the owner starts the list of testers then, and
  has 12 who agreed by the time the first build is on the internal track.

### The owner's list, step by step

| The owner's step | Where it is |
| --- | --- |
| Mechanic | Stage A, step 1 (the paper game and its rules, the fit test); stage B, step 5 (the rules in the engine) |
| The split between core and game | Stage A, step 1 (the fit test); stage B, step 6 (the engine's additions); stage F, step 22 (the screen's additions) |
| The name | Stage A, step 3 |
| Story | Stage C, step 10 |
| Boosters and anti-boosters | Stage D, step 12 |
| Bosses | Stage D, step 13 |
| Worlds | Stage D, step 14 |
| Level progression | Stage D, step 15 |
| Visuals | Stage C, step 11 (the look); stage E, steps 17 to 19 (canvas, map page, prompts, pictures) and 21 (icon) |
| Animations | Stage E, step 17 (motion and the signature moments) |
| Sounds | Stage E, step 20 |
| The Google setup | Stage F, step 24 (accounts and keys); stage G, steps 27 to 30 |

## Lessons the stages build in

| Lesson | Where it comes from | Where the playbook keeps it |
| --- | --- | --- |
| **Name first.** The package can never change, and the slug and the code name every folder, label, tag and card. The paper game's own name may belong to someone else | Sixth Stone's rename (its F-04); "Dots" is another company's trademark for a game ([decision 0010](../decisions/0010-own-name.md)) | Stage A, step 3: the name before the folder; the market check searches the paper game's name too |
| **Measure before building big** | Sixth Stone built a 6-point table, then dropped it once the folded search was measured (its G-13, G-15, decision 0007); Magpie's boss rounds were made winnable only after they were proved (its G-17, G-20, decision 0010) | Stage B, step 7; stage D, steps 12 and 13: numbers before choices, choices before art |
| **A "not doing" list at the start** | Pinfold dropped Play Games, ranked and timed games after their cards existed (X-28, decision 0047), and other languages (X-15, decision 0036) | Stage A, step 4: the concept's "Not doing" section, read by every later card |
| **Screens from `game-screens.md` and the references, never from an app layout** | Pinfold's first wireframes were app screens and were redrawn as a game | Stage E, step 17: the core's screens in the game's look, the board first |
| **Every card lists its design inputs** | F-13 | Every card of stages E and F; the task template's "Design inputs" |
| **The process from the first card:** one task per session, the line, status only in Issues | The foundation reset of 5 November 2026; Gnome-Grove ran nine days before its F-05 brought in the line and the tracker page | Stage A, step 3: `games/<slug>/CLAUDE.md` and the tracker page come with the folder |
| **Prompts in the repository with exact file names** | `docs/assets.md`'s prompt rules (decision 0009); `illustrations.md`, `sound.md` | Stage E, steps 18 and 20 |
| **Screenshots recorded in CI** | [Decision 0021](../decisions/0021-screenshots-recorded-in-ci.md) | Stage F: every app card |
| **Size budgets** | [Decision 0046](../decisions/0046-world-music-size-budget.md); V-38's 27 MB download | Stage E, step 20; stage F, step 26: the download measured |
| **The closed test planned from the first card** | `shared-core.md`, "Does the 12-tester closed test apply to every new app?"; decision 0051 | Stage A, step 1; stage F, step 25; stage G, step 30 |
| **The concept is written in the series' terms** | Sixth Stone's first concept was an "animated film" in libGDX with painted, rigged characters; its discovery review found the art and the tools would not carry it, and the start page replaced it with pen on paper on the core | Stage A, step 4: the concept starts from what the core and the series share |
| **People, time and money are answered before the plan** | Sixth Stone's discovery review: "who builds it, in how many hours a week, with what budget, by when, and how it makes money" | Stage A, step 4: the concept's "People, time and money" |

## What a game is made of

Every part of a launched game, what it is in Pinfold and in Sixth Stone, what makes it, and the
check that proves it. A new game needs each part, unless its start page says why not.

| Part | Pinfold | Sixth Stone | Made by: doc, card | Proved by |
| --- | --- | --- | --- | --- |
| **Paper game and fit-test answer** | *Dots*: go, the core's first game | *Sim*: go, adding B2, I2 and O2 | [`games.md`](games.md), the tracking card (step 1) | The fit-test table on the tracking card; each added part's `addition` CI job (decision 0050) |
| **Its own app** (decision 0051) | Campaign, Notebook, its listing | Campaign, Moss and Ember, its listing | The tracking card (step 1) | By eye: the owner, on the tracking card |
| **The market** | Other *Dots* apps; "Dots" a trademark (decision 0010) | Other *Sim* apps; "Sim" lost in store search (its X-01) | The name card (step 3) | The name card's table of searches, with links |
| **Name, slug, code, package** | Pinfold, `pinfold`, no code, `io.github.pavelya.pinfold` (decision 0016) | Sixth Stone, `sixthstone`, `SS`, `io.github.pavelya.sixthstone` (its decision 0001; decision 0056) | The name card (step 3); `names.md` | Store, web and trademark searches in the record; by eye: the owner picks |
| **Folder, label, milestones, tracker page, `CLAUDE.md`** | This repository's root until F-22 and F-26 | `games/sixthstone/` (F-23, F-24) | `<CODE>-F-01` (step 3) | `check_inventory.sh` today; F-29's completeness test once it exists |
| **Concept and discovery review** | `docs/plan.md`, `docs/poc/`, `investigation.md` | "Design Solution" and "Discovery review" (claude.ai), then `start-here.md` | `<CODE>-P-01`, `<CODE>-P-02` (step 4) | By eye: the owner accepts the start page; every finding of the review is a card or an open decision |
| **Rules in the engine** | `GameState` and its tests | `GameState`, `PlayerView` and their tests | `<CODE>-G-01` (step 5) | The game's engine tests; the shared test kit's eleven checks (decision 0057) |
| **Computer opponent, its speed and depth** | `SearchAi` with a time limit; `TimeLimitTest` | The folded solver, the best-move share, holding out (its decisions 0005 to 0007, 0011) | `<CODE>-G-02`, `<CODE>-G-03` (steps 6, 7) | The kit's checks 5 and 6; timing tests on a fixed position; the measured tables in the game's docs |
| **Terminal game** | `cli play` | `cli play` | `<CODE>-G-02` (step 6) | `:cli:test` (Pinfold), `PlayTest` (Sixth Stone) |
| **POC gate** | [Decision 0061](../decisions/0061-poc-go-without-the-test-week.md): friends played, no logs | Its decision 0004: the bench only | `<CODE>-P-03` (step 8) | The record; the questions only people answer move to the closed test |
| **Audience** | Casual adults, 13 and over ([0005](../decisions/0005-audience-casual-adults.md), 0041, 0044) | Teens and adults (its decision 0002) | `<CODE>-X-01` (step 9) | The record; Play Console's target ages match it (by the owner) |
| **Story and cast** | The computer's photo and faces; a boss per world | The gnome and the forest tricksters | `<CODE>-D-01` (step 10) | By eye: the owner |
| **The look:** paper, inks, medium, fonts, board frame | Notebook (`theme-notebook.md`) | Moss and Ember (its decision 0003, `looks.md`) | `<CODE>-X-02` (step 11) | Contrast and colour-blind checks: `ThemeTest` and `HighContrastTest` (Pinfold), `looks/draw.py` (Sixth Stone); later the `GameLook` screenshots |
| **Boosters** | Wall, Hint, Bomb, Double dot, Undo (decisions 0006, 0012, 0023) | Seven charms (start page, "Charms") | `<CODE>-G-04` (step 12) | A measured table of what each booster turns around; `BoosterTest`, `AdBoosterTest` (Pinfold), `CharmRulesTest` (Sixth Stone) |
| **Bosses** | Ink Bottle, Mole, Comet, Kraken | Thistle, Bog Wisp, Gnome Gang, Magpie | `<CODE>-G-05` (step 13) | `BossLevelTest` and `cli bench levels` (Pinfold); `RoundsTest`: every round winnable at full strength (Sixth Stone) |
| **Worlds and star gates** | Four at launch, 75 levels (decisions 0022, 0028) | Four at launch, 15 levels each | `<CODE>-D-02` (step 14); `world-N.md` or `worlds.md` | `CampaignTest` |
| **Missions, stars, levels** | 75 level files, `CampaignTest`, `LevelFormatTest`, `StarsTest`, `cli check-levels` | Level fields, `LevelBenchTest`, its checker (SS-G-19) | `<CODE>-G-06`, `<CODE>-G-07` (step 15) | The core's level and puzzle checks in CI |
| **Difficulty curve** | `difficulty.md`, `cli bench levels` | Stand-ins weak, average, strong; `targets.weakPass` | `<CODE>-G-07` (step 15) | The bench in CI or in the card that changes levels (decision 0057) |
| **Daily puzzle** | A dated file a year at a time (`DailyTest`) | A list of 1,095 in order (`PuzzleListTest`) | `<CODE>-G-08` (step 16) | A test pins the first days; the supply is counted before the list is made |
| **The first five minutes** | The tutorial (`TutorialTest`, `TutorialScreenTest`) | Four lessons and the first Snip | `<CODE>-D-03` (step 16), `<CODE>-A-04` (step 26) | Screen tests; a new player reaches a real game within 3 minutes, checked in the closed test |
| **Two players on one phone** | 1 vs 1 (decisions 0014, 0045; `TwoPlayersTurnTest`) | Best of 3, the starter swaps | `<CODE>-D-03` (step 16), `<CODE>-A-05` (step 26) | Screen tests |
| **Board and pieces on the canvas** | D-07's frames | SS-D-01's frames | `<CODE>-D-04` (step 17) | By eye: the owner, at the design gate |
| **Motion and signature moments** | `motion.md` (D-08) | Its `motion.md` (SS-D-03) | `<CODE>-D-05` (step 17) | `MotionTimesTest` and motion screenshots once built; by eye at the gate |
| **Map page** | `MapPage.kt` | SS-D-07's frame | `<CODE>-D-06` (step 17), `<CODE>-A-03` (step 26) | `MapPagesTest`; `DoodleMovesTest` |
| **Pictures** | `illustrations.md`, `make_pictures.py` | 16 launch sheets (SS-V-01) | `<CODE>-V-01` (step 18), `<CODE>-V-02` (step 19), `<CODE>-V-04` (step 26) | `make_pictures.py check`; `FacesTest`; the faces read at 48 dp, by eye |
| **Music and sounds** | `sound.md`, `make_music.py` | Six tracks and four source sounds (SS-V-02) | `<CODE>-V-03` (step 20), `<CODE>-V-04` (step 26) | `make_music.py --check`; `SoundsTest`; no voice and no Shazam match, by the owner |
| **Launch cosmetics and the ad's reward** | Star chart, Neon arcade, two piece styles, two ring effects; a booster per retry (`money.md`) | Piece styles and line effects (decision 0053) | `<CODE>-C-01` (step 21), `<CODE>-C-02` (step 26) | `CosmeticTest`, `ShopScreenTest`, `AdOffersTest` |
| **Icon and logo** | `docs/design/brand/` | `icon-concept.png` | `<CODE>-B-01` (step 21) | The asset register; by eye at 48 dp |
| **The core's additions** | None: the first game | B2, I2 (A-58); O2 as a frame | Core cards labelled `addition` (steps 6, 22) | The `addition` CI job (decision 0050) |
| **App module and `GameLook`** | `app`, `io.github.pavelya.pinfold` | `games/sixthstone/app` (A-59) | `<CODE>-A-01`, `<CODE>-A-02` (step 23) | Its screenshot tests in CI; its own CI job (decision 0057) |
| **Asset register and licences** | `docs/assets.md` | `games/sixthstone/docs/assets.md` (decision 0058) | `<CODE>-F-01`, then every card that adds a file | `AssetRegisterTest` in `:cli:test` |
| **Credits** | `Credits.kt` | The core's entries and its own (decision 0058) | `<CODE>-V-04` (step 26) | `CreditsTest` |
| **Accounts and keys** | `docs/release.md`, "What is set up" | R-20's checklist (decision 0060) | `<CODE>-R-01` (step 24) | Its "What is set up" lists every item; the owner, in the consoles |
| **Release tags and workflow** | `v*`, then `pinfold-v*` (R-18) | `sixthstone-v*` | `<CODE>-R-02` (step 24) | The release run's last step says "is out on the internal track" |
| **Crash reports and analytics** | Decisions 0032, 0033; `AnalyticsTest` | Its own Firebase project (decision 0060) | `<CODE>-Q-01` (step 27) | `AnalyticsTest`; Crashlytics shows a test crash, by the owner |
| **Privacy, terms, Data safety** | `site/privacy/`, `site/terms/`, `PrivacyPolicyTest`, `TermsPageTest` | `site/sixthstone/` (R-21, decision 0059) | `<CODE>-R-04` (step 28) | Its own `PrivacyPolicyTest` and `TermsPageTest` |
| **Content rating, target audience, ads declaration** | `docs/release.md`, "App content: the short answers" | R-21, R-22 | `<CODE>-R-05` (step 28) | The owner, in Play Console; the answers recorded in its release notes |
| **Store listing** | `docs/store/`, `draw.py`, the video (R-05, R-15) | Its own | `<CODE>-R-06` (step 29) | The listing's rules, read before the release; `StoreVideoTest` |
| **A cheap phone and accessibility** | Q cards; TalkBack, font scaling, 48 dp targets | The same rules (`shared-core.md`) | `<CODE>-Q-02` (step 30) | Screen tests; the owner, on a cheap phone |
| **Play policy and licences before production** | `docs/release.md`, "Before production" (R-13); R-12 | R-22 | `<CODE>-R-07` (step 30) | The checks listed there; the owner's checks in Play Console |
| **Closed test and launch** | R-06, R-07 | R-22 | `<CODE>-R-08`, `<CODE>-R-09` (step 30) | Play Console grants production access; the game is on Google Play |

## Stage A: pick

**Cards:** the tracking card (F, from the "New game" template); the name (X); `<CODE>-F-01`, the
game's folder; `<CODE>-P-01`, the concept; `<CODE>-P-02`, the discovery review.

**Inputs:** [`games.md`](games.md) (the kinds, the fit test and every game's first answer);
`core/README.md`, the core's list of parts (until it exists, `games.md`, "What the core holds
today"); [`shared-core.md`](shared-core.md), "What the series shares and what each game owns";
decisions 0049 to 0062 and the series and kit records decision 0054 adopts; Pinfold's
`docs/design/names.md` and Sixth Stone's, for how a name was chosen; Sixth Stone's start page as
the model.

### Steps

1. **The paper game and the fit test** (the tracking card). Pick a game whose answer in `games.md`
   is go or go by adding. Answer the nine questions again from its rules and the core's list of
   parts on the day the card opens (decision 0050), and write the codes of the parts it adds.
   Answer decision 0051's bar: its own campaign, look and listing. Name the closed test: 12
   testers for 14 days, and the owner starts the list of people to ask.
2. **The owner says go** on the tracking card, or no-go. A no-go game gets no more cards.
3. **The name** (the X card, then `<CODE>-F-01`).
   - The market: other apps of the paper game on Google Play, what they offer and what they lack;
     whether the paper game's own name is a trademark for games (decision 0010).
   - 8 to 12 names, each searched on Google Play, the App Store, Steam and the web, and in the
     trademark registers (USPTO, EUIPO, WIPO) in classes 9, 28 and 41, one line per result with
     its link (Sixth Stone's X-01 is the model). The owner picks.
   - The slug (one lowercase word), the code (two capital letters no other game has), the package
     `io.github.pavelya.<slug>`, the tag prefix `<slug>-v`. The record is the game's decision 0001,
     in `games/<slug>/docs/decisions/` (its own number line, decision 0054).
   - `<CODE>-F-01` makes the folder and the process around it: `games/<slug>/docs/` with the start
     page's sections (the appendix below), the empty asset register, `games/<slug>/CLAUDE.md`
     (decision 0056), the label, the milestones, the game's tracker page (its line file and artifact,
     `docs/line/README.md`), and the tracking card's new label. **Mechanical** (F-29).
4. **The concept and its review** (`<CODE>-P-01`, `<CODE>-P-02`).
   - The concept is the start page, written in the series' terms from the first line: pen on
     paper, the core's screens and flows, the money rules, no Notebook. It fills the appendix's
     sections in outline: the game in one paragraph, the rules with their gaps settled, the
     computer, the boosters and worlds in outline, the look in outline, the audience it means,
     **People, time and money** (who builds it, in how many hours a week, at what cost, by when,
     and what counts as success) and **Not doing**.
   - The discovery review is a fresh session's read of the concept, as Sixth Stone's was: can it be
     built on the core, can the owner's tools make its pictures and sound, which assumptions are
     wrong or missing, and which questions the concept never asks. Each finding becomes a card or
     a line under "Open decisions". The rules' numbers are re-run, not trusted.

### Outputs

The tracking card with its fit test, go and own-app bar; the name record; `games/<slug>/` with its
start page, register, `CLAUDE.md`, label, milestones and tracker page; the review's findings as
cards or open decisions.

### Checks

- The fit test's nine answers and the codes it adds are on the tracking card, measured on the day.
- The name record has a search table with links, and the owner's pick.
- `check_inventory.sh` names the new folder.
- Every finding of the review is a card or an open decision.

## Stage B: prove

**Starts after** R-22 (decision 0062).

**Cards:** `<CODE>-G-01`, the rules; core cards for the engine's additions (O, K), labelled
`addition`; `<CODE>-G-02`, the computer and a terminal game; `<CODE>-G-03`, speed and depth;
`<CODE>-P-03`, the POC gate.

**Inputs:** the start page's rules; [`shared-core.md`](shared-core.md), "The shared parts" and
"A sketch in Kotlin"; [decision 0057](decisions/0057-series-test-plan.md), the shared test kit;
Pinfold's `docs/poc/` and Sixth Stone's POC charter, for the gate.

### Steps

5. **The rules in the engine** (`<CODE>-G-01`). The game's `engine` and `cli` modules and its CI
   job come first (**mechanical**, F-29). Then the rules as the core's `Rules`: the state, each
   side's view, legal moves, the result, the record and its text. The engine's tests call the
   shared test kit once with the game's rules, and it passes. The README's rules section and the
   start page agree.
6. **The computer and a terminal game** (`<CODE>-G-02`). Each part the fit test says the engine
   lacks (a kind of opponent, O3 to O5; a kit part, K1 and K2) is a core card of its own, labelled
   `addition`, merged first. Then the game's opponent on the core's `Opponent` frame, choosing from
   its own view, and `cli play`.
7. **Speed and depth, measured** (`<CODE>-G-03`). How long the computer's first and later moves
   take, how much memory it keeps, on every board size the start page plans, as Sixth Stone's
   decisions 0006 and 0007 measured. A choice the numbers raise is a decision card. Nothing is
   built big before its numbers exist.
8. **The POC gate** (`<CODE>-P-03`). A test with people, or the bench only. A test with people
   needs a build they can install. Then the screen's additions (step 22) and the board view
   (`<CODE>-A-01`) are pulled forward to here, drawn in the core's plain test look, and the build
   goes out as a debug APK on a GitHub release (Pinfold's decision 0002). Whichever it is, the record says which
   questions only people answer (do they come back, can they say why they lost) and moves them to
   the closed test (Pinfold's decision 0061, Sixth Stone's 0004).

### Outputs

The rules, the computer and `cli play` in `games/<slug>/`; the engine's additions in the core; the
measured tables in the game's docs; the POC record.

### Checks

The game's tests and the shared test kit in its CI job; the `addition` job on each addition; the
timing tests; the owner's go in the POC record.

## Stage C: identity

**Cards:** `<CODE>-X-01`, the audience; `<CODE>-D-01`, story and cast; `<CODE>-X-02`, the look.

**Inputs:** the start page; decisions 0005, 0041 and 0044 (the series' audience, ads and age);
[decision 0053](decisions/0053-series-cosmetics-per-game.md) and `shared-core.md`, "What the
series shares and what each game owns"; `docs/design/references.md` and the mood boards as the
model; Sixth Stone's `audience.md` and `looks.md`.

### Steps

9. **The audience** (`<CODE>-X-01`): the series' default, casual adults, or wider (teens, as Sixth
   Stone). Children bring Google Play's Families policy, which changes the ads, the analytics and
   the privacy page (decision 0059): that takes a new series record.
10. **Story and cast** (`<CODE>-D-01`): who the player faces, the opponent's place, the worlds as
    places, the bosses as the cast, the tone. Characters live around the board, never on it.
11. **The look** (`<CODE>-X-02`): references and a mood board first, then two or three drafts of
    paper, the two sides' inks and their pale inks, fonts, the medium and the board frame, each
    with a sample board drawn in code, its contrast checks (text 4.5:1, lines 3:1, light and dark)
    and its colour-blind checks. The owner picks. Nothing in it may be another game's: no paper,
    inks, medium, cast or board frame of Pinfold's or Sixth Stone's (decisions 0051, 0053).

### Outputs

Two records in the game's `decisions/`; the start page's "Look" and "Audience, money and store"
sections; the story in the start page or `worlds.md`.

### Checks

The look's checks, re-run by a script in the game's docs; the owner's picks.

## Stage D: game design

**Cards:** `<CODE>-G-04`, boosters; `<CODE>-G-05`, bosses; `<CODE>-D-02`, worlds; `<CODE>-G-06`,
missions, stars and the checker; `<CODE>-G-07`, the launch levels; `<CODE>-G-08`, the daily
puzzle; `<CODE>-D-03`, the first five minutes and two players.

**Inputs:** the start page; `new-world.md`, "What a world is made of" and stage 1's questions 2 to
5 (the curve, the new idea, the boss, the boosters); `difficulty.md`; the core's level format and
kit; Sixth Stone's start page ("Charms", "Worlds", "The daily puzzle", "The first five minutes")
as the model.

### Steps

12. **Boosters and anti-boosters** (`<CODE>-G-04`), from the game's own rules, never another
    game's ideas (decision 0053 keeps cosmetics apart; the start page keeps boosters apart). For
    each idea: how often it turns a lost position into a win, and how often, as a free extra
    action, it throws a won one away, measured as Sixth Stone's charms were. Anti-boosters (the
    boss's tricks, blockers on the board) are measured the same way. Boosters stay in the campaign,
    earned, never sold (decision 0006).
13. **Bosses** (`<CODE>-G-05`): each bends one rule and is its world's hardest game. Each is proved
    winnable at full strength with the boosters the player can own by then, or changed until it is
    (Sixth Stone's decisions 0008 and 0010). An announced trick is measured for the player's
    answer to it (its decision 0009).
14. **Worlds** (`<CODE>-D-02`): one new idea each, a boss each, the star gates (decision 0022), the
    launch worlds and those after it, and names no theme shares (decision 0028).
15. **Missions, stars and levels** (`<CODE>-G-06`, `<CODE>-G-07`): the game's level keys on the
    core's format, its missions and star rule, its checker and its stand-ins on the core's bench;
    then the launch levels as data, the difficulty curve, and the bench's numbers in the docs.
16. **The daily puzzle, the first five minutes, two players** (`<CODE>-G-08`, `<CODE>-D-03`). The
    puzzle supply is counted before the list is made (Sixth Stone found 167 different 6-point
    puzzles), and a puzzle never changes once shipped. The first five minutes teach by playing,
    with no rule screens. Two players on one phone follow decisions 0014 and 0045 if the game is
    played by two.

### Outputs

`worlds.md`; the level files and the daily list; the start page's "Boosters", "Worlds", "The daily
puzzle" and "The first five minutes"; the bench's tables; a decision record for each choice.

### Checks

The game's tests; the core's level and puzzle checks in CI; the bench's targets; every boss round
proved winnable.

## Stage E: look and feel

**Cards:** `<CODE>-D-04`, board and screens on the canvas; `<CODE>-D-05`, motion;
`<CODE>-D-06`, a map page; `<CODE>-V-01`, the prompts; `<CODE>-D-07`, the design gate;
`<CODE>-V-02`, the pictures; `<CODE>-V-03`, music and sounds; `<CODE>-C-01`, launch cosmetics and
the ad's reward; `<CODE>-B-01`, icon and logo.

**Inputs:** the look's record; `docs/design/game-screens.md` and `flows.md` (the screens every game
shares); `motion.md`'s and `sound.md`'s rules for all; `illustrations.md`, "The look of every
picture" and "Making the pictures"; `money.md`; decision 0048 (the canvas); the canvas README.

### Steps

17. **The canvas** (`<CODE>-D-04`, `<CODE>-D-05`, `<CODE>-D-06`). The board and pieces on a 360 dp
    and a 320 dp phone, light and dark, in every state the rules have, and at 48 dp on the level
    card, with the measurements the app needs. The core's screens drawn in the game's look, from
    `game-screens.md` and the references, never from an app layout. Then the motion page, signature
    moments first, every sound's start to the millisecond and what shows with animations removed.
    Then a map page.
18. **The prompts and the design gate** (`<CODE>-V-01`, `<CODE>-D-07`): every picture sheet and
    the icon, each with its exact file name, in the game's `illustrations.md`, in the look's four
    inks. Then the owner approves the canvas, the motion page, the map page and the face prompts,
    or lists changes as cards. Visual work waits for the gate.
19. **The pictures** (`<CODE>-V-02`): the owner makes each sheet with the prompt as written and
    saves it under its file name; Claude checks each against the rules (pen on paper, four inks,
    no letters, no logo, no known character) and lists what to make again.
20. **Music and sounds** (`<CODE>-V-03`): one Suno Pro month for this game (decision 0054), its
    terms saved as PDF on the first day if they changed (decision 0058), every prompt and file
    name in `sound.md`, no voice and no Shazam match. Each track within the size budget (decision
    0046).
21. **Launch cosmetics, the ad's reward, the icon** (`<CODE>-C-01`, `<CODE>-B-01`): what the Shop
    sells at launch, each also earnable (decision 0030); what the rewarded ad gives, in the places
    decision 0030 names; the icon and the logo from the look, never with the studio's mark
    (decision 0052).

### Outputs

The canvas frames; the game's `motion.md`, `illustrations.md` and `sound.md`; every owner-made file
under its exact name; the game's `money.md` section; the icon.

### Checks

The owner's approval at the gate; Claude's check of every sheet and track; `make_music.py --check`.

## Stage F: build

**Cards:** core cards for the screen's additions (B, I), labelled `addition`; `<CODE>-A-01`, the
board view; `<CODE>-A-02`, the app; `<CODE>-R-01`, accounts and keys; `<CODE>-R-02`, the first
release; `<CODE>-R-03`, testers; `<CODE>-A-03` to `<CODE>-A-05`, `<CODE>-V-04` and
`<CODE>-C-02`, the whole game in the app.

**Inputs:** the canvas frames and the design docs from stage E; `shared-core.md`, "The game's
look"; [decision 0060](decisions/0060-series-accounts-and-keys-per-game.md) and R-20's checklist;
`docs/release.md`, "Setting it up from nothing"; [decision 0058](decisions/0058-series-licences-and-asset-registers.md).

### Steps

22. **The screen's additions** (core cards): each board shape (B) and way to pick a move (I) the
    game needs is a core card of its own, labelled `addition`, as A-58 is for Sixth Stone.
23. **The app** (`<CODE>-A-01`, `<CODE>-A-02`): the board view from the canvas, in the board area
    of the core's frame; then `games/<slug>/app` with the game's `GameLook`, its app ID, its icon,
    and one game against the computer. Its screenshot tests run in its CI job.
24. **Accounts and keys** (`<CODE>-R-01`): the owner, with one-line steps, follows R-20's
    checklist with the game's slug (decision 0060): the Play app, Google's signing key, its upload
    key and secrets, the first bundle by hand to internal testing, the service account's
    permission, the Firebase project, the Analytics property, the AdMob app and its ad unit. Then
    `<CODE>-R-02`: a `<slug>-v*` tag reaches the internal track.
25. **Testers** (`<CODE>-R-03`): the owner has 12 or more people who agreed to stay opted in for
    14 days, with Android phones, from the list started on the tracking card.
26. **The whole game in the app** (`<CODE>-A-03` to `<CODE>-A-05`, `<CODE>-V-04`, `<CODE>-C-02`):
    the campaign and map pages, the bosses' moments, the tutorial, the daily puzzle, two players;
    the pictures and music brought in by the core's scripts, each with its register row; Credits;
    the Shop's products and the ad unit. The download is measured with `bundletool get-size` and
    written in the pull request.

### Outputs

A whole game on the internal track; the game's "What is set up"; 12 testers.

### Checks

The CI command with every game's tests; the `addition` job; screenshots recorded in CI and looked
at one by one (decision 0021); `AssetRegisterTest`; `CreditsTest`; the release run's last line;
the owner plays it on a phone.

## Stage G: Google and launch

**Cards:** `<CODE>-Q-01`, crash reports and analytics; `<CODE>-R-04`, privacy and terms;
`<CODE>-R-05`, app content; `<CODE>-R-06`, the store listing; `<CODE>-Q-02`, a cheap phone and
accessibility; `<CODE>-Q-03`, play-test; `<CODE>-R-07`, before production; `<CODE>-R-08`, the closed
test; `<CODE>-R-09`, the launch.

**Inputs:** decisions 0032, 0033, 0041, 0044, 0059 and 0060; R-21's steps; `docs/release.md`
("Privacy", "Terms", "Licences", "Before production", "The money setup", "App content: the short
answers"); `docs/store/README.md` and its scripts; `shared-core.md`, "Does the 12-tester closed
test apply to every new app?".

### Steps

27. **Crash reports and analytics** (`<CODE>-Q-01`): Crashlytics in store builds only; the game's
    own short list of events, in its own record (decision 0033); consent as decision 0041 says.
28. **Privacy, terms and forms** (`<CODE>-R-04`, `<CODE>-R-05`): the game's privacy policy and
    terms at `/dots/<slug>/privacy/` and `/terms/`, with their checks, following R-21's steps
    (decision 0059); Data safety from the store build's libraries; the app's consent messages; the
    content rating, target audience and ads declaration in Play Console.
29. **The store listing** (`<CODE>-R-06`): text, screenshots and video, made by the core's scripts
    from the game's own screenshots, in the listing's rules (no pressure words; the paper game's
    name only as an ordinary word). If the listing names a website, the game's home page at
    `/dots/<slug>/` is written from the listing's text (R-21, step 3).
30. **Quality, the closed test and the launch** (`<CODE>-Q-02`, `<CODE>-Q-03`, `<CODE>-R-07` to
    `<CODE>-R-09`): a cheap phone and accessibility; the owner's play-test of the campaign; the
    Play policy, security and licence checks of "Before production"; the closed test, 12 testers
    for 14 days, which also measures the POC's questions about people; production access; the
    launch.
31. **After the launch:** worlds, one at a time, by [`new-world.md`](../design/new-world.md).

### Outputs

The game on Google Play; its release notes with "What is set up", its Data safety answers and its
listing.

### Checks

The game's `PrivacyPolicyTest` and `TermsPageTest`; the release run; the closed test's numbers;
Play Console's production access.

## The standard cards

Every game opens these cards, in this order, each placed on the game's tracker page after the one
above it. A stage may add cards of its own (a decision the bench raises, a world beyond the
launch's). The core's additions are one card for each code the fit test names; a game that adds
nothing has none. If the POC gate is a test with people, cards 30 and 31 move up to run before
card 10. "Script" says what F-29's script can do for the card: **all**, **part**, or
**no**.

| # | Stage | ID | Title | Labels | Depends on | Script |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | A | F (plain) | New game: `<paper game>` (the tracking card) | `agent`, `human`, `core` | F-23 | No: the fit test and the go |
| 2 | A | X (plain) | Decision: the game's name | `human`, `decision`, `core` | 1 | No |
| 3 | A | `<CODE>`-F-01 | The game's folder, label, milestones and tracker page | `agent`, `game:<slug>` | 2 | All |
| 4 | A | `<CODE>`-P-01 | The concept: the start page | `agent`, `human`, `game:<slug>` | 3 | Part: the page's sections |
| 5 | A | `<CODE>`-P-02 | Discovery review of the concept | `agent`, `human`, `game:<slug>` | 4 | No |
| 6 | B | `<CODE>`-G-01 | The rules in the engine | `agent`, `game:<slug>` | 5, R-22 | Part: the modules and the CI job |
| 7 | B | plain, `addition` | The core's engine additions (one card per O or K code) | `agent`, `core` | 6 | No |
| 8 | B | `<CODE>`-G-02 | The computer opponent and a terminal game | `agent`, `game:<slug>` | 6, 7 | No |
| 9 | B | `<CODE>`-G-03 | Speed and depth, measured | `agent`, `human`, `game:<slug>` | 8 | No |
| 10 | B | `<CODE>`-P-03 | The POC gate | `human`, `decision`, `game:<slug>` | 9 | No |
| 11 | C | `<CODE>`-X-01 | Decision: audience | `human`, `decision`, `game:<slug>` | 10 | No |
| 12 | C | `<CODE>`-D-01 | Story and cast | `agent`, `human`, `game:<slug>` | 11 | No |
| 13 | C | `<CODE>`-X-02 | Decision: the game's look | `agent`, `human`, `decision`, `game:<slug>` | 12 | No |
| 14 | D | `<CODE>`-G-04 | Boosters and anti-boosters, measured | `agent`, `human`, `game:<slug>` | 10, 12 | No |
| 15 | D | `<CODE>`-G-05 | Bosses, each proved winnable | `agent`, `human`, `game:<slug>` | 14 | No |
| 16 | D | `<CODE>`-D-02 | Worlds | `agent`, `human`, `game:<slug>` | 15 | No |
| 17 | D | `<CODE>`-G-06 | Missions, stars, the checker and the bench | `agent`, `game:<slug>` | 16 | No |
| 18 | D | `<CODE>`-G-07 | The launch levels and the difficulty curve | `agent`, `game:<slug>` | 17 | No |
| 19 | D | `<CODE>`-G-08 | The daily puzzle | `agent`, `game:<slug>` | 17 | No |
| 20 | D | `<CODE>`-D-03 | The first five minutes and two players | `agent`, `human`, `game:<slug>` | 18 | No |
| 21 | E | `<CODE>`-D-04 | Board, pieces and screens on the canvas | `agent`, `human`, `game:<slug>` | 13, 20 | No |
| 22 | E | `<CODE>`-D-05 | Motion: the signature moments first | `agent`, `human`, `game:<slug>` | 21 | No |
| 23 | E | `<CODE>`-D-06 | A map page on the canvas | `agent`, `game:<slug>` | 16, 21 | No |
| 24 | E | `<CODE>`-V-01 | Picture prompts with file names | `agent`, `human`, `game:<slug>` | 23 | No |
| 25 | E | `<CODE>`-D-07 | Design gate | `human`, `game:<slug>` | 22, 23, 24 | No |
| 26 | E | `<CODE>`-V-02 | The picture sheets | `agent`, `human`, `game:<slug>` | 25 | No |
| 27 | E | `<CODE>`-V-03 | Music and sounds | `agent`, `human`, `game:<slug>` | 16 | No |
| 28 | E | `<CODE>`-C-01 | Launch cosmetics and the rewarded ad's reward | `agent`, `human`, `game:<slug>` | 25 | No |
| 29 | E | `<CODE>`-B-01 | Icon and logo | `agent`, `human`, `game:<slug>` | 25 | No |
| 30 | F | plain, `addition` | The core's screen additions (one card per B or I code) | `agent`, `core` | 25 | No |
| 31 | F | `<CODE>`-A-01 | The board view | `agent`, `human`, `game:<slug>` | 30 | No |
| 32 | F | `<CODE>`-A-02 | The app: its look, its app ID, one game | `agent`, `human`, `game:<slug>` | 29, 31 | Part: the module and its build |
| 33 | F | `<CODE>`-R-01 | Accounts and keys | `agent`, `human`, `game:<slug>` | 32 | Part: the names from the slug |
| 34 | F | `<CODE>`-R-02 | Releases from `<slug>-v*` tags | `agent`, `game:<slug>` | 33 | Part: the tag prefix |
| 35 | F | `<CODE>`-R-03 | 12 testers for the closed test | `human`, `game:<slug>` | 34 | No |
| 36 | F | `<CODE>`-A-03 | The campaign and the map in the app | `agent`, `human`, `game:<slug>` | 18, 26, 34 | No |
| 37 | F | `<CODE>`-A-04 | The first five minutes in the app | `agent`, `human`, `game:<slug>` | 36 | No |
| 38 | F | `<CODE>`-A-05 | The daily puzzle and two players in the app | `agent`, `human`, `game:<slug>` | 19, 37 | No |
| 39 | F | `<CODE>`-V-04 | Pictures, music and sounds in the app; Credits | `agent`, `human`, `game:<slug>` | 26, 27, 36 | No |
| 40 | F | `<CODE>`-C-02 | The Shop's products and the rewarded ad | `agent`, `human`, `game:<slug>` | 28, 33, 36 | No |
| 41 | G | `<CODE>`-Q-01 | Crash reports and analytics | `agent`, `human`, `game:<slug>` | 33, 40 | No |
| 42 | G | `<CODE>`-R-04 | Privacy policy and terms | `agent`, `human`, `game:<slug>` | 41 | Part: the page stubs |
| 43 | G | `<CODE>`-R-05 | App content: rating, audience, ads | `human`, `game:<slug>` | 42 | No |
| 44 | G | `<CODE>`-R-06 | The store listing | `agent`, `human`, `game:<slug>` | 39, 40 | No |
| 45 | G | `<CODE>`-Q-02 | A cheap phone and accessibility | `agent`, `human`, `game:<slug>` | 39, 40 | No |
| 46 | G | `<CODE>`-Q-03 | Play-test of the campaign | `human`, `game:<slug>` | 39 | No |
| 47 | G | `<CODE>`-R-07 | Before production: policy, security, licences | `agent`, `human`, `game:<slug>` | 43, 44, 45, 46 | No |
| 48 | G | `<CODE>`-R-08 | The closed test | `agent`, `human`, `game:<slug>` | 35, 47 | No |
| 49 | G | `<CODE>`-R-09 | The launch | `human`, `game:<slug>` | 48 | No |

**Place in the line.** Cards 1 and 2 sit in the series' section of "Pinfold road to launch", 1
after F-23, 2 after 1. Every later card sits on the game's own tracker page, in this order, after
the card above it in the table; the core's additions (7, 30) sit on Pinfold's page, after the card
they follow here. Its red line is the launch, card 49. The milestones are "<Name>: Foundation"
(F), "POC" (P), "Brand" (B), "Design" (D), "Game design" (G, X), "App" (A), "Visuals" (V), "Money"
(C), "Quality" (Q) and "Release" (R), as Pinfold's phases are.

**Mechanical steps, for F-29.** The script does card 3 whole; the modules and the CI job of card 6;
the application module and its build of card 32; the names made from the slug in cards 33 and 34
(package, Firebase project, upload key file, secrets, tag prefix); the page stubs of card 42; and
opening cards 3 to 49 from this table with their IDs, labels, milestones, "Depends on" and "Place
in the line".

## The checklist

The "New game" template copies this list. Each line names the card that does it.

**Stage A: pick**

- [ ] The fit test: the nine answers, the answer and the codes it adds, measured on the day the card opened, and again on the day R-22 closed if the card opened before it (tracking card)
- [ ] Its own app: its campaign, look and listing (tracking card)
- [ ] The closed test named, and the owner's list of testers started (tracking card)
- [ ] The owner's go (tracking card)
- [ ] The market and the name: store, web and trademark searches, the owner's pick, the game's decision 0001 (X card)
- [ ] `games/<slug>/` with the start page's sections, the asset register and `CLAUDE.md`; the label, milestones and tracker page (`<CODE>-F-01`)
- [ ] The concept in the start page, with "People, time and money" and "Not doing" (`<CODE>-P-01`)
- [ ] The discovery review; each finding a card or an open decision (`<CODE>-P-02`)

**Stage B: prove**

- [ ] The rules in the engine; the shared test kit passes (`<CODE>-G-01`)
- [ ] Each engine addition in the core, labelled `addition` (core cards)
- [ ] The computer opponent and `cli play` (`<CODE>-G-02`)
- [ ] Speed and depth measured, in the game's docs (`<CODE>-G-03`)
- [ ] The POC gate's record; the questions only people answer moved to the closed test (`<CODE>-P-03`)

**Stage C: identity**

- [ ] The audience's record (`<CODE>-X-01`)
- [ ] Story and cast (`<CODE>-D-01`)
- [ ] The look's record, with its contrast and colour-blind checks (`<CODE>-X-02`)

**Stage D: game design**

- [ ] Boosters and anti-boosters measured on the bench (`<CODE>-G-04`)
- [ ] Every boss proved winnable with what the player can own (`<CODE>-G-05`)
- [ ] `worlds.md`: worlds, ideas, bosses, star gates (`<CODE>-D-02`)
- [ ] Missions, stars, the checker and the bench (`<CODE>-G-06`)
- [ ] The launch levels and the difficulty curve, with the bench's numbers (`<CODE>-G-07`)
- [ ] The daily puzzle, its supply counted (`<CODE>-G-08`)
- [ ] The first five minutes and two players (`<CODE>-D-03`)

**Stage E: look and feel**

- [ ] Board, pieces and the core's screens on the canvas, light and dark (`<CODE>-D-04`)
- [ ] Motion: the signature moments first (`<CODE>-D-05`)
- [ ] A map page on the canvas (`<CODE>-D-06`)
- [ ] Picture prompts with exact file names (`<CODE>-V-01`)
- [ ] The design gate: the owner's approval (`<CODE>-D-07`)
- [ ] The picture sheets, made and checked (`<CODE>-V-02`)
- [ ] Music and sounds: one Suno Pro month, terms saved, within the size budget (`<CODE>-V-03`)
- [ ] Launch cosmetics and the rewarded ad's reward (`<CODE>-C-01`)
- [ ] Icon and logo (`<CODE>-B-01`)

**Stage F: build**

- [ ] Each screen addition in the core, labelled `addition` (core cards)
- [ ] The board view (`<CODE>-A-01`)
- [ ] The app with its `GameLook`, app ID and one game; screenshots in CI (`<CODE>-A-02`)
- [ ] Accounts and keys, recorded in its "What is set up" (`<CODE>-R-01`)
- [ ] A `<slug>-v*` tag reaches the internal track (`<CODE>-R-02`)
- [ ] 12 testers ready for 14 days (`<CODE>-R-03`)
- [ ] The campaign and the map in the app (`<CODE>-A-03`)
- [ ] The first five minutes in the app (`<CODE>-A-04`)
- [ ] The daily puzzle and two players in the app (`<CODE>-A-05`)
- [ ] Pictures, music and sounds in the app, each with its register row; Credits; the download measured (`<CODE>-V-04`)
- [ ] The Shop's products and the rewarded ad (`<CODE>-C-02`)

**Stage G: Google and launch**

- [ ] Crash reports and the game's analytics events (`<CODE>-Q-01`)
- [ ] Privacy policy and terms at `/dots/<slug>/`, with their checks; Data safety (`<CODE>-R-04`)
- [ ] Content rating, target audience and ads declaration (`<CODE>-R-05`)
- [ ] The store listing: text, screenshots, video (`<CODE>-R-06`)
- [ ] A cheap phone and accessibility (`<CODE>-Q-02`)
- [ ] The owner's play-test of the campaign (`<CODE>-Q-03`)
- [ ] Before production: Play policy, security, licences and Credits (`<CODE>-R-07`)
- [ ] The closed test: 12 testers, 14 days, the POC's questions measured (`<CODE>-R-08`)
- [ ] The launch (`<CODE>-R-09`)

## Appendix: the start page's sections

`games/<slug>/docs/start-here.md` is the game's first page: every session of the game reads it
before planning anything. Its sections come from Sixth Stone's. `<CODE>-F-01` writes them as
headings, each with a line saying which stage fills it; the stage that fills a section replaces
that line.

| Section | What it holds | Filled in |
| --- | --- | --- |
| **The game in one paragraph** | The paper game, the campaign, the opponent, two players, the daily puzzle, and how it looks, in one paragraph | A, step 4 |
| **Background** | Every document that came before this page, what to take from each and what to ignore; this page wins where they disagree | A, step 4 |
| **Shared with the series, owned by the game** | What the series shares ([`shared-core.md`](shared-core.md)), and the game's own paper and inks, medium, cast, board frame, signature moments, boosters, music and source sounds | A, step 4; C, steps 10 and 11 |
| **What the core gives and what the game adds** | By area (look, rules, computer, match, campaign, bench, daily, tutorial, board view, motion, sound, screens, money, release): what comes from the core, which shared part or place, what the game adds in its folder. The fit test's codes | A, step 1 and 4 |
| **Rules** | The board, a turn, the gaps settled, special pieces | A, step 4; B, step 5 |
| **The computer** | Measured facts, what to build, the strength steps, "why did I lose" if the game needs it | B, steps 6 and 7 |
| **Boosters** | The measured table, each booster with where it is won, its effect and limits, the rules for every booster | D, step 12 |
| **Worlds** | The worlds with their ideas, bosses and computer strength; the shape inside a world; stars | D, steps 13 to 15 |
| **The daily puzzle** | What a puzzle is, the supply, the source | D, step 16 |
| **The first five minutes** | The lessons, and a target a test or the closed test checks | D, step 16 |
| **Look** | The look's record in short; the board, pieces and frame; where the canvas is | C, step 11; E |
| **Pictures** | How many sheets and why; where the prompts are | E, steps 18 and 19 |
| **Sounds and music** | The tracks and sounds, and those made in code | E, step 20 |
| **Audience, money and store** | The audience's record, the money rules it follows, the store's tone, the closed test | A, step 1; C, step 9; E, step 21 |
| **People, time and money** | Who builds it, hours a week, what it costs (the Suno month, anything else needing a record), the target date, what counts as success | A, step 4 |
| **Not doing** | What the game will not have, each with its reason, so no card is opened for it | A, step 4, then any card that drops something |
| **Gates** | The POC gate and the design gate, and the questions left for the closed test | B, step 8; E, step 18 |
| **The tasks** | The tracker page and the tracking card; no status | A, step 3 |
| **Level fields** | The game's keys on the core's level format | D, step 15 |
| **Open decisions** | Each open question with its default until settled | Every stage |
