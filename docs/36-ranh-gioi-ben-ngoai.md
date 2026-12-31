# Chương 36: Ranh giới với bên ngoài

## Mục tiêu

Đọc xong chương này, bạn:
- đọc được trọn một lớp chống nhiễm, và nói được ba quyết định nằm trong đó;
- viết được một đường đọc riêng cho báo cáo, và biết cái giá của nó nằm ở đâu;
- kể được những thứ sẽ gãy nếu tách kho thành ứng dụng riêng, và những dấu hiệu cho thấy còn sớm.

| Câu hỏi | Mục |
|---------|-----|
| Hệ thống ngoài nói tiếng khó chịu thì dịch ở đâu? | 1 |
| Báo cáo cần dữ liệu của hai vùng thì lấy kiểu gì? | 2 |
| Khi nào tách một vùng ra xa hơn? | 3 |

Chương này có ba câu chuyện, đều ở bản [hexagonal/with-ddd/](../hexagonal/with-ddd/): cửa hàng nối với một cổng thanh toán cũ
tên LegacyPay; chủ cửa hàng muốn báo cáo bán hàng; và cửa hàng lớn dần.

```mermaid
flowchart LR
    accTitle: Ba chỗ lõi chạm ra ngoài ranh giới
    L["LegacyPay"] <--> A["Lớp chống nhiễm"]
    A <--> C["Bán hàng, kho"]
    C --> DB[("Database")]
    DB --> R["Báo cáo<br/>đọc thẳng"]
    classDef core fill:#d9efdc,stroke:#2f7d4f
    class C core
```

## 1. Lớp chống nhiễm, đọc từng dòng

[Chương 14](14-context-map.md#5-hệ-thống-ngoài-theo-hay-dịch) đã đặt tên **Anticorruption Layer** (lớp chống nhiễm): lớp dịch
giữ cho từ của hệ thống khác không lọt vào model của mình. Ở đó chỉ so hậu quả. Ở đây đọc code.

LegacyPay đòi số tiền là chuỗi có hai số sau dấu chấm, và trả về mã hai chữ số:

<!-- trích: hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/legacy/LegacyPayRequest.java -->
```java
record LegacyPayRequest(String merchRef, String amt, String cardTkn) {}
```

<!-- trích: hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/legacy/LegacyPayResponse.java -->
```java
record LegacyPayResponse(String rspCd, String trxNo) {}
```

Lõi thì chỉ biết `PaymentPort`: đưa `Money`, nhận "thu được" hoặc "bị từ chối". Đứng giữa là lớp dịch:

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

Ba quyết định đáng để ý, cả ba đều là việc nghiệp vụ, không phải đổi định dạng:

- **Mã nào là "từ chối".** Chỉ `51`. Đơn khi đó sang `PAYMENT_FAILED`, hàng được nhả (R11).
- **Mã lạ nghĩa là gì.** Không biết tiền đã thu hay chưa. Ném `PaymentUnavailableException`, mọi thứ rollback, khách gửi lại
  cùng Idempotency-Key.
- **Nói với khách bằng lời nào.** Câu "Thẻ bị từ chối." là của cửa hàng, không phải mã của họ.

Phần còn lại là một adapter mỏng:

<!-- trích: hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/legacy/LegacyPaymentAdapter.java -->
```java
    @Override
    public ChargeResult charge(String idempotencyKey, Money amount, String paymentToken) {
        LegacyPayRequest request = translator.toRequest(idempotencyKey, amount, paymentToken);
        return translator.toChargeResult(legacyPay.doTrx(request));
    }
```

`legacyPay` ở đây là một class giả lập, đóng vai hệ thống bên ngoài không sửa được.

### Nếu theo luôn

*Conformist* là dùng luôn từ của họ. Khi đó `PaymentPort` trả thẳng mã:

<!-- minh hoạ -->
```java
LegacyPayResponse response = payment.charge(key, amountText, token);
if (response.rspCd().equals("00")) {
    order.confirm(response.trxNo());
} else if (response.rspCd().equals("51")) {
    // ... nhả hàng, đánh dấu bị từ chối
} else {
    throw new PaymentUnavailableException("mã " + response.rspCd());
}
```

Những nơi phải biết `00`, `51` và dạng số tiền: interface `PaymentPort`, `ConfirmOrderService`, `CancelOrderService` (hoàn
tiền cũng trả mã), cổng giả dùng khi test (phải trả đúng `"00"`), và test của các use case đó. Đổi sang cổng khác là sửa cả
danh sách.

### Chọn cổng bằng cấu hình

`shop.payment.provider` quyết adapter nào được tạo. Cổng giả khai `matchIfMissing = true`: thiếu cấu hình thì nó được dùng. Vì
vậy `LegacyPaymentApiTest` chạy toàn bộ contract test với `legacy`, và có thêm một test kiểm rằng adapter đang chạy đúng là
`LegacyPaymentAdapter`. Không có test đó, gõ sai tên cấu hình thì ứng dụng lặng lẽ dùng cổng giả và mọi thứ vẫn xanh.

### Thử phá

**Dùng từ của họ ở ngoài.** Thêm vào cuối class `FakePaymentAdapter`, nằm ở package cha, một trường
`com.example.shop.adapter.payment.legacy.LegacyPayResponse leak;` rồi:

```bash
./gradlew :hexagonal:with-ddd:adapter-out-payment:compileJava
```

```text
error: LegacyPayResponse is not public in com.example.shop.adapter.payment.legacy; cannot be accessed from outside package
BUILD FAILED
```

(Đã bỏ đường dẫn ở đầu dòng lỗi.) Ai đó "sửa" bằng cách thêm `public` vào record thì compile được, và luật kiến trúc chặn tiếp:

```bash
./gradlew :hexagonal:with-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'
```

```text
ArchitectureRulesTest > legacy_pay_words_stay_in_their_package FAILED
    java.lang.AssertionError: Architecture Violation [Priority: MEDIUM] - Rule 'classes that reside in a package 'com.example.shop.adapter.payment.legacy..' should only have dependent classes that reside in a package 'com.example.shop.adapter.payment.legacy..'' was violated (1 times):
    Field <com.example.shop.adapter.payment.FakePaymentAdapter.leak> has type <com.example.shop.adapter.payment.legacy.LegacyPayResponse> in (FakePaymentAdapter.java:0)
14 tests completed, 1 failed
```

**Đoán mã lạ là bị từ chối.** Đổi nhánh `default` của `toChargeResult` thành
`new ChargeResult.Declined("Thẻ bị từ chối.")`, rồi chạy `./gradlew -p hexagonal/with-ddd check --continue`: một test của lớp
dịch đỏ, và hai contract test đỏ khi chạy với cổng LegacyPay (C9, E2: chờ 502, nhận 402). Khi chạy với cổng giả thì vẫn xanh,
vì cổng giả không đi qua lớp này. Nhớ hoàn lại.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Lõi không biết `51` là gì | `ConfirmOrderService` chỉ thấy `Declined` |
| Đổi cổng không sửa use case | Một dòng cấu hình, contract test vẫn xanh |
| Chỗ diễn giải nằm một nơi | `toChargeResult` |

| Mất | Ví dụ |
|-----|-------|
| Thêm class phải viết và test | Adapter, lớp dịch, hai record, test riêng |
| Phải sửa mỗi khi họ đổi | Họ thêm mã mới thì lớp dịch phải quyết nó nghĩa là gì |
| Chi tiết của họ bị giấu | Lõi nhận lý do dưới dạng một câu chữ; muốn làm khác đi theo lý do thì phải thêm vào từ của mình |

## 2. Read Model
<!-- khái niệm: Read Model -->

### Chuyện hỏng

Chủ cửa hàng hỏi: trong tuần này mỗi mặt hàng bán được bao nhiêu cái, được bao nhiêu tiền, trong kho còn mấy? Số bán nằm ở vùng
bán hàng, tên và tồn nằm ở vùng kho. Đi qua repository thì phải nạp mọi đơn kèm mọi dòng, rồi nạp từng `StockItem`, chỉ để
cộng vài con số.

### Vì sao nó ra đời

Model được dựng để **giữ luật khi ghi**. Câu hỏi để xem không có luật nào phải giữ, mà lại cần dữ liệu cắt ngang nhiều aggregate.
Ép nó đi qua model thì model phải mọc thêm method chỉ để phục vụ màn hình.

### Nó là gì

**Read Model là dữ liệu được nặn đúng theo câu hỏi của người xem, đọc mà không đi qua aggregate.**

Ngoài đời: bảng doanh thu cuối ngày dán ở tường. Nó được chép từ sổ sách ra, đúng những cột người xem cần; không ai bán hàng
bằng bảng đó.

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/reporting/application/view/SalesReportRow.java -->
```java
public record SalesReportRow(
        String sku, String name, long quantitySold, long revenue, long onHand) {}
```

Repo lấy nó bằng một câu SQL:

<!-- trích: hexagonal/with-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/reporting/JpaSalesReportQuery.java -->
```java
            select l.sku,
                   p.name,
                   cast(sum(l.quantity) as bigint),
                   cast(sum(l.unit_price * l.quantity) as bigint),
                   s.on_hand
            from ordering.orders o
            join ordering.order_lines l on l.order_number = o.order_number
            join inventory.products p on p.sku = l.sku
            join inventory.stock_items s on s.sku = l.sku
            where o.status in ('CONFIRMED', 'SHIPPED', 'DELIVERED')
              and o.created_at >= :from
              and o.created_at < :to
            group by l.sku, p.name, s.on_hand
            order by 4 desc, l.sku
```

`GetSalesReportService` không có quy tắc nào, chỉ chuyển câu hỏi xuống. Một test kiểm rằng cả báo cáo tốn đúng một câu truy
vấn.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Repository ([chương 22](22-repository.md)) | Repository đưa ra cả aggregate để **sửa**. Read Model đưa ra con số để **xem** |
| Bản sao của database | Read Model là hình dạng của câu trả lời. Ở đây nó không được lưu, tính lại mỗi lần hỏi |
| Danh sách đơn (`OrderSummary`) | Không khác: đó cũng là một Read Model, nhỏ hơn và chỉ của một vùng |

### Trước và sau

Ba cách lấy cùng một báo cáo. Repo chọn cách hai.

| Cách | Làm thế nào | Được | Mất |
|------|-------------|------|-----|
| 1. Hỏi hai repository rồi ghép | Nạp đơn, nạp tồn, cộng trong Java | Mỗi vùng chỉ đọc bảng của mình | Chậm dần theo số đơn; phải mở thêm method |
| 2. Một câu truy vấn | Câu SQL ở trên | Đơn giản, số luôn mới | Biết bảng của cả hai vùng |
| 3. Bảng riêng, cập nhật bằng sự kiện | Mỗi thay đổi ghi thêm vào bảng báo cáo | Đọc rất nhanh, không chạm bảng của ai | Cần sự kiện cho mọi thay đổi; tin mất thì số sai ([chương 35](35-su-kien-va-dung-tre.md)) |

Cách 3 ở repo này còn xa: mới có sự kiện "đã xác nhận" và "đã huỷ", chưa có xuất giao, đổi tên sản phẩm hay đổi tồn.

Đi tắt được phép ở đây vì **đọc không làm sai được dữ liệu**. Còn ghi thì vẫn phải qua aggregate của từng vùng.

### Thử phá

Câu SQL ghi chữ `'SHIPPED'`. Đổi tên trạng thái đó trong model thành `DISPATCHED` (enum `OrderStatus` và những chỗ trong code
chính dùng nó), compile vẫn sạch, rồi:

```bash
./gradlew :hexagonal:with-ddd:bootstrap:test --tests '*SalesReportApiTest*'
```

```text
Báo cáo bán hàng (D19) > D19: Chỉ tính đơn đã xác nhận trở đi; đơn nháp và đơn huỷ không tính FAILED
    expected: 5L
     but was: 2L
5 tests completed, 1 failed
```

Ba cái của đơn đã xuất giao biến khỏi báo cáo, không lỗi nào. Compiler không đọc chữ trong câu SQL. Mà báo cáo cũng không
dùng được `OrderStatus` để tránh chuyện này: luật `reporting_uses_no_domain_model` cấm nó đụng vào model. Tách khỏi model thì
mất luôn sự canh gác của model. [Chương 14](14-context-map.md) thử đổi tên một cột và thấy cùng một kiểu hỏng. Nhớ hoàn lại.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Model không mọc method cho màn hình | `Order` không có gì phục vụ báo cáo |
| Một câu truy vấn cho cả báo cáo | Test "lấy bằng đúng một câu truy vấn" |
| Đổi báo cáo không đụng luật | Sửa SQL và record |

| Mất | Ví dụ |
|-----|-------|
| SQL biết bảng và giá trị của hai vùng | Thử phá ở trên |
| Quy tắc tính có thể lệch với model | Doanh thu ở đây là tiền hàng **chưa** trừ khuyến mãi, khác `total` của đơn |
| Không tách được hai database | Câu `join` phải viết lại |

### Khi nào dùng, khi nào thừa

**Dùng khi** câu hỏi chỉ để xem, cắt ngang nhiều aggregate, và đi qua model thì chậm hoặc gượng.

**Thừa khi** nạp đúng một aggregate là trả lời được. Xem một đơn thì dùng `OrderRepository`.

## 3. Tách ra xa hơn

Các vùng ở bản này là **package** trong chung module. Có hai nấc xa hơn. Phần dưới đây là minh hoạ: repo không làm.

| Nấc | Chặn đi nhầm bằng | Gọi nhau | Transaction, database |
|-----|-------------------|----------|-----------------------|
| Package (repo đang ở đây) | Luật ArchUnit | Gọi method | Chung |
| Module Gradle riêng | Compiler | Gọi method | Chung |
| Ứng dụng riêng | Mạng: không còn cách nào `import` | HTTP hoặc tin nhắn | Riêng |

Nấc module đã bàn ở [chương 13](13-bounded-context.md): được compiler canh, mất thêm vài module. Nấc ứng dụng khác hẳn về loại.
Nếu tách kho ra, những chỗ sau trong code hiện tại sẽ gãy:

| Đang làm | Sau khi tách |
|----------|--------------|
| `ConfirmOrderService` giữ hàng trong transaction xác nhận | Hai database: cần bước bù ([chương 35](35-su-kien-va-dung-tre.md)) |
| Xuất giao gọi `deduct`, huỷ gọi `release`, cùng transaction với đơn | Gọi qua mạng, có thể hỏng giữa chừng |
| Thêm dòng hỏi `getSellableProduct` | Kho sập thì không thêm được dòng |
| Báo cáo `join` hai schema | Phải chọn cách 1 hoặc 3 |
| `Money`, `Sku`, `Quantity` dùng chung | Chép sang hai bên, hoặc một thư viện chung phải phát hành |

Thứ còn nguyên là interface `InventoryApi`: bên bán hàng đã chỉ nói chuyện qua nó. Đổi bản hiện thực thành một class gọi HTTP:

<!-- minh hoạ -->
```java
class HttpInventoryClient implements InventoryApi {
    // reserve(...) gửi request sang ứng dụng kho; phải xử lý cả trường hợp không có trả lời
}
```

Interface giữ nguyên không có nghĩa là việc giữ nguyên: lời gọi qua mạng có thể không có trả lời, và không nằm trong
transaction của mình.

| Đã đến lúc | Còn sớm |
|------------|---------|
| Hai nhóm chờ nhau mỗi lần phát hành | Một nhóm làm cả hai vùng |
| Một vùng cần tải hoặc lịch phát hành khác hẳn | Cả hai chạy chung vẫn ổn |
| Ranh giới đã đứng yên một thời gian dài | Còn hay dời class qua lại giữa hai vùng |
| Nghiệp vụ chấp nhận trả lời "còn hàng không" trễ | Phải biết ngay lúc xác nhận |

Bảng này là kinh nghiệm chung, không phải số đo: repo chỉ có một người viết và một ứng dụng. Số đo duy nhất là lần thử tách
vùng danh mục ở [chương 13](13-bounded-context.md), và đó là tách package, chưa phải tách ứng dụng.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Lớp dịch trả thẳng mã của hệ thống ngoài | Vẫn là theo luôn, chỉ thêm một lớp | Dịch sang từ của mình |
| Coi mã lạ là "bị từ chối" | Tiền đã thu mà đơn ghi là chưa | "Không biết" là một kết quả riêng |
| Dùng Read Model để quyết định có sửa hay không | Quyết định trên số liệu ngoài aggregate, ngoài khoá | Muốn sửa thì nạp aggregate |
| Quên rằng SQL của báo cáo phụ thuộc hai vùng | Đổi tên, báo cáo sai lặng lẽ | Test cho báo cáo bằng dữ liệu thật |
| Tách ứng dụng để "cho sạch" | Trả giá của mạng khi chưa cần | Package trước, tách khi có dấu hiệu |

## Bài tập

1. **Thêm một mã.** LegacyPay thêm mã `05`, nghĩa là thẻ hết hạn. Cửa hàng muốn khách được biết lý do đó. Sửa những file nào,
   và lõi có phải sửa không?
2. **Doanh thu thật.** Chủ cửa hàng muốn doanh thu từng mặt hàng **sau** khuyến mãi. Câu SQL hiện tại làm được không? Cần hỏi
   thêm gì trước khi viết code?
3. **Tách kho.** Nếu kho thành ứng dụng riêng, quy tắc R10 (giữ đủ cả đơn hoặc không giữ gì) còn đúng ngay không? Bạn phải viết
   thêm gì?

## Tự kiểm tra

1. Ba quyết định nằm trong lớp dịch LegacyPay là gì?
2. Vì sao mã lạ không được coi là "bị từ chối"?
3. Read Model khác Repository ở đâu?
4. Vì sao đổi tên một trạng thái mà compiler không báo gì cho báo cáo?
5. Interface `InventoryApi` giữ được gì, không giữ được gì khi tách kho thành ứng dụng riêng?

Đáp án: [phụ lục đáp án, chương 36](phu-luc-dap-an.md#chương-36).

## Đọc thêm

- Eric Evans, [DDD Reference](https://www.domainlanguage.com/ddd/reference/), 2015, mục Anticorruption Layer và Conformist.
- [ADR 008](adr/008-ranh-gioi-context.md): ranh giới hai vùng của repo, và khi nào xem lại.
- Chương 37 đang được viết: bản đồ các kiến trúc khác.
