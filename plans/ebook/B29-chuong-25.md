# B29. Chương 25 Clean, chưa dùng DDD

- **Kết quả:** `docs/25-clean.md` đủ khuôn 12 mục.
- **Cần xong trước:** B22 (hết phần khái niệm).
- **Đọc trước:** ebook.md mục 3.2 và chương 25; `clean/without-ddd/`; `docs/khai-niem/4-clean.md`; phần "Ghi lại"
  cuối `plans/phase-04-clean-without-ddd.md`.
- **Nguồn:** Robert C. Martin, bài "The Clean Architecture" (2012).

## Việc

- [x] **B29.1 Mục 1-6:** bốn vòng, bốn module, bảng class, bảng thư viện. Mỗi tên mới (Interactor, Boundary,
  Presenter, Gateway) dẫn về vai trò ở chương 8, không giải thích lại từ đầu.
- [x] **B29.2 Mục 7-8:** sơ đồ luồng theo mẫu chương 3, thêm nhánh đi ra qua `ConfirmOrderPresenter`. Đọc
  `AddOrderLineInteractor` trước (trả thẳng kết quả), rồi mới đọc `ConfirmOrderInteractor` (có presenter).
- [x] **B29.3 Presenter:** khi nào đáng công, khi nào chỉ là hình thức.
- [x] **B29.4 Nói thẳng:** Entities của Martin chứa quy tắc nghiệp vụ, bản này cố ý chưa làm vậy, chương sau mới
  làm.
- [x] **B29.5 Mục 9-12:** ưu, nhược so với N-Layer, dùng số liệu của B25, B26.
- [x] **B29.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| Dùng chung một `GetOrderPresenter` | `./gradlew :clean:without-ddd:interface-adapters:test --tests '*PresenterPerRequestTest*'` | Hỏi `ORD-A` nhận `ORD-B` (đã chạy) |
| `entities` phụ thuộc `use-cases` | `./gradlew :clean:without-ddd:entities:compileJava` | `Circular dependency` (đã có nguyên văn trong plan cũ) |
| Bỏ lệnh `save` ở nhánh thu được tiền | `./gradlew -p clean/without-ddd check` | Ghi số test fail. Cùng lỗi này N-Layer không phát hiện |

## Xong khi
- Đây là kiến trúc đầu tiên người đọc gặp: đọc xong vẽ lại được bốn vòng và chỉ ra chiều phụ thuộc.
- Không có khái niệm nào được dạy lần đầu ở chương này.

## Đã đối chiếu và chạy thật (31/12/2026)

| Việc | Kết quả |
|------|---------|
| `beginner-reader` đọc chương và đáp án | 8 điểm nặng, 7 vừa, 11 nhẹ; đã sửa. Chưa cho đọc lại lần hai |
| Ba điểm nặng đáng nhớ | Hình xếp gateway vào vòng 3 trong khi interface ở vòng 2; câu "mũi tên không vẽ thì không biên dịch được" sai vì `api(entities)`; thiếu hình chiều nhắc tên (đã thêm sơ đồ thứ ba ở mục 7) |
| Bốn thử phá | Chạy trên bản clone: vòng phụ thuộc; `verifyCoreIsPure`; presenter dùng chung đỏ 1 test; bỏ `save` đỏ 22 trên 122 test |
| Bài tập 1, 2, 4 | 1: đỏ 4 test. 2: đỏ 1 luật ArchUnit, `PresenterPerRequestTest`, 21 contract test (`LazyInitializationException`). 4: viết thử, `check` xanh |
| Thời gian test | `use-cases` 35 test 0,23 giây, theo báo cáo test |
| `python3 book/build.py --check`, dựng PDF, EPUB, HTML | Không lỗi; link nội bộ hỏng 0 |
| Sách Martin 2017 | Chưa đọc; chương chỉ dựa vào bài viết 2012, và nói rõ điều đó |
