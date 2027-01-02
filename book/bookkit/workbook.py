"""Kiểm khuôn của sách bài tập: mỗi đề đủ năm mục và có lời giải cùng tên, mỗi lời giải đủ năm phần, đủ hình, có bảng gọi tên."""

import re
from pathlib import Path
from typing import NamedTuple

from bookkit.manifest import Book
from bookkit.mermaid import DIAGRAM
from bookkit.problems import Problem
from bookkit.structure import Section, inside, list_length, split

PATTERNED_FILE = re.compile(r"bai-tap/(de|giai)/(\d\d)-[^/]*\.md")

TALK, HINTS, GRADING = "Bạn hỏi thêm", "Kẹt thì đọc", "Tự chấm"
EXERCISE_SECTIONS = ("Khách nói", TALK, "Việc của bạn", HINTS, GRADING)
LEAST_TURNS = 12              # sáu câu hỏi, sáu câu trả lời
LIST_LENGTHS = {HINTS: (3, "ý"), GRADING: (5, "câu")}

NAMING = "Phần 3. Gọi tên từng thứ"
SOLUTION_SECTIONS = ("Phần 1. Phân tích yêu cầu", "Phần 2. Vẽ bounded context", NAMING, "Phần 4. Code mô phỏng",
                     "Phần 5. Khác mà vẫn đúng")
LEAST_DIAGRAMS = 3
NAME_COLUMN, REASON_COLUMN = "Là gì", "Vì sao"


class Row(NamedTuple):
    line: int
    cells: list[str]


def check(md: Path, text: str, root: Path) -> list[Problem]:
    """`md` tính từ gốc repo. File không phải đề hay lời giải, như phần mở đầu và "Nhìn lại", thì không theo khuôn nào."""
    file = PATTERNED_FILE.fullmatch(md.as_posix())
    if not file:
        return []
    kind, number = file[1], int(file[2])
    sections = split(text)
    problems = check_exercise(md, number, sections, root) if kind == "de" else check_solution(number, text, sections)
    return sorted(Problem(md, line, message) for line, message in [*problems, *check_link(md, kind, text)])


def check_exercise(md: Path, number: int, sections: list[Section], root: Path) -> list[tuple[int, str]]:
    problems = check_title(sections, f"Bài {number}.") + check_sections(sections, EXERCISE_SECTIONS)
    found = {section.title: section for section in sections if section.level == 2}
    if talk := found.get(TALK):
        problems += check_turns(talk)
    for title, (wanted, unit) in LIST_LENGTHS.items():
        if title in found and (count := list_length(found[title])) != wanted:
            problems.append((found[title].line, f'mục "{title}" có {count} {unit}, cần đúng {wanted} {unit}'))
    solution = Path("bai-tap/giai") / md.name
    if not (root / solution).is_file():
        problems.append((1, f"đề chưa có lời giải: thiếu file {solution}"))
    return problems


def check_solution(number: int, text: str, sections: list[Section]) -> list[tuple[int, str]]:
    problems = check_title(sections, f"Lời giải bài {number}.") + check_sections(sections, SOLUTION_SECTIONS)
    diagrams = len(DIAGRAM.findall(text))
    if diagrams < LEAST_DIAGRAMS:
        problems.append((1, f"lời giải có {diagrams} hình, cần từ {LEAST_DIAGRAMS} hình"))
    for position, section in enumerate(sections):
        if section.level == 2 and section.title == NAMING:
            problems += check_naming(section, [section, *inside(sections, position)])
    return problems


def check_title(sections: list[Section], start: str) -> list[tuple[int, str]]:
    title = next((section for section in sections if section.level == 1), None)
    if title and re.match(re.escape(start) + r"\s+\S", title.title):
        return []
    return [(title.line if title else 1, f'tiêu đề phải có dạng "# {start} Tên bài", số khớp với tên file')]


def check_sections(sections: list[Section], wanted: tuple[str, ...]) -> list[tuple[int, str]]:
    titles = {section.title for section in sections if section.level == 2}
    return [(1, f'thiếu mục "{title}"') for title in wanted if title not in titles]


def check_turns(talk: Section) -> list[tuple[int, str]]:
    """Lời giải chỉ về đề bằng số lượt ("lượt 8"), nên số phải liền nhau từ 1."""
    turns = [row for table in tables(talk.body) for row in table[1:] if row.cells[0].isdigit()]
    for expected, row in enumerate(turns, start=1):
        if int(row.cells[0]) != expected:
            return [(row.line, f"chỗ này phải là lượt {expected}, đang ghi {row.cells[0]}")]
    if len(turns) < LEAST_TURNS:
        return [(talk.line, f'mục "{TALK}" có {len(turns)} lượt đánh số, cần từ {LEAST_TURNS} lượt')]
    return []


def check_naming(part: Section, sections: list[Section]) -> list[tuple[int, str]]:
    naming = [table for section in sections for table in tables(section.body)
              if table[0].cells[0] == NAME_COLUMN and table[0].cells[-1] == REASON_COLUMN]
    if not naming:
        return [(part.line, f'chưa có bảng gọi tên: cột đầu tên "{NAME_COLUMN}", cột cuối tên "{REASON_COLUMN}"')]
    return [(row.line, f'dòng "{row.cells[0]}" để trống cột "{REASON_COLUMN}"')
            for table in naming for row in table[1:] if not row.cells[-1]]


def check_link(md: Path, kind: str, text: str) -> list[tuple[int, str]]:
    other, name = ("giai", "lời giải") if kind == "de" else ("de", "đề")
    target = f"../{other}/{md.name}"
    return [] if f"]({target}" in text else [(1, f"chưa có link tới {name}: {target}")]


def tables(body: list[tuple[int, str]]) -> list[list[Row]]:
    """Các bảng trong một mục. Dòng đầu của mỗi bảng là tên cột; dòng kẻ bị bỏ."""
    result, previous = [], None
    for line, content in body:
        if not content.startswith("|"):
            continue
        row = Row(line, [cell.strip() for cell in content.strip().removeprefix("|").removesuffix("|").split("|")])
        if previous != line - 1:
            result.append([row])
        elif any(set(cell) - set("-: ") for cell in row.cells):
            result[-1].append(row)
        previous = line
    return result


def unlisted(book: Book) -> list[Path]:
    """File trong bai-tap/ đã viết mà quên ghi vào bai-tap.toml."""
    listed = {chapter for part in book.parts for chapter in part.chapters}
    return [file.relative_to(book.root) for file in sorted((book.root / "bai-tap").rglob("*.md")) if file not in listed]
