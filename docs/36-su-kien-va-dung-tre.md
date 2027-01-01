# Chương 36: Sự kiện và đúng trễ

## Mục tiêu

Đọc xong chương này, bạn:
- kể được đường đi của một sự kiện, từ lúc `Order` ghi nó tới lúc email được gửi;
- phân biệt được sự kiện của model với bản tin gửi cho vùng khác;
- nói được được gì, mất gì nếu mỗi transaction chỉ sửa một aggregate;
- kể được ba điều có thể sai với một tin nhắn, và code ở đây xử lý từng điều tới đâu.

| Câu hỏi | Mục |
|---------|-----|
| Xác nhận đơn xong phải làm thêm vài việc thì viết thế nào? | 1 |
| Vùng khác nhận cái gì? | 2 |
| Sao xác nhận đơn lại sửa nhiều aggregate trong một transaction? | 3 |
| Điểm thưởng tới sau đơn thì có sao không? | 4 |
| Tin đến hai lần, sai thứ tự, hoặc không đến thì sao? | 5 |

Câu chuyện của chương: cửa hàng muốn làm thêm hai việc khi một đơn được xác nhận. Gửi email cho khách, và cộng điểm thưởng: cứ
đủ 10.000đ được 1 điểm, huỷ đơn thì mất điểm của đơn đó. Cả hai chỉ có ở bản [hexagonal/with-ddd/](../hexagonal/with-ddd/).

```mermaid
sequenceDiagram
    accTitle: Đơn lưu xong thì email và điểm thưởng mới chạy
    participant U as Use case<br/>xác nhận
    participant O as Order
    participant DB as Database
    participant L as Listener
    U->>O: confirm()
    O-->>O: ghi OrderConfirmed
    U->>DB: lưu đơn
    U-->>L: phát bản tin (còn chờ)
    U->>DB: commit
    U->>L: commit xong, Spring gọi
    L->>L: gửi email, cộng điểm
```

## 1. Domain Event
<!-- khái niệm: Domain Event -->

### Chuyện hỏng

Cách thẳng nhất là gọi tiếp trong use case xác nhận đơn:

<!-- minh hoạ -->
```java
order.confirm(paymentReference);
orders.save(order);
emailSender.send(confirmationFor(order));
loyalty.addPoints(order.customerEmail(), order.total());
```

Mỗi việc mới là một dòng và một thứ phải tiêm thêm vào. Tệ hơn, cả bốn dòng nằm trong một transaction: máy chủ email không trả
lời thì ném lỗi, transaction rollback, đơn không được xác nhận, trong khi tiền đã thu.

### Vì sao nó ra đời

Evans ghi trong *DDD Reference*, mục Domain Events: nhìn trạng thái của một object thì biết nó đang thế nào, nhưng không thấy rõ
chuyện gì đã làm nó thành như vậy. Những chuyện mà người làm nghiệp vụ quan tâm, muốn được báo, thì nên thành object riêng.

### Nó là gì

**Domain Event là một object của model ghi lại một việc nghiệp vụ đã xảy ra.** Tên ở thì quá khứ, nội dung không sửa được.

Ngoài đời: sổ giao ca ở quầy ghi "10 giờ, đơn của An đã thu tiền". Người ghi không cần biết ai sẽ đọc sổ.

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/OrderConfirmed.java -->
```java
public record OrderConfirmed(OrderNumber orderNumber, EmailAddress customerEmail, Money total)
        implements OrderEvent {}
```

`OrderEvent` là interface chung cho các sự kiện của đơn; repo có hai: `OrderConfirmed` và `OrderCancelled`. `Order` ghi sự kiện
đúng lúc việc xảy ra, vào một danh sách của riêng nó:

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    public void confirm(String newPaymentReference) {
        ensureCanBeConfirmed();
        status = OrderStatus.CONFIRMED;
        paymentReference = newPaymentReference;
        events.add(new OrderConfirmed(number, customerEmail, total()));
    }

    /** Lấy các sự kiện đã ghi nhận và xoá khỏi đơn, để mỗi sự kiện chỉ được phát một lần. */
    public List<OrderEvent> pullEvents() {
        List<OrderEvent> pulled = List.copyOf(events);
        events.clear();
        return pulled;
    }
```

Bản tóm tắt của Evans nói sự kiện thường mang cả thời điểm xảy ra. Record ở đây không có: hai việc theo sau không cần tới.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Lệnh (command), như `ConfirmOrderCommand` | Lệnh là việc **muốn** làm, gửi tới đúng một nơi, từ chối được. Sự kiện là việc **đã** xong, ai nghe cũng được, không từ chối được |
| Dòng log | Log để người đọc khi tìm lỗi. Code không chạy theo nó |
| Sự kiện của Spring (`ApplicationEventPublisher`) | Đó là **phương tiện chở**. Ở repo, `SpringOrderNoticePublisher` dùng nó; `Order` không biết Spring |

### Trước và sau

**Trước:** đoạn bốn dòng ở "Chuyện hỏng". **Sau:** use case chỉ lưu rồi phát những gì đơn đã ghi:

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/ConfirmOrderService.java -->
```java
                Order saved = orders.save(order);
                OrderNotices.publishEventsOf(order, notices);
```

`publishEventsOf` lấy sự kiện ra khỏi đơn và phát từng cái:

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/OrderNotices.java -->
```java
    static void publishEventsOf(Order order, OrderNoticePublisher publisher) {
        order.pullEvents().forEach(event -> publisher.publish(toNotice(event)));
    }
```

`OrderNoticePublisher` là một cửa ra (port) của use case. Lớp `SpringOrderNoticePublisher` ở module `bootstrap` hiện thực nó bằng
`ApplicationEventPublisher` của Spring. `toNotice` là việc của mục 2.

Người nghe nằm ở một module khác:

<!-- trích: hexagonal/with-ddd/adapter-in-event/src/main/java/com/example/shop/adapter/event/OrderConfirmedListener.java -->
```java
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void on(OrderConfirmedNotice notice) {
        try {
            sendOrderConfirmation.send(notice);
        } catch (RuntimeException e) {
            log.error("Không gửi được email cho đơn {}", notice.orderNumber(), e);
        }
    }
```

`AFTER_COMMIT` nghĩa là: tin được phát trong transaction, nhưng method này chỉ chạy **sau khi** database đã chốt xong. Đơn lưu
hỏng thì nó không chạy. Đơn lưu rồi mà email hỏng thì đơn vẫn `CONFIRMED`. (Chữ `Notice` là gì, mục 2.)

Nó vẫn chạy trên thread của request, nên khách chờ cả thời gian gửi email.

### Thử phá

Thay annotation trên method bằng `@EventListener` (chạy ngay lúc phát tin), rồi:

```bash
./gradlew :hexagonal:with-ddd:bootstrap:test --tests '*OrderConfirmationEmailTest*'
```

```text
Email khi đơn được xác nhận (D16, D26) > D16: Chỉ gửi sau khi commit; transaction rollback thì không gửi FAILED
    java.lang.AssertionError: 
    Expecting empty but was: [Email[to=an@example.com, subject=Đơn ORD-90000001 đã được xác nhận, body=Chúng tôi đã nhận 1000 đồng. Đơn sẽ sớm được giao.]]
4 tests completed, 1 failed
```

Email đi khi transaction còn chưa xong. Giờ thử chế độ nửa vời hơn, `BEFORE_COMMIT` (chạy ngay **trước** khi chốt):
`./gradlew -p hexagonal/with-ddd check` **vẫn xanh**. Test ở trên không phân biệt được hai chế độ, vì transaction bị rollback
thì listener `BEFORE_COMMIT` cũng không chạy.

Hai chế độ khác nhau ở hai chỗ. Với `BEFORE_COMMIT`, email được gửi khi transaction còn mở, nên khoá bị giữ suốt lúc gửi
([chương 6](06-lap-rap-va-transaction.md)). Nặng hơn là khi code chạy hết mà chính lệnh commit hỏng. Tác giả dựng chuyện đó bằng một test tạm (không có trong repo):
một ràng buộc database chỉ kiểm lúc commit, rồi phát tin trong transaction.

| Listener chạy lúc | Commit hỏng, email đã gửi |
|-------------------|---------------------------|
| `AFTER_COMMIT` | 0 |
| `BEFORE_COMMIT` | 1: khách được báo về một đơn không được lưu |

Nhớ hoàn lại.

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| Gọi thẳng bộ gửi email sau khi transaction xong | Cũng gửi sau commit, nhưng use case phải biết mọi việc theo sau |
| Nghe sự kiện trước khi commit | Commit hỏng thì email đã đi |
| Ghi tin vào database rồi có tác vụ gửi, gọi là Outbox (mục 5) | Không mất tin, nhưng thêm một bảng, một tác vụ nền và việc gửi lặp; ngoài phạm vi sách |

Repo chọn sự kiện của model, xử lý sau commit.

### Được gì, mất gì

Có một cách rẻ hơn cần so trước: gọi thẳng bộ gửi email **sau khi** `transaction.call(...)` trả về, bọc trong `try`. Cách đó cũng
gửi sau commit và email hỏng cũng không kéo đơn theo. Hai cái được ấy đến từ "sau commit", không phải từ sự kiện. Cái sự kiện
thêm vào là: use case không cần biết ai làm gì tiếp.

| Được | Ví dụ |
|------|-------|
| Thêm người nghe cho tin **đã có sẵn** không sửa đơn và use case | [Chương 14](14-context-map.md) làm thử: 0 file |
| Việc phụ hỏng không kéo đơn hỏng theo | Email lỗi, đơn vẫn `CONFIRMED` |
| Đơn không biết ai quan tâm | `Order` không import gì của email |

| Mất | Ví dụ |
|-----|-------|
| Đọc use case không thấy hết chuyện gì xảy ra | Phải đi tìm listener |
| Người nghe cần một tin chưa có thì vẫn phải sửa bên gửi | Thêm điểm thưởng: sửa 10 file của bán hàng, vì lúc đó chưa có tin "đơn đã huỷ" |
| Việc phụ hỏng thì không ai làm lại | Mục 5 |
| Đúng hay sai nằm ở một annotation | Đổi `AFTER_COMMIT` thành `BEFORE_COMMIT` mà test xanh |

### Khi nào dùng, khi nào thừa

**Dùng khi** có việc đi sau được phép trễ hoặc hỏng riêng, và danh sách các việc đó còn dài ra.

**Thừa khi** chỉ có một việc theo sau, gọi thẳng cho dễ đọc. Việc phải thành công cùng đơn thì càng không dùng sự kiện: giữ
hàng ở repo này được gọi thẳng, trong cùng transaction (mục 3).

## 2. Integration Event
<!-- khái niệm: Integration Event -->

### Chuyện hỏng

Email và điểm thưởng là hai vùng khác ([chương 13](13-bounded-context.md)). Nếu chúng nhận thẳng `OrderConfirmed` thì chúng cầm
`OrderNumber`, `EmailAddress` của vùng đơn hàng. Vùng đơn hàng sửa model của mình, hai vùng kia phải sửa theo.

### Vì sao nó ra đời

Model bên trong cần được đổi tự do. Cái đưa ra ngoài thì là một lời hứa, đổi phải báo trước. Hai thứ có nhịp đổi khác nhau nên
là hai object.

### Nó là gì

**Integration Event là bản tin một vùng công bố cho vùng khác, chỉ gồm dữ liệu đơn giản mà bên nhận hiểu được.**

Ngoài đời: sổ giao ca ghi tắt theo kiểu của quầy; giấy báo gửi cho khách thì viết theo mẫu cố định.

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/api/OrderConfirmedNotice.java -->
```java
public record OrderConfirmedNotice(String orderNumber, String customerEmail, long total)
        implements OrderNotice {}
```

Nó nằm trong package `ordering.api`, đúng cái "tờ tin" đã gặp ở [chương 14](14-context-map.md).

### Đừng nhầm với

| | `OrderConfirmed` | `OrderConfirmedNotice` |
|---|------------------|------------------------|
| Là | Domain Event | Integration Event |
| Ai đọc | Chỉ vùng đơn hàng | Vùng khác |
| Kiểu dữ liệu | Value object | `String`, `long` |
| Đổi có phải báo ai không | Không | Có |

"Integration" không có nghĩa là phải có hệ thống hàng đợi tin. Ở đây bản tin đi trong bộ nhớ của một ứng dụng.

### Trước và sau

**Trước:** phát thẳng sự kiện của model. **Sau:** đổi sang bản tin ngay tại cửa ra:

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/OrderNotices.java -->
```java
    private static OrderNotice toNotice(OrderEvent event) {
        return switch (event) {
            case OrderConfirmed confirmed ->
                    new OrderConfirmedNotice(
                            confirmed.orderNumber().value(),
                            confirmed.customerEmail().value(),
                            confirmed.total().amount());
            case OrderCancelled cancelled ->
                    new OrderCancelledNotice(
                            cancelled.orderNumber().value(), cancelled.customerEmail().value());
        };
    }
```

`OrderNotice` là interface chung của các bản tin. `OrderEvent` là `sealed`, nên thêm một sự kiện mới mà quên đổi nó thành bản tin thì `switch` này không compile.

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| Đưa thẳng `OrderConfirmed` của model cho vùng khác | Model đổi là mọi người nghe phải sửa |
| Gửi cả object `Order` | Người nghe gọi được cả method đổi đơn |
| Gửi một `Map` hoặc chuỗi JSON | Sai tên trường thì compiler không biết |

Repo chọn một `record` riêng chỉ có dữ liệu đơn giản.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Model đổi mà bên nghe không phải sửa | Vùng đơn hàng đổi `OrderNumber` thì email và điểm không biết |
| Bên nghe không phụ thuộc model của đơn | Luật ArchUnit cấm vùng khác dùng `ordering.domain` |
| Sẵn hình dạng nếu sau này tách ứng dụng | Toàn `String` và `long` |

| Mất | Ví dụ |
|-----|-------|
| Hai class gần giống nhau cho mỗi sự kiện | `OrderConfirmed` và `OrderConfirmedNotice` |
| Thêm một bước đổi | `OrderNotices` |
| Đổi bản tin vẫn làm gãy mọi người nghe | [Chương 14, thử 2](14-context-map.md): đổi tên `total` thì hai nơi không compile |

### Khi nào dùng, khi nào thừa

**Dùng khi** người nghe ở vùng khác.

**Thừa khi** người nghe cùng vùng với người phát. Lúc đó đưa thẳng Domain Event.

## 3. Một transaction, một aggregate

Vernon khuyên: một transaction sửa một aggregate ([chương 19](19-aggregate.md)). Xác nhận đơn ở repo sửa `Order` **và** mọi
`StockItem` của đơn trong một transaction. Đó là chỗ cố ý làm khác ([ADR 009](adr/009-ranh-gioi-aggregate.md)).

Bản làm đúng lời khuyên trông thế này. **Sơ đồ minh hoạ, repo không có bản này:**

```mermaid
flowchart TB
    accTitle: Xác nhận đơn khi mỗi transaction chỉ sửa một aggregate
    T1["T1: đơn thành<br/>'chờ giữ hàng'"] --> T2["T2, T3...: giữ<br/>từng mặt hàng"]
    T2 -->|"đủ cả"| P["Thu tiền"]
    P -->|"thu được"| T4["T cuối: đơn<br/>CONFIRMED"]
    P -->|"thẻ bị từ chối"| B["Bù: nhả những<br/>món đã giữ"]
    T2 -->|"thiếu một món"| B
    B --> H["Đơn ghi<br/>lý do hỏng"]
```

Nối giữa các transaction là sự kiện. **Bước bù** là thao tác ngược để gỡ một việc đã commit, vì lúc đó không còn rollback được
nữa.

| Được | Ví dụ |
|------|-------|
| Mỗi transaction khoá ít, ngắn | Không giữ khoá nhiều mặt hàng trong lúc chờ cổng thanh toán |
| Không phải khoá theo thứ tự | Mỗi lần chỉ khoá một `StockItem` |
| Hai vùng không cần chung database | Chỉ nói chuyện bằng tin |

| Mất | Ví dụ |
|-----|-------|
| R10 không còn đúng ngay | Có lúc đơn mới giữ được một nửa, và người khác có thể bị báo hết hàng oan. [Chương 20](20-ranh-gioi-aggregate.md) kết luận R10 phải đúng ngay |
| Thêm trạng thái mà khách nhìn thấy | "Chờ giữ hàng", "hết hàng" |
| Phải viết và test bước bù | Cả trường hợp bước bù cũng hỏng |
| Khách không có kết quả ngay | API phải trả "đang xử lý", hợp đồng hiện tại trả luôn `CONFIRMED` |
| Tin mất thì đơn kẹt giữa đường | Cần cơ chế ở mục 5 |

Repo giữ một transaction vì khách bấm xác nhận cần biết ngay còn hàng hay không, và hai vùng đang chung một database. Đó là lựa
chọn cho bài toán nhỏ này. Nó đổi khi một mặt hàng bị giành nhiều, hoặc kho chuyển sang ứng dụng riêng.

## 4. Eventual Consistency
<!-- khái niệm: Eventual Consistency -->

### Chuyện hỏng

Cộng điểm trong cùng transaction với đơn. Bảng điểm đang bảo trì, câu ghi điểm ném lỗi, cả transaction rollback. Khách đã bị thu
tiền cho một đơn không được xác nhận, chỉ vì cửa hàng không ghi được 40 điểm.

### Vì sao nó ra đời

[Chương 20](20-ranh-gioi-aggregate.md) có câu hỏi của Vernon: làm cho dữ liệu khớp là việc **của ai**? An bấm xác nhận để mua áo.
Cộng điểm là việc của hệ thống, An không đứng chờ nó. Việc như vậy được phép trễ.

### Nó là gì

**Eventual consistency (đúng trễ) là chấp nhận hai phần dữ liệu lệch nhau một lúc, với một cơ chế đưa chúng về khớp.**

Ngoài đời: mua hàng xong ra về, điểm thẻ thành viên tối mới cộng.

Repo mới có nửa sau của định nghĩa ở mức tối thiểu: tin được đưa đi **đúng một lần thử**. Lần đó hỏng thì không có gì làm lại,
và hai bên lệch mãi (mục 5). Hệ thống thật cần cơ chế làm lại.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| "Rồi sẽ tự đúng" | Không tự. Phải có người đưa tin và người nhận. Mất tin thì lệch mãi |
| Bất đồng bộ (chạy ở thread khác) | Ở repo, điểm được cộng trên cùng thread. Cái làm nên đúng trễ là **hai transaction**, không phải hai thread |
| Invariant | Invariant phải đúng ngay ([chương 18](18-invariant.md)). Điểm khớp với đơn không phải invariant |

### Trước và sau

**Trước,** minh hoạ: use case xác nhận gọi luôn phần điểm.

<!-- minh hoạ -->
```java
orders.save(order);
loyaltyAccounts.addPoints(order.customerEmail(), order.total()); // cùng transaction
```

**Sau:** đơn commit xong, listener mở một transaction **mới** cho điểm:

<!-- trích: hexagonal/with-ddd/adapter-in-event/src/main/java/com/example/shop/adapter/event/LoyaltyPointsListener.java -->
```java
    private void inNewTransaction(String orderNumber, Runnable work) {
        try {
            newTransaction.executeWithoutResult(status -> work.run());
        } catch (RuntimeException e) {
            log.error("Không cộng được điểm cho đơn {}", orderNumber, e);
        }
    }
```

`newTransaction` được cấu hình như sau, trong constructor của listener:

<!-- trích: hexagonal/with-ddd/adapter-in-event/src/main/java/com/example/shop/adapter/event/LoyaltyPointsListener.java -->
```java
        newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
```

*Propagation* là cách một đoạn code xử sự khi đã có sẵn một transaction. Mặc định của Spring là dùng chung cái đang có.
`REQUIRES_NEW` thì luôn mở cái mới. Ở đây "cái đang có" là transaction của đơn, vừa commit xong: nó không ghi thêm được nữa.

### Thử phá

Xoá dòng `setPropagationBehavior(...)` trong constructor của listener, rồi:

```bash
./gradlew :hexagonal:with-ddd:bootstrap:test --tests '*LoyaltyPointsTest*'
```

```text
Điểm thưởng: nhất quán sau cùng giữa hai aggregate (D28) > D28: Đơn được xác nhận thì khách được điểm, gửi lại yêu cầu không được thêm FAILED
    expected: 20L
     but was: 0L
4 tests completed, 1 failed
```

Lúc listener chạy, transaction cũ đã commit nhưng chưa được dọn khỏi thread. Bỏ `REQUIRES_NEW` thì code dùng lại nó, và câu ghi
đầu tiên ném `No active transaction for update or delete query`. Listener bắt lỗi, nên API vẫn trả thành công; dấu vết duy nhất
là một dòng `ERROR` trong log, và khách không có điểm. Nhớ hoàn lại.

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| Cộng điểm trong cùng transaction với đơn | Phần điểm hỏng thì đơn cũng không bán được |
| Use case gọi phần điểm sau khi commit | Use case của đơn phải biết có phần điểm |
| Ghi tin vào database rồi làm lại tới khi được (Outbox, mục 5) | Không mất điểm, nhưng thêm một bảng và một tác vụ nền; ngoài phạm vi sách |

Repo chọn nghe sự kiện sau commit, thử một lần.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Phần điểm hỏng, đơn vẫn bán được | Test đổi tên bảng điểm: đơn vẫn `CONFIRMED` |
| Khoá của đơn và của kho đã thả trước khi đụng tới tài khoản điểm | Hai transaction riêng |
| Mỗi transaction một aggregate | `LoyaltyAccount` sửa một mình |

| Mất | Ví dụ |
|-----|-------|
| Có lúc đơn đã xác nhận mà chưa có điểm | Rất ngắn khi mọi thứ ổn; mãi mãi nếu listener hỏng |
| Khách vẫn phải chờ phần điểm | Listener chạy trên thread của request |
| Phải lo tin lặp, tin sai thứ tự, tin mất | Mục 5 |
| Phải cấu hình transaction đúng | Thử phá ở trên |

### Khi nào dùng, khi nào thừa

**Dùng khi** nghiệp vụ trả lời được "trễ một lúc có sao không?" là không sao, và hỏng phần sau không được làm hỏng phần trước.

**Thừa khi** phải đúng ngay, như giữ hàng; hoặc khi phần sau hỏng thì cả việc **nên** hỏng theo.

## 5. Ba điều có thể sai với một tin nhắn

### Tin đến hai lần

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/loyalty/domain/LoyaltyAccount.java -->
```java
    /** Đơn đã ghi rồi thì bỏ qua, nên nhận lại thông báo cũ không làm khách được thêm điểm. */
    public void earn(OrderReference order, Money paid) {
        pointsByOrder.putIfAbsent(order, paid.amount() / MONEY_PER_POINT);
    }
```

Tài khoản không giữ một con số tổng, mà giữ **điểm theo từng đơn**. Nhờ vậy nó biết đơn nào đã ghi. Đổi `putIfAbsent(...)`
thành phép cộng dồn, `merge(order, ..., Long::sum)`, rồi chạy `check`:

```bash
./gradlew -p hexagonal/with-ddd check --continue
```

```text
Tài khoản điểm thưởng (D28) > D28: Nhận cùng một thông báo hai lần chỉ cộng một lần FAILED
    expected: 20L
     but was: 40L
Tài khoản điểm thưởng (D28) > D28: Tin huỷ đến trước tin xác nhận thì đơn vẫn không được điểm FAILED
    expected: 0L
     but was: 20L
21 tests completed, 2 failed
```

Gradle chỉ in dòng đếm cho module có test đỏ, nên 21 là số test của riêng `domain`. Chỉ test của `domain` bắt được. Test qua HTTP vẫn xanh, vì trong một lần chạy bình thường tin không bao giờ lặp: gửi lại yêu cầu
xác nhận thì use case trả kết quả cũ, không phát tin nữa (R12).

Email không có chống lặp ở phía người nhận. Nó chỉ dựa vào việc tin được phát một lần.

### Tin đến sai thứ tự

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/loyalty/domain/LoyaltyAccount.java -->
```java
    public void revoke(OrderReference order) {
        pointsByOrder.put(order, 0L);
    }
```

Huỷ đơn thì ghi **0 điểm**, không xoá dòng. Nếu tin "đã huỷ" tới trước, dòng 0 điểm nằm đó, và tin "đã xác nhận" tới muộn bị
`putIfAbsent` bỏ qua.

Sai thứ tự xảy ra được cả khi không có hàng đợi tin: đơn đã commit là ai cũng thấy, nên một request huỷ, chạy trên thread khác,
có thể làm xong và trừ điểm trước khi thread xác nhận kịp cộng điểm, chẳng hạn vì nó còn đang chờ gửi email.

Còn khi hai tin tới **cùng lúc**, trên hai request? Code khoá dòng tài khoản trước khi đọc (`findForUpdate`). Nhưng chưa có test
nào canh: bỏ `@Lock` đi thì `check` vẫn xanh.

### Tin không đến

Hai đường mất tin, cả hai đều có thật trong code này:

- listener ném lỗi: chỉ ghi log. Email hỏng là mất, không ai gửi lại;
- ứng dụng tắt sau khi đơn commit và trước khi listener chạy: tin chỉ nằm trong bộ nhớ.

Cách chữa quen thuộc là **Outbox**: trong cùng transaction với đơn, ghi bản tin vào một bảng. Một tác vụ khác đọc bảng đó, gửi,
rồi đánh dấu đã gửi. Đơn và bản tin cùng được lưu hoặc cùng không.

```mermaid
flowchart LR
    accTitle: Outbox ghi bản tin cùng transaction với đơn rồi mới gửi
    subgraph T["Một transaction"]
        O["Lưu đơn"]
        B["Ghi bản tin<br/>vào bảng outbox"]
    end
    B --> J["Tác vụ<br/>đọc bảng"]
    J --> S["Gửi, đánh dấu<br/>đã gửi"]
```

Outbox không làm tin đến đúng một lần: tác vụ gửi xong mà chết trước khi đánh dấu thì lần sau gửi lại. Nên người nhận vẫn phải
chịu được tin lặp, như `LoyaltyAccount`. Repo **không** làm Outbox; nó nằm ngoài phạm vi.

| Điều có thể sai | Code xử lý | Canh bằng test |
|-----------------|------------|----------------|
| Đến hai lần | Điểm: nhớ theo đơn. Email: không | Điểm: test `domain` |
| Sai thứ tự | Ghi 0 thay vì xoá | Test `domain` |
| Sai thứ tự, kiểu hai tin đến cùng lúc | Khoá dòng tài khoản | Không |
| Không đến | Không làm lại. Listener lỗi thì có dòng log; ứng dụng tắt thì không có gì | Chỉ có test rằng đơn vẫn `CONFIRMED` |

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Gọi email trong transaction của đơn | Email hỏng làm đơn hỏng, hoặc email đi trước khi đơn được lưu | Phát tin, nghe sau commit |
| Ghi database trong listener `AFTER_COMMIT` mà không mở transaction mới | Không ghi được, request vẫn báo thành công | `REQUIRES_NEW` |
| Tài khoản chỉ giữ tổng điểm | Tin lặp làm cộng hai lần | Nhớ đã xử lý đơn nào |
| Tưởng phát sự kiện là đã chắc chắn được làm | Mất tin mà không ai biết | Nói rõ mất được hay không; không được thì cần Outbox |
| Biến mọi lời gọi thành sự kiện | Không đọc được luồng chạy | Chỉ việc được phép trễ ([chương 34](34-ddd-co-dang-khong.md#5-bốn-kiểu-làm-ddd-nửa-vời)) |

## Bài tập

1. **Thêm một việc.** Cửa hàng muốn báo cho bộ phận đóng gói **mã đơn** khi đơn được xác nhận, hỏng cũng không sao. Kể những thứ
   phải thêm, và những file **không** phải sửa. Nếu họ cần biết cả danh sách hàng thì thêm chỗ nào?
2. **Xoá thay vì ghi 0.** Đổi `revoke` thành `pointsByOrder.remove(order)`. Test nào đỏ? Vì sao?
3. **Đúng ngay hay được trễ?** Với mỗi việc, chọn và nói vì sao: giữ hàng, thu tiền, gửi email xác nhận, cộng điểm.

## Tự kiểm tra

1. Domain Event khác lệnh ở đâu?
2. Vì sao email được gửi sau commit chứ không phải trước?
3. `OrderConfirmed` và `OrderConfirmedNotice` khác nhau thế nào, vì sao cần cả hai?
4. Bước bù là gì, và khi nào phải viết nó?
5. Ba điều có thể sai với một tin nhắn là gì?

Đáp án: [phụ lục đáp án, chương 36](phu-luc-dap-an.md#chương-36).

## Đọc thêm

- Eric Evans, [DDD Reference](https://www.domainlanguage.com/ddd/reference/), 2015, mục Domain Events.
- Vaughn Vernon, *Effective Aggregate Design*,
  [phần 2](https://dddcommunity.org/wp-content/uploads/files/pdf_articles/Vernon_2011_2.pdf), 2011: nối các aggregate bằng đúng
  trễ.
- [ADR 011](adr/011-domain-event-sau-commit.md): vì sao sự kiện được xử lý sau commit.
- [Chương 37](37-ranh-gioi-ben-ngoai.md): ranh giới với bên ngoài, và khi hệ thống lớn lên.
