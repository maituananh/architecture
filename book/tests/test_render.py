import re
import shutil
import subprocess
import tempfile
import unittest
import zipfile
from pathlib import Path

from bookkit.manifest import Book, Part
from bookkit.prepare import prepare
from bookkit.render import RenderError, render


SAMPLE = Path(__file__).parent / "mau.md"


class RenderTest(unittest.TestCase):
    """Chạy Pandoc và Typst thật, trên một cuốn sách hai chương."""

    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.out = self.root / "ket-qua"

    def render(self, fmt, second_chapter="Nội dung.\n", repo_url=None, **cover):
        docs = self.root / "docs"
        docs.mkdir(exist_ok=True)
        (docs / "mot.md").write_text("# Đọc sách thế nào\n\n## Mục tiêu\n\nBiết cách đọc.\n")
        (docs / "hai.md").write_text(f"# Đảo chiều phụ thuộc\n\n## Mục tiêu\n\n{second_chapter}")
        book = Book("Sách thử", "Tên phụ", "Tác Giả", "vi", repo_url, self.root, (
            Part("Phần I. Khởi động", (docs / "mot.md",)),
            Part("Phần II. Khái niệm nền", (docs / "hai.md",)),
        ))._replace(**cover)
        return render(book, prepare(book, self.root / "work"), fmt, self.out)

    def test_pdf(self):
        path = self.render("pdf")

        self.assertEqual(self.out / "kien-truc.pdf", path)
        self.assertTrue(path.read_bytes().startswith(b"%PDF"))

    @unittest.skipUnless(shutil.which("pdftotext"), "cần pdftotext")
    def test_pdf_has_a_cover_and_the_chapter_name_on_top_of_its_pages(self):
        path = self.render("pdf", "Một đoạn văn.\n\n" * 120)
        pages = subprocess.run(["pdftotext", "-layout", path, "-"], capture_output=True, text=True).stdout.split("\f")

        cover, contents, *_, last, _ = pages
        for text in ("Sách thử", "Tên phụ", "Tác Giả"):
            self.assertIn(text, cover)
        self.assertNotIn("Mục lục", cover)
        self.assertIn("Mục lục", contents)
        self.assertEqual("Đảo chiều phụ thuộc", last.strip().splitlines()[0].strip())
        [opening] = [page for page in pages if "Đảo chiều phụ thuộc" in page and "Mục tiêu" in page and page != contents]
        self.assertEqual(1, opening.count("Đảo chiều phụ thuộc"), "trang mở đầu chương không lặp lại tên chương")

    @unittest.skipUnless(shutil.which("pdftotext"), "cần pdftotext")
    def test_cover_may_be_in_another_language_than_the_book(self):
        path = self.render("pdf", cover_title="Test Book", cover_subtitle="Second Line")
        text = subprocess.run(["pdftotext", "-layout", path, "-"], capture_output=True, text=True).stdout
        info = subprocess.run(["pdfinfo", path], capture_output=True, text=True).stdout

        cover = text.split("\f")[0]
        for expected in ("Test Book", "Second Line", "Tác Giả"):
            self.assertIn(expected, cover)
        self.assertNotIn("Sách thử", cover)
        self.assertIn("Sách thử: Tên phụ", info, "tên file vẫn là tiếng của sách")

    def test_each_book_has_its_own_file_name_and_cover(self):
        cover = self.root / "cover-thu.typ"
        cover.write_text("#let cover(title, subtitle, author) = page([Bìa của cuốn thứ hai])\n")

        for fmt in ("pdf", "epub"):
            with self.subTest(fmt):
                path = self.render(fmt, output="cuon-hai", cover=str(cover))
                self.assertEqual(self.out / f"cuon-hai.{fmt}", path)
                self.assertTrue(path.is_file())
        if shutil.which("pdftotext"):
            text = subprocess.run(["pdftotext", "-layout", self.out / "cuon-hai.pdf", "-"], capture_output=True, text=True).stdout
            self.assertIn("Bìa của cuốn thứ hai", text.split("\f")[0])

    @unittest.skipUnless(shutil.which("pdftotext"), "cần pdftotext")
    def test_contents_may_stop_at_the_chapters(self):
        """Sách bài tập có 60 chương cùng khuôn: mục lục ghi cả "Mục tiêu" của từng chương thì dài mà không thêm gì."""
        for depth, shown in ((3, True), (2, False)):
            with self.subTest(depth):
                text = subprocess.run(["pdftotext", "-layout", self.render("pdf", toc_depth=depth), "-"],
                                      capture_output=True, text=True).stdout
                contents = text.split("\f")[1]
                self.assertIn("Đảo chiều phụ thuộc", contents)
                self.assertEqual(shown, "Mục tiêu" in contents)
                nav = " ".join(self.render("html", toc_depth=depth).read_text().split("</nav>")[0].split())
                self.assertEqual(shown, "Mục tiêu</a>" in nav)

    def test_missing_cover_is_reported(self):
        with self.assertRaisesRegex(RenderError, "cover-khong-co.typ"):
            self.render("epub", cover="cover-khong-co.typ")

    def test_every_format_knows_its_title_and_author(self):
        html = self.render("html").read_text()
        self.assertIn("<title>Sách thử: Tên phụ</title>", html)
        self.assertIn('<meta name="author" content="Tác Giả" />', html)
        with zipfile.ZipFile(self.render("epub")) as epub:
            package = epub.read("EPUB/content.opf").decode()
        self.assertRegex(package, r"<dc:title[^>]*>Sách thử: Tên phụ</dc:title>")
        self.assertRegex(package, r"<dc:creator[^>]*>Tác Giả</dc:creator>")
        self.assertIn('properties="cover-image"', package)

    def test_sample_with_every_kind_of_block(self):
        """mau.md có đủ loại bảng, khối code, hình, danh sách. Đổi hình thức thì dựng nó ra và xem bằng mắt."""
        for fmt in ("pdf", "epub", "html"):
            with self.subTest(fmt):
                self.assertTrue(self.render(fmt, SAMPLE.read_text().split("\n", 1)[1]).exists())

    def test_source_of_quoted_code_is_a_link_when_the_repo_is_public(self):
        source = self.root / "n-layer/src/main/java/A.java"
        source.parent.mkdir(parents=True)
        source.write_text("class A {\n")
        code = "<!-- trích: n-layer/src/main/java/A.java -->\n```java\nclass A {\n```\n"

        html = self.render("html", code, repo_url="https://vi.du/repo").read_text()

        self.assertRegex(html, r'<a\s+href="https://vi.du/repo/blob/main/n-layer/src/main/java/A.java">A.java,\s+trong\s+n-layer</a>')
        self.assertTrue(self.render("pdf", code, repo_url="https://vi.du/repo").exists())

    @unittest.skipUnless(shutil.which("pdftotext"), "cần pdftotext")
    def test_sentence_introducing_code_stays_on_the_page_of_that_code(self):
        intro, code = "Code như sau:", "```bash\n" + "echo mot\n" * 28 + "```\n"
        # Đẩy câu dẫn xuống dần từng dòng: có lúc câu còn vừa cuối trang mà khối code thì không.
        for lines in range(8, 34, 4):
            with self.subTest(lines=lines):
                path = self.render("pdf", "Một dòng.\n\n" * lines + intro + "\n\n" + code)
                pages = subprocess.run(["pdftotext", path, "-"], capture_output=True, text=True).stdout.split("\f")
                self.assertTrue(any(intro in page and "echo mot" in page for page in pages))

    @unittest.skipUnless(shutil.which("pdftotext"), "cần pdftotext")
    def test_short_table_is_not_split_between_two_pages(self):
        table = "| Được | Ví dụ |\n|---|---|\n" + "".join(f"| y{i} | hangngan{i} |\n" for i in range(1, 6))

        split = []
        for lines in range(20, 46, 2):
            path = self.render("pdf", "Một đoạn văn.\n\n" * lines + table)
            pages = subprocess.run(["pdftotext", path, "-"], capture_output=True, text=True).stdout.split("\f")
            if not any(all(f"hangngan{i}" in page for i in range(1, 6)) for page in pages):
                split.append(lines)
        self.assertEqual([], split, "bảng bị cắt đôi khi đứng sau chừng này đoạn văn")

    @unittest.skipUnless(shutil.which("pdftotext"), "cần pdftotext")
    def test_long_table_may_continue_on_the_next_page(self):
        table = "| Từ | Nghĩa |\n|---|---|\n" + "".join(f"| t{i} | hangdai{i} |\n" for i in range(1, 61))

        path = self.render("pdf", table)
        pages = subprocess.run(["pdftotext", path, "-"], capture_output=True, text=True).stdout.split("\f")

        self.assertGreater(len([page for page in pages if "hangdai" in page]), 1)
        self.assertTrue(any("hangdai60" in page for page in pages), "không mất dòng nào")

    @unittest.skipUnless(shutil.which("pdftotext"), "cần pdftotext")
    def test_short_file_list_at_the_end_of_a_chapter_is_not_split(self):
        files = "## File nhắc tới trong chương {.unlisted .unnumbered}\n\n" + "".join(f"- tepso{i}x\n" for i in range(1, 12))

        split = []
        for lines in range(20, 46, 2):
            path = self.render("pdf", "Một đoạn văn.\n\n" * lines + files)
            pages = subprocess.run(["pdftotext", path, "-"], capture_output=True, text=True).stdout.split("\f")
            if not any("File nhắc tới" in page and all(f"tepso{i}x" in page for i in range(1, 12)) for page in pages):
                split.append(lines)
        self.assertEqual([], split, "danh sách file bị cắt đôi khi đứng sau chừng này đoạn văn")

    @unittest.skipUnless(shutil.which("pdftotext"), "cần pdftotext")
    def test_file_list_of_an_exercise_is_not_split_either(self):
        files = "## File nhắc tới trong bài {.unlisted .unnumbered}\n\n" + "".join(f"- tepso{i}x\n" for i in range(1, 12))

        for lines in (22, 26):            # để Typst tự cắt thì danh sách đứt đôi ở hai chỗ này
            with self.subTest(lines=lines):
                path = self.render("pdf", "Một đoạn văn.\n\n" * lines + files)
                pages = subprocess.run(["pdftotext", path, "-"], capture_output=True, text=True).stdout.split("\f")
                self.assertTrue(any("File nhắc tới" in page and "tepso11x" in page for page in pages))

    def test_long_name_in_a_table_may_break_before_a_capital_letter(self):
        chapter = "Gọi `OrderService`.\n\n| Vai | Tên |\n|---|---|\n| Cửa | `ConfirmOrderUseCase` ở `a/B.java` |\n"

        html = self.render("html", chapter).read_text()
        with zipfile.ZipFile(self.render("epub", chapter)) as epub:
            pages = "".join(epub.read(name).decode() for name in epub.namelist() if name.endswith(".xhtml"))

        self.assertNotIn("</wbr>", html, "trong HTML, wbr không có thẻ đóng")
        pages = pages.replace("<wbr></wbr>", "<wbr />")      # hai cách viết như nhau trong XHTML
        for text, br in ((html, "<wbr>"), (pages, "<wbr />")):
            self.assertIn(f"<code>Confirm{br}Order{br}Use{br}Case</code>", text)
            self.assertIn(f"<code>a/{br}B.{br}java</code>", text)
            self.assertIn("<code>OrderService</code>", text, "ngoài bảng thì giữ nguyên")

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

    def test_output_right_after_a_command_is_labelled(self):
        command, output = "```bash\nls\n```\n\n", "```text\na.txt\n```\n\n"

        self.assertEqual(1, self.render("html", command + output).read_text().count("<p>Kết quả</p>"))
        self.assertEqual(0, self.render("html", command + command + "Lời văn.\n\n" + output).read_text().count("<p>Kết quả</p>"))

    @unittest.skipUnless(shutil.which("pdftotext"), "cần pdftotext")
    def test_output_is_labelled_in_the_pdf_too(self):
        path = self.render("pdf", "```bash\nls\n```\n\n```json\n{}\n```\n")

        self.assertIn("Kết quả", subprocess.run(["pdftotext", path, "-"], capture_output=True, text=True).stdout)

    def test_vietnamese_javadoc_has_one_colour(self):
        code = "<!-- minh hoạ -->\n```java\n/** Bản chép không sửa được. */\nint gia = 1;\n```\n"

        html = self.render("html", code).read_text()

        self.assertIn('<span class="co">/** Bản chép không sửa được. */</span>', html)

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

    @unittest.skipUnless(shutil.which("pdftotext"), "cần pdftotext")
    def test_numbered_step_in_a_table_stays_on_one_line(self):
        long = "một câu rất dài " * 8

        path = self.render("pdf", f"| Bước | Để làm gì | Hỏng thì |\n|---|---|---|\n| 7. Lưu đơn và key | {long} | {long} |\n")

        text = subprocess.run(["pdftotext", "-layout", path, "-"], capture_output=True, text=True).stdout
        self.assertIn("7. Lưu đơn và key", text.replace("\u00a0", " "))

    @unittest.skipUnless(shutil.which("pdftotext"), "cần pdftotext")
    def test_page_break_marker_starts_a_new_page_in_the_pdf(self):
        path = self.render("pdf", "Đoạn đứng trước.\n\n<!-- sang trang -->\n\nĐoạn đứng sau.\n")
        pages = subprocess.run(["pdftotext", "-layout", path, "-"], capture_output=True, text=True).stdout.split("\f")

        [before] = [number for number, page in enumerate(pages) if "Đoạn đứng trước" in page]
        [after] = [number for number, page in enumerate(pages) if "Đoạn đứng sau" in page]
        self.assertEqual(before + 1, after)

    @unittest.skipUnless(shutil.which("pdftotext"), "cần pdftotext")
    def test_small_text_marker_fits_a_long_table_on_one_page_of_the_pdf(self):
        idea = "một ý đủ dài để bảng rộng hết trang, như bảng tổng hợp thật của sách"
        table = "| Tên | Ý |\n|---|---|\n" + "".join(f"| dòng{number} | {idea} |\n" for number in range(40))

        def pages_holding_the_table(chapter):
            path = self.render("pdf", f"Mở đầu.\n\n<!-- sang trang -->\n\n{chapter}")
            pages = subprocess.run(["pdftotext", "-layout", path, "-"], capture_output=True, text=True).stdout.split("\f")
            return sum("dòng" in page for page in pages)

        self.assertEqual(2, pages_holding_the_table(table))
        self.assertEqual(1, pages_holding_the_table(f"<!-- chữ nhỏ -->\n\n{table}\n<!-- hết chữ nhỏ -->\n"))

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
