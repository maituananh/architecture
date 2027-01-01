# Mở rộng: khi cửa hàng lớn lên

Cửa hàng chạy tốt. Rồi những yêu cầu mới tới, và mỗi yêu cầu lại chạm vào một giới hạn của những gì đã học: báo cáo chậm,
email hỏng kéo đơn hỏng theo, khách bấm hai lần bị trừ tiền hai lần.

Phần này là các mẫu hay đi cùng DDD và ba kiến trúc. **Không mẫu nào bắt buộc.** Với mỗi mẫu, hãy hỏi trước: tôi có đang gặp
chuyện hỏng này không?

```mermaid
flowchart TD
    accTitle: Vấn đề nào dẫn tới mẫu nào
    A["Đọc danh sách, báo cáo chậm? <b>CQRS, read model</b> (M1, M2)"]
    B["Việc phụ làm hỏng việc chính? <b>Nhất quán trễ, sự kiện</b> (M3 đến M5)"]
    C["Mất sự kiện, làm lặp hai lần? <b>Outbox, idempotency</b> (M6, M7)"]
    D["Một việc trải qua nhiều hệ thống? <b>Saga</b> (M8)"]
    E["Cần toàn bộ lịch sử? <b>Event sourcing</b> (M9)"]
    F["Giữ code gọn khi lớn lên? <b>Các mẫu tổ chức</b> (M10 đến M15)"]
    A --> B --> C --> D --> E --> F
```

Ba mẫu Outbox, Saga và Event Sourcing **không có code** trong repo, chỉ có ví dụ minh hoạ, vì bài toán chưa cần tới chúng.

---

## M1. CQS và CQRS: đọc và ghi là hai việc khác nhau

**Chuyện hỏng.** Màn hình danh sách đơn hiện 20 dòng, mỗi dòng có mã, trạng thái, tổng tiền, số mặt hàng. Lấy qua repository
(T13) thì phải nạp 20 aggregate đầy đủ, cả địa chỉ lẫn từng dòng hàng, rồi bỏ gần hết.

**CQS** (*Command Query Separation*, Bertrand Meyer) là ý nhỏ, ở mức method: một method hoặc **thay đổi**, hoặc **trả lời**,
đừng làm cả hai. `order.ship()` thay đổi, `order.total()` trả lời.

**CQRS** (*Command Query Responsibility Segregation*) đưa ý đó lên mức model: dùng **một model để ghi** và **một model khác
để đọc**. Ghi cần aggregate vì có luật phải giữ. Đọc không có luật nào để giữ, chỉ cần nhanh và vừa đủ.

**Trong repo.** Đường đọc danh sách đi thẳng từ bảng ra một record nhỏ, không dựng `Order`:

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
    Page<OrderSummaryOutput> findSummaries(OrderStatus status, Pageable pageable);
```

| Mức | Nghĩa là | Trong repo |
|-----|----------|------------|
| Nhẹ | Hai đường code, chung database | Có, như trên |
| Đầy đủ | Hai kho: ghi vào PostgreSQL, đọc từ Elasticsearch | Không |

**Được gì, mất gì**

- **Được:** danh sách nhanh, aggregate không phải thêm trường chỉ để hiển thị.
- **Mất:** hai đường code phải cùng sửa khi thêm trường. Ở mức đầy đủ, dữ liệu đọc còn trễ hơn dữ liệu ghi.

**Lỗi hay gặp.** Nghĩ CQRS phải có hai database hoặc event sourcing. Mức nhẹ ở trên đã là CQRS.

## M2. Read Model: hình dạng dữ liệu dành cho một màn hình

**Chuyện hỏng.** Chủ cửa hàng muốn báo cáo: mỗi mặt hàng bán được bao nhiêu, doanh thu bao nhiêu, còn tồn bao nhiêu. Doanh thu
ở vùng Ordering, tồn ở vùng Inventory. Ranh giới ở S6 giờ thành vật cản.

**Là gì.** **Read model** là dữ liệu có hình dạng dành riêng cho việc đọc. Việc dựng nó từ dữ liệu gốc gọi là **projection**.

Repo cho báo cáo đọc thẳng bảng của cả hai vùng bằng một câu SQL:

<!-- trích: hexagonal/with-ddd/adapter-out-persistence/src/main/java/com/example/shop/adapter/persistence/reporting/JpaSalesReportQuery.java -->
```java
            from ordering.orders o
            join ordering.order_lines l on l.order_number = o.order_number
            join inventory.products p on p.sku = l.sku
            join inventory.stock_items s on s.sku = l.sku
```

Vì sao được phép đi tắt? Vì **đọc không phá được luật nào**. Còn ghi thì vẫn phải qua aggregate của từng vùng, không ngoại lệ.

**Mất gì.** Câu SQL này biết bảng của cả hai vùng, nên một vùng đổi bảng là báo cáo hỏng. Ngày nào tách hai vùng thành hai ứng
dụng thì phải làm khác.

## M3. Eventual Consistency: khớp sau một lúc cũng được

**Chuyện hỏng.** Thêm điểm thưởng: mua 10.000đ được 1 điểm. Cách nhanh nhất là cộng điểm ngay trong transaction xác nhận đơn.
Một hôm bảng điểm bị lỗi. Cả ngày không ai mua được hàng.

**Là gì.** **Eventual consistency** (nhất quán trễ) là chấp nhận các phần **sẽ khớp nhau sau một lúc**, không cần khớp ngay.
Chuyển khoản liên ngân hàng báo "đang xử lý" là vậy.

**Câu hỏi để quyết định:** *chậm năm giây thì ai bị thiệt?*

| Dữ liệu | Chậm năm giây | Cách làm trong repo |
|---------|---------------|---------------------|
| Tồn kho | Bán quá hàng, phải xin lỗi khách | Chung transaction với đơn |
| Điểm thưởng | Không ai để ý | Transaction riêng, sau khi đơn đã lưu |
| Email báo | Không ai để ý | Sau khi đơn đã lưu |

**Trong repo.** Điểm thưởng nghe tin "đơn đã xác nhận" (T17), rồi tự mở transaction của mình:

<!-- trích: hexagonal/with-ddd/adapter-in-event/src/main/java/com/example/shop/adapter/event/LoyaltyPointsListener.java -->
```java
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void on(OrderConfirmedNotice notice) {
        inNewTransaction(notice.orderNumber(), () -> updatePoints.orderConfirmed(notice));
    }
```

**Thử phá.** Test `keepsTheOrderWhenPointsCannotBeSaved` cố tình đổi tên bảng điểm cho hỏng, rồi xác nhận đơn. Đơn vẫn thành
công, chỉ có điểm là không được cộng.

**Mất gì.** Đúng câu vừa rồi: điểm **mất luôn**, không ai cộng lại. Muốn chắc chắn thì cần M6.

## M4. Domain Event và Integration Event: chuyện trong nhà và thông báo ra ngoài

**Chuyện hỏng.** Phần gửi email nhận thẳng `OrderConfirmed` của Ordering. Một hôm Ordering đổi `Money` cho gọn. Email hỏng,
dù chẳng liên quan gì tới tiền nong bên trong của Ordering.

**Là gì.** **Domain event** là chuyện nội bộ của một vùng, đổi tự do. **Integration event** là bản công bố cho vùng khác, là lời
hứa nên đổi phải cẩn thận.

| | Domain event | Integration event |
|--|--------------|-------------------|
| Trong repo | `OrderConfirmed` | `OrderConfirmedNotice` |
| Dùng kiểu | `OrderNumber`, `Money` | `String`, `long` |
| Ai đọc | Chỉ Ordering | Notification, Loyalty |
| Đổi tên trường | Tự do | Phải báo trước cho người nhận |

Việc đổi từ loại này sang loại kia xảy ra ngay ở mép của Ordering:

<!-- trích: hexagonal/with-ddd/application/src/main/java/com/example/shop/ordering/application/service/OrderNotices.java -->
```java
            case OrderConfirmed confirmed ->
                    new OrderConfirmedNotice(
                            confirmed.orderNumber().value(),
                            confirmed.customerEmail().value(),
                            confirmed.total().amount());
```

Bạn đã gặp ý này ở S11: `OrderConfirmedNotice` là một phần của *published language*.

**Khi nào thừa.** Chỉ có một vùng. Dùng thẳng domain event.

## M5. Phát sự kiện sau khi đã lưu

**Chuyện hỏng.** Gửi email xong thì transaction bị huỷ. Khách nhận thư chúc mừng cho một đơn không tồn tại.

**Là gì.** Việc nào **không rút lại được** (email, tin nhắn, gọi hệ thống khác) thì chỉ làm sau khi dữ liệu đã lưu thật. Chữ
`AFTER_COMMIT` ở M3 làm đúng điều này.

**Lỗ hổng còn lại.** Ứng dụng tắt đúng lúc giữa "đã lưu" và "đã gửi" thì không ai nhớ là còn một email chưa gửi.

## M6. Transactional Outbox: không bao giờ quên gửi

**Là gì.** Bịt lỗ hổng của M5 bằng cách **ghi sự kiện vào một bảng, trong cùng transaction với đơn**. Đơn đã lưu thì sự kiện
chắc chắn đã lưu. Một tiến trình khác đọc bảng đó, gửi đi, rồi đánh dấu đã gửi.

Giống bỏ thư vào khay "thư đi" trên bàn: bạn có về sớm thì thư vẫn còn đó cho người đưa thư.

<!-- minh hoạ -->
```sql
-- minh hoạ: hai lệnh ghi cùng thành hoặc cùng bại
BEGIN;
UPDATE orders SET status = 'CONFIRMED' WHERE order_number = 'ORD-00000001';
INSERT INTO outbox (id, type, payload) VALUES (gen_random_uuid(), 'OrderConfirmed', '{"total": 400000}');
COMMIT;
```

**Mất gì.** Thêm một bảng, một tiến trình, và sự kiện **có thể gửi hai lần** (gửi xong nhưng chưa kịp đánh dấu thì tắt). Vì vậy
bên nhận phải chịu được tin lặp. Bên nhận ghi lại mã các tin đã xử lý thì bảng đó gọi là **inbox**.

**Khi nào cần.** Mất một sự kiện là mất tiền, ví dụ xuất hoá đơn. Mất một email chúc mừng thì thôi.

## M7. Idempotency: làm hai lần vẫn như một lần

**Chuyện hỏng.** An bấm "Xác nhận", mạng chậm, An bấm lần nữa. Hai request tới. An bị trừ tiền hai lần.

**Là gì.** Một thao tác **idempotent** thì làm một lần hay mười lần kết quả như nhau. Giống nút gọi thang máy.

**Trong repo.** Mỗi lần bấm xác nhận mang một mã riêng, `Idempotency-Key`. Gặp lại mã cũ thì trả lại kết quả cũ, không làm lại:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/ConfirmOrderInteractor.java -->
```java
        // Yêu cầu này đã xử lý rồi thì trả lại kết quả cũ (R12).
        Optional<PaymentAttempt> earlierAttempt =
                paymentAttempts.findByKey(input.idempotencyKey());
        if (earlierAttempt.isPresent()) {
            return earlierResult(order, earlierAttempt.get());
        }
```

Cách khác là để **chính aggregate** chịu được tin lặp. Tài khoản điểm nhớ điểm **theo từng đơn**, nên nhận cùng một tin hai lần
vẫn chỉ ghi một lần:

<!-- trích: hexagonal/with-ddd/domain/src/main/java/com/example/shop/loyalty/domain/LoyaltyAccount.java -->
```java
    /** Đơn đã ghi rồi thì bỏ qua, nên nhận lại thông báo cũ không làm khách được thêm điểm. */
    public void earn(OrderReference order, Money paid) {
        pointsByOrder.putIfAbsent(order, paid.amount() / MONEY_PER_POINT);
    }
```

So với `points = points + 20`: câu đó chạy hai lần là khách được 40 điểm.

## M8. Saga: khi không còn chung một transaction

**Chuyện hỏng.** Bán thêm dịch vụ giao hàng của hãng ngoài. Giữ hàng (database của mình), thu tiền (cổng thanh toán), đặt xe
(hãng giao). Ba hệ thống, không có transaction nào ôm hết. Đặt xe hỏng thì tiền đã thu rồi.

**Là gì.** **Saga** (Garcia-Molina và Salem, 1987) là một chuỗi bước, mỗi bước có sẵn **bước bù** để làm khi bước sau hỏng.

```mermaid
flowchart LR
    accTitle: Saga. Bước ba hỏng thì đi ngược lại, mỗi bước đã làm có một bước bù
    A["Giữ hàng"] --> B["Thu tiền"] --> C["Đặt xe: hỏng"]
    C -.-> D["Hoàn tiền"] -.-> E["Thôi giữ hàng"]
    classDef hong fill:#f3e3e3,stroke:#a05252
    class C hong
```

Có hai cách điều khiển. **Choreography**: mỗi bên tự nghe sự kiện của bên kia rồi làm phần mình. **Orchestration**: một nơi ra
lệnh từng bước, nơi đó còn gọi là *process manager*.

**Mất gì.** Bù không phải là chưa từng xảy ra: khách vẫn thấy tiền bị trừ rồi được trả lại. Và chính bước bù cũng có thể
hỏng.

**Khi nào thừa.** Mọi thứ nằm trong một database. Dùng một transaction, như repo này.

## M9. Event Sourcing: lưu chuyện đã xảy ra thay vì kết quả

**Là gì.** Bình thường ta lưu **trạng thái hiện tại**: đơn có 1 dòng, đã xác nhận. **Event sourcing** lưu **chuỗi sự kiện** dẫn
tới đó, rồi tính trạng thái từ chuỗi:

```text
OrderCreated → LineAdded(AO-THUN, 2) → LineAdded(QUAN-JEAN, 1) → LineRemoved(QUAN-JEAN) → OrderConfirmed
```

Giống sổ kế toán: không tẩy xoá, ghi sai thì viết thêm bút toán bù. Chuỗi dài quá thì thỉnh thoảng chụp lại trạng thái
(*snapshot*) để khỏi tính từ đầu.

**Được gì, mất gì**

- **Được:** biết khách từng bỏ quần jean ra khỏi giỏ.
- **Mất:** hỏi "các đơn chưa giao" phải dựng read model riêng (M2), và đổi cấu trúc sự kiện cũ rất khó.

**Đừng nhầm.** Có domain event (T17) **không** có nghĩa là event sourcing. Repo có sự kiện nhưng vẫn lưu trạng thái.

---

Từ đây là các mẫu giúp giữ code gọn khi dự án lớn lên.

## M10. Unit of Work: cùng thành hoặc cùng bại

**Là gì.** Gom nhiều thay đổi thành một khối, ghi một lần. Transaction của database là một unit of work. JPA cũng có một cái:
nó nhớ những gì đã đổi rồi ghi xuống khi kết thúc.

Lõi của ba kiến trúc không có Spring nên không dùng được `@Transactional`. Repo cho lõi một interface nhỏ để nói "mấy việc này
là một khối":

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/application/TransactionRunner.java -->
```java
public interface TransactionRunner {

    <T> T call(Supplier<T> work);
}
```

Module `bootstrap` hiện thực nó bằng Spring. Lại là đảo chiều phụ thuộc (N5), áp dụng cho transaction.

## M11. Kết quả nghiệp vụ khác với lỗi

**Chuyện hỏng.** Thẻ bị từ chối thì ném exception. Exception làm transaction bị huỷ, và trạng thái "thanh toán thất bại" vừa ghi
cũng mất theo (T16).

**Là gì.** Chuyện nghiệp vụ **đã lường trước** là một **kết quả**, trả về. Chuyện **ngoài ý muốn** là **exception**, ném ra.

| Tình huống | Cách báo | Transaction |
|------------|----------|-------------|
| Thẻ bị từ chối | Kết quả `PaymentDeclined` | Lưu, vì cần nhớ |
| Cổng thanh toán không trả lời | `PaymentUnavailableException` | Huỷ hết |
| Thêm dòng vào đơn đã giao | `OrderNotEditableException` | Huỷ hết, vì không có gì cần nhớ |
| Biểu mẫu sai năm ô | Gom cả năm lỗi, báo một lần | Chưa mở |

Dòng cuối là mẫu **Notification** của Martin Fowler: gom lỗi lại thay vì dừng ở lỗi đầu tiên.

## M12. Test kiến trúc: để máy giữ ranh giới

**Chuyện hỏng.** Ranh giới vẽ đẹp trong tài liệu. Sáu tháng sau, ai đó vội nên cho Ordering gọi thẳng `StockItem`. Không ai để ý.
Một năm sau ranh giới chỉ còn trong tài liệu.

**Là gì.** Viết luật kiến trúc thành test, còn gọi là *fitness function*. Phạm luật thì build hỏng ngay hôm đó. Repo dùng thư
viện ArchUnit:

<!-- trích: hexagonal/with-ddd/bootstrap/src/test/java/com/example/shop/ArchitectureRulesTest.java -->
```java
    static final ArchRule adapters_do_not_see_each_other =
            slices().matching("com.example.shop.adapter.(*)..").should().notDependOnEachOther();
```

Bạn đã gặp hai luật khác ở S7 và T18.

## M13. Modular Monolith: một ứng dụng, nhiều vùng

**Là gì.** Một ứng dụng triển khai chung, bên trong chia thành các vùng có ranh giới thật. Repo này làm một phần: package theo vùng, có
luật canh ([chương 38](../38-cac-kien-truc-khac.md#2-modular-monolith)).

| | Monolith rối | Modular monolith | Microservices |
|--|--------------|------------------|---------------|
| Triển khai | Một | Một | Nhiều |
| Ranh giới | Không có | Trong code, máy canh | Qua mạng |
| Chung transaction | Được | Được, nên hạn chế | Không |
| Vẽ sai ranh giới thì | Đã rối sẵn | Sửa trong một lần refactor | Sửa rất đắt |

Dòng cuối là lý do nên bắt đầu ở cột giữa: lúc đầu ta thường vẽ sai. Tách thành service khi một vùng cần triển khai hoặc mở rộng
riêng, **và** ranh giới đã đứng yên một thời gian.

## M14. Chia package: theo lớp, theo nghiệp vụ, theo lát cắt

| Cách chia | Thư mục trông thế nào | Hợp khi |
|-----------|-----------------------|---------|
| Theo lớp (*by layer*) | `controller/`, `service/`, `repository/` | Ứng dụng nhỏ, ít nghiệp vụ |
| Theo nghiệp vụ (*by feature*) | `ordering/`, `inventory/` | Nhiều nghiệp vụ (S14) |
| Theo lát cắt (*vertical slice*, Jimmy Bogard) | `confirmorder/` chứa mọi thứ của riêng việc đó, từ web tới SQL | Các tính năng ít dùng chung với nhau |

Bản N-Layer của repo theo cách thứ nhất, các bản `with-ddd` theo cách thứ hai. Cách thứ ba không có code trong repo.

## M15. Strangler Fig: đi từ hệ thống cũ mà không đập đi làm lại

**Là gì.** Tên do Martin Fowler đặt theo loài đa bóp nghẹt: mọc quanh cây cũ, lớn dần, đến khi cây cũ không còn. Xây phần mới
**quanh** hệ thống cũ, chuyển từng chức năng, đến khi không ai gọi phần cũ nữa.

Từ một dự án N-Layer, có thể đi theo thứ tự này. Sau mỗi bước ứng dụng vẫn chạy và test vẫn xanh:

1. Viết test gọi qua API cho những luồng quan trọng, để biết mình có làm hỏng gì không.
2. Đưa luật từ service vào entity (T1, T6).
3. Bọc `long`, `String` thành value object ở chỗ hay nhầm nhất (T2, T3).
4. Tách interface cho những chỗ gọi ra ngoài (N5).
5. Chia package theo nghiệp vụ (S14).
6. Chỉ tách thành module khi ranh giới đã đứng yên (N4).

Dừng ở bước nào cũng được. Bước 2 thường đem lại nhiều nhất so với công bỏ ra. Đây là nhận định của người viết, không phải số
liệu đo được. [Chương 40](../40-bat-dau-va-cai-tao.md) làm thật một đường khác, đi từ đúng chỗ đang đau.
