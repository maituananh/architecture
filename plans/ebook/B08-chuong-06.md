# B08. Chương 6 Lắp ráp và transaction

- **Kết quả:** `docs/06-lap-rap-va-transaction.md`, ADR 004, ADR 005.
- **Cần xong trước:** B07.
- **Đọc trước:** ebook.md mục 4 và chương 6; `PLAN.md` mục 1 (T4, T5) và mục 5; `UseCaseConfiguration`,
  `SpringTransactionRunner`, `TransactionRunner` của `clean/without-ddd`.
- **Nguồn:** Mark Seemann về Composition Root.

## Việc

- [ ] **B08.1 Composition Root:** theo dấu một object từ `UseCaseConfiguration` tới lúc controller dùng nó.
- [ ] **B08.2 `@Bean` hay `@Service`:** bảng so sánh. ADR 005 `docs/adr/005-dependency-injection.md`.
- [ ] **B08.3 Transaction và rollback:** vẽ từng bước xác nhận đơn, bước nào rollback trả lại được, bước nào không.
- [ ] **B08.4 Ba cách đặt transaction:** annotation trong lõi, lớp bọc ngoài, `TransactionRunner`. Cùng một use
  case viết ba kiểu, hai kiểu đầu là minh hoạ. ADR 004 `docs/adr/004-transaction.md`.
- [ ] **B08.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `ConfirmOrderInteractor` bỏ `transaction.call` | `./gradlew :clean:without-ddd:use-cases:test`, rồi `:bootstrap:test` | Đếm test fail ở mỗi bên. Trên Hexagonal: 1 trên 35 unit test, 27 contract test với `TransactionRequiredException` |
| Quên khai báo một `@Bean` | `./gradlew :clean:without-ddd:bootstrap:test` | Ứng dụng không khởi động; chép nguyên văn lỗi |

## Xong khi
- Hai ADR đúng định dạng của các ADR đã có, có mục "cái giá".
- Chương không cần người đọc biết Clean: chỉ nói "module lõi" và "module lắp ráp".
