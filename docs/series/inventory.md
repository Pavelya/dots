# Pinfold, sorted for the shared core

Every part of Pinfold at commit `4f49af9`, sorted into three groups, with one line on why:

- **Core:** every kind of game in scope needs it ([`games.md`](games.md), "The kinds").
- **Kit:** some kinds use it, with settings.
- **Pinfold only:** the rules of Dots and Pinfold's own look.

A file whose main part is core but which holds some of Dots says so ("… is Pinfold's"): in the
move, that part goes to `games/pinfold/` and the rest to `core/`. The shared parts and the places
for additions are in [`shared-core.md`](shared-core.md).

`check_inventory.sh` (in this folder) lists every source file, resource folder, test folder,
script, workflow, document folder and decision record from the repository, and fails if this page
leaves one out. CI runs it (the `inventory` job of `test.yml`). With `gh` signed in, it also
checks that every task merged since 2026-11-21 is named below.

## The code in numbers

Lines in each group, counting each file under its main group:

| Module | Core | Kit | Pinfold only | All |
| --- | --- | --- | --- | --- |
| `engine` | 3,081 | 628 | 3,413 | 7,122 |
| `cli` | 86 | 925 | 845 | 1,856 |
| `app` | 18,196 | 1,045 | 4,226 | 23,467 |
| **All** | 21,363 | 2,598 | 8,484 | 32,445 |

Core and kit files hold 23,961 of 32,445 lines (74%). Five of the biggest core files also hold
much of Dots: `GameViewModel`, `GameBoard`, `DotsApp`, `Times` and `PlayAGame`, 5,903 lines together.
Counted as Pinfold's, they bring core and kit down to 18,058 lines (56%). The truth lies between.

## The engine

### `engine/src/main/kotlin/dots/engine`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `Action.kt` | 121 | Pinfold only | Dots's moves (place, pass, stop, the boosters' targets). The core's move is the game's own type |
| `Area.kt` | 48 | Pinfold only | Captured areas, for drawing rings |
| `Game.kt` | 68 | Core | A game with every state kept: exact undo and a record at any time. Generic once the state is the game's |
| `GameRecord.kt` | 49 | Core | Settings plus moves, replayed exactly, as one line; the `dots/1` settings text is Pinfold's |
| `GameSettings.kt` | 32 | Pinfold only | Board size, dot budget, opening |
| `GameState.kt` | 959 | Pinfold only | The rules of Dots. Its turn fields map onto the core's turn |
| `Grounding.kt` | 171 | Pinfold only | Which dots can still be captured |
| `MoveResult.kt` | 105 | Pinfold only | Captures and booster effects, for Dots's motion |
| `Notation.kt` | 22 | Kit | Point names (`e5`) for any square grid (B1) |
| `Openings.kt` | 52 | Pinfold only | Dots's starting crosses |
| `PlayRecord.kt` | 25 | Core | A record that replays: a free game, a level or a daily attempt |
| `Player.kt` | 17 | Core | The two sides become the core's `Side`; `Pos` is kit for square grids |
| `TurnRule.kt` | 29 | Pinfold only | The boss's two-dot turns; the countdown to them is the core's announcement |

### `engine/src/main/kotlin/dots/ai`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `Ai.kt` | 133 | Core | The opponent's interface (choose, with "stop now"); `AiConfig` and the strengths' values are Pinfold's |
| `Cleanup.kt` | 144 | Pinfold only | Collecting after a stop, a rule of Dots |
| `Goal.kt` | 60 | Pinfold only | The level's mission as the computer's goal |
| `Hints.kt` | 45 | Pinfold only | Groups close to capture, for the threat highlight |
| `Match.kt` | 16 | Kit | Two computers play a game out: the bench's loop |
| `SearchAi.kt` | 446 | Kit | Search with a time limit and varied moves (O1), once its scoring of Dots moves to Pinfold |
| `ThreatFinder.kt` | 312 | Pinfold only | Which groups can be captured, and how soon |

### `engine/src/main/kotlin/dots/campaign`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `Campaign.kt` | 86 | Core | Worlds and levels read from numbered files; the start-in-the-middle rule is Pinfold's |
| `Chest.kt` | 57 | Core | A chest's choices (decisions 0027, 0038) |
| `Cosmetic.kt` | 32 | Core | Cosmetics earned at star counts (decision 0030); the catalogue is Pinfold's |
| `Level.kt` | 547 | Core | The level's core keys (world, number, name, strength, boosters, stars, rule, note); its map, mission and holes are Pinfold's |
| `LevelFormat.kt` | 229 | Core | The `key: value` file and its errors with line numbers; Dots's keys are Pinfold's |
| `LevelHint.kt` | 63 | Pinfold only | What the Hint booster finds in Dots |
| `LevelRecord.kt` | 144 | Core | A level game that replays, with spent, gifted, owned and ad boosters (decision 0040) |
| `MissionGoal.kt` | 83 | Pinfold only | Each side's goal in a Dots mission |
| `MissionStatus.kt` | 179 | Core | Open, passed or failed; judging a Dots mission is Pinfold's |
| `Progress.kt` | 356 | Core | Stars, owned boosters, chests, cosmetics, failures: everything saved and backed up |
| `Solver.kt` | 682 | Pinfold only | Proves a Dots puzzle level; every game brings its own proof to the bench |
| `Stars.kt` | 139 | Core | Two targets for two and three stars, higher better; what they count is Pinfold's |
| `Title.kt` | 23 | Core | The title from total stars (decision 0027); the names are Pinfold's |
| `Tutorial.kt` | 144 | Kit | Steps worked out from the position, one sentence and a point at a time; the lessons are Pinfold's |
| `WallCost.kt` | 277 | Pinfold only | The solver's lower bounds |
| `World.kt` | 39 | Core | A world's levels, name and the stars that open it (decision 0022) |

### `engine/src/main/kotlin/dots/daily`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `Daily.kt` | 51 | Core | Puzzles shipped as a file per year, read offline |
| `DailyClock.kt` | 29 | Core | A new puzzle at the phone's midnight |
| `DailyFormat.kt` | 66 | Core | One block per `date:`; the computer, mission and map lines are Pinfold's |
| `DailyGenerator.kt` | 152 | Pinfold only | Makes Dots puzzles in the CLI |
| `DailyProgress.kt` | 109 | Core | One finished attempt of a day |
| `DailyPuzzle.kt` | 78 | Pinfold only | A Dots puzzle: board, mission, defending computer |
| `DailyRecord.kt` | 48 | Core | An attempt that replays, named by its day |
| `DailyShare.kt` | 87 | Core | The spoiler-free share text, with the game's name as a setting |
| `Day.kt` | 77 | Core | A calendar day without `java.time` |
| `Streak.kt` | 85 | Core | The streak and its weekly freeze |

### `engine/src/main/kotlin/dots/log`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `GameLogEntry.kt` | 314 | Core | One JSON line per game; `red`, `blue` and `threats` become scores per side and the assist setting |
| `PlayerStats.kt` | 92 | Core | Games played and won; dots captured and the best capture are Pinfold's |

## The CLI

### `cli/src/main/kotlin/dots/cli`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `Balance.kt` | 152 | Pinfold only | How each Dots tier attacks and defends |
| `Bench.kt` | 322 | Kit | Tiers and stand-ins against every level; the tiers are Pinfold's |
| `CheckLevels.kt` | 141 | Kit | Every level proved in CI; the proof is each game's |
| `Curve.kt` | 181 | Kit | A stand-in person playing a level; its moves are Pinfold's |
| `DailyCommand.kt` | 46 | Pinfold only | Runs Dots's puzzle generator |
| `LogCheck.kt` | 86 | Core | Replays shared logs and flags results that don't match |
| `Main.kt` | 453 | Pinfold only | The terminal Dots game; its command list becomes each game's |
| `PlacingReport.kt` | 89 | Kit | Compares two taps and drag from logs, for games that use I1 |
| `PocReport.kt` | 192 | Kit | A POC test week's numbers from logs |
| `SpareStars.kt` | 87 | Pinfold only | Stars for dots to spare |
| `Variants.kt` | 107 | Pinfold only | Dots's game formats compared |

## The app

### `app/src/main/kotlin/io/github/pavelya/dots`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `DotsApplication.kt` | 402 | Core | The app-wide objects; which game they serve is Pinfold's wiring |
| `MainActivity.kt` | 46 | Core | The one activity |
| `ReviewPrompt.kt` | 25 | Core | Google Play's review prompt |

### `app/src/main/kotlin/io/github/pavelya/dots/ads`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `AdMobAds.kt` | 215 | Core | AdMob and the consent form (decision 0041) |
| `AdOffers.kt` | 163 | Core | The two places an ad is offered and its limits (money.md) |
| `Ads.kt` | 82 | Core | What rewarded ads can do now |
| `ConsentWait.kt` | 85 | Core | Holds the loading screen until the consent form is settled |
| `RestrictedProcessing.kt` | 37 | Core | Non-personalised ads (decision 0044) |

### `app/src/main/kotlin/io/github/pavelya/dots/age`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `AgeRule.kt` | 56 | Core | Play's age range applied to ads and Analytics (decision 0044) |
| `FakeAge.kt` | 96 | Core | Made-up age answers for tests and the developer menu |
| `PlayAge.kt` | 49 | Core | Asks Play's Age Signals API |

### `app/src/main/kotlin/io/github/pavelya/dots/analytics`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `Analytics.kt` | 81 | Core | The game's events (decision 0033); every game reports the same ones |
| `ReportingJournal.kt` | 18 | Core | Reports each level start once |

### `app/src/main/kotlin/io/github/pavelya/dots/audio`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `AndroidAudio.kt` | 369 | Core | Effects and music fades on their own thread |
| `Audio.kt` | 50 | Core | What the screens ask of sound |
| `AudioRules.kt` | 110 | Core | When the game may make a sound |
| `Sounds.kt` | 90 | Core | Volumes and the sound lists' shape; the effects and tracks named are Pinfold's |

### `app/src/main/kotlin/io/github/pavelya/dots/data`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `AppSettings.kt` | 138 | Core | Settings every game has (sound, vibration, placing method); the free game's board size and length are Pinfold's |
| `CampaignJournal.kt` | 62 | Core | How a level's game ended, once saved |
| `Credits.kt` | 188 | Core | Credits and their check against the app's files; the list is Pinfold's |
| `Notices.kt` | 65 | Core | The open-source notices the build carries (A-61), read from the oss-licenses plugin's files; which licence or text a notice shows is in `Credits` |
| `DailyRepository.kt` | 159 | Core | The daily puzzle's clock and saved attempts |
| `GameStore.kt` | 217 | Core | A saved game per mode, and the game log |
| `PreferencesStore.kt` | 20 | Core | Opens a store, replacing a damaged one |
| `ProgressRepository.kt` | 254 | Core | The campaign progress, backed up |
| `ReviewRule.kt` | 30 | Core | When to ask for a review |
| `SettingsRepository.kt` | 134 | Core | Settings kept on the phone |
| `ShopData.kt` | 68 | Core | Purchases Google Play confirmed, outside the backup |
| `StatsRepository.kt` | 73 | Core | Stats' totals, kept with the progress; which totals is each game's |
| `StoredAdLog.kt` | 48 | Core | The ad limits' record |
| `StoredConsent.kt` | 29 | Core | Whether the consent form is settled, for the next start |
| `ThemeChoice.kt` | 160 | Kit | The board theme, piece style and ring effect in use; the catalogue is Pinfold's |

### `app/src/main/kotlin/io/github/pavelya/dots/game`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `BoardMoment.kt` | 102 | Pinfold only | A dot that landed, with its capture and threat, for Dots's motion |
| `BossCountdown.kt` | 18 | Kit | The count to the boss's special turn: the core's announcement without a mark |
| `GameViewModel.kt` | 1072 | Core | One per game: the state, the computer off the main thread with a time limit, one UI state, saved after each move. Its Dots parts move to Pinfold |
| `OpponentLook.kt` | 96 | Kit | The opponent's moods and a boss's faces, for games with a face |
| `Opponents.kt` | 98 | Core | The computer's thinking limits; the strengths are Pinfold's |
| `Placement.kt` | 18 | Kit | The two-tap check (I1) |

### `app/src/main/kotlin/io/github/pavelya/dots/haptics`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `AndroidHaptics.kt` | 97 | Core | Vibrations and the phone's own settings |
| `Haptics.kt` | 38 | Core | The three vibrations of motion.md |

### `app/src/main/kotlin/io/github/pavelya/dots/shop`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `PlayBilling.kt` | 103 | Core | Google Play Billing |
| `PlayStore.kt` | 228 | Core | Prices, purchases, acknowledgement, offline owning |
| `Store.kt` | 135 | Core | Where the Shop sells |

### `app/src/main/kotlin/io/github/pavelya/dots/ui`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `DotsApp.kt` | 1104 | Core | Every route of flows.md; Notebook is fixed here (line 287) |
| `Music.kt` | 32 | Core | Which music plays on which screen; the tracks are Pinfold's |

### `app/src/main/kotlin/io/github/pavelya/dots/ui/board`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `BoardGeometry.kt` | 27 | Kit | Points of a square grid in an area, and which a touch means (B1) |
| `BoardStyle.kt` | 239 | Pinfold only | Dots's board inks and sizes, from the theme |
| `BoardView.kt` | 1633 | Pinfold only | Draws a Dots position: rings, hatching, pieces, marks |
| `PlayableBoard.kt` | 176 | Kit | Touches to tap, aim and release events (I1) |
| `RingEffectDrawing.kt` | 158 | Pinfold only | Ring effects, a Pinfold cosmetic |
| `StyleShapes.kt` | 184 | Pinfold only | Piece style outlines |
| `TitleCapture.kt` | 59 | Pinfold only | The capture that plays on the title page |

### `app/src/main/kotlin/io/github/pavelya/dots/ui/motion`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `Cues.kt` | 230 | Core | Effects started at a time in a moment; the cue lists are Pinfold's |
| `Moments.kt` | 47 | Pinfold only | How a capture plays |
| `Motion.kt` | 155 | Core | Remove animations shows each end state |
| `Notes.kt` | 103 | Core | Notes and cards sliding in and out |
| `Times.kt` | 1105 | Core | The clocks and the timing rules; the times of Dots's moments are Pinfold's |

### `app/src/main/kotlin/io/github/pavelya/dots/ui/screen`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `AdViews.kt` | 118 | Core | A rewarded ad's offer |
| `BoardTouches.kt` | 111 | Kit | Each world's doodles beside the opponent's photo, for games with a photo |
| `BoosterViews.kt` | 401 | Core | The tool bar's boosters and their preview |
| `ChestNote.kt` | 235 | Core | The chest after every tenth level |
| `ChoicePage.kt` | 203 | Core | A page of looks to choose from |
| `DailyPuzzleNote.kt` | 245 | Core | Today's puzzle note |
| `DoodleMoves.kt` | 205 | Core | Map pictures that move and answer a tap |
| `Doodles.kt` | 136 | Core | Icons drawn in code (pause, sound, star, flag) |
| `Faces.kt` | 235 | Kit | The opponent's faces as pictures, for games with a face |
| `FirstMeetings.kt` | 50 | Pinfold only | Rocks on 4-1, pearls on 4-2 |
| `GameBoard.kt` | 1729 | Core | The game screen's frame: top row, opponent, board area, tally, tool bar. Its Dots parts move to Pinfold |
| `GameMotion.kt` | 447 | Pinfold only | Where a capture's "+N" flies |
| `GameScreen.kt` | 604 | Core | The game screen and what a level or a daily puzzle adds to it |
| `LevelCard.kt` | 390 | Core | The Level card; its special-point rows are Pinfold's |
| `LevelNote.kt` | 158 | Core | The level's rules during play |
| `LevelOnBoard.kt` | 310 | Core | The mission note on the board; its Dots missions are Pinfold's |
| `LevelText.kt` | 223 | Pinfold only | A Dots mission in words |
| `LoadingScreen.kt` | 230 | Core | The loading screen; its icon and colours come from the look |
| `LockNote.kt` | 305 | Core | The taped note for a locked level, world or chest; every game's map has levels, worlds and chests |
| `LookScreens.kt` | 179 | Kit | Piece style and ring names, for games with those cosmetics |
| `MapCalls.kt` | 116 | Core | The map's calls on arrival |
| `MapPage.kt` | 255 | Core | A world's map pictures, light and dark |
| `MapScreen.kt` | 1260 | Core | The map, home of every game |
| `MapStyle.kt` | 44 | Core | The map's inks by role, from the look |
| `NoteText.kt` | 17 | Core | Text styles of notes and cards |
| `PaperPage.kt` | 339 | Core | The menu screens' paper, from the look |
| `PauseNote.kt` | 262 | Core | Pause |
| `PlayAGame.kt` | 1016 | Core | Free play and 1 vs 1 setup; Dots's board sizes and game length are Pinfold's |
| `ResultNote.kt` | 560 | Core | One result note for every mode |
| `RulesScreen.kt` | 171 | Pinfold only | How to play Dots, with real positions; the page's frame is the core's |
| `SettingsDetails.kt` | 216 | Core | Privacy, Credits, licences and the notices from the libraries |
| `SettingsScreen.kt` | 295 | Core | Settings and the developer menu's door |
| `ShopScreen.kt` | 604 | Core | The Shop; its tabs are each game's cosmetics |
| `SpecialPoints.kt` | 127 | Pinfold only | Holes, rocks and pearls |
| `StatsScreen.kt` | 150 | Core | Stats; its totals are each game's |
| `StopViews.kt` | 252 | Pinfold only | Stop and Done, rules of Dots |
| `ThemeScreen.kt` | 90 | Core | Choosing a board theme |
| `TitleCard.kt` | 84 | Core | The title, the bar and the stars to the next one |
| `TitlePage.kt` | 262 | Core | The first start's title page; what plays on it and its words are each game's |
| `TutorialNote.kt` | 167 | Core | The tutorial's step note |

### `app/src/main/kotlin/io/github/pavelya/dots/ui/theme`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `BoardLook.kt` | 197 | Pinfold only | Dots's board sizes |
| `Cosmetics.kt` | 25 | Kit | A board with a piece style and ring effect in place of the theme's |
| `NeonArcadeTheme.kt` | 68 | Pinfold only | A Pinfold board theme |
| `NotebookTheme.kt` | 184 | Pinfold only | Pinfold's look: the first value of the look object |
| `PlainTheme.kt` | 96 | Pinfold only | The POC's look, kept as proof a look is data |
| `StarChartTheme.kt` | 56 | Pinfold only | A Pinfold board theme |
| `Theme.kt` | 270 | Core | Becomes the look object; Notebook's defaults and names leave it |

### `app/src/debug/kotlin/io/github/pavelya/dots/analytics`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `BuildAnalytics.kt` | 20 | Core | Debug builds log events only |

### `app/src/release/kotlin/io/github/pavelya/dots/analytics`

| File | Lines | Group | Why |
| --- | --- | --- | --- |
| `BuildAnalytics.kt` | 44 | Core | Store builds send to Firebase |

## Resources

| Part | Group | Why |
| --- | --- | --- |
| `engine/src/main/resources/levels` | Pinfold only | The 75 level files. Their file syntax and core keys are the core's level format |
| `engine/src/main/resources/daily` | Pinfold only | `2027.txt`, Dots puzzles for every day of 2027. A dated file is one of the core's daily sources |
| `app/src/main/res/drawable` | Pinfold only | The launcher icon and the loading window: brand marks in the look |
| `app/src/main/res/drawable-nodpi` | Pinfold only | Faces, bosses and map pictures, cut by `make_pictures.py` |
| `app/src/main/res/font` | Pinfold only | Caveat and Nunito, Notebook's fonts |
| `res/mipmap-anydpi-v26`, `res/mipmap-hdpi`, `res/mipmap-mdpi`, `res/mipmap-xhdpi`, `res/mipmap-xxhdpi`, `res/mipmap-xxxhdpi` | Pinfold only | The app icon |
| `app/src/main/res/values` | Core | `strings.xml` splits: the core's screens' strings and Pinfold's (its name, rules, levels). `colors.xml` and `themes.xml` take the paper from the look |
| `app/src/main/res/values-night`, `app/src/main/res/values-v31` | Core | The window's dark and Android 12 start-up settings |
| `app/src/main/res/xml` | Core | Backup rules and the file provider for the game log |
| `app/src/main/assets/audio` | Pinfold only | Pinfold's effects and music; the core plays whatever the look names |
| `app/src/main/assets/licences` | Core and Pinfold only | Licence texts Credits opens: the libraries' (Apache 2.0, Android SDK, Play Core, and the notices A-61 adds for Protocol Buffers, Checker Framework and archive-patcher) are the core's; the OFL with Caveat's and Nunito's copyright lines is Pinfold's (decision 0058) |
| `app/src/main/AndroidManifest.xml`, `app/src/release/AndroidManifest.xml` | Core | One activity and the permissions every game needs; each game's app ID is its own |
| `app/build.gradle.kts` | Pinfold only | The application module: app ID, versions, signing. The core gets a library module |
| `app/src/test` | Core and Pinfold only | Tests and screenshots of core screens move with them; tests of Dots and Pinfold's look stay. The store video recorder (`StoreVideoTest`, `StoreVideoShots`) is kit |
| `app/src/test/screenshots` | Pinfold only | Pinfold's reference screenshots. The core's screens are checked through each game's screenshots |
| `engine/src/test`, `cli/src/test` | Core and Pinfold only | Tests follow their code. `AssetRegisterTest`, `PrivacyPolicyTest`, `TermsPageTest` and `HomePageTest` check the series' register and site |

## Scripts, workflows and the build

| Part | Group | Why |
| --- | --- | --- |
| `.github/workflows/test.yml` | Core | Every game's tests on every pull request |
| `.github/workflows/release.yml` | Core | One release workflow, per game by tag prefix |
| `.github/workflows/screenshots.yml` | Core | Records every game's screenshots in CI (decision 0021) |
| `.github/workflows/pages.yml` | Core | Publishes the series' site |
| `.github/workflows/store-video.yml` | Kit | Records a game's store video |
| `.github/workflows/poc-release.yml` | Pinfold only | POC builds from `poc-v*` tags |
| `.github/scripts/play-upload.sh` | Core | Uploads a bundle through the Play Developer API |
| `.github/scripts/check-release-dex.py` | Core | Checks the shrunk release build |
| `.github/scripts/check-release-notices.sh` | Core | Checks the open-source notices in a release bundle (A-61) |
| `.github/ISSUE_TEMPLATE`, `.github/pull_request_template.md`, `.github/dependabot.yml` | Core | How the series works |
| `.github`, `.github/workflows`, `.github/scripts` | Core | The folders of the above |
| `gradle`, `gradlew`, `gradlew.bat`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties` | Core | One build for every module; `settings.gradle.kts` lists each game |
| `docs/design/illustrations/make_pictures.py` | Core | Cuts and recolours every game's sheets; the inks come from the look |
| `docs/design/sound/make_music.py`, `docs/design/sound/make_effects.py` | Kit | Music loops and their size budget (decision 0046); effects made in code |
| `docs/design/canvas/draw.py` | Pinfold only | Pinfold's canvas frames |
| `docs/design/motion/draw.py` | Pinfold only | Pinfold's motion mock-ups |
| `docs/design/pieces/draw.py`, `star_chart.py`, `neon_arcade.py`, `cosmetics.py`, `simulate.py` | Pinfold only | Pinfold's pieces and their colour-blindness check |
| `docs/line/build.py`, `docs/line/test_build.py` | Core | Builds every game's tracker page from its line file and GitHub (F-30) |
| `docs/mac/move.py`, `docs/mac/test_move.py` | Core | Moves the owner's memory, settings, repositories and material folders to a new Mac (F-31) |
| `docs/store/draw.py`, `docs/store/video/make.py` | Kit | Store images and the video, made from a game's screenshots |

## Documents and other files

| Part | Group | Why |
| --- | --- | --- |
| `README.md` | Pinfold only | Pinfold's rules and computer. The series gets its own |
| `CLAUDE.md` | Core | How the series works; each game's own layout, commands and design inputs move to `games/<slug>/CLAUDE.md` (decision 0056) |
| `SECURITY.md` | Core | The series' security contact |
| `.gitignore`, `.claude` | Core | Repository settings |
| `docs` | Core and Pinfold only | Splits into the series' `docs/` and each game's `games/<game>/docs/`, row by row below |
| `docs/plan.md` | Pinfold only | Pinfold's plan, phases and gates |
| `docs/poc` | Pinfold only | Pinfold's POC: charter, architecture, test protocol, results. `architecture.md`'s rules become the series' |
| `docs/release.md` | Core and Pinfold only | How to release is the series'; Pinfold's accounts, IDs and answers are Pinfold's |
| `docs/assets.md` | Core and Pinfold only | The register's rules and the core's rows; every row today is Pinfold's and moves to its own register. One check reads every register (decision 0058) |
| `docs/licences` | Core and Pinfold only | Suno's and OpenAI's terms are kept once, in the core; the OFL copy with Caveat's and Nunito's lines is Pinfold's (decision 0058) |
| `docs/mac` | Core | Moving the owner's work to a new Mac: what moves, what stays behind, the steps by hand (F-31) |
| `docs/line` | Core and each game | The tracker page's design (`page.html`) and how it is built are the series'; each game's line file (`pinfold.md`, `sixthstone.md`) is that game's |
| `docs/images` | Pinfold only | Diagrams of Pinfold's plan and campaign |
| `docs/store` | Pinfold only | Pinfold's listing text, images and video |
| `docs/decisions` | Pinfold only | Pinfold's records, among them the series and kit records decision 0054 adopts by number. See [Decisions](#decisions) |
| `docs/series` | Core | This write-up, the kinds and the fit test, the playbook for a new game (`new-game.md`), and the series' own decision records in `docs/series/decisions` |
| `site` | Core | The series' site and its workflow. The pages in it are each game's: Pinfold's at the root, a later game's under its slug (decision 0059) |
| `docs/design/flows.md`, `game-screens.md` | Core | The screens and flows every game follows |
| `docs/design/motion.md` | Core and Pinfold only | Its rules for all motion are the series'; its moments are Pinfold's |
| `docs/design/sound.md` | Core and Pinfold only | Its rules for all sound are the series'; its effects and tracks are Pinfold's |
| `docs/design/money.md` | Core | The money rules every game follows; the catalogue is Pinfold's |
| `docs/design/first-start.md` | Pinfold only | What a new player sees before Level 1; each game makes its own title moment |
| `docs/design/new-world.md`, `world-news.md` | Kit | How a world is made and announced, for games with a campaign |
| `docs/design/theme-notebook.md`, `theme-star-chart.md`, `theme-neon-arcade.md`, `theme-notebook.svg`, `theme-star-chart.svg`, `theme-neon-arcade.svg`, `pieces.md`, `cosmetics.md`, `rocks-and-pearls.md` | Pinfold only | Pinfold's look, pieces and special points |
| `docs/design/illustrations.md` | Core and Pinfold only | "The look of every picture" and "Making the pictures" are the series'; the cast is Pinfold's |
| `docs/design/world-1.md`, `world-2.md`, `world-3.md`, `world-4.md`, `difficulty.md` | Pinfold only | Pinfold's worlds and difficulty |
| `docs/design/names.md`, `investigation.md`, `references.md` | Pinfold only | Pinfold's naming and research |
| `docs/design/brand` | Pinfold only | Pinfold's icon and logo. School 25's mark (decision 0052) is the series' |
| `docs/design/canvas`, `docs/design/motion`, `docs/design/sound`, `docs/design/illustrations`, `docs/design/pieces`, `docs/design/moodboards` | Pinfold only | Pinfold's frames, mock-ups, sounds, pictures and mood boards (the scripts in them are above) |

## Decisions

Each decision record: **series** (every game follows it), **kit** (games with that part follow it),
or **Pinfold only**. Decision 0054 adopts the series and kit records by number and says which part
of each every game follows. Records 0049 to 0060 and 0062 were written for the series and are in
[`decisions/`](decisions/); the rest are in Pinfold's `docs/decisions/`. Both folders take numbers
from one line, and `DecisionRecordsTest` (`:cli:test`) fails if two records share a number.

| Record | Group | Why |
| --- | --- | --- |
| `0001-poc-before-full-plan` | Series | Every game starts with a proof of concept; Sixth Stone did |
| `0002-poc-app-id-and-distribution` | Pinfold only | Pinfold's test app |
| `0003-difficulty-by-levels-not-a-picker` | Series | The campaign assumes it |
| `0004-free-to-play-cosmetics-and-rewarded-ads` | Series | The money rules |
| `0005-audience-casual-adults` | Series | The default; a game may widen it (Sixth Stone's 0002 adds teens) |
| `0006-boosters-campaign-only` | Series | Boosters earned, never sold |
| `0007-languages` | Pinfold only | Replaced by 0036 |
| `0008-budget` | Series | Free tools; the Play account once, a Suno month per game (decision 0054) |
| `0009-asset-ownership` | Series | Clean, recorded sources for every asset |
| `0010-own-name` | Series | Each game its own name; the paper game's name only as a word |
| `0011-android-first` | Series | Android first, assets ready for iOS |
| `0012-launch-theme-and-first-boosters` | Pinfold only | Notebook and Dots's boosters |
| `0013-music-and-sound-sources` | Series | Music from Suno, effects made by us |
| `0014-multiplayer-order` | Kit | Two players on one phone, for games played by two; the rest replaced by 0047 |
| `0015-launch-size` | Pinfold only | Pinfold's levels at launch |
| `0016-name-pinfold` | Pinfold only | Pinfold's name |
| `0017-public-repository` | Series | The series' repository is public |
| `0018-personal-email-in-history` | Series | The history moves with the repository |
| `0019-no-domain` | Series | The site stays on GitHub Pages at `pavelya.github.io/dots/`; the repository keeps its name |
| `0020-few-sound-effects-and-suno-sounds` | Series | Few sounds in a level; the count of 17 is Pinfold's |
| `0021-screenshots-recorded-in-ci` | Series | Screenshots recorded on Linux in CI |
| `0022-worlds-open-with-boss-and-stars` | Kit | The rule for games with worlds; the star counts are each game's |
| `0023-undo-is-a-campaign-booster` | Pinfold only | Undo as one of Pinfold's boosters |
| `0024-two-taps-or-drag` | Kit | The two-tap check (I1) |
| `0025-free-play-budget-by-default` | Pinfold only | Dots's dot budget |
| `0026-drag-is-the-default` | Kit | The default for I1 |
| `0027-chests-own-boosters-and-title` | Series | Chests, owned boosters and the title from stars |
| `0028-worlds-and-themes` | Series | Worlds are chapters; themes are for the board |
| `0029-themes-hidden-until-the-shop` | Pinfold only | Pinfold's themes before its Shop |
| `0030-money-design` | Series | Every cosmetic earnable; prices by country; ads in two places |
| `0031-store-releases-tags-versions-keys` | Series | Changes with the move: tags per game (a new record) |
| `0032-crash-reports-crashlytics` | Series | Crashlytics, one Firebase project per game |
| `0033-analytics-firebase-no-ids` | Series | The same events and no ad IDs in every game |
| `0034-hole-edges-per-level` | Pinfold only | Holes in Dots |
| `0035-one-dot-several-chains` | Pinfold only | A rule of Dots |
| `0036-english-only` | Series | English only, which limits word games to English |
| `0037-play-games-after-launch` | Pinfold only | Replaced by 0047 |
| `0038-chests-offer-usable-boosters` | Series | Chests offer only boosters later levels allow |
| `0039-second-dot-is-extra` | Pinfold only | A rule of Dots |
| `0040-a-used-booster-never-comes-back` | Series | Sixth Stone follows it for charms |
| `0041-ads-consent-no-age-question-no-ad-ids` | Series | Ads and consent |
| `0042-a-bomb-breaks-the-ring-it-hits` | Pinfold only | A rule of Dots |
| `0043-belarus-earns-only` | Series | Where the Shop sells |
| `0044-us-state-laws-age-range-and-ad-opt-out` | Series | Play's age range and the ad opt-out |
| `0045-whose-turn-two-players-no-banner` | Kit | Two players on one phone, for games played by two |
| `0046-world-music-size-budget` | Kit | Music size per world, for games with worlds |
| `0047-no-play-games-or-ranked-friends-play-parked` | Series | No Play Games or ranked games; games with friends, if built, come after the split, on the core |
| `0048-design-canvas-not-figma` | Series | Design frames on Claude design canvases, drawn by a script; no Figma |
| `0049-series-kinds-of-paper-game` | Series | The kinds of paper game the shared core is built for: 1 to 7 in, 8 and 9 out |
| `0050-series-fit-test` | Series | The fit test, its three answers, the CI check for "go by adding", and when the shared parts become fixed |
| `0051-series-one-app-per-game` | Series | One app per game, no collection; a game ships as its own app only with its own campaign, look and store listing |
| `0052-series-studio-school-25` | Series | Every game is released under School 25; where its name and mark show |
| `0053-series-cosmetics-per-game` | Series | Each game invents its own Shop cosmetics; the series shares how they are sold, earned and chosen |
| `0054-series-adopts-pinfolds-decisions` | Series | Adopts the series and kit records above by number; one number line for the series and Pinfold; how records are changed and named |
| `0055-series-the-move-goes-ahead` | Series | The move to a shared core goes ahead after the launch, in the line's order; Pinfold's releases come first |
| `0056-series-task-ids-labels-tags` | Series | Task IDs across games (SS-G-19), scope labels, milestones, release tags, tracker pages and a CLAUDE.md per game |
| `0057-series-test-plan` | Series | The three layers of tests, the shared test kit's checks, every test on every pull request, the time budget, and how the tests' strength is checked |
| `0058-series-licences-and-asset-registers` | Series | A register and a licence folder per owner (the core or a game), service terms kept once in the core, Credits per game from the core's entries and its own, one register check over the whole repository |
| `0059-series-privacy-and-terms-per-game` | Series | A privacy policy and a terms page for each game, their addresses, each game's checks, and one set of AdMob consent messages |
| `0060-series-accounts-and-keys-per-game` | Series | Which accounts, keys and secrets each game has of its own and which it shares: one Play account, AdMob account and service account; per game its Play app, signing keys, Firebase project, Analytics property and AdMob app |
| `0061-poc-go-without-the-test-week` | Pinfold only | Pinfold's POC gate |
| `0062-series-new-games-start-here` | Series | Every new game starts in this repository, in `games/<slug>/`, from its first card, after F-23, and follows `new-game.md`; its first code waits for Sixth Stone's launch |

## Merged since 2026-11-21

Every task merged between this card's first version and commit `4f49af9`, by where its work
lands. The parts are in the tables above.

| Tasks | What they added | Group |
| --- | --- | --- |
| C-02, A-50, C-06 | Shop, Play Billing, restoring purchases, the money setup guide | Core (`shop`, `ShopData`, `ShopScreen`) |
| C-03, D-28, C-07, G-29, G-45 | Rewarded ads and consent, the ad offers, `app-ads.txt`, an ad's booster per retry and no stars from it | Core (`ads`, `AdViews`, `LevelRecord`) |
| A-32, X-18, Q-14, X-17 | Play's age range and the US state laws (decision 0044); Belarus earns only (decision 0043) | Core (`age`, `ShopScreen`) |
| A-44, A-45, A-46, D-39, D-40, D-42 | 1 vs 1 on the map, who plays, whose turn without a banner (decision 0045) | Core (`MapScreen`, `PlayAGame`, `GameBoard`); kit (decision 0045) |
| A-47, D-48 | The board on a screen held sideways | Core (`GameBoard`) |
| A-36, A-38, D-38, D-45 | The level note and teaching its tap | Core (`LevelNote`, `TutorialNote`) |
| A-40, D-37, G-44, A-39, A-41, A-42, D-46 | Teaching rocks and pearls, their lines on the Level card and in How to play, holes in How to play | Pinfold only (`FirstMeetings`, `SpecialPoints`, `RulesScreen`, levels 4-1, 4-2) |
| D-43, V-34, V-35, F-15, V-30 | The map's moving doodles, its calls to the next level, chest and puzzle, the cog for Settings | Core (`DoodleMoves`, `MapCalls`, `MapScreen`, `Doodles`) |
| R-11, R-14, R-15 | The store video, its recorder and the final cut | Kit (`StoreVideoTest`, `store-video.yml`, `docs/store/video/make.py`); the video is Pinfold's |
| A-49, A-51, V-14 | Credits and their check against the libraries, licence copies | Core (`Credits`, the libraries' licence texts, Suno's and OpenAI's terms in `docs/licences`); the fonts, sounds, music and the OFL copy are Pinfold's (decision 0058) |
| Q-12, Q-11, Q-09, Q-13, F-14 | The game log's limit, a damaged settings file, the store build's crash, a library raised, Android 37.1 | Core (`GameStore`, `PreferencesStore`, the build) |
| A-31 | The developer menu only on debug builds | Core (`SettingsScreen`) |
| R-03, Q-10, R-09, R-10, Q-15 | Privacy policy, Data safety, terms, home page, release.md's steps | Core (`site`'s workflow, `docs/release.md`'s steps); the pages, their checks and the Data safety answers are Pinfold's (decision 0059) |
| R-05 | The store listing | Pinfold only (`docs/store`) |
| V-37, V-38 | Livelier world music and its size budget (decision 0046) | Pinfold only (the tracks); kit (`make_music.py`, decision 0046) |
| A-15, D-32, G-43, V-31, V-32 | Holes, rocks and pearls: board, design, starting dots on pearls, the pearl's 2 | Pinfold only (`GameState`, `BoardView`, `SpecialPoints`) |
| V-23, V-24, A-30, D-34, V-29, V-36 | The bosses' faces, the faces' moments, the photo when it doesn't fit, the Kraken's attacking face, the photo rocking | Kit (`Faces`, `OpponentLook`); the pictures are Pinfold's |
| G-38, A-24 | A bomb breaks the ring it hits (decision 0042), its plus hides the dots | Pinfold only (`GameState`, `BoardView`) |
| G-19, G-31, G-33, G-35, G-36, G-37, G-39, G-41 | Rules and computer fixes: diagonal steps, threats, two-dot turns, the bosses, the lake, the win mission's end, the rescue | Pinfold only (`GameState`, `ThreatFinder`, `SearchAi`, `MissionStatus`, levels) |
| A-33, D-35 | The computer's dots left | Core (`GameBoard`'s tally); the count is Dots's |
| A-35, A-43, D-44, G-40 | Star targets, the star counter, spare-dot stars | Core (`Stars`, `LevelOnBoard`); the targets are Pinfold's (`SpareStars`) |
| A-27, A-29, D-33, G-32, G-34, V-15 | Owned boosters shown, five boosters on the card, chests offer usable boosters, a used booster never comes back, drag in a booster preview | Core (`BoosterViews`, `LevelCard`, `Chest`, `Progress`, `LevelRecord`) |
| A-28 | The boss countdown above the board | Kit (`BossCountdown`) |
| A-25, D-16, A-19, D-31 | Stop, Done and the free-game setup; open-ended games; safe dots in frames | Pinfold only (`StopViews`, `PlayAGame`'s Dots settings) |
| A-26, D-30, V-28, D-41, V-33 | Piece styles and ring effects in Settings and in the app; Neon arcade's light version | Kit (`ThemeChoice`, `Cosmetics`, `LookScreens`); the styles are Pinfold's |
| A-48 | Stats' longest streak | Core (`StatsScreen`, `Streak`) |
| A-16, A-37, V-16 | Result survives turning the phone, the game waits under Pause, notes in motion | Core (`ResultNote`, `PauseNote`, `Notes`) |
| A-22 | World 1 becomes Countryside | Pinfold only (World 1's pictures and name) |
| D-49, D-51, D-52, A-52 | How a world is made, telling players about it, a world's title, a test that each world has its music and board touches | Kit (`new-world.md`, `world-news.md`, `MapPage`'s test) |
| Q-16 | Python caches out of the repository | Core (`.gitignore`) |
| X-15, X-16 | English only, leaderboards after launch | Series (decision 0036); Pinfold only (decision 0037, replaced by 0047) |

## Open cards that will add more

The "10 Worlds" and "7 Online" milestones, at `4f49af9`:

| Card | What it will add | Group |
| --- | --- | --- |
| A-53 | A world opens once: after its boss, a replay or an update | Core (`World`, `MapScreen`) |
| X-19 | Titles when new worlds add stars | Core (`Title`); the numbers are Pinfold's |
| D-50 | World 5's research and brief | Pinfold only |
| D-36, A-34 | The update-ready note; Google Play's in-app updates | Core |
| O-01, X-07 | The online service, parked (decision 0047) | Core: one service for every game |
| O-03 | Friends, turn by turn | Core: moves sent as the record's text, views per side for hidden games |
| O-04 | Server move checks | Core: the server runs each game's engine, which is why it stays free of Android code |
| O-05, O-06 | Notifications; safety and privacy online | Core |
