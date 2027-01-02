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
    target = out.resolve() / f"{book.output}.{fmt}"
    command = [
        tools.ensure("pandoc"),
        *[source.relative_to(work) for source in sources],
        "--from=gfm+attributes+implicit_figures",
        "--file-scope",       # hai chương cùng có mục "Mục tiêu" thì mã của hai mục vẫn khác nhau
        "--toc",
        f"--toc-depth={book.toc_depth}",
        f"--lua-filter={THEME / 'book.lua'}",
        f"--syntax-definition={THEME / 'javadoc.xml'}",
        *metadata(book),
        *format_options(book, fmt, work),
        f"--output={target}",
    ]
    result = subprocess.run(command, cwd=work, capture_output=True, text=True)
    if result.returncode != 0:
        raise RenderError(f"Không dựng được {fmt}:\n{result.stderr}")
    if result.stderr:
        print(result.stderr, end="", file=sys.stderr)
    return target


def metadata(book: Book) -> list[str]:
    values = {"title": book.full_title, "author": book.author, "lang": book.lang, "toc-title": "Mục lục"}
    return [f"--metadata={key}={value}" for key, value in values.items() if value]


def format_options(book: Book, fmt: str, work: Path) -> list[str]:
    match fmt:
        case "pdf":
            return [
                f"--pdf-engine={tools.ensure('typst')}",
                "--pdf-engine-opt=--root=/",      # Pandoc để hình ở thư mục tạm, ngoài thư mục nháp
                *[f"--pdf-engine-opt={option}" for option in cover_inputs(book)],
                f"--template={THEME / 'book.typ'}",
                f"--variable=cover-file={THEME / book.cover}",
            ]
        case "epub":
            return ["--split-level=2",            # mỗi chương một trang
                    f"--epub-cover-image={cover_image(book, work)}", "--epub-title-page=false",
                    f"--css={THEME / 'common.css'}", f"--css={THEME / 'epub.css'}"]
        case "html":
            return ["--standalone", "--embed-resources", f"--include-after-body={THEME / 'after.html'}",
                    f"--css={THEME / 'common.css'}", f"--css={THEME / 'book.css'}"]
        case _:
            raise ValueError(f"Không có định dạng {fmt}")


def cover_image(book: Book, work: Path) -> Path:
    """Vẽ bìa thành ảnh cho EPUB, cùng một khuôn với trang bìa của PDF."""
    image = work / "cover.png"
    source = f'#import "{THEME / book.cover}": cover\n#cover(sys.inputs.cover-title, sys.inputs.cover-subtitle, sys.inputs.author)\n'
    result = subprocess.run([tools.ensure("typst"), "compile", "--root=/", "--ppi=150", *cover_inputs(book), "-", image],
                            input=source, capture_output=True, text=True)
    if result.returncode != 0:
        raise RenderError(f"Không vẽ được bìa:\n{result.stderr}")
    return image


def cover_inputs(book: Book) -> list[str]:
    cover_title, cover_subtitle = (book.cover_title, book.cover_subtitle) if book.cover_title else (book.title, book.subtitle)
    return [f"--input={key}={value}" for key, value in
            (("title", book.title), ("subtitle", book.subtitle), ("author", book.author),
             ("cover-title", cover_title), ("cover-subtitle", cover_subtitle))]
