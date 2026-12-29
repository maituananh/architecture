# Phần 2: Hexagonal (Ports and Adapters)

Alistair Cockburn mô tả kiến trúc này (bài viết năm 2005). Ý chính, diễn lại: người dùng, chương trình khác,
test hay script đều điều khiển được ứng dụng như nhau, và ứng dụng phát triển, kiểm thử được mà không cần
thiết bị và database thật.

```mermaid
flowchart LR
    HTTP[OrderController] --> IN((port in))
    EVT[OrderConfirmedListener] --> IN
    TEST[Test] --> IN
    IN --> APP[Application core]
    APP --> OUT((port out))
    DB[JPA adapter] -.-> OUT
    PAY[Payment adapter] -.-> OUT
    MAIL[Email adapter] -.-> OUT
```

Hình lục giác không có ý nghĩa gì về số sáu: chỉ để vẽ được nhiều cạnh, thay vì "trên" và "dưới" như
N-Layer.

---

## H1. Application Core (lõi): inside và outside

**Là gì.** Phần giữ nghiệp vụ và use case. Mọi công nghệ nằm ngoài.

**Ví dụ**

1. Đời thường: ổ cứng và cổng USB. Máy tính là lõi, thiết bị cắm vào là bên ngoài.
2. Trong repo: module `domain` và `application`, không có thư viện ngoài JDK.
3. Trong lõi: "đơn đã xác nhận không sửa dòng". Ngoài lõi: "trả HTTP 409", "bảng `orders`".
4. Câu hỏi thử: *bỏ Spring đi, dòng code này còn ý nghĩa không?* Còn thì thuộc lõi.

## H2. Port (cổng)

**Là gì.** Interface do lõi sở hữu, nói về **một mục đích** trao đổi với bên ngoài. Tên port nói điều lõi
cần, không nói công nghệ.

**Ví dụ**

| Port | Mục đích | Chiều |
|------|----------|-------|
| `ConfirmOrderUseCase` | Khách xác nhận đơn | vào |
| `SendOrderConfirmationUseCase` | Báo cho khách | vào |
| `OrderRepository` | Cất và lấy đơn | ra |
| `PaymentPort` | Thu và hoàn tiền | ra |
| `EmailSender` | Gửi thư | ra |
| `OrderNumberGenerator` | Cấp mã đơn | ra |
| `SalesReportQuery` | Đọc số liệu báo cáo | ra |

Phản ví dụ (minh hoạ): `OrderJpaPort`, `KafkaPort`, `saveToPostgres(...)`. Công nghệ đã lọt vào tên.

## H3. Driving và Driven (primary và secondary)

**Là gì.** *Driving* (phía chủ động, primary, inbound): bên **gọi vào** ứng dụng. *Driven* (phía bị gọi,
secondary, outbound): bên ứng dụng **gọi ra**.

| | Driving / Port in | Driven / Port out |
|--|-------------------|-------------------|
| Ai khởi xướng | Bên ngoài | Ứng dụng |
| Ai hiện thực interface | Lõi (service) | Bên ngoài (adapter) |
| Ai gọi interface | Adapter vào | Lõi |
| Ví dụ công nghệ | REST, CLI, listener, lịch chạy | JPA, HTTP client, SMTP |
| Ví dụ trong repo | `OrderController` gọi `CreateOrderUseCase` | `JpaOrderPersistenceAdapter` hiện thực `OrderRepository` |

Trích [`ConfirmOrderUseCase.java`](../../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/port/in/ConfirmOrderUseCase.java):
```java
public interface ConfirmOrderUseCase {
ConfirmOrderResult confirm(ConfirmOrderCommand command);
```

**Lỗi hay gặp.** Nghĩ "in" nghĩa là dữ liệu đi vào. Đọc đơn trả dữ liệu **ra** nhưng vẫn là port in, vì bên
ngoài khởi xướng.

## H4. Adapter (bộ chuyển đổi)

**Là gì.** Class nối một công nghệ cụ thể với một port. *Adapter vào* đổi tín hiệu bên ngoài thành lời gọi
port. *Adapter ra* hiện thực port bằng công nghệ.

**Ví dụ**

1. Đời thường: đầu chuyển phích cắm khi đi nước ngoài.
2. Adapter vào, HTTP. Trích [`ProductController.java`](../../hexagonal/with-ddd/adapter-in-web/src/main/java/com/example/shop/adapter/web/ProductController.java):
   ```java
   private final ManageProductsUseCase products;
   public ProductController(ManageProductsUseCase products) {
   ```
3. Adapter vào, sự kiện (không phải HTTP).
   Trích [`OrderConfirmedListener.java`](../../hexagonal/with-ddd/adapter-in-event/src/main/java/com/example/shop/adapter/event/OrderConfirmedListener.java):
   ```java
   @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
   void on(OrderConfirmedNotice notice) {
   ```
4. Adapter ra, database. Trích [`JpaOrderPersistenceAdapter.java`](../../hexagonal/with-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/ordering/JpaOrderPersistenceAdapter.java):
   ```java
   class JpaOrderPersistenceAdapter implements OrderRepository {
   ```
5. Adapter ra, hệ thống ngoài: `FakePaymentAdapter`, `LegacyPaymentAdapter`, `FakeEmailAdapter`.
6. Adapter cho test: test gọi port in trực tiếp; repository bằng `Map` hiện thực port out.
7. Ví dụ chưa làm (minh hoạ): lệnh CLI `shop confirm ORD-00000001` gọi cùng `ConfirmOrderUseCase`.

**Adapter nên mỏng.** Chỉ dịch. Thấy `if (order.total() > ...)` trong controller là nghiệp vụ rò ra ngoài.

**Các adapter không biết nhau.** ArchUnit trong repo chặn `adapter.web` gọi `adapter.persistence`.

## H5. Symmetry (đối xứng)

**Là gì.** Database không "ở dưới đáy". UI và database đều chỉ là bên ngoài, đối xử như nhau qua port.

**Ví dụ**

1. N-Layer: `web → service → repository → DB`, service phụ thuộc repository của Spring Data.
2. Hexagonal: `web → core ← DB`.
3. Hệ quả: viết và test được "xác nhận đơn" trước khi chọn database.

## H6. Command, Query, Result ở cửa

**Là gì.** Object đầu vào và đầu ra của port, để chữ ký không lệ thuộc HTTP.

**Ví dụ**

1. `ConfirmOrderCommand(orderNumber, idempotencyKey, paymentToken)`: yêu cầu **thay đổi**.
2. `GetOrderQuery(orderNumber)`: yêu cầu **đọc**.
3. Kết quả nhiều nhánh. Trích [`ConfirmOrderUseCase.java`](../../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/port/in/ConfirmOrderUseCase.java):
   ```java
   sealed interface ConfirmOrderResult {
   record Confirmed(OrderView order) implements ConfirmOrderResult {}
   record PaymentDeclined(String orderNumber, String reason) implements ConfirmOrderResult {}
   ```
4. Phản ví dụ (minh hoạ): `confirm(HttpServletRequest request)`. CLI không gọi được.

## H7. Cái được và cái mất

| Được | Mất |
|------|-----|
| Đổi database, cổng thanh toán, thêm kênh vào mà không sửa lõi | Nhiều interface và mapper |
| Test use case không cần hạ tầng | Người mới phải nhảy qua nhiều file |
| Ranh giới do build tool giữ | Với CRUD thuần, port chỉ chuyển tiếp |

Hexagonal **không** quy định bên trong lõi viết thế nào. Transaction Script hay DDD đều được.
