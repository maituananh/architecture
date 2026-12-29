# B12. Chương 10 Clean Architecture

- **Kết quả:** `docs/10-clean.md` đủ khuôn 12 mục.
- **Cần xong trước:** B11.
- **Đọc trước:** ebook.md mục 3 và chương 10; `clean/without-ddd/`; `docs/khai-niem/4-clean.md`; phần "Ghi lại"
  cuối `plans/phase-04-clean-without-ddd.md`.
- **Nguồn:** Robert C. Martin, bài "The Clean Architecture" (2012).

## Việc

- [ ] **B12.1 Mục 1-6:** bốn vòng, bốn module, bảng class, bảng thư viện. Mỗi từ mới (Interactor, Boundary,
  Presenter, Gateway) đặt cạnh từ tương đương ở Hexagonal và Onion.
- [ ] **B12.2 Mục 7-8:** sơ đồ luồng theo mẫu chương 4, thêm nhánh đi ra qua `ConfirmOrderPresenter`.
- [ ] **B12.3 Presenter:** khi nào đáng công, khi nào chỉ là hình thức. So `GetOrder` (có presenter) với use case
  trả thẳng kết quả.
- [ ] **B12.4 Nói thẳng:** Entities của Martin chứa quy tắc nghiệp vụ, bản này cố ý chưa làm vậy.
- [ ] **B12.5 Mục 9-12,** rồi hoàn tất theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Dùng chung một `GetOrderPresenter` | `./gradlew :clean:without-ddd:interface-adapters:test --tests '*PresenterPerRequestTest*'` | Hỏi `ORD-A` nhận `ORD-B` (đã chạy) |
| `entities` phụ thuộc `use-cases` | `./gradlew :clean:without-ddd:entities:compileJava` | `Circular dependency` (đã có nguyên văn) |

## Xong khi
- Bảng từ tương đương của ba kiến trúc đủ và khớp với tên class thật.
