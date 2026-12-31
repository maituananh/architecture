# Chương 30: Onion: có DDD thì thế nào, không có thì sao

## Mục tiêu

Đọc xong chương này, bạn:
- trả lời được câu "đổi kiến trúc thì phần nào của DDD phải viết lại";
- thấy được tâm của Onion có hành vi trông thế nào;
- phân biệt được vòng *Domain Services* của Onion với Domain Service của DDD, trên code thật;
- đếm code đúng cách, và biết một con số dễ đánh lừa.

[Chương 29](29-onion.md) đọc bản [onion/without-ddd/](../onion/without-ddd/) và chỉ ra chỗ nó lệch bài gốc: model ở tâm
không có hành vi. Bản [onion/with-ddd/](../onion/with-ddd/) là chỗ trả món nợ đó.

## 1. Cái gì giữ nguyên

| Giữ nguyên | Chi tiết |
|------------|----------|
| Sáu module, bốn vòng | Cùng tên, cùng chiều phụ thuộc |
| API và database | Cùng đường dẫn, cùng JSON, cùng 67 contract test |
| Cách gom use case | Vẫn `...ApplicationService` theo nhóm |
| Số file ở ba module ngoài lõi | `infrastructure` 18, `web` 16, `bootstrap` 3, ở cả hai bản |

## 2. Hai cây thư mục cạnh nhau

```bash
for p in onion/without-ddd onion/with-ddd; do
  echo "== $p"
  (cd $p && find domain-model/src/main domain-service/src/main application-service/src/main \
      -name '*.java' ! -name package-info.java |
    sed -E 's|/src/main/java/com/example/shop||; s|/[^/]*$||' | sort | uniq -c)
done
```

```text
== onion/without-ddd
     12 application-service/application
      4 application-service/application/view
      7 domain-model/domain/model
     12 domain-model/domain/model/exception
      7 domain-service/domain/service
== onion/with-ddd
      1 application-service/application
      3 application-service/inventory/api
      6 application-service/inventory/application
      2 application-service/inventory/application/view
      9 application-service/ordering/application
      2 application-service/ordering/application/view
      7 domain-model/inventory/domain
     14 domain-model/ordering/domain
      4 domain-model/sharedkernel
      2 domain-service/domainservice
      2 domain-service/inventory/domainservice
      2 domain-service/ordering/domainservice
```

Vùng nghiệp vụ (`ordering`, `inventory`, `sharedkernel`) lặp lại **trong từng vòng**. Vòng là module Gradle, vùng là package.

### Tâm giống Clean từng dòng

```bash
diff -r clean/with-ddd/entities/src onion/with-ddd/domain-model/src && echo "giống hệt"
```

```text
giống hệt
```

Cả code lẫn test của model, chép từ bản này sang bản kia không sửa một chữ. Đó là câu trả lời cho nửa đầu của câu hỏi: **đổi
kiến trúc thì model không phải viết lại**. Cái đổi là vỏ: tên class điều phối, cách gom, chỗ đặt interface.

```mermaid
flowchart LR
    accTitle: Một model, ba cái vỏ. Mũi tên nghĩa là "dùng"
    C["Clean:<br/>interactor"] --> M["<b>Cùng model</b><br/>đơn hàng, kho"]
    H["Hexagonal:<br/>service"] --> M
    O["Onion:<br/>application<br/>service"] --> M
```

Hình nói về lúc ba bản còn cùng tính năng. Bản Hexagonal hôm nay đã thêm vào model của mình.

## 3. Thêm dòng vào đơn

Phần thân method giống [chương 26, mục 3](26-clean-co-va-khong-ddd.md#3-thêm-dòng-vào-đơn): `order.ensureEditable()`, hỏi
`inventory`, rồi `order.addLine(...)`. Chỗ khác của Onion là nó nằm trong một class gom, nên nhìn constructor thấy ngay cả
nhóm việc cần gì:

| `DefaultOrderApplicationService` không DDD | Có DDD |
|--------------------------------------------|--------|
| `OrderRepository`, `OrderNumberGenerator`, `PaymentAttemptRepository`, `OrderSummaryQuery` | Y nguyên |
| `PaymentService`, `TransactionRunner`, `Clock` | Y nguyên |
| `ProductRepository`, `StockOperations` | Một `InventoryApi` |

Từ 9 tham số còn 8. Hai thứ của vùng kho gộp thành một cái cửa.

## 4. Xác nhận đơn

<!-- trích: onion/with-ddd/application-service/src/main/java/com/example/shop/ordering/application/DefaultOrderApplicationService.java -->
```java
// Hỏi đơn trước, rồi mới giữ hàng, rồi mới thu tiền.
order.ensureCanBeConfirmed();
List<StockRequest> goods = StockRequests.from(order);
inventory.reserve(goods);
```

Đoạn này bạn đã đọc hai lần, ở [Clean](26-clean-co-va-khong-ddd.md#4-xác-nhận-đơn) và
[Hexagonal](28-hexagonal-co-va-khong-ddd.md#4-xác-nhận-đơn). Lần thứ ba chỉ khác tên class chứa nó. Method huỷ cho thấy rõ
hơn chuyện quy tắc đã đi đâu:

<!-- trích: onion/with-ddd/application-service/src/main/java/com/example/shop/ordering/application/DefaultOrderApplicationService.java -->
```java
// Hoàn tiền lỗi thì exception làm rollback, đơn vẫn CONFIRMED (R14).
if (order.isPaidAndNotShipped()) {
    inventory.release(StockRequests.from(order));
    payment.refund(order.paymentReference(), order.total());
}
order.cancel();
```

Bản không DDD là một `switch` trên trạng thái, liệt kê đủ sáu giá trị. Ở đây use case hỏi một câu bằng lời nghiệp vụ, còn
chuyện trạng thái nào được huỷ nằm trong `order.cancel()`.

## 5. Vòng Domain Services sau khi thêm DDD

Sau khi model đã dày, vòng này có gì?

```text
domainservice/              PageResult, ConcurrentModificationException
inventory/domainservice/    ProductRepository, StockItemRepository
ordering/domainservice/     OrderRepository, OrderNumberGenerator
```

Vẫn **không có quy tắc nào**: bốn interface và hai class nhỏ. `PaymentAttemptRepository` thậm chí chuyển ra
`application-service`, vì chống thu tiền hai lần là việc của ứng dụng, không phải của đơn hàng.

| | Domain Services của Onion | Domain Service của DDD |
|---|---------------------------|------------------------|
| Là gì | Một vòng, một module | Một loại object |
| Trong repo chứa | Interface lưu và cấp mã | Một quy tắc cần nhiều object |
| Ví dụ | `OrderRepository` | `DiscountService` ở [bản Hexagonal](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/DiscountService.java) |

Bản Onion chưa có Domain Service theo nghĩa DDD vì chưa quy tắc nào cần tới: mọi quy tắc đều có chủ là một object. Khuyến mãi,
thứ cần cả đơn lẫn danh sách chương trình, chỉ có ở bản Hexagonal, và [package-info](../onion/with-ddd/domain-service/src/main/java/com/example/shop/ordering/domainservice/package-info.java)
của vòng này ghi đúng chuyện đó.

## 6. Thêm luật mới, thêm chức năng mới

| | Không DDD | Có DDD |
|---|-----------|--------|
| Thêm luật "đơn không quá 100.000.000đ": file sửa và thêm | 4 và 1 | 4 và 1 |
| Thêm chức năng "thêm nhiều dòng": file sửa và thêm | 3 và 1 | 3 và 1 |

**Hai bản bằng nhau ở cả hai thử nghiệm.** Ở [Clean](26-clean-co-va-khong-ddd.md#6-thêm-luật-mới-thêm-chức-năng-mới), thêm
chức năng cho 2 file lõi so với 4; ở đây là 2 và 2, vì Onion gom use case nên phần dùng chung không thành file mới. Số file
không thấy được cái khác nhau thật: bản không DDD phải tách phần thêm dòng cũ ra cho hai nơi dùng, bản có DDD gọi
`order.addLine` nhiều lần.

## 7. Cố tình quên một luật

Mỗi lần thử xong, chạy `git restore onion`. Chạy bằng `./gradlew -p onion/<bản> check --continue`.

| Quên gì | Không DDD | Có DDD |
|---------|-----------|--------|
| Kiểm "đơn còn sửa được" khi thêm dòng | 3 test đỏ | Không test nào đỏ |
| Hỏi trạng thái trước khi thu tiền | 3 test đỏ | **Không test nào đỏ; đơn bị thu tiền lần nữa** |
| Đơn hàng dùng thẳng `StockItemRepository` | Chuyện bình thường | 1 test đỏ |
| Controller tiêm thẳng `OrderRepository` | 1 test đỏ | 1 test đỏ |

Ba dòng đầu giống hai cặp trước. Dòng cuối khác [Hexagonal](28-hexagonal-co-va-khong-ddd.md#7-cố-tình-quên-một-luật): cả hai
bản Onion đều có luật `web_does_not_call_repositories`.

Lỗ thu tiền hai lần giờ đã thấy ở cả ba bản `with-ddd`. Nó không thuộc về kiến trúc nào: nó thuộc về việc tin rằng model giữ
luật rồi thì không cần test thứ tự ở use case.

## 8. Được gì, mất gì

Phần được và mất của **model dày** đã cân ở [chương 26](26-clean-co-va-khong-ddd.md#8-được-gì-mất-gì), phần của **chia vùng**
ở [chương 28](28-hexagonal-co-va-khong-ddd.md#8-được-gì-mất-gì). Riêng ở Onion:

| Được | Bằng chứng | Nhờ đâu |
|------|------------|---------|
| Tâm có hành vi, khớp ý bài gốc | `domain-model` có 415 dòng code, hơn 276 | Model dày |
| Class gom ngắn đi | `DefaultOrderApplicationService` từ 226 còn 157 dòng code | Model dày, `InventoryApi` |
| Model mang sang kiến trúc khác được | `diff -r` ở mục 2 | Lõi không phụ thuộc công nghệ |

| Mất | Bằng chứng | Nhờ đâu |
|-----|------------|---------|
| Nhiều file hơn | 79 lên 91, cả 12 file ở lõi | Kiểu giá trị, chia vùng |
| Code lõi nhiều hơn khoảng 11% | 813 lên 903 dòng code | Như trên |
| Vòng 2 vẫn không có quy tắc | Mục 5 | Chưa có quy tắc nhiều object |

### Một con số dễ đánh lừa

```bash
for p in onion/without-ddd onion/with-ddd; do
  for m in domain-model domain-service application-service; do
    n=$(find $p/$m/src/main -name '*.java' | xargs cat | wc -l)
    c=$(find $p/$m/src/main -name '*.java' ! -name package-info.java | xargs cat |
      grep -vcE '^[[:space:]]*($|//|/\*|\*|import |package )')
    echo "$p/$m: $n dòng, trong đó $c dòng code"
  done
  echo "$p: $(find $p -path '*/src/main/*' -name '*.java' ! -name package-info.java | wc -l) file"
done
```

```text
onion/without-ddd/domain-model: 410 dòng, trong đó 276 dòng code
onion/without-ddd/domain-service: 136 dòng, trong đó 36 dòng code
onion/without-ddd/application-service: 819 dòng, trong đó 501 dòng code
onion/without-ddd: 79 file
onion/with-ddd/domain-model: 763 dòng, trong đó 415 dòng code
onion/with-ddd/domain-service: 148 dòng, trong đó 33 dòng code
onion/with-ddd/application-service: 850 dòng, trong đó 455 dòng code
onion/with-ddd: 91 file
```

Đếm mọi dòng thì `application-service` **dài ra**, từ 819 lên 850. Đếm dòng code thì nó **ngắn đi**, từ 501 còn 455: phần dài
thêm là `import` và chú thích dạy học. Muốn so hai cách viết thì đếm cùng một thứ, và nói rõ đã đếm gì.

## 9. Nên chọn bản nào

| Dấu hiệu của dự án | Nghiêng về |
|--------------------|-----------|
| Đã chọn Onion vì muốn model ở tâm | Có DDD, ít nhất là model dày; nếu không, tâm chỉ là thùng dữ liệu |
| Quy tắc ít, chủ yếu thêm, sửa, xem | Không DDD, và hỏi lại có cần Onion không |
| Chưa chắc ranh giới vùng | Model dày trước, chia vùng sau |

Bảng này là kinh nghiệm, không phải số đo.

Ba cặp đã đủ. Cái lặp lại cả ba lần: model dày làm use case hết giữ quy tắc của riêng một object; chia vùng thêm một cái cửa và
một luật kiến trúc; không việc nào thay được test cho thứ tự các bước.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Đặt quy tắc vào vòng Domain Services cho "đỡ rỗng" | Quy tắc rời object giữ dữ liệu của nó | Vòng rỗng cũng được; đặt quy tắc vào model |
| So hai bản bằng tổng số dòng | Kết luận ngược | Bỏ chú thích và `import` rồi mới đếm |
| Sửa model cho hợp kiến trúc mới | Mất cái lợi mang đi được | Đổi vỏ, giữ model |
| Nghĩ "Onion hợp DDD" nghĩa là có Onion thì có DDD | Sáu module quanh một model rỗng | Kiến trúc cho chỗ đặt, không tự viết hành vi |

## Bài tập

Bài nào sửa code thì làm xong chạy `git restore onion`.

1. **Tâm của hai bản hôm nay.** Chạy `diff -rq onion/with-ddd/domain-model/src/main hexagonal/with-ddd/domain/src/main`. Vì sao
   giờ không còn giống hệt? Kể tên hai thứ chỉ có ở một bên.
2. **Đi tắt sang vùng kho.** Trong `DefaultOrderApplicationService` của `with-ddd`, thêm field kiểu `StockItemRepository`. Đoán
   luật nào đỏ, rồi chạy `check`.
3. **Khuyến mãi đặt ở đâu.** Giả sử chép khuyến mãi sang bản Onion. `DiscountService` tính từ một đơn và một danh sách chương
   trình được đưa sẵn. Bạn đặt nó ở vòng nào? Nếu nó phải tự đọc chương trình từ repository thì câu trả lời đổi thế nào?
4. **Đếm lại.** Chạy đoạn lệnh ở mục 8 cho `clean/without-ddd` và `clean/with-ddd` (đổi tên module). Phần use case dài ra hay
   ngắn đi theo mỗi cách đếm?

## Tự kiểm tra

1. Đổi từ Clean sang Onion thì phần nào của DDD không phải viết lại, phần nào phải viết lại?
2. Vì sao thêm DDD rồi mà vòng Domain Services vẫn không có quy tắc?
3. Vì sao thử nghiệm "thêm nhiều dòng" cho số file bằng nhau ở Onion mà không bằng ở Clean?
4. `application-service` dài ra hay ngắn đi? Trả lời đầy đủ.
5. Lỗ hổng nào có ở cả ba bản `with-ddd`, và thứ gì bắt được nó?

Đáp án: [phụ lục đáp án, chương 30](phu-luc-dap-an.md#chương-30).

## Đọc thêm

- Jeffrey Palermo, [Onion Architecture, phần 4](https://jeffreypalermo.com/2013/08/onion-architecture-part-4-after-four-years/),
  2013: nhìn lại sau bốn năm, trong đó ông nói kiến trúc này dùng được có hoặc không có các mẫu của DDD.
- Chương 31 đang được viết: đặt tất cả các bản cạnh nhau.
