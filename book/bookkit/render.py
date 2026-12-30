"""Gọi Pandoc (và Typst cho PDF) để biến các bản nháp thành sách."""

import subprocess
import sys
from pathlib import Path

from bookkit import tools
from bookkit.manifest import Book

FORMATS = ("pdf", "epub", "html")
THEME = Path(__file__).resolve().parents[1] / "theme"


class RenderError(Exception):
    """Pandoc hoặc Typst không dựng được từ nội dung này."""


def render(book: Book, sources: list[Path], fmt: str, out: Path) -> Path:
    """Dựng một định dạng vào thư mục `out`, trả về file đã tạo."""
    # Bản nháp đầu tiên luôn là tên phần, nằm ngay ở gốc thư mục nháp. Pandoc chạy từ đó và nhận đường dẫn
    # tương đối, vì nó dùng đường dẫn để đặt mã cho từng mục. Đưa đường dẫn tuyệt đối thì tên thư mục trên
    # máy dựng sách sẽ lọt vào sách.
    work = sources[0].parent
    out.mkdir(parents=True, exist_ok=True)
    target = out.resolve() / f"kien-truc.{fmt}"
    command = [
        tools.ensure("pandoc"),
        *[source.relative_to(work) for source in sources],
        "--from=gfm+attributes+implicit_figures",
        "--file-scope",       # hai chương cùng có mục "Mục tiêu" thì mã của hai mục vẫn khác nhau
        "--toc",
        f"--lua-filter={THEME / 'book.lua'}",
        *metadata(book),
        *format_options(fmt),
        f"--output={target}",
    ]
    result = subprocess.run(command, cwd=work, capture_output=True, text=True)
    if result.returncode != 0:
        raise RenderError(f"Không dựng được {fmt}:\n{result.stderr}")
    if result.stderr:
        print(result.stderr, end="", file=sys.stderr)
    return target


def metadata(book: Book) -> list[str]:
    values = {
        "title": book.title,
        "subtitle": book.subtitle,
        "author": book.author,
        "lang": book.lang,
        "toc-title": "Mục lục",
    }
    return [f"--metadata={key}={value}" for key, value in values.items() if value]


def format_options(fmt: str) -> list[str]:
    match fmt:
        case "pdf":
            return [
                f"--pdf-engine={tools.ensure('typst')}",
                "--pdf-engine-opt=--root=/",      # Pandoc để hình ở thư mục tạm, ngoài thư mục nháp
                "--variable=papersize=a4",
                '--variable-json=margin:{"x": "2.2cm", "y": "2.3cm"}',
                "--variable=mainfont=Noto Serif",
                "--variable=codefont=Noto Sans Mono",
                f"--include-in-header={THEME / 'book.typ'}",
            ]
        case "epub":
            return ["--split-level=2", f"--include-in-header={THEME / 'head.html'}"]      # mỗi chương một trang
        case "html":
            return ["--standalone", "--embed-resources", f"--include-in-header={THEME / 'head.html'}"]
        case _:
            raise ValueError(f"Không có định dạng {fmt}")
