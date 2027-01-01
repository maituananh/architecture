# B38. Chương 35 Domain Service, Policy, Specification

- **Kết quả:** `docs/35-domain-service-policy-specification.md` (D17, D25).
- **Cần xong trước:** B37.
- **Đọc trước:** ebook.md chương 35; `DiscountService`, `Promotion`, `OrderSpecification`, `MinimumSubtotal`,
  `MinimumQuantity`, `Order.applyDiscount`; `DiscountServiceTest`, `PromotionApiTest`.
- **Nguồn:** Evans, DDD Reference (Services, Specification).

## Việc

- [x] **B38.1 D17:** ba phương án đặt luật khuyến mãi: trong `Order`, trong application service, trong Domain
  Service. Vì sao chọn cách thứ ba.
- [x] **B38.2 Domain Service bị lạm dụng:** một ví dụ kéo hết luật ra khỏi `Order` (minh hoạ), cách nhận ra.
- [x] **B38.3 D25:** từ một câu `if` tới Specification, chỉ ra đúng lúc câu `if` hết đủ.
- [x] **B38.4 `Order` vẫn giữ luật cuối cùng:** giảm giá không vượt tiền hàng.
- [x] **B38.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Đổi `and` thành chỉ lấy điều kiện đầu | `:hexagonal:with-ddd:domain:test --tests '*DiscountServiceTest*'` | Test "đủ tiền nhưng thiếu số lượng" fail |

## Xong khi
- Người đọc nói được khi nào *không* cần Domain Service.

## Đã đối chiếu và chạy thật (31/12/2026)

| Việc | Kết quả |
|------|---------|
| Thử phá `and` chỉ lấy vế đầu | `DiscountServiceTest`: 1 trong 4 test đỏ (được giảm 80.000đ thay vì 0) |
| Xoá `reprice` ở use case thêm dòng | 2 test HTTP đỏ, test của `domain` và `application` xanh |
| Xoá `reprice` ở use case bỏ dòng | `check` vẫn xanh |
| Xoá câu `if` trong `applyDiscount` | `check` vẫn xanh; giảm 150 phần trăm được ghi vào đơn, chỉ nổ ở `total()` |
| Đơn mang mã không còn trong danh sách | Thêm dòng: 400. Xác nhận: được, thu theo mức giảm cũ |
| Thêm chương trình `GIAM5` | Sửa một file, `check` xanh |
| Nguồn Specification | *DDD Reference* không có mục này (trích chữ từ PDF); dẫn bài *Specifications* của Evans và Fowler |

Người đọc thử nêu 1 chỗ nặng, 8 chỗ vừa, 10 chỗ nhẹ; đã sửa. Chưa cho đọc lại lần hai.
