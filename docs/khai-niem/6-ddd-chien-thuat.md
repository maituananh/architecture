# Phần 6: DDD chiến thuật (viết model)

Trả lời câu hỏi: trong một bounded context, viết class thế nào. Đọc sau phần 5.

```mermaid
flowchart TB
    AS[Application Service] --> REPO[Repository]
    AS --> AGG
    subgraph AGG[Aggregate Order]
      R[Order: root] --> L[OrderLine]
      L --> VO[Money, Quantity, Sku]
    end
    AGG --> EV[Domain Event]
    DS[Domain Service] --> AGG
```

---

## T1. Anemic và Rich Domain Model

**Là gì.** *Anemic* (thiếu máu): class chỉ có dữ liệu, quy tắc nằm ở service. *Rich*: class tự giữ quy tắc.

**Ví dụ**

1. Anemic, `without-ddd`: `order.setStatus(OrderStatus.CONFIRMED);`
2. Rich, `with-ddd`: `order.confirm(paymentReference);`
3. Đời thường: két sắt ai cũng mở được và nhờ mọi người tự giác, so với két chỉ mở đúng cách.

Trích [`Order.java`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Order.java):
```java
public void confirm(String newPaymentReference) {
ensureCanBeConfirmed();
status = OrderStatus.CONFIRMED;
paymentReference = newPaymentReference;
```

Martin Fowler coi anemic là phản mẫu khi nghiệp vụ phức tạp. Với CRUD thuần thì dữ liệu đơn giản là hợp lý.
Rich model dùng được **mà không cần DDD**.

## T2. Value Object

**Là gì.** Object nhận ra bằng **giá trị**, không đổi, đã tạo được thì hợp lệ.

| Value Object | Quy tắc nó giữ |
|--------------|----------------|
| `Money` | Không âm |
| `Quantity` | Từ 1 trở lên |
| `Sku` | Không trống |
| `EmailAddress` | Có `@` |
| `Address` | Đủ tên, điện thoại, đường, thành phố |
| `OrderNumber`, `PromotionCode` | Không trống |
| Minh hoạ: `DateRange` | Ngày đầu không sau ngày cuối |
| Minh hoạ: `Percentage` | 0 đến 100 |
| Minh hoạ: `GeoPoint` | Vĩ độ, kinh độ trong khoảng |

Trích [`Money.java`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/sharedkernel/Money.java):
```java
public record Money(long amount) {
public Money {
if (amount < 0) {
throw new InvalidValueException("Số tiền không được âm.");
```

**Lỗi hay gặp.** Value Object có setter; hoặc dùng làm vỏ rỗng không kiểm tra gì.

**Đời thường.** Hai tờ 10.000 đồng đổi cho nhau được.

## T3. Primitive Obsession (nghiện kiểu cơ bản)

**Là gì.** Dùng `long`, `String` cho mọi khái niệm.

**Ví dụ**

1. `reserve(String a, String b, int c)`: truyền nhầm `a`, `b` vẫn biên dịch.
2. `long price` và `long quantity` cộng được với nhau.
3. Email sai định dạng đi qua năm lớp mới bị phát hiện.
4. Chữa: `reserve(Sku sku, Quantity quantity)`.

**Đừng quá đà.** Ghi chú tự do của khách không quy tắc nào thì `String` là đủ.

## T4. Side-Effect-Free Function và Closure of Operations

**Là gì.** *Không tác dụng phụ*: hàm trả kết quả mà không đổi gì. *Closure*: phép toán trên một kiểu trả về
đúng kiểu đó.

Trích [`Money.java`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/sharedkernel/Money.java):
```java
public Money add(Money other) {
return new Money(Math.addExact(amount, other.amount));
```

Ví dụ khác: `Quantity.add` ra `Quantity`; `subtotal()` chỉ đọc; `BigDecimal.add`; `LocalDate.plusDays`.
Phản ví dụ (minh hoạ): `total()` vừa tính vừa lưu xuống database.

## T5. Entity và định danh

**Là gì.** Object nhận ra bằng **định danh**, thay đổi theo thời gian vẫn là nó.

**Ví dụ**

1. `Order` mang `OrderNumber`; đổi trạng thái vẫn là đơn đó.
2. Người: đổi tên vẫn là một người (số định danh).
3. Tài khoản ngân hàng: số dư đổi liên tục.
4. Xe: biển số hoặc số khung.

Trích [`Order.java`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Order.java):
```java
public boolean equals(Object other) {
return other instanceof Order order && order.number.equals(number);
```

**Các kiểu định danh:** *natural* (có sẵn trong nghiệp vụ: SKU, ISBN), *surrogate* (tự sinh: số tự tăng,
UUID), *typed ID* (`OrderNumber` thay vì `String`).

**Entity hay Value Object?** Hỏi: *hai cái giống hệt nhau có thay nhau được không?* Được thì là value object.
Câu trả lời tuỳ context: địa chỉ là value object với shop, là entity với công ty điện lực (mỗi địa chỉ có
công tơ).

## T6. Invariant (bất biến)

**Là gì.** Điều luôn phải đúng, dù gọi từ đâu.

| Invariant | Ai giữ |
|-----------|--------|
| Đơn đã xác nhận không đổi dòng | `Order` |
| Tổng bằng tổng các dòng trừ giảm giá | `Order` |
| Giảm giá không lớn hơn tiền hàng | `Order.applyDiscount` |
| `0 ≤ đang giữ ≤ tồn` | `StockItem` |
| Minh hoạ: số dư không xuống dưới hạn mức | `Account` |
| Minh hoạ: một ghế một người trong một chuyến | `Flight` |

Trích [`Order.java`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Order.java):
```java
public void ensureEditable() {
if (status != OrderStatus.DRAFT) {
throw new OrderNotEditableException(number.value());
```

## T7. Validation khác Invariant

**Là gì.** *Validation*: dữ liệu gửi lên đúng định dạng chưa. *Invariant*: thao tác có phá luật không.

| | Validation | Invariant |
|--|-----------|-----------|
| Ở đâu | Cửa vào (web) | Domain |
| Ví dụ | Thiếu trường, email sai dạng | Thêm dòng vào đơn đã giao |
| Lỗi | 400, liệt kê mọi trường sai | 409, một lý do nghiệp vụ |
| Bỏ đi thì | Người dùng nhận lỗi khó hiểu | Dữ liệu hỏng |

Số lượng -1 bị chặn ở cả web lẫn `Quantity`: web để báo lỗi đẹp, `Quantity` để không đường nào (CLI, test,
listener) lọt được.

## T8. Aggregate và Aggregate Root

**Là gì.** *Aggregate*: nhóm object phải đúng cùng nhau, đọc và lưu cả khối. *Root*: cửa duy nhất vào nhóm.

| Aggregate Root | Bên trong | Ngoài aggregate (giữ ID) |
|----------------|-----------|---------------------------|
| `Order` | `OrderLine`, `Address` | mặt hàng (`Sku`) |
| `StockItem` | tồn, đang giữ | sản phẩm (`Sku`) |
| Minh hoạ: Giỏ hàng | dòng giỏ | khách (`CustomerId`) |
| Minh hoạ: Bài viết | các phiên bản nháp | bình luận |
| Minh hoạ: Phiếu khám | chỉ định, đơn thuốc | bệnh nhân |

Trích [`Order.java`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Order.java):
```java
public List<OrderLine> lines() {
return List.copyOf(lines);
```

Thử phá: `order.lines().clear()` ném `UnsupportedOperationException`.

## T9. Bốn lời khuyên thiết kế aggregate

Theo Vaughn Vernon, *Implementing Domain-Driven Design* (2013), diễn lại:

| Lời khuyên | Đúng | Sai |
|------------|------|-----|
| Chỉ gom thứ phải đúng **ngay** | Đơn và dòng | Đơn và lịch sử email |
| Giữ aggregate nhỏ | `StockItem` một SKU | `Warehouse` chứa vạn mặt hàng |
| Tham chiếu aggregate khác bằng **ID** | `OrderLine` giữ `Sku` | `OrderLine` giữ `StockItem` |
| Ngoài ranh giới dùng nhất quán trễ | Email sau khi xác nhận | Một transaction cho mọi thứ |

**Dự án cố ý lệch lời cuối ở một chỗ:** xác nhận đơn sửa `Order` và `StockItem` trong một transaction, vì tồn kho
phải đúng ngay và cho đơn giản.

**Chỗ làm đúng lời khuyên (D28):** điểm thưởng là aggregate `LoyaltyAccount`, sửa trong transaction riêng sau
khi đơn đã commit. Xem M3.

**God Aggregate** (aggregate ôm hết): `Customer` chứa mọi đơn, mọi đánh giá. Đổi số điện thoại phải nạp cả
nghìn đơn, và hai người sửa hai thứ khác nhau vẫn đụng nhau.

## T10. Factory

**Là gì.** Chỗ tạo object hợp lệ ngay từ đầu, mang tên ý định.

**Ví dụ**

1. `Order.createDraft(...)`: đơn mới, luôn nháp, không dòng.
2. `Order.restore(...)`: dựng lại đơn đã lưu (còn gọi là *reconstitution*); không chạy lại luật lúc tạo.
3. `StockItem.createEmpty(sku)`.
4. `PaymentAttempt.approved(...)` và `declined(...)`.
5. JDK: `List.of`, `LocalDate.of`.

Factory không nhất thiết là class riêng; static method thường đủ.

## T11. Domain Service

**Là gì.** Quy tắc nghiệp vụ cần nhiều object và không thuộc riêng object nào. Không trạng thái, không biết
database.

**Ví dụ**

1. `DiscountService`: cần đơn và danh sách chương trình. Trích
   [`DiscountService.java`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/DiscountService.java):
   ```java
   public void reprice(Order order) {
   order.promotionCode()
   .ifPresent(code -> order.applyDiscount(find(code).discountFor(order)));
   ```
2. Minh hoạ: chuyển tiền giữa hai tài khoản.
3. Minh hoạ: tính phí giao hàng từ đơn, địa chỉ và bảng giá vùng.
4. Minh hoạ: kiểm tra lịch phòng không trùng.

**Lỗi hay gặp.** Đẩy mọi logic vào `OrderDomainService`, `Order` lại thành anemic.

## T12. Policy (Strategy) và Specification

**Là gì.** *Policy*: một quy tắc thay được, đóng thành object. *Specification*: một điều kiện đúng/sai có tên,
ghép được.

Trích [`OrderSpecification.java`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/OrderSpecification.java):
```java
public interface OrderSpecification {
boolean isSatisfiedBy(Order order);
default OrderSpecification and(OrderSpecification other) {
```

**Ví dụ**

1. `MinimumSubtotal(500.000).and(MinimumQuantity(3))` cho mã `GIAM10`.
2. `Discount.PercentOff` và `AmountOff`: hai policy tính tiền giảm.
3. Minh hoạ: điều kiện vay `IncomeAbove.and(NoBadDebt)`.
4. Minh hoạ: policy hoàn tiền: trước 24 giờ hoàn 100%, sau đó 50%.

**Khi không cần.** Một điều kiện dùng một chỗ: viết `if`.

## T13. Repository

**Là gì.** Giống một tập hợp trong bộ nhớ chứa các aggregate: lấy ra, cất vào cả khối.

**Ví dụ**

1. `OrderRepository`: `findByNumber`, `findByNumberForUpdate`, `save`.
2. `StockItemRepository`: khoá theo SKU tăng dần để tránh deadlock.
3. **Không có** `OrderLineRepository`: dòng đơn đi qua `Order`.
4. Minh hoạ: `LoanRepository`, `AppointmentRepository`.

| | Repository (DDD) | DAO | Spring Data repository |
|--|------------------|-----|------------------------|
| Đơn vị | Aggregate | Bảng | Entity JPA |
| Interface nói | Ngôn ngữ nghiệp vụ | Thao tác database | CRUD chung |
| Ở đâu | Lõi | Hạ tầng | Hạ tầng |

Hai kiểu (Vernon): *collection-oriented* (`add`, không cần `save` lại) và *persistence-oriented* (`save` rõ
ràng, như repo này).

## T14. Persistence Ignorance (không biết cách được lưu)

**Ví dụ**

1. `Order` không có annotation JPA.
2. `OrderJpaEntity` là class riêng, `OrderMapper` dịch qua lại.
3. Thoả hiệp có thật trong repo: `Order` vẫn mang `version` của khoá lạc quan.

Trích [`OrderMapper.java`](../../hexagonal/with-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/ordering/OrderMapper.java):
```java
static Order toDomain(OrderJpaEntity entity) {
```

**Cái giá.** Mapper dài và dễ quên trường mới.

## T15. Application Service

**Là gì.** Người điều phối use case: lấy aggregate, bảo nó làm, lưu, gọi ra ngoài, quản transaction. **Không
chứa quy tắc.**

Trích [`CancelOrderService.java`](../../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/CancelOrderService.java):
```java
Order order = Orders.lock(orders, command.orderNumber());
if (order.isPaidAndNotShipped()) {
inventory.release(StockRequests.from(order));
payment.refund(order.paymentReference(), order.total());
order.cancel();
Order saved = orders.save(order);
OrderNotices.publishEventsOf(order, notices);
return OrderView.from(saved);
```

| Câu hỏi | Application Service | Domain Service |
|---------|---------------------|----------------|
| Biết transaction, repository? | Có | Không |
| Chứa quy tắc nghiệp vụ? | Không | Có |
| Ví dụ | `CancelOrderService` | `DiscountService` |

Phép thử: bỏ service đi, viết CLI mới, có phải chép lại câu `if` nghiệp vụ nào không?

## T16. Trạng thái là một phần của model

**Ví dụ:** `DRAFT → CONFIRMED → SHIPPED → DELIVERED`, nhánh `PAYMENT_FAILED`, `CANCELLED`. Thất bại cũng có
tên và luật: đơn `PAYMENT_FAILED` không sửa dòng được nhưng xác nhận lại được.

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> CONFIRMED: confirm
    DRAFT --> PAYMENT_FAILED: markPaymentFailed
    PAYMENT_FAILED --> CONFIRMED: confirm
    CONFIRMED --> SHIPPED: ship
    SHIPPED --> DELIVERED: deliver
    DRAFT --> CANCELLED: cancel
    PAYMENT_FAILED --> CANCELLED: cancel
    CONFIRMED --> CANCELLED: cancel
```

Ví dụ khác (minh hoạ): phiếu hỗ trợ `mở → đang xử lý → đóng → mở lại`; lịch khám `đặt → đến → xong/vắng`.

## T17. Domain Event

**Là gì.** Một việc nghiệp vụ **đã** xảy ra, tên ở thì quá khứ, không đổi được.

Trích [`OrderConfirmed.java`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/OrderConfirmed.java):
```java
public record OrderConfirmed(OrderNumber orderNumber, EmailAddress customerEmail, Money total)
implements OrderEvent {}
```

| Event (đã xảy ra) | Command (đang yêu cầu) |
|-------------------|------------------------|
| `OrderConfirmed` | `ConfirmOrder` |
| `StockReserved` (minh hoạ) | `ReserveStock` |
| `PaymentDeclined` (minh hoạ) | `ChargeCard` |
| Có thể không ai nghe | Phải có đúng một bên xử lý |
| Không từ chối được | Từ chối được |

`Order` ghi nhận event, application service lấy ra bằng `pullEvents()` rồi phát.

## T18. Intention-Revealing Interface và Tell, Don't Ask

**Là gì.** Tên method nói **ý định**. Bảo object làm, đừng hỏi dữ liệu rồi tự quyết thay nó.

| Hỏi rồi tự quyết | Bảo làm |
|------------------|---------|
| `if (stock.getAvailable() >= n) stock.setReserved(...)` | `stock.reserve(n)` |
| `order.setStatus(SHIPPED)` | `order.ship()` |
| `account.setBalance(account.getBalance() - x)` | `account.withdraw(x)` |

## T19. Supple design: các ý còn lại của Evans

| Tên | Nói đơn giản | Ví dụ |
|-----|--------------|-------|
| Assertions | Nói rõ điều kiện trước, sau | `applyDiscount` từ chối số lớn hơn tiền hàng |
| Conceptual Contours | Cắt class theo đường ranh tự nhiên của nghiệp vụ | `Promotion` = điều kiện + cách giảm |
| Standalone Class | Ít phụ thuộc nhất có thể | `Money` |
| Make implicit concepts explicit | Ý đang ẩn trong `if` thì cho nó một cái tên | `isPaidAndNotShipped()` |

## T20. Ranh giới nhất quán và khoá

**Là gì.** *Consistency boundary*: phạm vi phải đúng ngay trong một transaction, thường là một aggregate.

**Ví dụ**

1. Hai khách mua món cuối: `StockItem` bị khoá, người sau bị từ chối.
2. Hai nhân viên sửa cùng đơn: `version` khác nhau, người lưu sau được báo làm lại (*optimistic locking*).
3. Khoá trước rồi mới làm (*pessimistic locking*): `findByNumberForUpdate`.
4. Minh hoạ: hai người đặt một ghế máy bay.

## T21. Khi nào KHÔNG cần DDD

| Nên dùng | Không nên |
|----------|-----------|
| Nhiều quy tắc, hay đổi | CRUD danh mục |
| Có domain expert để hỏi | Công cụ nội bộ dùng vài tháng |
| Từ ngữ khác nhau giữa các phòng | Chỉ chuyển dữ liệu từ A sang B |

Trong repo, phần sản phẩm cố ý giữ CRUD: [`Product`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/inventory/domain/Product.java)
là record đơn giản, không aggregate.
