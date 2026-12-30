# B43. Template dự án mới

- **Kết quả:** thư mục `template/`, chép ra ngoài repo là build và chạy được.
- **Cần xong trước:** không cần chương nào.
- **Đọc trước:** `build-logic/`; `hexagonal/without-ddd/`; `PLAN.md` mục 2.
- **Không làm:** script sinh code, nhiều biến thể.

## Việc

- [ ] **B43.1 Khung:** Gradle build riêng, không nằm trong `settings.gradle.kts` của repo; sáu module Hexagonal;
  `verifyCoreIsPure`; ArchUnit; PostgreSQL và Flyway; package `com.example.app`.
- [ ] **B43.2 Một use case mẫu:** tạo và xem một `Note`, đi đủ web → use case → database. Có unit test bằng fake,
  test persistence, test API.
- [ ] **B43.3 `README.md`:** ba bước đổi tên package, thêm use case đầu tiên, xoá `Note`.

## Kiểm tra

Chép `template/` sang một thư mục tạm ngoài repo, chạy `./gradlew check`, rồi `bootRun` và gọi API bằng `curl`.

## Xong khi
- Bản chép ra ngoài build được mà không cần file nào của repo.
- Cho lõi dùng Spring trong template thì build dừng.
