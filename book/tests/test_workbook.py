import tempfile
import unittest
from pathlib import Path

from bookkit.manifest import Book, Part
from bookkit.prepare import ContentError, prepare
from bookkit.workbook import check, unlisted

EXERCISE = Path("bai-tap/de/01-vi-dien-tu.md")
SOLUTION = Path("bai-tap/giai/01-vi-dien-tu.md")

EXERCISE_TEXT = """# Bài 1. Ví điện tử

## Khách nói

> "Mỗi ngày chỉ tiêu được tới một mức thôi."

## Bạn hỏi thêm

| | Lời |
|---|-----|
""" + "".join(f"| {number} | Lượt {number} |\n" for number in range(1, 13)) + """
## Việc của bạn

1. Phân tích yêu cầu.

## Kẹt thì đọc

1. Gợi ý một,
   viết trên hai dòng.
2. Gợi ý hai.
3. Gợi ý ba.

## Tự chấm

1. Một?
2. Hai?
3. Ba?
4. Bốn?
5. Năm?

Xong rồi thì mở [lời giải](../giai/01-vi-dien-tu.md).
"""

DIAGRAM = "```mermaid\nflowchart LR\n  A --> B\n```\n"
SOLUTION_TEXT = f"""# Lời giải bài 1. Ví điện tử

Chưa làm thì quay lại [đề](../de/01-vi-dien-tu.md).

## Phần 1. Phân tích yêu cầu

{DIAGRAM}
## Phần 2. Vẽ bounded context

{DIAGRAM}
## Phần 3. Gọi tên từng thứ

### Bước 9. Xếp luật

| Luật | Cần nhìn gì |
|------|-------------|
| L1 | |

| Là gì | Ở bài này | Vì sao |
|-------|-----------|--------|
| Domain | Trả tiền | Cả công ty sống bằng việc này |
| Aggregate root | `Wallet` | Không có cửa khác |

{DIAGRAM}
## Phần 4. Code mô phỏng

## Phần 5. Khác mà vẫn đúng
"""


class PatternTest(unittest.TestCase):

    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name).resolve()
        for file, text in ((EXERCISE, EXERCISE_TEXT), (SOLUTION, SOLUTION_TEXT)):
            (self.root / file).parent.mkdir(parents=True)
            (self.root / file).write_text(text)

    def assert_one_problem(self, md, text, line, *words):
        [problem] = check(md, text, self.root)
        self.assertEqual((md, line), (problem.file, problem.line))
        for word in words:
            self.assertIn(word, problem.message)

    def without(self, text, part, instead=""):
        self.assertEqual(1, text.count(part), f"bản mẫu phải có đúng một chỗ: {part}")
        return text.replace(part, instead)

    def line_of(self, text, content):
        return text.splitlines().index(content) + 1


class ExerciseTest(PatternTest):

    def test_complete_exercise_is_fine(self):
        self.assertEqual([], check(EXERCISE, EXERCISE_TEXT, self.root))

    def test_title_must_carry_the_number_of_the_file(self):
        for title in ("# Bài 2. Ví điện tử", "# Ví điện tử", "# Bài 1"):
            with self.subTest(title):
                text = self.without(EXERCISE_TEXT, "# Bài 1. Ví điện tử", title)
                self.assert_one_problem(EXERCISE, text, 1, '"# Bài 1. Tên bài"')

    def test_every_section_is_required(self):
        for title in ("Khách nói", "Bạn hỏi thêm", "Việc của bạn", "Kẹt thì đọc", "Tự chấm"):
            with self.subTest(title):
                text = self.without(EXERCISE_TEXT, f"## {title}\n", "## Khác\n")
                self.assert_one_problem(EXERCISE, text, 1, f'thiếu mục "{title}"')

    def test_dialogue_needs_twelve_numbered_rows(self):
        text = self.without(EXERCISE_TEXT, "| 12 | Lượt 12 |\n", "| | Lượt không số |\n")
        self.assert_one_problem(EXERCISE, text, self.line_of(text, "## Bạn hỏi thêm"), '"Bạn hỏi thêm"', "11", "12")

    def test_dialogue_rows_are_numbered_in_order(self):
        text = self.without(EXERCISE_TEXT, "| 7 | Lượt 7 |", "| 8 | Lượt 7 |")
        self.assert_one_problem(EXERCISE, text, self.line_of(text, "| 8 | Lượt 7 |"), "lượt 7", "8")

    def test_exactly_three_hints(self):
        line = self.line_of(EXERCISE_TEXT, "## Kẹt thì đọc")
        self.assert_one_problem(EXERCISE, self.without(EXERCISE_TEXT, "3. Gợi ý ba.\n"), line, '"Kẹt thì đọc"', "2", "3")
        self.assert_one_problem(EXERCISE, self.without(EXERCISE_TEXT, "3. Gợi ý ba.\n", "3. Ba.\n4. Bốn.\n"), line, "4", "3")

    def test_exactly_five_questions_to_grade_yourself(self):
        line = self.line_of(EXERCISE_TEXT, "## Tự chấm")
        self.assert_one_problem(EXERCISE, self.without(EXERCISE_TEXT, "5. Năm?\n"), line, '"Tự chấm"', "4", "5")

    def test_solution_with_the_same_name_must_exist(self):
        (self.root / SOLUTION).unlink()
        self.assert_one_problem(EXERCISE, EXERCISE_TEXT, 1, str(SOLUTION))

    def test_link_to_the_solution_is_required(self):
        text = self.without(EXERCISE_TEXT, "[lời giải](../giai/01-vi-dien-tu.md)", "lời giải")
        self.assert_one_problem(EXERCISE, text, 1, "link", "../giai/01-vi-dien-tu.md")


class SolutionTest(PatternTest):

    def test_complete_solution_is_fine(self):
        self.assertEqual([], check(SOLUTION, SOLUTION_TEXT, self.root))

    def test_title_must_carry_the_number_of_the_file(self):
        text = self.without(SOLUTION_TEXT, "# Lời giải bài 1.", "# Lời giải bài 3.")
        self.assert_one_problem(SOLUTION, text, 1, '"# Lời giải bài 1. Tên bài"')

    def test_every_part_is_required(self):
        for title in ("Phần 1. Phân tích yêu cầu", "Phần 2. Vẽ bounded context", "Phần 3. Gọi tên từng thứ",
                      "Phần 4. Code mô phỏng", "Phần 5. Khác mà vẫn đúng"):
            with self.subTest(title):
                text = self.without(SOLUTION_TEXT, f"## {title}\n", "## Khác\n")
                self.assert_one_problem(SOLUTION, text, 1, f'thiếu mục "{title}"')

    def test_at_least_three_diagrams(self):
        self.assert_one_problem(SOLUTION, SOLUTION_TEXT.replace(DIAGRAM, "", 1), 1, "2 hình", "3")

    def test_naming_table_is_required_in_part_three(self):
        for head in ("| Tên | Ở bài này | Vì sao |", "| Là gì | Ở bài này | Ghi chú |"):
            with self.subTest(head):
                text = self.without(SOLUTION_TEXT, "| Là gì | Ở bài này | Vì sao |", head)
                line = self.line_of(text, "## Phần 3. Gọi tên từng thứ")
                self.assert_one_problem(SOLUTION, text, line, '"Là gì"', '"Vì sao"')

    def test_naming_table_in_another_part_does_not_count(self):
        table = "| Là gì | Ở bài này | Vì sao |\n|-------|-----------|--------|\n| Domain | Trả tiền | Cả công ty sống bằng việc này |\n"
        text = self.without(SOLUTION_TEXT, "| Là gì | Ở bài này | Vì sao |", "| Tên | Ở bài này | Vì sao |") + "\n" + table
        self.assert_one_problem(SOLUTION, text, self.line_of(text, "## Phần 3. Gọi tên từng thứ"), '"Là gì"')

    def test_every_name_has_a_reason(self):
        text = self.without(SOLUTION_TEXT, "| Aggregate root | `Wallet` | Không có cửa khác |", "| Aggregate root | `Wallet` | |")
        self.assert_one_problem(SOLUTION, text, self.line_of(text, "| Aggregate root | `Wallet` | |"), "Aggregate root", "Vì sao")

    def test_link_back_to_the_exercise_is_required(self):
        text = self.without(SOLUTION_TEXT, "[đề](../de/01-vi-dien-tu.md)", "đề")
        self.assert_one_problem(SOLUTION, text, 1, "link", "../de/01-vi-dien-tu.md")


class WholeBookTest(PatternTest):

    def book(self, *chapters, kind="bai-tap"):
        return Book("Sách", "", "", "vi", None, self.root, (Part("Phần", tuple(self.root / chapter for chapter in chapters)),), kind=kind)

    def write(self, name, text="# Tên\n"):
        (self.root / name).parent.mkdir(parents=True, exist_ok=True)
        (self.root / name).write_text(text)
        return Path(name)

    def test_other_files_follow_no_pattern(self):
        for name in ("bai-tap/mo-dau/1-dung-sach.md", "bai-tap/giai/nhin-lai-1.md", "bai-tap/phu-luc/nguon.md"):
            with self.subTest(name):
                self.assertEqual([], check(Path(name), "# Tên\n", self.root))

    def test_book_is_checked_with_its_own_pattern(self):
        (self.root / EXERCISE).write_text(self.without(EXERCISE_TEXT, "5. Năm?\n"))

        with self.assertRaises(ContentError) as caught:
            prepare(self.book(EXERCISE, SOLUTION), self.root / "work")

        [line] = str(caught.exception).splitlines()
        self.assertIn('bai-tap/de/01-vi-dien-tu.md', line)
        self.assertIn('"Tự chấm"', line)

    def test_plan_of_the_first_book_is_not_compared(self):
        """Repo thật có kế hoạch của cuốn đầu. Cuốn này không dạy các khái niệm đó, nên không bị báo thiếu."""
        for name in ("PLAN.md", "plans/ebook.md", "docs/concept-map.md"):
            self.write(name)
        opening = self.write("bai-tap/mo-dau/1-dung-sach.md")

        self.assertEqual(2, len(prepare(self.book(opening), self.root / "work")))
        with self.assertRaises(ContentError):
            prepare(self.book(opening, kind="kien-truc"), self.root / "work")

    def test_files_missing_from_the_list_are_found(self):
        self.write("bai-tap/mo-dau/1-dung-sach.md")
        self.write("docs/01-chuong.md")

        self.assertEqual([SOLUTION, Path("bai-tap/mo-dau/1-dung-sach.md")], unlisted(self.book(EXERCISE)))


if __name__ == "__main__":
    unittest.main()
