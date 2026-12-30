"""Phân biệt lời văn với code trong một file Markdown."""

import re
from collections.abc import Iterator

FENCE = re.compile(r"\s*(`{3,}|~{3,})(.*)")


def with_code_flag(text: str) -> Iterator[tuple[str, bool]]:
    """Từng dòng, kèm cờ cho biết dòng đó có thuộc một khối code không. Hai dòng ``` cũng tính là code."""
    open_fence = None         # dấu ``` đang mở, None nếu không đứng trong khối code
    for line in text.splitlines(keepends=True):
        fence = FENCE.match(line)
        yield line, bool(open_fence or fence)
        if open_fence:
            if fence and fence[1].startswith(open_fence) and not fence[2].strip():
                open_fence = None
        elif fence:
            open_fence = fence[1]
