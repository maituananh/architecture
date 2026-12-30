# Phase 4: clean/without-ddd và so sánh ba kiến trúc

**Mục tiêu:** hoàn tất bộ ba kiến trúc cùng mức không DDD, rồi đo chúng bằng thử nghiệm thật.

**Đọc trước:** PLAN.md mục 7; prompt.md yêu cầu 9; chương 03, 06.
**Cần có trước:** Phase 3 được duyệt.
**Không làm:** so sánh về DDD. Trục đó thuộc Phase 8.

## Chặng A: clean/without-ddd

- [x] **4.1 Bốn module** `entities`, `use-cases`, `interface-adapters`, `bootstrap`; hai module đầu dùng
  `shop.core`. ArchUnit: controller không gọi thẳng gateway. Thử cho `entities` phụ thuộc `use-cases`,
  lưu lỗi cho chương 07.
- [x] **4.2 Vòng trong**: `entities` chỉ chứa dữ liệu; `use-cases` có `*InputBoundary`, `*Interactor`,
  `*Gateway`. `ConfirmOrder` và `GetOrder` có `*OutputBoundary`; use case khác trả thẳng output model.
  Unit test R1-R14 bằng in-memory fake.
- [x] **4.3 Vòng ngoài**: controller, `ConfirmOrderPresenter`, `GetOrderPresenter`, `JpaOrderGateway`,
  `FakePaymentGateway`, `bootstrap`. Test persistence và hai mã lỗi như 2.4, 2.6. Pass 67 contract test.
  - Presenter tạo mới cho mỗi request; dùng chung một bean có trạng thái sẽ lẫn kết quả giữa hai
    request. Có test cho lỗi này.
- [ ] **4.4 Chương 07**: sơ đồ, luồng xác nhận đơn, bảng layer, class, thư viện. Nói rõ Entities của
  Martin chứa quy tắc nghiệp vụ, bản này cố ý chưa làm vậy. Khi nào Presenter đáng công.
  (Chuyển sang [B29](ebook/B29-chuong-25.md).)

## Chặng B: thử nghiệm trục kiến trúc

Chuyển sang [B25, B26, B36](ebook/README.md#việc-cũ-được-chuyển-sang-đây).

Làm trên bốn project: n-layer, hexagonal, onion, clean (đều without-ddd). Tất cả nhánh tách từ cùng một
commit, không merge vào main.

- [ ] **4.5 Đổi persistence sang Spring JDBC**: `exp/jdbc/<project>`, 4 nhánh. Bỏ hẳn JPA.
- [ ] **4.6 Thêm kênh CLI**: `exp/cli/<project>`, 4 nhánh. Ba lệnh: tạo đơn, thêm dòng, xác nhận. Gọi lại
  nghiệp vụ có sẵn, không chép lại.
- Với mỗi nhánh: 67 contract test vẫn pass; ghi số file sửa và thêm bằng `git diff --stat`, tách code
  chính và test; ghi có phải sửa module lõi không.
- [ ] **4.7 Chương 08**: bảng số liệu 8 lượt; bảng so sánh ba kiến trúc và N-Layer; khi nào N-Layer là đủ.
  Số liệu không ủng hộ kiến trúc mới thì vẫn ghi đúng như vậy.

## Xong khi
- `./gradlew -p clean/without-ddd check` pass, đủ 67 contract test.
- Đủ 8 nhánh `exp/`, mỗi nhánh contract test pass.
- Điều kiện chung ở PLAN.md mục 11.

## Ghi lại cho chương 07

Cho `entities` phụ thuộc `use-cases` (ngược chiều) thì Gradle không build:

```
Circular dependency between the following tasks:
:clean:without-ddd:entities:compileJava
+--- :clean:without-ddd:entities:compileJava (*)
\--- :clean:without-ddd:use-cases:compileJava
     \--- :clean:without-ddd:entities:compileJava (*)
```

Giữ một `GetOrderPresenter` dùng chung trong controller thì `PresenterPerRequestTest` fail: request hỏi
`ORD-A` nhận về đơn `ORD-B`.
