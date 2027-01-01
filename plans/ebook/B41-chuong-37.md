# B41. Chương 37 Bản đồ các kiến trúc khác

- **Kết quả:** `docs/37-cac-kien-truc-khac.md`: bảy kiến trúc, không có code trong repo.
- **Cần xong trước:** B40.
- **Đọc trước:** ebook.md chương 37; `docs/khai-niem/7-mo-rong.md`.
- **Nguồn:** với mỗi kiến trúc, đọc bài của người đặt tên hoặc mô tả nó kỹ nhất, ghi vào ebook.md mục 8 trước khi
  viết.

## Việc

- [x] **B41.1 Ba nhóm:** tổ chức code trong một ứng dụng; chia thành nhiều phần chạy riêng; cách lưu và truyền dữ
  liệu. Một hình cho thấy chúng dùng chung được.
- [x] **B41.2 Nhóm một:** Modular Monolith, Vertical Slice, Microkernel.
- [x] **B41.3 Nhóm hai và ba:** Microservices, Event-Driven, CQRS, Event Sourcing. Saga và Outbox giải thích ngắn.
- [x] **B41.4 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

Mỗi kiến trúc hai tới ba trang, cùng khuôn: vấn đề, sơ đồ, ví dụ với cửa hàng này, ưu, nhược, dấu hiệu cần đến,
quan hệ với bốn kiến trúc đã học.

## Xong khi
- Mỗi kiến trúc có ví dụ là chính cửa hàng này, không phải ví dụ chung chung.
- Chương nói rõ: phần này viết theo tài liệu, không có thử nghiệm trong repo.

## Đã đối chiếu và chạy thật (01/01/2027)

| Việc | Kết quả |
|------|---------|
| Đọc nguồn trước khi viết | 12 trang, ghi ở `plans/ebook.md` mục 8. Chương Microkernel của Richards không đọc được |
| Biên dịch hai đoạn Java minh hoạ (Event Sourcing, `ServiceLoader`) với class giả | `javac` 21 biên dịch được |
| Đối chiếu đoạn trích và các câu nói về repo | `--check` sạch; `Discount` là `sealed`, sáu trạng thái đơn |
| Dựng sách | PDF trang 479 đến 493; link HTML, EPUB không hỏng |

Chương này viết theo tài liệu, không có thử nghiệm trong repo.

Người đọc thử nêu 2 chỗ nặng, 6 chỗ vừa và nhiều chỗ nhẹ; đã sửa. Hai chỗ nặng ở đoạn Outbox: dẫn tới "đoạn SQL minh hoạ"
không có ở chương 35, và nói lỗ mất tin chỉ có khi bên nghe là ứng dụng khác, trong khi repo đang có nó. Chưa cho đọc lại lần
hai.
