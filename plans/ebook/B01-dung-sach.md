# B01. Một lệnh ra PDF, EPUB, HTML

- **Kết quả:** `python3 book/build.py` tạo `book/build/kien-truc.pdf`, `.epub`, `.html` từ hai chương và phụ lục
  đang có. Chưa cần đẹp.
- **Đọc trước:** ebook.md mục 2.
- **Không làm:** vẽ sơ đồ, sửa link, kiểm tra code trích (B02); đổi tên file chương (B03).

## Đã thử ngày 29/12/2026, ngoài repo

- Pandoc 3.15 và Typst 0.15.1 dựng chương N-Layer thành PDF 11 trang và EPUB trong chưa tới một giây. Font Noto
  Serif, Noto Sans Mono đủ dấu tiếng Việt.
- Máy có Python 3.14 nhưng không có `pip`, `venv`. Vì vậy script **chỉ dùng thư viện chuẩn**, test bằng `unittest`.

## File

| File | Việc |
|------|------|
| `book/book.toml` | Tên sách, các phần, thứ tự chương |
| `book/build.py` | Lệnh chạy, chỉ đọc tham số và gọi `bookkit` |
| `book/bookkit/tools.py` | Tải và kiểm tra Pandoc, Typst |
| `book/bookkit/manifest.py` | Đọc `book.toml` |
| `book/bookkit/prepare.py` | Từ file gốc tạo bản nháp để đưa cho Pandoc |
| `book/bookkit/render.py` | Gọi Pandoc, Typst |
| `book/tests/test_*.py` | Test |

## Giao diện giữa các file

```python
# tools.py
PINNED = {
    "pandoc": Tool("3.15", "https://github.com/jgm/pandoc/releases/download/3.15/pandoc-3.15-linux-amd64.tar.gz",
                   "b1b952cf00581713d9141f571b1855bc40fc766061ea97e51bba6f48efa0ddac"),
    "typst": Tool("0.15.1", "https://github.com/typst/typst/releases/download/v0.15.1/typst-x86_64-unknown-linux-musl.tar.xz",
                  "a6d077d0a95eed5a2eba715b2dae06be954f624ccbf85758a03f389ded33118c"),
}
def ensure(name: str) -> Path          # đường dẫn file chạy, trong book/.tools/<name>-<version>/

# manifest.py
Part(title: str, chapters: tuple[Path, ...])
Book(title: str, subtitle: str, author: str, lang: str, repo_url: str | None, root: Path, parts: tuple[Part, ...])
def load(toml: Path) -> Book            # ManifestError nếu thiếu file hoặc một file xuất hiện hai lần

# prepare.py
def shift_headings(text: str, by: int = 1) -> str
def prepare(book: Book, work: Path) -> list[Path]   # mỗi phần thêm một file chỉ có tiêu đề phần

# render.py
def render(book: Book, sources: list[Path], fmt: str, out: Path) -> Path   # fmt: "pdf" | "epub" | "html"; out: thư mục
```

## Việc

- [x] **B01.1 Tải công cụ.** Test trước:
  - `test_wrong_checksum_is_rejected`: tải từ `file://` một gói có sha256 sai → `ToolError`, thư mục `book/.tools/`
    không còn gì của gói đó;
  - `test_second_call_does_not_download`: gọi `ensure` lần hai khi đã có → không gọi hàm tải;
  - `test_other_platform`: không phải Linux x86_64 → `ToolError`, thông báo ghi rõ chỉ hỗ trợ Linux x86_64.
- [x] **B01.2 Đọc `book.toml`.** Mỗi phần là một `[[part]]` có `title` và
  `chapters = ["docs/00-doc-the-nao.md", ...]`. Test: thiếu file → `ManifestError` ghi tên file; trùng file →
  `ManifestError`; đọc đúng thứ tự.
- [x] **B01.3 Tiêu đề phần và chương.** Phần là cấp 1, chương thành cấp 2. Test cho `shift_headings`:

  ```python
  def test_comment_in_code_block_is_not_a_heading(self):
      text = "# Chương\n\n```bash\n# cài đặt\n./gradlew check\n```\n"
      self.assertEqual("## Chương\n\n```bash\n# cài đặt\n./gradlew check\n```\n", shift_headings(text))
  ```

- [x] **B01.4 Dựng ba định dạng.** Pandoc chạy với `-f gfm+attributes+implicit_figures --file-scope --toc`,
  `lang=vi`; PDF khổ A4, `mainfont` Noto Serif, `codefont` Noto Sans Mono; EPUB `--split-level=2`; HTML một file
  (`--embed-resources --standalone`). Test chạy thật với một sách hai chương nhỏ: PDF có `%PDF`, EPUB mở được bằng
  `zipfile`, HTML chứa chữ "Đảo chiều".
- [x] **B01.5 Lệnh.** `python3 book/build.py [pdf|epub|html ...]`, bỏ trống là cả ba. Mã thoát: 0 xong, 1 lỗi nội
  dung, 2 lỗi công cụ. In đường dẫn từng file đã tạo.
- [x] **B01.6** Thêm `book/.tools/`, `node_modules/`, `__pycache__/` vào `.gitignore` (`build/` đã có). Ghi lệnh vào `CLAUDE.md`.

## Kiểm tra

```bash
python3 -m unittest discover -s book/tests -t book     # tất cả pass
python3 book/build.py                                  # in ra ba đường dẫn
```

## Xong khi
- Ba file mở được. Mục lục có tên phần và tên chương, chữ tiếng Việt không vỡ. Sơ đồ còn hiện dạng chữ là đúng ở
  bước này.
- Không có mạng thì báo lỗi rõ ràng, không để lại công cụ tải dở.

## Ghi lại (30/12/2026)

- `Book` có thêm `root`, thư mục gốc của repo: bản nháp phải giữ đúng cây thư mục thì link giữa các chương mới đúng.
- Pandoc phải nhận đường dẫn **tương đối**. Nó lấy đường dẫn file làm mã của từng mục; đưa đường dẫn tuyệt đối thì
  tên thư mục trên máy lọt vào sách. Có test giữ điều này.
- Pandoc chỉ nhận ra link giữa hai chương khi link ghi đúng y như đường dẫn đã đưa vào, ví dụ `docs/01-n-layer.md`.
  Bản thảo ghi `01-n-layer.md` nên bây giờ link giữa các chương chưa bấm được; B02.2 phải đổi sang dạng kia.
- Noto Serif không có `→`, `≤`, `★`; Typst tự lấy từ font Libertinus đi kèm, hiện đúng. Chọn font ở B03 thì xem lại.
- Để B03 sửa: bảng không ngắt qua trang nên có trang trống nửa dưới (trang 16), và mục lục PDF dài gần bốn trang.
