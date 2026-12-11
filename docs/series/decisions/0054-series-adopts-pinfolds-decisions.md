# 0054: The series adopts Pinfold's series decisions by number

**Date:** 2026-12-11 · **Status:** accepted · **Replaces:** the second point of [0008](../../decisions/0008-budget.md), for every game

## Context

Pinfold is the first game of a series of paper games built on one shared core
(`docs/series/shared-core.md`). Decisions 0001 to 0048 were written for Pinfold, but many of them
are rules for every game: the money rules, ads and consent, analytics, the audience, the asset
rules. `docs/series/inventory.md`, "Decisions", marks each record **series** (every game follows
it), **kit** (games with that part follow it) or **Pinfold only**. Decisions 0049 to 0053 were
written for the series from the start, in the same folder and number line.

Sixth Stone keeps its own records, 0001 to 0012, in its own repository, and brings them along
when it moves in (move 21).

Checking the marks found four things:

- **0014 is no longer a rule for every game.** Its leaderboards and ranked games were dropped,
  and games with friends parked, by 0047. What is left is two players on one phone, which only
  games played by two have. It becomes kit, like 0045.
- **0008 allows one Suno month in total.** With more than one game, each game's music needs its
  own month (0013).
- **0019 (no domain) mentioned the rename.** The repository keeps its name `dots`, so the site
  keeps its addresses.
- **Several series records also hold Pinfold's own details,** such as 0030's prices or 0020's 17
  sounds. Every game follows only the record's series part.

On 2026-12-11 the owner chose: adopt by number, one number line shared by the series and Pinfold,
one Suno month per game, and 0014 as kit.

## Decision

**The series adopts Pinfold's series and kit records by number.** The files stay where they are,
in Pinfold's folder, keep their numbers and are not edited. The two tables below are the whole list.
Each record is read with the later records that changed it, as its "Replaces" line says.
A record not listed here is Pinfold only.

**Series records.** Every game follows the series part. The Pinfold part is Pinfold's own.

| Record | Every game follows | Pinfold's own |
| --- | --- | --- |
| [0001](../../decisions/0001-poc-before-full-plan.md) | A game starts with a plain, playable proof of concept that asks whether people enjoy it, before its full plan | The POC's scope and pass marks (`docs/poc/`) |
| [0003](../../decisions/0003-difficulty-by-levels-not-a-picker.md) | No difficulty picker: difficulty comes from the campaign's levels | The tiers, head starts and boards per level |
| [0004](../../decisions/0004-free-to-play-cosmetics-and-rewarded-ads.md) | Free to download and play. Only cosmetics are sold. Rewarded ads are optional, never forced. Nothing for sale changes the rules or the odds, and nothing paid is random | Its kinds of cosmetic (themes, piece styles, ring effects); each game has its own (0053) |
| [0005](../../decisions/0005-audience-casual-adults.md) | Made for casual adults, playful but not childish. A game may widen the audience in its own record | |
| [0006](../../decisions/0006-boosters-campaign-only.md) | Boosters only in the solo campaign: earned or from an optional ad, never sold, never used by the computer, never needed to pass a level. Games between people use the pure rules | Its boosters (0012, 0023) |
| [0008](../../decisions/0008-budget.md) | Free tools and free tiers. Paid items as changed below | |
| [0009](../../decisions/0009-asset-ownership.md) | Clean, recorded sources for every asset, a row in the asset register, and the prompt rules | |
| [0010](../../decisions/0010-own-name.md) | Each game has its own name; the paper game's name appears only as an ordinary word | Its name (0016) |
| [0011](../../decisions/0011-android-first.md) | Android first; art and sound made in formats that also work on iOS | |
| [0013](../../decisions/0013-music-and-sound-sources.md) | Music made in a Suno Pro month, every prompt and output kept; sound effects made by us, CC0 where needed | |
| [0017](../../decisions/0017-public-repository.md) | The repository is public, nothing secret is committed, commits use noreply addresses, security problems are reported privately | The burned POC test key |
| [0018](../../decisions/0018-personal-email-in-history.md) | The four early commits keep the owner's email; `main` is never rewritten | |
| [0019](../../decisions/0019-no-domain.md) | No domain of our own; every game's pages are on GitHub Pages at `pavelya.github.io/dots/` | The support email's account and the app ID; for a new game, R-17 decides the accounts |
| [0020](../../decisions/0020-few-sound-effects-and-suno-sounds.md) | Few sounds in a level: only the board's events make a sound; buttons, notes and cards are silent | The 17 effects, and the three made from Suno Sounds |
| [0021](../../decisions/0021-screenshots-recorded-in-ci.md) | Reference screenshots are recorded in CI, on Linux | |
| [0027](../../decisions/0027-chests-own-boosters-and-title.md) | A chest offers boosters and the player keeps one. The player's own boosters add to a level's for the kinds it allows. The title comes from campaign stars and never goes down | The chests' pairs and places, the titles' names and star counts |
| [0028](../../decisions/0028-worlds-and-themes.md) | A world is a chapter of the campaign and never changes the board's pieces, rings, fills or sounds. A theme sets how the board looks and sounds, the same in every world and mode. Within a game, no world and no theme share a name | Notebook, the map drawn the Notebook way, Countryside, Star chart |
| [0030](../../decisions/0030-money-design.md) | Every cosmetic can be earned by playing. Real money only, one-time purchases, no game currency, random items or countdowns. Prices by country in the same proportions (about 70% in central Europe, about 40% in Ukraine and its neighbours; Russia and Belarus earn only). Owned means bought or earned. Rewarded ads only in the places 0030 names, with its limits | Its items' prices and star counts |
| [0031](../../decisions/0031-store-releases-tags-versions-keys.md) | A release starts from a tag on `main`; the tag sets the version by the formula; the release build is shrunk; two keys; uploads by a service account through the repository's own script | The tag's form `v*` and the secrets' names, until releases per game (move 19) change them in a new series record |
| [0032](../../decisions/0032-crash-reports-crashlytics.md) | Crashlytics in store builds only, nothing beyond the defaults, the mapping file uploaded; Android vitals stays on | The Firebase project `pinfold`; each game has its own |
| [0033](../../decisions/0033-analytics-firebase-no-ids.md) | Google Analytics for Firebase in store builds only, a short list of the game's own events, no IDs for ads, consent mode denies everything for ads, the shortest data retention | Its four events; each game lists its own in its record |
| [0036](../../decisions/0036-english-only.md) | English only, at launch and after | |
| [0038](../../decisions/0038-chests-offer-usable-boosters.md) | A chest offers only boosters that the levels before the next chest allow | Its chests |
| [0040](../../decisions/0040-a-used-booster-never-comes-back.md) | A level's own booster, once used, never comes back; every attempt is judged from scratch | Undo |
| [0041](../../decisions/0041-ads-consent-no-age-question-no-ad-ids.md) | Google's consent form, no age question, no IDs for ads | |
| [0043](../../decisions/0043-belarus-earns-only.md) | Belarus earns only, like Russia | |
| [0044](../../decisions/0044-us-state-laws-age-range-and-ad-opt-out.md) | Read Google Play's age range and act on it; Google Play keeps the parental consent; the US state regulations message | Its six products |
| [0047](../../decisions/0047-no-play-games-or-ranked-friends-play-parked.md) | No Play Games and no ranked games; games with friends, if ever built, are built on the core for every game | |
| [0048](../../decisions/0048-design-canvas-not-figma.md) | Design work on Claude design canvases, drawn by a script; no Figma | Its canvases |

Decisions 0049 to 0053 are series records already.

**Kit records.** A game with the part follows the record. The numbers in them are Pinfold's.

| Record | Games that follow it |
| --- | --- |
| [0014](../../decisions/0014-multiplayer-order.md) | Games played by two: two players on one phone from the launch. Read with 0047, which replaced the rest |
| [0022](../../decisions/0022-worlds-open-with-boss-and-stars.md) | Games with worlds: a world opens after the last world's boss and with enough stars |
| [0024](../../decisions/0024-two-taps-or-drag.md) | Games that place a mark on one point: two taps or drag, chosen in Settings |
| [0026](../../decisions/0026-drag-is-the-default.md) | The same games: drag is the default |
| [0045](../../decisions/0045-whose-turn-two-players-no-banner.md) | Games played by two on one phone: a loop round the side to move, no banner |
| [0046](../../decisions/0046-world-music-size-budget.md) | Games with worlds: each world's music has a size budget |

**Paid items, for every game.** This replaces 0008's second point. The Google Play developer
account is paid once and serves every game. Each game may buy one Suno Pro month while its music is
made (0013). Anything else that costs money still needs its own record.

**One number line.** Series records and Pinfold's records take numbers from one line, as they do
today. This record is 0054, and the next record takes 0055, whether it is the series' or Pinfold's.
Series records go in the series' folder and Pinfold's in Pinfold's; F-16 decides the folders. Until
then both are in `docs/decisions/`. Each other game keeps its own line in its own folder, starting at
0001. Sixth Stone keeps 0001 to 0012.

**Referring to a record.** In the series' and Pinfold's docs and code, "decision 0030" names a record
on the shared line. A game with its own line names its records by bare number in its own docs and
code. Everywhere else they carry the game's name: "Sixth Stone's decision 0003". In such a game's
docs, a series record is "the series' decision 0030".

**Changing an adopted record** takes a new series record, which names the record it changes. The old
file is not edited. Pinfold changes a series record only that way, never in a Pinfold-only record.

**A game's own records** may add to a series record or narrow it, and name the record they build on.
Sixth Stone's decision 0002, which widens 0005's audience to teens, is an example. A game's record
never goes against a series record. If a game needs to, a new series record changes the rule for
every game first.

## Consequences

- `inventory.md` marks 0014 as kit. Its "Decisions" table and this record agree, and a record added
  later gets a row in both, or in neither if it is Pinfold only.
- Nothing is renumbered. The 320 references to decisions in docs and 166 in code comments stay
  right when code moves into the core.
- F-16 picks the series' folder and moves 0049 to 0054 into it. Pinfold's series and kit records
  stay in Pinfold's folder and move with it (F-22). The series' folder links to them through this
  record.
- A new game reads this record and the series' folder before its first card. Its fit-test answer
  does not change, since none of these records is about the core's parts.
- Releases per game (move 19) change 0031's tag and secrets in a new series record.
- When Sixth Stone moves in, its records stay 0001 to 0012 in its own folder. They are checked
  against this list. Where one disagrees with a series record, a new record settles it first.
