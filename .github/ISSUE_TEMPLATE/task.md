---
name: Task
about: One piece of work that one session or person can finish in one pull request
title: "<ID> <short title>"
labels: []
---

**Goal:** <!-- the outcome, in one sentence -->

**Depends on:** <!-- IDs of the tasks that must be closed first (B-02), or "nothing" -->

**Place in the line:** <!-- the tracker page's section and the task this one runs after, for
     example "v1.2.0: World 5, after G-42". Above the launch line only if it changes nothing in the
     app or the launch needs it. CLAUDE.md, "The line". -->

**Design inputs** (open each before writing code)
<!-- For a task that changes what the player sees or hears: each piece of design work to build
     from, with the part to read and the task that made it. For example:
     - Canvas frame `map` (D-07)
     - Wireframes: Stats (D-06)
     - `motion.md`: Capture (D-08)
     A task that adds a world's map page, or new pictures on the map, also lists:
     - `motion.md`: "A map that comes alive", the doodles' move table (D-43)
     - `illustrations.md`: "Making the pictures", step 4 (V-34)
     so each picture gets its move from the table, and the table gets the picture.
     A task that is part of a world (its research, materials, design or build) also lists its
     stage of the playbook, for example:
     - `new-world.md`: Stage 2, materials (D-49)
     and follows that stage's questions, outputs and checks.
     The files are in docs/design/. Delete this section if the player sees and hears no change. -->
-

**Fit test** (a new game's first card only)
<!-- Answer decision 0050's nine questions from the game's rules and the core's list of parts
     (`core/README.md`; until it exists, `docs/series/games.md`, "What the core holds today").
     The questions and the answers that fit are in `games.md`, "The fit test". Delete this section
     on any other card. -->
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
     (B3, I3, O3, K1: `docs/series/shared-core.md`, "The places for additions"); each addition is
     its own card, and its pull request carries the `addition` label. A no-go game gets no more
     cards. -->

**Its own app** (decision 0051): <!-- Its campaign (worlds and levels), its look (paper, inks,
     medium, cast, board frame, music) and its store listing (name, icon, screenshots, video). A game
     without all three doesn't ship as its own app: it waits, or becomes content inside another game. -->

**Steps**
-

**Done when**
- [ ] <!-- a result anyone can check, with numbers where possible -->
<!-- A task that adds a world's music also has this item:
- [ ] The world's music stays within the budget in `sound.md` (Music, "Size budget for a world
      track"): `python3 docs/design/sound/make_music.py --check` passes. -->

**Verified by:** <!-- Agent (repository, CI or a script), Human (eyes, a phone or taste), or both -->
