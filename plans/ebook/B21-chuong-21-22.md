# B21. Chương 21 Nhiều người cùng lúc, chương 22 Repository

- **Kết quả:** `docs/21-nhieu-nguoi-cung-luc.md` (D13, D24), `docs/22-repository.md` (D11), ADR 007.
- **Cần xong trước:** B20.
- **Đọc trước:** ebook.md chương 21, 22; ADR 006; `StockLocking`, `JpaOrderGateway`, `OrderJpaEntity`,
  `OrderMapper`, `InMemoryOrderGateway` của `clean/with-ddd`; `OrderRepository` của `onion/with-ddd`;
  `ConcurrencyContract`.
- **Nguồn:** Evans, DDD Reference (Repositories); Fowler, *Patterns of Enterprise Application Architecture*
  (Repository, Optimistic và Pessimistic Offline Lock).

## Việc

- [ ] **B21.1 Chương 21:** hai sơ đồ theo thời gian, một cho đơn, một cho tồn kho. Bảng chọn khoá lạc quan hay bi
  quan, mỗi loại được gì, mất gì.
- [ ] **B21.2 Chương 21, hai cái bẫy:** `version` không tăng khi chỉ thêm dòng; deadlock khi khoá khác thứ tự.
- [ ] **B21.3 Chương 22:** repository, DAO, Spring Data; mỗi root một repository. Trích interface `OrderRepository`
  của Onion, ghi chú Clean gọi nó là `OrderGateway`.
- [ ] **B21.4 Chương 22, cái giá:** `Order`, `OrderJpaEntity`, `OrderMapper`; chỗ thoả hiệp `version`; fake để
  test. ADR 007 `docs/adr/007-tach-jpa-entity.md`.
- [ ] **B21.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Ghi lại |
|--------|------|---------|
| Bỏ khoá bi quan ở `StockItemJpaRepository` | `./gradlew :clean:with-ddd:bootstrap:test --tests '*Concurrency*'`, chạy 5 lần | Test nào trong X1-X5 fail, mấy lần |
| Bỏ khoá ở `OrderJpaRepository` | như trên | như trên |
| Bỏ sắp xếp SKU trước khi khoá | như trên | X4 |

Test chạy đua có thể lúc fail lúc không. Ghi số lần, không ghi "luôn fail".

## Xong khi
- Người đọc nói được: phát hiện muộn thì mất gì, và từ đó chọn loại khoá.
