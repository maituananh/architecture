# B24. Chương 25 Thực hành phòng khám

- **Kết quả:** `docs/25-thuc-hanh-phong-kham.md`, bài giải trong phụ lục C.
- **Cần xong trước:** B22, B23.
- **Đọc trước:** ebook.md chương 25; `exercises/clinic`; các mẫu trống ở chương 12, 13, 20.

## Việc

- [x] **B24.1 Cuộc nói chuyện** với lễ tân và bác sĩ, 25-35 lượt lời. "Lịch", "ca", "bệnh nhân" phải lộ ra hai
  nghĩa. Có hai câu nói nghe như luật mà không phải luật.
- [x] **B24.2 Bảy bước,** mỗi bước: đề bài, bảng trống để điền, gợi ý, chỗ dừng lại tự làm. Bài giải ở phụ lục C,
  không nằm ngay bên dưới.
- [x] **B24.3 Bài giải:** bảng từ, các vùng, bản đồ, phân loại luật, ranh giới, code của B23.
- [x] **B24.4 Khác mà vẫn đúng:** ít nhất hai cách vẽ ranh giới khác, được gì, mất gì. Bàn thêm luật "một bệnh nhân
  không hẹn hai bác sĩ cùng giờ", luật này không aggregate nào ở đây giữ được.
- [x] **B24.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương). Agent `beginner-reader` phải
  thử làm bài trước khi đọc bài giải.

## Xong khi
- Mọi luật trong bài giải chỉ được về một câu trong cuộc nói chuyện.

## Đã đối chiếu và chạy thật (31/12/2026)

| Việc | Kết quả |
|------|---------|
| `beginner-reader` đọc chương và bài giải | 21 điểm: 3 nặng, 7 vừa, 11 nhẹ; đã sửa. Chưa cho đọc lại lần hai |
| Ba điểm nặng | Tên và số điện thoại người đặt không có trong model (thêm P7, giải thích `PatientId`); lệch đáp án chương 10 (thêm lượt 34, giải thích); luật huỷ 2 giờ chỉ nói về bệnh nhân (sửa P4, thêm bảng giả định) |
| Ràng buộc loại trừ trên PostgreSQL 18 | Nối đuôi được; chồng giờ, hẹn hai bác sĩ bị chặn; đặt lại sau huỷ được |
| Luật trong bài giải | P1-P7 đều chỉ về lượt lời |
| `python3 book/build.py --check`, dựng PDF, EPUB, HTML | Không lỗi; link nội bộ hỏng 0 |
