# Screens and flows

This page lists every screen in Pinfold and how a player moves between them. The app's navigation
(A-01) is built from it, the [wireframes](#wireframes) (D-06) draw one frame per screen listed
here, and the prototype (D-10) follows these flows.

Three decisions shape it: no difficulty picker (decision 0003), boosters only in the solo campaign
(decision 0006), and two players on one phone (decision 0014). Games with friends online are
parked, and there are no leaderboards, achievements or ranked games (decision 0047).

## Navigation in short

- **The map is home.** The game opens on the world map, at the world the player is in, with the
  next level low on the screen, near the thumb. There is no tab bar.
- **No Play buttons on the map.** Tapping a level opens its Level card; Start is there.
- **Two notes and small labelled icons on the map** lead to everything else. The notes are pinned
  to the page: Today's puzzle at the top, and 1 vs 1 (games outside the levels, against the
  computer or two players) in the bottom right corner. The icons are How to play, Stats, Shop and
  Settings. If games with friends are built, Online joins them.
- **One main action.** Every card and note has one big button. Anything else is a small icon or
  link. On the board, the only button above it is the pause icon.
- **Over the map or the board, not instead of it.** The Level card, the chest, Today's puzzle,
  1 vs 1, Pause, the level note, the booster preview and Result are laid over the map or the board, so the player
  always sees where they are. Rules, Stats, Shop and Settings are full screens on the same paper.
- **Two taps.** From the map, a player reaches every feature in at most two taps. There are two
  exceptions: Settings details, and a 1 vs 1 game, which takes three because the player picks the
  board before every new game. The full count is under [The two-tap check](#the-two-tap-check).
- **One board, one result.** Every mode uses the same game board and the same Result. Only the
  controls differ: boosters appear only in the campaign.

## Flow diagrams

### The app at launch

```mermaid
flowchart TD
    start(["App start"])
    loading["Loading"]
    title["Title page"]
    map(["World map (home)"])
    card["Level card"]
    boosters["Boosters"]
    daily["Today's puzzle"]
    play["1 vs 1"]
    rules["Rules"]
    settings["Settings"]
    details["Settings details"]
    theme["Theme"]
    pieces["Pieces"]
    rings["Rings"]
    stats["Stats"]
    shop["Shop"]
    preview["Cosmetic preview"]
    board[["Game board"]]

    start --> loading
    loading --> map
    loading -->|"very first start"| title
    title -->|"by itself, or a tap"| board
    map -->|"a level"| card
    map -->|"Today's puzzle"| daily
    map -->|"1 vs 1"| play
    map -->|"How to play"| rules
    map -->|"Settings"| settings
    map -->|"Stats"| stats
    map -->|"Shop"| shop

    card -->|"a booster"| boosters
    card -->|"Start or Resume"| board
    daily -->|"Play or Resume"| board
    play -->|"a card"| board
    rules -->|"Play tutorial"| board
    settings -->|"Replay tutorial"| board
    settings --> details
    settings -->|"Theme, when there is a choice"| theme
    theme -->|"More themes in the Shop"| shop
    settings -->|"Pieces, when there is a choice"| pieces
    settings -->|"Rings, when there is a choice"| rings
    pieces -->|"More piece styles"| shop
    rings -->|"More ring effects"| shop
    shop --> preview
```

### Around the board

```mermaid
flowchart TD
    board[["Game board"]]
    boosterPreview["Booster preview"]
    levelNote["Level note"]
    pause["Pause"]
    result["Result"]
    chest["Chest"]
    rules["Rules"]
    nextCard["Level card of the next level, over the map"]
    daily["Today's puzzle"]
    origin(["The map"])

    board -->|"a booster, campaign only"| boosterPreview
    boosterPreview -->|"Confirm or Cancel"| board
    board -->|"the mission note, campaign and daily"| levelNote
    levelNote -->|"Resume, Back or a tap outside"| board
    board -->|"pause icon or Back"| pause
    pause -->|"Resume or Back"| board
    pause -->|"Restart, after asking"| board
    pause -->|"How to play"| rules
    pause -->|"To the map"| origin
    board -->|"game ends"| result
    daily -->|"View result"| result
    result -->|"Retry or Play again"| board
    result -->|"Next, campaign only"| nextCard
    result -->|"Next, after every 10th level"| chest
    chest -->|"a reward picked"| nextCard
    result -->|"Map or Back"| origin
```

Leaving a game always returns to the map, scrolled to the level the game belonged to. The game is
saved first, so nothing is lost.

### After launch

The weekly challenge (R-08) and, if they are built, games with friends, which are parked
([Online, parked](#online-parked)).

```mermaid
flowchart TD
    map(["World map (home)"])
    daily["Today's puzzle"]
    link(["Invite link"])
    notification(["Turn notification"])
    lobby["Online lobby"]
    invite["Invite"]
    online[["Online game"]]
    result["Result"]
    board[["Game board"]]

    map -->|"Online"| lobby
    lobby -->|"Invite"| invite
    link --> invite
    invite -->|"Accept"| online
    lobby -->|"a game"| online
    notification --> online
    online -->|"menu: Lobby"| lobby
    online -->|"game ends"| result
    result -->|"Rematch"| online
    result -->|"Lobby"| lobby
    daily -->|"Play on the weekly challenge card"| board
```

## Screens

One line per screen. "Built in" names the task that builds it. "Over" means the screen is laid
over the map or the board, which stay visible around it.

### At launch

| Screen | Opens from | What the player sees and does | Built in |
| --- | --- | --- | --- |
| Loading | App start | The app icon on paper, as on Android's own start-up screen, with its red ring drawing itself as the game loads, and a one-line tip. No buttons. Google's consent form, where it is needed, opens over it ([First launch](#first-launch)). Then the map; until Level 1 is finished, Level 1 instead. On the very first start it has no tip, and the title page follows. | A-01, A-06, A-18 |
| Title page | Loading, on the very first start only | The game plays one capture on a page of the notebook, with "Pinfold" big under it and "Ring their dots before they ring yours." Then Level 1, by itself or at a tap ([first-start.md](first-start.md)). | A-67 |
| World map (home) | Loading; Back from Rules, Stats, Shop or Settings; leaving a game | One scrolling map with a section per world. Finished levels with their stars, the next level circled and marked "next", boss levels as fortresses, a chest every 10 levels, locked worlds with the stars they need. No Play buttons: a level opens its Level card. Today's puzzle as a note pinned to the top of the page; 1 vs 1 as a note pinned to the bottom right corner, "the computer or a friend, no levels, any board" ([game-screens.md, "1 vs 1"](game-screens.md#1-vs-1-games-outside-the-levels)); small labelled icons in the margin for Shop, Stats and How to play; Settings at the top; the player's title and stars. | A-01, A-02, A-04, A-44 |
| Level card | A level on the map, Next on Result | Over the map: the mission in one line, a small picture of the board, the computer's face for its strength, its head start and, where it has more dots than the player, how many ("has 28 dots"), allowed boosters with how many are left for the level (a level's own booster, once used, is gone for good, decision 0040; a kind used up shows ×0 in grey; three or more share one row under the picture, like the tool bar) and star targets, which name the dots or moves to use ("Using 3 dots or fewer"; [game-screens.md, "Star targets"](game-screens.md#star-targets)). A rescue adds how a dot is saved, under its mission. A boss level adds the boss's name, face and rule. One button: Start, or Resume when the level's game is saved. Tapping a booster opens Boosters. | A-03 |
| Lock note | A locked level, a locked world's banner or a chest still ahead, on the map | Over the map, a taped note: what is locked, what opens it, and one button, Go to level 1-7, to the level that leads there, which opens its Level card. A tap around it, or Back, closes it ([game-screens.md, "Lock notes"](game-screens.md#lock-notes)). | A-62 |
| Boosters | A booster on the Level card | Wall, Hint, Bomb, Double dot and Undo: how many the player has for this level (the level's own left after earlier attempts, plus their own), what each does, how to earn more. A kind the player owns but this level doesn't allow shows, in pencil, "You have 2. Levels allow it from 3-1." in place of ×0. Close returns to where it opened. | A-05, A-27 |
| Chest | Next on the Result of every 10th level | Over the map: one or two rewards. Pick one of two; one reward shows alone with **Keep it**. A reward the very next level can't use says "from level 2-1" under it, in pencil. When both of two are boosters, an ad offer can keep both ([`money.md`](money.md)). | A-04, C-03, G-32, A-27 |
| Game board | Start, Play, Resume, Retry, Play again | The opponent above the board, with a tally and, against the computer, a face; the player below it, with a tally and the tool bar. Whose turn, each side's dots left (the computer's at the right end of its line, straight above the player's; [game-screens.md, "The computer's dots left"](game-screens.md#the-computers-dots-left)), the last move (A-14), the mission note (with a star counter where the stars count dots or moves: the stars still in reach and a small dot for each one still allowed; an (i) in its first row, and a tap opens the level note), special points and any boss countdown. In the campaign, the boosters sit in the tool bar, Undo among them (decision 0023), with what is left for the level: Retry and Restart do not bring back one used (decision 0040). In free play, the tool bar holds an Undo button with no count; two players and the daily puzzle have no undo. An open-ended game adds Stop, and after a stop the side that collects gets Done (see [Free play and two players](#free-play-and-two-players)). When the player runs out of dots and the computer still has two or more to place, the tool bar slides away and an "Out of dots!" note takes its place until the game ends. A pause icon opens Pause. | A-03, A-05, A-13, A-14, A-28 |
| Booster preview | A booster on a campaign board | Over the board: one line on what the booster does, the points it can act on, and its effect at the chosen point. Confirm or Cancel. One booster per turn. Undo has no point: its preview shows the turn it takes back, pale in dashed rings, and does not count as the turn's booster. | A-05 |
| Level note | A tap on the mission note, campaign and daily puzzle | Over the board, anchored at the bottom: the level's rules as the Level card gives them, in its order: the level's name, a boss's rule, the mission and how a rescue is won, a line for each kind of special point on the board (holes, rocks, pearls), the star targets. No board picture, computer or boosters: the board shows them. One button: Resume. Back or a tap around it also closes it. The game waits while it is open. See [game-screens.md, "The level note"](game-screens.md#the-level-note). | A-36 |
| Pause | Pause icon or Back on the board | Over the board: Resume, Restart (asks first, where the mode allows it) and To the map. Small icons for sound on or off and How to play. | A-01 |
| Result | The end of a game, View result on Today's puzzle | Over the final board: the captured areas light up and the score counts up, then a note with the outcome, score, stars, below three stars the next star's target in the Level card's words, and anything newly unlocked. Campaign win: Next, with a small Retry. Campaign failure: Retry, with a small Map, and from World 2 an ad offer of one booster for the retry ([`money.md`](money.md)). Daily: Share, or Retry after a failed attempt, with a small Map. Free play and two players: Play again, with a small Map. | A-03, A-07, A-08, C-03 |
| Tutorial | Levels 1 to 3 of World 1, Play tutorial on Rules, Replay tutorial in Settings | The game board with a few dots placed and one sentence at a time: placing, linking, capturing. Threat highlights are on. Hints can be skipped. A replay is practice and does not change campaign progress. From 1-4, until the player first opens the level note, one more step on a level's first turn: "Tap the mission note to see the rules again.", with the hand on the mission note ([game-screens.md, "The step that teaches the tap"](game-screens.md#the-step-that-teaches-the-tap)). | A-06, A-38 |
| Today's puzzle | The puzzle's note on the map | Over the map: the date, the mission, the streak, whether a freeze is left this week, and the time to the next puzzle. Play, Resume or View result. | A-07 |
| 1 vs 1 | The 1 vs 1 note on the map | Over the map, under the title 1 vs 1, in two steps. First two big cards, Against the computer (free play) and Two players (two people on one phone), each with the board and length it starts with, or "resume your game". A card opens its mode's step: its setup, board size and game length, with Start; or, when a game of that mode is saved, the game with Resume and a small New game. Each mode remembers its own setup ([game-screens.md, "1 vs 1: who plays, then the board"](game-screens.md#1-vs-1-who-plays-then-the-board)). The computer plays at the strength reached in the campaign; two players use the pure rules. | A-08, A-44, A-45 |
| Rules | How to play on the map or in Pause | Placing, capturing, empty rings, the border, how a game ends, rocks and pearls, and holes, with small board pictures. Play tutorial. | A-06 |
| Stats | Stats on the map | Games played and won, captures, best capture, longest streak, stars per world, the player's title. The title card says YOUR TITLE, the title, a bar, and under it the stars still missing for the next one, "10 more stars to Apprentice"; at Grandmaster, "The highest title". TalkBack reads it all as one sentence, "Your title: Novice. Stars: 0. Apprentice at 10." | A-11, A-63 |
| Shop | Shop on the map | Themes, piece styles and ring effects, each on a small board, with its price, or how to earn it where Google Play can't sell; owned items marked. Restore purchases. The catalogue and prices are in [`money.md`](money.md). | C-02 |
| Cosmetic preview | An item in Shop | The item on a sample board, its price and how to earn it, and whether it is owned or in use. Buy or Use. Where Google Play can't sell, only how to earn it. | C-02 |
| Settings | Settings on the map | The controls listed under [Settings](#settings). | A-09 |
| Settings details | A row in Settings | Privacy (the policy, ad choices and the Show ad offers switch), credits and licences. The licences end with every open-source notice the store build carries, one row each, opening its text in place (canvas frames `licences-notice*`). | A-09, C-03, A-61 |
| Theme | Theme in Settings, shown only when more than one theme can be chosen | One card per theme the player can choose, each on a small sample board drawn by that theme. The theme in use is ticked; tapping another puts it in use at once. See [Choosing a theme](#choosing-a-theme). | A-23 |
| Pieces | Pieces in Settings, shown only when a piece style other than Standard can be chosen | One card per piece style the player can choose, Standard first, each on the Shop's small board drawn in the theme in use. The one in use is ticked; tapping another puts it in use at once. See [Choosing pieces and rings](#choosing-pieces-and-rings). | A-26 |
| Rings | Rings in Settings, shown only when a ring effect other than Standard can be chosen | The same page for ring effects. | A-26 |
| Developer menu | Seven taps on the version line at the bottom of Settings, on debug builds only | The POC's difficulty picker and test-only settings. Not for players, so it is left out of the two-tap check. | A-01 |
| Android screens | An action in the game | Not drawn by us: the share screen, the feedback email, the review prompt (A-12), Google Play purchase, a rewarded ad, the ad consent form, and an update's question, install page and full-screen "update required" page (A-34). Closing one returns to the screen that opened it. | A-07, A-12, C-02, C-03, A-34 |

### After launch

The update note comes with the first update (v1.1.0). The online screens are parked with games with
friends ([Online, parked](#online-parked)).

| Screen | Opens from | What the player sees and does | Built in |
| --- | --- | --- | --- |
| Google Play's update question | The map at rest, once Google Play has a newer version | Not drawn by us: Google Play's dialog asks the player to accept the update, and the new version then downloads in the background. The game only chooses when: as for the update note, never during a game, over a card or note, or after Next. Declined, it is not asked again for that version ([game-screens.md, "The update note"](game-screens.md#the-update-note)). | A-34 |
| Update note | The map at rest, once a new version has downloaded | Pinned on the map, not over it: the map is not dimmed and stays in use. Under Today's puzzle; on a phone under 700 dp tall, over it. "A new version is ready" and "Pinfold closes for a moment and opens again. Your games are kept." One button, Restart: Google Play's page installs the new version, and the game opens again at the map. A small Later puts the note away until a newer version. Never during a game, over a card or note, or after Next ([game-screens.md, "The update note"](game-screens.md#the-update-note)). | A-34 |
| Online lobby | Online on the map | Games grouped as Your turn, Waiting and Finished. Invite a friend or open a game. | O-03 |
| Invite | Invite in the lobby, an invite link | Share an invite link, or see who invited you and accept. An expired or broken link offers the lobby. | O-03 |
| Online game | A game in the lobby, a turn notification | The game board with the pure rules and no boosters. Shows waiting and reconnecting. The menu offers Lobby, Resign, Report and Block. It does not pause the game. | O-03, O-06 |
| Weekly challenge | A card on Today's puzzle | The card shows the rule, the end date and the cosmetic reward. Tap it for details, or Play on the card to start. | R-08 |

## Settings

Settings is one scrolling screen. Changes take effect at once and survive a restart. Back returns
to the map.

- **Sound and vibration:** music volume, sound-effects volume, vibration on or off.
- **Board:** theme (only when more than one can be chosen; see
  [Choosing a theme](#choosing-a-theme)), pieces and rings (each only when more than Standard
  can be chosen; see [Choosing pieces and rings](#choosing-pieces-and-rings)), high-contrast pieces, threat highlights, links between
  dots (off by default; the [theme page](theme-notebook.md#the-board) says where links show
  anyway), placing a dot (drag, the default, or two taps; decisions 0024 and 0026).
- **Help and app:** Replay tutorial, Send feedback (an email, A-12), Privacy (the policy, ad
  choices and Show ad offers, C-03), Credits and licences. The game is in English only (decision
  0036), so there is no Language row.
- **With games with friends, if they are built** ([Online, parked](#online-parked)): notifications
  (O-05), delete my online data (O-06).

## Choosing a theme

A theme sets how the board is drawn and how it sounds (decision 0028). Notebook is the default.
A release build offers the themes the player owns, bought or earned; a debug build offers every
one (decision 0029).

- **Where.** Settings has a **Theme** row at the top of Board, with the theme in use on its right.
  It opens the Theme page. The row shows only when more than one theme can be chosen: always on a
  debug build, and on a release build once the player owns a second theme. Until then a player
  meets Star chart and Neon arcade only in the Shop.
- **The Theme page** is a full screen on Notebook paper, like Settings. The map, Settings and the
  Shop are drawn the Notebook way in every theme (decision 0028). It shows one card per theme the
  player can choose, in the order Notebook, Star chart, Neon arcade. Each card has a small sample
  board, the theme's name and one line about it. The sample is drawn by the theme itself, not a
  picture, in the light or dark version the phone picks. It is the same small position in every
  theme: a capture by the red side around one blue piece, and a few loose pieces of each side.
- **Picking.** Tapping a card puts that theme in use at once, with no confirm button, like every
  other setting. The tick and "In use" move to that card, and the card plays the theme's first
  placing sound (`sfx_place_1`, or `sfx_star_chart_place_1` and `sfx_neon_arcade_place_1`) at the
  sound-effects volume. Tapping the theme in use does nothing. Back returns to Settings. Every
  board from then on, a resumed game included, is drawn in the new theme.
- **A theme the player can't choose is not on the page.** It is not shown locked or greyed out.
  If the player lacks a theme, the page ends with a link, **More themes in the Shop**, which opens
  the Shop at its Themes.
- **One choice, two ways to make it.** The game keeps one saved value: the theme in use. The
  Theme page and the Shop's Cosmetic preview (its Use it button, and In use) both read and set
  it, so they always agree. If the theme in use can no longer be chosen, the game goes back to
  Notebook without a message. That happens after a refund, or when a backup made on a debug build
  is restored on a release build.
- **Debug builds** show a dashed note at the top of the Theme page, so a tester knows players see
  only the themes they own.

The words:

| Where | Text |
| --- | --- |
| Settings row | **Theme**, with the theme in use on the right: Notebook, Star chart or Neon arcade |
| Page title | **Theme** |
| Notebook card | **Notebook**. Red and blue ink on squared paper. |
| Star chart card | **Star chart**. Gold stars and ice-blue comets on a chart of the sky. |
| Neon arcade card | **Neon arcade**. Magenta and cyan pieces, with rings of neon light. |
| The card in use | A tick and **In use** |
| Under the cards | Light or dark follows your phone's dark theme. |
| Link, when the player lacks a theme | **More themes in the Shop** |
| Note on debug builds | Debug build: every theme is here. Players see only the ones they own. |

For TalkBack the cards are one group of choices named Theme. Each card is read as its name and
its line, then selected or not selected; the sample board is not read.

## Choosing pieces and rings

A piece style and a ring effect are chosen apart from the theme and from each other
([`cosmetics.md`](cosmetics.md), Rules). Each has a default, **Standard**: the theme's own pieces
or ring, so Standard changes with the theme.

- **Where.** Settings has a **Pieces** row and a **Rings** row below Theme, in that order, each
  with the item in use on its right. Each row opens its page, and each shows only when the player
  can choose more than Standard: always on a debug build, and on a release build once the player
  owns a piece style (or a ring effect) ([`money.md`](money.md), Owning an item).
- **The Pieces page and the Rings page** are built like the Theme page: a full screen on
  Notebook paper, one card per item the player can choose, Standard first, then the others in the
  Shop's order (Hearts and clubs, Flame and frost; Lasso, Rubber stamp). Each card has the Shop's
  small board ([`cosmetics.md`](cosmetics.md), The Shop's small board), the item's name and one
  line about it. The board is drawn by the theme in use, in the light or dark version the phone
  picks, with only the item changed: a piece style's card has the theme's own ring, and a ring
  effect's card the theme's own pieces, as the Shop's tiles do. The board is still: a ring
  effect's card shows the finished ring, without the capture's motion.
- **Picking.** Tapping a card puts that item in use at once, with no confirm button. The tick and
  "In use" move to that card. A Pieces card plays the theme's first placing sound (`sfx_place_1`,
  or `sfx_star_chart_place_1` and `sfx_neon_arcade_place_1`); a Rings card plays the theme's ring
  closing sound (`sfx_ring_close`, or `sfx_star_chart_ring_close` and
  `sfx_neon_arcade_ring_close`). Both play at the sound-effects volume. Tapping the item in use
  does nothing. Back returns to Settings. Every board from then on, a resumed game included, uses
  the new item.
- **An item the player can't choose is not on the page,** not even locked or greyed out. If the
  player lacks one, the page ends with a link to the Shop, open at that kind: **More piece styles
  in the Shop** or **More ring effects in the Shop**. A debug build lists every item and has no
  link.
- **One choice, two ways to make it.** The game keeps one saved value for each kind: the piece
  style in use and the ring effect in use. The page and the Shop's Cosmetic preview (its Use it
  button, and In use) both read and set it, so they always agree. Changing the theme keeps both.
  If the item in use can no longer be chosen, after a refund or a debug backup restored on a
  release build, the game goes back to Standard without a message, as it does for a theme.
- **Debug builds** show a dashed note at the top of each page, as on the Theme page.

The words:

| Where | Text |
| --- | --- |
| Settings rows | **Pieces**, with the piece style in use on the right: Standard, Hearts and clubs or Flame and frost. **Rings**, with the ring effect in use: Standard, Lasso or Rubber stamp |
| Page titles | **Pieces**, **Rings** |
| Standard card, Pieces | **Standard**. Your theme's own pieces. |
| Hearts and clubs card | **Hearts and clubs**. Hearts for one side, clubs for the other. |
| Flame and frost card | **Flame and frost**. Flames for one side, snowflakes for the other. |
| Standard card, Rings | **Standard**. Your theme's own ring. |
| Lasso card | **Lasso**. A rope thrown round the area and pulled tight. |
| Rubber stamp card | **Rubber stamp**. A double line, and the area stamped down at once. |
| The card in use | A tick and **In use** |
| Under the cards | Shown in your theme. Light or dark follows your phone's dark theme. |
| Link, when the player lacks an item | **More piece styles in the Shop**, **More ring effects in the Shop** |
| Note on debug builds | Debug build: every piece style is here. Players see only the ones they own. (On Rings: every ring effect.) |

The card lines name no colours, because the sides' colours change with the theme. For TalkBack
each page's cards are one group of choices, named Pieces or Rings. Each card is read as its name
and its line, then selected or not selected; the small board is not read. The Settings rows are
read as their name and the item in use, for example "Pieces, Hearts and clubs".

## The two-tap check

Taps are counted from the map to the first screen where the feature can be used. For a mode that
plays, the count runs to a board with the default choices. Scrolling is not a tap. Confirmations
(replacing a saved game, signing in, buying, ad consent) are not counted. Settings details and
the developer menu are left out.

| Destination | From the map | Taps |
| --- | --- | --- |
| World map, and the stars a locked world needs | (home) | 0 |
| A Level card, or why a level is locked | The level | 1 |
| The board of any unlocked level, the next one included | The level → Start | 2 |
| The saved campaign game | The level → Resume | 2 |
| Boosters | A level → a booster | 2 |
| Daily puzzle and streak | Today's puzzle | 1 |
| The daily board or today's result | Today's puzzle → Play, Resume or View result | 2 |
| A free play board, new or saved | 1 vs 1 → Against the computer → Start or Resume | 3 |
| A two-player board, new or saved | 1 vs 1 → Two players → Start or Resume | 3 |
| Rules | How to play | 1 |
| Tutorial | How to play → Play tutorial | 2 |
| Stats | Stats | 1 |
| Shop and an item's preview | Shop → the item | 2 |
| Settings | Settings | 1 |
| Theme (when there is a choice) | Settings → Theme | 2 |
| Pieces or Rings (when there is a choice) | Settings → Pieces or Rings | 2 |
| Online lobby, a game or an invite (parked) | Online → the game or Invite | 2 |
| Weekly challenge (after launch) | Today's puzzle → Play on the challenge card | 2 |

## First launch

The first tap the game asks a new player for is a move on the board.

1. The loading screen, the title page, then Level 1: no map and no Level card. No sign-in is needed
   for anything offline. Players in the EU, the EEA and the UK first answer Google's consent form,
   always over the loading screen, never over the map or a game:
   - The loading screen waits, looking the same, until the form is answered, Google says none is
     needed, or Google can't be reached. A player under 13 gets no ads, so no form.
   - It waits at most 5 seconds from the moment it opens. A form that is already open has no limit.
   - If the 5 seconds pass, the game opens and no form comes in that start. The next start asks
     again. Until there is an answer, the game asks for no ads and Analytics collects nothing.
   - A returning player whose answer stands, or who needs no form, doesn't wait.
   - When Android has ended the game in the background, the player comes back to the screen they
     left, with no loading screen. No form comes there; the next start asks.
2. The title page shows once in the game's life, for 3.8 s: one capture plays, the same one Level 1
   asks for next, over the name and the goal in one line. It asks for nothing; a tap skips it and is
   not a move. It starts once the loading screen may leave, so the consent form is never over it.
   [`first-start.md`](first-start.md) says why and gives every case.
3. Level 1 starts with guided steps (A-06). Levels 1 to 3 teach placing, linking and capturing,
   one step at a time, with threat highlights on. Level 1 teaches placing a dot by drag and says
   that two taps can be chosen in Settings (decision 0026).
4. Result shows the stars over the final board. Next opens the map for the first time: the stars
   fly to Level 1, and the Level card of Level 2 opens. Retry plays Level 1 again.
5. Until Level 1 is finished, the app opens straight into it, where the player left off. To the
   map in Pause shows the map early; Level 1 is circled there.
6. Level 4, the first after the tutorial, adds one more step on its first turn: the hand points at
   the mission note, and the player taps it to see the level's rules again in the level note.
   Resume ends the step. A player who places a dot instead sees the step again on the next
   level's first turn, until they open the note once; Skip hides it, as it hides the tutorial's
   steps.

## Returning player

- **A campaign game is saved.** The map opens at that level. Its card says Resume, which brings back
  the board, the turn, the dots left, the boosters and the tutorial step.
- **No campaign game is saved.** The map opens at the next unlocked level. After the last
  level that exists, the end of the path says that more worlds are coming.
- **An update has added a world.** For a player who passed the last boss, the first map after the
  update shows it once: an open world's page turns in with its title and sound, and its first
  level is circled; a world that still needs stars gets "new!" beside its name. A player mid-world
  meets it later, after its boss. There is no phone notification
  ([world-news.md](world-news.md)).
- **A new version is on Google Play.** When the map is at rest, Google Play's own dialog asks the
  player to accept the update; declined, it is not asked again for that version. Accepted, the new
  version downloads in the background, and the update
  note waits for the map to be at rest: as the game opens, after a game, or when a card closes
  without a game, never after Next. Restart installs it, and the game opens again at the map with
  every saved game. Later puts the note away until a newer version. A note left unanswered when a
  game starts comes back the next time the game opens ([game-screens.md, "The update
  note"](game-screens.md#the-update-note)).
- **Saved games.** Each mode keeps one unfinished game: the campaign, the daily puzzle, free play
  and two players. Starting a different game in the same mode asks before replacing the saved
  one. A saved game in one mode never blocks the others.

## Campaign

- **Win.** Stars and unlocks are saved before Result opens. Result shows the new stars, a newly
  unlocked world and any reward over the final board. A cosmetic that the new stars earn shows
  as a line under the stars, with no button; it waits in the Shop, marked New until its preview
  is opened. Until the player next opens the Shop, a small red dot sits on the map's Shop icon.
  Only an earned item puts it there, never something for sale. Next is the main button, with a small Retry
  beside it. Next returns to the map, where the stars fly to the level; when a world opens, its
  page turns, its title is written over it, and the path goes on to its first level, whose card
  comes up. A replay that earns a world's missing stars opens it the same way, at the new world
  ([world-news.md](world-news.md)).
- **Fail or draw.** Result says how close it was. Retry is the main button, with a small Map.
  After the third failure on the same level, Result offers a hint or a booster (A-03). From
  World 2, a rewarded ad offer of one booster for the retry sits below Retry
  ([`money.md`](money.md)).
- **Starting a level.** Every level starts from its Level card. The board then shows the mission,
  and any boss rule, big for a moment before it shrinks into the corner note. No tap is needed.
  A tap on the corner note brings the level's rules back, in the level note. Until the player has
  done that once, a step on the level's first turn points at the note (from 1-4), or, for a player
  who skipped the guided steps, the opening's last line says so.
- **Rocks and pearls.** World 4's first level, 4-1, starts with a step that says what a rock
  does, and its second, 4-2, with one that says what a pearl does, each on the first turn until
  the level is passed ([rocks-and-pearls.md](rocks-and-pearls.md#first-meeting-one-step-on-4-1-and-on-4-2)).
- **Boss levels.** The boss rule shows on the Level card and on the board before the first move.
  The boss's face sits above the board, with a countdown to its special turn (G-05).
- **Chests.** After every 10th level, Next opens a chest over the map. It holds one or two
  rewards, each a kind that a level before the next chest allows (decision 0038). The player picks
  one of two, or keeps the only one with **Keep it** (A-04, G-32). A reward that waits for a later
  level says from which one, and Boosters keeps showing it until then (A-27).

## Back and interruptions

- Back closes an open card, chest, lock note, preview or Android screen first.
- On the board, Back opens Pause. Back in Pause resumes the game. Back in the level note closes it,
  and the game goes on.
- To the map in Pause, and Map or Back on Result, return to the map (see
  [Around the board](#around-the-board)).
- Back on Rules, Stats, Shop or Settings returns to the map (Rules opened from Pause returns to
  Pause). Back on the map leaves the app, even with the update note on it: the note is pinned to the
  map, not laid over it, and comes back the next time the game opens.
- Confirmed moves, stars, unlocks and rewards are saved the moment they happen (Q-07). After a
  short interruption the same screen comes back. After the app is closed, it opens with the loading
  screen, then the map at the saved level.
- Restart always asks before it replaces a board.

## Daily puzzle

- Today's puzzle opens the puzzle's note over the map, with Play or Resume. A failed attempt
  offers Retry on Result. After a solve, the button becomes View result.
- The streak allows one free freeze a week (A-07). Share sends the puzzle number and a summary
  without spoilers through Android's share screen.
- The puzzles ship with the app, so the daily puzzle works offline (G-12).
- An attempt belongs to its date. If midnight passes during an attempt, it finishes as that day's
  puzzle, and Today's puzzle then shows the new one.

## Free play and two players

- The 1 vs 1 note on the map opens one note in two steps: who plays, then the board. First two
  cards, each with the board and length its game starts with ("15 × 15 · Short"), or "resume your
  game". A card opens the second step, that mode's own setup and one Start.
- Two players on one phone or tablet shows whose turn it is with both names in their inks and the
  piece shape (D-04), and a pen loop round the piece and name of the side to move. Nothing is laid
  over the board at a change of turn, and there is no photo above it: the photo is for the
  computer's face. The board and both lines sit in the middle of the screen; held sideways, Blue's
  line sits left of the board and Red's right of it. TalkBack says "Blue's turn" once ([game-screens.md, "Whose
  turn between two players"](game-screens.md#whose-turn-between-two-players)).
- Play again keeps the same setup.
- A game has a dot budget by default (Game length Short or Long). Game length also offers an
  open-ended game, as on paper: a player stops and the opponent ends it with done (decision 0025).
- **The setup.** The second step, under the mode's badge, name and one line: Board (12, 15 or 20
  points across) and Game length (Short, Long or Open-ended), each a row of three choices, one line
  on the length chosen, and Start in the mode's ink. Each mode remembers its own choices; both
  start at 15 × 15 and Short. Back, or the Back icon, returns to the cards. Close leaves the note;
  the next time it opens on the cards.
- **A saved game.** When a game of the mode is saved, the second step shows it on a small board,
  with its board, length, dots left and score: Resume is the big button, New game the small one
  beside it. New game opens the setup, with "Your saved game ends when this one starts." above
  Start; that line is the question before the saved game is replaced. Back returns to the saved
  game.
- **Stop.** In an open-ended game the tool bar holds Stop (and Undo in free play). Stop opens a
  note over the tool bar, as a booster preview does: "Stop? The computer takes what is left." (or
  "Blue takes what is left."), with the player's dots not joined to the edge circled on the board
  and counted. Cancel, or Stop here. Stop can't be used while the other side collects.
- **Collecting and Done.** After a stop, a "stopped" chip stays beside the stopper's name and
  their open dots stay circled. The side that collects places dots without passing the turn. In
  place of the tool bar it sees "Capture what is left, then tap Done." and Done, the one big
  button (with Undo in free play). Done ends the game, and Result follows. Between two people,
  the loop goes round the collector, and TalkBack says "Blue collects" (or "Red collects").
- **The computer stopping.** The computer stops once it can't lose. Its face turns smug and its
  speech bubble says "I'll stop here." On a small phone, where the bubble has no room, the chip
  and the line by Done say it. When the player stops, the line "The computer captures what is left." takes the
  tool bar's place, and the computer collects on its own, one dot at a time as in its turns, and
  ends the game itself.
- The frames are on the canvas: [the note](canvas/README.md#1-vs-1-who-plays-then-the-board),
  [the game](canvas/README.md#free-play-and-two-players) and
  [whose turn](canvas/README.md#whose-turn-between-two-players).

## Shop and rewarded ads

What is sold, the prices, how each item is earned and where ads appear are in
[`money.md`](money.md) (decision 0030).

- The Shop is separate from play. Each tile and preview shows the price in local currency and
  the stars that earn the item, with the player's own count. An owned item says Owned, Earned or
  In use instead. Where Google Play can't sell, the Shop has no prices, no Buy and no Restore
  purchases: one line says every item is earned with stars from the campaign. Owned items can be
  put to use offline.
- A purchase returns to the same preview and shows whether it is owned, pending, cancelled or
  failed. A failure offers Retry. If a purchase is refunded, the item goes back to the default,
  unless the player has also earned it.
- Restore purchases is a link under the Shop's tiles. While Google Play answers, it reads
  "Checking…" and can't be tapped again. Then a line under it says what came of it, on a slip of
  paper like the earn-only line, read by TalkBack and gone after 6 seconds:
  - Google Play lists purchases: "Restored: Star chart, Neon arcade" (every item bought on the
    Google account, in the Shop's order), and their tiles say Owned;
  - it lists none: "No purchases to restore on this Google account";
  - it can't be reached, or doesn't answer within 15 seconds: "Couldn’t reach Google Play. Try
    again when you’re online."
- Rewarded ads appear only on the Result of a failed campaign level and on a chest of two
  boosters, at most 3 a day, never in World 1 and never during a game. Show ad offers in Settings,
  Privacy, hides them all.
- A rewarded ad names its reward before the player chooses to watch. Declining, or an ad that
  fails, never blocks play; an offer whose ad isn't ready is not shown. The reward is given once,
  after the ad completes. Every ad reward can also be earned by playing (decision 0004). A booster
  from an ad is for the retry only and does not join the player's own boosters.
- After a finished ad, the offer is replaced by its reward: "One Wall ready for your retry" on
  Result, or both choices marked Kept on the chest, which then opens the next level's card as
  after a pick. An ad closed early leaves the offer where it was.

The words (the booster, the prices and the star counts are examples):

| Where | Text |
| --- | --- |
| Result of a failed level, below Retry | Watch an ad for one Wall on your retry |
| The same, after the ad | One Wall ready for your retry |
| Result, third failure (A-03) | Retry with a free Hint, above the ad offer |
| Chest of two boosters, below the choices | Watch an ad to keep both |
| The chest after the ad | **Both are yours!** Opening the next level… Each choice marked ✓ Kept |
| Result, a cosmetic earned | **New theme: Star chart**. Earned with 150 stars. It waits for you in the Shop. |
| The map's Shop icon, after an item is earned | A red dot, read by TalkBack as "Shop, something new". It clears when the Shop opens. |
| Shop tile, for sale | $2.99, then a bar and "Or earn: 112 / 150 ★" |
| Shop tile, owned | **In use**, **Owned**, or **Earned** with a New mark until the preview is opened |
| Shop tile, earn only | A bar and "Earn: 112 / 150 ★" |
| Shop, earn only, under the tabs | Every item here is earned with stars from the campaign. |
| Cosmetic preview, for sale | Or earn it with 150 stars. You have 112. **Buy for $2.99** |
| Cosmetic preview, earned | Earned with 150 stars, New. **Use it** |
| Cosmetic preview, earn only | Earn it with 150 stars from the campaign. You have 112: 38 to go. No button. |
| Cosmetic preview, payment pending | Chip **Payment pending**. Google Play is waiting for the payment. The item is yours once it goes through. No button. |
| Cosmetic preview, purchase cancelled | Purchase cancelled. **Buy for $2.99** |
| Cosmetic preview, purchase failed | The purchase didn’t go through. **Retry** |
| Settings details, Privacy | **Show ad offers**, a switch, on. A booster for a short ad, after a lost level or at a chest. Never during a game. |

## Online, parked

- Games with friends are parked (decision 0047). They are decided after the series' split (Q-19),
  with R-08's monthly numbers, and if built, they are built on the series' shared core. The rest of
  this section, and the online screens above, are the design kept for when they are built.
- There is no Google Play Games (no leaderboards, achievements or Play Games backup) and there are
  no ranked games (decision 0047).
- Online joins the icons on the map. Online games use the pure rules, without boosters
  (decision 0006).
- An invite link opens Invite. A turn notification opens that game. If sign-in is needed, the
  invite or game continues after it.
- Android's notification permission is asked when the first online game starts (O-05). The lobby
  works with notifications off.
- If the connection drops, the board keeps the last confirmed position and catches up when the
  connection returns.
- A finished game offers Rematch and Lobby.

## Wireframes

The wireframes (D-06) sketch every screen above, and every moment of a level, in the Notebook theme:
[Pinfold wireframes](https://claude.ai/artifact/NpxuGodPYwFGjgB6kpipR4), a Claude design canvas.
They are drawn from the [game-screen brief](game-screens.md). Each frame carries the name of its
screen in the tables above; the game board has one frame per moment. The canvas opens only for
people the owner has shared it with.

- **Five rows.** Loading, the map and the way into a level; the play, one level moment by moment;
  around the game; after launch; ad offers and earning, one frame per state, with its own
  small-phone row.
- **Two phone sizes.** Every frame is 360 x 800 dp. Under each of the first three rows, the same
  screens on a small phone, 320 x 568 dp.
- **Sketches, not art.** Paper, red and blue ink, hand-drawn icons and Caveat headings. Faces, the
  map's landscape and world pictures are doodles that mark where art goes.
- **States.** Some frames show more than one state, picked in the frame's Tweaks: the map (home,
  a world opens, a dot on Shop), Today's puzzle (play, resume, solved, weekly challenge), Play a game (a saved
  game), the game board (every moment), Result: win (a cosmetic earned), Result: loss (the ad
  offer, with the third-try hint, after the ad, or none), Chest (the ad offer, after the ad, a
  booster and a cosmetic, or one reward), Shop (for sale, a theme earned, earn only), Cosmetic preview (Star
  chart or Neon arcade; for sale, owned, in use, earned or earn only), Settings (with or without the Theme, Pieces and Rings rows; scrolled to the top or the end),
  Settings details, Theme (a debug build or after the Shop opens, and the theme in use), Pieces
  and Rings (a debug build or after the Shop opens, the theme in use, and the item in use), Invite
  and Ranked.
- **Screens Google draws.** The Android screens are drawn by Google, so they have no frames.
- **The title on Stats.** The Stats frame has "Strategist next" beside the bar. The app has "24 more
  stars to Strategist" under it (the Stats row above).
- **Frames the app leaves out.** The Stats frame shows Leaderboards and Achievements, with the
  sign-in question over Stats; the Settings and Settings details frames show a Play Games backup
  row; the after-launch row has Ranked. Decision 0047 dropped all of them, so the app does not
  build them.

The frames follow these layout rules:

- **One main action.** Every card and note has one big button, 56 dp tall; anything else is a
  small icon or link. The map has no Play buttons, and the board has only a pause icon above it.
- **Touch targets** are at least 48 x 48 dp.
- **Thumb reach.** Main actions sit in the lower two thirds of the screen. Only things to read, the
  pause icon and close sit in the top third; Android's Back gesture does the same job as those two.
- **The board** takes the largest whole-dp spacing that fits 15 points across the width and in the
  height left between the top row and the player's line and tool bar: 24 dp on 360 x 800 (a 360 dp
  board, edge to edge) and 21 dp on 320 x 568 (315 dp). The player's line and tool bar sit under
  the board, near the thumb. Spare height goes above the board, to the opponent's face and name.
  Opening a booster preview does not move the board.
- **Held sideways.** On a tablet or a phone held sideways the parts above and below the board move
  into the paper beside it: the opponent's photo, counter and line at the left, the mission note,
  the player's line and the boosters at the right, both lines level with the board's middle row. The
  board then takes the full height, at least 240 dp of paper on each side: 50 dp spacing for
  15 points on a 1280 x 800 tablet, 21 dp on an 800 x 360 phone. Where that would make the board
  more than 2 dp smaller than the upright layout, the upright layout stays, kept to the board's
  width. See [game-screens.md, "A screen held sideways"](game-screens.md#a-screen-held-sideways).
- **Bars.** 24 dp at the top for the status bar and at least 12 dp at the bottom for the gesture
  bar. With three-button navigation the bottom bar is 48 dp, and the board takes the next smaller
  spacing.
- **Notes over the map or the board.** The Level card, the chest, Today's puzzle, 1 vs 1,
  Pause, the level note and Result are notes laid over what the player was looking at, with their main button at
  the bottom.

## How to check the flows

On the prototype (D-10), and later on the app:

- **Find a mode.** On a fresh install, ask a player to start Level 1, open the daily puzzle and
  start a two-player game. With saved progress, ask them to resume, then play a named level in
  another world. Count every tap.
- **Know what to do next.** Try a win, a draw, three failures, a boss level and an unlock. Next,
  Retry and Map should be easy to find; a locked world shows what it needs; the boss rule shows on
  both ways into a level.
- **Leave and come back.** Try Back everywhere, a phone call mid-turn, a cold start, and midnight
  passing offline. The right board, date and map position come back. Cancel a purchase and an
  ad.
- **Reach and read.** Buttons and controls are at least 48 x 48 dp. Try large text and TalkBack.
  Players and states differ by shape and text, not by colour alone.

## Sources

- [Android navigation patterns](https://developer.android.com/design/ui/mobile/guides/layout-and-content/layout-and-nav-patterns):
  icons with labels for the main destinations, and Back that behaves the same everywhere.
- [Android predictive Back](https://developer.android.com/guide/navigation/custom-back/predictive-back-gesture)
  and [saving screen state in Compose](https://developer.android.com/develop/ui/compose/state-saving):
  predictable Back and coming back after an interruption.
- [Android: app orientation, aspect ratio and resizability](https://developer.android.com/develop/adaptive-apps/guides/app-orientation-aspect-ratio-resizability)
  and [Android 17: orientation restrictions ignored](https://developer.android.com/about/versions/17/changes/ff-restrictions-ignored):
  large screens turn every app, and parts get a maximum width so they don't stretch.
- [Compose accessibility defaults](https://developer.android.com/develop/ui/compose/accessibility/api-defaults):
  touch targets and screen-reader labels.
- [Android settings design](https://developer.android.com/design/ui/mobile/guides/patterns/settings):
  the Settings layout.
- [Apple: onboarding for games](https://developer.apple.com/app-store/onboarding-for-games/):
  teaching by playing. More on how games start: [`first-start.md`](first-start.md#how-other-games-start).
- [Play Billing](https://developer.android.com/google/play/billing/integrate),
  [AdMob rewarded ads](https://developers.google.com/admob/android/rewarded)
  and [AdMob privacy choices](https://developers.google.com/admob/android/privacy):
  purchases, ads and consent.
- The design references ([`references.md`](references.md)): the world map, level card and result
  screens of other puzzle games.
