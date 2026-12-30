# B38. Chương 34 Domain Service, Policy, Specification

- **Kết quả:** `docs/34-domain-service-policy-specification.md` (D17, D25).
- **Cần xong trước:** B37.
- **Đọc trước:** ebook.md chương 34; `DiscountService`, `Promotion`, `OrderSpecification`, `MinimumSubtotal`,
  `MinimumQuantity`, `Order.applyDiscount`; `DiscountServiceTest`, `PromotionApiTest`.
- **Nguồn:** Evans, DDD Reference (Services, Specification).

## Việc

- [ ] **B38.1 D17:** ba phương án đặt luật khuyến mãi: trong `Order`, trong application service, trong Domain
  Service. Vì sao chọn cách thứ ba.
- [ ] **B38.2 Domain Service bị lạm dụng:** một ví dụ kéo hết luật ra khỏi `Order` (minh hoạ), cách nhận ra.
- [ ] **B38.3 D25:** từ một câu `if` tới Specification, chỉ ra đúng lúc câu `if` hết đủ.
- [ ] **B38.4 `Order` vẫn giữ luật cuối cùng:** giảm giá không vượt tiền hàng.
- [ ] **B38.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Đổi `and` thành chỉ lấy điều kiện đầu | `:hexagonal:with-ddd:domain:test --tests '*DiscountServiceTest*'` | Test "đủ tiền nhưng thiếu số lượng" fail |

## Xong khi
- Người đọc nói được khi nào *không* cần Domain Service.
