# Chương 4: Phụ thuộc và ranh giới

## Mục tiêu

Đọc xong chương này, bạn:
- nhìn một class và nói được nó phụ thuộc vào ai, kể cả những phụ thuộc không hiện ra trong `import`;
- đoán trước một thay đổi sẽ lan tới những file nào, rồi biết cách kiểm tra lời đoán đó;
- phân biệt được `private` cho có với đóng gói thật, và interface đáng có với interface thừa;
- có một bản đồ của mọi từ trong sách, để quay lại khi gặp từ lạ.

Chương 3 kết thúc với bốn chỗ đau. Trước khi chữa, ta cần vài từ để gọi đúng tên chỗ đau. Chương này dạy năm từ đầu tiên. Mọi
kiến trúc ở phần sau đều được ghép từ chúng.

Cửa hàng đang làm ăn được. Tháng này bạn nhận năm việc, và mỗi việc cần một từ:

| Việc được giao | Câu phải trả lời trước khi làm | Khái niệm | Mục |
|----------------|--------------------------------|-----------|-----|
| 1. Đổi sang cổng thanh toán mới | Những class nào phải sửa? | Phụ thuộc | 2 |
| 2. Đổi tên trường `status` của đơn, vì sắp có thêm trạng thái giao hàng nên chữ này sẽ gây nhầm | Sửa một chỗ thì lan tới đâu? | Độ dính, độ gắn kết | 3 |
| 3. Cho thủ kho xuất giao bằng dòng lệnh, không qua web | Phần nào dùng lại được? | Tách mối bận tâm | 4 |
| 4. Thêm chức năng kiểm kê kho | Ai chặn những con số vô lý? | Đóng gói | 5 |
| 5. Kiểm tra chuyện huỷ đơn đúng lúc cổng thanh toán hỏng | Làm sao dựng được tình huống đó? | Interface | 6 |

## 1. Bản đồ khái niệm

Khái niệm sau dựa trên khái niệm trước. Đọc nhảy cóc mà thấy khó hiểu thì lần theo mũi tên ngược lên:

```mermaid
flowchart TD
    accTitle: Khái niệm nào dựa trên khái niệm nào. Số trong ngoặc là chương, ô vàng học ở chương này
    P["<b>Phụ thuộc, độ dính</b> (4)"] --> I["<b>Interface</b> (4)"]
    I --> D["<b>Đảo chiều phụ thuộc</b> (5)"]
    D --> C["<b>Cửa vào, cửa ra</b> (8)"]
    G["<b>Đóng gói</b> (4)"] --> M["<b>Model biết giữ luật</b> (15)"]
    M --> V["<b>Invariant</b> (18)"]
    V --> A["<b>Aggregate</b> (19)"]
    U["<b>Ngôn ngữ chung</b> (12)"] --> B["<b>Bounded Context</b> (13)"]
    B --> X["<b>Context Map</b> (14)"]
    C --> K(["<b>Clean, Hexagonal, Onion</b><br/>chưa dùng DDD (25, 27, 29)"])
    A --> E(["<b>Thêm DDD vào</b><br/>(26, 28, 30)"])
    X --> E
    K --> E
    classDef nay fill:#fff3d6,stroke:#b8860b
    class P,I,G nay
```

Ba cột trả lời ba câu hỏi khác nhau: **code đặt ở đâu** (trái), **quy tắc nằm ở đâu** (giữa), **bài toán chia thế nào**
(phải). Cột trái chữa chỗ đau 1, 2, 4 của chương 3. Cột giữa chữa chỗ đau 3. Cột phải dành cho lúc cửa hàng lớn tới mức một
người không còn hiểu hết. Hình chỉ vẽ những đường chính: hai từ còn lại của chương này, độ gắn kết và tách mối bận tâm, thì
bước nào cũng dùng tới.

Dưới đây là mọi từ quan trọng trong sách, mỗi từ một câu. Đừng học thuộc. Đọc lướt một lần cho quen mặt, rồi quay lại khi gặp từ
lạ. Muốn đọc dài hơn về một từ thì xem [bảng tra cứu](khai-niem/tra-cuu.md).

### Phần I. Đã gặp ở ba chương đầu

| Từ | Một câu | Chương |
|----|---------|--------|
| Idempotency-Key | Mã của một yêu cầu: gửi lại bao nhiêu lần cũng chỉ tính một lần | 2, 3 |
| Lớp (layer) | Phần code lo một loại việc, chỉ gọi lớp dưới nó | 3 |
| Transaction Script | Mỗi thao tác là một kịch bản chạy từ trên xuống | 3 |
| Deadlock | Hai bên giữ thứ bên kia cần, và chờ nhau mãi | 3, 21 |

### Phần II. Khái niệm nền

| Từ | Một câu | Chương |
|----|---------|--------|
| Phụ thuộc (dependency) | A cần B thì mới biên dịch hoặc chạy được | 4 |
| Độ dính (coupling) | Sửa bên này thì bên kia phải sửa theo nhiều hay ít | 4 |
| Độ gắn kết (cohesion) | Những thứ ở chung một chỗ có cùng phục vụ một việc không | 4 |
| Tách mối bận tâm (separation of concerns) | Mỗi phần code lo một loại việc | 4 |
| Đóng gói (encapsulation) | Dữ liệu chỉ đổi được qua những method mà object cho phép | 4 |
| Interface | Danh sách việc làm được, không nói làm bằng cách nào | 4 |
| Ranh giới (boundary) | Chỗ mà một thay đổi dừng lại, không lan tiếp | 4 |
| Dependency Inversion | Bên cần dùng viết interface, bên cung cấp phải làm theo | 5 |
| Dependency Injection | Object được đưa cho thứ nó cần, không tự tạo lấy | 5 |
| Inversion of Control | Framework gọi code của bạn, không phải bạn gọi nó | 5 |
| Dependency Rule | Phần nghiệp vụ không được biết phần công nghệ | 5 |
| SOLID | Năm lời khuyên để viết class dễ sửa | 5 |
| Composition Root | Một nơi duy nhất tạo các object và lắp chúng lại | 6 |
| Transaction, rollback | Nhiều thao tác cùng được lưu, hoặc cùng bị bỏ | 3, 6 |
| Test double: fake, stub, mock | Đồ thế vai cho thứ thật trong lúc chạy test | 7 |
| Contract test | Test kiểm tra lời hứa với người gọi, không kiểm tra cách làm | 1, 7 |
| Test kiến trúc | Test kiểm tra ai được phép biết ai, không kiểm tra kết quả | 7 |
| Lõi và hạ tầng | Phần vẫn đúng khi đổi công nghệ, và phần công nghệ | 8 |
| Use case | Một việc người dùng muốn làm, như "xác nhận đơn" | 8 |
| Port (Hexagonal), boundary (Clean) | Interface ở mép lõi. Clean gọi cửa ra tới database, cổng thanh toán là gateway; chữ boundary dùng cho cửa vào và cửa trả kết quả | 8 |
| Adapter, gateway | Người phiên dịch giữa lõi và một công nghệ cụ thể | 8 |
| Presenter | Đổi kết quả thành thứ để hiển thị | 8 |
| DTO | Object chỉ để chở dữ liệu | 3, 8 |

### Phần III. DDD chiến lược: hiểu và chia bài toán

| Từ | Một câu | Chương |
|----|---------|--------|
| DDD (Domain-Driven Design) | Làm phần mềm xoay quanh nghiệp vụ, cùng với người hiểu nghiệp vụ | 9 |
| Model | Bức tranh đơn giản hoá của nghiệp vụ, chỉ giữ lại phần cần dùng | 9 |
| Domain, subdomain | Lĩnh vực mà phần mềm phục vụ, và các phần nhỏ của nó | 10 |
| Core, supporting, generic | Phần tạo lợi thế, phần cần có, phần ai cũng giống ai | 10 |
| Event Storming, Domain Storytelling, Example Mapping | Ba cách ngồi lại với người nghiệp vụ để đào ra quy tắc | 11 |
| Ubiquitous Language | Ngôn ngữ chung: người bán và code dùng cùng một từ cho cùng một thứ | 12 |
| Bounded Context | Vùng mà trong đó mỗi từ chỉ có một nghĩa | 13 |
| Context Map | Bản đồ các vùng: vùng nào đổi thì vùng nào phải theo | 14 |
| Shared Kernel | Phần nhỏ mà hai vùng đồng ý dùng chung | 14 |
| Conformist, Open Host Service và các kiểu quan hệ khác | Những cách hai vùng sống cạnh nhau: ai theo ai, ai phục vụ ai | 14 |

### Phần IV. DDD chiến thuật: viết model

| Từ | Một câu | Chương |
|----|---------|--------|
| Anemic model | Class chỉ có dữ liệu, quy tắc nằm hết ở nơi khác | 15 |
| Rich domain model | Class vừa giữ dữ liệu vừa giữ quy tắc của dữ liệu đó | 15 |
| Tell, Don't Ask | Bảo object làm, đừng hỏi dữ liệu của nó rồi quyết thay | 15 |
| Value Object | Thứ chỉ quan trọng ở giá trị, như 200.000đ | 16 |
| Entity (của DDD) | Thứ có danh tính riêng, đổi nội dung vẫn là nó, như một đơn hàng. Khác với entity của JPA ở chương 3 | 17 |
| Factory | Nơi tạo object sao cho nó đúng ngay từ đầu | 17 |
| Invariant | Điều phải đúng mỗi khi một thao tác xong | 18 |
| Validation | Kiểm tra dữ liệu gửi vào để báo lỗi cho dễ hiểu; khác với invariant | 18 |
| Aggregate | Nhóm object luôn đúng cùng nhau, chỉ có một cửa vào | 19, 20 |
| Khoá bi quan, khoá lạc quan | Khoá trước rồi làm; hoặc cứ làm, lúc lưu mới kiểm tra | 3, 21 |
| Repository (của DDD) | Nơi cất và lấy cả một aggregate, không lộ ra database. Hẹp hơn repository của Spring Data ở chương 3 | 22 |
| Persistence Ignorance | Model không biết mình được lưu bằng cách nào | 22 |
| Application Service | Người điều phối: gọi đúng thứ tự, không tự giữ quy tắc | 23 |

### Phần V trở đi. Kiến trúc, và khi nghiệp vụ lớn lên

| Từ | Một câu | Chương |
|----|---------|--------|
| Interactor, Input Boundary, Output Boundary | Tên riêng của Clean cho use case, cửa vào, cửa trả kết quả | 25 |
| Driving, driven | Tên riêng của Hexagonal cho phía gọi vào và phía được gọi | 27 |
| Vòng Domain Services | Tên riêng của Onion cho vòng ngay ngoài model | 29 |
| Domain Service | Quy tắc cần nhiều object nên không object nào giữ một mình | 34 |
| Policy, Specification | Quy tắc thay được; điều kiện ghép được | 34 |
| Domain Event | Một chuyện đã xảy ra trong nghiệp vụ, như "đơn đã xác nhận" | 35 |
| Integration Event | Bản tin công khai của một vùng gửi cho vùng khác | 35 |
| Eventual Consistency | Bây giờ có thể lệch, nhưng lát nữa sẽ khớp | 35 |
| Anticorruption Layer | Lớp phiên dịch, không cho từ ngữ của hệ thống ngoài lọt vào | 36 |
| Read Model | Dữ liệu sắp sẵn để đọc, tách khỏi model để ghi | 36 |
| Modular Monolith, Vertical Slice, Microservices, Microkernel | Những cách khác để chia một hệ thống thành phần | 37 |
| Event-Driven, CQRS, Event Sourcing, Saga, Outbox | Những cách khác để lưu dữ liệu và báo tin cho nhau | 35 (Outbox), 37 |

Bây giờ tới việc đầu tiên.

## 2. Phụ thuộc
<!-- khái niệm: Phụ thuộc -->

### Chuyện hỏng

"Tháng sau mình đổi cổng thanh toán. Mất bao lâu?" Bạn nghĩ: viết một class mới là xong. Nhưng class cũ đang có người dùng, ở
[OrderService.java](../n-layer/src/main/java/com/example/shop/service/OrderService.java):

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
private final OrderJpaRepository orders;
private final ProductJpaRepository products;
private final PaymentAttemptJpaRepository paymentAttempts;
private final InventoryService inventoryService;
private final FakePaymentClient paymentClient;
```

Dòng cuối gọi thẳng tên cổng thanh toán cũ. Muốn đổi thì phải mở `OrderService`, file 330 dòng đang giữ phần lớn quy tắc của đơn
hàng, trong khi không quy tắc nào đổi cả. Bạn đoán sai thời gian vì chưa biết **ai đang cần ai**.

### Vì sao nó ra đời

Chương trình lớn thì phải chia thành nhiều phần, để nhiều người cùng làm và để thay một phần mà không đụng tới phần khác.
Nhưng chia thôi chưa đủ. Năm 1972, David Parnas viết rằng phải nhìn cả quan hệ "phụ thuộc vào" (*depends upon*) giữa các
phần. Nếu quan hệ đó chỉ đi một chiều, bạn cắt bỏ phần trên mà phần dưới vẫn dùng được. Nếu phần dưới cũng cần phần trên thì
rất khó gỡ phần nào ra.

### Nó là gì

**A phụ thuộc B khi thiếu B thì A không biên dịch được, hoặc không chạy đúng được.** Dấu hiệu dễ thấy nhất: code của A nhắc tên B.

Giống một công thức nấu ăn. Công thức ghi "hai thìa nước mắm" thì dùng chai nào cũng được. Công thức ghi đúng tên một nhãn hiệu
thì hãng đó ngừng bán là bạn phải viết lại công thức.

Cách nhanh nhất để xem một class cần ai là đếm `import`, gom theo nhóm:

```bash
grep '^import' n-layer/src/main/java/com/example/shop/service/OrderService.java \
  | sed -E 's/import (com\.example\.shop\.[a-z]+|java|org\.springframework).*/\1/' | sort | uniq -c
```

```text
      5 com.example.shop.dto
      5 com.example.shop.entity
      2 com.example.shop.error
      2 com.example.shop.payment
      3 com.example.shop.repository
      5 java
      3 org.springframework
```

| Nhóm | Số `import` | Đổi khi nào |
|------|-------------|-------------|
| Dữ liệu và quy tắc của cửa hàng: `dto`, `entity`, `error` | 12 | Khi cửa hàng, hoặc màn hình của cửa hàng, muốn khác đi |
| Đường ra bên ngoài: `payment`, `repository` | 5 | Khi đổi cổng thanh toán, đổi cách lưu |
| Spring | 3 | Khi nâng phiên bản hoặc đổi framework |
| Java | 5 | Gần như không bao giờ |
| JPA | **0** | |

`dto` nằm chung hàng đầu vì ở đây nó đổi theo yêu cầu của cửa hàng. Mục 4 tách kỹ hơn: hình dạng dữ liệu trả ra ngoài thuộc
việc nói chuyện với bên ngoài, không phải nghiệp vụ.

Cả 25 dòng nằm chung một class, mà chúng đổi vì bốn lý do khác nhau. Còn số 0 ở dòng cuối thì đáng ngờ. Chương 3 nói service
dính chặt vào JPA, vậy mà không `import` nào nhắc tới. Phần "Thử phá" sẽ cho thấy vì sao.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Chiều dữ liệu chảy | `charge(...)` trả kết quả ngược về `OrderService`, nhưng `FakePaymentClient` không biết `OrderService` là ai. Mũi tên phụ thuộc chỉ có một chiều |
| Chữ "dependency" trong `build.gradle.kts` | Cùng nghĩa, khác cỡ: cả một project cần một thư viện |
| Dependency Injection | Là cách *đưa* object vào tay người cần nó. Chương 5 |

### Trước và sau

Xác nhận đơn thì phải giữ hàng. Cách viết đầu tiên ai cũng nghĩ tới là đưa cả đơn cho kho:

<!-- minh hoạ -->
```java
// trong InventoryService
public void reserve(Order order) {
    for (OrderLine line : order.getLines()) {
        // giữ line.getQuantity() cái của line.getSku()
    }
}
```

Giờ kho phải biết đơn hàng là gì, trong khi nó chỉ cần hai thứ: món nào, mấy cái. Code trong repo chỉ đưa đúng hai thứ đó.
Bên kho nhận một `Map` từ SKU sang số lượng:

<!-- trích: n-layer/src/main/java/com/example/shop/service/InventoryService.java -->
```java
public void reserve(Map<String, Long> quantityBySku) {
```

Còn bên đơn hàng tự rút hai thứ đó ra từ đơn của mình:

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
private static Map<String, Long> quantityBySku(Order order) {
    Map<String, Long> quantityBySku = new TreeMap<>();
    for (OrderLine line : order.getLines()) {
        quantityBySku.put(line.getSku(), (long) line.getQuantity());
    }
    return quantityBySku;
}
```

| | `reserve(Order)` | `reserve(Map<String, Long>)` |
|---|------------------|------------------------------|
| Kho biết những class nào của đơn hàng | `Order`, `OrderLine` | Không class nào |
| Đổi cách lưu các dòng trong đơn | Phải xem lại cả kho | Kho không liên quan |
| Giữ hàng cho việc khác, như đổi trả | Phải bịa ra một đơn | Gọi thẳng |

Để ý điều này: ta vẫn đang ở N-Layer. Bớt phụ thuộc không cần đợi tới kiến trúc mới.

### Thử phá

Giờ xem số 0 kia có thật không. Trong [build.gradle.kts](../n-layer/build.gradle.kts), xoá dòng
`implementation(libs.spring.boot.starter.data.jpa)`, tức là bỏ thư viện JPA, rồi biên dịch. Kết quả dưới đây đã rút gọn:

```bash
./gradlew :n-layer:compileJava
```

```text
service/OrderService.java:25: error: package org.springframework.data.domain does not exist
service/OrderService.java:142: error: cannot find symbol
service/OrderService.java:169: error: cannot find symbol
...
110 errors
```

Lỗi nằm ở 14 trong 39 file, riêng `OrderService` có 8 lỗi. Hai lỗi đầu là hai kiểu khác nhau:

- **Dòng 25** là một `import` thật: `PageRequest`, của Spring Data. Trong bảng trên nó lẫn vào nhóm Spring, nhưng nó đi kèm thư viện JPA, nên cũng mất theo.
- **Dòng 142** gọi `paymentAttempts.findById(...)`. Method đó không do ta viết: nó thừa kế từ `JpaRepository`. Không dòng `import` nào báo trước điều này. Đây là **phụ thuộc gián tiếp**: A cần B, B cần C, nên A cũng cần C.

```mermaid
flowchart LR
    accTitle: OrderService không import JPA nhưng vẫn cần JPA, vì những thứ nó dùng cần JPA
    O["<b>OrderService</b>"] --> E["Order, Product"]
    O --> R["OrderJpaRepository"]
    E --> J["JPA"]
    R --> J
    classDef ngoai fill:#ffffff,stroke:#5b6673
    class J ngoai
```

Nhớ chạy `git restore n-layer` sau mỗi lần thử.

### Được gì, mất gì

Không có chương trình nào không phụ thuộc. Cái ta chọn được là **biết** mình phụ thuộc ai, và **cắt bớt** chỗ không đáng.

| Được | Ví dụ trong `n-layer` |
|---|---|
| Trả lời được câu "sửa thì lan tới đâu" | `grep -rl FakePaymentClient n-layer/src/main` cho ra đúng hai file: chính nó và `OrderService` |
| Phần không bị kéo theo thì dùng lại được | `InventoryService` không biết `Order`, nên cả `OrderService` lẫn `InventoryController` đều dùng |

| Mất | Ví dụ trong `n-layer` |
|---|---|
| Thêm một bước đổi dữ liệu | Method `quantityBySku` ở trên chỉ để đổi từ dạng này sang dạng khác |
| Kiểu chung chung thì nói được ít hơn | `Map<String, Long>` không cho biết `Long` là số lượng hay số tiền. Chương 16 chữa chỗ này |

### Khi nào dùng, khi nào thừa

**Nên soi phụ thuộc khi** sắp hứa thời gian cho một thay đổi; khi một test nhỏ bắt bạn dựng quá nhiều thứ; khi review code
thấy một `import` lạ.

**Thừa khi** thứ bị phụ thuộc gần như không đổi. Không ai cần tránh `java.util.List`. Và đừng cắt chỉ vì con số: 25 dòng
`import` không nói lên điều gì, cho tới khi bạn hỏi từng nhóm "cái này đổi vì ai?".

Giờ trả lời được việc số 1: viết một class cho cổng mới, rồi sửa `OrderService`, class duy nhất đang gọi tên cổng cũ. Sửa
ít, nhưng phải sửa đúng chỗ giữ quy tắc của đơn hàng.

Cùng là phụ thuộc, có cái sửa rất dễ, có cái sửa rất đau. Khác nhau ở **mức độ**.

## 3. Độ dính và độ gắn kết
<!-- khái niệm: Độ dính và độ gắn kết -->

### Chuyện hỏng

Việc số 2 nghe nhỏ nhất: đổi tên một trường. "Chắc hai, ba file", bạn nói. Đúng hay sai, phần "Thử phá" sẽ đếm. Nhưng file
phải sửa nhiều chỗ nhất lại là `OrderService`, và tuần này nó rất đông người. Có tới ba người đang sửa nó: bạn đổi cổng
thanh toán, một người thêm quy tắc khi thêm món, một người sửa việc xuất giao. Ba việc không liên quan gì nhau, mà cả ba sửa
cùng một file và đụng nhau lúc gộp code.

Người viết test cho việc thêm món còn khổ hơn. Thêm món chỉ cần đơn và sản phẩm. Nhưng muốn có một `OrderService` để gọi
`addLine`, họ phải đưa đủ năm thứ vào constructor, có cả cổng thanh toán.

### Vì sao nó ra đời

Lập trình viên nào cũng có cảm giác "đoạn này rối", nhưng cảm giác thì không bàn với nhau được. Giữa những năm 1960, Larry
Constantine tìm cách gọi tên nó, và nghĩ ra hai từ *coupling* và *cohesion*. Ông công bố chúng lần đầu năm 1968, rồi viết
lại trong bài "Structured Design" cùng Stevens và Myers năm 1974.

### Nó là gì

- **Độ dính** (coupling) đo *giữa* hai phần: sửa bên này thì bên kia phải sửa theo nhiều hay ít.
- **Độ gắn kết** (cohesion) đo *bên trong* một phần: những thứ ở chung một chỗ có cùng phục vụ một việc không.

Ta muốn **ít dính ra ngoài, gắn chặt bên trong**. Giống hai kiểu ngăn kéo. Ngăn dao thìa: mở ra là đủ để ăn, thứ gì cũng
thuộc về việc ăn. Ngăn "đồ linh tinh": pin nằm cạnh hoá đơn, tìm gì cũng phải bới, dọn cái này rơi cái kia.

Độ gắn kết của một class nhìn ra được bằng một bảng: method nào dùng thứ nào trong constructor. Đây là `OrderService`:

| | `orders` | `products` | `paymentAttempts` | `inventoryService` | `paymentClient` |
|---|:---:|:---:|:---:|:---:|:---:|
| `create`, `removeLine`, `deliver`, `get`, `list` | ● | | | | |
| `addLine` | ● | ● | | | |
| `ship` | ● | | | ● | |
| `cancel` | ● | | | ● | ● |
| `confirm` | ● | | ● | ● | ● |

Chín method, và không method nào cần đủ năm thứ: 16 trong 45 ô có dấu. Cùng cách đó, đây là `ProductService`, 6 trong 10 ô:

| | `products` | `stocks` |
|---|:---:|:---:|
| `create` | ● | ● |
| `update`, `discontinue`, `get`, `search` | ● | |

Con số chỉ là gợi ý. `InventoryService` chỉ nhận một thứ trong constructor nên bảng của nó luôn kín, mà điều đó không chứng
minh được gì. Câu hỏi quyết định là: **ai yêu cầu thì method này đổi?**

- `ProductService`: cả năm method đều đổi khi người quản lý sản phẩm yêu cầu. Một người, vậy là gắn kết.
- `OrderService`: `addLine` đổi khi người bán yêu cầu, `ship` khi người xuất giao yêu cầu. `confirm` thì có tới ba người:
  người bán, thủ kho, và bên cổng thanh toán. Nhiều người, vậy là gắn kết kém, dù method nào cũng nói về đơn hàng.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| "Dính là xấu" | Hai phần không dính gì nhau thì cũng không làm được việc gì chung. Mục tiêu là dính *ít* và dính *rõ ràng* |
| "Gắn kết là phải nhỏ" | `ProductService` có tới năm thao tác mà vẫn gắn kết tốt, vì cả năm phục vụ cùng một người. Một class 20 dòng lo hai việc lạ nhau thì vẫn kém |
| "Tách ra là hết dính" | Mười class nhỏ gọi nhau thành vòng còn khó sửa hơn một class to |

### Trước và sau

Trước là constructor của `OrderService`: năm thứ, dù chỉ để thêm một món.

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
public OrderService(
        OrderJpaRepository orders,
        ProductJpaRepository products,
        PaymentAttemptJpaRepository paymentAttempts,
        InventoryService inventoryService,
        FakePaymentClient paymentClient) {
```

Sau là cách của bản `clean/without-ddd`: mỗi thao tác một class. Đây là class chỉ lo thêm món. Đuôi `Interactor` là cách đặt
tên của Clean, chương 25 mới học; giờ cứ coi nó là "class lo đúng một việc". (Bản này cố ý chưa làm đủ như Clean gốc: quy
tắc vẫn nằm ngoài entity. Chương 25 nói rõ.)

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/AddOrderLineInteractor.java -->
```java
public AddOrderLineInteractor(
        OrderGateway orders, ProductGateway products, TransactionRunner transaction) {
```

Ba thứ, và method duy nhất dùng cả ba. `OrderGateway` và `ProductGateway` là nơi lấy đơn và sản phẩm, `TransactionRunner` lo
việc mở transaction. Người sửa thêm món và người sửa xuất giao giờ mở hai file khác nhau: **gắn kết** tốt hơn. Và class này
không nhắc gì tới cổng thanh toán, nên đổi cổng không đụng tới việc thêm món: **ít dính** hơn.

### Thử phá

Việc số 2: đổi tên trường `status`. Thật ra có hai cái tên: tên **cột** trong database, và tên **trường** trong class
`Order`. Hãy đoán số file phải sửa của mỗi cái, rồi mới đọc tiếp.

**Lần một: đổi tên cột**, từ `status` thành `order_status`. Sửa trong `V1__init.sql`, rồi thêm `@Column(name =
"order_status")` trên trường `status` của `Order`. Chạy `./gradlew :n-layer:test`: cả 78 test pass. Chỉ **2 file**, vì cả
ứng dụng chỉ có một chỗ biết tên cột.

> Chỉ chạy test thôi, đừng tự bật ứng dụng. Test dựng database mới mỗi lần. Còn database trên máy bạn đã chạy
> `V1__init.sql` cũ, nên ứng dụng sẽ từ chối khởi động.

**Lần hai: đổi tên trường**, từ `status` thành `state`, cùng getter và setter. Chạy `git restore n-layer` để bỏ lần một
trước đã. Sửa bằng tay, đừng dùng chức năng Rename của IDE, để thấy ai nhắc bạn. Mỗi lượt chạy một lệnh, sửa theo lỗi, rồi
sang lượt sau:

| Lượt | Lệnh | Lỗi báo ra | Phải sửa |
|------|------|------------|----------|
| 1 | `./gradlew :n-layer:compileJava` | 13 lỗi `cannot find symbol` | 12 chỗ trong `OrderService`, 1 chỗ trong `OrderResponse` |
| 2 | `./gradlew :n-layer:test` | `missing column [state] in table [orders]` | Thêm `@Column(name = "status")` trong `Order`, vì Hibernate lấy tên trường làm tên cột |
| 3 | `./gradlew :n-layer:test` | `Could not resolve attribute 'status' of 'com.example.shop.entity.Order'` | Hai chỗ `o.status` trong câu truy vấn ở `OrderJpaRepository` |

Ở lượt 2 và 3, test hỏng ngay lúc bật ứng dụng. Lỗi thật nằm sâu trong một đoạn dài, nên hãy tìm đúng những chữ ở cột "Lỗi
báo ra".

Tổng cộng **4 file**, và 78 test pass trở lại. Con số 4 không đáng sợ. Đáng để ý là *ai nhắc bạn*:

- Lượt 1 là **dính mà compiler thấy**. Nhiều chỗ, nhưng máy liệt kê hết cho bạn trong vài giây.
- Lượt 2 và 3 là **dính ngầm**: một thói quen đặt tên, và một chuỗi. Compiler im lặng, tới lúc chạy mới vỡ. Không có test nào khởi động ứng dụng thì tới lúc đưa lên máy chủ bạn mới biết.

Còn một cái tên nữa không hề đổi: `status` trong JSON trả cho khách. `OrderResponse` đứng giữa nên ứng dụng của An không
biết gì về chuyện này. Chỗ mà một thay đổi dừng lại, không lan tiếp, gọi là một **ranh giới**. Nửa còn lại của chương nói về
ba cách dựng ranh giới.

### Được gì, mất gì

Đây là cái được và mất khi tách một class như `OrderService` cho gắn kết hơn:

| Được | Bằng chứng |
|---|---|
| Sửa việc này không mở file của việc kia | Thêm món ở `AddOrderLineInteractor`, xuất giao ở `ShipOrderInteractor` |
| Muốn dùng thì dựng ít thứ hơn | Ba thứ thay vì năm, không có cổng thanh toán |

| Mất | Bằng chứng |
|---|---|
| Nhiều file, nhiều dòng hơn | Chín thao tác về đơn: 330 dòng trong 1 file thành 520 dòng trong 9 file |
| Phần dùng chung phải tìm chỗ ở mới | Tính lại tổng tiền phải tách thành file thứ mười, `OrderTotals` |
| Muốn thấy cả vòng đời của đơn thì phải mở nhiều file | `OrderService` cuộn một lượt là thấy hết |

### Khi nào dùng, khi nào thừa

Phép thử: lấy ba yêu cầu gần nhất của dự án, đếm số file mỗi yêu cầu phải sửa.

| Thấy gì | Nghĩa là |
|---------|----------|
| Một yêu cầu nhỏ mà sửa nhiều file ở nhiều nơi | Dính nhiều |
| Yêu cầu nào cũng sửa đúng một file ấy | File đó gắn kết kém, nên tách |
| Mỗi yêu cầu sửa vài file, và là những file khác nhau | Đang ổn, đừng động vào |

**Thừa khi** class nhỏ và ít người sửa. Tách `ProductService` thành năm class thì chỉ được thêm bốn file.

Vậy nên tách theo đường nào? Cách đầu tiên là hỏi: đoạn code này đang lo *loại việc* gì?

## 4. Tách mối bận tâm
<!-- khái niệm: Tách mối bận tâm -->

### Chuyện hỏng

Việc số 3: buổi tối thủ kho muốn xuất giao cả loạt đơn bằng một dòng lệnh, không bấm từng đơn trên web. Quy tắc vẫn vậy: chỉ đơn
`CONFIRMED` mới được xuất giao (R3). Nghe như chỉ cần gọi lại method cũ. Nhưng giả sử method cũ được viết thế này:

<!-- minh hoạ -->
```java
public ResponseEntity<?> ship(String orderNumber) {
    Order order = findOrderForUpdate(orderNumber);
    if (order.getStatus() != OrderStatus.CONFIRMED) {
        return ResponseEntity.status(409).body("Đơn không xuất giao được");
    }
    // ... trừ kho, đổi trạng thái
    return ResponseEntity.ok(OrderResponse.from(order));
}
```

Dòng lệnh gọi method này thì nhận về một câu trả lời HTTP. Nó phải đọc số 409 để đoán ra "đơn chưa xác nhận", dù chẳng có
trình duyệt nào ở đây. Quy tắc của cửa hàng và cách nói chuyện của web bị trộn vào nhau, nên không lấy riêng quy tắc ra
được.

### Vì sao nó ra đời

Cụm từ này của Edsger Dijkstra, trong một ghi chép năm 1974. Ông nói về cách *suy nghĩ*: một chương trình phải đúng, phải
chạy nhanh, và phải đáng để làm ra. Nghĩ cả ba cùng lúc thì không nghĩ kỹ được cái nào. Hãy xét từng mặt một, và biết rằng
mình đang tạm gác các mặt kia. Về sau người ta áp dụng cho cả cách chia code.

### Nó là gì

**Mỗi phần code chỉ lo một loại việc**, để khi loại việc đó đổi thì chỉ phần đó phải đổi.

Giống phòng khám: bác sĩ khám, dược sĩ phát thuốc, thu ngân thu tiền. Đổi cách thu tiền thì bác sĩ không phải học lại cách khám.

Với ứng dụng web, ba loại việc hay gặp nhất là:

| Loại việc | Câu hỏi nó trả lời | Đổi khi ai yêu cầu | Trong `n-layer` |
|-----------|--------------------|--------------------|-----------------|
| Nói chuyện với bên ngoài | Nhận gì, trả lời bằng định dạng nào | Người làm giao diện, đối tác | `controller`, `dto`, `payment` |
| Nghiệp vụ | Được làm gì, không được làm gì | Người của cửa hàng: người bán, thủ kho... | `service`, `error`, dữ liệu trong `entity` |
| Lưu trữ | Cất ở đâu, đọc lại thế nào | Người lo database | `repository` |

Đây là cách chia thô. Trong riêng loại "nghiệp vụ" vẫn còn nhiều người yêu cầu khác nhau, nên `OrderService` đúng loại việc
mà vẫn gắn kết kém như mục 3 đã thấy.

Chia lớp ở chương 3 chính là ý này áp dụng cho cả ứng dụng. Nó chưa tách được hết: các class trong `entity` vừa chứa dữ liệu
nghiệp vụ, vừa mang annotation của JPA. Chương 22 tách nốt chỗ đó.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Chia thư mục | Đặt file đúng thư mục chưa phải là tách. `ProductService` nằm trong `service`, nhưng có một method phụ, `escapeLike`, lo ký tự đặc biệt của SQL |
| Độ gắn kết | Độ gắn kết là thước đo. Tách mối bận tâm là một cách làm để số đo đó tốt lên |

### Trước và sau

"Trước" là đoạn ở phần "Chuyện hỏng". Còn đây là `ship` thật trong `OrderService`. Không có gì của HTTP trong đó:

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
public OrderResponse ship(String orderNumber) {
    Order order = findOrderForUpdate(orderNumber);
    if (order.getStatus() != OrderStatus.CONFIRMED) {
        throw invalidState(order, "xuất giao");
    }
    inventoryService.deduct(quantityBySku(order));
    order.setStatus(OrderStatus.SHIPPED);
    return save(order);
}
```

Việc đổi ra số 409 nằm ở phía web, một chỗ cho mọi lỗi, trong
[GlobalExceptionHandler.java](../n-layer/src/main/java/com/example/shop/controller/GlobalExceptionHandler.java):

<!-- trích: n-layer/src/main/java/com/example/shop/controller/GlobalExceptionHandler.java -->
```java
private static HttpStatus statusOf(ErrorCode code) {
    return switch (code) {
        case VALIDATION_FAILED -> HttpStatus.BAD_REQUEST;
        case PAYMENT_DECLINED -> HttpStatus.PAYMENT_REQUIRED;
        // ...
    };
}
```

Nhờ vậy việc số 3 chỉ còn là viết thêm một cửa vào (một chỗ nhận yêu cầu rồi gọi service, như controller), không chép lại
quy tắc nào. (Vẫn còn một chỗ trộn nhỏ: `ship` trả về
`OrderResponse`, một DTO dựng cho JSON. Dòng lệnh bỏ qua nó được; chương 8 gỡ nốt.)

<!-- minh hoạ -->
```java
for (String orderNumber : args) {
    try {
        orderService.ship(orderNumber);
        System.out.println(orderNumber + ": đã xuất giao");
    } catch (BusinessException e) {
        System.out.println(orderNumber + ": " + e.getMessage());
    }
}
```

### Thử phá

Để số 409 lọt vào service. Trong `ship`, thay dòng `throw invalidState(order, "xuất giao");` bằng một exception của Spring Web:

<!-- minh hoạ -->
```java
throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn không xuất giao được.");
```

Khách vẫn nhận đúng số 409. Nhưng có hai test phản đối. Kết quả đã rút gọn và xuống dòng cho vừa trang:

```bash
./gradlew :n-layer:test --tests '*LayerRulesTest*' --tests '*OrderLifecycle*'
```

```text
Vòng đời đơn > L3: Đơn DRAFT chưa thể xuất giao FAILED
    expected: "INVALID_ORDER_STATE"
     but was: "CONFLICT"
LayerRulesTest > services_do_not_know_http FAILED
    ... because quy tắc nghiệp vụ không nên đổi khi cách gọi vào ứng dụng đổi'
    was violated (2 times)
```

Test thứ hai canh chuyện service nói tiếng của web. Test thứ nhất cho thấy cái hại thật: khách mất mã `INVALID_ORDER_STATE`.
Giờ họ chỉ còn biết "xung đột", không biết xung đột vì sao.

### Được gì, mất gì

| Được | Ví dụ trong `n-layer` |
|---|---|
| Thêm cửa vào mà không chép quy tắc | Dòng lệnh ở trên gọi thẳng `ship` |
| Cùng một loại việc thì sửa một chỗ | Mọi lỗi đổi ra số HTTP trong đúng một class |

| Mất | Ví dụ trong `n-layer` |
|---|---|
| Cần thêm class để chở dữ liệu giữa các phần | 14 trong 39 file là `dto` |
| Thêm một trường thì phải đi qua mọi phần | Tác giả thử thêm ô "ghi chú" vào đơn: sửa 5 file, từ `CreateOrderRequest`, `OrderService`, `Order`, `V1__init.sql` tới `OrderResponse` |

Dòng cuối là cái giá thường gặp nhất. Tách theo loại việc thì đổi *một loại việc* rất rẻ, nhưng thêm *một trường mới* thì
loại việc nào cũng phải biết.

### Khi nào dùng, khi nào thừa

**Dùng khi** có hai loại việc đổi theo hai người khác nhau, hoặc có hơn một cách gọi vào cùng một quy tắc.

**Thừa khi** code chạy một lần rồi bỏ, hoặc chỉ là đọc bảng rồi in ra. Một đoạn xuất báo cáo 30 dòng viết trong một method
thì đọc còn dễ hơn chia ba lớp.

Quy tắc đã nằm riêng trong service. Nhưng service phải canh giữ một thứ mà ai cũng với tay tới được: dữ liệu.

## 5. Đóng gói
<!-- khái niệm: Đóng gói -->

### Chuyện hỏng

Việc số 4: kiểm kê. Thủ kho đếm lại, thấy `AO-THUN` chỉ còn 1 cái, và muốn sửa lại con số trong máy. Bạn viết:

<!-- minh hoạ -->
```java
@Transactional
public void stocktake(String sku, long counted) {
    Stock stock = stocks.findById(sku).orElseThrow();
    stock.setOnHand(counted);
}
```

Nhưng lúc đó đang có 5 áo giữ cho các đơn đã xác nhận. Tồn 1, giữ 5, vậy là **khả dụng âm 4**. Quy tắc R9 nói số giữ không
được vượt tồn. Bạn không biết quy tắc đó, và class `Stock` cũng không nói cho bạn: nó vui vẻ nhận số 1.

Tới lúc lưu thì database mới chặn, nhờ ràng buộc trong `V1__init.sql`. Nhưng thủ kho chỉ thấy câu "Dữ liệu vừa bị người khác
thay đổi. Hãy tải lại rồi thử lại." Họ thử lại cả buổi chiều, và lần nào cũng vậy.

### Vì sao nó ra đời

Trong bài năm 1972 đã nhắc ở mục 2, Parnas chia cùng một chương trình nhỏ theo hai cách. Cách một chia theo các bước xử lý,
và bước nào cũng biết dữ liệu nằm trong bộ nhớ ra sao. Cách hai giao dữ liệu cho một phần giữ, các phần khác muốn gì thì
phải nhờ nó. Rồi ông thử đổi cách cất dữ liệu: cách một phải sửa **mọi** phần, cách hai chỉ sửa **một**.

Lời khuyên của ông: liệt kê những quyết định khó, hoặc dễ đổi, rồi giao cho mỗi phần giấu đi một quyết định. Ông gọi đó là
*information hiding*, che giấu thông tin. Trong Java, công cụ gần nhất với ý này là đóng gói.

### Nó là gì

**Object giữ dữ liệu của mình, và chỉ cho đổi dữ liệu đó qua những việc nó đồng ý làm.**

Giống máy bán nước tự động. Bạn bỏ tiền, bấm nút, máy đưa lon nước. Bạn không thò tay vào lấy được, nên số lon và số tiền
trong máy luôn khớp nhau. Mở tung cửa kính ra cho tiện thì vài hôm là lệch.

Vậy `private` đã đủ chưa? Đây là `Stock` của `n-layer`:

<!-- trích: n-layer/src/main/java/com/example/shop/entity/Stock.java -->
```java
/** Phần đã hứa cho các đơn đã xác nhận nhưng chưa xuất giao. */
private long reserved;
// ...
public long getReserved() {
    return reserved;
}

public void setReserved(long reserved) {
    this.reserved = reserved;
}
```

Trường là `private`, nhưng ai cũng đọc được và ghi được số nào tuỳ thích. Khoá cửa rồi treo chìa ngay trên tay nắm. Với cặp
getter và setter như vậy, `private` gần như không còn ý nghĩa.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Từ khoá `private` | `private` là công cụ. Đóng gói là kết quả: không còn đường nào đưa object vào trạng thái sai |
| Bảo mật | Đóng gói chặn lập trình viên lỡ tay, không chặn kẻ trộm |
| Rich domain model | Đóng gói là bước đầu. Chương 15 đi tiếp: chuyển quy tắc nào vào object, và đặt tên theo lời của người bán |

Đóng gói cũng có ở cỡ lớn hơn một object. Class không ghi `public` thì ngoài package của nó không ai gọi được. Chương 5 dùng
tới điều này.

### Trước và sau

Cùng một việc: giữ hàng. Ở `n-layer`, service hỏi số liệu, tự so sánh, rồi ghi số mới vào:

<!-- trích: n-layer/src/main/java/com/example/shop/service/InventoryService.java -->
```java
for (Stock stock : lockedStocks) {
    long available = stock.getOnHand() - stock.getReserved();
    long needed = quantityBySku.get(stock.getSku());
    if (needed > available) {
        throw new BusinessException(
                ErrorCode.INSUFFICIENT_STOCK,
                "Sản phẩm %s cần %d nhưng chỉ còn %d."
                        .formatted(stock.getSku(), needed, available));
    }
}
for (Stock stock : lockedStocks) {
    stock.setReserved(stock.getReserved() + quantityBySku.get(stock.getSku()));
}
```

Ở [StockItem.java](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java) của bản
`clean/with-ddd`, chính object tồn kho làm việc đó. Class này không có setter nào. `Quantity` là kiểu dành riêng cho số
lượng, chương 16 học kỹ.

<!-- trích: clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java -->
```java
/** Giữ hàng cho một đơn đã xác nhận. */
public void reserve(Quantity quantity) {
    if (quantity.value() > available()) {
        throw new InsufficientStockException(sku.value(), quantity.value(), available());
    }
    change(onHand, reserved + quantity.value());
}
// ...
/** Cửa duy nhất đổi số liệu, nên quy tắc R9 không thể bị phá từ bất cứ đâu. */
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

Mọi thay đổi đều đi qua `change`. Giờ quay lại việc số 4. Không có `setOnHand` để gọi, nên người viết kiểm kê phải thêm một
method vào chính `StockItem`, ngay cạnh những quy tắc của nó:

<!-- minh hoạ -->
```java
public void stocktake(long counted) {
    if (counted < reserved) {
        throw new CountedBelowReservedException(sku.value(), counted, reserved);
    }
    change(counted, reserved);
}
```

Thủ kho không đếm sai: trên kệ đúng là còn 1. Cái sai là *cặp số* "tồn 1, giữ 5", tức là cửa hàng đang hứa nhiều hơn số mình
có. Có câu `if` thì thủ kho biết phải làm gì tiếp: "Đang giữ 5 cho khách mà chỉ còn 1. Hãy huỷ bớt đơn trước, rồi nhập lại số
kiểm kê." Lỡ quên câu `if` thì `change` vẫn chặn. Exception của `change` chỉ dành cho lập trình viên đọc trong nhật ký, còn
thủ kho thấy lời báo lỗi chung chung. Nhưng cặp số sai không lọt được.

### Thử phá

Giả sử ai đó lỡ xoá đoạn kiểm tra trong `InventoryService.reserve`, tức là cả vòng `for` thứ nhất. Chạy `./gradlew
:n-layer:test`: 3 trong 78 test fail, là X1, C3 và C4. Nhưng hãy xem khách nhận được gì khi mua 5 cái quần mà kho chỉ còn 1:

| | Còn đoạn kiểm tra | Mất đoạn kiểm tra |
|---|-------------------|-------------------|
| Ai chặn | `InventoryService` | Ràng buộc `check` của bảng `stock` |
| Mã lỗi | `INSUFFICIENT_STOCK` | `CONCURRENT_MODIFICATION` |
| Lời nhắn | Sản phẩm QUAN-JEAN cần 5 nhưng chỉ còn 1. | Dữ liệu vừa bị người khác thay đổi. Hãy tải lại rồi thử lại. |
| Tiền của khách | Chưa thu | **Đã thu** |

Dòng cuối là chỗ đau nhất. Nhớ lại thứ tự ở chương 3: giữ hàng ở bước 4, thu tiền ở bước 5, lưu ở bước 7. Mất đoạn kiểm tra
ở bước 4 thì tới bước 7 database mới chặn, và lúc đó tiền đã thu. Nhật ký của test C4 ghi đúng như vậy (đã rút gọn;
đơn trong test còn có 2 áo, nên số tiền là 2.150.000đ):

```text
Thu 2150000 đồng, giao dịch PAY-377a45e7-...
ERROR: new row for relation "stock" violates check constraint "stock_check"
```

Rollback không trả lại được tiền. Đây là cái lưới cuối mà chương 3 nhắc tới: nó cứu được số liệu trong kho, nhưng chặn quá
muộn và không biết giải thích.

Danh sách cũng là một cửa hở. Một dòng `order.getLines().clear()` ở bất cứ đâu cũng biên dịch được. Tác giả chạy thử với một
đơn có 2 áo: đơn còn **0 dòng**, mà tổng tiền vẫn là **400.000đ**. Method `getLines()` trả về chính danh sách bên trong, nên
có `private` cũng không ngăn được.

### Được gì, mất gì

| Được | Bằng chứng |
|---|---|
| Chức năng mới không lách được quy tắc | Tồn 1, giữ 5: `Stock` nhận, `StockItem` ném lỗi ngay |
| Đổi bên trong mà bên ngoài không biết | `StockItem` đang lưu tồn và số giữ. Giả sử đổi sang lưu tồn và khả dụng, người gọi `reserve` không phải sửa |

| Mất | Bằng chứng |
|---|---|
| Class dài hơn | `Stock` 50 dòng, `StockItem` 102 dòng, tính cả chú thích |
| Muốn làm gì mới cũng phải thêm method | Kiểm kê không còn là một dòng `setOnHand` |
| Thư viện quen ghi thẳng vào object thì phải chiều nó | `Stock` có constructor trống và ghi chú "Dành cho Hibernate" |

### Khi nào dùng, khi nào thừa

Hỏi một câu: **có tổ hợp giá trị nào là sai không?**

- Có, như tồn 1 mà giữ 5, hay đơn 0 dòng mà tổng 400.000đ: nên đóng gói.
- Không, như `OrderResponse` chỉ chở dữ liệu ra JSON: để hở là đúng. Một `record` không quy tắc là đủ.

Đóng gói che *dữ liệu* bên trong một object. Còn muốn che cả việc *ai đang làm* thì cần công cụ cuối cùng của chương.

## 6. Interface
<!-- khái niệm: Interface -->

### Chuyện hỏng

Việc số 5: An huỷ một đơn đã trả tiền, đúng lúc cổng thanh toán hỏng nên không hoàn tiền được. Chuyện gì xảy ra với đơn?
Muốn kiểm tra thì phải làm cho cổng hỏng *đúng lúc hoàn tiền*. Nhưng `OrderService` đòi đích danh một class,
`FakePaymentClient`. Vậy chỉ có hai đường, và đường nào cũng gượng.

**Đường thứ nhất: gài sẵn một mật mã** vào chính class đang chạy trong ứng dụng. Repo đang làm vậy, ở
[FakePaymentClient.java](../n-layer/src/main/java/com/example/shop/payment/FakePaymentClient.java):

<!-- trích: n-layer/src/main/java/com/example/shop/payment/FakePaymentClient.java -->
```java
public void refund(String paymentReference, long amount) {
    if (paymentReference.startsWith(NOT_REFUNDABLE_PREFIX)) {
        throw new PaymentUnavailableException("Cổng thanh toán không hoàn được tiền.");
    }
```

Cổng này vốn là đồ giả nên gài được. Tháng sau dùng cổng thật thì không ai cho bạn gài mật mã vào hệ thống của họ.

**Đường thứ hai: giả lập chính class đó**, bằng Mockito như bài tập 3 của chương 3, hoặc bằng một class con ghi đè `refund`.
Làm được. Nhưng bản giả bám vào một class cụ thể, nên đổi cổng thì hỏng luôn cả test. Còn `OrderService` thì vẫn phải sửa,
như ở việc số 1.

### Vì sao nó ra đời

Khi code gọi đích danh một class, nó bám luôn vào cách làm của class đó. Bốn tác giả cuốn *Design Patterns* (1995) đưa ra
lời khuyên nổi tiếng: "lập trình theo interface, đừng lập trình theo bản hiện thực". Mười năm sau, Erich Gamma, một trong
bốn người, giải thích lại: chỉ dựa vào interface thì bạn gỡ được mình ra khỏi cách làm bên trong, và thay được cách làm đó.

### Nó là gì

**Interface là danh sách những việc làm được, không nói làm bằng cách nào.** Class viết ra cách làm gọi là **bản hiện thực**
(*implementation*) của interface đó.

Giống thực đơn ở quán. Khách gọi "bún bò" theo thực đơn. Bếp nấu bằng ga hay bằng than, đổi đầu bếp mấy lần, khách vẫn gọi như cũ.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Giao diện người dùng | Tiếng Anh cũng là *interface*, nhưng đó là thứ An nhìn thấy trên màn hình |
| Từ khoá `interface` | Có từ khoá chưa chắc đã che được gì. `OrderJpaRepository` là một `interface`, mà vẫn để lộ JPA qua những method như `saveAndFlush` |
| Dependency Inversion | Interface là công cụ. Ai viết nó và đặt nó ở đâu mới quyết định chiều phụ thuộc. Chương 5 |

### Trước và sau

Trước, `OrderService` cần đích danh một class:

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
private final FakePaymentClient paymentClient;
```

Sau, ở `clean/without-ddd`, có một interface tên là
[PaymentGateway.java](../clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/gateway/PaymentGateway.java):

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/gateway/PaymentGateway.java -->
```java
public interface PaymentGateway {
    // ...
    ChargeResult charge(String idempotencyKey, long amount, String paymentToken);
    // ...
    void refund(String paymentReference, long amount);
```

Class lo việc huỷ đơn chỉ biết tới thực đơn này:

<!-- trích: clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor/CancelOrderInteractor.java -->
```java
private final PaymentGateway payment;
```

Và có hai "bếp" cùng nấu theo nó:

| Bản hiện thực | Dùng khi | Cách làm |
|---------------|----------|----------|
| `FakePaymentGateway` | Chạy ứng dụng | Trả lời theo `paymentToken` |
| `ScriptedPayment` | Chạy test | Trả lời đúng như test dặn |

Nhờ bản thứ hai, việc số 5 thành một test đọc như lời kể. `shop` là một cửa hàng nhỏ dựng sẵn trong bộ nhớ:

<!-- trích: clean/without-ddd/use-cases/src/test/java/com/example/shop/usecases/OrderLifecycleTest.java -->
```java
@DisplayName("R14: Hoàn tiền lỗi thì đơn vẫn CONFIRMED và vẫn giữ hàng")
void keepsOrderWhenRefundFails() {
    shop.productInStock("AO", 200_000, 10);
    String orderNumber = shop.confirmedOrderWith("AO", 2);
    shop.payment.willBeUnavailable();

    assertThatThrownBy(() -> shop.cancel(orderNumber))
            .isInstanceOf(PaymentUnavailableException.class);

    assertThat(shop.order(orderNumber).status()).isEqualTo(OrderStatus.CONFIRMED);
    assertThat(shop.stockOf("AO").reserved()).isEqualTo(2);
}
```

Dòng thứ ba dặn cổng thanh toán giả vờ hỏng. Không cần mật mã nào.

Nói cho đúng: bản Clean vẫn giữ các mật mã `tok_...` trong `FakePaymentGateway`, vì 67 contract test gọi qua HTTP thì không
thay class bên trong được. Nhưng test cho riêng phần nghiệp vụ thì không cần tới chúng nữa.

### Thử phá

Có `interface` rồi thì thay lúc nào cũng dễ? Thử viết một bản giả của nơi lưu đơn hàng cho `n-layer`, giữ mọi thứ trong bộ
nhớ. Tạo file `n-layer/src/test/java/com/example/shop/InMemoryOrders.java`:

<!-- minh hoạ -->
```java
package com.example.shop;

import com.example.shop.repository.OrderJpaRepository;

class InMemoryOrders implements OrderJpaRepository {}
```

```bash
./gradlew :n-layer:compileTestJava
```

```text
InMemoryOrders.java:5: error: InMemoryOrders is not abstract and does not override
abstract method findSummaries(OrderStatus,Pageable) in OrderJpaRepository
```

Viết xong method đó, compiler đòi method tiếp theo. Tác giả đếm trước giúp bạn: tổng cộng **33 method**. Ba cái do repo này
khai báo, 30 cái còn lại thừa kế từ Spring Data. Ở bản Clean, cùng những việc đó chỉ cần **5 method**, chia vào ba interface
nhỏ: `OrderGateway` (3), `OrderNumberGenerator` (1), `OrderSummaryGateway` (1).

Một thực đơn 33 món mà khách chỉ gọi vài món thì bếp nào thay vào cũng khổ. Interface tốt chỉ ghi những gì **người dùng nó cần**.

Xong thì tự xoá file `InMemoryOrders.java`. Lệnh `git restore` không xoá file mới tạo.

### Được gì, mất gì

| Được | Bằng chứng |
|---|---|
| Thay bản hiện thực mà không sửa người dùng | Ngay trong `n-layer`, tách `PaymentClient` khỏi `FakePaymentClient` chỉ đụng 3 file, 78 test vẫn pass. Từ đó về sau, đổi cổng không phải mở `OrderService` nữa |
| Test nhanh, dựng được tình huống hiếm | 35 test nghiệp vụ của `clean/without-ddd` chạy hết khoảng 0,2 giây, không cần Docker. Tính cả Gradle khởi động là khoảng 2 giây |

| Mất | Bằng chứng |
|---|---|
| Thêm file, và thêm một lần nhảy khi đọc code | Bấm vào `payment.charge` thì tới danh sách việc, chưa tới chỗ làm. Bản Clean có riêng một thư mục 10 file cho những interface như vậy và những thứ đi kèm |
| Bản giả có thể nói dối | `ScriptedPayment` luôn nghe lời. Cổng thật thì không. Chương 7 bàn kỹ |

Dòng "test nhanh" không chỉ nhờ interface. Phần nghiệp vụ của bản đó còn không cần Spring; chương 5 và 6 nói cách làm.

### Khi nào dùng, khi nào thừa

Đây là một interface **thừa**, gặp ở rất nhiều dự án:

<!-- minh hoạ -->
```java
public interface ProductService {
    ProductResponse create(CreateProductRequest request);
    ProductResponse update(String sku, UpdateProductRequest request);
}

public class ProductServiceImpl implements ProductService {
    // ... nơi duy nhất làm hai việc trên, mãi mãi
}
```

Chỉ có một bản, không ai định thay, không che thứ gì khó chịu. Chữ `Impl` là dấu hiệu: không nghĩ ra tên riêng, vì hai thứ
thật ra là một. Mỗi lần thêm method phải sửa hai file mà chẳng được gì.

| Đáng có | Thừa |
|---------|------|
| Bên kia là hệ thống ngoài: cổng thanh toán, email, database | Bên kia là class của chính bạn, cùng chỗ, cùng người sửa |
| Đã có hai bản hiện thực, tính cả bản dùng trong test | Một bản, và `Impl` là tên hay nhất nghĩ ra được |
| Muốn chặn một thứ kỹ thuật lan vào nghiệp vụ | "Dự án nào cũng làm vậy" |

Chưa chắc thì **khoan tạo**. Cũng trong bài phỏng vấn năm 2005, Gamma nói rằng IDE ngày nay tách interface ra sau rất dễ,
nên không cần nghĩ sẵn từ đầu.

## 7. Năm việc, và những ranh giới

Cuối tháng, nhìn lại năm việc đã nhận:

| Việc | Câu trả lời | Ranh giới: thay đổi dừng ở đâu | `n-layer` có chưa |
|------|-------------|--------------------------------|-------------------|
| 1. Đổi cổng thanh toán | Class cho cổng mới, và `OrderService` | Ở một interface như `PaymentGateway`: đổi cổng, nghiệp vụ không phải sửa | **Chưa** |
| 2. Đổi tên trường `status` | 4 file, trong đó hai chỗ compiler không thấy | Ở `OrderResponse`: đổi tên bên trong, JSON của khách không đổi | Có |
| 3. Xuất giao bằng dòng lệnh | Gọi lại `ship`, không chép quy tắc | Ở `GlobalExceptionHandler`: đổi số HTTP, service không phải sửa | Có |
| 4. Kiểm kê kho | Object tồn kho phải tự chặn cặp số vô lý | Ở các method của `StockItem`: đổi quy tắc hay cách lưu tồn, người gọi không phải sửa | **Chưa** |
| 5. Huỷ đơn đúng lúc cổng hỏng | Đơn vẫn `CONFIRMED`, hàng vẫn giữ | Như việc 1: đưa cổng giả vào test, nghiệp vụ không phải sửa | **Chưa** |

Cột thứ ba là ý chính của chương. **Phần lớn việc của kiến trúc là chọn xem nên đặt ranh giới ở đâu.** Phụ thuộc và độ dính
cho biết chỗ nào cần một ranh giới. Tách mối bận tâm, đóng gói và interface là ba cách để dựng nó.

`PaymentGateway` và `StockItem` bạn vừa đọc là của hai bản Clean. Trong `n-layer` thì ba việc còn thiếu ranh giới. Việc 4 bạn
sẽ tự dựng ở bài tập 4. Việc 1 và 5 vướng ở cùng một dòng. Hãy soi dòng đó bằng cả năm từ:

<!-- trích: n-layer/src/main/java/com/example/shop/service/OrderService.java -->
```java
private final FakePaymentClient paymentClient;
```

| Khái niệm | Nói gì về dòng này |
|-----------|--------------------|
| Phụ thuộc | `OrderService` cần `FakePaymentClient`. Chiều ngược lại thì không |
| Độ dính | Đổi cổng thì phải mở class giữ quy tắc. Độ gắn kết cũng kém: chỉ 2 trong 9 method dùng tới nó |
| Tách mối bận tâm | Việc gọi cổng đã nằm riêng một class. Chỗ này làm tốt |
| Đóng gói | Cổng nhớ kết quả theo key trong một trường `private` không có getter. Chỗ này cũng tốt |
| Interface | Chưa có, nên đổi cổng là phải sửa `OrderService` |

Vậy cứ thêm một interface là xong? Gần xong. Bạn sẽ làm việc đó ở bài tập 3, và vướng một câu hỏi: interface ấy **ai viết,
và đặt ở đâu**? Đặt cạnh cổng thanh toán, hay đặt cạnh nghiệp vụ? Nghe như chuyện xếp thư mục, nhưng đó là chìa khoá chung
của cả ba kiến trúc. Chương 5 bắt đầu từ đó.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Chỉ nhìn `import` để kết luận class "sạch" | Bỏ sót phụ thuộc gián tiếp, như JPA trong `OrderService` | Thử bỏ thư viện đó đi rồi biên dịch |
| Tin rằng biên dịch được là đổi tên xong | Vỡ lúc khởi động: tên nằm trong chuỗi truy vấn, hoặc thành tên cột | Tìm cả chữ, và có ít nhất một test khởi động ứng dụng |
| Bấm "generate getters and setters" cho mọi trường | `private` mất ý nghĩa, ai cũng đổi được | Chỉ tạo getter khi có người cần đọc; thay setter bằng method có tên |
| Mỗi service một interface kèm một `Impl` | Gấp đôi số file, không được gì | Tạo khi có bản thứ hai, hoặc khi đứng ở ranh giới với hệ thống ngoài |
| Tách class cho nhỏ mà không hỏi "cái này đổi vì ai?" | Nhiều file hơn, mà một yêu cầu vẫn phải sửa hết | Lấy ba yêu cầu gần nhất ra đếm |

## Bài tập

Bài nào sửa code thì làm xong chạy `git restore n-layer`, và xoá file bạn đã thêm nếu có.

1. **Đếm phụ thuộc.** Chạy lệnh đếm `import` ở mục 2 cho `InventoryService` và `ProductService`. Class nào cần Spring nhiều hơn? Mở các dòng `import` đó ra: dòng nào cho
   thấy class đang lo chuyện của database?
2. **Đổi tên, đoán trước.** Trong `Stock`, đổi trường `reserved` thành `held`, cùng getter và setter, sửa bằng tay. Trước khi làm, viết ra: compiler báo ở những
   file nào, và còn chỗ nào compiler không thấy? Rồi làm thật, chạy `./gradlew :n-layer:test --tests '*Stock*'`.
3. **Tách một interface.** Trong package `payment` của `n-layer`, tạo interface `PaymentClient` có hai method `charge` và `refund`, cho `FakePaymentClient` hiện thực nó, và cho `OrderService` dùng nó. Chạy cả 78
   test. Bạn sửa mấy file? `OrderService` còn phụ thuộc gì vào package `payment` không? (Chương 5 sẽ dời interface này đi chỗ khác.)
4. **Đóng gói `Stock`.** Vẫn ở `n-layer`: bỏ cả `setOnHand` lẫn `setReserved`, thay bằng bốn method `receive`, `reserve`, `release`, `deduct`, và để `reserve` tự từ chối khi không đủ hàng. `InventoryService` ngắn đi hay
   dài ra? Vòng `for` kiểm tra trước giờ không còn, sao quy tắc R10 (giữ đủ cả đơn, hoặc không giữ gì) vẫn đúng?

## Tự kiểm tra

1. `OrderService` không có dòng `import` nào của JPA. Vì sao bỏ JPA thì nó vẫn không biên dịch được?
2. Độ dính và độ gắn kết khác nhau ở điểm nào? Ta muốn cái nào cao, cái nào thấp?
3. Vì sao đổi tên cột chỉ sửa 2 file, còn đổi tên trường trong Java lại sửa 4 file? Ranh giới nào giữ cho JSON của khách không đổi?
4. Một class có mọi trường là `private`, kèm đủ getter và setter. Nó đã được đóng gói chưa? Nêu một ví dụ.
5. `OrderJpaRepository` cũng là interface. Vì sao viết bản giả cho nó khó hơn hẳn so với `OrderGateway`?

Đáp án: [phụ lục đáp án, chương 4](phu-luc-dap-an.md#chương-4).

## Đọc thêm

- D. L. Parnas, "On the Criteria To Be Used in Decomposing Systems into Modules", *Communications of the ACM*, tháng 12/1972. Chỉ sáu trang, và vẫn dễ đọc.
- Edsger W. Dijkstra, [EWD447, "On the role of scientific thought"](https://www.cs.utexas.edu/~EWD/transcriptions/EWD04xx/EWD447.html), 1974.
- Erich Gamma trả lời phỏng vấn: [Design Principles from Design Patterns](https://www.artima.com/articles/design-principles-from-design-patterns), 2005.
- Về Larry Constantine: [trang tiểu sử của IEEE Computer Society](https://history.computer.org/pioneers/constantine.html). Tác giả chưa đọc được bản gốc bài "Structured Design"; năm và tên
  người trong mục 3 lấy từ trang này.
