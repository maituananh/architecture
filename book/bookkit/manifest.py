"""Đọc book.toml hay bai-tap.toml: tên sách, các phần, thứ tự chương."""

import tomllib
from pathlib import Path
from typing import NamedTuple

KINDS = ("kien-truc", "bai-tap")


class Part(NamedTuple):
    title: str
    chapters: tuple[Path, ...]


class Book(NamedTuple):
    title: str
    subtitle: str
    author: str
    lang: str
    repo_url: str | None
    root: Path                # thư mục gốc của repo; đường dẫn chương trong book.toml tính từ đây
    parts: tuple[Part, ...]
    cover_title: str = ""     # bìa viết khác thứ tiếng của sách thì ghi riêng ở đây
    cover_subtitle: str = ""
    # Giá trị mặc định là của cuốn đầu, nên book.toml không phải ghi bốn khoá này.
    output: str = "kien-truc"     # tên file ra
    kind: str = "kien-truc"       # một trong KINDS: dùng bộ kiểm khuôn nào
    cover: str = "cover.typ"      # file trong book/theme/
    toc_depth: int = 3            # mục lục sâu mấy cấp: 1 là phần, 2 là chương, 3 là mục trong chương

    @property
    def full_title(self) -> str:
        return f"{self.title}: {self.subtitle}" if self.subtitle else self.title

    def web_address(self, path: Path) -> str | None:
        """Địa chỉ trên GitHub của một file hay thư mục trong repo, None nếu repo không công khai."""
        if not self.repo_url:
            return None
        kind = "tree" if (self.root / path).is_dir() else "blob"
        return f"{self.repo_url.rstrip('/')}/{kind}/main/{path}"


class ManifestError(Exception):
    """book.toml sai."""


def load(toml: Path) -> Book:
    try:
        data = tomllib.loads(toml.read_text())
    except (OSError, tomllib.TOMLDecodeError) as error:
        raise ManifestError(f"Không đọc được {toml}: {error}") from error

    root = toml.resolve().parents[1]
    try:
        parts = tuple(
            Part(part["title"], tuple(root / chapter for chapter in part["chapters"]))
            for part in data["part"]
        )
        book = Book(data["title"], data["subtitle"], data["author"], data["lang"], data.get("repo_url"), root, parts,
                    data.get("cover_title", ""), data.get("cover_subtitle", ""),
                    **{key: data[key] for key in ("output", "kind", "cover", "toc_depth") if key in data})
    except KeyError as error:
        raise ManifestError(f"{toml} thiếu khoá {error}.") from error

    if book.kind not in KINDS:
        raise ManifestError(f"{toml} ghi kind = {book.kind}, chỉ nhận: {', '.join(KINDS)}.")
    check_chapters(book, toml.name)
    return book


def check_chapters(book: Book, toml: str) -> None:
    seen = set()
    for part in book.parts:
        for chapter in part.chapters:
            name = chapter.relative_to(book.root)
            if not chapter.is_file():
                raise ManifestError(f"{toml} nhắc tới {name} nhưng không có file này.")
            if chapter in seen:
                raise ManifestError(f"{toml} ghi {name} hai lần.")
            seen.add(chapter)


def unlisted_chapters(book: Book) -> list[Path]:
    """File chương (docs/NN-*.md) đã viết mà quên ghi vào book.toml."""
    listed = {chapter for part in book.parts for chapter in part.chapters}
    return [file.relative_to(book.root) for file in sorted((book.root / "docs").glob("[0-9][0-9]-*.md"))
            if file not in listed]
