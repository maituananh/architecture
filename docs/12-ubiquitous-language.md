# Chương 12: Ubiquitous Language, ngôn ngữ chung

## Mục tiêu

Đọc xong chương này, bạn:
- nói được ngôn ngữ chung là gì, và chỉ ra nó ở chín chỗ khác nhau trong một phần mềm;
- lập được bảng từ cho dự án của mình, có mẫu để chép;
- chọn được từ tiếng Anh cho một từ tiếng Việt, và nói được vì sao chọn;
- nhận ra bảy dấu hiệu cho thấy ngôn ngữ của nhóm đang hỏng;
- đổi được một từ sai trong code từng bước, test cũ vẫn xanh.

Cuối chương 11 bạn có một cuốn sổ đầy từ mới: giữ hàng, thôi giữ, xuất giao, bản chụp. Chương này trả lời câu hỏi còn treo:
những từ đó đi vào code bằng cách nào, và làm sao để sáu tháng sau chúng vẫn còn nguyên nghĩa.

| Câu hỏi | Mục |
|---------|-----|
| Ngôn ngữ chung là gì, nằm ở đâu, được gì, mất gì? | 1 |
| Bảng từ của cửa hàng trông thế nào? | 2 |
| Người bán nói tiếng Việt, code viết tiếng Anh, chọn từ sao? | 3 |
| Làm sao biết ngôn ngữ đang hỏng? | 4 |
| Phát hiện từ sai thì sửa thế nào? | 5 |
| Làm sao giữ cho khỏi trôi? | 6 |
| "Chung" là chung tới đâu? | 7 |

## 1. Ubiquitous Language
<!-- khái niệm: Ubiquitous Language -->

### Chuyện hỏng

Nhóm có thêm hai lập trình viên. Cả hai đọc cùng một câu trong sổ: *khách xác nhận thì giữ hàng*. Mỗi người tự dịch.

Người thứ nhất viết màn hình đặt hàng qua web, đặt tên method là `holdStock`. Người thứ hai viết phần nhân viên nhập đơn qua
điện thoại, đặt tên là `lockStock`. Hai method làm gần như một việc, mỗi cái ghi vào một chỗ riêng.

Một tháng sau, người thứ ba viết phần huỷ đơn. Họ tìm chữ "hold", thấy `releaseHold`, gọi nó, chạy thử với một đơn web:
đúng. Họ không biết có chữ "lock".

An đặt 2 áo qua điện thoại rồi huỷ. Không ai thả 2 áo đó ra. Tuần sau thủ kho gọi: "Trên kệ còn áo mà sao máy cứ bảo hết?"
Mất hai ngày mới tìm ra, vì không ai nghĩ là phải tìm chữ "lock".

Đọc riêng từng method thì không dòng nào sai. Cái hỏng là *một việc* mang *hai tên*, nên không ai biết trong phần mềm đang
có hai bản của việc đó. Cùng một tên thì người thứ ba đã thấy ngay.

### Vì sao nó ra đời

Evans tả một nhóm quen thuộc: người nghiệp vụ nói tiếng nghề của họ, lập trình viên nói tiếng kỹ thuật của mình, còn trong
code là một thứ tiếng thứ ba. Mỗi lần trao đổi là một lần dịch. Dịch thì rơi rụng, và những câu hay nhất nói ra trong cuộc
họp không bao giờ tới được code.

```mermaid
flowchart LR
    accTitle: Trước: ba thứ tiếng, hai lần dịch
    A["<b>Thủ kho nói</b><br/>dán tên lên áo,<br/>áo vẫn trên kệ"] -->|"dịch lần 1"| B["<b>Lập trình viên nghe</b><br/>bớt số lượng đi"] -->|"dịch lần 2"| C["<b>Code ghi</b><br/>decreaseStock"]
    classDef nguoi fill:#fff7c2,stroke:#b7a53a
    classDef may fill:#cfe3fb,stroke:#4a78b0
    class A,B nguoi
    class C may
```

Cách ông đề nghị: đừng dịch nữa. Lấy các từ trong model làm một ngôn ngữ, và cả nhóm dùng đúng ngôn ngữ đó ở mọi nơi. Ông
gọi nó là *ubiquitous language*. *Ubiquitous* nghĩa là có mặt khắp nơi.

Martin Fowler, viết năm 2006, thêm một lý do rất thực tế: ngôn ngữ này phải chặt chẽ, vì phần mềm không chịu được sự mơ hồ.
Người nghe "trừ kho" thì hỏi lại được. Máy thì không.

### Nó là gì

**Ngôn ngữ chung là một bộ từ duy nhất mà cả nhóm dùng khi nói về phần mềm. Mỗi từ chỉ đúng một thứ trong model, và từ đó
xuất hiện y nguyên trong code.**

(Nhóm Việt Nam nói tiếng Việt mà code viết tiếng Anh. Với họ, *y nguyên* nghĩa là qua đúng một cặp từ đã ghi sẵn: "giữ hàng"
luôn là `reserve`, và `reserve` luôn là "giữ hàng". Mục 3 nói kỹ.)

```mermaid
flowchart LR
    accTitle: Sau: một bộ từ, ai cũng dùng, chỗ nào cũng có
    A["Người bán"] --- T
    B["Thủ kho"] --- T
    C["Lập trình viên"] --- T
    T["<b>giữ hàng = reserve</b><br/>đã hứa cho khách,<br/>áo vẫn trên kệ"]
    T --- D["Tài liệu"]
    T --- E["Code và test"]
    T --- F["API và database"]
    classDef nguoi fill:#fff7c2,stroke:#b7a53a
    classDef may fill:#cfe3fb,stroke:#4a78b0
    classDef tu fill:#d9efdc,stroke:#2f7d4f,stroke-width:3px
    class A,B,C nguoi
    class D,E,F may
    class T tu
```

Định nghĩa này có hai nửa, thiếu nửa nào cũng hỏng:

- **Chung:** người bán, thủ kho, lập trình viên dùng cùng một từ. Thiếu nửa này thì phải dịch.
- **Bám vào model:** mỗi từ chỉ vào một class, một method, một trạng thái có thật. Thiếu nửa này thì chỉ là một từ điển đẹp
  mà code không biết tới.

Giống phi công nói chuyện với đài không lưu. Họ chỉ dùng một bộ câu định sẵn, dù ai cũng thừa sức nói khác đi. Không phải vì
họ thích gò bó. Ở độ cao đó, một câu hiểu hai kiểu thì đắt lắm.

### Nó nằm ở đâu?

Nhiều người tưởng ngôn ngữ chung là một file từ điển. Thật ra nó nằm rải ở chín chỗ. Đây là chuyện *giữ hàng*, lần theo từ
miệng thủ kho tới database, tất cả lấy từ `clean/with-ddd`:

| Chỗ | Trông như thế nào |
|-----|-------------------|
| 1. Lời nói | "Dán rồi là hàng giữ, đừng ai lấy" (chương 11, lượt 13) |
| 2. Tài liệu | R9: số *đang giữ* không âm và không vượt tồn thật |
| 3. Tên package | `com.example.shop.inventory.domain` |
| 4. Tên class | `StockItem` |
| 5. Tên method | `reserve`, `release` |
| 6. Tên test | `"D24, R9: Giữ quá số khả dụng thì bị chặn, số liệu không đổi"` |
| 7. Câu báo lỗi | "Sản phẩm AO-THUN cần 3 nhưng chỉ còn 2." |
| 8. API | `{"sku":"AO-THUN","onHand":10,"reserved":2,"available":8}` |
| 9. Cột database | `stock_items.reserved` |

Không hàng nào dùng chữ `hold`, `lock` hay `qty` cho việc này. Muốn tìm hết phần code về giữ hàng, bạn tìm ba chữ `reserve`,
`release`, `deduct` là đủ.

Hàng 7 là chỗ yếu: câu báo lỗi nói "chỉ còn", chưa dùng chữ *khả dụng*. Người đọc vẫn hiểu, nhưng thêm vài câu như vậy thì
ngôn ngữ bắt đầu lỏng.

(Repo có dùng chữ `lock`, nhưng cho một việc khác hẳn: khoá dòng trong database. Hai việc, hai từ.)

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| File từ điển thuật ngữ | File chỉ là *bản ghi* của ngôn ngữ. Từ nào có trong file mà không có trong code thì chưa phải ngôn ngữ chung |
| Quy tắc đặt tên (camelCase, tiền tố...) | Quy tắc nói viết hoa chỗ nào. Ngôn ngữ chung nói *chọn chữ nào* |
| Bắt người nghiệp vụ học tiếng Anh | Họ nói tiếng Việt như cũ. Cái cần là mỗi từ tiếng Việt có đúng một từ trong code, và ngược lại |
| Một ngôn ngữ cho cả công ty | Nó chỉ chung trong một vùng. "Sản phẩm" của kho và của bán hàng vẫn khác nhau. Chương 13 nói tiếp |

### Trước và sau

Cùng một việc: thu được tiền rồi, đơn được xác nhận. Trước, ở `n-layer`:

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
                order.setStatus(OrderStatus.CONFIRMED);
                order.setPaymentReference(paymentReference);
```

Sau, ở `clean/with-ddd`:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/ConfirmOrderInteractor.java -->
```java
                order.confirm(paymentReference);
```

Đọc to cho người bán nghe:

| Code | Đọc thành | Người bán |
|------|-----------|-----------|
| `order.setStatus(CONFIRMED)` | "Đặt trạng thái của đơn thành đã xác nhận" | "Trạng thái là gì?" |
| `order.confirm(paymentReference)` | "Xác nhận đơn, kèm mã thanh toán này" | "Ừ. Mà không có mã thanh toán thì đừng xác nhận nhé" |

Câu thứ hai mời người ta góp ý. Và góp ý đó có ích thật: đơn đã xác nhận mà không giữ mã thanh toán thì lúc huỷ không biết
hoàn khoản tiền nào.

`setStatus` nói **cách làm**. `confirm` nói **ý định**. Người nghiệp vụ chỉ bắt lỗi được cái thứ hai.

`confirm(paymentReference)` còn một lợi nữa: mã thanh toán đi cùng trong một lời gọi, nên khó quên hơn hai dòng `set...` rời
nhau. Nhưng công đó là của *đóng gói* ở chương 4, không phải của ngôn ngữ. Công của ngôn ngữ là câu góp ý ở trên.

### Thử phá

**Thử 1.** Thêm lại một setter vào `Order` của `clean/with-ddd`:

<!-- minh hoạ -->
```java
    public void setStatus(OrderStatus newStatus) {
        status = newStatus;
    }
```

```bash
./gradlew :clean:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'
```

```text
ArchitectureRulesTest > entities_have_no_setters FAILED
    Method <com.example.shop.ordering.domain.Order.setStatus(...)> has name starting with 'set'
```

(Đã rút gọn.) Có một luật ArchUnit canh chỗ này. Nhưng đổi tên thành `updateStatus`, thân method y nguyên, thì mọi luật đều
pass. Máy chỉ so chữ, không hiểu nghĩa.

**Thử 2.** Đi xa hơn: đổi `reserve`, `release`, `deduct` thành `updateQty1`, `updateQty2`, `updateQty3`, ở mọi file Java của
`clean/with-ddd`. Rồi chạy tất cả test:

| | Trước khi đổi tên | Sau khi đổi tên |
|---|------------------|-----------------|
| Trình biên dịch | Im | Im |
| Test của cả project | 113 pass | 113 pass |

Không máy nào kêu, dù người mới vào đọc `inventory.updateQty1(goods)` thì không đoán được nó làm gì. **Ngôn ngữ hỏng thì
chương trình vẫn chạy đúng**, và đó là lý do nó hỏng dần mà không ai hay. Chỉ có người đọc nhận ra được.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Người nghiệp vụ bắt lỗi giúp | Chương 11, lượt 55 và 56: bạn kể lại bằng chữ của họ, thủ kho nghe hiểu nên bổ sung được "giao xong" |
| Tìm được hết mọi chỗ của một việc | Ba chữ `reserve`, `release`, `deduct` ra đủ phần code về giữ hàng. Trong câu chuyện đầu chương, tìm `hold` chỉ ra một nửa |
| Từ sai lộ ra lỗi trong cách hiểu | "Trừ kho" ở chương 9: một từ giấu hai việc |

| Mất | Bằng chứng |
|-----|------------|
| Đổi một từ là sửa nhiều chỗ | Đổi ba từ ở thử 2 động tới 7 file Java. Phần đó IDE làm giúp. Cột database, dữ liệu đã lưu và tài liệu thì không |
| Từ đã ra API thì khó đổi | Đổi `reserved` trong JSON là làm hỏng ứng dụng của người khác |
| Không có máy canh | 113 test không thấy gì. Phải có người đọc, đều đặn |
| Tốn thời gian cãi nhau về chữ | Một buổi chọn giữa `hold` và `reserve` không ra dòng code nào |

### Khi nào dùng, khi nào thừa

**Dùng khi** có nhiều hơn một người, hoặc phần mềm sống lâu hơn trí nhớ của bạn. Đây là phần rẻ nhất của DDD: không cần thêm
class nào, dùng được cả ở `n-layer`.

**Thừa khi** code không nói về nghiệp vụ: phần nén ảnh, phần đọc file cấu hình. Ở đó chữ kỹ thuật mới là chữ đúng.

## 2. Bảng từ của cửa hàng

Mỗi vùng một bảng, mỗi bảng bốn cột. Cột hay bị bỏ nhất lại đáng giá nhất: *không phải là gì*.

Từ có dấu * là do lập trình viên đề nghị, vì người ở cửa hàng chưa có chữ nào cho thứ đó. Thủ kho không nói "khả dụng", họ
nói "bán được 8 thôi". Đề nghị được, miễn là họ nghe hiểu và chịu dùng.

### Vùng bán hàng (package `ordering`)

| Cả nhóm gọi là | Trong code | Nghĩa | Không phải là |
|----------------------|------------|-------|---------------|
| Đơn hàng | `Order` | Một lần mua, từ lúc chọn tới lúc nhận | Giỏ hàng chung cho nhiều lần mua |
| Đơn nháp | `DRAFT` | Đơn còn thêm bớt được | Đơn hỏng |
| Dòng * | `OrderLine` | Một món và số lượng trong đơn | Từng cái áo riêng lẻ |
| Bản chụp sản phẩm * | `ProductSnapshot` | Tên và giá lúc thêm vào đơn | Giá đang bán hôm nay |
| Thêm vào đơn | `addLine` | Thêm món mới, hoặc cộng dồn món đã có | Giữ hàng |
| Xác nhận | `ConfirmOrder...` | Lời yêu cầu của khách, có thể không thành | Đơn đã xác nhận |
| Đơn đã xác nhận | `CONFIRMED` | Đã giữ hàng *và* đã thu tiền | Khách vừa bấm nút |
| Bị từ chối | `Declined` | Cổng thanh toán trả lời: không | Cổng thanh toán im lặng |
| Không trả lời | `PaymentUnavailableException` | Cổng im lặng, không biết đã thu được hay chưa | Thẻ bị từ chối |
| Xuất giao | `ship` | Đơn được trao cho bên vận chuyển | Khách đã nhận |
| Giao xong | `deliver` | Khách đã nhận | Xuất giao |
| Huỷ | `cancel` | Đơn dừng lại, vẫn còn trong sổ | Xoá đơn |

### Vùng kho (package `inventory`)

| Cả nhóm gọi là | Trong code | Nghĩa | Không phải là |
|----------------------|------------|-------|---------------|
| Sản phẩm | `Product` | Một mẫu áo đang bán: tên, giá hôm nay | Bản chụp trong đơn |
| Mã hàng * | `Sku` | Mã riêng, dùng một lần duy nhất | Tên sản phẩm |
| Ngừng bán | `discontinued` | Không thêm vào đơn mới được nữa | Xoá, hay hết hàng |
| Tồn kho của một mặt hàng | `StockItem` | Hai con số: tồn thật và đang giữ | Từng cái áo |
| Nhập kho | `receive` | Hàng về, tồn thật tăng | Khách trả hàng |
| Tồn thật * | `onHand` | Số đếm được trên kệ | Số còn bán được |
| Đang giữ | `reserved` | Số đã hứa cho khách, vẫn trên kệ | Số đã xuất |
| Khả dụng * | `available` | Tồn thật trừ đang giữ | Số trên kệ |
| Giữ hàng | `reserve` | Đang giữ tăng, tồn thật đứng yên | Trừ kho |
| Thôi giữ | `release` | Đang giữ giảm, tồn thật đứng yên | Nhập kho |
| Trừ kho | `deduct` | Hàng rời kho: tồn thật và đang giữ cùng giảm | Giữ hàng |

Hai mươi ba từ, và mọi tên ở cột hai đều tìm thấy trong `clean/with-ddd`. Khoảng một nửa cột cuối là lỗi có thật, đã xảy ra
hoặc suýt xảy ra ở chương 9 và 11.

Hai cặp dễ lẫn:

- **Xác nhận** và **đơn đã xác nhận**. Cái đầu là *lệnh*, tờ giấy xanh ở chương 11. Cái sau là *sự kiện*, tờ giấy cam. Khách
  xác nhận mà thẻ bị từ chối thì có cái đầu, không có cái sau. Chữ "đã" làm nên khác biệt, nên đừng bỏ nó.
- **Xuất giao** và **trừ kho**. Ngoài đời là một chuyện. Bán hàng ghi về *đơn*: đơn đã đi. Kho ghi về *số lượng*: bớt 2 cái.
  Mỗi vùng một chữ.

### Mẫu trống để chép

Chép về, để ngay trong repo, cạnh code. Có thêm một cột thứ năm:

```text
Vùng: ....................

| Nhóm gọi là  | Trong code | Nghĩa | Không phải là | Nghe từ ai, ngày nào |
|--------------|------------|-------|---------------|----------------------|
|              |            |       |               |                      |
```

Cột "nghe từ ai" để khi có người cãi thì biết quay lại hỏi ai. Bắt đầu bằng mười từ, đừng bắt đầu bằng một trăm.

## 3. Nói tiếng Việt, viết tiếng Anh

Sách tiếng Anh ít nói tới chuyện này, vì ở đó người bán và code cùng một thứ tiếng. Nhóm Việt Nam luôn có thêm một lần
dịch. Không tránh được, nhưng có thể **dịch đúng một lần, rồi ghi lại**.

"Giữ hàng" dịch là gì? Có ba ứng viên:

| | `hold` | `lock` | `reserve` |
|---|--------|--------|-----------|
| Phần mềm kho thường dùng chữ này? | Có khi | Hiếm | Có, cùng bộ với *on hand*, *available* |
| Đã mang nghĩa kỹ thuật khác chưa? | Chưa | **Rồi:** khoá dòng trong database | Chưa |
| Có từ ngược lại tự nhiên không? | *release* | *unlock* | *release* |
| Kết luận | Dùng được | Loại | **Chọn** |

Ba câu hỏi đó dùng được cho mọi từ. Câu đầu tra ở đâu? Mở tài liệu API của một phần mềm bán hàng hay phần mềm kho có sẵn,
xem họ đặt tên thế nào. `hold` không sai. Nếu nhóm đã lỡ dùng `hold` ở mọi nơi thì cứ giữ `hold`. Sai là dùng cả hai.

Vài cặp người Việt hay lẫn khi dịch:

| Tiếng Việt | Dễ dịch thành | Nên tách |
|------------|---------------|----------|
| giao | `deliver` cho cả hai | `ship`: hàng rời kho. `deliver`: khách đã nhận |
| huỷ, xoá, ngừng | `delete` cho cả ba | `cancel` đơn, `delete` dữ liệu, `discontinue` sản phẩm |
| trả | `return` cho cả hai | `refund`: trả tiền. `return`: trả hàng |
| kiểm tra | `check` cho mọi thứ | `ensure...` nếu sai thì báo lỗi. `is...` nếu chỉ trả lời có hay không |

(Ngừng bán một sản phẩm trong repo là `DELETE /api/products/{sku}`. Không phải vì ngừng bán là xoá, mà vì HTTP chỉ có vài
động từ cho sẵn. Vào tới bên trong, nó thành `discontinue` ngay.)

### Sao không viết code bằng tiếng Việt luôn?

Java cho phép. Method `giữHàng()` dịch được, chạy được. Nhưng có hai cái bẫy.

**Không dấu thì mất nghĩa.** `ban` là *bán*, *bàn* hay *bạn*? `kho` là *kho*, *khó* hay *khô*?

**Có dấu thì vướng công cụ.** Cùng một chữ "ữ", máy tính lưu được theo hai cách: một ký tự liền, hoặc chữ "u" kèm các dấu
rời. Mắt không phân biệt được. Tác giả viết method theo cách thứ nhất và gọi nó theo cách thứ hai (chỉ cần xem, khỏi gõ lại):

<!-- minh hoạ -->
```java
class Kho {
    void giữHàng() {}
    void xacNhan() { giữHàng(); }
}
```

```bash
javac Kho.java
```

```text
Kho.java:3: error: cannot find symbol
    void xacNhan() { giữHàng(); }
                     ^
  symbol:   method giữHàng()
  location: class Kho
```

Trình biên dịch bảo không có `giữHàng()`, ngay bên cạnh một method tên `giữHàng()`. Chuyện này xảy ra thật khi hai người gõ
trên hai loại máy khác nhau.

Vẫn có lúc nên giữ nguyên tiếng Việt: những từ chỉ Việt Nam mới có, như một loại hoá đơn hay một mẫu tờ khai. Dịch gượng thì
chẳng ai tra ngược lại được. Khi đó viết không dấu, và ghi có dấu vào bảng từ.

### Ba cách đã cân nhắc

**Cách 1. Tên theo kỹ thuật:** `updateStatus`, `processOrder`. Repo không chọn.
- **Được:** nghĩ ra ngay, không phải hỏi ai.
- **Mất:** phải dịch mỗi lần nói chuyện.

**Cách 2. Tên bằng tiếng Việt:** `giuHang`. Repo không chọn.
- **Được:** không phải dịch sang tiếng Anh.
- **Mất:** bỏ dấu thì nhập nhằng, giữ dấu thì vướng công cụ.

**Cách 3. Tên tiếng Anh, mỗi từ khớp đúng một từ tiếng Việt trong bảng.** Repo chọn cách này.
- **Được:** hợp với Java, và vẫn tra ngược được về lời nói.
- **Mất:** phải giữ gìn một bảng từ.

## 4. Bảy dấu hiệu ngôn ngữ đang hỏng

| # | Dấu hiệu | Ví dụ |
|---|----------|-------|
| 1 | Phải dịch trong đầu khi nói chuyện | "Giữ hàng... à, là cái `updateQty`" |
| 2 | Một từ, hai nghĩa | "Trừ kho" ở chương 9 |
| 3 | Hai từ, một nghĩa | `holdStock` và `lockStock` |
| 4 | Từ kỹ thuật lọt vào lời nghiệp vụ | "Chị ơi, đơn này đang `status = 2`" |
| 5 | Tên chung chung | `OrderManager`, `StockData`, `processInfo` |
| 6 | Người bán nghe mà nhíu mày | Họ gật cho qua, rồi về dùng từ của họ |
| 7 | Tài liệu nói một đằng, code một nẻo | Tài liệu ghi "giữ hàng", code là `decreaseStock` |

Repo này có dính không? Có. Hãy lần theo chuyện *thẻ bị từ chối* trong `clean/with-ddd`:

| Chỗ | Chữ |
|-----|-----|
| Cổng thanh toán trả về | `Declined` |
| Mã lỗi gửi cho khách | `PAYMENT_DECLINED` |
| Cột database | `decline_reason` |
| Trạng thái của đơn | `PAYMENT_FAILED` |
| Method của đơn | `markPaymentFailed` |

Ba chỗ nói *declined*, hai chỗ nói *failed*. Đó là dấu hiệu số 3. Tệ hơn, *failed* còn nghe như "cổng bị hỏng", là chuyện
hoàn toàn khác. Ai mới vào đọc `PAYMENT_FAILED` cũng dễ hiểu nhầm, và không test nào báo. Nếu làm lại, tác giả sẽ đặt là
`PAYMENT_DECLINED`. Giờ thì chữ đó đã nằm trong JSON của API, và trong cột `status` của mọi đơn đã lưu. Đổi nó là phải báo
trước cho người gọi API, và sửa cả dữ liệu cũ. Bài học: từ nào sắp đi ra ngoài API thì soi kỹ trước.

### Cách thử nhanh nhất: đọc to

Evans khuyên kể các tình huống thành lời, bằng đúng các từ trong model. Thử với phần xác nhận đơn, đọc y theo tên trong code:

> Kho *giữ* các món. Cổng *thu* tổng tiền của đơn. Nếu *được chấp nhận*, đơn *xác nhận* với mã thanh toán. Nếu *bị từ chối*, kho *thôi giữ*, đơn *đánh dấu là thanh toán hỏng*.

Đọc tới chữ cuối thì vấp. Mấy câu trước trôi, câu cuối gượng: bị từ chối thì là bị từ chối, sao lại "hỏng"? Tai nghe ra đúng
chỗ mà 113 test bỏ qua. (Tác giả đã bỏ bớt lời gọi đầu tiên, `ensureCanBeConfirmed`. Đọc to nó lên thử xem: nó cũng gượng.)

## 5. Từ đổi thì model đổi

Phát hiện một từ sai thì sao? Evans viết một câu ngắn: thay đổi trong ngôn ngữ *là* thay đổi trong model. Tức là không chỉ
sửa tên cho đẹp.

Lấy lại chuyện ở chương 9, thu nhỏ còn hai class. `Stock` là kho, có một con số. `Shop` là nơi khách bấm nút:

<!-- minh hoạ -->
```java
class Stock {
    private long quantity;

    void receive(long n) { quantity += n; }
    void decreaseStock(long n) { quantity -= n; }
    long available() { return quantity; }
    long onHand() { return quantity; }
}

class Shop {
    private final Stock stock;

    Shop(Stock stock) { this.stock = stock; }

    void confirm(long n) { stock.decreaseStock(n); }
    void ship(long n) {}
}
```

Đã có một test, và nó xanh:

<!-- minh hoạ -->
```java
    @Test
    void confirmingLeavesFewerToSell() {
        stock.receive(10);
        shop.confirm(2);
        assertThat(stock.available()).isEqualTo(8);
    }
```

Thủ kho vừa cho biết chữ "trừ kho" của người bán đang gom hai việc. Đừng viết lại hết một lần. Đi từng bước nhỏ, sau mỗi
bước chạy test.

**Bước 0. Viết câu của thủ kho thành test.** Chạy, thấy nó đỏ. Đỏ là đúng: code chưa hiểu câu đó.

<!-- minh hoạ -->
```java
    @Test
    void goodsStayOnTheShelfUntilShipped() {
        stock.receive(10);
        shop.confirm(2);
        assertThat(stock.onHand()).isEqualTo(10);
        shop.ship(2);
        assertThat(stock.onHand()).isEqualTo(8);
    }
```

**Bước 1. Chỉ đổi tên.** Lúc khách xác nhận, việc thật sự xảy ra ở kho là *giữ*. Đổi `decreaseStock` thành `reserve`, thân
method chưa động tới. IDE làm giúp trong một giây.

**Bước 2. Tên mới làm lộ chỗ sai.** Method tên là *giữ* mà lại trừ con số trên kệ? Đọc lên là thấy ngượng. Tách con số làm hai:

<!-- minh hoạ -->
```java
class Stock {
    private long onHand;
    private long reserved;

    void receive(long n) { onHand += n; }
    void reserve(long n) { reserved += n; }
    long available() { return onHand - reserved; }
    long onHand() { return onHand; }
}
```

**Bước 3. Thêm từ còn thiếu.** Lúc xuất giao, `Shop.ship` chưa bảo kho làm gì cả. Đây mới là *trừ kho* thật. Thêm `deduct`
vào `Stock`, rồi gọi nó trong `ship`:

<!-- minh hoạ -->
```java
    // trong Stock
    void deduct(long n) { onHand -= n; reserved -= n; }

    // trong Shop
    void ship(long n) { stock.deduct(n); }
```

Tác giả chạy đúng bốn trạng thái đó:

| Sau bước | Test cũ: chỉ còn bán được 8 | Test mới: câu của thủ kho |
|----------|--------------------------------------------|---------------------------|
| 0 | Xanh | Đỏ: kệ phải còn 10, máy ghi 8 |
| 1 | Xanh | Đỏ: y như trên |
| 2 | Xanh | Đỏ ở chỗ khác: xuất giao rồi mà kệ vẫn ghi 10 |
| 3 | Xanh | **Xanh** |

```mermaid
flowchart LR
    accTitle: Một từ giấu hai việc. Kho có 10 áo, An mua 2
    A["<b>trừ kho</b>,<br/>chữ dùng lẫn<br/>decreaseStock"] --> B["<b>giữ hàng</b>, lúc xác nhận<br/>reserve<br/>trên kệ 10, đang giữ 2"]
    A --> C["<b>trừ kho</b> thật, lúc xuất giao<br/>deduct<br/>trên kệ 8, đang giữ 0"]
    B -.->|"vài ngày sau"| C
    classDef sai fill:#f9c6d3,stroke:#b5476a
    classDef dung fill:#d9efdc,stroke:#2f7d4f
    class A sai
    class B,C dung
```

Test cũ không đỏ lần nào. Vậy là suốt quá trình, thứ đang chạy được vẫn chạy được. Và để ý bước 2: *cái tên đúng* chỉ cho
bạn chỗ code sai. Nếu cứ giữ chữ `decreaseStock` thì phép trừ trông rất hợp lý.

## 6. Giữ cho khỏi trôi

Ngôn ngữ không hỏng trong một ngày. Nó trôi: hôm nay thêm một chữ `hold` cho nhanh, tháng sau thêm một `updateStatus`. Ba
cách giữ, từ dựa vào người tới dựa vào máy:

**Bảng từ nằm trong repo.** Cùng chỗ với code, sửa cùng một commit với code. Nằm ở một trang wiki riêng thì ba tháng sau là sai.
- **Được:** người mới có chỗ tra ngay ngày đầu.
- **Mất:** không ai tự nhớ mà cập nhật. Phải có người nhắc.

**Một câu hỏi khi review code.** Gặp tên mới thì hỏi: "Người bán có nói chữ này không? Có trong bảng chưa?"
- **Được:** bắt được đúng thứ mà 113 test bỏ qua.
- **Mất:** phụ thuộc vào người review, và dễ thành soi mói nếu hỏi cả tên biến trong vòng lặp. Chỉ hỏi với tên mà người
  ngoài class nhìn thấy.

**Một luật ArchUnit.** Đây là luật mà thử 1 đã chạm phải:

<!-- trích: clean/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java -->
```java
    @ArchTest
    static final ArchRule entities_have_no_setters =
            noMethods()
                    .that()
                    .areDeclaredInClassesThat()
                    .resideInAnyPackage(ENTITIES)
                    .should()
                    .haveNameStartingWith("set");
```

- **Được:** không quên, không nể ai. Setter nào lọt vào model là build đỏ.
- **Mất:** chỉ so chữ. `updateStatus` đi qua được, và `processStep3` cũng vậy.

Ba cách này không thay nhau được. Máy canh phần dễ, người canh phần khó.

**Gặp một từ mới thì làm gì?** Hỏi lại cho ra nghĩa trước đã. Trùng với một từ đang có thì thống nhất dùng một từ. Là một
thứ thật sự mới thì thêm một dòng vào bảng, rồi mới viết code.

## 7. Chung tới đâu?

Nhìn lại hai bảng ở mục 2. Hỏi "chiếc áo này là gì?", vùng bán hàng đáp `ProductSnapshot`: tên và giá lúc khách chọn. Vùng
kho đáp `StockItem`: 10 cái trên kệ, đang giữ 2. Cùng một chữ "sản phẩm", hai nghĩa. Đó chẳng phải là dấu hiệu số 2 sao?

Không, vì hai nghĩa đó ở **hai vùng khác nhau**. Ngôn ngữ chung chỉ cần chung *bên trong một vùng*. Ép cả công ty dùng một
nghĩa duy nhất thì sẽ ra một class `Product` 40 trường mà ai cũng sợ sửa.

Nhưng *trong một vùng* mà một chữ có hai nghĩa thì phải lo. Soi kỹ bảng của vùng kho, bạn sẽ thấy ngay một chỗ: `Product` có
*giá*, trong khi ở lượt 26 thủ kho nói "giá thì mình không quan tâm". Vậy `Product` làm gì trong vùng kho? Câu hỏi đó đúng,
và repo có lý do, cùng với cái giá của nó.

Vùng nằm ở đâu, ai vẽ đường ranh, vẽ sai thì sao? Đó là chương 13. Mọi thứ còn lại của DDD, từ ngôn ngữ tới từng class, đều
chỉ đúng *bên trong* đường ranh đó.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Viết từ điển 200 từ rồi mới viết code | Không ai đọc, và sai ngay tuần đầu | Bắt đầu từ mười từ, thêm khi cần |
| Mỗi người tự dịch một kiểu | `hold` và `lock` cho cùng một việc | Dịch một lần, ghi vào bảng |
| Sửa lời người nghiệp vụ cho "đúng thuật ngữ" | Họ nói theo cho xong, rồi thôi không góp ý nữa | Bạn đổi theo họ. Chỉ đề nghị đổi khi một từ có hai nghĩa |
| Chỉ đổi tên, không hỏi vì sao tên sai | `reserve` mà vẫn trừ tồn thật | Từ sai là dấu hiệu model sai. Đi tiếp bước 2, bước 3 |
| Tin rằng có luật cấm setter là đủ | `updateStatus` lọt qua | Đọc to, và hỏi khi review |
| Đổi luôn tên trong JSON cho đồng bộ | Ứng dụng của người khác hỏng | Đổi bên trong trước. Tên ngoài API đổi có báo trước, hoặc để adapter dịch |

## Bài tập

1. **Lập bảng.** Chọn một phần của dự án bạn đang làm; chưa có dự án thì lấy việc đặt lịch ở phòng khám. Viết mười từ vào
   mẫu trống ở mục 2. Từ nào bạn không điền được cột "không phải là"? Từ nào chưa ai ngoài nhóm lập trình từng nói?
2. **Đặt tên.** Cửa hàng sắp có tính năng *trả hàng*. Người bán nói: "Khách *xin trả*, mình *đồng ý* hoặc *không nhận*, áo
   *về tới kho* thì thủ kho *kiểm lại*, rồi mình *trả tiền*." Đặt tên tiếng Anh cho sáu chỗ in nghiêng, dùng câu hỏi thứ hai
   và thứ ba ở mục 3. Tìm trong `clean/with-ddd` xem chữ bạn chọn đã có ai dùng chưa.
3. **Soi repo.** Bảng từ gọi việc của `release` là *thôi giữ*. Mở
   [InventoryApi](../clean/with-ddd/use-cases/src/main/java/com/example/shop/inventory/api/InventoryApi.java) và
   [OrderUseCaseTest](../clean/with-ddd/use-cases/src/test/java/com/example/shop/ordering/OrderUseCaseTest.java), đọc chú
   thích và `@DisplayName`. Ở đó việc này được gọi là gì? Khi có tính năng ở bài 2 thì chữ đó gây chuyện gì?
4. **Chặn đường vòng.** Làm lại thử 1, rồi đổi tên thành `updateStatus` và thấy luật pass. Viết thêm một luật cấm cả ba kiểu
   tên bắt đầu bằng `set`, `update`, `change`. Dùng `haveNameMatching("...")`, nó nhận một biểu thức chính quy (regex). Coi
   chừng: `StockItem` có một method `private` tên đúng một chữ `change`, và nó hợp lệ. Nhớ dòng `@ArchTest`; thiếu nó thì
   luật không bao giờ chạy mà bạn tưởng là pass. Xong thì `git restore clean`.
5. **Đổi từ từng bước.** Chép hai class và hai test ở mục 5 ra một project trống, tự đi lại bốn bước, chạy test sau mỗi
   bước. Rồi thêm từ *thôi giữ*: viết test trước, đặt tên, viết thân method.

## Tự kiểm tra

1. Ngôn ngữ chung gồm hai nửa nào? Thiếu mỗi nửa thì ra cái gì?
2. Vì sao `confirm(paymentReference)` tốt hơn `setStatus(CONFIRMED)`? Kể hai lý do.
3. Đổi `reserve` thành `updateQty1` mà mọi test vẫn pass. Điều đó nói gì về test, và về ngôn ngữ?
4. Một từ có hai nghĩa thì có phải lúc nào cũng là lỗi không?
5. Người bán bảo "đơn này bị treo". Trong code không có chữ nào như vậy. Bạn làm gì?

Đáp án: [phụ lục đáp án, chương 12](phu-luc-dap-an.md#chương-12).

## Đọc thêm

- Cùng chỗ này ở ba bản `with-ddd`: `Order` ([Clean](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java), [Hexagonal](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Order.java), [Onion](../onion/with-ddd/domain-model/src/main/java/com/example/shop/ordering/domain/Order.java)); `StockItem` ([Clean](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java), [Hexagonal](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/inventory/domain/StockItem.java), [Onion](../onion/with-ddd/domain-model/src/main/java/com/example/shop/inventory/domain/StockItem.java)).
- Eric Evans, [DDD Reference](https://www.domainlanguage.com/ddd/reference/), 2015, mục Ubiquitous Language. Hai trang, đọc
  được ngay.
- Martin Fowler, [UbiquitousLanguage](https://martinfowler.com/bliki/UbiquitousLanguage.html), 2006. Nửa trang.
