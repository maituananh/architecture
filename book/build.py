"""Dựng sách: python3 book/build.py [pdf|epub|html ...]. Bỏ trống thì dựng cả ba.

Mã thoát: 0 xong, 1 lỗi ở nội dung sách, 2 lỗi công cụ hoặc gõ sai tham số.
"""

import argparse
import sys
from pathlib import Path

from bookkit.manifest import ManifestError, load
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
    formats = parser.parse_args(arguments).formats
    try:
        book = load(MANIFEST)
        sources = prepare(book, OUT / "work")
        for fmt in formats:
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
