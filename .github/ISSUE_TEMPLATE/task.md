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
     app or the launch needs it. The page reads this line and shows the card there until the line
     file (docs/line/<game>.md) has its row; the pull request that opens the card adds that row.
     "Depends on" above is the only list of what the card waits for: the page reads its first
     sentence, without the words in brackets. CLAUDE.md, "The line". -->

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
     A card of a new game lists its stage of the series' playbook, for example
     - `docs/series/new-game.md`: Stage D, game design
     The files are in docs/design/. Delete this section if the player sees and hears no change. -->
-

**Steps**
-

**Done when**
- [ ] <!-- a result anyone can check, with numbers where possible -->
<!-- A task that adds a world's music also has this item:
- [ ] The world's music stays within the budget in `sound.md` (Music, "Size budget for a world
      track"): `python3 docs/design/sound/make_music.py --check` passes. -->

**Verified by:** <!-- Agent (repository, CI or a script), Human (eyes, a phone or taste), or both -->
