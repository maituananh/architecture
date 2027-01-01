# Chương 18: Invariant: điều luôn phải đúng

## Mục tiêu

Đọc xong chương này, bạn:
- nói được một quy tắc có phải invariant không, ai giữ nó, và sai năm phút thì sao;
- phân loại được cả mười bốn quy tắc của bài toán;
- chọn được cách giữ đủ mạnh cho một quy tắc;
- biết vì sao web đã kiểm mà model vẫn kiểm;
- viết được test cho một invariant.

Chương này dài hơn các chương khác, vì chương 19 dựng cả khái niệm *aggregate* (nhóm object phải đúng cùng nhau) trên nó.

Trong tên test của repo có các mã như `D9`: đó là số thứ tự tình huống trong tài liệu dự án. Mã `R` là quy tắc ở chương 2.

| Câu hỏi | Mục |
|---------|-----|
| Invariant là gì? | 1 |
| Mười bốn quy tắc, cái nào là invariant? | 2 |
| Tìm nó thế nào, thế nào là invariant giả? | 3 |
| Có những cách giữ nào? | 4 |
| Kiểm trước hay đổi trước? | 5 |
| Validation khác invariant ở đâu? | 6 |
| Vi phạm thì ném lỗi hay trả kết quả? | 7 |
| Dữ liệu cũ vi phạm luật mới thì sao? | 8 |
| Luật phải nhìn nhiều bản ghi đặt đâu? | 9 |
| Test thế nào? | 10 |

## 1. Invariant
<!-- khái niệm: Invariant -->

### Chuyện hỏng

An xác nhận đơn 2 áo, trả 400.000 đồng. Chiều hôm đó nhân viên mở đơn và thêm 1 quần, vì An gọi điện nhờ. Kho chỉ giữ 2 áo,
tiền chỉ thu 400.000, mà đơn ghi 750.000. Giống ký hợp đồng xong rồi viết thêm một dòng vào đó.

Không ai định phá. Chỉ là đường "thêm dòng" mới viết không biết luật "đơn đã xác nhận thì không sửa".

### Vì sao nó ra đời

Một hệ thống có nhiều đường cùng chạm vào một thứ: màn hình, API, công việc chạy đêm, người viết mới. Luật nào phụ thuộc vào
việc *mọi đường đều nhớ* thì sớm muộn cũng có đường quên. Gọi tên luật "phải luôn đúng" ra là bước đầu để đặt nó vào chỗ không
quên được.

### Nó là gì

**Invariant là một điều phải đúng mỗi khi một thao tác làm xong, bất kể ai gọi.**

"Luôn" không có nghĩa là ở từng dòng code. Ví dụ nhỏ nhất, mượn của Vaughn Vernon: `c` luôn bằng `a + b`. Khi đổi `a`, có một khoảnh khắc giữa hai
dòng lệnh `c` còn cũ. Không sao, miễn là ra khỏi thao tác thì nó đúng lại. Trong đơn hàng, ví dụ thật là "tổng bằng tổng các
dòng".

```mermaid
flowchart LR
    accTitle: Invariant đúng trước và sau thao tác, được phép tạm sai ở giữa
    A["<b>Đúng</b><br/>trước thao tác"] --> B["Đang làm<br/>có thể tạm sai"] --> C["<b>Đúng</b><br/>sau thao tác"]
    B -.->|"vi phạm"| D["Từ chối,<br/>giữ nguyên như cũ"]
    classDef a fill:#d9efdc,stroke:#2f7d4f
    classDef r fill:#f9c6d3,stroke:#b5476a
    class A,C a
    class D r
```

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| **Validation** (mục 6) | Kiểm *dữ liệu gửi vào* có đúng dạng không. Invariant nói về *trạng thái của model* |
| Điều kiện chỉ xét lúc làm | "Không thêm hàng ngừng bán" đúng lúc thêm. Ngừng bán sau đó thì dòng cũ vẫn hợp lệ |
| Chính sách thay đổi theo đợt | Invariant nói trạng thái nào là **sai**. Chính sách như "đơn trên một triệu được giảm giá" chọn **tính bao nhiêu** giữa các trạng thái đều đúng; chương 35 |

### Trước và sau

**Trước,** `n-layer`: giới hạn 10.000 là một câu `if` trong service.

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
        if (newQuantity > MAX_QUANTITY_PER_LINE) {
            throw new BusinessException(
```

**Sau,** `clean/with-ddd`: luật nằm trên đường duy nhất để thêm dòng.

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    public void addLine(ProductSnapshot product, Quantity quantity) {
        ensureEditable();
        int index = indexOf(product.sku());
        if (index < 0) {
            requireWithinLimit(quantity);
            lines.add(
                    new OrderLine(product.sku(), product.name(), product.unitPrice(), quantity));
        } else {
            OrderLine existing = lines.get(index);
            Quantity total = existing.quantity().add(quantity);
            requireWithinLimit(total);
            lines.set(index, existing.withQuantity(total));
        }
    }
```

### Thử phá

Tác giả sửa tạm cho giới hạn không còn chặn gì, rồi chạy `./gradlew -p clean/with-ddd test --continue`:

```text
Aggregate Order > D9, R4: Cộng dồn quá 10.000 thì bị chặn và đơn giữ nguyên FAILED
API của clean/with-ddd > Đơn nháp > O10: Cộng dồn vượt 10.000 thì bị từ chối và đơn không đổi FAILED
```

Đáng xem hơn là khách nhận được gì. Ràng buộc của database vẫn chặn được dòng 10.001 cái, nhưng câu trả lời là:

```json
{"detail":"Dữ liệu vừa bị người khác thay đổi. Hãy tải lại rồi thử lại.","status":409,"title":"Conflict","type":"about:blank","code":"CONCURRENT_MODIFICATION"}
```

Sai hoàn toàn nguyên nhân. Khách tải lại, thử lại, và nhận đúng câu đó mãi. Lý do: hai class
[`JpaOrderGateway`](../clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/persistence/ordering/JpaOrderGateway.java)
và [`SpringTransactionRunner`](../clean/with-ddd/bootstrap/src/main/java/com/example/shop/bootstrap/SpringTransactionRunner.java)
đổi mọi `DataIntegrityViolationException` thành lỗi tranh chấp. **Lưới cuối giữ được dữ liệu, không giữ được lời giải thích.**

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| `if` trong từng service, như `without-ddd` | Thêm một đường code mới sửa đơn thì đường đó phải tự nhớ kiểm |
| Chỉ dùng ràng buộc của database | Giữ được dữ liệu nhưng báo sai nguyên nhân, và không phải luật nào cũng viết được thành ràng buộc |
| Chỉ kiểm ở web | Đường không qua web thì không được chặn |

Repo chọn đặt luật trong method của model, và để database làm lưới cuối.

### Được gì, mất gì

| Được | Ví dụ |
|------|-------|
| Đường mới không quên được luật | Thêm dòng từ đâu cũng qua `Order.addLine` |
| Đọc một class là biết luật của nó | `Order`, `StockItem` |
| Kiểm được bằng test nhỏ, không database | Test `D9` ở trên |

| Mất | Ví dụ |
|-----|-------|
| Muốn đổi gì cũng phải qua method | Không còn sửa thẳng trường cho nhanh |
| Phải nạp đủ dữ liệu để kiểm | Thêm một dòng phải đọc cả đơn |
| Luật khó đổi khi dữ liệu cũ đã tồn tại | Mục 8 |

### Khi nào dùng, khi nào thừa

**Dùng khi** sai dù chỉ một lúc cũng gây thiệt hại: tiền, tồn kho, hợp đồng.

**Thừa khi** sai tạm vài phút không sao, như số lượt xem hay điểm xếp hạng. Những thứ đó sửa sau bằng một việc chạy nền cũng
được.

## 2. Phân loại mười bốn quy tắc

Không phải quy tắc nghiệp vụ nào cũng là invariant. Xếp các quy tắc của chương 2:

| Quy tắc | Invariant? | Ai giữ trong `clean/with-ddd` |
|---------|------------|-------------------------------|
| R4, phần "từ 1 trở lên" | Có, của một giá trị | `Quantity` |
| R4 "tối đa 10.000 khi cộng dồn", R7, R8 | Có, của đơn và các dòng | `Order` |
| R9: đang giữ không âm, không vượt tồn | Có, của một mặt hàng | `StockItem` |
| R1, R2, R3: khi nào được đổi trạng thái, được sửa | Có, theo nghĩa rộng; có người tách riêng thành "luật chuyển trạng thái" | `Order` |
| R10: giữ cả đơn hoặc không giữ gì | Có, trải trên nhiều mặt hàng | Use case cùng transaction |
| R13: mã hàng không trùng | Có, trải trên mọi bản ghi | Khoá chính của database (mục 9) |
| R5: không thêm hàng ngừng bán | **Không**: chỉ xét lúc thêm | `Product.ensureAvailable`, gọi qua vùng kho |
| R6: giá là giá lúc thêm | **Không**: cách lấy giá lúc thêm | `Order.addLine` chép giá từ `ProductSnapshot` vào dòng |
| R11, R12, R14: thẻ bị từ chối, gửi lại yêu cầu, hoàn tiền trước khi huỷ | **Không hẳn**: là cách một quy trình phải chạy | Use case cùng transaction |

Ba chỗ đáng tranh luận, không có đáp án duy nhất:

- **R1** (đơn phải có dòng mới xác nhận) là điều kiện của một mũi tên. Cũng có thể phát biểu thành invariant: "đơn đã xác nhận
  luôn có ít nhất một dòng". Hai cách nói cho cùng một đoạn code, vì đơn đã xác nhận thì không xoá dòng được.
- **R10** (giữ cả đơn hoặc không giữ gì) trải trên nhiều `StockItem`. Không object nào giữ được một mình; repo dựa vào
  transaction.
- **R8** (tổng đúng) ở bản này không cần canh, vì tổng được *tính ra* mỗi lần hỏi (mục 4).

## 3. Tìm invariant, và invariant giả

Nghe người làm nghiệp vụ nói, để ý các chữ **luôn**, **không bao giờ**, **tối đa**, **ít nhất**, **chỉ khi**. Rồi hỏi một câu:

> "Nếu điều này sai trong năm phút rồi mới được sửa, có sao không?"

"Có, khách bị trừ tiền hai lần" thì luật đó phải giữ ngay, trong cùng transaction. "Không, cuối ngày đối soát là được" thì có
thể sửa sau, và không đáng khoá cả hệ thống để giữ. Vernon dùng chữ invariant cho loại đầu: phải nhất quán ngay, tức
dữ liệu khớp với luật ngay khi thao tác xong.

**Invariant giả** là quan hệ trong dữ liệu bị tưởng là luật. "Một sản phẩm *có* nhiều đơn" đúng là sự thật, nhưng không có gì
để giữ: không có thao tác nào làm nó sai. Coi nó là luật thì dễ dẫn tới một class `Product` ôm danh sách đơn, mỗi đơn mới phải
khoá sản phẩm, và hai khách mua cùng một áo phải xếp hàng. Chương 19 sẽ quay lại chỗ này.

## 4. Sáu cách giữ một invariant

```mermaid
flowchart TD
    accTitle: Sáu cách giữ một luật, từ yếu nhất tới lưới cuối cùng
    A["1. Ghi chú"] --> B["2. if trong service"] --> C["3. method của object"]
    C --> D["4. kiểu không tạo được<br/>giá trị sai"] --> E["5. tính ra,<br/>không lưu"] --> F["6. ràng buộc database"]
    classDef y fill:#f9c6d3,stroke:#b5476a
    classDef m fill:#d9efdc,stroke:#2f7d4f
    class A,B y
    class C,D,E,F m
```

**1. Ghi chú.** `restore` chỉ dành cho repository, và thứ duy nhất nói điều đó là một dòng chữ:

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    /** Dựng lại đơn đã lưu, đúng như lúc lưu. Chỉ dành cho repository. */
```

Compiler không đọc nó. Ai gọi `restore` để tạo đơn mới vẫn compile được.

**2. `if` trong service.** Đoạn `n-layer` ở mục 1. Chặn được người đi qua service, không chặn được đường khác.

**3. Method của object.** `Order.addLine` ở mục 1. Mọi đường thêm dòng vào một đơn đang có đều qua đây. Để lọt: cửa nạp lại
`restore`, và người sửa chính class đó.

**4. Kiểu không tạo được giá trị sai.**

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Quantity.java -->
```java
    public Quantity {
        if (value < 1) {
            throw new InvalidValueException("Số lượng phải từ 1 trở lên.");
        }
    }
```

Method nào nhận `Quantity` cũng khỏi kiểm lại. Để lọt: chỗ vẫn truyền `long` trơn.

**5. Tính ra thay vì lưu.** Mạnh nhất trong code: con số sai không có chỗ nào để nằm.

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java -->
```java
    public Money total() {
        return lines.stream().map(OrderLine::lineTotal).reduce(Money.ZERO, Money::add);
    }
```

Không có trường `total` thì không có chuyện tổng lệch với các dòng. Cái giá: tính lại mỗi lần hỏi. (Bảng `orders` vẫn có cột
`total` cho màn hình danh sách đọc nhanh; model không đọc lại nó.)

**6. Ràng buộc database.** Lưới cuối, bắt cả người sửa dữ liệu bằng tay:

<!-- trích: clean/with-ddd/interface-adapters/src/main/resources/db/migration/V1__init.sql -->
```sql
    quantity     integer      not null check (quantity between 1 and 10000),
```

Tác giả dựng một database tạm (một container PostgreSQL, nạp file migration đó, chèn sẵn đơn `ORD-1`) rồi chèn thẳng một
dòng số lượng 0:

```bash
psql -c "insert into ordering.order_lines (order_number, sku, product_name, unit_price, quantity)
         values ('ORD-1', 'AO-THUN', 'Áo thun', 200000, 0)"
```

```text
ERROR:  new row for relation "order_lines" violates check constraint "order_lines_quantity_check"
DETAIL:  Failing row contains (1, ORD-1, AO-THUN, Áo thun, 200000, 0).
```

Chặn rộng nhất về dữ liệu, yếu nhất về lời giải thích, như mục 1 đã cho thấy. Và không phải luật nào cũng viết được thành
ràng buộc: file migration của repo không chặn được việc chèn thêm dòng vào đơn đã xác nhận.

Các cách **không thay nhau**: repo dùng cách 3 hoặc 4 để nói lý do cho đúng, và cách 6 đỡ thêm đường sửa thẳng database cho
những luật như số lượng và tồn kho. Riêng mã trùng thì chỉ có cách 6 giữ được (mục 9).

## 5. Kiểm trước, đổi sau

Khi một thao tác bị từ chối, object phải **còn nguyên như trước**. Cách giữ: tính giá trị mới, kiểm, rồi mới gán.

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java -->
```java
    private void change(long newOnHand, long newReserved) {
        if (newReserved < 0 || newReserved > newOnHand) {
            throw new IllegalStateException(
                    "Tồn kho %s không hợp lệ: tồn %d, giữ %d."
                            .formatted(sku, newOnHand, newReserved));
        }
        onHand = newOnHand;
        reserved = newReserved;
    }
```

`Order.addLine` làm y vậy: cộng số lượng cũ với số mới ra một biến riêng, kiểm, rồi mới thay dòng.

Tác giả thử hai lần phá trên đoạn `change` này, và **mọi test vẫn xanh cả hai lần**:

| Sửa tạm | Kết quả |
|---------|---------|
| Gán trước, kiểm sau | Không test nào đỏ |
| Bỏ hẳn câu `if` | Không test nào đỏ |

Vì sao? `reserve` tự kiểm số khả dụng trước khi gọi `change`, nên đường hay dùng không bao giờ chạm tới lưới này. Còn
`release` và `deduct` quá tay thì không test nào thử. Một luật không có test là một luật ai đó xoá được mà không biết. Bài tập 2
viết test còn thiếu.

## 6. Validation khác Invariant
<!-- khái niệm: Validation và Invariant -->

### Chuyện hỏng

Người viết thấy web đã có `@Min(1)`, nên xoá kiểm tra trong `Quantity` cho đỡ trùng. Tuần sau có thêm job nhập đơn từ file
Excel. Job không đi qua web, và số lượng -3 vào thẳng model.

Làm ngược lại cũng hỏng: chỉ kiểm trong model thì người dùng nhận từng lỗi một, không biết trường nào.

### Vì sao nó ra đời

Hai việc trả lời hai người khác nhau. Người gửi dữ liệu cần biết *sửa chỗ nào*. Hệ thống cần chắc *không có gì sai lọt vào*.

### Nó là gì

**Validation kiểm dữ liệu gửi vào ở cửa, để báo lỗi cho rõ. Invariant được model giữ, để không đường nào làm nó sai.**

Sân bay có quầy làm thủ tục nhắc bạn hộ chiếu hết hạn, và có cửa hải quan không cho bạn qua. Bỏ quầy thì xếp hàng xong mới
biết. Bỏ hải quan thì ai lẻn qua quầy là đi được.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| "Kiểm hai lần là lặp code" | Cùng con số, khác việc và khác người nghe |
| Kiểm quyền | "Ai được làm" là chuyện khác; repo này không làm phần đăng nhập |

### Trước và sau

**Trước,** `n-layer`: chỉ có annotation ở request; sau cửa web không còn gì kiểm số lượng từng lần gửi.

**Sau,** `clean/with-ddd`: annotation ở web, và `Quantity` trong model.

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/web/dto/AddLineRequest.java -->
```java
        @NotNull @Min(1) Integer quantity) {}
```

### Thử phá

Xoá `@Min(1)` trên, chạy toàn bộ test: **xanh hết**, kể cả contract test gửi số lượng 0 và -1 và chờ
`400 VALIDATION_FAILED`. `Quantity` đỡ được, và lỗi của nó được đổi thành đúng mã đó:

<!-- trích: clean/with-ddd/interface-adapters/src/main/java/com/example/shop/adapters/web/ApiExceptionHandler.java -->
```java
    @ExceptionHandler(InvalidValueException.class)
    public ProblemDetail handleInvalidValue(InvalidValueException e) {
        return problem(ErrorCode.VALIDATION_FAILED, e.getMessage());
    }
```

Đặt cạnh chương 16 (bỏ kiểm trong `Quantity`, contract test vẫn xanh nhờ web), ta thấy hai lớp che cho nhau. Bốn lớp chặn của
repo, mỗi lớp một kiểu sai:

| Làm sai thế nào | Ai chặn | Người gây ra thấy gì |
|-----------------|---------|----------------------|
| Gửi số lượng -1 qua API | Web | `400 VALIDATION_FAILED` |
| Gọi `new Quantity(-1)` trong code | `Quantity` | `InvalidValueException` |
| Cộng dồn quá 10.000 | `Order` | `QuantityLimitExceededException`, đơn không đổi |
| Chèn số lượng 0 thẳng vào bảng | Database | `violates check constraint` |

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| Chỉ kiểm ở web | Gọi use case từ chỗ khác thì dữ liệu sai đi thẳng vào |
| Chỉ kiểm trong model | Lỗi chỉ hiện sau khi đã vào tới lõi, và mỗi lần báo một lỗi |

Repo chọn kiểm ở cả hai nơi.

### Được gì, mất gì

- **Được:** lỗi rõ cho người dùng, và không đường nào lọt.
- **Mất:** một con số viết hai nơi; đổi luật phải nhớ đổi cả hai.

### Khi nào dùng, khi nào thừa

**Dùng cả hai khi** dữ liệu từ ngoài vào và luật đáng giữ.

**Chỉ validation là đủ khi** luật thuộc riêng màn hình, như "tìm kiếm ít nhất 2 ký tự".

## 7. Ném exception hay trả kết quả?

Khi luật bị vi phạm, model báo bằng cách nào? Có hai trường phái.

| | Ném exception | Trả một object kết quả |
|--|---------------|------------------------|
| Hợp khi | Gặp chuyện này là bất thường | Gặp chuyện này là bình thường, người gọi phải xử lý |
| Được | Không ai lỡ bỏ qua; code đường chính gọn | Compiler buộc xét đủ trường hợp; trả được nhiều lỗi |
| Mất | Luồng nhảy, khó thấy method ném gì | Mọi lớp ở giữa phải chuyền kết quả đi |

Vladimir Khorikov chia theo nguồn: vi phạm invariant là chuyện bất thường nên ném, còn dữ liệu người dùng nhập sai thì trả kết
quả. Tài liệu kiến trúc microservices của Microsoft chấp nhận cả hai, và giới thiệu mẫu *notification* để gom nhiều lỗi.

("Notification" là gom mọi lỗi vào một object rồi trả một lần.) Repo không tách theo nguồn như Khorikov: dữ liệu nhập sai thì
web đã gom và trả theo từng trường trước; exception của `Quantity` chỉ là lớp đỡ phía sau.

Repo ném exception cho mọi vi phạm luật, và **trả kết quả** đúng một chỗ: thẻ bị từ chối. Lý do đã nói ở chương 3: đơn phải
được lưu thành `PAYMENT_FAILED`, mà exception thì làm transaction rollback.

## 8. Dữ liệu cũ vi phạm luật mới

Ngày mai cửa hàng siết: mỗi dòng tối đa 100. Trong bảng đã có đơn 5.000 cái. Đọc đơn đó lên thì sao?

Repo có cả hai lựa chọn:

| | `Order.restore` | `StockItem.restore` |
|--|-----------------|---------------------|
| Kiểm lại khi nạp | Không | Có, qua `change()` |
| Dữ liệu cũ vi phạm | Mở được; chỉ thao tác kiểm luật mới đó bị chặn | Không mở được |
| Hợp với | Hồ sơ lịch sử: đơn đã ký thì giữ nguyên | Số liệu đang sống: sai thì phải biết ngay |

Cẩn thận với cột `Order`: "mở được" không có nghĩa là "bị đóng băng". Giới hạn chỉ được kiểm trong `addLine`, nên siết còn
100 thì đơn nháp 5.000 cái vẫn **xác nhận và thu tiền được**; chỉ việc thêm đúng mặt hàng đó bị chặn.

Dù chọn gì, việc phải làm **trước** khi siết luật là đếm xem bao nhiêu dòng cũ vi phạm, rồi quyết: sửa dữ liệu, hay cho luật
mới chỉ áp cho đơn mới. Khorikov đi xa hơn: tách hẳn một class cho luật mới, chạy hai bộ luật song song trong thời gian chuyển
tiếp.

## 9. Luật phải nhìn nhiều bản ghi

"Mã hàng không trùng" không object `Product` nào tự kiểm được: nó không thấy các sản phẩm khác. Ba cách, không cách nào trọn:

| Cách | Được | Mất |
|------|------|-----|
| Nạp mọi sản phẩm vào model rồi kiểm | Luật nằm trong model | Không chạy nổi khi dữ liệu lớn |
| Hỏi "đã có mã này chưa" rồi mới lưu | Đọc code thấy luật | Hai request chen nhau cùng qua được |
| Để khoá chính của database chặn | Đúng cả khi chạy đua | Luật nằm ngoài model |

`n-layer` chọn cách ba và ghi lý do ngay tại chỗ:

<!-- trích: n-layer/src/main/java/com/example/shop/service/ProductService.java -->
```java
        } catch (DataIntegrityViolationException e) {
            // Dữ liệu đã validate, nên ở đây chỉ có thể là trùng khoá chính. Để database bắt trùng
            // chắc chắn hơn hỏi "đã có chưa" rồi mới lưu: giữa hai bước đó, một request khác có
            // thể chen vào tạo cùng SKU.
```

Cái phải trả là câu "chỉ có thể là trùng khoá chính". Thêm một ràng buộc nữa vào bảng là câu đó thành sai, và khách lại nhận
lời giải thích lạc đề như ở mục 1.

## 10. Test một invariant

Ba thói quen:

- **Đặt tên bằng chính câu luật,** kèm mã: `D9, R4: Cộng dồn quá 10.000 thì bị chặn và đơn giữ nguyên`.
- **Thử ở biên:** đúng 10.000 phải được (contract test `O10` thử), 10.001 phải bị chặn.
- **Kiểm cả hai việc:** bị từ chối, *và* object không đổi.

<!-- trích: clean/with-ddd/entities/src/test/java/com/example/shop/ordering/domain/OrderTest.java -->
```java
    void limitsQuantityPerLine() {
        order.addLine(shirt, new Quantity(9_999));

        assertThatThrownBy(() -> order.addLine(shirt, new Quantity(2)))
                .isInstanceOf(QuantityLimitExceededException.class);
        assertThat(order.lines().getFirst().quantity()).isEqualTo(new Quantity(9_999));
    }
```

Dòng `assertThat` cuối là thứ bắt được lỗi "gán trước, kiểm sau". `StockItem` cũng có test kiểu này cho `reserve`, nhưng không
có test nào đi tới được câu `if` trong `change()`, tức qua `release` hay `deduct`.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Tin vào ghi chú | Đường mới đi thẳng qua | Đưa luật vào method hoặc kiểu |
| Gán trước, kiểm sau | Bị từ chối mà dữ liệu đã đổi | Tính, kiểm, rồi gán |
| Bỏ kiểm trong model vì web đã kiểm | Job, import, test lọt dữ liệu sai | Giữ cả hai |
| Lưu thứ tính ra được | Hai con số lệch nhau | Tính khi cần |
| Chỉ dựa vào database | Lỗi trả về sai nguyên nhân | Model chặn trước, database làm lưới |
| Biến mọi quan hệ thành luật | Khoá rộng, hệ thống chậm | Hỏi "sai năm phút có sao không?" |

## Bài tập

1. **Phân loại.** Mỗi câu sau là invariant, điều kiện lúc làm, chính sách, hay không phải luật? (a) "Một phòng không bao giờ
   có hai khách cùng đêm." (b) "Chỉ đặt được phòng đang mở bán." (c) "Đặt trước 30 ngày được giảm 10%." (d) "Khách có nhiều
   lượt đặt." (e) "Tiền cọc không vượt quá tiền phòng."
2. **Test còn thiếu.** Viết test cho `StockItem` sao cho nó đỏ khi ai đó bỏ câu `if` trong `change()`, và cả khi gán trước
   kiểm sau.
3. **Luật mới.** Mỗi đơn tối đa 20 dòng. Đặt ở đâu trong `clean/with-ddd`? Viết luật và test.
4. **Lời giải thích sai.** Ở mục 1, vì sao vượt 10.000 lại thành "Dữ liệu vừa bị người khác thay đổi"? Sửa thế nào?

## Tự kiểm tra

1. "Luôn đúng" là đúng ở lúc nào?
2. Vì sao "không thêm hàng ngừng bán" không phải invariant của đơn?
3. Cách giữ nào làm cho con số sai không có chỗ để nằm?
4. Xoá `@Min(1)` mà test vẫn xanh, vậy có nên xoá không?
5. Vì sao thẻ bị từ chối được trả về thay vì ném?

Đáp án: [phụ lục đáp án, chương 18](phu-luc-dap-an.md#chương-18).

## Đọc thêm

- Cùng chỗ này ở ba bản `with-ddd`: `Order` ([Clean](../clean/with-ddd/entities/src/main/java/com/example/shop/ordering/domain/Order.java), [Hexagonal](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/ordering/domain/Order.java), [Onion](../onion/with-ddd/domain-model/src/main/java/com/example/shop/ordering/domain/Order.java)); `Quantity` ([Clean](../clean/with-ddd/entities/src/main/java/com/example/shop/sharedkernel/Quantity.java), [Hexagonal](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/sharedkernel/Quantity.java), [Onion](../onion/with-ddd/domain-model/src/main/java/com/example/shop/sharedkernel/Quantity.java)).
- Vladimir Khorikov, [Always-Valid Domain Model](https://enterprisecraftsmanship.com/posts/always-valid-domain-model/), 2021.
- Microsoft, [Designing validations in the domain model layer](https://learn.microsoft.com/en-us/dotnet/architecture/microservices/microservice-ddd-cqrs-patterns/domain-model-layer-validations).
