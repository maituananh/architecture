# Chương 20: Vẽ ranh giới aggregate

## Mục tiêu

Đọc xong chương này, bạn:
- hỏi được sáu câu để vẽ ranh giới cho một bài toán mới;
- phân biệt được luật phải đúng ngay với luật được phép đúng trễ;
- so được nhiều cách chia cùng một bài toán, mỗi cách được gì và hỏng ở đâu;
- nhận ra một aggregate phình to và tách được nó;
- biết repo đang phá lời khuyên nào, và cái giá.

| Câu hỏi | Mục |
|---------|-----|
| Ranh giới là gì, vẽ to quá thì hỏng thế nào? | 1 |
| Luật nào phải đúng ngay? | 2 |
| Vẽ theo trình tự nào? | 3 |
| Tồn kho của cửa hàng chia ra sao? | 4 |
| Aggregate phình to trông ra sao? | 5 |
| Khi nào ranh giới sai, khi nào được phá lệ? | 6 |
| Ghi quyết định ra giấy thế nào? | 7 |

```mermaid
flowchart LR
    accTitle: Từ luật đến ranh giới, rồi kiểm cái giá
    N{"Luật phải<br/>đúng ngay?"} -->|"không"| T["Tách,<br/>đúng trễ"]
    N -->|"có"| C{"Gom lại<br/>quá đắt?"}
    C -->|"không"| G["Một<br/>aggregate"]
    C -->|"có"| X["Tách, giữ bằng<br/>một transaction"]
    classDef k fill:#fff3cd,stroke:#8a6d1d
    class N,C k
```

## 1. Ranh giới aggregate: một Product ôm mọi thứ
<!-- khái niệm: Ranh giới aggregate -->

### Chuyện hỏng

Vaughn Vernon mở loạt bài *Effective Aggregate Design* bằng một nhóm làm phần mềm quản lý dự án. Đọc câu "sản phẩm *có* nhiều hạng
mục, nhiều bản phát hành, nhiều đợt làm việc", nhóm gom tất cả vào một aggregate `Product`. Kể lại bằng chuyện cửa hàng thì
thế này.

Cửa hàng "có" sản phẩm, sản phẩm "có" giá, tồn kho, đánh giá của khách và lịch khuyến mãi. Thế là:

<!-- minh hoạ -->
```java
public class Product {                      // aggregate root
    private Money price;
    private long onHand;
    private final List<Review> reviews;     // lớn mãi
    private final List<Promotion> promotions;
    private long version;                   // một số cho tất cả
}
```

Người phụ trách giá và thủ kho cùng mở áo thun, đang ở phiên bản 1. Người phụ trách giá đổi giá rồi lưu: phiên bản thành 2. Thủ kho nhập thêm 50 cái
rồi lưu: bị từ chối, vì bản trên tay đã cũ. Đổi giá và nhập hàng chẳng liên quan gì nhau. (Chuyện này giả định màn hình gửi kèm
số phiên bản đã đọc; API của repo thì chưa nhận nó, chương 21 nói chỗ đó.)

Vernon gọi nguyên nhân là **invariant giả**: ràng buộc do lập trình viên tự đặt ra khi vẽ object, không phải luật của nghiệp
vụ. Không có luật nào nói giá và số tồn phải đổi cùng nhau.

Còn một hậu quả nữa: áo bán lâu năm có hàng nghìn đánh giá, và mỗi lần nạp `Product` để đổi giá có nguy cơ kéo cả đống đó
lên theo.

### Vì sao nó ra đời

Chương 19 đã nói aggregate là gì, một nhóm object luôn đúng cùng nhau và chỉ có một cửa vào, và đã đưa bốn bước vẽ ranh giới.
Vẫn còn chỗ dễ trượt: object nào cũng nối với object khác, đơn nối sản phẩm, sản phẩm nối tồn kho. Vẽ theo dây nối thì cả
cửa hàng là một nhóm. Chương này học cách biết ranh giới đã vẽ là to quá hay nhỏ quá.

### Nó là gì

**Ranh giới aggregate** là đường chia object nào ở trong một aggregate, object nào ở ngoài. Ở trong thì được nạp và lưu cùng
nhau, luật của nhóm đúng ngay khi transaction xong, và chung một khoá hay một số phiên bản. Ở ngoài thì chỉ được giữ bằng mã,
và bình thường được đổi riêng. Khi một transaction phải sửa nhiều aggregate (mục 4 và 6) thì đó là cố ý, không làm chúng nhập
thành một.

Giống hồ sơ kẹp chung một kẹp: giấy trong kẹp đi cùng nhau, ai lấy là lấy cả kẹp. Giấy ở kẹp khác thì chỉ được ghi số hồ sơ.

### Đừng nhầm với

| Dễ nhầm với | Khác ở chỗ |
|-------------|------------|
| Bounded Context | Chia theo nghĩa của từ, to hơn nhiều. Một context chứa nhiều aggregate |
| Khoá ngoại giữa hai bảng | Hai bảng nối nhau không có nghĩa là thuộc một aggregate |
| Package, module | Là cách xếp file. Hai aggregate nằm chung package được |

### Trước và sau

Trước là `Product` ở trên, một số phiên bản cho mọi thứ. Sau thì tách theo luật thật, thứ gì không chung luật với giá thì ra ngoài:

<!-- minh hoạ -->
```java
public class Product {                      // đổi giá chỉ đụng nhóm này
    private Money price;
    private long version;                   // kiểm lúc lưu
}

public class StockItem {                    // nhập hàng, giữ hàng chỉ đụng nhóm này
    private final Sku sku;                  // giữ mã, không giữ Product
    private long onHand;
    private long reserved;                  // không có version: giữ bằng khoá dòng (chương 21)
}

public class Review {
    private final Sku sku;
    // ...
}
```

Người phụ trách giá và thủ kho giờ không đụng chung dữ liệu nào, nên không ai bị từ chối vì người kia. Các bản `with-ddd` của
repo cũng tách như vậy: `Product` được kiểm số phiên bản lúc lưu, còn `StockItem` thì khoá dòng trước khi đọc. Mục 5 làm lại
việc tách này trên `Order`.

### Được gì, mất gì

Đây là cái được và mất của việc **chia nhỏ**.

| Được | Ví dụ |
|------|-------|
| Hai việc không liên quan không làm nhau lỗi | Đổi giá không còn làm hỏng việc nhập hàng |
| Nạp ít dữ liệu | Đổi giá không kéo theo đánh giá của khách |

| Mất | Ví dụ |
|-----|-------|
| Càng chia nhỏ, càng nhiều luật trải trên nhiều nhóm | Tồn kho chia theo mặt hàng thì R10, giữ đủ cho cả đơn, phải nhờ một transaction bọc nhiều `StockItem` (mục 4) |
| Một màn hình phải đọc nhiều nhóm | Trang sản phẩm đọc giá, tồn và đánh giá ba lần |

### Khi nào dùng, khi nào thừa

**Phải nghĩ** mỗi khi đã làm aggregate mà có nhiều người cùng sửa, hoặc dữ liệu bên trong lớn dần.

**Thừa khi** phần đó không có luật nào phải giữ, chỉ thêm, xem, sửa, xoá. Không cần aggregate thì không có ranh giới để vẽ.

Muốn vẽ đúng thì phải biết luật nào cần đúng ngay.

## 2. Phải đúng ngay, hay được đúng trễ

Chương 19 đã kể bốn lời khuyên của Vernon. Lời đầu, "gom theo invariant thật", đòi bạn phân biệt được hai loại luật:

- **Đúng ngay:** transaction kết thúc thì luật đã đúng. Ví dụ: tổng tiền khớp các dòng.
- **Đúng trễ** (nhất quán cuối cùng; chương 4 kể tên, chương 36 học kỹ): được phép lệch một lúc rồi đuổi kịp. Ví dụ: điểm thưởng tới sau đơn vài giây.

Vernon đưa một câu hỏi để phân xử, và ghi công nó cho một lần bàn với Eric Evans. Diễn đạt lại: **làm cho dữ liệu khớp nhau
là việc của ai?** Nếu là việc của chính người đang thao tác thì cho đúng ngay. Nếu là việc của người khác, hay của hệ thống,
thì cho phép trễ. Vernon cũng nói câu hỏi này không phải lúc nào cũng phân xử xong.

Đem hỏi cửa hàng:

| Việc | Ai lo cho khớp | Kết luận |
|------|----------------|----------|
| Thêm dòng, tổng phải đổi theo | Người đang đặt, nhìn thấy ngay | Đúng ngay |
| Xác nhận đơn, hàng phải được giữ | Người bấm xác nhận | Đúng ngay: phải biết còn hàng trước khi mất tiền |
| Xác nhận đơn, khách được cộng điểm | Hệ thống | Trễ được |
| Bán xong, báo cáo doanh thu tăng | Hệ thống, người khác đọc | Trễ được |

Dòng thứ hai là chỗ còn cãi được. Một cửa hàng khác có thể nhận đơn trước, báo "đang kiểm kho", rồi trả lời sau. Đó là câu
hỏi cho người làm nghiệp vụ, không phải cho lập trình viên tự quyết.

## 3. Sáu bước

Sách xếp các ý trên thành một trình tự để làm khi gặp bài mới, là bản mở rộng của bốn bước ở cuối chương 19. Đây là cách trình
bày của sách, không phải một quy trình chuẩn có tên.

1. **Liệt kê luật** (chương 18).
2. Với mỗi luật: **cần nhìn dữ liệu nào** để kiểm?
3. **Phải đúng ngay không?**
4. **Việc đó của ai?** Dùng để phân xử khi bước 3 còn lưỡng lự.
5. **Ước lượng độ lớn:** một lần nạp bao nhiêu dòng dữ liệu, và có lớn mãi không?
6. **Ai tranh nhau:** những thao tác nào cùng lúc đụng vào một aggregate?

Làm trọn cho tồn kho:

| Bước | Kết quả |
|------|---------|
| 1. Luật | R9: `0 ≤ đang giữ ≤ tồn thật`. R10: giữ đủ cho cả đơn, hoặc không giữ gì |
| 2. Dữ liệu | R9 cần hai con số của *một* mặt hàng. R10 cần mọi mặt hàng của *một* đơn |
| 3. Đúng ngay? | R9: phải, sai là bán lố. R10: phải |
| 4. Việc của ai? | Của lần xác nhận đang chạy |
| 5. Độ lớn | Mỗi mặt hàng một dòng, hai con số. Không lớn thêm theo thời gian |
| 6. Ai tranh nhau | Mọi người cùng mua một mặt hàng |

Phạm vi mà luật phải đúng ngay trong một transaction gọi là **ranh giới nhất quán** (consistency boundary). Vernon coi aggregate
và ranh giới nhất quán theo transaction là một.

Đọc bước 2: R9 nằm gọn trong một mặt hàng, nên `StockItem` theo mã là một aggregate. R10 trải trên nhiều mặt hàng. Muốn nó
nằm trong một aggregate thì aggregate đó phải ôm mọi mặt hàng. Mục sau so cái giá. (Chương 24, bước 9, đi lại sáu bước này cho lịch
của một tiệm cho thuê xe.)

## 4. Bốn cách chia tồn kho

### Bốn hình

**A. Đơn ôm luôn tồn kho:** mỗi đơn giữ bản tồn kho của mặt hàng nó mua, và ghi lại khi lưu đơn.

```mermaid
flowchart LR
    accTitle: Phương án A, hai đơn cùng ôm một mặt hàng
    O1["Đơn 1<br/>+ tồn áo"] --> R[("dòng tồn áo")]
    O2["Đơn 2<br/>+ tồn áo"] --> R
```

**B. Một `Warehouse` cho mọi hàng:** một object ôm mọi mặt hàng.

```mermaid
flowchart LR
    accTitle: Phương án B, mọi đơn đi qua một Warehouse
    O1["Đơn mua áo"] --> W["Warehouse"]
    O2["Đơn mua quần"] --> W
    W --> A["áo"]
    W --> Q["quần"]
```

**C. `StockItem` theo mã hàng:** cách của repo.

```mermaid
flowchart LR
    accTitle: Phương án C, mỗi mặt hàng một aggregate
    O1["Đơn mua áo"] --> A["StockItem áo"]
    O2["Đơn mua quần"] --> Q["StockItem quần"]
```

**D. Mỗi lượt giữ hàng là một aggregate:** một lượt là một mặt hàng của một đơn. Không có con số "đang giữ"; muốn biết thì cộng
các lượt.

```mermaid
flowchart LR
    accTitle: Phương án D, mỗi lượt giữ là một bản ghi riêng
    O1["Đơn 1"] --> G1["Lượt giữ 1"]
    O2["Đơn 2"] --> G2["Lượt giữ 2"]
    G1 -.->|"cộng lại"| S[("còn bao nhiêu?")]
    G2 -.-> S
```

### Thử thật

Lập luận dễ sai, nên tác giả chạy thử bằng SQL trên một PostgreSQL 16 tạm, hai cửa sổ `psql`. Bạn làm theo được:

```bash
docker run -d --name thu-ranh-gioi -e POSTGRES_PASSWORD=thu postgres:16-alpine
docker exec -it thu-ranh-gioi psql -U postgres     # mở hai cửa sổ, mỗi cửa sổ gõ lại lệnh này
```

Chuẩn bị, mỗi mặt hàng còn đúng một cái:

<!-- minh hoạ -->
```sql
create table stock (sku text primary key, on_hand int not null, reserved int not null,
                    check (reserved >= 0 and reserved <= on_hand));
insert into stock values ('AO-THUN', 1, 0), ('QUAN-JEAN', 1, 0);
create table warehouse (id int primary key);
insert into warehouse values (1);
create table reservations (order_number text, sku text, quantity int);
```

**A, hai đơn cùng mua cái áo cuối.** Gõ xen kẽ: cửa sổ 1 đọc, cửa sổ 2 đọc, cửa sổ 1 ghi, cửa sổ 2 ghi.

<!-- minh hoạ -->
```sql
begin;
select reserved from stock where sku = 'AO-THUN';      -- cả hai đều thấy 0
update stock set reserved = 1 where sku = 'AO-THUN';   -- "0 cũ cộng 1"
commit;
```

Câu `update` của cửa sổ 2 sẽ đứng. Gõ `commit` ở cửa sổ 1, nó chạy tiếp và ghi đè: nó có chờ, nhưng chờ sau khi đã đọc số
cũ. Sau đó `commit` ở cửa sổ 2. Không cửa sổ nào báo lỗi. Cả hai đơn đều tin mình đã giữ được áo, mà `reserved` chỉ là 1. Ràng buộc `check` không thấy gì vì
con số ghi xuống vẫn hợp lệ. Khoá hay số phiên bản đặt trên *đơn* cũng không giúp: hai đơn khác nhau.

**B và C, một người mua quần trong lúc đơn mua áo chưa xong.** Cửa sổ 1 khoá rồi để đó; cửa sổ 2 đặt giới hạn chờ một giây.

<!-- minh hoạ -->
```sql
-- cửa sổ 1, phương án B
begin;
select * from warehouse where id = 1 for update;
-- cửa sổ 2
set lock_timeout = '1s';
select * from warehouse where id = 1 for update;

-- làm lại cho phương án C
-- cửa sổ 1
commit;                                          -- thả khoá của phương án B
begin;
select * from stock where sku = 'AO-THUN' for update;
-- cửa sổ 2
select sku from stock where sku = 'QUAN-JEAN' for update;
-- cửa sổ 1
commit;
```

Ở B, người mua quần nhận lỗi này sau một giây. Ở C thì câu lệnh trả về ngay.

```text
ERROR:  canceling statement due to lock timeout
CONTEXT:  while locking tuple (0,1) in relation "warehouse"
```

("tuple" là một dòng trong bảng).

**C, hai đơn cùng mua áo.** Đây mới là chỗ C chặn bán lố. Đặt lại số đang giữ, rồi cả hai cùng xin khoá trước khi đọc:

<!-- minh hoạ -->
```sql
-- cửa sổ 1
update stock set reserved = 0;
begin;
select reserved from stock where sku = 'AO-THUN' for update;    -- đọc 0
-- cửa sổ 2
reset lock_timeout;
begin;
select reserved from stock where sku = 'AO-THUN' for update;    -- đứng chờ
-- cửa sổ 1
update stock set reserved = 1 where sku = 'AO-THUN';
commit;                                                          -- cửa sổ 2 chạy tiếp, đọc ra 1
-- cửa sổ 2
commit;
```

Cửa sổ 2 chỉ đọc được sau khi cửa sổ 1 đã xong, nên nó thấy số mới và biết là hết hàng. B và C giữ được R9 vì khoá đặt trên
đúng dòng chứa con số tồn, và được lấy *trước khi đọc*. Ở A, đơn mang theo bản chép của con số và đọc không khoá. Muốn khoá
dòng tồn trước khi đọc thì dòng tồn phải là một thứ được nạp và khoá riêng, tức là đã thành C.

**D, hai đơn cùng ghi một lượt giữ.** Gõ ở cả hai cửa sổ, cửa sổ nào cũng chèn xong rồi mới `commit`:

<!-- minh hoạ -->
```sql
begin;
insert into reservations
select 'DH-1', 'AO-THUN', 1                    -- cửa sổ 2 ghi 'DH-2'
where (select coalesce(sum(quantity), 0) from reservations where sku = 'AO-THUN') + 1
      <= (select on_hand from stock where sku = 'AO-THUN');
commit;
```

Cả hai câu chèn đều thành công, tổng đã giữ là 2 trong khi tồn thật là 1.

**Mức cô lập** là mức database che các transaction đang chạy khỏi nhau. Mức mặc định của PostgreSQL (`read committed`) chỉ cho
một transaction thấy những gì người khác đã `commit`, nên không bên nào thấy lượt giữ của bên kia. Mức cao nhất
(`serializable`) bảo đảm kết quả như thể các transaction chạy lần lượt, và báo lỗi cho bên nào không bảo đảm được.

Xong thì xoá database tạm: `docker rm -f thu-ranh-gioi` (làm bài tập 4 trước nếu muốn).

### Bảng chấm

| Tiêu chí | A. Đơn ôm tồn | B. `Warehouse` | C. `StockItem` | D. Lượt giữ |
|----------|----------------|----------------|----------------|-------------|
| Giữ được R9? | **Không** | Được | Được | **Không**, nếu không chặn thêm |
| Giữ R10 bằng gì | Một transaction, nhưng con số đã sai | Một object | Một transaction, nhiều aggregate | Một transaction, nhiều aggregate |
| Ai phải chờ ai | Chỉ chờ lúc ghi, sau khi đã đọc: quá muộn | **Mọi đơn chờ nhau** | Người mua cùng mặt hàng | Không ai khi không chặn; chặn thì phải chờ hoặc chạy lại |
| Tồn kho phải nạp khi xác nhận | Tồn các mặt hàng của đơn | **Cả kho** | Một dòng mỗi mặt hàng | Mọi lượt giữ của các mặt hàng đó, để cộng |
| Số aggregate phải lưu khi xác nhận đơn `k` mặt hàng | 1 | 2 | `1 + k` | `1 + k` |
| Độ khó | Dễ viết, sai âm thầm | Dễ | Phải khoá theo một thứ tự (chương 21) | Khó: phải có cách chặn hoặc sửa sai |

Không cách nào thắng ở mọi hàng. A lưu ít aggregate nhất. B giữ R10 ngay trong một object và không phải lo thứ tự khoá. C chỉ
bắt người mua cùng mặt hàng chờ nhau, đổi lại phải giữ R10 bằng transaction: `InventoryService` sửa lần lượt các `StockItem`,
thiếu một mặt hàng thì ném lỗi và cả transaction rollback. Repo chọn C.

Đừng coi D là sai hẳn. Khi rất nhiều người giành một mặt hàng, và nghiệp vụ chấp nhận bán lố đôi chút rồi xin lỗi, hoàn
tiền, thì D đáng cân nhắc. Repo chưa đo tải nào, nên không biết ngưỡng đó ở đâu.

Quyết định này được ghi ở [ADR 009](adr/009-ranh-gioi-aggregate.md).

## 5. Aggregate phình to

Cái bẫy của mục 1, lần này trên `Order`. Người ta hay gọi một aggregate ôm mọi thứ là **God Aggregate**.

### Trước

<!-- minh hoạ -->
```java
public class Order {
    private Customer customer;        // hồ sơ khách: tên, email, điểm, sổ địa chỉ
    private List<OrderLine> lines;
    private Shipment shipment;        // đơn vị giao, mã vận đơn, lịch sử vị trí
    private Payment payment;          // các lần thử thẻ, hoàn tiền
    private long version;

    public void changeCustomerPhone(String phone) { /* ... */ }
    public void addTrackingEvent(TrackingEvent event) { /* ... */ }
}
```

Chuyện hỏng cụ thể:
- Đơn vị giao báo vị trí mới, phiên bản của đơn tăng, và khách đang bấm huỷ nhận lỗi "dữ liệu vừa bị người khác thay đổi".
- Mỗi đơn cầm một bản `Customer`. Hai đơn của cùng một người sửa số điện thoại thì bản nào thắng?
- Muốn thêm một dòng mà phải nạp cả lịch sử vị trí.

### Tách từng bước

**Bước 1: hỏi từng luật cần gì.** R1, R2, R4, R7, R8 cần các dòng và trạng thái đơn. Không luật nào trong số đó cần lịch sử vị
trí hay điểm của khách.

**Bước 2: tách khách hàng.** Đơn giữ mã khách, và chép những gì phải đứng yên theo đơn, như địa chỉ giao lúc đặt.

**Bước 3: tách vận chuyển.** `Shipment` thành aggregate riêng, giữ mã đơn. Vị trí mới chỉ sửa `Shipment`.

**Bước 4: tách thanh toán.** Mỗi lần thử thẻ là một bản ghi riêng; đơn chỉ giữ mã tham chiếu của lần thu được. Repo đã làm
vậy với `PaymentAttempt`.

### Sau

<!-- minh hoạ -->
```java
public class Order {
    private final OrderNumber number;
    private final CustomerId customerId;
    private final Address shippingAddress;   // chép lúc đặt
    private final List<OrderLine> lines;
    private OrderStatus status;
    private String paymentReference;
}

public class Shipment {
    private final ShipmentId id;
    private final OrderNumber orderNumber;   // giữ mã, không giữ Order
    private final List<TrackingEvent> history;
}
```

### Các phương án đã cân nhắc

| Cách khác | Vì sao không chọn |
|-----------|-------------------|
| Giữ một `Order` ôm tất cả, chỉ đổi cách khoá, ví dụ mỗi phần một số phiên bản | Nạp vẫn nặng, và luật nào đụng dữ liệu nào vẫn không rõ |
| Mỗi bảng một aggregate | Tổng tiền và luật "đã xác nhận thì không sửa dòng" không còn ai giữ |

Cách làm ở đây là tách theo luật: dữ liệu nào cùng phải đúng ngay thì ở chung.

### Được gì, mất gì

- **Được:** đơn vị giao và khách không còn làm nhau lỗi; đơn nạp nhẹ; hồ sơ khách chỉ có một bản.
- **Mất:** màn hình "đơn kèm vận đơn" phải đọc hai lần; luật như "đơn đã huỷ thì không được giao" giờ trải trên hai
  aggregate, phải có chỗ khác kiểm, và có thể lệch trong một lúc.

## 6. Dấu hiệu sai, và khi nào được phá lệ

### Dấu hiệu

| Bạn thấy | Có thể là |
|----------|-----------|
| Lỗi xung đột giữa hai người làm hai việc không liên quan | Aggregate quá to |
| Sửa một mẩu mà đọc hàng nghìn dòng | Aggregate quá to |
| Một transaction hay phải sửa nhiều aggregate | Ranh giới vẽ chưa đúng, hoặc một thao tác đang ôm nhiều việc |
| Một luật phải viết ở service vì không object nào đủ dữ liệu | Ranh giới quá nhỏ, luật được phép trễ, hoặc đã cân nhắc và giữ bằng transaction như R10 |

### Phá lệ

Lời khuyên "một transaction sửa một aggregate" là mặc định, không phải điều cấm. Vernon nêu bốn lý do để làm khác các lời
khuyên của ông. Ba lý do đầu trong bảng là để phá đúng lời này; lý do cuối phá một lời khuyên khác:

| Lý do (diễn đạt lại) | Ví dụ |
|----------------------|-------|
| Tiện cho người dùng màn hình | Nhập một lượt nhiều object mới rồi bấm lưu một lần; mỗi cái tự giữ luật của mình |
| Thiếu cơ chế kỹ thuật để làm đúng trễ | Không có hàng đợi tin, không có tác vụ nền |
| Chính sách bắt dùng một transaction toàn cục | Một transaction chung cho nhiều hệ thống |
| Hiệu năng đọc | Lý do này để phá lời khuyên *khác*: giữ thẳng object thay vì giữ mã |

**Repo đang phá lệ ở đâu:** xác nhận, huỷ và xuất giao đơn sửa `Order` và `k` `StockItem` trong một transaction. Với xác nhận,
câu hỏi ở mục 2 cũng nghiêng về đúng ngay: người bấm cần biết có giữ được hàng không. Với huỷ đơn đã xác nhận và xuất giao thì
lý lẽ đó yếu hơn, chủ yếu còn lý do kỹ thuật: repo cố ý không dùng hàng đợi tin, cho bài toán đơn giản. Cái giá là hai context
chung một database (ADR 008). Bản làm đúng lời khuyên trông ra sao là chuyện của chương 36.

## 7. Aggregate Design Canvas

Nhóm DDD Crew làm một mẫu một trang tên *Aggregate Design Canvas* để cả nhóm cùng điền khi thiết kế. Nó có chín ô. Dưới đây
là chín ô đó, điền cho `Order` của repo, viết bằng lời của sách.

| Ô | `Order` |
|---|---------|
| 1. Tên | `Order` |
| 2. Mô tả | Đơn và các dòng. Gom vì R2, R4, R7, R8 cần mọi dòng cùng trạng thái. Cái giá: hai người sửa hai dòng vẫn đụng nhau |
| 3. Trạng thái và chuyển | `DRAFT` → `CONFIRMED` → `SHIPPED` → `DELIVERED`. Bị từ chối thẻ: `PAYMENT_FAILED`, được xác nhận lại. Huỷ (`CANCELLED`) được từ `DRAFT`, `PAYMENT_FAILED`, `CONFIRMED` |
| 4. Invariant phải giữ | R1, R2, R3, R4, R7, R8 |
| 5. Chính sách sửa lệch | Không có: không luật nào của đơn được nới |
| 6. Lệnh nhận vào | `createDraft`, `addLine`, `removeLine`, `confirm`, `markPaymentFailed`, `ship`, `deliver`, `cancel` |
| 7. Sự kiện phát ra | `OrderConfirmed`, `OrderCancelled` ở `hexagonal/with-ddd`; bản Clean và Onion không phát |
| 8. Tần suất | *Giả định:* mỗi đơn vài lệnh trong đời; hiếm khi hai người sửa cùng lúc |
| 9. Độ lớn | *Giả định:* thường dưới 10 dòng. Repo không chặn số mặt hàng khác nhau |

"Sự kiện" là một thông báo rằng một việc đã xảy ra; chương 36 dạy kỹ. Ô 8 và 9 của repo là phỏng đoán, vì chưa có số liệu
thật. Mẫu gốc đo độ lớn bằng số sự kiện của mỗi object; ở đây sách đo bằng số dòng dữ liệu.

Mẫu trống để bạn chép:

| Ô | Câu hỏi để điền |
|---|-----------------|
| 1. Tên | Nghiệp vụ gọi nó là gì? |
| 2. Mô tả | Lo việc gì? Vì sao vẽ ranh giới ở đây, đánh đổi gì? |
| 3. Trạng thái và chuyển | Có những trạng thái nào, đi từ đâu sang đâu được? |
| 4. Invariant phải giữ | Luật nào phải đúng ngay? |
| 5. Chính sách sửa lệch | Luật nào được nới, và khi lệch thì sửa thế nào? |
| 6. Lệnh nhận vào | Người ta bảo nó làm gì? |
| 7. Sự kiện phát ra | Sau mỗi lệnh, ai cần biết điều gì đã xảy ra? |
| 8. Tần suất | Bao nhiêu lệnh, bao nhiêu người cùng lúc? |
| 9. Độ lớn | Một object lớn tới đâu, có lớn mãi không? |

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Vẽ theo câu "A có nhiều B" | Invariant giả, khối to | Vẽ theo luật |
| Chia thật nhỏ rồi không biết luật nào giữ ở đâu | Bán lố, số liệu lệch | Mỗi luật chỉ ra được nơi giữ |
| Tin khoá trên đơn bảo vệ được tồn kho | Hai đơn cùng giữ món cuối | Bảo vệ ở aggregate mà luật thuộc về |
| Cho đúng trễ mà không hỏi nghiệp vụ | Khách mất tiền cho hàng không có | Hỏi "việc đó của ai", hỏi người làm nghiệp vụ |
| Điền số tần suất và độ lớn như số đo thật | Quyết định dựa trên phỏng đoán | Ghi rõ "giả định" |

## Bài tập

1. **Sáu bước cho rạp phim.** Một suất chiếu có 100 ghế. Một ghế không bán hai lần. Một lượt mua tối đa 8 ghế, được đủ cả
   hoặc không được ghế nào. Mua xong thì được cộng điểm. Làm đủ sáu bước ở mục 3 và nói bạn chọn aggregate nào.
2. **Tách đôi `StockItem`.** Đồng nghiệp đề xuất `OnHand` (tồn thật) và `Reservation` (đang giữ) thành hai aggregate, vì
   "nhập hàng và giữ hàng là việc của hai người". Bạn trả lời sao?
3. **Canvas.** Điền chín ô cho
   [StockItem](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java) của `clean/with-ddd`.
4. **Cứu phương án D.** Gõ `delete from reservations;`, rồi chạy lại thí nghiệm D, đổi `begin;` ở cả hai cửa sổ thành
   `begin isolation level serializable;`. Chuyện gì xảy ra, và code gọi phải làm gì thêm?

## Tự kiểm tra

1. "Invariant giả" là gì?
2. Câu hỏi "việc đó của ai" dùng để quyết định điều gì?
3. Vì sao phương án A để lọt bán lố dù có ràng buộc `check`?
4. Phương án B thắng phương án C ở tiêu chí nào?
5. Repo phá lời khuyên nào, ở những thao tác nào?

Đáp án: [phụ lục đáp án, chương 20](phu-luc-dap-an.md#chương-20).

## Đọc thêm

- Cùng chỗ này ở ba bản `with-ddd`: `StockItem` ([Clean](../clean/with-ddd/entities/src/main/java/com/example/shop/inventory/domain/StockItem.java), [Hexagonal](../hexagonal/with-ddd/domain/src/main/java/com/example/shop/inventory/domain/StockItem.java), [Onion](../onion/with-ddd/domain-model/src/main/java/com/example/shop/inventory/domain/StockItem.java)).
- Vaughn Vernon, *Effective Aggregate Design*,
  [phần 1](https://dddcommunity.org/wp-content/uploads/files/pdf_articles/Vernon_2011_1.pdf),
  [phần 2](https://dddcommunity.org/wp-content/uploads/files/pdf_articles/Vernon_2011_2.pdf),
  [phần 3](https://dddcommunity.org/wp-content/uploads/files/pdf_articles/Vernon_2011_3.pdf), 2011. Phần 3 làm trọn một lần
  cân nhắc tách aggregate, có ước lượng số object.
- DDD Crew, [Aggregate Design Canvas](https://github.com/ddd-crew/aggregate-design-canvas).
