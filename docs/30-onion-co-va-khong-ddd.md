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

Hai vùng nghiệp vụ `ordering` và `inventory` lặp lại **trong từng vòng**. Phần dùng chung thì mỗi vòng một kiểu:
`sharedkernel/` ở `domain-model`, `domainservice/` và `application/` ở hai vòng còn lại của lõi. Vòng là module Gradle, vùng là package.

### Tâm giống Clean từng dòng

```bash
diff -r clean/with-ddd/entities/src onion/with-ddd/domain-model/src && echo "giống hệt"
```

```text
giống hệt
```

Cả code lẫn test của model giống nhau từng chữ. Đó là câu trả lời cho nửa đầu của câu hỏi: **đổi kiến trúc thì model không
phải viết lại**. Cái đổi là vỏ: tên class điều phối, cách gom, chỗ đặt interface.

```mermaid
flowchart LR
    accTitle: Model của ba bản with-ddd. Mũi tên nghĩa là "dùng"
    C["Clean:<br/>interactor"] --> M["<b>Model chung</b><br/>đơn hàng, kho"]
    O["Onion:<br/>application<br/>service"] --> M
    H["Hexagonal:<br/>service"] --> N["<b>Model lớn hơn</b><br/>thêm khuyến mãi,<br/>sự kiện, điểm"]
```

Clean và Onion dùng đúng một model. Bản Hexagonal cùng gốc, nhưng đã làm thêm khuyến mãi, sự kiện và điểm thưởng từ trước khi
hai bản kia được chép ra, nên model của nó lớn hơn.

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

Ba bước `order.ensureCanBeConfirmed()`, `inventory.reserve(...)`, rồi thu tiền, bạn đã đọc hai lần, ở
[Clean](26-clean-co-va-khong-ddd.md#4-xác-nhận-đơn) và [Hexagonal](28-hexagonal-co-va-khong-ddd.md#4-xác-nhận-đơn). Lần thứ
ba chỉ khác tên class chứa nó. Method huỷ cho thấy rõ hơn chuyện quy tắc đã đi đâu:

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

| Thư mục trong `domain-service` | Có gì |
|--------------------------------|-------|
| `domainservice/` | Hai class nhỏ: `PageResult`, `ConcurrentModificationException` |
| `inventory/domainservice/` | Interface `ProductRepository`, `StockItemRepository` |
| `ordering/domainservice/` | Interface `OrderRepository`, `OrderNumberGenerator` |

Vẫn **không có quy tắc nào**: bốn interface và hai class nhỏ. `PaymentAttemptRepository` thậm chí chuyển ra
`application-service`, vì chống thu tiền hai lần là việc của ứng dụng, không phải của đơn hàng.

| | Domain Services của Onion | Domain Service của DDD |
|---|---------------------------|------------------------|
| Là gì | Một vòng, một module | Một loại object |
| Trong repo chứa | Interface lưu và cấp mã | Một quy tắc cần nhiều object |
| Ví dụ | `OrderRepository` | `DiscountService` ở [bản Hexagonal](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/DiscountService.java) |

Bản Onion chưa có Domain Service theo nghĩa DDD (chương 34 dạy kỹ). Khi cần, sách đề xuất đặt nó ở vòng Domain Services,
nhất là khi nó phải tự đọc dữ liệu qua interface; nếu chỉ tính trên các object được đưa sẵn thì đặt cạnh model cũng được. Có những quy tắc không nằm trọn trong
một object, nhưng chúng đã có người giữ khác:

| Quy tắc | Ai giữ |
|---------|--------|
| R10: giữ hàng cho cả đơn, hoặc không giữ gì | Use case giữ từng `StockItem`, trong cùng một transaction |
| R12: không thu tiền lần hai cho cùng một yêu cầu | Use case và `PaymentAttemptRepository` |
| R13: SKU không trùng | Repository và ràng buộc của database |

Chưa có quy tắc nghiệp vụ nào phải **tính** trên nhiều object. Khuyến mãi là một quy tắc như vậy, vì nó cần cả đơn lẫn danh
sách chương trình. Nó chỉ có ở bản Hexagonal, và
[package-info](../onion/with-ddd/domain-service/src/main/java/com/example/shop/ordering/domainservice/package-info.java) của
vòng này ghi đúng chuyện đó.

## 6. Thêm luật mới, thêm chức năng mới

| | Không DDD | Có DDD |
|---|-----------|--------|
| Thêm luật "đơn không quá 100.000.000đ": file sửa và thêm | 4 và 1 | 4 và 1 |
| Trong đó thuộc lõi | 3 | 3 |
| Thêm chức năng "thêm nhiều dòng": file sửa và thêm | 3 và 1 | 3 và 1 |
| Trong đó thuộc lõi | 2 | 2 |

**Hai bản bằng nhau ở cả hai thử nghiệm.** Ở [Clean](26-clean-co-va-khong-ddd.md#6-thêm-luật-mới-thêm-chức-năng-mới), thêm
chức năng làm bản không DDD đụng 4 file lõi, bản có DDD 2. Ở Onion cả hai đều 2, vì use case đã gom vào một class nên phần
dùng chung không thành file mới. Số file không thấy được cái khác nhau thật: bản không DDD phải tách phần thêm dòng cũ ra cho
hai nơi dùng, bản có DDD gọi `order.addLine` nhiều lần.

## 7. Cố tình quên một luật

Mỗi lần thử xong, chạy `git restore onion`. Chạy bằng `./gradlew -p onion/<bản> check --continue`.

Hai dòng đầu bảng xoá một câu kiểm trong `DefaultOrderApplicationService`:

- Ở method `addLine`: bản không DDD xoá lời gọi `requireDraft(order);`; bản có DDD xoá `order.ensureEditable();`.
- Ở method `confirm`: bản không DDD xoá câu `if` so trạng thái; bản có DDD xoá `order.ensureCanBeConfirmed();`.

| Quên gì | Không DDD | Có DDD |
|---------|-----------|--------|
| Kiểm "đơn còn sửa được" khi thêm dòng | 3 test đỏ | Không test nào đỏ; `Order` vẫn chặn |
| Hỏi trạng thái trước khi thu tiền | 3 test đỏ | **Không test nào đỏ; đơn đã xác nhận bị thu tiền lần nữa** |
| Đơn hàng dùng thẳng `StockItemRepository` | Chuyện bình thường | 1 test đỏ |
| Controller tiêm thẳng `OrderRepository` | 1 test đỏ | 1 test đỏ |

Ba dòng đầu giống hai cặp trước. Dòng cuối khác [Hexagonal](28-hexagonal-co-va-khong-ddd.md#7-cố-tình-quên-một-luật): cả hai
bản Onion đều có luật `web_does_not_call_repositories`.

Đây là lỗ hổng của **bộ test**: code hôm nay vẫn hỏi trước khi thu, nhưng ai xoá dòng hỏi đó thì không test nào kêu. Lỗ hổng
này giờ đã thấy ở cả ba bản `with-ddd`, nên nó không do kiến trúc. Model chặn được việc đổi trạng thái, nhưng
không chặn được việc use case thu tiền trước khi hỏi model. Muốn canh thứ tự đó thì use case cần một test đếm số lần thu.

## 8. Được gì, mất gì

Phần được và mất của **model dày** đã cân ở [chương 26](26-clean-co-va-khong-ddd.md#8-được-gì-mất-gì), phần của **chia vùng**
ở [chương 28](28-hexagonal-co-va-khong-ddd.md#8-được-gì-mất-gì). Riêng ở Onion:

| Được | Bằng chứng | Nhờ đâu |
|------|------------|---------|
| Tâm có hành vi, khớp ý bài gốc | `Order` có `addLine`, `ensureEditable`, `cancel` và không có setter (luật `domain_has_no_setters`) | Model dày |
| Class gom ngắn đi | `DefaultOrderApplicationService` từ 226 còn 157 dòng code | Model dày, `InventoryApi` |
| Model mang sang kiến trúc khác được | `diff -r` ở mục 2 | Lõi không phụ thuộc công nghệ |

| Mất | Bằng chứng | Nhờ đâu |
|-----|------------|---------|
| Nhiều file hơn | 79 lên 91, cả 12 file ở lõi | Kiểu giá trị, chia vùng |
| Code lõi nhiều hơn khoảng 11% | 813 lên 903 dòng code | Như trên |

### Một con số dễ đánh lừa

```bash
for p in onion/without-ddd onion/with-ddd; do
  for m in domain-model domain-service application-service; do
    n=$(find $p/$m/src/main -name '*.java' ! -name package-info.java | xargs cat | wc -l)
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
onion/with-ddd/domain-model: 702 dòng, trong đó 415 dòng code
onion/with-ddd/domain-service: 132 dòng, trong đó 33 dòng code
onion/with-ddd/application-service: 850 dòng, trong đó 455 dòng code
onion/with-ddd: 91 file
```

Đếm mọi dòng thì `application-service` **dài ra**, từ 819 lên 850. Đếm dòng code thì nó **ngắn đi**, từ 501 còn 455. Code bớt
46 dòng, nhưng những thứ lệnh trên bỏ qua lại thêm 77 dòng: 29 dòng chú thích, 27 dòng trống và `package` (do nhiều file hơn),
21 dòng `import`. Muốn so hai cách viết thì đếm cùng một thứ, và nói rõ đã đếm gì.

## 9. Nên chọn bản nào

| Dấu hiệu của dự án | Nghiêng về |
|--------------------|-----------|
| Đã chọn Onion vì muốn model ở tâm | Làm model dày, các phần khác của DDD thêm khi cần; nếu không, tâm chỉ là thùng dữ liệu |
| Quy tắc ít, chủ yếu thêm, sửa, xem | Không DDD, và hỏi lại có cần Onion không |
| Chưa chắc ranh giới vùng | Model dày trước, chia vùng sau |

Bảng này là kinh nghiệm, không phải số đo.

Ba cặp đã đủ. Cái lặp lại cả ba lần: model dày làm use case hết giữ quy tắc của riêng một object; chia vùng thêm một cái cửa
(`InventoryApi`) cùng các luật kiến trúc canh nó; không việc nào thay được test cho thứ tự các bước.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Đưa quy tắc của một object sang vòng Domain Services cho "đỡ rỗng" | Quy tắc rời object giữ dữ liệu của nó | Vòng rỗng cũng được; quy tắc của object nào thì ở object đó |
| So hai bản bằng tổng số dòng | Kết luận ngược | Bỏ chú thích và `import` rồi mới đếm |
| Sửa model cho hợp kiến trúc mới | Mất cái lợi mang đi được | Đổi vỏ, giữ model |
| Nghĩ "Onion hợp DDD" nghĩa là có Onion thì có DDD | Sáu module quanh một model rỗng | Kiến trúc cho chỗ đặt, không tự viết hành vi |

## Bài tập

Bài nào sửa code thì làm xong chạy `git restore onion`.

1. **Tâm Onion và tâm Hexagonal.** Chạy `diff -rq onion/with-ddd/domain-model/src/main hexagonal/with-ddd/domain/src/main`. Vì
   sao không giống hệt như cặp Clean và Onion? Kể tên hai thứ chỉ có ở một bên.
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
5. Lỗ hổng nào trong bộ test có thể làm khách mất tiền, có ở cả ba bản `with-ddd`? Cần viết test gì để bắt nó?

Đáp án: [phụ lục đáp án, chương 30](phu-luc-dap-an.md#chương-30).

## Đọc thêm

- Jeffrey Palermo, [Onion Architecture, phần 4](https://jeffreypalermo.com/2013/08/onion-architecture-part-4-after-four-years/),
  2013: nhìn lại sau bốn năm, trong đó ông nói kiến trúc này dùng được có hoặc không có các mẫu của DDD.
- [Chương 31](31-viec-hang-ngay.md): những việc ngày nào cũng làm, đặt ba kiến trúc cạnh nhau.
