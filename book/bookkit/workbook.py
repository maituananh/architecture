"""Kiểm khuôn của sách bài tập: mỗi đề đủ năm mục và có lời giải cùng tên, mỗi lời giải đủ năm phần, đủ hình, có bảng gọi tên."""

from pathlib import Path

from bookkit.manifest import Book


def unlisted(book: Book) -> list[Path]:
    """File trong bai-tap/ đã viết mà quên ghi vào bai-tap.toml."""
    listed = {chapter for part in book.parts for chapter in part.chapters}
    return [file.relative_to(book.root) for file in sorted((book.root / "bai-tap").rglob("*.md")) if file not in listed]
