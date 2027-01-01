# DDD chiến lược: chia bài toán

Phần trước nói về code: ai phụ thuộc ai, ai giấu gì với ai. Phần này lùi lại một bước, trước khi có dòng code nào:
**phần mềm này phải nói về cái gì, và nên chia thành mấy phần?**

**DDD** (Domain-Driven Design, Eric Evans, 2003) là cách làm phần mềm lấy nghiệp vụ làm trung tâm: hiểu nghiệp vụ
cho đúng, rồi để code nói đúng điều đã hiểu. Nó không phải kiến trúc thứ tư bên cạnh Clean, Hexagonal, Onion. Ba
kiến trúc trả lời "code đặt ở đâu", DDD trả lời "code nói về cái gì". Vì vậy DDD dùng được trong cả ba.

DDD có hai nửa. Nửa **chiến lược**, ở phần này, chia bài toán lớn thành các vùng. Nửa **chiến thuật**, ở phần sau,
viết class bên trong một vùng.

Cả phần này là một câu chuyện: bạn nhận việc viết phần mềm cho một cửa hàng bán áo quần qua mạng, và đi từng bước từ
buổi nói chuyện đầu tiên tới hai package `ordering` và `inventory` trong code.

```mermaid
flowchart TD
    accTitle: Con đường của phần này, mỗi bước trả lời một câu hỏi
    A["Nói chuyện với ai? <b>Domain, domain expert</b> (S1)"]
    B["Phần nào đáng làm kỹ? <b>Subdomain</b> (S2, S3)"]
    C["Gọi mọi thứ là gì? <b>Ngôn ngữ chung, model</b> (S4, S5)"]
    D["Một từ mà hai nghĩa thì sao? <b>Bounded context</b> (S6)"]
    E["Các vùng nói chuyện thế nào? <b>Context map</b> (S7 đến S11)"]
    F["Làm sao tìm ra những điều trên? <b>Event Storming</b> (S12)"]
    A --> B --> C --> D --> E --> F
```

---

## S1. Domain và domain expert: nói chuyện với ai

**Chuyện hỏng.** Bạn nhận yêu cầu một dòng: "Khách bấm xác nhận thì trừ kho". Bạn viết đúng y như vậy. Một tuần sau
thủ kho gọi: máy báo còn 8 áo, trên kệ có 10. Hai áo của đơn vừa xác nhận vẫn nằm trên kệ, chưa ai lấy đi. Máy sai,
dù code chạy đúng yêu cầu.

Người biết câu trả lời là thủ kho: "Khách xác nhận thì mình **giữ** hàng. Lúc **xuất giao** mới trừ tồn."

**Là gì.** **Domain** là lĩnh vực mà phần mềm phục vụ, ở đây là bán hàng qua mạng. **Domain expert** là người hiểu
lĩnh vực đó nhất. Họ thường không phải lập trình viên: ở đây là người bán, thủ kho, kế toán.

**Nó đi vào code thế nào.** Câu nói của thủ kho thành hai method, đổi hai con số khác nhau:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java -->
```java
    /** Giữ hàng cho một đơn đã xác nhận. */
    public void reserve(Quantity quantity) {
        if (quantity.value() > available()) {
            throw new InsufficientStockException(sku.value(), quantity.value(), available());
        }
        change(onHand, reserved + quantity.value());
    }
    // ...
    /** Hàng rời kho: trừ tồn thật, đồng thời thôi giữ. */
    public void deduct(Quantity quantity) {
        change(onHand - quantity.value(), reserved - quantity.value());
    }
```

`onHand` là số áo trên kệ, `reserved` là phần đã hứa cho khách. Không nói chuyện với thủ kho thì sẽ chỉ có một cột
`quantity` và một lỗi khó hiểu.

**Đừng nhầm.** Người viết yêu cầu chưa chắc là domain expert. Hãy tìm người làm việc đó mỗi ngày.

## S2. Subdomain: phần nào đáng làm kỹ

Nói chuyện vài buổi, bạn có một danh sách dài: đơn hàng, khuyến mãi, tồn kho, thanh toán, email. Không đủ sức làm kỹ
tất cả. Phải chọn.

**Là gì.** **Subdomain** là một phần của domain. DDD xếp chúng làm ba loại:

| Loại | Dấu hiệu | Ở cửa hàng này | Cách đối xử |
|------|----------|----------------|-------------|
| **Core** (cốt lõi) | Làm tốt hơn đối thủ thì có thêm khách | Đơn hàng, khuyến mãi | Tự viết, model kỹ, người giỏi nhất |
| **Supporting** (hỗ trợ) | Không có thì không bán được, nhưng không ai mua vì nó | Tồn kho, sản phẩm, điểm thưởng | Tự viết, vừa đủ |
| **Generic** (chung) | Công ty nào cũng cần y như nhau | Thu tiền thẻ, gửi email | Mua hoặc thuê, chỉ viết phần nối vào |

**Nó đi vào code thế nào.** Mức đầu tư nhìn thấy được. Cùng một repo mà ba cách viết khác nhau:

- `Order` (core) là class dày: không có setter, mọi luật nằm bên trong.
- `Product` (phần dễ của supporting) chỉ là một record để nhập và xem:

  <!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/Product.java -->
  ```java
  public record Product(Sku sku, String name, Money price, boolean discontinued, Long version) {
  ```

- Thanh toán (generic) thì ta không viết gì ngoài một interface nói điều mình cần:

  <!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/gateway/PaymentGateway.java -->
  ```java
  public interface PaymentGateway {
      // ...
      ChargeResult charge(String idempotencyKey, Money amount, String paymentToken);
      // ...
      void refund(String paymentReference, Money amount);
  ```

**Được gì, mất gì**

- **Được:** dồn sức đúng chỗ, và có lý do để nói "phần này làm đơn giản thôi".
- **Mất:** xếp sai loại thì dồn sức nhầm chỗ, mà lúc mới bắt đầu thường chưa chắc phần nào là core.

**Lỗi hay gặp.** Coi phần khó về kỹ thuật là core. Cổng thanh toán rất khó viết, nhưng khách không chọn cửa hàng vì
nó. Cùng thứ đó lại là core với công ty làm cổng thanh toán: loại subdomain tuỳ công ty, không tuỳ công nghệ.

## S3. Bài toán và lời giải là hai thứ

Subdomain là phần của **bài toán** (*problem space*): cửa hàng nào cũng phải lo đơn và lo kho, kể cả khi ghi sổ tay.
Class, package, database là **lời giải** (*solution space*): thứ bạn chọn, và chọn lại được.

| Bài toán | Lời giải trong repo | Một lời giải khác |
|----------|---------------------|-------------------|
| Không bán quá số hàng có | Khoá dòng tồn rồi gọi `StockItem.reserve` | Cho đặt quá, rồi gọi điện xin lỗi khách |
| Khách cần biết đơn đã nhận | Gửi email sau khi đơn đã lưu | Nhắn tin, hoặc hiện ngay trên màn hình |

Tách ra để làm gì? Để khi ai đó nói "phải có Kafka", bạn hỏi lại được: "Bài toán là gì?". Từ đây trở đi, mỗi khái
niệm hoặc giúp hiểu bài toán, hoặc giúp viết lời giải.

## S4. Ubiquitous Language: gọi mọi thứ là gì

**Chuyện hỏng.** Thủ kho nói "giữ hàng". Trong code là `updateQty(-n)`. Mỗi lần nói chuyện bạn phải dịch trong đầu.
Người mới vào dịch một kiểu khác. Đến ngày thủ kho nói "thôi giữ" thì không ai biết phải sửa method nào.

**Là gì.** **Ubiquitous Language** (ngôn ngữ chung) là một bộ từ duy nhất dùng ở mọi nơi: lúc nói chuyện, trong tài
liệu, và **trong tên class, tên method**.

**Trước.** Bản chưa dùng DDD, lúc xác nhận đơn xong:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/ConfirmOrderInteractor.java -->
```java
                order.setStatus(OrderStatus.CONFIRMED);
                order.setPaymentReference(paymentReference);
```

**Sau.** Bản có DDD, cùng chỗ đó:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/ConfirmOrderInteractor.java -->
```java
                order.confirm(paymentReference);
```

Đọc to hai đoạn cho người bán nghe. "Đặt trạng thái thành CONFIRMED" là chuyện của máy. "Đơn được xác nhận, với mã
thanh toán này" là câu họ nói mỗi ngày, nên họ bắt lỗi được cho bạn.

Bộ từ của cửa hàng này:

| Người ở cửa hàng nói | Trong code | Không viết |
|----------------------|------------|------------|
| Xác nhận đơn | `order.confirm(...)` | `setStatus(2)` |
| Giữ hàng, thôi giữ | `stockItem.reserve(...)`, `release(...)` | `updateQty(-n)` |
| Xuất giao | `order.ship()` | `processStep3()` |
| Ngừng bán | `product.asDiscontinued()` | `setDeleted(true)` |

**Được gì, mất gì**

- **Được:** đọc code là nghe thấy nghiệp vụ, ít hiểu nhầm.
- **Mất:** phải giữ gìn. Cửa hàng đổi cách gọi thì code cũng phải đổi tên theo, nếu không vài tháng sau lại là hai ngôn
  ngữ.

**Lỗi hay gặp.** Làm một file từ điển đẹp rồi để đó. Ngôn ngữ chung sống trong code và trong lời nói, không sống
trong file từ điển.

## S5. Model: giữ điều cần, bỏ điều thừa

**Là gì.** **Model** là cách hiểu đã chọn lọc về nghiệp vụ. Giống bản đồ tàu điện: bỏ khoảng cách thật, bỏ đường
phố, chỉ giữ thứ tự các ga, vì người đi tàu chỉ cần thế.

Áo ngoài đời có cân nặng, chất vải, nhà cung cấp. Trong đơn hàng, nó chỉ còn ba điều:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/ProductSnapshot.java -->
```java
public record ProductSnapshot(Sku sku, String name, Money unitPrice) {}
```

Vì sao đủ? Vì mọi luật của đơn hàng (cộng dồn, tính tổng, giữ giá lúc mua) chỉ cần ba điều đó. Làm thêm phần giao
hàng tính phí theo cân nặng thì lúc ấy mới thêm.

**Model-Driven Design** nghĩa là code bám sát model: hiểu khác đi thì sửa code, code khó viết thì xem lại cách hiểu.
Việc ngồi với domain expert, hỏi, vẽ, sửa đi sửa lại cho tới khi ra model, Evans gọi là *knowledge crunching*.

**Lỗi hay gặp.** Chép nguyên mọi cột của file Excel vào class. Đó là dữ liệu, chưa phải model: chưa ai chọn cái gì là
quan trọng.

## S6. Bounded Context: khi một từ có hai nghĩa

Đây là khái niệm quan trọng nhất của phần này.

**Chuyện hỏng.** Bạn hỏi "sản phẩm là gì?" và nhận hai câu trả lời:

- Người bán: "Là thứ khách đã chọn: tên áo, giá **lúc khách mua**. Mai tăng giá thì đơn cũ vẫn giá cũ."
- Thủ kho: "Là số lượng trên kệ. Giá bao nhiêu tôi không cần biết."

Cố chiều cả hai trong một class thì được thế này:

<!-- minh hoạ -->
```java
public class Product {              // minh hoạ: một class cho cả công ty
    String name;
    long price;                     // giá bây giờ, hay giá lúc khách mua?
    long onHand;                    // chỉ kho cần
    long reserved;                  // chỉ kho cần
    String taxCode;                 // chỉ kế toán cần
    // ... thêm 30 trường nữa
}
```

Kho thêm một cột thì phần bán hàng phải biên dịch và test lại. Không ai dám xoá trường nào vì không biết ai đang dùng.

**Là gì.** **Bounded Context** là một vùng có ranh giới, bên trong đó **mỗi từ có đúng một nghĩa và một model**. Ra
khỏi vùng, cùng từ đó được phép mang nghĩa khác.

```mermaid
flowchart LR
    accTitle: Cùng một chiếc áo mã AO-THUN, hai vùng nhìn hai cách
    subgraph O["Vùng Ordering (bán hàng)"]
        P["<b>ProductSnapshot</b><br/>AO-THUN, Áo thun<br/>giá lúc mua: 200.000đ"]
    end
    subgraph I["Vùng Inventory (kho)"]
        S["<b>StockItem</b><br/>AO-THUN<br/>tồn 10, đang giữ 2"]
    end
    P -. "chỉ chung nhau mã SKU" .- S
```

**Trong repo.** Hai class cho cùng một chiếc áo, ở hai package. Phía bán hàng là `ProductSnapshot` ở S5. Phía kho:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java -->
```java
public class StockItem {

    private final Sku sku;
    private long onHand;
    private long reserved;
```

Chúng không biết nhau. Sợi dây duy nhất là mã `Sku`.

**Ví dụ bên ngoài.** Dự án mẫu [ddd-by-examples/library](https://github.com/ddd-by-examples/library) (thư viện mượn
sách, viết bằng Java) gặp đúng chuyện này với từ "sách". Ở vùng **catalogue** (biên mục), sách là một đầu sách:

<!-- nguồn ngoài: library src/main/java/io/pillopl/library/catalogue/Book.java -->
```java
class Book {
    @NonNull
    private ISBN bookIsbn;
    @NonNull
    private Title title;
    @NonNull
    private Author author;
```

Ở vùng **lending** (cho mượn), sách là một cuốn cụ thể đang nằm ở một chi nhánh, có mượn được không. Không có tên
sách, không có tác giả, vì cho mượn không cần:

<!-- nguồn ngoài: library src/main/java/io/pillopl/library/lending/book/model/AvailableBook.java -->
```java
public class AvailableBook implements Book {
    @NonNull
    BookInformation bookInformation;
    @NonNull
    LibraryBranchId libraryBranch;
```

**Đừng nhầm.**

| Với | Khác ở chỗ |
|-----|------------|
| Subdomain (S2) | Subdomain là phần của **bài toán**, có sẵn. Context là ranh giới **bạn vẽ** trong lời giải. Thường một đối một, nhưng không bắt buộc |
| Microservice | Context là ranh giới về nghĩa. Ở đây hai context là hai package trong **một** ứng dụng |

**Được gì, mất gì**

- **Được:** mỗi vùng một model gọn, đổi trong vùng không làm vỡ vùng khác.
- **Mất:** tên sản phẩm bị chép sang đơn hàng, phải có chỗ chuyển đổi ở ranh giới, và database không còn khoá ngoại nối
  hai vùng.

**Khi nào thừa.** Ứng dụng nhỏ, mọi người hiểu mọi từ như nhau. Một vùng là đủ.

## S7. Context Map: các vùng nói chuyện thế nào

Đã tách hai vùng thì chúng phải nói chuyện: xác nhận đơn cần kho giữ hàng. Ai gọi ai, ai phải chiều ai?

**Là gì.** **Context Map** là bản đồ các vùng và quan hệ giữa chúng. Hai từ để đọc bản đồ:

- **Upstream** (đầu nguồn): bên mà khi nó đổi thì bên kia bị ảnh hưởng.
- **Downstream** (cuối nguồn): bên phải chạy theo.

```mermaid
flowchart LR
    accTitle: Context map của cửa hàng (hexagonal/with-ddd). Mũi tên đi từ bên gọi hoặc bên gửi
    O["<b>Ordering</b><br/>đơn hàng"]
    I["<b>Inventory</b><br/>kho"]
    N["<b>Notification, Loyalty</b><br/>email, điểm thưởng"]
    L["<b>LegacyPay</b><br/>cổng thanh toán, hệ ngoài"]
    O -- "gọi InventoryApi" --> I
    O -- "gửi OrderConfirmedNotice" --> N
    O -- "qua lớp dịch" --> L
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#f3e3e3,stroke:#a05252
    class O loi
    class L ngoai
```

Đọc: Inventory là đầu nguồn của Ordering, vì `InventoryApi` đổi thì Ordering phải sửa. LegacyPay cũng là đầu nguồn,
và còn khó hơn: ta không yêu cầu nó đổi được gì.

**Trong repo** bản đồ không chỉ là hình vẽ. Một test canh giữ nó, ai đi đường tắt thì build hỏng:

<!-- trích: clean/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java -->
```java
    static final ArchRule ordering_uses_inventory_only_through_its_api =
            noClasses()
                    .that()
                    .resideInAPackage("com.example.shop.ordering..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(
                            "com.example.shop.inventory.domain..",
                            "com.example.shop.inventory.application..");
```

Đọc thành lời: không class nào trong `ordering` được dùng class trong ruột của `inventory`.

**Được gì, mất gì**

- **Được:** biết trước ai đổi thì ai phải sửa theo.
- **Mất:** bản đồ vẽ tay mà không cập nhật thì thành bản đồ sai, còn tệ hơn không có.

Vì vậy nên để máy giữ như trên.

## S8. Các kiểu quan hệ trên bản đồ

Mũi tên trên bản đồ có nhiều kiểu. Hãy đọc bảng này như trả lời câu hỏi: **hai bên thoả thuận với nhau được tới đâu?**

| Kiểu quan hệ | Hai bên đối xử với nhau thế nào | Ở cửa hàng |
|--------------|--------------------------------|------------|
| **Partnership** | Cùng thắng cùng thua, lên kế hoạch chung | Không có |
| **Shared Kernel** | Dùng chung một mẩu model nhỏ, đổi thì cả hai đồng ý | `Money`, `Sku` (S9) |
| **Customer/Supplier** | Bên dùng nêu nhu cầu, bên cung cấp sắp xếp đáp ứng | Ordering cần "giữ hàng", Inventory làm |
| **Anticorruption Layer** | Không đòi hỏi được gì, nên tự dựng lớp dịch để bảo vệ mình | LegacyPay (S10) |
| **Conformist** | Không đòi hỏi được gì, và chấp nhận dùng luôn model của họ | Không có |
| **Open Host Service** | Bên cung cấp mở một cửa chung cho mọi người dùng | `InventoryApi` (S11) |
| **Published Language** | Bộ từ được công bố để dùng ở cửa đó | `StockRequest`, `OrderConfirmedNotice` (S11) |
| **Separate Ways** | Nối lại không đáng công, mỗi bên tự làm | Không có |
| **Big Ball of Mud** | Một mớ không có ranh giới. Khoanh nó lại, đừng để lan | Không có |

Một mũi tên có thể mang nhiều nhãn: `InventoryApi` vừa là cửa chung (Open Host Service), vừa thể hiện quan hệ
Customer/Supplier. Ba kiểu có code được nói kỹ ở ba mục sau.

## S9. Shared Kernel: mẩu dùng chung

**Chuyện hỏng.** Cả Ordering và Inventory đều cần mã hàng và số tiền. Chép hai bản `Money` thì sớm muộn một bản cho
phép số âm, bản kia thì không.

**Là gì.** **Shared Kernel** là một phần model nhỏ mà hai vùng cùng dùng, và cam kết không ai tự ý đổi một mình.

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Sku.java -->
```java
public record Sku(String value) {

    public Sku {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("SKU không được để trống.");
        }
    }
```

Trong repo, package `sharedkernel` chỉ có `Money`, `Quantity`, `Sku` và một exception. Điều kiện để được vào đây: có
**đúng một nghĩa** ở mọi vùng, và gần như không bao giờ đổi. `Product` không được vào, vì S6 vừa cho thấy nó có hai
nghĩa.

**Được gì, mất gì**

- **Được:** không viết hai lần, không lệch nhau.
- **Mất:** sửa một dòng thì cả hai vùng cùng chịu. Để dễ dãi thì nó phình thành module `common` chứa đủ thứ, và ranh
  giới vừa vẽ ở S6 biến mất.

## S10. Anticorruption Layer: lớp dịch cho hệ thống ngoài

**Chuyện hỏng.** Cổng thanh toán cũ nói thứ tiếng riêng: số tiền là chuỗi `"200000.00"`, kết quả là mã `"00"`, `"51"`,
`"91"`. Dùng thẳng thì use case sẽ thành:

<!-- minh hoạ -->
```java
// minh hoạ: từ ngữ của cổng thanh toán lọt vào nghiệp vụ
if (response.rspCd().equals("51")) {
    order.markPaymentFailed();
}
```

Người bán không biết "51" là gì. Đổi sang cổng khác thì phải lục mọi use case để sửa.

**Là gì.** **Anticorruption Layer** (ACL, lớp chống ô nhiễm) là một lớp dịch đứng giữa model của mình và của người
khác. Từ ngữ của họ dừng lại ở đó.

<!-- trích: hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/legacy/LegacyPaymentTranslator.java -->
```java
    /** VND không có phần lẻ, nhưng LegacyPay vẫn đòi hai số sau dấu chấm. */
    String toAmount(Money money) {
        return money.amount() + ".00";
    }

    ChargeResult toChargeResult(LegacyPayResponse response) {
        return switch (response.rspCd()) {
            case SUCCESS -> new ChargeResult.Approved(response.trxNo());
            case INSUFFICIENT_FUNDS -> new ChargeResult.Declined("Thẻ bị từ chối.");
            // Mã lạ cũng coi là không biết kết quả: đoán "bị từ chối" có thể làm mất dấu tiền đã thu.
            default -> throw unavailable(response);
        };
    }
```

Bên trái là tiếng của họ (`rspCd`, `trxNo`), bên phải là tiếng của mình (`Approved`, `Declined`). Use case chỉ thấy
bên phải.

**Ví dụ bên ngoài.** Dự án mẫu [dddsample-core](https://github.com/citerus/dddsample-core) (vận chuyển hàng hoá, bám
theo ví dụ trong sách của Evans) có lớp dịch cho hệ thống tìm đường. Bên kia nói "cạnh" và "nút" của đồ thị, bên này
nói "chặng" và "địa điểm":

<!-- nguồn ngoài: dddsample src/main/java/se/citerus/dddsample/infrastructure/routing/ExternalRoutingService.java -->
```java
  private Leg toLeg(TransitEdge edge) {
    return new Leg(
            voyageRepository.find(new VoyageNumber(edge.getEdge())),
            locationRepository.find(new UnLocode(edge.getFromNode())),
            locationRepository.find(new UnLocode(edge.getToNode())),
            edge.getFromDate(),
            edge.getToDate()
    );
  }
```

**Được gì, mất gì**

- **Được:** đổi cổng thanh toán chỉ sửa một package.
- **Mất:** thêm vài class dịch, và mỗi trường mới phải nối hai lần.

Hệ thống ngoài có model đã tốt và ổn định thì dùng luôn của họ (*Conformist*) là hợp lý hơn.

## S11. Open Host Service và Published Language: cửa chung

Ở S10 ta là người chịu trận. Giờ đổi vai: Inventory là bên **cung cấp**. Làm sao để người khác dùng mình mà mình vẫn
tự do sửa bên trong?

**Là gì.** **Open Host Service** là một cửa công khai dành cho mọi bên muốn dùng. **Published Language** là bộ từ được
công bố để nói chuyện ở cửa đó.

**Trước.** Không có cửa: use case đơn hàng đọc và sửa thẳng tồn kho qua `StockGateway`, `Stock`, `setReserved(...)`.
**Sau.** Mọi thứ Ordering được biết về kho nằm trong một interface:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/inventory/api/InventoryApi.java -->
```java
public interface InventoryApi {

    /** Sản phẩm này bán được không, tên và giá hiện tại là gì (quy tắc R5). */
    SellableProduct getSellableProduct(Sku sku);

    /** Giữ hàng cho tất cả yêu cầu, hoặc không giữ gì (quy tắc R10). */
    void reserve(List<StockRequest> requests);

    /** Trả lại hàng đã giữ. */
    void release(List<StockRequest> requests);

    /** Hàng rời kho. */
    void deduct(List<StockRequest> requests);
}
```

`InventoryApi` là cửa. `SellableProduct` và `StockRequest` là bộ từ ở cửa. `StockItem` không xuất hiện: bên ngoài
không biết có class đó, nên Inventory sửa nó thoải mái.

Giờ ghép lại. Khi khách thêm áo vào đơn, `AddOrderLineInteractor` hỏi qua cửa rồi **dịch** câu trả lời sang tiếng của
Ordering:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/AddOrderLineInteractor.java -->
```java
                    SellableProduct product =
                            inventory.getSellableProduct(new Sku(command.sku()));
                    order.addLine(
                            new ProductSnapshot(product.sku(), product.name(), product.price()),
                            new Quantity(command.quantity()));
```

`SellableProduct` là lời của kho: "áo này đang bán, giá hiện tại". `ProductSnapshot` là lời của đơn hàng: "áo khách
đã chọn, giá lúc mua". Đúng ranh giới ở S6, giờ thấy được trong năm dòng code.

**Được gì, mất gì**

- **Được:** bên trong Inventory đổi tự do.
- **Mất:** cửa đã công bố thì khó đổi, vì đó là lời hứa.

## S12. Event Storming: làm sao tìm ra tất cả những điều trên

Kể xuôi thì có vẻ dễ. Thật ra ranh giới không tự hiện ra. Có những cách làm việc nhóm để tìm chúng.

**Event Storming** (Alberto Brandolini) là một buổi dán giấy lên tường, có cả người viết code và người làm nghiệp vụ:

1. Mỗi người viết những việc **đã xảy ra**, thì quá khứ, lên giấy cam: "Đơn đã xác nhận", "Hàng đã xuất".
2. Xếp theo thời gian. Chỗ nào cãi nhau thì đánh dấu, vì đó là chỗ hiểu chưa giống nhau.
3. Hỏi "việc gì gây ra nó?" để ra mệnh lệnh, và "ai kiểm tra luật?" để ra aggregate (phần sau, T8).
4. Khoanh các nhóm giấy dùng chung một bộ từ. Mỗi nhóm là một ứng viên bounded context.

```mermaid
flowchart LR
    accTitle: Một đoạn tường sau buổi Event Storming cho việc xác nhận đơn
    U["Khách"] --> C["Xác nhận đơn"]
    C --> A["Đơn hàng"]
    A --> E1["Đơn đã xác nhận"]
    A --> E2["Thanh toán bị từ chối"]
    E1 --> P["Gửi email,<br/>cộng điểm"]
    classDef nguoi fill:#fff7c2,stroke:#b7a53a
    classDef lenh fill:#cfe3fb,stroke:#4a78b0
    classDef gom fill:#fdeeb0,stroke:#b7963a
    classDef sukien fill:#fbd2a5,stroke:#c07a2c
    class U nguoi
    class C lenh
    class A gom
    class E1,E2 sukien
```

Đi thẳng vào code được: giấy xanh "Xác nhận đơn" thành `ConfirmOrderInput`, giấy vàng "Đơn hàng" thành class `Order`,
giấy cam "Đơn đã xác nhận" thành record `OrderConfirmed` (T17).

**Domain Storytelling** (Stefan Hofer, Henning Schwentner) là cách khác: nghe chuyện viên kể và vẽ lại "ai làm gì với
cái gì". Hợp khi muốn hiểu kỹ một luồng. Event Storming hợp khi muốn thấy cả bức tranh và tìm ranh giới.

**Khi nào thừa.** Nghiệp vụ đã rõ, hoặc một người biết hết. Cả hai cách đều tốn vài giờ của nhiều người.

> Nói thật: bảng Event Storming trong repo (ở `package-info.java` gốc của các bản `with-ddd`) được dựng lại **sau** khi
> có code, để bạn thấy kết quả trông ra sao. Dự án này không có buổi làm việc thật nào.

## S13. Distillation: giữ cho phần cốt lõi luôn gọn

Dự án lớn dần, phần core dễ bị vùi giữa đủ thứ linh tinh. **Distillation** (chưng cất) là việc tách nó ra cho rõ:
viết một trang nói core tạo ra giá trị gì (*Domain Vision Statement*), và đẩy những thứ chung ra ngoài.

Ví dụ thấy được trong repo: `Order` không tự tính ngày giờ, không tự sinh mã đơn, không biết khuyến mãi nào đang chạy.
Những việc đó ở chỗ khác, nên đọc `Order` chỉ thấy luật của đơn hàng.

Evans còn nói tới **Large-Scale Structure**: quy ước chung cho cả hệ thống rất lớn. Dự án nhỏ chỉ cần biết tên.

## S14. Module: ranh giới nằm ở đâu trong thư mục

Ranh giới ở S6 phải nhìn thấy được khi mở thư mục. **Module** trong DDD là package chia theo **nghiệp vụ**, và tên của
nó cũng thuộc ngôn ngữ chung.

```text
Trước: chia theo loại class          Sau: chia theo nghiệp vụ, rồi mới tới loại
entities/                            ordering/
    Order, Product, Stock                domain/       Order, OrderLine
usecases/                                application/  ConfirmOrderInteractor
    ConfirmOrder, ManageStock        inventory/
                                         api/          InventoryApi
                                         domain/       StockItem, Product
                                         application/  ManageStockInteractor
                                     sharedkernel/     Money, Quantity, Sku
```

Cột trái cho biết đây là một ứng dụng nhiều lớp. Cột phải cho biết đây là một cửa hàng.

## S15. DDD-lite: khi chỉ lấy một nửa

Nhiều dự án chỉ dùng nửa chiến thuật: có `Money`, có `OrderRepository`, có aggregate, nhưng một `Product` vẫn dùng cho
cả công ty, và thủ kho nói "giữ hàng" còn code viết `decreaseStock`. Người ta gọi đó là **DDD-lite**.

Nó vẫn có ích: luật nằm cạnh dữ liệu, dễ test. Nhưng những thứ học ở phần này (ngôn ngữ chung, ranh giới, bản đồ) thì
không có, mà đó mới là phần **riêng** của DDD. Model biết giữ luật thì dùng được kể cả khi không theo DDD.

---

## Nhìn lại

Từ một câu yêu cầu, ta đã có hai vùng, mỗi vùng một bộ từ, một cái cửa ở giữa, một mẩu dùng chung, và một lớp dịch cho
hệ thống ngoài. Nhưng mới chỉ có **ranh giới**. Bên trong vùng Ordering, class `Order` được viết thế nào để không ai
phá được luật của nó? Đó là phần tiếp theo.
