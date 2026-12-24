# Moving to a new Mac

Most of what a session needs comes back with a clone: `CLAUDE.md`, `.claude/settings.json`, the
docs and the scripts. A few things live only on the Mac: Claude's memory, Claude's settings, and git's
and gh's settings. `move.py` packs them on the old Mac and puts each in its place on the new one.
It covers both game repositories, `dots` (Pinfold and the series) and `Gnome-Grove` (Sixth Stone),
the private sources repository `school25-sources` (CLAUDE.md, "Source files"), and every other
project that has memory.

## In short

1. **Old Mac:** push your work, then `python3 docs/mac/move.py pack`. It writes one archive to the
   Desktop.
2. Carry the archive to the new Mac by AirDrop or a USB stick.
3. **New Mac:** do the manual steps below, then `python3 mac-move/move.py restore`. It ends with a
   check that lists anything still missing.
4. Start a session in each repository and ask what it remembers.

## What moves

| Part | Where it lives | How it comes back |
| --- | --- | --- |
| Claude's memory, one folder per project | `~/.claude/projects/<name>/memory/` | `restore`, under the name of the project's new path, with the old home folder replaced by the new one in the text |
| Claude's settings: allowed commands, model, effort | `~/.claude/settings.json` | `restore`. If the new Mac already has one, the two are joined: the new Mac's values stay and the allowed commands are added |
| Your own Claude files, if any: `CLAUDE.md`, `keybindings.json`, agents, commands, skills | `~/.claude/` | `restore` |
| A repository's own Claude files that git doesn't track: `.claude/settings.local.json`, `CLAUDE.local.md` | in the repository | `restore`, after the clone |
| The repositories | `~/dots`, `~/Gnome-Grove`, and each other project with memory | `restore` clones each from its `origin` and sets the name and email it commits with (the games commit with the GitHub noreply address, as CLAUDE.md asks) |
| git's global settings and ignore list | `~/.gitconfig`, `~/.gitignore_global` | `restore` |
| gh's settings and aliases (not the login) | `~/.config/gh/config.yml` | `restore`. If gh already made its own, the aliases are added to it |
| VS Code's settings, keyboard shortcuts and extensions | `~/Library/Application Support/Code/User/` | `restore` copies the two files if the new Mac has none yet, and installs the missing extensions. VS Code's Settings Sync does the same |
| Both games' picture sheets and sound masters | `~/school25-sources`, a private repository | `restore` clones it. It is private, so sign in with `gh auth login` first (step 4 below) |
| Old sessions, only if you want `/resume` to open them | the rest of `~/.claude/projects/` | `pack --transcripts`. About 1.5 GB |

Any other folder in the home folder moves only if you name it: `pack --extra "<folder>"`. A
source file belongs in `school25-sources`, not in a loose folder.

**Why a memory folder's name matters.** Claude finds a project's memory by the project's path:
every character that is not a letter or a digit becomes `-`, so `/Users/me/dots` reads
`~/.claude/projects/-Users-me-dots/memory/`. A memory folder under any other name is silently
ignored. `restore` names each folder after the project's new path.

## What stays behind

| Part | Why it can stay |
| --- | --- |
| Claude's logs and caches: `history.jsonl`, `sessions`, `session-env`, `shell-snapshots`, `file-history`, `telemetry`, `statsig`, `cache`, `debug`, `backups`, `ide` | Claude makes them again |
| `~/.claude.json` | Claude's own state and the login. You sign in again. If it names MCP servers, `pack` lists them to add again with `claude mcp add` |
| Synced skills, plugins, and the claude.ai connectors (artifacts, Claude Docs, Canva) | They come back when you sign in to the same account. The tracker page and the design canvas live on claude.ai |
| gh's login | It is in the keychain. `gh auth login` makes a new one |
| Old task worktrees in `/private/tmp/` | Each task's branch is on GitHub. `pack` warns about any worktree with uncommitted work |
| Gradle's and Android's caches | The build fetches them again. No Android SDK is needed: app tasks run in CI |
| Signing keys | None are on the Mac. The upload key and its password are in GitHub's Actions secrets, on two USB sticks and in the password manager (`docs/release.md`, Keys and secrets) |

## On the old Mac

1. **Push your work.** A clone on the new Mac has only what is on GitHub. `pack` warns about
   every repository with memory that has uncommitted changes (in any of its worktrees), a branch
   never pushed, a branch with commits not pushed, or a stash.
2. **Pack:**

   ```sh
   python3 docs/mac/move.py pack                 # ~/Desktop/mac-move-<date>.tar.gz
   python3 docs/mac/move.py pack --transcripts   # also the old sessions
   ```

   It prints what it packed and the warnings. Fix the warnings and pack again.
3. **Carry the archive** by AirDrop or a USB stick. It holds your memory and settings, so never
   send it as a public link or put it in a shared folder.

## On the new Mac

These steps need a person. Do them in this order:

1. **Apple's command line tools.** `xcode-select --install`. They bring `git` and `python3`.
2. **Homebrew.** Run the one-line install from [brew.sh](https://brew.sh). It asks for your
   password, then prints two lines that put `brew` on the path: run them.
3. **VS Code and Claude.** Install VS Code and the Claude Code extension, and sign in to Claude
   with the same account.
4. **GitHub.** `brew install gh`, then `gh auth login`: GitHub.com, HTTPS, sign in with the
   browser. Do it before `restore`, so the repositories are cloned with a login that can push.
5. **Restore:**

   ```sh
   cd ~/Downloads && tar xzf mac-move-<date>.tar.gz
   python3 mac-move/move.py restore --dry-run    # what it would do; changes nothing
   python3 mac-move/move.py restore
   ```

   It installs the tools below with Homebrew, clones the repositories and sets their git name and
   email, puts memory and settings in place, copies any `--extra` folders, and ends with the check. It is
   safe to run again: it changes only what is missing. A file that already exists and differs
   stays as it is; the old copy goes to `~/old-mac-leftovers/` for you to compare.
6. **Check** until it says "Everything is in place":

   ```sh
   python3 mac-move/move.py check
   ```

   A `NO` row says what to do. A `--` row is a note: memory of a project whose folder is not on
   this Mac, kept for later.
7. **Try a session** in `~/dots` and in `~/Gnome-Grove`: open the folder in VS Code, start Claude,
   accept "trust this folder", and ask "What do you remember about this project?". The answer
   should name entries of its `MEMORY.md`.
8. **Clean up.** Delete the archive, the unpacked `mac-move` folder and `~/old-mac-leftovers/`.
   Keep the old Mac until a session works in each repository.

### Another user name or folder

`restore` swaps the old home folder for the new one everywhere: memory folder names, paths in the
memory files, Claude's settings and git's settings. For a project that now lives somewhere else,
name it, once for each project:

```sh
python3 mac-move/move.py restore --map ~/dots=~/code/dots --map ~/Gnome-Grove=~/code/Gnome-Grove
```

Give `check` the archive and the same `--map` to check against it.

### Migration Assistant

If Apple's Migration Assistant moved your user folder under the same name, everything above has
moved already. Run only the check, from the clone: `python3 ~/dots/docs/mac/move.py check`.

## Tools

What `restore` installs with Homebrew, and what uses it:

| Tool | Used by |
| --- | --- |
| `gh` | Issues, pull requests and the screenshot runs (CLAUDE.md) |
| `git-lfs` | git's global settings name it |
| `python@3.13` | The docs' scripts. Pillow goes in a venv, as `docs/store/README.md` shows |
| `ffmpeg`, `vorbis-tools` | Music loops and effects (`docs/design/sound/`), motion mock-ups |
| `librsvg` (`rsvg-convert`) | Pictures drawn from SVG (`docs/design/pieces/`, the studio mark) |
| `gitleaks` | The secrets check before a release (`docs/release.md`) |
| `temurin@21` | The JDK for Gradle |
| `google-chrome` | Canvas frames and motion mock-ups (`docs/design/canvas/draw.py`, `docs/design/motion/draw.py`) |

`restore --no-tools` skips this step and `--no-clone` skips the clones.

## Tests

```sh
python3 -m unittest discover -s docs/mac
```

They pack a stand-in home folder and restore it into another one with a different user name,
cloning from a local repository: no network, and nothing in the real home folder changes.
