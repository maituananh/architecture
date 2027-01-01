# Chương 26: Clean Architecture

## Mục tiêu

Đọc xong chương này, bạn:
- vẽ lại được bốn vòng của Clean Architecture và chỉ ra chiều phụ thuộc;
- đi được từ một cú bấm "Xác nhận" qua boundary, interactor, gateway và presenter trong code thật;
- nói được Clean được gì, mất gì so với N-Layer, kèm con số đo trên cùng một cửa hàng;
- biết khi nào presenter đáng công, khi nào chỉ là hình thức.

Đây là kiến trúc đầu tiên trong ba kiến trúc của sách. Gần như không có ý nào mới ở đây: bạn đã gặp chúng ở phần II. Chương
này ghép chúng lại thành một ứng dụng chạy được, bản [clean/without-ddd/](../clean/without-ddd/), và đặt tên theo cách của
Clean.

Chương theo đúng 12 mục của [chương 3](03-n-layer.md). Mở hai chương cạnh nhau mà so.

## 1. Vì sao nó ra đời

Robert C. Martin, thường được gọi là "Uncle Bob", đăng bài *The Clean Architecture* ngày 13/8/2012, và viết thành sách năm
2017. Ông không nói mình nghĩ ra từ con số không. Đầu bài, ông kể ra những kiến trúc đã có: Hexagonal của Alistair Cockburn,
Onion của Jeffrey Palermo, và vài cái khác. Theo ông, chúng giống nhau ở chỗ cùng tách phần nghiệp vụ ra, và cùng muốn một
hệ thống:

- không phụ thuộc vào framework;
- test được nghiệp vụ mà không cần giao diện, database hay máy chủ web;
- đổi được giao diện, database, hệ thống bên ngoài mà phần nghiệp vụ không phải sửa.

Bài viết gom các ý đó vào một hình và một luật. Cái bệnh nó muốn chữa là thứ bạn đã thấy ở
[chương 3](03-n-layer.md#11-nhược-điểm-bốn-chỗ-bắt-đầu-đau): service biết quá nhiều về database và framework.

Trong ba kiến trúc, Clean ra đời sau cùng. Sách học nó đầu tiên vì nó đặt tên cho nhiều vai nhất, gặp đủ vai ở đây rồi thì hai
cái kia dễ.

## 2. Ý tưởng trong một hình

```mermaid
flowchart TB
    accTitle: Bốn vòng lồng nhau. Code ở vòng ngoài được nhắc tên vòng trong, không có chiều ngược lại
    subgraph F["4. Frameworks và Drivers: Spring, Hibernate, PostgreSQL"]
        subgraph A["3. Interface Adapters: controller, presenter, gateway JPA"]
            subgraph U["2. Use Cases: mỗi việc một class"]
                E["<b>1. Entities</b><br/>đơn hàng, tồn kho"]
            end
        end
    end
```

Cả bài viết xoay quanh một luật, *Dependency Rule*, mà bạn đã học ở
[chương 5](05-dao-chieu-phu-thuoc.md#5-một-luật-cho-cả-ứng-dụng-dependency-rule): **phụ thuộc trong mã nguồn chỉ được đi từ
ngoài vào trong**. Vòng trong không được nhắc tới bất cứ cái tên nào của vòng ngoài: không tên class, không tên method, không
cả kiểu dữ liệu.

Lấy một quán ăn làm ví dụ.

| Vòng | Trong quán ăn | Trong cửa hàng |
|------|---------------|----------------|
| Entities | Công thức món. Quán nào nấu món đó cũng theo | Một đơn hàng gồm những gì |
| Use Cases | Quy trình phục vụ một phiếu gọi món của quán này | Các bước xác nhận một đơn |
| Interface Adapters | Người ghi phiếu, người bày đĩa | Controller, presenter, class hiện thực gateway |
| Frameworks và Drivers | Bếp ga, máy tính tiền | Spring, Hibernate, PostgreSQL |

Công thức không ghi nhãn hiệu cái bếp. Đổi bếp thì người lắp bếp phải lo, công thức giữ nguyên.

Một chỗ cần nói thẳng. `OrderController` và `OrderJpaEntity` ở vòng 3 vẫn `import` Spring và JPA, là thứ của vòng 4. Đọc luật
thật sát thì như vậy là nới so với hình, và repo chấp nhận chỗ nới đó vì vòng 3 là nơi dịch, phải biết cả hai phía. Ranh giới
mà repo canh bằng máy là giữa **lõi** (vòng 1 và 2) với phần còn lại: lõi không được nhắc tên bất cứ thư viện nào. Giữa vòng
3 và vòng 4 thì không ai canh.

Martin nói rõ bốn vòng chỉ là hình phác. Bạn có thể cần nhiều hơn. Cái phải giữ là luật về chiều phụ thuộc.

**Một chỗ bản trong sách làm khác bản gốc, có chủ ý.** Theo Martin, vòng Entities chứa **quy tắc nghiệp vụ** chung của cả
doanh nghiệp. Bản `without-ddd` thì chưa: `Order` ở đây chỉ chứa dữ liệu, mọi quy tắc nằm ở vòng Use Cases, giống cách
viết Transaction Script của `n-layer`. Làm vậy để bạn thấy riêng phần công của kiến trúc. Chương 27 mới đưa quy tắc vào
entity.

## 3. Từ mới

Các vai đều đã học ở [chương 8](08-tu-vung-ba-kien-truc.md). Clean chỉ gọi chúng bằng tên của nó.

| Clean gọi là | Một câu | Trong repo | Vai đã học |
|--------------|---------|------------|------------|
| Entity | Object của vòng trong cùng | `Order`, `Stock` | Chữ "entity" này khác entity của JPA và khác [Entity của DDD](17-entity-va-vong-doi.md) |
| Interactor | Class thực hiện đúng một use case | `ConfirmOrderInteractor` | [Use case](08-tu-vung-ba-kien-truc.md#2-use-case) |
| Input Boundary | Interface mà bên ngoài gọi để nhờ use case làm việc | `ConfirmOrderInputBoundary` | [Cửa vào](08-tu-vung-ba-kien-truc.md#3-cửa-vào-và-cửa-ra) |
| Output Boundary | Interface mà use case gọi để báo kết quả | `ConfirmOrderOutputBoundary` | [Cửa trả kết quả](08-tu-vung-ba-kien-truc.md#6-presenter-người-trình-bày) |
| Gateway | Interface mà use case gọi để lấy dữ liệu hay nhờ hệ thống ngoài | `OrderGateway`, `PaymentGateway` | [Cửa ra](08-tu-vung-ba-kien-truc.md#3-cửa-vào-và-cửa-ra) |
| Presenter | Class đổi kết quả thành thứ để hiển thị | `ConfirmOrderPresenter` | [Presenter](08-tu-vung-ba-kien-truc.md#6-presenter-người-trình-bày) |

Ví dụ đời thường cho ba từ hay lẫn nhất: ở quầy làm giấy tờ, **input boundary** là ô cửa nộp hồ sơ, **interactor** là người
xử lý hồ sơ phía sau, **output boundary** là tờ mẫu chỉ liệt kê các kiểu trả lời, đậu hoặc trượt; ai nhận thì tự quyết làm gì với từng kiểu.

Chữ *gateway* mỗi nơi dùng một nghĩa. Ở đây nó là **interface** nằm trong lõi. Class hiện thực, như `JpaOrderGateway`, là
adapter ở vòng ngoài.

## 4. Cây thư mục

```text
clean/without-ddd/
├── entities/             19 file   vòng 1: đơn hàng, sản phẩm, tồn kho, các lỗi nghiệp vụ
├── use-cases/            41 file   vòng 2
│   ├── boundary/         13        cửa vào và cửa trả kết quả
│   ├── interactor/       13        11 interactor, thêm hai class dùng chung
│   ├── gateway/          10        8 cửa ra, 2 lỗi mà cửa ra ném
│   └── model/             5        dữ liệu trả ra khỏi lõi (không phải "model" của phần III)
├── interface-adapters/   37 file   vòng 3
│   ├── web/              19        controller, presenter, dạng JSON
│   ├── persistence/      17        gateway viết bằng JPA
│   └── payment/           1        cổng thanh toán giả lập
└── bootstrap/             3 file   vòng 4: chỗ bật ứng dụng và lắp ráp
```

```mermaid
flowchart LR
    accTitle: Bốn module Gradle. Mũi tên nghĩa là "khai báo dùng"
    B["<b>bootstrap</b>"] --> A["<b>interface-<br/>adapters</b>"]
    A --> U["<b>use-cases</b>"]
    U --> E["<b>entities</b>"]
    B --> U
```

Mỗi vòng là một **module** Gradle, được biên dịch riêng. Một module chỉ thấy những module nó khai báo, cộng những gì được
chuyển tiếp: `use-cases` khai báo `entities` bằng `api` (kiểu khai báo của Gradle cho chuyển tiếp: ai phụ thuộc `use-cases` thì cũng
thấy `entities`; khai báo bằng `implementation` thì không), nên `interface-adapters` và `bootstrap` cũng thấy `entities` dù
hình không vẽ mũi tên. Cái quan trọng là chiều ngược lại: `entities` không thấy ai, `use-cases` chỉ thấy `entities`. Bỏ một module
đi là mất hàng rào giữa hai vòng.

Những gì module không chặn được thì
[ArchitectureRulesTest](../clean/without-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) canh, bằng
sáu luật. Hai luật đáng nhớ:

| Luật | Chặn chuyện gì |
|------|----------------|
| `controllers_do_not_call_gateways` | Controller gọi thẳng cửa ra, bỏ qua use case. Luật bắt theo đuôi tên `Gateway`, nên `TransactionRunner` lọt qua |
| `web_and_persistence_do_not_see_each_other` | Phần web dùng thẳng class của phần database hay phần thanh toán. Ba phần này ở chung module `interface-adapters` |

Vòng thứ tư không có module riêng cho Spring hay Hibernate, vì đó là thư viện, không phải code của ta. `bootstrap` là phần
code đứng ở vòng đó.

**Bắt buộc hay tuỳ chọn.** Theo bài của Martin, thứ bắt buộc là luật phụ thuộc: code ở vòng trong không nhắc tên thứ gì ở
vòng ngoài. Bốn vòng chỉ là hình phác, được phép nhiều hơn. Mỗi vòng một module Gradle, và `use-cases` chia bốn thư mục, là
lựa chọn của repo.

## 5. Có những loại class nào

| Loại | Module | Đặt tên | Ai gọi nó |
|------|--------|---------|-----------|
| Controller | `interface-adapters` | `OrderController` | Spring |
| Input Boundary | `use-cases` | `...InputBoundary` | Controller |
| Interactor | `use-cases` | `...Interactor` | Controller, qua input boundary |
| Entity | `entities` | `Order`, `Stock` | Interactor, gateway |
| Gateway, phần interface | `use-cases` | `...Gateway` | Interactor |
| Gateway, phần hiện thực | `interface-adapters`; riêng `SpringTransactionRunner` ở `bootstrap` | `Jpa...Gateway`, `Fake...Gateway` | Interactor, qua interface |
| Output Boundary | `use-cases` | `...OutputBoundary` | Interactor |
| Presenter | `interface-adapters` | `...Presenter` | Interactor, qua output boundary |
| Dữ liệu qua cửa | `use-cases` | `...Input`, `...Output` | Controller tạo `Input`, interactor tạo `Output`; riêng `OrderSummaryOutput` do câu truy vấn ở vòng 3 tạo |
| Dạng JSON | `interface-adapters` | `...Request`, `...Response` | Controller, presenter |
| Nơi đổi lỗi sang HTTP | `interface-adapters` | `ApiExceptionHandler`, `ErrorCode` | Spring |
| Entity của JPA | `interface-adapters` | `...JpaEntity`, `OrderMapper` | Chỉ gateway JPA |
| Chỗ lắp ráp | `bootstrap` | `UseCaseConfiguration` | Spring |

Không phải use case nào cũng có đủ. Đây là hai chỗ bản này làm gọn hơn hình vẽ của Martin, cũng có chủ ý:

- **Chỉ hai use case có output boundary:** xác nhận đơn và xem đơn. Các use case khác trả thẳng kết quả.
- **Sản phẩm và tồn kho mỗi mảng gộp vào một interactor:** `ManageProductsInteractor` làm cả thêm, sửa, ngừng bán, xem và
  tìm; `ManageStockInteractor` lo nhập và xem tồn. Chín việc của đơn hàng thì mỗi việc một interactor.

## 6. Thư viện

| Module | Thư viện được dùng | Vì sao |
|--------|--------------------|--------|
| `entities` | Chỉ JDK | Vòng trong cùng không được biết công nghệ nào |
| `use-cases` | Chỉ JDK và `entities` | Như trên. Test thì có JUnit, AssertJ |
| `interface-adapters` | `spring-boot-starter-webmvc`, `-validation`, `-data-jpa`, `-flyway`, `postgresql` | Đây là chỗ dịch sang HTTP và database |
| `bootstrap` | `spring-boot-starter`, `spring-tx`; khi test: contract test, Testcontainers, ArchUnit | Bật ứng dụng, lắp ráp, thực hiện transaction |

"Chỉ JDK" ở đây không phải lời hứa miệng. Hai module lõi dùng plugin
[shop.core](../build-logic/src/main/kotlin/shop.core.gradle.kts), plugin này làm hỏng build nếu ai thêm thư viện. Thử phá 2 ở
mục 9 cho bạn thấy.

## 7. Đi theo một request: xác nhận đơn

Vẫn bảy bước của [chương 3](03-n-layer.md#7-đi-theo-một-request-xác-nhận-đơn), cùng tên. Khác ở người làm.

```mermaid
sequenceDiagram
    accTitle: Xác nhận đơn, khi thu được tiền. Khung xám là một transaction, ô vàng là việc interactor tự làm
    actor A as An
    participant C as Order<br/>Controller
    participant S as Confirm<br/>Interactor
    participant I as Stock<br/>Operations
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
    S-->>C: qua presenter
    C-->>A: HTTP 200
```

Trong hình, mũi tên tới database và cổng thanh toán đi qua các gateway. Interactor không thấy class nào đứng sau chúng.

Khác chỗ thứ hai là đường kết quả đi ra. Mũi tên "qua presenter" ở trên, vẽ kỹ ra, là thế này:

```mermaid
sequenceDiagram
    accTitle: Đường ra của kết quả. Interactor báo cho presenter, sau đó controller mới hỏi presenter
    participant C as Order<br/>Controller
    participant S as Confirm<br/>Interactor
    participant R as Confirm<br/>Presenter
    C->>S: confirm(input, presenter)
    Note over S: transaction, commit
    S->>R: confirmed(order)
    S-->>C: trở về
    C->>R: response()
    R-->>C: OrderResponse
```

Chú ý chỗ presenter được gọi: **sau** khi transaction đã commit.

Hai hình trên vẽ chiều **chạy**. Còn chiều **nhắc tên**, là chiều mà Dependency Rule nói tới, trông thế này:

```mermaid
flowchart LR
    accTitle: Ai nhắc tên ai. Nét liền là gọi, nét đứt là hiện thực. Mọi mũi tên qua ranh giới đều chỉ vào vòng use case
    subgraph V3["Vòng 3"]
        C["Controller"]
        P["Presenter"]
        J["JpaOrder<br/>Gateway"]
    end
    subgraph V2["Vòng 2"]
        IB(["Input<br/>Boundary"])
        I["Interactor"]
        OB(["Output<br/>Boundary"])
        G(["Order<br/>Gateway"])
    end
    C --> IB
    I -.-> IB
    I --> OB
    P -.-> OB
    I --> G
    J -.-> G
```

Ô bo tròn là interface. Lúc chạy, interactor gọi ra presenter và database. Trong mã nguồn, mọi mũi tên đi qua ranh giới đều
chỉ **vào** vòng 2, vì interface nằm ở đó và phía ngoài hiện thực nó. Đây là [đảo chiều phụ thuộc](05-dao-chieu-phu-thuoc.md)
làm việc ở cả cửa ra lẫn cửa trả kết quả.

## 8. Đọc code từng bước

### Đọc trước một use case trả thẳng kết quả

Thêm một món vào đơn. Controller tạo một `Input`, gọi cửa vào, và trả luôn thứ nhận được:

<!-- trích: clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/web/OrderController.java -->
```java
@PostMapping("/{orderNumber}/lines")
public OrderOutput addLine(
        @PathVariable String orderNumber, @Valid @RequestBody AddLineRequest request) {
    return addOrderLine.addLine(
            new AddOrderLineInput(orderNumber, request.sku(), request.quantity()));
}
```

Cửa vào là một interface nhỏ, kèm kiểu dữ liệu đi vào của riêng nó:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/boundary/AddOrderLineInputBoundary.java -->
```java
public interface AddOrderLineInputBoundary {

    OrderOutput addLine(AddOrderLineInput command);

    record AddOrderLineInput(String orderNumber, String sku, int quantity) {}
}
```

Interactor hiện thực nó. Đoạn lược ở giữa lo sản phẩm, cộng dồn và số lượng (R4 đến R7), nên ở đây chỉ trích đầu (R2) và
cuối (R8, tính lại tổng):

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/AddOrderLineInteractor.java -->
```java
@Override
public OrderOutput addLine(AddOrderLineInput command) {
    return transaction.call(() -> add(command));
}

private OrderOutput add(AddOrderLineInput command) {
    Order order =
            orders.findByNumber(command.orderNumber())
                    .orElseThrow(() -> new OrderNotFoundException(command.orderNumber()));
    if (order.getStatus() != OrderStatus.DRAFT) {
        throw new OrderNotEditableException(order.getOrderNumber());
    }
    // ...
    OrderTotals.recalculate(order);
    orders.save(order);
    return OrderOutput.from(order);
}
```

Ba điều khác với `n-layer`:

- Không có `@Transactional`. Interactor nhờ `transaction.call(...)`, một gateway như mọi gateway khác.
- `orders` là `OrderGateway`, không phải interface của Spring Data.
- Thứ trả ra là `OrderOutput`, một bản chép. Controller không cầm được `Order` để sửa.

### Cửa vào của việc xác nhận

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/boundary/ConfirmOrderInputBoundary.java -->
```java
public interface ConfirmOrderInputBoundary {

    /**
     * @param output nơi nhận kết quả. Mỗi lần gọi một object riêng, nên interactor dùng chung được cho
     *     mọi request.
     */
    void confirm(ConfirmOrderInput input, ConfirmOrderOutputBoundary output);
    // ...
}
```

Khác ở hai chỗ: method trả về `void`, và nhận thêm một `output`. Kết quả sẽ đi ra qua object đó.

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/boundary/ConfirmOrderOutputBoundary.java -->
```java
public interface ConfirmOrderOutputBoundary {

    void confirmed(OrderOutput order);
    // ...
    void paymentDeclined(String orderNumber, String reason);
}
```

Mỗi kết cục **cần lưu lại điều gì đó** là một method. Thêm một kết cục như vậy thì thêm một method, và mọi presenter bị
compiler bắt phải viết nó. Những chuyện khác, như thiếu hàng hay không thấy đơn, vẫn là exception: transaction rollback, rồi
[ApiExceptionHandler](../clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/web/ApiExceptionHandler.java)
đổi nó sang HTTP, như `n-layer` đã làm. Bị từ chối thanh toán thì không được rollback, vì còn phải ghi `PAYMENT_FAILED`.

Đừng lẫn hai chữ giống nhau: `OrderOutput` là **dữ liệu** đi ra, còn tham số `output` là **cửa** nhận dữ liệu đó.

### Interactor: làm trước, báo sau

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/ConfirmOrderInteractor.java -->
```java
@Override
public void confirm(ConfirmOrderInput input, ConfirmOrderOutputBoundary output) {
    // Transaction trả về "việc cần báo", báo sau khi commit. Nhờ vậy presenter không bao giờ nhận
    // một kết quả rồi bị rollback.
    Consumer<ConfirmOrderOutputBoundary> outcome =
            transaction.call(() -> confirmInTransaction(input));
    outcome.accept(output);
}
```

`Consumer<ConfirmOrderOutputBoundary>` đọc là: **một việc để làm sau**, "khi nào đưa presenter cho tôi, tôi sẽ báo cho nó".
Transaction tính ra việc đó nhưng chưa làm. Commit xong, dòng cuối mới làm.

Vì sao không gọi thẳng `output.confirmed(...)` bên trong transaction? Vì commit vẫn có thể hỏng, ví dụ mất kết nối database
đúng lúc đó. Một presenter in ngay ra màn hình thì đã kịp in "xác nhận xong" cho một đơn không hề được xác nhận.

### Bước 1, 2, 3

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/ConfirmOrderInteractor.java -->
```java
// 1. Khoá đơn trước tiên. Hai yêu cầu cho cùng một đơn sẽ lần lượt đi qua, không chen nhau.
Order order =
        orders.findByNumberForUpdate(input.orderNumber())
                .orElseThrow(() -> new OrderNotFoundException(input.orderNumber()));

// 2. Yêu cầu này đã xử lý rồi thì trả lại kết quả cũ.
Optional<PaymentAttempt> earlierAttempt =
        paymentAttempts.findByKey(input.idempotencyKey());
if (earlierAttempt.isPresent()) {
    return earlierResult(order, earlierAttempt.get());
}

// 3. Đơn có xác nhận được không?
if (order.getStatus() != OrderStatus.DRAFT
        && order.getStatus() != OrderStatus.PAYMENT_FAILED) {
    throw new InvalidOrderStateException(
            "xác nhận", order.getOrderNumber(), order.getStatus());
}
if (order.getLines().isEmpty()) {
    throw new OrderEmptyException(order.getOrderNumber());
}
```

Lý do của thứ tự này đã nói ở [chương 3](03-n-layer.md#8-đọc-code-từng-bước). Khoá đơn giờ là một lời nhờ,
`findByNumberForUpdate`. Cách khoá nằm ở vòng ngoài, trong
[JpaOrderGateway](../clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/JpaOrderGateway.java).

### Bước 4: giữ hàng

`stock.reserve(order)` gọi vào
[StockOperations](../clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/StockOperations.java),
một class của vòng use case mà nhiều interactor dùng chung:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/StockOperations.java -->
```java
public void reserve(Order order) {
    Map<String, Long> quantityBySku = quantityBySku(order);
    List<Stock> locked = lockAll(quantityBySku);
    for (Stock stock : locked) {
        long available = stock.getOnHand() - stock.getReserved();
        long needed = quantityBySku.get(stock.getSku());
        if (needed > available) {
            throw new InsufficientStockException(stock.getSku(), needed, available);
        }
    }
    for (Stock stock : locked) {
        stock.setReserved(stock.getReserved() + quantityBySku.get(stock.getSku()));
    }
    stocks.saveAll(locked);
}
```

Để ý dòng cuối, `stocks.saveAll(locked)`. Gateway trả ra những object thường, không ai theo dõi chúng. Sửa mà không lưu là
mất.

### Bước 5, 6, 7: thu tiền rồi ghi lại

`ChargeResult` khai báo trong `PaymentGateway`: một `sealed interface` có hai loại là `Approved` và `Declined`. Dòng `case`
dưới đây là record pattern đã gặp ở chương 3.

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/ConfirmOrderInteractor.java -->
```java
// 5. Thu tiền. Cổng thanh toán hỏng thì exception làm rollback mọi thứ ở trên.
ChargeResult chargeResult =
        payment.charge(input.idempotencyKey(), order.getTotal(), input.paymentToken());

// 6 và 7. Ghi lại kết quả.
return switch (chargeResult) {
    case ChargeResult.Approved(String paymentReference) -> {
        order.setStatus(OrderStatus.CONFIRMED);
        order.setPaymentReference(paymentReference);
        paymentAttempts.save(
                PaymentAttempt.approved(
                        input.idempotencyKey(),
                        order.getOrderNumber(),
                        paymentReference));
        orders.save(order);
        yield confirmed(order);
    }
    // ...
};
```

Method `confirmed(order)` chính là chỗ làm ra "việc để làm sau":

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/ConfirmOrderInteractor.java -->
```java
private static Consumer<ConfirmOrderOutputBoundary> confirmed(Order order) {
    OrderOutput result = OrderOutput.from(order);
    return output -> output.confirmed(result);
}
```

Bản chép `OrderOutput` được làm ngay lúc còn trong transaction. Lời gọi `output.confirmed` thì để sau.

### Đường ra: presenter

<!-- trích: clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/web/ConfirmOrderPresenter.java -->
```java
class ConfirmOrderPresenter implements ConfirmOrderOutputBoundary {

    private OrderResponse response;
    private PaymentDeclinedException declined;

    @Override
    public void confirmed(OrderOutput order) {
        response = OrderResponse.from(order);
    }

    @Override
    public void paymentDeclined(String orderNumber, String reason) {
        declined = new PaymentDeclinedException(orderNumber, reason);
    }

    /** Gọi sau khi use case chạy xong. */
    OrderResponse response() {
        if (declined != null) {
            throw declined;
        }
        return response;
    }
}
```

Và controller nối hai đầu:

<!-- trích: clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/web/OrderController.java -->
```java
ConfirmOrderPresenter presenter = new ConfirmOrderPresenter();
confirmOrder.confirm(
        new ConfirmOrderInput(orderNumber, idempotencyKey, request.paymentToken()),
        presenter);
```

Sau ba dòng đó, controller trả về `presenter.response()`. Mỗi request một presenter mới, vì nó giữ kết quả trong field.

### Dữ liệu đổi hình ở đâu

| Chặng | Dạng dữ liệu | Ai đổi |
|-------|--------------|--------|
| HTTP vào | JSON thành `ConfirmOrderRequest` | Spring |
| Vào lõi | `ConfirmOrderInput` | Controller |
| Đọc database | `OrderJpaEntity` thành `Order` | `OrderMapper` |
| Ghi database | `Order` thành `OrderJpaEntity` | `OrderMapper` |
| Ra khỏi lõi | `Order` thành `OrderOutput` | Interactor |
| HTTP ra | `OrderOutput` thành `OrderResponse` | Presenter |

Trên đường xác nhận, một đơn hàng mang bốn hình: `OrderJpaEntity`, `Order`, `OrderOutput`, `OrderResponse`. `n-layer` chỉ có hai: `Order` và
`OrderResponse`.

### Ai lắp những thứ này lại

Interactor không có `@Service`, vì lõi không được dùng Spring. Chúng được tạo tay ở
[UseCaseConfiguration](../clean/without-ddd/bootstrap/src/main/java/com/example/shop/bootstrap/UseCaseConfiguration.java):

<!-- trích: clean/without-ddd/bootstrap/src/main/java/com/example/shop/bootstrap/UseCaseConfiguration.java -->
```java
@Bean
ConfirmOrderInputBoundary confirmOrder(
        OrderGateway orders,
        PaymentAttemptGateway attempts,
        StockOperations stock,
        PaymentGateway payment,
        TransactionRunner transaction) {
    return new ConfirmOrderInteractor(orders, attempts, stock, payment, transaction);
}
```

## 9. Thử phá

Mỗi lần thử xong, chạy `git restore clean` để đưa về như cũ. Kết quả dưới đây đã rút gọn đường dẫn cho vừa trang.

### Thử 1: entity nhờ database

"Entity tự tìm đơn khác cho tiện." Thêm một dòng `import` vào `Order`:

<!-- minh hoạ -->
```java
import com.example.shop.usecases.gateway.OrderGateway;
```

```bash
./gradlew :clean:without-ddd:entities:compileJava
```

```text
entities/src/main/java/com/example/shop/entities/Order.java:3: error: package
com.example.shop.usecases.gateway does not exist
```

Module `entities` không khai báo `use-cases`, nên với nó package kia không tồn tại. Cố khai báo thêm, bằng cách nối vào cuối
`entities/build.gradle.kts`:

<!-- minh hoạ -->
```kotlin
dependencies {
    implementation(project(":clean:without-ddd:use-cases"))
}
```

Chạy lại lệnh trên:

```bash
./gradlew :clean:without-ddd:entities:compileJava
```

```text
Circular dependency between the following tasks:
:clean:without-ddd:entities:compileJava
+--- :clean:without-ddd:entities:compileJava (*)
\--- :clean:without-ddd:use-cases:compileJava
     \--- :clean:without-ddd:entities:compileJava (*)
```

`use-cases` đã cần `entities`, nên chiều ngược lại thành vòng tròn. Dependency Rule ở đây không phải lời dặn.

### Thử 2: dùng Spring trong use case

"Thêm mỗi cái `@Service` cho đỡ phải lắp tay." Muốn vậy, trước hết phải thêm thư viện. Nối vào cuối
`use-cases/build.gradle.kts`:

<!-- minh hoạ -->
```kotlin
dependencies {
    implementation("org.springframework:spring-context:7.0.0")
}
```

```bash
./gradlew :clean:without-ddd:use-cases:check
```

```text
Execution failed for task ':clean:without-ddd:use-cases:verifyCoreIsPure' (registered by plugin 'shop.core').
> Module lõi :clean:without-ddd:use-cases chỉ được phụ thuộc JDK, nhưng đang kéo theo:
    - commons-logging:commons-logging:1.3.5
    ...
    - org.springframework:spring-context:7.0.0
    ...
  Hãy định nghĩa interface trong lõi và để module bên ngoài hiện thực.
```

### Thử 3: dùng chung một presenter

"Presenter nhỏ xíu, tạo mỗi request làm gì cho tốn." Trong `OrderController`, chuyển presenter của việc xem đơn thành field:

<!-- minh hoạ -->
```java
private final GetOrderPresenter shared = new GetOrderPresenter();
// trong method get:
GetOrderPresenter presenter = shared;
```

```bash
./gradlew :clean:without-ddd:interface-adapters:test --tests '*PresenterPerRequestTest*'
```

```text
Presenter > Mỗi request có presenter riêng, nên hai request chen nhau không lẫn kết quả FAILED
    org.opentest4j.AssertionFailedError:
    expected: "ORD-A"
     but was: "ORD-B"
```

Controller là một object dùng chung cho mọi request, nên field của nó cũng dùng chung. Khách hỏi đơn A nhận đơn B.

Test này được viết riêng cho đúng lỗi đó. [Chương 8](08-tu-vung-ba-kien-truc.md#6-presenter-người-trình-bày) đã cho thấy: bỏ
nó đi thì 67 contract test vẫn pass cả, vì chúng không gửi hai request xem đơn chen nhau đúng lúc.

### Thử 4: bỏ lệnh lưu đơn

Đây là đúng thử phá mà ở [chương 3](03-n-layer.md#thử-2-bỏ-lệnh-lưu-đơn) **không test nào bắt được**. Trong
`ConfirmOrderInteractor`, ở nhánh `Approved`, xoá dòng `orders.save(order);`.

```bash
./gradlew -p clean/without-ddd check --continue
```

```text
Xác nhận đơn > R1, R3: Đơn nháp có dòng thì xác nhận được: thu tiền và giữ hàng FAILED
...
35 tests completed, 8 failed
...
API của clean/without-ddd > Xác nhận đơn > C1: Xác nhận đơn thì thu tiền và giữ hàng FAILED
...
73 tests completed, 14 failed
```

22 test đỏ, 8 ở use case và 14 contract test. (73 test của `bootstrap` là 67 contract test và 6 luật kiến trúc.) `Order` mà gateway trả ra là một bản chép từ `OrderJpaEntity`. Hibernate không
biết tới nó, nên không lưu hộ. Code phải nói rõ mình lưu gì, và quên nói thì hỏng ngay, thay vì được cứu ngầm.

## 10. Ưu điểm

| Ưu điểm | Bằng chứng | Nhờ đâu |
|---------|------------|---------|
| Đổi cách lưu không đụng lõi | Thay JPA bằng JDBC: 0 file của `entities`, `use-cases` phải sửa, cả 121 test của bản này (lúc đo, gồm mọi module) qua ngay lượt đầu. `n-layer` làm việc đó phải đụng 9 file ở `service` và `entity`, lượt đầu 34 trên 78 test đỏ | Kiến trúc: lõi chỉ biết gateway, và phải gọi `save` rõ ràng |
| Sai chiều phụ thuộc thì không build được | Thử phá 1 và 2 | Kiến trúc, cộng module Gradle |
| Test được use case mà không cần Spring, database | 35 test của `use-cases` chạy hết khoảng 0,2 giây. Test đang có của `n-layer` cho cùng các quy tắc đó phải bật Spring và PostgreSQL; muốn nhanh hơn thì phải giả cả repository của Spring Data ([chương 3](03-n-layer.md#chỗ-đau-2-muốn-test-một-quy-tắc-phải-bật-cả-hệ-thống)) | Kiến trúc |
| Mở thư mục là thấy hệ thống làm gì | `interactor/` có `ConfirmOrderInteractor`, `ShipOrderInteractor`, `CancelOrderInteractor`... | Kiến trúc: mỗi việc một class |
| Chuyện riêng của database không nằm cạnh quy tắc | `escapeLike` và cách đổi lỗi trùng SKU nằm trong `JpaProductGateway`, ở vòng ngoài | Kiến trúc: adapter |

Con số đổi JPA lấy từ một thử nghiệm làm thật trên cả `n-layer` và bản Clean, trên nhánh riêng, không nằm trên `main`. Cả hai
phải sửa một ít test, bản Clean còn phải bỏ một luật ArchUnit nói về entity của JPA. Kết quả đủ ở
[book/data/experiments.csv](../book/data/experiments.csv). Chương 32 đến 34 sẽ đặt mọi bản cạnh nhau. Thời gian test là số
ghi trong báo cáo test trên máy của tác giả, chưa tính Gradle khởi động.

Nói cho công bằng về một chỗ **không** hơn. Một thử nghiệm khác cho cửa hàng thêm kênh dòng lệnh, với ba lệnh tạo đơn, thêm
dòng, xác nhận. Cả `n-layer` lẫn bản Clean đều không phải sửa file lõi nào. Qua kênh dòng lệnh đó, bản Clean từ chối số lượng âm còn `n-layer` thì nhận (API web của cả hai đều chặn), nhưng đó là do phép kiểm được viết ở đâu, không phải do kiến trúc
bắt buộc: email sai và địa chỉ rỗng lọt qua cả hai.

## 11. Nhược điểm

| Nhược điểm | Bằng chứng | Nhờ đâu |
|------------|------------|---------|
| Nhiều file | 100 file, `n-layer` 39. Hai bản không DDD kia: Hexagonal 95, Onion 79 | Boundary, gateway, hai bộ class cho đơn hàng |
| Một đơn hàng phải chép qua nhiều hình | Bốn hình ở mục 8. `OrderMapper` viết tay gần 100 dòng; thêm một field mà quên một dòng chép là mất dữ liệu | Tách entity của lõi khỏi entity của JPA |
| Đổi công nghệ đụng nhiều file hơn | Cùng thử nghiệm JDBC: Clean sửa, thêm, xoá 24 file, `n-layer` 19. Đổi lại, không file nào thuộc lõi | Mỗi bảng có class riêng ở vòng ngoài |
| Presenter không khớp cách Spring MVC trả kết quả | Controller muốn *trả về* một giá trị, presenter lại *được gọi*. Nên phải tạo presenter, đưa vào, rồi hỏi lại. Làm sai thì như thử phá 3 | Output boundary |
| Nhiều interface chỉ có một bản | 11 input boundary, mỗi cái đúng một interactor. Cái được: controller không cần nhắc tên interactor, nên test được bằng interactor giả như `PresenterPerRequestTest`. Đây là thói quen của code hiện tại, không có luật nào cấm nhắc tên. [Chương 8](08-tu-vung-ba-kien-truc.md#vì-sao-cửa-vào-không-bắt-buộc) nói cửa vào không bắt buộc | Theo đúng hình vẽ |
| Phải tự lo những thứ Spring vốn làm hộ | `TransactionRunner` và `SpringTransactionRunner` thay cho một annotation; `UseCaseConfiguration` 139 dòng, mỗi use case mới thêm một `@Bean` | Lõi không dính framework |

Ít file không phải lúc nào cũng tốt, nhiều file không phải lúc nào cũng xấu. Nhưng mỗi file là một thứ người mới phải tìm ra.

**Và một thứ Clean không chữa được.** Chỗ đau 3 của
[chương 3](03-n-layer.md#chỗ-đau-3-một-quy-tắc-nằm-rải-ở-nhiều-method), quy tắc nằm rải, vẫn còn nguyên. Trong các
interactor có 11 lời gọi `getStatus()` và 5 lời gọi `setStatus(...)`. Không gì bắt một interactor viết thêm sau này nhớ các
câu kiểm tra đó. Kiến trúc sắp xếp *chỗ đứng* của code, không quyết định quy tắc được viết *thế nào*.

## 12. Khi nào dùng, khi nào không

| Nhìn vào | Clean đáng công khi | Nên ở lại với cách đơn giản hơn khi |
|----------|---------------------|-------------------------------------|
| Số việc người dùng làm được | Nhiều, mỗi việc có nhiều bước | Chủ yếu thêm, sửa, xem |
| Công nghệ bên ngoài | Nhiều hệ thống ngoài, có cái sẽ thay | Một database, không hệ thống ngoài nào |
| Cách gọi vào ứng dụng | Web, dòng lệnh, hàng đợi, tác vụ hẹn giờ | Chỉ có API |
| Test | Cần chạy test nghiệp vụ hàng trăm lần một ngày | Bộ test hiện tại đủ nhanh |
| Nhóm | Nhiều người, cần ranh giới do máy canh | Một hai người, sống cùng code |

Đây là kinh nghiệm, không phải luật. Không cần lấy cả bộ: bạn có thể đặt gateway cho cổng thanh toán trong một ứng dụng
N-Layer mà không thêm thứ gì khác.

### Riêng presenter

Presenter **đáng công** khi việc đổi kết quả sang thứ hiển thị đủ rắc rối để cần một class và một bài test riêng, hoặc khi use
case cần báo nhiều hơn một lần, ví dụ báo tiến độ trong lúc làm một việc dài. (Đó là ngoại lệ của thói quen "báo sau khi
commit": tiến độ không hứa là việc đã được lưu, còn kết quả cuối thì vẫn phải báo sau commit. Repo không có use case nào
như vậy.)

Nó **chỉ là hình thức** khi làm đúng một việc chép field. `GetOrderPresenter` trong repo là ví dụ: cả class chỉ để gọi
`OrderResponse.from(order)`. Trả thẳng `OrderOutput` như `addLine` thì ngắn hơn và không có gì để làm sai. Repo giữ nó để
bạn có một presenter đơn giản mà đọc.

Còn chuyện một kết quả hiển thị nhiều kiểu? Presenter làm được: thử nghiệm dòng lệnh viết thêm một presenter 28 dòng và không
sửa use case. Nhưng bản Hexagonal, nơi use case trả thẳng kết quả và mỗi adapter tự `switch`, cũng không phải sửa use case.
Vậy nhiều kiểu hiển thị là lúc presenter có đất dùng, không phải lý do bắt buộc phải có nó.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Để presenter trong field hoặc thành bean | Khách này nhận đơn của khách kia | Mỗi request một presenter |
| Gọi presenter khi transaction chưa commit | Báo thành công cho một việc sắp bị rollback | Báo sau khi commit |
| Trả entity qua boundary | Vòng ngoài sửa được đơn mà không qua use case | Trả `Output`, một bản chép |
| Thêm `@Service`, `@Transactional` vào lõi "cho tiện" | Build hỏng. Tắt kiểm tra đi thì lõi kéo theo Spring, và với `@Transactional`, test không có Spring không thử được rollback ([chương 6](06-lap-rap-va-transaction.md)) | Lắp ở `bootstrap`, transaction qua `TransactionRunner` |
| Sửa object lấy từ gateway rồi quên `save` | Thay đổi mất, không báo lỗi | Gọi `save` rõ ràng, có test đọc lại |
| Nghĩ rằng chia bốn module là quy tắc hết rải | Vẫn rải y như cũ, chỉ ở thư mục khác | Đó là việc của cách viết model, xem phần IV |

## Bài tập

Bài nào sửa code thì làm xong chạy `git restore clean`, và xoá những file bạn đã thêm.

1. **Thử phá: quên lưu khi bị từ chối.** Trong `ConfirmOrderInteractor`, xoá `orders.save(order);` ở nhánh `Declined`. Đoán
   xem so với thử phá 4 thì nhiều hay ít test đỏ hơn, rồi chạy `./gradlew -p clean/without-ddd check --continue`.
2. **Thử phá: controller gọi thẳng gateway.** Trong `OrderController`, thêm `import com.example.shop.usecases.gateway.OrderGateway;`
   và một field `@org.springframework.beans.factory.annotation.Autowired private OrderGateway gateway;`, rồi gọi
   `gateway.findByNumber(orderNumber);` ở đầu method `get`. Đoán xem ai kêu, rồi chạy lệnh ở bài 1. Ngoài hàng rào bạn đoán
   được, còn test nào đỏ, và vì sao?
3. **Vẽ lại.** Không nhìn sách, vẽ bốn vòng và chiều phụ thuộc. Rồi đặt từng class sau vào một vòng: `OrderTotals`,
   `SequenceOrderNumberGenerator`, `PageResult`, `UseCaseConfiguration`, `ErrorCode`, `PaymentDeclinedException`,
   `ConcurrentModificationException`.
4. **Thêm một use case.** Cho phép đổi địa chỉ giao hàng khi đơn còn nháp. Trước khi viết, liệt kê file phải thêm và file phải
   sửa. `OrderMapper` có nằm trong danh sách không? Sau đó làm thật, chạy `./gradlew -p clean/without-ddd check`.

## Tự kiểm tra

1. `OrderGateway` nằm trong `use-cases`, `JpaOrderGateway` nằm trong `interface-adapters`. Lúc chạy, interactor gọi vào vòng
   ngoài. Vậy Dependency Rule có bị phạm không?
2. Input boundary và output boundary khác nhau ở đâu? Mỗi cái do ai hiện thực?
3. Vì sao `ConfirmOrderInteractor` gọi presenter sau khi transaction đã xong?
4. Bỏ `orders.save(order)`: vì sao bản Clean có test đỏ, còn `n-layer` thì không?
5. Trong bốn chỗ đau của [chương 3](03-n-layer.md#11-nhược-điểm-bốn-chỗ-bắt-đầu-đau), bản này chữa được chỗ nào, chỗ nào chưa?

Đáp án: [phụ lục đáp án, chương 26](phu-luc-dap-an.md#chương-26).

## Đọc thêm

- Robert C. Martin, [The Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html),
  2012. Bài ngắn, chương này dựa vào nó.
- Robert C. Martin, *Clean Architecture*, Prentice Hall, 2017. Bản dài. Tác giả cuốn sách này không trích gì từ đó.
- Vài ý khác của Martin, như *Screaming Architecture* và *Humble Object*, có ở
  [bản ngắn về Clean Architecture](khai-niem/4-clean.md).
- [Chương 27](27-clean-co-va-khong-ddd.md): cùng kiến trúc này, nhưng quy tắc nằm trong entity.
