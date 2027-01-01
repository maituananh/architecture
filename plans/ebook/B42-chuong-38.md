# B42. Chương 39 Chọn kiến trúc nào

- **Kết quả:** `docs/39-chon-kien-truc.md`.
- **Cần xong trước:** B41.
- **Đọc trước:** ebook.md chương 39; bảng ưu nhược điểm ở chương 3, 26, 28, 30, 34, 38.

## Việc

- [x] **B42.1 Bảng tổng hợp một trang:** mọi kiến trúc, mỗi kiến trúc hai ưu, hai nhược, một câu "dùng khi". In vừa
  một mặt A4.
- [x] **B42.2 Cây quyết định** (Mermaid), bốn câu hỏi: N-Layer đủ chưa, chọn kiến trúc nào, có cần DDD không, cần
  đến mức nào.
- [x] **B42.3 Năm dự án giả định:** blog, quản lý nhân sự, bán hàng, ngân hàng, hệ thống tích hợp. Đi từng dự án
  qua cây, ra kết quả, nêu điều gì đổi thì kết quả đổi.
- [x] **B42.4 Những lý do sai** khi chọn kiến trúc.
- [x] **B42.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Ít nhất hai trong năm dự án ra kết quả N-Layer.
- Bảng tổng hợp không mâu thuẫn với bảng trong từng chương.

## Đã đối chiếu và chạy thật (01/01/2027)

| Việc kiểm | Kết quả |
|-----------|---------|
| `python3 book/build.py --check` và dựng ba bản | Không lỗi; 124 test của script dựng sách pass |
| Link trong bản dựng | HTML 4694, EPUB 4695, hỏng 0 |
| Trang PDF của chương | Trang 495-502; bảng tổng hợp nằm trọn trang 501 |
| Trích `requireEditable` | Khớp code `n-layer` |
| Số đo trong chương | Đối chiếu lại với chương 26, 33, 34 |

Người đọc thử nêu 4 lỗi nặng, 5 lỗi vừa, 9 ý nhẹ và vài chỗ ở từng dự án giả định. Đã sửa: cây quyết định để ai cũng đi qua
câu 3 (trước đó người ở lại N-Layer không bao giờ tới được ngôn ngữ chung hay bounded context, và dự án tích hợp ra sai kết
quả); ba câu nói trái với số đo ở chương 33, 34; cột "Mất" của N-Layer; điều kiện bị rơi khi tóm tắt chương 38; đáp án.
Chưa cho đọc lại lần hai.
