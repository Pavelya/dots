# 0053: Each game invents its own Shop cosmetics

**Date:** 2026-12-10 · **Status:** accepted

## Context

Pinfold's Shop sells looks only (decision 0030): two board themes, Star chart and Neon arcade, at
$2.99, and two piece styles and two ring effects at $0.99 (`money.md`, `cosmetics.md`). A theme
sets the board's paper, grid, pieces, rings, fills and board sounds (decision 0028).

Each game of the series ships as its own app, and purchases never carry between games
(decision 0051). Sixth Stone launches with one look, Moss and Ember, and plans Shop themes for
after launch. Its `docs/design/worlds.md` leaves open "whether any are reused from other games of
the series". There were three ways to answer:

- **Per game.** Each game invents its own themes and other cosmetics.
- **Per game, ideas may be borrowed.** Each game owns its cosmetics, but a later game may redraw
  another game's idea under a new name and with its own colours.
- **A shared set.** A few theme ideas, such as Star chart and Neon arcade, are offered in every
  game under the same names and colours, drawn for each game's board.

The facts the comparison rests on:

- **What a theme costs.** Star chart and Neon arcade took 12 cards: their specifications (D-20,
  D-21), canvas frames (D-22), motion (D-23), board sounds (D-24, V-26), choosing a theme (D-25,
  A-23), the faces in each theme's inks (V-25), the build (V-13) and Neon arcade's light version
  (D-41, V-33). Each theme page describes Pinfold's board: pieces on points, rings, captured
  areas, sounds for Pinfold's board events, and Pinfold's cast redrawn in its inks.
- **Sixth Stone's board is different.** It has standing stones, lines spun between them, danger
  lines and closed triangles, with board sounds for those events (its `worlds.md`, "Board
  themes"). A theme idea borrowed from Pinfold would bring its name, its mood board and its
  colours, with part of their contrast checks. The shapes, motion, sounds and pictures would all be
  made again.
- **Sixth Stone's themes are cheap to make.** Its board is drawn in code, so a theme is "a list of
  colours, shapes and sound recipes" (its `worlds.md`, "Board themes").
- **Pinfold's listing shows its themes.** The description names "gold stars on a chart of the night
  sky, or neon light". Screenshot 6 and the video's seconds 36 to 43 show the board in Star chart
  and Neon arcade (`docs/store/README.md`).
- **Each game owns its paper and inks** (`shared-core.md`, "What the series shares and what each
  game owns"). A game ships as its own app only with its own look (decision 0051).

On 2026-12-10 the owner chose per game, for every kind of cosmetic.

## The comparison

| | Per game | Per game, ideas may be borrowed | A shared set |
| --- | --- | --- | --- |
| **The cost of a theme** | Each theme is made from nothing for its game's board. For Sixth Stone, a list of colours, shapes and sound recipes | As per game. A borrowed idea saves its mood board and a first palette | Saves the name, the mood board and the colours. The shapes, motion, sounds and pictures are made again for each board |
| **The core** | Holds how a theme is chosen, sold and earned. No game's theme is in it | As per game | Also holds the shared themes' names and colours. A change to one shared theme reaches every game, or the games drift apart |
| **Players who own several games** | Nothing to expect: each Shop has its own items | A player may recognise an idea, under another name | A player who bought Star chart in Pinfold sees it for sale again in Sixth Stone, and pays twice for what looks like one item |
| **How alike the games look** | Each game's boards look only like that game | Two games can show the same idea in different colours | The same paper and inks on both games' boards, and likely in both listings, since Pinfold's already shows its themes. Works against decision 0051's "own look" |
| **Names** | Each game names its own. Decision 0028's rule (no world and no theme share a name) holds inside each game | As per game | One list of names kept free in every game's worlds |

## Decision

**Every Shop cosmetic belongs to one game.** Each game invents its own board themes, piece styles
and ring or line effects: their ideas, names, colours, shapes and board sounds, made for its own
board. No cosmetic's name or colours appear in a second game, and a later game does not redraw
another game's cosmetic under a new name.

**Star chart and Neon arcade stay Pinfold's,** with Hearts and clubs, Flame and frost, Lasso and
Rubber stamp.

**The series shares how cosmetics work, not how they look.** The core holds the code that sells
and earns them, the bought-or-earned rule and the star counts, and the pages that choose them. It
also holds the money rules (decisions 0004 and 0030). Every cosmetic keeps the light and dark
versions, high contrast, sides told apart by shape and not by colour alone, and a colour-blindness
check. Each game sells and earns its own (decision 0051).

## Consequences

- No game's cosmetic is in the core. The core's theme list, `FaceInks` and `FacePicture` stop
  naming Pinfold's three themes (`shared-core.md`, "Every place Notebook is hard-coded today"),
  and each game gives its own list.
- Sixth Stone's Shop themes are its own ideas. Its `worlds.md`, decision 6 ("whether any are
  reused from other games of the series") is answered here. Its example under "Board themes", a
  star-chart theme with constellation lines, is ruled out.
- A new game's look, at its first card (the fit test and decision 0051's bar), covers only its
  launch look. Its Shop cosmetics come later, from its own ideas.
- Making a theme stays as costly per game as the game's board makes it. For Sixth Stone that is
  small, because its board is drawn in code.
- Reversing this means a new decision record. If two games ever shared a cosmetic, each would still
  sell it on its own.
