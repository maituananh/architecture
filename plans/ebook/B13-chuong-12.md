# B13. Chương 12 Ubiquitous Language

- **Kết quả:** `docs/12-ubiquitous-language.md` (D1), bảng từ điển trong `docs/phu-luc-thuat-ngu.md`.
- **Cần xong trước:** B12.
- **Đọc trước:** ebook.md chương 12; `Order.java`, `StockItem.java`, `ArchitectureRulesTest` của `clean/with-ddd`;
  kịch bản ở chương 11.
- **Nguồn:** Evans, DDD Reference; Fowler, bài UbiquitousLanguage.

## Việc

- [ ] **B13.1 Mục 1-3:** chuyện hiểu nhầm, định nghĩa hai nửa, ngôn ngữ nằm ở chín chỗ nào, mỗi chỗ một dòng code
  thật.
- [ ] **B13.2 Bảng từ điển khoảng 20 từ,** năm cột như ebook.md. Tên trong code phải tìm thấy bằng `git grep`.
- [ ] **B13.3 Mục 5-7:** chọn từ tiếng Anh cho từ tiếng Việt, bảy dấu hiệu hỏng, cách thử bằng đọc to.
- [ ] **B13.4 Mục 8-10:** tách "giữ hàng" thành `reserve` và `deduct` từng bước; `setStatus(CONFIRMED)` của N-Layer
  so với `confirm(...)`; ba cách giữ khỏi trôi.
- [ ] **B13.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Thêm `setStatus` vào `Order` của `clean/with-ddd` | `./gradlew :clean:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | `entities_have_no_setters` fail, có câu giải thích |

## Xong khi
- Người đọc tự lập được bảng từ cho một phần của dự án mình, có mẫu trống để chép.
