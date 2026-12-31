# B36. Chương 32 So sánh ba kiến trúc

- **Kết quả:** `docs/32-so-sanh-ba-kien-truc.md`.
- **Cần xong trước:** B35.
- **Đọc trước:** ebook.md chương 32; `book/data/experiments.csv`; bảng ưu nhược điểm ở chương 3, 25, 27, 29.

## Việc

- [x] **B36.1 Bảng tra tên:** lấy lại bảng ở chương 8, thêm cột "đặt ở module nào". Mỗi ô là một class thật.
- [x] **B36.2 Bốn sơ đồ xác nhận đơn** đặt cạnh nhau, và danh sách những gì giống hệt.
- [x] **B36.3 Giống và khác thật sự.** Tách ba nhóm: khác về tên gọi, khác về chỗ đặt, khác về bản chất.
- [x] **B36.4 Hai thử nghiệm B25, B26:** bảng 8 lượt từ CSV, mỗi lượt một câu giải thích vì sao ra con số đó.
- [x] **B36.5 Kết luận:** mỗi kiến trúc thắng ở đâu, thua ở đâu, N-Layer thắng ở đâu. Sửa lại các bảng ưu nhược
  điểm ở chương trước nếu số liệu không ủng hộ.
- [x] **B36.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Mọi con số trong chương lấy từ CSV hoặc có lệnh đếm đi kèm.
- Không câu nào khen chung chung kiểu "dễ bảo trì hơn" mà thiếu bằng chứng.

## Đã đối chiếu và chạy thật (31/12/2026)

| Việc | Kết quả |
|------|---------|
| Schema của bốn bản không DDD | Một file giống nhau từng byte |
| Class trùng tên ở ba kiến trúc | 52, trong đó 46 có code giống hệt (bỏ chú thích, `import`, `package`) |
| 13 class use case của Clean và Hexagonal sau khi đổi tên | Chỉ `ConfirmOrder` và `GetOrder` khác |
| Số file, dòng code của bốn bản | 39/994, 100/1799, 95/1733, 79/1571 |
| Hai thử nghiệm B25, B26 | Số lấy từ `book/data/experiments.csv`; lý do đối chiếu với diff các nhánh `exp/*` |

Người đọc thử nêu 6 chỗ nặng, 11 chỗ vừa, 10 chỗ nhẹ; đã sửa, chủ yếu là những câu kết luận đi quá số đo. Các bảng ưu
nhược điểm ở chương 3, 25, 27, 29 không phải sửa. Chưa cho đọc lại lần hai.
