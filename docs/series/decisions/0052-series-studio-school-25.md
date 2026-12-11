# 0052: The studio is School 25

**Date:** 2026-12-10 · **Status:** accepted

## Context

The series' games each ship as their own app (decision 0051), and `docs/series/shared-core.md`
plans one thing they all show: a small studio mark, the same in every game. The games need a studio
name for it, and the name has to be one nobody else uses for games. The repository keeps its name,
`dots`, so its project site keeps its addresses (decision 0019, no domain of our own).

Pinfold already has a maker's name. Since A-09, Credits says "Made by School 25", and the privacy
policy, the terms and the home page name School 25 as the developer. It is also the developer name
in Play Console, which Google Play shows under each app's title. Play Console Help says a personal
account's developer name "can be different from your legal name" and "you can change this name at
any time". Google Play also shows the account holder's legal name, country and email
([Required information to create a Play Console developer account](https://support.google.com/googleplay/android-developer/answer/13628312),
read on 2026-12-10).

## Decision

- **The studio is School 25.** Every game in the series is released under it.
- **Where the name shows:**

  | Where | What it shows | Today |
  | --- | --- | --- |
  | Google Play, under each app's title | The developer name, School 25, from Play Console's account details | Set |
  | Each game's Credits | "Made by School 25" (`Credits.MADE_BY`) | Pinfold has it |
  | The site: home page, privacy policy, terms | "made by School 25" | Pinfold's pages have it |
  | Google Play's developer page | The mark as its icon, a header image, and up to 140 characters about School 25 | R-23, once Pinfold is published |
  | The loading screen | The mark, small, below the game's own icon and tip | A-60 |

- **Where it doesn't show:** a game's name, app icon, logo, store screenshots, feature graphic and
  video belong to the game. The studio's name and mark never go on them, so each listing stays the
  game's own (decision 0051).
- **The mark** is one small drawing, the same file in every game. It:
  - reads at 24 dp tall on the loading screen and at 512 px on the developer page;
  - works in one colour, on light and dark paper;
  - uses no game's paper, inks, pieces or medium, so it belongs to no one game;
  - is ours: drawn or prompted as `docs/assets.md` says, reverse-image-searched, with a row in
    the asset register.

  B-06 draws it. A-60 puts it on the loading screen and R-23 on the developer page. All three come
  after the launch, so the launch build stays the one the closed test plays.

## The checks

On 2026-12-10, each name was searched on Google Play (search and the developer page), on the
App Store (apple.com search), and on the web, including trademark results. A store search page
shows only its first results.

| Name | Google Play | App Store | Web and trademarks | Verdict |
| --- | --- | --- | --- | --- |
| **School 25** | No public developer page of that name (Pinfold isn't published yet); no app title with it | No matches | No studio, game or trademark of that name; the web finds real schools numbered 25 | **Chosen.** Already in the app, the site and Play Console |
| Gridwick | No developer, no title | No matches | Nothing | Clean, but every page and Play would have to change to it |
| Last Leaf | No developer, no title | Only music albums | A small itch.io jam developer, "LastLeaf" | Low risk; same changes as Gridwick |
| Kratka | "Kratka: krzyżówki panoramiczne", a Polish crossword game | No matches | No studio | Out: a puzzle game uses it |
| Copybook | "Copybook: Dots and Boxes" and "Copybook Racing: Paper Race", both games | No matches | No studio | Out: a paper game uses it |
| Deskmate | Two apps titled "Deskmate", more in package names | Seven apps with "Deskmate" in the title | A US trademark application for DESKMATE robots and toys (serial 99746464) | Out: crowded, and a toys and games mark |
| Recess Games | Not searched | Not searched | A tabletop games shop and online store | Out: a games business uses it |

The official trademark registers ([USPTO](https://tmsearch.uspto.gov),
[EUIPO eSearch](https://euipo.europa.eu/eSearch), [WIPO Global Brand Database](https://branddb.wipo.int))
were not searched in this check; for Pinfold the owner searched them by hand (`docs/design/names.md`).

## Consequences

- Nothing in Pinfold changes now: the name is already where it shows.
- A common word and a number make a weak trademark, and School 25 is not registered. If the series
  takes off, X-09 (our own trademark) decides whether to register Pinfold, School 25 or both.
- All the series' games share one developer account, so they share its developer name and its
  developer page. R-17 doesn't have to decide the developer name.
- A-60 adds the mark to Pinfold's loading screen. The split moves that screen into the core
  (A-57), mark and all, so Sixth Stone's first build (A-59) shows it too.
- Changing the studio's name later means changing Play Console, `Credits.MADE_BY`, the three site
  pages and a new record.
