# Pinfold: the line

<!-- The order of every open task on the tracker page "Pinfold road to launch". The page reads
     each card's title, state, labels and "Depends on" from GitHub; this file gives only the
     sections, the steps and the order. How to write it, and how the page is built:
     docs/line/README.md. -->

Page: Pinfold road to launch
Artifact: 9cf82744-f9dd-426e-be03-486d42b9b316
Cards: Pavelya/dots (game:pinfold, core)
Lede: Every open task, in the order to run them: the number is the order. **The red line is the launch.** Everything above it is safe to do now; everything below it waits for the launch. Neighbours that don’t wait for each other can run side by side, one session each. Start a session with **“Work on <ID>”**; the button on each row copies it.

## Before the launch

Everything here is safe now. The launch path runs in order; the rest are docs, designs and decisions that change nothing in the app.

Tag: v1.0.0
When: Tag v1.0.0 once Google grants production access (R-07), on the last v0.9.x the testers played, after the bundle search of R-13 on that commit.
What: Production access, then a staged rollout: 10%, 50%, 100% over about a week.
Who: Everyone on Google Play.
Red line: The launch
Red line note: Above the line: safe to do now. Below it: after the launch.

### The launch path

in this order: Google asked on 22 December for 14 more days of testing; the testers’ fixes A-63 and A-64 go to them as v0.9.14, then A-66, A-65 and A-67 as the next v0.9.x; R-25 checks the last of them again, then R-07

- R-06 · who: you + 12 testers, 14 more days
- A-63
- A-64
- A-66
- A-65
- D-54
- A-67
- R-25
- R-07

### Safe now, beside the launch path

docs, designs and decisions only: none changes the app or holds back the launch, so each can run in any gap, in this order

- F-30
- F-31
- F-34

## v1.1.0: the update note

Right after the launch, when the code freeze lifts. R-08’s monthly look at the numbers starts with the launch and never ends.

Tag: v1.1.0
When: Tag v1.1.0 when A-34 is closed; F-18 and G-14 go out with it if they close in time.
What: Players hear when a new version is ready, and a release the old version can’t work with asks them to update first.
Who: Players.

- R-08 · waits also: ongoing
- Q-21
- A-34
- Q-20
- F-18
- G-14

## v1.2.0: World 5

After about 4 weeks of player data: titles first, then the world opening and the computer’s fix, then World 5 itself.

Tag: v1.2.0
When: Tag v1.2.0 when World 5’s cards (D-50 makes them) are closed, with A-53 and G-42.
What: A new world that opens once with its page, title and sound; a computer that sees dots cut off across a crossed diagonal.
Who: Players.

- X-19 · waits also: about 4 weeks of launch data: its card reads from Analytics how many players reach each title
- A-53
- G-42
- D-50 · waits also: about 4 weeks of player data · unblocks also: World 5’s task cards

## Then: accessibility, chest rewards and the studio mark

Between world releases.

When: No release of its own: each goes out with the next release.
What: Large text, TalkBack and touch targets checked on every screen; chests can offer a piece style or ring effect; School 25’s mark on the loading screen and Google Play’s developer page.

- Q-03 · waits also: every screen in place
- C-05
- A-60
- R-23 · waits also: Play offers it once an app is published
- G-54

## The series, stage II: the split

X-26 said go (decision 0055): after the launch, in this order. The core is built in this repository and Pinfold runs on it, between world releases, with every test and screenshot unchanged. A release always goes first; the move waits between two moves.

When: No release of its own: Q-19 releases Pinfold from the new layout.
What: Pinfold looks and plays the same; underneath, its general parts become the series’ core.

- F-19
- G-47
- G-48
- G-49
- G-50
- G-51
- G-52
- G-53
- Q-18
- F-20
- F-21
- A-54
- A-55
- A-56
- V-39
- A-57
- F-22
- R-18
- F-26
- Q-19

## The series, stage III: Sixth Stone moves in

After Q-19.

When: No release.
What: Sixth Stone’s code, history and cards live here, and the core draws points joined by lines.

- F-23
- F-24
- A-58

## The series, stage IV: the second game

Gnome-Grove archived; Sixth Stone gets its own accounts, pages, build, closed test and launch.

When: Sixth Stone launches with R-22, from its own tag.
What: Sixth Stone on Google Play, its own app beside Pinfold.
Who: Players.

- R-19
- R-20
- A-59 · waits also: Sixth Stone’s A-01, its board view
- R-21
- R-22 · who: you + 12 testers
- F-29

## Parked and on demand

Nothing here is planned yet.

When: No release.
What: Friends play waits for the split and your go; the rest waits for a reason to start.

### Parked: games with friends

only after Q-19, and only with your go after R-08’s monthly numbers (X-28)

- O-01 · waits also: your go after R-08’s monthly numbers
- X-07 · unblocks also: closes with O-01
- O-03
- O-04
- O-05
- O-06

### On demand

each waits for a reason: G-20 if a world’s brief needs a boss puzzle, G-46 if 1 vs 1 players ask for taller boards, X-09 once the game takes off

- G-20
- G-46 · unblocks also: its D-, G- and A- tasks, if yes
- X-09

