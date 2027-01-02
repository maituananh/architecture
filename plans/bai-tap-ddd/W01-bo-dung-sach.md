# W01. Bộ dựng sách dựng được cuốn thứ hai

- **Kết quả:** `python3 book/build.py --book bai-tap` ra `book/build/bai-tap-ddd.pdf`, `.epub`, `.html`. Lệnh cũ `python3 book/build.py` ra cuốn cũ y
  như trước.
- **Đọc trước:** [README](README.md); mục 2, 3, 8 của [kế hoạch](../bai-tap-ddd.md); `book/build.py`, `book/bookkit/manifest.py`, `prepare.py`,
  `render.py`, `structure.py`, `book/theme/cover.typ`.
- **Không làm:** viết bài nào. Phase này chỉ cần một cặp đề, lời giải ngắn để thử, xoá đi sau khi W02 có bài thật.
- **Ràng buộc:** Python chỉ dùng thư viện chuẩn, test bằng `unittest`. Lời báo lỗi bằng tiếng Việt, nêu file và dòng.

## Chỗ đang ghi cứng cho một cuốn

| File | Đang ghi cứng |
|------|---------------|
| `build.py` | `MANIFEST = HERE / "book.toml"`, thư mục nháp `OUT / "work"` |
| `render.py` | Tên file ra `kien-truc.{fmt}`, bìa `cover.typ` (dùng ở hai chỗ: PDF và ảnh bìa EPUB) |
| `prepare.py` | `ANSWERS = "docs/phu-luc-dap-an.md"`; `coverage()` chạy mỗi khi có `PLAN.md`, nên cuốn mới sẽ bị báo thiếu hết các khái niệm của cuốn cũ |
| `manifest.py` | `unlisted_chapters` chỉ nhìn `docs/NN-*.md` |
| `structure.py` | Khuôn chương của `docs/NN-*.md`. Giữ nguyên, không đụng |

## Giao diện

```python
# manifest.py: Book thêm ba trường. Giá trị mặc định là của cuốn cũ, nên book.toml không phải sửa.
output: str = "kien-truc"       # tên file ra
kind: str = "kien-truc"         # "kien-truc" | "bai-tap": dùng bộ kiểm khuôn nào
cover: str = "cover.typ"        # file trong book/theme/

# build.py
--book kien-truc | bai-tap      # mặc định kien-truc đọc book.toml; bai-tap đọc bai-tap.toml
                                # nháp của cuốn mới ở OUT / "work-bai-tap", không đè lên "work"

# workbook.py (file mới)
def check(md: Path, text: str, root: Path) -> list[Problem]    # md là bai-tap/de/NN-*.md hoặc bai-tap/giai/NN-*.md
def unlisted(book: Book) -> list[Path]                         # file trong bai-tap/ chưa ghi vào bai-tap.toml
```

## Khuôn mà `workbook.check` giữ

| File | Phải có |
|------|---------|
| `de/NN-*.md` | Tiêu đề `# Bài N. Tên`, N khớp số trong tên file. Năm mục cấp 2: "Khách nói", "Bạn hỏi thêm", "Việc của bạn", "Kẹt thì đọc", "Tự chấm". Bảng hỏi đáp từ 12 dòng có số thứ tự. "Kẹt thì đọc" đúng 3 ý, "Tự chấm" đúng 5 câu. Có file cùng tên trong `giai/`, và có link tới nó |
| `giai/NN-*.md` | Tiêu đề `# Lời giải bài N. Tên`. Năm mục cấp 2: "Phần 1. Phân tích yêu cầu", "Phần 2. Vẽ bounded context", "Phần 3. Gọi tên từng thứ", "Phần 4. Code mô phỏng", "Phần 5. Khác mà vẫn đúng". Từ 3 hình. Trong phần 3 có bảng mà cột đầu tên "Là gì", cột cuối tên "Vì sao", và không dòng nào để trống cột cuối. Có link về đề |

`giai/nhin-lai-N.md`, `mo-dau/` và `phu-luc/` không theo khuôn nào, chỉ kiểm link, code trích và hình như mọi file khác.

## Việc

- [x] **W01.1 Hai cuốn, một lệnh.** Trước khi sửa: dựng cuốn cũ, lưu `pdftotext` của PDF và file HTML ra thư mục tạm để so. Test trước, trong
  `test_manifest.py`, `test_build.py`, `test_render.py`:
  - `test_defaults_describe_the_first_book`: `book.toml` không có ba khoá mới thì `output`, `kind`, `cover` ra giá trị mặc định;
  - `test_second_book_has_its_own_output`: `--book bai-tap html` tạo `bai-tap-ddd.html`, không tạo `kien-truc.html`, nháp nằm ở `work-bai-tap`;
  - `test_unknown_book`: `--book khong-co` thoát mã 2.
- [x] **W01.2 Kiểm khuôn cuốn mới.** `book/bookkit/workbook.py` và `book/tests/test_workbook.py`. Mỗi ô ở bảng khuôn trên là một test: bản mẫu đủ
  thì không lỗi, bỏ đúng một thứ thì ra đúng một lỗi, có số dòng. `prepare()` chọn bộ kiểm theo `book.kind`; `coverage()` chỉ chạy khi
  `kind == "kien-truc"`.
- [x] **W01.3 `book/bai-tap.toml`.** Các phần theo thứ tự: Mở đầu; Đề bài chặng 1 tới 5; Lời giải chặng 1 tới 5; Phụ lục. Phần nào chưa có chương
  thì chưa ghi vào. Tên sách, bìa, tác giả, `repo_url` theo mục 8 của kế hoạch. Khoá mới: `output = "bai-tap-ddd"`, `kind = "bai-tap"`,
  `cover = "cover-bai-tap.typ"`.
- [x] **W01.4 Bìa.** `book/theme/cover-bai-tap.typ`, chữ tiếng Anh, cùng khổ, màu và font với `cover.typ`. Hình: lưới 30 ô đánh số 1 tới 30, năm hàng
  là năm chặng, màu đậm dần theo chặng. Mở cả PDF lẫn EPUB xem bìa.
- [x] **W01.5 Quy tắc viết.** Tạo `.claude/rules/bai-tap.md` với `paths: ["bai-tap/**/*.md", "exercises/ddd-workbook/**"]`. Nội dung: các khuôn ở trên;
  người đọc không bắt buộc đã đọc cuốn trước; được và mất không chung dòng, không chung bảng; code trích có dòng `<!-- trích: ... -->`; kết quả là của
  lần chạy thật; quy ước code và quy ước vẽ thì dẫn sang `plans/bai-tap-ddd/README.md`, không chép lại.
- [x] **W01.6 Chốt.** Thêm lệnh mới vào mục "Lệnh" của `CLAUDE.md`, thêm `bai-tap/` vào mục "Thư mục". Cập nhật bảng ở README, `PROGRESS.md`.

## Xong khi

- `python3 -m unittest discover -s book/tests -t book` qua: 137 test cũ còn nguyên, cộng test mới.
- Cuốn cũ dựng lại: `pdftotext` của PDF và file HTML giống hệt bản lưu ở W01.1.
- Cuốn mới dựng ra đủ ba định dạng từ cặp đề, lời giải thử; `--check` bắt được một cặp cố tình làm thiếu.
- Chưa dừng. Làm tiếp [W02](W02-bai-01.md).

## Biết trước để khỏi vướng

- `web_address()` tạo link `blob/main/...`. Chương mới chưa push thì link trên GitHub chưa mở được; đó là bình thường, không phải lỗi.
- Link từ cuốn này sang chương của cuốn trước: `links.resolve` coi là file ngoài sách, đổi thành link GitHub và bỏ phần `#mục`. Vì vậy trong lời văn
  phải ghi rõ "chương 20 cuốn Kiến trúc phần mềm", đừng chỉ viết "xem ở đây".
- Hình được vẽ bằng Chrome, mỗi hình vài giây, có nhớ đệm theo nội dung. Lần dựng đầu chậm, các lần sau nhanh.
- Shell là zsh: glob không khớp file nào thì cả lệnh bị bỏ. Để glob trong dấu nháy.

## Đã làm, và chỗ khác với bản thiết kế (02/01/2027)

- 169 test qua: 137 test cũ còn nguyên, 32 test mới. Cuốn cũ dựng lại: chữ trong PDF và file HTML giống hệt bản lưu trước khi sửa; EPUB chỉ
  khác mã sách và giờ dựng, hai thứ lần nào cũng đổi.
- Thêm khoá `toc_depth`, ngoài ba khoá đã định. Mục lục ba cấp liệt kê "Khách nói", "Bạn hỏi thêm"... cho từng bài, nhân 60 chương thì dài
  bảy tám trang mà không thêm gì. Cuốn bài tập dùng hai cấp: phần và bài.
- Mục cuối bài ghi "File nhắc tới trong bài", cuốn cũ vẫn ghi "trong chương".
- Bảng hỏi đáp phải đánh số liền nhau từ 1, vì lời giải chỉ về đề bằng số lượt.
- `kind` lạ thì báo lỗi, khỏi kiểm nhầm khuôn.
- Tên phần là "Đề chặng 1. ..." và "Lời giải chặng 1. ...": ghi "Đề bài. Chặng 1: ..." thì rớt một chữ xuống dòng.
