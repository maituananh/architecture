# Chương 14: Context Map, các vùng sống cạnh nhau

## Mục tiêu

Đọc xong chương này, bạn:
- chỉ được bên nào là đầu nguồn, bên nào là cuối nguồn, và không nhầm nó với "ai gọi ai";
- kể được chín kiểu quan hệ giữa hai vùng, mỗi kiểu một câu chuyện, và biết chọn kiểu nào;
- nói được khi nào nên dùng chung một class, khi nào nên chép hai bản;
- chọn được giữa gọi thẳng và báo tin;
- vẽ được bản đồ của một hệ thống, từng mũi tên một.

Chương 13 cắt cửa hàng thành các vùng. Cắt xong thì chúng vẫn phải làm việc với nhau. Chương này nói về những đường nối.

| Câu hỏi | Mục |
|---------|-----|
| Bản đồ này vẽ cái gì? Mũi tên nghĩa là gì? | 1 |
| Hai vùng có thể sống với nhau theo những kiểu nào? | 2 |
| Cái cửa `InventoryApi` thuộc kiểu nào? | 3 |
| `Sku`, `Money` dùng chung hay chép hai bản? | 4 |
| Hệ thống ngoài nói tiếng khác: theo họ, hay dịch? | 5 |
| Gọi thẳng, hay báo tin? | 6 |
| Bản đồ của cửa hàng trông thế nào? | 7 |

## 1. Context Map
<!-- khái niệm: Context Map -->

### Chuyện hỏng

Cửa hàng lớn lên. Giờ có hai đội viết phần mềm: đội bán hàng và đội kho. Mỗi đội một vùng, như chương 13.

Chiều thứ Sáu, có người nhờ đội kho: "Từ nay giá mình đưa ra ngoài phải gồm 8% thuế nhé". Đội kho sửa đúng một chỗ, là chỗ
đưa giá ra khỏi vùng kho:

<!-- minh hoạ -->
```java
        return new SellableProduct(
                product.sku(),
                product.name(),
                new Money(product.price().amount() * 108 / 100));   // giá đã gồm thuế
```

Họ chạy test của đội mình. Xanh hết. Năm giờ chiều, họ đưa lên máy chủ rồi về.

Sáng thứ Bảy, An mua 2 áo giá 200.000đ. Đơn ghi 432.000đ. Phần in hoá đơn không biết giá đã gồm thuế, nên cộng thuế thêm lần
nữa: 466.560đ.

Tác giả làm đúng thay đổi đó trên một bản sao của `clean/with-ddd`, rồi đếm test:

| Test của ai | Số test | Fail |
|-------------|---------|------|
| Kho: `ProductTest`, `StockItemTest`, hai nhóm API "Sản phẩm" và "Tồn kho" | 23 | **0** |
| Bán hàng: test use case, hai nhóm API "Đơn nháp" và "Xác nhận đơn" | 38 | **8** |

Compiler cũng không kêu. Tên method vẫn vậy, kiểu vẫn vậy. Chỉ có *nghĩa* của con số là đổi.

Trong repo, một người chạy cả hai bên nên thấy ngay 8 cái đỏ. Hai đội ở hai kho code thì không. Đội kho có ẩu không? Không. Họ
chỉ không biết rằng *có người đang dựa vào con số đó*. Và không có tờ giấy nào nói cho họ biết.

### Vì sao nó ra đời

Mỗi đội thuộc lòng vùng của mình. Còn đường nối giữa hai vùng thì không của ai, nên không ai nhìn.

Evans khuyên vẽ những đường nối đó ra. Ông dặn thêm một điều hay bị bỏ qua: **vẽ cái đang có, chuyện sửa để sau**. Quan hệ đang
xấu thì vẽ nó xấu. Một bản đồ đẹp mà sai thì tệ hơn không có bản đồ.

### Nó là gì

**Context map là bản đồ các vùng. Trên mỗi đường nối có ghi hai điều: bên nào đổi thì bên kia phải chạy theo, và hai bên đã thoả
thuận sống với nhau kiểu gì.**

Điều thứ hai là chuyện của mục 2. Điều thứ nhất có tên riêng, mượn từ dòng sông.

Hai thành phố nằm bên một con sông. Thành phố phía trên xả nước bẩn thì thành phố phía dưới chịu. Thành phố phía dưới xả thì
thành phố phía trên không sao cả.

- **Đầu nguồn** (upstream): bên mà khi nó đổi, bên kia bị ảnh hưởng.
- **Cuối nguồn** (downstream): bên phải chạy theo.

```mermaid
flowchart LR
    accTitle: Kho ở đầu nguồn. Mũi tên đi theo chiều ảnh hưởng, không theo chiều gọi hàm
    K["<b>Kho</b><br/>đầu nguồn"] -->|"đổi ở đây..."| B["<b>Bán hàng</b><br/>...thì sửa ở đây"]
    classDef ban fill:#cfe3fb,stroke:#4a78b0
    classDef kho fill:#d9efdc,stroke:#2f7d4f
    class B ban
    class K kho
```

Trong sách này, mũi tên trên bản đồ luôn đi **từ đầu nguồn xuống cuối nguồn**.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Sơ đồ ai gọi ai | Nó vẽ lời gọi hàm. Bản đồ này vẽ *ảnh hưởng*. Hai chiều đó có thể ngược nhau, xem phần "Trước và sau" |
| Sơ đồ máy chủ | Nó vẽ chương trình nào chạy ở đâu. Hai vùng chung một chương trình vẫn có đường nối trên bản đồ |
| Sơ đồ tổ chức công ty | Nó vẽ ai là sếp của ai. Đầu nguồn không phải là sếp, chỉ là bên đổi trước |
| Trang mô tả một vùng (chương 13) | Trang đó nhìn *vào trong* một vùng. Bản đồ nhìn *khoảng giữa* các vùng |

### Trước và sau

Đây là hai dòng code của bán hàng, lúc xác nhận đơn, ở `hexagonal/with-ddd`. Dòng đầu nhờ kho giữ hàng. Dòng sau báo tin "đơn đã
xác nhận" cho ai muốn nghe; phần điểm thưởng và phần gửi email đang nghe.

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/ConfirmOrderService.java -->
```java
        inventory.reserve(goods);
        // ...
                OrderNotices.publishEventsOf(order, notices);
```

**Trước**, khi chỉ nhìn code: hai dòng giống nhau. Cả hai lần, bán hàng là bên mở lời. Vẽ sơ đồ "ai gọi ai" thì được hai mũi tên
cùng đi ra từ bán hàng:

```mermaid
flowchart LR
    accTitle: Vẽ theo lời gọi. Hai mũi tên cùng đi ra từ Bán hàng, trông như nhau
    B["Bán hàng"] -->|"nhờ giữ hàng"| K["Kho"]
    B -->|"báo tin"| D["Điểm thưởng"]
    classDef ban fill:#cfe3fb,stroke:#4a78b0
    classDef kho fill:#d9efdc,stroke:#2f7d4f
    classDef diem fill:#fbd2a5,stroke:#c07a2c
    class B ban
    class K kho
    class D diem
```

**Sau**, khi hỏi "ai đổi thì ai phải sửa": một mũi tên quay ngược lại.

```mermaid
flowchart LR
    accTitle: Vẽ theo ảnh hưởng. Bán hàng là cuối nguồn của Kho, và là đầu nguồn của Điểm thưởng
    K["Kho"] --> B["Bán hàng"] --> D["Điểm thưởng"]
    classDef ban fill:#cfe3fb,stroke:#4a78b0
    classDef kho fill:#d9efdc,stroke:#2f7d4f
    classDef diem fill:#fbd2a5,stroke:#c07a2c
    class B ban
    class K kho
    class D diem
```

Bán hàng dùng từ do kho đặt ra (`reserve`, `StockRequest`). Điểm thưởng dùng từ do bán hàng đặt ra (`OrderConfirmedNotice`, là
tờ tin "đơn đã xác nhận"). Đó là mẹo để nhìn ra đầu nguồn: **bên nào đặt ra từ ngữ ở chỗ nối, bên đó là đầu nguồn.**

### Thử phá

Nói "bên kia phải sửa" thì phải thử. Mỗi lần, tác giả đổi một cái tên ở một bên rồi đếm xem bên kia có gãy không.

**Thử 1. Kho đổi tên `reserve` thành `hold`** trong `InventoryApi`, và sửa hết bên trong kho cho khớp. Bán hàng không ai đụng tới:

```bash
./gradlew :clean:with-ddd:use-cases:compileJava
```

```text
ordering/application/interactor/ConfirmOrderInteractor.java:79: error: cannot find symbol
  symbol:   method reserve(List<StockRequest>)
BUILD FAILED
```

**Thử 2. Bán hàng đổi `total` thành `paidAmount`** trong tờ tin `OrderConfirmedNotice`:

```bash
./gradlew :hexagonal:with-ddd:application:compileJava
```

```text
loyalty/application/service/UpdateLoyaltyPointsService.java:33: error: cannot find symbol
  symbol:   method total()
notification/application/service/SendOrderConfirmationService.java:22: error: cannot find symbol
  symbol:   method total()
BUILD FAILED
```

(Đường dẫn đã cắt bớt cho vừa trang.)

| | Ai mở lời | Ai đổi | Ai gãy |
|---|-----------|--------|--------|
| Thử 1 | Bán hàng gọi kho | Kho | Bán hàng |
| Thử 2 | Bán hàng báo tin | Bán hàng | Điểm thưởng, email |

Cùng là bên mở lời, lần đầu bán hàng là cuối nguồn, lần sau là đầu nguồn.

Hai lần này còn may: đổi *tên* thì compiler kêu. Đổi *nghĩa* như chuyện thuế thì không ai kêu, nên mới cần tờ bản đồ.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Biết phải báo ai trước khi đổi | Kho nhìn mũi tên đi ra từ mình: phải báo đội bán hàng |
| Biết mình đang phụ thuộc ai | Bán hàng nhìn mũi tên đi vào: kho và cổng thanh toán đổi thì mình phải chạy theo |
| Người mới hiểu cả hệ thống trong một hình | Bản đồ của repo chưa tới mười lăm dòng, trong [package-info](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/package-info.java) |

| Mất | Bằng chứng |
|-----|------------|
| Bản đồ cũ đi mà không ai hay | Luật ArchUnit canh được "không import", không canh được chữ ghi trên mũi tên |
| Nó không chặn được gì | Có bản đồ, đội kho *biết* phải báo ai. Không báo thì đơn của An vẫn sai |
| Tốn công hỏi | Vẽ cho thật thì phải đi hỏi từng đội, không ngồi đoán được |

### Khi nào dùng, khi nào thừa

**Dùng khi** có từ hai vùng, và phía bên kia do người khác quyết định: đội khác, công ty khác.

**Thừa khi** cả ứng dụng là một vùng, một đội. Repo này do một người viết, nên bản đồ của nó chủ yếu để học. Chỗ duy nhất có
"người khác" thật là cổng thanh toán.

## 2. Chín kiểu quan hệ

Mũi tên mới cho biết ai chạy theo ai. Còn một câu nữa: hai bên *đối xử* với nhau thế nào? Evans gọi tên chín kiểu. Tên tiếng Anh
đã thành từ chung trong nghề, nên sách giữ nguyên và kèm cách gọi dễ nhớ.

Chín kiểu chia làm ba nhóm:

```mermaid
flowchart LR
    accTitle: Chín kiểu quan hệ, chia theo cách hai đội sống với nhau
    A["<b>Cùng nhau</b><br/>Partnership<br/>Shared Kernel"]
    B["<b>Trên và dưới</b><br/>Customer/Supplier<br/>Conformist<br/>Anticorruption Layer<br/>Open Host Service<br/>Published Language"]
    C["<b>Không hợp tác</b><br/>Separate Ways<br/>Big Ball of Mud"]
    A ~~~ B ~~~ C
    classDef a fill:#d9efdc,stroke:#2f7d4f
    classDef b fill:#cfe3fb,stroke:#4a78b0
    classDef c fill:#e8eaed,stroke:#5b6673
    class A a
    class B b
    class C c
```

Trong các hình dưới, mũi tên một đầu đi từ đầu nguồn xuống cuối nguồn. Mũi tên hai đầu là hai bên ảnh hưởng lẫn nhau.

### 2.1 Partnership: thắng thua cùng nhau

**Chuyện.** Đêm 11/11 cửa hàng chạy khuyến mãi. Đội bán hàng phải tính được giảm giá, đội quảng cáo phải gửi được thư mời, cùng
lúc 0 giờ. Bên này trễ thì bên kia làm xong cũng vô ích. Hai đội dùng chung một kế hoạch, thử chung, ra mắt chung.

```mermaid
flowchart LR
    accTitle: Partnership. Hai đội cùng thành hoặc cùng bại
    A["Bán hàng"] <-->|"cùng kế hoạch"| B["Quảng cáo"]
    classDef o fill:#d9efdc,stroke:#2f7d4f
    class A,B o
```

- **Được:** làm được việc mà một đội không làm nổi. Không ai bị bất ngờ.
- **Mất:** lịch của hai đội buộc vào nhau, và phải họp nhiều.

**Dùng khi** hai đội thật sự cùng thành cùng bại. Hết việc chung thì nên đổi sang kiểu khác.

**Trong repo:** không có.

### 2.2 Shared Kernel: chung một mẩu nhỏ

**Chuyện.** Bán hàng và kho đều cần "mã hàng", nghĩa y hệt nhau. Viết hai lần thì có ngày lệch. Hai đội đồng ý giữ chung vài
class, ai muốn đổi phải hỏi bên kia.

```mermaid
flowchart LR
    accTitle: Shared Kernel. Hai vùng cùng dùng một mẩu, đổi phải hỏi nhau
    A["Bán hàng"] --- S["<b>Mẩu chung</b><br/>mã hàng, số tiền"] --- B["Kho"]
    classDef o fill:#d9efdc,stroke:#2f7d4f
    classDef s fill:#fff7c2,stroke:#b7a53a,stroke-width:3px
    class A,B o
    class S s
```

- **Được:** một nghĩa, viết một lần, không lệch.
- **Mất:** muốn đổi thì phải hỏi bên kia. Mẩu chung còn có thói quen phình ra.

**Dùng khi** mẩu đó thật nhỏ, ít đổi, và hai đội nói chuyện được với nhau.

**Trong repo:** có, package `sharedkernel`. Mục 4 nói kỹ.

### 2.3 Customer/Supplier: bên dưới đặt hàng, bên trên xếp lịch

**Chuyện.** Người bán cần giữ hàng cho cả đơn một lượt: đủ hết mới giữ, thiếu một món thì thôi. Đội bán hàng xin đội kho. Đội kho
ghi vào kế hoạch, hẹn tuần sau có. Kho vẫn là đầu nguồn, nhưng kho *nghe*.

```mermaid
flowchart LR
    accTitle: Customer/Supplier. Kho ở trên, nhưng bán hàng có tiếng nói
    K["Kho<br/>(bên cung cấp)"] -->|"làm theo lịch hẹn"| B["Bán hàng<br/>(khách)"]
    B -.->|"nêu nhu cầu"| K
    classDef o fill:#cfe3fb,stroke:#4a78b0
    class A,B,K o
```

- **Được:** bên dưới không phải tự xoay xở. Cửa được làm ra đúng thứ mình cần.
- **Mất:** bên trên phải chừa thời gian cho việc của người khác. Bên dưới phải chờ.

**Dùng khi** hai đội cùng một công ty, và có người đủ quyền để bên trên thật sự nghe.

**Trong repo:** có, giữa `ordering` và `inventory`. Mục 3 đọc code.

### 2.4 Conformist: theo luôn

**Chuyện.** Cửa hàng đăng bán trên một sàn thương mại điện tử rất lớn. Sàn có cách gọi riêng cho mọi thứ. Gửi thư xin đổi
thì không ai trả lời. Phần đăng bán của cửa hàng bèn dùng luôn từ của sàn, khỏi dịch.

```mermaid
flowchart LR
    accTitle: Conformist. Bên dưới dùng luôn từ của bên trên
    S["Sàn bán hàng"] -->|"từ của sàn"| B["Phần đăng bán,<br/>dùng y từ của sàn"]
    classDef n fill:#e8eaed,stroke:#5b6673
    class S,B n
```

- **Được:** ít code nhất. Nói chuyện với bên kia không lệch chữ nào.
- **Mất:** model của phần đó do người khác vẽ. Họ đổi thì mình đổi, ngay.

**Dùng khi** model của họ đủ tốt, và phần đó không phải cốt lõi của mình.

**Trong repo:** không có đúng nghĩa. Gần nhất là phần gửi email: nó đọc thẳng `OrderConfirmedNotice`, không đổi sang kiểu nào của
riêng mình.

### 2.5 Anticorruption Layer: đứng giữa mà dịch

**Chuyện.** Bạn đã gặp ở chương 8. LegacyPay trả lời `"51"`. Cửa hàng không sửa được họ, mà cũng không muốn số 51 nằm trong phần
cốt lõi. Nên đặt một lớp dịch ở giữa. Tên tiếng Anh nghĩa là *lớp chống nhiễm*: từ lạ không lây vào trong. Từ đây gọi tắt là
**ACL**.

```mermaid
flowchart LR
    accTitle: Anticorruption Layer. Từ lạ dừng ở lớp dịch
    L["LegacyPay"] -->|"#quot;51#quot;"| D["<b>Lớp dịch</b>"] -->|"bị từ chối"| B["Bán hàng"]
    classDef n fill:#e8eaed,stroke:#5b6673
    classDef d fill:#ffffff,stroke:#5b6673,stroke-width:3px
    classDef o fill:#cfe3fb,stroke:#4a78b0
    class L n
    class D d
    class B o
```

- **Được:** model của mình giữ được từ của mình.
- **Mất:** thêm một lớp phải viết, phải test, và phải sửa mỗi lần họ đổi.

**Dùng khi** model của họ không hợp với mình, mà phần của mình lại quan trọng.

**Trong repo:** có, `LegacyPaymentTranslator` ở `hexagonal/with-ddd`. Mục 5 so nó với kiểu 2.4.

### 2.6 Open Host Service: một cửa cho mọi khách

**Chuyện.** Kho có thêm khách. Ngoài bán hàng, giờ trang quản trị và máy quét của thủ kho cũng muốn hỏi tồn. Làm riêng mỗi
khách một cửa thì đội kho hết việc khác. Kho mở *một* cửa chung, ai cũng vào cửa đó.

```mermaid
flowchart LR
    accTitle: Open Host Service. Một cửa, nhiều khách
    K["Kho"] --> C["<b>Cửa chung</b>"]
    C --> B["Bán hàng"]
    C --> Q["Trang quản trị"]
    C --> M["Máy quét"]
    classDef o fill:#cfe3fb,stroke:#4a78b0
    classDef d fill:#ffffff,stroke:#5b6673,stroke-width:3px
    class K,B,Q,M o
    class C d
```

- **Được:** thêm một khách gần như không tốn công.
- **Mất:** cửa càng đông khách càng khó đổi. Khách đòi thứ riêng thì thường phải từ chối.

**Dùng khi** nhiều bên cần cùng một thứ ở bạn.

**Trong repo:** có, `InventoryApi`. Nói thật thì cửa này mới có một khách, nên tên gọi hơi sang.

### 2.7 Published Language: bộ từ ai cũng đọc được

**Chuyện.** Bạn gửi một lời mời họp. Người nhận dùng phần mềm lịch khác hẳn, mà vẫn mở được. Vì cả hai phần mềm cùng đọc
iCalendar, một định dạng đã công bố, có tài liệu cho mọi người.

```mermaid
flowchart LR
    accTitle: Published Language. Hai bên không quen nhau, chỉ cần cùng đọc một bộ từ
    A["Bên gửi"] --> P["<b>Bộ từ công bố</b><br/>có tài liệu"] --> B["Bên nhận"]
    classDef o fill:#cfe3fb,stroke:#4a78b0
    classDef p fill:#fff7c2,stroke:#b7a53a,stroke-width:3px
    class A,B o
    class P p
```

- **Được:** ai đọc tài liệu cũng nối vào được.
- **Mất:** từ đã công bố là lời đã hứa. Muốn đổi thì phải nuôi cả bản cũ lẫn bản mới một thời gian.

**Dùng khi** có một cửa chung cho nhiều khách, hoặc có tin báo gửi cho nhiều người. Nó hay đi cặp với kiểu 2.6: cái kia là *cửa*,
cái này là *lời nói ở cửa*.

**Trong repo:** có, `SellableProduct`, `StockRequest`, `OrderConfirmedNotice`.

### 2.8 Separate Ways: đường ai nấy đi

**Chuyện.** Có người đề nghị nối phần chấm công với phần bán hàng, để tự tính tiền thưởng theo số đơn. Nối mất hai tháng. Gõ tay
mỗi cuối tháng mất mười phút. Thôi, không nối.

```mermaid
flowchart LR
    accTitle: Separate Ways. Không có đường nối
    A["Bán hàng"] ~~~ B["Chấm công"]
    classDef n fill:#e8eaed,stroke:#5b6673
    class A,B n
```

- **Được:** mỗi bên đổi thoải mái, không phải hỏi ai.
- **Mất:** có việc phải làm hai lần. Vài năm sau muốn nối lại thì khó hơn hôm nay.

**Dùng khi** nối tốn hơn cái nó đem lại. Nên hỏi câu này *trước* khi chọn các kiểu trên.

**Trong repo:** không có đúng nghĩa.

### 2.9 Big Ball of Mud: khoanh lại, đừng tin

**Chuyện.** Phần mềm kế toán viết mười năm trước. Sửa cách tính thuế thì hỏng phần in phiếu. Không ai vẽ nổi ranh giới ở bên
trong.

Đây không hẳn là một kiểu quan hệ, mà là một tấm biển: khoanh cả cụm lại, ghi "bên trong lộn xộn". Đừng cố vẽ model cho nó. Đứng
ngoài, và đặt một ACL ở giữa.

```mermaid
flowchart LR
    accTitle: Big Ball of Mud. Khoanh cả cụm lại và đứng ngoài
    M["<b>Kế toán cũ</b><br/>bên trong lộn xộn"] --> D["Lớp dịch"] --> B["Bán hàng"]
    classDef m fill:#f9c6d3,stroke:#b5476a,stroke-dasharray:6 4
    classDef d fill:#ffffff,stroke:#5b6673,stroke-width:3px
    classDef o fill:#cfe3fb,stroke:#4a78b0
    class M m
    class D d
    class B o
```

- **Được:** ai cũng biết chỗ nào phải dè chừng. Bùn không chảy sang vùng khác.
- **Mất:** bên trong vẫn lộn xộn y như cũ. Khoanh lại không phải là dọn.

**Dùng khi** phải sống cạnh một hệ thống cũ mà chưa có tiền viết lại.

**Trong repo:** không có. Class `Product` 40 trường ở đầu chương 13 là một cục nhỏ kiểu này.

### Chọn kiểu nào?

Đứng ở phía cuối nguồn, hỏi lần lượt bốn câu:

```mermaid
flowchart TD
    accTitle: Chọn kiểu quan hệ, nhìn từ phía cuối nguồn
    Q1("1. Có đáng nối?") -->|"không"| R1["Separate Ways"]
    Q1 -->|"có"| Q2("2. Phải xong cùng lúc?")
    Q2 -->|"có"| R2["Partnership"]
    Q2 -->|"không"| Q3("3. Họ có nghe mình?")
    Q3 -->|"có"| R3["Customer/Supplier"]
    Q3 -->|"không"| Q4("4. Từ của họ hợp mình?")
    Q4 -->|"hợp"| R4["Conformist"]
    Q4 -->|"không"| R5["Anticorruption Layer"]
    classDef q fill:#fff7c2,stroke:#b7a53a
    classDef r fill:#cfe3fb,stroke:#4a78b0
    class Q1,Q2,Q3,Q4 q
    class R1,R2,R3,R4,R5 r
```

Đứng ở phía đầu nguồn thì chỉ có một câu: *có nhiều khách không?* Có thì mở một cửa chung (Open Host Service), và đặt một bộ từ rõ
ràng ở cửa đó (Published Language).

Còn Shared Kernel là thứ *thêm vào*: đang sống theo kiểu nào cũng có thể giữ chung một mẩu nhỏ. Vậy nên một đường nối thường mang
nhiều tên cùng lúc. Mục sau là một ví dụ.

## 3. Một cái cửa, ba cái tên

Cửa của kho trong `clean/with-ddd`, bỏ chú thích đi, chỉ còn bốn dòng:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/inventory/api/InventoryApi.java -->
```java
public interface InventoryApi {
    // ...
    SellableProduct getSellableProduct(Sku sku);
    // ...
    void reserve(List<StockRequest> requests);
    // ...
    void release(List<StockRequest> requests);
    // ...
    void deduct(List<StockRequest> requests);
}
```

Nó mang ba cái tên ở mục 2. Không mâu thuẫn, vì ba cái tên trả lời ba câu khác nhau:

| Câu hỏi | Tên | Nhìn vào đâu trong code |
|---------|-----|-------------------------|
| Hai bên đối xử với nhau thế nào? | Customer/Supplier | `reserve` nhận cả một `List`. Kho tự nó chỉ cần giữ từng món. Bán hàng mới cần "đủ hết hoặc thôi" (R10), và cửa được làm theo |
| Vào kho bằng đường nào? | Open Host Service | Chỉ một interface. Đi đường khác thì ArchUnit chặn (chương 13) |
| Nói với nhau bằng từ gì? | Published Language | `StockRequest`, `SellableProduct`. Không có `StockItem`, `Product`, hay `Order` |

Cũng nói cho rõ: Customer/Supplier là chuyện giữa hai *đội*. Repo một người viết thì chỉ thấy được dấu vết của nó, là hình
dáng cái cửa.

**Sửa chuyện chiều thứ Sáu.** Customer/Supplier có một thói quen rất đáng học. Khách viết sẵn những test nói điều mình cần,
rồi *đưa cho bên cung cấp chạy cùng test của họ*. Trong chuyện thuế, 8 test của bán hàng đã biết là hỏng. Chúng chỉ nằm nhầm
chỗ: đội kho không chạy chúng.

Nếu 8 test đó nằm trong bộ test của đội kho, chiều thứ Sáu đã có 8 cái đỏ. Họ sẽ hỏi trước khi đưa lên. Bản đồ cho biết
*phải báo ai*, còn test này *báo thay bạn*.

- **Được:** đầu nguồn biết ngay mình vừa làm gãy ai.
- **Mất:** hai đội phải cùng nuôi một bộ test. Test viết dở thì đầu nguồn bị chặn oan.

## 4. Shared Kernel
<!-- khái niệm: Shared Kernel -->

### Chuyện hỏng

Bán hàng và kho đều cần "mã hàng". Chương 13 dặn mỗi vùng một model, nên bạn làm đúng lời dặn: mỗi vùng một class `Sku`
riêng, chép y nhau.

Ba tháng sau có người gõ `ao-thun` thay vì `AO-THUN` và không tìm ra áo. Đội kho sửa `Sku` của họ: mã nào cũng đổi thành chữ
hoa. Đội bán hàng không biết.

Tác giả dựng lại chuyện này trên một bản sao, rồi gọi hai API với mã chữ thường:

| Gọi | Hỏi vùng nào | Kết quả |
|-----|--------------|---------|
| `GET /api/products/ao-thun` | Kho | 200, thấy áo |
| `DELETE /api/orders/.../lines/ao-thun` | Bán hàng | **404** `ORDER_LINE_NOT_FOUND` |

Cùng một mã, bên này nhận, bên kia chối. 112 test vẫn xanh, vì chưa ai từng gõ chữ thường trong test.

### Vì sao nó ra đời

"Mỗi vùng một model" là để những từ *khác nghĩa* khỏi lẫn vào nhau. Nhưng có vài từ thật sự *cùng nghĩa* ở cả hai bên. Chép
hai bản thì sớm muộn cũng lệch, như trên.

Evans đặt tên cho lối đi giữa: hai đội chọn ra một mẩu nhỏ, tuyên bố nó là của chung, và giữ nó thật nhỏ.

### Nó là gì

**Shared kernel là một mẩu model nhỏ mà hai vùng cùng dùng, kèm một lời hứa: không ai tự ý đổi nó một mình.**

*Kernel* là cái nhân. Bên ngoài hai vùng khác nhau, cái nhân nhỏ ở giữa thì chung.

Giống hai nhà liền vách xài chung một bức tường. Nhà nào cũng sơn phòng mình tuỳ ý. Riêng muốn đục tường thì phải sang hỏi.

Trong repo, nó chỉ có bốn class:

| Class | Là gì | Vì sao được ở đây |
|-------|-------|-------------------|
| `Sku` | Mã hàng, không được trống | Sợi dây duy nhất nối hai vùng |
| `Quantity` | Số lượng, từ 1 trở lên | "Cần 2 cái" nghĩa như nhau ở hai bên |
| `Money` | Số tiền, không âm | 200.000đ ở đâu cũng là 200.000đ |
| `InvalidValueException` | Lỗi khi ba kiểu trên nhận giá trị sai | Đi kèm ba kiểu trên |

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Module `common`, `utils` | Nơi để đồ tiện tay, ai bỏ gì vào cũng được. Mẩu chung thì muốn bỏ vào phải hỏi |
| Thư viện ngoài, như `java.time` | Bạn chỉ dùng, không sửa được. Mẩu chung là code của hai đội |
| Published Language (mục 2.7) | Bộ từ do *một* bên đặt ra ở cửa của mình. Mẩu chung do *cả hai* cùng giữ, nằm trong ruột cả hai |

### Trước và sau

**Trước**, mỗi vùng một bản. Cửa của kho không nhắc tên class của ai được, nên phải hạ xuống kiểu của Java:

<!-- minh hoạ -->
```java
public record StockRequest(String sku, long quantity) {}

// bán hàng: đổi từ kiểu của mình ra String và long
new StockRequest(line.sku().value(), line.quantity().value())

// kho: nhận về, đổi lại thành kiểu của mình
quantityBySku.merge(new Sku(request.sku()), new Quantity(request.quantity()), Quantity::add);
```

**Sau**, hai vùng cùng dùng một `Sku`:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Sku.java -->
```java
public record Sku(String value) {

    public Sku {
        if (value == null || value.isBlank()) {
            throw new InvalidValueException("SKU không được để trống.");
        }
    }
```

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/inventory/api/StockRequest.java -->
```java
public record StockRequest(Sku sku, Quantity quantity) {}
```

Đổi thành chữ hoa thì sửa đúng một chỗ, và cả hai lời gọi ở đầu mục đều trả về 200.

Vậy chép hai bản có dở hẳn không? Tác giả đã đổi cả `clean/with-ddd` sang cách chép để biết giá:

**Cách 1. Mỗi vùng một bản.** Không chọn.

- **Được:** mỗi bên đổi mã của mình mà không phải hỏi ai. Tách thành hai chương trình cũng dễ hơn.
- **Mất:** 36 file phải sửa, thêm gần 90 dòng, và năm chỗ đổi qua đổi lại ở cửa. Lệch nhau mà không test nào báo.

**Cách 2. Dùng chung.** Repo chọn cách này, lý do ở [ADR 010](adr/010-shared-kernel.md).

- **Được:** một nghĩa, viết một lần. Compiler phân biệt được mã hàng với chuỗi thường ngay ở cửa.
- **Mất:** hai vùng dính nhau ở bốn class này.

### Thử phá

**Thử 1. Cho mẩu chung biết tới một vùng.** Thêm vào `Money` một method tiện tay:

<!-- minh hoạ -->
```java
    public static Money totalOf(Order order) {
        return order.total();
    }
```

```bash
./gradlew :clean:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'
```

```text
ArchitectureRulesTest > shared_kernel_depends_on_no_context FAILED
    Method <com.example.shop.sharedkernel.Money.totalOf(com.example.shop.ordering.domain.Order)>
        calls method <com.example.shop.ordering.domain.Order.total()>
11 tests completed, 1 failed
```

(Đã rút gọn.) Tốt. Vì nếu `Money` biết `Order`, mà kho dùng `Money`, thì kho cũng dính vào `Order`.

**Thử 2. Bỏ thêm một class vào mẩu chung.** Kho muốn in trạng thái đơn lên phiếu soạn hàng. Có người đặt một enum trạng thái
đơn vào `sharedkernel` cho cả hai cùng dùng:

<!-- minh hoạ -->
```java
package com.example.shop.sharedkernel;

public enum OrderStatusLabel { DRAFT, CONFIRMED, SHIPPED, DELIVERED, CANCELLED }
```

Chạy lại lệnh trên: **cả 11 luật đều pass.** Enum này không gọi tới vùng nào, nên máy không thấy gì sai. Nhưng từ giờ, thêm một
trạng thái đơn là phải hỏi đội kho.

Luật ArchUnit canh được mẩu chung *không trỏ ra ngoài*. Nó không canh được mẩu chung *không phình ra*. Việc đó là của người.

### Mẩu chung phình ra thế nào

Không ai định làm một module hổ lốn. Nó lớn từng chút, và lần nào cũng có lý:

| Tháng | Bỏ thêm gì | Lý do lúc đó |
|-------|------------|--------------|
| 1 | `Sku`, `Money`, `Quantity` | Cùng nghĩa ở hai bên |
| 3 | `DateUtils` | "Ai cũng cần mà" |
| 5 | Trạng thái đơn | "Kho in lên phiếu thôi" |
| 8 | `ProductDto` | "Khỏi viết hai lần" |
| 12 | 60 class, tên là `common` | Sửa một dòng, cả hai đội phải test lại |

Tới tháng 12 thì ranh giới ở chương 13 chỉ còn trên giấy: mọi thứ lại chung một model, chỉ là nằm trong một package khác.

Muốn giữ nó nhỏ, trước khi bỏ một class vào hãy hỏi ba câu. Phải đủ ba câu "có":

1. Nó có *y hệt một nghĩa* ở cả hai vùng không?
2. Nó có gần như *không bao giờ đổi* không?
3. Lần tới phải đổi, hai bên có *chịu ngồi lại* với nhau không?

Trạng thái đơn trượt ngay câu 1: với kho, đơn chỉ có "cần soạn" và "không cần soạn".

`Quantity` là ví dụ giữ tốt. Quy tắc R4 nói mỗi dòng đơn tối đa 10.000 cái. Rất dễ viết luôn con số đó vào `Quantity`. Repo
không làm vậy, vì đó là luật của *đơn hàng*. Thủ kho nhập 50.000 cái một lần là chuyện thường. Bài tập 3 cho bạn thử.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Không lệch | Đổi mã thành chữ hoa ở một chỗ, cả hai API cùng trả 200 |
| Ít dịch ở cửa | Bớt được năm chỗ đổi qua `String`, `long` |

| Mất | Bằng chứng |
|-----|------------|
| Đổi là phải hỏi | Thêm luật "tối đa 10.000" vào `Quantity`: phiếu nhập 50.000 cái đang được nhận thành lỗi 400, mà không test nào của kho báo |
| Máy không canh được chuyện phình | Thử 2: enum trạng thái đơn lọt qua cả 11 luật |

### Khi nào dùng, khi nào thừa

**Dùng khi** hai vùng cùng một đội, hoặc hai đội thân nhau, và mẩu đó qua được ba câu hỏi trên.

**Thừa khi** hai bên khác công ty, hoặc không ai chịu họp với ai. Khi đó chép hai bản còn hơn: lệch thì sửa, chứ không phải chờ
nhau. Và nếu cả ứng dụng chỉ có một vùng thì không có gì để gọi là chung.

## 5. Hệ thống ngoài: theo hay dịch?

Kho nghe bán hàng. Cổng thanh toán thì không. Với một đầu nguồn không nghe mình, chỉ có hai cách: theo họ (Conformist) hoặc dịch
(ACL). Cùng một cổng LegacyPay, hai cách ra hai cái cửa khác nhau.

**Theo.** Cửa của mình nói tiếng của họ:

<!-- minh hoạ -->
```java
public interface PaymentPort {
    LegacyPayResponse doTrx(LegacyPayRequest request);
}
```

**Dịch.** Cửa của mình nói tiếng của mình. Đây là bản có thật, ở `hexagonal/with-ddd`:

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/port/out/PaymentPort.java -->
```java
public interface PaymentPort {
    // ...
    ChargeResult charge(String idempotencyKey, Money amount, String paymentToken);
```

Đoạn code dịch bạn đã đọc ở chương 8. Chương 36 sẽ đi hết từng dòng. Ở đây chỉ so hậu quả:

| Chuyện xảy ra | Nếu theo | Nếu dịch |
|---------------|----------|----------|
| Ngày đầu tiên | Không thêm class nào | Thêm `LegacyPaymentAdapter`, `LegacyPaymentTranslator`, và test cho chúng |
| Đọc use case xác nhận đơn | Gặp `"51"`, phải đi hỏi | Gặp `Declined`, hiểu ngay |
| LegacyPay đổi mã `"51"` thành `"05"` | Sửa mọi use case có so mã | Sửa một hằng số trong lớp dịch |
| Bỏ LegacyPay, sang cổng khác | Sửa phần cốt lõi | Viết lớp dịch mới, phần cốt lõi đứng yên |

Bảng này nghiêng hẳn về dịch, vì xác nhận đơn là cốt lõi của cửa hàng. Đừng vội lấy nó làm luật chung. **Theo** lại đúng hơn khi:

- Model của họ tốt và đứng yên nhiều năm. Không ai viết lớp dịch cho `java.time.LocalDate`.
- Phần đó chỉ là chỗ chuyển tiếp, như phần đăng bán lên sàn ở mục 2.4.

Ghi công cho đúng: không có DDD thì vẫn dịch được. Các bản `without-ddd` cũng có `PaymentPort` hoặc `PaymentGateway` đứng ở
cùng chỗ, nhờ kiến trúc. DDD thêm vào *cái tên*, và câu hỏi *khi nào thì đáng dịch*.

## 6. Gọi thẳng hay báo tin?

Biết ai trên ai dưới rồi, còn phải chọn cách nói chuyện. Repo có cả hai:

- **Gọi thẳng:** bán hàng gọi `inventory.reserve(...)` và *chờ câu trả lời*.
- **Báo tin:** bán hàng phát một tờ tin "đơn đã xác nhận" rồi đi tiếp. Ai muốn thì nghe. Bán hàng không biết ai đang nghe.

(Tờ tin này có tên riêng và cả một chương, chương 35. Ở đây chỉ cần ý trên.)

| Tự hỏi | Giữ hàng | Cộng điểm |
|--------|----------|-----------|
| Có cần câu trả lời mới đi tiếp được không? | Có. Thiếu hàng thì không được xác nhận | Không |
| Bên kia hỏng thì việc của mình có phải hỏng theo? | Phải | Không. Điểm lỗi thì đơn vẫn phải bán được |
| Vậy nên | **Gọi thẳng** | **Báo tin** |

Hai câu trả lời ngược nhau thì sao? Tin câu thứ nhất: cần câu trả lời thì không báo tin được.

Hàng thứ hai có test hẳn hoi trong repo: "Cộng điểm hỏng thì đơn vẫn CONFIRMED, vì hai việc ở hai transaction"
(`LoyaltyPointsTest`).

Người ta hay khen báo tin rằng "thêm bao nhiêu người nghe cũng được, bên gửi không phải sửa". Tác giả kiểm cả hai phía của
câu này:

| Việc | Bán hàng phải sửa |
|------|-------------------|
| Thêm người nghe thứ ba cho tin "đơn đã xác nhận" (làm thử) | 0 file |
| Thêm vùng điểm thưởng (việc có thật trong lịch sử repo) | **10 file** |

Sao lần thứ hai nhiều vậy? Vì điểm thưởng cần cả tin "đơn đã huỷ", mà lúc đó bán hàng chưa từng phát tin này. Câu khen kia
chỉ đúng *khi tin đã có sẵn*.

**Gọi thẳng**
- **Được:** biết kết quả ngay. Đọc code là lần được tới nơi. Hai bên cùng được lưu hoặc cùng bị bỏ.
- **Mất:** hai bên dính nhau. Kho chậm thì xác nhận đơn chậm theo.

**Báo tin**
- **Được:** bên nghe hỏng không kéo bên gửi hỏng theo. Thêm người nghe cho tin đã có thì không phải sửa bên gửi.
- **Mất:** tin có thể rơi. Ứng dụng tắt ngay sau khi lưu đơn thì An mất điểm mà không ai biết. Đọc code cũng khó lần hơn, vì
  chỗ phát tin không nói ai đang nghe.

Một chỗ để ý: chọn cách nào cũng không đổi được ai là đầu nguồn. Gọi thẳng thì bên *được gọi* đặt ra từ ngữ. Báo tin thì bên *gửi*
đặt ra từ ngữ. Mẹo ở mục 1 vẫn dùng được.

## 7. Vẽ bản đồ của cửa hàng

Giờ vẽ thật, cho `hexagonal/with-ddd`, bản có nhiều vùng nhất. Đi ba bước.

**Bước 1. Kể tên** mọi vùng, và mọi hệ thống ngoài. Có năm: bán hàng, kho, điểm thưởng, phần gửi email, cổng LegacyPay.

**Bước 2. Lấy từng cặp, hỏi hai câu.** Đổi bên này thì bên kia có phải sửa không? Hai bên sống theo kiểu nào?

Cặp đầu tiên, kho và bán hàng, đã trả lời ở mục 1 và mục 3:

```mermaid
flowchart LR
    accTitle: Mũi tên thứ nhất
    K["Kho"] -->|"cửa chung"| B["Bán hàng"]
    classDef ban fill:#cfe3fb,stroke:#4a78b0
    classDef kho fill:#d9efdc,stroke:#2f7d4f
    class B ban
    class K kho
```

Cặp thứ hai là LegacyPay và bán hàng. Họ đổi mã thì mình phải sửa lớp dịch, chiều ngược lại thì không. Vậy họ là đầu nguồn:

```mermaid
flowchart LR
    accTitle: Thêm mũi tên thứ hai
    K["Kho"] -->|"cửa chung"| B["Bán hàng"]
    L["LegacyPay"] -->|"qua lớp dịch"| B
    classDef ban fill:#cfe3fb,stroke:#4a78b0
    classDef kho fill:#d9efdc,stroke:#2f7d4f
    classDef n fill:#e8eaed,stroke:#5b6673
    class B ban
    class K kho
    class L n
```

Cứ thế cho hết các cặp:

| Đầu nguồn | Cuối nguồn | Kiểu | Luật ArchUnit canh |
|-----------|------------|------|--------------------|
| Kho | Bán hàng | Customer/Supplier, Open Host Service, Published Language | `ordering_uses_inventory_only_through_its_api` |
| LegacyPay | Bán hàng | Anticorruption Layer | `legacy_pay_words_stay_in_their_package` |
| Bán hàng | Điểm thưởng | Published Language | `loyalty_knows_ordering_only_through_its_notices` |
| Bán hàng | Email | Published Language | `email_side_does_not_see_the_ordering_model` |
| Kho | Điểm thưởng | Không có việc gì với nhau | Luật ở hàng ba cấm luôn |

**Bước 3. Vẽ hết ra một tờ**, ghi thêm mẩu chung:

```mermaid
flowchart LR
    accTitle: Context map của hexagonal/with-ddd. Mũi tên đi từ đầu nguồn xuống cuối nguồn
    K["<b>Kho</b>"] -->|"cửa chung<br/>InventoryApi"| B["<b>Bán hàng</b>"]
    L["<b>LegacyPay</b><br/>(bên ngoài)"] -->|"qua lớp dịch"| B
    B -->|"tin đơn đã<br/>xác nhận, huỷ"| D["<b>Điểm thưởng</b>"]
    B -->|"tin đơn đã<br/>xác nhận"| E["<b>Email</b>"]
    S["Mẩu chung: Sku, Money, Quantity<br/>(kho, bán hàng, điểm thưởng cùng dùng)"]
    classDef ban fill:#cfe3fb,stroke:#4a78b0
    classDef kho fill:#d9efdc,stroke:#2f7d4f
    classDef diem fill:#fbd2a5,stroke:#c07a2c
    classDef n fill:#e8eaed,stroke:#5b6673
    classDef s fill:#fff7c2,stroke:#b7a53a
    class B ban
    class K kho
    class D,E diem
    class L n
    class S s
```

Nhìn hình này, mỗi người đọc ra một việc cho mình:

- Đội kho: đổi gì ở cửa thì báo đội bán hàng.
- Đội bán hàng: đổi tờ tin thì báo *hai* nơi. Và có hai nơi có thể làm mình phải sửa code.
- Đội điểm thưởng: không cần đi họp với đội kho.

**Đặt bản đồ ở đâu?** Repo để nó trong [package-info của
`hexagonal/with-ddd`](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/package-info.java), ngay cạnh code, để ai
đổi một đường nối thì thấy nó mà sửa theo. Khi mở file đó ra, coi chừng: ở đó mũi tên ghi chữ *gọi* và *nghe*, tức là vẽ
theo lời gọi, không theo ảnh hưởng như hình trên. Cả hai cách đều có người dùng. Vì vậy, bản đồ nào cũng phải có một dòng
nói mũi tên của nó nghĩa là gì.

**Một bản đồ cho mọi việc thì thành mạng nhện.** Nhóm DDD Crew khuyên vẽ nhiều bản nhỏ, mỗi bản trả lời một câu. "Đổi tờ tin
này thì báo ai?" là một bản. "Mình đang phụ thuộc những công ty nào?" là bản khác.

## Từ một cuộc nói chuyện tới một tấm bản đồ

Phần III dừng ở đây. Nhìn lại đường đã đi:

| Chương | Bắt đầu từ | Ra được |
|--------|------------|---------|
| 9, 10 | "Cửa hàng này có gì đáng làm kỹ?" | Danh sách phần cốt lõi, hỗ trợ, chung |
| 11 | Một buổi nói chuyện với người bán và thủ kho | Bức tường sự kiện, quy tắc, chỗ nóng |
| 12 | Những chữ họ dùng | Bảng từ |
| 13 | Chỗ một chữ đổi nghĩa | Các vùng, mỗi vùng một trang |
| 14 | Chỗ hai vùng gặp nhau | Tấm bản đồ này |

Để ý là chưa có class nào được *viết*. Mọi class bạn thấy đều chỉ để minh hoạ cho một quyết định đã có trên giấy.

Giờ phóng to vào vùng bán hàng. Nó có một class `Order`. Trong `n-layer`, `Order` chỉ là cái túi đựng dữ liệu, còn mọi luật
nằm rải trong service. Làm sao để chính `Order` biết giữ luật của mình? Phần IV bắt đầu từ câu đó.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Vẽ mũi tên theo lời gọi hàm mà tưởng là ảnh hưởng | Kho đổi cửa mà không báo ai, vì "mình có gọi ai đâu" | Hỏi: đổi bên này thì bên nào phải sửa? |
| Vẽ bản đồ mình mong có | Kế hoạch dựa trên thứ chưa có thật | Vẽ cái đang có trước. Muốn đổi thì vẽ thêm bản thứ hai |
| Ghi Customer/Supplier trong khi bên trên chẳng nghe ai | Hẹn tuần sau, chờ ba tháng | Gọi đúng tên: đó là Conformist, hoặc cần một ACL |
| Bỏ thứ tiện tay vào mẩu chung | `common` 60 class | Ba câu hỏi ở mục 4 |
| Dịch mọi thứ, kể cả thứ đã hợp | Đầy class chỉ để chép trường qua lại | Dịch chỗ từ của họ không hợp với phần quan trọng của mình |
| Cần câu trả lời mà lại báo tin | Đơn đã xác nhận rồi mới biết hết hàng | Hỏi "có cần câu trả lời mới đi tiếp được không?" trước |

## Bài tập

1. **Ai ở đầu nguồn?** Với mỗi cặp, nói bên nào là đầu nguồn và vì sao. (a) Ứng dụng của bạn gọi một API thời tiết. (b) Hệ
   thống trường học gửi file danh sách học sinh mới cho thư viện mỗi tối. (c) `JpaOrderGateway` và interface `OrderGateway`
   (chương 5). (d) Trang web của cửa hàng và ứng dụng điện thoại, cùng gọi một API.
2. **Chọn kiểu.** Chọn một kiểu ở mục 2 cho mỗi chuyện: (a) Cơ quan thuế bắt nộp hoá đơn theo định dạng của họ, phần nộp
   thuế chỉ có một màn hình. (b) Nối với phần mềm nhân sự cũ, bên trong không ai hiểu, để lấy tên người giao hàng. (c) Đội
   tìm kiếm cần thêm trường "màu", đội danh mục cùng công ty hẹn tháng sau. (d) Báo cáo nội bộ mỗi quý lấy ba con số từ kế
   toán.
3. **Thử phá.** Đưa giới hạn 10.000 của R4 vào `Quantity` trong `sharedkernel` của `clean/with-ddd`. Đoán xem test nào fail,
   rồi chạy `./gradlew :clean:with-ddd:entities:test :clean:with-ddd:bootstrap:test --continue`. Có test nào của *kho* fail
   không? Vậy thủ kho có bị gì không? Xong thì `git restore clean`.
4. **Từ cuộc nói chuyện tới bản đồ.** Đọc đoạn này ở một tiệm bánh kem, rồi làm ba thứ: bảng từ (sáu từ), các vùng, và bản
   đồ có mũi tên với kiểu quan hệ.

   > **Chủ tiệm:** Khách gọi đặt một *cái bánh*: cỡ nào, vị gì, chữ ghi gì, mấy giờ lấy. Khách cọc một nửa thì mình mới *nhận đơn*.\
   > **Thợ bánh:** Với tôi thì *cái bánh* là một mẻ phải làm: mấy giờ vào lò, cốt gì, kem gì. Tên khách tôi không cần. Mà bếp kín giờ thì
   > tôi phải nói liền, để chủ tiệm khỏi nhận.\
   > **Chủ tiệm:** Giao bánh thì tôi thuê bên *Giao Nhanh*. Họ có mẫu riêng: "kiện hàng", "điểm A", "điểm B". Mình phải theo mẫu đó.\
   > **Thợ bánh:** Bánh ra lò thì tôi bấm chuông, ai cần thì ra lấy.

## Tự kiểm tra

1. Đầu nguồn là gì? Vì sao nói "bên gọi hàm là đầu nguồn" thì sai?
2. `InventoryApi` mang ba cái tên trên bản đồ. Ba cái tên đó trả lời ba câu hỏi nào?
3. Conformist và ACL cùng dành cho một tình huống. Tình huống nào, và khác nhau ở đâu?
4. Kể ba câu phải hỏi trước khi bỏ một class vào mẩu chung.
5. Vì sao giữ hàng thì gọi thẳng, còn cộng điểm thì báo tin?

Đáp án: [phụ lục đáp án, chương 14](phu-luc-dap-an.md#chương-14).

## Đọc thêm

- Chương 15 đang được viết. Trong lúc chờ, bạn có thể đọc [phần DDD chiến thuật, bản ngắn](khai-niem/6-ddd-chien-thuat.md).
- Eric Evans, [DDD Reference](https://www.domainlanguage.com/ddd/reference/), 2015, phần Context Mapping. Mỗi kiểu nửa trang.
- DDD Crew, [Context Mapping](https://github.com/ddd-crew/context-mapping). Có bảng tóm tắt một trang để dán tường.
