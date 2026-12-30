import contextlib
import hashlib
import io
import tarfile
import tempfile
import unittest
from pathlib import Path
from unittest import mock

from bookkit import tools
from bookkit.tools import Tool, ToolError


class EnsureTest(unittest.TestCase):

    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.temp = Path(temp.name)
        self.tools_dir = self.temp / ".tools"
        self.replace(tools, "TOOLS_DIR", self.tools_dir)
        self.enterContext(contextlib.redirect_stderr(io.StringIO()))    # giấu dòng "Đang tải..."

        # Gói giả, cùng hình dạng với gói thật: file chạy nằm trong một thư mục con.
        program = self.temp / "demo"
        program.write_text("#!/bin/sh\necho demo\n")
        program.chmod(0o755)
        self.archive = self.temp / "demo.tar.gz"
        with tarfile.open(self.archive, "w:gz") as tar:
            tar.add(program, arcname="demo-1.0/bin/demo")

    def replace(self, target, name, value):
        patcher = mock.patch.object(target, name, value)
        patcher.start()
        self.addCleanup(patcher.stop)

    def pin(self, url=None, sha256=None):
        right_sha256 = hashlib.sha256(self.archive.read_bytes()).hexdigest()
        self.replace(tools, "PINNED", {
            "demo": Tool("1.0", url or self.archive.as_uri(), sha256 or right_sha256)
        })

    def assert_nothing_left(self):
        self.assertEqual([], list(self.tools_dir.glob("*")))

    def test_returns_an_executable_file(self):
        self.pin()

        path = tools.ensure("demo")

        self.assertEqual(self.tools_dir / "demo-1.0/demo-1.0/bin/demo", path)
        self.assertTrue(path.stat().st_mode & 0o100, "file phải chạy được")

    def test_wrong_checksum_is_rejected(self):
        self.pin(sha256="0" * 64)

        with self.assertRaisesRegex(ToolError, "sha256"):
            tools.ensure("demo")

        self.assert_nothing_left()

    def test_second_call_does_not_download(self):
        self.pin()
        first = tools.ensure("demo")

        with mock.patch.object(tools, "download") as download:
            second = tools.ensure("demo")

        download.assert_not_called()
        self.assertEqual(first, second)

    def test_failed_download_leaves_nothing(self):
        self.pin(url=(self.temp / "khong-co.tar.gz").as_uri())

        with self.assertRaisesRegex(ToolError, "Không tải được demo 1.0"):
            tools.ensure("demo")

        self.assert_nothing_left()

    def test_other_platform(self):
        self.pin()

        for system, machine in [("Darwin", "arm64"), ("Linux", "aarch64"), ("Windows", "AMD64")]:
            with self.subTest(system=system, machine=machine), \
                    mock.patch("platform.system", return_value=system), \
                    mock.patch("platform.machine", return_value=machine), \
                    self.assertRaisesRegex(ToolError, "chỉ hỗ trợ Linux x86_64"):
                tools.ensure("demo")


if __name__ == "__main__":
    unittest.main()
