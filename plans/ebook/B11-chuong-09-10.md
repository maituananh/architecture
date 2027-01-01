# B11. Chương 9 DDD là gì, chương 10 Domain và Subdomain

- **Kết quả:** `docs/09-ddd-la-gi.md`, `docs/10-domain-va-subdomain.md` (D2).
- **Cần xong trước:** B10.
- **Đọc trước:** ebook.md chương 9, 10; `docs/khai-niem/2-ddd-chien-luoc.md`; `package-info.java` gốc của
  `clean/with-ddd/entities`.
- **Nguồn:** Evans, DDD Reference (định nghĩa, Distillation).

## Việc

- [x] **B11.1 Chương 9, câu chuyện mở đầu.** Một yêu cầu, code đúng yêu cầu, test xanh, người bán vẫn bảo sai. Dùng
  "giữ hàng" và "trừ kho". Câu chuyện này được nhắc lại ở chương 12.
- [x] **B11.2 Chương 9, phần còn lại:** ba ý của Evans, model là gì, hai nửa của DDD, DDD không phải là gì.
- [x] **B11.3 Được gì, mất gì khi dùng DDD,** và bảng tự chấm điểm dự án: 8-10 câu hỏi có/không, cộng điểm ra ba
  mức: chưa cần, dùng một phần, nên dùng. Thử chấm hai dự án: blog, cửa hàng.
- [x] **B11.4 Chương 10:** phân loại subdomain của cửa hàng, đối chiếu từng loại với cách code trong repo; bài toán
  và lời giải; một trang mô tả core.
- [x] **B11.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Xong khi
- Chương 9 không có đoạn code nào quá 5 dòng.
- Phân loại ở chương 10 khớp với `package-info.java`; lệch thì sửa một trong hai và nói rõ lý do.

## Đã đối chiếu và chạy thật

| Kiểm tra | Kết quả |
|----------|---------|
| `diff -r` model của `clean/with-ddd` và `onion/with-ddd` | Giống hệt |
| Đếm dòng hai module lõi của bản Clean, không và có DDD | 1.662 và 1.957, thêm khoảng 18% |
| Đếm `getStatus()`, `setStatus()` trong interactor của `clean/without-ddd` | 11 lần đọc (7 lần để quyết định, 4 lần để ghép câu báo lỗi), 5 lần đặt |
| So bảng xếp loại với `package-info.java` | Khớp. Sách chia mịn hơn: bảy phần, code ghi năm |
| Chương 9 không có đoạn code nào quá 5 dòng | Đúng |

Người đọc thử nêu 15 điểm, đã sửa. Nặng nhất: hai câu hỏi xếp loại và phép thử "ghi sổ tay" của chương 10 không ra đúng bảng của chính chương đó. Chưa cho
đọc lại lần hai. Thang điểm ở chương 9 và cách xếp loại ở chương 10 là phán đoán của tác giả.
