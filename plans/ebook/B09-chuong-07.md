# B09. Chương 7 Lắp ráp và transaction

- **Kết quả:** `docs/07-lap-rap-va-transaction.md`, ADR 004, ADR 005.
- **Cần xong trước:** B08.
- **Đọc trước:** ebook.md chương 7; `UseCaseConfiguration`, `SpringTransactionRunner`, `TransactionRunner`,
  `ConfirmOrderService` của `hexagonal/without-ddd`; `PLAN.md` mục 5.

## Việc

- [ ] **B09.1 Composition Root:** theo dấu một object từ `UseCaseConfiguration` tới lúc controller dùng nó.
- [ ] **B09.2 `@Bean` hay `@Service`:** bảng so sánh; ADR 004 `docs/adr/004-lap-rap-bang-bean.md`.
- [ ] **B09.3 Ba cách đặt transaction:** annotation trong lõi, lớp bọc ngoài, `TransactionRunner`. Cùng một use
  case viết ba kiểu, hai kiểu đầu là minh hoạ. ADR 005 `docs/adr/005-transaction-runner.md`.
- [ ] **B09.4 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `ConfirmOrderService` bỏ `transaction.call` | `./gradlew :hexagonal:without-ddd:application:test`, rồi `:bootstrap:test` | 1 trên 35 unit test fail, 27 contract test fail với `TransactionRequiredException` (đã chạy) |
| Quên khai báo một `@Bean` | `:bootstrap:test` | Ứng dụng không khởi động; chép nguyên văn lỗi |

## Xong khi
- Hai ADR đúng định dạng của các ADR đã có, có mục "cái giá".
