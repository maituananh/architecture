# Chương 38: Bản đồ các kiến trúc khác

## Mục tiêu

Đọc xong chương này, bạn:
- nghe tên một kiến trúc thì biết nó trả lời câu hỏi nào;
- nói được mỗi cái được gì, mất gì, và dấu hiệu nào cho thấy cần tới nó;
- biết chúng dùng chung được với Clean, Hexagonal, Onion và DDD ra sao.

| Câu hỏi | Mục |
|---------|-----|
| Các tên này khác loại nhau thế nào? | 1 |
| Chia code trong một ứng dụng còn những cách nào? | 2, 3, 4 |
| Khi nào tách thành nhiều ứng dụng? | 5 |
| Báo tin, tách đường đọc, lưu sự kiện là gì? | 6, 7, 8 |

**Chương này khác các chương trước.** Nó viết theo bài của những người đặt tên hoặc mô tả kỹ nhất từng kiến trúc. Repo không
dựng thử kiến trúc nào trong bảy kiến trúc này để đo. Vài chỗ repo đã làm một phần, chương nói rõ chỗ nào. Code trong chương
phần lớn là **minh hoạ**, chưa chạy. Trước mỗi bảng được, mất có ghi ý lấy từ đâu. Các mục "Khi nào cần" và "So với những gì
đã học" mà không dẫn tên ai là nhận định của người viết sách.

## 1. Ba loại câu hỏi

Người mới hay hỏi "nên dùng Hexagonal hay Microservices?". Câu đó giống hỏi "nên sơn tường màu xanh hay xây nhà hai tầng?": hai
việc khác loại, chọn cái này không bỏ được cái kia. Các tên bạn hay nghe chia làm ba loại:

| Loại câu hỏi | Kiến trúc |
|--------------|-----------|
| Code **trong một ứng dụng** xếp thế nào | N-Layer, Clean, Hexagonal, Onion, Modular Monolith, Vertical Slice, Microkernel |
| Chạy **mấy ứng dụng** | Một (monolith), hay nhiều (Microservices) |
| Dữ liệu **lưu và truyền** thế nào | Event-Driven, CQRS, Event Sourcing |

Vì khác loại nên một hệ thống dùng được nhiều cái cùng lúc. Một cửa hàng đã lớn có thể có hai ứng dụng chạy riêng (đã đi theo
Microservices, mục 5), trong đó ứng dụng bán hàng chia module, và một module của nó dùng ý Microkernel:

```mermaid
flowchart LR
    accTitle: Một hệ thống dùng cùng lúc nhiều kiến trúc
    subgraph A["Ứng dụng bán hàng, chia module"]
        O["Đơn hàng<br/>Hexagonal, CQRS"]
        K["Khuyến mãi<br/>Microkernel"]
        O --> K
    end
    A -- "sự kiện" --> W["Ứng dụng kho<br/>N-Layer"]
```

Bốn kiến trúc bạn đã học, N-Layer, Clean, Hexagonal, Onion, đều thuộc loại thứ nhất. Ba cái còn lại của loại thứ nhất ở mục 2,
3, 4.

## 2. Modular Monolith

### Vấn đề

*Monolith* là hệ thống đóng gói và triển khai thành **một** khối: một file jar, một lần khởi động. Monolith hay bị chê là rối.
Nhưng Kamil Grzybek, trong [bài giới thiệu năm 2019](https://www.kamilgrzybek.com/blog/posts/modular-monolith-primer), chỉ
ra rằng chữ "monolith" chỉ nói về cách triển khai, không nói gì về chất lượng bên trong.

**Modular Monolith** là một monolith mà bên trong chia thành các **module** theo nghiệp vụ. Theo Grzybek, một module đúng nghĩa
thì độc lập (ít dính tới module khác), có đủ những gì nó cần cho phần nghiệp vụ của mình, giấu bên trong, và có một cửa công
khai rõ ràng.

Ông cũng chỉ ra một chỗ hay nhầm: chia theo tầng kỹ thuật (`web`, `domain`, `persistence`) không cho sự độc lập, vì một thay
đổi nghiệp vụ cắt ngang mọi tầng.

### Hình

```mermaid
flowchart TD
    accTitle: Modular Monolith, một ứng dụng với các module theo nghiệp vụ
    subgraph APP["Một ứng dụng, một lần triển khai"]
        direction LR
        O["Bán hàng"] -->|"qua cửa"| K["Kho"]
        P["Điểm thưởng"]
    end
    O -.->|"tin"| P
```

### Với cửa hàng này

Bản [hexagonal/with-ddd/](../hexagonal/with-ddd/) đã đi một phần đường. Mỗi vùng là một package (`ordering`, `inventory`,
`loyalty`), bán hàng và kho có schema riêng trong database, và bán hàng chỉ gọi kho qua `InventoryApi`. Luật này được máy canh:

<!-- trích: hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java -->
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

Chưa đủ độc lập ở mấy chỗ:

- xác nhận đơn dùng một transaction cho cả hai vùng;
- báo cáo `join` bảng của hai vùng ([chương 37](37-ranh-gioi-ben-ngoai.md#2-read-model));
- lỗi của kho khai ở `inventory.domain`, và adapter web `import` thẳng chúng. Luật ở trên không thấy chỗ này, vì nó chỉ xét
  package `ordering`;
- hai vùng dùng chung `Money`, `Sku`, `Quantity`;
- các module Gradle của repo chia theo tầng kỹ thuật, đúng kiểu mà Grzybek nói là không phải module.

Một bản modular chặt hơn sẽ để mỗi vùng là một module Gradle, chỉ lộ cửa của nó. Cái giá là thêm module phải nuôi
([chương 13](13-bounded-context.md) ước bản Clean đi từ 4 module lên 7 hoặc 8):

<!-- minh hoạ -->
```kotlin
// settings.gradle.kts: chia theo nghiệp vụ
include("shared-kernel", "inventory-api", "inventory", "ordering", "app")

// ordering/build.gradle.kts: chỉ thấy cửa của kho, không thấy ruột
dependencies {
    implementation(project(":shared-kernel"))       // Money, Sku, Quantity
    implementation(project(":inventory-api"))
}
```

### Được gì, mất gì

Bài của Grzybek chỉ định nghĩa, phần so ưu nhược ông để cho bài sau. Hai bảng dưới là nhận định của người viết sách.

| Được | Ví dụ |
|------|-------|
| Ranh giới nghiệp vụ rõ mà chưa phải trả giá của mạng | Gọi kho vẫn là gọi method |
| Vẽ sai ranh giới thì sửa được bằng refactor | Dời class giữa hai package, IDE làm giúp |
| Là bước đệm nếu sau này cần tách | Bán hàng đã chỉ đi qua `InventoryApi`, dù cửa này còn phải đổi ([chương 37](37-ranh-gioi-ben-ngoai.md#3-tách-ra-xa-hơn)) |

| Mất | Ví dụ |
|-----|-------|
| Ranh giới phải tự giữ | Không có luật kiến trúc thì một dòng `import` là xong |
| Vẫn triển khai cả khối | Sửa một dòng ở điểm thưởng cũng phải khởi động lại bán hàng |
| Một module lỗi nặng kéo cả ứng dụng | Hết bộ nhớ ở báo cáo thì xác nhận đơn cũng chết |

### Khi nào cần

- Ứng dụng có từ hai vùng nghiệp vụ trở lên, và người làm đã bắt đầu giẫm chân nhau.
- **Thừa khi** chỉ có một vùng, hoặc ứng dụng nhỏ tới mức một người nhớ hết.

### So với những gì đã học

Đây không phải thứ thay Clean, Hexagonal hay Onion. Nó chia theo **nghiệp vụ**, ba cái kia chia theo **vai trò kỹ thuật**. Ghép
được cả hai: bên trong mỗi module dùng Hexagonal, hoặc module phức tạp dùng Hexagonal còn module đơn giản viết N-Layer. Bounded
Context ([chương 13](13-bounded-context.md)) là cách tìm ra các module.

## 3. Vertical Slice

### Vấn đề

Thêm một chức năng ở kiến trúc chia lớp thường phải đụng mọi lớp: controller, service, interface, repository, DTO. Jimmy Bogard,
trong [bài năm 2018](https://www.jimmybogard.com/vertical-slice-architecture/), đề xuất xoay dao 90 độ: chia theo **từng yêu
cầu** của người dùng. Mọi thứ của "xác nhận đơn", từ web tới SQL, nằm cạnh nhau. Một khối như vậy gọi là một **lát cắt**
(*slice*). Câu hướng dẫn của ông: giảm dính giữa các lát, tăng dính bên trong một lát.

### Hình

```mermaid
flowchart TD
    accTitle: Vertical Slice, mỗi chức năng một lát cắt từ web tới database
    subgraph S1["Thêm dòng"]
        direction TB
        A1["web"] --> A2["xử lý"] --> A3["SQL"]
    end
    subgraph S2["Xác nhận đơn"]
        direction TB
        B1["web"] --> B2["xử lý"] --> B3["SQL"]
    end
```

### Với cửa hàng này

<!-- minh hoạ -->
```text
features/
  addorderline/   AddOrderLineEndpoint, AddOrderLineHandler, AddOrderLineSql
  confirmorder/   ConfirmOrderEndpoint, ConfirmOrderHandler, ConfirmOrderSql
  salesreport/    SalesReportEndpoint, SalesReportSql
model/            Order      (dùng chung cho những lát phải giữ luật)
```

Mỗi lát tự chọn cách làm. Báo cáo không có luật nào: endpoint gọi thẳng câu SQL. Xác nhận đơn có luật: handler nạp đơn bằng SQL
của lát mình, gọi `Order` trong `model/` để giữ luật, rồi lưu. Cửa vào của lát đó:

<!-- minh hoạ -->
```java
@RestController
class ConfirmOrderEndpoint {

    private final ConfirmOrderHandler handler;

    // ... constructor

    @PostMapping("/api/orders/{orderNumber}/confirm")
    OrderResponse confirm(
            @PathVariable String orderNumber,
            @RequestHeader("Idempotency-Key") String key,
            @RequestBody ConfirmRequest request) {
        return handler.handle(orderNumber, key, request.paymentToken());
    }
}
```

So với bản Hexagonal của repo: xác nhận đơn ở đó nằm rải ở `adapter-in-web`, `application`, `domain`,
`adapter-out-persistence` và `adapter-out-payment`. Ở đây, phần riêng của việc đó nằm trong một thư mục.

### Được gì, mất gì

Theo Bogard:

| Được | Ví dụ |
|------|-------|
| Thêm chức năng chủ yếu là thêm code | Thêm "đổi địa chỉ giao" là thêm một thư mục |
| Bớt được nhiều lớp trừu tượng | Không cần interface cho mỗi use case |
| Mỗi lát tự chọn cách làm | Báo cáo dùng SQL, xác nhận dùng model |

| Mất | Ví dụ |
|-----|-------|
| Cần đội biết nhận ra code xấu và refactor | Bogard nói thẳng: không nhận ra lúc một lớp ôm quá nhiều việc thì kiểu này không hợp |

Nhận định của người viết sách:

| Mất | Ví dụ |
|-----|-------|
| Luật dùng chung dễ bị chép | "Chỉ đơn nháp mới sửa được dòng" (R2) cần ở cả lát thêm dòng lẫn lát bỏ dòng |

Cách chữa luật bị chép là giữ model chung, như thư mục `model/` ở trên. [Chương 34](34-ddd-co-dang-khong.md) đã thấy R2 bị viết hai lần
ngay ở bản Clean không DDD, nơi mỗi use case một class, nên cái mất này không riêng của Vertical Slice.

### Khi nào cần

- Ứng dụng nhiều chức năng nhỏ, ít dùng chung với nhau, và độ phức tạp mỗi chức năng rất khác nhau.
- **Thừa khi** phần lớn chức năng cùng xoay quanh một model nhiều luật.

### So với những gì đã học

Bogard đặt nó đối lại kiểu chia lớp: ông cho rằng Onion, Clean chỉ hợp với một phần nhỏ các yêu cầu. Đó là quan điểm của ông,
sách này không đo nên không kết luận. Trên thực tế vẫn mượn được hai bên: lát cắt cho phần đơn giản, và một model DDD dùng chung
cho phần nhiều luật.

## 4. Microkernel

### Vấn đề

Phần mềm bán cho nhiều cửa hàng, mỗi nơi muốn một kiểu khuyến mãi. Sửa lõi cho từng khách thì lõi đầy `if`. **Microkernel**, hay
kiến trúc plug-in, chia làm hai: một **lõi** nhỏ lo việc chung, và các **plug-in** là phần cắm thêm. Lõi đặt ra một **điểm cắm**,
tức một interface mà plug-in phải theo, và không biết trước có những plug-in nào.

Tên mượn từ hệ điều hành, nơi phần nhân được giữ nhỏ nhất có thể. Ý này có ở nhiều chỗ: mẫu
[Plugin](https://martinfowler.com/eaaCatalog/plugin.html) trong sách của Fowler (chọn class lúc cấu hình thay vì lúc biên dịch),
và Eclipse, công cụ lập trình được [dựng quanh plug-in](https://help.eclipse.org/latest/topic/org.eclipse.platform.doc.isv/guide/arch.htm).
Cuốn hay được trích cho tên "microkernel architecture" là *Software Architecture Patterns* của Mark Richards; người viết sách này
chưa đọc được chương đó.

### Hình

```mermaid
flowchart TD
    accTitle: Microkernel, lõi nhỏ và các plug-in cắm vào điểm cắm
    C["Lõi: đơn hàng"] --> E["Điểm cắm:<br/>chương trình giảm giá"]
    P1["Plug-in: giảm 10%"] -.-> E
    P2["Plug-in: giảm 50.000đ"] -.-> E
```

### Với cửa hàng này

Repo có hai chương trình khuyến mãi, viết ngay trong lõi:

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/DiscountService.java -->
```java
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

Thêm chương trình là sửa file này rồi đóng gói lại. Muốn **cắm thêm** mà không sửa lõi thì lõi khai một điểm cắm, và tìm plug-in
lúc chạy, chẳng hạn bằng [`ServiceLoader`](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/ServiceLoader.html)
của Java:

<!-- minh hoạ -->
```java
public interface PromotionPlugin {
    Promotion promotion();
}

// Lõi gom mọi plug-in có trong classpath
List<Promotion> promotions = ServiceLoader.load(PromotionPlugin.class).stream()
        .map(provider -> provider.get().promotion())
        .toList();
```

Mỗi plug-in là một jar riêng, khai tên class của mình trong thư mục `META-INF/services`.

Với khuôn hiện tại, plug-in thêm được mã mới, điều kiện mới (`OrderSpecification` là interface) và mức giảm mới theo phần trăm
hay số tiền. Nó **không** thêm được kiểu giảm mới như "mua 2 tặng 1": `Discount` là `sealed`, và
[chương 35](35-domain-service-policy-specification.md) đã nói muốn thêm kiểu đó phải đổi chữ ký. Điểm cắm chỉ mở đúng chỗ bạn
đã đoán trước.

### Được gì, mất gì

Hai bảng là nhận định của người viết sách; lỗi `ServiceConfigurationError` lấy từ tài liệu Java.

| Được | Ví dụ |
|------|-------|
| Thêm tính năng không sửa lõi | Thả thêm một jar là có mã giảm giá mới, trong các kiểu giảm lõi đã biết |
| Mỗi khách một bộ tính năng | Cửa hàng A cài "giảm 10%", cửa hàng B thì không |

| Mất | Ví dụ |
|-----|-------|
| Điểm cắm là lời hứa khó đổi | Plug-in dùng `Order`, nên đổi `Order` là vỡ plug-in của người khác |
| Lỗi dời từ lúc biên dịch sang lúc chạy | Khai sai tên class thì `ServiceLoader` ném `ServiceConfigurationError` khi nạp |
| Khó biết hệ thống đang chạy những gì | Đọc code lõi không thấy danh sách chương trình |

Hai dòng cuối của bảng "Mất" đi cùng việc **tìm plug-in lúc chạy**. Dòng đầu có ngay khi người khác viết plug-in cho bạn.

### Khi nào cần

- Sản phẩm cài cho nhiều khách, mỗi nơi một bộ tính năng, hoặc người ngoài đội được viết thêm phần mở rộng.
- **Thừa khi** một đội viết hết và triển khai một bản. Lúc đó một danh sách trong code, như `DiscountService` ở trên, là đủ.

### So với những gì đã học

`PaymentPort` với hai adapter đã mang hình dạng này: lõi đặt interface, bên ngoài cắm vào
([chương 28](28-hexagonal.md)). Khác ở quy mô: Microkernel coi việc cắm thêm là trục chính của cả một ứng dụng hay một module, và
thường cho người ngoài viết phần cắm.

## 5. Microservices

### Vấn đề

Ứng dụng đã lớn, nhiều đội cùng làm. Ai muốn phát hành cũng phải chờ cả khối. Muốn thêm máy cho phần đang tải nặng thì phải nhân
bản cả ứng dụng. James Lewis và Martin Fowler, trong [bài năm 2014](https://martinfowler.com/articles/microservices.html), mô tả
**Microservices**: một ứng dụng làm thành nhiều **service** nhỏ, mỗi cái chạy trong tiến trình riêng, nói chuyện qua mạng, xoay
quanh một phần nghiệp vụ, và triển khai độc lập. Chính hai tác giả ghi rằng không có định nghĩa hình thức cho từ này.

### Hình

```mermaid
flowchart LR
    accTitle: Microservices, mỗi service một tiến trình và một database
    O["Service<br/>bán hàng"] -->|"qua mạng"| K["Service<br/>kho"]
    O --> D1[("DB bán hàng")]
    K --> D2[("DB kho")]
```

### Với cửa hàng này

Tách kho thành service riêng. [Chương 37](37-ranh-gioi-ben-ngoai.md#3-tách-ra-xa-hơn) đã liệt kê những chỗ sẽ gãy: giữ hàng và
xác nhận đơn không còn chung transaction, huỷ đơn hoàn tiền hỏng thì kho đã lỡ nhả hàng, `InventoryApi` phải đổi.

### Saga

Không còn chung transaction thì làm sao "giữ hàng, thu tiền, xác nhận" khỏi dở dang? Một cách hay dùng là
[**Saga**](https://microservices.io/patterns/data/saga.html), Chris Richardson mô tả là một chuỗi transaction cục bộ. Bước sau
hỏng thì chạy **bước bù** ([chương 36](36-su-kien-va-dung-tre.md)), tức thao tác ngược để gỡ việc bước trước đã commit.

<!-- minh hoạ -->
```java
inventory.reserve(orderNumber, goods);                 // bước 1, commit ở kho
ChargeResult result = payment.charge(key, total, token); // bước 2, cổng thanh toán
if (result instanceof ChargeResult.Declined) {
    inventory.release(orderNumber, goods);             // bù cho bước 1
    markPaymentFailed(orderNumber);
    return;
}
confirmOrder(orderNumber);                             // bước 3, commit ở bán hàng
```

Đoạn này mới bù cho một kiểu hỏng là thẻ bị từ chối. `charge` ném lỗi, tức không biết đã thu chưa, thì không được bù ngay: phải
gọi lại cổng với cùng key cho ra kết quả. Còn `confirmOrder` hỏng sau khi đã thu thì hoặc làm lại bước 3, hoặc bù cả hai: hoàn
tiền rồi mới nhả hàng.

`reserve` ở đây nhận thêm mã đơn, khác repo, để kho nhận ra lời gọi lặp. Đoạn trên chỉ cho thấy thứ tự. Saga thật phải **ghi lại đang ở bước nào**, để ứng dụng tắt giữa chừng rồi bật lại còn đi tiếp
hoặc bù.

Có hai cách điều khiển. **Orchestration**: một nơi ra lệnh từng bước, như đoạn trên. **Choreography**: không ai ra lệnh, mỗi
service nghe tin của service trước rồi làm phần mình.

Saga không có **sự cô lập** giữa các bên đang chạy như transaction của database: trong lúc chuỗi chưa xong, người khác đã nhìn
thấy hàng bị giữ. Và bước bù phải tự viết, không có rollback tự động.

### Được gì, mất gì

Theo Lewis và Fowler:

| Được | Ví dụ |
|------|-------|
| Triển khai và mở rộng riêng từng phần | Đêm sale chỉ chạy thêm bản của bán hàng |
| Ranh giới cứng | Bán hàng không còn cách nào `import` class của kho |
| Đội và công nghệ riêng | Đội kho đổi database mà không hỏi ai |

| Mất | Ví dụ |
|-----|-------|
| Gọi qua mạng chậm hơn và có thể hỏng | Kho không trả lời thì thêm dòng làm sao? |
| Dời việc qua ranh giới rất khó | Chuyển "giá bán" từ kho sang bán hàng là sửa hai service và dời dữ liệu |
| Dữ liệu chỉ khớp sau một lúc | Phải viết bước bù, trạng thái chờ |
| Vận hành nặng | Triển khai tự động, giám sát, lần lỗi qua nhiều service |

### Khi nào cần

Fowler khuyên rất dè dặt. Trong [Microservice Premium](https://martinfowler.com/bliki/MicroservicePremium.html): đừng nghĩ tới
microservices trừ khi hệ thống đã quá phức tạp để quản như một monolith, và phần lớn hệ thống nên là một monolith. Trong
[Monolith First](https://martinfowler.com/bliki/MonolithFirst.html): kể cả khi chắc ứng dụng sẽ lớn, hãy bắt đầu bằng
monolith, vì ranh giới đúng khó thấy lúc đầu và sửa ranh giới giữa các service đắt hơn nhiều.

### So với những gì đã học

Microservices trả lời "chạy mấy ứng dụng". Bên trong mỗi service vẫn phải chọn cách xếp code: N-Layer, Clean, Hexagonal, Onion hay Vertical Slice. Bounded
Context là gợi ý tốt cho đường cắt, nhưng một context **không bắt buộc** là một service.

## 6. Event-Driven

### Vấn đề

Đơn xác nhận xong phải gửi email, cộng điểm, báo kho đóng gói. Service xác nhận đơn gọi lần lượt thì mỗi việc mới lại phải sửa
nó. **Event-Driven** (hướng sự kiện) đảo lại: nó báo "đơn đã xác nhận", ai quan tâm thì tự nghe.

Fowler, trong [bài năm 2017](https://martinfowler.com/articles/201701-event-driven.html), chỉ ra rằng người ta dùng chữ này cho
**bốn thứ khác nhau**:

| Kiểu | Sự kiện mang gì | Cái giá ông nêu |
|------|-----------------|-----------------|
| *Event Notification* | Chỉ báo "có chuyện", thường kèm mã | Luồng việc không hiện ra trong code |
| *Event-Carried State Transfer* | Đủ dữ liệu để bên nghe khỏi hỏi lại | Dữ liệu bị chép ở nhiều nơi |
| *Event Sourcing* | Sự kiện là dữ liệu gốc (mục 8) | Khó *phát lại*, tức chạy lại chuỗi sự kiện để dựng lại dữ liệu, khi trong đó có lời gọi ra ngoài |
| *CQRS* | Ông xếp chung dù không nhất thiết dùng sự kiện (mục 7) | Thêm độ phức tạp của hai model, một để ghi, một để đọc |

### Hình

```mermaid
flowchart LR
    accTitle: Event-Driven, bên phát không biết ai nghe
    O["Bán hàng"] -->|"đơn đã xác nhận"| B["Nơi nhận tin"]
    B --> E["Email"]
    B --> P["Điểm thưởng"]
```

"Nơi nhận tin" có thể chỉ là cơ chế event trong bộ nhớ của Spring, hoặc một **message broker**, tức một máy chủ riêng nhận và
giao tin giữa các ứng dụng.

### Với cửa hàng này

Repo đã có kiểu nhẹ, trong một ứng dụng ([chương 36](36-su-kien-va-dung-tre.md)). Bản tin của nó:

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/api/OrderConfirmedNotice.java -->
```java
public record OrderConfirmedNotice(String orderNumber, String customerEmail, long total)
        implements OrderNotice {}
```

Bản tin này mang theo email và tổng tiền, nên bên gửi email không phải hỏi lại. Theo bảng trên, đó là một chút *Event-Carried State
Transfer*.

### Outbox

Báo tin có một lỗ hổng, và repo đang có nó dù bên nghe ở cùng ứng dụng: tin chỉ nằm trong bộ nhớ, ứng dụng tắt sau khi đơn
commit mà listener chưa chạy là tin mất.
[**Transactional Outbox**](https://microservices.io/patterns/data/transactional-outbox.html) ghi tin vào một bảng **trong cùng
transaction** với đơn, rồi một tác vụ khác đọc bảng đó và gửi. Đơn đã lưu thì tin chắc chắn đã lưu. Tin có thể được gửi hai
lần, nên bên nhận phải chịu được tin lặp. Chương 36 có [sơ đồ của Outbox](36-su-kien-va-dung-tre.md#tin-không-đến).

### Được gì, mất gì

Ý "bên phát không dính bên nghe" và "khó thấy cả luồng" là của Fowler; các ý còn lại đã gặp ở chương 36.

| Được | Ví dụ |
|------|-------|
| Bên phát không dính bên nghe | Thêm "báo đóng gói" mà không sửa xác nhận đơn |
| Việc phụ không làm hỏng việc chính | Máy chủ email sập, đơn vẫn xác nhận, **nếu** bên nghe chạy sau commit |

| Mất | Ví dụ |
|-----|-------|
| Khó thấy cả luồng | Đọc service xác nhận không biết có email hay không |
| Dữ liệu đúng trễ | Vừa xác nhận, mở trang điểm chưa thấy điểm mới |
| Tin có thể lặp, lạc, sai thứ tự | [Chương 36, mục 5](36-su-kien-va-dung-tre.md#5-ba-điều-có-thể-sai-với-một-tin-nhắn) |

Fowler còn nhắc một bẫy: dùng sự kiện để ra lệnh trá hình. "Đã xác nhận" mà bạn **bắt buộc** phải có ai đó làm ngay thì nó là
một lời gọi, nên viết thành lời gọi.

### Khi nào cần

- Nhiều việc phụ, hay thêm mới, và chậm vài giây không ai thiệt.
- **Thừa khi** chỉ có một bên nghe và bạn cần biết kết quả ngay. Gọi thẳng.

### So với những gì đã học

Hợp với Hexagonal sẵn: bên nghe là một adapter phía vào, như `adapter-in-event` của repo. Domain Event của DDD là nguồn tin tự
nhiên. Dùng Event-Driven không cần Microservices, và ngược lại.

## 7. CQRS

### Vấn đề

Ghi và đọc muốn hai hình dạng khác nhau. Ghi cần aggregate để giữ luật. Đọc cần bảng phẳng cho màn hình. Một model phục vụ cả
hai thì làm việc nào cũng gượng. **CQRS** (*Command Query Responsibility Segregation*, tách trách nhiệm lệnh và truy vấn) dùng
**một model để ghi và một model khác để đọc**. Fowler, [năm 2011](https://martinfowler.com/bliki/CQRS.html), cho biết ông nghe
mẫu này lần đầu từ Greg Young.

### Hình

```mermaid
flowchart LR
    accTitle: CQRS, đường ghi và đường đọc dùng hai model
    U["Người dùng"] -->|"lệnh"| W["Model ghi<br/>aggregate"]
    U -->|"hỏi"| R["Model đọc<br/>bảng phẳng"]
    W --> DB[("Database")]
    R --> DB
```

Hai model có thể dùng chung database như hình, hoặc mỗi bên một kho riêng và bên ghi báo cho bên đọc cập nhật.

### Với cửa hàng này

Repo đọc danh sách đơn và báo cáo bằng đường riêng, không dựng aggregate. Dữ liệu trả về theo đường đó là **Read Model** đã
học ở [chương 37](37-ranh-gioi-ben-ngoai.md#2-read-model). Nhiều người gọi mức này là CQRS nhẹ. Định nghĩa của Fowler nói về hai
model tách bạch, mức đó repo chưa tới: xem một đơn vẫn đi qua `Order`. Nếu tách hẳn:

<!-- minh hoạ -->
```java
// Đường ghi: model có luật
public interface ConfirmOrderUseCase {
    ConfirmOrderResult confirm(ConfirmOrderCommand command);
}

// Đường đọc: trả thẳng hình dạng màn hình cần, không đụng tới Order
public interface OrderScreens {
    OrderDetailScreen orderDetail(String orderNumber);
    PageResult<OrderSummaryRow> orderList(int page);
}
```

### Được gì, mất gì

Theo bài của Fowler; ví dụ là của sách.

| Được | Ví dụ |
|------|-------|
| Mỗi đường tối ưu riêng | Thêm cột cho màn hình mà không đụng `Order` |
| Mở rộng riêng | Đọc nhiều gấp trăm lần ghi thì chỉ nhân bản phía đọc |

| Mất | Ví dụ |
|-----|-------|
| Hai model phải giữ khớp | Thêm "địa chỉ giao" là sửa cả hai |
| Tách kho thì dữ liệu đọc trễ | Vừa thêm dòng, mở lại chưa thấy |
| Phức tạp và rủi ro | Fowler viết rằng với phần lớn hệ thống, CQRS thêm độ phức tạp đầy rủi ro |

### Khi nào cần

- Đọc và ghi khác hẳn nhau về hình dạng hoặc tải, ở **một phần** cụ thể của hệ thống. Fowler khuyên chỉ dùng cho một Bounded
  Context, không cho cả hệ thống.
- **Thừa khi** màn hình sửa và màn hình xem cùng một hình dạng (CRUD).

### So với những gì đã học

Ghép được với cả ba kiến trúc: đường đọc là một cổng riêng, như `SalesReportQuery`. DDD lo đường ghi; đường đọc không cần
aggregate.

## 8. Event Sourcing

### Vấn đề

Database lưu **trạng thái hiện tại**: đơn có một dòng, đã xác nhận. Khách đã từng bỏ quần jean ra khỏi giỏ hay chưa thì không ai
biết. **Event Sourcing** lưu **mọi thay đổi** thành một chuỗi sự kiện, và trạng thái hiện tại được tính ra từ chuỗi đó. Bài của
Fowler [năm 2005](https://martinfowler.com/eaaDev/EventSourcing.html) là bản nháp, chính ông ghi rằng chưa có thời gian sửa tiếp.

### Hình

```mermaid
flowchart LR
    accTitle: Event Sourcing, trạng thái được tính từ chuỗi sự kiện
    A["Tạo đơn"] --> B["Thêm 2 áo"] --> C["Thêm quần"] --> D["Bỏ quần"] --> E["Xác nhận"]
```

Kho dữ liệu chỉ **ghi thêm**, không sửa. Chuỗi dài quá thì thỉnh thoảng lưu lại một **snapshot**, tức ảnh chụp trạng thái tại
một điểm, để khỏi tính từ đầu.

### Với cửa hàng này

<!-- minh hoạ -->
```java
sealed interface OrderChange {
    record Created() implements OrderChange {}
    record LineAdded(Sku sku, Quantity newQuantity) implements OrderChange {}
    record LineRemoved(Sku sku) implements OrderChange {}
    record Confirmed() implements OrderChange {}
}

class Order {

    private final Map<Sku, Quantity> lines = new HashMap<>();
    private OrderStatus status = OrderStatus.DRAFT;

    // Quyết định: kiểm luật, rồi trả về chuyện sẽ ghi. Chưa đổi gì cả.
    OrderChange.LineRemoved removeLine(Sku sku) {
        if (status != OrderStatus.DRAFT) {
            throw new IllegalStateException("Đơn không còn sửa được.");
        }
        return new OrderChange.LineRemoved(sku);
    }

    static Order from(List<OrderChange> history) {
        Order order = new Order();
        history.forEach(order::apply);          // tính lại từ từng chuyện đã xảy ra
        return order;
    }

    private void apply(OrderChange change) {
        switch (change) {
            case OrderChange.Created created -> status = OrderStatus.DRAFT;
            case OrderChange.LineAdded added -> lines.put(added.sku(), added.newQuantity());
            case OrderChange.LineRemoved removed -> lines.remove(removed.sku());
            case OrderChange.Confirmed confirmed -> status = OrderStatus.CONFIRMED;
        }
    }
}
```

Để ý hai việc tách nhau. `removeLine` kiểm luật R2 và chỉ **trả về** chuyện sẽ ghi; ai gọi nó thì ghi chuyện đó vào kho.
`apply` không kiểm luật nào: chuyện đã xảy ra thì không từ chối được.

Repo **không** làm thế. Nó có Domain Event nhưng vẫn lưu trạng thái. Có sự kiện không có nghĩa là Event Sourcing.

### Được gì, mất gì

Theo bài của Fowler, trừ dòng đầu của bảng "Mất" là nhận định của người viết sách.

| Được | Ví dụ |
|------|-------|
| Lịch sử đầy đủ | Biết khách từng bỏ quần jean ra |
| Dựng lại được trạng thái ở bất kỳ lúc nào | "Đơn này trông thế nào lúc 9 giờ?" |
| Phát lại để dựng bảng đọc mới hoặc tìm lỗi | Thêm báo cáo mới, tính lại từ đầu |

| Mất | Ví dụ |
|-----|-------|
| Hỏi ngang nhiều đơn phải dựng bảng riêng | "Các đơn chưa giao" không đọc thẳng từ chuỗi được |
| Phát lại phải chặn việc gọi ra ngoài | Phát lại "đã xác nhận" mà thu tiền lần nữa là hỏng |
| Sự kiện cũ sống mãi | Đổi cấu trúc `LineAdded` thì code vẫn phải đọc được bản năm ngoái |

### Khi nào cần

- Lịch sử là một phần của nghiệp vụ: phải giải trình từng thay đổi, như sổ kế toán.
- **Thừa khi** chỉ cần biết ai sửa lúc nào. Một bảng nhật ký bên cạnh là đủ.

Fowler có một lưu ý: vài kỹ thuật dựng trên Event Sourcing, như sửa một sự kiện cũ rồi tính lại mọi thứ sau nó, rất khó gắn
vào một hệ thống không làm Event Sourcing từ đầu. Nếu thấy nhiều khả năng sẽ cần chính những thứ đó thì nên làm sớm. Đó là chỗ
phải cân: làm sớm thì trả giá ngay, mà có thể không bao giờ dùng tới.

### So với những gì đã học

Đây là cách **lưu** aggregate, nên nằm sau cổng repository: lõi vẫn hỏi "đưa tôi đơn này". Thường đi cùng CQRS, vì cần bảng đọc
riêng. Áp cho vài aggregate cần lịch sử, không phải cả hệ thống.

## 9. Đặt cạnh nhau

| Kiến trúc | Trả lời câu hỏi | Repo này |
|-----------|-----------------|----------|
| Modular Monolith | Một ứng dụng, chia ranh giới bên trong thế nào | Một phần: package theo vùng, có luật canh |
| Vertical Slice | Chia code theo chức năng thay vì theo lớp | Không |
| Microkernel | Cắm thêm tính năng không sửa lõi | Không; `PaymentPort` mang cùng ý ở quy mô nhỏ |
| Microservices | Chạy mấy ứng dụng | Không, một ứng dụng |
| Event-Driven | Các phần báo tin thay vì gọi | Một phần: event trong bộ nhớ |
| CQRS | Đọc và ghi có chung model không | Một phần: đường đọc riêng cho danh sách, báo cáo |
| Event Sourcing | Lưu trạng thái hay lưu chuyện đã xảy ra | Không, lưu trạng thái |

Một câu để nhớ, là nhận định của người viết: **mỗi cái trong bảng là lời giải cho một chuyện hỏng cụ thể.** Chưa gặp chuyện hỏng
đó thì cái giá của nó là giá không đổi lại được gì.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Hỏi "Hexagonal hay Microservices" | Chọn một mà bỏ câu hỏi còn lại | Trả lời riêng từng loại câu hỏi |
| Tách service khi ranh giới chưa rõ | Một thay đổi phải sửa nhiều service | Monolith chia module trước |
| Nghĩ CQRS phải có hai database | Ngại dùng cả mức nhẹ, hoặc làm quá tay | Bắt đầu từ đường đọc riêng |
| Có Domain Event thì gọi là Event Sourcing | Hiểu nhầm nhau khi bàn thiết kế | Hỏi: dữ liệu gốc là trạng thái hay chuỗi sự kiện? |
| Dùng sự kiện cho việc phải xong ngay | Không biết nó đã xong hay chưa | Gọi thẳng |

## Bài tập

1. **Phân loại.** "Chúng tôi chuyển từ Hexagonal sang Event-Driven." Câu này sai ở đâu? Viết lại cho đúng.
2. **Chọn cho cửa hàng.** Cửa hàng được 20 chuỗi khác thuê dùng, mỗi chuỗi muốn cách tính phí giao hàng riêng, do đội của họ tự
   viết. Kiến trúc nào trong chương giải quyết? Cái giá nào bạn phải trả ngay, dù tìm plug-in bằng cách nào?
3. **Saga.** Thêm bước "đặt xe giao hàng" sau khi thu tiền và **trước** khi đơn được xác nhận. Đặt xe hỏng thì những bước bù nào
   phải chạy, theo thứ tự nào, và đơn nên ở trạng thái gì?
4. **Có cần không.** Chủ cửa hàng muốn biết "ai đã đổi giá áo thun, lúc nào". Có cần Event Sourcing không?

## Tự kiểm tra

1. Ba loại câu hỏi kiến trúc trong mục 1 là gì?
2. Vertical Slice chia code theo cái gì?
3. Vì sao Fowler khuyên bắt đầu bằng monolith?
4. Saga khác transaction ở đâu khi một bước hỏng?
5. Domain Event khác Event Sourcing ở đâu?

Đáp án: [phụ lục đáp án, chương 38](phu-luc-dap-an.md#chương-38).

## Đọc thêm

- Kamil Grzybek, [Modular Monolith: A Primer](https://www.kamilgrzybek.com/blog/posts/modular-monolith-primer), 2019.
- Jimmy Bogard, [Vertical Slice Architecture](https://www.jimmybogard.com/vertical-slice-architecture/), 2018.
- James Lewis, Martin Fowler, [Microservices](https://martinfowler.com/articles/microservices.html), 2014.
- Martin Fowler: [Microservice Premium](https://martinfowler.com/bliki/MicroservicePremium.html),
  [Monolith First](https://martinfowler.com/bliki/MonolithFirst.html), [CQRS](https://martinfowler.com/bliki/CQRS.html),
  [Event Sourcing](https://martinfowler.com/eaaDev/EventSourcing.html),
  [What do you mean by "Event-Driven"?](https://martinfowler.com/articles/201701-event-driven.html)
- Chris Richardson: [Saga](https://microservices.io/patterns/data/saga.html),
  [Transactional outbox](https://microservices.io/patterns/data/transactional-outbox.html).
- [Chương 39](39-chon-kien-truc.md): chọn kiến trúc nào.
