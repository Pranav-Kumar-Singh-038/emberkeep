#!/usr/bin/env python3
"""Import a full legacy user-data export into Emberkeep offline seed assets.

Unlike the history-only CSV importer, this uses the complete user export so task
schedules (frequency, everyX, repeat, daysOfMonth, weeksOfMonth, startDate),
todos, rewards, profile, stats, items, tags and task history are preserved. The
input is the account export produced by the app this project was forked from.

Usage:
    python3 tools/import_user_data.py legacy-export/user-data.json
    python3 tools/import_user_data.py dummy.json --output-dir /tmp/import-test
"""

from __future__ import annotations

import argparse
import copy
import json
import sys
from collections import Counter
from pathlib import Path
from typing import Any

USER_ID = "MOCK"
DEFAULT_OUTPUT_DIR = Path("emberkeep/src/main/assets/offline")
CATEGORY_ORDER = ("habits", "dailys", "todos", "rewards")
ONLINE_USER_FIELDS = (
    "apiToken",
    "_subSignature",
    "notifications",
    "newMessages",
    "party",
    "guilds",
    "challenges",
    "invitations",
    "pushDevices",
    "webhooks",
    "pinnedItems",
    "unpinnedItems",
    "pinnedItemsOrder",
    "extra",
    "migration",
    "invitesSent",
)


def clean_user(source: dict[str, Any]) -> dict[str, Any]:
    user = copy.deepcopy(source)
    user["_id"] = USER_ID
    user["id"] = USER_ID

    for field in ONLINE_USER_FIELDS:
        user.pop(field, None)

    user["inbox"] = {"newMessages": 0, "optOut": True, "blocks": []}
    user["needsCron"] = False

    preferences = user.setdefault("preferences", {})
    preferences["analyticsConsent"] = False
    preferences.pop("webhooks", None)

    stats = user.setdefault("stats", {})
    level = int(stats.get("lvl") or 1)
    if not stats.get("maxHealth"):
        stats["maxHealth"] = 50
    if not stats.get("maxMP"):
        stats["maxMP"] = max(int(stats.get("mp") or 0), 30 + level * 2)
    if not stats.get("toNextLevel"):
        stats["toNextLevel"] = max(10, level * 20)

    return user


def clean_task(
    source: dict[str, Any],
    category: str,
) -> dict[str, Any]:
    task = copy.deepcopy(source)
    task_id = task.get("_id") or task.get("id")
    if not task_id:
        raise ValueError(f"task in {category} has no id")
    task["_id"] = task_id
    task["id"] = task_id
    task["userId"] = USER_ID
    task.setdefault("type", "habit" if category == "habits" else category[:-1])

    # These are personal tasks; removing social/group links keeps them local.
    for field in ("challenge", "group", "ownerID"):
        task.pop(field, None)

    return task


def build(
    source: dict[str, Any],
) -> tuple[dict[str, Any], list[dict[str, Any]], dict[str, Any]]:
    user = clean_user(source)
    tasks: list[dict[str, Any]] = []
    counts: Counter = Counter()
    frequencies: Counter = Counter()

    source_tasks = source.get("tasks") or {}
    for category in CATEGORY_ORDER:
        for raw in source_tasks.get(category, []):
            task = clean_task(raw, category)
            tasks.append(task)
            counts[task["type"]] += 1
            if task["type"] == "daily":
                frequencies[task.get("frequency") or "unknown"] += 1

    order = user.get("tasksOrder") or {}
    for category in CATEGORY_ORDER:
        order.setdefault(category, [])
    user["tasksOrder"] = order

    return user, tasks, {"counts": counts, "frequencies": frequencies}


def write(
    user: dict[str, Any],
    tasks: list[dict[str, Any]],
    output_dir: Path,
) -> None:
    output_dir.mkdir(parents=True, exist_ok=True)
    (output_dir / "tasks.json").write_text(
        json.dumps(tasks, separators=(",", ":"), ensure_ascii=False),
        encoding="utf-8",
    )
    (output_dir / "user.json").write_text(
        json.dumps(user, separators=(",", ":"), ensure_ascii=False),
        encoding="utf-8",
    )


def validate(
    user: dict[str, Any],
    tasks: list[dict[str, Any]],
) -> None:
    ids = [task["id"] for task in tasks]
    if len(ids) != len(set(ids)):
        raise ValueError("duplicate task ids")
    if not all(task["userId"] == USER_ID for task in tasks):
        raise ValueError("task is not assigned to the local user")
    if not all(task["text"].strip() for task in tasks):
        raise ValueError("task with empty text")
    order_ids = {item for values in user["tasksOrder"].values() for item in values}
    if not order_ids.issubset(set(ids)):
        raise ValueError("tasksOrder references unknown task ids")
    for task in tasks:
        if task["type"] == "daily" and not task.get("frequency"):
            raise ValueError(f"daily {task['id']} has no frequency")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("user_data", type=Path, help="Path to emberkeep-user-data.json")
    parser.add_argument(
        "--output-dir",
        type=Path,
        default=DEFAULT_OUTPUT_DIR,
        help=f"Directory containing user.json/tasks.json (default: {DEFAULT_OUTPUT_DIR})",
    )
    args = parser.parse_args()

    if not args.user_data.is_file():
        print(f"error: file not found: {args.user_data}", file=sys.stderr)
        return 1

    source = json.loads(args.user_data.read_text(encoding="utf-8"))
    user, tasks, summary = build(source)
    validate(user, tasks)
    write(user, tasks, args.output_dir)

    counts = summary["counts"]
    frequencies = summary["frequencies"]
    history_entries = sum(len(task.get("history") or []) for task in tasks)
    print(f"Imported {len(tasks)} tasks for user {USER_ID}")
    print("Types: " + ", ".join(f"{kind}={counts.get(kind, 0)}" for kind in ("habit", "daily", "todo", "reward")))
    print("Daily frequencies: " + ", ".join(f"{name}={count}" for name, count in sorted(frequencies.items())))
    print(f"Task history entries preserved: {history_entries}")
    print(f"Wrote {args.output_dir / 'tasks.json'} and {args.output_dir / 'user.json'}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
