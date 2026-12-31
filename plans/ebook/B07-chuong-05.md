# B07. Chương 5 Đảo chiều phụ thuộc

- **Kết quả:** `docs/05-dao-chieu-phu-thuoc.md`.
- **Cần xong trước:** B06.
- **Đọc trước:** ebook.md mục 4 và chương 5; `docs/khai-niem/1-nen-tang.md` (N3-N6); `build-logic/`;
  `PaymentGateway`, `FakePaymentGateway` của `clean/without-ddd`.
- **Nguồn:** Robert C. Martin về Dependency Inversion và Dependency Rule; Martin Fowler, bài "Inversion of Control
  Containers and the Dependency Injection pattern".

## Việc

- [x] **B07.0 Tách cái được và cái mất** ở mọi chỗ trong sách, mỗi ý một dòng (người dùng yêu cầu khi duyệt B06).
  Quy tắc cho các chương sau ở `.claude/rules/book.md`.
- [ ] **B07.1 Đảo chiều từng bước với cổng thanh toán.** Trước: `OrderService` dùng thẳng class
  `FakePaymentClient`. Giữa: có interface nhưng nằm cạnh bản hiện thực. Sau: interface nằm ở phía nghiệp vụ. Ba
  hình, làm rõ bước giữa **chưa** đảo chiều.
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
| `@Transactional` trong `use-cases` của `clean/without-ddd` | `./gradlew :clean:without-ddd:use-cases:compileJava` | `package ... does not exist` (đã chạy trên Hexagonal, chạy lại) |
| Thêm luôn `spring-tx` vào `build.gradle.kts` của module đó | `./gradlew :clean:without-ddd:use-cases:verifyCoreIsPure` | Fail, liệt kê các thư viện lọt vào (Hexagonal: 5 thư viện, chạy lại) |

## Xong khi
- Người đọc nhìn hai class và một interface là nói được phụ thuộc đã đảo chiều chưa.
