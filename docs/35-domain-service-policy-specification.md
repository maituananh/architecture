# Chương 35: Quy tắc không thuộc riêng ai

## Mục tiêu

Đọc xong chương này, bạn:
- chọn được chỗ đặt một quy tắc cần nhiều object, và nói được hai chỗ kia hỏng thế nào;
- nói được khi nào **không** cần Domain Service;
- đọc được `Promotion` và các điều kiện ghép bằng `and`, và biết lúc nào một câu `if` là đủ;
- biết luật nào vẫn ở `Order`, và luật đó đang được test canh tới đâu.

| Câu hỏi | Mục |
|---------|-----|
| Quy tắc cần đơn hàng **và** một thứ nằm ngoài đơn thì đặt đâu? | 1 |
| Sao đừng đưa hết quy tắc vào service kiểu đó? | 2 |
| Chương trình khuyến mãi đổi theo mùa thì viết thế nào? | 3 |
| Điều kiện "đủ tiền **và** đủ số lượng" thì viết thế nào? | 4 |
| Cuối cùng ai canh "giảm giá không quá tiền hàng"? | 5 |

Câu chuyện của chương: cửa hàng mở hai mã giảm giá. Khách nhập mã lúc tạo đơn.

| Mã | Điều kiện | Được giảm |
|----|-----------|-----------|
| `GIAM10` | Tiền hàng từ 500.000đ **và** có một mặt hàng mua từ 3 cái | 10 phần trăm, làm tròn xuống đến đồng |
| `GIAM50K` | Tiền hàng từ 500.000đ | 50.000đ |

Đây là chức năng thêm vào, nằm ngoài 14 quy tắc ở [chương 2](02-bai-toan.md). Chỉ bản
[hexagonal/with-ddd/](../hexagonal/with-ddd/) có nó.

```mermaid
flowchart TB
    accTitle: Domain Service tính phần giảm, Order ghi và giữ luật
    U["Use case<br/>AddOrderLineService"] -->|"1. thêm dòng"| O["Order"]
    U -->|"2. tính lại"| D["DiscountService"]
    D -->|"3. tìm"| P["Promotion<br/>điều kiện + cách giảm"]
    D -->|"4. ghi phần giảm"| O
    classDef core fill:#d9efdc,stroke:#2f7d4f
    class O,D,P core
```

## 1. Domain Service
<!-- khái niệm: Domain Service -->

### Chuyện hỏng

An tạo đơn với mã `GIAM10`, bỏ vào 3 cái `AO-THUN`: tiền hàng 600.000đ, được giảm 60.000đ. An đổi ý, bỏ dòng áo và mua 1 cái:
không còn đủ điều kiện, phần giảm phải về 0.

Vậy phần giảm phải tính lại **mỗi khi dòng đổi**. Mà muốn tính thì cần hai thứ: đơn hàng, và danh sách chương trình cửa hàng
đang chạy. Đơn hàng chỉ có thứ thứ nhất.

### Vì sao nó ra đời

Lời khuyên từ đầu phần model là đưa quy tắc vào object giữ dữ liệu ([chương 15](15-model-biet-giu-luat.md)). Có những quy tắc
không hợp với object nào. Evans ghi trong *DDD Reference*, mục Services: ép một việc như vậy vào một entity hay value object thì
hoặc làm méo định nghĩa của object đó, hoặc đẻ ra một object giả chẳng nghĩa gì. Khi đó, hãy để việc ấy đứng riêng, và đặt cho
nó một cái tên lấy từ lời của nghiệp vụ.

### Nó là gì

**Domain Service là một class của model, giữ một quy tắc nghiệp vụ cần nhiều object và không thuộc riêng object nào.**

Ngoài đời: thu ngân tính khuyến mãi phải nhìn hai thứ, hoá đơn của khách và tờ chương trình dán ở quầy. Tờ hoá đơn không in sẵn
mọi chương trình của cửa hàng, và tờ chương trình không biết khách mua gì. Việc đối chiếu là việc của người đứng giữa.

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

`find(code)` tìm chương trình theo mã, mã lạ thì ném lỗi. Một chương trình (`Promotion`) viết thế nào là việc của mục 3.

Bốn dấu hiệu của một Domain Service, đều thấy được ở class này:

- **Quy tắc cần thứ mà một object không nên giữ:** đơn hàng cộng danh sách chương trình. Đây là dấu hiệu quyết định.
- **Không nhớ gì giữa các lần gọi.** Trường duy nhất là danh sách chương trình, nạp một lần lúc khởi động. Không có "đơn đang
  xử lý".
- **Không biết database, transaction, hay cửa ra ngoài.** Nó nằm trong module `domain`, module không có Spring.
- **Tên là việc của cửa hàng:** tính giảm giá.

Bản tóm tắt của Evans gọi nó là một interface đứng riêng. Ở đây chỉ có một bản hiện thực nên repo viết thẳng một class.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Application Service ([chương 23](23-application-service.md)) | Application Service kể các bước: nạp đơn, gọi model, lưu. Nó không tự quyết được giảm bao nhiêu |
| Vòng *Domain Services* của Onion ([chương 30](30-onion.md)) | Đó là tên một vòng, chứa interface lưu và lấy object, không chứa quy tắc nào ([chương 31, mục 5](31-onion-co-va-khong-ddd.md#5-vòng-domain-services-sau-khi-thêm-ddd)) |
| `@Service` của Spring | Chỉ bảo Spring tạo object. `DiscountService` không có annotation này; `UseCaseConfiguration` tự tạo nó |

### Trước và sau

Có ba chỗ có thể đặt việc tính giảm giá. Hai chỗ đầu dưới đây là **minh hoạ**, repo không làm vậy.

**Phương án 1: trong `Order`.**

<!-- minh hoạ -->
```java
public void addLine(ProductSnapshot product, Quantity quantity, List<Promotion> promotions) {
    // ... thêm dòng như cũ
    discount = discountForMyCode(promotions);
}
```

`Order` phải được đưa cho danh sách chương trình ở mọi method sửa dòng. Thêm một kiểu chương trình mới, ví dụ "khách mua lần
đầu", thì đơn hàng phải biết thêm về lịch sử của khách. Object giữ đơn bắt đầu giữ cả chính sách bán hàng.

**Phương án 2: trong application service.**

<!-- minh hoạ -->
```java
order.addLine(product, quantity);
if (code.equals("GIAM10") && order.subtotal().amount() >= 500_000 && hasThreeOfOneProduct(order)) {
    order.applyDiscount(order.subtotal().percent(10));
}
```

Câu `if` này phải chép sang use case bỏ dòng. Hai bản chép có ngày lệch nhau. Quy tắc lại nằm ngoài model, nên muốn test nó
phải dựng use case và fake. Đây là chỗ [chương 15](15-model-biet-giu-luat.md) đã đưa quy tắc ra khỏi.

**Phương án 3: Domain Service.** Use case chỉ còn một lời gọi:

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/AddOrderLineService.java -->
```java
                    order.addLine(
                            new ProductSnapshot(product.sku(), product.name(), product.price()),
                            new Quantity(command.quantity()));
                    discounts.reprice(order);
                    return OrderView.from(orders.save(order));
```

| | Trong `Order` | Trong application service | Domain Service |
|---|---------------|---------------------------|----------------|
| `Order` phải biết các chương trình | Có | Không | Không |
| Quy tắc giảm giá viết mấy chỗ | 1 | 2: thêm dòng, bỏ dòng | 1 |
| Test quy tắc cần | `Order` và danh sách | Use case và fake | `DiscountService` và `Order` |
| Use case phải nhớ gọi | Không, nhưng phải đưa danh sách | Phải nhớ cả câu `if` | Phải nhớ gọi `reprice` |

Repo chọn phương án 3. Dòng cuối của bảng là chỗ phương án này vẫn yếu, và thử được ngay.

### Thử phá

Xoá dòng `discounts.reprice(order);` trong `AddOrderLineService`, rồi chạy (cần Docker):

```bash
./gradlew -p hexagonal/with-ddd check --continue
```

```text
Khuyến mãi qua HTTP (D17, D25) > đủ điều kiện GIAM10 thì đơn trả subtotal, discount và thu đúng số sau giảm FAILED
    expected: 55555L
     but was: 0L
Khuyến mãi qua HTTP (D17, D25) > bớt hàng làm mất điều kiện thì mất giảm giá FAILED
    expected: 50000L
     but was: 0L
166 tests completed, 2 failed
```

Con số 166 chỉ đếm test của module `bootstrap`, nơi có hai test đỏ này. Gradle đếm riêng cho từng module.

Để ý ba điều:

- Xoá cùng dòng đó trong `RemoveOrderLineService` thì `check` **vẫn xanh**. Test "bớt hàng làm mất điều kiện" chỉ kiểm trường
  hợp phần giảm về 0, mà `removeLine` đã tự đặt 0. Không test nào bỏ một dòng khi đơn vẫn còn đủ điều kiện.
- Ở use case thêm dòng, chỉ test gọi qua HTTP bắt được. Test của `domain` vẫn xanh, vì `DiscountService` vẫn tính đúng, chỉ là không ai gọi nó.
- Khách bị mất phần giảm chứ không bị giảm sai. `Order.addLine` và `removeLine` đặt phần giảm về 0 mỗi khi dòng đổi, nên quên
  tính lại thì ra 0, không phải số cũ.

Nhớ hoàn lại dòng vừa xoá.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| `Order` không cần biết cửa hàng đang có chương trình nào | Trường của nó chỉ có mã và số tiền giảm |
| Quy tắc test được không cần database | `DiscountServiceTest` |
| Một chỗ tính | `reprice` được gọi từ cả thêm dòng lẫn bỏ dòng |

| Mất | Ví dụ |
|-----|-------|
| Use case phải nhớ gọi | Thử phá ở trên |
| `Order` phải mở một cửa để nhận kết quả | `applyDiscount` là `public`, code nào cũng gọi được (mục 5) |
| Thêm một object phải lắp vào | Ba use case nhận thêm `DiscountService` trong constructor |

### Khi nào dùng, khi nào thừa

**Dùng khi** quy tắc cần dữ liệu của nhiều object mà không object nào là chủ tự nhiên của nó.

**Thừa khi:**

| Tình huống | Đặt ở đâu |
|------------|-----------|
| Quy tắc chỉ cần dữ liệu của một aggregate, như "mỗi dòng tối đa 10.000" | Method của aggregate đó |
| Cần một object và vài tham số, như "giá này giảm 10 phần trăm còn bao nhiêu" | Method của value object, như `Money.percent` |
| Việc là xếp thứ tự các bước, gọi database, gọi cổng thanh toán | Application service |

Cách thử đơn giản: viết quy tắc thành một method của `Order` trước. Chỉ khi method đó đòi thứ mà một đơn hàng không nên biết
thì mới chuyển ra ngoài.

## 2. Khi Domain Service bị lạm dụng

Có chỗ để đặt quy tắc ngoài object thì dễ đặt mọi thứ vào đó.

<!-- minh hoạ -->
```java
public class OrderDomainService {

    public void addLine(Order order, ProductSnapshot product, Quantity quantity) {
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new OrderNotEditableException(order.getNumber());
        }
        order.getLines().add(new OrderLine(product, quantity));
    }

    public void cancel(Order order) {
        // ... lại hỏi trạng thái, rồi order.setStatus(...)
    }
}
```

Class này không trạng thái, không database, tên nghe rất nghiệp vụ. Nhưng nó trượt dấu hiệu quyết định ở mục 1: mỗi method
chỉ cần đúng một đơn. Đây là model thiếu máu của [chương 15](15-model-biet-giu-luat.md), chỉ đổi tên service. Cách nhận ra:

- method nào cũng nhận **một** object rồi hỏi và đặt trường của chính object đó;
- tên class là tên object thêm đuôi `DomainService`, không phải tên một việc;
- object đó chỉ còn getter và setter.

Chữa bằng cách đưa từng method về object nó đang sửa. Cái còn lại, nếu có, mới là Domain Service.

## 3. Policy
<!-- khái niệm: Policy -->

### Chuyện hỏng

Cách viết thẳng nhất cho hai mã:

<!-- minh hoạ -->
```java
if (code.equals("GIAM10") && subtotal >= 500_000 && maxQuantity >= 3) {
    discount = subtotal * 10 / 100;
} else if (code.equals("GIAM50K") && subtotal >= 500_000) {
    discount = 50_000;
}
```

Mùa sau thêm mã, bỏ mã, đổi mức. Mỗi lần là một lần sửa giữa chuỗi nhánh, và sửa nhánh này dễ đụng nhánh kia.

### Vì sao nó ra đời

Trong một phần mềm, có những quy tắc gần như không đổi ("đơn đã xác nhận không sửa được") và có những quy tắc đổi theo mùa,
theo vùng, theo khách. Loại sau nên đóng gói riêng, để thay một cái không phải mở những cái khác.

### Nó là gì

**Policy là một quy tắc kinh doanh đóng thành object, thay được mà không phải sửa code quanh nó.**

Ngoài đời: mỗi chương trình khuyến mãi là một tờ dán ở quầy. Hết mùa thì gỡ tờ đó, dán tờ khác; cách tính tiền của quầy không
đổi.

Ở repo này, mỗi `Promotion` là một policy. `DiscountService` thì không: nó tìm đúng policy rồi áp vào đơn.

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Promotion.java -->
```java
public record Promotion(PromotionCode code, OrderSpecification condition, Discount discount) {

    public Money discountFor(Order order) {
        return condition.isSatisfiedBy(order) ? discount.on(order.subtotal()) : Money.ZERO;
    }
}
```

Một chương trình gồm ba thứ: mã, **khi nào** được (`condition`, mục 4) và **được bao nhiêu** (`discount`). `Discount` có hai
kiểu:

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Discount.java -->
```java
public sealed interface Discount {

    Money on(Money subtotal);

    /** Giảm theo phần trăm, làm tròn xuống đến đồng. */
    record PercentOff(int percent) implements Discount {
        // ...
    }

    /** Giảm một số tiền cố định, nhưng không quá tiền hàng. */
    record AmountOff(Money amount) implements Discount {
        // ...
    }
}
```

`sealed` như ở [chương 3](03-n-layer.md): chỉ hai kiểu này được hiện thực `Discount`.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Specification (mục 4) | Specification chỉ trả lời đúng hay sai. Policy quyết **làm gì** |
| Domain Service (mục 1) | Service tìm đúng policy rồi áp vào đơn. Policy là thứ được áp |
| Chữ *policy* của Martin, tác giả Clean Architecture | Ông dùng nó cho mọi quyết định của nghiệp vụ, đối lại với chi tiết kỹ thuật ([bản ngắn, C13](khai-niem/4-clean.md#c13-policy-và-detail-cái-gì-là-chi-tiết)). Rộng hơn nhiều |

### Trước và sau

**Trước:** chuỗi `if` ở "Chuyện hỏng". **Sau:** danh sách chương trình, mỗi cái một object.

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/DiscountService.java -->
```java
    public static DiscountService standard() {
        Money halfMillion = new Money(500_000);
        return new DiscountService(
                List.of(
                        new Promotion(
                                new PromotionCode("GIAM10"),
                                new MinimumSubtotal(halfMillion)
                                        .and(new MinimumQuantity(new Quantity(3))),
                                new Discount.PercentOff(10)),
                        new Promotion(
                                new PromotionCode("GIAM50K"),
                                new MinimumSubtotal(halfMillion),
                                new Discount.AmountOff(new Money(50_000)))));
```

Thử thêm mã thứ ba, `GIAM5`: có mặt hàng từ 5 cái thì giảm 5 phần trăm. Chỉ một file đổi, `DiscountService.java`, thêm một
`new Promotion(...)` vào danh sách, và `check` vẫn xanh. `Order`, `Promotion` và các use case giữ nguyên.

### Thử phá

Thêm thì dễ. **Gỡ** thì khác, vì đơn lưu lại mã khách đã nhập. Thử trên ứng dụng thật: An có đơn nháp dùng `GIAM10`, 3 áo,
được giảm 60.000đ. Rồi cho đơn mang một mã không còn trong danh sách, coi như chương trình đã bị gỡ. (Muốn làm lại: xoá `GIAM10` khỏi danh sách
trong `DiscountService.java` rồi khởi động lại ứng dụng, giữ nguyên database.)

| An làm gì tiếp | Kết quả |
|----------------|---------|
| Thêm một dòng | 400 `VALIDATION_FAILED`: `reprice` không tìm thấy mã. Bỏ dòng cũng đi qua `reprice` |
| Xác nhận luôn, không sửa dòng | Được, thu 540.000đ: phần giảm cũ đã lưu trong đơn, use case xác nhận không tính lại |

Lưu phần giảm là chủ ý: đơn đã thu tiền không đổi giá khi chương trình đổi. Còn đơn nháp thì xử lý thế nào khi hết mùa là câu
hỏi của người bán, và repo chưa trả lời. "Thay được" đúng với code, chưa đúng với dữ liệu đang dở.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Thêm chương trình không sửa nhánh của chương trình cũ | `GIAM5` ở trên |
| Mỗi chương trình đọc như một câu | "đủ 500.000đ **và** từ 3 cái thì giảm 10 phần trăm" |
| Dùng lại điều kiện và cách giảm | Hai mã cùng dùng `MinimumSubtotal` |

| Mất | Ví dụ |
|-----|-------|
| Đọc một chương trình phải đi qua vài file | `Promotion`, `Discount`, hai điều kiện |
| Người bán vẫn không tự thêm được | Danh sách viết trong code: đổi là phải build và triển khai lại |
| Chương trình kiểu lạ thì khuôn không đủ | "Mua 2 tặng 1" phải nhìn từng dòng, mà `on` chỉ nhận tổng tiền: đổi chữ ký là đổi cả hai kiểu đang có |
| Điều kiện chỉ nhìn thấy đơn | "Khách mua lần đầu" cần lịch sử khách: phải đổi `isSatisfiedBy`, vướng đúng chỗ đã chê phương án 1 |
| Gỡ chương trình làm kẹt đơn dở | Thử phá ở trên |

### Khi nào dùng, khi nào thừa

**Dùng khi** có nhiều quy tắc cùng loại, chọn một trong số đó lúc chạy, và danh sách còn đổi.

**Thừa khi** chỉ có một chương trình cố định, không mã, và không ai nói sẽ có cái thứ hai. Khi đó quy tắc chỉ cần dữ liệu của
đơn, một method của `Order` là đủ (mục 1).

## 4. Specification
<!-- khái niệm: Specification -->

### Chuyện hỏng

Người bán nghĩ ra chương trình bằng cách **ghép**: đủ tiền; đủ tiền và đủ số lượng; mùa sau thêm khách ở Hà Nội. Viết bằng `if`
thì mỗi cách ghép là một nhánh viết lại từ đầu, và danh sách chương trình không còn là danh sách, mà là một chuỗi `if`.

Một câu `if` chưa phải vấn đề. Nó hết đủ dần dần:

| Tình huống | Viết thế nào là đủ |
|------------|--------------------|
| Một điều kiện, một chỗ dùng | Câu `if` |
| Cùng một điều kiện dùng ở nhiều chỗ | Một method có tên: `hasMinimumSubtotal(order)` |
| Mỗi chương trình **tự chọn** ghép điều kiện nào với điều kiện nào | Điều kiện là object, ghép được |

Repo đang ở dòng cuối: điều kiện là một phần của dữ liệu trong danh sách chương trình.

### Vì sao nó ra đời

Evans và Fowler đặt tên cho mẫu này trong bài *Specifications*. Ý chính: tách câu "thế nào thì khớp" ra khỏi object đang bị xét.
Đơn hàng không tự biết mình có được giảm không; một object khác cầm tiêu chí và xét đơn.

### Nó là gì

**Specification là một điều kiện đúng hoặc sai về một object, có tên, và ghép được với điều kiện khác.**

Ngoài đời: bảng điều kiện ở quầy đổi quà. "Hoá đơn từ 500.000đ" và "có món mua từ 3 cái" là hai dòng; chương trình nào cần cả
hai thì yêu cầu cả hai.

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/OrderSpecification.java -->
```java
public interface OrderSpecification {

    boolean isSatisfiedBy(Order order);

    default OrderSpecification and(OrderSpecification other) {
        return order -> isSatisfiedBy(order) && other.isSatisfiedBy(order);
    }
}
```

`and` trả về một điều kiện mới, đúng khi cả hai điều kiện đúng. Mỗi điều kiện là một record nhỏ:

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/MinimumSubtotal.java -->
```java
public record MinimumSubtotal(Money minimum) implements OrderSpecification {

    @Override
    public boolean isSatisfiedBy(Order order) {
        return !order.subtotal().isLessThan(minimum);
    }
}
```

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/MinimumQuantity.java -->
```java
public record MinimumQuantity(Quantity minimum) implements OrderSpecification {

    @Override
    public boolean isSatisfiedBy(Order order) {
        return order.lines().stream().anyMatch(line -> line.quantity().value() >= minimum.value());
    }
}
```

`MinimumQuantity` đòi **một** mặt hàng đạt số lượng, không cộng các mặt hàng lại. An mua 2 `AO-THUN` và 2 `QUAN-JEAN`, tiền
hàng 1.100.000đ, dùng `GIAM10` vẫn không được giảm.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Invariant ([chương 18](18-invariant.md)) | Invariant sai là lỗi, thao tác bị từ chối. Specification sai là chuyện bình thường: không được giảm |
| `Specification` của Spring Data JPA | Cùng tên, là cách ghép điều kiện cho câu truy vấn database. Cái ở đây không biết database |
| Kiểm dữ liệu vào | Kiểm xem request có đúng dạng không, trước khi có đơn |

### Trước và sau

**Trước,** mỗi nhánh `if` tự viết lại phép ghép của nó. **Sau,** mỗi chương trình nhận một điều kiện: `GIAM50K` nhận
`MinimumSubtotal`, `GIAM10` nhận `MinimumSubtotal` ghép thêm `MinimumQuantity`, xem đoạn danh sách ở mục 3.

### Thử phá

Trong `OrderSpecification.and`, bỏ vế sau:

<!-- minh hoạ -->
```java
return order -> isSatisfiedBy(order);
```

```bash
./gradlew :hexagonal:with-ddd:domain:test --tests '*DiscountServiceTest*'
```

```text
Khuyến mãi > D25: GIAM10 cần CẢ HAI điều kiện: đủ tiền và có một mặt hàng từ 3 món FAILED
    org.opentest4j.AssertionFailedError: 
    expected: Money[amount=0]
     but was: Money[amount=80000]
4 tests completed, 1 failed
```

Đơn trong test có 2 cái giá 400.000đ: đủ tiền, thiếu số lượng. Bỏ vế sau thì nó được giảm 80.000đ. Nhớ hoàn lại.

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| Mỗi chương trình là một class, tự viết câu `if` của mình | Cách ghép điều kiện bị chép lại ở mỗi class |
| Dùng `Predicate<Order>` có sẵn của Java | Có sẵn `and`, `or`, `negate`, dùng được ngay. Interface riêng chỉ hơn ở cái tên: chữ ký nói `OrderSpecification`, và tìm nơi hiện thực nó là ra mọi điều kiện của đơn |

Repo chọn interface riêng `OrderSpecification`. Với bài toán cỡ này, `Predicate` cũng là lựa chọn hợp lý.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Mỗi điều kiện có tên, viết một lần | `MinimumSubtotal` |
| Ghép kiểu mới không sửa điều kiện cũ | `a.and(b)` |
| Test được từng điều kiện | Chỉ cần một `Order` |

| Mất | Ví dụ |
|-----|-------|
| Thêm một interface và vài record cho vài câu `if` | Ba file cho hai điều kiện |
| Khi sai, không biết sai vì điều kiện nào | Khách hỏi "sao không được giảm?", `isSatisfiedBy` chỉ trả `false` |
| Mới có `and` | Muốn "hoặc", "không" thì phải viết thêm |

### Khi nào dùng, khi nào thừa

**Dùng khi** cùng những điều kiện được ghép theo nhiều cách, mỗi chương trình tự chọn.

**Thừa khi** điều kiện chỉ dùng một chỗ và không ghép với gì. Bài của Evans và Fowler cũng cảnh báo lạm dụng: nếu class bạn gọi
là specification chỉ để chứa dữ liệu, không ai dùng nó để hỏi "đối tượng kia có khớp không", hoặc nó thật ra là một vật có thật
trong nghiệp vụ, thì đó không phải specification.

Trong bản tóm tắt *DDD Reference* không có mục Specification; mẫu này ở bài viết riêng nói trên.

## 5. `Order` vẫn giữ luật cuối cùng

Domain Service **tính** số tiền giảm. Đơn hàng vẫn quyết con số đó có chấp nhận được không:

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

Hai luật ở đây là invariant của đơn: chỉ đơn nháp đổi được, và giảm không quá tiền hàng. Chúng đúng với **mọi** chương trình, kể
cả chương trình viết sai. Ví dụ `new Discount.PercentOff(150)`: `PercentOff` không kiểm số phần trăm, và câu `if` này là thứ chặn
nó.

Chỗ này repo còn hở hai điều.

- **Không test nào canh câu `if`.** Xoá nó đi, `./gradlew -p hexagonal/with-ddd check` vẫn xanh. Thử bằng một chương trình giảm
  150 phần trăm sau khi xoá: đơn 200.000đ nhận phần giảm 300.000đ mà không lỗi. Lỗi chỉ nổ khi ai đó hỏi `total()`, do `Money`
  không âm, với thông báo "Số tiền không được âm", không nhắc gì tới giảm giá.
- **Cửa này không biết ai gọi.** `applyDiscount` nhận mọi số từ 0 đến đúng tiền hàng. Code khác gọi nó với đúng tiền hàng thì
  đơn còn 0đ, và `Order` không có cách nào biết có mã nào cho phép chuyện đó.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Đẩy mọi quy tắc vào `XxxDomainService` | Model thiếu máu trở lại | Thử đặt vào object trước (mục 2) |
| Domain Service tự đọc và lưu database | Lẫn với application service, test cần database | Use case nạp, service tính, use case lưu |
| Để Domain Service gán thẳng kết quả, đơn không kiểm | Chương trình viết sai làm hỏng đơn | Đơn giữ invariant của nó (mục 5) |
| Dựng Specification cho một câu `if` dùng một lần | Thêm file, không thêm gì | Câu `if`, hoặc một method có tên |
| Thêm chỗ sửa dòng mà quên gọi `reprice` | Khách mất phần giảm | Test qua use case hoặc HTTP, không chỉ test service |

## Bài tập

1. **Gỡ mà không kẹt.** Cửa hàng hết mùa `GIAM10` nhưng còn đơn nháp mang mã đó. Dựa vào Thử phá ở mục 3, đề xuất một cách để
   các đơn đó vẫn sửa dòng được. Bạn sửa gì, và khách của đơn nháp thấy gì?
2. **Ai giữ?** Đặt mỗi quy tắc vào `Order`, Domain Service hoặc application service, và nói vì sao: (a) mỗi đơn chỉ dùng một mã;
   (b) phí giao hàng tính theo thành phố của đơn và một bảng phí cửa hàng tự đặt; (c) gửi lại một yêu cầu xác nhận thì không thu
   tiền lần hai.
3. **Đổi điều kiện.** Cửa hàng muốn `GIAM10` tính **tổng** số cái của mọi dòng từ 3, không đòi một mặt hàng. Viết điều kiện mới,
   và kể những chỗ phải sửa.

## Tự kiểm tra

1. Dấu hiệu nào quyết định một quy tắc cần Domain Service?
2. Khi nào một quy tắc **không** cần Domain Service?
3. Policy và Specification khác nhau ở đâu?
4. Câu `if` hết đủ từ lúc nào?
5. Ở repo này, ai tính phần giảm và ai giữ luật "giảm không quá tiền hàng"?

Đáp án: [phụ lục đáp án, chương 35](phu-luc-dap-an.md#chương-35).

## Đọc thêm

- Eric Evans, [DDD Reference](https://www.domainlanguage.com/ddd/reference/), 2015, mục Services. Chưa tới một trang.
- Eric Evans và Martin Fowler, [Specifications](https://martinfowler.com/apsupp/spec.pdf). Có ba cách viết specification và mục
  nói khi nào không nên dùng.
- [ddd-by-examples/library](https://github.com/ddd-by-examples/library): class `PlacingOnHoldPolicy`, một danh sách policy quyết
  ai được giữ chỗ sách nào. Mỗi cái trả lời cho phép hay từ chối **kèm lý do**, thứ mà `isSatisfiedBy` ở đây không làm được.
- [Chương 36](36-su-kien-va-dung-tre.md): sự kiện và đúng trễ.
