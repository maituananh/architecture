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
- [x] **B07.1 Đảo chiều từng bước với cổng thanh toán.** Trước: `OrderService` dùng thẳng class
  `FakePaymentClient`. Giữa: có interface nhưng nằm cạnh bản hiện thực. Sau: interface nằm ở phía nghiệp vụ. Ba
  hình, làm rõ bước giữa **chưa** đảo chiều.
- [x] **B07.2 Ba thứ hay lẫn:** Dependency Inversion, Dependency Injection, Inversion of Control. Một bảng, một ví
  dụ có cái này mà không có cái kia.
- [x] **B07.3 SOLID:** năm nguyên tắc, mỗi nguyên tắc một class thật trong repo và một câu "làm quá thì hỏng thế
  nào".
- [x] **B07.4 Ai canh cửa:** Gradle module chặn được gì, `verifyCoreIsPure` chặn gì, ArchUnit chặn gì. Mỗi loại một
  lần thử phá.
- [x] **B07.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá đã chạy thật
Chạy trong bản sao ngoài repo, code của bảy project không đổi.

| Thử | Kết quả |
|-----|---------|
| Dời package `payment` của `n-layer` đi rồi biên dịch | Trước: 12 lỗi. Interface cạnh bản hiện thực: vẫn 12. Interface ở `service`: 0 |
| `OrderService` tự `new FakePaymentClient()` | 78 test vẫn pass; chỉ luật ArchUnit thêm vào mới bắt được |
| Interface đã ở `service`, bỏ `public` của `FakePaymentClient` | 78 test vẫn pass; `OrderService` tự `new` thì lỗi biên dịch |
| Bỏ `@Component`, hoặc có hai `@Component` cho `PaymentGateway` | Biên dịch xanh, khởi động mới lỗi |
| `@Transactional` trong `use-cases` của `clean/without-ddd` | `package org.springframework.transaction.annotation does not exist` |
| Thêm `spring-tx` vào module đó | Biên dịch xanh; `verifyCoreIsPure` fail, liệt kê 5 thư viện |
| `use-cases` khai báo `interface-adapters` | Gradle báo `Circular dependency` |
| Controller giữ `StockGateway` | Biên dịch xanh; `controllers_do_not_call_gateways` fail |
| Cổng thanh toán quên `idempotencyKey` | 67 contract test và 35 test nghiệp vụ pass; chỉ 2 test của `FakePaymentGatewayTest` fail |
| Bài tập 2, 3, 4 | Làm thử cả ba. Hai cổng cùng ghi `matchIfMissing = true` thì khởi động lỗi vì thấy hai bean |

## Xong khi
- Người đọc nhìn hai class và một interface là nói được phụ thuộc đã đảo chiều chưa.
