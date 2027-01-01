# B37. Chương 34 DDD có đáng không

- **Kết quả:** `docs/34-ddd-co-dang-khong.md`.
- **Cần xong trước:** B36.
- **Đọc trước:** ebook.md chương 34; chương 27, 29, 31; `book/data/experiments.csv`.

## Việc

- [x] **B37.1 Bảng lớn bảy bản:** n-layer, và ba kiến trúc × có, không DDD. Cùng một bộ cột: số file, số dòng lõi,
  chỗ giữ luật, test một luật cần gì, sửa bao nhiêu khi thêm luật.
- [x] **B37.2 Đọc bảng theo hai chiều:** đi ngang thấy kiến trúc đổi gì, đi dọc thấy DDD đổi gì. Chiều nào khác
  nhiều hơn?
- [x] **B37.3 Bảng 12 lượt** của B27, B28, xếp theo cặp.
- [x] **B37.4 Tách ba nguồn lợi ích.** Mỗi lợi ích ghi đúng một nguồn: kiến trúc, model giàu hành vi, phần riêng
  của DDD. Lợi ích nào dùng model giàu hành vi mà không cần DDD cũng có thì nói rõ.
- [x] **B37.5 Bốn kiểu làm DDD nửa vời,** mỗi kiểu một đoạn code minh hoạ và cách sửa.
- [x] **B37.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương). Sửa bảng ưu nhược điểm nếu số
  liệu không ủng hộ.

## Xong khi
- Có mục "khi nào không đáng" với dấu hiệu cụ thể, không phải "tuỳ dự án".
- Số trong bảng lớn khớp với số ở chương 27, 29, 31.

## Đã đối chiếu và chạy thật (31/12/2026)

| Việc | Kết quả |
|------|---------|
| Script đếm bảy bản ở mục 1 | Chạy lại từ chính khối `bash` của chương, khớp khối kết quả |
| Mười hai lượt thử | Số lấy từ `book/data/experiments.csv` |
| Chỗ so trạng thái trong use case của `clean/without-ddd` | `grep` ra 7, khớp chương 27; `clean/with-ddd` không còn |
| Câu kiểm R2 ở bản không DDD | Viết hai lần, trong use case thêm dòng và xoá dòng (Clean và Hexagonal) |

Người đọc thử nêu 5 chỗ nặng, 7 chỗ vừa, 10 chỗ nhẹ; đã sửa. Giữ nguyên câu "Chương 35 đang được viết", sẽ thay khi có
chương 35. Bảng ưu nhược điểm ở chương 27, 29, 31 không phải sửa. Chưa cho đọc lại lần hai.
