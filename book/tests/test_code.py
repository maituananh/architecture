import unittest

from bookkit.code import source_label, tidy


class SourceLabelTest(unittest.TestCase):

    def test_repo_file_shows_its_name_and_project(self):
        self.assertEqual("Order.java, trong clean/with-ddd/entities",
                         source_label("trích", "clean/with-ddd/entities/src/main/java/com/example/shop/Order.java"))

    def test_file_outside_src_shows_its_folder(self):
        self.assertEqual("build.gradle.kts, trong n-layer", source_label("trích", "n-layer/build.gradle.kts"))

    def test_outside_project_is_named(self):
        self.assertEqual("Book.java, trong dự án library (bên ngoài)",
                         source_label("nguồn ngoài", "library src/main/java/io/pillopl/library/catalogue/Book.java"))


class TidyTest(unittest.TestCase):

    def test_common_indentation_is_removed(self):
        text = "```java\n        a();\n            b();\n\n        c();\n```\n"
        self.assertEqual("```java\na();\n    b();\n\nc();\n```\n", tidy(text))

    def test_indentation_that_not_every_line_has_is_kept(self):
        text = "```java\nclass A {\n    int b;\n}\n```\n"
        self.assertEqual(text, tidy(text))

    def test_code_inside_a_list_stays_inside_the_list(self):
        text = "- xem:\n\n  ```java\n      a();\n  ```\n"
        self.assertEqual("- xem:\n\n  ```java\n  a();\n  ```\n", tidy(text))

    def test_text_outside_code_is_kept(self):
        text = "    thụt vào\n\n- một\n  - hai\n"
        self.assertEqual(text, tidy(text))

    def test_marker_becomes_a_source_line(self):
        text = "<!-- trích: n-layer/src/main/java/A.java -->\n```java\na();\n```\n"
        self.assertEqual('{nguon="A.java, trong n-layer"}\n```java\na();\n```\n', tidy(text))

    def test_marker_inside_a_list_keeps_its_place(self):
        text = "- xem:\n\n  <!-- trích: n-layer/src/main/java/A.java -->\n  ```java\n  a();\n  ```\n"
        self.assertIn('\n  {nguon="A.java, trong n-layer"}\n  ```java\n', tidy(text))

    def test_illustration_marker_disappears(self):
        self.assertEqual("```java\na();\n```\n", tidy("<!-- minh hoạ -->\n```java\na();\n```\n"))

    def test_marker_shown_as_an_example_is_kept(self):
        text = "````markdown\n<!-- minh hoạ -->\n```java\na();\n```\n````\n"
        self.assertEqual(text, tidy(text))


if __name__ == "__main__":
    unittest.main()
