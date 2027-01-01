# Chương 3: N-Layer và những chỗ nó bắt đầu đau

## Mục tiêu

Đọc xong chương này, bạn:
- kể lại được một cú bấm "Xác nhận" đi qua những class nào, và vì sao các bước phải theo thứ tự đó;
- chỉ ra được bốn chỗ N-Layer bắt đầu gây khó, bằng code thật chứ không bằng cảm giác;
- biết dấu hiệu nào cho thấy N-Layer là đủ, dấu hiệu nào thì không.

Chương 2 kể cửa hàng cần gì. Chương này mở code của bản [n-layer/](../n-layer/) ra xem nó làm được điều đó bằng cách nào.
Đây là cách viết bạn đang quen. Chương này không chê nó: bản này được viết tử tế, và với nhiều dự án thì như vậy là đủ.

Chương có 12 mục. Các chương về kiến trúc sau này cũng theo đúng 12 mục đó, để bạn lật qua lật lại mà so.

## 1. Vì sao nó ra đời

Hãy bắt đầu từ lúc chưa chia gì cả. An thêm một món vào đơn, và mọi việc nằm trong một method:

<!-- minh hoạ -->
```java
@PostMapping("/orders/{orderNumber}/lines")
public ResponseEntity<String> addLine(
        @PathVariable String orderNumber, @RequestBody AddLineRequest request) {
    String status = jdbc.queryForObject(
            "select status from orders where order_number = ?", String.class, orderNumber);
    if (!status.equals("DRAFT")) {
        return ResponseEntity.status(409).body("Đơn không còn sửa được");
    }
    jdbc.update("insert into order_lines ...", orderNumber, request.sku(), request.quantity());
    return ResponseEntity.ok("Đã thêm");
}
```

Ba thứ trộn vào nhau: HTTP, quy tắc của cửa hàng (R2, chỉ đơn nháp mới sửa được), và SQL. Tháng sau, người bán muốn nhập
đơn từ file Excel. Quy tắc R2 vẫn phải đúng, nhưng nó nằm trong một method chỉ gọi được qua HTTP. Thế là câu `if` được
chép sang chỗ thứ hai. Từ đó, đổi quy tắc là phải nhớ đổi cả hai chỗ.

Cách chữa là chia code thành các **lớp** (layer) chồng lên nhau, mỗi lớp lo một loại việc, lớp trên chỉ gọi lớp dưới. Không
có một ngày hay một người khai sinh ra ý này. Hai mốc đáng nhớ:

- **1996:** nhóm Buschmann ghi nó thành một mẫu có tên *Layers* trong sách *Pattern-Oriented Software Architecture*: xếp
  code thành lớp, lớp nào chỉ phục vụ lớp ngay trên nó.
- **2002:** Martin Fowler mô tả ba lớp cho phần mềm doanh nghiệp trong *Patterns of Enterprise Application Architecture*:
  giao diện, nghiệp vụ, dữ liệu. Với Spring, bạn viết chúng dưới tên controller, service, repository.

Theo [Fowler](https://martinfowler.com/bliki/PresentationDomainDataLayering.html), cái lợi lớn nhất là **thu hẹp phần phải
để ý**: đang sửa câu SQL thì không phải nghĩ tới HTTP.

Chữ "N" nghĩa là số lớp tuỳ bạn, hay gặp nhất là ba. Và đừng nhầm lớp với **tầng máy** (tier): lớp là cách chia code, tầng
máy là cách đặt code lên máy chủ. Ứng dụng của ta có ba lớp mà chỉ chạy trong một tiến trình.

## 2. Ý tưởng trong một hình

```mermaid
flowchart LR
    accTitle: Ba lớp. Mỗi lớp chỉ gọi lớp đứng ngay sau nó
    K(["An"]) --> C["<b>Giao diện</b><br/>nói chuyện với bên ngoài<br/><i>controller</i>"]
    C --> S["<b>Nghiệp vụ</b><br/>giữ quy tắc của cửa hàng<br/><i>service</i>"]
    S --> R["<b>Dữ liệu</b><br/>đọc và ghi<br/><i>repository</i>"]
    R --> D[("PostgreSQL")]
```

Giống một quán ăn. Người phục vụ ghi món và bưng món, không nấu. Bếp nấu, không ra tiếp khách. Thủ kho lấy thịt, lấy rau
theo lời bếp. Khách không vào thẳng kho, và người phục vụ cũng không: nếu ai cũng tự vào kho thì chẳng ai biết còn bao nhiêu
thịt.

## 3. Từ mới

| Từ | Nghĩa | Trong repo |
|----|-------|------------|
| **Entity** | Object ứng với một dòng trong bảng, Hibernate đọc lên và lưu xuống giúp | [Order](../n-layer/src/main/java/com/example/shop/entity/Order.java) |
| **DTO** | Object chỉ để chở dữ liệu vào và ra API. Nhiều nhất là kiểm tra định dạng, không có quy tắc nghiệp vụ | [OrderResponse](../n-layer/src/main/java/com/example/shop/dto/OrderResponse.java) |
| **Transaction** | Một nhóm thao tác với database, hoặc cùng được lưu, hoặc cùng bị bỏ | method có `@Transactional` |
| **Commit** | Transaction kết thúc êm đẹp: mọi thay đổi được lưu thật | |
| **Rollback** | Bỏ hết những gì transaction đã làm. Ném một `RuntimeException` ra khỏi method có `@Transactional` là gây ra nó. Mọi exception của repo này đều thuộc loại đó | |

Còn một từ nữa cần xem bằng code. Đây là method thêm món vào đơn, bản thật, ở
[OrderService.java](../n-layer/src/main/java/com/example/shop/service/OrderService.java):

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
@Transactional
public OrderResponse addLine(String orderNumber, AddLineRequest request) {
    Order order = findOrder(orderNumber);
    requireEditable(order);
    Product product = findSellableProduct(request.sku());

    Optional<OrderLine> existingLine = findLine(order, request.sku());
    // Cộng bằng long để số lượng quá lớn không bị tràn thành số âm.
    long newQuantity =
            (long) existingLine.map(OrderLine::getQuantity).orElse(0) + request.quantity();
    if (newQuantity > MAX_QUANTITY_PER_LINE) {
        throw new BusinessException(
                ErrorCode.QUANTITY_LIMIT_EXCEEDED,
                "Mỗi sản phẩm trong đơn tối đa " + MAX_QUANTITY_PER_LINE + " cái.");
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

Method này đọc như một kịch bản: lấy dữ liệu, kiểm tra, sửa, lưu. Sáu quy tắc của [chương 2](02-bai-toan.md#4-mười-bốn-quy-tắc)
nằm trong đó:

| Dòng code | Quy tắc |
|-----------|---------|
| `requireEditable(order)` | R2: chỉ đơn nháp mới sửa được |
| `findSellableProduct(...)` | R5: không thêm món đã ngừng bán |
| `newQuantity > MAX_QUANTITY_PER_LINE` | R4: mỗi dòng tối đa 10.000, tính cả khi cộng dồn |
| `setQuantity(...)` khi đã có dòng | R7: mỗi sản phẩm một dòng, giữ giá cũ |
| `product.getPrice()` chép vào dòng mới | R6: đơn giá là giá lúc thêm |
| `saveWithNewTotal(order)` | R8: tổng tiền bằng tổng các dòng |

Còn class `Order` thì chỉ chứa dữ liệu, với getter và setter. Trong sách của Fowler, cách viết này có tên là [**Transaction
Script**](https://martinfowler.com/eaaCatalog/transactionScript.html). Mỗi thao tác là một kịch bản chạy từ trên xuống.
Giống một công thức nấu ăn: nguyên liệu để trên bàn, mọi bước nằm trong công thức.

Hãy để ý là có **hai** lựa chọn khác nhau ở đây. N-Layer trả lời "class đặt ở đâu". Transaction Script trả lời "quy tắc viết
thế nào". Chúng hay đi cùng nhau, nhưng là hai chuyện riêng. Vẫn ba lớp này, mà để `Order` tự từ chối khi nó
không còn là đơn nháp, thì đó là N-Layer nhưng không phải Transaction Script. Cả cuốn sách sẽ đổi từng thứ một.

## 4. Cây thư mục

```text
n-layer/
├── build.gradle.kts                     khai báo thư viện
└── src/
    ├── main/java/com/example/shop/
    │   ├── ShopApplication.java         chỗ bật ứng dụng
    │   ├── controller/     4 file       nhận HTTP, trả JSON
    │   ├── service/        4 file       quy tắc nghiệp vụ, transaction
    │   ├── repository/     4 file       đọc và ghi database
    │   ├── entity/         7 file       dữ liệu, ánh xạ vào bảng
    │   ├── payment/        3 file       cổng thanh toán giả lập
    │   ├── dto/           14 file       dạng dữ liệu vào và ra API
    │   └── error/          2 file       mã lỗi của nghiệp vụ
    ├── main/resources/
    │   └── db/migration/V1__init.sql    các bảng và ràng buộc
    └── test/                            78 test: 67 contract test và 11 test khác
```

```mermaid
flowchart LR
    accTitle: Năm package của n-layer. Mũi tên nghĩa là "dùng"
    C["<b>controller</b>"] --> S["<b>service</b>"]
    S --> R["<b>repository</b>"]
    R --> E["<b>entity</b>"]
    S --> E
    S --> P["<b>payment</b>"]
```

Hình chỉ vẽ những mũi tên chính. Hai package `dto` và `error` gần như chỗ nào cũng dùng. Lớp controller cũng có nhắc tới hai cái
tên ở xa: `OrderStatus` để lọc đơn, và `PaymentUnavailableException` để đổi ra số 502. Còn đây là những mũi tên bị cấm:

| Package | Không được dùng | Ai canh |
|---------|-----------------|---------|
| `controller` | `repository` | Một test: [LayerRulesTest](../n-layer/src/test/java/com/example/shop/LayerRulesTest.java) |
| `service` | `controller`, các class về HTTP | Cũng test đó |
| `repository`, `entity` | `service`, `controller` | Không ai, chỉ là thói quen |

Vì sao phải nhờ tới test? **Module** là một project con của Gradle, có `build.gradle.kts` riêng và được biên dịch riêng. Code
trong một module chỉ thấy những module mà nó khai báo. `n-layer` chỉ có **một** module, nên cả bảy package (năm cái trong hình, thêm `dto` và `error`) nhìn thấy nhau hết:
controller gọi thẳng repository vẫn biên dịch được. Nếu chúng nằm ở hai module, và module của controller không khai báo module
của repository, thì dòng `import` đó đã là lỗi biên dịch. Từ phần V, sách dùng đúng cách này.

`LayerRulesTest` viết bằng **ArchUnit**, thư viện cho phép viết test về việc class nào được dùng class nào.

**Bắt buộc hay tuỳ chọn.** N-Layer không có một tác giả đặt luật, nên đây là thói quen phổ biến. Ba lớp controller, service,
repository và chiều đi xuống gần như dự án nào cũng có. Còn `dto`, `error`, `payment` thành package riêng là cách bày của repo.

## 5. Có những loại class nào

| Loại | Vai trò | Đặt tên | Ai gọi nó |
|------|---------|---------|-----------|
| Controller | Đổi HTTP thành lời gọi method, đổi kết quả thành JSON | `OrderController` | Spring |
| Service | Giữ quy tắc, mở và đóng transaction | `OrderService` | Controller, service khác |
| Repository | Câu truy vấn, câu khoá | `OrderJpaRepository` | Service |
| Entity | Dữ liệu, có getter và setter | `Order`, `Stock` | Service, Hibernate |
| DTO | Dữ liệu vào và ra API | `...Request`, `...Response` | Controller, service |
| Kết quả | Liệt kê các kết cục của một việc | `ConfirmOrderResult`, `ChargeResult` | Service và cổng thanh toán trả về |
| Cổng thanh toán | Giả làm hệ thống bên ngoài | `FakePaymentClient` | `OrderService` |
| Nơi đổi lỗi | Đổi mọi exception sang HTTP, ở một chỗ duy nhất | `GlobalExceptionHandler` | Spring |

## 6. Thư viện

Chỉ có một module nên mọi thư viện khai báo ở một file, [build.gradle.kts](../n-layer/build.gradle.kts):

| Thư viện | Để làm gì |
|----------|-----------|
| `spring-boot-starter-webmvc`, `-validation` | Nhận HTTP, kiểm tra dữ liệu gửi lên |
| `spring-boot-starter-data-jpa`, `postgresql` | Đọc ghi database qua Hibernate |
| `spring-boot-starter-flyway` | Tạo bảng bằng file SQL có đánh số |
| `testcontainers-postgresql` | Khi test: bật một PostgreSQL thật trong Docker |
| `archunit-junit6` | Khi test: canh việc class nào dùng class nào |

Hệ quả: package nào cũng thấy mọi thư viện. Service muốn dùng thẳng class của Spring Data hay của Hibernate thì cứ việc
`import`. Mục 11 cho thấy điều đó dẫn tới đâu.

## 7. Đi theo một request: xác nhận đơn

Xác nhận đơn là việc khó nhất của cửa hàng: vừa giữ hàng, vừa thu tiền, vừa đổi trạng thái. Vì vậy sách chọn nó làm đường đi
mẫu. Nó có bảy bước, và bước nào cũng có thể không suôn sẻ:

| Bước | Để làm gì | Không suôn sẻ thì |
|------|-----------|-------------------|
| 1. Khoá đơn | Ai khác muốn xác nhận, giao hay huỷ đơn này thì phải chờ | Không có đơn: 404 |
| 2. Tra key | Biết yêu cầu này đã xử lý chưa | Rồi: trả lại kết quả cũ và dừng. Key của đơn khác: 409 |
| 3. Kiểm tra đơn | Đơn có món nào không (R1), trạng thái có cho phép không (R3) | 409 |
| 4. Giữ hàng | Hứa hàng cho An (R9, R10) | Thiếu dù chỉ một món: 409 |
| 5. Thu tiền | Gọi cổng thanh toán, gửi kèm key | Cổng hỏng: 502 |
| 6. Đổi trạng thái | Đơn thành `CONFIRMED` | Thẻ bị từ chối: thôi giữ hàng, đơn thành `PAYMENT_FAILED` (R11), vẫn làm bước 7, trả về 402 |
| 7. Lưu đơn và key | Lần sau tra được | Một đơn khác vừa lưu cùng key đó: 409 |

Hình dưới đây vẽ lúc suôn sẻ, và cho thấy **ai** làm bước nào. Mọi kiến trúc sau này đều vẽ lại đúng hình này, cùng bảy bước,
cùng tên bước. Chỉ những cái tên trên đầu hình, và chỗ của hai ô vàng, là khác.

```mermaid
sequenceDiagram
    accTitle: Xác nhận đơn, khi thu được tiền. Khung xám là một transaction, ô vàng là việc service tự làm
    actor A as An
    participant C as Order<br/>Controller
    participant S as Order<br/>Service
    participant I as Inventory<br/>Service
    participant P as Cổng<br/>thanh toán
    participant D as Database
    A->>C: Xác nhận
    C->>S: confirm(...)
    rect rgb(238, 241, 245)
    S->>D: 1. Khoá đơn
    S->>D: 2. Tra key
    Note over S: 3. Kiểm tra đơn
    S->>I: 4. Giữ hàng
    S->>P: 5. Thu tiền
    Note over S: 6. Đổi trạng thái
    S->>D: 7. Lưu đơn và key
    end
    S-->>C: Confirmed
    C-->>A: HTTP 200
```

## 8. Đọc code từng bước

### Cửa vào: controller

Ở [OrderController.java](../n-layer/src/main/java/com/example/shop/controller/OrderController.java):

<!-- trích: n-layer/src/main/java/com/example/shop/controller/OrderController.java -->
```java
@PostMapping("/{orderNumber}/confirm")
public OrderResponse confirm(
        @PathVariable String orderNumber,
        @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String idempotencyKey,
        @Valid @RequestBody ConfirmOrderRequest request) {
    return switch (orderService.confirm(orderNumber, idempotencyKey, request.paymentToken())) {
        case Confirmed(OrderResponse order) -> order;
        // Tới đây transaction đã commit, nên ném exception không làm mất PAYMENT_FAILED.
        case PaymentDeclined(String number, String reason) ->
                throw new BusinessException(
                        ErrorCode.PAYMENT_DECLINED,
                        "Đơn " + number + " chưa thanh toán được: " + reason);
    };
}
```

Controller không quyết định gì về đơn hàng. Nó làm ba việc: lấy dữ liệu ra khỏi HTTP, gọi service, đổi câu trả lời trở lại
HTTP. Dòng `case Confirmed(OrderResponse order)` vừa kiểm tra kết quả thuộc loại `Confirmed`, vừa lấy luôn `order` bên trong
ra (Java gọi là record pattern). Mọi `BusinessException` được đổi thành số HTTP ở một nơi duy nhất,
[GlobalExceptionHandler](../n-layer/src/main/java/com/example/shop/controller/GlobalExceptionHandler.java). Nhờ vậy service
chỉ nói "đơn không còn sửa được", không phải biết tới số 409.

### Bước 1: khoá đơn

An mở cùng một đơn trên điện thoại và trên máy tính, rồi bấm xác nhận ở cả hai nơi. Hai request mang hai key khác nhau.
Chúng cùng đọc thấy đơn `DRAFT`, cùng thấy hợp lệ, và cùng đi thu tiền. Với cổng thanh toán, hai key là hai yêu cầu. An mất
tiền hai lần.

Cách chặn là **khoá bi quan** (pessimistic lock): khoá trước rồi mới làm, ai đến sau phải chờ. Giống phòng thử đồ: vào trong,
chốt cửa, xong mới mở cho người sau. "Phải chờ" ở đây là người cũng xin khoá, hoặc muốn ghi vào đơn đó.
Ai chỉ đọc mà không xin khoá thì vẫn đọc được. Ở
[OrderJpaRepository.java](../n-layer/src/main/java/com/example/shop/repository/OrderJpaRepository.java):

<!-- trích: n-layer/src/main/java/com/example/shop/repository/OrderJpaRepository.java -->
```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select o from Order o where o.orderNumber = :orderNumber")
Optional<Order> findForUpdate(String orderNumber);
```

Bạn sẽ không tìm thấy dòng nào "mở khoá": database tự mở khi transaction kết thúc, dù là commit hay rollback.

Câu truy vấn này **cố ý** không đọc kèm các dòng của đơn. Tác giả đã thử trực tiếp trên PostgreSQL: gộp khoá đơn và đọc các
dòng (các món) vào một câu, trong lúc một request khác đang thêm món. Chờ khoá xong, câu gộp trả về đơn đã cập nhật, nhưng các
dòng thì vẫn là dòng **cũ**. Lý do: chờ xong, PostgreSQL chỉ lấy bản mới của những bản ghi nó vừa phải chờ; bản ghi được
thêm trong lúc đó thì câu lệnh đã bắt đầu từ trước nên không thấy. Giữ hàng theo dòng cũ thì số hàng giữ sẽ lệch với đơn. Vì
thế phải có khoá rồi mới đọc các dòng, bằng một câu riêng. Bạn sẽ không thấy câu riêng đó trong `confirm`: Hibernate không đọc
các dòng ngay, mà đợi tới lần đầu `order.getLines()` được dùng, ở bước 3, mới tự gửi câu lệnh. Cách đó gọi là **đọc muộn**
(lazy loading).

### Bước 2: key này đã xử lý chưa

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
// 2. Yêu cầu này đã xử lý rồi thì trả lại kết quả cũ.
Optional<PaymentAttempt> earlierAttempt = paymentAttempts.findById(idempotencyKey);
if (earlierAttempt.isPresent()) {
    return earlierResult(order, earlierAttempt.get());
}
```

Bạn đã gặp **Idempotency-Key** ở [chương 2](02-bai-toan.md#tình-huống-3-bấm-xác-nhận-hai-lần): An gửi lại cùng key thì không
bị thu tiền lần nữa (R12). Đây là chỗ làm ra điều đó. Bước 7 lưu key cùng kết quả vào bảng `payment_attempts`, bước 2 tra
bảng ấy. Giống số phiếu ở quầy: đưa lại đúng phiếu cũ thì nhận lại đúng món cũ.

Chỗ đứng của bước này cũng có lý do:

- **Sau bước 1.** Tra key khi chưa khoá thì hai request cùng key, tới cùng lúc, đều thấy "chưa có".
- **Trước bước 3.** An gửi lại thì đơn đã là `CONFIRMED`. Kiểm tra trạng thái trước thì An nhận lỗi 409, thay vì nhận lại kết
  quả cũ.

### Bước 3: đơn có xác nhận được không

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
```

Hai quy tắc R3 và R1. Hãy để ý ai đang hỏi ai: service hỏi đơn "bạn đang ở trạng thái nào", rồi **tự** quyết định. Đơn chỉ
trả lời, không có ý kiến gì. Ta sẽ gặp lại chuyện này ở mục 11.

### Bước 4: giữ hàng, trước khi thu tiền

Ở [InventoryService.java](../n-layer/src/main/java/com/example/shop/service/InventoryService.java):

<!-- trích: n-layer/src/main/java/com/example/shop/service/InventoryService.java -->
```java
@Transactional
public void reserve(Map<String, Long> quantityBySku) {
    List<Stock> lockedStocks = lockStocks(quantityBySku);
    for (Stock stock : lockedStocks) {
        long available = stock.getOnHand() - stock.getReserved();
        long needed = quantityBySku.get(stock.getSku());
        if (needed > available) {
            throw new BusinessException(
                    ErrorCode.INSUFFICIENT_STOCK,
                    "Sản phẩm %s cần %d nhưng chỉ còn %d."
                            .formatted(stock.getSku(), needed, available));
        }
    }
    for (Stock stock : lockedStocks) {
        stock.setReserved(stock.getReserved() + quantityBySku.get(stock.getSku()));
    }
}
```

Vòng thứ nhất kiểm tra hết mọi món, vòng thứ hai mới đổi số đang giữ. Nhờ vậy hoặc giữ đủ cả đơn, hoặc không giữ gì (R9, R10).
Method này có `@Transactional` riêng, nhưng khi được `confirm` gọi thì nó dùng chung transaction đang mở, không mở cái mới. Và nó
không có lệnh lưu nào; thử phá 2 ở mục 9 giải thích vì sao vẫn được lưu.

**Vì sao giữ hàng trước, thu tiền sau?** Rollback chỉ trả lại được những gì nằm trong database của ta. Tiền đã thu nằm ở hệ
thống của cổng thanh toán, rollback không với tới. Vì vậy việc nào bỏ được thì làm trước, việc nào không rút lại được thì làm
sau cùng. Thiếu hàng thì dừng ngay, An chưa mất đồng nào. Làm ngược lại thì phải đi hoàn tiền, mà việc hoàn tiền cũng có thể
lỗi.

**Khoá đơn rồi, sao còn khoá tồn?** Vì tình huống 4 của chương 2: An và Bình giành cái quần cuối cùng. Đó là **hai đơn khác
nhau**, nên khoá đơn không chặn được họ. `lockStocks` khoá các bản ghi tồn kho. An tới trước thì giữ được, Bình phải chờ; tới lượt
Bình thì khả dụng đã là 0, và Bình nhận lỗi `INSUFFICIENT_STOCK`.

**Vì sao khoá theo thứ tự SKU?** Giờ giả sử đơn của An có áo và quần, đơn của Bình cũng vậy. Nếu đơn của An khoá áo rồi chờ quần,
còn đơn của Bình khoá quần rồi chờ áo, hai bên chờ nhau mãi. Tình huống đó gọi là **deadlock** (khoá chết). Mọi đơn cùng khoá
theo một thứ tự thì nó không xảy ra. Câu truy vấn trong
[StockJpaRepository](../n-layer/src/main/java/com/example/shop/repository/StockJpaRepository.java) có `order by s.sku` vì lý do
này.

### Bước 5, 6, 7: thu tiền rồi ghi lại

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
// 5. Thu tiền. Cổng thanh toán hỏng thì exception làm rollback mọi thứ ở trên.
ChargeResult chargeResult =
        paymentClient.charge(idempotencyKey, order.getTotal(), paymentToken);

// 6 và 7. Ghi lại kết quả.
return switch (chargeResult) {
    case ChargeResult.Approved(String paymentReference) -> {
        order.setStatus(OrderStatus.CONFIRMED);
        order.setPaymentReference(paymentReference);
        paymentAttempts.save(
                PaymentAttempt.approved(idempotencyKey, orderNumber, paymentReference));
        yield new ConfirmOrderResult.Confirmed(save(order));
    }
    case ChargeResult.Declined(String reason) -> {
        inventoryService.release(quantityBySku(order));
        order.setStatus(OrderStatus.PAYMENT_FAILED);
        paymentAttempts.save(PaymentAttempt.declined(idempotencyKey, orderNumber, reason));
        save(order);
        yield new ConfirmOrderResult.PaymentDeclined(orderNumber, reason);
    }
};
```

Chương 2 đã cho thấy thẻ bị từ chối khác với cổng thanh toán hỏng. Trong code, chúng khác nhau như sau:

| | Thẻ bị từ chối | Cổng thanh toán hỏng |
|---|----------------|----------------------|
| Là gì | Một câu trả lời: không | Không có câu trả lời |
| Cần lưu gì | Đơn thành `PAYMENT_FAILED` | Không lưu gì |
| Trong code | **Trả về** `PaymentDeclined` | **Ném** `PaymentUnavailableException` |
| HTTP | 402 | 502 |

Ném exception thì rollback. Với cổng hỏng, đó đúng là điều ta muốn. Với thẻ bị từ chối thì không: rollback sẽ xoá luôn trạng
thái `PAYMENT_FAILED` vừa ghi. Vì vậy bị từ chối phải là một **kết quả trả về**, ở
[ConfirmOrderResult.java](../n-layer/src/main/java/com/example/shop/service/ConfirmOrderResult.java):

<!-- trích: n-layer/src/main/java/com/example/shop/service/ConfirmOrderResult.java -->
```java
public sealed interface ConfirmOrderResult {

    record Confirmed(OrderResponse order) implements ConfirmOrderResult {}

    record PaymentDeclined(String orderNumber, String reason) implements ConfirmOrderResult {}
}
```

`sealed` nghĩa là chỉ có đúng hai khả năng này. Nhìn lại controller ở đầu mục: câu `switch` phải kể đủ cả hai. Quên một cái
thì không biên dịch được.

Hai chỗ có vẻ ngược với điều vừa nói, nhưng không ngược:

- Controller lại **ném** exception cho trường hợp bị từ chối. Lúc đó transaction đã commit xong, `PAYMENT_FAILED` đã nằm trong
  database, nên ném không làm mất gì.
- "Thiếu hàng" hay "đơn trống" cũng là chuyện nghiệp vụ, mà service ném luôn. Ở đó không có gì mới cần lưu, nên rollback là vừa ý.

Vậy câu hỏi để chọn là: **ta có một câu trả lời cần ghi lại không?** Có thì trả về. Không thì cứ ném. Cổng hỏng không phải là
"chắc chắn không có gì xảy ra": tiền có thể đã bị thu. Nhưng ta không biết, nên không có gì đúng để ghi. Kẽ hở đó được nói ngay
dưới đây.

**Đã tra key ở bước 2, sao bước 7 còn có thể trùng?** Khoá đơn không chặn được hai *đơn khác nhau* gửi cùng một key đúng lúc. Cả
hai đều thấy "chưa có", cùng giữ hàng và cùng gọi cổng thanh toán. Cổng nhận ra key đã gặp nên không thu lần nữa: người đến sau nhận
lại giao dịch của đơn kia (đó là cổng giả của repo). Tới bước 7, khoá chính của bảng `payment_attempts` chặn người lưu sau. Cả
transaction của người đó rollback, nên hàng vừa giữ được trả lại, đơn vẫn như cũ, và họ nhận 409 với mã
`CONCURRENT_MODIFICATION`.

**Vì sao bước 5 còn gửi key cho cổng thanh toán?** Vì bảng `payment_attempts` của ta vẫn có một kẽ hở: ứng dụng chết ngay
sau khi thu tiền, trước khi kịp lưu; hoặc cổng thu xong rồi mới hỏng, như tình huống 2 của chương 2. Khi đó bảng chưa có gì.
An gửi lại thì sẽ đi tới bước thu tiền lần nữa. Cổng thanh toán nhớ key ở phía họ, nên trả lại giao dịch cũ thay vì thu
thêm.

Kẽ hở vẫn chưa kín hẳn. Nếu An **không** gửi lại, hoặc huỷ luôn đơn, thì tiền đã thu mà đơn không biết. Các cửa hàng thật có
thêm một việc định kỳ gọi là **đối soát**: so danh sách giao dịch của cổng thanh toán với các đơn của mình, thấy lệch thì xử
lý. Repo này không làm việc đó, và nói rõ trong [ADR 006](adr/006-khoa-va-idempotency.md).

### Dữ liệu đổi hình ở đâu

| Chặng | Dữ liệu mang hình gì | Ai đổi |
|-------|----------------------|--------|
| Vào | JSON thành `ConfirmOrderRequest` | Spring |
| Trong service | Dòng trong bảng thành `Order`, `Stock` | Hibernate |
| Ra khỏi service | `Order` thành `OrderResponse` | `OrderResponse.from(order)` |
| Trả về | `OrderResponse` thành JSON | Spring |

Ta chỉ phải tự viết **một** lần đổi, ở dòng thứ ba. Hãy nhớ con số này: các kiến trúc sau phải đổi nhiều lần hơn.

### Ngoài đường đi này: khi hai người cùng sửa đơn nháp

Thêm bớt món trong đơn nháp thì **không** khoá. Hai người hiếm khi sửa cùng một đơn đúng lúc, và nếu có thì chỉ cần báo người
sau làm lại. Cách này gọi là **khoá lạc quan** (optimistic lock): cứ làm, lúc lưu mới kiểm tra.

`Order` có một cột `version`, tăng lên mỗi lần lưu. Hibernate lưu kèm điều kiện "`version` vẫn là số tôi đã đọc". Không khớp
nghĩa là có người vừa sửa trước, và người sau nhận lỗi 409 `CONCURRENT_MODIFICATION`.

Không xin khoá trước không có nghĩa là không bao giờ chờ. PostgreSQL tự khoá bản ghi nào đang được **ghi**, tới hết transaction. An
thêm một món đúng lúc đơn đang được xác nhận: request thêm món vẫn đọc được đơn, nhưng tới lúc ghi thì phải chờ, rồi bị `version`
từ chối. Ngược lại cũng vậy: đang ghi dở món mới thì request xác nhận phải chờ ở bước 1.

Vậy sao không dùng khoá lạc quan cho cả xác nhận đơn? Vì nó chỉ phát hiện *lúc lưu*, ở bước 7. Với hai key khác nhau, tới lúc đó
bước 5 đã thu tiền hai lần rồi.

## 9. Thử phá

Bản này có hai hàng rào. [NLayerApiTest](../n-layer/src/test/java/com/example/shop/NLayerApiTest.java) bật ứng dụng thật với
PostgreSQL thật rồi chạy 67 contract test. `LayerRulesTest` canh mũi tên giữa các package. Ta thử xem chúng chặn được gì.

### Thử 1: controller gọi thẳng repository

"Xem sản phẩm thì có quy tắc gì đâu, đi qua service làm chi." Trong `ProductController`, thêm `ProductJpaRepository` vào
constructor, rồi sửa method xem một sản phẩm:

<!-- minh hoạ -->
```java
@GetMapping("/{sku}")
public ProductResponse get(@PathVariable String sku) {
    return ProductResponse.from(products.findById(sku).orElseThrow());
}
```

Code biên dịch bình thường. Nhưng test thì không chịu. Kết quả dưới đây đã rút gọn và xuống dòng cho vừa trang:

```bash
./gradlew :n-layer:test --tests '*LayerRulesTest*'
```

```text
LayerRulesTest > controllers_do_not_use_repositories FAILED
    java.lang.AssertionError: Architecture Violation [Priority: MEDIUM] - Rule 'no classes
    that reside in a package '..controller..' should depend on classes that reside in a
    package '..repository..', because gọi tắt xuống repository là bỏ qua mọi quy tắc nằm
    trong service' was violated (3 times):
...
2 tests completed, 1 failed
```

Chạy cả bộ test thì thấy thêm một chỗ hỏng: xem một SKU không tồn tại giờ trả về **500** thay vì 404 (test P10). Câu báo "không
có sản phẩm này" nằm trong service, và ta vừa đi vòng qua nó. Hoá ra "chỉ xem thôi" cũng có quy tắc.

### Thử 2: bỏ lệnh lưu đơn

Chạy `git restore n-layer` để bỏ thử phá 1 trước đã. Rồi xem method `save` ở cuối `OrderService`:

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
/** Ghi xuống database ngay, để version trong kết quả trả về là version mới. */
private OrderResponse save(Order order) {
    return OrderResponse.from(orders.saveAndFlush(order));
}
```

**Flush** là bắt Hibernate ghi xuống database ngay, thay vì đợi tới cuối transaction. Giờ ta bỏ nó đi. Trong `confirm`, nhánh thu
được tiền, đổi `save(order)` thành `OrderResponse.from(order)`. Vậy là nhánh này không còn dòng nào lưu
đơn. Chạy `./gradlew :n-layer:test`. Bạn đoán bao nhiêu test fail?

Không test nào. Cả 78 test vẫn pass, và đơn vẫn vào database là `CONFIRMED`. Hibernate theo dõi mọi entity nó đã đọc, và tự lưu
những gì đã đổi khi transaction kết thúc.

Nhưng có một thứ đã sai, mà không test nào nói. Muốn thấy thì bật lại ứng dụng, dán lại các biến và lệnh tắt ở
[chương 2](02-bai-toan.md#5-gọi-thử-một-ngày-bình-thường), rồi so `version` trong hai câu trả lời:

```bash
DON=$(tao_don AO-THUN 2)
curl -X POST $API/orders/$DON/confirm -H "$JSON" -H "Idempotency-Key: $DON" -d '{"paymentToken":"tok_ok"}'
curl $API/orders/$DON
```


| | `version` khi xác nhận xong | `version` khi đọc lại |
|---|-----------------------------|--------------------------|
| Còn `save(order)` | 2 | 2 |
| Bỏ `save(order)` | **1** | 2 |

Câu trả lời được tạo ra **trước** khi Hibernate lưu, nên nó mang số cũ. Đây là loại lỗi khó tìm: code không sai ở dòng nào cả,
nó sai vì một việc ngầm xảy ra muộn hơn ta tưởng.

Nhớ `git restore n-layer`. Bài tập 1 và 2 còn hai lần thử phá nữa.

## 10. Ưu điểm

| Ưu điểm | Bằng chứng | Nhờ đâu |
|---------|------------|---------|
| Ít file nhất | 39 file, các bản khác trong repo từ 79 file trở lên cho cùng chức năng | Chia lớp đơn giản, một module |
| Đọc một chỗ là hiểu cả thao tác | `confirm` gói đủ bảy bước trong một method chưa tới 50 dòng | Transaction Script |
| Ai biết Spring cũng đọc được ngay | Controller, service, repository, entity: ứng dụng Spring nào cũng có đúng những loại class này | Chia lớp |
| Làm nhanh phần thêm, xoá, sửa, xem | Cả phần sản phẩm, năm thao tác, là một class 89 dòng: `ProductService` | Cả hai |
| Quy tắc không dính HTTP | Service không `import` class nào về web, có test canh | Chia lớp |

Bạn có thể tự đếm số file. Mỗi số là một bản, `n-layer` đứng đầu:

```bash
for p in n-layer */without-ddd */with-ddd; do
  echo "$p $(find $p -path '*/src/main/*' -name '*.java' ! -name package-info.java | wc -l)"
done
```

```text
n-layer 39
clean/without-ddd 100
hexagonal/without-ddd 95
onion/without-ddd 79
clean/with-ddd 113
hexagonal/with-ddd 158
onion/with-ddd 91
```

`hexagonal/with-ddd` có thêm phần nâng cao ở cuối sách, nên đừng so thẳng số 158 với các bản kia.

## 11. Nhược điểm: bốn chỗ bắt đầu đau

Code chạy đúng, test pass hết. Vậy vấn đề ở đâu? Ở lúc phải **thay đổi** và lúc phải **kiểm tra**.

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

Không có dòng nào lưu, vậy mà giá mới vẫn vào database, đúng như bạn vừa thấy ở thử phá 2. Method này đúng *nhờ* Hibernate.
Đọc code mà không biết điều đó thì không hiểu được. Thay Hibernate bằng thứ khác thì nó lặng lẽ thôi lưu.

*Chữa ở:* chương 5, đảo chiều phụ thuộc, và chương 22, Repository.

### Chỗ đau 2: muốn test một quy tắc phải bật cả hệ thống

Quy tắc R4, "tối đa 10.000 mỗi dòng", chỉ là một phép so sánh. Nhưng nó nằm giữa `addLine`, sau ba lần đọc database: đơn,
sản phẩm, và các dòng của đơn. Để kiểm tra nó, ta đang bật Spring và PostgreSQL. Đo trên máy của tác giả, tính cả thời gian
Gradle:

| Nhóm test | Cần gì | Thời gian |
|-----------|--------|-----------|
| `DraftOrders`, 14 test | Spring, PostgreSQL trong Docker | khoảng 11 giây |
| `FakePaymentClientTest`, 5 test | không cần gì | khoảng 2 giây |

Bản thân 14 test chỉ mất khoảng 1 giây, phần còn lại là chờ khởi động.

Có thể thay repository bằng object giả của **Mockito**, thư viện tạo ra object trả lời theo lời dặn. Bài tập 3 cho bạn thử,
và cho thấy vì sao cách đó cũng không êm: object giả phải bắt chước cả những việc Hibernate làm ngầm.

*Chữa ở:* chương 4, phụ thuộc và ranh giới, và chương 7, kiểm thử.

### Chỗ đau 3: một quy tắc nằm rải ở nhiều method

Chương 2 để trống cột "Nằm ở đâu?" của bảng 14 quy tắc. Đây là câu trả lời của bản `n-layer`:

| Quy tắc | Nằm ở |
|---------|-------|
| R1, R11, R12 | `OrderService.confirm` |
| R2 | `requireEditable`, phải nhớ gọi từ `addLine` và `removeLine` |
| R3 | Bốn method: `confirm`, `ship`, `deliver`, `cancel` |
| R4, R5, R6, R7 | `OrderService.addLine`; riêng "ít nhất 1 cái" của R4 ở `AddLineRequest` |
| R8 | `saveWithNewTotal`, phải nhớ gọi từ `addLine` và `removeLine` |
| R9, R10 | `InventoryService.reserve` |
| R13 | `ProductService.create`, nhờ khoá chính của bảng |
| R14 | `OrderService.cancel` |

Hai điều hiện ra. Quy tắc nào cũng dựa vào service, còn `Order`, `Stock`, `Product` không giữ quy tắc nào. Và có những quy tắc
phải **nhớ gọi**. Hình vòng đời ở [chương 2](02-bai-toan.md#2-đơn-hàng-đi-qua-những-trạng-thái-nào) trả lời "từ mỗi trạng thái
đi được tới đâu" bằng một hình. Trong code, muốn trả lời phải đọc bốn method.

Database còn canh thêm vài quy tắc làm lưới cuối: R4, R7 và R9 đều có ràng buộc trong `V1__init.sql`. Nhưng lưới đó chỉ biết từ
chối, không biết giải thích, như bạn sẽ thấy ở chương 4.

Không gì bắt người viết method thứ năm phải nhớ các quy tắc đó. Dòng dưới đây biên dịch được ở bất cứ đâu có một `Order`:

<!-- minh hoạ -->
```java
order.setStatus(OrderStatus.DELIVERED); // đơn nháp nhảy thẳng sang "đã giao"
```

*Chữa ở:* chương 15, model biết giữ luật, chương 18, invariant, và chương 19, aggregate.

### Chỗ đau 4: đổi database phải sửa service

Service đáng lẽ chỉ nói chuyện nghiệp vụ. Nhưng trong đó có những dòng chỉ đúng với PostgreSQL và Hibernate:

| Ở đâu | Dòng code | Biết quá nhiều về |
|-------|-----------|-------------------|
| `ProductService.escapeLike` | `replace("%", "!%")` | ký tự đại diện của `LIKE` trong SQL |
| `ProductService.create` | `catch (DataIntegrityViolationException e)` | cách database báo một SKU đã có |
| `OrderService.create` | `truncatedTo(ChronoUnit.MICROS)` | độ chính xác của PostgreSQL |
| `OrderService.save` | `saveAndFlush` | lúc nào Hibernate tăng `version` |

Chuyển phần tìm kiếm sang một công cụ khác, hay đổi cách lưu, đều phải mở class đang giữ quy tắc ra sửa.

Nói cho công bằng: đổi hẳn database là chuyện hiếm. Chính Fowler viết rằng ông ít khi thấy ai làm thật. Cái đau thường ngày nhỏ
hơn nhưng gặp nhiều hơn: đọc quy tắc mà cứ phải lội qua những dòng như trên.

*Chữa ở:* chương 5, đảo chiều phụ thuộc, và chương 8, cửa vào và cửa ra.

### Bốn chỗ đau, hai nguyên nhân

| Chỗ đau | Nguyên nhân | Đổi cái gì thì hết |
|---------|-------------|--------------------|
| 1, 2, 4 | Service phải biết tới database và framework | Sắp xếp lại để service **không cần biết** chúng nữa. Đó là việc của kiến trúc |
| 3 | Dữ liệu một nơi, quy tắc một nơi | Đổi **cách viết quy tắc**, tức là thôi viết kiểu Transaction Script |

Hãy nhớ bảng này. Nó báo trước một điều nhiều người nhầm: **đổi kiến trúc không chữa được chỗ đau 3**. Chuyển method sang thư
mục khác thì quy tắc vẫn rải rác như cũ. Đó là lý do cuốn sách viết mỗi kiến trúc hai lần.

Còn một nhược điểm nữa **không** phải tại N-Layer: khoá được giữ suốt lúc chờ cổng thanh toán. Cổng chậm 5 giây thì đơn khác có
cùng sản phẩm cũng phải chờ 5 giây. Bản nào trong repo giữ một transaction như vậy cũng chịu chung cái giá này, chương 23 sẽ bàn.

## 12. Khi nào dùng, khi nào không

| Nhìn vào | N-Layer là đủ khi | Nên nghĩ tới cách khác khi |
|----------|-------------------|----------------------------|
| Yêu cầu của người dùng | Phần lớn là "nhập, sửa, xem" | Có nhiều câu "chỉ được... khi..." |
| Một quy tắc | Nằm ở đúng một method | Phải nhớ gọi ở ba method trở lên |
| Class service lớn nhất | Đọc một lượt là hết, như 330 dòng của `OrderService` | Dài hàng nghìn dòng, ai cũng ngại mở |
| Bộ test | Chạy xong trước khi bạn kịp chán | Lâu tới mức mọi người thôi chạy |
| Cách gọi vào ứng dụng | Chỉ có web | Thêm dòng lệnh, file nhập, hàng đợi tin nhắn |
| Tuổi thọ và nhóm | Sống ngắn, ít người sửa | Sống nhiều năm, nhiều nhóm cùng sửa một service |

Đây là kinh nghiệm, không phải luật, và không có con số nào là ranh giới. Khớp một dòng ở cột phải thì chưa cần làm gì. Khớp ba
bốn dòng thì các chương sau dành cho bạn.

**Nhiều dự án dừng ở N-Layer, và dừng như vậy là đúng.** Chia nhỏ hơn thì phải trả giá: nhiều class hơn, nhiều chỗ chép dữ
liệu hơn, người mới mất nhiều thời gian hơn để tìm đường. Phần sản phẩm của cửa hàng chính là ví dụ: năm thao tác, vài quy
tắc nhỏ, 89 dòng. Sách sẽ không tìm cách làm nó phức tạp lên.

Phần đơn hàng thì khác. Từ chương 4, ta đi chữa từng chỗ đau của nó.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Controller gọi thẳng repository "cho nhanh" | Bỏ qua mọi quy tắc trong service, như thử phá 1 | Luôn đi qua service, giữ bằng `LayerRulesTest` |
| Trả entity ra làm JSON | Đổi tên một field của entity là đổi luôn API | Dùng DTO, như `OrderResponse` |
| Ném exception cho mọi kết quả không vui | Rollback mất dữ liệu cần lưu | Có gì cần lưu lại thì trả về, không thì ném |
| Hỏi "đã có chưa" rồi mới lưu | Hai request chen nhau, cùng thấy "chưa có" | Để ràng buộc của database bắt trùng, như `ProductService.create`, hoặc như khoá chính của `payment_attempts` |
| Thu tiền trước, giữ hàng sau | Hết hàng thì phải đi hoàn tiền | Việc không rút lại được thì làm sau cùng |

## Bài tập

Bài nào sửa code thì làm xong chạy `git restore n-layer` để đưa về như cũ, và xoá file bạn đã thêm nếu có.

1. **Thử phá: ném exception khi bị từ chối.** Trong `OrderService.confirm`, nhánh `Declined`, thay
   `yield new ConfirmOrderResult.PaymentDeclined(orderNumber, reason);` bằng
   `throw new BusinessException(ErrorCode.PAYMENT_DECLINED, reason);`. An vẫn nhận 402, vậy có gì khác? Đoán trước, rồi
   chạy `./gradlew :n-layer:test --tests '*OrderConfirmation*'`.
2. **Thử phá: không khoá đơn.** Xoá dòng `@Lock` phía trên `findForUpdate` trong `OrderJpaRepository`. Đoán xem test nào
   fail, rồi chạy `./gradlew :n-layer:test --tests '*Concurrency*'`.
3. **Test bằng Mockito.** Viết một unit test cho `OrderService.addLine`, thay mọi thứ trong constructor bằng `mock()`. Kiểm
   tra hai điều: thêm 10.001 cái thì bị từ chối; thêm 2 cái áo giá 200.000đ thì tổng là 400.000đ. Điều nào dễ, điều nào
   vướng, và vướng ở đâu? Gợi ý: đặt file trong `n-layer/src/test/java/com/example/shop/service/`; dặn object giả bằng
   `when(orders.findById("ORD-1")).thenReturn(Optional.of(order))`; việc nào không dặn thì nó trả về `null` hoặc rỗng.
4. **Thêm một thao tác.** Cửa hàng muốn API đổi số lượng của một dòng, thay vì xoá đi thêm lại. Chưa cần viết code: liệt kê
   mọi quy tắc từ R1 tới R14 mà method mới phải nhớ. Có gì nhắc bạn nếu quên một quy tắc không?

## Tự kiểm tra

1. N-Layer và Transaction Script trả lời hai câu hỏi khác nhau. Đó là hai câu nào? Lấy `addLine` làm ví dụ.
2. Vì sao giữ hàng trước rồi mới thu tiền, không làm ngược lại?
3. Khoá bi quan và khoá lạc quan khác nhau ở điểm nào? Vì sao xác nhận đơn dùng cái thứ nhất?
4. Bỏ `save(order)` mà đơn vẫn được lưu. Ai lưu, và lưu lúc nào? Vì sao đó vừa là tiện lợi vừa là chỗ đau?
5. Trong bốn chỗ đau, chỗ nào không thể chữa bằng cách đổi kiến trúc? Vì sao?

Đáp án: [phụ lục đáp án, chương 3](phu-luc-dap-an.md#chương-3).

## Đọc thêm

- Quyết định liên quan: [ADR 002](adr/002-contract-test-qua-http.md), [ADR 003](adr/003-dinh-dang-loi.md),
  [ADR 006](adr/006-khoa-va-idempotency.md).
