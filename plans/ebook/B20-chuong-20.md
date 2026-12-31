# B20. Chương 20 Vẽ ranh giới aggregate

- **Kết quả:** `docs/20-ranh-gioi-aggregate.md` (D20), ADR 009, mẫu Aggregate Design Canvas.
- **Cần xong trước:** B19.
- **Đọc trước:** ebook.md chương 20; `PLAN.md` mục 5.
- **Nguồn:** Vernon, cả ba phần; DDD Crew, Aggregate Design Canvas (tìm và đọc bản gốc trước khi viết).

## Việc

- [x] **B20.1 Mục 1-2:** kể lại câu chuyện của Vernon bằng lời của sách, đổi sang ví dụ cửa hàng; bốn lời khuyên.
- [x] **B20.2 Quy trình sáu bước,** làm trọn một lượt cho `StockItem`.
- [x] **B20.3 Bốn phương án tồn kho:** bốn sơ đồ, một bảng chấm theo cùng năm tiêu chí: giữ được R9 không, ai phải
  chờ ai, độ lớn khi tải, số aggregate trong một transaction, độ khó. ADR 009
  `docs/adr/009-ranh-gioi-aggregate.md`.
- [x] **B20.4 D20:** `Order` ôm khách hàng, giao hàng, thanh toán (minh hoạ). Trước, sau, tách từng bước.
- [x] **B20.5 Dấu hiệu sai, khi nào phá lệ, canvas** điền cho `Order` kèm mẫu trống.
- [x] **B20.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Bảng chấm bốn phương án không có phương án nào thắng ở mọi cột.
- Người đọc làm được sáu bước với một ví dụ mới trong phần bài tập.

## Đã đối chiếu và chạy thật

| Kiểm tra (PostgreSQL 16.14 tạm, gõ đúng SQL của chương) | Kết quả |
|--------------------------------------------------------|---------|
| A: hai đơn đọc rồi ghi, không khoá | Cả hai commit, `reserved` = 1 |
| B: khoá một dòng `warehouse`, người mua quần | `lock timeout` |
| C: người mua quần | Không phải chờ |
| C: hai đơn mua áo, `for update` | Đơn sau chờ rồi đọc được 1 |
| D: hai lượt giữ dưới `read committed` | Tổng giữ 2, tồn 1 |
| D dưới `serializable` | Một bên lỗi `could not serialize access`; chạy lại chèn 0 dòng |

Người đọc thử nêu 10 điểm nặng và vừa cùng 9 điểm nhẹ, đã sửa. Nặng nhất: chương chưa cho thấy C chặn được bán lố, bài tập
4 không ra kết quả như đáp án vì bảng còn dữ liệu cũ, và R10 biến mất khỏi bảng chấm. Chưa cho đọc lại lần hai. Chưa đọc
`LICENSE.md` của Aggregate Design Canvas: trang repo và README ghi hai giấy phép khác nhau, sách chỉ ghi nguồn và viết lại
tên chín ô bằng tiếng Việt.
