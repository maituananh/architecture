# B26. Chương 24 Nhiều người cùng lúc, chương 25 Repository

- **Kết quả:** `docs/24-nhieu-nguoi-cung-luc.md` (D13, D24), `docs/25-repository.md` (D11).
- **Cần xong trước:** B25.
- **Đọc trước:** ebook.md chương 24, 25; ADR 006; `StockLocking`, `JpaOrderPersistenceAdapter`, `OrderMapper`,
  `InMemoryOrderRepository`; `ConcurrencyContract`.

## Việc

- [ ] **B26.1 Chương 24:** hai sơ đồ theo thời gian, một cho đơn, một cho tồn kho. Bảng chọn khoá lạc quan hay bi
  quan.
- [ ] **B26.2 Chương 24, hai cái bẫy:** `version` không tăng khi chỉ thêm dòng; deadlock khi khoá khác thứ tự.
- [ ] **B26.3 Chương 25:** repository, DAO, Spring Data; mỗi root một repository; interface nằm ở đâu trong ba kiến
  trúc.
- [ ] **B26.4 Chương 25, cái giá:** `Order`, `OrderJpaEntity`, `OrderMapper`; chỗ thoả hiệp `version`; fake để
  test.
- [ ] **B26.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Ghi lại |
|--------|------|---------|
| Bỏ khoá bi quan ở `StockItemJpaRepository` | `./gradlew :hexagonal:with-ddd:bootstrap:test --tests '*Concurrency*'`, chạy 5 lần | Test nào trong X1-X5 fail, mấy lần |
| Bỏ khoá ở `OrderJpaRepository` | như trên | như trên |
| Bỏ sắp xếp SKU trước khi khoá | như trên | X4 |

Test chạy đua có thể lúc fail lúc không. Ghi số lần, không ghi "luôn fail".

## Xong khi
- Người đọc nói được: phát hiện muộn thì mất gì, và từ đó chọn loại khoá.
