# Chương 0: Đọc cuốn sách này thế nào

## Mục tiêu

Đọc xong chương này, bạn:
- biết cuốn sách định trả lời câu hỏi gì;
- chạy được ứng dụng và bộ test trên máy mình;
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

Bạn cần:
- JDK 17 trở lên để chạy Gradle. Code dùng Java 25, Gradle tự tải về nếu máy chưa có.
- Docker đang chạy. Ứng dụng và test đều dùng PostgreSQL thật, vì nhiều lỗi chỉ lộ ra với database thật:
  hai request chen nhau, so sánh chữ có dấu, ràng buộc không cho trùng.
- Mạng, cho lần chạy đầu tiên.

Chạy ứng dụng (lệnh này tự bật PostgreSQL):

```bash
./gradlew :n-layer:bootRun
```

Mở một cửa sổ dòng lệnh khác, tạo một sản phẩm:

```bash
curl -i -X POST localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{"sku":"AO-THUN","name":"Áo thun","price":200000}'
```

Bạn sẽ thấy `HTTP/1.1 201`. **SKU** là mã riêng của một mặt hàng, như mã trên tem giá.

Dừng ứng dụng bằng `Ctrl+C`. PostgreSQL vẫn chạy; tắt nó bằng `docker compose stop`.

Chạy test:

```bash
./gradlew -p n-layer check                                    # toàn bộ test của một project
./gradlew :n-layer:test --tests '*OrderConfirmation*'         # một nhóm test
```

Tên các nhóm: `Products`, `Inventory`, `DraftOrders`, `OrderConfirmation`, `OrderLifecycle`,
`Concurrency`, `ErrorFormat`.

## 4. Nên đọc theo thứ tự nào

Đọc lần lượt từ trên xuống. Mỗi chương chỉ dùng những gì chương trước đã dạy.

| Đọc | Bạn sẽ trả lời được |
|-----|---------------------|
| [Chương 1: N-Layer](01-n-layer.md) | Cách viết quen thuộc bắt đầu đau ở đâu? |
| [Phần khái niệm đọc thế nào](khai-niem/README.md) | Hai câu hỏi lớn của cả phần khái niệm là gì? |
| [Nền tảng](khai-niem/1-nen-tang.md) | Làm sao để quy tắc nghiệp vụ không dính vào database? |
| [DDD chiến lược](khai-niem/5-ddd-chien-luoc.md) | Hiểu nghiệp vụ và chia nó thành từng phần ra sao? |
| [DDD chiến thuật](khai-niem/6-ddd-chien-thuat.md) | Viết quy tắc thế nào để không ai phá được? |
| [Clean](khai-niem/4-clean.md), [Hexagonal](khai-niem/2-hexagonal.md), [Onion](khai-niem/3-onion.md) | Đặt code ở đâu, ai được gọi ai? Có DDD và không có DDD thì khác gì? |
| [Mở rộng](khai-niem/7-mo-rong.md) | Khi hệ thống lớn hơn thì còn gì nữa? |

Khi cần tra cứu:
- [Tra cứu khái niệm](khai-niem/tra-cuu.md): danh sách mọi khái niệm kèm mã, và những từ cùng tên khác nghĩa;
- [Bản đồ khái niệm](concept-map.md): từ một khái niệm tìm ra class, hoặc từ một class tìm ra khái niệm;
- [Thuật ngữ Việt - Anh](phu-luc-thuat-ngu.md);
- [Đáp án](phu-luc-dap-an.md) của bài tập và câu tự kiểm tra;
- [ADR 001](adr/001-monorepo-mot-gradle-build.md), [002](adr/002-contract-test-qua-http.md),
  [003](adr/003-dinh-dang-loi.md), [006](adr/006-khoa-va-idempotency.md): vì sao dự án
  chọn cách này mà không chọn cách kia. **ADR** (Architecture Decision Record) là một trang ngắn ghi lại một quyết định
  và lý do của nó.

## 5. Hai quy ước khi đọc

- Đoạn code nào có ghi đường dẫn là code thật trong repo; dấu `// ...` nghĩa là đã lược bớt. Đoạn nào
  ghi "minh hoạ" thì không có trong repo. Vài đoạn lấy từ hai dự án mã nguồn mở khác, chỗ đó ghi rõ tên dự án.
- Phần **thử phá** yêu cầu bạn cố tình làm hỏng code rồi chạy test. Đừng bỏ qua: thấy tận mắt một thứ
  hỏng thế nào giúp nhớ lâu hơn đọc mười lần. Làm xong, đưa code về như cũ bằng
  `git restore n-layer`.

## Lỗi hay gặp

| Hiện tượng | Nguyên nhân thường gặp |
|------------|------------------------|
| `Could not find a valid Docker environment` | Docker chưa chạy, hoặc tài khoản của bạn chưa có quyền dùng Docker |
| `port is already allocated` hoặc `address already in use` khi chạy ứng dụng | Máy đã có một PostgreSQL ở cổng 5432. Tắt nó trước |
| `Port 8080 was already in use` | Ứng dụng lần trước còn chạy |

## Bài tập

1. Chạy ứng dụng rồi tạo sản phẩm `AO-THUN` hai lần. Lần thứ hai trả về status và `code` nào?
2. Chạy riêng nhóm `Products`. Có bao nhiêu test? Kết quả chi tiết nằm ở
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

Đáp án: [phụ lục đáp án, chương 0](phu-luc-dap-an.md#chương-0).
