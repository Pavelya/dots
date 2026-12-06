"""Edits the store video from the frames StoreVideoTest records (docs/store/README.md, "The video").

Run from the repository root, after the recorder:

    PINFOLD_VIDEO=1 ./gradlew :app:testDebugUnitTest --tests '*.StoreVideoTest' --rerun
    python3 -m venv /tmp/pinfold-venv && /tmp/pinfold-venv/bin/pip install pillow
    /tmp/pinfold-venv/bin/python docs/store/video/make.py

It needs ffmpeg (with libx264) and rsvg-convert (librsvg) on the path. It reads each shot's frames
from app/build/store-video/<shot>/ and writes app/build/store-video/pinfold-store-video.mp4
(--frames and --out choose other places):
1920 x 1080, 30 frames a second, H.264 with AAC sound.

Each recorded frame becomes one frame of the video. The recorder takes a frame every 32 ms of the
game's time, so the game plays 4% slower than on a phone, and no frame is dropped or repeated.
Over the game, a caption in Caveat on the blue squared band of the screenshots. Shots join with
0.4 s fades; a caption that changes within a shot fades in over the old one. The game's map music
plays under it all, 10 dB down, faded in and out, and the video ends on the logo card.
"""

import argparse
import json
import os
import subprocess
import sys

from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))
FONT = os.path.join(ROOT, "app", "src", "main", "res", "font", "caveat_bold.ttf")
LOGO = os.path.join(ROOT, "docs", "design", "brand", "pinfold-logo.svg")
MUSIC = os.path.join(ROOT, "app", "src", "main", "assets", "audio", "music_map.ogg")

# Notebook theme colours (docs/design/theme-notebook.md), as docs/store/draw.py uses them.
BLUE_INK = (0x1F, 0x4E, 0x9C)
GRID_ON_BLUE = (0x2B, 0x5C, 0xAC)
PAPER = (0xFB, 0xF8, 0xF1)
GRID_ON_PAPER = (0xDC, 0xE6, 0xF2)

W, H, BAND = 1920, 1080, 180  # the band is 16.7% of the height, as on the screenshots
GAME_W, GAME_H = W, H - BAND
FPS = 30
FADE = 0.4  # seconds, between shots and between two captions of one shot
CARD = 2.0  # seconds of the end card, its fade in included
MUSIC_DB = -10

# The shots in the order of the video (the shot list), each with its captions. A caption starts at
# the shot's start (None), or FADE seconds before a cue the recorder wrote in the shot's shot.json.
SHOTS = [
    ("1-opening", [(None, "Trap their dots in your ring")]),
    ("2-kraken-bomb", [(None, "Bosses that bend the rules"), ("move 16", "Bomb removes the computer’s dots in a +")]),
    ("3-hint", [(None, "Hint shows your best move")]),
    ("4-looks-star-chart", [(None, "Paper, stars or neon, light or dark")]),
    ("5-looks-neon-arcade", [(None, "Paper, stars or neon, light or dark")]),
    ("6-double-dot", [(None, "Double dot places two dots this turn")]),
    ("7-wall", [(None, "Wall blocks one empty point")]),
    ("8-undo", [(None, "Undo takes back your last dot")]),
    ("9-won", [(None, "75 levels in four worlds")]),
]


def squares(w, h, colour, line, step=60):
    im = Image.new("RGB", (w, h), colour)
    d = ImageDraw.Draw(im)
    for x in range((w % step) // 2, w, step):
        d.line([(x, 0), (x, h)], fill=line, width=2)
    for y in range((h % step) // 2, h, step):
        d.line([(0, y), (w, y)], fill=line, width=2)
    return im


def band(text, path):
    """A caption band: the text in Caveat, paper white, on blue squares."""
    im = squares(W, BAND, BLUE_INK, GRID_ON_BLUE)
    d = ImageDraw.Draw(im)
    size = 104
    font = ImageFont.truetype(FONT, size)
    while d.textlength(text, font=font) > W - 120:
        size -= 4
        font = ImageFont.truetype(FONT, size)
    l, t, r, b = d.textbbox((0, 0), text, font=font)
    d.text(((W - (r - l)) // 2 - l, (BAND - (b - t)) // 2 - t - 6), text, font=font, fill=PAPER)
    im.save(path)


def card(path, work):
    """The end card: the Pinfold logo on squared paper."""
    logo_png = os.path.join(work, "logo.png")
    subprocess.run(["rsvg-convert", "-w", "1100", LOGO, "-o", logo_png], check=True)
    im = squares(W, H, PAPER, GRID_ON_PAPER)
    logo = Image.open(logo_png).convert("RGBA")
    im.paste(logo, ((W - logo.width) // 2, (H - logo.height) // 2), logo)
    im.save(path)


def shot_info(frames, name):
    folder = os.path.join(frames, name)
    path = os.path.join(folder, "shot.json")
    if not os.path.exists(path):
        sys.exit(f"missing {path}: record the shots first (see this script's comment)")
    with open(path) as f:
        info = json.load(f)
    with Image.open(os.path.join(folder, "f0000.png")) as first:
        if first.size != (GAME_W, GAME_H):
            sys.exit(f"{name}: frames are {first.size[0]} x {first.size[1]}, not {GAME_W} x {GAME_H}")
    return folder, info


def main():
    parser = argparse.ArgumentParser(description="Edits the store video from the recorded frames.")
    parser.add_argument("--frames", default=os.path.join(ROOT, "app", "build", "store-video"),
                        help="the folder that holds a folder of frames for each shot")
    parser.add_argument("--out", help="the video to write; by default pinfold-store-video.mp4 in --frames")
    args = parser.parse_args()
    out = args.out or os.path.join(args.frames, "pinfold-store-video.mp4")
    work = os.path.join(args.frames, "edit")
    os.makedirs(work, exist_ok=True)
    inputs, graph, lengths = [], [], []
    blank = os.path.join(work, "band.png")
    band("", blank)

    def add(*args):
        inputs.extend(args)
        return len([a for a in inputs if a == "-i"]) - 1

    for i, (name, captions) in enumerate(SHOTS):
        folder, info = shot_info(args.frames, name)
        length = info["frames"] / FPS
        lengths.append(length)
        video = add("-framerate", str(FPS), "-i", os.path.join(folder, "f%04d.png"))
        graph.append(f"[{video}:v]pad={W}:{H}:0:{BAND},setsar=1,format=rgba[s{i}c0]")
        layer = 0
        for k, (cue, text) in enumerate(captions):
            path = os.path.join(work, f"band-{i}-{k}.png")
            band(text, path)
            if cue is None:
                bands = [(path, None)]
            else:
                # The old caption fades out to the bare band, then the new one fades in, ending at the cue.
                if cue not in info["cues"]:
                    sys.exit(f"{name}: no cue '{cue}' in shot.json")
                at = max(0.0, info["cues"][cue] / FPS - FADE)
                bands = [(blank, at), (path, at + FADE / 2)]
            for picture_path, start in bands:
                picture = add("-loop", "1", "-framerate", str(FPS), "-t", f"{length:.3f}", "-i", picture_path)
                fade = "" if start is None else f",fade=t=in:st={start:.3f}:d={FADE / 2}:alpha=1"
                graph.append(f"[{picture}:v]format=rgba{fade}[b{i}c{layer}]")
                graph.append(f"[s{i}c{layer}][b{i}c{layer}]overlay=0:0[s{i}c{layer + 1}]")
                layer += 1
        graph.append(f"[s{i}c{layer}]format=yuv420p[s{i}]")

    card_png = os.path.join(work, "card.png")
    card(card_png, work)
    end = add("-loop", "1", "-framerate", str(FPS), "-t", f"{CARD:.3f}", "-i", card_png)
    graph.append(f"[{end}:v]setsar=1,format=yuv420p[s{len(SHOTS)}]")
    lengths.append(CARD)

    # Each shot fades into the next over FADE seconds, so the shots overlap by that much.
    last, at = "s0", lengths[0]
    for i in range(1, len(lengths)):
        at -= FADE
        graph.append(f"[{last}][s{i}]xfade=transition=fade:duration={FADE}:offset={at:.3f}[x{i}]")
        last, at = f"x{i}", at + lengths[i]
    total = at

    music = add("-stream_loop", "-1", "-i", MUSIC)
    graph.append(
        f"[{music}:a]atrim=0:{total:.3f},asetpts=PTS-STARTPTS,volume={MUSIC_DB}dB,"
        f"afade=t=in:d=0.5,afade=t=out:st={total - 1.5:.3f}:d=1.5[a]"
    )

    cmd = [
        "ffmpeg", "-loglevel", "error", "-y", *inputs,
        "-filter_complex", ";".join(graph), "-map", f"[{last}]", "-map", "[a]",
        "-r", str(FPS), "-c:v", "libx264", "-preset", "slow", "-crf", "18", "-pix_fmt", "yuv420p",
        "-c:a", "aac", "-b:a", "160k", "-movflags", "+faststart", "-t", f"{total:.3f}", out,
    ]
    subprocess.run(cmd, check=True)
    print(f"wrote {out}: {total:.2f} s")
    for name, length in zip([s[0] for s in SHOTS] + ["end card"], lengths):
        print(f"  {name}: {length:.2f} s")


if __name__ == "__main__":
    main()
