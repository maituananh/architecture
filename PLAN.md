# PLAN: Hexagonal, Onion, Clean Architecture và DDD qua một bài toán

> Bản Phase 0, ngày 28/12/2026. Yêu cầu gốc: [prompt.md](prompt.md). Tiến độ:
> [PROGRESS.md](PROGRESS.md). Đã chốt trong file này thì muốn đổi phải hỏi trước.

**Mục tiêu:** cùng một bài toán đơn hàng và tồn kho, viết 7 lần, để người biết N-Layer
hiểu được ba kiến trúc khác nhau ở đâu và DDD thay đổi điều gì, bằng code chạy thật.

**Cách làm:** contract test viết một lần, chạy trên mọi project qua HTTP. Làm xong bản
không DDD của ba kiến trúc rồi mới refactor sang DDD, mỗi case một commit.

**Cách thực thi:** làm lần lượt trong phiên, hết mỗi phase thì dừng chờ duyệt.

Mục lục: [1 Quyết định](#1-quyết-định-đã-chốt) · [2 Stack](#2-stack-và-version) ·
[3 Nghiệp vụ](#3-nghiệp-vụ) · [4 API](#4-api) · [5 Đồng thời](#5-transaction-đồng-thời-idempotency) ·
[6 Contract test](#6-contract-test) · [7 Cấu trúc và tên class](#7-cấu-trúc-và-tên-class) ·
[8 Khái niệm](#8-bảng-phủ-khái-niệm) · [9 Case DDD](#9-danh-sách-case-ddd) ·
[10 Đề cương sách](#10-đề-cương-sách) · [11 Các phase](#11-các-phase) ·
[12 Ma trận yêu cầu](#12-ma-trận-yêu-cầu--phase) · [13 Rủi ro](#13-rủi-ro-và-lỗ-hổng-biết-trước)

---

## 1. Quyết định đã chốt

Bạn đã chọn:

| # | Quyết định |
|---|------------|
| Q1 | Xác nhận đơn chạy trong MỘT transaction: giữ tồn, thu tiền, lưu đơn. Nhược điểm và cách hai transaction trình bày ở case D12. |
| Q2 | Thanh toán bị từ chối: đơn sang `PAYMENT_FAILED`, trả tồn ngay. Được xác nhận lại hoặc huỷ, không được sửa dòng. |
| Q3 | Huỷ đơn đã thu tiền: hoàn tiền giả lập ngay. Hoàn tiền lỗi thì đơn giữ nguyên `CONFIRMED` và báo lỗi. |

Tôi chọn, bạn sửa được khi duyệt:

| # | Quyết định | Lý do |
|---|------------|-------|
| T1 | Tiền là VND, số nguyên (`long`) | Không vướng làm tròn; phần làm tròn chỉ xuất hiện ở khuyến mãi, đúng lúc cần dạy |
| T2 | Package gốc `com.example.shop`, giống nhau ở 7 project | So hai bản bằng diff thì chỉ thấy khác biệt về cách mô hình hoá |
| T3 | Mã đơn `ORD-` + 8 chữ số, lấy từ sequence của PostgreSQL | Không trùng kể cả khi tạo đồng thời |
| T4 | Transaction qua port `TransactionRunner` do lõi định nghĩa | Nhìn thấy ngay ranh giới transaction trong use case, dễ thay bằng fake |
| T5 | DI bằng `@Configuration`/`@Bean` trong bootstrap | Lõi không có Spring nên không dùng `@Service` được |
| T6 | Thêm API xem một sản phẩm | Không có nó thì không kiểm tra được xoá mềm |
| T7 | Thêm 6 case D22-D27 so với prompt | Rà lại khái niệm DDD thấy còn thiếu, lý do ở mục 9 |

ADR cần viết: 001 monorepo và một Gradle build; 002 contract test qua HTTP; 003 định dạng
lỗi; 004 transaction; 005 DI; 006 khoá và idempotency; 007 tách JPA entity khỏi model;
008 ranh giới context và nơi sở hữu sản phẩm; 009 ranh giới aggregate; 010 Shared Kernel;
011 domain event sau commit.

## 2. Stack và version

Đã kiểm chứng bằng một project thử ngoài repo ngày 28/12/2026: build, ArchUnit, JPA, Flyway,
Testcontainers và một contract test dùng chung qua HTTP đều chạy được với bộ version này.

| Thành phần | Version | Ghi chú |
|------------|---------|---------|
| Java | 25 (LTS mới nhất) | Gradle toolchain tự tải; máy vẫn giữ JDK 21 |
| Gradle | 9.9.4, qua wrapper | plugin foojay-resolver-convention 1.0.0 |
| Spring Boot | 4.2.1 | hỗ trợ Java 17-27, Gradle 8.14+ và 9.x |
| PostgreSQL | 18 (`postgres:18-alpine`) | |
| ArchUnit | 1.5.1, artifact `archunit-junit6` | Spring Boot không quản lý version này |
| JUnit 6.1.3, AssertJ 3.27.7, Testcontainers 2.0.5, Flyway 12.11.0, Hibernate 7.4.18, Jackson 3.1.9 | theo BOM của Spring Boot 4.2.1 | không tự ghi version |

Tên dễ nhầm so với tài liệu cũ: `spring-boot-starter-webmvc`, `spring-boot-starter-flyway`,
`testcontainers-postgresql`, `testcontainers-junit-jupiter`, Jackson 3 dùng package
`tools.jackson`.

Cổng và database (một PostgreSQL, mỗi project một database riêng):

| Project | Cổng | Database |
|---------|------|----------|
| n-layer | 8080 | n_layer |
| hexagonal/without-ddd, with-ddd | 8081, 8082 | hexagonal_without_ddd, hexagonal_with_ddd |
| onion/without-ddd, with-ddd | 8083, 8084 | onion_without_ddd, onion_with_ddd |
| clean/without-ddd, with-ddd | 8085, 8086 | clean_without_ddd, clean_with_ddd |

Chạy một project: `./gradlew :hexagonal:without-ddd:bootstrap:bootRun` (task này tự gọi
`docker compose up -d --wait`). Kiểm tra một project: `./gradlew -p hexagonal/without-ddd check`.
Gradle chạy song song các module, giới hạn 4 worker để không mở quá nhiều PostgreSQL cùng lúc.

## 3. Nghiệp vụ

### 3.1 Bảng trạng thái đầy đủ

| Hành động | Từ | Đến | Tồn kho | Tiền |
|-----------|----|-----|---------|------|
| tạo | (chưa có) | DRAFT | | |
| thêm, xoá dòng | DRAFT | DRAFT | | |
| xác nhận, thu được tiền | DRAFT, PAYMENT_FAILED | CONFIRMED | giữ | thu |
| xác nhận, bị từ chối | DRAFT, PAYMENT_FAILED | PAYMENT_FAILED | giữ rồi trả ngay | |
| xác nhận, thiếu tồn | DRAFT, PAYMENT_FAILED | không đổi | không đổi | không gọi |
| xác nhận, cổng thanh toán hỏng | DRAFT, PAYMENT_FAILED | không đổi (rollback) | không đổi | không rõ, xem mục 13 |
| xuất giao | CONFIRMED | SHIPPED | trừ thật | |
| giao xong | SHIPPED | DELIVERED | | |
| huỷ | DRAFT, PAYMENT_FAILED | CANCELLED | | |
| huỷ | CONFIRMED | CANCELLED | trả phần đã giữ | hoàn |
| huỷ, hoàn tiền lỗi | CONFIRMED | không đổi | không đổi | |

Mọi chuyển trạng thái khác trả lỗi `INVALID_ORDER_STATE`.

Hai loại lỗi thanh toán phải phân biệt: **bị từ chối** là kết quả nghiệp vụ, phải lưu lại;
**cổng hỏng** là lỗi kỹ thuật, rollback toàn bộ.

### 3.2 Quy tắc nghiệp vụ

Cột cuối là trọng tâm so sánh: cùng quy tắc, nằm ở đâu trong hai bản.

| Mã | Quy tắc | Without-ddd | With-ddd |
|----|---------|-------------|----------|
| R1 | Có ít nhất 1 dòng mới được xác nhận | service xác nhận | `Order.confirm` |
| R2 | Chỉ đơn DRAFT được sửa dòng | service thêm, xoá dòng | `Order.addLine`, `removeLine` |
| R3 | Chuyển trạng thái đúng bảng 3.1 | từng service | method trên `Order` |
| R4 | Số lượng mỗi dòng từ 1 đến 10.000, tính cả khi cộng dồn | service thêm dòng | `Quantity`, `Order.addLine` |
| R5 | Không thêm sản phẩm đã ngừng bán | service thêm dòng | `InventoryApi` trả lỗi, `Order` chỉ nhận `ProductSnapshot` |
| R6 | Đơn giá chụp lúc thêm dòng; đổi giá sau không ảnh hưởng | service thêm dòng | `ProductSnapshot` |
| R7 | Mỗi SKU một dòng; thêm lại thì cộng số lượng, giữ giá cũ | service thêm dòng | `Order.addLine` |
| R8 | Tổng tiền bằng tổng các dòng | service tính rồi ghi vào đơn | `Order.total()` |
| R9 | Số đã giữ không âm và không vượt tồn thật | service tồn kho | `StockItem` |
| R10 | Giữ tồn cả đơn hoặc không giữ gì | service xác nhận | `InventoryApi.reserve` |
| R11 | Thanh toán bị từ chối thì trả tồn, lưu PAYMENT_FAILED | service xác nhận | `ConfirmOrderService` điều phối, `Order` đổi trạng thái |
| R12 | Gửi lại cùng yêu cầu xác nhận không thu tiền hai lần | service xác nhận | `ConfirmOrderService` (việc của application, không phải domain) |
| R13 | SKU duy nhất, không dùng lại kể cả khi đã ngừng bán | service sản phẩm | như bản kia (CRUD, case D15) |
| R14 | Hoàn tiền xong mới được huỷ đơn đã thu tiền | service huỷ | `CancelOrderService`, `Order.cancel` |

Sản phẩm bị ngừng bán sau khi đã nằm trong đơn DRAFT thì đơn vẫn xác nhận được nếu đủ tồn.

## 4. API

JSON, tiền tố `/api`, không đánh version. Ngày giờ ISO-8601 UTC.

| Method, đường dẫn | Request | Thành công |
|-------------------|---------|------------|
| POST /products | `{sku, name, price}` | 201, Location |
| GET /products?q=&page=&size=&includeDiscontinued= | | 200, trang |
| GET /products/{sku} | | 200, kể cả đã ngừng bán |
| PUT /products/{sku} | `{name, price}` | 200 |
| DELETE /products/{sku} | | 204, xoá mềm, gọi lại vẫn 204 |
| GET /inventory/{sku} | | 200 `{sku, onHand, reserved, available}` |
| POST /inventory/receipts | `{items: [{sku, quantity}]}` | 200, tồn mới của từng SKU |
| POST /orders | `{customerEmail, shippingAddress}` | 201, Location |
| GET /orders?status=&page=&size= | | 200, trang, mới nhất trước |
| GET /orders/{orderNumber} | | 200 |
| POST /orders/{orderNumber}/lines | `{sku, quantity}` | 200, đơn |
| DELETE /orders/{orderNumber}/lines/{sku} | | 200, đơn |
| POST /orders/{orderNumber}/confirm | header `Idempotency-Key`, `{paymentToken}` | 200, đơn |
| POST /orders/{orderNumber}/ship, /deliver, /cancel | | 200, đơn |

- Đơn: `{orderNumber, status, customerEmail, shippingAddress: {recipientName, phone, street,
  city}, lines: [{sku, productName, unitPrice, quantity, lineTotal}], total,
  paymentReference, version, createdAt}`. `paymentReference` là null khi chưa thu tiền.
- Trong danh sách: `{orderNumber, status, total, lineCount, createdAt}`.
- Trang: `{items, page, size, totalItems, totalPages}`; page từ 0, size mặc định 20, tối đa 100.
- Định dạng: sku khớp `[A-Z0-9-]{3,32}`; price từ 1 đến 1.000.000.000; name 1-200 ký tự; nhập
  kho 1-100 mục, mỗi mục 1-1.000.000, trùng SKU thì cộng lại.
- `paymentToken` quy ước: `tok_ok` thu được; `tok_declined` bị từ chối; `tok_error` cổng hỏng;
  `tok_refund_fails` thu được nhưng hoàn tiền sẽ lỗi.

### Lỗi

Theo RFC 9457, `application/problem+json`: `{type, title, status, detail, code}`; lỗi
validate có thêm `errors: [{field, message}]`. Lỗi 500 không lộ chi tiết bên trong.

| HTTP | code | Loại lỗi |
|------|------|----------|
| 400 | VALIDATION_FAILED | sai định dạng, JSON hỏng, thiếu Idempotency-Key |
| 402 | PAYMENT_DECLINED | kết quả nghiệp vụ |
| 404 | ORDER_NOT_FOUND, PRODUCT_NOT_FOUND, ORDER_LINE_NOT_FOUND | không tìm thấy |
| 409 | ORDER_EMPTY, ORDER_NOT_EDITABLE, INVALID_ORDER_STATE, QUANTITY_LIMIT_EXCEEDED, PRODUCT_ALREADY_EXISTS, PRODUCT_DISCONTINUED, INSUFFICIENT_STOCK, IDEMPOTENCY_KEY_REUSED | vi phạm quy tắc |
| 409 | CONCURRENT_MODIFICATION | hai người sửa cùng lúc |
| 502 | PAYMENT_UNAVAILABLE | hệ thống ngoài hỏng |
| 500 | INTERNAL_ERROR | lỗi của mình |

Lõi chỉ ném lỗi nghiệp vụ, không biết HTTP. Đổi sang HTTP status ở một chỗ duy nhất trong
module web.

## 5. Transaction, đồng thời, idempotency

Thứ tự bước khi xác nhận đơn, giống nhau ở 7 project, tất cả trong một transaction:

1. Khoá dòng `orders` (`SELECT ... FOR UPDATE`), SAU ĐÓ mới đọc các dòng đơn bằng câu
   truy vấn riêng.
2. Tìm Idempotency-Key: đã có, cùng đơn thì trả kết quả cũ; đã có, khác đơn thì lỗi.
3. Kiểm tra trạng thái, có ít nhất một dòng.
4. Khoá các dòng tồn theo thứ tự SKU tăng dần, kiểm tra đủ hết rồi mới giữ.
5. Gọi cổng thanh toán, gửi kèm Idempotency-Key.
6. Thu được: CONFIRMED. Bị từ chối: trả tồn, PAYMENT_FAILED.
7. Lưu key và kết quả, commit.

| Tình huống | Cách xử lý | Vì sao |
|------------|------------|--------|
| Hai người sửa dòng cùng một đơn | optimistic locking bằng `version` | hiếm xảy ra, báo lỗi để làm lại là đủ |
| Hai yêu cầu xác nhận hoặc huỷ cùng một đơn | khoá dòng đơn | optimistic chỉ phát hiện lúc lưu, khi đó đã thu tiền hai lần |
| Hai đơn giành món cuối | khoá dòng tồn, theo thứ tự SKU | tránh bán lố, tránh deadlock |

Ba cái bẫy phải có test và phải giải thích trong sách:
- Ném exception khi bị từ chối thanh toán sẽ rollback, mất luôn `PAYMENT_FAILED`. Use case
  phải TRẢ VỀ kết quả `Confirmed` hoặc `PaymentDeclined`; web đổi sang 402.
- Sửa dòng đơn mà bảng `orders` không đổi thì `version` có thể không tăng, optimistic locking
  mất tác dụng. Phải buộc tăng version của đơn.
- Khoá đơn và đọc dòng đơn trong cùng một câu join có thể đọc phải dòng cũ sau khi chờ khoá.

## 6. Contract test

Một lớp `ShopApiContract` trong contract-tests/, mỗi nhóm là một `@Nested` kế thừa lớp nhóm ở file
riêng cho dễ đọc. Mỗi project có một
lớp con khởi động ứng dụng thật và cung cấp `baseUri()`. Mỗi test tự tạo SKU riêng nên không
phụ thuộc nhau. Mặc định: áo 200.000, quần 350.000, tồn 10.

| Mã | Tình huống | Kết quả mong đợi |
|----|------------|------------------|
| P1 | Tạo sản phẩm | 201, có Location, đọc lại đúng |
| P2 | Tạo trùng SKU | 409 PRODUCT_ALREADY_EXISTS |
| P3 | Tên trống và giá 0 | 400, `errors` nêu cả hai trường |
| P4 | Sửa tên và giá | 200, giá trị mới |
| P5 | Ngừng bán | 204; mất khỏi danh sách; xem trực tiếp thấy discontinued = true |
| P6 | Ngừng bán hai lần | 204 cả hai lần |
| P7 | Sửa sản phẩm đã ngừng bán | 409 PRODUCT_DISCONTINUED |
| P8 | Tạo lại SKU đã ngừng bán | 409 PRODUCT_ALREADY_EXISTS |
| P9 | Tìm theo một phần tên, có phân trang | đúng items, totalItems, totalPages |
| P10 | Xem, sửa, ngừng bán SKU không có | 404 PRODUCT_NOT_FOUND |
| P11 | Tìm "ÁO" khi tên là "Áo thun" | tìm thấy, không phân biệt hoa thường có dấu |
| P12 | Tìm "%" hoặc "_" | chỉ khớp tên có ký tự đó, không trả về tất cả |
| P13 | SKU chữ thường hoặc có dấu cách | 400 |
| I1 | Sản phẩm mới tạo | tồn 0, giữ 0, khả dụng 0 |
| I2 | Nhập kho hai sản phẩm | cả hai tăng đúng |
| I3 | Nhập kho, có một SKU không tồn tại | 404, sản phẩm còn lại không đổi |
| I4 | Một SKU xuất hiện hai lần trong phiếu | cộng lại |
| I5 | Số lượng 0, hoặc danh sách rỗng | 400 |
| I6 | Xem tồn SKU không có | 404 |
| O1 | Tạo đơn | 201, DRAFT, tổng 0, mã khớp `ORD-\d{8}` |
| O2 | Tạo hai đơn giống hệt | hai mã khác nhau |
| O3 | Thiếu địa chỉ, email sai | 400 |
| O4 | Thêm 2 áo | một dòng, tổng 400.000 |
| O5 | Thêm tiếp 1 áo | vẫn một dòng, số lượng 3, tổng 600.000 |
| O6 | Đổi giá áo lên 250.000 sau khi thêm | đơn cũ giữ 200.000, thêm tiếp vẫn giá cũ; đơn mới lấy 250.000 |
| O7 | Thêm sản phẩm ngừng bán | 409 PRODUCT_DISCONTINUED |
| O8 | Thêm SKU không có | 404 PRODUCT_NOT_FOUND |
| O9 | Số lượng 0 hoặc -1 | 400 |
| O10 | Đang có 9.999, thêm 2 | 409 QUANTITY_LIMIT_EXCEEDED, đơn không đổi |
| O11 | Xoá dòng | dòng mất, tổng giảm đúng |
| O12 | Xoá dòng không có | 404 ORDER_LINE_NOT_FOUND |
| O13 | Xem đơn không có | 404 ORDER_NOT_FOUND |
| O14 | Danh sách, lọc theo trạng thái, size=2 | hai đơn mới nhất, đúng thứ tự |
| C1 | Xác nhận 2 áo, `tok_ok` | CONFIRMED, có paymentReference; tồn 10, giữ 2, khả dụng 8 |
| C2 | Xác nhận đơn rỗng | 409 ORDER_EMPTY |
| C3 | Cần 3, còn 2 | 409 INSUFFICIENT_STOCK, vẫn DRAFT, giữ 0 |
| C4 | Hai dòng, dòng sau thiếu tồn | 409, dòng đầu cũng không bị giữ |
| C5 | `tok_declined` | 402 PAYMENT_DECLINED; đọc lại thấy PAYMENT_FAILED; giữ 0 |
| C6 | Sau C5, xác nhận lại key mới, `tok_ok` | CONFIRMED |
| C7 | Sau C5, thêm hoặc xoá dòng | 409 ORDER_NOT_EDITABLE |
| C8 | Sau C5, huỷ | CANCELLED, tồn không đổi |
| C9 | `tok_error`, rồi gửi lại cùng key với `tok_ok` | 502 PAYMENT_UNAVAILABLE, vẫn DRAFT, giữ 0; lần sau CONFIRMED |
| C10 | Sau C1, thêm hoặc xoá dòng | 409 ORDER_NOT_EDITABLE |
| C11 | Sau C1, xác nhận với key mới | 409 INVALID_ORDER_STATE |
| C12 | Sau C1, gửi lại cùng key | 200, cùng paymentReference, giữ vẫn 2 |
| C13 | Sau C5, gửi lại cùng key | 402, vẫn PAYMENT_FAILED |
| C14 | Dùng key của đơn khác | 409 IDEMPOTENCY_KEY_REUSED |
| C15 | Thiếu Idempotency-Key | 400 |
| C16 | Sản phẩm ngừng bán sau khi đã vào đơn | vẫn xác nhận được |
| L1 | Xuất giao | SHIPPED; tồn 8, giữ 0 |
| L2 | Giao xong | DELIVERED, tồn không đổi |
| L3 | Xuất giao đơn DRAFT | 409 INVALID_ORDER_STATE |
| L4 | Giao xong đơn CONFIRMED | 409 INVALID_ORDER_STATE |
| L5 | Huỷ đơn DRAFT | CANCELLED |
| L6 | Huỷ đơn CONFIRMED | CANCELLED; tồn 10, giữ 0 |
| L7 | Huỷ đơn SHIPPED, đơn DELIVERED | 409 INVALID_ORDER_STATE |
| L8 | Huỷ hai lần | lần hai 409 INVALID_ORDER_STATE |
| L9 | Xác nhận bằng `tok_refund_fails` rồi huỷ | 502, vẫn CONFIRMED, giữ vẫn 2 |
| X1 | Hai đơn cùng giành 1 món cuối | đúng một 200, một 409; giữ 1 |
| X2 | Cùng đơn, cùng key, gửi song song | cả hai 200, cùng paymentReference, giữ một lần |
| X3 | Cùng đơn, hai key, gửi song song | một 200, một 409 |
| X4 | Đơn 1 có A, B; đơn 2 có B, A; xác nhận song song 10 lượt | tất cả 200, không deadlock |
| X5 | Thêm dòng và xác nhận song song | số đang giữ luôn bằng số lượng trong đơn đã xác nhận |
| E1 | JSON hỏng | 400 VALIDATION_FAILED, đúng định dạng lỗi |
| E2 | Mỗi nhóm HTTP status lỗi | đủ trường, content type `application/problem+json` |
| E3 | size=1000, page=-1 | 400 |
| E4 | Trang vượt quá trang cuối | 200, items rỗng, totalItems đúng |

`CONCURRENT_MODIFICATION` và `INTERNAL_ERROR` không tạo được ổn định qua HTTP, nên mỗi project
test hai mã này ở module web với lõi giả: đúng status, đúng code, không lộ stack trace.

## 7. Cấu trúc và tên class

Cây thư mục theo prompt.md. Thêm cho việc triển khai: `plans/` (việc từng phase), `CLAUDE.md` và
`.claude/` (quy tắc, skill cho Claude Code). Thêm cho code: `build-logic/` (convention plugin), `gradle/libs.versions.toml`,
`compose.yaml`. Convention plugin: `shop.core` (Java thuần, task `verifyCoreIsPure` làm hỏng
build nếu lõi có thư viện runtime ngoài JDK), `shop.adapter`, `shop.application`.

Module được phụ thuộc vào đâu:

| Kiến trúc | Phụ thuộc cho phép |
|-----------|--------------------|
| Hexagonal | application → domain; mỗi adapter → application, domain; bootstrap → tất cả. Adapter không thấy nhau |
| Onion | domain-service → domain-model; application-service → domain-service; infrastructure, web → application-service; bootstrap → tất cả. web không thấy infrastructure |
| Clean | use-cases → entities; interface-adapters → use-cases; bootstrap → tất cả |

Cùng một vai trò, tên gọi ở bốn nơi (dùng làm bảng tra trong sách):

| Vai trò | N-Layer | Hexagonal | Onion | Clean |
|---------|---------|-----------|-------|-------|
| Nhận HTTP | `OrderController` | `OrderController` | `OrderController` | `OrderController` |
| Cửa vào của lõi | (gọi thẳng service) | `ConfirmOrderUseCase` (port in) | `OrderApplicationService` (interface) | `ConfirmOrderInputBoundary` |
| Thực hiện use case | `OrderService` | `ConfirmOrderService` | `DefaultOrderApplicationService` | `ConfirmOrderInteractor` |
| Trả kết quả | DTO | result record | result record | `ConfirmOrderOutputBoundary`, `ConfirmOrderPresenter` |
| Cửa ra database | `OrderJpaRepository` | `OrderRepository` (port out) | `OrderRepository` (ở domain-service) | `OrderGateway` (ở use-cases) |
| Hiện thực database | (Spring Data) | `JpaOrderPersistenceAdapter` | `JpaOrderRepository` | `JpaOrderGateway` |
| Thanh toán | `FakePaymentClient` | `PaymentPort`, `FakePaymentAdapter` | `PaymentService`, `FakePaymentService` | `PaymentGateway`, `FakePaymentGateway` |

- Presenter của Clean làm thật ở xác nhận đơn và xem đơn; use case khác trả thẳng output
  model. Sách giải thích khi nào Presenter đáng công.
- Port in của Hexagonal: `CreateOrder`, `AddOrderLine`, `RemoveOrderLine`, `ConfirmOrder`,
  `ShipOrder`, `DeliverOrder`, `CancelOrder`, `GetOrder`, `ListOrders`, `ManageProducts`,
  `ManageStock` + `UseCase`. Onion gom theo service, để thấy hai phong cách.

Interface dùng chung ý tưởng ở mọi bản (tên theo Hexagonal):

```java
interface TransactionRunner { <T> T call(Supplier<T> work); }

interface PaymentPort {
    ChargeResult charge(String idempotencyKey, long amount, String paymentToken);
    void refund(String paymentReference, long amount);   // lỗi: PaymentUnavailableException
}
sealed interface ChargeResult { record Approved(String reference) ...; record Declined(String reason) ...; }
sealed interface ConfirmOrderResult { record Confirmed(OrderView order) ...; record PaymentDeclined(String orderNumber, String reason) ...; }

// chỉ with-ddd: cửa duy nhất vào Inventory
interface InventoryApi {
    SellableProduct getSellableProduct(String sku);
    void reserve(List<StockRequest> requests);
    void release(List<StockRequest> requests);
    void deduct(List<StockRequest> requests);
}
```

Package của with-ddd chia theo context trước, theo lớp sau: `ordering.domain`,
`ordering.application`, `inventory.api`, `inventory.domain`, `inventory.application`,
`sharedkernel`. Chiều phụ thuộc chỉ một hướng: Ordering → `inventory.api`.

Bảng dữ liệu: without-ddd có `products`, `stock`, `orders`, `order_lines`, `payment_attempts`,
có khoá ngoại bình thường. With-ddd chia hai schema PostgreSQL `ordering` và `inventory`,
không có khoá ngoại xuyên schema; đây là một hệ quả phải ghi lại khi so sánh.

ArchUnit cho n-layer: controller không gọi repository; service không biết HTTP. Cho sáu project
còn lại: lõi không dùng Spring, JPA, Jackson; JPA entity không ra khỏi module
persistence; controller không gọi persistence. Thêm ở with-ddd: Ordering chỉ thấy
`inventory.api`; Inventory không thấy Ordering; không class nào trong domain có method `set*`.

## 8. Bảng phủ khái niệm

Khái niệm DDD rà theo DDD Reference (Evans), Implementing DDD (Vernon) và Event Storming (Brandolini). Ba
mức: **Code** có class mẫu và test trong repo; **Minh hoạ** có đoạn code hoặc sơ đồ trong
sách; **Nhắc tên** nói nó giải quyết gì và khi nào cần. Mức Code mà chưa có class mẫu thì
phase chưa xong.

### Kiến trúc (học trước DDD, Phase 1-4)

| Khái niệm | Nói đơn giản | Mức | Ở đâu |
|-----------|--------------|-----|-------|
| Transaction Script | Mỗi thao tác là một kịch bản từ trên xuống, dữ liệu để riêng | Code | chương 01, 03: `ConfirmOrderService` bản without-ddd |
| Dependency Rule | Lớp trong không biết lớp ngoài | Code | chương 02: `verifyCoreIsPure`, ArchUnit |
| DIP | Bên cần dùng định nghĩa interface, bên ngoài hiện thực | Code | chương 02: `PaymentPort` |
| Port, Adapter | Ổ cắm và phích cắm | Code | chương 03: `OrderRepository`, `JpaOrderPersistenceAdapter` |
| Use Case Interactor | Class thực hiện đúng một việc người dùng muốn làm | Code | chương 07: `ConfirmOrderInteractor` |
| Boundary | Cửa vào và cửa ra của use case | Code | chương 07: `ConfirmOrderInputBoundary`, `ConfirmOrderOutputBoundary` |
| Presenter | Đổi kết quả thành thứ để hiển thị | Code | chương 07: `ConfirmOrderPresenter` |
| Gateway | Cửa ra dữ liệu và hệ thống ngoài, theo cách gọi của Clean | Code | chương 07: `OrderGateway`, `PaymentGateway` |

### Chiến lược: chia bài toán

| Khái niệm | Nói đơn giản | Mức | Ở đâu |
|-----------|--------------|-----|-------|
| Domain | Lĩnh vực phần mềm phục vụ | Minh hoạ | D2 |
| Subdomain: core, supporting, generic | Phần nào tạo lợi thế, phần nào hỗ trợ, phần nào mua ngoài | Code | D2: `ordering`, `inventory`, thanh toán |
| Problem space, Solution space | Bài toán thật và lời giải của mình | Minh hoạ | D2 |
| Ubiquitous Language | Người bán và code nói cùng một từ | Code | D1: `Order.confirm` |
| Bounded Context | Vùng mà mỗi từ chỉ có một nghĩa | Code | D3: `ProductSnapshot`, `StockItem` |
| Context Map | Bản đồ quan hệ giữa các vùng | Code | D4: `InventoryApi`, ArchUnit |
| Customer/Supplier | Bên dùng đặt yêu cầu, bên cung cấp đáp ứng | Code | D4: Ordering, Inventory |
| Open Host Service, Published Language | Cửa công khai và ngôn ngữ dùng ở cửa đó | Code | D4: `InventoryApi`, `StockRequest` |
| Shared Kernel | Phần nhỏ dùng chung, đổi phải thoả thuận | Code | D23: `Sku`, `Money` |
| Anticorruption Layer | Lớp dịch để từ ngữ bên ngoài không tràn vào | Code | D18: `LegacyPaymentTranslator` |
| Conformist | Chấp nhận dùng luôn model của bên kia | Minh hoạ | D18, so với ACL |
| Partnership, Separate Ways, Big Ball of Mud | Cùng thành bại; tách hẳn; mớ hỗn độn | Minh hoạ | D4 |
| Event Storming | Cùng dán sự kiện lên tường để tìm model | Minh hoạ | Phase 5 |

### Chiến thuật: viết model

| Khái niệm | Nói đơn giản | Mức | Ở đâu |
|-----------|--------------|-----|-------|
| Value Object | So bằng giá trị, không đổi, luôn hợp lệ | Code | D5: `Money`, `Quantity`, `Address` |
| Entity | So bằng định danh, thay đổi theo thời gian | Code | D6: `Order`, `OrderNumber` |
| Factory | Nơi tạo ra object hợp lệ ngay từ đầu | Code | D7: `Order.createDraft`, `restore` |
| Aggregate, Aggregate Root | Nhóm object luôn đúng cùng nhau, một cửa vào | Code | D8: `Order` |
| Invariant | Điều luôn phải đúng | Code | D9: `Order.addLine` |
| Rich và Anemic Domain Model | Model biết tự giữ quy tắc, hay chỉ chứa dữ liệu | Code | D9: hai bản |
| Tham chiếu bằng ID | Aggregate này giữ mã, không giữ object của aggregate kia | Code | D10: `OrderLine.sku` |
| Repository | Kho lưu và lấy cả aggregate | Code | D11: `OrderRepository` |
| Persistence Ignorance | Model không biết mình được lưu thế nào | Code | D11: `OrderJpaEntity` tách riêng |
| Application Service | Người điều phối, không chứa quy tắc | Code | D12: `ConfirmOrderService` |
| Consistency Boundary | Phạm vi phải đúng ngay trong một transaction | Code | D24: `StockItem` |
| Eventual Consistency | Đúng sau một lúc, không cần đúng ngay | Code | D27, D28: `LoyaltyPointsListener` |
| Optimistic locking ở Aggregate Root | Hai người sửa cùng lúc thì người lưu sau được báo để làm lại | Code | D13: version của `Order` |
| Trạng thái trong model | Thất bại cũng là một trạng thái có tên và có luật | Code | D14: `Order.markPaymentFailed` |
| Read model | Đường đọc riêng, không đi qua aggregate | Code | D19: báo cáo; danh sách đơn từ Phase 2 |
| Domain Event | Điều đã xảy ra mà người khác quan tâm | Code | D16: `OrderConfirmed` |
| Integration Event | Bản công khai của event, gửi ra ngoài context | Code | D26: `OrderConfirmedNotice` |
| Domain Service | Quy tắc cần nhiều object, không thuộc riêng ai | Code | D17: `DiscountService` |
| Policy | Quy tắc thay thế được | Code | D17: `Promotion` |
| Specification | Điều kiện có tên, ghép được với nhau | Code | D25: `MinimumSubtotal` |
| Module | Chia package theo nghiệp vụ, không theo loại class | Code | D2, D21 |

### Viết model dễ đọc và lỗi hay gặp

| Khái niệm | Nói đơn giản | Mức | Ở đâu |
|-----------|--------------|-----|-------|
| Intention-Revealing Interface | Đọc tên method là hiểu ý định | Code | D1 |
| Side-Effect-Free Function, Closure of Operations | `Money` cộng `Money` ra `Money` mới, không đổi cái cũ | Code | D5 |
| Primitive Obsession | Dùng `long`, `String` cho mọi thứ | Code | D5: bản without-ddd |
| Validation và Invariant | Sai định dạng khác với phạm luật | Code | D22 |
| Dùng DDD cho CRUD thuần | Thêm lớp mà không có quy tắc nào để giữ | Code | D15: phần sản phẩm |
| God Aggregate | Aggregate ôm mọi thứ | Minh hoạ | D20 |
| Repository cho mọi bảng | Mỗi bảng một repository, mất ranh giới | Minh hoạ | D11 |
| DDD-lite | Chỉ có Entity, Value Object, bỏ ngôn ngữ và context | Minh hoạ | D3, chương 15 |

### Chỉ nhắc tên

Event Sourcing, CQRS đầy đủ, Saga/Process Manager, Outbox (ngoài phạm vi đã chốt); Large-Scale
Structure và các mẫu Distillation nâng cao (chỉ có ý nghĩa ở hệ thống lớn). Mỗi mục trong sách
ghi: nó giải quyết vấn đề gì, dấu hiệu nào cho biết đã đến lúc cần.

## 9. Danh sách case DDD

D1-D21 giữ nguyên như prompt.md, kể cả khuôn 7 phần. Sáu case thêm:

| Mã | Câu chuyện nghiệp vụ | Khái niệm | Code phải có | Phase | Vì sao thêm |
|----|----------------------|-----------|--------------|-------|-------------|
| D22 | Số lượng -1 bị chặn ở web, vậy `Quantity` còn kiểm tra làm gì | Validation khác Invariant | Bean Validation ở web, `Quantity`, `Order.addLine` | 6 | Người mới hay hỏi nhất, dễ kiểm tra thừa hoặc thiếu |
| D23 | Cả Ordering và Inventory đều cần `Sku`, `Money`: chép hai bản hay dùng chung | Shared Kernel | package `sharedkernel` | 6 | Gặp ngay khi có hai context |
| D24 | Hai khách cùng mua món cuối cùng | Consistency Boundary của `StockItem` | `StockItem.reserve`, khoá theo SKU, test X1 | 6 | Khác D13: tranh chấp giữa hai đơn, không phải trong một đơn |
| D25 | "Đơn từ 500.000đ và mua từ 3 món cùng loại" mới được giảm | Specification | `MinimumSubtotal`, `MinimumQuantity`, ghép bằng `and` | 9 | Có trong sách Evans, tự nhiên khi khuyến mãi có hai điều kiện |
| D26 | Bộ phận gửi email có nên nhận thẳng object của Ordering | Domain Event khác Integration Event | `OrderConfirmed`, `OrderConfirmedNotice` | 9 | Hai loại event hay bị dùng lẫn |
| D27 | Xác nhận đơn đang sửa cả đơn và tồn trong một transaction, có đúng DDD không | Mỗi transaction một aggregate, Eventual Consistency | code hiện có, bản dùng event minh hoạ trong sách | 9 | Q1 cố ý lệch lời khuyên của Vernon, phải nói thật |
| D28 | Đơn xác nhận xong khách được điểm thưởng, huỷ thì mất điểm | Eventual Consistency giữa hai aggregate, consumer idempotent | `LoyaltyAccount`, `LoyaltyPointsListener`, chỉ ở `hexagonal/with-ddd` | 9 | Thêm ngày 29/12/2026: D27 chỉ minh hoạ, người mới cần thấy code thật |

Thứ tự học, không dùng khái niệm chưa học:
- Chương 9 (chia bài toán): D2 → D1 → D3 → D4
- Chương 10 (viên gạch): D5 → D6 → D7
- Chương 11 (aggregate): D8 → D9 → D22 → D10 → D11 → D13 → D24
- Chương 12 (phối hợp): D12 → D14 → D23 → D15
- Chương 16 (nâng cao): D17 → D25 → D16 → D26 → D27 → D28 → D18 → D19 → D20 → D21

Chi tiết các case thêm code ở Phase 9:
- D17, D25: `promotionCode` tuỳ chọn khi tạo đơn. `GIAM10`: giảm 10%, làm tròn xuống đến
  đồng, khi tổng từ 500.000 và có một SKU từ 3 món. `GIAM50K`: giảm 50.000 khi tổng từ
  500.000. Có mã thì đơn trả thêm `subtotal`, `discount`; `total` bằng hiệu của chúng.
- D16, D26: thêm module `adapter-in-event`, `adapter-out-email`. Email giả lập ghi vào bộ nhớ và
  log. Transaction rollback thì không có email; gửi email lỗi thì đơn vẫn CONFIRMED.
- D18: cổng `LegacyPay` giả lập: số tiền dạng chuỗi, mã trả về `00`, `51`, `91`. Bật bằng
  `shop.payment.provider=legacy`; toàn bộ contract test phải pass với cả hai cổng.
- D19: `GET /api/reports/sales?from=&to=`: SKU, tên, số lượng bán, doanh thu, tồn hiện tại.

## 10. Đề cương sách

| File trong docs/ | Nội dung | Phase |
|------------------|----------|-------|
| 00-doc-the-nao.md | Bản đồ sách, cách chạy code | 1 |
| 01-n-layer.md | Bài toán, N-Layer, những chỗ bắt đầu đau | 1 |
| 02-dao-chieu-phu-thuoc.md | Dependency Rule, DIP | 2 |
| 03-hexagonal.md | Port, Adapter, luồng xác nhận đơn, bảng class | 2 |
| 04-di-va-transaction.md | Composition root, `@Bean` và `@Service`, `TransactionRunner` | 2 |
| 05-crud-loi-idempotency.md | Read model, phân trang, xoá mềm, validate, lỗi, khoá | 2 |
| 06-onion.md | Bốn vòng, Domain Service của Onion, vòng gần rỗng | 3 |
| 07-clean.md | Entities, Interactor, Boundary, Presenter, Gateway | 4 |
| 08-so-sanh-ba-kien-truc.md | Trục kiến trúc, kết quả 8 lượt thử nghiệm | 4 |
| 09-ddd-chia-bai-toan.md | Domain, Subdomain, Bounded Context, Context Map, Event Storming | 5, 6 |
| 10-ddd-vien-gach.md | Value Object, Entity, Factory | 6 |
| 11-ddd-aggregate.md | Aggregate, Invariant, Repository, khoá | 6 |
| 12-ddd-phoi-hop.md | Application Service, thanh toán, Shared Kernel, khi không cần DDD | 6 |
| 13-ddd-trong-onion.md | Thay đổi, giữ nguyên | 7 |
| 14-ddd-trong-clean.md | Entity của Clean và của DDD | 8 |
| 15-so-sanh-truc-ddd.md | Kết quả 12 lượt thử nghiệm, tách phần rich model và phần riêng của DDD | 8 |
| 16-tinh-huong-nang-cao.md | D16-D21, D25-D27 | 9 |
| 17-tong-ket.md | Hai trục, cây quyết định, checklist, cách dùng template | 10 |
| phu-luc-thuat-ngu.md, phu-luc-dap-an.md | Thuật ngữ Việt - Anh, đáp án bài tập | bổ sung dần |
| concept-map.md, adr/ | Bản đồ khái niệm ↔ code, quyết định | bổ sung dần |

Mỗi chương: mục tiêu, sơ đồ Mermaid, code kèm đường dẫn, lỗi hay gặp, ít nhất 3 bài tập và 5
câu tự kiểm tra.

## 11. Các phase

Việc chi tiết của từng phase nằm trong `plans/`, đánh dấu tiến độ ngay ở đó.

| Phase | File | Kết quả chính |
|-------|------|---------------|
| 1 | [Nền tảng, contract test, N-Layer](plans/phase-01-nen-tang-n-layer.md) | build, 67 contract test, bản mốc |
| 2 | [hexagonal/without-ddd](plans/phase-02-hexagonal-without-ddd.md) | lõi không biết Spring, JPA, HTTP |
| 3 | [onion/without-ddd](plans/phase-03-onion-without-ddd.md) | bốn vòng |
| 4 | [clean/without-ddd, so sánh](plans/phase-04-clean-without-ddd.md) | 8 lượt thử nghiệm trục kiến trúc |
| 5 | [Mô hình hoá DDD](plans/phase-05-mo-hinh-hoa-ddd.md) | model, tên class của 27 case; không code |
| 6 | [hexagonal/with-ddd](plans/phase-06-hexagonal-with-ddd.md) | 17 case, mỗi case một commit |
| 7 | [onion/with-ddd](plans/phase-07-onion-with-ddd.md) | cùng model, khác chỗ đặt |
| 8 | [clean/with-ddd, so sánh](plans/phase-08-clean-with-ddd.md) | 12 lượt thử nghiệm trục DDD |
| 9 | [Tình huống nâng cao](plans/phase-09-tinh-huong-nang-cao.md) | 9 case còn lại |
| 10 | [Tổng kết](plans/phase-10-tong-ket.md) | template, cây quyết định, rà soát |

Điều kiện chung để một phase có code được coi là xong:
- `check` của các project thuộc phase pass, đủ contract test ở mục 6, không test nào bị skip;
- ArchUnit pass; chương sách của phase đã viết; `concept-map.md` đúng đường dẫn;
- `PROGRESS.md` đã cập nhật; bạn đã duyệt.

## 12. Ma trận yêu cầu → phase

| Yêu cầu trong prompt.md | Phase | Bằng chứng khi xong |
|-------------------------|-------|---------------------|
| 1 Multi-module, ArchUnit | 1-4, 6-8 | `verifyCoreIsPure`, ArchUnit, lỗi compile ghi trong sách |
| 2 DI, transaction | 2 (áp dụng lại 3-8) | chương 04, ADR 004, 005 |
| 3 Khái niệm | 2-9 | mục 8, `concept-map.md` |
| 4 Layer, sơ đồ luồng | 1-4 | sơ đồ xác nhận đơn ở chương 01, 03, 06, 07 |
| 5 Bảng class | 2-4, 6-8 | bảng trong chương 03, 06, 07, 12-14 |
| 6 Dependencies | 1-4 | version catalog, bảng thư viện mỗi chương |
| 7 CRUD, use case, lỗi | 1, 2, 6 | chương 05, D15 |
| 8 Case DDD | 6, 9 | 27 case, test "thử phá" |
| 9 So sánh hai trục | 4, 8, 10 | 20 nhánh `exp/`, chương 08, 15, 17 |
| 10 Chất lượng code | mọi phase | unit test không Spring, comment class mẫu |
| 11 Dễ học | mọi phase | khuôn chương, phụ lục, template |

## 13. Rủi ro và lỗ hổng biết trước

- Giữ khoá database trong lúc gọi cổng thanh toán (hệ quả của Q1). Cổng chậm thì các đơn khác
  cùng SKU phải chờ. Trình bày ở D12.
- Ứng dụng chết sau khi thu tiền, trước khi commit: tiền đã thu, đơn vẫn DRAFT. Gửi lại cùng
  Idempotency-Key thì cổng trả lại giao dịch cũ; nếu khách không gửi lại thì cần đối soát.
  Hoàn tiền rồi chết trước khi commit cũng tương tự.
- Email gửi sau commit có thể mất nếu ứng dụng chết đúng lúc đó. Giải pháp là Outbox, chỉ nhắc
  tên.
- Cổng thanh toán giả lập nhớ giao dịch trong bộ nhớ, khởi động lại là mất.
- Khối lượng lớn: 7 project, 20 nhánh thử nghiệm. Nếu cần giảm, bỏ nhánh thử nghiệm trước,
  không bỏ case DDD.
