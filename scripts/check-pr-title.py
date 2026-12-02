#!/usr/bin/env python3
"""Check a pull request title against the commit format of AGENTS.md (section 5).

With squash merge the title becomes the commit subject, and git-cliff sorts the changelog by its
leading emoji. The allowed emojis are read from the commit_parsers of cliff.toml, so the two cannot
drift apart: every emoji that has a changelog section, except the skipped release emoji.

Usage: PR_TITLE="..." scripts/check-pr-title.py   (the title is read from the environment so that
it is never interpolated into a shell command)
"""

import os
import re
import sys
import tomllib
from pathlib import Path

MAX_LENGTH = 72
CLIFF = Path(__file__).resolve().parent.parent / "cliff.toml"


def allowed_emojis():
    with open(CLIFF, "rb") as file:
        parsers = tomllib.load(file)["git"]["commit_parsers"]
    emojis = []
    for parser in parsers:
        pattern = parser.get("message", "")
        group = parser.get("group", "")
        # Only "^<emoji>" patterns with a real section (not skipped, not "Other changes").
        if parser.get("skip") or "Other changes" in group or not pattern.startswith("^"):
            continue
        prefix = pattern[1:]
        if prefix and not prefix[0].isascii():
            emojis.append(prefix)
    return emojis


def check(title, emojis):
    """Return (errors, warnings) for the title."""
    errors, warnings = [], []
    emoji = next((e for e in emojis if title.startswith(e)), None)
    if emoji is None:
        errors.append("The title must start with one of these emojis: " + " ".join(emojis))
        return errors, warnings
    summary = title[len(emoji):]
    if not summary.startswith(" ") or summary.startswith("  ") or not summary.strip():
        errors.append("Put exactly one space between the emoji and the summary.")
    summary = summary.strip()
    if re.match(r"^[a-z]+(\([^)]*\))?!?:", summary):
        errors.append("Do not add a 'feat:' or 'fix:' style prefix: the emoji is the type.")
    if summary.endswith("."):
        errors.append("Remove the period at the end of the title.")
    if len(title) > MAX_LENGTH:
        warnings.append(f"The title has {len(title)} characters; keep it under about {MAX_LENGTH}.")
    return errors, warnings


def main():
    sys.stdout.reconfigure(encoding="utf-8")  # emojis on a Windows console
    title = os.environ.get("PR_TITLE", "")
    errors, warnings = check(title, allowed_emojis())
    for warning in warnings:
        print(f"::warning title=Pull request title::{warning}")
    for error in errors:
        print(f"::error title=Pull request title::{error}")
    if errors:
        print('Expected format: "{emoji} {Imperative summary}", e.g. "✨ Add aurochs milk yield per tier".')
        print("See AGENTS.md, section 5.")
        return 1
    print(f"Title OK: {title}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
