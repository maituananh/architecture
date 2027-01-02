"""Từ file gốc trong docs/ hay bai-tap/ tạo bản nháp để đưa cho Pandoc. File gốc không bị sửa."""

import re
from pathlib import Path

from bookkit import code, links, mermaid, snippets, structure, workbook
from bookkit.lines import with_code_flag
from bookkit.manifest import Book
from bookkit.problems import Problem

HEADING = re.compile(r"#{1,6}\s")
ANSWERS = "docs/phu-luc-dap-an.md"


class ContentError(Exception):
    """Bản thảo có chỗ sai, không ra sách."""

    def __init__(self, problems: list[Problem]):
        super().__init__("\n".join(str(problem) for problem in problems))


def prepare(book: Book, work: Path) -> list[Path]:
    """Trả về các bản nháp theo đúng thứ tự trong sách. Mỗi phần có thêm một file chỉ chứa tên phần."""
    sources = []
    problems = []
    numbered = {}
    answers = book.root / ANSWERS
    answers_text = answers.read_text() if answers.is_file() else ""
    for number, part in enumerate(book.parts, start=1):
        sources.append(write(work / f"part-{number}.md", f"# {part.title}\n"))
        for chapter in part.chapters:
            # Giữ nguyên cây thư mục của repo, để link tương đối giữa các chương vẫn đúng.
            name = chapter.relative_to(book.root)
            original = chapter.read_text()
            if structure.is_numbered_chapter(name):
                numbered[name] = original
            bad_structure = check_pattern(book, name, original, answers_text)
            bad_code = snippets.check(name, original, book.root)
            text, bad_links = links.resolve(name, original, book)
            text, bad_diagrams = mermaid.replace(name, text, work / "img")
            mistakes = sorted(bad_structure + bad_code + bad_links + bad_diagrams)
            problems += mistakes
            if not mistakes:
                sources.append(write(work / name, shift_headings(code.tidy(text, book))))
    if book.kind == "kien-truc":
        problems += coverage(book, numbered)
    if problems:
        raise ContentError(problems)
    return sources


def check_pattern(book: Book, name: Path, text: str, answers: str) -> list[Problem]:
    """Mỗi cuốn một khuôn. File không phải chương, đề hay lời giải thì không theo khuôn nào."""
    if book.kind == "bai-tap":
        return workbook.check(name, text, book.root)
    return structure.check(name, text, answers) if structure.is_numbered_chapter(name) else []


def coverage(book: Book, chapters: dict[Path, str]) -> list[Problem]:
    """So cả sách với kế hoạch. Sách không có kế hoạch, như các sách dựng thử trong test, thì không có gì để so."""
    wanted = [book.root / path for path in (structure.PLAN_FILE, structure.BOOK_PLAN, structure.CONCEPT_MAP)]
    if not all(path.is_file() for path in wanted):
        return []
    return structure.check_coverage(*(path.read_text() for path in wanted), chapters)


def shift_headings(text: str, by: int = 1) -> str:
    """Hạ mọi tiêu đề xuống `by` cấp: trong sách, cấp 1 dành cho tên phần, chương là cấp 2."""
    return "".join("#" * by + line if not is_code and HEADING.match(line) else line
                   for line, is_code in with_code_flag(text))


def write(path: Path, text: str) -> Path:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(text)
    return path
