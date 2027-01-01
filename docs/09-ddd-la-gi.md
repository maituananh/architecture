# Chương 9: DDD là gì, và không phải là gì

## Mục tiêu

Đọc xong chương này, bạn:
- kể được một lỗi mà không kiến trúc nào ở phần II bắt được;
- nói được DDD là gì bằng ba ý, và nó không phải là gì;
- hiểu *model* là gì, vì sao model tốt là model biết bỏ bớt;
- chấm điểm được dự án của mình: chưa cần DDD, dùng một phần, hay nên dùng.

Phần II trả lời câu hỏi *code đặt ở đâu, ai được gọi ai*. Làm đúng hết phần đó, code của bạn gọn gàng, dễ test, dễ đổi database.
Nhưng nó có làm đúng việc của cửa hàng không thì chưa chắc. Phần III bắt đầu từ chỗ hở này.

Chương này gần như không có code. Nó kể một lỗi, rồi đi từ lỗi đó tới một cách làm việc:

| Câu hỏi | Mục |
|---------|-----|
| Code đúng yêu cầu, test xanh, sao vẫn sai? | 1 |
| Hiểu nghiệp vụ rồi thì ghi lại ở đâu, giữ gì, bỏ gì? | 2 |
| DDD to như vậy, học phần nào trước? | 3 |
| Dự án của tôi có cần không? | 4 |

## 1. DDD (Domain-Driven Design)
<!-- khái niệm: DDD -->

### Chuyện hỏng

Bạn chưa đọc chương 2 của cuốn sách này. Bạn mới vào làm, và nhận được yêu cầu một dòng của người bán:

> Khách xác nhận đơn thì trừ kho.

Rõ ràng, ngắn gọn. Bạn làm đúng như vậy: mỗi mặt hàng có một con số `quantity`, xác nhận đơn thì trừ đi. Bạn viết cả test:

<!-- minh hoạ -->
```java
shop.receive("AO-THUN", 10);
shop.confirm(orderWithTwoShirts);

assertThat(shop.quantityOf("AO-THUN")).isEqualTo(8);
```

Test xanh. Code sạch, đúng kiến trúc, review không ai chê. Rồi tuần đó diễn ra như sau:

| Ngày | Chuyện xảy ra | Áo trên kệ | Máy ghi |
|------|---------------|------------|---------|
| Thứ Hai | Nhập 10 áo | 10 | 10 |
| Thứ Ba | An xác nhận đơn 2 áo. Áo vẫn nằm trên kệ, chờ gói | 10 | **8** |
| Thứ Tư | Thủ kho đếm kệ, thấy lệch 2 cái, sửa máy lại cho khớp | 10 | **10** |
| Thứ Năm | Gói 2 áo của An, giao cho bên vận chuyển | **8** | 10 |
| Thứ Sáu | Bình đặt 10 áo. Máy còn 10 nên nhận đơn, thu tiền | 8 | 0 |

Hỏng ở đâu? Để ý thứ Tư. Nếu thủ kho không sửa máy thì máy vẫn ghi 8, và đơn 10 áo của Bình đã bị từ chối. Nhưng thủ kho có lý:
kệ có 10 mà máy ghi 8 thì phải sửa chứ. Một con số, hai người đọc hai nghĩa. Máy hiểu là *còn bán được 8 cái*. Thủ kho hiểu là
*trên kệ có 8 cái*.

Kết quả: cửa hàng thu tiền của Bình 10 áo mà trong kho chỉ có 8. Người bán bực: "Phần mềm tính sai!" Bạn mở lại yêu cầu, mở
lại test. Không có gì sai cả.

Bạn xuống kho hỏi. Thủ kho cười:

> Khách xác nhận thì mình chỉ **giữ hàng** thôi: dán tên khách lên 2 cái áo, áo vẫn nằm trên kệ. Lúc **xuất giao**, áo rời kho, mới là **trừ kho**.

Hoá ra là hai việc, ở hai thời điểm. Người bán không đứng trong kho nên gọi chung cả hai là "trừ kho". Bạn viết đúng câu người
bán nói, và câu đó thiếu.

Để ý xem cái gì đã *không* cứu được bạn. Test không cứu được, vì test do chính người hiểu sai viết ra. Kiến trúc cũng không:
Clean, Hexagonal hay Onion chỉ giúp đặt điều đã hiểu vào đúng chỗ. Hiểu sai thì nó đặt cái sai vào đúng chỗ.

(Chương 2 đã nói sẵn cho bạn về ba con số của kho. Ngoài đời, không ai viết sẵn chương 2.)

### Vì sao nó ra đời

Ý "phần mềm phải dựa trên một bức tranh tốt về nghiệp vụ" có từ lâu, ít nhất là từ những năm 1980. Nhưng Martin Fowler nhớ lại
rằng các bức tranh đó thường chỉ nằm trên giấy, vẽ xong hết từ đầu rồi mới viết code. Giấy một đằng, code một nẻo.

Năm 2003, Eric Evans ra cuốn *Domain-Driven Design*. Theo Fowler, đóng góp lớn của Evans là đặt ra một bộ từ vựng để nói về
việc này, và đòi hỏi bức tranh đó phải nằm **trong code**, được sửa dần suốt đời sống của phần mềm.

### Nó là gì

**DDD là cách làm phần mềm lấy nghiệp vụ làm trung tâm: hiểu nghiệp vụ cho đúng, cùng với người làm nghiệp vụ, rồi để code
nói đúng điều đã hiểu.**

*Domain* là lĩnh vực mà phần mềm phục vụ. Ở đây là bán áo quần qua mạng.

Giống người thợ may. Thợ dở hỏi "mặc cỡ nào" rồi cắt. Thợ giỏi hỏi mặc đi đâu, cho thử, sửa, rồi cho thử lại. Cả hai cùng biết
may. Khác nhau ở chỗ hỏi.

Evans tóm DDD lại trong ba ý. Cả phần III và phần IV chỉ là làm cho ba ý này thành việc cụ thể:

| Ý của Evans | Nghĩa ở cửa hàng | Học ở |
|-------------|------------------|-------|
| Tập trung vào phần cốt lõi | Đơn hàng đáng công hơn trang sửa mô tả sản phẩm | Chương 10 |
| Cùng người làm nghiệp vụ khám phá model | Xuống kho hỏi, trước khi viết | Chương 11, rồi phần IV |
| Nói một ngôn ngữ chung, trong một ranh giới rõ ràng | "Giữ hàng" và "trừ kho" là hai từ khác nhau, trong lời nói lẫn trong code | Chương 12, 13, 14 |

Để ý chữ *cùng*. Không phải người nghiệp vụ viết tài liệu rồi bạn đọc. Yêu cầu một dòng ở đầu chương chính là một tài liệu
như thế.

### Đừng nhầm với

| DDD không phải là | Vì sao |
|-------------------|--------|
| Kiến trúc thứ tư, bên cạnh Clean, Hexagonal, Onion | Kiến trúc trả lời *code đặt ở đâu*. DDD trả lời *code nói về cái gì*. Hai câu trả lời dùng chung được |
| Một cấu trúc thư mục | Đặt tên package là `domain` không làm cho ai hiểu thêm về cửa hàng |
| Microservices | Một ứng dụng duy nhất vẫn dùng DDD được. Cả ba bản `with-ddd` của repo đều như vậy |
| Danh sách pattern phải dùng cho đủ | Entity, Aggregate, Repository là đồ nghề. Có đồ nghề mà không hỏi thủ kho thì vẫn ra một con số `quantity` |

Dòng đầu tiên kiểm tra được. Tác giả so thư mục model của `clean/with-ddd` với `onion/with-ddd`:

```bash
diff -r clean/with-ddd/entities/src/main/java/com/example/shop \
        onion/with-ddd/domain-model/src/main/java/com/example/shop && echo "Giống hệt"
```

```text
Giống hệt
```

Hai kiến trúc khác nhau, một model, không lệch một dòng. Model không cần biết nó đang ở trong kiến trúc nào. (Bản Hexagonal
có thêm khuyến mãi và điểm thưởng nên không đem ra so như vậy được.)

### Trước và sau

Trước, code nói bằng tiếng của máy. Có một con số, và người ta trừ nó:

<!-- minh hoạ -->
```java
stock.setQuantity(stock.getQuantity() - 2);
```

Sau, code nói lại đúng hai câu của thủ kho. Khách xác nhận thì giữ hàng:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java -->
```java
    public void reserve(Quantity quantity) {
        // ...
        change(onHand, reserved + quantity.value());
    }
```

Hàng rời kho mới trừ:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java -->
```java
    public void deduct(Quantity quantity) {
        change(onHand - quantity.value(), reserved - quantity.value());
    }
```

`onHand` là tồn thật, tức số trên kệ. `reserved` là đang giữ. Lấy số trước trừ số sau ra khả dụng, tức số còn bán được. Ba
cái tên này bạn đã gặp ở chương 2. Chạy lại tuần vừa rồi:

| Ngày | Chuyện xảy ra | Tồn thật | Đang giữ | Khả dụng |
|------|---------------|---------|----------|--------------|
| Thứ Hai | Nhập 10 áo | 10 | 0 | 10 |
| Thứ Ba | An xác nhận 2 áo: **giữ** | 10 | 2 | 8 |
| Thứ Tư | Thủ kho đếm kệ: khớp, không phải sửa gì | 10 | 2 | 8 |
| Thứ Năm | Xuất giao: **trừ** | 8 | 0 | 8 |
| Thứ Sáu | Bình đặt 10 áo: chỉ còn 8, máy từ chối | 8 | 0 | 8 |

Phần sửa code chỉ vài dòng. Phần khó là biết phải sửa thành như vậy, và phần đó nằm ở câu nói của thủ kho.

Có phải chỉ bản có DDD mới làm được thế này? Không. `InventoryService` của `n-layer` ở chương 3 cũng có `reserve` và
`deduct`, vì tác giả đã biết câu trả lời của thủ kho trước khi viết. Hiểu đúng thì viết kiểu nào cũng đúng được. Khác nhau
là quy tắc nằm *trong* `StockItem` hay nằm ở một service bên ngoài. Đó là chuyện của chương 15.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Hiểu sai lộ ra sớm, lúc còn rẻ | "Trừ kho lúc nào?" là một câu hỏi năm phút. Không hỏi thì mất một tuần lệch sổ và một lần xin lỗi khách |
| Người nghiệp vụ bắt lỗi giúp được | Đọc `reserve`, `deduct` bằng tiếng Việt cho thủ kho nghe thì họ sửa được cho bạn. Đọc `setQuantity` thì không |
| Quy tắc của đơn có một chỗ để ở (nhờ nửa chiến thuật, từ chương 15) | Use case của `clean/without-ddd` tự đọc trạng thái đơn 7 lần để quyết định được làm hay không, và tự đặt trạng thái 5 lần. Ở `clean/with-ddd`, `Order` quyết định, use case chỉ gọi nó bằng những method có tên |

| Mất | Bằng chứng |
|-----|------------|
| Tốn thời gian của người nghiệp vụ, không chỉ của bạn | Thủ kho phải rời việc của họ để nói chuyện với bạn, nhiều lần |
| Code lõi dài hơn | Hai module lõi của bản Clean: 935 dòng code khi không có DDD, 1.010 dòng khi có (không tính dòng trống, chú thích, `import`), thêm khoảng 8% |
| Phải học nhiều | Mười bảy chương của cuốn sách này, từ đây tới chương 25 |
| Dễ làm quá tay | Biến trang nhập tên và giá sản phẩm thành một model cầu kỳ thì chỉ thêm việc |

### Khi nào dùng, khi nào thừa

**Dùng khi** nghiệp vụ có những điều mà người ngoài nghề không đoán ra được, và hiểu sai thì mất tiền.

**Thừa khi** phần mềm chỉ nhập, xem, sửa, xoá. Ở đó không có gì sâu để hiểu, hỏi một buổi là hết.

Mục 4 có thang điểm để bạn chấm dự án của mình. Trước đó cần rõ một từ đã dùng mấy lần mà chưa giải thích kỹ: *model*.

## 2. Model
<!-- khái niệm: Model -->

### Chuyện hỏng

Lần này bạn quyết tâm hiểu thật kỹ. Bạn ngồi với người bán cả buổi chiều, hỏi hết về cái áo thun: chất vải, cân nặng, nhà
cung cấp, ngày may, mã màu, cách giặt. Bạn đưa hết vào class `Product`, 25 trường.

Rồi người bán hỏi: "Áo lên giá thì đơn cũ của An có đổi giá không?" Bạn nhìn 25 trường. Không trường nào trả lời câu đó. Bạn
đã ghi lại *cái áo*, chứ không ghi lại *việc bán áo*.

### Vì sao nó ra đời

Không ai chép được hết đời thật vào máy, mà chép được cũng không dùng nổi. Ngành nào cũng phải chọn: nhà khoa học vẽ hành tinh
thành một chấm, kiến trúc sư làm mô hình nhà không có ống nước. Phần mềm cũng phải chọn, chỉ là nhiều khi ta chọn mà không để ý.

### Nó là gì

**Model là một bức tranh đơn giản hoá của nghiệp vụ, chỉ giữ những điều cần để giải quyết việc trước mắt.** Evans gọi nó là một hệ
thống các ý trừu tượng, mô tả *một số mặt được chọn* của lĩnh vực. Phần quan trọng là chữ *được chọn*.

Giống bản đồ tàu điện. Nó bỏ khoảng cách thật, bỏ đường phố, bẻ thẳng những khúc cong. Nhưng nó giữ đúng thứ tự ga và chỗ đổi
tuyến, vì người đi tàu chỉ hỏi hai điều đó. Bản đồ *đúng* từng mét lại khó dùng hơn.

Cùng một cái áo, mỗi người giữ một phần khác nhau:

```mermaid
flowchart LR
    accTitle: Một cái áo ngoài đời, hai model. Mỗi model chỉ giữ điều nó cần
    A["<b>Cái áo ngoài đời</b><br/>chất vải, màu, cân nặng,<br/>tên, giá, chỗ để, số lượng,<br/>nhà cung cấp..."]
    A --> B["<b>Người bán</b> cần<br/>mã hàng, tên,<br/>giá lúc thêm vào đơn"]
    A --> C["<b>Thủ kho</b> cần<br/>số trên kệ<br/>số đang giữ"]
    classDef doi fill:#ffffff,stroke:#5b6673
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    class A doi
    class B,C loi
```

Muốn biết model có tốt không, đừng hỏi "nó có giống thật không?". Hãy hỏi: "Nó có trả lời được những câu mà người bán hay
hỏi không?"

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Sơ đồ, hình vẽ | Hình vẽ là một cách *trình bày* model. Model còn sống trong lời nói và trong code |
| Các bảng trong database | Bảng là cách *lưu*. Cùng một model lưu được bằng nhiều kiểu bảng |
| `Model` trong Spring MVC | Đó là cái túi đựng dữ liệu đưa ra màn hình |
| Bản sao của đời thật | Model tốt cố ý thiếu. Thiếu đúng chỗ là điểm mạnh của nó |

### Trước và sau

Trước, 25 trường mà không trả lời được câu "đơn cũ có đổi giá không". Sau, với một dòng của đơn hàng, cái áo chỉ còn ba điều:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/ProductSnapshot.java -->
```java
public record ProductSnapshot(Sku sku, String name, Money unitPrice) {}
```

*Snapshot* là ảnh chụp: tên và giá **tại lúc** khách thêm áo vào đơn. Áo lên giá thì ảnh cũ không đổi. Ba trường này trả lời
được câu mà 25 trường kia không trả lời được, và đó chính là quy tắc R6 ở chương 2.

### Model không đúng ngay từ lần đầu

Nhìn lại câu chuyện ở mục 1, model của kho đã đổi một lần:

```mermaid
flowchart LR
    accTitle: Hiểu thêm một chút thì model đổi, code đổi theo
    A["<b>Lần 1</b><br/>một con số:<br/>quantity"] -->|"hỏi thủ kho"| B["<b>Lần 2</b><br/>hai con số:<br/>trên kệ, đang giữ"]
    B -->|"hỏi tiếp"| C["<b>Lần 3?</b><br/>áo bị rách<br/>thì đếm vào đâu?"]
    classDef cu fill:#f3e3e3,stroke:#a05252
    classDef moi fill:#d9efdc,stroke:#2f7d4f
    classDef hoi fill:#fff3d6,stroke:#b8860b
    class A cu
    class B moi
    class C hoi
```

Đây không phải vì lần đầu làm ẩu. Evans viết rằng những model tinh tế hiếm khi dùng được nếu không qua nhiều vòng sửa, có
người nghiệp vụ ngồi cùng. Hiểu thêm thì sửa model, sửa model thì sửa code. Nếu code khó sửa, bạn sẽ ngại hiểu thêm. Đó là
chỗ phần II giúp được phần III: test nhanh và ranh giới rõ làm cho việc sửa model rẻ hơn.

### Được gì, mất gì

- **Được:** ít thứ phải nhớ, và mỗi thứ có lý do để ở đó. Ba trường thay cho 25.
- **Được:** nói chuyện được với người bán. Cả hai nhìn vào cùng một bức tranh nhỏ.
- **Mất:** bỏ nhầm thứ quan trọng thì phải làm lại. Bản một con số `quantity` đã bỏ nhầm đúng chỗ đó.
- **Mất:** một model chỉ hợp với một loại câu hỏi. `ProductSnapshot` không giúp gì cho thủ kho, nên phải có model thứ hai.

### Khi nào dùng, khi nào thừa

Có viết phần mềm là có model, chỉ khác ở chỗ bạn có *chọn* nó hay không. **Đáng chọn kỹ** ở những phần có quy tắc. **Thừa**
ở những phần chỉ cất chữ rồi hiện lại: cứ mỗi ô trên màn hình là một trường.

Vậy phải nói chuyện với người nghiệp vụ, chọn model, viết model thành code. Nhiều việc như thế, làm việc nào trước?

## 3. Hai nửa của DDD

DDD chia làm hai nửa, thường gọi là chiến lược và chiến thuật.

| | Chiến lược (*strategic*) | Chiến thuật (*tactical*) |
|---|--------------------------|--------------------------|
| Câu hỏi | Bài toán gồm những vùng nào, vùng nào đáng công, từ nào nghĩa là gì ở đâu? | Trong một vùng, viết class thế nào để quy tắc không bị phá? |
| Đồ nghề | Subdomain, ngôn ngữ chung, Bounded Context, Context Map | Value Object, Entity, Aggregate, Repository |
| Làm ở đâu | Phần lớn là ngồi nói chuyện, vẽ lên bảng | Phần lớn là viết code |
| Trong sách | Phần III, chương 9 tới 14 | Phần IV, chương 15 tới 25 |

(Chưa cần biết các từ ở hàng "đồ nghề". Mỗi từ có chỗ riêng ở các chương sau.)

Hai nửa nối nhau thế này:

```mermaid
flowchart LR
    accTitle: Chiến lược đi trước, chiến thuật đi sau, và vòng lại khi hiểu thêm
    A["Nói chuyện với<br/>người nghiệp vụ"] --> B["<b>Chiến lược</b><br/>chia vùng, chọn từ"]
    B --> C["<b>Chiến thuật</b><br/>viết class"]
    C -->|"hiểu thêm"| A
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    classDef ngoai fill:#ffffff,stroke:#5b6673
    class B,C loi
    class A ngoai
```

Lập trình viên hay nhảy thẳng vào nửa sau, vì nó có code. Hãy tưởng tượng làm vậy với câu chuyện ở mục 1. Bạn viết một class
`Stock` đúng bài Entity, một class `Quantity` không cho số âm đúng bài Value Object, một interface lưu trữ đúng bài
Repository. Rồi `stock.decrease(quantity)` được gọi lúc khách xác nhận đơn. Đủ pattern, và Bình vẫn bị thu tiền 10 áo.

Nửa sau giúp viết đúng điều đã hiểu. Nửa trước giúp hiểu đúng. Vì vậy sách dạy nửa trước trước, dù nó ít code.

## 4. Dự án của bạn có cần DDD không?

Trước hết, một câu hỏi bắt buộc: **có ai để hỏi không?** Phải có ít nhất một người làm nghiệp vụ chịu nói chuyện với bạn,
đều đặn. Không có người đó thì dừng ở đây. Bạn sẽ có class đẹp cho một nghiệp vụ tự đoán.

Một lưu ý trước khi chấm. Từ phần III, cửa hàng của sách có thêm ba thứ mà bài toán ở chương 2 chưa có: khuyến mãi, điểm
thưởng, và tin báo cho khách. Trong code, chỉ bản `hexagonal/with-ddd` có chúng.

Trả lời tám câu, mỗi câu "có" được 1 điểm:

| # | Câu hỏi | Blog cá nhân | Cửa hàng của sách |
|---|---------|--------------|-------------------|
| 1 | Có quy tắc mà người ngoài nghề không đoán ra được không? | Không | Có: giữ hàng khác trừ kho |
| 2 | Được làm gì có phụ thuộc vào việc đang ở bước nào không? | Không | Có: xuất giao rồi thì không huỷ được |
| 3 | Quy tắc có hay đổi không, ví dụ vài tháng một lần? | Không | Có: khuyến mãi |
| 4 | Làm sai quy tắc thì có mất tiền hoặc mất khách không? | Không | Có: bán thứ không còn |
| 5 | Có từ nào mà hai bộ phận hiểu hai kiểu không? | Không | Có: "trừ kho" |
| 6 | Phần mềm có được sửa tiếp trong vài năm tới không? | Có | Có |
| 7 | Có nhiều người, hoặc nhiều nhóm, cùng sửa không? | Không | Không |
| 8 | Phần này có phải lý do khách chọn bạn, không chọn nơi khác không? | Không | Có, ở đơn hàng và khuyến mãi |
| | **Tổng** | **1** | **7** |

| Điểm | Mức | Làm gì |
|------|-----|--------|
| 0-2 | Chưa cần | Viết thẳng, kiểu Transaction Script ở chương 3 là đủ |
| 3-5 | Dùng một phần | Dùng ngôn ngữ chung khi nói và khi đặt tên. Viết model kỹ cho một hai thứ có quy tắc, phần còn lại viết đơn giản |
| 6-8 | Nên dùng | Cả hai nửa, bắt đầu từ nửa chiến lược |

Thang này do tác giả tự đặt, để có chỗ bắt đầu bàn bạc. Không có nghiên cứu nào đứng sau con số 3 hay số 6. Nếu điểm của bạn
nằm sát mép, hãy tin câu 1 và câu 4 hơn các câu còn lại.

Ở mức giữa, phần rẻ nhất là ngôn ngữ chung: chỉ là gọi đúng tên, không cần class mới nào. Nó cũng là phần đã cứu được câu
chuyện ở mục 1.

Bạn có thấy câu 8 khác các câu kia không? Cửa hàng được điểm, nhưng chỉ *ở đơn hàng và khuyến mãi*. Thử chấm riêng phần nhập
tên và giá sản phẩm thì nó chỉ được 1 hoặc 2 điểm. Cùng một dự án mà mỗi phần một điểm. Vậy câu hỏi đúng không phải là "dự
án này có cần DDD không", mà là "**phần nào** của dự án này cần". Chương 10 trả lời câu đó.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Bắt đầu bằng pattern: "mình tạo Aggregate cho mọi bảng nhé" | Đủ tên gọi, vẫn hiểu sai nghiệp vụ | Bắt đầu bằng một buổi nói chuyện |
| Coi yêu cầu bằng văn bản là sự thật | "Trừ kho" như ở mục 1 | Hỏi người *làm* việc đó mỗi ngày, không chỉ người *viết* yêu cầu |
| Test xanh nên tin là đúng | Test chỉ biết điều người viết nó biết | Đọc tên các ca test cho người nghiệp vụ nghe |
| Nhét cả đời thật vào model | 25 trường, không trả lời được câu nào | Bắt đầu từ các câu hỏi model phải trả lời |
| Vẽ xong model rồi cất đi | Giấy một đằng, code một nẻo | Model nằm trong code. Hiểu thêm thì sửa code |
| Dùng DDD cho cả ứng dụng | Trang nhập liệu cũng thành phức tạp | Chọn phần đáng dùng, chương 10 |

## Bài tập

1. **Chấm điểm.** Chấm dự án bạn đang làm bằng bảng ở mục 4. Rồi chấm lại cho *từng phần* của nó. ("Phần" ở đây là một mảng việc, ví dụ đơn hàng, kho, danh mục.) Phần nào điểm
   cao nhất? Phần nào chỉ được 1 hoặc 2?
2. **Tìm chỗ hổng.** Đây là ba yêu cầu một dòng. Với mỗi câu, viết ra hai câu hỏi bạn sẽ đem đi hỏi, và nói sẽ hỏi ai trong cửa hàng:
   (a) "Khách trả hàng thì cộng lại vào kho." (b) "Đơn trên 500.000đ thì được giảm giá." (c) "Hết hàng thì ẩn sản phẩm."
3. **Bỏ bớt.** Bạn viết phần mềm cho một phòng khám nhỏ. Bệnh nhân có: họ tên, ngày sinh, cân nặng, số điện thoại, tiền sử dị ứng, nghề
   nghiệp, người giới thiệu, địa chỉ. Chọn trường nào cho người *xếp lịch hẹn*? Cho bác sĩ *kê đơn thuốc*? Trường nào không ai cần?

## Tự kiểm tra

1. Trong câu chuyện ở mục 1, vì sao test xanh mà phần mềm vẫn sai?
2. Kể ba ý của Evans về DDD.
3. Vì sao nói DDD không phải là kiến trúc thứ tư?
4. Bản đồ tàu điện bỏ khoảng cách thật. Vì sao như vậy lại là tốt?
5. Một nhóm đã có Entity, Value Object, Repository cho mọi bảng. Họ nói "chúng tôi dùng DDD". Bạn hỏi lại câu gì?

Đáp án: [phụ lục đáp án, chương 9](phu-luc-dap-an.md#chương-9).

## Đọc thêm

- Eric Evans, [DDD Reference](https://www.domainlanguage.com/ddd/reference/), 2015. Bản tóm tắt của chính tác giả, miễn phí. Ba ý ở mục 1 nằm ngay đầu phần I.
- Martin Fowler, [Domain Driven Design](https://martinfowler.com/bliki/DomainDrivenDesign.html), 2020. Một trang, nói DDD góp thêm điều gì so với trước đó.
- Eric Evans, *Domain-Driven Design: Tackling Complexity in the Heart of Software*, Addison-Wesley, 2003. Cuốn gốc. Khó đọc, nên đọc sau khi xong phần IV của sách này.
