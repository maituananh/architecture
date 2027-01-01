# Chương 33: DDD có đáng không

## Mục tiêu

Đọc xong chương này, bạn:
- đọc được bảng bảy bản theo hai chiều: đổi kiến trúc đổi gì, thêm DDD đổi gì;
- trả lời bằng số được câu "có DDD thì thêm luật có rẻ hơn không";
- gán được mỗi lợi ích cho đúng một nguồn;
- nhận ra bốn kiểu làm DDD nửa vời;
- kể được những dấu hiệu cụ thể cho thấy DDD không đáng công.

Chương 26, 28, 30 đã so từng cặp. Chương này gom lại một chỗ rồi mới kết luận. Một điều nói trước: những cái được hay gọi chung
là "nhờ DDD" thật ra đến từ ba nguồn khác nhau.

```mermaid
flowchart LR
    accTitle: Ba nguồn lợi ích hay bị gộp làm một
    K["<b>Kiến trúc</b><br/>ai được gọi ai"] --> R["Cái bạn<br/>nhận được"]
    M["<b>Model dày</b><br/>quy tắc ở đâu"] --> R
    D["<b>Riêng DDD</b><br/>ngôn ngữ, ranh giới"] --> R
```

**Model dày** (rich domain model, [chương 15](15-model-biet-giu-luat.md)) là object tự giữ quy tắc của nó. Nó là một phần của
DDD chiến thuật, nhưng làm được mà không cần phần còn lại.

## 1. Bảng lớn bảy bản

Lệnh dưới đây đếm cả bảy. Bản `hexagonal/with-ddd` lấy ở commit `e242aef`, trước khi nó làm thêm khuyến mãi và sự kiện, để so
cùng tính năng. "Chỗ đặt trạng thái" là số lời gọi `setStatus(...)`, mỗi lời gọi là một nơi **ngoài `Order`** phải nhớ trạng thái nào được
chuyển sang trạng thái nào.

```bash
old=$(mktemp -d); git archive e242aef hexagonal/with-ddd | tar -x -C $old
code() {  # in ra các dòng code, bỏ dòng trống, chú thích, import, package
  find "$@" -path '*/src/main/*' -name '*.java' ! -name package-info.java -exec cat {} + |
    grep -vE '^[[:space:]]*($|//|/\*|\*|import |package )'
}
row() {  # row <tên> <thư mục project> <các module lõi...>
  name=$1; project=$2; shift 2
  files=$(find $project -path '*/src/main/*' -name '*.java' ! -name package-info.java | wc -l)
  core=-; [ $# -gt 0 ] && core=$(code "$@" | wc -l)
  sets=$(code $project | grep -v 'void setStatus' | grep -o 'setStatus(' | wc -l)
  echo "$name: $files file, lõi $core dòng, $sets chỗ đặt trạng thái"
}
row n-layer n-layer
for v in without-ddd with-ddd; do
  h=hexagonal/$v; [ $v = with-ddd ] && h=$old/hexagonal/$v
  row clean/$v clean/$v clean/$v/{entities,use-cases}
  row hexagonal/$v $h $h/{domain,application}
  row onion/$v onion/$v onion/$v/{domain-model,domain-service,application-service}
done
rm -rf "$old"
```

```text
n-layer: 39 file, lõi - dòng, 5 chỗ đặt trạng thái
clean/without-ddd: 100 file, lõi 935 dòng, 5 chỗ đặt trạng thái
hexagonal/without-ddd: 95 file, lõi 920 dòng, 5 chỗ đặt trạng thái
onion/without-ddd: 79 file, lõi 813 dòng, 5 chỗ đặt trạng thái
clean/with-ddd: 113 file, lõi 1010 dòng, 0 chỗ đặt trạng thái
hexagonal/with-ddd: 108 file, lõi 988 dòng, 0 chỗ đặt trạng thái
onion/with-ddd: 91 file, lõi 903 dòng, 0 chỗ đặt trạng thái
```

`n-layer` không có module lõi nên không đếm dòng lõi; cả project có 994 dòng code.

| Bản | Quy tắc đơn hàng nằm ở | Muốn test "đơn đã xác nhận thì không sửa được" cần |
|-----|------------------------|----------------------------------------------------|
| `n-layer` | `OrderService` | Giả repository của Spring Data, hoặc database |
| Ba kiến trúc, không DDD | Use case | Use case và fake |
| Ba kiến trúc, có DDD | `Order` | Chỉ một `Order` |

Hai bản `clean/without-ddd` và `onion/without-ddd` cố ý lệch bản gốc: model của chúng không có hành vi, để quy tắc nằm ở use
case. Đừng đọc bảng này thành "Clean và Onion bảo để quy tắc ở use case" ([chương 26](26-clean-co-va-khong-ddd.md),
[chương 30](30-onion-co-va-khong-ddd.md)).

Dòng cuối trông thế này, không fake, không Spring:

<!-- trích: clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java -->
```java
    @Test
    @DisplayName("D9, R2: Đơn đã xác nhận thì không thêm, không xoá dòng được")
    void confirmedOrderIsFrozen() {
        order.addLine(shirt, new Quantity(1));
        order.confirm("PAY-1");

        assertThatThrownBy(() -> order.addLine(shirt, new Quantity(1)))
                .isInstanceOf(OrderNotEditableException.class);
        assertThatThrownBy(() -> order.removeLine(shirt.sku()))
                .isInstanceOf(OrderNotEditableException.class);
    }
```

## 2. Đi ngang, đi dọc

**Đi ngang là đổi kiến trúc, đi dọc là thêm DDD.**

| | Clean | Hexagonal | Onion | Chênh khi đi ngang |
|---|-------|-----------|-------|--------------------|
| Không DDD: file, dòng lõi | 100, 935 | 95, 920 | 79, 813 | 21 file, 122 dòng |
| Có DDD: file, dòng lõi | 113, 1010 | 108, 988 | 91, 903 | 22 file, 107 dòng |
| Chênh khi đi dọc | +13 file, +75 dòng (8%) | +13 file, +68 dòng (7%) | +12 file, +90 dòng (11%) | |

Về **kích thước**, không chiều nào thắng rõ. Giữa Clean và Hexagonal chỉ chênh 5 file và 15 đến 22 dòng lõi, ít hơn mức thêm
DDD vào hai bản đó (13 file, 68 đến 75 dòng). Onion mới chênh nhiều: ít hơn Hexagonal 16 đến 17 file, 85 đến 107 dòng, phần
lớn vì repo gom use case vào ba class, một lựa chọn mà Onion không đòi.

Về **chỗ đặt quy tắc** thì khác hẳn. Đi ngang không đổi gì: ba bản không DDD đều có 5 chỗ đặt trạng thái trong use case. Đi
dọc thì cả 5 lời `setStatus` không còn, ở cả ba: việc đổi trạng thái chuyển vào trong `Order`, bằng những phép gán bên ngoài
không gọi được. Nơi phải nhớ mũi tên nào đi được chỉ còn một class.

## 3. Mười hai lượt thử

Hai thay đổi nghiệp vụ, mỗi cái làm thật trên sáu bản, mỗi lượt một nhánh riêng. Số từ
[book/data/experiments.csv](../book/data/experiments.csv).

| Kiến trúc | Thay đổi | Không DDD: file sửa, thêm (file lõi) | Có DDD: file sửa, thêm (file lõi) |
|-----------|----------|--------------------------------------|-----------------------------------|
| Clean | Luật "đơn không quá 100.000.000đ" | 4, 1 (3) | 4, 1 (3) |
| Hexagonal | Luật đó | 4, 1 (3) | 4, 1 (3) |
| Onion | Luật đó | 4, 1 (3) | 4, 1 (3) |
| Clean | Thêm nhiều dòng một lần | 3, 4 (4) | 2, 3 (2) |
| Hexagonal | Thêm nhiều dòng một lần | 3, 4 (4) | 2, 3 (2) |
| Onion | Thêm nhiều dòng một lần | 3, 1 (2) | 3, 1 (2) |

Đọc bảng:

- **Thêm một luật không rẻ hơn.** Ba dòng đầu, tức sáu lượt, giống hệt nhau. Cái khác là luật nằm ở đâu: có DDD thì nó nằm trong
  `Order.addLine`, và test nó chỉ cần một `Order`; không DDD thì nó nằm trong use case, và test cần fake.
- **Thêm chức năng dùng lại quy tắc thì có đỡ.** Bản có DDD gọi `order.addLine` nhiều lần. Bản không DDD phải mở use case đang
  chạy tốt ra để tách phần dùng chung.
- **Onion không chênh về số file**, vì use case đã gom sẵn vào một class. Vậy chênh lệch "4 so với 2" file lõi ở hai bản kia một
  phần là do cách cắt class, không chỉ do DDD.
- **File test không nằm trong bảng.** Thêm luật thì lượt nào cũng phải sửa 1 file test, vì dữ liệu cũ vượt trần. Thêm
  nhiều dòng thì chỉ hai bản Clean phải sửa 1 file, vì có một test dựng controller bằng tay. Bốn bản còn lại không sửa file test nào.
- **Không lượt nào phải chép luật.** Luật mới chỉ viết ở một chỗ (cột `rule_places` trong file CSV đều là 1): người viết cẩn
  thận thì bản không DDD cũng không chép. Với quy tắc **đã có sẵn** thì không hẳn. Ở bản không DDD, câu kiểm R2 (chỉ đơn nháp mới sửa được dòng) viết hai lần, trong
  `AddOrderLineInteractor` và `RemoveOrderLineInteractor`; bản có DDD chỉ có một `ensureEditable()` trong `Order`.

Đây là số file của hai thay đổi, trên một bài toán nhỏ, do một người làm. Đừng dùng chúng để đo công sức
([chương 32](32-so-sanh-ba-kien-truc.md#4-hai-thử-nghiệm-bằng-số)).

### Đi tắt thì sao

Làm cùng lượt "thêm nhiều dòng", tác giả thử thêm một kiểu viết ẩu: không gọi đường thêm dòng sẵn có mà thêm thẳng vào danh
sách dòng của đơn. Cả hai phía đều viết được như vậy, và compiler không phản đối bên nào.

- Không DDD, thêm thẳng vào `getLines()`: thêm trùng sản phẩm thì database chặn nhưng báo sai mã lỗi; thêm sản phẩm đã ngừng
  bán thì nhận 200, chỉ test bắt được.
- Có DDD, thêm thẳng vào `order.lines()`: danh sách đó không sửa được, nên hỏng 500 ngay lần chạy đầu.

Bản có DDD vẫn còn một cửa: `Order.restore` là công khai, gọi nó thì dựng được một đơn bỏ qua các quy tắc của đơn (value object
thì vẫn kiểm từng giá trị).

Và DDD không giữ được **thứ tự các bước**. Xoá `order.ensureCanBeConfirmed()` ở use case thì `Order` vẫn còn đủ mọi quy tắc,
mà đơn đã xác nhận bị thu tiền lần nữa. `Order` chặn được việc đổi trạng thái, không chặn được việc gọi cổng thanh toán trước
khi hỏi nó. Chuyện này đúng ở cả ba bản có DDD, và chỉ test use case đếm số lần thu mới bắt được
([chương 30](30-onion-co-va-khong-ddd.md#7-cố-tình-quên-một-luật)).

## 4. Tách ba nguồn lợi ích

Cái được:

| Được | Nguồn | Bằng chứng |
|------|-------|------------|
| Đổi cách lưu không đụng lõi | Kiến trúc | [Chương 32](32-so-sanh-ba-kien-truc.md#4-hai-thử-nghiệm-bằng-số) |
| Test use case không cần database | Kiến trúc | 35 test use case của `clean/without-ddd` chạy khoảng 0,2 giây ([chương 25](25-clean.md)) |
| Phụ thuộc sai chiều bị máy chặn | Kiến trúc | Chương 25, 27, 29 |
| Use case không còn đặt trạng thái | Model dày | 5 chỗ còn 0 |
| Giá trị sai không tạo ra được | Model dày, value object | `new Quantity(0)` ném lỗi |
| Test quy tắc chỉ cần một object | Model dày | Mục 1 |
| Chức năng mới dùng lại quy tắc | Model dày | Mục 3 |
| Đơn hàng không đụng được tồn kho | Riêng DDD: bounded context | Luật `ordering_uses_inventory_only_through_its_api` |
| Một chữ hai nghĩa được tách ra | Riêng DDD: bounded context | `Product` của kho, `ProductSnapshot` của đơn |
| Code nói bằng lời người bán | Ngôn ngữ chung (ý của DDD, dùng được cả khi không làm DDD) | `confirm`, `ship`, `cancel` |

Cái mất:

| Mất | Nguồn | Bằng chứng |
|-----|-------|------------|
| Nhiều file, nhiều chỗ chép dữ liệu | Kiến trúc | 39 file thành 79 đến 100 |
| Code lõi nhiều hơn 7 đến 11% | Model dày và bounded context | Mục 2 |
| Phải dịch giữa hai vùng | Bounded context | `InventoryApi`, `StockRequest`, `SellableProduct` |
| Dễ tin model quá mức | Model dày | Lỗ thu tiền hai lần ở mục 3 |
| Phải có người hiểu nghiệp vụ tham gia | Riêng DDD | Repo này không đo được: nghiệp vụ do tác giả tự đặt |

Phần lớn cái được đo được ở repo này đến từ hai nguồn đầu. Model dày lấy riêng được: [chương 15](15-model-biet-giu-luat.md) làm
nó ngay trên `n-layer`, không chia vùng nào.

Phần riêng của DDD thì một cửa hàng 14 quy tắc, một người viết, không đủ để đo. Lời khuyên quen thuộc là nó đáng giá khi
nghiệp vụ lớn, nhiều người, nhiều chữ dễ lẫn. Hãy coi đó là lời khuyên, không phải kết quả đo ở đây.

## 5. Bốn kiểu làm DDD nửa vời

**Chỉ có Entity và Repository.** Thư mục tên `domain`, class tên `Order`, nhưng quy tắc vẫn ở service.

<!-- minh hoạ -->
```java
if (order.getStatus() != OrderStatus.DRAFT) {
    throw new OrderNotEditableException(order.getOrderNumber());
}
order.getLines().add(line);
```

Chữa: đưa câu `if` vào `order.addLine(...)`, bỏ setter ([chương 15](15-model-biet-giu-luat.md#2-năm-bước-chuyển-mỗi-bước-vẫn-chạy-được)).

**Mỗi bảng một aggregate.** Có `OrderLineRepository`, vì có bảng `order_lines`.

<!-- minh hoạ -->
```java
orderLineRepository.save(new OrderLine(orderNumber, sku, quantity));
```

Dòng được lưu mà không ai hỏi đơn: đơn đã xác nhận vẫn thêm được, cột tổng tiền mà danh sách đơn đọc không được cập nhật. Chữa: dòng chỉ đi qua gốc là
`Order`, và chỉ gốc có repository ([chương 19](19-aggregate.md)).

**Mọi thứ thành sự kiện.** **Sự kiện** là một object báo "việc X vừa xảy ra" để chỗ khác phản ứng; chương 35 dạy kỹ.

<!-- minh hoạ -->
```java
events.publish(new LineAdded(orderNumber, sku, quantity)); // publish: phát sự kiện đi
// listener, đoạn code chờ nhận sự kiện ở một chỗ khác, mới tính lại tổng tiền
```

Giữa hai dòng đó đơn sai tổng, và đọc code không thấy ai tính. Chữa: việc phải đúng ngay thì gọi method trong cùng object; sự
kiện dành cho việc được phép đến trễ, như gửi email.

**Bảng từ viết xong để đó.** Tài liệu ghi người bán "xác nhận đơn", code viết:

<!-- minh hoạ -->
```java
orderService.processOrder(orderNumber, 2);
```

Người đọc phải đoán 2 nghĩa là gì, và từ điển thành thứ không ai tin. Chữa: tên method là từ trong bảng từ
([chương 12](12-ubiquitous-language.md)).

## 6. Khi nào không đáng

| Dấu hiệu | Làm gì |
|-------------------|--------|
| Không quy tắc nào phải được hai use case trở lên nhớ | Không cần model dày |
| Object gần như không có vòng đời: chỉ thêm, sửa, xem | Không DDD. Phần sản phẩm của cửa hàng gần như vậy, chỉ thêm một bước ngừng bán |
| Mỗi chữ chỉ có một nghĩa, ai trong nhóm cũng hiểu như nhau | Không chia bounded context |
| Không hỏi được người làm nghiệp vụ | Đừng vẽ ranh giới theo đoán; model dày thì vẫn làm được |
| Ứng dụng chỉ sống vài tháng | Viết ít lớp nhất, chấp nhận sau này khó sửa |

Ngược lại, đáng nghĩ tới khi: cùng một quy tắc phải nhớ ở nhiều chỗ, vòng đời nhiều trạng thái mà chuyển sai là mất tiền, hai
nhóm hiểu một chữ theo hai cách.

Không cần lấy cả bộ. Trong một dự án, phần đơn hàng có thể viết model dày, phần sản phẩm giữ thêm, sửa, xem. Và không cần đổi
kiến trúc để bắt đầu: chương 15 làm model dày ngay trên `n-layer`.

Bảng này là kinh nghiệm, rút từ một bài toán nhỏ. Nó không phải số đo.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| "Dùng DDD cho dễ thêm luật" | Thất vọng: số file phải sửa không giảm | Kỳ vọng đúng: quy tắc về đơn gom một chỗ, test rẻ |
| Tính lợi của kiến trúc cho DDD | Làm DDD để đổi database dễ, mà không cần DDD | Gán mỗi lợi ích một nguồn |
| Có model dày rồi bỏ test use case | Thứ tự các bước không ai canh | Test use case đếm việc làm ra ngoài hệ thống |
| Áp DDD cho mọi phần của hệ thống | Phần thêm, sửa, xem phình ra | Chọn phần có quy tắc |

## Bài tập

1. **Đếm chỗ so trạng thái.** Trong module use case của `clean/without-ddd`, đếm các chỗ lấy trạng thái đơn ra so (`!=` hoặc
   `switch`). Bản `clean/with-ddd` còn mấy chỗ, và use case hỏi đơn bằng cách nào?
2. **Đơn hàng bị đi vòng.** Giả sử ai đó viết `orderLineRepository.save(...)` như mục 5. Trong bảng 14 quy tắc ở
   [chương 2](02-bai-toan.md), kể ba quy tắc bị bỏ qua.
3. **Phần sản phẩm.** Theo bảng ở mục 6, phần sản phẩm của cửa hàng có đáng làm DDD không? Nêu dấu hiệu cho câu trả lời của bạn, rồi
   xét R5 và R13: mỗi quy tắc đặt ở đâu?

## Tự kiểm tra

1. Đổi kiến trúc và thêm DDD: cái nào đổi chỗ đặt quy tắc? Về kích thước thì sao?
2. Có DDD thì thêm một luật có rẻ hơn không?
3. Nêu một lợi ích đến từ kiến trúc, một từ model dày, một từ riêng DDD.
4. Model dày không giữ được điều gì?
5. Hai dấu hiệu cho thấy DDD không đáng công là gì?

Đáp án: [phụ lục đáp án, chương 33](phu-luc-dap-an.md#chương-33).

## Đọc thêm

- Martin Fowler, [AnemicDomainModel](https://martinfowler.com/bliki/AnemicDomainModel.html), 2003: vì sao model chỉ có
  getter, setter là chịu chi phí mà không được lợi.
- [Chương 34](34-domain-service-policy-specification.md): quy tắc không thuộc riêng object nào.
