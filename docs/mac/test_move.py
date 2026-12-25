"""Tests for move.py: python3 -m unittest discover -s docs/mac

The end-to-end tests pack a stand-in old home folder and restore it into a stand-in new one with
another user name, cloning from a local bare repository, so they need no network and touch
nothing of the real home folder.
"""

import contextlib
import io
import json
import os
import shutil
import subprocess
import tempfile
import unittest
from argparse import Namespace
from pathlib import Path

import move


def sh(*cmd, cwd=None):
    subprocess.run(cmd, cwd=cwd, check=True, capture_output=True)


class PathsTest(unittest.TestCase):
    def test_encode_matches_claude_folder_names(self):
        self.assertEqual(move.encode("/Users/me/dots"), "-Users-me-dots")
        self.assertEqual(move.encode("/Users/me/my_game"), "-Users-me-my-game")
        self.assertEqual(move.encode("/Users/me/Gnome-Grove"), "-Users-me-Gnome-Grove")

    def test_home_folder_swaps_whole_names_only(self):
        m = move.PathMap("/Users/me", "/Users/new")
        self.assertEqual(m.path("/Users/me/dots"), "/Users/new/dots")
        self.assertEqual(m.path("/Users/mex/dots"), "/Users/mex/dots")
        self.assertEqual(m.text("see /Users/me/dots and /Users/mex, /Users/me."),
                         "see /Users/new/dots and /Users/mex, /Users/new.")

    def test_a_map_beats_the_home_folder(self):
        pair = move.parse_map("~/dots=~/code/dots", "/Users/me", "/Users/new")
        m = move.PathMap("/Users/me", "/Users/new", [pair])
        self.assertEqual(m.path("/Users/me/dots/app"), "/Users/new/code/dots/app")
        self.assertEqual(m.path("/Users/me/Gnome-Grove"), "/Users/new/Gnome-Grove")
        self.assertEqual(m.project_name("-Users-me-dots", "/Users/me/dots"),
                         "-Users-new-code-dots")

    def test_unknown_project_path_swaps_the_start_of_the_name(self):
        m = move.PathMap("/Users/me", "/Users/new")
        self.assertEqual(m.project_name("-Users-me-lili-2", None), "-Users-new-lili-2")
        self.assertEqual(m.project_name("-private-tmp-x", None), "-private-tmp-x")


class MergeTest(unittest.TestCase):
    def test_settings_join_permissions_and_keep_new_values(self):
        new = {"model": "sonnet", "permissions": {"allow": ["Bash(ls)"]}}
        old = {"model": "opus", "effortLevel": "high",
               "permissions": {"allow": ["Bash(ls)", "Bash(git status)"],
                               "additionalDirectories": ["/x"]}}
        joined = json.loads(move.merge_settings(json.dumps(new).encode(),
                                                json.dumps(old).encode()))
        self.assertEqual(joined["model"], "sonnet")
        self.assertEqual(joined["effortLevel"], "high")
        self.assertEqual(joined["permissions"]["allow"], ["Bash(ls)", "Bash(git status)"])
        self.assertEqual(joined["permissions"]["additionalDirectories"], ["/x"])

    def test_gh_aliases(self):
        config = "version: 1\n# c\naliases:\n    co: pr checkout\n    v: 'pr view'\npager:\n"
        self.assertEqual(move.gh_aliases(config), {"co": "pr checkout", "v": "pr view"})


class EndToEndTest(unittest.TestCase):
    def setUp(self):
        self.root = Path(tempfile.mkdtemp(prefix="move-test-"))
        self.old = self.root / "Users" / "me"
        self.old.mkdir(parents=True)
        self.saved = {k: os.environ.get(k) for k in ("HOME", "GIT_CONFIG_NOSYSTEM")}
        os.environ["GIT_CONFIG_NOSYSTEM"] = "1"
        self.real_which, self.real_tools = move.which, move.has_command_line_tools
        move.which = lambda n: None if n in ("gh", "brew", "code") else shutil.which(n)
        move.has_command_line_tools = lambda: True

        # A repository whose origin is a local bare repository.
        origin = self.root / "origin.git"
        sh("git", "init", "-q", "--bare", str(origin))
        repo = self.old / "dots"
        sh("git", "clone", "-q", str(origin), str(repo))
        (repo / "README.md").write_text("x\n")
        sh("git", "-C", str(repo), "add", ".")
        sh("git", "-C", str(repo), "-c", "user.name=t", "-c", "user.email=t@t", "commit", "-qm",
           "x")
        sh("git", "-C", str(repo), "push", "-q", "origin", "HEAD")
        sh("git", "-C", str(repo), "config", "user.name", "Pavelya")
        sh("git", "-C", str(repo), "config", "user.email", "1+P@users.noreply.github.com")

        # The sources repository: no Claude memory, but it must move too.
        sources_origin = self.root / "sources.git"
        sh("git", "init", "-q", "--bare", str(sources_origin))
        sources = self.old / "school25-sources"
        sh("git", "clone", "-q", str(sources_origin), str(sources))
        (sources / "README.md").write_text("sheets\n")
        sh("git", "-C", str(sources), "add", ".")
        sh("git", "-C", str(sources), "-c", "user.name=t", "-c", "user.email=t@t", "commit",
           "-qm", "x")
        sh("git", "-C", str(sources), "push", "-q", "origin", "HEAD")
        sh("git", "-C", str(sources), "config", "user.email", "1+P@users.noreply.github.com")

        # Claude's files.
        claude = self.old / ".claude"
        memory = claude / "projects" / move.encode(str(repo)) / "memory"
        memory.mkdir(parents=True)
        (memory / "MEMORY.md").write_text(f"- [a](a.md) materials in {self.old}/Sixth Stone art\n")
        (memory / "a.md").write_text("a fact\n")
        gone = claude / "projects" / move.encode(str(self.old / "gone")) / "memory"
        gone.mkdir(parents=True)
        (gone / "MEMORY.md").write_text("old project\n")
        (claude / "settings.json").write_text(json.dumps(
            {"model": "opus", "permissions": {"allow": [f"Bash(ls {self.old}/dots)"]}}))
        (self.old / ".claude.json").write_text(json.dumps({"projects": {str(repo): {}}}))
        (self.old / ".gitignore_global").write_text(".DS_Store\n")
        (self.old / ".gitconfig").write_text(
            f"[core]\n\texcludesfile = {self.old}/.gitignore_global\n")
        art = self.old / "Sixth Stone art" / "sheets"
        art.mkdir(parents=True)
        (art / "boss.png").write_bytes(b"\x89PNG")

        self.bundle = self.root / "bundle.tar.gz"
        os.environ["HOME"] = str(self.old)
        with contextlib.redirect_stdout(io.StringIO()):
            move.pack(Namespace(out=str(self.bundle), extra=["Sixth Stone art"],
                                transcripts=False))

    def tearDown(self):
        for k, v in self.saved.items():
            if v is None:
                os.environ.pop(k, None)
            else:
                os.environ[k] = v
        move.which, move.has_command_line_tools = self.real_which, self.real_tools
        shutil.rmtree(self.root, ignore_errors=True)

    def restore(self, home: Path, *maps: str) -> str:
        home.mkdir(parents=True, exist_ok=True)
        os.environ["HOME"] = str(home)
        out = io.StringIO()
        with contextlib.redirect_stdout(out):
            move.restore(Namespace(bundle=str(self.bundle), map=list(maps), dry_run=False,
                                   no_clone=False, no_tools=True))
        return out.getvalue()

    def test_restore_under_another_user_name(self):
        new = self.root / "Users" / "new"
        self.restore(new)
        memory = new / ".claude" / "projects" / move.encode(str(new / "dots")) / "memory"
        self.assertEqual((memory / "MEMORY.md").read_text(),
                         f"- [a](a.md) materials in {new}/Sixth Stone art\n")
        self.assertTrue((memory / "a.md").is_file())
        settings = json.loads((new / ".claude" / "settings.json").read_text())
        self.assertEqual(settings["permissions"]["allow"], [f"Bash(ls {new}/dots)"])
        self.assertIn(f"excludesfile = {new}/.gitignore_global",
                      (new / ".gitconfig").read_text())
        self.assertTrue((new / ".gitignore_global").is_file())
        self.assertTrue((new / "Sixth Stone art" / "sheets" / "boss.png").is_file())
        self.assertTrue((new / "dots" / "README.md").is_file())
        email = subprocess.run(["git", "-C", str(new / "dots"), "config", "user.email"],
                               capture_output=True, text=True).stdout.strip()
        self.assertEqual(email, "1+P@users.noreply.github.com")
        gone = new / ".claude" / "projects" / move.encode(str(new / "gone")) / "memory"
        self.assertTrue((gone / "MEMORY.md").is_file())
        self.assertTrue((new / "school25-sources" / "README.md").is_file())

        manifest_rows = self.rows(new)
        self.assertIn((True, f"memory for {new}/dots"), manifest_rows)
        self.assertIn((True, f"repository {new}/dots: commits as 1+P@users.noreply.github.com"),
                      manifest_rows)
        self.assertTrue(any(ok is None and "gone" in text for ok, text in manifest_rows))
        self.assertIn((True, "folder ~/Sixth Stone art"), manifest_rows)
        self.assertIn((True, f"repository {new}/school25-sources: commits as "
                             "1+P@users.noreply.github.com"), manifest_rows)

        self.assertIn("nothing to change", self.restore(new))  # a second run changes nothing

    def test_a_project_in_another_folder(self):
        new = self.root / "Users" / "new"
        self.restore(new, "~/dots=~/code/dots")
        memory = new / ".claude" / "projects" / move.encode(str(new / "code" / "dots"))
        self.assertTrue((memory / "memory" / "MEMORY.md").is_file())
        self.assertTrue((new / "code" / "dots" / ".git").is_dir())

    def test_a_different_file_already_there_is_kept(self):
        new = self.root / "Users" / "new"
        memory = new / ".claude" / "projects" / move.encode(str(new / "dots")) / "memory"
        memory.mkdir(parents=True)
        (memory / "a.md").write_text("written on the new Mac\n")
        self.restore(new)
        self.assertEqual((memory / "a.md").read_text(), "written on the new Mac\n")
        kept = new / move.LEFTOVERS / memory.relative_to(new) / "a.md"
        self.assertEqual(kept.read_text(), "a fact\n")

    def rows(self, home: Path):
        bundle, tmp = move.open_bundle(str(self.bundle))
        try:
            manifest = json.loads((bundle / "manifest.json").read_text())
            return move.check_rows(manifest, move.PathMap(manifest["old_home"], str(home)))
        finally:
            shutil.rmtree(tmp, ignore_errors=True)


if __name__ == "__main__":
    unittest.main()
