# B31. Chương 27 Hexagonal, chưa dùng DDD

- **Kết quả:** `docs/27-hexagonal.md` đủ khuôn 12 mục.
- **Cần xong trước:** B30.
- **Đọc trước:** ebook.md mục 3.2 và chương 27; `hexagonal/without-ddd/`; `docs/khai-niem/5-hexagonal.md`.
- **Nguồn:** Alistair Cockburn, bài "Hexagonal Architecture" (2005).

## Việc

- [x] **B31.1 Mục 1-3:** mở bằng câu hỏi riêng của Hexagonal (bên trong và bên ngoài), không mở bằng "khác Clean
  thế nào". Nói rõ hình lục giác không có nghĩa là sáu cổng.
- [x] **B31.2 Mục 4-6:** sơ đồ sáu module, bảng phụ thuộc được và không được, bảng class, bảng thư viện.
- [x] **B31.3 Mục 7-8:** sơ đồ luồng theo mẫu chương 3; đọc `ConfirmOrderUseCase` → `ConfirmOrderService` →
  `OrderRepository` → `JpaOrderPersistenceAdapter`.
- [x] **B31.4 So với Clean:** bảng từng class: giống, đổi tên, không có. Lập bằng cách so hai cây thư mục, không
  theo trí nhớ.
- [x] **B31.5 Mục 9-12:** thử phá, ưu, nhược bằng số liệu của B25, B26, khi nào dùng.
- [x] **B31.6 Hoàn tất** theo [quy trình chung](README.md#quy-trình-viết-một-chương).

## Thử phá

| Sửa gì | Chạy | Thấy gì |
|--------|------|---------|
| `domain` phụ thuộc một adapter | `./gradlew :hexagonal:without-ddd:domain:compileJava` | Gradle báo phụ thuộc vòng; chép nguyên văn khi chạy |
| Bỏ lệnh `save` ở nhánh thu được tiền | `./gradlew -p hexagonal/without-ddd check` | 22 test fail (đã chạy) |
| Web dùng JPA entity | `./gradlew :hexagonal:without-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'` | Không compile được, hoặc `jpa_entities_stay_in_persistence` fail |

## Xong khi
- Người đọc trả lời được "port khác adapter thế nào", "vì sao port nằm trong lõi", và Hexagonal bỏ bớt gì so với
  Clean.
- Có mục nói thẳng: Hexagonal không chỉ cách tổ chức bên trong lõi.

## Đã đối chiếu và chạy thật (31/12/2026)

| Việc | Kết quả |
|------|---------|
| `beginner-reader` đọc chương và đáp án | 3 nặng, 8 vừa, khoảng 11 nhẹ; đã sửa. Chưa cho đọc lại lần hai |
| Ba điểm nặng | Đáp án bài 1 sai (chỉ `@Profile` thì bật lên lại có hai adapter); chương không dạy vì sao port nằm trong lõi; "thêm kênh gọi vào" bị xếp vào ưu điểm dù `n-layer` cũng 0 file lõi |
| So class với Clean | Đổi tên kiểu Clean sang Hexagonal rồi `comm`: lệch đúng 5 class. Lệnh in trong sách đã chạy lại, output khớp |
| Thử phá, trên bản clone | `domain` dùng adapter: lỗi biên dịch, thêm phụ thuộc thì vòng. Web dùng entity JPA: hai lớp chặn. Bỏ `save`: 8 + 14 test đỏ |
| Bài tập | Đổi `total`: 6 contract test đỏ. `@Profile` kèm `@Primary`: không profile thì xanh, bật `bao-tri` thì 20 đỏ vì 402 |
| Ranh giới web | Tiêm `OrderRepository` vào `OrderController`: `check --rerun-tasks` vẫn xanh |
| `python3 book/build.py --check`, dựng PDF, EPUB, HTML | Không lỗi; link nội bộ hỏng 0 |
| Khác kế hoạch | Thử phá "web dùng JPA entity" dừng ở lỗi biên dịch, chưa tới luật ArchUnit |
