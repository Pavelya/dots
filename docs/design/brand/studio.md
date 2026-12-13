# School 25's studio mark

School 25 is the studio every game in the series is released under (decision 0052). Its mark is
one small drawing, the same file in every game. This page gives the brief, the drafts and their
prompts, and how the chosen draft becomes the final mark.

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

All five prompts start with the same paragraph, so the drafts differ only in the idea.

### 1. Twenty-five strokes

Twenty-five as a score is kept on a desk: five groups of five tally strokes. No digits, and it
says counting and keeping score, which every paper game does.

File: `studio-draft-1.png`

```text
Square image. A small studio emblem, seen straight on, flat and simple: one bold mark in a single flat colour, near-black ink, on a plain pure white background. No other colours, no grey, no shading, no gradients, no shadow, no 3D, no gloss, no texture, no paper, no frame around the image. Few shapes, thick lines and solid areas, so the mark still reads when it is shown tiny, about the height of a line of text. The mark sits in the middle, with a wide empty white margin on every side. The lines look drawn by a confident hand: a little uneven, but clean and thick. The mark: five groups of tally marks, the way a score is kept on a school desk. Each group is four short upright strokes crossed by one diagonal stroke. The groups sit in two rows, three above and two below, centred, so the whole block is about as wide as it is tall. No text, letters, numbers, logos or signatures anywhere in the image.
```

### 2. The number on the door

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

1. The owner picks one draft. It goes at the top of this page, with the reason.
2. Claude redraws it as a clean SVG: simple paths in one colour, no traced pixels, the digits
   drawn as shapes.
3. The owner opens the SVG in [Inkscape](https://inkscape.org), adjusts it, and saves the final.
   A person finishes key art (prompt rule 5).
4. The final is reverse-image-searched like the drafts.
5. Claude renders the 512 px PNG from it and adds the loading-screen frame, light and dark, to
   the wireframe canvas beside today's Loading frame.

## Files

| File | What it is |
| --- | --- |
| `docs/design/brand/drafts/studio-draft-*.jpg` | The ChatGPT drafts. Reference only, never shipped. |
| `docs/design/brand/school25-mark.svg` | The mark's source: one colour, on a transparent square, so the app can tint it |
| `docs/design/brand/school25-mark-512.png` | Google Play's developer page icon: the mark in `#1A1A1A` on `#FFFFFF`, 512 x 512 px |

The mark enters the app with A-60 (the loading screen) and Google Play with R-23 (the developer
page). When the games split (F-26), this page and the mark's files stay in the core;
Pinfold's icon and logo move to Pinfold's own folder ([`shared-core.md`](../../series/shared-core.md)).
