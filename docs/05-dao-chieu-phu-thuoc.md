# Chương 5: Đảo chiều phụ thuộc

## Mục tiêu

Đọc xong chương này, bạn:
- nhìn hai class và một interface là nói được phụ thuộc đã đảo chiều chưa;
- phân biệt được ba cái tên hay lẫn: Dependency Inversion, Dependency Injection, Inversion of Control;
- biết máy chặn giúp được lỗi nào, và lỗi nào thì không máy nào thấy;
- dùng được năm nguyên tắc SOLID khi review code, và biết lúc nào chúng bị dùng quá tay.

Chương 4 để lại một câu hỏi. Muốn đổi cổng thanh toán mà không sửa `OrderService` thì cần một interface. Vậy interface ấy
**ai viết, và đặt ở đâu**?

Tháng này cửa hàng ký hợp đồng với cổng thanh toán mới, nên bạn phải trả lời thật. Câu trả lời này mở ra câu hỏi kia, và cả
chương đi theo chuỗi đó:

| Câu hỏi | Khái niệm | Mục |
|---------|-----------|-----|
| Interface ai viết, đặt ở đâu? | Dependency Inversion | 1 |
| Interface chỉ là danh sách việc. Vậy object thật ở đâu ra? | Dependency Injection | 2 |
| Spring đưa object vào. Vậy ai gọi ai? | Inversion of Control | 3, 4 |
| Cả ứng dụng nên theo chung một luật nào? | Dependency Rule | 5 |
| Ai canh cho luật đó khỏi bị phá? | Ba người gác cửa | 6 |
| Còn lời khuyên nào khác để viết class dễ sửa? | SOLID | 7 |

## 1. Đảo chiều phụ thuộc (Dependency Inversion)
<!-- khái niệm: Dependency Inversion -->

### Chuyện hỏng

Bạn đã chuẩn bị trước. Ở bài tập 3 chương 4, bạn tạo interface `PaymentClient` trong package `payment`, và `OrderService`
chỉ còn biết interface đó. Bạn yên tâm: đổi cổng thì chỉ viết thêm một class.

Đồng nghiệp hỏi một câu lạ: "Thử xoá cả package `payment` đi. Phần nghiệp vụ có còn đứng được một mình không?" Bạn dời
package đó ra chỗ khác rồi biên dịch:

```bash
mv n-layer/src/main/java/com/example/shop/payment /tmp/payment
./gradlew :n-layer:compileJava
mv /tmp/payment n-layer/src/main/java/com/example/shop/payment
```

```text
service/OrderService.java:15: error: package com.example.shop.payment does not exist
service/OrderService.java:16: error: package com.example.shop.payment does not exist
service/OrderService.java:49: error: cannot find symbol
...
12 errors
```

Chín lỗi nằm ở `OrderService`. Ba lỗi còn lại ở `GlobalExceptionHandler`, class đổi exception thành mã lỗi HTTP. Trước khi
có interface, thử như vậy cũng ra đúng 12 lỗi. Thêm interface mà không bớt được lỗi nào. Vậy là còn thiếu một bước.

### Vì sao nó ra đời

Năm 1996, Robert C. Martin viết về một chương trình tên Copy: đọc ký tự từ bàn phím rồi in ra máy in. Phần đáng giá là *cách
chép*, nhưng phần đó lại nhắc thẳng tên bàn phím và máy in. Muốn chép ra đĩa thì phải sửa nó, rồi thêm thiết bị nào cũng lại
sửa.

Ông gọi đó là chuyện vô lý. Chỗ chứa quyết định quan trọng đang phải chạy theo chi tiết, trong khi đáng ra chi tiết phải
chạy theo nó. Ông dùng chữ "đảo" (*inversion*) vì cách làm quen thuộc thời đó luôn cho ra chiều ngược lại: phần trên cần
phần dưới.

### Nó là gì

**Phần quan trọng không phụ thuộc phần chi tiết. Cả hai cùng phụ thuộc một interface, và interface đó nằm ở phía phần quan
trọng.** Viết tắt là DIP, chữ P là *principle*, nguyên tắc.

Giống cửa hàng tự in mẫu phiếu giao hàng. Nhà cung cấp nào muốn giao thì điền theo mẫu của cửa hàng. Đổi nhà cung cấp thì
mẫu vẫn vậy. Nếu ngược lại, mỗi nhà cung cấp đưa một mẫu riêng, thì thủ kho phải học lại từ đầu mỗi lần đổi.

Vậy là có câu trả lời cho câu hỏi đầu chương. **Ai viết?** Người viết nghiệp vụ, chỉ ghi những việc mình cần, bằng lời của
mình. **Đặt ở đâu?** Ở phía nghiệp vụ.

Nửa đầu của câu định nghĩa là của bài viết năm 1996. Nửa sau, chuyện interface nằm ở phía nào, về sau mới được người ta nói
thêm cho rõ. Đó lại là nửa quyết định, như bạn sắp thấy.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| "Có interface là đã đảo" | Chưa. Còn phải xem interface nằm ở phía nào |
| Chiều gọi lúc chạy | Lúc chạy, nghiệp vụ **vẫn gọi** cổng thanh toán. Cái bị đảo là chiều "ai nhắc tên ai" trong mã nguồn |
| "Phần quan trọng là phần nằm trên" | Quan trọng là phần chứa quyết định của cửa hàng: khi nào thu tiền, thu bao nhiêu. Gọi trước hay gọi sau không nói lên điều đó |
| Dependency Injection | Tên gần giống, việc khác hẳn. Mục 2 |

### Trước và sau

Ta đi ba bước trong `n-layer`. Mỗi bước một hình, hình nào cũng có cùng những nhân vật, đứng đúng một chỗ. Mũi tên nghĩa là
"nhắc tên". Hãy nhìn **đường viền** của hai package.

**Bước 1, trước.** `OrderService` nhắc thẳng tên class của cổng:

```mermaid
flowchart LR
    accTitle: Bước 1, trước. Nghiệp vụ nhắc thẳng tên class của cổng thanh toán
    subgraph S["service: nghiệp vụ"]
        O["OrderService"]
    end
    subgraph P["payment: công nghệ"]
        F["FakePaymentClient"]
    end
    O --> F
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    class O loi
    class F ngoai
```

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
import com.example.shop.payment.ChargeResult;
import com.example.shop.payment.FakePaymentClient;
// ...
private final FakePaymentClient paymentClient;
```

**Bước 2, giữa.** Có interface, nhưng nó nằm cạnh bản hiện thực, trong package `payment`:

```mermaid
flowchart LR
    accTitle: Bước 2, giữa. Có interface, nhưng mũi tên vẫn đi từ nghiệp vụ sang công nghệ
    subgraph S["service: nghiệp vụ"]
        O["OrderService"]
    end
    subgraph P["payment: công nghệ"]
        I(["<b>PaymentClient</b><br/>interface"])
        F["FakePaymentClient"]
    end
    O --> I
    I ~~~ F
    F --> I
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    classDef giao fill:#fff3d6,stroke:#b8860b
    class O loi
    class F ngoai
    class I giao
```

<!-- minh hoạ -->
```java
import com.example.shop.payment.ChargeResult;
import com.example.shop.payment.PaymentClient;
// ...
private final PaymentClient paymentClient;
```

Nhìn từng class thì đã khá hơn: `OrderService` không biết `FakePaymentClient` nữa. Nhưng nhìn hai dòng `import` thì package
nghiệp vụ vẫn chỉ sang package công nghệ. **Bước này chưa đảo chiều.** Đây là chỗ nhiều dự án dừng lại và tưởng đã xong.

**Bước 3, sau.** Dời interface sang package `service`:

```mermaid
flowchart LR
    accTitle: Bước 3, sau. Interface nằm phía nghiệp vụ, mũi tên giữa hai package đã quay đầu
    subgraph S["service: nghiệp vụ"]
        O["OrderService"]
        I(["<b>PaymentClient</b><br/>interface"])
    end
    subgraph P["payment: công nghệ"]
        F["FakePaymentClient"]
    end
    O --> I
    I ~~~ F
    F --> I
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    classDef giao fill:#fff3d6,stroke:#b8860b
    class O loi
    class F ngoai
    class I giao
```

Không mũi tên nào đổi so với bước 2. Chỉ có đường viền dời chỗ, và như vậy mũi tên *đi qua đường viền* đã quay đầu: giờ công
nghệ chỉ vào nghiệp vụ.

Phải dời cả những thứ interface nhắc tới. Bỏ sót một cái là `service` lại phải `import` từ `payment`. Muốn tự làm thì đây là
đủ bảy file:

| File | Sửa gì so với ban đầu |
|------|-----------------------|
| `PaymentClient` | Interface mới, nằm ở `service` |
| `ChargeResult`, `PaymentUnavailableException` | Kết quả thu tiền, và lỗi khi cổng hỏng. Dời từ `payment` sang `service` |
| `OrderService` | Đổi `FakePaymentClient` thành `PaymentClient`, bỏ hai dòng `import` cũ |
| `FakePaymentClient` | Thêm `implements PaymentClient`, `import` ngược từ `service` |
| `GlobalExceptionHandler`, `FakePaymentClientTest` | Chỉ sửa dòng `import` |

Tác giả làm cả ba bước rồi đo:

| | Trước | Giữa | Sau |
|---|:---:|:---:|:---:|
| Dời package `payment` đi, biên dịch ra mấy lỗi | 12 | 12 | **0** |
| Số file phải sửa so với ban đầu | | 3 | 7 |
| 78 test của `n-layer` | pass | pass | pass |

Hãy nhớ phép thử này: **xoá phần công nghệ đi, phần nghiệp vụ có còn biên dịch được không?** Không còn thì chắc chắn chưa
đảo. Còn thì mới qua được phần máy kiểm tra hộ, vẫn phải tự đọc lại lời lẽ trong interface. Mục 6 và mục 8 nói về phần đó.

Bản Clean trong repo làm sẵn bước 3. Interface ở module nghiệp vụ, còn module công nghệ `import` ngược vào:

<!-- trích: clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/payment/FakePaymentGateway.java -->
```java
import com.example.shop.usecases.gateway.PaymentGateway;
// ...
@Component
class FakePaymentGateway implements PaymentGateway {
```

### Thử phá

Ở bước 3, dời package `payment` đi thì biên dịch xanh. Vậy bỏ luôn được không? Dời nó đi, kèm test của nó, rồi chạy một test
khởi động ứng dụng:

```bash
mkdir -p /tmp/giu
mv n-layer/src/main/java/com/example/shop/payment /tmp/giu/main
mv n-layer/src/test/java/com/example/shop/payment /tmp/giu/test
./gradlew :n-layer:test --tests '*NLayerApiTest*'
```

```text
NoSuchBeanDefinitionException: No qualifying bean of type
'com.example.shop.service.PaymentClient' available
```

Xong thì đưa cả hai về chỗ cũ:

```bash
mv /tmp/giu/main n-layer/src/main/java/com/example/shop/payment
mv /tmp/giu/test n-layer/src/test/java/com/example/shop/payment
```

**Bean** là object do Spring tạo và giữ. Lỗi này nói: có danh sách việc cần làm, nhưng không có ai làm. Vậy phụ thuộc không
biến mất. Nó chuyển từ *lúc viết code* sang *lúc chạy*. Lúc viết, nghiệp vụ không cần biết cổng nào. Lúc chạy, vẫn phải có
một cổng thật.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Thêm nhà cung cấp mà nghiệp vụ không sửa | Repo từng thêm cổng LegacyPay vào `hexagonal/with-ddd`: 5 class mới, 5 dòng thêm vào cổng cũ, 5 dòng cấu hình. Số file phải sửa ở phần nghiệp vụ: **0** |
| Chạy thử nghiệp vụ mà không cần thứ thật | 35 test nghiệp vụ của `clean/without-ddd` không cần Spring, không cần Docker |

| Mất | Bằng chứng |
|-----|------------|
| Thêm việc mà chức năng vẫn y nguyên | Đảo một phụ thuộc ở `n-layer` đụng 7 file, 78 test không đổi kết quả nào |
| Hai bên hai kiểu dữ liệu thì phải có chỗ chuyển đổi | `OrderMapper` của bản Clean dài 95 dòng, chỉ để đổi đơn của nghiệp vụ thành đơn của JPA và ngược lại |
| Nhiều interface chỉ có một bản chạy thật | Thư mục `gateway` của bản Clean có 8 interface, và mỗi cái có đúng một bản hiện thực ngoài phần test |

### Khi nào dùng, khi nào thừa

**Nên đảo khi** bên kia là thứ bạn không quyết được: cổng thanh toán, email, database. Và khi bên này là quy tắc bạn muốn giữ lâu.

**Thừa khi** bên kia gần như không đổi, như `java.util.List`. Hoặc khi cả hai cùng là nghiệp vụ, cùng một người sửa. Hoặc
khi ứng dụng chỉ nhập rồi xem lại: lúc đó không có quy tắc nào để bảo vệ.

Nghiệp vụ giờ chỉ biết một danh sách việc. Vậy lúc chạy, object thật ở đâu ra?

## 2. Đưa vào thay vì tự tạo (Dependency Injection)
<!-- khái niệm: Dependency Injection -->

### Chuyện hỏng

Interface đã nằm đúng chỗ. Một bạn mới vào nhóm mở `OrderService`, thấy `paymentClient` chưa có giá trị, bèn viết theo thói quen:

<!-- minh hoạ -->
```java
import com.example.shop.payment.FakePaymentClient;
// ...
private final PaymentClient paymentClient = new FakePaymentClient();
```

Một chữ `new`, và dòng `import` cũ quay lại. Mũi tên vừa đảo xong đã về chỗ cũ. Tệ hơn là không ai báo: tác giả thử đúng như
vậy, **cả 78 test vẫn pass**.

### Vì sao nó ra đời

Đầu những năm 2000, nhiều thư viện Java nhận việc tạo object và nối chúng lại, Spring là một trong số đó. Thư viện nào cũng
khoe mình có "inversion of control". Năm 2004, Martin Fowler thấy cụm từ đó quá chung chung nên ai cũng rối. Sau khi bàn với
những người làm các thư viện này, ông dùng một tên hẹp hơn: *Dependency Injection*.

### Nó là gì

**Object nhận những thứ nó cần từ bên ngoài, không tự tạo ra chúng.** Viết tắt là DI.

Giống đầu bếp được giao nguyên liệu. Đầu bếp nói cần cá, còn cá mua ở chợ nào là việc của người khác. Đầu bếp tự đi chợ thì
đổi chợ là phải dặn lại đầu bếp.

Fowler kể ba cách đưa vào: qua constructor, qua setter, và qua một interface riêng. Sách này chỉ dùng constructor. Nhìn vào
là biết class cần gì, và thiếu một thứ là không tạo được object.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Dependency Inversion | Inversion hỏi nghiệp vụ nhắc tên thứ nằm ở *phía nào*. Injection hỏi object đến tay *bằng đường nào* |
| Spring | Spring chỉ là người giao hàng. Tự viết `new` ở *bên ngoài* class rồi đưa vào cũng là DI |
| `@Autowired` trên trường | Cũng là DI, nhưng thiếu cửa vào: trong test không có Spring thì không có cách bình thường nào để đưa đồ giả vào |
| Tự đi hỏi: `context.getBean(PaymentClient.class)` | Cách này tên là **Service Locator**. Object vẫn tự đi lấy, và nhìn constructor không biết nó cần gì |

### Trước và sau

Trước là chữ `new` ở trên. Sau là cách của `ConfirmOrderInteractor`, class lo đúng một việc là xác nhận đơn:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/ConfirmOrderInteractor.java -->
```java
public ConfirmOrderInteractor(
        OrderGateway orders,
        PaymentAttemptGateway paymentAttempts,
        StockOperations stock,
        PaymentGateway payment,
        TransactionRunner transaction) {
```

Class này không có chữ `new` nào cho năm thứ đó. Ai đưa? Trong repo có hai nơi, và hai nơi đưa đồ khác nhau.

Khi chạy ứng dụng, một class cấu hình đưa đồ thật:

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

Khi chạy test, một class bình thường đưa đồ giả. Ở đây không có Spring:

<!-- trích: clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/fake/InMemoryShop.java -->
```java
public final ScriptedPayment payment = new ScriptedPayment();
// ...
private final ConfirmOrderInputBoundary confirmOrder =
        new ConfirmOrderInteractor(orders, attempts, stockOperations, payment, transaction);
```

Cùng một class, hai bộ đồ. Nó không biết mình đang ở đâu, và đó chính là điều ta muốn.

### Thử phá

Chuyện gì xảy ra khi người giao hàng nhầm? Thử với `FakePaymentGateway` của `clean/without-ddd`:

| Làm sai | Biên dịch | Khi khởi động |
|---------|-----------|---------------|
| Xoá dòng `@Component`, nên không có cổng nào | Xanh | `No qualifying bean of type '...PaymentGateway' available` |
| Thêm cổng thứ hai cũng có `@Component` | Xanh | `expected single matching bean but found 2: fakePaymentGateway,newPaymentGateway` |

Cả hai lần compiler đều im lặng, vì theo nó thì code không sai gì. Phải khởi động mới biết. Vì thế dự án nào để Spring lắp
cũng cần ít nhất một test khởi động cả ứng dụng.

Còn chữ `new` ở đầu mục thì chặn được ngay lúc biên dịch. Chương 4 nói: class không ghi `public` thì ngoài package không ai
gọi được. Khi interface đã nằm ở `service`, không ai ngoài package `payment` cần nhắc tên `FakePaymentClient` nữa, nên bỏ được
chữ `public` của nó. Spring vẫn tạo được object, 78 test vẫn pass. Giờ ai tự `new` trong `OrderService` thì thấy:

```text
OrderService.java:15: error: FakePaymentClient is not public in com.example.shop.payment;
cannot be accessed from outside package
```

Bản Clean làm đúng như vậy: ở mục 1, trước chữ `class FakePaymentGateway` không có chữ `public`.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Đổi đồ mà không mở class ra | `ConfirmOrderInteractor` chạy với `FakePaymentGateway` khi chạy thật, với `ScriptedPayment` trong test |
| Nhìn constructor là biết class cần gì | Năm tham số ở trên là đủ, không có thứ nào giấu bên trong. Danh sách quá dài là dấu hiệu class ôm nhiều việc |

| Mất | Bằng chứng |
|-----|------------|
| Để Spring lắp thì lỗi lắp ráp lộ ra muộn | Hai lần thử phá ở trên đều biên dịch xanh. Tự lắp bằng `new` như `InMemoryShop` thì thiếu một thứ là compiler báo ngay |
| Đọc code không thấy ngay object thật là class nào | Từ `payment.charge(...)` bạn chỉ tới được interface, phải tìm tiếp xem ai hiện thực nó |
| Phải có một chỗ lo việc lắp | `UseCaseConfiguration` của bản Clean dài 139 dòng. Chương 6 nói riêng về nó |

### Khi nào dùng, khi nào thừa

**Dùng cho** những thứ *làm việc* và có thể thay: cổng thanh toán, nơi lưu đơn, cả đồng hồ. Test muốn đứng yên ở một ngày
thì phải đưa được đồng hồ giả vào.

**Thừa với** dữ liệu và công cụ nhỏ. `new ArrayList<>()` hay `new OrderLine(...)` cứ viết tại chỗ. Không ai cần đưa một danh
sách rỗng từ bên ngoài vào.

Constructor giờ chờ người khác gọi. Trong ứng dụng thật, bạn không thấy dòng nào gọi nó cả. Vậy ai gọi?

## 3. Khung gọi bạn (Inversion of Control)
<!-- khái niệm: Inversion of Control -->

### Chuyện hỏng

Thủ kho cần một trang xem tồn của một sản phẩm. Phần của cửa hàng chỉ có một câu: "món này còn mấy cái". Nhưng không dùng
Spring thì bạn phải tự làm hết phần còn lại: mở cổng mạng, tách đường dẫn, chọn mã trạng thái, viết JSON, đóng kết nối. Ứng
dụng web nào cũng cần đúng những việc đó, và lần nào cũng viết lại.

### Vì sao nó ra đời

Thay vì chép phần chung, người ta viết sẵn nó một lần và chừa những chỗ trống để bạn điền. Phần viết sẵn đó gọi là
**framework**, dịch là khung. Theo Martin Fowler, cụm *inversion of control* xuất hiện sớm nhất trong bài của Ralph Johnson
và Brian Foote năm 1988, và nó là điều phân biệt framework với thư viện thường.

### Nó là gì

**Bình thường code của bạn gọi thư viện. Với framework thì ngược lại: framework gọi code của bạn.** Quyền điều khiển đổi
chủ, nên gọi là Inversion of Control, viết tắt IoC.

Giống đi thử vai. Diễn viên nộp hồ sơ rồi về, đạo diễn cần thì gọi. Diễn viên không gọi hỏi "bây giờ tới tôi chưa".

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Dependency Injection | Hai chuyện hay đi cùng, không phải một. Spring tạo và đưa object cho bạn: vừa DI vừa IoC. Bạn tự `new` ở bên ngoài rồi đưa vào: có DI, không có IoC |
| Dependency Inversion | Inversion ở đó là đảo chiều nhắc tên. Ở đây là đảo chuyện ai gọi ai |
| "Có Spring mới có IoC" | JUnit gọi method có `@Test` của bạn, đó cũng là IoC |

### Trước và sau

Trước, bạn viết gần hết. Đây là phần chính của một chương trình 26 dòng chỉ dùng JDK, tác giả đã chạy thử:

<!-- minh hoạ -->
```java
HttpServer server = HttpServer.create(new InetSocketAddress(8099), 0);
server.createContext("/api/inventory/", exchange -> {
    String sku = exchange.getRequestURI().getPath().substring("/api/inventory/".length());
    boolean found = exchange.getRequestMethod().equals("GET") && STOCK.containsKey(sku);
    String json = found
            ? "{\"sku\":\"" + sku + "\",\"onHand\":" + STOCK.get(sku) + "}"
            : "{\"code\":\"PRODUCT_NOT_FOUND\"}";
    byte[] body = json.getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().set("Content-Type", "application/json");
    exchange.sendResponseHeaders(found ? 200 : 404, body.length);
    exchange.getResponseBody().write(body);
    exchange.close();
});
server.start();
```

Ở đây JDK cũng đã gọi bạn một chỗ: đoạn trong `createContext` chạy mỗi khi có người hỏi. Nhưng JDK chỉ giữ cổng mạng. Tách
đường dẫn, chọn mã trạng thái, viết JSON, đóng kết nối vẫn trong tay bạn.

Sau, Spring giữ nốt những việc đó, chỉ chừa cho bạn một chỗ trống. Đây là `InventoryController` của `n-layer`:

<!-- trích: n-layer/src/main/java/com/example/shop/controller/InventoryController.java -->
```java
@GetMapping("/{sku}")
public StockResponse getStock(@PathVariable String sku) {
    return inventoryService.getStock(sku);
}
```

Khác nhau không nằm ở số dòng code, mà ở chỗ *ai giữ phần chung*. Tìm khắp dự án cũng không có dòng nào gọi `getStock` của
controller. `@GetMapping` là lời nhắn để lại cho Spring: "có ai hỏi
địa chỉ này thì gọi tôi".

### Thử phá

Vậy giữa người dùng và code của bạn có bao nhiêu tầng gọi nhau? Thêm một dòng vào đầu `getStock` của `InventoryService`, rồi
chạy test của `n-layer`:

<!-- minh hoạ -->
```java
new Throwable().printStackTrace();
```

Tác giả đếm được **56 tầng**:

| Của ai | Số tầng |
|--------|---------|
| Spring | 25 |
| Tomcat, máy chủ web nằm trong ứng dụng | 21 |
| Java và servlet | 7 |
| Cửa hàng | **3** |

Trong ba tầng của cửa hàng, bạn chỉ viết hai: `InventoryController.getStock` và `InventoryService.getStock`. Tầng kẹp giữa
tên là `InventoryService$$SpringCGLIB$$0`, một class Spring sinh ra lúc chạy để bọc quanh class của bạn. Nhờ nó,
`@Transactional` mở được transaction trước khi method chạy và đóng lại khi method xong.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Chỉ viết phần của mình | 4 dòng trong controller, so với cả đoạn tự viết ở trên |
| Framework chèn thêm việc quanh code của bạn | Bạn không gọi mở transaction ở đâu cả, tầng kẹp giữa lo |

| Mất | Bằng chứng |
|-----|------------|
| Khó lần khi có lỗi | 54 trong 56 tầng không phải code bạn viết |
| Code mang dấu của framework | `@GetMapping`, `@Service`, `@Transactional` nằm ngay trong class của bạn. Đổi framework là đụng tới tất cả |

### Khi nào dùng, khi nào thừa

**Dùng khi** phần chung lớn hơn phần riêng của bạn, như ứng dụng web. **Thừa khi** chương trình chỉ chạy một mạch từ trên
xuống rồi thôi, như một đoạn chuyển file.

Điều đáng nghĩ là dòng cuối của bảng "Mất". Framework gọi bạn thì tốt, nhưng nó có cần để lại dấu trong *phần quy tắc của
cửa hàng* không? Mục 5 trả lời. Trước đó, hãy gỡ rối ba cái tên.

## 4. Ba cái tên, ba câu hỏi

Ba tên này nghe na ná và hay đi cùng nhau, nên rất dễ dùng lẫn:

| | Dependency Inversion | Dependency Injection | Inversion of Control |
|---|---|---|---|
| Câu hỏi | Nghiệp vụ nhắc tên thứ nằm ở phía nào? | Object thật tới tay bằng đường nào? | Ai gọi ai? |
| Nhìn vào đâu | Các dòng `import` | Constructor | Chỗ gọi method |
| Trái với nó là | Nghiệp vụ `import` công nghệ | Tự `new` bên trong | Bạn tự gọi từng bước |

Trong một bài viết năm 2013, Brett Schuchert tóm lại rất gọn: Injection là chuyện đấu dây, Inversion of Control là chuyện
chiều gọi, Dependency Inversion là chuyện hình dạng của thứ được đưa vào.

Cách chắc nhất để hết lẫn là xem những chỗ có cái này mà không có cái kia:

| Chỗ này | Inversion | Injection | IoC |
|---------|:---:|:---:|:---:|
| `n-layer`: Spring đưa `FakePaymentClient` vào `OrderService` | Không | Có | Có |
| `InMemoryShop`: test tự `new ConfirmOrderInteractor(..., payment, ...)` | Có | Có | Không |
| Mục 2: interface ở `service`, nhưng `OrderService` tự `new FakePaymentClient()` | Không | Không | Không |
| `GlobalExceptionHandler`: Spring gọi khi có exception | Không bàn tới | Không bàn tới | Có |

Dòng đầu là dòng đáng nhớ. **Dùng Spring không có nghĩa là đã đảo chiều.** `n-layer` có Injection khắp nơi mà nghiệp vụ vẫn
phụ thuộc cổng thanh toán. Dòng thứ ba cho thấy bỏ Injection thì Inversion cũng mất theo: interface nằm đúng phía rồi, nhưng
chỉ một chữ `new` là nghiệp vụ lại nhắc tên công nghệ.

## 5. Một luật cho cả ứng dụng (Dependency Rule)
<!-- khái niệm: Dependency Rule -->

### Chuyện hỏng

Bạn đã đảo chiều cho cổng thanh toán. Tuần sau, người khác viết chức năng gửi email và gọi thẳng thư viện gửi thư từ
service. Lúc review, hai người cãi nhau: "Class này dùng Spring được không?", "Thế class kia thì sao?". Cãi xong một class
lại tới class khác. Đảo chiều từng chỗ thì chưa đủ, cả nhóm cần một câu trả lời chung.

### Vì sao nó ra đời

Năm 2012, Robert C. Martin so nhiều kiến trúc ra đời trước đó, có Hexagonal và Onion. Tên gọi khác nhau, hình vẽ khác nhau,
nhưng ông thấy chúng cùng một mục đích, và cùng đứng được nhờ một luật. Ông gọi nó là *Dependency Rule*: phụ thuộc trong mã
nguồn chỉ được đi vào trong.

### Nó là gì

**Công nghệ được biết nghiệp vụ. Nghiệp vụ không được biết công nghệ.** "Biết" nghĩa là nhắc tên trong code: tên class, tên
method, kiểu dữ liệu.

Giống luật cờ vua. Chơi trên bàn gỗ hay trên điện thoại thì luật vẫn thế. Ứng dụng trên điện thoại phải biết luật cờ, còn
luật cờ không biết điện thoại là gì.

Vẽ nghiệp vụ ở giữa, công nghệ ở quanh thì mọi mũi tên đều đi vào trong:

```mermaid
flowchart LR
    accTitle: Mọi mũi tên phụ thuộc đi vào nghiệp vụ. Xanh lá là nghiệp vụ, trắng là công nghệ
    W["Web: controller, JSON"] --> C["<b>Nghiệp vụ</b><br/>quy tắc của cửa hàng"]
    D["Database: JPA, SQL"] --> C
    P["Cổng thanh toán"] --> C
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    class C loi
    class W,D,P ngoai
```

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Dependency Inversion | Rule là *luật* cho cả ứng dụng. Inversion là *công cụ* để giữ luật ở những chỗ nghiệp vụ phải gọi ra ngoài |
| Luật chia lớp ở chương 3 | N-Layer cho service biết repository. Ở đây ngược lại: phần lưu trữ phải biết nghiệp vụ |
| "Nghiệp vụ không được dùng database" | Được dùng, nhưng qua interface của chính nó |
| Công nghệ nhắc tên công nghệ, như `GlobalExceptionHandler` của `n-layer` nhắc exception của package `payment` | Luật này không bàn tới, vì nghiệp vụ không bị đụng. Nhưng đi ngang như vậy thì hai phần công nghệ dính nhau: ở bước 3, dời exception đó đi là phải sửa cả class của web. Bản Clean có thêm một luật ArchUnit riêng cấm web nhắc tên phần lưu trữ và phần thanh toán |

### Trước và sau

Trước, `n-layer` là một module. Module là một project con của Gradle, chỉ thấy những gì nó khai báo. Chung một module thì
service, JPA và cổng thanh toán đứng cạnh nhau, muốn nhắc tên ai cũng được:

<!-- trích: n-layer/build.gradle.kts -->
```kotlin
dependencies {
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.spring.boot.starter.data.jpa)
```

Sau, `clean/without-ddd` tách thành bốn module. Mũi tên là "khai báo rằng tôi cần":

```mermaid
flowchart LR
    accTitle: Bốn module của clean/without-ddd. Mũi tên chỉ đi về phía nghiệp vụ
    B["<b>bootstrap</b><br/>lắp ráp, khởi động"] --> A["<b>interface-adapters</b><br/>web, JPA, thanh toán"]
    A --> U["<b>use-cases</b><br/>các việc của cửa hàng"]
    B --> U
    U --> E["<b>entities</b><br/>đơn, tồn kho"]
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    class U,E loi
    class A,B ngoai
```

Đây là toàn bộ khai báo của module `use-cases`. Không có Spring, không có JPA:

<!-- trích: clean/without-ddd/use-cases/build.gradle.kts -->
```kotlin
plugins {
    id("shop.core")
}

dependencies {
    // "api" vì gateway nhận và trả về entity.
    api(project(":clean:without-ddd:entities"))
}
```

`shop.core` là bộ quy ước chung cho mọi module nghiệp vụ trong repo. Mục 6 cho thấy nó làm gì.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Một câu hỏi dùng cho mọi class, khỏi cãi từng chỗ | "Class này thuộc nghiệp vụ hay công nghệ?" Biết câu trả lời là biết nó được nhắc tên ai |
| Máy kiểm tra được | Mục 6 cố tình phá năm lần, năm lần đều bị chặn |

| Mất | Bằng chứng |
|-----|------------|
| Muốn dùng thư viện nào trong nghiệp vụ cũng phải nghĩ | Chỉ để khỏi viết `@Transactional`, bản Clean cần một interface `TransactionRunner` và một class `SpringTransactionRunner` |
| Nhiều chỗ hơn để tìm | Cùng chức năng: `n-layer` 1 module, 39 file; `clean/without-ddd` 4 module, 100 file. Một phần là do luật này, phần còn lại do bản Clean tách mỗi việc thành một class riêng |

### Khi nào dùng, khi nào thừa

**Dùng khi** quy tắc của cửa hàng nhiều và sống lâu hơn công nghệ bên dưới, hoặc khi nhiều người cùng sửa một dự án.

**Thừa khi** ứng dụng chủ yếu nhập, xem, sửa, xoá. Khi đó "nghiệp vụ" gần như trống, chẳng có gì để bảo vệ.

Còn một đường ở giữa: vẫn một module, chỉ thêm một test canh vài luật quan trọng nhất. Bài tập 2 làm đúng việc đó.

## 6. Ba người gác cửa

Luật chỉ nằm trong lời hứa thì sớm muộn cũng có người quên. Repo giao việc canh cho ba "người", mỗi người đứng một cửa:

| Người gác | Canh cái gì | Lên tiếng khi nào |
|-----------|-------------|-------------------|
| Compiler, nhờ chia module | Nhắc tên thứ mà module chưa khai báo | Lúc biên dịch |
| `verifyCoreIsPure`, một task do repo tự viết | Khai báo thêm thư viện cho module nghiệp vụ | Lúc chạy `check` |
| ArchUnit, thư viện viết test cho cấu trúc code | Nhắc tên sai chỗ trong phạm vi compiler cho phép | Lúc chạy test |

Ta phá lần lượt trong `clean/without-ddd`. Lần 2 làm tiếp trên lần 1, lần 4 làm tiếp trên lần 3. Xong lần 2, lần 4 và lần 5
thì chạy `git restore clean`.

**Lần 1. Thêm `@Transactional` của Spring vào `ConfirmOrderInteractor`.** Compiler chặn, vì module này không khai báo Spring:

```bash
./gradlew :clean:without-ddd:use-cases:compileJava
```

```text
ConfirmOrderInteractor.java:19: error: package org.springframework.transaction.annotation does not exist
ConfirmOrderInteractor.java:57: error: cannot find symbol
2 errors
```

**Lần 2. "Thiếu thì khai báo thêm."** Đây là phản xạ tự nhiên, và cũng là cách phá luật phổ biến nhất. Thêm hai dòng vào
`dependencies` của module `use-cases`:

<!-- minh hoạ -->
```kotlin
implementation(platform(libs.spring.boot.bom))
implementation(libs.spring.tx)
```

Compiler hài lòng, biên dịch xanh. Người gác thứ hai thì không:

```bash
./gradlew :clean:without-ddd:use-cases:verifyCoreIsPure
```

```text
> Module lõi :clean:without-ddd:use-cases chỉ được phụ thuộc JDK, nhưng đang kéo theo:
    - commons-logging:commons-logging:1.4.0
    - org.jspecify:jspecify:1.0.1
    - org.springframework:spring-beans:7.1.1
    - org.springframework:spring-core:7.1.1
    - org.springframework:spring-tx:7.1.1
  Hãy định nghĩa interface trong lõi và để module bên ngoài hiện thực.
```

"Lõi" trong lời nhắn là phần nghiệp vụ, chương 8 nói kỹ về từ này. Bạn xin một thư viện, nó kéo theo bốn thư viện nữa. Đó là
phụ thuộc gián tiếp ở chương 4.

**Lần 3. Cho `ConfirmOrderInteractor` nhắc tên `FakePaymentGateway`.** Hai class ở hai module, và `use-cases` không khai báo
module kia. Compiler chặn:

```text
ConfirmOrderInteractor.java:18: error: package com.example.shop.adapters.payment does not exist
```

**Lần 4. Khai báo luôn module kia trong `use-cases`.** Lần này Gradle không chịu, vì module kia đã cần `use-cases` rồi:

```text
Circular dependency between the following tasks:
:clean:without-ddd:interface-adapters:compileJava
\--- :clean:without-ddd:use-cases:compileJava
     \--- :clean:without-ddd:interface-adapters:compileJava (*)
```

Hai module không thể cùng cần nhau. Một khi mũi tên đã đi một chiều thì Gradle giữ luôn chiều đó.

**Lần 5. Cho `InventoryController` giữ một `StockGateway`**, tức là controller gọi tắt xuống kho dữ liệu, bỏ qua mọi quy
tắc. Module của controller có khai báo `use-cases`, nên compiler thấy hợp lệ. Chỉ ArchUnit thấy sai:

```bash
./gradlew :clean:without-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'
```

```text
ArchitectureRulesTest > controllers_do_not_call_gateways FAILED
    Field <com.example.shop.adapters.web.InventoryController.stockGateway> has type
    <com.example.shop.usecases.gateway.StockGateway> in (InventoryController.java:0)
```

Luật đó là vài dòng Java, đọc lên gần như một câu tiếng Anh:

<!-- trích: clean/without-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java -->
```java
@ArchTest
static final ArchRule controllers_do_not_call_gateways =
        noClasses()
                .that()
                .resideInAPackage("com.example.shop.adapters.web..")
                .should()
                .dependOnClassesThat()
                .haveSimpleNameEndingWith("Gateway");
```

**Lỗi không máy nào thấy.** Cả ba người gác chỉ biết đọc *tên*. Họ không hiểu *ý*. Hai lỗi sau đi qua cả ba cửa:

- Interface nằm đúng phía nghiệp vụ, nhưng nói bằng lời của nhà cung cấp: `sendStripeRequest(StripeParams params)`, với `StripeParams` là class bạn tự chép lại. Đổi nhà cung cấp là phải đổi interface, mũi tên thật ra vẫn chưa đảo.
- Bản hiện thực có đủ method, nhưng không giữ lời hứa. Mục sau có một ví dụ mất tiền.

## 7. SOLID, năm lời khuyên để viết class
<!-- khái niệm: SOLID -->

### Chuyện hỏng

Bạn nhận một lời review: "Class này vi phạm SOLID." Bạn hỏi vi phạm chỗ nào, người kia đáp "thì nó hơi to". Năm chữ cái được
dùng như một con dấu "không đạt", nên chẳng ai học được gì từ lời review đó.

### Vì sao nó ra đời

SOLID không phải một học thuyết nghĩ ra một lần. Nó là năm lời khuyên của nhiều người. Chữ O thường được ghi cho Bertrand
Meyer, năm 1988. Chữ L mang tên Barbara Liskov, từ một bài nói năm 1987. Robert C. Martin gom chúng lại trong một bài viết
năm 2000. Khoảng năm 2004, Michael Feathers xếp các chữ đầu thành một từ dễ nhớ.

### Nó là gì

**Năm câu hỏi để tìm ra chỗ sẽ đau khi phải sửa code.** Giống bảng kiểm trước khi xe chạy: lốp, phanh, đèn. Bảng kiểm không
lái xe giúp bạn, nó chỉ nhắc chỗ hay bị quên.

| Chữ | Lời khuyên | Bỏ qua thì đau thế nào |
|-----|------------|------------------------|
| **S**ingle Responsibility | Một class chỉ có một nhóm người yêu cầu sửa nó | Hai người sửa hai việc khác nhau mà đụng cùng một file |
| **O**pen/Closed | Thêm cái mới bằng cách thêm code, ít phải mở code cũ ra sửa | Mỗi cổng thanh toán mới lại thêm một nhánh `if` vào class giữ quy tắc |
| **L**iskov Substitution | Thay bản hiện thực này bằng bản khác thì người gọi vẫn đúng | Có đủ method, chạy được, mà kết quả sai |
| **I**nterface Segregation | Đừng bắt ai nhận những method họ không dùng | Viết bản giả cho một interface 33 method để dùng 5 |
| **D**ependency Inversion | Phần quan trọng không phụ thuộc phần chi tiết | Mục 1 |

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| S là "mỗi class một method" | S nói về *người yêu cầu sửa*, không đếm method. `ManageProductsInteractor` có năm việc, cùng cho người quản lý sản phẩm |
| O là "cấm sửa code cũ" | Có lỗi thì vẫn sửa. O nói về lúc *thêm* loại mới |
| L chỉ dành cho `extends` | Bản hiện thực của một interface cũng phải giữ lời hứa của interface đó |
| D là Dependency Injection | D là Dependency **Inversion**. Mục 4 |

### Trước và sau

Cả năm chữ đều có code thật trong repo. Bốn chữ bạn đã gặp:

| Chữ | Trước | Sau |
|-----|-------|-----|
| S | `OrderService`: 9 method, nhiều nhóm người yêu cầu | `ShipOrderInteractor`: chỉ đổi khi người xuất giao yêu cầu |
| O | Thêm cổng mới phải mở `OrderService` | `LegacyPaymentAdapter`: thêm class, phần nghiệp vụ không đổi dòng nào |
| I | `OrderJpaRepository`: 33 method | Ba interface, tổng cộng 5 method: `OrderGateway`, `OrderNumberGenerator`, `OrderSummaryGateway` |
| D | `OrderService` biết `FakePaymentClient` | `ConfirmOrderInteractor` biết `PaymentGateway` |

Chữ L cần nhìn kỹ hơn, vì nó dễ lừa nhất: code sai mà trông y như code đúng. `PaymentGateway` có một lời hứa ghi trong chú thích:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/gateway/PaymentGateway.java -->
```java
/**
 * Thu tiền. Gọi lại với cùng key thì nhận lại kết quả cũ, không thu lần hai.
// ...
 */
ChargeResult charge(String idempotencyKey, long amount, String paymentToken);
```

Trước, một bản hiện thực viết vội. Đủ method, đúng kiểu, biên dịch xanh. Chỉ khác ở dòng `return`: nó quên mất
`idempotencyKey`.

<!-- minh hoạ -->
```java
public ChargeResult charge(String idempotencyKey, long amount, String paymentToken) {
    // ...
    return decide(amount, paymentToken);
}
```

Sau, bản giữ lời: nhớ kết quả theo key, key cũ thì trả kết quả cũ.

<!-- trích: clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/payment/FakePaymentGateway.java -->
```java
public ChargeResult charge(String idempotencyKey, long amount, String paymentToken) {
    // ...
    return resultsByKey.computeIfAbsent(idempotencyKey, key -> decide(amount, paymentToken));
}
```

### Thử phá

Đổi đúng dòng `return` đó trong `FakePaymentGateway`, rồi chạy hết test của `clean/without-ddd`. Hãy đoán trước: bao nhiêu
test sẽ fail?

| Nhóm test | Số test | Fail |
|-----------|---------|------|
| Test nghiệp vụ, module `use-cases` | 35 | 0 |
| Contract test và test kiến trúc, module `bootstrap` | 73 | **0** |
| Test của từng phần công nghệ, module `interface-adapters` | 14 | 2 |

Cả 67 contract test vẫn pass. Lý do là ứng dụng cũng tự nhớ những key đã xử lý xong, nên lần bấm thứ hai không tới được cổng
thanh toán.

Nhưng hãy hình dung ngày xấu trời. An bấm xác nhận, cổng thu 400.000đ, rồi database hỏng đúng lúc lưu. Mọi thứ rollback, kể
cả chỗ ứng dụng nhớ key. An bấm lại với cùng key. Cổng nào giữ lời thì trả kết quả cũ. Cổng viết vội thì **thu thêm 400.000đ
nữa**.

Hai test duy nhất phát hiện là hai test hỏi thẳng lời hứa: "gửi lại cùng key thì trả lại giao dịch cũ". Bài học của chữ L:
interface hứa điều gì thì **mỗi bản hiện thực** cần một test cho đúng điều đó.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Nói rõ được chỗ đau khi review | "Chỗ này vỡ chữ I: cần 5 method mà phải nhận 33" thay cho "trông không ổn" |
| Chỉ ra chỗ test đang hở | Chữ L dẫn tới lỗi thu tiền hai lần mà 67 contract test không thấy |

| Mất | Bằng chứng |
|-----|------------|
| Làm máy móc thì sinh ra hàng loạt class nhỏ | Tách `OrderService` theo chữ S: 330 dòng trong 1 file thành 509 dòng trong 9 file |
| Không có số đo, dễ thành cãi nhau | "Một nhóm người yêu cầu" là ai thì phải hỏi cửa hàng, không hỏi compiler được |

### Khi nào dùng, khi nào thừa

Dùng khi đã thấy đau, hoặc thấy chắc là sẽ đau. Còn chữ nào làm quá tay cũng sinh ra một nỗi đau khác:

| Chữ | Làm quá thì hỏng thế nào |
|-----|--------------------------|
| S | Mỗi method một class. Muốn hiểu phần sản phẩm phải mở năm file, nên repo giữ cả năm việc trong `ManageProductsInteractor` |
| O | Chừa sẵn chỗ cắm cho thứ không bao giờ tới. Code khó đọc ngay hôm nay để đổi lấy một ngày mai tưởng tượng |
| L | Hứa quá nhiều trong interface, tới mức không nhà cung cấp thật nào làm nổi |
| I | Mỗi method một interface. Constructor dài gấp đôi mà không ai thấy dễ hơn |
| D | Class nào cũng kèm một interface, như cặp `ProductService` và `ProductServiceImpl` ở chương 4 |

Khi review, đừng viết "vi phạm SOLID". Hãy viết chữ nào, và nó sẽ đau vào lúc nào.

## 8. Nhìn là biết: đã đảo chiều chưa?

Gặp hai class và một interface, hãy hỏi lần lượt:

1. **Phần nghiệp vụ nhắc tên ai?** Đọc các dòng `import` của nó.
2. **Cái tên đó nằm ở phía nào?** Tưởng tượng xoá hết phía công nghệ. Cái tên còn không?
3. **Những kiểu dữ liệu mà interface nhắc tới nằm ở phía nào?** Chỉ cần một kiểu thuộc phía công nghệ là chưa xong.
4. **Interface nói bằng lời của ai?** Đổi nhà cung cấp mà phải sửa interface thì vẫn chưa đảo, dù ba câu trên đều qua. Câu này máy không trả lời hộ được.

Thử với năm chỗ trong repo. Che cột cuối lại, tự trả lời rồi hãy xem:

| Ai dùng, dùng gì | Trả lời |
|------------------|---------|
| `OrderService` dùng `FakePaymentClient`, ở `n-layer` | **Chưa.** Nhắc thẳng tên class của cổng |
| `OrderService` dùng `OrderJpaRepository`, ở `n-layer` | **Chưa.** Nó là interface, nhưng nằm ở package `repository` và kế thừa `JpaRepository` của Spring |
| `ConfirmOrderInteractor` dùng `PaymentGateway`, ở `clean/without-ddd` | **Rồi.** Interface và `ChargeResult` cùng nằm trong `use-cases`, và nói lời của cửa hàng: thu tiền, hoàn tiền |
| `CancelOrderInteractor` dùng `OrderGateway`, ở `clean/without-ddd` | **Rồi.** Tên `findByNumberForUpdate` nghe giống SQL, nhưng "lấy đơn này, ai muốn sửa cùng lúc thì phải chờ" là điều cửa hàng cần, lưu bằng gì cũng vậy |
| `OrderController` dùng `ConfirmOrderInputBoundary`, ở `clean/without-ddd` | **Không cần đảo.** Controller là công nghệ, interface là của nghiệp vụ. Mũi tên vốn đã đúng chiều |

Dòng cuối hay làm người ta bối rối. Chỉ những chỗ nghiệp vụ **gọi ra ngoài** mới cần đảo. Chỗ bên ngoài **gọi vào** thì
chiều gọi và chiều nhắc tên đã trùng nhau.

Đây là chìa khoá chung của cả ba kiến trúc ở phần sau. Clean, Hexagonal và Onion đặt tên khác nhau, chia ngăn khác nhau,
nhưng ở chỗ nào nghiệp vụ gọi ra ngoài thì cả ba đều làm đúng bước 3 của mục 1.

Còn một việc chưa ai nhận. Nghiệp vụ không có Spring, vậy ai tạo `ConfirmOrderInteractor`, và ai mở transaction khi không có
`@Transactional`? Chương 6 trả lời.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Đặt interface cạnh bản hiện thực rồi coi là xong | Nghiệp vụ vẫn `import` package công nghệ | Dời interface, cùng mọi kiểu dữ liệu nó nhắc tới, sang phía nghiệp vụ |
| Nghĩ rằng dùng Spring là đã đảo chiều | Có Injection mà không có Inversion | Đọc `import`, đừng đọc annotation |
| Interface chép nguyên API của nhà cung cấp | Đổi nhà cung cấp là đổi interface | Viết interface bằng lời của cửa hàng: thu tiền, hoàn tiền |
| Thiếu thư viện thì khai báo thêm vào module nghiệp vụ | Luật bị phá mà code vẫn chạy | Viết interface ở nghiệp vụ, đưa phần cần thư viện ra ngoài |
| Chỉ test với bản giả | Bản thật quên lời hứa mà không ai biết | Mỗi bản hiện thực có test cho lời hứa của interface |

## Bài tập

Bài nào sửa code thì làm xong chạy `git restore n-layer clean`, và xoá những file bạn đã thêm.

1. **Đã đảo chiều chưa?** Trả lời cho ba chỗ sau, mỗi chỗ kèm một câu lý do: (a) `InventoryService` và `StockJpaRepository` ở `n-layer`; (b) `TransactionRunner` và `SpringTransactionRunner` ở `clean/without-ddd`; (c) `PaymentPort` và `FakePaymentAdapter` ở `hexagonal/without-ddd`.
2. **Cho máy canh.** Trong `LayerRulesTest` của `n-layer`, chép luật `services_do_not_know_http` thành luật mới `services_do_not_know_payment`, cấm package `service` nhắc tới package `payment`. Chạy `./gradlew :n-layer:test --tests '*LayerRulesTest*'`. Rồi tự làm bước 2 và bước 3 của mục 1, sau mỗi bước chạy lại. Luật báo mấy chỗ sai ở mỗi bước?
3. **Đảo chiều cho kho.** Tạo interface `StockStore` trong package `service`, có hai method mà `InventoryService` đang gọi: `findById` và `findAllForUpdate`. Cho `StockJpaRepository` kế thừa thêm interface đó, và cho `InventoryService` dùng nó. Giờ `repository` nhắc tên `service`, cố ý ngược với bảng mũi tên bị cấm ở chương 3, vì ta đang theo luật của mục 5. Chạy cả 78 test. `InventoryService` đã thoát hẳn khỏi JPA chưa?
4. **Hai cổng, chọn bằng cấu hình.** Ở `clean/without-ddd`, chép `FakePaymentGateway` thành `NewPaymentGateway`, rồi để cấu hình `shop.payment.provider` quyết định dùng cổng nào. Công cụ là `@ConditionalOnProperty`: Spring chỉ tạo object khi cấu hình có đúng giá trị ghi trong đó. Bản `hexagonal/with-ddd` có sẵn cả hai nửa: [FakePaymentAdapter.java](../hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/FakePaymentAdapter.java) là cổng mặc định, nhờ `matchIfMissing = true`, và [LegacyPaymentAdapter.java](../hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/legacy/LegacyPaymentAdapter.java) là cổng chỉ được dùng khi cấu hình ghi đúng tên nó. Chạy test với cổng cũ như thường, rồi với cổng mới bằng lệnh dưới. Bạn phải sửa mấy file ở module `use-cases`?

   ```bash
   SHOP_PAYMENT_PROVIDER=new ./gradlew :clean:without-ddd:bootstrap:test --rerun
   ```

   Spring tự hiểu biến môi trường `SHOP_PAYMENT_PROVIDER` là cấu hình `shop.payment.provider`. Đừng quên `--rerun`: thiếu
   nó, Gradle thấy code không đổi và lấy lại kết quả cũ.

## Tự kiểm tra

1. Ở bước 2 của mục 1 đã có interface. Vì sao vẫn chưa gọi là đảo chiều?
2. Đảo chiều rồi thì lúc chạy nghiệp vụ có còn gọi cổng thanh toán không? Vậy cái gì bị đảo?
3. Nêu một chỗ trong repo có Dependency Injection mà không có Dependency Inversion.
4. Ai chặn khi bạn thêm thư viện Spring vào module `use-cases`? Vì sao compiler không chặn?
5. Một cổng thanh toán hiện thực đủ method của `PaymentGateway` mà vẫn vi phạm chữ L. Nó sai ở đâu, và loại test nào phát hiện được?

Đáp án: [phụ lục đáp án, chương 5](phu-luc-dap-an.md#chương-5).

## Đọc thêm

- Robert C. Martin, [The Dependency Inversion Principle](https://cs.utexas.edu/~downing/papers/DIP-1996.pdf), C++ Report, 1996. Ví dụ viết bằng C++ nhưng dễ theo.
- Robert C. Martin, [The Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html), 2012: nơi ông phát biểu Dependency Rule.
- Martin Fowler, [Inversion of Control Containers and the Dependency Injection pattern](https://martinfowler.com/articles/injection.html), 2004, và [InversionOfControl](https://martinfowler.com/bliki/InversionOfControl.html), 2005.
- Brett Schuchert, [DIP in the Wild](https://martinfowler.com/articles/dipInTheWild.html), 2013.
- Robert C. Martin, [The Single Responsibility Principle](https://blog.cleancoder.com/uncle-bob/2014/05/08/SingleReponsibilityPrinciple.html), 2014, và [Solid Relevance](https://blog.cleancoder.com/uncle-bob/2020/10/18/Solid-Relevance.html), 2020. Năm và tên người trong phần nguồn gốc của SOLID lấy từ Wikipedia: [SOLID](https://en.wikipedia.org/wiki/SOLID), [Open–closed principle](https://en.wikipedia.org/wiki/Open%E2%80%93closed_principle), [Liskov substitution principle](https://en.wikipedia.org/wiki/Liskov_substitution_principle); tác giả chưa đọc bản gốc của Meyer và Liskov.
