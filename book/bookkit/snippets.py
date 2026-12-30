"""So code trích trong bản thảo với file thật trong repo, để sách không lệch khi code đổi."""

import re
from collections.abc import Iterator
from pathlib import Path
from typing import NamedTuple

from bookkit.code import MARKER
from bookkit.problems import Problem

BLOCK = re.compile(r"^[ \t]*(?P<fence>`{3,}+|~{3,}+)[ \t]*(?P<language>\w*)[^\n]*\n"
                   r"(?P<body>.*?)^[ \t]*(?P=fence)[`~]*[ \t]*$", re.S | re.M)
NEEDS_MARKER = {"java", "kotlin", "sql"}
HOW_TO_MARK = "<!-- trích: đường/dẫn/File.java -->, <!-- nguồn ngoài: dự-án đường/dẫn --> hoặc <!-- minh hoạ -->"


class Quoted(NamedTuple):
    offset: int               # dòng thứ mấy trong khối code, tính từ 0
    text: str
    whole: bool               # False nếu phần sau của dòng đã lược bớt

    def matches(self, line: str) -> bool:
        return line == self.text if self.whole else line.startswith(self.text)


def check(md: Path, text: str, root: Path) -> list[Problem]:
    problems = []
    for block in BLOCK.finditer(text):
        line = text.count("\n", 0, block.start()) + 1
        above = text[:block.start()].splitlines()
        while above and not above[-1].strip():
            above.pop()
        marker = MARKER.match(above[-1]) if above else None
        if not marker:
            if block["language"] in NEEDS_MARKER:
                problems.append(Problem(md, line, f"khối code thiếu dòng đánh dấu ngay trên nó: {HOW_TO_MARK}"))
        elif len(above) != line - 1:
            problems.append(Problem(md, len(above), "dòng đánh dấu phải đứng ngay trên khối code, không cách dòng"))
        elif mistake := bad_marker(marker[2], marker[3], root):
            problems.append(Problem(md, line - 1, mistake))
        elif marker[2] == "trích":
            source = root / marker[3]
            if wrong := first_difference(block["body"], source.read_text()):
                problems.append(Problem(md, line + 1 + wrong.offset,
                                        f"{source.name} không có dòng này ở vị trí này: {wrong.text}"
                                        " (lược bớt code thì phải có dòng // ...)"))
    return problems


def bad_marker(kind: str, target: str | None, root: Path) -> str | None:
    if kind == "minh hoạ":
        return None
    if not target or kind == "nguồn ngoài" and " " not in target:
        return f"dòng đánh dấu thiếu đường dẫn. Ba cách viết: {HOW_TO_MARK}"
    if kind == "trích" and not (root / target).is_file():
        return f"trích từ {target}, nhưng không có file này"
    return None


def first_difference(quote: str, source: str) -> Quoted | None:
    """Dòng trích đầu tiên không khớp. Thụt lề và dòng trống không tính là khác."""
    lines = [line.strip() for line in source.splitlines() if line.strip()]
    position = 0
    for run in runs(quote):
        longest = 0           # khớp được nhiều nhất mấy dòng, để chỉ đúng dòng sai
        for start in range(position, len(lines) + 1):
            matched = 0
            while matched < len(run) and start + matched < len(lines) and run[matched].matches(lines[start + matched]):
                matched += 1
            if matched == len(run):
                position = start + matched
                break
            longest = max(longest, matched)
        else:
            return run[longest]
    return None


def runs(quote: str) -> Iterator[list[Quoted]]:
    """Cắt đoạn trích ở những chỗ báo lược bớt. Trong mỗi đoạn nhỏ, các dòng phải liền nhau như trong file."""
    run = []
    for offset, line in enumerate(quote.splitlines()):
        kept, elided, _ = line.strip().partition("/* ...")
        if line.strip().startswith("// ...") or elided:
            if elided:
                run.append(Quoted(offset, kept.rstrip(), whole=False))
            if run:
                yield run
            run = []
        elif kept:
            run.append(Quoted(offset, kept, whole=True))
    if run:
        yield run
