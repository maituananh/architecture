# Chương 29: Onion Architecture

## Mục tiêu

Đọc xong chương này, bạn:
- kể được bốn vòng của Onion và mỗi vòng giữ gì;
- đi được từ một cú bấm "Xác nhận" qua application service, repository và class JPA;
- nói được Onion giống Clean ở đâu, giống Hexagonal ở đâu;
- thấy được vì sao một vòng trong repo này gần như rỗng.

Đây là kiến trúc thứ ba. Bản đọc là [onion/without-ddd/](../onion/without-ddd/): cùng cửa hàng, cùng API, cùng 67 contract
test, 12 mục như [chương 3](03-n-layer.md), [chương 25](25-clean.md) và [chương 27](27-hexagonal.md).

## 1. Vì sao nó ra đời

Jeffrey Palermo viết loạt bài *The Onion Architecture* từ tháng 7/2008, sau Hexagonal ba năm.

Cái bệnh ông nêu cho kiến trúc chia lớp: mỗi lớp phụ thuộc lớp dưới, thường kéo cả hạ tầng theo, nên quy tắc nghiệp vụ dính
chặt vào cách truy cập dữ liệu. Cách lấy dữ liệu lại hay đổi hơn quy tắc.

Cách chữa của ông, diễn lại bằng lời: đặt **model nghiệp vụ** ở tâm, xếp các vòng quanh nó, và chỉ cho phụ thuộc hướng **vào
tâm**. Database không còn là đáy. Nó ở vòng ngoài cùng, cạnh giao diện và test. Bài của ông nhắc tới Hexagonal: cả hai cùng
tiền đề là đẩy hạ tầng ra ngoài và viết adapter cho nó.

Ông cũng nói rõ phạm vi: không hợp cho website nhỏ, hợp cho ứng dụng nghiệp vụ sống lâu hoặc có hành vi phức tạp.

## 2. Ý tưởng trong một hình

```mermaid
flowchart TB
    accTitle: Bốn vòng lồng nhau của Onion. Phụ thuộc chỉ đi từ khung ngoài vào khung trong
    subgraph V4["4. Vòng ngoài: web, database, test"]
        subgraph V3["3. Application Services: use case"]
            subgraph V2["2. Domain Services: lưu, tìm"]
                M["<b>1. Domain Model</b><br/>Order, Stock: tâm"]
            end
        end
    end
```

Hình vẽ bằng khung lồng nhau thay cho vòng tròn. Luật duy nhất: code ở khung ngoài được nhắc tên code ở khung trong, không
bao giờ ngược lại.

Tên ba vòng trong là chữ trên hình trong bài của Palermo; vòng ngoài trên hình đó ghi riêng *User Interface*,
*Infrastructure*, *Tests*. Ví dụ đời thường là củ hành: bóc lớp ngoài thì lớp trong còn nguyên,
bóc lớp trong thì lớp ngoài không còn chỗ đứng.

Một điểm khác với chia lớp: ở Onion, vòng ngoài được gọi **thẳng** vào bất cứ vòng nào bên trong, không bắt đi lần lượt.

## 3. Từ mới

| Chữ | Một câu | Trong repo |
|-----|---------|------------|
| Domain Model (vòng 1) | Object của nghiệp vụ, không biết gì về bên ngoài | `Order`, `Stock` |
| Domain Services (vòng 2) | Interface lưu, lấy và cấp mã cho object của model | `OrderRepository` |
| Application Services (vòng 3) | Điều phối các use case | `DefaultOrderApplicationService` |
| Vòng ngoài | Mọi thứ đụng công nghệ, và test | `OrderController`, `JpaOrderRepository` |
| Application Core | Ba vòng trong gộp lại: biên dịch và chạy được không cần hạ tầng | Ba module đầu |

Chữ *Domain Service* ở đây là tên **một vòng**.
[Domain Service của DDD](khai-niem/3-ddd-chien-thuat.md#t11-domain-service-luật-không-thuộc-riêng-ai) là một loại object giữ
quy tắc không thuộc về riêng object nào, học kỹ ở chương 34. Hai thứ cùng tên, khác nghĩa.

**Interface nào vào vòng 2, interface nào vào vòng 3?** Quy tắc: vòng nào cần và hiểu được nó thì vòng đó viết.

| Interface | Vòng | Vì |
|-----------|------|----|
| `OrderRepository`, `OrderNumberGenerator` | 2 | Nói hoàn toàn bằng chữ của model: lấy một đơn, cất một đơn, cấp mã đơn |
| `PaymentService`, `TransactionRunner` | 3 | Thu tiền và transaction là việc của điều phối, model không biết |
| `OrderSummaryQuery` | 3 | Trả `OrderSummary`, một dạng dữ liệu của vòng 3; vòng 2 không được nhắc tên nó |

Interface lưu đơn nằm ở vòng trong, class hiện thực nằm ở vòng ngoài. Đó là
[đảo chiều phụ thuộc](05-dao-chieu-phu-thuoc.md#1-đảo-chiều-phụ-thuộc-dependency-inversion), và Palermo nói kiến trúc này dựa
nhiều vào nó.

## 4. Cây thư mục

```text
onion/without-ddd/
├── domain-model/          19 file   vòng 1: dữ liệu và lỗi nghiệp vụ
├── domain-service/         7 file   vòng 2: repository và hai class nhỏ
├── application-service/   16 file   vòng 3: use case
├── infrastructure/        18 file   vòng ngoài: database, cổng thanh toán
├── web/                   16 file   vòng ngoài: HTTP
└── bootstrap/              3 file   chỗ lắp ráp
```

```mermaid
flowchart LR
    accTitle: Sáu module Gradle. Mũi tên nghĩa là "khai báo dùng"
    B["<b>bootstrap</b>"] --> W["web"]
    B --> I["infrastructure"]
    B --> A["application-<br/>service"]
    W --> A
    I --> A
    A --> S["domain-<br/>service"]
    S --> M["domain-<br/>model"]
```

`application-service` khai báo `domain-service` bằng `api`, và `domain-service` khai báo `domain-model` bằng `api`, nên vòng
ngoài thấy được cả ba vòng trong. Ba module đó là Application Core.

| Module | Thấy được | Không thấy được |
|--------|-----------|-----------------|
| `domain-model` | Chỉ JDK | Mọi module khác |
| `domain-service` | `domain-model` | Vòng 3 và vòng ngoài |
| `application-service` | Hai vòng trong | Vòng ngoài |
| `web` | Ba vòng trong | `infrastructure` |
| `infrastructure` | Ba vòng trong | `web` |

`web` và `infrastructure` cùng ở vòng ngoài trên hình, nhưng repo tách làm hai module để chúng không gọi tắt nhau.

[ArchitectureRulesTest](../onion/without-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) có bốn
luật. Luật đầu dùng `onionArchitecture()` có sẵn của ArchUnit:

<!-- trích: onion/without-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java -->
```java
onionArchitecture()
        .domainModels("com.example.shop.domain.model..")
        .domainServices("com.example.shop.domain.service..")
        .applicationServices("com.example.shop.application..")
        .adapter("web", "com.example.shop.web..")
        .adapter("infrastructure", "com.example.shop.infrastructure..")
        // Bootstrap lắp ráp mọi vòng, nên nó không thuộc vòng nào.
        .ignoreDependency(resideInAPackage("com.example.shop.bootstrap.."), alwaysTrue());
```

Khai `web` và `infrastructure` là hai `adapter` thì luật cũng cấm hai bên nhắc tên nhau.

Và một luật chặt hơn Onion:

<!-- trích: onion/without-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java -->
```java
/** Onion cho phép vòng ngoài thấy mọi vòng trong. Dự án này chặt hơn ở một điểm. */
@ArchTest
static final ArchRule web_does_not_call_repositories =
        noClasses()
                .that()
                .resideInAPackage("com.example.shop.web..")
                .should()
                .dependOnClassesThat()
                .haveSimpleNameEndingWith("Repository");
```

**Bắt buộc hay tuỳ chọn.** Theo các bài của Palermo, thứ bắt buộc là model ở tâm, mọi phụ thuộc hướng vào tâm, và vòng
trong khai interface cho vòng ngoài hiện thực. Số vòng trong lõi thì khác nhau tuỳ ứng dụng. Mỗi vòng một module, và tách
`web` khỏi `infrastructure`, là lựa chọn của repo.

## 5. Có những loại class nào

| Loại | Module | Đặt tên | Ai gọi nó |
|------|--------|---------|-----------|
| Controller | `web` | `...Controller` | Spring |
| Cửa vào | `application-service` | `...ApplicationService` | Controller |
| Use case, mỗi method một cái | `application-service` | `Default...ApplicationService` | Controller, qua cửa vào |
| Dữ liệu vào, ra | `application-service` | `...Command`, `...Query`, `...View` | Controller, application service |
| Việc ra ngoài không phải lưu | `application-service` | `PaymentService`, `TransactionRunner` | Application service |
| Repository | `domain-service` | `...Repository` | Application service |
| Model | `domain-model` | `Order`, `Stock` | Mọi vòng ngoài nó |
| Hiện thực | `infrastructure` | `Jpa...Repository`, `JpaOrderSummaryQuery`, `SequenceOrderNumberGenerator`, `FakePaymentService` | Application service, qua interface |
| Hiện thực `TransactionRunner` | `bootstrap` | `SpringTransactionRunner` | Application service, qua interface |
| Entity của JPA | `infrastructure` | `...JpaEntity`, `OrderMapper` | Chỉ class JPA |
| Chỗ lắp ráp | `bootstrap` | `ApplicationServiceConfiguration` | Spring |

### Đặt cạnh Hexagonal

```bash
for p in hexagonal/without-ddd onion/without-ddd; do
  echo "== $p"
  (cd $p && find . -path '*/src/main/*' -name '*.java' ! -name package-info.java |
    sed 's|^\./||; s|/src/.*||' | sort | uniq -c)
done
```

```text
== hexagonal/without-ddd
     16 adapter-in-web
      1 adapter-out-payment
     17 adapter-out-persistence
     39 application
      3 bootstrap
     19 domain
== onion/without-ddd
     16 application-service
      3 bootstrap
     19 domain-model
      7 domain-service
     18 infrastructure
     16 web
```

Domain bằng nhau, web bằng nhau, `bootstrap` bằng nhau. `infrastructure` 18 file đúng bằng hai module
`adapter-out-persistence` (17) và `adapter-out-payment` (1) cộng lại. Toàn bộ 16 file chênh lệch nằm ở phần use case:
`application` của Hexagonal 39 file, còn `domain-service` (7) cộng `application-service` (16) là 23. Lý do là **cách gom use
case**:

| Việc | Hexagonal | Onion |
|------|-----------|-------|
| Cửa vào | 11 interface `...UseCase` | 3 interface `...ApplicationService` |
| Use case | 11 class `...Service` | 3 class `Default...` |
| Interface để lõi nhờ việc | Cùng ở `application/port/out` | Chia hai vòng: lưu và tìm ở `domain-service`; thanh toán, transaction, truy vấn danh sách ở `application-service` |
| `OrderTotals`, `StockOperations` | `application/service` | `application-service` |

Gom là lựa chọn của repo để hai bản khác nhau cho dễ so. Onion không bắt gom, Hexagonal không bắt tách.

So với [Clean](25-clean.md): cả hai đều chia **bên trong** lõi thành vòng. Onion không có output boundary và presenter: use
case trả kết quả, như Hexagonal.

## 6. Thư viện

| Module | Thư viện được dùng |
|--------|--------------------|
| `domain-model`, `domain-service`, `application-service` | Chỉ JDK, canh bởi [shop.core](../build-logic/src/main/kotlin/shop.core.gradle.kts) |
| `web` | `spring-boot-starter-webmvc`, `-validation` |
| `infrastructure` | `spring-boot-starter-data-jpa`, `-flyway`, `postgresql` |
| `bootstrap` | `spring-boot-starter`, `spring-tx`; khi test: contract test, Testcontainers, ArchUnit |

## 7. Đi theo một request: xác nhận đơn

```mermaid
sequenceDiagram
    accTitle: Xác nhận đơn, khi thu được tiền. Khung xám là một transaction, ô vàng là việc application service tự làm
    actor A as An
    participant C as Order<br/>Controller
    participant S as Order<br/>Application<br/>Service
    participant I as Stock<br/>Operations
    participant P as Cổng<br/>thanh toán
    participant D as Database
    A->>C: Xác nhận
    C->>S: confirm(command)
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

Lại đúng hình của [chương 27](27-hexagonal.md#7-đi-theo-một-request-xác-nhận-đơn). Ba kiến trúc không đổi các bước.

## 8. Đọc code từng bước

### Cửa vào gom cả nhóm việc

<!-- trích: onion/without-ddd/application-service/src/main/java/com/example/shop/application/OrderApplicationService.java -->
```java
public interface OrderApplicationService {

    OrderView createOrder(CreateOrderCommand command);
    // ...
    OrderView addLine(AddOrderLineCommand command);
    // ...
    ConfirmOrderResult confirm(ConfirmOrderCommand command);
    // ...
}
```

Một interface, chín việc về đơn hàng. Controller tiêm một thứ, và thấy cả chín.

### Controller

<!-- trích: onion/without-ddd/web/src/main/java/com/example/shop/web/OrderController.java -->
```java
ConfirmOrderCommand command =
        new ConfirmOrderCommand(orderNumber, idempotencyKey, request.paymentToken());
return switch (orders.confirm(command)) {
    case Confirmed(OrderView order) -> order;
    case PaymentDeclined(String number, String reason) ->
            throw new PaymentDeclinedException(number, reason);
};
```

Ở đây `orders` là `OrderApplicationService`. Ngoài tên đó, đoạn này trùng từng chữ với
[controller của Hexagonal](27-hexagonal.md#8-đọc-code-từng-bước).

### Use case

<!-- trích: onion/without-ddd/application-service/src/main/java/com/example/shop/application/DefaultOrderApplicationService.java -->
```java
// 3. Đơn có xác nhận được không?
if (order.getStatus() != OrderStatus.DRAFT
        && order.getStatus() != OrderStatus.PAYMENT_FAILED) {
    throw new InvalidOrderStateException(
            "xác nhận", order.getOrderNumber(), order.getStatus());
}
if (order.getLines().isEmpty()) {
    throw new OrderEmptyException(order.getOrderNumber());
}

// 4. Giữ hàng trước khi thu tiền, để không thu tiền của đơn không có hàng.
stock.reserve(order);
```

Quy tắc vẫn nằm trong use case, `Order` chỉ chứa dữ liệu. **Chỗ này bản đọc cố ý lệch bản gốc:** Palermo đặt model ở tâm kèm
hành vi của nó. Repo giữ cách viết cũ để chỉ đổi kiến trúc; chương 30 mới đưa quy tắc vào model.

### Repository và class JPA

<!-- trích: onion/without-ddd/domain-service/src/main/java/com/example/shop/domain/service/OrderRepository.java -->
```java
public interface OrderRepository {

    Optional<Order> findByNumber(String orderNumber);
    // ...
    Optional<Order> findByNumberForUpdate(String orderNumber);
    // ...
    void save(Order order);
}
```

<!-- trích: onion/without-ddd/infrastructure/src/main/java/com/example/shop/infrastructure/persistence/JpaOrderRepository.java -->
```java
@Repository
class JpaOrderRepository implements OrderRepository {

    private final OrderSpringDataRepository orders;
    // ...
    @Override
    public Optional<Order> findByNumberForUpdate(String orderNumber) {
        // map() chạy sau khi đã có khoá, nên các dòng đơn được đọc lúc này mới là bản mới nhất.
        return orders.findForUpdate(orderNumber).map(OrderMapper::toDomain);
    }
    // ...
}
```

`OrderSpringDataRepository` là interface của Spring Data, chỉ class này dùng; nó không phải `OrderRepository` của vòng 2.

Phần thân giống `JpaOrderPersistenceAdapter` của Hexagonal. Khác ở tên và ở chỗ interface nằm: Hexagonal để nó cùng module
với use case, Onion để nó **sâu hơn một module**.

### Ai lắp

[ApplicationServiceConfiguration](../onion/without-ddd/bootstrap/src/main/java/com/example/shop/bootstrap/ApplicationServiceConfiguration.java)
tạo ba application service bằng `@Bean`: file 85 dòng, so với 139 dòng của bản Hexagonal.

## 9. Thử phá

Mỗi lần thử xong, chạy `git restore onion`.

### Thử 1: tâm nhìn ra ngoài

Thêm vào cuối `domain-model/build.gradle.kts`:

<!-- minh hoạ -->
```kotlin
dependencies {
    implementation(project(":onion:without-ddd:domain-service"))
}
```

```bash
./gradlew :onion:without-ddd:domain-model:compileJava
```

```text
Circular dependency between the following tasks:
:onion:without-ddd:domain-model:compileJava
+--- :onion:without-ddd:domain-model:compileJava (*)
\--- :onion:without-ddd:domain-service:compileJava
     \--- :onion:without-ddd:domain-model:compileJava (*)
```

`domain-service` đã cần `domain-model`, thêm chiều ngược lại thành vòng tròn. Tâm không thể nhìn ra ngoài, và chính Gradle
giữ chuyện đó.

### Thử 2: controller gọi thẳng repository

Thêm vào `OrderController`:

<!-- minh hoạ -->
```java
@org.springframework.beans.factory.annotation.Autowired
private com.example.shop.domain.service.OrderRepository repository;
```

```bash
./gradlew -p onion/without-ddd check --continue
```

```text
ArchitectureRulesTest > web_does_not_call_repositories FAILED
...
71 tests completed, 1 failed
```

Code biên dịch được, đúng như Onion cho phép. Chỉ luật thêm của repo chặn. Bản Hexagonal không có luật này, nên cũng việc đó
[đi qua êm](27-hexagonal.md#11-nhược-điểm).

### Thử 3: bỏ lệnh lưu đơn

Trong `DefaultOrderApplicationService`, nhánh `Approved`, xoá `orders.save(order);`.

```bash
./gradlew -p onion/without-ddd check --continue
```

```text
35 tests completed, 8 failed
...
71 tests completed, 14 failed
```

22 test đỏ, như bản Clean và Hexagonal, cùng lý do: repository trả bản chép của đơn, không gọi `save` thì không ai lưu hộ.
Con số 71 gồm 67 contract test và 4 luật kiến trúc.

## 10. Ưu điểm

| Ưu điểm | Bằng chứng | Nhờ đâu |
|---------|------------|---------|
| Bên trong lõi có chỗ cho từng thứ | Ba module: model, lưu và tìm, use case | Kiến trúc: các vòng |
| Ít file nhất trong ba bản | 79, so với 95 của Hexagonal và 100 của Clean | Repo gom use case theo nhóm |
| Lõi test được không cần Spring, database | 35 test của `application-service` chạy hết khoảng 0,3 giây | Interface ở trong, hiện thực ở ngoài |
| Đổi cách lưu không đụng lõi | Thay JPA bằng JDBC: 0 file của ba vòng trong; cả 118 test của bản này (lúc đo) qua ngay lượt đầu | Interface ở trong |
| Thêm "nhiều dòng một lần" đụng ít file | 3 sửa, 1 thêm; bản Clean, Hexagonal là 3 sửa, 4 thêm | Một class gom các việc về đơn |

Các số đổi JPA và thêm chức năng lấy từ thử nghiệm trên nhánh riêng, đủ ở
[book/data/experiments.csv](../book/data/experiments.csv).

## 11. Nhược điểm

| Nhược điểm | Bằng chứng | Nhờ đâu |
|------------|------------|---------|
| Một vòng gần rỗng mà vẫn phải nuôi | `domain-service`: 7 file, không method nào chứa quy tắc | Bản without-ddd không có hành vi để đặt vào đó |
| Class gom việc phình to | `DefaultOrderApplicationService` 298 dòng (226 dòng code), constructor 9 tham số | Gom theo nhóm |
| Ai dùng một việc cũng thấy cả nhóm | `OrderApplicationService` có chín method | Gom theo nhóm |
| Đổi một chữ trong lõi là đổi API | Controller trả thẳng `OrderView`, như bản Hexagonal | Không có DTO riêng ở `web` |
| Đổi cách lưu đụng nhiều file | Thử nghiệm JDBC: sửa, thêm, xoá 24 file, `n-layer` 19; phải bỏ một test đếm câu lệnh và một luật ArchUnit | Mỗi bảng có class riêng ở vòng ngoài |
| Vòng ngoài gọi tắt được vào repository | Thử phá 2: chỉ một luật của repo chặn | Onion cho vòng ngoài gọi thẳng mọi vòng trong |
| Thêm một loại vòng ngoài phải khai với luật | Thử nghiệm thêm dòng lệnh: `onionArchitecture` đỏ tới khi khai thêm `cli` | Luật liệt kê từng adapter |
| Nhiều hơn hẳn `n-layer` | 79 so với 39 file, sáu module | Interface, use case, tách model khỏi JPA |

### Vì sao vòng `domain-service` gần rỗng

Trong bảy file có bốn repository, một `OrderNumberGenerator`, và hai class chở dữ liệu hoặc lỗi. Không có quy tắc nào. Đúng
với phần chữ của bài gốc: vòng ngay quanh model là nơi thường thấy interface lưu và lấy object. Nhưng nếu bạn chờ thấy
"nghiệp vụ" ở đó vì cái tên, bạn sẽ không thấy.

Quy tắc về đơn hàng của bản này nằm trong use case, ở vòng 3. Vài quy tắc còn nằm ngoài cả lõi: SKU không trùng (R13) do
database và `JpaProductRepository` giữ; email đúng dạng, giá ít nhất 1 chỉ được kiểm ở `web`.

## 12. Khi nào dùng, khi nào không

| Nhìn vào | Onion đáng công khi | Cách đơn giản hơn là đủ khi |
|----------|---------------------|-----------------------------|
| Quy tắc nghiệp vụ | Nhiều, và định đặt vào model | Phần lớn là thêm, sửa, xem |
| Tuổi thọ | Sống lâu, đổi công nghệ ít nhất một lần | Công cụ dùng ngắn hạn |
| Nhóm | Muốn kiến trúc nói sẵn trong lõi có những tầng nào | Muốn tự chia trong lõi |
| Số vòng | Mỗi vòng có thứ để đặt | Vòng nào cũng chỉ chuyển tiếp |

Đây là kinh nghiệm, không phải số đo. Palermo viết rằng số vòng trong lõi khác nhau tuỳ ứng dụng. Sách này suy thêm:
một vòng không có gì để đặt thì gộp lại được.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Đặt quy tắc vào vòng 2 vì tên nó là "domain service" | Model vẫn rỗng, quy tắc đổi chỗ chứ không gom | Quy tắc của một object nằm trong object đó |
| Để annotation của JPA lên model | Tâm phụ thuộc công nghệ; build hỏng | Entity JPA riêng ở `infrastructure` |
| Đặt interface repository ở `infrastructure` | Lõi phải nhắc tên vòng ngoài: vòng phụ thuộc | Interface ở trong, hiện thực ở ngoài |
| Cho `web` khai báo `infrastructure` | Mở đường cho controller đi tắt tới database; hàng rào còn lại là class không `public` | Hai module tách nhau |
| Gom mọi thứ vào một application service | Class vài nghìn dòng | Gom theo một nhóm việc, tách khi quá to |

## Bài tập

Bài nào sửa code thì làm xong chạy `git restore onion`.

1. **Bỏ luật thêm.** Xoá luật `web_does_not_call_repositories`, giữ field ở thử phá 2. Đoán kết quả rồi chạy `check`. Theo
   đúng Onion thì như vậy có sai không?
2. **Thêm một use case.** Cho phép đổi địa chỉ giao hàng của đơn nháp. Liệt kê những file phải thêm hoặc sửa ở bản Onion, rồi
   ở bản Hexagonal. Không cần viết code.
3. **Xếp vòng.** Xếp vào đúng vòng: `Order`, `StockRepository`, `PaymentService`, `StockOperations`, `FakePaymentService`,
   `OrderView`, `ArchitectureRulesTest`.
4. **Vẽ lại.** Không nhìn sách, vẽ bốn vòng, ghi vào mỗi vòng hai class của repo, và vẽ chiều phụ thuộc.

## Tự kiểm tra

1. Bốn vòng là gì, từ tâm ra?
2. Onion giống Clean ở đâu, giống Hexagonal ở đâu? Mỗi ý một câu.
3. *Domain Services* của Onion khác Domain Service của DDD thế nào?
4. Toàn bộ 16 file chênh với Hexagonal đến từ đâu?
5. Bản đọc lệch bài gốc ở điểm nào?

Đáp án: [phụ lục đáp án, chương 29](phu-luc-dap-an.md#chương-29).

## Đọc thêm

- Jeffrey Palermo, [The Onion Architecture, phần 1](https://jeffreypalermo.com/2008/07/the-onion-architecture-part-1/), 2008,
  cùng [phần 3](https://jeffreypalermo.com/2008/08/the-onion-architecture-part-3/) về bốn nguyên tắc.
- [Bản ngắn về Onion](khai-niem/6-onion.md).
- [Chương 30](30-onion-co-va-khong-ddd.md): cùng kiến trúc này, lõi viết theo DDD.
