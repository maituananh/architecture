# B17. Chương 17 Entity, định danh và vòng đời

- **Kết quả:** `docs/17-entity-va-vong-doi.md` (D6, D7, D14).
- **Cần xong trước:** B16.
- **Đọc trước:** ebook.md chương 17; `Order.createDraft`, `Order.restore`, `markPaymentFailed`, `OrderNumber`,
  `SequenceOrderNumberGenerator`, `Product` của `clean/with-ddd`.
- **Nguồn:** Evans, DDD Reference (Entities, Factories).

## Việc

- [ ] **B17.1 D6:** định danh, `equals`, ba loại định danh, ai cấp mã lúc nào.
- [ ] **B17.2 D14:** từ sơ đồ trạng thái ở chương 2 tới từng method; `PAYMENT_FAILED` là một trạng thái có luật
  riêng.
- [ ] **B17.3 D7, Factory:** hai cửa sinh ra, vì sao `restore` không kiểm tra lại.
- [ ] **B17.4 Ba chữ "Entity"** nhắc lại từ chương 8, lần này đặt ba class thật cạnh nhau và chỉ ra chỗ khác.
- [ ] **B17.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `Order.equals` so mọi trường thay vì mã | `./gradlew :clean:with-ddd:entities:test :clean:with-ddd:use-cases:test` | Ghi lại test nào fail; không test nào fail thì đó là lỗ hổng, viết thêm một test cho D6 ở cả ba bản `with-ddd` |
| `ship()` bỏ kiểm tra trạng thái | `./gradlew :clean:with-ddd:entities:test` | `followsTheLifecycle` fail |

## Xong khi
- Người đọc nhìn một class là nói được nó là Entity hay Value Object, và vì sao.
