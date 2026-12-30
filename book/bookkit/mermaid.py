"""Đổi sơ đồ Mermaid trong bản thảo thành hình PNG.

PNG chứ không phải SVG: chữ trong SVG của Mermaid nằm trong thẻ foreignObject, nhiều trình đọc sách không
hiện được.
"""

import hashlib
import json
import os
import re
import struct
import subprocess
import tempfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

from bookkit import tools
from bookkit.problems import Problem

THEME = Path(__file__).resolve().parents[1] / "theme" / "mermaid.json"
DIAGRAM = re.compile(r"^```mermaid\n(.*?)^```$", re.S | re.M)
CAPTION = re.compile(r"^\s*accTitle:\s*(.+?)\s*$", re.M)

SCALE = 3                     # phóng 3 lần để in ra vẫn nét
MAX_WIDTH_CM = 16.5
MAX_HEIGHT_CM = 15
DRAWN_PT = 11.25              # cỡ chữ lúc vẽ: fontSize 15px trong mermaid.json
TEXT_PT = 9                   # cỡ chữ muốn có trên trang, nhỏ hơn chữ của bài một chút
MIN_TEXT_PT = 7               # nhỏ hơn mức này thì khó đọc
PARALLEL = 4


def replace(md: Path, text: str, images: Path) -> tuple[str, list[Problem]]:
    """Thay mỗi khối ```mermaid bằng một hình trong thư mục `images`. Vẽ hỏng thì trả về chỗ hỏng."""
    diagrams = list(DIAGRAM.finditer(text))
    if not diagrams:
        return text, []
    images.mkdir(parents=True, exist_ok=True)
    with ThreadPoolExecutor(PARALLEL) as pool:
        results = list(pool.map(lambda diagram: image_of(diagram[1], images), diagrams))

    problems = []
    for diagram, result in reversed(list(zip(diagrams, results))):       # từ cuối lên, để vị trí không lệch
        if isinstance(result, Path):
            width_px, height_px = png_size(result)
            width_cm = display_width_cm(width_px, height_px)
            message = too_small(text_size_pt(width_px, width_cm))
        else:
            message = f"sơ đồ không vẽ được: {result}"
        if message:
            line = text.count("\n", 0, diagram.start()) + 1
            problems.insert(0, Problem(md, line, message))
        else:
            image = markdown_image(diagram[1], result, width_cm)
            text = text[:diagram.start()] + image + text[diagram.end():]
    return text, problems


def image_of(code: str, images: Path) -> Path | str:
    """Trả về hình, hoặc câu báo lỗi của Mermaid. Tên hình là mã băm của nội dung, nên có rồi thì dùng lại."""
    digest = hashlib.sha256((THEME.read_text() + code).encode()).hexdigest()[:16]
    image = images / f"{digest}.png"
    if image.exists():
        return image
    with tempfile.TemporaryDirectory(dir=images.parent) as temp:
        drawn = Path(temp) / "drawn.png"
        error = draw(code, drawn)
        if error:
            return error
        drawn.rename(image)
    return image


def draw(code: str, target: Path) -> str | None:
    source = target.with_suffix(".mmd")
    source.write_text(code)
    browser = target.with_suffix(".json")
    browser.write_text(json.dumps({"executablePath": os.environ.get("CHROME_PATH", "/usr/bin/google-chrome")}))
    result = subprocess.run(
        [tools.ensure_mermaid(), "--quiet", f"--input={source}", f"--output={target}", f"--scale={SCALE}",
         f"--configFile={THEME}", f"--puppeteerConfigFile={browser}"],
        capture_output=True, text=True)
    if result.returncode == 0 and target.exists():
        return None
    message = result.stderr.strip() or result.stdout.strip()
    if "Failed to launch" in message or "Could not find Chrome" in message:
        raise tools.ToolError(f"Không mở được Chrome để vẽ sơ đồ. Đặt biến CHROME_PATH cho đúng.\n{message}")
    return "\n    ".join(message.splitlines()[:6])


def markdown_image(code: str, image: Path, width: float) -> str:
    caption = CAPTION.search(code)
    return f"![{caption[1] if caption else ''}]({image.parent.name}/{image.name}){{width={width:.1f}cm}}"


def display_width_cm(width_px: int, height_px: int) -> float:
    """Bề rộng trên trang: chữ trong mọi hình cùng cỡ TEXT_PT, trừ hình quá khổ trang thì phải thu nhỏ."""
    wanted = real_width_cm(width_px) * TEXT_PT / DRAWN_PT
    return min(MAX_WIDTH_CM, wanted, MAX_HEIGHT_CM * width_px / height_px)


def text_size_pt(width_px: int, width_cm: float) -> float:
    """Cỡ chữ trong hình khi lên trang."""
    return DRAWN_PT * width_cm / real_width_cm(width_px)


def real_width_cm(width_px: int) -> float:
    return width_px / SCALE / 96 * 2.54


def too_small(size: float) -> str | None:
    if size >= MIN_TEXT_PT:
        return None
    return (f"chữ trong sơ đồ chỉ còn {size:.1f}pt khi lên trang, cần ít nhất {MIN_TEXT_PT}pt."
            " Chia thành hai hình, bớt chữ, hoặc đổi chiều vẽ (TD, LR)")


def png_size(image: Path) -> tuple[int, int]:
    with image.open("rb") as file:
        return struct.unpack(">II", file.read(24)[16:24])
