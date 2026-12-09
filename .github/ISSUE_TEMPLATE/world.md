---
name: New world
about: The tracking card of one new world, made the way docs/design/new-world.md says
title: "<ID> World <N>: <name>"
labels: []
---

**Goal:** World <N>, <name>, in a store release, made the way
[`docs/design/new-world.md`](https://github.com/Pavelya/dots/blob/main/docs/design/new-world.md) says: research, materials,
design, build.

**Depends on:** <!-- the research card (D) that wrote the brief, and the decision cards it opened -->

**Place in the line:** <!-- the tracker page's section and the task this world runs after (CLAUDE.md,
     "The line"). Its cards follow it there, in the order of the stages below. -->

**Brief:** `docs/design/world-<N>.md`

**Cards.** Each task card of this world lists its stage of `new-world.md` in "Design inputs".
Write each card's ID after its line once the card exists; a line that doesn't apply says why.
<!-- No store release is tagged between the card that adds the level files and the release card
     (new-world.md, "No store release while a world is half built"). -->

**Stage 1: research**

- [ ] Analytics: pass rate, stars and `booster_used` for every level of the worlds before, and where players stop, copied into the brief
- [ ] Levels that players fail far more than the bench predicts have their own cards
- [ ] The brief in `world-N.md`: name, star count, idea, boss, curve targets, boosters, shop list, theme yes or no, every part of a world
- [ ] The owner has picked an option
- [ ] A decision card for each booster added or retired, each rule changed, and the daily puzzle if the idea goes there
- [ ] The task cards below exist in the "10 Worlds" milestone, each listing its stage of `new-world.md` in "Design inputs"

**Stage 2: materials**

- [ ] Prompts for the map page (nature, places), the boss's face and the music, in `illustrations.md` and `sound.md`
- [ ] Suno Pro subscribed before the first track; terms saved in `docs/licences/` if they changed
- [ ] Map page pictures in the app, on the page in `MapPage.kt`, each with its move from the motion table
- [ ] The boss's faces in the app, in every theme, in `Faces.kt`; they read at 48 dp
- [ ] The world's track in the app, in `Track.ofWorld`; `make_music.py --check` passes
- [ ] Every file has its row in `docs/assets.md`

**Stage 3: design**

- [ ] The new idea in the engine and the README (if it is a new rule)
- [ ] The new idea's design: its words, first meeting, look in every theme, level card line, How to play, motion and sound rows
- [ ] 20 level files; `World.NAMES_AND_STARS`; `Chest.CHOICES`
- [ ] `world-N.md` in full; World N in `difficulty.md` and in the README's campaign table
- [ ] `cli check-levels`, `cli bench levels`, `cli bench spare`, `cli bench stars` and the border bench pass
- [ ] Canvas frames: the map page, board touches, the boss's level card, a game with the new idea

**Stage 4: build**

- [ ] The new idea in the app: on the board, the first meeting, the level card, How to play, the level note
- [ ] The boss in the app: its countdown and when it attacks (if its rule is new)
- [ ] Board touches in `BoardTouches.kt`
- [ ] Titles, as X-19 decides
- [ ] Play-test on a phone by the owner
- [ ] Store text, "what's new" and the download size in the release card
- [ ] The world's opening tried on a phone, installed over the last release: with the stars (page, title, sound) and without ("new!")
- [ ] The release is tagged, and no release was tagged between the level files and this one

**Verified by:** Agent (each card's checks) and Human (the owner picks the option, makes the
materials, plays the world and tags the release)
