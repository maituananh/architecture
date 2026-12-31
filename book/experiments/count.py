"""Đếm số file một nhánh thử nghiệm đã đụng tới, ghi một dòng vào book/data/experiments.csv.

Dùng:  python3 book/experiments/count.py <thử nghiệm> <project> <gốc> <nhánh> [--rule-places N] [--note "..."]

Chỉ đếm file nằm trong thư mục của project. File trong src/test là test, mọi file còn lại (code, tài nguyên, file
build) là phần chính. Đổi tên được tính là một file xoá và một file thêm.
"""

import argparse
import csv
import re
import subprocess
from pathlib import Path

COLUMNS = [
    "experiment",
    "project",
    "main_modified",
    "main_added",
    "main_deleted",
    "test_changed",
    "core_changed",
    "rule_places",
    "note",
]

TABLE = Path(__file__).resolve().parent.parent / "data" / "experiments.csv"

# Phần nào tính là lõi, theo plans/ebook/B25-thu-nghiem-jdbc.md.
_CORE = {
    "n-layer": r"src/main/java/com/example/shop/(service|entity)/",
    "clean": r"(entities|use-cases)/src/main/",
    "hexagonal": r"(domain|application)/src/main/",
    "onion": r"(domain-model|domain-service|application-service)/src/main/",
}


def is_core(project, path):
    architecture = project.split("/")[0]
    if architecture not in _CORE:
        raise ValueError(f"Không biết lõi của project {project!r}")
    return re.match(f"{re.escape(project)}/{_CORE[architecture]}", path) is not None


def count(repo, experiment, project, base, branch):
    diff = subprocess.run(
        ["git", "-C", str(repo), "diff", "--name-status", "--no-renames", f"{base}...{branch}", "--", project],
        check=True,
        capture_output=True,
        text=True,
    ).stdout
    row = dict.fromkeys(COLUMNS, 0) | {"experiment": experiment, "project": project, "note": ""}
    kinds = {"M": "main_modified", "A": "main_added", "D": "main_deleted"}
    for line in diff.splitlines():
        status, path = line.split("\t", 1)
        if "/src/test/" in path:
            row["test_changed"] += 1
            continue
        row[kinds[status[0]]] += 1
        row["core_changed"] += is_core(project, path)
    return row


def save(table, row):
    """Chạy lại cùng thử nghiệm và project thì thay dòng cũ."""
    rows = []
    if table.exists():
        with table.open(newline="", encoding="utf-8") as handle:
            rows = list(csv.DictReader(handle))
    key = (row["experiment"], row["project"])
    rows = [old for old in rows if (old["experiment"], old["project"]) != key] + [row]
    rows.sort(key=lambda item: (item["experiment"], item["project"]))
    table.parent.mkdir(parents=True, exist_ok=True)
    with table.open("w", newline="", encoding="utf-8") as handle:
        writer = csv.DictWriter(handle, fieldnames=COLUMNS, lineterminator="\n")
        writer.writeheader()
        writer.writerows(rows)


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    for name in ("experiment", "project", "base", "branch"):
        parser.add_argument(name)
    parser.add_argument("--rule-places", type=int, default=0)
    parser.add_argument("--note", default="")
    args = parser.parse_args()
    row = count(Path.cwd(), args.experiment, args.project, args.base, args.branch)
    row |= {"rule_places": args.rule_places, "note": args.note}
    save(TABLE, row)
    print(",".join(str(row[name]) for name in COLUMNS))


if __name__ == "__main__":
    main()
