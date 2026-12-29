# B22. Chương 20 Entity, định danh và vòng đời

- **Kết quả:** `docs/20-entity-va-vong-doi.md` (D6, D7, D14).
- **Cần xong trước:** B21.
- **Đọc trước:** ebook.md chương 20; `Order.createDraft`, `Order.restore`, `markPaymentFailed`; `OrderNumber`;
  `SequenceOrderNumberGenerator`; `Product`.

## Việc

- [ ] **B22.1 D6:** định danh, `equals`, ba loại định danh, ai cấp mã lúc nào.
- [ ] **B22.2 D14:** từ sơ đồ trạng thái ở chương 2 tới từng method; `PAYMENT_FAILED` là một trạng thái có luật
  riêng.
- [ ] **B22.3 D7:** hai cửa sinh ra, vì sao `restore` không kiểm tra lại.
- [ ] **B22.4 Ba chữ "Entity":** `Order` của DDD, `Order` trong `entities` của Clean, `OrderJpaEntity`, đặt cạnh
  nhau.
- [ ] **B22.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `Order.equals` so mọi trường thay vì mã | `:hexagonal:with-ddd:domain:test` và `:application:test` | Ghi lại test nào fail; không test nào fail thì đó là lỗ hổng, viết thêm một test cho D6 |
| `ship()` bỏ kiểm tra trạng thái | `:hexagonal:with-ddd:domain:test` | `followsTheLifecycle` fail |

## Xong khi
- Người đọc nhìn một class là nói được nó là Entity hay Value Object, và vì sao.
