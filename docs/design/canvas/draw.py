"""Draws the canvas mock-ups for docs/design/canvas/README.md.

Run from the repository root (needs Python 3 and Google Chrome, and a network connection for the
two Google Fonts):

    python3 docs/design/canvas/draw.py                  # the PNGs in docs/design/canvas/
    python3 docs/design/canvas/draw.py --canvas DIR     # also the design canvas files, in DIR/project/
    python3 docs/design/canvas/draw.py --only star-chart  # one theme: notebook, star-chart or neon-arcade
    python3 docs/design/canvas/draw.py --only cosmetics   # the piece styles, ring effects and Shop
    python3 docs/design/canvas/draw.py --only fit         # the face when the photo doesn't fit (D-34)
    python3 docs/design/canvas/draw.py --only count       # the computer's dots left (D-35)
    python3 docs/design/canvas/draw.py --only stars       # star targets and the star counter (D-44)
    python3 docs/design/canvas/draw.py --only level-note  # the level's rules during play (D-38) and the step that teaches them (D-45)
    python3 docs/design/canvas/draw.py --only turn        # whose turn between two players, phone and tablet (D-40)
    python3 docs/design/canvas/draw.py --only wide        # the board on a tablet or phone held sideways (D-48)
    python3 docs/design/canvas/draw.py --only sharp       # Neon arcade beside the other themes, and its options (D-41)
    python3 docs/design/canvas/draw.py --only update      # the note that says a new version is ready (D-36)
    python3 docs/design/canvas/draw.py --only licences    # the Licences page's notices from the libraries (A-61)

Every frame is 360 x 800 dp, the size of a common Android phone, or 320 x 568 dp for a small phone,
drawn in the light and the dark
version. The PNGs are 3 px per dp (1080 x 2400); the tablet frames, 1280 x 800 dp, are 2 px per dp. Every
colour and size comes from
docs/design/theme-notebook.md and docs/design/pieces.md. The game frames are drawn again in each
board theme, from docs/design/theme-star-chart.md and docs/design/theme-neon-arcade.md. Set CHROME to
use another Chrome binary.
"""

import base64
import math
import os
import random
import re
import subprocess
import sys
import tempfile

HERE = os.path.dirname(os.path.abspath(__file__))
CHROME = os.environ.get("CHROME", "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome")
W, H = 360, 800
SCALE = 3

FONTS = ("https://fonts.googleapis.com/css2?family=Caveat:wght@600;700"
         "&family=Nunito:wght@500;700;800&display=block")

THEMES = {
    "light": dict(paper="#FBF8F1", card="#FFFFFF", grid="#D3DFEE", red="#C0392B", blue="#1F4E9C",
                  red_wash="#F6DCD7", blue_wash="#DCE4F4", red_pale="#ECBEB7", blue_pale="#BCCBEA",
                  hi="#A86200", hi_faint="#E9C58F", pencil="#2E2E2E", graphite="#5E5A53",
                  margin="#EBB2AA", shadow="rgba(46,46,46,0.28)", scrim="rgba(46,46,46,0.45)"),
    "dark": dict(paper="#1C1B19", card="#272522", grid="#34383E", red="#FF9384", blue="#6B90E8",
                 red_wash="#3A2421", blue_wash="#1F2940", red_pale="#5E3834", blue_pale="#2F3F66",
                 hi="#F0B04A", hi_faint="#6E5428", pencil="#EDE8DF", graphite="#A8A399",
                 margin="#5A3531", shadow="rgba(0,0,0,0.6)", scrim="rgba(0,0,0,0.55)"),
}

# The board themes (decision 0028): Star chart (theme-star-chart.md) and Neon arcade
# (theme-neon-arcade.md). Each fills Notebook's roles with its own colours: red is gold or magenta,
# blue is ice or cyan, hi is Nova or Volt. Neon arcade's light version has no glow round its pieces and tubes
# (glow and ring_glow 0, D-41). Shadow and scrim stay Notebook's, the tape is the red
# side's pale colour, and style picks the board's shapes. Only the game screen takes a board theme:
# the map, its notes and the menus stay Notebook's in every theme.
BOARD_THEMES = {
    "star-chart": {
        "light": dict(THEMES["light"], style="star", paper="#F3F5FA", card="#FFFFFF", grid="#D2DAEA",
                      point="#8F9CBF", red="#9A5B00", blue="#0E5C85", red_wash="#F1E7D9", blue_wash="#DCE7F0",
                      red_pale="#E2CDAD", blue_pale="#B5CDE0", hi="#B8326E", hi_faint="#E6B3C9",
                      pencil="#1A2240", graphite="#525C78", margin="#D2DAEA", tape="#E2CDAD"),
        "dark": dict(THEMES["dark"], style="star", paper="#0F1733", card="#1A2448", grid="#26315C",
                     point="#4A5A8E", red="#F6CB6E", blue="#6DBAE6", red_wash="#2C2A3F", blue_wash="#152A4C",
                     red_pale="#6B5B45", blue_pale="#2D5678", hi="#FF8DB5", hi_faint="#6A3559",
                     pencil="#E6EAF7", graphite="#9CA8CA", margin="#26315C", tape="#6B5B45"),
    },
    "neon-arcade": {
        "light": dict(THEMES["light"], style="neon", paper="#F6F4FB", card="#FFFFFF", grid="#DCD6EB",
                      red="#C8106E", blue="#00778E", red_wash="#FADDEB", blue_wash="#D8F1F5",
                      red_pale="#F5B9D7", blue_pale="#A3DDE7", red_core="#E2559A", blue_core="#3AA2B6",
                      glow=0, ring_glow=0, hi="#9C5E00", hi_faint="#EBCB8E", pencil="#1B1730", graphite="#5A5574",
                      margin="#DCD6EB", tape="#F5B9D7"),
        # The computer's face in the dark: the body takes the light version's deeper cyan, so the white
        # eyes stand out, and its lines and shadow take the bright cyan (theme page, The faces).
        "dark": dict(THEMES["dark"], style="neon", paper="#0A0A12", card="#1A1730", grid="#2A2546",
                     red="#FF3D8B", blue="#26E5FF", red_wash="#3A1630", blue_wash="#0D3440",
                     red_pale="#6A1D4A", blue_pale="#0A4450", red_core="#FFC2DA", blue_core="#C4F8FF",
                     hi="#F5F23A", hi_faint="#5C5A1E", pencil="#F3F3FF", graphite="#A8A4CA",
                     margin="#2A2546", tape="#6A1D4A", face_body="#00778E", face_shadow="#26E5FF",
                     face_line="#26E5FF"),
    },
}

# Type styles from the theme page. Caveat only at 24 sp and above, never for numbers or buttons.
DISPLAY = "font-family: Caveat, cursive; font-weight: 700; font-size: 40px; line-height: 48px"
HEADLINE = "font-family: Caveat, cursive; font-weight: 600; font-size: 28px; line-height: 36px"
HAND24 = "font-family: Caveat, cursive; font-weight: 700; font-size: 24px; line-height: 28px"
TITLE = "font-weight: 700; font-size: 20px; line-height: 28px"
SCORE = "font-weight: 800; font-size: 24px; line-height: 28px; font-variant-numeric: tabular-nums"
BODY = "font-weight: 500; font-size: 16px; line-height: 24px"
LABEL = "font-weight: 700; font-size: 14px; line-height: 20px"
SMALL = "font-weight: 500; font-size: 12px; line-height: 16px"

BUTTON_SHAPE = "border-radius: 16px 20px 14px 22px / 20px 14px 22px 16px"


def f(v):
    return f"{v:.2f}".rstrip("0").rstrip(".")


def el(name, **a):
    """One SVG element with an explicit closing tag (the canvas format needs them)."""
    attrs = " ".join(f'{k.rstrip("_").replace("_", "-")}="{v}"' for k, v in a.items() if v is not None)
    return f"<{name} {attrs}></{name}>"


def svg(w, h, body, view=None, style="", label=None):
    a11y = f'role="img" aria-label="{label}"' if label else 'aria-hidden="true"'
    return (f'<svg width="{f(w)}" height="{f(h)}" viewBox="{view or f"0 0 {f(w)} {f(h)}"}" {a11y} '
            f'style="display: block; overflow: visible; {style}">{body}</svg>')


# ---------------------------------------------------------------- the game ----
# One game of Level 7 (Siege) on a 15 x 15 board. Red is the player and moves first; blue is the
# computer, six dots ahead. Each moment adds to the one before, so the frames tell one story.

def area(captor, ring, inside):
    return dict(captor=captor, ring=ring, inside=inside)


OPENING_RED = [(6, 7), (8, 7)]
OPENING_BLUE = [(7, 6), (7, 8), (4, 4), (10, 4), (4, 10), (10, 10), (2, 7), (12, 7)]

R1 = area("red", [(4, 9), (5, 10), (5, 11), (4, 12), (3, 11), (3, 10)], [(4, 10), (4, 11)])
B1 = area("blue", [(11, 2), (12, 3), (11, 4), (10, 3)], [(11, 3)])
BIG = area("red", [(4, 3), (5, 3), (6, 4), (6, 5), (6, 6), (5, 7), (4, 7), (3, 6), (3, 5), (3, 4)],
           [(4, 4), (5, 4), (4, 5), (5, 5), (4, 6), (5, 6)])
PAIR = [(8, 7), (9, 8)]
BLUE_ATTACK = [(8, 6), (9, 7), (10, 8), (8, 8), (7, 7)]  # (9, 9) would close it
CLUSTER = [(4, 4), (5, 4), (4, 5), (5, 5), (4, 6), (5, 6)]

THREAT_RED = OPENING_RED + R1["ring"] + [(11, 3), (9, 8)] + [p for p in BIG["ring"] if p != (5, 7)]
THREAT_BLUE = OPENING_BLUE + B1["ring"] + BLUE_ATTACK + CLUSTER[1:] + [(4, 11), (11, 11), (12, 12)]

POSITIONS = {
    "opening": dict(red=OPENING_RED, blue=OPENING_BLUE, areas=[], last=None),
    "threat": dict(red=THREAT_RED, blue=THREAT_BLUE, areas=[R1, B1], last=(7, 7),
                   near=PAIR + CLUSTER, closing=[((9, 9), "blue"), ((5, 7), "red")]),
    "big": dict(red=THREAT_RED + [(5, 7)], blue=THREAT_BLUE, areas=[R1, B1, BIG], last=(5, 7), burst=True),
    "win": dict(red=THREAT_RED + [(5, 7)], blue=THREAT_BLUE, areas=[R1, B1, BIG], last=(5, 7)),
    # Undo's preview, from the threat: your last dot (9, 8) and the computer's answer (7, 7), which put
    # your pair in danger, show pale in dashed rings. The pair's threat marks go; blue's six keep theirs.
    "undo": dict(red=[p for p in THREAT_RED if p != (9, 8)], blue=[p for p in THREAT_BLUE if p != (7, 7)],
                 areas=[R1, B1], last=None, near=CLUSTER, closing=[((5, 7), "red")],
                 ghosts=[((9, 8), "red"), ((7, 7), "blue")]),
    # Placing the first dot by drag (decision 0024): the finger is down at (10, 7); the preview's row and
    # column run out from its ring to the board's edges, under the pieces.
    "drag": dict(red=OPENING_RED, blue=OPENING_BLUE, areas=[], last=None, drag=((10, 7), "red")),
}

# Aiming a booster by drag (D-18), from the threat. The booster preview is open and the finger is down on
# a target; the guides run in Pencil from the booster's mark. Wall: on (9, 9), the point that would close
# blue's ring round your pair. Bomb: on (8, 7), where its plus takes four blue dots (motion.md, Boosters).
THREAT_MARKS = dict(near=PAIR + CLUSTER, closing=[((9, 9), "blue"), ((5, 7), "red")])
for _key, _aim in (("wall-aim", dict(booster="wall", point=(9, 9))), ("bomb-aim", dict(booster="bomb", point=(8, 7)))):
    POSITIONS[_key] = dict(red=THREAT_RED, blue=THREAT_BLUE, areas=[R1, B1], last=(7, 7), aim=_aim, **THREAT_MARKS)


# Holes, rocks and pearls (D-32), on Reef, level 4-18: a 14 x 14 board with open holes (decision 0034).
# The start comes from the level file, so the frames follow the level.
def level_map(name):
    path = os.path.join(HERE, "..", "..", "..", "engine", "src", "main", "resources", "levels", f"{name}.level")
    with open(path) as fh:
        lines = fh.read().splitlines()
    return [row for row in lines[lines.index("map:") + 1:] if row.strip()]


def marked(rows, ch):
    return [(x, y) for y, row in enumerate(rows) for x, c in enumerate(row) if c == ch]


REEF_MAP = level_map("4-18")
REEF_BOARD = dict(n=len(REEF_MAP), holes=marked(REEF_MAP, "-"), rocks=marked(REEF_MAP, "#"), pearls=marked(REEF_MAP, "+"))
POSITIONS["reef-start"] = dict(red=marked(REEF_MAP, "R"), blue=marked(REEF_MAP, "B"), areas=[], last=None, **REEF_BOARD)
# Mid-game, red to move, 11 dots placed by each side. Red's ring at the top right goes round the open hole
# and the blue dot beside it; its small ring in the middle took a blue dot on a pearl, which counts 2. Blue's
# ring on the left goes over a rock. A red dot sits live on a pearl. Red leads 3 to 1.
REEF_R1 = area("red", [(10, 2), (11, 1), (12, 2), (12, 3), (11, 4), (10, 3)], [(11, 3)])
REEF_R2 = area("red", [(8, 4), (9, 5), (8, 6), (7, 5)], [(8, 5)])
REEF_B1 = area("blue", [(2, 6), (3, 6), (4, 7), (3, 8), (2, 8), (1, 7)], [(3, 7)])
POSITIONS["reef"] = dict(
    red=marked(REEF_MAP, "R") + [(10, 2), (11, 1), (12, 2), (12, 3), (11, 4), (8, 4), (9, 5), (8, 6), (7, 5), (5, 8), (3, 7)],
    blue=marked(REEF_MAP, "B") + [(11, 3), (8, 5), (2, 6), (3, 6), (4, 7), (3, 8), (2, 8), (1, 7), (7, 4), (5, 7), (12, 4)],
    areas=[REEF_R1, REEF_R2, REEF_B1], last=(12, 4), **REEF_BOARD)


# Rocky Shore, 4-6 (D-33): World 4's first whole game, every booster, rocks and pearls but no holes.
ROCKY_MAP = level_map("4-06")
POSITIONS["rocky-shore"] = dict(red=marked(ROCKY_MAP, "R"), blue=marked(ROCKY_MAP, "B"), areas=[], last=None,
                                n=len(ROCKY_MAP), holes=marked(ROCKY_MAP, "-"), rocks=marked(ROCKY_MAP, "#"),
                                pearls=marked(ROCKY_MAP, "+"))
FIVE_BOOSTERS = (("Wall", "wall", 1), ("Hint", "hint", 1), ("Bomb", "bomb", 1), ("Double dot", None, 1), ("Undo", "undo", 1))


# Free play and two players in an open-ended game (decision 0025, D-16): one position on a 15 x 15 board.
# Red leads 4 to 1. Straight chains join its two rings to the top and right edges, a chain runs straight
# in from the left edge, and one group of three in the lower middle is not joined to the edge. After a
# stop, only such dots can still be captured (open_dots).
FREE_R1 = area("red", [(6, 3), (7, 4), (6, 5), (5, 4)], [(6, 4)])
FREE_R2 = area("red", [(9, 9), (10, 8), (11, 8), (12, 9), (11, 10), (10, 11), (9, 10)], [(10, 9), (11, 9), (10, 10)])
FREE_B1 = area("blue", [(2, 3), (3, 4), (2, 5), (1, 4)], [(2, 4)])
FREE_RED = (FREE_R1["ring"] + [(6, 2), (6, 1), (6, 0)] + FREE_R2["ring"] + [(13, 9), (14, 9)] +
            [(0, 7), (1, 7), (2, 7), (3, 7)] + [(5, 11), (6, 11), (6, 12)] + [(2, 4)])
FREE_BLUE = (FREE_B1["ring"] + [(0, 4)] + [(6, 4), (10, 9), (11, 9), (10, 10)] + [(4, 11), (7, 11), (6, 13)] +
             [(8, 14), (8, 13), (9, 12)] + [(9, 5), (10, 4), (11, 3), (12, 3), (13, 2), (14, 2)] +
             [(3, 9), (4, 6), (8, 7), (7, 8)])
FREE = dict(red=FREE_RED, blue=FREE_BLUE, areas=[FREE_R1, FREE_R2, FREE_B1], last=(7, 11))


def open_dots(pos, side):
    """side's live dots that can still be captured after a stop, by the engine's test (Grounding.exposed):
    a dot is safe only when a chain joins it to the edge, stepping up, down, left or right through side's
    live dots and the points inside any capture. A diagonal step does not count: the enemy can close its
    own diagonal step through the same spot."""
    dead = {p for a in pos["areas"] for p in a["inside"]}
    live = set(pos[side]) - dead
    links = live | dead
    stack = [p for p in links if p[0] in (0, 14) or p[1] in (0, 14)]
    reached = set(stack)
    while stack:
        x, y = stack.pop()
        for q in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)):
            if q in links and q not in reached:
                reached.add(q)
                stack.append(q)
    return sorted(live - reached)


def swapped(pos, drop=()):
    """The same position with the sides swapped and mirrored left to right; drop leaves out some of the
    dots that were red."""
    m = lambda p: (14 - p[0], p[1])  # noqa: E731
    return dict(red=[m(p) for p in pos["blue"]], blue=[m(p) for p in pos["red"] if p not in drop],
                areas=[area("blue" if a["captor"] == "red" else "red", [m(p) for p in a["ring"]],
                            [m(p) for p in a["inside"]]) for a in pos["areas"]],
                last=m(pos["last"]))


# The computer leads 4 to 1 and has only two open dots, so it stops: even if the player captured both, it
# would still win (SearchAi.shouldStop).
FREE_COMPUTER = swapped(FREE, drop=[(6, 12)])
POSITIONS["free"] = FREE
POSITIONS["free-stop"] = dict(FREE, open=open_dots(FREE, "red"))
POSITIONS["free-computer-stops"] = dict(FREE_COMPUTER, open=open_dots(FREE_COMPUTER, "blue"))
POSITIONS["two-done"] = dict(FREE, open=open_dots(FREE, "red"), last=(8, 7))
assert len(POSITIONS["free-stop"]["open"]) == 3 and len(POSITIONS["free-computer-stops"]["open"]) == 2


def plus_of(p):
    """The bomb's plus: the point and its four neighbours on the board, centre first."""
    x, y = p
    return [q for q in ((x, y), (x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)) if 0 <= q[0] < 15 and 0 <= q[1] < 15]


def aim_targets(pos):
    """The points the open booster may be aimed at (the engine's rules): for a wall every empty point,
    for a bomb every point whose plus holds a live blue dot."""
    taken = set(pos["red"]) | set(pos["blue"])
    captured = {p for a in pos["areas"] for p in a["inside"]}
    live_blue = set(pos["blue"]) - captured
    points = [(x, y) for y in range(15) for x in range(15)]
    if pos["aim"]["booster"] == "wall":
        return [p for p in points if p not in taken and p not in captured]
    return [p for p in points if any(q in live_blue for q in plus_of(p))]


def aim_hits(pos):
    """The blue dots the bomb would take: the live ones in its plus."""
    if not pos["aim"]["point"]:
        return []
    captured = {p for a in pos["areas"] for p in a["inside"]}
    return [q for q in plus_of(pos["aim"]["point"]) if q in pos["blue"] and q not in captured]


def aim_reach(pos, sp):
    """How far from the aimed point each guide starts (left, right, up, down): at the wall's square,
    0.35 of the spacing out, or past the bomb's plus, at the outer edge of its last ring."""
    if pos["aim"]["booster"] == "wall":
        return (0.35 * sp,) * 4
    plus = set(plus_of(pos["aim"]["point"]))
    x, y = pos["aim"]["point"]
    return tuple((1.46 if q in plus else 0.46) * sp for q in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)))


def aim_under(t, pos, c, sp):
    """The marks of a booster preview that lie under the links and guides: the bomb's plus on its wash,
    the targets (small dots in the pale ink of the side to move) and the wall's dashed square."""
    out = []
    aim = pos["aim"]
    if aim["booster"] == "bomb" and aim["point"]:
        for q in plus_of(aim["point"]):
            x, y = c(q)
            out.append(el("circle", cx=f(x), cy=f(y), r=f(0.46 * sp), fill=t["red_wash"]))
    for q in aim_targets(pos):
        if aim["booster"] == "wall" and q == aim["point"]:
            continue
        x, y = c(q)
        out.append(el("circle", cx=f(x), cy=f(y), r=f(0.1 * sp), fill=t["red_pale"]))
    if aim["booster"] == "wall" and aim["point"]:
        out.append(wall_mark(t, *c(aim["point"]), sp, dashed=True))
    return "".join(out)


def aim_over(t, pos, c, sp):
    """The bomb's plus rings, dashed in the ink of the side to move, over the threat rings."""
    if pos["aim"]["booster"] != "bomb" or not pos["aim"]["point"]:
        return ""
    out = []
    for q in plus_of(pos["aim"]["point"]):
        x, y = c(q)
        out.append(el("circle", cx=f(x), cy=f(y), r=f(0.46 * sp), fill="none", stroke=t["red"], stroke_width=1.5,
                      stroke_dasharray="3 3"))
    return "".join(out)


def wall_mark(t, x, y, sp, dashed=False):
    """The wall's mark: a square, 0.7 of the spacing, in Pencil, hatched with five Graphite lines; in the
    booster preview its outline is dashed (motion.md, Boosters: Wall)."""
    h = 0.35 * sp
    w = max(0.075 * sp, 1.5)
    out = []
    for k in range(1, 6):  # rising lines, evenly across the square's diagonal
        d = 4 * h * k / 6
        x1, y1 = x - h + max(0, d - 2 * h), y - h + min(d, 2 * h)
        x2, y2 = x - h + min(d, 2 * h), y - h + max(0, d - 2 * h)
        out.append(el("line", x1=f(x1), y1=f(y1), x2=f(x2), y2=f(y2), stroke=t["graphite"], stroke_width=f(w * 0.6)))
    out.append(el("rect", x=f(x - h), y=f(y - h), width=f(2 * h), height=f(2 * h), fill="none", stroke=t["pencil"],
                  stroke_width=f(w), stroke_dasharray="3 2" if dashed else None))
    return "".join(out)


def pearl_mark(t, x, y, sp, worth=True):
    """A pearl, the mark of a bonus point: a circle in Pencil, 0.7 of the spacing across, in the wall's line, with
    what it is worth inside (rocks-and-pearls.md, "The pearl shows its 2"): a 2 in Nunito 800, Graphite, its font
    0.42 of the spacing (10 dp at 24 dp), centred on the point. Without worth, a pearl under a piece or out of play,
    the circle alone. The level card's small picture keeps the circle with a short Graphite shine inside its upper
    left, 0.2 of the spacing from the point, from 195° to 255° (shine), as no digit can be read there."""
    r, s = 0.35 * sp, 0.2 * sp
    w = max(0.075 * sp, 1.5)
    circle = el("circle", cx=f(x), cy=f(y), r=f(r), fill="none", stroke=t["pencil"], stroke_width=f(w))
    if worth == "shine":
        a, b = math.radians(195), math.radians(255)
        shine = f"M{f(x + s * math.cos(a))} {f(y + s * math.sin(a))} A{f(s)} {f(s)} 0 0 1 {f(x + s * math.cos(b))} {f(y + s * math.sin(b))}"
        return circle + el("path", d=shine, fill="none", stroke=t["graphite"], stroke_width=f(w * 0.8), stroke_linecap="round")
    if not worth:
        return circle
    return (circle + f'<text x="{f(x)}" y="{f(y + 0.15 * sp)}" text-anchor="middle" font-family="Nunito, sans-serif" '
            f'font-weight="800" font-size="{f(0.42 * sp)}" fill="{t["graphite"]}">2</text>')


def inside_ring(p, ring):
    """Whether point p lies inside the ring's polygon (not on it): an empty point in a captured area."""
    x, y = p
    if p in ring:
        return False
    odd = False
    for (x1, y1), (x2, y2) in zip(ring, ring[1:] + ring[:1]):
        if (y1 > y) != (y2 > y) and x < x1 + (y - y1) * (x2 - x1) / (y2 - y1):
            odd = not odd
    return odd


def holed_grid(t, pos, c, n, line=1.0, edge=1.5):
    """The grid lines between the board's points. A hole has no point, so no line reaches it, and a line
    is drawn in the edge's width where a square beside it is not inside the board: round the outline and
    round each hole inside it (theme-notebook.md, Holes, rocks and pearls)."""
    holes = set(pos.get("holes", ()))
    point = lambda x, y: 0 <= x < n and 0 <= y < n and (x, y) not in holes  # noqa: E731
    inside = lambda x, y: point(x, y) and point(x + 1, y) and point(x, y + 1) and point(x + 1, y + 1)  # noqa: E731
    out = []

    def runs(count, drawn, inner, draw):
        i = 0
        while i < count:
            if not drawn(i):
                i += 1
                continue
            kind, j = inner(i), i + 1
            while j < count and drawn(j) and inner(j) == kind:
                j += 1
            draw(i, j, kind)
            i = j

    def line_el(a, b, inner):
        (x1, y1), (x2, y2) = c(a), c(b)
        return el("line", x1=f(x1), y1=f(y1), x2=f(x2), y2=f(y2), stroke=t["grid"], stroke_width=f(line if inner else edge))

    for i in range(n):  # column i, then row i
        runs(n - 1, lambda y: point(i, y) and point(i, y + 1), lambda y: inside(i - 1, y) and inside(i, y),
             lambda a, b, k: out.append(line_el((i, a), (i, b), k)))
        runs(n - 1, lambda x: point(x, i) and point(x + 1, i), lambda x: inside(x, i - 1) and inside(x, i),
             lambda a, b, k: out.append(line_el((a, i), (b, i), k)))
    return out

DRAG_DASH = (4, 3)  # drag's guides: dashes and gaps along each arm, dp


def guide_arms(x, y, sp, size, q=1.0, reach=None):
    """Drag's guides: four arms from the preview ring (0.45 of the spacing from the point) out to the
    board's outermost grid lines. q (0 to 1) is how far they have been drawn out from the ring. While a
    booster is aimed, reach gives where each arm starts instead (left, right, up, down); an arm whose
    start lies past the board's edge is not drawn."""
    lo, hi = sp / 2, size - sp / 2
    rl, rr, ru, rd = reach or (0.45 * sp,) * 4
    arms = [(x - rl, y, lo, y), (x + rr, y, hi, y), (x, y - ru, x, lo), (x, y + rd, x, hi)]
    return [(a, b, a + (c - a) * q, b + (d - b) * q) for a, b, c, d in arms
            if (c - a) * (c - x) + (d - b) * (d - y) > 0]


def guides(t, side, x, y, sp, size, q=1.0, reach=None):
    """Drag's guides in the ink of the side to move (or in Pencil while a booster is aimed: side "pencil"):
    1.5 dp, dashed, each arm's dashes starting at the ring, or at the booster's mark."""
    return "".join(el("line", x1=f(a), y1=f(b), x2=f(c), y2=f(d), stroke=t[side], stroke_width=1.5,
                      stroke_dasharray=f"{DRAG_DASH[0]} {DRAG_DASH[1]}")
                   for a, b, c, d in guide_arms(x, y, sp, size, q, reach) if abs(c - a) + abs(d - b) > 0.1)


def preview(t, side, x, y, sp, dot):
    """The preview: the moving side's piece in its pale colour inside a ring in its ink (pieces.md)."""
    if side == "red":
        piece = el("circle", cx=f(x), cy=f(y), r=f(dot / 2), fill=t["red_pale"])
    else:
        h = dot * 7 / 12
        piece = el("path", d=f"M{f(x)} {f(y - h)}L{f(x + h)} {f(y)}L{f(x)} {f(y + h)}L{f(x - h)} {f(y)}Z",
                   fill=t["blue_pale"])
    return piece + el("circle", cx=f(x), cy=f(y), r=f(0.45 * sp), fill="none", stroke=t[side], stroke_width=2)


def bowed_controls(points, seed):
    """Each side of a pen-stroke ring: (start, the quadratic's control point, end, width at 2 dp)."""
    rnd = random.Random(seed)
    out = []
    n = len(points)
    for i in range(n):
        (x1, y1), (x2, y2) = points[i], points[(i + 1) % n]
        length = math.hypot(x2 - x1, y2 - y1)
        nx, ny = -(y2 - y1) / length, (x2 - x1) / length
        k = rnd.uniform(-0.4, 0.4) * 2
        q = ((x1 + x2) / 2 + nx * k, (y1 + y2) / 2 + ny * k)
        out.append(((x1, y1), q, (x2, y2), 2 * (1 + rnd.uniform(-0.15, 0.15))))
    return out


def bowed_segments(points, seed):
    """The ring as a pen stroke: each side bows by up to 0.4 dp and varies in width by up to 15%."""
    segs, path = [], []
    for i, ((x1, y1), (qx, qy), (x2, y2), w) in enumerate(bowed_controls(points, seed)):
        segs.append((f"M{f(x1)} {f(y1)} Q{f(qx)} {f(qy)} {f(x2)} {f(y2)}", w))
        path.append((f"M{f(x1)} {f(y1)} " if i == 0 else "") + f"Q{f(qx)} {f(qy)} {f(x2)} {f(y2)}")
    return segs, " ".join(path) + " Z"


def board_svg(t, key, uid, size=360, sp=24.0, mini=False, links=False):
    """The board of moment key. Links between touching dots of one side are drawn only when links is
    True: the player turns them on in Settings, and they are off by default."""
    pos = POSITIONS[key]
    c = lambda p: (sp / 2 + p[0] * sp, sp / 2 + p[1] * sp)  # noqa: E731
    dot = min(20.0, max(9.0, sp / 2)) if not mini else sp * 0.62
    ring_w = 1 if mini else 1
    captured = {p for a in pos["areas"] for p in a["inside"]}
    defs, washes, rings = [], [], []
    for i, a in enumerate(pos["areas"]):
        pts = [c(p) for p in a["ring"]]
        segs, outline = bowed_segments(pts, seed=str(a["ring"][0]))
        wash, pale = t[a["captor"] + "_wash"], t[a["captor"] + "_pale"]
        angle = -45 if a["captor"] == "red" else 45
        pid = f"h{uid}{i}"
        defs.append(f'<pattern id="{pid}" width="5" height="5" patternUnits="userSpaceOnUse" '
                    f'patternTransform="rotate({angle})">' + el("rect", width=5, height=5, fill=wash) +
                    el("line", x1=0, y1=2.5, x2=5, y2=2.5, stroke=pale, stroke_width=1) + "</pattern>")
        washes.append(el("path", d=outline, fill=f"url(#{pid})"))
        for d, w in segs:
            rings.append(el("path", d=d, fill="none", stroke=t[a["captor"]], stroke_width=f(w * ring_w if not mini else 1),
                            stroke_linecap="round"))
    grid = []
    for i in range(15):
        edge = i in (0, 14)
        x = sp / 2 + i * sp
        sw = (1.5 if edge else 1) if not mini else (0.75 if edge else 0.5)
        grid.append(el("line", x1=f(x), y1=f(sp / 2), x2=f(x), y2=f(size - sp / 2), stroke=t["grid"], stroke_width=sw))
        grid.append(el("line", x1=f(sp / 2), y1=f(x), x2=f(size - sp / 2), y2=f(x), stroke=t["grid"], stroke_width=sw))
    link_lines = []
    if links and not mini:
        for side in ("red", "blue"):
            live = sorted(p for p in pos[side] if p not in captured)
            for i, p in enumerate(live):
                for q in live[i + 1:]:
                    if max(abs(p[0] - q[0]), abs(p[1] - q[1])) == 1:
                        (x1, y1), (x2, y2) = c(p), c(q)
                        link_lines.append(el("line", x1=f(x1), y1=f(y1), x2=f(x2), y2=f(y2),
                                        stroke=t[side + "_pale"], stroke_width=1.5, stroke_linecap="round"))
    drag = []
    if pos.get("drag"):
        p, side = pos["drag"]
        drag.append(guides(t, side, *c(p), sp, size))
    aim = pos.get("aim")
    under = aim_under(t, pos, c, sp) if aim else ""
    if aim:
        drag.append(guides(t, "pencil", *c(aim["point"]), sp, size, reach=aim_reach(pos, sp)))
    marks = []
    for p in pos.get("near", []):
        x, y = c(p)
        marks.append(el("circle", cx=f(x), cy=f(y), r=f(0.42 * sp), fill="none", stroke=t["hi"], stroke_width=2))
    for p in pos.get("open", []):
        # After a stop (or on Stop's note): the stopper's dots not joined to the edge, in a dashed Highlighter ring.
        x, y = c(p)
        marks.append(el("circle", cx=f(x), cy=f(y), r=f(0.42 * sp), fill="none", stroke=t["hi"], stroke_width=1.5,
                        stroke_dasharray="3 2.5"))
    if aim:
        marks.append(aim_over(t, pos, c, sp))
    hits = aim_hits(pos) if aim and aim["booster"] == "bomb" else []
    pieces = []
    for side in ("red", "blue"):
        for p in pos[side]:
            x, y = c(p)
            if side == "red":
                pieces.append(el("circle", cx=f(x), cy=f(y), r=f(dot / 2), fill=t["red"]))
            else:
                # The bomb's hits show in Blue pale: its plus rings already mark them.
                h = dot * 7 / 12
                pieces.append(el("path", d=f"M{f(x)} {f(y - h)}L{f(x + h)} {f(y)}L{f(x)} {f(y + h)}L{f(x - h)} {f(y)}Z",
                                 fill=t["blue_pale"] if p in hits else t["blue"]))
            if p in captured and not mini:
                L = dot * 0.75 / math.sqrt(2)
                if side == "red":  # captured by blue: the cut falls to the right
                    d, col = f"M{f(x - L)} {f(y - L)}L{f(x + L)} {f(y + L)}", t["blue_wash"]
                else:
                    d, col = f"M{f(x - L)} {f(y + L)}L{f(x + L)} {f(y - L)}", t["red_wash"]
                pieces.append(el("path", d=d, stroke=col, stroke_width=f(dot / 6), fill="none"))
            if p == pos["last"] and not mini and p not in hits:
                pieces.append(el("circle", cx=f(x), cy=f(y), r=f(dot * 0.15), fill=t["paper"]))
    for p, side in pos.get("ghosts", []):
        # Undo's preview: the piece in its pale colour inside a dashed Graphite ring (nothing see-through).
        x, y = c(p)
        if side == "red":
            pieces.append(el("circle", cx=f(x), cy=f(y), r=f(dot / 2), fill=t["red_pale"]))
        else:
            h = dot * 7 / 12
            pieces.append(el("path", d=f"M{f(x)} {f(y - h)}L{f(x + h)} {f(y)}L{f(x)} {f(y + h)}L{f(x - h)} {f(y)}Z",
                             fill=t["blue_pale"]))
        pieces.append(el("circle", cx=f(x), cy=f(y), r=f(0.45 * sp), fill="none", stroke=t["graphite"],
                         stroke_width=1.5, stroke_dasharray="3 3"))
    for p, side in pos.get("closing", []):
        x, y = c(p)
        pieces.append(el("circle", cx=f(x), cy=f(y), r=f(sp / 6), fill="none", stroke=t[side], stroke_width=1.5))
    if pos.get("drag"):
        p, side = pos["drag"]
        pieces.append(preview(t, side, *c(p), sp, dot))
    if pos.get("burst") and not mini:
        pieces.extend(burst(t, pos, c))
    body = (f"<defs>{''.join(defs)}</defs>" + el("rect", width=size, height=size, fill=t["paper"]) +
            "".join(washes) + "".join(grid) + under + "".join(link_lines) + "".join(drag) + "".join(rings) + "".join(marks) +
            "".join(pieces))
    return svg(size, size, body, label=None if mini else "The board, 15 by 15 points")


def burst(t, pos, c):
    """The big capture's burst: short strokes in the captor's ink round the six, never across a piece."""
    out = []
    cx, cy = c((4.5, 5))
    for k in range(14):
        a = k * 2 * math.pi / 14 + 0.2
        r1, r2 = (64, 78) if k % 2 else (66, 74)
        ends = [(cx + math.cos(a) * r * 1.0, cy + math.sin(a) * r * 1.1) for r in (r1, (r1 + r2) / 2, r2)]
        if any(math.hypot(ex - c(p)[0], ey - c(p)[1]) < 12 for ex, ey in ends for p in pos["red"] + pos["blue"]):
            continue  # a stroke never crosses a piece
        out.append(el("line", x1=f(cx + math.cos(a) * r1), y1=f(cy + math.sin(a) * r1 * 1.1),
                      x2=f(cx + math.cos(a) * r2), y2=f(cy + math.sin(a) * r2 * 1.1),
                      stroke=t["red"], stroke_width=2.5, stroke_linecap="round"))
    return out


# ------------------------------------------------------- the board themes ----
# Star chart and Neon arcade draw the same position with their own pieces, rings and areas. Every
# size and the drawing order come from their theme pages; "contrast" is high-contrast pieces.

STAR_ACROSS, STAR_INNER = 1.4, 0.55              # star: points' circle in dot sizes; inner corners' share
HEAD_ACROSS, TAIL_LEAVES = 0.75, 70              # comet: head in dot sizes; where the tail leaves it, degrees
MIDDLE_STREAK, SIDE_STREAK, STREAK_SPREAD = 1.4, 1.05, 0.3
NOTCH, NOTCH_SPREAD = 0.65, 0.11
TRIANGLE_REACH = 0.66                            # triangle: corners from its centre, in dot sizes
GLOW, CORE, BAND, HATCH = 1.5, 1 / 3, 1.5, 6     # dp, share of the ring, dp, dp


def theme_dot(sp, contrast=False):
    return min(24.0, max(9.0, sp * 0.6)) if contrast else min(20.0, max(9.0, sp / 2))


def theme_ring(sp):
    return min(3.0, max(1.5, sp / 12))


def poly(pts):
    return "M" + " L".join(f"{f(x)} {f(y)}" for x, y in pts) + " Z"


# ------------------------------------------- piece styles and ring effects ----
# The cosmetics of docs/design/cosmetics.md (D-29). A piece style changes only the pieces and a ring
# effect only the rings, inside any theme and drawn with its inks. t["pieces"] and t["rings"] name
# them; without them a theme draws its own. Shapes are in dot sizes, centred on the point, y down.

def wound(pts):
    """pts turned one way round, so that overlapping parts of one piece add up (nonzero fill)."""
    area2 = sum(x1 * y2 - x2 * y1 for (x1, y1), (x2, y2) in zip(pts, pts[1:] + pts[:1]))
    return pts if area2 > 0 else pts[::-1]


def circle_pts(cx, cy, r, n=32):
    return [(cx + r * math.cos(2 * math.pi * k / n), cy + r * math.sin(2 * math.pi * k / n)) for k in range(n)]


def capsule_pts(angle, reach, width, n=10, start=None):
    """A bar with round ends at angle degrees: through the centre, its tips reach from it; or from start
    (x, y), reaching that far."""
    a, r = math.radians(angle), width / 2
    ux, uy, nx, ny = math.cos(a), math.sin(a), -math.sin(a), math.cos(a)
    if start is not None:
        mx, my = start[0] + ux * reach / 2, start[1] + uy * reach / 2
        return [(mx + px, my + py) for px, py in capsule_pts(angle, reach / 2, width, n)]
    out = []
    for end in (1, -1):
        cx, cy = ux * (reach - r) * end, uy * (reach - r) * end
        for k in range(n + 1):
            b = math.pi * k / n
            out.append((cx + (nx * math.cos(b) + ux * math.sin(b)) * r * end,
                        cy + (ny * math.cos(b) + uy * math.sin(b)) * r * end))
    return out


def cubic_pts(p0, c1, c2, p1, n=12):
    return [tuple((1 - s) ** 3 * a + 3 * (1 - s) ** 2 * s * b + 3 * (1 - s) * s ** 2 * c + s ** 3 * e
                  for a, b, c, e in zip(p0, c1, c2, p1)) for s in (k / n for k in range(n))]


HEART_AREA, HEART_N = 0.80, 64      # heart: area in square dot sizes; points round the curve


def heart_shape():
    """The heart x = 16 sin^3 t, y = -(13 cos t - 5 cos 2t - 2 cos 3t - cos 4t), scaled to HEART_AREA
    and centred on its centroid. Its area is 180 pi in its own units."""
    k = math.sqrt(HEART_AREA / (180 * math.pi))
    pts = [(16 * math.sin(s) ** 3, -(13 * math.cos(s) - 5 * math.cos(2 * s) - 2 * math.cos(3 * s) - math.cos(4 * s)))
           for s in (2 * math.pi * i / HEART_N for i in range(HEART_N))]
    a = sum(x1 * y2 - x2 * y1 for (x1, y1), (x2, y2) in zip(pts, pts[1:] + pts[:1])) / 2
    cy = sum((y1 + y2) * (x1 * y2 - x2 * y1) for (x1, y1), (x2, y2) in zip(pts, pts[1:] + pts[:1])) / (6 * a)
    return [[(x * k, (y - cy) * k) for x, y in pts]]


CLUB_LOBE, CLUB_REACH, CLUB_HUB = 0.27, 0.30, 0.20                   # club: lobes, their centres, the hub
CLUB_STEM = [(-0.07, 0.15), (0.07, 0.15), (0.22, 0.58), (-0.22, 0.58)]  # its foot


def club_shape():
    """Three round lobes, up, lower left and lower right, round a hub, on a foot."""
    lobes = [circle_pts(CLUB_REACH * math.cos(math.radians(a)), CLUB_REACH * math.sin(math.radians(a)), CLUB_LOBE)
             for a in (-90, 30, 150)]
    return lobes + [circle_pts(0, 0, CLUB_HUB), CLUB_STEM]


FLAME = [  # cubic Bezier sides, from the main tip clockwise: start, two controls; the next start ends each
    ((0.08, -0.68), (0.34, -0.42), (0.50, -0.16)),
    ((0.48, 0.12), (0.47, 0.37), (0.26, 0.52)),
    ((0.00, 0.52), (-0.27, 0.52), (-0.48, 0.36)),
    ((-0.48, 0.10), (-0.48, -0.12), (-0.43, -0.30)),
    ((-0.34, -0.46), (-0.28, -0.30), (-0.20, -0.20)),
    ((-0.12, -0.16), (-0.13, -0.40), (-0.05, -0.55)),
]
FROST_ARM, FROST_REACH, FROST_HUB = 0.22, 0.62, 0.24    # snowflake: arm width, tips from the centre, hub
FROST_TWIG, FROST_TWIG_AT, FROST_TWIG_LONG = 0.15, 0.36, 0.20  # its twigs: width, where on the arm, length


def flame_shape():
    """A flame, point up and leaning a little right, with a smaller tongue on its left."""
    pts = []
    for i, (p0, c1, c2) in enumerate(FLAME):
        pts += cubic_pts(p0, c1, c2, FLAME[(i + 1) % len(FLAME)][0])
    return [pts]


def frost_shape():
    """A snowflake: six arms with round tips, one straight up, round a hub, each arm with a pair of
    twigs pointing out at 50 degrees."""
    twigs = []
    for a in range(-90, 270, 60):
        base = (FROST_TWIG_AT * math.cos(math.radians(a)), FROST_TWIG_AT * math.sin(math.radians(a)))
        twigs += [capsule_pts(a + turn, FROST_TWIG_LONG, FROST_TWIG, 6, start=base) for turn in (-50, 50)]
    return [capsule_pts(a, FROST_REACH, FROST_ARM) for a in (90, 30, -30)] + [circle_pts(0, 0, FROST_HUB)] + twigs


SHAPES = {"heart": heart_shape(), "club": club_shape(), "flame": flame_shape(), "frost": frost_shape()}
PIECE_STYLES = {  # piece style: (the red side's shape, the blue side's)
    "cards": ("heart", "club"),
    "fire": ("flame", "frost"),
}


def shape_d(name, x, y, d):
    return "".join(poly([(x + px * d, y + py * d) for px, py in wound(part)]) for part in SHAPES[name])


def piece_d(t, side, x, y, d):
    """The outline of a piece in a board theme, as an SVG path."""
    if t.get("pieces"):
        return shape_d(PIECE_STYLES[t["pieces"]][side != "red"], x, y, d)
    if t["style"] == "notebook" and side == "blue":  # Notebook's diamond, 7/6 of the dot size
        h = d * 7 / 12
        return f"M{f(x)} {f(y - h)}L{f(x + h)} {f(y)}L{f(x)} {f(y + h)}L{f(x - h)} {f(y)}Z"
    if t["style"] == "star" and side == "red":  # a five-pointed star, one point up
        r = d * STAR_ACROSS / 2
        return poly([(x + (r if k % 2 == 0 else r * STAR_INNER) * math.cos(math.radians(-90 + 36 * k)),
                      y + (r if k % 2 == 0 else r * STAR_INNER) * math.sin(math.radians(-90 + 36 * k)))
                     for k in range(10)])
    if t["style"] == "star":  # a comet: a round head and three streaks up and to the left
        h = d * HEAD_ACROSS / 2
        ux = uy = -1 / math.sqrt(2)
        nx, ny = -uy, ux
        at = lambda a, c: (x + (ux * a + nx * c) * d, y + (uy * a + ny * c) * d)  # noqa: E731
        co, si = math.cos(math.radians(TAIL_LEAVES)), math.sin(math.radians(TAIL_LEAVES))
        a = (x + (ux * co + nx * si) * h, y + (uy * co + ny * si) * h)
        b = (x + (ux * co - nx * si) * h, y + (uy * co - ny * si) * h)
        pts = [a, at(SIDE_STREAK, STREAK_SPREAD), at(NOTCH, NOTCH_SPREAD), at(MIDDLE_STREAK, 0),
               at(NOTCH, -NOTCH_SPREAD), at(SIDE_STREAK, -STREAK_SPREAD), b]
        return poly(pts)[:-2] + f" A{f(h)} {f(h)} 0 1 0 {f(a[0])} {f(a[1])} Z"
    if side == "red":  # a disc
        r = d / 2
        return f"M{f(x - r)} {f(y)} A{f(r)} {f(r)} 0 1 0 {f(x + r)} {f(y)} A{f(r)} {f(r)} 0 1 0 {f(x - r)} {f(y)} Z"
    r = d * TRIANGLE_REACH  # a triangle, corner up, its centre on the point
    return poly([(x + r * math.cos(math.radians(a)), y + r * math.sin(math.radians(a))) for a in (-90, 30, 150)])


def band(t, side, x, y, d, colour, width, clip=None):
    """A band of width dp round a piece's outline, with round corners: a glow, or a high-contrast band."""
    return el("path", d=piece_d(t, side, x, y, d), fill=colour, stroke=colour, stroke_width=f(2 * width),
              stroke_linejoin="round", clip_path=clip)


def theme_piece(t, side, size):
    """A side's piece beside its name in the score row, at a 12 dp dot, without glow."""
    comet = t["style"] == "star" and side == "blue" and not t.get("pieces")
    x, y = (size - 5.5, size - 5.5) if comet else (size / 2, size / 2)
    return svg(size, size, el("path", d=piece_d(t, side, x, y, 12), fill=t[side]))


LASSO_WIDTH, LASSO_TWIST, LASSO_SLANT, LASSO_STRIPE = 1.6, 4, 55, 0.3  # Lasso, in ring widths and twists per grid step
STAMP_GAP = 2.5                                                      # Stamp: dp between the ring's edge and its inner line


def ring_sides(t, pts, seed):
    """Each side of a ring: (start, the quadratic's control point or None, end, width as a share of the ring's)."""
    if t["style"] == "notebook":
        return [(a, q, b, wf / 2) for a, q, b, wf in bowed_controls(pts, seed)]
    return [(pts[i], None, pts[(i + 1) % len(pts)], 1.0) for i in range(len(pts))]


def rope(sides, w, sp, ink, pale):
    """Lasso's ring: a cord LASSO_WIDTH ring widths wide in the captor's ink, crossed by slanted twists in
    its pale colour, a whole number of them on each side of the ring."""
    half = LASSO_WIDTH * w / 2
    cord, twists = [], []
    for a, q, b, _ in sides:
        q = q or ((a[0] + b[0]) / 2, (a[1] + b[1]) / 2)
        cord.append(f"M{f(a[0])} {f(a[1])} Q{f(q[0])} {f(q[1])} {f(b[0])} {f(b[1])}")
        length = math.hypot(b[0] - a[0], b[1] - a[1])
        n = max(1, round(length / (sp / LASSO_TWIST)))
        for j in range(n):
            s = (j + 0.5) / n
            x = (1 - s) ** 2 * a[0] + 2 * (1 - s) * s * q[0] + s ** 2 * b[0]
            y = (1 - s) ** 2 * a[1] + 2 * (1 - s) * s * q[1] + s ** 2 * b[1]
            dx = 2 * (1 - s) * (q[0] - a[0]) + 2 * s * (b[0] - q[0])
            dy = 2 * (1 - s) * (q[1] - a[1]) + 2 * s * (b[1] - q[1])
            norm = math.hypot(dx, dy)
            ux, uy = dx / norm, dy / norm
            r = math.radians(LASSO_SLANT)  # the twist leans LASSO_SLANT degrees from the cord's line
            vx, vy = ux * math.cos(r) - uy * math.sin(r), ux * math.sin(r) + uy * math.cos(r)
            k = half * 0.92 / math.sin(r)
            twists.append(f"M{f(x - vx * k)} {f(y - vy * k)}L{f(x + vx * k)} {f(y + vy * k)}")
    return [el("path", d=" ".join(cord), fill="none", stroke=ink, stroke_width=f(2 * half), stroke_linecap="round"),
            el("path", d=" ".join(twists), fill="none", stroke=pale, stroke_width=f(LASSO_STRIPE * w))]


def mix(a, b, share):
    """Colour a blended share of the way to colour b (solid colours: nothing on the board is see-through)."""
    if share >= 1 or b is None:
        return b
    ca, cb = (tuple(int(h.lstrip("#")[i:i + 2], 16) for i in (0, 2, 4)) for h in (a, b))
    return "#" + "".join(f"{round(x + (y - x) * share):02X}" for x, y in zip(ca, cb))


def part_of(sides, share):
    """The first share of a ring's sides, as drawn so far, the last side cut where the pen has got to."""
    lengths = [math.hypot(b[0] - a[0], b[1] - a[1]) for a, _, b, _ in sides]
    left, out = share * sum(lengths), []
    for (a, q, b, wf), length in zip(sides, lengths):
        if left <= 0:
            break
        if left >= length:
            out.append((a, q, b, wf))
        else:
            q, s = q or ((a[0] + b[0]) / 2, (a[1] + b[1]) / 2), left / length
            aq = (a[0] + (q[0] - a[0]) * s, a[1] + (q[1] - a[1]) * s)
            qb = (q[0] + (b[0] - q[0]) * s, q[1] + (b[1] - q[1]) * s)
            out.append((a, aq, (aq[0] + (qb[0] - aq[0]) * s, aq[1] + (qb[1] - aq[1]) * s), wf))
        left -= length
    return out


def theme_board_svg(t, key, uid, size=360, sp=24.0, links=False, contrast=False, mini=False):
    """The board of moment key (or a position) in a board theme, in its page's drawing order. Notebook
    draws here too when a piece style or a ring effect is in use, or on a board with holes. A mini board
    (the level card's picture) has thinner grid lines and pieces 0.62 of the spacing, as board_svg's."""
    pos = POSITIONS[key] if isinstance(key, str) else key
    n = round(size / sp)
    c = lambda p: (sp / 2 + p[0] * sp, sp / 2 + p[1] * sp)  # noqa: E731
    d, w, star = theme_dot(sp, contrast), theme_ring(sp), t["style"] == "star"
    if mini:
        d = sp * 0.62
    # D-41's options: a smaller piece and ring (the Shop tile), a piece glow and a tube glow of their own width
    # (or a share of the dot size), their own colours, and the core's share; Neon arcade's values by default.
    d, w = min(d, t.get("dot_max", d)), min(w, t.get("ring_max", w))
    piece_glow = d * t["glow_share"] if "glow_share" in t else t.get("glow", GLOW)
    tube_glow = d * t["glow_share"] if "glow_share" in t else t.get("ring_glow", GLOW)
    core_share = t.get("core", CORE)
    nb, neon, effect = t["style"] == "notebook", t["style"] == "neon", t.get("rings")
    hatch = 5 if nb else HATCH
    captured = {p: a["captor"] for a in pos["areas"] for p in a["inside"]}
    defs, fills, glows, tubes, cores = [], [], [], [], []
    for i, a in enumerate(pos["areas"]):
        pts, k = [c(p) for p in a["ring"]], a["captor"]
        if a.get("scale", 1) != 1:  # a ring on its way to its place (the motion strips)
            mx, my = sum(x for x, _ in pts) / len(pts), sum(y for _, y in pts) / len(pts)
            pts = [(mx + (x - mx) * a["scale"], my + (y - my) * a["scale"]) for x, y in pts]
        ink, wash, pale, core = (mix(t["paper"], t.get(k + x), a.get("tint", 1)) for x in ("", "_wash", "_pale", "_core"))
        shine = mix(t["paper"], t.get(k + "_glow", t.get(k + "_pale")), a.get("tint", 1))
        sides = ring_sides(t, pts, str(a["ring"][0]))
        drawn = sides if a.get("upto", 1) >= 1 else part_of(sides[a["start"]:] + sides[:a["start"]], a["upto"])
        outline = bowed_segments(pts, str(a["ring"][0]))[1] if nb else poly(pts)
        traced = outline if drawn is sides else "".join(
            (f"M{f(a_[0])} {f(a_[1])}" if j == 0 else "") + (f" Q{f(q[0])} {f(q[1])} {f(b[0])} {f(b[1])}" if q else
                                                              f" L{f(b[0])} {f(b[1])}") for j, (a_, q, b, _) in enumerate(drawn))
        lit = neon and a.get("lit", True)
        angle = -45 if k == "red" else 45  # red's areas rise to the right (/), blue's fall (\)
        defs.append(f'<clipPath id="c{uid}{i}">{el("path", d=outline)}</clipPath>'
                    f'<pattern id="h{uid}{i}" width="{hatch}" height="{hatch}" patternUnits="userSpaceOnUse" '
                    f'patternTransform="rotate({angle})">' + el("rect", width=hatch, height=hatch, fill=wash) +
                    el("line", x1=0, y1=hatch / 2, x2=hatch, y2=hatch / 2, stroke=pale, stroke_width=1) +
                    "</pattern>")
        if a.get("fill", 1) >= 1:
            fills.append(el("path", d=outline, fill=f"url(#h{uid}{i})"))
        elif a["fill"] > 0:  # the wash spreading from the closing piece
            ox, oy = c(a["ring"][a["start"]])
            r = a["fill"] * max(math.hypot(x - ox, y - oy) for x, y in pts)
            defs.append(f'<clipPath id="f{uid}{i}">{el("circle", cx=f(ox), cy=f(oy), r=f(r))}</clipPath>')
            fills.append(el("path", d=outline, fill=f"url(#h{uid}{i})", clip_path=f"url(#f{uid}{i})"))
        line = lambda colour, width: el("path", d=traced, fill="none", stroke=colour, stroke_width=f(width),  # noqa: E731
                                        stroke_linejoin="round", stroke_linecap="round")
        if effect == "lasso":  # a cord with slanted twists, in a neon glow as wide as the cord
            if lit and tube_glow > 0:
                glows.append(line(shine, LASSO_WIDTH * w + 2 * tube_glow))
            tubes.extend(rope(drawn, w, sp, ink, pale))
            continue
        if lit:  # a neon tube: glow, tube and core, each drawn for every ring in turn
            if tube_glow > 0:
                glows.append(line(shine, w + 2 * tube_glow))
            if core_share > 0:
                cores.append(line(core, w * core_share))
        if nb:  # Notebook's pen stroke, side by side
            tubes.extend(el("path", d=f"M{f(a_[0])} {f(a_[1])} Q{f(q[0])} {f(q[1])} {f(b[0])} {f(b[1])}", fill="none",
                            stroke=ink, stroke_width=f(share * w), stroke_linecap="round") for a_, q, b, share in drawn)
        else:
            tubes.append(line(ink, w))
        if effect == "stamp":  # a thin inner line in the captor's ink, STAMP_GAP inside the ring's edge
            iw = max(1.0, w / 2)
            g = w / 2 + STAMP_GAP + iw / 2
            defs.append(f'<mask id="m{uid}{i}" maskUnits="userSpaceOnUse" x="0" y="0" width="{f(size)}" '
                        f'height="{f(size)}">' + el("path", d=outline, fill="#FFFFFF") +
                        el("path", d=outline, fill="none", stroke="#000000", stroke_width=f(2 * g - iw),
                           stroke_linejoin="round") + "</mask>")
            tubes.append(el("path", d=outline, fill="none", stroke=ink, stroke_width=f(2 * g + iw),
                            stroke_linejoin="round", mask=f"url(#m{uid}{i})"))
    grid = holed_grid(t, pos, c, n, *((0.5, 0.75) if mini else (1.0, 1.5)))
    holes = set(pos.get("holes", ()))
    if star:  # a chart point at every crossing but a hole's; a piece covers its own
        grid += [el("circle", cx=f(sp / 2 + i * sp), cy=f(sp / 2 + j * sp), r=1, fill=t["point"])
                 for i in range(n) for j in range(n) if (i, j) not in holes]
    # Rocks and pearls lie on the grid, under the links, the rings and the pieces.
    grid += [wall_mark(t, *c(p), sp) for p in pos.get("rocks", ())]
    # An empty pearl in play shows its 2; one under a piece or inside a captured area shows the circle alone.
    pieces_at = set(pos["red"]) | set(pos["blue"])
    out_of_play = lambda p: any(inside_ring(p, a["ring"]) for a in pos["areas"])  # noqa: E731
    grid += [pearl_mark(t, *c(p), sp, worth="shine" if mini else p not in pieces_at and not out_of_play(p))
             for p in pos.get("pearls", ())]
    link_lines = []
    if links:
        for side in ("red", "blue"):
            live = sorted(p for p in pos[side] if p not in captured)
            for i, p in enumerate(live):
                for q in live[i + 1:]:
                    if max(abs(p[0] - q[0]), abs(p[1] - q[1])) == 1:
                        (x1, y1), (x2, y2) = c(p), c(q)
                        link_lines.append(el("line", x1=f(x1), y1=f(y1), x2=f(x2), y2=f(y2),
                                             stroke=t[side + "_pale"], stroke_width=1.5, stroke_linecap="round"))
    drag = [guides(t, pos["drag"][1], *c(pos["drag"][0]), sp, size)] if pos.get("drag") else []
    # Bands: a neon piece's glow (live pieces only), or with high-contrast pieces the surface under
    # each piece: Paper, the wash of the area it lies in, or both halves for a piece on a ring.
    bands, pieces = [], []
    rings_of = {p: i for i, a in enumerate(pos["areas"]) for p in a["ring"]}
    for side in ("red", "blue"):
        for p in pos[side]:
            x, y = c(p)
            if contrast:
                surface = t[captured[p] + "_wash"] if p in captured else t["paper"]
                bands.append(band(t, side, x, y, d, surface, BAND))
                if p in rings_of:
                    i = rings_of[p]
                    bands.append(band(t, side, x, y, d, t[pos["areas"][i]["captor"] + "_wash"], BAND,
                                      clip=f"url(#c{uid}{i})"))
            elif (neon and p not in captured or neon and p not in pos.get("cuts", captured)) and piece_glow > 0:
                bands.append(band(t, side, x, y, d, t.get(side + "_glow", t[side + "_pale"]), piece_glow))
            pieces.append(el("path", d=piece_d(t, side, x, y, d), fill=t[side]))
            if p in captured and p in pos.get("cuts", captured) and not mini:
                L = d * 0.75 / math.sqrt(2)
                if side == "red":  # in blue's area: the cut falls, along blue's hatching
                    cut, col = f"M{f(x - L)} {f(y - L)}L{f(x + L)} {f(y + L)}", t["blue_wash"]
                else:
                    cut, col = f"M{f(x - L)} {f(y + L)}L{f(x + L)} {f(y - L)}", t["red_wash"]
                pieces.append(el("path", d=cut, stroke=col, stroke_width=f(d / 6), fill="none"))
            if p == pos["last"] and not mini:
                pieces.append(el("circle", cx=f(x), cy=f(y), r=f(d * 0.15), fill=t["paper"]))
    marks = [el("circle", cx=f(c(p)[0]), cy=f(c(p)[1]), r=f(0.42 * sp), fill="none", stroke=t["hi_faint"],
                stroke_width=1.5) for p in pos.get("far", [])]
    marks += [el("circle", cx=f(c(p)[0]), cy=f(c(p)[1]), r=f(0.42 * sp), fill="none", stroke=t["hi"], stroke_width=2)
              for p in pos.get("near", [])]
    # D-37: a pearl under a captured dot, swollen to 140% in the captor's ink as the capture's +N grows in.
    marks += [el("circle", cx=f(c(p)[0]), cy=f(c(p)[1]), r=f(0.35 * sp * 1.4), fill="none", stroke=t[side],
                 stroke_width=f(max(0.075 * sp, 1.5) * 1.4)) for p, side in pos.get("swell", ())]
    for p, side in pos.get("ghosts", []):
        x, y = c(p)
        pieces.append(el("path", d=piece_d(t, side, x, y, d), fill=t[side + "_pale"]))
        pieces.append(el("circle", cx=f(x), cy=f(y), r=f(0.45 * sp), fill="none", stroke=t["graphite"],
                         stroke_width=1.5, stroke_dasharray="3 3"))
    for p, side in pos.get("closing", []):
        x, y = c(p)
        pieces.append(el("circle", cx=f(x), cy=f(y), r=f(sp / 6), fill="none", stroke=t[side], stroke_width=1.5))
    if pos.get("drag") or pos.get("preview"):
        p, side = pos.get("drag") or pos["preview"]
        x, y = c(p)
        pieces.append(el("path", d=piece_d(t, side, x, y, d), fill=t[side + "_pale"],
                         stroke=t[side] if contrast else None, stroke_width=1.5 if contrast else None,
                         stroke_linejoin="round" if contrast else None))
        pieces.append(el("circle", cx=f(x), cy=f(y), r=f(0.45 * sp), fill="none", stroke=t[side], stroke_width=f(w)))
    if pos.get("burst"):
        pieces.extend(burst(t, pos, c))
    for p in pos.get("circled", ()):  # the mission's dot, circled twice in the player's ink (BoardView.drawCircled)
        x, y = c(p)
        pieces += [el("circle", cx=f(x), cy=f(y), r=f(sp * r), fill="none", stroke=t["red"], stroke_width=f(max(sp * w, 1)))
                   for r, w in ((0.42, 0.07), (0.58, 0.05))]
    body = (f"<defs>{''.join(defs)}</defs>" + el("rect", width=size, height=size, fill=t["paper"]) +
            "".join(fills + grid + link_lines + drag + bands + glows + tubes + cores + marks + pieces))
    return svg(size, size, body, label=None if mini else f"The board, {n} by {n} points")


def any_board_svg(t, key, uid, size=360, sp=24.0, links=False, contrast=False):
    """Notebook's board, or a board theme's, or any board with a piece style, a ring effect or holes."""
    if t.get("style") or t.get("pieces") or t.get("rings") or "holes" in POSITIONS.get(key, {}):
        t = dict(t, style=t.get("style", "notebook"))
        return theme_board_svg(t, key, uid, size, sp, links, contrast)
    return board_svg(t, key, uid, size, sp, links=links)


# ------------------------------------------------------------- drawn parts ----

def icon(d, ink, size=24, sw=1.8, fill="none", dots=()):
    body = el("path", d=d, fill=fill, stroke=ink, stroke_width=sw, stroke_linecap="round", stroke_linejoin="round")
    body += "".join(el("circle", cx=x, cy=y, r=r, fill=ink) for x, y, r in dots)
    return svg(size, size, body, view="0 0 24 24")


def named_icon(name, ink, size=24, sw=1.8):
    """An icon from ICONS, with its filled dots from ICON_DOTS."""
    return icon(ICONS[name], ink, size, sw, dots=ICON_DOTS.get(name, ()))


ICONS = {
    "pause": "M12 2.5 q9.5 .3 9.5 9.5 q-.3 9.5 -9.5 9.5 q-9.5 -.3 -9.5 -9.5 q.3 -9.3 9.5 -9.5 M9.5 8 q-.3 4 0 8 M14.5 8 q.3 4 0 8",
    "wall": "M3 7.5h18v11H3z M3 13h18 M9 7.5v5.5 M15 13v5.5 M6 13v5.5 M18 7.5v5.5",
    "hint": "M9 18h6M10 21h4M12 3a6 6 0 0 0-4 10.5c.8.8 1 1.5 1 2.5h6c0-1 .2-1.7 1-2.5A6 6 0 0 0 12 3z M12 0.5v0 M3 4l1 1 M21 4l-1 1",
    "bomb": "M11 21a7 7 0 1 0 0-14 7 7 0 0 0 0 14z M15 8l3-3 M18 5l1.5-1.5 M19.5 7.5h2 M17 2.5V1 M8 12.5a3 3 0 0 1 3-2.5",
    "shop": "M5 8h14l-1.5 12h-11z M9 8a3 3 0 0 1 6 0",
    "stats": "M5 20V12M10 20V6M15 20v-9M20 20V9M3 20h18",
    "help": "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18z M9.6 9.3a2.5 2.5 0 1 1 3.5 2.3c-.7.3-1.1.9-1.1 1.6M12 16.6h.01",
    # Settings: a cog of eight teeth drawn by hand, its hole the Pause icon's loose circle (V-30).
    "settings": "M13.11 5.21L14.34 2.7Q15.79 2.4 16.9 3.35L16.14 5.98Q17.58 6.23 17.83 7.75L20.2 6.91Q21.37 8.01 21.91 9.36L19.27 10.64Q19.77 11.93 18.8 13.02L21.56 14.45Q21.49 15.73 20.41 16.87L18.13 16.27Q17.43 17.3 16.45 18.06"
                "L17.1 20.46Q16.08 21.54 14.67 21.68L13.32 19.54Q11.88 19.46 10.67 19.46L9.25 22.32Q7.81 21.53 6.74 20.51L7.92 17.54Q6.52 17.44 5.69 16.51L3.07 17.2Q2.41 16.04 2.12 14.53L4.38 13.18Q4.46 11.94 4.65 10.63"
                "L1.86 9.33Q2.56 8.1 3.48 6.84L6.55 8.05Q6.46 6.33 8.05 6.4L7.1 3.32Q8.05 2.29 9.69 2.69L10.93 4.72Q12 4.26 13.51 5.51 "
                "M12 9q3.06 0.09 3.06 3q-0.12 3 -3 3.03q-3.06 -0.15 -3.06 -2.97q0.12 -2.94 3.12 -3.06",
    "close": "M6 6l12 12M18 6L6 18",
    "retry": "M20 12a8 8 0 1 1-2.3-5.7 M20 4v5h-5",
    "next": "M3 12h16M13 6l6 6-6 6",
    "target": "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18z M12 16.5a4.5 4.5 0 1 0 0-9 4.5 4.5 0 0 0 0 9z M12 12.5v-1",
    "info": "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18z M12 11v5.6 M12 7.7h.01",
    "calendar": "M3.5 5h17v15h-17z M3.5 10h17M8 3v4M16 3v4",
    # Stop: a flag on its pole, waving, as a player plants it to say "my dots stay where they are".
    "flag": "M6 21.5V3 M6 4.5q3 -1.8 6 0t6.5 0v8.5q-3.5 1.8 -6.5 0t-6 0",
    "tick": "M4.5 12.5l4.5 4.5 10.5-10.5",
    # A step back inside a note, as the app's Back icon (Doodles.BACK).
    "left": "M15 5l-7 7 7 7",
    # Free play's plain Undo: the arrow alone.
    "back": "M9 14 L4 9 L9 4 M4 9 h10.5 a5.5 5.5 0 0 1 0 11 H11",
    # Undo: a dot at the bottom left, and a pen stroke from it that loops up and back to an arrowhead
    # pointing left: the dot goes back. Free play's plain Undo button is the arrow alone.
    "undo": "M10.6 19.6 q2.4 -.2 4.5 -.1 q5.3 .1 5.4 -5.5 q-.1 -5.4 -5.5 -5.5 q-4.7 .1 -9.4 0 "
            "M8.9 4.7 q-2 2 -3.7 3.8 q1.7 1.8 3.8 3.8",
}
ICON_DOTS = {"undo": [(7, 19.6, 2.4)]}
STAR = "M12 2.8l2.7 5.6 6.1.8-4.5 4.2 1.1 6.1L12 16.6l-5.4 2.9 1.1-6.1-4.5-4.2 6.1-.8z"


def star(t, size, filled, uid=""):
    if filled:
        body = (el("path", d=STAR, fill=t["red"], stroke=t["red"], stroke_width=1.6, stroke_linejoin="round"))
    else:
        body = el("path", d=STAR, fill="none", stroke=t["graphite"], stroke_width=1.6, stroke_linejoin="round")
    return svg(size, size, body, view="0 0 24 24")


def tally(n, ink):
    d = []
    for i in range(n):
        g, k = divmod(i, 5)
        x0 = g * 24
        if k < 4:
            x = x0 + 2 + k * 4.5
            d.append(f"M{f(x)} {2 + (k % 2) * 0.6}q{(-1) ** k * 0.6} 7 0 {14 - (k % 2)}")
        else:
            d.append(f"M{x0 - 1} 14 Q{x0 + 9} 9 {x0 + 19} 3")
    width = max(24, math.ceil(n / 5) * 24)
    return svg(width, 18, el("path", d=" ".join(d), fill="none", stroke=ink, stroke_width=1.8, stroke_linecap="round"))


def underline(ink, width):
    return svg(width, 8, el("path", d=f"M2 5 Q{width * 0.4} 1 {width * 0.7} 4 T{width - 2} 3", fill="none",
                            stroke=ink, stroke_width=2.2, stroke_linecap="round"))


def face(t, mood, size):
    """The computer: a round blot of blue ink. Eyes keep their own colours in both themes."""
    blob = ("M50 18 C68 16 84 30 85 50 C87 60 84 70 78 77 C80 84 78 90 74 90 C70 90 70 84 68 82 "
            "C60 87 48 88 38 85 C26 82 16 72 15 57 C13 36 30 19 50 18 Z")
    ink = t.get("face_body", t["blue"])
    parts = [
        el("ellipse", cx=50, cy=93, rx=30, ry=4, fill=t.get("face_shadow", t["blue_pale"])),
        el("path", d=blob, fill=ink),
        el("circle", cx=88, cy=26, r=3.5, fill=ink),
        el("circle", cx=14, cy=82, r=2.5, fill=ink),
        el("circle", cx=93, cy=38, r=2, fill=ink),
    ]
    white, pupil, line = "#FBF8F1", "#2E2E2E", t.get("face_line", t["paper"])
    eyes = {"happy": (0, 0, 9), "smug": (3, 1, 9), "upset": (0, 2, 7), "determined": (-2, 0, 8), "sulky": (-4, 2, 8)}[mood]
    for ex in (37, 63):
        parts.append(el("ellipse", cx=ex, cy=46, rx=8, ry=eyes[2], fill=white))
        parts.append(el("circle", cx=ex + eyes[0], cy=47 + eyes[1], r=3.6, fill=pupil))
        parts.append(el("circle", cx=ex + eyes[0] + 1.3, cy=45.5 + eyes[1], r=1.1, fill=white))
    if mood == "smug":  # heavy lids
        parts.append(el("path", d="M28 44 Q37 36 46 44 Z M54 44 Q63 36 72 44 Z", fill=ink))
        parts.append(el("path", d="M28 44 H46 M54 44 H72", stroke=line, stroke_width=2, stroke_linecap="round"))
    if mood == "sulky":
        parts.append(el("path", d="M28 42 Q37 38 46 42 L46 40 Q37 33 28 40Z M54 42 Q63 38 72 42 L72 40 Q63 33 54 40Z", fill=ink))
    brows = {"happy": "M30 32 Q37 27 44 31 M56 31 Q63 27 70 32", "smug": "M29 35 L44 35 M56 31 Q63 25 71 30",
             "upset": "M30 33 L43 37 M70 33 L57 37", "determined": "M30 32 L44 37 M70 32 L56 37",
             "sulky": "M30 34 Q37 31 44 34 M56 34 Q63 31 70 34"}[mood]
    mouth = {"happy": "M36 64 Q50 78 64 64", "smug": "M39 67 Q52 72 63 61", "upset": "M38 73 Q50 63 62 73",
             "determined": "M40 68 H60", "sulky": "M41 69 Q45 66 50 69 T59 69"}[mood]
    parts.append(el("path", d=brows + " " + mouth, fill="none", stroke=line, stroke_width=2.6, stroke_linecap="round"))
    if mood == "upset":
        parts.append(el("path", d="M74 52 q4 7 0 9 q-4 -2 0 -9z", fill=white))
    return svg(size, size, "".join(parts), view="0 0 100 100")


def tape(t, left, top, w=52, angle=-3, h=16):
    return (f'<span aria-hidden="true" style="position: absolute; left: {left}px; top: {top}px; width: {w}px; '
            f'height: {h}px; background: {t.get("tape", t["hi_faint"])}; transform: rotate({angle}deg)"></span>')


def note_style(t, angle):
    return (f'background: {t["card"]}; box-shadow: 0 2px 10px {t["shadow"]}; transform: rotate({angle}deg); '
            f'color: {t["pencil"]}')


def main_button(t, text, extra="", icon_d=None, width="100%"):
    ic = icon(icon_d, t["paper"], 22, 2.2) if icon_d else ""
    return (f'<button type="button" style="width: {width}; height: 56px; border: none; {BUTTON_SHAPE}; '
            f'background: {t["blue"]}; color: {t["paper"]}; font-family: inherit; {TITLE}; display: flex; '
            f'align-items: center; justify-content: center; gap: 8px; padding: 0; {extra}">{text}{ic}</button>')


def icon_button(t, name, label, ink=None, size=48, isize=26, style=""):
    return (f'<button type="button" aria-label="{label}" style="width: {size}px; height: {size}px; border: none; '
            f'background: transparent; padding: 0; display: flex; align-items: center; justify-content: center; '
            f'{style}">{icon(ICONS[name], ink or t["pencil"], isize)}</button>')


def root(t, inner, grid=False, margin=False, w=W, h=H):
    bg = t["paper"]
    if grid:
        bg_img = (f'background-image: linear-gradient({t["grid"]} 1px, transparent 1px), '
                  f'linear-gradient(90deg, {t["grid"]} 1px, transparent 1px); background-size: 24px 24px; '
                  f'background-position: -1px -1px;')
    else:
        bg_img = ""
    m = (f'<div aria-hidden="true" style="position: absolute; left: 58px; top: 0; bottom: 0; width: 1px; '
         f'background: {t["margin"]}"></div>') if margin else ""
    return (f'<div style="position: relative; width: {w}px; height: {h}px; overflow: hidden; background-color: {bg}; '
            f'{bg_img} font-family: Nunito, system-ui, sans-serif; color: {t["pencil"]}">{m}{inner}</div>')


# -------------------------------------------------------------- game screen ----

MOMENTS = {
    "opening": dict(mood="happy", bubble="Good luck!", you=0, opp=0, left=30, mission=0),
    "threat": dict(mood="smug", bubble="Your move…", you=2, opp=1, left=13, mission=2),
    "big": dict(mood="upset", bubble="Ouch!", you=8, opp=1, left=12, mission=8),
    "win": dict(mood="sulky", bubble="Well played.", you=8, opp=1, left=12, mission=8),
    "undo": dict(mood="smug", bubble="Take it back?", you=2, opp=1, left=13, mission=2),
    "drag": dict(mood="happy", bubble="Good luck!", you=0, opp=0, left=30, mission=0),
    "wall-aim": dict(mood="smug", bubble="Your move…", you=2, opp=1, left=13, mission=2),
    "bomb-aim": dict(mood="smug", bubble="Your move…", you=2, opp=1, left=13, mission=2),
    # Reef, 4-18 (D-32): a mission without boxes, one of each booster, World 4's board touches.
    "reef": dict(mood="determined", bubble="Hmm…", you=3, opp=1, left=8, mission="Win with only 19 dots",
                 level="Level 18", world=4, counts=(1, 1, 1, 1, 1)),
}
NOTES = {  # a booster preview's note: icon, name, its one line, the main button
    "undo": ("undo", "Undo", "takes back the pale dots.", "Take back"),
    "wall-aim": ("wall", "Wall", "blocks one empty point.", "Block it"),
    "bomb-aim": ("bomb", "Bomb", "removes the computer’s dots in a +.", "Bomb it"),
}
BOARD_TOP = 308


def note_head(t, head, info):
    """The mission note's first row: "Mission", and with info the (i) that says the note opens the level note (D-38)."""
    if not info:
        return f'<div style="{SMALL}; color: {t["graphite"]}">{head}</div>'
    return (f'<div style="display: flex; align-items: center; justify-content: space-between; {SMALL}; color: {t["graphite"]}">'
            f'<span>{head}</span>{icon(ICONS["info"], t["graphite"], 14, 2)}</div>')


def mission_note(t, done, right=12, top=30, info=False, width=136):
    if isinstance(done, str):  # a mission with nothing to tick: its line only
        return (f'<div style="position: absolute; right: {right}px; top: {top}px; width: {width}px; box-sizing: border-box; '
                f'padding: 8px 10px 9px; {note_style(t, 2)}">{tape(t, 44, -8, 44, -4)}'
                f'{note_head(t, "Mission", info)}<div style="{LABEL}">{done}</div></div>')
    boxes = []
    for i in range(8):
        tick = el("path", d="M2.5 6.5 l2.5 2.5 l5 -6", fill="none", stroke=t["paper"], stroke_width=1.8,
                  stroke_linecap="round", stroke_linejoin="round") if i < done else ""
        box = el("rect", x=0.75, y=0.75, width=10.5, height=10.5, rx=2.5,
                 fill=t["red"] if i < done else "none", stroke=t["red"] if i < done else t["graphite"], stroke_width=1.5)
        boxes.append(svg(12, 12, box + tick))
    head = "Mission done" if done >= 8 else "Mission"
    return (f'<div style="position: absolute; right: {right}px; top: {top}px; width: 136px; box-sizing: border-box; '
            f'padding: 8px 10px 9px; {note_style(t, 2)}">{tape(t, 44, -8, 44, -4)}'
            f'<div style="{SMALL}; color: {t["graphite"]}">{head}</div>'
            f'<div style="{LABEL}">Capture 8 dots</div>'
            f'<div style="display: flex; gap: 3px; margin-top: 3px">{"".join(boxes)}</div></div>')


def bubble(t, text, left, top):
    return (f'<div style="position: absolute; left: {left}px; top: {top}px; background: {t["card"]}; '
            f'border: 1.5px solid {t["blue"]}; border-radius: 16px 16px 16px 3px; padding: 2px 12px 4px; '
            f'{HAND24}; color: {t["blue"]}; white-space: nowrap">{text}</div>')


def side_row(t, side, name, score, turn, align):
    ink = t[side]
    if t.get("style"):
        shape = theme_piece(t, side, 18)
    else:
        shape = svg(14, 14, el("circle", cx=7, cy=7, r=6, fill=ink) if side == "red" else
                    el("path", d="M7 0 L14 7 L7 14 L0 7 Z", fill=ink))
    ul = (f'<span style="position: absolute; left: -4px; bottom: -7px">{underline(ink, len(name) * 11 + 10)}</span>'
          if turn else "")
    named = f'<span style="position: relative; {TITLE}; color: {ink}">{name}{ul}</span>' if name else ""
    return (f'<div style="display: flex; align-items: center; gap: 8px; justify-content: {align}">'
            f'{shape}{named}'
            f'{tally(score, ink)}<span style="{SCORE}; color: {ink}">{score}</span></div>')


# The five boosters (decisions 0012 and 0023), as the player has them in Level 7. Undo is last, nearest
# the right thumb, in the same order as the engine and the Boosters screen.
BOOSTERS = [  # name, icon, count, the line on the Boosters screen
    ("Wall", "wall", 2, "Mark one empty point nobody can use."),
    ("Hint", "hint", 1, "The computer shows your best move."),
    ("Bomb", "bomb", 0, "Removes the computer's dots in a + of 5 points."),
    ("Double dot", None, 1, "Place two dots in one turn."),
    ("Undo", "undo", 1, "Take back your last dot and the computer's answer."),
]


def booster_pic(t, ic, ink, size=28):
    if ic:
        return named_icon(ic, ink, size)
    return svg(size + 2, size * 16 / 28, el("circle", cx=7, cy=8, r=6, fill=t["red"] if ink != t["graphite"] else ink) +
               el("path", d="M23 1 L30 8 L23 15 L16 8 Z", fill=t["red"] if ink != t["graphite"] else ink), view="0 0 30 16")


def toolbar(t, top=730, side=12, gap=10, undo_ready=True, counts=None):
    """The tool bar under the player's line. Undo waits, grey with its count, until there is a turn to take back."""
    out = []
    for i, (name, ic, n, _) in enumerate(BOOSTERS):
        n = counts[i] if counts else n
        waiting = name == "Undo" and not undo_ready
        ink = t["blue"] if n and not waiting else t["graphite"]
        border = f"2px solid {t['blue_pale']}" if n else f"2px dashed {t['graphite']}"
        badge = (f'<span style="position: absolute; right: -6px; top: -7px; min-width: 22px; height: 22px; '
                 f'border-radius: 11px; background: {t["red"] if n else t["graphite"]}; color: {t["paper"]}; '
                 f'font-size: 12px; font-weight: 800; display: flex; align-items: center; justify-content: center">{n}</span>')
        label = f"{name}, {n} left" + (", after your first move" if waiting else "")
        out.append(f'<button type="button" aria-label="{label}" style="position: relative; height: 56px; '
                   f'box-sizing: border-box; border: {border}; border-radius: 14px 18px 12px 20px / 18px 12px 20px 14px; '
                   f'background: {t["paper"] if waiting else t["card"]}; padding: 0; display: flex; align-items: center; '
                   f'justify-content: center">{booster_pic(t, ic, ink)}{badge}</button>')
    return (f'<div role="toolbar" aria-label="Boosters" style="position: absolute; left: {side}px; right: {side}px; '
            f'top: {top}px; display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); gap: {gap}px">'
            f'{"".join(out)}</div>')


def undo_note(t, side=10, bottom=12, pad=10, angle=-0.6, key="undo", ready=True):
    """A booster preview's note, Undo's by default. Undo has no point to aim at: the board shows the turn it
    takes back, pale in dashed rings, and the note says so in one line. Wall and Bomb show their mark at
    the point aimed at; until one is chosen (not ready) the main button says how, pale, and cannot be
    pressed. The note lies over the player's line and the tool bar."""
    ic, name, line, go = NOTES[key]
    # The line keeps to one line; the app shrinks a long one to fit (11 to 16 sp).
    fit = "; font-size: 14px" if len(name + line) > 34 else ""
    button = main_button(t, go) if ready else main_button(t, "Drag to a point", f"background: {t['blue_pale']}; color: {t['blue']}")
    cancel = (f'<button type="button" style="height: 56px; box-sizing: border-box; border: 2px solid {t["blue"]}; '
              f'{BUTTON_SHAPE}; background: {t["card"]}; color: {t["blue"]}; font-family: inherit; {LABEL}; '
              f'padding: 0">Cancel</button>')
    return (f'<div role="dialog" aria-label="{name}" style="position: absolute; left: {side}px; right: {side}px; '
            f'bottom: {bottom}px; box-sizing: border-box; padding: {pad}px {pad + 2}px; display: flex; '
            f'flex-direction: column; gap: {pad - 2}px; {note_style(t, angle)}">{tape(t, 20, -8, 44, -3)}'
            f'<div style="display: flex; align-items: center; gap: 8px">{named_icon(ic, t["blue"], 28)}'
            f'<span style="{BODY}; white-space: nowrap{fit}"><b style="color: {t["blue"]}">{name}</b> {line}</span></div>'
            f'<div style="display: grid; grid-template-columns: 1fr 2fr; gap: 10px">{cancel}'
            f'{button}</div></div>')


def thumb(x, y, opacity=0.93):
    """A thumb whose tip rests on (x, y), reaching in from the lower right. It is drawn over the frame to
    show where the finger is; it is not part of the game."""
    return (f'<div aria-hidden="true" style="position: absolute; left: {f(x - 30)}px; top: {f(y - 16)}px; '
            f'width: 60px; height: 170px; border-radius: 30px 30px 26px 26px / 34px 34px 20px 20px; '
            f'background: #D9B49A; opacity: {f(opacity)}; transform-origin: 30px 16px; transform: rotate(-38deg); '
            f'box-shadow: 0 3px 10px rgba(0,0,0,0.3)"><div style="position: absolute; left: 15px; top: 7px; '
            f'width: 30px; height: 34px; border-radius: 15px 15px 9px 9px; background: #EBD0BF"></div></div>')


def drag_thumb(board_top, sp, key="drag"):
    """The thumb of a drag frame, its tip on the dragged point (the canvas shows it a little see-through,
    so the preview under it can be checked)."""
    pos = POSITIONS[key]
    p = pos["aim"]["point"] if pos.get("aim") else pos["drag"][0]
    # Lighter while a booster is aimed: its mark is larger than a preview and lies mostly under the thumb.
    return thumb(sp / 2 + p[0] * sp, board_top + sp / 2 + p[1] * sp, opacity=0.6 if pos.get("aim") else 0.8)


DRAGGED = ("drag", "wall-aim", "bomb-aim")  # frames with a finger on the board
NOTED = ("undo", "wall-aim", "bomb-aim")  # frames with a booster preview's note over the tool bar


def petals(cx, cy, n=5, r=6, size=3):
    """Small round petals in a ring, as one path."""
    out = []
    for i in range(n):
        a = 2 * math.pi * i / n - math.pi / 2
        x, y = cx + r * math.cos(a), cy + r * math.sin(a)
        out.append(f"M{f(x + size)} {f(y)} a{size} {size} 0 1 0 {-2 * size} 0 a{size} {size} 0 1 0 {2 * size} 0")
    return " ".join(out)


def star_path(cx, cy, r):
    pts = []
    for i in range(10):
        a = math.pi * i / 5 - math.pi / 2
        k = r if i % 2 == 0 else r * 0.45
        pts.append(f"{f(cx + k * math.cos(a))} {f(cy + k * math.sin(a))}")
    return "M" + " L".join(pts) + " Z"


# A world's board touches (decision 0028): a few pale pencil doodles in the empty paper beside the
# opponent, never near the board. Drawn in code, in the chosen theme's pale inks.
TOUCHES = {
    1: [("blue_pale", "M12 132 q8 -10 16 0 q8 10 16 0 M26 186 l4 9 9 1 -7 6 2 9 -8 -5 -8 5 2 -9 -7 -6 9 -1z "
                      "M326 236 a10 10 0 1 1 -3 -7 M296 196 l26 -8 -8 26 -5 -11z M296 196 l13 7")],
    2: [("red_pale", petals(28, 134) + " M26 134 a2 2 0 1 0 4 0 a2 2 0 1 0 -4 0"),
        ("blue_pale", "M28 142 v16 M28 152 q6 -8 12 -6 q-4 8 -12 6 M20 214 q2 -18 20 -20 q0 18 -20 20 M20 214 l12 -12 "
                      "M318 252 v-14 M312 238 q-1 -9 2 -10 l3 4 l1 -5 l1 5 l3 -4 q3 1 2 10 z"),
        ("red_pale", "M312 204 v8 M312 207 c-5 -9 -14 -6 -11 1 c2 4 7 2 11 -1 M312 207 c5 -9 14 -6 11 1 c-2 4 -7 2 -11 -1 "
                     "M312 209 c-4 2 -7 7 -3 7 c2 0 3 -4 3 -7 M312 209 c4 2 7 7 3 7 c-2 0 -3 -4 -3 -7")],
    3: [("blue_pale", "M34 122 a16 16 0 1 0 0 32 a22 22 0 0 1 0 -32 z " + star_path(30, 200, 9) +
                      " M318 228 v18 M309 237 h18"),
        ("red_pale", "M318 190 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0 M318 193 l-20 12 M320 196 l-14 14 M317 190 l-22 4")],
    4: [("blue_pale", "M14 138 q13 -11 26 0 q-13 11 -26 0 z M40 138 l7 -5 v10 z "
                      "M296 212 h28 l-5 7 h-18 z M310 212 V190 M310 193 l11 15 h-11 M300 240 q4 -5 8 0 q4 5 8 0 q4 -5 8 0"),
        ("red_pale", "M18 212 q12 -26 24 0 z M30 212 v-13 M24 212 l3 -12 M36 212 l-3 -12")],
}


def margin_doodles(t, world=1):
    """A world's board touches: a few pencil doodles in the empty paper around the opponent."""
    body = "".join(el("path", d=d, fill="none", stroke=t[ink], stroke_width=1.6, stroke_linecap="round",
                      stroke_linejoin="round") for ink, d in TOUCHES[world])
    return svg(W, 300, body, style="position: absolute; left: 0; top: 0")


def game_frame(t, key, uid, links=False, world=1, contrast=False):
    m = MOMENTS[key]
    world = m.get("world", world)
    parts = [margin_doodles(t, world)]
    if key != "win":
        parts.append(f'<div style="position: absolute; left: 4px; top: 28px">{icon_button(t, "pause", "Pause", isize=30)}</div>')
    parts.append(f'<div style="position: absolute; left: 0; right: 0; top: 40px; text-align: center; {LABEL}; '
                 f'color: {t["graphite"]}">{m.get("level", "Level 7")}</div>')
    if key != "opening":
        parts.append(mission_note(t, m["mission"]))
    # The opponent, above the board.
    parts.append(f'<div style="position: absolute; left: 64px; top: 100px; width: 124px; height: 124px; '
                 f'box-sizing: border-box; padding: 8px; {note_style(t, -3)}">{tape(t, 36, -9, 52, 4)}'
                 f'{face(t, m["mood"], 108)}</div>')
    parts.append(bubble(t, m["bubble"], 198, 132))
    parts.append(f'<div style="position: absolute; left: 0; right: 0; top: 242px">'
                 f'{side_row(t, "blue", "Computer", m["opp"], False, "center")}</div>')
    # The board at the largest whole-dp spacing that fits its points across the width, centred.
    n = POSITIONS[key].get("n", 15)
    sp = W // n
    parts.append(f'<div style="position: absolute; left: {(W - n * sp) // 2}px; top: {BOARD_TOP + (W - n * sp) // 2}px">'
                 f'{any_board_svg(t, key, uid, size=n * sp, sp=sp, links=links, contrast=contrast)}</div>')
    # The player, below the board.
    you_turn = key in ("opening", "threat", "drag", "reef") + NOTED
    row_top = 682 if key != "win" else -200
    parts.append(f'<div style="position: absolute; left: 16px; right: 16px; top: {row_top}px; display: flex; '
                 f'align-items: center; justify-content: space-between">'
                 f'{side_row(t, "red", "You", m["you"], you_turn, "flex-start")}'
                 f'<div style="display: flex; align-items: baseline; gap: 6px"><span style="{SCORE}">{m["left"]}</span>'
                 f'<span style="{LABEL}; color: {t["graphite"]}">dots left</span></div></div>')
    if key != "win" and key not in NOTED:
        parts.append(toolbar(t, undo_ready=key not in ("opening", "drag"), counts=m.get("counts")))
    if key in NOTED:
        parts.append(undo_note(t, key=key))
    if key in DRAGGED:
        parts.append(drag_thumb(BOARD_TOP, 24, key))
    if key == "opening":
        parts.append(f'<div style="position: absolute; left: 36px; right: 36px; top: 222px; box-sizing: border-box; '
                     f'padding: 16px 18px 12px; text-align: center; {note_style(t, -1.5)}">{tape(t, 118, -9, 60, 3)}'
                     f'<div style="{LABEL}; color: {t["graphite"]}">World 1 · Level 7</div>'
                     f'<div style="{DISPLAY}; color: {t["blue"]}">Siege</div>'
                     f'<div style="display: flex; align-items: center; justify-content: center; gap: 8px; margin-top: 4px">'
                     f'{icon(ICONS["target"], t["red"], 24)}<span style="{TITLE}">Capture 8 dots</span></div>'
                     f'<div style="{BODY}; color: {t["graphite"]}; margin-top: 4px">The computer starts 6 dots ahead.</div></div>')
    if key == "big":
        halo = f"text-shadow: 0 0 3px {t['paper']}, 0 0 6px {t['paper']}, 0 0 10px {t['paper']}"
        arc = (f"M150 {BOARD_TOP + 196} Q178 {BOARD_TOP + 236} 170 {BOARD_TOP + 262} "
               f"M150 {BOARD_TOP + 352} Q136 {BOARD_TOP + 372} 118 {BOARD_TOP + 382}")
        parts.append(svg(W, H, el("path", d=arc, fill="none", stroke=t["red"], stroke_width=2, stroke_dasharray="4 6",
                                  stroke_linecap="round"), style="position: absolute; left: 0; top: 0"))
        parts.append(f'<div style="position: absolute; left: 132px; top: {BOARD_TOP + 258}px; transform: rotate(-6deg); '
                     f'display: flex; flex-direction: column; align-items: center">'
                     f'<span style="font-weight: 800; font-size: 40px; line-height: 40px; color: {t["red"]}; {halo}">+6</span>'
                     f'<span style="{HEADLINE}; font-weight: 700; line-height: 28px; color: {t["red"]}; {halo}">Six at once!</span></div>')
    if key == "win":
        stars = "".join(f'<span style="transform: translateY({4 if i != 1 else -4}px)">{star(t, 56 if i == 1 else 48, i < 2)}</span>'
                        for i in range(3))
        retry = (f'<button type="button" aria-label="Retry" style="width: 56px; height: 56px; flex-shrink: 0; '
                 f'box-sizing: border-box; border: 2px solid {t["graphite"]}; {BUTTON_SHAPE}; background: {t["card"]}; '
                 f'padding: 0; display: flex; align-items: center; justify-content: center">{icon(ICONS["retry"], t["pencil"], 26)}</button>')
        parts.append(f'<div role="dialog" aria-label="You won" style="position: absolute; left: 20px; right: 20px; '
                     f'bottom: 22px; box-sizing: border-box; padding: 20px 18px 18px; display: flex; '
                     f'flex-direction: column; align-items: center; gap: 6px; text-align: center; {note_style(t, -1.5)}">'
                     f'{tape(t, 126, -9, 64, -3)}'
                     f'<div style="{DISPLAY}; color: {t["red"]}">You won!</div>'
                     f'<div style="display: flex; align-items: center; gap: 10px">{stars}</div>'
                     f'<div style="{BODY}; margin-top: 4px">8 captured · 18 moves used</div>'
                     f'<div style="{SMALL}; color: {t["graphite"]}">Three stars: in 16 moves or fewer</div>'
                     f'<div style="align-self: stretch; display: flex; gap: 12px; margin-top: 10px">{retry}'
                     f'{main_button(t, "Next", "flex: 1", ICONS["next"])}</div></div>')
    return root(t, "".join(parts))


def small_game_frame(t, key, uid):
    """The game on a small phone, 320 x 568: a 21 dp board (315 dp) and the same five-booster tool bar.
    The opponent shrinks to a small photo beside its name; the speech bubble has no room and waits."""
    sw, sh, top = 320, 568, 141
    m = MOMENTS[key]
    parts = [f'<div style="position: absolute; left: 0; top: 24px">{icon_button(t, "pause", "Pause", isize=28)}</div>',
             f'<div style="position: absolute; left: 54px; top: 38px; {LABEL}; color: {t["graphite"]}">Level 7</div>',
             mission_note(t, m["mission"], right=8, top=28),
             f'<div style="position: absolute; left: 18px; top: 74px; width: 62px; height: 62px; box-sizing: border-box; '
             f'padding: 3px; {note_style(t, -3)}">{tape(t, 15, -7, 32, 4)}{face(t, m["mood"], 56)}</div>',
             f'<div style="position: absolute; left: 96px; top: 104px">{side_row(t, "blue", "Computer", m["opp"], False, "flex-start")}</div>',
             f'<div style="position: absolute; left: 0; top: {top}px">{any_board_svg(t, key, uid, size=315, sp=21)}</div>',
             f'<div style="position: absolute; left: 12px; right: 12px; top: 462px; display: flex; align-items: center; '
             f'justify-content: space-between">{side_row(t, "red", "You", m["you"], True, "flex-start")}'
             f'<div style="display: flex; align-items: baseline; gap: 6px"><span style="{SCORE}">{m["left"]}</span>'
             f'<span style="{LABEL}; color: {t["graphite"]}">dots left</span></div></div>']
    if key in NOTED:
        parts.append(undo_note(t, side=6, bottom=12, pad=6, angle=0, key=key))
    else:
        parts.append(toolbar(t, top=500, side=10, gap=8, undo_ready=key != "drag"))
    if key in DRAGGED:
        parts.append(drag_thumb(top, 21, key))
    return root(t, "".join(parts), w=sw, h=sh)


# ------------------------------------------- the face when the photo doesn't fit ----
# D-34: how the opponent keeps its face when the full photo does not fit above the board. These frames
# are the app's own height, between the status bar and the navigation bar, and use the app's sizes
# (GameBoard.kt): a 56 dp top row, the board at the largest whole-dp spacing that fits, a 56 dp player
# line and a 64 dp tool bar. The paper left between the top row and the board is the room; the
# opponent takes it in one of four steps (game-screens.md, "When the photo doesn't fit"). Each frame
# shows a level as it opens, with the real faces from the app.

TOP_ROW, PLAYER_LINE, TOOL_BAR = 56, 56, 64
OPPONENT_LINE = 52          # the opponent's line, 40 dp, and 12 dp of paper under it
FULL_PHOTO = 124            # the photo; 8 dp of tape above it, 8 dp of paper under it
FULL_ROOM = 8 + FULL_PHOTO + 8 + OPPONENT_LINE                 # 192
SMALLEST_PHOTO = 72         # below this the photo moves beside the line
COUNTER, COUNTER_GAP = 24, 4  # the boss's counter, right above the opponent's line
BESIDE_PHOTO = 62           # the photo beside the line: a 56 dp face in a 3 dp border, under thinner tape
BESIDE_ROOM = 6 + BESIDE_PHOTO + 8                            # 76
NARROW_NOTE = 120           # the mission note in the top row (step 4)
APP_FACES = os.path.join(HERE, "..", "..", "..", "app", "src", "main", "res", "drawable-nodpi")


def face_step(room, counter):
    """The step the opponent takes in this much room: (step, photo size). A boss's counter always sits
    right above the opponent's line: under the photo in the first two steps, beside it in the third."""
    left = room - (COUNTER + COUNTER_GAP if counter else 0)
    if left >= FULL_ROOM:
        return "full", FULL_PHOTO
    if left >= FULL_ROOM - FULL_PHOTO + SMALLEST_PHOTO:
        return "smaller", left - (FULL_ROOM - FULL_PHOTO)
    if room >= BESIDE_ROOM:
        return "beside", BESIDE_PHOTO
    return "top row", 0


def face_picture(t, name, size):
    """One of the app's face pictures (illustrations.md), drawn as the app draws it: 4 px per dp at a
    108 dp face, centred in a square of size."""
    dark = t["paper"] == THEMES["dark"]["paper"]
    with open(os.path.join(APP_FACES, name + ("_dark" if dark else "") + ".png"), "rb") as fh:
        data = fh.read()
    pw, ph = int.from_bytes(data[16:20], "big"), int.from_bytes(data[20:24], "big")
    k = size / 108 / 4
    src = "data:image/png;base64," + base64.b64encode(data).decode()
    return (f'<div style="width: {size}px; height: {size}px; display: flex; align-items: center; justify-content: center">'
            f'<img alt="" src="{src}" style="width: {f(pw * k)}px; height: {f(ph * k)}px; flex-shrink: 0"></div>')


def level_position(name):
    """A level's starting position from its file. P and Q are a red and a blue dot that start on a pearl (G-43)."""
    rows = level_map(name)
    return dict(red=marked(rows, "R") + marked(rows, "P"), blue=marked(rows, "B") + marked(rows, "Q"), areas=[],
                last=None, n=len(rows), holes=marked(rows, "-"), rocks=marked(rows, "#"),
                pearls=marked(rows, "+") + marked(rows, "P") + marked(rows, "Q"))


def level_dots(name):
    """Each side's dots in a level, from its file: (the player's, the computer's). The computer has the file's
    `dots`; the player has the same, or fewer in a "win with N dots" mission (Level.humanDots)."""
    path = os.path.join(HERE, "..", "..", "..", "engine", "src", "main", "resources", "levels", f"{name}.level")
    with open(path) as fh:
        fields = dict(line.split(": ", 1) for line in fh.read().split("\nmap:")[0].splitlines() if ": " in line)
    computer = int(fields["dots"])
    fewer = fields["mission"].startswith("win with ")
    return (int(fields["mission"].split()[2]) if fewer else computer), computer


def counts_of(level, **k):
    """A frame's level with each side's dots left, as the level opens."""
    you, computer = level_dots(level)
    return dict(dict(you_left=you, opp_left=computer, you=0, opp=0, to_move="red", bubble="Good luck!", overlay=None,
                     undo_ready=False), **k)


FIT_LEVELS = {  # level: its title, mission, face, the boss's counter, booster counts, world; each side's dots
    "1-06": counts_of("1-06", title="Level 6", mission="Capture the circled dot", face="opponent_moods_happy",
                      counter=None, counts=(0, 0, 0, 0, 1), world=1),
    "4-06": counts_of("4-06", title="Level 6", mission="Win", face="opponent_moods_happy",
                      counter=None, counts=(1, 1, 1, 1, 1), world=4),
    "1-15": counts_of("1-15", title="Level 15", mission="Win", face="boss_world_1_smug",
                      counter="Boss: two dots in 5 turns", counts=(0, 0, 0, 0, 1), world=1),
    "2-20": counts_of("2-20", title="Level 20", mission="Win with only 20 dots", face="boss_world_2_smug",
                      counter="Boss: two dots in 5 turns", counts=(2, 0, 0, 0, 1), world=2),
    "3-20": counts_of("3-20", title="Level 20", mission="Win with only 23 dots", face="boss_world_3_smug",
                      counter="Boss: two dots in 4 turns", counts=(0, 0, 1, 1, 1), world=3),
    "4-20": counts_of("4-20", title="Level 20", mission="Win", face="boss_world_4_smug",
                      counter=None, counts=(1, 1, 1, 1, 1), world=4),
}


def boss_counter(t, text, top):
    return (f'<div style="position: absolute; left: 0; right: 0; top: {top}px; display: flex; justify-content: center">'
            f'<span style="height: 24px; box-sizing: border-box; padding: 0 12px; border: 2px solid {t["blue"]}; '
            f'border-radius: 12px; background: {t["card"]}; display: flex; align-items: center; '
            f'font-family: Caveat, cursive; font-weight: 700; font-size: 18px; line-height: 20px; color: {t["blue"]}; '
            f'white-space: nowrap">{text}</span></div>')


def path_bottom(d):
    """The lowest y an SVG path reaches, counting control points and an arc's radius, so never too high."""
    sizes = dict(M=2, L=2, T=2, Q=4, S=4, C=6, A=7, H=1, V=1, Z=0)
    tokens = re.findall(r"[A-Za-z]|-?\d*\.?\d+", d)
    x = y = sx = sy = 0.0
    low, i, cmd = -1e9, 0, None
    while i < len(tokens):
        if tokens[i].isalpha():
            cmd, i = tokens[i], i + 1
            if cmd in "Zz":
                x, y = sx, sy
                continue
        n = sizes[cmd.upper()]
        v = [float(a) for a in tokens[i:i + n]]
        i += n
        rel = cmd.islower()
        ox, oy = (x, y) if rel else (0.0, 0.0)
        up = cmd.upper()
        if up == "H":
            x = v[0] + ox
        elif up == "V":
            y = v[0] + oy
            low = max(low, y)
        elif up == "A":
            low = max(low, y + v[1])
            x, y = v[5] + ox, v[6] + oy
            low = max(low, y + v[1])
        else:
            for j in range(1, n, 2):
                low = max(low, v[j] + oy)
            x, y = v[-2] + ox, v[-1] + oy
        low = max(low, y)
        if up == "M":
            sx, sy = x, y
            cmd = "l" if rel else "L"
    return low


def touches_at(t, world, w, row_top, floor=None):
    """A world's board touches beside the full photo, as the app places them: moved down with the photo's
    row, the left ones kept to the left edge and the right ones to the right edge. A touch that would reach
    below floor, the top of the opponent's line, is left out, so none crosses the computer's count (D-35)."""
    out = []
    for ink, d in TOUCHES[world]:
        for part in ("M" + p for p in d.split("M") if p.strip()):
            right = float(part[1:].split()[0]) > W / 2
            dx = w - W if right else 0
            if floor is not None and path_bottom(part) + row_top - 92 > floor:
                continue
            out.append(el("path", d=part, fill="none", stroke=t[ink], stroke_width=1.6, stroke_linecap="round",
                          stroke_linejoin="round", transform=f"translate({dx} {row_top - 92})"))
    return svg(w, row_top + 200, "".join(out), style="position: absolute; left: 0; top: 0")


def small_pieces(t, side, n):
    """A row of n small pieces, 8 dp, in the side's shape and ink, 3 dp apart (motion.md, "Dots running out")."""
    shape = (el("circle", cx=4, cy=4, r=3.4, fill=t[side]) if side == "red" else
             el("path", d="M4 0 L8 4 L4 8 L0 4 Z", fill=t[side]))
    return f'<span style="display: flex; gap: 3px">{"".join(svg(8, 8, shape) for _ in range(n))}</span>'


def dots_left(t, side, n, quiet=False, short=False):
    """A side's dots left, at the right end of its line. The player's turns Highlighter from 5 dots left, with a
    row of small pieces, and says "Last dot!" at 1 (motion.md, "Dots running out"). The computer's stays quiet
    (D-35): an 18 sp number in Graphite, never Highlighter, with no row; beside the photo or in the top row
    the word "dots" gives way."""
    if quiet:
        word = "left" if short else ("dot left" if n == 1 else "dots left")
        return (f'<div style="display: flex; align-items: baseline; gap: 4px; white-space: nowrap; flex-shrink: 0">'
                f'<span style="font-weight: 800; font-size: 18px; line-height: 24px; font-variant-numeric: tabular-nums; '
                f'color: {t["graphite"]}">{n}</span><span style="{SMALL}; color: {t["graphite"]}">{word}</span></div>')
    low = 1 <= n <= 5
    row = small_pieces(t, side, n) if low else ""
    if n == 1:
        count = f'<span style="{HAND24}; color: {t["hi"]}">Last dot!</span>'
    else:
        count = (f'<span style="display: flex; align-items: baseline; gap: 6px"><span style="{SCORE}; '
                 f'color: {t["hi"] if low else t["pencil"]}">{n}</span>'
                 f'<span style="{LABEL}; color: {t["graphite"]}">dots left</span></span>')
    return f'<div style="display: flex; align-items: center; gap: 6px; white-space: nowrap">{row}{count}</div>'


def opponent_line(t, k, left, top, short=False, right=16, name="Computer"):
    """The opponent's line (D-35): its name, tally and score at the left, its dots left at the right, 16 dp from
    the edge, right above the player's count below the board, so the two counts can be compared at a glance.
    In the top row it ends before the narrowed mission note, and the name may give way (game-screens.md)."""
    return (f'<div style="position: absolute; left: {left}px; right: {right}px; top: {top}px; height: 40px; display: flex; '
            f'align-items: center; justify-content: space-between; gap: 12px">'
            f'{side_row(t, "blue", name, k["opp"], k["to_move"] == "blue", "flex-start")}'
            f'{dots_left(t, "blue", k["opp_left"], quiet=True, short=short)}</div>')


def opening_note(t, k, top):
    """The level opening (game-screens.md): the mission big over the board, and under it how the computer starts.
    Where the computer has more dots, the same line says so first (D-35)."""
    return (f'<div style="position: absolute; left: 30px; right: 30px; top: {top}px; box-sizing: border-box; '
            f'padding: 16px 18px 14px; text-align: center; {note_style(t, -1.5)}">{tape(t, 124, -9, 60, 3)}'
            f'<div style="{LABEL}; color: {t["graphite"]}">World {k["world"]} · {k["title"]}</div>'
            f'<div style="{DISPLAY}; color: {t["blue"]}">{k["name"]}</div>'
            f'<div style="display: flex; align-items: center; justify-content: center; gap: 8px; margin-top: 4px">'
            f'{icon(ICONS["target"], t["red"], 24)}<span style="{TITLE}">{k["mission"]}</span></div>'
            f'{how_line(t, k["how"], "center") if k.get("how") else ""}'
            f'<div style="{BODY}; color: {t["graphite"]}; margin-top: 4px">{k["start"]}</div>'
            f'{target_rows(t, k["targets"][1:], "center") if k.get("targets") else ""}'
            f'{teach_line(t) if k.get("teach") else ""}</div>')


def out_of_dots_note(t, n):
    """The player's last dot has played out and the computer still has dots (D-35): a slim note in the tool bar's
    place. The tool bar has nothing to offer now, so it slides away. The note stays until the game ends."""
    return (f'<div role="status" style="position: absolute; left: 10px; right: 10px; bottom: 6px; height: 58px; '
            f'box-sizing: border-box; padding: 3px 14px 4px; display: flex; flex-direction: column; justify-content: center; '
            f'{note_style(t, -0.6)}">{tape(t, 22, -8, 44, -3)}'
            f'<div style="{HAND24}; color: {t["hi"]}">Out of dots!</div>'
            f'<div style="{LABEL}; font-weight: 500">The computer places its last {n} dots.</div></div>')


def fit_frame(t, level, uid, w, h):
    return fitted_frame(t, FIT_LEVELS[level], level_position(level), uid, w, h)


def fitted_frame(t, k, pos, uid, w, h):
    """A level in the app's own height: the room above the board decides the opponent's step (D-34), and each
    side's line ends in its dots left (D-35). k may add an overlay: the level opening, or the out-of-dots note."""
    n = pos["n"]
    sp = math.floor(min(w / n, (h - TOP_ROW - PLAYER_LINE - TOOL_BAR) / n))
    board_top = h - PLAYER_LINE - TOOL_BAR - n * sp
    room = board_top - TOP_ROW
    step, side = face_step(room, k["counter"] is not None)
    ended = k["overlay"] == "result"  # Result: the pause icon, the player's line and the tool bar have gone
    parts = [] if ended else [f'<div style="position: absolute; left: 4px; top: 4px">{icon_button(t, "pause", "Pause", isize=30)}</div>']
    if step != "top row":  # in the top row the opponent's line takes the level's name's place
        parts.append(f'<div style="position: absolute; left: 0; right: 0; top: 18px; text-align: center; {LABEL}; '
                     f'color: {t["graphite"]}">{k["title"]}</div>')
    narrow = dict(width=NARROW_NOTE) if step == "top row" else {}
    if k["overlay"] not in ("opening", "level-note"):  # the opening shrinks into this corner; the level note grows out of it
        parts.append(k["note"](t, **narrow) if k.get("note") else
                     mission_note(t, k["mission"], right=12, top=6, info=k.get("info", False), **narrow))
    if step in ("full", "smaller"):
        line_top = board_top - OPPONENT_LINE
        counter_top = line_top - COUNTER_GAP - COUNTER if k["counter"] else line_top
        photo_top = counter_top - 8 - side
        box_left = (w - 296) // 2
        photo_left = box_left + 32 + FULL_PHOTO - side          # its right edge stays put, so the bubble does too
        if step == "full":
            parts.insert(0, touches_at(t, k["world"], w, photo_top - 8, floor=line_top))
        # The photo keeps its 8 dp border and its tape, so the tape never covers the face; only the face shrinks.
        parts.append(f'<div style="position: absolute; left: {photo_left}px; top: {photo_top}px; width: {side}px; '
                     f'height: {side}px; box-sizing: border-box; padding: 8px; {note_style(t, -3)}">'
                     f'{tape(t, round(side * 36 / 124), -9, round(side * 52 / 124), 4)}{face_picture(t, k["face"], side - 16)}</div>')
        if k["bubble"]:
            parts.append(bubble(t, k["bubble"], box_left + 166, f(max(photo_top + side * 32 / 124, k.get("bubble_floor", 0)))))
        parts.append(opponent_line(t, k, 16, line_top))
        if k["counter"]:
            parts.append(boss_counter(t, k["counter"], counter_top))
    elif step == "beside":
        row_top = board_top - BESIDE_ROOM
        parts.append(f'<div style="position: absolute; left: 16px; top: {row_top + 6}px; width: {BESIDE_PHOTO}px; '
                     f'height: {BESIDE_PHOTO}px; box-sizing: border-box; padding: 3px; {note_style(t, -3)}">'
                     f'{tape(t, 15, -6, 32, 4, h=9)}{face_picture(t, k["face"], BESIDE_PHOTO - 6)}</div>')
        column = 16 + BESIDE_PHOTO + 14
        if k["counter"]:
            parts.append(f'<div style="position: absolute; left: {column}px; top: {row_top}px; display: flex">'
                         f'{boss_counter(t, k["counter"], 0).replace("position: absolute; left: 0; right: 0; top: 0px; ", "")}'
                         f'</div>')
            line_top = row_top + COUNTER + COUNTER_GAP
        else:
            line_top = row_top + 6 + (BESIDE_PHOTO - 40) // 2
        parts.append(opponent_line(t, k, column, line_top, short=True))
    else:  # step 4: no photo; the line in the top row, ending before the narrowed note; "Computer" gives way
        parts.append(opponent_line(t, k, 56, 8, short=True, right=12 + NARROW_NOTE + 8, name=""))
        if k["counter"]:
            parts.append(boss_counter(t, k["counter"], board_top - COUNTER - COUNTER_GAP))
    parts.append(f'<div style="position: absolute; left: {(w - n * sp) // 2}px; top: {board_top}px">'
                 f'{theme_board_svg(dict(t, style="notebook"), pos, uid, size=n * sp, sp=sp)}</div>')
    if not ended:
        parts.append(f'<div style="position: absolute; left: 16px; right: 16px; top: {board_top + n * sp}px; height: 56px; '
                     f'display: flex; align-items: center; justify-content: space-between">'
                     f'{side_row(t, "red", "You", k["you"], k["to_move"] == "red", "flex-start")}'
                     f'{dots_left(t, "red", k["you_left"])}</div>')
    if k["overlay"] not in ("out", "result", "step"):  # out of dots, the tool bar slides away and the note takes its place
        parts.append(toolbar(t, top=h - TOOL_BAR, undo_ready=k["undo_ready"], counts=k["counts"]))
    if k["overlay"] == "opening":
        parts.append(opening_note(t, k, board_top - 70))
    elif k["overlay"] == "out":
        parts.append(out_of_dots_note(t, k["places"]))
    elif k["overlay"] == "step":
        parts.append(step_note(t, k.get("step_label", STEP_LABEL), k.get("step_sentence", STEP_SENTENCE)))
        if k.get("hand_at"):  # D-37: the hand points at a point on the board, its fingertip just under the point's mark
            (px, py), (dx, dy) = k["hand_at"], k.get("hand_shift", (0, 0))
            tip_x = (w - n * sp) // 2 + sp / 2 + px * sp + dx * sp
            tip_y = board_top + sp / 2 + py * sp + 0.4 * sp + dy * sp
            parts.append(pointing_hand(t, style=f"position: absolute; left: {f(tip_x - HAND_TIP[0])}px; "
                                                f"top: {f(tip_y - HAND_TIP[1])}px; transform: rotate(-4deg); z-index: 3"))
    elif k["overlay"] == "pearl-capture":  # D-37: a capture that took a dot on a pearl, at 850 ms
        (px, py) = k["plus_at"]
        cx = (w - n * sp) // 2 + sp / 2 + px * sp
        cy = board_top + sp / 2 + py * sp
        ink = t[k["captor"]]
        halo = f"text-shadow: 0 0 3px {t['paper']}, 0 0 6px {t['paper']}, 0 0 10px {t['paper']}"
        parts.append(f'<div style="position: absolute; left: {f(cx)}px; top: {f(cy)}px; transform: translate(-50%, -50%) '
                     f'rotate(-4deg); display: flex; flex-direction: column; align-items: center; white-space: nowrap">'
                     f'<span style="{SCORE}; color: {ink}; {halo}">+{k["points"]}</span>'
                     f'<span style="{HAND24}; color: {ink}; {halo}">{PEARL_WORDS}</span></div>')
    elif k["overlay"] == "level-note":
        parts.append(f'<div aria-hidden="true" style="position: absolute; inset: 0; background: {t["scrim"]}"></div>')
        parts.append(level_note(t, k["level_note"], small=w < 360))
    elif ended:
        parts.append(k["result"](t))
    return root(t, "".join(parts), w=w, h=h)


# ------------------------------------------------------ the computer's dots left ----
# D-35: the computer's dots left on its line, on every level, and the note when the player runs out first.
# The positions are real games: the computer played both sides from the level's start (scratch tool, seeds
# in the comments), so the scores, rings and counts are the engine's. Captured dots keep their owner.
COUNT_GAMES = {  # 2-18 seed 3, 4-18 seed 1, 2-20 seed 4, 1-11 seed 3; the player's side is SearchAi HARD
    "2-18-mid": dict(red=[(6, 0), (6, 1), (3, 2), (5, 2), (2, 3), (4, 3), (5, 3), (7, 3), (9, 3), (10, 3), (3, 4), (4, 4), (5, 4), (8, 4), (10, 4), (4, 5), (5, 5), (9, 5), (3, 8), (7, 8), (2, 9), (8, 9)], blue=[(3, 0), (4, 0), (5, 0), (2, 1), (3, 1), (4, 1), (5, 1), (7, 1), (4, 2), (6, 2), (7, 2), (8, 2), (9, 2), (3, 3), (6, 3), (8, 3), (7, 4), (9, 4), (2, 8), (8, 8), (3, 9), (7, 9)], last=(2, 1), areas=[
        area("red", [(9, 5), (8, 4), (9, 3), (10, 4)], [(9, 4)]),
        area("blue", [(6, 3), (7, 2), (8, 3), (7, 4)], [(7, 3)]),
        area("red", [(3, 4), (2, 3), (3, 2), (4, 3)], [(3, 3)]),
    ]),
    "2-18-last": dict(red=[(6, 0), (6, 1), (2, 2), (3, 2), (5, 2), (2, 3), (4, 3), (5, 3), (7, 3), (9, 3), (10, 3), (3, 4), (4, 4), (5, 4), (6, 4), (8, 4), (10, 4), (4, 5), (5, 5), (6, 5), (7, 5), (9, 5), (3, 8), (7, 8), (2, 9), (8, 9)], blue=[(2, 0), (3, 0), (4, 0), (5, 0), (1, 1), (2, 1), (3, 1), (4, 1), (5, 1), (7, 1), (1, 2), (4, 2), (6, 2), (7, 2), (8, 2), (9, 2), (3, 3), (6, 3), (8, 3), (7, 4), (9, 4), (2, 8), (8, 8), (3, 9), (7, 9)], last=(7, 5), areas=[
        area("red", [(9, 5), (8, 4), (9, 3), (10, 4)], [(9, 4)]),
        area("blue", [(6, 3), (7, 2), (8, 3), (7, 4)], [(7, 3)]),
        area("red", [(3, 4), (2, 3), (3, 2), (4, 3)], [(3, 3)]),
    ]),
    "4-18-last": dict(red=[(10, 2), (3, 3), (10, 3), (4, 4), (9, 4), (8, 7), (9, 7), (4, 8), (5, 8), (7, 8), (8, 8), (9, 8), (2, 9), (4, 9), (6, 9), (7, 9), (8, 9), (9, 9), (3, 10), (5, 10), (8, 10), (10, 10), (11, 10), (12, 10), (4, 11), (6, 11), (5, 12)], blue=[(4, 3), (7, 3), (9, 3), (3, 4), (8, 4), (10, 4), (9, 5), (10, 5), (9, 6), (10, 6), (3, 7), (10, 7), (2, 8), (3, 8), (10, 8), (3, 9), (5, 9), (10, 9), (11, 9), (4, 10), (6, 10), (7, 10), (9, 10), (5, 11), (8, 11), (9, 11), (10, 11), (11, 11), (9, 12)], last=(5, 12), areas=[
        area("red", [(4, 11), (3, 10), (4, 9), (5, 10)], [(4, 10)]),
        area("blue", [(9, 5), (8, 4), (9, 3), (10, 4)], [(9, 4)]),
        area("red", [(5, 8), (6, 9), (5, 10), (4, 9)], [(5, 9)]),
        area("red", [(5, 12), (4, 11), (5, 10), (6, 11)], [(5, 11)]),
    ]),
    "2-20-mid": dict(red=[(8, 2), (10, 2), (1, 3), (2, 3), (4, 3), (6, 3), (7, 3), (8, 3), (9, 3), (1, 4), (3, 4), (5, 4), (8, 4), (10, 4), (3, 5), (5, 5), (6, 5), (7, 5), (8, 5), (3, 6), (4, 9), (10, 9), (3, 10), (11, 10)], blue=[(2, 2), (3, 2), (4, 2), (9, 2), (3, 3), (5, 3), (10, 3), (2, 4), (4, 4), (6, 4), (7, 4), (9, 4), (2, 5), (4, 5), (9, 5), (4, 6), (5, 6), (6, 6), (7, 6), (8, 6), (9, 6), (5, 7), (6, 7), (7, 7), (8, 7), (3, 9), (11, 9), (4, 10), (10, 10)], last=(9, 6), areas=[
        area("blue", [(4, 2), (5, 3), (4, 4), (3, 3)], [(4, 3)]),
        area("red", [(7, 3), (8, 4), (7, 5), (6, 5), (5, 4), (6, 3)], [(7, 4), (6, 4)]),
    ]),
    "1-11-mid": dict(red=[(3, 3), (5, 3), (2, 4), (4, 4), (6, 4), (3, 5), (4, 5), (5, 5), (2, 6)], blue=[(4, 2), (5, 2), (4, 3), (3, 4), (5, 4), (1, 5), (2, 5), (3, 6), (4, 6)], last=(4, 6), areas=[
        area("red", [(3, 5), (2, 4), (3, 3), (4, 4)], [(3, 4)]),
        area("red", [(5, 5), (4, 4), (5, 3), (6, 4)], [(5, 4)]),
    ]),
}


def count_position(key):
    level = key[:4]
    return {**level_position(level), **COUNT_GAMES[key]}


COUNT_LEVELS = {  # frame: the game, and what the frame shows
    # 2-18, Few Seeds: 18 dots against 20, the level each side starts with (8 dots each).
    "2-18-opening": ("2-18", None, counts_of(
        "2-18", title="Level 18", name="Few Seeds", mission="Win with only 18 dots", face="opponent_moods_happy",
        counter=None, counts=(2, 0, 0, 0, 1), world=2, overlay="opening",
        start="The computer has 20 dots and starts level with you.")),
    "2-18": ("2-18", "2-18-mid", counts_of(
        "2-18", title="Level 18", mission="Win with only 18 dots", face="opponent_moods_worried", bubble="Your move…",
        counter=None, counts=(2, 0, 0, 0, 1), world=2, you=2, opp=1, you_left=4, opp_left=6, undo_ready=True)),
    # The player's last dot has played out, 2 to 1 up; the computer still has 3, and could still capture.
    "2-18-out": ("2-18", "2-18-last", counts_of(
        "2-18", title="Level 18", mission="Win with only 18 dots", face="opponent_moods_smug", bubble=None,
        counter=None, counts=(2, 0, 0, 0, 1), world=2, you=2, opp=1, you_left=0, opp_left=3, to_move="blue",
        overlay="out", places=3)),
    # 4-18, Reef: 19 dots against 28, so the computer places 10 after the player's last; 3 to 1 up.
    "4-18-out": ("4-18", "4-18-last", counts_of(
        "4-18", title="Level 18", mission="Win with only 19 dots", face="opponent_moods_smug", bubble=None,
        counter=None, counts=(1, 1, 1, 1, 1), world=4, you=3, opp=1, you_left=0, opp_left=10, to_move="blue",
        overlay="out", places=10)),
    # Boss 2-20, the Mole: 20 dots against 21 turns, two dots every fifth turn. Its count counts turns.
    "2-20": ("2-20", "2-20-mid", counts_of(
        "2-20", title="Level 20", mission="Win with only 20 dots", face="boss_world_2_smug", bubble="Your move…",
        counter="Boss: two dots in 4 turns", counts=(2, 0, 0, 0, 1), world=2, you=2, opp=1, you_left=4, opp_left=5,
        undo_ready=True)),
    # 1-11, First Game: 10 dots each. Both run out together; only the player's count turns Highlighter.
    "1-11": ("1-11", "1-11-mid", counts_of(
        "1-11", title="Level 11", mission="Win", face="opponent_moods_worried", bubble="Your move…",
        counter=None, counts=(0, 0, 0, 0, 1), world=1, you=2, opp=0, you_left=3, opp_left=3, undo_ready=True)),
}


def count_frame(t, key, uid, w=360, h=720):
    level, game, k = COUNT_LEVELS[key]
    pos = count_position(game) if game else level_position(level)
    return fitted_frame(t, k, pos, uid, w, h)


# ------------------------------------------------------------- star targets ----
# D-44: on a level whose stars count the dots or moves used (`stars: moves`), every place names the dots to
# use ("Using 3 dots or fewer"), the rescue mission says how a dot is saved, and the mission note carries a
# star counter. Drawn on 2-5, Fence Line, a 7 x 7 rescue with 5 dots each: two stars for 4 dots or fewer,
# three for 3. The games are real (`cli play 2-5`): b3, then b2 threatens a2 and b1 at once (three stars);
# b3, b4, b2, a2 (two stars); b3, a2, b4, b5, c5, where the computer cuts at b2 and the dots run out (one).

STAR_MISSION = "Join the circled dot to the edge"
STAR_HOW = "A line of your dots, going up, down, left or right. A diagonal link doesn’t count."
STAR_TIP = "Tip: threaten two ways out at once."
STAR_TARGETS = (STAR_MISSION, "Using 4 dots or fewer", "Using 3 dots or fewer")
STAR_ALLOWS = {2: 4, 3: 3}  # 2-5: the most dots a pass may use for two and for three stars
FENCE_BLUE = [(2, 1), (3, 2), (2, 3)]
STAR_GAMES = {  # each side's dots, the last dot placed; c3 is (2, 2)
    "start": dict(red=[(2, 2)], blue=FENCE_BLUE, last=None, circled=[(2, 2)]),
    "play": dict(red=[(2, 2), (1, 2)], blue=FENCE_BLUE + [(0, 2)], last=(0, 2), circled=[(2, 2)]),
    "three": dict(red=[(2, 2), (1, 2), (1, 1), (1, 0)], blue=FENCE_BLUE + [(0, 2), (0, 1)], last=(1, 0)),
    "two": dict(red=[(2, 2), (1, 2), (1, 3), (1, 1), (0, 1)], blue=FENCE_BLUE + [(0, 2), (0, 3), (1, 0)], last=(0, 1)),
    "one": dict(red=[(2, 2), (1, 2), (0, 1), (1, 3), (1, 4), (2, 4)],
                blue=FENCE_BLUE + [(0, 2), (1, 1), (0, 3), (0, 4), (3, 3)], last=(3, 3)),
}
POSITIONS["fence-start"] = {**level_position("2-05"), **STAR_GAMES["start"]}


def how_line(t, text, align="left", margin=2):
    """How a rescue is won, in Graphite under the mission line: on the Level card and at the level opening."""
    return f'<div style="{BODY}; color: {t["graphite"]}; text-align: {align}; margin-top: {margin}px">{text}</div>'


def stars_of(t, n, size=16):
    return f'<span style="display: flex; flex-shrink: 0">{"".join(star(t, size, i < n) for i in range(3))}</span>'


def target_rows(t, rows, align="left"):
    """Star targets, one row each: the stars, then the words. rows hold the words for one star, two and three;
    the level opening shows the last two."""
    first = 4 - len(rows)
    return (f'<div style="display: flex; flex-direction: column; gap: 2px; margin-top: 6px; align-items: '
            f'{"center" if align == "center" else "stretch"}">'
            + "".join(f'<div style="display: flex; align-items: center; gap: 8px">{stars_of(t, j)}'
                      f'<span style="{BODY}">{text}</span></div>' for j, text in enumerate(rows, first)) + '</div>')


def pip(t):
    """One dot the best star in reach still allows: the player's piece, 8 dp, as in the row of small pieces by
    the player's dots left (motion.md, "Dots running out")."""
    return svg(8, 8, el("circle", cx=4, cy=4, r=3.4, fill=t["red"]))


def star_counter(t, used, reach=None):
    """The star counter, the mission note's last row: the stars still in reach, filled, then a small piece for each
    dot the best of them still allows. Each dot placed takes one away; when none is left, that star is out of reach
    and the next one's pieces show. One star has no limit, so it shows no pieces, nor does the note once the game
    has ended (reach given: the stars earned)."""
    ended = reach is not None
    if not ended:
        reach = next((s for s in (3, 2) if used < STAR_ALLOWS[s]), 1)
    more = 0 if ended else STAR_ALLOWS.get(reach, used) - used
    word = {3: "Three stars", 2: "Two stars", 1: "One star"}[reach]
    if ended:
        label = f"{word} earned"
    elif more:
        label = f"{word}: using {more} more {'dot' if more == 1 else 'dots'} or fewer"
    else:
        label = "One star left"
    return (f'<div role="img" aria-label="{label}" style="display: flex; align-items: center; gap: 6px; margin-top: 5px">'
            f'{stars_of(t, reach, 14)}<span style="display: flex; gap: 3px">{"".join(pip(t) for _ in range(more))}</span></div>')


def star_note(t, used, head="Mission", reach=None, info=False, width=136):
    """The mission note in the corner, its mission line and the star counter under it."""
    return (f'<div style="position: absolute; right: 12px; top: 6px; width: {width}px; box-sizing: border-box; '
            f'padding: 8px 10px 9px; {note_style(t, 2)}">{tape(t, 44, -8, 44, -4)}'
            f'{note_head(t, head, info)}<div style="{LABEL}">{STAR_MISSION}</div>'
            f'{star_counter(t, used, reach)}</div>')


def star_result(t, stars, line, need=None, tip=False):
    """Result for 2-5 (game-screens.md, "Star targets"): the stars, what the game did, the next star's target
    if one is missing, and the rescue tip below three stars."""
    row = "".join(f'<span style="transform: translateY({4 if i != 1 else -4}px)">{star(t, 56 if i == 1 else 48, i < stars)}</span>'
                  for i in range(3))
    retry = (f'<button type="button" aria-label="Retry" style="width: 56px; height: 56px; flex-shrink: 0; '
             f'box-sizing: border-box; border: 2px solid {t["graphite"]}; {BUTTON_SHAPE}; background: {t["card"]}; '
             f'padding: 0; display: flex; align-items: center; justify-content: center">{icon(ICONS["retry"], t["pencil"], 26)}</button>')
    extra = f'<div style="{SMALL}; color: {t["graphite"]}">{need}</div>' if need else ""
    if tip:
        extra += f'<div style="{SMALL}; color: {t["pencil"]}; font-weight: 700">{STAR_TIP}</div>'
    return (f'<div role="dialog" aria-label="You won" style="position: absolute; left: 20px; right: 20px; '
            f'bottom: 22px; box-sizing: border-box; padding: 20px 18px 18px; display: flex; '
            f'flex-direction: column; align-items: center; gap: 6px; text-align: center; {note_style(t, -1.5)}">'
            f'{tape(t, 126, -9, 64, -3)}'
            f'<div style="{DISPLAY}; color: {t["red"]}">You won!</div>'
            f'<div style="display: flex; align-items: center; gap: 10px">{row}</div>'
            f'<div style="{BODY}; margin-top: 4px">{line}</div>{extra}'
            f'<div style="align-self: stretch; display: flex; gap: 12px; margin-top: 10px">{retry}'
            f'{main_button(t, "Next", "flex: 1", ICONS["next"])}</div></div>')


def fence(**k):
    """2-5 in the app's own height, as each frame shows it. The note is taller than a one-line mission's, so the
    speech bubble sits under it (bubble_floor)."""
    base = dict(title="Level 5", name="Fence Line", mission=STAR_MISSION, face="opponent_moods_happy", counter=None,
                counts=(1, 0, 0, 0, 1), world=2, bubble_floor=110)
    return counts_of("2-05", **{**base, **k})


STAR_LEVELS = {  # frame: the game, and what the frame shows
    "opening": ("start", fence(overlay="opening", how=STAR_HOW, targets=STAR_TARGETS,
                               start="The computer starts 2 dots ahead.")),
    # After b3 the computer blocks a3. One dot used, three stars still in reach: b2 next.
    "play": ("play", fence(face="opponent_moods_smug", bubble="Your move…", you_left=4, opp_left=4, undo_ready=True,
                           note=lambda t: star_note(t, 1))),
    "three": ("three", fence(face="opponent_moods_worried", bubble=None, you_left=2, opp_left=3, overlay="result",
                             note=lambda t: star_note(t, 3, "Mission done", reach=3),
                             result=lambda t: star_result(t, 3, "Joined to the edge · 3 dots used"))),
    "two": ("two", fence(face="opponent_moods_worried", bubble=None, you_left=1, opp_left=2, overlay="result",
                         note=lambda t: star_note(t, 4, "Mission done", reach=2),
                         result=lambda t: star_result(t, 2, "Joined to the edge · 4 dots used",
                                                      "Three stars: using 3 dots or fewer", tip=True))),
    # The computer cut at b2; the dot was never captured, and the level passed when the dots ran out.
    "one": ("one", fence(face="opponent_moods_smug", bubble=None, you_left=0, opp_left=0, overlay="result",
                         note=lambda t: star_note(t, 5, "The dots ran out", reach=1),
                         result=lambda t: star_result(t, 1, "It never reached the edge.",
                                                      "Two stars: join it to the edge using 4 dots or fewer", tip=True))),
}


def star_frame(t, key, uid, w=360, h=720):
    game, k = STAR_LEVELS[key]
    return fitted_frame(t, k, {**level_position("2-05"), **STAR_GAMES[game]}, uid, w, h)


# -------------------------------------------------------------- the level note ----
# D-38: during a level, a tap on the mission note opens the level note over the board: the Level card's rules
# (the boss's rule, the mission and how it is won, the board's special points, the star targets) with Resume
# as its one button. No board picture, no computer, no boosters: the board, its face, both counts and the tool
# bar are all on the screen already. Drawn on 2-5 (a rescue whose stars count dots), Reef 4-18 (open holes,
# rocks and pearls) and the Mole 2-20 (a boss), at 360 x 720 and at 320 x 532, the app's height on a
# 320 x 568 phone. The positions are those of the stars-2-05-play, game-reef and count-2-20 frames.

TEACH_LINE = "Tap the mission note to see this again."
BOSS_RULES = {"2-20": "Every 5 turns it places two dots. The counter above the board shows when."}
# The board's special points, one line each, after the mark the board draws, on the Level card and in the level
# note alike. D-37 set the words for rocks and pearls (docs/design/rocks-and-pearls.md).
POINT_LINES = {
    "holes-open": ("Holes are open:", "a ring can go round a hole, so a dot next to one can be captured."),
    "holes-border": ("Holes are safe:", "a dot next to a hole can never be captured."),
    "rocks": ("Rocks:", "no dot can go on a rock, but a ring can pass over one."),
    "pearls": ("Pearls:", "a dot captured on a pearl counts as 2 dots, whoever captures it."),
}


def teach_line(t):
    """The level opening's last line, until the player first opens the level note: where the opening goes."""
    return (f'<div style="display: flex; align-items: center; justify-content: center; gap: 6px; margin-top: 8px; '
            f'{SMALL}; color: {t["graphite"]}">{icon(ICONS["info"], t["graphite"], 14, 2)}{TEACH_LINE}</div>')


def point_mark(t, kind):
    """The mark a special point has on the board, 20 dp: a hole's gap in the grid, a rock's hatched square, a pearl
    with its 2."""
    if kind == "rocks":
        body = wall_mark(t, 10, 10, 24)
    elif kind == "pearls":
        body = pearl_mark(t, 10, 10, 24)
    else:  # a hole: a scrap of grid whose middle lines stop at a square gap, outlined like the board's edge
        g = dict(stroke=t["graphite"], stroke_width=1)
        body = "".join(el("line", x1=a, y1=0, x2=a, y2=20, **g) + el("line", x1=0, y1=a, x2=20, y2=a, **g) for a in (2, 18))
        body += "".join(el("line", x1=10, y1=a, x2=10, y2=b, **g) + el("line", x1=a, y1=10, x2=b, y2=10, **g)
                        for a, b in ((0, 6), (14, 20)))
        body += el("rect", x=6, y=6, width=8, height=8, fill="none", stroke=t["pencil"], stroke_width=1.5)
    return svg(20, 20, body, style="flex-shrink: 0; margin-top: 2px")


def point_lines(t, kinds):
    """One line for each kind of special point on the board, after its mark: the level note's and, since D-37, the
    Level card's, in the order holes, rocks, pearls."""
    lines = "".join(
        f'<div style="display: flex; align-items: flex-start; gap: 8px">{point_mark(t, kind)}'
        f'<div style="{BODY}"><b style="font-weight: 700">{POINT_LINES[kind][0]}</b> {POINT_LINES[kind][1]}</div></div>'
        for kind in kinds)
    return f'<div style="display: flex; flex-direction: column; gap: 4px">{lines}</div>' if lines else ""


def boss_banner(t, rule):
    """The boss's rule, as the Level card shows it: a red frame, BOSS LEVEL, then "Its rule:" and the rule."""
    return (f'<div style="border: 2px solid {t["red"]}; border-radius: 14px 18px 12px 20px / 18px 12px 20px 14px; '
            f'padding: 6px 12px 8px">'
            f'<div style="{SMALL}; font-weight: 800; letter-spacing: 0.4px; color: {t["red"]}">BOSS LEVEL</div>'
            f'<div style="{BODY}"><b style="font-weight: 700">Its rule:</b> {rule}</div></div>')


def level_note(t, k, small=False):
    """The level note, taped over the dimmed board and anchored at the bottom like Pause, so Resume sits near the
    thumb. In the Level card's order: the level's name, the boss's rule, the mission and how it is won, the board's
    special points, the star targets, then Resume. A small phone keeps every part, with less room between them."""
    gap = 8 if small else 10
    rule = boss_banner(t, k["rule"]) if k.get("rule") else ""
    points = point_lines(t, k.get("points", ()))
    side = 12 if small else 16
    return (f'<div role="dialog" aria-label="{k["name"]}, the level\'s rules" style="position: absolute; left: {side}px; '
            f'right: {side}px; bottom: {14 if small else 18}px; box-sizing: border-box; padding: {14 if small else 18}px 16px 16px; '
            f'display: flex; flex-direction: column; gap: {gap}px; {note_style(t, -1)}">{tape(t, 130 if small else 146, -9, 64, 3)}'
            f'<div><div style="{LABEL}; color: {t["graphite"]}">World {k["world"]} · Level {k["number"]}</div>'
            f'<div style="{DISPLAY}; color: {t["red"] if k.get("rule") else t["blue"]}">{k["name"]}</div></div>'
            f'{rule}'
            f'<div><div style="display: flex; align-items: center; gap: 8px">{icon(ICONS["target"], t["red"], 24)}'
            f'<span style="{TITLE}">{k["mission"]}</span></div>{how_line(t, k["how"]) if k.get("how") else ""}</div>'
            f'{points}'
            f'{target_rows(t, k["stars"]).replace("margin-top: 6px; ", "", 1)}'
            f'{main_button(t, "Resume", "margin-top: 2px")}</div>')


NOTE_LEVELS = {  # the level note's parts, from the level files and the app's words
    "2-05": dict(world=2, number=5, name="Fence Line", mission=STAR_MISSION, how=STAR_HOW, stars=STAR_TARGETS),
    "4-18": dict(world=4, number=18, name="Reef", mission="Win with only 19 dots", points=("holes-open", "rocks", "pearls"),
                 stars=("Win with only 19 dots", "Win by 2 dots", "Win by 4 dots")),
    "2-20": dict(world=2, number=20, name="Mole", rule=BOSS_RULES["2-20"], mission="Win with only 20 dots",
                 stars=("Win with only 20 dots", "Win by 2 dots", "Win by 5 dots")),
}


def reef_mid(**k):
    """Reef mid-game, the game-reef frame's position: 11 dots each placed, red to move, 3 to 1 up."""
    return counts_of("4-18", **{**dict(title="Level 18", mission="Win with only 19 dots", face="opponent_moods_worried",
                                        bubble="Hmm…", counter=None, counts=(1, 1, 1, 1, 1), world=4, you=3, opp=1,
                                        you_left=8, opp_left=17, undo_ready=True), **k})


NOTE_FRAMES_GAMES = {  # frame: the position, and what the frame shows
    "2-05": ({**level_position("2-05"), **STAR_GAMES["play"]},
             fence(face="opponent_moods_smug", bubble="Your move…", you_left=4, opp_left=4, undo_ready=True,
                   overlay="level-note", level_note=NOTE_LEVELS["2-05"])),
    "4-18": (POSITIONS["reef"], reef_mid(overlay="level-note", level_note=NOTE_LEVELS["4-18"])),
    "2-20": (count_position("2-20-mid"), {**COUNT_LEVELS["2-20"][2], "overlay": "level-note", "level_note": NOTE_LEVELS["2-20"]}),
    # Before the note opens: the (i) in the mission note's first row, and the opening's last line.
    "tap": ({**level_position("2-05"), **STAR_GAMES["play"]},
            fence(face="opponent_moods_smug", bubble="Your move…", you_left=4, opp_left=4, undo_ready=True,
                  note=lambda t, **w: star_note(t, 1, info=True, **w))),
    "opening": ({**level_position("2-05"), **STAR_GAMES["start"]},
                fence(overlay="opening", how=STAR_HOW, targets=STAR_TARGETS, teach=True,
                      start="The computer starts 2 dots ahead.")),
}


def level_note_frame(t, key, uid, w=360, h=720):
    pos, k = NOTE_FRAMES_GAMES[key]
    return fitted_frame(t, k, pos, uid, w, h)


# ------------------------------------------------------- the level note's step ----
# D-45: the first levels teach the tap on the mission note as the tutorial teaches everything else: one sentence
# and a hand, and the player does it. On the player's first turn of a level from 1-4, until the player has opened
# the level note once, the tutorial's step note lies in the tool bar's place and the tutorial's hand points at the
# mission note. Drawn on 1-4 Door, the first level after the tutorial, at 360 x 720 and at 320 x 532.

STEP_LABEL = "One more step · The rules"
STEP_SENTENCE = "Tap the mission note to see the rules again."
DOOR_MISSION = "Capture 2 dots in 4 moves"
# The tutorial's hand (BoardView.kt, HAND): pointing up with its first finger, in a 48 x 56 box, its fingertip
# at about (17.5, 1.75). Paper inside, a Pencil outline.
HAND_D = ("M14 4 q4 -3 7 0 l0 22 l2 -10 q4 -3 7 0 l0 10 l2 -6 q4 -3 7 0 l0 8 l1 -3 q4 -2 6 1 l0 14 "
          "q0 14 -14 14 l-6 0 q-8 0 -13 -8 l-9 -14 q-1 -5 4 -5 l6 6 z")
HAND_TIP = (17.5, 1.75)


def pointing_hand(t, style=""):
    """The tutorial's hand, 48 x 56 dp, as the board draws it at the point to tap."""
    return svg(48, 56, el("path", d=HAND_D, fill=t["paper"], stroke=t["pencil"], stroke_width=1.6,
                          stroke_linejoin="round"), style=style)


def boxes_row(t, n, done=0):
    """A capture mission's boxes, one per dot, ticked as they fall (mission_note)."""
    out = []
    for i in range(n):
        tick = el("path", d="M2.5 6.5 l2.5 2.5 l5 -6", fill="none", stroke=t["paper"], stroke_width=1.8,
                  stroke_linecap="round", stroke_linejoin="round") if i < done else ""
        out.append(svg(12, 12, el("rect", x=0.75, y=0.75, width=10.5, height=10.5, rx=2.5,
                                  fill=t["red"] if i < done else "none", stroke=t["red"] if i < done else t["graphite"],
                                  stroke_width=1.5) + tick))
    return f'<div style="display: flex; gap: 3px; margin-top: 3px">{"".join(out)}</div>'


def door_note(t, width=136, hand=False):
    """1-4's mission note on the first turn (LevelOnBoard.kt, MissionNoteContent): "Mission" and the (i), the
    mission, a box per dot, the moves left, and the star counter: three stars in reach, two more moves for them.
    With hand, the tutorial's hand under it, its fingertip on the note's lower edge, a little left of the middle
    so the hand stays under the note."""
    counter = (f'<div style="display: flex; align-items: center; gap: 6px; margin-top: 5px">{stars_of(t, 3, 14)}'
               f'<span style="display: flex; gap: 3px">{pip(t)}{pip(t)}</span></div>')
    pointer = (pointing_hand(t, style=f"position: absolute; left: calc(45% - {HAND_TIP[0]}px); "
                                      f"top: calc(100% - {HAND_TIP[1] + 3}px); transform: rotate(-2deg)") if hand else "")
    # z-index: in the top row of a small phone the note hangs over the board's top rows, and the app draws it on top.
    return (f'<div style="position: absolute; right: 12px; top: 6px; width: {width}px; box-sizing: border-box; '
            f'padding: 8px 10px 9px; z-index: 2; {note_style(t, 2)}">{tape(t, 44, -8, 44, -4)}'
            f'{note_head(t, "Mission", True)}<div style="{LABEL}">{DOOR_MISSION}</div>{boxes_row(t, 2)}'
            f'<div style="{SMALL}; color: {t["graphite"]}">4 moves left</div>{counter}{pointer}</div>')


def step_note(t, label=STEP_LABEL, sentence=STEP_SENTENCE):
    """The tutorial's step note (TutorialNote.kt): its label in small capitals, one sentence in handwriting, and
    Skip. Here it lies over the player's line and the tool bar, as a booster preview's note does, and covers both
    whole: the board, the face and the mission note stay where the opening left them, and Skip is near the thumb.
    D-37's steps for rocks and pearls bring their own label and sentence."""
    return (f'<div role="status" style="position: absolute; left: 10px; right: 10px; bottom: 6px; '
            f'min-height: {PLAYER_LINE + TOOL_BAR - 10}px; box-sizing: border-box; '
            f'padding: 10px 6px 10px 14px; display: flex; align-items: center; gap: 8px; {note_style(t, -1)}">'
            f'<div style="flex: 1; display: flex; flex-direction: column; gap: 2px">'
            f'<div style="font-weight: 800; font-size: 11px; line-height: 14px; letter-spacing: 0.06em; '
            f'text-transform: uppercase; color: {t["graphite"]}">{label}</div>'
            f'<div style="{HAND24}; color: {t["pencil"]}">{sentence}</div></div>'
            f'<button type="button" style="min-width: 48px; min-height: 48px; padding: 0 10px; border: none; '
            f'background: transparent; font-family: inherit; {LABEL}; color: {t["graphite"]}; '
            f'text-decoration: underline">Skip</button></div>')


def door(**k):
    """1-4 Door on the player's first turn, after the opening. No speech bubble while the step shows: the step's
    note says what to do now, and the hand stands where the bubble would sit under the note."""
    base = dict(title="Level 4", name="Door", mission=DOOR_MISSION, face="opponent_moods_happy", counter=None,
                counts=(0, 0, 0, 0, 1), world=1, bubble=None)
    return counts_of("1-04", **{**base, **k})


NOTE_LEVELS["1-04"] = dict(world=1, number=4, name="Door", mission=DOOR_MISSION,
                           stars=(DOOR_MISSION, "In 3 moves or fewer", "In 2 moves or fewer"))
NOTE_FRAMES_GAMES["step"] = (level_position("1-04"), door(overlay="step", note=lambda t, **w: door_note(t, hand=True, **w)))
NOTE_FRAMES_GAMES["step-open"] = (level_position("1-04"), door(overlay="level-note", level_note=NOTE_LEVELS["1-04"]))


# ------------------------------------------------------ teaching rocks and pearls ----
# D-37 (docs/design/rocks-and-pearls.md): the first level with rocks, 4-1, and the first with pearls, 4-2, each
# teach their idea on the board the way the tutorial does, with one sentence and a hand; a capture that takes a dot
# on a pearl says why it counts 2; the Level card and How to play say what rocks and pearls do. Both levels are drawn from their level files (G-44).

PEARL_WORDS = "A pearl counts double!"
ROCK_STEP = ("New · Rocks", "No dot can go on a rock, but a ring can pass over one.")
PEARL_STEP = ("New · Pearls", "This dot is on a pearl: capture it and it counts as 2 dots.")
OYSTER_MISSION = "Capture 3 dots in 3 moves"
# 4-2: World 4's 10 x 10 board, a blue pair whose lower dot starts on the pearl at d8, and red all round it but
# d9. Two dots, worth 3: only the pearl passes.
POSITIONS["oyster-start"] = level_position("4-02")
assert POSITIONS["oyster-start"]["blue"] == [(3, 6), (3, 7)] and (3, 7) in POSITIONS["oyster-start"]["pearls"]
OYSTER_CAPTURE = dict(POSITIONS["oyster-start"], red=POSITIONS["oyster-start"]["red"] + [(3, 8)], last=(3, 8),
                      swell=[((3, 7), "red")],
                      areas=[area("red", [(3, 5), (4, 6), (4, 7), (3, 8), (2, 7), (2, 6)], [(3, 6), (3, 7)])])


def puzzle_note(t, mission, boxes, moves, width=136, done=0, pips=2):
    """A capture puzzle's mission note on the first turn, as door_note draws 1-4's: "Mission" and the (i), the
    mission, a box per dot to capture, the moves left, and the star counter: three stars and a piece for each move
    they still allow (pips)."""
    counter = (f'<div style="display: flex; align-items: center; gap: 6px; margin-top: 5px">{stars_of(t, 3, 14)}'
               f'<span style="display: flex; gap: 3px">{"".join(pip(t) for _ in range(pips))}</span></div>')
    return (f'<div style="position: absolute; right: 12px; top: 6px; width: {width}px; box-sizing: border-box; '
            f'padding: 8px 10px 9px; z-index: 2; {note_style(t, 2)}">{tape(t, 44, -8, 44, -4)}'
            f'{note_head(t, "Mission", True)}<div style="{LABEL}">{mission}</div>{boxes_row(t, boxes, done)}'
            f'<div style="{SMALL}; color: {t["graphite"]}">{moves} moves left</div>{counter}</div>')


def sea(level, title, mission, boxes, moves=4, pips=2, **k):
    """A World 4 puzzle on the player's first turn, after the opening: no speech bubble while a step shows."""
    base = dict(title=title, mission=mission, face="opponent_moods_happy", counter=None, counts=(1, 1, 0, 0, 1),
                world=4, bubble=None, note=lambda t, **w: puzzle_note(t, mission, boxes, moves, pips=pips, **w))
    return counts_of(level, **{**base, **k})


PEARL_GAMES = {  # frame: the position, and what the frame shows
    # 4-1 Rocks, its first turn: the hand under the rock at d6, which shuts the way out and which the ring passes over.
    "rock-step": (dict(level_position("4-01")),
                  sea("4-01", "Level 1", "Capture 1 dot in 4 moves", 1, overlay="step", step_label=ROCK_STEP[0],
                      step_sentence=ROCK_STEP[1], hand_at=(3, 5), hand_shift=(0.5, 0))),
    # 4-2 Oyster, its first turn: the hand under the blue dot on the pearl, a little to its right.
    "pearl-step": (POSITIONS["oyster-start"],
                   sea("4-02", "Level 2", OYSTER_MISSION, 3, moves=3, pips=1, overlay="step", step_label=PEARL_STEP[0],
                       step_sentence=PEARL_STEP[1], hand_at=(3, 7), hand_shift=(0.15, 0))),
    # 4-2: d9 closes the ring, 850 ms on: the pearl swells in red; +3 and the words sit beside the area, where they
    # cover no dot, rock or pearl. The points have not landed yet: the score and the boxes take them at 1100 ms. The
    # move used the one the three stars allowed, so the counter shows no piece.
    "pearl-capture": (OYSTER_CAPTURE,
                      sea("4-02", "Level 2", OYSTER_MISSION, 3, moves=2, pips=0, face="opponent_moods_surprised", you_left=2,
                          to_move="blue", overlay="pearl-capture", captor="red", points=3, plus_at=(5.9, 8.5),
                          counts=(1, 1, 0, 0, 1))),
}


def pearl_frame(t, key, uid, w=360, h=720):
    pos, k = PEARL_GAMES[key]
    return fitted_frame(t, k, pos, uid, w, h)


# How to play ends with rocks and pearls (D-37), a red ring passing over a rock and taking a blue dot on a pearl, then
# holes (A-42), a red ring round an open hole. The screen is drawn scrolled to the end, under its fixed header
# (RulesScreen.kt).
RULE_PICTURES = {  # 5 x 5 boards, 72 dp, links shown, as RulePictures draws them
    "border": dict(red=[(0, 1), (1, 1), (0, 3), (1, 3), (1, 2)], blue=[(0, 2)], areas=[], last=(1, 2), n=5),
    "end": dict(red=[(1, 1), (3, 3)], blue=[(3, 1), (1, 3)], areas=[], last=None, n=5),
    "rocks-and-pearls": dict(red=[(1, 1), (2, 1), (3, 2), (2, 3), (1, 3), (0, 2)], blue=[(2, 2)], n=5, last=(3, 2),
                             areas=[area("red", [(1, 1), (2, 1), (3, 2), (2, 3), (1, 3), (0, 2)], [(2, 2)])],
                             rocks=[(1, 2)], pearls=[(2, 2)]),
    # Holes (A-42): a hole in the middle, a blue dot next to it and red dots on its other three sides. The hole shows
    # as a gap in the grid, as on the board; a capture round it would cover it with the wash.
    "holes": dict(red=[(2, 0), (1, 1), (3, 1)], blue=[(2, 1)], n=5, last=(3, 1), areas=[], holes=[(2, 2)]),
}
RULES = [  # picture, title, text: the last entries of How to play
    ("border", "The border", "Dots on the edge of the board can never be captured, because no ring can go round them."),
    ("end", "How a game ends", "Both sides have the same number of dots to place, and the game ends when all are "
                               "placed. In an open-ended game there is no limit: a player taps Stop when the dots "
                               "they keep are safe, and the other side captures what is left, then taps Done. Either "
                               "way, whoever captured more dots wins."),
    ("rocks-and-pearls", "Rocks and pearls", "Some boards have rocks and pearls. No dot can go on a rock, but a ring "
                                             "can pass over one. A dot captured on a pearl counts as 2 dots, whoever "
                                             "captures it."),
    ("holes", "Holes", "Some boards have holes, places with no point. On some levels, holes are safe: a dot next to "
                       "a hole can never be captured. On others, holes are open: a ring can go round a hole, so a dot "
                       "next to one can be captured. The Level card says which."),
]


def rules_frame(t, uid, keys=("border", "end", "rocks-and-pearls")):
    """How to play scrolled to its end, under its fixed header: the entries keys, the last of which ends the list."""
    entries = "".join(
        f'<div style="display: flex; gap: 12px; align-items: flex-start">'
        f'<div style="flex-shrink: 0; box-shadow: 0 1px 3px rgba(0, 0, 0, 0.25); display: flex">'
        f'{theme_board_svg(dict(t, style="notebook"), RULE_PICTURES[key], uid + key[:3], size=72, sp=14.4, links=True)}</div>'
        f'<div style="display: flex; flex-direction: column; gap: 2px">'
        f'<div style="{HEADLINE}; font-weight: 700; color: {t["pencil"]}">{title}</div>'
        f'<div style="{BODY}">{text}</div></div></div>' for key, title, text in RULES if key in keys)
    return root(t, f'<div style="position: absolute; left: 0; right: 0; top: 80px; bottom: 0; overflow: hidden">'
                   f'<div style="position: absolute; left: 16px; right: 16px; bottom: 100px; display: flex; '
                   f'flex-direction: column; gap: 14px">{entries}</div></div>{page_head(t, "How to play")}'
                   f'<div style="position: absolute; left: 16px; right: 16px; bottom: 16px">'
                   f'{main_button(t, "Play the tutorial")}</div>', grid=True)


def boosters_frame(t, uid):
    """The Boosters screen, from a booster on the Level card: what each does, how many the player has."""
    rows = []
    for name, ic, n, line in BOOSTERS:
        ink = t["blue"] if n else t["graphite"]
        border = f"2px solid {t['blue']}" if n else f"2px dashed {t['graphite']}"
        rows.append(f'<div style="display: flex; align-items: center; gap: 12px; padding: 6px 0; '
                    f'border-bottom: 1px dashed {t["grid"]}">'
                    f'<span style="width: 52px; height: 52px; flex-shrink: 0; box-sizing: border-box; border: {border}; '
                    f'border-radius: 14px 18px 12px 20px / 18px 12px 20px 14px; display: flex; align-items: center; '
                    f'justify-content: center">{booster_pic(t, ic, ink)}</span>'
                    f'<div style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
                    f'<span style="{HAND24}">{name}</span>'
                    f'<span style="{BODY}; font-size: 14px; line-height: 20px; color: {t["graphite"]}">{line}</span></div>'
                    f'<span style="{SCORE}; color: {t["red"] if n else t["graphite"]}">×{n}</span></div>')
    card = (f'<div role="dialog" aria-label="Boosters" style="position: absolute; left: 12px; right: 12px; bottom: 16px; '
            f'box-sizing: border-box; padding: 12px 16px 16px; display: flex; flex-direction: column; gap: 4px; '
            f'{note_style(t, 0.8)}">{tape(t, 140, -9, 56, -3)}'
            f'<div style="display: flex; align-items: center"><span style="flex: 1; {DISPLAY}; color: {t["blue"]}">Boosters</span>'
            f'{icon_button(t, "close", "Close", style="margin-right: -10px")}</div>'
            f'{"".join(rows)}'
            f'<div style="{SMALL}; color: {t["graphite"]}; margin-top: 8px">Earned by playing: stars, chests and the daily '
            f'streak. Never sold. One booster a turn, and Undo on top. Every level can be won without them.</div></div>')
    scrim = f'<div aria-hidden="true" style="position: absolute; inset: 0; background: {t["scrim"]}"></div>'
    return map_frame(t, uid, scrim + card)


# ------------------------------------------------- free play and two players ----
# An open-ended game (decision 0025, D-16): no dot limit. The side to move may stop; the other side then
# places as many dots as it likes to capture what is left, and ends the game with Done.

FREE_MOMENTS = {  # mode, the computer's mood and bubble, who stopped, who moves, scores (you, them)
    "free-open": dict(mode="free", mood="determined", bubble="Your move…", stopper=None, turn="red", score=(4, 1)),
    "free-stop": dict(mode="free", mood="determined", bubble="Your move…", stopper=None, turn="red", score=(4, 1)),
    "free-computer-stops": dict(mode="free", mood="smug", bubble="I’ll stop here.", stopper="blue", turn="red",
                                score=(1, 4)),
    "two-done": dict(mode="two", stopper="red", turn="blue", score=(4, 1)),
}
FREE_POSITION = {"free-open": "free", "free-stop": "free-stop", "free-computer-stops": "free-computer-stops",
                 "two-done": "two-done"}
# The computer stops only when its lead is bigger than its open dots (SearchAi.shouldStop).
_you, _them = FREE_MOMENTS["free-computer-stops"]["score"]
assert _them - _you > len(POSITIONS["free-computer-stops"]["open"])


def stopped_chip(t):
    """Beside the name of the side that stopped, until the game ends: a flag and "stopped"."""
    return (f'<span style="height: 26px; box-sizing: border-box; border: 1.5px solid {t["graphite"]}; border-radius: 13px; '
            f'display: inline-flex; align-items: center; gap: 4px; padding: 0 9px 0 6px; {SMALL}; font-weight: 700; '
            f'color: {t["graphite"]}">{icon(ICONS["flag"], t["graphite"], 16, 2)}stopped</span>')


def open_ring(t, size=16):
    """The dashed Highlighter ring of a dot not joined to the edge, as a glyph in a line of text."""
    return svg(size, size, el("circle", cx=size / 2, cy=size / 2, r=size / 2 - 1.5, fill="none", stroke=t["hi"],
                                stroke_width=1.5, stroke_dasharray="3 2.5"))


def free_tool(t, name, ic, col):
    """A free-play tool: its icon and its name, in the campaign's tool shape (no count)."""
    return (f'<button type="button" style="grid-column: {col}; height: 56px; box-sizing: border-box; '
            f'border: 2px solid {t["blue_pale"]}; border-radius: 14px 18px 12px 20px / 18px 12px 20px 14px; '
            f'background: {t["card"]}; padding: 0; display: flex; flex-direction: column; align-items: center; '
            f'justify-content: center; gap: 1px; font-family: inherit; {SMALL}; font-weight: 700; color: {t["blue"]}">'
            f'{icon(ICONS[ic], t["blue"], 24, 1.9)}{name}</button>')


def free_toolbar(t, mode, top=730, side=12, gap=10):
    """Free play: Stop at the left, Undo at the right, where the campaign keeps its Undo. Two players: Stop
    alone (no undo between two people)."""
    tools = free_tool(t, "Stop", "flag", 1) + (free_tool(t, "Undo", "back", 5) if mode == "free" else "")
    return (f'<div role="toolbar" aria-label="Tools" style="position: absolute; left: {side}px; right: {side}px; '
            f'top: {top}px; display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); gap: {gap}px">{tools}</div>')


def collect_bar(t, mode, top=730, side=12):
    """For the side that collects after the other stopped, in place of the tool bar: Undo (free play only),
    what to do, and Done, the one big button."""
    undo = (f'<button type="button" aria-label="Undo" style="width: 56px; height: 56px; flex-shrink: 0; '
            f'box-sizing: border-box; border: 2px solid {t["blue_pale"]}; border-radius: 14px 18px 12px 20px / '
            f'18px 12px 20px 14px; background: {t["card"]}; padding: 0; display: flex; align-items: center; '
            f'justify-content: center">{icon(ICONS["back"], t["blue"], 24, 1.9)}</button>') if mode == "free" else ""
    return (f'<div style="position: absolute; left: {side}px; right: {side}px; top: {top}px; display: flex; '
            f'align-items: center; gap: 12px">{undo}'
            f'<span style="flex: 1; min-width: 0; {LABEL}; color: {t["pencil"]}">{"" if mode == "free" else "Blue, "}'
            f'{"C" if mode == "free" else "c"}apture what is left, then tap Done.</span>'
            f'{main_button(t, "Done", "", ICONS["tick"], width="118px")}</div>')


def stop_note(t, mode, side=10, bottom=10, pad=6, angle=-0.6):
    """Stop's note: the second tap. Like a booster preview's note it lies over the player's line and the tool
    bar and leaves the board where it is. The board circles the dots that can still be taken."""
    other = "the computer" if mode == "free" else "Blue"
    n = len(POSITIONS["free-stop"]["open"])
    risk = (f"{n} of your dots aren’t joined to the edge." if n else "All your dots are joined to the edge.")
    cancel = (f'<button type="button" style="height: 56px; box-sizing: border-box; border: 2px solid {t["blue"]}; '
              f'{BUTTON_SHAPE}; background: {t["card"]}; color: {t["blue"]}; font-family: inherit; {LABEL}; '
              f'padding: 0">Cancel</button>')
    return (f'<div role="dialog" aria-label="Stop" style="position: absolute; left: {side}px; right: {side}px; '
            f'bottom: {bottom}px; box-sizing: border-box; padding: {pad}px {pad + 4}px; display: flex; '
            f'flex-direction: column; gap: 2px; {note_style(t, angle)}">{tape(t, 20, -8, 44, -3)}'
            f'<div style="display: flex; align-items: center; gap: 8px">{icon(ICONS["flag"], t["blue"], 22, 2)}'
            f'<span style="{BODY}; font-size: 14px; line-height: 22px; white-space: nowrap"><b style="color: {t["blue"]}">'
            f'Stop?</b> {other[0].upper() + other[1:]} takes what is left.</span></div>'
            f'<div style="display: flex; align-items: center; gap: 6px; padding-left: 2px; {SMALL}; font-weight: 700; '
            f'color: {t["graphite"]}">{open_ring(t)}{risk}</div>'
            f'<div style="display: grid; grid-template-columns: 1fr 2fr; gap: 10px; margin-top: 2px">{cancel}'
            f'{main_button(t, "Stop here")}</div></div>')


def free_frame(t, key, uid):
    m = FREE_MOMENTS[key]
    mode, stopper = m["mode"], m["stopper"]
    you, them = m["score"]
    you_name, opp_name = ("You", "Computer") if mode == "free" else ("Red", "Blue")
    parts = [f'<div style="position: absolute; left: 4px; top: 28px">{icon_button(t, "pause", "Pause", isize=30)}</div>',
             f'<div style="position: absolute; left: 0; right: 0; top: 40px; text-align: center; {LABEL}; '
             f'color: {t["graphite"]}">{"Free play" if mode == "free" else "Two players"}</div>']
    # The photo holds the computer's face. Between two people there is none, and Blue's line, the board and Red's
    # line are centred between the top row and the tool bar (D-40).
    lift = 0 if mode == "free" else TWO_LIFT
    if mode == "free":
        parts.append(f'<div style="position: absolute; left: 64px; top: 100px; width: 124px; height: 124px; '
                     f'box-sizing: border-box; padding: 8px; {note_style(t, -3)}">{tape(t, 36, -9, 52, 4)}'
                     f'{face(t, m["mood"], 108)}</div>')
        parts.append(bubble(t, m["bubble"], 198, 132))
    chip = stopped_chip(t) if stopper == "blue" else ""
    # Between two people the side to move is circled (D-40); against the computer the stroke under the name stays.
    opp_line = (turn_line(t, "blue", opp_name, them, m["turn"] == "blue", "loop") if mode == "two" else
                side_row(t, "blue", opp_name, them, m["turn"] == "blue", "center"))
    parts.append(f'<div style="position: absolute; left: 0; right: 0; top: {242 - lift}px; display: flex; justify-content: center; '
                 f'align-items: center; gap: 12px">{opp_line}{chip}</div>')
    parts.append(f'<div style="position: absolute; left: 0; top: {BOARD_TOP - lift}px">'
                 f'{board_svg(t, FREE_POSITION[key], uid)}</div>')
    chip = stopped_chip(t) if stopper == "red" else ""
    noted = key == "free-stop"
    you_line = (turn_line(t, "red", you_name, you, m["turn"] == "red", "loop") if mode == "two" else
                side_row(t, "red", you_name, you, m["turn"] == "red", "flex-start"))
    if not noted:
        parts.append(f'<div style="position: absolute; left: 16px; right: 16px; top: {682 - lift}px; display: flex; '
                     f'align-items: center; gap: 12px">{you_line}'
                     f'{chip}<span style="margin-left: auto; {LABEL}; color: {t["graphite"]}">no limit</span></div>')
    if noted:
        parts.append(stop_note(t, mode))
    elif stopper:
        parts.append(collect_bar(t, mode))
    else:
        parts.append(free_toolbar(t, mode))
    return root(t, "".join(parts))


# ------------------------------------------------- whose turn, two players ----
# Between two people on one phone (D-40): the side to move is circled, never named over the board. A pen
# loop in its ink goes round its piece and name, in place of the stroke under the name. The frames show it on a
# phone (360 x 800) and a tablet held sideways (1280 x 800), at a change of turn and when Blue collects, and the
# options not chosen: the banner as it was, a banner in the top row, and strips along the screen's edges. There is
# no photo above the board: it is for the computer's face. On a phone, Blue's line, the board and Red's line are
# centred between the top row and the tool bar, so the room the photo would take is shared above and below them.
# The game is the free play position (open-ended, 15 x 15, Red 4, Blue 1); Blue is always the side to move.

POSITIONS["two-turn"] = dict(FREE, last=(6, 12))  # Red has just placed (6, 12); Blue to move
TABLET = (1280, 800)
TABLET_SP = 39            # the largest whole-dp spacing that fits 15 points under the top row, above the line and tool bar
TABLET_BOARD = TABLET_SP * 15
TABLET_LEFT = (TABLET[0] - TABLET_BOARD) // 2
TABLET_TOP = 83           # 24 dp status bar, 56 dp top row, 3 dp spare
BANNER_AT = 0.38          # the old banner's top, as a share of the app's height (GameBoard.kt)
# How far a two-player phone frame lifts Blue's line (top 242), the board and Red's line (bottom 722) from where they
# sit under the computer's photo, to centre them between the top row (bottom 80) and the tool bar (top 730): 77 dp.
TWO_LIFT = 242 - (80 + ((730 - 80) - (722 - 242)) // 2)


def turn_loop(ink):
    """The pen loop round the side to move: once round from its lower left, clockwise, and a little past its start,
    the end running just inside it as a pen does. It stretches to the box it is laid over; its line keeps 2.2 dp."""
    pts = []
    n = 64
    for i in range(n + 1):
        a = math.radians(165 + 380 * i / n)
        k = 1 - 0.09 * i / n + 0.025 * math.sin(3 * a)
        pts.append((50 + 48 * k * math.cos(a), 20 + 18 * k * math.sin(a) - 1.2 * math.cos(a)))
    d = "M" + " L".join(f"{f(x)} {f(y)}" for x, y in pts)
    return (f'<svg viewBox="0 0 100 40" preserveAspectRatio="none" aria-hidden="true" style="position: absolute; '
            f'left: -10px; top: -7px; width: calc(100% + 20px); height: calc(100% + 14px); overflow: visible">'
            + el("path", d=d, fill="none", stroke=ink, stroke_width=2.2, stroke_linecap="round", stroke_linejoin="round",
                 vector_effect="non-scaling-stroke") + "</svg>")


def turn_piece(t, side, size):
    if t.get("style"):
        return theme_piece(t, side, size)
    h = size / 2
    return svg(size, size, el("circle", cx=f(h), cy=f(h), r=f(h * 6 / 7), fill=t["red"]) if side == "red" else
               el("path", d=f"M{f(h)} 0 L{f(size)} {f(h)} L{f(h)} {f(size)} L0 {f(h)} Z", fill=t["blue"]))


def turn_line(t, side, name, score, mover, design, compact=False):
    """A side's line. The side to move is circled (design "loop"), or has the pen stroke under its name (the rest)."""
    ink = t[side]
    shape = turn_piece(t, side, 11 if compact else 14)
    text = "font-weight: 700; font-size: 16px; line-height: 24px" if compact else TITLE
    ul = (f'<span style="position: absolute; left: -4px; bottom: -7px">{underline(ink, len(name) * (9 if compact else 11) + 10)}'
          f'</span>') if mover and design != "loop" else ""
    named = f'<span style="position: relative; {text}; color: {ink}">{name}{ul}</span>'
    loop = turn_loop(ink) if mover and design == "loop" else ""
    gap = 6 if compact else 8
    who = (f'<span style="position: relative; display: inline-flex; align-items: center; gap: {gap}px">'
           f'{loop}{shape}{named}</span>')
    count = "" if compact else tally(score, ink)
    number = f'<span style="{SCORE}; {"font-size: 18px; " if compact else ""}color: {ink}">{score}</span>'
    label = f'{name}, score {score}{", to move" if mover else ""}'
    return (f'<div role="group" aria-label="{label}" style="display: flex; align-items: center; gap: {(10 if compact else 18) if mover and design == "loop" else gap}px">'
            f'{who}{count}{number}</div>')


def edge_marks(t, side, p, sp):
    """The marks of the last dot: a short stroke on the board's top edge above its column and one on the left edge
    beside its row, 8 dp long and 2.5 dp thick, in its side's ink (motion.md, The computer's move). Between two
    people every dot leaves them, until the next dot lands."""
    x, y = sp / 2 + p[0] * sp, sp / 2 + p[1] * sp
    ink = t[side]
    return (el("line", x1=f(x), y1=0, x2=f(x), y2=8, stroke=ink, stroke_width=2.5, stroke_linecap="butt") +
            el("line", x1=0, y1=f(y), x2=8, y2=f(y), stroke=ink, stroke_width=2.5, stroke_linecap="butt"))


def turn_board(t, key, uid, left, top, size, sp):
    pos = POSITIONS[key]
    last_side = "red" if pos["last"] in pos["red"] else "blue"
    board = any_board_svg(t, key, uid, size, sp) if t.get("style") else board_svg(t, key, uid, size, sp)
    marks = svg(size, size, edge_marks(t, last_side, pos["last"], sp))
    return (f'<div style="position: absolute; left: {left}px; top: {top}px; width: {size}px; height: {size}px">{board}'
            f'<div style="position: absolute; left: 0; top: 0">{marks}</div></div>')


def turn_banner(t, top):
    """The banner as it was: across the screen, 64 dp, 94% card, a line in Blue's ink above and below."""
    return (f'<div role="status" style="position: absolute; left: 0; right: 0; top: {top}px; height: 64px; '
            f'box-sizing: border-box; background: {t["card"]}F0; border-top: 2px solid {t["blue"]}; '
            f'border-bottom: 2px solid {t["blue"]}; display: flex; align-items: center; justify-content: center; '
            f'gap: 12px">{turn_piece(t, "blue", 22)}<span style="font-family: Caveat, cursive; font-weight: 700; '
            f'font-size: 34px; line-height: 40px; color: {t["blue"]}">Blue’s turn</span></div>')


def turn_top_banner(t, centre):
    """Option 2: a short banner in the top row, in place of the game's name."""
    return (f'<div role="status" style="position: absolute; left: {centre - 80}px; width: 160px; top: 32px; height: 40px; '
            f'box-sizing: border-box; background: {t["card"]}; border: 2px solid {t["blue"]}; border-radius: 20px; '
            f'display: flex; align-items: center; justify-content: center; gap: 8px">{turn_piece(t, "blue", 14)}'
            f'<span style="font-family: Caveat, cursive; font-weight: 700; font-size: 24px; line-height: 28px; '
            f'color: {t["blue"]}">Blue’s turn</span></div>')


def turn_edges(t, w, h):
    """Option 3: a 6 dp strip of Blue's ink down each side of the screen, under the status bar."""
    strip = f'position: absolute; top: 24px; bottom: 0; width: 6px; background: {t["blue"]}'
    return (f'<div aria-hidden="true" style="{strip}; left: 0"></div>'
            f'<div aria-hidden="true" style="{strip}; right: 0"></div>')


def turn_frame(t, uid, design="loop", moment="turn", tablet=False):
    collect = moment == "collect"
    key = "two-done" if collect else "two-turn"
    w, h = TABLET if tablet else (W, H)
    blue = turn_line(t, "blue", "Blue", 1, True, design, compact=tablet)
    red = turn_line(t, "red", "Red", 4, False, design)
    chip = stopped_chip(t) if collect else ""
    parts = [f'<div style="position: absolute; left: 4px; top: 28px">{icon_button(t, "pause", "Pause", isize=30)}</div>']
    if tablet:
        # Held sideways the board fills the height, so Blue's line moves into the top row (game-screens.md, step 4).
        parts.append(f'<div style="position: absolute; left: 66px; top: 24px; height: 56px; display: flex; '
                     f'align-items: center">{blue}</div>')
        parts.append(turn_board(t, key, uid, TABLET_LEFT, TABLET_TOP, TABLET_BOARD, TABLET_SP))
        line_top, bar_top = TABLET_TOP + TABLET_BOARD + 8, TABLET_TOP + TABLET_BOARD + 60
    else:
        if design != "top":
            parts.append(f'<div style="position: absolute; left: 0; right: 0; top: 40px; text-align: center; {LABEL}; '
                         f'color: {t["graphite"]}">Two players</div>')
        # No photo between two people: it would hold Blue's piece on every turn. Blue's line, the board and Red's
        # line are centred instead. The banner as it was keeps today's layout, with Blue's piece in the photo.
        lift = 0 if design == "banner" else TWO_LIFT
        if design == "banner":
            photo = svg(108, 108, el("path", d="M54 8.64L99.36 54L54 99.36L8.64 54Z", fill=t["blue"]))
            parts.append(f'<div style="position: absolute; left: 64px; top: 100px; width: 124px; height: 124px; '
                         f'box-sizing: border-box; padding: 8px; {note_style(t, -3)}">{tape(t, 36, -9, 52, 4)}{photo}</div>')
        parts.append(f'<div style="position: absolute; left: 0; right: 0; top: {242 - lift}px; display: flex; '
                     f'justify-content: center">{blue}</div>')
        parts.append(turn_board(t, key, uid, 0, BOARD_TOP - lift, W, 24))
        line_top, bar_top = 682 - lift, 730
    parts.append(f'<div style="position: absolute; left: 16px; right: 16px; top: {line_top}px; height: 40px; display: flex; '
                 f'align-items: center; gap: 12px">{red}{chip}<span style="margin-left: auto; {LABEL}; '
                 f'color: {t["graphite"]}">no limit</span></div>')
    parts.append(collect_bar(t, "two", top=bar_top) if collect else free_toolbar(t, "two", top=bar_top))
    if design == "banner":
        parts.append(turn_banner(t, round(24 + BANNER_AT * (h - 36))))
    elif design == "top":
        parts.append(turn_top_banner(t, w // 2))
    elif design == "edge":
        parts.append(turn_edges(t, w, h))
    return root(t, "".join(parts), w=w, h=h)


# ------------------------------------------------- a wide screen: sideways ----
# D-48: the game board on a screen held sideways, a 1280 x 800 dp tablet and an 800 x 360 dp phone. The frames
# include the 24 dp status bar and a gesture bar at the bottom. Three layouts are drawn: the app as it lays out a
# level today (the phone's layout stretched: the board fills the height, the opponent's line moves into the top
# row, the bars run to the corners); option 1, the phone's layout kept to the board's width; and option 2, the
# design chosen: the parts above and below the board move into the paper beside it. The opponent, or Blue, takes
# the left side, the player, or Red, the right; their lines sit level with the board's middle row, so the two
# sides face each other across it. The board grows to the full height. The games are D-35's boss 2-20 and 2-18
# and the free play position of D-40, Blue to move.

STATUS_BAR = 24
WIDE_NAV = {TABLET: 16, (800, 360): 12}     # the gesture bar at the bottom, held sideways
PHONE_WIDE = (800, 360)
SIDE_MIN = 240             # the least paper each side of the board needs for its column
WIDE_GAP = 4               # the least paper between the board and the bars above and below it


def wide_fit(w, h, n):
    """The board beside its two columns: the largest whole-dp spacing that fits n points in the height between
    the bars, and leaves SIDE_MIN on each side. Returns (spacing, board's left, board's top, the column's width,
    the board's middle)."""
    top, bottom = STATUS_BAR, h - WIDE_NAV[(w, h)]
    sp = math.floor(min((bottom - top - 2 * WIDE_GAP) / n, (w - 2 * SIDE_MIN) / n))
    size = n * sp
    left, board_top = (w - size) // 2, top + (bottom - top - size) // 2
    return sp, left, board_top, left, board_top + size / 2


def column_toolbar(t, left, width, top, counts, undo_ready, height=56, gap=10):
    """The campaign's five boosters in a column beside the board: three and two, Undo last, in the corner nearest
    the right thumb, as on the phone."""
    cells = []
    for i, (name, ic, n, _) in enumerate(BOOSTERS):
        n = counts[i]
        waiting = name == "Undo" and not undo_ready
        ink = t["blue"] if n and not waiting else t["graphite"]
        border = f"2px solid {t['blue_pale']}" if n else f"2px dashed {t['graphite']}"
        badge = (f'<span style="position: absolute; right: -6px; top: -7px; min-width: 22px; height: 22px; '
                 f'border-radius: 11px; background: {t["red"] if n else t["graphite"]}; color: {t["paper"]}; '
                 f'font-size: 12px; font-weight: 800; display: flex; align-items: center; justify-content: center">{n}</span>')
        col = f"grid-column: {i - 1}; " if i >= 3 else ""
        cells.append(f'<button type="button" aria-label="{name}, {n} left" style="{col}position: relative; '
                     f'height: {height}px; box-sizing: border-box; border: {border}; border-radius: 14px 18px 12px 20px / '
                     f'18px 12px 20px 14px; background: {t["paper"] if waiting else t["card"]}; padding: 0; display: flex; '
                     f'align-items: center; justify-content: center">{booster_pic(t, ic, ink)}{badge}</button>')
    return (f'<div role="toolbar" aria-label="Boosters" style="position: absolute; left: {left}px; width: {width}px; '
            f'top: {f(top)}px; display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: {gap}px">'
            f'{"".join(cells)}</div>')


def centred_in(left, width, top, inner, height=40):
    return (f'<div style="position: absolute; left: {left}px; width: {width}px; top: {f(top)}px; height: {height}px; '
            f'display: flex; align-items: center; justify-content: center; gap: 10px">{inner}</div>')


def wide_top(t, title):
    """The top row's pause icon and the game's name, in the left column."""
    return (f'<div style="position: absolute; left: 4px; top: {STATUS_BAR + 4}px">{icon_button(t, "pause", "Pause", isize=30)}</div>'
            f'<div style="position: absolute; left: 56px; top: {STATUS_BAR + 18}px; {LABEL}; color: {t["graphite"]}">{title}</div>')


def wide_frame(t, uid, key, size):
    """Option 2 in a level: the computer's photo, bubble, boss counter, line and dots left in the left column; the
    mission note, the player's line, dots left and boosters in the right. Both lines are level with the board's
    middle row."""
    w, h = size
    level, game, k = COUNT_LEVELS[key]
    pos = count_position(game)
    n = pos["n"]
    sp, left, top, col, mid = wide_fit(w, h, n)
    right = left + n * sp
    line_top = mid - 20
    parts = [wide_top(t, k["title"]), mission_note(t, k["mission"], right=12, top=STATUS_BAR + 6)]
    # The left column: the photo above the opponent's line, as large as the room above it allows (D-34's steps).
    above = line_top - (COUNTER + COUNTER_GAP if k["counter"] else 0)
    room = above - (STATUS_BAR + TOP_ROW)
    if k["counter"]:
        parts.append(centred_in(0, col, above, boss_counter(t, k["counter"], 0).replace(
            "position: absolute; left: 0; right: 0; top: 0px; ", ""), height=COUNTER))
    if room >= 8 + FULL_PHOTO + 12 + 44:
        # The full photo, and the bubble above its right half, its corner pointing down at the face.
        side = FULL_PHOTO
        photo_left, photo_top = (col - side) // 2, above - 12 - side
        parts.append(f'<div style="position: absolute; left: {photo_left}px; top: {f(photo_top)}px; width: {side}px; '
                     f'height: {side}px; box-sizing: border-box; padding: 8px; {note_style(t, -3)}">'
                     f'{tape(t, 36, -9, 52, 4)}{face_picture(t, k["face"], side - 16)}</div>')
        if k["bubble"]:
            # Its right end keeps 12 dp clear of the board.
            parts.append(bubble(t, k["bubble"], min(photo_left + 76, col - 12 - 128), f(photo_top - 46)))
    else:
        # The small photo, with the bubble beside it.
        side = BESIDE_PHOTO
        photo_left, photo_top = 16, above - 8 - side
        parts.append(f'<div style="position: absolute; left: {photo_left}px; top: {f(photo_top)}px; width: {side}px; '
                     f'height: {side}px; box-sizing: border-box; padding: 3px; {note_style(t, -3)}">'
                     f'{tape(t, 15, -6, 32, 4, h=9)}{face_picture(t, k["face"], side - 6)}</div>')
        if k["bubble"]:
            parts.append(bubble(t, k["bubble"], photo_left + side + 10, f(photo_top + 8)))
    parts.append(centred_in(0, col, line_top, side_row(t, "blue", "Computer", k["opp"], k["to_move"] == "blue", "center")))
    parts.append(centred_in(0, col, line_top + 40, dots_left(t, "blue", k["opp_left"], quiet=True), height=24))
    parts.append(f'<div style="position: absolute; left: {left}px; top: {top}px">'
                 f'{theme_board_svg(dict(t, style="notebook"), pos, uid, size=n * sp, sp=sp)}</div>')
    # The right column: the player's line level with the computer's, its dots left under it, then the boosters.
    parts.append(centred_in(right, col, line_top, side_row(t, "red", "You", k["you"], k["to_move"] == "red", "center")))
    parts.append(centred_in(right, col, line_top + 40, dots_left(t, "red", k["you_left"]), height=28))
    tall = h >= 600
    parts.append(column_toolbar(t, right + 16, col - 32, line_top + (80 if tall else 72), k["counts"], k["undo_ready"],
                                height=56 if tall else 48, gap=10 if tall else 8))
    return root(t, "".join(parts), w=w, h=h)


def wide_two_frame(t, uid, size, moment="turn"):
    """Option 2 between two people: Blue's line in the left column and Red's in the right, level with the board's
    middle row, the side to move circled. Stop, or after a stop the collector's row, under Red's line."""
    w, h = size
    collect = moment == "collect"
    key = "two-done" if collect else "two-turn"
    sp, left, top, col, mid = wide_fit(w, h, 15)
    right = left + 15 * sp
    line_top = mid - 20
    parts = [wide_top(t, "Two players"),
             centred_in(0, col, line_top, turn_line(t, "blue", "Blue", 1, True, "loop")),
             turn_board(t, key, uid, left, top, 15 * sp, sp),
             centred_in(right, col, line_top, turn_line(t, "red", "Red", 4, False, "loop"))]
    under = (stopped_chip(t) if collect else "") + f'<span style="{LABEL}; color: {t["graphite"]}">no limit</span>'
    parts.append(centred_in(right, col, line_top + 40, under, height=28))
    tall = h >= 600
    bar_top = line_top + (80 if tall else 72)
    if collect:
        parts.append(f'<div style="position: absolute; left: {right + 16}px; width: {col - 32}px; top: {f(bar_top)}px; '
                     f'display: flex; flex-direction: column; gap: 10px"><span style="{LABEL}; color: {t["pencil"]}">'
                     f'Blue, capture what is left, then tap Done.</span>{main_button(t, "Done", "", ICONS["tick"])}</div>')
    else:
        parts.append(f'<div role="toolbar" aria-label="Tools" style="position: absolute; left: {right + 16}px; '
                     f'width: {col - 32}px; top: {f(bar_top)}px; display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); '
                     f'gap: 10px">{free_tool(t, "Stop", "flag", 1)}</div>')
    return root(t, "".join(parts), w=w, h=h)


def wide_upright_frame(t, uid, key, column):
    """A level on the tablet laid out as on a phone: today across the whole width, or (option 1) kept to the
    board's width. The phone's own drawing (fitted_frame) in the app's height, under the status bar."""
    w, h = TABLET
    level, game, k = COUNT_LEVELS[key]
    pos = count_position(game)
    app = h - STATUS_BAR - WIDE_NAV[TABLET]
    n = pos["n"]
    sp = math.floor(min(w / n, (app - TOP_ROW - PLAYER_LINE - TOOL_BAR) / n))
    width = n * sp if column else w
    # The app draws the mission note over the board's paper; at the board's width the narrowed note reaches it.
    inner = fitted_frame(t, k, pos, uid, width, app).replace(
        'position: absolute; right: 12px; top: 6px;', 'position: absolute; z-index: 2; right: 12px; top: 6px;', 1)
    return root(t, f'<div style="position: absolute; left: {(w - width) // 2}px; top: {STATUS_BAR}px">{inner}</div>',
                w=w, h=h)


def wide_column_two(t, uid, moment="turn"):
    """Option 1 between two people: Blue's line, Red's line and the tool bar kept to the board's width."""
    w, h = TABLET
    collect = moment == "collect"
    key = "two-done" if collect else "two-turn"
    left, right = TABLET_LEFT, TABLET_LEFT + TABLET_BOARD
    parts = [f'<div style="position: absolute; left: {left - 56}px; top: 28px">{icon_button(t, "pause", "Pause", isize=30)}</div>',
             f'<div style="position: absolute; left: {left + 10}px; top: 24px; height: 56px; display: flex; '
             f'align-items: center">{turn_line(t, "blue", "Blue", 1, True, "loop", compact=True)}</div>',
             turn_board(t, key, uid, left, TABLET_TOP, TABLET_BOARD, TABLET_SP)]
    line_top, bar_top = TABLET_TOP + TABLET_BOARD + 8, TABLET_TOP + TABLET_BOARD + 60
    chip = stopped_chip(t) if collect else ""
    parts.append(f'<div style="position: absolute; left: {left + 16}px; width: {TABLET_BOARD - 32}px; top: {line_top}px; '
                 f'height: 40px; display: flex; align-items: center; gap: 12px">{turn_line(t, "red", "Red", 4, False, "loop")}'
                 f'{chip}<span style="margin-left: auto; {LABEL}; color: {t["graphite"]}">no limit</span></div>')
    bar = collect_bar(t, "two", top=bar_top) if collect else free_toolbar(t, "two", top=bar_top)
    parts.append(f'<div style="position: absolute; left: {left}px; width: {TABLET_BOARD}px; top: 0; height: {h}px">{bar}</div>')
    return root(t, "".join(parts), w=w, h=h)


# ---------------------------------------------------- Play a game: the setup ----
# The small link on Play a game opens the setup in the same note (D-16): board size and game length, each
# a row of three choices, above the two cards. The choices are remembered for the next game.

def size_pic(ink, lines):
    """A board size's small picture: a square of squared paper, denser for a bigger board."""
    d = " ".join(f"M{f(2 + 16 * k / (lines - 1))} 2V18M2 {f(2 + 16 * k / (lines - 1))}H18" for k in range(lines))
    return svg(20, 20, el("path", d=d, fill="none", stroke=ink, stroke_width=1.1, stroke_linecap="round"))


def choice(t, picked, main, sub=None, pic=None, height=56):
    ink = t["paper"] if picked else t["blue"]
    style = (f'background: {t["blue"]}; border: 2px solid {t["blue"]}' if picked else
             f'background: {t["card"]}; border: 2px solid {t["blue_pale"]}')
    sub_html = f'<span style="{SMALL}; font-weight: 500; color: {ink}">{sub}</span>' if sub else ""
    return (f'<button type="button" aria-pressed="{"true" if picked else "false"}" style="height: {height}px; '
            f'box-sizing: border-box; {style}; border-radius: 14px 18px 12px 20px / 18px 12px 20px 14px; padding: 0 4px; '
            f'display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 0; '
            f'font-family: inherit; color: {ink}"><span style="display: flex; align-items: center; gap: 6px; {LABEL}; '
            f'font-size: {15 if pic else 14}px; white-space: nowrap">{pic(ink) if pic else ""}{main}</span>{sub_html}</button>')


def play_card(t, ink, title, sub, pic, height, side=16):
    play = svg(20, 20, el("path", d="M5 3 L17 10 L5 17 Z", fill=t["paper"]))
    return (f'<button type="button" style="height: {height}px; box-sizing: border-box; border: none; {BUTTON_SHAPE}; '
            f'background: {t[ink]}; color: {t["paper"]}; font-family: inherit; padding: 0 {side}px; display: flex; '
            f'align-items: center; gap: {side - 4}px; text-align: left">{pic}<span style="flex: 1; display: flex; '
            f'flex-direction: column"><span style="{HAND24}; white-space: nowrap">{title}</span>'
            f'<span style="{SMALL}; font-weight: 700">{sub}</span></span>{play}</button>')


def computer_pic(t, size=44):
    return svg(size, size, el("circle", cx=24, cy=24, r=17, fill="none", stroke=t["paper"], stroke_width=2.2) +
               el("circle", cx=18, cy=22, r=2, fill=t["paper"]) + el("circle", cx=30, cy=22, r=2, fill=t["paper"]) +
               el("path", d="M17 30 q7 5 14 0", fill="none", stroke=t["paper"], stroke_width=2.2, stroke_linecap="round"),
               view="0 0 48 48")


def people_pic(t, size=44):
    body = (el("circle", cx=9, cy=7, r=4, fill="none", stroke=t["paper"], stroke_width=1.6) +
            el("path", d="M2 21 q7 -10 14 0", fill="none", stroke=t["paper"], stroke_width=1.6) +
            el("circle", cx=19, cy=7, r=4, fill="none", stroke=t["paper"], stroke_width=1.6) +
            el("path", d="M12 21 q7 -10 14 0", fill="none", stroke=t["paper"], stroke_width=1.6))
    return svg(size, size * 22 / 28, body, view="0 0 28 22")


LENGTHS = [("Short", "33 dots"), ("Long", "67 dots"), ("Open-ended", "no limit")]
LENGTH_LINES = {  # the line under the lengths, for the one chosen
    "Short": "Each side places 33 dots. More captures wins.",
    "Long": "Each side places 67 dots. More captures wins.",
    "Open-ended": "As on paper. Tap Stop once your dots are safe.",
}


def setup_note(t, small=False, length="Open-ended"):
    """Play a game with its setup open: board size and game length above the two cards."""
    ch, card, gap, pad = (48, 64, 8, 12) if small else (56, 80, 10, 16)
    sizes = "".join(choice(t, n == 15, f"{n} × {n}", pic=lambda ink, k=k: size_pic(ink, k), height=ch)
                    for n, k in ((12, 4), (15, 5), (20, 7)))
    lengths = "".join(choice(t, name == length, name, sub, height=ch) for name, sub in LENGTHS)
    label = f'{LABEL}; color: {t["graphite"]}; margin-bottom: -4px'
    grid = f'display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: {gap}px'
    return (f'<div role="dialog" aria-label="Play a game" style="position: absolute; left: 10px; right: 10px; '
            f'bottom: {12 if small else 16}px; box-sizing: border-box; padding: {pad - 4}px {pad}px {pad}px; display: flex; '
            f'flex-direction: column; gap: {gap}px; {note_style(t, 0.6)}">{tape(t, 40, -8, 56, -4)}'
            f'<div style="display: flex; align-items: center"><span style="flex: 1; {DISPLAY}; color: {t["blue"]}">'
            f'Play a game</span>{icon_button(t, "close", "Close", style="margin-right: -10px")}</div>'
            f'<div style="{label}">Board</div><div style="{grid}">{sizes}</div>'
            f'<div style="{label}">Game length</div><div style="{grid}">{lengths}</div>'
            f'<div style="display: flex; align-items: center; gap: 6px; {SMALL}; font-weight: 700; color: {t["graphite"]}">'
            f'{icon(ICONS["flag"], t["graphite"], 16, 2) if length == "Open-ended" else ""}{LENGTH_LINES[length]}</div>'
            f'<div style="display: flex; flex-direction: column; gap: {gap}px; margin-top: {2 if small else 6}px">'
            f'{play_card(t, "blue", "Against the computer", "new game", computer_pic(t, 34 if small else 44), card, 10 if small else 16)}'
            f'{play_card(t, "red", "Two players", "new game", people_pic(t, 34 if small else 44), card, 10 if small else 16)}</div></div>')


def replace_note(t, uid):
    """With the setup open, a card starts a new game; if that kind of game is saved, this note asks first,
    taped over the cards. It shows the saved game, so the player knows what would end."""
    keep = (f'<button type="button" style="height: 56px; box-sizing: border-box; border: 2px solid {t["blue"]}; '
            f'{BUTTON_SHAPE}; background: {t["card"]}; color: {t["blue"]}; font-family: inherit; {LABEL}; '
            f'padding: 0">Keep it</button>')
    return (f'<div role="dialog" aria-label="Replace your saved game?" style="position: absolute; left: 22px; right: 22px; '
            f'bottom: 30px; box-sizing: border-box; padding: 14px 16px 16px; display: flex; flex-direction: column; '
            f'gap: 10px; {note_style(t, -1.2)}">{tape(t, 130, -9, 60, 3)}'
            f'<div style="{HEADLINE}; font-weight: 700; color: {t["blue"]}">Replace your saved game?</div>'
            f'<div style="display: flex; gap: 12px; align-items: center">'
            f'<div style="border: 1px solid {t["grid"]}; flex-shrink: 0">{board_svg(t, "free", uid + "m", size=96, sp=96 / 15, mini=True)}</div>'
            f'<div style="display: flex; flex-direction: column; gap: 2px; min-width: 0">'
            f'<span style="{LABEL}">Against the computer</span>'
            f'<span style="{SMALL}; color: {t["graphite"]}">15 × 15 · Short · {33 - len(FREE["red"])} dots left</span>'
            f'<span style="{SMALL}; font-weight: 700"><span style="color: {t["red"]}">You 4</span> · '
            f'<span style="color: {t["blue"]}">Computer 1</span></span></div></div>'
            f'<div style="{SMALL}; color: {t["graphite"]}">It ends, and a new open-ended game starts.</div>'
            f'<div style="display: grid; grid-template-columns: 1fr 2fr; gap: 10px">{keep}{main_button(t, "New game")}</div>'
            f'</div>')


def setup_frame(t, uid, replace=False):
    scrim = f'<div aria-hidden="true" style="position: absolute; inset: 0; background: {t["scrim"]}"></div>'
    extra = scrim + setup_note(t)
    if replace:
        extra += replace_note(t, uid)
    return map_frame(t, uid, extra)


def small_setup_frame(t, uid):
    """The setup at 320 x 568: the map's top shows behind, the note keeps every choice and both cards."""
    scrim = f'<div aria-hidden="true" style="position: absolute; inset: 0; background: {t["scrim"]}"></div>'
    return (f'<div style="position: relative; width: 320px; height: 568px; overflow: hidden; background: {t["paper"]}; '
            f'font-family: Nunito, system-ui, sans-serif; color: {t["pencil"]}">'
            f'<div style="position: absolute; left: -20px; top: 0">{map_frame(t, uid)}</div>{scrim}'
            f'{setup_note(t, small=True)}</div>')


# 1 vs 1 (D-39): who plays, then the board. The note the map's 1 vs 1 opens has two steps. First the two cards,
# each with the board and game length it remembers; a card opens the second step, that mode's own setup: Board,
# Game length and one Start. With a saved game, the second step shows it with Resume, and New game opens the setup.
VS_SETUPS = {"computer": ("15 × 15", "Short"), "two": ("20 × 20", "Open-ended")}  # what each mode remembers
VS_MODES = {  # ink, name, the line under it on the second step, picture
    "computer": ("blue", "Against the computer", "plays at your campaign strength", computer_pic),
    "two": ("red", "Two players", "pass the phone, pure rules", people_pic),
}
VS_ENDS = "Your saved game ends when this one starts."


def vs_title(t, back=False):
    """The note's title row: 1 vs 1 in the map note's two inks, Close at the right; on the second step a Back
    icon at the left."""
    head = (f'<span style="color: {t["red"]}">1</span> <span style="color: {t["pencil"]}">vs</span> '
            f'<span style="color: {t["blue"]}">1</span>')
    left = icon_button(t, "left", "Back to who plays", style="margin-left: -12px") if back else ""
    return (f'<div style="display: flex; align-items: center">{left}<span style="flex: 1; {DISPLAY}; '
            f'white-space: nowrap">{head}</span>{icon_button(t, "close", "Close", style="margin-right: -10px")}</div>')


def vs_note(t, inner, small, label="1 vs 1"):
    pad = 12 if small else 16
    return (f'<div role="dialog" aria-label="{label}" style="position: absolute; left: 10px; right: 10px; '
            f'bottom: {12 if small else 16}px; box-sizing: border-box; padding: {pad - 4}px {pad}px {pad}px; '
            f'display: flex; flex-direction: column; gap: {8 if small else 10}px; {note_style(t, 0.6)}">'
            f'{tape(t, 40, -8, 56, -4)}{inner}</div>')


def vs_card_line(mode, saved):
    if saved:
        return "resume your game"
    size, length = VS_SETUPS[mode]
    return f"{size} · {length}"


def vs_pick_note(t, small=False, saved=False):
    """The first step: who plays. Each card says the board and length its game starts with, or that it resumes
    the saved one. No link: the setup is the next step of every card."""
    height, pic, side = (72, 34, 12) if small else (88, 44, 16)
    cards = "".join(play_card(t, VS_MODES[m][0], VS_MODES[m][1], vs_card_line(m, saved and m == "computer"),
                              VS_MODES[m][3](t, pic), height, side) for m in ("computer", "two"))
    return vs_note(t, vs_title(t) + f'<div style="display: flex; flex-direction: column; gap: 12px">{cards}</div>', small)


def vs_mode_line(t, mode, small=False):
    """The mode the player picked, where its card was: its picture and name in its ink, and one line on it."""
    ink, name, line, pic = VS_MODES[mode]
    holder = (f'<span style="width: 44px; height: 44px; flex-shrink: 0; border-radius: 50%; background: {t[ink]}; '
              f'display: flex; align-items: center; justify-content: center">{pic(t, 30)}</span>')
    return (f'<div style="display: flex; align-items: center; gap: 10px; margin-top: -4px">{holder}'
            f'<span style="display: flex; flex-direction: column; min-width: 0"><span style="{HAND24}; '
            f'font-size: {26 if small else 28}px; line-height: 30px; color: {t[ink]}; white-space: nowrap">{name}</span>'
            f'<span style="{SMALL}; font-weight: 700; color: {t["graphite"]}">{line}</span></span></div>')


def vs_choices(t, small, size, length):
    ch = 48 if small else 56
    sizes = "".join(choice(t, f"{n} × {n}" == size, f"{n} × {n}", pic=lambda ink, k=k: size_pic(ink, k), height=ch)
                    for n, k in ((12, 4), (15, 5), (20, 7)))
    lengths = "".join(choice(t, name == length, name, sub, height=ch) for name, sub in LENGTHS)
    gap = 8 if small else 10
    label = f'{LABEL}; color: {t["graphite"]}; margin-bottom: -4px'
    grid = f'display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: {gap}px'
    return (f'<div style="{label}">Board</div><div style="{grid}">{sizes}</div>'
            f'<div style="{label}">Game length</div><div style="{grid}">{lengths}</div>'
            f'<div style="display: flex; align-items: center; gap: 6px; {SMALL}; font-weight: 700; color: {t["graphite"]}">'
            f'{icon(ICONS["flag"], t["graphite"], 16, 2) if length == "Open-ended" else ""}{LENGTH_LINES[length]}</div>')


def vs_start(t, mode, text="Start"):
    """The one big button of the second step, in the mode's ink, where the card was."""
    return main_button(t, text, extra=f'background: {t[VS_MODES[mode][0]]}; margin-top: 4px', icon_d=ICONS["next"])


def vs_saved_game(t, uid, small=False):
    """The saved game of the mode, as the replace question showed it: its small board, setup, dots left, score."""
    size = 80 if small else 96
    return (f'<div style="display: flex; gap: 12px; align-items: center">'
            f'<div style="border: 1px solid {t["grid"]}; flex-shrink: 0">'
            f'{board_svg(t, "free", uid + "m", size=size, sp=size / 15, mini=True)}</div>'
            f'<div style="display: flex; flex-direction: column; gap: 2px; min-width: 0">'
            f'<span style="{LABEL}">Your saved game</span>'
            f'<span style="{SMALL}; color: {t["graphite"]}">15 × 15 · Short · {33 - len(FREE["red"])} dots left</span>'
            f'<span style="{SMALL}; font-weight: 700"><span style="color: {t["red"]}">You 4</span> · '
            f'<span style="color: {t["blue"]}">Computer 1</span></span></div></div>')


def vs_setup_note(t, uid, mode="computer", small=False, saved=None):
    """The second step, the mode's own setup. saved: None (no saved game), "saved" (the saved game with Resume
    and a small New game) or "new" (after New game: the setup, the line on what ends, and Start)."""
    size, length = VS_SETUPS[mode]
    parts = vs_title(t, back=True) + vs_mode_line(t, mode, small)
    if saved == "saved":
        new = (f'<button type="button" style="height: 56px; box-sizing: border-box; border: 2px solid {t["blue"]}; '
               f'{BUTTON_SHAPE}; background: {t["card"]}; color: {t["blue"]}; font-family: inherit; {LABEL}; '
               f'padding: 0">New game</button>')
        parts += (vs_saved_game(t, uid, small) +
                  f'<div style="display: grid; grid-template-columns: 1fr 2fr; gap: 10px; margin-top: 4px">{new}'
                  f'{main_button(t, "Resume", icon_d=ICONS["next"])}</div>')
    else:
        parts += vs_choices(t, small, size, length)
        if saved == "new":
            parts += (f'<div style="display: flex; align-items: center; gap: 6px; {SMALL}; font-weight: 700; '
                      f'color: {t["red"]}">{icon(ICONS["info"], t["red"], 16, 2)}{VS_ENDS}</div>')
        parts += vs_start(t, mode)
    return vs_note(t, parts, small, VS_MODES[mode][1])


def vs_frame(t, uid, note, small=False):
    """A note over the map: on a 360 x 800 phone, or at 320 x 568 with the path moved up, as on the map."""
    scrim = f'<div aria-hidden="true" style="position: absolute; inset: 0; background: {t["scrim"]}"></div>'
    if small:
        return map_frame(t, uid, scrim + note, w=SMALL_PHONE[0], h=SMALL_PHONE[1], shift=260)
    return map_frame(t, uid, scrim + note)


def vs_option_note(t, option, small=False):
    """Options not chosen, drawn to compare: 2, the link becomes a button with an icon ("button"); 3, each card
    shows its setup and has a small settings icon of its own ("card")."""
    height, pic, side = (72, 34, 12) if small else (88, 44, 16)
    if option == "button":
        today = {"computer": "at your campaign strength", "two": "pass the phone, pure rules"}  # the cards' lines today
        cards = "".join(play_card(t, VS_MODES[m][0], VS_MODES[m][1], today[m], VS_MODES[m][3](t, pic), height, side)
                        for m in ("computer", "two"))
        button = (f'<button type="button" style="height: 48px; box-sizing: border-box; border: 2px solid {t["blue_pale"]}; '
                  f'{BUTTON_SHAPE}; background: {t["card"]}; color: {t["blue"]}; font-family: inherit; {LABEL}; '
                  f'display: flex; align-items: center; justify-content: center; gap: 8px; padding: 0 16px">'
                  f'{size_pic(t["blue"], 5)}Board and length<span style="{SMALL}; font-weight: 700; '
                  f'color: {t["graphite"]}">15 × 15 · Short</span></button>')
        inner = f'<div style="display: flex; flex-direction: column; gap: 12px">{cards}{button}</div>'
        return vs_note(t, vs_title(t) + inner, small)
    cards = []
    for m in ("computer", "two"):
        ink, name, _, pic_f = VS_MODES[m]
        cog = (f'<span aria-label="Change the board" style="width: 48px; height: 48px; flex-shrink: 0; '
               f'margin-right: -{side - 4}px; border-left: 1.5px solid {t["paper"]}; display: flex; '
               f'align-items: center; justify-content: center">{icon(ICONS["settings"], t["paper"], 24, 1.6)}</span>')
        cards.append(f'<button type="button" style="height: {height}px; box-sizing: border-box; border: none; '
                     f'{BUTTON_SHAPE}; background: {t[ink]}; color: {t["paper"]}; font-family: inherit; '
                     f'padding: 0 {side}px; display: flex; align-items: center; gap: {side - 4}px; text-align: left">'
                     f'{pic_f(t, pic)}<span style="flex: 1; min-width: 0; display: flex; flex-direction: column">'
                     f'<span style="{HAND24}; white-space: nowrap; overflow: hidden">{name}</span>'
                     f'<span style="{SMALL}; font-weight: 700">{vs_card_line(m, False)}</span></span>{cog}</button>')
    inner = f'<div style="display: flex; flex-direction: column; gap: 12px">{"".join(cards)}</div>'
    return vs_note(t, vs_title(t) + inner, small)


# -------------------------------------------------------------------- map ----

STOPS = [  # (level, x, y, state, stars)
    (5, 120, 700, "done", 2), (6, 205, 668, "done", 1), (7, 285, 610, "next", 0), (8, 215, 548, "locked", 0),
    (9, 125, 512, "locked", 0), (10, 112, 440, "locked", 0), ("chest", 192, 412, "chest", 0),
    (11, 282, 380, "locked", 0), (12, 300, 312, "locked", 0), (13, 222, 272, "locked", 0),
    (14, 135, 248, "locked", 0), (15, 150, 170, "boss", 0),
]

# A later world's stretch of the path, at the same places: levels 10 to 20, a chest after 15.
STOPS_LATE = [(lv if isinstance(lv, str) else lv + 5, x, y, st, n) for lv, x, y, st, n in STOPS]

WORLDS = {  # number: (name, the player's title, the world's stars)
    1: ("Countryside", "Apprentice", "14 of 45"),
    2: ("Garden", "Apprentice", "21 of 60"),
    3: ("Night sky", "Strategist", "18 of 60"),
    4: ("Sea", "Master", "9 of 60"),
}


def spline(pts):
    d = f"M{pts[0][0]} {pts[0][1]}"
    for i in range(len(pts) - 1):
        p0, p1, p2 = pts[max(0, i - 1)], pts[i], pts[i + 1]
        p3 = pts[min(len(pts) - 1, i + 2)]
        c1 = (p1[0] + (p2[0] - p0[0]) / 6, p1[1] + (p2[1] - p0[1]) / 6)
        c2 = (p2[0] - (p3[0] - p1[0]) / 6, p2[1] - (p3[1] - p1[1]) / 6)
        d += f" C{f(c1[0])} {f(c1[1])} {f(c2[0])} {f(c2[1])} {p2[0]} {p2[1]}"
    return d


def hatch(uid, ink, angle=-45, gap=4):
    return (f'<pattern id="{uid}" width="{gap}" height="{gap}" patternUnits="userSpaceOnUse" '
            f'patternTransform="rotate({angle})">' + el("line", x1=0, y1=gap / 2, x2=gap, y2=gap / 2, stroke=ink,
                                                         stroke_width=1) + "</pattern>")


def map_art(t, uid, world=1):
    """Ballpoint doodles of a world's map page. Stand-ins for the illustrations in
    docs/design/illustrations.md, at the places and sizes the pictures take."""
    s = dict(fill="none", stroke_width=1.5, stroke_linecap="round", stroke_linejoin="round")
    defs = hatch(f"hr{uid}", t["red_pale"]) + hatch(f"hb{uid}", t["blue_pale"], 45)
    if world != 1:
        return f"<defs>{defs}</defs>" + {2: garden_art, 3: night_art, 4: sea_art}[world](t, uid, s)
    a = []
    # hills along the bottom
    hill = "M58 800 V770 Q120 742 190 768 Q250 736 320 760 Q345 752 360 756 V800 Z"
    a.append(el("path", d=hill, fill=f"url(#hr{uid})"))
    a.append(el("path", d="M58 770 Q120 742 190 768 Q250 736 320 760 Q345 752 360 756", stroke=t["red"], **s))
    # mountains behind the boss
    a.append(el("path", d="M214 238 L250 194 L268 216 L292 182 L338 238 Z", fill=f"url(#hb{uid})"))
    a.append(el("path", d="M206 238 L250 194 L268 216 L292 182 L344 238 M284 192 l8 10 8 -8", stroke=t["blue"], **s))
    # pines
    for x, y, k in ((76, 352, 1), (98, 340, 1.2), (88, 368, 0.8)):
        a.append(el("path", d=f"M{x} {y - 34 * k} L{x - 11 * k} {y - 14 * k} L{x - 5 * k} {y - 14 * k} "
                              f"L{x - 14 * k} {y} L{x + 14 * k} {y} L{x + 5 * k} {y - 14 * k} L{x + 11 * k} {y - 14 * k} Z "
                              f"M{x} {y} v{6 * k}", stroke=t["blue"], **s))
    # round tree
    a.append(el("path", d="M290 486 q-10 -2 -8 -14 q-6 -14 10 -18 q4 -14 20 -8 q14 -6 18 8 q12 4 6 18 q4 12 -10 14 z",
                fill=f"url(#hr{uid})"))
    a.append(el("path", d="M290 486 q-10 -2 -8 -14 q-6 -14 10 -18 q4 -14 20 -8 q14 -6 18 8 q12 4 6 18 q4 12 -10 14 z "
                          "M306 486 v18 M300 504 h14 M306 492 l-6 -6", stroke=t["red"], **s))
    # pond with reeds
    a.append(el("ellipse", cx=96, cy=604, rx=34, ry=11, fill=f"url(#hb{uid})"))
    a.append(el("path", d="M62 604 a34 11 0 1 0 68 0 a34 11 0 1 0 -68 0 M80 604 h14 M100 609 h12 "
                          "M70 596 q2 -18 0 -28 M76 597 q4 -14 8 -22 M66 597 q-4 -12 -6 -18",
                stroke=t["blue"], **s))
    # house
    a.append(el("path", d="M282 676 l22 -18 l22 18 z", fill=f"url(#hr{uid})"))
    a.append(el("path", d="M282 676 l22 -18 l22 18 M286 674 v26 h36 v-26 M300 700 v-12 h8 v12 M312 664 v-8 h5 v12",
                stroke=t["red"], **s))
    # grass tufts
    for x, y in ((170, 470), (250, 520), (160, 590), (330, 560), (70, 470), (250, 340), (180, 200), (340, 400)):
        a.append(el("path", d=f"M{x} {y} l-3 -7 M{x + 3} {y} l0 -9 M{x + 6} {y} l3 -6", stroke=t["blue_pale"], **s))
    return f"<defs>{defs}</defs>" + "".join(a)


TUFTS = ((170, 470), (160, 590), (330, 560), (70, 470), (180, 200), (340, 400), (250, 520))


def garden_art(t, uid, s):
    """World 2: flower beds, a hedge, seed rows, a fence and garden things."""
    hr, hb, a = f"url(#hr{uid})", f"url(#hb{uid})", []
    # the hedge (2-12, Hedge) and a picket fence along the bottom
    top = "M58 772" + " q11 -16 22 0" * 14
    a.append(el("path", d=top + " V800 H58 Z", fill=hb))
    a.append(el("path", d=top, stroke=t["blue"], **s))
    pickets = " ".join(f"M{x} 800 V780 l3 -5 l3 5 V800" for x in range(66, 356, 18))
    a.append(el("path", d=pickets + " M62 786 H358 M62 795 H358", stroke=t["red"], **s))
    # sunflowers beside the boss (2-6, Flower Beds)
    for x, y in ((236, 200), (268, 194), (302, 206)):
        a.append(el("circle", cx=x, cy=y, r=8, fill=hr))
        rays = " ".join(f"M{f(x + 10 * math.cos(k * math.pi / 4))} {f(y + 10 * math.sin(k * math.pi / 4))} "
                        f"L{f(x + 14 * math.cos(k * math.pi / 4))} {f(y + 14 * math.sin(k * math.pi / 4))}" for k in range(8))
        a.append(el("path", d=f"M{x + 8} {y} a8 8 0 1 0 -16 0 a8 8 0 1 0 16 0 {rays} M{x} {y + 14} V238 "
                              f"M{x} 228 q8 -9 13 -3 q-6 7 -13 3", stroke=t["red"], **s))
    # tulips
    for x, y in ((74, 350), (92, 340), (108, 354)):
        cup = f"M{x - 7} {y} q-2 -12 1 -15 l3 6 l3 -7 l3 7 l3 -6 q3 3 1 15 z"
        a.append(el("path", d=cup, fill=hr))
        a.append(el("path", d=cup, stroke=t["red"], **s))
        a.append(el("path", d=f"M{x} {y} V376 M{x} 368 q-8 -3 -9 -12 q8 2 9 12", stroke=t["blue"], **s))
    # a watering can
    a.append(el("path", d="M290 504 V474 h30 V504 z", fill=hb))
    a.append(el("path", d="M290 504 V474 h30 V504 z M320 486 L340 466 M335 462 l9 9 M294 474 q11 -20 22 0",
                stroke=t["blue"], **s))
    a.append(el("path", d="M346 478 v5 M351 471 v5", stroke=t["blue_pale"], **s))
    # seed rows (2-18, Few Seeds)
    for y in (588, 600, 612):
        a.append(el("path", d=f"M64 {y} q32 -9 64 0 z", fill=hb))
        a.append(el("path", d=f"M64 {y} q32 -9 64 0", stroke=t["blue"], **s))
    a.append(el("path", d=" ".join(f"M{x} {y - 4} v-6 q-4 -3 -6 0 M{x} {y - 8} q4 -3 6 0"
                                   for y in (588, 600) for x in (78, 96, 114)), stroke=t["blue"], **s))
    # a wheelbarrow
    tray = "M282 672 h42 l-8 16 h-26 z"
    a.append(el("path", d=tray, fill=hr))
    a.append(el("path", d=tray + " M282 672 l-8 -4 M292 688 v10 M316 688 l4 4", stroke=t["red"], **s))
    a.append(el("circle", cx=322, cy=696, r=6, stroke=t["blue"], **s))
    # a butterfly and small flowers
    a.append(el("path", d="M250 334 v12 M250 338 c-6 -10 -16 -6 -12 2 c2 4 8 2 12 -2 M250 338 c6 -10 16 -6 12 2 "
                          "c-2 4 -8 2 -12 -2 M250 341 c-4 2 -8 8 -4 8 c2 0 4 -4 4 -8 M250 341 c4 2 8 8 4 8 c-2 0 -4 -4 -4 -8",
                stroke=t["red"], **s))
    for x, y in TUFTS:
        a.append(el("path", d=petals(x, y - 6, 5, 3.5, 2) + f" M{x} {y - 2} v6", stroke=t["blue_pale"], **s))
    return "".join(a)


def night_art(t, uid, s):
    """World 3: the moon, stars, a comet, a lake and a crater, on the same paper."""
    hr, hb, a = f"url(#hr{uid})", f"url(#hb{uid})", []
    # hills along the bottom, at night
    hill = "M58 800 V770 Q120 742 190 768 Q250 736 320 760 Q345 752 360 756 V800 Z"
    a.append(el("path", d=hill, fill=hb))
    a.append(el("path", d="M58 770 Q120 742 190 768 Q250 736 320 760 Q345 752 360 756", stroke=t["blue"], **s))
    # the moon and twin stars beside the boss (3-6, Full Moon; 3-18, Twin Stars)
    moon = "M310 184 a26 26 0 1 0 0 52 a34 34 0 0 1 0 -52 z"
    a.append(el("path", d=moon, fill=hb))
    a.append(el("path", d=moon, stroke=t["blue"], **s))
    for cx, cy in ((234, 204), (256, 222)):
        a.append(el("path", d=star_path(cx, cy, 9), fill=hr))
        a.append(el("path", d=star_path(cx, cy, 9), stroke=t["red"], **s))
    # a telescope
    tube = "M70 346 L104 326 L109 334 L75 354 Z"
    a.append(el("path", d=tube, fill=hb))
    a.append(el("path", d=tube + " M70 346 l-5 3 l4 7 l5 -3 M90 344 L78 376 M90 344 V376 M90 344 L102 376",
                stroke=t["blue"], **s))
    # a ringed planet
    a.append(el("circle", cx=308, cy=478, r=15, fill=hr))
    a.append(el("circle", cx=308, cy=478, r=15, stroke=t["red"], **s))
    a.append(el("ellipse", cx=308, cy=478, rx=29, ry=7, transform="rotate(-15 308 478)", stroke=t["red"], **s))
    # a lake with the moon in it (3-1, the lake)
    a.append(el("ellipse", cx=96, cy=604, rx=34, ry=11, fill=hb))
    a.append(el("path", d="M62 604 a34 11 0 1 0 68 0 a34 11 0 1 0 -68 0 M94 598 a5 5 0 1 0 0 10 a7 7 0 0 1 0 -10 "
                          "M72 606 h10 M110 602 h10", stroke=t["blue"], **s))
    # a crater (3-12, Crater)
    rim = "M280 696 q24 -26 48 0 z"
    a.append(el("path", d=rim, fill=hr))
    a.append(el("path", d=rim + " M290 696 q14 -12 28 0", stroke=t["red"], **s))
    # a small comet and twinkles
    a.append(el("path", d="M262 332 a4 4 0 1 0 8 0 a4 4 0 1 0 -8 0 M262 335 l-24 12 M264 338 l-18 16 "
                          "M261 331 l-26 4", stroke=t["red"], **s))
    for x, y in TUFTS:
        a.append(el("path", d=f"M{x} {y - 10} v10 M{x - 5} {y - 5} h10", stroke=t["blue_pale"], **s))
    return "".join(a)


def sea_art(t, uid, s):
    """World 4: waves, an island, a boat, rocks, an oyster with its pearl and a fish."""
    hr, hb, a = f"url(#hr{uid})", f"url(#hb{uid})", []
    # the sea along the bottom
    wave = "M58 766" + " q11 -8 22 0 q11 8 22 0" * 7
    a.append(el("path", d=wave + " V800 H58 Z", fill=hb))
    a.append(el("path", d=wave + " M62 784" + " q10 -6 20 0 q10 6 20 0" * 7, stroke=t["blue"], **s))
    # an island with a palm beside the boss
    isle = "M226 238 q52 -32 104 0 z"
    a.append(el("path", d=isle, fill=hr))
    a.append(el("path", d=isle + " M282 222 q2 -14 8 -30 M290 192 q-14 -4 -22 6 M290 192 q-8 -12 -20 -10 "
                                 "M290 192 q12 -8 22 -2 M290 192 q10 2 14 14", stroke=t["red"], **s))
    a.append(el("path", d="M214 244 q6 -4 12 0 q6 4 12 0 M318 244 q6 -4 12 0 q6 4 12 0", stroke=t["blue"], **s))
    # a sailing boat
    hull = "M66 360 h44 l-8 12 h-28 z"
    a.append(el("path", d=hull, fill=hb))
    a.append(el("path", d=hull + " M88 360 V320", stroke=t["blue"], **s))
    sail = "M91 324 L91 356 L112 356 z"
    a.append(el("path", d=sail, fill=hr))
    a.append(el("path", d=sail + " M88 320 l9 3 l-9 3", stroke=t["red"], **s))
    a.append(el("path", d="M60 378" + " q6 -4 12 0" * 5, stroke=t["blue_pale"], **s))
    # rocks (4-6, Rocky Shore)
    rocks = "M282 504 q2 -22 19 -24 q15 0 17 24 z M314 504 q4 -13 14 -13 q11 2 11 13 z"
    a.append(el("path", d=rocks, fill=hb))
    a.append(el("path", d=rocks, stroke=t["blue"], **s))
    a.append(el("path", d="M276 508" + " q6 -4 12 0" * 6, stroke=t["blue_pale"], **s))
    # a scallop shell and its pearl (4-12, Pearls)
    shell = "M84 612 l-18 -22 q18 -20 36 0 z"
    ribs = " ".join(f"M84 612 L{x} {y}" for x, y in ((72, 584), (80, 578), (88, 578), (96, 584)))
    a.append(el("path", d=shell, fill=hr))
    a.append(el("path", d=shell + " " + ribs + " M78 612 h12 l-2 5 h-8 z", stroke=t["red"], **s))
    a.append(el("circle", cx=116, cy=608, r=7, fill=hb))
    a.append(el("circle", cx=116, cy=608, r=7, stroke=t["blue"], **s))
    # a jumping fish
    fish = "M284 684 q15 -15 30 0 q-15 11 -30 0 z"
    a.append(el("path", d=fish, fill=hb))
    a.append(el("path", d=fish + " M314 684 l9 -7 v14 z", stroke=t["blue"], **s))
    a.append(el("circle", cx=292, cy=682, r=1, fill=t["blue"]))
    a.append(el("path", d="M280 702 q4 -5 8 0 M316 702 q4 -5 8 0 M298 704 q4 -5 8 0", stroke=t["blue_pale"], **s))
    # a gull and small waves
    a.append(el("path", d="M240 338 q5 -7 10 0 q5 -7 10 0", stroke=t["blue"], **s))
    for x, y in TUFTS:
        a.append(el("path", d=f"M{x - 8} {y - 3} q4 -4 8 0 q4 4 8 0", stroke=t["blue_pale"], **s))
    return "".join(a)


def boss_stop(t, world):
    """A world's boss stop in a 68 x 76 box, in the ink of its state; the flag is red."""
    ink = dict(stroke=t["pencil"], stroke_width=2, stroke_linejoin="round", stroke_linecap="round")
    flag = lambda x, y: el("path", d=f"M{x} {y} l13 5 -13 5 z", fill=t["red"])
    ground = el("path", d="M2 70 h64", stroke=t["pencil"], stroke_width=2, stroke_linecap="round")
    if world == 1:
        return (el("path", d="M8 70 V34 h9 v-7 h7 v7 h7 v-7 h7 v7 h7 v-7 h7 v7 h9 V70 z", fill=t["paper"],
                   stroke=t["pencil"], stroke_width=2, stroke_linejoin="round") +
                el("path", d="M27 70 v-13 a7 7 0 0 1 14 0 v13 M34 27 V8", fill="none", stroke=t["pencil"],
                   stroke_width=2, stroke_linecap="round") +
                el("path", d="M34 8 l13 5 -13 5 z", fill=t["red"]) + ground)
    if world == 2:  # the Mole: a garden shed with a molehill at its door
        return (el("path", d="M12 70 V38 L36 20 L60 38 V70 z", fill=t["paper"], **ink) +
                el("path", d="M30 70 V54 h12 V70 M18 44 h8 v8 h-8 z M36 20 V6", fill="none", **ink) + flag(36, 6) +
                el("path", d="M0 70 q11 -18 24 0 z", fill=t["paper"], **ink) +
                el("path", d="M7 63 l2 -2 M14 61 l2 1 M10 67 l2 -1", fill="none", **ink) + ground)
    if world == 3:  # the Comet: an observatory with its telescope out
        return (el("path", d="M14 70 V44 h40 V70 z", fill=t["paper"], **ink) +
                el("path", d="M12 44 a22 22 0 0 1 44 0 z", fill=t["paper"], **ink) +
                el("path", d="M30 70 v-12 a4 4 0 0 1 8 0 v12 M37 34 l13 -14 M20 30 V10", fill="none", **ink) +
                flag(20, 10) + ground)
    # the Kraken: a tower on a rock, with tentacles round it
    return (el("path", d="M20 70 V34 h-2 v-8 h6 v5 h5 v-5 h6 v5 h5 v-5 h6 v8 h-2 V70 z", fill=t["paper"], **ink) +
            el("path", d="M30 70 v-10 a4 4 0 0 1 8 0 v10 M33 26 V8 M18 70 q-11 -4 -11 -17 q0 -8 6 -8 q4 0 3 4 "
                          "M50 70 q11 -6 10 -21 q-1 -6 -6 -5 q-3 1 -1 4", fill="none", **ink) + flag(33, 8) +
            el("path", d="M0 72" + " q4.25 -3 8.5 0" * 8, fill="none", **ink))


def map_stops(t, done=3, world=1):
    """The path and the stops. The path is inked up to the stop at index done - 1."""
    stops = STOPS if world == 1 else STOPS_LATE
    out = []
    done_pts = [(130, 820)] + [(x, y) for (_, x, y, st, _) in stops[:done]]
    rest = [(x, y) for (_, x, y, st, _) in stops[done - 1:]]
    paths = (el("path", d=spline(done_pts), fill="none", stroke=t["blue"], stroke_width=2.2, stroke_dasharray="7 6",
                stroke_linecap="round") +
             el("path", d=spline(rest), fill="none", stroke=t["graphite"], stroke_width=2.2, stroke_dasharray="1 7",
                stroke_linecap="round"))
    out.append(svg(W, H, paths, style="position: absolute; left: 0; top: 0"))
    for i, (level, x, y, st, stars) in enumerate(stops):
        if st == "done":
            d = 44
            out.append(f'<button type="button" aria-label="Level {level}, {stars} stars" style="position: absolute; '
                       f'left: {x - d // 2}px; top: {y - d // 2}px; width: {d}px; height: {d}px; border: none; '
                       f'border-radius: 50%; background: {t["blue"]}; color: {t["paper"]}; font-family: inherit; '
                       f'font-size: 16px; font-weight: 800; padding: 0">{level}</button>')
            st_html = "".join(star(t, 13, i < stars) for i in range(3))
            out.append(f'<span style="position: absolute; left: {x - 21}px; top: {y - d // 2 - 16}px; display: flex; '
                       f'gap: 1px">{st_html}</span>')
        elif st == "next":
            d = 56
            out.append(f'<button type="button" aria-label="Level {level}, next" style="position: absolute; '
                       f'left: {x - d // 2}px; top: {y - d // 2}px; width: {d}px; height: {d}px; box-sizing: border-box; '
                       f'border: 3px solid {t["red"]}; border-radius: 50%; background: {t["card"]}; '
                       f'box-shadow: 0 0 0 4px {t["paper"]}, 0 0 0 6.5px {t["red"]}; color: {t["red"]}; '
                       f'font-family: inherit; font-size: 20px; font-weight: 800; padding: 0">{level}</button>')
            arrow = svg(34, 20, el("path", d="M32 12 q-14 6 -28 -2 M4 10 l7 -6 M4 10 l8 3", fill="none", stroke=t["red"],
                                   stroke_width=2, stroke_linecap="round", stroke_linejoin="round"),
                        style="transform: scaleX(-1)")
            out.append(f'<span aria-hidden="true" style="position: absolute; left: {x - 104}px; top: {y - 20}px; '
                       f'display: flex; align-items: center; gap: 2px; {HAND24}; font-size: 28px; color: {t["red"]}">'
                       f'next!{arrow}</span>')
        elif st == "locked":
            d = 44
            out.append(f'<button type="button" aria-label="Level {level}, locked" style="position: absolute; '
                       f'left: {x - d // 2}px; top: {y - d // 2}px; width: {d}px; height: {d}px; box-sizing: border-box; '
                       f'border: 2px dashed {t["graphite"]}; border-radius: 50%; background: {t["paper"]}; '
                       f'color: {t["graphite"]}; font-family: inherit; font-size: 16px; font-weight: 700; padding: 0">{level}</button>')
        elif st == "chest":
            body = (el("path", d="M8 22 q16 -14 32 0 v18 h-32 z", fill=t["card"], stroke=t["hi"], stroke_width=2,
                       stroke_linejoin="round") +
                    el("path", d="M8 26 h32 M21 24 h6 v7 h-6 z M12 12 l-3 -4 M24 7 v-5 M36 12 l3 -4", fill="none",
                       stroke=t["hi"], stroke_width=2, stroke_linecap="round", stroke_linejoin="round"))
            out.append(f'<button type="button" aria-label="Chest after level {stops[i - 1][0]}" style="position: absolute; '
                       f'left: {x - 24}px; top: {y - 26}px; width: 48px; height: 48px; border: none; background: transparent; '
                       f'padding: 0">{svg(48, 48, body, view="0 0 48 48")}</button>')
        elif st == "boss":
            body = boss_stop(t, world)
            out.append(f'<button type="button" aria-label="Level {level}, boss" style="position: absolute; left: {x - 34}px; '
                       f'top: {y - 40}px; width: 68px; height: 96px; border: none; background: transparent; padding: 0">'
                       f'{svg(68, 76, body, view="0 0 68 76")}'
                       f'<span style="display: block; text-align: center; {LABEL}; color: {t["pencil"]}">Boss {level}</span></button>')
    return "".join(out)


def people_icon(t):
    """The two-people icon of today's Play a game button: a red and a blue person."""
    return svg(28, 22, el("circle", cx=9, cy=7, r=4, fill="none", stroke=t["red"], stroke_width=1.8) +
               el("path", d="M2 21 q7 -10 14 0", fill="none", stroke=t["red"], stroke_width=1.8) +
               el("circle", cx=19, cy=7, r=4, fill="none", stroke=t["blue"], stroke_width=1.8) +
               el("path", d="M12 21 q7 -10 14 0", fill="none", stroke=t["blue"], stroke_width=1.8), view="0 0 28 22")


def vs_icon(t):
    """The icon of D-42's option 5, not chosen: a red dot, "vs" in pencil, a blue dot."""
    return svg(40, 22, el("circle", cx=6, cy=11, r=5.5, fill=t["red"]) + el("circle", cx=34, cy=11, r=5.5, fill=t["blue"]) +
               f'<text x="20" y="15.5" text-anchor="middle" font-family="Caveat, cursive" font-weight="700" '
               f'font-size="17" fill="{t["pencil"]}">vs</text>', view="0 0 40 22")


def board_icon(t, size=24):
    """Option 4 of D-42, not chosen: a scrap of board, two lines each way, with a red dot and a blue dot on it."""
    lines = el("path", d="M3 8.5 h18 M3 15.5 h18 M8.5 3 v18 M15.5 3 v18", fill="none", stroke=t["graphite"],
               stroke_width=1.4, stroke_linecap="round")
    dots = el("circle", cx=8.5, cy=8.5, r=3.2, fill=t["red"]) + el("circle", cx=15.5, cy=15.5, r=3.2, fill=t["blue"])
    return svg(size, size, lines + dots, view="0 0 24 24")


def margin_icon(t, ic, label, aria=None):
    aria_attr = f' aria-label="{aria}"' if aria else ""
    return (f'<button type="button"{aria_attr} style="width: 56px; height: 52px; border: none; background: transparent; '
            f'padding: 0; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 2px; '
            f'font-family: inherit; {SMALL}; font-weight: 700; color: {t["graphite"]}">{ic}{label}</button>')


def play_doodle(t, uid):
    """Option 3 of D-42: a doodle on the map that opens Play a game: a table with a game in progress on it,
    red and blue dots on squared paper, two stools, and the words in pencil."""
    s = dict(fill="none", stroke_width=1.5, stroke_linecap="round", stroke_linejoin="round")
    sheet = "M10 14 l64 -6 l4 30 l-64 6 z"
    grid = "".join(f"M{10 + 16 * k + 1} {14 - 1.5 * k} l4 30 " for k in (1, 2, 3)) + \
           "".join(f"M{11 + 1.3 * k} {14 + 10 * k} l64 -6 " for k in (1, 2))
    body = (el("path", d=sheet, fill=t["card"], stroke=t["pencil"], **{k: v for k, v in s.items() if k != "fill"}) +
            el("path", d=grid, stroke=t["blue_pale"], **s) +
            el("circle", cx=28, cy=22, r=3.5, fill=t["red"]) + el("circle", cx=45, cy=30, r=3.5, fill=t["blue"]) +
            el("circle", cx=44, cy=20, r=3.5, fill=t["red"]) + el("circle", cx=61, cy=27, r=3.5, fill=t["blue"]) +
            el("path", d="M2 50 h84 M10 50 v24 M78 50 v24 M2 50 l4 -4 h76 l4 4", stroke=t["pencil"], **s) +
            el("path", d="M-14 62 h14 M-12 62 v12 M-2 62 v12 M88 62 h14 M90 62 v12 M100 62 v12", stroke=t["graphite"], **s))
    pic = svg(120, 80, body, view="-16 0 120 80")
    return (f'<button type="button" aria-label="Play a game" style="position: absolute; right: 16px; bottom: 18px; '
            f'width: 132px; border: none; background: transparent; padding: 0; display: flex; flex-direction: column; '
            f'align-items: center; gap: 0">{pic}'
            f'<span style="{HAND24}; color: {t["pencil"]}; white-space: nowrap">Play a game</span></button>')


# The words of 1 vs 1, the note on the map that opens the games outside the levels (D-42).
VS_HEAD = "1 vs 1"
VS_LINES = ("the computer or a friend", "no levels, any board")
VS_TALKBACK = "1 vs 1: the computer or a friend. No levels, any board."


def map_play(t, uid, play):
    """The way to the games outside the levels, in each of D-42's options. Chosen: 1 vs 1, a taped note in the
    bottom right corner ("note"). Not chosen: the old Play a game button ("button"), a doodle on the map
    ("doodle"), the button with new words and icon ("words"), and a small labelled icon at the top of the margin
    column ("icon", which map_frame puts in the column)."""
    if play == "note":
        lines = "".join(f'<span style="{SMALL}; font-weight: 700; color: {t["graphite"]}; white-space: nowrap">{ln}</span>'
                        for ln in VS_LINES)
        # The title in the two inks, a red 1 against a blue 1: the picture of one side against the other, with no
        # icon beside it, so the note stays narrow enough to keep clear of the path.
        head = (f'<span style="color: {t["red"]}">1</span> vs <span style="color: {t["blue"]}">1</span>')
        return (f'<button type="button" aria-label="{VS_TALKBACK}" style="position: absolute; right: 12px; bottom: 24px; '
                f'border: none; padding: 4px 12px 8px 12px; display: flex; flex-direction: column; align-items: flex-start; '
                f'text-align: left; font-family: inherit; {note_style(t, -2)}">{tape(t, 62, -8, 44, 3)}'
                f'<span style="{HAND24}; font-size: 28px; line-height: 32px; white-space: nowrap">{head}</span>{lines}</button>')
    if play == "button":
        return (f'<button type="button" style="position: absolute; right: 16px; bottom: 26px; height: 52px; '
                f'box-sizing: border-box; border: 2px solid {t["graphite"]}; {BUTTON_SHAPE}; background: {t["card"]}; '
                f'color: {t["pencil"]}; font-family: inherit; {LABEL}; display: flex; align-items: center; gap: 8px; '
                f'padding: 0 16px">{people_icon(t)}Play a game</button>')
    if play == "words":
        return (f'<button type="button" aria-label="{VS_HEAD}: {VS_LINES[0]}" style="position: absolute; '
                f'right: 16px; bottom: 26px; height: 56px; box-sizing: border-box; border: 2px solid {t["graphite"]}; '
                f'{BUTTON_SHAPE}; background: {t["card"]}; color: {t["pencil"]}; font-family: inherit; display: flex; '
                f'align-items: center; gap: 10px; padding: 0 16px 0 14px; text-align: left">{vs_icon(t)}'
                f'<span style="display: flex; flex-direction: column"><span style="{LABEL}">{VS_HEAD}</span>'
                f'<span style="{SMALL}; color: {t["graphite"]}">{VS_LINES[0]}</span></span></button>')
    if play == "doodle":
        return play_doodle(t, uid)
    return ""


def map_frame(t, uid, extra="", done=3, world=1, play="note", w=W, h=H, shift=0):
    """The world map. play picks the way to the games outside the levels (map_play): D-42 chose 1 vs 1, a taped
    note in the bottom right corner; the other options stay for their frames. On a smaller phone (w, h) the path and its
    doodles move up by shift and left by half the lost width, so the next level stays low, near the thumb."""
    name, title, stars = WORLDS[world]
    page = svg(W, H, map_art(t, uid, world), style="position: absolute; left: 0; top: 0") + map_stops(t, done, world)
    if (w, h) != (W, H):
        # As in the app, squared paper lies behind the header, 124 dp, fading out at its foot, so the path
        # scrolls away under it. The page keeps its left edge, so the doodles keep clear of the margin column,
        # and loses 40 dp on the right.
        page = (f'<div style="position: absolute; left: 0; top: {-shift}px; width: {W}px; height: {H}px">{page}</div>'
                f'<div aria-hidden="true" style="position: absolute; left: 0; top: 0; width: {w}px; height: 124px; '
                f'background-color: {t["paper"]}; background-image: linear-gradient({t["grid"]} 1px, transparent 1px), '
                f'linear-gradient(90deg, {t["grid"]} 1px, transparent 1px); background-size: 24px 24px; '
                f'background-position: -1px -1px; -webkit-mask-image: linear-gradient(#000 85%, transparent); '
                f'mask-image: linear-gradient(#000 85%, transparent)"></div>')
    return root(t, page + map_header(t, world, name, title, stars) + map_chrome(t, uid, play) + extra, grid=True,
                margin=True, w=w, h=h)


def map_header(t, world, name, title, stars, name_size=None, opacity=(1, 1)):
    """The world in view, over the top of the map: its number, its name and the player's title beside the world's
    stars. name_size sets a long name's smaller type (D-52); its line keeps its height. opacity is (the number and
    the name, the title line), for the world's opening."""
    size = f"; font-size: {name_size}px; white-space: nowrap" if name_size else ""
    words, line = (f";opacity: {f(o)}" if o < 1 else "" for o in opacity)
    head = (f'<div style="{LABEL}; color: {t["graphite"]}{words}">World {world}</div>'
            f'<div style="{DISPLAY}; color: {t["blue"]}{size}{words}">{name}</div>'
            if opacity[0] > 0 else '<div style="height: 68px"></div>')
    return (f'<div style="position: absolute; left: 70px; top: 26px">{head}'
            f'<div style="display: flex; align-items: center; gap: 6px; {LABEL}{line}">{title}'
            f'<span style="color: {t["graphite"]}">·</span>{star(t, 16, True)}{stars}</div></div>')


def map_chrome(t, uid, play="note"):
    """What stays over the map as it scrolls: Settings, Today's puzzle, the margin icons and the way to the games
    outside the levels."""
    parts = [f'<div style="position: absolute; right: 6px; top: 26px">{icon_button(t, "settings", "Settings", t["pencil"])}</div>']
    parts.append(f'<button type="button" style="position: absolute; right: 12px; top: 120px; width: 158px; height: 56px; '
                 f'border: none; padding: 6px 8px; display: flex; align-items: center; gap: 6px; text-align: left; '
                 f'font-family: inherit; {note_style(t, 3)}">{tape(t, 40, -8, 44, -4)}'
                 f'{icon(ICONS["calendar"], t["red"], 24)}<span style="display: flex; flex-direction: column">'
                 f'<span style="{HAND24}; white-space: nowrap">Today\'s puzzle</span>'
                 f'<span style="{SMALL}; font-weight: 700; color: {t["graphite"]}">Streak 6</span></span></button>')
    icons = "".join(margin_icon(t, icon(ICONS[n], t["blue"], 24), lab)
                    for n, lab in (("shop", "Shop"), ("stats", "Stats"), ("help", "Rules")))
    if play == "icon":
        icons = margin_icon(t, board_icon(t), VS_HEAD, f"{VS_HEAD}: {VS_LINES[0]}") + icons
    parts.append(f'<div style="position: absolute; left: 1px; bottom: 22px; display: flex; flex-direction: column; '
                 f'gap: 4px">{icons}</div>')
    parts.append(map_play(t, uid, play))
    return "".join(parts)


# The level cards: Level 7, Siege; Reef, 4-18, whose board has holes (D-32); and Rocky Shore, 4-6, the first
# level with all five boosters (D-33).
# Where the computer has more dots than the player, `has` adds them under its head start (D-35).
CARDS = {
    "siege": dict(world=1, level=7, name="Siege", mission="Capture 8 dots", board="opening", plays="plays sharp",
                  start="starts 6 dots ahead", dots=30, boosters=(("Wall", "wall", 2), ("Hint", "hint", 1)), holes=None,
                  stars=("Capture 8 dots", "In 22 moves or fewer", "In 16 moves or fewer")),
    "reef": dict(world=4, level=18, name="Reef", mission="Win with only 19 dots", board="reef-start", plays="plays steady",
                 start="starts 3 dots ahead", has="has 28 dots", dots=19, boosters=FIVE_BOOSTERS,
                 holes="open", points=("holes-open", "rocks", "pearls"),
                 stars=("Win with only 19 dots", "Win by 2 dots", "Win by 4 dots")),
    "rocky-shore": dict(world=4, level=6, name="Rocky Shore", mission="Win", board="rocky-shore", plays="plays steady",
                        start="starts level with you", dots=26, boosters=FIVE_BOOSTERS, holes=None, points=("rocks",),
                        stars=("Win", "Win by 2 dots", "Win by 4 dots")),
    # 2-5, Fence Line (D-44): a rescue, whose card says how a dot is saved and names the dots to use.
    "fence-line": dict(world=2, level=5, name="Fence Line", mission=STAR_MISSION, board="fence-start",
                       plays="plays steady", start="starts 2 dots ahead", dots=5,
                       boosters=(("Wall", "wall", 1), ("Undo", "undo", 1)), holes=None,
                       how=STAR_HOW, stars=STAR_TARGETS),
}
# The line a level with holes adds under the board picture (decision 0034), bold words first.
HOLES_LINES = {
    "border": ("Holes are safe:", "a dot next to a hole can never be captured."),
    "open": ("Holes are open:", "a ring can go round a hole, so a dot next to one can be captured."),
}
# D-37: 4-2 Oyster, the first level with pearls, from its level file (G-44).
CARDS["oyster"] = dict(world=4, level=2, name="Oyster", mission=OYSTER_MISSION, board="oyster-start",
                       plays="plays steady", start="starts 3 dots behind", dots=3,
                       boosters=(("Hint", "hint", 1), ("Double dot", None, 1), ("Undo", "undo", 1)), holes=None,
                       points=("rocks", "pearls"),
                       stars=(OYSTER_MISSION, "In 2 moves or fewer", "In 1 move"))
# Up to this many chips sit in one row beside the board picture. More go in one row of their own under
# the picture and the computer, sharing the card's width like the game's tool bar (D-33).
CHIPS_BESIDE = 2


def booster_chip(t, name, ic, n, shared=False, small=False):
    """A dashed chip, 48 dp tall: the booster's icon and how many are left. In the shared row every chip takes
    an equal share of the width and centres its icon and count; a 320 dp phone leaves each about 49 dp."""
    size = (f'flex: 1 1 0; min-width: 0; justify-content: center; padding: 0; gap: {3 if small else 4}px'
            if shared else 'padding: 0 12px; gap: 4px')
    return (f'<button type="button" aria-label="{name}, {n}: what it does" style="height: 48px; box-sizing: border-box; '
            f'border: 1.5px dashed {t["blue"]}; border-radius: 24px; background: transparent; display: flex; '
            f'align-items: center; {size}; font-family: inherit; {LABEL}; color: {t["blue"]}; white-space: nowrap">'
            f'{icon(ICONS[ic], t["blue"], 20, 2) if ic else booster_pic(t, ic, t["blue"], 20)}×{n}</button>')


def level_card(t, uid, card="siege", small=False):
    """The card itself, at the bottom of the screen. A small phone (under 700 dp tall) gets a 96 dp picture, a 40 dp
    face, 10 dp above the title and between the card's parts, so the head start keeps to one line. In the app, under the
    status and gesture bars, Reef's card, with its lines for holes, rocks and pearls, scrolls by about 150 dp on a
    320 x 568 phone."""
    k = CARDS[card]
    torn = svg(340, 10, el("path", d="M0 10 L0 4 " + " ".join(f"L{x} {4 + (3 if (x // 10) % 2 else -2)}" for x in range(10, 341, 10)) + " L340 10 Z",
                           fill=t["card"]), view="0 0 340 10", style="position: absolute; left: 0; top: -9px; width: 100%")
    shared = len(k["boosters"]) > CHIPS_BESIDE
    chips = "".join(booster_chip(t, name, ic, n, shared, small) for name, ic, n in k["boosters"])
    rows = "".join(
        f'<div style="display: flex; align-items: center; gap: 8px"><span style="display: flex">'
        f'{"".join(star(t, 16, i < j) for i in range(3))}</span><span style="{BODY}">{text}</span></div>'
        for j, text in enumerate(k["stars"], 1))
    pos = POSITIONS[k["board"]]
    n = pos.get("n", 15)
    px = 96 if small else 120
    picture = (theme_board_svg(dict(t, style="notebook"), k["board"], uid + "m", size=px, sp=px / n, mini=True)
               if "holes" in pos else board_svg(t, k["board"], uid + "m", size=px, sp=px / n, mini=True))
    holes = ""
    if k.get("points"):  # D-37: a line for each kind of special point, after its mark, as in the level note
        holes = point_lines(t, k["points"])
    elif k["holes"]:
        bold, rest = HOLES_LINES[k["holes"]]
        holes = f'<div style="{BODY}"><b style="font-weight: 700">{bold}</b> {rest}</div>'
    beside = "" if shared else f'<div style="display: flex; flex-wrap: wrap; gap: 8px">{chips}</div>'
    under = f'<div style="display: flex; gap: {6 if small else 8}px; margin-top: -4px">{chips}</div>' if shared else ""
    return (f'<div role="dialog" aria-label="Level {k["level"]}, {k["name"]}" style="position: absolute; left: 10px; right: 10px; bottom: 16px; '
            f'box-sizing: border-box; padding: {10 if small else 14}px 16px 16px; display: flex; flex-direction: column; gap: {10 if small else 12}px; '
            f'font-family: Nunito, system-ui, sans-serif; {note_style(t, -0.8)}">{torn}'
            f'<div style="display: flex; align-items: flex-start">'
            f'<div style="flex: 1"><div style="{LABEL}; color: {t["graphite"]}">World {k["world"]} · Level {k["level"]}</div>'
            f'<div style="{DISPLAY}; color: {t["blue"]}">{k["name"]}</div></div>'
            f'{icon_button(t, "close", "Close", style="margin: -6px -8px 0 0")}</div>'
            f'<div style="display: flex; align-items: center; gap: 8px; margin-top: -6px">{icon(ICONS["target"], t["red"], 24)}'
            f'<span style="{TITLE}">{k["mission"]}</span></div>'
            f'{how_line(t, k["how"], margin=-10) if k.get("how") else ""}'
            f'<div style="display: flex; gap: {12 if small else 14}px; align-items: {"flex-end" if shared else "center"}">'
            f'<div style="border: 1px solid {t["grid"]}; flex-shrink: 0; display: flex">{picture}</div>'
            f'<div style="display: flex; flex-direction: column; gap: 6px; min-width: 0">'
            f'<div style="display: flex; align-items: center; gap: {6 if small else 8}px">{face(t, "determined", 40 if small else 48)}'
            f'<div><div style="{LABEL}; color: {t["blue"]}">Computer</div>'
            f'<div style="{SMALL}; color: {t["graphite"]}">{k["plays"]}<br>{k["start"]}'
            f'{"<br>" + k["has"] if k.get("has") else ""}</div></div></div>'
            f'<div style="{SMALL}; color: {t["graphite"]}">You have {k["dots"]} dots. Boosters:</div>'
            f'{beside}</div></div>{under}'
            f'{holes}'
            f'<div style="display: flex; flex-direction: column; gap: 2px">{rows}</div>'
            f'{main_button(t, "Start")}</div>')


def level_card_frame(t, uid, card="siege"):
    scrim = f'<div aria-hidden="true" style="position: absolute; inset: 0; background: {t["scrim"]}"></div>'
    return map_frame(t, uid, scrim + level_card(t, uid, card), world=CARDS[card]["world"])


def small_level_card_frame(t, uid, card="rocky-shore"):
    """The card at 320 x 568: the map's top shows behind, as on the small setup frame."""
    scrim = f'<div aria-hidden="true" style="position: absolute; inset: 0; background: {t["scrim"]}"></div>'
    return (f'<div style="position: relative; width: 320px; height: 568px; overflow: hidden; background: {t["paper"]}; '
            f'font-family: Nunito, system-ui, sans-serif; color: {t["pencil"]}">'
            f'<div style="position: absolute; left: -20px; top: 0">{map_frame(t, uid, world=CARDS[card]["world"])}</div>'
            f'{scrim}{level_card(t, uid, card, small=True)}</div>')


# ------------------------------------------------------- the update note ----
# D-36: the note that says a new version of the game has downloaded (A-34's flexible update), with Restart to
# install it. It is pinned to the map like Today's puzzle and does not dim it, so the map stays in use. On a phone
# 700 dp tall or more it sits under Today's puzzle, over the locked levels above the next one; on a shorter phone,
# where there is no room between Today's puzzle and the next level, it sits over Today's puzzle.
UPDATE_HEAD = "A new version is ready"
UPDATE_LINE = "Pinfold closes for a moment and opens again. Your games are kept."
UPDATE_TALKBACK = "A new version of Pinfold is ready. Restart to install it. Your games are kept."
UPDATE_TOP = {"tall": 212, "short": 124}  # the note's top, under Today's puzzle (120 to 176) or over it


def update_note(t, style="", card=False):
    """The note: the head in handwriting, one line on what Restart does, a small Later and the big Restart. On the
    map it is a taped note; card=True draws it as the card that dims the map, the option not chosen."""
    later = (f'<button type="button" style="height: 56px; flex-shrink: 0; box-sizing: border-box; padding: 0 18px; '
             f'border: 2px solid {t["graphite"]}; {BUTTON_SHAPE}; background: {t["card"]}; color: {t["pencil"]}; '
             f'font-family: inherit; {TITLE}">Later</button>')
    pin = "" if card else tape(t, 122, -9, 56, 3)
    head = f'<div style="{HAND24}; font-size: 28px; line-height: 34px; color: {t["pencil"]}">{UPDATE_HEAD}</div>'
    if card:  # the option not chosen: a card like the Level card, its head in the Level card's display type
        head = f'<div style="{DISPLAY}; color: {t["blue"]}">{UPDATE_HEAD}</div>'
    role = 'role="dialog" aria-modal="true"' if card else 'role="region" aria-live="polite"'
    return (f'<div {role} aria-label="{UPDATE_TALKBACK}" style="position: absolute; box-sizing: border-box; '
            f'padding: {16 if card else 12}px 16px 14px; display: flex; flex-direction: column; gap: 4px; '
            f'font-family: Nunito, system-ui, sans-serif; {note_style(t, -0.8 if card else -1.5)}; {style}">{pin}'
            f'{head}<div style="font-weight: 500; font-size: 14px; line-height: 20px; color: {t["graphite"]}">{UPDATE_LINE}</div>'
            f'<div style="display: flex; gap: 12px; margin-top: 10px">{later}{main_button(t, "Restart", "flex: 1")}</div></div>')


def ease_out(u):
    """Compose's LinearOutSlowInEasing: the cubic Bezier (0, 0, 0.2, 1)."""
    lo, hi = 0.0, 1.0
    for _ in range(40):
        s = (lo + hi) / 2
        x = 3 * (1 - s) * s * s * 0.2 + s ** 3
        lo, hi = (s, hi) if x < u else (lo, s)
    s = (lo + hi) / 2
    return 3 * (1 - s) * s * s + s ** 3


def update_map_frame(t, uid, arrive=1.0):
    """The map with the note (D-36), on a 360 x 800 phone. arrive is how far its arrival has eased (0 to 1): it
    drops onto the page from 12 dp higher and 104%, fading in."""
    a = arrive
    move = (f"; opacity: {f(a)}; transform: translateY({f(-12 * (1 - a))}px) scale({f(1.04 - 0.04 * a)}) rotate(-1.5deg)"
            if a < 1 else "")
    note = update_note(t, f"left: 44px; right: 16px; top: {UPDATE_TOP['tall']}px{move}")
    return map_frame(t, uid, note)


def small_update_map_frame(t, uid):
    """The map with the note on a 320 x 568 phone: over Today's puzzle, clear of the next level."""
    note = update_note(t, f"left: 14px; right: 14px; top: {UPDATE_TOP['short']}px")
    return map_frame(t, uid, note, w=SMALL_PHONE[0], h=SMALL_PHONE[1], shift=260)


def update_card_frame(t, uid):
    """The option not chosen: the note as a card at the bottom, over a dimmed map, as the Level card."""
    scrim = f'<div aria-hidden="true" style="position: absolute; inset: 0; background: {t["scrim"]}"></div>'
    return map_frame(t, uid, scrim + update_note(t, "left: 10px; right: 10px; bottom: 16px", card=True))


# ------------------------------------------------- the Licences page's notices ----
# Settings > Credits and licences > Open-source licences (A-61), drawn as the app's PaperPage draws it: squared paper,
# the margin line, Back and the handwritten title, and a column from 64 dp to 16 dp from the right edge that scrolls
# under them. Below today's libraries and licence texts, a heading and one row per notice the store build carries,
# made when the game is built: the libraries' own and the code from other projects inside Google's libraries. A row
# opens its text on a white card in place, as the licence texts above are drawn; a library whose notice is only the
# Apache License's address says where its text is.

NOTICES_HEAD = "Notices from the libraries"
NOTICES_INTRO = ("The libraries above hold code from other open-source projects too. Here is every notice the game "
                 "carries, collected when this version was built. Tap one to read it.")
NOTICES_APACHE = "Under the Apache License 2.0, printed in full above."
NOTICES_START = ["Activity", "Activity Compose", "Activity Kotlin Extensions", "Android App Startup Runtime",
                 "Android Arch-Common", "Android Arch-Runtime", "Android Graphics Path", "Android Resources Library",
                 "Android SDK Extras", "Android SDK Platforms"]
NOTICES_BSD = ["Preferences External Protobuf", "Privacy Sandbox for Ad Services", "Profile Installer", "Protobuf Nano",
               "Protocol Buffers", "Protocol Buffers for Go v2"]
PROTOBUF_NOTICE = (  # Protocol Buffers' notice, as Play services carries it (third_party_licenses.json), reflowed
    "Copyright 2008, Google Inc. All rights reserved.\n\n"
    "Redistribution and use in source and binary forms, with or without modification, are permitted provided that "
    "the following conditions are met:\n\n"
    "* Redistributions of source code must retain the above copyright notice, this list of conditions and the "
    "following disclaimer. * Redistributions in binary form must reproduce the above copyright notice, this list of "
    "conditions and the following disclaimer in the documentation and/or other materials provided with the "
    "distribution. * Neither the name of Google Inc. nor the names of its contributors may be used to endorse or "
    "promote products derived from this software without specific prior written permission.\n\n"
    "THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS \"AS IS\" AND ANY EXPRESS OR IMPLIED "
    "WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A "
    "PARTICULAR PURPOSE ARE DISCLAIMED.")
PLAY_CORE_END = ("Google may make changes to these terms at any time with notice and the opportunity to decline "
                 "further use of the Play Core Software Development Kit. Google will post notice of modifications to "
                 "the terms at https://developer.android.com/guide/playcore/license. Changes will not be retroactive.")
CHEVRON = "M9 5l7 7-7 7"  # the app's Doodles.CHEVRON, pointing right; turned down for a shut row and up for an open one


def page_head(t, title):
    """The app's PageHeader, the top of every full-screen page: under the status bar's 24 dp, Back and the title in a
    56 dp row."""
    return (f'<div style="position: absolute; left: 0; right: 0; top: 24px; height: 56px; display: flex; '
            f'align-items: center; gap: 8px; padding-left: 4px">'
            f'{icon_button(t, "left", "Back", t["blue"], isize=26)}'
            f'<h1 style="margin: 0; {DISPLAY}; font-size: 34px; line-height: 40px; color: {t["blue"]}; '
            f'white-space: nowrap">{title}</h1></div>')


def paper_page(t, title, body, top):
    """The app's PaperPage: its header (page_head), then the column, scrolled so that its content starts at top (dp
    from the top of the screen); the column is clipped under the title row."""
    column = (f'<div style="position: absolute; left: 64px; right: 16px; top: {top}px">{body}</div>')
    return root(t, f'<div style="position: absolute; left: 0; right: 0; top: 80px; bottom: 0; overflow: hidden">'
                   f'<div style="position: absolute; left: 0; right: 0; top: -80px">{column}</div></div>{page_head(t, title)}',
                grid=True, margin=True)


def section_head(t, text):
    return (f'<h2 style="margin: 0; height: 40px; box-sizing: border-box; display: flex; align-items: flex-end; '
            f'padding-bottom: 4px; {HAND24}; font-size: 24px; color: {t["red"]}; white-space: nowrap">{text}</h2>')


def page_card(t, text, size=14, line=20, pad="10px 12px", top=4, bottom=8):
    paras = "".join(f'<p style="margin: 0 0 {line}px">{p}</p>' for p in text.split("\n\n"))
    return (f'<div style="margin: {top}px 0 {bottom}px; padding: {pad}; background: {t["card"]}; '
            f'box-shadow: 0 1px 3px {t["shadow"]}; font-weight: 500; font-size: {size}px; line-height: {line}px; '
            f'color: {t["pencil"]}; white-space: pre-line; overflow-wrap: anywhere">'
            f'<div style="margin-bottom: -{line}px">{paras}</div></div>')


def notice_row(t, name, opened=False):
    """A notice's row: its name in the menu rows' type, and a chevron that points down, or up while the row is open;
    the dashed line under it as under every Settings row. TalkBack hears the name and whether it is open."""
    turn = -90 if opened else 90
    chevron = (f'<span aria-hidden="true" style="display: block; width: 18px; height: 18px; transform: '
               f'rotate({turn}deg)">{icon(CHEVRON, t["blue"], 18, 2)}</span>')
    line = (f'background-image: linear-gradient(90deg, {t["blue"]}40 4px, transparent 4px); '
            f'background-size: 7px 1px; background-repeat: repeat-x; background-position: left bottom')
    return (f'<button type="button" aria-expanded="{str(opened).lower()}" style="width: 100%; min-height: 48px; '
            f'display: flex; align-items: center; gap: 8px; padding: 0; border: none; background-color: transparent; '
            f'{line}; font-family: inherit; text-align: left; color: {t["pencil"]}">'
            f'<span style="flex: 1; {LABEL}; font-size: 15px">{name}</span>{chevron}</button>')


def notices_frame(t, uid, moment):
    """The notices part of the Licences page: "start" scrolled to its heading, "apache" with the first row open,
    whose notice is only the Apache License's address, "bsd" scrolled to Protocol Buffers, open."""
    if moment == "bsd":
        rows = "".join(notice_row(t, n, n == "Protocol Buffers") +
                       (page_card(t, PROTOBUF_NOTICE, 12, 16, "12px", 4, 4) if n == "Protocol Buffers" else "")
                       for n in NOTICES_BSD[2:])
        return paper_page(t, "Open-source licences", rows, 80 - 4)
    rows = "".join(notice_row(t, n, moment == "apache" and i == 0) +
                   (page_card(t, NOTICES_APACHE, 12, 16, "12px", 4, 4) if moment == "apache" and i == 0 else "")
                   for i, n in enumerate(NOTICES_START))
    end = page_card(t, PLAY_CORE_END, 12, 16, "12px", 4, 0)
    return paper_page(t, "Open-source licences",
                      end + section_head(t, NOTICES_HEAD) + page_card(t, NOTICES_INTRO) + rows, 80 - 72)


# ---------------------------------------------------- the Shop's small boards ----
# The Shop (D-27 wireframes, Shop) shows every item on a small board of 5 x 5 points: a red ring round
# one blue piece, and a few loose pieces of each side. Themes draw their own; a piece style or a ring
# effect is drawn in the theme in use, in the version the phone picks (docs/design/cosmetics.md).

SHOP_BOARD = dict(red=[(1, 2), (2, 1), (3, 2), (2, 3), (0, 4)], blue=[(2, 2), (4, 1), (3, 4), (0, 0)],
                  areas=[area("red", [(1, 2), (2, 1), (3, 2), (2, 3)], [(2, 2)])], last=(3, 4))
SHOP_ITEMS = {  # tab: [(name, piece style, ring effect, status, status ink)]
    "pieces": [("Standard", None, None, "In use", "red"), ("Hearts and clubs", "cards", None, "Owned", "graphite"),
               ("Flame and frost", "fire", None, "$0.99", "pencil")],
    "rings": [("Standard", None, None, "In use", "red"), ("Lasso", None, "lasso", "$0.99", "pencil"),
              ("Rubber stamp", None, "stamp", "Owned", "graphite")],
}


def shop_board(t, pieces, rings, uid, size):
    """An item on the Shop's small board, drawn in the theme in use (here t)."""
    board = dict(t, style=t.get("style", "notebook"), pieces=pieces, rings=rings)
    return theme_board_svg(board, SHOP_BOARD, uid, size=size, sp=size / 5)


def shop_frame(t, uid, tab):
    """The Shop on its Pieces or Rings tab, as on the D-27 wireframe, with each item on its small board.
    The screen is Notebook's in every theme; the boards are drawn in the theme in use, here Notebook."""
    tabs = "".join(
        f'<button type="button" role="tab" aria-selected="{"true" if key == tab else "false"}" style="height: 48px; '
        + (f'border: 2px solid {t["blue"]}; border-bottom: none; border-radius: 12px 14px 0 0; background: {t["card"]}; '
           f'color: {t["blue"]}; margin-bottom: -2px; ' if key == tab else
           f'border: none; background: transparent; color: {t["graphite"]}; ')
        + f'font-family: inherit; {LABEL}; font-size: 15px; padding: 0 14px">{label}</button>'
        for key, label in (("themes", "Themes"), ("pieces", "Pieces"), ("rings", "Rings")))
    tiles = []
    for k, (name, pieces, rings, status, ink) in enumerate(SHOP_ITEMS[tab]):
        tiles.append(f'<button type="button" style="border: none; background: {t["card"]}; box-shadow: 0 1px 4px {t["shadow"]}; '
                     f'transform: rotate({(-1, 1, 0.5, -0.8)[k]}deg); color: {t["pencil"]}; font-family: inherit; padding: 8px; '
                     f'display: flex; flex-direction: column; gap: 6px; text-align: left">'
                     f'{shop_board(t, pieces, rings, f"{uid}{k}", 140)}'
                     f'<span style="{HAND24}">{name}</span>'
                     f'<span style="{SMALL}; font-weight: 800; color: {t[ink]}">{status}</span></button>')
    back = icon("M15 5l-7 7 7 7", t["blue"], 26, 2)
    inner = (f'<div style="position: absolute; left: 4px; top: 28px; display: flex; align-items: center; gap: 8px">'
             f'<button type="button" aria-label="Back to the map" style="width: 48px; height: 48px; border: none; '
             f'background: transparent; padding: 0; display: flex; align-items: center; justify-content: center">{back}</button>'
             f'<span style="{DISPLAY}; color: {t["blue"]}">Shop</span></div>'
             f'<div role="tablist" aria-label="Kinds" style="position: absolute; left: 0; right: 0; top: 92px; display: flex; '
             f'gap: 4px; padding: 0 16px; border-bottom: 2px solid {t["blue"]}">{tabs}</div>'
             f'<div style="position: absolute; left: 16px; right: 16px; top: 160px; display: grid; '
             f'grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 14px">{"".join(tiles)}</div>'
             f'<div style="position: absolute; left: 0; right: 0; bottom: 28px; text-align: center; {LABEL}; '
             f'color: {t["graphite"]}; text-decoration: underline">Restore purchases</div>')
    return root(t, inner, grid=True)


# ------------------------------------------------------ Neon arcade, sharp ----
# D-41: Neon arcade looked soft next to Notebook and Star chart. Each sheet puts boards side by side at the
# app's sizes: the Shop tile (the Themes tab's 5 x 5 sample at 142 dp, turned as the app turns it), a phone
# board at 15 x 15 (24 dp spacing) and a small phone's at 20 x 20 (16 dp). The position is the win after the
# big capture, with the pair still in danger, so every ring, glow and threat mark shows.

SHARP_W, SHARP_TILE, SHARP_ROW = 920, 142, 408
SHARP_NAMES = {"notebook": "Notebook", "star": "Star chart", "neon": "Neon arcade"}
SHARP_15 = dict(POSITIONS["win"], near=PAIR, closing=[((9, 9), "blue")])


def shifted(pos, dx, dy):
    """A position moved dx, dy points (a bigger board round the same game)."""
    mv = lambda p: (p[0] + dx, p[1] + dy)  # noqa: E731
    return dict(pos, red=[mv(p) for p in pos["red"]], blue=[mv(p) for p in pos["blue"]],
                areas=[dict(a, ring=[mv(p) for p in a["ring"]], inside=[mv(p) for p in a["inside"]]) for a in pos["areas"]],
                last=mv(pos["last"]) if pos.get("last") else None, near=[mv(p) for p in pos.get("near", ())],
                closing=[(mv(p), side) for p, side in pos.get("closing", ())])


SHARP_20 = shifted(SHARP_15, 2, 2)

# The look of Neon arcade before D-41, spelt out, so the sheets keep it whatever the theme becomes.
NEON_BEFORE = {"light": dict(glow=GLOW, ring_glow=GLOW, core=CORE, red_core="#F77DB7", blue_core="#5FC9DB"),
               "dark": dict(glow=GLOW, ring_glow=GLOW, core=CORE)}
# The options (the D-41 card), each as changes to it: (title, light, dark, the Shop tile's own changes).
SHARP_OPTIONS = {
    "1": ("Option 1: no glow round pieces in the light version", dict(glow=0), {}, {}),
    "2": ("Option 2: a glow 1/16 of the dot size (0.75 dp at 24 dp spacing)", dict(glow_share=1 / 16),
          dict(glow_share=1 / 16), {}),
    "3": ("Option 3: a tube without its glow, one line and its core", dict(ring_glow=0), dict(ring_glow=0), {}),
    "4": ("Option 4: deeper glow colours in the light version (the cores)", dict(red_glow="#F77DB7", blue_glow="#5FC9DB"),
          {}, {}),
    "5": ("Option 5: the look kept, the Shop tile's pieces at the phone's size", {}, {}, dict(dot_max=12, ring_max=2)),
}


def neon_as(version, changes):
    return {**BOARD_THEMES["neon-arcade"][version], **NEON_BEFORE[version], **changes}


def sharp_frame(version, title, rows):
    """A sheet of rows (label, board theme, the Shop tile's own changes): the tile, 15 x 15 and 20 x 20 boards."""
    nb = THEMES[version]
    head = (f'<div style="position: absolute; left: 16px; top: 12px; {TITLE}">{title}</div>' +
            "".join(f'<div style="position: absolute; left: {x}px; top: 52px; {SMALL}; color: {nb["graphite"]}">{text}</div>'
                    for x, text in ((16, "Shop tile, 142 dp"), (200, "Phone: 15 × 15 points, 24 dp apart"),
                                    (584, "Small phone: 20 × 20 points, 16 dp apart"))))
    out = []
    for k, (label, theme, turn, tile) in enumerate(rows):
        top, uid = 84 + k * SHARP_ROW, f"s{version[0]}{k}"
        board = theme
        card = (f'<div style="position: absolute; left: 16px; top: {top + 28}px; background: {nb["card"]}; '
                f'box-shadow: 0 1px 4px {nb["shadow"]}; padding: 8px; transform: rotate({turn}deg)">'
                f'{theme_board_svg(dict(board, **tile), SHOP_BOARD, uid + "t", size=SHARP_TILE, sp=SHARP_TILE / 5)}'
                f'<div style="{HAND24}; color: {nb["pencil"]}; margin-top: 6px">{SHARP_NAMES[theme["style"]]}</div></div>')
        out.append(f'<div style="position: absolute; left: 16px; top: {top}px; {LABEL}">{label}</div>' + card +
                   f'<div style="position: absolute; left: 200px; top: {top + 28}px">'
                   f'{theme_board_svg(board, SHARP_15, uid + "a", size=360, sp=24.0)}</div>'
                   f'<div style="position: absolute; left: 584px; top: {top + 28}px">'
                   f'{theme_board_svg(board, SHARP_20, uid + "b", size=320, sp=16.0)}</div>')
    return root(nb, head + "".join(out), w=SHARP_W, h=84 + len(rows) * SHARP_ROW)


def sharp_rows(version, which):
    """The rows of a sheet: the three themes as they are, or Neon arcade before and with an option."""
    star, neon = BOARD_THEMES["star-chart"][version], neon_as(version, {})
    notebook = dict(THEMES[version], style="notebook")
    if which == "compare":
        return [("Notebook", notebook, -1, {}), ("Star chart", star, 1, {}), ("Neon arcade: before D-41", neon, 0.5, {})]
    if which == "chosen":  # the theme as theme-neon-arcade.md gives it now
        return [("Notebook", notebook, -1, {}), ("Star chart", star, 1, {}),
                ("Neon arcade: the chosen look", BOARD_THEMES["neon-arcade"][version], 0.5, {})]
    title, light, dark, tile = SHARP_OPTIONS[which]
    return [("Neon arcade: before D-41", neon, 0.5, {}),
            (title, neon_as(version, light if version == "light" else dark), 0.5, tile)]


SHARP_FRAMES = [("sharp-compare", "SharpCompare", "Neon arcade beside Notebook and Star chart", "compare")] + [
    (f"sharp-option-{k}", f"SharpOption{k}", v[0], k) for k, v in SHARP_OPTIONS.items()] + [
    ("sharp-chosen", "SharpChosen", "Chosen: no glow in the light version, a softer core; the dark version kept", "chosen")]


# ------------------------------------------------------------------ output ----

SMALL_PHONE = (320, 568)
FRAMES = [  # file stem, canvas name, title, drawer, size
    ("game-start", "GameStart", "Game: the level opens", lambda t, u: game_frame(t, "opening", u), (W, H)),
    ("game-threat", "GameThreat", "Game: a threat", lambda t, u: game_frame(t, "threat", u), (W, H)),
    ("game-big-capture", "GameBigCapture", "Game: right after a big capture", lambda t, u: game_frame(t, "big", u), (W, H)),
    ("result-win", "ResultWin", "Result: won, two stars", lambda t, u: game_frame(t, "win", u), (W, H)),
    ("map", "Map", "World map (home)", lambda t, u: map_frame(t, u), (W, H)),
    ("level-card", "LevelCard", "Level card", lambda t, u: level_card_frame(t, u), (W, H)),
    ("level-card-holes", "LevelCardHoles", "Level card: Reef, a board with holes",
     lambda t, u: level_card_frame(t, u, "reef"), (W, H)),
    ("level-card-five", "LevelCardFive", "Level card: Rocky Shore, five boosters",
     lambda t, u: level_card_frame(t, u, "rocky-shore"), (W, H)),
    ("small-level-card-five", "SmallLevelCardFive", "Small phone: Level card, five boosters",
     lambda t, u: small_level_card_frame(t, u), SMALL_PHONE),
    ("small-level-card-holes", "SmallLevelCardHoles", "Small phone: Level card, Reef, five boosters and holes",
     lambda t, u: small_level_card_frame(t, u, "reef"), SMALL_PHONE),
    ("game-reef", "GameReef", "Game: Reef, holes, rocks and pearls", lambda t, u: game_frame(t, "reef", u), (W, H)),
    ("game-undo", "GameUndo", "Game: Undo's preview", lambda t, u: game_frame(t, "undo", u), (W, H)),
    ("boosters", "Boosters", "Boosters", lambda t, u: boosters_frame(t, u), (W, H)),
    ("small-game-threat", "SmallGameThreat", "Small phone: a threat", lambda t, u: small_game_frame(t, "threat", u),
     SMALL_PHONE),
    ("small-game-undo", "SmallGameUndo", "Small phone: Undo's preview", lambda t, u: small_game_frame(t, "undo", u),
     SMALL_PHONE),
    ("game-drag", "GameDrag", "Game: placing by drag", lambda t, u: game_frame(t, "drag", u), (W, H)),
    ("small-game-drag", "SmallGameDrag", "Small phone: placing by drag", lambda t, u: small_game_frame(t, "drag", u),
     SMALL_PHONE),
    ("game-wall-drag", "GameWallDrag", "Game: Wall aimed by drag", lambda t, u: game_frame(t, "wall-aim", u), (W, H)),
    ("small-game-wall-drag", "SmallGameWallDrag", "Small phone: Wall aimed by drag",
     lambda t, u: small_game_frame(t, "wall-aim", u), SMALL_PHONE),
    ("game-bomb-drag", "GameBombDrag", "Game: Bomb aimed by drag", lambda t, u: game_frame(t, "bomb-aim", u), (W, H)),
    ("game-threat-links", "GameThreatLinks", "Game: a threat, links on",
     lambda t, u: game_frame(t, "threat", u, links=True), (W, H)),
    # Free play and two players: the setup, Stop and Done (D-16).
    ("play-setup", "PlaySetup", "Play a game: the setup", lambda t, u: setup_frame(t, u), (W, H)),
    ("play-replace", "PlayReplace", "Play a game: replace the saved game?",
     lambda t, u: setup_frame(t, u, replace=True), (W, H)),
    ("game-free-open", "GameFreeOpen", "Free play: an open-ended game", lambda t, u: free_frame(t, "free-open", u), (W, H)),
    ("game-free-stop", "GameFreeStop", "Free play: Stop's note", lambda t, u: free_frame(t, "free-stop", u), (W, H)),
    ("game-computer-stops", "GameComputerStops", "Free play: the computer stopped",
     lambda t, u: free_frame(t, "free-computer-stops", u), (W, H)),
    ("game-two-done", "GameTwoDone", "Two players: Red stopped, Blue collects",
     lambda t, u: free_frame(t, "two-done", u), (W, H)),
    ("small-play-setup", "SmallPlaySetup", "Small phone: Play a game, the setup", lambda t, u: small_setup_frame(t, u),
     SMALL_PHONE),
] + [
    (f"map-world-{n}", f"MapWorld{n}", f"Map page: World {n}, {WORLDS[n][0]}",
     lambda t, u, n=n: map_frame(t, u, world=n), (W, H)) for n in (2, 3, 4)
] + [
    (f"game-world-{n}", f"GameWorld{n}", f"Game: a threat in World {n}, with its board touches",
     lambda t, u, n=n: game_frame(t, "threat", u, world=n), (W, H)) for n in (2, 3, 4)
]


# Play a game on the map (D-42): the options not chosen, on World 1's page. The one chosen, 1 vs 1 on a taped note,
# is map_frame's default, so the map frames show it; it is drawn once more on a small phone (320 x 568), where the
# path moves up to keep the next level near the thumb.
PLAY_FRAMES = [  # file stem, canvas name, title, drawer, size
    ("map-play-keep", "MapPlayKeep", "Play a game, option 1: keep the button",
     lambda t, u: map_frame(t, u, play="button"), (W, H)),
    ("map-play-doodle", "MapPlayDoodle", "Play a game, option 3: a doodle on the map",
     lambda t, u: map_frame(t, u, play="doodle"), (W, H)),
    ("map-play-icon", "MapPlayIcon", "Play a game, option 4: a small labelled icon in the margin",
     lambda t, u: map_frame(t, u, play="icon"), (W, H)),
    ("map-play-words", "MapPlayWords", "Play a game, option 5: the button with new words and icon",
     lambda t, u: map_frame(t, u, play="words"), (W, H)),
    ("small-map-play-note", "SmallMapPlayNote", "Small phone: 1 vs 1 on the map",
     lambda t, u: map_frame(t, u, w=SMALL_PHONE[0], h=SMALL_PHONE[1], shift=260), SMALL_PHONE),
]


# The update note (D-36): the map with it on both phones, its arrival halfway, and the option not chosen.
UPDATE_FRAMES = [  # file stem, canvas name, title, drawer, size
    ("update-map", "UpdateMap", "The update note on the map", lambda t, u: update_map_frame(t, u), (W, H)),
    ("small-update-map", "SmallUpdateMap", "Small phone: the update note on the map",
     lambda t, u: small_update_map_frame(t, u), SMALL_PHONE),
    ("update-arrive", "UpdateArrive", "The update note arriving, 150 ms of 300",
     lambda t, u: update_map_frame(t, u, arrive=ease_out(0.5)), (W, H)),
    ("update-card", "UpdateCard", "The update note, option not chosen: a card over the dimmed map",
     lambda t, u: update_card_frame(t, u), (W, H)),
]


# The Licences page's notices (A-61): the heading and the first rows, a row whose notice is the Apache License's
# address, open, and Protocol Buffers' BSD notice, open.
NOTICE_FRAMES = [  # file stem, canvas name, title, moment
    ("licences-notices", "LicencesNotices", "Licences: the notices from the libraries, under the licence texts", "start"),
    ("licences-notice-apache", "LicencesNoticeApache", "Licences: a notice under the Apache License, open", "apache"),
    ("licences-notice-bsd", "LicencesNoticeBsd", "Licences: Protocol Buffers' notice, open", "bsd"),
]


# 1 vs 1, who plays then the board (D-39): the chosen design on both phones, with and without a saved game, then
# options 2 and 3, which were not chosen. Option 1 is the D-16 frame `play-setup`; option 4 is the design.
VS_FRAMES = [  # file stem, canvas name, title, drawer, size
    ("vs-pick", "VsPick", "1 vs 1: who plays, each card with its board and length",
     lambda t, u: vs_frame(t, u, vs_pick_note(t)), (W, H)),
    ("vs-pick-saved", "VsPickSaved", "1 vs 1: who plays, a game against the computer saved",
     lambda t, u: vs_frame(t, u, vs_pick_note(t, saved=True)), (W, H)),
    ("vs-setup-computer", "VsSetupComputer", "1 vs 1: Against the computer, its board and length, Start",
     lambda t, u: vs_frame(t, u, vs_setup_note(t, u)), (W, H)),
    ("vs-setup-two", "VsSetupTwo", "1 vs 1: Two players, their own board and length, Start",
     lambda t, u: vs_frame(t, u, vs_setup_note(t, u, "two")), (W, H)),
    ("vs-saved", "VsSaved", "1 vs 1: Against the computer with a saved game, Resume",
     lambda t, u: vs_frame(t, u, vs_setup_note(t, u, saved="saved")), (W, H)),
    ("vs-saved-new", "VsSavedNew", "1 vs 1: after New game, the setup and what ends",
     lambda t, u: vs_frame(t, u, vs_setup_note(t, u, saved="new")), (W, H)),
    ("small-vs-pick", "SmallVsPick", "Small phone: 1 vs 1, who plays",
     lambda t, u: vs_frame(t, u, vs_pick_note(t, small=True), small=True), SMALL_PHONE),
    ("small-vs-pick-saved", "SmallVsPickSaved", "Small phone: 1 vs 1, who plays, a game saved",
     lambda t, u: vs_frame(t, u, vs_pick_note(t, small=True, saved=True), small=True), SMALL_PHONE),
    ("small-vs-setup-computer", "SmallVsSetupComputer", "Small phone: 1 vs 1, Against the computer, Start",
     lambda t, u: vs_frame(t, u, vs_setup_note(t, u, small=True), small=True), SMALL_PHONE),
    ("small-vs-saved", "SmallVsSaved", "Small phone: 1 vs 1, a saved game, Resume",
     lambda t, u: vs_frame(t, u, vs_setup_note(t, u, small=True, saved="saved"), small=True), SMALL_PHONE),
    ("small-vs-saved-new", "SmallVsSavedNew", "Small phone: 1 vs 1, after New game",
     lambda t, u: vs_frame(t, u, vs_setup_note(t, u, small=True, saved="new"), small=True), SMALL_PHONE),
    ("vs-option-button", "VsOptionButton", "1 vs 1, option 2: the link becomes a button",
     lambda t, u: vs_frame(t, u, vs_option_note(t, "button")), (W, H)),
    ("vs-option-card", "VsOptionCard", "1 vs 1, option 3: the setup on each card, with a settings icon",
     lambda t, u: vs_frame(t, u, vs_option_note(t, "card")), (W, H)),
    ("small-vs-option-card", "SmallVsOptionCard", "Small phone: 1 vs 1, option 3",
     lambda t, u: vs_frame(t, u, vs_option_note(t, "card", small=True), small=True), SMALL_PHONE),
]


# Whose turn between two players (D-40): the design chosen, on a phone and a tablet held sideways, at a change of
# turn and when Blue collects; then the options not chosen. Option 1 is the design; option 4, the banner only at
# some moments, looks like the banner as it was.
TURN_FRAMES = [  # file stem, canvas name, title, drawer, size
    ("turn-phone", "TurnPhone", "Two players: Blue's turn, Blue circled",
     lambda t, u: turn_frame(t, u), (W, H)),
    ("turn-phone-collect", "TurnPhoneCollect", "Two players: Red stopped, Blue collects, Blue circled",
     lambda t, u: turn_frame(t, u, moment="collect"), (W, H)),
    ("turn-tablet", "TurnTablet", "Tablet: Blue's turn, Blue circled in the top row",
     lambda t, u: turn_frame(t, u, tablet=True), TABLET),
    ("turn-tablet-collect", "TurnTabletCollect", "Tablet: Red stopped, Blue collects",
     lambda t, u: turn_frame(t, u, moment="collect", tablet=True), TABLET),
    ("turn-banner-phone", "TurnBannerPhone", "Two players, the banner as it was: Blue's turn over the board",
     lambda t, u: turn_frame(t, u, "banner"), (W, H)),
    ("turn-banner-tablet", "TurnBannerTablet", "Tablet, the banner as it was: across the whole board",
     lambda t, u: turn_frame(t, u, "banner", tablet=True), TABLET),
    ("turn-top-phone", "TurnTopPhone", "Option 2, not chosen: a short banner in the top row",
     lambda t, u: turn_frame(t, u, "top"), (W, H)),
    ("turn-top-tablet", "TurnTopTablet", "Option 2 on a tablet",
     lambda t, u: turn_frame(t, u, "top", tablet=True), TABLET),
    ("turn-edge-phone", "TurnEdgePhone", "Option 3, not chosen: Blue's ink along the screen's edges",
     lambda t, u: turn_frame(t, u, "edge"), (W, H)),
    ("turn-edge-tablet", "TurnEdgeTablet", "Option 3 on a tablet",
     lambda t, u: turn_frame(t, u, "edge", tablet=True), TABLET),
]


# A wide screen (D-48): option 2, the design chosen, on a tablet and a phone held sideways, in a level and between
# two people; then the app today and option 1 on the tablet. The two-player game today is `turn-tablet` (D-40).
WIDE_FRAMES = [  # file stem, canvas name, title, drawer, size
    ("wide-side-boss", "WideSideBoss", "Tablet sideways, option 2: a boss level, the parts beside the board",
     lambda t, u: wide_frame(t, u, "2-20", TABLET), TABLET),
    ("wide-side-two", "WideSideTwo", "Tablet sideways, option 2: two players, Blue's turn",
     lambda t, u: wide_two_frame(t, u, TABLET), TABLET),
    ("wide-side-collect", "WideSideCollect", "Tablet sideways, option 2: Red stopped, Blue collects",
     lambda t, u: wide_two_frame(t, u, TABLET, "collect"), TABLET),
    ("wide-phone-level", "WidePhoneLevel", "Phone sideways, option 2: a level",
     lambda t, u: wide_frame(t, u, "2-18", PHONE_WIDE), PHONE_WIDE),
    ("wide-phone-two", "WidePhoneTwo", "Phone sideways, option 2: two players, Blue's turn",
     lambda t, u: wide_two_frame(t, u, PHONE_WIDE), PHONE_WIDE),
    ("wide-today-boss", "WideTodayBoss", "Tablet sideways, the app today: a boss level",
     lambda t, u: wide_upright_frame(t, u, "2-20", column=False), TABLET),
    ("wide-column-boss", "WideColumnBoss", "Tablet sideways, option 1: a boss level at the board's width",
     lambda t, u: wide_upright_frame(t, u, "2-20", column=True), TABLET),
    ("wide-column-two", "WideColumnTwo", "Tablet sideways, option 1: two players at the board's width",
     lambda t, u: wide_column_two(t, u), TABLET),
]


# The board themes draw the game frames only, plus the threat with high-contrast pieces.
THEME_STEMS = ("game-start", "game-threat", "game-big-capture", "game-drag", "result-win", "small-game-threat", "game-reef")
THEME_FRAMES = [fr for stem in THEME_STEMS for fr in FRAMES if fr[0] == stem] + [
    ("game-threat-contrast", "GameThreatContrast", "Game: a threat, high-contrast pieces",
     lambda t, u: game_frame(t, "threat", u, contrast=True), (W, H)),
]
THEME_NAMES = {"star-chart": ("StarChart", "Star chart"), "neon-arcade": ("NeonArcade", "Neon arcade")}

# The piece styles and ring effects (docs/design/cosmetics.md): each in Notebook and in one other theme,
# light and dark. A piece style on the threat, which shows every piece and mark; a ring effect right
# after the big capture, which shows three rings. Then the Shop's two tabs for them.
COSMETICS = [  # file name, canvas name, title, piece style, ring effect, moment, the other theme
    ("hearts-and-clubs", "HeartsAndClubs", "Hearts and clubs", "cards", None, "threat", "neon-arcade"),
    ("flame-and-frost", "FlameAndFrost", "Flame and frost", "fire", None, "threat", "star-chart"),
    ("lasso", "Lasso", "Lasso", None, "lasso", "big", "star-chart"),
    ("rubber-stamp", "RubberStamp", "Rubber stamp", None, "stamp", "big", "neon-arcade"),
]
# The face when the full photo doesn't fit (D-34): one level and one boss on three phone heights, and at
# 360 x 720 the largest ordinary board and every boss. Sizes are the app's height between the system bars.
FIT_FRAMES = [  # file stem, canvas name, title, level, size
    ("fit-1-06-360x640", "Fit106At640", "1-06 at 360 x 640: the photo beside the line", "1-06", (360, 640)),
    ("fit-1-15-360x640", "Fit115At640", "Boss 1-15 at 360 x 640: the photo and the counter beside the line", "1-15", (360, 640)),
    ("fit-1-06-360x720", "Fit106At720", "1-06 at 360 x 720: a smaller photo", "1-06", (360, 720)),
    ("fit-4-06-360x720", "Fit406At720", "4-06, 14 x 14, at 360 x 720: the full photo", "4-06", (360, 720)),
    ("fit-1-15-360x720", "Fit115At720", "Boss 1-15 at 360 x 720: a smaller photo under the counter", "1-15", (360, 720)),
    ("fit-2-20-360x720", "Fit220At720", "Boss 2-20 at 360 x 720: a smaller photo under the counter", "2-20", (360, 720)),
    ("fit-3-20-360x720", "Fit320At720", "Boss 3-20 at 360 x 720: a smaller photo under the counter", "3-20", (360, 720)),
    ("fit-4-20-360x720", "Fit420At720", "Boss 4-20, the Kraken, at 360 x 720: the full photo", "4-20", (360, 720)),
    ("fit-1-06-412x800", "Fit106At800", "1-06 at 412 x 800: the full photo", "1-06", (412, 800)),
    ("fit-1-15-412x800", "Fit115At800", "Boss 1-15 at 412 x 800: a smaller photo under the counter", "1-15", (412, 800)),
]
# The computer's dots left (D-35), at 360 x 720, the height between the system bars of a common phone.
COUNT_FRAMES = [  # file stem, canvas name, title, frame
    ("count-2-18-opening", "Count218Opening", "2-18: the level opens, the computer has 20 dots", "2-18-opening"),
    ("count-2-18", "Count218", "2-18 mid-game: both sides' dots left", "2-18"),
    ("count-2-18-out", "Count218Out", "2-18: out of dots, the computer places its last 3", "2-18-out"),
    ("count-4-18-out", "Count418Out", "4-18: out of dots, the computer places its last 10", "4-18-out"),
    ("count-2-20", "Count220", "Boss 2-20 mid-game: the counter and the count", "2-20"),
    ("count-1-11", "Count111", "1-11 mid-game: equal dots, both running out", "1-11"),
]
# Star targets and the star counter (D-44), on 2-5 Fence Line: the card over the map, then 360 x 720 like D-35.
STAR_FRAMES = [  # file stem, canvas name, title, frame
    ("stars-2-05-opening", "Stars205Opening", "2-5: the level opens, the star targets under the mission", "opening"),
    ("stars-2-05-play", "Stars205Play", "2-5 in play: the star counter, one of three dots used", "play"),
    ("stars-2-05-three", "Stars205Three", "2-5 Result: three stars", "three"),
    ("stars-2-05-two", "Stars205Two", "2-5 Result: two stars", "two"),
    ("stars-2-05-one", "Stars205One", "2-5 Result: one star, the dots ran out", "one"),
]
# The level note (D-38): opened by a tap on the mission note, at 360 x 720 and at 320 x 532, the app's height on
# a 320 x 568 phone, where the opponent's line sits in the top row.
NOTE_FRAMES = [  # file stem, canvas name, title, frame, size
    ("level-note-2-05", "LevelNote205", "2-5: the level note over the board", "2-05", (360, 720)),
    ("level-note-4-18", "LevelNote418", "Reef 4-18: the level note with holes, rocks and pearls", "4-18", (360, 720)),
    ("level-note-2-20", "LevelNote220", "Boss 2-20, the Mole: the level note with its rule", "2-20", (360, 720)),
    ("small-level-note-2-05", "SmallLevelNote205", "2-5 on a small phone: the level note", "2-05", (320, 532)),
    ("small-level-note-4-18", "SmallLevelNote418", "Reef 4-18 on a small phone: the level note", "4-18", (320, 532)),
    ("small-level-note-2-20", "SmallLevelNote220", "Boss 2-20 on a small phone: the level note", "2-20", (320, 532)),
    ("level-note-tap", "LevelNoteTap", "2-5 in play: the (i) on the mission note", "tap", (360, 720)),
    ("small-level-note-tap", "SmallLevelNoteTap", "2-5 in play on a small phone: the narrowed note and its (i)", "tap", (320, 532)),
    ("level-note-opening", "LevelNoteOpening", "2-5 opens: the line on where it goes", "opening", (360, 720)),
    # D-45: the step that teaches the tap, on 1-4's first turn, and the level note it opens.
    ("level-note-step", "LevelNoteStep", "1-4, the first turn: the step and the hand on the mission note", "step", (360, 720)),
    ("level-note-step-open", "LevelNoteStepOpen", "1-4: the tap opens the level note; Resume ends the step", "step-open", (360, 720)),
    ("small-level-note-step", "SmallLevelNoteStep", "1-4 on a small phone: the step and the hand", "step", (320, 532)),
    ("small-level-note-step-open", "SmallLevelNoteStepOpen", "1-4 on a small phone: the level note the step opens", "step-open", (320, 532)),
]
# Teaching rocks and pearls (D-37): the steps on 4-1 and 4-2, the capture on a pearl, at 360 x 720 like D-45, and the
# pearl's step on a small phone. The Level card and How to play are drawn at 360 x 800, like the cards before them.
PEARL_FRAMES = [  # file stem, canvas name, title, frame, size
    ("pearls-rock-step", "PearlsRockStep", "4-1, the first turn: the step on rocks, the hand under a rock", "rock-step", (360, 720)),
    ("pearls-pearl-step", "PearlsPearlStep", "4-2, the first turn: the step on pearls, the hand under the dot on a pearl", "pearl-step", (360, 720)),
    ("pearls-capture", "PearlsCapture", "4-2: the capture on a pearl at 850 ms, +3 and why", "pearl-capture", (360, 720)),
    ("small-pearls-pearl-step", "SmallPearlsPearlStep", "4-2 on a small phone: the step on pearls", "pearl-step", (320, 532)),
]
SHOP_FRAMES = [("shop-pieces", "ShopPieces", "Shop: piece styles", "pieces"),
               ("shop-rings", "ShopRings", "Shop: ring effects", "rings")]



# ------------------------------------------------------------ a world opens ----
# D-52 (world-news.md, "The way Pinfold does it"; motion.md, "A world opens"). Unlike the map frames above, these
# draw the map as the app lays it out (MapScreen.kt): one path through every world, rows stacked from the bottom,
# each level at the app's pathX, and the app's own pictures (illustrations.md) where MapPage.kt puts them. After the
# boss of World 3 the map opens at World 4's first level: the boss just passed sits at the foot of the list, under
# World 4's banner, its start (the pier) and its levels.

APP_MAP_PAGE = os.path.join(HERE, "..", "..", "..", "app", "src", "main", "kotlin", "io", "github", "pavelya", "dots",
                            "ui", "screen", "MapPage.kt")
PLACE_PX_PER_DP = 4 * 108 / 68          # MapPage.kt: the places on the path, all at one scale
STOP_H, BOSS_H, START_H, CHEST_H = 72, 128, 64, 64
CASTLE_W, CASTLE_H = 68, 96
LIST_FOOT = H - 84                      # the foot of the first row in view: the list's bottom padding
START_BASE, START_GAP, CHEST_GAP = 22, 16, 20
TITLE_SCALE = 1.5                       # the title note's words, to the header's: 21 and 60 sp, to 14 and 40
TITLE_WIDTH = 300                       # the title note; its words get 260 dp, and a longer name takes two lines
TITLE_MIDDLE = 300                      # the note's middle: the new page's, between its banner and the header
HEADER_NAME_ROOM = 236                  # from the header's left edge (70 dp) to the Settings icon (306 dp)
# A 20-letter name, the longest the title must fit: 322 dp in the header's Caveat 40 sp (measured in Chrome), so
# the header sets it in 29 sp; on the note it takes two lines of 60 sp, 214 and 254 dp wide.
LONG_NAME, LONG_NAME_40 = "Wildflower Meadowland", 321.6


def app_map_pages():
    """Each world's map page as MapPage.kt gives it: {world: dict(boss, beaten, start, doodles={level: [(picture,
    share of the width, top in its row, width)]})}. Read from the app, so the frames follow its pages."""
    with open(APP_MAP_PAGE) as fh:
        src = fh.read()
    pictures = dict(re.findall(r"val (\w+) = Picture\(R\.drawable\.(\w+),", src))
    pages = {}
    for block in re.split(r"private val \w+ = MapPage\(", src)[1:]:
        def named(key):
            return re.search(key + r" = Picture\(R\.drawable\.(\w+),", block).group(1)
        doodles = {}
        for level, name, x, top, width in re.findall(r"Doodle\((\d+), (\w+), ([\d.]+)f, (\d+)\.dp, (\d+)\.dp\)", block):
            doodles.setdefault(int(level), []).append((pictures[name], float(x), int(top), int(width)))
        boss = named("boss")
        pages[int(re.match(r"map_world_(\d+)_", boss).group(1))] = dict(
            boss=boss, beaten=named("bossBeaten"), start=named("start"), doodles=doodles)
    return pages


def app_picture_file(t, name):
    dark = "_dark" if t["paper"] == THEMES["dark"]["paper"] else ""
    with open(os.path.join(APP_FACES, f"{name}{dark}.png"), "rb") as fh:
        return fh.read()


def app_picture(t, name, left, top, width=None):
    """One of the app's map pictures, its top left at (left, top): width dp wide, or a place at its own size."""
    data = app_picture_file(t, name)
    pw, ph = int.from_bytes(data[16:20], "big"), int.from_bytes(data[20:24], "big")
    w = width if width is not None else pw / PLACE_PX_PER_DP
    src = "data:image/png;base64," + base64.b64encode(data).decode()
    return (f'<img alt="" src="{src}" style="position: absolute; left: {f(left)}px; top: {f(top)}px; '
            f'width: {f(w)}px; height: {f(w * ph / pw)}px">')


def picture_height(t, name, width=None):
    data = app_picture_file(t, name)
    pw, ph = int.from_bytes(data[16:20], "big"), int.from_bytes(data[20:24], "big")
    return (width if width is not None else pw / PLACE_PX_PER_DP) * ph / pw


def path_x(i):
    """Where the level at index i of its world sits across the screen (MapScreen.kt pathX); -1 is the start."""
    return W * (0.57 + 0.25 * math.sin(i * 1.1 + 3.6))


def app_path(t, a, b, start_gap=0, end_gap=0, inked=1.0, open_=True):
    """The path from a to b as the app draws it: a curve leaving a straight up and reaching b straight from below,
    dotted in Graphite while what it leads to is locked, dashed in blue once open; inked < 1 draws the blue only
    that far, as an unlock inks it in."""
    (x0, y0), (x1, y1) = a, b
    bend = (y0 - y1) / 2
    pts = []
    for k in range(161):
        u = k / 160
        m = 1 - u
        pts.append((m ** 3 * x0 + 3 * m * m * u * x0 + 3 * m * u * u * x1 + u ** 3 * x1,
                    m ** 3 * y0 + 3 * m * m * u * (y0 - bend) + 3 * m * u * u * (y1 + bend) + u ** 3 * y1))
    run = [0.0]
    for p, q in zip(pts, pts[1:]):
        run.append(run[-1] + math.dist(p, q))

    def cut(lo, hi):
        out = []
        for k, p in enumerate(pts):
            if lo <= run[k] <= hi:
                out.append(p)
        return out

    lo, hi = start_gap, run[-1] - end_gap
    dotted = dict(fill="none", stroke=t["graphite"], stroke_width=2.2, stroke_dasharray="0.01 7", stroke_linecap="round")
    dashed = dict(fill="none", stroke=t["blue"], stroke_width=2.2, stroke_dasharray="7 6", stroke_linecap="round")

    def line(seg, look):
        return el("path", d="M" + " L".join(f"{f(x)} {f(y)}" for x, y in seg), **look) if len(seg) > 1 else ""
    if not open_:
        return line(cut(lo, hi), dotted)
    mid = lo + (hi - lo) * inked
    return line(cut(mid, hi), dotted) + line(cut(lo, mid), dashed)


def app_stars(t, x, top, n):
    return (f'<span aria-hidden="true" style="position: absolute; left: {f(x - 20)}px; top: {f(top)}px; display: flex">'
            + "".join(star(t, 13, i < n) for i in range(3)) + "</span>")


def app_next_label(t, x, y, write=1.0, word="next!"):
    """"next!" in red beside a level, with an arrow to it, on the side with more room (MapScreen.kt NextLabel)."""
    on_left = x > W / 2
    arrow = svg(30, 18, el("path", d="M32 12 q-14 6 -28 -2 M4 10 l7 -6 M4 10 l8 3", fill="none", stroke=t["red"],
                           stroke_width=2, stroke_linecap="round", stroke_linejoin="round"), view="0 0 34 20",
                style="transform: scaleX(-1)" if on_left else "")
    words = f'<span style="{HAND24}; line-height: normal; color: {t["red"]}">{word}</span>'
    left = x - 38 - 108 if on_left else x + 38
    clip = f"; clip-path: inset(0 {f(100 - 100 * write)}% 0 0)" if write < 1 else ""
    return (f'<span aria-hidden="true" style="position: absolute; left: {f(left)}px; top: {f(y - 16)}px; width: 108px; '
            f'display: flex; align-items: center; justify-content: {"flex-end" if on_left else "flex-start"}{clip}">'
            f'{words + arrow if on_left else arrow + words}</span>')


def app_stop(t, level, x, y, state, loops=2.0):
    """A level's stop: "done" (blue), "next" (ringed twice in red), "locked" (dashed), or "circling", the red rings
    drawn round it as an unlock opens it (loops from 0 to 2)."""
    label = f"Level {level}, " + {"done": "passed", "next": "next", "locked": "locked", "circling": "next"}[state]
    if state == "done":
        return (f'<button type="button" aria-label="{label}" style="position: absolute; left: {f(x - 22)}px; '
                f'top: {f(y - 22)}px; width: 44px; height: 44px; border: none; border-radius: 50%; background: {t["blue"]}; '
                f'color: {t["paper"]}; font-family: inherit; font-size: 16px; font-weight: 800; padding: 0">{level}</button>')
    if state == "locked":
        ring = svg(44, 44, el("circle", cx=22, cy=22, r=21, fill=t["paper"], stroke=t["graphite"], stroke_width=2,
                              stroke_dasharray="5 4"), style="position: absolute; left: 0; top: 0")
        return (f'<button type="button" aria-label="{label}" style="position: absolute; left: {f(x - 22)}px; '
                f'top: {f(y - 22)}px; width: 44px; height: 44px; border: none; background: transparent; '
                f'color: {t["graphite"]}; font-family: inherit; font-size: 16px; font-weight: 700; padding: 0">'
                f'{ring}<span style="position: relative">{level}</span></button>')
    if state == "next" or loops >= 2:
        return (f'<button type="button" aria-label="{label}" style="position: absolute; left: {f(x - 28)}px; '
                f'top: {f(y - 28)}px; width: 56px; height: 56px; box-sizing: border-box; border: 3px solid {t["red"]}; '
                f'border-radius: 50%; background: {t["card"]}; box-shadow: 0 0 0 4px {t["paper"]}, 0 0 0 6.5px {t["red"]}; '
                f'color: {t["red"]}; font-family: inherit; font-size: 20px; font-weight: 800; padding: 0">{level}</button>')
    arcs = el("circle", cx=34, cy=34, r=28, fill=t["card"])
    for k, (r, w) in enumerate(((26.5, 3), (33.25, 2.5))):
        q = min(1.0, max(0.0, loops - k))
        if q > 0:
            arcs += el("circle", cx=34, cy=34, r=r, fill="none", stroke=t["red"], stroke_width=w, stroke_linecap="round",
                       pathLength=1, stroke_dasharray=f"{f(q)} 2", transform="rotate(-90 34 34)")
    return (f'<button type="button" aria-label="{label}" style="position: absolute; left: {f(x - 34)}px; '
            f'top: {f(y - 34)}px; width: 68px; height: 68px; border: none; background: transparent; padding: 0; '
            f'color: {t["red"]}; font-family: inherit; font-size: 20px; font-weight: 800">'
            f'{svg(68, 68, arcs, style="position: absolute; left: 0; top: 0")}<span style="position: relative">{level}</span></button>')


def app_banner(t, world, name, top, locked=None, new=None):
    """Between worlds: the world's number and name, blue once open; while it is locked, in Graphite with what opens
    it, and "new!" beside the name in red when an update has just added it (new is how far it has written in). The
    name and "new!" are centred together, so "new!" stays on the screen beside a 20-letter name (225 + 8 + 37 dp of
    the banner's 280)."""
    mark = ""
    if new is not None and new > 0:
        clip = f"; clip-path: inset(0 {f(100 - 100 * new)}% 0 0)" if new < 1 else ""
        mark = (f'<span aria-hidden="true" style="{HAND24}; color: {t["red"]}; white-space: nowrap; '
                f'transform: translateY(-4px) rotate(-6deg){clip}">new!</span>')
    lines = "".join(f'<div style="font-weight: 500; font-size: 14px; line-height: 20px; color: {t["pencil"]}">{ln}</div>'
                    for ln in (locked or ()))
    aria = f' role="button" aria-label="World {world}, {name}{", new" if new else ""}, locked"' if locked else ""
    return (f'<div{aria} style="position: absolute; left: 64px; width: {W - 80}px; top: {f(top + 24)}px; display: flex; '
            f'flex-direction: column; align-items: center; text-align: center">'
            f'<div style="{LABEL}; color: {t["graphite"]}">World {world}</div>'
            f'<div style="display: flex; align-items: baseline; gap: 8px"><span style="font-family: Caveat, cursive; '
            f'font-weight: 700; font-size: 28px; line-height: 36px; white-space: nowrap; '
            f'color: {t["graphite"] if locked else t["blue"]}">{name}</span>{mark}</div>{lines}</div>')


def banner_height(locked):
    return 24 + 20 + 36 + 20 * len(locked or ()) + 24


def title_note(t, world, name, write=1.0, shrink=0.0, lines=1):
    """The world's title on a taped note over the middle of the new page: "World 4" small and the name big, each 1.5
    times the header's size. As it shrinks into the header (shrink, eased, from 0 to 1), the note and its words move
    and scale as one, by 2/3, from their place to the header's, the lines going from centred to the header's left
    edge, while the paper fades. A name longer than the note's 260 dp takes two lines."""
    height = 18 + 30 + 72 * lines + 18
    top = TITLE_MIDDLE - height / 2
    p = shrink
    lerp = lambda a, b: a + (b - a) * p
    k = 1 - p  # how centred the lines still are
    paper = (f'<div aria-hidden="true" style="position: absolute; left: calc(50% - {TITLE_WIDTH // 2}px); top: -18px; '
             f'width: {TITLE_WIDTH}px; height: {height}px; {note_style(t, 0)}; opacity: {f(1 - p)}">'
             f'{tape(t, 120, -9, 60, 3)}</div>')
    clip = f"; clip-path: inset(-8px {f(100 - 100 * write)}% -8px -8px)" if write < 1 else ""
    line = (f"position: relative; width: max-content; margin-left: calc(50% * {f(k)}); "
            f"transform: translateX(calc(-50% * {f(k)})){clip}")
    words = (f'<div style="{line}; font-weight: 700; font-size: 21px; line-height: 30px; color: {t["graphite"]}">World {world}</div>'
             f'<div style="{line}; font-family: Caveat, cursive; font-weight: 700; font-size: 60px; line-height: 72px; '
             f'color: {t["blue"]}; max-width: 260px; text-align: center; text-wrap: balance">{name}</div>')
    box = (f'<div style="position: absolute; left: {f(lerp(W / 2, 70))}px; top: {f(lerp(top + 18, 26))}px; '
           f'width: max-content; transform-origin: 0 0; transform: translateX({f(lerp(-50, 0))}%) '
           f'rotate({f(lerp(-1.5, 0))}deg) scale({f(lerp(1, 1 / TITLE_SCALE))})">{paper}{words}</div>')
    # TalkBack does not read the note (world-news.md, "What TalkBack reads"): Result, an update's announcement and
    # the header say the words.
    return f'<div aria-hidden="true" style="position: absolute; inset: 0; pointer-events: none">{box}</div>'


def ease_in_out(u):
    """Compose's FastOutSlowInEasing: the cubic Bezier (0.4, 0, 0.2, 1)."""
    lo, hi = 0.0, 1.0
    for _ in range(40):
        s = (lo + hi) / 2
        x = 3 * (1 - s) ** 2 * s * 0.4 + 3 * (1 - s) * s * s * 0.2 + s ** 3
        lo, hi = (s, hi) if x < u else (lo, s)
    s = (lo + hi) / 2
    return 3 * (1 - s) * s * s + s ** 3


# When the eased shrink is halfway: the frame "halfway" is drawn at this time into its 300 ms.
SHRINK_HALF_MS = next(ms for ms in range(301) if ease_in_out(ms / 300) >= 0.5)

# 4-1, Rocks, the Level card that comes up at the end of the opening after the boss (motion mock-up).
POSITIONS["rocks-start"] = level_position("4-01")
CARDS["rocks"] = dict(world=4, level=1, name="Rocks", mission="Capture 1 dot in 4 moves", board="rocks-start",
                      plays="plays steady", start="starts 3 dots behind", dots=4,
                      boosters=(("Hint", "hint", 1), ("Double dot", None, 1), ("Undo", "undo", 1)), holes=None,
                      points=("rocks",), stars=("Capture 1 dot in 4 moves", "In 3 moves or fewer", "In 2 moves or fewer"))


def world_map(t, uid, world=4, name="Sea", shift=0.0, boss="done", boss_stars=2, first="locked", loops=2.0,
              next_write=1.0, ink=1.0, locked=None, new=None, header="new", header_k=1.0, title=None, name_size=None,
              title_lines=1, extra=""):
    """The map as the app lays it out when it opens at world's first level (or at its locked banner): the last two
    levels of the world before, its boss at the foot of the list, then the world's banner, its start and levels 1
    to 6 with the chest after 5. The new world's rows sit shift dp to the right while its page turns in.

    boss: "next" (still circled), "open" (filling) or "done", with boss_stars once they have landed. first: the
    world's first level, "locked" (until it is circled), "circling" (loops of 2), "next" or "done"; next_write is
    how far its "next!" has written in, ink how far the path from the start to it has inked in. locked: the
    banner's lock lines, None once open; new: how far "new!" has written in beside a locked world's name.
    header: "old" (the world before, header_k its opacity), "none" (empty while the title shows), "landing"
    (the title line fading in, header_k) or "new". title: (write, shrink) of the title note, or None."""
    pages = app_map_pages()
    before = world - 1
    before_name = WORLDS[before][0]
    rows_old = [("stop", before, 19, STOP_H), ("boss", before, 20, BOSS_H)]
    rows_new = [("banner", world, 0, banner_height(locked)), ("start", world, 0, START_H)]
    for n in range(1, 7):
        rows_new.append(("stop", world, n, STOP_H))
        if n == 5:
            rows_new.append(("chest", world, 5, CHEST_H))
    # Row tops: the boss's row ends at the list's foot; the row below it, and the new world above it.
    tops = {}
    tops[("stop", before, 19)] = LIST_FOOT
    y = LIST_FOOT - BOSS_H
    tops[("boss", before, 20)] = y
    for kind, w_, n, h in rows_new:
        y -= h
        tops[(kind, w_, n)] = y
    mid = lambda kind, w_, n, h: tops[(kind, w_, n)] + h / 2
    x_of = lambda n: path_x(n - 1)

    def layers(rows, world_):
        page = pages.get(world_)
        doodles, paths, places, stops, labels = [], [], [], [], []
        for i, (kind, w_, n, h) in enumerate(rows):
            top = tops[(kind, w_, n)]
            if page and kind in ("stop", "boss", "start"):
                for pic, share, dt, width in page["doodles"].get(0 if kind == "start" else n, []):
                    doodles.append(app_picture(t, pic, W * share - width / 2, top + dt, width))
            nxt = rows[i + 1] if i + 1 < len(rows) else None
            if kind == "banner":
                stops.append(app_banner(t, w_, name, top, locked, new))
            elif kind == "start":
                x, cy = path_x(-1), top + h / 2
                ph = picture_height(t, page["start"])
                data = app_picture_file(t, page["start"])
                width = int.from_bytes(data[16:20], "big") / PLACE_PX_PER_DP
                places.append(app_picture(t, page["start"], x - width / 2, cy + START_BASE - ph))
                paths.append(app_path(t, (x, cy), (x_of(1), mid(*nxt)), start_gap=START_GAP,
                                      inked=ink, open_=locked is None))
            elif kind == "chest":
                x, cy = (x_of(5) + x_of(6)) / 2, top + h / 2
                ch = picture_height(t, "map_world_1_places_chest")
                data = app_picture_file(t, "map_world_1_places_chest")
                width = int.from_bytes(data[16:20], "big") / PLACE_PX_PER_DP
                places.append(app_picture(t, "map_world_1_places_chest", x - width / 2, cy - ch / 2))
                paths.append(app_path(t, (x, cy), (x_of(6), mid(*nxt)), start_gap=CHEST_GAP, open_=False))
            elif kind == "boss":
                x, cy = x_of(n), top + h / 2
                pic = page["beaten"] if boss == "done" else page["boss"]
                ph = picture_height(t, pic)
                data = app_picture_file(t, pic)
                width = int.from_bytes(data[16:20], "big") / PLACE_PX_PER_DP
                places.append(app_picture(t, pic, x - width / 2, cy - CASTLE_H / 2 + 76 - ph))
                places.append(f'<span style="position: absolute; left: {f(x - 50)}px; width: 100px; top: '
                              f'{f(cy - CASTLE_H / 2 + 76)}px; text-align: center; {LABEL}; color: {t["pencil"]}">Boss {n}</span>')
                if boss == "done" and boss_stars:
                    labels.append(app_stars(t, x, cy - CASTLE_H / 2 - 14, boss_stars))
                if boss == "next":
                    labels.append(app_next_label(t, x, cy))
            else:
                x, cy = x_of(n), top + h / 2
                state = "done" if w_ == before else (first if n == 1 else "locked")
                if state == "done":
                    labels.append(app_stars(t, x, cy - 22 - 16, 3 if n % 2 else 2))
                stops.append(app_stop(t, n, x, cy, state, loops))
                if state in ("next", "circling") and next_write > 0:
                    labels.append(app_next_label(t, x, cy, next_write))
                if nxt and nxt[0] == "boss":
                    paths.append(app_path(t, (x, cy), (x_of(20), tops[nxt[:3]] + BOSS_H / 2 + CASTLE_H / 2)))
                elif nxt and nxt[0] == "chest":
                    paths.append(app_path(t, (x, cy), ((x_of(5) + x_of(6)) / 2, mid(*nxt)), end_gap=CHEST_GAP, open_=False))
                elif nxt:
                    paths.append(app_path(t, (x, cy), (x_of(n + 1), mid(*nxt)), open_=False))
        return ("".join(doodles) + svg(W, H, "".join(paths), style="position: absolute; left: 0; top: 0") +
                "".join(places) + "".join(stops) + "".join(labels))

    turned = f"transform: translateX({f(shift)}px); " if shift else ""
    page_html = (f'<div style="position: absolute; inset: 0">{layers(rows_old, before)}</div>'
                 f'<div style="position: absolute; inset: 0; {turned}">{layers(rows_new, world)}</div>')
    # Squared paper behind the header, fading out at its foot, so the path scrolls away under it, as in the app.
    paper = (f'<div aria-hidden="true" style="position: absolute; left: 0; top: 0; width: {W}px; height: 124px; '
             f'background-color: {t["paper"]}; background-image: linear-gradient({t["grid"]} 1px, transparent 1px), '
             f'linear-gradient(90deg, {t["grid"]} 1px, transparent 1px); background-size: 24px 24px; '
             f'background-position: -1px -1px; -webkit-mask-image: linear-gradient(#000 85%, transparent); '
             f'mask-image: linear-gradient(#000 85%, transparent)"></div>'
             f'<div aria-hidden="true" style="position: absolute; left: 58px; top: 0; height: 124px; width: 1px; '
             f'background: {t["margin"]}"></div>')
    if header == "old":
        head = map_header(t, before, before_name, "Strategist", "24 of 60" if locked else "38 of 60",
                          opacity=(header_k, header_k))
    elif header == "none":
        head = ""
    elif header == "landing":
        head = map_header(t, world, name, "Strategist", "0 of 60", opacity=(0, header_k))
    else:
        head = map_header(t, world, name, "Strategist", "0 of 60", name_size=name_size)
    note = title_note(t, world, name, *title, lines=title_lines) if title else ""
    return root(t, page_html + paper + head + map_chrome(t, uid) + note + extra, grid=True, margin=True)


def long_name_size():
    """The header's type for the 20-letter name: as large as fits its 236 dp, never under 28 sp."""
    return max(28, math.floor(40 * HEADER_NAME_ROOM / LONG_NAME_40))


WORLD_FRAMES = [
    ("world-title", "WorldTitle", "World 4 opens: its title over the new page",
     lambda t, u: world_map(t, u, header="none", ink=0, title=(1.0, 0.0))),
    ("world-title-shrink", "WorldTitleShrink", "World 4 opens: the title halfway into the header",
     lambda t, u: world_map(t, u, header="landing", header_k=0.5, ink=0, title=(1.0, 0.5))),
    ("world-new", "WorldNew", "A world an update added, still locked: new! beside its name",
     lambda t, u: world_map(t, u, header="old", locked=("Stars needed: 75. You have 68.",), new=1.0)),
    ("world-new-long", "WorldNewLong", "A 20-letter name, still locked: new! beside it",
     lambda t, u: world_map(t, u, name=LONG_NAME, header="old", locked=("Stars needed: 75. You have 68.",), new=1.0)),
    ("world-title-long", "WorldTitleLong", "A 20-letter name: the title on two lines",
     lambda t, u: world_map(t, u, name=LONG_NAME, header="none", ink=0, title=(1.0, 0.0), title_lines=2)),
    ("world-title-long-end", "WorldTitleLongEnd", "A 20-letter name: the header in smaller type",
     lambda t, u: world_map(t, u, name=LONG_NAME, first="next", name_size=long_name_size())),
]


# ------------------------------------------------------------ the lock notes ----
# A tap on a locked level, a locked world's banner or a chest still ahead (D-53): a taped note at the bottom of the
# dimmed map, as Pause is over the board (TapedNote: card paper, turned -1 degree, tape at the top). One note for all
# three, centred: what was tapped as the map draws it, with a small padlock; where it is (the world) and what it is,
# the head in Caveat in the locked ink; what opens it; and one big button to the level that leads there.
LOCK = "M7.5 11V8a4.5 4.5 0 0 1 9 0v3 M5 11h14v10H5z M12 15v2.5"
LOCK_SIDE, LOCK_FOOT = 24, 32  # the note's margins: each side, and below it


def padlock(t, size, badge=False):
    """The lock doodle in Graphite; as a badge, on a round patch of the note's paper."""
    pic = icon(LOCK, t["graphite"], size, 1.8)
    if not badge:
        return pic
    return (f'<span aria-hidden="true" style="position: absolute; right: -10px; bottom: -6px; width: {size + 6}px; '
            f'height: {size + 6}px; border-radius: 50%; background: {t["card"]}; display: flex; align-items: center; '
            f'justify-content: center">{pic}</span>')


def lock_mark(t, kind, level=None):
    """What was tapped, drawn as on the map: a locked level's dashed stop with its number, the closed chest, or for a
    world the padlock alone."""
    if kind == "world":
        return f'<div aria-hidden="true" style="height: 44px; display: flex; align-items: center">{padlock(t, 40)}</div>'
    if kind == "chest":
        data = app_picture_file(t, "map_world_1_places_chest")
        pw, ph = int.from_bytes(data[16:20], "big"), int.from_bytes(data[20:24], "big")
        w = pw / PLACE_PX_PER_DP
        src = "data:image/png;base64," + base64.b64encode(data).decode()
        inner = f'<img alt="" src="{src}" style="display: block; width: {f(w)}px; height: {f(w * ph / pw)}px">'
    else:
        ring = svg(44, 44, el("circle", cx=22, cy=22, r=21, fill=t["card"], stroke=t["graphite"], stroke_width=2,
                              stroke_dasharray="5 4"), style="position: absolute; left: 0; top: 0")
        inner = (f'<div style="position: relative; width: 44px; height: 44px; display: flex; align-items: center; '
                 f'justify-content: center; font-size: 16px; font-weight: 700; color: {t["graphite"]}">'
                 f'{ring}<span style="position: relative">{level}</span></div>')
    return (f'<div aria-hidden="true" style="position: relative; margin-right: 6px">{inner}'
            f'{padlock(t, 18, badge=True)}</div>')


def lock_note(t, kind, label, head, lines, button, talkback, mark=None, new=False):
    """The note. label is where (the world), head what is locked, lines what opens it, button the way there; new
    writes "new!" beside a world an update added. talkback is what TalkBack reads for the note's words."""
    new_mark = (f'<span aria-hidden="true" style="{HAND24}; color: {t["red"]}; white-space: nowrap; '
                f'transform: translateY(-4px) rotate(-6deg)">new!</span>') if new else ""
    words = "".join(f'<div style="{BODY}; color: {t["pencil"]}; text-wrap: balance">{ln}</div>' for ln in lines)
    width = W - 2 * LOCK_SIDE
    return (f'<div role="dialog" aria-modal="true" aria-label="{talkback}" style="position: absolute; '
            f'left: {LOCK_SIDE}px; right: {LOCK_SIDE}px; bottom: {LOCK_FOOT}px; box-sizing: border-box; '
            f'padding: 18px 16px 16px; display: flex; flex-direction: column; align-items: center; gap: 10px; '
            f'text-align: center; font-family: Nunito, system-ui, sans-serif; {note_style(t, -1)}">'
            f'{tape(t, width / 2 - 32, -9, 64, 3, 18)}{lock_mark(t, kind, mark)}'
            f'<div><div style="{LABEL}; color: {t["graphite"]}">{label}</div>'
            f'<div style="display: flex; align-items: baseline; justify-content: center; gap: 8px">'
            f'<span style="{HEADLINE}; font-weight: 700; color: {t["graphite"]}">{head}</span>{new_mark}</div></div>'
            f'<div>{words}</div><div style="width: 100%; margin-top: 6px">{main_button(t, button, icon_d=ICONS["next"])}</div></div>')


def lock_scrim(t):
    return f'<div aria-hidden="true" style="position: absolute; inset: 0; background: {t["scrim"]}"></div>'


# The words of each note, as the frames show them, and what TalkBack reads for them (game-screens.md, "Lock notes").
LOCK_NOTES = {
    "level": dict(kind="level", mark=12, label="World 1", head="Level 12",
                  lines=("Pass levels 1-7 to 1-11 to open it.",), button="Go to level 1-7",
                  talkback="World 1, level 12, locked. Pass levels 1-7 to 1-11 to open it."),
    "chest": dict(kind="chest", label="World 1", head="Chest",
                  lines=("Pass levels 1-7 to 1-10 to open it.",), button="Go to level 1-7",
                  talkback="World 1, chest, locked. Pass levels 1-7 to 1-10 to open it."),
    "world": dict(kind="world", label="World 4", head="Sea",
                  lines=("Opens when you pass level 3-20, Comet.", "Stars needed: 75. You have 52."),
                  button="Go to level 3-20",
                  talkback="World 4, Sea, locked. Opens when you pass level 3-20, Comet. Stars needed: 75. You have 52."),
    "world-new": dict(kind="world", label="World 4", head="Sea", new=True,
                      lines=("Stars needed: 75. You have 68.", "Level 1-4 has stars left to win."),
                      button="Go to level 1-4",
                      talkback="World 4, Sea, new, locked. Stars needed: 75. You have 68. Level 1-4 has stars left to win."),
}


def lock_frame(t, uid, key):
    """The map dimmed under a lock note: World 1's map for a level and the chest, with 1-7 next; for a world, the map
    as the app lays it out at World 4's locked banner, after World 3's boss (still next, or passed)."""
    n = LOCK_NOTES[key]
    note = lock_scrim(t) + lock_note(t, n["kind"], n["label"], n["head"], n["lines"], n["button"], n["talkback"],
                                     mark=n.get("mark"), new=n.get("new", False))
    if key == "world":
        return world_map(t, uid, header="old", boss="next", locked=n["lines"], extra=note)
    if key == "world-new":
        return world_map(t, uid, header="old", locked=n["lines"][:1], new=1.0, extra=note)
    return map_frame(t, uid, note)


LOCK_FRAMES = [  # file stem, canvas name, title, key
    ("lock-level", "LockLevel", "A locked level: its note over the dimmed map", "level"),
    ("lock-chest", "LockChest", "A chest still ahead: its note over the dimmed map", "chest"),
    ("lock-world", "LockWorld", "A locked world: the boss and the stars it waits for", "world"),
    ("lock-world-new", "LockWorldNew", "A locked world an update added: new!, and the stars it waits for", "world-new"),
]


# ------------------------------------------------------------ the first start ----
# The title page a new player sees once, between the loading screen and Level 1 (D-54, first-start.md): the
# capture that Level 1 is about to ask for, played by the game itself on a page of the notebook, the name, and
# one line that says the goal. The dots land in the places Level 1 has them, the closing one last.

TITLE_SP = 52                       # the squares of the title page: Level 1's board has 51 dp
TITLE_LINES = ("Ring their dots", "before they ring yours.")
TITLE_RED = [(0, -1), (-1, 0), (1, 0), (0, 1)]  # from the blue dot, in the order they land; the last closes the ring
TITLE_RING = [(0, 1), (-1, 0), (0, -1), (1, 0)]  # drawn from the closing dot
LOADING_TILE = 148
LOADING_NAME, TITLE_NAME = 48, 76   # the name's size, sp: on the loading screen, and on the title page


def title_place(w, h):
    """Where the title page puts things: the picture's middle, the name's middle, the first line's top, the squares.
    On a short screen the squares shrink. The name keeps the loading screen's place, its middle 116 dp under the
    window's; on a low screen (a phone held sideways) the picture goes left and the words right of it."""
    sp = TITLE_SP if h >= 640 else 40
    name_y = h / 2 + LOADING_TILE / 2 + 14 + 28
    if h < 480:
        return dict(sp=sp, x=w / 2 - 150, y=h / 2, name_x=w / 2 + 130, name_y=h / 2 - 42, lines=h / 2 + 12)
    return dict(sp=sp, x=w / 2, y=name_y - 48 - 2.5 * sp, name_x=w / 2, name_y=name_y, lines=name_y + 58)


def loading_tile(t, w, h, ring=1.0, opacity=1.0):
    """The loading screen's icon (LoadingScreen.kt, res/drawable/loading_icon.xml), its red ring drawn so far."""
    red, blue = "#C0392B", "#1F4E9C"
    grid = "M41 33V75 M33 41H75 M54 33V75 M33 54H75 M67 33V75 M33 67H75"
    dots = [(54, 41), (67, 54), (54, 67)]
    last = min(1.0, max(0.0, (ring - 0.75) / 0.25))
    body = (el("rect", x=18, y=18, width=72, height=72, rx=13, fill=blue) +
            el("path", d="M33 30H67L78 41V75A3 3 0 0 1 75 78H33A3 3 0 0 1 30 75V33A3 3 0 0 1 33 30Z", fill="#FBF8F1") +
            el("path", d=grid, stroke="#BCCBEA", stroke_width=1.25, stroke_linecap="round") +
            el("path", d="M67 30V39.5A1.5 1.5 0 0 0 68.5 41H78Z", fill="#DCE4F4", stroke=blue, stroke_width=1.5,
               stroke_linejoin="round") +
            el("path", d="M54 41L67 54L54 67L41 54Z", fill="none", stroke="#ECBEB7", stroke_width=2.75, stroke_dasharray="2 3") +
            (el("path", d="M54 41L67 54L54 67L41 54Z", fill="none", stroke=red, stroke_width=2.75, stroke_linecap="round",
                stroke_linejoin="round", pathLength=1, stroke_dasharray=f"{f(ring)} 2") if ring > 0 else "") +
            "".join(el("circle", cx=x, cy=y, r=4.25, fill=red) for x, y in dots) +
            (el("circle", cx=41, cy=54, r=f(4.25 * last), fill=red) if last > 0 else "") +
            el("circle", cx=54, cy=54, r=3.75, fill=blue))
    return svg(LOADING_TILE, LOADING_TILE, body, view="18 18 72 72",
               style=f"position: absolute; left: {f(w / 2 - 74)}px; top: {f(h / 2 - 74)}px; opacity: {f(opacity)}")


def pinfold_name(t, w, y, size=LOADING_NAME, write=1.0, opacity=1.0, shift=0.0):
    clip = f"; clip-path: inset(-12px {f(100 - 100 * write)}% -12px -12px)" if write < 1 else ""
    return (f'<div style="position: absolute; left: {f(shift)}px; width: {w}px; top: {f(y)}px; display: flex; justify-content: center; '
            f'opacity: {f(opacity)}"><span style="font-family: Caveat, cursive; font-weight: 700; font-size: {f(size)}px; '
            f'line-height: 0; padding: 0 8px; white-space: nowrap; color: {t["pencil"]}"><span style="display: inline-block; '
            f'line-height: 1.2; transform: translateY(0){clip}">Pinfold</span></span></div>')


def loading_words(t, w, h, tip, opacity=1.0):
    return (f'<div style="position: absolute; left: 32px; right: 32px; bottom: 56px; text-align: center; {BODY}; '
            f'color: {t["graphite"]}; opacity: {f(opacity)}">{tip}</div>') if tip else ""


def loading_frame(t, uid, w=W, h=H, ring=1.0, words=1.0, tip=None, write=1.0):
    name_y = h / 2 + LOADING_TILE / 2 + 14 + 28
    return root(t, loading_tile(t, w, h, ring) + pinfold_name(t, w, name_y - 28.8, write=write, opacity=words) +
                loading_words(t, w, h, tip, words), w=w, h=h)


def title_picture(t, uid, sp, ink=1.0, dots=(1, 1, 1, 1, 1), ring=1.0, fill=1.0, cut=1.0):
    """The title page's capture: ink is how far the squares have been drawn; dots how far the blue dot and then the
    four red ones have grown; ring, fill and cut the capture's steps (motion.md, Capture)."""
    half = 3 * sp
    c = lambda p: (half + p[0] * sp, half + p[1] * sp)  # noqa: E731
    dot, w = theme_dot(sp), theme_ring(sp) / 2
    pts = [c(p) for p in TITLE_RING]
    segs, outline = bowed_segments(pts, seed="title")
    reach = 2.5 * sp * ink
    defs = (f'<pattern id="h{uid}" width="5" height="5" patternUnits="userSpaceOnUse" patternTransform="rotate(-45)">' +
            el("rect", width=5, height=5, fill=t["red_wash"]) +
            el("line", x1=0, y1=2.5, x2=5, y2=2.5, stroke=t["red_pale"], stroke_width=1) + "</pattern>" +
            f'<clipPath id="k{uid}">' + el("circle", cx=f(pts[0][0]), cy=f(pts[0][1]), r=f(2.1 * sp * fill)) + "</clipPath>")
    body = [f"<defs>{defs}</defs>"]
    if fill > 0:
        body.append(el("path", d=outline, fill=f"url(#h{uid})", clip_path=f"url(#k{uid})"))
    if ink > 0:
        for i in range(-2, 3):
            at = half + i * sp
            for a, b in (((at, half - reach), (at, half + reach)), ((half - reach, at), (half + reach, at))):
                body.append(el("line", x1=f(a[0]), y1=f(a[1]), x2=f(b[0]), y2=f(b[1]), stroke=t["grid"], stroke_width=1.25,
                               stroke_linecap="round"))
    for j, (d, width) in enumerate(segs):
        part = min(1.0, max(0.0, ring * 4 - j))
        if part > 0:
            body.append(el("path", d=d, fill="none", stroke=t["red"], stroke_width=f(width * w), stroke_linecap="round",
                           pathLength=1 if part < 1 else None, stroke_dasharray=f"{f(part)} 2" if part < 1 else None))
    r = dot * 7 / 12 * dots[0]
    if r > 0.1:
        body.append(el("path", d=f"M{half} {f(half - r)}L{f(half + r)} {half}L{half} {f(half + r)}L{f(half - r)} {half}Z",
                       fill=t["blue"]))
    if cut > 0:
        s = dot * 0.75 / math.sqrt(2)
        body.append(el("path", d=f"M{f(half - s)} {f(half + s)}L{f(half - s + 2 * s * cut)} {f(half + s - 2 * s * cut)}",
                       stroke=t["red_wash"], stroke_width=f(dot / 6), fill="none"))
    for p, k in zip(TITLE_RED, dots[1:]):
        if k > 0.01:
            body.append(el("circle", cx=f(c(p)[0]), cy=f(c(p)[1]), r=f(dot / 2 * k), fill=t["red"]))
    return svg(6 * sp, 6 * sp, "".join(body))


def title_page(t, uid, w=W, h=H, leave=1.0, line=1.0, opacity=1.0, tip=None, **picture):
    """The title page at one moment. leave: how far the loading screen has given way (its icon and tip gone, its name
    grown to the title's); line: how far the line under the name has written in."""
    at = title_place(w, h)
    size = LOADING_NAME + ((TITLE_NAME if h >= 640 else 64) - LOADING_NAME) * leave
    parts = [f'<div style="position: absolute; left: {f(at["x"] - 3 * at["sp"])}px; top: {f(at["y"] - 3 * at["sp"])}px">'
             f'{title_picture(t, uid, at["sp"], **picture)}</div>']
    if leave < 1:  # the icon goes over the squares, so they show only as it fades
        parts += [loading_tile(t, w, h, 1.0, 1 - leave), loading_words(t, w, h, tip, 1 - leave)]
    start = h / 2 + LOADING_TILE / 2 + 14 + 28  # the name's middle on the loading screen
    parts.append(pinfold_name(t, w, start + (at["name_y"] - start) * leave - 0.6 * size, size,
                              shift=(at["name_x"] - w / 2) * leave))
    if line > 0:
        whole = sum(map(len, TITLE_LINES))
        done = 0
        for i, words in enumerate(TITLE_LINES):
            k = min(1.0, max(0.0, (line * whole - done) / len(words)))
            done += len(words)
            if k > 0:
                clip = f"; clip-path: inset(-8px {f(100 - 100 * k)}% -8px -8px)" if k < 1 else ""
                parts.append(f'<div style="position: absolute; left: {f(at["name_x"] - w / 2)}px; width: {w}px; top: {f(at["lines"] + 34 * i)}px; display: flex; '
                             f'justify-content: center"><span style="{HEADLINE}; line-height: 34px; color: {t["graphite"]}; '
                             f'white-space: nowrap{clip}">{words}</span></div>')
    inner = "".join(parts)
    if opacity < 1:
        inner = f'<div style="opacity: {f(opacity)}">{inner}</div>'
    return root(t, inner, w=w, h=h)


def level_one_frame(t, uid, w=W, h=H):
    """Level 1's first guided step, as the app shows it today (its reference screenshot tutorial_placing)."""
    sp, n = 51, 7
    left, top = (w - n * sp) / 2, 375
    c = lambda p: (left + sp / 2 + p[0] * sp, top + sp / 2 + p[1] * sp)  # noqa: E731
    pos = level_position("1-01")
    marks = "".join(el("circle", cx=f(c(p)[0]), cy=f(c(p)[1]), r=r, fill="none", stroke=ink, stroke_width=width)
                    for p, r, ink, width in (((3, 3), 21.5, t["hi"], 2), ((3, 4), 23.5, t["red"], 2.5), ((3, 4), 8.5, t["red"], 1.5)))
    step = (f'<div style="position: absolute; left: 14px; right: 14px; top: 270px; height: 100px; box-sizing: border-box; '
            f'padding: 12px 8px 8px 14px; display: flex; align-items: center; {note_style(t, -1)}"><div style="flex: 1">'
            f'<div style="font-weight: 800; font-size: 11px; line-height: 14px; letter-spacing: 0.06em; color: {t["graphite"]}">'
            f'STEP 1 OF 3 · PLACING</div><div style="{HAND24}; color: {t["pencil"]}">Drag to the circled point.</div>'
            f'<div style="{SMALL}; color: {t["graphite"]}">Rather tap twice than drag? Choose it in Settings.</div></div>'
            f'<span style="{LABEL}; padding: 0 10px; color: {t["graphite"]}; text-decoration: underline">Skip</span></div>')
    photo = (f'<div style="position: absolute; left: 64px; top: 95px; width: 124px; height: 124px; box-sizing: border-box; '
             f'padding: 8px; {note_style(t, -3)}">{tape(t, 36, -9, 52, 4)}{face_picture(t, "opponent_moods_happy", 108)}</div>')
    k = dict(opp=0, opp_left=3, to_move="red")
    hx, hy = c((3, 4))
    parts = [touches_at(t, 1, w, 87, floor=225), f'<div style="position: absolute; left: 4px; top: 28px">{icon_button(t, "pause", "Pause", isize=30)}</div>',
             f'<div style="position: absolute; left: 0; right: 0; top: 42px; text-align: center; {LABEL}; color: {t["graphite"]}">Level 1</div>',
             photo, bubble(t, "Good luck!", 198, 127), opponent_line(t, k, 16, 227), step,
             f'<div style="position: absolute; left: {f(left)}px; top: {top}px">'
             f'{theme_board_svg(dict(t, style="notebook"), pos, uid, size=n * sp, sp=sp)}</div>',
             svg(w, h, marks, style="position: absolute; left: 0; top: 0"),
             pointing_hand(t, style=f"position: absolute; left: {f(hx - 5)}px; top: {f(hy + 5)}px"),
             f'<div style="position: absolute; left: 16px; right: 16px; top: 732px; height: 56px; display: flex; align-items: center; '
             f'justify-content: space-between">{side_row(t, "red", "You", 0, True, "flex-start")}{dots_left(t, "red", 3)}</div>']
    return root(t, "".join(parts), w=w, h=h)


FIRST_FRAMES = [  # file stem, canvas name, title, drawer, size
    ("first-closing", "FirstClosing", "The first start: the title page, the last dot about to close the ring",
     lambda t, u: title_page(t, u, line=0, dots=(1, 1, 1, 1, 0), ring=0, fill=0, cut=0), (W, H)),
    ("first-title", "FirstTitle", "The first start: the title page, finished", lambda t, u: title_page(t, u), (W, H)),
    ("first-level-1", "FirstLevel1", "The first start: Level 1, the move the title page showed", lambda t, u: level_one_frame(t, u), (W, H)),
    ("small-first-title", "SmallFirstTitle", "The first start on a small phone", lambda t, u: title_page(t, u, *SMALL_PHONE), SMALL_PHONE),
    ("wide-first-title", "WideFirstTitle", "The first start on a phone held sideways", lambda t, u: title_page(t, u, *PHONE_WIDE), PHONE_WIDE),
]


def jobs(only=None):
    """Every frame to draw: (file stem, canvas file name, title, drawer, size, theme colours, uid)."""
    out = []
    if only in (None, "notebook"):
        for stem, name, title, draw, size in FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"),
                            f"{title}, {version}", draw, size, t, f"{name}{version[0]}"))
    for theme, versions in BOARD_THEMES.items():
        if only not in (None, theme):
            continue
        camel, label = THEME_NAMES[theme]
        for stem, name, title, draw, size in THEME_FRAMES:
            for version, t in versions.items():
                out.append((f"{stem}-{theme}-{version}", name + camel + ("" if version == "light" else "Dark"),
                            f"{title}, {label}, {version}", draw, size, t, f"{name}{camel[0]}{version[0]}"))
    if only in (None, "cosmetics"):
        for stem, name, title, pieces, rings, moment, other in COSMETICS:
            for theme in ("notebook", other):
                camel, label = THEME_NAMES.get(theme, ("Notebook", "Notebook"))
                for version in ("light", "dark"):
                    base = dict(THEMES[version], style="notebook") if theme == "notebook" else BOARD_THEMES[theme][version]
                    t = dict(base, pieces=pieces, rings=rings)
                    out.append((f"cosmetic-{stem}-{theme}-{version}", name + camel + ("" if version == "light" else "Dark"),
                                f"{title}, {label}, {version}", lambda t, u, m=moment: game_frame(t, m, u), (W, H), t,
                                f"{name}{camel[0]}{version[0]}"))
        for stem, name, title, tab in SHOP_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            lambda t, u, tab=tab: shop_frame(t, u, tab), (W, H), t, f"{name}{version[0]}"))
    if only in (None, "fit"):
        for stem, name, title, level, size in FIT_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            lambda t, u, lv=level, sz=size: fit_frame(t, lv, u, *sz), size, t, f"{name}{version[0]}"))
    if only in (None, "count"):
        for stem, name, title, key in COUNT_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            lambda t, u, key=key: count_frame(t, key, u), (360, 720), t, f"{name}{version[0]}"))
    if only in (None, "stars"):
        for version, t in THEMES.items():
            out.append((f"stars-2-05-card-{version}", "Stars205Card" + ("" if version == "light" else "Dark"),
                         f"2-5 Level card: the targets name the dots to use, {version}",
                         lambda t, u: level_card_frame(t, u, "fence-line"), (W, H), t, f"Stars205Card{version[0]}"))
        for stem, name, title, key in STAR_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            lambda t, u, key=key: star_frame(t, key, u), (360, 720), t, f"{name}{version[0]}"))
    if only in (None, "pearls"):
        for stem, name, title, key, size in PEARL_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            lambda t, u, key=key, sz=size: pearl_frame(t, key, u, *sz), size, t, f"{name}{version[0]}"))
        for version, t in THEMES.items():
            out.append((f"pearls-card-{version}", "PearlsCard" + ("" if version == "light" else "Dark"),
                         f"4-2 Level card: what rocks and pearls do, {version}",
                         lambda t, u: level_card_frame(t, u, "oyster"), (W, H), t, f"PearlsCard{version[0]}"))
            out.append((f"pearls-rules-{version}", "PearlsRules" + ("" if version == "light" else "Dark"),
                         f"How to play, scrolled to its end: rocks and pearls, {version}",
                         lambda t, u: rules_frame(t, u), (W, H), t, f"PearlsRules{version[0]}"))
    if only in (None, "holes"):
        for version, t in THEMES.items():
            out.append((f"holes-rules-{version}", "HolesRules" + ("" if version == "light" else "Dark"),
                         f"How to play, scrolled to its end: holes, {version}",
                         lambda t, u: rules_frame(t, u, ("end", "rocks-and-pearls", "holes")), (W, H), t,
                         f"HolesRules{version[0]}"))
    if only in (None, "play"):
        for stem, name, title, draw, size in PLAY_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            draw, size, t, f"{name}{version[0]}"))
    if only in (None, "update"):
        for stem, name, title, draw, size in UPDATE_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            draw, size, t, f"{name}{version[0]}"))
    if only in (None, "vs"):
        for stem, name, title, draw, size in VS_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            draw, size, t, f"{name}{version[0]}"))
    if only in (None, "turn"):
        for stem, name, title, draw, size in TURN_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            draw, size, t, f"{name}{version[0]}"))
        for theme, versions in BOARD_THEMES.items():
            camel, label = THEME_NAMES[theme]
            for version, t in versions.items():
                out.append((f"turn-phone-{theme}-{version}", "TurnPhone" + camel + ("" if version == "light" else "Dark"),
                            f"Two players: Blue's turn, Blue circled, {label}, {version}", lambda t, u: turn_frame(t, u),
                            (W, H), t, f"TurnPhone{camel[0]}{version[0]}"))
    if only in (None, "wide"):
        for stem, name, title, draw, size in WIDE_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            draw, size, t, f"{name}{version[0]}"))
    if only in (None, "sharp"):
        for stem, name, title, which in SHARP_FRAMES:
            for version in ("light", "dark"):
                rows = sharp_rows(version, which)
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            lambda t, u, v=version, w=which, ti=title: sharp_frame(v, ti, sharp_rows(v, w)),
                            (SHARP_W, 84 + len(rows) * SHARP_ROW), THEMES[version], f"{name}{version[0]}"))
    if only in (None, "level-note"):
        for stem, name, title, key, size in NOTE_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            lambda t, u, key=key, sz=size: level_note_frame(t, key, u, *sz), size, t, f"{name}{version[0]}"))
    if only in (None, "licences"):
        for stem, name, title, moment in NOTICE_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            lambda t, u, m=moment: notices_frame(t, u, m), (W, H), t, f"{name}{version[0]}"))
    if only in (None, "world"):
        for stem, name, title, draw in WORLD_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            draw, (W, H), t, f"{name}{version[0]}"))
    if only in (None, "lock"):
        for stem, name, title, key in LOCK_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            lambda t, u, key=key: lock_frame(t, u, key), (W, H), t, f"{name}{version[0]}"))
    if only in (None, "first"):
        for stem, name, title, draw, size in FIRST_FRAMES:
            for version, t in THEMES.items():
                out.append((f"{stem}-{version}", name + ("" if version == "light" else "Dark"), f"{title}, {version}",
                            draw, size, t, f"{name}{version[0]}"))
    return out


def page(body, title):
    return (f'<!doctype html><html lang="en"><head><meta charset="utf-8"><title>{title}</title>'
            f'<link rel="stylesheet" href="{FONTS.replace("&", "&amp;")}">'
            f'<style>body{{margin:0}} button{{cursor:pointer}}</style></head><body>{body}</body></html>\n')


def dc_page(body, title, size=(W, H)):
    props = '{"$preview":{"width":%d,"height":%d}}' % size
    return (f'<!doctype html>\n<html lang="en">\n<head>\n<meta charset="utf-8">\n<title>{title}</title>\n'
            f'<script src="./support.js"></script>\n</head>\n<body>\n<x-dc>\n<helmet>\n'
            f'<link rel="stylesheet" href="{FONTS.replace("&", "&amp;")}">\n<style>\nbody{{margin:0}}\n</style>\n'
            f'</helmet>\n{body}\n</x-dc>\n<script type="text/x-dc" data-dc-script data-props=\'{props}\'>\n'
            f'class Component extends DCLogic {{\nrenderVals() {{\nreturn {{}};\n}}\n}}\n</script>\n</body>\n</html>\n')


def main():
    canvas = None
    if "--canvas" in sys.argv:
        canvas = os.path.join(sys.argv[sys.argv.index("--canvas") + 1], "project")
        os.makedirs(canvas, exist_ok=True)
    only = sys.argv[sys.argv.index("--only") + 1] if "--only" in sys.argv else None
    with tempfile.TemporaryDirectory() as tmp:
        for stem, dc_name, full, draw, size, t, uid in jobs(only):
            body = draw(t, uid)
            if canvas:
                with open(os.path.join(canvas, dc_name + ".dc.html"), "w") as fh:
                    fh.write(dc_page(body, full, size))
            src = os.path.join(tmp, f"{stem}.html")
            with open(src, "w") as fh:
                fh.write(page(body, full))
            out = os.path.join(HERE, f"{stem}.png")
            subprocess.run([CHROME, "--headless=new", "--disable-gpu", "--hide-scrollbars",
                            f"--force-device-scale-factor={2 if size == TABLET else SCALE}", f"--window-size={size[0]},{size[1]}",
                            "--virtual-time-budget=15000", f"--screenshot={out}", "file://" + src],
                           check=True, capture_output=True)
            print(out)


if __name__ == "__main__":
    main()
