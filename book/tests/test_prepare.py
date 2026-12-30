import tempfile
import unittest
from pathlib import Path

from bookkit.manifest import Book, Part
from bookkit.prepare import ContentError, prepare, shift_headings


class ShiftHeadingsTest(unittest.TestCase):

    def test_every_heading_goes_down_one_level(self):
        self.assertEqual("## Chương\n\n### Mục\n\n#### Mục con\n",
                         shift_headings("# Chương\n\n## Mục\n\n### Mục con\n"))

    def test_comment_in_code_block_is_not_a_heading(self):
        text = "# Chương\n\n```bash\n# cài đặt\n./gradlew check\n```\n"
        self.assertEqual("## Chương\n\n```bash\n# cài đặt\n./gradlew check\n```\n", shift_headings(text))

    def test_code_block_inside_a_list_is_skipped(self):
        text = "- chạy:\n\n  ```bash\n# cài đặt\n  ```\n\n# Chương\n"
        self.assertEqual("- chạy:\n\n  ```bash\n# cài đặt\n  ```\n\n## Chương\n", shift_headings(text))

    def test_longer_fence_can_hold_a_shorter_one(self):
        text = "````markdown\n```java\n# a\n```\n# b\n````\n# Chương\n"
        self.assertEqual("````markdown\n```java\n# a\n```\n# b\n````\n## Chương\n", shift_headings(text))

    def test_hash_without_space_is_not_a_heading(self):
        self.assertEqual("#nhãn\n", shift_headings("#nhãn\n"))


class PrepareTest(unittest.TestCase):

    def test_part_title_comes_before_its_chapters(self):
        with tempfile.TemporaryDirectory() as temp:
            root, work = Path(temp) / "repo", Path(temp) / "work"
            (root / "docs/con").mkdir(parents=True)
            (root / "docs/mot.md").write_text("# Một\n")
            (root / "docs/con/hai.md").write_text("# Hai\n")
            book = Book("Sách", "", "", "vi", None, root, (
                Part("Phần I", (root / "docs/mot.md",)),
                Part("Phần II", (root / "docs/con/hai.md",)),
            ))

            sources = prepare(book, work)

            self.assertEqual([work / "part-1.md", work / "docs/mot.md", work / "part-2.md", work / "docs/con/hai.md"],
                             sources)
            self.assertEqual(["# Phần I\n", "## Một\n", "# Phần II\n", "## Hai\n"],
                             [source.read_text() for source in sources])

    def test_broken_diagram_stops_the_book(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            (root / "mot.md").write_text("# Một\n\n```mermaid\nflowchart LR\n  A[ --> ]]\n```\n")
            book = Book("Sách", "", "", "vi", None, root, (Part("Phần I", (root / "mot.md",)),))

            with self.assertRaisesRegex(ContentError, "mot.md:3: "):
                prepare(book, root / "work")

    def test_every_mistake_is_reported_at_once_in_reading_order(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            (root / "mot.md").write_text("# Một\n\n```mermaid\nflowchart LR\n  A[ --> ]]\n```\n\n[a](mat.md)\n\n"
                                         "```java\nint a;\n```\n")
            (root / "hai.md").write_text("# Hai\n\n<!-- trích -->\n```java\nint a;\n```\n")
            book = Book("Sách", "", "", "vi", None, root, (Part("Phần I", (root / "mot.md", root / "hai.md")),))

            with self.assertRaises(ContentError) as caught:
                prepare(book, root / "work")

            places = [line.split(": ")[0] for line in str(caught.exception).splitlines() if not line.startswith(" ")]
            self.assertEqual(["mot.md:3", "mot.md:8", "mot.md:10", "hai.md:3"], places)

    def test_only_numbered_chapters_must_follow_the_pattern(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            (root / "docs").mkdir()
            (root / "docs/02-bai-toan.md").write_text("# Chương 2: Bài toán\n\n## Mục tiêu\n")
            (root / "docs/phu-luc.md").write_text("# Phụ lục\n")
            book = Book("Sách", "", "", "vi", None, root,
                        (Part("Phần I", (root / "docs/02-bai-toan.md", root / "docs/phu-luc.md")),))

            with self.assertRaises(ContentError) as caught:
                prepare(book, root / "work")

            self.assertIn('thiếu mục "Tự kiểm tra"', str(caught.exception))
            self.assertIn("Chương 2", str(caught.exception))
            self.assertNotIn("phu-luc.md:", str(caught.exception))


if __name__ == "__main__":
    unittest.main()
