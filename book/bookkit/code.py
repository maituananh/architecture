"""Dọn khối code trong bản thảo: bỏ phần thụt lề thừa, đổi dòng đánh dấu nguồn thành dòng chữ người đọc thấy."""

import re
import textwrap

FENCE = re.compile(r"(\s*)(`{3,}|~{3,})(.*)")
MARKER = re.compile(r"(\s*)<!--\s*(trích|nguồn ngoài|minh hoạ)(?::\s*(.+?))?\s*-->\s*$")


def tidy(text: str) -> str:
    result = []
    body = []                 # các dòng của khối code đang đọc
    fence = None              # dòng mở khối code, None nếu không đứng trong khối code
    for line in text.splitlines(keepends=True):
        match = FENCE.match(line)
        if fence:
            if match and match[2].startswith(fence[2]) and not match[3].strip():
                result += [*dedent(body, fence[1]), line]
                body, fence = [], None
            else:
                body.append(line)
        elif match:
            fence = match
            result.append(line)
        elif marker := MARKER.match(line):
            if marker[2] != "minh hoạ":      # code minh hoạ đã tự nói trong lời hoặc trong comment
                result.append(f'{marker[1]}{{nguon="{source_label(marker[2], marker[3])}"}}\n')
        else:
            result.append(line)
    return "".join(result + body)


def dedent(lines: list[str], indent: str) -> list[str]:
    """Code trích từ giữa class thường thụt vào rất sâu, để nguyên thì dòng dài bị gãy trên trang giấy."""
    text = textwrap.dedent("".join(lines))
    return [indent + line if line.strip() else line for line in text.splitlines(keepends=True)]


def source_label(kind: str, target: str) -> str:
    """Tên file, kèm chỗ để tìm: đường dẫn đầy đủ quá dài để in, mà tên file là đủ để mở trong IDE."""
    if kind == "nguồn ngoài":
        project, path = target.split(" ", 1)
        return f"{path.rsplit('/', 1)[-1]}, trong dự án {project} (bên ngoài)"
    folder, name = target.rsplit("/", 1)
    return f"{name}, trong {folder.split('/src/')[0]}"
