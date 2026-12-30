# Phase 2: hexagonal/without-ddd

**Mục tiêu:** cùng chức năng với N-Layer, nhưng lõi không biết Spring, JPA hay HTTP. Nghiệp vụ vẫn là
Transaction Script, để chỉ có kiến trúc thay đổi.

**Đọc trước:** PLAN.md mục 3, 5, 7; chương 01.
**Cần có trước:** Phase 1 được duyệt.
**Không làm:** Value Object, method nghiệp vụ trên `Order`, chia context. Những thứ đó thuộc Phase 6.

## Việc

- [x] **2.1 Sáu module** `domain`, `application`, `adapter-in-web`, `adapter-out-persistence`,
  `adapter-out-payment`, `bootstrap`. Hai module đầu dùng `shop.core`.
  - ArchUnit trong bootstrap: adapter không thấy nhau; JPA entity không ra khỏi persistence.
  - Thử cho `domain` phụ thuộc adapter, lưu nguyên văn lỗi nhận được cho chương 03, rồi gỡ ra.
- [x] **2.2 `domain`**: `Order`, `OrderLine`, `OrderStatus`, `ShippingAddress`, `Product`, `Stock`,
  `PaymentAttempt` chỉ chứa dữ liệu. Mỗi lỗi nghiệp vụ một exception, cùng kế thừa `ShopException`:
  `OrderNotFound`, `OrderLineNotFound`, `ProductNotFound`, `OrderEmpty`, `OrderNotEditable`,
  `InvalidOrderState`, `QuantityLimitExceeded`, `ProductAlreadyExists`, `ProductDiscontinued`,
  `InsufficientStock`, `IdempotencyKeyReused` + `Exception`.
- [x] **2.3 `application`**
  - Port in: 11 interface ở PLAN.md mục 7, mỗi cái kèm record command hoặc query của nó.
  - Port out:

    ```java
    interface OrderRepository {
        Optional<Order> findByNumber(String orderNumber);
        Optional<Order> findByNumberForUpdate(String orderNumber); // khoá dòng đơn
        void save(Order order);                                    // ConcurrentModificationException nếu version cũ
    }
    interface StockRepository {
        Optional<Stock> findBySku(String sku);
        List<Stock> findAllForUpdate(Collection<String> skus);     // khoá theo SKU tăng dần
        void saveAll(Collection<Stock> stocks);
    }
    interface PaymentAttemptRepository {
        Optional<PaymentAttempt> findByKey(String idempotencyKey);
        void save(PaymentAttempt attempt);
    }
    ```

    Cùng `ProductRepository`, `OrderNumberGenerator`, `OrderSummaryQuery` (read model), `PaymentPort`,
    `TransactionRunner`. `ConcurrentModificationException` là class riêng của mình, không dùng class
    trùng tên trong `java.util`.
  - Unit test cho R1-R14 bằng in-memory fake: mỗi quy tắc ít nhất một test đúng và một test vi phạm.
  - Riêng xác nhận đơn: bị từ chối thì trả `PaymentDeclined` và đơn đã lưu `PAYMENT_FAILED`; cổng hỏng
    thì ném lỗi ra khỏi `TransactionRunner`; gửi lại cùng key thì không gọi `PaymentPort` lần hai.
- [x] **2.4 `adapter-out-persistence`**: `*JpaEntity`, mapper viết tay, `JpaOrderPersistenceAdapter`,
  Flyway. Test bằng Testcontainers:
  - chỉ thêm một dòng đơn thì `version` của đơn vẫn tăng;
  - lưu bản đã cũ thì nhận `ConcurrentModificationException`;
  - `findByNumberForUpdate` chờ khoá xong thì thấy dòng đơn mới nhất;
  - danh sách đơn dùng một câu truy vấn, không tải từng đơn.
- [x] **2.5 `adapter-out-payment`**: `FakePaymentAdapter`. Test đủ 4 token; cùng key gọi hai lần trả
  cùng một giao dịch.
- [x] **2.6 `adapter-in-web` và `bootstrap`**: controller, DTO, `ApiExceptionHandler` là nơi duy nhất đổi
  exception sang HTTP; test hai mã lỗi cuối PLAN.md mục 6. `UseCaseConfiguration` tạo bean cho lõi,
  `SpringTransactionRunner` dùng `TransactionTemplate`. Pass 67 contract test.
- [ ] **2.7 Sách** (chuyển sang [B07, B08, B31, B35](ebook/README.md#việc-cũ-được-chuyển-sang-đây)): chương 02-05, ADR 004, 005, 007.
  - 02: đảo chiều phụ thuộc, bắt đầu từ đúng chỗ đau ở chương 01.
  - 03: sơ đồ module, sơ đồ luồng, bảng layer, bảng class, bảng thư viện.
  - 04: so sánh `@Bean` với `@Service`; ba cách đặt transaction (annotation, decorator, port).
  - 05: validate, phân loại lỗi, read model, phân trang, xoá mềm, idempotency, khoá.

Kết quả thử phá đã chạy ngày 28/12/2026, dùng khi viết sách:
- `ConfirmOrderService` bỏ `transaction.call`: 1/35 unit test fail, 27 contract test fail
  (`TransactionRequiredException` từ câu khoá).
- `PaymentAttemptJpaEntity.isNew()` trả false, hoặc bỏ `PESSIMISTIC_FORCE_INCREMENT`: chỉ 1 test
  persistence fail, 67 contract test vẫn pass.
- Bỏ lệnh `save` ở nhánh thu được tiền: n-layer vẫn pass 78/78; hexagonal fail 22 test.
- Lõi thêm `@Transactional`: lỗi "package ... does not exist"; thêm luôn `spring-tx` thì
  `verifyCoreIsPure` fail và liệt kê 5 thư viện.

## Xong khi
- `./gradlew -p hexagonal/without-ddd check` pass, đủ 67 contract test.
- Test của `domain` và `application` chạy không cần Docker.
- Điều kiện chung ở PLAN.md mục 11.
