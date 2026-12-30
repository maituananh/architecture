"""Một chỗ sai trong bản thảo."""

from pathlib import Path
from typing import NamedTuple


class Problem(NamedTuple):
    file: Path
    line: int
    message: str

    def __str__(self) -> str:
        return f"{self.file}:{self.line}: {self.message}"
