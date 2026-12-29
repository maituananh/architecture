# B07. Chương 5 Đảo chiều phụ thuộc

- **Kết quả:** `docs/05-dao-chieu-phu-thuoc.md`.
- **Cần xong trước:** B06.
- **Đọc trước:** ebook.md chương 5; `docs/khai-niem/1-nen-tang.md` (N3-N6); `build-logic/`.
- **Nguồn:** Robert C. Martin về Dependency Inversion và Dependency Rule; Martin Fowler, bài "Inversion of Control
  Containers and the Dependency Injection pattern".

## Việc

- [ ] **B07.1 Đảo chiều từng bước với cổng thanh toán.** Ba hình trước, giữa, sau. Điểm phải làm rõ: có interface
  chưa đủ, interface phải nằm ở phía người cần dùng.
- [ ] **B07.2 Ba thứ hay lẫn:** Dependency Inversion, Dependency Injection, Inversion of Control. Một bảng, một ví
  dụ có cái này mà không có cái kia.
- [ ] **B07.3 SOLID:** năm nguyên tắc, mỗi nguyên tắc một class thật trong repo và một câu "làm quá thì hỏng thế
  nào".
- [ ] **B07.4 Ai canh cửa:** Gradle module chặn được gì, `verifyCoreIsPure` chặn gì, ArchUnit chặn gì. Mỗi loại một
  lần thử phá.
- [ ] **B07.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `@Transactional` trong `application` của `hexagonal/without-ddd` | `./gradlew :hexagonal:without-ddd:application:compileJava` | `package ... does not exist` (đã chạy) |
| Thêm luôn `spring-tx` vào `build.gradle.kts` của module đó | `./gradlew :hexagonal:without-ddd:application:verifyCoreIsPure` | Fail, liệt kê 5 thư viện (đã chạy) |

## Xong khi
- Người đọc nhìn hai class và một interface là nói được phụ thuộc đã đảo chiều chưa.
