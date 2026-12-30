"""Dựng sách: python3 book/build.py [pdf|epub|html ...]. Bỏ trống thì dựng cả ba.

Trước khi dựng luôn kiểm tra khuôn chương, link, code trích và sơ đồ. Chỉ muốn kiểm tra thì thêm --check.

Mã thoát: 0 xong, 1 lỗi ở nội dung sách, 2 lỗi công cụ hoặc gõ sai tham số.
"""

import argparse
import sys
from pathlib import Path

from bookkit.manifest import ManifestError, load, unlisted_chapters
from bookkit.prepare import ContentError, prepare
from bookkit.render import FORMATS, RenderError, render
from bookkit.tools import ToolError

HERE = Path(__file__).resolve().parent
MANIFEST = HERE / "book.toml"
OUT = HERE / "build"


def main(arguments: list[str]) -> int:
    parser = argparse.ArgumentParser(description="Dựng sách từ các file .md trong docs/.")
    parser.add_argument("formats", nargs="*", choices=FORMATS, default=FORMATS, metavar="pdf|epub|html",
                        help="định dạng cần dựng; bỏ trống thì dựng cả ba")
    parser.add_argument("--check", action="store_true", help="chỉ kiểm tra bản thảo, không dựng sách")
    options = parser.parse_args(arguments)
    try:
        book = load(MANIFEST)
        for chapter in unlisted_chapters(book):
            print(f"Chú ý: {chapter} chưa có trong book.toml nên không vào sách.", file=sys.stderr)
        sources = prepare(book, OUT / "work")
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
