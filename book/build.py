"""Dựng sách: python3 book/build.py [--book kien-truc|bai-tap] [pdf|epub|html ...].

Bỏ trống định dạng thì dựng cả ba. Bỏ trống --book thì dựng cuốn đầu, "Kiến trúc phần mềm".

Trước khi dựng luôn kiểm tra khuôn chương, link, code trích và sơ đồ. Chỉ muốn kiểm tra thì thêm --check.

Mã thoát: 0 xong, 1 lỗi ở nội dung sách, 2 lỗi công cụ hoặc gõ sai tham số.
"""

import argparse
import sys
from pathlib import Path

from bookkit import workbook
from bookkit.manifest import KINDS, ManifestError, load, unlisted_chapters
from bookkit.prepare import ContentError, prepare
from bookkit.render import FORMATS, RenderError, render
from bookkit.tools import ToolError

HERE = Path(__file__).resolve().parent
MANIFEST = HERE / "book.toml"
OUT = HERE / "build"
FIRST_BOOK = "kien-truc"


def main(arguments: list[str]) -> int:
    parser = argparse.ArgumentParser(description="Dựng sách từ các file .md trong docs/ hoặc bai-tap/.")
    parser.add_argument("formats", nargs="*", choices=FORMATS, default=FORMATS, metavar="pdf|epub|html",
                        help="định dạng cần dựng; bỏ trống thì dựng cả ba")
    parser.add_argument("--book", choices=KINDS, default=FIRST_BOOK, help="cuốn cần dựng; bỏ trống thì dựng cuốn đầu")
    parser.add_argument("--check", action="store_true", help="chỉ kiểm tra bản thảo, không dựng sách")
    options = parser.parse_args(arguments)
    first = options.book == FIRST_BOOK
    manifest = MANIFEST if first else MANIFEST.with_name(f"{options.book}.toml")
    work = OUT / ("work" if first else f"work-{options.book}")
    try:
        book = load(manifest)
        for chapter in unlisted_chapters(book) if first else workbook.unlisted(book):
            print(f"Chú ý: {chapter} chưa có trong {manifest.name} nên không vào sách.", file=sys.stderr)
        sources = prepare(book, work)
        if options.check:
            print("Đã kiểm tra khuôn chương, link, code trích và sơ đồ: không có lỗi.")
            return 0
        for fmt in options.formats:
            print(render(book, sources, fmt, OUT))
    except (ManifestError, ContentError, RenderError) as error:
        print(error, file=sys.stderr)
        return 1
    except ToolError as error:
        print(error, file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
