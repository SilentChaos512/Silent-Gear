#!/usr/bin/env python3
"""Fill in the "Latest release" column of the version table on docs/wiki/Home.md.

For each row of the table, reads CHANGELOG.md on that row's branch and takes the first
section heading that has a date, such as "## [26.4-4.5.1] - 2026-12-16". "Unreleased"
sections are skipped, because the publish workflow refuses to upload a version whose
heading still says Unreleased. Rows whose branch or changelog can't be read keep their
current text.

    python3 docs/scripts/update_version_table.py           # update Home.md
    python3 docs/scripts/update_version_table.py --check   # exit 1 if Home.md is out of date
    python3 docs/scripts/update_version_table.py --fetch   # fetch each branch first (CI)

Branches are read from origin/<branch>, or from the local branch if there is no remote one.
Uses git and the Python standard library only.
"""

import argparse
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
HOME = ROOT / "docs/wiki/Home.md"

# "## [26.4-4.5.1] - 2026-12-16" or "## [3.2.6] - 2023-06-09"
DATED_HEADING = re.compile(r"^## \[(?P<name>[^\]]+)\]\s*-\s*(?P<date>\d{4}-\d{2}-\d{2})", re.MULTILINE)


def git(*args):
    return subprocess.run(["git", "-C", str(ROOT), *args], capture_output=True, text=True)


def read_changelog(branch, fetch):
    if fetch:
        git("fetch", "--quiet", "--depth=1", "--no-tags", "origin", f"+refs/heads/{branch}:refs/remotes/origin/{branch}")
    for ref in (f"origin/{branch}", branch):
        result = git("show", f"{ref}:CHANGELOG.md")
        if result.returncode == 0:
            return result.stdout
    return None


def latest_release(changelog):
    match = DATED_HEADING.search(changelog)
    if not match:
        return None
    name = match.group("name")
    # "26.4-4.5.1" -> "4.5.1"; older changelogs use the mod version alone
    version = name.split("-", 1)[1] if "-" in name else name
    return f"{version} ({match.group('date')})"


def update_table(text, fetch):
    lines = text.split("\n")
    header = next((i for i, line in enumerate(lines) if line.startswith("| Silent Gear |")), None)
    if header is None:
        sys.exit("Home.md has no version table (a row starting with '| Silent Gear |').")
    columns = [c.strip() for c in lines[header].strip("|").split("|")]
    branch_col = columns.index("Branch")
    release_col = columns.index("Latest release")
    changed = []
    i = header + 2  # skip the header and the | --- | row
    while i < len(lines) and lines[i].startswith("|"):
        cells = [c.strip() for c in lines[i].strip().strip("|").split("|")]
        branch = cells[branch_col].strip("`")
        changelog = read_changelog(branch, fetch)
        release = latest_release(changelog) if changelog else None
        if release is None:
            print(f"warning: no dated changelog section found on {branch}; row left as is", file=sys.stderr)
        elif release != cells[release_col]:
            changed.append(f"{branch}: {cells[release_col]} -> {release}")
            cells[release_col] = release
            lines[i] = "| " + " | ".join(cells) + " |"
        i += 1
    return "\n".join(lines), changed


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--check", action="store_true", help="exit 1 if Home.md is out of date instead of writing it")
    parser.add_argument("--fetch", action="store_true", help="fetch each branch from origin first")
    args = parser.parse_args()
    current = HOME.read_text(encoding="utf-8")
    page, changed = update_table(current, args.fetch)
    for line in changed:
        print(line)
    if args.check:
        if changed:
            print(f"{HOME.relative_to(ROOT)} is out of date. Run docs/scripts/update_version_table.py.")
            sys.exit(1)
        print(f"{HOME.relative_to(ROOT)} is up to date.")
        return
    if changed:
        HOME.write_text(page, encoding="utf-8")
        print(f"Updated {len(changed)} row(s) in {HOME.relative_to(ROOT)}")
    else:
        print(f"{HOME.relative_to(ROOT)} is up to date.")


if __name__ == "__main__":
    main()
