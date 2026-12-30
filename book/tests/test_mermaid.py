import tempfile
import unittest
from pathlib import Path
from unittest import mock

from bookkit import mermaid
from bookkit.mermaid import display_width_cm, replace
from bookkit.problems import Problem

GOOD = """# Chương

```mermaid
flowchart LR
    accTitle: Khách đặt hàng
    A[Khách] --> B[Đơn hàng]
```

Hết.
"""


class DisplayWidthTest(unittest.TestCase):

    def test_wide_image_fits_the_page(self):
        self.assertEqual(15, display_width_cm(3000, 1000))

    def test_tall_image_is_limited_by_height(self):
        self.assertEqual(5, display_width_cm(1000, 2000))

    def test_small_image_is_not_blown_up(self):
        self.assertLess(display_width_cm(600, 300), 6)


class ReplaceTest(unittest.TestCase):
    """Vẽ thật bằng mermaid-cli và Chrome."""

    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.images = Path(temp.name) / "img"
        self.md = Path("docs/chuong.md")

    def test_diagram_becomes_a_png_with_caption(self):
        text, problems = replace(self.md, GOOD, self.images)

        self.assertEqual([], problems)
        [image] = self.images.glob("*.png")
        self.assertTrue(image.read_bytes().startswith(b"\x89PNG"))
        self.assertRegex(text, rf"!\[Khách đặt hàng\]\(img/{image.name}\){{width=[\d.]+cm}}")
        self.assertNotIn("mermaid", text)
        self.assertTrue(text.startswith("# Chương\n\n![") and text.endswith("\n\nHết.\n"), text)

    def test_unchanged_diagram_is_not_drawn_again(self):
        first, _ = replace(self.md, GOOD, self.images)

        with mock.patch.object(mermaid, "draw") as draw:
            second, _ = replace(self.md, GOOD, self.images)

        draw.assert_not_called()
        self.assertEqual(first, second)

    def test_new_theme_draws_again(self):
        replace(self.md, GOOD, self.images)
        theme = self.images.parent / "theme.json"
        theme.write_text('{"theme": "forest"}')

        with mock.patch.object(mermaid, "THEME", theme):
            replace(self.md, GOOD, self.images)

        self.assertEqual(2, len(list(self.images.glob("*.png"))))

    def test_broken_diagram_is_reported_with_its_line(self):
        broken = GOOD.replace("A[Khách] --> B[Đơn hàng]", "A[Khách --> ]]")

        _, problems = replace(self.md, broken, self.images)

        self.assertEqual([(self.md, 3)], [(problem.file, problem.line) for problem in problems])
        self.assertIn("sơ đồ", problems[0].message)
        self.assertEqual([], list(self.images.glob("*")))

    def test_other_code_blocks_are_untouched(self):
        text = "```java\nclass A {}\n```\n"

        self.assertEqual((text, []), replace(self.md, text, self.images))


class ProblemTest(unittest.TestCase):

    def test_reads_like_a_compiler_message(self):
        self.assertEqual("docs/a.md:3: sai rồi", str(Problem(Path("docs/a.md"), 3, "sai rồi")))


if __name__ == "__main__":
    unittest.main()
