"""Kiểm tra một chương có đủ khuôn không: đủ mục, đủ bài tập, và khái niệm nào cũng nói cả được lẫn mất.

Kiểm tra cả sách có bỏ sót gì so với kế hoạch không: case D, khái niệm cần một mục, khái niệm cần code mẫu.
"""

import re
from pathlib import Path
from typing import NamedTuple

from bookkit.lines import with_code_flag
from bookkit.mermaid import DIAGRAM
from bookkit.problems import Problem

CHAPTER_SECTIONS = ("Mục tiêu", "Lỗi hay gặp", "Bài tập", "Tự kiểm tra")
CONCEPT_SECTIONS = ("Chuyện hỏng", "Vì sao nó ra đời", "Nó là gì", "Đừng nhầm với", "Trước và sau", "Được gì, mất gì",
                    "Khi nào dùng, khi nào thừa")       # "Thử phá" không bắt buộc: có khái niệm không thử phá được
LEAST_EXERCISES = 3
QUESTIONS = 5

NUMBERED_FILE = re.compile(r"docs/(\d\d)-[^/]*\.md")
HEADING = re.compile(r"(#{1,6})\s+(?:\d[\d.]*\s+)?(.*?)\s*$")       # bỏ số thứ tự: "## 2. Invariant" là "Invariant"
CONCEPT = re.compile(r"\s*<!--\s*khái niệm:\s*(.+?)\s*-->\s*$")
LIST_ITEM = re.compile(r"\d+\.\s")

PLAN_FILE = Path("PLAN.md")                  # mục 8: khái niệm, mục 9: case D
BOOK_PLAN = Path("plans/ebook.md")           # mục 4: khái niệm phải có một mục đủ khuôn trong chương
CONCEPT_MAP = Path("docs/concept-map.md")
CASE = re.compile(r"\bD(\d+)\b")
CHAPTER_SECTION_LINK = re.compile(r"\]\(\d\d-[^)#]+\.md#[^)]+\)")


class Section(NamedTuple):
    line: int
    level: int
    title: str
    body: list[tuple[int, str]]      # các dòng lời văn (số dòng, nội dung) cho tới tiêu đề tiếp theo


def is_numbered_chapter(md: Path) -> bool:
    return bool(NUMBERED_FILE.fullmatch(md.as_posix()))


def check(md: Path, text: str, answers: str) -> list[Problem]:
    """`md` là đường dẫn dạng docs/NN-ten.md tính từ gốc repo, `answers` là nội dung phụ lục đáp án."""
    sections = split(text)
    problems = [Problem(md, line, message)
                for line, message in [*check_chapter(sections), *check_concepts(sections)]]
    if not DIAGRAM.search(text):
        problems.append(Problem(md, 1, "chương chưa có sơ đồ nào"))
    number = int(NUMBERED_FILE.fullmatch(md.as_posix())[1])
    if f"Chương {number}" not in [section.title for section in split(answers)]:
        problems.append(Problem(md, 1, f'phụ lục đáp án chưa có mục "Chương {number}"'))
    return sorted(problems)


def check_chapter(sections: list[Section]) -> list[tuple[int, str]]:
    found = {section.title: section for section in sections if section.level == 2}
    problems = [(1, f'thiếu mục "{title}"') for title in CHAPTER_SECTIONS if title not in found]
    if exercises := found.get("Bài tập"):
        count = list_length(exercises)
        if count < LEAST_EXERCISES:
            problems.append((exercises.line, f'mục "Bài tập" có {count} bài, cần từ {LEAST_EXERCISES} bài'))
    if questions := found.get("Tự kiểm tra"):
        count = list_length(questions)
        if count != QUESTIONS:
            problems.append((questions.line, f'mục "Tự kiểm tra" có {count} câu, cần đúng {QUESTIONS} câu'))
    return problems


def check_concepts(sections: list[Section]) -> list[tuple[int, str]]:
    problems = []
    for position, section in enumerate(sections):
        markers = [(place, line, match[1]) for place, (line, content) in enumerate(filled(section.body))
                   if (match := CONCEPT.match(content))]
        for place, line, name in markers:
            if place > 0:
                problems.append((line, f"dòng đánh dấu khái niệm {name} phải nằm ngay dưới tiêu đề"))
                continue
            parts = {part.title for part in inside(sections, position)}
            problems += [(line, f'khái niệm {name} thiếu mục "{title}"')
                         for title in CONCEPT_SECTIONS if title not in parts]
    return problems


def split(text: str) -> list[Section]:
    """Cắt văn bản theo tiêu đề. Khối code bị bỏ qua, nên dấu # hay số thứ tự trong code không gây nhầm."""
    sections = []
    for line, (content, is_code) in enumerate(with_code_flag(text), start=1):
        if is_code:
            continue
        if heading := HEADING.match(content):
            sections.append(Section(line, len(heading[1]), heading[2], []))
        elif sections:
            sections[-1].body.append((line, content))
    return sections


def inside(sections: list[Section], position: int) -> list[Section]:
    """Các mục con của mục ở vị trí này."""
    children = []
    for section in sections[position + 1:]:
        if section.level <= sections[position].level:
            break
        children.append(section)
    return children


def filled(body: list[tuple[int, str]]) -> list[tuple[int, str]]:
    return [(line, content) for line, content in body if content.strip()]


def list_length(section: Section) -> int:
    return sum(1 for _, content in section.body if LIST_ITEM.match(content))


class Row(NamedTuple):
    line: int
    head: str                # tên cột đầu của bảng
    cells: list[str]


def check_coverage(plan: str, book_plan: str, concept_map: str, chapters: dict[Path, str]) -> list[Problem]:
    """`chapters` là các chương đánh số. Ba bảng kế hoạch đọc không ra dòng nào thì cũng là lỗi."""
    map_rows = rows(concept_map.splitlines())
    return (check_cases(plan, map_rows)
            + check_sections(book_plan, chapters)
            + check_samples(plan, map_rows))


def check_cases(plan: str, map_rows: list[Row]) -> list[Problem]:
    """Mã D nào từ D1 tới mã lớn nhất cũng có một dòng trong bản đồ, trỏ tới một mục của một chương."""
    last = max((int(number) for _, line in part(plan, 9) for number in CASE.findall(line)), default=0)
    if not last:
        return [Problem(PLAN_FILE, 1, "không đọc được mã D nào ở mục 9")]
    covered = {row.cells[0] for row in map_rows if row.head == "Mã" and CHAPTER_SECTION_LINK.search(row.cells[-1])}
    return [Problem(CONCEPT_MAP, 1, f"D{number} chưa có dòng nào trỏ tới một mục của chương")
            for number in range(1, last + 1) if f"D{number}" not in covered]


def check_sections(book_plan: str, chapters: dict[Path, str]) -> list[Problem]:
    """Khái niệm nào ở bảng của kế hoạch sách cũng có một mục đánh dấu, cùng tên."""
    concepts = [row for row in rows_in(book_plan, 4) if row.head == "Khái niệm"]
    if not concepts:
        return [Problem(BOOK_PLAN, 1, "không đọc được bảng khái niệm nào ở mục 4")]
    marked = {match[1].casefold() for text in chapters.values()
              for section in split(text) for _, content in section.body if (match := CONCEPT.match(content))}
    return [Problem(BOOK_PLAN, row.line, f"khái niệm {row.cells[0]} chưa có mục nào đánh dấu trong các chương")
            for row in concepts if row.cells[0].casefold() not in marked]


def check_samples(plan: str, map_rows: list[Row]) -> list[Problem]:
    """Khái niệm mức Code của kế hoạch nào cũng có một dòng trong bản đồ khái niệm."""
    concepts = [row for row in rows_in(plan, 8) if row.head == "Khái niệm" and "Code" in row.cells]
    if not concepts:
        return [Problem(PLAN_FILE, 1, "không đọc được khái niệm mức Code nào ở mục 8")]
    known = {name for row in map_rows if row.head == "Khái niệm" for name in names(row.cells[0])}
    return [Problem(PLAN_FILE, row.line, f"khái niệm {row.cells[0]} mức Code chưa có dòng trong {CONCEPT_MAP}")
            for row in concepts if row.cells[0].casefold() not in known]


def names(cell: str) -> set[str]:
    """Các tên một ô chấp nhận: cả ô, phần trước ngoặc, phần trong ngoặc."""
    parts = {cell}
    if note := re.fullmatch(r"(.+?)\s*\((.+)\)", cell):
        parts |= {note[1], note[2]}
    return {name.casefold() for name in parts}


def part(text: str, number: int) -> list[tuple[int, str]]:
    """Các dòng của mục "## number." kèm số dòng."""
    result, inside_part = [], False
    for line, content in enumerate(text.splitlines(), start=1):
        if content.startswith("## "):
            inside_part = content.startswith(f"## {number}.")
        elif inside_part:
            result.append((line, content))
    return result


def rows_in(text: str, number: int) -> list[Row]:
    wanted = dict(part(text, number))
    # Giữ nguyên số dòng: dòng ngoài mục cần đọc thành dòng trống.
    return rows([wanted.get(line, "") for line in range(1, len(text.splitlines()) + 1)])


def rows(lines: list[str]) -> list[Row]:
    """Mọi dòng của mọi bảng Markdown, bỏ dòng tiêu đề và dòng kẻ."""
    result, head = [], None
    for line, content in enumerate(lines, start=1):
        if not content.startswith("|"):
            head = None
            continue
        cells = [cell.strip() for cell in content.strip().strip("|").split("|")]
        if head is None:
            head = cells[0]
        elif set(cells[0]) - set("-: "):
            result.append(Row(line, head, cells))
    return result
