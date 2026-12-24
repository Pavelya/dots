#!/usr/bin/env python3
"""Moves the owner's work to a new Mac: Claude's memory and settings, git's and gh's settings,
the repositories, and the material folders outside them. README.md (beside this file) says what
moves, what stays behind, and the steps only a person can do.

On the old Mac:
    python3 docs/mac/move.py pack                    # writes ~/Desktop/mac-move-<date>.tar.gz
    python3 docs/mac/move.py pack --transcripts      # also the old sessions, for /resume
On the new Mac (the archive holds a copy of this script):
    tar xzf mac-move-<date>.tar.gz && python3 mac-move/move.py restore --dry-run
    python3 mac-move/move.py restore
    python3 mac-move/move.py check

It uses only the standard library, so it runs on the Python that Apple's command line tools
install (3.9).
"""

from __future__ import annotations

import argparse
import datetime
import io
import json
import os
import re
import shutil
import subprocess
import sys
import tarfile
import tempfile
from pathlib import Path

BUNDLE = "mac-move"
LEFTOVERS = "old-mac-leftovers"

# Repositories in the home folder that move even when Claude keeps no memory for them: the
# private sources repository with every game's sheets and sound masters (CLAUDE.md, "Source
# files"). Other folders move only when named with --extra.
SOURCE_REPOS = ["school25-sources"]

# Claude Code's own files that a person writes; the rest of ~/.claude is logs and caches.
CLAUDE_FILES = ["settings.json", "CLAUDE.md", "keybindings.json", "agents", "commands",
                "output-styles", "skills"]
REPO_LOCAL_FILES = [".claude/settings.local.json", "CLAUDE.local.md"]

# What the two game repositories' scripts and builds call (README.md, "Tools").
FORMULAS = ["gh", "git-lfs", "python@3.13", "ffmpeg", "vorbis-tools", "librsvg", "gitleaks"]
CASKS = {"temurin@21": "/Library/Java/JavaVirtualMachines/temurin-21.jdk",
         "google-chrome": "/Applications/Google Chrome.app"}
COMMANDS = {"git": "git", "gh": "gh", "git-lfs": "git-lfs", "ffmpeg": "ffmpeg",
            "oggenc": "vorbis-tools", "rsvg-convert": "librsvg", "gitleaks": "gitleaks"}

VSCODE_USER = "Library/Application Support/Code/User"
VSCODE_CLI = "/Applications/Visual Studio Code.app/Contents/Resources/app/bin/code"


# --- Paths ------------------------------------------------------------------------------------

def encode(path: str) -> str:
    """The name of a project's folder in ~/.claude/projects: every character of its path that is
    not a letter or a digit becomes '-'. /Users/me/my_game -> -Users-me-my-game."""
    return re.sub(r"[^A-Za-z0-9]", "-", path)


# After a path, the folder name ends: no letter, digit, '_' or '-' follows, nor a '.' that starts
# a longer name (/Users/me.old is another folder; "in /Users/me." ends a sentence).
NAME_ENDS = r"(?![A-Za-z0-9_-]|\.[A-Za-z0-9_])"


class PathMap:
    """Turns old paths into new ones: each --map pair, then the old home folder into the new one.
    The longest old path wins, and an old path matches only whole folder names."""

    def __init__(self, old_home: str, new_home: str, pairs: list[tuple[str, str]] = ()):
        self.pairs = sorted(list(pairs) + [(old_home, new_home)], key=lambda p: -len(p[0]))
        self.pairs = [(o.rstrip("/"), n.rstrip("/")) for o, n in self.pairs if o != n]
        self.old_home, self.new_home = old_home, new_home
        alternatives = "|".join(re.escape(o) for o, _ in self.pairs)
        self.pattern = re.compile(f"({alternatives}){NAME_ENDS}") if self.pairs else None
        self.lookup = dict(self.pairs)

    def path(self, p: str) -> str:
        for old, new in self.pairs:
            if p == old or p.startswith(old + "/"):
                return new + p[len(old):]
        return p

    def text(self, s: str) -> str:
        return self.pattern.sub(lambda m: self.lookup[m.group(1)], s) if self.pattern else s

    def project_name(self, name: str, path: str | None) -> str:
        if path:
            return encode(self.path(path))
        old, new = encode(self.old_home), encode(self.new_home)  # path unknown: swap the start
        return new + name[len(old):] if name == old or name.startswith(old + "-") else name


def parse_map(value: str, old_home: str, new_home: str) -> tuple[str, str]:
    if "=" not in value:
        raise SystemExit(f"--map wants OLD=NEW, got {value!r}")
    old, new = value.split("=", 1)
    old = old_home + old[1:] if old.startswith("~") else old
    new = new_home + new[1:] if new.startswith("~") else new
    if not (old.startswith("/") and new.startswith("/")):
        raise SystemExit(f"--map wants absolute paths or ~/..., got {value!r}")
    return old.rstrip("/"), new.rstrip("/")


def known_paths(home: Path) -> set[str]:
    """Paths that may be projects: ~/.claude.json's projects and repositories, and the home
    folder's own folders (one level only, so macOS asks for no folder permissions)."""
    paths: set[str] = set()
    state = home / ".claude.json"
    if state.is_file():
        try:
            data = json.loads(state.read_text())
            paths.update(data.get("projects", {}).keys())
            for found in data.get("githubRepoPaths", {}).values():
                paths.update(found)
        except (ValueError, OSError):
            pass
    try:
        for entry in os.scandir(home):
            if entry.is_dir() and not entry.name.startswith(".") and entry.name != "Library":
                paths.add(entry.path)
    except OSError:
        pass
    return paths


def transcript_cwd(folder: Path) -> str | None:
    """The working folder written in the project's session logs, if there are any."""
    for log in sorted(folder.glob("*.jsonl"))[:5]:
        try:
            with log.open(errors="replace") as f:
                for _, line in zip(range(200), f):
                    m = re.search(r'"cwd":"([^"]+)"', line)
                    if m:
                        return m.group(1)
        except OSError:
            continue
    return None


def project_paths(home: Path) -> dict[str, str | None]:
    """Each folder in ~/.claude/projects and the project path it stands for (None if unknown)."""
    root = home / ".claude" / "projects"
    if not root.is_dir():
        return {}
    by_name: dict[str, list[str]] = {}
    for p in known_paths(home):
        by_name.setdefault(encode(p), []).append(p)
    result = {}
    for folder in sorted(root.iterdir()):
        if not folder.is_dir():
            continue
        found = sorted(by_name.get(folder.name, []), key=lambda p: not os.path.isdir(p))
        cwd = transcript_cwd(folder)
        if not found and cwd and encode(cwd) == folder.name:
            found = [cwd]
        result[folder.name] = found[0] if found else None
    return result


# --- Small helpers ----------------------------------------------------------------------------

def run(cmd: list[str], cwd: str | None = None) -> tuple[int, str]:
    try:
        p = subprocess.run(cmd, cwd=cwd, capture_output=True, text=True)
        return p.returncode, (p.stdout + p.stderr).strip()
    except OSError as e:
        return 127, str(e)


def git(path: str, *args: str) -> str:
    code, out = run(["git", "-C", path, *args])
    return out if code == 0 else ""


def has_command_line_tools() -> bool:
    return run(["xcode-select", "-p"])[0] == 0


def which(name: str) -> str | None:
    found = shutil.which(name)
    if found:
        return found
    for prefix in ("/opt/homebrew/bin", "/usr/local/bin"):
        if os.access(f"{prefix}/{name}", os.X_OK):
            return f"{prefix}/{name}"
    return None


def vscode_cli() -> str | None:
    return which("code") or (VSCODE_CLI if os.access(VSCODE_CLI, os.X_OK) else None)


def size(path: Path) -> int:
    if path.is_file():
        return path.stat().st_size
    return sum(f.stat().st_size for f in path.rglob("*") if f.is_file() and not f.is_symlink())


def human(n: float) -> str:
    for unit in ("B", "KB", "MB", "GB"):
        if n < 1024 or unit == "GB":
            return f"{n:.0f} {unit}" if unit == "B" else f"{n:.1f} {unit}"
        n /= 1024
    return ""


def gh_aliases(config: str) -> dict[str, str]:
    """The aliases block of gh's config.yml (two-level YAML, read without a YAML library)."""
    aliases, inside = {}, False
    for line in config.splitlines():
        if not line.strip() or line.lstrip().startswith("#"):
            continue
        if not line[0].isspace():
            inside = line.split(":")[0].strip() == "aliases"
            continue
        if inside and ":" in line:
            key, value = line.strip().split(":", 1)
            aliases[key.strip()] = value.strip().strip("'\"")
    return aliases


# --- Pack (old Mac) ---------------------------------------------------------------------------

def repo_warnings(path: str) -> list[str]:
    """Work in a repository that a fresh clone would not have."""
    warnings = []
    trees = [line[9:] for line in git(path, "worktree", "list", "--porcelain").splitlines()
             if line.startswith("worktree ")] or [path]
    for tree in trees:
        if not os.path.isdir(tree):
            continue
        if git(tree, "status", "--porcelain"):
            warnings.append(f"uncommitted changes in {tree}")
    for line in git(path, "for-each-ref", "--format=%(refname:short)\t%(upstream:short)\t"
                    "%(upstream:track)", "refs/heads").splitlines():
        branch, upstream, track = (line.split("\t") + ["", ""])[:3]
        if not upstream:
            warnings.append(f"branch {branch} was never pushed")
        elif "ahead" in track:
            warnings.append(f"branch {branch} has commits not pushed ({track})")
    if git(path, "stash", "list"):
        warnings.append("a git stash (stashes don't move with a clone)")
    return warnings


def pack(args: argparse.Namespace) -> int:
    home = Path.home()
    claude = home / ".claude"
    out = Path(args.out).expanduser() if args.out else \
        home / "Desktop" / f"{BUNDLE}-{datetime.date.today().isoformat()}.tar.gz"
    out.parent.mkdir(parents=True, exist_ok=True)
    manifest: dict = {"version": 1, "made": datetime.datetime.now().isoformat(timespec="seconds"),
                      "old_home": str(home), "projects": [], "extras": [], "notes": []}
    warnings: list[str] = []
    lines: list[str] = []

    def skip(info: tarfile.TarInfo):
        name = info.name.rsplit("/", 1)[-1]
        if name == ".DS_Store" or name == "__pycache__":
            return None
        if info.issym() or info.islnk():
            warnings.append(f"left out a link: {info.name}")
            return None
        info.uid = info.gid = 0
        info.uname = info.gname = ""
        return info

    with tarfile.open(out, "w:gz") as tar:
        def add(src: Path, arc: str):
            tar.add(str(src), arcname=f"{BUNDLE}/{arc}", filter=skip)

        add(Path(__file__).resolve(), "move.py")

        # Claude Code: the files a person writes, then every project's memory.
        for name in CLAUDE_FILES:
            src = claude / name
            if name == "skills" and src.is_dir():
                for skill in src.iterdir():
                    if skill.name != "synced" and not skill.name.startswith("."):
                        # synced skills come back with the account
                        add(skill, f"claude/home/skills/{skill.name}")
                        lines.append(f"Claude skill: {skill.name}")
            elif src.exists():
                add(src, f"claude/home/{name}")
                lines.append(f"Claude: ~/.claude/{name}")
        plugins = claude / "plugins" / "installed_plugins.json"
        if plugins.is_file():
            try:
                installed = json.loads(plugins.read_text()).get("plugins", {})
                if installed:
                    manifest["notes"].append("Plugins to add again with /plugin: "
                                             + ", ".join(sorted(installed)))
            except ValueError:
                pass
        state = home / ".claude.json"
        if state.is_file():
            try:
                data = json.loads(state.read_text())
                servers = {p: sorted(v.get("mcpServers", {})) for p, v in
                           data.get("projects", {}).items() if v.get("mcpServers")}
                if data.get("mcpServers"):
                    servers["(every project)"] = sorted(data["mcpServers"])
                for p, names in servers.items():
                    manifest["notes"].append(f"MCP servers to add again with `claude mcp add` "
                                             f"in {p}: {', '.join(names)}")
            except ValueError:
                pass

        for name, path in project_paths(home).items():
            folder = claude / "projects" / name
            memory = folder / "memory"
            entry: dict = {"name": name, "path": path, "memory": memory.is_dir(),
                           "exists": bool(path) and os.path.isdir(path),
                           "transcripts": False, "repo": None, "local_files": []}
            if entry["memory"]:
                add(memory, f"claude/projects/{name}/memory")
                count = sum(1 for f in memory.rglob("*") if f.is_file())
                gone = "" if entry["exists"] else ", its project folder is gone"
                lines.append(f"memory: {path or name} ({count} files{gone})")
            if args.transcripts:
                for item in folder.iterdir():
                    if item.name != "memory":
                        add(item, f"claude/projects/{name}/{item.name}")
                        entry["transcripts"] = True
            if path and os.path.exists(os.path.join(path, ".git")):
                origin = git(path, "remote", "get-url", "origin")
                if origin:
                    entry["repo"] = {"origin": origin,
                                     "user_name": git(path, "config", "--local", "user.name"),
                                     "user_email": git(path, "config", "--local", "user.email")}
                    lines.append(f"repository: {path} <- {origin}")
                    warnings.extend(f"{path}: {w}" for w in repo_warnings(path))
                for rel in REPO_LOCAL_FILES:
                    src = Path(path) / rel
                    if src.is_file() and not git(path, "ls-files", rel):
                        add(src, f"repos/{name}/{rel}")
                        entry["local_files"].append(rel)
                        lines.append(f"repository file: {path}/{rel}")
            if entry["memory"] or entry["repo"] or entry["transcripts"]:
                manifest["projects"].append(entry)

        # Repositories with no memory that must move too.
        recorded = {p["path"] for p in manifest["projects"]}
        for rel in SOURCE_REPOS:
            path = str(home / rel)
            origin = git(path, "remote", "get-url", "origin") \
                if os.path.exists(os.path.join(path, ".git")) else ""
            if path in recorded or not origin:
                continue
            manifest["projects"].append({
                "name": encode(path), "path": path, "memory": False, "exists": True,
                "transcripts": False, "local_files": [],
                "repo": {"origin": origin,
                         "user_name": git(path, "config", "--local", "user.name"),
                         "user_email": git(path, "config", "--local", "user.email")}})
            lines.append(f"repository: {path} <- {origin}")
            warnings.extend(f"{path}: {w}" for w in repo_warnings(path))

        # git and gh.
        gitconfig = home / ".gitconfig"
        if gitconfig.is_file():
            add(gitconfig, "git/gitconfig")
            lines.append("git: ~/.gitconfig")
        code, excludes = run(["git", "config", "--global", "core.excludesfile"])
        excludes = os.path.expanduser(excludes) if code == 0 and excludes else ""
        if excludes and os.path.isfile(excludes):
            add(Path(excludes), "git/excludes")
            manifest["excludes_file"] = excludes
            lines.append(f"git: {excludes}")
        gh_config = home / ".config" / "gh" / "config.yml"
        if gh_config.is_file():  # hosts.yml stays: the login is made again with gh auth login
            add(gh_config, "gh/config.yml")
            lines.append("gh: ~/.config/gh/config.yml (settings and aliases, not the login)")

        # VS Code: its settings and the list of extensions.
        vscode = home / VSCODE_USER
        for name in ("settings.json", "keybindings.json"):
            if (vscode / name).is_file():
                add(vscode / name, f"vscode/{name}")
                lines.append(f"VS Code: {name}")
        cli = vscode_cli()
        if cli:
            code, listed = run([cli, "--list-extensions"])
            if code == 0 and listed:
                data = (listed + "\n").encode()
                info = tarfile.TarInfo(f"{BUNDLE}/vscode/extensions.txt")
                info.size = len(data)
                info.mtime = int(datetime.datetime.now().timestamp())
                tar.addfile(info, io.BytesIO(data))
                lines.append(f"VS Code: {len(listed.splitlines())} extensions (the list)")

        # Material folders outside the repositories.
        for rel in args.extra or []:
            rel = os.path.relpath(os.path.expanduser(rel), home) if rel.startswith(("~", "/")) \
                else rel
            src = home / rel
            if rel.startswith(".."):
                warnings.append(f"--extra {rel}: only folders inside the home folder can move")
            elif src.exists():
                add(src, f"extras/{rel}")
                manifest["extras"].append(rel)
                lines.append(f"folder: ~/{rel} ({human(size(src))})")
            else:
                warnings.append(f"--extra ~/{rel} does not exist")

        data = json.dumps(manifest, indent=2).encode()
        info = tarfile.TarInfo(f"{BUNDLE}/manifest.json")
        info.size = len(data)
        info.mtime = int(datetime.datetime.now().timestamp())
        tar.addfile(info, io.BytesIO(data))

    os.chmod(out, 0o600)
    print("Packed:")
    for line in lines:
        print(f"  {line}")
    for note in manifest["notes"]:
        print(f"  note: {note}")
    if warnings:
        print("\nPush or keep these first; a clone on the new Mac won't have them:")
        for w in warnings:
            print(f"  ! {w}")
    print(f"\n{out} ({human(out.stat().st_size)})")
    print("It holds your memory and settings: move it by AirDrop or a USB stick, never a public "
          "link,\nand delete it once `move.py check` passes on the new Mac.")
    return 0


# --- Restore (new Mac) ------------------------------------------------------------------------

class Restore:
    def __init__(self, bundle: Path, args: argparse.Namespace):
        self.bundle = bundle
        self.home = Path.home()
        self.dry = args.dry_run
        self.args = args
        self.manifest = json.loads((bundle / "manifest.json").read_text())
        old_home = self.manifest["old_home"]
        pairs = [parse_map(m, old_home, str(self.home)) for m in (args.map or [])]
        self.paths = PathMap(old_home, str(self.home), pairs)
        self.leftovers = self.home / LEFTOVERS
        self.done: list[tuple[str, str, str]] = []  # (what, where, why)
        self.todo: list[str] = []

    # Every change goes through these two, so --dry-run changes nothing.
    def write(self, dst: Path, data: bytes, why: str):
        if not self.dry:
            dst.parent.mkdir(parents=True, exist_ok=True)
            dst.write_bytes(data)
        self.done.append(("would write" if self.dry else "wrote", str(dst), why))

    def shell(self, cmd: list[str], why: str, cwd: str | None = None) -> bool:
        if self.dry:
            self.done.append(("would run", " ".join(cmd), why))
            return True
        print(f"  running: {' '.join(cmd)}")
        code, out = run(cmd, cwd)
        if code != 0:
            self.todo.append(f"failed: {' '.join(cmd)}: {out.splitlines()[-1] if out else code}")
            return False
        self.done.append(("ran", " ".join(cmd), why))
        return True

    def place(self, src: Path, dst: Path, why: str, rewrite: bool = False, merge=None):
        """Puts one file in place. A file already there stays; a different old copy goes to the
        leftovers folder, unless merge() can join the two."""
        data = src.read_bytes()
        if rewrite:
            try:
                data = self.paths.text(data.decode()).encode()
            except UnicodeDecodeError:
                pass
        if not dst.exists():
            self.write(dst, data, why)
            return
        current = dst.read_bytes()
        if current == data:
            return
        if merge:
            joined = merge(current, data)
            if joined is not None:
                if joined != current:
                    self.write(self.leftovers / "before-merge" / dst.name, current,
                               f"the file as it was before the merge of {dst}")
                    self.write(dst, joined, f"{why}, joined with the one already there")
                return
        rel = dst.relative_to(self.home) if self.home in dst.parents else Path(dst.name)
        self.write(self.leftovers / rel, data, f"old copy of {dst}, which already exists")
        self.todo.append(f"compare {self.leftovers / rel} with {dst}")

    def place_tree(self, src: Path, dst: Path, why: str, rewrite: bool = False):
        for f in sorted(src.rglob("*")):
            if f.is_file():
                self.place(f, dst / f.relative_to(src), why, rewrite)

    # The parts, in the order they run.
    def claude(self):
        home_files = self.bundle / "claude" / "home"
        if not home_files.is_dir():
            return
        for item in sorted(home_files.iterdir()):
            dst = self.home / ".claude" / item.name
            if item.name == "settings.json":
                self.place(item, dst, "Claude's settings", rewrite=True, merge=merge_settings)
            elif item.is_dir():
                self.place_tree(item, dst, f"Claude's {item.name}", rewrite=True)
            else:
                self.place(item, dst, f"Claude's {item.name}", rewrite=True)

    def memory(self):
        for p in self.manifest["projects"]:
            src = self.bundle / "claude" / "projects" / p["name"]
            new_name = self.paths.project_name(p["name"], p["path"])
            dst = self.home / ".claude" / "projects" / new_name
            if p["memory"]:
                self.place_tree(src / "memory", dst / "memory",
                                f"memory of {self.paths.path(p['path']) if p['path'] else new_name}",
                                rewrite=True)
            if p["transcripts"]:
                for item in sorted(src.iterdir()):
                    if item.name == "memory":
                        continue
                    if item.is_dir():
                        self.place_tree(item, dst / item.name, "old sessions")
                    else:
                        self.place(item, dst / item.name, "old sessions")

    def git_settings(self):
        src = self.bundle / "git" / "gitconfig"
        if src.is_file():
            self.place(src, self.home / ".gitconfig", "git's global settings", rewrite=True)
        excludes = self.bundle / "git" / "excludes"
        if excludes.is_file() and self.manifest.get("excludes_file"):
            self.place(excludes, Path(self.paths.path(self.manifest["excludes_file"])),
                       "git's global ignore list")

    def gh_settings(self):
        src = self.bundle / "gh" / "config.yml"
        if not src.is_file():
            return
        dst = self.home / ".config" / "gh" / "config.yml"
        gh = which("gh")
        if not dst.exists() or not gh:
            self.place(src, dst, "gh's settings")
            return
        code, listed = run([gh, "alias", "list"])
        have = set(re.findall(r"^\s*([^\s:]+):", listed, re.M)) if code == 0 else set()
        for name, expansion in gh_aliases(src.read_text()).items():
            if name not in have:
                self.shell([gh, "alias", "set", name, expansion], f"gh alias {name}")

    def tools(self):
        if self.args.no_tools:
            return
        brew = which("brew")
        if not brew:
            self.todo.append("install Homebrew (README.md, step 2), then run restore again "
                             "for the tools")
            return
        code, listed = run([brew, "list", "--formula", "-1"])
        have = set(listed.split()) if code == 0 else set()
        missing = [f for f in FORMULAS if f not in have and f.split("@")[0] not in have]
        if missing:
            self.shell([brew, "install", *missing], "the tools the games' scripts call")
        for cask, marker in CASKS.items():
            if not os.path.exists(marker):
                self.shell([brew, "install", "--cask", cask], f"{cask}")

    def repos(self):
        repos = [p for p in self.manifest["projects"] if p.get("repo")]
        if not repos:
            return
        if not has_command_line_tools():
            self.todo.append("install Apple's command line tools (xcode-select --install), "
                             "then run restore again for the repositories")
            return
        gh = which("gh")
        if gh and not self.args.no_clone and run([gh, "auth", "status"])[0] == 0:
            self.shell([gh, "auth", "setup-git"], "git uses gh's login for GitHub")
        for p in repos:
            dst = self.paths.path(p["path"])
            repo = p["repo"]
            if not os.path.exists(dst):
                if self.args.no_clone:
                    self.todo.append(f"clone {repo['origin']} into {dst}")
                    continue
                if not self.shell(["git", "clone", repo["origin"], dst], "the repository"):
                    self.todo.append(f"clone {repo['origin']} into {dst} (private ones need "
                                     "gh auth login first)")
                    continue
            if not self.dry and not os.path.isdir(os.path.join(dst, ".git")):
                self.todo.append(f"{dst} exists but is not a git repository")
                continue
            for key in ("user_name", "user_email"):
                value = repo.get(key)
                setting = key.replace("_", ".")
                if value and (self.dry or git(dst, "config", "--local", setting) != value):
                    self.shell(["git", "-C", dst, "config", setting, value],
                               f"the repository's {setting}")
            for rel in p.get("local_files", []):
                self.place(self.bundle / "repos" / p["name"] / rel, Path(dst) / rel,
                           "the repository's own Claude file", rewrite=True)

    def vscode(self):
        src = self.bundle / "vscode"
        if not src.is_dir():
            return
        for name in ("settings.json", "keybindings.json"):
            if (src / name).is_file():
                dst = self.home / VSCODE_USER / name
                trivial = dst.is_file() and dst.read_text().strip() in ("", "{}", "[]")
                if trivial and not self.dry:
                    dst.unlink()
                self.place(src / name, dst, f"VS Code's {name}", rewrite=True)
        listed = src / "extensions.txt"
        if listed.is_file():
            cli = vscode_cli()
            if not cli:
                self.todo.append("install VS Code, then run restore again for its extensions")
                return
            code, have = run([cli, "--list-extensions"])
            have = {e.lower() for e in have.split()} if code == 0 else set()
            for ext in listed.read_text().split():
                if ext.lower() not in have:
                    self.shell([cli, "--install-extension", ext], "a VS Code extension")

    def extras(self):
        for rel in self.manifest.get("extras", []):
            self.place_tree(self.bundle / "extras" / rel, self.home / rel, f"~/{rel}")

    def run(self) -> int:
        print(f"Restoring {self.bundle} into {self.home}"
              + (" (dry run: nothing changes)" if self.dry else ""))
        if self.paths.pairs:
            for old, new in self.paths.pairs:
                print(f"  paths: {old} -> {new}")
        for part in (self.claude, self.memory, self.git_settings, self.tools, self.gh_settings,
                     self.repos, self.vscode, self.extras):
            part()
        groups: dict[tuple[str, str], list[str]] = {}
        for what, where, why in self.done:
            groups.setdefault((what, why), []).append(where)
        for (what, why), places in groups.items():
            if len(places) == 1 or what in ("ran", "would run"):
                for place in places:
                    print(f"  {what} {place} ({why})")
            else:
                print(f"  {what} {len(places)} files in {os.path.commonpath(places)} ({why})")
        if not self.done:
            print("  nothing to change: everything is already in place")
        for note in self.manifest.get("notes", []):
            self.todo.append(note)
        if self.todo:
            print("\nStill to do:")
            for line in self.todo:
                print(f"  - {line}")
        if self.dry:
            return 0
        print()
        return check(self.manifest, self.paths)


def merge_settings(current: bytes, old: bytes) -> bytes | None:
    """Joins Claude's settings: the new Mac's values win; lists of permissions are joined."""
    try:
        new, prev = json.loads(current), json.loads(old)
    except ValueError:
        return None
    if not isinstance(new, dict) or not isinstance(prev, dict):
        return None
    for key, value in prev.items():
        if key not in new:
            new[key] = value
        elif key == "permissions" and isinstance(value, dict) and isinstance(new[key], dict):
            for k, v in value.items():
                if isinstance(v, list) and isinstance(new[key].get(k), list):
                    new[key][k] += [x for x in v if x not in new[key][k]]
                else:
                    new[key].setdefault(k, v)
    return (json.dumps(new, indent=2) + "\n").encode()


def open_bundle(where: str | None) -> tuple[Path, Path | None]:
    """The unpacked bundle folder, and a temporary folder to delete afterwards (or None)."""
    here = Path(__file__).resolve().parent
    if where is None:
        if (here / "manifest.json").is_file():
            return here, None
        raise SystemExit("Name the archive: move.py restore ~/Downloads/mac-move-<date>.tar.gz")
    src = Path(where).expanduser()
    if src.is_dir():
        inner = src / BUNDLE if (src / BUNDLE / "manifest.json").is_file() else src
        if not (inner / "manifest.json").is_file():
            raise SystemExit(f"{src} holds no manifest.json")
        return inner, None
    tmp = Path(tempfile.mkdtemp(prefix="mac-move-"))
    with tarfile.open(src, "r:gz") as tar:
        members = []
        for m in tar.getmembers():
            parts = Path(m.name).parts
            if m.name.startswith("/") or ".." in parts or not (m.isfile() or m.isdir()):
                print(f"  skipped {m.name}: not a plain file inside the archive")
                continue
            members.append(m)
        if hasattr(tarfile, "data_filter"):  # Python 3.12, and 3.9.17 on
            tar.extractall(tmp, members=members, filter="data")
        else:
            tar.extractall(tmp, members=members)
    return tmp / BUNDLE, tmp


def restore(args: argparse.Namespace) -> int:
    bundle, tmp = open_bundle(args.bundle)
    try:
        return Restore(bundle, args).run()
    finally:
        if tmp:
            shutil.rmtree(tmp, ignore_errors=True)


# --- Check ------------------------------------------------------------------------------------

def check(manifest: dict | None = None, paths: PathMap | None = None) -> int:
    rows = check_rows(manifest, paths)
    print("Check:")
    for ok, text in rows:
        print(f"  {'ok' if ok else 'NO' if ok is False else '--'}  {text}")
    missing = sum(1 for ok, _ in rows if ok is False)
    print(f"\n{'Everything is in place.' if not missing else f'{missing} to do.'}")
    return 1 if missing else 0


def check_rows(manifest: dict | None = None,
               paths: PathMap | None = None) -> list[tuple[bool | None, str]]:
    home = Path.home()
    rows: list[tuple[bool | None, str]] = []

    def row(ok: bool | None, text: str):  # None: a note, not something to do
        rows.append((ok, text))

    row(has_command_line_tools(), "Apple's command line tools (xcode-select --install)")
    row(bool(which("brew")), "Homebrew")
    for command, formula in COMMANDS.items():
        row(bool(which(command)), f"{command} (brew install {formula})")
    row(run(["/usr/libexec/java_home", "-v", "21"])[0] == 0, "JDK 21 (brew install --cask temurin@21)")
    row(os.path.isdir(CASKS["google-chrome"]), "Google Chrome, for the canvas and motion drawings")
    gh = which("gh")
    row(bool(gh) and run([gh, "auth", "status"])[0] == 0, "gh is signed in (gh auth login)")

    settings = home / ".claude" / "settings.json"
    try:
        data = json.loads(settings.read_text())
        allowed = len(data.get("permissions", {}).get("allow", []))
        row(True, f"Claude's settings ({allowed} allowed commands)")
    except (OSError, ValueError):
        row(False, "Claude's settings: ~/.claude/settings.json is missing or unreadable")

    old_home = manifest["old_home"] if manifest else None
    stale = re.compile(re.escape(old_home) + NAME_ENDS) \
        if old_home and old_home != str(home) else None
    places = {encode(p): p for p in known_paths(home)}
    gone = set()  # projects whose folder was already gone on the old Mac
    for p in (manifest or {}).get("projects", []):
        new = paths.project_name(p["name"], p["path"]) if paths else p["name"]
        if p["path"]:
            places[new] = paths.path(p["path"]) if paths else p["path"]
        if not p.get("exists", True):
            gone.add(new)
    root = home / ".claude" / "projects"
    for memory in sorted(root.glob("*/memory")) if root.is_dir() else []:
        name = memory.parent.name
        where = places.get(name)
        if where and os.path.isdir(where):
            row(True, f"memory for {where}")
        elif name in gone or not manifest:
            row(None, f"memory for {where or name}: no project folder there (kept for later)")
        else:
            row(False, f"memory for {where or name}: no project folder there yet. Clone it "
                       "there, or run restore again with --map OLD=NEW")
        if stale and any(stale.search(f.read_text(errors="replace"))
                         for f in memory.rglob("*.md")):
            row(False, f"memory for {where or name} still names {old_home}")

    for p in (manifest or {}).get("projects", []):
        repo = p.get("repo")
        if not repo:
            continue
        dst = paths.path(p["path"]) if paths else p["path"]
        if not os.path.isdir(os.path.join(dst, ".git")):
            row(False, f"repository {dst}: not cloned")
            continue
        email = git(dst, "config", "user.email")
        want = repo.get("user_email")
        row(not want or email == want, f"repository {dst}: commits as {email or 'nobody'}")
    for rel in (manifest or {}).get("extras", []):
        row((home / rel).exists(), f"folder ~/{rel}")
    leftovers = home / LEFTOVERS
    if leftovers.is_dir():
        count = sum(1 for f in leftovers.rglob("*") if f.is_file())
        row(False, f"~/{LEFTOVERS}: {count} old files that were not put in place; compare "
                   "and delete")
    return rows


def check_command(args: argparse.Namespace) -> int:
    if not args.bundle:
        here = Path(__file__).resolve().parent
        if not (here / "manifest.json").is_file():
            return check()
        args.bundle = str(here)
    bundle, tmp = open_bundle(args.bundle)
    try:
        manifest = json.loads((bundle / "manifest.json").read_text())
        pairs = [parse_map(m, manifest["old_home"], str(Path.home())) for m in (args.map or [])]
        return check(manifest, PathMap(manifest["old_home"], str(Path.home()), pairs))
    finally:
        if tmp:
            shutil.rmtree(tmp, ignore_errors=True)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__.split("\n\n")[0],
                                     formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = parser.add_subparsers(dest="command", required=True)

    p = sub.add_parser("pack", help="on the old Mac: write one archive of everything that moves")
    p.add_argument("--out", help="the archive to write (default ~/Desktop/mac-move-<date>.tar.gz)")
    p.add_argument("--extra", action="append", metavar="FOLDER",
                   help="another folder in the home folder to take along (repeatable)")
    p.add_argument("--transcripts", action="store_true",
                   help="also the old sessions, so /resume can open them (large)")
    p.set_defaults(func=pack)

    for name, func, text in (("restore", restore, "on the new Mac: put everything in its place"),
                             ("check", check_command, "list what is still missing")):
        p = sub.add_parser(name, help=text)
        p.add_argument("bundle", nargs="?", help="the archive, or the folder it was unpacked to")
        p.add_argument("--map", action="append", metavar="OLD=NEW",
                       help="a project that lives somewhere else now, e.g. "
                            "~/dots=~/code/dots (repeatable)")
        if name == "restore":
            p.add_argument("--dry-run", action="store_true", help="say what would change")
            p.add_argument("--no-clone", action="store_true", help="don't clone repositories")
            p.add_argument("--no-tools", action="store_true", help="don't install with Homebrew")
        p.set_defaults(func=func)

    args = parser.parse_args(argv)
    return args.func(args)


if __name__ == "__main__":
    sys.exit(main())
