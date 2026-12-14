#!/usr/bin/env python3
"""Builds a game's tracker page ("the line") from GitHub.

    python3 docs/line/build.py pinfold            # the line file on GitHub's main
    python3 docs/line/build.py pinfold --local    # the line file in this checkout

It reads the game's line file (docs/line/<slug>.md: the sections, steps and order of the rows),
then every issue of the repositories the file names: titles, open or closed, labels, "Depends on"
and "Place in the line" lines, and the open pull requests that close them. It writes
build/line/<slug>/line.json (the rows) and build/line/<slug>/index.html (the page, from
docs/line/page.html), and prints what a session should look at. Publishing the two files to the
game's artifact is the session's step: docs/line/README.md.

Standard library only. Reads GitHub's REST API with GH_TOKEN, GITHUB_TOKEN or `gh auth token`
when there is one, and without a token otherwise (public repositories, 60 requests an hour).
"""

import datetime
import json
import os
import re
import subprocess
import sys
import urllib.error
import urllib.parse
import urllib.request

REPO = "Pavelya/dots"  # the repository that holds the line files
HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))

ID = r"(?:[A-Z]{2}-)?[A-Z]-\d{2,}"
TITLE_ID = re.compile(r"^(" + ID + r")\s+(.*)$")
ANY_ID = re.compile(r"(?<![A-Za-z0-9-])(" + ID + r")(?![0-9])")
CLOSES = re.compile(r"\b(?:close[sd]?|fix(?:e[sd])?|resolve[sd]?)\s+#(\d+)", re.I)
SECTION_KEYS = {"tag": "tag", "when": "when", "what": "what", "who": "who",
                "red line": "redline", "red line note": "redlineNote"}
ROW_KEYS = {"who", "waits", "waits also", "unblocks also", "planned"}


# ---------------------------------------------------------------------------------------------
# The line file

class LineError(Exception):
    pass


def parse_line(text):
    """Reads a line file into its header and sections. Raises LineError with the line number."""
    head = {"page": "", "artifact": "", "lede": "", "sources": []}
    sections = []
    section = step = None
    para = None  # where loose text goes: ("sub", section) or ("detail", step)
    text = re.sub(r"<!--.*?-->", lambda m: "\n" * m.group(0).count("\n"), text, flags=re.S)
    for no, raw in enumerate(text.splitlines(), 1):
        line = raw.strip()
        if not line or line.startswith("# "):
            continue
        if line.startswith("## "):
            section = {"name": line[3:].strip(), "sub": "", "tag": None, "when": "", "what": "",
                       "who": "", "redline": "", "redlineNote": "", "steps": []}
            step = {"head": "", "detail": "", "rows": []}
            section["steps"].append(step)
            sections.append(section)
            para = ("sub", section)
            continue
        if line.startswith("### "):
            if section is None:
                raise LineError(f"line {no}: a step before the first section")
            step = {"head": line[4:].strip(), "detail": "", "rows": []}
            section["steps"].append(step)
            para = ("detail", step)
            continue
        if line.startswith("- "):
            if section is None:
                raise LineError(f"line {no}: a row before the first section")
            step["rows"].append(parse_row(line[2:], no))
            para = None
            continue
        key, _, value = line.partition(":")
        k = key.strip().lower()
        if section is None:
            if k == "cards":
                head["sources"].append(parse_source(value.strip(), no))
            elif k in ("page", "artifact", "lede"):
                head[k] = value.strip()
            else:
                raise LineError(f"line {no}: unknown header line: {line}")
            continue
        if k in SECTION_KEYS and value.strip() and step is section["steps"][0] and not step["rows"]:
            section[SECTION_KEYS[k]] = value.strip()
            continue
        if para is None:
            raise LineError(f"line {no}: text after a row: {line}")
        kind, target = para
        target[kind] = (target[kind] + " " + line).strip()
    if not head["sources"]:
        raise LineError("the header names no repository (a Cards: line)")
    for s in sections:
        s["steps"] = [st for st in s["steps"] if st["rows"] or st["head"]]
    return head, sections


def parse_source(value, no):
    """'Pavelya/dots (game:pinfold, core) as Pinfold' -> repo, labels, name."""
    m = re.match(r"^([\w.-]+/[\w.-]+)\s*(?:\(([^)]*)\))?\s*(?:as\s+(.+))?$", value)
    if not m:
        raise LineError(f"line {no}: a Cards: line reads 'owner/repo (label, label) as Name'")
    labels = [x.strip() for x in (m.group(2) or "").split(",") if x.strip()]
    return {"repo": m.group(1), "labels": labels, "name": (m.group(3) or "").strip()}


def parse_row(text, no):
    """'dots/R-07 · who: you · waits also: four weeks of data' -> a row."""
    parts = [p.strip() for p in text.split(" · ")]
    m = re.match(r"^(?:([\w.-]+)/)?(" + ID + r")$", parts[0])
    if not m:
        raise LineError(f"line {no}: a row starts with a task ID, as '- R-07' or '- dots/R-07'")
    row = {"repo": m.group(1) or "", "id": m.group(2)}
    for p in parts[1:]:
        key, _, value = p.partition(":")
        key = key.strip().lower()
        if key not in ROW_KEYS or not value.strip():
            raise LineError(f"line {no}: unknown row part '{p}' (known: {', '.join(sorted(ROW_KEYS))})")
        row[key] = value.strip()
    return row


# ---------------------------------------------------------------------------------------------
# Cards

def card_line(body, name):
    """The text after '**<name>:**' in a card's body, up to the end of its paragraph."""
    m = re.search(r"\*\*" + re.escape(name) + r":?\*\*:?[ \t]*(.*(?:\n(?![ \t]*\n)(?![ \t]*[*#-]).*)*)",
                  body or "", re.I)
    return re.sub(r"\s+", " ", m.group(1)).strip() if m else None


def parse_depends(text, aliases):
    """The task IDs a card's 'Depends on' line names, as (alias or '', ID) pairs.

    Only the first sentence counts, without the words in brackets, so 'D-36 (the note's design).
    It must ship before O-03' waits for D-36 alone. 'Nothing' waits for nothing. A name from
    `aliases` before an ID ('Pinfold's F-23') points to that repository."""
    if not text or re.match(r"^nothing\b", text, re.I):
        return []
    first = re.sub(r"\([^)]*\)", "", text)
    first = re.split(r"\.(?:\s|$)", first, maxsplit=1)[0]
    found = []
    for m in ANY_ID.finditer(first):
        before = first[:m.start()]
        alias = ""
        for name in aliases:
            if re.search(re.escape(name) + r"[’']s\s+$", before):
                alias = name
        if (alias, m.group(1)) not in found:
            found.append((alias, m.group(1)))
    return found


def parse_place(text):
    """'v1.2.0: World 5, after G-42. Below the line...' -> ('v1.2.0: World 5', 'G-42')."""
    if not text:
        return None, None
    text = text.strip().strip('"“”')
    after = re.search(r"\bafter (" + ID + r")\b", text)
    section = re.split(r",|\. |\bafter\b", text, maxsplit=1)[0].strip().strip('"“”').strip()
    return section, after.group(1) if after else None


def read_cards(repo, items):
    """Issues and pull requests of one repository, from the REST API's issue list.

    Returns {ID: card} for issues whose title starts with an ID (the lowest number wins if two
    share one), and {issue number: [open pull requests that close it]}."""
    cards, prs = {}, {}
    for it in items:
        if "pull_request" in it:
            if it.get("state") == "open":
                for n in CLOSES.findall(it.get("body") or ""):
                    prs.setdefault(int(n), []).append(
                        {"number": it["number"], "url": it["html_url"], "draft": bool(it.get("draft"))})
            continue
        m = TITLE_ID.match(it.get("title") or "")
        if not m:
            continue
        cid = m.group(1)
        if cid in cards and cards[cid]["number"] < it["number"]:
            continue
        body = it.get("body") or ""
        cards[cid] = {
            "repo": repo, "id": cid, "number": it["number"], "title": m.group(2).strip(),
            "state": it.get("state", "open"), "url": it.get("html_url", ""),
            "labels": [l["name"] if isinstance(l, dict) else l for l in it.get("labels", [])],
            "depends": card_line(body, "Depends on"), "place": card_line(body, "Place in the line"),
        }
    return cards, prs


# ---------------------------------------------------------------------------------------------
# The rows

def who_from(labels):
    agent, human = "agent" in labels, "human" in labels
    return "agent + you" if agent and human else "you" if human else "agent" if agent else ""


def build(head, sections, cards_by_repo, prs_by_repo, tags_by_repo, built=None, line_ref=""):
    """Puts the rows in order and works out waits, unblocks and late waits.

    cards_by_repo: {repo: {ID: card}}; prs_by_repo: {repo: {issue number: [pr]}};
    tags_by_repo: {repo: {tag: date}}. Returns the page's data and a list of problems."""
    sources = head["sources"]
    home = sources[0]["repo"]
    short = {s["repo"].split("/")[1]: s["repo"] for s in sources}
    alias = {s["name"]: s["repo"] for s in sources if s["name"]}
    shown = {s["repo"]: s["name"] for s in sources}
    problems = []

    def resolve(repo_short, cid, context_repo):
        if not repo_short:
            return context_repo, cid
        repo = short.get(repo_short) or alias.get(repo_short)
        if not repo:
            problems.append(f"{repo_short}/{cid}: no Cards: line names the repository {repo_short}")
        return repo or context_repo, cid

    def card(ref):
        return cards_by_repo.get(ref[0], {}).get(ref[1])

    def key(ref):
        return ref[1] if ref[0] == home else f"{ref[0].split('/')[1]}-{ref[1]}"

    # The rows the file names, in order, then the open cards it doesn't name yet.
    order = []  # [section index, step index, ref, options]
    in_file = {}
    for si, s in enumerate(sections):
        for ti, st in enumerate(s["steps"]):
            for r in st["rows"]:
                ref = resolve(r["repo"], r["id"], home)
                if ref in in_file:
                    problems.append(f"{r['id']}: named twice in the line file")
                    continue
                in_file[ref] = len(order)
                order.append([si, ti, ref, r])

    tidy = [ref[1] for ref in in_file if card(ref) and card(ref)["state"] == "closed"]
    for ref, i in in_file.items():
        if not card(ref) and "planned" not in order[i][3]:
            problems.append(f"{ref[1]}: in the line file, but {ref[0]} has no issue with that ID "
                            f"(a planned card needs '· planned: <title>')")

    missing = []
    for s in sources:
        for cid, c in sorted(cards_by_repo.get(s["repo"], {}).items(), key=lambda kv: kv[1]["number"]):
            if c["state"] != "open" or (s["repo"], cid) in in_file:
                continue
            if s["labels"] and not set(s["labels"]) & set(c["labels"]):
                continue
            if (s["repo"], cid) not in [m[0] for m in missing]:
                missing.append(((s["repo"], cid), c))
    loose = []
    for ref, c in missing:
        place_section, after = parse_place(c["place"])
        anchor = None
        if after:
            for a in [(ref[0], after)] + [(r, after) for r in cards_by_repo if r != ref[0]]:
                if a in in_file:
                    anchor = a
                    break
        if anchor:
            i = in_file[anchor]
            while i + 1 < len(order) and order[i + 1][3].get("_after") == anchor:
                i += 1
            si, ti = order[i][0], order[i][1]
            order.insert(i + 1, [si, ti, ref, {"_after": anchor, "_by": "card"}])
            in_file = {o[2]: n for n, o in enumerate(order)}
            problems.append(f"{ref[1]}: placed by its card, after {after}; add it to the line file")
            continue
        si = next((n for n, s in enumerate(sections)
                   if place_section and s["name"].lower().startswith(place_section.lower()[:24])), None)
        if si is not None:
            last = [n for n, o in enumerate(order) if o[0] == si]
            ti = len(sections[si]["steps"]) - 1
            at = (last[-1] + 1) if last else len(order)
            order.insert(at, [si, ti, ref, {"_by": "card"}])
            in_file = {o[2]: n for n, o in enumerate(order)}
            problems.append(f"{ref[1]}: placed by its card at the end of '{sections[si]['name']}'; "
                            "add it to the line file")
        else:
            loose.append(ref)
            problems.append(f"{ref[1]}: open, but neither the line file nor its card places it")

    # Waits: the card's "Depends on", unless the line file gives them.
    names = list(alias)

    def waits_of(ref, opts):
        if "waits" in opts:
            return [resolve(*(w.split("/") if "/" in w else ("", w)), ref[0])
                    for w in re.findall(r"(?:[\w.-]+/)?" + ID, opts["waits"])]
        c = card(ref)
        if not c:
            return []
        return [(alias[a] if a else ref[0], cid) for a, cid in parse_depends(c["depends"], names)]

    every = {}  # every open card of every repository, and every row: ref -> waits
    for repo, cs in cards_by_repo.items():
        for cid, c in cs.items():
            if c["state"] == "open":
                every[(repo, cid)] = waits_of((repo, cid), {})
    rows_in_order = [o for o in order if (card(o[2]) and card(o[2])["state"] == "open") or
                     (not card(o[2]) and "planned" in o[3])]
    for o in rows_in_order:
        every[o[2]] = waits_of(o[2], o[3])
    position = {o[2]: n for n, o in enumerate(rows_in_order)}
    position.update({ref: len(rows_in_order) + n for n, ref in enumerate(loose)})

    def belongs(ref):
        """A row of this page, or an open card one of its Cards: lines selects."""
        if ref in position:
            return True
        c = card(ref)
        return any(s["repo"] == ref[0] and (not s["labels"] or set(s["labels"]) & set(c["labels"] if c else []))
                   for s in sources)

    def chip(ref, at=None):
        c = card(ref)
        state = c["state"] if c else ("planned" if ref in position else "unknown")
        late = at is not None and ref in position and position[ref] > at
        return {"id": ref[1], "key": key(ref) if ref in position else None,
                "url": c["url"] if c else None, "state": state, "late": late,
                "repo": shown.get(ref[0], "") if ref[0] != home else ""}

    def row(ref, opts, n):
        c = card(ref) or {}
        labels = c.get("labels", [])
        waits = [chip(w, n) for w in every.get(ref, [])]
        later = sorted((r for r, ws in every.items() if ref in ws and r != ref and belongs(r)),
                       key=lambda r: (position.get(r, 1e9), r[1]))
        unblocks = [chip(r) for r in later]
        return {
            "n": n + 1, "key": key(ref), "id": ref[1], "home": ref[0] == home,
            "repo": "" if ref[0] == home else shown.get(ref[0], ref[0]),
            "url": c.get("url"), "title": c.get("title") or opts.get("planned", ""),
            "planned": not c, "who": opts.get("who") or who_from(labels),
            "draft": "draft" in labels, "money": ref[1].startswith("C-"),
            "placedBy": opts.get("_by", ""),
            "waits": waits, "waitsAlso": opts.get("waits also", ""),
            "unblocks": unblocks, "unblocksAlso": opts.get("unblocks also", ""),
            "prs": prs_by_repo.get(ref[0], {}).get(c.get("number"), []),
            "late": any(w["late"] for w in waits),
        }

    out_sections = []
    for si, s in enumerate(sections):
        steps = []
        for ti, st in enumerate(s["steps"]):
            rs = [row(o[2], o[3], position[o[2]]) for o in rows_in_order if o[0] == si and o[1] == ti]
            if rs:
                steps.append({"head": st["head"], "detail": st["detail"], "rows": rs})
        tag = s["tag"]
        released = tags_by_repo.get(home, {}).get(tag) if tag else None
        out_sections.append({k: s[k] for k in ("name", "sub", "when", "what", "who", "redline", "redlineNote")}
                            | {"tag": tag, "released": released, "steps": steps})
    if loose:
        out_sections.append({"name": "Not in the line yet", "sub": "Open cards that neither the line file nor "
                             "their own “Place in the line” places. Give each its place.", "tag": None,
                             "released": None, "when": "", "what": "", "who": "", "redline": "",
                             "redlineNote": "", "loose": True,
                             "steps": [{"head": "", "detail": "", "rows": [row(r, {}, position[r]) for r in loose]}]})

    for o in rows_in_order:
        for w in every.get(o[2], []):
            if w in position and position[w] > position[o[2]]:
                problems.append(f"{o[2][1]} waits for {w[1]}, which is below it")
    if tidy:
        problems.append("closed, can leave the line file: " + ", ".join(tidy))

    data = {"page": head["page"], "lede": head["lede"], "home": home, "line": line_ref,
            "built": built or datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%MZ"),
            "sections": out_sections, "problems": problems}
    return data, problems


# ---------------------------------------------------------------------------------------------
# GitHub

def token():
    for name in ("GH_TOKEN", "GITHUB_TOKEN"):
        if os.environ.get(name):
            return os.environ[name]
    try:
        return subprocess.run(["gh", "auth", "token"], capture_output=True, text=True,
                              timeout=10).stdout.strip() or None
    except (OSError, subprocess.SubprocessError):
        return None


def get(path, tok, raw=False):
    req = urllib.request.Request("https://api.github.com/" + path.lstrip("/"))
    req.add_header("Accept", "application/vnd.github.raw" if raw else "application/vnd.github+json")
    req.add_header("User-Agent", "line-builder")
    if tok:
        req.add_header("Authorization", "Bearer " + tok)
    with urllib.request.urlopen(req, timeout=60) as r:
        body = r.read()
    return body.decode() if raw else json.loads(body)


def fetch(repo, tok):
    items, page = [], 1
    while True:
        batch = get(f"repos/{repo}/issues?state=all&per_page=100&page={page}", tok)
        items += batch
        if len(batch) < 100:
            return items
        page += 1


def fetch_tags(repo, wanted, tok):
    """{tag: 'D Month'} for the section tags that exist, dated by their commit."""
    out = {}
    for tag in wanted:
        try:
            c = get(f"repos/{repo}/commits/{urllib.parse.quote(tag)}", tok)
        except urllib.error.HTTPError:
            continue
        d = datetime.date.fromisoformat(c["commit"]["committer"]["date"][:10])
        out[tag] = f"{d.day} {d.strftime('%B')}"
    return out


def line_path(slug):
    for p in (f"games/{slug}/docs/line.md", f"docs/line/{slug}.md"):
        if os.path.exists(os.path.join(ROOT, p)):
            return p
    raise SystemExit(f"no line file for {slug}: docs/line/{slug}.md")


def main(argv):
    args = [a for a in argv if not a.startswith("--")]
    if len(args) != 1:
        raise SystemExit(__doc__)
    slug, local = args[0], "--local" in argv
    path = line_path(slug)
    tok = token()
    if local:
        with open(os.path.join(ROOT, path), encoding="utf-8") as f:
            text = f.read()
        ref = f"{path} (this checkout)"
    else:
        text = get(f"repos/{REPO}/contents/{path}?ref=main", tok, raw=True)
        sha = get(f"repos/{REPO}/commits/main", tok)["sha"][:7]
        ref = f"{path} at {sha}"
    try:
        head, sections = parse_line(text)
    except LineError as e:
        raise SystemExit(f"{path}: {e}")
    cards, prs = {}, {}
    for s in head["sources"]:
        cards[s["repo"]], prs[s["repo"]] = read_cards(s["repo"], fetch(s["repo"], tok))
    tags = {head["sources"][0]["repo"]: fetch_tags(head["sources"][0]["repo"],
                                                   [s["tag"] for s in sections if s["tag"]], tok)}
    data, problems = build(head, sections, cards, prs, tags, line_ref=ref)

    out = os.path.join(ROOT, "build", "line", slug)
    os.makedirs(out, exist_ok=True)
    with open(os.path.join(out, "line.json"), "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, indent=1)
    with open(os.path.join(HERE, "page.html"), encoding="utf-8") as f:
        page = f.read()
    title = head["page"].replace("&", "&amp;").replace("<", "&lt;")
    with open(os.path.join(out, "index.html"), "w", encoding="utf-8") as f:
        f.write(page.replace("{{TITLE}}", title))

    rows = sum(len(st["rows"]) for s in data["sections"] for st in s["steps"])
    print(f"{head['page']}: {rows} open rows from {ref}")
    print(f"  wrote {os.path.relpath(out, ROOT)}/line.json and index.html")
    if head["artifact"]:
        print(f"  publish both to the artifact {head['artifact']} (docs/line/README.md)")
    for p in problems:
        print("  check: " + p)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
