# 0045: Between two players, a loop round the side to move, no banner and no photo

**Date:** 2026-12-04 · **Status:** accepted

## Context

Two people can play on one phone or tablet. The game showed whose turn it was with a "Blue's turn"
banner after every move: a 64 dp band across the full width at 38% of the screen's height, for
1.2 s. Testers said it covered the board, worst on tablets and for players who move quickly. On a
phone it hid the top rows of the board. On a tablet held sideways it crossed the whole board.

The screen had a second, quieter problem. The taped photo above the board is meant for the
computer's face. Between two people it held Blue's piece on every turn, so the biggest mark above
the board said "Blue" even when Red was to move.

D-40 compared four options on a phone and a tablet: a pen loop round the side to move, a short
banner in the top row, ink strips along the screen's edges, and the banner only after a capture
or a stop. `game-screens.md`, "Whose turn between two players", gives the comparison.

## Decision

- **No banner.** Nothing is laid over the board at a change of turn, on any screen.
- **The loop.** Between two people, the side to move has its piece and name circled by a pen loop
  in its ink, in place of the stroke under the name. After a stop the loop goes round the side
  that collects. Against the computer, the stroke under the name stays.
- **No photo between two people.** The photo is only for the computer's face.
- **The board in the middle.** On a phone, Blue's line, the board and Red's line stay together and
  are centred between the top row and the tool bar. Stop and Done stay at the bottom.
- **TalkBack** hears one sentence at each change of turn: "Blue's turn", or "Blue collects".
- **Motion.** The loop is drawn in 300 ms, and with animations removed it appears at once. It
  makes no sound.

## Consequences

- A-46 builds it: it removes the banner and the two-player photo, draws the loop and centres the
  layout. `game-screens.md`, `flows.md`, `motion.md` and the `turn-*` canvas frames describe it.
- Against the computer, the game screen does not change.
- On a tablet held sideways the side lines sit in the screen's corners, far from the board. D-48
  looks at that layout.
- On a tall phone, the centred layout still leaves about 85 dp of paper above and below. G-46
  decides whether a taller board should fill that room with play.
