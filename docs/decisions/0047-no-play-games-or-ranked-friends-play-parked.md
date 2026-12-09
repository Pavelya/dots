# 0047: No Play Games or ranked games; games with friends parked

**Date:** 2026-12-08 · **Status:** accepted · **Replaces:** [0037](0037-play-games-after-launch.md),
and the parts of [0014](0014-multiplayer-order.md) about leaderboards and ranked games

## Context

Decision 0014 planned leaderboards and, once enough people play, ranked games. Decision 0037 moved
leaderboards, achievements and the Play Games backup after the launch, all from Google Play Games
(O-02). On 2026-12-08 the owner reviewed every card planned after the launch:

- **Leaderboards.** With few players, one board of strangers' scores does little. Daily-puzzle
  scores are worked out on the phone, so they are easy to fake. And a public board would show
  teens' names.
- **Achievements.** Stars and titles already do their job.
- **The Play Games backup.** Android's own backup is on (`allowBackup`, with `backup_rules.xml` and
  `data_extraction_rules.xml`), so a new phone already gets the player's progress back.
- **Ranked games (O-07, X-08).** They need about 1,000 players a day, and matching strangers who
  may be minors is the riskiest online feature.
- **Games with friends (O-01, X-07, O-03 to O-06).** The one online feature that can bring new
  players, through an invite link. But it needs a server, safety for teens and new privacy
  answers. And the series of paper games shares a core (`docs/series/`): built there, every game
  gets it.
- **The audience** stays 13 and over, not "Designed for Families" (decisions 0005 and 0041).

## Decision

- **No Google Play Games:** no leaderboards, no achievements, no Play Games sign-in or backup.
  O-02 is closed.
- **No ranked games.** O-07 and X-08 are closed.
- **Games with friends are parked.** They are decided after the series' split (Q-19), with R-08's
  monthly numbers. If they are built, they are built on the shared core, so every game in the
  series gets them. Decision 0014's other points stand for them: turn by turn, checked on a server
  with the same engine rules, and played with the pure rules, without boosters (decision 0006).
- **Two players on one phone** stays the way to play another person.

## Consequences

- Pinfold has no sign-in and no accounts.
- The app's hidden stand-in screens for Leaderboards, Achievements and the Play Games backup have
  no task left to fill them. R-13's clean-up removes them, with their routes.
- Decision 0030 gave the daily puzzle's and the stars' leaderboards as reasons for some money
  rules: no ad to save a streak, and an ad's booster never raises the stars. The rules stay; their
  reasons are now that stars measure play (they unlock worlds and earn titles and cosmetics) and
  that an ad to save a streak would pressure players.
- The plan and the design docs (`plan.md`, `flows.md`, `money.md`, `game-screens.md`) promise none
  of these features. The online screens in `flows.md` stay as the design for games with friends.
- New data is needed to bring any of them back, in a new decision: enough daily players, or a
  safe way to show scores.
