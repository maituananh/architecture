# Chương 32: Những việc ngày nào cũng làm

## Mục tiêu

Đọc xong chương này, bạn:
- chỉ được thêm, sửa, tìm, xoá mềm và nhập kho nằm ở class nào trong Clean, Hexagonal, Onion;
- đoán được thêm một trường thì phải mở những file nào, và chỗ nào compiler không nhắc;
- hiểu vì sao danh sách đơn được đi đường tắt;
- phân được ba loại lỗi, mỗi loại chặn ở đâu;
- nói được lõi đòi khoá bằng cách nào khi nó không biết JPA.

Sách về kiến trúc thường dừng ở "xác nhận đơn". Phần lớn ngày làm việc của bạn lại là thêm một cái cột, một màn hình danh sách,
một mã lỗi. Chương này đi qua đúng những việc đó, trên ba bản `without-ddd`. Ba bản `with-ddd` đặt chúng ở chỗ tương tự, chia
thêm theo vùng `ordering` và `inventory`, và khác vài chi tiết: `Product` ở đó không có setter, sửa thì tạo object mới.

Một request đi qua bốn chỗ, và mỗi câu hỏi trong chương gắn với một hay vài chỗ đó:

```mermaid
flowchart LR
    accTitle: Một request đi qua những đâu. Mũi tên liền là "gọi", mũi tên đứt là "hiện thực"
    W["Web<br/>kiểm định dạng,<br/>đổi lỗi ra HTTP"] --> U["Use case<br/>quy tắc,<br/>đòi khoá"]
    U --> I["<b>Interface</b><br/>lời hứa"]
    D["Database<br/>khoá thật,<br/>câu truy vấn"] -.-> I
```

## 1. Thêm, sửa, tìm, xoá mềm, nhập kho

| Vai trò | Clean | Hexagonal | Onion |
|---------|-------|-----------|-------|
| Cửa vào về sản phẩm | `ManageProductsInputBoundary` | `ManageProductsUseCase` | `ProductApplicationService` |
| Code làm việc đó | `ManageProductsInteractor` | `ManageProductsService` | `DefaultProductApplicationService` |
| Nhập kho | `ManageStockInteractor` | `ManageStockService` | `DefaultInventoryApplicationService` |
| Interface lưu sản phẩm | `ProductGateway` | `ProductRepository` | `ProductRepository` |
| Bản JPA | `JpaProductGateway` | `JpaProductPersistenceAdapter` | `JpaProductRepository` |

Thêm, sửa, xem không có quy tắc đáng kể, nên repo **gom** chúng vào một class thay vì mỗi việc một class như với đơn hàng.
Kiến trúc không bắt bạn cắt nhỏ mọi thứ.

**Tìm** theo tên là method `search` trên interface lưu sản phẩm, giống nhau ở cả ba:

<!-- trích: hexagonal/without-ddd/application/src/main/java/com/example/shop/application/port/out/ProductRepository.java -->
```java
    PageResult<Product> search(String text, boolean includeDiscontinued, int page, int size);
```

**Xoá mềm** nghĩa là không xoá dòng nào trong database, chỉ đánh dấu "ngừng bán". Đơn cũ vẫn nhắc tới sản phẩm đó.

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/ManageProductsInteractor.java -->
```java
    @Override
    public ProductOutput discontinue(String sku) {
        return transaction.call(
                () -> {
                    Product product = find(sku);
                    product.setDiscontinued(true);
                    products.save(product);
                    return ProductOutput.from(product);
                });
    }
```

**Nhập kho hàng loạt** phải theo kiểu "cả phiếu hoặc không gì cả", nên cả phiếu nằm trong một transaction:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/ManageStockInteractor.java -->
```java
        Map<String, Long> quantityBySku = new TreeMap<>();
        for (ReceiveStockInput.Item item : command.items()) {
            quantityBySku.merge(item.sku(), (long) item.quantity(), Long::sum);
        }
        return transaction.call(
                () -> {
                    List<Stock> locked = operations.lockAll(quantityBySku);
                    // ...
                    stocks.saveAll(locked);
```

Hai dòng cùng SKU trên phiếu được gộp lại trước, và `TreeMap` xếp chúng theo SKU. Thứ tự **khoá** trong database thì do câu
truy vấn quyết định (mục 5). Một SKU lạ trên phiếu làm `lockAll` ném `ProductNotFoundException`: transaction rollback, không
dòng nào được nhập.

## 2. Thêm một trường: phải mở những đâu

Việc thường gặp nhất: sản phẩm cần thêm `description`, không bắt buộc, tối đa 500 ký tự. Database đổi bằng một file
**migration**: một file SQL đánh số mà Flyway chạy khi ứng dụng khởi động, ở đây là `V2__product_description.sql` đặt cạnh
`V1__init.sql`. Tác giả thêm thật vào bốn project, gọi API tạo rồi đọc lại để chắc nó chạy, và đếm:

| | `n-layer` | Clean | Hexagonal | Onion |
|---|-----------|-------|-----------|-------|
| File nguồn phải sửa | 5 | 9 | 9 | 9 |
| File migration thêm mới | 1 | 1 | 1 | 1 |
| File test phải sửa thì mới biên dịch | 0 | 5 | 5 | 5 |
| **Tổng** | **6** | **15** | **15** | **15** |

Chín file nguồn ở ba kiến trúc là:

| Vai trò | Clean | Hexagonal | Onion |
|---------|-------|-----------|-------|
| Object của lõi | `Product` | `Product` | `Product` |
| Dữ liệu vào use case | `ManageProductsInputBoundary` | `ManageProductsUseCase` | `ProductApplicationService` |
| Use case | `ManageProductsInteractor` | `ManageProductsService` | `DefaultProductApplicationService` |
| Dữ liệu ra | `ProductOutput` | `ProductView` | `ProductView` |
| Request của web (2 file) | `CreateProductRequest`, `UpdateProductRequest` | như Clean | như Clean |
| Controller | `ProductController` | `ProductController` | `ProductController` |
| Entity của JPA | `ProductJpaEntity` | `ProductJpaEntity` | `ProductJpaEntity` |
| Chép qua lại giữa hai bên | `JpaProductGateway` | `JpaProductPersistenceAdapter` | `JpaProductRepository` |

Ở `n-layer`, năm file là `Product`, `ProductService`, hai request và `ProductResponse`. Request vẫn được chép sang `Product`, và
`Product` chép sang response. Cái không có là khúc chép giữa object nghiệp vụ và entity, vì `Product` đóng cả hai vai.

Ba kiến trúc đắt gấp hai lần rưỡi cho việc này (15 file so với 6). Đó là giá của việc tách các lớp dữ liệu, và nó trả bằng
những lần đổi database mà lõi không phải biết. Phía JSON trả về thì chưa tách: controller sản phẩm trả thẳng `ProductOutput`
hay `ProductView`, nên đổi tên một trường trong response vẫn phải sửa record của lõi. Dự án chủ yếu thêm cột thì cán cân
nghiêng về `n-layer`.

Hai điều cần nhớ khi đọc con số:

- 5 file test là vì test tự dựng `Product` và hai record đầu vào (`CreateProduct...`, `UpdateProduct...`) bằng constructor.
  Chừa lại constructor cũ cho cả ba thì không phải sửa test nào. Đổi lại, fake trong test chép `Product` bằng constructor cũ
  sẽ lặng lẽ làm mất mô tả.
- `n-layer` không phải sửa test nào vì không test nào của nó dựng tay `Product` hay request.

### Chỗ compiler không nhắc

Đổi constructor thì compiler chỉ cho bạn từng nơi gọi. Còn dòng chép sang entity là một phép gán, quên nó thì không ai nói gì.
Xoá dòng này trong `JpaProductPersistenceAdapter` (sau khi đã thêm trường):

<!-- minh hoạ -->
```java
entity.description = product.getDescription();
```

Code vẫn biên dịch. Tác giả tạo sản phẩm có mô tả `cotton`, và response của lệnh tạo vẫn hiện `cotton`, vì nó lấy từ object
trong bộ nhớ:

```json
{"sku":"AO-THUN","name":"Áo thun","price":200000,"discontinued":false,"description":"cotton"}
```

Rồi `GET /api/products/AO-THUN` để đọc lại từ database:

```json
{"sku":"AO-THUN","name":"Áo thun","price":200000,"discontinued":false,"description":null}
```

67 contract test không biết trường này, nên chúng cũng không nói gì. Thêm trường thì thêm một test **ghi rồi đọc lại qua
database thật**. Viết test đó bằng fake thì dòng chép kia mất mà test vẫn xanh.

## 3. Đọc danh sách: đường tắt

Màn hình danh sách đơn chỉ cần mã, trạng thái, tổng tiền, số dòng, ngày tạo. Nạp từng `Order` cùng mọi dòng để lấy năm thứ đó
là phí. [Chương 22](22-repository.md#4-đọc-danh-sách-đi-đường-khác) đã giới thiệu cửa đọc riêng; đây là nó ở ba bản:

| Vai trò | Clean | Hexagonal | Onion |
|---------|-------|-----------|-------|
| Use case | `ListOrdersInteractor` | `ListOrdersService` | `DefaultOrderApplicationService` |
| Cửa đọc (interface) | `OrderSummaryGateway` | `OrderSummaryQuery` | `OrderSummaryQuery` |
| Module chứa interface | `use-cases` | `application` | `application-service` |
| Bản JPA | `JpaOrderSummaryGateway` | `JpaOrderSummaryQuery` | `JpaOrderSummaryQuery` |
| Một dòng kết quả | `OrderSummaryOutput` | `OrderSummary` | `OrderSummary` |

Use case chỉ còn một dòng:

<!-- trích: hexagonal/without-ddd/application/src/main/java/com/example/shop/application/service/ListOrdersService.java -->
```java
    @Override
    public PageResult<OrderSummary> listOrders(ListOrdersQuery query) {
        return summaries.find(query.status(), query.page(), query.size());
    }
```

**Vì sao được phép.** Repository trả nguyên object để bạn hỏi nó quy tắc trước khi đổi. Liệt kê thì không đổi gì, nên không có
quy tắc nào để hỏi. `n-layer` cũng làm vậy: `OrderService` gọi thẳng `findSummaries`. Khác biệt là ba kiến trúc khai báo cái cửa
đó **trong lõi**, còn câu truy vấn nằm ngoài.

- **Được:** một câu lấy trang và, khi cần, một câu đếm tổng; không entity nào được nạp. Một test ở bản JPA đếm đúng hai câu
  cho một trang đầy.
- **Mất:** thêm một đường đi song song. Câu truy vấn là một **chuỗi** nhắc tên class và field, compiler không đọc được nó. Tổng
  tiền phải lưu thành cột, và đường ghi sai thì danh sách hiện sai.

**Phân trang** chia làm ba khúc. Web kiểm giới hạn (`page` từ 0, `size` từ 1 đến 100). Lõi có `PageResult` của riêng nó, không
dùng `Page` của Spring Data. Bản JPA đổi qua lại giữa hai thứ. Ở Onion, `PageResult` nằm tận vòng `domain-service`, vì
`ProductRepository` ở vòng đó trả nó ra, mà vòng trong không được nhắc tên vòng ngoài.

## 4. Lỗi

| Loại | Ví dụ | Ai phát hiện | HTTP |
|------|-------|--------------|------|
| Sai định dạng | Email thiếu `@`, số lượng 0 | Annotation trên request của web | 400 |
| Phạm quy tắc | Không đủ hàng, đơn không còn sửa được | Lõi ném `ShopException` | 404, 409 |
| Hệ thống ngoài hỏng | Cổng thanh toán không trả lời | Adapter ngoài, ném lỗi lõi đã khai báo | 502 |

Ngoài ba loại còn hai trường hợp: hai request đụng nhau (`ConcurrentModificationException`, 409), và lỗi không ai lường (500,
chỉ ghi chi tiết vào log). Thẻ bị từ chối là kết quả nghiệp vụ, trả 402.

| Vai trò | Clean | Hexagonal | Onion |
|---------|-------|-----------|-------|
| Kiểm định dạng | `CreateProductRequest` và các request khác trong `interface-adapters` | cùng tên, trong `adapter-in-web` | cùng tên, trong `web` |
| Lỗi nghiệp vụ | `ShopException` ở `entities` | `ShopException` ở `domain` | `ShopException` ở `domain-model` |
| Lỗi cổng thanh toán | `PaymentUnavailableException` ở `use-cases` | ở `application` | ở `application-service` |
| Đổi sang HTTP | `ApiExceptionHandler`, `ErrorCode` | `ApiExceptionHandler`, `ErrorCode` | `ApiExceptionHandler`, `ErrorCode` |

Chỗ đổi sang HTTP của ba bản giống nhau đến mức này:

```bash
strip() { grep -vE '^(import|package)' "$1"; }
base=src/main/java/com/example/shop
diff <(strip clean/without-ddd/interface-adapters/$base/adapters/web/ApiExceptionHandler.java) \
     <(strip onion/without-ddd/web/$base/web/ApiExceptionHandler.java) && echo "giống hệt"
```

```text
giống hệt
```

Bản Hexagonal cũng vậy. Xử lý lỗi là việc của cửa web, và ba kiến trúc có cùng một cửa web.

`ShopException` là `sealed`, và chỗ chọn mã lỗi là một `switch` không có `default`: thêm lỗi nghiệp vụ mới mà quên chọn mã thì
không biên dịch được. Lý do chọn định dạng lỗi nằm ở [ADR 003](adr/003-dinh-dang-loi.md).

**Kiểm ở web chỉ bảo vệ cửa web.** Ở bốn bản không DDD, email sai và địa chỉ rỗng chỉ bị chặn bởi annotation của request.
Tác giả thử gắn thêm một kênh dòng lệnh: hai thứ đó lọt ở cả bốn. Quy tắc nào phải đúng ở mọi cửa thì đặt trong lõi; đó là
việc value object làm ở bản `with-ddd` ([chương 16](16-value-object.md)).

## 5. Chạy đồng thời

Lõi không biết JPA, nhưng nó **biết là cần khoá**. Nó đòi bằng tên method và lời ghi trên interface:

<!-- trích: hexagonal/without-ddd/application/src/main/java/com/example/shop/application/port/out/StockRepository.java -->
```java
    /**
     * Khoá các dòng tồn cho đến hết transaction. SKU không có thì không nằm trong kết quả.
     *
     * <p>Luôn khoá theo thứ tự SKU tăng dần. Nếu đơn 1 khoá A rồi chờ B, trong khi đơn 2 khoá B rồi chờ
     * A, hai bên sẽ chờ nhau mãi.
     */
    List<Stock> findAllForUpdate(Collection<String> skus);
```

Hạ tầng giữ lời. `JpaStockPersistenceAdapter` hiện thực interface trên, và gọi xuống một interface của Spring Data, nơi khoá
thật nằm (rồi đổi `StockJpaEntity` thành `Stock`):

<!-- trích: hexagonal/without-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/StockJpaRepository.java -->
```java
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StockJpaEntity s where s.sku in :skus order by s.sku")
    List<StockJpaEntity> findAllForUpdate(Collection<String> skus);
```

| Lõi đòi gì | Hạ tầng làm thế nào |
|------------|---------------------|
| Đưa đơn này, không ai khác sửa tới khi xong | `findByNumberForUpdate` gọi `findForUpdate`, có `@Lock(PESSIMISTIC_WRITE)` |
| Khoá các dòng tồn, theo thứ tự SKU | `findAllForUpdate`: `order by s.sku` cùng khoá |
| Lưu, và báo nếu đơn đã bị người khác đổi | Cột `version`, đổi lỗi của Hibernate thành `ConcurrentModificationException` |
| Thêm kết quả của một Idempotency-Key, không bao giờ ghi đè | Khoá chính trên key, và entity luôn tự nhận là "mới" |
| Chạy đoạn này trong một transaction | `SpringTransactionRunner` |

| Vai trò | Clean | Hexagonal | Onion |
|---------|-------|-----------|-------|
| Đòi khoá đơn | `OrderGateway` | `OrderRepository` | `OrderRepository` |
| Đòi khoá kho | `StockGateway` | `StockRepository` | `StockRepository` |
| Nhớ kết quả theo key | `PaymentAttemptGateway` | `PaymentAttemptRepository` | `PaymentAttemptRepository` |
| Đòi transaction | `TransactionRunner` | `TransactionRunner` | `TransactionRunner` |
| Khoá đơn thật | `JpaOrderGateway` | `JpaOrderPersistenceAdapter` | `JpaOrderRepository` |
| Khoá kho thật | `JpaStockGateway` | `JpaStockPersistenceAdapter` | `JpaStockRepository` |
| Ghi key thật | `JpaPaymentAttemptGateway` | `JpaPaymentAttemptAdapter` | `JpaPaymentAttemptRepository` |
| Mở transaction | `SpringTransactionRunner` | `SpringTransactionRunner` | `SpringTransactionRunner` |

Các class ở hai hàng "khoá thật" không tự mang `@Lock`. Nó nằm trên interface Spring Data bên dưới: `OrderJpaRepository` và
`StockJpaRepository` (ở Onion là `OrderSpringDataRepository` và `StockSpringDataRepository`).

Cẩn thận hai tên gần như đảo chữ. `JpaStockRepository` trong bảng là **class** hiện thực của Onion. Còn `StockJpaRepository`
là **interface** Spring Data của Clean và Hexagonal, chỗ mang `@Lock`.

`n-layer` không cần hai bảng này: service ghi `@Transactional` và gọi thẳng method có `@Lock`.

### Lời hứa không ai kiểm hộ

Compiler chỉ biết `findAllForUpdate` trả một `List`. Nó có khoá thật hay không thì không biết. Fake trong test đơn vị cũng
không khoá gì. Thứ canh lời hứa là test chạy với database thật. Thử trên `hexagonal/without-ddd`, mỗi lần một chỗ, xong chạy
`git restore hexagonal`:

Trước khi xem dòng thứ hai: khi lưu, Spring Data hỏi entity `isNew()`. Trả `true` thì nó chèn dòng mới, trùng khoá chính là
lỗi. Trả `false` thì nó coi bản ghi đã có, và ghi đè lên.

| Sửa gì | Test đỏ |
|--------|---------|
| Xoá `@Lock` trên `findForUpdate` trong `OrderJpaRepository` | 3 contract test (X2, X3, X5) và 1 test của adapter |
| `PaymentAttemptJpaEntity.isNew()` trả `false` | Chỉ 1 test của adapter; 67 contract test vẫn xanh |

Dòng thứ hai đáng sợ hơn. Với `false`, hai đơn gửi cùng một key đúng lúc sẽ cùng được xác nhận bằng một lần thu tiền. Không
contract test nào tạo được đúng khoảnh khắc đó. Một test nhỏ ở adapter, lưu hai kết quả cùng key, thì bắt được.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Cắt mỗi thao tác thêm, sửa, xem thành một bộ class | Rất nhiều file không chứa quyết định nào | Gom lại; tách khi một việc có quy tắc riêng |
| Thêm trường mà chỉ tin compiler | Dữ liệu mất lặng lẽ ở khúc chép | Test ghi rồi đọc lại |
| Dùng đường đọc tắt để quyết định nghiệp vụ | Quyết trên dữ liệu chưa khoá | Nạp object qua repository |
| Ném `ResponseStatusException` từ lõi | Lõi biết HTTP, kênh khác không dùng được | Ném lỗi nghiệp vụ, đổi ở web |
| Tin fake là đủ cho khoá | Mất khoá mà test đơn vị vẫn xanh | Test với database thật |

## Bài tập

Bài nào sửa code thì làm xong chạy `git restore` cho thư mục đó và xoá file mới thêm.

1. **Thêm `description`.** Chọn một trong ba bản `without-ddd`. Viết ra danh sách file bạn đoán, rồi làm thật và so với mục 2.
   Cột `VARCHAR(500)`, cho phép rỗng; `PUT` không gửi `description` thì xoá mô tả, vì `PUT` thay cả bản ghi. Kiểm bằng cách
   tạo một sản phẩm có mô tả rồi `GET` lại.
2. **Bỏ khoá kho.** Xoá `@Lock` trong `StockJpaRepository` của `hexagonal/without-ddd`. Đoán test nào đỏ, rồi chạy `check`.
3. **Thêm cột vào danh sách.** Danh sách đơn của `clean/without-ddd` cần hiện email khách. Kể những file phải sửa. Sau đó chỉ
   thêm field vào `OrderSummaryOutput` rồi chạy `check`: lỗi hiện ở đâu, lúc nào?

## Tự kiểm tra

1. Vì sao danh sách đơn được phép không đi qua repository?
2. Thêm một trường, compiler nhắc được chỗ nào và không nhắc chỗ nào?
3. Email sai bị chặn ở đâu trong bản không DDD? Thêm kênh dòng lệnh thì sao?
4. Lõi không biết JPA thì đòi khoá bằng cách nào, và ai kiểm rằng lời đó được giữ?
5. Vì sao `isNew()` trả `false` mà 67 contract test vẫn xanh?

Đáp án: [phụ lục đáp án, chương 32](phu-luc-dap-an.md#chương-32).

## Đọc thêm

- [ADR 003](adr/003-dinh-dang-loi.md): định dạng lỗi. [ADR 006](adr/006-khoa-va-idempotency.md): khoá và Idempotency-Key.
- [Chương 33](33-so-sanh-ba-kien-truc.md): đặt ba kiến trúc và `n-layer` cạnh nhau, có số đo.
