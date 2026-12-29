# B19. Chương 16 Bounded Context

- **Kết quả:** `docs/16-bounded-context.md` (D3), ADR 008, ADR 009.
- **Cần xong trước:** B18.
- **Đọc trước:** ebook.md chương 16; package `ordering`, `inventory`, `loyalty`; các file `V*.sql`; `PLAN.md` mục 9
  (D3).
- **Nguồn:** Evans, DDD Reference; Fowler, bài BoundedContext; Verraes và Wirfs-Brock; DDD Crew, Bounded Context
  Canvas.

## Việc

- [ ] **B19.1 Mục 1-4:** chuyện `Product` 40 trường (minh hoạ), định nghĩa, một từ nhiều nghĩa, năm thứ đừng nhầm
  với bounded context.
- [ ] **B19.2 Cách tìm ranh giới:** sáu dấu hiệu, mỗi dấu hiệu áp dụng thật vào kịch bản ở chương 14.
- [ ] **B19.3 Ba cách chia cửa hàng:** ba sơ đồ, một bảng chấm. ADR 008 "kho sở hữu sản phẩm và giá", ADR 009 "hai
  context bán hàng và kho". Cả hai ghi rõ điểm yếu.
- [ ] **B19.4 Canvas** điền đủ cho `ordering` và `inventory`, kèm mẫu trống.
- [ ] **B19.5 Trong code trông thế nào, cái giá, quá to và quá nhỏ.**
- [ ] **B19.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Một class trong `ordering` dùng `StockItem` | `./gradlew :hexagonal:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | `ordering_uses_inventory_only_through_its_api` fail |
| Đổi tên sản phẩm bên kho | gọi API | Đơn cũ giữ tên cũ |

## Xong khi
- Người đọc phân biệt được bounded context với subdomain, module, microservice, mỗi cặp một câu.
