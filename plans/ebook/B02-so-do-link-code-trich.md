# B02. Sơ đồ, link, code trích

- **Kết quả:** sơ đồ Mermaid thành hình; link trong sách bấm được; sách không ra nếu code trích lệch với repo.
- **Đọc trước:** B01; `docs/01-n-layer.md` (có đủ các loại link, sơ đồ, code trích).
- **Cần xong trước:** B01.

## Đã thử ngày 29/12/2026, ngoài repo

- `@mermaid-js/mermaid-cli` 12.2.0 vẽ được bằng Chrome có sẵn (`/usr/bin/google-chrome`), chữ Việt đúng. Bản SVG có
  `foreignObject`, nhiều trình đọc không hiện chữ, nên dùng **PNG** phóng 3 lần.
- Hình để nguyên cỡ thì chiếm cả trang, làm trống nửa trang trước đó. Phải giới hạn cỡ.
- `--file-scope` xử lý đúng link có `#mục`, kể cả khi hai chương cùng có mục "Mục tiêu". Link tới cả chương
  (`[chương 1](01-n-layer.md)`) thì Typst báo lỗi `label does not exist` và không ra PDF.

## Giao diện

```python
# problems.py
Problem(file: Path, line: int, message: str)

# mermaid.py
def replace(md: Path, text: str, images: Path) -> tuple[str, list[Problem]]
def display_width_cm(width_px: int, height_px: int) -> float   # rộng tối đa 15 cm, cao tối đa 10 cm, giữ tỉ lệ

# links.py
def slug(heading: str) -> str                                  # cùng quy tắc với GitHub
def resolve(md: Path, text: str, book: Book, repo: Path) -> tuple[str, list[Problem]]

# snippets.py
def check(md: Path, text: str, repo: Path) -> list[Problem]
```

## Việc

- [ ] **B02.1 Sơ đồ.** `book/package.json` và `package-lock.json` ghim `@mermaid-js/mermaid-cli` 12.2.0; cài bằng
  `npm ci` với `PUPPETEER_SKIP_DOWNLOAD=1`; đường dẫn Chrome lấy từ biến `CHROME_PATH`, mặc định
  `/usr/bin/google-chrome`.
  - Tên hình là sha256 của nội dung sơ đồ, đặt trong `book/build/img/`, có rồi thì không vẽ lại. Vẽ tối đa 4 hình
    cùng lúc.
  - Test `display_width_cm`: hình 3000×1000 → 15; hình 1000×2000 → 5.
  - Test: sơ đồ sai cú pháp → `Problem` có đúng file và số dòng, không tạo hình trống.
- [ ] **B02.2 Link.** Bốn loại, mỗi loại một test:

  | Link trong bản thảo | Trong sách |
  |---------------------|------------|
  | tới một mục của chương khác | giữ nguyên, kiểm tra mục có tồn tại |
  | tới cả một chương | thêm `#` và slug của tiêu đề chương |
  | tới file code, ADR, thư mục | có `repo_url` thì thành link tới GitHub; không có thì chỉ còn chữ |
  | `http...` | giữ nguyên |

  Link tới file code thì gom vào mục **"File nhắc tới trong chương"** tự sinh ở cuối chương, ghi đường dẫn đầy đủ,
  để người đọc bản in vẫn tìm được. Đường dẫn không tồn tại → `Problem`.
- [ ] **B02.3 Code trích.** Ngay trên mỗi khối `java`, `kotlin`, `sql` phải có một trong hai dòng (GitHub không
  hiện chúng):

  ```markdown
  <!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
  <!-- minh hoạ -->
  ```

  So từng dòng, bỏ khoảng trắng đầu dòng, theo đúng thứ tự trong file thật. Dòng bắt đầu bằng `// ...` được bỏ qua;
  dòng có `/* ... */` chỉ so phần đứng trước nó. Test:
  - `test_changed_line_is_reported`: một dòng khác file thật → `Problem` đúng số dòng;
  - `test_elided_lines_are_allowed`: có `// ...` ở giữa → không lỗi;
  - `test_wrong_order_is_reported`: hai dòng đảo chỗ → `Problem`;
  - `test_block_without_marker_is_reported`: thiếu cả hai dòng → `Problem`.
- [ ] **B02.4 Lệnh kiểm tra.** `python3 book/build.py --check` chỉ kiểm tra, in mọi lỗi dạng `file:dòng: nội dung`,
  mã thoát 1 nếu có lỗi. Dựng sách luôn kiểm tra trước. File trong `docs/` theo mẫu `NN-*.md` mà không có trong
  `book.toml` thì in cảnh báo.
- [ ] **B02.5 Đánh dấu tài liệu đang có.** 46 khối `java` trong `docs/`: 5 ở chương N-Layer, 40 ở
  `docs/khai-niem/`, 1 ở phụ lục đáp án. Khối trong `docs/khai-niem/` đang mất thụt lề, sửa lại cho đúng luôn.
- [ ] **B02.6** Ghi hai dòng đánh dấu ở B02.3 vào `.claude/rules/book.md`.

## Kiểm tra

```bash
python3 -m unittest discover -s book/tests -t book
python3 book/build.py --check        # không in lỗi nào
python3 book/build.py                # chạy lần hai không vẽ lại hình
```

## Xong khi
- Trong PDF, bấm link sang chương khác thì tới đúng mục; không sơ đồ nào chiếm quá nửa trang.
- Sửa thử một dòng trong `OrderService.java` mà sách đang trích: build dừng và chỉ đúng dòng. Rồi `git restore`.
