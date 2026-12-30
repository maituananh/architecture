# B29. Chương 25 Clean, chưa dùng DDD

- **Kết quả:** `docs/25-clean.md` đủ khuôn 12 mục.
- **Cần xong trước:** B22 (hết phần khái niệm).
- **Đọc trước:** ebook.md mục 3.2 và chương 25; `clean/without-ddd/`; `docs/khai-niem/4-clean.md`; phần "Ghi lại"
  cuối `plans/phase-04-clean-without-ddd.md`.
- **Nguồn:** Robert C. Martin, bài "The Clean Architecture" (2012).

## Việc

- [ ] **B29.1 Mục 1-6:** bốn vòng, bốn module, bảng class, bảng thư viện. Mỗi tên mới (Interactor, Boundary,
  Presenter, Gateway) dẫn về vai trò ở chương 8, không giải thích lại từ đầu.
- [ ] **B29.2 Mục 7-8:** sơ đồ luồng theo mẫu chương 3, thêm nhánh đi ra qua `ConfirmOrderPresenter`. Đọc
  `AddOrderLineInteractor` trước (trả thẳng kết quả), rồi mới đọc `ConfirmOrderInteractor` (có presenter).
- [ ] **B29.3 Presenter:** khi nào đáng công, khi nào chỉ là hình thức.
- [ ] **B29.4 Nói thẳng:** Entities của Martin chứa quy tắc nghiệp vụ, bản này cố ý chưa làm vậy, chương sau mới
  làm.
- [ ] **B29.5 Mục 9-12:** ưu, nhược so với N-Layer, dùng số liệu của B25, B26.
- [ ] **B29.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Dùng chung một `GetOrderPresenter` | `./gradlew :clean:without-ddd:interface-adapters:test --tests '*PresenterPerRequestTest*'` | Hỏi `ORD-A` nhận `ORD-B` (đã chạy) |
| `entities` phụ thuộc `use-cases` | `./gradlew :clean:without-ddd:entities:compileJava` | `Circular dependency` (đã có nguyên văn trong plan cũ) |
| Bỏ lệnh `save` ở nhánh thu được tiền | `./gradlew -p clean/without-ddd check` | Ghi số test fail. Cùng lỗi này N-Layer không phát hiện |

## Xong khi
- Đây là kiến trúc đầu tiên người đọc gặp: đọc xong vẽ lại được bốn vòng và chỉ ra chiều phụ thuộc.
- Không có khái niệm nào được dạy lần đầu ở chương này.
