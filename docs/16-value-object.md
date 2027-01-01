# Chương 16: Value Object

## Mục tiêu

Đọc xong chương này, bạn:
- nói được ba tính chất của một Value Object, và mỗi tính chất thiếu đi thì hỏng chuyện gì;
- viết được một Value Object bằng `record`, có hành vi, không chỉ bọc một giá trị;
- tìm ra chỗ trong code đang cần một Value Object;
- tránh được ba cái bẫy của `record`;
- biết khi nào một `String` là đủ.

Chương 15 để `Order` tự giữ luật, nhưng bên trong nó vẫn là `long` cho tiền, `int` cho số lượng, `String` cho email. Chương này
thay những kiểu trơn đó. "Trước" là `n-layer`, "sau" là module chứa model của `clean/with-ddd`.

| Câu hỏi | Mục |
|---------|-----|
| Value Object là gì? | 1 |
| Vì sao phải đủ cả ba tính chất? | 2 |
| Nó làm được gì ngoài việc giữ giá trị? | 3 |
| Tìm nó ở đâu trong code của mình? | 4 |
| `record` có đủ chưa? | 5 |
| Lưu xuống database thế nào? | 6 |

## 1. Value Object
<!-- khái niệm: Value Object -->

### Chuyện hỏng

Trong `n-layer`, mã hàng và tên hàng đều là `String`, và chúng đứng cạnh nhau trong constructor của dòng đơn:

<!-- trích: n-layer/src/main/java/com/example/shop/entity/OrderLine.java -->
```java
    public OrderLine(Order order, String sku, String productName, long unitPrice, int quantity) {
```

Tác giả đảo hai đối số ở chỗ gọi, truyền tên vào chỗ mã và mã vào chỗ tên. Compile qua, không một cảnh báo. Chỉ khi chạy test
mới lộ:

```bash
./gradlew :n-layer:test
```

```text
78 tests completed, 34 failed
```

Lần này có test nên bắt được. Với tiền và số lượng cũng vậy: `unitPrice + quantity` là một phép cộng hợp lệ của Java, dù
"200.000 đồng cộng 2 cái áo" không có nghĩa gì.

Thói quen dùng `long`, `String` cho mọi thứ như vậy có tên là **Primitive Obsession** (nghiện kiểu cơ bản).

### Vì sao nó ra đời

Kiểu có sẵn của Java chỉ biết *hình dạng* của dữ liệu: đây là số nguyên, đây là chuỗi. Nó không biết *ý nghĩa*: đây là tiền,
đây là số lượng, đây là mã hàng. Mọi ý nghĩa nằm trong tên biến, và compiler không đọc tên biến.

Cách chữa là cho mỗi ý nghĩa một kiểu riêng. Ý này có từ lâu trong lập trình hướng đối tượng. Eric Evans đặt nó thành một
viên gạch của DDD với tên **Value Object** (đối tượng giá trị), và Martin Fowler có một bài ngắn về nó năm 2016.

### Nó là gì

**Value Object là object được nhận ra bằng giá trị của nó, không bao giờ đổi, và đã tạo được thì hợp lệ.**

Giống tờ 200.000 đồng trong ví. Bạn không quan tâm đó là tờ *nào*, chỉ quan tâm nó *bao nhiêu*. Đổi với người khác tờ cùng
mệnh giá thì không ai mất gì. Và không ai lấy bút sửa số trên tờ tiền: muốn số khác thì cầm tờ khác.

```mermaid
flowchart TD
    accTitle: Ba tính chất của Value Object, và chuyện xảy ra khi thiếu từng cái
    VO["<b>Value Object</b>"]
    A["Bằng nhau theo giá trị<br/><i>thiếu: không tìm ra dòng</i>"]
    B["Không bao giờ đổi<br/><i>thiếu: đơn trống cũng có tiền</i>"]
    C["Đã tạo được là hợp lệ<br/><i>thiếu: số âm lọt vào</i>"]
    VO --> A
    VO --> B
    VO --> C
    classDef v fill:#d9e7fb,stroke:#3b62a8
    classDef t fill:#eef6ee,stroke:#2f7d4f
    class VO v
    class A,B,C t
```

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| **Entity** (chương 17) | Entity được nhận ra bằng danh tính: hai đơn giống hệt nhau vẫn là hai đơn |
| **DTO** (chương 8) | DTO chở dữ liệu qua ranh giới, được phép chứa dữ liệu sai để còn báo lỗi |
| **`record`** | `record` là công cụ của Java. Value Object là ý định; `record` giúp viết nó ngắn (mục 5) |
| Bọc mọi `String` thành một class | Bọc mà không thêm luật hay ý nghĩa nào thì chỉ thêm việc |

Một thứ là Value Object hay Entity còn tuỳ nơi dùng. Ví dụ quen thuộc, thường được dẫn từ sách của Eric Evans, là địa chỉ: với cửa hàng giao
hàng, hai địa chỉ viết giống nhau là một; với công ty điện lực, mỗi địa chỉ là một điểm lắp công tơ có lịch sử riêng, nên nó
là Entity.

### Trước và sau

**Trước,** `n-layer`: tiền là `long`, mã hàng là `String`.

<!-- trích: n-layer/src/main/java/com/example/shop/entity/OrderLine.java -->
```java
    private String sku;

    private String productName;

    private long unitPrice;

    private int quantity;
```

**Sau,** `clean/with-ddd`: mỗi ý nghĩa một kiểu.

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/OrderLine.java -->
```java
public record OrderLine(Sku sku, String productName, Money unitPrice, Quantity quantity) {
```

`productName` vẫn là `String`, có chủ ý; mục "Khi nào dùng" nói vì sao. Còn bản thân `OrderLine` cũng là `record`, nhưng trong
đơn nó được nhận ra bằng mã hàng chứ không bằng toàn bộ giá trị. Loại đó được bàn ở chương 17.

### Thử phá

Tác giả sửa tạm bản `clean/with-ddd`: đảo mã với tên ở chỗ tạo dòng, và viết thêm một method cộng tiền với số lượng.

```bash
./gradlew :clean:with-ddd:entities:compileJava
```

```text
Order.java:116: error: incompatible types: String cannot be converted to Sku
                    new OrderLine(product.name(), product.sku(), product.unitPrice(), quantity));
                                              ^
Order.java:195: error: incompatible types: Quantity cannot be converted to Money
        return price.add(quantity);
                         ^
```

Lỗi hiện ra trong vài giây, trỏ đúng dòng, không cần test.

Nhưng có một chỗ kiểu riêng **không** bảo vệ được: nơi dữ liệu thô được bọc lại. Đoạn đọc sản phẩm từ database:

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/inventory/JpaProductGateway.java -->
```java
        return new Product(
                new Sku(entity.sku),
                entity.name,
```

Đổi thành `new Sku(entity.name), entity.sku` thì compile vẫn qua, vì cả hai cột đều là `String`; chạy test thì 36 trên 78
đỏ. Value Object chỉ bảo vệ **từ sau lúc bọc**. Chỗ bọc ít và tập trung ở rìa, nên đó là nơi cần test.

Cùng lý do, `Address` có bốn trường đều là `String`: đảo số điện thoại với tên người nhận khi gọi `new Address(...)` thì
compiler không biết.

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| Kiểu có sẵn, kiểm ở web và service, như `n-layer` | Truyền nhầm vẫn compile được, và luật phải nhớ viết lại ở nhiều nơi |
| Annotation validation trên trường của model | Chỉ kiểm khi có ai gọi bộ kiểm; `new` trong lõi thì lọt. Lõi lại dính thư viện |
| Bọc mọi `String` và mọi số | Thêm file và thêm `.value()` cho cả những giá trị không có luật nào |

Repo chỉ bọc giá trị có luật, có phép tính, hoặc dễ truyền nhầm.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Truyền nhầm thì không compile được | Hai lỗi ở mục "Thử phá" |
| Chữ ký method tự nói ý nghĩa | `addLine(ProductSnapshot product, Quantity quantity)` |
| Trong lõi, kiểm tra viết một lần | "Số tiền không được âm" chỉ nằm trong `Money` |
| Phép tính có nhà | `unitPrice.times(quantity)`, không phải phép nhân rải rác |

| Mất | Ví dụ |
|-----|-------|
| Thêm file | Sáu kiểu giá trị của `clean/with-ddd`: 6 file, 137 dòng |
| Phải bọc và bóc | `.value()` và `.amount()` xuất hiện 56 lần, trong 17 file |
| Lưu xuống database phải trải ra | Mục 6 |
| Thêm một bước khi đọc code | Muốn biết `Sku` chứa gì phải mở file |

### Khi nào dùng, khi nào thừa

**Dùng khi** giá trị có luật (không âm, đúng định dạng), có phép tính (cộng tiền), hoặc dễ truyền nhầm với giá trị khác cùng
kiểu (hai mã, hai số).

Đây là tiêu chí để cân, không phải luật. Bốn trường của `Address` và `paymentReference` cũng là `String` dễ nhầm, mà repo để
nguyên: chúng đi thẳng từ chỗ nhập tới chỗ lưu, ít nơi truyền tay. Người khác bọc chúng lại cũng có lý.

**Thừa khi** giá trị chỉ để hiển thị, không luật, không phép tính. Tên sản phẩm trong dòng đơn là `String` vì không ai tính
toán hay quyết định gì dựa trên nó. Ngày nó có luật riêng thì bọc lại cũng chưa muộn.

## 2. Ba tính chất, thiếu một thì sao

Định nghĩa có ba vế. Tác giả bỏ thử từng vế trong `clean/with-ddd`, mỗi lần một vế, rồi chạy toàn bộ test.

### Thiếu "bằng nhau theo giá trị"

`Sku` đổi từ `record` thành class thường, quên viết `equals` và `hashCode`:

<!-- minh hoạ -->
```java
public final class Sku {
    private final String value;
    // constructor kiểm tra như cũ, value(), toString()
    // KHÔNG có equals, hashCode
}
```

Giờ `new Sku("AO-THUN").equals(new Sku("AO-THUN"))` là `false`: Java so xem có phải *cùng một object* không. Kết quả:

| Test | Kết quả |
|------|---------|
| Use case với kho và đơn giả | 9 trên 9 đỏ |
| Module `bootstrap`: 67 contract test và 11 luật ArchUnit | 34 trên 78 đỏ |
| Test đơn vị của model | 1 trên 12 đỏ: test so hai `StockItem` cùng mã |

Vì sao nhiều thế? Mã hàng là khoá tra cứu: giữ hàng tra số lượng theo `Sku`, xoá dòng so `Sku` của dòng với `Sku` người dùng
gửi lên. Hai object được tạo ở hai nơi nên không bao giờ "bằng nhau".

Đáng chú ý là test đơn vị của `Order` vẫn xanh. Chúng tạo `shirt.sku()` một lần rồi dùng lại chính object đó, nên so theo
object cũng ra đúng. **Test dùng lại một object thì không kiểm được bằng nhau theo giá trị.**

### Thiếu "không bao giờ đổi"

`Money` đổi thành class sửa được: `add` cộng vào chính nó thay vì trả về số mới.

<!-- minh hoạ -->
```java
    /** Sửa chính nó. */
    public Money add(Money other) {
        amount = Math.addExact(amount, other.amount);
        return this;
    }
```

Đơn hàng tính tổng thế này, và đoạn này không đổi:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    public Money total() {
        return lines.stream().map(OrderLine::lineTotal).reduce(Money.ZERO, Money::add);
    }
```

`Money.ZERO` là **một** object dùng chung cho cả ứng dụng. Với bản sửa được, mỗi lần tính tổng là cộng thêm vào số 0 chung
đó. Contract test "đơn mới thì tổng bằng 0" báo:

```text
expected: 0L
 but was: 148900000L
```

Một đơn vừa tạo, chưa có dòng nào, báo 148.900.000 đồng: tiền của mọi đơn đã tính trước đó. Bảy trên 78 test của `bootstrap` đỏ, đều là contract test.
Còn test đơn vị của model **xanh cả 12**: cả bộ chỉ có một chỗ gọi `total()`, nên lúc đó `ZERO` còn nguyên là 0. Lỗi này chỉ
lộ khi tính tổng từ lần thứ hai.

Fowler gọi loại lỗi này là *aliasing*: hai nơi cùng giữ một object, một nơi sửa thì nơi kia đổi theo. Ví dụ của ông là hai
biến ngày cùng trỏ một `Date`: đổi ngày tiệc thì ngày nghỉ hưu đổi theo. Object không đổi được thì dùng chung thoải mái.

### Thiếu "đã tạo được là hợp lệ"

Bỏ đoạn kiểm tra trong `Quantity`, để `new Quantity(0)` hay `new Quantity(-5)` đi qua:

```bash
./gradlew -p clean/with-ddd test --continue
```

```text
Aggregate Order > D5: Giá trị không hợp lệ thì không tạo được Value Object FAILED
12 tests completed, 1 failed
```

Chỉ một test đỏ, còn cả 67 contract test **vẫn xanh**. Lý do: tầng web đã chặn trước bằng `@Min(1)`:

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/web/dto/AddLineRequest.java -->
```java
        @NotNull @Min(1) Integer quantity) {}
```

Vậy kiểm trong `Quantity` để làm gì? Vì web chỉ là một trong các cửa. Số lượng còn đến từ database, từ một use case gọi use
case khác, từ test, từ một job chạy đêm viết sau này. Hai lớp kiểm làm hai việc khác nhau:

| Lớp | Việc của nó |
|-----|-------------|
| `@Min(1)` ở web | Trả lời người dùng cho rõ: trường nào sai |
| Kiểm trong `Quantity` | Bảo đảm trong hệ thống không tồn tại số lượng sai, ai gọi cũng vậy |

## 3. Value Object có hành vi

Bọc một `long` rồi để mọi phép tính ở ngoài thì mới được một nửa. `Money` tự cộng, tự nhân:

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

Ba điều đáng nhìn:

- **Trả về object mới.** Đó là vế "không bao giờ đổi" ở mục 2.
- **Chỉ cho phép phép tính có nghĩa.** Có "tiền cộng tiền", "tiền nhân số lượng". Không có "tiền nhân tiền".
- **Tràn số thì ném lỗi.** `addExact`, `multiplyExact` không âm thầm quay về số âm.

Hai ý đầu có tên trong DDD. Method chỉ trả kết quả mà không đổi gì, như `add`, là **Side-Effect-Free Function** (hàm không
tác dụng phụ): gọi mấy lần cũng được. Còn `Money` cộng `Money` lại ra `Money` là **Closure of Operations** (phép toán khép
kín trong một kiểu): cộng nối tiếp được mà không phải đổi kiểu giữa chừng.

Luật nào thuộc kiểu, luật nào không? `Quantity` chỉ nói "từ 1 trở lên". Giới hạn 10.000 (R4) không nằm trong nó, vì đó là
luật của *dòng đơn*; một phiếu nhập kho được phép lớn hơn. Kiểu giá trị chỉ giữ luật đúng ở **mọi** nơi nó xuất hiện.

## 4. Tìm Value Object ở đâu

Năm dấu hiệu, kèm ví dụ:

| Dấu hiệu | Ví dụ | Thành |
|----------|------------------|-------|
| Vài trường luôn đi cùng nhau | Tên người nhận, số điện thoại, đường, thành phố | `Address` |
| Cùng một đoạn kiểm tra lặp lại | `@Min(1)` trên số lượng ở hai request | `Quantity` |
| Con số có đơn vị | Tiền tính bằng đồng | `Money` |
| Chuỗi có định dạng hay là mã | Email, mã hàng, mã đơn | `EmailAddress`, `Sku`, `OrderNumber` |
| Hai giá trị chỉ có nghĩa khi đi cặp | Ngày bắt đầu và ngày kết thúc (repo không có) | Một "khoảng thời gian" |

Bạn có thể đã dùng một nửa ý này mà không gọi tên. `ShippingAddress` của `n-layer` là một `record` gắn `@Embeddable`:

<!-- trích: n-layer/src/main/java/com/example/shop/entity/ShippingAddress.java -->
```java
@Embeddable
public record ShippingAddress(String recipientName, String phone, String street, String city) {}
```

Nó đã bằng nhau theo giá trị và không đổi được. Nó thiếu tính chất thứ ba: `new ShippingAddress(null, null, null, null)` vẫn
tạo được.

## 5. `record` có đủ chưa?

`record` cho sẵn constructor, `equals`, `hashCode` theo mọi trường, và không có setter. Nhưng có ba chỗ nó không giúp. Đoạn
dưới là file tạm `BayRecord.java`:

<!-- minh hoạ -->
```java
import java.math.BigDecimal;
import java.util.*;

public class BayRecord {
    record Basket(List<String> items) {}
    record SafeBasket(List<String> items) { SafeBasket { items = List.copyOf(items); } }
    record Price(BigDecimal amount) {}
    record Tags(String[] names) {}

    public static void main(String[] args) {
        List<String> items = new ArrayList<>(List.of("AO-THUN"));
        Basket basket = new Basket(items);
        SafeBasket safe = new SafeBasket(items);
        Set<Basket> seen = new HashSet<>();
        seen.add(basket);
        items.add("QUAN-JEAN");
        System.out.println("basket=" + basket.items() + " safe=" + safe.items() + " contains=" + seen.contains(basket));
        System.out.println("BigDecimal: " + new Price(new BigDecimal("1.0")).equals(new Price(new BigDecimal("1.00"))));
        System.out.println("array: " + new Tags(new String[] {"a"}).equals(new Tags(new String[] {"a"})));
    }
}
```

```bash
java BayRecord.java
```

```text
basket=[AO-THUN, QUAN-JEAN] safe=[AO-THUN] contains=false
BigDecimal: false
array: false
```

| Bẫy | Chuyện xảy ra | Cách tránh |
|-----|---------------|------------|
| Trường là `List` sửa được | Người giữ list gốc sửa được "giá trị"; `HashSet` còn không tìm lại được nó | `List.copyOf` trong constructor |
| Trường là `BigDecimal` | `1.0` và `1.00` không `equals` nhau | Trong constructor đưa về số chữ số cố định, ví dụ `amount.setScale(2, RoundingMode.HALF_UP)` |
| Trường là mảng | So theo object, không theo nội dung | Dùng `List` |

Repo này tránh bẫy thứ hai bằng cách đơn giản hơn: tiền Việt không có phần lẻ, nên `Money` giữ `long`.

## 6. Lưu xuống database

Bảng không có cột kiểu `Money`. Value Object được trải ra thành cột thường: `Money` thành một cột số, `Address` thành bốn cột.
Có hai cách làm việc trải ra đó.

- **Để JPA làm ngay trên model:** đánh `@Embeddable` lên `record`, như `ShippingAddress` của `n-layer`. Ngắn, nhưng model mang
  annotation của JPA.
- **Tách model khỏi lớp lưu trữ:** `clean/with-ddd` chọn cách này để model không biết gì về JPA (chương 5). Tầng lưu trữ có
  class JPA riêng (kể cả một `record` `@Embeddable` riêng cho địa chỉ) và một mapper viết tay. Khi đọc, mapper bọc cột thành
  Value Object; khi ghi, nó bóc ra. Cái giá của mapper là giá của việc tách model, không phải của riêng Value Object.

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/OrderMapper.java -->
```java
                                        new OrderLine(
                                                new Sku(line.sku),
                                                line.productName,
                                                new Money(line.unitPrice),
                                                new Quantity(line.quantity)))
```

Vì bọc lại là chạy constructor, nên dữ liệu đọc lên cũng bị kiểm. Đó là con dao hai lưỡi. Dữ liệu hỏng lộ ra ngay lúc đọc,
thay vì lặng lẽ chạy tiếp. Nhưng nếu mai bạn **thêm** một luật chặt hơn, ví dụ định dạng số điện thoại, thì những dòng cũ
không đạt sẽ làm đơn đó không mở được nữa. Thêm luật cho Value Object đã có dữ liệu thì phải rà và sửa dữ liệu cũ trước.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Class giá trị quên `equals`, `hashCode` | Tra theo khoá, so dòng đều trượt | Dùng `record` |
| Cho Value Object một setter | Nơi khác dùng chung object bị đổi theo | Trả về object mới |
| Bọc kiểu nhưng để phép tính ở ngoài | Vẫn phải bóc ra rồi tính, nhầm như cũ | Đưa phép tính có nghĩa vào trong |
| Nhét luật của một nơi vào kiểu dùng chung | Nơi khác bị chặn oan (nhập kho quá 10.000) | Luật riêng để ở nơi có luật đó |
| `record` chứa `List` không chép | "Giá trị" bị sửa từ ngoài | `List.copyOf` trong constructor |
| Bỏ `@Min` ở web vì đã kiểm trong kiểu | Người dùng nhận lỗi chung chung | Giữ cả hai, mỗi lớp một việc |

## Bài tập

1. **Số điện thoại.** Trong `clean/with-ddd`, `Address` giữ số điện thoại bằng `String`. Viết `PhoneNumber` (10 chữ số, bắt
   đầu bằng 0), dùng nó trong `Address`, rồi chạy `./gradlew -p clean/with-ddd test`. Ghi lại những file phải sửa. Test xanh rồi thì kiểm thêm: JSON của một đơn có còn như cũ không? Xong thì
   `git restore clean` và xoá `PhoneNumber.java`.
2. **Khoảng thời gian.** Viết `record Period(LocalDate from, LocalDate to)` sao cho đã tạo được là hợp lệ, có method
   `overlaps(Period other)`. Nói rõ hai khoảng chạm nhau đúng một ngày có tính là chồng không.
3. **Phân loại.** Mỗi thứ sau là Value Object hay Entity, ở hệ thống nào: tờ tiền; ghế trong rạp chiếu phim; màu của áo; số
   tài khoản ngân hàng.
4. **Tìm lỗi.** `record Permissions(Set<String> names) {}` có vấn đề gì? Sửa.

## Tự kiểm tra

1. Ba tính chất của Value Object là gì?
2. Vì sao test đơn vị của `Order` vẫn xanh khi `Sku` không có `equals`?
3. Vì sao một `Money` sửa được làm đơn mới có tiền?
4. Web đã kiểm `@Min(1)`, sao `Quantity` còn kiểm lại?
5. Vì sao `productName` để `String`?

Đáp án: [phụ lục đáp án, chương 16](phu-luc-dap-an.md#chương-16).

## Đọc thêm

- Cùng chỗ này ở ba bản `with-ddd`: `Money` ([Clean](../clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Money.java), [Hexagonal](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/sharedkernel/Money.java), [Onion](../onion/with-ddd/domain-model/src/main/java/com/example/shop/sharedkernel/Money.java)); `Quantity` ([Clean](../clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Quantity.java), [Hexagonal](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/sharedkernel/Quantity.java), [Onion](../onion/with-ddd/domain-model/src/main/java/com/example/shop/sharedkernel/Quantity.java)).
- Martin Fowler, [ValueObject](https://martinfowler.com/bliki/ValueObject.html), 2016.
- Eric Evans, [DDD Reference](https://www.domainlanguage.com/ddd/reference/), 2015, mục Value Objects.
