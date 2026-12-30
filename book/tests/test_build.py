import contextlib
import io
import tempfile
import unittest
from pathlib import Path
from unittest import mock

import build
from bookkit import tools
from bookkit.tools import ToolError


class BuildTest(unittest.TestCase):

    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.toml = self.root / "book" / "book.toml"
        self.toml.parent.mkdir()
        (self.root / "docs").mkdir()
        (self.root / "docs/mot.md").write_text("# Chương một\n")
        self.toml.write_text("""
title = "Sách thử"
subtitle = ""
author = ""
lang = "vi"

[[part]]
title = "Phần I"
chapters = ["docs/mot.md"]
""")
        self.out = self.root / "book" / "build"
        for name, value in (("MANIFEST", self.toml), ("OUT", self.out)):
            patcher = mock.patch.object(build, name, value)
            patcher.start()
            self.addCleanup(patcher.stop)

    def run_build(self, *args):
        """Trả về (mã thoát, stdout, stderr)."""
        out, err = io.StringIO(), io.StringIO()
        with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
            code = build.main(list(args))
        return code, out.getvalue(), err.getvalue()

    def test_without_arguments_builds_all_formats(self):
        code, out, _ = self.run_build()

        self.assertEqual(0, code)
        self.assertEqual([str(self.out / f"kien-truc.{fmt}") for fmt in ("pdf", "epub", "html")], out.splitlines())
        for line in out.splitlines():
            self.assertTrue(Path(line).is_file(), line)

    def test_builds_only_the_requested_format(self):
        code, out, _ = self.run_build("html")

        self.assertEqual(0, code)
        self.assertEqual([str(self.out / "kien-truc.html")], out.splitlines())

    def test_content_error_exits_with_1(self):
        (self.root / "docs/mot.md").unlink()

        code, _, err = self.run_build("html")

        self.assertEqual(1, code)
        self.assertIn("docs/mot.md", err)

    def test_tool_error_exits_with_2(self):
        with mock.patch.object(tools, "ensure", side_effect=ToolError("không có mạng")):
            code, _, err = self.run_build("html")

        self.assertEqual(2, code)
        self.assertIn("không có mạng", err)


if __name__ == "__main__":
    unittest.main()
