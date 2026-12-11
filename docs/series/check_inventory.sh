#!/bin/sh
# Checks that docs/series/inventory.md names every part of the repository it must cover: every
# Kotlin source file of engine, cli and app, every resource, source-set and test folder, every
# script, workflow, document folder and top-level file, and every decision record (Pinfold's and
# the series'). With `gh` signed in, it also checks every task merged since 2026-11-21 (the date
# G-30 was first written).
# Run from anywhere in the repository: sh docs/series/check_inventory.sh
# Prints each part that is missing and exits 1 if there is one.

cd "$(git rev-parse --show-toplevel)" || exit 1
page=docs/series/inventory.md
missing=0

check() { # $1: a name that must appear in the page in backticks, as itself or as a path's end
    if ! grep -qF -- "$1\`" "$page"; then
        echo "missing: $2 ($1)"
        missing=1
    fi
}

for f in $(find engine/src/main cli/src/main app/src/main app/src/debug app/src/release -name '*.kt' | sort); do
    check "\`$(basename "$f")" "$f"
done
for d in engine/src/main/resources/* app/src/main/res/* app/src/main/assets/*; do
    check "$(basename "$d")" "$d"
done
for d in engine/src/* cli/src/* app/src/* app/src/test/*; do
    case "$(basename "$d")" in main|debug|release|kotlin|resources) continue ;; esac
    check "$d" "$d"
done
for f in .github/* .github/workflows/* .github/scripts/* docs/* docs/design/* site; do
    check "$(basename "$f")" "$f"
done
for f in $(git ls-files | cut -d/ -f1 | sort -u); do
    check "$f" "top-level $f"
done
for f in docs/decisions/*.md docs/series/decisions/*.md; do
    check "\`$(basename "$f" .md)" "$f"
done

if command -v gh >/dev/null 2>&1 && gh auth status >/dev/null 2>&1; then
    for id in $(gh pr list --state merged --search "merged:2026-11-21..2026-12-07" --limit 500 \
            --json title -q '.[].title' | grep -oE '^[A-Z]-[0-9]+' | sort -u); do
        grep -qE "(^|[^A-Z0-9-])$id([^0-9]|\$)" "$page" || { echo "missing: task $id, merged since 2026-11-21"; missing=1; }
    done
else
    echo "gh is not signed in: merged tasks not checked"
fi

[ "$missing" = 0 ] && echo "inventory.md names every part"
exit "$missing"
