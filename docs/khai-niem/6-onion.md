# Onion: bên trong xếp thành vòng

**Onion Architecture** do Jeffrey Palermo đặt tên (loạt bài năm 2008), sau Hexagonal và trước Clean. Bốn điều cốt lõi, diễn
lại:

1. Ứng dụng xây quanh một model độc lập.
2. Vòng trong viết interface, vòng ngoài làm theo.
3. Mọi phụ thuộc hướng vào tâm.
4. Toàn bộ lõi biên dịch và chạy được khi không có hạ tầng.

Bạn đã gặp cả bốn ở N4 và N5. Điều riêng của Onion là chia lõi thành **ba vòng có tên**.

```mermaid
flowchart TB
    accTitle: Các vòng của Onion và module tương ứng trong repo
    subgraph R4["Vòng ngoài: web, infrastructure, test"]
        subgraph R3["Application Services: application-service"]
            subgraph R2["Domain Services: domain-service"]
                R1["<b>Domain Model</b>: Order, StockItem, Money"]
            end
        end
    end
    classDef tam fill:#d9efdc,stroke:#2f7d4f
    class R1 tam
```

> **Lưu ý.** Onion gốc đặt hành vi nghiệp vụ ở lõi. Bản [onion/without-ddd](../../onion/without-ddd) lệch điều này **có chủ
> ý**: model chỉ có dữ liệu, để tách riêng xem DDD đem lại gì. Đừng coi nó là bản Onion chuẩn.

---

## O1. Vòng và chiều phụ thuộc

**Là gì.** Code xếp thành các vòng đồng tâm. Vòng ngoài được gọi **mọi** vòng bên trong, không chỉ vòng sát cạnh. Vòng trong
không biết vòng ngoài có tồn tại.

Đây là điểm khác với cách hiểu N-Layer chặt chẽ, nơi mỗi tầng chỉ gọi tầng ngay dưới.

| Ai gọi ai | Được không |
|-----------|------------|
| `infrastructure` dùng `Order` ở `domain-model` | Được, dù cách hai vòng |
| `application-service` dùng `domain-service` | Được |
| `domain-model` dùng `domain-service` | Không. Gradle báo phụ thuộc vòng tròn và dừng |
| `web` dùng `infrastructure` | Không. Cùng ở vòng ngoài, nhưng module này không khai báo module kia |

## O2. Domain Model: tâm của củ hành

**Là gì.** Vòng trong cùng, chứa các class nói về nghiệp vụ. Không phụ thuộc gì cả. Tương đương `entities` của Clean và
`domain` của Hexagonal ở repo này.

Ở `onion/with-ddd`, đây là chỗ của mọi thứ học ở phần DDD chiến thuật: `Order`, `Money`, `StockItem`.

**Lỗi hay gặp.** Có module tên `domain-model` rồi tưởng đã làm DDD. Mở `Order` ra xem: chỉ có getter và setter thì mới chỉ là
đặt tên thư mục.

## O3. Domain Services: vòng dễ hiểu nhầm nhất

**Là gì.** Vòng bao quanh model, chứa những gì **nói bằng từ của model** nhưng không nằm gọn trong một object. Palermo đặt
**interface của repository** ở đây:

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

**Đừng nhầm.** Hai chữ "domain service" có hai nghĩa:

| | Của Onion | Của DDD (T11) |
|--|-----------|----------------|
| Là | Một **vòng** | Một **loại object** chứa luật |
| Ví dụ | Module `domain-service` | `DiscountService` |

Class `DiscountService` nếu có trong bản Onion thì sẽ nằm **trong** vòng này. Trong repo, vòng này gần như chỉ có interface.
Đó là sự thật của một bài toán nhỏ, không phải thiếu sót.

## O4. Application Services: vòng điều phối

**Là gì.** Vòng điều phối use case, đúng vai application service ở T15.

Repo cố ý viết khác Clean và Hexagonal một chút: **gom mọi việc về đơn hàng vào một interface**, thay vì mỗi việc một class.

<!-- trích: onion/with-ddd/application-service/src/main/java/com/example/shop/ordering/application/OrderApplicationService.java -->
```java
public interface OrderApplicationService {

    OrderView createOrder(CreateOrderCommand command);
    // ...
    OrderView addLine(AddOrderLineCommand command);
    // ...
    OrderView removeLine(RemoveOrderLineCommand command);
    // ...
    ConfirmOrderResult confirm(ConfirmOrderCommand command);
    // ...
    OrderView ship(ShipOrderCommand command);
    // ...
    OrderView cancel(CancelOrderCommand command);
```

| Gom theo đối tượng (ở đây) | Mỗi việc một class (Clean, Hexagonal ở repo) |
|----------------------------|----------------------------------------------|
| Ít file, tìm nhanh | Constructor nói đúng thứ việc đó cần |
| Constructor phình dần, hiện đã có 8 tham số | Nhiều file |

Đây là phong cách của dự án, **không phải luật** của kiến trúc nào. Bạn viết ngược lại vẫn đúng.

## O5. Vòng ngoài cùng: mọi thứ hay đổi

**Là gì.** Database, web, gọi mạng, và cả test. Test cũng là một người dùng của lõi, ngang hàng với web.

`JpaOrderRepository` ở `infrastructure` làm theo interface `OrderRepository` ở vòng trong. `FakePaymentService` làm theo
`PaymentService`.

Câu đáng nhớ nhất của Onion: **database không phải trung tâm, nó là thứ bên ngoài.** Vào năm 2008, khi phần lớn ứng dụng bắt
đầu từ sơ đồ bảng, câu này khá lạ tai.

## O6. Interface đặt ở vòng nào

Hexagonal chỉ nói "port thuộc lõi". Onion có ba vòng trong lõi nên phải trả lời thêm: vòng nào? Quy tắc: **vòng nào cần thì
vòng đó viết.**

| Interface | Ở vòng | Vì |
|-----------|--------|-----|
| `OrderRepository` | `domain-service` | Nói hoàn toàn bằng từ của model: "lấy một đơn, cất một đơn" |
| `PaymentService` | `application-service` | Chỉ use case mới cần thu tiền, model không biết chuyện đó |
| `TransactionRunner` | `application-service` | Transaction là chuyện của việc điều phối |

Đặt `OrderRepository` trong `infrastructure` là sai lầm phổ biến nhất: vòng trong phải `import` vòng ngoài, củ hành lộn
ngược.

## O7. Onion không có DDD và có DDD

| Câu hỏi | Không có DDD | Có DDD |
|---------|--------------|--------|
| Vòng `domain-model` chứa | Class chỉ có dữ liệu | Aggregate, value object, luật |
| Vòng `domain-service` chứa | Interface repository | Interface repository, và chỗ sẵn cho domain service |
| Vòng `application-service` chứa | Luật lẫn điều phối | Chỉ điều phối |
| Các vòng chia tiếp theo nghiệp vụ | Không | Mỗi vòng có `ordering` và `inventory` |

Onion là kiến trúc **mất nhiều nhất** khi thiếu model biết giữ luật. Ý tưởng của nó là "mọi thứ xoay quanh model", mà model
chỉ có getter, setter thì tâm củ hành rỗng, sức nặng dồn hết ra vòng thứ ba.

## O8. Onion: được gì, mất gì

**Được**

- Chỉ rõ bên trong lõi có những lớp nào
- Ít file nhất trong ba kiến trúc: bản không DDD có 79 file (`n-layer` còn ít hơn, 39)
- Rất hợp với DDD

**Mất**

- Vòng `domain-service` gần rỗng khi nghiệp vụ mỏng
- Hay nhầm "domain service" hai nghĩa
- Không nói gì về nhiều kênh vào, nhiều cách hiển thị

**Khi nào hợp.** Nghiệp vụ dày, cả nhóm quen với DDD. **Khi nào thừa.** Nghiệp vụ mỏng thì có vòng mà không có gì để đặt vào.

## O9. Ba kiến trúc đặt cạnh nhau

Bạn đã đi hết ba kiến trúc. Đây là cùng một vai trò dưới ba cái tên:

| Vai trò | Clean | Hexagonal | Onion |
|---------|-------|-----------|-------|
| Luật của nghề | `entities` | `domain` | `domain-model` |
| Người điều phối | Interactor | Service sau port vào | Application service |
| Cửa vào | Input boundary | Port vào | Interface application service |
| Cửa ra kết quả | Output boundary, presenter | Giá trị trả về | Giá trị trả về |
| Cửa tới database | Gateway | Port ra | Repository ở `domain-service` |
| Công nghệ | Interface adapters | Adapter | Infrastructure, web |

Và điểm mỗi kiến trúc nhấn mạnh:

| | Nhấn mạnh | Nói ít về |
|--|-----------|-----------|
| **Clean** | Mỗi việc một use case, dữ liệu qua ranh giới | Nhiều hệ thống ngoài |
| **Hexagonal** | Trong và ngoài, đổi được mọi đầu nối | Bên trong lõi |
| **Onion** | Bên trong lõi có mấy vòng | Cách hiển thị, nhiều kênh vào |

**Giống nhau nhiều hơn khác nhau.** Cả ba chỉ là một ý, Dependency Rule (N4), vẽ theo ba cách. Chọn cái nào ít quan trọng
hơn việc luật nghiệp vụ có một chỗ ở rõ ràng hay không.
