# B14. Chương 13 Bounded Context

- **Kết quả:** `docs/13-bounded-context.md` (D3), ADR 008.
- **Cần xong trước:** B13.
- **Đọc trước:** ebook.md chương 13; package `ordering`, `inventory` của `clean/with-ddd`; `loyalty` của
  `hexagonal/with-ddd`; các file `V*.sql`; `PLAN.md` mục 9 (D3).
- **Nguồn:** Evans, DDD Reference; Fowler, bài BoundedContext; Verraes và Wirfs-Brock; DDD Crew, Bounded Context
  Canvas.

## Việc

- [ ] **B14.1 Mục 1-4:** chuyện `Product` 40 trường (minh hoạ), định nghĩa, một từ nhiều nghĩa, năm thứ đừng nhầm
  với bounded context.
- [ ] **B14.2 Cách tìm ranh giới:** sáu dấu hiệu, mỗi dấu hiệu áp dụng thật vào kịch bản ở chương 11.
- [ ] **B14.3 Ba cách chia cửa hàng:** ba sơ đồ, một bảng chấm. ADR 008 `docs/adr/008-ranh-gioi-context.md`: vì sao
  hai vùng, vì sao kho sở hữu sản phẩm và giá, điểm yếu của lựa chọn đó.
- [ ] **B14.4 Canvas** điền đủ cho `ordering` và `inventory`, kèm mẫu trống.
- [ ] **B14.5 Trong code trông thế nào, được gì, mất gì, quá to và quá nhỏ.**
- [ ] **B14.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Một class trong `ordering` dùng `StockItem` | `./gradlew :clean:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | `ordering_uses_inventory_only_through_its_api` fail |
| Đổi tên sản phẩm bên kho | chạy `clean/with-ddd`, gọi API | Đơn cũ giữ tên cũ |

## Xong khi
- Người đọc phân biệt được bounded context với subdomain, module, microservice, mỗi cặp một câu.
