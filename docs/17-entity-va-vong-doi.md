# Chương 17: Entity, định danh và vòng đời

## Mục tiêu

Đọc xong chương này, bạn:
- nhìn một class là nói được nó là Entity hay Value Object, và vì sao;
- viết được `equals`, `hashCode` đúng cho một Entity, và chọn được ai cấp định danh, cấp lúc nào;
- đưa được một sơ đồ trạng thái vào code, mỗi mũi tên là một method;
- tách được hai đường sinh ra một object: tạo mới và dựng lại;
- không còn lẫn ba chữ "Entity".

Chương 16 nói về những thứ chỉ cần biết *giá trị*. Chương này nói về những thứ phải biết *là cái nào*, và đổi theo thời gian.

| Câu hỏi | Mục |
|---------|-----|
| Entity là gì? | 1 |
| Định danh do ai cấp, lúc nào? | 2 |
| Vòng đời nằm ở đâu trong code? | 3 |
| Vì sao có hai cửa sinh ra một đơn? | 4 |
| Ba chữ "Entity" khác nhau ra sao trong code? | 5 |

## 1. Entity
<!-- khái niệm: Entity -->

### Chuyện hỏng

An đặt 2 áo gửi về nhà. Một phút sau An đặt thêm 2 áo y hệt, cùng địa chỉ, để tặng bạn. Hai đơn **giống nhau đến từng trường**,
trừ mã.

Nếu code coi hai object cùng nội dung là một, thì đưa hai đơn vào một `Set` còn lại một đơn, và kho chỉ soạn một kiện. An bấm
huỷ "đơn kia", hệ thống không phân biệt được đơn nào.

Contract test của repo có một ca gần chuyện này: `O2: Hai đơn giống hệt nhau vẫn có hai mã khác nhau`. Ca đó chỉ kiểm mã,
chưa kiểm code so hai đơn ra sao.

### Vì sao nó ra đời

Có những thứ mà bản thân nó quan trọng hơn mô tả về nó. Đơn hàng đi qua nhiều ngày: thêm dòng, xác nhận, xuất giao. Mọi thuộc
tính có thể đổi mà nó vẫn là *đơn đó*. Eric Evans tách loại này khỏi Value Object và gọi là **Entity**.

### Nó là gì

**Entity là object được nhận ra bằng định danh, và định danh đó giữ nguyên qua mọi thay đổi.**

**Định danh** (các chương trước gọi là *danh tính*) là thứ cho biết đây là *cái nào*, như mã đơn.

Một người đổi tên, chuyển nhà, cắt tóc vẫn là người đó. Hai người sinh đôi giống hệt vẫn là hai người. Sổ sách theo dõi họ
bằng số căn cước, không bằng ngoại hình.

```mermaid
flowchart LR
    accTitle: Cùng một đơn ORD-1 qua thời gian, nội dung đổi, định danh giữ nguyên
    A["<b>ORD-1</b><br/>nháp, 0 áo"] --> B["<b>ORD-1</b><br/>nháp, 2 áo"] --> C["<b>ORD-1</b><br/>đã xác nhận"]
    X["<b>ORD-2</b><br/>nháp, 2 áo"]
    classDef a fill:#d9e7fb,stroke:#3b62a8
    classDef b fill:#eeeeee,stroke:#888888
    class A,B,C a
    class X b
```

`ORD-1` ở ba thời điểm là một đơn. `ORD-1` lúc có 2 áo và `ORD-2` giống hệt nhau, mà là hai đơn.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| **Value Object** (chương 16) | Value Object bằng nhau khi giá trị bằng nhau. Entity bằng nhau khi định danh bằng nhau |
| **`@Entity` của JPA** | Là "object ứng với một dòng trong bảng". Một class JPA có khoá chính chưa chắc là Entity của DDD (mục 5) |
| **Object có trường `id`** | Có `id` chưa đủ. Câu hỏi là nghiệp vụ có cần theo dõi *cái đó* qua thời gian không |

### Trước và sau

**Trước,** `n-layer`: class `Order` không viết `equals`. Java so xem có phải cùng một object trong bộ nhớ, nên hai lần đọc
`ORD-1` ở hai nơi khác nhau có thể ra hai object "không bằng nhau".

**Sau,** `clean/with-ddd`: so đúng một thứ.

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    public boolean equals(Object other) {
        return other instanceof Order order && order.number.equals(number);
    }
```

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    public int hashCode() {
        return number.hashCode();
    }
```

`number` là `OrderNumber`, một Value Object. Entity nhận diện bằng một Value Object là cặp rất hay gặp.

### Thử phá

Tác giả sửa tạm `equals` để so mọi thứ: mã, trạng thái, các dòng, email, địa chỉ. Rồi chạy toàn bộ test:

```bash
./gradlew -p clean/with-ddd test --continue
```

```text
Aggregate Order > D7: restore dựng lại đúng trạng thái đã lưu FAILED
12 tests completed, 1 failed
```

Chỉ **một** test đỏ, ở đúng một dòng `assertThat(restored).isEqualTo(order)`. Test use case và 78 contract test đều xanh, vì
luồng hiện tại không đưa đơn vào `Set` hay làm khoá `Map`, và không so hai đơn với nhau. Lỗi này nằm im tới ngày có người làm
thế. Vì vậy `equals` của Entity đáng có một test riêng, dù chỉ một dòng.

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| So bằng mọi trường | Đơn đổi trạng thái là thành "đơn khác" |
| Không viết `equals`, như `n-layer` | Đọc một đơn hai lần ra hai object "không bằng nhau" |
| Lấy khoá tự tăng lúc lưu làm định danh | Đơn chưa lưu thì chưa biết là đơn nào, và con số đó không phải mã đọc cho khách |

Repo chọn so theo `OrderNumber`, cấp trước khi đơn được tạo.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| So sánh đúng nghĩa nghiệp vụ | Đơn đọc hai lần vẫn là một đơn |
| Theo dõi được cả vòng đời | Trạng thái đổi, định danh giữ nguyên |
| Nơi tự nhiên để đặt luật | Luật "chỉ đơn nháp sửa được" là luật của *đơn này* |

| Mất | Ví dụ |
|-----|-------|
| Phải quyết định ai cấp mã, lúc nào | Mục 2 |
| Phải tự viết `equals`, `hashCode` | Cái có sẵn của `record` so mọi trường; dùng `record` thì phải viết đè |
| Object thay đổi được | Phải canh ai sửa, sửa lúc nào; hai người sửa cùng lúc là chuyện của chương 21 |

### Khi nào dùng, khi nào thừa

**Dùng khi** nghiệp vụ hỏi "cái *nào*": đơn nào, khách nào, lần thanh toán nào.

**Thừa khi** chỉ cần biết "bao nhiêu, là gì": đó là Value Object.

### Hai trường hợp repo không làm đúng khuôn

**`Product`.** Theo định nghĩa, sản phẩm là Entity: nó có mã, đổi giá vẫn là nó. Nhưng `clean/with-ddd` viết nó bằng `record`:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/Product.java -->
```java
public record Product(Sku sku, String name, Money price, boolean discontinued, Long version) {
```

Đây là chỗ cố ý lệch. Sản phẩm chỉ có một luật ("ngừng bán thì không dùng nữa"), nên repo đối xử với nó như dữ liệu CRUD.
Cái mất: cùng một sản phẩm trước và sau khi đổi giá thì không `equals`. Hiện vô hại vì tác giả không tìm thấy chỗ nào cất
`Product` vào `Set` hay so hai `Product`. `StockItem` bên cạnh, cũng theo mã hàng, thì viết `equals` theo `Sku`.

**`OrderLine`.** Nghiệp vụ nhận ra một dòng bằng mã hàng, và chỉ *trong một đơn*: dòng áo của đơn này không liên quan gì tới
dòng áo của đơn khác. Sách vở gọi đó là Entity có định danh cục bộ. Repo viết nó bằng `record` không đổi được: muốn đổi số
lượng thì `Order` bỏ dòng cũ, đặt dòng mới cùng mã. Mọi chỗ tìm dòng đều so `sku()`, không so cả dòng, nên `equals` theo mọi
trường của `record` không gây hại. Vì sao dòng chỉ được đổi qua `Order` là chuyện của chương 19.

## 2. Định danh: ai cấp, lúc nào?

Repo dùng cả bốn cách, mỗi cách cho một thứ:

| Ai cấp | Lúc nào | Ví dụ | Đổi lại |
|--------|---------|-------|---------|
| Người dùng | Khi nhập | Mã hàng `AO-THUN` | Có nghĩa, đọc được; phải chặn trùng, và khó đổi sau này |
| Hệ thống | **Trước** khi lưu | Mã đơn `ORD-00000001`, lấy từ sequence | Có định danh từ lúc sinh; thêm một lần hỏi database |
| Database | **Khi** lưu | `id` của dòng trong `OrderLineJpaEntity` | Không phải làm gì; trước khi lưu thì chưa có |
| Bên gọi | Gửi kèm yêu cầu | `Idempotency-Key` của một lần thanh toán | Gửi lại được mà không làm hai lần |

Mã đơn được xin trước khi tạo đơn:

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/SequenceOrderNumberGenerator.java -->
```java
    public OrderNumber next() {
        return new OrderNumber("ORD-%08d".formatted(orders.nextOrderSequence()));
    }
```

### Vì sao cấp mã "khi lưu" hay gây lỗi

Nếu `equals` và `hashCode` dựa trên `id` do database cấp, thì định danh **đổi** giữa chừng: từ `null` thành một số. Đoạn dưới
là file tạm `HashTrap.java`:

<!-- minh hoạ -->
```java
import java.util.*;

public class HashTrap {
    static class Line {
        Long id; // database cấp lúc lưu
        @Override public boolean equals(Object o) { return o instanceof Line l && Objects.equals(id, l.id); }
        @Override public int hashCode() { return Objects.hash(id); }
    }

    public static void main(String[] args) {
        Set<Line> lines = new HashSet<>();
        Line line = new Line();
        lines.add(line);
        line.id = 7L; // như sau khi lưu
        System.out.println("contains=" + lines.contains(line) + " size=" + lines.size());
        System.out.println("hai dòng chưa lưu bằng nhau: " + new Line().equals(new Line()));
    }
}
```

```bash
java HashTrap.java
```

```text
contains=false size=1
hai dòng chưa lưu bằng nhau: true
```

`Set` có một phần tử mà hỏi "có nó không" lại trả lời không: `HashSet` cất nó ở chỗ tính theo `hashCode` cũ. Và hai dòng mới
tinh bị coi là một.

Cách tránh chắc nhất là định danh **có từ lúc sinh ra và không đổi**. Mã đơn của repo làm đúng như vậy. Khi không muốn hỏi
database, code tự sinh được một mã ngẫu nhiên đủ dài bằng `UUID.randomUUID()`; đổi lại mã dài, khó đọc cho người.

## 3. Vòng đời là một phần của model

Chương 2 vẽ vòng đời của đơn:

```mermaid
stateDiagram-v2
    accTitle: Vòng đời của một đơn hàng
    direction LR
    [*] --> DRAFT
    DRAFT --> CONFIRMED
    DRAFT --> PAYMENT_FAILED
    PAYMENT_FAILED --> CONFIRMED
    CONFIRMED --> SHIPPED
    SHIPPED --> DELIVERED
    DRAFT --> CANCELLED
    PAYMENT_FAILED --> CANCELLED
    CONFIRMED --> CANCELLED
```

Trong model thiếu máu, sơ đồ này nằm rải trong các câu `if` của service. Trong `Order` của `clean/with-ddd`, **mỗi mũi tên đi
qua một method**, và không còn đường nào khác đổi `status` của một đơn đang có. (`markPaymentFailed` còn gọi được khi đơn đã
ở `PAYMENT_FAILED`, tức lần thử thẻ thứ hai lại hỏng; sơ đồ không vẽ mũi tên quay về chính nó.)

| Method | Cho đi từ | Đến |
|--------|-----------|-----|
| `createDraft` | (chưa có) | `DRAFT` |
| `confirm` | `DRAFT`, `PAYMENT_FAILED` | `CONFIRMED` |
| `markPaymentFailed` | `DRAFT`, `PAYMENT_FAILED` | `PAYMENT_FAILED` |
| `ship` | `CONFIRMED` | `SHIPPED` |
| `deliver` | `SHIPPED` | `DELIVERED` |
| `cancel` | `DRAFT`, `PAYMENT_FAILED`, `CONFIRMED` | `CANCELLED` |

### Thất bại cũng là một trạng thái

Thẻ của An bị từ chối. Cách lười là để đơn nguyên `DRAFT` và ném lỗi. Nhưng cửa hàng muốn khác: đơn nhớ rằng đã thử thanh
toán, không cho sửa dòng nữa, mà vẫn cho thử thẻ khác. Đó là luật riêng, nên nó cần một trạng thái có tên. Đặt trạng thái
thì ngắn:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    public void markPaymentFailed() {
        ensureCanBeConfirmed();
        status = OrderStatus.PAYMENT_FAILED;
    }
```

Hai nửa của luật nằm ở hai nơi khác. "Không sửa dòng" nằm ở `ensureEditable`, chỉ nhận `DRAFT`. "Được thử lại" nằm ở
`ensureCanBeConfirmed`:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
        if (status != OrderStatus.DRAFT && status != OrderStatus.PAYMENT_FAILED) {
            throw invalidState("xác nhận");
        }
```

Tác giả thử bỏ từng nửa, và thử thêm một mũi tên khác:

| Sửa tạm | Test đỏ |
|---------|---------|
| Không cho xác nhận lại từ `PAYMENT_FAILED` | `D14` của model và `C6` của contract test |
| Cho sửa dòng khi `PAYMENT_FAILED` | `D14` của model và `C7` của contract test |
| `ship()` bỏ kiểm trạng thái | `D1, R3` của model, `L3` và `E2` của contract test |

Mỗi mũi tên, và mỗi mũi tên *không có*, đáng một test.

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| `setStatus` công khai, service tự kiểm | Mỗi use case viết lại bảng chuyển trạng thái. Quên một chỗ là đơn đi ngược |
| Mỗi trạng thái một class (`DraftOrder`, `ConfirmedOrder`) | Compiler chặn được nhiều hơn, nhưng thêm nhiều class, và lúc đọc phải chọn đúng class |
| Dùng thư viện máy trạng thái | Thêm một thư viện vào lõi cho một sơ đồ nhỏ |

Repo chọn một `enum` và mỗi mũi tên một method.

## 4. Factory: hai cửa sinh ra một đơn
<!-- khái niệm: Factory -->

### Chuyện hỏng

`Order` của `clean/without-ddd` có một constructor công khai nhận đủ mọi trường, để dựng lại đơn từ database:

<!-- trích: clean/without-ddd/entities/src/main/java/com/example/shop/entities/Order.java -->
```java
    public Order(
            String orderNumber,
            String customerEmail,
            ShippingAddress shippingAddress,
            Instant createdAt,
            List<OrderLine> lines,
            OrderStatus status,
            long total,
            String paymentReference,
            Long version) {
```

Người viết mới cần tạo đơn, thấy constructor đó, và truyền vào `OrderStatus.CONFIRMED` cho tiện. Đơn vừa sinh ra đã "thu tiền
rồi", và không gì ngăn lại.

### Vì sao nó ra đời

"Tạo một đơn mới" và "nạp lại một đơn cũ" là hai việc khác nhau, dù kết quả cùng là một object `Order`. Đơn mới phải theo luật
lúc khai sinh. Đơn cũ thì đã sống một đời, trạng thái nào cũng có thể. Một constructor chung không nói được người gọi đang làm
việc nào.

### Nó là gì

**Factory là nơi tạo ra một object trọn vẹn trong một lần gọi, với cái tên nói rõ đang tạo kiểu gì.** Không cần class riêng:
một method `static` là đủ. Với đơn mới, "trọn vẹn" nghĩa là đúng luật khai sinh. Với đơn nạp lại, nghĩa là đúng như đã lưu.

Giống bệnh viện: "đăng ký khai sinh" và "chuyển hồ sơ từ viện khác về" là hai quầy, hai bộ giấy tờ.

```mermaid
flowchart LR
    accTitle: Hai cửa sinh ra đơn: createDraft cho đơn mới, restore cho đơn đã lưu
    N["Khách tạo đơn"] --> C["<b>createDraft</b><br/>luôn DRAFT, không dòng"]
    D["Database"] --> R["<b>restore</b><br/>đúng như đã lưu"]
    C --> O["<b>Order</b>"]
    R --> O
    classDef f fill:#d9efdc,stroke:#2f7d4f
    class C,R f
```

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Factory Method, Abstract Factory trong sách mẫu thiết kế | Các mẫu đó để chọn *class con nào* được tạo. Ở đây chỉ có một class, chọn *kiểu khai sinh* |
| Builder | Builder để điền dần nhiều tham số. Factory để tạo một lần cho đúng |

### Trước và sau

**Trước,** `n-layer`: một constructor cho đơn mới, còn Hibernate dựng lại đơn cũ bằng constructor rỗng và ghi thẳng vào trường.
Sau đó ai cũng `setStatus` được.

**Sau,** `clean/with-ddd`: constructor `private`, hai cửa có tên.

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    public static Order createDraft(
            OrderNumber number,
            EmailAddress customerEmail,
            Address shippingAddress,
            Instant createdAt) {
        return new Order(
                number,
                customerEmail,
                shippingAddress,
                createdAt,
                List.of(),
                OrderStatus.DRAFT,
                null,
                null);
    }
```

`createDraft` không nhận trạng thái, không nhận dòng. Không có cách nào xin một đơn mới đã xác nhận.

`restore` nhận đủ tám trường và **không kiểm luật nghiệp vụ**. Có chủ ý: dữ liệu đó đã qua luật lúc được ghi. Kiểm lại theo
luật *hôm nay* thì ngày cửa hàng siết luật (chẳng hạn mỗi dòng tối đa 100 thay vì 10.000), mọi đơn cũ vượt mức sẽ không mở ra
được nữa. Các Value Object bên trong thì vẫn kiểm, với cái giá đã nói ở chương 16.

"Không kiểm khi nạp" không phải luật chung. `StockItem.restore` đi qua cùng cửa `change()` như mọi thao tác khác, nên dữ liệu
kho sai R9 bị chặn ngay lúc đọc. Chương 18 đặt hai lựa chọn này cạnh nhau.

### Thử phá

Không cần sửa gì: test `D7` đã cho thấy `restore` tin người gọi đến mức nào.

<!-- trích: clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java -->
```java
        Order restored =
                Order.restore(
                        order.number(),
                        order.customerEmail(),
                        order.shippingAddress(),
                        order.createdAt(),
                        List.of(),
                        OrderStatus.SHIPPED,
                        "PAY-1",
                        3L);
```

Một đơn **đã xuất giao mà không có dòng nào**, trái hẳn R1, và code chạy bình thường. Java không có cách nói "chỉ repository
được gọi". Thứ giữ nó là tên method, một dòng comment, và người review.

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| Một constructor công khai nhận mọi trường | Ai cũng xin được một đơn mới đã xác nhận |
| `restore` kiểm lại mọi luật của hôm nay | Siết luật xong thì đơn cũ vượt mức không mở ra được |
| Một class `OrderFactory` riêng | Chỉ có hai cách sinh ra đơn, hai method `static` là đủ |

Repo chọn constructor kín và hai cửa có tên.

### Được gì, mất gì

- **Được:** đơn mới không thể sinh ra sai; đọc tên là biết đang tạo hay đang nạp.
- **Mất:** `restore` là cửa sau hợp pháp; thêm một trường vào đơn phải sửa cả hai cửa.

### Khi nào dùng, khi nào thừa

**Dùng khi** có nhiều kiểu khai sinh, hoặc khai sinh có luật.

**Thừa khi** chỉ có một cách tạo và không có luật: constructor là đủ, như `record Sku`.

## 5. Ba chữ "Entity", đặt cạnh nhau

Chương 8 đã kể tên ba nghĩa. Giờ nhìn ba class thật, cùng tên gọi "đơn hàng":

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/OrderJpaEntity.java -->
```java
    @Id String orderNumber;

    @Enumerated(EnumType.STRING)
    OrderStatus status;
```

<!-- trích: clean/without-ddd/entities/src/main/java/com/example/shop/entities/Order.java -->
```java
    public Order(
            String orderNumber,
            String customerEmail,
            ShippingAddress shippingAddress,
            Instant createdAt) {
```

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    private Order(
            OrderNumber number,
            EmailAddress customerEmail,
            Address shippingAddress,
            Instant createdAt,
```

| Class | Là Entity của | Vì sao |
|-------|---------------|--------|
| `OrderJpaEntity` (`clean/with-ddd`) | JPA | Ứng với một dòng trong bảng. Không có luật, không cần `equals` theo nghiệp vụ |
| `Order` (`clean/without-ddd`) | Clean | Nằm ở vòng trong cùng, nhưng chỉ có dữ liệu, có hai constructor công khai và `setStatus` |
| `Order` (`clean/with-ddd`) | Clean và DDD | Có định danh, có `equals` theo mã, tự giữ vòng đời |

Cùng chữ "Entity", ba câu hỏi khác nhau: *có bảng không*, *nằm ở đâu*, *có phải theo dõi từng cái không*.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Entity viết bằng `record`, giữ `equals` có sẵn, làm khoá `Map` | Bản đã đổi giá không tìm ra bản cũ | Viết đè `equals`, `hashCode` theo định danh |
| `equals` theo `id` do database cấp | Object mới bằng nhau hết; `HashSet` lạc phần tử sau khi lưu | Định danh có từ lúc sinh |
| Để `status` đổi qua setter | Đi tắt mọi mũi tên | Mỗi chuyển trạng thái một method |
| Thất bại chỉ là exception | Không nhớ được gì, không có chỗ đặt luật cho nó | Trạng thái có tên nếu nghiệp vụ quan tâm |
| Một constructor cho cả tạo và nạp | Tạo được đơn "đã xác nhận" từ hư không | Hai factory |
| Gọi `restore` để tạo đơn mới | Bỏ qua mọi luật khai sinh | Chỉ repository gọi nó |

## Bài tập

1. **Phân loại.** Ở một khách sạn: phòng, lượt đặt phòng, giá một đêm, khoảng ngày ở, khách. Mỗi thứ là Entity hay Value
   Object? Nói rõ bạn giả định gì về nghiệp vụ.
2. **Sửa `HashTrap`.** Đổi class `Line` để chương trình in `contains=true`, và hai `Line` mới không bằng nhau.
3. **Thêm trạng thái.** Cửa hàng muốn có "đang đóng gói" giữa `CONFIRMED` và `SHIPPED`; lúc này vẫn huỷ và hoàn tiền được.
   Trong `clean/with-ddd`, chỗ nào phải sửa? Chỗ nào compiler **không** nhắc bạn? Chỉ cần liệt kê.
4. **Một test còn thiếu.** Viết test cho `Order` sao cho nó đỏ khi ai đó đổi `equals` sang so cả các dòng.

## Tự kiểm tra

1. Entity khác Value Object ở câu hỏi nào?
2. Vì sao cấp mã đơn trước khi lưu?
3. `PAYMENT_FAILED` cho gì mà một exception không cho?
4. Vì sao `restore` không kiểm luật nghiệp vụ?
5. `OrderJpaEntity` là Entity theo nghĩa nào, và không theo nghĩa nào?

Đáp án: [phụ lục đáp án, chương 17](phu-luc-dap-an.md#chương-17).

## Đọc thêm

- Cùng chỗ này ở ba bản `with-ddd`: `Order` ([Clean](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java), [Hexagonal](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Order.java), [Onion](../onion/with-ddd/domain-model/src/main/java/com/example/shop/ordering/domain/Order.java)).
- Eric Evans, [DDD Reference](https://www.domainlanguage.com/ddd/reference/), 2015, mục Entities và Factories.
