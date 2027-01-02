# architecture

Dự án để HỌC: một bài toán đơn hàng và tồn kho, viết 7 lần (N-Layer; Hexagonal, Onion,
Clean, mỗi kiến trúc có bản without-ddd và with-ddd), kèm tài liệu để biên tập thành sách.
Người đọc biết Java, Spring Boot cơ bản và N-Layer, chưa biết phần còn lại.

## Đang ở đâu
@PROGRESS.md

## Đọc gì
- `prompt.md`: yêu cầu gốc của người dùng.
- `PLAN.md`: quyết định đã chốt. Đọc đúng mục cần: 3 nghiệp vụ, 4 API, 5 transaction và khoá,
  6 contract test, 7 cấu trúc và tên class, 8 khái niệm, 9 case DDD.
- `plans/phase-NN-*.md`: việc phải làm của từng phase code (đã xong phần code).
- `plans/ebook/README.md`: bảng theo dõi phase viết sách B01-B47, quy trình viết một chương.
- `plans/ebook.md`: nội dung từng chương của sách. Đọc đúng chương đang viết.
- `plans/bai-tap-ddd/README.md`: cuốn thứ hai, sách bài tập DDD: bảng theo dõi phase W01-W23, quy trình, quy ước. Nội dung 30 bài ở
  `plans/bai-tap-ddd.md`.

## Quy tắc luôn áp dụng
- Mỗi lần chỉ làm một phase. Hết phase thì dừng, báo cáo, chờ duyệt. Không tự sang phase sau.
- Điều đã chốt trong `PLAN.md` muốn đổi phải hỏi trước.
- Phải chọn giữa code ngắn, khéo và code dễ hiểu thì chọn dễ hiểu.
- Code tiếng Anh; comment, tài liệu, `@DisplayName`, commit message tiếng Việt.
- Bảy project độc lập: không project nào phụ thuộc project khác, không tạo module "common".
  Code lặp giữa các project là chủ ý, không gộp lại.
- Không dùng Lombok, MapStruct, message broker, Outbox, Saga, Event Sourcing.
- Viết test trước, thấy nó fail đúng lý do, rồi mới viết code.
- Chỉ báo xong khi đã chạy thật và thấy pass. Không chạy được thì nói rõ.
- Commit nhỏ, bắt đầu bằng mã việc hoặc mã case: `B06.2: ...`, `D9: ...`. Không push khi chưa
  được yêu cầu.

## Lệnh (dùng được từ khi xong việc 1.1, 1.2)
- Kiểm tra một project: `./gradlew -p hexagonal/without-ddd check`
- Chạy một project: `./gradlew :hexagonal:without-ddd:bootstrap:bootRun`
- Một nhóm contract test: `./gradlew :n-layer:test --tests '*OrderConfirmation*'`
- Kiểm tra cả repo: `./gradlew check`
- Dựng sách: `python3 book/build.py [pdf|epub|html]`, kết quả ở `book/build/`. Cuốn bài tập: thêm `--book bai-tap`
- Kiểm tra bản thảo (khuôn chương, link, code trích, sơ đồ): `python3 book/build.py --check`, và `python3 book/build.py --book bai-tap --check`
- Test của script dựng sách: `python3 -m unittest discover -s book/tests -t book`

## Thư mục
- `n-layer/`, `hexagonal/`, `onion/`, `clean/`: code, tạo dần theo phase.
- `contract-tests/`: test API dùng chung, gọi qua HTTP.
- `docs/`: các chương sách, `adr/`, `concept-map.md`.
- `bai-tap/`: cuốn thứ hai, sách bài tập DDD: `mo-dau/`, `de/`, `giai/`, `phu-luc/`.
- `exercises/`: bài mẫu và bài giải của bài tập trong sách, Java thuần, không thuộc bảy project.
- `book/`: script dựng sách, thứ tự chương ở `book/book.toml` và `book/bai-tap.toml`.
- `.claude/rules/`: quy tắc theo loại file, tự nạp khi mở file tương ứng.
- `.claude/skills/`: `/phase`, `/check-phase`, `/ddd-case`.
