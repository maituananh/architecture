# Chương 26: Clean: có DDD thì thế nào, không có thì sao

## Mục tiêu

Đọc xong chương này, bạn:
- nói được ba điều DDD thay đổi trong bản Clean, và hai điều nó không thay đổi;
- chỉ ra được cùng một quy tắc nằm ở đâu trong mỗi bản, bằng code thật;
- biết cái giá của việc thêm DDD, bằng con số;
- biết một loại lỗi mà model dày (chương 15) **không** chặn được.

[Chương 25](25-clean.md) đọc bản [clean/without-ddd/](../clean/without-ddd/). Chương này đặt nó cạnh
[clean/with-ddd/](../clean/with-ddd/): cùng cửa hàng, cùng kiến trúc, khác ở cách viết phần lõi. Phần lõi đó là thứ bạn đã
học ở phần III và IV.

Bài học riêng của cặp này: **quy tắc chuyển từ Interactor về Entities**. Chương 25 đã nói bản `without-ddd` cố ý lệch bản gốc ở
đúng chỗ này. Bản `with-ddd` quay về gần với ý của Martin hơn.

## 1. Cái gì giữ nguyên

| Giữ nguyên | Chi tiết |
|------------|----------|
| Bốn module và Dependency Rule | `entities`, `use-cases`, `interface-adapters`, `bootstrap` |
| API và database | Cùng đường dẫn, cùng JSON, cùng 67 contract test |
| Tên các vai | Controller, Input Boundary, Interactor, Gateway, Output Boundary, Presenter |
| Cách đi ra qua presenter | `ConfirmOrderPresenter` hai bản giống nhau, trừ các dòng `import` |
| Transaction | Interactor vẫn nhờ `TransactionRunner`, và vẫn giữ đơn cùng tồn kho trong một transaction |

Nhìn từ ngoài vào, không phân biệt được hai bản. Khác biệt bắt đầu ở `entities` và `use-cases`; vòng ngoài đổi theo để dịch
sang các kiểu mới. Tóm tắt cái đổi và cái giữ ở [cuối mục 8](#ba-điều-đổi-hai-điều-không).

## 2. Hai cây thư mục cạnh nhau

Chạy đoạn này ở thư mục gốc của repo. Nó đếm số file trong từng thư mục của hai module lõi:

```bash
for p in clean/without-ddd clean/with-ddd; do
  echo "== $p"
  (cd $p && find entities/src/main use-cases/src/main -name '*.java' ! -name package-info.java |
    sed -E 's|/src/main/java/com/example/shop||; s|/[^/]*$||' | sort | uniq -c)
done
```

```text
== clean/without-ddd
      7 entities/entities
     12 entities/entities/exception
     13 use-cases/usecases/boundary
     10 use-cases/usecases/gateway
     13 use-cases/usecases/interactor
      5 use-cases/usecases/model
== clean/with-ddd
      7 entities/inventory/domain
     14 entities/ordering/domain
      4 entities/sharedkernel
      3 use-cases/application
      3 use-cases/inventory/api
      2 use-cases/inventory/application/boundary
      2 use-cases/inventory/application/gateway
      4 use-cases/inventory/application/interactor
      2 use-cases/inventory/application/model
      2 use-cases/ordering/application
     11 use-cases/ordering/application/boundary
      6 use-cases/ordering/application/gateway
     11 use-cases/ordering/application/interactor
      2 use-cases/ordering/application/model
```

Bản không DDD chia theo **loại class**: mọi entity một chỗ, mọi interactor một chỗ. Bản có DDD chia theo **vùng nghiệp vụ**
trước, rồi mới chia theo loại: `ordering` (đơn hàng) và `inventory` (sản phẩm, tồn kho) là hai
[bounded context](13-bounded-context.md#1-bounded-context), `sharedkernel` là phần
[dùng chung](14-context-map.md#4-shared-kernel) của hai bên. Thư mục `use-cases/application` giữ ba thứ cả hai vùng cùng cần:
`TransactionRunner`, `ConcurrentModificationException` và `PageResult`.

```mermaid
flowchart LR
    accTitle: Hai vùng của bản có DDD. Ordering chỉ nói chuyện với Inventory qua InventoryApi
    O["<b>ordering</b><br/>đơn hàng"] --> A(["InventoryApi"])
    I["<b>inventory</b><br/>sản phẩm, tồn kho"] -.-> A
    O --> K["<b>sharedkernel</b><br/>Money, Sku"]
    I --> K
```

Ô bo tròn là interface, nét đứt nghĩa là hiện thực. `InventoryApi` là cái cửa đã nói ở
[chương 14](14-context-map.md#3-một-cái-cửa-ba-cái-tên), có bốn việc: hỏi một sản phẩm có bán không, giữ hàng, trả hàng,
xuất hàng. `InventoryService` bên `inventory` hiện thực nó. `ordering` không được nhắc tên class nào khác của `inventory`, và `inventory` không biết `ordering`
tồn tại. Hai vùng vẫn chung một module `entities` và một module `use-cases`, nên ranh giới giữa chúng không do compiler giữ mà
do ArchUnit: bản này có 11 luật kiến trúc, bản kia 6.

## 3. Thêm dòng vào đơn

Cùng một việc, trong cùng một class tên `AddOrderLineInteractor`.

**Không DDD.** Interactor tự kiểm tra từng quy tắc:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/AddOrderLineInteractor.java -->
```java
Order order =
        orders.findByNumber(command.orderNumber())
                .orElseThrow(() -> new OrderNotFoundException(command.orderNumber()));
if (order.getStatus() != OrderStatus.DRAFT) {
    throw new OrderNotEditableException(order.getOrderNumber());
}
Product product =
        products.findBySku(command.sku())
                .orElseThrow(() -> new ProductNotFoundException(command.sku()));
if (product.isDiscontinued()) {
    throw new ProductDiscontinuedException(command.sku());
}

Optional<OrderLine> existingLine =
        order.getLines().stream()
                .filter(line -> line.getSku().equals(command.sku()))
                .findFirst();
// Cộng bằng long để số lượng quá lớn không bị tràn thành số âm.
long newQuantity =
        (long) existingLine.map(OrderLine::getQuantity).orElse(0) + command.quantity();
if (command.quantity() < 1 || newQuantity > MAX_QUANTITY_PER_LINE) {
    throw new QuantityLimitExceededException(MAX_QUANTITY_PER_LINE);
}
// ... thêm dòng mới, hoặc sửa số lượng dòng cũ
OrderTotals.recalculate(order);
orders.save(order);
return OrderOutput.from(order);
```

**Có DDD.** Interactor hỏi và nhờ:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/AddOrderLineInteractor.java -->
```java
@Override
public OrderOutput addLine(AddOrderLineInput command) {
    return transaction.call(
            () -> {
                Order order = Orders.find(orders, command.orderNumber());
                // Đơn không sửa được thì dừng luôn, khỏi hỏi Inventory.
                order.ensureEditable();
                SellableProduct product =
                        inventory.getSellableProduct(new Sku(command.sku()));
                order.addLine(
                        new ProductSnapshot(product.sku(), product.name(), product.price()),
                        new Quantity(command.quantity()));
                return OrderOutput.from(orders.save(order));
            });
}
```

(`Orders` là một class nhỏ, gói việc tìm đơn và ném lỗi khi không thấy.)

Quy tắc không biến mất. Chúng chuyển vào `Order`:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
public void addLine(ProductSnapshot product, Quantity quantity) {
    ensureEditable();
    int index = indexOf(product.sku());
    if (index < 0) {
        requireWithinLimit(quantity);
        lines.add(
                new OrderLine(product.sku(), product.name(), product.unitPrice(), quantity));
    } else {
        OrderLine existing = lines.get(index);
        Quantity total = existing.quantity().add(quantity);
        requireWithinLimit(total);
        lines.set(index, existing.withQuantity(total));
    }
}
```

| Việc phải làm | Không DDD | Có DDD |
|---------------|-----------|--------|
| Đơn có sửa được không (R2) | Interactor tự so `getStatus()` | `order.ensureEditable()` |
| Sản phẩm còn bán không (R5) | Interactor tự hỏi `isDiscontinued()` | `inventory.getSellableProduct(...)` |
| Số lượng từ 1 trở lên (R4) | Interactor tự so | `new Quantity(...)` từ chối số nhỏ hơn 1 |
| Trùng sản phẩm thì cộng dồn (R7) | Interactor tự tìm dòng cũ | Trong `order.addLine(...)` |
| Tối đa 10.000 mỗi dòng (R4) | Interactor giữ con số | `Order` giữ con số |
| Tính lại tổng tiền (R8) | Interactor phải nhớ gọi `recalculate` | Không cần nhớ: `total()` tính từ các dòng mỗi lần được hỏi |

Hai chữ mới trong code, đều đã học:

- `Quantity` là [value object](16-value-object.md#1-value-object): đã tạo được thì chắc chắn đúng.
- `ProductSnapshot` là cách `ordering` nhìn một sản phẩm: tên và giá lúc khách chọn. `SellableProduct` là cách `inventory` kể
  về nó. Interactor dịch từ cái này sang cái kia.

## 4. Xác nhận đơn

Vẫn bảy bước. So với [hình ở chương 25](25-clean.md#7-đi-theo-một-request-xác-nhận-đơn), hai ô vàng đã chuyển từ Interactor
sang `Order`, và có thêm một cột cho nó.

```mermaid
sequenceDiagram
    accTitle: Xác nhận đơn ở bản có DDD. Ô vàng, chỗ quy tắc của đơn được kiểm, nằm trên cột Order
    participant C as Controller
    participant S as Interactor
    participant O as Order
    participant I as Inventory<br/>Api
    participant P as Cổng<br/>thanh toán
    participant D as Database
    C->>S: confirm
    rect rgb(238, 241, 245)
    S->>D: 1. Khoá đơn
    S->>D: 2. Tra key
    S->>O: ensureCanBe<br/>Confirmed
    Note over O: 3. Kiểm tra đơn
    S->>I: 4. Giữ hàng
    S->>P: 5. Thu tiền
    S->>O: confirm
    Note over O: 6. Đổi trạng thái
    S->>D: 7. Lưu đơn và key
    end
    S-->>C: qua presenter
```

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/ConfirmOrderInteractor.java -->
```java
// Hỏi đơn trước, rồi mới giữ hàng, rồi mới thu tiền.
order.ensureCanBeConfirmed();
List<StockRequest> goods = StockRequests.from(order);
inventory.reserve(goods);

ChargeResult chargeResult =
        payment.charge(input.idempotencyKey(), order.total(), input.paymentToken());

return switch (chargeResult) {
    case ChargeResult.Approved(String paymentReference) -> {
        order.confirm(paymentReference);
        paymentAttempts.save(
                PaymentAttempt.approved(
                        input.idempotencyKey(), order.number(), paymentReference));
        yield confirmed(orders.save(order));
    }
    // ...
};
```

Cái ngắn đi:

- Tám dòng `if` của bước 3 còn một lời gọi, `order.ensureCanBeConfirmed()`.
- `setStatus` rồi `setPaymentReference` thành `order.confirm(paymentReference)`. Không thể đổi cái này mà quên cái kia.

Cái y nguyên, và chiếm phần lớn method: mở transaction, khoá đơn, tra key, giữ hàng trước khi thu tiền, rẽ hai nhánh, ghi
`PaymentAttempt`. Đó là việc **điều phối**, và DDD không nhận nó khỏi use case. Đếm dòng code, không tính chú thích, dòng trống và `import`, file giảm từ 85 xuống 72 dòng.

Cũng có thứ **thêm ra**. Giữ hàng giờ là chuyện của vùng khác, nên đơn hàng phải được dịch sang lời của vùng đó:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/StockRequests.java -->
```java
static List<StockRequest> from(Order order) {
    return order.lines().stream()
            .map(line -> new StockRequest(line.sku(), line.quantity()))
            .toList();
}
```

## 5. Test cùng một quy tắc

Quy tắc R4, "cộng dồn không quá 10.000", ở hai bản.

**Không DDD.** Quy tắc nằm trong interactor, nên phải dựng interactor, và muốn thế phải dựng cả một cửa hàng giả:

<!-- trích: clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/DraftOrderTest.java -->
```java
shop.product("AO", 200_000);
String orderNumber = shop.draftOrderWith("AO", 9_999);

for (int quantity : new int[] {2, 0, -1, Integer.MAX_VALUE}) {
    assertThatThrownBy(() -> shop.addLine(orderNumber, "AO", quantity))
            .as("thêm %d", quantity)
            .isInstanceOf(QuantityLimitExceededException.class);
}
```

`shop` là `InMemoryShop`: các [fake](07-kiem-thu.md#2-đồ-đóng-thế-test-double) đứng thay mọi gateway, 9 file, hơn 400 dòng.

**Có DDD.** Quy tắc nằm trong `Order`, nên chỉ cần một `Order`:

<!-- trích: clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java -->
```java
order.addLine(shirt, new Quantity(9_999));

assertThatThrownBy(() -> order.addLine(shirt, new Quantity(2)))
        .isInstanceOf(QuantityLimitExceededException.class);
assertThat(order.lines().getFirst().quantity()).isEqualTo(new Quantity(9_999));
```

Khác biệt là **công dựng**, không phải tốc độ: cả hai đều chạy trong chưa tới nửa giây. Bản có DDD vẫn có cửa hàng giả, cho
những test của use case.

## 6. Thêm luật mới, thêm chức năng mới

Hai thử nghiệm, làm trên nhánh riêng của từng bản, không nằm trên `main`. Số đầy đủ ở
[book/data/experiments.csv](../book/data/experiments.csv).

### Thêm luật: tổng tiền một đơn không quá 100.000.000đ

| | Không DDD | Có DDD |
|---|-----------|--------|
| File sửa, file thêm | 4 và 1 | 4 và 1 |
| Trong đó thuộc lõi | 3 | 3 |
| Số chỗ viết luật | 1 | 1 |
| Test cũ đỏ | 2 test đơn vị, 1 contract test | 1 test đơn vị, 1 contract test |

Test cũ đỏ vì dữ liệu của chúng có đơn vượt trần, không phải vì code sai.

Con số gần như nhau. **DDD không làm việc thêm một luật tốn ít file hơn.** Cái khác là luật nằm ở đâu. Bản không DDD thêm câu
kiểm vào use case:

<!-- minh hoạ -->
```java
OrderTotals.recalculate(order);
if (order.getTotal() > MAX_ORDER_TOTAL) {
    throw new OrderTotalLimitExceededException(MAX_ORDER_TOTAL);
}
```

Bản có DDD thêm vào `Order`, và gọi từ cả hai nhánh của `addLine`:

<!-- minh hoạ -->
```java
private void requireTotalWithinLimit(Money addedAmount) {
    if (total().add(addedAmount).amount() > MAX_ORDER_TOTAL) {
        throw new OrderTotalLimitExceededException(MAX_ORDER_TOTAL);
    }
}
```

`addedAmount` là số tiền sắp thêm; dòng đã có thì tính bằng giá cũ của dòng đó (R7).

Ở bản không DDD, luật giữ được vì hôm nay chỉ một use case thêm tiền vào đơn. Ở bản có DDD, use case nào thêm tiền cũng phải
đi qua `addLine`.

### Thêm chức năng: thêm nhiều dòng một lần

| | Không DDD | Có DDD |
|---|-----------|--------|
| File sửa, file thêm | 3 và 4 | 2 và 3 |
| Trong đó thuộc lõi | 4 | 2 |

Đây là lúc khác biệt hiện ra. Bản có DDD gọi `order.addLine` nhiều lần, xong. Bản không DDD phải **mở use case cũ ra**, tách
phần thêm dòng thành một class dùng chung, để hai use case không chép quy tắc của nhau.

Đừng đọc số file quá xa. Một phần chênh lệch đến từ việc Clean để mỗi việc một class, nên phần dùng chung thành thêm file.
Cùng thử nghiệm này trên Onion (chương 29, 30), nơi các use case về đơn được gom vào một class, hai bản đều đụng 2 file lõi. Cái chắc chắn khác là bản không DDD phải sửa một use case đang
chạy tốt.

## 7. Cố tình quên một luật

Mục này trả lời câu hỏi hay bị trả lời quá lạc quan: model dày có bảo vệ bạn không?

### Quên kiểm "đơn còn sửa được"

Sau mỗi lần thử ở mục này, chạy `git restore clean`.

Xoá câu kiểm trong `AddOrderLineInteractor`, rồi chạy `./gradlew -p clean/without-ddd check --continue` hoặc
`./gradlew -p clean/with-ddd check --continue`.

| Bản | Xoá gì | Kết quả |
|-----|--------|---------|
| Không DDD | Ba dòng `if (order.getStatus() != OrderStatus.DRAFT)` | 3 test đỏ: 1 test use case, contract test C7 và C10 |
| Có DDD | Dòng `order.ensureEditable();` | Không test nào đỏ. Đơn vẫn không sửa được |

Ở bản có DDD, `addLine` tự gọi `ensureEditable()`, nên dữ liệu vẫn an toàn. Đây là model dày làm đúng việc của nó. Nhưng
dòng trong interactor không thừa hẳn: thiếu nó, thêm một mã không tồn tại vào đơn đã xác nhận sẽ báo `PRODUCT_NOT_FOUND`
thay vì `ORDER_NOT_EDITABLE`, vì interactor hỏi Inventory trước. [Chương 15](15-model-biet-giu-luat.md#2-năm-bước-chuyển-mỗi-bước-vẫn-chạy-được)
đã chỉ ra chỗ này.

### Quên hỏi "đơn có xác nhận được không" trước khi thu tiền

| Bản | Xoá gì | Kết quả |
|-----|--------|---------|
| Không DDD | Câu `if` trạng thái trong `ConfirmOrderInteractor` | 3 test đỏ: 1 test use case, contract test C11 và X3 |
| Có DDD | Dòng `order.ensureCanBeConfirmed();` | 1 test use case đỏ: test R3 |

Bạn đã gặp lỗi này ở [chương 15](15-model-biet-giu-luat.md#2-năm-bước-chuyển-mỗi-bước-vẫn-chạy-được), trên `n-layer`. Đổi kiến
trúc không làm nó biến mất. Thiếu dòng hỏi, gọi xác nhận lần thứ hai cho một đơn đã xác nhận, với key mới, thì:

1. Giữ hàng lần nữa.
2. **Thu tiền lần nữa.**
3. `order.confirm(...)` thấy đơn đã `CONFIRMED`, ném lỗi. Transaction rollback: hàng được trả lại, khách nhận 409.

Database sạch, mã trả về đúng, nên contract test C11 hài lòng. Nhưng rollback không lấy lại được tiền đã thu. Lúc mới viết
chương này, bản có DDD xoá dòng đó mà vẫn `BUILD SUCCESSFUL`: không test nào đếm số lần thu. Tác giả thêm một test như vậy,
và nó đỏ với hai lần thu 400.000đ. Đây là phần kiểm của nó:

<!-- trích: clean/with-ddd/use-cases/src/test/java/com/example/shop/ordering/OrderUseCaseTest.java -->
```java
        assertThatThrownBy(() -> shop.confirm(orderNumber, "key-2"))
                .isInstanceOf(InvalidOrderStateException.class);

        // Mã lỗi và database đúng vẫn chưa đủ: rollback không lấy lại được tiền đã thu.
        assertThat(shop.payment.chargedAmounts).containsExactly(400_000L);
```

Model giữ được **trạng thái** của đơn. Nó không giữ được **thứ tự** giữa việc hỏi và việc làm ra ngoài hệ thống. Thứ tự đó là
của use case, nên phải có test của use case canh nó, và test đó phải đếm số lần thu chứ không chỉ xem mã lỗi.

Một lỗ khác: trong [StockItem](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java), bỏ câu
`if` giữ R9 thì cả bộ test vẫn xanh. Luật viết trong model không tự thành luật được test.

### Quên khi thêm chức năng mới

Trong thử nghiệm thêm nhiều dòng, tác giả cũng thử đi tắt: ghi thẳng vào danh sách dòng.

| Bản | Compiler | Chuyện gì xảy ra |
|-----|----------|------------------|
| Không DDD: `order.getLines().add(...)` | Cho qua | Thêm trùng sản phẩm thì ràng buộc unique của database chặn, nhưng báo 409 `CONCURRENT_MODIFICATION`, gây hiểu lầm. Thêm sản phẩm đã ngừng bán thì nhận 200, chỉ test bắt được |
| Có DDD: `order.lines().add(...)` | Cho qua | `lines()` trả một bản chép không sửa được, nên hỏng 500 ngay lần chạy đầu, cả với dữ liệu đúng |

Bản có DDD không chặn được lúc biên dịch, nhưng hỏng to và sớm. Vẫn còn một cửa lách: `Order.restore(...)` phải `public` để
gateway dựng lại đơn, và ai cũng gọi được.

## 8. Được gì, mất gì

| Được | Bằng chứng | Nhờ đâu |
|------|------------|---------|
| Interactor không còn so hay đặt trạng thái đơn | 7 chỗ so và 5 chỗ đặt, còn 0 (chương 25 đếm 11 lời `getStatus()`: 7 chỗ so này, và 4 lời chỉ để ghép trạng thái vào câu báo lỗi). Muốn hỏi thì hỏi bằng câu nghiệp vụ, như `isPaidAndNotShipped()` | Model dày |
| Interactor ngắn hơn | `use-cases` từ 659 xuống 595 dòng code | Model dày |
| Đơn đang có không bị đặt trạng thái tuỳ ý | `Order` không có setter; luật ArchUnit `entities_have_no_setters`. Trừ cửa `restore`, mục 7 | Model dày |
| Giá trị sai không tạo ra được | `new Quantity(0)` ném lỗi ngay | Value object |
| Test quy tắc chỉ cần một object | Mục 5 | Model dày |
| Chức năng mới dùng lại quy tắc, không phải sửa use case cũ | Thêm nhiều dòng, mục 6 | Model dày |
| Đơn hàng không đụng được tồn kho | Luật ArchUnit `ordering_uses_inventory_only_through_its_api` | Bounded context, phần riêng của DDD |
| Code nói bằng lời người bán | `confirm`, `markPaymentFailed`, `ship` | Ngôn ngữ chung: ý của DDD, dùng được cả khi không làm DDD |

| Mất | Bằng chứng | Nhờ đâu |
|-----|------------|---------|
| Code lõi nhiều hơn khoảng 8% | 935 lên 1.010 dòng code: `entities` tăng từ 276 lên 415, `use-cases` giảm từ 659 xuống 595 | Kiểu giá trị, lỗi riêng từng vùng, kiểm tra trong entity |
| Nhiều file hơn | 100 lên 113 | Như trên |
| Phải dịch giữa hai vùng | `InventoryApi`, `SellableProduct`, `StockRequest`, `ProductSnapshot`, `StockRequests` | Bounded context |
| Thêm một luật không rẻ hơn | Mục 6: cùng 4 file sửa, 1 file thêm | |
| Dễ tin quá mức vào model | Mục 7: model còn đủ mà đơn vẫn bị thu tiền hai lần | |

Số file và số dòng code đếm bằng lệnh dưới đây. Lệnh `grep -v` bỏ dòng trống, chú thích, `import` và `package`, vì bản có DDD
nhiều chú thích dạy học hơn hẳn:

```bash
for p in clean/without-ddd clean/with-ddd; do
  for m in entities use-cases; do
    echo "$p/$m: $(find $p/$m/src/main -name '*.java' ! -name package-info.java | xargs cat |
      grep -vE '^[[:space:]]*($|//|/\*|\*|import |package )' | wc -l) dòng code"
  done
  echo "$p: $(find $p -path '*/src/main/*' -name '*.java' ! -name package-info.java | wc -l) file"
done
```

```text
clean/without-ddd/entities: 276 dòng code
clean/without-ddd/use-cases: 659 dòng code
clean/without-ddd: 100 file
clean/with-ddd/entities: 415 dòng code
clean/with-ddd/use-cases: 595 dòng code
clean/with-ddd: 113 file
```

### Ba điều đổi, hai điều không

- **DDD thay đổi ba điều** trong Clean: quy tắc chuyển vào entity; giá trị và hành động mang kiểu và tên của nghiệp vụ; lõi chia
  theo vùng, có cửa giữa các vùng. Hai điều đầu làm được cả khi không theo DDD.
- **DDD không thay đổi hai điều**: chiều phụ thuộc cùng các vai của Clean; và việc điều phối trong use case, gồm cả thứ tự các
  bước.

## 9. Nên chọn bản nào

| Dấu hiệu của dự án | Nghiêng về |
|--------------------|-----------|
| Mỗi quy tắc chỉ một use case cần tới | Không DDD |
| Cùng một quy tắc nhiều use case phải nhớ | Có DDD, ít nhất là model dày |
| Phần lớn là thêm, sửa, xem | Không DDD |
| Vòng đời nhiều trạng thái, chuyển sai là mất tiền | Có DDD, kèm test use case cho thứ tự các bước |
| Hai nhóm dùng cùng một chữ với hai nghĩa | Có DDD: chia vùng |
| Chưa ai trong nhóm hỏi được người làm nghiệp vụ | Chưa đủ để làm DDD; model dày thì vẫn làm được |

Bảng này là kinh nghiệm, không phải số đo.

Hai việc này tách được. Bạn có thể đưa quy tắc vào entity, như [chương 15](15-model-biet-giu-luat.md) đã làm ngay trên
N-Layer, mà không chia vùng nào. Phần lớn những cái được ở bảng trên đến từ việc đó.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Nghĩ entity tự kiểm tra rồi thì use case khỏi cần nghĩ thứ tự | Gọi ra ngoài trước khi biết việc có được phép | Hỏi model trước, gọi ra ngoài sau, và test đúng thứ tự đó |
| Chuyển method vào entity nhưng vẫn để setter | Có hai đường đổi trạng thái, đường cũ không kiểm gì | Bỏ setter, canh bằng ArchUnit |
| Interactor hỏi trạng thái rồi tự quyết, qua một getter mới | Quy tắc lại chạy ra ngoài model | Đưa câu hỏi vào model dưới một cái tên nghiệp vụ, như `isPaidAndNotShipped()` |
| Đơn hàng dùng thẳng `StockItem` cho tiện | Hai vùng dính lại, đổi tồn kho là đổi đơn hàng | Đi qua `InventoryApi` |
| Thêm DDD cho phần quản lý sản phẩm "cho đồng bộ" | Thêm file mà không thêm quy tắc nào được giữ | Phần đơn giản thì viết đơn giản |

## Bài tập

Bài nào sửa code thì làm xong chạy `git restore clean`, và xoá những file bạn đã thêm.

1. **Tự viết test đếm số lần thu.** Trong `OrderUseCaseTest` của `clean/with-ddd`, xoá method
   `neverChargesAConfirmedOrderAgain`. Xoá luôn dòng `order.ensureCanBeConfirmed();` trong `ConfirmOrderInteractor`, rồi chạy
   `./gradlew :clean:with-ddd:use-cases:test` để thấy nó xanh. Viết một test đỏ lúc này và xanh khi trả dòng đó lại.
   `shop.payment.chargedAmounts` ghi mọi lần thu. [Chương 15](15-model-biet-giu-luat.md#bài-tập) có bài cùng ý trên `n-layer`.
2. **Thêm lại setter.** Thêm `public void setStatus(OrderStatus newStatus)` vào `Order` của `clean/with-ddd`. Đoán xem cái gì
   chặn, rồi chạy `./gradlew -p clean/with-ddd check --continue`.
3. **Đi tắt sang vùng khác.** Trong `ConfirmOrderInteractor` của `clean/with-ddd`, thêm một field kiểu
   `com.example.shop.inventory.domain.StockItem`. Code có biên dịch không? Chạy lệnh ở bài 2.
4. **Luật không ai canh.** Bỏ câu `if` trong method `change` của `StockItem`, chạy lệnh ở bài 2, rồi viết một test trong
   `StockItemTest` để lần sau bị bắt.

## Tự kiểm tra

1. Ba điều DDD thay đổi trong bản Clean là gì, và hai điều nó không thay đổi?
2. Vì sao xoá `order.ensureEditable()` không sao, mà xoá `order.ensureCanBeConfirmed()` thì mất tiền?
3. Vì sao thử nghiệm thêm một luật cho số file bằng nhau, còn thử nghiệm thêm chức năng thì khác?
4. `ordering` cần giữ hàng. Nó biết gì về `inventory`?
5. Trong bảng "Được", những dòng nào bạn vẫn có được nếu không chia vùng nghiệp vụ nào?

Đáp án: [phụ lục đáp án, chương 26](phu-luc-dap-an.md#chương-26).

## Đọc thêm

- [Chương 27](27-hexagonal.md): kiến trúc thứ hai, Hexagonal.
- Robert C. Martin, [The Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html),
  2012, đoạn về Entities.
- Bản ngắn của cùng so sánh này: [C16 trong bản ngắn về Clean](khai-niem/4-clean.md).
