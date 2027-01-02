import tempfile
import unittest
from pathlib import Path

from bookkit.manifest import Book, ManifestError, Part, load

HEADER = """
title = "Tên sách"
subtitle = "Tên phụ"
author = ""
lang = "vi"
"""


class LoadTest(unittest.TestCase):

    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name).resolve()
        (self.root / "book").mkdir()
        (self.root / "docs").mkdir()
        for name in ("mot.md", "hai.md", "ba.md"):
            (self.root / "docs" / name).write_text("# Chương\n")

    def load(self, text):
        toml = self.root / "book" / "book.toml"
        toml.write_text(text)
        return load(toml)

    def test_keeps_the_order_of_parts_and_chapters(self):
        book = self.load(HEADER + """
[[part]]
title = "Phần I"
chapters = ["docs/hai.md", "docs/mot.md"]

[[part]]
title = "Phần II"
chapters = ["docs/ba.md"]
""")

        self.assertEqual(Book(
            title="Tên sách", subtitle="Tên phụ", author="", lang="vi", repo_url=None, root=self.root,
            parts=(
                Part("Phần I", (self.root / "docs/hai.md", self.root / "docs/mot.md")),
                Part("Phần II", (self.root / "docs/ba.md",)),
            )), book)

    def test_reads_repo_url(self):
        book = self.load(HEADER + """
repo_url = "https://example.com/repo"
[[part]]
title = "Phần I"
chapters = ["docs/mot.md"]
""")

        self.assertEqual("https://example.com/repo", book.repo_url)

    def test_reads_the_title_of_the_cover(self):
        book = self.load(HEADER + """
cover_title = "Book Name"
cover_subtitle = "Second Line"
[[part]]
title = "Phần I"
chapters = ["docs/mot.md"]
""")

        self.assertEqual(("Book Name", "Second Line"), (book.cover_title, book.cover_subtitle))

    def test_defaults_describe_the_first_book(self):
        book = self.load(HEADER + """
[[part]]
title = "Phần I"
chapters = ["docs/mot.md"]
""")

        self.assertEqual(("kien-truc", "kien-truc", "cover.typ", 3), (book.output, book.kind, book.cover, book.toc_depth))

    def test_another_book_has_its_own_file_name_kind_cover_and_contents(self):
        book = self.load(HEADER + """
output = "bai-tap-ddd"
kind = "bai-tap"
cover = "cover-bai-tap.typ"
toc_depth = 2
[[part]]
title = "Phần I"
chapters = ["docs/mot.md"]
""")

        self.assertEqual(("bai-tap-ddd", "bai-tap", "cover-bai-tap.typ", 2), (book.output, book.kind, book.cover, book.toc_depth))

    def test_unknown_kind_is_rejected(self):
        with self.assertRaisesRegex(ManifestError, "kind.*tho.*bai-tap"):
            self.load(HEADER + """
kind = "tho"
[[part]]
title = "Phần I"
chapters = ["docs/mot.md"]
""")

    def test_missing_file_is_reported_by_name(self):
        with self.assertRaisesRegex(ManifestError, "docs/khong-co.md"):
            self.load(HEADER + """
[[part]]
title = "Phần I"
chapters = ["docs/mot.md", "docs/khong-co.md"]
""")

    def test_same_file_twice_is_rejected(self):
        with self.assertRaisesRegex(ManifestError, "docs/mot.md.*hai lần"):
            self.load(HEADER + """
[[part]]
title = "Phần I"
chapters = ["docs/mot.md"]

[[part]]
title = "Phần II"
chapters = ["docs/mot.md"]
""")

    def test_missing_key_is_reported_by_name(self):
        with self.assertRaisesRegex(ManifestError, "title"):
            self.load("""
[[part]]
title = "Phần I"
chapters = ["docs/mot.md"]
""")

    def test_book_without_parts_is_rejected(self):
        with self.assertRaisesRegex(ManifestError, "part"):
            self.load(HEADER)

    def test_broken_toml_is_reported(self):
        with self.assertRaisesRegex(ManifestError, "book.toml"):
            self.load("title = ")


if __name__ == "__main__":
    unittest.main()
