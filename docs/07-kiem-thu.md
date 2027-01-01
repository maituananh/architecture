# Chương 7: Kiểm thử

## Mục tiêu

Đọc xong chương này, bạn:
- nói được vì sao một quy tắc nhỏ mà khó test là dấu hiệu code đang dính sai chỗ;
- phân biệt được stub, mock và fake, và chọn đúng loại cho từng việc;
- biết đồ giả có thể nói dối, và cách bắt nó nói thật;
- nhìn một lỗi là nói được nên bắt nó bằng loại test nào.

Chương 6 dừng ở một con số lạ: bỏ hẳn transaction khỏi việc xác nhận đơn mà 34 trên 35 test nghiệp vụ vẫn xanh. Vậy test xanh
nói lên được điều gì?

Chương này trả lời câu đó. Cách làm vẫn như trước: cố tình gây lỗi, rồi xem test nào kêu.

| Câu hỏi | Khái niệm | Mục |
|---------|-----------|-----|
| Vì sao thử một phép so sánh mà phải chờ 11 giây? | Test khó là một tín hiệu | 1 |
| Không dùng đồ thật thì đưa cái gì vào? | Test double | 2 |
| Đồ giả khác đồ thật thì sao? | Giữ cho đồ giả nói thật | 3 |
| Cần những loại test nào? | Ba loại test | 4 |
| Viết lại hết bên trong thì lấy gì chứng minh vẫn đúng? | Contract test | 5 |
| Ai canh chuyện "class nào được gọi class nào"? | Test kiến trúc | 6 |
| Gặp một lỗi thì chọn loại nào? | Bảng tổng hợp | 7 |

## 1. Vì sao test khó?

Quy tắc R4 nói một dòng được tối đa 10.000 cái. Trong code, nó chỉ là một phép so sánh. Ở chương 3, ta thử nó bằng contract
test, và phải chờ Spring cùng PostgreSQL khởi động. Giờ ta có một bản khác để đối chiếu: `clean/without-ddd`, nơi phần
nghiệp vụ đã tách ra module lõi.

```bash
./gradlew :n-layer:test --rerun --tests '*DraftOrders*'
./gradlew :clean:without-ddd:use-cases:test --rerun --tests '*DraftOrderTest*'
```

Hai lệnh chạy cùng một nhóm test, nhóm đơn nháp. Tác giả đo mỗi lệnh hai lần:

| | `n-layer`, qua HTTP | `clean/without-ddd`, module lõi |
|---|---|---|
| Số test trong nhóm | 14 | 11 |
| Chờ từ lúc gõ lệnh | 10 đến 11 giây | 1,5 đến 3 giây |
| Riêng bài test của R4 | khoảng 0,04 giây | khoảng 0,002 giây |
| Phải có sẵn | Docker | Không cần gì |

Hai con số 14 và 11 khác nhau vì contract test có thêm những việc chỉ thấy qua API, như kiểm email và địa chỉ (O3) hay lọc
danh sách (O14).

Nhìn hàng thứ ba cho công bằng: bản thân bài test qua HTTP không hề chậm. Cái chậm là khởi động Spring và PostgreSQL. Chờ
một lần thì không sao. Nhưng khi đang viết code, bạn sửa một dòng, chạy lại, rồi sửa tiếp. Mười lần như vậy là gần hai phút
ngồi chờ.

Còn một cái giá nữa, khó thấy hơn. Nhớ lại lỗi ở chương 6: bỏ transaction khỏi việc xác nhận đơn. Cùng một lỗi đó, test
nghiệp vụ báo "mong 0, nhận 2" ở đúng số hàng đang giữ. Còn phần lớn contract test chỉ nhận được câu này:

```json
{"detail":"Có lỗi xảy ra ở hệ thống.","status":500,"title":"Internal Server Error",
 "type":"about:blank","code":"INTERNAL_ERROR"}
```

Lỗi nằm đâu đó giữa controller và database, phải mở nhật ký ra tìm.

**Vậy sao không thử `n-layer` theo kiểu nhanh?** Bạn đã làm rồi, ở bài tập 3 của chương 3: dùng Mockito thay các repository,
không cần Spring, không cần database. Với riêng R4 thì cách đó đủ. Nhưng đi xa hơn một bước, tới phần tính tổng tiền, là bạn
phải dạy cho object giả bắt chước cả những việc Hibernate làm ngầm, như trả về object sau khi lưu và điền `version`. Lý do
là `OrderService` giữ thẳng repository của Spring Data, mà repository đó hứa rất nhiều thứ. Chương 4 đếm được 33 method.
Nói gọn: bài test R4 ở trên chậm vì ta chọn thử qua HTTP; còn cái khó do code gây ra là muốn thử nhanh thì phải giả cả
Spring Data.

Bản Clean dùng cùng một phép so sánh, nhưng class chứa nó chỉ nhận những interface nhỏ do chính nghiệp vụ viết ra. Giả một
interface có ba method thì dễ. Vậy nên khi thấy một bài test khó viết, đừng vội tìm công cụ test xịn hơn. Hãy hỏi: đoạn code
này đang dính vào thứ gì mà đáng lẽ nó không cần biết?

Nhận interface thì đưa gì vào cũng được, miễn đúng interface. Vậy trong lúc test, ta đưa cái gì?

## 2. Đồ đóng thế (Test double)
<!-- khái niệm: Test double -->

### Chuyện hỏng

An bấm xác nhận, ứng dụng giữ hàng xong, gọi cổng thanh toán, và đúng lúc đó cổng hỏng. Hàng phải được trả lại. Bạn muốn có
một bài test cho chuyện này.

Với cổng thanh toán thật thì làm sao? Không ai gọi cho ngân hàng để nhờ họ hỏng đúng 10 giờ 05. Mà nếu test chạy với cổng
thật, mỗi lần chạy là một lần thu tiền thật.

### Vì sao nó ra đời

Lập trình viên đã dùng đồ giả trong test từ lâu, nhưng mỗi người gọi một kiểu: mock, stub, fake, dummy, lẫn lộn hết. Khi
viết cuốn sách về các mẫu viết test, Gerard Meszaros phải đặt lại tên cho rõ. Ông lấy hình ảnh từ phim trường: diễn viên
đóng thế, tiếng Anh là *stunt double*. Từ đó có tên chung *test double*. Năm 2006, Martin Fowler viết một bài ngắn để giới
thiệu bộ tên này, và nó thành cách gọi quen thuộc.

### Nó là gì

**Test double là object đứng thay cho đồ thật trong lúc chạy test.**

Trong phim, người đóng thế mặc giống diễn viên chính và chỉ làm đúng cảnh cần làm. Máy quay không phân biệt được, mà cũng
không cần. Ở đây máy quay là use case đang được thử: nó chỉ thấy interface, nên không biết mình đang nói chuyện với ai.

Người đóng thế có nhiều kiểu. Ba kiểu bạn sẽ gặp thường xuyên:

| Loại | Nó làm gì | Đời thường |
|------|-----------|------------|
| **Stub** | Trả lời đúng câu đã dặn trước | Người đóng thế chỉ thuộc một câu thoại |
| **Mock** | Kiểm tra xem mình *bị gọi thế nào*. Sai kịch bản là test hỏng | Người đóng thế cầm kịch bản, diễn xong thì so lại từng lời |
| **Fake** | Làm việc thật, bằng cách đơn giản | Bếp cắm trại: nấu được mì thật, nhưng không mở quán được |

Meszaros còn hai tên nữa, ít gặp hơn. *Dummy* là thứ đưa vào cho đủ tham số mà không ai dùng tới. *Spy* là stub biết ghi lại
những lần nó bị gọi, để test hỏi lại sau. Nếu theo sát nghĩa gốc thì `verify(...)` của Mockito gần với spy hơn, nhưng gần
như ai cũng gọi nó là mock, và sách này theo cách gọi đó. Phân biệt cho dễ: spy chỉ ghi lại, test tự hỏi và tự phán đúng sai;
mock được dặn trước sẽ bị gọi thế nào và tự báo hỏng.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| `FakePaymentGateway` của repo | Nó nằm trong code chạy thật, vì cửa hàng của ta không có cổng thanh toán thật. Đồ đóng thế dùng trong test là `ScriptedPayment` |
| Mockito | Mockito là *công cụ* làm ra đồ đóng thế. Object tạo bằng `mock(...)` mà chỉ dùng `when(...)` thì là stub. Có thêm `verify(...)` mới là mock |
| "Mock" theo nghĩa rộng | Nhiều người gọi mọi đồ giả là mock. Không sai, nhưng khi bàn "có nên dùng mock không" thì phải hỏi lại đang nói loại nào |

### Trước và sau

Trước, chuyện cổng hỏng chỉ thử được qua HTTP. Contract test gửi một mật mã, `tok_error`, để cổng giả lập trong ứng dụng
biết mà giả vờ hỏng:

<!-- trích: contract-tests/src/main/java/com/example/shop/contract/OrderConfirmationContract.java -->
```java
shop.confirm(orderNumber, key, "tok_error").expectProblem(502, "PAYMENT_UNAVAILABLE");
assertOrderStatus(orderNumber, "DRAFT");
assertStock(shirt, 10, 0);
```

Mật mã này là do ta đặt ra. Tháng sau dùng cổng thật thì cổng đó có hiểu một mật mã nào không là tuỳ nhà cung cấp.

Sau, test nghiệp vụ dặn thẳng người đóng thế:

<!-- trích: clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/ConfirmOrderInteractorTest.java -->
```java
shop.payment.willBeUnavailable();

assertThatThrownBy(() -> shop.confirm(orderNumber, "key-1"))
        .isInstanceOf(PaymentUnavailableException.class);

assertThat(shop.order(orderNumber).status()).isEqualTo(OrderStatus.DRAFT);
assertThat(shop.stockOf("AO").reserved()).isZero();
```

`shop` là `InMemoryShop` bạn đã gặp ở chương 5 và 6: use case thật, lắp với đồ giả. Trong đó có cả hai kiểu đóng thế.
`shop.payment` là một stub kiêm spy: nó trả lời như được dặn, và nhớ những số tiền đã thu. Còn nơi lưu đơn là một fake: nó
lưu và đọc lại được thật, chỉ là lưu trong một cái `Map`.

**Cùng một bài test, viết ba kiểu.** Ba bài dưới đây không có trong repo, tác giả viết tạm để so sánh, và phải thêm Mockito
vào module `use-cases`. Đơn của An có 1 áo, An thêm 1 áo nữa, dòng đó phải thành 2. Kiểu stub: dặn trước câu trả lời, rồi
xem kết quả trả về.

<!-- minh hoạ -->
```java
when(orders.findByNumber("ORD-1")).thenReturn(Optional.of(draftWithOneShirt()));
when(products.findBySku("AO-THUN")).thenReturn(Optional.of(shirt));

OrderOutput order = addLine.addLine(new AddOrderLineInput("ORD-1", "AO-THUN", 1));

assertThat(order.lines().getFirst().quantity()).isEqualTo(2);
```

Kiểu mock: cũng dặn trước như trên, nhưng đoạn cuối thì hỏi nó đã bị gọi thế nào. Câu `verify` dưới đây đọc là: "đã có ai
gọi `save` với một đơn mà dòng đầu tiên có số lượng 2 chưa?"

<!-- minh hoạ -->
```java
// ... hai dòng when(...) như trên
addLine.addLine(new AddOrderLineInput("ORD-1", "AO-THUN", 1));

verify(orders).save(argThat(order -> order.getLines().getFirst().getQuantity() == 2));
```

Kiểu fake: không dặn gì. Tạo đơn, thêm áo, rồi đọc đơn ra xem.

<!-- minh hoạ -->
```java
shop.product("AO-THUN", 200_000);
String orderNumber = shop.draftOrderWith("AO-THUN", 1);

shop.addLine(orderNumber, "AO-THUN", 1);

assertThat(shop.order(orderNumber).lines().getFirst().quantity()).isEqualTo(2);
```

Cả ba đều xanh. Vậy khác gì nhau?

### Thử phá

Test có hai nhiệm vụ: kêu khi code sai, và im khi code vẫn đúng. Tác giả sửa code bốn lần, mỗi lần một kiểu, rồi chạy lại cả
ba bài test:

| Sửa gì | Có phải lỗi không? | Stub | Mock | Fake |
|--------|--------------------|------|------|------|
| Đọc lại đơn thêm một lần trước khi trả về | Không | Im | Im | Im |
| Thêm món: đọc đơn bằng `findByNumberForUpdate` thay cho `findByNumber` | Không, chỉ khoá thêm | Kêu oan | Kêu oan | Im |
| Quên dòng `orders.save(order)` | **Có** | **Không thấy** | Kêu | Kêu |
| Xuất giao: đọc đơn bằng `findByNumber`, tức là quên khoá | **Có** | Kêu | Kêu | **Không thấy** |

Hàng cuối làm trên use case xuất giao, vì thêm dòng vốn không khoá đơn. Không cột nào hoàn hảo:

- **Stub** chỉ nhìn kết quả trả về. Quên lưu thì kết quả trả về vẫn đúng, nên nó không biết. Còn ở hàng hai, code gọi một method mà ta chưa dặn, stub trả về rỗng, và use case báo "không có đơn".
- **Mock** thấy được lỗi quên lưu, vì ta bảo nó để ý đúng lời gọi đó. Nhưng nó cũng kêu oan như stub, vì cũng phải dặn trước từng method. Viết mock càng chặt thì càng hay kêu oan: thêm `verifyNoMoreInteractions(orders)`, tức là "ngoài ra không được gọi gì nữa", thì ngay hàng đầu tiên cũng đỏ.
- **Fake** giữ lời hứa chính của interface: đã lưu thì đọc ra được. Code gọi method nào để đọc, nó không để ý. Cũng vì không để ý nên nó bỏ lọt lỗi quên khoá.

Sách này chọn fake cho những thứ *lưu dữ liệu*, vì hai lý do. Sửa code cho gọn là việc làm hằng ngày, nên test kêu oan rất
phiền. Còn lỗi quên khoá thì dù sao cũng phải thử bằng hai người bấm thật, ở mục 4.

Đừng coi đó là luật. Hãy nghĩ tới việc gửi email báo khách: gửi xong thì không có gì để đọc lại, và điều cần kiểm tra đúng
là "nó có được gọi không, với địa chỉ nào". Chỗ đó spy hoặc mock mới là đồ hợp.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Thử được chuyện hiếm khi xảy ra | Cổng hỏng đúng lúc: một dòng `willBeUnavailable()` |
| Nhanh, không cần cài gì | Cả 35 test nghiệp vụ xong sau 2 đến 3 giây, tính cả thời gian Gradle |
| Hỏng thì có ít chỗ phải tìm | Lỗi nằm trong vài class của lõi, hoặc trong đồ giả |

| Mất | Bằng chứng |
|-----|------------|
| Phải viết và chăm thêm code | Thư mục `fake` của `clean/without-ddd`: 9 file, 423 dòng, trong đó 239 dòng là đồ giả, còn lại để lắp chúng với use case |
| Test dính vào cách làm bên trong, nếu dùng stub hoặc mock | Bảng thử phá: đổi method đọc là kêu oan |
| Đồ giả có thể khác đồ thật | Mục 3 |

### Khi nào dùng, khi nào thừa

**Dùng khi** đồ thật chậm, tốn tiền, hoặc không chịu làm theo ý bạn: database, cổng thanh toán, email, đồng hồ.

**Thừa khi** đồ thật vốn chạy ngay trong bộ nhớ. `InMemoryShop` dùng `StockOperations` thật chứ không giả nó, vì class đó
chỉ có tính toán. Giả cả những thứ như vậy thì rốt cuộc bạn đang thử đồ giả.

**Chọn loại nào:**

| Bạn cần | Dùng |
|---------|------|
| Lưu rồi đọc lại | Fake |
| Một câu trả lời cố định, như "thẻ bị từ chối" hay "bây giờ là 10 giờ" | Stub |
| Biết một việc ra bên ngoài có được làm không, như gửi email | Spy hoặc mock |

## 3. Đồ giả nói dối thì sao?

Mục 2 nói fake "giữ lời hứa chính của interface". Câu đó chỉ đúng khi người viết fake chịu khó. Hãy thử một bản fake lười.

Đây là bản fake có sẵn trong repo. Để ý chữ `copy`:

<!-- trích: clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/fake/InMemoryOrderRepository.java -->
```java
/** Luôn cất và trả bản chép, để use case quên gọi {@code save} thì test thấy ngay. */
public class InMemoryOrderRepository extends InMemoryTable<Order> implements OrderGateway {

    @Override
    public Optional<Order> findByNumber(String orderNumber) {
        return Optional.ofNullable(rows.get(orderNumber)).map(InMemoryOrderRepository::copy);
    }
```

Vì sao phải chép? Tác giả xoá dòng `orders.save(order)` trong `AddOrderLineInteractor`, rồi chạy 35 test nghiệp vụ hai lần:
một lần với bản fake này, một lần sau khi bỏ hết chữ `copy` trong riêng class đó.

| Bản fake | Test fail |
|----------|-----------|
| Có chép | **24** trên 35 |
| Không chép | **0** trên 35 |

Code hỏng nặng, không đơn nào lưu được món hàng, mà toàn bộ test vẫn xanh. Chuyện gì xảy ra? Không chép thì use case nhận
được đúng object đang nằm trong `Map`. Nó sửa object đó, thế là "dữ liệu đã lưu" cũng đổi theo, dù chưa ai gọi `save`.
Gateway thật của bản Clean không cư xử như vậy: nó trả ra một bản chép, sửa mà không `save` thì mất. (`n-layer` thì khác, vì
Hibernate tự lưu entity nó đang theo dõi, như chương 3.) Bản fake lười đã **nói dối**: nó tỏ ra đã lưu.

### Repo này có chỗ nào nói dối không?

Có. Đây là lời hứa của một interface trong lõi:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/gateway/PaymentAttemptGateway.java -->
```java
/**
 * Thêm kết quả của một key. Không bao giờ ghi đè kết quả cũ.
 *
 * @throws ConcurrentModificationException nếu key vừa được một yêu cầu khác dùng
 */
void save(PaymentAttempt attempt);
```

Và đây là bản fake của nó:

<!-- trích: clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/fake/InMemoryPaymentAttemptRepository.java -->
```java
public void save(PaymentAttempt attempt) {
    rows.put(attempt.idempotencyKey(), attempt);
}
```

`Map.put` gặp key cũ thì ghi đè, không nói một lời. Interface hứa không bao giờ ghi đè. Bản JPA giữ lời, bản fake thì không.
Đó không phải chỗ duy nhất. Đây là ba chỗ về đơn hàng và thanh toán:

| Interface hứa | Bản fake làm | Ai canh giúp |
|---------------|--------------|--------------|
| Kết quả của một key không bị ghi đè | Ghi đè | `JpaGatewayTest`, chạy với PostgreSQL |
| `findByNumberForUpdate` khoá đơn, người khác phải chờ | Không khoá gì | `JpaGatewayTest`, và contract test nhóm X |
| Lưu bản đơn đã cũ thì báo lỗi | Cứ lưu | `JpaGatewayTest` |

Ba chỗ này không làm test nào đang có bị sai, vì các test đó chạy một mình, không tranh với ai. Chúng nguy hiểm về sau: ngày
có người viết một use case dựa vào lời hứa "không ghi đè", test nghiệp vụ sẽ nói sai cho người đó. Bản fake của kho sản phẩm
cũng có vài chỗ như vậy, như tìm kiếm có phân biệt hoa thường trong khi bản thật thì không.

### Làm sao cho đồ giả nói thật?

**Cách 1. Viết test cho chính đồ giả.** Interface hứa gì thì thử đúng điều đó:

<!-- minh hoạ -->
```java
attempts.save(PaymentAttempt.approved("key-1", "ORD-1", "PAY-1"));

assertThatThrownBy(() -> attempts.save(PaymentAttempt.approved("key-1", "ORD-2", "PAY-2")))
        .isInstanceOf(ConcurrentModificationException.class);
```

Chạy với bản fake hiện tại thì nó fail ngay: "Expecting code to raise a throwable". Bài tập 2 mời bạn sửa.

**Cách 2. Một bài test, chạy cho cả hai bản.** Viết bài test chỉ nhắc tới interface, rồi chạy nó hai lần: một lần với bản
fake, một lần với bản JPA. Hai bản cùng pass thì chúng giống nhau, ít nhất ở điều đang thử. Các kỹ sư Google khuyên cách
này, và khuyên thêm: ai giữ đồ thật thì người đó nên giữ luôn đồ giả. Cái giá là phải có một chỗ đặt bài test để cả hai bên
cùng thấy, và dữ liệu phải hợp lệ với cả hai. Bài test ở cách 1 chẳng hạn chưa chạy được với bản JPA: ở database thật, phải
có đơn `ORD-1` rồi mới ghi được kết quả thanh toán của nó. Repo này chưa làm cách 2.

**Cách 3. Luôn có một loại test dùng đồ thật.** Hai cách trên giảm bớt chỗ khác nhau, không xoá hết được. Vẫn cần một nơi mà
database là thật, HTTP là thật.

Cách 3 là lý do repo không chỉ có test nghiệp vụ.

## 4. Ba loại test

Test nghiệp vụ là loại bạn vừa đọc ở hai mục trên. Cạnh nó, `clean/without-ddd` còn hai loại nữa. Khác nhau ở chỗ: *phần nào
là đồ thật*?

```mermaid
flowchart LR
    accTitle: Ba loại test. Xanh là đồ thật, vàng là đồ giả
    T1["<b>Test nghiệp vụ</b>"] --> U["Use case"] --> F["Đồ giả"]
    T2["<b>Test công nghệ</b>"] --> G["Gateway JPA"] --> P1["PostgreSQL"]
    T3["<b>Contract test</b>"] -- HTTP --> A["Cả ứng dụng"] --> P2["PostgreSQL"]
    A --> C["Cổng thanh toán<br/>giả lập"]
    classDef that fill:#d9efdc,stroke:#2f7d4f
    classDef gia fill:#fff3d6,stroke:#b8860b
    classDef test fill:#ffffff,stroke:#5b6673
    class U,G,P1,A,P2 that
    class F,C gia
    class T1,T2,T3 test
```

| Loại test | Module | Số test | Chờ bao lâu |
|-----------|--------|---------|-------------|
| Test nghiệp vụ | `use-cases` | 35 | 2 đến 3 giây |
| Test công nghệ | `interface-adapters` | 14 | khoảng 10 giây |
| Contract test | `bootstrap` | 67 | khoảng 14 giây |

**Test công nghệ** thử từng mảnh công nghệ một mình, không qua use case và không qua HTTP. Trong 14 test, 6 test ở
`JpaGatewayTest` gọi thẳng gateway với PostgreSQL thật, để trả lời: nó có giữ đúng lời hứa của interface không? PostgreSQL
được bật bằng **Testcontainers**, thư viện tự khởi động một container Docker cho test rồi tự dọn. 8 test còn lại không cần
database: 5 cho cổng thanh toán, 2 cho việc đổi lỗi sang mã HTTP, 1 cho cách hiển thị kết quả.

**Contract test** bạn đã gặp từ chương 1: gọi API qua HTTP, chỉ kiểm tra lời hứa với người gọi. Mọi thứ là thật, trừ cổng
thanh toán: nó vẫn là `FakePaymentGateway`, vì cửa hàng của ta không có cổng thật.

Có thể bạn quen hai từ khác. *Unit test* thường chỉ loại thứ nhất. *Integration test* thường chỉ hai loại sau, vì chúng ghép
code với một hệ thống thật.

### Mỗi loại bắt được gì

| Loại test | Bắt được |
|-----------|----------|
| Test nghiệp vụ | Tính sai, so sánh sai, quên lưu, quên trả hàng, thu sai tiền |
| Test công nghệ | Câu truy vấn sai, khoá không có tác dụng, dữ liệu bị ghi đè |
| Contract test | Phần lớn lỗi nghiệp vụ, cộng thêm lắp sai, đổi sang HTTP sai, hai người bấm cùng lúc |

### Mỗi loại bỏ sót gì

| Loại test | Không thấy |
|-----------|------------|
| Test nghiệp vụ | Mọi thứ nằm sau đồ giả: SQL, khoá, JSON |
| Test công nghệ | Use case có gọi đúng method của gateway hay không |
| Contract test | Những gì API không cho xem, và tình huống API chưa tạo ra được |

Nhìn hai bảng, bạn có thể nghĩ: contract test thấy gần hết, vậy cần gì hai loại kia? Hãy phá ba lần, mỗi lần chỉ một loại kêu.

### Thử phá 1: chỉ test nghiệp vụ thấy

Trong `ConfirmOrderInteractor`, thay số tiền gửi cho cổng thanh toán: thay vì tổng đơn, gửi đơn giá của món đầu tiên. An mua
2 áo, cửa hàng chỉ thu tiền 1 áo.

```bash
./gradlew -p clean/without-ddd check --continue
```

| Nhóm test | Kết quả |
|-----------|---------|
| 35 test nghiệp vụ | 1 fail: mong thu 400.000, thực tế thu 200.000 |
| 14 test công nghệ | Pass hết |
| 67 contract test | **Pass hết** |

Cửa hàng mất nửa tiền mỗi đơn, mà 67 test gọi vào ứng dụng thật không thấy gì. Vì API chỉ trả về "đã xác nhận" và một mã
giao dịch, không nói đã thu bao nhiêu. Chỉ người đóng thế `ScriptedPayment`, đứng đúng chỗ cổng thanh toán, mới nhớ con số
đó.

### Thử phá 2: chỉ test công nghệ thấy

Khi lưu đơn, bản JPA có một đoạn lạ:

<!-- trích: clean/without-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/JpaOrderGateway.java -->
```java
// Hibernate chỉ tăng version khi cột của bảng orders đổi. Nếu chỉ các dòng đổi thì phải tự
// buộc tăng, nếu không hai người sửa cùng lúc sẽ không phát hiện ra nhau.
if (isStored && linesChanged && columnsUnchanged) {
    entityManager.lock(entity, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
}
```

Nhắc lại chương 3: `version` là con số tăng lên mỗi lần đơn được lưu, nhờ nó mà người lưu sau biết đơn đã bị ai đó sửa. Xoá
câu `if` này rồi chạy lại lệnh trên:

| Nhóm test | Kết quả |
|-----------|---------|
| 35 test nghiệp vụ | Pass hết |
| 14 test công nghệ | 1 fail: "Chỉ thêm một dòng đơn thì version của đơn vẫn tăng" |
| 67 contract test | **Pass hết** |

Vì sao contract test không thấy? Qua API, thêm một món thì tổng tiền luôn đổi, vì giá phải lớn hơn 0. Tổng tiền là một cột
của bảng `orders`, nên `version` tự tăng, và đoạn code kia không có việc gì để làm. Nhưng gateway không hứa "chỉ đúng khi
giá lớn hơn 0". Ngày cửa hàng tặng kèm một món giá 0 đồng, tổng tiền không đổi, và lỗi sẽ hiện ra.

### Thử phá 3: chỉ contract test thấy

Trong `ConfirmOrderInteractor`, đổi `findByNumberForUpdate` thành `findByNumber`, tức là xác nhận đơn mà quên khoá:

| Nhóm test | Kết quả |
|-----------|---------|
| 35 test nghiệp vụ | Pass hết: đồ giả không khoá gì, nên gọi method nào cũng như nhau |
| 14 test công nghệ | Pass hết: gateway vẫn khoá đúng, khi nó *được gọi* |
| 67 contract test | 3 fail: X2, X3, X5, đều là chuyện hai người bấm cùng lúc |

Gateway đúng. Use case thì gọi nhầm method, mà đồ giả không cho thấy khác biệt. Chỉ khi hai người bấm thật, trên database
thật, lỗi mới lộ. Những test này phụ thuộc vào việc hai yêu cầu có chen đúng lúc hay không, nên bạn thấy ít hơn 3 thì chạy
lại.

### Nên có bao nhiêu test mỗi loại?

Lời khuyên phổ biến là *kim tự tháp*: nhiều test nhỏ và nhanh ở dưới, ít test chạy cả hệ thống ở trên. Repo này làm khác: 67
contract test, nhiều hơn cả test nghiệp vụ. Lý do là chúng gánh thêm một việc mà dự án của bạn không có, là chứng minh bảy
bản giống nhau. Dự án bình thường nên để phần lớn quy tắc cho test nghiệp vụ, và giữ một số ít contract test cho những đường
quan trọng nhất, cộng với các tình huống hai người bấm cùng lúc.

Trong ba loại, loại cuối mới nhất với đa số người đọc, và cả cuốn sách dựa vào nó. Nên nó có mục riêng.

## 5. Contract test: giữ lời hứa với người gọi
<!-- khái niệm: Contract test -->

### Chuyện hỏng

Bạn viết lại cửa hàng theo Clean. Giả sử bản cũ được kiểm bằng test gọi thẳng `OrderService` (repo không làm vậy). Bản mới
không có class đó, nên test cũ không biên dịch được nữa.

Vậy lấy gì chứng minh bản mới làm đúng như bản cũ? Bạn có thể viết test mới cho bản mới. Nhưng khi đó một người viết cả code
lẫn test: hiểu sai một quy tắc thì hai bên sai giống nhau, và test vẫn xanh.

### Vì sao nó ra đời

Cần một bộ test không đổi khi bên trong đổi. Thứ duy nhất không đổi khi viết lại là **lời hứa với người gọi**: gửi yêu cầu
này thì nhận câu trả lời kia. Test nào chỉ bám vào lời hứa đó thì sống qua mọi lần viết lại.

Nhờ vậy thoát được cái bẫy ở trên: chạy bộ test trên **bản cũ trước**, thấy xanh, rồi mới chạy đúng bộ đó trên bản mới. Test
đã được bản cũ xác nhận, không phải viết theo cách hiểu của người đang viết bản mới.

### Nó là gì

Trong sách này, **contract test** là test kiểm tra lời hứa của API, qua đúng cửa mà người gọi dùng là HTTP, không biết gì về
code bên trong. Giống khách nếm món: khách chỉ biết món có đúng như thực đơn không, không cần vào bếp.

Vì không biết gì bên trong, cả bộ là một class trừu tượng, chừa đúng một chỗ trống: ứng dụng đang chạy ở địa chỉ nào?

<!-- trích: contract-tests/src/main/java/com/example/shop/contract/ShopApiContract.java -->
```java
public abstract class ShopApiContract {

    protected abstract URI baseUri();
```

Mỗi bản viết một class con để bật ứng dụng của mình lên, rồi điền địa chỉ vào chỗ trống. 67 test đi kèm theo:

<!-- trích: clean/without-ddd/bootstrap/src/test/java/com/example/shop/CleanApiTest.java -->
```java
class CleanApiTest extends ShopApiContract {
    // ...
    @Override
    protected URI baseUri() {
        String port = application.getEnvironment().getProperty("local.server.port");
        return URI.create("http://localhost:" + port);
    }
}
```

Các phương án khác và lý do không chọn ghi ở [ADR 002](adr/002-contract-test-qua-http.md).

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Test công nghệ | Gọi thẳng một class, ví dụ gateway. Đổi tên class là phải sửa test |
| "Contract test" theo Martin Fowler | Cùng tên, khác việc: kiểm xem đồ giả của một dịch vụ bên ngoài có trả giống dịch vụ thật không. Gần với "Cách 2" ở mục 3 |
| Consumer-driven contracts | Bên *gọi* viết ra điều mình cần, bên cung cấp chạy bộ đó để khỏi làm hỏng. Bộ test của repo do bên cung cấp viết |

Gặp chữ "contract test" ở nơi khác thì hỏi lại người viết họ kiểm cái gì so với cái gì.

### Trước và sau

Trước, test hỏi chuyện "thẻ bị từ chối" bằng tên class bên trong:

<!-- minh hoạ -->
```java
@Test
void remembersDeclinedPayment() {
    orderService.confirm(orderNumber, "key-1", "tok_declined");

    Order order = orders.findById(orderNumber).orElseThrow();
    assertThat(order.getStatus()).isEqualTo(OrderStatus.PAYMENT_FAILED);
}
```

Nó nhắc tên `OrderService`, `OrderJpaRepository` (ở đây là `orders`) và entity `Order`. Bản Clean không có `OrderService`, còn
hai class kia nằm ở package khác, nên test này không biên dịch được.

Sau, cùng việc đó, hỏi qua HTTP. Đây là contract test mã C5:

<!-- trích: contract-tests/src/main/java/com/example/shop/contract/OrderConfirmationContract.java -->
```java
    void remembersDeclinedPayment() {
        String shirt = given.productInStock(SHIRT_PRICE, 10);
        String orderNumber = given.draftOrderWith(shirt, 2);

        shop.confirm(orderNumber, newKey(), "tok_declined").expectProblem(402, "PAYMENT_DECLINED");

        assertOrderStatus(orderNumber, "PAYMENT_FAILED");
        assertStock(shirt, 10, 0);
    }
```

Không có tên class nào của ứng dụng. Nhờ vậy bạn sửa gì bên trong cũng được, xoá hết viết lại cũng được, mà không phải sửa
test này. Nó chạy được trên cả bảy bản.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Đổi bên trong mà không sửa test | Bảy bản chạy cùng 67 test |
| Đi qua cả ứng dụng, nên bắt được lỗi mà đồ giả che mất | Thử phá 3 ở mục 4, quên khoá: chỉ loại này fail, ở X2, X3, X5 |

| Mất | Ví dụ |
|-----|-------|
| Không chỉ ra class nào sai | Quên transaction thì 27 test fail, không test nào nói lỗi ở đâu |
| Không thấy điều API không cho xem | Thử phá 1: thu có một nửa tiền mà 67 test xanh |
| Chỉ giữ đúng những gì có câu kiểm | Của địa chỉ giao hàng chỉ `city` được kiểm, số điện thoại trả về sai dạng thì không ai thấy |
| Chậm hơn, cần Docker | Khoảng 14 giây, so với 2 đến 3 giây của test nghiệp vụ |

### Khi nào dùng, khi nào thừa

**Dùng khi** sắp viết lại hoặc dọn lớn phần bên trong, khi hai bản phải làm giống nhau, hoặc khi người khác gọi API của bạn
và bạn không được phép làm họ hỏng.

**Thừa khi** ứng dụng nhỏ, một bản, và bạn đã có test đi qua web cho những đường chính. Lúc đó đừng viết bộ thứ hai kiểm
cùng một thứ.

Ba loại test ở mục 4 cùng hỏi một câu: *kết quả có đúng không?* Còn một câu mà không loại nào hỏi.

## 6. Test kiến trúc
<!-- khái niệm: Test kiến trúc -->

### Chuyện hỏng

Một người mới vào nhóm sửa phần xem tồn kho. Người đó thấy đi qua use case rồi mới tới gateway thì vòng vèo, nên đưa luôn
`StockGateway` vào controller và đọc thẳng:

<!-- minh hoạ -->
```java
@GetMapping("/{sku}")
public StockOutput getStock(@PathVariable String sku) {
    return stocks.findBySku(sku)
            .map(StockOutput::from)
            .orElseThrow(() -> new ProductNotFoundException(sku));
}
```

Tác giả sửa `InventoryController` của `clean/without-ddd` đúng như vậy rồi chạy lại. Test nghiệp vụ, test công nghệ,
contract test: **pass hết**. Chương 5 đã cho bạn thấy ai chặn được chuyện này. Mục này nói kỹ về người đó.

Kết quả trả về đúng, nên không test nào trong ba loại kêu. Nhưng từ nay có một đường đi vòng qua mọi quy tắc nằm trong use
case. Tháng sau có thêm ba đường nữa, và sơ đồ kiến trúc treo trên tường không còn đúng với code.

### Vì sao nó ra đời

Trang chủ của ArchUnit kể lại đúng câu chuyện đó. Ngày xưa có một người giàu kinh nghiệm vẽ ra sơ đồ đẹp. Dự án lớn dần,
người cũ đi, người mới tới, tính năng mới được nhét vào chỗ nào vừa thì nhét. Rồi một ngày mọi thứ phụ thuộc vào mọi thứ. Có
thể nhờ ai đó mỗi tuần ngồi soi code một lần. Peter Gafert chọn cách khác: viết luật thành code, để máy soi mỗi lần chạy
test.

### Nó là gì

**Test kiến trúc là bài test không hỏi kết quả đúng hay sai, mà hỏi class nào được nhắc tên class nào.**

Nó không chạy ứng dụng. Nó đọc các file `.class` đã biên dịch và xem mỗi class dính tới những ai. Giống thanh tra xây dựng:
họ không cần ở thử trong nhà, họ xem tường có xây đúng bản vẽ không.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Chia module, ở chương 5 | Module chặn ngay lúc biên dịch, chắc chắn hơn. Nhưng nó chỉ chặn được giữa hai module. Hai package trong cùng một module thì compiler không cản |
| Công cụ soi định dạng code | Loại đó lo thụt đầu dòng, tên biến. Test kiến trúc lo chiều phụ thuộc |
| Contract test | Contract test chỉ nhìn từ ngoài vào, nên không thấy bên trong ai gọi ai |

### Trước và sau

Trước, luật nằm trong README hoặc trong đầu người duyệt code:

> Controller không được gọi thẳng repository.

Sau, luật là một bài test của `n-layer`:

<!-- trích: n-layer/src/test/java/com/example/shop/LayerRulesTest.java -->
```java
@ArchTest
static final ArchRule controllers_do_not_use_repositories =
        noClasses()
                .that()
                .resideInAPackage("..controller..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..repository..")
                .because("gọi tắt xuống repository là bỏ qua mọi quy tắc nằm trong service");
```

Đọc từng dòng, từ trên xuống, nó gần như một câu tiếng Anh:

| Dòng | Nghĩa |
|------|-------|
| `@ArchTest` | Đây là một luật, hãy kiểm tra khi chạy test |
| `noClasses().that()` | Không class nào mà... |
| `.resideInAPackage("..controller..")` | ...nằm trong package `controller`. Hai dấu chấm nghĩa là "trước hoặc sau có gì cũng được" |
| `.should().dependOnClassesThat()` | được phụ thuộc vào class... |
| `.resideInAPackage("..repository..")` | ...nằm trong package `repository` |
| `.because(...)` | Lý do. Nó được in ra khi có người phạm luật |

Cho `InventoryController` của `n-layer` giữ một `StockJpaRepository` rồi chạy, bạn nhận được đủ cả ba điều cần biết: luật
nào, vì sao, và ai phạm:

```text
Architecture Violation [Priority: MEDIUM] - Rule 'no classes that reside in a package
'..controller..' should depend on classes that reside in a package '..repository..', because
gọi tắt xuống repository là bỏ qua mọi quy tắc nằm trong service' was violated (1 times):
Field <com.example.shop.controller.InventoryController.stocks> has type
<com.example.shop.repository.StockJpaRepository> in (InventoryController.java:0)
```

### Thử phá

Luật cũng là code, nên luật cũng có thể sai. Vẫn để nguyên chỗ phạm luật ở trên, tác giả gõ nhầm tên package trong luật:

| Gõ nhầm | Kết quả |
|---------|---------|
| `"..controler.."`, ở vế đầu | Fail, và nói rõ: "failed to check any classes" |
| `"..repositry.."`, ở vế sau | **Xanh.** Chỗ phạm luật vẫn còn đó mà không ai biết |

Ở vế đầu, ArchUnit thấy không có class nào để kiểm tra nên nghi ngờ và báo lỗi. Ở vế sau thì nó không có cớ gì để nghi: đúng
là không controller nào phụ thuộc vào package `repositry`, vì làm gì có package đó.

Từ đây có một thói quen đáng giữ: **viết xong một luật thì cố tình phạm luật một lần, để thấy nó đỏ.** Bài test chưa từng đỏ
thì chưa chứng minh được gì.

### Được gì, mất gì

| Được | Bằng chứng |
|------|------------|
| Bắt được đường đi tắt mà kết quả vẫn đúng | Controller gọi thẳng gateway: chỉ luật `controllers_do_not_call_gateways` fail |
| Người mới học được luật ngay lúc phạm | Lý do trong `because(...)` hiện ra cùng lỗi, như ở hai luật của `n-layer`. Luật nào không ghi lý do thì mất cái lợi này |
| Rẻ | 2 luật của `n-layer` chạy xong trong khoảng 4 giây, không cần database |

| Mất | Bằng chứng |
|-----|------------|
| Luật viết sai thì im lặng | Gõ `repositry` mà vẫn xanh |
| Đổi tên package là phải nhớ sửa luật | Tên package nằm trong chuỗi ký tự, compiler không kiểm tra |
| Chỉ biết ai nhắc tên ai, không biết code có hợp lý không | Một quy tắc nghiệp vụ viết nhầm trong controller thì luật này không thấy |

### Khi nào dùng, khi nào thừa

**Dùng khi** nhiều phần nằm chung một module và nhóm có luật về chiều gọi, như `n-layer`. Cũng dùng khi đã chia module mà
còn những luật module không nói được, như "controller không gọi gateway".

**Thừa khi** ranh giới module đã chặn rồi. Viết thêm luật cho điều mà compiler đã cấm thì chỉ tốn chỗ. Và đừng biến mọi sở
thích thành luật: luật nào mà không ai nói được lý do thì sẽ bị xoá ở lần đầu nó làm phiền người khác.

## 7. Lỗi nào, test nào bắt?

Gom lại các lỗi đã cố tình gây ra cho `clean/without-ddd`, từ chương 5 tới giờ, thêm một lỗi so sánh ở hàng đầu. Mỗi số là
số test fail:

| Lỗi cố tình | Nghiệp vụ | Công nghệ | Contract | Kiến trúc |
|-------------|:---:|:---:|:---:|:---:|
| R4 viết nhầm `>` thành `>=` | **1** | 0 | **1** | 0 |
| Xác nhận đơn quên transaction | **1** | 0 | **27** | 0 |
| Đơn 2 áo chỉ thu tiền 1 áo | **1** | 0 | 0 | 0 |
| Lưu đơn quên tăng `version` | 0 | **1** | 0 | 0 |
| Cổng thanh toán quên nhớ key | 0 | **2** | 0 | 0 |
| Xác nhận đơn quên khoá | 0 | 0 | **3** | 0 |
| Controller gọi thẳng gateway | 0 | 0 | 0 | **1** |

Cột nào cũng có ít nhất một lỗi mà chỉ mình nó thấy. Bỏ cột nào cũng có lỗi lọt qua. Hai hàng đầu thì hai cột cùng thấy, và
ở đó test nghiệp vụ hơn ở chỗ nhanh, và chỉ gần đúng chỗ sai.

Cả bốn cột cộng lại cũng chưa chắc kín. Bài tập 4 bảo bạn tự gây một lỗi mà cả 78 test của `n-layer` không thấy.

Vậy khi cần thử một điều mới, chọn loại nào? Tưởng tượng điều đó bị sai, rồi hỏi lần lượt. Dừng ở câu đầu tiên trả lời "có":

```mermaid
flowchart LR
    accTitle: Chọn loại test. Tưởng tượng lỗi đã xảy ra rồi hỏi từ trái sang
    Q1{"Chỉ sai<br/>đường đi?"} -- có --> K["Test<br/>kiến trúc"]
    Q1 -- không --> Q2{"Cần 2 người<br/>hoặc HTTP?"}
    Q2 -- có --> C["Contract<br/>test"]
    Q2 -- không --> Q3{"Gọn trong<br/>gateway?"}
    Q3 -- có --> D["Test<br/>công nghệ"]
    Q3 -- không --> N["Test<br/>nghiệp vụ"]
    classDef hoi fill:#fff3d6,stroke:#b8860b
    classDef dap fill:#d9efdc,stroke:#2f7d4f
    class Q1,Q2,Q3 hoi
    class N,D,C,K dap
```

- **Kết quả đúng, chỉ sai đường đi?** Controller gọi tắt, lõi nhắc tên Spring. Test kiến trúc.
- **Cần hai người, hoặc phải đi qua HTTP mới lộ?** Quên khoá, trả sai mã lỗi, lắp thiếu. Contract test.
- **Nằm gọn trong một gateway?** Câu truy vấn sai, lưu thiếu cột, quên nhớ key. Test công nghệ cho riêng gateway đó.
- **Còn lại là nghiệp vụ:** tính tiền, đổi trạng thái, đủ hàng hay không. Test nghiệp vụ. Đa số điều bạn cần thử sẽ rơi vào đây.

Tới đây là hết phần khái niệm nền. Bạn đã có đủ bộ đồ nghề: biết ai phụ thuộc ai, đảo được chiều phụ thuộc, biết lắp các
mảnh lại, và biết canh cho chúng không hỏng. Ba kiến trúc Clean, Hexagonal, Onion đều được xếp từ đúng những mảnh này.
Chương 8 đặt tên chung cho các mảnh đó.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Test nào cũng bật cả Spring | Chờ lâu nên ít chạy, rồi bỏ chạy | Quy tắc nghiệp vụ thì thử ở lõi, không cần Spring |
| Dùng `verify(...)` cho mọi thứ | Sửa code cho gọn thôi mà test đỏ hàng loạt | Kiểm tra kết quả. Chỉ kiểm tra lời gọi khi lời gọi chính là kết quả |
| Fake trả thẳng object đang cất | Quên lưu mà test vẫn xanh | Trả bản chép |
| Tin rằng test xanh là code đúng | Lỗi về khoá, SQL lọt ra ngoài | Mỗi loại test chỉ thấy một phần. Hỏi xem lỗi mình lo nằm ở phần nào |
| Thay PostgreSQL bằng database khác cho nhanh | Khoá và cách so chữ có dấu có thể khác, test xanh mà chạy thật thì hỏng | Dùng đúng loại database của môi trường thật, xem [ADR 002](adr/002-contract-test-qua-http.md) |
| Luật kiến trúc chưa từng thấy đỏ | Gõ nhầm một chữ là luật vô dụng | Cố tình phạm luật một lần |

## Bài tập

Bài nào sửa code thì làm xong chạy `git restore n-layer clean contract-tests`, và xoá những file bạn đã thêm.

1. **Chọn lưới.** Với mỗi lỗi sau, nói loại test nào nên bắt, và vì sao: (a) huỷ đơn đã xác nhận mà quên trả hàng; (b) câu truy vấn danh sách đơn sắp xếp ngược; (c) lỗi "hết hàng" trả về mã 500 thay vì 409; (d) một use case gọi thẳng class JPA; (e) hai người cùng mua món cuối cùng và cả hai đều được.
2. **Bắt fake nói thật.** Ở `clean/without-ddd`, viết test ở mục 3 cho `InMemoryPaymentAttemptRepository` và thấy nó fail. Khi `import`, chọn `ConcurrentModificationException` của package `usecases.gateway`, đừng chọn bản của `java.util`. Sửa bản fake cho giữ lời hứa. Chạy lại cả module `use-cases`: 35 test cũ có test nào vỡ không?
3. **Luật về đồng hồ.** `CreateOrderInteractor` lấy giờ từ `Clock` được đưa vào, nhờ vậy test chọn được giờ. Viết một luật ArchUnit cấm lõi gọi `Instant.now()`, đặt trong `ArchitectureRulesTest`. Gợi ý: `.should().callMethod(Instant.class, "now")`. Chạy bằng `./gradlew :clean:without-ddd:bootstrap:test --tests '*ArchitectureRulesTest*'`. Nhớ cố tình phạm luật để thấy nó đỏ.
4. **Lỗ hổng trong 67 test.** Trong `n-layer`, sửa `requireEditable` của `OrderService`: thay vì "khác `DRAFT` thì cấm", viết thành "là `CONFIRMED` hoặc `PAYMENT_FAILED` thì cấm". Chạy `./gradlew :n-layer:test`. Giờ sai ở đâu mà không test nào kêu? Viết thêm một contract test vào `OrderLifecycleContract` để bắt nó, rồi chạy cho cả `n-layer` và một bản Clean.

## Tự kiểm tra

1. Một bài test cho phép so sánh đơn giản mà phải bật cả database. Điều đó nói gì về code?
2. Stub và mock khác nhau ở đâu? Cái nào bắt được lỗi quên gọi `save`?
3. Vì sao `InMemoryOrderRepository` trả về bản chép chứ không trả thẳng object đang cất?
4. Cho một ví dụ lỗi mà 67 contract test pass hết, và nói loại test nào bắt được.
5. Vì sao nên cố tình phạm một luật ArchUnit vừa viết?

Đáp án: [phụ lục đáp án, chương 7](phu-luc-dap-an.md#chương-7).

## Đọc thêm

- Martin Fowler, [Test Double](https://martinfowler.com/bliki/TestDouble.html), 2006. Nửa trang, đủ năm cái tên của Meszaros.
- Martin Fowler, [Mocks Aren't Stubs](https://martinfowler.com/articles/mocksArentStubs.html), 2007. Vì sao test bằng mock dính vào cách làm, và vì sao vẫn có người chọn nó.
- Google Testing Blog, [Fake Your Way to Better Tests](https://testing.googleblog.com/2013/06/testing-on-toilet-fake-your-way-to.html), 2013. Fake cũng cần có test của riêng nó.
- Martin Fowler, [Contract Test](https://martinfowler.com/bliki/ContractTest.html), 2011. Nghĩa khác của cùng cái tên.
- Martin Fowler, [Test Pyramid](https://martinfowler.com/bliki/TestPyramid.html), 2012. Vì sao nên ít test chạy cả hệ thống.
- ArchUnit, [Why test your architecture?](https://www.archunit.org/motivation).
