# Chương 23: Application Service, và khi nào không cần DDD

## Mục tiêu

Đọc xong chương này, bạn:
- nói được việc nào thuộc Application Service, việc nào thuộc model;
- biết cái giá của việc giữ một transaction trong lúc chờ cổng thanh toán;
- biết vì sao phần sản phẩm của cửa hàng cố ý không làm DDD;
- chỉ được mỗi quy tắc trong 14 quy tắc nằm ở class nào.

| Câu hỏi | Mục |
|---------|-----|
| Ai gọi các object theo đúng thứ tự? | 1 |
| Một transaction hay hai? | 2 |
| Phần nào không cần DDD? | 3 |
| 14 quy tắc rốt cuộc nằm đâu? | 4 |

```mermaid
flowchart LR
    accTitle: Application Service kể các bước, model giữ luật
    C["Web, dòng lệnh,<br/>test"] --> A["Application<br/>Service"]
    A --> M["Order, StockItem<br/>(giữ luật)"]
    A --> R["Repository"]
    A --> P["Cổng thanh toán"]
    classDef core fill:#d9efdc,stroke:#2f7d4f
    class A,M core
```

## 1. Application Service
<!-- khái niệm: Application Service -->

### Chuyện hỏng

`OrderService` của `n-layer` làm mọi thứ: hỏi database, kiểm luật, giữ hàng, thu tiền, đổi trạng thái. Muốn biết cửa hàng cho
xác nhận đơn khi nào, bạn đọc lẫn giữa các câu lưu và lời gọi cổng thanh toán. Viết thêm một việc mới thì phải tự nhớ mọi
luật (chỗ đau 3 ở chương 3).

### Vì sao nó ra đời

Từ chương 15, luật đã chuyển vào
[`Order`](../onion/with-ddd/domain-model/src/main/java/com/example/shop/ordering/domain/Order.java) và `StockItem`. Nhưng vẫn còn việc không object nào nên làm: lấy đơn ra, mở
transaction, gọi cổng thanh toán, cất lại. `Order` mà tự làm thì nó phải biết database và mạng.

### Nó là gì

**Application Service là người kể các bước của một use case: lấy aggregate, bảo nó làm, gọi ra ngoài, cất lại. Nó không tự
quyết định luật nghiệp vụ.**

Giống ca trưởng ở quầy: làm đúng trình tự, gọi kho, quẹt thẻ, cất hoá đơn. Giảm giá bao nhiêu thì không phải ca trưởng nghĩ
ra.

Eric Evans yêu cầu tách phần nghiệp vụ khỏi "application logic that is not business logic", tức phần điều hành ứng dụng mà
không phải luật nghiệp vụ. Chữ *Application Service* không được định nghĩa trong cuốn DDD Reference; sách dùng nó theo cách
gọi phổ biến.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Use case (chương 8) | Use case là **việc** người dùng muốn làm. Application Service là **class** làm việc đó. Bên Clean class ấy tên là Interactor |
| Domain Service (chương 35) | Object **giữ một luật** cần nhiều object mà không thuộc riêng object nào, như tính giảm giá từ đơn và các chương trình. Application Service không giữ luật. `InventoryService` chỉ tìm các mặt hàng rồi bảo từng cái tự giữ, nên vẫn là người kể bước |
| `PaymentService` của bản Onion | Là cửa ra hệ thống ngoài, đúng vai `PaymentGateway` |
| `@Service` của Spring | Chỉ bảo Spring tạo object, không nói gì về vai |

### Trước và sau

Cùng một đoạn của use case "xác nhận đơn".

**Trước,** `n-layer`: service tự hỏi trạng thái rồi tự quyết.

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
        // 3. Đơn có xác nhận được không?
        if (order.getStatus() != OrderStatus.DRAFT
                && order.getStatus() != OrderStatus.PAYMENT_FAILED) {
            throw invalidState(order, "xác nhận");
        }
        if (order.getLines().isEmpty()) {
            throw new BusinessException(
                    ErrorCode.ORDER_EMPTY, "Đơn " + orderNumber + " chưa có sản phẩm nào.");
        }

        // 4. Giữ hàng trước khi thu tiền, để không thu tiền của đơn không có hàng.
        inventoryService.reserve(quantityBySku(order));
```

**Sau,** `onion/with-ddd`: service bảo đơn tự trả lời.

<!-- trích: onion/with-ddd/application-service/src/main/java/com/example/shop/ordering/application/DefaultOrderApplicationService.java -->
```java
        // Hỏi đơn trước, rồi mới giữ hàng, rồi mới thu tiền.
        order.ensureCanBeConfirmed();
        List<StockRequest> goods = StockRequests.from(order);
        inventory.reserve(goods);
```

Đếm câu `if` thì được thế này:

| Đếm ở đâu | `n-layer` | `onion/with-ddd` |
|-----------|-----------|------------------|
| Riêng đường xác nhận đơn | 5: trạng thái (R3), đơn rỗng (R1), ba câu về gửi lại (R12) | 3: cả ba về gửi lại (R12) |
| Cả class điều phối đơn | 11 | 4 |
| Trong class `Order` | 0 | 9 |

Đây chỉ là đếm chữ `if` trong ba class đó, không đếm `switch`, không đếm các class khác, nên chỉ để ước lượng. Cộng lại là
11 so với 13: **DDD không làm bớt câu `if`**. Nó đổi chỗ của chúng. Luật của đơn nằm cạnh dữ liệu của đơn, và
service còn lại những việc thật sự là điều phối.

Service chưa sạch hẳn luật. Ba quy tắc vẫn có phần nằm ở đây, vì chúng cần nhiều hơn một object:

- **R11:** thẻ bị từ chối thì service bảo kho thôi giữ, rồi bảo đơn ghi nhận thất bại.
- **R12:** nhớ yêu cầu nào đã xử lý. Đây là chuyện của việc gọi qua mạng nhiều hơn của bán áo, nhưng chủ cửa hàng quan tâm
  (không thu hai lần), nên sách vẫn kể nó trong 14 quy tắc.
- **R14:** service hỏi `order.isPaidAndNotShipped()` rồi tự làm: hoàn tiền xong mới huỷ.

"Không tự quyết luật" nghĩa là service không tự xét dữ liệu của đơn để phán đúng sai. Nó hỏi model, rồi lo thứ tự các việc.

### Thử phá

Phép thử cho Application Service: thêm một kênh mới, chẳng hạn một lệnh dòng lệnh, có phải chép câu `if` nghiệp vụ nào sang
không? Cả hai bản đều qua phép thử ở các luật vừa đếm, vì kênh mới chỉ việc gọi service. Nhưng `n-layer` còn một luật nằm
**ngoài** service:

<!-- trích: n-layer/src/main/java/com/example/shop/dto/AddLineRequest.java -->
```java
public record AddLineRequest(
        @NotNull @Pattern(regexp = SkuFormat.REGEX, message = SkuFormat.MESSAGE) String sku,
        @NotNull @Min(1) Integer quantity) {}
```

`@Min(1)` chỉ được kiểm khi request đi qua controller có `@Valid`. Kênh gọi thẳng service thì không ai kiểm:

<!-- minh hoạ -->
```java
orders.addLine(orderNumber, new AddLineRequest("AO-THUN", -3)); // không qua @Valid
```

Tác giả viết test gọi thẳng service của hai bản, trên một đơn đang có 5 áo:

| Gọi "thêm" | `n-layer` | `onion/with-ddd` |
|------------|-----------|------------------|
| `-3` cái | **Nhận.** Đơn còn 2 áo | `InvalidValueException`, đơn vẫn 5 áo |
| `0` cái | Nhận, đơn không đổi | `InvalidValueException` |

"Thêm âm ba áo" đã lặng lẽ thành bớt ba áo. Bản có DDD chặn được vì `Quantity` kiểm ngay lúc được tạo (chương 16), ai gọi
cũng vậy:

<!-- trích: onion/with-ddd/domain-model/src/main/java/com/example/shop/sharedkernel/Quantity.java -->
```java
    public Quantity {
        if (value < 1) {
            throw new InvalidValueException("Số lượng phải từ 1 trở lên.");
        }
    }
```

Không cần DDD vẫn vá được: thêm một câu `if` vào `OrderService`. Khác ở chỗ câu `if` đó phải được nhớ, còn kiểu `Quantity`
thì không cho quên.

### Được gì, mất gì

So với một service viết kiểu Transaction Script như `OrderService`:

| Được | Ví dụ |
|------|-------|
| Đọc method là thấy trình tự, không lẫn điều kiện | `order.ensureCanBeConfirmed()`, `inventory.reserve`, `payment.charge`, `order.confirm` |
| Đổi luật của đơn không phải mở service | Sửa trong `Order` |

Hai cái được này đến cùng việc chuyển luật vào model (chương 15). Còn "kênh mới gọi lại được" thì `OrderService` cũng có.

| Mất | Ví dụ |
|-----|-------|
| Muốn hiểu "xác nhận" phải đọc hai nơi | Service cho trình tự, `Order` cho điều kiện |
| Phải quyết từng việc đặt ở đâu | R14 nằm nửa ở đơn, nửa ở service |
| Service vẫn dài | Gửi lại, hoàn tiền, thẻ bị từ chối đều còn ở đây |

### Khi nào dùng, khi nào thừa

**Dùng khi** một việc phải chạm nhiều thứ theo thứ tự: aggregate, repository, hệ thống ngoài.

**Thừa khi** method chỉ chuyển tiếp một lời gọi, như `listOrders`: hỏi `summaries.find` rồi trả về. Repo vẫn giữ nó để mọi
use case đi cùng một cửa; đổi lại là một method không làm gì thêm.

## 2. Một transaction hay hai

Repo chọn **một** transaction cho cả xác nhận đơn: khoá đơn, giữ hàng, gọi cổng thanh toán, cất. Cách này đơn giản: cổng lỗi
thì rollback, database không còn gì dang dở (chương 6). Tiền thì chưa chắc: cổng thu xong mà không kịp trả lời, hay ứng dụng
chết trước khi commit, thì tiền đã thu mà đơn vẫn nháp. Khi đó khách gửi lại với cùng key thì cổng trả lại giao dịch cũ và
đơn được xác nhận; không gửi lại thì phải đối soát (chương 3).

Cái giá nằm ở thời gian chờ cổng. Chương 6 đã đo một mặt: cổng chậm 2 giây thì đơn thứ hai cùng mua áo mất 4 giây. Còn một
mặt nữa. Mỗi transaction đang mở giữ một **kết nối database**, và ứng dụng chỉ có một số kết nối có hạn (HikariCP, bộ quản
kết nối mà Spring Boot dùng, mặc định 10). Tác giả cho cổng chậm 2 giây, rồi trong lúc đó xem một đơn **không liên quan** (gửi yêu cầu xem khoảng nửa giây sau đó):

| Số đơn đang chờ cổng | Thời gian xem đơn kia |
|----------------------|-----------------------|
| 0 | 23 ms |
| 5 | 29 ms |
| 10 | **1521 ms** |

Đủ 10 đơn đang chờ thì hết kết nối, và cả việc chỉ đọc cũng phải xếp hàng. Số đo phụ thuộc máy; cái đáng nhớ là bước nhảy
ở con số 10.

### Cách dùng hai transaction

<!-- minh hoạ -->
```java
Order order = transaction.call(() -> holdForPayment(command)); // khoá, giữ hàng, đơn thành PAYMENT_PENDING
ChargeResult result = payment.charge(                          // không giữ khoá, không giữ kết nối
        command.idempotencyKey(), order.total(), command.paymentToken());
transaction.call(() -> recordResult(order.number(), result));   // khoá lại, xác nhận hoặc trả hàng
```

Cần trạng thái mới `PAYMENT_PENDING` để trong lúc chờ không ai sửa đơn hay xác nhận lần nữa.

| Được | Ví dụ |
|------|-------|
| Khoá và kết nối được trả lại trong lúc chờ | Cổng chậm không kéo theo các yêu cầu khác |
| Có dấu vết trước khi thu tiền | Đơn kẹt ở `PAYMENT_PENDING` cho biết cần đối soát đơn nào |

| Mất | Ví dụ |
|-----|-------|
| Thêm một trạng thái và luật cho nó | Đơn đang chờ có huỷ được không? |
| R12 phải viết lại | Transaction đầu phải ghi một lần thử đang chờ theo key. Không có nó thì khách gửi lại chỉ nhận lỗi trạng thái, không tới được cổng |
| Phải có việc chạy định kỳ | Dọn đơn kẹt vì ứng dụng chết giữa hai transaction |
| Nhiều đường lỗi hơn để test | Lỗi ở transaction thứ hai, sau khi tiền đã thu |

Repo chọn một transaction để bài toán đủ nhỏ cho người học. Với cổng thanh toán thật, chậm thất thường và nhiều người mua,
tác giả sẽ chọn hai transaction, và trả đủ các cái mất ở trên.

## 3. Khi nào không cần DDD: phần sản phẩm

Phần sản phẩm của bản có DDD viết gần như bản không có. Sửa sản phẩm là lấy ra, đổi, cất:

<!-- trích: onion/with-ddd/application-service/src/main/java/com/example/shop/inventory/application/DefaultProductApplicationService.java -->
```java
                    Product product = find(command.sku());
                    product.ensureAvailable();
                    Product updated =
                            product.withDetails(command.name(), new Money(command.price()));
                    products.save(updated);
                    return ProductView.from(updated);
```

Đếm các file có chữ "Product" trong tên, không kể test: `clean/without-ddd` có 14 file, `clean/with-ddd` có 16. Hai file thêm là
`ProductSnapshot` và `SellableProduct`, và cả hai phục vụ **đơn hàng**, không phải việc quản lý sản phẩm.

Thử làm "đủ bộ DDD" cho sản phẩm, gồm cả **sự kiện** (thông báo một việc đã xảy ra, chương 36):

<!-- minh hoạ -->
```java
public class Product {                                  // Aggregate Root thay cho record
    public void rename(ProductName newName) { /* ... */ }
    public void changePrice(Price newPrice) { /* ... ghi sự kiện ProductPriceChanged */ }
    public void discontinue() { /* ... ghi ProductDiscontinued */ }
}
public record ProductName(String value) { /* 1 đến 200 ký tự */ }
public record Price(long amount) { /* 1 đến 1.000.000.000 */ }
public record ProductPriceChanged(Sku sku, Price newPrice) {}
public record ProductDiscontinued(Sku sku) {}
```

Rồi xem có luật nào để giữ:

| Luật của sản phẩm | Hôm nay ở đâu |
|-------------------|---------------|
| Tên không rỗng, tối đa 200 ký tự | Annotation trên request |
| Giá từ 1 đến 1 tỷ | Annotation trên request; `Money` chặn số âm, bảng có `check (price > 0)` |
| SKU khớp `[A-Z0-9-]{3,32}` | Annotation trên request; `Sku` chỉ chặn rỗng |
| SKU không dùng lại (R13) | Khoá chính của bảng |
| Ngừng bán thì không sửa, không thêm vào đơn | `Product.ensureAvailable()` |

Ba dòng đầu là kiểm dữ liệu vào, không có chuyện nhiều dữ liệu phải khớp với nhau. Đủ bộ DDD thì thêm bốn kiểu mới, mapper
phức tạp hơn, và hai sự kiện chưa ai nghe.

- **Được:** luật về tên và giá đúng cho mọi kênh, không chỉ kênh web.
- **Mất:** thêm kiểu, thêm mapper, thêm test cho phần cửa hàng không cần làm giỏi hơn ai (supporting, chương 10).

Repo chọn đơn giản. Cái giá cùng loại với chuyện `-3` ở mục 1. Tác giả gọi thẳng `DefaultProductApplicationService.create`, mỗi
lần một SKU mới tinh:

| Đưa vào | Kết quả |
|---------|---------|
| Tên rỗng | **Được tạo** |
| SKU `ao thun` | **Được tạo** |
| Giá 2 tỷ | **Được tạo** |
| Giá 0, tên 201 ký tự, hoặc SKU 33 ký tự | `ProductAlreadyExistsException`: "SKU ... đã được dùng" |

Dòng cuối là lỗi báo nhầm. Database chặn đúng, nhưng repository coi mọi lỗi ràng buộc là trùng khoá:

<!-- trích: onion/with-ddd/infrastructure/src/main/java/com/example/shop/infrastructure/persistence/inventory/JpaProductRepository.java -->
```java
        } catch (DataIntegrityViolationException e) {
            // Dữ liệu đã được kiểm tra, nên ở đây chỉ có thể là trùng khoá chính.
            throw new ProductAlreadyExistsException(product.sku().value());
        }
```

Câu trong comment chỉ đúng khi request đi qua web. Chương 18 đã cảnh báo chính điều này.

DDD là lựa chọn cho **từng phần**, không phải cho cả ứng dụng. Khi sản phẩm có lịch giá, giá phải được duyệt, hay nhiều quy
tắc khuyến mãi bám vào nó, thì câu trả lời đổi.

## 4. Mười bốn quy tắc nằm đâu

Chương 2 để trống cột "Nằm ở đâu?". Chương 3 đã điền cho `n-layer`; giờ đặt thêm bản có DDD bên cạnh, lấy theo
`onion/with-ddd`. `clean/with-ddd` dùng cùng `Order`, `StockItem`,
`Product` (tên class điều phối khác); `hexagonal/with-ddd` có thêm giảm giá nên tổng tiền trừ thêm phần giảm. `InventoryService` ở cột phải không phải class cùng tên của `n-layer`: nó nằm ở module application và hiện thực
`InventoryApi`.

| Quy tắc | `n-layer` | Bản có DDD |
|---------|-----------|------------|
| R1 đơn có dòng mới xác nhận | `OrderService.confirm` | `Order.ensureCanBeConfirmed` |
| R2 chỉ sửa đơn nháp | `OrderService.requireEditable` | `Order.ensureEditable` |
| R3 đổi trạng thái đúng mũi tên | `OrderService.confirm`, `ship`, `deliver`, `cancel` | `Order.ensureCanBeConfirmed`, `ship`, `deliver`, `cancel` |
| R4 từ 1 đến 10.000 mỗi dòng | `OrderService.addLine`, `AddLineRequest` | `Order.requireWithinLimit`, `Quantity` |
| R5 không thêm hàng ngừng bán | `OrderService.findSellableProduct` | `Product.ensureAvailable`, gọi từ `InventoryService.getSellableProduct` |
| R6 giá lúc thêm | `OrderService.addLine` | `ProductSnapshot`, `Order.addLine` |
| R7 mỗi sản phẩm một dòng | `OrderService.addLine` | `Order.addLine` |
| R8 tổng bằng tổng các dòng | `OrderService.saveWithNewTotal` | `Order.total` |
| R9 giữ không vượt tồn | `InventoryService.reserve` | `StockItem.reserve`, `change` |
| R10 giữ cả đơn hoặc không gì | `InventoryService.reserve` | `InventoryService.apply`, trong một transaction |
| R11 thẻ bị từ chối | `OrderService.confirm` | `DefaultOrderApplicationService.confirmInTransaction`, `Order.markPaymentFailed` |
| R12 gửi lại không thu hai lần | `OrderService.confirm`, `earlierResult` | `DefaultOrderApplicationService.confirmInTransaction`, `earlierResult` |
| R13 SKU dùng một lần | `ProductService.create`, khoá chính | `DefaultProductApplicationService.create`, khoá chính |
| R14 hoàn tiền rồi mới huỷ | `OrderService.cancel` | `DefaultOrderApplicationService.cancel`, `Order.isPaidAndNotShipped` |

Nhìn cột phải theo nhóm:

| Ai giữ | Quy tắc |
|--------|---------|
| Model | R1 đến R9 |
| Phải điều phối nhiều thứ, nên có phần ở một class service | R10 (ở `InventoryService`), R11, R12, R14 |
| Database | R13 |

"Đưa luật vào model" không có nghĩa là **mọi** luật. Luật nào cần gọi hệ thống ngoài, cần nhiều aggregate, hay cần so với mọi
object khác đang có thì nằm chỗ khác. Muốn test bốn luật ở dòng giữa thì phải dựng cả use case.

Xác nhận đơn (R10, R11) sửa đơn và nhiều `StockItem` trong một transaction, lệch với lời khuyên "mỗi transaction một aggregate". Chương 36
quay lại chuyện này.

Đến đây là hết phần khái niệm. Còn hai chương để ghép chúng lại: chương 24 làm mẫu từ một yêu cầu tới bản thiết kế, chương 25 để bạn tự
làm. Sau đó Phần V, VI, VII đặt chính những class của cửa hàng vào ba kiến trúc.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Application Service tự `if` trạng thái rồi `setStatus` | Luật rải lại như cũ | Gọi method của aggregate |
| Đưa gọi cổng thanh toán vào `Order` | Model biết mạng, khó test | Service gọi, rồi báo kết quả cho đơn |
| Kiểm dữ liệu chỉ bằng annotation trên request | Kênh khác lọt qua | Luật của nghiệp vụ nằm ở kiểu hoặc model |
| Làm đủ bộ DDD cho mọi bảng | Nhiều class, không luật nào | Chỉ làm ở phần có luật đáng giữ |
| Giữ transaction chờ hệ thống chậm mà không đo | Hết kết nối, mọi thứ đứng | Đo, rồi cân nhắc hai transaction |

## Bài tập

1. **Kênh mới cho sản phẩm.** Bạn viết lệnh nhập sản phẩm từ file, gọi thẳng `DefaultProductApplicationService.create`. Phải
   tự kiểm những gì?
2. **Chuyển R14.** Đồng nghiệp muốn bỏ câu `if` trong `cancel` bằng cách để `Order.cancel()` tự hoàn tiền. Vì sao không nên?
   Có cách nào để service khỏi phải hỏi trạng thái không?
3. **Trạng thái mới.** Thêm `PAYMENT_PENDING` cho cách hai transaction. Đọc `Order` và chỉ ra method nào tự xử lý đúng, method
   nào sai.
4. **Luật mới.** Đơn trên 5 triệu phải được chủ cửa hàng duyệt trước khi thu tiền. Phần nào vào `Order`, phần nào vào
   Application Service?

## Tự kiểm tra

1. Application Service khác Domain Service ở đâu?
2. DDD làm bớt hay đổi chỗ các câu `if`?
3. Vì sao `-3` lọt qua `n-layer` khi gọi thẳng service?
4. Một transaction giữ những gì trong lúc chờ cổng thanh toán?
5. Vì sao phần sản phẩm không làm DDD?

Đáp án: [phụ lục đáp án, chương 23](phu-luc-dap-an.md#chương-23).

## Đọc thêm

- Cùng chỗ này ở ba bản `with-ddd`: xác nhận đơn ([Clean](../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/ConfirmOrderInteractor.java), [Hexagonal](../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/ConfirmOrderService.java), [Onion](../onion/with-ddd/application-service/src/main/java/com/example/shop/ordering/application/DefaultOrderApplicationService.java)).
- Eric Evans, [DDD Reference](https://www.domainlanguage.com/wp-content/uploads/2016/05/DDD_Reference_2015-03.pdf), 2015, mục
  *Layered Architecture* và *Services* (CC BY 4.0).
- HikariCP, [bảng cấu hình](https://github.com/brettwooldridge/HikariCP#gear-configuration-knobs-baby), mục
  `maximumPoolSize`.
