# Chương 27: Hexagonal Architecture (Ports và Adapters)

## Mục tiêu

Đọc xong chương này, bạn:
- nói được port khác adapter thế nào, và vì sao port nằm trong lõi;
- phân biệt được phía **gọi vào** và phía **được gọi**;
- đi được từ một cú bấm "Xác nhận" qua port vào, service, port ra và adapter trong code thật;
- chỉ ra Hexagonal bỏ bớt gì so với Clean, và không nói gì về bên trong lõi.

Đây là kiến trúc thứ hai. Bản đọc là [hexagonal/without-ddd/](../hexagonal/without-ddd/): cùng cửa hàng, cùng API, cùng 67
contract test. Chương theo đúng 12 mục của [chương 3](03-n-layer.md) và [chương 25](25-clean.md).

## 1. Vì sao nó ra đời

Alistair Cockburn viết nó thành một báo cáo ngày 4/9/2005. Tên chính trên trang đó là **Ports and Adapters**, còn
*Hexagonal Architecture* là tên gọi thêm.

Cái bệnh ông muốn chữa: quy tắc nghiệp vụ lẫn vào giao diện, và ứng dụng không chạy được nếu thiếu database. Hệ quả là không
test tự động được. Mục đích ông đặt ra, diễn lại bằng lời: ứng dụng phải được người dùng, chương trình khác, test tự động hay
script điều khiển **như nhau**, và phải phát triển, test được khi tách khỏi thiết bị và database thật.

Cách chữa bắt đầu bằng một câu hỏi khác. Chia lớp hỏi: cái này ở **trên** hay ở **dưới**? Hexagonal hỏi: cái này ở **trong**
hay ở **ngoài**? Database, vốn nằm dưới đáy trong N-Layer, ở đây chỉ là một thứ bên ngoài, ngang hàng với giao diện web.

Cockburn còn nhận xét: với hình chia lớp, người ta không coi các đường kẻ là thật, nên nghiệp vụ cứ rỉ sang lớp khác.

## 2. Ý tưởng trong một hình

```mermaid
flowchart LR
    accTitle: Port là phần của lõi, adapter đứng ngoài. Bên trái gọi vào, bên phải được gọi
    W["Adapter<br/>web"] --> IN
    T["Test"] --> IN
    subgraph H["Lõi"]
        IN(["Port<br/>vào"]) --> S["Use<br/>case"] --> OUT(["Port<br/>ra"])
    end
    OUT --> J["Adapter<br/>JPA"]
    OUT --> P["Adapter<br/>thanh toán"]
```

Mũi tên trong hình là lời gọi **lúc chạy**. Lúc biên dịch thì khác: mọi adapter đều nhắc tên lõi, còn lõi không nhắc tên
adapter nào. Lõi không biết ai đứng ở hai đầu, chỉ biết các **cửa** của mình.

Ví dụ đời thường là ổ cắm điện. Căn nhà có ổ cắm theo một chuẩn. Cắm đèn, quạt hay sạc điện thoại đều được, và người làm
tường không cần biết bạn sẽ cắm gì. Ổ cắm là **port**. Cái phích, cùng cục chuyển đổi nếu cần, là **adapter**.

Vì sao hình lục giác? Cockburn nói con số sáu **không** quan trọng: hình đó chỉ để có đủ chỗ vẽ các cửa, và để mắt người thấy
"trong, ngoài" thay vì "trên, dưới". Không ai cần có đúng sáu cổng. Theo ông, nhiều ứng dụng chỉ có hai: một phía người dùng,
một phía database.

## 3. Từ mới

*Port*, *adapter* đã gặp ở [chương 8](08-tu-vung-ba-kien-truc.md#3-cửa-vào-và-cửa-ra). Chương này dùng chúng làm tên chính.

| Chữ | Một câu | Trong repo |
|-----|---------|------------|
| Port | Interface của lõi, đặt theo một mục đích trò chuyện với bên ngoài | `ConfirmOrderUseCase`, `OrderRepository` |
| Port vào (driving, primary) | Cửa để bên ngoài nhờ lõi làm việc; lõi hiện thực | `ConfirmOrderUseCase` |
| Port ra (driven, secondary) | Cửa để lõi nhờ bên ngoài; bên ngoài hiện thực | `OrderRepository`, `PaymentPort` |
| Adapter | Class ở ngoài, dịch giữa một công nghệ và một port | `OrderController`, `JpaOrderPersistenceAdapter` |

Phân biệt hai phía bằng một câu hỏi: **ai mở lời?** Web mở lời với lõi, nên web là phía gọi vào. Lõi mở lời với database, nên
database là phía được gọi. Cockburn hay vẽ phía gọi vào bên trái, phía được gọi bên phải.

Một bài test gọi `ConfirmOrderService` cũng là một "người mở lời". Với lõi, nó không khác gì web. Đó là ý gốc của mẫu này.

## 4. Cây thư mục

```text
hexagonal/without-ddd/
├── domain/                   19 file   dữ liệu và các lỗi nghiệp vụ
├── application/              39 file   lõi: use case và port
│   ├── port/in/              11        cửa vào
│   ├── port/out/              9        cửa ra, và lỗi mà cửa ra ném
│   ├── service/              13        11 use case, thêm hai class dùng chung
│   └── view/                  5        dữ liệu trả ra khỏi lõi
├── adapter-in-web/           16 file   phía gọi vào
├── adapter-out-persistence/  17 file   phía được gọi: database
├── adapter-out-payment/       1 file   phía được gọi: cổng thanh toán
└── bootstrap/                 3 file   chỗ bật ứng dụng và lắp ráp
```

```mermaid
flowchart LR
    accTitle: Sáu module Gradle. Mũi tên nghĩa là "khai báo dùng"
    B["<b>bootstrap</b>"] --> W["adapter-<br/>in-web"]
    B --> J["adapter-out-<br/>persistence"]
    B --> P["adapter-out-<br/>payment"]
    W --> A["<b>application</b>"]
    J --> A
    P --> A
    A --> D["<b>domain</b>"]
```

`bootstrap` còn khai báo `application` để tạo các use case. `application` khai báo `domain` bằng `api`, nên các adapter cũng
thấy `domain`.

| Module | Thấy được | Không thấy được |
|--------|-----------|-----------------|
| `domain` | Chỉ JDK | Mọi module khác |
| `application` | `domain` | Mọi adapter |
| Mỗi adapter | `application`, `domain` | **Các adapter khác** |
| `bootstrap` | Tất cả | |

Dòng thứ ba là điểm đáng chú ý: ba adapter là ba module riêng, nên web không thể dùng thẳng class của database, ngay lúc biên
dịch. [ArchitectureRulesTest](../hexagonal/without-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java) có
sáu luật, trong đó ba luật "adapter đứng một mình" canh cùng chuyện đó, phòng khi ai thêm khai báo vào file build.

## 5. Có những loại class nào

| Loại | Module | Đặt tên | Ai gọi nó |
|------|--------|---------|-----------|
| Adapter phía gọi vào | `adapter-in-web` | `...Controller` | Spring |
| Port vào | `application` | `...UseCase` | Adapter phía gọi vào |
| Use case | `application` | `...Service` | Adapter, qua port vào |
| Dữ liệu vào, ra | `application` | `...Command`, `...Query`, `...View` | Adapter tạo `Command`, service tạo `View` |
| Domain | `domain` | `Order`, `Stock` | Service, adapter |
| Port ra | `application` | `...Repository`, `PaymentPort` | Service |
| Adapter phía được gọi | `adapter-out-*` | `Jpa...Adapter`, `Fake...Adapter` | Service, qua port |
| Entity của JPA | `adapter-out-persistence` | `...JpaEntity`, `OrderMapper` | Chỉ adapter JPA |
| Chỗ lắp ráp | `bootstrap` | `UseCaseConfiguration`, `SpringTransactionRunner` | Spring |

Hexagonal không quy định cách đặt tên. Những đuôi này là lựa chọn của repo.

### Đặt cạnh Clean

So hai cây thư mục bằng máy thay vì bằng trí nhớ. Đoạn lệnh dưới lấy tên mọi class của hai bản, đổi tên kiểu Clean sang kiểu
Hexagonal (`Interactor` thành `Service`, `Gateway` thành `Repository`, và cứ thế), rồi in ra chỗ lệch:

```bash
ten() {
  find $1 -path '*/src/main/*' -name '*.java' ! -name package-info.java | sed 's|.*/||; s|\.java$||' |
    sed -E 's/InputBoundary$/UseCase/; s/Interactor$/Service/
      s/^Jpa(.*)Gateway$/Jpa\1Adapter/; s/^JpaOrderAdapter$/JpaOrderPersistenceAdapter/
      s/^JpaProductAdapter$/JpaProductPersistenceAdapter/; s/^JpaStockAdapter$/JpaStockPersistenceAdapter/
      s/^JpaOrderSummaryAdapter$/JpaOrderSummaryQuery/; s/^PaymentGateway$/PaymentPort/
      s/^FakePaymentGateway$/FakePaymentAdapter/; s/^OrderSummaryGateway$/OrderSummaryQuery/
      s/^(Order|Product|Stock|PaymentAttempt)Gateway$/\1Repository/
      s/^(Order|OrderSummary|Product|Stock)Output$/\1View/; s/^OrderSummaryView$/OrderSummary/' | sort
}
echo "Chỉ có ở Clean:";     comm -23 <(ten clean/without-ddd) <(ten hexagonal/without-ddd)
echo "Chỉ có ở Hexagonal:"; comm -13 <(ten clean/without-ddd) <(ten hexagonal/without-ddd)
```

```text
Chỉ có ở Clean:
ConfirmOrderOutputBoundary
ConfirmOrderPresenter
GetOrderOutputBoundary
GetOrderPresenter
OrderResponse
Chỉ có ở Hexagonal:
```

Đổi tên xong thì Hexagonal đúng bằng Clean, bớt năm class: hai cửa trả kết quả, hai presenter, và `OrderResponse`. Vì thế có
95 file so với 100.

| Clean | Hexagonal | Quan hệ |
|-------|-----------|---------|
| `entities` | `domain` | Cùng nội dung |
| `...InputBoundary` | `...UseCase` | Đổi tên |
| `...Interactor` | `...Service` | Đổi tên |
| `...Gateway` | `...Repository`, `...Port` | Đổi tên |
| `...Output` | `...View` | Đổi tên |
| `interface-adapters` | Ba module `adapter-*` | Tách ra |
| Output boundary, presenter | | Không có: kết quả được trả về |

## 6. Thư viện

| Module | Thư viện được dùng |
|--------|--------------------|
| `domain`, `application` | Chỉ JDK, canh bởi [shop.core](../build-logic/src/main/kotlin/shop.core.gradle.kts) |
| `adapter-in-web` | `spring-boot-starter-webmvc`, `-validation` |
| `adapter-out-persistence` | `spring-boot-starter-data-jpa`, `-flyway`, `postgresql` |
| `adapter-out-payment` | `spring-boot-starter` |
| `bootstrap` | `spring-boot-starter`, `spring-tx`; khi test: contract test, Testcontainers, ArchUnit |

Mỗi adapter chỉ mang thư viện của đúng công nghệ nó dịch. Module web không có JPA trong tầm với, module database không có
Spring MVC.

## 7. Đi theo một request: xác nhận đơn

Vẫn bảy bước của [chương 3](03-n-layer.md#7-đi-theo-một-request-xác-nhận-đơn).

```mermaid
sequenceDiagram
    accTitle: Xác nhận đơn, khi thu được tiền. Khung xám là một transaction, ô vàng là việc service tự làm
    actor A as An
    participant C as Order<br/>Controller
    participant S as ConfirmOrder<br/>Service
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

Hình giống hệt hình của `n-layer`, trừ tên trên đầu cột. Khác biệt nằm ở chỗ hình không vẽ: mũi tên tới database và cổng
thanh toán giờ đi qua port.

## 8. Đọc code từng bước

### Port vào

<!-- trích: hexagonal/without-ddd/application/src/main/java/com/example/shop/application/port/in/ConfirmOrderUseCase.java -->
```java
public interface ConfirmOrderUseCase {

    ConfirmOrderResult confirm(ConfirmOrderCommand command);
    // ...
    record ConfirmOrderCommand(String orderNumber, String idempotencyKey, String paymentToken) {}
    // ...
    sealed interface ConfirmOrderResult {

        record Confirmed(OrderView order) implements ConfirmOrderResult {}

        record PaymentDeclined(String orderNumber, String reason) implements ConfirmOrderResult {}
    }
}
```

Một port nói trọn một cuộc trò chuyện: đưa gì vào (`ConfirmOrderCommand`), nhận gì ra (`ConfirmOrderResult`). Hai kết cục là
hai record của một `sealed interface`, nên bên gọi bị compiler bắt phải xử lý cả hai.

### Phía gọi vào: controller

<!-- trích: hexagonal/without-ddd/adapter-in-web/src/main/java/com/example/shop/adapter/web/OrderController.java -->
```java
ConfirmOrderCommand command =
        new ConfirmOrderCommand(orderNumber, idempotencyKey, request.paymentToken());
return switch (confirmOrder.confirm(command)) {
    case Confirmed(OrderView order) -> order;
    case PaymentDeclined(String number, String reason) ->
            throw new PaymentDeclinedException(number, reason);
};
```

Không có presenter: kết quả được **trả về**, và `switch` ngay đây dịch nó sang HTTP.

### Trong lõi: service

<!-- trích: hexagonal/without-ddd/application/src/main/java/com/example/shop/application/service/ConfirmOrderService.java -->
```java
@Override
public ConfirmOrderResult confirm(ConfirmOrderCommand command) {
    return transaction.call(() -> confirmInTransaction(command));
}
```

So với interactor của Clean, chỗ này ngắn hơn: không có "việc để làm sau". Bảy bước bên trong `confirmInTransaction` giống
[chương 25](25-clean.md#8-đọc-code-từng-bước) từng dòng, trừ tên interface và câu trả về:

<!-- trích: hexagonal/without-ddd/application/src/main/java/com/example/shop/application/service/ConfirmOrderService.java -->
```java
paymentAttempts.save(
        PaymentAttempt.approved(
                command.idempotencyKey(),
                order.getOrderNumber(),
                paymentReference));
orders.save(order);
yield new ConfirmOrderResult.Confirmed(OrderView.from(order));
```

### Port ra và adapter

<!-- trích: hexagonal/without-ddd/application/src/main/java/com/example/shop/application/port/out/OrderRepository.java -->
```java
public interface OrderRepository {

    Optional<Order> findByNumber(String orderNumber);
    // ...
    Optional<Order> findByNumberForUpdate(String orderNumber);
    // ...
    void save(Order order);
}
```

Interface này nói bằng lời của lõi: khoá đơn, lưu đơn. Không có `EntityManager`, không có `DataIntegrityViolationException`.
Những thứ đó nằm ở phía kia:

<!-- trích: hexagonal/without-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/JpaOrderPersistenceAdapter.java -->
```java
@Repository
class JpaOrderPersistenceAdapter implements OrderRepository {
    // ...
    @Override
    public Optional<Order> findByNumberForUpdate(String orderNumber) {
        // map() chạy sau khi đã có khoá, nên các dòng đơn được đọc lúc này mới là bản mới nhất.
        return orders.findForUpdate(orderNumber).map(OrderMapper::toDomain);
    }
    // ...
}
```

Class này không `public`. Ngoài package của nó, không ai gọi tên được; Spring tìm thấy nó nhờ `@Repository`.

### Dữ liệu đổi hình ở đâu

| Chặng | Dạng dữ liệu | Ai đổi |
|-------|--------------|--------|
| HTTP vào | JSON thành `ConfirmOrderRequest` | Spring |
| Qua port vào | `ConfirmOrderCommand` | Controller |
| Đọc, ghi database | `OrderJpaEntity` và `Order` | `OrderMapper` |
| Ra khỏi lõi | `Order` thành `OrderView` | Service |
| HTTP ra | `OrderView` thành JSON | Spring |

Ba hình thay vì bốn: không có `OrderResponse`, `OrderView` đi thẳng ra JSON.

### Ai lắp

[UseCaseConfiguration](../hexagonal/without-ddd/bootstrap/src/main/java/com/example/shop/bootstrap/UseCaseConfiguration.java)
tạo từng service bằng `@Bean`, giống hệt cách của bản Clean.

## 9. Thử phá

Mỗi lần thử xong, chạy `git restore hexagonal`. Kết quả đã rút gọn đường dẫn.

### Thử 1: lõi dùng thẳng một adapter

Thêm vào đầu `Order.java` của `domain`:

<!-- minh hoạ -->
```java
import com.example.shop.adapter.payment.FakePaymentAdapter;
```

```bash
./gradlew :hexagonal:without-ddd:domain:compileJava
```

```text
domain/src/main/java/com/example/shop/domain/Order.java:3: error: package com.example.shop.adapter.payment does not exist
```

Cố nối thêm vào cuối `domain/build.gradle.kts`:

<!-- minh hoạ -->
```kotlin
dependencies {
    implementation(project(":hexagonal:without-ddd:adapter-out-payment"))
}
```

```bash
./gradlew :hexagonal:without-ddd:domain:compileJava
```

```text
Circular dependency between the following tasks:
:hexagonal:without-ddd:adapter-out-payment:compileJava
+--- :hexagonal:without-ddd:application:compileJava
|    \--- :hexagonal:without-ddd:domain:compileJava
|         \--- :hexagonal:without-ddd:adapter-out-payment:compileJava (*)
\--- :hexagonal:without-ddd:domain:compileJava (*)
```

### Thử 2: web dùng entity của JPA

"Trả luôn entity cho nhanh." Trong `OrderController`:

<!-- minh hoạ -->
```java
import com.example.shop.adapter.persistence.OrderJpaEntity;
```

```bash
./gradlew :hexagonal:without-ddd:adapter-in-web:compileJava
```

```text
OrderController.java:30: error: package com.example.shop.adapter.persistence does not exist
```

Vẫn cố: thêm `implementation(project(":hexagonal:without-ddd:adapter-out-persistence"))` vào file build của web. Chạy lại:

```bash
./gradlew :hexagonal:without-ddd:adapter-in-web:compileJava
```

```text
OrderController.java:30: error: OrderJpaEntity is not public in
com.example.shop.adapter.persistence; cannot be accessed from outside package
```

Hai lớp chặn: module, rồi tới việc class không `public`.

### Thử 3: bỏ lệnh lưu đơn

Trong `ConfirmOrderService`, nhánh `Approved`, xoá `orders.save(order);`.

```bash
./gradlew -p hexagonal/without-ddd check --continue
```

```text
35 tests completed, 8 failed
...
73 tests completed, 14 failed
```

22 test đỏ, đúng con số của [bản Clean](25-clean.md#thử-4-bỏ-lệnh-lưu-đơn), và cùng lý do: port ra trả bản chép, không ai lưu
hộ.

## 10. Ưu điểm

| Ưu điểm | Bằng chứng | Nhờ đâu |
|---------|------------|---------|
| Lõi chạy và test được không cần Spring, database | 35 test của `application` chạy hết khoảng 0,3 giây | Port ra, lõi chỉ JDK |
| Đổi cách lưu không đụng lõi | Thay JPA bằng JDBC: 0 file của `domain`, `application`; 120 test qua ngay lượt đầu | Port ra |
| Thêm kênh gọi vào là thêm một adapter | Thêm dòng lệnh: một module `adapter-in-cli` mới, 0 file lõi | Port vào |
| Phụ thuộc sai chiều không biên dịch được, kể cả giữa hai adapter | Thử phá 1 và 2 | Kiến trúc, cộng mỗi adapter một module |
| Ít hơn Clean năm class | Mục 5 | Trả kết quả thay vì đẩy qua presenter |
| Hai phía được gọi tên rõ | `adapter-in-*`, `adapter-out-*`, `port/in`, `port/out` | Cách đặt tên theo mẫu |

Hai con số đổi JPA và thêm dòng lệnh lấy từ thử nghiệm trên nhánh riêng, số đầy đủ ở
[book/data/experiments.csv](../book/data/experiments.csv).

## 11. Nhược điểm

| Nhược điểm | Bằng chứng | Nhờ đâu |
|------------|------------|---------|
| Nhiều file | 95 so với 39 của `n-layer` | Port, service, hai bộ class cho đơn hàng |
| Đọc một luồng phải nhảy qua nhiều file | Xác nhận đơn: controller, port vào, service, port ra, adapter, mapper | Lớp gián tiếp |
| Phải chép dữ liệu giữa các hình | `OrderMapper` viết tay 95 dòng | Tách domain khỏi JPA |
| Nhiều interface chỉ có một bản | 11 port vào, mỗi cái đúng một service | Theo cách đặt tên của repo |
| Đổi một chữ trong lõi là đổi API | Đổi `total` thành `totalAmount` trong `OrderView`: web vẫn biên dịch, 6 contract test đỏ | Bỏ DTO riêng của web |
| Đổi công nghệ đụng nhiều file hơn | Thử nghiệm JDBC: sửa, thêm, xoá 24 file, `n-layer` 19; không file nào thuộc lõi | Mỗi bảng có class riêng ở adapter |
| Phải tự lo transaction và lắp ráp | `TransactionRunner`, `SpringTransactionRunner`, `UseCaseConfiguration` 139 dòng | Lõi không dính Spring |

### Cái Hexagonal không nói

Bài của Cockburn nói rất kỹ về đường biên giữa trong và ngoài, và **không nói bên trong chia thế nào**. Không có vòng, không
có lớp, không có chỗ quy định cho quy tắc nghiệp vụ.

Đó là tự do: một lõi nhỏ thì để hai thư mục là đủ. Đó cũng là chỗ lúng túng. Ở bản này, `service/` là 13 class nằm phẳng cạnh
nhau, `Order` chỉ chứa dữ liệu, và trong các service có 11 lời gọi `getStatus()`, 5 lời gọi `setStatus(...)`. Chỗ đau 3 của
[chương 3](03-n-layer.md#chỗ-đau-3-một-quy-tắc-nằm-rải-ở-nhiều-method) còn nguyên. Chương 28 xem DDD trả lời câu "bên trong
chia thế nào" ra sao.

## 12. Khi nào dùng, khi nào không

| Nhìn vào | Hexagonal đáng công khi | Cách đơn giản hơn là đủ khi |
|----------|-------------------------|-----------------------------|
| Hệ thống bên ngoài | Nhiều, hay đổi, khó dựng khi test | Một database, không gì khác |
| Cách gọi vào | Web, dòng lệnh, hàng đợi, tác vụ hẹn giờ | Chỉ có API |
| Test | Cần thử nghiệp vụ mà không bật hạ tầng | Bộ test hiện tại đủ nhanh |
| Bên trong lõi | Nhóm đã có cách chia riêng, hoặc làm DDD | Cần kiến trúc chỉ cho từng bước phải đặt đâu |

Đây là kinh nghiệm, không phải số đo. Bạn cũng có thể lấy một phần: đặt một port cho đúng cái hệ thống ngoài đang làm khó
việc test.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Cố cho đủ sáu cổng | Interface không ai cần | Con số sáu không có nghĩa; mỗi port là một mục đích |
| Port ra chép y interface của Spring Data | Lõi vẫn nói tiếng database | Đặt method theo việc lõi cần: `findByNumberForUpdate` |
| Để annotation của JPA trên class của `domain` | Lõi phụ thuộc công nghệ; build hỏng | Entity JPA riêng ở adapter |
| Adapter gọi thẳng adapter khác | Hai công nghệ dính nhau | Đi qua lõi |
| Đặt quy tắc vào controller vì "nó chỉ kiểm dữ liệu" | Kênh gọi vào khác không có quy tắc đó | Quy tắc nghiệp vụ nằm sau port vào |
| Tin rằng có port là có test | Fake sai thì test xanh, chạy thật vẫn hỏng | Test cả adapter với database thật |

## Bài tập

Bài nào sửa code thì làm xong chạy `git restore hexagonal`, và xoá những file bạn đã thêm.

1. **Hai adapter cho một port.** Trong `adapter-out-payment`, thêm `AlwaysDeclinesPaymentAdapter`, một `@Component` hiện thực
   `PaymentPort` và luôn trả `Declined`. Đoán xem chuyện gì xảy ra, rồi chạy `./gradlew -p hexagonal/without-ddd check --continue`.
   Sửa sao cho adapter mới chỉ dùng khi bật một profile.
2. **Đổi một chữ trong lõi.** Đổi `long total` thành `long totalAmount` trong `OrderView`. Đoán: module nào không biên dịch,
   test nào đỏ? Chạy lệnh ở bài 1. Muốn đổi tên trong lõi mà API giữ nguyên thì làm gì?
3. **Phía nào?** Xếp vào "gọi vào" hay "được gọi": `OrderController`, `JpaOrderPersistenceAdapter`, `FakePaymentAdapter`,
   `SpringTransactionRunner`, `InMemoryOrderRepository` trong test, và một test gọi thẳng `ConfirmOrderService`.
4. **Vẽ lại.** Không nhìn sách, vẽ lõi, ít nhất hai port vào, hai port ra, và adapter cắm vào chúng. Vẽ mũi tên "nhắc tên"
   chứ không phải mũi tên chạy.

## Tự kiểm tra

1. Port khác adapter thế nào?
2. Vì sao port ra nằm trong lõi mà không nằm cạnh adapter hiện thực nó?
3. Phía gọi vào khác phía được gọi ở đâu? Ai hiện thực port ở mỗi phía?
4. So với bản Clean, bản này bỏ bớt gì?
5. Hexagonal không trả lời câu hỏi nào mà bạn vẫn phải trả lời?

Đáp án: [phụ lục đáp án, chương 27](phu-luc-dap-an.md#chương-27).

## Đọc thêm

- Alistair Cockburn, [Hexagonal Architecture](https://alistair.cockburn.us/hexagonal-architecture/), 2005. Bản gốc, đáng đọc
  đoạn về hình lục giác và phía trái, phải.
- [Bản ngắn về Hexagonal](khai-niem/2-hexagonal.md).
- Chương 28 đang được viết: cùng kiến trúc này, lõi viết theo DDD.
