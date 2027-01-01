# DDD chiến thuật: viết model

Phần trước đã vẽ xong ranh giới: cửa hàng có vùng Ordering lo đơn hàng, vùng Inventory lo tồn kho. Phần này bước vào
**bên trong** một vùng và trả lời một câu hỏi duy nhất:

> Viết class `Order` thế nào để **không ai, ở bất cứ đâu, phá được luật của đơn hàng?**

Cả phần đi theo một đơn hàng: đơn của khách tên An, mua hai áo thun giá 200.000đ. Mỗi mục giải quyết một vấn đề mà
mục trước để lại.

```mermaid
flowchart TD
    accTitle: Con đường của phần này. Mỗi bước vá một lỗ hổng của bước trước
    A["Luật nằm rải rác, ai cũng phá được (T1)"]
    B["Giá trị luôn hợp lệ: <b>Value Object</b> (T2 đến T4)"]
    C["Đơn có danh tính, tự giữ luật: <b>Entity, Invariant</b> (T5 đến T7)"]
    D["Đơn và các dòng luôn khớp nhau: <b>Aggregate</b> (T8 đến T10)"]
    E["Luật không thuộc riêng đơn nào: <b>Domain Service, Policy</b> (T11, T12)"]
    F["Lưu, lấy ra, điều phối: <b>Repository, Application Service</b> (T13 đến T15)"]
    G["Báo cho nơi khác, nhiều người cùng sửa: <b>Domain Event, khoá</b> (T16 đến T20)"]
    A --> B --> C --> D --> E --> F --> G
    classDef hong fill:#f3e3e3,stroke:#a05252
    class A hong
```

Trong phần này, "trước" là code ở [clean/without-ddd](../../clean/without-ddd), "sau" là
[clean/with-ddd](../../clean/with-ddd). Hai bản làm cùng một việc và cùng qua 67 contract test, nên khác nhau chỗ nào
là khác vì cách viết, không phải vì tính năng.

---

## T1. Anemic và Rich Domain Model: luật nằm ở đâu

**Chuyện hỏng.** Đây là class `Order` của bản chưa dùng DDD, lược bớt:

<!-- trích: clean/without-ddd/entities/src/main/java/com/example/shop/entities/Order.java -->
```java
public class Order {
    // ...
    private final List<OrderLine> lines;
    private OrderStatus status;
    private long total;
    // ...
    public List<OrderLine> getLines() {
        return lines;
    }
    // ...
    public void setStatus(OrderStatus status) {
        this.status = status;
    }
    // ...
    public void setTotal(long total) {
        this.total = total;
    }
```

Class này không biết luật nào cả. Ai đó phải biết thay nó. Ở đây là use case "thêm dòng":

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/AddOrderLineInteractor.java -->
```java
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new OrderNotEditableException(order.getOrderNumber());
        }
        // ... tìm sản phẩm, thêm dòng vào order.getLines()
        OrderTotals.recalculate(order);
        orders.save(order);
```

Và use case "xoá dòng" phải nhớ đúng hai việc đó một lần nữa:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/RemoveOrderLineInteractor.java -->
```java
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new OrderNotEditableException(order.getOrderNumber());
        }
        // ... xoá dòng khỏi order.getLines()
        OrderTotals.recalculate(order);
        orders.save(order);
```

Tháng sau, một bạn mới viết use case "đổi số lượng":

<!-- minh hoạ -->
```java
// minh hoạ: biên dịch được, chạy được, và sai hai chỗ
order.getLines().getFirst().setQuantity(5);
orders.save(order);
```

Bạn ấy quên hỏi đơn còn là nháp không, và quên tính lại tổng. Đơn của An đã trả 400.000đ giờ ghi năm áo mà tổng vẫn
400.000đ. Không có lỗi nào hiện ra. Kế toán phát hiện vào cuối tháng.

**Là gì.** Class chỉ có dữ liệu, còn luật ở nơi khác, gọi là **Anemic Domain Model** (model thiếu máu). Class tự giữ
luật của mình gọi là **Rich Domain Model** (model dày).

**Sau.** Trong bản có DDD, `Order` không có setter nào. Muốn thêm hàng chỉ có một cách:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    /** Sản phẩm đã có thì cộng số lượng, giữ giá cũ (R7). Mỗi dòng tối đa 10.000 (R4). */
    public void addLine(ProductSnapshot product, Quantity quantity) {
        ensureEditable();
        int index = indexOf(product.sku());
        if (index < 0) {
            requireWithinLimit(quantity);
            lines.add(
                    new OrderLine(product.sku(), product.name(), product.unitPrice(), quantity));
        } else {
            OrderLine existing = lines.get(index);
            Quantity total = existing.quantity().add(quantity);
            requireWithinLimit(total);
            lines.set(index, existing.withQuantity(total));
        }
    }
```

Bạn mới kia không thể quên kiểm tra, vì không còn cách nào khác để sửa dòng. Còn tổng tiền thì không ai phải nhớ tính
lại, vì nó không được lưu trong `Order` nữa mà luôn tính từ các dòng:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    /** Luôn tính từ các dòng, nên không bao giờ lệch (R8). */
    public Money total() {
        return lines.stream().map(OrderLine::lineTotal).reduce(Money.ZERO, Money::add);
    }
```

**Đếm thử.** Ở bản trước, câu hỏi về `getStatus()` nằm trong 6 use case, và 4 use case gọi `setStatus`. Ở bản sau, tất
cả nằm trong một file `Order.java`.

**Được gì, mất gì**

- **Được:** mỗi luật có một chỗ, use case mới tự động tuân theo.
- **Mất:** phải nghĩ kỹ xem luật thuộc về ai, và phải viết phần chuyển đổi khi lưu xuống database (T14).

**Khi nào thừa.** Màn hình chỉ nhập và xem, không có luật gì để giữ. Lúc đó class chỉ có dữ liệu là hợp lý.

> **Lợi ích này từ đâu ra?** Từ rich model, không phải từ DDD. Bạn viết `Order` như trên trong N-Layer cũng được. DDD
> cho thêm phần còn lại: tên gọi nào, ranh giới ở đâu.

Trong `addLine` có hai kiểu lạ: `Quantity` và `Money`. Vì sao không dùng `int` và `long` cho nhanh? Đó là mục sau.

## T2. Value Object: giá trị đã tạo được thì hợp lệ

**Chuyện hỏng.** Trong bản chưa dùng DDD, tiền là `long`, số lượng là `int`, email là `String`. Vì ai cũng truyền
được bất cứ số nào, mỗi nơi phải tự kiểm tra:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/AddOrderLineInteractor.java -->
```java
        if (command.quantity() < 1 || newQuantity > MAX_QUANTITY_PER_LINE) {
            throw new QuantityLimitExceededException(MAX_QUANTITY_PER_LINE);
        }
```

Nơi nào quên thì số âm đi thẳng xuống database.

**Là gì.** **Value Object** là object được nhận ra bằng **giá trị** của nó. Nó có ba tính chất:

1. **Tạo được là hợp lệ.** Kiểm tra nằm ngay trong constructor.
2. **Không đổi được.** Muốn giá trị khác thì tạo object khác.
3. **Bằng nhau khi giá trị bằng nhau.** Như hai tờ 10.000 đồng, tờ nào cũng được.

`record` của Java cho sẵn điều 2 và 3. Bạn chỉ viết điều 1:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Money.java -->
```java
public record Money(long amount) {

    public static final Money ZERO = new Money(0);

    public Money {
        if (amount < 0) {
            throw new InvalidValueException("Số tiền không được âm.");
        }
    }
```

Đoạn `public Money { ... }` không có danh sách tham số là *compact constructor*: nó chạy trước khi gán giá trị. Có số
âm thì ném lỗi, object không bao giờ ra đời.

**Trong repo.** Mỗi value object giữ một luật nhỏ:

| Value Object | Luật nó giữ |
|--------------|-------------|
| `Money` | Không âm |
| `Quantity` | Từ 1 trở lên |
| `Sku`, `OrderNumber` | Không trống |
| `EmailAddress` | Có ký tự `@` |
| `Address` | Đủ tên, điện thoại, đường, thành phố |

`Address` cho thấy value object không nhất thiết chỉ có một trường:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Address.java -->
```java
public record Address(String recipientName, String phone, String street, String city) {

    public Address {
        require(recipientName, "Tên người nhận");
        require(phone, "Số điện thoại");
        require(street, "Địa chỉ");
        require(city, "Thành phố");
    }
```

**Ví dụ bên ngoài.** `RouteSpecification` trong [dddsample-core](https://github.com/citerus/dddsample-core) là yêu cầu
vận chuyển: từ đâu, tới đâu, hạn khi nào. Luật "điểm đi khác điểm đến" cần nhìn hai trường cùng lúc, nên không trường
nào tự giữ được. Gom chúng vào một value object thì luật có chỗ ở:

<!-- nguồn ngoài: dddsample src/main/java/se/citerus/dddsample/domain/model/cargo/RouteSpecification.java -->
```java
  public RouteSpecification(final Location origin, final Location destination, final Instant arrivalDeadline) {
    Objects.requireNonNull(origin, "Origin is required");
    Objects.requireNonNull(destination, "Destination is required");
    Objects.requireNonNull(arrivalDeadline, "Arrival deadline is required");
    Validate.isTrue(!origin.sameIdentityAs(destination), "Origin and destination can't be the same: " + origin);
```

**Được gì, mất gì**

- **Được:** nhận một `Money` trong tay là biết nó hợp lệ, khỏi kiểm tra lại.
- **Mất:** thêm class, và phải đổi qua lại với kiểu của database.

**Lỗi hay gặp.** Value object có setter. Hoặc value object rỗng: `record Name(String value) {}` không kiểm tra gì,
không có method nào.

## T3. Primitive Obsession: khi mọi thứ đều là long và String

Value object còn chặn được một loại lỗi khác, loại mà kiểm tra giá trị không thấy.

**Chuyện hỏng.** Hãy tìm lỗi trong đoạn này:

<!-- minh hoạ -->
```java
// minh hoạ
void addLine(String orderNumber, String sku, long price, long quantity) { ... }

addLine("AO-THUN", "ORD-00000001", 2, 200_000);
```

Hai chuỗi bị đảo, hai số cũng bị đảo. Đơn bán 200.000 cái áo giá 2 đồng. Compiler không nói gì, vì với nó
`String` nào cũng như `String` nào.

**Là gì.** **Primitive Obsession** (nghiện kiểu cơ bản) là thói quen dùng `long`, `String` cho mọi khái niệm.

**Sau.** Mỗi khái niệm một kiểu:

<!-- minh hoạ -->
```java
// minh hoạ: đảo thứ tự là không biên dịch được
void addLine(OrderNumber number, Sku sku, Money price, Quantity quantity) { ... }
```

Lỗi chuyển từ "khách gọi điện phàn nàn" sang "gạch đỏ trong IDE".

**Đừng quá đà.** Ghi chú tự do của khách không có luật nào và không lẫn được với gì. `String` là đủ. Trong repo,
`productName` của một dòng đơn vẫn là `String`.

## T4. Hàm không tác dụng phụ: tính mà không làm đổi ai

**Chuyện hỏng.** Nếu `Money` có `setAmount`, hai dòng đơn dùng chung một object tiền thì sửa giá dòng này, dòng kia đổi
theo. Lỗi loại này rất khó tìm vì chỗ sai và chỗ hỏng cách xa nhau.

**Là gì.** **Side-Effect-Free Function** là hàm chỉ trả về kết quả, không thay đổi gì. Value object nên chỉ có loại
hàm này:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Money.java -->
```java
    /** Trả về số mới. Hai số cũ không đổi. */
    public Money add(Money other) {
        return new Money(Math.addExact(amount, other.amount));
    }

    public Money times(Quantity quantity) {
        return new Money(Math.multiplyExact(amount, quantity.value()));
    }
```

`LocalDate.plusDays` của Java cũng vậy: trả về ngày mới, ngày cũ còn nguyên.

Để ý thêm: `add` nhận `Money` và trả về `Money`. Phép toán trên một kiểu mà kết quả vẫn là kiểu đó được Evans gọi là
**Closure of Operations**. Nhờ vậy cộng nối tiếp được, và `reduce(Money.ZERO, Money::add)` ở T1 chạy gọn trong một
dòng. `Math.addExact` thì ném lỗi khi số quá lớn, thay vì âm thầm tràn thành số âm.

Vậy là các **giá trị** trong đơn đã chắc chắn. Nhưng bản thân cái đơn thì sao? Nó có phải một giá trị không?

## T5. Entity: cái gì làm nên một đơn hàng

**Chuyện hỏng.** An đặt hai áo thun lúc 9 giờ. 10 giờ An đặt thêm hai áo thun nữa, cùng địa chỉ. Hai đơn giống hệt
nhau. Nếu so sánh theo giá trị như `Money`, hệ thống nghĩ đây là một đơn và chỉ giao một lần.

Ngược lại, đơn 9 giờ chuyển từ nháp sang đã xác nhận, rồi đã giao. Nội dung đổi hết mà vẫn là **đơn đó**.

**Là gì.** **Entity** là object được nhận ra bằng **định danh** (mã), không phải bằng nội dung. Người cũng vậy: đổi
tên, đổi địa chỉ vẫn là một người.

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    @Override
    public boolean equals(Object other) {
        return other instanceof Order order && order.number.equals(number);
    }

    @Override
    public int hashCode() {
        return number.hashCode();
    }
```

`Order` là `class`, không phải `record`, chính vì điều này: `record` so sánh mọi trường.

**Entity hay Value Object?** Hỏi: *hai cái giống hệt nhau có đổi cho nhau được không?*

| | Value Object | Entity |
|--|--------------|--------|
| Đổi cho nhau được? | Được | Không |
| Nhận ra bằng | Toàn bộ giá trị | Mã |
| Thay đổi | Tạo cái mới | Sửa chính nó, qua method |
| Trong repo | `Money`, `Address`, `Sku` | `Order`, `StockItem` |
| Viết bằng | `record` | `class`, tự viết `equals` theo mã |

Câu trả lời tuỳ vào bounded context (S6). Với cửa hàng, địa chỉ là value object: hai địa chỉ giống nhau là một. Với
công ty điện lực, mỗi địa chỉ có một công tơ riêng để theo dõi, nên nó là entity.

**Mã lấy ở đâu?** Có hai nguồn. *Natural key* là mã có sẵn trong nghiệp vụ, như SKU, số ISBN của sách.
*Surrogate key* là mã do máy sinh, như số tự tăng, UUID. Dù lấy ở đâu thì cũng nên bọc vào một kiểu riêng
(`OrderNumber`), lý do ở T3.

Giờ ta có một đơn hàng với danh tính rõ ràng, sống qua nhiều trạng thái. Trong suốt cuộc đời đó, điều gì **không bao
giờ** được sai?

## T6. Invariant: điều luôn phải đúng

**Là gì.** **Invariant** (bất biến) là một luật phải đúng **ở mọi thời điểm** mà người ngoài nhìn thấy object, bất kể
ai gọi, gọi từ đâu, gọi theo thứ tự nào.

Của đơn hàng: "Đơn đã xác nhận thì không đổi dòng". Của tồn kho: "Số đang giữ không bao giờ lớn hơn số có thật".

**Trước.** Luật của tồn kho nằm trong class dùng tồn kho, còn `Stock` để cửa mở:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/StockOperations.java -->
```java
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
```

Chỗ khác viết `stock.setReserved(999)` thì không ai cản.

**Sau.** Mọi thay đổi của `StockItem` phải đi qua một cửa duy nhất, và cửa đó kiểm tra luật:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java -->
```java
    /** Cửa duy nhất đổi số liệu, nên quy tắc R9 không thể bị phá từ bất cứ đâu. */
    private void change(long newOnHand, long newReserved) {
        if (newReserved < 0 || newReserved > newOnHand) {
            throw new IllegalStateException(
                    "Tồn kho %s không hợp lệ: tồn %d, giữ %d."
                            .formatted(sku, newOnHand, newReserved));
        }
        onHand = newOnHand;
        reserved = newReserved;
    }
```

`reserve`, `release`, `deduct`, `receive` và cả constructor đều gọi `change`. Kiểm tra xong mới gán, nên khi lỗi thì
object giữ nguyên như cũ, không bị sửa dở.

**Thử phá.** Test này đóng vai người viết code cẩu thả, cố sửa một đơn đã xác nhận:

<!-- trích: clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java -->
```java
    void confirmedOrderIsFrozen() {
        order.addLine(shirt, new Quantity(1));
        order.confirm("PAY-1");

        assertThatThrownBy(() -> order.addLine(shirt, new Quantity(1)))
                .isInstanceOf(OrderNotEditableException.class);
        assertThatThrownBy(() -> order.removeLine(shirt.sku()))
                .isInstanceOf(OrderNotEditableException.class);
    }
```

Không cần database, không cần cả đồ giả. Ở bản chưa dùng DDD, cùng luật này phải thử qua use case với một cửa hàng giả
trong bộ nhớ, vì `Order` không tự biết gì.

**Cách tìm invariant.** Hỏi người làm nghiệp vụ: *"Có tình huống nào mà nhìn vào là anh chị biết chắc hệ thống sai
không?"* Câu trả lời thường là một invariant.

**Mất gì.** Không phải luật nào cũng giữ được trong một object. "Không có hai khách trùng email" cần nhìn mọi khách, nên
phải nhờ database (ràng buộc unique) giữ.

## T7. Validation khác Invariant

Bạn có thể hỏi: web đã kiểm tra số lượng rồi, sao `Quantity` còn kiểm tra nữa? Vì hai bên trả lời hai câu hỏi khác
nhau.

| | Validation | Invariant |
|--|-----------|-----------|
| Câu hỏi | Người dùng nhập đúng dạng chưa? | Thao tác này có phá luật không? |
| Ở đâu | Cửa vào: web, dòng lệnh | Trong model |
| Ví dụ | Thiếu email, ngày sai định dạng | Thêm dòng vào đơn đã giao |
| Trả lời | Liệt kê **mọi** trường sai, mã 400 | **Một** lý do, mã 409 |
| Nếu bỏ đi | Người dùng nhận lỗi khó hiểu | Dữ liệu hỏng |

Số lượng -1 bị chặn ở cả hai nơi là cố ý. Web chặn để hiện lỗi đẹp cạnh ô nhập. `Quantity` chặn để không đường nào khác
(dòng lệnh, test, chức năng viết sau) lọt được.

## T8. Aggregate: những thứ phải đúng cùng nhau

**Chuyện hỏng.** `Order` giờ tự giữ luật. Nhưng các dòng nằm trong một `List`. Ở bản cũ `getLines()` trả ra chính danh
sách bên trong, nên người ngoài đi vòng qua mọi luật:

<!-- minh hoạ -->
```java
// minh hoạ: không đụng tới Order, mà đơn vẫn hỏng
order.getLines().clear();
```

Đơn đã trả tiền giờ không có hàng nào. Luật "đơn xác nhận phải có hàng" cần nhìn **cả đơn lẫn các dòng**, nên không
thể chỉ khoá mỗi `Order`.

**Là gì.** **Aggregate** là một nhóm object phải luôn đúng **cùng nhau**, được đọc lên và lưu xuống nguyên khối. Trong
nhóm có một object làm cửa duy nhất, gọi là **Aggregate Root**. Người ngoài chỉ nói chuyện với root.

```mermaid
flowchart LR
    accTitle: Aggregate Order. Người ngoài chỉ gõ được một cửa
    X["Use case"] -- "addLine, confirm, cancel" --> R
    subgraph G["Aggregate"]
        R["<b>Order</b><br/>aggregate root"] --> L1["OrderLine<br/>AO-THUN x 2"]
        R --> L2["OrderLine<br/>QUAN-JEAN x 1"]
        R --> A["Address"]
    end
    X -. "không được" .-x L1
    classDef cua fill:#d9efdc,stroke:#2f7d4f
    class R cua
```

Giống như bệnh viện: muốn đổi thuốc của bệnh nhân thì nói với bác sĩ phụ trách, không tự vào tủ thuốc.

**Trong code.** Hai chi tiết nhỏ dựng nên cái cửa. Một, danh sách trả ra ngoài là bản chép không sửa được:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    /** Bản chép không sửa được. */
    public List<OrderLine> lines() {
        return List.copyOf(lines);
    }
```

Hai, `OrderLine` là record không đổi được, và method tạo dòng mới với số lượng khác không có chữ `public`, nên chỉ
class cùng package (là `Order`) gọi được:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/OrderLine.java -->
```java
public record OrderLine(Sku sku, String productName, Money unitPrice, Quantity quantity) {

    public Money lineTotal() {
        return unitPrice.times(quantity);
    }

    OrderLine withQuantity(Quantity newQuantity) {
        return new OrderLine(sku, productName, unitPrice, newQuantity);
    }
}
```

**Thử phá.** `order.lines().clear()` giờ ném `UnsupportedOperationException`, có test `linesCannotBeChangedFromOutside`.

**Ví dụ bên ngoài.** `Cargo` (lô hàng) trong dddsample là root của ba thứ: yêu cầu vận chuyển, lộ trình, tình trạng
giao. Đổi yêu cầu thì tình trạng phải tính lại **ngay**, nếu không màn hình báo "đúng lộ trình" cho một lộ trình đã bỏ.
Vì root là cửa duy nhất nên nó làm được cả hai việc trong một method:

<!-- nguồn ngoài: dddsample src/main/java/se/citerus/dddsample/domain/model/cargo/Cargo.java -->
```java
  public void specifyNewRoute(final RouteSpecification routeSpecification) {
    Objects.requireNonNull(routeSpecification, "Route specification is required");

    this.routeSpecification = routeSpecification;
    Itinerary itineraryForRouting = this.itinerary != null && !this.itinerary.isEmpty() ? new Itinerary(this.itinerary) : null;
    // Handling consistency within the Cargo aggregate synchronously
    this.delivery = delivery.updateOnRouting(this.routeSpecification, itineraryForRouting);
  }
```

**Được gì, mất gì**

- **Được:** luật cần nhiều object vẫn không ai phá được.
- **Mất:** phải đọc và lưu cả khối, kể cả khi chỉ đổi một dòng.

**Đừng nhầm.** Aggregate không phải "các bảng có khoá ngoại với nhau". Khách hàng và đơn hàng có quan hệ, nhưng không
có luật nào bắt chúng đúng cùng nhau từng giây, nên chúng không chung một aggregate. Vậy vẽ ranh giới ở đâu?

## T9. Vẽ ranh giới aggregate: bốn lời khuyên

Vẽ to quá thì chậm và mọi người chờ nhau. Vẽ nhỏ quá thì luật bị hở. Vaughn Vernon (*Implementing Domain-Driven
Design*, 2013) có bốn lời khuyên, diễn lại như sau.

**1. Chỉ gom những gì phải đúng ngay lập tức.** Hỏi: *"Hai thứ này lệch nhau năm giây thì có ai thiệt không?"* Tổng
tiền lệch với các dòng: có, khách trả sai tiền, nên chung aggregate. Email báo đến sau đơn năm giây: không ai thiệt,
nên để ngoài.

**2. Giữ aggregate nhỏ.** Thử tưởng tượng một aggregate "kho hàng" ôm hết:

<!-- minh hoạ -->
```java
// minh hoạ: aggregate quá to
public class Warehouse {
    private Map<Sku, Stock> allStock;   // mười nghìn mặt hàng
    public void reserve(Sku sku, Quantity quantity) { ... }
}
```

An mua áo, Bình mua giày, chẳng liên quan gì nhau mà vẫn phải chờ nhau, vì cả hai cùng sửa một `Warehouse`. Repo chọn
`StockItem`: mỗi mặt hàng một aggregate.

**3. Trỏ tới aggregate khác bằng mã, không bằng object.** Dòng đơn giữ `Sku`, không giữ `StockItem`. Nếu giữ object thì
`order.lines().getFirst().stock().reserve(...)` viết được, và sửa đơn lỡ tay thành sửa kho.

**4. Ngoài ranh giới thì để khớp sau.** Mỗi transaction chỉ sửa một aggregate, các aggregate khác cập nhật sau.

> **Repo cố ý không theo lời thứ tư ở một chỗ.** Xác nhận đơn sửa cả `Order` lẫn `StockItem` trong một transaction. Lý
> do: bán quá số hàng có thì không chờ mà sửa lại được, và làm vậy đơn giản hơn nhiều. Cái giá: đơn phải giữ khoá của
> kho trong lúc gọi cổng thanh toán. Chỗ làm đúng lời thứ tư là điểm thưởng, xem M3.

## T10. Factory: sinh ra đã đúng

Aggregate giữ luật trong lúc **sống**. Còn lúc **sinh ra**?

**Chuyện hỏng.** `new Order()` rồi gọi lần lượt các setter thì giữa chừng có một đơn chưa có mã, chưa có email. Quên
một setter thì đơn dở dang đó đi tiếp.

**Là gì.** **Factory** là nơi tạo object **trọn vẹn trong một lần gọi**, mang tên nói rõ ý định. Không cần class riêng,
một static method là đủ. `Order` có constructor `private` và đúng hai cửa sinh:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    /** Đơn mới của khách: luôn là nháp và chưa có dòng nào. */
    public static Order createDraft(
            OrderNumber number,
            EmailAddress customerEmail,
            Address shippingAddress,
            Instant createdAt) {
        // ... gọi constructor với trạng thái DRAFT, danh sách dòng rỗng
    }

    /** Dựng lại đơn đã lưu, đúng như lúc lưu. Chỉ dành cho repository. */
    public static Order restore(
            // ... mọi trường của đơn, kể cả trạng thái và version
```

Vì sao cần hai? Vì đó là hai chuyện khác nhau. Khách đặt đơn thì đơn **mới** phải là nháp, nên `createDraft` không cho
chọn trạng thái. Còn đọc từ database lên thì đơn có thể đang ở bất cứ trạng thái nào, không được bắt nó đi lại từ đầu.
Việc dựng lại này có tên riêng là *reconstitution*.

**Mất gì.** Thêm một trường vào `Order` thì phải sửa cả hai đường, và phần chuyển đổi ở T14.

## T11. Domain Service: luật không thuộc riêng ai

**Chuyện hỏng.** Cửa hàng có mã giảm giá. Tính giảm giá cần đơn hàng **và** danh sách chương trình đang chạy. Đặt trong
`Order` thì đơn hàng phải biết mọi chương trình của cửa hàng. Đặt trong use case thì quay lại T1.

**Là gì.** **Domain Service** là class chứa một luật nghiệp vụ cần nhiều object và không thuộc riêng object nào. Nó
không có trạng thái riêng của lần gọi nào, và không biết database hay transaction.

Khuyến mãi chỉ có trong bản [hexagonal/with-ddd](../../hexagonal/with-ddd):

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/DiscountService.java -->
```java
public class DiscountService {

    private final Map<PromotionCode, Promotion> promotions;
    // ...
    /** Tính lại phần giảm sau khi các dòng của đơn đổi. Đơn không có mã thì không làm gì. */
    public void reprice(Order order) {
        order.promotionCode()
                .ifPresent(code -> order.applyDiscount(find(code).discountFor(order)));
    }
```

Để ý: service **tính** số tiền giảm, nhưng `Order` vẫn tự giữ luật "giảm không quá tiền hàng":

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    /** Ghi phần giảm do {@link DiscountService} tính. Đơn vẫn tự giữ luật của mình. */
    public void applyDiscount(Money newDiscount) {
        ensureEditable();
        if (subtotal().isLessThan(newDiscount)) {
            throw new IllegalStateException("Giảm giá không được lớn hơn tiền hàng.");
        }
        discount = newDiscount;
    }
```

**Lỗi hay gặp.** Thấy tiện nên đẩy mọi luật vào `OrderDomainService`. `Order` lại thiếu máu như T1, chỉ khác là service
đổi tên. Luôn thử đặt vào object trước, không được mới dùng domain service.

## T12. Policy và Specification: luật thay được, điều kiện ghép được

**Chuyện hỏng.** Khuyến mãi đổi theo mùa. Viết bằng `if` thì mỗi mùa thêm một nhánh:

<!-- minh hoạ -->
```java
// minh hoạ
if (code.equals("GIAM10") && subtotal >= 500_000 && maxQuantity >= 3) {
    discount = subtotal * 10 / 100;
} else if (code.equals("GIAM50K") && subtotal >= 500_000) {
    discount = 50_000;
} // ... mùa sau thêm nữa
```

**Là gì.** **Policy** là một luật kinh doanh đóng thành object, thay cái này bằng cái kia được. **Specification** là
một **điều kiện** đúng hoặc sai, có tên, ghép được với nhau.

Một chương trình khuyến mãi là "điều kiện nào thì giảm thế nào":

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Promotion.java -->
```java
public record Promotion(PromotionCode code, OrderSpecification condition, Discount discount) {

    public Money discountFor(Order order) {
        return condition.isSatisfiedBy(order) ? discount.on(order.subtotal()) : Money.ZERO;
    }
}
```

Mỗi điều kiện là một record nhỏ:

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/MinimumSubtotal.java -->
```java
public record MinimumSubtotal(Money minimum) implements OrderSpecification {

    @Override
    public boolean isSatisfiedBy(Order order) {
        return !order.subtotal().isLessThan(minimum);
    }
}
```

Và ghép chúng lại đọc như một câu nói: "tiền hàng từ 500.000đ **và** có mặt hàng mua từ ba cái thì giảm 10 phần trăm":

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/DiscountService.java -->
```java
                        new Promotion(
                                new PromotionCode("GIAM10"),
                                new MinimumSubtotal(halfMillion)
                                        .and(new MinimumQuantity(new Quantity(3))),
                                new Discount.PercentOff(10)),
```

**Ví dụ bên ngoài.** Trong [ddd-by-examples/library](https://github.com/ddd-by-examples/library), các luật "ai được giữ
chỗ sách nào" là một danh sách policy. Đây là một trong số đó:

<!-- nguồn ngoài: library src/main/java/io/pillopl/library/lending/patron/model/PlacingOnHoldPolicy.java -->
```java
    PlacingOnHoldPolicy regularPatronMaximumNumberOfHoldsPolicy = (AvailableBook toHold, Patron patron, HoldDuration holdDuration) -> {
        if (patron.isRegular() && patron.numberOfHolds() >= PatronHolds.MAX_NUMBER_OF_HOLDS) {
            return left(Rejection.withReason("patron cannot hold more books"));
        }
        return right(new Allowance());
    };
```

`left` là từ chối kèm lý do, `right` là cho phép (kiểu `Either` của thư viện Vavr). Class `Patron` (bạn đọc) chỉ việc
hỏi lần lượt từng policy. Thư viện đổi luật thì sửa danh sách, không sửa `Patron`.

**Khi nào thừa.** Điều kiện chỉ dùng ở một chỗ và không ghép với gì. Viết `if` cho nhanh và dễ đọc.

## T13. Repository: như thể mọi đơn nằm trong bộ nhớ

**Chuyện hỏng.** Model đã sạch, nhưng cuối cùng vẫn phải lưu. Nếu `Order` gọi SQL thì mọi thứ vừa làm lại dính vào
database. Nếu ai cũng tự viết câu lưu thì có người chỉ lưu đơn mà quên lưu dòng.

**Là gì.** **Repository** là một interface giả vờ như **mọi aggregate nằm sẵn trong một cái hộp**: đưa mã thì lấy ra
một khối, đưa một khối thì cất vào. Mỗi aggregate root có một repository.

Trong bản Clean, nó mang tên `OrderGateway` vì Clean gọi mọi cửa ra ngoài là gateway. Vai trò vẫn là repository:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/gateway/OrderGateway.java -->
```java
public interface OrderGateway {

    Optional<Order> findByNumber(OrderNumber number);
    // ...
    Optional<Order> findByNumberForUpdate(OrderNumber number);
    // ...
    Order save(Order order);
}
```

Hãy để ý thứ **không** có: không có `OrderLineRepository`. Có nó thì ai đó sẽ lưu thẳng một dòng mà không qua `Order`,
và cánh cửa ở T8 thành vô nghĩa.

**Ví dụ bên ngoài.** `CargoRepository` của dddsample có cùng hình dạng: `find(TrackingId)`, `store(Cargo)`,
`nextTrackingId()`. Cũng không có repository nào cho lộ trình.

**Đừng nhầm** ba thứ cùng họ:

| | Repository (DDD) | DAO | Spring Data repository |
|--|------------------|-----|------------------------|
| Làm việc với | Cả aggregate | Từng bảng | Class gắn `@Entity` |
| Tên method nói | Nghiệp vụ | Thao tác trên bảng | Thao tác chung |
| Interface nằm ở | Phía trong, cạnh model hoặc use case | Tầng dữ liệu | Tầng dữ liệu |

Trong repo có cả hai: `JpaOrderGateway` hiện thực `OrderGateway` **bằng cách dùng** `OrderJpaRepository` của Spring Data.

**Mất gì.** Màn hình danh sách đơn chỉ cần bốn cột mà nạp cả aggregate thì rất phí. Vì vậy đường **đọc danh sách** đi
lối khác, xem M1.

## T14. Persistence Ignorance: model không biết mình được lưu ở đâu

**Chuyện hỏng.** JPA muốn constructor rỗng, và muốn tự gán vào các trường. Chiều nó thì phải mở lại đúng những cánh
cửa vừa đóng.

**Là gì.** **Persistence Ignorance** nghĩa là model không chứa dấu vết nào của việc lưu trữ. Trong repo có hai class
riêng: `Order` giữ luật, `OrderJpaEntity` khớp với bảng. Giữa chúng là một người phiên dịch:

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/OrderMapper.java -->
```java
        return Order.restore(
                new OrderNumber(entity.orderNumber),
                new EmailAddress(entity.customerEmail),
                new Address(
                        address.recipientName(), address.phone(), address.street(), address.city()),
                entity.createdAt,
                lines,
                entity.status,
                entity.paymentReference,
                entity.version);
```

Bên phải là kiểu của database (`String`, `long`), bên trái thành kiểu của model (`OrderNumber`, `EmailAddress`). Đây
là chỗ gọi `restore` ở T10.

**Nói thật.** Model trong repo không sạch hoàn toàn: `Order` vẫn mang trường `version` để phát hiện hai người cùng sửa
(T20). Đó là thoả hiệp có chủ ý, và có ghi chú ngay trong code.

**Được gì, mất gì**

- **Được:** model viết theo nghiệp vụ, không theo ý JPA.
- **Mất:** hai bộ class và một mapper dài. Thêm trường mới mà quên mapper thì dữ liệu lặng lẽ biến mất.

Nhiều dự án chọn gắn thẳng `@Entity` lên model (dddsample cũng vậy) và chấp nhận vài ràng buộc của JPA. Đó cũng là một
lựa chọn hợp lý.

## T15. Application Service: người điều phối

Đã có đủ diễn viên. Ai gọi họ ra sân khấu theo đúng thứ tự?

**Là gì.** **Application Service** điều phối **một việc** của người dùng từ đầu tới cuối: mở transaction, lấy aggregate,
bảo nó làm, gọi hệ thống ngoài, lưu lại. Nó biết **thứ tự các bước**, nhưng không biết **luật**. Clean gọi nó là *use case
interactor*.

**Trước.** Huỷ đơn: use case phải biết trạng thái nào huỷ được, trạng thái nào phải hoàn tiền:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/CancelOrderInteractor.java -->
```java
                    switch (order.getStatus()) {
                        case DRAFT, PAYMENT_FAILED -> {
                            // Chưa giữ hàng, chưa thu tiền, nên không có gì phải trả lại.
                        }
                        case CONFIRMED -> {
                            stock.release(order);
                            // Hoàn tiền lỗi thì exception làm rollback cả việc trả hàng.
                            payment.refund(order.getPaymentReference(), order.getTotal());
                        }
                        case SHIPPED, DELIVERED, CANCELLED ->
                                throw new InvalidOrderStateException(
                                        "huỷ", order.getOrderNumber(), order.getStatus());
                    }
                    order.setStatus(OrderStatus.CANCELLED);
                    orders.save(order);
```

**Sau.** Hỏi đơn, làm việc bên ngoài, rồi bảo đơn tự huỷ:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/CancelOrderInteractor.java -->
```java
                    Order order = Orders.lock(orders, command.orderNumber());
                    // Hoàn tiền lỗi thì exception làm rollback, đơn vẫn CONFIRMED (R14).
                    if (order.isPaidAndNotShipped()) {
                        inventory.release(StockRequests.from(order));
                        payment.refund(order.paymentReference(), order.total());
                    }
                    order.cancel();
                    return OrderOutput.from(orders.save(order));
```

Trạng thái nào huỷ được là việc của `order.cancel()`. Vẫn còn một `if`, nhưng nó hỏi "đã trả tiền mà chưa giao phải
không?", bằng đúng lời của người bán.

**Hai loại service, đừng nhầm:**

| | Application Service (T15) | Domain Service (T11) |
|--|---------------------------|----------------------|
| Biết transaction, database? | Có | Không |
| Chứa luật nghiệp vụ? | Không | Có |
| Ví dụ | `CancelOrderInteractor` | `DiscountService` |
| Giống như | Người quản lý ca | Bảng tính giảm giá |

**Phép thử.** Bỏ use case này đi, viết một công cụ dòng lệnh làm cùng việc. Có phải chép lại câu `if` nghiệp vụ nào
không? Có thì câu đó đang ở nhầm chỗ.

**Khi nào thừa.** Với phần chỉ nhập và xem, application service chỉ gọi chuyển tiếp. Nó vẫn cần cho transaction, nhưng
đừng mong nó đem lại gì hơn.

## T16. Trạng thái cũng là một phần của model

**Chuyện hỏng.** Thẻ của An bị từ chối. Nhiều hệ thống chỉ ném lỗi rồi thôi. Hôm sau An gọi hỏi "đơn của tôi đâu?",
không ai trả lời được, vì chuyện đó không được ghi ở đâu cả.

**Là gì.** Trong DDD, **thất bại mà nghiệp vụ biết trước** cũng là một trạng thái có tên và có luật. Đơn bị từ chối
thanh toán: không sửa dòng được nữa, nhưng xác nhận lại bằng thẻ khác thì được.

```mermaid
flowchart TD
    accTitle: Vòng đời của một đơn hàng. Chữ trên mũi tên là tên method của Order
    D(["<b>DRAFT</b>: nháp"]) -- confirm --> C(["<b>CONFIRMED</b>: đã xác nhận"])
    D -- markPaymentFailed --> P(["<b>PAYMENT_FAILED</b>: thẻ bị từ chối"])
    P -- confirm --> C
    C -- ship --> S(["<b>SHIPPED</b>: đã xuất giao"])
    S -- deliver --> V(["<b>DELIVERED</b>: đã giao"])
    classDef hong fill:#f3e3e3,stroke:#a05252
    classDef xong fill:#d9efdc,stroke:#2f7d4f
    class P hong
    class V xong
```

Hình lược bớt một method: từ `DRAFT`, `PAYMENT_FAILED` hoặc `CONFIRMED` còn gọi được `cancel` để sang `CANCELLED`. Đã
xuất giao thì không huỷ được nữa.

Mỗi mũi tên là một method. Method tự hỏi "từ đây đi được không?" rồi mới đi:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    public void ship() {
        if (status != OrderStatus.CONFIRMED) {
            throw invalidState("xuất giao");
        }
        status = OrderStatus.SHIPPED;
    }
```

**Một cách khác, bên ngoài.** library không dùng cột trạng thái mà cho **mỗi trạng thái một class**: `AvailableBook`,
`BookOnHold`, `CheckedOutBook`. Chuyển trạng thái là trả về class khác:

<!-- nguồn ngoài: library src/main/java/io/pillopl/library/lending/book/model/BookOnHold.java -->
```java
    public CheckedOutBook handle(BookCheckedOut bookCheckedOut) {
        return new CheckedOutBook(
                bookInformation,
                new LibraryBranchId(bookCheckedOut.getLibraryBranchId()),
                new PatronId(bookCheckedOut.getPatronId()),
                version);
    }
```

Nhờ vậy câu "cho mượn một cuốn đã cho mượn" không biên dịch được, vì `CheckedOutBook` không có method đó. Đổi lại,
phải viết nhiều class hơn, và lưu xuống database phức tạp hơn. Repo này chọn một class với cột trạng thái cho dễ đọc.

## T17. Domain Event: báo rằng một việc đã xảy ra

**Chuyện hỏng.** Đơn xác nhận xong thì gửi email. Tuần sau thêm cộng điểm. Tuần sau nữa báo cho kho đóng gói. Use case
xác nhận đơn dài mãi, và email hỏng thì đơn cũng hỏng theo.

**Là gì.** **Domain Event** là một object ghi lại **một việc nghiệp vụ đã xảy ra**. Tên ở thì quá khứ, nội dung không
đổi được. `Order` chỉ nói "tôi vừa được xác nhận", không cần biết ai nghe.

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/OrderConfirmed.java -->
```java
public record OrderConfirmed(OrderNumber orderNumber, EmailAddress customerEmail, Money total)
        implements OrderEvent {}
```

Sự kiện đi qua ba chặng. **Chặng một**, `Order` ghi vào sổ riêng của mình đúng lúc việc xảy ra:

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    public void confirm(String newPaymentReference) {
        ensureCanBeConfirmed();
        status = OrderStatus.CONFIRMED;
        paymentReference = newPaymentReference;
        events.add(new OrderConfirmed(number, customerEmail, total()));
    }

    /** Lấy các sự kiện đã ghi nhận và xoá khỏi đơn, để mỗi sự kiện chỉ được phát một lần. */
    public List<OrderEvent> pullEvents() {
        List<OrderEvent> pulled = List.copyOf(events);
        events.clear();
        return pulled;
    }
```

**Chặng hai**, application service lưu đơn rồi mở sổ ra phát:

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/ConfirmOrderService.java -->
```java
                Order saved = orders.save(order);
                OrderNotices.publishEventsOf(order, notices);
```

**Chặng ba**, ai quan tâm thì nghe, và chỉ nghe **sau khi** đơn đã lưu thật (`AFTER_COMMIT`):

<!-- trích: hexagonal/with-ddd/adapter-in-event/src/main/java/com/example/shop/adapter/event/OrderConfirmedListener.java -->
```java
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void on(OrderConfirmedNotice notice) {
        try {
            sendOrderConfirmation.send(notice);
        } catch (RuntimeException e) {
            log.error("Không gửi được email cho đơn {}", notice.orderNumber(), e);
        }
    }
```

Thêm việc cộng điểm là thêm một listener nữa (`LoyaltyPointsListener`). Không sửa `Order`, không sửa use case xác nhận.

Người nghe nhận `OrderConfirmedNotice` chứ không phải `OrderConfirmed`. Vì sao phải đổi? Vì người nghe ở vùng khác, xem
M4.

**Đừng nhầm với mệnh lệnh (command):**

| | Event: `OrderConfirmed` | Command: `ConfirmOrder` |
|--|-------------------------|-------------------------|
| Nói về | Việc đã xong | Việc muốn làm |
| Từ chối được? | Không, chuyện đã rồi | Được |
| Ai xử lý | Không ai, một hoặc nhiều nơi | Đúng một nơi |

**Được gì, mất gì**

- **Được:** thêm phản ứng mới không đụng luật của đơn, email hỏng không làm hỏng đơn.
- **Mất:** đọc use case không còn thấy hết chuyện gì xảy ra sau đó, phải đi tìm listener. Và ứng dụng tắt đúng lúc giữa
  "đã lưu" và "đã gửi" thì email mất luôn (M6).

**Khi nào thừa.** Chỉ có đúng một việc theo sau, và nó phải thành công cùng với đơn. Gọi thẳng cho dễ đọc. Tồn kho ở
repo này là như vậy.

## T18. Tên nói lên ý định, và bảo chứ đừng hỏi

Đến đây bạn đã thấy nhiều lần cùng một kiểu viết. Nó có tên.

**Intention-Revealing Interface**: tên method nói **ý định**, không nói cách làm. **Tell, Don't Ask**: bảo object làm,
đừng hỏi dữ liệu của nó rồi quyết định thay.

| Hỏi rồi tự quyết | Bảo làm |
|------------------|---------|
| `if (available >= n) stock.setReserved(...)` | `stockItem.reserve(n)` |
| `order.setStatus(SHIPPED)` | `order.ship()` |
| `if (status == CONFIRMED) hoàn tiền` | `if (order.isPaidAndNotShipped()) hoàn tiền` |

Trong repo có một test giữ thói quen này. Ai thêm setter vào model thì build hỏng:

<!-- trích: clean/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java -->
```java
    static final ArchRule entities_have_no_setters =
            noMethods()
                    .that()
                    .areDeclaredInClassesThat()
                    .resideInAnyPackage(ENTITIES)
                    .should()
                    .haveNameStartingWith("set");
```

Đọc thành lời: trong package chứa model, không method nào được có tên bắt đầu bằng `set`.

## T19. Supple design: những thói quen nhỏ

Evans gọi một model dễ uốn, dễ dùng là *supple design*. Bốn thói quen đã gặp nhiều mà chưa gọi tên:

| Thói quen | Nói đơn giản | Đã thấy ở |
|-----------|--------------|-----------|
| **Assertions** | Method nói rõ điều gì phải đúng, sai thì ném lỗi ngay | `applyDiscount` (T11) |
| **Conceptual Contours** | Cắt class theo đường ranh tự nhiên của nghiệp vụ | `Promotion` = điều kiện + cách giảm (T12) |
| **Standalone Class** | Class hiểu được mà không cần mở class khác | `Money` (T2) |
| **Making Implicit Concepts Explicit** | Ý đang ẩn trong một câu `if` thì đặt cho nó một cái tên | `isPaidAndNotShipped()` (T15) |

Không cần thuộc. Khi thấy một đoạn khó đọc, hãy lấy bảng này ra hỏi: thiếu cái nào?

## T20. Khi hai người cùng sửa: ranh giới nhất quán và khoá

**Chuyện hỏng.** Mọi luật ở trên đều đúng khi **một** người dùng. Kho còn đúng một áo. An và Bình cùng bấm xác nhận.

```mermaid
sequenceDiagram
    accTitle: Không có khoá thì hai người cùng mua được chiếc áo cuối cùng
    participant A as Đơn của An
    participant D as Database
    participant B as Đơn của Bình
    A->>D: đọc tồn: còn 1
    B->>D: đọc tồn: còn 1
    Note over A,B: Cả hai đều thấy "đủ hàng". Luật không sai, số liệu đã cũ
    A->>D: ghi: đang giữ 1
    B->>D: ghi: đang giữ 1
```

`StockItem` kiểm tra đúng, nhưng kiểm tra trên một bản chép đã cũ.

**Là gì.** **Consistency Boundary** (ranh giới nhất quán) là phạm vi mà luật phải đúng ngay. Đó chính là aggregate. Vậy
khoá đi theo aggregate: sửa cái nào thì khoá cái đó, nguyên khối. Có hai cách:

- **Khoá bi quan** (*pessimistic lock*): ai đến trước giữ chìa khoá, người sau đứng chờ. Dùng khi hay đụng nhau.
- **Khoá lạc quan** (*optimistic lock*): không ai chờ ai, lúc lưu mới xem có ai sửa trước mình không. Dùng khi ít đụng.

**Bi quan trong repo.** Câu đọc đơn để sửa giữ luôn khoá của dòng dữ liệu đó:

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/OrderJpaRepository.java -->
```java
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from OrderJpaEntity o where o.orderNumber = :orderNumber")
    Optional<OrderJpaEntity> findForUpdate(String orderNumber);
```

**Lạc quan trong repo.** Mỗi đơn mang số `version`, mỗi lần lưu tăng một. Lúc lưu mà số không khớp thì đã có người sửa
trước:

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/JpaOrderGateway.java -->
```java
        // Đơn đã đổi kể từ lúc lõi đọc nó thì version không còn khớp.
        if (!Objects.equals(entity.version, order.version())) {
            throw new ConcurrentModificationException(
                    "Đơn " + order.number() + " đã bị người khác sửa.", null);
        }
```

**Thử phá.** Contract test X1 cho hai đơn giành món cuối cùng lúc. Kết quả bắt buộc: đúng một đơn được, đơn kia nhận mã
409.

**Mất gì.** Khoá bi quan làm người sau phải chờ, và hai người khoá chéo nhau thì kẹt cả hai (*deadlock*). Repo tránh
bằng cách luôn khoá các mặt hàng theo thứ tự SKU. Khoá lạc quan thì bắt người dùng làm lại.

## T21. Khi nào KHÔNG cần những thứ này

Hai mươi mục vừa rồi đều có giá: nhiều class hơn, mapper, thời gian học. Chỉ trả giá đó khi có thứ để đổi lại.

| Dấu hiệu nên dùng | Dấu hiệu không nên |
|-------------------|--------------------|
| Có nhiều luật, luật hay đổi | Chỉ nhập và xem |
| Một lỗi luật làm mất tiền | Lỗi thì sửa lại bằng tay cũng được |
| Có người làm nghiệp vụ để hỏi | Công cụ dùng vài tháng rồi bỏ |

Ngay trong repo này, phần **sản phẩm** cố ý không áp dụng: `Product` là một record đơn giản, `ManageProductsInteractor`
gần như chỉ đọc và lưu. Cùng một ứng dụng, chỗ dày chỗ mỏng, tuỳ loại subdomain (S2).

---

## Nhìn lại

Hãy xem lại use case thêm dòng ở bản có DDD, giờ bạn gọi tên được từng dòng:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/AddOrderLineInteractor.java -->
```java
                    Order order = Orders.find(orders, command.orderNumber());
                    // Đơn không sửa được thì dừng luôn, khỏi hỏi Inventory.
                    order.ensureEditable();
                    SellableProduct product =
                            inventory.getSellableProduct(new Sku(command.sku()));
                    order.addLine(
                            new ProductSnapshot(product.sku(), product.name(), product.price()),
                            new Quantity(command.quantity()));
                    return OrderOutput.from(orders.save(order));
```

| Dòng | Khái niệm |
|------|-----------|
| `Orders.find(orders, ...)` | Lấy aggregate qua **repository** (T13) |
| `order.ensureEditable()` | Hỏi **invariant** (T6) |
| `inventory.getSellableProduct(...)` | Gọi vùng khác qua **cửa chung** (S11) |
| `new Sku(...)`, `new Quantity(...)` | **Value object** kiểm tra ngay khi tạo (T2) |
| `order.addLine(...)` | Bảo **aggregate root** làm (T8, T18) |
| `orders.save(order)` | Lưu cả khối (T13) |
| Cả method | **Application service** (T15) |

Mười dòng, không câu `if` nào về luật của đơn. Còn một câu hỏi: những class này đặt ở module nào, và ai được phép gọi
ai? Đó là việc của kiến trúc, ba phần tiếp theo.
