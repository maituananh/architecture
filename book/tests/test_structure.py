import unittest
from pathlib import Path

from bookkit.structure import check, check_coverage

MD = Path("docs/18-invariant.md")
ANSWERS = "# Đáp án\n\n## Chương 18\n\n1. Có.\n"
CHAPTER = """# Chương 18: Invariant

## Mục tiêu

Hiểu invariant.

```mermaid
flowchart LR
  A --> B
```

## 1. Luật nằm ở đâu

Lời văn.

## Lỗi hay gặp

- Quên luật.

## Bài tập

1. Bài một,
   viết trên hai dòng.
2. Bài hai:

   ```bash
   1. không phải bài tập
   ```

3. Bài ba.

## Tự kiểm tra

1. Một?
2. Hai?
3. Ba?
4. Bốn?
5. Năm?
"""
CONCEPT = """
## 2. Invariant

<!-- khái niệm: Invariant -->

### Chuyện hỏng

### Vì sao nó ra đời

### Nó là gì

#### Ví dụ đời thường

### Đừng nhầm với

### 2.5. Trước và sau

### Được gì, mất gì

### Khi nào dùng, khi nào thừa
"""


class StructureTest(unittest.TestCase):

    def check(self, text, answers=ANSWERS):
        return [(problem.line, problem.message) for problem in check(MD, text, answers)]

    def assert_problem(self, problems, line, *words):
        [(found, message)] = problems
        self.assertEqual(line, found)
        for word in words:
            self.assertIn(word, message)

    def test_complete_chapter_is_fine(self):
        self.assertEqual([], self.check(CHAPTER))

    def test_missing_section_is_reported(self):
        self.assert_problem(self.check(CHAPTER.replace("## Lỗi hay gặp", "## Lỗi")), 1, '"Lỗi hay gặp"')

    def test_missing_self_check_question_is_reported_at_its_section(self):
        line = CHAPTER.splitlines().index("## Tự kiểm tra") + 1

        self.assert_problem(self.check(CHAPTER.replace("5. Năm?\n", "")), line, '"Tự kiểm tra"', "4", "5")

    def test_sixth_self_check_question_is_reported(self):
        line = CHAPTER.splitlines().index("## Tự kiểm tra") + 1

        self.assert_problem(self.check(CHAPTER + "6. Sáu?\n"), line, '"Tự kiểm tra"', "6")

    def test_too_few_exercises_are_reported(self):
        line = CHAPTER.splitlines().index("## Bài tập") + 1

        self.assert_problem(self.check(CHAPTER.replace("3. Bài ba.\n", "")), line, '"Bài tập"', "2", "3")

    def test_more_exercises_are_welcome(self):
        self.assertEqual([], self.check(CHAPTER.replace("3. Bài ba.\n", "3. Bài ba.\n4. Bài bốn.\n")))

    def test_chapter_without_a_diagram_is_reported(self):
        self.assert_problem(self.check(CHAPTER.replace("```mermaid", "```text")), 1, "sơ đồ")

    def test_chapter_without_answers_is_reported(self):
        self.assert_problem(self.check(CHAPTER, "# Đáp án\n\n## Chương 1\n\n## Chương 180\n"), 1, "Chương 18")

    def test_number_in_file_name_may_start_with_zero(self):
        self.assertEqual([], check(Path("docs/03-n-layer.md"), CHAPTER, "## Chương 3\n"))

    def test_complete_concept_is_fine(self):
        self.assertEqual([], self.check(CHAPTER + CONCEPT))

    def test_concept_missing_its_trade_offs_is_reported_by_name(self):
        text = CHAPTER + CONCEPT.replace("### Được gì, mất gì\n", "")
        line = text.splitlines().index("<!-- khái niệm: Invariant -->") + 1

        self.assert_problem(self.check(text), line, "Invariant", '"Được gì, mất gì"')

    def test_section_of_the_next_concept_does_not_count(self):
        second = CONCEPT.replace("Invariant", "Aggregate")
        text = CHAPTER + CONCEPT.replace("### Nó là gì\n", "") + second

        [(_, message)] = self.check(text)

        self.assertIn("Invariant", message)
        self.assertIn('"Nó là gì"', message)

    def test_marker_must_follow_a_heading(self):
        text = CHAPTER.replace("Lời văn.", "Lời văn.\n\n<!-- khái niệm: Invariant -->")
        line = text.splitlines().index("<!-- khái niệm: Invariant -->") + 1

        self.assert_problem(self.check(text), line, "Invariant", "ngay dưới tiêu đề")

    def test_marker_shown_as_code_is_ignored(self):
        self.assertEqual([], self.check(CHAPTER + "\n```html\n<!-- khái niệm: Tên -->\n```\n"))

PLAN = """## 8. Bảng phủ khái niệm

| Khái niệm | Nói đơn giản | Mức | Ở đâu |
|-----------|--------------|-----|-------|
| Invariant | Điều luôn đúng | Code | D2 |
| Domain | Lĩnh vực | Minh hoạ | D2 |

## 9. Danh sách case DDD

- Phần III: D2 (chương 10) → D1 (12)

## 10. Đề cương sách

D9 ở ngoài mục 9.
"""
BOOK_PLAN = """## 4. Bảng khái niệm

| Khái niệm | Vì sao có | Chương |
|-----------|-----------|--------|
| Invariant | Quên luật | 18 |

## 5. Mục lục

| Khái niệm | Vì sao có | Chương |
|-----------|-----------|--------|
| Bảng này ở ngoài mục 4 | | |
"""
CONCEPT_MAP = """| Khái niệm | Class mẫu |
|-----------|-----------|
| Invariant | Order |

| Mã | Tình huống | Đọc ở |
|----|------------|-------|
| D1 | Một | [chương 12, mục 1](12-ngon-ngu.md#1-ngôn-ngữ) |
| D2 | Hai | [chương 10, mục 2](10-domain.md#2-subdomain) |
"""
CHAPTERS = {MD: "## 1. Luật\n\n<!-- khái niệm: Invariant -->\n"}


class CoverageTest(unittest.TestCase):

    def check(self, plan=PLAN, book_plan=BOOK_PLAN, concept_map=CONCEPT_MAP, chapters=CHAPTERS):
        return [str(problem) for problem in check_coverage(plan, book_plan, concept_map, chapters)]

    def assert_problem(self, problems, *words):
        [message] = problems
        for word in words:
            self.assertIn(word, message)

    def test_everything_covered_is_fine(self):
        self.assertEqual([], self.check())

    def test_case_without_a_row_is_reported(self):
        concept_map = CONCEPT_MAP.replace("| D1 |", "| X |")

        self.assert_problem(self.check(concept_map=concept_map), "docs/concept-map.md", "D1")

    def test_case_pointing_at_a_whole_chapter_is_reported(self):
        concept_map = CONCEPT_MAP.replace("12-ngon-ngu.md#1-ngôn-ngữ", "12-ngon-ngu.md")

        self.assert_problem(self.check(concept_map=concept_map), "D1")

    def test_concept_of_the_book_plan_without_a_section_is_reported_at_its_row(self):
        line = BOOK_PLAN.splitlines().index("| Invariant | Quên luật | 18 |") + 1

        self.assert_problem(self.check(chapters={MD: "## 1. Luật\n"}), f"plans/ebook.md:{line}:", "Invariant")

    def test_marker_shown_as_code_does_not_count(self):
        chapters = {MD: "```html\n<!-- khái niệm: Invariant -->\n```\n"}

        self.assert_problem(self.check(chapters=chapters), "Invariant")

    def test_code_level_concept_without_a_row_in_the_map_is_reported_at_its_row(self):
        line = PLAN.splitlines().index("| Invariant | Điều luôn đúng | Code | D2 |") + 1
        concept_map = CONCEPT_MAP.replace("| Invariant | Order |", "| Invariant khác | Order |")

        self.assert_problem(self.check(concept_map=concept_map), f"PLAN.md:{line}:", "Invariant")

    def test_name_in_the_map_may_carry_a_note_in_brackets(self):
        concept_map = CONCEPT_MAP.replace("| Invariant | Order |", "| invariant (bất biến) | Order |")

        self.assertEqual([], self.check(concept_map=concept_map))

    def test_name_may_be_the_part_in_brackets(self):
        concept_map = CONCEPT_MAP.replace("| Invariant | Order |", "| Điều luôn đúng (Invariant) | Order |")

        self.assertEqual([], self.check(concept_map=concept_map))

    def test_table_that_cannot_be_read_is_reported_instead_of_passing_silently(self):
        self.assert_problem(self.check(book_plan="## 4. Bảng khái niệm\n"), "plans/ebook.md", "không đọc được")


if __name__ == "__main__":
    unittest.main()
