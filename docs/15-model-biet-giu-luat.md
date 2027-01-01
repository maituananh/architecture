# Chương 15: Model biết giữ luật

## Mục tiêu

Đọc xong chương này, bạn:
- nhận ra một model "thiếu máu" trong code, và nói được nó gây ra chuyện gì;
- chuyển được một class chỉ có getter, setter thành class tự giữ luật, qua năm bước, test xanh sau mỗi bước;
- biết luật nào nên nằm trong object, luật nào phải ở ngoài;
- viết được code theo kiểu "bảo object làm", không "hỏi rồi quyết thay";
- phân biệt được lợi ích nào đến từ kiểu viết này, lợi ích nào đến từ DDD.

Phần III trả lời "chia bài toán thế nào". Phần IV phóng to vào một vùng: **viết model ra sao**. Chương này bắt đầu bằng thứ bạn đã
viết nhiều lần: một class `Order` có getter, setter, và một service làm mọi việc.

| Câu hỏi | Mục |
|---------|-----|
| Model thiếu máu là gì, model dày là gì? | 1 |
| Chuyển từ cái này sang cái kia từng bước ra sao? | 2 |
| "Bảo, đừng hỏi" là gì? | 3 |
| Luật nào vào object, luật nào ở ngoài? | 4 |
| Lợi ích đó từ đâu ra? | 5 |

## 1. Anemic và Rich Domain Model
<!-- khái niệm: Anemic và Rich Domain Model -->

### Chuyện hỏng

Cửa hàng muốn thêm việc "đổi số lượng". Người viết mới mở `Order` ra, thấy đủ getter và setter, và viết đúng một dòng:

<!-- minh hoạ -->
```java
order.getLines().getFirst().setQuantity(5);
```

Code chạy. Tác giả viết một test tạm làm đúng chuyện đó trên `n-layer`: dựng một đơn 2 áo, tổng 400.000, đã `CONFIRMED`, rồi
chạy dòng của người viết mới.

<!-- minh hoạ -->
```java
        Order order = new Order("DH-1", "an@example.com", null, Instant.now());
        order.getLines().add(new OrderLine(order, "AO-THUN", "Áo thun", 200_000, 2));
        order.setTotal(400_000);
        order.setStatus(OrderStatus.CONFIRMED);
        // Dòng của người viết mới
        order.getLines().getFirst().setQuantity(5);
        // rồi in trạng thái, số lượng, tổng
```

```bash
./gradlew :n-layer:test --tests '*ProbeTest' -i | grep PROBE
```

```text
    PROBE status=CONFIRMED qty=5 total=400000
```

Một đơn đã xác nhận bị đổi từ 2 áo thành 5 áo, khách vẫn chỉ trả tiền 2 áo. Không exception, không cảnh báo, compiler im
lặng. (`ProbeTest` là file tạm của tác giả, không có trong repo.)

Vì sao? Vì không luật nào nằm trong `Order`. Đây là class đó:

<!-- trích: n-layer/src/main/java/com/example/shop/entity/Order.java -->
```java
    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
```

Luật nằm ở `OrderService`. Ai đi qua service thì được kiểm, ai không đi qua thì thôi:

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
        Order order = findOrder(orderNumber);
        requireEditable(order);
        Product product = findSellableProduct(request.sku());
        // ...
        if (newQuantity > MAX_QUANTITY_PER_LINE) {
```

Người viết mới không đọc method này thì không biết có `requireEditable`, không biết có giới hạn 10.000, không biết phải tính
lại tổng.

### Vì sao nó ra đời

Cuối năm 2003, Martin Fowler viết một bài ngắn về kiểu viết này và đặt cho nó cái tên **anemic domain model**, model thiếu
máu. Ông tả nó là những object trông giống model, mà bên trong hầu như chỉ có getter và setter, còn mọi xử lý nằm ở các
service.

Ông gọi đó là kiểu viết theo thủ tục đội lốt hướng đối tượng. Cái giá, theo ông, là bạn vẫn trả đủ chi phí của một model, ví
dụ công sức ánh xạ xuống database, mà không nhận được lợi ích nào của nó. Ông cũng nói domain model không phải lúc nào cũng
là công cụ tốt nhất.

Ngược với nó là **rich domain model** (model dày): dữ liệu và luật về dữ liệu đó ở chung một chỗ.

### Nó là gì

**Anemic domain model là class chỉ giữ dữ liệu, còn luật nằm ở nơi khác. Rich domain model là class vừa giữ dữ liệu, vừa tự canh
luật của dữ liệu đó.**

So hai cách làm việc ở một rạp phim. Cách một: vé để trên bàn, ai cũng sửa được giờ chiếu, và nhân viên phải *nhớ* kiểm. Cách
hai: cổng soát vé tự từ chối vé hết hạn. Người mới đi làm ngày đầu cũng không cho vào nhầm được.

```mermaid
flowchart LR
    accTitle: Thiếu máu: service đọc và ghi thẳng dữ liệu. Dày: service bảo, Order tự kiểm
    S1["<b>Service</b><br/>biết mọi luật"] -->|"đọc, ghi"| O1["<b>Order</b><br/>chỉ dữ liệu"]
    S2["<b>Service</b><br/>điều phối"] -->|"bảo làm"| O2["<b>Order</b><br/>dữ liệu + luật"]
    classDef a fill:#f9c6d3,stroke:#b5476a
    classDef r fill:#d9efdc,stroke:#2f7d4f
    class O1 a
    class O2 r
```

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| **DTO** (chương 8) | DTO *nên* chỉ có dữ liệu: việc của nó là chở dữ liệu qua ranh giới. "Thiếu máu" là tiếng chê cho *model nghiệp vụ* |
| **Đóng gói** (chương 4) | Đóng gói là công cụ cho một object. Model dày là chọn *luật nghiệp vụ nào* vào trong |
| **DDD** (chương 9) | Model dày là một kỹ thuật. DDD dùng nó, nhưng bạn dùng được nó mà không cần DDD |
| **Transaction Script** (chương 3) | Cách viết luật thành từng kịch bản theo thao tác. Model thiếu máu thường đi cùng nó |

### Trước và sau

**Trước:** `n-layer` để luật trong service, như đoạn trên. **Sau** khi chuyển theo mục 2, luật nằm ngay trên đường thêm dòng
của `Order`:

<!-- minh hoạ -->
```java
    public void addLine(String sku, String productName, long unitPrice, int quantity) {
        ensureEditable();
        // ... kiểm giới hạn 10.000, thêm hoặc cộng dồn dòng
        recalculateTotal();
    }
```

Ngoài package `entity`, muốn thêm dòng vào một đơn thì phải gọi method này, nên không bỏ qua được `ensureEditable`. Repo có
sẵn một bản đã làm xong để so: `clean/with-ddd`, file
[`Order.java`](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java). Bản đó còn có
`restore`, một cửa `public` nhận trạng thái và danh sách dòng tuỳ ý, dành riêng cho code đọc database. Chỉ có comment nhắc
đừng dùng nó vào việc khác.

### Thử phá

Sau khi chuyển `n-layer` qua năm bước ở mục 2, tác giả chạy lại đúng test tạm ban đầu:

```text
ProbeTest.java:14: error: constructor Order in class Order cannot be applied to given types;
  reason: Order(String,String,ShippingAddress,Instant) has private access in Order
ProbeTest.java:15: error: constructor OrderLine in class OrderLine cannot be applied to given types;
  reason: OrderLine(Order,String,String,long,int) is not public in OrderLine; cannot be accessed from outside package
ProbeTest.java:16: error: cannot find symbol
  symbol:   method setTotal(int)
ProbeTest.java:17: error: cannot find symbol
  symbol:   method setStatus(OrderStatus)
ProbeTest.java:19: error: cannot find symbol
  symbol:   method setQuantity(int)
```

Cả năm dòng dựng và sửa đơn không compile được nữa. Đường vòng qua `getLines().clear()` thì compile được, nhưng khi chạy ném
`UnsupportedOperationException`.

Cũng phải nói thật phần **không** chặn được:

- `order.confirm("bua")` vẫn gọi được mà chưa thu đồng nào. `Order` không biết gì về cổng thanh toán, nên không kiểm được
  chuyện đó.
- Cũng vậy, service gọi `order.ship()` mà quên trừ kho, hay `order.cancel()` một đơn đã thu tiền mà quên trả hàng và hoàn
  tiền, thì `Order` không biết.
- Code cùng package `entity` vẫn gọi được constructor và `changeQuantity`.
- Hibernate đọc đơn từ database bằng đường riêng, không qua bất kỳ luật nào.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Code ẩu không compile được | Thử phá: 5 trên 5 dòng bị chặn |
| Luật đổi trạng thái và sửa dòng (R2, R3, R4, R7, R8) ở một chỗ | `OrderService` từ 7 lời `getStatus()` và 5 lời `setStatus()` xuống 0 |
| Kiểm luật của đơn chỉ cần `new`, không cần database | Test cho `changeQuantity` ở bài tập 4 |
| Service ngắn hơn | `OrderService` từ 330 xuống 239 dòng |

| Mất | Bằng chứng |
|-----|------------|
| Tổng số dòng không giảm | `Order` từ 113 lên 233 dòng; hai file cộng lại từ 443 lên 472 |
| Class lưu trữ giờ biết luật | `Order` là JPA entity, giờ import thêm `BusinessException` và `ErrorCode` |
| Hiểu một thao tác phải mở hai file | Đọc `addLine` ở service rồi mở tiếp `Order.addLine` |
| Một số luật được kiểm ở hai nơi, dễ tưởng thừa | `ensureCanBeConfirmed` được gọi trong service và trong `confirm` (xem bước 2) |

### Khi nào dùng, khi nào thừa

**Dùng khi** có luật phải đúng *bất kể ai gọi*, và nhiều thao tác cùng chạm vào một loại dữ liệu.

**Thừa khi** màn hình chỉ nhập và xem, hầu như không có luật; Transaction Script (chương 3) lúc đó vừa đủ. Ở giữa là loại
có vài luật nhỏ, như sản phẩm: `Product` trong `clean/with-ddd` chỉ là một record với hai ba method, không cần gì hơn.

## 2. Năm bước chuyển, mỗi bước vẫn chạy được

Đừng viết lại từ đầu. Đi từng bước nhỏ, sau mỗi bước chạy `./gradlew :n-layer:test`. Tác giả làm đúng như vậy trên một bản sao của
`n-layer`. Cả 78 test xanh ở mọi bước:

| Bước | Làm gì | `getStatus()` trong service | `setStatus()` trong service | Test |
|------|--------|---------------|---------------|------|
| 0 | Code gốc | 7 | 5 | 78 pass |
| 1 | Dời câu `if` vào `Order` | 1 | 5 | 78 pass |
| 2 | Đặt tên theo lời người bán | 0 | 0 | 78 pass |
| 3 | Bỏ setter | 0 | 0 | 78 pass |
| 4 | Khoá constructor | 0 | 0 | 78 pass |
| 5 | Trả danh sách không sửa được | 0 | 0 | 78 pass |

Cách đếm hai cột giữa:

```bash
grep -c 'getStatus()' n-layer/src/main/java/com/example/shop/service/OrderService.java
grep -c 'setStatus(' n-layer/src/main/java/com/example/shop/service/OrderService.java
```

```text
7
5
```

Bản repo giữ nguyên `n-layer` như cũ, để bạn tự làm. Code ở các bước dưới đây là code tác giả viết trên bản sao.

### Bước 1. Dời câu `if` vào `Order`

Chưa đổi gì ở service ngoài chỗ gọi. Câu hỏi về dữ liệu nào thì đưa vào nơi giữ dữ liệu đó. `Order` phải import thêm
`BusinessException` và `ErrorCode`:

<!-- minh hoạ -->
```java
    public void ensureEditable() {
        if (status != OrderStatus.DRAFT) {
            throw new BusinessException(
                    ErrorCode.ORDER_NOT_EDITABLE,
                    "Đơn " + orderNumber + " không còn là đơn nháp nên không sửa được.");
        }
    }
```

<!-- minh hoạ -->
```java
        Order order = findOrder(orderNumber);
        order.ensureEditable();
```

Tương tự: `ensureCanBeConfirmed()`, `ensureCanBeShipped()`, `ensureCanBeDelivered()`, `ensureCanBeCancelled()`. Method tạo lỗi
`invalidState` dời theo, vì giờ chỉ `Order` cần nó. Trong `cancel` còn sót một câu `if (order.getStatus() == CONFIRMED)` để
quyết định có hoàn tiền không; bước sau xử lý.

### Bước 2. Đặt tên theo lời người bán

Người bán không nói "đặt trạng thái thành `SHIPPED`". Họ nói "xuất giao". Đó cũng là tên method (chương 12). Bước này lớn
nhất, nên làm hai lượt và chạy test giữa chừng.

Evans gọi cách đặt tên này là **Intention-Revealing Interface** (tên nói lên ý định): đọc tên là biết method làm gì,
không phải mở ra xem nó làm thế nào. `order.cancel()` nói ý định. `order.setStatus(CANCELLED)` chỉ nói thao tác trên dữ liệu.

**Lượt một, đổi trạng thái:**

<!-- minh hoạ -->
```java
    public void confirm(String newPaymentReference) {
        ensureCanBeConfirmed();
        status = OrderStatus.CONFIRMED;
        paymentReference = newPaymentReference;
    }

    /** Cổng thanh toán từ chối: chỉ xảy ra với đơn đang xác nhận được. */
    public void markPaymentFailed() {
        ensureCanBeConfirmed();
        status = OrderStatus.PAYMENT_FAILED;
    }

    public void ship() {
        ensureCanBeShipped();
        status = OrderStatus.SHIPPED;
    }

    /** Đã thu tiền và đang giữ hàng, nên huỷ thì phải trả cả hai. */
    public boolean isPaidAndNotShipped() {
        return status == OrderStatus.CONFIRMED;
    }

    // ... deliver() và cancel() cùng kiểu
```

Câu hỏi còn sót ở `cancel` giờ có tên. Hỏi *trước* khi huỷ, vì huỷ xong thì trạng thái đã đổi:

<!-- minh hoạ -->
```java
        boolean refundNeeded = order.isPaidAndNotShipped();
        order.cancel();
        if (refundNeeded) {
            inventoryService.release(quantityBySku(order));
            paymentClient.refund(order.getPaymentReference(), order.getTotal());
        }
```

**Lượt hai, thêm và xoá dòng.** Toàn bộ phần kiểm giới hạn và tính tổng của service dời vào đây, cùng hằng
`MAX_QUANTITY_PER_LINE`:

<!-- minh hoạ -->
```java
    public void addLine(String sku, String productName, long unitPrice, int quantity) {
        ensureEditable();
        Optional<OrderLine> existingLine = findLine(sku);
        // Cộng bằng long để số lượng quá lớn không bị tràn thành số âm.
        long newQuantity = (long) existingLine.map(OrderLine::getQuantity).orElse(0) + quantity;
        if (newQuantity > MAX_QUANTITY_PER_LINE) {
            throw new BusinessException(
                    ErrorCode.QUANTITY_LIMIT_EXCEEDED,
                    "Mỗi sản phẩm trong đơn tối đa " + MAX_QUANTITY_PER_LINE + " cái.");
        }
        if (existingLine.isPresent()) {
            // Chỉ đổi số lượng. Đơn giá vẫn là giá của lần thêm đầu tiên.
            existingLine.get().setQuantity((int) newQuantity);
        } else {
            lines.add(new OrderLine(this, sku, productName, unitPrice, quantity));
        }
        recalculateTotal();
    }

    public void removeLine(String sku) {
        ensureEditable();
        OrderLine line =
                findLine(sku)
                        .orElseThrow(
                                () ->
                                        new BusinessException(
                                                ErrorCode.ORDER_LINE_NOT_FOUND,
                                                "Đơn " + orderNumber + " không có " + sku + "."));
        lines.remove(line);
        recalculateTotal();
    }

    private Optional<OrderLine> findLine(String sku) {
        return lines.stream().filter(line -> line.getSku().equals(sku)).findFirst();
    }

    private void recalculateTotal() {
        total = 0;
        for (OrderLine line : lines) {
            total += line.getUnitPrice() * line.getQuantity();
        }
    }
```

#### Bẫy: hai lời kiểm trong service phải ở lại

Giờ `addLine` và `confirm` đã tự kiểm, nên trông như hai lời gọi trong service là thừa:

<!-- minh hoạ -->
```java
        // trong OrderService.confirm
        order.ensureCanBeConfirmed();                       // đừng xoá
        inventoryService.reserve(quantityBySku(order));
        ChargeResult chargeResult =
                paymentClient.charge(idempotencyKey, order.getTotal(), paymentToken);
        // ... được duyệt thì mới tới order.confirm(paymentReference)
```

Lời kiểm trong `confirm` chạy **sau** khi đã thu tiền. Tác giả xoá thử lời trong service: **cả 78 test vẫn xanh**. Để biết
chuyện gì xảy ra, tác giả cho service in trạng thái đơn ngay trước mỗi lần gọi `charge`, rồi đếm:

| Trạng thái đơn lúc thu tiền | Có lời kiểm | Xoá lời kiểm |
|-----------------------------|-------------|--------------|
| `DRAFT` hoặc `PAYMENT_FAILED` | 110 lần | 112 lần |
| `CONFIRMED` | 0 lần | **4 lần** |

Bốn lần đó là thu tiền một đơn đã trả tiền rồi. Sau đó `confirm` ném lỗi, transaction huỷ mọi thứ trong database, test nhận
đúng mã lỗi nó chờ. Còn tiền thì đã đi: cổng thanh toán không biết rollback (chương 3). (Hai cột chênh nhau 2 lần ở hàng đầu
vì trong các test chạy đồng thời, bao nhiêu request tới được bước thu tiền tuỳ request nào nhanh hơn, mỗi lần chạy một khác.)

`ensureEditable` trước `findSellableProduct` cũng nên giữ: xoá nó thì test vẫn xanh, nhưng thêm một mã không tồn tại vào đơn
đã xác nhận sẽ trả `PRODUCT_NOT_FOUND` thay vì `ORDER_NOT_EDITABLE`.

Hai bài học. Thứ nhất, **kiểm trước, làm việc bên ngoài, rồi mới đổi trạng thái**: service hỏi `Order` trước, `Order` vẫn tự
kiểm lại khi đổi. Thứ hai, test xanh chỉ nói rằng những điều *có test* không đổi. Bài tập 2 viết test cho điều còn thiếu này.

Còn một chỗ đổi nhỏ nữa. Lúc xuất giao, `ship()` giờ chạy *trước* khi trừ kho. Bài học thứ nhất không bị phá, vì trừ kho nằm
trong cùng database, không phải "việc bên ngoài" như thu tiền: trừ lỗi thì transaction huỷ cả hai. Nhưng đó là nhờ
transaction: trong bộ nhớ, object đã đổi rồi.

### Bước 3. Bỏ setter

Xoá `setStatus`, `setTotal`, `setPaymentReference`. `OrderLine.setQuantity` đổi thành `changeQuantity` không có `public`. Compiler
là người kiểm: nếu còn chỗ nào dùng, nó kêu ngay.

### Bước 4. Khoá constructor

Đơn mới chỉ sinh ra qua một cửa có tên. Constructor của `OrderLine` thì bỏ chữ `public`, để ngoài package `entity` không tạo
được dòng đơn:

<!-- minh hoạ -->
```java
    public static Order createDraft(
            String orderNumber,
            String customerEmail,
            ShippingAddress shippingAddress,
            Instant createdAt) {
        return new Order(orderNumber, customerEmail, shippingAddress, createdAt);
    }

    private Order(
            String orderNumber,
            // ...
```

<!-- minh hoạ -->
```java
    OrderLine(Order order, String sku, String productName, long unitPrice, int quantity) {
```

Constructor rỗng `protected Order()` cho Hibernate vẫn giữ nguyên.

### Bước 5. Trả danh sách không sửa được

<!-- minh hoạ -->
```java
    public List<OrderLine> getLines() {
        return Collections.unmodifiableList(lines);
    }
```

Hibernate chọn đọc thẳng trường hay gọi getter theo chỗ đặt `@Id`. Ở đây `@Id` đặt trên trường, nên nó đọc thẳng trường
`lines`, và getter trả bản chỉ-đọc không làm hỏng việc lưu. 78 test xanh xác nhận điều đó.

**Vì sao đi từng bước?** Mỗi bước nhỏ và dừng ở đâu code cũng chạy. Làm một phát năm bước thì lúc test đỏ không biết tại
đâu.

## 3. Tell, Don't Ask
<!-- khái niệm: Tell, Don't Ask -->

### Chuyện hỏng

Sau bước 1, `cancel` vẫn hỏi dữ liệu rồi tự quyết:

<!-- minh hoạ -->
```java
        order.ensureCanBeCancelled();
        if (order.getStatus() == OrderStatus.CONFIRMED) {
            // hoàn hàng, hoàn tiền
        }
```

Câu "đơn này đã thu tiền chưa?" đang được service trả lời hộ `Order`. Mai kia cửa hàng thêm một trạng thái sau khi thu tiền (chẳng
hạn "đang đóng gói"), bạn phải đi tìm mọi chỗ đã viết `== CONFIRMED`.

### Vì sao nó ra đời

Nguyên tắc **Tell, Don't Ask** (bảo, đừng hỏi) thường được gắn với Andy Hunt và Dave Thomas, hai tác giả cuốn *The Pragmatic
Programmer*. Ý của nó: đừng lấy dữ liệu ra khỏi object rồi quyết thay, hãy để object tự làm.

### Nó là gì

**Bảo object làm một việc, thay vì hỏi dữ liệu của nó rồi tự quyết thay.**

Giống gọi thợ sửa ống nước. Bạn nói "sửa giúp cái vòi", không hỏi "ống loại gì, cờ lê số mấy" rồi tự chỉ từng bước.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| "Cấm mọi getter" | Màn hình vẫn phải *đọc* để hiển thị. Cái cần tránh là đọc *để quyết thay* |
| Tên nói ý định (chương 12) | Đó là chuyện *đặt tên* method. Đây là chuyện *ai quyết định* |

Chính Fowler cũng dè dặt: ông nói bản thân không dùng khẩu hiệu này, vì thấy nó đẩy người ta đi xoá sạch getter, trong khi
nhiều lúc object phối hợp tốt bằng cách cung cấp thông tin. Điều ông giữ là: đặt dữ liệu và hành vi ở gần nhau.

### Trước và sau

| Hỏi rồi tự quyết | Bảo làm |
|------------------|---------|
| `if (order.getStatus() != DRAFT) throw ...` | `order.ensureEditable()` |
| `order.setStatus(SHIPPED)` | `order.ship()` |
| `if (order.getStatus() == CONFIRMED) hoàn tiền` | `if (order.isPaidAndNotShipped()) hoàn tiền` |

Hàng cuối vẫn hỏi. Nhưng nó hỏi một câu *của nghiệp vụ*, và người trả lời là `Order`. Định nghĩa "đã thu tiền mà chưa giao"
giờ chỉ viết một lần.

### Thử phá

Không công cụ nào trong repo bắt được việc "hỏi rồi quyết thay". Sau bước 1, câu `if` trên trạng thái vẫn nằm trong `cancel`:
compile qua, 78 test xanh. Luật ArchUnit "không setter" của `clean/with-ddd` cũng không liên quan, vì ở đây service chỉ đọc.
Thứ duy nhất chặn được là người viết và người review tự hỏi: *câu `if` này đang quyết thay ai?*

### Được gì, mất gì

- **Được:** định nghĩa nghiệp vụ viết một chỗ. Thêm trạng thái mới thì sửa `Order`, không lục các service.
- **Mất:** `Order` có thêm method chỉ để trả lời câu hỏi. Đôi khi bạn muốn biết dữ liệu chỉ để hiển thị, và một getter là đủ.

### Khi nào dùng, khi nào thừa

**Dùng khi** câu trả lời dẫn tới một *quyết định nghiệp vụ*.

**Thừa khi** chỉ đọc để hiển thị hay ghi nhật ký. Đừng bọc mọi getter thành một method nói "ý định".

## 4. Luật nào vào object, luật nào ở ngoài?

Một câu hỏi đủ cho phần lớn trường hợp: **object có đủ dữ liệu để tự kiểm luật này không?**

| Luật | Cần gì để kiểm | Nằm ở đâu |
|------|----------------|-----------|
| R2 chỉ đơn nháp sửa được | Trạng thái của đơn | `Order` |
| R3 đổi trạng thái đúng mũi tên | Trạng thái của đơn | `Order` |
| R1 đơn phải có dòng mới xác nhận | Các dòng | `Order` |
| R4 mỗi dòng 1 tới 10.000 | Các dòng | `Order` |
| R7, R8 một dòng mỗi sản phẩm, tổng đúng | Các dòng | `Order` |
| R6 đơn giữ giá lúc thêm | Giá tại lúc đó | `Order` chép giá vào dòng |
| R5 không thêm hàng ngừng bán | Sản phẩm, không nằm trong đơn | Service đọc sản phẩm rồi kiểm |
| R9, R10 không giữ quá số tồn | Số tồn của mặt hàng | Object tồn kho (`Stock`, ở bản `with-ddd` là `StockItem`) và service kho |
| R11, R12, R14 tiền và lượt thử | Cổng thanh toán, lượt trước | Service; `Order` chỉ trả lời "đã thu tiền chưa" |

Luật nào cần thứ ở ngoài object thì ở ngoài. Ép `Order` gọi cổng thanh toán hay đọc bảng tồn kho sẽ biến nó thành một service đội
lốt, và bạn không còn test được nó chỉ bằng `new`.

Hai chương sau đặt tên cho hai thứ bạn vừa gặp: *những điều phải luôn đúng* (chương 18) và *một nhóm object đúng cùng nhau*
(chương 19).

## 5. Lợi ích đó từ đâu ra?

Toàn bộ năm bước ở mục 2 làm ngay trong **N-Layer**: không đổi package, không thêm interface. Ý duy nhất mượn của DDD là đặt
tên theo lời người bán. Vậy đừng gán công nhầm chỗ:

| Lợi ích | Đến từ |
|---------|--------|
| Code ẩu không compile được | Đóng gói (lập trình hướng đối tượng, chương 4) |
| Luật của đơn ở một chỗ | Model dày |
| Kiểm luật của đơn không cần database | Model dày |
| `confirm`, `ship` đọc được bằng lời người bán | Ngôn ngữ chung (ý của DDD, chương 12), dùng được cả khi không làm DDD |

Sáu bản Clean, Hexagonal, Onion trong repo cho thấy hai đầu: ba bản `with-ddd` có model dày; ba bản `without-ddd` cố ý giữ model thiếu máu,
dù đã đảo phụ thuộc đàng hoàng. Kiến trúc đẹp mà model vẫn thiếu máu là chuyện hoàn toàn có thể.

`Order` giờ đã tự giữ luật, nhưng bên trong nó vẫn còn `long` cho tiền, `int` cho số lượng, `String` cho email. Cộng nhầm
tiền với số lượng thì compiler không kêu. Chương 16 sửa chuyện đó.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Thêm method nghiệp vụ mà giữ setter | Đường cũ vẫn mở, luật bị đi vòng | Xoá setter; để compiler tìm chỗ còn dùng |
| Đổi `setStatus` thành `updateStatus` | Vẫn là setter, chỉ đổi tên | Đặt tên theo việc người bán làm |
| Nhét gọi cổng thanh toán, repository vào `Order` | Không test được nếu không có cổng và database | `Order` chỉ giữ luật trên dữ liệu của nó |
| Xoá hết getter | Màn hình không đọc được, phải bịa method | Giữ getter để đọc; bỏ việc đọc để quyết thay |
| `getLines()` trả list thật | `add`, `clear` từ bên ngoài đi vòng mọi luật | Trả bản không sửa được |
| Tổng lưu riêng, có đường sửa dòng không tính lại | Tổng lệch dần | Mọi đường sửa dòng đi qua `Order`, hoặc tính tổng khi cần |

## Bài tập

1. **Chuyển `Product`.** Trong `n-layer`, `Product` có ba setter, và luật "đã ngừng bán thì không sửa" nằm ở `ProductService`.
   Viết `changeDetails` và `discontinue` vào `Product`, bỏ ba setter, rồi chạy `./gradlew :n-layer:test`.
2. **Canh cổng thanh toán.** Trên bản đã qua năm bước, viết một test cho `OrderService` sao cho nó đỏ khi ai đó xoá lời
   `order.ensureCanBeConfirmed()` trong service. Gợi ý: thay repository và cổng thanh toán bằng mock của Mockito.
3. **Phân loại.** Một thư viện có bốn luật: mỗi người mượn tối đa 5 cuốn; sách đang có người đặt trước thì không gia hạn; mã
   ISBN không trùng; trả trễ thì phạt theo số ngày. Với mỗi luật: object nào giữ được, và vì sao?
4. **Đổi số lượng.** Trên `Order` đã qua năm bước, thêm `changeQuantity(String sku, int quantity)`. Viết test trước: một test
   đổi được và tổng tính lại, một test cho R2, một test cho R4. Dựng đơn bằng `Order.createDraft` rồi `addLine`, không cần
   Spring.

Làm xong bài 1, 2, 4 thì `git restore n-layer` và xoá file test bạn thêm, để repo về như cũ.

## Tự kiểm tra

1. Model thiếu máu là gì? Nói ra một hậu quả cụ thể.
2. Test xanh ở mọi bước có chứng minh hành vi không đổi không? Nêu một ví dụ trong chương.
3. Sau năm bước, còn đường nào đưa đơn hay kho vào trạng thái sai?
4. Luật "không giữ quá số tồn" không nằm trong `Order`. Vì sao?
5. "Luật ở một chỗ" có phải nhờ DDD không?

Đáp án: [phụ lục đáp án, chương 15](phu-luc-dap-an.md#chương-15).

## Đọc thêm

- Cùng chỗ này ở ba bản `with-ddd`: `Order` ([Clean](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java), [Hexagonal](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Order.java), [Onion](../onion/with-ddd/domain-model/src/main/java/com/example/shop/ordering/domain/Order.java)).
- Martin Fowler, [AnemicDomainModel](https://martinfowler.com/bliki/AnemicDomainModel.html), 2003.
- Martin Fowler, [TellDontAsk](https://martinfowler.com/bliki/TellDontAsk.html), 2013.
- Eric Evans, [DDD Reference](https://www.domainlanguage.com/ddd/reference/), 2015, mục Intention-Revealing Interfaces.
