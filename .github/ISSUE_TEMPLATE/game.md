---
name: New game
about: The tracking card of one new game of the series, made the way docs/series/new-game.md says
title: "<ID> New game: <paper game>"
labels: ["agent", "human", "core"]
---

**Goal:** <!-- The paper game -->, made into its own app on the series' core and launched on Google
Play, the way [`docs/series/new-game.md`](https://github.com/Pavelya/dots/blob/main/docs/series/new-game.md)
says: pick, prove, identity, game design, look and feel, build, Google and launch.

**Depends on:** F-23 <!-- decision 0062: no new game's first card before Sixth Stone has moved in.
     Stage B (the first code) also waits for R-22. -->

**Place in the line:** <!-- The series' section of "Pinfold road to launch", after F-23 (CLAUDE.md,
     "The line"). Once the name is decided, this card gains the label `game:<slug>`, moves to the
     game's own tracker page, and its title becomes "<ID> New game: <Name> (<paper game>)". -->

**Fit test** (decision 0050)
<!-- Answer the nine questions from the game's rules and the core's list of parts
     (`core/README.md`; until it exists, `docs/series/games.md`, "What the core holds today"),
     on the day this card opens. If it opens before R-22 closes, answer them again on that day. -->
| # | Question | The game's answer | Fits? |
| --- | --- | --- | --- |
| 1 | Players | | |
| 2 | Turns | | |
| 3 | Sight | | |
| 4 | Board | | |
| 5 | Moves | | |
| 6 | Chance | | |
| 7 | Words | | |
| 8 | The computer | | |
| 9 | End | | |

**Answer:** <!-- Go, go by adding, or no-go. For go by adding, the codes of the parts it adds
     (`docs/series/shared-core.md`, "The places for additions"); each is a core card labelled
     `addition` (stage B for O and K, stage F for B and I). A no-go game gets no more cards. -->

**Its own app** (decision 0051): <!-- Its campaign (worlds and levels), its look (paper, inks,
     medium, cast, board frame, music) and its store listing (name, icon, screenshots, video). -->

**The closed test:** 12 testers for 14 days before production. <!-- The owner starts the list of
     people to ask now; `<CODE>-R-03` checks that 12 have agreed. -->

**Cards.** Each card of this game lists its stage of `new-game.md` under "Inputs" or "Design
inputs". Write each card's ID after its line once the card exists; a line that doesn't apply says
why. The standard cards, their order and their waits are in `new-game.md`, "The standard cards".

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

**Verified by:** Agent (each card's checks) and Human (the owner says go, picks the name and the
look, makes the pictures and music, does the consoles, plays the game and launches it)
