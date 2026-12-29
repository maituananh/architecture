# B03. Đánh lại số chương, hoàn thiện hình thức

- **Kết quả:** file chương đánh số 01-36 theo mục lục mới; sách có hình thức để đọc thật. Bạn xem và chốt hình thức
  trước khi viết hàng loạt.
- **Đọc trước:** ebook.md mục 4; B02.
- **Cần xong trước:** B02.

## Tên file chương

| | | |
|---|---|---|
| 01-doc-the-nao | 13-domain-va-subdomain | 25-repository |
| 02-bai-toan | 14-dao-kien-thuc-nghiep-vu | 26-application-service |
| 03-tu-can-biet-truoc | 15-ubiquitous-language | 27-thuc-hanh-phong-kham |
| 04-n-layer | 16-bounded-context | 28-ddd-trong-onion |
| 05-dao-chieu-phu-thuoc | 17-context-map | 29-ddd-trong-clean |
| 06-hexagonal | 18-model-biet-giu-luat | 30-ddd-co-dang-khong |
| 07-lap-rap-va-transaction | 19-value-object | 31-domain-service-policy-specification |
| 08-crud-loi-dong-thoi | 20-entity-va-vong-doi | 32-su-kien-va-dung-tre |
| 09-onion | 21-invariant | 33-ranh-gioi-ben-ngoai |
| 10-clean | 22-aggregate | 34-cac-kien-truc-khac |
| 11-so-sanh-ba-kien-truc | 23-ranh-gioi-aggregate | 35-chon-kien-truc |
| 12-ddd-la-gi | 24-nhieu-nguoi-cung-luc | 36-bat-dau-va-cai-tao |

## Việc

- [ ] **B03.1 Đổi tên** bằng `git mv`: `00-doc-the-nao` → `01-doc-the-nao`, `01-n-layer` → `04-n-layer`. Sửa mọi
  chỗ trỏ tới: `docs/`, `book.toml`, hai comment trong `n-layer/.../OrderService.java` (dòng 37 và 133). Kiểm tra
  bằng `git grep -nE '00-doc-the-nao|01-n-layer'`: chỉ còn trong `plans/`.
- [ ] **B03.2 PDF:** bìa, tên phần chiếm riêng một trang, chương sang trang mới, đầu trang có tên chương, số trang,
  khối code có nền và không bị cắt giữa trang khi ngắn hơn 15 dòng, bảng rộng không tràn lề. File
  `book/theme/book.typ`.
- [ ] **B03.3 EPUB:** `book/theme/epub.css`: code cuộn ngang được, bảng đọc được trên màn hình nhỏ; ảnh bìa.
- [ ] **B03.4 HTML:** `book/theme/book.css`: mục lục bên trái, đọc được trên điện thoại, có chế độ tối.
- [ ] **B03.5 Trang mẫu.** `book/tests/mau.md` có đủ: tiêu đề các cấp, bảng 5 cột, code 40 dòng, sơ đồ dọc, sơ đồ
  ngang, danh sách lồng nhau. Chụp lại các trang PDF, xem từng trang.

- [ ] **B03.6 Kiểm tra khuôn chương.** `book/bookkit/structure.py`, hàm
  `check(chapter: Path, answers: Path) -> list[Problem]`, chạy cùng `--check`: mỗi chương có mục "Mục tiêu", "Lỗi
  hay gặp", "Bài tập" (từ 3 bài), "Tự kiểm tra" (đúng 5 câu), ít nhất một sơ đồ, và có mục cùng số chương trong
  `docs/phu-luc-dap-an.md`. Test: chương thiếu một câu tự kiểm tra → `Problem` nêu tên chương và mục thiếu.

## Cần bạn chốt khi duyệt
- Tên sách và tên tác giả trên bìa. Tạm dùng: "Kiến trúc phần mềm qua một bài toán: N-Layer, Hexagonal, Onion,
  Clean và DDD".
- Repo có công khai không. Có thì link tới code trong sách bấm được (`repo_url`).

## Xong khi
- `python3 book/build.py --check` không báo lỗi; `./gradlew :n-layer:check` vẫn pass.
- Bạn đã xem PDF, EPUB, HTML và chốt hình thức.
