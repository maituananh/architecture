import tempfile
import unittest
from pathlib import Path

from bookkit.links import anchors, resolve, slug
from bookkit.manifest import Book, Part

ONE = Path("docs/mot.md")


class SlugTest(unittest.TestCase):
    """Cùng quy tắc với GitHub, để một link đúng ở cả hai nơi."""

    def test_same_as_github(self):
        for heading, expected in (
            ("Chương 1: N-Layer và những chỗ nó bắt đầu đau", "chương-1-n-layer-và-những-chỗ-nó-bắt-đầu-đau"),
            ("4.3. Vì sao cần Idempotency-Key", "43-vì-sao-cần-idempotency-key"),
            ("Được gì, mất gì?", "được-gì-mất-gì"),
            ("Policy & Specification", "policy--specification"),
            ("Class `Order` và **luật**", "class-order-và-luật"),
            ("Đọc [chương 1](mot.md)", "đọc-chương-1"),
            ("ten_co_gach", "ten_co_gach"),
        ):
            with self.subTest(heading):
                self.assertEqual(expected, slug(heading))

    def test_repeated_heading_gets_a_number(self):
        self.assertEqual({"mục-tiêu", "mục-tiêu-1", "mục-tiêu-2"},
                         anchors("# Mục tiêu\n## Mục tiêu\n## Mục tiêu\n"))

    def test_comment_in_code_block_is_not_a_heading(self):
        self.assertEqual({"a"}, anchors("# A\n```bash\n# cài đặt\n```\n"))


class ResolveTest(unittest.TestCase):

    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        for name, text in (("docs/mot.md", "# Chương một\n\n## Mục tiêu\n"),
                           ("docs/con/hai.md", "# Chương hai\n\n## Mục tiêu\n"),
                           ("n-layer/src/Order.java", "class Order {}\n"),
                           ("n-layer/README.md", "# Ngoài sách\n")):
            (self.root / name).parent.mkdir(parents=True, exist_ok=True)
            (self.root / name).write_text(text)

    def resolve(self, text, md=ONE, repo_url=None):
        chapters = (self.root / "docs/mot.md", self.root / "docs/con/hai.md")
        return resolve(md, text, Book("Sách", "", "", "vi", repo_url, self.root, (Part("Phần I", chapters),)))

    def assert_problem(self, text, line, message):
        [problem] = self.resolve(text)[1]
        self.assertEqual((ONE, line), (problem.file, problem.line))
        self.assertIn(message, problem.message)

    def test_link_to_a_section_of_another_chapter(self):
        self.assertEqual(("Xem [mục tiêu](docs/con/hai.md#mục-tiêu).\n", []),
                         self.resolve("Xem [mục tiêu](con/hai.md#mục-tiêu).\n"))

    def test_link_back_to_a_parent_folder(self):
        self.assertEqual(("[x](docs/mot.md#mục-tiêu)\n", []),
                         self.resolve("[x](../mot.md#mục-tiêu)\n", md=Path("docs/con/hai.md")))

    def test_link_to_a_whole_chapter_goes_to_its_title(self):
        self.assertEqual(("[chương hai](docs/con/hai.md#chương-hai)\n", []), self.resolve("[chương hai](con/hai.md)\n"))

    def test_link_inside_the_chapter_is_kept(self):
        self.assertEqual(("## Mục tiêu\n[lên trên](#mục-tiêu)\n", []), self.resolve("## Mục tiêu\n[lên trên](#mục-tiêu)\n"))

    def test_missing_section_is_reported(self):
        self.assert_problem("Một.\n\nXem [mục](con/hai.md#khong-co).\n", 3, "docs/con/hai.md không có mục #khong-co")
        self.assert_problem("[mục](#khong-co)\n", 1, "không có mục #khong-co")

    def test_missing_file_is_reported(self):
        self.assert_problem("Một.\n[a](../n-layer/Mat.java)\n", 2, "n-layer/Mat.java")

    def test_code_file_is_plain_text_and_listed_at_the_end(self):
        text, problems = self.resolve("Mở [`Order`](../n-layer/src/Order.java), rồi [Order](../n-layer/src/Order.java)"
                                      " trong [n-layer/](../n-layer/).")

        self.assertEqual([], problems)
        self.assertEqual("Mở `Order`, rồi Order trong n-layer/.\n\n"
                         "## File nhắc tới trong chương {.unlisted .unnumbered}\n\n"
                         "- `n-layer/src/Order.java`\n- `n-layer/`\n", text)

    def test_workbook_calls_it_an_exercise_not_a_chapter(self):
        book = Book("Sách", "", "", "vi", None, self.root, (), kind="bai-tap")

        text, _ = resolve(ONE, "[Order](../n-layer/src/Order.java)\n", book)

        self.assertIn("## File nhắc tới trong bài {.unlisted .unnumbered}\n", text)

    def test_code_file_is_a_link_when_the_repo_is_public(self):
        text, _ = self.resolve("[Order](../n-layer/src/Order.java) [n](../n-layer/)\n", repo_url="https://vi.du/repo")

        self.assertTrue(text.startswith("[Order](https://vi.du/repo/blob/main/n-layer/src/Order.java)"
                                        " [n](https://vi.du/repo/tree/main/n-layer)\n"), text)
        self.assertIn("- [`n-layer/src/Order.java`](https://vi.du/repo/blob/main/n-layer/src/Order.java)\n", text)

    def test_document_outside_the_book_counts_as_a_file(self):
        text, problems = self.resolve("[README](../n-layer/README.md)\n")

        self.assertEqual([], problems)
        self.assertTrue(text.startswith("README\n"), text)
        self.assertIn("- `n-layer/README.md`\n", text)

    def test_web_link_is_kept(self):
        self.assertEqual(("[web](https://vi.du/a#b)\n", []), self.resolve("[web](https://vi.du/a#b)\n"))

    def test_link_text_may_break_across_lines(self):
        self.assertEqual(("Xem [chương\nhai](docs/con/hai.md#chương-hai).\n", []),
                         self.resolve("Xem [chương\nhai](con/hai.md).\n"))

    def test_code_is_untouched(self):
        for text in ("```markdown\n[a](mat.md)\n```\n", "Gõ `[a](mat.md)` là ra link.\n"):
            with self.subTest(text):
                self.assertEqual((text, []), self.resolve(text))


if __name__ == "__main__":
    unittest.main()
