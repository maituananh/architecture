# B18. Chương 15 Ubiquitous Language

- **Kết quả:** `docs/15-ubiquitous-language.md` (D1), bảng từ điển trong `docs/phu-luc-thuat-ngu.md`.
- **Cần xong trước:** B17.
- **Đọc trước:** ebook.md chương 15; `Order.java`, `StockItem.java`, `ArchitectureRulesTest`; kịch bản ở chương 14.
- **Nguồn:** Evans, DDD Reference; Fowler, bài UbiquitousLanguage.

## Việc

- [ ] **B18.1 Mục 1-3:** chuyện hiểu nhầm, định nghĩa hai nửa, ngôn ngữ nằm ở chín chỗ nào, mỗi chỗ một dòng code
  thật.
- [ ] **B18.2 Bảng từ điển khoảng 20 từ,** năm cột như ebook.md. Tên trong code phải tìm thấy bằng `git grep`.
- [ ] **B18.3 Mục 5-7:** chọn từ tiếng Anh cho từ tiếng Việt, bảy dấu hiệu hỏng, cách thử bằng đọc to.
- [ ] **B18.4 Mục 8-10:** tách "giữ hàng" thành `reserve` và `deduct` từng bước; `setStatus(CONFIRMED)` so với
  `confirm(...)`; ba cách giữ khỏi trôi.
- [ ] **B18.5 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Thêm `setStatus` vào `Order` của `hexagonal/with-ddd` | `./gradlew :hexagonal:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | `domain_has_no_setters` fail, có câu giải thích |

## Xong khi
- Người đọc tự lập được bảng từ cho một phần của dự án mình, có mẫu trống để chép.
