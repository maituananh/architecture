# Chương 1: N-Layer và những chỗ nó bắt đầu đau

## Mục tiêu

Đọc xong chương này, bạn:
- nắm được bài toán sẽ theo ta suốt cuốn sách;
- đọc được luồng khó nhất của nó, xác nhận đơn, và giải thích được vì sao các bước phải theo thứ tự đó;
- chỉ ra được bốn chỗ N-Layer bắt đầu gây khó, bằng code thật chứ không bằng cảm giác.

Chương này không chê N-Layer. Bản [n-layer/](../n-layer/) được viết tử tế, và với nhiều dự án thì như
vậy là đủ (mục 7).

## 1. Bài toán

Một cửa hàng bán hàng qua mạng. Ứng dụng quản lý sản phẩm, tồn kho và đơn hàng.

Một đơn hàng đi qua các trạng thái sau:

```mermaid
flowchart TD
    accTitle: Vòng đời của một đơn hàng
    D(["<b>DRAFT</b>: nháp"]) -- "xác nhận, thu được tiền" --> C(["<b>CONFIRMED</b>: đã xác nhận"])
    D -- "xác nhận, thẻ bị từ chối" --> P(["<b>PAYMENT_FAILED</b>: chưa thu được tiền"])
    P -- "xác nhận lại" --> C
    C -- "xuất giao" --> S(["<b>SHIPPED</b>: đã xuất giao"])
    S -- "giao xong" --> V(["<b>DELIVERED</b>: đã giao"])
    classDef hong fill:#f3e3e3,stroke:#a05252
    classDef xong fill:#d9efdc,stroke:#2f7d4f
    class P hong
    class V xong
```

Hình còn thiếu một trạng thái để khỏi rối: **CANCELLED**, đã huỷ. Đơn ở DRAFT, PAYMENT_FAILED và CONFIRMED đều
huỷ được; huỷ đơn CONFIRMED thì hoàn tiền. Hàng đã xuất giao thì không huỷ được nữa.

Tồn kho có ba con số:
- **tồn thật**: số hàng đang nằm trong kho;
- **đang giữ**: phần đã hứa cho các đơn đã xác nhận nhưng chưa xuất giao;
- **khả dụng** = tồn thật - đang giữ: phần còn bán được.

Ví dụ kho có 10 áo. Khách xác nhận đơn mua 2 áo: tồn thật vẫn là 10, đang giữ 2, khả dụng 8. Khi xuất
giao: tồn thật 8, đang giữ 0.

Vài quy tắc sẽ gặp lại nhiều lần:
- chỉ sửa được đơn nháp (DRAFT);
- mỗi sản phẩm một dòng trong đơn, thêm lại thì cộng số lượng, tối đa 10.000;
- đơn giá là giá lúc thêm vào đơn, sản phẩm đổi giá sau đó không ảnh hưởng;
- giữ hàng cho cả đơn, hoặc không giữ gì;
- sản phẩm ngừng bán chỉ bị đánh dấu, không bị xoá thật (gọi là **xoá mềm**), vì các đơn cũ vẫn nhắc tới
  nó.

## 2. Bốn nhóm class quen thuộc

```mermaid
flowchart TD
    accTitle: Các package của n-layer. Mũi tên nghĩa là "gọi tới"
    C["<b>controller</b>: nhận HTTP, trả JSON"] --> S["<b>service</b>: quy tắc nghiệp vụ, transaction"]
    S --> R["<b>repository</b>: đọc và ghi database"]
    S --> P["<b>payment</b>: cổng thanh toán giả lập"]
    R --> E["<b>entity</b>: dữ liệu, ánh xạ vào bảng"]
    S --> E
```

Tất cả nằm trong một module, chia theo package ở
[com.example.shop](../n-layer/src/main/java/com/example/shop/). Vì chung một module, compiler không
cấm controller gọi thẳng repository. Hàng rào duy nhất là một test:
[LayerRulesTest](../n-layer/src/test/java/com/example/shop/LayerRulesTest.java), viết bằng
**ArchUnit**, thư viện cho phép viết test về việc class nào được dùng class nào.

Thư viện chính, khai báo ở [build.gradle.kts](../n-layer/build.gradle.kts):

| Thư viện | Để làm gì |
|----------|-----------|
| `spring-boot-starter-webmvc`, `-validation` | nhận HTTP, kiểm tra dữ liệu gửi lên |
| `spring-boot-starter-data-jpa`, `postgresql` | đọc ghi database |
| `spring-boot-starter-flyway` | tạo bảng bằng file SQL có đánh số |
| `testcontainers-postgresql` | bật một PostgreSQL thật trong Docker cho mỗi lần chạy test |

## 3. Một thao tác, một kịch bản

Đây là thao tác thêm sản phẩm vào đơn, ở
[OrderService.java](../n-layer/src/main/java/com/example/shop/service/OrderService.java):

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
@Transactional
public OrderResponse addLine(String orderNumber, AddLineRequest request) {
    Order order = findOrder(orderNumber);
    requireEditable(order);
    Product product = findSellableProduct(request.sku());

    Optional<OrderLine> existingLine = findLine(order, request.sku());
    // ...
    if (newQuantity > MAX_QUANTITY_PER_LINE) {
        throw new BusinessException(/* ... */);
    }

    if (existingLine.isPresent()) {
        // Chỉ đổi số lượng. Đơn giá vẫn là giá của lần thêm đầu tiên.
        existingLine.get().setQuantity((int) newQuantity);
    } else {
        order.getLines()
                .add(
                        new OrderLine(
                                order,
                                product.getSku(),
                                product.getName(),
                                product.getPrice(),
                                request.quantity()));
    }
    return saveWithNewTotal(order);
}
```

Method này đọc như một kịch bản: lấy dữ liệu, kiểm tra, sửa, lưu. Còn
[Order](../n-layer/src/main/java/com/example/shop/entity/Order.java) chỉ chứa dữ liệu, với getter và
setter.

Cách viết này có tên: **Transaction Script** (Martin Fowler, *Patterns of Enterprise Application
Architecture*). Giống một công thức nấu ăn: nguyên liệu để trên bàn, mọi bước nằm trong công thức.

- **Khi nào dùng:** quy tắc ít, mỗi thao tác khá độc lập với nhau.
- **Điểm mạnh:** muốn biết "thêm dòng" làm gì, đọc đúng một method là xong.
- **Điểm yếu:** nguyên liệu không tự bảo vệ mình. Ai cầm được `Order` cũng gọi được `setStatus`. Ta sẽ
  gặp lại chuyện này ở mục 6.

## 4. Luồng khó nhất: xác nhận đơn

Xác nhận đơn vừa giữ hàng, vừa thu tiền, vừa đổi trạng thái. Vì vậy method `confirm` có bảy
bước. Các phần sau sẽ quay lại đúng luồng này nhiều lần.

```mermaid
flowchart TD
    accTitle: Bảy bước của confirm, tất cả nằm trong một transaction
    A["<b>1.</b> Khoá đơn"] --> B["<b>2.</b> Key này đã xử lý chưa?"]
    B -- "rồi" --> Z["Trả lại kết quả cũ"]
    B -- "chưa" --> C["<b>3.</b> Đọc các dòng, kiểm tra đơn xác nhận được không"]
    C --> D["<b>4.</b> Giữ hàng, khoá tồn theo thứ tự SKU"]
    D --> E["<b>5.</b> Thu tiền, gửi kèm key"]
    E -- "thu được" --> F["<b>6.</b> Đơn thành CONFIRMED"]
    E -- "thẻ bị từ chối" --> G["<b>6.</b> Trả lại hàng, đơn thành PAYMENT_FAILED"]
    F --> H["<b>7.</b> Lưu đơn và kết quả của key"]
    G --> H
    classDef hong fill:#f3e3e3,stroke:#a05252
    classDef xong fill:#d9efdc,stroke:#2f7d4f
    class G hong
    class F xong
```

Trả lời khách: thu được tiền thì 200, thẻ bị từ chối thì 402.

**Transaction** ở đây là một nhóm thao tác hoặc cùng được lưu, hoặc cùng bị bỏ. Bỏ hết thì gọi là
**rollback**. Năm mục nhỏ dưới đây trả lời câu hỏi: đổi thứ tự hoặc bỏ bớt một bước thì hỏng gì?

### 4.1. Vì sao giữ hàng trước, thu tiền sau

Rollback chỉ trả lại được những gì nằm trong database của ta. Tiền đã thu nằm ở hệ thống của cổng thanh
toán, rollback không với tới.

Vì vậy, việc nào bỏ được thì làm trước, việc nào không rút lại được thì làm sau cùng. Giữ hàng trước mà
thiếu hàng thì dừng ngay, khách chưa mất đồng nào. Thu tiền trước mà thiếu hàng thì phải đi hoàn tiền, và
việc hoàn tiền cũng có thể lỗi.

### 4.2. Vì sao khoá đơn trước tiên

Khách bấm nút xác nhận hai lần thật nhanh. Hai request cùng đọc thấy đơn DRAFT, cùng thấy hợp lệ, và
cùng đi thu tiền.

Cách chặn là **khoá bi quan** (pessimistic lock): khoá trước rồi mới làm, ai đến sau phải chờ. Giống
phòng thử đồ: vào trong, chốt cửa, xong mới mở cho người sau. Ở
[OrderJpaRepository.java](../n-layer/src/main/java/com/example/shop/repository/OrderJpaRepository.java):

<!-- trích: n-layer/src/main/java/com/example/shop/repository/OrderJpaRepository.java -->
```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select o from Order o where o.orderNumber = :orderNumber")
Optional<Order> findForUpdate(String orderNumber);
```

Câu này cố ý không đọc kèm các dòng của đơn. Ta thử trực tiếp trên PostgreSQL: gộp khoá đơn và đọc
dòng vào một câu, trong lúc một request khác đang thêm dòng. Sau khi chờ khoá xong, câu gộp trả về đơn
đã cập nhật nhưng các dòng thì vẫn là dòng **cũ**. Nếu giữ hàng theo dòng cũ, số hàng giữ sẽ lệch với
đơn. Vì thế phải giữ được khoá rồi mới đọc các dòng, bằng một câu riêng. Trong `confirm`, bạn sẽ không
thấy câu riêng đó: Hibernate tự gửi nó khi `order.getLines()` được dùng lần đầu, ở bước 3.

Tồn kho cũng được khoá, và luôn khoá theo thứ tự SKU. Nếu đơn thứ nhất khoá áo rồi chờ quần, còn đơn
thứ hai khoá quần rồi chờ áo, hai bên chờ nhau mãi. Tình huống đó gọi là **deadlock** (khoá chết). Mọi
người cùng khoá theo một thứ tự thì nó không xảy ra.

Khoá bi quan có giá của nó. Khoá được giữ cho tới hết transaction, gồm cả lúc chờ cổng thanh toán. Cổng
chậm 5 giây thì đơn khác có cùng sản phẩm cũng phải chờ 5 giây.

### 4.3. Vì sao cần Idempotency-Key

Khách bấm xác nhận, server đã thu tiền, nhưng mạng đứt trước khi câu trả lời về tới nơi. Khách không
biết đã xong hay chưa, nên bấm lại.

**Idempotency-Key** là một mã do client sinh ra cho mỗi *yêu cầu*. Gửi lại cùng yêu cầu thì gửi cùng mã.
Giống số phiếu ở quầy: đưa lại đúng phiếu cũ thì nhận lại đúng món cũ, không bị tính tiền lần nữa.

Bước 7 lưu mã cùng kết quả vào bảng `payment_attempts`. Bước 2 tra bảng đó: thấy rồi thì trả lại kết
quả cũ, không làm gì thêm.

Vậy sao bước 5 còn phải gửi key cho cổng thanh toán? Vì bảng của ta vẫn còn một kẽ hở: ứng dụng chết ngay
sau khi thu tiền, trước khi commit. Khi đó bảng chưa có gì, và khách bấm lại sẽ đi tới bước thu tiền lần
nữa. Cổng thanh toán nhớ key ở phía họ, nên trả lại giao dịch cũ thay vì thu thêm.

### 4.4. Bị từ chối khác với cổng hỏng

| | Thẻ bị từ chối | Cổng thanh toán hỏng |
|---|----------------|----------------------|
| Là gì | Một câu trả lời: không | Không có câu trả lời |
| Cần lưu gì | Đơn thành PAYMENT_FAILED | Không lưu gì, như chưa từng xảy ra |
| Trong code | trả về `PaymentDeclined` | ném `PaymentUnavailableException` |
| HTTP | 402 | 502 |

Ném exception ra khỏi method có `@Transactional` sẽ làm rollback. Với cổng hỏng, đó đúng là điều ta
muốn. Với thẻ bị từ chối thì không: rollback sẽ xoá luôn trạng thái PAYMENT_FAILED vừa ghi. Vì vậy bị
từ chối phải là một **kết quả trả về**, ở
[ConfirmOrderResult.java](../n-layer/src/main/java/com/example/shop/service/ConfirmOrderResult.java):

<!-- trích: n-layer/src/main/java/com/example/shop/service/ConfirmOrderResult.java -->
```java
public sealed interface ConfirmOrderResult {

    record Confirmed(OrderResponse order) implements ConfirmOrderResult {}

    record PaymentDeclined(String orderNumber, String reason) implements ConfirmOrderResult {}
}
```

`sealed` nghĩa là chỉ có đúng hai khả năng này. Nơi nhận kết quả mà quên xử lý một khả năng thì không
biên dịch được.

### 4.5. Khi hai người cùng sửa đơn nháp

Sửa đơn nháp thì không khoá. Hai người hiếm khi sửa cùng một đơn đúng lúc, và nếu có thì chỉ cần báo
người sau làm lại. Cách này gọi là **khoá lạc quan** (optimistic lock): cứ làm, lúc lưu mới kiểm tra.

`Order` có một cột `version`, tăng lên mỗi lần lưu. Hibernate lưu kèm điều kiện "version vẫn là số tôi
đã đọc". Không khớp nghĩa là có người vừa sửa trước, và người sau nhận lỗi 409
`CONCURRENT_MODIFICATION`.

Vậy sao không dùng khoá lạc quan cho cả xác nhận đơn? Vì nó chỉ phát hiện *lúc lưu*. Khi đó tiền đã thu
hai lần rồi.

## 5. Bộ test đang bảo vệ ta điều gì

[NLayerApiTest](../n-layer/src/test/java/com/example/shop/NLayerApiTest.java) bật ứng dụng thật với
PostgreSQL thật, rồi chạy 67 contract test. Ba nhóm đáng đọc trước:
- [OrderConfirmationContract](../contract-tests/src/main/java/com/example/shop/contract/OrderConfirmationContract.java):
  mọi ngả rẽ của xác nhận đơn, từ C1 đến C16;
- [ConcurrencyContract](../contract-tests/src/main/java/com/example/shop/contract/ConcurrencyContract.java):
  hai request đến cùng lúc, từ X1 đến X5;
- [OrderLifecycleContract](../contract-tests/src/main/java/com/example/shop/contract/OrderLifecycleContract.java):
  xuất giao, giao xong, huỷ.

Mọi lỗi đều được đổi sang HTTP ở một nơi duy nhất,
[GlobalExceptionHandler](../n-layer/src/main/java/com/example/shop/controller/GlobalExceptionHandler.java).
Service chỉ nói "đơn không còn sửa được", không nói "409".

## 6. Bốn chỗ bắt đầu đau

Code chạy đúng, test pass hết. Vậy vấn đề ở đâu? Vấn đề nằm ở lúc phải **thay đổi** và lúc phải **kiểm
tra**.

### Chỗ đau 1: service dính chặt vào JPA

Đây là method sửa sản phẩm, ở
[ProductService.java](../n-layer/src/main/java/com/example/shop/service/ProductService.java):

<!-- trích: n-layer/src/main/java/com/example/shop/service/ProductService.java -->
```java
@Transactional
public ProductResponse update(String sku, UpdateProductRequest request) {
    Product product = findProduct(sku);
    // ... kiểm tra đã ngừng bán chưa
    product.setName(request.name());
    product.setPrice(request.price());
    return ProductResponse.from(product);
}
```

Không có dòng nào gọi `save`, vậy mà giá mới vẫn vào database. Đó là vì `product` là JPA entity: Hibernate
theo dõi nó và tự lưu khi transaction kết thúc. Method này đúng *nhờ* Hibernate. Đọc code mà không biết
điều đó thì không hiểu được, và thay Hibernate bằng thứ khác thì nó lặng lẽ thôi lưu.

### Chỗ đau 2: muốn test một quy tắc phải bật cả hệ thống

Quy tắc "tối đa 10.000 mỗi dòng" chỉ là một phép so sánh. Nhưng nó nằm giữa `addLine`, sau hai lần đọc
database. Để kiểm tra nó, ta đang bật Spring và PostgreSQL. Đo trên máy của tác giả, tính cả thời gian
Gradle:

| Nhóm test | Cần gì | Thời gian |
|-----------|--------|-----------|
| `DraftOrders`, 14 test | Spring, PostgreSQL trong Docker | khoảng 11 giây |
| `FakePaymentClientTest`, 5 test | không cần gì | khoảng 2 giây |

Phần lớn 11 giây là chờ khởi động; bản thân 14 test chỉ mất khoảng 1 giây.

Có thể thay repository bằng object giả của Mockito. Bài tập 3 cho bạn thử, và cho thấy vì sao cách đó
cũng không êm: object giả phải bắt chước cả những việc Hibernate làm ngầm.

### Chỗ đau 3: một quy tắc nằm rải ở nhiều method

Hãy tìm trong code câu trả lời cho câu hỏi: *từ mỗi trạng thái, đơn đi được tới đâu?* Sơ đồ ở mục 1 trả
lời trong một hình. Trong `OrderService`, bạn phải đọc năm nơi: `requireEditable`, `confirm`, `ship`,
`deliver`, `cancel`.

Và không gì bắt người viết method thứ sáu phải nhớ các quy tắc đó. Dòng dưới đây biên dịch được ở bất cứ
đâu có một `Order` (minh hoạ):

<!-- minh hoạ -->
```java
order.setStatus(OrderStatus.DELIVERED); // đơn nháp nhảy thẳng sang "đã giao"
```

Tổng tiền cũng vậy: nó chỉ đúng nếu ai sửa các dòng cũng nhớ gọi `saveWithNewTotal`.

### Chỗ đau 4: đổi database phải sửa service

Service đáng lẽ chỉ nói chuyện nghiệp vụ. Nhưng trong đó có những dòng chỉ đúng với database hiện tại:

| Ở đâu | Dòng code | Biết quá nhiều về |
|-------|-----------|-------------------|
| `ProductService.escapeLike` | `replace("%", "!%")` | ký tự đại diện của `LIKE` trong SQL |
| `ProductService.create` | `catch (DataIntegrityViolationException e)` | cách database báo một SKU đã có |
| `OrderService.create` | `truncatedTo(ChronoUnit.MICROS)` | độ chính xác của PostgreSQL |
| `OrderService.save` | `saveAndFlush` | lúc nào Hibernate tăng `version` |

Chuyển phần tìm kiếm sang một công cụ khác, hay đổi cách lưu, đều phải mở class đang giữ quy tắc nghiệp
vụ ra sửa.

### Bốn chỗ đau, hai nguyên nhân

| Chỗ đau | Nguyên nhân | Phần sách sẽ xử lý |
|---------|-------------|--------------------|
| 1, 2, 4 | Service phụ thuộc vào database và framework | [Clean](khai-niem/4-clean.md), [Hexagonal](khai-niem/2-hexagonal.md), [Onion](khai-niem/3-onion.md) |
| 3 | Dữ liệu một nơi, quy tắc một nơi | [DDD chiến lược](khai-niem/5-ddd-chien-luoc.md), [DDD chiến thuật](khai-niem/6-ddd-chien-thuat.md) |

Hãy nhớ bảng này. Nó báo trước một điều nhiều người nhầm: **đổi kiến trúc không chữa được chỗ đau 3**.
Các bản `without-ddd` sẽ cho thấy điều đó.

## 7. Khi nào N-Layer là đủ

Tách lớp nhiều hơn thì phải trả giá: nhiều class hơn, nhiều chỗ chuyển đổi dữ liệu hơn, người mới mất
nhiều thời gian hơn để tìm đường. Cứ dùng N-Layer khi:
- ứng dụng chủ yếu là thêm, xoá, sửa, xem, ít quy tắc;
- nhóm nhỏ, phần mềm sống ngắn hoặc ít thay đổi;
- không có ý định đổi database hay framework, và chờ mười mấy giây cho một lần test là chấp nhận được.

Phần sản phẩm trong bài toán của ta chính là như vậy.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Controller gọi thẳng repository "cho nhanh" | Bỏ qua mọi quy tắc trong service | Luôn đi qua service, giữ bằng `LayerRulesTest` |
| Trả JPA entity ra làm JSON | Đổi tên một field của entity là đổi luôn API | Dùng DTO, như `OrderResponse` |
| Ném exception cho mọi kết quả không vui | Rollback mất dữ liệu cần lưu | Kết quả nghiệp vụ thì trả về, lỗi kỹ thuật thì ném |
| Hỏi "đã có chưa" rồi mới lưu | Hai request chen nhau, cùng thấy "chưa có" | Để ràng buộc của database bắt trùng, như `ProductService.create` |

## Bài tập

Làm xong mỗi bài, chạy `git restore n-layer` để đưa code về như cũ, và xoá file bạn đã thêm nếu có.

1. **Thử phá: ném exception khi bị từ chối.** Trong `OrderService.confirm`, nhánh `Declined`, thay
   `yield new ConfirmOrderResult.PaymentDeclined(orderNumber, reason);` bằng
   `throw new BusinessException(ErrorCode.PAYMENT_DECLINED, reason);`. Client vẫn nhận 402, vậy có gì
   khác? Đoán trước, rồi chạy `./gradlew :n-layer:test --tests '*OrderConfirmation*'`.
2. **Thử phá: không khoá đơn.** Xoá dòng `@Lock` phía trên `findForUpdate` trong `OrderJpaRepository`.
   Đoán xem test nào fail, rồi chạy `./gradlew :n-layer:test --tests '*Concurrency*'`.
3. **Test bằng Mockito.** Viết một unit test cho `OrderService.addLine`, thay mọi thứ
   trong constructor bằng `mock()`. Kiểm tra hai điều: thêm 10.001 cái thì bị từ chối; thêm 2 cái áo giá
   200.000 thì tổng là 400.000. Điều nào dễ, điều nào vướng, và vướng ở đâu?
4. **Thêm một thao tác.** Cửa hàng muốn API đổi số lượng của một dòng, thay vì xoá đi thêm lại. Chưa cần
   viết code: liệt kê mọi quy tắc mà method mới phải nhớ. Có gì nhắc bạn nếu quên một quy tắc không?

## Tự kiểm tra

1. Kho có 10 áo, hai đơn đã xác nhận giữ tổng cộng 3 áo, một đơn trong số đó (1 áo) vừa xuất giao. Ba con
   số tồn thật, đang giữ, khả dụng là bao nhiêu?
2. Vì sao giữ hàng trước rồi mới thu tiền, không làm ngược lại?
3. Khoá bi quan và khoá lạc quan khác nhau ở điểm nào? Vì sao xác nhận đơn dùng cái thứ nhất?
4. Gửi lại yêu cầu với cùng Idempotency-Key sau một lần bị từ chối thì nhận được gì? Muốn thử thẻ khác
   thì làm thế nào?
5. Trong bốn chỗ đau, chỗ nào không thể chữa bằng cách đổi kiến trúc? Vì sao?

Đáp án: [phu-luc-dap-an.md](phu-luc-dap-an.md#chương-1).

## Đọc thêm

- Chương tiếp theo: [đọc phần khái niệm thế nào](khai-niem/README.md). Nó bắt đầu đúng từ bốn chỗ đau ở trên.
- Bản đồ khái niệm: [concept-map.md](concept-map.md).
- Quyết định liên quan: [ADR 002](adr/002-contract-test-qua-http.md),
  [ADR 003](adr/003-dinh-dang-loi.md), [ADR 006](adr/006-khoa-va-idempotency.md).
