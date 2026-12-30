"""Từ file gốc trong docs/ tạo bản nháp để đưa cho Pandoc. File gốc không bị sửa."""

import re
from pathlib import Path

from bookkit import code, mermaid
from bookkit.manifest import Book
from bookkit.problems import Problem

FENCE = re.compile(r"\s*(`{3,}|~{3,})(.*)")
HEADING = re.compile(r"#{1,6}\s")


class ContentError(Exception):
    """Bản thảo có chỗ sai, không ra sách."""

    def __init__(self, problems: list[Problem]):
        super().__init__("\n".join(str(problem) for problem in problems))


def prepare(book: Book, work: Path) -> list[Path]:
    """Trả về các bản nháp theo đúng thứ tự trong sách. Mỗi phần có thêm một file chỉ chứa tên phần."""
    sources = []
    problems = []
    for number, part in enumerate(book.parts, start=1):
        sources.append(write(work / f"part-{number}.md", f"# {part.title}\n"))
        for chapter in part.chapters:
            # Giữ nguyên cây thư mục của repo, để link tương đối giữa các chương vẫn đúng.
            name = chapter.relative_to(book.root)
            text, broken = mermaid.replace(name, chapter.read_text(), work / "img")
            problems += broken
            sources.append(write(work / name, shift_headings(code.tidy(text))))
    if problems:
        raise ContentError(problems)
    return sources


def shift_headings(text: str, by: int = 1) -> str:
    """Hạ mọi tiêu đề xuống `by` cấp: trong sách, cấp 1 dành cho tên phần, chương là cấp 2."""
    lines = []
    open_fence = None         # dấu ``` đang mở, None nếu không đứng trong khối code
    for line in text.splitlines(keepends=True):
        fence = FENCE.match(line)
        if open_fence:
            if fence and fence[1].startswith(open_fence) and not fence[2].strip():
                open_fence = None
        elif fence:
            open_fence = fence[1]
        elif HEADING.match(line):
            line = "#" * by + line
        lines.append(line)
    return "".join(lines)


def write(path: Path, text: str) -> Path:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text)
    return path
