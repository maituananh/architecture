"""Đổi link trong bản thảo cho hợp với sách, và báo link hỏng.

Bản thảo đọc trên GitHub thì link trỏ tới file. Trong sách không còn file nào: link tới chương phải trỏ tới một mục,
còn link tới code thì chỉ bấm được khi repo công khai.
"""

import os.path
import re
from itertools import groupby
from pathlib import Path
from urllib.parse import unquote

from bookkit.lines import with_code_flag
from bookkit.manifest import Book
from bookkit.problems import Problem

HEADING = re.compile(r"#{1,6}\s+(.*?)\s*$")
# Nhánh đầu là code trong dòng: gặp thì bỏ qua. Nhánh sau là link, chữ của link được chứa code và một cặp [ ].
LINK = re.compile(r"(?P<ticks>`+)(?!`).*?(?<!`)(?P=ticks)(?!`)"
                  r"|(?<!!)\[(?P<label>(?:[^\[\]`]|`[^`]*`|\[[^\[\]]*\])*)\]\((?P<url>[^()\s]+)\)", re.S)
WEB = re.compile(r"[a-z]+:", re.I)


def resolve(md: Path, text: str, book: Book) -> tuple[str, list[Problem]]:
    """Trả về bản đã đổi link và các link hỏng. `md` tính từ thư mục gốc của repo. Số dòng của lời văn giữ nguyên."""
    chapters = {chapter.relative_to(book.root) for part in book.parts for chapter in part.chapters}
    files = []                # file ngoài sách mà chương nhắc tới, theo thứ tự gặp
    problems = []
    result = []
    line = 1

    def replace(match: re.Match) -> str:
        if match["ticks"] or WEB.match(match["url"]):
            return match[0]
        label = match["label"]
        path, _, section = unquote(match["url"]).partition("#")
        target = Path(os.path.normpath(md.parent / path)) if path else md
        here = line + match.string.count("\n", 0, match.start())
        if not (book.root / target).exists():
            problems.append(Problem(md, here, f"link tới {target}, nhưng không có file này"))
        elif target == md or target in chapters:
            content = text if target == md else (book.root / target).read_text()
            if section and section not in anchors(content):
                problems.append(Problem(md, here, f"{target} không có mục #{section}"))
            elif path:
                return f"[{label}]({target}#{section or title_anchor(content)})"
        else:
            if target not in files:
                files.append(target)
            return f"[{label}]({repo_link(book, target)})" if book.repo_url else label
        return match[0]

    for paragraph in paragraphs(text):
        is_code, content = paragraph
        result.append(content if is_code else LINK.sub(replace, content))
        line += content.count("\n")
    return "".join(result) + mentioned(files, book), problems


def paragraphs(text: str) -> list[tuple[bool, str]]:
    """Cắt văn bản thành các đoạn (là code?, nội dung), để một dấu ` lạc không nuốt mất link ở đoạn sau."""
    lines = [(line, is_code, bool(line.strip())) for line, is_code in with_code_flag(text)]
    return [(kind[0], "".join(line for line, *_ in group)) for kind, group in groupby(lines, key=lambda item: item[1:])]


def mentioned(files: list[Path], book: Book) -> str:
    """Mục cuối chương: bản in không bấm được link, nên người đọc cần đường dẫn đầy đủ để tự mở."""
    if not files:
        return ""
    names = [f"`{file}/`" if (book.root / file).is_dir() else f"`{file}`" for file in files]
    if book.repo_url:
        names = [f"[{name}]({repo_link(book, file)})" for name, file in zip(names, files)]
    return ("\n\n## File nhắc tới trong chương {.unlisted .unnumbered}\n\n"
            + "".join(f"- {name}\n" for name in names))


def repo_link(book: Book, target: Path) -> str:
    kind = "tree" if (book.root / target).is_dir() else "blob"
    return f"{book.repo_url.rstrip('/')}/{kind}/main/{target}"


def headings(text: str) -> list[str]:
    return [match[1] for line, is_code in with_code_flag(text) if not is_code and (match := HEADING.match(line))]


def title_anchor(text: str) -> str:
    return slug(headings(text)[0])


def anchors(text: str) -> set[str]:
    """Mã của mọi mục. Mục trùng tên thì thêm -1, -2, như GitHub và Pandoc."""
    count = {}
    result = set()
    for heading in headings(text):
        name = slug(heading)
        result.add(f"{name}-{count[name]}" if name in count else name)
        count[name] = count.get(name, 0) + 1
    return result


def slug(heading: str) -> str:
    """Mã của một mục: chữ thường, bỏ dấu câu, khoảng trắng thành dấu gạch nối."""
    plain = re.sub(r"\[([^\]]*)\]\([^)]*\)", r"\1", heading).lower()
    return re.sub(r"[^\w\- ]", "", plain).replace(" ", "-")
