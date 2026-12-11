# 0051: One app per game

**Date:** 2026-12-10 · **Status:** accepted

## Context

The series' games share one core and one repository (`docs/series/shared-core.md`). How they reach
players is a separate question. There are three ways to ship them on Google Play:

- **One app per game.** Each game is its own Play app, with its own app ID, listing and keys.
  `shared-core.md`, "Releases per game", sketches this.
- **One collection app.** Pinfold's app grows to hold every game, and a player picks the game
  inside it.
- **One app per game now, a collection later.** A collection app is added once there are
  several games.

The facts the comparison rests on:

- **Spam policy, "Repetitive Content".** Google Play's spam policy lists as a violation "Creating
  multiple apps with highly similar functionality, content, and user experience." For such apps,
  "developers should consider creating a single app that aggregates all the content"
  ([Spam policy](https://support.google.com/googleplay/android-developer/answer/9899034), read on
  2026-12-10).
- **Titles.** "Your app title must be 30 characters or less." The listing must also "avoid using
  repetitive or unrelated keywords or references"
  ([Metadata policy](https://support.google.com/googleplay/android-developer/answer/9898842), read on
  2026-12-10).
- **Purchases belong to one app.** "Product IDs need to be unique for your app"
  ([Create an in-app product](https://support.google.com/googleplay/android-developer/answer/1153481),
  read on 2026-12-10). In Play Console, products are made inside one app, as Pinfold's six were
  (`docs/release.md`, "What is set up"). Saved progress is a file inside one app.
- **The closed test.** Plan for 12 testers for 14 days for every new app (`shared-core.md`, "Does
  the 12-tester closed test apply to every new app?").
- **Size.** Pinfold downloads at about 27 MB, and music is a fifth of that (V-38). A feature module
  can be "downloaded on demand"
  ([Play Feature Delivery](https://developer.android.com/guide/playcore/feature-delivery), read on
  2026-12-10).

On 2026-12-10 the owner chose one app per game, with a bar each game must clear before it ships
on its own.

## The comparison

| | One app per game | One collection app | Per game now, collection later |
| --- | --- | --- | --- |
| **Store listing and search** | Each game has its own title, description, screenshots, video, category and tags. A player searching for the game's kind finds it | One 30-character title and one description for every game. Each new game gets less of the listing, and naming many games in it comes close to the metadata policy's "repetitive or unrelated keywords" | As per game, then a second listing that repeats the games |
| **Spam policy** | Safe while each app is clearly its own game. Risky if the games feel like one app with a new board, because they share screens and flows | Safe: the policy's own advice for similar content is one app | Riskiest: the same games on the store twice, from one developer, is the policy's example |
| **Closed test (12 testers, 14 days)** | One per new game | None after Pinfold's | One per game, then one more for the collection |
| **Ratings** | Each game's own. A weak game can't pull down Pinfold's rating | One rating for every game. A bad first week for a new game lowers it for all | Split: the collection starts with no ratings |
| **Age rating, Data safety, ads declaration** | Each game's own answers | One set of answers for every game. The strictest game sets them for all | As per game, then one more set |
| **Purchases** | Each game sells its own items. An item bought in one game is not in another | One catalogue. An item could work in every game | Bought items stay in the per-game apps. A player who moves to the collection buys again |
| **Progress** | Each game's own | Shared, if wanted | Starts again in the collection: no accounts carry it (Pinfold has none) |
| **One game's update risk for the others** | None. Each game releases, rolls out and rolls back on its own tag | Every release carries every game. A crash in one game's code reaches players of all | As per game, then as a collection |
| **Download size** | Each game's own | Grows with every game, unless each game is an on-demand feature module, which is more work and more to test | As per game, then as a collection |
| **Screens** | The map stays home: board first, one main button, no game picker | A game picker in front of each game's map. Pinfold's players see it too | As per game, then a picker in the collection |
| **The work** | Per new game: a Play app, its signing, listing and store images, Data safety, content rating, Firebase and AdMob setup, products, closed test (`docs/release.md`, "Setting it up from nothing"). Each step has been done once for Pinfold, so it is repeated, not invented | Once: a game picker, routing between games, a listing for several games, likely feature modules. Then per game: only content | Both, and a move for players that loses what they bought |

## Decision

**Each game of the series ships as its own app on Google Play.** It has its own app ID, store
listing, ratings, Data safety form, content rating, ads declaration, products and closed test.
Which accounts, keys and secrets it shares with Pinfold (the upload key, Firebase, AdMob, GitHub
secrets) is R-17's decision. Pinfold stays `io.github.pavelya.pinfold` and stays only Pinfold.

**No collection app is planned.** A collection later would put the same games on the store twice,
and it could not carry players' purchases or progress across. Making one takes a new decision.

**A game ships as its own app only if it is a whole game.** That means:

- **its own campaign:** worlds and levels, not only a single match against the computer;
- **its own look:** its own paper, inks, medium, cast, board frame, signature moments and music
  (`shared-core.md`, "What the series shares and what each game owns");
- **its own store listing:** its own name, icon, screenshots and video.

A game that passes the fit test (decision 0050) but can't clear this bar waits until it can, or
becomes content inside another game. This keeps each app clear of the spam policy's "highly
similar functionality, content, and user experience".

## Consequences

- Every new game's launch plan has the full setup and a 14-day closed test with 12 testers, as
  Sixth Stone's R-20, R-21 and R-22 already do. The release cards of later games follow the same
  pattern.
- A game's first card answers the bar next to its fit test (the task template's "Fit test"
  section): its campaign, its look and its listing.
- Purchases and progress are never shared between games. A theme bought in Pinfold is not owned
  in Sixth Stone. X-24 decides whether games offer the same theme ideas, but each game sells its
  own.
- Pointing players from one game to another (a link to another game's listing, the studio's page
  on Google Play) is not ruled out by this record, and is not planned. A card that adds it is a new
  card.
