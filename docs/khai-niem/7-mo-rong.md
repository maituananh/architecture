# Phần 7: Mở rộng (hay đi cùng DDD và ba kiến trúc)

Các mẫu này không bắt buộc. Cột "trong repo" nói rõ cái nào có code. Cái ghi **không code** nằm ngoài phạm
vi đã chốt của dự án.

---

## M1. CQS và CQRS

**Là gì.** *CQS* (Bertrand Meyer): một method hoặc thay đổi, hoặc trả lời, không làm cả hai. *CQRS* (Greg
Young và nhiều người): tách **model** để ghi khỏi model để đọc.

| Mức | Ví dụ | Trong repo |
|-----|-------|------------|
| CQS | `order.ship()` đổi; `order.total()` chỉ đọc | Có, không tuyệt đối: `pullEvents()` vừa trả vừa xoá |
| CQRS nhẹ, chung database | Danh sách đơn đọc thẳng cột | `JpaOrderSummaryQuery` |
| CQRS nhẹ | Báo cáo join hai context | `JpaSalesReportQuery` |
| CQRS đầy đủ, hai kho | Ghi PostgreSQL, đọc Elasticsearch | không code |

**Lỗi hay gặp.** Nghĩ CQRS bắt buộc phải có event sourcing hay hai database.

## M2. Read Model và Projection

**Là gì.** *Read model*: hình dạng dữ liệu dành riêng để đọc. *Projection*: việc dựng read model từ dữ liệu
hay sự kiện.

Trích [`JpaSalesReportQuery.java`](../../hexagonal/with-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/reporting/JpaSalesReportQuery.java):
```java
from ordering.orders o
join ordering.order_lines l on l.order_number = o.order_number
join inventory.products p on p.sku = l.sku
```

Ví dụ khác (minh hoạ): bảng xếp hạng bán chạy tính sẵn; màn hình "đơn của tôi"; số chưa đọc trên chuông
thông báo.

**Ranh giới.** Đọc thì được đi tắt; **ghi** vẫn phải qua aggregate.

## M3. Eventual Consistency (nhất quán trễ)

**Là gì.** Các phần sẽ khớp nhau sau một lúc, không cần ngay.

**Ví dụ:** email đến sau khi đơn xác nhận; số "đã bán" trên trang sản phẩm cập nhật mỗi phút; chuyển khoản
liên ngân hàng báo "đang xử lý"; số lượt thích hiện khác nhau giữa hai máy.

Câu hỏi để quyết định: *chậm 5 giây thì ai bị thiệt?* Không ai thì trễ được.

**Trong repo (D28).** Đơn xác nhận và điểm thưởng nằm ở hai transaction. Trích
[`LoyaltyPointsListener.java`](../../hexagonal/with-ddd/adapter-in-event/src/main/java/com/example/shop/adapter/event/LoyaltyPointsListener.java):
```java
@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
void on(OrderConfirmedNotice notice) {
inNewTransaction(notice.orderNumber(), () -> updatePoints.orderConfirmed(notice));
}
```

Vì đến sau và đến bằng thông báo, bên nhận phải chịu được tin lặp và tin sai thứ tự. Trích
[`LoyaltyAccount.java`](../../hexagonal/with-ddd/domain/src/main/java/com/example/shop/loyalty/domain/LoyaltyAccount.java):
```java
public void earn(OrderReference order, Money paid) {
pointsByOrder.putIfAbsent(order, paid.amount() / MONEY_PER_POINT);
}
```

**Cái giá.** Cộng điểm lỗi thì đơn vẫn thành công nhưng điểm mất; muốn chắc cần M6. Tồn kho không làm
theo cách này, vì bán quá số hàng thì không sửa lại được bằng cách chờ.

## M4. Domain Event khác Integration Event

**Là gì.** *Domain event*: nội bộ một context, dùng kiểu của model, đổi tự do. *Integration event*: lời hứa với
bên ngoài, kiểu cơ bản, đổi phải cẩn thận.

Trích [`OrderConfirmedNotice.java`](../../hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/api/OrderConfirmedNotice.java):
```java
public record OrderConfirmedNotice(String orderNumber, String customerEmail, long total)
        implements OrderNotice {}
```

| | `OrderConfirmed` | `OrderConfirmedNotice` |
|--|------------------|------------------------|
| Kiểu | `OrderNumber`, `Money` | `String`, `long` |
| Người nhận | Trong Ordering | Notification |
| Đổi tên trường | Tự do | Phải báo người nhận |

## M5. Phát sự kiện sau commit

**Là gì.** Chỉ làm tác dụng phụ khi dữ liệu đã lưu thật.

**Ví dụ:** email, SMS, xoá cache, gọi webhook. Trong repo: `@TransactionalEventListener(AFTER_COMMIT)`.

Phản ví dụ: gửi email rồi transaction rollback, khách nhận thư cho đơn không tồn tại.

**Lỗ hổng còn lại.** Ứng dụng tắt giữa commit và gửi thì mất sự kiện (M6 giải quyết).

## M6. Transactional Outbox và Inbox (không code)

**Là gì.** *Outbox*: ghi sự kiện vào một bảng **trong cùng transaction** với dữ liệu, tiến trình khác đọc bảng
đó và gửi đi. *Inbox*: bên nhận ghi lại mã sự kiện đã xử lý để không làm hai lần.

```sql
-- Minh hoạ
BEGIN;
UPDATE orders SET status = 'CONFIRMED' WHERE order_number = 'ORD-1';
INSERT INTO outbox(id, type, payload) VALUES (..., 'OrderConfirmed', '{...}');
COMMIT;
```

**Khi cần:** mất sự kiện là mất tiền (trừ kho, xuất hoá đơn). Gửi có thể lặp, nên bên nhận phải idempotent.

## M7. Idempotency

**Là gì.** Làm một lần hay nhiều lần kết quả như nhau.

**Ví dụ**

1. Nút gọi thang máy bấm mười lần.
2. `Idempotency-Key` khi xác nhận đơn; lưu ở `PaymentAttempt`.
3. `FakePaymentAdapter` nhớ kết quả theo key nên không thu hai lần.
4. HTTP `PUT`, `DELETE` được thiết kế idempotent; `POST` thì không.

Trích [`FakePaymentAdapter.java`](../../hexagonal/with-ddd/adapter-out-payment/src/main/java/com/example/shop/adapter/payment/FakePaymentAdapter.java):
```java
return resultsByKey.computeIfAbsent(idempotencyKey, key -> decide(amount, paymentToken));
```

## M8. Saga và Process Manager (không code)

**Là gì.** Quy trình dài qua nhiều transaction, mỗi bước có **hành động bù** khi bước sau hỏng. (Saga: bài
của Garcia-Molina và Salem, 1987.)

| Bước | Bù khi hỏng |
|------|-------------|
| Giữ hàng | Trả hàng |
| Thu tiền | Hoàn tiền |
| Đặt xe giao | Huỷ xe |

Ví dụ khác: đặt tour (vé bay, khách sạn, xe). *Choreography*: các bên tự nghe sự kiện của nhau. *Orchestration*
(process manager): một nơi ra lệnh từng bước. Dự án không cần vì một transaction đủ.

## M9. Event Sourcing (không code)

**Là gì.** Lưu **chuỗi sự kiện** đã xảy ra, trạng thái hiện tại tính lại từ chuỗi đó. *Snapshot*: ảnh chụp
định kỳ để khỏi tính từ đầu.

```text
Minh hoạ
OrderCreated → LineAdded(AO, 2) → LineAdded(QUAN, 1) → LineRemoved(QUAN) → OrderConfirmed
```

Ví dụ đời thường: sổ cái kế toán (không tẩy xoá, sai thì ghi bút toán bù); lịch sử git; sao kê ngân hàng.

**Được:** lịch sử đầy đủ. **Mất:** truy vấn khó, đổi cấu trúc sự kiện khó. Domain event **không** đồng nghĩa
event sourcing: repo có event nhưng vẫn lưu trạng thái.

## M10. Unit of Work

**Là gì.** Gom các thay đổi rồi ghi một lần, cùng thành cùng bại.

**Ví dụ:** transaction database; persistence context của JPA; trong repo, lõi chỉ thấy `TransactionRunner`.

Trích [`TransactionRunner.java`](../../hexagonal/with-ddd/application/src/main/java/com/example/shop/application/TransactionRunner.java):
```java
public interface TransactionRunner {
<T> T call(Supplier<T> work);
```

## M11. Kết quả nghiệp vụ khác exception; Result và Notification

**Là gì.** Điều nghiệp vụ lường trước là **kết quả**; điều không mong đợi là **exception**.

| Tình huống | Cách báo |
|------------|----------|
| Thẻ bị từ chối | `PaymentDeclined` (trả về, được lưu) |
| Cổng thanh toán sập | `PaymentUnavailableException` (rollback) |
| Thêm dòng vào đơn đã giao | exception nghiệp vụ có tên |
| Form sai năm trường | gom lại báo một lần (*Notification*, Fowler) |

## M12. Test kiến trúc (fitness function)

**Là gì.** Luật kiến trúc viết thành test, vi phạm thì build đỏ.

Trích [`ArchitectureRulesTest.java`](../../hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java):
```java
static final ArchRule domain_has_no_setters =
noMethods()
```

Ví dụ luật: lõi không import Spring; context này không gọi vào ruột context kia; JPA entity không ra khỏi
module lưu trữ; các adapter không thấy nhau.

## M13. Modular Monolith

**Là gì.** Một ứng dụng triển khai, nhiều module có ranh giới rõ.

| | Monolith rối | Modular monolith | Microservices |
|--|--------------|------------------|---------------|
| Triển khai | Một | Một | Nhiều |
| Ranh giới | Không | Trong code | Qua mạng |
| Transaction chung | Có | Có (nên hạn chế) | Không |

Dự án này là modular monolith. Tách context thành service khi cần triển khai hoặc mở rộng riêng, và ranh giới
đã ổn định.

## M14. Package by layer, by feature và Vertical Slice

| Cách chia | Cấu trúc | Hợp khi |
|-----------|----------|---------|
| By layer | `web/`, `service/`, `repository/` | Nhỏ, ít nghiệp vụ |
| By feature / context | `ordering/`, `inventory/` | Nhiều nghiệp vụ |
| Vertical Slice (Jimmy Bogard) | `confirmorder/` chứa từ controller tới query | Các tính năng ít dùng chung |

## M15. Strangler Fig (chuyển đổi dần, không code)

**Là gì.** (Tên của Martin Fowler.) Xây phần mới quanh hệ cũ, chuyển từng chức năng, đến khi hệ cũ không còn
ai gọi.

**Đi từ N-Layer (minh hoạ):** (1) gom quy tắc từ service vào entity; (2) thay primitive bằng value object;
(3) tách interface cho chỗ gọi ra ngoài; (4) chia package theo context; (5) chỉ tách module khi ranh giới đã
rõ. Mỗi bước vẫn chạy được và test vẫn xanh.
