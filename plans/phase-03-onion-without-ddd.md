# Phase 3: onion/without-ddd

**Mục tiêu:** cùng chức năng, tổ chức theo bốn vòng của Onion, để thấy nó khác Hexagonal ở cách chia
vòng trong chứ không phải ở chiều phụ thuộc.

**Đọc trước:** PLAN.md mục 7; chương 02, 03; code hexagonal/without-ddd.
**Cần có trước:** Phase 2 được duyệt.
**Không làm:** thêm code vào `domain-service` cho đầy. Vòng này gần rỗng là kết quả đúng.

## Việc

- [x] **3.1 Sáu module** `domain-model`, `domain-service`, `application-service`, `infrastructure`, `web`,
  `bootstrap`; ba module đầu dùng `shop.core`. ArchUnit: `web` không thấy `infrastructure`. Thử cho
  `domain-model` phụ thuộc `domain-service`, lưu lỗi cho chương 06.
- [x] **3.2 Vòng trong**
  - `domain-model`: dữ liệu và exception như Phase 2.
  - `domain-service`: interface `OrderRepository`, `StockRepository`, `ProductRepository`,
    `PaymentAttemptRepository`, `OrderNumberGenerator`.
  - `application-service`: `OrderApplicationService`, `ProductApplicationService`,
    `InventoryApplicationService` (interface) và bản `Default*`; `PaymentService`, `TransactionRunner`.
    Một service nhiều method, khác với một class mỗi use case ở Hexagonal.
  - Unit test R1-R14 bằng in-memory fake.
- [x] **3.3 Vòng ngoài**: `infrastructure` (JPA, thanh toán giả lập), `web`, `bootstrap`. Test persistence
  và hai mã lỗi như 2.4, 2.6. Pass 67 contract test.
- [ ] **3.4 Chương Onion** (chuyển sang [B11](ebook/B11-chuong-09.md))
  - Sơ đồ bốn vòng, sơ đồ cùng luồng xác nhận đơn, bảng layer, bảng class, bảng thư viện.
  - Bảng đối chiếu từng class với bản Hexagonal: giống, đổi tên, đổi chỗ.
  - Nói rõ: Onion của Palermo đặt hành vi trong domain model, bản này cố ý chưa làm vậy.
  - Vì sao `domain-service` gần rỗng, và nó sẽ khác thế nào ở Phase 7.

## Xong khi
- `./gradlew -p onion/without-ddd check` pass, đủ 67 contract test.
- Điều kiện chung ở PLAN.md mục 11.

## Ghi lại cho chương 06

Cho `domain-model` phụ thuộc `domain-service` (ngược chiều) thì Gradle không build:

```
Circular dependency between the following tasks:
:onion:without-ddd:domain-model:compileJava
+--- :onion:without-ddd:domain-model:compileJava (*)
\--- :onion:without-ddd:domain-service:compileJava
```
