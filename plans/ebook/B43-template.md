# B43. Template dự án mới

- **Kết quả:** thư mục `template/`, chép ra ngoài repo là build và chạy được.
- **Cần xong trước:** không cần chương nào.
- **Đọc trước:** `build-logic/`; `hexagonal/without-ddd/`; `PLAN.md` mục 2.
- **Không làm:** script sinh code, nhiều biến thể.

## Việc

- [x] **B43.1 Khung:** Gradle build riêng, không nằm trong `settings.gradle.kts` của repo; sáu module Hexagonal;
  `verifyCoreIsPure`; ArchUnit; PostgreSQL và Flyway; package `com.example.app`.
- [x] **B43.2 Một use case mẫu:** tạo và xem một `Note`, đi đủ web → use case → database. Có unit test bằng fake,
  test persistence, test API.
- [x] **B43.3 `README.md`:** ba bước đổi tên package, thêm use case đầu tiên, xoá `Note`.

## Kiểm tra

Chép `template/` sang một thư mục tạm ngoài repo, chạy `./gradlew check`, rồi `bootRun` và gọi API bằng `curl`.

## Xong khi
- Bản chép ra ngoài build được mà không cần file nào của repo.
- Cho lõi dùng Spring trong template thì build dừng.

## Đã đối chiếu và chạy thật (01/01/2027)

| Việc kiểm | Kết quả |
|-----------|---------|
| `./gradlew check` trong `template/` | 15 test pass: 5 use case, 2 persistence, 5 luật ArchUnit, 3 API; không skip, không fail |
| Chép ra ngoài repo, `check --no-build-cache --rerun-tasks` | `BUILD SUCCESSFUL`, 31 task đều chạy lại |
| Bản chép: `bootRun` (`DB_PORT=55432`, `SERVER_PORT=18080`) và `curl` | Tạo 201 kèm `Location`, xem lại được, id lạ 404, tiêu đề rỗng 400 |
| Bản chép: cho module `domain` dùng `spring-context` | `:domain:verifyCoreIsPure` dừng build |
| Bản chép: đổi `Note` thành một use case khác rồi xoá `Note` | `check` xanh |
| Bản chép: xoá `Note` mà không có gì thay thế | Build dừng ở ArchUnit và ở test của `adapter-out-persistence` |

Quyết định khi làm: đề cương ghi "sáu module Hexagonal", module thứ sáu là `adapter-out-notification` (cửa ra báo tin, ghi log).
Bước 3 trong `README.md` được viết lại sau hai lần thử cuối.
