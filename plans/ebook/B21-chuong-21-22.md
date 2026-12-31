# B21. Chương 21 Nhiều người cùng lúc, chương 22 Repository

- **Kết quả:** `docs/21-nhieu-nguoi-cung-luc.md` (D13, D24), `docs/22-repository.md` (D11), ADR 007.
- **Cần xong trước:** B20.
- **Đọc trước:** ebook.md chương 21, 22; ADR 006; `StockLocking`, `JpaOrderGateway`, `OrderJpaEntity`,
  `OrderMapper`, `InMemoryOrderGateway` của `clean/with-ddd`; `OrderRepository` của `onion/with-ddd`;
  `ConcurrencyContract`.
- **Nguồn:** Evans, DDD Reference (Repositories); Fowler, *Patterns of Enterprise Application Architecture*
  (Repository, Optimistic và Pessimistic Offline Lock).

## Việc

- [x] **B21.1 Chương 21:** hai sơ đồ theo thời gian, một cho đơn, một cho tồn kho. Bảng chọn khoá lạc quan hay bi
  quan, mỗi loại được gì, mất gì.
- [x] **B21.2 Chương 21, hai cái bẫy:** `version` không tăng khi chỉ thêm dòng; deadlock khi khoá khác thứ tự.
- [x] **B21.3 Chương 22:** repository, DAO, Spring Data; mỗi root một repository. Trích interface `OrderRepository`
  của Onion, ghi chú Clean gọi nó là `OrderGateway`.
- [x] **B21.4 Chương 22, cái giá:** `Order`, `OrderJpaEntity`, `OrderMapper`; chỗ thoả hiệp `version`; fake để
  test. ADR 007 `docs/adr/007-tach-jpa-entity.md`.
- [x] **B21.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Ghi lại |
|--------|------|---------|
| Bỏ khoá bi quan ở `StockItemJpaRepository` | `./gradlew :clean:with-ddd:bootstrap:test --tests '*Concurrency*'`, chạy 5 lần | Test nào trong X1-X5 fail, mấy lần |
| Bỏ khoá ở `OrderJpaRepository` | như trên | như trên |
| Bỏ sắp xếp SKU trước khi khoá | như trên | X4 |

Test chạy đua có thể lúc fail lúc không. Ghi số lần, không ghi "luôn fail".

## Xong khi
- Người đọc nói được: phát hiện muộn thì mất gì, và từ đó chọn loại khoá.

## Đã đối chiếu và chạy thật

| Kiểm tra (`clean/with-ddd`, trên bản sao) | Kết quả |
|--------------------------------------------|---------|
| `ConcurrencyContract`, code nguyên bản, 5 lần | 25/25 pass |
| Bỏ khoá ở `StockItemJpaRepository`, 5 lần | X1, X4 đỏ 5/5 |
| Bỏ khoá ở `OrderJpaRepository`, 5 lần | X2, X3, X5 đỏ 5/5; X3 thu tiền 2 lần |
| Chỉ bỏ `order by s.sku` | Không test nào đỏ |
| Khoá từng mặt hàng theo thứ tự dòng đơn | X4 đỏ 5/5, `deadlock detected` |
| Bỏ so version trong `JpaOrderGateway.save` | Chỉ một test của `JpaGatewayTest` đỏ; 78 test `bootstrap` còn lại pass |
| Bỏ buộc tăng version khi chỉ đổi dòng | Chỉ một test D13 đỏ; 78 test pass |
| Quên `save` với fake trả bản chép, fake trả thẳng object | 4/8 đỏ; 8/8 xanh; `bootstrap` 14 đỏ cả hai |
| `@Entity` trên `Order` | Không biên dịch: `package jakarta.persistence does not exist` |
| Ba lời hứa của interface, test thẳng vào fake | Cả ba đỏ; sửa fake của đơn và payment thì 8 test cũ vẫn pass |

Người đọc thử: chương 21 nêu khoảng 21 điểm (5 nặng, 6 vừa, còn lại nhẹ), chương 22 nêu 18 điểm (4 nặng, 7 vừa, 7 nhẹ),
đã sửa. Riêng điểm 18 chỉ sửa trong sách: chú thích ở `onion/with-ddd/.../OrderRepository.java` dòng 15 gọi tên class
`OrderSpringDataRepository` cho `n-layer`, trong khi `n-layer` dùng `OrderJpaRepository`; chưa sửa code. Chưa cho đọc lại
lần hai.
