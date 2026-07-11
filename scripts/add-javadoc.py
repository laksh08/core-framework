#!/usr/bin/env python3
"""Adds minimal class-level JavaDoc to Java source files that lack documentation."""

from __future__ import annotations

import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def describe_type(name: str, kind: str) -> str:
    if kind == "interface":
        return f"Contract for {name} implementations."
    if kind == "enum":
        return f"Enumeration type {name}."
    if kind == "record":
        return f"Immutable value object {name}."
    if name.endswith("Test"):
        return f"Unit tests for {name.replace('Test', '')}."
    if name.endswith("IT"):
        return f"Integration tests for {name.replace('IT', '')}."
    return f"Provides {name} capabilities for the enterprise framework."


def process_file(path: Path) -> bool:
    text = path.read_text(encoding="utf-8")
    if "/**" in text:
        return False

    match = re.search(
        r"(?P<annotations>(?:@\w+(?:\([^)]*\))?\s*)*)"
        r"(?P<modifiers>(?:public|protected|private|abstract|static|final|sealed|non-sealed)\s+)*"
        r"(?P<kind>class|interface|enum|record)\s+"
        r"(?P<name>\w+)",
        text,
    )
    if not match:
        return False

    name = match.group("name")
    kind = match.group("kind")
    javadoc = (
        "/**\n"
        f" * {describe_type(name, kind)}\n"
        " */\n"
    )
    insert_at = match.start()
    updated = text[:insert_at] + javadoc + text[insert_at:]
    path.write_text(updated, encoding="utf-8")
    return True


def main() -> None:
    changed = 0
    for java_file in ROOT.rglob("src/main/java/**/*.java"):
        if process_file(java_file):
            changed += 1
    print(f"Added JavaDoc to {changed} files")


if __name__ == "__main__":
    main()
