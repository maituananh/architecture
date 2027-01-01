# Chương 13: Bounded Context, ranh giới của một model

## Mục tiêu

Đọc xong chương này, bạn:
- nói được bounded context là gì, và vì sao một công ty không nên có đúng một class `Product`;
- phân biệt được nó với subdomain, module, microservice, đội nhóm, mỗi cặp một câu;
- dùng được sáu dấu hiệu để tìm chỗ nên cắt;
- so sánh được ba cách chia cùng một cửa hàng, và nói được cách của repo yếu ở đâu;
- điền được một trang mô tả cho mỗi vùng, có mẫu để chép.

Chương 12 kết ở một câu hỏi: từ ngữ chỉ cần thống nhất *bên trong một vùng*, vậy vùng nằm ở đâu? Chương này trả lời.

| Câu hỏi | Mục |
|---------|-----|
| Bounded context là gì, được gì, mất gì? | 1 |
| Tìm chỗ cắt bằng cách nào? | 2 |
| Cửa hàng chia được mấy kiểu? Kiểu nào hơn? | 3 |
| Mô tả một vùng cho gọn thì viết gì? | 4 |
| Trong code nó trông thế nào, ai canh? | 5 |
| Cắt to quá, nhỏ quá thì sao? | 6 |

## 1. Bounded Context
<!-- khái niệm: Bounded Context -->

### Chuyện hỏng

Cửa hàng lớn lên. Ngoài người bán và thủ kho, giờ có thêm người làm quảng cáo và kế toán. Tất cả dùng chung một phần mềm, và
trong đó có đúng một class `Product`.

Mỗi người cần thêm một chút. Mỗi lần thêm đều có lý:

<!-- minh hoạ -->
```java
public class Product {
    String sku;
    String name;
    long price;              // người bán
    long onHand;             // thủ kho
    long reserved;           // thủ kho
    String shelfCode;        // thủ kho
    String slogan;           // quảng cáo
    String bannerUrl;        // quảng cáo
    String taxCode;          // kế toán
    long costPrice;          // kế toán
    // ... thêm 30 trường nữa
}
```

Một hôm gần Tết, người làm quảng cáo sửa `name` từ "Áo thun" thành "Áo thun chơi Tết, mua 2 tặng 1", để tấm hình đăng lên cho
đẹp. Sáng hôm sau:

- Phiếu soạn hàng của kho in ra cái tên đó. Thủ kho đi dọc kệ, không thấy hộp nào ghi như vậy.
- Kế toán in lại một hoá đơn tháng trước. Phần mềm này không chép tên hàng vào hoá đơn mà đọc lại từ `Product`, nên hoá đơn
  cũ cũng thành "chơi Tết", dù tháng trước chưa có Tết nào.

Ai sai? Không ai. Người làm quảng cáo sửa đúng thứ mình gọi là "tên sản phẩm". Chỉ là thủ kho và kế toán cũng có một thứ tên y
hệt, và nó nghĩa khác.

```mermaid
flowchart LR
    accTitle: Một class cho cả công ty: ai sửa thì mọi người cùng bị
    A["Người bán"] --> P
    B["Thủ kho"] --> P
    P["<b>Product</b><br/>40 trường"]
    C["Quảng cáo"] --> P
    D["Kế toán"] --> P
    classDef nguoi fill:#fff7c2,stroke:#b7a53a
    classDef sai fill:#f9c6d3,stroke:#b5476a,stroke-width:3px
    class A,B,C,D nguoi
    class P sai
```

Giờ thì không ai dám xoá trường nào, vì không biết ai đang dùng. Ai muốn thêm gì cũng phải hỏi cả bốn bên.

### Vì sao nó ra đời

Phản xạ đầu tiên của nhiều người là họp lại, thống nhất một định nghĩa "sản phẩm" cho toàn công ty. Evans cho rằng với một
hệ thống lớn thì việc đó không làm nổi, hoặc không đáng tiền.

Martin Fowler kể một chuyện ở công ty điện lực. Cả công ty nói chữ "đồng hồ". Nghe kỹ thì nó là ba thứ:

| Ai nói | "Đồng hồ" là |
|--------|--------------|
| Người này | Chỗ nối giữa lưới điện và một *địa điểm* |
| Người khác | Chỗ nối giữa lưới điện và một *khách hàng* |
| Người khác nữa | Cái đồng hồ thật, hỏng thì tháo ra thay |

Lúc nói chuyện, người ta tự hiểu theo ngữ cảnh. Phần mềm thì không tự hiểu được.

Evans rút ra một điều ngược với phản xạ kia. Trong một dự án lớn, *có nhiều model là chuyện bình thường*. Cái nguy hiểm là trộn
chúng vào nhau mà không biết. Vậy thì đừng ép về một model. Hãy **vẽ rõ mỗi model dùng được ở đâu**.

### Nó là gì

**Bounded context là một vùng có đường ranh rõ ràng. Bên trong vùng đó, mỗi từ có đúng một nghĩa, và có đúng một model.**

Tên tiếng Anh nói gần đủ: *context* là ngữ cảnh, *bounded* là có ranh giới. Sách này giữ tên tiếng Anh khi cần chính xác, và gọi
là **vùng** khi nói cho gọn.

Ra khỏi vùng, cùng từ đó được phép mang nghĩa khác. Bạn gặp chuyện này mỗi lần đi ăn. Người phục vụ hô "bàn 5 thêm hai cơm":
*bàn* là một nhóm khách. Kế toán của quán viết "mua 10 bàn": *bàn* là đồ gỗ. Không ai đề nghị quán phải thống nhất chữ "bàn", vì
trong bếp và trong sổ, mỗi nơi chỉ có một nghĩa.

Quay lại cửa hàng. Cùng một chiếc áo, hai vùng thấy hai thứ:

```mermaid
flowchart LR
    accTitle: Cùng một chiếc áo AO-THUN, hai vùng nhìn hai cách
    subgraph O["Vùng bán hàng"]
        P["<b>ProductSnapshot</b><br/>AO-THUN, Áo thun<br/>giá lúc thêm 200.000đ"]
    end
    subgraph I["Vùng kho"]
        S["<b>StockItem</b><br/>AO-THUN<br/>trên kệ 10, đang giữ 2"]
    end
    P -.-|"chỉ chung nhau mã hàng"| S
    classDef ban fill:#cfe3fb,stroke:#4a78b0
    classDef kho fill:#d9efdc,stroke:#2f7d4f
    class P ban
    class S kho
```

Hai class không biết nhau. Sợi dây duy nhất là mã `AO-THUN`.

(Mở code ra bạn sẽ thấy cả hai cùng dùng ba kiểu nhỏ: `Sku`, `Quantity`, `Money`, để ở package `sharedkernel`. Đó là phần
hai bên cố ý thoả thuận dùng chung. Chương 14 nói vì sao được phép, và vì sao nó phải thật nhỏ.)

Không chỉ "sản phẩm" như vậy. Đây là ba từ quen, qua ba vùng có thật
trong repo (vùng điểm thưởng nằm ở bản Hexagonal):

| Từ | Bán hàng (`ordering`) | Kho (`inventory`) | Điểm thưởng (`loyalty`) |
|----|-----------------------|-------------------|-------------------------|
| Sản phẩm | Tên và giá lúc chọn: `ProductSnapshot` | Trên kệ bao nhiêu, giữ bao nhiêu: `StockItem` | Không quan tâm |
| Đơn hàng | Cả vòng đời: `Order` | Không biết là gì. Chỉ thấy "cần giữ 2 áo" | Một mã để ghi điểm: `OrderReference` |
| Khách | Một email để báo tin | Không quan tâm | Chủ tài khoản điểm: `CustomerId` |

Để ý những ô "không quan tâm". Đó không phải thiếu sót. Biết ít đi chính là điều một vùng cần.

Ở dự án ngoài cũng vậy. [library](https://github.com/ddd-by-examples/library) là một dự án mẫu về thư viện cho mượn sách, và
nó có hai class tên gần giống nhau. Ở vùng *biên mục*, sách là một đầu sách:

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

Ở vùng *cho mượn*, sách là một cuốn cụ thể đang nằm ở một chi nhánh:

<!-- nguồn ngoài: library src/main/java/io/pillopl/library/lending/book/model/AvailableBook.java -->
```java
public class AvailableBook implements Book {
    @NonNull
    BookInformation bookInformation;
    @NonNull
    LibraryBranchId libraryBranch;
```

Không tên sách, không tác giả. Người đứng quầy cho mượn cần biết cuốn này có ở đây không, chứ không cần biết ai viết.

### Đừng nhầm với

| Dễ nhầm với | Câu để phân biệt | Ví dụ |
|-------------|------------------|-------|
| Subdomain (chương 10) | Subdomain là phần của *bài toán*, có sẵn trước khi có phần mềm. Bounded context là đường ranh *bạn vẽ* trong lời giải | Cửa hàng lúc nào cũng phải lo kho, kể cả khi ghi sổ tay. Vùng `inventory` thì do người viết repo vẽ |
| Module Gradle | Module là chỗ để file, và compiler canh nó. Vùng là chỗ một từ có một nghĩa | Bản Clean có bốn module chia theo vòng. Cả hai vùng nằm trong từng module |
| Microservice | Microservice là chương trình chạy riêng. Vùng thì có thể ở chung một chương trình | Repo có hai vùng, một ứng dụng, một database |
| Đội nhóm | Mỗi vùng nên có một đội chịu trách nhiệm. Nhưng một đội lo được nhiều vùng | Một người viết cả repo này, vẫn có hai vùng |
| Schema của database (một ngăn có tên, chứa một nhóm bảng) | Schema là một cách *giữ* đường ranh. Có schema riêng mà từ vẫn hai nghĩa thì chưa phải | `ordering` và `inventory` có schema riêng *sau khi* đã tách model |

### Trước và sau

Cùng một việc: An thêm áo vào đơn. Trước, ở `clean/without-ddd`, cả ứng dụng là một vùng. Phần đơn hàng cầm nguyên object
`Product`, và tự hỏi nó đã ngừng bán chưa:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/AddOrderLineInteractor.java -->
```java
        Product product =
                products.findBySku(command.sku())
                        .orElseThrow(() -> new ProductNotFoundException(command.sku()));
        if (product.isDiscontinued()) {
            throw new ProductDiscontinuedException(command.sku());
        }
```

Object đó có cả `setName`, `setPrice`. Không có gì cản phần đơn hàng gọi chúng.

Sau, ở `clean/with-ddd`, bán hàng **hỏi kho qua một cửa**, rồi chép câu trả lời thành từ của mình:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/AddOrderLineInteractor.java -->
```java
                    SellableProduct product =
                            inventory.getSellableProduct(new Sku(command.sku()));
                    order.addLine(
                            new ProductSnapshot(product.sku(), product.name(), product.price()),
                            new Quantity(command.quantity()));
```

```mermaid
flowchart LR
    accTitle: Một chiếc áo đi qua ranh giới, đổi tên hai lần
    subgraph I["Vùng kho"]
        A["<b>Product</b><br/>tên, giá, ngừng bán,<br/>phiên bản"]
    end
    subgraph C["Cửa: InventoryApi"]
        B["<b>SellableProduct</b><br/>mã, tên, giá"]
    end
    subgraph O["Vùng bán hàng"]
        D["<b>ProductSnapshot</b><br/>mã, tên,<br/>giá lúc thêm"]
    end
    A --> B --> D
    classDef ban fill:#cfe3fb,stroke:#4a78b0
    classDef kho fill:#d9efdc,stroke:#2f7d4f
    classDef cua fill:#ffffff,stroke:#5b6673,stroke-width:3px
    class A kho
    class B cua
    class D ban
```

Qua vạch thứ nhất, chiếc áo bớt đi một phần: kho chỉ đưa ra vừa đủ. Qua vạch thứ hai, nó không bớt gì, chỉ đổi chủ.
(`InventoryApi` là một *cửa vào* của vùng kho, như ở chương 8. Chỉ khác là người gọi không phải web mà là vùng bên cạnh. Còn
`Product` có giá mà lại nằm trong kho là một chỗ chưa gọn; mục 3 bàn.)

Điều đã đổi: câu hỏi "ngừng bán chưa?" (R5) giờ do kho trả lời, vì kho là nơi biết. Bán hàng không còn cầm `Product` trong tay.

`SellableProduct` và `ProductSnapshot` trông giống hệt nhau. Sao không dùng một? Có hai lý do:

- `Order` nằm ở vòng trong cùng, `SellableProduct` nằm ở vòng use case. Vòng trong không được nhắc tên vòng ngoài (chương 7).
- Hai thứ đổi vì hai chuyện khác nhau. Mai kho thêm "giá khuyến mãi" vào lời của mình, đơn hàng không việc gì phải biết.

### Thử phá

**Thử 1. Đi đường tắt.** Có người muốn báo "hết hàng" ngay lúc khách thêm áo. Họ thấy `StockItem` có sẵn `available()`, bèn viết
thẳng vào `Order`:

<!-- minh hoạ -->
```java
    public void addLineIfInStock(ProductSnapshot product, Quantity quantity, StockItem stock) {
        if (stock.available() < quantity.value()) {
            throw new IllegalArgumentException("Hết hàng.");
        }
        addLine(product, quantity);
    }
```

```bash
./gradlew :clean:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'
```

```text
ArchitectureRulesTest > ordering_uses_inventory_only_through_its_api FAILED
    Method <com.example.shop.ordering.domain.Order.addLineIfInStock(...)>
        calls method <com.example.shop.inventory.domain.StockItem.available()>
11 tests completed, 1 failed
```

(Đã rút gọn.) Để ý: compiler không kêu. `Order` và `StockItem` nằm chung module `entities`, nên `import` được. Người chặn là luật
ArchUnit.

**Thử 2. Đổi tên sản phẩm sau khi đã bán.** An có 2 áo trong đơn. Bên kho đổi "Áo thun" thành "Áo thun cổ tròn", giá lên 250.000đ.
Tác giả gọi API trên cả hai bản:

| | `clean/with-ddd` | `n-layer` |
|---|------------------|-----------|
| Trang sản phẩm | Áo thun cổ tròn, 250.000đ | Áo thun cổ tròn, 250.000đ |
| Đơn của An | Áo thun, 200.000đ, tổng 400.000đ | Áo thun, 200.000đ, tổng 400.000đ |

Giống hệt nhau. Vậy đừng ghi công này cho bounded context. Đơn cũ giữ tên cũ là nhờ quy tắc R6, và `n-layer` cũng chép tên với giá
vào dòng đơn. Bounded context chỉ làm cho việc chép đó có *tên riêng* và có *chỗ riêng*.

**Thử 3. Ghi thẳng một mã hàng không có thật vào database:**

| | `n-layer` | `clean/with-ddd` |
|---|-----------|------------------|
| Bảng dòng đơn có khoá ngoại tới bảng sản phẩm? | Có | Không, vì hai vùng cố ý không nối nhau |
| Thêm dòng `MA-LA`, "Hàng ma", 1.000đ | Bị chặn: `violates foreign key constraint` | **Lọt** |
| Mở đơn ra xem | Vẫn 400.000đ | Có thêm "Hàng ma", tổng 401.000đ |

Đây là cái giá thật của đường ranh. Ứng dụng không bao giờ ghi dòng đó, vì nó luôn hỏi kho trước. Nhưng một người sửa tay trong
database thì ghi được.

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| Một class `Product` cho cả bán hàng lẫn kho, như `without-ddd` | Bán hàng cầm được cả `setName`, `setPrice`. Class phình theo nhu cầu của mọi bên |
| Mỗi vùng một module Gradle | Compiler canh giúp, nhưng bản Clean sẽ từ 4 module thành 7 hoặc 8 (mục 3) |
| Mỗi vùng một ứng dụng, một database | Giữ hàng và lưu đơn không còn chung được một transaction |

Repo chọn hai package trong cùng ứng dụng, một cửa `InventoryApi`, và ArchUnit canh đường tắt.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Đường tắt bị máy chặn | Thử 1. Viết đoạn tương tự ở `clean/without-ddd`, cho `Order` đọc thẳng `Stock`, thì cả sáu luật đều pass |
| Ít thứ phải nhớ cùng lúc | Với vùng bán hàng, cả cái kho chỉ là bốn method của `InventoryApi`. Không cần biết `StockItem`, `Product`, hay chuyện khoá dòng |
| Biết hỏi ai | Chuyện giữ hàng hỏi thủ kho, chuyện đơn hỏi người bán |

Còn lợi ích hay được kể nhất, "đổi bên này thì bên kia đứng yên"? Ở cỡ của repo thì chưa đo được. Mục 3 nói thật chuyện đó.

| Mất | Bằng chứng |
|-----|------------|
| Phải dịch ở ranh giới | Bốn kiểu chỉ để phục vụ cái cửa: `InventoryApi`, `SellableProduct`, `StockRequest`, `StockRequests` |
| Database không canh giúp | Thử 3: "Hàng ma" lọt vào đơn |
| Một việc đi qua hai vùng thì khó lần hơn | Muốn hiểu việc xác nhận đơn, bạn phải mở cả `ordering` lẫn `inventory` |
| Vẽ sai thì phải dời | Dời phần sản phẩm ra vùng riêng (mục 3): 33 file, chưa kể dữ liệu đã lưu |

### Khi nào dùng, khi nào thừa

**Dùng khi** cùng một từ mà hai nhóm người hiểu khác nhau, hoặc một class cứ phình ra vì nhiều người cùng cần.

**Thừa khi** ứng dụng nhỏ và ai cũng hiểu mọi từ như nhau. Khi đó cả ứng dụng là một vùng. Bản `without-ddd` nào trong repo cũng
vậy, và với cỡ này chúng vẫn chạy tốt.

Một vùng vẫn là có bounded context. Thứ cần tránh là có *hai* model lẫn trong một vùng mà không ai hay.

## 2. Tìm chỗ cắt: sáu dấu hiệu

Không có công thức nào cho ra đường ranh. Chỉ có dấu hiệu, và mỗi dấu hiệu là một câu hỏi. Hãy đem chúng áp vào buổi nói chuyện
và bức tường giấy ở chương 11, giữa hai phía bán hàng và kho:

| # | Dấu hiệu | Tự hỏi | Ở cửa hàng | Nên cắt? |
|---|----------|--------|------------|----------|
| 1 | Từ đổi nghĩa | Cùng một chữ mà hai người hiểu khác? | Lượt 25, 26: người bán nói "tên với giá", thủ kho nói "số trên kệ" | Có |
| 2 | Người biết việc đổi | Phải quay sang hỏi người khác? | Đơn hàng hỏi người bán. Giữ hàng hỏi thủ kho | Có |
| 3 | Sự kiện bản lề | Tới việc này có phải nhờ người khác vào làm không? | Có. Tới "xác nhận" phải nhờ kho giữ, tới "xuất giao" phải nhờ kho xuất | Có, và đây là chỗ hai vùng gặp nhau |
| 4 | Tin đi một chiều | Bên này báo, bên kia nghe, khỏi trả lời? | Không. Bán hàng hỏi "đủ hàng không?" và phải chờ câu trả lời | Chưa chắc |
| 5 | Nhịp đổi khác nhau | Phần này đổi hằng tháng, phần kia cả năm không đổi? | Chưa ai nói. Các bước của đơn và cách đếm hàng đều ít đổi | Chưa chắc |
| 6 | Quy tắc cần cả hai bên cùng lúc | Có luật nào phải đúng *ngay*, mà cần dữ liệu của cả hai? | Có. Đơn chỉ được xác nhận khi kho giữ đủ hàng | **Coi chừng** |

Ba dấu hiệu đầu bảo cắt. Dấu hiệu 4 và 5 lưng chừng. Dấu hiệu 6 kéo ngược lại: hai phần này dính nhau mỗi khi đơn cần tới
hàng thật.

Vậy cắt hay không? Repo **cắt model, nhưng giữ hai vùng trong một ứng dụng và một transaction**. Mỗi bên có từ riêng, class
riêng, schema riêng. Riêng lúc xác nhận, huỷ và xuất giao thì cả hai cùng được lưu, hoặc cùng bị bỏ. Cắt nghĩa của từ không
bắt buộc phải cắt luôn chương trình.

So với vùng điểm thưởng ở bản Hexagonal thì thấy ngay khác biệt:

| Dấu hiệu | Bán hàng và kho | Bán hàng và điểm thưởng |
|----------|-----------------|-------------------------|
| 4. Tin đi một chiều? | Không, phải chờ trả lời | Có. "Đơn đã xác nhận", điểm thưởng nghe rồi tự cộng |
| 6. Luật cần cả hai ngay lập tức? | Có | Không. Điểm tới trễ vài giây cũng được |
| Nên tách xa tới đâu | Hai vùng, chung một transaction | Hai vùng, hai transaction. Sau này tách thành hai chương trình cũng dễ hơn, nhưng phải lo chuyện tin báo bị mất (chương 36) |

Mẹo: khi các dấu hiệu cãi nhau, hãy tin dấu hiệu 1 để quyết *có hai model hay không*, và tin dấu hiệu 6 để quyết *hai model
đó nằm xa nhau tới đâu*.

Chương 24, bước 7, áp các dấu hiệu này lên từng cặp của một hệ thống chưa có code.

Hai dấu hiệu nghe rất hay mà không nên dùng: "class này to quá" và "bảng này nhiều cột quá". Chúng chỉ nói code đang mệt,
không nói nên cắt ở đâu.

## 3. Ba cách chia một cửa hàng

Cuối chương 12 có một chỗ lấn cấn: `Product`, thứ có *giá*, lại nằm trong vùng kho, dù thủ kho nói "giá thì mình không quan tâm".
Hãy vẽ thử cả ba cách chia rồi so.

**Cách 1. Một vùng.** Mọi thứ chung một model, như `clean/without-ddd`.

```mermaid
flowchart LR
    accTitle: Cách 1. Một vùng cho cả cửa hàng
    subgraph S["Cửa hàng"]
        direction LR
        O["Order"] --- P["Product<br/>tên, giá"] --- T["Stock<br/>tồn, giữ"]
    end
    classDef o fill:#cfe3fb,stroke:#4a78b0
    class O,P,T o
```

- **Được:** ít class nhất. Không phải dịch gì.
- **Mất:** đơn hàng chạm được vào tồn kho và giá. Chỉ có ý thức của người viết code giữ cho đúng.

**Cách 2. Hai vùng.** Repo chọn cách này. Kho giữ luôn tên và giá sản phẩm.

```mermaid
flowchart LR
    accTitle: Cách 2. Bán hàng và kho. Kho giữ cả tên và giá
    subgraph BH["Bán hàng"]
        O["Order<br/>ProductSnapshot"]
    end
    subgraph K["Kho"]
        direction TB
        P["Product<br/>tên, <b>giá</b>"] ~~~ T["StockItem<br/>tồn, giữ"]
    end
    O -->|"hỏi giá, nhờ giữ,<br/>nhờ trừ"| K
    classDef ban fill:#cfe3fb,stroke:#4a78b0
    classDef kho fill:#d9efdc,stroke:#2f7d4f
    classDef lac fill:#fbd2a5,stroke:#c07a2c
    class O ban
    class T kho
    class P lac
```

- **Được:** đơn hàng và tồn kho tách hẳn. Chỉ có một cửa phải giữ.
- **Mất:** giá nằm nhầm chỗ. Người lo giá là người bán, mà class lại ở vùng kho. Trong vùng kho, "sản phẩm" có hai nghĩa.

**Cách 3. Ba vùng.** Thêm vùng *danh mục*: cửa hàng đang bán gì, tên gì, giá bao nhiêu.

```mermaid
flowchart LR
    accTitle: Cách 3. Thêm vùng danh mục
    subgraph BH["Bán hàng"]
        O["Order<br/>ProductSnapshot"]
    end
    subgraph DM["Danh mục"]
        P["Product<br/>tên, giá"]
    end
    subgraph K["Kho"]
        T["StockItem<br/>tồn, giữ"]
    end
    BH -->|"hỏi giá"| DM
    BH -->|"nhờ giữ, nhờ trừ"| K
    DM -->|"có mặt hàng mới"| K
    classDef ban fill:#cfe3fb,stroke:#4a78b0
    classDef kho fill:#d9efdc,stroke:#2f7d4f
    classDef dm fill:#fbd2a5,stroke:#c07a2c
    class O ban
    class T kho
    class P dm
```

- **Được:** trong mỗi vùng, "sản phẩm" có đúng một nghĩa. Đúng nhất về từ ngữ.
- **Mất:** thêm một cửa phải giữ, và một mũi tên mới: tạo sản phẩm mới thì danh mục phải báo kho mở sổ tồn.

Chấm ba cách bằng những câu cụ thể:

| Câu hỏi | Một vùng | Hai vùng | Ba vùng |
|---------|----------|----------|---------|
| Trong một vùng, "sản phẩm" có mấy nghĩa? | Ba: thứ trong đơn, thứ đang bán, thứ trên kệ | Ở kho: hai | Một |
| Có mấy cửa phải giữ? | 0 | 1 | 2 |
| Tạo một sản phẩm mới đụng tới mấy vùng? | 1 | 1 | 2 |
| Đổi cách tính giá thì sửa ở đâu? | Cùng chỗ với mọi thứ | Trong vùng kho, hơi kỳ | Trong vùng danh mục |

**Còn cách thứ tư: đưa giá về vùng bán hàng?** Người lo giá là người bán mà. Repo có nghĩ tới và loại sớm: khi đó vùng bán
hàng, phần cốt lõi, phải gánh luôn việc nhập và sửa sản phẩm. "Người bán" ở đây làm hai việc khác nhau, nhận đơn và quản lý
danh mục. Cùng một người không có nghĩa là cùng một vùng.

### Vậy sao repo không chọn cách đúng nhất?

Định nghĩa ở mục 1 nói mỗi từ một nghĩa. Đó là đích để nhắm tới. Vùng kho của repo đang lệch đích, có chủ ý.

Vì phần sản phẩm của cửa hàng này gần như không có quy tắc: ngừng bán thì không bán nữa (R5), mã chỉ dùng một lần (R13), hết. Dựng
thêm một vùng cho nó là thêm một cửa, một schema, một bộ class dịch, để giữ hai quy tắc. Chưa đáng.

Nhưng "chưa đáng" chỉ nghe lọt tai nếu sau này đổi ý không quá đắt. Đắt cỡ nào? Tác giả đã tách thử vùng danh mục ra, trên một bản
sao của `clean/with-ddd`:

| Đo gì | Kết quả |
|-------|---------|
| File bị đổi, trên khoảng 140 file | 33, trong đó 12 file chủ yếu là dời chỗ |
| File của vùng bán hàng bị đổi | 1: `AddOrderLineInteractor`, từ hỏi kho sang hỏi danh mục |
| Test sau khi tách | 112 pass, là cả bộ test lúc đó |
| Thứ phải viết mới | Cửa `CatalogApi`, và một method để kho mở sổ tồn khi có mặt hàng mới |

Một phần tư số file, làm trong một buổi. Không rẻ, nhưng chịu được.

Đừng vội khen con số 1. Tác giả soi lại `clean/without-ddd`, bản không có đường ranh nào: bên đơn hàng cũng chỉ có đúng một
file dùng `Product`. Dời đi cũng chỉ sửa một file. Vậy ở cỡ này, con số 1 là do *chỉ có một chỗ cần hỏi giá*, không phải do
đường ranh. Việc của đường ranh là giữ cho con số đó **không lớn lên** khi có thêm mười người cùng viết, và repo một người
làm thì không chứng minh được điều đó.

Cũng nói cho công bằng: lần tách này làm lúc chưa có dữ liệu thật. Cửa hàng đã chạy hai năm thì còn phải dời bảng `products`
sang schema mới, và việc đó mới tốn công.

**Khi nào nên tách?** Khi giá bắt đầu có quy tắc của riêng nó: giá theo mùa, giá cho khách quen. Hoặc khi có một người chỉ
lo giá. Lý do đầy đủ nằm ở [ADR 008](adr/008-ranh-gioi-context.md).

## 4. Một trang cho mỗi vùng

Vẽ xong ranh giới, hãy viết ra một trang cho mỗi vùng. Nhóm DDD Crew có một mẫu tên là *Bounded Context Canvas*, bản hiện
nay là bản 5, có 11 ô. Dưới đây là bản rút gọn cho người mới: tên vùng ghi ở trên, tám ô ở dưới. Hai ô bị bỏ là *kiểu hành
vi* của vùng và *cách đo* xem ranh giới có ổn không.

**Vùng bán hàng (`ordering`)**

| Ô | Nội dung |
|---|----------|
| Để làm gì | Nhận đơn của khách và theo nó tới lúc giao xong |
| Loại (chương 10) | Core |
| Ai nhờ nó, việc gì | Khách: tạo đơn, thêm bớt, xác nhận, huỷ. Thủ kho: xuất giao, báo giao xong |
| Nó nhờ ai, việc gì | Kho: hỏi giá, giữ, thôi giữ, trừ. Cổng thanh toán: thu, hoàn |
| Từ của riêng nó | Đơn nháp, dòng, bản chụp sản phẩm, xác nhận, giao xong |
| Quy tắc nó giữ | R1 tới R4, R6 tới R8, R11, R12, R14 |
| Đang giả định | Kho trả lời ngay, và lưu cùng một transaction |
| Còn chưa biết | Khách cần 20.000 cái thì gọi ai? Gói rồi mà khách huỷ thì ai mở gói? |

**Vùng kho (`inventory`)**

| Ô | Nội dung |
|---|----------|
| Để làm gì | Biết còn bao nhiêu hàng để hứa với khách, *và* đang bán gì, giá bao nhiêu |
| Loại (chương 10) | Supporting |
| Ai nhờ nó, việc gì | Vùng bán hàng: qua `InventoryApi`. Người bán: thêm, sửa, ngừng bán sản phẩm. Thủ kho: nhập kho |
| Nó nhờ ai, việc gì | Không nhờ ai |
| Từ của riêng nó | Tồn thật, đang giữ, khả dụng, nhập kho, trừ kho, ngừng bán |
| Quy tắc nó giữ | R5, R9, R10, R13 |
| Đang giả định | Cửa hàng chỉ có một kho |
| Còn chưa biết | Khi giá có quy tắc riêng thì ai giữ? |

Nhìn ô đầu của vùng kho: có một chữ **và** in nghiêng. Một vùng mà không nói được mục đích bằng một vế thì có lẽ đang chứa
hai vùng. Ô thứ ba cũng nói vậy: hai người khác nhau cùng dùng vùng này, cho hai việc khác nhau. Đây là điểm yếu ở mục 3, và
lần này nó tự hiện ra khi bạn điền giấy, không cần ai chỉ.

Mẫu trống để chép:

```text
Vùng: ....................

| Ô                       | Nội dung |
|-------------------------|----------|
| Để làm gì (một vế thôi) |          |
| Loại                    |          |
| Ai nhờ nó, việc gì      |          |
| Nó nhờ ai, việc gì      |          |
| Từ của riêng nó         |          |
| Quy tắc nó giữ          |          |
| Đang giả định           |          |
| Còn chưa biết           |          |
```

## 5. Trong code trông thế nào

Đường ranh trên giấy phải thành thứ gì đó trong code, không thì sáu tháng sau nó biến mất. Trong `clean/with-ddd`, mỗi vùng
là một package, có mặt ở mỗi vòng:

| Vòng (module) | Bán hàng | Kho |
|---------------|----------|-----|
| `entities` | `ordering.domain` | `inventory.domain` |
| `use-cases` | `ordering.application` | `inventory.application`, và **`inventory.api`** là cửa |
| `interface-adapters` | `adapters.persistence.ordering` | `adapters.persistence.inventory` |
| Database | schema `ordering` | schema `inventory` |

(Ba kiểu dùng chung `Sku`, `Quantity`, `Money` nằm ở `sharedkernel`, trong vòng `entities`.)

Đọc theo hàng là *vòng*, của chương 7 và 8. Đọc theo cột là *vùng*, của chương này. Hai cách chia cắt ngang nhau, không cách
nào thay cách nào.

Package đặt theo nghiệp vụ như `ordering`, `inventory` được Evans gọi là **Module**: tên package cũng là một phần của model,
đọc danh sách là thấy cửa hàng có những mảng nào. `n-layer` chia theo loại class (`controller`, `service`, `entity`), đọc tên
package chỉ thấy công nghệ. Chữ *Module* này khác module Gradle ở cột đầu của bảng trên.

Ai canh đường ranh? Có ba người gác, và họ gác được những thứ khác nhau:

| Người gác | Chặn được | Không chặn được |
|-----------|-----------|-----------------|
| Compiler | Vòng trong gọi ra vòng ngoài, vì mỗi vòng là một module | `Order` gọi `StockItem`, vì cả hai cùng module `entities` |
| Luật ArchUnit | `Order` gọi `StockItem` (thử 1) | Chỗ luật không nhắc tên: luật này chỉ canh phần lõi, chưa canh `adapters.persistence.ordering` |
| Schema riêng | Nhìn là biết bảng nào của ai | Tự nó không cấm ai cả |

Luật ở hàng giữa chỉ có vài dòng:

<!-- trích: clean/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java -->
```java
    @ArchTest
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

Đọc thành lời: không class nào trong lõi của bán hàng được dùng ruột của kho. Chữ `inventory.api` không có trong danh sách
cấm, nên nó là đường đi duy nhất.

Muốn chính compiler chặn thì tách mỗi vùng thành module riêng:
- **Được:** không ai lỡ tay `import` được nữa.
- **Mất:** bản Clean đang có 4 module sẽ thành 7 hoặc 8, vì mỗi vùng cần đủ các vòng của nó. Với hai vùng nhỏ, một luật
  ArchUnit rẻ hơn nhiều.

## 6. Quá to, quá nhỏ

Vẽ ranh giới lần đầu thường sai. Điều quan trọng là nhận ra sớm:

| Dấu hiệu | Vùng quá to | Vùng quá nhỏ |
|----------|-------------|--------------|
| Khi nói về mục đích | Phải dùng chữ "và" | Không nói được nếu không nhắc tới vùng bên cạnh |
| Khi đổi một quy tắc | Phải hỏi ba nhóm người | Phải sửa hai, ba vùng cùng lúc |
| Khi đọc code | Một class có nhóm trường chỉ vài người dùng | Phần lớn class chỉ làm việc dịch qua dịch lại |
| Khi chạy | Ai cũng khoá cùng một bảng | Một cú bấm của khách phải hỏi qua năm vùng |

Phân vân thì vẽ to trước. Tách một vùng to thành hai dễ hơn gộp hai vùng nhỏ, vì lúc gộp bạn phải chọn xem nghĩa của ai được giữ.

Gộp cũng là một quyết định tốt. Hai vùng mà lần nào cũng đổi cùng nhau, từ nào cũng cùng nghĩa, thì thật ra là một.

**Một subdomain có thể có nhiều vùng.** Verraes và Wirfs-Brock kể về một nhà bán buôn linh kiện sáp nhập với đối thủ. Sau khi sáp
nhập, công ty có *một* mảng bán hàng nhưng *hai* cách bán: cùng có đơn, có chiết khấu, mà quy trình và quy tắc khác nhau. Họ
giữ hai vùng. Bài học của hai tác giả: câu "gộp được không?" là câu hỏi sai. Câu đúng là "có *nên* gộp không?".

Bây giờ cửa hàng có hai vùng, ba nếu tính điểm thưởng, và một cổng thanh toán đứng ngoài. Chúng phải nói chuyện với nhau. Ai
gọi ai? Bên này đổi thì bên kia có phải chạy theo không? Mỗi mũi tên trong các hình ở trên là một mối quan hệ, và mỗi loại
quan hệ có một cái giá riêng. Đó là chương 14.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Mỗi bảng một vùng | Mười vùng, việc gì cũng phải đi qua năm | Cắt theo nghĩa của từ, không theo bảng |
| Chia vùng xong là tách microservice luôn | Trả giá của mạng khi chưa biết ranh giới có đúng không | Để chung một ứng dụng trước. Ranh giới đứng vững thì tách sau |
| Có package riêng nhưng vẫn `import` thẳng của nhau | Hai vùng trên giấy, một vùng trong code | Một cửa, và một luật ArchUnit canh cửa đó |
| Dùng chung object cho cả hai vùng "vì giống nhau" | Bên này thêm trường thì bên kia phải theo | Giống nhau hôm nay chưa chắc giống nhau ngày mai. Chép thành class của mình, trừ vài kiểu rất nhỏ hai bên đã thoả thuận (chương 14) |
| Coi ranh giới lần đầu là mãi mãi | Giá có quy tắc riêng rồi vẫn cố nhét trong kho | Xem lại khi ô "để làm gì" có thêm một chữ "và" |
| Cãi nhau để thống nhất một nghĩa cho cả công ty | Họp mãi, ra một class 40 trường | Hai nghĩa thì hai vùng |

## Bài tập

1. **Một từ, mấy nghĩa.** Một trung tâm tiếng Anh có ba nhóm người: phòng đào tạo xếp lịch và giáo viên, phòng thu ngân thu
   học phí, và người giữ chìa khoá phòng học. Với mỗi nhóm, chữ *lớp* là gì? Cần nhớ gì về nó? Vẽ các vùng, và chỉ ra ít
   nhất chúng phải chung nhau những gì.
2. **Thử phá chiều ngược.** Trong `clean/with-ddd`, viết vào `StockItem` một method `reserveFor(Order order)`. Đoán xem
   compiler có kêu không, luật nào fail, rồi chạy lệnh ở thử 1. Vì sao chiều này cũng bị cấm? Xong thì `git restore clean`.
3. **Điền một trang.** Mở
   [LoyaltyAccount](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/loyalty/domain/LoyaltyAccount.java) và
   [CustomerId](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/loyalty/domain/CustomerId.java) và
   [UpdateLoyaltyPointsService](../hexagonal/with-ddd/application/src/main/java/com/example/shop/loyalty/application/service/UpdateLoyaltyPointsService.java),
   chỗ tin báo của bán hàng đi vào. Bỏ qua các từ chưa học trong chú thích. Điền tám ô ở mục 4 cho vùng điểm thưởng.
4. **Yêu cầu mới.** Người bán nói: "Từ tháng sau, khách quen được giảm giá, cuối tuần có giá riêng." Đặt sáu dấu hiệu ở mục
   2 vào giữa *giá* và *kho*, xem giá có nên ra vùng riêng chưa. Nếu tách, class nào của vùng bán hàng phải sửa?

## Tự kiểm tra

1. Bounded context là gì? Nói bằng một câu có chữ "từ" và chữ "nghĩa".
2. Subdomain khác bounded context ở chỗ nào?
3. Hai vùng của repo nằm chung một ứng dụng và một transaction. Vậy tách để làm gì?
4. `SellableProduct` và `ProductSnapshot` có cùng ba ô. Vì sao không gộp làm một?
5. Đơn cũ giữ tên cũ khi sản phẩm đổi tên. Vì sao không nên kể đó là công của bounded context?

Đáp án: [phụ lục đáp án, chương 13](phu-luc-dap-an.md#chương-13).

## Đọc thêm

- Cùng chỗ này ở ba bản `with-ddd`: thêm dòng vào đơn ([Clean](../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/AddOrderLineInteractor.java), [Hexagonal](../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/AddOrderLineService.java), [Onion](../onion/with-ddd/application-service/src/main/java/com/example/shop/ordering/application/DefaultOrderApplicationService.java)).
- Martin Fowler, [BoundedContext](https://martinfowler.com/bliki/BoundedContext.html), 2014. Ngắn, có chuyện cái đồng hồ điện.
- Mathias Verraes, Rebecca Wirfs-Brock, [Splitting a Domain Across Multiple Bounded
  Contexts](https://verraes.net/2021/06/split-domain-across-bounded-contexts/), 2021. Vì sao một mảng có thể có nhiều vùng.
- DDD Crew, [Bounded Context Canvas](https://github.com/ddd-crew/bounded-context-canvas). Mẫu đầy đủ 11 ô.
- Eric Evans, [DDD Reference](https://www.domainlanguage.com/ddd/reference/), 2015, mục Bounded Context. Chưa tới một trang.
