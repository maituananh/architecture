# B08. Chương 6 Lắp ráp và transaction

- **Kết quả:** `docs/06-lap-rap-va-transaction.md`, ADR 004, ADR 005.
- **Cần xong trước:** B07.
- **Đọc trước:** ebook.md mục 4 và chương 6; `PLAN.md` mục 1 (T4, T5) và mục 5; `UseCaseConfiguration`,
  `SpringTransactionRunner`, `TransactionRunner` của `clean/without-ddd`.
- **Nguồn:** Mark Seemann về Composition Root.

## Việc

- [x] **B08.1 Composition Root:** theo dấu một object từ `UseCaseConfiguration` tới lúc controller dùng nó.
- [x] **B08.2 `@Bean` hay `@Service`:** bảng so sánh. ADR 005 `docs/adr/005-dependency-injection.md`.
- [x] **B08.3 Transaction và rollback:** vẽ từng bước xác nhận đơn, bước nào rollback trả lại được, bước nào không.
- [x] **B08.4 Ba cách đặt transaction:** annotation trong lõi, lớp bọc ngoài, `TransactionRunner`. Cùng một use
  case viết ba kiểu, hai kiểu đầu là minh hoạ. ADR 004 `docs/adr/004-transaction.md`.
- [x] **B08.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `ConfirmOrderInteractor` bỏ `transaction.call` | `./gradlew :clean:without-ddd:use-cases:test`, rồi `:bootstrap:test` | Đếm test fail ở mỗi bên. Trên Hexagonal: 1 trên 35 unit test, 27 contract test với `TransactionRequiredException` |
| Quên khai báo một `@Bean` | `./gradlew :clean:without-ddd:bootstrap:test` | Ứng dụng không khởi động; chép nguyên văn lỗi |

## Xong khi
- Hai ADR đúng định dạng của các ADR đã có, có mục "cái giá".
- Chương không cần người đọc biết Clean: chỉ nói "module lõi" và "module lắp ráp".

## Thử phá đã chạy thật
Chạy trong bản sao ngoài repo, code của bảy project không đổi.

| Thử | Kết quả |
|-----|---------|
| Bỏ `transaction.call` ở `ConfirmOrderInteractor` | 1 trên 35 test nghiệp vụ fail (mong 0, ra 2). 27 trên 67 contract test fail, gốc là `TransactionRequiredException` ở bước khoá đơn |
| Xoá `@Bean getOrder` | Biên dịch xanh; 7 test, 1 fail; 67 contract test không chạy cái nào |
| Xoá `@Bean stockOperations` | Lỗi nhắc `manageStock` trước, vì controller kho được tạo trước |
| `@Service` trong lõi | 139 còn 30 dòng cấu hình; 35 và 67 test pass; kéo theo 9 thư viện; `verifyCoreIsPure` và ArchUnit fail |
| Annotation tự viết và `@ComponentScan` | 37 dòng, mọi test pass, lõi vẫn sạch |
| Xuất giao viết theo ba cách | Cả ba pass 67 contract test. Cách 1 kéo theo 5 thư viện, luật kiến trúc fail |
| `n-layer` gọi method có `@Transactional` trong cùng class | 27 trên 67 contract test fail, cùng một gốc |
| Thu tiền xong, lưu key hỏng | HTTP 500, đơn `DRAFT`, hàng giữ 0, cổng đã thu 400.000đ. Bấm lại cùng key thì 200, không thu thêm |
| Cổng chậm 2 giây, hai đơn cùng lúc | Khác sản phẩm: 2 giây và 2 giây. Cùng sản phẩm: 2 giây và 4 giây |
| Ném exception khi thẻ bị từ chối ở `n-layer` | C5, C7, C13 fail |
| Lưu đơn mới hỏng một lần | Mã đơn nhảy từ `ORD-00000002` sang `ORD-00000004` |
| Bài tập 4, lớp bọc cho giao hàng | Mọi test pass; bỏ `@Transactional` thì chỉ L2, L4, L7 fail |

Người đọc thử nêu 14 điểm, đã sửa hết. Chưa cho đọc lại lần hai.
