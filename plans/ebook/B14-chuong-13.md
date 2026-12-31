# B14. Chương 13 Bounded Context

- **Kết quả:** `docs/13-bounded-context.md` (D3), ADR 008.
- **Cần xong trước:** B13.
- **Đọc trước:** ebook.md chương 13; package `ordering`, `inventory` của `clean/with-ddd`; `loyalty` của
  `hexagonal/with-ddd`; các file `V*.sql`; `PLAN.md` mục 9 (D3).
- **Nguồn:** Evans, DDD Reference; Fowler, bài BoundedContext; Verraes và Wirfs-Brock; DDD Crew, Bounded Context
  Canvas.

## Việc

- [x] **B14.1 Mục 1-4:** chuyện `Product` 40 trường (minh hoạ), định nghĩa, một từ nhiều nghĩa, năm thứ đừng nhầm
  với bounded context.
- [x] **B14.2 Cách tìm ranh giới:** sáu dấu hiệu, mỗi dấu hiệu áp dụng thật vào kịch bản ở chương 11.
- [x] **B14.3 Ba cách chia cửa hàng:** ba sơ đồ, một bảng chấm. ADR 008 `docs/adr/008-ranh-gioi-context.md`: vì sao
  hai vùng, vì sao kho sở hữu sản phẩm và giá, điểm yếu của lựa chọn đó.
- [x] **B14.4 Canvas** điền đủ cho `ordering` và `inventory`, kèm mẫu trống.
- [x] **B14.5 Trong code trông thế nào, được gì, mất gì, quá to và quá nhỏ.**
- [x] **B14.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Một class trong `ordering` dùng `StockItem` | `./gradlew :clean:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | `ordering_uses_inventory_only_through_its_api` fail |
| Đổi tên sản phẩm bên kho | chạy `clean/with-ddd`, gọi API | Đơn cũ giữ tên cũ |

## Xong khi
- Người đọc phân biệt được bounded context với subdomain, module, microservice, mỗi cặp một câu.

## Đã đối chiếu và chạy thật

| Kiểm tra | Kết quả |
|----------|---------|
| `Order` nhận `StockItem` | Compile được, `ordering_uses_inventory_only_through_its_api` fail |
| `StockItem` nhận `Order` | Compile được, `inventory_does_not_know_ordering` fail |
| `Order` đọc `Stock` ở `clean/without-ddd` | Cả 6 luật vẫn pass: ở đó không ai cản |
| Đổi tên, đổi giá sản phẩm sau khi đã vào đơn | Đơn cũ giữ tên cũ ở cả `clean/with-ddd` lẫn `n-layer`: công của R6 |
| Ghi thẳng mã `MA-LA` vào bảng dòng đơn | `n-layer` bị khoá ngoại chặn; `clean/with-ddd` lọt, tổng thành 401.000 |
| Tách vùng danh mục trên bản sao | 33 trên 141 file, bên bán hàng sửa 1 file, 112 test pass |

Người đọc thử nêu 20 điểm, đã sửa. Nặng nhất: bản nháp lấy "bên bán hàng chỉ sửa 1 file" làm bằng chứng cho bounded context, trong khi bản không có DDD
cũng chỉ có một file như vậy. Sách giờ nói thẳng điều đó. Chưa cho đọc lại lần hai.
