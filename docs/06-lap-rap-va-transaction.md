# Chương 6: Lắp ráp và transaction

## Mục tiêu

Đọc xong chương này, bạn:
- chỉ ra được nơi lắp ráp của một ứng dụng, và đọc nó để biết class nào được nối với class nào;
- nói được vì sao sách tạo object bằng `@Bean` thay vì `@Service`, và khi nào bạn nên làm ngược lại;
- kể được khi xác nhận đơn, việc nào rollback trả lại được, việc nào không;
- chọn được chỗ mở transaction trong ba cách, và biết cái giá của từng cách.

Chương 5 đưa phần nghiệp vụ ra một module riêng, không có Spring. Mũi tên đã đúng chiều, nhưng ta vừa mất hai thứ quen thuộc.
Trước đây `OrderService` có `@Service` để Spring tạo nó, và có `@Transactional` để database gom các thao tác lại. Giờ module
đó không được nhắc tên Spring nữa, nên cả hai đều biến mất.

Chương này trả lại hai thứ đó bằng cách khác:

| Câu hỏi | Khái niệm | Mục |
|---------|-----------|-----|
| Không có `@Service` thì ai tạo object? | Composition Root | 1 |
| Để `@Service` trong nghiệp vụ thì có sao không? | `@Bean` hay `@Service` | 2 |
| Transaction làm được gì, và không làm được gì? | Transaction và rollback | 3 |
| Không có `@Transactional` thì ai mở transaction? | Ba cách đặt transaction | 4 |

Hai tên gọi dùng suốt chương. **Module lõi** là module chỉ chứa nghiệp vụ, như `use-cases` của bản Clean. **Module lắp ráp** là
module có `main`, tên trong repo là `bootstrap`. Nó là module duy nhất nhìn thấy mọi module khác.

## 1. Một chỗ lắp tất cả (Composition Root)
<!-- khái niệm: Composition Root -->

### Chuyện hỏng

Bạn vừa viết xong class xem đơn hàng `GetOrderInteractor` trong module lõi. Constructor nói rõ nó cần gì, đúng như chương 5
dạy. Biên dịch xanh. Chạy ứng dụng thì:

```text
APPLICATION FAILED TO START

Parameter 7 of constructor in com.example.shop.adapters.web.OrderController required a bean
of type 'com.example.shop.usecases.boundary.GetOrderInputBoundary' that could not be found.
```

Hai cái tên hơi giống nhau, nên phân biệt trước: `...InputBoundary` là interface mà controller gọi, `...Interactor` là class
làm việc đó. Lỗi trên nói rằng không tìm thấy object nào hiện thực `GetOrderInputBoundary`.

Không class nào sai cả. `OrderController` chờ người đưa đồ. `GetOrderInteractor` cũng chờ người đưa đồ. Ai cũng chờ, và không có
ai đi lắp.

Cách chữa nghĩ ra đầu tiên là để controller tự lắp:

<!-- minh hoạ -->
```java
private final GetOrderInputBoundary getOrder =
        new GetOrderInteractor(new JpaOrderGateway(...), new SpringTransactionRunner(...));
```

Chạy được, nhưng giờ class lo việc web phải biết đơn được lưu bằng JPA. Mỗi controller tự lắp một ít, thì đổi cách lưu là đi
sửa mọi controller.

### Vì sao nó ra đời

Mark Seemann viết sách về Dependency Injection cho .NET. Ông để ý rằng ai hiểu cách nhận đồ qua constructor rồi cũng hỏi
tiếp một câu: vậy *lắp ở đâu*? Ông thấy phần lớn mọi người nóng lòng lắp ngay. Năm 2011 ông viết câu trả lời: đừng lắp rải
rác, hãy dồn về một nơi, càng sát điểm khởi động của ứng dụng càng tốt. Ông gọi nơi đó là *Composition Root*.

### Nó là gì

**Một nơi duy nhất, sát điểm khởi động, quyết định object nào được tạo và nối với object nào.**

Giống xưởng lắp xe. Nhà máy làm lốp không biết nhà máy làm đèn, nhà máy làm đèn không biết xe nào sẽ gắn đèn của mình. Chỉ
xưởng lắp biết tất cả. Muốn đổi hãng lốp thì đổi ở xưởng lắp, nhà máy đèn không hay biết gì.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Dependency Injection | DI là *cách* đưa đồ: qua constructor. Composition Root là *nơi* việc đưa đồ xảy ra |
| File cấu hình `application.yaml` | File đó giữ *giá trị*: địa chỉ database, mật khẩu. Composition Root quyết định *object nào nối với object nào* |
| "Phải có `@Configuration`" | `@Configuration` là công cụ của Spring. Class `InMemoryShop` ở phần test không có Spring, mà vẫn là một nơi lắp ráp: nó lắp bộ đồ giả |

### Trước và sau

Trước, ở `n-layer`, bạn không thấy nơi lắp ráp. Mỗi class tự dán một tấm nhãn, và Spring đi gom các tấm nhãn đó:

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
@Service
public class OrderService {
```

Sau, module lõi không dán nhãn của Spring được. Việc lắp chuyển sang một class của module lắp ráp, viết ra bằng code:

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

`@Bean` trên một method nghĩa là: "Spring ơi, cần object kiểu này thì gọi method này". Trong phần chạy thật, các class *làm việc*
của lõi chỉ được `new` ở đây. Object chỉ chứa dữ liệu, như `Order` hay `Product`, thì vẫn `new` tại chỗ cần dùng, như chương 5 đã
nói.

**Theo dấu một object.** Hãy theo object `ConfirmOrderInteractor` từ lúc chưa có tới lúc được dùng. Spring có thể ghi lại từng
bước nó làm, nếu bạn bảo nó nói nhiều hơn:

```bash
./gradlew :clean:without-ddd:bootstrap:bootRun --args='--logging.level.org.springframework.beans.factory.support=DEBUG'
```

Nhật ký rất dài. Đây là những dòng nói về object của ta, đã lược phần đầu mỗi dòng:

```text
Creating shared instance of singleton bean 'fakePaymentGateway'
Creating shared instance of singleton bean 'jpaOrderGateway'
Creating shared instance of singleton bean 'orderController'
Creating shared instance of singleton bean 'confirmOrder'
Autowiring by type from bean name 'confirmOrder' via factory method to bean named 'jpaOrderGateway'
Autowiring by type from bean name 'confirmOrder' via factory method to bean named 'jpaPaymentAttemptGateway'
Autowiring by type from bean name 'confirmOrder' via factory method to bean named 'stockOperations'
Autowiring by type from bean name 'confirmOrder' via factory method to bean named 'fakePaymentGateway'
Autowiring by type from bean name 'confirmOrder' via factory method to bean named 'springTransactionRunner'
```

Đọc từ trên xuống là thấy cả câu chuyện:

1. Spring tạo sẵn đồ của phần công nghệ: cổng thanh toán, nơi lưu đơn.
2. Nó bắt đầu tạo `orderController`, và thấy constructor đòi một `ConfirmOrderInputBoundary`.
3. Nó tìm xem ai làm ra kiểu đó, thấy method `confirmOrder`, và gọi method ấy. Năm tham số cũng được tìm theo kiểu y như vậy.
4. Có object rồi, nó đưa vào `orderController`. Từ đó, mỗi lần An bấm xác nhận, controller gọi chính object này.

```mermaid
flowchart LR
    accTitle: Một object được lắp ra thế nào. Mũi tên là đưa vào, vẽ ba trong năm món. Vàng là nơi lắp ráp, xanh là nghiệp vụ
    J["JpaOrderGateway"] --> B["<b>UseCase<br/>Configuration</b>"]
    F["FakePaymentGateway"] --> B
    T["SpringTransactionRunner"] --> B
    B -- "new" --> C["ConfirmOrder<br/>Interactor"]
    C --> O["Order<br/>Controller"]
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    classDef lap fill:#fff3d6,stroke:#b8860b
    class C loi
    class J,F,T,O ngoai
    class B lap
```

Để ý rằng `FakePaymentGateway` không có trong class cấu hình. Nó thuộc phần công nghệ, được phép biết Spring, nên cứ dán
`@Component` và để Spring tự tìm. Chỉ những class không dán nhãn được mới phải lắp tay. Vậy nơi lắp ráp ở đây là cả module
`bootstrap`: vừa có class cấu hình viết tay, vừa có lệnh bảo Spring đi tìm các class dán nhãn.

### Thử phá

Xoá method `getOrder` trong `UseCaseConfiguration`, giống như bạn quên viết nó. Biên dịch vẫn xanh. Rồi chạy test của module lắp
ráp:

```bash
./gradlew :clean:without-ddd:bootstrap:test
```

Lỗi hiện ra chính là lỗi ở đầu mục. Kết quả báo 7 test, 1 fail, nghe như chuyện nhỏ. Sáu test kia chỉ đọc code để kiểm tra
kiến trúc, không cần chạy ứng dụng. Thật ra ứng dụng không khởi động được,
nên cả 67 contract test **chưa chạy** cái nào. Con số "1 fail" là chính lần khởi động.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Nghiệp vụ không dính Spring | Module `use-cases` có 12 class cần được tạo, không class nào có annotation của Spring |
| Lắp được bộ khác cho việc khác | `InMemoryShop` lắp cũng những class đó với đồ giả, và 35 test chạy không cần Spring |
| Đọc một file là biết mỗi use case lắp từ những gì | 13 method `@Bean` trong `UseCaseConfiguration` |

| Mất | Bằng chứng |
|-----|------------|
| Thêm use case nào cũng phải ghé qua đây | Quên thì biên dịch vẫn xanh, chạy mới biết |
| File dài dần theo ứng dụng | 139 dòng ở `clean/without-ddd`, 200 dòng ở `hexagonal/with-ddd` |
| Muốn biết object thật là class nào thì phải tìm thêm một bước | File cấu hình chỉ ghi `OrderGateway`. Phải tìm class hiện thực nó mới ra `JpaOrderGateway`. Bài tập 1 làm việc này |
| Đổi constructor là sửa ít nhất hai nơi lắp | `UseCaseConfiguration` và `InMemoryShop`. Bù lại, quên một nơi thì không biên dịch được |

### Khi nào dùng, khi nào thừa

Thật ra ứng dụng nào cũng có nơi lắp ráp. Khác nhau ở chỗ nó được viết ra hay do framework lo.

**Viết ra khi** module lõi không có framework, hoặc khi cùng những class đó phải lắp thành nhiều bộ.

**Thừa khi** cả ứng dụng nằm trong một module có Spring, như `n-layer`. Dán `@Service` là xong, viết thêm một file cấu hình chỉ để
chép lại điều Spring đã tự biết.

Câu cuối dẫn tới một câu hỏi thật: chỉ vì một tấm nhãn `@Service` mà phải viết 139 dòng, có đáng không?

## 2. `@Bean` hay `@Service`?

Đừng tin lời, hãy đo. Tác giả sửa `clean/without-ddd` sang cách kia: thêm thư viện `spring-context` vào module lõi, dán `@Service`
lên 12 class, xoá các method `@Bean` tương ứng. Rồi chạy lại mọi test:

| | `@Bean` ở module lắp ráp | `@Service` trong lõi |
|---|---|---|
| Class cấu hình | 139 dòng | 30 dòng |
| 35 test nghiệp vụ | pass | pass |
| 67 contract test | pass | pass |
| Quên khai báo một class | Không khởi động | Không khởi động |
| Thư viện mà module lõi kéo theo | **0** | **9**, qua `spring-context` |
| `verifyCoreIsPure` và ArchUnit | pass | fail |

Hai cách chạy ra cùng một ứng dụng. Cái mất nằm hết ở hai dòng cuối. Module lõi giờ kéo theo chín thư viện của Spring. Hôm nay
bạn chỉ dùng một annotation, nhưng cửa đã mở: ngày mai có người dùng `@Value` để đọc cấu hình, tuần sau có người gọi
`ApplicationContext` để tự lấy object, và compiler thấy tất cả đều hợp lệ.

**Còn một cách ở giữa.** Tự viết một annotation trong lõi, không cần thư viện nào:

<!-- minh hoạ -->
```java
@Retention(RetentionPolicy.RUNTIME)
public @interface UseCase {}
```

Dán nó lên 12 class, rồi dặn Spring từ module lắp ráp: "thấy nhãn này thì tạo object".

<!-- minh hoạ -->
```java
@Configuration
@ComponentScan(
        basePackages = "com.example.shop.usecases",
        useDefaultFilters = false,
        includeFilters = @Filter(UseCase.class))
class UseCaseConfiguration {
```

Tác giả cũng chạy thử cách này: cấu hình còn 37 dòng, lõi vẫn không có thư viện nào, và mọi test đều pass. Nhược điểm là người
mới đọc phải biết mẹo này, và việc lắp lại bị giấu đi như với `@Service`.

Vậy chọn cách nào?

- **Sách này dùng `@Bean`.** Bạn đang học, nên việc lắp ráp cần được *nhìn thấy*. Mỗi method là một câu trả lời cho "class này lắp từ những gì".
- **Dự án có vài chục use case trở lên:** annotation tự viết đỡ phải gõ nhiều mà lõi vẫn sạch.
- **Nhóm chấp nhận lõi có Spring:** `@Service` là đủ. Đó không phải là sai, chỉ là một lựa chọn khác, miễn cả nhóm biết mình đã mở cánh cửa nào.

Lý do đầy đủ ghi ở [ADR 005](adr/005-dependency-injection.md).

Object đã có người tạo. Giờ tới annotation thứ hai bị mất: `@Transactional`. Trước khi tìm cái thay cho nó, hãy xem nó làm được
gì.

## 3. Transaction và rollback
<!-- khái niệm: Transaction và rollback -->

### Chuyện hỏng

An xác nhận đơn có 2 áo. Ứng dụng giữ 2 cái áo trong kho, rồi gọi cổng thanh toán. Đúng lúc đó cổng hỏng.

Nếu không có gì che chở, chuyện dừng ngay ở giữa. Đơn vẫn là đơn nháp, nhưng 2 cái áo đã bị giữ, và sẽ bị giữ mãi. Không đơn nào
đang chờ chúng, mà khách khác thì không mua được. Có một test nghiệp vụ dựng đúng cảnh này. Bỏ transaction đi, nó báo:

```text
Cổng thanh toán hỏng thì lỗi đi ra khỏi transaction, mọi thứ như chưa xảy ra FAILED
    expected: 0L
     but was: 2L
```

Số 2 chính là hai cái áo đang bị giữ oan.

### Vì sao nó ra đời

Năm 1981, Jim Gray viết một bài về ý tưởng transaction, và ông lấy nó từ luật hợp đồng. Hai bên thương lượng bao lâu cũng được,
nhưng chỉ khi cả hai cùng ký thì hợp đồng mới có hiệu lực. Ông ví với lễ cưới: chủ lễ hỏi lần lượt từng người, cả hai cùng đồng
ý thì mới thành. Một người lắc đầu thì mọi thứ như trước buổi lễ, không có chuyện "cưới được một nửa".

Máy tính cũng cần như vậy, vì một việc của con người thường là nhiều lệnh ghi. Máy có thể tắt ở giữa bất kỳ hai lệnh nào.

### Nó là gì

**Một nhóm thao tác được database bảo đảm: hoặc lưu hết, hoặc như chưa từng làm.** Lưu hết gọi là *commit*, bỏ hết gọi là
*rollback*. Bạn đã gặp ba từ này ở chương 3.

Điều quan trọng hơn là nó **không** bảo đảm điều gì. Cũng trong bài đó, Gray chia việc theo khả năng gỡ lại. Có việc database gỡ
được. Có việc ông gọi là *real*, tức đã làm là thật: máy ATM nhả tiền ra rồi thì không lệnh nào hút lại được. Thu tiền qua cổng
thanh toán cũng thuộc loại này.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Khoá | Transaction lo chuyện *hỏng giữa chừng*. Khoá lo chuyện *hai người chen nhau*. Chúng hay đi cùng vì khoá được giữ tới hết transaction |
| Idempotency-Key | Transaction lo *một* lần làm cho trọn. Key lo chuyện An bấm *lần nữa* |
| "Rollback trả lại mọi thứ" | Chỉ trả lại những gì ghi vào **chính database đó**. Hệ thống khác không hay biết |

### Trước và sau

Trước, không có transaction, mỗi lệnh ghi tự lưu ngay:

<!-- minh hoạ -->
```java
stock.reserve(order);        // đã lưu
payment.charge(...);         // hỏng ở đây
orders.save(order);          // không bao giờ tới
```

Sau, cả nhóm nằm trong một transaction. Ném exception ra ngoài thì mọi lệnh ghi bên trong bị bỏ. `transaction` ở đây là một
object biết mở và đóng transaction, mục 4 sẽ nói nó từ đâu ra:

<!-- minh hoạ -->
```java
transaction.call(() -> {
    stock.reserve(order);
    payment.charge(...);     // hỏng ở đây thì việc giữ hàng cũng bị bỏ
    orders.save(order);
    return ...;
});
```

Đi lại đường xác nhận đơn, lần này chỉ hỏi một câu ở mỗi bước: nếu ngay sau đó hỏng, rollback có trả lại được không?

```mermaid
flowchart LR
    accTitle: Xác nhận đơn. Xanh là việc rollback trả lại được, đỏ là việc đã làm là thật
    K["Khoá đơn"] --> G["Giữ hàng"]
    G --> P["<b>Thu tiền</b><br/>ở hệ thống khác"]
    P --> S["Lưu key,<br/>lưu đơn"]
    S --> C["Commit"]
    classDef duoc fill:#d9efdc,stroke:#2f7d4f
    classDef khong fill:#fbdcd8,stroke:#b3261e
    class K,G,S duoc
    class P khong
```

| Bước | Hỏng ngay sau bước này thì | Rollback trả lại được? |
|------|----------------------------|:---:|
| Khoá đơn | Khoá được mở | Có |
| Giữ hàng | Số đang giữ về như cũ | Có |
| **Thu tiền** | Tiền vẫn nằm ở cổng thanh toán | **Không** |
| Lưu key, lưu đơn | Đơn vẫn là đơn nháp | Có, nhưng tiền thì đã thu |

Vì vậy thứ tự các bước không phải tuỳ ý. Việc gỡ được thì làm trước, việc không gỡ được thì để càng muộn càng tốt. Gray còn khuyên
hoãn hẳn việc loại đó tới lúc commit. Ở đây không hoãn được, vì phải biết thu được tiền hay không thì mới biết ghi gì vào đơn.

### Thử phá

**Lần 1. Tiền đã thu, database hỏng.** Tác giả cho lệnh lưu key hỏng đúng một lần, ngay sau khi thu tiền xong. Đơn của An có 2 áo,
tổng 400.000đ:

| Thời điểm | Đơn | Hàng đang giữ | Cổng thanh toán |
|-----------|-----|:---:|-----------------|
| Trước khi bấm | `DRAFT` | 0 | Chưa thu |
| Bấm xác nhận, nhận lỗi 500 | `DRAFT` | 0 | **Đã thu 400.000đ** |
| Bấm lại với cùng key | `CONFIRMED` | 2 | Trả lại đúng giao dịch cũ, không thu thêm |

Dòng giữa là khoảnh khắc nguy hiểm: database sạch sẽ như chưa có gì, còn An đã mất 400.000đ. Dòng cuối cứu được An, nhờ cổng nhớ
key. Đó là lý do chương 5 đòi mỗi cổng phải giữ lời hứa "cùng key thì không thu lần hai".

Nếu An không bấm lại thì sao? Lúc đó không dòng code nào trong ứng dụng biết chuyện. Cửa hàng phải định kỳ so danh sách giao dịch
của cổng với các đơn của mình, việc đó gọi là **đối soát**. Repo này không làm phần đó, và nói rõ ở
[ADR 006](adr/006-khoa-va-idempotency.md).

**Lần 2. Ném exception khi thẻ bị từ chối.** Chương 3 dặn: bị từ chối là kết quả trả về, đừng ném. Thử làm trái lời, trong
`n-layer`, thay dòng trả về `PaymentDeclined` bằng một lệnh `throw`. Khách vẫn nhận đúng mã 402, nhưng ba test fail:

```text
C5: Bị từ chối thanh toán thì đơn lưu PAYMENT_FAILED và trả lại hàng
C7: Đơn bị từ chối thanh toán không sửa dòng được
C13: Gửi lại cùng key của lần bị từ chối thì vẫn là bị từ chối
```

Trạng thái `PAYMENT_FAILED` vừa ghi đã bị rollback cuốn đi. Transaction không biết exception nào là "lỗi thật", exception nào là
"tin báo". Nó thấy ném là bỏ hết.

**Lần 3. Tạo đơn hỏng giữa chừng.** Mã đơn lấy từ một *sequence*, tức bộ đếm của PostgreSQL: hỏi lần nào cũng được số kế tiếp.
Cho lệnh lưu đơn mới hỏng một lần, rồi tạo đơn tiếp theo. Mã đơn đi từ `ORD-00000002` nhảy thẳng sang `ORD-00000004`. Số 3 mất
luôn. PostgreSQL cố ý làm vậy: nếu số được trả lại thì mọi người tạo đơn phải xếp
hàng chờ nhau. Vậy ngay trong database cũng có thứ rollback không trả lại, và mã đơn bị nhảy số không có nghĩa là ai đó xoá
đơn.

Có một ngoại lệ cần nhớ. Với `@Transactional`, mặc định chỉ `RuntimeException` và `Error` mới gây rollback. Ném một checked
exception, loại phải khai báo bằng `throws`, thì Spring vẫn commit. Ở repo này mọi exception đều là `RuntimeException`, nên câu
"ném là bỏ hết" luôn đúng.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Hỏng giữa chừng không để lại dữ liệu dở dang | Lần 1: đơn và kho về đúng như trước khi bấm |
| Không phải tự viết phần gỡ lại | Khi cổng hỏng, `ConfirmOrderInteractor` không có dòng nào trả hàng. Nó chỉ để exception đi ra ngoài |

| Mất | Bằng chứng |
|-----|------------|
| Dễ tưởng mọi thứ đều được che chở | Lần 1: 400.000đ đã thu mà database không biết |
| Người khác phải chờ | Cho cổng trả lời chậm 2 giây rồi xác nhận hai đơn cùng lúc. Hai đơn khác sản phẩm: mỗi đơn xong sau 2 giây. Hai đơn cùng mua áo: đơn thứ hai mất **4 giây** |
| Ném nhầm là mất luôn thứ muốn lưu | Lần 2: ba test fail |

### Khi nào dùng, khi nào thừa

**Dùng khi** một việc ghi từ hai chỗ trở lên. Cũng dùng khi đọc rồi ghi dựa trên điều vừa đọc, vì lúc đó cần khoá, mà khoá chỉ
giữ được bên trong một transaction. Có transaction mà quên khoá thì hai người vẫn chen được nhau.

**Thừa khi** chỉ có một câu đọc để hiển thị. `ListOrdersInteractor`, class liệt kê đơn, không mở transaction nào. Bạn sẽ gặp
vài class chỉ đọc mà vẫn mở, như `GetOrderInteractor`. Nó đọc đơn rồi đọc tiếp các dòng hàng, tức là hơn một câu, nên gom lại
cho hai lần đọc nằm trong cùng một transaction.

**Có hại khi** bên trong có việc lâu mà không cần kết quả, như gửi email báo khách. Trong lúc chờ gửi, khoá vẫn giữ và người khác
vẫn chờ. Việc đó nên để sau commit.

Biết transaction làm gì rồi, còn lại câu hỏi của chương: module lõi không có `@Transactional`, vậy ai mở?

## 4. Ba cách đặt transaction

Lấy một việc ngắn là xuất giao: khoá đơn, trừ kho, đổi trạng thái, lưu. Viết nó theo ba cách, cả ba đều đã chạy thật.

**Cách 1. `@Transactional` ngay trong lõi.** Quen tay nhất:

<!-- minh hoạ -->
```java
@Override
@Transactional
public OrderOutput ship(ShipOrderInput command) {
    Order order = orders.findByNumberForUpdate(command.orderNumber()).orElseThrow(...);
    // ... kiểm tra trạng thái
    stock.deduct(order);
    order.setStatus(OrderStatus.SHIPPED);
    orders.save(order);
    return OrderOutput.from(order);
}
```

**Cách 2. Một lớp bọc ngoài.** Lõi không biết gì về transaction. Ở module lắp ráp có một class cùng interface, mở transaction rồi
gọi class thật bên trong. Cách bọc này tên là **Decorator**:

<!-- minh hoạ -->
```java
class TransactionalShipOrder implements ShipOrderInputBoundary {

    private final ShipOrderInputBoundary inner;
    // ... constructor

    @Override
    @Transactional
    public OrderOutput ship(ShipOrderInput command) {
        return inner.ship(command);
    }
}
```

Nơi lắp ráp lồng hai cái vào nhau, controller không biết mình đang gọi lớp bọc:

<!-- minh hoạ -->
```java
return new TransactionalShipOrder(new ShipOrderInteractor(orders, stock));
```

**Cách 3. Lõi tự viết một interface.** Đúng bài của chương 5: cần gì ở bên ngoài thì viết ra điều mình cần. Lõi cần "chạy giúp
tôi đoạn này cho trọn vẹn":

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/gateway/TransactionRunner.java -->
```java
public interface TransactionRunner {

    <T> T call(Supplier<T> work);
}
```

`Supplier<T>` là một đoạn việc được gói lại, chưa chạy ngay, chạy xong thì trả về một giá trị kiểu `T`. Nghiệp vụ gói cả việc của
mình đưa cho nó:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/ShipOrderInteractor.java -->
```java
public OrderOutput ship(ShipOrderInput command) {
    return transaction.call(
            () -> {
                // ...
                stock.deduct(order);
                order.setStatus(OrderStatus.SHIPPED);
                orders.save(order);
                return OrderOutput.from(order);
            });
}
```

Bản hiện thực nằm ở module lắp ráp, dùng `TransactionTemplate`, công cụ của Spring để mở transaction bằng code thay cho
annotation:

<!-- trích: clean/without-ddd/bootstrap/src/main/java/com/example/shop/bootstrap/SpringTransactionRunner.java -->
```java
@Override
public <T> T call(Supplier<T> work) {
    try {
        return transaction.execute(status -> work.get());
    } catch (ConcurrencyFailureException | DataIntegrityViolationException e) {
        // Lỗi chỉ lộ ra lúc commit thì gateway không kịp đổi, nên đổi ở đây.
        throw new ConcurrentModificationException("Dữ liệu vừa bị người khác thay đổi.", e);
    }
}
```

### Đặt ba cách cạnh nhau

| | 1. Trong lõi | 2. Lớp bọc ngoài | 3. `TransactionRunner` |
|---|---|---|---|
| 67 contract test | pass | pass | pass |
| Module lõi kéo theo | 5 thư viện, qua `spring-tx` | 0 | 0 |
| Phải thêm gì | Một dòng mỗi use case | Một class 20 dòng mỗi use case | Một interface, một class cho **cả** ứng dụng; một lời gọi mỗi use case |
| Đọc use case có thấy transaction không | Có | **Không** | Có |
| Thử rollback bằng test không có Spring | **Không được** | Chỉ thử được với lớp bọc giả | Được |
| Đọc quen không | Quen nhất | Quen | Lạ, code lùi vào một nấc |

Hàng "thử rollback" cần giải thích. Ở cách 1, không có Spring thì `@Transactional` chỉ là một dòng chữ, chẳng ai mở gì. Cách 2 thì
lớp bọc thật nằm ngoài lõi. Bạn có thể viết thêm một lớp bọc giả cho test, nhưng test đó chỉ chứng minh lớp bọc giả đúng, còn
lớp bọc thật có mở transaction hay không thì vẫn chưa ai thử. Ở cách 3, lời gọi `transaction.call` nằm ngay trong class đang được
thử, nên thay bản giả vào là thử được đúng dòng đó. Repo có sẵn một bản giả biết rollback:

<!-- trích: clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/fake/InMemoryTransactionRunner.java -->
```java
public <T> T call(Supplier<T> work) {
    tables.forEach(InMemoryTable::takeSnapshot);
    try {
        return work.get();
    } catch (RuntimeException e) {
        tables.forEach(InMemoryTable::restoreSnapshot);
        throw e;
    }
}
```

Trước khi chạy, nó chụp lại mọi bảng giả. Có exception thì nó đặt lại như lúc chụp. Nhờ vậy test ở đầu mục 3 bắt được hai
cái áo bị giữ oan, trong vài phần nghìn giây, không cần database.

### Cái bẫy của cách 1

Cách 1 còn một cái bẫy mà gần như ai dùng Spring cũng dính một lần. Trong `n-layer`, tách `confirm` làm hai: method ngoài
gọi method trong, và để `@Transactional` ở method trong:

<!-- minh hoạ -->
```java
public ConfirmOrderResult confirm(...) {
    return confirmInTransaction(...);
}

@Transactional
public ConfirmOrderResult confirmInTransaction(...) {
```

Trông vẫn đúng: method làm việc có annotation. Chạy thử thì **27 trên 67** contract test fail, và nhật ký ghi:

```text
jakarta.persistence.TransactionRequiredException: No active transaction
```

Tức là: muốn khoá đơn mà không có transaction nào đang mở.

Lý do nằm ở tầng kẹp giữa mà chương 5 đếm được trong 56 tầng gọi. `@Transactional` tự nó không mở gì. Spring kẹp một tầng bên
ngoài object, gọi là *proxy*, và chính tầng đó đọc annotation rồi mở transaction. Theo dấu một lần bấm xác nhận:

1. Controller gọi `confirm`. Lời gọi đi qua proxy.
2. Proxy nhìn `confirm`, không thấy annotation, nên cho qua mà không mở gì.
3. `confirm` gọi `confirmInTransaction`. Hai method cùng một object, nên lời gọi đi thẳng, không quay ra proxy nữa.

```mermaid
flowchart LR
    accTitle: Proxy chỉ thấy lời gọi đi từ ngoài vào. Annotation nằm ở method trong thì nó không thấy
    A["Controller"] --> K["<b>Proxy</b><br/>không mở gì"]
    K --> C["confirm<br/>không annotation"]
    C -- "đi thẳng" --> B["confirmIn<br/>Transaction<br/>có annotation"]
    classDef khong fill:#fbdcd8,stroke:#b3261e
    classDef vo_ich fill:#fff3d6,stroke:#b8860b
    class K khong
    class B vo_ich
```

Cách 3 không có bẫy này, vì `transaction.call` là một lời gọi bình thường, nhìn thấy trong code. Cách 2 cũng tránh được: lớp
bọc và class thật là hai object khác nhau.

### Chọn cách nào

- **Sách này dùng cách 3.** Lõi không dính Spring, mà mở use case ra vẫn thấy transaction bắt đầu và kết thúc ở đâu. Với một cửa hàng vừa giữ hàng vừa thu tiền, thấy được điều đó đáng giá hơn vài nấc thụt vào.
- **Lõi của bạn đã có Spring** thì dùng cách 1. Thêm `TransactionRunner` lúc đó chỉ là thêm việc.
- **Cách 2** hợp khi muốn giữ lõi thật trống, và use case nào cũng là đúng một transaction.

Lý do đầy đủ ở [ADR 004](adr/004-transaction.md).

### Bỏ hẳn transaction thì ai kêu?

Trong `ConfirmOrderInteractor`, thay `transaction.call(() -> confirmInTransaction(input))` bằng
`confirmInTransaction(input)`. Quanh đó còn vài kiểu lạ như `Consumer` và `OutputBoundary`, cứ để yên, chương 25 mới nói tới.
Biên dịch xanh. Hãy đoán: bao nhiêu test nghiệp vụ sẽ fail?

```bash
./gradlew --continue :clean:without-ddd:use-cases:test :clean:without-ddd:bootstrap:test
```

| Nhóm test | Số test | Fail |
|-----------|---------|------|
| Test nghiệp vụ, module `use-cases` | 35 | **1** |
| Contract test, module `bootstrap` | 67 | 27 |

Cả module nghiệp vụ mất transaction mà 34 trên 35 test vẫn xanh. Không phải test viết dở. Transaction chỉ có việc để làm khi
*có gì đó hỏng*, hoặc khi *hai người chen nhau*. Phần lớn test đi đường êm đẹp, một mình, nên không thấy gì khác.

Contract test cũng phần lớn đi đường êm đẹp, sao lại fail tới 27? Vì chúng chạy với JPA thật. Bước đầu tiên của xác nhận đơn
là khoá đơn, và JPA không cho khoá khi không có transaction: khoá được giữ tới hết transaction, không có transaction thì biết
giữ tới bao giờ. Vậy là nó ném `TransactionRequiredException` ngay ở bước một. Bản giả trong test nghiệp vụ không khoá gì cả,
nên không đòi hỏi điều đó.

Vậy test xanh nói lên được điều gì, và không nói lên được điều gì? Đó là câu hỏi của chương 7.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Mỗi class tự `new` những thứ mình cần | Class web biết cả cách lưu dữ liệu | Dồn việc lắp về module lắp ráp |
| Thêm use case mà quên khai báo | Biên dịch xanh, ứng dụng không khởi động | Có ít nhất một test khởi động cả ứng dụng |
| Tin rằng rollback trả lại cả tiền | Tiền đã thu, đơn vẫn là đơn nháp | Gửi kèm Idempotency-Key, để việc thu tiền càng muộn càng tốt |
| Ném checked exception rồi chờ `@Transactional` rollback | Dữ liệu dở dang vẫn được lưu | Ném `RuntimeException`, hoặc khai báo `rollbackFor` |
| Ném exception cho một kết quả cần lưu | Mất luôn trạng thái vừa ghi | Trả kết quả về, để transaction commit |
| Gọi method có `@Transactional` từ trong cùng class | Không có transaction nào được mở | Gọi từ class khác, hoặc mở bằng code như `TransactionRunner` |
| Gửi email, gọi API chậm trong transaction | Khoá bị giữ, người khác phải chờ | Việc nào không cần kết quả thì làm sau commit |

## Bài tập

Bài nào sửa code thì làm xong chạy `git restore n-layer clean`, và xoá những file bạn đã thêm.

1. **Theo dấu.** Mở `UseCaseConfiguration` của `clean/without-ddd`, tìm method `cancelOrder`. Khi chạy thật, từng tham số của nó là object của class nào? Class đó được Spring tự tìm thấy, hay được lắp tay?
2. **Đoán lỗi.** Xoá method `stockOperations` trong `UseCaseConfiguration`. Trước khi chạy hãy đoán: có biên dịch được không, mấy use case bị ảnh hưởng, và lỗi sẽ nhắc tên method nào? Rồi chạy `./gradlew :clean:without-ddd:bootstrap:test`.
3. **Rollback tới đâu?** Đọc `CancelOrderInteractor`. An huỷ một đơn đã xác nhận: ứng dụng trả hàng, hoàn tiền, rồi lưu đơn. Giả sử lệnh lưu đơn hỏng. Sau đó đơn ở trạng thái nào, hàng còn bị giữ không, tiền ở đâu? Có cách sắp lại thứ tự nào hết hẳn vấn đề không?
4. **Viết lớp bọc.** Chuyển `DeliverOrderInteractor` sang cách 2: bỏ `TransactionRunner` khỏi nó, viết `TransactionalDeliverOrder` ở `bootstrap`. Nhớ sửa cả `InMemoryShop`. Chạy test của hai module `use-cases` và `bootstrap`. Rồi xoá `@Transactional` trong lớp bọc và chạy lại: nhóm test nào kêu?

## Tự kiểm tra

1. Vì sao quên một method `@Bean` mà vẫn biên dịch được?
2. Module lõi dùng `@Service` thì 67 contract test vẫn pass. Vậy cái mất là gì?
3. Cổng thanh toán đã thu tiền, rồi database hỏng. Rollback trả lại những gì? Cái gì cứu được An?
4. Vì sao gọi method có `@Transactional` từ một method khác trong cùng class thì không có transaction?
5. Bỏ hẳn transaction mà chỉ 1 trên 35 test nghiệp vụ fail. Vì sao ít như vậy?

Đáp án: [phụ lục đáp án, chương 6](phu-luc-dap-an.md#chương-6).

## Đọc thêm

- Chương 7 đang được viết. Trong lúc chờ, đọc tiếp [phần khái niệm, bản ngắn](khai-niem/1-nen-tang.md), từ mục N11.
- Mark Seemann, [Composition Root](https://blog.ploeh.dk/2011/07/28/CompositionRoot/), 2011. Ví dụ cho .NET, ý thì dùng cho mọi ngôn ngữ.
- Jim Gray, [The Transaction Concept: Virtues and Limitations](https://jimgray.azurewebsites.net/papers/theTransactionConcept.pdf), 1981. Hai trang đầu rất dễ đọc.
- Tài liệu Spring, [Using @Transactional](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html): đoạn về việc method tự gọi nhau trong cùng class.
- Tài liệu Spring, [Rolling Back a Declarative Transaction](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html): mặc định chỉ `RuntimeException` và `Error` mới gây rollback, checked exception thì không.
- Tài liệu PostgreSQL, [Sequence Manipulation Functions](https://www.postgresql.org/docs/18/functions-sequence.html): vì sao số đã phát ra không được trả lại.
