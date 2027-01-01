# Chương 19: Aggregate: ai giữ luật cho cả nhóm

## Mục tiêu

Đọc xong chương này, bạn:
- giải thích được aggregate là gì, và vì sao nó chỉ có một cửa vào;
- đọc được `Order` và `OrderLine`, biết từng dòng đang chặn đường nào;
- biết vì sao một aggregate giữ *mã* của aggregate khác, không giữ object;
- nói được vì sao không có repository cho `OrderLine`;
- vẽ được ranh giới cho một bài toán nhỏ, và biết ranh giới to thì mất gì.

| Câu hỏi | Mục |
|---------|-----|
| Aggregate là gì? | 1 |
| Người ngoài được làm gì với nó? | 2 |
| Tham chiếu sang aggregate khác bằng gì? | 3 |
| Repo có những aggregate nào, to cỡ nào? | 4 |
| Vẽ ranh giới theo nguyên tắc nào? | 5 |

## 1. Aggregate
<!-- khái niệm: Aggregate -->

### Chuyện hỏng

Ba luật của chương 18 nói về *đơn và các dòng cùng lúc*: mỗi dòng tối đa 10.000 tính cả khi cộng dồn, mỗi mặt hàng một dòng,
tổng bằng tổng các dòng. Một `OrderLine` không tự lo được: nó không biết đơn đã có dòng nào cùng mặt hàng, cũng không biết
các dòng khác giá bao nhiêu.

Vậy nếu code khác cầm được một dòng và sửa thẳng số lượng thì sao? Chương 15 đã cho xem: số lượng đổi, tổng đứng yên, đơn đã
xác nhận cũng đổi được.

### Vì sao nó ra đời

Một luật trải trên nhiều object thì phải có *một* object chịu trách nhiệm cho cả nhóm, và mọi thay đổi phải đi qua nó. Không
thì mỗi chỗ sửa một mảnh, không ai nhìn được toàn cục. Eric Evans gọi nhóm đó là **aggregate**.

### Nó là gì

**Aggregate là một nhóm object phải đúng cùng nhau, và chỉ được thay đổi qua một object đứng đầu gọi là aggregate root.**

Giống một tập hồ sơ ở văn phòng công chứng. Muốn sửa một trang, bạn đưa cả tập cho người phụ trách; người đó sửa và kiểm các
trang còn lại vẫn khớp. Không ai được rút một trang ra sửa riêng.

```mermaid
flowchart LR
    accTitle: Bên ngoài chỉ nắm Order, mọi thay đổi trên dòng đi qua Order
    UC["Use case"] -->|"addLine, removeLine"| O
    subgraph AG["Aggregate Order"]
        O["<b>Order</b><br/>root"] --> L1["dòng AO-THUN"]
        O --> L2["dòng QUAN-JEAN"]
    end
    UC -. "không sửa thẳng" .-x L1
    classDef r fill:#d9efdc,stroke:#2f7d4f
    class O r
```

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Một danh sách, một `Collection` | Danh sách là kiểu dữ liệu chung. Aggregate là một khái niệm nghiệp vụ có luật |
| Cây object nối nhau trong JPA | Nối được bằng `@OneToMany` không có nghĩa là phải đúng cùng nhau |
| Một nhóm bảng | Bảng là chuyện lưu. Ranh giới aggregate vẽ theo luật |
| Bounded context (chương 13) | Một context chứa nhiều aggregate. Context chia ngôn ngữ, aggregate chia luật |

### Trước và sau

**Trước,** `n-layer`: `getLines()` trả đúng danh sách bên trong, và `OrderLine` có `setQuantity` công khai. Ai cầm `Order` là
cầm luôn từng dòng.

**Sau,** `clean/with-ddd`: hai chốt.

Chốt 1, danh sách lấy ra là bản chép không sửa được:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    public List<OrderLine> lines() {
        return List.copyOf(lines);
    }
```

Chốt 2, dòng đơn là `record`: cầm được một dòng cũng không đổi được gì bên trong nó.

`OrderLine` còn có `withQuantity`, method cho ra dòng mới với số lượng khác. Nó không mang chữ `public`, nên chỉ code cùng
package gọi được:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/OrderLine.java -->
```java
    OrderLine withQuantity(Quantity newQuantity) {
        return new OrderLine(sku, productName, unitPrice, newQuantity);
    }
```

Đó là cho gọn, không phải thứ giữ luật: gọi được thì cũng chỉ nhận về một dòng rời, đơn không đổi.

### Thử phá

Bỏ chốt 1: cho `lines()` trả thẳng danh sách bên trong (`return lines;`), rồi chạy test của module `entities`:

```bash
./gradlew :clean:with-ddd:entities:test
```

```text
Aggregate Order > D8: Danh sách dòng lấy ra không sửa được FAILED
12 tests completed, 1 failed
```

Chỉ test `D8` đỏ. Tác giả chạy thêm 78 test của module `bootstrap` (67 contract test và 11 luật ArchUnit): vẫn pass hết, vì hôm nay không use
case nào sửa danh sách đó. Cửa mở thì hôm nay chưa hại, hại là ngày có người đi qua.

Cũng phải nói thật: constructor của `OrderLine` công khai, ai cũng tạo được một dòng rời. Dòng rời đó không nhét vào đơn đang
có được, vì không method nào nhận nó, trừ cửa nạp lại `restore` (chương 17).

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| Trả danh sách thật và dặn nhau đừng sửa | Lời dặn không có gì canh |
| Dòng đơn có repository riêng | Sửa dòng không đi qua đơn, không ai kiểm tổng và trạng thái |
| Dòng đơn là class đổi được, method đổi để kín trong package | Vẫn đúng, nhưng mỗi method đổi thêm về sau phải nhớ đừng để `public`. Với `record` thì không có method nào đổi được nó |

Repo chọn đưa ra bản chép không sửa được, và dòng là `record`.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Luật của cả nhóm kiểm ở một chỗ | `Order.addLine` |
| Biết đơn vị để lưu, khoá và phát hiện sửa chồng | Mục 2 |
| Bên ngoài khó làm nhóm lệch | Chốt 1 và chốt 2 |

| Mất | Ví dụ |
|-----|-------|
| Sửa một mẩu phải nạp cả khối | Đổi một dòng thì đọc đơn cùng mọi dòng |
| Hai người sửa hai dòng khác nhau vẫn đụng nhau | Chung một số phiên bản |
| Mỗi thao tác trên phần tử cần một method ở root | `addLine`, `removeLine` |

### Khi nào dùng, khi nào thừa

**Dùng khi** có luật cần nhiều object đúng cùng lúc.

**Thừa khi** gom nhiều object mà không luật nào bắt chúng đúng cùng lúc. Một object đứng một mình vẫn là aggregate, chỉ có mỗi
root, như `StockItem`.

## 2. Luật chơi của người ngoài

**Chỉ giữ root.** Use case cầm `Order`, không cất riêng một `OrderLine` để sửa sau.

**Đổi gì cũng qua root.** Đã thấy ở trên.

**Nạp và lưu cả khối.** Chỉ có `OrderGateway`, không có gateway hay repository nào cho dòng đơn. Có nó thì người ta nạp một
dòng, sửa, lưu, và mọi luật ở `Order` bị đi vòng. Trong JPA, ý này hiện ra ở cách ánh xạ: `cascade` là lưu đơn thì lưu luôn các dòng, `orphanRemoval` là bỏ một dòng khỏi danh
sách thì dòng đó bị xoá khỏi bảng.

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/OrderJpaEntity.java -->
```java
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    List<OrderLineJpaEntity> lines = new ArrayList<>();
```

**Một số phiên bản cho cả khối.** Hai người cùng sửa một đơn phải phát hiện ra nhau, dù mỗi người chỉ đụng một dòng. Phiên
bản (`version`, chương 3) nằm ở đơn, mà Hibernate chỉ tăng nó khi cột của bảng `orders` đổi (chương 7). Thường thì `total` đổi
theo dòng. Nhưng đổi một món lấy món khác cùng giá thì không, nên gateway tự buộc tăng:

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/JpaOrderGateway.java -->
```java
            if (isStored && linesChanged && columnsUnchanged) {
                entityManager.lock(entity, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
            }
```

Test `D13` trong `JpaGatewayTest` kiểm đúng trường hợp đó. Chuyện hai người sửa cùng lúc được dạy trọn ở chương 21.

**Một transaction, một aggregate?** Lời khuyên thường gặp, và Fowler cũng viết vậy: transaction không nên vượt qua ranh giới
aggregate. **Repo không theo trọn lời này.** Xác nhận đơn đổi `Order` và nhiều `StockItem` trong cùng một transaction, vì hai
vùng chung một database và làm vậy đơn giản. Cái giá: hai vùng bị buộc vào nhau, khó tách ra chạy riêng. Mục 5 và chương 36
quay lại.

## 3. Tham chiếu bằng mã
<!-- khái niệm: Tham chiếu bằng ID -->

### Chuyện hỏng

Giả sử dòng đơn giữ luôn object tồn kho:

<!-- minh hoạ -->
```java
public record OrderLine(StockItem item, Money unitPrice, Quantity quantity) {}
```

Cầm đơn là cầm được kho: `line.item().receive(...)` compile được ngay trong code bán hàng. Nạp một đơn kéo theo số tồn. Khoá
đơn để sửa thì không rõ có khoá luôn mặt hàng không. Và hai aggregate dính thành một khối.

### Vì sao nó ra đời

Mỗi aggregate tự giữ luật của mình. Nếu giữ object của nhau thì người này sửa được người kia, và ranh giới chỉ còn trên giấy.

### Nó là gì

**Aggregate này giữ mã của aggregate kia, không giữ object.** Cần số *hiện tại* của bên kia thì hỏi, bằng mã đó. Cần số
*lúc đó*, như giá lúc thêm vào đơn, thì chép lại.

Giống phiếu đặt hàng ghi "mã AO-THUN". Phiếu không dán kèm cả cái kệ kho.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Tham chiếu *trong* aggregate | `Order` giữ object `OrderLine` là đúng: cùng một nhóm |
| Khoá ngoại trong database | Là chuyện của bảng. Có thể giữ mã mà vẫn có khoá ngoại, hoặc không |

### Trước và sau

**Trước,** đoạn minh hoạ ở trên. **Sau,** dòng đơn giữ `Sku` và chép những gì cần nhớ:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/OrderLine.java -->
```java
public record OrderLine(Sku sku, String productName, Money unitPrice, Quantity quantity) {
```

`n-layer` cũng giữ mã hàng bằng `String`, nên chuyện này không phải phát minh của DDD. Cái DDD thêm là biến nó thành quy tắc
có chủ ý: hai aggregate không cầm object của nhau.

### Thử phá

Không có gì để gọi: `OrderLine` không có đường tới `StockItem`. Luật `ordering_uses_inventory_only_through_its_api` trong
`ArchitectureRulesTest` còn cấm vùng bán hàng dùng gì của kho ngoài phần `api` (chương 13).

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| Dòng đơn giữ object `Product` hoặc `StockItem` | Code bán hàng cầm `StockItem` thì sửa được kho, và nạp đơn kéo theo cả kho |
| Chỉ giữ mã, cần tên và giá thì hỏi lại | Đổi giá hôm nay làm đổi đơn hôm qua, trái R6 |

Repo chọn giữ mã, và chép tên cùng giá lúc thêm dòng.

### Được gì, mất gì

- **Được:** sửa đơn không thể lỡ tay sửa kho; nạp đơn không kéo theo kho; hai phần tách được về code (transaction chung vẫn
  còn buộc chúng, mục 2).
- **Mất:** không đi thẳng từ object này sang object kia được, cần gì phải hỏi thêm một lần, hoặc chép sẵn.

Repo còn chọn thêm một điều: bỏ khoá ngoại giữa hai vùng, nên database cũng không kiểm giúp. Đó là lựa chọn riêng, không phải
hệ quả bắt buộc của việc giữ mã. File migration ghi rõ cái giá:

<!-- trích: clean/with-ddd/interface-adapters/src/main/resources/db/migration/V1__init.sql -->
```sql
-- Mỗi bounded context một schema. Cố ý không có khoá ngoại nối hai schema: hai context chỉ nói chuyện
-- qua InventoryApi. Cái giá: database không còn chặn được một dòng đơn trỏ tới SKU không tồn tại.
```

### Khi nào dùng, khi nào thừa

**Dùng khi** hai thứ thuộc hai aggregate, nhất là hai vùng khác nhau.

**Thừa khi** chúng cùng một aggregate: cứ giữ object.

## 4. Ba aggregate đáng so của repo

| | `Order` | `StockItem` | `LoyaltyAccount` |
|--|---------|-------------|------------------|
| Bên trong | Các dòng, địa chỉ | Không có gì | Sổ: mỗi đơn được bao nhiêu điểm |
| Luật giữ | R1 đến R4, R7, R8 | R9 | Mỗi đơn chỉ được cộng một lần |
| Mỗi lần nạp đọc | Đơn và `n` dòng | Một dòng | Tài khoản và **mọi** đơn đã cộng điểm |
| Ai tranh nhau | Hai người sửa cùng một đơn | Mọi người mua cùng một mặt hàng | Các tin về cùng một khách |
| Có ở | Mọi bản `with-ddd` | Mọi bản `with-ddd` | Chỉ `hexagonal/with-ddd` |

`LoyaltyAccount` đáng nhìn: sổ điểm **lớn mãi**. Khách quen có hàng nghìn đơn thì cộng điểm cho một đơn mới phải đọc hàng
nghìn dòng. Hôm nay không sao, nhưng nó lớn dần.

Repo còn `ProductGateway` và `PaymentAttemptGateway`. `Product` là một aggregate thứ tư, chỉ có một object và được đối xử
như dữ liệu CRUD (chương 17), đơn giản nên bảng không kể. `PaymentAttempt` thì không phải aggregate: nó là bản ghi của use
case về một lần thử thẻ, không có luật nào để giữ.

## 5. Vẽ ranh giới

Vaughn Vernon, trong loạt bài *Effective Aggregate Design*, đưa bốn lời khuyên. Đặt cạnh repo ("nhất quán" ở đây là dữ liệu khớp với luật):

| Lời khuyên (diễn đạt lại) | Repo |
|---------------------------|------|
| Ranh giới nhất quán phải ôm đúng những luật **thật** | `Order` ôm dòng vì luật cần mọi dòng |
| Aggregate nên **nhỏ** | `StockItem` chỉ có một object; `LoyaltyAccount` là chỗ có thể phình |
| Tham chiếu aggregate khác **bằng mã** | `OrderLine` giữ `Sku` |
| Ngoài ranh giới thì **nhất quán cuối cùng** | Chỉ điểm thưởng làm vậy; xác nhận đơn thì không |

"Nhất quán cuối cùng" nghĩa là cho phép lệch một lúc rồi đuổi kịp (chương 4 đã kể tên, chương 36 học kỹ).

Cách làm khi gặp bài mới:

1. Viết ra các luật (chương 18).
2. Với mỗi luật, hỏi: cần nhìn những gì để kiểm, và có được phép sai tạm không?
3. Gom những thứ *bắt buộc* đúng cùng lúc thành một nhóm. Không gom vì "chúng liên quan". Luật trải trên nhiều thứ mà gom
   lại thì khối quá to, như R10 trên nhiều mặt hàng, thì để transaction giữ (chương 20).
4. Kiểm lại cái giá: bao nhiêu dữ liệu mỗi lần nạp, bao nhiêu người tranh.

Lỗi hay gặp nhất là gom theo quan hệ "có nhiều": sản phẩm có nhiều đơn, khách có nhiều đơn. Một `Product` ôm mọi đơn của nó
thì mỗi người mua áo phải khoá cả sản phẩm lẫn lịch sử bán hàng.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Trả thẳng danh sách bên trong | Luật bị đi vòng | `List.copyOf` |
| Làm repository cho phần tử | Sửa được dòng mà không qua root | Chỉ root có repository |
| Aggregate theo quan hệ "có nhiều" | Khối to, chậm, tranh chấp | Gom theo luật |
| Giữ object của aggregate khác | Sửa chéo, nạp kéo theo | Giữ mã |
| Quên phiên bản khi chỉ phần tử đổi | Hai người ghi đè nhau | Buộc tăng phiên bản của root |

## Bài tập

1. **Ranh giới.** Phòng họp: một phòng không có hai lịch trùng giờ; một lịch có danh sách người dự, tối đa bằng sức chứa
   phòng. Lịch không kéo qua ngày. Sức chứa phòng có thể đổi, lịch đã đặt vẫn giữ nguyên. Aggregate là gì? Nói rõ luật nào
   khiến bạn chọn vậy.
2. **Thêm một thao tác.** `clean/with-ddd` cần "đổi số lượng của một dòng". Viết method ở `Order`. Nó phải giữ những luật nào?
3. **Tìm chỗ hở.** Viết một đoạn code tạo ra một đơn có hai dòng cùng mã hàng. Đoán xem lưu đơn đó thì chuyện gì xảy ra.
4. **Sổ điểm.** Đề xuất cách sửa
   [LoyaltyAccount](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/loyalty/domain/LoyaltyAccount.java) để không
   phải đọc mọi đơn cũ. Cái gì mất đi?

## Tự kiểm tra

1. Aggregate root là gì?
2. Vì sao không có gateway cho `OrderLine`?
3. Vì sao dòng đơn giữ `Sku` mà không giữ `StockItem`?
4. Repo phá lời khuyên nào về transaction, và vì sao?
5. "Khách có nhiều đơn" có làm khách và đơn thành một aggregate không?

Đáp án: [phụ lục đáp án, chương 19](phu-luc-dap-an.md#chương-19).

## Đọc thêm

- Cùng chỗ này ở ba bản `with-ddd`: `Order` ([Clean](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java), [Hexagonal](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Order.java), [Onion](../onion/with-ddd/domain-model/src/main/java/com/example/shop/ordering/domain/Order.java)); `OrderLine` ([Clean](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/OrderLine.java), [Hexagonal](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/OrderLine.java), [Onion](../onion/with-ddd/domain-model/src/main/java/com/example/shop/ordering/domain/OrderLine.java)).
- Martin Fowler, [DDD_Aggregate](https://martinfowler.com/bliki/DDD_Aggregate.html), 2013.
- Vaughn Vernon, *Effective Aggregate Design*,
  [phần 1](https://dddcommunity.org/wp-content/uploads/files/pdf_articles/Vernon_2011_1.pdf) và
  [phần 2](https://dddcommunity.org/wp-content/uploads/files/pdf_articles/Vernon_2011_2.pdf), 2011.
