import unittest
from pathlib import Path

from bookkit.structure import check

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


if __name__ == "__main__":
    unittest.main()
