# Hexagonal: chỉ có trong và ngoài

**Hexagonal Architecture**, còn gọi là **Ports and Adapters**, do Alistair Cockburn mô tả (bài viết năm 2005). Ý chính, diễn
lại: ứng dụng phải chạy được như nhau dù người gọi nó là người dùng, một chương trình khác hay một bộ test, và dù phía sau nó
là database thật hay đồ giả.

Bạn đã biết Clean, nên phần này ngắn: phần lớn là **tên khác cho điều đã học**, cộng vài điểm mà Hexagonal nhìn khác.

Vẫn request "xác nhận đơn", nhưng lần này hãy nhìn xem **có bao nhiêu thứ có thể đứng ở mỗi bên**:

```mermaid
flowchart LR
    accTitle: Ứng dụng ở giữa. Bên trái là những ai gọi vào, bên phải là những gì ứng dụng gọi ra
    HTTP["Controller"] --> IN(["Port vào"])
    TEST["Test"] --> IN
    CLI["Dòng lệnh<br/>(chưa làm)"] -.-> IN
    IN --> APP["<b>Lõi</b><br/>đơn hàng, tồn kho"]
    APP --> R(["Port ra:<br/>lưu đơn"])
    APP --> Y(["Port ra:<br/>thu tiền"])
    R --- DB["JPA"]
    Y --- F["Giả lập"]
    Y --- L["LegacyPay"]
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    class IN,APP,R,Y loi
```

Hình lục giác không mang ý nghĩa gì về số sáu. Cockburn vẽ vậy để có nhiều cạnh mà cắm, thay cho hình các tầng "trên" và
"dưới" của N-Layer.

---

## H1. Lõi: trong và ngoài

**Chuyện hỏng.** Trong N-Layer, database nằm ở **đáy**. Nói tới đáy là nói tới nền móng, nên người ta thường thiết kế bảng
trước, rồi nghiệp vụ mọc lên theo bảng.

**Là gì.** Hexagonal bỏ trên dưới, chỉ còn **trong** và **ngoài**. **Lõi** (*application core*) giữ nghiệp vụ và use case.
Mọi công nghệ ở ngoài, kể cả database.

**Phép thử.** Bỏ Spring và PostgreSQL đi, dòng code này còn ý nghĩa không? "Đơn đã xác nhận không sửa dòng" thì còn, thuộc
lõi. "Trả HTTP 409" hay "bảng `orders`" thì không, thuộc bên ngoài.

| Clean | Hexagonal ở repo này |
|-------|----------------------|
| `entities` | `domain` |
| `use-cases` | `application` |
| `interface-adapters` | Tách nhỏ: `adapter-in-web`, `adapter-out-persistence`, `adapter-out-payment`... |
| `bootstrap` | `bootstrap` |

Việc lõi chia thành `domain` và `application` là lựa chọn của repo. Cockburn không quy định bên trong lõi có mấy phần.

## H2. Port: ổ cắm mang tên mục đích

**Là gì.** **Port** là interface **do lõi sở hữu**, nói về **một mục đích** trao đổi với bên ngoài. Nó là input boundary hay
gateway của Clean (C5, C9), gộp dưới một tên.

Giống cổng USB trên máy tính: cổng quy định cách cắm, không quan tâm bạn cắm chuột hay bàn phím.

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/port/out/PaymentPort.java -->
```java
public interface PaymentPort {
    // ...
    ChargeResult charge(String idempotencyKey, Money amount, String paymentToken);
    // ...
    void refund(String paymentReference, Money amount);
```

**Đặt tên theo mục đích, không theo công nghệ.** `PaymentPort` nói "tôi cần thu tiền". Nếu đặt là `KafkaPort` hay có method
`saveToPostgres(...)` thì công nghệ đã lọt vào lõi qua cái tên.

## H3. Hai phía: ai gọi ai

**Là gì.** Có hai loại port, phân biệt bằng một câu hỏi: **ai khởi xướng?**

| | Port vào | Port ra |
|--|----------|---------|
| Ai khởi xướng | Bên ngoài gọi lõi | Lõi gọi bên ngoài |
| Tên khác | *driving*, *primary*, *inbound* | *driven*, *secondary*, *outbound* |
| Ai viết code phía sau interface | Lõi | Bên ngoài |
| Trong Clean là | Input boundary | Gateway |
| Ví dụ | `ConfirmOrderUseCase` | `OrderRepository`, `PaymentPort` |

**Lỗi hay gặp.** Nghĩ "vào" là dữ liệu đi vào. Xem đơn thì dữ liệu đi **ra**, nhưng vẫn là port vào, vì bên ngoài khởi xướng.

## H4. Adapter: đầu chuyển phích cắm

**Là gì.** **Adapter** nối **một công nghệ** với **một port**. Giống đầu chuyển phích cắm khi đi nước ngoài: ổ điện không
đổi, phích của bạn không đổi, đầu chuyển nằm giữa.

- **Adapter vào** đổi tín hiệu bên ngoài thành lời gọi port. `OrderController` là một.
- **Adapter ra** viết code thật cho port. `JpaOrderPersistenceAdapter` là một.

**Hai adapter cho cùng một port.** Đây là lời hứa lớn nhất của Hexagonal, và repo làm thật. Cổng thanh toán giả lập:

<!-- trích: hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/FakePaymentAdapter.java -->
```java
@Component
@ConditionalOnProperty(
        name = "shop.payment.provider",
        havingValue = "fake",
        matchIfMissing = true)
class FakePaymentAdapter implements PaymentPort {
```

Và hệ thanh toán cũ LegacyPay, với lớp dịch đã gặp ở S10:

<!-- trích: hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/legacy/LegacyPaymentAdapter.java -->
```java
@Component
@ConditionalOnProperty(name = "shop.payment.provider", havingValue = "legacy")
class LegacyPaymentAdapter implements PaymentPort {

    private final LegacyPaySystem legacyPay = new LegacyPaySystem();
    private final LegacyPaymentTranslator translator = new LegacyPaymentTranslator();

    @Override
    public ChargeResult charge(String idempotencyKey, Money amount, String paymentToken) {
        LegacyPayRequest request = translator.toRequest(idempotencyKey, amount, paymentToken);
        return translator.toChargeResult(legacyPay.doTrx(request));
    }
```

Đổi cổng thanh toán là đổi **một dòng cấu hình** `shop.payment.provider`. Test `LegacyPaymentApiTest` chạy ứng dụng với
LegacyPay để chứng minh điều đó.

**Adapter vào không nhất thiết là web.** Người gọi có thể là một sự kiện. `OrderConfirmedListener` (T17) là adapter vào: nó
nghe tin "đơn đã xác nhận" rồi gọi port `SendOrderConfirmationUseCase`.

**Giữ adapter mỏng.** Chỉ dịch. Thấy `if (order.total() > ...)` trong controller là nghiệp vụ đã rỉ ra ngoài. Các adapter
cũng không được biết nhau: `adapter-in-web` gọi thẳng `adapter-out-persistence` là đi tắt qua lõi. Trong repo có test chặn
việc này.

## H5. Đối xứng: database cũng chỉ là khách

**Là gì.** Nhìn lại hình đầu phần: bên trái và bên phải giống nhau. Web và database đều chỉ là thứ bên ngoài, cắm vào lõi qua
port. Đó là tính **đối xứng**.

```text
N-Layer      web  →  service  →  repository  →  database
Hexagonal    web  →  lõi  ←  database
```

**Hệ quả thực tế.** Bạn viết xong và test xong "xác nhận đơn" rồi mới cần chọn database. Trước đó, một cái `Map` trong bộ
nhớ cắm vào port `OrderRepository` là đủ.

## H6. Command, Query, Result: gói hàng qua cổng

Giống input data và output data của Clean (C6), nhưng repo đặt tên theo ý định: **command** là yêu cầu thay đổi, **query** là
yêu cầu đọc, **result** là kết quả.

Điểm khác đáng nói nhất so với Clean: port vào **trả về** kết quả, không đẩy ra qua output boundary.

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/port/in/ConfirmOrderUseCase.java -->
```java
public interface ConfirmOrderUseCase {

    ConfirmOrderResult confirm(ConfirmOrderCommand command);
    // ...
    sealed interface ConfirmOrderResult {

        record Confirmed(OrderView order) implements ConfirmOrderResult {}

        record PaymentDeclined(String orderNumber, String reason) implements ConfirmOrderResult {}
    }
}
```

`sealed` nghĩa là chỉ có đúng hai kết cục này. Controller dùng `switch`, quên một kết cục thì không biên dịch được:

<!-- trích: hexagonal/with-ddd/adapter-in-web/src/main/java/com/example/shop/adapter/web/OrderController.java -->
```java
        return switch (confirmOrder.confirm(command)) {
            case Confirmed(OrderView order) -> OrderResponse.from(order);
            case PaymentDeclined(String number, String reason) ->
                    throw new PaymentDeclinedException(number, reason);
        };
```

Bốn dòng này làm việc của cả class `ConfirmOrderPresenter` (C8). Ngắn hơn, đổi lại cách hiển thị nằm ngay trong controller.
Đây là phong cách của repo, Hexagonal không cấm dùng presenter.

## H7. Hexagonal không có DDD và có DDD

Hexagonal **không nói gì** về bên trong lõi. Vì vậy hai bản trong repo giống hệt nhau ở bên ngoài và rất khác ở bên trong.

Đoạn kiểm tra trước khi xác nhận đơn, **không có DDD**:

<!-- trích: hexagonal/without-ddd/application/src/main/java/com/example/shop/application/service/ConfirmOrderService.java -->
```java
        if (order.getStatus() != OrderStatus.DRAFT
                && order.getStatus() != OrderStatus.PAYMENT_FAILED) {
```

**Có DDD:**

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/ConfirmOrderService.java -->
```java
        order.ensureCanBeConfirmed();
```

| Câu hỏi | Không có DDD | Có DDD |
|---------|--------------|--------|
| Đổi cổng thanh toán | Đổi adapter | Giống hệt: công của **kiến trúc** |
| Luật của đơn nằm ở | Các class `*Service` trong lõi | `Order`: công của **model biết giữ luật** |
| Lõi chia theo | Loại class: `port/in`, `port/out`, `service` | Nghiệp vụ trước: `ordering`, `inventory`: **phần riêng của DDD** |
| Một port nói bằng | `String`, `long` | `OrderNumber`, `Money` |

Bản không DDD là một lời nhắc: **có port và adapter đầy đủ mà nghiệp vụ vẫn rải rác.** Nhiều dự án dừng ở đây và tưởng đã
làm DDD.

## H8. Hexagonal: được gì, mất gì

**Được**

- Ít khái niệm nhất: trong, ngoài, port, adapter
- Đổi database, thêm kênh vào mà không sửa lõi (riêng thêm kênh vào thì N-Layer cũng làm được, [chương 28](../28-hexagonal.md#10-ưu-điểm))
- Adapter tách riêng nên máy chặn được chúng gọi nhau

**Mất**

- Không chỉ cách tổ chức bên trong lõi
- Nhiều interface chỉ có một bản viết thật
- Nhiều module nhỏ

**Khi nào hợp.** Ứng dụng nối với nhiều hệ thống ngoài, hoặc hệ thống ngoài hay đổi. **Khi nào thừa.** Chỉ có một màn hình
và một database, không định đổi.

---

Hexagonal nói rõ trong và ngoài, nhưng để ngỏ bên trong. Kiến trúc cuối cùng nói tiếp đúng chỗ đó: **bên trong xếp thành mấy
lớp?**
