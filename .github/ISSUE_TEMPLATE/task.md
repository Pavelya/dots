---
name: Task
about: One piece of work that one session or person can finish in one pull request
title: "<ID> <short title>"
labels: []
---

**Goal:** <!-- the outcome, in one sentence -->

**Depends on:** <!-- IDs of the tasks that must be closed first (B-02), or "nothing" -->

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

**Steps**
-

**Done when**
- [ ] <!-- a result anyone can check, with numbers where possible -->
<!-- A task that adds a world's music also has this item:
- [ ] The world's music stays within the budget in `sound.md` (Music, "Size budget for a world
      track"): `python3 docs/design/sound/make_music.py --check` passes. -->

**Verified by:** <!-- Agent (repository, CI or a script), Human (eyes, a phone or taste), or both -->
