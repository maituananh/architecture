import tempfile
import unittest
from pathlib import Path

from bookkit.snippets import check

MD = Path("docs/mot.md")
SOURCE = """package shop;

class Order {

    void confirm() {
        ensureEditable();
        status = CONFIRMED;
        save(
                this,
                now());
    }

    void cancel() {
        ensureEditable();
        status = CANCELLED;
    }
}
"""


class SnippetsTest(unittest.TestCase):

    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        (self.root / "Order.java").write_text(SOURCE)

    def check(self, *code, marker="<!-- trích: Order.java -->", language="java"):
        """Khối code bắt đầu ở dòng 3, dòng code đầu tiên là dòng 4."""
        return check(MD, "\n".join(["Lời văn.", marker, f"```{language}", *code, "```", ""]), self.root)

    def assert_problem(self, problems, line, message):
        [problem] = problems
        self.assertEqual((MD, line), (problem.file, problem.line))
        self.assertIn(message, problem.message)

    def test_exact_quote_is_fine_whatever_its_indentation(self):
        self.assertEqual([], self.check("void confirm() {", "    ensureEditable();", "    status = CONFIRMED;"))

    def test_blank_lines_do_not_matter(self):
        self.assertEqual([], self.check("class Order {", "void confirm() {", "", "ensureEditable();"))

    def test_changed_line_is_reported(self):
        self.assert_problem(self.check("void confirm() {", "    ensureEditable();", "    status = SHIPPED;"),
                            6, "status = SHIPPED;")

    def test_wrong_order_is_reported(self):
        self.assert_problem(self.check("void confirm() {", "    status = CONFIRMED;", "    ensureEditable();"),
                            5, "status = CONFIRMED;")

    def test_elided_lines_are_allowed(self):
        self.assertEqual([], self.check("void confirm() {", "    // ...", "}", "// ... huỷ đơn", "    status = CANCELLED;"))

    def test_skipping_a_line_without_saying_so_is_reported(self):
        self.assert_problem(self.check("void confirm() {", "    status = CONFIRMED;"), 5, "// ...")

    def test_rest_of_a_line_and_its_arguments_may_be_elided(self):
        self.assertEqual([], self.check("status = CONFIRMED;", "save(/* ... */);", "}"))

    def test_quote_may_start_with_a_line_that_appears_twice(self):
        self.assertEqual([], self.check("ensureEditable();", "status = CANCELLED;"))

    def test_block_without_marker_is_reported(self):
        for language in ("java", "kotlin", "sql"):
            with self.subTest(language):
                self.assert_problem(self.check("int a;", marker="", language=language), 3, "<!-- trích: ")

    def test_marker_must_touch_its_block(self):
        self.assert_problem(self.check("class Order {", marker="<!-- trích: Order.java -->\n"), 2, "ngay trên")

    def test_misspelled_marker_does_not_count(self):
        self.assert_problem(self.check("class Order {", marker="<!-- trich: Order.java -->"), 3, "<!-- trích: ")

    def test_marker_without_a_path_is_reported(self):
        self.assert_problem(self.check("class Order {", marker="<!-- trích -->"), 2, "đường dẫn")
        self.assert_problem(self.check("class Order {", marker="<!-- nguồn ngoài: library -->"), 2, "đường dẫn")

    def test_missing_file_is_reported(self):
        self.assert_problem(self.check("class A {", marker="<!-- trích: A.java -->"), 2, "A.java")

    def test_illustration_and_outside_code_are_not_compared(self):
        for marker in ("<!-- minh hoạ -->", "<!-- nguồn ngoài: library src/main/java/Book.java -->"):
            with self.subTest(marker):
                self.assertEqual([], self.check("class Khac {", marker=marker))

    def test_other_languages_need_no_marker(self):
        self.assertEqual([], self.check("./gradlew check", marker="", language="bash"))

    def test_block_inside_a_list(self):
        text = "- Xem:\n\n  <!-- trích: Order.java -->\n  ```java\n  void confirm() {\n      sai();\n  ```\n"

        self.assert_problem(check(MD, text, self.root), 6, "sai();")


if __name__ == "__main__":
    unittest.main()
