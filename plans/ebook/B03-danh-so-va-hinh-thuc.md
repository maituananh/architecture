# B03. Đánh lại số chương, hoàn thiện hình thức

- **Kết quả:** file chương đánh số 01-39 theo mục lục mới; sách có hình thức để đọc thật. Bạn xem và chốt hình thức
  trước khi viết hàng loạt.
- **Cần xong trước:** B02.
- **Đọc trước:** ebook.md mục 3 và 5; B02.

## Tên file chương

| | | |
|---|---|---|
| 01-doc-the-nao | 14-context-map | 27-hexagonal |
| 02-bai-toan | 15-model-biet-giu-luat | 28-hexagonal-co-va-khong-ddd |
| 03-n-layer | 16-value-object | 29-onion |
| 04-phu-thuoc-va-ranh-gioi | 17-entity-va-vong-doi | 30-onion-co-va-khong-ddd |
| 05-dao-chieu-phu-thuoc | 18-invariant | 31-viec-hang-ngay |
| 06-lap-rap-va-transaction | 19-aggregate | 32-so-sanh-ba-kien-truc |
| 07-kiem-thu | 20-ranh-gioi-aggregate | 33-ddd-co-dang-khong |
| 08-tu-vung-ba-kien-truc | 21-nhieu-nguoi-cung-luc | 34-domain-service-policy-specification |
| 09-ddd-la-gi | 22-repository | 35-su-kien-va-dung-tre |
| 10-domain-va-subdomain | 23-application-service | 36-ranh-gioi-ben-ngoai |
| 11-dao-kien-thuc-nghiep-vu | 24-thuc-hanh-phong-kham | 37-cac-kien-truc-khac |
| 12-ubiquitous-language | 25-clean | 38-chon-kien-truc |
| 13-bounded-context | 26-clean-co-va-khong-ddd | 39-bat-dau-va-cai-tao |

## Việc

- [x] **B03.1 Đổi tên** bằng `git mv`: `00-doc-the-nao` → `01-doc-the-nao`, `01-n-layer` → `03-n-layer`. Sửa mọi
  chỗ trỏ tới: `docs/`, `book.toml`, hai comment trong `n-layer/.../OrderService.java` (dòng 37 và 133). Kiểm tra
  bằng `git grep -nE '00-doc-the-nao|01-n-layer'`: chỉ còn trong `plans/`. Câu "Từ chương 2 sẽ có các module lõi" ở `docs/adr/001-monorepo-mot-gradle-build.md`
  sửa thành chương 5.
- [x] **B03.2 PDF:** bìa, tên phần chiếm riêng một trang, chương sang trang mới, đầu trang có tên chương, số trang,
  khối code có nền và không bị cắt giữa trang khi ngắn, bảng rộng không tràn lề. File `book/theme/book.typ`.
  - Đã làm sớm ngày 30/12/2026 theo góp ý của người dùng: trang tên phần, chương sang trang mới, bảng kẻ đủ dọc
    ngang và chia cột theo nội dung, khối code có nền (từ 30 dòng trở xuống thì không bị cắt), tên file nguồn trên
    khối code.
  - Bìa ở `book/theme/cover.typ`, dùng chung cho PDF và EPUB. Câu dẫn kết thúc bằng dấu hai chấm luôn ở cùng trang
    với code hay bảng đứng sau. Tên file trên khối code bấm được, mở file đó trên GitHub.
- [x] **B03.3 EPUB:** `book/theme/epub.css`: bảng đọc được trên màn hình nhỏ; ảnh bìa. Đổi so với kế hoạch: dòng code
  dài thì xuống dòng chứ không cuộn ngang, vì nhiều máy đọc sách không cuộn được, phần thừa sẽ mất hẳn.
- [x] **B03.4 HTML:** `book/theme/book.css`: mục lục bên trái đi theo người đọc, đọc được trên điện thoại, có chế độ
  tối. `book/theme/javadoc.xml`: chú thích `/** */` tiếng Việt không còn lốm đốm hai màu.
- [x] **B03.5 Trang mẫu.** `book/tests/mau.md` có đủ: tiêu đề các cấp, bảng 5 cột, hai khối code đặt cạnh nhau,
  code 40 dòng, sơ đồ dọc, sơ đồ ngang, danh sách lồng nhau. Chụp lại các trang PDF, xem từng trang.
- [x] **B03.6 Kiểm tra khuôn.** `book/bookkit/structure.py`, hàm
  `check(md: Path, text: str, answers: str) -> list[Problem]` (nhận sẵn nội dung, giống các hàm kiểm tra khác), chạy
  cùng `--check`:
  - Mọi chương: có mục "Mục tiêu", "Lỗi hay gặp", "Bài tập" (từ 3 bài), "Tự kiểm tra" (đúng 5 câu), ít nhất một sơ
    đồ, và có mục cùng số chương trong `docs/phu-luc-dap-an.md`.
  - Mục nào có dòng `<!-- khái niệm: Tên -->` ngay dưới tiêu đề thì phải có đủ các mục con: "Chuyện hỏng", "Vì sao
    nó ra đời", "Nó là gì", "Đừng nhầm với", "Trước và sau", "Được gì, mất gì", "Khi nào dùng, khi nào thừa". Riêng
    "Thử phá" không bắt buộc, vì có khái niệm không thử phá được.
  - Test: chương thiếu một câu tự kiểm tra → `Problem` nêu mục thiếu; khái niệm thiếu "Được gì, mất gì" → `Problem`
    nêu tên khái niệm.

  Ghi cách đánh dấu này vào `.claude/rules/book.md`.

## Người dùng đã chốt ngày 30/12/2026
- Tên sách: "Kiến trúc phần mềm: Clean, Hexagonal, Onion và DDD". Tác giả trên bìa: Mai Tuấn Anh.
- Repo công khai, nên link tới code trong sách bấm được (`repo_url`).

## Xong khi
- `python3 book/build.py --check` không báo lỗi; `./gradlew :n-layer:check` vẫn pass.
- Bạn đã xem PDF, EPUB, HTML và chốt hình thức.
