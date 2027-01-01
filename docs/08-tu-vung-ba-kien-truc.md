# Chương 8: Từ vựng chung của ba kiến trúc

## Mục tiêu

Đọc xong chương này, bạn:
- nhìn một class là nói được nó giữ vai nào, dù nó mang tên gì;
- biết vì sao cửa ra thì bắt buộc, còn cửa vào thì có cũng được;
- biết lúc nào nên chép dữ liệu sang một DTO, và cái giá của việc chép qua chép lại;
- không còn lẫn các chữ "Entity" với nhau, các chữ "Service" với nhau.

An bấm "Xác nhận đơn". Controller nhận request rồi gọi vào phần nghiệp vụ qua một interface. Bạn mở ba bản `without-ddd`
trong repo, tìm đúng interface đó:

| Bản | Interface mà controller gọi |
|-----|-----------------------------|
| Clean | `ConfirmOrderInputBoundary` |
| Hexagonal | `ConfirmOrderUseCase` |
| Onion | `OrderApplicationService` |

Ba cái tên dài, không cái nào giống cái nào. Người mới thường tưởng đây là ba khái niệm, rồi học thuộc cả ba.

Hãy tưởng tượng cửa hàng mở ba chi nhánh. Người đứng quầy nhận khách, nơi thì gọi là lễ tân, nơi gọi là thu ngân, nơi gọi
là nhân viên quầy. Học theo tên thì phải học ba lần. Học theo *việc người đó làm* thì chỉ cần một lần.

Chương này học việc trước, tên sau. Đây là các vai trong việc "xác nhận đơn", mũi tên là thứ tự gọi lúc chạy:

```mermaid
flowchart LR
    accTitle: Các vai trong một việc. Xanh lá là lõi, trắng là hạ tầng, ô bo tròn là interface
    C["Adapter vào:<br/>controller"] --> I(["Cửa vào"])
    I --> U["<b>Use case</b>"]
    U --> O(["Cửa ra"])
    O --> A["Adapter ra:<br/>database,<br/>thanh toán"]
    U --> R(["Cửa trả<br/>kết quả"])
    R --> P["Presenter"]
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    class I,U,O,R loi
    class C,A,P ngoai
```

| Câu hỏi | Vai | Mục |
|---------|-----|-----|
| Bỏ hết công nghệ đi thì còn lại cái gì? | Lõi | 1 |
| Ai kể các bước của một việc? | Use case | 2 |
| Ai gọi lõi, và lõi gọi ai? | Cửa vào, cửa ra | 3 |
| Trong và ngoài nói hai thứ tiếng, ai dịch? | Adapter | 4 |
| Cái gì được mang qua cửa? | DTO | 5 |
| Kết quả ra khỏi lõi bằng đường nào, ai lo hiển thị? | Cửa trả kết quả, presenter | 6 |
| Một chữ mà nhiều nghĩa thì sao? | Entity, Service | 7 |
| Ai đặt ra mấy cái tên này? | Dòng thời gian và bảng tên | 8 |

## 1. Lõi và hạ tầng

Chương 5 gọi hai phía là "nghiệp vụ" và "công nghệ". Chương 6 gọi phía thứ nhất là "module lõi". Từ đây ta dùng hai từ quen
trong nghề:

- **Lõi** (*core*) là phần vẫn đúng khi đổi database, đổi giao diện, đổi nhà cung cấp.
- **Hạ tầng** (*infrastructure*) là phần còn lại: web, JPA, cổng thanh toán, Spring.

Làm sao biết một ứng dụng có lõi hay không? Có một phép thử hơi tàn nhẫn: xoá hết hạ tầng, rồi xem phần còn lại sống được
không. Tác giả thử với hai bản.

Ở `n-layer`, xoá ba package `controller`, `repository`, `payment` rồi biên dịch:

```bash
cd n-layer/src/main/java/com/example/shop && rm -r controller repository payment && cd -
./gradlew :n-layer:compileJava
```

27 lỗi, và cả 27 nằm trong package `service`: `OrderService` 18, `ProductService` 6, `InventoryService` 3. Đó là còn chưa
đụng tới các annotation của JPA trong `entity`, và của Spring trong `service`.

Ở `clean/without-ddd`, xoá hết code của hai module hạ tầng, chỉ giữ `entities` và `use-cases`:

```bash
rm -r clean/without-ddd/interface-adapters/src clean/without-ddd/bootstrap/src
./gradlew :clean:without-ddd:use-cases:test --rerun
```

Biên dịch được, và 35 test pass trong khoảng 3 giây. Cửa hàng này không còn trang web, không còn database, mà trong test vẫn
nhận đơn, giữ hàng, thu tiền, xuất giao được. (Thử xong nhớ `git restore n-layer clean`.)

Nói cho đúng về `n-layer`: quy tắc của cửa hàng ở đó vẫn đầy đủ, cùng qua 67 contract test. Nó chỉ không *đứng riêng* được.

> **Coi chừng một chữ trùng.** Chương 10 cũng dùng chữ *core*, nhưng để nói phần nào của việc kinh doanh đem lại lợi thế cho cửa
> hàng. Ở chương này, lõi chỉ có nghĩa là phần code không dính công nghệ.

Còn lại một lõi, không dính gì tới công nghệ. Vậy trong lõi có gì? Trước hết là các việc mà cửa hàng cần làm.

## 2. Use case
<!-- khái niệm: Use case -->

### Chuyện hỏng

Cửa hàng thuê thêm một lập trình viên. Buổi sáng đầu tiên, người đó hỏi: "Phần mềm này làm được những việc gì?" Bạn bảo mở
thư mục nghiệp vụ của `n-layer` ra xem:

```bash
ls -1 n-layer/src/main/java/com/example/shop/service
```

```text
ConfirmOrderResult.java
InventoryService.java
OrderService.java
ProductService.java
```

Trừ file đầu tiên, đọc xong chỉ biết được là có kho, có đơn hàng, có sản phẩm. Đó là các *thứ*, không phải các *việc*. Muốn
biết các việc thì phải mở `OrderService`, 330 dòng, rồi nhặt ra chín method công khai. Muốn biết huỷ đơn gồm những bước nào
thì tìm nó giữa tám việc kia.

### Vì sao nó ra đời

Cuối thập niên 1980, đầu thập niên 1990, Ivar Jacobson làm cho use case trở nên phổ biến. Lúc đó nó là một cách **viết yêu
cầu**, chưa liên quan gì tới code: kể lại chuyện một người dùng hệ thống để đạt một mục đích, từ đầu tới cuối. Martin Fowler
nhắc rằng giá trị nằm ở phần chữ kể chuyện đó, không phải ở hình vẽ người que hay đi kèm.

Năm 2012, Robert C. Martin đưa ý đó vào cấu trúc code: ông dành hẳn một phần của lõi chỉ để chứa các use case.

### Nó là gì

**Use case là một việc mà người dùng muốn làm cho xong.** Trong code, nó là đoạn *kể các bước* của việc đó: lấy đơn, giữ
hàng, thu tiền, lưu lại.

Giống một công thức nấu ăn. Công thức nói làm gì trước, làm gì sau. Nó không nói bếp nhà bạn là bếp ga hay bếp điện.

Muốn biết một thứ có phải use case không, đặt tên nó bằng một động từ rồi hỏi: *người dùng có tự yêu cầu đúng việc này, và
làm xong có thấy kết quả không?*

| Việc | Phải use case không? |
|------|----------------------|
| Xác nhận đơn | Phải. An bấm một nút, rồi biết đơn đã được nhận hay chưa |
| Thêm một món vào đơn | Phải. An bấm, rồi thấy món đó trong đơn |
| Xem đơn | Phải. Việc nhỏ vẫn là một việc |
| Giữ hàng cho đơn | Không. Không có nút nào cho việc đó, nó là một bước của "xác nhận đơn" |
| Ghi một dòng vào bảng `orders` | Không. Đó là cách làm, người dùng không biết bảng là gì |

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Một địa chỉ API | Địa chỉ API chỉ là một đường đi tới. Cùng một use case có thể được gọi từ web, từ dòng lệnh, từ test |
| Một class | `n-layer` cũng có đủ chín use case về đơn hàng, mỗi cái là một method. Tách thành class là chuyện sắp xếp |
| Thêm, xem, sửa, xoá một bảng | `save(order)` nói chuyện với database. "Huỷ đơn" nói chuyện với người |
| Quy tắc nghiệp vụ | Use case kể *thứ tự làm*. "Một dòng tối đa 10.000 cái" là *quy tắc*. Các bản `without-ddd` để chung hai thứ, phần IV sẽ tách ra |

### Trước và sau

Trước, chín việc chung một class. Ai cần một việc cũng phải mang theo đủ đồ của cả chín:

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
public class OrderService {
    // ...
    private final OrderJpaRepository orders;
    private final ProductJpaRepository products;
    private final PaymentAttemptJpaRepository paymentAttempts;
    private final InventoryService inventoryService;
    private final FakePaymentClient paymentClient;
```

Sau, mỗi việc một class. Câu hỏi của người mới có câu trả lời ngay khi mở thư mục:

```bash
ls -1 clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor
```

```text
AddOrderLineInteractor.java
CancelOrderInteractor.java
ConfirmOrderInteractor.java
CreateOrderInteractor.java
DeliverOrderInteractor.java
GetOrderInteractor.java
ListOrdersInteractor.java
ManageProductsInteractor.java
ManageStockInteractor.java
OrderTotals.java
RemoveOrderLineInteractor.java
ShipOrderInteractor.java
StockOperations.java
```

`Interactor` là tên mà Clean đặt cho class chạy một use case. Hai file không có đuôi đó là phần dùng chung cho nhiều việc.

Bên trong một interactor, các bước đọc từ trên xuống, có đánh số:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/ConfirmOrderInteractor.java -->
```java
        // 4. Giữ hàng trước khi thu tiền, để không thu tiền của đơn không có hàng.
        stock.reserve(order);

        // 5. Thu tiền. Cổng thanh toán hỏng thì exception làm rollback mọi thứ ở trên.
        ChargeResult chargeResult =
                payment.charge(input.idempotencyKey(), order.getTotal(), input.paymentToken());
```

Bạn đọc được đoạn này mà không cần biết hàng được giữ trong bảng nào, tiền được thu qua cổng nào.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Mở thư mục là thấy hệ thống làm được gì | 11 file có đuôi `Interactor`, tên file nào cũng bắt đầu bằng một động từ |
| Mỗi việc chỉ cầm đúng đồ nó cần | `OrderService` cầm 5 thứ cho mọi việc. `GetOrderInteractor` cầm 2, `ListOrdersInteractor` cầm 1 |
| Hai người sửa hai việc thì không đụng nhau | Huỷ đơn và xuất giao nằm ở hai file |

| Mất | Bằng chứng |
|-----|------------|
| Nhiều file | 3 service của `n-layer` thành 11 interactor, kèm 11 interface cửa vào |
| Việc một dòng cũng thành một class | `GetOrderInteractor` dài 32 dòng, việc thật chỉ là "tìm đơn, không thấy thì báo lỗi" |
| Phần dùng chung phải có chỗ riêng | Giữ hàng, trả hàng, trừ kho nằm trong `StockOperations`, vì cả ba việc xác nhận, huỷ, xuất giao đều cần |

### Khi nào dùng, khi nào thừa

**Nghĩ theo use case** thì lúc nào cũng nên. Trước khi viết, gọi tên được việc bằng một động từ là đã rõ hơn một nửa.

**Tách mỗi use case thành một class** thì nên khi service đã dài, hoặc khi các việc dùng những thứ rất khác nhau.

**Thừa khi** ứng dụng chỉ nhập, xem, sửa, xoá. Ngay trong bản Clean, năm thao tác với sản phẩm vẫn gom chung vào một
`ManageProductsInteractor`.

Use case nằm trong lõi. Nó cần có người gọi, và nó cần gọi người khác.

## 3. Cửa vào và cửa ra
<!-- khái niệm: Cửa vào và cửa ra -->

### Chuyện hỏng

Cửa hàng muốn nhận đơn từ một công cụ dòng lệnh, cho nhân viên bán tại quầy. Nghiệp vụ tạo đơn đã có sẵn trong `n-layer`,
tưởng chỉ việc gọi. Nhưng method đó nhận đúng cái object của web:

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
    public OrderResponse create(CreateOrderRequest request) {
```

`CreateOrderRequest` là khuôn của JSON gửi lên, có sẵn chú thích kiểm tra kiểu web như `@Email`. Công cụ dòng lệnh không có
JSON nào, mà vẫn phải dựng object đó. Còn chú thích thì không chạy, vì chỉ lớp web mới chạy chúng.

Phía bên kia cũng vậy. Service cầm thẳng class gọi cổng thanh toán, nên đổi cổng là mở file nghiệp vụ ra sửa.

Cả hai phía đều có chỗ để đi vào và đi ra, nhưng không ai viết ra chỗ đó **theo lời của nghiệp vụ**.

### Vì sao nó ra đời

Alistair Cockburn, năm 2005, muốn ứng dụng được người dùng, chương trình khác hay test tự động gọi như nhau, và chạy thử
được khi chưa có database. Cách làm là để ứng dụng nói chuyện với mọi thứ bên ngoài qua những cái cổng (*port*) do nó định ra. Chương
27 kể kỹ. Chương 5 đã cho bạn nửa phía ra của ý này, dưới tên đảo chiều phụ thuộc.

### Nó là gì

Lõi nói chuyện với bên ngoài theo hai chiều, nên có hai loại cửa. Mỗi cửa là một interface:

- **Cửa vào**: những việc lõi *nhận làm*. Bên ngoài gọi vào.
- **Cửa ra**: những việc lõi *cần người khác làm giúp*. Lõi gọi ra.

Giống cửa hàng: quầy phía trước để tiếp khách, cửa kho phía sau để nhận hàng của nhà cung cấp. Nội quy ở cả hai cửa đều do
cửa hàng viết.

(Hình đầu chương còn một cửa thứ ba, *cửa trả kết quả*. Nó là tuỳ chọn, chỉ bản Clean có, và có chỗ riêng ở mục 6.)

| | Cửa vào | Cửa ra |
|---|---------|--------|
| Ai viết interface | Lõi | Lõi |
| Ai gọi | Bên ngoài: controller, dòng lệnh, test | Use case |
| Ai hiện thực | Use case | Bên ngoài: JPA, cổng thanh toán, đồ giả |
| Có bắt buộc không, nếu muốn lõi đứng riêng? | **Không** | **Có** |
| Clean gọi là | Input boundary | Gateway |
| Hexagonal gọi là | Port in | Port out |
| Onion gọi là | Không có tên riêng, chỉ là interface | Không có tên riêng, chỉ là interface |

*Port* là cổng cắm, như cổng USB: thiết bị nào vừa khớp thì cắm vào được. *Boundary* là ranh giới. Hai chữ khác nhau, cùng
chỉ một thứ: interface ở mép của lõi.

Hàng "có bắt buộc không" là hàng đáng nhớ nhất. Ta xem từng cửa.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Một địa chỉ HTTP | Địa chỉ HTTP là cách web đi tới cửa. Cửa là interface mà lõi viết, không biết HTTP là gì |
| Interface bất kỳ | Chỉ interface nằm ở mép lõi mới là cửa. Interface giữa hai class cùng trong lõi thì không |
| Cổng mạng như 8080 | Cùng chữ *port*, không liên quan |

### Trước và sau

Trước là `n-layer` ở trên: cửa vào mang hình của web, cửa ra là một class cụ thể. Sau là ba bản `without-ddd`.

Chuyện công cụ dòng lệnh được chữa bởi **kiểu dữ liệu vào do lõi viết** (`ConfirmOrderInput` ở Clean, `...Command` ở hai bản
kia): bên gọi nào cũng dựng được mà không cần biết web. Còn đặt thêm một interface trước use case hay không là chuyện khác,
đoạn "Vì sao cửa vào không bắt buộc?" bên dưới nói.

#### Cửa ra: ba bản gần như một

Đây là cửa ra để lấy và lưu đơn, ở bản Clean:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/gateway/OrderGateway.java -->
```java
public interface OrderGateway {

    Optional<Order> findByNumber(String orderNumber);
    // ...
    Optional<Order> findByNumberForUpdate(String orderNumber);
    // ...
    void save(Order order);
}
```

Bỏ chú thích và các dòng `package`, `import`, rồi so với bản Hexagonal. Cả file chỉ khác một dòng (dòng `<` là Hexagonal,
dòng `>` là Clean):

```text
< public interface OrderRepository {
---
> public interface OrderGateway {
```

Bản Onion thì giống hệt bản Hexagonal, kể cả tên. Ba kiến trúc, một cửa ra, khác nhau một chữ.

Cửa ra **bắt buộc**, vì lý do đã học ở chương 5. Use case cần lưu đơn, nhưng không được nhắc tên JPA. Muốn gọi một người mà
không được nhắc tên thì phải có interface. (Nhớ lại phần "thừa khi" ở chương 5: ứng dụng nhỏ không cần lõi đứng riêng thì
cũng không cần cửa ra.)

#### Cửa vào: cùng vai, ba dáng

Cũng là việc xác nhận đơn, nhưng ở phía vào thì ba bản khác nhau thật:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/boundary/ConfirmOrderInputBoundary.java -->
```java
public interface ConfirmOrderInputBoundary {
    // ...
    void confirm(ConfirmOrderInput input, ConfirmOrderOutputBoundary output);
```

<!-- trích: hexagonal/without-ddd/application/src/main/java/com/example/shop/application/port/in/ConfirmOrderUseCase.java -->
```java
public interface ConfirmOrderUseCase {

    ConfirmOrderResult confirm(ConfirmOrderCommand command);
```

<!-- trích: onion/without-ddd/application-service/src/main/java/com/example/shop/application/OrderApplicationService.java -->
```java
public interface OrderApplicationService {

    OrderView createOrder(CreateOrderCommand command);
    // ...
    ConfirmOrderResult confirm(ConfirmOrderCommand command);
    // ...
    OrderView cancel(CancelOrderCommand command);
```

| Khác ở đâu | Clean | Hexagonal | Onion |
|------------|-------|-----------|-------|
| Chín việc về đơn hàng | Mỗi việc một cửa | Mỗi việc một cửa | Chín việc chung một cửa |
| Kết quả xác nhận đơn đi ra bằng cách nào | Đưa cho `output`, method trả về `void` | Trả về | Trả về |

(`...Input` và `...Command` là một: gói dữ liệu đi vào. `OrderView` là gói dữ liệu đi ra, mục 5 nói kỹ.)

Khác nhau như vậy là do cách viết trong repo này, phần lớn không phải luật của kiến trúc. Bản Hexagonal gom chín việc vào một
interface thì vẫn là Hexagonal. Hàng thứ hai có câu chuyện riêng, ở mục 6.

#### Vì sao cửa vào không bắt buộc?

Controller là hạ tầng, use case là lõi. Hạ tầng nhắc tên lõi thì mũi tên đã đi đúng chiều rồi. Controller gọi thẳng class
`ConfirmOrderInteractor` cũng không phạm luật nào của chương 5.

Vậy thêm cửa vào để làm gì?

- **Được:** controller chỉ thấy việc nó được nhờ, không thấy phần còn lại của class. Kẹp thêm được một lớp bọc ngoài, ví dụ lớp
  mở transaction theo cách 2 ở chương 6 (repo dùng cách khác). Test được controller với một use case giả, như `PresenterPerRequestTest` mà bạn sắp gặp ở mục 6.
- **Mất:** bản Clean có 11 cửa vào, cửa nào cũng chỉ có một class đứng sau. Đang đọc controller mà muốn tới code thật thì phải đi
  qua interface, thêm một lần bấm.

Dự án nhỏ bỏ cửa vào đi thì mất rất ít. Bỏ cửa ra thì mất cả lõi.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Lõi chạy thử được một mình | 35 test nghiệp vụ của `clean/without-ddd` chạy không cần database (chương 7) |
| Một cửa ra cắm được nhiều thứ | `hexagonal/with-ddd` có hai cổng thanh toán sau cùng một `PaymentPort` |

| Mất | Ví dụ |
|-----|-------|
| Thêm interface, phần lớn chỉ có một bản dùng thật | `OrderGateway` chỉ có một bản chạy thật là bản JPA |
| Đọc code phải đi qua interface mới tới chỗ làm thật | Từ controller tới use case là thêm một lần bấm |
| Cửa nói bằng kiểu của lõi, nên phải chép dữ liệu | Request của web được chép sang gói dữ liệu vào (mục 5) |

Cửa không tự kiểm dữ liệu. Ba bản `without-ddd` có cửa vào riêng, mà email sai vẫn chỉ bị chặn ở lớp web. Muốn lõi tự chặn
thì phải đặt câu kiểm trong lõi, là chuyện của phần IV.

### Khi nào dùng, khi nào thừa

**Cửa ra:** dùng khi muốn lõi không nhắc tên công nghệ, hoặc khi test cần đứng vào chỗ của nó.

**Kiểu dữ liệu vào riêng:** nên có khi từ hai loại bên gọi trở lên, như web và dòng lệnh.

**Interface cửa vào:** dùng khi cần kẹp một lớp bọc quanh việc đó, hoặc muốn bên gọi chỉ thấy đúng việc nó được nhờ.

**Thừa khi** ứng dụng nhỏ, một bên gọi, một database, không có ý định để lõi đứng riêng. Lúc đó controller gọi service và
service gọi repository là đủ.

Lõi đã nói bằng lời của mình: `save(order)`, `charge(...)`. Nhưng PostgreSQL không hiểu `save(order)`, còn cổng thanh toán
thì trả lời bằng thứ tiếng riêng của họ.

## 4. Adapter, người phiên dịch
<!-- khái niệm: Adapter -->

### Chuyện hỏng

Cửa hàng ký với một cổng thanh toán đời cũ, tên LegacyPay. Nó đòi số tiền ở dạng chữ có hai số lẻ, `"400000.00"`. Nó trả lời
bằng mã: `"00"` là thu được, `"51"` là thẻ bị từ chối. Bạn viết luôn vào use case:

<!-- minh hoạ -->
```java
LegacyPayResponse response = legacyPay.doTrx(
        new LegacyPayRequest(key, order.getTotal() + ".00", token));
if (response.rspCd().equals("51")) {
    order.setStatus(OrderStatus.PAYMENT_FAILED);
}
```

Nửa năm sau không ai nhớ 51 nghĩa là gì, mà số 51 thì đã nằm rải trong nhiều use case. Muốn bỏ LegacyPay thì phải tìm cho hết.

### Vì sao nó ra đời

Cuốn *Design Patterns* (1995) đã có một mẫu tên Adapter: hai class không khớp nhau thì đặt một class ở giữa để đổi lời gọi.
Năm 2005, Alistair Cockburn đem ý đó ra dùng cho cả ứng dụng. Mỗi thiết bị bên ngoài có một adapter, đổi lời của ứng dụng
thành tín hiệu mà thiết bị đó hiểu, và ngược lại. Ông còn nói rõ: người dùng, trang web, test tự động cũng chỉ là "bên
ngoài", nên chúng cũng cần adapter.

### Nó là gì

**Adapter là class đứng ở cửa, phía bên ngoài. Một tai nghe tiếng của lõi, một tai nghe tiếng của công nghệ. Việc của nó là
dịch.**

Giống cục chuyển ổ cắm khi đi nước ngoài. Máy sấy tóc không đổi, ổ điện của khách sạn không đổi. Chỉ cục chuyển biết cả hai
kiểu chân cắm.

Cửa nào cũng có người đứng dịch, kể cả cửa vào:

| Cửa | Bên ngoài nói | Lõi nói | Người dịch |
|-----|---------------|---------|------------|
| Vào | HTTP, JSON | `confirm(input, ...)` | `OrderController` |
| Ra, database | Bảng, dòng, SQL | `findByNumber(...)`, `save(order)` | `JpaOrderGateway` |
| Ra, thanh toán | `"400000.00"`, `"51"` | `charge(...)`, `Declined` | `LegacyPaymentAdapter` (ở `hexagonal/with-ddd`) |

Vậy controller mà bạn viết từ ngày đầu học Spring cũng là một adapter.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| **Gateway** | Tên chung cho object che việc nói chuyện với *một hệ thống ngoài*. Bản Clean đặt tên này cho **cửa ra**: `OrderGateway` là interface, `JpaOrderGateway` mới là adapter |
| **Repository** | Nơi *cất và lấy lại*, nhìn từ ngoài như một bộ sưu tập để trong bộ nhớ. Hexagonal và Onion đặt tên này cho cửa ra tới database: `OrderRepository` |
| Interface của Spring Data, như `OrderJpaRepository` | Đồ nghề mà adapter dùng ở bên trong. Lõi không biết nó tồn tại |
| Lớp bọc ngoài (decorator, chương 6) | Lớp bọc có **cùng** interface ở hai bên, chỉ làm thêm việc. Adapter có hai bên **khác** nhau |

Hai hàng đầu hay gây rối nhất, nên nhớ thế này: *gateway* và *repository* nói **việc gì**, còn *adapter* nói **đứng ở đâu**.
`JpaOrderGateway` vừa là một gateway, vừa là một adapter.

### Trước và sau

"Trước" là đoạn ở phần "Chuyện hỏng". Bản sau có thật trong `hexagonal/with-ddd`, bản duy nhất trong repo có cổng này. Adapter:

<!-- trích: hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/legacy/LegacyPaymentAdapter.java -->
```java
class LegacyPaymentAdapter implements PaymentPort {
    // ...
    public ChargeResult charge(String idempotencyKey, Money amount, String paymentToken) {
        LegacyPayRequest request = translator.toRequest(idempotencyKey, amount, paymentToken);
        return translator.toChargeResult(legacyPay.doTrx(request));
    }
```

(`Money` là một class nhỏ giữ số tiền, chương 16 nói kỹ.) Phần dịch để riêng trong một class:

<!-- trích: hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/legacy/LegacyPaymentTranslator.java -->
```java
    ChargeResult toChargeResult(LegacyPayResponse response) {
        return switch (response.rspCd()) {
            case SUCCESS -> new ChargeResult.Approved(response.trxNo());
            case INSUFFICIENT_FUNDS -> new ChargeResult.Declined("Thẻ bị từ chối.");
            // Mã lạ cũng coi là không biết kết quả: đoán "bị từ chối" có thể làm mất dấu tiền đã thu.
            default -> throw unavailable(response);
        };
    }
```

Số 51 giờ có tên, `INSUFFICIENT_FUNDS` (không đủ tiền), và không đi quá class này. Cửa hàng chỉ cần biết thẻ bị từ chối, nên
use case nhận về `Declined`, một chữ mà người bán cũng hiểu.

### Thử phá

Lõi có thật sự không biết gì về cổng thanh toán không? `hexagonal/with-ddd` có hai class chạy cùng một bộ 67 contract test,
chỉ khác cổng nào được bật: một bên là cổng giả mặc định, một bên là LegacyPay.

```bash
./gradlew :hexagonal:with-ddd:bootstrap:test --tests '*HexagonalApiTest*' --tests '*LegacyPaymentApiTest*'
```

Cả hai bên pass đủ 67. Đổi từ cổng này sang cổng kia chỉ là một dòng cấu hình, `shop.payment.provider=legacy`. Không dòng
nào trong lõi phải sửa.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Đổi công nghệ mà lõi đứng yên | Đổi cổng thanh toán bằng một dòng cấu hình, 67 contract test vẫn pass |
| Tiếng lạ dừng ở một chỗ | Ngoài class giả lập LegacyPay, trong code chạy thật chỉ `LegacyPaymentTranslator` biết mã 51 |

| Mất | Bằng chứng |
|-----|------------|
| Thêm class chỉ để dịch | Riêng `OrderMapper`, class đổi qua lại giữa `Order` và bảng, đã 95 dòng |
| Dịch sai thì lõi không biết | Mục 5 có một lỗi như vậy: thiếu một dòng dịch, test nghiệp vụ vẫn xanh hết |

### Khi nào dùng, khi nào thừa

**Dùng khi** bên ngoài nói khác tiếng của bạn, hoặc có ngày bị thay.

**Thừa khi** bên ngoài đã nói đúng tiếng của bạn và không ai định thay. `CreateOrderInteractor` cần biết giờ hiện tại, nó
nhận thẳng `java.time.Clock` của JDK. Không ai viết thêm một `ClockGateway` làm gì.

Controller đưa vào `input` và nhận về một `OrderOutput`. Vì sao lõi không đưa luôn `Order` ra cho gọn?

## 5. DTO, kiện hàng qua cửa
<!-- khái niệm: DTO -->

### Chuyện hỏng

Bạn đọc `OrderResponse` của `n-layer` và thấy nó chép gần như nguyên si `Order`. Bạn xoá nó đi, để controller trả thẳng `Order`.

Chạy thử thì nhận ngay lỗi 500. Các dòng của đơn được Hibernate đọc *trễ*: ai hỏi tới mới đọc. Khi Spring đổi `Order` ra
JSON thì transaction đã đóng, không đọc được nữa. Bạn sửa bằng một mẹo: gọi `order.getLines().size()` trong service để đọc
trước. Lần này chạy được, và vẫn ít code hơn.

Tháng sau, người bán xin một ô ghi chú nội bộ trên đơn. Bạn thêm một cột, một field, một getter. Tối đó An mở đơn của mình
ra xem. Đây là JSON thật khi tác giả làm đúng như vậy, rút bớt vài field:

```json
{
  "orderNumber": "ORD-00000001",
  "customerEmail": "an@example.com",
  "internalNote": "Khách hay đổi ý, gọi trước khi giao",
  "status": "DRAFT",
  "total": 400000
}
```

Không ai viết dòng nào bảo "gửi ghi chú này cho khách". Nó tự đi ra, vì entity có getter nào thì JSON có field đó.

### Vì sao nó ra đời

DTO là *data transfer object*. Theo mô tả của Martin Fowler năm 2003, nó sinh ra cho một chuyện khác: gọi qua mạng thì
chậm, nên gom hết dữ liệu cần thiết vào một object, gửi một lần. Về sau ông ghi thêm một cái lợi nữa: hình dạng dữ liệu gửi đi
nằm gọn một chỗ, muốn đổi thì biết đổi ở đâu. Cái lợi thứ hai mới là thứ ta cần ở đây.

Cũng chính ông, năm 2004, viết một bài cảnh báo: đừng dùng DTO giữa hai phần của cùng một chương trình. Ta sẽ quay lại lời cảnh
báo này, vì repo có phạm.

### Nó là gì

**DTO là object chỉ để chở dữ liệu qua một ranh giới.** Nó không có quy tắc, không nối với database, đưa cho ai cũng được.

Giống tờ biên nhận đưa cho khách. Hồ sơ đầy đủ của đơn vẫn nằm trong tủ. Biên nhận chỉ chép ra những gì khách được xem.

Chương 3 dùng một loại DTO cho mọi chỗ. Khi đã có lõi riêng thì có tới hai ranh giới, nên có hai loại:

| Ranh giới | Ai quyết định hình dạng | Ở bản Clean |
|-----------|-------------------------|-------------|
| Cửa của lõi | Lõi, theo việc nó làm | `ConfirmOrderInput`, `OrderOutput` |
| API | Phía web, theo lời hứa với khách | `ConfirmOrderRequest`, `OrderResponse` |

Hexagonal và Onion gọi loại thứ nhất là `ConfirmOrderCommand` và `OrderView`. **Coi chừng chữ "View" này**: `OrderView`
không phải phần hiển thị, nó là DTO của lõi, đúng vai của `OrderOutput`.

Loại thứ hai thì dễ hiểu, đó là câu chuyện vừa rồi. Còn vì sao cần loại thứ nhất, sao lõi không trả về `Order`? Vì ai cầm
được `Order` thì gọi được `order.setStatus(...)`. Controller mà đổi được trạng thái đơn thì mọi quy tắc trong use case thành
vô nghĩa. `OrderOutput` là bản chép chỉ để đọc.

Ở **cửa ra** thì khác: `orders.save(order)` đưa thẳng `Order`. Adapter lưu trữ được phép biết lõi, và nó cần đủ dữ liệu để lưu.

Đây cũng là chỗ trả món nợ của chương 4. Ở `n-layer`, `ship` là nghiệp vụ mà trả về `OrderResponse`, một object dựng cho
API. Ở `hexagonal/with-ddd`, use case xuất giao trả về `OrderView` của lõi, và chính controller đổi sang dạng của API:

<!-- trích: hexagonal/with-ddd/adapter-in-web/src/main/java/com/example/shop/adapter/web/OrderController.java -->
```java
        return OrderResponse.from(shipOrder.ship(new ShipOrderCommand(orderNumber)));
```

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Entity của JPA | Entity nối với database: sửa nó trong transaction là database đổi theo. Sửa một DTO thì chẳng có gì xảy ra |
| `Order` của lõi | `Order` sống lâu và đổi trạng thái. DTO chở xong là bỏ |
| `record` của Java | `record` chỉ là một cách viết class cho ngắn, rất hợp để viết DTO. Nhưng không phải `record` nào cũng là DTO |

### Trước và sau

Trước, controller đưa thẳng entity ra ngoài:

<!-- minh hoạ -->
```java
@GetMapping("/{orderNumber}")
public Order get(@PathVariable String orderNumber) {
    return orderService.get(orderNumber);
}
```

Sau, đi ra cái gì là do có người chọn, từng dòng một:

<!-- trích: n-layer/src/main/java/com/example/shop/dto/OrderResponse.java -->
```java
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getOrderNumber(),
                order.getStatus(),
                order.getCustomerEmail(),
                ShippingAddressDto.from(order.getShippingAddress()),
                order.getLines().stream().map(Line::from).toList(),
                order.getTotal(),
                order.getPaymentReference(),
                order.getVersion(),
                order.getCreatedAt());
    }
```

Thêm field `internalNote` vào `Order` thì đoạn này không đổi, và ghi chú ở lại trong nhà.

### Thử phá

Tác giả cho `n-layer` trả thẳng `Order` ở việc xem đơn, có kèm mẹo đọc trước, rồi thử ba thay đổi, mỗi lần một:

| Đổi gì ở phía trong | Khách nhận được gì |
|---------------------|--------------------|
| Thêm cột `internal_note`, có getter | Đọc được ghi chú nội bộ |
| Đổi tên field `customerEmail` thành `buyerEmail` | JSON cũng đổi tên theo. Contract test O1 fail |
| Thêm getter `getOrder()` vào `OrderLine` | Trong đơn có dòng, trong dòng có đơn, trong đơn lại có dòng... Mã 200, 38.905 ký tự, JSON đứt giữa chừng |

Dòng cuối dừng được là nhờ thư viện JSON tự chặn ở 500 tầng lồng nhau. Nó dừng khi mã 200 đã gửi đi rồi, nên khách tưởng là
thành công.

Rồi thử lại việc đổi tên field, lần này có DTO: mọi test pass, JSON không đổi một chữ.

### Dữ liệu đổi hình mấy lần?

Chép có giá của nó. Hãy đi theo dữ liệu của đơn hàng trong đúng một lần bấm "Xác nhận đơn" ở `clean/without-ddd`:

```mermaid
flowchart LR
    accTitle: Một request, chín lần đổi hình. Nét đứt là thư viện làm, mũi tên hai đầu tính hai lần
    A1["JSON"] -.-> A2["ConfirmOrder<br/>Request"] --> A3["ConfirmOrder<br/>Input"]
    B1["Dòng trong<br/>bảng"] <-.-> B2["OrderJpa<br/>Entity"] <--> B3["<b>Order</b>"]
    C1["<b>Order</b>"] --> C2["OrderOutput"] --> C3["OrderResponse"] -.-> C4["JSON"]
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    class A3,B3,C1,C2 loi
    class A1,A2,B1,B2,C3,C4 ngoai
```

Hàng trên là lúc vào. Hàng giữa là đọc đơn lên rồi lưu đơn xuống. Hàng dưới là lúc ra. Nét liền là code phải tự viết.

| Bản | Số lần đổi hình | Viết tay |
|-----|-----------------|----------|
| `n-layer` | 5 | 1 |
| `clean/without-ddd` | 9 | 5 |

(Bảng ở chương 3 có bốn chặng. Cộng thêm lần Hibernate lưu đơn xuống là năm.)

Bốn lần viết tay tăng thêm đó dễ sai. Tác giả xoá đúng một dòng trong `OrderMapper`, dòng chép mã giao dịch
`paymentReference` từ `Order` sang `OrderJpaEntity`:

| Nhóm test | Kết quả |
|-----------|---------|
| Trình biên dịch | Không nói gì |
| 35 test nghiệp vụ | Pass hết |
| 14 test công nghệ | Pass hết |
| 67 contract test | 4 fail: L6, L9, X2, C12 |

Hậu quả thì nặng: không còn mã giao dịch thì không hoàn tiền được, khách huỷ đơn là nhận lỗi 500.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Chỉ gửi ra thứ đã chọn | Ghi chú nội bộ không lọt ra |
| Bên trong đổi tên thoải mái | Đổi `customerEmail` ở `n-layer` mà mọi test vẫn pass |

| Mất | Bằng chứng |
|-----|------------|
| Thêm một trường là đi qua mọi trạm | Thử thêm ô "ghi chú" cho đơn: `n-layer` sửa 5 file. `clean/without-ddd` sửa 10 file, cộng 4 file test |
| Quên chép thì không ai nhắc | Bảng ngay trên: 49 test trong các module pass hết dù mất mã giao dịch |
| Đôi khi chép cho có | `OrderOutput` và `OrderResponse` của bản Clean hiện giống hệt nhau, từng field |
| Chép nửa vời thì vẫn lộ | `OrderResponse` của bản Clean dùng luôn `ShippingAddress` của lõi. Đổi tên một field trong đó là JSON vẫn đổi theo |

### Khi nào dùng, khi nào thừa

**Dùng khi** dữ liệu rời khỏi chương trình: ra API, ra file, sang hệ thống của người khác. Đây là chỗ gần như luôn đáng.

**Thừa khi** hai bên ở cùng một chương trình, cùng một nhóm sửa, và hình dạng giống nhau. Fowler nói thẳng rằng DTO kiểu đó có
hại, trừ khi màn hình cần một hình dạng khác hẳn với dữ liệu bên trong.

Bản Clean của repo phạm lời khuyên này có chủ ý ở hai chỗ, xem đơn và xác nhận đơn: `OrderResponse` hiện giống `OrderOutput`
mà vẫn được chép ra, để bạn thấy hai loại DTO đứng cạnh nhau. Sáu thao tác còn lại trả về một đơn thì theo lời khuyên:
`OrderController` đưa thẳng `OrderOutput` ra làm JSON. Cái giá của cách đó: ở sáu thao tác này, đổi tên một trường của
`OrderOutput` là đổi luôn API.

`OrderOutput` ra tới phía web rồi. Từ đó tới màn hình của An còn một bước nữa.

## 6. Presenter, người trình bày
<!-- khái niệm: Presenter -->

### Chuyện hỏng

Màn hình cần chữ `400.000đ`, không cần số `400000`. Người làm giao diện nhờ bạn sửa cho tiện. Bạn sửa ở nơi gần nhất: đổi `total`
trong `OrderOutput` từ số sang chữ.

Màn hình đẹp ngay. Hôm sau kế toán báo hỏng: chương trình cộng doanh thu cũng dùng use case xem đơn. Giờ nó phải gỡ dấu chấm và
chữ "đ" ra khỏi `400.000đ` thì mới cộng được.

Lỗi nằm ở chỗ: lõi đã đi lo chuyện *trông ra sao*. Việc đó phải nằm ở phía ngoài.

### Vì sao nó ra đời

Vai này có từ thập niên 1990, trong một kiểu làm giao diện tên Model-View-Presenter ở IBM và Taligent. Màn hình chỉ
việc vẽ, còn phần suy nghĩ giao cho một object riêng gọi là presenter.

Năm 2012, Martin đưa presenter vào hình vẽ Clean Architecture của ông, đặt ở ngoài lõi. Ông chỉ ra một chỗ khó: use case phải gọi
presenter để báo kết quả, mà lõi thì không được nhắc tên bên ngoài. Lời giải vẫn là một interface do lõi viết.

### Nó là gì

**Presenter nhận kết quả của use case và đổi thành thứ sẵn sàng để hiển thị.** Use case nói *chuyện gì đã xảy ra*. Presenter chọn
*nói lại thế nào* cho người xem.

Giống phòng xét nghiệm. Máy cho ra con số 5,4. Người ở quầy ghi vào phiếu "đường huyết: bình thường" rồi mới đưa bệnh nhân.
Phiếu cho bác sĩ thì ghi khác.

Kết quả ra khỏi use case bằng một trong hai cách:

```mermaid
flowchart LR
    accTitle: Nét liền là lời gọi, nét đứt là kết quả về tới controller
    subgraph H["Cách 2: đẩy ra"]
        C2["Controller"] -->|"gọi"| U2["Use case"]
        U2 -->|"báo"| R(["Cửa trả<br/>kết quả"])
        R --> P["Presenter"]
        P -.->|"kết quả"| C2
    end
    subgraph M["Cách 1: trả về"]
        C1["Controller"] -->|"gọi"| U1["Use case"]
        U1 -.->|"kết quả"| C1
    end
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    class U1,U2,R loi
    class C1,C2,P ngoai
```

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Controller | Controller dịch chiều **vào**. Presenter dịch chiều **ra** |
| View | View là phần vẽ ra: trang HTML, màn hình điện thoại. Presenter chuẩn bị sẵn để view chỉ còn việc vẽ |
| DTO, và `OrderResponse.from(...)` | DTO là món hàng, presenter là người gói. Đổi `total` ra chữ ngay trong `OrderResponse.from(...)` cũng chữa được chuyện hỏng ở trên, và với API đơn giản thế là đủ. Presenter là chỗ để gom khi việc gói đó nhiều lên, hoặc khi có nhiều kiểu gói |
| Cửa ra ở mục 3 | Ở cửa ra, lõi gọi để *lấy* hoặc *nhờ* một việc nó cần. Ở cửa trả kết quả, lõi chỉ *báo*, không đợi gì về |

### Trước và sau

Cùng một việc: thẻ bị từ chối thì khách nhận mã 402. Cách 1, bản Hexagonal: use case trả về, controller tự đổi:

<!-- trích: hexagonal/without-ddd/adapter-in-web/src/main/java/com/example/shop/adapter/web/OrderController.java -->
```java
        return switch (confirmOrder.confirm(command)) {
            case Confirmed(OrderView order) -> order;
            case PaymentDeclined(String number, String reason) ->
                    throw new PaymentDeclinedException(number, reason);
        };
```

Cách 2, bản Clean. Lõi viết ra một cửa, mỗi kết cục là một method:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/boundary/ConfirmOrderOutputBoundary.java -->
```java
public interface ConfirmOrderOutputBoundary {

    void confirmed(OrderOutput order);
    // ...
    void paymentDeclined(String orderNumber, String reason);
}
```

Presenter ở phía web hiện thực cửa đó, và nhớ kết quả lại:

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
```

Controller tạo presenter, đưa cho use case, rồi hỏi lại presenter:

<!-- trích: clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/web/OrderController.java -->
```java
        ConfirmOrderPresenter presenter = new ConfirmOrderPresenter();
        confirmOrder.confirm(
                new ConfirmOrderInput(orderNumber, idempotencyKey, request.paymentToken()),
                presenter);
        return presenter.response();
```

Hai cách cùng pass 67 contract test. Ở cả hai, lõi không biết số 402 là gì.

**Vì sao trong Spring MVC nó trông thừa?** Vì Spring đã làm sẵn phần lớn việc hiển thị: controller `return` một object là Spring
đổi thành JSON. Ở cách 2, use case đẩy kết quả sang presenter, nhưng Spring vẫn đợi controller `return`. Thế là controller phải
quay lại lấy về, đi một vòng để tới đúng chỗ cũ.

### Thử phá

Presenter nhớ kết quả trong field, nên mỗi request phải có một presenter mới. Nếu ai đó "tối ưu", chỉ tạo một cái rồi dùng
chung cho mọi request thì sao? Tác giả thử với từng presenter:

| Dùng chung cái nào | Ai phát hiện |
|--------------------|--------------|
| `GetOrderPresenter` | 67 contract test pass hết. Chỉ `PresenterPerRequestTest` fail: khách hỏi đơn A mà nhận đơn B |
| `ConfirmOrderPresenter` | 14 contract test fail. Một thẻ bị từ chối là từ đó về sau khách nào xác nhận cũng nhận 402 |

Lỗi ở hàng đầu đáng sợ hơn, vì nó chỉ hiện ra khi hai khách xem đơn đúng cùng một lúc. Bản trả về thì không có cái bẫy này:
không có chỗ nào để nhớ nhầm.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Thêm một kiểu hiển thị mà không sửa use case | Bài tập 3: in biên nhận bằng chữ, chỉ thêm một class |
| Không quên được kết cục nào | Presenter thiếu `paymentDeclined` thì không biên dịch được. Bản dùng `switch` ở trên cũng có cái lợi này |

| Mất | Bằng chứng |
|-----|------------|
| Thêm code cho cùng một kết quả | Cách 1 là 5 dòng `switch` trong controller. Cách 2 thêm một interface và một class 42 dòng |
| Thêm một chỗ dễ sai | Dùng chung presenter là khách này thấy đơn của khách kia |
| Khó đọc hơn | `confirm` trả về `void`, phải đi tìm xem kết quả rơi vào đâu |

### Khi nào dùng, khi nào thừa

**Dùng khi** cùng một kết quả có nhiều cách hiện: trang web, ứng dụng điện thoại, phiếu in. Hoặc khi phần hiển thị đủ rối để
cần test riêng.

**Thừa khi** chỉ là một API trả JSON. Trả kết quả về là đủ. Chính bản Clean trong repo cũng chỉ làm presenter cho hai việc, để bạn
thấy nó ra sao.

Vậy là đủ các vai. Trước khi xem bảng tên, cần gỡ hai chữ mà mỗi người dùng một kiểu.

## 7. Nhiều "Entity", nhiều "Service"

### Ba chữ "Entity"

Đọc bài trên mạng thấy "entity không được biết database", bạn thấy lạ: `@Entity` là của JPA kia mà? Hai câu đó nói về hai
thứ khác nhau.

| "Entity" của | Nghĩa là | Hỏi thế nào cho ra | Dạy ở |
|--------------|----------|--------------------|-------|
| JPA | Object ứng với một dòng trong bảng | Nó có bảng không? | Chương 3 |
| DDD | Thứ có danh tính riêng, đổi nội dung vẫn là nó | Hai cái giống hệt nhau có vẫn là hai không? | Chương 17 |
| Clean | Thứ nằm ở phần trong cùng của lõi, mang những quy tắc chung nhất của nghiệp vụ | Nó có ở module `entities` không? | Chương 25 |

Lấy ba class có thật ở `clean/with-ddd` ra hỏi:

| Class | JPA | DDD | Clean |
|-------|-----|-----|-------|
| `Order` | Không | **Phải**: hai đơn cùng mua một áo vẫn là hai đơn | **Phải** |
| `Money` | Không | Không: 200.000đ nào cũng là 200.000đ | **Phải** |
| `OrderJpaEntity` | **Phải** | Không | Không |

Vậy câu trên mạng nói về entity của Clean hoặc của DDD. Từ đây sách luôn ghi rõ là entity của ai.

Bảng này lấy bản có DDD. Ở `clean/without-ddd`, `Order` cũng nằm trong module `entities`, nhưng chỉ có dữ liệu, quy tắc thì
ở use case. Đó là chỗ repo **cố ý lệch** với lời của Martin, để sau này so được xem DDD đem lại gì.

### Ba chữ "Service"

| "Service" nghĩa là | Class trong repo |
|--------------------|------------------|
| Người kể các bước của use case | `OrderService` (`n-layer`), `ConfirmOrderService` (Hexagonal), `DefaultOrderApplicationService` (Onion) |
| Quy tắc nghiệp vụ cần nhiều object, không object nào giữ một mình | `DiscountService` (`hexagonal/with-ddd`), chương 34 |
| Một hệ thống ngoài, nhìn từ trong lõi | `PaymentService` (Onion): là cửa ra, đúng vai của `PaymentGateway` bên Clean |

Các class ở hàng đầu lấy từ những bản chưa dùng DDD, nên chúng vừa kể bước vừa giữ luôn quy tắc. Phần IV tách hai việc đó ra.

Còn `@Service` của Spring thì không nói vai nào cả. Nó chỉ bảo Spring tạo object này giúp, như chương 6 đã thấy.

Gặp chữ "service" ở bất cứ đâu, hãy hỏi: nó *kể các bước*, *giữ quy tắc*, hay *nói chuyện với bên ngoài*? Một class làm cả
ba, như `OrderService` của `n-layer`, thì khó gọi tên, và cũng khó sửa.

## 8. Ai đặt ra mấy cái tên này?

```mermaid
flowchart LR
    accTitle: Ba kiến trúc theo năm ra đời
    H["<b>2005</b><br/>Hexagonal<br/>Alistair Cockburn"] --> O["<b>2008</b><br/>Onion<br/>Jeffrey Palermo"] --> C["<b>2012</b><br/>Clean<br/>Robert C. Martin"]
    classDef moc fill:#fff3d6,stroke:#b8860b
    class H,O,C moc
```

| Kiến trúc | Bực mình vì chuyện gì | Đóng góp chính |
|-----------|-----------------------|----------------|
| Hexagonal | Nghiệp vụ lẫn vào giao diện, dính vào database, nên không test riêng được | Chỉ còn hai vùng: **trong** và **ngoài**. Người dùng, database, test đều là "ngoài", đi qua cửa và adapter |
| Onion | Ứng dụng nào cũng xây quanh database | Phần trong được chia tiếp và **xếp thành vòng**, đơn hàng và kho ở giữa. Mọi phụ thuộc hướng vào tâm |
| Clean | Nhiều kiến trúc cùng một ý mà mỗi cái nói một kiểu | **Gom lại và đặt tên** cho từng vai: use case, controller, presenter, gateway. Gọi tên luật chung là Dependency Rule |

Ba tác giả không giấu chuyện này. Palermo viết rằng ý của ông không hẳn mới, ông chỉ đặt cho nó một cái tên để mọi người dễ
nói chuyện. Martin mở đầu bằng việc kể ra các kiến trúc đi trước, trong đó có cả Hexagonal và Onion.

Palermo còn nói thêm một câu đáng nhớ: Onion không hợp với các trang web nhỏ.

Sách này không dạy theo năm ra đời: bắt đầu từ Clean, rồi Hexagonal, rồi Onion. Lý do là Clean đặt tên cho nhiều vai nhất. Gặp đủ các vai ở
đó rồi thì Hexagonal và Onion chủ yếu là chuyện đổi tên, gom bớt, và nhấn vào chỗ khác.

### Một vai, bốn cái tên

Việc vẫn là "xác nhận đơn". Tên nào trong bảng cũng là class có thật, lấy từ `n-layer` và ba bản `without-ddd`.

Phía vào, đường đi của request:

| Vai | N-Layer | Clean | Hexagonal | Onion |
|-----|---------|-------|-----------|-------|
| Dịch HTTP vào trong | `OrderController` | `OrderController` | `OrderController` | `OrderController` |
| Cửa vào | không có | `ConfirmOrderInputBoundary` | `ConfirmOrderUseCase` | `OrderApplicationService` |
| Kể các bước | `OrderService` | `ConfirmOrderInteractor` | `ConfirmOrderService` | `DefaultOrderApplicationService` |
| Dữ liệu đi vào lõi | ba tham số rời | `ConfirmOrderInput` | `ConfirmOrderCommand` | `ConfirmOrderCommand` |
| Dữ liệu đơn ra khỏi lõi | `OrderResponse` | `OrderOutput` | `OrderView` | `OrderView` |
| Cửa trả kết quả | không có | `ConfirmOrderOutputBoundary` | không có, trả về thẳng | không có, trả về thẳng |
| Trình bày kết quả | controller | `ConfirmOrderPresenter` | controller | controller |

Phía ra, đường tới database và cổng thanh toán:

| Vai | N-Layer | Clean | Hexagonal | Onion |
|-----|---------|-------|-----------|-------|
| Cửa ra tới database | không có | `OrderGateway` | `OrderRepository` | `OrderRepository` |
| Adapter cho database | `OrderJpaRepository` | `JpaOrderGateway` | `JpaOrderPersistenceAdapter` | `JpaOrderRepository` |
| Cửa ra tới thanh toán | không có | `PaymentGateway` | `PaymentPort` | `PaymentService` |
| Adapter cho thanh toán | `FakePaymentClient` | `FakePaymentGateway` | `FakePaymentAdapter` | `FakePaymentService` |

Coi chừng hai tên gần như trùng nhau: `JpaOrderRepository` là adapter của Onion, còn `OrderJpaRepository` là interface của
Spring Data mà adapter bên Clean và Hexagonal dùng ở bên trong.

Để ý cột N-Layer: các ô "không có" đều là các cửa. Đó là khác biệt lớn nhất giữa N-Layer và ba kiến trúc kia, hơn mọi chuyện
tên gọi. (Ô "Adapter cho database" của N-Layer cũng chỉ là gần đúng: `OrderJpaRepository` không dịch gì, vì service dùng
thẳng entity của JPA.)

Bây giờ thử lấy tay che cột đầu, nhìn một hàng bất kỳ và nói xem đó là vai gì. Làm được thì bạn đã sẵn sàng cho phần V. Bảng
này sẽ quay lại ở các chương 25 tới 32.

Phần II kết thúc ở đây. Năm chương của phần này trả lời câu hỏi *code đặt ở đâu, ai được gọi ai*. Còn một câu hỏi lớn chưa đụng
tới: *một "đơn hàng" thật ra là gì, và ai có quyền trả lời câu đó?* Không kiến trúc nào trả lời giúp bạn. Đó là việc của phần III.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Học thuộc tên thay vì vai | Sang dự án khác, tên khác là lạc | Hỏi: nó kể bước, là cửa, là người dịch, hay là người trình bày? |
| Mọi class đều phải có interface | Gấp đôi số file, không được gì | Cần ở cửa ra, khi muốn lõi đứng riêng. Cửa vào thì tuỳ. Trong lõi gọi nhau thì không cần |
| Đặt quy tắc vào adapter | Đổi công nghệ là mất quy tắc | Adapter chỉ dịch. Thấy `if` về nghiệp vụ trong đó thì chuyển vào lõi |
| Để mã lỗi của hệ thống ngoài lọt vào lõi | `"51"` nằm rải khắp nơi | Đổi sang lời của mình ngay ở cửa |
| Trả entity ra làm JSON | Lộ dữ liệu, đổi tên field là vỡ API | Có DTO ở API |
| Chép DTO ở mọi chỗ cho "đúng bài" | Thêm một trường sửa cả chục file | Hai bên giống hệt nhau và cùng một nhóm sửa thì dùng chung |
| Biến presenter thành bean dùng chung | Khách này thấy đơn của khách kia | Mỗi request một presenter, hoặc trả kết quả về cho xong |

## Bài tập

Bài nào sửa code thì làm xong chạy `git restore clean`, và xoá những file bạn đã thêm.

1. **Đoán vai.** Chỉ nhìn tên, đoán vai của từng class rồi mở ra kiểm tra: `SequenceOrderNumberGenerator`, `StockGateway`,
   `ApiExceptionHandler` (cả ba ở `clean/without-ddd`), `GetOrderUseCase`, `OrderView`, `JpaStockPersistenceAdapter` (cả ba ở
   `hexagonal/without-ddd`).
2. **DTO hay không?** Với mỗi trường hợp, nói có nên thêm DTO không, và vì sao: (a) API cho ứng dụng điện thoại của cửa hàng; (b) hai
   package trong cùng một module, cùng một nhóm sửa; (c) file CSV gửi cho kế toán mỗi tối; (d) màn hình tổng hợp lấy tên khách từ
   chỗ này, tổng tiền từ chỗ kia.
3. **Người trình bày thứ hai.** Ở `clean/without-ddd`, trong package `adapters.web`, viết `ReceiptPresenter` cho ra một câu chữ thay
   vì JSON: `Đơn ORD-1 đã xác nhận, tổng 400.000đ`, hoặc `Đơn ORD-1 chưa thanh toán được: ...`. Viết test cho nó, không cần Spring: đặt test cùng package vì presenter không `public`, còn cách dựng một `OrderOutput` thì xem trong `PresenterPerRequestTest`. Chạy bằng `./gradlew :clean:without-ddd:interface-adapters:test --tests '*ReceiptPresenterTest*'`.
   Bạn có phải sửa gì trong `use-cases` không? Thử xoá method `paymentDeclined` xem chuyện gì xảy ra.
4. **Dòng chép bị quên.** Trong `OrderMapper` của `clean/without-ddd`, xoá dòng
   `entity.paymentReference = order.getPaymentReference();`. Chạy `./gradlew -p clean/without-ddd check --continue`. Rồi viết thêm
   một test trong `JpaGatewayTest` để lần sau lỗi này bị bắt ngay ở module `interface-adapters`.

## Tự kiểm tra

1. Vì sao cửa ra bắt buộc phải là interface, còn cửa vào thì không?
2. `JpaOrderGateway` là gateway hay là adapter?
3. "Giữ hàng cho đơn" có phải là một use case không? Vì sao?
4. Trả thẳng entity ra JSON thì có thể hỏng những gì? Kể hai chuyện.
5. Một bài viết nói "service không được gọi database". Bạn cần hỏi lại điều gì trước khi đồng ý?

Đáp án: [phụ lục đáp án, chương 8](phu-luc-dap-an.md#chương-8).

## Đọc thêm

- Alistair Cockburn, [Hexagonal Architecture](https://alistair.cockburn.us/hexagonal-architecture/), 2005. Chữ *port* và *adapter* bắt đầu từ
  đây.
- Jeffrey Palermo, [The Onion Architecture, phần 1](https://jeffreypalermo.com/2008/07/the-onion-architecture-part-1/), 2008. Ngắn, có hình các
  vòng.
- Robert C. Martin, [The Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html), 2012. Đọc đoạn cuối, về cái gì
  được mang qua ranh giới.
- Martin Fowler, [Data Transfer Object](https://martinfowler.com/eaaCatalog/dataTransferObject.html), 2003, và
  [LocalDTO](https://martinfowler.com/bliki/LocalDTO.html), 2004. Đọc cả hai: vì sao có nó, và khi nào đừng dùng.
- Martin Fowler, [Use Case](https://martinfowler.com/bliki/UseCase.html), 2004. Nửa trang.
