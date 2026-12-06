# 0046: Each world's music has a size budget; past 12 MB it moves to an asset pack

**Date:** 2026-12-06 · **Status:** accepted

## Context

Music is most of the game's audio: 5.28 MB of the 5.54 MB in `app/src/main/assets/audio/`. Every
new world brings its own board track (decision 0028), and a new world comes every 1 to 2 months
(decision 0015). Nothing limited how much each one adds to the download.

The release bundle at the start of V-38 (`main`, 2026-12-06):

| | Size | Music's share |
| --- | --- | --- |
| Release bundle (`.aab`) | 34.34 MB, of which 6.60 MB is the R8 mapping that never reaches phones | 5.26 MB, 15% |
| Download to a phone (bundletool, every phone type) | 27.30 to 27.34 MB | 19% |

The four world tracks take 3.87 MB: 0.74 to 1.09 MB each, loops of 56 to 84 s. A minute of loop at
Ogg quality 3 is about 0.8 MB. Google's guide to game size reports that each extra 6 MB of
download costs about 1% of installs
([Optimize your game's size](https://developer.android.com/games/optimize/game-size)).

The four world loops were encoded at quality 1, 2 and 3. Lower qualities would save 28% (quality
1, about 76 kbit/s) or 16% (quality 2, about 89 kbit/s): 0.15 to 0.3 MB a world. The owner listened
to all three on a phone, through its speaker and through headphones, and kept quality 3.

## Decision

- **Quality 3** for every music loop, about 100 to 110 kbit/s. `QUALITY` in
  `docs/design/sound/make_music.py` stays `"3"`.
- **A budget for each world track:** a loop of at most **90 s** and a file of at most **1.2 MB**.
  The file size is the one that counts. At quality 3 a busy track reaches 1.2 MB before 90 s, so
  its loop is cut shorter. The map and boss tracks are not world tracks: there is one of each, and
  new worlds do not add more.
- **12 MB for all world tracks together.** Past that, later worlds' music moves to a Google Play
  asset pack that downloads after install. The first worlds' music stays in the app, so a new
  player hears music from the first level. At up to 1.2 MB a world, 12 MB is reached with the 11th
  world at the earliest, or the 13th at today's average of 0.97 MB: about 7 to 18 months after
  launch. The download would then be about 35 MB, more than a third of it music.
- `make_music.py --check` enforces all three numbers: it fails a world track over 90 s or 1.2 MB,
  and fails when the world tracks together pass 12 MB.

## Consequences

- `sound.md` (Music, "Size budget for a world track") gives the budget, and the task template
  reminds a card that adds a world to keep its music within it.
- Each new world adds at most 1.2 MB, so at most 7 to 14 MB a year.
- When the check fails at 12 MB, building the asset pack becomes its own card, before that world's
  music can ship. Then the check needs to know which tracks are in the pack.
- A track that does not fit is cut to a shorter loop, not encoded at a lower quality.
