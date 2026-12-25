# School 25's studio mark

School 25 is the studio every game in the series is released under (decision 0052). Its mark is
one small drawing, the same file in every game. This page gives the mark, the brief, the drafts and
their prompts, and how the chosen draft became the final mark.

<img src="school25-mark.svg" alt="School 25's mark: the number 25, drawn by hand in thick rounded strokes, inside a rounded square drawn with one thick line" width="160">

## The mark

A hand-drawn 25 in a rounded square, like the number painted on a school's door: draft 2, the
owner's pick. It says the studio's name with no letters, and it is a sign, not a game: no board,
no pieces, no paper. The other drafts looked like an app's logo someone already has (the paper
plane) or not like a mark at all.

[`school25-mark.svg`](school25-mark.svg) is three pen strokes in one colour, `#1A1A1A`: the
square, the 2 and the 5, with round ends and corners. The view box is the mark's own box, 103.2
wide and 100 tall, so the mark is drawn at the height it is given. Each stroke follows the
draft's line; the square's corners keep the draft's small differences, so it still looks drawn
by hand. The digits are shapes, not a font.

| Size | Light paper | Dark paper |
| --- | --- | --- |
| 24 dp, the loading screen | Reads as a boxed 25; the square's line is about 2 dp | The same, in the game's light ink |
| 512 px, the developer page | [`school25-mark-512.png`](school25-mark-512.png): the mark 336 px tall on white | Not used: Google Play shows the icon as it is |

## Where the mark shows

| Where | Size | What it sits on |
| --- | --- | --- |
| Each game's loading screen | 24 dp tall | The game's own paper, light or dark |
| Google Play's developer page, as its icon | 512 x 512 px | A plain square, drawn into the PNG |

It never goes on a game's own icon, logo, store screenshots, feature graphic or video. Those
belong to the game (decision 0052).

**On the loading screen** the mark sits below the game's icon, name and tip, in the middle of the
screen's width. Today the tip's last line ends 56 dp above the bottom of the screen. The mark
takes the band under it: its bottom 16 dp above the bottom of the screen, its top 40 dp above it,
so 16 dp of paper separate it from the tip. It takes the tip's colour, so it stays quieter than
the game. Pinfold's screen is in [`LoadingScreen.kt`](../../../app/src/main/kotlin/io/github/pavelya/dots/ui/screen/LoadingScreen.kt)
and in the Loading frame of the [wireframes](../flows.md#wireframes).

## The brief

- **What it says.** A school, and the games played on paper at its desks: counting, keeping
  score, the bell for break. Friendly and plain, like a school's own sign, not a tech company's
  logo.
- **Reads at 24 dp.** At that size a line thinner than about 1.5 dp disappears, and so does any
  detail smaller than about 3 dp. Few shapes, thick lines, solid areas.
- **Reads at 512 px.** On the developer page the same drawing is big. It must still look finished
  there, not like a blown-up dot.
- **Fits a square.** The developer page crops to a square, and on the loading screen a mark much
  wider than it is tall would read as a line of text. Width at most twice the height.
- **One colour.** The final is one flat colour with no shading, so each game can tint it with its
  own ink, on light and dark paper. Holes in the shape are fine; a second colour is not.
- **Belongs to no game.** No game's paper (squared school paper, kraft), inks (red and blue,
  ember and moss), pieces (dots, stones), medium (ballpoint lines, spun thread) or fonts (Caveat,
  Nunito, Fraunces, Figtree).
- **Ours.** Every draft and the final are reverse-image-searched (prompt rule 4 in
  [`docs/assets.md`](../../assets.md)).

**What it must not look like:**

- Pinfold's icon or its ring: no loop or ring closed around a dot, no dots joined in a diamond, no
  folded page, no grid.
- Sixth Stone's world: no triangle, no stones, no thread.
- Any game's app icon, the series' or anyone else's. A studio mark that could be mistaken for a
  game would pull the store listing away from the game (decision 0051).
- A school's real crest or a sports badge: no shield with stripes, no laurels, no banner, no
  stars, no year.

**Colours for the drafts and the store icon.** Near-black ink `#1A1A1A` on plain white `#FFFFFF`.
Neither is any game's paper or ink. In the app the mark takes the game's own colour instead.

**The number.** "25" is the part of the name a drawing can carry. Drafts 2 and 5 ask for it. In
the final, the digits are drawn by hand as vector shapes, never set in a font, so the mark uses
no game's letters and needs no font licence.

## Drafts

Each prompt below goes into a **new** ChatGPT chat, pasted exactly as written. They follow the
prompt rules in [`docs/assets.md`](../../assets.md): no names, no uploads. Throw a picture away
if it shows letters, words, a logo, a signature or a known character. In drafts 2 and 5 the
digits 2 and 5 are asked for; any other letter or number means the picture is thrown away. If a
picture breaks a rule, ask ChatGPT for a new one (up to two more tries) and keep the best clean
one.

Save each picture as the PNG named under its prompt. Claude converts it to a 1024 px JPEG in
`drafts/` with the same name and the ending `.jpg`, and adds its row to the asset register. Each
draft gets a reverse image search with [Google Lens](https://lens.google.com) and
[TinEye](https://tineye.com); the result goes in its row.

**What the search checks.** A number in a box is a common picture, so the search always finds
many similar ones: other 25s on doors, badges and stickers. That is expected and doesn't fail the
draft. The draft fails if a result is the same drawing (the same digits in the same box, only
resized or recoloured), or if a studio, game or app already uses a boxed 25 as its mark.

All five prompts start with the same paragraph, so the drafts differ only in the idea. Only the
pick, draft 2, is kept in `drafts/`; the owner dropped the other four on sight, so they were never
added. Its full-size original is `school25/brand/studio-draft-2-full.png` in the private sources
repository (CLAUDE.md, "Source files").

### 1. Twenty-five strokes

Twenty-five as a score is kept on a desk: five groups of five tally strokes. No digits, and it
says counting and keeping score, which every paper game does.

File: `studio-draft-1.png`

```text
Square image. A small studio emblem, seen straight on, flat and simple: one bold mark in a single flat colour, near-black ink, on a plain pure white background. No other colours, no grey, no shading, no gradients, no shadow, no 3D, no gloss, no texture, no paper, no frame around the image. Few shapes, thick lines and solid areas, so the mark still reads when it is shown tiny, about the height of a line of text. The mark sits in the middle, with a wide empty white margin on every side. The lines look drawn by a confident hand: a little uneven, but clean and thick. The mark: five groups of tally marks, the way a score is kept on a school desk. Each group is four short upright strokes crossed by one diagonal stroke. The groups sit in two rows, three above and two below, centred, so the whole block is about as wide as it is tall. No text, letters, numbers, logos or signatures anywhere in the image.
```

### 2. The number on the door: the pick

<img src="drafts/studio-draft-2.jpg" alt="Draft 2: a thick hand-drawn 25 inside a rounded square, in black on white" width="240">

The number of the school, as it is painted on a school's door: a thick hand-drawn 25 inside a
plain rounded square.

File: `studio-draft-2.png`

```text
Square image. A small studio emblem, seen straight on, flat and simple: one bold mark in a single flat colour, near-black ink, on a plain pure white background. No other colours, no grey, no shading, no gradients, no shadow, no 3D, no gloss, no texture, no paper, no frame around the image. Few shapes, thick lines and solid areas, so the mark still reads when it is shown tiny, about the height of a line of text. The mark sits in the middle, with a wide empty white margin on every side. The lines look drawn by a confident hand: a little uneven, but clean and thick. The mark: a plain square with softly rounded corners, drawn as a thick outline, and inside it the number 25, drawn by hand in thick, rounded strokes that fill most of the square. Nothing else on or around the square: no banner, no stars, no stripes, no leaves. The only characters in the image are the two digits 2 and 5. No letters, words, logos or signatures anywhere in the image.
```

### 3. The bell for break

The school's hand bell, just rung: the moment play starts.

File: `studio-draft-3.png`

```text
Square image. A small studio emblem, seen straight on, flat and simple: one bold mark in a single flat colour, near-black ink, on a plain pure white background. No other colours, no grey, no shading, no gradients, no shadow, no 3D, no gloss, no texture, no paper, no frame around the image. Few shapes, thick lines and solid areas, so the mark still reads when it is shown tiny, about the height of a line of text. The mark sits in the middle, with a wide empty white margin on every side. The lines look drawn by a confident hand: a little uneven, but clean and thick. The mark: an old school hand bell seen from the side, a wide flared bell with a short round handle on top, drawn as one solid shape with a thin white gap between the handle and the bell. The bell tilts a little to one side, as if it has just been rung, with three short straight strokes beside its rim for the sound. No text, letters, numbers, logos or signatures anywhere in the image.
```

### 4. The paper plane

A paper plane folded from a page and thrown across the classroom: paper, play and school, with
no game's paper on it.

File: `studio-draft-4.png`

```text
Square image. A small studio emblem, seen straight on, flat and simple: one bold mark in a single flat colour, near-black ink, on a plain pure white background. No other colours, no grey, no shading, no gradients, no shadow, no 3D, no gloss, no texture, no paper, no frame around the image. Few shapes, thick lines and solid areas, so the mark still reads when it is shown tiny, about the height of a line of text. The mark sits in the middle, with a wide empty white margin on every side. The lines look drawn by a confident hand: a little uneven, but clean and thick. The mark: a folded paper plane seen from the side and a little above, flying up towards the top right corner, drawn as one solid shape with thin white gaps where its folds are. Behind it, three short straight dashes for its path, in a straight line. The path is straight: no loop, curl or circle. No lines or squares on the plane. No text, letters, numbers, logos or signatures anywhere in the image.
```

### 5. The slate

A small school slate with 25 written on it in chalk: a solid dark slate with the number left
white, so it stays one colour.

File: `studio-draft-5.png`

```text
Square image. A small studio emblem, seen straight on, flat and simple: one bold mark in a single flat colour, near-black ink, on a plain pure white background. No other colours, no grey, no shading, no gradients, no shadow, no 3D, no gloss, no texture, no paper, no frame around the image. Few shapes, thick lines and solid areas, so the mark still reads when it is shown tiny, about the height of a line of text. The mark sits in the middle, with a wide empty white margin on every side. The lines look drawn by a confident hand: a little uneven, but clean and thick. The mark: a small school slate, a rectangle a little wider than tall, filled solid with the ink colour, inside a thick frame of the same colour with a thin white gap between frame and slate. On the slate, the number 25 is written by hand in thick white strokes, as if in chalk, filling most of the slate. The only characters in the image are the two digits 2 and 5. No letters, words, logos or signatures anywhere in the image.
```

## From draft to mark

1. The owner picked draft 2.
2. Claude redrew it as three strokes in code: each stroke's line and width were fitted to the
   draft by laying the two on top of each other until 94% of their ink matched. The rest is the
   draft's wobble, left out on purpose. No pixels were traced.
3. The owner can open the SVG in [Inkscape](https://inkscape.org) and adjust it. A person
   finishes key art (prompt rule 5). After any change, render the PNG again:
   `rsvg-convert -h 336 school25-mark.svg`, then centre it on a white 512 px square.
4. The final is reverse-image-searched like the draft.
5. The loading screen with the mark, light and dark, is drawn at the app's own sizes on the
   [wireframe canvas](../flows.md#wireframes), at the end of the first row: "Loading with the
   mark" and "Loading with the mark, dark". The pictures below are the same drawing.

<img src="studio-loading-light.png" alt="The loading screen on light paper: the Pinfold icon and name in the middle, the tip near the bottom, and the small boxed 25 under it" width="180"> <img src="studio-loading-dark.png" alt="The same loading screen on dark paper, the boxed 25 in light grey under the tip" width="180">

## Files

| File | What it is |
| --- | --- |
| `docs/design/brand/drafts/studio-draft-2.jpg` | The picked ChatGPT draft. Reference only, never shipped. |
| `docs/design/brand/school25-mark.svg` | The mark's source: one colour, on a transparent square, so the app can tint it |
| `docs/design/brand/school25-mark-512.png` | Google Play's developer page icon: the mark in `#1A1A1A` on `#FFFFFF`, 512 x 512 px, the mark 336 px tall in the middle |
| `docs/design/brand/studio-loading-*.png` | The loading screen with the mark, light and dark: the frames A-60 builds from |

The mark enters the app with A-60 (the loading screen) and Google Play with R-23 (the developer
page). When the games split (F-26), this page and the mark's files stay in the core;
Pinfold's icon and logo move to Pinfold's own folder ([`shared-core.md`](../../series/shared-core.md)).
