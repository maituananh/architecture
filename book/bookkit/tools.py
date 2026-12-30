"""Tải Pandoc và Typst đúng phiên bản đã ghim, để máy nào dựng sách cũng ra kết quả giống nhau."""

import hashlib
import http.client
import os
import platform
import shutil
import subprocess
import sys
import tarfile
import tempfile
import threading
import urllib.request
from pathlib import Path
from typing import NamedTuple


class Tool(NamedTuple):
    version: str
    url: str
    sha256: str


class ToolError(Exception):
    """Thiếu hoặc hỏng công cụ. Không phải lỗi ở nội dung sách."""


PINNED = {
    "pandoc": Tool(
        "3.15",
        "https://github.com/jgm/pandoc/releases/download/3.15/pandoc-3.15-linux-amd64.tar.gz",
        "b1b952cf00581713d9141f571b1855bc40fc766061ea97e51bba6f48efa0ddac"),
    "typst": Tool(
        "0.15.1",
        "https://github.com/typst/typst/releases/download/v0.15.1/typst-x86_64-unknown-linux-musl.tar.xz",
        "a6d077d0a95eed5a2eba715b2dae06be954f624ccbf85758a03f389ded33118c"),
}

BOOK_DIR = Path(__file__).resolve().parents[1]
TOOLS_DIR = BOOK_DIR / ".tools"
TIMEOUT_SECONDS = 60
NPM_LOCK = threading.Lock()


def ensure(name: str) -> Path:
    """Trả về đường dẫn file chạy. Chưa có thì tải về."""
    if (platform.system(), platform.machine()) != ("Linux", "x86_64"):
        raise ToolError(f"Script dựng sách chỉ hỗ trợ Linux x86_64, "
                        f"máy này là {platform.system()} {platform.machine()}.")
    tool = PINNED[name]
    home = TOOLS_DIR / f"{name}-{tool.version}"
    if not home.exists():
        install(name, tool, home)
    return find_program(name, home)


def install(name: str, tool: Tool, home: Path) -> None:
    print(f"Đang tải {name} {tool.version}...", file=sys.stderr)
    TOOLS_DIR.mkdir(parents=True, exist_ok=True)
    # Làm mọi việc trong thư mục tạm, xong hết mới đổi tên thành thư mục thật. Nhờ vậy hỏng ở bước nào,
    # hay bị ngắt giữa chừng, cũng không để lại công cụ dở dang mà lần sau tưởng là đã có.
    with tempfile.TemporaryDirectory(dir=TOOLS_DIR) as temp:
        archive = Path(temp) / "archive"
        try:
            download(tool.url, archive)
        except (OSError, http.client.HTTPException) as error:
            raise ToolError(f"Không tải được {name} {tool.version} từ {tool.url}: {error}. "
                            f"Kiểm tra mạng rồi chạy lại.") from error
        check_sha256(name, tool, archive)
        unpacked = Path(temp) / "unpacked"
        with tarfile.open(archive) as tar:
            tar.extractall(unpacked, filter="data")
        unpacked.rename(home)


def download(url: str, target: Path) -> None:
    with urllib.request.urlopen(url, timeout=TIMEOUT_SECONDS) as response, target.open("wb") as file:
        shutil.copyfileobj(response, file)


def check_sha256(name: str, tool: Tool, archive: Path) -> None:
    with archive.open("rb") as file:
        actual = hashlib.file_digest(file, "sha256").hexdigest()
    if actual != tool.sha256:
        raise ToolError(f"Gói {name} {tool.version} tải về có sha256 không khớp, nên không dùng.\n"
                        f"  cần:       {tool.sha256}\n"
                        f"  nhận được: {actual}")


def find_program(name: str, home: Path) -> Path:
    for path in sorted(home.rglob(name)):
        if path.is_file() and os.access(path, os.X_OK):
            return path
    raise ToolError(f"Không thấy file chạy của {name} trong {home}. Xoá thư mục đó rồi chạy lại.")


def ensure_mermaid() -> Path:
    """Trả về lệnh vẽ sơ đồ. Chưa có thì cài đúng các phiên bản ghi trong package-lock.json."""
    program = BOOK_DIR / "node_modules" / ".bin" / "mmdc"
    with NPM_LOCK:            # nhiều sơ đồ vẽ cùng lúc, chỉ được cài một lần
        if not program.exists():
            install_mermaid()
    return program


def install_mermaid() -> None:
    print("Đang cài công cụ vẽ sơ đồ...", file=sys.stderr)
    # Dùng Chrome có sẵn trên máy, không tải thêm một bản riêng.
    environment = {**os.environ, "PUPPETEER_SKIP_DOWNLOAD": "1"}
    try:
        result = subprocess.run(["npm", "ci", "--no-audit", "--no-fund"], cwd=BOOK_DIR, env=environment,
                                capture_output=True, text=True)
    except FileNotFoundError as error:
        raise ToolError("Cần Node.js và npm để vẽ sơ đồ.") from error
    if result.returncode != 0:
        raise ToolError(f"Không cài được công cụ vẽ sơ đồ:\n{result.stderr}")
