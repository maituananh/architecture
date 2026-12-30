"""Kiểm tra một chương có đủ khuôn không: đủ mục, đủ bài tập, và khái niệm nào cũng nói cả được lẫn mất."""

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
