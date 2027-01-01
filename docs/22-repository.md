# Chương 22: Repository

## Mục tiêu

Đọc xong chương này, bạn:
- nói được repository khác DAO và Spring Data repository ở đâu;
- biết vì sao mỗi aggregate root có một repository, và phần tử bên trong thì không;
- đọc được cặp `Order` và `OrderJpaEntity` cùng mapper (`OrderMapper`) ở giữa, và cái giá của nó;
- viết được một fake repository không nói dối.

| Câu hỏi | Mục |
|---------|-----|
| Repository là gì? | 1 |
| Cái gì có repository, cái gì không? | 2 |
| Model tách khỏi database thế nào? | 3 |
| Đọc danh sách thì đi đường nào? | 4 |
| Test bằng đồ giả ra sao? | 5 |

```mermaid
flowchart LR
    accTitle: Use case chỉ biết interface, phần JPA ở ngoài hiện thực nó
    U["Use case"] --> G["OrderGateway<br/>(interface)"]
    J["JpaOrderGateway"] -.->|"hiện thực"| G
    J --> M["OrderMapper"]
    J --> S["Spring Data<br/>repository"]
    classDef core fill:#d9efdc,stroke:#2f7d4f
    class U,G core
```

## 1. Repository
<!-- khái niệm: Repository -->

### Chuyện hỏng

Đơn gồm một dòng ở bảng `orders` và nhiều dòng ở `order_lines`. Nếu mỗi use case tự viết câu lưu, sẽ có chỗ lưu đơn mà quên
dòng, có chỗ nạp một dòng rồi sửa thẳng, không qua `Order`. Luật ở chương 19 bị đi vòng bằng đường database.

### Vì sao nó ra đời

Aggregate được đọc và ghi cả khối, nên cần đúng một cửa làm việc đó. Cửa ấy cũng giấu luôn SQL khỏi phần còn lại.

### Nó là gì

Martin Fowler định nghĩa repository là thứ đứng giữa model và lớp ánh xạ dữ liệu (phần đổi object thành dòng trong
bảng), "using a collection-like interface for
accessing domain objects", tức là trông như một tập hợp object. Eric Evans yêu cầu gần như vậy: tạo ảo giác rằng mọi
aggregate đang nằm sẵn trong bộ nhớ. Ảo giác đó không trọn: ở repo này, sửa xong vẫn phải gọi `save` (mục 3 và 5).

**Repository là một interface cho phép lấy ra và cất vào cả một aggregate, bằng tên gọi của nghiệp vụ.**

Giống quầy lưu trữ hồ sơ: đưa mã, nhận cả tập; trả cả tập, quầy lo cất. Bạn không tự vào kho rút một tờ.

### Đừng nhầm với

| | Repository (DDD) | DAO | Spring Data repository |
|--|------------------|-----|------------------------|
| Làm việc với | Cả aggregate | Thường theo từng bảng | Class gắn `@Entity` |
| Tên method nói | Việc nghiệp vụ cần | Thao tác trên bảng | Thao tác chung: `save`, `findById` |
| Interface nằm ở | Phía trong, cạnh model hoặc use case | Tầng dữ liệu | Tầng dữ liệu |

DAO (Data Access Object) là tên cũ cho class gom các câu truy vấn. Ba thứ hay bị gọi lẫn; khác nhau ở **ai đặt ra interface và
nói bằng từ của ai**. Trong repo, `JpaOrderGateway` hiện thực repository **bằng cách dùng** Spring Data.

### Trước và sau

**Trước,** `n-layer`: service gọi thẳng `OrderJpaRepository` của Spring Data. Service thấy `save`, `findById`, `deleteById` và
mọi method khác của `JpaRepository`.

**Sau,** lõi tự viết interface chỉ gồm thứ nó cần. Bản Onion gọi nó đúng tên:

Module chứa nó tên là `domain-service`. Đó là tên một vòng của Onion (chương 29), không phải Domain Service ở chương 23.

<!-- trích: onion/with-ddd/domain-service/src/main/java/com/example/shop/ordering/domainservice/OrderRepository.java -->
```java
public interface OrderRepository {

    Optional<Order> findByNumber(OrderNumber number);
    // ...
    Optional<Order> findByNumberForUpdate(OrderNumber number);
    // ...
    Order save(Order order);
}
```

Bản Clean gọi nó là `OrderGateway`, ba method y hệt. Clean dùng chữ *gateway* cho mọi cửa ra ngoài; vai trò vẫn là
repository.

Chữ ký chưa đủ. Javadoc của interface ghi hai **lời hứa** mà bản hiện thực nào cũng phải giữ: `findByNumberForUpdate` chờ
khoá xong thì thấy các dòng mới nhất, và `save` ném `ConcurrentModificationException` nếu đơn đã bị người khác sửa (chương 21).

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| Service gọi thẳng Spring Data, như `n-layer` | Lõi dính JPA, và thấy cả `deleteById` dù không được xoá đơn |
| Thêm repository cho dòng đơn | Lưu được một dòng mà không đi qua đơn |
| Một `Repository<T>` chung cho mọi loại | Loại nào cũng nhận đủ bộ method, kể cả method không nên có |

Repo chọn mỗi aggregate một interface, do lõi viết, chỉ gồm việc lõi cần.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Lưu cả khối ở một chỗ | Không chỗ nào lưu đơn mà quên dòng |
| Lõi chỉ thấy thứ nó cần | Ba method, không có `deleteById` |
| Thay bản hiện thực được | Fake trong test (mục 5) |

| Mất | Ví dụ |
|-----|-------|
| Thêm một interface và một class bọc | `OrderGateway`, `JpaOrderGateway` |
| Tiện ích của Spring Data không lộ ra | Muốn phân trang, sắp xếp phải khai thêm method |
| Truy vấn lạ lại phải thêm method | Interface phình dần nếu không tách đường đọc (mục 4) |

### Khi nào dùng, khi nào thừa

**Dùng khi** model có luật và phần lõi không được dính công nghệ lưu trữ.

**Thừa khi** ứng dụng chỉ thêm sửa xoá từng bảng, không có luật. Lúc đó gọi thẳng Spring Data repository, theo cách
`n-layer` làm, là đủ.

## 2. Mỗi aggregate root một repository

Mọi cửa dữ liệu của `clean/with-ddd`:

| Interface | Là repository? | Của cái gì |
|-----------|----------------|------------|
| `OrderGateway` | Có | Aggregate `Order` |
| `StockItemGateway` | Có | Aggregate `StockItem` |
| `ProductGateway` | Có | Aggregate `Product` |
| `PaymentAttemptGateway` | Gần giống | Bản ghi của use case về một lần thử thẻ |
| `OrderSummaryGateway` | Không | Đường đọc danh sách (mục 4) |
| `OrderNumberGenerator` | Không | Cấp mã đơn |
| `PaymentGateway` | Không | Dịch vụ ở hệ thống khác, không phải nơi cất object |

Chú thích trong `Product.java` ghi "không làm aggregate", còn chương 19 gọi nó là aggregate một object. Hai chỗ dùng chữ
theo hai nghĩa. Theo định nghĩa, một object đứng một mình và có repository riêng *là* một aggregate. Còn "làm aggregate" theo
cách nói trong chú thích là đầu tư luật và cửa cho nó, việc mà repo không làm với sản phẩm (chương 23 bàn).

Không có `OrderLineRepository`. Có nó thì ai đó sẽ lưu thẳng một dòng mà không qua `Order` (chương 19). Cũng không có method
xoá đơn: cửa hàng không xoá đơn, huỷ là một trạng thái.

Tên method nên nói điều nghiệp vụ cần. `findByNumberForUpdate` nghe giống SQL (`FOR UPDATE`), nhưng điều cửa hàng cần là
"người sửa sau phải chờ", và đó là lời hứa của method. Interface thuộc về **bên cần nó**,
tức là lõi (chương 4). Lõi cụ thể là vòng nào thì ba kiến trúc trả lời khác nhau; chương 26, 28 và 30 bàn.

## 3. Model không biết mình được lưu thế nào
<!-- khái niệm: Persistence Ignorance -->

### Chuyện hỏng

`Order` là `final`, các trường phần lớn `final`, chỉ tạo được bằng factory. Chuẩn JPA lại đòi class entity không `final` và có
constructor không tham số, còn Hibernate thì gán thẳng vào trường. Chiều JPA trên chính `Order` thì phải mở lại các cửa vừa
đóng.

### Vì sao nó ra đời

Luật nghiệp vụ và cách lưu đổi vì hai lý do khác nhau. Để chúng trong một class thì đổi bảng phải sửa model, và đòi hỏi của
công cụ lưu quyết định hình dạng model.

### Nó là gì

**Persistence Ignorance:** model không chứa dấu vết của việc lưu trữ. Repo có hai class: `Order` giữ luật, `OrderJpaEntity`
khớp với bảng, gọi là **entity JPA** (khác Entity của DDD ở chương 17). Giữa chúng là
một mapper, `OrderMapper`.

`entities` là tên module chứa model, theo cách gọi của Clean. Trong đó không có entity JPA nào.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| DTO (chương 8) | DTO chở dữ liệu ra vào ứng dụng. `OrderJpaEntity` chở dữ liệu vào ra database |
| "Khỏi cần nghĩ tới database" | Vẫn phải nghĩ: aggregate to thì nạp chậm (chương 20), và khoá (chương 21) |

### Trước và sau

**Trước,** `n-layer`: một class vừa là model của nghiệp vụ, vừa là ánh xạ bảng. Luật thì nằm ở `OrderService`.

<!-- trích: n-layer/src/main/java/com/example/shop/entity/Order.java -->
```java
@Entity
@Table(name = "orders")
public class Order {

    @Id private String orderNumber;
    // ...
    /** Hibernate tự tăng mỗi lần sửa, để phát hiện hai người sửa cùng lúc. */
    @Version private Long version;

    /** Dành cho Hibernate. */
    protected Order() {}
    // ...
```

**Sau,** `clean/with-ddd`: model là [`Order`](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java),
còn bảng được mô tả bằng một class khác,
[`OrderJpaEntity`](../clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/OrderJpaEntity.java):

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/OrderJpaEntity.java -->
```java
@Entity
@Table(schema = "ordering", name = "orders")
class OrderJpaEntity {

    @Id String orderNumber;
    // ...
    long total;
    // ...
    /** Hibernate tự tăng mỗi lần sửa. Null nghĩa là đơn chưa được lưu lần nào. */
    @Version Long version;

    OrderJpaEntity() {}
}
```

Chiều đọc: `OrderMapper` dựng `Order` từ entity JPA qua cửa nạp lại.

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/OrderMapper.java -->
```java
        return Order.restore(
                new OrderNumber(entity.orderNumber),
                new EmailAddress(entity.customerEmail),
                // ...
```

Chiều ghi: `JpaOrderGateway.save` tìm entity JPA của đơn (chưa có thì tạo mới), chép `Order` sang, rồi ghi xuống.

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/JpaOrderGateway.java -->
```java
        OrderJpaEntity entity =
                orders.findById(order.number().value()).orElseGet(OrderJpaEntity::new);
        // ...
        boolean linesChanged = OrderMapper.copy(order, entity);
        // ...
            return OrderMapper.toDomain(orders.saveAndFlush(entity));
```

Chỗ lược là hai việc liên quan tới version ở chương 21. Không gọi `save` thì không ai chép gì sang entity JPA, nên database
không đổi.

### Thử phá

Đặt `@jakarta.persistence.Entity` lên `Order` rồi biên dịch:

```bash
./gradlew :clean:with-ddd:entities:compileJava
```

```text
Order.java:27: error: package jakarta.persistence does not exist
1 error
```

Module `entities` không có JPA trong danh sách thư viện, nên muốn làm bẩn model thì phải sửa file build trước, và người xem
lại code sẽ thấy. Thử xong thì trả code về: `git restore clean`.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Model giữ nguyên hình nghiệp vụ | `final`, `record`, factory |
| Đổi bảng không đụng luật | Thêm cột chỉ sửa entity JPA và mapper |
| Test model không cần database | 12 test của `entities` |

| Mất | Ví dụ |
|-----|-------|
| Hơn 300 dòng chỉ để lưu một aggregate | Hai entity JPA, embeddable, mapper, gateway, repository: 304 dòng, còn hơn cả `Order` và `OrderLine` cộng lại (283 dòng) |
| Hibernate không tự nhận ra thay đổi | Phải gọi `save`; quên là mất (mục 5) |
| Mỗi lần thêm trường sửa ba chỗ | Model, entity JPA, mapper |

Repo cũng không giấu được hết. `Order` vẫn có trường `version`, và chính file đó ghi là thoả hiệp:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    // Chi tiết của việc lưu (khoá lạc quan) lọt vào domain. Thoả hiệp có chủ ý.
    private final Long version;
```

Lý do đã gặp ở chương 21: số phiên bản phải đi theo object ra khỏi repository rồi quay về.

### Khi nào dùng, khi nào thừa

**Dùng khi** model có luật đáng bảo vệ, hoặc hình của nó khác hình của bảng.

**Thừa khi** model chỉ là bản sao của bảng. Lúc đó mapper chép từng trường một và không thêm được gì.

Quyết định của repo ghi ở [ADR 007](adr/007-tach-jpa-entity.md).

## 4. Đọc danh sách đi đường khác

Màn hình danh sách cần mã đơn, trạng thái, tổng tiền, số dòng, ngày tạo. Đi qua repository thì phải dựng từng `Order` cùng mọi
dòng, chỉ để lấy năm thứ. Repo có một cửa riêng, chỉ đọc, là `OrderSummaryGateway`. Bản JPA của nó dùng câu truy vấn
sau:

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/OrderJpaRepository.java -->
```java
    @Query(
            """
            select new com.example.shop.ordering.application.model.OrderSummaryOutput(
                o.orderNumber, o.status, o.total, size(o.lines), o.createdAt)
            from OrderJpaEntity o
            where :status is null or o.status = :status
            order by o.orderNumber desc
            """)
    // ...
```

Một test trong `JpaGatewayTest` đếm: lấy một trang hai đơn tốn đúng hai câu SQL (một câu lấy trang, một câu đếm tổng), và
không entity JPA nào được nạp.

- **Được:** nhanh, và `OrderGateway` không phải mọc thêm method cho từng màn hình.
- **Mất:** `total` phải lưu thành cột cho đường đọc dùng, dù model luôn tính lại từ các dòng. Hai đường có thể lệch nhau nếu
  đường ghi sai.

Đường đọc này không được dùng để quyết định gì. Muốn thay đổi đơn thì vẫn nạp aggregate.

## 5. Fake repository

Use case chỉ biết interface, nên test được bằng bản hiện thực trong bộ nhớ (fake, chương 7):

<!-- trích: clean/with-ddd/use-cases/src/test/java/com/example/shop/fake/InMemoryOrderGateway.java -->
```java
    @Override
    public Order save(Order order) {
        long nextVersion = order.version() == null ? 0 : order.version() + 1;
        rows.put(order.number().value(), copy(order, nextVersion));
        return copy(order, nextVersion);
    }
```

Chú ý `copy`. Fake cất một **bản chép**, và lấy ra cũng trả bản chép, giống database: object trên tay và dữ liệu đã lưu là hai
thứ.

### Thử phá

Trong `ConfirmOrderInteractor`, "quên" lưu đơn đã xác nhận: đổi `confirmed(orders.save(order))` thành `confirmed(order)`.

| Fake | Test use case | 78 test `bootstrap` (database thật) |
|------|---------------|--------------------------------------|
| Trả bản chép | **5 trên 9 đỏ** | 14 đỏ |
| Sửa cho trả thẳng object đang giữ | **9 trên 9 xanh** | 14 đỏ |

Với fake trả thẳng object, `order.confirm(...)` đã sửa luôn "dữ liệu trong kho", nên không gọi `save` cũng không sao. Test
xanh, còn ứng dụng thật thì tiền đã thu mà đơn trong database vẫn là nháp.

Cách chạy lại (`bootstrap` cần Docker), rồi trả code về:

```bash
./gradlew :clean:with-ddd:use-cases:test :clean:with-ddd:bootstrap:test --continue
git restore clean
```

### Lời nói dối còn sót lại

Trả bản chép mới giữ được một điều. Interface còn hứa nhiều thứ khác, và vài fake của repo không giữ:

| Interface hứa | Fake làm gì |
|---------------|-------------|
| `OrderGateway.save` ném lỗi khi đơn đã bị người khác sửa | Không so version, lưu bản cũ vẫn được |
| `PaymentAttemptGateway.save` không bao giờ ghi đè | `put` ghi đè |
| `ProductGateway.search` không phân biệt hoa thường | `contains` phân biệt hoa thường |
| `findByNumberForUpdate`, `findAllForUpdate` giữ khoá | Không khoá gì, vì test chỉ có một luồng |

<!-- trích: clean/with-ddd/use-cases/src/test/java/com/example/shop/fake/InMemoryPaymentAttemptGateway.java -->
```java
    @Override
    public void save(PaymentAttempt attempt) {
        rows.put(attempt.idempotencyKey(), attempt);
    }
```

Tác giả viết thử ba test theo ba lời hứa đầu: cả ba đều đỏ. Chín test use case hiện có không đi tới những chỗ đó, nên chưa
lộ. Ví dụ, gửi **lần lượt** hai đơn cùng một key vẫn cho kết quả đúng, vì use case tìm key trước khi lưu. Fake thứ hai chỉ
nói dối khi `save` bị gọi hai lần với cùng key: gọi thẳng trong test, hoặc hai yêu cầu cùng qua bước tìm rồi mới lưu.

Lời hứa cuối thì fake một luồng không thể giữ. Nó phải được test với database thật (chương 21).

Fake đúng thì nhanh, nhưng chỉ đúng bằng những lời hứa người viết nó nhớ ra. Bản thật vẫn phải có test chạy với database.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Một repository cho mỗi bảng | Sửa được phần tử mà không qua root | Một repository cho mỗi root |
| Để lõi nhận kiểu của Spring Data (`Page`, `Specification` của Spring Data) | Lõi dính công nghệ | Kiểu riêng của lõi |
| Dùng đường đọc danh sách để quyết định nghiệp vụ | Quyết định trên dữ liệu chưa khoá | Nạp aggregate |
| Fake trả thẳng object đang giữ | Quên `save` mà test xanh | Chép khi cất và khi lấy |
| Chỉ test bằng fake | Sai lệch giữa fake và database không lộ | Thêm test cho bản thật |

## Bài tập

1. **Dọn đơn nháp.** Giả sử cửa hàng đổi ý, muốn xoá hẳn đơn nháp tạo quá 30 ngày. Bạn thêm gì vào `OrderGateway`? Vì sao không thêm
   `deleteLine`?
2. **Trang quản trị.** Cần "số đơn theo từng trạng thái". Đặt method ở interface nào?
3. **Giữ lời.** Sửa `InMemoryPaymentAttemptGateway` và `InMemoryOrderGateway` cho đúng lời hứa của interface, mỗi cái một
   test. Đặt test trong `use-cases/src/test/java/com/example/shop/fake/` và gọi thẳng `save`. Lỗi cần ném là
   `ConcurrentModificationException` của `com.example.shop.application`, không phải class trùng tên trong `java.util`.
4. **Gộp lại.** Đồng nghiệp muốn bỏ `OrderJpaEntity`, đặt `@Entity` thẳng lên `Order`. Kể ra những thứ phải đổi trong `Order`, trong
   file build và trong test. Gợi ý: xem `ArchitectureRulesTest` và câu truy vấn ở mục 4.

## Tự kiểm tra

1. Repository khác Spring Data repository ở điểm chính nào?
2. Vì sao không có `OrderLineRepository`?
3. Vì sao `version` vẫn nằm trong `Order`?
4. Vì sao danh sách đơn không đi qua `OrderGateway`?
5. Vì sao fake phải trả bản chép?

Đáp án: [phụ lục đáp án, chương 22](phu-luc-dap-an.md#chương-22).

## Đọc thêm

- Cùng chỗ này ở ba bản `with-ddd`: interface lưu đơn ([Clean](../clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/gateway/OrderGateway.java), [Hexagonal](../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/port/out/OrderRepository.java), [Onion](../onion/with-ddd/domain-service/src/main/java/com/example/shop/ordering/domainservice/OrderRepository.java)); chép giữa model và bảng ([Clean](../clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/OrderMapper.java), [Hexagonal](../hexagonal/with-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/ordering/OrderMapper.java), [Onion](../onion/with-ddd/infrastructure/src/main/java/com/example/shop/infrastructure/persistence/ordering/OrderMapper.java)).
- Eric Evans, [DDD Reference](https://www.domainlanguage.com/wp-content/uploads/2016/05/DDD_Reference_2015-03.pdf), 2015, mục
  *Repositories* (CC BY 4.0).
- Martin Fowler, [Repository](https://martinfowler.com/eaaCatalog/repository.html).
