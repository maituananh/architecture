# Chương 10: Domain và Subdomain, chỗ nào đáng đầu tư

## Mục tiêu

Đọc xong chương này, bạn:
- nói được domain của phần mềm mình làm là gì, và ai là người hiểu nó nhất;
- xếp được các phần của một ứng dụng vào ba loại: core, supporting, generic;
- nhìn code là đoán được, trong phần lớn trường hợp, nhóm viết đã xếp phần đó vào loại nào;
- tách được *bài toán* ra khỏi *lời giải* khi có người nói "phải dùng Kafka".

Bài chấm điểm ở chương 9 để lộ một chuyện. Cả cửa hàng được 7 điểm, nhưng phần nhập tên và giá sản phẩm, chấm riêng, chỉ được 1 hoặc
2. Nếu phần nào cũng làm kỹ như nhau thì sẽ phí công ở phần thấp điểm, và thiếu công ở phần cao điểm.

Vậy phải chọn. Chương này là cách chọn:

| Câu hỏi | Mục |
|---------|-----|
| Phần mềm phục vụ lĩnh vực nào, ai hiểu nó? | 1 |
| Lĩnh vực đó gồm những phần nào, phần nào đáng công nhất? | 2 |
| Chọn một lần rồi thì có giữ mãi không? | 3 |
| Làm sao biết mình đang nói về bài toán hay về lời giải? | 4 |
| Nói cho cả nhóm biết phần nào quan trọng nhất bằng cách nào? | 5 |

## 1. Domain, và người hiểu nó

**Domain là lĩnh vực mà phần mềm phục vụ.** Ở cuốn sách này là bán áo quần qua mạng. (Không liên quan gì tới *domain* là tên
miền của trang web.)

**Domain expert** là người hiểu lĩnh vực đó nhất. Họ thường không biết lập trình. Đừng tìm họ theo chức danh, hãy tìm *người
làm việc đó mỗi ngày*. Ở chương 9, câu trả lời không nằm ở người viết yêu cầu mà ở người đứng trong kho.

Ở cửa hàng, không ai biết hết mọi thứ:

| Người | Biết rõ | Không biết |
|-------|---------|------------|
| Người bán | Đơn hàng, giá, chương trình giảm giá | Áo đang nằm ở kệ nào, đếm ra sao |
| Thủ kho | Hàng trên kệ, giữ hàng, xuất giao | Vì sao tuần này giảm 10% |
| Kế toán | Tiền thu, tiền hoàn, đối soát với cổng thanh toán | Đơn đang ở bước nào |

Bảng này nói trước cho bạn một điều. Lĩnh vực tự nó đã chia thành từng phần, trước khi có dòng code nào. Mỗi phần có người
lo riêng, có chuyện riêng. DDD gọi mỗi phần như vậy là một *subdomain*.

## 2. Subdomain, và ba loại của nó
<!-- khái niệm: Subdomain -->

### Chuyện hỏng

Nhóm có ba lập trình viên. Người giỏi nhất mê việc khó về kỹ thuật, xin làm phần gửi email: hàng đợi, tự gửi lại khi lỗi,
trang kéo thả để soạn mẫu thư. Ba tháng sau, nó đẹp tuyệt vời. Phần khuyến mãi thì giao cho người mới vào, làm trong hai
tuần.

Mùa mua sắm tới. Khuyến mãi tính sai: đơn được giảm hai lần, đơn đủ điều kiện lại không được giảm. Khách bỏ sang cửa hàng
bên cạnh. Còn email "Cảm ơn bạn đã mua hàng" thì vẫn tới rất đúng giờ.

Không ai lười, không ai dở. Chỉ là công sức đặt nhầm chỗ.

### Vì sao nó ra đời

Trong *DDD Reference*, bản tóm tắt thuật ngữ của mình, Evans nói thẳng một sự thật khó nghe: không phải phần nào của hệ thống cũng được trau chuốt như
nhau. Phải chọn trước. Ông còn để ý một thói quen: lập trình viên giỏi hay bị hút về phía hạ tầng kỹ thuật, hoặc về những
bài toán gọn gàng mà không cần hiểu nghề vẫn làm được. Phần đáng giá nhất thì lại lộn xộn, phải hỏi nhiều, nên ít người
giành.

Lời khuyên của ông: tìm ra phần cốt lõi, giữ nó nhỏ, và đưa người giỏi nhất vào đó.

### Nó là gì

**Subdomain là một phần của lĩnh vực, lo một loại chuyện.** Có ba loại, khác nhau ở chỗ *đáng bao nhiêu công*:

- **Core** (cốt lõi): làm tốt hơn đối thủ ở đây thì có thêm khách.
- **Supporting** (hỗ trợ): không có thì không bán hàng được, nhưng không ai chọn cửa hàng vì nó.
- **Generic** (chung): công ty nào cũng cần, và cần y như nhau.

(Bản tra cứu của Evans chỉ có mục riêng cho core và generic, và có nhắc tới những phần phụ trợ. Chia thành ba loại có tên
như trên là cách quen dùng ngày nay.)

Giống một quán phở. Nồi nước dùng là core: khách quay lại vì nó. Sắp bàn và ghi món là supporting: phải làm, theo cách của
quán, nhưng làm vừa đủ. Bếp ga và máy tính tiền là generic: mua về dùng, chẳng ai tự chế.

Làm sao tìm ra các phần? Nhìn ba dấu hiệu: *ai* lo việc đó, họ dùng *từ gì*, và nó đổi *vì lý do gì*. Đơn hàng và khuyến mãi
cùng do người bán lo. Nhưng các bước của một đơn cả năm không đổi, còn khuyến mãi tháng nào cũng đổi, nên ta tách ra làm
hai. Chia mịn hay thô đều được, miễn nói được lý do. Chương 24 làm việc này từ đầu, trên một bài khác: từ một tin nhắn của khách tới
danh sách subdomain.

Có các phần rồi thì xếp loại bằng hai câu hỏi:

```mermaid
flowchart LR
    accTitle: Hai câu hỏi để xếp loại một subdomain
    S["Một phần<br/>của lĩnh vực"] --> Q1{"Làm giỏi hơn<br/>thì thêm khách?"}
    Q1 -->|"có"| A["<b>Core</b><br/>tự viết, thật kỹ"]
    Q1 -->|"không"| Q2{"Hàng bán sẵn<br/>dùng được ngay?"}
    Q2 -->|"có"| C["<b>Generic</b><br/>mua hoặc thuê"]
    Q2 -->|"không"| B["<b>Supporting</b><br/>tự viết, vừa đủ"]
    classDef hoi fill:#fff3d6,stroke:#b8860b
    classDef dap fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    class Q1,Q2 hoi
    class A,B,C dap
    class S ngoai
```

Câu thứ hai hỏi *dùng được ngay*, không hỏi *có bán không*. Phần mềm quản lý kho bán đầy ngoài chợ. Nhưng mua về mà phải sửa
cho khớp với cách làm của mình thì vẫn là một phần phải tự lo. "Dùng được ngay" cũng tính cả công nối hai phần mềm: nối
vào mà tốn hơn tự viết thì cũng là không.

Trả lời hai câu đó cho cửa hàng của sách:

| Phần | Làm giỏi hơn thì thêm khách? | Hàng bán sẵn dùng được ngay? | Loại |
|------|------------------------------|------------------------------|------|
| Đơn hàng | Có. Đặt dễ, đổi ý dễ thì khách quay lại | (khỏi hỏi) | **Core** |
| Khuyến mãi | Có. Chương trình hay hơn thì thêm khách | (khỏi hỏi) | **Core** |
| Tồn kho | Không ai chọn cửa hàng vì đếm kho giỏi | Không. Lúc giữ, lúc thôi giữ phải khớp với từng bước của đơn | Supporting |
| Sản phẩm | Không | Không: việc nhỏ quá, nối với phần mềm ngoài còn lâu hơn tự viết | Supporting |
| Điểm thưởng | Chưa. Khách chưa mua *vì* điểm | Không. Cộng và thu hồi điểm theo cách của cửa hàng | Supporting |
| Thu tiền | Không. Nơi nào cũng thu như nhau | Có. Đã có công ty làm rất giỏi | Generic |
| Báo tin cho khách | Không | Có. Thuê dịch vụ gửi thư | Generic |

Cách xếp loại này cũng được ghi trong code, ở file chú thích gốc. Mở
[package-info.java](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/package-info.java) của bản Hexagonal và
**chỉ đọc bảng Subdomain ở đầu file**; phần sau dùng những từ chưa học. Bảng đó có năm dòng chứ không phải bảy, vì chia thô
hơn: khuyến mãi tính vào Ordering, sản phẩm và tồn kho tính chung vào Inventory. Bản Clean và Onion chỉ có ba dòng, vì không
có điểm thưởng và phần báo tin.

### Đừng nhầm với

| Core không phải là | Vì sao |
|--------------------|--------|
| Phần khó nhất về kỹ thuật | Viết một cổng thanh toán rất khó. Nhưng khách không chọn cửa hàng vì cổng thanh toán |
| Phần mà thiếu nó thì sập | Mất điện thì quán phở cũng đóng cửa. Điện vẫn không phải core |
| Phần nhiều code nhất | Có khi phần nhiều code nhất lại là các trang quản trị |
| **Lõi** ở chương 8 | Chữ *core* ở chương 8 nói về code không dính công nghệ. `StockItem` nằm trong lõi của code, nhưng tồn kho là supporting |

Subdomain cũng không phải là module hay package. Module là thứ bạn tạo ra. Subdomain có sẵn từ hồi cửa hàng còn ghi sổ tay:
hồi đó đã phải thu tiền và báo tin cho khách rồi, chỉ là bằng tiền mặt và điện thoại.

### Trước và sau

Trước, ở `n-layer`, mọi thứ viết cùng một kiểu, không phân biệt phần nào đáng công:

| Class ở `n-layer` | Kiểu viết | Số method `set...` |
|-------------------|-----------|--------------------|
| `Order` | Dữ liệu, getter, setter | 3 |
| `Product` | Dữ liệu, getter, setter | 3 |
| `Stock` | Dữ liệu, getter, setter | 2 |

Sau, ở `clean/with-ddd`, mỗi loại một mức. **Core** được viết kỹ nhất. `Order` dài 256 dòng, không có method
`set...` nào. Muốn đổi gì cũng phải qua một method mang tên việc, và method đó tự canh quy tắc:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    public void ship() {
        if (status != OrderStatus.CONFIRMED) {
            throw invalidState("xuất giao");
        }
        status = OrderStatus.SHIPPED;
    }
```

**Supporting** thì vừa đủ. Sản phẩm chỉ là một `record` trong file 35 dòng, để nhập và xem, và chú thích trong code nói rõ đó là cố ý:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/Product.java -->
```java
public record Product(Sku sku, String name, Money price, boolean discontinued, Long version) {
```

Nhưng đừng nghĩ supporting thì luôn mỏng. `StockItem` cũng của kho mà dài 102 dòng, kín như `Order`, không có method
`set...` nào. Vì sao? Vì nó có một quy tắc phải giữ: số đang giữ không bao giờ vượt tồn thật (R9). Hai câu hỏi khác nhau:

- *Loại* cho biết phần này đáng bao nhiêu công.
- *Có quy tắc phải giữ hay không* cho biết class đó có cần tự canh mình không. Chương 15 nói kỹ.

**Generic** thì gần như không viết gì. Chỉ có một interface nói điều mình cần, phần còn lại là của người ta:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/gateway/PaymentGateway.java -->
```java
public interface PaymentGateway {
    // ...
    ChargeResult charge(String idempotencyKey, Money amount, String paymentToken);
    // ...
    void refund(String paymentReference, Money amount);
```

Repo đã cân nhắc ba cách trước khi chọn cách này:

**Cách 1. Phần nào cũng model kỹ.** Không chọn.
- **Được:** một kiểu viết cho cả dự án.
- **Mất:** trang nhập sản phẩm cũng phải qua đủ thứ class.

**Cách 2. Phần nào cũng chỉ là dữ liệu với getter, setter.** Không chọn.
- **Được:** viết nhanh, ai cũng quen.
- **Mất:** quy tắc của đơn nằm rải trong các use case, như chương 4 đã thấy.

**Cách 3. Mỗi loại một mức.** Repo chọn cách này.
- **Được:** công sức nằm đúng chỗ.
- **Mất:** ba kiểu viết trong một dự án.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Có lý do để nói "phần này làm đơn giản thôi" | `Product` là một `record`, và lý do được ghi ngay trên đầu class |
| Không tự viết thứ mua được | Với cổng thanh toán, repo chỉ có một interface và phần nối vào. (Nối dễ, thay dễ là công của kiến trúc ở chương 8. Công của việc xếp loại là *quyết định không tự viết*) |
| Biết hỏi ai trước | Core là đơn hàng, nên buổi nói chuyện đầu tiên là với người bán |

| Mất | Bằng chứng |
|-----|------------|
| Phải đoán vào lúc còn hiểu ít nhất | Bảng ở trên là phỏng đoán của tác giả. Cửa hàng nổi tiếng vì "giao trong 2 giờ" thì phần kho lại là core |
| Nhiều kiểu viết cạnh nhau, người mới thấy lạ | Trong cùng package `inventory.domain`, `Product` là `record` cho ai cũng đọc được, còn `StockItem` là class giấu kín dữ liệu |
| Dễ thành cái cớ để làm ẩu | "Supporting mà" không có nghĩa là được sai. Đếm sai tồn kho thì vẫn phải xin lỗi Bình như ở chương 9 |

### Khi nào dùng, khi nào thừa

**Dùng khi** việc nhiều hơn người, tức là gần như luôn luôn. Xếp loại mất một buổi, và chỉ cần một bảng như trên.

**Thừa khi** ứng dụng chỉ lo đúng một loại chuyện, hoặc nhỏ tới mức một người làm hết trong vài tuần.

Xếp xong thì có người hỏi: "Ở công ty cũ của em, thanh toán là phần quan trọng nhất mà?" Người đó cũng đúng.

## 3. Cùng một thứ, hai câu trả lời

| Phần | Với cửa hàng của sách | Với một công ty khác |
|------|-----------------------|----------------------|
| Thu tiền | Generic | Core, nếu công ty đó *là* cổng thanh toán |
| Giao hàng | Generic, đi thuê | Core, nếu là công ty chuyển phát |
| Báo tin cho khách | Generic | Core, nếu là công ty bán dịch vụ gửi thư, nhắn tin |

Loại của một subdomain không nằm trong bản thân nó. Nó nằm ở câu "công ty này sống nhờ cái gì". Vì vậy đừng chép bảng xếp
loại của công ty khác, kể cả công ty nổi tiếng.

Loại cũng đổi theo thời gian. Hôm nay điểm thưởng chỉ là thứ đi kèm. Ngày nào khách mua ở đây *vì* chương trình thành viên
thì nó thành core. Chiều ngược lại hay gặp hơn: thứ từng làm bạn khác biệt, vài năm sau ai cũng có, và bán sẵn đầy ngoài
chợ. Martin Fowler có nhận xét tương tự: ranh giới giữa phần "chiến lược" và phần "tiện ích như ống nước" không đứng yên.

Ông cũng nhắc một điều nữa: thường chỉ có rất ít phần thật sự là chiến lược, có khi 5% chứ không phải 20%. Nếu bảng của bạn
có bảy dòng mà sáu dòng ghi core thì bạn chưa chọn gì cả.

## 4. Bài toán và lời giải

Trong một buổi họp, ai đó nói: "Mình phải có Kafka." Câu đó nghe như một yêu cầu. Thật ra nó là một *lời giải*, và chưa ai
nói bài toán là gì.

- **Bài toán** (*problem space*): chuyện mà cửa hàng phải lo. Subdomain thuộc về phía này.
- **Lời giải** (*solution space*): cách mà bạn chọn để lo chuyện đó. Class, module, database, Kafka thuộc về phía này.

Phép thử: **cửa hàng ghi sổ tay thì câu này còn đúng không?** Còn thì là bài toán. Không thì là lời giải.

| Bài toán | Lời giải trong repo | Lời giải khác cũng dùng được |
|----------|---------------------|------------------------------|
| Không bán quá số hàng đang có | Khoá dòng tồn kho theo mã hàng, rồi mới giữ | Cho các đơn cùng một mặt hàng xếp hàng, xử lý từng đơn một |
| Một đơn không bao giờ bị thu tiền hai lần | Mã `Idempotency-Key` đi kèm yêu cầu | Trước khi thu, hỏi cổng thanh toán xem đơn này đã thu chưa |
| Khách phải biết đơn đã được nhận | Gửi email sau khi đơn đã lưu | Nhắn tin, hoặc gọi điện |

Hai cột bên phải khác nhau rất xa, mà cột đầu không đổi một chữ. Đó là lý do phải tách chúng ra:

- Bài toán thì hỏi người nghiệp vụ. Lời giải thì hỏi lập trình viên. Hỏi thủ kho "có cần khoá dòng không" thì họ không trả lời được.
- Bài toán sống lâu hơn lời giải. Database đổi mấy lần rồi, cửa hàng vẫn không được bán quá số hàng đang có.
- Đang cãi nhau về hai lời giải, hãy quay lại đọc to bài toán. Nhiều khi cả hai đang giải hai bài toán khác nhau.

Có một câu dễ nhầm là lời giải: "Cứ cho đặt quá, thiếu thì xin lỗi và hoàn tiền", như nhiều hãng bay vẫn làm. Câu này không
giải bài toán ở hàng đầu, nó *đổi* bài toán. Đổi được không là do người bán quyết, không phải lập trình viên.

Vậy khi nghe "mình phải có Kafka", hãy hỏi: "Để lo chuyện gì của cửa hàng?"

## 5. Một trang về phần cốt lõi

Bảng xếp loại nằm trong đầu bạn thì người khác vẫn chạy đi làm email. Evans gợi ý viết ra: một mô tả ngắn, khoảng một trang,
nói phần core là gì và nó đem lại giá trị gì. Ông gọi nó là *domain vision statement*. Viết sớm, từ lúc chưa có model nào,
rồi sửa dần khi hiểu thêm.

Đây là bản của cửa hàng:

> **Cửa hàng của chúng ta sống nhờ cái gì**
>
> Khách tới vì đặt hàng ở đây *không phải lo*. Đổi ý tới phút cuối vẫn được: hàng chưa rời kho thì huỷ được và nhận lại đủ tiền. Thẻ này không
> được thì thử thẻ khác, không phải đặt lại từ đầu.
>
> Khách quay lại vì các chương trình giảm giá. Người bán nghĩ ra chương trình mới mỗi tháng, và phải đưa ra bán được trong vài ngày, không
> phải vài tháng.
>
> Vì vậy phần đáng công nhất là **đơn hàng và khuyến mãi**: đơn đi qua các bước ra sao, bước nào được làm gì, giá cuối cùng tính thế nào.
>
> Hai bên có lúc muốn ngược nhau. Người bán muốn nhận càng nhiều đơn càng tốt. Thủ kho không muốn hứa thứ không có. Chúng ta chọn: *thà từ chối một
> đơn còn hơn nhận tiền rồi không có hàng*.
>
> Kho phải đếm đúng để đơn hàng giữ được lời hứa, nhưng đúng là đủ, không cần hơn người. Thu tiền và báo tin thì thuê ngoài, không tự viết.

Đọc lại và kiểm tra ba điều:

| Kiểm tra | Trong bản trên |
|----------|----------------|
| Có nhắc công nghệ nào không? | Không. Không Spring, không PostgreSQL |
| Thay tên một cửa hàng khác vào thì còn đúng hết không? Còn thì chưa nói được điều gì riêng | "Thà từ chối còn hơn nhận tiền rồi không có hàng" là một lựa chọn. Có nơi chọn ngược lại |
| Có nói phần nào *không* đáng làm kỹ không? | Có, ở đoạn cuối |

Hàng thứ hai là hàng khó nhất. Viết "chúng tôi đem lại trải nghiệm tuyệt vời cho khách hàng" thì ai cũng gật đầu, và không
ai biết ngày mai phải làm gì.

Để ý câu in nghiêng trong đoạn thứ tư. Nó là một quyết định của người bán và thủ kho, không phải của lập trình viên. Nhưng
nó giải thích vì sao code phải giữ hàng *trước* rồi mới thu tiền, thứ tự mà bạn đã đọc qua ở chương 3 và chương 8. Không có
câu đó, vài năm sau sẽ có người đảo lại "cho nhanh".

Bạn đã biết nên dồn công vào đơn hàng. Nhưng những điều trong trang này ở đâu ra? Chắc chắn không phải tự nghĩ ở bàn làm
việc. Chương 11 đi tìm chúng, bằng cách ngồi nói chuyện với người bán và thủ kho.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Gọi phần khó về kỹ thuật là core | Người giỏi đi viết lại thứ mua được | Hỏi: khách có chọn mình vì cái này không? |
| Mọi thứ đều là core | Không chọn gì, công sức chia đều | Giữ core nhỏ. Cả hệ thống thường chỉ có một hai phần |
| Chép bảng xếp loại của công ty khác | Đầu tư vào thứ làm nên *họ*, không phải mình | Hỏi công ty mình sống nhờ gì |
| Coi supporting là được làm ẩu | Kho đếm sai, core cũng hỏng theo | Vừa đủ nghĩa là *đúng* mà đơn giản |
| Xếp loại một lần rồi quên | Vẫn dồn công vào thứ nay ai cũng có | Xem lại khi việc kinh doanh đổi hướng |
| Bàn lời giải khi chưa rõ bài toán | Có Kafka, chưa biết để làm gì | Phép thử sổ tay ở mục 4 |

## Bài tập

1. **Xếp loại.** Với mỗi ứng dụng, xếp các phần vào core, supporting, generic, và nói vì sao: (a) ứng dụng gọi xe: ghép khách với tài xế, tính giá cước,
   bản đồ, chấm điểm tài xế, thu tiền thẻ; (b) phòng khám nhỏ: xếp lịch hẹn, hồ sơ bệnh án, in hoá đơn, nhắn tin nhắc lịch; (c) thư viện của một thành
   phố: mượn trả sách, danh mục sách, thẻ bạn đọc, tính tiền phạt.
2. **Bài toán hay lời giải?** (a) "Khách phải biết đơn đang ở đâu." (b) "Cần một bảng `order_history`." (c) "Phải có nút tải Excel." (d) "Kế toán phải đối chiếu được tiền
   thu mỗi tối." (e) "Dùng Redis để giữ giỏ hàng." (f) "Không được giao thuốc quá hạn."
3. **Đọc code đoán loại.** Mở `hexagonal/with-ddd`, tìm package `notification` (báo tin) và `loyalty` (điểm thưởng). Mỗi phần có bao nhiêu file ở module `domain`? Con số đó có khớp với loại của
   chúng không?
4. **Viết một trang.** Viết trang mô tả phần cốt lõi cho dự án của bạn, dưới 200 chữ, rồi kiểm tra bằng ba câu ở mục 5. Đưa cho một người nghiệp vụ đọc. Họ sửa câu nào?

## Tự kiểm tra

1. Hai câu hỏi để xếp loại một subdomain là gì?
2. Vì sao thu tiền rất quan trọng với cửa hàng mà vẫn là generic?
3. Subdomain khác module ở chỗ nào?
4. "Khoá dòng tồn kho" là bài toán hay lời giải? Dùng phép thử nào để biết?
5. Trong repo, vì sao `Product` chỉ là một `record` mà `Order` lại dài 256 dòng?

Đáp án: [phụ lục đáp án, chương 10](phu-luc-dap-an.md#chương-10).

## Đọc thêm

- Eric Evans, [DDD Reference](https://www.domainlanguage.com/ddd/reference/), 2015, phần V: Core Domain, Generic Subdomains, Domain Vision Statement. Mỗi mục một trang.
- Martin Fowler, [Utility Vs Strategic Dichotomy](https://martinfowler.com/bliki/UtilityVsStrategicDichotomy.html), 2010. Cùng ý này, nói từ phía người quản lý.
