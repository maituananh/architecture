# Chương 1: Đọc cuốn sách này thế nào

## Mục tiêu

Đọc xong chương này, bạn:
- biết cuốn sách định trả lời câu hỏi gì;
- chạy được ứng dụng và bộ test trên máy mình;
- nhìn thấy trước đích đến, và chọn được lộ trình đọc;
- biết tìm một khái niệm hoặc một đoạn code ở đâu.

## 1. Câu hỏi của cuốn sách

Bạn đã quen viết controller, service, repository. Rồi bạn nghe nói tới Clean Architecture,
Hexagonal, Onion, DDD, và mỗi bài viết lại đưa ra một ví dụ khác nhau. Ví dụ khác nhau thì rất khó biết
điều gì khác đi là do kiến trúc, điều gì chỉ là do ví dụ.

Cuốn sách này làm ngược lại: **một bài toán duy nhất, viết 7 lần**.

| Bản | Thư mục | Để thấy điều gì |
|-----|---------|-----------------|
| N-Layer | [n-layer/](../n-layer/) | Điểm xuất phát, cách bạn đang quen |
| Clean, Hexagonal, Onion | `without-ddd` của mỗi kiến trúc | Đổi kiến trúc thì được gì, khi cách viết quy tắc vẫn như cũ |
| Cũng ba kiến trúc đó | `with-ddd` của mỗi kiến trúc | Thêm DDD thì được gì, khi kiến trúc giữ nguyên |

Mỗi lần chỉ đổi một thứ. Đó là cách duy nhất để biết lợi ích đến từ đâu.

Các tên lạ ở trên sẽ được giải thích từng cái một, đúng lúc cần. Bây giờ bạn chưa cần hiểu chúng.

## 2. Làm sao biết 7 bản làm cùng một việc?

Cả 7 bản phải vượt qua cùng một bộ 67 test, nằm ở [contract-tests/](../contract-tests/). Bộ test này
chỉ gọi API qua HTTP, không biết gì về code bên trong. Ta gọi nó là **contract test**: test kiểm tra
lời hứa với người gọi API, không kiểm tra cách làm bên trong.

```mermaid
flowchart LR
    accTitle: Một bộ test, bảy ứng dụng
    T["67 contract test"] -- HTTP --> A["n-layer"]
    T -- HTTP --> B["ba bản without-ddd"]
    T -- HTTP --> C["ba bản with-ddd"]
```

## 3. Chạy thử

Máy cần có `git` và `curl`, Linux và macOS thường đã có sẵn. Trên Windows, hãy dùng WSL, một bản Linux chạy ngay trong
Windows. Rồi cài thêm hai thứ:
- **JDK 17 trở lên** để chạy Gradle, ví dụ từ [Adoptium](https://adoptium.net). Code dùng Java 25, Gradle tự tải về
  nếu máy chưa có.
- **Docker**, theo [hướng dẫn cài đặt](https://docs.docker.com/get-started/get-docker/). Ứng dụng và test đều dùng
  PostgreSQL thật, vì nhiều lỗi chỉ lộ ra với database thật: hai request chen nhau, so sánh chữ có dấu, ràng buộc
  không cho trùng.

Kiểm tra đã cài xong:

```bash
java -version
docker compose version
docker run --rm hello-world
```

Lệnh đầu phải in ra số từ 17 trở lên. Lệnh thứ hai in ra một số phiên bản. Lệnh cuối in ra `Hello from Docker!`.

Tải code về. Mọi lệnh trong sách đều chạy từ thư mục `architecture`, và viết cho bash hoặc zsh:

```bash
git clone https://github.com/maituananh/architecture.git
cd architecture
```

Chạy ứng dụng. Lệnh này tự bật PostgreSQL. Lần đầu cần mạng và mất vài phút để tải thư viện:

```bash
./gradlew :n-layer:bootRun
```

Đợi tới khi thấy dòng có chữ `Started ShopApplication`. Lệnh này không tự kết thúc: cửa sổ đứng yên nghĩa là ứng dụng đang
chạy. Cứ để đó, mở một cửa sổ dòng lệnh khác và tạo một sản phẩm:

```bash
curl -i -X POST localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{"sku":"AO-THUN","name":"Áo thun","price":200000}'
```

Bạn sẽ thấy `HTTP/1.1 201`. **SKU** là mã riêng của một mặt hàng, như mã trên tem giá.

Dừng ứng dụng bằng `Ctrl+C`. PostgreSQL vẫn chạy; tắt nó bằng `docker compose stop`. Dữ liệu
đã tạo vẫn còn cho lần sau.

Mỗi bản trong bảy bản là một project riêng của Gradle. Lệnh thứ nhất dưới đây chạy toàn bộ test của bản `n-layer`, lệnh
thứ hai chỉ chạy một nhóm. Thấy `BUILD SUCCESSFUL` là đạt:

```bash
./gradlew -p n-layer check
./gradlew :n-layer:test --tests '*OrderConfirmation*'
```

Mỗi test có một mã, ví dụ C7. Chữ cái cho biết nhóm:

| Nhóm | Mã | Về việc gì |
|------|----|------------|
| `Products` | P | Sản phẩm |
| `Inventory` | I | Nhập kho, xem kho |
| `DraftOrders` | O | Tạo đơn, sửa đơn nháp |
| `OrderConfirmation` | C | Xác nhận đơn, thu tiền |
| `OrderLifecycle` | L | Xuất giao, giao xong, huỷ |
| `Concurrency` | X | Hai yêu cầu đến cùng lúc |
| `ErrorFormat` | E | Cách báo lỗi |

Mỗi nhóm là một file trong [contract-tests/](../contract-tests/src/main/java/com/example/shop/contract/), ví dụ nhóm C
ở `OrderConfirmationContract.java`.

## 4. Đích đến

Trước khi đi, hãy nhìn nơi sẽ tới. Dưới đây là việc xảy ra khi khách tên An bấm nút "Xác nhận đơn", trong một ứng dụng
viết xong bằng mọi thứ cuốn sách dạy:

```mermaid
flowchart TD
    accTitle: Một cú bấm "Xác nhận" trong ứng dụng hoàn chỉnh. Số trong ngoặc là chương dạy phần đó
    K(["An bấm <b>Xác nhận</b>"]) --> W["<b>Cửa vào</b>: nhận yêu cầu (8)"]
    W --> A["<b>Application Service</b>: điều phối, không giữ quy tắc (23)"]
    A -- "1" --> I["<b>Vùng kho</b><br/>giữ hàng<br/>(13, 14)"]
    A -- "2" --> T["<b>Cửa ra</b><br/>gọi cổng<br/>thanh toán (5, 8)"]
    A -- "3" --> O["<b>Aggregate Order</b><br/>giữ quy tắc<br/>của đơn (18, 19)"]
    A -- "4" --> R["<b>Repository</b><br/>lưu đơn<br/>(22)"]
    O --> V["<b>Value Object</b><br/>tiền, số lượng<br/>(16)"]
    classDef loi fill:#d9efdc,stroke:#2f7d4f
    class O,V loi
```

Bạn chưa cần hiểu các từ này. Chỉ cần nhớ hai điều:

- Chương 4 đến 24 làm ra **từng ô** của hình, mỗi lần một ô. Hai ô xanh là nơi giữ quy tắc của cửa hàng.
- Từ chương 25, bạn gặp Clean, Hexagonal và Onion. Bản **có DDD** của cả ba đều có đủ các ô này, chỉ khác nhau ở chỗ đặt
  mỗi ô vào thư mục nào và ai được gọi ai. Bản **không có DDD** thì thiếu hai ô xanh, nên quy tắc phải nằm ở chỗ khác.

Lạc ở giữa sách thì quay lại hình này, xem mình đang đứng ở ô nào.

## 5. Bản đồ của sách

| Phần | Chương | Đọc xong bạn trả lời được |
|------|--------|---------------------------|
| I. Khởi động | 1-3 | Bài toán là gì, và cách viết quen thuộc bắt đầu đau ở đâu? |
| II. Khái niệm nền | 4-8 | Làm sao để quy tắc nghiệp vụ không dính vào database? |
| III. DDD chiến lược | 9-14 | Hiểu nghiệp vụ và chia nó thành từng vùng ra sao? |
| IV. DDD chiến thuật | 15-24 | Viết class thế nào để không ai phá được quy tắc? |
| V. Clean Architecture | 25-26 | Mỗi việc của người dùng nằm ở đâu? Có DDD thì khác gì? |
| VI. Hexagonal | 27-28 | Vì sao chỉ cần chia trong và ngoài? Có DDD thì khác gì? |
| VII. Onion | 29-30 | Bên trong chia mấy vòng? Có DDD thì khác gì? |
| VIII. Đặt tất cả cạnh nhau | 31-33 | Cùng một thay đổi, mỗi cách viết tốn bao nhiêu công? |
| IX. Khi nghiệp vụ lớn hơn | 34-36 | Quy tắc không thuộc riêng ai thì đặt đâu? Hệ thống lớn lên thì sao? |
| X. Áp dụng vào dự án của bạn | 37-39 | Còn những kiến trúc nào khác, chọn cái nào, bắt đầu từ đâu? |

> **Sách đang được viết dần.** Đã có chương 1 đến 12. Từ chương 13 trở đi, bạn tạm đọc bản ngắn, theo đúng thứ tự trên:
> [cách đọc](khai-niem/README.md), [nền tảng](khai-niem/1-nen-tang.md), [DDD chiến lược](khai-niem/5-ddd-chien-luoc.md),
> [DDD chiến thuật](khai-niem/6-ddd-chien-thuat.md), [Clean](khai-niem/4-clean.md), [Hexagonal](khai-niem/2-hexagonal.md),
> [Onion](khai-niem/3-onion.md), [mở rộng](khai-niem/7-mo-rong.md).

Cuối sách có phần để tra cứu:
- [Tra cứu khái niệm](khai-niem/tra-cuu.md): danh sách mọi khái niệm, và những từ cùng tên khác nghĩa;
- [Bản đồ khái niệm](concept-map.md): từ một khái niệm tìm ra class, hoặc từ một class tìm ra khái niệm;
- [Thuật ngữ Việt - Anh](phu-luc-thuat-ngu.md);
- [Đáp án](phu-luc-dap-an.md) của bài tập và câu tự kiểm tra;
- [ADR 001](adr/001-monorepo-mot-gradle-build.md), [002](adr/002-contract-test-qua-http.md),
  [003](adr/003-dinh-dang-loi.md), [004](adr/004-transaction.md), [005](adr/005-dependency-injection.md),
  [006](adr/006-khoa-va-idempotency.md): vì sao dự án chọn cách này mà không chọn cách kia. **ADR** (Architecture Decision Record) là một trang ngắn ghi lại một quyết định
  và lý do của nó.

## 6. Hai lộ trình

**Đọc từ đầu.** Dành cho người mới. Mỗi chương chỉ dùng những gì chương trước đã dạy, nên đừng nhảy cóc.

**Đọc nhanh, 14 chương.** Dành cho người cần nắm ý chính trước: 1, 2, 3, 5, 8, 9, 13, 15, 18, 19, 25, 26, 32, 38. Bạn
sẽ gặp vài từ của những chương bị bỏ qua, khi đó tra ở [phụ lục thuật ngữ](phu-luc-thuat-ngu.md). Lộ trình này chỉ đi
qua một kiến trúc là Clean. Hexagonal và Onion để đọc sau, vì khi đã hiểu một cái thì hai cái kia rất nhanh.

Dù chọn lộ trình nào, hãy đọc kỹ chương 2 và 3: hầu hết ví dụ về sau lấy từ đó.

## 7. Hai quy ước khi đọc

- Đoạn code nào có ghi đường dẫn là code thật trong repo; dấu `// ...` nghĩa là đã lược bớt. Đoạn nào
  ghi "minh hoạ" thì không có trong repo. Vài đoạn lấy từ hai dự án mã nguồn mở khác, chỗ đó ghi rõ tên dự án.
- Phần **thử phá** yêu cầu bạn cố tình làm hỏng code rồi chạy test. Đừng bỏ qua: thấy tận mắt một thứ
  hỏng thế nào giúp nhớ lâu hơn đọc mười lần. Làm xong, đưa code về như cũ bằng
  `git restore n-layer`.

## Lỗi hay gặp

| Hiện tượng | Nguyên nhân thường gặp |
|------------|------------------------|
| `failed to connect to the docker API`, `Cannot connect to the Docker daemon`, hoặc khi chạy test là `Could not find a valid Docker environment` | Docker chưa chạy, hoặc tài khoản của bạn chưa có quyền dùng Docker |
| `port is already allocated` hoặc `address already in use` khi chạy ứng dụng | Máy đã có một PostgreSQL ở cổng 5432. Tắt nó trước |
| `Port 8080 was already in use` | Ứng dụng lần trước còn chạy. Tắt nó trước |
| `curl` báo `Failed to connect to localhost port 8080` | Ứng dụng chưa chạy, hoặc chưa bật xong |

## Bài tập

1. Bật lại ứng dụng như ở mục 3, rồi tạo sản phẩm `AO-THUN` thêm một lần nữa. Dòng đầu tiên của câu trả lời ghi số mấy?
   Trường `code` trong JSON ghi gì?
2. Chạy riêng nhóm `OrderLifecycle`. Có bao nhiêu test? Kết quả chi tiết nằm ở
   `n-layer/build/reports/tests/test/index.html`.
3. Mở [ProductContract.java](../contract-tests/src/main/java/com/example/shop/contract/ProductContract.java),
   tìm test P8. Nó nói quy tắc nghiệp vụ nào?

## Tự kiểm tra

1. Vì sao dùng một bài toán cho cả 7 bản, thay vì chọn bài toán hợp nhất với từng kiến trúc?
2. Contract test biết gì và không biết gì về ứng dụng?
3. So `n-layer` với một bản `without-ddd` thì thấy được điều gì? So `without-ddd` với `with-ddd` của
   cùng một kiến trúc thì thấy được điều gì?
4. Vì sao test dùng PostgreSQL thật?
5. Muốn biết vì sao dự án chọn một cách làm nào đó, bạn tìm ở đâu?

Đáp án: [phụ lục đáp án, chương 1](phu-luc-dap-an.md#chương-1).
