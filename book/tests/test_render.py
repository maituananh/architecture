import re
import tempfile
import unittest
import zipfile
from pathlib import Path

from bookkit.manifest import Book, Part
from bookkit.prepare import prepare
from bookkit.render import RenderError, render


class RenderTest(unittest.TestCase):
    """Chạy Pandoc và Typst thật, trên một cuốn sách hai chương."""

    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.out = self.root / "ket-qua"

    def render(self, fmt, second_chapter="Nội dung.\n"):
        docs = self.root / "docs"
        docs.mkdir(exist_ok=True)
        (docs / "mot.md").write_text("# Đọc sách thế nào\n\n## Mục tiêu\n\nBiết cách đọc.\n")
        (docs / "hai.md").write_text(f"# Đảo chiều phụ thuộc\n\n## Mục tiêu\n\n{second_chapter}")
        book = Book("Sách thử", "Tên phụ", "", "vi", None, self.root, (
            Part("Phần I. Khởi động", (docs / "mot.md",)),
            Part("Phần II. Khái niệm nền", (docs / "hai.md",)),
        ))
        return render(book, prepare(book, self.root / "work"), fmt, self.out)

    def test_pdf(self):
        path = self.render("pdf")

        self.assertEqual(self.out / "kien-truc.pdf", path)
        self.assertTrue(path.read_bytes().startswith(b"%PDF"))

    def test_diagram_is_an_image_in_every_format(self):
        diagram = "```mermaid\nflowchart LR\n    A[Khách] --> B[Đơn hàng]\n```\n"

        self.assertIn(b"/Subtype/Image", self.render("pdf", diagram).read_bytes().replace(b" ", b""))
        self.assertIn('src="data:image/png', self.render("html", diagram).read_text())
        with zipfile.ZipFile(self.render("epub", diagram)) as epub:
            self.assertTrue(any(name.endswith(".png") for name in epub.namelist()))

    def test_link_goes_to_the_other_chapter_in_every_format(self):
        links = "Xem lại [chương một](mot.md) và [mục tiêu của nó](mot.md#mục-tiêu).\n"

        self.assertTrue(self.render("pdf", links).exists())       # Typst không ra file nếu link trỏ vào chỗ không có
        html = self.render("html", links).read_text()
        for target in re.findall(r'href="#([^"]*)"', html):
            self.assertIn(f'id="{target}"', html)
        self.assertNotIn('.md"', html)
        with zipfile.ZipFile(self.render("epub", links)) as epub:
            pages = "".join(epub.read(name).decode() for name in epub.namelist() if "/text/ch" in name)
        self.assertRegex(pages, r'href="ch\d+.xhtml#[^"]*mục-tiêu"')

    def test_quoted_code_shows_where_it_comes_from(self):
        source = self.root / "n-layer/src/main/java/A.java"
        source.parent.mkdir(parents=True)
        source.write_text("class A {\n    int gia = 1;\n}\n")
        code = '<!-- trích: n-layer/src/main/java/A.java -->\n```java\n    int gia = 1;\n```\n'

        html = self.render("html", code).read_text()

        self.assertRegex(html, r'(?s)<div class="nguon">\s*<p>A.java, trong n-layer</p>\s*</div>\s*<div class="sourceCode"')
        self.assertTrue(self.render("pdf", code).exists())

    def test_wide_table_gives_long_column_more_room(self):
        long = "một câu dài hơn hẳn những ô còn lại trong bảng này, dài tới mức phải xuống dòng vài lần mới hết"

        html = self.render("html", f"| Tên | Giải thích |\n|---|---|\n| Ngắn | {long} |\n").read_text()

        [narrow, wide] = [int(width) for width in re.findall(r'<col style="width: (\d+)%"', html)]
        self.assertGreater(wide, 3 * narrow)

    def test_narrow_column_still_fits_its_longest_word(self):
        long = "một câu rất dài " * 12

        html = self.render("html", f"| Với | Khác ở chỗ |\n|---|---|\n| Microservices | {long} |\n").read_text()

        [narrow, _] = [int(width) for width in re.findall(r'<col style="width: (\d+)%"', html)]
        self.assertGreaterEqual(narrow, 16)

    def test_last_column_keeps_its_width_when_the_others_are_long(self):
        long = "một câu rất dài " * 8

        html = self.render("html", "| Khái niệm | Định nghĩa | Class mẫu | Test | Chương |\n|---|---|---|---|---|\n"
                                   f"| Khoá | {long} | OrderJpaRepository | ConcurrencyContract | 1 |\n").read_text()

        widths = [int(width) for width in re.findall(r'<col style="width: (\d+)%"', html)]
        self.assertGreaterEqual(widths[-1], 12)
        self.assertGreater(widths[1], max(widths[0], *widths[2:]))

    def test_epub_has_one_file_per_chapter(self):
        path = self.render("epub")

        with zipfile.ZipFile(path) as epub:
            self.assertIsNone(epub.testzip())
            pages = [epub.read(name).decode() for name in epub.namelist() if "/text/ch" in name]
            contents = epub.read("EPUB/nav.xhtml").decode()
        self.assertEqual(1, sum("Biết cách đọc." in page for page in pages))
        self.assertFalse(any("Biết cách đọc." in page and "Nội dung." in page for page in pages),
                         "hai chương phải nằm ở hai file")
        for title in ("Phần I. Khởi động", "Đọc sách thế nào", "Phần II. Khái niệm nền", "Đảo chiều phụ thuộc"):
            self.assertIn(title, contents)

    def test_html_is_one_file_in_vietnamese(self):
        html = self.render("html").read_text()

        self.assertIn("Đảo chiều", html)
        self.assertIn('lang="vi"', html)
        self.assertIn("Mục lục", html)

    def test_book_does_not_reveal_where_it_was_built(self):
        self.assertNotIn(self.root.name, self.render("html").read_text())

    def test_failure_is_reported_and_leaves_no_file(self):
        page = self.root / "part-1.md"
        page.write_text("# Phần I\n\nXem [mục này](#khong-co).\n")
        book = Book("Sách thử", "", "", "vi", None, self.root, ())

        with self.assertRaisesRegex(RenderError, "khong-co"):
            render(book, [page], "pdf", self.out)

        self.assertEqual([], list(self.out.glob("*")))


if __name__ == "__main__":
    unittest.main()
