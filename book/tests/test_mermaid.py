import tempfile
import unittest
from pathlib import Path
from unittest import mock

from bookkit import mermaid
from bookkit.mermaid import MAX_HEIGHT_CM, MAX_WIDTH_CM, display_width_cm, png_size, replace, text_size_pt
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

    def test_text_in_every_diagram_is_a_bit_smaller_than_the_body(self):
        self.assertAlmostEqual(9, text_size_pt(600, display_width_cm(600, 300)))

    def test_wide_image_fits_the_page(self):
        self.assertEqual(MAX_WIDTH_CM, display_width_cm(6000, 1000))

    def test_tall_image_is_limited_by_height(self):
        self.assertEqual(MAX_HEIGHT_CM / 2, display_width_cm(3000, 6000))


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

    def test_diagram_wider_than_the_screen_keeps_its_real_size(self):
        self.draw_a_row_of(8)

        [image] = self.images.glob("*.png")
        self.assertGreater(png_size(image)[0], 1000 * mermaid.SCALE)

    def test_diagram_with_unreadable_text_is_reported(self):
        problems = self.draw_a_row_of(12)

        self.assertEqual([(self.md, 1)], [(problem.file, problem.line) for problem in problems])
        self.assertIn("chữ trong sơ đồ", problems[0].message)

    def draw_a_row_of(self, boxes: int) -> list[Problem]:
        row = " --> ".join(f"A{i}[Bước thứ {i}]" for i in range(boxes))
        return replace(self.md, f"```mermaid\nflowchart LR\n    {row}\n```\n", self.images)[1]

    def test_other_code_blocks_are_untouched(self):
        text = "```java\nclass A {}\n```\n"

        self.assertEqual((text, []), replace(self.md, text, self.images))


class ProblemTest(unittest.TestCase):

    def test_reads_like_a_compiler_message(self):
        self.assertEqual("docs/a.md:3: sai rồi", str(Problem(Path("docs/a.md"), 3, "sai rồi")))


if __name__ == "__main__":
    unittest.main()
