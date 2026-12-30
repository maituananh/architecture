# B20. Chương 20 Vẽ ranh giới aggregate

- **Kết quả:** `docs/20-ranh-gioi-aggregate.md` (D20), ADR 009, mẫu Aggregate Design Canvas.
- **Cần xong trước:** B19.
- **Đọc trước:** ebook.md chương 20; `PLAN.md` mục 5.
- **Nguồn:** Vernon, cả ba phần; DDD Crew, Aggregate Design Canvas (tìm và đọc bản gốc trước khi viết).

## Việc

- [ ] **B20.1 Mục 1-2:** kể lại câu chuyện của Vernon bằng lời của sách, đổi sang ví dụ cửa hàng; bốn lời khuyên.
- [ ] **B20.2 Quy trình sáu bước,** làm trọn một lượt cho `StockItem`.
- [ ] **B20.3 Bốn phương án tồn kho:** bốn sơ đồ, một bảng chấm theo cùng năm tiêu chí: giữ được R9 không, ai phải
  chờ ai, độ lớn khi tải, số aggregate trong một transaction, độ khó. ADR 009
  `docs/adr/009-ranh-gioi-aggregate.md`.
- [ ] **B20.4 D20:** `Order` ôm khách hàng, giao hàng, thanh toán (minh hoạ). Trước, sau, tách từng bước.
- [ ] **B20.5 Dấu hiệu sai, khi nào phá lệ, canvas** điền cho `Order` kèm mẫu trống.
- [ ] **B20.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Bảng chấm bốn phương án không có phương án nào thắng ở mọi cột.
- Người đọc làm được sáu bước với một ví dụ mới trong phần bài tập.
