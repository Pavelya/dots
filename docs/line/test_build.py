"""Tests of docs/line/build.py, on made-up issues (no network).

    python3 -m unittest discover -s docs/line
"""

import os
import unittest

import build

LINE = """# Test: the line

<!-- A comment, with a row that is not one:
- X-99 -->

Page: Test road to launch
Artifact: 00000000-0000-0000-0000-000000000000
Cards: Owner/game (game:test, core)
Lede: Every open task, in order.

## Before the launch

Safe now.

Tag: v1.0.0
When: Tag it at the launch.
What: The launch.
Red line: The launch
Red line note: Above: now. Below: later.

### The launch path

in this order

- R-06 · who: you + 12 testers
- R-07

### Safe now

- F-30

## After the launch

Later.

- A-34 · waits also: four weeks of data · unblocks also: more cards
- G-14
- A-01 · planned: A card not made yet · waits: G-14
"""


def issue(number, title, state="open", labels=("agent", "game:test"), body=""):
    return {"number": number, "title": title, "state": state, "body": body,
            "html_url": f"https://github.com/Owner/game/issues/{number}",
            "labels": [{"name": l} for l in labels]}


def card(depends="nothing", place=None):
    body = f"**Goal:** something.\n\n**Depends on:** {depends}\n"
    if place:
        body += f"\n**Place in the line:** {place}\n"
    return body + "\n**Steps**\n- one\n"


def issues():
    return [
        issue(1, "R-06 Closed test", labels=("human", "draft", "game:test"), body=card("R-03, R-04.")),
        issue(2, "R-07 Launch", labels=("human", "game:test"), body=card("R-06 (the test). It must wait for G-14.")),
        issue(3, "F-30 Tracker from GitHub", labels=("agent", "human", "core"), body=card("nothing")),
        issue(4, "A-34 Updates", body=card("D-36 (the note's design).")),
        issue(5, "G-14 Remove EXPERT", body=card("nothing.")),
        issue(6, "R-03 Privacy", state="closed"),
        issue(7, "R-04 Listing", state="closed"),
        issue(8, "D-36 Update note", state="closed"),
    ]


def run(items, line=LINE, tags=None, sources=None):
    head, sections = build.parse_line(line)
    cards, prs = {}, {}
    for repo, its in (sources or {"Owner/game": items}).items():
        cards[repo], prs[repo] = build.read_cards(repo, its)
    return build.build(head, sections, cards, prs, tags or {}, built="2026-12-14T10:00Z")


def rows(data):
    return [r for s in data["sections"] for st in s["steps"] for r in st["rows"]]


def ids(data):
    return [r["id"] for r in rows(data)]


def row(data, rid):
    return next(r for r in rows(data) if r["id"] == rid)


class ParseLineTest(unittest.TestCase):
    def test_header_sections_steps_and_rows(self):
        head, sections = build.parse_line(LINE)
        self.assertEqual(head["page"], "Test road to launch")
        self.assertEqual(head["sources"], [{"repo": "Owner/game", "labels": ["game:test", "core"], "name": ""}])
        self.assertEqual([s["name"] for s in sections], ["Before the launch", "After the launch"])
        first = sections[0]
        self.assertEqual((first["sub"], first["tag"], first["redline"]), ("Safe now.", "v1.0.0", "The launch"))
        self.assertEqual([st["head"] for st in first["steps"]], ["The launch path", "Safe now"])
        self.assertEqual(first["steps"][0]["detail"], "in this order")
        self.assertEqual(first["steps"][0]["rows"][0], {"repo": "", "id": "R-06", "who": "you + 12 testers"})
        self.assertEqual(sections[1]["steps"][0]["rows"][2]["planned"], "A card not made yet")

    def test_a_row_in_a_comment_is_not_a_row(self):
        _, sections = build.parse_line(LINE)
        every = [r["id"] for s in sections for st in s["steps"] for r in st["rows"]]
        self.assertNotIn("X-99", every)

    def test_mistakes_name_their_line(self):
        for text, line in (("Cards: Owner/game\n## A\n- not an id\n", 3),
                           ("Cards: Owner/game\n## A\n- R-07 · colour: red\n", 3),
                           ("Cards: Owner/game\nPlace: here\n", 2)):
            with self.assertRaisesRegex(build.LineError, f"line {line}:"):
                build.parse_line(text)
        with self.assertRaisesRegex(build.LineError, "Cards:"):
            build.parse_line("## A\n- R-07\n")

    def test_the_real_line_files_parse(self):
        here = os.path.dirname(os.path.abspath(__file__))
        for name in sorted(os.listdir(here)):
            if name.endswith(".md") and name != "README.md":
                with self.subTest(name):
                    with open(os.path.join(here, name), encoding="utf-8") as f:
                        head, sections = build.parse_line(f.read())
                    self.assertTrue(head["page"] and head["artifact"] and sections)


class CardTest(unittest.TestCase):
    def test_depends_reads_the_first_sentence_without_brackets(self):
        self.assertEqual(build.parse_depends("D-36 (the note's design). It must ship before O-03.", []), [("", "D-36")])
        self.assertEqual(build.parse_depends("F-12 (#176), O-01 (#89), A-34 (#404: players update first).", []),
                         [("", "F-12"), ("", "O-01"), ("", "A-34")])
        self.assertEqual(build.parse_depends("R-07 (Pinfold is on Google Play) and X-26 (\"go\"), F-16", []),
                         [("", "R-07"), ("", "X-26"), ("", "F-16")])

    def test_nothing_waits_for_nothing(self):
        self.assertEqual(build.parse_depends("nothing. D-40 is the context.", []), [])
        self.assertEqual(build.parse_depends(None, []), [])

    def test_a_name_before_an_id_points_to_its_repository(self):
        self.assertEqual(build.parse_depends("Pinfold’s F-23 (the move), Pinfold's G-52, G-06", ["Pinfold"]),
                         [("Pinfold", "F-23"), ("Pinfold", "G-52"), ("", "G-06")])

    def test_ids_with_a_game_code(self):
        self.assertEqual(build.parse_depends("SS-G-19 and SS-A-01", []), [("", "SS-G-19"), ("", "SS-A-01")])

    def test_place(self):
        self.assertEqual(build.parse_place("Before the launch, safe now, after F-28. It changes nothing."),
                         ("Before the launch", "F-28"))
        self.assertEqual(build.parse_place('"Then: accessibility", after A-60. Below the line.'),
                         ("Then: accessibility", "A-60"))
        self.assertEqual(build.parse_place("Parked and on demand"), ("Parked and on demand", None))

    def test_card_lines_end_at_their_paragraph(self):
        body = "**Depends on:** R-07,\nR-08\n\n**Steps**\n- G-14\n"
        self.assertEqual(build.card_line(body, "Depends on"), "R-07, R-08")


class BuildTest(unittest.TestCase):
    def test_rows_follow_the_line_file(self):
        data, _ = run(issues())
        self.assertEqual(ids(data), ["R-06", "R-07", "F-30", "A-34", "G-14", "A-01"])
        self.assertEqual([r["n"] for r in rows(data)], [1, 2, 3, 4, 5, 6])

    def test_titles_labels_and_who_come_from_github(self):
        data, _ = run(issues())
        r = row(data, "R-06")
        self.assertEqual((r["title"], r["who"], r["draft"]), ("Closed test", "you + 12 testers", True))
        self.assertEqual(row(data, "F-30")["who"], "agent + you")
        self.assertEqual(row(data, "R-07")["who"], "you")
        self.assertEqual(row(data, "G-14")["who"], "agent")

    def test_a_closed_card_leaves_the_page(self):
        closed = [issue(5, "G-14 Remove EXPERT", state="closed") if i["number"] == 5 else i for i in issues()]
        data, problems = run(closed)
        self.assertNotIn("G-14", ids(data))
        self.assertIn("closed, can leave the line file: G-14", problems)
        wait = next(w for w in row(data, "A-01")["waits"] if w["id"] == "G-14")
        self.assertEqual(wait["state"], "closed")

    def test_a_section_with_no_open_rows_is_hidden(self):
        line = LINE.replace("- A-34 · waits also: four weeks of data · unblocks also: more cards\n- G-14\n"
                            "- A-01 · planned: A card not made yet · waits: G-14\n", "- R-03\n")
        shut = [issue(i["number"], i["title"], state="closed") if i["number"] in (4, 5) else i for i in issues()]
        data, _ = run(shut, line=line)
        self.assertEqual([s["name"] for s in data["sections"] if s["steps"]], ["Before the launch"])

    def test_a_new_card_shows_after_the_card_its_place_names(self):
        new = issue(9, "G-54 Daily puzzles for 2028", body=card("nothing", "Before the launch, after R-06"))
        newer = issue(10, "G-55 Another", body=card("nothing", "Before the launch, after R-06"))
        data, problems = run(issues() + [new, newer])
        self.assertEqual(ids(data)[:4], ["R-06", "G-54", "G-55", "R-07"])
        self.assertEqual(row(data, "G-54")["placedBy"], "card")
        self.assertIn("G-54: placed by its card, after R-06; add it to the line file", problems)

    def test_a_place_after_a_closed_card_still_finds_its_spot(self):
        line = LINE.replace("- R-07\n", "- R-03\n- R-07\n")
        new = issue(9, "G-54 Daily puzzles", body=card("nothing", "Before the launch, after R-03"))
        data, _ = run(issues() + [new], line=line)
        self.assertEqual(ids(data)[:3], ["R-06", "G-54", "R-07"])

    def test_a_new_card_with_only_a_section_goes_to_its_end(self):
        new = issue(9, "G-54 Daily puzzles", body=card("nothing", "After the launch"))
        data, _ = run(issues() + [new])
        self.assertEqual(ids(data)[-1], "G-54")

    def test_a_card_nothing_places_is_listed_apart(self):
        new = issue(9, "G-54 Daily puzzles", body=card("nothing"))
        other = issue(11, "G-56 Not this page", labels=("agent", "game:other"))
        data, problems = run(issues() + [new, other])
        self.assertEqual(data["sections"][-1]["name"], "Not in the line yet")
        self.assertEqual(ids(data)[-1], "G-54")
        self.assertNotIn("G-56", ids(data))
        self.assertIn("G-54: open, but neither the line file nor its card places it", problems)

    def test_a_row_that_waits_for_a_row_below_it_is_marked(self):
        line = LINE.replace("- R-06 · who: you + 12 testers\n- R-07\n", "- R-07\n- R-06 · who: you + 12 testers\n")
        data, problems = run(issues(), line=line)
        r = row(data, "R-07")
        self.assertTrue(r["late"])
        self.assertEqual([(w["id"], w["late"]) for w in r["waits"]], [("R-06", True)])
        self.assertFalse(row(data, "R-06")["late"])
        self.assertIn("R-07 waits for R-06, which is below it", problems)

    def test_waits_in_order_are_not_marked(self):
        data, problems = run(issues())
        self.assertFalse(any(r["late"] for r in rows(data)))
        self.assertFalse([p for p in problems if "below it" in p])

    def test_unblocks_are_the_cards_that_wait(self):
        data, _ = run(issues())
        self.assertEqual([u["id"] for u in row(data, "R-06")["unblocks"]], ["R-07"])
        self.assertEqual([u["id"] for u in row(data, "G-14")["unblocks"]], ["A-01"])
        self.assertEqual(row(data, "A-34")["unblocksAlso"], "more cards")

    def test_a_planned_card_and_the_line_files_waits(self):
        data, _ = run(issues())
        r = row(data, "A-01")
        self.assertEqual((r["planned"], r["title"], r["home"]), (True, "A card not made yet", True))
        self.assertEqual([w["id"] for w in r["waits"]], ["G-14"])

    def test_a_missing_card_is_a_problem(self):
        data, problems = run(issues(), line=LINE + "- Q-99\n")
        self.assertNotIn("Q-99", ids(data))
        self.assertTrue(any(p.startswith("Q-99: in the line file") for p in problems))

    def test_an_open_pull_request_shows_on_its_row(self):
        pr = {"number": 20, "title": "F-30 Tracker", "state": "open", "draft": True, "pull_request": {},
              "body": "Closes #3\n\nWhat changed", "html_url": "https://github.com/Owner/game/pull/20", "labels": []}
        data, _ = run(issues() + [pr])
        self.assertEqual(row(data, "F-30")["prs"], [{"number": 20, "url": pr["html_url"], "draft": True}])
        self.assertNotIn("F-30", [r["id"] for r in rows(data) if r["id"] != "F-30"])

    def test_a_pushed_tag_stamps_its_section(self):
        data, _ = run(issues(), tags={"Owner/game": {"v1.0.0": "20 December"}})
        self.assertEqual(data["sections"][0]["released"], "20 December")
        self.assertIsNone(data["sections"][1]["released"])

    def test_money_tasks(self):
        data, _ = run(issues() + [issue(12, "C-05 Cosmetics in chests", body=card("nothing", "After the launch"))])
        self.assertTrue(row(data, "C-05")["money"])
        self.assertFalse(row(data, "G-14")["money"])


SECOND = """Page: Second game tracker
Artifact: 11111111-1111-1111-1111-111111111111
Cards: Owner/second
Cards: Owner/game (game:second) as First

## Before the move

- G-19
- game/R-07

## The second game

- game/R-20
- D-08
"""


class SecondGameTest(unittest.TestCase):
    def sources(self):
        return {
            "Owner/second": [issue(50, "G-19 Join the bench", labels=("agent",),
                                   body=card("First’s R-07 (the launch), G-06")),
                             issue(77, "D-08 GIFs", labels=("agent",)),
                             issue(30, "G-06 Bench", state="closed"),
                             issue(31, "R-07 Second's own old card", state="closed")],
            "Owner/game": issues() + [issue(61, "R-20 Accounts", labels=("human", "game:second"),
                                            body=card("R-07"))],
        }

    def test_the_same_build_reads_another_games_line(self):
        data, problems = run([], line=SECOND, sources=self.sources())
        self.assertEqual(data["page"], "Second game tracker")
        self.assertEqual(ids(data), ["G-19", "R-07", "R-20", "D-08"])
        self.assertEqual([r["home"] for r in rows(data)], [True, False, False, True])
        self.assertEqual(row(data, "R-07")["repo"], "First")
        self.assertEqual(row(data, "R-07")["key"], "game-R-07")

    def test_a_name_in_a_card_reaches_the_other_repository(self):
        data, _ = run([], line=SECOND, sources=self.sources())
        waits = row(data, "G-19")["waits"]
        self.assertEqual([(w["id"], w["key"], w["state"], w["late"]) for w in waits],
                         [("R-07", "game-R-07", "open", True), ("G-06", None, "closed", False)])

    def test_only_its_label_and_its_rows_belong_to_the_page(self):
        data, _ = run([], line=SECOND, sources=self.sources())
        # R-07 unblocks R-20 (a row here); the first game's own cards that wait for it don't show.
        self.assertEqual([u["id"] for u in row(data, "R-07")["unblocks"]], ["G-19", "R-20"])
        self.assertNotIn("A-34", ids(data))


class PageTest(unittest.TestCase):
    def test_one_page_for_every_game(self):
        here = os.path.dirname(os.path.abspath(__file__))
        with open(os.path.join(here, "page.html"), encoding="utf-8") as f:
            page = f.read()
        self.assertEqual(page.count("{{TITLE}}"), 1)
        for word in ("Pinfold", "Sixth Stone", "Gnome-Grove", "School 25"):
            self.assertNotIn(word, page)
        self.assertIn('read("line.json", true)', page)
        self.assertIn('read("notes.html")', page)


if __name__ == "__main__":
    unittest.main()
