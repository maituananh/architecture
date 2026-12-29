# B10. Chương 8 CRUD, đọc dữ liệu, lỗi, chạy đồng thời

- **Kết quả:** `docs/08-crud-loi-dong-thoi.md`, ADR 007.
- **Cần xong trước:** B09.
- **Đọc trước:** ebook.md chương 8; ADR 003, 006; `OrderSummaryQuery`, `ApiExceptionHandler`,
  `JpaOrderPersistenceAdapter`, `PaymentAttemptJpaEntity`.

## Việc

- [ ] **B10.1 CRUD:** thêm, sửa, tìm, xoá mềm, nhập kho hàng loạt. Đếm số file phải mở để thêm một trường vào
  `Product`, so với N-Layer.
- [ ] **B10.2 Đọc đường tắt:** `OrderSummaryQuery`, phân trang. ADR 007
  `docs/adr/007-doc-danh-sach-di-duong-tat.md`.
- [ ] **B10.3 Lỗi:** ba loại lỗi, kiểm tra định dạng ở web, kiểm tra quy tắc ở lõi, đổi sang HTTP ở một nơi.
- [ ] **B10.4 Chạy đồng thời:** khoá và Idempotency-Key khi lõi không biết JPA. Bảng: lõi *yêu cầu* gì, adapter
  *làm* thế nào.
- [ ] **B10.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Bỏ `PESSIMISTIC_FORCE_INCREMENT` | `./gradlew -p hexagonal/without-ddd check` | Chỉ 1 test persistence fail, 67 contract test vẫn pass (đã chạy) |
| `PaymentAttemptJpaEntity.isNew()` trả `false` | như trên | Chỉ 1 test persistence fail (đã chạy) |

Hai kết quả này là một bài học riêng của chương: contract test pass hết vẫn chưa chắc đúng.

## Xong khi
- Mỗi mục nói rõ có áp dụng y nguyên cho Onion và Clean không.
