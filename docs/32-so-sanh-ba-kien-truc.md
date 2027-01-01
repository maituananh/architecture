# Chương 32: So sánh ba kiến trúc

## Mục tiêu

Đọc xong chương này, bạn:
- tra được cùng một vai gọi là gì và nằm ở đâu trong bốn bản;
- thấy bằng số phần nào của ba kiến trúc giống hệt nhau;
- tách được khác về tên gọi, khác về chỗ đặt và khác về bản chất;
- dẫn được số đo khi nói kiến trúc này hơn kiến trúc kia, kể cả khi `n-layer` thắng.

Chương này so bốn bản không DDD: [n-layer/](../n-layer/), [clean/without-ddd/](../clean/without-ddd/),
[hexagonal/without-ddd/](../hexagonal/without-ddd/), [onion/without-ddd/](../onion/without-ddd/). DDD để chương 33.

```mermaid
flowchart LR
    accTitle: Khác biệt lớn nhất giữa n-layer và ba kiến trúc. Mũi tên nghĩa là phụ thuộc vào
    subgraph B["Ba kiến trúc"]
        S2["use case"] --> P["interface<br/>trong lõi"]
        R2["JPA"] --> P
    end
    subgraph A["n-layer"]
        S1["service"] --> R1["JPA"]
    end
```

## 1. Cùng vai, bốn tên

| Vai | `n-layer` | Clean | Hexagonal | Onion |
|-----|-----------|-------|-----------|-------|
| Cửa vào của lõi | Không có | `ConfirmOrderInputBoundary` | `ConfirmOrderUseCase` | `OrderApplicationService` |
| Kể các bước | `OrderService` | `ConfirmOrderInteractor` | `ConfirmOrderService` | `DefaultOrderApplicationService` |
| Cửa lưu đơn | Không có | `OrderGateway` | `OrderRepository` | `OrderRepository` |
| Đứng sau cửa đó | `OrderJpaRepository`, service gọi thẳng | `JpaOrderGateway` | `JpaOrderPersistenceAdapter` | `JpaOrderRepository` |
| Cửa thu tiền | Không có | `PaymentGateway` | `PaymentPort` | `PaymentService` |
| Cổng thanh toán giả | `FakePaymentClient` | `FakePaymentGateway` | `FakePaymentAdapter` | `FakePaymentService` |

Và các vai đó nằm trong module nào:

| Vai | Clean | Hexagonal | Onion |
|-----|-------|-----------|-------|
| Object đơn hàng | `entities` | `domain` | `domain-model` |
| Cửa lưu đơn | `use-cases` | `application` | `domain-service` |
| Cửa thu tiền | `use-cases` | `application` | `application-service` |
| Class dùng JPA | `interface-adapters` | `adapter-out-persistence` | `infrastructure` |
| Controller | `interface-adapters` | `adapter-in-web` | `web` |
| Lắp ráp | `bootstrap` | `bootstrap` | `bootstrap` |

`n-layer` chỉ có một module; mọi thứ cách nhau bằng package. Nó không có module lõi, nên khi chương này nói "file lõi" của
`n-layer` thì đó là `service` và `entity`.

## 2. Xác nhận đơn, bốn bản

Bốn hình dưới bỏ các class phụ như `InventoryService` hay `StockOperations` để so được với nhau.

`n-layer`:

```mermaid
sequenceDiagram
    accTitle: Xác nhận đơn ở n-layer
    participant W as Order<br/>Controller
    participant S as Order<br/>Service
    participant D as Jpa<br/>Repository
    participant T as FakePayment<br/>Client
    W->>S: confirm
    S->>D: 1. Khoá đơn
    S->>D: 2. Tra key
    Note over S: 3. Kiểm tra đơn
    S->>D: 4. Giữ hàng
    S->>T: 5. Thu tiền
    Note over S: 6. Đổi trạng thái
    S->>D: 7. Lưu đơn và key
    S-->>W: kết quả
```

Clean:

```mermaid
sequenceDiagram
    accTitle: Xác nhận đơn ở Clean, kết quả đi ra qua presenter
    participant W as Order<br/>Controller
    participant S as Interactor
    participant D as Order<br/>Gateway
    participant T as Payment<br/>Gateway
    W->>S: confirm
    S->>D: 1. Khoá đơn
    S->>D: 2. Tra key
    Note over S: 3. Kiểm tra đơn
    S->>D: 4. Giữ hàng
    S->>T: 5. Thu tiền
    Note over S: 6. Đổi trạng thái
    S->>D: 7. Lưu đơn và key
    S-->>W: qua presenter
```

Hexagonal:

```mermaid
sequenceDiagram
    accTitle: Xác nhận đơn ở Hexagonal
    participant W as Order<br/>Controller
    participant S as Service
    participant D as Order<br/>Repository
    participant T as Payment<br/>Port
    W->>S: confirm
    S->>D: 1. Khoá đơn
    S->>D: 2. Tra key
    Note over S: 3. Kiểm tra đơn
    S->>D: 4. Giữ hàng
    S->>T: 5. Thu tiền
    Note over S: 6. Đổi trạng thái
    S->>D: 7. Lưu đơn và key
    S-->>W: trả kết quả
```

Onion:

```mermaid
sequenceDiagram
    accTitle: Xác nhận đơn ở Onion
    participant W as Order<br/>Controller
    participant S as Application<br/>Service
    participant D as Order<br/>Repository
    participant T as Payment<br/>Service
    W->>S: confirm
    S->>D: 1. Khoá đơn
    S->>D: 2. Tra key
    Note over S: 3. Kiểm tra đơn
    S->>D: 4. Giữ hàng
    S->>T: 5. Thu tiền
    Note over S: 6. Đổi trạng thái
    S->>D: 7. Lưu đơn và key
    S-->>W: trả kết quả
```

Bốn hình gần như một. Bảy bước, cùng tên như ở [chương 3](03-n-layer.md), không do kiến trúc quyết mà do bài toán. Cái khác
nhìn thấy được trên hình: ba hình sau, giữa use case và database có một cái tên do **lõi** đặt. Mũi tên "qua presenter" của
Clean vẽ kỹ ra thì interactor gọi presenter, rồi controller mới hỏi presenter
([chương 25](25-clean.md#7-đi-theo-một-request-xác-nhận-đơn)).

## 3. Giống và khác thật sự

### Giống: nhiều hơn người ta tưởng

Cả bốn bản cùng API, cùng 67 contract test, và cùng một file schema:

```bash
find n-layer */without-ddd -path '*/src/main/*' -name V1__init.sql | xargs md5sum | cut -d' ' -f1 | uniq -c
```

```text
      4 d21a1fd2e16c23de7e26b68bf10b988b
```

Với ba kiến trúc, đếm được cả code. Lệnh sau lấy các class **trùng tên** ở cả ba, bỏ chú thích, `import`, `package`, rồi so:

```bash
code() { grep -vE '^[[:space:]]*($|//|/\*|\*|import |package )' "$1"; }
find_class() { find $1 -path '*/src/main/*' -name "$2"; }
shared=0; same=0
for n in $(find_class clean/without-ddd '*.java' | sed 's|.*/||' | grep -v package-info); do
  c=$(find_class clean/without-ddd $n); h=$(find_class hexagonal/without-ddd $n); o=$(find_class onion/without-ddd $n)
  [ -n "$h" ] && [ -n "$o" ] || continue
  shared=$((shared + 1))
  if [ "$(code $c)" = "$(code $h)" ] && [ "$(code $c)" = "$(code $o)" ]; then same=$((same + 1)); fi
done
echo "Class trùng tên ở cả ba: $shared, trong đó code giống hệt: $same"
```

```text
Class trùng tên ở cả ba: 52, trong đó code giống hệt: 46
```

46 trên 52: object của domain, exception, entity JPA, mapper, request, cách đổi lỗi sang HTTP.

Phần use case của Clean và Hexagonal khác tên class. Đổi tên kiểu Clean sang kiểu Hexagonal rồi so tiếp:

```bash
normalize() {
  grep -vE '^[[:space:]]*($|//|/\*|\*|import |package )' "$1" | sed -E '
    s/InputBoundary/UseCase/g; s/Interactor/Service/g
    s/OrderSummaryGateway/OrderSummaryQuery/g; s/PaymentGateway/PaymentPort/g
    s/(Order|Product|Stock|PaymentAttempt)Gateway/\1Repository/g
    s/OrderSummaryOutput/OrderSummary/g; s/(Order|Product|Stock)Output([^B]|$)/\1View\2/g
    s/SearchProductsInput/SearchProductsQuery/g; s/(GetOrder|ListOrders)Input/\1Query/g
    s/([A-Za-z]+)Input([^B]|$)/\1Command\2/g
    s/(^|[^A-Za-z])(input|command|query)([^A-Za-z]|$)/\1x\3/g' | tr -d ' \n'
}
c=clean/without-ddd/use-cases/src/main/java/com/example/shop/usecases/interactor
h=hexagonal/without-ddd/application/src/main/java/com/example/shop/application/service
total=0
for f in $c/*.java; do
  n=$(basename $f .java | sed 's/Interactor$/Service/'); [ $n = package-info ] && continue
  total=$((total + 1))
  [ "$(normalize $f)" = "$(normalize $h/$n.java)" ] || echo "khác: $n"
done
echo "đã so $total class"
```

```text
khác: ConfirmOrderService
khác: GetOrderService
đã so 13 class
```

13 class chứa gần hết quy tắc nghiệp vụ, chỉ 2 khác thật, và đó đúng là hai chỗ Clean dùng presenter. Bản Onion gom các use
case thành ba class, nên không so từng class được.

### Khác nhau ba kiểu

| Kiểu khác | Ví dụ | Có đáng tranh luận không |
|-----------|-------|--------------------------|
| Tên gọi | `...Interactor` và `...Service`; `...Gateway`, `...Port`, `...Repository` | Không. Đổi tên là xong |
| Chỗ đặt | Cửa lưu đơn ở `use-cases`, `application` hay `domain-service`; adapter gộp một module hay tách | Có, vì module quyết định compiler chặn được gì |
| Bản chất: đổi tên hay chuyển thư mục không xoá được | Bảng dưới | Có |

Khác về bản chất là khác do **bài gốc** đòi:

| Chỗ khác | Clean | Hexagonal | Onion |
|----------|-------|-----------|-------|
| Kết quả đi ra | Use case **gọi** output boundary | Trả về | Trả về |
| Bên trong lõi | Chia vòng: entity, use case | Không nói | Chia vòng: model, domain service, application |
| Vòng ngoài được gọi ai | Vòng trong, theo hình là qua cửa vào | Qua port | Mọi vòng trong |

Còn **máy canh** được gì thì là chuyện của từng repo. Ở đây, bản Clean có luật `controllers_do_not_call_gateways` chặn
controller đi thẳng tới cửa lưu; bản Onion có luật `web_does_not_call_repositories`; bản Hexagonal thiếu luật tương ứng, nên
controller tiêm thẳng `OrderRepository` mà build vẫn xanh. Đó là lỗ của repo, không phải của Hexagonal.

Lõi Hexagonal ở đây cũng tách `domain` và `application`, nên nhìn code thì Clean và Hexagonal gần như một. Việc bản Onion gom
use case thành ba class cũng là lựa chọn của repo, Onion không đòi.

## 4. Hai thử nghiệm bằng số

Mỗi thử nghiệm làm thật trên một nhánh riêng, không nằm trên `main`. Số lấy từ
[book/data/experiments.csv](../book/data/experiments.csv). Cột "file sửa, thêm, xoá" đếm file ngoài test trong thư mục của
project, gồm cả file build và cấu hình; `settings.gradle.kts` ở gốc repo không được đếm.

### Đổi JPA sang Spring JDBC

| Bản | File sửa, thêm, xoá | File test phải sửa | File **lõi** phải sửa | Lượt chạy đầu |
|-----|---------------------|--------------------|-----------------------|---------------|
| `n-layer` | 11, 4, 4 | 2 | 9 | 34 trên 78 test đỏ |
| Clean | 3, 5, 16 | 2 | 0 | Qua ngay |
| Hexagonal | 3, 5, 16 | 2 | 0 | Qua ngay |
| Onion | 3, 5, 16 | 2 | 0 | Qua ngay |

Vì sao ra số đó:

- **`n-layer`:** object nghiệp vụ chính là entity JPA, nên bỏ JPA là sửa năm entity và một class nhúng. `InventoryService` và
  `ProductService` dựa vào việc Hibernate tự lưu, nên phải thêm lệnh lưu, và compiler không chỉ ra chỗ nào: chỉ test đỏ mới
  chỉ. File thứ chín là `OrderService`, phải đổi tên các repository và lời gọi lưu.
- **Ba kiến trúc:** xoá 16 file entity, mapper, interface Spring Data và adapter cũ, viết 5 class mới, sửa build, cấu hình,
  class cấp mã đơn. Lõi không đổi vì entity JPA là class riêng, và use case vốn đã gọi `save`.
- `n-layer` được giữ lại thư viện chứa `Page`, `Pageable` của Spring Data. Bỏ nốt thì phải sửa thêm.

Đừng chỉ đọc cột file lõi. Tính tổng số file đụng tới, `n-layer` **ít hơn**: 19 so với 24, trong đó 16 của ba bản kia là file
xoá.

### Thêm kênh dòng lệnh

Ba lệnh mới: tạo đơn, thêm dòng, xác nhận.

| Bản | File sửa, thêm | File test sửa | File lõi sửa | Thêm -3 cái vào dòng đang có 5 |
|-----|----------------|---------------|--------------|---------------|
| `n-layer` | 1, 2 | 1 | 0 | Được nhận |
| Clean | 1, 3 | 1 | 0 | Bị chặn |
| Hexagonal | 2, 3 | 1 | 0 | Bị chặn |
| Onion | 2, 3 | 2 | 0 | Bị chặn |

Vì sao ra số đó:

- **Không bản nào phải sửa lõi**, kể cả `n-layer`: service của nó gọi được từ dòng lệnh y như từ controller.
- Clean thêm một presenter riêng, vì presenter của web trả body JSON và ném lỗi HTTP.
- Hexagonal và Onion thêm một **module** mới, nên phải viết file build và khai phụ thuộc. Clean đặt class nhận lệnh chung module
  `interface-adapters`.
- Onion phải khai thêm vòng ngoài `cli` cho luật ArchUnit, nên sửa thêm một file test.
- Ba kiến trúc chặn số âm vì use case thêm dòng tự kiểm `quantity < 1`, không dựa vào annotation của web.
- `n-layer` để dòng đơn giảm còn 2, vì câu kiểm "ít nhất 1" nằm ở annotation trên request của web. Dòng **mới** với số âm thì
  database chặn. Viết câu kiểm trong service thì cũng chặn được: đây là chỗ đặt câu kiểm, không phải giới hạn của N-Layer.
  Email sai và địa chỉ rỗng thì lọt ở **cả bốn**.

### Thêm luật và thêm chức năng

Hai thử nghiệm nữa làm trên ba kiến trúc; `n-layer` không được thử. Chương 33 đặt chúng cạnh bản có DDD.

| Bản | Thêm luật "đơn không quá 100.000.000đ": file sửa, thêm | Thêm "nhiều dòng một lần": file sửa, thêm |
|-----|--------------------------------------------------------|-------------------------------------------|
| Clean | 4, 1 | 3, 4 |
| Hexagonal | 4, 1 | 3, 4 |
| Onion | 4, 1 | 3, 1 |

Onion đỡ ba file ở thử nghiệm sau, vì các việc về đơn đã gom vào một class nên không phải tách phần dùng chung ra file mới.

## 5. Kết luận

```bash
for p in n-layer clean/without-ddd hexagonal/without-ddd onion/without-ddd; do
  files=$(find $p -path '*/src/main/*' -name '*.java' ! -name package-info.java)
  echo "$p: $(echo "$files" | wc -l) file, $(echo "$files" | xargs cat |
    grep -vcE '^[[:space:]]*($|//|/\*|\*|import |package )') dòng code"
done
```

```text
n-layer: 39 file, 994 dòng code
clean/without-ddd: 100 file, 1799 dòng code
hexagonal/without-ddd: 95 file, 1733 dòng code
onion/without-ddd: 79 file, 1571 dòng code
```

| Bản | Thắng ở đâu | Thua ở đâu |
|-----|-------------|------------|
| `n-layer` | 39 file, ít code. Thêm một trường: 6 file kể cả test, ba bản kia 15 ([chương 31](31-viec-hang-ngay.md#2-thêm-một-trường-phải-mở-những-đâu)). Đổi JPA đụng ít file hơn | Đổi JPA phải sửa 9 file lõi và đỏ 34 test. Test quy tắc phải giả repository của Spring Data hoặc bật database |
| Clean | Lõi không đổi khi đổi JPA. Test use case bằng fake, không cần Spring. Controller đi tắt bị luật chặn | Nhiều file nhất. Presenter không khớp cách Spring MVC trả kết quả |
| Hexagonal | Lõi và test như Clean, bớt năm class. Mỗi adapter một module nên adapter không gọi nhau được | Controller đi tắt được tới database mà build vẫn xanh |
| Onion | Ít file nhất trong ba (79). Thêm "nhiều dòng một lần" đụng ít file nhất | Ít file là nhờ gom, nên class gom to. Vòng `domain-service` gần rỗng |

Nói thẳng: ở bài toán cỡ này, **`n-layer` ít code hơn** (994 dòng so với 1571 đến 1799) và thêm một trường rẻ hơn. Ba kiến trúc
thắng ở hai việc: đổi cách lưu mà lõi không đổi, và thử quy tắc bằng fake đơn giản, 35 test chạy dưới nửa giây
([chương 25](25-clean.md#10-ưu-điểm)). `n-layer` cũng thử được bằng Mockito, nhưng object giả phải bắt chước Hibernate
([chương 7](07-kiem-thu.md)). Dự án không cần hai việc đó thì không có số đo nào ở đây ủng hộ việc trả thêm.

Còn chọn **giữa** ba kiến trúc: số đo gần như không phân thắng bại. Chỗ chênh đáng kể là Onion ở "nhiều dòng một lần" và ở số
file, và cả hai đến từ việc repo gom use case, thứ Clean hay Hexagonal cũng làm được. Chọn cái nhóm bạn đọc hiểu được, rồi viết
luật kiến trúc cho nó.

Các thử nghiệm đều do một người làm, bản sau chép bản trước, trên một bài toán nhỏ. Đừng dùng các con số này để đo công sức.

## Lỗi hay gặp

| Lỗi | Hậu quả | Cách đúng |
|-----|---------|-----------|
| Tranh cãi tên gọi như tranh cãi kiến trúc | Đổi tên cả dự án mà không được gì | Hỏi: ai được gọi ai, cái gì canh |
| "Kiến trúc này dễ bảo trì hơn" mà không nói việc gì | Không kiểm được, không ai cãi lại được | Nêu một thay đổi cụ thể rồi đếm |
| Chỉ đếm file lõi phải sửa | Giấu mất tổng công | Đếm cả hai |
| Nghĩ đổi kiến trúc thì quy tắc hết rải rác | Chuyển thư mục, `getStatus()` vẫn đầy use case | Đó là chuyện của model, chương 33 |

## Bài tập

1. **Sáu class còn lại.** Sửa lệnh đếm 52 class ở mục 3 để in tên các class **không** giống hệt. Mở chúng ra: khác gì?
2. **Đổi cổng thanh toán.** Cần thay cổng giả bằng cổng thật. Ở mỗi bản trong bốn bản, bạn viết class gì và phải sửa file nào
   đang có?
3. **Chỗ đặt câu kiểm.** Ở `n-layer`, sửa để `OrderService.addLine` từ chối số lượng âm dù gọi từ đâu. Trước đó viết test gọi
   thẳng service, thêm -3 cái vào một dòng đang có 5, và thấy nó đỏ.

## Tự kiểm tra

1. Kể một chỗ khác nhau về tên, một về chỗ đặt, một về bản chất.
2. Vì sao đổi JPA thì lõi của `n-layer` phải sửa mà lõi ba bản kia không?
3. Thử nghiệm đổi JPA: ai đụng ít file hơn, và vì sao đó chưa phải là tất cả?
4. Thêm kênh dòng lệnh có phải chỗ N-Layer thua không?
5. Trong 13 class use case của Clean và Hexagonal, class nào khác thật, vì sao?

Đáp án: [phụ lục đáp án, chương 32](phu-luc-dap-an.md#chương-32).

## Đọc thêm

- [Chương 8](08-tu-vung-ba-kien-truc.md): nguồn gốc của từng cái tên.
- [Chương 33](33-ddd-co-dang-khong.md): thêm DDD vào ba kiến trúc có đáng không.
