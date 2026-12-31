# Chương 28: Hexagonal: có DDD thì thế nào, không có thì sao

## Mục tiêu

Đọc xong chương này, bạn:
- nói được DDD điền vào chỗ nào mà Hexagonal bỏ ngỏ;
- đọc được cây thư mục chia theo vùng nghiệp vụ, và biết mỗi port cũ đã về vùng nào;
- phân biệt được `InventoryApi` với một port vào;
- biết cái giá của cặp này bằng con số, và chỗ nào DDD không giúp.

[Chương 27](27-hexagonal.md) kết thúc bằng một câu hỏi bỏ ngỏ: kiến trúc nói rõ trong và ngoài, nhưng **bên trong lõi chia thế
nào?** Chương này đặt [hexagonal/without-ddd/](../hexagonal/without-ddd/) cạnh
[hexagonal/with-ddd/](../hexagonal/with-ddd/) để xem DDD trả lời ra sao: chia theo vùng nghiệp vụ trước, mỗi vùng có model và
port của mình.

Một lưu ý về mốc so sánh. Bản `with-ddd` hôm nay còn có khuyến mãi, sự kiện, email, điểm thưởng và báo cáo, sẽ học ở phần
sau. Để so cho công bằng, mọi con số trong chương lấy ở commit `e242aef`, lúc hai bản còn cùng tính năng. Code trích lấy từ
bản hôm nay, chỗ thuộc phần thêm được lược bằng `// ...`.

## 1. Cái gì giữ nguyên

| Giữ nguyên | Chi tiết |
|------------|----------|
| Sáu module | `domain`, `application`, ba `adapter-*`, `bootstrap` (ở mốc `e242aef`) |
| API và database | Cùng đường dẫn, cùng JSON, cùng 67 contract test |
| Chiều phụ thuộc | Adapter nhắc tên lõi, lõi không nhắc tên adapter |
| Port và adapter | Vẫn `...UseCase`, `...Repository`, `PaymentPort`, `Jpa...Adapter` |
| Số file ở bốn module ngoài lõi | 16, 17, 1 và 3, ở cả hai bản |

Dòng cuối đáng chú ý: thêm DDD vào một dự án Hexagonal **chỉ làm thêm file trong lõi**. Nội dung adapter có đổi, vì phải dịch
sang kiểu mới, nhưng không thêm file nào.

## 2. Hai cây thư mục cạnh nhau

Chạy đoạn này ở thư mục gốc của repo. Nó đếm file của module `application` ở hai bản, tại commit `e242aef`:

```bash
cay() {
  git ls-tree -r --name-only e242aef -- hexagonal/$1/application |
    grep '/src/main/.*\.java$' | grep -v package-info |
    sed 's|.*/com/example/shop/||; s|/[^/]*$||' | sort | uniq -c
}
echo "without-ddd:"; cay without-ddd
echo "with-ddd:";    cay with-ddd
```

```text
without-ddd:
     11 application/port/in
     10 application/port/out
     13 application/service
      5 application/view
with-ddd:
      3 application
      3 inventory/api
      2 inventory/application/port/in
      2 inventory/application/port/out
      4 inventory/application/service
      2 inventory/application/view
      2 ordering/application
      9 ordering/application/port/in
      6 ordering/application/port/out
     11 ordering/application/service
      2 ordering/application/view
```

`ordering` (đơn hàng) và `inventory` (sản phẩm, tồn kho) là hai
[bounded context](13-bounded-context.md#1-bounded-context). Trong mỗi vùng vẫn là `port/in`, `port/out`, `service`, `view`:
**Hexagonal lặp lại bên trong từng vùng**. `application` còn lại ba thứ cả hai vùng cùng cần.

Module `domain` cũng thế: từ một đống 19 file thành `ordering/domain`, `inventory/domain` và `sharedkernel`, phần
[dùng chung](14-context-map.md#4-shared-kernel).

### Mỗi port cũ về đâu

| Port của `without-ddd` | Ở `with-ddd` |
|------------------------|--------------|
| 9 port vào của đơn hàng | `ordering`, giữ nguyên tên |
| `ManageProductsUseCase`, `ManageStockUseCase` | `inventory`, giữ nguyên tên |
| `OrderRepository`, `OrderNumberGenerator`, `OrderSummaryQuery` | `ordering` |
| `PaymentPort`, `PaymentUnavailableException`, `PaymentAttemptRepository` | `ordering` |
| `ProductRepository`, `StockRepository` (đổi tên thành `StockItemRepository`) | `inventory` |
| `TransactionRunner`, `ConcurrentModificationException` | `application`, dùng chung |

Không port vào nào mới, không port nào mất. DDD không đổi những cuộc trò chuyện của lõi với bên ngoài. Nó đổi việc **ai trong
lõi được tham gia cuộc nào**.

## 3. Thêm dòng vào đơn

Việc làm ở đây giống hệt cặp Clean ([chương 26, mục 3](26-clean-co-va-khong-ddd.md#3-thêm-dòng-vào-đơn)): quy tắc từ use case
chuyển vào `Order`. Chỗ đáng nhìn ở Hexagonal là **use case cần những gì**, và constructor nói điều đó.

**Không DDD.** Đơn hàng cầm thẳng kho sản phẩm:

<!-- trích: hexagonal/without-ddd/application/src/main/java/com/example/shop/application/service/AddOrderLineService.java -->
```java
public AddOrderLineService(
        OrderRepository orders, ProductRepository products, TransactionRunner transaction) {
    // ...
}
```

**Có DDD.** Kho sản phẩm biến mất, thay bằng một cái cửa của vùng kia:

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/AddOrderLineService.java -->
```java
public AddOrderLineService(
        OrderRepository orders,
        InventoryApi inventory,
        // ...
        TransactionRunner transaction) {
    // ...
}
```

`OrderRepository` là port ra của chính vùng đơn hàng. `ProductRepository` giờ thuộc vùng kho, và đơn hàng không được nhắc tên
nó nữa.

## 4. Xác nhận đơn

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/ConfirmOrderService.java -->
```java
// Hỏi đơn trước, rồi mới giữ hàng, rồi mới thu tiền.
order.ensureCanBeConfirmed();
List<StockRequest> goods = StockRequests.from(order);
inventory.reserve(goods);

ChargeResult chargeResult =
        payment.charge(command.idempotencyKey(), order.total(), command.paymentToken());
```

So với [chương 27](27-hexagonal.md#8-đọc-code-từng-bước): tám dòng `if` thành `order.ensureCanBeConfirmed()`, và việc giữ hàng
thành `inventory.reserve(goods)`. Khoá đơn, tra key, thứ tự các bước, hai nhánh sau khi thu tiền thì y nguyên.

```mermaid
flowchart LR
    accTitle: Đơn hàng gọi sang kho qua InventoryApi. Mỗi vùng có port ra riêng
    subgraph O["ordering"]
        S["Use case<br/>đơn hàng"] --> OO(["Port ra<br/>đơn"])
    end
    subgraph I["inventory"]
        API(["Inventory<br/>Api"]) --> IS["Inventory<br/>Service"] --> IO(["Port ra<br/>kho"])
    end
    S --> API
```

Mũi tên là lời gọi lúc chạy. Hình không vẽ phía web: nó vào `ordering` qua 9 port vào, và vào `inventory` qua 2 port vào riêng
(quản lý sản phẩm, nhập hàng).

### InventoryApi: cửa dành cho vùng khác

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/inventory/api/InventoryApi.java -->
```java
public interface InventoryApi {

    /** Sản phẩm này bán được không, tên và giá hiện tại là gì (quy tắc R5). */
    SellableProduct getSellableProduct(Sku sku);

    /** Giữ hàng cho tất cả yêu cầu, hoặc không giữ gì (quy tắc R10). */
    void reserve(List<StockRequest> requests);

    /** Trả lại hàng đã giữ. */
    void release(List<StockRequest> requests);

    /** Hàng rời kho. */
    void deduct(List<StockRequest> requests);
}
```

Trông giống một port vào: interface của lõi, lõi hiện thực, người khác gọi. Nhưng khác ở ba chỗ.

| | Port vào | `InventoryApi` |
|---|----------|----------------|
| Ai gọi | Adapter, ở ngoài lõi | Use case của vùng khác, ở trong lõi |
| Nói bằng gì | `Command` vào, `View` ra | `StockRequest`, `SellableProduct`, `Sku` |
| Transaction | Use case phía sau tự mở | Chạy trong transaction của bên gọi |

Đây là Open Host Service ở [chương 14](14-context-map.md#3-một-cái-cửa-ba-cái-tên): vùng kho công bố một cửa và một bộ từ, rồi
được đổi bên trong tuỳ ý. Luật giữ nó:

<!-- trích: hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java -->
```java
@ArchTest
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

Luật kiến trúc của Hexagonal canh ranh giới **trong và ngoài**. Luật này canh ranh giới **giữa hai phần của bên trong**, thứ
Hexagonal không nói tới.

## 5. Test cùng một quy tắc

Quy tắc R4, "cộng dồn không quá 10.000". Code hai bài test giống cặp Clean
([chương 26, mục 5](26-clean-co-va-khong-ddd.md#5-test-cùng-một-quy-tắc)), nên chỉ so chỗ đặt:

| | Không DDD | Có DDD |
|---|-----------|--------|
| Module chứa test | `application` | `domain` |
| Cần dựng | `InMemoryShop` và các fake đứng thay port ra | Một object `Order` |
| Module `domain` có test không | Không, ở đó chỉ có dữ liệu | Có: `OrderTest`, `StockItemTest` |

Ở bản không DDD, `domain` không có gì để thử. Ở bản có DDD, chạy `./gradlew :hexagonal:with-ddd:domain:test` là thử được các
quy tắc mà không cần biên dịch `application`.

## 6. Thêm luật mới, thêm chức năng mới

Số của hai thử nghiệm trên cặp này, lấy từ [book/data/experiments.csv](../book/data/experiments.csv):

| | Không DDD | Có DDD |
|---|-----------|--------|
| Thêm luật "đơn không quá 100.000.000đ": file sửa và thêm | 4 và 1 | 4 và 1 |
| Trong đó thuộc lõi | 3 | 3 |
| Thêm chức năng "thêm nhiều dòng": file sửa và thêm | 3 và 4 | 2 và 3 |
| Trong đó thuộc lõi | 4 | 2 |

Trùng từng con số với cặp Clean ở [chương 26](26-clean-co-va-khong-ddd.md#6-thêm-luật-mới-thêm-chức-năng-mới). Ở hai thử
nghiệm này, khác biệt đến từ **cách viết lõi**, không đến từ việc chọn Clean hay Hexagonal.

## 7. Cố tình quên một luật

Mỗi lần thử xong, chạy `git restore hexagonal`. Chạy bằng `./gradlew -p hexagonal/<bản> check --continue`.

| Quên gì | Không DDD | Có DDD |
|---------|-----------|--------|
| Kiểm "đơn còn sửa được" khi thêm dòng | 3 test đỏ | Không test nào đỏ; `Order` vẫn chặn, chỉ mã lỗi có thể sai |
| Hỏi trạng thái trước khi thu tiền | 3 test đỏ | **Không test nào đỏ; đơn đã xác nhận bị thu tiền lần nữa** |
| Đơn hàng đi tắt tới kho dữ liệu tồn kho | Chuyện bình thường: không có vùng nào | 1 test đỏ |
| Controller tiêm thẳng `OrderRepository` | Cả build xanh | Cả build xanh |

Hai dòng đầu giống cặp Clean, giải thích ở [chương 26, mục 7](26-clean-co-va-khong-ddd.md#7-cố-tình-quên-một-luật).

Dòng thứ ba là của riêng DDD. Thêm vào `ShipOrderService`:

<!-- minh hoạ -->
```java
private com.example.shop.inventory.application.port.out.StockItemRepository shortcut;
```

```bash
./gradlew -p hexagonal/with-ddd check --continue
```

```text
ArchitectureRulesTest > ordering_uses_inventory_only_through_its_api FAILED
...
166 tests completed, 1 failed
```

Code **biên dịch được**: hai vùng chung một module Gradle. Ranh giới vùng do test giữ, không do compiler.

Dòng cuối là chỗ cả hai cùng hở: DDD chia bên trong lõi, không chặn được bên ngoài đi tắt vào port ra
([chương 27, mục 11](27-hexagonal.md#11-nhược-điểm)).

## 8. Được gì, mất gì

| Được | Bằng chứng | Nhờ đâu |
|------|------------|---------|
| Câu "cái này đặt đâu" có đáp án ở bên trong lõi | Vùng trước, loại sau, mục 2 | Bounded context, phần riêng của DDD |
| Đơn hàng không đụng được tồn kho | Luật ArchUnit, mục 7 | Bounded context |
| Đổi cách kho làm việc ít lan sang đơn hàng | Đơn hàng chỉ thấy bốn method của `InventoryApi` | Open Host Service |
| Use case không còn so hay đặt trạng thái đơn | 11 và 5 lời gọi `getStatus()`, `setStatus()` còn 0 | Model dày |
| Test quy tắc không cần fake | Mục 5 | Model dày |
| Chức năng mới không phải sửa use case cũ | Mục 6: 2 file lõi so với 4 | Model dày |

| Mất | Bằng chứng | Nhờ đâu |
|-----|------------|---------|
| Nhiều file hơn | 95 lên 108, cả 13 file ở lõi | Kiểu giá trị, lỗi riêng từng vùng, cửa giữa hai vùng |
| Code lõi nhiều hơn khoảng 7% | 920 lên 988 dòng code | Như trên |
| Phải dịch giữa hai vùng | `StockRequest`, `SellableProduct`, `ProductSnapshot`, `StockRequests` | Bounded context |
| Thêm một luật không rẻ hơn | Mục 6 | |
| Dễ tin quá mức vào model | Mục 7: thu tiền hai lần mà test xanh | |
| Thêm một hàng rào phải tự canh | Mục 7: chỉ ArchUnit giữ ranh giới vùng | Hai vùng chung module |

Số file và số dòng đếm bằng lệnh dưới đây, cùng cách lọc như chương 26, ở commit `e242aef`:

```bash
for p in without-ddd with-ddd; do
  for m in domain application; do
    n=$(git ls-tree -r --name-only e242aef -- hexagonal/$p/$m |
      grep '/src/main/.*\.java$' | grep -v package-info |
      while read f; do git show e242aef:$f; done |
      grep -vcE '^[[:space:]]*($|//|/\*|\*|import |package )')
    echo "$p/$m: $n dòng code"
  done
  n=$(git ls-tree -r --name-only e242aef -- hexagonal/$p | grep '/src/main/.*\.java$' | grep -vc package-info)
  echo "$p: $n file"
done
```

```text
without-ddd/domain: 276 dòng code
without-ddd/application: 644 dòng code
without-ddd: 95 file
with-ddd/domain: 402 dòng code
with-ddd/application: 586 dòng code
with-ddd: 108 file
```

## 9. Nên chọn bản nào

| Dấu hiệu của dự án | Nghiêng về |
|--------------------|-----------|
| Nhiều hệ thống ngoài, quy tắc bên trong ít | Hexagonal không DDD |
| Lõi nhỏ, một người nắm hết | Hexagonal không DDD |
| Hai nhóm dùng cùng một chữ với hai nghĩa, hay sửa đè lên nhau | Chia vùng |
| Cùng một quy tắc nhiều use case phải nhớ | Model dày, có hay không chia vùng |
| `service/` dài đến mức không ai biết class nào thuộc việc gì | Chia vùng |

Bảng này là kinh nghiệm, không phải số đo.

Hai quyết định này độc lập. Hexagonal trả lời "cái gì ở ngoài lõi". DDD trả lời "trong lõi chia thế nào". Bạn có thể lấy một
trong hai, và repo này có đủ để so.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Chia vùng theo bảng database | Vùng nào cũng phải gọi vùng kia liên tục | Chia theo lời người làm nghiệp vụ ([chương 13](13-bounded-context.md)) |
| `InventoryApi` trả thẳng `StockItem` | Đơn hàng lại dính vào model của kho | Trả kiểu riêng của cửa, như `SellableProduct` |
| Coi port vào và cửa giữa hai vùng là một | Use case đơn hàng phải nói bằng `Command` dành cho web | Cửa riêng cho vùng khác |
| Để `sharedkernel` phình ra | Hai vùng dính nhau qua cửa sau | Chỉ giữ thứ cả hai thật sự hiểu giống nhau |
| Chia vùng rồi không viết luật canh | Sau vài tháng import chéo khắp nơi | Luật ArchUnit, hoặc mỗi vùng một module |

## Bài tập

Bài nào sửa code thì làm xong chạy `git restore hexagonal`.

1. **Đoán port về đâu.** Che bảng ở mục 2. Liệt kê các file trong `port/out/` của `hexagonal/without-ddd`, ghi vùng cho từng
   file, rồi đối chiếu với `hexagonal/with-ddd`.
2. **Bản hôm nay.** Trong đoạn lệnh ở mục 2, đổi `e242aef` thành `HEAD`. Vùng nào mới xuất hiện? Đọc
   [README của bản with-ddd](../hexagonal/with-ddd/README.md) và đoán mỗi vùng lo việc gì.
3. **Đi tắt từ web.** Ở bản `with-ddd`, viết thêm một luật vào `ArchitectureRulesTest` sao cho `adapter-in-web` không được
   nhắc tên gì trong các package `port.out`. Thử nó bằng cách tiêm `OrderRepository` vào `OrderController`.
4. **Thêm một câu hỏi qua cửa.** Đơn hàng muốn biết một sản phẩm còn bao nhiêu hàng bán được. Bạn thêm method vào đâu, nó
   trả kiểu gì, và luật nào sẽ đỏ nếu bạn trả `StockItem`?

## Tự kiểm tra

1. Hexagonal bỏ ngỏ câu hỏi nào, và DDD trả lời thế nào?
2. `InventoryApi` khác một port vào ở ba chỗ nào?
3. 13 file thêm nằm ở đâu? Vì sao số file adapter không đổi?
4. Vì sao đi tắt sang vùng kho vẫn biên dịch được?
5. Ở việc xác nhận đơn, điều gì DDD không bảo vệ được?

Đáp án: [phụ lục đáp án, chương 28](phu-luc-dap-an.md#chương-28).

## Đọc thêm

- Chương 29 đang được viết: kiến trúc thứ ba, Onion. Trong lúc chờ, có [bản ngắn về Onion](khai-niem/3-onion.md).
- [README của hexagonal/with-ddd](../hexagonal/with-ddd/README.md): đường đọc code theo khái niệm.
