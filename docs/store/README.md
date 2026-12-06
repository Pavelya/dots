# Store listing

Everything Pinfold's Google Play listing holds, in English only (decision 0036): the text, the
images and their alt texts, the video, and where each goes in Play Console. Google's rules for
these assets: [preview assets](https://support.google.com/googleplay/android-developer/answer/9866151)
and the [metadata policy](https://support.google.com/googleplay/android-developer/answer/9898842).

<img src="feature-graphic.png" alt="The feature graphic" width="512">

<img src="screenshot-1.png" alt="Screenshot 1" width="120"> <img src="screenshot-2.png" alt="Screenshot 2" width="120"> <img src="screenshot-3.png" alt="Screenshot 3" width="120"> <img src="screenshot-4.png" alt="Screenshot 4" width="120"> <img src="screenshot-5.png" alt="Screenshot 5" width="120"> <img src="screenshot-6.png" alt="Screenshot 6" width="120"> <img src="screenshot-7.png" alt="Screenshot 7" width="120"> <img src="screenshot-8.png" alt="Screenshot 8" width="120">

## Rules the listing keeps

- **"dots" is a plain word.** "DOTS" is another company's game trademark (decision 0010). The
  listing says "dots" only for the pieces on the board, never as a name or a title.
- **No ranking, price or pressure words** anywhere: not "best", "#1", "top", "new", "free",
  "sale", and no calls to action such as "play now" or "download".
- **One message per place.** The short description, the feature graphic and the captions say
  different things, because Play may show them side by side.
- **The images show the game itself.** Every screenshot is the app's own screen, drawn by the
  screenshot tests. No phone frames, no prices on screen, captions under 20% of the image.

## Text

**App name** (30 characters at most): `Pinfold`

**Short description** (80 at most; this one is 75):

```text
Ring the other side's dots to capture them in a pen and paper strategy game
```

**Full description** (4,000 at most). Paste it as it is; Play keeps the blank lines.

```text
Pinfold is a strategy game born on squared school paper. Two sides take turns placing dots on the crossings of the grid. Close a ring around the other side's dots and they are yours. The side that captures more wins.

The rules take a minute to learn. Then every move is a choice: chase a capture, or close the gap before the other side closes it around you.

A campaign of 75 levels
Travel through four worlds: Countryside, Garden, Night sky and Sea. Each level has a mission and up to three stars to earn. A short tutorial teaches the rules as you play.

Bosses with their own rules
The Ink Bottle, the Mole, the Comet and the Kraken each break the rules in their own way: a double move every few turns, a head start, a round board, two dots every turn. A counter shows when the next trick comes.

Boosters for the tight spots
Wall, Hint, Bomb, Double dot and Undo. You earn them by playing, with stars, chests and the daily streak. They are never sold, and every level can be won without them.

A puzzle every day
One short puzzle a day, the same for everyone. Keep your streak going.

Play your way
Outside the campaign, take on the computer on a 12 x 12, 15 x 15 or 20 x 20 board, short, long or open-ended. Or pass the phone to a friend and play two players on one phone.

Three looks
Red and blue ink on a notebook page, gold stars on a chart of the night sky, or neon light. Each comes in light and dark, following your phone. Piece styles and ring effects change how your dots and rings look.

Fair by design
Everything the shop sells is a look: themes, piece styles and ring effects. Nothing you can buy helps you win, and every item can also be earned with the stars you collect. Ads appear only when you choose one for a reward, and saying no costs nothing.

Made for everyone
High-contrast pieces, round and diamond shapes for the two sides so colour is never the only clue, and settings for music, sounds and vibration.
```

**Contact details** (Store settings): the email the owner uses for Pinfold, and the website
`https://pavelya.github.io/dots/`.

**Category** (Store settings): app type **Game**, category **Board**. Pinfold is an abstract
strategy game for two sides on a grid, like Go; Board is where players look for that. **Tags**:
pick up to five from Play's list, for example *Abstract strategy*, *Board*, *Puzzle*,
*Single player*, *Offline* (only if the offline check below passes).

## Images

| Play Console field | File | Size |
| --- | --- | --- |
| App icon | [`docs/design/brand/pinfold-store-512.png`](../design/brand/pinfold-store-512.png) | 512 x 512, PNG with alpha |
| Feature graphic | [`feature-graphic.png`](feature-graphic.png) | 1024 x 500, PNG, no alpha |
| Phone screenshots, in this order | [`screenshot-1.png`](screenshot-1.png) to [`screenshot-8.png`](screenshot-8.png) | 1080 x 1920 (9:16), PNG, no alpha |

Eight portrait screenshots of 1080 x 1920 meet Play's bar for games to be promoted: at least
three 9:16 screenshots of at least 1080 x 1920 that show the game. The first three show play.

### Captions and alt texts

Play asks for an alt text for each image: 140 characters at most, not starting "image of" or
"photo of". Paste each one into the image's alt text field.

| Image | Caption | Game screen | Alt text |
| --- | --- | --- | --- |
| Feature graphic | Close a ring. Capture the dots. | `game_big_capture` (the board) | The name Pinfold in handwriting beside a taped notebook page where red rings have captured blue dots |
| 1 | Trap their dots in your ring | `game_big_capture` | A game in progress: two red rings have captured eight blue dots, and a worried blue ink blot says Ouch |
| 2 | Bosses that bend the rules | `game_kraken_attacks` | A boss level against the Kraken, an angry octopus, with the booster bar under the board |
| 3 | Boosters for the tight spots | `game_bomb_aimed` | A bomb booster aimed at the opponent's dots, with a Bomb it button under the board |
| 4 | 75 levels in four worlds | `map_world_3_page` | The Night sky world map: a dotted path of numbered levels with stars, a chest and a telescope |
| 5 | A fresh puzzle every day | `daily_board` | The daily puzzle on a small board: one red ring has captured a blue dot, with two moves left |
| 6 | Paper, stars or neon, light or dark | three `game_big_capture` themes | Three game screens side by side in the Star chart, Notebook dark and Neon arcade dark looks |
| 7 | Earn every look with stars | `shop_earn_only` | The shop's themes page, where each theme shows how many stars earn it |
| 8 | Or face a friend on one phone | `play_setup` | The game setup: board size, game length, and a choice of the computer or two players |

## Making the images again

The images are drawn by [`draw.py`](draw.py) from the screenshots CI records for the screenshot
tests (`app/src/test/screenshots/`, decision 0021), so they always show the app as it is. When the
app's look changes, record the screenshots (CLAUDE.md, "Recording screenshots"), then run from the
repository root:

```sh
python3 -m venv /tmp/pinfold-venv && /tmp/pinfold-venv/bin/pip install pillow
/tmp/pinfold-venv/bin/python docs/store/draw.py
```

The captions live in `draw.py` and in the table above; change both together. To show a different
screen, put another screenshot name in `SCREENS` in `draw.py`. Any name in
`app/src/test/screenshots/` works.

## The video

The store video is a landscape video of 78 seconds, 1920 x 1080, recorded from the game itself by a
test that plays real games frame by frame. It has no status bar and no fingers, and it plays as a
normal YouTube video, not as a Short.

<img src="video/proof-big-capture.gif" width="720" alt="Five seconds of the game held sideways under a blue band that says Trap their dots in your ring: the player's dot closes a red ring round seven blue dots, +7 and Seven at once! appear, the computer's face says Ouch!, and the computer answers">

### Google's and YouTube's rules

From [Play Console Help: preview assets](https://support.google.com/googleplay/android-developer/answer/9866151),
"Preview video":

- **Landscape or portrait.** "Both orientations are supported on the store listing page." Choose
  the one that best matches the app. A portrait video must not have black bars at its sides.
- **The first 30 seconds count.** The video may autoplay inline, muted, for up to 30 seconds. So
  keep it short, and add captions: most people see it without sound.
- **Real play, early.** At least 80% of the video shows the app as players use it, starting within
  the first 10 seconds. Title screens and logos are kept short.
- **No hands.** No people tapping a device, unless the game is played off the device.
- **On YouTube** the video is public or unlisted (never private), not age-restricted, embeddable,
  and has no ads (monetization off). Play takes one video's URL: no playlist, channel or time code.
- **For games** Play strongly recommends a video, and needs one to show the game in some places,
  such as the large video rows of recommended games.

From [YouTube Help: three-minute Shorts](https://support.google.com/youtube/answer/15424877):
an upload with a square or vertical frame, up to three minutes long, becomes a Short (uploads
since 15 October 2024). To keep a video out of Shorts, YouTube says to use a wider frame, such as
16:9. Play's help names no rule for Shorts either way.

**So the video is 16:9.** A short portrait video becomes a Short, which is what happened to
the first phone recording. A 16:9 video never does. The game has a real sideways layout (A-47):
the board in the middle at full height, the opponent at the left, the player and the boosters at
the right. So a 16:9 frame shows the game itself, with no bars. It runs 78 seconds, to show
longer play and every booster. Only its first 30 seconds autoplay, so those hold the strongest
moments; the rest plays for players who tap the video.

### How it is recorded

Three ways were compared. Each plays the same real games:

| | A. App frames in a test (chosen) | B. A scripted game on an emulator, `adb shell screenrecord` | C. A demo mode on a real phone, the phone's own recorder |
| --- | --- | --- | --- |
| Picture | The app's own drawing code, as in the store screenshots: the real fonts, rings, glow and faces, at exactly 1920 x 1080 | The emulator's; CI runners have no graphics chip, so it draws in software and can drop frames | The best: the phone's own screen |
| Status bar and fingers | None: only the app is drawn | Needs a debug switch for full screen, or Demo mode | Needs a debug switch for full screen and Demo mode; no fingers if the script plays |
| The same every run | Yes: fixed games, and the clock moves one frame at a time | No: it runs in real time, so frame timing varies | No, and each run needs the owner and the phone |
| Runs in CI | Yes, in the normal Linux runner | Possible: Linux runners can run an emulator, but it is slow to start and often flaky | No |
| A Bomb aimed by drag | Yes: the test's finger drags, and the guides draw | Yes, from a test | Needs the script |
| App code | None: a test only | A debug-only demo switch | A debug-only demo mode |
| Sound | None in the frames; music is added in the edit | None: `screenrecord` records no sound | The phone can record the game's sound |

**A gives the best picture for the least work,** and it is the only one that gives the same video
every time, so the video can be made again after the game changes.

**The recorder.** [`StoreVideoTest`](../../app/src/test/kotlin/io/github/pavelya/dots/ui/screen/StoreVideoTest.kt)
records the shots of the shot list below. Each shot is data, in
[`StoreVideoShots`](../../app/src/test/kotlin/io/github/pavelya/dots/ui/screen/StoreVideoShots.kt):
a recorded game as a `LevelRecord` line, the move the screen opens on, the theme, light or dark,
and the steps to play: drag a dot in, tap a booster, aim it by drag, tap the note's button, hold
for some milliseconds. The recorder opens the real game screen and view model in the middle of
the game and plays the steps frame by frame, as a person would. The computer replays its recorded
moves. After every turn the screen's position must be the engine's after the same moves, and a
capture of five dots or more by the player must play in full before the computer answers, or the
test fails. Each shot's frames go to `app/build/store-video/<shot>/`, with `shot.json` (the frame
count, and the frame each move starts on) and `timing.txt` (what happened on which frame).

<img src="video/proof-frames.png" width="720" alt="Nine frames. Top row: the same seven-dot capture with +7 and Seven at once! in Notebook, Star chart and Neon arcade dark. Middle row, Notebook, and bottom row, Neon arcade dark: the Bomb aimed at j4 with its plus and the Bomb it note, the blast, and the board after it">

**One command makes the video.** It records every shot and edits them, in CI:

```sh
gh workflow run store-video.yml --ref <branch>
gh run list --workflow store-video.yml --branch <branch> --limit 1     # the run's ID
gh run watch <run-id>
gh run download <run-id> -n store-video -D <folder>
```

The artifact holds `pinfold-store-video.mp4`, each shot's `timing.txt` and `shot.json`, and
`frames.sha256`, the hash of every frame: two runs of the same commit give the same hashes. The
run takes about 9 minutes. On a computer with the Android SDK, ffmpeg and rsvg-convert,
the same two steps are:

```sh
PINFOLD_VIDEO=1 ./gradlew :app:testDebugUnitTest --tests '*.StoreVideoTest' --rerun
python3 -m venv /tmp/pinfold-venv && /tmp/pinfold-venv/bin/pip install pillow
/tmp/pinfold-venv/bin/python docs/store/video/make.py     # app/build/store-video/pinfold-store-video.mp4
```

[`video/pinfold-store-video.mp4`](video/pinfold-store-video.mp4) is the video on Play and YouTube,
made this way: 77.6 seconds, 8 MB. When the game's look changes, make it again with the one
command, look at every shot, and replace the file.

How the recorder keeps each shot true to the game:

- **A booster is tapped once it can be used.** Its button does nothing while the computer's
  move is still playing out, so the recorder waits for the booster to be usable, frame by frame.
- **The Hint shows the record's hint.** The app's Hint may pick another good point, so the
  recorder hands the view model the hint the record holds.
- **A level ends as soon as its mission can no longer be met.** An Undo game must leave the level
  open after the computer's capture, or "Not this time" covers the board and there is nothing to
  undo.
- **Two clocks.** The game's own waits (the computer's 500 ms, the hold for a capture) run on the
  main thread's clock, not the screen's (A-37). Each frame moves the screen's clock on 32 ms and
  sets the main thread's clock to the same time. Two things in Robolectric moved the main thread's
  clock on by themselves, so that a tap on a button put it about 100 ms ahead. Its Choreographer
  moves the clock on by its frame delay, 15 ms, each time a redraw is asked for: once for each
  picture taken, and several times for a tap. And a framework animator, such as a button's ripple,
  runs to its end within one frame, moving the clock on by its whole length. The recorder sets the
  frame delay to 1 ms and makes those animators end at once (the game's own motion is Compose's,
  on the screen's clock, so it is unchanged). Pausing the Choreographer instead does not work:
  Compose's test waits for a Choreographer frame. Touches add no time of their own either: a drag's
  moves come at the frames' times, and a tap holds the finger down for three frames, where
  Compose's `performClick` would move the screen's clock on 16 ms between down and up. Now the main
  thread's clock is never ahead when a frame is taken.
- **Frame rate.** The screen's clock steps 16 ms, so the recorder takes a frame every 32 ms of the
  game's time. The edit plays each one as a frame of a 30-frame-a-second video: the game runs 4%
  slower than on a phone, and no frame is dropped or doubled.
- **The window** is a 1280 x 600 dp screen at 1.5 pixels per dp: 1920 x 900 for the game, under a
  180-pixel caption band, 16.7% of the height, the share the screenshots use.

### The shot list

Every shot is a real game: a `cli bench` stand-in (STRONG, or AVERAGE or WEAK where its line says
so; seeded `3000 + seed`) against the level's own computer (`level.computer(Random(4000 + seed))`).
Each is stored as a `LevelRecord` line, which replays to the same position every time. "Opens
after" is the move the screen opens on; the shot plays the moves after it. The captions are the
screenshot captions, except that each booster's shot names the booster and what it does, in the
words the game uses for it: the Boosters screen's line, or the line of the note that opens when
the booster is tapped. Shots next to each other overlap by their 0.4-second fade.

| Seconds | Shot | Game and moves | Caption |
| --- | --- | --- | --- |
| 0 to 13 | **Real play, then a big capture.** The player's g5 lights up a threat on three dots and the computer escapes at g4; f4 threatens four and it escapes at g3; then the player builds up and f2 closes a ring round seven dots, "+7 Seven at once!", and the face falls. | 2-18 seed 1, Notebook; opens after 18, plays moves 19 to 30 | Trap their dots in your ring |
| 12 to 22 | **A boss's turns.** The Kraken places two dots a turn; its first pair captures two of the player's dots. Three turns of play. | 4-20 seed 3, Neon arcade dark; opens after 6, plays moves 7 to 15 | Bosses that bend the rules |
| 22 to 28 | **Bomb.** Aimed by drag at j4: four dots go and two of the Kraken's captures come undone. The player plays on, and the Kraken answers with two dots. | The same game, moves 16 to 19 | Bomb removes the computer’s dots in a + |
| 28 to 37 | **Hint.** Two turns of play; then the player taps Hint and d2 is circled; the dot there captures twelve, "Twelve at once!". | 4-18 seed 1, Notebook; opens after 30, plays moves 31 to 37 | Hint shows your best move |
| 36 to 43 | **The same capture in two other looks.** The seven-dot ring closing, in Star chart, then Neon arcade dark. | 2-18 seed 1, moves 29 and 30, as the first shot | Paper, stars or neon, light or dark |
| 42 to 51 | **Double dot.** A turn of play; then two dots in one turn, g2 and h2, close a ring round eight, "Eight at once!", and the computer answers. | 4-12 seed 9, Star chart; opens after 26, shown from move 29 to 34 | Double dot places two dots this turn |
| 51 to 60 | **Wall.** The Mole threatens a ring round three of the player's dots at i6; the player walls i6 off, plays on and captures one. | 2-20 seed 5, Notebook; opens after 13, shown from the Mole's move 15 to move 20 | Wall blocks one empty point |
| 60 to 69 | **Undo.** The player's e4 lets the Mole close a ring round seven at h5, "Seven at once!"; its face asks "Take it back?". Undo rubs out e4 and the ring, and the player takes h5 first. | 2-20 seed 10, Notebook; opens after 30, shown from move 34 to 40 | Undo takes back your last dot |
| 69 to 76 | **"You won!" with three stars.** The player's f5 captures the marked dot, and the stars stamp in. | 1-10 seed 0, Notebook; opens after 2, plays moves 3 to 5 | 75 levels in four worlds |
| 76 to 78 | **The end card:** the Pinfold logo on notebook paper. | | |

The games, as `LevelRecord` lines, each up to the last move a shot plays or a little after:

```text
2-18 seed 1:            level/2 2-18 | i3 h4 k5 j3 j6 h5 j2 k3 k6 k2 k4 k1 h3 j1 e2 i2 h6 i1 g5 g4 f4 g3 h2 f3 g2 h1 l5 l4 f2 l3 c4 d5 e5 c3 c5 b4 b3 d2
4-20 seed 3, Bomb:      level/2 4-20 | h5 g10 h4 f9 g5 i6 i3 h6 f5 e4 e5 j3 d3 k4 b4 bomb:j4 i4 d6 j5 g4 f4 h3 g3 e3 h2 f3 g2 i2 e2 h1 g1 f2 f1 j6 c3 e1 i1 j3 j2
4-18 seed 1, AVERAGE:   level/2 4-18 | f4 i5 j6 k6 i6 l6 l5 j7 m6 i7 h6 i4 j3 h5 g5 i3 e3 g4 i2 h3 f3 j2 k3 h2 i1 g2 h1 f2 e1 e2 g1 c4 f1 d3 hint:d2 d2 c3 d1 c2 b3 c5 d6
4-12 seed 9:            level/2 4-12 | e3 f4 c5 f5 d6 e6 f6 g4 g5 g3 f3 h4 i4 h3 j3 i3 e7 g6 h5 f7 h6 i5 i6 k6 g7 f8 g8 e9 i2 f10 double-dot g2 h2 f9 c11 e8 h7 j6 j7
2-20 seed 5, AVERAGE:   level/2 2-20 | j2 i3 i4 k2 l3 i2 j1 h3 k1 h2 h4 l2 j5 i5 h5 wall:i6 k5 l4 j6 h6 k6 l5 m4
2-20 seed 10, WEAK:     level/2 2-20 | l4 k5 j5 l5 k6 l6 i5 i4 j6 k7 l7 l9 l8 m10 m6 k12 j11 j12 l12 l13 j10 k9 m12 k8 k13 j9 m11 j7 i6 i8 j8 i7 h7 h6 g6 e4 h5 undo h5 g8 f9 i9 d9 i10
1-10 seed 0:            level/2 1-10 | e5 g2 g3 e3 f5
```

In each booster game the stand-in and the computer chose every move except the booster and the
move that uses it: the hinted point, the Double dot's two points, and, after Undo, the point the
computer had used. Both sides play on from there. The Undo game uses the weak stand-in,
because only a weaker player gives the computer a ring of seven. In a level only the boosters it
allows can be used; 4-06, 4-12, 4-18 and 4-20 allow all five. The Hint shot needs the recorder to
show the hint the record holds (d2), since the app's hint may pick another good point.

The Bomb game is the seed-3 game with the Bomb played at move 16, and both sides playing on from
there. The Kraken plays two dots a turn, so its moves come in pairs (2 and 3, 5 and 6, 8 and 9).
The Mole plays two dots every fifth turn (moves 10 and 11 of seed 5; 32 and 33 of seed 10).
The shots are recorded with Threat highlights on (Settings), so the threat rings show. The map is
left out: it has no sideways layout, so it would stretch across a 16:9 frame. The game starts at
second 0 with no title card, because Google asks for real play early and short title screens.

### The edit

- **Shape:** 1920 x 1080, 30 frames a second, H.264 with AAC sound in an MP4, 78 seconds.
- **Captions:** Caveat Bold, paper white on the blue squared band of the screenshots, 180 pixels
  high at the top. Each shows for the length of its shot and fades in and out.
- **Music:** one of the game's own tracks (`app/src/main/assets/audio/`), the map's, looped,
  10 dB down, faded in and out. The video must also work muted, so the captions carry the message.
- **Joins:** 0.4-second fades between shots. A caption that changes within a shot fades out to
  the bare band and the new one fades in, 0.4 seconds in all, ending as the cue's move starts.
- **Tools:** [`video/make.py`](video/make.py), Python with Pillow, draws the bands and the end
  card, as `draw.py` does for the screenshots. ffmpeg places the bands, joins the shots and adds the
  music. Some ffmpeg builds (Homebrew's) cannot draw text (they have no `drawtext`), so the text is
  drawn as pictures. The edit takes about a minute.

`make.py` holds the order of the shots and their captions. A caption starts with its shot, or at
a cue the recorder wrote in the shot's `shot.json`, such as "move 16" for the Bomb. How long a
shot holds before and after its moves is set in `StoreVideoShots` (`lead` and `end`).

### Putting the video on YouTube and Play

1. **Upload** [`video/pinfold-store-video.mp4`](video/pinfold-store-video.mp4) to YouTube (the owner's channel). Visibility **Unlisted**. Audience: **No, it's not
   made for kids**. Show more > **Allow embedding** on. Monetization stays off (a new channel has
   none). No age restriction. YouTube shows it as a normal video, because it is 16:9.
2. **Paste** the video's plain URL (`https://www.youtube.com/watch?v=...`, no time or playlist
   part) into Play Console > Main store listing > Video.
3. The video's file has its row in the [asset register](../assets.md); the YouTube link needs none.

## Putting it in Play Console

1. Play Console > Pinfold > **Grow users > Store presence > Main store listing**. Paste the app
   name, short description and full description from above.
2. **Graphics:** upload the icon, the feature graphic and the eight screenshots in order, each
   with its alt text. Add the video URL once it exists. **Save**.
3. **Store settings** (same menu): app category and tags, then the contact email and website.
   **Save**.
4. **Preview on a phone.** Open the internal test's opt-in link on a tester's phone (Play
   Console > Test and release > Internal testing > Testers > Copy link) and tap through to Google
   Play: the listing there shows the text and images as players will see them. Check that each
   caption is readable at the phone's size.
5. **Offline check**, before choosing the *Offline* tag: put the phone in airplane mode, open
   Pinfold, play a campaign level, the daily puzzle and a free game.
