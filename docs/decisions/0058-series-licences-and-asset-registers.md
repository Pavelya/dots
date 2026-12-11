# 0058: Licences and asset registers for several games

**Date:** 2026-12-11 · **Status:** accepted

## Context

Decision 0009 says that every asset has a row in the asset register, `docs/assets.md`, and that
`:cli:test` fails when a file has no row. Every licence or terms page a row relies on has a dated
copy in `docs/licences/`. After the split, one repository holds the core and several games
(`docs/series/shared-core.md`). This record says where rows, licence copies and the terms of the
tools live then, and how the check works.

**Today,** at commit `c60abfc`, the register has 129 rows covering 932 files. Every one is
Pinfold's: its app's pictures, sounds, music, fonts and icon, its design references, its store
images and video, and `site/icon.svg`, Pinfold's icon on the site's home page. The core owns no
asset yet. Its first will be School 25's mark (decision 0052), which B-06 draws before the split.

**Two kinds of licence copy.** The folder mixes them:

- **A service's terms** cover everything the owner's account made under that revision, for any
  game. Suno's Terms of Service and four help pages cover the 9 rows of Suno sounds and music.
  OpenAI's Europe terms cover the 53 rows of ChatGPT pictures and the pictures recoloured from them.
- **A proof for one asset or one set.** The OFL copy carries the copyright lines of Caveat and
  Nunito, Pinfold's fonts, and covers 9 rows (the fonts, and pictures with letters set in them). A
  Freesound sound's saved page would be another.

The app also ships licence texts in `app/src/main/assets/licences/`, which Credits opens: Apache
2.0, the Android SDK License and the Play Core SDK Terms for the libraries, and the OFL for the
fonts.

### What the terms say about several games

Read in the copies in `docs/licences/`, and checked against the live pages on 2026-12-11. Neither
service changed its revision since the copies were saved. Neither has any wording that limits
output to one app, one product or one project, or asks for a plan per product.

**Suno**, Terms of Service, last revised 2026-08-10, in force from 2026-09-03 (copy saved
2026-09-06; the live page shows the same dates):

> "Pro and Premier Accounts: Subject to your compliance with these Terms of Service, if you are a
> user who has subscribed to the Pro or Premier paid tier of the Service, Suno hereby assigns to
> you all of its right, title and interest in and to any Output owned by Suno and generated from
> Submissions made by you through the Service"

> "Free or Basic Tier Accounts: If you are a user of the free or basic tier of the Service then you
> covenant and agree that you will only use such Outputs for your lawful, personal and
> non-commercial purposes."

> "You may commercially exploit Output solely to the extent it adheres to Suno's Conditions of
> Access and Use as outlined above provided you have obtained a permitted download of that Output
> in accordance with the download allocations for your applicable service tier"

> "Any assignment made to you under the paragraphs above, and the commercial use rights described
> in this paragraph with respect to a Download you have obtained, are perpetual and are not
> affected by your exhaustion of your Download allotment, by any later change to allotments or
> pricing, or by the expiry, cancellation, downgrade or suspension of your subscription."

The rights go to the account holder, track by track, and last after the plan ends. Downloads are
counted per month, not per product. What matters per game is the month: decision 0054 allows one
Suno Pro month per game, and only output made and downloaded in a Pro month may ship. The help
page "What rights do I have with a paid subscription?" (copy of 2026-11-09) lists "Use them in
film, tv, or video games" among the uses.

**OpenAI**, Europe Terms of Use, updated 2026-01-16 (copy saved 2026-11-24; the live page shows the
same date). They apply because the owner lives in the EU:

> "Ownership of content. As between you and OpenAI, and to the extent permitted by applicable law,
> you (a) retain your ownership rights in Input and (b) own the Output. We hereby assign to you all
> our right, title, and interest, if any, in and to Output."

> "If you use our Services for commercial or business use, the following terms apply."

The second is the first line of the "Business use of the Services addendum", which limits
OpenAI's liability; it does not limit the use. "You may not assign or transfer any rights or
obligations under these Terms" is about the contract, not the output. Every game is the owner's,
so nothing has to pass from one game to another.

**The OFL** is the one licence with a condition per product:

> "2) Original or Modified Versions of the Font Software may be bundled, redistributed and/or sold
> with any software, provided that each copy contains the above copyright notice and this license."

So each game's app ships the OFL text with the copyright lines of its own fonts.

## Decision

**1. Every asset has one owner: the core or one game.** The owner is the one it was made for.
Every asset in the repository today is Pinfold's. A kit part's asset (a word list, for example)
is the core's.

**2. One register per owner.** The core's is `docs/assets.md`. Each game's is
`games/<slug>/docs/assets.md`, Pinfold's `games/pinfold/docs/assets.md`. Every register has the
same columns and its own "## Register" table. The rules (clean sources, prompt rules, adding an
asset, the check) are written once, in the core's register; a game's register starts with a link
to them. A row goes in its owner's register, wherever the file lives: `site/icon.svg` is in the
core's `site/`, but its row is in Pinfold's register.

**3. A service's terms are kept once, in the core.** Suno's and OpenAI's copies, and any later
service's, live in the core's `docs/licences/`. A game's rows link to them there. Each revision
the owner relied on is its own dated copy, and a copy stays as long as a row links to it. Before
a new batch of output (a game's Suno month, a new set of ChatGPT pictures), the session making it
checks the terms page's revision date. If it changed since the newest copy, a new dated copy goes
into the core's folder, with a row in its README, and the new rows link to it; older rows keep
their links. The core's README also lists what the owner keeps privately: the receipts of each
Suno month, with the game it was for.

**4. A proof for one asset lives with the asset's owner,** in `games/<slug>/docs/licences/` for a
game and `docs/licences/` for the core, with a row in that folder's README. Pinfold's OFL copy,
with Caveat's and Nunito's copyright lines, moves to `games/pinfold/docs/licences/`.

**5. Credits: each game's lists the core's entries and its own.** The core's entries are the
maker (School 25) and the libraries `core:app` is built with, and `core:app` ships their licence
texts (Apache 2.0, Android SDK License, Play Core SDK Terms). A game's entries are its fonts,
sounds and music and any library only its app adds; its app ships the licence texts for them, the
OFL with its own fonts' copyright lines among them. The Credits screen shows both lists as one.

**6. The register check runs once, over the whole repository.** It stays one test class,
`AssetRegisterTest`, which moves with the check to `core/cli` (move 12). It reads every register,
so it covers every game and the folders no module owns (`docs/`, `site/`). With one CI job for
the core and one per game (decision 0057), it runs in the core's job, on every pull request. It
fails when:

- a folder in `games/` has no register;
- an asset file has no row in any register, or has rows in two registers;
- a file under `games/<slug>/` has its row anywhere but that game's register;
- a row matches no file, has an empty cell or the wrong number of cells, or its first cell is not
  one path in backticks (as today);
- a link in a register points to a file that does not exist, or into another game's folder;
- a file in a `licences/` folder has no row in that folder's README.

What counts as an asset file is unchanged: images, sound, music, fonts and video by file type, and
every file in an Android `drawable*`, `mipmap*` or `font*` resource folder, in any module.
Screenshot-test references are left out, in every module's `src/test/screenshots/`.

**7. Credits are checked per game.** `CreditsTest` runs in each game's app module, where the
merged app is. It reads `core:app`'s and the game's `src/main` and build files: every font, sound
and music file in either is credited, every library in either is credited, and the merged assets
hold every licence text Credits names, the game's fonts' copyright lines in its OFL text included.

## Consequences

- F-21 builds points 2, 3, 4 and 6: Pinfold's register and licence folder, the core's, and the
  check. Its card lists the exact split.
- A-56 splits Credits (points 5 and 7) when it moves the credits frame into `core:app`.
- Every move that moves an asset file updates its row's path in the same pull request; the check
  fails until it does. F-22 does this for Pinfold's app.
- F-23 brings Sixth Stone's register, `games/sixthstone/docs/assets.md`, with a row for each of its
  pictures. Gnome-Grove has no register today, and the check fails without one.
- R-12's check of the terms covers the core's copies. Each later game's launch repeats it for its
  own rows and Credits.
- A new service, or a new kind of proof, follows point 3 or 4. Nothing else in decision 0009
  changes: the clean sources and prompt rules apply to every game.
