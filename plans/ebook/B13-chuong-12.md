# B13. Chương 12 Ubiquitous Language

- **Kết quả:** `docs/12-ubiquitous-language.md` (D1), bảng từ điển trong `docs/phu-luc-thuat-ngu.md`.
- **Cần xong trước:** B12.
- **Đọc trước:** ebook.md chương 12; `Order.java`, `StockItem.java`, `ArchitectureRulesTest` của `clean/with-ddd`;
  kịch bản ở chương 11.
- **Nguồn:** Evans, DDD Reference; Fowler, bài UbiquitousLanguage.

## Việc

- [x] **B13.1 Mục 1-3:** chuyện hiểu nhầm, định nghĩa hai nửa, ngôn ngữ nằm ở chín chỗ nào, mỗi chỗ một dòng code
  thật.
- [x] **B13.2 Bảng từ điển khoảng 20 từ,** năm cột như ebook.md. Tên trong code phải tìm thấy bằng `git grep`.
- [x] **B13.3 Mục 5-7:** chọn từ tiếng Anh cho từ tiếng Việt, bảy dấu hiệu hỏng, cách thử bằng đọc to.
- [x] **B13.4 Mục 8-10:** tách "giữ hàng" thành `reserve` và `deduct` từng bước; `setStatus(CONFIRMED)` của N-Layer
  so với `confirm(...)`; ba cách giữ khỏi trôi.
- [x] **B13.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Thêm `setStatus` vào `Order` của `clean/with-ddd` | `./gradlew :clean:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | `entities_have_no_setters` fail, có câu giải thích |

## Xong khi
- Người đọc tự lập được bảng từ cho một phần của dự án mình, có mẫu trống để chép.

## Đã đối chiếu và chạy thật

| Kiểm tra | Kết quả |
|----------|---------|
| Thêm `setStatus` vào `Order` | 11 luật, một luật fail: `entities_have_no_setters` |
| Đổi tên thành `updateStatus` | Mọi luật pass. Máy chỉ so chữ |
| Đổi `reserve`, `release`, `deduct` thành `updateQty1`, `2`, `3` | 7 file Java, 112 test vẫn pass |
| Luật `(set\|update\|change)[A-Z].*` ở đáp án bài 4 | Pass trên code gốc, fail khi có `updateStatus` |
| Bốn trạng thái ở mục 5, chạy đúng code in trong sách | Test cũ xanh cả bốn; test mới đỏ, đỏ, đỏ, xanh |
| Method có dấu, hai cách lưu chữ "ữ" | `javac` báo `cannot find symbol` |
| Tên ở cột hai của bảng từ | Đều có trong `clean/with-ddd` |

Người đọc thử nêu khoảng 25 điểm, đã sửa. Nặng nhất: "xác nhận" có hai nghĩa ngay trong bảng từ, và đáp án bài 3 trái chương 9. Chưa cho đọc lại
lần hai.

Repo còn vài chỗ chưa theo bảng từ: trạng thái `PAYMENT_FAILED` (nên là *declined*), và chú thích, tên test gọi *thôi giữ* là *trả hàng*. Sách dùng chúng
làm ví dụ và bài tập; code để nguyên, chờ người dùng quyết định.
