# 0048: Design work is drawn on Claude design canvases, not in Figma

**Date:** 2026-12-09 · **Status:** accepted

## Context

The plan named Figma (free plan, with Penpot as a fallback) for the canvas mock-ups (D-07) and the
clickable prototype (D-10), with a Figma account to hold the design files.

On 2026-11-08 the owner moved the wireframes (D-06) to a Claude design canvas, because the owner
does not use Figma. D-07 then drew its mock-ups on a second Claude design canvas, "Pinfold
canvas", and the design cards since have added their frames to one canvas or the other. D-10
closed on 2026-11-09 without a Figma prototype.

The two tools, for this project:

| | Claude design canvas | Figma |
| --- | --- | --- |
| Who makes and changes it | Claude, from a session, and the owner on claude.ai. The mock-ups come from one script, `docs/design/canvas/draw.py`, so a change is a change to the script, reviewed in a PR. | Only someone who works in Figma. The owner does not, and the sessions have no tool that edits Figma files. |
| How it opens | At its claude.ai link | In the Figma app or website |
| How the owner shares it | Shares the canvas on claude.ai; it is private until then | Shares the Figma file |
| How the images reach the repository | `draw.py` renders the same frames to PNGs in `docs/design/canvas/` | Exported by hand from Figma |

## Decision

- **Claude design canvases are the design tool:** the wireframes
  ([Pinfold wireframes](https://claude.ai/artifact/NpxuGodPYwFGjgB6kpipR4)), the mock-ups
  ([Pinfold canvas](https://claude.ai/artifact/GpJSNGSjeJGhZQCCojXNNj), drawn by `draw.py`), and a
  clickable prototype if one is ever made.
- **No Figma, no Penpot, no Figma account.**
- **The script is the source of the mock-ups.** Hand edits on the canvas do not flow back into
  `draw.py` or the PNGs, so changes go into the script, which then redraws the canvas and the PNGs.

## Consequences

- The tool and account tables in `docs/plan.md` and the tool table in the design investigation
  (`docs/design/investigation.md`, section 8) name the Claude design canvas and no Figma.
- D-10's card names the design canvas instead of the Figma app.
- New design cards keep adding frames to the two canvases and their PNGs to `docs/design/canvas/`.
- The canvases open only for people the owner shares them with. The PNGs in the repository are the
  public copy.
