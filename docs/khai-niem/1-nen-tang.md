# Nền tảng: vì sao code khó sửa

Trước khi có Clean, Hexagonal, Onion hay DDD, người viết phần mềm đã có một số ý tưởng để code dễ sửa hơn. Ba kiến trúc
chỉ là ba cách sắp xếp những ý tưởng đó. Hiểu chúng rồi thì phần sau chỉ còn là học tên gọi.

Phần này kể theo một yêu cầu có thật ở mọi dự án: **"Tháng sau mình đổi cổng thanh toán nhé."** Ta bắt đầu từ bản
N-Layer, xem nó đau ở đâu, rồi chữa từng chỗ.

```mermaid
flowchart TD
    accTitle: Con đường của phần này
    A["Vì sao sửa một chỗ hỏng mười chỗ? <b>Coupling, cohesion</b> (N1 đến N3)"]
    B["Ai nên biết ai? <b>Dependency Rule</b> (N4)"]
    C["Làm sao đảo chiều? <b>Dependency Inversion</b> (N5)"]
    D["Ai đưa đồ thật vào? <b>Injection, Composition Root</b> (N6, N7)"]
    E["Che gì, đưa gì qua ranh giới? <b>Đóng gói, DTO</b> (N8, N9)"]
    F["Nghiệp vụ viết kiểu gì, test ra sao? <b>Transaction Script, test double</b> (N10, N11)"]
    A --> B --> C --> D --> E --> F
```

---

## N1. Coupling và Cohesion: vì sao sửa một chỗ hỏng mười chỗ

**Chuyện hỏng.** Đây là phần đầu của `OrderService` trong bản N-Layer:

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
    private final OrderJpaRepository orders;
    private final ProductJpaRepository products;
    private final PaymentAttemptJpaRepository paymentAttempts;
    private final InventoryService inventoryService;
    private final FakePaymentClient paymentClient;
```

`FakePaymentClient` là một class cụ thể. Đổi sang cổng thanh toán khác thì phải mở `OrderService` ra sửa, trong khi luật
của đơn hàng không đổi một chữ nào. Sửa xong phải test lại cả tạo đơn, huỷ đơn, xuất giao, vì tất cả ở chung một file.

**Là gì.** Hai từ để nói về nỗi đau đó:

- **Coupling** (độ dính): phần này phải biết bao nhiêu về phần kia. Biết càng nhiều, sửa bên kia càng dễ hỏng bên này.
- **Cohesion** (độ gắn kết): những thứ nằm chung một chỗ có thật sự thuộc về nhau không.

Mục tiêu: **ít dính với bên ngoài, gắn chặt ở bên trong.** Giống ổ điện: quạt không cần biết nhà máy nào phát điện (ít
dính). Ngược lại là ngăn kéo "đồ linh tinh", pin nằm cạnh hoá đơn chỉ vì không biết để đâu (gắn kết kém).

**Phép thử nhanh.** Lấy một yêu cầu thay đổi, đếm số file phải sửa. Nhiều file ở nhiều nơi là dính. Một file mà yêu cầu
nào cũng phải sửa nó là gắn kết kém.

**Lỗi hay gặp.** Chia nhỏ class rồi tưởng đã giảm dính. Mười class nhỏ gọi nhau thành vòng còn khó sửa hơn một class to.

## N2. Separation of Concerns: mỗi phần lo một việc

Cách đầu tiên để bớt dính là **tách mối bận tâm** (*Separation of Concerns*): mỗi phần code chỉ lo một loại việc.

N-Layer đã làm điều này: controller lo HTTP, service lo nghiệp vụ, repository lo database. Giống nhà hàng có người ghi
món, người nấu, người thu tiền.

Nhưng tách không kỹ thì việc này vẫn rỉ sang việc kia:

<!-- minh hoạ -->
```java
// minh hoạ: service đang nói tiếng của HTTP
public ResponseEntity<?> confirm(String orderNumber) {
    if (cardDeclined) {
        return ResponseEntity.status(402).build();
    }
```

Ngày mai muốn xác nhận đơn từ một công cụ dòng lệnh thì số 402 vô nghĩa. Trong cả bảy bản của repo, việc đổi "thẻ bị từ
chối" thành số 402 nằm ở phần web. Phần nghiệp vụ không biết số đó là gì.

## N3. SOLID: năm lời khuyên viết class

Tách thế nào là vừa? Robert C. Martin gom năm nguyên tắc, lấy chữ đầu thành **SOLID**. Đừng học thuộc, hãy xem mỗi chữ
chặn một nỗi đau nào:

| Chữ | Nói đơn giản | Vi phạm thì đau thế nào |
|-----|--------------|--------------------------|
| **S**ingle Responsibility | Một class chỉ có một nhóm người yêu cầu sửa nó | Kế toán, kho, marketing cùng đòi sửa `OrderService` |
| **O**pen/Closed | Thêm tính năng bằng cách thêm code, ít sửa code cũ | Mỗi mã giảm giá mới lại thêm một `case` vào `switch` dài |
| **L**iskov Substitution | Thay bản này bằng bản khác thì người gọi vẫn đúng | Cổng thanh toán mới có `refund` nhưng lặng lẽ không làm gì |
| **I**nterface Segregation | Đừng bắt người dùng nhận những method họ không cần | Một `ShopService` 40 method, ai cũng phải giả lập cả 40 khi test |
| **D**ependency Inversion | Nghiệp vụ không phụ thuộc công nghệ | Đổi cổng thanh toán phải sửa `OrderService` |

Chữ **D** chính là nỗi đau ở N1, và là chữ mà cả ba kiến trúc đều xoay quanh. Hai mục sau nói riêng về nó.

**Lỗi hay gặp.** Hiểu S là "mỗi class một method". Một nhóm người có thể cần nhiều method.

## N4. Dependency Rule: ai được phép biết ai

**Là gì.** A **phụ thuộc** B khi code của A nhắc tên B: `import`, kiểu tham số, `new`. Ở N1, `OrderService` phụ thuộc
`FakePaymentClient`. Nghiệp vụ (thứ ít đổi, quan trọng nhất) đang chạy theo công nghệ (thứ hay đổi nhất).

**Dependency Rule** (quy tắc phụ thuộc) nói ngược lại: **công nghệ được biết nghiệp vụ, nghiệp vụ không được biết công
nghệ.** Vẽ nghiệp vụ ở giữa thì mọi mũi tên đi vào trong.

```mermaid
flowchart LR
    accTitle: Mọi mũi tên phụ thuộc đi vào nghiệp vụ. Xanh lá là nghiệp vụ, trắng là công nghệ
    Web["Web: controller, JSON"] --> Core["<b>Nghiệp vụ</b><br/>đơn hàng, tồn kho"]
    DB["Database: JPA, SQL"] --> Core
    Pay["Cổng thanh toán"] --> Core
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    class Core loi
    class Web,DB,Pay ngoai
```

Giống luật cờ vua: chơi trên bàn gỗ hay trên điện thoại thì luật vẫn thế. Điện thoại phải biết luật cờ, luật cờ không
biết điện thoại là gì.

**Trong repo** quy tắc này do máy giữ, không dựa vào lời hứa. Mỗi project (trừ N-Layer) chia thành nhiều **module**: mỗi
module là một thư mục Gradle build riêng, và khai báo rõ nó được thấy module nào. Module nghiệp vụ không khai báo gì cả:

<!-- trích: clean/with-ddd/entities/build.gradle.kts -->
```kotlin
// Vòng trong cùng: entity và các lỗi nghiệp vụ. Không phụ thuộc vòng nào.
plugins {
    id("shop.core")
}
```

Viết `import org.springframework...` trong module này thì không biên dịch được, vì nó không có thư viện Spring. Ai thêm
Spring vào khai báo thì `shop.core` làm build dừng lại.

**Được gì, mất gì**

- **Được:** đổi công nghệ không đụng nghiệp vụ, và máy canh giúp.
- **Mất:** nghiệp vụ muốn dùng thư viện nào cũng phải cân nhắc.

**Nhưng khoan.** Lúc chạy, xác nhận đơn **phải gọi** cổng thanh toán. Làm sao gọi được thứ mình không được biết?

## N5. Dependency Inversion: đảo chiều mũi tên

**Trước.** `OrderService` gọi thẳng `FakePaymentClient`. Mũi tên đi từ nghiệp vụ ra công nghệ.

**Là gì.** **Dependency Inversion** (đảo chiều phụ thuộc) có hai bước. Một, **bên cần dùng** viết ra một interface nói
điều mình cần. Hai, **bên cung cấp** phải làm theo interface đó.

Giống công ty ra mẫu hợp đồng: nhà cung cấp nào muốn bán hàng thì ký theo mẫu của công ty, không phải ngược lại.

**Sau.** Nghiệp vụ nói mình cần gì, bằng lời của mình:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/gateway/PaymentGateway.java -->
```java
public interface PaymentGateway {
    // ...
    ChargeResult charge(String idempotencyKey, long amount, String paymentToken);
    // ...
    void refund(String paymentReference, long amount);
```

Công nghệ làm theo:

<!-- trích: clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/payment/FakePaymentGateway.java -->
```java
class FakePaymentGateway implements PaymentGateway {
```

Use case chỉ còn biết interface:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/ConfirmOrderInteractor.java -->
```java
    private final PaymentGateway payment;
```

```mermaid
flowchart BT
    accTitle: Interface nằm về phía nghiệp vụ, nên mũi tên từ công nghệ đi vào
    subgraph N["Module công nghệ"]
        F["FakePaymentGateway"]
        L["Cổng mới của tháng sau"]
    end
    subgraph T["Module nghiệp vụ"]
        S["ConfirmOrderInteractor"]
        P(["<b>PaymentGateway</b>: interface"])
    end
    S --> P
    F -- "hiện thực" --> P
    L -- "hiện thực" --> P
```

"Tháng sau đổi cổng thanh toán" giờ nghĩa là viết **thêm một class** ở module công nghệ. Không sửa `ConfirmOrderInteractor`.

**Chi tiết quyết định: interface nằm ở đâu.** Đặt `PaymentGateway` cạnh `FakePaymentGateway` ở module công nghệ thì vẫn có
interface, nhưng nghiệp vụ vẫn phải `import` từ module công nghệ. Mũi tên **chưa** đảo.

**Lỗi hay gặp.**

- Interface chép nguyên API của hãng: `sendStripeRequest(StripeParams p)`. Đổi hãng vẫn phải sửa nghiệp vụ.
- Class nào cũng tạo interface. Chỉ cần ở ranh giới giữa nghiệp vụ và công nghệ.

**Được gì, mất gì**

- **Được:** đổi hạ tầng không sửa nghiệp vụ, và test được mà không cần hạ tầng thật (N11).
- **Mất:** thêm một interface, và bấm "đi tới định nghĩa" trong IDE thì tới interface chứ không tới code thật.

## N6. Dependency Injection: ai đưa đồ thật vào

`ConfirmOrderInteractor` chỉ biết interface `PaymentGateway`. Vậy object thật ở đâu ra?

**Là gì.** **Dependency Injection** (DI): object **nhận** thứ nó cần từ bên ngoài, thường qua constructor, không tự tạo.
Giống đầu bếp được giao nguyên liệu, không tự đi chợ.

<!-- minh hoạ -->
```java
// minh hoạ: tự tạo, nên dính chặt vào class cụ thể. Có interface cũng như không
private final PaymentGateway payment = new FakePaymentGateway();
```

Bạn đã dùng DI mỗi ngày với Spring. Có ba từ hay bị lẫn:

| Từ | Trả lời câu hỏi |
|----|-----------------|
| Dependency **Inversion** (N5) | Interface thuộc về ai? |
| Dependency **Injection** (N6) | Object thật đến tay bằng cách nào? |
| **Inversion of Control** | Ai gọi ai? Khung (Spring) gọi code của bạn, thay vì bạn gọi nó. Để Spring đưa đồ vào là một dạng của nó |

**Đừng nhầm** với **Service Locator**: giữa chừng nghiệp vụ tự hỏi `applicationContext.getBean(PaymentGateway.class)`. Nhìn
constructor không còn biết class này cần gì, muốn test thì phải dựng cả kho object.

## N7. Composition Root: một chỗ lắp tất cả

Mọi class đều chờ người khác đưa đồ vào. Phải có một nơi thật sự `new` chúng ra.

**Là gì.** **Composition Root** là một chỗ duy nhất, ở ngoài cùng, tạo các object và nối chúng lại. Giống xưởng lắp ráp
xe: nhà máy lốp không biết nhà máy đèn, chỉ xưởng lắp biết cả hai.

Trong bản N-Layer bạn không thấy nó, vì `@Service` trên từng class để Spring tự lắp. Nhưng module nghiệp vụ ở N4 không có
Spring nên không gắn `@Service` được. Việc lắp chuyển ra module `bootstrap`:

<!-- trích: clean/with-ddd/bootstrap/src/main/java/com/example/shop/bootstrap/UseCaseConfiguration.java -->
```java
    @Bean
    ConfirmOrderInputBoundary confirmOrder(
            OrderGateway orders,
            PaymentAttemptGateway attempts,
            InventoryApi inventory,
            PaymentGateway payment,
            TransactionRunner transaction) {
        return new ConfirmOrderInteractor(orders, attempts, inventory, payment, transaction);
    }
```

Đọc method này là biết xác nhận đơn cần đúng năm thứ gì. Còn `FakePaymentGateway` thì ở module công nghệ, có Spring, nên
vẫn dùng `@Component` và Spring tự tìm thấy.

**Được gì, mất gì**

- **Được:** nghiệp vụ không dính Spring, và có một nơi nhìn thấy cả hệ thống.
- **Mất:** mỗi use case mới phải thêm vài dòng ở đây, quên thì ứng dụng không khởi động.

## N8. Encapsulation: giấu bên trong, mở vài cửa an toàn

Đã biết ai được thấy ai. Giờ tới câu hỏi: thấy được **bao nhiêu**?

**Là gì.** **Encapsulation** (đóng gói) là giấu dữ liệu và quyết định bên trong, chỉ mở ra những thao tác an toàn. Giống máy
ATM: bạn rút tiền được, không tự sửa số dư được.

Java cho sẵn công cụ mà ít người dùng hết: **bỏ chữ `public`**. Trong repo, các class nói chuyện với database không có
`public`, nên ngoài package của chúng không ai gọi được, kể cả lỡ tay:

<!-- trích: clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/JpaOrderGateway.java -->
```java
class JpaOrderGateway implements OrderGateway {
```

**Phép thử.** Tôi đổi cách làm bên trong class này thì có ai phải sửa theo không? Có là đang hở.

Một class đầy getter và setter thì gần như không đóng gói gì, vì ai cũng sửa được mọi thứ. Đó là điểm yếu lớn nhất của bản
N-Layer, và là lý do có phần DDD chiến thuật (T1).

## N9. DTO và Mapping: chở dữ liệu qua ranh giới

Giấu bên trong rồi thì đưa gì ra ngoài?

**Chuyện hỏng.** Controller trả thẳng class gắn `@Entity` ra JSON. Tuần sau thêm cột `internalNote` để nhân viên ghi chú
về khách. Khách mở app ra đọc được hết.

**Là gì.** **DTO** (*Data Transfer Object*) là object chỉ để **chở dữ liệu** qua một ranh giới, không có luật nào. Việc chép
từ hình dạng này sang hình dạng khác gọi là **mapping**. Giống tờ khai hải quan: chép lại thông tin kiện hàng theo mẫu của
hải quan, không đưa cả kiện hàng cho họ giữ.

Một đơn hàng ở bản Clean có ba hình dạng, mỗi hình dạng cho một người dùng:

| Hình dạng | Cho ai | Thay đổi khi |
|-----------|--------|--------------|
| `Order` | Nghiệp vụ | Luật đổi |
| `OrderJpaEntity` | Database | Bảng đổi |
| `OrderOutput` | Người gọi use case | Thông tin cần đưa ra đổi |

**Được gì, mất gì**

- **Được:** trong và ngoài đổi độc lập.
- **Mất:** nhiều class na ná nhau, và chép tay thì dễ sót trường.

Ở chỗ hiếm khi đổi, dùng chung một class cũng được. Repo làm vậy ở vài chỗ: `OrderController` của bản Clean trả thẳng
`OrderOutput` cho phần lớn thao tác.

## N10. Transaction Script: kiểu viết nghiệp vụ quen thuộc nhất

Đến đây công nghệ đã ở ngoài. Bên trong, nghiệp vụ viết kiểu gì?

**Là gì.** **Transaction Script** là viết mỗi thao tác thành một method chạy từ trên xuống như một kịch bản: đọc, kiểm tra,
sửa, lưu. Dữ liệu để riêng trong class chỉ có getter, setter. Tên này của Martin Fowler. Đây là cách hầu hết mọi người viết
service:

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
    public OrderResponse ship(String orderNumber) {
        Order order = findOrderForUpdate(orderNumber);
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw invalidState(order, "xuất giao");
        }
        inventoryService.deduct(quantityBySku(order));
        order.setStatus(OrderStatus.SHIPPED);
        return save(order);
    }
```

**Được gì, mất gì**

- **Được:** thẳng, dễ đọc, dễ bắt đầu. Hợp với báo cáo, nhập file, CRUD.
- **Mất:** khi luật nhiều lên, cùng một câu `if` phải chép sang nhiều kịch bản, quên một chỗ là lỗi.

**Điều quan trọng nhất của mục này:** đổi kiến trúc **không** làm Transaction Script biến mất. Ba bản `without-ddd` trong
repo có đủ module, interface, đảo chiều, mà bên trong vẫn là Transaction Script. Kiến trúc trả lời "code đặt ở đâu". Muốn
đổi cách viết luật thì cần phần DDD chiến thuật.

## N11. Test double: thử nghiệp vụ mà không cần đồ thật

Phần thưởng của mọi công sức trên: test xác nhận đơn không cần PostgreSQL, không cần Docker, không cần cổng thanh
toán. Nhờ interface ở N5, ta đưa đồ giả vào.

**Là gì.** **Test double** là object đóng thế cho đồ thật khi test. Có năm loại hay bị gọi chung là "mock":

| Loại | Làm gì | Ví dụ |
|------|--------|-------|
| **Dummy** | Chỉ để cho đủ tham số, không ai dùng tới | `null` cho một phụ thuộc không liên quan |
| **Stub** | Trả câu trả lời dặn trước | Cổng thanh toán luôn trả "từ chối" |
| **Fake** | Làm thật nhưng đơn giản | Kho đơn hàng bằng `Map` trong bộ nhớ |
| **Spy** | Ghi lại nó đã bị gọi thế nào | Bộ gửi email nhớ các thư đã gửi |
| **Mock** | Dặn trước nó phải bị gọi thế nào, sai thì test hỏng | `verify(...)` của Mockito |

Một object có thể đóng hai vai. Cổng thanh toán giả của repo vừa là stub (trả lời đúng như dặn) vừa là spy (nhớ số tiền đã
thu):

<!-- trích: clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/fake/ScriptedPayment.java -->
```java
public class ScriptedPayment implements PaymentGateway {

    public final List<Long> chargedAmounts = new ArrayList<>();
    // ...
    private ChargeResult nextResult = new ChargeResult.Approved("PAY-1");
    // ...
    public void willDecline() {
        nextResult = new ChargeResult.Declined("Thẻ bị từ chối.");
    }
    // ...
    public ChargeResult charge(String idempotencyKey, long amount, String paymentToken) {
        failIfUnavailable();
        chargedAmounts.add(amount);
        return nextResult;
    }
```

**Mất gì.** Đồ giả sai thì test xanh mà chạy thật vẫn hỏng. Vì vậy repo vẫn có 67 contract test chạy với PostgreSQL thật.

---

## Nhìn lại

| Nỗi đau | Cách chữa |
|---------|-----------|
| Đổi cổng thanh toán phải sửa nghiệp vụ | Nghiệp vụ viết interface, công nghệ làm theo (N5) |
| Không ai cản được việc `import` bừa | Chia module, để máy canh (N4) |
| Không biết hệ thống lắp ra sao | Một chỗ lắp duy nhất (N7) |
| Đổi bảng là hỏng API | Mỗi ranh giới một hình dạng dữ liệu (N9) |
| Luật nằm rải rác, chép qua chép lại | **Chưa chữa được** (N10) |

Dòng cuối là việc của DDD. Hai phần tiếp theo nói về nó, trước khi quay lại ba kiến trúc.
