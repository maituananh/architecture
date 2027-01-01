# Chương 40: Bắt đầu, hoặc cải tạo dự án cũ

## Mục tiêu

Đọc xong chương này, bạn:
- thêm được một use case vào khung dự án mẫu, từ model tới web, test đỏ trước;
- có hai danh sách để soát: ngày đầu của dự án, và khi xem code của người khác;
- tách được một phần đau của ứng dụng N-Layer ra, từng bước nhỏ, bước nào cũng chạy được;
- biết lúc nào nên dừng.

| Câu hỏi | Mục |
|---------|-----|
| Dự án mới thì bắt đầu từ đâu? | 1 |
| Cần soát những gì? | 2 |
| Dự án cũ thì cải tạo thế nào? | 3 |
| Bao giờ thì dừng? | 4 |

```mermaid
flowchart TD
    accTitle: Năm bước cải tạo phần xác nhận đơn
    B0["0. Vá lưới test"] --> B1["1. Cổng thanh toán<br>sau interface"]
    B1 --> B2["2. Xác nhận đơn<br>ra class riêng"]
    B2 --> B3["3. Database và kho<br>sau interface"]
    B3 --> B4["4. Test bằng<br>bản giả"]
```

## 1. Bắt đầu mới: thêm một use case vào khung

Thư mục [template/](../template/README.md) của repo là một khung Hexagonal đã chia sẵn: sáu module, luật kiến trúc,
PostgreSQL, và một use case mẫu là tạo và xem ghi chú (`Note`). Chép cả thư mục ra ngoài repo là chạy được, miễn máy có JDK 21
trở lên và Docker (test cũng cần Docker).

Nhớ [chương 39](39-chon-kien-truc.md) trước đã: ứng dụng chủ yếu nhập, sửa, xem thì không cần khung này.

Giờ thêm use case thứ hai: **đổi tiêu đề ghi chú**. Code trong mục này là **minh hoạ**: nó đã chạy thật trên một bản chép của
khung, nhưng không nằm trong repo, để khung giữ nguyên cho bạn tự làm.

### Bước 1: quy tắc nằm ở model

`Note` là một `record` đã tự từ chối tiêu đề rỗng ở hàm khởi tạo. Đổi tiêu đề là tạo bản mới, nên quy tắc được kiểm lại mà
không phải viết lần hai.

<!-- minh hoạ -->
```java
    /** Ghi chú mới với tiêu đề khác. Quy tắc về tiêu đề được kiểm lại ở hàm khởi tạo. */
    public Note renameTo(String newTitle) {
        return new Note(id, newTitle, body, createdAt);
    }
```

### Bước 2: cửa vào

File `RenameNoteUseCase.java`, trong package `application/port/in`:

<!-- minh hoạ -->
```java
public interface RenameNoteUseCase {

    NoteView rename(UUID id, String title);
}
```

Cửa ra thì không cần thêm: `NoteRepository` đã có `findById` và `save`.

### Bước 3: test trước, bằng bản giả

Viết `RenameNoteService` trong `application/service`, method `rename` chỉ ném `UnsupportedOperationException`. Rồi viết
`RenameNoteServiceTest` trong thư mục test cùng package, dựng như `NoteServiceTest` có sẵn, với hai test: đổi tiêu đề thì nội
dung giữ nguyên, và tiêu đề rỗng thì bị từ chối, ghi chú cũ còn nguyên.

```bash
./gradlew :application:test
```

```text
Đổi tiêu đề ghi chú > Tiêu đề rỗng thì giữ nguyên ghi chú cũ FAILED
    java.lang.AssertionError:
    Expecting actual throwable to be an instance of:
      com.example.app.domain.InvalidNoteException
    but was:
      java.lang.UnsupportedOperationException: chưa viết
...
Đổi tiêu đề ghi chú > Đổi tiêu đề thì nội dung giữ nguyên FAILED
    java.lang.UnsupportedOperationException: chưa viết
...
7 tests completed, 2 failed
```

Đỏ đúng lý do: chưa viết. Nếu đỏ vì thiếu class hay sai tên thì test chưa kiểm được gì.

### Bước 4: service

<!-- minh hoạ -->
```java
    @Override
    public NoteView rename(UUID id, String title) {
        return transaction.call(
                () -> {
                    Note note =
                            notes.findById(id).orElseThrow(() -> new NoteNotFoundException(id));
                    Note renamed = note.renameTo(title);
                    notes.save(renamed);
                    return NoteView.from(renamed);
                });
    }
```

Chạy lại `:application:test` thì xanh. Tới đây chưa đụng gì tới Spring hay database.

### Bước 5: ra tới web, và một lần quên

Thêm vào `NoteApiTest` một test: tạo ghi chú, gọi `PUT /api/notes/{id}/title`, mong nhận 200, rồi đọc lại. `NoteApiTest` lúc này
mới chỉ có `post` và `get`, còn lệnh `PUT` bạn dựng bằng `HttpRequest` như trong `post`, thay `.POST(...)` bằng `.PUT(...)`. Chạy
`./gradlew :bootstrap:test` cho đỏ.

Sau đó thêm request trong `adapter-in-web`, package `adapter/web/dto`:

<!-- minh hoạ -->
```java
public record RenameNoteRequest(@NotBlank String title) {}
```

Rồi trong `NoteController`: thêm field `renameNote` kiểu `RenameNoteUseCase`, thêm nó vào constructor, và thêm method:

<!-- minh hoạ -->
```java
    @PutMapping("/{id}/title")
    NoteView rename(@PathVariable UUID id, @Valid @RequestBody RenameNoteRequest request) {
        return renameNote.rename(id, request.title());
    }
```

Chạy `./gradlew check` ngay lúc này, **chưa khai bean**, để biết lỗi trông ra sao. Cả nhóm test API không khởi động được, và
trong báo cáo test (`bootstrap/build/reports/tests/test/index.html`) có câu:

<!-- minh hoạ -->
```text
Parameter 2 of constructor in com.example.app.adapter.web.NoteController required a bean of type
'com.example.app.application.port.in.RenameNoteUseCase' that could not be found.
```

Lõi không có `@Service`, nên Spring không tự thấy nó. Khai trong `UseCaseConfiguration`
([chương 6](06-lap-rap-va-transaction.md#1-một-chỗ-lắp-tất-cả-composition-root)):

<!-- minh hoạ -->
```java
    @Bean
    RenameNoteUseCase renameNote(NoteRepository notes, TransactionRunner transaction) {
        return new RenameNoteService(notes, transaction);
    }
```

`./gradlew check` xanh với 18 test: 15 test có sẵn, thêm hai test use case và một test API.

Đếm lại: bốn file mới (cửa vào, service, test của nó, request) và bốn file sửa (model, controller, chỗ lắp ráp, test API). Đó
là cái giá của một thao tác một dòng trong khung này. N-Layer thường cần ít file hơn;
[chương 32](32-viec-hang-ngay.md#2-thêm-một-trường-phải-mở-những-đâu) đo cho một việc khác là thêm một trường (6 file so với 15).

## 2. Hai danh sách để soát

Không phải dự án nào cũng cần mọi dòng. Bỏ dòng nào thì nên nói được vì sao.

### Ngày đầu tiên

| Làm gì | Đọc lại |
|--------|---------|
| Viết ra phần nào của ứng dụng khó, và những câu "chỉ được... khi..." | [Chương 39](39-chon-kien-truc.md) |
| Chia phần cốt lõi với phần phụ; phần phụ viết đơn giản | [Chương 10](10-domain-va-subdomain.md#2-subdomain-và-ba-loại-của-nó) |
| Lập bảng từ cùng người làm nghiệp vụ, đặt tên code theo đó | [Chương 12](12-ubiquitous-language.md) |
| Chọn chiều phụ thuộc, viết luật kiến trúc ngay commit đầu, rồi cố tình phạm một lần | [Chương 5](05-dao-chieu-phu-thuoc.md#6-ba-người-gác-cửa), [chương 7](07-kiem-thu.md#6-test-kiến-trúc) |
| Một use case đi đủ từ web tới database, có test không cần database và test qua HTTP | [Chương 7](07-kiem-thu.md#4-ba-loại-test) |
| Chọn một chỗ lắp ráp và một cách đặt transaction | [Chương 6](06-lap-rap-va-transaction.md) |
| Quyết định lỗi nghiệp vụ đi ra ngoài dưới dạng nào | [ADR 003](adr/003-dinh-dang-loi.md) |
| Thứ nào nhiều người cùng sửa thì chọn cách khoá | [Chương 21](21-nhieu-nguoi-cung-luc.md#4-chọn-khoá-nào) |
| Ghi mỗi quyết định trên vào một trang ADR | [Thư mục adr](adr/) |

### Khi xem code của người khác

| Hỏi | Đọc lại |
|-----|---------|
| Lõi có `import` thứ gì của framework hay database không? | [Chương 5](05-dao-chieu-phu-thuoc.md#8-nhìn-là-biết-đã-đảo-chiều-chưa) |
| Controller có gọi tắt xuống chỗ lưu không, và có luật nào chặn? | [Chương 5](05-dao-chieu-phu-thuoc.md#6-ba-người-gác-cửa) (lần phá 5), [chương 28](28-hexagonal.md#11-nhược-điểm) |
| Quy tắc mới nằm một chỗ, hay vừa được chép thêm một bản? | [Chương 15](15-model-biet-giu-luat.md#4-luật-nào-vào-object-luật-nào-ở-ngoài) |
| Có chỗ nào đặt thẳng trạng thái, bỏ qua method của model? | [Chương 17](17-entity-va-vong-doi.md#3-vòng-đời-là-một-phần-của-model) |
| Gọi mạng ra ngoài trong lúc đang giữ khoá không? | [Chương 23](23-application-service.md#2-một-transaction-hay-hai) |
| Hai người làm cùng lúc thì sao, có test không? | [Chương 21](21-nhieu-nguoi-cung-luc.md) |
| Gọi lại lần hai thì sao: thu hai lần, gửi hai thư? | [Chương 36](36-su-kien-va-dung-tre.md#5-ba-điều-có-thể-sai-với-một-tin-nhắn) |
| Việc ra bên ngoài (thu tiền, gửi thư) có test **đếm số lần** không? | Mục 3 dưới đây |
| Xoá một câu kiểm thì có test nào đỏ không? | [Chương 7](07-kiem-thu.md#7-lỗi-nào-test-nào-bắt) |
| Tên trong code có nằm trong bảng từ không? | [Chương 12](12-ubiquitous-language.md#4-bảy-dấu-hiệu-ngôn-ngữ-đang-hỏng) |

## 3. Cải tạo dự án cũ: N-Layer, từng bước

Dự án cũ hiếm khi được ngừng phát triển để viết lại từ đầu. Cách an toàn là đổi từng bước nhỏ, và **sau mỗi bước ứng dụng vẫn
chạy, test vẫn xanh**. Đang dở mà phải dừng thì vẫn giao được.

Mục này làm thật trên bản `n-layer`, và chỉ tách đúng chỗ đau: **xác nhận đơn**, nơi có tiền, kho và trạng thái. Đau hai
chuyện, đều thuộc câu 2 của chương 39: muốn thử việc xác nhận thì phải bật Spring và database, và service dính chặt vào một cổng
thanh toán cụ thể. Phần sản phẩm để yên.

> Code của mục này nằm trên nhánh `exp/refactor/n-layer`, tách từ tag `exp-base` (tag đánh dấu bản code mà mọi thử nghiệm của
> sách xuất phát), mỗi bước một commit. Nó **không** có trên `main`, nên các đoạn dưới ghi là minh hoạ. Mỗi commit đã được build
> lại từ đầu: 67 contract test pass cả năm lần.

### Bước 0: vá lưới trước khi cắt

Bộ 67 contract test là lưới đỡ khi cắt dán code. Câu phải hỏi: lỗi nào **lọt qua lưới**?

Thử một lỗi rất dễ mắc khi sắp xếp lại code: câu "đơn có xác nhận được không" bị dời xuống **sau** lệnh thu tiền. Khách xác
nhận lại một đơn đã xác nhận thì vẫn nhận lỗi 409, transaction vẫn rollback, database vẫn đúng. Nhưng tiền đã bị thu. Cả 78 test
đang có, gồm 67 contract test và 11 test khác, đều xanh, vì chúng chỉ nhìn mã trả về và dữ liệu.

[Chương 15](15-model-biet-giu-luat.md#bẫy-hai-lời-kiểm-trong-service-phải-ở-lại) đã gặp một bẫy cùng họ. Nên trước khi đụng
vào code, thêm một test đếm số lần thu, file `ConfirmChargesOnceTest.java` trong thư mục test của `n-layer`:

<!-- minh hoạ -->
```java
        assertThat(confirm(location).statusCode()).isEqualTo(200);
        assertThat(confirm(location).statusCode()).isEqualTo(409);

        verify(paymentClient, times(1)).charge(any(), anyLong(), any());
```

`confirm` là method phụ trong file test, mỗi lần gọi gửi một `Idempotency-Key` mới. `paymentClient` là `@MockitoSpyBean`: vẫn
là cổng giả lập thật, nhưng đếm được lời gọi. Test gọi qua HTTP, nên code bên trong
dời đi đâu nó cũng không phải sửa. Dời câu kiểm xuống sau lệnh thu tiền để xem nó bắt được không:

```bash
./gradlew :n-layer:test
```

```text
Xác nhận đơn của n-layer > Đơn đã xác nhận, xác nhận lần nữa bằng key khác thì không thu tiền thêm FAILED
    org.mockito.exceptions.verification.TooManyActualInvocations:
...
79 tests completed, 1 failed
```

Chỉ đúng test mới đỏ. Michael Feathers, trong sách *Working Effectively with Legacy Code* (2004), gọi loại test ghi lại hành vi
đang có trước khi sửa là **characterization test**.

### Bước 1: cổng thanh toán sau một interface

`OrderService` đang nhận thẳng `FakePaymentClient`. Viết luật trước:

<!-- minh hoạ -->
```java
    @ArchTest
    static final ArchRule services_do_not_use_the_fake_gateway =
            noClasses()
                    .that()
                    .resideInAPackage("..service..")
                    .should()
                    .dependOnClassesThat()
                    .haveSimpleName("FakePaymentClient")
                    .because("service chỉ cần biết cổng thanh toán làm được gì, không cần biết cổng nào");
```

Luật đỏ, báo 4 chỗ vi phạm. Rồi rút interface:

<!-- minh hoạ -->
```java
public interface PaymentGateway {

    ChargeResult charge(String idempotencyKey, long amount, String paymentToken);

    void refund(String paymentReference, long amount);
}
```

`FakePaymentClient` khai `implements PaymentGateway`, service đổi kiểu của field. 80 test xanh. Đây là
[đảo chiều phụ thuộc](05-dao-chieu-phu-thuoc.md#1-đảo-chiều-phụ-thuộc-dependency-inversion) cho **một** cổng.

### Bước 2: xác nhận đơn ra class riêng

Bước này chỉ chuyển code: `confirm` cùng `earlierResult` sang `ConfirmOrderService`, controller gọi class mới. Vài method nhỏ
dùng chung thì chép phần cần dùng vào. Không sửa logic, không đổi tên, không "tiện tay" làm đẹp. Đỏ thì biết ngay do chuyển.

Vẫn có những thứ phải quyết:

- `quantityBySku` cả hai service đều cần, nên chuyển vào `Order`;
- câu báo lỗi "không thể xác nhận đơn" bị chép sang class mới, vì method dựng nó còn được ba thao tác khác dùng;
- ba test của lớp web đỏ, vì chúng dựng riêng `OrderController` và giờ nó cần thêm một service. Thêm một `@MockitoBean` là xong.

Sau bước này `OrderService` còn 246 dòng (trước đó 330), `ConfirmOrderService` 115 dòng. 80 test xanh. Chưa có lợi gì thêm: đây
là bước dọn chỗ.

### Bước 3: database và kho sau interface

Luật trước: `ConfirmOrderService` không được dùng package `repository`. Luật đỏ, báo 10 chỗ. Rồi viết ra **đúng những gì việc
xác nhận cần**, không hơn:

<!-- minh hoạ -->
```java
public interface OrderStore {

    /** Lấy đơn và khoá nó tới hết transaction. */
    Optional<Order> findForUpdate(String orderNumber);

    /** Lưu ngay, để version trả về là version mới. */
    Order save(Order order);
}
```

Tương tự có `PaymentAttemptStore` và `StockReservations`:

<!-- minh hoạ -->
```java
public interface PaymentAttemptStore {

    Optional<PaymentAttempt> findByKey(String idempotencyKey);

    /** Thêm mới. Key đã có thì phải báo lỗi, không được ghi đè. */
    void add(PaymentAttempt attempt);
}

public interface StockReservations {

    /** Giữ hàng cho cả đơn, hoặc không giữ gì nếu có một sản phẩm không đủ. */
    void reserve(Map<String, Long> quantityBySku);

    void release(Map<String, Long> quantityBySku);
}
```

 Cả ba interface nằm ở
`service`, cạnh nơi dùng chúng. Hai class nhỏ trong `repository` hiện thực hai interface đầu bằng Spring Data, nên `repository`
giờ phụ thuộc ngược lên `service`: đảo chiều phụ thuộc, như bước 1. `InventoryService` khai thêm `implements StockReservations`.
81 test xanh.

`OrderJpaRepository` có hàng chục method thừa hưởng, `OrderStore` chỉ có hai, nên bản giả chỉ phải viết hai method.

### Bước 4: test không cần Spring

Đây là chỗ thu lại công:

<!-- minh hoạ -->
```java
    @Test
    @DisplayName("Đơn đã xác nhận, xác nhận lần nữa bằng key khác thì không thu tiền thêm")
    void confirmedOrderIsNotChargedAgain() {
        service.confirm("ORD-00000001", "key-1", "tok_ok");

        assertThatThrownBy(() -> service.confirm("ORD-00000001", "key-2", "tok_ok"))
                .isInstanceOf(BusinessException.class);

        assertThat(gateway.charges).isEqualTo(1);
    }
```

Test này nằm trong `ConfirmOrderServiceTest.java`, thư mục test, package `service`. `service` được `new` với bốn bản giả
trong bộ nhớ, mỗi bản cho một interface: `OrderStore`, `PaymentAttemptStore`, `StockReservations`, `PaymentGateway`. File còn
một test thứ hai, cho trường hợp thẻ bị từ chối. Dời câu kiểm xuống sau lệnh thu tiền lần nữa thì cả test này và test qua
HTTP cùng đỏ, 83 test, 2 fail. Khác nhau ở thời gian: hai test trong `ConfirmOrderServiceTest` chạy hết khoảng 0,013 giây, còn một test qua HTTP tốn gần
10 giây, phần lớn là bật Spring (đo một lần trên máy người viết).

Bản giả không thay được test qua HTTP: nó không rollback và không khoá. 67 contract test vẫn phải giữ.

Và có một chỗ lộ ra chuyện chưa làm xong. `OrderResponse` đọc `version` thành kiểu `long`, để `null` thì ném
`NullPointerException`, nên test phải tự đặt:

<!-- minh hoạ -->
```java
        // version do Hibernate đặt, không có setter. Đây là cái giá khi model vẫn là entity JPA.
        ReflectionTestUtils.setField(order, "version", 0L);
```

### Năm bước cộng lại

| Bước | File đụng tới | Dòng thêm, bớt | Test |
|------|---------------|----------------|------|
| 0. Vá lưới | 1 | +94 | 79 |
| 1. Cổng thanh toán | 4 | +25, -4 | 80 |
| 2. Tách class | 5 | +138, -88 | 80 |
| 3. Ba interface | 8 | +118, -19 | 81 |
| 4. Test bằng bản giả | 1 | +117 | 83 |

Xem lại được từng bước, kể cả phần dựng của hai file test mà các đoạn trên đã lược:

<!-- minh hoạ -->
```bash
git log -p --reverse exp-base..origin/exp/refactor/n-layer
```

Nhánh và tag đó có sẵn khi bạn clone repo. `origin/` là tên Git đặt cho nhánh lấy từ repo công khai về.

## 4. Bao giờ thì dừng

Ở bản `n-layer` này, người viết dừng sau bước 4. Lý do: cái đau ban đầu đã hết, tức là thử được việc xác nhận đơn trong khoảng một
phần trăm giây, và đổi được cổng thanh toán. Đây là **nhận định của người viết**.

Còn lại những thứ trông "chưa sạch":

| Còn lại | Khi nào mới đáng làm |
|---------|----------------------|
| `Order` vẫn là entity JPA, test phải thò tay vào `version` | Khi quy tắc của đơn nhiều lên, hoặc cần đổi cách lưu ([chương 26](26-clean.md)) |
| Quy tắc trạng thái vẫn nằm trong service, `ship`, `cancel` cũng vậy | Nên là lần cải tạo kế tiếp, đừng đợi tới khi quên: đơn có vòng đời mà chuyển sai là mất tiền, tức câu 3 của chương 39. Lần này chỉ chữa câu 2 ([chương 15](15-model-biet-giu-luat.md#2-năm-bước-chuyển-mỗi-bước-vẫn-chạy-được)) |
| `cancel` vẫn gọi thẳng `InventoryService` | Khi việc huỷ cần test riêng |
| Vẫn gọi cổng thanh toán trong lúc đang giữ khoá ([ADR 006](adr/006-khoa-va-idempotency.md) chọn vậy) | Khi cổng chậm và nhiều người mua ([chương 23](23-application-service.md#2-một-transaction-hay-hai)) |
| Phần sản phẩm y nguyên | Có thể không bao giờ |

Hai điều nên làm khi dừng:

- **Đừng dừng giữa một bước.** Một quy tắc đang nằm ở hai chỗ (câu báo lỗi chép sang ở bước 2 thì không tính: nó chỉ là lời văn, sửa lệch thì khách đọc hai câu khác nhau chứ không đơn nào bị xử sai), hay một class
  chuyển dở, tệ hơn cả trước khi cải tạo. Mỗi bước
  một commit xanh là để lúc nào cũng có chỗ dừng.
- **Ghi lại chỗ dừng.** Lúc này ứng dụng có hai cách viết cạnh nhau: xác nhận đơn đi qua interface, các thao tác khác gọi thẳng
  repository. Điều đó ổn, miễn là một trang ADR nói vì sao, để người sau không tưởng là làm dở. Vài dòng là đủ:

<!-- minh hoạ -->
```text
Bối cảnh: xác nhận đơn cần test nhanh và cổng thanh toán phải đổi được.
Quyết định: chỉ việc này đi qua interface; các thao tác khác giữ N-Layer.
Xem lại khi: việc khác cũng cần test không có database.
```

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Viết lại cả ứng dụng trên một nhánh dài | Nhiều tháng không giao được gì, lúc ghép thì xung đột | Bước nhỏ, mỗi bước vào nhánh chính |
| Vừa chuyển code vừa sửa hành vi | Test đỏ không biết do đâu | Một commit chỉ chuyển, commit khác mới sửa |
| Tin bộ test cũ mà không thử phá | Lỗi lọt đúng chỗ vừa cắt | Phá thử đúng đoạn sắp sửa, xem test nào đỏ |
| Viết luật kiến trúc sau khi code đã đúng, không thấy nó đỏ | Luật viết sai vẫn xanh | Viết luật trước, thấy đỏ |
| Rút interface giống hệt repository cũ | Bản giả phải viết hàng chục method | Interface chỉ gồm thứ use case cần |
| Cải tạo cả phần không đau | Tốn công, thêm file, không ai được lợi | Chọn theo chỗ đau |

## Bài tập

1. **Thêm một use case.** Chép `template/` ra ngoài, thêm "xoá ghi chú" theo năm bước ở mục 1. Lần này cửa ra có đủ chưa?
2. **Một commit, một việc.** Ở bước 2, đồng nghiệp muốn tiện tay sửa lại câu báo lỗi cho hay hơn. Bạn trả lời gì?
3. **Vá lưới cho việc huỷ.** Bạn sắp tách `cancel` như đã làm với `confirm`. Huỷ đơn đã xác nhận có hoàn tiền. Bạn viết test
   đếm gì trước?
4. **Thấy đỏ.** Một người viết luật `services_do_not_use_the_fake_gateway` **sau** khi đã rút interface, chạy thấy xanh và
   commit. Vì sao chưa đủ, và làm gì cho đủ?

## Tự kiểm tra

1. Vì sao bỏ quên khai bean trong khung mẫu thì ứng dụng không khởi động?
2. Characterization test khác test viết cho chức năng mới ở chỗ nào?
3. Vì sao test đếm số lần thu tiền gọi qua HTTP, không gọi thẳng service?
4. Bản giả không kiểm được hai điều gì mà test với database thật kiểm được?
5. Vì sao "mỗi bước một commit xanh" quan trọng hơn "đích đến thật đẹp"?

Đáp án: [phụ lục đáp án, chương 40](phu-luc-dap-an.md#chương-40).

## Đọc thêm

- [template/README.md](../template/README.md): đổi tên package, xoá phần mẫu.
- [Chương 15](15-model-biet-giu-luat.md): một kiểu cải tạo khác, đưa quy tắc vào model mà không đổi kiến trúc.
- [Chương 37](37-ranh-gioi-ben-ngoai.md#3-tách-ra-xa-hơn): khi phần đã tách cần ra khỏi ứng dụng.
- Michael Feathers, *Working Effectively with Legacy Code* (Prentice Hall, 2004): cả cuốn nói về sửa code không có test. Sách
  này chỉ mượn tên gọi characterization test, người viết chưa đọc lại để đối chiếu.
