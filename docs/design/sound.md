# Sound

This page names every sound in Pinfold before it is made: 17 sound effects, the board sounds of
the two later themes, and 6 music tracks. For each one it gives when it plays, how long it is, its
mood, and how it is made, with the exact file name to save and the exact prompt or recipe. The
effects are made in V-08, the music in V-09, and V-10 makes the app play them. V-26 makes the
later themes' board sounds and plays them.

Sounds made on the board belong to the theme. The effects in the tables below are the Notebook
theme's, the theme at launch. Star chart and Neon arcade replace 9 of them with their own
([Board sounds of the other themes](#board-sounds-of-the-other-themes)). Music belongs to the
world, whatever theme the player picks ([decision 0028](../decisions/0028-worlds-and-themes.md)).

The times come from the [motion storyboard](motion.md): a sound starts at the moment its animation
step starts, and its "When it plays" names that step.

## Rules for all sound

1. **The game works on mute.** Many players keep the sound off. Every moment is carried by the
   animation and the vibration; sound adds to them and never carries information alone.
2. **Few sounds in a level.** In a level, only what the player needs to notice makes a sound: a
   dot landing, a capture, the player's own group in danger, the dots running low, the boss's
   special turn and the boosters. Buttons, notes and cards are silent everywhere.
3. **Sound and vibration start together.** A sound that goes with a vibration (motion rule 6)
   starts at the same millisecond: the dot at 0 ms, the closing ring at 550 ms, the big capture at
   650 ms, the bomb's blast at 150 ms.
4. **Pen and paper, and soft notes.** The three sounds of things happening on the board are a pen
   tap, a pen drawing a circle and a soft thud. Sounds of reward and warning are soft notes, like
   felt mallets on small metal bars, made in code.
5. **Notes that fit every track.** Notes made in code use only D, E, G and A, in any octave. These
   four notes belong to the key of every music track, so a sound never clashes with the music.
6. **One sound, several uses.** The app plays a sound faster or slower to make it higher or lower,
   so one file serves several moments: the computer's dot, the big capture, the wall, the hint,
   undo, the stars and the areas lighting up. This keeps the set small.
7. **The dot never sounds mechanical.** It is heard every turn, so it has three takes, played in
   turn at slightly different speeds (95% to 105%), at half volume.
8. **A tap stops the sound with the animation.** A tap that finishes an animation (motion rule 1)
   also fades its sounds out in 50 ms.
9. **Same loudness in every file.** Every effect is normalised to the same loudness: -22 LUFS
   over its loudest 400 ms (the V-08 check: within 2 dB). The app sets each sound's volume from
   the "Volume" column.
10. **Two players on one phone.** Red dots play the dot at normal speed, blue dots at 85%. Every
    capture plays `sfx_ring_close`; `sfx_captured` is not used.

## Where each sound comes from

| Source | Who makes it | Files to save | Sounds |
| --- | --- | --- | --- |
| Suno Sounds, during the Suno Pro month (decision 0020) | The owner | `fx_*.wav` ([the three source sounds](#the-three-source-sounds)) | The dot, the ring, the bomb |
| A phone recording, if Suno's version is not clean | The owner | `fx_*.m4a` or `.wav` | The same three, one by one as needed |
| Made in code | Claude, in V-08, with [`sound/make_effects.py`](sound/make_effects.py) | none; the script makes `sfx_*` | The other 14 |
| Made in code | Claude, in V-26, with the same script | none; the script makes `sfx_star_chart_*` and `sfx_neon_arcade_*` | Every board sound of [Star chart](#star-chart) and [Neon arcade](#neon-arcade) |
| Suno songs, during the Suno Pro month | The owner | `music_*.wav` or `.mp3` ([music](#music)) | The six music tracks |
| CC0 (Kenney, Freesound) | Claude or the owner | the sound's page link, saved with it | Only if both Suno and the phone fail |

Claude trims, cleans and normalises every effect and saves it in the app as `sfx_<name>.ogg`, in
`app/src/main/assets/audio/`. The same script does this for the three source sounds, so it also
records which take of each was kept and how it was cut. It makes the files and checks them:

```sh
python3 docs/design/sound/make_effects.py --sources ~/school25-sources/pinfold/audio/sounds   # every effect
python3 docs/design/sound/make_effects.py           # only those made in code: Notebook's 14 and the themes' 22 files
python3 docs/design/sound/make_effects.py --check   # the set, the loudness and the peaks of all 41 files
```

It needs Python 3 and vorbis-tools (`brew install vorbis-tools`).

Music is saved in the app as `music_<name>.ogg`, in the same folder: stereo, 48 kHz, Ogg Vorbis,
each a loop that runs on into its own start. [`sound/make_music.py`](sound/make_music.py) cuts
the loops from the owner's full-length tracks, sets them all to the same loudness (-23 LUFS) and
records where each loop was cut and why:

```sh
python3 docs/design/sound/make_music.py --sources ~/school25-sources/pinfold/audio/music   # all 6 loops
python3 docs/design/sound/make_music.py --check     # the set, the lengths, the loudness and the peaks
```

File names use only lowercase letters, digits and underscores, as Android needs.

## Sound effects

**Volume:** "half" is for sounds heard often; "full" for the rest.

### In a level

| Sound | When it plays | Length | Mood | Volume | Made from |
| --- | --- | --- | --- | --- | --- |
| `sfx_place_1`, `_2`, `_3` | A dot lands, at 0 ms. Red dots at normal speed; blue dots, the computer's included, at 85%, so they sound a little lower and the computer's move is heard. A stop plays take 1 at 70% speed, at full volume: the pen's full stop, lower and firmer | 100 to 150 ms | crisp, a full stop | half | `fx_pen_tap` |
| `sfx_ring_draw` | The capture ring is drawn, 150 to 550 ms. A big capture's ring (150 to 650 ms) plays it at 80% speed, which also lowers it | 400 ms | quick, sure stroke | full | `fx_pen_circle` |
| `sfx_ring_close` | The player's ring closes, at 550 ms (the medium vibration); any capture in a two-player game | 400 ms | bright, satisfying | full | code |
| `sfx_captured` | Instead of `sfx_ring_close`, when the computer captures the player's dots | 500 ms | "oh no", gentle, never mocking | full | code |
| `sfx_capture_big` | A big capture's burst, at 650 ms (the strong vibration and the shake) | 700 ms | a soft thump and a warm chord | full | code |
| `sfx_threat` | Threat rings draw in around one of the player's own groups, at 0 ms of the threat pulse. Not for the opponent's groups | 300 ms | a low double knock: "watch out" | full | code |
| `sfx_dots_low` | The player's dots-left count reaches 5 and turns Highlighter. Once per game | 200 ms | a soft low tick | half | code |
| `sfx_boss_turn` | The boss's countdown reaches its special turn (G-05) | 800 ms | cheeky, a little sneaky | full | code |

### Boosters

Each starts at 0 ms, when the player taps Confirm in the booster preview.

| Booster | What plays | Length | Volume |
| --- | --- | --- | --- |
| Wall | `sfx_ring_draw` at normal speed: the square being drawn | 400 ms | full |
| Hint | `sfx_ring_draw` twice at 160% speed, 250 ms apart: the point circled twice, lighter and higher | 500 ms | full |
| Bomb | `sfx_bomb`, made from `fx_book_drop`: the bomb drops at 0 ms and the thud lands at 150 ms, with the blast | 450 ms | full |
| Double dot | `sfx_double_dot` (code), as the "×2" chip grows in: two notes up, "again!" | 300 ms | full |
| Undo | `sfx_ring_draw` at 75% speed: one slow, low scrub as the turn is rubbed out. The booster flying back is silent | 530 ms | full |

### After a level and on the map

| Sound | When it plays | Length | Mood | Volume | Made from |
| --- | --- | --- | --- | --- | --- |
| `sfx_area_light` | End of game: each captured area lights up. Each area plays one note higher (D, E, G, A, then on up) | 300 ms | a counting-up recap | half | code |
| `sfx_win` | "You won!" writes in on the result note; the daily puzzle solved | 1.5 s | happy, short, not brassy | full | code |
| `sfx_lose` | The failure headline writes in | 1.2 s | kind, "nearly, try again" | full | code |
| `sfx_draw` | The draw headline writes in | 800 ms | even, neither up nor down | full | code |
| `sfx_star` | Each earned star is stamped (with its light vibration). Star 1 at normal speed, star 2 at 112% (one note up), star 3 at 150% (two notes up) | 400 ms | a soft click and a bell | full | code |
| `sfx_world_open` | A world opens, after its boss, a replay or an update ([motion.md](motion.md#a-world-opens)): from 300 ms of the page turn, once per world. Never for a locked world marked "new!" | 2 s | a rising run and a held chord: the biggest reward sound | full | code |
| `sfx_reward` | The chest opens; an item bought or earned in the Shop; the daily streak goes up; a rewarded ad's reward is given | 600 ms | sparkle and chord | full | code |

## Deliberate silences

These moments have no sound on purpose:

| Moment | Why silent |
| --- | --- |
| The preview ring, and drag's row and column guides | They would play on almost every tap. |
| Aiming Wall or Bomb by drag: the mark and guides following the finger, and lifting to choose the point | The booster's own sound plays on Confirm; choosing a point is not using it. |
| Chain lines growing | They grow with every dot; the dot's sound covers them. |
| The computer's ripples and edge marks | The blue dot's own sound announces the move. |
| The pen stroke under the name of the side to move, and between two people the loop round it | It moves every turn. |
| The cuts across captured dots, +N flying, the score swelling | The ring and its closing sound already make the capture heard. |
| The opponent's face changing | Faces have no voices. |
| Threat rings around the opponent's groups | Threats come often on a crowded board; only danger to the player's own dots is worth a sound. |
| The threat pulse's three beats, and faint rings | One sound as the rings draw in is enough. |
| The mission note's nudge at 3 dots left, and "Last dot!" | `sfx_dots_low` already warned once; a sound every turn near the end would nag. |
| The computer's count, at every number | Its own dot sound marks each of its turns. The count is for the player to read, not a warning, so `sfx_dots_low` is for the player's count only. |
| The out-of-dots note, and the tool bar leaving for it | The computer's last dots start a second later, each with its own sound. A sound for the note would crowd the player's last dot and the computer's first. |
| A tap where a dot cannot go | The tap simply does nothing; a buzz would scold. |
| A tap on a locked level, world or chest, and its lock note | The note answers the tap in words; a buzz would scold, as on the board. |
| The level opening | The level's music starting is enough. |
| The booster count dropping | The booster's own sound covers it. |
| Stop's note, its circles, the "stopped" chip and the collector's row | The stop's own sound marks the change. |
| Done | The areas lighting up start right after. |
| The tool bar and pause icon leaving at the end of a game | The areas lighting up start right after. |
| A star not earned | No sound for what was missed. |
| On the map: stars flying, the level's stop filling, the path inking in, the next level circled, "next!" | The map's music carries it; these play after every level. |
| On the map as it shows: the next level circled again and "next!" written again, the ready chest rattling, Today's puzzle lifting | They point the eye on almost every visit to the map; a sound each time would nag ([motion.md](motion.md#a-map-that-comes-alive), rule 8). |
| On the map when it sits still: the next level circled again after 6 s and 16 s | The player is resting or thinking; a sound would call them back too hard. |
| On the map: a doodle moving under a tap | Tapping the pictures is play, and it opens nothing; a sound would turn the map into a toy that beeps ([motion.md](motion.md#a-map-that-comes-alive), rule 8). |
| On the map: a doodle moving once as it scrolls into view | It plays on almost every scroll; a sound each time would nag. |
| Buttons, switches, and notes or cards sliding in and out | Interface sounds are what players find most annoying. |
| The update note arriving on the map and leaving | It is news the player may ignore, not a reward or a warning. It comes when the map is at rest, often just after the app opens, and the app often opens in public places. |
| The loading screen | The app often opens in public places. On the very first start the title page follows it, with sound: it is the game's opening, and Level 1's music would start at that moment anyway. |
| The title page of the first start: the squares drawn, the name growing, the line writing in, Level 1 fading in | The music and the capture's own sounds carry it. |
| Scrolling the map | It happens all the time. |
| A streak lost | No sound for a loss the player did not watch happen. |
| Google Play screens (purchase, ads, consent, the update question and the update's install page) | Not ours; they bring their own. |

## Check against the motion storyboard

Every moment on the [motion page](motion.md) has a sound or a deliberate silence:

| Motion moment | Sound |
| --- | --- |
| Drag's guides | silence |
| Aiming Wall or Bomb by drag | silence; the booster's sound on Confirm |
| Placing a dot | `sfx_place_*` at 0 ms; the preview silent |
| Chain lines | silence |
| The computer's move | `sfx_place_*` at 85% speed at 0 ms; ripples and edge marks silent |
| Capture | `sfx_ring_draw` 150 ms, `sfx_ring_close` or `sfx_captured` 550 ms; the cuts, +N and the score silent |
| Big capture | `sfx_ring_draw` at 80% speed 150 ms, `sfx_capture_big` 650 ms; the rest silent |
| Threat pulse | `sfx_threat` at 0 ms when the player's own group is in danger; otherwise, and the pulses, silent |
| Dots running out | `sfx_dots_low` at 5 left; the nudge and "Last dot!" silent; the computer's count silent |
| Out of dots | silent; then each of the computer's last dots as the computer's move, `sfx_place_*` at 85% speed, and its captures as usual |
| Wall | `sfx_ring_draw` |
| Hint | `sfx_ring_draw` twice at 160% speed |
| Bomb | `sfx_bomb`; a ring it breaks is taken back in silence |
| Double dot | `sfx_double_dot`, then `sfx_place_*` with each dot |
| Undo | `sfx_ring_draw` at 75% speed; a booster flying back silent |
| Stop and Done | `sfx_place_1` at 70% speed at the stop, for either side; Stop's note, the circles, the chip, the collector's row and Done silent |
| End of game | `sfx_area_light` for each area; the result note silent |
| Star reveal | `sfx_win`, `sfx_lose` or `sfx_draw` at 0 ms; `sfx_star` as each earned star lands |
| Level unlock | silent |
| A world opens | `sfx_world_open` from 300 ms of the page turn; it plays on under the title; the title and "new!" silent |
| The first start | `music_notebook` from 0 ms, on into Level 1 without a break; `sfx_place_*` at 550, 700, 850 and 1150 ms for the red dots, and at 85% speed at 300 ms for the blue one; `sfx_ring_draw` at 1300 ms, `sfx_ring_close` at 1700 ms; the rest silent |
| Level opening | silent |
| Notes and cards | silent |
| The update note | silent |
| Calls on arrival | silent |
| The nudge | silent |
| A doodle's move | silent |

If G-06 adds special points with their own animation, they need a row here too. Star chart and
Neon arcade check their own sounds against their motion sections
([Star chart](#star-chart), [Neon arcade](#neon-arcade)).

## In the app

The app plays each effect on its step of the motion storyboard, from the times the animations use
(`Cues` in `app/.../ui/motion/Cues.kt`). These rules decide when it may play at all:

- **Silence.** Nothing plays when the phone is in silent or vibrate mode, during a call, or once
  the game has left the screen (Home, another app, the screen turning off). The sound icon in
  Pause turns off the music and the effects together, whatever the volumes in Settings.
- **Volumes.** Music and effects each follow their slider in Settings; 50 sounds about half as
  loud as 100. The phone's volume keys set the game's volume.
- **Other apps.** If the player's own music or a podcast is playing when the game comes to the
  screen, it keeps playing and the game's music stays off until the game next comes to the
  screen; the effects still play. The same happens when another app takes the sound for good. A
  navigation voice lowers the music for a moment.
- **Headphones.** When the headphones come out, the music stops at once, so it never carries on
  out loud; it comes back the next time the game comes to the screen. The effects go on.
- **Fades.** A new screen's track fades in over 1 s while the one before fades out over 0.8 s. The
  track before stays paused, so going back to it carries on where it was. Leaving the screen, coming
  back, a change of volume, and the drop under the result's sounds each take 0.3 s.
- **The first start.** World 1's track starts with the title page and is Level 1's track too, so it
  runs on as the board fades in. A tap that skips the title stops its effects, not the music. With
  animations removed only the music plays.
- **Rules** keeps the music of where it was opened from: the map's, or the board's from Pause.
- **Removed animations.** With the phone's animations removed, the areas lighting up and the stars
  being stamped make no sound, since nothing moves; a new world's sound plays at once. Every other
  sound plays as usual.

Where the tables above leave a choice open, the app does this:

- A big capture plays `sfx_capture_big`, whoever captures.
- `sfx_boss_turn` plays 200 ms after the player's dot that brings the boss's turn of two dots.
- The daily streak's `sfx_reward` plays 1.5 s after `sfx_win`, once the win has played.
- The chest's `sfx_reward` plays as the player picks a reward.
- A rewarded ad's reward plays `sfx_reward` once, when the game comes back from a finished ad and
  the reward shows: "One Wall ready for your retry" on Result, or both choices marked Kept on the
  chest. An ad closed early or one that fails gives nothing and plays nothing.
- A cosmetic newly earned by a win's stars plays `sfx_reward` as its line shows on Result, after
  the last star lands.
- Each area of the end of the game plays one note higher than the one before, up to the D an
  octave above the first: the phone plays a sound at most twice as fast.

## The three source sounds

Three effects start from a real-sounding source: a pen tap, a pen drawing a circle and a soft
thud. Try Suno Sounds first, during the Suno Pro month. If Suno's version of a sound is not clean
after three tries, record that one sound with a phone instead.

| File to save | Becomes | Suno Sounds prompt (One Shot) | Phone fallback: what to record |
| --- | --- | --- | --- |
| `fx_pen_tap_1.wav`, `_2`, `_3` (three different versions) | `sfx_place_1` to `_3` | `A single ballpoint pen tip tapping once on a paper notebook page on a wooden table. Dry, close, quiet room, no reverb, no music.` | A ballpoint pen tip tapped once, firmly, on the page, like a full stop |
| `fx_pen_circle.wav` | `sfx_ring_draw` | `A ballpoint pen quickly drawing one small circle on paper in a single stroke, about half a second long. Dry, close, no music.` | A small circle, 2 cm across, drawn fast in one ballpoint stroke, in under half a second |
| `fx_book_drop.wav` | `sfx_bomb` | `A closed paperback book dropped flat onto a wooden table from a short height. One soft thud, dry, no music.` | A closed paperback dropped flat on the table from 10 cm |

### With Suno Sounds

1. In Suno, open **Create**, then **Sounds** (a beta mode; its place in the menu may move), and
   choose **One Shot**.
2. Paste the prompt exactly. Each generation gives two versions.
3. Keep a version only if it is the sound alone: no hiss, no echo, no music, no voice, and a clean,
   quick end. Generate again if not, up to three times.
4. Download each kept version as WAV and name it as in the table. For the pen tap, keep three
   versions that sound slightly different.
5. Add an entry for each to `audio_log.txt` (see [Choosing and saving](#choosing-and-saving)).

### With a phone

- A quiet room, windows shut, fans and music off, the phone in flight mode.
- A school notebook open on a wooden table; the phone on a folded cloth 20 to 30 cm away, its
  bottom edge (the microphone) towards the page.
- The recorder app at its best quality (Voice Memos on iPhone: Settings, Apps, Voice Memos, Audio
  Quality, Lossless).
- Start recording, stay silent for 2 seconds (Claude uses that to remove the room's hiss), make
  the sound 5 times about 1 second apart, and stop.
- Name the file as in the table without the number, for example `fx_pen_tap.m4a`. Claude cuts the
  takes and keeps the cleanest three of the pen tap.

## Sounds made in code

Claude makes these in V-08 with [`sound/make_effects.py`](sound/make_effects.py); the script is
their prompt. The sounds are:

- **mallet:** a soft felt mallet on a small metal bar: a pure tone with faint upper overtones,
  a 5 ms start and a smooth fade;
- **pluck:** a soft nylon string, warmer and shorter than the mallet;
- **wood:** a short, hollow knock with a little pitch;
- **thump:** a low, soft tone that falls quickly in pitch, felt more than heard.

Notes are named with their octave: D5 is the D above middle C (C4).

| Sound | Recipe | Length |
| --- | --- | --- |
| `sfx_ring_close` | Mallet D5, then A5 60 ms later | 400 ms |
| `sfx_captured` | Mallet A4, then E4 80 ms later, softer | 500 ms |
| `sfx_capture_big` | Thump, with a mallet and pluck chord D4, A4, E5 on it | 700 ms |
| `sfx_threat` | Wood G3 twice, 120 ms apart | 300 ms |
| `sfx_dots_low` | Wood D4, soft | 200 ms |
| `sfx_boss_turn` | Pluck D3 and G3 together, then a slow wobble in pitch | 800 ms |
| `sfx_double_dot` | Mallet D5, then D6 80 ms later | 300 ms |
| `sfx_area_light` | Mallet D5; the app plays it faster for each later area, one note of D, E, G, A higher | 300 ms |
| `sfx_win` | Mallet D5, G5, A5, D6, 120 ms apart, the last held, over a pluck chord D4, A4 | 1.5 s |
| `sfx_lose` | Mallet A4, G4, E4, 180 ms apart, the last soft | 1.2 s |
| `sfx_draw` | Mallet D5, then A4 | 800 ms |
| `sfx_star` | A short, soft paper click, then mallet D6 | 400 ms |
| `sfx_world_open` | Mallet D5, E5, G5, A5, D6, E6, 80 ms apart, then a pluck and mallet chord D4, A4, E5, held | 2 s |
| `sfx_reward` | Mallet A6, D7, E7, A7 within 150 ms, over a pluck chord D4, A4 | 600 ms |

## Board sounds of the other themes

[Star chart](theme-star-chart.md) and [Neon arcade](theme-neon-arcade.md) each bring their own
sounds for what happens on the board. Every other effect stays Notebook's in every theme.

### What a theme replaces

| Notebook's sound | In Star chart and Neon arcade | Why |
| --- | --- | --- |
| `sfx_place_1`, `_2`, `_3` | the theme's own | A piece lands on the board. |
| `sfx_ring_draw` | the theme's own | The ring is drawn on the board. The wall, hint and undo play it too, so all three follow the theme. |
| `sfx_ring_close` | the theme's own | The ring closes on the board. |
| `sfx_captured` | the theme's own | It plays in place of `sfx_ring_close`, at the same moment. |
| `sfx_capture_big` | the theme's own | The ring closes and the burst flies out on the board. |
| `sfx_threat` | the theme's own | The threat rings draw in on the board. |
| `sfx_bomb` | the theme's own | The bomb drops on the board. |
| `sfx_double_dot` | the theme's own | A booster: the other four boosters' sounds come from the theme, so this one does too. |
| `sfx_area_light` | the theme's own | The board's rings light up at the end of a game. |
| `sfx_dots_low` | Notebook's | The count is in the score row, not on the board. A quiet tick, heard once a game. |
| `sfx_boss_turn` | Notebook's | The boss is the same character in every theme, recoloured, not redrawn (theme pages, The faces). Its sound is its voice. |
| `sfx_win`, `sfx_lose`, `sfx_draw`, `sfx_star` | Notebook's | They play on the result note, which keeps Notebook's paper and tape in every theme. |
| `sfx_world_open`, `sfx_reward` | Notebook's | The map and the Shop are Notebook's in every theme (decision 0028). |

So each theme has 9 sounds of its own, in 11 files. Each file is named
`sfx_<theme>_<Notebook's name without sfx_>`, for example `sfx_star_chart_place_1`.

### Rules for a theme's sounds

The [rules for all sound](#rules-for-all-sound) hold. These come on top:

1. **Notebook's moments, lengths and volumes.** Each theme sound starts at the moment of the
   Notebook sound it replaces and lasts as long. It has the same "Volume" and the same loudness
   (-22 LUFS, rule 9). Only the file changes, so the app keeps every other rule.
2. **The same speeds.** The app plays a theme's file at the speeds Notebook's file gets: the dot at
   85% to 105% (rules 7 and 10), the ring at 75%, 80% and 160% (Boosters). Those speeds move a note
   off D, E, G and A. So the dot and the ring drawn have **no clear note**: a click, a slide or a
   hiss. `sfx_<theme>_area_light` is on D5, like Notebook's, so the app's speeds give D, E, G and
   A.
3. **Soft, as Notebook's.** Star chart's bells end inside Notebook's lengths. Neon arcade's synth
   tones are softened square waves, with no overtones above 4 times the note, never the raw beep
   of an old game console.
4. **Made in code.** Both themes are drawn in code from their theme pages, and their sounds are
   what code makes well: glass bells and synth tones. Every run of the script gives the same files.
   They need no Suno month and no new licence.

The building blocks below are described like Notebook's [sounds made in code](#sounds-made-in-code).
The script holds the exact values.

### Star chart

**Quiet glass and starlight.** A printed chart is drawn with a ruler, so its sounds are even and
clear. Small glass bells play where Notebook has felt mallets. Each star or comet lands with a
tiny glass tick, and the line ruled from star to star is an even, airy shimmer. Nothing thuds: the
big capture and the bomb have a soft, low swell.

- **glass:** a small glass bell, like a celesta: a clear tone with two faint overtones out of tune
  with it (2.76 and 5.40 times the note, as a struck bar has), a 2 ms start and a slow fade, about
  half as long again as the mallet's. A quieter second tone, 2 cents higher, makes it shimmer
  slowly, as a star twinkles. **Damped glass** fades in 50 ms, like a bell touched by a finger,
  and has no shimmer;
- **tick:** a tiny glass tick: a 1 ms click and four high overtones out of tune with each other,
  between 3 and 9 kHz, gone in about 40 ms. It has no clear note;
- **hush:** soft high noise between 2 and 8 kHz, like a breath, at one loudness all through;
- **swell:** a low, soft tone that swells in and fades away without falling in pitch: the chart's
  calm thump.

| File | Replaces | Recipe | Length | Volume |
| --- | --- | --- | --- | --- |
| `sfx_star_chart_place_1`, `_2`, `_3` | `sfx_place_*` | Tick; each take with its own four overtones | 120 ms | half |
| `sfx_star_chart_ring_draw` | `sfx_ring_draw` | Hush, with 8 faint ticks spread evenly over it, one every 47 ms: the line ruled at an even speed, stars twinkling along it | 400 ms | full |
| `sfx_star_chart_ring_close` | `sfx_ring_close` | Glass D6, then A6 60 ms later: Notebook's notes an octave higher, the closing star twinkling | 400 ms | full |
| `sfx_star_chart_captured` | `sfx_captured` | Glass A5, then E5 80 ms later, softer, both without the shimmer | 500 ms | full |
| `sfx_star_chart_capture_big` | `sfx_capture_big` | Swell D2, in over 15 ms, with a glass chord D5, A5, E6 on it, and 6 faint ticks from 30 to 250 ms as the burst flies out | 700 ms | full |
| `sfx_star_chart_threat` | `sfx_threat` | Damped glass G4 twice, 120 ms apart | 300 ms | full |
| `sfx_star_chart_bomb` | `sfx_bomb` | Silent for 150 ms while the bomb drops. Then a swell D2, in over 5 ms, a short puff of low hush (200 Hz to 2.5 kHz), and 6 ticks, each fainter, 50 ms apart, as the specks fly out | 450 ms | full |
| `sfx_star_chart_double_dot` | `sfx_double_dot` | Glass D5, then D6 80 ms later | 300 ms | full |
| `sfx_star_chart_area_light` | `sfx_area_light` | Glass D5; the app plays it faster for each later area, as Notebook's | 300 ms | half |

**Against the motion storyboard** ([Motion, Star chart](motion.md#star-chart)):

| Motion moment | Sound | In step with |
| --- | --- | --- |
| A star or comet lands | `sfx_star_chart_place_*` at 0 ms | the light vibration |
| Capture | `sfx_star_chart_ring_draw`, 150 to 550 ms | the line traced at an even speed: the hush keeps one loudness, as the line keeps one speed |
| | `sfx_star_chart_ring_close` or `_captured` at 550 ms | the closing star's twinkle and the medium vibration |
| Big capture | `sfx_star_chart_ring_draw` at 80% speed, 150 to 650 ms | the line traced star to star; at 80% it lasts 500 ms |
| | `sfx_star_chart_capture_big` at 650 ms | the closing star's twinkle, the strong vibration, the shake; its ticks fly out with the burst |
| Threat pulse | `sfx_star_chart_threat` at 0 ms | the threat rings drawing in |
| Bomb | `sfx_star_chart_bomb` at 0 ms; its swell at 150 ms | the blast and the strong vibration; its ticks with the twelve specks |
| Wall, hint, double dot, undo, end of game | as in Notebook's table, with the theme's files | |

### Neon arcade

**An arcade cabinet, turned down low.** Soft synth tones play where Notebook has felt mallets.
Each disc or triangle lands with a quick electric zap, and a tube being drawn is a rush of noise
that rises and falls with the stroke. A tube lights with a crackle and a note, and its flicker is
heard as a short drop in the sound.

- **blip:** a short synth tone: a square wave softened so it keeps only its overtones up to 4
  times the note, a 2 ms start and a quick fall;
- **zap:** a blip whose pitch slides down all through the sound, so it never settles on a note;
- **crackle:** a few tiny electric clicks at random moments, above 1.5 kHz, like a neon tube
  starting;
- **sub:** a low tone that falls quickly in pitch, from 110 Hz to 40 Hz, with a soft square edge:
  Notebook's thump, made electric;
- **flicker:** the sound drops to a seventh of its level for 40 ms, with 3 ms edges, in step with
  the tube's flicker.

| File | Replaces | Recipe | Length | Volume |
| --- | --- | --- | --- | --- |
| `sfx_neon_arcade_place_1`, `_2`, `_3` | `sfx_place_*` | Zap from 1.8, 1.6 or 1.4 kHz (one for each take) down to a quarter of that over the 120 ms, mostly gone within 50 ms, with two clicks of crackle at its start | 120 ms | half |
| `sfx_neon_arcade_ring_draw` | `sfx_ring_draw` | Noise through a soft filter that opens from 600 Hz to 3 kHz and closes again, getting louder as it opens: slow, fast, slow, as the tube is drawn | 400 ms | full |
| `sfx_neon_arcade_ring_close` | `sfx_ring_close` | Crackle in the first 30 ms; blip D5; blip A5 at 80 ms, as the light comes back for good; the flicker from 40 to 80 ms | 400 ms | full |
| `sfx_neon_arcade_captured` | `sfx_captured` | Blip A4, then E4 80 ms later, softer; the flicker from 40 to 80 ms | 500 ms | full |
| `sfx_neon_arcade_capture_big` | `sfx_capture_big` | Sub, with a blip chord D4, A4, E5 on it; crackle over the first 250 ms, with the sparks; the flicker from 40 to 80 ms | 700 ms | full |
| `sfx_neon_arcade_threat` | `sfx_threat` | Blip G3 twice, 120 ms apart, each gone in about 60 ms: Notebook's double knock as an arcade warning | 300 ms | full |
| `sfx_neon_arcade_bomb` | `sfx_bomb` | A quiet zap from 1.2 kHz down to 300 Hz while the bomb drops, 0 to 150 ms. At 150 ms a burst of noise whose filter closes from 4 kHz to 200 Hz over 300 ms, over a sub | 450 ms | full |
| `sfx_neon_arcade_double_dot` | `sfx_double_dot` | Blip D5, then D6 80 ms later | 300 ms | full |
| `sfx_neon_arcade_area_light` | `sfx_area_light` | Blip D5 that swells and fades over its 300 ms, brightest in the middle, as the tube thickens and thins; the app plays it faster for each later area | 300 ms | half |

**Against the motion storyboard** ([Motion, Neon arcade](motion.md#neon-arcade)):

| Motion moment | Sound | In step with |
| --- | --- | --- |
| A disc or triangle lands | `sfx_neon_arcade_place_*` at 0 ms | the light vibration; the glow growing in from 120 ms (dark version) is silent |
| Capture | `sfx_neon_arcade_ring_draw`, 150 to 550 ms | the tube drawn unlit, slow, fast, slow: the noise rises and falls with it |
| | `sfx_neon_arcade_ring_close` or `_captured` at 550 ms | the tube lighting up and the medium vibration; its flicker at 590 to 630 ms is 40 to 80 ms into the file; the crackle with the first sparks |
| Big capture | `sfx_neon_arcade_ring_draw` at 80% speed, 150 to 650 ms | the tube drawn unlit |
| | `sfx_neon_arcade_capture_big` at 650 ms | the tube lighting up, the strong vibration and the shake; its flicker at 690 to 730 ms; the crackle with the sparks and the burst |
| Threat pulse | `sfx_neon_arcade_threat` at 0 ms | the threat rings drawing in |
| Bomb | `sfx_neon_arcade_bomb` at 0 ms; its burst at 150 ms | the bomb growing in; then the blast and the strong vibration |
| Wall, hint, double dot, undo, end of game | as in Notebook's table, with the theme's files | |

## Music

All six tracks are instrumental. The four board tracks, one for each world, are bright and bouncy:
a steady groove at 100 to 120 BPM, a small band that sounds played by people, and a short melody
simple enough to hum. The melody comes in short phrases with gaps between them, so there is room
to think. They are playful but grown-up: music an adult would put on, never nursery music. They
have no build-up and no ending, so a level can start anywhere in the loop. Each world keeps its
colour: pencil and paper, a garden, the night sky, the sea.

The map track is warm and unhurried, and the boss track is cheeky tension. All six use warm,
played instruments (piano, bass, a real drum kit) and keys close to each other, so the music can
fade from the map into a level without a jolt.

| File to save | Plays on | Loop length | Key, speed | Mood |
| --- | --- | --- | --- | --- |
| `music_map.wav` | The map and everything over it: Level card, chest, Today's puzzle, 1 vs 1, Rules, Stats, Shop, Settings | 68 s | C major, 90 BPM | warm, playful, inviting |
| `music_notebook.wav` | Boards of World 1, the tutorial included, and the title page of the first start | 80 s | F major, 108 BPM | bright, bouncy jazz-pop, clever and cheerful |
| `music_garden.wav` | Boards of World 2 | 73 s | D major, 118 BPM | joyful, bouncy highlife-pop, sunny |
| `music_night_sky.wav` | Boards of World 3 | 84 s | D major, 100 BPM | smooth, playful jazz-funk, cool and curious |
| `music_sea.wav` | Boards of World 4 | 56 s | G major, 103 BPM | sunny, swaying calypso-pop |
| `music_boss.wav` | Boss levels, in any world | 41 s | D minor, 100 BPM | mischievous tension, never scary |

Each loop is a long stretch of its track that runs on smoothly into its own start, so the lengths
differ: Suno gives little control over how long a track is. The key and speed in the table are
the ones measured in the loop. Suno does not always keep the key a prompt asks for: Night Sky asked
for D dorian and came out in D major. Check the key of every new track: it must still contain D,
E, G and A (rule 5).

The daily puzzle and free play use the track of the world the player is in. Two-player games use
`music_notebook.wav`. Under `sfx_win`, `sfx_lose`, `sfx_draw` and `sfx_world_open` the music drops
to half its volume and comes back after.

### Size budget for a world track

Every new world brings its own board track, so each one has a budget (decision 0046):

| | Budget | The four board tracks today |
| --- | --- | --- |
| Longest loop | 90 s | 56 to 84 s |
| Largest file | 1.2 MB | 0.74 to 1.09 MB |
| All world tracks together | 12 MB | 3.87 MB |

Every loop is Ogg Vorbis at quality 3, about 100 to 110 kbit/s. The owner compared quality 1, 2
and 3 on a phone, through its speaker and through headphones, and kept 3. At quality 3 a minute of
loop is about 0.8 MB, so a busy track reaches 1.2 MB before 90 s: cut a shorter loop from it, and
keep the quality. Past 12 MB, later worlds' music moves to a Google Play asset pack that downloads
after install. The map and boss tracks have no budget: new worlds do not add more of them.

`make_music.py --check` fails a world track over 90 s or 1.2 MB, and fails when the world tracks
together pass 12 MB. A world track is any track except `music_map` and `music_boss`.

### What the board music takes from other games

These notes name games. The prompts never do ([Prompt rules](../assets.md#prompt-rules)).

- **Room to think comes from gaps, not from slowness.** The composers of Toem kept the music
  minimal, so players could "breathe". The old board tracks were slow and sparse, and sounded like a
  study playlist. The new ones keep the gaps (short phrases, few instruments) and drop the slowness.
- **Grown-ups and children like the same good music.** Writers on music for children's games say
  that children enjoy good music as much as adults do, and that grating music drives the parents
  away. The composer of Frog Detective says the music "shouldn't be in on the joke": it plays
  straight, and that is what makes the game fun.
- **What sounds childish:** a loop that repeats every 15 seconds, nursery-rhyme tunes, everything in
  C major, squeaky high tones, toy instruments, horns used as jokes, slide whistles, kazoo, cartoon
  effects. The board tracks avoid them: loops of a minute or more, keys other than C major, lead
  instruments in the middle range, and these words in the Exclude list. Ukulele with whistling is
  the sound of cheerful adverts, so both are excluded too.
- **What holds up when heard many times:** a join that is hard to hear, chords a little
  off-centre (the composer of Psychonauts), and some change inside the loop: the longer tracks of
  Candy Crush Soda Saga change mood before they loop. Long Suno tracks cut into long loops give
  this.
- **Genres that work:** real grooves played straight. Threes uses jazz piano and double bass, Duet
  electronic drums with wooden percussion. The new prompts use jazz-pop, light funk, bossa nova,
  highlife, retro synth-pop, surf-pop and calypso.
- **Speed:** no write-up gives one. 100 to 120 BPM is a walking-to-bouncy pace: faster than the old
  70 to 84, slower than dance music, so the beat never hurries the player.

### Before the first track or sound

1. **Subscribe to Suno Pro first.** Songs and sounds made on the free plan carry no commercial
   rights, and upgrading later does not change that.
2. On the same day, before generating, save Suno's terms and its "Does Suno own the music I make?"
   help page as PDF, named `suno-terms-YYYY-MM-DD.pdf` and `suno-ownership-YYYY-MM-DD.pdf` with
   that day's date. Save the whole page: scroll to the end first, or print it, so the copy does not
   stop after the first screen. They go in [`docs/licences/`](../licences/README.md). Check that
   they cover Sounds as well as songs; if they do not, record the three source sounds with the
   phone instead. The terms in force on 2026-11-09 do cover them
   ([Suno: Sounds as well as songs](../licences/README.md#suno-sounds-as-well-as-songs)).
3. Keep the receipt or a screenshot of the plan and its dates privately. It shows personal details,
   so it never enters the repository, which is public.

### Settings for every track

Every track is instrumental: music only, with no voice of any kind. Three things make sure of it:
the **Instrumental** switch, the first words of each prompt, and the Exclude list.

- **Custom** mode, model **v6**, the model for Pro subscribers. Not v6-mini (the free model) or
  v6-wild (built for exploring).
- **Max Mode**, if Suno offers it. Suno says it is best for tracks longer than two minutes and keeps
  the style steady through the whole track.
- **Instrumental: on.** Check it before every generation; it is the main guard against a voice.
  With it on, the lyrics box disappears or is ignored. If the switch is missing, type only
  `[Instrumental]` in the lyrics box. Never leave the lyrics box empty with the switch off: Suno
  may then add a voice of its own.
- **Style:** the track's prompt below, pasted exactly. Each starts with "Instrumental only, no
  vocals, no lyrics." The Style box takes up to 1,000 characters, and v6 reads it as plain
  sentences. A word in it is read as something to include, even after "no", so the prompts say
  what to play and the Exclude box says what to leave out. The opening words stay: the six V-09
  tracks had no voice with them.
- **Exclude**, for the map and boss tracks:

  ```
  vocals, lyrics, singing, rap, choir, humming, vocal chops, vocal samples, spoken word, EDM drop, heavy drums, distorted guitar, fade out
  ```

  The four board tracks use a longer list, with the words that make music childish or sleepy:

  ```
  vocals, lyrics, singing, rap, choir, humming, vocal chops, vocal samples, spoken word, EDM drop, heavy drums, distorted guitar, fade out, lullaby, nursery rhyme, cartoon, kazoo, toy piano, whistling, ukulele, ambient, lo-fi, build-up, outro
  ```

- **Variety: 0.** Suno says this keeps the Style text as written; above 0, Suno rewrites it.
- **Weirdness** about 25% and **Style influence** about 75% for the board tracks; the map and
  boss tracks were made at about 35% and 65%. These are a starting point, not a rule.
- **Title:** as given below. The title does not change the music.
- Never use Upload, Cover or Persona with anything that is not ours.

### The prompts

**`music_map.wav`**, title `Pinfold Map`

```
Instrumental only, no vocals, no lyrics. Warm, playful instrumental for a puzzle game's home screen. Felt piano melody, pizzicato strings, soft glockenspiel accents, upright bass, light brushed snare. Curious and inviting, like doodling in a notebook margin on a sunny afternoon. 90 BPM, C major, steady groove throughout, simple repeating phrases, gentle and uncluttered, no build-up, no ending.
```

The four board tracks each have a second prompt, **Alternative**. Try it if no version of the
first one is kept.

**`music_notebook.wav`**, title `Pinfold Notebook`. The loop in the game comes from the first
prompt.

```
Instrumental only, no vocals, no lyrics. Bright, bouncy jazz-pop for a clever puzzle game. Upright piano plays a catchy, simple melody in short phrases with space between them, warm electric piano chords, upright bass walking lightly, crisp drum kit with brushes and rim clicks, quick pizzicato strings like pencil strokes on paper. Playful but grown-up, smart and cheerful, a desk covered in sketches. 112 BPM, F major, steady groove from start to end, same energy all the way through, loops smoothly.
```

Alternative:

```
Instrumental only, no vocals, no lyrics. Light, playful funk-pop for a puzzle game. Choppy funky electric keyboard riff, muted clean electric guitar, vibraphone melody in short catchy phrases, bass guitar with a bouncy line, tight drum kit with finger snaps and a soft wood block like a pencil tapping. Witty and upbeat, grown-up fun, a notebook full of ideas. 108 BPM, A dorian, one tight groove from start to end, same energy all the way through, loops smoothly.
```

**`music_garden.wav`**, title `Pinfold Garden`. The loop in the game comes from the Alternative.

```
Instrumental only, no vocals, no lyrics. Sunny, bouncy acoustic pop with a light bossa nova lilt. Nylon-string guitar strumming a lively rhythm, marimba melody in short phrases, flute answering, warm bass, congas and shaker, light drum kit. A garden on a bright morning, bees busy, everything growing, cheerful and grown-up. 116 BPM, G major, steady groove from start to end, same energy all the way through, simple melody easy to hum, loops smoothly.
```

Alternative:

```
Instrumental only, no vocals, no lyrics. Joyful, bouncy highlife-pop. Two clean electric guitars weaving bright interlocking patterns, kalimba accents, round bass guitar, light drum kit with shakers and hand percussion, warm flute melody in short phrases. A garden in full sun, lively and green, playful but grown-up. 120 BPM, D major, one steady groove from start to end, same energy all the way through, loops smoothly.
```

**`music_night_sky.wav`**, title `Pinfold Night Sky`. The loop in the game comes from the
Alternative.

```
Instrumental only, no vocals, no lyrics. Sparkling, groovy retro synth-pop under a night sky. Twinkling synth arpeggios like stars, warm analog synth bass with a bouncy line, soft kick on every beat with hand claps, vibraphone and a soft synth lead playing a simple catchy melody in short phrases, wide shimmering pads. Wonder and fun at night, upbeat and wide awake, grown-up. 110 BPM, A minor, steady groove from start to end, same energy all the way through, loops smoothly.
```

Alternative:

```
Instrumental only, no vocals, no lyrics. Smooth, playful jazz-funk under the stars. Warm electric piano chords, vibraphone melody in short hummable phrases, round bass guitar, crisp drum kit with a relaxed backbeat, twinkling celesta accents, soft synth strings. Starry night, cool and curious, lively but unhurried. 100 BPM, D dorian, one steady groove from start to end, same energy all the way through, loops smoothly.
```

**`music_sea.wav`**, title `Pinfold Sea`. The loop in the game comes from the Alternative.

```
Instrumental only, no vocals, no lyrics. Breezy, upbeat surf-pop by the sea. Clean bright electric guitar with spring reverb playing a catchy melody in short phrases, strummed acoustic guitar, bouncy bass guitar, light drum kit with tambourine, vibraphone sparkles like sunlight on waves. Wind, salt and open water, fun and grown-up. 118 BPM, D major, steady rolling groove from start to end, same energy all the way through, loops smoothly.
```

Alternative:

```
Instrumental only, no vocals, no lyrics. Sunny, swaying calypso-pop. Steel pan melody in short catchy phrases, nylon-string guitar, warm bass guitar, congas and shaker, light drum kit, soft organ chords. A harbour on a bright afternoon, boats rocking, relaxed and cheerful, grown-up. 104 BPM, G major, one steady swaying groove from start to end, same energy all the way through, loops smoothly.
```

**`music_boss.wav`**, title `Pinfold Boss`

```
Instrumental only, no vocals, no lyrics. Playful, mischievous tension for a friendly boss battle in a puzzle game. Low pizzicato strings, staccato bassoon, ticking wood block, soft timpani hits, repeating piano pattern. Cheeky villain sneaking around, focused and a bit urgent but never scary or loud. 100 BPM, D minor, tight steady groove throughout, short repeating phrases, no ending.
```

### Choosing and saving

1. Generate 2 to 4 versions of each track. Keep the one with the steadiest middle: V-09 cuts the
   loop from the middle, so the start and the ending do not matter.
2. Reject any version with a voice anywhere in it, even a short "ooh", a hum or a whisper, and any
   version with a melody that sounds familiar. Listen to the whole track: a voice sometimes comes in
   only near the end.
3. Run the kept version through a song-recognition app (for example Shazam). A match means: reject
   it and generate again.
4. Download the kept version as MP3, and as WAV too if Suno offers it. Name it as in the table
   above, with `.mp3` for the MP3.
5. Add its entry to `audio_log.txt`, at the top of the folder. The three source sounds get entries
   too. If a prompt was changed, the log holds the prompt actually used, and that is the one that
   goes in the asset register.

```
music_map.wav
  made with: Suno song
  date: YYYY-MM-DD
  link: https://suno.com/song/...
  model: (the model name Suno showed)
  prompt changes: none
  Shazam: no match

fx_pen_tap_1.wav
  made with: Suno Sounds (or: phone recording)
  date: YYYY-MM-DD
  link: https://suno.com/song/...
  prompt changes: none
```

## Handing the files over

The files are kept outside this repository, in the private sources repository
(CLAUDE.md, "Source files"), committed and pushed as soon as they are kept:

```
~/school25-sources/pinfold/audio/
  audio_log.txt
  sounds/     fx_*.wav (Suno Sounds) or fx_*.m4a (phone)
  music/      music_*.wav or music_*.mp3, full length
  licences/   suno-terms-YYYY-MM-DD.pdf, suno-ownership-YYYY-MM-DD.pdf
```

This folder is the master copy. Only the finished, compressed files enter the repository: the
full-length tracks are large, and git would keep every version for ever. All 17 effects together
come to about 0.13 MB in the app; the six music loops to 5.3 MB, which the app ships as they
are. The board sounds of Star chart and Neon arcade add about 0.13 MB.

**For Star chart and Neon arcade the owner makes nothing.** All 22 files are made in code. The
owner's part is listening: Claude makes the files in V-26, and the owner hears them on a phone
from the `dots-debug-apk` that CI builds. If a sound needs changing, its recipe on this page
changes with it.

To bring them in, the owner starts a session with, for example, "Work on V-09, files in
~/school25-sources/pinfold/audio". In that session Claude cuts and converts the files, puts them in the app, adds
their rows to the [asset register](../assets.md) and the licence copies, and opens the pull
request. The owner listens and merges. V-08 does the same for the effects, and V-10 makes the app
play them.
