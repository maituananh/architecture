import csv
import subprocess
import tempfile
import unittest
from pathlib import Path

from experiments import count


def git(repo, *args):
    subprocess.run(
        ["git", "-C", str(repo), "-c", "user.name=t", "-c", "user.email=t@example.com", *args],
        check=True,
        capture_output=True,
    )


def write(repo, path, text):
    target = repo / path
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(text)


class CountTest(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.repo = Path(folder.name)
        git(self.repo, "init", "-q", "-b", "main")
        self.core = "clean/without-ddd/entities/src/main/java/A.java"
        self.adapter = "clean/without-ddd/interface-adapters/src/main/java/B.java"
        self.old = "clean/without-ddd/interface-adapters/src/main/java/Old.java"
        for path in (self.core, self.adapter, self.old):
            write(self.repo, path, "1\n")
        git(self.repo, "add", "-A")
        git(self.repo, "commit", "-qm", "base")
        git(self.repo, "checkout", "-qb", "exp")

    def commit(self):
        git(self.repo, "add", "-A")
        git(self.repo, "commit", "-qm", "change")

    def test_counts_modified_added_deleted_test_and_core_files(self):
        write(self.repo, self.core, "2\n")
        write(self.repo, self.adapter, "2\n")
        write(self.repo, "clean/without-ddd/bootstrap/build.gradle.kts", "new\n")
        write(self.repo, "clean/without-ddd/use-cases/src/test/java/T.java", "new\n")
        (self.repo / self.old).unlink()
        write(self.repo, "docs/outside.md", "not part of the project\n")
        self.commit()

        row = count.count(self.repo, "jdbc", "clean/without-ddd", "main", "exp")

        self.assertEqual(
            (2, 1, 1, 1, 1),
            tuple(row[name] for name in
                  ("main_modified", "main_added", "main_deleted", "test_changed", "core_changed")),
        )

    def test_a_renamed_file_counts_as_one_deleted_and_one_added(self):
        git(self.repo, "mv", self.old, "clean/without-ddd/interface-adapters/src/main/java/New.java")
        self.commit()

        row = count.count(self.repo, "jdbc", "clean/without-ddd", "main", "exp")

        self.assertEqual((0, 1, 1), (row["main_modified"], row["main_added"], row["main_deleted"]))

    def test_core_of_n_layer_is_service_and_entity_only(self):
        self.assertTrue(count.is_core("n-layer", "n-layer/src/main/java/com/example/shop/service/S.java"))
        self.assertTrue(count.is_core("n-layer", "n-layer/src/main/java/com/example/shop/entity/E.java"))
        self.assertFalse(count.is_core("n-layer", "n-layer/src/main/java/com/example/shop/repository/R.java"))

    def test_unknown_project_is_refused(self):
        with self.assertRaises(ValueError):
            count.is_core("elsewhere", "elsewhere/src/main/java/X.java")

    def test_running_again_replaces_the_row_instead_of_adding_one(self):
        table = self.repo / "experiments.csv"
        row = dict.fromkeys(count.COLUMNS, 0) | {"experiment": "jdbc", "project": "n-layer", "note": "a"}
        count.save(table, row)
        count.save(table, row | {"project": "clean/without-ddd"})
        count.save(table, row | {"note": "có dấu, có phẩy"})

        with table.open(newline="", encoding="utf-8") as handle:
            rows = list(csv.DictReader(handle))

        self.assertEqual(
            [("clean/without-ddd", "a"), ("n-layer", "có dấu, có phẩy")],
            [(r["project"], r["note"]) for r in rows],
        )


if __name__ == "__main__":
    unittest.main()
