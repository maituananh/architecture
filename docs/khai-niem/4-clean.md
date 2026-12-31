# Clean Architecture: mỗi việc của người dùng một class

Ta đã có đủ nguyên liệu: đảo chiều phụ thuộc (N5), nơi lắp ráp (N7), và cách viết model biết giữ luật (T1 đến T20). Giờ
đến lượt kiến trúc trả lời câu hỏi còn lại: **mỗi thứ đặt ở module nào, và ai được gọi ai?**

**Clean Architecture** do Robert C. Martin mô tả (bài viết năm 2012, sách năm 2017). Mục tiêu, diễn lại: nghiệp vụ không phụ
thuộc framework, giao diện, database hay bất cứ thứ gì bên ngoài, và test được một mình.

Cả phần này đi theo **một request**: An bấm nút "Xác nhận đơn". Ta theo request đó từ ngoài vào trong rồi trở ra, gặp ai
thì học tên người đó.

```mermaid
flowchart TD
    accTitle: Đường đi của request "xác nhận đơn". Ô bo tròn là interface
    C["<b>Controller</b> (C7)"] --> IB(["<b>Input boundary</b> (C5)"])
    IB --> I["<b>Interactor</b> (C4)"]
    I --> E["<b>Entities</b> (C3)"]
    I --> G(["<b>Gateway</b> (C9)"])
    I --> OB(["<b>Output boundary</b> (C5)"])
    OB --> P["<b>Presenter</b> (C8)"]
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    class IB,I,E,G,OB loi
```

Các ô xanh lá là phần lõi. Controller và Presenter ở phần ngoài.

> **Lưu ý.** Trong sách của Martin, vòng trong cùng (entities) **có chứa luật nghiệp vụ**. Bản
> [clean/without-ddd](../../clean/without-ddd) lệch điều này **có chủ ý**: `Order` ở đó chỉ có dữ liệu, để tách riêng xem DDD
> đem lại gì. Bản gần với ý của Martin hơn là [clean/with-ddd](../../clean/with-ddd).

---

## C1. Bốn vòng: bản đồ trước khi đi

```mermaid
flowchart TB
    accTitle: Bốn vòng của Clean. Vòng ngoài được biết vòng trong, không có chiều ngược lại
    subgraph D["Frameworks và Drivers: Spring, PostgreSQL"]
        subgraph A["Interface Adapters: controller, presenter, gateway JPA"]
            subgraph U["Use Cases: ConfirmOrderInteractor"]
                E["<b>Entities</b>: Order, StockItem, Money"]
            end
        end
    end
    classDef tam fill:#d9efdc,stroke:#2f7d4f
    class E tam
```

| Vòng | Chứa gì | Module trong repo |
|------|---------|-------------------|
| Entities | Luật đúng cả khi không có phần mềm | `entities` |
| Use Cases | Trình tự làm việc của riêng ứng dụng này | `use-cases` |
| Interface Adapters | Đổi dữ liệu giữa trong và ngoài | `interface-adapters` |
| Frameworks và Drivers | Công cụ | `bootstrap` và các thư viện |

Con số bốn không quan trọng, Martin nói có thể nhiều hay ít hơn. Điều không đổi là **chiều**: vòng ngoài biết vòng trong,
đúng Dependency Rule ở N4. Trong repo, mỗi vòng là một module Gradle, nên gọi ngược chiều là không biên dịch được.

## C2. Hai loại luật: của nghề và của ứng dụng

Vì sao phần lõi lại chia thành hai vòng? Vì có hai loại luật, thay đổi vì hai lý do khác nhau.

- **Enterprise business rules** (luật của nghề): đúng kể cả khi cửa hàng ghi sổ tay.
- **Application business rules** (luật của ứng dụng): trình tự mà phần mềm này làm việc.

| Luật của nghề, ở Entities | Luật của ứng dụng, ở Use Cases |
|---------------------------|--------------------------------|
| Đơn đã xác nhận thì không đổi dòng | Giữ hàng xong mới thu tiền |
| Không giữ quá số hàng có | Khách bấm hai lần thì chỉ thu tiền một lần |
| Sách quá hạn thì tính phạt (thư viện) | In biên nhận sau khi trả sách |

**Phép thử.** Bỏ hết máy tính, làm bằng giấy bút, luật này còn không? Còn thì thuộc Entities.

## C3. Entity: chữ này có ba nghĩa

**Là gì.** Entity của Clean là object mang **luật của nghề**. Trong `clean/with-ddd`, đó chính là các class ở phần DDD
chiến thuật: `Order`, `StockItem`, `Money`.

Chữ này gây lẫn lộn vì ba nơi dùng ba nghĩa:

| "Entity" của | Nghĩa | `Order` | `Money` | `OrderJpaEntity` |
|--------------|-------|---------|---------|------------------|
| Clean | Thứ nằm ở vòng trong cùng, mang luật của nghề | Phải | Phải | Không |
| DDD (T5) | Object nhận ra bằng mã | Phải | Không | Không |
| JPA | Class khớp với một bảng | Không | Không | Phải |

Khi đọc bài viết trên mạng thấy chữ "entity", hãy hỏi ngay: nghĩa nào?

## C4. Use Case và Interactor: mỗi việc một class

**Chuyện hỏng.** `OrderService` của bản N-Layer có 9 method công khai. Muốn biết hệ thống làm được gì phải mở file đọc. Muốn
biết việc xác nhận đơn cần những gì thì nhìn constructor, nhưng constructor là của cả 9 việc gộp lại.

**Là gì.** **Use case** là một việc người dùng muốn làm. **Interactor** là class làm đúng việc đó, và chỉ việc đó.

```text
use-cases/.../ordering/application/interactor/
    CreateOrderInteractor        ConfirmOrderInteractor      CancelOrderInteractor
    AddOrderLineInteractor       ShipOrderInteractor         GetOrderInteractor
    RemoveOrderLineInteractor    DeliverOrderInteractor      ListOrdersInteractor
```

Mở thư mục là thấy hệ thống làm được gì. Còn phần chính của interactor xác nhận đơn đọc như bản kể việc:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/ConfirmOrderInteractor.java -->
```java
        // Hỏi đơn trước, rồi mới giữ hàng, rồi mới thu tiền.
        order.ensureCanBeConfirmed();
        List<StockRequest> goods = StockRequests.from(order);
        inventory.reserve(goods);

        ChargeResult chargeResult =
                payment.charge(input.idempotencyKey(), order.total(), input.paymentToken());
```

Đây chính là **application service** của DDD (T15), Clean gọi bằng tên khác.

**Được gì, mất gì**

- **Được:** mỗi việc một chỗ, constructor nói đúng thứ việc đó cần.
- **Mất:** nhiều file, và việc chỉ có một dòng cũng thành một class.

## C5. Boundary: cửa vào và cửa ra

**Chuyện hỏng.** Controller gọi thẳng `ConfirmOrderInteractor` thì nó biết class cụ thể. Còn interactor muốn báo kết quả mà
gọi thẳng controller thì mũi tên quay ra ngoài, phạm luật ở N4.

**Là gì.** **Boundary** (ranh giới) là interface đặt ở mép của use case. Có hai cửa:

- **Input boundary**: cửa vào, để bên ngoài yêu cầu làm việc.
- **Output boundary**: cửa trả kết quả, để use case báo ra ngoài.

Giống tiệm giặt có quầy nhận đồ và quầy trả đồ.

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/boundary/ConfirmOrderInputBoundary.java -->
```java
public interface ConfirmOrderInputBoundary {
    // ...
    void confirm(ConfirmOrderInput input, ConfirmOrderOutputBoundary output);
```

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/boundary/ConfirmOrderOutputBoundary.java -->
```java
public interface ConfirmOrderOutputBoundary {

    void confirmed(OrderOutput order);
    // ...
    void paymentDeclined(String orderNumber, String reason);
}
```

Điểm lạ nhất với người quen N-Layer: `confirm` trả về `void`. Kết quả đi ra qua tham số `output`. Mỗi kết cục có một
method riêng, nên người viết phần hiển thị không thể quên trường hợp thẻ bị từ chối.

## C6. Input Data, Output Data: gói hàng qua cửa

Qua cửa thì mang gì? Không mang request của HTTP (bên trong không được biết HTTP), cũng không mang `Order` (bên ngoài sẽ gọi
được `order.cancel()`). Chỉ mang object đơn giản, chính là DTO ở N9:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/boundary/ConfirmOrderInputBoundary.java -->
```java
    record ConfirmOrderInput(String orderNumber, String idempotencyKey, String paymentToken) {}
```

Gói đi vào là **input data**, gói đi ra là **output data** (`OrderOutput`). Có sách gọi chúng là *request model* và *response
model*.

## C7. Controller: dịch từ HTTP vào trong

**Là gì.** **Controller** nhận tín hiệu bên ngoài, gói lại thành input data, rồi gọi input boundary. Hết việc.

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/web/OrderController.java -->
```java
        ConfirmOrderPresenter presenter = new ConfirmOrderPresenter();
        confirmOrder.confirm(
                new ConfirmOrderInput(orderNumber, idempotencyKey, request.paymentToken()),
                presenter);
        return presenter.response();
```

Controller tạo một presenter, đưa cho use case, rồi hỏi presenter kết quả. Presenter là ai?

## C8. Presenter và View Model: dịch từ trong ra ngoài

**Là gì.** **Presenter** đứng ở cửa ra, nhận kết quả của use case và đổi thành thứ để hiển thị. Thứ đã sẵn sàng để hiển thị
gọi là **view model**. **View** là nơi hiện nó lên; với REST API thì view chỉ là bước đổi ra JSON.

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/web/ConfirmOrderPresenter.java -->
```java
class ConfirmOrderPresenter implements ConfirmOrderOutputBoundary {

    private OrderResponse response;
    private PaymentDeclinedException declined;

    @Override
    public void confirmed(OrderOutput order) {
        response = OrderResponse.from(order);
    }

    @Override
    public void paymentDeclined(String orderNumber, String reason) {
        declined = new PaymentDeclinedException(orderNumber, reason);
    }
```

Use case nói "bị từ chối". Chỉ ở đây chuyện đó mới biến thành một lỗi của web (mã 402). Một presenter khác cho ứng dụng điện
thoại có thể biến nó thành dòng chữ đỏ, với cùng use case đó.

**Cái bẫy.** Presenter giữ kết quả trong field, nên **mỗi request phải có một presenter mới**. Biến nó thành bean dùng chung
thì hai khách có thể nhận nhầm đơn của nhau. Test `PresenterPerRequestTest` canh đúng lỗi này.

**Khi nào thừa.** REST API chỉ trả JSON thì presenter thường là hình thức; trả kết quả về là đủ. Repo chỉ làm presenter cho
hai việc (xác nhận đơn và xem đơn) để bạn thấy nó ra sao, các việc khác trả kết quả thẳng.

## C9. Gateway: cửa ra dữ liệu và hệ thống ngoài

Giữa đường, interactor cần đọc đơn và thu tiền.

**Là gì.** **Gateway** là interface mà use case dùng để chạm tới database và hệ thống ngoài. Bạn đã gặp cả hai:
`PaymentGateway` ở N5, `OrderGateway` ở T13. Interface nằm ở vòng Use Cases, bản hiện thực nằm ở vòng Interface Adapters:

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/JpaOrderGateway.java -->
```java
@Repository
class JpaOrderGateway implements OrderGateway {
```

**Gateway và Repository.** Với đơn hàng, chúng là cùng một interface nhìn từ hai phía. Clean chỉ đòi "interface ở trong, hiện
thực ở ngoài". DDD đòi thêm "mỗi aggregate root một cái, lấy và lưu cả khối". `PaymentGateway` là gateway nhưng không phải
repository, vì nó không chứa aggregate nào.

## C10. Đi qua ranh giới: chạy ra ngoài mà mũi tên vẫn vào trong

Giờ xem lại toàn bộ đường đi, và để ý một chỗ dễ rối:

```mermaid
sequenceDiagram
    accTitle: Lúc chạy, lời gọi đi vào rồi đi ra. Trong code, mọi import đều hướng vào trong
    participant C as Controller
    participant I as Interactor
    participant O as Order
    participant G as Gateway
    participant P as Presenter
    C->>I: confirm(...)
    I->>G: đọc đơn, giữ hàng, thu tiền
    I->>O: confirm(...)
    I->>G: lưu đơn
    I->>P: confirmed(order)
    C->>P: response()
```

Lúc **chạy**, interactor gọi ra presenter ở vòng ngoài. Nhưng trong **code**, interactor chỉ `import`
`ConfirmOrderOutputBoundary`, nằm cùng vòng với nó. Đó là đảo chiều phụ thuộc, y như cổng thanh toán.

Repo thêm một chi tiết: presenter chỉ được gọi **sau khi transaction đã lưu xong**. Gọi sớm hơn thì có thể báo "thành công"
cho một đơn rồi bị huỷ bỏ khi lưu. Đây là lựa chọn của dự án, không phải luật của Clean.

## C11. Humble Object: chỗ khó test thì làm thật mỏng

Để ý rằng controller và presenter ở trên gần như không có `if`. Đó là cố ý.

**Là gì.** **Humble Object** (object khiêm tốn): chỗ khó test như giao diện, database, mạng thì chỉ để phần chuyển tiếp. Phần
đáng test thì đẩy sang chỗ dễ test. Tên mẫu này của Gerard Meszaros, Martin dùng lại.

| Chỗ khó test | Để lại | Đẩy đi |
|--------------|--------|--------|
| Web | Controller chuyển tiếp | Cách hiển thị sang presenter |
| Database | Gateway đọc và ghi | Luật sang entity |

## C12. Screaming Architecture: thư mục tự nói lên nghiệp vụ

Martin so với bản vẽ nhà: nhìn bản vẽ thư viện phải thấy ngay đó là thư viện, không phải thấy "gạch và xi măng".

| Thư mục nói về framework | Thư mục nói về nghiệp vụ |
|--------------------------|--------------------------|
| `controllers/`, `services/`, `repositories/` | `ordering/`, `inventory/` |
| `OrderService` | `ConfirmOrderInteractor`, `CancelOrderInteractor` |

Bạn đã gặp ý này ở S14, khi chia package theo bounded context. Clean và DDD gặp nhau ở đây.

## C13. Policy và Detail: cái gì là chi tiết

Martin chia mọi thứ thành **policy** (quyết định của nghiệp vụ) và **detail** (cách thực hiện cụ thể). "Đơn đã xác nhận không
đổi dòng" là policy. PostgreSQL, REST, JSON, Spring là detail.

Từ đó có câu gây tranh cãi: *database là một chi tiết*. Ý ông không phải database không quan trọng, mà là **quyết định nghiệp
vụ không nên phụ thuộc vào việc chọn database nào**.

Chữ "policy" ở đây rộng hơn mẫu Policy của DDD (T12).

## C14. Main: phần được phép biết tất cả

**Main** là phần "bẩn" nhất: biết mọi class cụ thể và lắp chúng lại. Trong repo là module `bootstrap`, với `ShopApplication`
và `UseCaseConfiguration` ở N7. Các phần công nghệ cắm vào lõi như **plugin**: bỏ `FakePaymentGateway`, cắm cái khác vào, lõi
không hay biết.

## C15. Nguyên tắc component: gom class thành module thế nào

Martin còn có sáu nguyên tắc để quyết định class nào chung module. Dự án nhỏ ít khi cần, nên chỉ cần nhận ra tên:

| Tên | Nói đơn giản | Trong repo |
|-----|--------------|------------|
| **REP** Reuse/Release | Thứ phát hành cùng nhau thì ở cùng nhau | Không có ví dụ |
| **CCP** Common Closure | Thứ đổi vì cùng lý do thì ở cùng nhau | `Order` và `OrderLine` |
| **CRP** Common Reuse | Đừng bắt người ta nhận thứ họ không dùng | `entities` không kéo theo Spring |
| **ADP** Acyclic Dependencies | Không phụ thuộc vòng tròn | Gradle từ chối vòng |
| **SDP** Stable Dependencies | Phụ thuộc về phía ít thay đổi hơn | Web biết use case, không ngược lại |
| **SAP** Stable Abstractions | Càng nhiều người dựa vào thì càng nên là interface | Boundary, gateway |

## C16. Clean không có DDD và có DDD: khác nhau ở đâu

Hai bản cùng bốn module, cùng tên interactor, cùng boundary, cùng 67 contract test. Mở cùng một chỗ ở hai bản, việc xoá một
dòng khỏi đơn:

**Không có DDD.** Interactor tự giữ luật:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/RemoveOrderLineInteractor.java -->
```java
        if (order.getStatus() != OrderStatus.DRAFT) {
            throw new OrderNotEditableException(order.getOrderNumber());
        }
        boolean removed = order.getLines().removeIf(line -> line.getSku().equals(command.sku()));
        if (!removed) {
            throw new OrderLineNotFoundException(command.orderNumber(), command.sku());
        }
        OrderTotals.recalculate(order);
        orders.save(order);
```

**Có DDD.** Interactor chỉ điều phối:

<!-- trích: clean/with-ddd/use-cases/src/main/java/com/example/shop/ordering/application/interactor/RemoveOrderLineInteractor.java -->
```java
                    order.removeLine(new Sku(command.sku()));
```

| Câu hỏi | Không có DDD | Có DDD |
|---------|--------------|--------|
| Đổi cổng thanh toán, đổi database | Thêm một class ở vòng ngoài | Giống hệt, vì đây là công của **kiến trúc** |
| Luật "đơn đã xác nhận không đổi dòng" nằm ở | Từng interactor | `Order`, một chỗ: công của **model biết giữ luật** |
| Test luật đó cần | Interactor và đồ giả trong bộ nhớ | Chỉ cần `new` một `Order` |
| Phần đơn hàng chạm vào tồn kho qua | `Stock`, sửa thẳng | `InventoryApi`: công của **phần riêng của DDD** |
| Số khái niệm phải học | Ít hơn | Nhiều hơn |

Bài học: **Clean một mình không làm luật bớt rải rác.** Nó chỉ dọn công nghệ ra ngoài. Ngược lại, DDD một mình cũng không cấm
ai gọi thẳng database từ `Order`.

## C17. Clean: được gì, mất gì

**Được**

- Mở thư mục là biết hệ thống làm được gì
- Đổi web, database, cổng thanh toán không đụng luật
- Test use case không cần hạ tầng

**Mất**

- Nhiều file: bản không DDD có 100 file Java, Onion làm cùng việc với 79
- Boundary và presenter dài dòng với API trả JSON
- Nhiều từ riêng, người mới phải học

**Khi nào hợp.** Ứng dụng nhiều việc khác nhau, sống lâu, hiển thị theo nhiều kiểu. **Khi nào thừa.** Vài màn hình nhập và
xem.

---

Clean chia lõi thành hai vòng và đặt tên cho từng vai. Kiến trúc tiếp theo ra đời trước nó, và nói ít hơn nhiều: chỉ có
**trong** và **ngoài**.
